package com.iotnhom6.myrobotapp.Main;

import android.graphics.PointF;
import android.util.Log;

import com.google.gson.Gson;
import com.iotnhom6.myrobotapp.Model.BluetoothModel;
import com.iotnhom6.myrobotapp.Model.MapModel;
import com.iotnhom6.myrobotapp.Model.RobotModel;

import javax.inject.Inject; // Đảm bảo đã import

public class MainPresenter implements MainContract.Presenter {
    private MainContract.View view;
    private BluetoothModel bluetoothModel;
    private MapModel mapModel;
    private Gson gson = new Gson();

    private int autoState = 0;
    private PointF autoTarget;

    private boolean isShowSeekBarGroup = false;
    private boolean isSettingCompass = false;

    // SỬA LỖI: Thêm @Inject vào constructor
    @Inject
    public MainPresenter(BluetoothModel bluetoothModel, MapModel mapModel) {
        this.bluetoothModel = bluetoothModel;
        this.mapModel = mapModel;
    }

    @Override
    public void setView(MainContract.View view) {
        this.view = view;
    }

    @Override
    public void connectToBluetooth(String address) {
        // ... (code còn lại giữ nguyên)
        if (!bluetoothModel.hasBluetoothSupport()) {
            if(view != null) view.updateMessage("Thiết bị không hỗ trợ Bluetooth.");
            return;
        }
        bluetoothModel.connectToDevice(address,
                new BluetoothModel.ConnectionCallBack() {
                    @Override
                    public void onSuccess() {
                        if (view != null) {
                            view.setStatusButtonBT(true);
                            view.updateMessage("Kết nối Bluetooth thành công.");
                        }
                    }

                    @Override
                    public void onFailure(String message) {
                        if (view != null) {
                            view.setStatusButtonBT(false);
                            view.updateMessage("Lỗi kết nối: " + message);
                        }
                    }
                },
                new BluetoothModel.MessageCallBack() {
                    @Override
                    public void onMessageReceived(String message) {
                        try {
                            RobotModel robotModel = gson.fromJson(message, RobotModel.class);
                            if (robotModel != null) {
                                onDataReceived(robotModel);
                            }
                        } catch (Exception e) {
                            Log.e("MainPresenter", "Lỗi phân tích JSON: " + e.getMessage());
                        }
                    }

                    @Override
                    public void onError(String message) {
                        if (view != null) {
                            view.updateMessage("Lỗi Bluetooth: " + message);
                        }
                    }
                });
    }

    @Override
    public void disconnectBluetooth() {
        bluetoothModel.disconnect();
    }

    @Override
    public void sendData(String data) {
        if (autoState == 0) {
            bluetoothModel.sendData(data);
        }
    }

    @Override
    public boolean isConnected() {
        if (!bluetoothModel.hasBluetoothSupport()) return false;
        return bluetoothModel.isConnected();
    }

    @Override
    public void goToTarget(PointF target) {
        if (view == null) return;
        if (autoState != 0) {
            view.updateMessage("Lỗi: Robot đang bận!");
            return;
        }
        this.autoTarget = target;
        this.autoState = 1;
        view.updateMessage("Bắt đầu tự hành...");
    }

    @Override
    public void onDataReceived(RobotModel robotModel) {
        if (mapModel != null) {
            mapModel.updateRobotModel(robotModel);
        }
        if (view != null) {
            view.updateData(robotModel);
        }

        if (autoState == 0) return;

        PointF currentPos = new PointF(mapModel.getRobotModel().getFloatX(), mapModel.getRobotModel().getFloatY());

        if (autoTarget == null) return;

        float khoangCachPhiaTruoc = robotModel.getSonicValue() != null ? robotModel.getSonicValue().getFront() : 0;
        boolean coVatCan = (khoangCachPhiaTruoc < 20 && khoangCachPhiaTruoc > 0);

        if (coVatCan) {
            bluetoothModel.sendData("S");
            if(view != null) view.updateMessage("Đã dừng! Gặp vật cản. Đang chờ...");
            autoState = 2;
            return;
        }

        if (autoState == 2 && !coVatCan) {
            if(view != null) view.updateMessage("Vật cản đã hết! Tiếp tục di chuyển...");
            autoState = 1;
        }

        if (autoState == 1) {
            float distance = (float) Math.hypot(autoTarget.x - currentPos.x, autoTarget.y - currentPos.y);
            if (distance < 15.0) {
                bluetoothModel.sendData("S");
                if(view != null) view.updateMessage("Đã đến mục tiêu!");
                autoState = 0;
                autoTarget = null;
                return;
            }

            double targetAngle = Math.toDegrees(Math.atan2(autoTarget.y - currentPos.y, autoTarget.x - currentPos.x));
            double currentAngle = robotModel.getAngle();

            double angleDiff = targetAngle - currentAngle;
            while (angleDiff <= -180) angleDiff += 360;
            while (angleDiff > 180) angleDiff -= 360;

            if (Math.abs(angleDiff) > 10) {
                if (angleDiff > 0) {
                    bluetoothModel.sendData("L");
                } else {
                    bluetoothModel.sendData("R");
                }
            } else {
                bluetoothModel.sendData("F");
            }
        }
    }

    @Override
    public boolean isShowSeekBaGroup() {
        return isShowSeekBarGroup;
    }

    @Override
    public void setIsShowSeekBarGroup(boolean isShow) {
        this.isShowSeekBarGroup = isShow;
    }

    @Override
    public boolean isSettingCompass() {
        return isSettingCompass;
    }

    @Override
    public void setSettingCompass(boolean isSetting) {
        this.isSettingCompass = isSetting;
    }

    @Override
    public void resetMap() {
        if (mapModel != null) {
            mapModel.resetMap();
            if (view != null) {
                view.updateData(null);
            }
        }
    }

    @Override
    public MapModel getMapModel() {
        return mapModel;
    }
}