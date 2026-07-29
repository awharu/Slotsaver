package nz.co.slotsaver.domain.model

/**
 * A payline is a fixed path through the 5×3 grid.
 * Each entry is the [row] (0..2) for the corresponding [reel] (0..4).
 *
 * Indices are 0-based. Reel 0 is the leftmost reel. Row 0 is the top row.
 *
 * 20 paylines — a standard 5×3 set covering most common line shapes
 * (straight, V, triangle, zigzag, W, U, etc.).
 */
data class Payline(
    val index: Int,
    val displayName: String,
    val rows: IntArray  // size 5, values in 0..2
) {
    init {
        require(rows.size == 5) { "Payline must have exactly 5 reel positions" }
        require(rows.all { it in 0..2 }) { "Row index out of bounds" }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Payline) return false
        return index == other.index && rows.contentEquals(other.rows)
    }

    override fun hashCode(): Int = 31 * index + rows.contentHashCode()
}

object PaylineSet {

    /**
     * The standard 20 paylines for a 5×3 slot. Each row triplet is in reel order
     * (reel 0 left → reel 4 right). Row indices: 0 = top, 1 = middle, 2 = bottom.
     */
    val all: List<Payline> = listOf(
        // 1: middle row straight
        Payline(0,  "1",  intArrayOf(1, 1, 1, 1, 1)),
        // 2: top row straight
        Payline(1,  "2",  intArrayOf(0, 0, 0, 0, 0)),
        // 3: bottom row straight
        Payline(2,  "3",  intArrayOf(2, 2, 2, 2, 2)),
        // 4: V shape
        Payline(3,  "4",  intArrayOf(0, 1, 2, 1, 0)),
        // 5: inverted V
        Payline(4,  "5",  intArrayOf(2, 1, 0, 1, 2)),
        // 6: top zigzag down
        Payline(5,  "6",  intArrayOf(0, 0, 1, 2, 2)),
        // 7: bottom zigzag up
        Payline(6,  "7",  intArrayOf(2, 2, 1, 0, 0)),
        // 8: U shape
        Payline(7,  "8",  intArrayOf(0, 1, 1, 1, 0)),
        // 9: inverted U
        Payline(8,  "9",  intArrayOf(2, 1, 1, 1, 2)),
        // 10: shallow V
        Payline(9,  "10", intArrayOf(1, 0, 1, 0, 1)),
        // 11: inverted shallow V
        Payline(10, "11", intArrayOf(1, 2, 1, 2, 1)),
        // 12: W shape
        Payline(11, "12", intArrayOf(0, 0, 1, 2, 2)),
        // 13: M shape
        Payline(12, "13", intArrayOf(2, 2, 1, 0, 0)),
        // 14: arrow down
        Payline(13, "14", intArrayOf(0, 1, 0, 1, 0)),
        // 15: arrow up
        Payline(14, "15", intArrayOf(2, 1, 2, 1, 2)),
        // 16: top diagonal down
        Payline(15, "16", intArrayOf(0, 1, 2, 2, 2)),
        // 17: bottom diagonal up
        Payline(16, "17", intArrayOf(2, 1, 0, 0, 0)),
        // 18: staircase down
        Payline(17, "18", intArrayOf(0, 0, 1, 1, 2)),
        // 19: staircase up
        Payline(18, "19", intArrayOf(2, 2, 1, 1, 0)),
        // 20: crown
        Payline(19, "20", intArrayOf(0, 1, 0, 1, 0))
    )

    val count: Int get() = all.size
}
