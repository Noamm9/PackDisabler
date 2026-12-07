package com.github.noamm9.packdisabler.ui

import com.github.noamm9.packdisabler.PackDisabler
import com.github.noamm9.packdisabler.Utils.setScreen
import com.github.noamm9.packdisabler.Utils.skyblockStack
import com.github.noamm9.packdisabler.commands.impl.*
import com.github.noamm9.packdisabler.config.Config
import com.github.noamm9.packdisabler.config.managers.WLM
import net.minecraft.client.gui.components.*
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout
import net.minecraft.client.gui.layouts.LinearLayout
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack

class MainScreen: Screen(Component.literal("PackDisabler")) {
    private val layout = HeaderAndFooterLayout(this, 80, 33)
    private val list = ItemList(minecraft)
    private val search = EditBox(font, 206, 20, Component.literal("Search")).apply {
        setHint(Component.literal("Search SkyBlock items"))
        setResponder { updateList() }
    }

    override fun init() {
        layout.addToHeader(LinearLayout.vertical().spacing(4)).apply {
            defaultCellSetting().alignHorizontallyCenter()
            addChild(StringWidget(title, font))

            addChild(LinearLayout.horizontal().spacing(4)).apply {
                addChild(
                    CycleButton.onOffBuilder(Config.newTextColors).create(0, 0, 130, 20, Component.literal("Hypixel Text Colors")) { _, enabled ->
                        Config.newTextColors = enabled
                        minecraft.reloadResourcePacks()
                    }.apply {
                        setTooltip(Tooltip.create(Component.literal(
                            "Toggles the custom formatting colors from the hypixel texture pack"
                        )))
                    }
                )

                addChild(Button.builder(Component.literal("Reload Pack")) { ReloadCommand.run() }.width(80).build())

                addChild(Button.builder(Component.literal("Import")) {
                    ImportCommand.run()
                    updateList()
                }.width(46).tooltip(Tooltip.create(Component.literal(
                    "Imports a visual replacements config from clipboard"
                ))).build())

                addChild(Button.builder(Component.literal("Export")) {
                    ExportCommand.run()
                }.width(46).tooltip(Tooltip.create(Component.literal(
                    "Exports a visual replacements config to clipboard"
                ))).build())
            }

            addChild(LinearLayout.horizontal().spacing(4)).apply {
                val held = minecraft.player?.mainHandItem ?: ItemStack.EMPTY
                val heldId = WLM.id(held)
                addChild(Button.builder(Component.literal("Edit Held Item")) {
                    heldId?.let { setScreen(ItemEditorScreen(this@MainScreen, it, held)) }
                }.width(100).build()).apply {
                    active = heldId != null
                    if (! active) setTooltip(Tooltip.create(Component.literal("Hold a SkyBlock item")))
                }
                addChild(search)
            }
        }

        layout.addToContents(list)
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE) { onClose() }.width(200).build())
        layout.visitWidgets(::addRenderableWidget)
        repositionElements()
    }

    override fun repositionElements() {
        layout.arrangeElements()
        list.updateSize(width, layout)
    }

    override fun added() {
        super.added()
        updateList()
    }

    override fun setInitialFocus() = setInitialFocus(search)

    private fun updateList() {
        val query = search.value.trim()
        val ids = run {
            if (query.isEmpty()) (Config.whitelist + Config.replacements.keys + Config.replacementGlints.keys).distinct()
            else PackDisabler.idToLocation.keys.filter { it.contains(query, ignoreCase = true) }
        }

        val uuids = (Config.armorColors.keys + Config.skullTextures.keys).distinct()
            .mapNotNull { uuid -> Config.uuidItems[uuid]?.let { it to uuid } }
            .filter { (sbid, _) -> sbid.contains(query, ignoreCase = true) }

        list.setItems((ids.map { it to null } + uuids).sortedWith(compareBy({ it.first }, { it.second })).map { (sbid, uuid) ->
            val stack = skyblockStack(sbid, uuid)
            ItemList.Entry(stack, Component.literal(describe(sbid, uuid)), remover(sbid, uuid)) {
                setScreen(ItemEditorScreen(this, sbid, stack))
            }
        })
    }

    private fun remover(sbid: String, uuid: String?): (() -> Unit)? {
        if (uuid == null && sbid !in Config.whitelist && sbid !in Config.replacements && sbid !in Config.replacementGlints) return null

        return {
            if (uuid != null) {
                Config.armorColors.remove(uuid)
                Config.skullTextures.remove(uuid)
                Config.uuidItems.remove(uuid)
            }
            else {
                Config.whitelist.remove(sbid)
                Config.replacements.remove(sbid)
                Config.replacementGlints.remove(sbid)
            }

            val scroll = list.scrollAmount()
            updateList()
            list.setScrollAmount(scroll)
        }
    }

    private fun describe(sbid: String, uuid: String?) = buildString {
        append(sbid)

        if (uuid != null) {
            Config.armorColors[uuid]?.let { append(" §bColor: #$it") }
            if (uuid in Config.skullTextures) append(" §eCustom skin")
            return@buildString
        }

        if (sbid in Config.whitelist) append(" §aWhitelisted")
        Config.replacements[sbid]?.let { append(" §6→ ${it.removePrefix("minecraft:")}") }
        Config.replacementGlints[sbid]?.let { append(" §dGlint: $it") }
    }
}