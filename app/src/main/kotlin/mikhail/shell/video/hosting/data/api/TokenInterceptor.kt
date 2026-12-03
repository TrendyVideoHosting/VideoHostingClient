package mikhail.shell.video.hosting.data.api

import mikhail.shell.video.hosting.domain.providers.UserDetailsProvider
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenInterceptor @Inject constructor(
    private val provider: UserDetailsProvider
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()
        val token = provider.get().token
        val url = originalRequest.url.toString()
        if (
            !(url.contains("auth") && !url.contains("sign-out"))
            && !(url.contains("users/existence") && url.contains("sign_up"))
        ) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        return chain.proceed(requestBuilder.build())
    }
}