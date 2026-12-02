package mikhail.shell.video.hosting.data.api

import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import okhttp3.HttpUrl
import org.junit.Assert
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@HiltAndroidTest
class MockServerUtilsTests {
    @get:Rule
    val hiltAndroidRule = HiltAndroidRule(this)
    private val scheme = "https"
    private val host = "some.domain.com"
    @Test
    fun getPathVariables_correctTemplate_returnsMapOfVariables() {
        val pattern = "/some/path/to/{var_1}/and/{var_2}"
        val url = HttpUrl.Builder()
            .scheme(scheme)
            .host(host)
            .encodedPath("/some/path/to/1/and/2")
            .build()
        val expectedVariables = mapOf(
            "var_1" to "1",
            "var_2" to "2"
        )
        val actualVariables = url.getPathVariables(pattern)
        Assert.assertEquals(expectedVariables, actualVariables)
    }
    @Test
    fun getPathVariables_notCorrectTemplate_throws() {
        val pattern = "/another/path/to/{var_1}/and/{var_2}"
        val url = HttpUrl.Builder()
            .scheme(scheme)
            .host(host)
            .encodedPath("/some/path/to/1/and/2")
            .build()
        Assert.assertThrows(IllegalArgumentException::class.java) {
            url.getPathVariables(pattern)
        }
    }
}