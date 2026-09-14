package com.matvappstudio.brrrum.dashboarddevices.base

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.device_size_big_title
import brrrum.composeapp.generated.resources.device_size_full_long_title
import brrrum.composeapp.generated.resources.device_size_full_title
import brrrum.composeapp.generated.resources.device_size_medium_title
import brrrum.composeapp.generated.resources.device_size_mini_title
import brrrum.composeapp.generated.resources.device_size_small_title
import brrrum.composeapp.generated.resources.device_size_standard_title
import org.jetbrains.compose.resources.StringResource

sealed class DeviceSize(val width: Int, val height: Int, val titleRes: StringResource) {
    class Mini : DeviceSize(4, 4, Res.string.device_size_mini_title)
    class Small : DeviceSize(6, 6, Res.string.device_size_small_title)
    class Medium : DeviceSize(9, 9, Res.string.device_size_medium_title)
    class Large : DeviceSize(12, 12, Res.string.device_size_big_title)
    class Full : DeviceSize(18, 15, Res.string.device_size_full_title)
    class FullLong : DeviceSize(18, 25, Res.string.device_size_full_long_title)

    class WideMini : DeviceSize(6, 4, Res.string.device_size_mini_title)
    class WideSmall : DeviceSize(9, 5, Res.string.device_size_standard_title)
    class WideMedium : DeviceSize(12, 6, Res.string.device_size_medium_title)
    class WideFull : DeviceSize(18, 10, Res.string.device_size_big_title)
}
