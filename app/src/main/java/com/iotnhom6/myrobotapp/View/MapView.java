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

import com.iotnhom6.myrobotapp.Model.MapModel;
import com.iotnhom6.myrobotapp.Model.RobotModel;

public class MapView extends View {
    private Paint paint;
    private MapModel mapModel; // SỬA: Không khởi tạo ở đây
    private Bitmap car;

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

    // THÊM: Hàm để nhận MapModel từ bên ngoài
    public void setMapModel(MapModel mapModel) {
        this.mapModel = mapModel;
    }

    private void init(Context context) {
        paint = new Paint();
        paint.setAntiAlias(true);
        // XÓA: mapModel = new MapModel(context);
        car = BitmapFactory.decodeResource(getResources(), android.R.drawable.ic_menu_send);
        car = Bitmap.createScaledBitmap(car, 60, 60, true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // SỬA: Kiểm tra mapModel trước khi vẽ
        if (mapModel != null) {
            mapModel.draw(canvas, paint); // Sửa lại hàm draw trong MapModel
            drawCar(canvas);
        }
    }

    private void drawCar(Canvas canvas) {
        if (mapModel == null || mapModel.getRobotModel() == null) return;

        RobotModel robot = mapModel.getRobotModel();
        float x = robot.getFloatX() * MapModel.squareSize; // Chuyển từ index sang pixel
        float y = robot.getFloatY() * MapModel.squareSize;
        float angle = robot.getAngle();

        Matrix matrix = new Matrix();
        matrix.postRotate(angle + 90, (float) car.getWidth() / 2, (float) car.getHeight() / 2);
        matrix.postTranslate(x - (float) car.getWidth() / 2, y - (float) car.getHeight() / 2);
        paint.setColor(0xFF000000);
        canvas.drawBitmap(car, matrix, paint);
    }

    // XÓA CÁC HÀM NÀY VÌ LOGIC ĐÃ CHUYỂN SANG PRESENTER
    // public void updateRobot(float dis, float angle) { ... }
    // public void clearMap() { ... }
    // public PointF getCurrentCoordinates() { ... }
}
