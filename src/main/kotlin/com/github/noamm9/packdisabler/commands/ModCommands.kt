package com.github.noamm9.packdisabler.commands


import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.Utils.setScreen
import com.github.noamm9.packdisabler.commands.impl.*
import com.github.noamm9.packdisabler.controller.ItemController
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
        "/@MODID@ textcolors" to "Toggle new text colors.",
        "/@MODID@ whitelist [SkyBlock ID]" to "Toggle Hypixel texture.",
        "/@MODID@ replace sbid set <vanilla item>" to "Set vanilla look for every item with this SkyBlock ID.",
        "/@MODID@ replace sbid remove" to "Remove replacement + glint.",
        "/@MODID@ replace sbid list" to "List replacements.",
        "/@MODID@ replace uuid set <vanilla item>" to "Set vanilla look for only this item.",
        "/@MODID@ replace uuid remove" to "Remove this item's own replacement.",
        "/@MODID@ replace uuid list" to "List item replacements.",
        "/@MODID@ glint set <on|off|default>" to "Set replacement glint.",
        "/@MODID@ glint remove" to "Reset glint override.",
        "/@MODID@ glint list" to "List glint overrides.",
        "/@MODID@ armorcolor set <#RRGGBB>" to "Set the color of dyeable armor, e.g. #FF6600.",
        "/@MODID@ armorcolor remove" to "Restore the original armor color.",
        "/@MODID@ skull set player <name>" to "Give a head a player's skin.",
        "/@MODID@ skull set texture <value>" to "Give a head a skin from minecraft-heads.com.",
        "/@MODID@ skull remove" to "Restore the original head skin.",
        "/@MODID@ skull global set player <name>" to "Give every head with this SkyBlock ID a player's skin.",
        "/@MODID@ skull global set texture <value>" to "Give every head with this SkyBlock ID a skin from minecraft-heads.com.",
        "/@MODID@ skull global remove" to "Restore the original skin of every head with this SkyBlock ID.",
        "/@MODID@ export" to "Copy all replacements to clipboard.",
        "/@MODID@ import" to "Import all replacements from clipboard.",
    )

    fun printFirstUseMessage() {
        chat(buildString {
            appendLine("§fSkyBlock textures disabled automatically.")
            appendLine("Your own resource packs still work.")
            appendLine("Hover an inventory item and press §e${ItemController.keybind.translatedKeyMessage.string}§f to toggle its texture.")
            appendLine("Run §e/@MODID@§f to configure items.")
            appendLine("§e/@MODID@ help §f- All commands + usage.")
        }.trimEnd())
    }

    fun printHelp(): Int {
        chat(buildString {
            appendLine("§fCommands + usage")
            appendLine("Item changes affect the held SkyBlock item.")
            appendLine("§7<...> required; [...] optional.§f")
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
            then(TextColorsCommand.build())
            then(WhitelistCommand.build())
            then(ReplaceCommand.build())
            then(GlintCommand.build())
            then(ArmorColorCommand.build())
            then(SkullCommand.build())
            then(ImportCommand.build())
            then(ExportCommand.build())
        })
    }
}