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
import androidx.lifecycle.ViewModelProvider;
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

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        presenter = viewModel.presenter;
        presenter.setView(this);

        init();

        if (presenter.getMapModel() != null) {
            mapView.setMapModel(presenter.getMapModel());
        }

        onClick();
        onTouch();

        initNewUI();
        setupNewUIListeners();
    }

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
            presenter.resetMap();
            mapView.invalidate(); // Yêu cầu vẽ lại bản đồ trống
        });

        imageButtonStop.setOnClickListener(v -> presenter.sendData("S"));

        imageButtonCalib.setOnClickListener(v -> presenter.sendData("calculatingCalibration"));

        imageButtonMusic.setOnClickListener(v -> presenter.sendData("M"));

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
        // ... (Giữ nguyên)
    }

    @Override
    public void updateMessage(String message) {
        runOnUiThread(() -> textViewMessage.setText(message));
    }

    @Override
    public void updateData(RobotModel robotModel) {
        runOnUiThread(() -> mapView.invalidate());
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
        if (requestCode == 1 && resultCode == RESULT_OK) {
            String address = data.getStringExtra("address");
            presenter.connectToBluetooth(address);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        presenter.disconnectBluetooth();
    }

    @Override
    public PointF getMapViewCoordinates() {
        if (presenter != null && presenter.getMapModel() != null && presenter.getMapModel().getRobotModel() != null) {
            RobotModel robot = presenter.getMapModel().getRobotModel();
            return new PointF(robot.getFloatX(), robot.getFloatY());
        }
        return new PointF(500, 500); // Giá trị mặc định
    }

    private void initNewUI() {
        // ... (Giữ nguyên)
    }

    private void setupNewUIListeners() {
        // ... (Giữ nguyên)
    }

    private void setManualControlsVisibility(int visibility) {
        // ... (Giữ nguyên)
    }
}