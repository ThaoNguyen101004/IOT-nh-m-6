package com.iotnhom6.myrobotapp.Main;

import android.graphics.PointF;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider; // THÊM VÀO
import android.os.Bundle;
import com.iotnhom6.myrobotapp.Model.RobotModel;
import com.iotnhom6.myrobotapp.R;
import com.iotnhom6.myrobotapp.View.MapView;
import android.content.Intent;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.HashMap;
import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity implements MainContract.View {

    private MainViewModel viewModel;
    private MainContract.Presenter presenter;

    ImageButton imageButtonBT, imageButtonSetting, imageButtonDelete, imageButtonStop,
            imageButtonInfo, imageButtonLocation, imageButtonCalib, imageButtonForward,
            imageButtonBackward, imageButtonLeft, imageButtonRight, imageButtonMusic;
    SeekBar seekBarDelta, seekBarSpeed;
    TextView textViewMessage;
    MapView mapView;

    private Switch switchMode;
    private LinearLayout layoutRecordMode, layoutRunMode;
    private EditText editLocationName;
    private Button btnMarkLocation;
    private ListView listViewLocations;

    private HashMap<String, PointF> savedLocations = new HashMap<>();
    private ArrayAdapter<String> locationAdapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // SỬA LẠI: Lấy Presenter từ ViewModel
        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        presenter = viewModel.presenter;
        presenter.setView(this); // Thiết lập View cho Presenter

        init();
        onClick();
        onTouch();

        initNewUI();
        setupNewUIListeners();
    }

    // ... (các hàm còn lại giữ nguyên)

    private void init() {
        imageButtonBT = findViewById(R.id.imageButtonBT);
        imageButtonSetting = findViewById(R.id.imageButtonSetting);
        imageButtonDelete = findViewById(R.id.imageButtonDelete);
        imageButtonStop = findViewById(R.id.imageButtonStop);
        imageButtonInfo = findViewById(R.id.imageButtonInfo);
        imageButtonLocation = findViewById(R.id.imageButtonLocation);
        imageButtonCalib = findViewById(R.id.imageButtonCalib);
        imageButtonForward = findViewById(R.id.imageButtonForward);
        imageButtonBackward = findViewById(R.id.imageButtonBackward);
        imageButtonLeft = findViewById(R.id.imageButtonLeft);
        imageButtonRight = findViewById(R.id.imageButtonRight);
        imageButtonMusic = findViewById(R.id.imageButtonMusic);
        seekBarDelta = findViewById(R.id.seekBarDelta);
        seekBarSpeed = findViewById(R.id.seekBarSpeed);
        textViewMessage = findViewById(R.id.textViewMessage);
        mapView = findViewById(R.id.mapView);

        seekBarDelta.setProgress(100 + (-14));
        seekBarSpeed.setProgress(120);
    }

    private void onClick() {
        imageButtonBT.setOnClickListener(v -> {
            Intent intent = new Intent(this, com.iotnhom6.myrobotapp.DevicePicking.PickDeviceActivity.class);
            startActivityForResult(intent, 1);
        });

        imageButtonSetting.setOnClickListener(v -> {
            Intent intent = new Intent(this, com.iotnhom6.myrobotapp.Setting.SettingActivity.class);
            startActivity(intent);
        });

        imageButtonDelete.setOnClickListener(v -> {
            mapView.clearMap();
            presenter.sendData("D");
        });

        imageButtonStop.setOnClickListener(v -> {
            presenter.sendData("S");
        });

        imageButtonCalib.setOnClickListener(v -> {
            presenter.sendData("calculatingCalibration");
        });

        imageButtonMusic.setOnClickListener(v -> {
            presenter.sendData("M");
        });

        seekBarDelta.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    presenter.sendData("Delta_speed" + (progress - 100));
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekBarSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if(fromUser){
                    presenter.sendData("Speed" + progress);
                }
            }
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void onTouch() {
        imageButtonForward.setOnTouchListener((v, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                presenter.sendData("F");
            } else if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                presenter.sendData("S");
            }
            return true;
        });
        imageButtonBackward.setOnTouchListener((v, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                presenter.sendData("B");
            } else if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                presenter.sendData("S");
            }
            return true;
        });
        imageButtonLeft.setOnTouchListener((v, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                presenter.sendData("L");
            } else if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                presenter.sendData("S");
            }
            return true;
        });
        imageButtonRight.setOnTouchListener((v, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                presenter.sendData("R");
            } else if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                presenter.sendData("S");
            }
            return true;
        });
    }

    @Override
    public void updateMessage(String message) {
        runOnUiThread(() -> {
            textViewMessage.setText(message);
        });
    }

    @Override
    public void updateData(RobotModel robotModel) {
        runOnUiThread(() -> {
            mapView.updateRobot(robotModel.getDistanceCm(), robotModel.getAngle());
        });
    }

    @Override
    public void setStatusButtonBT(boolean isConnected) {
        runOnUiThread(() -> {
            if (isConnected) {
                imageButtonBT.setBackgroundResource(R.drawable.baseline_bluetooth_connected_24);
            } else {
                imageButtonBT.setBackgroundResource(R.drawable.baseline_bluetooth_disabled_24);
            }
        });
    }

    @Override
    public void showInfo(String info) {}

    @Override
    public void updateButtonCalib(boolean isCalib) {}

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if (resultCode == RESULT_OK) {
                String address = data.getStringExtra("address");
                presenter.connectToBluetooth(address);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        presenter.disconnectBluetooth();
    }

    @Override
    public PointF getMapViewCoordinates() {
        return mapView.getCurrentCoordinates();
    }

    private void initNewUI() {
        switchMode = findViewById(R.id.switchMode);
        layoutRecordMode = findViewById(R.id.layoutRecordMode);
        layoutRunMode = findViewById(R.id.layoutRunMode);
        editLocationName = findViewById(R.id.editLocationName);
        btnMarkLocation = findViewById(R.id.btnMarkLocation);
        listViewLocations = findViewById(R.id.listViewLocations);

        locationAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>(savedLocations.keySet()));
        listViewLocations.setAdapter(locationAdapter);
    }

    private void setupNewUIListeners() {
        switchMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                layoutRecordMode.setVisibility(View.GONE);
                layoutRunMode.setVisibility(View.VISIBLE);
                setManualControlsVisibility(View.GONE);
            } else {
                layoutRecordMode.setVisibility(View.VISIBLE);
                layoutRunMode.setVisibility(View.GONE);
                setManualControlsVisibility(View.VISIBLE);
            }
        });

        btnMarkLocation.setOnClickListener(v -> {
            String name = editLocationName.getText().toString();
            if (name.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên vị trí", Toast.LENGTH_SHORT).show();
                return;
            }

            PointF currentPos = mapView.getCurrentCoordinates();
            savedLocations.put(name, currentPos);

            locationAdapter.clear();
            locationAdapter.addAll(savedLocations.keySet());
            locationAdapter.notifyDataSetChanged();

            editLocationName.setText("");
            Toast.makeText(this, "Đã lưu: " + name, Toast.LENGTH_SHORT).show();
        });

        listViewLocations.setOnItemClickListener((parent, view, position, id) -> {
            String locationName = (String) parent.getItemAtPosition(position);
            PointF targetPos = savedLocations.get(locationName);

            if (targetPos != null && presenter.isConnected()) {
                presenter.goToTarget(targetPos);
                updateMessage("Đã nhận lệnh: " + locationName);
            } else if (!presenter.isConnected()) {
                Toast.makeText(this, "Chưa kết nối Bluetooth!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setManualControlsVisibility(int visibility) {
        imageButtonForward.setVisibility(visibility);
        imageButtonBackward.setVisibility(visibility);
        imageButtonLeft.setVisibility(visibility);
        imageButtonRight.setVisibility(visibility);
    }
}