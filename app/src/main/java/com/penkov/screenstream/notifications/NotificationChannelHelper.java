package com.penkov.screenstream.notifications;

import android.app.NotificationChannel;
import android.app.NotificationChannelGroup;
import android.app.NotificationManager;
import android.content.Context;
import android.util.Log;

public class NotificationChannelHelper
{
    // Log tag for NotificationChannelHelper class.
    private static final String TAG = NotificationChannelHelper.class.getSimpleName();

    // ID and name for the notification channel group.
    private static final String GROUP_ID = "NOTIFICATION_GROUP_0";
    private static final String GROUP_NAME = "Notification group 0";

    // ID and name for the notification channel within the group.
    private static final String CHANNEL_ID = "CHANNEL_0";
    private static final String CHANNEL_NAME = "General Notifications";

    // Application context used to access system services.
    private final Context context;


    /**
     * Constructs a NotificationChannelHelper, creating the notification group and channel.
     *
     * @param context The application context used to access system services.
     */
    public NotificationChannelHelper(Context context)
    {
        this.context = context;
        createNotificationGroup();
        createNotificationChannel();
    }


    /**
     * Creates a notification channel group with predefined ID and name.
     * Only effective on Android 8.0 (API 26) and above.
     */
    private void createNotificationGroup()
    {
        Log.i(TAG, "Creating notification group.");

        NotificationChannelGroup group = new NotificationChannelGroup(GROUP_ID, GROUP_NAME);
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        manager.createNotificationChannelGroup(group);
    }


    /**
     * Creates a notification channel with a predefined ID, name, and importance.
     * Associates the channel with the notification group.
     * Only effective on Android 8.0 (API 26) and above.
     */
    private void createNotificationChannel()
    {
        Log.i(TAG, "Creating notification channel.");

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
        );
        channel.setGroup(GROUP_ID);
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        manager.createNotificationChannel(channel);
    }


    /**
     * Returns the ID of the notification channel.
     *
     * @return The notification channel ID as a String.
     */
    public String getChannelId() {
        return CHANNEL_ID;
    }
}
