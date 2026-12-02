package mikhail.shell.video.hosting.di

import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import okhttp3.tls.HandshakeCertificates
import okhttp3.tls.HeldCertificate
import javax.inject.Named
import javax.inject.Singleton

@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [ClientModule::class])
object TestClientModule {
    @Provides
    @Named("baseUrl")
    @Singleton
    fun provideBaseUrl(server: MockWebServer) = server.url("/api/").toUri().toString()

    @Provides
    @Singleton
    fun provideCertificate() = HeldCertificate.Builder()
        .addSubjectAlternativeName("localhost")
        .build()

    @Provides
    @Singleton // TODO replace with factorish
    fun provideMockWebServer(
        certificate: HeldCertificate
    ): MockWebServer {
        val server = MockWebServer()
        val serverCertificates = HandshakeCertificates.Builder()
            .heldCertificate(certificate)
            .build()
        server.useHttps(serverCertificates.sslSocketFactory())
        server.start()
        return server
    }

    @Provides
    @Singleton
    fun provideHttpClient(certificate: HeldCertificate): OkHttpClient {
        val clientCertificates = HandshakeCertificates.Builder()
            .addTrustedCertificate(certificate.certificate)
            .build()
        return OkHttpClient.Builder()
            .sslSocketFactory(
                clientCertificates.sslSocketFactory(),
                clientCertificates.trustManager
            )
            .build()
    }
}