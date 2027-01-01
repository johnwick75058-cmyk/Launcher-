package com.kumkum.home.data

import org.xmlpull.v1.XmlPullParser

data class ParsedAppFilter(
    val componentMap: Map<String, String>,
    val packageMap: Map<String, String>,
    val calendarMap: Map<String, String>,
    val drawableNames: List<String>
) {
    fun lookupDrawable(componentKey: String, packageName: String, dayOfMonth: Int): String? {
        componentMap[componentKey]?.let { return it }
        calendarMap[componentKey]?.let { prefix ->
            if (dayOfMonth in 1..31) return "$prefix$dayOfMonth"
        }
        return packageMap[packageName]
    }
}

/**
 * Pure JVM builder for ADW/Nova appfilter.xml and drawable.xml data.
 */
class AppFilterBuilder {
    private val componentMap = LinkedHashMap<String, String>()
    private val packageMap = LinkedHashMap<String, String>()
    private val calendarMap = LinkedHashMap<String, String>()
    private val drawableSet = LinkedHashSet<String>()

    fun recordItem(rawComponent: String?, rawDrawable: String?) {
        val drawable = rawDrawable?.trim().orEmpty()
        if (drawable.isNotEmpty()) {
            drawableSet.add(drawable)
        }
        if (rawComponent.isNullOrBlank() || drawable.isEmpty()) return
        val parsed = parseComponentInfo(rawComponent) ?: return
        componentMap[parsed.componentKey] = drawable
        // Keep first mapped drawable per package as fallback when an app has multiple aliases
        packageMap.putIfAbsent(parsed.packageName, drawable)
    }

    fun recordCalendar(rawComponent: String?, rawPrefix: String?) {
        val prefix = rawPrefix?.trim().orEmpty()
        if (rawComponent.isNullOrBlank() || prefix.isEmpty()) return
        val parsed = parseComponentInfo(rawComponent) ?: return
        calendarMap[parsed.componentKey] = prefix
    }

    fun recordDrawableName(rawDrawable: String?) {
        val drawable = rawDrawable?.trim().orEmpty()
        if (drawable.isNotEmpty()) {
            drawableSet.add(drawable)
        }
    }

    fun build(): ParsedAppFilter {
        return ParsedAppFilter(
            componentMap = componentMap,
            packageMap = packageMap,
            calendarMap = calendarMap,
            drawableNames = drawableSet.sorted()
        )
    }

    data class ComponentPair(
        val packageName: String,
        val activityName: String
    ) {
        val componentKey: String get() = "$packageName/$activityName"
    }

    companion object {
        fun parseComponentInfo(raw: String): ComponentPair? {
            val trimmed = raw.trim()
            val inner = if (trimmed.startsWith("ComponentInfo{") && trimmed.endsWith("}")) {
                trimmed.substring("ComponentInfo{".length, trimmed.length - 1)
            } else {
                trimmed
            }
            val slash = inner.indexOf('/')
            if (slash <= 0 || slash >= inner.lastIndex) return null
            val pkg = inner.substring(0, slash).trim()
            val rawAct = inner.substring(slash + 1).trim()
            if (pkg.isEmpty() || rawAct.isEmpty()) return null
            val fullAct = if (rawAct.startsWith(".")) "$pkg$rawAct" else rawAct
            return ComponentPair(packageName = pkg, activityName = fullAct)
        }
    }
}

object AppFilterParser {
    fun parseAppFilter(parser: XmlPullParser, builder: AppFilterBuilder = AppFilterBuilder()): ParsedAppFilter {
        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "item" -> {
                        val component = parser.getAttributeValue(null, "component")
                        val drawable = parser.getAttributeValue(null, "drawable")
                        builder.recordItem(component, drawable)
                    }

                    "calendar" -> {
                        val component = parser.getAttributeValue(null, "component")
                        val prefix = parser.getAttributeValue(null, "prefix")
                        builder.recordCalendar(component, prefix)
                    }
                }
            }
            eventType = parser.next()
        }
        return builder.build()
    }

    fun parseDrawableList(parser: XmlPullParser, builder: AppFilterBuilder) {
        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG && parser.name == "item") {
                val drawable = parser.getAttributeValue(null, "drawable")
                builder.recordDrawableName(drawable)
            }
            eventType = parser.next()
        }
    }
}
