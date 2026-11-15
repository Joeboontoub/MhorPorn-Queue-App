package com.jojocode.mhorporn;

import android.app.Application;

import com.jojocode.mhorporn.notify.NotificationHelper;

public class MhorPornApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        // ต้องมีช่องแจ้งเตือนก่อนแจ้งเตือนแรกมาถึง (Android 8+)
        NotificationHelper.createChannel(this);
    }
}
