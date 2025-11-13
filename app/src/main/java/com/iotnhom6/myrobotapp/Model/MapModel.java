package com.iotnhom6.myrobotapp.Model;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.Log;
import com.iotnhom6.myrobotapp.View.PaintType; // Thêm import này

public class MapModel {

    public static final int numberGridBox =  1000;
    public static final float mapShapeSize = 100000f;
    public static final int squareSize = (int) mapShapeSize/numberGridBox;

    private float deltaPaint = 0.15F;
    private float[][] map = new float[numberGridBox][numberGridBox];
    public static final float squareSizeCm = 10;

    private RobotModel robotModel;

    // SỬA: Thêm Context vào constructor
    public MapModel(Context context) {
        robotModel = new RobotModel(
                (float) numberGridBox /2,
                (float) numberGridBox /2,
                0,
                squareSize
        );
        robotModel.setSonicValue(new SonicValue(-1, -1, -1));
    }

    // --- CÁC PHƯƠNG THỨC GIẢ ĐỂ FIX LỖI BIÊN DỊCH ---
    public void draw(Canvas canvas, Paint paint, PaintType paintType, float x, float y) {
        // TODO: Cài đặt logic vẽ bản đồ tại đây
    }

    public void addPoint(float x, float y) {
        // TODO: Cài đặt logic thêm điểm vào bản đồ tại đây
    }

    public void clear() {
        // TODO: Cài đặt logic xóa bản đồ tại đây
        resetMap(); // Tận dụng hàm đã có
    }
    // --- KẾT THÚC PHƯƠN THỨC GIẢ ---


    public void setRobotAngle(float angle){
        robotModel.setAngle(angle);
    }

    public void updateRobotModel(RobotModel newRobotModel){
        if(!newRobotModel.getAction().equals("S")) robotModel.setAction(newRobotModel.getAction());
        robotModel.setAngle(newRobotModel.getAngle());
        if(newRobotModel.getDistanceCm() != 0)moveCar(newRobotModel.getDistanceCm(), robotModel.getAction());
        processSonicValue(newRobotModel.getSonicValue());
    }

    public void moveCar(float distanceCm,  String action){
        float[] oldPosition = new float[] { robotModel.getFloatX(), robotModel.getFloatY()};
        Log.i("fix_delta", "1.distanceCm " + distanceCm);
        Log.i("fix_delta", "2.oldPosition: " + robotModel.getFloatX() + " Y: " + robotModel.getFloatY());

        double[] newPosition = calculateNewPosition(
                robotModel.getFloatX(), robotModel.getFloatY(),
                robotModel.getAngle(), distanceCm, action);

        robotModel.setFloatX((float) newPosition[0]);
        robotModel.setFloatY((float) newPosition[1]);
        Log.i("fix_delta", "5.New float position x: " + newPosition[0] + " Y: " + newPosition[1]);

        drawLine(oldPosition[0], oldPosition[1],
                robotModel.getFloatX(), robotModel.getFloatY(),
                1);
    }

    public void processSonicValue(SonicValue sonicValue){
        robotModel.setSonicValue(sonicValue);
        if(robotModel.getSonicValue().getLeft() != -1){
            float angle = (robotModel.getAngle() + 270) % 360;
            drawSpace(robotModel.getFloatX(), robotModel.getFloatY(),
                    angle, robotModel.getSonicValue().getLeft());
        }

        if(robotModel.getSonicValue().getRight() != -1){
            float angle = (robotModel.getAngle() + 90) % 360;
            drawSpace(robotModel.getFloatX(), robotModel.getFloatY(),
                    angle, robotModel.getSonicValue().getRight());
        }

        if(robotModel.getSonicValue().getFront() != -1){
            drawSpace(robotModel.getFloatX(), robotModel.getFloatY(),
                    robotModel.getAngle(), robotModel.getSonicValue().getFront());
        }
    }

