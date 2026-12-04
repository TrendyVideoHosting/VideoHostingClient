package mikhail.shell.video.hosting.data.api

import android.util.Log
import mockwebserver3.RecordedRequest
import okhttp3.Headers
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartReader
import okio.Buffer
import okio.ByteString
import java.net.URLDecoder
import java.nio.charset.Charset

val standardJsonHeader = Headers.headersOf("Content-Type", "application/json")

private val variableRegex = Regex("\\{(.+)\\}")

fun String.getFromFormUrlEncoded(): Map<String, String> {
    return URLDecoder.decode(
        this,
        Charset.forName("utf-8")
    ).split("&").associate {
        val (key, value) = it.split("=")
        key to value
    }
}

fun HttpUrl.getPathVariables(pathTpl: String): Map<String, String> {
    val segmentPositions = mutableMapOf<Int, String>()
    val pathTplSegments = pathTpl
        .removePrefix("/")
        .split("/")
    val receivedPathSegments = encodedPathSegments
    pathTplSegments.forEachIndexed { i, segment ->
        val varName =
            variableRegex.matchEntire(segment)?.groupValues[1]
        if (varName != null) {
            segmentPositions[i] = varName
        } else {
            require(pathTplSegments[i] == receivedPathSegments[i]) {
                "$encodedPath does not match $pathTpl"
            }
        }
    }

    val variables = mutableMapOf<String, String>()
    receivedPathSegments.forEachIndexed { i, segment ->
        if (segmentPositions.containsKey(i)) {
            variables[segmentPositions[i]!!] = segment
        }
    }
    return variables
}

fun RecordedRequest.getPart(name: String, type: String): ByteString? {
    val (type, subtype) = type.split("/")
    val contentType = headers["Content-Type"]
        ?.toMediaTypeOrNull() ?: return null

    if (contentType.type != "multipart" ||
        contentType.subtype != "form-data"
    ) return null

    val boundary = contentType.parameter("boundary")
        ?: return null

    val requestBody = body ?: return null

    MultipartReader(Buffer().write(requestBody), boundary).use { reader ->
        while (true) {
            val part = reader.nextPart() ?: return null
            part.headers.forEach { (header, value) ->
                Log.d("RecordedRequest.getPart", "$header: $value")
            }

            val disposition = part.headers["Content-Disposition"] ?: continue

            val partName = Regex("""(?:^|;)\s*name="([^"]+)"""")
                .find(disposition)
                ?.groupValues?.get(1)

            val isOfType = part.headers["Content-Type"]?.toMediaTypeOrNull()
                ?.let {
                    it.type == type && it.subtype == subtype
                } == true

            if (partName == name && isOfType) {
                return part.body.readByteString() // TODO check for both json and files
            }
        }
    }
}