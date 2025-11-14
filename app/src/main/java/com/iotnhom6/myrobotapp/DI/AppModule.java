package com.iotnhom6.myrobotapp.DI;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;

import com.iotnhom6.myrobotapp.Main.MainContract;
import com.iotnhom6.myrobotapp.Main.MainPresenter;
import com.iotnhom6.myrobotapp.Model.BluetoothModel;
import com.iotnhom6.myrobotapp.Model.MapModel;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

import javax.inject.Singleton;

@Module
@InstallIn(SingletonComponent.class)
public class AppModule {

    // SỬA LẠI: Provider cho Presenter không cần View
    @Provides
    @Singleton
    public MainContract.Presenter provideMainPresenter(BluetoothModel bluetoothModel, MapModel mapModel) {
        return new MainPresenter(bluetoothModel, mapModel);
    }

    @Provides
    @Singleton
    public BluetoothModel provideBluetoothModel(@ApplicationContext Context context) {
        return new BluetoothModel(context, BluetoothAdapter.getDefaultAdapter());
    }

    @Provides
    @Singleton
    public MapModel provideMapModel(@ApplicationContext Context context) {
        return new MapModel(context);
    }
}
