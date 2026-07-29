package nz.co.slotsaver.domain.model

/**
 * The outcome of a single spin.
 *
 * @param visibleGrid 5×3 grid of symbols (reel-major: grid[reel][row]).
 * @param winningPaylines list of payline indices that hit, with their multiplier.
 * @param celebrationMultiplier total visual win multiplier (sum of all payline multipliers).
 *                              Drives the "BIG WIN" overlay magnitude and streak bonus credit.
 *                              Does NOT represent a real payout — money already moved to savings.
 * @param scatterCount total number of scatter symbols across the grid (for free-spin logic).
 */
data class SpinResult(
    val visibleGrid: List<List<SlotSymbol>>,    // 5 reels × 3 rows
    val winningPaylines: List<WinningPayline>,
    val celebrationMultiplier: Int,
    val scatterCount: Int
) {
    val isWin: Boolean get() = winningPaylines.isNotEmpty() || scatterCount >= 3
}

data class WinningPayline(
    val paylineIndex: Int,
    val symbol: SlotSymbol,
    val matchCount: Int,    // 3, 4, or 5
    val multiplier: Int
)
