package com.iotnhom6.myrobotapp.Model;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.core.app.ActivityCompat;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collections;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BluetoothModel {
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private BluetoothAdapter bluetoothAdapter;
    private BluetoothSocket bluetoothSocket;
    private OutputStream outputStream;
    private InputStream inputStream;
    private boolean isListening;
    private Context context;

    // SỬA LẠI: Hàm khởi tạo tự lấy BluetoothAdapter
    public BluetoothModel(Context context) {
        this.context = context;
        this.bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    }

    // THÊM: Hàm kiểm tra hỗ trợ Bluetooth
    public boolean hasBluetoothSupport() {
        return bluetoothAdapter != null;
    }

    public Set<BluetoothDevice> getPairedDevices() {
        if (!hasBluetoothSupport() || !bluetoothAdapter.isEnabled()) {
            return Collections.emptySet(); // Trả về danh sách rỗng, không gây crash
        }
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            Log.e("Bluetooth", "Permission not granted for BLUETOOTH_CONNECT");
            return Collections.emptySet();
        }
        return bluetoothAdapter.getBondedDevices();
    }

    public void connectToDevice(String deviceAddress, ConnectionCallBack callBack, MessageCallBack messageCallBack) {
        if (!hasBluetoothSupport()) {
            callBack.onFailure("Device does not support Bluetooth");
            return;
        }
        executorService.execute(() -> {
            try {
                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                     new Handler(Looper.getMainLooper()).post(() -> callBack.onFailure("Permission not granted"));
                    return;
                }
                BluetoothDevice device = bluetoothAdapter.getRemoteDevice(deviceAddress);
                bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID);
                bluetoothSocket.connect();
                outputStream = bluetoothSocket.getOutputStream();
                inputStream = bluetoothSocket.getInputStream();
                new Handler(Looper.getMainLooper()).post(callBack::onSuccess);
                startListening(messageCallBack);
            } catch (IOException e) {
                closeSocket();
                new Handler(Looper.getMainLooper()).post(() -> callBack.onFailure("ConnectionFail " + e.getMessage()));
            }
        });
    }

    public void closeSocket() {
        try {
            if (bluetoothSocket != null) {
                bluetoothSocket.close();
            }
        } catch (IOException e) {
            Log.e("Bluetooth", "Error closing socket", e);
        }
    }

    public void sendData(String data) {
        if (!isConnected()) return;
        executorService.execute(() -> {
            try {
                outputStream.write(data.getBytes());
            } catch (IOException e) {
                Log.e("Bluetooth", "Error sending data", e);
            }
        });
    }

    private void startListening(MessageCallBack messageCallBack) {
        isListening = true;
        new Thread(() -> {
            byte[] buffer = new byte[1024];
            int bytes;
            while (isListening) {
                try {
                    if (inputStream != null && inputStream.available() > 0) {
                        bytes = inputStream.read(buffer);
                        String incomingMessage = new String(buffer, 0, bytes);
                        new Handler(Looper.getMainLooper()).post(() -> messageCallBack.onMessageReceived(incomingMessage));
                    }
                } catch (IOException e) {
                    isListening = false;
                    new Handler(Looper.getMainLooper()).post(() -> messageCallBack.onError("Error reading message: " + e.getMessage()));
                    break; 
                }
            }
        }).start();
    }

    public void disconnect() {
        isListening = false;
        closeSocket();
    }

    public boolean isConnected() {
        return bluetoothSocket != null && bluetoothSocket.isConnected();
    }

    public interface ConnectionCallBack {
        void onSuccess();
        void onFailure(String message);
    }

    public interface MessageCallBack {
        void onMessageReceived(String message);
        void onError(String message);
    }
}
