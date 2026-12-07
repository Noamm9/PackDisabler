package com.github.noamm9.packdisabler.commands.impl

import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.config.Config
import com.github.noamm9.packdisabler.controller.ItemController
import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.client.Minecraft

object GlintCommand {
    fun build() = ClientCommands.literal("glint").apply {
        then(setCommand())
        then(removeCommand())
        then(listCommand())
    }

    private fun setCommand() = ClientCommands.literal("set").then(
        ClientCommands.argument("state", StringArgumentType.word()).suggests { _, builder ->
            ItemController.glintStates.forEach(builder::suggest)
            builder.buildFuture()
        }.executes { context ->
            val target = ItemController.id(Minecraft.getInstance().player?.mainHandItem) ?: run {
                chat("§cHeld item has no Skyblock ID!§r")
                return@executes Command.SINGLE_SUCCESS
            }

            val state = StringArgumentType.getString(context, "state").lowercase()
            if (! ItemController.setGlint(target, state)) {
                chat("§cInvalid glint state: §e$state§c. Use §eon§c, §eoff§c or §edefault§c.§r")
                return@executes Command.SINGLE_SUCCESS
            }

            chat("Enchantment glint for §e$target§r: §e$state§r.")
            Command.SINGLE_SUCCESS
        }
    )

    private fun removeCommand() = ClientCommands.literal("remove").executes { _ ->
        val target = ItemController.id(Minecraft.getInstance().player?.mainHandItem) ?: run {
            chat("§cHeld item has no Skyblock ID!§r")
            return@executes Command.SINGLE_SUCCESS
        }

        ItemController.setGlint(target, "default")
        chat("Removed enchantment glint override for §e$target§r.")
        Command.SINGLE_SUCCESS
    }

    private fun listCommand(): LiteralArgumentBuilder<FabricClientCommandSource> = ClientCommands.literal("list").executes { _ ->
        if (Config.replacementGlints.isEmpty()) chat("No enchantment glint overrides set.")
        else chat(buildString {
            appendLine("§eCurrent enchantment glint overrides:§r")
            Config.replacementGlints.forEach { (target, state) -> appendLine("§b$target§r -> §a$state§r") }
        })

        Command.SINGLE_SUCCESS
    }
}