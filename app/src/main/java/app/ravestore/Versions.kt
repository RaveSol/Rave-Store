package app.ravestore

/** Numeric version comparison; pure Kotlin so it is unit-testable. */
object Versions {
    private val number = Regex("""\d+(\.\d+)*""")
    private val pre = Regex("(alpha|beta|rc|preview|dev|nightly|snapshot)", RegexOption.IGNORE_CASE)

    /** alpha < beta < rc < stable; -1 when no pre-release marker. */
    private fun preRank(v: String): Int {
        val m = pre.find(v)?.value?.lowercase() ?: return 4
        return when (m) {
            "dev", "nightly", "snapshot" -> 0
            "alpha", "preview" -> 1
            "beta" -> 2
            else -> 3 // rc
        }
    }

    private fun parts(v: String) = number.find(v)?.value
        ?.split('.')?.map { it.toLongOrNull() ?: 0L }.orEmpty()

    fun isNewer(installed: String, latest: String): Boolean {
        val a = parts(installed)
        val b = parts(latest)
        if (a.isEmpty() || b.isEmpty()) return false
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0L }
            val y = b.getOrElse(i) { 0L }
            if (x != y) return y > x
        }
        return preRank(latest) > preRank(installed)
    }
}
