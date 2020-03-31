package com.emotionbot.voice.constant;

public class NetworkContstants {
    public static final String ADDRESS_TTS = "http://172.16.101.48:8100";
    public static final String ADDRESS_ASR = "http://voice.emotibot.com:8210";
    public static final String ADDRESS_PREDIT = "http://aicctp1.emotibot.com:18880";

    public static final String ADDRESS_WEBSOCKET_ASR = "ws://voice.emotibot.com:8210/client/ws/recognize?sample-rate=16000&?continuous=true&partial=true&do-punctuation=true";
}
