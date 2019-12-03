package com.emotionbot.voice.network.tts;

import com.emotionbot.voice.constant.NetworkContstants;
import com.emotionbot.voice.network.VoiceServer;

import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RemoteTtsServiceApi {

    private static volatile RemoteTtsServiceApi mInstance;

    private String Uid;

    private Retrofit retrofit;
    private VoiceServer.TtsService ttsService;

    private RemoteTtsServiceApi(String Uid) {

        HttpLoggingInterceptor CUSTOM = new HttpLoggingInterceptor();
        CUSTOM.setLevel(HttpLoggingInterceptor.Level.BODY);
        final OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(300, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(200, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(300, java.util.concurrent.TimeUnit.SECONDS)
                .addInterceptor(CUSTOM)
                .build();
        retrofit = new Retrofit.Builder()
                .baseUrl(NetworkContstants.ADDRESS_TTS)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        ttsService = retrofit.create(VoiceServer.TtsService.class);
        this.Uid = Uid;
    }

    public static RemoteTtsServiceApi getInstance(String Uid) {
        if (mInstance == null) {
            synchronized (RemoteTtsServiceApi.class) {
                if (mInstance == null) {
                    mInstance = new RemoteTtsServiceApi(Uid);
                }
            }
        }

        return mInstance;
    }

    public synchronized void tts(String text,
                                 float speed, float volume, String locale, Callback<ResponseBody> callback) {
        Call<ResponseBody> call = ttsService.tts(Uid
                , speed
                , volume
                , locale
                , text);
        call.enqueue(callback);
    }


}
