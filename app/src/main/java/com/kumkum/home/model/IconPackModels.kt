package com.kumkum.home.model

import androidx.compose.runtime.Immutable

@Immutable
data class IconPackInfo(
    val packageName: String,
    val label: String
)

sealed class CustomIconSpec {
    data class PackIcon(
        val packPackage: String,
        val drawableName: String
    ) : CustomIconSpec()

    data class GalleryImage(
        val filePath: String
    ) : CustomIconSpec()

    fun encode(): String = when (this) {
        is PackIcon -> "$PREFIX_PACK$packPackage$SEP$drawableName"
        is GalleryImage -> "$PREFIX_FILE$filePath"
    }

    companion object {
        private const val PREFIX_PACK = "pack:"
        private const val PREFIX_FILE = "file:"
        private const val SEP = "|"

        fun decode(raw: String): CustomIconSpec? {
            return when {
                raw.startsWith(PREFIX_PACK) -> {
                    val body = raw.removePrefix(PREFIX_PACK)
                    val sepIndex = body.indexOf(SEP)
                    if (sepIndex <= 0 || sepIndex >= body.lastIndex) return null
                    val pkg = body.substring(0, sepIndex).trim()
                    val drawable = body.substring(sepIndex + 1).trim()
                    if (pkg.isEmpty() || drawable.isEmpty()) null else PackIcon(pkg, drawable)
                }

                raw.startsWith(PREFIX_FILE) -> {
                    val path = raw.removePrefix(PREFIX_FILE).trim()
                    if (path.isEmpty()) null else GalleryImage(path)
                }

                else -> null
            }
        }
    }
}

@Immutable
data class LauncherLayoutState(
    val dockKeys: List<String> = emptyList(),
    val pages: List<List<String>> = listOf(emptyList()),
    val hiddenPageIndices: Set<Int> = emptySet(),
    val removedKeys: Set<String> = emptySet(),
    val widgets: List<PlacedWidget> = emptyList()
)
