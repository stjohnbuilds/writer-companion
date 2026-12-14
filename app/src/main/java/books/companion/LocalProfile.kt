package books.companion

import java.net.URI
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import org.json.JSONObject
import org.json.JSONArray

internal fun privateBase(input: String): String? {
    val address = input.trim().trimEnd('/')
    val uri = runCatching { URI(address) }.getOrNull() ?: return null
    val host = uri.host?.lowercase() ?: return null
    if (uri.scheme != "https" || uri.rawUserInfo != null || uri.rawQuery != null ||
        uri.rawFragment != null || uri.rawPath !in listOf("", "/v1") ||
        (uri.port != -1 && uri.port !in 1..65535)) return null
    val ip = host.split('.').mapNotNull { it.toIntOrNull() }
    val privateIp = ip.size == 4 && ip.joinToString(".") == host && ip.all { it in 0..255 } &&
        (ip[0] == 10 || ip[0] == 192 && ip[1] == 168 || ip[0] == 172 && ip[1] in 16..31 ||
            ip[0] == 100 && ip[1] in 64..127)
    if (!privateIp && !host.endsWith(".ts.net") && !host.endsWith(".local")) return null
    return "https://" + uri.rawAuthority + "/v1"
}

internal class LocalProfile(val base: String, val model: String, val token: String,
                            val name: String = model, val uid: String = "original") {
    val network get(): String {
        val host = URI(base).host.lowercase()
        return if (host.endsWith(".ts.net") || (host.startsWith("100.") &&
            host.split('.')[1].toIntOrNull() in 64..127)) "Tailscale" else "Network"
    }
    init {
        require(name.isNotBlank() && name.length <= 512 && uid.isNotBlank())
        require(privateBase(base) == base)
        require(model.isNotBlank() && model.length <= 512 && model.none { it.isISOControl() })
        require(token.length <= 2048 && token.all { it.code in 33..126 } && !token.startsWith("sk-or-"))
    }
    fun encode(): String = JSONObject().put("base",base).put("model",model).put("token",token).put("name",name).put("uid",uid).toString()

    companion object {
        fun parse(value: String): LocalProfile = JSONObject(value).let {
            LocalProfile(it.getString("base"), it.getString("model"), it.getString("token"),it.optString("name",it.getString("model")),it.optString("uid","original"))
        }
    }
}

internal fun discoverModels(base: String, key: String): List<String> {
    val profile = LocalProfile(base, "check", key)
    val conn = URL(profile.base + "/models").openConnection() as HttpsURLConnection
    try {
        conn.connectTimeout = 8000
        conn.readTimeout = 10000
        conn.instanceFollowRedirects = false
        conn.useCaches = false
        if (key.isNotEmpty()) conn.setRequestProperty("Authorization", "Bearer $key")
        if (conn.responseCode in listOf(401,403)) throw ChatError("Check the local server key.")
        if (conn.responseCode != 200) throw ChatError("Check the server address and model service.")
        val data = JSONObject(conn.inputStream.bufferedReader().use { it.readText() }).getJSONArray("data")
        return (0 until data.length()).map { data.getJSONObject(it).getString("id") }
            .filter { it.isNotBlank() && it.length <= 512 && it.none(Char::isISOControl) }.distinct()
    } finally { conn.disconnect() }
}

internal class LocalServers(val profiles: List<LocalProfile> = emptyList(), val activeId: String = "") {
    val active get() = profiles.singleOrNull { it.uid == activeId }
    init {
        require(profiles.map { it.uid }.distinct().size == profiles.size)
        require(activeId.isEmpty() || active != null)
    }
    fun save(profile: LocalProfile): LocalServers {
        val next = if (profiles.any { it.uid == profile.uid }) profiles.map {
            if (it.uid == profile.uid) profile else it
        } else profiles + profile
        return LocalServers(next, if (profiles.isEmpty()) profile.uid else activeId)
    }
    fun remove(id: String) = LocalServers(profiles.filterNot { it.uid == id }, if (activeId == id) "" else activeId)
    fun select(id: String) = LocalServers(profiles,id)
    fun encode(): String = JSONObject().put("profiles",JSONArray(profiles.map { JSONObject(it.encode()) }))
        .put("active",activeId).toString()
    companion object {
        fun parse(value: String): LocalServers {
            val obj = JSONObject(value)
            val list = obj.optJSONArray("profiles") ?: return LocalServers().save(LocalProfile.parse(value))
            return LocalServers((0 until list.length()).map { LocalProfile.parse(list.getJSONObject(it).toString()) },
                obj.getString("active"))
        }
    }
}
