package com.emotionbot.voice.fragment;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.media.AudioFormat;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.emotionbot.voice.R;
import com.emotionbot.voice.Utility;
import com.emotionbot.voice.activity.MainActivity;
import com.emotionbot.voice.network.regonize.RemoteAsrWsServiceApi;
import com.emotionbot.voice.widget.WaveView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import tech.oom.idealrecorder.IdealRecorder;
import tech.oom.idealrecorder.StatusListener;
import tech.oom.idealrecorder.utils.BytesTransUtil;

public class TranscriptFragment extends Fragment {

    @BindView(R.id.txtRecordHint)
    TextView txtRecordHint;
    @BindView(R.id.imgMic)
    ImageView imgMic;
    @BindView(R.id.progressLoading)
    ProgressBar progressLoading;
    @BindView(R.id.waveView)
    WaveView waveView;
    @BindView(R.id.imgRecord)
    ImageButton imgRecord;
    @BindView(R.id.viewLine)
    View viewLine;
    @BindView(R.id.txtContent)
    TextView txtContent;
    @BindView(R.id.root)
    ConstraintLayout root;
    TextView txtTranscriptResult;

    private IdealRecorder idealRecorder;

    private boolean isRecording = false;

    private WebSocket mWebSocket;
    private String message;
    private Unbinder unbinder;
    private MediaPlayer mediaPlayer;
    private Dialog resultDialog;
    private static final String TAG = TranscriptFragment.class.getSimpleName();
    private MainActivity.ViewPagerCallback viewPagerCallback;

    public TranscriptFragment(MainActivity.ViewPagerCallback viewPagerCallback) {
        this.viewPagerCallback = viewPagerCallback;
    }

