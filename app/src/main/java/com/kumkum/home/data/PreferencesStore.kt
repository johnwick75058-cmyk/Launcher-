package com.kumkum.home.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kumkum.home.model.CustomIconSpec
import com.kumkum.home.model.LauncherLayoutState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.kumkumDataStore by preferencesDataStore(name = "kumkum_home_prefs")

data class LauncherPreferences(
    val selectedIconPack: String = "",
    val customIcons: Map<String, CustomIconSpec> = emptyMap(),
    val layout: LauncherLayoutState? = null
)

class PreferencesStore(context: Context) {
    private val dataStore = context.applicationContext.kumkumDataStore

    private object Keys {
        val SELECTED_ICON_PACK = stringPreferencesKey("selected_icon_pack")
        val CUSTOM_ICONS_JSON = stringPreferencesKey("custom_icons_json")
        val LAYOUT_JSON = stringPreferencesKey("layout_json")
    }

    val preferencesFlow: Flow<LauncherPreferences> = dataStore.data.map { prefs ->
        LauncherPreferences(
            selectedIconPack = prefs[Keys.SELECTED_ICON_PACK].orEmpty(),
            customIcons = decodeCustomIcons(prefs[Keys.CUSTOM_ICONS_JSON]),
            layout = decodeLayout(prefs[Keys.LAYOUT_JSON])
        )
    }

    suspend fun setSelectedIconPack(packPackage: String) {
        dataStore.edit { prefs ->
            prefs[Keys.SELECTED_ICON_PACK] = packPackage
        }
    }

    suspend fun setCustomIcon(componentKey: String, spec: CustomIconSpec) {
        dataStore.edit { prefs ->
            val current = decodeCustomIcons(prefs[Keys.CUSTOM_ICONS_JSON]).toMutableMap()
            current[componentKey] = spec
            prefs[Keys.CUSTOM_ICONS_JSON] = encodeCustomIcons(current)
        }
    }

    suspend fun removeCustomIcon(componentKey: String) {
        dataStore.edit { prefs ->
            val current = decodeCustomIcons(prefs[Keys.CUSTOM_ICONS_JSON]).toMutableMap()
            current.remove(componentKey)
            prefs[Keys.CUSTOM_ICONS_JSON] = encodeCustomIcons(current)
        }
    }

    suspend fun clearCustomIconsForPack(packPackage: String) {
        dataStore.edit { prefs ->
            val current = decodeCustomIcons(prefs[Keys.CUSTOM_ICONS_JSON])
            val filtered = current.filterValues { spec ->
                !(spec is CustomIconSpec.PackIcon && spec.packPackage == packPackage)
            }
            if (filtered.size != current.size) {
                prefs[Keys.CUSTOM_ICONS_JSON] = encodeCustomIcons(filtered)
            }
        }
    }

    suspend fun saveLayout(layout: LauncherLayoutState) {
        dataStore.edit { prefs ->
            prefs[Keys.LAYOUT_JSON] = encodeLayout(layout)
        }
    }

    private fun encodeCustomIcons(map: Map<String, CustomIconSpec>): String {
        val obj = JSONObject()
        map.forEach { (key, spec) ->
            obj.put(key, spec.encode())
        }
        return obj.toString()
    }

    private fun decodeCustomIcons(raw: String?): Map<String, CustomIconSpec> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val result = LinkedHashMap<String, CustomIconSpec>(obj.length())
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val spec = CustomIconSpec.decode(obj.optString(key, ""))
                if (spec != null) {
                    result[key] = spec
                }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeLayout(layout: LauncherLayoutState): String {
        val obj = JSONObject()
        obj.put("dock", JSONArray(layout.dockKeys))
        val pagesArr = JSONArray()
        layout.pages.forEach { page ->
            pagesArr.put(JSONArray(page))
        }
        obj.put("pages", pagesArr)
        obj.put("hiddenPages", JSONArray(layout.hiddenPageIndices.sorted()))
        obj.put("removed", JSONArray(layout.removedKeys.sorted()))
        return obj.toString()
    }

    private fun decodeLayout(raw: String?): LauncherLayoutState? {
        if (raw.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(raw)
            val dockArr = obj.optJSONArray("dock") ?: JSONArray()
            val dock = List(dockArr.length()) { dockArr.optString(it) }.filter { it.isNotBlank() }

            val pagesArr = obj.optJSONArray("pages") ?: JSONArray()
            val pages = ArrayList<List<String>>(pagesArr.length())
            for (i in 0 until pagesArr.length()) {
                val pageArr = pagesArr.optJSONArray(i) ?: continue
                pages.add(List(pageArr.length()) { pageArr.optString(it) }.filter { it.isNotBlank() })
            }

            val hiddenArr = obj.optJSONArray("hiddenPages") ?: JSONArray()
            val hidden = LinkedHashSet<Int>()
            for (i in 0 until hiddenArr.length()) {
                hidden.add(hiddenArr.optInt(i))
            }

            val removedArr = obj.optJSONArray("removed") ?: JSONArray()
            val removed = LinkedHashSet<String>()
            for (i in 0 until removedArr.length()) {
                val key = removedArr.optString(i)
                if (key.isNotBlank()) removed.add(key)
            }

            LauncherLayoutState(
                dockKeys = dock,
                pages = if (pages.isEmpty()) listOf(emptyList()) else pages,
                hiddenPageIndices = hidden.filter { it in pages.indices }.toSet(),
                removedKeys = removed
            )
        } catch (_: Exception) {
            null
        }
    }
}
