package com.jojocode.mhorporn.notify;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.jojocode.mhorporn.R;
import com.jojocode.mhorporn.StatusActivity;

/** ช่องแจ้งเตือนของแอป และการแสดงแจ้งเตือนตอนแอปเปิดอยู่ */
public final class NotificationHelper {

    // ต้องตรงกับ PushNotificationService.ANDROID_CHANNEL_ID ฝั่งเซิร์ฟเวอร์
    public static final String CHANNEL_ID = "queue_alerts";

    private NotificationHelper() {
    }

    /** สร้างช่องแจ้งเตือนความสำคัญสูง (มีเสียง สั่น และขึ้นบนหน้าจอล็อก) เรียกครั้งเดียวตอนเปิดแอป */
    public static void createChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, context.getString(R.string.channel_name), NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(context.getString(R.string.channel_description));
        channel.enableVibration(true);
        channel.setVibrationPattern(new long[]{0, 400, 200, 400, 200, 800});
        channel.setLockscreenVisibility(android.app.Notification.VISIBILITY_PUBLIC);
        channel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build());
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    public static boolean canNotify(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    /** แสดงแจ้งเตือน (ใช้ตอนแอปเปิดอยู่ ถ้าแอปปิดอยู่ ระบบ Android แสดงให้เอง) */
    public static void show(Context context, String title, String body) {
        if (!canNotify(context)) {
            return;
        }
        Intent intent = new Intent(context, StatusActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent open = PendingIntent.getActivity(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_queue)
                .setColor(ContextCompat.getColor(context, R.color.brand_green))
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(open);
        try {
            NotificationManagerCompat.from(context).notify((int) System.currentTimeMillis(), builder.build());
        } catch (SecurityException ignored) {
            // ผู้ใช้ปิดสิทธิ์แจ้งเตือนระหว่างนั้น
        }
    }
}
