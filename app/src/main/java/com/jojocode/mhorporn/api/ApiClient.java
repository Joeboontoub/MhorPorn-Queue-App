package com.jojocode.mhorporn.api;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.jojocode.mhorporn.BuildConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** สร้างตัวเรียก API ครั้งเดียวแล้วใช้ร่วมกันทั้งแอป */
public final class ApiClient {

    private static MhorPornApi api;

    private ApiClient() {
    }

    public static synchronized MhorPornApi get() {
        if (api == null) {
            OkHttpClient http = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .build();
            api = new Retrofit.Builder()
                    .baseUrl(BuildConfig.SERVER_URL) // ตั้งค่าใน server.properties
                    .client(http)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(MhorPornApi.class);
        }
        return api;
    }

    /** อ่านข้อความผิดพลาดจากเซิร์ฟเวอร์ ({"errors": [...]}) เพื่อแสดงให้ผู้ใช้เห็น */
    public static String errorMessage(Response<?> response) {
        List<String> messages = new ArrayList<>();
        try (ResponseBody body = response.errorBody()) {
            if (body != null) {
                JsonObject json = new Gson().fromJson(body.string(), JsonObject.class);
                if (json != null && json.has("errors")) {
                    json.getAsJsonArray("errors").forEach(e -> messages.add(e.getAsString()));
                }
            }
        } catch (Exception ignored) {
            // เนื้อหาไม่ใช่ JSON ที่คาดไว้ ใช้ข้อความทั่วไปแทน
        }
        if (messages.isEmpty()) {
            return "เกิดข้อผิดพลาดจากเซิร์ฟเวอร์ (รหัส " + response.code() + ")";
        }
        return String.join("\n", messages);
    }

    public static final String NETWORK_ERROR =
            "เชื่อมต่อเซิร์ฟเวอร์ไม่ได้ กรุณาตรวจสอบอินเทอร์เน็ตแล้วลองใหม่";
}
