package com.github.noamm9.packdisabler.commands


import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.Utils.setScreen
import com.github.noamm9.packdisabler.commands.impl.*
import com.github.noamm9.packdisabler.config.managers.WLM
import com.github.noamm9.packdisabler.ui.MainScreen
import com.mojang.brigadier.Command
import com.mojang.brigadier.CommandDispatcher
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
import net.minecraft.client.Minecraft

object ModCommands {
    private val usage = mapOf(
        "/@MODID@" to "Open the config menu.",
        "/@MODID@ help" to "Show this message.",
        "/@MODID@ reload" to "Download + reload pack.",
        "/@MODID@ export" to "Copy all replacements to clipboard.",
        "/@MODID@ import" to "Import all replacements from clipboard.",
    )

    fun printFirstUseMessage() {
        chat(buildString {
            appendLine("§fSkyBlock textures disabled automatically.")
            appendLine("Your own resource packs still work.")
            appendLine("Hover an inventory item and press §e${WLM.keybind.translatedKeyMessage.string}§f to toggle its texture.")
            appendLine("Run §e/@MODID@§f to configure items.")
            appendLine("§e/@MODID@ help §f- All commands + usage.")
        }.trimEnd())
    }

    fun printHelp(): Int {
        chat(buildString {
            appendLine("§fCommands + usage")
            usage.forEach { (usage, desc) -> appendLine("§e$usage §f- $desc") }
        }.trimEnd())
        return Command.SINGLE_SUCCESS
    }

    fun register(dispatcher: CommandDispatcher<FabricClientCommandSource>) {
        dispatcher.register(ClientCommands.literal("@MODID@").apply {
            executes {
                Minecraft.getInstance().schedule { setScreen(MainScreen()) }
                Command.SINGLE_SUCCESS
            }
            then(ClientCommands.literal("help").executes { printHelp() })
            then(ReloadCommand.build())
            then(ImportCommand.build())
            then(ExportCommand.build())
        })
    }
}
