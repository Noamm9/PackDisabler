package com.github.noamm9.packdisabler.commands.impl

import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.config.Config
import com.github.noamm9.packdisabler.controller.PackController
import com.mojang.brigadier.Command
import net.fabricmc.fabric.api.client.command.v2.ClientCommands

object TextColorsCommand {
    fun build() = ClientCommands.literal("textcolors").executes {
        val enabled = ! Config.newTextColors
        PackController.setTextColors(enabled)

        chat("New text colors: ${if (enabled) "§aON" else "§cOFF"}§r")
        Command.SINGLE_SUCCESS
    }
}