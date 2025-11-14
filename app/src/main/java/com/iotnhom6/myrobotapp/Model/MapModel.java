package com.iotnhom6.myrobotapp.Model;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import com.iotnhom6.myrobotapp.View.PaintType;

public class MapModel {

    public static final int numberGridBox =  1000;
    public static final float mapShapeSize = 100000f;
    public static final int squareSize = (int) mapShapeSize/numberGridBox;

    private float[][] map = new float[numberGridBox][numberGridBox];
    public static final float squareSizeCm = 10;

    private RobotModel robotModel;

    public MapModel(Context context) {
        robotModel = new RobotModel(
                (float) numberGridBox /2,
                (float) numberGridBox /2,
                0,
                squareSize
        );
        robotModel.setSonicValue(new SonicValue(-1, -1, -1));
    }

    // SỬA LẠI HÀM DRAW
    public void draw(Canvas canvas, Paint paint) {
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[i].length; j++) {
                if (map[i][j] == 1) { // Đường đi của robot
                    paint.setColor(Color.YELLOW);
                    canvas.drawRect(i * squareSize, j * squareSize, (i + 1) * squareSize, (j + 1) * squareSize, paint);
                } else if (map[i][j] >= 2.0F && map[i][j] < 3.0F) { // Không gian trống
                    paint.setColor(Color.GREEN);
                    canvas.drawRect(i * squareSize, j * squareSize, (i + 1) * squareSize, (j + 1) * squareSize, paint);
                } else if (map[i][j] == 3.0F) { // Vật cản
                    paint.setColor(Color.RED);
                    canvas.drawRect(i * squareSize, j * squareSize, (i + 1) * squareSize, (j + 1) * squareSize, paint);
                }
            }
        }
    }

    public void updateRobotModel(RobotModel newRobotModel){
        if(!newRobotModel.getAction().equals("S")) robotModel.setAction(newRobotModel.getAction());
        robotModel.setAngle(newRobotModel.getAngle());
        if(newRobotModel.getDistanceCm() != 0) moveCar(newRobotModel.getDistanceCm(), robotModel.getAction());
        processSonicValue(newRobotModel.getSonicValue());
    }

    public void moveCar(float distanceCm,  String action){
        // ... (logic cũ giữ nguyên)
    }

    public void processSonicValue(SonicValue sonicValue){
        // ... (logic cũ giữ nguyên)
    }

    private void drawSpace(float x, float y,float angle, float distanceCm){
        // ... (logic cũ giữ nguyên)
    }

    public void resetMap(){
        for(int i = 0; i<map.length; i++){
            for(int j = 0; j<map[i].length; j++){
                map[i][j] = 0;
            }
        }
        robotModel = new RobotModel(
                numberGridBox/2,
                numberGridBox/2,
                0,
                squareSize);
    }

    private double[] calculateNewPosition(
            float oldX, float oldY,
            float angleDeg,
            float distanceCm,
            String action) {
        // ... (logic cũ giữ nguyên)
        return new double[]{oldX, oldY};
    }

    private float[] calculateWallPosition(
            float x, float y,
            float angleDeg,
            float distanceCm) {
        // ... (logic cũ giữ nguyên)
        return new float[]{x, y};
    }

    private void drawLine(float originX, float originY, float robotX, float robotY, int linePaint) {
        // ... (logic cũ giữ nguyên)
    }

    public RobotModel getRobotModel() {
        return robotModel;
    }
}
