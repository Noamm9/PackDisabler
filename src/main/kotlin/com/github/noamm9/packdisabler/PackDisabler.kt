package com.github.noamm9.packdisabler

import com.github.noamm9.packdisabler.Utils.createProfile
import com.github.noamm9.packdisabler.commands.ModCommands
import com.github.noamm9.packdisabler.config.Config
import com.github.noamm9.packdisabler.controller.ItemController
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

@Entrypoint(Entrypoint.CLIENT)
class PackDisabler: ClientModInitializer {
    companion object {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob() + CoroutineName("PackDisabler"))
        val logger = LoggerFactory.getLogger(PackDisabler::class.java)

        val idToSkullProfile = HashMap<String, ResolvableProfile>()
        val idToHypixelModel = HashMap<String, Identifier>()
        var idToLocation = HashMap<String, Identifier>()

        val vanillaItemModels by lazy {
            buildMap {
                BuiltInRegistries.ITEM.forEach { item ->
                    val id = BuiltInRegistries.ITEM.getKey(item).toString()
                    if (! id.startsWith("minecraft:")) return@forEach
                    item.components()[DataComponents.ITEM_MODEL]?.let { put(id, it) }
                }
            }
        }
    }

    override fun onInitializeClient() {
        KeyMappingHelper.registerKeyMapping(ItemController.keybind)
        KeyMappingHelper.registerKeyMapping(ItemController.debugKeybind)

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
                val hypixelModel = item["hypixelModel"]?.jsonPrimitive?.content

                idToLocation[sbid] = Identifier.parse(model)
                if (! texture.isNullOrEmpty()) idToSkullProfile[sbid] = createProfile(sbid, texture)
                if (! hypixelModel.isNullOrEmpty()) idToHypixelModel[sbid] = Identifier.parse(hypixelModel)
            }

            logger.info("Finished loading ${idToLocation.size} items")
        }
    }
}