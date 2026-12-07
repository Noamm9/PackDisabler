package com.github.noamm9.packdisabler.commands.impl

import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.Utils.uuid
import com.github.noamm9.packdisabler.controller.ItemController
import com.github.noamm9.packdisabler.controller.UuidItemController
import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.minecraft.client.Minecraft
import net.minecraft.commands.SharedSuggestionProvider

object SkullCommand {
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
                setSkin(StringArgumentType.getString(context, "Player Name"))
                Command.SINGLE_SUCCESS
            }
        }))

        then(ClientCommands.literal("texture").then(ClientCommands.argument("Texture Value", StringArgumentType.greedyString()).executes { context ->
            setSkin(StringArgumentType.getString(context, "Texture Value"))
            Command.SINGLE_SUCCESS
        }))
    }

    private fun setSkin(input: String) {
        val stack = Minecraft.getInstance().player?.mainHandItem
        val sbid = ItemController.id(stack)
        val target = stack?.uuid
        if (sbid == null || target == null) return chat("§cHeld item has no SkyBlock UUID!§r")

        UuidItemController.skullBlocker(sbid, stack)?.let { return chat("§c$it!§r") }

        if (! UuidItemController.setSkin(target, sbid, input)) {
            return chat("§cInvalid skin! Use a player name, or paste the head's §eValue§c from a site like minecraft-heads.com.§r")
        }

        chat("Head skin updated.")
    }

    private fun removeCommand() = ClientCommands.literal("remove").executes { _ ->
        val target = Minecraft.getInstance().player?.mainHandItem?.uuid ?: run {
            chat("§cHeld item has no SkyBlock UUID!§r")
            return@executes Command.SINGLE_SUCCESS
        }

        UuidItemController.resetSkin(target)
        chat("Removed head skin override.")
        Command.SINGLE_SUCCESS
    }
}