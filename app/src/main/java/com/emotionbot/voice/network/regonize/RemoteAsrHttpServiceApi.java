package com.emotionbot.voice.network.regonize;

import android.util.Log;

import com.emotionbot.voice.constant.NetworkContstants;
import com.emotionbot.voice.network.VoiceServer;

import java.io.File;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RemoteAsrHttpServiceApi {
    private static volatile RemoteAsrHttpServiceApi mInstance;
    private Retrofit retrofit;
    private VoiceServer.AsrService emotionService;
    private static final String TAG = RemoteAsrHttpServiceApi.class.getSimpleName();
    private String Uid;

    private RemoteAsrHttpServiceApi(String Uid) {

        HttpLoggingInterceptor CUSTOM = new HttpLoggingInterceptor();
        CUSTOM.setLevel(HttpLoggingInterceptor.Level.BODY);
        final OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .addInterceptor(CUSTOM)
                .build();
        retrofit = new Retrofit.Builder().baseUrl(NetworkContstants.ADDRESS_ASR)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        emotionService = retrofit.create(VoiceServer.AsrService.class);
        this.Uid = Uid;
    }

    public static RemoteAsrHttpServiceApi getInstance(String Uid) {
        if (mInstance == null) {
            synchronized (RemoteAsrHttpServiceApi.class) {
                if (mInstance == null) {
                    mInstance = new RemoteAsrHttpServiceApi(Uid);
                }
            }
        }
        return mInstance;
    }

    public synchronized void regonize(File file, Callback<ResponseBody> callback) {
        Log.d(TAG, "file regonize:" + file.getAbsolutePath());
        RequestBody requestFile =
                RequestBody.create(MediaType.parse(
                        "application/octet-stream"),
                        file
                );

        // MultipartBody.Part is used to send also the actual file name
        MultipartBody.Part body =
                MultipartBody.Part.createFormData("aFile", file.getName(), requestFile);

        // add another part within the multipart request
        String descriptionString = "hello, this is description speaking";
        RequestBody description =
                RequestBody.create(
                        okhttp3.MultipartBody.FORM, descriptionString);

        Call<ResponseBody> call = emotionService.recognize(body, description);
        call.enqueue(callback);
    }

    public synchronized void gender(File file, Callback<ResponseBody> callback) {
        Log.d(TAG, "file gender:" + file.getAbsolutePath());
        //test(file);
        RequestBody requestFile =
                RequestBody.create(MediaType.parse(
                        "application/octet-stream"),
                        file
                );

        // MultipartBody.Part is used to send also the actual file name
        MultipartBody.Part body =
                MultipartBody.Part.createFormData("aFile", file.getName(), requestFile);

        // add another part within the multipart request
        String descriptionString = "hello, this is description speaking";
        RequestBody description =
                RequestBody.create(
                        okhttp3.MultipartBody.FORM, descriptionString);

        Call<ResponseBody> call = emotionService.gender(body, description);
        call.enqueue(callback);
    }

    public synchronized void emotion(File file, Callback<ResponseBody> callback) {
        Log.d(TAG, "file emotion:" + file.getAbsolutePath());
        //test(file);
        RequestBody requestFile =
                RequestBody.create(MediaType.parse(
                        "application/octet-stream"),
                        file
                );

        // MultipartBody.Part is used to send also the actual file name
        MultipartBody.Part body =
                MultipartBody.Part.createFormData("aFile", file.getName(), requestFile);

        // add another part within the multipart request
        String descriptionString = "hello, this is description speaking";
        RequestBody description =
                RequestBody.create(
                        okhttp3.MultipartBody.FORM, descriptionString);

        Call<ResponseBody> call = emotionService.emotion(body, description);
        call.enqueue(callback);
    }
}
