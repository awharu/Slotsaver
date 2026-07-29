package nz.co.slotsaver.ui.theme

import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────────────────────
//  Classic Gold theme — casino / pokies visual identity
//  Deep black background, rich gold primary, emerald win highlights,
//  crimson for "spend" budget (loss-coded), bright green for "saved" amount.
// ─────────────────────────────────────────────────────────────────────────────

// Backgrounds
val BackgroundTop = Color(0xFF0A0508)        // near-black with warm tint
val BackgroundBottom = Color(0xFF1A0F08)     // deep umber
val Surface = Color(0xFF1F1208)              // dark warm
val SurfaceVariant = Color(0xFF2A1A0A)       // slightly lighter
val SurfaceHigh = Color(0xFF3A2412)          // card surface

// Primary — gold
val GoldPrimary = Color(0xFFFFC93C)
val GoldDeep = Color(0xFFFFB300)
val GoldShadow = Color(0xFF8B6914)
val GoldHighlight = Color(0xFFFFE082)

// Secondary — rose gold / warm
val RoseGold = Color(0xFFE8A87C)
val RoseGoldDeep = Color(0xFFC38D5F)

// Tertiary — win highlight
val WinGreen = Color(0xFF3DDC97)
val WinGreenBright = Color(0xFF6FFFB8)
val WinGreenGlow = Color(0xFF00B16A)

// Quaternary — near-miss / anticipation
val AnticipationAmber = Color(0xFFFFA000)
val AnticipationRed = Color(0xFFFF5722)

// Functional
val SpendRed = Color(0xFFE63946)            // budget / "loss" coded
val SpendRedDeep = Color(0xFFB22530)
val SavedGreen = Color(0xFF06D6A0)           // savings pot (positive)
val SavedGreenBright = Color(0xFF1FE8B8)

// Text
val OnSurface = Color(0xFFFFF6E5)            // warm white
val OnSurfaceMuted = Color(0xFFC9B79C)
val OnSurfaceDim = Color(0xFF8B7A60)
val OnPrimary = Color(0xFF1A0F08)            // dark text on gold

// Reel-specific
val ReelBackground = Color(0xFF0D0805)
val ReelHighlight = Color(0xFF4A2E10)        // win-cell highlight
val ReelShadow = Color(0xFF000000)

// Symbol palette (used in vector symbol drawing)
val SymbolCherry = Color(0xFFE63946)
val SymbolLemon = Color(0xFFFFE74C)
val SymbolOrange = Color(0xFFFF8C42)
val SymbolPlum = Color(0xFF9B59B6)
val SymbolBell = Color(0xFFFFD700)
val SymbolBar = Color(0xFFE8A87C)
val SymbolSeven = Color(0xFFE63946)
val SymbolDiamond = Color(0xFF00D4FF)
val SymbolWild = Color(0xFF3DDC97)           // wild / scatter
val SymbolScatter = Color(0xFFFF6B9D)
