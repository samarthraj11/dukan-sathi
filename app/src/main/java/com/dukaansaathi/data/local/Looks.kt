package com.dukaansaathi.data.local

import com.dukaansaathi.core.model.Taste
import androidx.compose.ui.graphics.Color
import com.dukaansaathi.core.model.Art
import com.dukaansaathi.core.model.Motif
import com.dukaansaathi.ui.theme.Ds

private fun c(hex: Long) = Color(0xFF000000 or hex)

private val creamOrange = c(0xF7B27A)
private val creamElaichi = c(0xCDE5A6)
private val creamChoco = c(0x5E4234)
private val creamMango = c(0xF5BC45)
private val creamStrawberry = c(0xF3A3B4)

private val arts = mapOf(
    "marie70" to Art(c(0xE7C46A), Ds.Stamp, Motif.Round),
    "marie35" to Art(c(0xF0D78F), Ds.Stamp, Motif.Round),
    "crackers" to Art(c(0x8FC7C9), Ds.Ink, Motif.Square),
    "butter" to Art(c(0xE9A653), Ds.Ink, Motif.Butter, c(0xF6DA7B)),
    "milki" to Art(c(0x9DB8E8), Ds.Primary, Motif.Drop),
    "orange" to Art(c(0xEE9B6E), Ds.Ink, Motif.Sandwich, creamOrange),
    "elaichi" to Art(c(0x8FCB9A), Ds.Ink, Motif.Sandwich, creamElaichi),
    "choco" to Art(c(0x9C7B66), Ds.Gold, Motif.Sandwich, creamChoco),
    "mango" to Art(c(0xF3C14B), Ds.Ink, Motif.Sandwich, creamMango),
    "strawberry" to Art(c(0xE8899B), Ds.Ink, Motif.Sandwich, creamStrawberry),
    "bnw" to Art(c(0x707078), Color.White, Motif.TwoTone, c(0x5B4636)),
    "chococake" to Art(c(0x8A6A5C), Ds.Gold, Motif.Cake, c(0x5E4234)),
    "fruitcake" to Art(c(0xA58BD0), Ds.Gold, Motif.Cake, c(0xF6E9D2)),
    "digestive" to Art(c(0xD8B27A), Ds.Teal, Motif.Round),
    "vcrackers" to Art(c(0x8FC7C9), Ds.Ink, Motif.Square),
    "vchoco" to Art(c(0xB98C7A), Ds.Gold, Motif.Sandwich, creamChoco),
)

/** The pack drawing for a product code; products added later get a plain biscuit pack. */
/** The server has no category yet, so it is read off the known product codes. */
fun tasteFor(code: String): Taste? = when (code) {
    "crackers" -> Taste.Salty
    in arts -> Taste.Sweet
    else -> null
}

fun artFor(code: String): Art = arts[code] ?: Art(c(0xE7C46A), Ds.Stamp, Motif.Round)

private val distributorColors = listOf(Ds.Orange, Ds.Teal, Ds.Purple)

fun distributorColor(id: Long): Color = distributorColors[((id - 1) % distributorColors.size).toInt()]
