package com.github.noamm9.packdisabler.config.managers

import com.github.noamm9.packdisabler.Utils.createProfile
import com.github.noamm9.packdisabler.Utils.uuid
import com.github.noamm9.packdisabler.config.Config
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ResolvableProfile
import kotlin.io.encoding.Base64

object SM {
    private val textureValue = Regex("(?:^|textures\\.minecraft\\.net/texture/)([0-9a-fA-F]{32,})(?:\"|$)")
    private val customSkullProfiles = HashMap<String, ResolvableProfile>()
    private val playerName = Regex("[A-Za-z0-9_]{1,16}")
    private val textureHash = Regex("[0-9a-f]{32,}")

    fun customSkullProfile(stack: ItemStack): ResolvableProfile? {
        val skin = stack.uuid?.let(Config.skullTextures::get) ?: return null
        return customSkullProfiles.getOrPut(skin) {
            if (! textureHash.matches(skin)) ResolvableProfile.createUnresolved(skin)
            else createProfile(skin, Base64.encode("""{"textures":{"SKIN":{"url":"http://textures.minecraft.net/texture/$skin"}}}""".toByteArray()))
        }
    }

    fun parseSkin(input: String): String? {
        if (playerName.matches(input)) return input

        val decoded = runCatching { Base64.decode(input).decodeToString() }.getOrDefault("")
        return (textureValue.find(input) ?: textureValue.find(decoded))?.groupValues?.get(1)?.lowercase()
    }
}