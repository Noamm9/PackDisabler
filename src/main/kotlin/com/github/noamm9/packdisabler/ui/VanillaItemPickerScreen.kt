package com.github.noamm9.packdisabler.ui

import com.github.noamm9.packdisabler.PackDisabler
import com.github.noamm9.packdisabler.Utils.setScreen
import net.minecraft.client.gui.components.*
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout
import net.minecraft.client.gui.layouts.LinearLayout
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

class VanillaItemPickerScreen(
    private val parent: Screen,
    private val onPick: (String) -> Unit
): Screen(Component.literal("Pick Vanilla Item")) {
    private val layout = HeaderAndFooterLayout(this, 56, 33)
    private val list = ItemList(minecraft)
    private val search = EditBox(font, 310, 20, Component.literal("Search")).apply {
        setHint(Component.literal("Search vanilla items..."))
        setResponder { updateList() }
    }

    override fun init() {
        layout.addToHeader(LinearLayout.vertical().spacing(4)).apply {
            defaultCellSetting().alignHorizontallyCenter()
            addChild(StringWidget(title, font))
            addChild(search)
        }

        layout.addToContents(list)
        layout.addToFooter(Button.builder(CommonComponents.GUI_CANCEL) { onClose() }.width(200).build())
        layout.visitWidgets(::addRenderableWidget)
        repositionElements()
        updateList()
    }

    override fun repositionElements() {
        layout.arrangeElements()
        list.updateSize(width, layout)
    }

    override fun onClose() = setScreen(parent)

    override fun setInitialFocus() = setInitialFocus(search)

    private fun updateList() {
        val query = search.value.trim()
        list.setItems(PackDisabler.vanillaItemModels.keys.filter { it.contains(query, ignoreCase = true) }.sorted().map { id ->
            ItemList.Entry(BuiltInRegistries.ITEM.getValue(Identifier.parse(id)).defaultInstance, Component.literal(id.removePrefix("minecraft:"))) {
                onPick(id)
                onClose()
            }
        })
    }
}