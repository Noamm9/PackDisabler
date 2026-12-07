package com.github.noamm9.packdisabler.commands.impl

import com.github.noamm9.packdisabler.PackDisabler
import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.config.Config
import com.github.noamm9.packdisabler.controller.ItemController
import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.client.Minecraft

object ReplaceCommand {
    fun build() = ClientCommands.literal("replace").apply {
        then(setCommand())
        then(removeCommand())
        then(listCommand())
    }

    private fun setCommand() = ClientCommands.literal("set").then(ClientCommands.argument("replacement", StringArgumentType.greedyString()).apply {
        suggests { _, builder ->
            val remaining = builder.remaining.substringAfter(':')
            PackDisabler.vanillaItemModels.keys.asSequence()
                .map { it.removePrefix("minecraft:") }
                .filter { it.startsWith(remaining, ignoreCase = true) }
                .forEach(builder::suggest)
            builder.buildFuture()
        }

        executes { context ->
            val target = ItemController.id(Minecraft.getInstance().player?.mainHandItem) ?: run {
                chat("§cHeld item has no SkyBlock ID!§r")
                return@executes Command.SINGLE_SUCCESS
            }

            val replacementInput = StringArgumentType.getString(context, "replacement")
            if (! ItemController.setReplacement(target, replacementInput)) {
                chat("§cUnknown vanilla item ID: §e$replacementInput§c.§r")
                return@executes Command.SINGLE_SUCCESS
            }

            chat("§e$target§r now looks like §e${Config.replacements[target]}§r.")
            Command.SINGLE_SUCCESS
        }
    })

    private fun removeCommand() = ClientCommands.literal("remove").executes { _ ->
        val target = ItemController.id(Minecraft.getInstance().player?.mainHandItem) ?: run {
            chat("§cHeld item has no SkyBlock ID!§r")
            return@executes Command.SINGLE_SUCCESS
        }

        ItemController.clearReplacement(target)
        chat("Removed visual replacement for §e$target§r.")
        Command.SINGLE_SUCCESS
    }

    private fun listCommand(): LiteralArgumentBuilder<FabricClientCommandSource> = ClientCommands.literal("list").executes { _ ->
        if (Config.replacements.isEmpty()) chat("No visual replacements set.")
        else chat(buildString {
            appendLine("§eCurrent visual replacements:§r")
            Config.replacements.forEach { (target, replacement) -> appendLine("§b$target§r -> §a$replacement§r") }
        })

        Command.SINGLE_SUCCESS
    }
}