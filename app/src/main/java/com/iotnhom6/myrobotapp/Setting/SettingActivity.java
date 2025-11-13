package com.iotnhom6.myrobotapp.Setting;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.iotnhom6.myrobotapp.Main.MainContract;
import com.iotnhom6.myrobotapp.Main.MainViewModel;
import com.iotnhom6.myrobotapp.R;
import com.iotnhom6.myrobotapp.databinding.ActivitySettingBinding;

// Đặt import vào đúng vị trí và đúng cú pháp
import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class SettingActivity extends AppCompatActivity {
    private ActivitySettingBinding binding;
    private MainContract.Presenter presenter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        MainViewModel viewModel = new ViewModelProvider(this).get(MainViewModel.class);
        presenter = viewModel.presenter;

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.switchShow.setChecked(presenter.isShowSeekBaGroup());
        binding.switchCompass.setChecked(presenter.isSettingCompass());

        // Rút gọn listener với lambda
        binding.switchShow.setOnCheckedChangeListener((buttonView, isChecked) -> presenter.setIsShowSeekBarGroup(isChecked));

        binding.switchCompass.setOnCheckedChangeListener((buttonView, isChecked) -> presenter.setSettingCompass(isChecked));

        binding.deleteMap.setOnClickListener(v -> presenter.resetMap());

        binding.back.setOnClickListener(v -> finish());
    }
}
