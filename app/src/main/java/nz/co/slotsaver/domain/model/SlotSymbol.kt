package nz.co.slotsaver.domain.model

/**
 * The 10 base symbols in the SlotSaver game. Indices are stable — they are
 * persisted in spin history records, so reordering or removing symbols
 * requires a database migration.
 *
 * Rendering for each symbol is done via vector drawing in the UI layer
 * (see [nz.co.slotsaver.ui.components.SymbolRenderer]).
 */
enum class SlotSymbol(
    val displayName: String,
    val tier: SymbolTier
) {
    // Tier 1 — low pay, frequent
    CHERRY("Cherry", SymbolTier.LOW),
    LEMON("Lemon", SymbolTier.LOW),
    ORANGE("Orange", SymbolTier.LOW),
    PLUM("Plum", SymbolTier.LOW),

    // Tier 2 — mid pay
    BELL("Bell", SymbolTier.MID),
    BAR("BAR", SymbolTier.MID),
    SEVEN("Seven", SymbolTier.HIGH),

    // Tier 3 — high pay, rare
    DIAMOND("Diamond", SymbolTier.HIGH),

    // Specials
    WILD("Wild", SymbolTier.SPECIAL),
    SCATTER("Scatter", SymbolTier.SPECIAL);

    val isWild: Boolean get() = this == WILD
    val isScatter: Boolean get() = this == SCATTER
    val isSpecial: Boolean get() = isWild || isScatter
}

enum class SymbolTier { LOW, MID, HIGH, SPECIAL }

/**
 * Per-symbol payout table.
 * 3 / 4 / 5 of a kind on an active payline (left to right, reel 1 onwards).
 * Wild substitutes for any non-scatter symbol on a payline.
 *
 * Multipliers are relative to the per-spin "commit amount" (i.e. the money
 * that just moved to savings). The "win amount" shown on screen is a visual
 * celebration only — no money actually returns to the user. The multiplier
 * drives the celebration magnitude and the streak bonus credit, not a payout.
 */
data class PayoutRule(
    val symbol: SlotSymbol,
    val threeOfAKind: Int,
    val fourOfAKind: Int,
    val fiveOfAKind: Int
) {
    fun multiplier(count: Int): Int = when (count) {
        3 -> threeOfAKind
        4 -> fourOfAKind
        5 -> fiveOfAKind
        else -> 0
    }
}

object PayoutTable {
    val rules: Map<SlotSymbol, PayoutRule> = mapOf(
        SlotSymbol.CHERRY  to PayoutRule(SlotSymbol.CHERRY,  3,   8,  20),
        SlotSymbol.LEMON   to PayoutRule(SlotSymbol.LEMON,   3,   8,  20),
        SlotSymbol.ORANGE  to PayoutRule(SlotSymbol.ORANGE,  4,  10,  25),
        SlotSymbol.PLUM    to PayoutRule(SlotSymbol.PLUM,    4,  10,  25),
        SlotSymbol.BELL    to PayoutRule(SlotSymbol.BELL,    8,  20,  50),
        SlotSymbol.BAR     to PayoutRule(SlotSymbol.BAR,    10,  30,  75),
        SlotSymbol.SEVEN   to PayoutRule(SlotSymbol.SEVEN,  15,  50, 150),
        SlotSymbol.DIAMOND to PayoutRule(SlotSymbol.DIAMOND,25, 100, 500),
        // Wild and Scatter handled specially (see PayoutCalculator)
    )

    fun forSymbol(symbol: SlotSymbol): PayoutRule? = rules[symbol]
}
