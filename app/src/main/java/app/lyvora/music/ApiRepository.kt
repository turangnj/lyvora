package app.lyvora.music

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class CatalogTrack(val id: String, val title: String, val artist: String, val duration: Int, val genre: String, val artwork: String?, val streamUrl: String)
data class CatalogCollection(val id: String, val title: String, val creator: String, val artwork: String?, val trackCount: Int, val isAlbum: Boolean)
data class UserSession(val name: String, val email: String, val token: String)

object ApiRepository {
    private const val base = "http://127.0.0.1:8787/v1"

    suspend fun trending(): List<CatalogTrack> = withContext(Dispatchers.IO) {
        val root = request("$base/catalog/trending?limit=20")
        val data = root.getJSONArray("data")
        List(data.length()) { index -> data.getJSONObject(index).toTrack() }
    }

    suspend fun search(query: String): List<CatalogTrack> = withContext(Dispatchers.IO) {
        if (query.trim().length < 2) return@withContext emptyList()
        val root = request("$base/catalog/search?q=${URLEncoder.encode(query, "UTF-8")}")
        val data = root.getJSONArray("data")
        List(data.length()) { index -> data.getJSONObject(index).toTrack() }
    }

    suspend fun collections(): List<CatalogCollection> = withContext(Dispatchers.IO) {
        val data = request("$base/catalog/collections").getJSONArray("data")
        List(data.length()) { i -> data.getJSONObject(i).let { CatalogCollection(it.getString("id"), it.getString("title"), it.getString("creator"), it.optString("artwork").takeIf(String::isNotBlank), it.optInt("trackCount"), it.optBoolean("isAlbum")) } }
    }

    suspend fun collectionTracks(id: String): List<CatalogTrack> = withContext(Dispatchers.IO) {
        val data = request("$base/catalog/collections/${URLEncoder.encode(id, "UTF-8")}/tracks").getJSONArray("data")
        List(data.length()) { index -> data.getJSONObject(index).toTrack() }
    }

    suspend fun authenticate(register: Boolean, name: String, email: String, password: String): UserSession = withContext(Dispatchers.IO) {
        val payload = JSONObject().put("name", name).put("email", email).put("password", password).toString()
        val root = request("$base/auth/${if (register) "register" else "login"}", "POST", payload).getJSONObject("data")
        val user = root.getJSONObject("user")
        UserSession(user.getString("name"), user.getString("email"), root.getString("token"))
    }

    private fun JSONObject.toTrack() = CatalogTrack(getString("id"), getString("title"), getString("artist"), optInt("duration"), optString("genre"), optString("artwork").takeIf { it.isNotBlank() && it != "null" }, getString("streamUrl"))

    private fun request(url: String, method: String = "GET", body: String? = null): JSONObject {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.requestMethod = method; connection.connectTimeout = 5000; connection.readTimeout = 9000
        connection.setRequestProperty("Accept", "application/json")
        if (body != null) { connection.doOutput = true; connection.setRequestProperty("Content-Type", "application/json"); connection.outputStream.use { it.write(body.toByteArray()) } }
        val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
        val response = stream.bufferedReader().use { it.readText() }
        val json = JSONObject(response)
        if (connection.responseCode !in 200..299) throw IllegalStateException(json.optString("error", "Request failed"))
        connection.disconnect(); return json
    }
}

@Composable
fun RemoteArtwork(url: String?, colors: List<Color>, contentDescription: String?, modifier: Modifier = Modifier) {
    val bitmap by produceState<android.graphics.Bitmap?>(null, url) {
        value = if (url.isNullOrBlank()) null else withContext(Dispatchers.IO) {
            runCatching { URL(url).openStream().use(BitmapFactory::decodeStream) }.getOrNull()
        }
    }
    Box(modifier.background(Brush.linearGradient(colors)), contentAlignment = Alignment.Center) {
        if (bitmap != null) Image(bitmap!!.asImageBitmap(), contentDescription, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        else Icon(Icons.Filled.MusicNote, contentDescription, tint = Color.White.copy(.8f))
    }
}
