package mikhail.shell.video.hosting.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import mikhail.shell.video.hosting.BuildConfig.API_BASE_URL
import mikhail.shell.video.hosting.data.api.TokenInterceptor
import okhttp3.OkHttpClient
import javax.inject.Named
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds

@Module
@InstallIn(SingletonComponent::class)
object ClientModule {
    @Provides
    @Named("baseUrl")
    @Singleton
    fun provideBaseUrl() = "$API_BASE_URL/"

    @Provides
    @Singleton
    fun provideHttpClient(tokenInterceptor: TokenInterceptor) = OkHttpClient.Builder()
        .readTimeout(60.seconds)
        .writeTimeout(60.seconds)
        .addInterceptor(tokenInterceptor)
        .build()
}