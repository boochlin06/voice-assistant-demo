package com.emotionbot.voice.activity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.emotionbot.voice.R;
import com.emotionbot.voice.adapter.BottomAdapter;
import com.emotionbot.voice.fragment.AsrFragment;
import com.emotionbot.voice.fragment.TranscriptFragment;
import com.emotionbot.voice.fragment.TtsFragment;
import com.emotionbot.voice.widget.NonSwipeableViewPager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.yanzhenjie.permission.AndPermission;
import com.yanzhenjie.permission.runtime.Permission;

import butterknife.BindView;
import butterknife.ButterKnife;
import tech.oom.idealrecorder.IdealRecorder;

public class MainActivity extends AppCompatActivity {

    @BindView(R.id.vpContent)
    NonSwipeableViewPager vpContent;
    @BindView(R.id.navBottom)
    BottomNavigationView navBottom;
    BottomAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main);
        ButterKnife.bind(this);
        initView();
        checkPermission();
    }

    @SuppressLint("WrongConstant")
    private void checkPermission() {
        AndPermission.with(this)
                .runtime()
                .permission(Permission.Group.STORAGE)
                .onGranted(permissions -> {
                    AndPermission.with(this)
                            .runtime()
                            .permission(Permission.Group.MICROPHONE)
                            .onGranted(permissions1 -> {
                                AndPermission.with(this)
                                        .runtime()
                                        .permission(Permission.READ_PHONE_STATE)
                                        .onGranted(permissions2 -> {
                                        })
                                        .onDenied(permissions2 -> {
                                        })
                                        .start();
                            })
                            .onDenied(permissions1 -> {
                            })
                            .start();
                    // Storage permission are allowed.
                })
                .onDenied(permissions -> {
                    // Storage permission are not allowed.
                })
                .start();
        AndPermission.with(this)
                .runtime()
                .permission(Permission.Group.MICROPHONE)
                .onGranted(permissions -> {
                    AndPermission.with(this)
                            .runtime()
                            .permission(Permission.READ_PHONE_STATE)
                            .onGranted(permissions1 -> {
                            })
                            .onDenied(permissions1 -> {
                            })
                            .start();
                })
                .onDenied(permissions -> {
                })
                .start();
        AndPermission.with(this)
                .runtime()
                .permission(Permission.READ_PHONE_STATE)
                .onGranted(permissions -> {
                })
                .onDenied(permissions -> {
                })
                .start();
    }

    private void initView() {
        navBottom.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
                switch (menuItem.getItemId()) {
                    case R.id.navigation_home:
                        vpContent.setCurrentItem(2);
                        return true;
//                    case R.id.navigation_tts:
//                        vpContent.setCurrentItem(1);
//                        return true;
                    case R.id.navigation_asr:
                        vpContent.setCurrentItem(0);
                        return true;
                }
                return false;
            }
        });
        setupViewPager(vpContent);
        vpContent.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                navBottom.getMenu().getItem(position).setChecked(true);
                IdealRecorder.getInstance().stop();
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });

    }

    private void setupViewPager(ViewPager viewPager) {
        adapter = new BottomAdapter(getSupportFragmentManager());
        adapter.addFragment(new AsrFragment());
//        adapter.addFragment(new TranscriptFragment(new ViewPagerCallback() {
////            @Override
////            public void lock() {
////                vpContent.lock();
////            }
////
////            @Override
////            public void unlock() {
////                vpContent.unlock();
////            }
////        }));
//        adapter.addFragment(new TtsFragment());
        viewPager.setAdapter(adapter);
    }

    public interface ViewPagerCallback {
        void lock();

        void unlock();
    }
}
