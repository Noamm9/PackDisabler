package com.github.noamm9.packdisabler.ui

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.narration.NarrationElementOutput
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import java.awt.Color
import kotlin.math.roundToInt

class ColorPickerWidget(
    initial: Int,
    private val onChange: (Int) -> Unit
): AbstractWidget(0, 0, SIZE + GAP + BAR, SIZE, Component.literal("Color")) {
    private companion object {
        const val SIZE = 128
        const val GAP = 6
        const val BAR = 14
    }

    private var hue = 0f
    private var saturation = 0f
    private var brightness = 0f
    private var draggingHue = false
    private val barX get() = x + SIZE + GAP

    var rgb: Int
        get() = Color.HSBtoRGB(hue, saturation, brightness) and 0xFFFFFF
        set(value) {
            if (value == rgb) return
            val hsb = Color.RGBtoHSB(value shr 16 and 0xFF, value shr 8 and 0xFF, value and 0xFF, null)
            hue = hsb[0]
            saturation = hsb[1]
            brightness = hsb[2]
        }

    init {
        rgb = initial
    }

    //~ if >=26.4 '(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float)' -> '(graphics: GuiGraphicsExtractor)'
    override fun extractWidgetRenderState(graphics: GuiGraphicsExtractor) {
        for (i in 0 until SIZE) graphics.fillGradient(x + i, y, x + i + 1, y + SIZE, Color.HSBtoRGB(hue, i / (SIZE - 1f), 1f), 0xFF000000.toInt())
        for (i in 0 until SIZE) graphics.fill(barX, y + i, barX + BAR, y + i + 1, Color.HSBtoRGB(i / SIZE.toFloat(), 1f, 1f))

        val markerX = x + (saturation * (SIZE - 1)).roundToInt()
        val markerY = y + ((1 - brightness) * (SIZE - 1)).roundToInt()
        graphics.outline(markerX - 2, markerY - 2, 5, 5, - 1)

        val hueY = y + (hue * (SIZE - 1)).roundToInt()
        graphics.outline(barX - 1, hueY - 1, BAR + 2, 3, - 1)
    }

    override fun onClick(event: MouseButtonEvent, doubleClick: Boolean) {
        draggingHue = event.x() >= barX
        pick(event.x(), event.y())
    }

    override fun onDrag(event: MouseButtonEvent, dragX: Double, dragY: Double) = pick(event.x(), event.y())

    override fun updateWidgetNarration(output: NarrationElementOutput) = defaultButtonNarrationText(output)

    private fun pick(mouseX: Double, mouseY: Double) {
        val fractionY = ((mouseY - y) / (SIZE - 1)).toFloat().coerceIn(0f, 1f)
        if (draggingHue) hue = fractionY
        else {
            saturation = ((mouseX - x) / (SIZE - 1)).toFloat().coerceIn(0f, 1f)
            brightness = 1 - fractionY
        }
        onChange(rgb)
    }
}