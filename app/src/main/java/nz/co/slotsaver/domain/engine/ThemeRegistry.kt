package nz.co.slotsaver.domain.engine

import nz.co.slotsaver.domain.model.SlotTheme

/**
 * Catalogue of all built-in themes. Each theme is a stable id + display name
 * + visual description. The actual reel strips are generated deterministically
 * by [ReelStripBuilder] from the theme id, so the same theme id always
 * produces the same strip layout.
 *
 * The classic 10-symbol set (cherry, lemon, orange, plum, bell, bar, seven,
 * diamond, wild, scatter) is reused across all themes; only the visual style
 * (drawn in the UI layer) differs between themes. A future "themed symbol
 * packs" feature can swap individual symbol art per theme.
 */
object ThemeRegistry {

    val classicGold: SlotTheme = SlotTheme(
        id = "classic_gold",
        displayName = "Classic Gold",
        description = "Cherries, lemons, BARs, lucky 7s, diamonds. The timeless pokie look."
    )

    val kiwiPride: SlotTheme = SlotTheme(
        id = "kiwi_pride",
        displayName = "Kiwi Pride",
        description = "Pōhutukawa, silver fern, kiwi bird, kōtuku, pounamu, koru."
    )

    val cosmic: SlotTheme = SlotTheme(
        id = "cosmic",
        displayName = "Cosmic",
        description = "Planets, stars, rockets, galaxies, black holes."
    )

    val vegasNeon: SlotTheme = SlotTheme(
        id = "vegas_neon",
        displayName = "Vegas Neon",
        description = "Hot pink and cyan. Dice, cards, roulette, neon signs."
    )

    private val all: List<SlotTheme> = listOf(classicGold, kiwiPride, cosmic, vegasNeon)

    /**
     * Resolve a theme by id, with reel strips attached. This is the only way
     * to get a [SlotTheme] ready for use by the [SlotEngine].
     */
    fun resolve(id: String): SlotTheme? {
        val base = byId(id) ?: return null
        return base.withStrips()
    }

    fun byId(id: String): SlotTheme? = all.firstOrNull { it.id == id }

    fun allThemes(): List<SlotTheme> = all

    fun allResolved(): List<SlotTheme> = all.map { it.withStrips() }

    /**
     * Attach reel strips to a theme. Done lazily so the heavy build only
     * runs for themes the user actually plays.
     */
    private fun SlotTheme.withStrips(): SlotTheme =
        if (reelStrips.isEmpty()) copy(reelStrips = ReelStripBuilder.buildStripsFor(this))
        else this
}
