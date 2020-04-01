package com.emotionbot.voice.fragment;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.media.AudioFormat;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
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
import com.emotionbot.voice.activity.SpeakerActivity;
import com.emotionbot.voice.network.predict.RemotePreditServiceApi;
import com.emotionbot.voice.network.regonize.RemoteAsrHttpServiceApi;
import com.emotionbot.voice.widget.WaveView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.Unbinder;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import tech.oom.idealrecorder.IdealRecorder;
import tech.oom.idealrecorder.StatusListener;

public class AsrFragment extends Fragment {

    public static final String TAG = AsrFragment.class.getSimpleName();
    @BindView(R.id.txtRecordHint)
    TextView txtRecordHint;
    @BindView(R.id.imgMic)
    ImageView imgMic;
    @BindView(R.id.waveView)
    WaveView waveView;
    @BindView(R.id.imgRecord)
    ImageView imgRecord;
    @BindView(R.id.txtRegisterHint)
    TextView txtRegisterHint;
    @BindView(R.id.btnRegisterStart)
    Button btnRegisterStart;
    @BindView(R.id.progressLoading)
    ProgressBar progressLoading;
    @BindView(R.id.root)
    ConstraintLayout root;
    @BindView(R.id.edtRecordUser)
    EditText edtRecordUser;
    private Unbinder unbinder;
    private IdealRecorder idealRecorder;
    private MediaPlayer mediaPlayer;
    private String resultGender, resultEmotion, resultAsr, resultPrediction;
    private String predictionNumber;

    EditText edtGender;
    EditText edtEmotion;
    EditText edtPrediction;
    TextView txtAsrResult;

