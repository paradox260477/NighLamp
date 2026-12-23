package com.example.bluetoothesp32;

import android.app.Application;

public final class InitObjectBox extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ObjectBox.INSTANCE.init(this);
    }
}
