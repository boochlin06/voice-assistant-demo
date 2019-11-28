package com.emotionbot.voice.network.regonize;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.WebSocketListener;
import okhttp3.logging.HttpLoggingInterceptor;

import static com.emotionbot.voice.constant.NetworkContstants.ADDRESS_WEBSOCKET_ASR;

public class RemoteAsrWsServiceApi {

    private OkHttpClient mOkHttpClient;


    private static volatile RemoteAsrWsServiceApi mInstance;

    private RemoteAsrWsServiceApi() {
    }

    public static RemoteAsrWsServiceApi getInstance() {
        if (mInstance == null) {
            synchronized (RemoteAsrWsServiceApi.class) {
                if (mInstance == null) {
                    mInstance = new RemoteAsrWsServiceApi();
                }
            }
        }
        return mInstance;
    }

    public void webSocketConnect(WebSocketListener listener) {

        HttpLoggingInterceptor CUSTOM = new HttpLoggingInterceptor();
        CUSTOM.setLevel(HttpLoggingInterceptor.Level.BODY);
        final OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(CUSTOM)
                .build();
        mOkHttpClient = okHttpClient;
        Request request = new Request.Builder()
                .url(ADDRESS_WEBSOCKET_ASR)
                .build();
        mOkHttpClient.newWebSocket(request, listener);
        mOkHttpClient.dispatcher().executorService().shutdown();
    }
}