    @SuppressLint("MissingPermission")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tanscript, container, false);
        unbinder = ButterKnife.bind(this, view);
        idealRecorder = IdealRecorder.getInstance();
        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unbinder.unbind();
    }

    @OnClick({R.id.imgRecord})
    public void onButtonClick(View view) {
        int id = view.getId();
        if (id == R.id.imgRecord) {
            if (!Utility.isNetworkConnect(getContext())) {
                Toast.makeText(getContext(), R.string.no_network, Toast.LENGTH_LONG).show();
                return;
            }
            if (isRecording) {
                stopRecord();
                progressLoading.setVisibility(View.VISIBLE);
                progressLoading.setIndeterminate(true);
                waveView.setVisibility(View.INVISIBLE);
                txtRecordHint.setText(R.string.asr_record_recognizing);
            } else {
                startRecord();
                showRecordingView();
            }
        }
    }

    private void stopRecord() {
        idealRecorder.stop();
        isRecording = false;
        viewPagerCallback.unlock();
    }

    private void startRecord() {
        txtContent.setText("");
        IdealRecorder.RecordConfig recordConfig = new IdealRecorder.RecordConfig(MediaRecorder.AudioSource.MIC
                , IdealRecorder.RecordConfig.SAMPLE_RATE_16K_HZ
                , AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        idealRecorder.setRecordFilePath(getSaveFilePath());
        idealRecorder.setRecordConfig(recordConfig)
                .setMaxRecordTime(10000000)
                .setWavFormat(true);
        idealRecorder.setStatusListener(continueStatusListener);
        idealRecorder.start();
        isRecording = true;
        viewPagerCallback.lock();
    }

    private void showResultView() {
        if (resultDialog != null && resultDialog.isShowing()) {
            return;
        }
        resultDialog = new Dialog(getContext(), android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        resultDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        resultDialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;

        View view = resultDialog.getLayoutInflater().inflate(R.layout.dialog_transcript_result, null);
        txtTranscriptResult = view.findViewById(R.id.txtTranscriptResult);
        ImageButton btnBack = view.findViewById(R.id.btnBack);
        txtTranscriptResult.setText(message);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resultDialog.dismiss();
            }
        });

        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        params.topMargin = (int) Utility.convertDpToPixel(40f, getActivity());
        resultDialog.setContentView(view, params);

        resultDialog.show();
    }

    private void showNormalView() {
        imgRecord.setImageResource(R.drawable.ic_record_normal);
        imgMic.setImageResource(R.drawable.ic_mic_background);
        txtRecordHint.setText(R.string.transcript_start_record_hint);
        waveView.setVisibility(View.GONE);
        progressLoading.setVisibility(View.GONE);
        progressLoading.setIndeterminate(false);
        viewLine.setVisibility(View.GONE);
        txtContent.setVisibility(View.GONE);
        waveView.clear();
    }

    private void showRecordingView() {
        imgRecord.setImageResource(R.drawable.ic_record_stop);
        imgMic.setImageResource(R.drawable.ic_recording_background);
        txtRecordHint.setText(R.string.transcript_stop_record_hint);
        waveView.setVisibility(View.VISIBLE);
        progressLoading.setVisibility(View.GONE);
        progressLoading.setIndeterminate(false);
        viewLine.setVisibility(View.VISIBLE);
        txtContent.setVisibility(View.VISIBLE);
    }

    private class TranscriptListener extends WebSocketListener {
        @Override
        public void onOpen(WebSocket webSocket, Response response) {
            mWebSocket = webSocket;
            mWebSocket.send("SOS");
            super.onOpen(webSocket, response);
        }

        @Override
        public void onMessage(WebSocket webSocket, ByteString bytes) {
            super.onMessage(webSocket, bytes);
            Log.d(TAG, "onMessage:ByteString:" + bytes.utf8());
        }

        @Override
        public void onMessage(WebSocket webSocket, String text) {
            super.onMessage(webSocket, text);
            Log.d(TAG, "onMessage:text:" + text);
            message = getASRtext(text);

            TranscriptFragment.this.getActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    txtContent.setText(message);
                    if (txtTranscriptResult != null) {
                        txtTranscriptResult.setText(message);
                    }
                }
            });
        }

        @Override
        public void onClosing(WebSocket webSocket, int code, String reason) {
            super.onClosing(webSocket, code, reason);
        }

        @Override
        public void onClosed(WebSocket webSocket, int code, String reason) {
            super.onClosed(webSocket, code, reason);
            Log.i(TAG, "onClosed:" + code + ",reason:" + reason);
            webSocket.close(1000, null);
            webSocket.cancel();
            stopRecord();

        }

        @Override
        public void onFailure(WebSocket webSocket, Throwable t, @javax.annotation.Nullable Response response) {
            super.onFailure(webSocket, t, response);
            getActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    imgRecord.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            showNormalView();
                            showResultView();
                            txtTranscriptResult.setText(R.string.no_network);
                        }
                    }, 2000);
                }
            });
            stopRecord();
            t.printStackTrace();
        }
    }

    private StatusListener continueStatusListener = new StatusListener() {
        @Override
        public void onStartRecording() {
            RemoteAsrWsServiceApi.getInstance().webSocketConnect(new TranscriptListener());
        }

        @Override
        public void onRecordData(short[] data, int length) {
            if (mWebSocket != null) {
                final byte[] bytes = BytesTransUtil.getInstance().Shorts2Bytes(data);
                mWebSocket.send(ByteString.of(bytes));
            }
            for (int i = 0; i < length; i += 60) {
                waveView.addData(data[i]);
            }
        }

        @Override
        public void onRecordError(int code, String errorMsg) {
            showNormalView();
        }

        @Override
        public void onFileSaveFailed(String error) {
            Toast.makeText(getActivity(), R.string.save_file_failure, Toast.LENGTH_SHORT).show();
            showNormalView();
        }

        @Override
        public void onFileSaveSuccess(String fileUri) {
            if (mWebSocket != null) {
                mWebSocket.send("EOS");
            }
            waveView.clear();

            getActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    imgRecord.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            showNormalView();
                            showResultView();
                        }
                    }, 2000);
                }
            });

        }

        @Override
        public void onStopRecording() {
        }
    };

    private String getASRtext(String input) {
        Log.d(TAG, "ASR success result:" + input);
        try {
            JSONObject jsonObject = new JSONObject(input);
            JSONObject result = jsonObject.getJSONObject("result");
            JSONArray trans_result = result.getJSONArray("hypotheses");
            JSONObject src = trans_result.getJSONObject(0);
            String resultText = src.getString("transcript");
            return resultText;
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return getActivity().getString(R.string.analyze_failure);
    }

    private String getSaveFilePath() {
        File file = new File(Environment.getExternalStorageDirectory(), "Audio");
        if (!file.exists()) {
            file.mkdirs();
        }
        File wavFile = null;
        wavFile = new File(file, "transcript.wav");
        return wavFile.getAbsolutePath();
    }

    private void playTts(File file) {
        try {
            if (mediaPlayer == null) {
                mediaPlayer = new MediaPlayer();
            }
            mediaPlayer.reset();
            mediaPlayer.setDataSource(file.getAbsolutePath());
            mediaPlayer.prepare();
            mediaPlayer.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
