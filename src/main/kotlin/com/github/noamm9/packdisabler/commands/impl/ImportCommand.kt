package com.github.noamm9.packdisabler.commands.impl

import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.config.managers.RM
import com.mojang.brigadier.Command
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource

object ImportCommand {
    fun build(): LiteralArgumentBuilder<FabricClientCommandSource> = ClientCommands.literal("import").executes {
        run()
        Command.SINGLE_SUCCESS
    }

    fun run() {
        val count = RM.import() ?: return chat("§cFailed to import visual replacements. Is the clipboard data valid?§r")
        chat("§aImported $count visual replacement(s) from the clipboard.§r")
    }
}