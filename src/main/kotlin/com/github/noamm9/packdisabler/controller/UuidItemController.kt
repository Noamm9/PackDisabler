package com.github.noamm9.packdisabler.controller

import com.github.noamm9.packdisabler.PackDisabler
import com.github.noamm9.packdisabler.Utils.createProfile
import com.github.noamm9.packdisabler.Utils.skyblockId
import com.github.noamm9.packdisabler.Utils.uuid
import com.github.noamm9.packdisabler.config.Config
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.ResolvableProfile
import kotlin.io.encoding.Base64

object UuidItemController {
    private val textureValue = Regex("(?:^|textures\\.minecraft\\.net/texture/)([0-9a-fA-F]{32,})(?:\"|$)")
    private val customSkullProfiles = HashMap<String, ResolvableProfile>()
    private val playerName = Regex("[A-Za-z0-9_]{1,16}")
    private val textureHash = Regex("[0-9a-f]{32,}")
    private val hexColor = Regex("[0-9a-fA-F]{6}")

    fun customSkullProfile(stack: ItemStack): ResolvableProfile? {
        val skin = stack.uuid?.let(Config.skullTextures::get)
            ?: ItemController.id(stack)?.let(Config.globalSkullTextures::get)
            ?: return null
        
        return customSkullProfiles.getOrPut(skin) {
            if (! textureHash.matches(skin)) ResolvableProfile.createUnresolved(skin)
            else createProfile(skin, Base64.encode("""{"textures":{"SKIN":{"url":"http://textures.minecraft.net/texture/$skin"}}}""".toByteArray()))
        }
    }

    fun replacement(stack: ItemStack): String? = stack.uuid?.let(Config.uuidReplacements::get)
        ?: ItemController.id(stack)?.let(Config.replacements::get)

    fun parseSkin(input: String): String? {
        if (playerName.matches(input)) return input

        val decoded = runCatching { Base64.decode(input).decodeToString() }.getOrDefault("")
        return (textureValue.find(input) ?: textureValue.find(decoded))?.groupValues?.get(1)?.lowercase()
    }

    fun parseColor(input: String): Int? {
        val color = input.removePrefix("#")
        if (! hexColor.matches(color)) return null
        return color.toInt(16)
    }

    fun armorColorBlocker(sbid: String, stack: ItemStack): String? {
        if (! ItemController.effectiveStack(stack).`is`(ItemTags.CAULDRON_CAN_REMOVE_DYE)) return "Item is not dyeable"
        return null
    }

    fun skullBlocker(sbid: String, stack: ItemStack): String? {
        val effective = ItemController.effectiveStack(stack)
        if (! effective.`is`(Items.PLAYER_HEAD) && effective.skyblockId !in PackDisabler.idToSkullProfile) return "Item is not a head"
        return null
    }

    fun setReplacement(uuid: String, sbid: String, vanillaId: String): Boolean {
        Config.uuidReplacements[uuid] = ItemController.parseReplacement(vanillaId) ?: return false
        sync(uuid, sbid)
        return true
    }

    fun resetReplacement(uuid: String) {
        Config.uuidReplacements.remove(uuid)
        sync(uuid, Config.uuidItems[uuid])
    }

    fun setArmorColor(uuid: String, sbid: String, rgb: Int) {
        Config.armorColors[uuid] = "%06X".format(rgb)
        sync(uuid, sbid)
    }

    fun resetArmorColor(uuid: String) {
        Config.armorColors.remove(uuid)
        sync(uuid, Config.uuidItems[uuid])
    }

    fun setSkin(uuid: String, sbid: String, input: String): Boolean {
        Config.skullTextures[uuid] = parseSkin(input.trim()) ?: return false
        sync(uuid, sbid)
        return true
    }

    fun resetSkin(uuid: String) {
        Config.skullTextures.remove(uuid)
        sync(uuid, Config.uuidItems[uuid])
    }

    fun sync(uuid: String, sbid: String?) {
        val configured = uuid in Config.uuidReplacements || uuid in Config.armorColors || uuid in Config.skullTextures
        if (configured && sbid != null && Config.uuidItems[uuid] != sbid) Config.uuidItems[uuid] = sbid
        if (! configured && uuid in Config.uuidItems) Config.uuidItems.remove(uuid)
    }

    fun reset(uuid: String) {
        Config.uuidReplacements.remove(uuid)
        Config.armorColors.remove(uuid)
        Config.skullTextures.remove(uuid)
        Config.uuidItems.remove(uuid)
    }
}