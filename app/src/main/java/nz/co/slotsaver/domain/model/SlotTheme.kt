package nz.co.slotsaver.domain.model

/**
 * A theme bundles the symbol set + reel strip weights + visual style.
 * Different themes can use the same symbols with different art, or
 * different symbols entirely (e.g. Kiwi Pride uses NZ flora/fauna).
 */
data class SlotTheme(
    val id: String,
    val displayName: String,
    val reelStrips: List<ReelStrip>,  // size 5
    val description: String = ""
)

/**
 * A reel strip is an ordered list of [SlotSymbol]s with weights that determine
 * how often each symbol lands. The actual drawn outcome is sampled from
 * the strip uniformly by index; weights control how often each symbol appears
 * in the strip itself (more occurrences = higher probability).
 *
 * Strips should be long enough (60–100 entries) that outcomes feel random
 * and the visible 3-row window doesn't reveal the structure.
 */
data class ReelStrip(
    val theme: SlotTheme,
    val reelIndex: Int,
    val entries: List<SlotSymbol>
) {
    init {
        require(entries.size in 30..200) { "Reel strip should be 30-200 entries for realistic feel" }
    }

    fun size(): Int = entries.size

    /**
     * Returns the symbol at the given strip index, with the visible window
     * of [visibleRows] rows wrapping around the strip.
     */
    fun symbolsAt(topIndex: Int, visibleRows: Int = 3): List<SlotSymbol> {
        val n = entries.size
        return (0 until visibleRows).map { offset ->
            entries[((topIndex + offset) % n + n) % n]
        }
    }
}
