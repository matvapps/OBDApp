package com.matvappstudio.obdapp.dashboarddevices.base;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.util.AttributeSet;

import com.matvappstudio.obdapp.R;
import com.matvappstudio.obdapp.dashboarddevices.components.Indicators.NoIndicator;

public class NewTachometer extends Tachometer {

    private Paint speedometerPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            speedometerTopArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            speedometerLightArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            pointerPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            pointerBackPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            circlePaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            bigMarkPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            middleMarkPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            smallMarkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private RectF speedometerRect = new RectF(),
            speedometerTopArc = new RectF(),
            speedometerLightArc = new RectF();


    private int speedometerColor = Color.parseColor("#2BBDEC"), pointerColor = 0x00FFFFFF;

    private boolean withPointer = true;

    public NewTachometer(Context context) {
        this(context, null);
    }

    public NewTachometer(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public NewTachometer(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
        initAttributeSet(context, attrs);
    }

    @Override
    protected void defaultGaugeValues() {
        super.setUseInnerText(false);
        super.setTextColor(0xFFFFFFFF);
        super.setValueTextColor(0xFFFFFFFF);
        super.setUnitTextColor(0xFFFFFFFF);
        super.setValueTextSize(dpTOpx(60f));
        super.setUnitTextSize(dpTOpx(20f));
        super.setValueTextFormat((byte) 0);
        super.setValueTextPosition(Position.CENTER);
        super.setSpeedTextTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
    }

    @Override
    protected void defaultSpeedometerValues() {
        super.setIndicator(new NoIndicator(getContext())
                .setIndicatorWidth(dpTOpx(48f))
                .setIndicatorColor(0x36ffffff));

        super.setTextSize(20f);
        super.setBackgroundCircleColor(0x00FFFFFF);
        super.setSpeedometerWidth(dpTOpx(26.5f));
        super.setMaxValue(7000);
    }

    private void init() {
        speedometerPaint.setStyle(Paint.Style.STROKE);
        speedometerTopArcPaint.setStyle(Paint.Style.STROKE);
        speedometerLightArcPaint.setStyle(Paint.Style.STROKE);

        bigMarkPaint.setStyle(Paint.Style.STROKE);
        bigMarkPaint.setStrokeCap(Paint.Cap.ROUND);
        bigMarkPaint.setStrokeWidth(dpTOpx(1.6f));

        middleMarkPaint.setStyle(Paint.Style.STROKE);
        middleMarkPaint.setStrokeCap(Paint.Cap.ROUND);
        middleMarkPaint.setStrokeWidth(dpTOpx(1.6f));

        smallMarkPaint.setStyle(Paint.Style.STROKE);
        smallMarkPaint.setStrokeCap(Paint.Cap.ROUND);
        smallMarkPaint.setStrokeWidth(dpTOpx(0.7f));


        circlePaint.setColor(0xFFFFFFFF);
    }

    private void initAttributeSet(Context context, AttributeSet attrs) {
        if (attrs == null) {
            initAttributeValue();
            return;
        }
        TypedArray a = context.getTheme().obtainStyledAttributes(attrs, R.styleable.DashboardSpeedometer, 0, 0);

        speedometerColor = a.getColor(R.styleable.DashboardSpeedometer_dd_deviceColor, speedometerColor);
        pointerColor = a.getColor(R.styleable.DashboardSpeedometer_dd_pointerColor, pointerColor);
        circlePaint.setColor(a.getColor(R.styleable.DashboardSpeedometer_dd_centerCircleColor, circlePaint.getColor()));
        withPointer = a.getBoolean(R.styleable.DashboardSpeedometer_dd_withPointer, withPointer);
        super.setTextSize(a.getDimension(R.styleable.Device_dd_markTextSize, dpTOpx(11f)));
        a.recycle();
        initAttributeValue();
    }

    private void initAttributeValue() {
        pointerPaint.setColor(pointerColor);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w, h, oldW, oldH);

        float risk = getRingWidth() * 1.75f + getPadding();
        speedometerRect.set(risk, risk, getSize() - risk, getSize() - risk);

        float risk2 = getRingWidth() * 0.32f;
        speedometerTopArc.set(risk2, risk2, getSize() - risk2, getSize() - risk2);

        float risk3 = getRingWidth() * 1.38f;
        speedometerLightArc.set(risk3, risk3, getSize() - risk3, getSize() - risk3);


        super.setValueTextSize(dpTOpx(60f));
        super.setUnitTextSize(dpTOpx(20f));


        updateRadial();
        updateBackgroundBitmap();
    }

