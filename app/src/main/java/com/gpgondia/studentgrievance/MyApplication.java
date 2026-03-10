package com.gpgondia.studentgrievance;

import android.app.Application;
import com.gpgondia.studentgrievance.utils.NotificationUtils;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        NotificationUtils.createChannel(this);
    }
}

//package com.gpgondia.studentgrievance;
//
//import android.app.Application;
//import android.app.NotificationChannel;
//import android.app.NotificationManager;
//import android.os.Build;
//import androidx.multidex.MultiDex;
//
//public class MyApplication extends Application {
//
//    public static final String CHANNEL_ID = "suggestions_channel";
//    public static final String CHANNEL_NAME = "Suggestions & Grievances";
//
//    @Override
//    public void onCreate() {
//        super.onCreate();
//        MultiDex.install(this);
//        createNotificationChannel();
//    }
//
//    private void createNotificationChannel() {
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//            NotificationChannel channel = new NotificationChannel(
//                    CHANNEL_ID,
//                    CHANNEL_NAME,
//                    NotificationManager.IMPORTANCE_HIGH
//            );
//            channel.setDescription("Notifications for suggestion status updates");
//            NotificationManager manager = getSystemService(NotificationManager.class);
//            if (manager != null) {
//                manager.createNotificationChannel(channel);
//            }
//        }
//    }
//}
