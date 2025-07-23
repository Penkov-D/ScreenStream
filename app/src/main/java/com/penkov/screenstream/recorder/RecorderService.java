package com.penkov.screenstream.recorder;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.MediaRecorder;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Surface;

import androidx.core.app.NotificationCompat;

import com.penkov.screenstream.notifications.NotificationChannelHelper;

import java.io.IOException;

public class RecorderService extends Service
{
    private static final String TAG = RecorderService.class.getSimpleName();

    public static final String ACTION_START = "start";
    public static final String ACTION_STOP = "stop";

    public static final String EXTRA_RESULT_CODE = "result_code";
    public static final String EXTRA_DATA = "data";
    public static final String EXTRA_DISPLAY_WIDTH = "display_width";
    public static final String EXTRA_DISPLAY_HEIGHT = "display_height";
    public static final String EXTRA_DISPLAY_DPI = "display_dpi";

    private MediaProjection mediaProjection;
    private MediaRecorder mediaRecorder;
    private VirtualDisplay virtualDisplay;

    private static final int MISSED_VALUE = -1;

    private int mWidth = MISSED_VALUE;
    private int mHeight = MISSED_VALUE;
    private int mDpi = MISSED_VALUE;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId)
    {
        Log.i(TAG, "onStartCommand");

        if (intent == null || intent.getAction() == null) return START_NOT_STICKY;

        if (intent.getAction().equals(ACTION_START))
        {
            int resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED);
            Intent data = intent.getParcelableExtra(EXTRA_DATA);

            this.mWidth = intent.getIntExtra(EXTRA_DISPLAY_WIDTH, MISSED_VALUE);
            this.mHeight = intent.getIntExtra(EXTRA_DISPLAY_HEIGHT, MISSED_VALUE);
            this.mDpi = intent.getIntExtra(EXTRA_DISPLAY_DPI, MISSED_VALUE);

            if (data != null &&
                    this.mWidth != MISSED_VALUE &&
                    this.mHeight != MISSED_VALUE &&
                    this.mDpi != MISSED_VALUE)
            {
                startRecording(resultCode, data);
            }
        }
        else if (intent.getAction().equals(ACTION_STOP)) {
            stopRecording();
            stopSelf();
        }

        return START_NOT_STICKY;
    }

    private void startRecording(int resultCode, Intent data)
    {
        NotificationChannelHelper channelHelper = new NotificationChannelHelper(this);

        startForeground(1, new NotificationCompat.Builder(
                this, channelHelper.getChannelId())
                .setContentTitle("Recording Screen")
                .setContentText("Screen recording in progress")
                .setSmallIcon(android.R.drawable.ic_btn_speak_now)
                .build());

        MediaProjectionManager projectionManager =
                (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        mediaProjection = projectionManager.getMediaProjection(resultCode, data);

        mediaRecorder = new MediaRecorder();
        // mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mediaRecorder.setVideoSource(MediaRecorder.VideoSource.SURFACE);
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);
        mediaRecorder.setOutputFile(getExternalFilesDir(null) + "/screen_record.mp4");
        mediaRecorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264);
        // mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        mediaRecorder.setVideoSize(this.mWidth, this.mHeight);
        mediaRecorder.setVideoFrameRate(30);
        mediaRecorder.setVideoEncodingBitRate(8 * 1000 * 1000);

        try {
            mediaRecorder.prepare();
        } catch (IOException e) {
            e.printStackTrace();
            stopSelf();
            return;
        }

        mediaProjection.registerCallback(
                new MediaProjection.Callback() {
                    @Override
                    public void onStop() {
                        super.onStop();
                        // stopRecording();
                        // stopSelf();
                    }
                }, null
        );

        Surface surface = mediaRecorder.getSurface();
        virtualDisplay = mediaProjection.createVirtualDisplay(
                "ScreenRecord",
                this.mWidth,
                this.mHeight,
                this.mDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                surface,
                null,
                null
        );

        mediaRecorder.start();
    }

    private void stopRecording() {
        if (virtualDisplay != null) virtualDisplay.release();
        if (mediaRecorder != null) {
            mediaRecorder.stop();
            mediaRecorder.reset();
            mediaRecorder.release();
        }
        if (mediaProjection != null) mediaProjection.stop();
    }


    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
