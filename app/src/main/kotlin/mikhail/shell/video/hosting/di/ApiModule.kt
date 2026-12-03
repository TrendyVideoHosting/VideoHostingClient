package mikhail.shell.video.hosting.di

import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import mikhail.shell.video.hosting.data.api.AuthApi
import mikhail.shell.video.hosting.data.api.ChannelApi
import mikhail.shell.video.hosting.data.api.CommentApi
import mikhail.shell.video.hosting.data.api.UserApi
import mikhail.shell.video.hosting.data.api.VideoApi
import mikhail.shell.video.hosting.data.converters.EnumConverterFactory
import mikhail.shell.video.hosting.data.converters.InstantConverter
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.create
import javax.inject.Named
import javax.inject.Singleton
import kotlin.time.Instant

@Module
@InstallIn(SingletonComponent::class)
object ApiModule {
    @Provides
    @Singleton
    fun provideGson(instantConverter: InstantConverter) = GsonBuilder()
        .registerTypeAdapter(Instant::class.java, instantConverter)
        .create()

    @Provides
    @Singleton
    fun provideGsonConverterFactory(gson: Gson) = GsonConverterFactory.create(gson)

    @Provides
    @Singleton
    fun provideScalarsConverterFactory() = ScalarsConverterFactory.create()

    @Provides
    @Singleton
    fun provideRetrofit(
        httpClient: OkHttpClient,
        @Named("baseUrl") baseUrl: String,
        enumConverterFactory: EnumConverterFactory,
        scalarsConverterFactory: ScalarsConverterFactory,
        gsonConverterFactory: GsonConverterFactory
    ) = Retrofit.Builder()
        .client(httpClient)
        .baseUrl(baseUrl)
        .addConverterFactory(enumConverterFactory)
        .addConverterFactory(scalarsConverterFactory)
        .addConverterFactory(gsonConverterFactory)
        .build()

    @Provides
    @Singleton
    fun provideVideoApi(retrofit: Retrofit) = retrofit.create<VideoApi>()

    @Provides
    @Singleton
    fun provideChannelApi(retrofit: Retrofit) = retrofit.create<ChannelApi>()

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit) = retrofit.create<AuthApi>()

    @Provides
    @Singleton
    fun provideCommentApi(retrofit: Retrofit) = retrofit.create<CommentApi>()

    @Provides
    @Singleton
    fun provideUserApi(retrofit: Retrofit) = retrofit.create<UserApi>()

    @Provides
    @Singleton
    fun provideFCM() = Firebase.messaging.apply {
        isAutoInitEnabled = false
    }
}