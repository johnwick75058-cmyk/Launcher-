package com.kumkum.home.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kumkum.home.model.CustomIconSpec
import com.kumkum.home.model.ImportantDay
import com.kumkum.home.model.LauncherLayoutState
import com.kumkum.home.model.PlacedWidget
import com.kumkum.home.model.TodoItem
import com.kumkum.home.model.WidgetKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.kumkumDataStore by preferencesDataStore(name = "kumkum_home_prefs")

data class LauncherPreferences(
    val selectedIconPack: String = "",
    val customIcons: Map<String, CustomIconSpec> = emptyMap(),
    val layout: LauncherLayoutState? = null,
    val todoTasks: List<TodoItem> = emptyList(),
    val importantDays: List<ImportantDay> = emptyList(),
    val askedNotificationPermission: Boolean = false
)

class PreferencesStore(context: Context) {
    private val dataStore = context.applicationContext.kumkumDataStore

    private object Keys {
        val SELECTED_ICON_PACK = stringPreferencesKey("selected_icon_pack")
        val CUSTOM_ICONS_JSON = stringPreferencesKey("custom_icons_json")
        val LAYOUT_JSON = stringPreferencesKey("layout_json")
        val TODO_TASKS_JSON = stringPreferencesKey("todo_tasks_json")
        val IMPORTANT_DAYS_JSON = stringPreferencesKey("important_days_json")
        val ASKED_NOTIF_PERMISSION = booleanPreferencesKey("asked_notification_permission")
    }

    val preferencesFlow: Flow<LauncherPreferences> = dataStore.data.map { prefs ->
        LauncherPreferences(
            selectedIconPack = prefs[Keys.SELECTED_ICON_PACK].orEmpty(),
            customIcons = decodeCustomIcons(prefs[Keys.CUSTOM_ICONS_JSON]),
            layout = decodeLayout(prefs[Keys.LAYOUT_JSON]),
            todoTasks = TodoLogic.sortTasks(decodeTodos(prefs[Keys.TODO_TASKS_JSON])),
            importantDays = decodeImportantDays(prefs[Keys.IMPORTANT_DAYS_JSON]),
            askedNotificationPermission = prefs[Keys.ASKED_NOTIF_PERMISSION] ?: false
        )
    }

    suspend fun getImportantDaysOnce(): List<ImportantDay> {
        return preferencesFlow.first().importantDays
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

    suspend fun saveTodos(tasks: List<TodoItem>) {
        dataStore.edit { prefs ->
            prefs[Keys.TODO_TASKS_JSON] = encodeTodos(tasks)
        }
    }

    suspend fun saveImportantDays(days: List<ImportantDay>) {
        dataStore.edit { prefs ->
            prefs[Keys.IMPORTANT_DAYS_JSON] = encodeImportantDays(days)
        }
    }

    suspend fun markNotificationPermissionAsked() {
        dataStore.edit { prefs ->
            prefs[Keys.ASKED_NOTIF_PERMISSION] = true
        }
    }

    private fun encodeCustomIcons(map: Map<String, CustomIconSpec>): String {
        val obj = JSONObject()
        map.forEach { (key, spec) -> obj.put(key, spec.encode()) }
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
                if (spec != null) result[key] = spec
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
        layout.pages.forEach { page -> pagesArr.put(JSONArray(page)) }
        obj.put("pages", pagesArr)
        obj.put("hiddenPages", JSONArray(layout.hiddenPageIndices.sorted()))
        obj.put("removed", JSONArray(layout.removedKeys.sorted()))

        val widgetsArr = JSONArray()
        layout.widgets.forEach { w ->
            widgetsArr.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("kind", w.kind.name)
                    put("appWidgetId", w.appWidgetId)
                    put("provider", w.providerComponent)
                    put("pageIndex", w.pageIndex)
                    put("colSpan", w.colSpan)
                    put("rowSpan", w.rowSpan)
                }
            )
        }
        obj.put("widgets", widgetsArr)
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

            val widgetsArr = obj.optJSONArray("widgets") ?: JSONArray()
            val widgets = ArrayList<PlacedWidget>(widgetsArr.length())
            for (i in 0 until widgetsArr.length()) {
                val wObj = widgetsArr.optJSONObject(i) ?: continue
                val id = wObj.optString("id")
                if (id.isBlank()) continue
                val kind = try {
                    WidgetKind.valueOf(wObj.optString("kind", WidgetKind.APP_WIDGET.name))
                } catch (_: Exception) {
                    continue
                }
                widgets.add(
                    PlacedWidget(
                        id = id,
                        kind = kind,
                        appWidgetId = wObj.optInt("appWidgetId", -1),
                        providerComponent = wObj.optString("provider", ""),
                        pageIndex = wObj.optInt("pageIndex", 0).coerceAtLeast(0),
                        colSpan = wObj.optInt("colSpan", 2).coerceIn(1, 4),
                        rowSpan = wObj.optInt("rowSpan", 2).coerceIn(1, 4)
                    )
                )
            }

            LauncherLayoutState(
                dockKeys = dock,
                pages = if (pages.isEmpty()) listOf(emptyList()) else pages,
                hiddenPageIndices = hidden.filter { it in pages.indices }.toSet(),
                removedKeys = removed,
                widgets = widgets
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun encodeTodos(tasks: List<TodoItem>): String {
        val arr = JSONArray()
        tasks.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("text", t.text)
                    put("done", t.isDone)
                    put("createdAt", t.createdAt)
                    if (t.completedAt != null) put("completedAt", t.completedAt)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeTodos(raw: String?): List<TodoItem> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            val result = ArrayList<TodoItem>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val text = obj.optString("text")
                if (id.isBlank() || text.isBlank()) continue
                val completedAt = if (obj.has("completedAt")) obj.optLong("completedAt") else null
                result.add(
                    TodoItem(
                        id = id,
                        text = text,
                        isDone = obj.optBoolean("done", false),
                        createdAt = obj.optLong("createdAt", 0L),
                        completedAt = completedAt
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeImportantDays(days: List<ImportantDay>): String {
        val arr = JSONArray()
        days.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("title", d.title)
                    put("year", d.year)
                    put("month", d.month)
                    put("dayOfMonth", d.dayOfMonth)
                    if (d.hour != null) put("hour", d.hour)
                    if (d.minute != null) put("minute", d.minute)
                    put("notify", d.notifyEnabled)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeImportantDays(raw: String?): List<ImportantDay> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            val result = ArrayList<ImportantDay>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val title = obj.optString("title")
                if (id.isBlank() || title.isBlank()) continue
                val hour = if (obj.has("hour")) obj.optInt("hour") else null
                val minute = if (obj.has("minute")) obj.optInt("minute") else null
                result.add(
                    ImportantDay(
                        id = id,
                        title = title,
                        year = obj.optInt("year", 2027),
                        month = obj.optInt("month", 1).coerceIn(1, 12),
                        dayOfMonth = obj.optInt("dayOfMonth", 1).coerceIn(1, 31),
                        hour = hour,
                        minute = minute,
                        notifyEnabled = obj.optBoolean("notify", false)
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }
}