    private void initDraw() {
        speedometerPaint.setStrokeCap(Paint.Cap.ROUND);
        speedometerPaint.setStrokeWidth(getRingWidth() * 0.2f);
        speedometerPaint.setShader(updateSweep());

        speedometerTopArcPaint.setStrokeCap(Paint.Cap.ROUND);
        speedometerTopArcPaint.setStrokeWidth(getRingWidth() * 0.35f);
        speedometerTopArcPaint.setShader(updateSweepForTopArc());
        updateBackgroundBitmap();

        smallMarkPaint.setColor(Color.parseColor("#2F3E3C"));
        middleMarkPaint.setColor(Color.parseColor("#2F3E3C"));
        bigMarkPaint.setColor(Color.parseColor("#2F3E3C"));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        initDraw();

        canvas.drawArc(speedometerRect, getStartDegree(), getEndDegree() - getStartDegree() , false, speedometerPaint);
    }

    @Override
    protected void updateBackgroundBitmap() {
        Canvas c = createBackgroundBitmapCanvas();
    }

    private SweepGradient updateSweepForTopArc() {
        int startColor = Color.parseColor("#00FFD1");
        int color2 = Color.parseColor("#00FFD1");

        int inactiveColorStart = Color.parseColor("#2F3E3C");
        int inactiveColorEnd = Color.parseColor("#2F3E3C");


        float position = getOffsetSpeed() * (getEndDegree() - getStartDegree() + 4f) / 360f;
        SweepGradient sweepGradient = new SweepGradient(getSize() * .5f, getSize() * .5f
                , new int[]{startColor, color2, Color.parseColor("#00FFD1"), inactiveColorStart, inactiveColorEnd, startColor}
                , new float[]{0f, position * .5f, position, position, 1f, 1f});

        Matrix matrix = new Matrix();
        matrix.postRotate(getStartDegree() - 2f, getSize() * .5f, getSize() * .5f);
        sweepGradient.setLocalMatrix(matrix);
        return sweepGradient;
    }

    private SweepGradient updateSweep() {
        int startColor = Color.parseColor("#FF4D00");
        int color2 = Color.parseColor("#FF4D00");

        int inactiveColorStart = Color.parseColor("#2F3E3C");
        int inactiveColorEnd = Color.parseColor("#2F3E3C");

        float position = getOffsetSpeed() * (getEndDegree() - (getStartDegree() - 7f)) / 360f;
        SweepGradient sweepGradient = new SweepGradient(getSize() * .5f, getSize() * .5f
                , new int[]{startColor, color2, Color.parseColor("#FF4D00"), inactiveColorStart, inactiveColorEnd, startColor}
                , new float[]{0f, position, position, position, 1f, position});

        Matrix matrix = new Matrix();
        matrix.postRotate(getStartDegree() - 3.5f, getSize() * .5f, getSize() * .5f);
        sweepGradient.setLocalMatrix(matrix);
        return sweepGradient;
    }

    private SweepGradient updateSweepForWhiteArc() {
        int startColor = Color.argb(0, Color.red(Color.TRANSPARENT), Color.green(Color.TRANSPARENT), Color.blue(Color.TRANSPARENT));
        int color2 = Color.argb(12, Color.red(Color.WHITE), Color.green(Color.WHITE), Color.blue(Color.WHITE));
        int inactiveColorStart = Color.argb(0, Color.red(Color.WHITE), Color.green(Color.WHITE), Color.blue(Color.WHITE));
        int inactiveColorEnd = Color.argb(0, Color.red(Color.WHITE), Color.green(Color.WHITE), Color.blue(Color.WHITE));
        float position = getOffsetSpeed() * (getEndDegree() - getStartDegree()) / 360f;
        SweepGradient sweepGradient = new SweepGradient(getSize() * .5f, getSize() * .5f
                , new int[]{color2, color2, color2, inactiveColorStart, inactiveColorEnd, color2}
                , new float[]{0f, position * .5f, position, position, .99f, 1f});

        Matrix matrix = new Matrix();
        matrix.postRotate(getStartDegree(), getSize() * .5f, getSize() * .5f);
        sweepGradient.setLocalMatrix(matrix);
        return sweepGradient;
    }

    private void updateRadial() {
        int centerColor = Color.argb(160, Color.red(pointerColor), Color.green(pointerColor), Color.blue(pointerColor));
        int edgeColor = Color.argb(10, Color.red(pointerColor), Color.green(pointerColor), Color.blue(pointerColor));
        RadialGradient pointerGradient = new RadialGradient(getSize() * .5f, getRingWidth() * .5f + dpTOpx(8) + getPadding()
                , getRingWidth() * .5f + dpTOpx(8), new int[]{centerColor, edgeColor}
                , new float[]{.4f, 1f}, Shader.TileMode.CLAMP);
        pointerBackPaint.setShader(pointerGradient);
    }

}
