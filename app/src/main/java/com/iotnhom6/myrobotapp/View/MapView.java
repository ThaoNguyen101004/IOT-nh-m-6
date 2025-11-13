package com.iotnhom6.myrobotapp.View;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

// SỬA LẠI IMPORT
import com.iotnhom6.myrobotapp.Model.MapModel;
import com.iotnhom6.myrobotapp.R;

public class MapView extends View {
    private Paint paint;
    private PaintType paintType = PaintType.NORMAL;
    private MapModel mapModel;
    private Bitmap car;
    private float x = 0, y = 0, angle = 0;
    private float alpha = 1;

    public MapView(Context context) {
        super(context);
        init(context);
    }

    public MapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public MapView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        paint = new Paint();
        paint.setAntiAlias(true);
        mapModel = new MapModel(context);
        car = BitmapFactory.decodeResource(getResources(), R.drawable.car);
        car = Bitmap.createScaledBitmap(car, 60, 60, true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        mapModel.draw(canvas, paint, paintType, x, y);
        drawCar(canvas);
    }

    private void drawCar(Canvas canvas) {
        Matrix matrix = new Matrix();
        matrix.postRotate(angle + 90, car.getWidth() / 2, car.getHeight() / 2);
        matrix.postTranslate(x - car.getWidth() / 2, y - car.getHeight() / 2);
        paint.setColor(0xFF000000);
        canvas.drawBitmap(car, matrix, paint);
    }

    public void updateRobot(float dis, float angle) {
        this.angle = angle;
        float dis_m = dis * alpha;
        x += (float) (dis_m * Math.cos(Math.toRadians(angle)));
        y += (float) (dis_m * Math.sin(Math.toRadians(angle)));
        mapModel.addPoint(x, y);
        invalidate();
    }

    public void clearMap() {
        x = 0;
        y = 0;
        mapModel.clear();
        invalidate();
    }

    public void setPaintType(PaintType type) {
        paintType = type;
        invalidate();
    }

    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    public PointF getCurrentCoordinates() {
        return new PointF(this.x, this.y);
    }
}