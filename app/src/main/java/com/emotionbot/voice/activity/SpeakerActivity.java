package com.emotionbot.voice.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.emotionbot.voice.R;
import com.emotionbot.voice.Utility;
import com.emotionbot.voice.adapter.SpeakerAdapter;
import com.emotionbot.voice.model.Speaker;
import com.emotionbot.voice.network.predict.RemotePreditServiceApi;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SpeakerActivity extends AppCompatActivity {
    private static final String TAG = SpeakerActivity.class.getSimpleName();

    @BindView(R.id.btnBack)
    ImageButton btnBack;
    @BindView(R.id.txtTitle)
    TextView txtTitle;
    @BindView(R.id.txtHint)
    TextView txtHint;
    @BindView(R.id.btnRecordStart)
    Button btnRecordStart;
    @BindView(R.id.line1)
    View line1;
    @BindView(R.id.txtSpeakerList)
    TextView txtSpeakerList;
    @BindView(R.id.rcySpeaker)
    RecyclerView rcySpeaker;

    private SpeakerAdapter speakerAdapter;
    private List<Speaker> speakerList;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_speaker);
        ButterKnife.bind(this);
        speakerList = new ArrayList<>();
        speakerAdapter = new SpeakerAdapter(speakerList);
        speakerAdapter.setOnDeleteCallback(new SpeakerAdapter.OnDeleteCallback() {
            @Override
            public void onDelete(Speaker speaker) {
                for (int i = 0; i < speakerList.size(); i++) {
                    if (speakerList.get(i).getSpkrid().equals(speaker.getSpkrid())) {
                        deleteSpeaker(speakerList.get(i).getSpkrid());
                        break;
                    }
                }
                speakerAdapter.setSpeakerList(speakerList);
                speakerAdapter.notifyDataSetChanged();
            }
        });
        rcySpeaker.setLayoutManager(new LinearLayoutManager(this));
        rcySpeaker.setAdapter(speakerAdapter);
    }

    private void querySpeakers() {
        if (!Utility.isNetworkConnect(getApplicationContext())) {
            Toast.makeText(getApplicationContext(), R.string.no_network, Toast.LENGTH_LONG).show();
            return;
        }
        RemotePreditServiceApi.getInstance(Utility.getUid(getApplicationContext())).querySpeakers(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    speakerList = getSpeakerList(response.body().string());
                    speakerAdapter.setSpeakerList(speakerList);
                    speakerAdapter.notifyDataSetChanged();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                t.printStackTrace();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        querySpeakers();
    }

    private List<Speaker> getSpeakerList(String input) {
        Log.d(TAG, "getSpeakerList success result:" + input);
        try {
            JSONObject jsonObject = new JSONObject(input);
            String result = jsonObject.getString("result");
            if (result.isEmpty()) {
                return new ArrayList<>();
            }
            String[] speakers = result.split(",");
            List<Speaker> speakerList = new ArrayList<>();
            for (int i = 0; i < speakers.length; i++) {
                Speaker speaker = new Speaker();
                speaker.setSpkrid(speakers[i]);
                speaker.setName(speakers[i]);
                speakerList.add(speaker);
            }
            return speakerList;
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    private void deleteSpeaker(String spkrid) {
        RemotePreditServiceApi.getInstance(Utility.getUid(getApplicationContext())).delete(spkrid, new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                try {
                    Log.d(TAG, response.body().string());
                    querySpeakers();
                    Toast.makeText(getBaseContext(), R.string.register_delete_sucess, Toast.LENGTH_SHORT).show();
                } catch (IOException e) {
                    Toast.makeText(getBaseContext(), R.string.register_delete_fail, Toast.LENGTH_SHORT).show();
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(getBaseContext(), R.string.register_delete_fail, Toast.LENGTH_SHORT).show();
                t.printStackTrace();
            }
        });
    }

    @OnClick({R.id.btnRecordStart, R.id.btnBack})
    public void OnClick(View view) {
        int id = view.getId();
        if (id == R.id.btnRecordStart) {
            startActivity(new Intent(this, RegisterActivity.class));
        } else if (id == R.id.btnBack) {
            finish();
        }
    }

    private void mockFakeData() {
        for (int i = 0; i < 10; i++) {
            Speaker speaker = new Speaker();
            speaker.setName("Heaton_" + i);
            speaker.setSpkrid("spkrid_" + i);
            speakerList.add(speaker);
        }
    }


}
