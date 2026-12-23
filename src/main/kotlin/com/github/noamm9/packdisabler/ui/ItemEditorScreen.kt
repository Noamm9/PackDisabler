package com.github.noamm9.packdisabler.ui

import com.github.noamm9.packdisabler.Utils.setScreen
import com.github.noamm9.packdisabler.Utils.uuid
import com.github.noamm9.packdisabler.config.Config
import com.github.noamm9.packdisabler.controller.ItemController
import com.github.noamm9.packdisabler.controller.UuidItemController
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.*
import net.minecraft.client.gui.layouts.*
import net.minecraft.client.gui.screens.ConfirmLinkScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.util.ARGB
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.DyedItemColor
import java.net.URI

class ItemEditorScreen(
    private val parent: Screen?,
    private val sbid: String,
    stack: ItemStack
): Screen(Component.literal(sbid)) {
    private val preview = stack.copy()
    private val previewArea = SpacerElement(32, 32)
    private val swatch = SpacerElement(20, 20)
    private val uuid = stack.uuid
    private var globalReplacement = uuid == null || (uuid !in Config.uuidReplacements && sbid in Config.replacements)
    private var globalSkin = uuid == null || (uuid !in Config.skullTextures && sbid in Config.globalSkullTextures)
    private lateinit var layout: HeaderAndFooterLayout

    override fun init() {
        uuid?.let { UuidItemController.sync(it, sbid) }
        layout = HeaderAndFooterLayout(this)
        layout.addTitleHeader(title, font)
        layout.addToContents(LinearLayout.vertical().spacing(4)).apply {
            defaultCellSetting().alignHorizontallyCenter()
            addChild(previewArea)
            addChild(SpacerElement(0, 4))
            addChild(whitelistRow())
            addChild(replacementScopeRow())
            addChild(replacementRow())
            addChild(glintRow())
            addChild(armorColorRow())
            addChild(skullScopeRow())
            addChild(skullRow())
            addChild(skullLink()) { it.alignHorizontallyLeft() }
        }
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE) { onClose() }.width(200).build())
        layout.visitWidgets(::addRenderableWidget)
        repositionElements()
    }

    override fun repositionElements() = layout.arrangeElements()

    override fun onClose() = setScreen(parent)

    //~ if >=26.4 '(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float)' -> '(graphics: GuiGraphicsExtractor)'
    override fun extractRenderState(graphics: GuiGraphicsExtractor) {
        //~ if >=26.4 '(graphics, mouseX, mouseY, partialTick)' -> '(graphics)'
        super.extractRenderState(graphics)

        graphics.pose().pushMatrix()
        graphics.pose().translate(previewArea.x.toFloat(), previewArea.y.toFloat())
        graphics.pose().scale(2f, 2f)
        graphics.item(preview, 0, 0)
        graphics.pose().popMatrix()

        val color = uuid?.let(Config.armorColors::get)?.let { ARGB.opaque(it.toInt(16)) } ?: 0xFF555555.toInt()
        graphics.fill(swatch.x, swatch.y, swatch.x + swatch.width, swatch.y + swatch.height, 0xFF000000.toInt())
        graphics.fill(swatch.x + 1, swatch.y + 1, swatch.x + swatch.width - 1, swatch.y + swatch.height - 1, color)
    }

    private fun whitelistRow() = CycleButton.onOffBuilder(sbid in Config.whitelist).create(0, 0, 310, 20, Component.literal("Hypixel Texture")) { _, enabled ->
        ItemController.setWhitelisted(sbid, enabled)
    }.apply { blockedBy(if (UuidItemController.replacement(preview) != null) "Ignored while a replacement is set" else null) }

    private fun replacementScopeRow() = CycleButton.builder(
        { global: Boolean -> Component.literal(if (global) "Every $sbid" else "This Item") },
        globalReplacement
    ).withValues(listOf(false, true)).create(0, 0, 310, 20, Component.literal("Apply For")) { _, global ->
        globalReplacement = global
        rebuildWidgets()
    }.apply {
        setTooltip(Tooltip.create(Component.literal("A vanilla item set on this item takes priority over the one set for every $sbid")))
        blockedBy(if (uuid == null) "Hold this item and click Edit Held Item to give only it a vanilla item" else null)
    }

    private fun replacementRow() = LinearLayout.horizontal().spacing(4).apply {
        val current = if (globalReplacement) Config.replacements[sbid] else uuid?.let(Config.uuidReplacements::get)
        addChild(Button.builder(Component.literal("Vanilla item: ${current?.removePrefix("minecraft:") ?: "None"}")) {
            setScreen(VanillaItemPickerScreen(this@ItemEditorScreen) {
                setReplacement(it)
                rebuildWidgets()
            })
        }.width(230).build())

        addChild(Button.builder(Component.literal("Clear")) {
            clearReplacement()
            rebuildWidgets()
        }.width(76).build()).apply {
            active = current != null
        }
    }

    private fun setReplacement(vanillaId: String) {
        if (globalReplacement) ItemController.setReplacement(sbid, vanillaId)
        else uuid?.let { UuidItemController.setReplacement(it, sbid, vanillaId) }
    }

    private fun clearReplacement() {
        if (globalReplacement) ItemController.clearReplacement(sbid)
        else uuid?.let(UuidItemController::resetReplacement)
    }

    private fun glintRow() = CycleButton.builder(
        { state: String -> Component.literal(state.replaceFirstChar(Char::uppercase)) },
        Config.replacementGlints[sbid] ?: "default"
    ).withValues(ItemController.glintStates).create(0, 0, 310, 20, Component.literal("Enchantment Glint")) { _, state ->
        ItemController.setGlint(sbid, state)
    }

    private fun armorColorRow() = LinearLayout.horizontal().spacing(4).apply {
        val blocked = if (uuid == null) "Hold this item and click Edit Held Item to give it a custom color"
        else UuidItemController.armorColorBlocker(sbid, preview)

        val color = uuid?.let(Config.armorColors::get)?.let { "#$it" } ?: "Default"
        addChild(Button.builder(Component.literal("Armor color: $color")) {
            setScreen(ColorPickerScreen(this@ItemEditorScreen, DyedItemColor.getOrDefault(preview, 0xFFFFFF) and 0xFFFFFF) { rgb ->
                uuid?.let { UuidItemController.setArmorColor(it, sbid, rgb) }
                rebuildWidgets()
            })
        }.width(206).build()).apply {
            blockedBy(blocked)
        }
        addChild(swatch)
        addChild(Button.builder(Component.literal("Reset")) {
            uuid?.let(UuidItemController::resetArmorColor)
            rebuildWidgets()
        }.width(76).build()).apply {
            active = uuid != null && uuid in Config.armorColors
            blockedBy(blocked)
        }
    }

    private fun skullScopeRow() = CycleButton.builder(
        { global: Boolean -> Component.literal(if (global) "Every $sbid" else "This Item") },
        globalSkin
    ).withValues(listOf(false, true)).create(0, 0, 310, 20, Component.literal("Head Skin For")) { _, global ->
        globalSkin = global
        rebuildWidgets()
    }.apply {
        setTooltip(Tooltip.create(Component.literal("A skin set on this item takes priority over the skin set for every $sbid")))
        blockedBy(if (uuid == null) "Hold this item and click Edit Held Item to give only it a custom skin" else UuidItemController.skullBlocker(sbid, preview))
    }

    private fun skullRow() = LinearLayout.horizontal().spacing(4).apply {
        val blocked = UuidItemController.skullBlocker(sbid, preview)
        val current = if (globalSkin) Config.globalSkullTextures[sbid] else uuid?.let(Config.skullTextures::get)

        val howTo = Tooltip.create(Component.literal("Type a player name, or paste the \"Value\" from a head's page on minecraft-heads.com (under the \"For Developers\" title), then click Set Skin"))

        val input = EditBox(font, 154, 20, Component.literal("Head skin")).apply {
            @Suppress("UsePropertyAccessSyntax") setMaxLength(1024)
            setHint(Component.literal("Player name or texture"))
            setTooltip(howTo)
            value = current.orEmpty()
            blockedBy(blocked)
        }

        val set = Button.builder(Component.literal("Set Skin")) {
            if (! setSkin(input.value)) return@builder
            rebuildWidgets()
        }.width(72).tooltip(howTo).build()

        input.setResponder {
            val valid = UuidItemController.parseSkin(it.trim()) != null
            set.active = blocked == null && valid
            set.setTooltip(if (valid) null else howTo)
        }

        addChild(input)
        addChild(set).apply {
            active = false
            blockedBy(blocked)
        }
        addChild(Button.builder(Component.literal("Reset")) {
            resetSkin()
            rebuildWidgets()
        }.width(76).build()).apply {
            active = current != null
            blockedBy(blocked)
        }
    }

    private fun setSkin(input: String): Boolean {
        if (globalSkin) return ItemController.setSkin(sbid, input)
        return UuidItemController.setSkin(uuid ?: return false, sbid, input)
    }

    private fun resetSkin() {
        if (globalSkin) ItemController.clearSkin(sbid)
        else uuid?.let(UuidItemController::resetSkin)
    }

    private fun skullLink() = Component.literal("Browse heads on minecraft-heads.com").withStyle(ChatFormatting.AQUA).let {
        PlainTextButton(0, 0, font.width(it), font.lineHeight, it, ConfirmLinkScreen.confirmLink(this, URI.create("https://minecraft-heads.com")), font)
    }

    private fun AbstractWidget.blockedBy(reason: String?) {
        if (reason == null) return
        active = false
        (this as? EditBox)?.setEditable(false)
        setTooltip(Tooltip.create(Component.literal(reason)))
    }
}