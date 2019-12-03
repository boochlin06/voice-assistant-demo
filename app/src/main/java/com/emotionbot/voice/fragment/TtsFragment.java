package com.emotionbot.voice.fragment;

import android.app.Dialog;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.LocaleList;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import com.emotionbot.voice.R;
import com.emotionbot.voice.Utility;
import com.emotionbot.voice.network.tts.RemoteTtsServiceApi;
import com.google.common.io.Files;

import java.io.File;
import java.io.IOException;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import butterknife.Unbinder;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TtsFragment extends Fragment {

    private static final String TAG = TtsFragment.class.getSimpleName();

    @BindView(R.id.txtHint)
    TextView txtHint;
    @BindView(R.id.edtInputText)
    EditText edtInputText;
    @BindView(R.id.cardConfig)
    CardView cardConfig;
    @BindView(R.id.txtVolume)
    TextView txtVolume;
    @BindView(R.id.seekVolume)
    SeekBar seekVolume;
    @BindView(R.id.txtSpeed)
    TextView txtSpeed;
    @BindView(R.id.seekSpeed)
    SeekBar seekSpeed;
    @BindView(R.id.txtVolumeBig)
    TextView txtVolumeBig;
    @BindView(R.id.txtVolumeSmall)
    TextView txtVolumeSmall;
    @BindView(R.id.txtSpeedFast)
    TextView txtSpeedFast;
    @BindView(R.id.txtSpeedSlow)
    TextView txtSpeedSlow;
    @BindView(R.id.btnTts)
    Button btnTts;
    @BindView(R.id.imgLoading)
    ImageView imgLoading;
    @BindView(R.id.progressLoading)
    ProgressBar progressLoading;
    private Unbinder unbinder;
    private MediaPlayer mediaPlayer;

    public static final float SPEED_BASE = 0.5f;
    public static final float SPEED_MAX = 1.5f;
    public static final float VOLUME_BASE = 0.1f;
    public static final float VOLUME_MAX = 2f;

    Dialog resultDialog;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tts, container, false);
        unbinder = ButterKnife.bind(this, view);
        edtInputText.setHint(R.string.tts_enter_text);
        seekSpeed.setProgress(50);
        seekVolume.setProgress(50);
        seekSpeed.setMax(100);
        seekVolume.setMax(105);
        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unbinder.unbind();
    }

    @OnClick({R.id.btnTts})
    public void onButtonClick(View view) {
        int id = view.getId();
        if (id == R.id.btnTts) {
            if (!Utility.isNetworkConnect(getContext())) {
                Toast.makeText(getContext(), R.string.no_network, Toast.LENGTH_LONG).show();
                return;
            }
            if (TextUtils.isEmpty(edtInputText.getText())) {
                Toast.makeText(getContext(), R.string.tts_toast_no_text, Toast.LENGTH_LONG).show();
            } else {
                uploadTextToSpeech();
            }
        }
    }

    private void showLoadingView() {
        txtSpeed.setVisibility(View.GONE);
        cardConfig.setVisibility(View.GONE);
        txtSpeedFast.setVisibility(View.GONE);
        txtSpeedSlow.setVisibility(View.GONE);
        txtVolume.setVisibility(View.GONE);
        txtVolumeBig.setVisibility(View.GONE);
        txtVolumeSmall.setVisibility(View.GONE);
        seekSpeed.setVisibility(View.GONE);
        seekVolume.setVisibility(View.GONE);
        btnTts.setVisibility(View.GONE);
        edtInputText.setVisibility(View.GONE);
        txtHint.setText(R.string.tts_combing);
        progressLoading.setVisibility(View.VISIBLE);
        imgLoading.setVisibility(View.VISIBLE);
    }

    private void showNormalView() {
        txtSpeed.setVisibility(View.VISIBLE);
        cardConfig.setVisibility(View.VISIBLE);
        txtSpeedFast.setVisibility(View.VISIBLE);
        txtSpeedSlow.setVisibility(View.VISIBLE);
        txtVolume.setVisibility(View.VISIBLE);
        txtVolumeBig.setVisibility(View.VISIBLE);
        txtVolumeSmall.setVisibility(View.VISIBLE);
        seekSpeed.setVisibility(View.VISIBLE);
        seekVolume.setVisibility(View.VISIBLE);
        btnTts.setVisibility(View.VISIBLE);
        edtInputText.setVisibility(View.VISIBLE);
        txtHint.setText(R.string.tts_enter_text_hint);
        imgLoading.setVisibility(View.GONE);
        progressLoading.setVisibility(View.GONE);
    }

    private void uploadTextToSpeech() {
        showLoadingView();
        Locale locale;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            locale = LocaleList.getDefault().get(0);
        } else {
            locale = Locale.getDefault();
        }

        String language = locale.getLanguage() + "-" + locale.getCountry();

        float speed = SPEED_BASE + (Float.valueOf(seekSpeed.getProgress()) / Float.valueOf(seekSpeed.getMax()) * (SPEED_MAX - SPEED_BASE));
        float volume = VOLUME_BASE + (Float.valueOf(seekVolume.getProgress()) / Float.valueOf(seekVolume.getMax()) * (VOLUME_MAX - VOLUME_BASE));
        Log.d(TAG, "Upload tts text:" + edtInputText.getText() + ",speed:" + speed + ",volume:" + volume + ",language:" + language);
        RemoteTtsServiceApi.getInstance(Utility.getUid(getContext()))
                .tts(edtInputText.getText().toString(), speed, volume,language , new TtsCallback());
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

    private File getSaveFilePath() {
        File file = new File(Environment.getExternalStorageDirectory(), "Audio");
        if (!file.exists()) {
            file.mkdirs();
        }
        File wavFile = null;
        wavFile = new File(file, "tts.wav");
        return wavFile;
    }

    class TtsCallback implements Callback<ResponseBody> {

        @Override
        public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {

            File file = getSaveFilePath();
            try {
                file.createNewFile();
                Files.asByteSink(file).write(response.body().bytes());
                showPlayTTsView();
            } catch (Exception e) {
                e.printStackTrace();
            }
            showNormalView();

        }

        @Override
        public void onFailure(Call<ResponseBody> call, Throwable t) {
            showNormalView();
            Toast.makeText(getContext(), R.string.no_network, Toast.LENGTH_SHORT).show();
            t.printStackTrace();
        }
    }


    private void showPlayTTsView() {
        if (resultDialog != null && resultDialog.isShowing()) {
            return;
        }
        resultDialog = new Dialog(getContext(), android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        resultDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        resultDialog.getWindow().getAttributes().windowAnimations = R.style.DialogAnimation;

        View view = resultDialog.getLayoutInflater().inflate(R.layout.dialog_tts_result, null);
        TextView txtTtsResult = view.findViewById(R.id.txtTtsResult);
        txtTtsResult.setText(edtInputText.getText());
        ImageButton btnBack = view.findViewById(R.id.btnBack);
        ImageButton btnPlay = view.findViewById(R.id.btnPlayTTs);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resultDialog.dismiss();
            }
        });
        btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playTts(getSaveFilePath());
            }
        });
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        params.topMargin = (int) Utility.convertDpToPixel(40f, getActivity());

        resultDialog.setContentView(view, params);
        resultDialog.show();
    }
}
