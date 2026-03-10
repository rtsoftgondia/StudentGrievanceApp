package com.gpgondia.studentgrievance.utils;

import android.content.SharedPreferences;
import android.util.Log;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG       = "FCM";
    private static final String PREFS     = "fcm_prefs";
    private static final String KEY_TOKEN = "pending_token";

    /**
     * Called when FCM generates a new token (on install, token refresh, etc.)
     * If the user is logged in → save immediately to Firebase.
     * If not logged in yet → save to SharedPreferences so LoginActivity
     * can upload it after sign-in.
     */
    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        Log.d(TAG, "New FCM token received");

        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            saveTokenToFirebase(uid, token);
        } else {
            // Stash it — LoginActivity will pick this up after login
            getSharedPreferences(PREFS, MODE_PRIVATE)
                    .edit().putString(KEY_TOKEN, token).apply();
            Log.d(TAG, "Token stashed in prefs (user not logged in yet)");
        }
    }

    @Override
    public void onMessageReceived(RemoteMessage msg) {
        super.onMessageReceived(msg);

        String title = "Grievance Portal";
        String body  = "You have a new update.";

        if (msg.getData().containsKey("title")) title = msg.getData().get("title");
        if (msg.getData().containsKey("body"))  body  = msg.getData().get("body");

        if (msg.getNotification() != null) {
            if (msg.getNotification().getTitle() != null) title = msg.getNotification().getTitle();
            if (msg.getNotification().getBody()  != null) body  = msg.getNotification().getBody();
        }

        NotificationUtils.sendNotification(this, title, body);
    }

    public static void saveTokenToFirebase(String uid, String token) {
        FirebaseDatabase.getInstance()
                .getReference("users").child(uid).child("fcmToken")
                .setValue(token)
                .addOnSuccessListener(v -> Log.d(TAG, "Token saved to Firebase"))
                .addOnFailureListener(e -> Log.e(TAG, "Token save failed: " + e.getMessage()));
    }
}