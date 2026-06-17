package com.dms.app.api;

import com.dms.app.models.ApiResponse;
import com.dms.app.models.Disaster;
import com.dms.app.models.HelpRequest;
import com.dms.app.models.Helpline;
import com.dms.app.models.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;

/**
 * API Service interface for all backend endpoints
 */
public interface ApiService {
    
    // ==================== Authentication APIs ====================
    
    /**
     * User login API
     * POST: login_api.php
     */
    @FormUrlEncoded
    @POST("login_api.php")
    Call<ApiResponse> loginUser(
            @Field("email") String email,
            @Field("password") String password
    );
    
    /**
     * User registration API
     * POST: register_api.php
     */
    @FormUrlEncoded
    @POST("register_api.php")
    Call<ApiResponse> registerUser(
            @Field("name") String name,
            @Field("email") String email,
            @Field("phone") String phone,
            @Field("password") String password
    );
    
    /**
     * Get user profile
     * POST: get_profile.php
     */
    @FormUrlEncoded
    @POST("get_profile.php")
    Call<ApiResponse> getUserProfile(
            @Field("user_id") String userId
    );
    
    /**
     * Update user profile
     * POST: update_profile.php
     */
    @FormUrlEncoded
    @POST("update_profile.php")
    Call<ApiResponse> updateUserProfile(
            @Field("user_id") String userId,
            @Field("name") String name,
            @Field("phone") String phone,
            @Field("address") String address
    );
    
    // ==================== Help Request APIs ====================
    
    /**
     * Send help request
     * POST: send_help.php
     */
    @FormUrlEncoded
    @POST("send_help.php")
    Call<ApiResponse> sendHelpRequest(
            @Field("user_id") String userId,
            @Field("message") String message,
            @Field("latitude") double latitude,
            @Field("longitude") double longitude
    );
    
    // ==================== Disaster Management APIs ====================
    
    /**
     * Report a disaster
     * POST: report_disaster.php
     */
    @FormUrlEncoded
    @POST("report_disaster.php")
    Call<ApiResponse> reportDisaster(
            @Field("user_id") String userId,
            @Field("disaster_type") String disasterType,
            @Field("description") String description,
            @Field("latitude") double latitude,
            @Field("longitude") double longitude,
            @Field("severity") String severity
    );
    
    /**
     * Get all disasters
     * GET: get_disasters.php
     */
    @GET("get_disasters.php")
    Call<List<Disaster>> getAllDisasters();
    
    // ==================== Helpline APIs ====================
    
    /**
     * Get all helplines
     * GET: get_helplines.php
     */
    @GET("get_helplines.php")
    Call<List<Helpline>> getAllHelplines();
    
    // ==================== Alert APIs ====================
    
    /**
     * Get all alerts/notifications
     * GET: get_alerts.php
     */
    @GET("get_alerts.php")
    Call<List<HelpRequest>> getAllAlerts();
}
