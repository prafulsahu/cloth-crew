package com.socialseller.newclothcrew.utility

import android.content.Context
import androidx.core.content.edit

class SearchHistoryManager(context: Context) {
    private val prefs = context.getSharedPreferences("search_prefs", Context.MODE_PRIVATE)

    fun saveSearch(query: String) {
        val oldList = getSearches().toMutableList()
        oldList.remove(query)
        oldList.add(0, query) // add at top
        if (oldList.size > 10) oldList.removeAt(oldList.lastIndex) // limit to 10()
        prefs.edit { putStringSet("recent_searches", oldList.toSet()) }
    }

    fun getSearches(): List<String> {
        return prefs.getStringSet("recent_searches", emptySet())?.toList() ?: emptyList()
    }

    fun clearSearch(query: String) {
        val oldList = getSearches().toMutableList()
        oldList.remove(query)
        prefs.edit { putStringSet("recent_searches", oldList.toSet()) }
    }
}