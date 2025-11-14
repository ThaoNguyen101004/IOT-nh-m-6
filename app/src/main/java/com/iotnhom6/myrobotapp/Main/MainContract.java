package com.iotnhom6.myrobotapp.Main;

import android.graphics.PointF;

import com.iotnhom6.myrobotapp.Model.MapModel;
import com.iotnhom6.myrobotapp.Model.RobotModel;

public interface MainContract {
    interface View {
        void updateMessage(String message);
        void updateData(RobotModel robotModel);
        void setStatusButtonBT(boolean isConnected);
        void showInfo(String info);
        void updateButtonCalib(boolean isCalib);
        PointF getMapViewCoordinates();
    }

    interface Presenter {
        void setView(View view);
        void connectToBluetooth(String address);
        void disconnectBluetooth();
        void sendData(String data);
        void onDataReceived(RobotModel robotModel);
        boolean isConnected();
        void goToTarget(PointF target);

        boolean isShowSeekBaGroup();
        void setIsShowSeekBarGroup(boolean isShow);
        boolean isSettingCompass();
        void setSettingCompass(boolean isSetting);
        void resetMap();

        // THÊM PHƯƠNG THỨC NÀY
        MapModel getMapModel();
    }
}