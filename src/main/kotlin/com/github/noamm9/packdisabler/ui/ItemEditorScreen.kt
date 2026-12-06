package com.github.noamm9.packdisabler.ui

import com.github.noamm9.packdisabler.PackDisabler
import com.github.noamm9.packdisabler.Utils.setScreen
import com.github.noamm9.packdisabler.Utils.skyblockId
import com.github.noamm9.packdisabler.Utils.uuid
import com.github.noamm9.packdisabler.config.Config
import com.github.noamm9.packdisabler.config.managers.SM
import net.minecraft.ChatFormatting
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.components.*
import net.minecraft.client.gui.layouts.*
import net.minecraft.client.gui.screens.ConfirmLinkScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.tags.ItemTags
import net.minecraft.util.ARGB
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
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
    private lateinit var layout: HeaderAndFooterLayout

    private val effectiveStack
        get() = Config.replacements[sbid]?.let {
            BuiltInRegistries.ITEM.getValue(Identifier.parse(it)).defaultInstance
        } ?: preview

    override fun init() {
        syncUuidItem()
        layout = HeaderAndFooterLayout(this)
        layout.addTitleHeader(title, font)
        layout.addToContents(LinearLayout.vertical().spacing(4)).apply {
            defaultCellSetting().alignHorizontallyCenter()
            addChild(previewArea)
            addChild(SpacerElement(0, 4))
            addChild(whitelistRow())
            addChild(replacementRow())
            addChild(glintRow())
            addChild(armorColorRow())
            addChild(skullRow())
            addChild(skullLink()) { it.alignHorizontallyLeft() }
        }
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE) { onClose() }.width(200).build())
        layout.visitWidgets(::addRenderableWidget)
        repositionElements()
    }

    override fun repositionElements() = layout.arrangeElements()

    override fun onClose() = setScreen(parent)

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick)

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
        if (enabled) Config.whitelist.add(sbid) else Config.whitelist.remove(sbid)
    }.apply { blockedBy(if (sbid in Config.replacements) "Ignored while a replacement is set" else null) }

    private fun replacementRow() = LinearLayout.horizontal().spacing(4).apply {
        val replacement = Config.replacements[sbid]?.removePrefix("minecraft:") ?: "None"
        addChild(Button.builder(Component.literal("Vanilla item: $replacement")) {
            setScreen(VanillaItemPickerScreen(this@ItemEditorScreen) {
                Config.replacements[sbid] = it
                rebuildWidgets()
            })
        }.width(230).build())

        addChild(Button.builder(Component.literal("Clear")) {
            Config.replacements.remove(sbid)
            Config.replacementGlints.remove(sbid)
            rebuildWidgets()
        }.width(76).build()).apply {
            active = sbid in Config.replacements
        }
    }

    private fun glintRow() = CycleButton.builder(
        { state: String -> Component.literal(state.replaceFirstChar(Char::uppercase)) },
        Config.replacementGlints[sbid] ?: "default"
    ).withValues("default", "on", "off").create(0, 0, 310, 20, Component.literal("Enchantment Glint")) { _, state ->
        if (state == "default") Config.replacementGlints.remove(sbid) else Config.replacementGlints[sbid] = state
    }

    private fun armorColorRow() = LinearLayout.horizontal().spacing(4).apply {
        val blocked = when {
            uuid == null -> "Hold this item and click Edit Held Item to give it a custom color"
            ! effectiveStack.`is`(ItemTags.CAULDRON_CAN_REMOVE_DYE) -> "Item is not dyeable"
            else -> null
        }

        val color = uuid?.let(Config.armorColors::get)?.let { "#$it" } ?: "Default"
        addChild(Button.builder(Component.literal("Armor color: $color")) {
            setScreen(ColorPickerScreen(this@ItemEditorScreen, DyedItemColor.getOrDefault(preview, 0xFFFFFF) and 0xFFFFFF) { rgb ->
                uuid?.let { Config.armorColors[it] = "%06X".format(rgb) }
                rebuildWidgets()
            })
        }.width(206).build()).apply {
            blockedBy(blocked)
        }
        addChild(swatch)
        addChild(Button.builder(Component.literal("Reset")) {
            uuid?.let(Config.armorColors::remove)
            rebuildWidgets()
        }.width(76).build()).apply {
            active = uuid != null && uuid in Config.armorColors
            blockedBy(blocked)
        }
    }

    private fun skullRow() = LinearLayout.horizontal().spacing(4).apply {
        val blocked = when {
            uuid == null -> "Hold this item and click Edit Held Item to give it a custom skin"
            ! effectiveStack.`is`(Items.PLAYER_HEAD) && effectiveStack.skyblockId !in PackDisabler.idToSkullProfile -> "Item is not a head"
            else -> null
        }

        val howTo = Tooltip.create(Component.literal("Type a player name, or paste the \"Value\" from a head's page on minecraft-heads.com (under the \"For Developers\" title), then click Set Skin"))

        val input = EditBox(font, 154, 20, Component.literal("Head skin")).apply {
            @Suppress("UsePropertyAccessSyntax") setMaxLength(1024)
            setHint(Component.literal("Player name or texture"))
            setTooltip(howTo)
            value = uuid?.let(Config.skullTextures::get).orEmpty()
            blockedBy(blocked)
        }

        val set = Button.builder(Component.literal("Set Skin")) {
            val target = uuid ?: return@builder
            Config.skullTextures[target] = SM.parseSkin(input.value.trim()) ?: return@builder
            rebuildWidgets()
        }.width(72).tooltip(howTo).build()

        input.setResponder {
            val valid = SM.parseSkin(it.trim()) != null
            set.active = blocked == null && valid
            set.setTooltip(if (valid) null else howTo)
        }

        addChild(input)
        addChild(set).apply {
            active = false
            blockedBy(blocked)
        }
        addChild(Button.builder(Component.literal("Reset")) {
            uuid?.let(Config.skullTextures::remove)
            rebuildWidgets()
        }.width(76).build()).apply {
            active = uuid != null && uuid in Config.skullTextures
            blockedBy(blocked)
        }
    }

    private fun skullLink() = Component.literal("Browse heads on minecraft-heads.com").withStyle(ChatFormatting.AQUA).let {
        PlainTextButton(0, 0, font.width(it), font.lineHeight, it, ConfirmLinkScreen.confirmLink(this, URI.create("https://minecraft-heads.com")), font)
    }

    private fun syncUuidItem() {
        val target = uuid ?: return
        val configured = target in Config.armorColors || target in Config.skullTextures
        if (configured && Config.uuidItems[target] != sbid) Config.uuidItems[target] = sbid
        if (! configured && target in Config.uuidItems) Config.uuidItems.remove(target)
    }

    private fun AbstractWidget.blockedBy(reason: String?) {
        if (reason == null) return
        active = false
        (this as? EditBox)?.setEditable(false)
        setTooltip(Tooltip.create(Component.literal(reason)))
    }
}