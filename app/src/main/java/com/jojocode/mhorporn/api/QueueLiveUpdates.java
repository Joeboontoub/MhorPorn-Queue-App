package com.jojocode.mhorporn.api;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.jojocode.mhorporn.BuildConfig;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

/**
 * ฟังสัญญาณ "คิวเปลี่ยน" แบบ real-time จากเซิร์ฟเวอร์ (ช่องเดียวกับหน้าเว็บและจอ TV)
 * ใช้ตอนหน้าสถานะเปิดอยู่ เพื่อให้หน้าจออัปเดตทันที แทนการรอเช็กเป็นรอบๆ
 *
 * เซิร์ฟเวอร์ใช้ STOMP บน WebSocket (/ws-queue) จึงส่งคำสั่ง STOMP แบบข้อความธรรมดาเอง
 * ไม่ต้องเพิ่มไลบรารี
 */
public class QueueLiveUpdates {

    public interface Listener {
        void onQueueChanged();

        void onConnectionChanged(boolean connected);
    }

    private static final String NULL = "\u0000"; // STOMP frame ปิดท้ายด้วยตัวอักษร null
    private static final long RECONNECT_MS = 5_000;

    private final OkHttpClient http = new OkHttpClient.Builder()
            .pingInterval(20, TimeUnit.SECONDS) // กันการเชื่อมต่อหลุดเงียบๆ บนมือถือ
            .build();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Listener listener;
    private volatile WebSocket socket; // อ่านจาก thread ของ OkHttp ด้วย
    private boolean running;

    public QueueLiveUpdates(Listener listener) {
        this.listener = listener;
    }

    public void start() {
        running = true;
        connect();
    }

    public void stop() {
        running = false;
        main.removeCallbacksAndMessages(null);
        if (socket != null) {
            socket.close(1000, "screen closed");
            socket = null;
        }
    }

    private void connect() {
        // http://host:8080/ -> ws://host:8080/ws-queue/websocket (ทางเข้า WebSocket โดยตรงของ SockJS)
        String url = BuildConfig.SERVER_URL.replaceFirst("^http", "ws") + "ws-queue/websocket";
        socket = http.newWebSocket(new Request.Builder().url(url).build(), new WebSocketListener() {
            @Override
            public void onOpen(@NonNull WebSocket ws, @NonNull Response response) {
                ws.send("CONNECT\naccept-version:1.2\nheart-beat:0,0\n\n" + NULL);
            }

            @Override
            public void onMessage(@NonNull WebSocket ws, @NonNull String text) {
                if (text.startsWith("CONNECTED")) {
                    ws.send("SUBSCRIBE\nid:sub-0\ndestination:/topic/queue-updates\n\n" + NULL);
                    main.post(() -> listener.onConnectionChanged(true));
                } else if (text.startsWith("MESSAGE")) {
                    main.post(listener::onQueueChanged);
                }
            }

            @Override
            public void onFailure(@NonNull WebSocket ws, @NonNull Throwable t, Response response) {
                if (ws != socket) return; // การเชื่อมต่อเก่าที่ปิดไปแล้ว ไม่ต้องสนใจ
                main.post(() -> listener.onConnectionChanged(false));
                scheduleReconnect();
            }

            @Override
            public void onClosed(@NonNull WebSocket ws, int code, @NonNull String reason) {
                if (ws != socket) return;
                scheduleReconnect();
            }
        });
    }

    private void scheduleReconnect() {
        main.postDelayed(() -> {
            if (running) {
                connect();
            }
        }, RECONNECT_MS);
    }
}
