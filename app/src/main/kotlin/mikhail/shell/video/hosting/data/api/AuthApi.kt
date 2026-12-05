package mikhail.shell.video.hosting.data.api

import mikhail.shell.video.hosting.data.dto.UserCreationRequest
import mikhail.shell.video.hosting.domain.models.AuthModel
import mikhail.shell.video.hosting.domain.models.UserNameCheckPurpose
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthApi {
    @POST("auth/sign-in/password")
    @FormUrlEncoded
    suspend fun signInWithPassword(
        @Field("user_name") email: String,
        @Field("password") password: String
    ): AuthModel
    @POST("auth/sign-up/password/request")
    @FormUrlEncoded
    suspend fun requestSigningUpWithPassword(@Field("user_name") userName: String)
    @POST("auth/sign-up/password/verification")
    @FormUrlEncoded
    suspend fun verifySigningUpWithPassword(
        @Field("user_name") userName: String,
        @Field("code") code: String
    ): String
    @POST("auth/sign-up/password/confirm")
    suspend fun confirmSigningUpWithPassword(
        @Header("Authorization") token: String,
        @Body user: UserCreationRequest
    ): AuthModel
    @POST("auth/reset/password/request")
    @FormUrlEncoded
    suspend fun requestPasswordReset(@Field("user_name") userName: String): Long
    @POST("auth/reset/password/verification")
    @FormUrlEncoded
    suspend fun verifyPasswordReset(
        @Field("user_id") userId: Long,
        @Field("code") code: String
    ): String
    @POST("auth/reset/password/confirmation")
    @FormUrlEncoded
    suspend fun confirmPasswordReset(
        @Header("Authorization") token: String,
        @Field("password") password: String
    ): AuthModel
    @POST("auth/sign-out")
    suspend fun signOut()
    @GET("auth/existence")
    suspend fun checkUserName(
        @Query("purpose") purpose: UserNameCheckPurpose,
        @Query("user_name") userName: String
    )
}