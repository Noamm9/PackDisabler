package com.github.noamm9.packdisabler.commands.impl

import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.Utils.uuid
import com.github.noamm9.packdisabler.controller.ItemController
import com.github.noamm9.packdisabler.controller.UuidItemController
import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import net.fabricmc.fabric.api.client.command.v2.ClientCommands
import net.minecraft.client.Minecraft

object ArmorColorCommand {
    fun build() = ClientCommands.literal("armorcolor").apply {
        then(setCommand())
        then(removeCommand())
    }

    private fun setCommand() = ClientCommands.literal("set").then(
        ClientCommands.argument("Hex (RGB)", StringArgumentType.word()).executes { context ->
            val stack = Minecraft.getInstance().player?.mainHandItem
            val sbid = ItemController.id(stack)
            val target = stack?.uuid
            if (sbid == null || target == null) {
                chat("§cHeld item has no SkyBlock UUID!§r")
                return@executes Command.SINGLE_SUCCESS
            }

            UuidItemController.armorColorBlocker(sbid, stack)?.let {
                chat("§c$it!§r")
                return@executes Command.SINGLE_SUCCESS
            }

            val input = StringArgumentType.getString(context, "Hex (RGB)")
            val color = UuidItemController.parseColor(input) ?: run {
                chat("§cInvalid color: §e$input§c. Use a hex color like §e#FF6600§c.§r")
                return@executes Command.SINGLE_SUCCESS
            }

            UuidItemController.setArmorColor(target, sbid, color)
            chat("Armor color set to: §e#${"%06X".format(color)}§r.")
            Command.SINGLE_SUCCESS
        }
    )

    private fun removeCommand() = ClientCommands.literal("remove").executes { _ ->
        val target = Minecraft.getInstance().player?.mainHandItem?.uuid ?: run {
            chat("§cHeld item has no SkyBlock UUID!§r")
            return@executes Command.SINGLE_SUCCESS
        }

        UuidItemController.resetArmorColor(target)
        chat("Removed armor color override.")
        Command.SINGLE_SUCCESS
    }
}