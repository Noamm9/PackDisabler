package com.github.noamm9.packdisabler.commands.impl

import com.github.noamm9.packdisabler.controller.PackController
import com.mojang.brigadier.Command
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource

object ImportCommand {
    fun build(): LiteralArgumentBuilder<FabricClientCommandSource> = ClientCommands.literal("import").executes {
        PackController.import()
        Command.SINGLE_SUCCESS
    }
}