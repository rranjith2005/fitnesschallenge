package com.simats.fitnesschallenge.service;

import com.simats.fitnesschallenge.model.AvailableChallengesResponse; // ADDED
import com.simats.fitnesschallenge.model.CaloriesHistoryResponse;
import com.simats.fitnesschallenge.model.ChallengeLeaderboardResponse;
import com.simats.fitnesschallenge.model.CheckEmailResponse;
import com.simats.fitnesschallenge.model.CreateChallengeResponse; // ADDED
import com.simats.fitnesschallenge.model.FindWarriorsResponse;
import com.simats.fitnesschallenge.model.GenericResponse; // ADDED
import com.simats.fitnesschallenge.model.InvitesResponse; // ADDED
import com.simats.fitnesschallenge.model.LeaderboardResponse;
import com.simats.fitnesschallenge.model.MyWarriorsResponse;
//import com.saveetha.fitnesschallenge.model.PhotoUploadResponse;
import com.simats.fitnesschallenge.model.StepSaveResponse;
import com.simats.fitnesschallenge.model.StepsHistoryResponse;
import com.simats.fitnesschallenge.model.UserChallengesResponse; // ADDED
import com.simats.fitnesschallenge.model.UserGoalsResponse;
import com.simats.fitnesschallenge.model.UserProfileResponse;
import com.simats.fitnesschallenge.model.WarriorRequestsResponse;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    // --- Existing User & Admin Methods (Unchanged) ---
    @FormUrlEncoded
    @POST("login.php")
    Call<LoginResponse> login(@Field("email") String email, @Field("password")String password);

    @FormUrlEncoded
    @POST("signup.php")
    Call<User_signupResponse> registerUser(
            @Field("full_name") String fullName,
            @Field("email") String email,
            @Field("password") String password,
            @Field("confirm_password") String confirmPassword
    );
    @FormUrlEncoded
    @POST("admin_signup.php")
    Call<User_signupResponse> registerAdmin(
            @Field("name") String name,
            @Field("email") String email,
            @Field("password") String password
    );

    @FormUrlEncoded
    @POST("google_signup.php")
    Call<User_signupResponse> registerWithGoogle(@Field("idToken") String idToken);

    // --- Existing Steps & Calories Methods (Unchanged) ---
    //... inside your ApiService.java interface

    // Make sure this method in your ApiService.java looks like this:

    @FormUrlEncoded
    @POST("save_steps.php")
    Call<StepSaveResponse> saveSteps(
            @Field("user_id") int userId,
            @Field("device_id") String deviceId,
            @Field("steps") int steps,
            @Field("calories") float calories,
            @Field("distance_km") float distance_km // This new field is crucial
    );
