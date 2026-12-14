package com.example.carrentalsystem;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class MainActivity extends AppCompatActivity {

    private static final int SPLASH_DISPLAY_LENGTH = 2000;
    private Handler handler;
    private Runnable launchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        handler = new Handler(Looper.getMainLooper());
        launchRunnable = new Runnable() {
            @Override
            public void run() {
                Intent mainIntent = new Intent(MainActivity.this, ChooseActor.class);
                MainActivity.this.startActivity(mainIntent);
                MainActivity.this.finish();
            }
        };
        handler.postDelayed(launchRunnable, SPLASH_DISPLAY_LENGTH);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && launchRunnable != null) {
            handler.removeCallbacks(launchRunnable);
        }
    }
}