    Dialog resultDialog;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_asr, container, false);
        unbinder = ButterKnife.bind(this, view);
        initView();
        idealRecorder = IdealRecorder.getInstance();
        return view;
    }

    @SuppressLint("ClickableViewAccessibility")
    private void initView() {
        imgRecord.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getAction();
                if (!Utility.isNetworkConnect(getContext())) {
                    Toast.makeText(getContext(), R.string.no_network, Toast.LENGTH_LONG).show();
                    return false;
                }
                switch (action) {
                    case MotionEvent.ACTION_UP:
//                        showNormalView();
                        stopRecord();
                        return false;
                    case MotionEvent.ACTION_DOWN:
                        showRecordingView();
                        record();
                        return false;
                }
                return false;
            }
        });
        btnRegisterStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getActivity(), SpeakerActivity.class));
            }
        });
    }

    private void showRecordingView() {
        imgRecord.setImageResource(R.drawable.ic_record_pressed);
        imgMic.setImageResource(R.drawable.ic_recording_background);
        txtRecordHint.setText(R.string.recording);
        waveView.setVisibility(View.VISIBLE);
        progressLoading.setVisibility(View.GONE);
        progressLoading.setIndeterminate(false);
        btnRegisterStart.setVisibility(View.GONE);
        txtRegisterHint.setVisibility(View.GONE);
    }

    private void showUpdateView() {
        imgRecord.setImageResource(R.drawable.ic_record_pressed);
        imgMic.setImageResource(R.drawable.ic_recording_background);
        progressLoading.setVisibility(View.VISIBLE);
        progressLoading.setIndeterminate(true);
        waveView.setVisibility(View.GONE);
        txtRecordHint.setText(R.string.asr_record_recognizing);
        btnRegisterStart.setVisibility(View.GONE);
        txtRegisterHint.setVisibility(View.GONE);
    }

    private void showNormalView() {
        imgRecord.setImageResource(R.drawable.ic_record_normal);
        imgMic.setImageResource(R.drawable.ic_mic_background);
        txtRecordHint.setVisibility(View.VISIBLE);
        txtRecordHint.setText(R.string.asr_record_hint_start);
        waveView.setVisibility(View.GONE);
        progressLoading.setVisibility(View.GONE);
        progressLoading.setIndeterminate(false);
        btnRegisterStart.setVisibility(View.VISIBLE);
        txtRegisterHint.setVisibility(View.VISIBLE);
        waveView.clear();
    }


    private void showResultView() {
        if (resultDialog != null && resultDialog.isShowing()) {
            return;
        }
        resultDialog = new Dialog(getContext(), android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        resultDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        resultDialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;

        View view = resultDialog.getLayoutInflater().inflate(R.layout.dialog_asr_result, null);
        edtGender = view.findViewById(R.id.edtGender);
        edtEmotion = view.findViewById(R.id.edtEmotion);
        edtPrediction = view.findViewById(R.id.edtPrediction);
        txtAsrResult = view.findViewById(R.id.txtAsrResult);
        ImageButton btnBack = view.findViewById(R.id.btnBack);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resultDialog.dismiss();
            }
        });
        edtEmotion.setText(resultEmotion);
        edtGender.setText(resultGender);
        txtAsrResult.setText(resultAsr);
        edtPrediction.setText(resultPrediction);
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        params.topMargin = (int) Utility.convertDpToPixel(40f, getActivity());
        resultDialog.setContentView(view, params);
        resultDialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unbinder.unbind();
    }


    private void record() {
        IdealRecorder.RecordConfig recordConfig = new IdealRecorder.RecordConfig(MediaRecorder.AudioSource.MIC
                , IdealRecorder.RecordConfig.SAMPLE_RATE_16K_HZ
                , AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        idealRecorder.setRecordFilePath(getSaveFilePath());
        idealRecorder.setRecordConfig(recordConfig).setMaxRecordTime(200000).setVolumeInterval(200);
        idealRecorder.setStatusListener(statusListener);
        idealRecorder.start();
    }

    private String getASRtext(String input) {
        Log.d(TAG, "ASR success result:" + input);
        try {
            predictionNumber = "";
            JSONObject jsonObject = new JSONObject(input);
            JSONObject result = jsonObject.getJSONObject("result");
            JSONArray trans_result = result.getJSONArray("hypotheses");
            JSONObject src = trans_result.getJSONObject(0);
            String text = src.getString("transcript");
            Pattern p = Pattern.compile("\\d+");
            Matcher m = p.matcher(text);
            while (m.find()) {
                predictionNumber = m.group();
            }
            Log.d(TAG, "asr number:" + predictionNumber + ",text:" + text);
            return text;
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return getString(R.string.analyze_failure);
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

    private StatusListener statusListener = new StatusListener() {
        @Override
        public void onStartRecording() {
        }

        @Override
        public void onRecordData(short[] data, int length) {
            for (int i = 0; i < length; i += 60) {
                waveView.addData(data[i]);
            }
        }

        @Override
        public void onVoiceVolume(int volume) {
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
            showUpdateView();
            resultAsr = getString(R.string.asr_record_recognizing);
            resultEmotion = getString(R.string.asr_record_recognizing);
            resultGender = getString(R.string.asr_record_recognizing);
            resultPrediction = getString(R.string.asr_record_recognizing);
            File file = new File(fileUri);
            RemoteAsrHttpServiceApi.getInstance(Utility.getUid(getContext())).regonize(file, new Callback<ResponseBody>() {
                @Override
                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                    boolean isSuccess = false;
                    try {
                        resultAsr = getASRtext(response.body().string());
                        isSuccess = true;
                    } catch (Exception e) {
                        resultAsr = getString(R.string.analyze_failure);
                        e.printStackTrace();
                        isSuccess = false;
                    }
                    Log.d(TAG, "prediction:" + txtAsrResult + ",success:" + isSuccess);
                    if (txtAsrResult != null) {
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                txtAsrResult.setText(resultAsr);
                            }
                        });
                        if (isSuccess) {
                            RemotePreditServiceApi.getInstance(Utility.getUid(getContext()))
                                    .predict(predictionNumber, file, new Callback<ResponseBody>() {
                                        @Override
                                        public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                                            try {
                                                resultPrediction = getPredictiontext(response.body().string());
                                            } catch (IOException e) {
                                                resultPrediction = getString(R.string.analyze_failure);
                                                e.printStackTrace();
                                            } catch (Exception e) {
                                                resultPrediction = getString(R.string.analyze_failure);
                                            }
                                            if (edtPrediction != null) {
                                                getActivity().runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        edtPrediction.setText(resultPrediction);
                                                    }
                                                });
                                            }
                                        }

                                        @Override
                                        public void onFailure(Call<ResponseBody> call, Throwable t) {
                                            resultPrediction = getString(R.string.analyze_failure);
                                            if (edtPrediction != null) {
                                                getActivity().runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        edtPrediction.setText(t.getMessage());
                                                    }
                                                });
                                            }
                                        }
                                    });
                        }
                    }
                }

                @Override
                public void onFailure(Call<ResponseBody> call, Throwable t) {
                    resultAsr = t.getMessage();
                    t.printStackTrace();
                    if (txtAsrResult != null) {
                        getActivity().runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                txtAsrResult.setText(t.getMessage());
                            }
                        });
                    }
                }
            });
