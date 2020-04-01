package com.emotionbot.voice.activity;

import android.app.Activity;
import android.media.AudioFormat;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.emotionbot.voice.R;
import com.emotionbot.voice.Utility;
import com.emotionbot.voice.network.predict.RemotePreditServiceApi;
import com.emotionbot.voice.widget.WaveView;

import java.io.File;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import tech.oom.idealrecorder.IdealRecorder;
import tech.oom.idealrecorder.StatusListener;

public class RegisterActivity extends AppCompatActivity {

    @BindView(R.id.btnBack)
    ImageButton btnBack;
    @BindView(R.id.txtTitle)
    TextView txtTitle;
    @BindView(R.id.txtHint)
    TextView txtHint;
    @BindView(R.id.txtDescription)
    TextView txtDescription;
    @BindView(R.id.waveView)
    WaveView waveView;
    @BindView(R.id.btnRecord)
    ImageButton btnRecord;
    @BindView(R.id.imgUpdateResult)
    ImageView imgUpdateResult;
    @BindView(R.id.txtRecordComplete)
    TextView txtRecordComplete;
    @BindView(R.id.edtName)
    EditText edtName;
    @BindView(R.id.btnRecordSubmit)
    Button btnRecordSubmit;
    @BindView(R.id.progressLoading)
    ProgressBar progressLoading;
    @BindView(R.id.btnResultBack)
    Button btnResultBack;
    private IdealRecorder idealRecorder;
    private IdealRecorder.RecordConfig recordConfig;

    private static final String TAG = RegisterActivity.class.getSimpleName();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        ButterKnife.bind(this);

        recordConfig = new IdealRecorder.RecordConfig(MediaRecorder.AudioSource.MIC
                , IdealRecorder.RecordConfig.SAMPLE_RATE_16K_HZ
                , AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);

