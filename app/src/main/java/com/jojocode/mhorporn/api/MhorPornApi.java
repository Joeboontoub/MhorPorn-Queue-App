package com.jojocode.mhorporn.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/** REST API ของเซิร์ฟเวอร์ MhorPorn (Spring Boot: AppBookingApiController) */
public interface MhorPornApi {

    @POST("api/v1/bookings")
    Call<QueueStatus> book(@Body BookingRequest request);

    @GET("api/v1/bookings/{token}")
    Call<QueueStatus> status(@Path("token") String token);

    @PUT("api/v1/bookings/{token}/device")
    Call<Void> registerDevice(@Path("token") String token, @Body DeviceRequest request);

    @POST("api/v1/bookings/{token}/cancel")
    Call<QueueStatus> cancel(@Path("token") String token);

    @POST("api/v1/bookings/find")
    Call<QueueStatus> find(@Body FindRequest request);
}
