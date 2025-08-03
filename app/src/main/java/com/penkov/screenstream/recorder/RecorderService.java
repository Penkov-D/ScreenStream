package com.penkov.screenstream.recorder;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.media.MediaRecorder;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Surface;

import androidx.core.app.NotificationCompat;

import com.penkov.screenstream.notifications.NotificationChannelHelper;
import com.penkov.screenstream.transmitter.Frame;
import com.penkov.screenstream.transmitter.FrameBuffer;
import com.penkov.screenstream.transmitter.VideoServerManager;

import java.io.IOException;
import java.nio.ByteBuffer;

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


        MediaCodec mediaCodec;
        try {
            mediaCodec = MediaCodec.createEncoderByType("video/avc");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        MediaFormat format = MediaFormat.createVideoFormat("video/avc", mWidth, mHeight);
        format.setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface);
        format.setInteger(MediaFormat.KEY_BIT_RATE, 3 * 1000 * 1000); // 5Mbps
        format.setInteger(MediaFormat.KEY_FRAME_RATE, 20);
        format.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1); // 1 sec I-frame

        mediaCodec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE);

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

        Surface surface = mediaCodec.createInputSurface();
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

        mediaCodec.start();

        new Thread(
                new Runnable() {
                    @Override
                    public void run() {
                        MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();

                        VideoServerManager manager = VideoServerManager.getInstance();

                        manager.startServer(8000);
                        FrameBuffer buffer = manager.getFrameBuffer();

                        while (true) {
                            int index = mediaCodec.dequeueOutputBuffer(bufferInfo, 10000);
                            if (index >= 0) {
                                ByteBuffer encodedData = mediaCodec.getOutputBuffer(index);
                                if (encodedData != null && bufferInfo.size > 0) {
                                    // 🔥 This is your real-time compressed frame (H.264)
                                    byte[] frame = new byte[bufferInfo.size];
                                    encodedData.get(frame);

                                    buffer.addFrame(
                                            new Frame(
                                                    frame,
                                                    0,
                                                    frame.length,
                                                    true
                                            )
                                    );

                                    // TODO: send over network, write to stream, etc.
                                    Log.i(TAG, "Frame size: " + frame.length + " Buffer size: " + buffer.getBufferSize());
                                }

                                mediaCodec.releaseOutputBuffer(index, false);
                            }
                        }
                    }
                }
        ).start();
    }

    private void stopRecording() {
        if (virtualDisplay != null) virtualDisplay.release();
        if (mediaProjection != null) mediaProjection.stop();
    }


    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
