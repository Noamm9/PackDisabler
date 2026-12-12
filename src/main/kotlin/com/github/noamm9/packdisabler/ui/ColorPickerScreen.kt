package com.github.noamm9.packdisabler.ui

import com.github.noamm9.packdisabler.Utils.setScreen
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.EditBox
import net.minecraft.client.gui.layouts.*
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.util.ARGB

class ColorPickerScreen(
    private val parent: Screen,
    initial: Int,
    private val onPick: (Int) -> Unit
): Screen(Component.literal("Armor Color")) {
    private val layout = HeaderAndFooterLayout(this)
    private val hexColor = Regex("#?([0-9a-fA-F]{6})")
    private val picker: ColorPickerWidget = ColorPickerWidget(initial) { hex.value = "#%06X".format(it) }
    private val swatch = SpacerElement(picker.width - 74, 20)
    private val hex = EditBox(font, 70, 20, Component.literal("Hex")).apply {
        @Suppress("UsePropertyAccessSyntax") setMaxLength(7)
        value = "#%06X".format(initial)
        setResponder { input -> hexColor.matchEntire(input)?.let { picker.rgb = it.groupValues[1].toInt(16) } }
    }

    override fun init() {
        layout.addTitleHeader(title, font)
        layout.addToContents(LinearLayout.vertical().spacing(6)).apply {
            addChild(picker)
            addChild(LinearLayout.horizontal().spacing(4)).apply {
                addChild(swatch)
                addChild(hex)
            }
        }
        layout.addToFooter(LinearLayout.horizontal().spacing(8)).apply {
            addChild(Button.builder(CommonComponents.GUI_DONE) {
                onPick(picker.rgb)
                onClose()
            }.width(150).build())
            addChild(Button.builder(CommonComponents.GUI_CANCEL) { onClose() }.width(150).build())
        }
        layout.visitWidgets(::addRenderableWidget)
        repositionElements()
    }

    override fun repositionElements() = layout.arrangeElements()

    override fun onClose() = setScreen(parent)

    //~ if >=26.4 '(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float)' -> '(graphics: GuiGraphicsExtractor)'
    override fun extractRenderState(graphics: GuiGraphicsExtractor) {
        //~ if >=26.4 '(graphics, mouseX, mouseY, partialTick)' -> '(graphics)'
        super.extractRenderState(graphics)

        graphics.fill(swatch.x, swatch.y, swatch.x + swatch.width, swatch.y + swatch.height, 0xFF000000.toInt())
        graphics.fill(swatch.x + 1, swatch.y + 1, swatch.x + swatch.width - 1, swatch.y + swatch.height - 1, ARGB.opaque(picker.rgb))
    }
}