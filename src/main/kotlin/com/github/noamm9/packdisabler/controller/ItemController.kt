package com.github.noamm9.packdisabler.controller

import com.github.noamm9.packdisabler.PackDisabler
import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.Utils.customData
import com.github.noamm9.packdisabler.Utils.skyblockId
import com.github.noamm9.packdisabler.config.Config
import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.KeyMapping
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack

object ItemController {
    private val keybindCategory = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("@MODID@", "keybinds"))
    val keybind = KeyMapping("Whitelist Item", InputConstants.KEY_P, keybindCategory)
    val debugKeybind = KeyMapping("Debug", InputConstants.UNKNOWN.value, keybindCategory)

    val glintStates = listOf("default", "on", "off")

    // could be expended in the future
    fun id(stack: ItemStack?): String? {
        if (stack == null) return null
        if (stack.isEmpty) return null

        val data = stack.customData
        if ("quiver_arrow" in data) return "quiver_arrow"

        return skyblockId(data)
    }

    fun toggleWhitelist(sbid: String) {
        val enabled = sbid !in Config.whitelist
        setWhitelisted(sbid, enabled)
        chat(if (enabled) "Added §e$sbid§r to whitelist!" else "Removed §e$sbid§r from whitelist!")
    }

    fun setWhitelisted(sbid: String, enabled: Boolean) {
        if (enabled) Config.whitelist.add(sbid) else Config.whitelist.remove(sbid)
    }

    fun parseReplacement(vanillaId: String): String? {
        val replacement = "minecraft:${vanillaId.lowercase().removePrefix("minecraft:")}"
        if (replacement !in PackDisabler.vanillaItemModels) return null
        return replacement
    }

    fun setReplacement(sbid: String, vanillaId: String): Boolean {
        Config.replacements[sbid] = parseReplacement(vanillaId) ?: return false
        return true
    }

    fun clearReplacement(sbid: String) {
        Config.replacements.remove(sbid)
        Config.replacementGlints.remove(sbid)
    }

    fun setGlint(sbid: String, state: String): Boolean {
        if (state !in glintStates) return false

        if (state == "default") Config.replacementGlints.remove(sbid)
        else Config.replacementGlints[sbid] = state
        return true
    }

    fun setSkin(sbid: String, input: String): Boolean {
        Config.globalSkullTextures[sbid] = UuidItemController.parseSkin(input.trim()) ?: return false
        return true
    }

    fun clearSkin(sbid: String) {
        Config.globalSkullTextures.remove(sbid)
    }

    fun effectiveStack(stack: ItemStack): ItemStack = UuidItemController.replacement(stack)?.let {
        BuiltInRegistries.ITEM.getValue(Identifier.parse(it)).defaultInstance
    } ?: stack

    fun reset(sbid: String) {
        Config.whitelist.remove(sbid)
        clearReplacement(sbid)
        clearSkin(sbid)
    }
}