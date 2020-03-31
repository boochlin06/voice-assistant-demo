package com.emotionbot.voice.network.predict;

import com.emotionbot.voice.constant.NetworkContstants;
import com.emotionbot.voice.network.VoiceServer;

import java.io.File;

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

public class RemotePreditServiceApi {

    private static volatile RemotePreditServiceApi mInstance;

    Retrofit retrofit;
    VoiceServer.PredictionService predictService;
    private String Uid;

    private RemotePreditServiceApi(String Uid) {

        HttpLoggingInterceptor CUSTOM = new HttpLoggingInterceptor();
        CUSTOM.setLevel(HttpLoggingInterceptor.Level.BODY);
        final OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(300, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(200, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(300, java.util.concurrent.TimeUnit.SECONDS)
                .addInterceptor(CUSTOM)
                .build();
        //HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor(CUSTOM);
        retrofit = new Retrofit.Builder()
                .baseUrl(NetworkContstants.ADDRESS_PREDIT)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        predictService = retrofit.create(VoiceServer.PredictionService.class);
        this.Uid = Uid;
    }

    public static RemotePreditServiceApi getInstance(String Uid) {
        if (mInstance == null) {
            synchronized (RemotePreditServiceApi.class) {
                if (mInstance == null) {
                    mInstance = new RemotePreditServiceApi(Uid);
                }
            }
        }
        return mInstance;
    }

    public synchronized void register(String spkId, File file, Callback<ResponseBody> callback) {
        RequestBody requestFile =
                RequestBody.create(MediaType.parse(
                        "application/octet-stream"),
                        file
                );

        // MultipartBody.Part is used to send also the actual file name
        MultipartBody.Part body =
                MultipartBody.Part.createFormData("file", file.getName(), requestFile);

        // add another part within the multipart request
        String descriptionString = "hello, this is description speaking";
        RequestBody description =
                RequestBody.create(
                        okhttp3.MultipartBody.FORM, descriptionString);

        String spkData = "{\"uid\":\"" + Uid + "\" ,\"spkrid\":\"" + spkId + "\"}";
        RequestBody data =
                RequestBody.create(
                        MediaType.parse("text/plain"), spkData);

        Call<ResponseBody> call = predictService.register(body, description, data);
        call.enqueue(callback);
    }

    public synchronized void predict(String spkId, File file, Callback<ResponseBody> callback) {
        RequestBody requestFile =
                RequestBody.create(MediaType.parse(
                        "application/octet-stream"),
                        file
                );

        // MultipartBody.Part is used to send also the actual file name
        MultipartBody.Part body =
                MultipartBody.Part.createFormData("file", file.getName(), requestFile);

        // add another part within the multipart request
        String descriptionString = "hello, this is description speaking";

        String spkData = "{\"uid\":\"" + Uid + "\" ,\"spkrid\":\"" + spkId + "\"}";
        RequestBody data =
                RequestBody.create(
                        MediaType.parse("text/plain"), spkData);
        RequestBody filterWord =
                RequestBody.create(
                        MediaType.parse("text/plain"), "True");
        RequestBody description =
                RequestBody.create(
                        okhttp3.MultipartBody.FORM, descriptionString);
        Call<ResponseBody> call = predictService.predict(body, description, data);
        call.enqueue(callback);
    }


    public synchronized void querySpeakers(Callback<ResponseBody> callback) {

        String spkData = "{\"uid\":\"" + Uid + "\"}";
        RequestBody data =
                RequestBody.create(
                        MediaType.parse("text/plain"), spkData);

        Call<ResponseBody> call = predictService.querySpeakers(data);
        call.enqueue(callback);
    }

    public synchronized void delete(String spkrid, Callback<ResponseBody> callback) {

        String spkData = "{\"uid\":\"" + Uid + "\" ,\"spkrid\":\"" + spkrid + "\"}";
        RequestBody data =
                RequestBody.create(
                        MediaType.parse("text/plain"), spkData);

        Call<ResponseBody> call = predictService.delete(data);
        call.enqueue(callback);
    }
}