        idealRecorder = IdealRecorder.getInstance();
        btnRecord.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getAction();
                switch (action) {
                    case MotionEvent.ACTION_UP:
                        showRecordWaitingView();
                        stopRecord();
                        return false;
                    case MotionEvent.ACTION_DOWN:
                        showRecordStartingView();
                        record(getRegisterFile().getAbsolutePath());
                        return false;
                }
                return false;
            }
        });
        edtName.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if ((event.getAction() == KeyEvent.ACTION_DOWN) &&
                        (keyCode == KeyEvent.KEYCODE_ENTER)) {
                    registerVoice();
                    return true;
                }
                return false;
            }
        });
        edtName.setInputType(InputType.TYPE_CLASS_NUMBER);
        showRecordStartView();
    }

    private void showRecordStartView() {
        txtHint.setText(R.string.register_follow_sentence);
        txtHint.setVisibility(View.VISIBLE);
        txtDescription.setVisibility(View.VISIBLE);
        btnRecord.setVisibility(View.VISIBLE);
        btnRecord.setBackgroundResource(R.drawable.ic_record_normal);
        waveView.setVisibility(View.GONE);
        btnRecordSubmit.setVisibility(View.GONE);
        btnResultBack.setVisibility(View.GONE);
        edtName.setVisibility(View.GONE);
        imgUpdateResult.setVisibility(View.GONE);
        txtRecordComplete.setVisibility(View.GONE);
    }

    private void showRecordStartingView() {
        txtHint.setText(R.string.register_follow_sentence);
        btnResultBack.setVisibility(View.GONE);
        txtHint.setVisibility(View.VISIBLE);
        txtDescription.setVisibility(View.VISIBLE);
        btnRecord.setVisibility(View.VISIBLE);
        btnRecord.setBackgroundResource(R.drawable.ic_record_pressed);
        waveView.setVisibility(View.VISIBLE);
        btnRecordSubmit.setVisibility(View.GONE);
        edtName.setVisibility(View.GONE);
        imgUpdateResult.setVisibility(View.GONE);
        txtRecordComplete.setVisibility(View.GONE);
    }

    private void showRecordWaitingView() {
        txtHint.setText(R.string.register_prediction);
        btnResultBack.setVisibility(View.GONE);
        txtHint.setVisibility(View.VISIBLE);
        txtDescription.setVisibility(View.VISIBLE);
        btnRecord.setVisibility(View.VISIBLE);
        btnRecord.setBackgroundResource(R.drawable.ic_record_pressed);
        waveView.setVisibility(View.VISIBLE);
        btnRecordSubmit.setVisibility(View.GONE);
        edtName.setVisibility(View.GONE);
        imgUpdateResult.setVisibility(View.GONE);
        txtRecordComplete.setVisibility(View.GONE);
    }

    private void showEnterNameView() {
        txtHint.setText(R.string.register_record_complete_enter_name);
        txtHint.setVisibility(View.VISIBLE);
        txtDescription.setVisibility(View.GONE);
        btnResultBack.setVisibility(View.GONE);
        btnRecord.setVisibility(View.GONE);
        btnRecord.setBackgroundResource(R.drawable.ic_record_pressed);
        waveView.setVisibility(View.GONE);
        edtName.setVisibility(View.VISIBLE);
        String defaultName = "8";
        edtName.setText(defaultName);
        btnRecordSubmit.setVisibility(View.VISIBLE);
        imgUpdateResult.setVisibility(View.GONE);
        txtRecordComplete.setVisibility(View.GONE);
    }

    private void showRegisterResultView(boolean isSuccess) {
        progressLoading.setVisibility(View.GONE);
        imgUpdateResult.setVisibility(View.VISIBLE);
        edtName.setVisibility(View.GONE);
        btnRecordSubmit.setVisibility(View.GONE);
        btnResultBack.setVisibility(View.VISIBLE);
        txtRecordComplete.setVisibility(View.VISIBLE);
        if (isSuccess) {
            txtRecordComplete.setText(R.string.register_success);
            imgUpdateResult.setBackgroundResource(R.drawable.ic_register_success);
        } else {
            txtRecordComplete.setText(R.string.register_fail);
            imgUpdateResult.setBackgroundResource(R.drawable.ic_register_fail);
        }
    }

    @OnClick({R.id.btnRecordSubmit, R.id.btnResultBack, R.id.btnBack})
    public void OnClick(View view) {
        int id = view.getId();
        if (id == R.id.btnRecordSubmit) {
            registerVoice();
        } else if (id == R.id.btnResultBack || id == R.id.btnBack) {
            finish();
        }
    }

    public static void hideKeyboard(Activity activity) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
        //Find the currently focused view, so we can grab the correct window token from it.
        View view = activity.getCurrentFocus();
        //If no view currently has focus, create a new one, just so we can grab a window token from it
        if (view == null) {
            view = new View(activity);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    private void registerVoice() {
        if (!Utility.isNetworkConnect(getApplicationContext())) {
            Toast.makeText(getApplicationContext(), R.string.no_network, Toast.LENGTH_LONG).show();
            return;
        }
        hideKeyboard(this);
        progressLoading.setVisibility(View.VISIBLE);
        progressLoading.setIndeterminate(true);
        edtName.setVisibility(View.GONE);
        btnRecordSubmit.setVisibility(View.GONE);
        txtHint.setVisibility(View.GONE);
        if (TextUtils.isEmpty(edtName.getText())) {
            Toast.makeText(this, R.string.register_record_complete_empty_name, Toast.LENGTH_LONG).show();
            return;
        }
        RemotePreditServiceApi.getInstance(Utility.getUid(this.getBaseContext())).register(edtName.getText().toString()
                , getRegisterFile(), new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        try {
                            Log.d(TAG, response.body().string());
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        showRegisterResultView(true);
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        t.printStackTrace();
                        showRegisterResultView(false);
                    }
                });
    }


    private void record(String path) {
        idealRecorder.setRecordFilePath(path);
        idealRecorder.setRecordConfig(recordConfig).setMaxRecordTime(20000).setVolumeInterval(200);
        idealRecorder.setStatusListener(statusListener);
        idealRecorder.start();
    }

    private File getRegisterFile() {
        File file = new File(Environment.getExternalStorageDirectory(), "Audio");
        if (!file.exists()) {
            file.mkdirs();
        }
        File wavFile = null;
        wavFile = new File(file, "register.wav");
        return wavFile;
    }

    private void stopRecord() {
        idealRecorder.stop();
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
        }

        @Override
        public void onFileSaveFailed(String error) {
            finish();
            Toast.makeText(getApplicationContext(), R.string.save_file_failure, Toast.LENGTH_SHORT).show();
        }

        @Override
        public void onFileSaveSuccess(String fileUri) {
            MediaPlayer mp = MediaPlayer.create(getApplicationContext(), Uri.parse(fileUri));
            int duration = mp.getDuration();
            Log.d(TAG, "file save:" + fileUri + ",length:" + duration);
            if (duration > 5000) {
                showEnterNameView();
            } else {
                Toast.makeText(getApplicationContext(), R.string.register_record_wave_length_not_enough, Toast.LENGTH_LONG).show();
            }
        }

        @Override
        public void onStopRecording() {
        }
    };
}
