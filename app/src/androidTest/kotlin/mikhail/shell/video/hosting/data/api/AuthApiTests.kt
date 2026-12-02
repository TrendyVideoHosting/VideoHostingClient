package mikhail.shell.video.hosting.data.api

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.gson.Gson
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import mikhail.shell.video.hosting.domain.models.AuthModel
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.HttpException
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
        val actualAuthModel = api.signInWithPassword("some@email.com", "some_password")
        Assert.assertEquals(expectedAuthModel, actualAuthModel)
    }
    @Test
    fun signIn_notCorrectCredentials_throws400() {
        server.enqueue(
            MockResponse(code = 400)
        )
        Assert.assertThrows(HttpException::class.java) {
            runTest {
                try {
                    api.signInWithPassword("not_valid@email.com", "not_valid_password")
                } catch (e: Exception) {
                    if (e is HttpException && e.code() == 400) {
                        throw e
                    }
                }
            }
        }
    }
    @After
    fun clear() {
        server.close()
    }
}