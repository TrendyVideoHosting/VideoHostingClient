package mikhail.shell.video.hosting.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import mikhail.shell.video.hosting.data.providers.AndroidFileProvider
import mikhail.shell.video.hosting.data.providers.AndroidUiPreferencesProvider
import mikhail.shell.video.hosting.data.providers.AndroidUserDetailsProvider
import mikhail.shell.video.hosting.data.repositories.AuthRepositoryWithApi
import mikhail.shell.video.hosting.data.repositories.ChannelRepositoryWithApi
import mikhail.shell.video.hosting.data.repositories.CommentRepositoryWithApi
import mikhail.shell.video.hosting.data.repositories.UserRepositoryWithApi
import mikhail.shell.video.hosting.data.repositories.VideoRepositoryWithApi
import mikhail.shell.video.hosting.domain.providers.FileProvider
import mikhail.shell.video.hosting.domain.providers.UiPreferencesProvider
import mikhail.shell.video.hosting.domain.providers.UserDetailsProvider
import mikhail.shell.video.hosting.domain.repositories.AuthRepository
import mikhail.shell.video.hosting.domain.repositories.ChannelRepository
import mikhail.shell.video.hosting.domain.repositories.CommentRepository
import mikhail.shell.video.hosting.domain.repositories.UserRepository
import mikhail.shell.video.hosting.domain.repositories.VideoRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoriesModule {
    @Binds
    @Singleton
    abstract fun bindVideoRepository(repositoryImpl: VideoRepositoryWithApi): VideoRepository

    @Binds
    @Singleton
    abstract fun bindChannelRepository(repositoryWithApi: ChannelRepositoryWithApi): ChannelRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(repositoryWithApi: AuthRepositoryWithApi): AuthRepository

    @Binds
    @Singleton
    abstract fun bindCommentRepository(repositoryWithApi: CommentRepositoryWithApi): CommentRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(repositoryWithApi: UserRepositoryWithApi): UserRepository

    @Binds
    @Singleton
    abstract fun bindUserDetailsProvider(userDetailsProvider: AndroidUserDetailsProvider): UserDetailsProvider

    @Binds
    @Singleton
    abstract fun bindUiPreferencesProvider(provider: AndroidUiPreferencesProvider) : UiPreferencesProvider

    @Binds
    @Singleton
    abstract fun bindFileProvider(provider: AndroidFileProvider): FileProvider
}