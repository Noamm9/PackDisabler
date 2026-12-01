package com.github.noamm9.packdisabler

import com.github.noamm9.packdisabler.commands.ModCommands
import com.github.noamm9.packdisabler.config.Config
import com.github.noamm9.packdisabler.config.managers.WLM
import com.google.common.collect.ImmutableMultimap
import com.mojang.authlib.GameProfile
import com.mojang.authlib.properties.Property
import com.mojang.authlib.properties.PropertyMap
import dev.kikugie.fletching_table.annotation.fabric.Entrypoint
import kotlinx.coroutines.*
import kotlinx.serialization.json.*
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.Identifier
import net.minecraft.world.item.component.ResolvableProfile
import org.slf4j.LoggerFactory
import java.util.*
import kotlin.io.encoding.Base64

@Entrypoint(Entrypoint.CLIENT)
class PackDisabler: ClientModInitializer {
    companion object {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob() + CoroutineName("PackDisabler"))
        val logger = LoggerFactory.getLogger(PackDisabler::class.java)
        var idToLocation = HashMap<String, Identifier>()
        val idToSkullProfile = HashMap<String, ResolvableProfile>()
        val vanillaItemModels by lazy(LazyThreadSafetyMode.NONE) {
            buildMap {
                BuiltInRegistries.ITEM.forEach { item ->
                    val id = BuiltInRegistries.ITEM.getKey(item).toString()
                    if (! id.startsWith("minecraft:")) return@forEach
                    item.components()[DataComponents.ITEM_MODEL]?.let { put(id, it) }
                }
            }
        }

        private val customSkullProfiles = HashMap<String, ResolvableProfile>()
        fun customSkullProfile(hash: String) = customSkullProfiles.getOrPut(hash) {
            createProfile(hash, Base64.encode("""{"textures":{"SKIN":{"url":"http://textures.minecraft.net/texture/$hash"}}}""".toByteArray()))
        }

        private fun createProfile(sbid: String, texture: String): ResolvableProfile {
            val properties = PropertyMap(ImmutableMultimap.of("textures", Property("textures", texture)))
            val profile = GameProfile(UUID.nameUUIDFromBytes("@MODID@:$sbid".toByteArray()), PackDisabler::class.simpleName, properties)
            return ResolvableProfile.createResolved(profile)
        }
    }

    override fun onInitializeClient() {
        KeyMappingHelper.registerKeyMapping(WLM.keybind)
        KeyMappingHelper.registerKeyMapping(WLM.debugKeybind)

        ClientCommandRegistrationCallback.EVENT.register { dispatcher, _ ->
            ModCommands.register(dispatcher)
        }

        ClientPlayConnectionEvents.JOIN.register { _, _, _ ->
            if (Config.firstInstall) return@register
            ModCommands.printFirstUseMessage()
            Config.firstInstall = true
        }

        scope.launch {
            val raw = this::class.java.getResourceAsStream("/skyblock-items.json")?.reader()?.readText() ?: error("missing skyblock-items.json")

            for ((sbid, element) in Json.parseToJsonElement(raw).jsonObject) {
                val item = element.jsonObject
                val model = item["model"]?.jsonPrimitive?.content ?: continue
                val texture = item["texture"]?.jsonPrimitive?.content

                idToLocation[sbid] = Identifier.parse(model)
                if (! texture.isNullOrEmpty()) idToSkullProfile[sbid] = createProfile(sbid, texture)
            }

            logger.info("Finished loading ${idToLocation.size} items")
        }
    }
}