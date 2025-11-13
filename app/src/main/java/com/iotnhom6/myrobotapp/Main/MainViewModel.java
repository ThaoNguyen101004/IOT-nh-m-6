package com.iotnhom6.myrobotapp.Main;

import androidx.lifecycle.ViewModel;
import javax.inject.Inject;
import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class MainViewModel extends ViewModel {
    public final MainContract.Presenter presenter;

    @Inject
    public MainViewModel(MainContract.Presenter presenter) {
        this.presenter = presenter;
    }
}
