package com.majek.dabsh.utils

import android.content.Context

/**
 * The last names the owner typed, kept on the phone so the next round does not start blank.
 *
 * A small settings file inside the app, nothing else: no account, no network, no backup. It goes
 * away with the app, and the privacy screen says so.
 */
object NameMemory {

    private const val FILE = "dabsh-names"
    private const val KEY_SOLO = "solo"
    private const val KEY_TEAMS = "teams"
    private const val SEPARATOR = "\u001F"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun solo(context: Context): List<String> = read(prefs(context).getString(KEY_SOLO, null))

    fun teams(context: Context): List<String> = read(prefs(context).getString(KEY_TEAMS, null))

    fun saveSolo(context: Context, names: List<String>) = write(context, KEY_SOLO, names)

    fun saveTeams(context: Context, names: List<String>) = write(context, KEY_TEAMS, names)

    private fun read(raw: String?): List<String> =
        raw?.split(SEPARATOR)?.filter { it.isNotBlank() } ?: emptyList()

    private fun write(context: Context, key: String, names: List<String>) {
        val clean = names.map { it.trim() }.filter { it.isNotEmpty() }
        prefs(context).edit().putString(key, clean.joinToString(SEPARATOR)).apply()
    }
}
