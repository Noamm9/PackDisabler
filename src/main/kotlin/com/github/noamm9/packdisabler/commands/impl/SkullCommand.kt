package com.github.noamm9.packdisabler.commands.impl

import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.Utils.uuid
import com.github.noamm9.packdisabler.controller.ItemController
import com.github.noamm9.packdisabler.controller.UuidItemController
import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.minecraft.client.Minecraft
//~ if >=26.4 'commands.SharedSuggestionProvider' -> 'commands.suggestions.SuggestionContext'
import net.minecraft.commands.suggestions.SuggestionContext
import net.minecraft.world.item.ItemStack

object SkullCommand {
    fun build() = ClientCommands.literal("skull").apply {
        then(setCommand(false))
        then(removeCommand())
        then(ClientCommands.literal("global").apply {
            then(setCommand(true))
            then(removeGlobalCommand())
        })
    }

    private fun setCommand(global: Boolean) = ClientCommands.literal("set").apply {
        then(ClientCommands.literal("player").then(ClientCommands.argument("Player Name", StringArgumentType.word()).apply {
            suggests { _, builder ->
                //~ if >=26.4 'SharedSuggestionProvider' -> 'SuggestionContext'
                SuggestionContext.suggest(
                    Minecraft.getInstance().connection?.onlinePlayers?.filter { it.profile.id().version() == 4 }?.map { it.profile.name }.orEmpty(),
                    builder
                )
            }

            executes { context ->
                setSkin(StringArgumentType.getString(context, "Player Name"), global)
                Command.SINGLE_SUCCESS
            }
        }))

        then(ClientCommands.literal("texture").then(ClientCommands.argument("Texture Value", StringArgumentType.greedyString()).executes { context ->
            setSkin(StringArgumentType.getString(context, "Texture Value"), global)
            Command.SINGLE_SUCCESS
        }))
    }

    private fun setSkin(input: String, global: Boolean) {
        val stack = Minecraft.getInstance().player?.mainHandItem ?: ItemStack.EMPTY
        val sbid = ItemController.id(stack) ?: return chat("§cHeld item has no SkyBlock ID!§r")
        UuidItemController.skullBlocker(sbid, stack)?.let { return chat("§c$it!§r") }

        val applied = if (global) ItemController.setSkin(sbid, input)
        else UuidItemController.setSkin(stack.uuid ?: return chat("§cHeld item has no SkyBlock UUID!§r"), sbid, input)
        if (! applied) {
            return chat("§cInvalid skin! Use a player name, or paste the head's §eValue§c from a site like minecraft-heads.com.§r")
        }

        chat(if (global) "Head skin updated for every §e$sbid§r." else "Head skin updated.")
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

    private fun removeGlobalCommand() = ClientCommands.literal("remove").executes { _ ->
        val target = ItemController.id(Minecraft.getInstance().player?.mainHandItem) ?: run {
            chat("§cHeld item has no SkyBlock ID!§r")
            return@executes Command.SINGLE_SUCCESS
        }

        ItemController.clearSkin(target)
        chat("Removed head skin override for every §e$target§r.")
        Command.SINGLE_SUCCESS
    }
}