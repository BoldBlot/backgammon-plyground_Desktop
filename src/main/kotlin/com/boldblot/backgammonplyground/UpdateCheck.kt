package com.boldblot.backgammonplyground

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

/**
 * Help → Check for updates: reads a small file on the website that names the latest desktop release, and compares
 * it with this one. Only that file is fetched, with a plain request: nothing about the user or the computer is sent.
 */
object UpdateCheck {
    /** Not linked from any page; updated with each desktop release. */
    const val URL = "https://boldblot.com/plyground/desktop/latest.json"

    /** The file's contents: [version] as "0.3.0", the page to get it from, and a line on what is new. */
    @Serializable
    data class Latest(val version: String, val url: String = "https://boldblot.com/plyground/", val notes: String = "")

    sealed interface Result {
        data class UpToDate(val current: String) : Result
        data class Available(val latest: Latest, val current: String) : Result
        data class Failed(val reason: String) : Result
    }

    private val json = Json { ignoreUnknownKeys = true }

    fun parse(text: String): Latest = json.decodeFromString(Latest.serializer(), text)

    /** This app's own version: "0.3.0" from "0.3.0 (A0.9.0)". */
    val current: String get() = BuildConfig.VERSION_NAME.substringBefore(' ')

    /** Whether [latest] is a later version than [current], number by number ("0.10.0" is later than "0.9.2"). */
    fun isNewer(latest: String, current: String): Boolean {
        fun parts(v: String) = v.trim().removePrefix("v").substringBefore(' ').split('.').map { p -> p.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val a = parts(latest)
        val b = parts(current)
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    /** Fetches [URL] (blocking; call off the UI thread). */
    fun check(): Result = runCatching {
        val client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NORMAL).build()
        val request = HttpRequest.newBuilder(URI(URL)).timeout(Duration.ofSeconds(15)).header("User-Agent", "BackgammonPlyGround-Desktop").GET().build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() != 200) return Result.Failed("the website answered ${response.statusCode()}")
        val latest = parse(response.body())
        if (isNewer(latest.version, current)) Result.Available(latest, current) else Result.UpToDate(current)
    }.getOrElse { Result.Failed(it.message ?: it.javaClass.simpleName) }
}
