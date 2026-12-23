package com.github.noamm9.packdisabler.config

import com.github.noamm9.packdisabler.config.impl.*
import net.fabricmc.loader.api.FabricLoader
import java.io.File
import java.util.*

// this was fun to make ngl, It's nice to use something else then json
object Config {
    private val configDir = FabricLoader.getInstance().configDir.resolve("@MODID@").toFile()
    private val configFile = configDir.resolve("@MODID@.properties")
    private val config = Properties().apply {
        configFile.takeIf(File::exists)?.reader()?.use(::load) ?: run {
            configDir.mkdirs()
            configFile.createNewFile()
        }
    }

    var firstInstall by BooleanSetting("firstInstall")
    var newTextColors by BooleanSetting("newTextColors")
    val whitelist by ListSetting("whitelist")
    val replacements by MapSetting("replacements")
    val uuidReplacements by MapSetting("uuidReplacements")
    val replacementGlints by MapSetting("replacementGlints")
    val armorColors by MapSetting("armorColors")
    val skullTextures by MapSetting("skullTextures")
    val globalSkullTextures by MapSetting("globalSkullTextures")
    val uuidItems by MapSetting("uuidItems")

    fun get(key: String): String? = config.getProperty(key)
    fun set(key: String, value: String) = config.setProperty(key, value).let { save() }
    private fun save() = configFile.outputStream().use { config.store(it, "PackDisabler config") }
}