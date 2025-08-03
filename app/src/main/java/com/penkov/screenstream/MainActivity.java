package com.penkov.screenstream;

import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.penkov.screenstream.recorder.RecorderService;

import java.util.Objects;

public class MainActivity extends AppCompatActivity
{
    private static final int REQUEST_SCREEN_CAPTURE = 1001;
    private MediaProjectionManager projectionManager;

    private DisplayMetrics displayMetrics;

    private Button button;
    private boolean isOn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        this.button = (Button) findViewById(R.id.button);
        setDisplayMetrics();

        button.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(!isOn) {
                            startScreenCapture();
                            isOn = true;
                        }
                        else {
                            stopRecordingService();
                            isOn = false;
                        }
                    }
                }
        );
    }

    private void setDisplayMetrics()
    {
        this.displayMetrics = new DisplayMetrics();
        WindowManager windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Objects.requireNonNull(getDisplay()).getRealMetrics(this.displayMetrics);
        } else {
            windowManager.getDefaultDisplay().getMetrics(this.displayMetrics);
        }
    }

    private void startScreenCapture()
    {
        projectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        Intent captureIntent = projectionManager.createScreenCaptureIntent();
        startActivityForResult(captureIntent, REQUEST_SCREEN_CAPTURE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data)
    {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_SCREEN_CAPTURE && resultCode == RESULT_OK && data != null) {
            Intent serviceIntent = new Intent(this, RecorderService.class);
            serviceIntent.setAction(RecorderService.ACTION_START);
            serviceIntent.putExtra(RecorderService.EXTRA_RESULT_CODE, resultCode);
            serviceIntent.putExtra(RecorderService.EXTRA_DATA, data);
            serviceIntent.putExtra(RecorderService.EXTRA_DISPLAY_WIDTH, 720  /*displayMetrics.widthPixels*/);
            serviceIntent.putExtra(RecorderService.EXTRA_DISPLAY_HEIGHT, 1280 /*displayMetrics.heightPixels*/);
            serviceIntent.putExtra(RecorderService.EXTRA_DISPLAY_DPI, displayMetrics.densityDpi);
            startForegroundService(serviceIntent);
        }
    }

    private void stopRecordingService() {
        Intent stopIntent = new Intent(this, RecorderService.class);
        stopIntent.setAction(RecorderService.ACTION_STOP);
        startService(stopIntent);
    }
}