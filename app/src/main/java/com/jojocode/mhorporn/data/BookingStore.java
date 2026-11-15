package com.jojocode.mhorporn.data;

import android.content.Context;
import android.content.SharedPreferences;

/** จำรหัสคิวที่จองไว้ในเครื่อง เปิดแอปครั้งต่อไปจะไปหน้าสถานะคิวทันที */
public final class BookingStore {

    private static final String PREFS = "booking";
    private static final String KEY_TOKEN = "queue_token";

    private BookingStore() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static String getToken(Context context) {
        return prefs(context).getString(KEY_TOKEN, null);
    }

    public static boolean hasBooking(Context context) {
        return getToken(context) != null;
    }

    public static void save(Context context, String queueToken) {
        prefs(context).edit().putString(KEY_TOKEN, queueToken).apply();
    }

    public static void clear(Context context) {
        prefs(context).edit().remove(KEY_TOKEN).apply();
    }
}
