package com.example.data.datasource

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

// 최근 검색어를 SharedPreferences에 보관한다.
// 검색어는 한 줄 입력이라 줄바꿈이 들어갈 수 없으므로, 줄바꿈으로 이어 붙인 문자열 하나로 저장한다.
class RecentSearchLocalDataSource @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): List<String> =
        prefs.getString(KEY_SEARCHES, null)
            ?.split(SEPARATOR)
            ?.filter { it.isNotEmpty() }
            .orEmpty()

    fun save(searches: List<String>) {
        prefs.edit().putString(KEY_SEARCHES, searches.joinToString(SEPARATOR)).apply()
    }

    private companion object {
        const val PREFS_NAME = "recent_search"
        const val KEY_SEARCHES = "searches"
        const val SEPARATOR = "\n"
    }
}