//...

    @GET("get_steps_history.php")
    Call<StepsHistoryResponse> getStepsHistory(@Query("user_id") int userId);

    @GET("get_calories_history.php")
    Call<CaloriesHistoryResponse> getCaloriesHistory(@Query("user_id") int userId);


    // --- ADDED: New Methods for the Challenge System ---

    /**
     * Creates a new challenge as a regular user.
     */
    @FormUrlEncoded
    @POST("user_create_challenge.php")
    Call<CreateChallengeResponse> createChallenge(
            @Field("creator_user_id") int creatorUserId,
            @Field("title") String title,
            @Field("description") String description,
            @Field("mode") String mode,
            @Field("metric") String metric,
            @Field("duration") int duration,
            @Field("start_date") String startDate
    );

    /**
     * Gets the list of all public challenges for the "Browse" tab.
     */
    @GET("get_available_challenges.php")
    Call<AvailableChallengesResponse> getAvailableChallenges();

    /**
     * Gets the list of challenges a specific user has joined or created.
     */
    @GET("get_user_challenges.php")
    Call<UserChallengesResponse> getUserChallenges(@Query("user_id") int userId);

    /**
     * Gets the list of pending challenge invitations for a user.
     */
    @GET("get_invites.php")
    Call<InvitesResponse> getInvites(@Query("user_id") int userId);

    /**
     * Allows a user to join a challenge.
     */
    @FormUrlEncoded
    @POST("join_challenge.php")
    Call<GenericResponse> joinChallenge(
            @Field("user_id") int userId,
            @Field("challenge_id") int challengeId
    );
    /**
     * Gets the list of a user's current friends.
     */
    @GET("get_my_warriors.php")
    Call<MyWarriorsResponse> getMyWarriors(@Query("user_id") int userId);

    /**
     * Gets the list of pending friend requests for a user.
     */
    @GET("get_warrior_requests.php")
    Call<WarriorRequestsResponse> getWarriorRequests(@Query("user_id") int userId);

    /**
     * Searches for users to add as friends.
     */
    @GET("find_warriors.php")
    Call<FindWarriorsResponse> findWarriors(@Query("user_id") int userId, @Query("search") String searchTerm);

    /**
     * Sends a friend request from one user to another.
     */
    @FormUrlEncoded
    @POST("send_friend_request.php")
    Call<GenericResponse> sendFriendRequest(
            @Field("sender_id") int senderId,
            @Field("receiver_id") int receiverId
    );

    /**
     * Responds to a pending friend request (accept or reject).
     */
    @FormUrlEncoded
    @POST("respond_friend_request.php")
    Call<GenericResponse> respondToFriendRequest(
            @Field("request_id") int requestId,
            @Field("status") String status // "accepted" or "rejected"
    );
    /**
     * Gets the list of challenges that a user's friends have joined,
     * excluding challenges the user is already in.
     */
    @GET("get_friends_challenges.php")
    Call<UserChallengesResponse> getFriendsChallenges(@Query("user_id") int userId);
    /**
     * Saves the final push-up count for a user in a specific challenge.
     */
    @FormUrlEncoded
    @POST("save_pushup_score.php")
    Call<GenericResponse> savePushupScore(
            @Field("user_id") int userId,
            @Field("challenge_id") int challengeId,
            @Field("count") int count
    );

    /**
     * Gets the ranked leaderboard for the push-up challenge.
     */
    @GET("get_pushup_leaderboard.php")
    Call<LeaderboardResponse> getPushupLeaderboard(@Query("challenge_id") int challengeId);
    // Inside your ApiService.java interface...

    // --- ADDED: New Methods for the User Profile System ---

    /**
     * Gets all profile details for a specific user.
     */
    @GET("get_user_profile.php")
    Call<UserProfileResponse> getUserProfile(@Query("user_id") int userId);

    /**
     * Updates a user's text-based profile information.
     */
    @FormUrlEncoded
    @POST("update_user_profile.php")
    Call<GenericResponse> updateUserProfile(
            @Field("user_id") int userId,
            @Field("full_name") String fullName,
            @Field("username") String username,
            @Field("email") String email,
            @Field("phone") String phone,
            @Field("height") String height,
            @Field("weight") String weight,
            @Field("age") int age,
            @Field("fitness_level") String fitnessLevel,
            @Field("weekly_goal") String weeklyGoal,
            @Field("bio") String bio
    );

    /**
     * Uploads a new profile photo for a user.
     * This requires a Multipart request.
     */
    /**@Multipart
    @POST("upload_profile_photo.php")
    Call<PhotoUploadResponse> uploadProfilePhoto(
            @Part("user_id") RequestBody userId,
            @Part MultipartBody.Part profilePhoto
    );*/
    /**
     * Gets the list of pending challenge invitations for a user.
     */
    @GET("get_challenge_invites.php")
    Call<InvitesResponse> getChallengeInvites(@Query("user_id") int userId);

    /**
     * Responds to a pending challenge invitation (accept or reject).
     */
    @FormUrlEncoded
    @POST("respond_to_challenge_invite.php")
    Call<GenericResponse> respondToChallengeInvite(
            @Field("invite_id") int inviteId,
            @Field("status") String status // "accepted" or "rejected"
    );
    @FormUrlEncoded
    @POST("send_challenge_invite.php")
    Call<GenericResponse> sendChallengeInvite(
            @Field("challenge_id") int challengeId,
            @Field("inviter_id") int inviterId,
            @Field("invitee_id") int inviteeId
    );
    @FormUrlEncoded
    @POST("delete.php")
    Call<GenericResponse> deleteAccount(
            @Field("user_id") int userId,
            @Field("password") String password
    );
    @FormUrlEncoded
    @POST("change_password.php")
    Call<GenericResponse> changePassword(
            @Field("user_id") int userId,
            @Field("new_password") String newPassword
    );
    /**
     * Checks if a user account with the given email already exists.

    /**
     * Triggers the server to generate an OTP and send it to the user's email.
     */
    @FormUrlEncoded
    @POST("check_email.php")
    Call<CheckEmailResponse> checkEmailExists(@Field("email") String email);
    @FormUrlEncoded
    @POST("generateotp.php")
    Call<GenericResponse> generateOtp(@Field("email") String email);

    /**
     * Sends the OTP entered by the user to the server for verification.
     */
    @FormUrlEncoded
    @POST("verify.php")
    Call<GenericResponse> verifyOtp(@Field("otp") String otp);

    /**
     * Sends the new password to the server to complete the reset process.
     */
    @FormUrlEncoded
    @POST("reset.php")
    Call<GenericResponse> resetPassword(
            @Field("new_password") String newPassword,
            @Field("confirm_password") String confirmPassword
    );
    @GET("get_user_goals.php")
    Call<UserGoalsResponse> getUserGoals(@Query("user_id") int userId);

    /**
     * Adds a new goal for a user.
     */
    @FormUrlEncoded
    @POST("add_user_goal.php")
    Call<GenericResponse> addUserGoal(
            @Field("user_id") int userId,
            @Field("title") String title
    );

    /**
     * Deletes a specific goal for a user.
     */
    @FormUrlEncoded
    @POST("delete_user_goal.php")
    Call<GenericResponse> deleteUserGoal(
            @Field("user_id") int userId,
            @Field("goal_id") int goalId
    );
    // Inside your ApiService.java interface...

    /**
     * Gets the ranked leaderboard for a specific challenge (user-created or featured).
     */
    @GET("get_challenge_leaderboard.php")
    Call<ChallengeLeaderboardResponse> getChallengeLeaderboard(@Query("challenge_id") int challengeId);
}