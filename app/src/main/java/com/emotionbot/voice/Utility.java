package com.emotionbot.voice;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.telephony.TelephonyManager;
import android.util.DisplayMetrics;
import android.util.Log;

public class Utility {
    public static String getUid(Context context) {
        TelephonyManager telephonyManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED) {
            String imei = telephonyManager.getImei();
            Log.d("uid", "imei:" + imei);
            if (imei == null || imei.isEmpty()) {
                String uid = context.getSharedPreferences("user", Context.MODE_PRIVATE).getString("uid", "_Emotibot_voice_app");
                if (uid.equals("_Emotibot_voice_app")) {
                    String id = System.currentTimeMillis() + "_Emotibot_voice_app";
                    context.getSharedPreferences("user", Context.MODE_PRIVATE).edit().putString("uid", id).apply();
                }
                return context.getSharedPreferences("user", Context.MODE_PRIVATE).getString("uid", "_Emotibot_voice_app");
            } else {
                return imei;
            }
        }

        return "_Emotibot_voice_app";
    }

    public static float convertDpToPixel(float dp, Context context) {
        float px = dp * getDensity(context);
        return px;
    }

    public static float getDensity(Context context) {
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        return metrics.density;
    }

    public static boolean isNetworkConnect(Context context) {
        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        boolean isConnected = activeNetwork != null &&
                activeNetwork.isConnected();
        return isConnected;
    }
}