    private void drawSpace(float x, float y,float angle, float distanceCm){
        float[] wall = calculateWallPosition(
                x, y,
                angle, distanceCm);
        drawLine(x, y,
                wall[0], wall[1],2);

        float[] obstacle = calculateWallPosition(
                wall[0], wall[1],
                angle, squareSizeCm
        );
        float[] obstacleAddHundred = calculateWallPosition(
                obstacle[0], obstacle[1],
                angle, 100
        );
        drawLine(obstacleAddHundred[0], obstacleAddHundred[1],
                obstacle[0], obstacle[1], 0);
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

        double angleRad = Math.toRadians(angleDeg);
        double deltaCmX = (distanceCm * Math.sin(angleRad));
        double deltaCmY =  (distanceCm * Math.cos(angleRad));
        double deltaCellX =  (deltaCmX / MapModel.squareSizeCm);
        double deltaCellY = (deltaCmY / MapModel.squareSizeCm);

        Log.d("fix_delta", "3.deltaCmX: " + deltaCmX + " deltaCmY: " + deltaCmY);
        Log.d("fix_delta", "4.deltaCellX: " + deltaCellX + " deltaCellY: " + deltaCellY);

        double newX = 0, newY = 0;
        if(action.equals("F")){
            newX = oldX + deltaCellX;
            newY = oldY - deltaCellY;
            Log.d("fix_delta", "4.1.newX: " + newX + " newY: " + newY);
            return new double[]{newX, newY};
        }else if(action.equals("B")){
            newX = oldX - deltaCellX;
            newY = oldY + deltaCellY;
            Log.d("fix_delta", "4.1.newX: " + newX + " newY: " + newY);
            return new double[]{newX, newY};
        }else{
            Log.d("WHEN_ROLL", "action: " + action);
            return new double[]{oldX, oldY};
        }
    }

    private float[] calculateWallPosition(
            float x, float y,
            float angleDeg,
            float distanceCm) {
        float angleRad = (float) Math.toRadians(angleDeg);
        float deltaCmX = (float) (distanceCm * Math.sin(angleRad));
        float deltaCmY = (float) (distanceCm * Math.cos(angleRad));
        int deltaCellX =  Math.round(deltaCmX / squareSizeCm);
        int deltaCellY =  Math.round(deltaCmY / squareSizeCm);

        float newX = 0, newY = 0;
        newX = x + deltaCellX;
        newY = y - deltaCellY;
        return new float[]{newX, newY};
    }

    private void drawLine(float originX, float originY, float robotX, float robotY, int linePaint) {
        int x0 = (int) originX;
        int y0 = (int) originY;
        int x1 = (int) robotX;
        int y1 = (int) robotY;

        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        while (true) {
            if (x0 >= 0 && y0 >= 0 && x0 < map.length && y0 < map[0].length) {
                if(linePaint == 1){
                    map[x0][y0] = linePaint;
                    Log.e("VALIDATE_FLOAT", "x0: " + x0 + " y0: " + y0 + " line: " + linePaint);
                }else if(linePaint == 2){
                    if(map[x0][y0] != 1){
                        if(map[x0][y0] >= 2.0F && map[x0][y0] < 3.0F){
                            map[x0][y0] += deltaPaint;
                            if(map[x0][y0] > 3.0F) map[x0][y0] = 3.0F;
                        }else if(map[x0][y0] != 3.F ){
                            map[x0][y0] = 2.1F;
                        }
                    }
                }else if(linePaint == 0){
                  if(map[x0][y0] != 1){
                      if(map[x0][y0] > 4.1F && map[x0][y0] <= 5.0F) {
                          map[x0][y0] -= deltaPaint;
                      }else if(map[x0][y0] >= 2.0F && map[x0][y0] <3.0F){
                          map[x0][y0] -= deltaPaint;
                      }else{
                      }
                  }
                }
            }

            if (x0 == x1 && y0 == y1) break;

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
    }

    public int getNumberGridBox() {
        return numberGridBox;
    }

    public float getMapShapeSize() {
        return mapShapeSize;
    }

    public int getSquareSize() {
        return squareSize;
    }

    public float[][] getMap() {
        return map;
    }

    public void setMap(float[][] map) {
        this.map = map;
    }

    public RobotModel getRobotModel() {
        return robotModel;
    }

    public void setRobotModel(RobotModel robotModel) {
        this.robotModel = robotModel;
    }
}