package com.matvappstudio.brrrum.obd.connect

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.os.Bundle
import android.os.Handler
import com.matvappstudio.brrrum.obd.ObdContract
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class BluetoothService(context: Context, private val mHandler: Handler) {
    companion object {
        private const val TAG = "BluetoothService"
        private val MY_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

        const val STATE_NONE = 0
        const val STATE_LISTEN = 1
        const val STATE_CONNECTING = 2
        const val STATE_CONNECTED = 3

        const val MESSAGE_STATE_CHANGE = 1
        const val MESSAGE_READ = 2
        const val MESSAGE_WRITE = 3
        const val MESSAGE_DEVICE_NAME = 4
        const val MESSAGE_TOAST = 5
    }

    private val mAdapter: BluetoothAdapter? = (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
    private var mConnectThread: ConnectThread? = null
    private var mConnectedThread: ConnectedThread? = null
    var state = STATE_NONE
        private set

    @Synchronized
    private fun setState(state: Int) {
        this.state = state
        mHandler.obtainMessage(MESSAGE_STATE_CHANGE, state, -1).sendToTarget()
    }

    @Synchronized
    fun start() {
        mConnectThread?.cancel()
        mConnectThread = null
        mConnectedThread?.cancel()
        mConnectedThread = null
        setState(STATE_LISTEN)
    }

    @Synchronized
    fun connect(device: BluetoothDevice) {
        if (state == STATE_CONNECTING) {
            mConnectThread?.cancel()
            mConnectThread = null
        }
        mConnectedThread?.cancel()
        mConnectedThread = null
        mConnectThread = ConnectThread(device)
        mConnectThread?.start()
        setState(STATE_CONNECTING)
    }

    @Synchronized
    fun connected(socket: BluetoothSocket, device: BluetoothDevice) {
        mConnectThread?.cancel()
        mConnectThread = null
        mConnectedThread?.cancel()
        mConnectedThread = null
        mConnectedThread = ConnectedThread(socket)
        mConnectedThread?.start()
        val msg = mHandler.obtainMessage(MESSAGE_DEVICE_NAME)
        val bundle = Bundle()
        bundle.putString(ObdContract.DEVICE_NAME, device.name)
        msg.data = bundle
        mHandler.sendMessage(msg)
        setState(STATE_CONNECTED)
    }

    @Synchronized
    fun stop() {
        mConnectThread?.cancel()
        mConnectThread = null
        mConnectedThread?.cancel()
        mConnectedThread = null
        setState(STATE_NONE)
    }

    fun write(out: ByteArray) {
        val r: ConnectedThread?
        synchronized(this) {
            if (state != STATE_CONNECTED) return
            r = mConnectedThread
        }
        r?.write(out)
    }

    private fun connectionFailed() {
        val msg = mHandler.obtainMessage(MESSAGE_TOAST)
        val bundle = Bundle()
        bundle.putString(ObdContract.CONNECTION_STATUS, ObdContract.ConnectionStatus.BT_CONNECTION_FAILED.value)
        msg.data = bundle
        mHandler.sendMessage(msg)
        this@BluetoothService.start()
    }

    private fun connectionLost() {
        val msg = mHandler.obtainMessage(MESSAGE_TOAST)
        val bundle = Bundle()
        bundle.putString(ObdContract.CONNECTION_STATUS, ObdContract.ConnectionStatus.CONNECTION_LOST.value)
        msg.data = bundle
        mHandler.sendMessage(msg)
        this@BluetoothService.start()
    }

    private inner class ConnectThread(private val mmDevice: BluetoothDevice) : Thread() {
        private val mmSocket: BluetoothSocket? = try {
            mmDevice.createRfcommSocketToServiceRecord(MY_UUID)
        } catch (e: IOException) {
            null
        }

        override fun run() {
            mAdapter?.cancelDiscovery()
            try {
                mmSocket?.connect()
            } catch (e: IOException) {
                try {
                    mmSocket?.close()
                } catch (e2: IOException) {
                }
                connectionFailed()
                return
            }
            synchronized(this@BluetoothService) { mConnectThread = null }
            mmSocket?.let { connected(it, mmDevice) }
        }

        fun cancel() {
            try {
                mmSocket?.close()
            } catch (e: IOException) {
            }
        }
    }

    private inner class ConnectedThread(private val mmSocket: BluetoothSocket) : Thread() {
        private val mmInStream: InputStream? = mmSocket.inputStream
        private val mmOutStream: OutputStream? = mmSocket.outputStream
        private var msg = ""

        override fun run() {
            while (true) {
                try {
                    val buffer = ByteArray(1)
                    val bytes = mmInStream?.read(buffer) ?: -1
                    if (bytes > 0) {
                        val x = buffer[0].toInt().toChar()
                        msg += x
                        if (msg.contains(">")) {
                            mHandler.obtainMessage(MESSAGE_READ, msg.length, -1, msg).sendToTarget()
                            msg = ""
                        }
                    }
                } catch (e: IOException) {
                    connectionLost()
                    break
                }
            }
        }

        fun write(buffer: ByteArray) {
            try {
                mmOutStream?.write(buffer)
                mmOutStream?.flush()
                mHandler.obtainMessage(MESSAGE_WRITE, -1, -1, buffer).sendToTarget()
            } catch (e: IOException) {
            }
        }

        fun cancel() {
            try {
                mmSocket.close()
            } catch (e: IOException) {
            }
        }
    }
}
