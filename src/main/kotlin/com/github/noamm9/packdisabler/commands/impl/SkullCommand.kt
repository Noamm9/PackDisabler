package com.github.noamm9.packdisabler.commands.impl

import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.config.Config
import com.github.noamm9.packdisabler.config.managers.WLM
import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.client.Minecraft
import java.util.*

object SkullCommand {
    private val textureHash = Regex("(?:^|textures\\.minecraft\\.net/texture/)([0-9a-fA-F]{32,})(?:\"|$)")

    fun build() = ClientCommands.literal("skull").apply {
        then(setCommand())
        then(removeCommand())
        then(listCommand())
    }

    private fun setCommand() = ClientCommands.literal("set").then(
        ClientCommands.argument("texture", StringArgumentType.greedyString()).executes { context ->
            val target = WLM.id(Minecraft.getInstance().player?.mainHandItem) ?: run {
                chat("§cHeld item has no SkyBlock ID!§r")
                return@executes Command.SINGLE_SUCCESS
            }

            val input = StringArgumentType.getString(context, "texture").trim()
            val decoded = runCatching { Base64.getDecoder().decode(input).decodeToString() }.getOrDefault("")
            val hash = (textureHash.find(input) ?: textureHash.find(decoded))?.groupValues?.get(1)?.lowercase() ?: run {
                chat("§cInvalid texture: use a texture hash, url or base64 value.§r")
                return@executes Command.SINGLE_SUCCESS
            }

            Config.skullTextures[target] = hash
            chat("§e$target§r now uses a custom head texture.")
            Command.SINGLE_SUCCESS
        }
    )

    private fun removeCommand() = ClientCommands.literal("remove").executes { _ ->
        val target = WLM.id(Minecraft.getInstance().player?.mainHandItem) ?: run {
            chat("§cHeld item has no SkyBlock ID!§r")
            return@executes Command.SINGLE_SUCCESS
        }

        Config.skullTextures.remove(target)
        chat("Removed custom head texture for §e$target§r.")
        Command.SINGLE_SUCCESS
    }

    private fun listCommand(): LiteralArgumentBuilder<FabricClientCommandSource> = ClientCommands.literal("list").executes { _ ->
        if (Config.skullTextures.isEmpty()) chat("No custom head textures set.")
        else chat(buildString {
            appendLine("§eCurrent custom head textures:§r")
            Config.skullTextures.forEach { (target, hash) -> appendLine("§b$target§r -> §a$hash§r") }
        })

        Command.SINGLE_SUCCESS
    }
}
