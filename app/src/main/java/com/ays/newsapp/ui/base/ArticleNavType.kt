package com.ays.newsapp.ui.base

import android.net.Uri
import android.os.Bundle
import androidx.navigation.NavType
import com.ays.newsapp.data.database.entity.Article
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Lets an [Article] be a typed navigation argument ([NewsArticle]).
 *
 * The article travels as kotlinx.serialization JSON. This replaces the hand-written
 * Gson + URLEncoder code that used to build the route string.
 */
val ArticleNavType = object : NavType<Article>(isNullableAllowed = false) {

    private val json = Json { ignoreUnknownKeys = true }

    override fun put(bundle: Bundle, key: String, value: Article) {
        bundle.putString(key, json.encodeToString(value))
    }

    override fun get(bundle: Bundle, key: String): Article? =
        bundle.getString(key)?.let { json.decodeFromString<Article>(it) }

    override fun parseValue(value: String): Article =
        json.decodeFromString<Article>(Uri.decode(value))

    override fun serializeAsValue(value: Article): String =
        Uri.encode(json.encodeToString(value))
}
