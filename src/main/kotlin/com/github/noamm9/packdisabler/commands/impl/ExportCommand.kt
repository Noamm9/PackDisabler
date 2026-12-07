package com.github.noamm9.packdisabler.commands.impl

import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.config.managers.RM
import com.mojang.brigadier.Command
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource

object ExportCommand {
    fun build(): LiteralArgumentBuilder<FabricClientCommandSource> = ClientCommands.literal("export").executes {
        run()
        Command.SINGLE_SUCCESS
    }

    fun run() = chat("§aCopied ${RM.export()} visual replacement(s) to the clipboard.§r")
}