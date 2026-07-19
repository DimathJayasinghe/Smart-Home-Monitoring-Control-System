package com.smarthome.app.data

// Firestore's Android SDK returns numeric fields as Long or Double depending on how
// they were written (a JS `Date.now()` write and an Admin SDK integer write can land
// differently) — these helpers normalize either shape instead of assuming one.
fun Map<String, Any?>.asLong(key: String): Long? = when (val v = this[key]) {
    is Long -> v
    is Double -> v.toLong()
    is Int -> v.toLong()
    else -> null
}

fun Map<String, Any?>.asInt(key: String, default: Int = 0): Int =
    asLong(key)?.toInt() ?: default

fun Map<String, Any?>.asString(key: String, default: String = ""): String =
    this[key] as? String ?: default

fun Map<String, Any?>.asBoolean(key: String, default: Boolean = false): Boolean =
    this[key] as? Boolean ?: default

@Suppress("UNCHECKED_CAST")
fun Map<String, Any?>.asMapList(key: String): List<Map<String, Any?>> =
    (this[key] as? List<Map<String, Any?>>) ?: emptyList()

fun Map<String, Any?>.asStringList(key: String): List<String> =
    (this[key] as? List<*>)?.filterIsInstance<String>() ?: emptyList()
