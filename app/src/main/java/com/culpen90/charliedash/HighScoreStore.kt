package com.culpen90.charliedash

import android.content.Context
import com.culpen90.charliedash.logic.HighScoreKeeper
import com.culpen90.charliedash.logic.IntStore

class SharedPreferencesIntStore(context: Context) : IntStore {
    private val prefs = context.applicationContext.getSharedPreferences(
        HighScoreKeeper.PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    override fun getInt(key: String, default: Int): Int = prefs.getInt(key, default)

    override fun putInt(key: String, value: Int) {
        prefs.edit().putInt(key, value).apply()
    }
}
