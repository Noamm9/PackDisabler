package com.github.noamm9.packdisabler.controller

import com.github.noamm9.packdisabler.HypixelPackLoader
import com.github.noamm9.packdisabler.PackDisabler
import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.config.Config
import com.google.gson.Gson
import com.google.gson.JsonParser
import net.minecraft.client.Minecraft
import java.io.ByteArrayOutputStream
import java.util.zip.*
import kotlin.io.encoding.Base64

object PackController {
    private val gson = Gson()

    fun reload() {
        chat("§7Reloading the Hypixel texture pack...§r")
        HypixelPackLoader.INSTANCE.reload(null) { success ->
            chat(if (success) "§aHypixel texture pack reloaded.§r" else "§cFailed to reload the Hypixel texture pack. Check the log for details.§r")
        }
    }

    fun setTextColors(enabled: Boolean) {
        Config.newTextColors = enabled
        Minecraft.getInstance().reloadResourcePacks()
    }

    fun export() {
        Minecraft.getInstance().keyboardHandler.clipboard = encode(Config.replacements)
        chat("§aCopied ${Config.replacements.size} visual replacement(s) to the clipboard.§r")
    }

    fun import() {
        val replacements = decode(Minecraft.getInstance().keyboardHandler.clipboard.trim())
        if (replacements == null || replacements.any { (sbid, model) -> sbid !in PackDisabler.idToLocation || model !in PackDisabler.vanillaItemModels }) {
            return chat("§cFailed to import visual replacements. Is the clipboard data valid?§r")
        }

        Config.replacements.clear()
        Config.replacements.putAll(replacements)
        Config.replacementGlints.keys.filter { it !in replacements.keys }.forEach { Config.replacementGlints.remove(it) }
        chat("§aImported ${replacements.size} visual replacement(s) from the clipboard.§r")
    }

    private fun encode(replacements: Map<String, String>) = Base64.encode(compress(gson.toJson(replacements)))

    private fun decode(input: String): Map<String, String>? = runCatching {
        val json = if (input.startsWith("{")) input else decompress(Base64.decode(input))
        JsonParser.parseString(json).asJsonObject.entrySet().associate { (target, replacement) ->
            target to replacement.asString
        }
    }.getOrNull()

    private fun compress(input: String) = ByteArrayOutputStream().use { output -> GZIPOutputStream(output).use { it.write(input.toByteArray()) }.let { output.toByteArray() } }
    private fun decompress(input: ByteArray) = GZIPInputStream(input.inputStream()).use { gzip -> gzip.bufferedReader().use { it.readText() } }
}