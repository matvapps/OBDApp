package com.matvappstudio.obdapp.dashboarddevices.base;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.util.AttributeSet;

import androidx.core.content.res.ResourcesCompat;

import com.matvappstudio.obdapp.R;
import com.matvappstudio.obdapp.dashboarddevices.components.Indicators.NoIndicator;

public class NewSpeedometer extends Tachometer {

    private Path smallMarkPath = new Path(),
            middleMarkPath = new Path(),
            bigMarkPath = new Path();
    private Paint speedometerPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            speedometerTopArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            speedometerLightArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
            backgroundArcPaint = new Paint(Paint.ANTI_ALIAS_FLAG),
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

    private boolean useMultiColorGradient = false;

    public void setUseMultiColorGradient(boolean useMultiColorGradient) {
        this.useMultiColorGradient = useMultiColorGradient;
        if (isAttachedToWindow()) {
            invalidate();
        }
    }

    private int getGradientColor(float fraction) {
        int startColor = ResourcesCompat.getColor(getResources(), R.color.colorAccent, null);
        int centerColor = ResourcesCompat.getColor(getResources(), R.color.colorAccentSecondary, null);
        int endColor = ResourcesCompat.getColor(getResources(), R.color.colorRed, null);

        float clampedFraction = Math.max(0f, Math.min(1f, fraction));

        if (clampedFraction <= 0.5f) {
            return interpolateColor(startColor, centerColor, clampedFraction * 2f);
        } else {
            return interpolateColor(centerColor, endColor, (clampedFraction - 0.5f) * 2f);
        }
    }

    private int interpolateColor(int color1, int color2, float fraction) {
        float r = Color.red(color1) + (Color.red(color2) - Color.red(color1)) * fraction;
        float g = Color.green(color1) + (Color.green(color2) - Color.green(color1)) * fraction;
        float b = Color.blue(color1) + (Color.blue(color2) - Color.blue(color1)) * fraction;
        return Color.rgb((int) r, (int) g, (int) b);
    }

    public NewSpeedometer(Context context) {
        this(context, null);
    }

