package com.github.noamm9.packdisabler.commands.impl

import com.github.noamm9.packdisabler.PackDisabler
import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.Utils.createProfile
import com.github.noamm9.packdisabler.Utils.skyblockId
import com.github.noamm9.packdisabler.Utils.uuid
import com.github.noamm9.packdisabler.config.Config
import com.github.noamm9.packdisabler.config.managers.WLM
import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.minecraft.client.Minecraft
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.ResolvableProfile
import kotlin.io.encoding.Base64

object SkullCommand {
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

    fun build() = ClientCommands.literal("skull").apply {
        then(setCommand())
        then(removeCommand())
    }

    private fun setCommand() = ClientCommands.literal("set").apply {
        then(ClientCommands.literal("player").then(ClientCommands.argument("Player Name", StringArgumentType.word()).apply {
            suggests { _, builder ->
                SharedSuggestionProvider.suggest(
                    Minecraft.getInstance().connection?.onlinePlayers?.filter { it.profile.id().version() == 4 }?.map { it.profile.name }.orEmpty(),
                    builder
                )
            }

            executes { context ->
                val name = StringArgumentType.getString(context, "Player Name")
                if (! playerName.matches(name)) {
                    chat("§cInvalid player name: §e$name§c.§r")
                    return@executes Command.SINGLE_SUCCESS
                }

                setSkin(name)
                Command.SINGLE_SUCCESS
            }
        }))

        then(ClientCommands.literal("texture").then(ClientCommands.argument("Texture Value", StringArgumentType.greedyString()).executes { context ->
            val input = StringArgumentType.getString(context, "Texture Value").trim()
            val decoded = runCatching { Base64.decode(input).decodeToString() }.getOrDefault("")
            val hash = (textureValue.find(input) ?: textureValue.find(decoded))?.groupValues?.get(1)?.lowercase() ?: run {
                chat("§cInvalid texture! Paste the head's §eValue§c from a site like minecraft-heads.com.§r")
                return@executes Command.SINGLE_SUCCESS
            }

            setSkin(hash)
            Command.SINGLE_SUCCESS
        }))
    }

    private fun setSkin(skin: String) {
        val stack = Minecraft.getInstance().player?.mainHandItem
        val target = stack?.uuid ?: return chat("§cHeld item has no SkyBlock UUID!§r")

        val item = Config.replacements[WLM.id(stack)]?.let {
            BuiltInRegistries.ITEM.getValue(Identifier.parse(it)).defaultInstance
        } ?: stack

        if (! item.`is`(Items.PLAYER_HEAD) && item.skyblockId !in PackDisabler.idToSkullProfile) {
            return chat("§cHeld item is not a head!§r")
        }

        Config.skullTextures[target] = skin
        chat("Head skin updated.")
    }

    private fun removeCommand() = ClientCommands.literal("remove").executes { _ ->
        val target = Minecraft.getInstance().player?.mainHandItem?.uuid ?: run {
            chat("§cHeld item has no SkyBlock UUID!§r")
            return@executes Command.SINGLE_SUCCESS
        }

        Config.skullTextures.remove(target)
        chat("Removed head skin override.")
        Command.SINGLE_SUCCESS
    }
}