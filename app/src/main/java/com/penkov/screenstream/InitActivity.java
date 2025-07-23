package com.penkov.screenstream;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class InitActivity extends AppCompatActivity
{
    // Tag used for logging within InitActivity.
    private static final String TAG = InitActivity.class.getSimpleName();

    // Unique request code identifier for the notification permission request.
    private static final int PERMISSION_REQUEST_ID = 9842352;


    /**
     * Initializes the activity layout and checks for notification permission.
     * If permission is granted, launches MainActivity.
     * Otherwise, requests the POST_NOTIFICATIONS permission (Android 13+).
     *
     * @param savedInstanceState The saved state of the activity, if any.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        // EdgeToEdge.enable(this);
        setContentView(R.layout.activity_init);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // If permission granted, start the main activity.
        if (checkNotificationPermissions())
        {
            Log.i(TAG, "Notification permissions granted.");
            startMainActivity();
            return;
        }

        // If permission not granted, ask for them.
        Log.i(TAG, "Notification permissions not granted.");
        askNotificationPermissions();
    }


    /**
     * Checks if the app has permission to post notifications.
     * For Android 12 (API 32) and below, the permission always granted.
     *
     * @return true if notification permission is granted or not needed, false otherwise.
     */
    private boolean checkNotificationPermissions ()
    {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU)
            return true;

        final int permissionStatusCode = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS);

        return permissionStatusCode == PackageManager.PERMISSION_GRANTED;
    }


    /**
     * Requests the POST_NOTIFICATIONS permission on Android 13 (API 33) and above.
     * Does nothing on older versions where the permission is granted by default.
     */
    private void askNotificationPermissions()
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        {
            Log.i(TAG, "Requesting notification permissions.");
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    PERMISSION_REQUEST_ID
            );
        }
    }


    /**
     * Handles the result of the POST_NOTIFICATIONS permission request.
     * If granted, proceeds to launch MainActivity.
     *
     * @param requestCode The request code passed in requestPermissions().
     * @param permissions The requested permissions.
     * @param grantResults The grant results for the corresponding permissions.
     */
    @Override
    public void onRequestPermissionsResult(
            int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults)
    {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_ID)
        {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)
            {
                Log.i(TAG, "Notification permission granted after request.");
                startMainActivity();
            }
            else
            {
                Log.i(TAG, "Notification permission did not granted after request.");
            }
        }
    }


    /**
     * Launches MainActivity and finishes the current activity to remove it from the back stack.
     */
    private void startMainActivity()
    {
        startActivity(
                new Intent(
                        this,
                        MainActivity.class
                )
        );

        finish();
    }
}