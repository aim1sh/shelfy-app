package com.shelfy.app;

import android.app.Application;

import com.shelfy.app.data.remote.FirebaseProvider;

public class ShelfyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseProvider.init();
    }
}
