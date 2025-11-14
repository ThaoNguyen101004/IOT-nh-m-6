package com.iotnhom6.myrobotapp.DI;

import android.content.Context;

import com.iotnhom6.myrobotapp.Main.MainContract;
import com.iotnhom6.myrobotapp.Main.MainPresenter;
import com.iotnhom6.myrobotapp.Model.BluetoothModel;
import com.iotnhom6.myrobotapp.Model.MapModel;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class AppModule {

    @Binds
    @Singleton
    public abstract MainContract.Presenter bindMainPresenter(MainPresenter presenter);

    // SỬA LẠI: Đơn giản hóa provider cho BluetoothModel
    @Provides
    @Singleton
    public static BluetoothModel provideBluetoothModel(@ApplicationContext Context context) {
        return new BluetoothModel(context);
    }

    @Provides
    @Singleton
    public static MapModel provideMapModel(@ApplicationContext Context context) {
        return new MapModel(context);
    }
}
