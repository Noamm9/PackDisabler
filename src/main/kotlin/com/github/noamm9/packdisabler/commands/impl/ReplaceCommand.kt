package com.github.noamm9.packdisabler.commands.impl

import com.github.noamm9.packdisabler.PackDisabler
import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.Utils.uuid
import com.github.noamm9.packdisabler.config.Config
import com.github.noamm9.packdisabler.controller.ItemController
import com.github.noamm9.packdisabler.controller.UuidItemController
import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.client.Minecraft
import net.minecraft.world.item.ItemStack

object ReplaceCommand {
    fun build() = ClientCommands.literal("replace").apply {
        then(ClientCommands.literal("sbid").apply {
            then(setCommand(false))
            then(removeCommand())
            then(listCommand())
        })
        then(ClientCommands.literal("uuid").apply {
            then(setCommand(true))
            then(removeUuidCommand())
            then(listUuidCommand())
        })
    }

    private fun setCommand(single: Boolean) = ClientCommands.literal("set").then(ClientCommands.argument("replacement", StringArgumentType.greedyString()).apply {
        suggests { _, builder ->
            val remaining = builder.remaining.substringAfter(':')
            PackDisabler.vanillaItemModels.keys.asSequence()
                .map { it.removePrefix("minecraft:") }
                .filter { it.startsWith(remaining, ignoreCase = true) }
                .forEach(builder::suggest)
            builder.buildFuture()
        }

        executes { context ->
            setReplacement(StringArgumentType.getString(context, "replacement"), single)
            Command.SINGLE_SUCCESS
        }
    })

    private fun setReplacement(input: String, single: Boolean) {
        val stack = Minecraft.getInstance().player?.mainHandItem ?: ItemStack.EMPTY
        val sbid = ItemController.id(stack) ?: return chat("§cHeld item has no SkyBlock ID!§r")

        val applied = if (! single) ItemController.setReplacement(sbid, input)
        else UuidItemController.setReplacement(stack.uuid ?: return chat("§cHeld item has no SkyBlock UUID!§r"), sbid, input)
        if (! applied) return chat("§cUnknown vanilla item ID: §e$input§c.§r")

        chat(if (single) "This §e$sbid§r now looks like §e${UuidItemController.replacement(stack)}§r." else "§e$sbid§r now looks like §e${Config.replacements[sbid]}§r.")
    }

    private fun removeCommand() = ClientCommands.literal("remove").executes { _ ->
        val target = ItemController.id(Minecraft.getInstance().player?.mainHandItem) ?: run {
            chat("§cHeld item has no SkyBlock ID!§r")
            return@executes Command.SINGLE_SUCCESS
        }

        ItemController.clearReplacement(target)
        chat("Removed visual replacement for §e$target§r.")
        Command.SINGLE_SUCCESS
    }

    private fun removeUuidCommand() = ClientCommands.literal("remove").executes { _ ->
        val target = Minecraft.getInstance().player?.mainHandItem?.uuid ?: run {
            chat("§cHeld item has no SkyBlock UUID!§r")
            return@executes Command.SINGLE_SUCCESS
        }

        UuidItemController.resetReplacement(target)
        chat("Removed visual replacement for this item.")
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

    private fun listUuidCommand(): LiteralArgumentBuilder<FabricClientCommandSource> = ClientCommands.literal("list").executes { _ ->
        if (Config.uuidReplacements.isEmpty()) chat("No item visual replacements set.")
        else chat(buildString {
            appendLine("§eCurrent item visual replacements:§r")
            Config.uuidReplacements.forEach { (uuid, replacement) -> appendLine("§b${Config.uuidItems[uuid] ?: uuid}§r ->§a$replacement§r") }
        })

        Command.SINGLE_SUCCESS
    }
}