package com.github.noamm9.packdisabler.ui

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.ContainerObjectSelectionList
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack

class ItemList(mc: Minecraft): ContainerObjectSelectionList<ItemList.Entry>(mc, 0, 0, 0, 22) {
    override fun getRowWidth() = 320

    fun setItems(entries: List<Entry>) {
        replaceEntries(entries)
        setScrollAmount(0.0)
    }

    class Entry(
        private val stack: ItemStack,
        private val label: Component,
        onRemove: (() -> Unit)? = null,
        private val onPick: () -> Unit
    ): ContainerObjectSelectionList.Entry<Entry>() {
        private val removeButton = onRemove?.let {
            Button.builder(Component.literal("✕")) { _ -> it() }
                .size(18, 18)
                .tooltip(Tooltip.create(Component.literal("Remove from config")))
                .build()
        }

        override fun children() = listOfNotNull(removeButton)

        override fun narratables() = listOfNotNull(removeButton)

        //~ if >=26.4 '(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, hovered: Boolean, partialTick: Float)' -> '(graphics: GuiGraphicsExtractor, hovered: Boolean)'
        override fun extractContent(graphics: GuiGraphicsExtractor, hovered: Boolean) {
            graphics.item(stack, contentX, contentYMiddle - 8)
            graphics.text(Minecraft.getInstance().font, label, contentX + 22, contentYMiddle - 4, - 1)

            removeButton?.apply {
                setPosition(contentRight - width, contentYMiddle - height / 2)
                //~ if >=26.4 '(graphics, mouseX, mouseY, partialTick)' -> '(graphics)'
                extractRenderState(graphics)
            }
        }

        override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
            if (super.mouseClicked(event, doubleClick)) return true
            onPick()
            return true
        }
    }
}
