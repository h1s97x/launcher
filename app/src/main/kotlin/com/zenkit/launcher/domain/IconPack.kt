package com.zenkit.launcher.domain

/** 已安装的图标包（支持 ADW `org.adw.launcher.THEMES` 声明）。 */
data class IconPack(
    val packageName: String,
    val label: String,
)

/**
 * 图标包 `appfilter.xml` 的组件 → 图标资源名映射。
 * 纯 Kotlin 实现：Android 侧用 XmlPullParser 读取资源 XML，JVM 单测直接解析文本。
 */
class IconPackFilter private constructor(
    private val mapping: Map<String, String>,
) {
    val size: Int get() = mapping.size

    /** 优先精确匹配 `pkg/activity`，其次匹配包级 `pkg` 兜底映射；资源名交由调用方加载。 */
    fun drawableFor(packageName: String, activityName: String): String? =
        mapping[keyFor(packageName, activityName)] ?: mapping[packageName]

    companion object {
        val EMPTY = IconPackFilter(emptyMap())

        fun fromMap(mapping: Map<String, String>): IconPackFilter = IconPackFilter(mapping.toMap())

        /** 解析 `<resources><item component="ComponentInfo{...}" drawable="..."/></resources>` 文本。 */
        fun parse(xml: String?): IconPackFilter {
            if (xml.isNullOrBlank()) return EMPTY
            return runCatching {
                val map = LinkedHashMap<String, String>()
                val itemTag = Regex("""<item\b[^>]*>""")
                val attr = Regex("""([A-Za-z_:][A-Za-z0-9_:.\-]*)\s*=\s*(?:"([^"]*)"|'([^']*)')""")
                itemTag.findAll(xml).forEach { match ->
                    var component: String? = null
                    var drawable: String? = null
                    attr.findAll(match.value).forEach { a ->
                        val name = a.groupValues[1]
                        val value = a.groupValues[2].ifEmpty { a.groupValues[3] }
                        when (name) {
                            "component" -> component = value
                            "drawable" -> drawable = value
                        }
                    }
                    addEntry(map, component, drawable)
                }
                IconPackFilter(map)
            }.getOrDefault(EMPTY)
        }

        fun keyFor(packageName: String, activityName: String): String = "$packageName/$activityName"

        /** 把 `ComponentInfo{pkg/act}`、`pkg/.Act`、`pkg/Act` 或仅包名统一为查表键。 */
        fun normalizeComponent(raw: String?): String? {
            var value = raw?.trim().orEmpty()
            if (value.isEmpty()) return null
            if (value.startsWith("ComponentInfo{") && value.endsWith("}")) {
                value = value.substring("ComponentInfo{".length, value.length - 1).trim()
            }
            if (value.isEmpty()) return null
            val slash = value.indexOf('/')
            if (slash < 0) return value
            val pkg = value.substring(0, slash).trim()
            var cls = value.substring(slash + 1).trim()
            if (pkg.isEmpty() || cls.isEmpty()) return null
            cls = when {
                cls.startsWith(".") -> pkg + cls
                !cls.contains('.') -> "$pkg.$cls"
                else -> cls
            }
            return "$pkg/$cls"
        }

        fun addEntry(target: MutableMap<String, String>, component: String?, drawable: String?) {
            val key = normalizeComponent(component) ?: return
            val name = drawable?.trim().orEmpty()
            if (name.isEmpty()) return
            target.putIfAbsent(key, name)
        }
    }
}
