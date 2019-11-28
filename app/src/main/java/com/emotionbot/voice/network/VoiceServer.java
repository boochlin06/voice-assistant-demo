package com.emotionbot.voice.network;

import com.emotionbot.voice.constant.NetworkContstants;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public class VoiceServer {

    public interface AsrService {
        @Multipart
        @POST("/client/dynamic/recognize")
        Call<ResponseBody> recognize(
                @Part MultipartBody.Part file
                , @Part("description") RequestBody description);

        @Multipart
        @POST("/client/dynamic/gender?call-id=test-session&usesr-id=heaton&request-id=031&sample-rate=16000")
        Call<ResponseBody> gender(
                @Part MultipartBody.Part file
                , @Part("description") RequestBody description);

        @Multipart
        @POST("/client/dynamic/emotion?call-id=test-session&usesr-id=heaton&request-id=013&sample-rate=16000")
        Call<ResponseBody> emotion(
                @Part MultipartBody.Part file
                , @Part("description") RequestBody description);

    }

    public interface PredictionService {
        @Multipart
        @POST("/register")
        Call<ResponseBody> register(
                @Part MultipartBody.Part file
                , @Part("file") RequestBody description
                , @Part("data") RequestBody data);

        @Multipart
        @POST("/predict")
        Call<ResponseBody> predict(
                @Part MultipartBody.Part file
                , @Part("file") RequestBody description
                , @Part("data") RequestBody data);

        @Multipart
        @POST("/inquiry")
        Call<ResponseBody> querySpeakers(@Part("data") RequestBody data);

        @Multipart
        @POST("/delete")
        Call<ResponseBody> delete(@Part("data") RequestBody data);
    }

    public interface TtsService {
        @GET("/tts")
        Call<ResponseBody> tts(@Query("user_id") String userId
                , @Query("speed") float speed
                , @Query("volume") float volume
                , @Query("language") String language
                , @Query("text") String text);
    }
}