//            RemoteAsrHttpServiceApi.getInstance(Utility.getUid(getContext())).emotion(file, new Callback<ResponseBody>() {
//                @Override
//                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
//                    try {
//                        resultEmotion = getEmotiontext(response.body().string());
//                    } catch (Exception e) {
//                        resultEmotion = getString(R.string.analyze_failure);
//                        e.printStackTrace();
//                    }
//                    if (edtEmotion != null) {
//                        getActivity().runOnUiThread(new Runnable() {
//                            @Override
//                            public void run() {
//                                edtEmotion.setText(resultEmotion);
//                            }
//                        });
//                    }
//                }
//
//                @Override
//                public void onFailure(Call<ResponseBody> call, Throwable t) {
//                    resultEmotion = t.getMessage();
//                    t.printStackTrace();
//                    if (edtEmotion != null) {
//                        getActivity().runOnUiThread(new Runnable() {
//                            @Override
//                            public void run() {
//                                edtEmotion.setText(t.getMessage());
//                            }
//                        });
//                    }
//                }
//            });
//            RemoteAsrHttpServiceApi.getInstance(Utility.getUid(getContext())).gender(file, new Callback<ResponseBody>() {
//                @Override
//                public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
//                    try {
//                        resultGender = getGendertext(response.body().string());
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                        resultGender = getString(R.string.analyze_failure);
//                    }
//                    if (edtGender != null) {
//                        getActivity().runOnUiThread(new Runnable() {
//                            @Override
//                            public void run() {
//                                edtGender.setText(resultGender);
//                            }
//                        });
//                    }
//                }
//
//                @Override
//                public void onFailure(Call<ResponseBody> call, Throwable t) {
//                    resultGender = t.getMessage();
//                    if (edtGender != null) {
//                        getActivity().runOnUiThread(new Runnable() {
//                            @Override
//                            public void run() {
//                                edtGender.setText(t.getMessage());
//                            }
//                        });
//                    }
//                    t.printStackTrace();
//                }
//            });

            imgRecord.postDelayed(new Runnable() {
                @Override
                public void run() {
                    showResultView();
                }
            }, 100);
            imgRecord.postDelayed(new Runnable() {
                @Override
                public void run() {
                    showNormalView();
                }
            }, 1000);
        }

        @Override
        public void onStopRecording() {

        }
    };


    private String getEmotiontext(String input) {
        Log.d(TAG, "emotion success result:" + input);
        try {
            JSONObject jsonObject = new JSONObject(input);
            JSONObject result = jsonObject.getJSONObject("result");
            String emotion = result.getString("emotion");
            Log.d(TAG, "emotion return value:" + emotion);
            return emotion;
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return getString(R.string.analyze_failure);
    }

    private String getPredictiontext(String input) {
        Log.d(TAG, "Prediction success result:" + input);
        try {
            JSONObject jsonObject = new JSONObject(input);
            JSONObject result = jsonObject.getJSONObject("result");
            String prediction = result.getString("spkrid");
            Log.d(TAG, "spkrid:" + prediction);
            if (prediction.equals("unkown")) {
                return getString(R.string.asr_atuh_unknow);
            } else if (prediction.equals("Not registered")) {
                return String.format(getString(R.string.asr_atuh_not_registered));
            } else {
                return String.format(getString(R.string.asr_atuh_result_success), prediction);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return getString(R.string.analyze_failure);
    }

    private String getGendertext(String input) {
        Log.d(TAG, "gender success result:" + input);
        try {
            JSONObject jsonObject = new JSONObject(input);
            JSONObject result = jsonObject.getJSONObject("result");
            String gender = result.getString("gender");
            Log.d(TAG, "emotion return value:" + gender);
            return gender;
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return getString(R.string.analyze_failure);
    }


    private String getSaveFilePath() {
        File file = new File(Environment.getExternalStorageDirectory(), "Audio");
        if (!file.exists()) {
            file.mkdirs();
        }
        File wavFile = null;
        wavFile = new File(file, "asr.wav");
        return wavFile.getAbsolutePath();
    }


    private void stopRecord() {
        idealRecorder.stop();
    }
}
