package mikhail.shell.video.hosting.data.api

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.gson.Gson
import com.google.gson.JsonParser
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.test.runTest
import mikhail.shell.video.hosting.data.dto.CommentDto
import mikhail.shell.video.hosting.data.dto.CommentWithUserDto
import mikhail.shell.video.hosting.data.dto.UserDto
import mikhail.shell.video.hosting.data.repositories.CommentCreationRequest
import mikhail.shell.video.hosting.data.repositories.CommentEditingRequest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.Instant

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class CommentApiTests {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var server: MockWebServer

    @Inject
    lateinit var gson: Gson

    @Inject
    lateinit var api: CommentApi

    @Before
    fun init() {
        hiltRule.inject()
    }

    @Test
    fun save_validCommentCreationRequest_returnsCommentWithUserDto() = runTest {
        server.enqueue(
            MockResponse(
                code = 200,
                headers = standardJsonHeader,
                body = """
                    {
                      "comment": {
                        "comment_id": 1,
                        "video_id": 1,
                        "user_id": 1,
                        "date_time": "2026-12-05T12:10:00Z",
                        "text": "Some comment."
                      },
                      "user": {
                        "user_id": 1,
                        "nick": "some_nick",
                        "name": "Some Name",
                        "bio": "Some bio.",
                        "tel": "79991234567",
                        "email": "some@mail.com"
                      }
                    }
                """.trimIndent()
            )
        )
        val expectedComment = CommentWithUserDto(
            comment = CommentDto(
                commentId = 1,
                videoId = 1,
                userId = 1,
                dateTime = Instant.parse("2026-12-05T12:10:00Z"),
                text = "Some comment."
            ),
            user = UserDto(
                userId = 1,
                nick = "some_nick",
                name = "Some Name",
                bio = "Some bio.",
                tel = "79991234567",
                email = "some@mail.com"
            )
        )
        val actualComment = api.save(
            comment = CommentCreationRequest(
                videoId = 1,
                text = "Some comment."
            )
        )

        val recorderRequest = server.takeRequest()
        val expectedCommentCreationRequest = JsonParser.parseString(
            """
                {
                  "video_id": 1,
                  "text": "Some comment."
                }
            """.trimIndent()
        )
        val actualCommentCreationRequest = JsonParser.parseString(recorderRequest.body!!.utf8())
        Assert.assertEquals(expectedCommentCreationRequest, actualCommentCreationRequest)

        Assert.assertEquals(expectedComment, actualComment)
    }

    @Test
    fun edit_validCommentCreationRequest_returnsCommentWithUserDto() = runTest {
        server.enqueue(
            MockResponse(
                code = 200,
                headers = standardJsonHeader,
                body = """
                    {
                      "comment": {
                        "comment_id": 1,
                        "video_id": 1,
                        "user_id": 1,
                        "date_time": "2026-12-05T12:10:00Z",
                        "text": "Some comment."
                      },
                      "user": {
                        "user_id": 1,
                        "nick": "some_nick",
                        "name": "Some Name",
                        "bio": "Some bio.",
                        "tel": "79991234567",
                        "email": "some@mail.com"
                      }
                    }
                """.trimIndent()
            )
        )
        val expectedComment = CommentWithUserDto(
            comment = CommentDto(
                commentId = 1,
                videoId = 1,
                userId = 1,
                dateTime = Instant.parse("2026-12-05T12:10:00Z"),
                text = "Some comment."
            ),
            user = UserDto(
                userId = 1,
                nick = "some_nick",
                name = "Some Name",
                bio = "Some bio.",
                tel = "79991234567",
                email = "some@mail.com"
            )
        )
        val actualComment = api.edit(
            comment = CommentEditingRequest(
                commentId = 1,
                text = "Some comment."
            )
        )

        val recorderRequest = server.takeRequest()
        val expectedCommentCreationRequest = JsonParser.parseString(
            """
                {
                  "comment_id": 1,
                  "text": "Some comment."
                }
            """.trimIndent()
        )
        val actualCommentCreationRequest = JsonParser.parseString(recorderRequest.body!!.utf8())
        Assert.assertEquals(expectedCommentCreationRequest, actualCommentCreationRequest)

        Assert.assertEquals(expectedComment, actualComment)
    }

    @Test
    fun fetch_validRequestData_returnsListOfCommentWithUserDtos() = runTest {
        server.enqueue(
            MockResponse(
                code = 200,
                headers = standardJsonHeader,
                body = """
                    [
                      {
                        "comment": {
                          "commentId": 1,
                          "videoId": 1,
                          "userId": 1,
                          "dateTime": "2026-12-05T12:10:00Z",
                          "text": "Great breakdown of the topic, thanks for sharing!"
                        },
                        "user": {
                          "userId": 1,
                          "nick": "alex_dev",
                          "name": "Alexey Smirnov",
                          "bio": "Backend engineer and coffee enthusiast.",
                          "tel": "79991234567",
                          "email": "alex.smirnov@mail.ru"
                        }
                      },
                      {
                        "comment": {
                          "commentId": 2,
                          "videoId": 1,
                          "userId": 2,
                          "dateTime": "2026-12-05T12:15:30Z",
                          "text": "Could you make a follow-up video on error handling?"
                        },
                        "user": {
                          "userId": 2,
                          "nick": "maria_k",
                          "name": "Maria Ivanova",
                          "bio": "Mobile developer learning Kotlin.",
                          "tel": "79169876543",
                          "email": "maria.k@yandex.ru"
                        }
                      },
                      {
                        "comment": {
                          "commentId": 3,
                          "videoId": 1,
                          "userId": 3,
                          "dateTime": "2026-12-05T12:22:45Z",
                          "text": "Super clear explanation at 04:20."
                        },
                        "user": {
                          "userId": 3,
                          "nick": "dmitry_tech",
                          "name": "Dmitry Sokolov",
                          "bio": "Tech lead & open-source contributor.",
                          "tel": "79035554433",
                          "email": "d.sokolov@gmail.com"
                        }
                      }
                    ]
                """.trimIndent()
            )
        )
        val expectedCommentWithUserDtos = listOf(
            CommentWithUserDto(
                comment = CommentDto(
                    commentId = 1,
                    videoId = 1,
                    userId = 1,
                    dateTime = Instant.parse("2026-12-05T12:10:00Z"),
                    text = "Great breakdown of the topic, thanks for sharing!"
                ),
                user = UserDto(
                    userId = 1,
                    nick = "alex_dev",
                    name = "Alexey Smirnov",
                    bio = "Backend engineer and coffee enthusiast.",
                    tel = "79991234567",
                    email = "alex.smirnov@mail.ru"
                )
            ),
            CommentWithUserDto(
                comment = CommentDto(
                    commentId = 2,
                    videoId = 1,
                    userId = 2,
                    dateTime = Instant.parse("2026-12-05T12:15:30Z"),
                    text = "Could you make a follow-up video on error handling?"
                ),
                user = UserDto(
                    userId = 2,
                    nick = "maria_k",
                    name = "Maria Ivanova",
                    bio = "Mobile developer learning Kotlin.",
                    tel = "79169876543",
                    email = "maria.k@yandex.ru"
                )
            ),
            CommentWithUserDto(
                comment = CommentDto(
                    commentId = 3,
                    videoId = 1,
                    userId = 3,
                    dateTime = Instant.parse("2026-12-05T12:22:45Z"),
                    text = "Super clear explanation at 04:20."
                ),
                user = UserDto(
                    userId = 3,
                    nick = "dmitry_tech",
                    name = "Dmitry Sokolov",
                    bio = "Tech lead & open-source contributor.",
                    tel = "79035554433",
                    email = "d.sokolov@gmail.com"
                )
            )
        )

        val recordedRequest = server.takeRequest()
        val pathVariables = recordedRequest.url.getPathVariables("/api/comments/videos/{video_id}")
        val actualVideoId = pathVariables["video_id"]!!.toLong()
        val actualBefore = recordedRequest.url.queryParameter("before")!!
        val actualPartSize = recordedRequest.url.queryParameter("part_size")!!.toInt()
        Assert.assertEquals(1L, actualVideoId)
        Assert.assertEquals("2026-12-05T12:22:45Z", actualBefore)
        Assert.assertEquals(10, actualPartSize)

        val actualCommentWithUserDtos = api.fetch(
            videoId = 1,
            before = Clock.System.now(),
            partSize = 10
        )
        Assert.assertEquals(expectedCommentWithUserDtos, actualCommentWithUserDtos)
    }

    @Test
    fun remove_validCommentId_returnsSuccess() = runTest {
        server.enqueue(MockResponse(code = 200))
        api.remove(1L)
        val recordedRequest = server.takeRequest()
        val pathVariables = recordedRequest.url.getPathVariables("/api/comments/{comment_id}")
        Assert.assertEquals(1L, pathVariables["comment_id"]!!.toLong())
    }

    @After
    fun clear() {
        server.close()
    }
}