    public NewSpeedometer(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public NewSpeedometer(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
        initAttributeSet(context, attrs);
    }

    @Override
    protected void defaultGaugeValues() {
        super.setTextColor(0xFFFFFFFF);
        super.setValueTextColor(0xFFFFFFFF);
        super.setUnitTextColor(0xFFFFFFFF);

        super.setValueTextSize(dpTOpx(60f));
        super.setUnitTextSize(dpTOpx(20f));

        super.setValueTextFormat((byte) 0);
        super.setValueTextPosition(Position.CENTER);
        Typeface typeface = ResourcesCompat.getFont(getContext(), R.font.montserrat_bold);
        super.setSpeedTextTypeface(typeface);
    }

    @Override
    protected void defaultSpeedometerValues() {
        super.setIndicator(new NoIndicator(getContext())
                .setIndicatorWidth(dpTOpx(48f))
                .setIndicatorColor(0x36ffffff));

        super.setTextSize(20f);
        super.setBackgroundCircleColor(0x00FFFFFF);
        super.setSpeedometerWidth(dpTOpx(26.5f));
        super.setMaxValue(220);
    }

    private void init() {
        speedometerPaint.setStyle(Paint.Style.STROKE);
        speedometerTopArcPaint.setStyle(Paint.Style.STROKE);
        speedometerLightArcPaint.setStyle(Paint.Style.STROKE);
        backgroundArcPaint.setStyle(Paint.Style.STROKE);

//        speedometerPaint.setStrokeCap(Paint.Cap.ROUND);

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
        
        int ind = a.getInt(R.styleable.Device_dd_indicator, -1);
        if (ind != -1) {
            setIndicator(com.matvappstudio.obdapp.dashboarddevices.components.Indicators.Indicator.Indicators.values()[ind]);
        }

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

        float risk = getRingWidth() * 2.45f + getPadding();
        speedometerRect.set(risk, risk, getSize() - risk, getSize() - risk);

        float risk2 = getRingWidth() * 0.32f;
        speedometerTopArc.set(risk2, risk2, getSize() - risk2, getSize() - risk2);

        float risk3 = getRingWidth() * 1.38f;
        speedometerLightArc.set(risk3, risk3, getSize() - risk3, getSize() - risk3);

        super.setValueTextSize(w / 5);
        super.setUnitTextSize(w / 15);

        updateRadial();
        updateBackgroundBitmap();
    }

    private void initDraw() {
        speedometerPaint.setStrokeCap(Paint.Cap.ROUND);
        speedometerPaint.setStrokeWidth(getRingWidth() * 0.35f);
        speedometerPaint.setShader(updateSweep());

        speedometerTopArcPaint.setStrokeCap(Paint.Cap.ROUND);
        speedometerTopArcPaint.setStrokeWidth(getRingWidth() * 0.28f);
        speedometerTopArcPaint.setShader(updateSweepForTopArc());

        backgroundArcPaint.setStrokeCap(Paint.Cap.ROUND);
        backgroundArcPaint.setStrokeWidth(getRingWidth() * 0.28f);
        backgroundArcPaint.setColor(Color.parseColor("#2F3E3C"));

//        speedometerLightArcPaint.setStrokeWidth(getRingWidth() * 2.85f);
//        speedometerLightArcPaint.setShader(updateSweepForWhiteArc());
        updateBackgroundBitmap();

        smallMarkPaint.setColor(Color.parseColor("#2F3E3C"));
        middleMarkPaint.setColor(Color.parseColor("#2F3E3C"));
        bigMarkPaint.setColor(Color.parseColor("#2F3E3C"));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        initDraw();
        super.onDraw(canvas);

        float totalSweep = getEndDegree() - getStartDegree();
        float currentSweep = getOffsetSpeed() * totalSweep;

        // 1. Draw background inactive arc
        canvas.drawArc(speedometerTopArc, getStartDegree(), totalSweep, false, backgroundArcPaint);

        // 2. Draw active part (with fixed gradient shader)
        canvas.drawArc(speedometerTopArc, getStartDegree(), currentSweep, false, speedometerTopArcPaint);

        drawIndicator(canvas);
        drawSpeedUnitText(canvas);
    }

    @Override
    protected void updateBackgroundBitmap() {
        Canvas c = createBackgroundBitmapCanvas();
//        initDraw();

        smallMarkPath.reset();
        smallMarkPath.moveTo(getSize() * .5f, getPadding());
        smallMarkPath.lineTo(getSize() * .5f, getPadding() + getSize() / 50f);

        middleMarkPath.reset();
        middleMarkPath.moveTo(getSize() * .5f, 25);
        middleMarkPath.lineTo(getSize() * .5f, 25 + getSize() / 35f);

        bigMarkPath.reset();
        bigMarkPath.moveTo(getSize() * .5f, 25);
        bigMarkPath.lineTo(getSize() * .5f, 25 + getSize() / 15f);


        c.save();
        c.rotate(90f + getStartDegree(), getSize() * .5f, getSize() * .5f);

        float everyDegree = (getEndDegree() - getStartDegree()) / ((getTickNumber() - 1) * 10);
        float everyTick = (getEndDegree() - getStartDegree()) / (getTickNumber() - 1) / 2;


        int drawedBigMarks = 0;
        int drawedMarks = 0;
        for (float i = getStartDegree(); i < getEndDegree() + everyDegree; i += everyDegree) {
//        for (int i = 0; i < getTickNumber(); i++) {
            if (i != getStartDegree())
                c.rotate(everyDegree, getSize() * .5f, getSize() * .5f);

//            if (drawedMarks == ((getTickNumber() - 1) * 10) - 20) {
//                middleMarkPaint.setColor(Color.parseColor("#D50000"));
//                smallMarkPaint.setColor(Color.parseColor("#A1D50000"));
//            }

            if ((i - getStartDegree()) % everyTick != 0) {

//                c.drawPath(smallMarkPath, smallMarkPaint);

            } else {
                drawedBigMarks++;
                float position = getDegreeAtSpeed(getCurrentSpeed());

                int markColor;
                if (useMultiColorGradient) {
                    float fraction = (i - getStartDegree()) / (getEndDegree() - getStartDegree());
                    markColor = getGradientColor(fraction);
                } else {
                    markColor = ResourcesCompat.getColor(getResources(), R.color.colorAccent, null);
                }

                if (drawedBigMarks % 2 == 0) {
                    if (i <= position && position > getStartDegree()) {
                        middleMarkPaint.setColor(markColor);
                    } else {
                        middleMarkPaint.setColor(Color.parseColor("#2F3E3C"));
                    }
                    c.drawPath(middleMarkPath, middleMarkPaint);
                } else {

                    if (i <= position && position > getStartDegree()) {
                        bigMarkPaint.setColor(markColor);
                    } else {
                        bigMarkPaint.setColor(Color.parseColor("#2F3E3C"));
                    }
                    c.drawPath(bigMarkPath, bigMarkPaint);

                }
            }

            drawedMarks++;
        }
        c.restore();

//        if (getTickNumber() > 0)
//            drawTicks(c);
//        else
//            drawDefMinMaxSpeedPosition(c);
    }

    private SweepGradient updateSweepForTopArc() {
        int startColor = ResourcesCompat.getColor(getResources(), R.color.colorAccent, null);
        int centerColor = ResourcesCompat.getColor(getResources(), R.color.colorAccentSecondary, null);
        int endColor = ResourcesCompat.getColor(getResources(), R.color.colorRed, null);
        int bgColor = Color.parseColor("#2F3E3C");

        float totalSweep = getEndDegree() - getStartDegree();
        // Offset for the gradient to prevent bleed-through due to ROUND caps
        float offsetDeg = 2f; 
        float offsetFraction = offsetDeg / 360f;
        float fullArcFraction = totalSweep / 360f;
        
        int[] colors;
        float[] positions;

        if (useMultiColorGradient) {
            colors = new int[]{startColor, startColor, centerColor, endColor, bgColor, bgColor};
            positions = new float[]{0f, offsetFraction, offsetFraction + fullArcFraction * 0.5f, offsetFraction + fullArcFraction, offsetFraction + fullArcFraction + 0.001f, 1f};
        } else {
            colors = new int[]{startColor, startColor, bgColor, bgColor};
            positions = new float[]{0f, offsetFraction + fullArcFraction, offsetFraction + fullArcFraction + 0.001f, 1f};
        }

        SweepGradient sweepGradient = new SweepGradient(getSize() * .5f, getSize() * .5f, colors, positions);

        Matrix matrix = new Matrix();
        // Rotate gradient to start slightly BEFORE the arc starts
        matrix.postRotate(getStartDegree() - offsetDeg, getSize() * .5f, getSize() * .5f);
        sweepGradient.setLocalMatrix(matrix);
        return sweepGradient;
    }

    private SweepGradient updateSweep() {
        int startColor = Color.parseColor("#FF4D00");
        int color2 = Color.parseColor("#FF4D00");

        int inactiveColorStart = Color.parseColor("#2F3E3C");
        int inactiveColorEnd = Color.parseColor("#2F3E3C");

        float position = getOffsetTacho() * (getEndDegree() - (getStartDegree() - 7f)) / 360f;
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

    public int getSpeedometerColor() {
        return speedometerColor;
    }

    public void setSpeedometerColor(int speedometerColor) {
        this.speedometerColor = speedometerColor;
        invalidate();
    }

    public int getPointerColor() {
        return pointerColor;
    }

    public void setPointerColor(int pointerColor) {
        this.pointerColor = pointerColor;
        pointerPaint.setColor(pointerColor);
        updateRadial();
        invalidate();
    }

    public int getCenterCircleColor() {
        return circlePaint.getColor();
    }

    /**
     * change the color of the center circle (if exist),
     * <b>this option is not available for all Speedometers</b>.
     *
     * @param centerCircleColor new color.
     */
    public void setCenterCircleColor(int centerCircleColor) {
        circlePaint.setColor(centerCircleColor);
        if (!isAttachedToWindow())
            return;
        invalidate();
    }

    public boolean isWithPointer() {
        return withPointer;
    }

    /**
     * enable to draw circle pointer on speedometer arc.<br>
     * this will not make any change for the Indicator.
     *
     * @param withPointer true: draw the pointer,
     *                    false: don't draw the pointer.
     */
    public void setWithPointer(boolean withPointer) {
        this.withPointer = withPointer;
        if (!isAttachedToWindow())
            return;
        invalidate();
    }

    /**
     * this Speedometer doesn't use this method.
     *
     * @return {@code Color.TRANSPARENT} always.
     */
    @Deprecated
    @Override
    public int getLowSpeedColor() {
        return 0;
    }

    /**
     * this Speedometer doesn't use this method.
     *
     * @param lowSpeedColor nothing.
     */
    @Deprecated
    @Override
    public void setLowSpeedColor(int lowSpeedColor) {
    }

    /**
     * this Speedometer doesn't use this method.
     *
     * @return {@code Color.TRANSPARENT} always.
     */
    @Deprecated
    @Override
    public int getMediumSpeedColor() {
        return 0;
    }

    /**
     * this Speedometer doesn't use this method.
     *
     * @param mediumSpeedColor nothing.
     */
    @Deprecated
    @Override
    public void setMediumSpeedColor(int mediumSpeedColor) {
    }

    /**
     * this Speedometer doesn't use this method.
     *
     * @return {@code Color.TRANSPARENT} always.
     */
    @Deprecated
    @Override
    public int getHighSpeedColor() {
        return 0;
    }

    /**
     * this Speedometer doesn't use this method.
     *
     * @param highSpeedColor nothing.
     */
    @Deprecated
    @Override
    public void setHighSpeedColor(int highSpeedColor) {
    }
}
