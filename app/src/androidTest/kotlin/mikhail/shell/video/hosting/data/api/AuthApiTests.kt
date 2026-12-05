package mikhail.shell.video.hosting.data.api

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.gson.Gson
import com.google.gson.JsonParser
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import mikhail.shell.video.hosting.data.dto.UserCreationRequest
import mikhail.shell.video.hosting.domain.models.AuthModel
import mikhail.shell.video.hosting.domain.models.UserNameCheckPurpose
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Headers
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class AuthApiTests {
    @get:Rule
    val hiltAndroidRule = HiltAndroidRule(this)

    @Inject
    lateinit var server: MockWebServer

    @Inject
    lateinit var gson: Gson

    @Inject
    lateinit var api: AuthApi

    @Before
    fun init() {
        hiltAndroidRule.inject()
    }

    @Test
    fun signIn_correctCredentials_returnsAuthModel() = runTest {
        val expectedAuthModel = AuthModel(
            token = "some_token",
            userId = 1
        )
        server.enqueue(
            MockResponse(
                code = 200,
                headers = standardJsonHeader,
                body = """
                    {
                        "token": "some_token",
                        "user_id": 1
                    }
                """.trimIndent()
            )
        )
        val actualAuthModel = api.signInWithPassword(
            email = "some@email.com",
            password = "some_password"
        )

        val recordedRequest = server.takeRequest()
        val actualSignInRequest = recordedRequest.body!!.utf8().getFromFormUrlEncoded()
        Assert.assertEquals("some@email.com", actualSignInRequest["user_name"])
        Assert.assertEquals("some_password", actualSignInRequest["password"])

        Assert.assertEquals(expectedAuthModel, actualAuthModel)
    }

    @Test
    fun requestSignUpWithPassword_validUserName_returnsSuccess() = runTest {
        server.enqueue(
            MockResponse(code = 200)
        )
        api.requestSigningUpWithPassword("some@mail.com")
        val recordedRequest = server.takeRequest()
        val requestData = recordedRequest.body!!.utf8().getFromFormUrlEncoded()
        val actualEmail = requestData["user_name"]
        Assert.assertEquals("some@mail.com", actualEmail)
    }

    @Test
    fun verifySignUpWithPassword_validCredentials_returnsSignUpToken() = runTest {
        server.enqueue(
            MockResponse(
                code = 200,
                headers = Headers.headersOf("Content-Type", "text/plain"),
                body = "token"
            )
        )
        val actualToken = api.verifySigningUpWithPassword(
            userName = "some@mail.com",
            code = "abcd"
        )

        val recordedRequest = server.takeRequest()
        val actualRequestData = recordedRequest.body!!.utf8().getFromFormUrlEncoded()
        Assert.assertEquals("some@mail.com", actualRequestData["user_name"])
        Assert.assertEquals("abcd", actualRequestData["code"])

        Assert.assertEquals("token", actualToken)
    }

    @Test
    fun confirmSignUpWithPassword_validRequestData_returnsAuthModel () = runTest {
        server.enqueue(
            MockResponse(
                code = 200,
                headers = standardJsonHeader,
                """
                    {
                        "token": "long_lived_token",
                        "user_id": 1
                    }
                """.trimIndent()
            )
        )
        val expectedAuthModel = AuthModel(
            token = "long_lived_token",
            userId = 1L
        )
        val actualAuthModel = api.confirmSigningUpWithPassword(
            token = "short_lived_token",
            user = UserCreationRequest(
                nick = "some_nick",
                password = "some_password"
            )
        )

        val recordedRequest = server.takeRequest()
        val actualShortLivedToken = recordedRequest.headers["Authorization"]!!.substringAfter("Bearer ")
        Assert.assertEquals("short_lived_token", actualShortLivedToken)
        val expectedUserCreationRequest = JsonParser.parseString("""
            {
                "nick": "some_nick",
                "password": "some_password"
            }
        """.trimIndent())
        val actualUserCreationRequest = JsonParser.parseString(recordedRequest.body!!.utf8())
        Assert.assertEquals(expectedUserCreationRequest, actualUserCreationRequest)

        Assert.assertEquals(expectedAuthModel, actualAuthModel)
    }

    @Test
    fun requestPasswordReset_validUserName_returnsSuccess() = runTest {
        server.enqueue(
            MockResponse(
                code = 200,
                headers = Headers.headersOf("Content-Type", "text/plain"),
                body = "1"
            )
        )
        api.requestPasswordReset("some@mail.com")
        val recordedRequest = server.takeRequest()
        val requestData = recordedRequest.body!!.utf8().getFromFormUrlEncoded()
        val actualUserName = requestData["user_name"]
        Assert.assertEquals("some@mail.com", actualUserName)
    }

    @Test
    fun verifyPasswordReset_validCredentials_returnsSignUpToken() = runTest {
        server.enqueue(
            MockResponse(
                code = 200,
                headers = Headers.headersOf("Content-Type", "text/plain"),
                body = "token"
            )
        )
        val actualToken = api.verifyPasswordReset(
            userId = 1,
            code = "abcd"
        )

        val recordedRequest = server.takeRequest()
        val actualRequestData = recordedRequest.body!!.utf8().getFromFormUrlEncoded()
        Assert.assertEquals(1L, actualRequestData["user_id"]!!.toLong())
        Assert.assertEquals("abcd", actualRequestData["code"])

        Assert.assertEquals("token", actualToken)
    }

    @Test
    fun confirmPasswordReset_validRequestData_returnsAuthModel () = runTest {
        server.enqueue(
            MockResponse(
                code = 200,
                headers = standardJsonHeader,
                """
                    {
                        "token": "long_lived_token",
                        "user_id": 1
                    }
                """.trimIndent()
            )
        )
        val expectedAuthModel = AuthModel(
            token = "long_lived_token",
            userId = 1L
        )
        val actualAuthModel = api.confirmPasswordReset(
            token = "short_lived_token",
            password = "some_password"
        )

        val recordedRequest = server.takeRequest()
        val actualShortLivedToken = recordedRequest.headers["Authorization"]!!.substringAfter("Bearer ")
        Assert.assertEquals("short_lived_token", actualShortLivedToken)
        val actualRequestData = recordedRequest.body!!.utf8().getFromFormUrlEncoded()
        Assert.assertEquals("some_password", actualRequestData["password"])

        Assert.assertEquals(expectedAuthModel, actualAuthModel)
    }

    @Test
    fun signOut_returnsSuccess() = runTest {
        api.signOut() // TODO check jwt in each request or just in one place
    }

    @Test
    fun checkUserName_returnsSuccess() = runTest {
        val purposeStrings = listOf("sign_in", "sign_up", "reset")
        val purposeEntries = UserNameCheckPurpose.entries
        for ((purposeString, purpose) in purposeStrings zip purposeEntries) {
            server.enqueue(MockResponse(code = 200))
            api.checkUserName(
                userName = "some@mail.com",
                purpose = purpose
            )
            val recordedRequest = server.takeRequest()
            val actualUserName = recordedRequest.url.queryParameter("user_name")
            val actualPurpose = recordedRequest.url.queryParameter("purpose")
            Assert.assertEquals("some@mail.com", actualUserName)
            Assert.assertEquals(purposeString, actualPurpose)
        }
    }

    @After
    fun clear() {
        server.close()
    }
}