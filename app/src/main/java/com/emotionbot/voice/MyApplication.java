package com.emotionbot.voice;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.telephony.TelephonyManager;

import com.yanzhenjie.permission.AndPermission;
import com.yanzhenjie.permission.runtime.Permission;

import tech.oom.idealrecorder.IdealRecorder;


public class MyApplication extends Application {

    @SuppressLint("MissingPermission")
    @Override
    public void onCreate() {
        super.onCreate();
        IdealRecorder.getInstance().init(this);

    }
}
