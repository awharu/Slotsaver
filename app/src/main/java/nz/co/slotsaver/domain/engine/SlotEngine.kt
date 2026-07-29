package nz.co.slotsaver.domain.engine

import nz.co.slotsaver.domain.model.PaylineSet
import nz.co.slotsaver.domain.model.PayoutTable
import nz.co.slotsaver.domain.model.SlotSymbol
import nz.co.slotsaver.domain.model.SlotTheme
import nz.co.slotsaver.domain.model.SpinResult
import nz.co.slotsaver.domain.model.WinningPayline
import kotlin.random.Random

/**
 * Pure slot machine engine. Takes a [SlotTheme] and produces a [SpinResult].
 *
 * The engine is deterministic given a seed (passed in via [Random]) and a theme.
 * No state, no I/O — easy to unit test, easy to call from a coroutine.
 *
 * Tuned for the "real pokie" feel:
 *  - Hit frequency around 30–40% (small wins, near-misses)
 *  - Low-pay symbols are common, high-pay symbols rare
 *  - Wild appears occasionally
 *  - Scatter is rare (drives the special "bonus saved!" celebration)
 */
class SlotEngine(
    val theme: SlotTheme,
    private val random: Random = Random.Default
) {

    init {
        require(theme.reelStrips.size == 5) { "Theme must have exactly 5 reel strips" }
    }

    /**
     * Generate a single spin outcome. The visible 5×3 grid, all winning
     * paylines, scatter count, and total celebration multiplier.
     */
    fun spin(): SpinResult {
        val visibleGrid = theme.reelStrips.map { strip ->
            val topIndex = random.nextInt(strip.size())
            strip.symbolsAt(topIndex, visibleRows = 3)
        }

        val (wins, totalMultiplier) = detectWins(visibleGrid)
        val scatterCount = visibleGrid.flatten().count { it == SlotSymbol.SCATTER }

        return SpinResult(
            visibleGrid = visibleGrid,
            winningPaylines = wins,
            celebrationMultiplier = totalMultiplier,
            scatterCount = scatterCount
        )
    }

    /**
     * Evaluate all 20 paylines. For each, count the longest matching run of
     * the same effective symbol (after wild substitution) from reel 0 onwards.
     * 3+ matches is a win.
     */
    private fun detectWins(grid: List<List<SlotSymbol>>): Pair<List<WinningPayline>, Int> {
        val wins = mutableListOf<WinningPayline>()
        var totalMultiplier = 0

        for (payline in PaylineSet.all) {
            val sequence = (0 until 5).map { reelIdx -> grid[reelIdx][payline.rows[reelIdx]] }

            // Determine the effective symbol at reel 0 (skip if scatter on reel 0 —
            // scatters don't count for payline wins, only for the scatter bonus).
            var effectiveSymbol = sequence[0]
            if (effectiveSymbol == SlotSymbol.SCATTER) continue

            val isWildRun = effectiveSymbol == SlotSymbol.WILD

            // Count matching run, with wild substitution
            var matchCount = 1
            for (i in 1 until 5) {
                val s = sequence[i]
                when {
                    s == SlotSymbol.SCATTER -> break  // scatter breaks the run
                    s == effectiveSymbol -> matchCount++
                    s == SlotSymbol.WILD && !isWildRun -> matchCount++  // wild substitutes
                    else -> break
                }
            }

            if (matchCount >= 3) {
                // If the run was started by a wild, use the next non-wild symbol
                // as the paying symbol (highest paying rule of the two).
                val paySymbol = if (isWildRun) {
                    sequence.drop(1).firstOrNull { it != SlotSymbol.WILD && it != SlotSymbol.SCATTER }
                        ?: SlotSymbol.WILD
                } else effectiveSymbol

                val rule = PayoutTable.forSymbol(paySymbol)
                if (rule != null) {
                    val multiplier = rule.multiplier(matchCount)
                    if (multiplier > 0) {
                        wins.add(
                            WinningPayline(
                                paylineIndex = payline.index,
                                symbol = paySymbol,
                                matchCount = matchCount,
                                multiplier = multiplier
                            )
                        )
                        totalMultiplier += multiplier
                    }
                }
            }
        }

        // Bonus celebration for 3+ scatters anywhere on the grid
        val scatterCount = grid.flatten().count { it == SlotSymbol.SCATTER }
        if (scatterCount >= 3) {
            totalMultiplier += scatterCount * 25
        }

        return wins to totalMultiplier
    }
}
