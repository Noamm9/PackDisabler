package com.github.noamm9.packdisabler

import com.github.noamm9.packdisabler.mixin.ICustomData
import com.google.common.collect.ImmutableMultimap
import com.google.gson.GsonBuilder
import com.google.gson.JsonElement
import com.mojang.authlib.GameProfile
import com.mojang.authlib.properties.Property
import com.mojang.authlib.properties.PropertyMap
import com.mojang.serialization.JsonOps
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.component.DataComponentPatch
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.RegistryOps
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.component.ResolvableProfile
import java.util.*
import kotlin.jvm.optionals.getOrNull

object Utils {
    private val gson = GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create()

    @Suppress("KotlinConstantConditions")
    val ItemStack.customData get() = (getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY) as ICustomData).tag
    val ItemStack.skyblockId get() = skyblockId(customData)
    val ItemStack.skyblockSkinId get() = normalizedId(customData, "skin")
    val ItemStack.uuid get() = customData.getString("uuid").getOrNull()

    val skyblockId = fun(tag: CompoundTag) = normalizedId(tag, "id")
    private val normalizedId = fun(tag: CompoundTag, key: String) = tag.getString(key).getOrNull()?.replace(":", "-")

    val chat = fun(msg: String) {
        val component = prefix.copy().append(Component.literal(" $msg"))
        val mc = Minecraft.getInstance()

        //~ if >=26.2 '.gui.chat' -> '.gui.hud.chat'
        mc.gui.hud.chat.addClientSystemMessage(component)
    }

    val setScreen = fun(screen: Screen?) {
        val mc = Minecraft.getInstance()

        //~ if >=26.2 'mc.setScreen' -> 'mc.gui.setScreen'
        mc.gui.setScreen(screen)
    }

    val skyblockStack = fun(sbid: String, uuid: String?): ItemStack {
        val model = PackDisabler.idToLocation[sbid]
        val item = model?.let(BuiltInRegistries.ITEM::getOptional)?.getOrNull() ?: Items.PAPER

        return ItemStack(item).apply {
            (PackDisabler.idToHypixelModel[sbid] ?: model)?.let { set(DataComponents.ITEM_MODEL, it) }
            PackDisabler.idToSkullProfile[sbid]?.let { set(DataComponents.PROFILE, it) }
            set(DataComponents.CUSTOM_DATA, CustomData.of(CompoundTag().apply {
                putString("id", sbid)
                uuid?.let { putString("uuid", it) }
            }))
        }
    }

    //@formatter:off
    val ItemStack.rawNBT: String get() {
        if (isEmpty) return "{}"
        val ops = RegistryOps.create<JsonElement>(JsonOps.INSTANCE, Minecraft.getInstance().connection?.registryAccess() !!)
        val jsonElement = DataComponentPatch.CODEC.encodeStart(ops, componentsPatch).result().get()
        return gson.toJson(jsonElement)
    }

    val createProfile = fun(sbid: String, texture: String) = run {
        val properties = PropertyMap(ImmutableMultimap.of("textures", Property("textures", texture)))
        val profile = GameProfile(UUID.nameUUIDFromBytes("@MODID@:$sbid".toByteArray()), PackDisabler::class.simpleName, properties)
        ResolvableProfile.createResolved(profile)
    }

    private val prefix = Component.empty().apply {
        append(Component.literal("[").withColor(0x4498DB))
        append(Component.literal("P").withColor(0x5091D6))
        append(Component.literal("a").withColor(0x5D8AD0))
        append(Component.literal("c").withColor(0x6982CB))
        append(Component.literal("k").withColor(0x757BC6))
        append(Component.literal("D").withColor(0x8274C0))
        append(Component.literal("i").withColor(0x8E6DBB))
        append(Component.literal("s").withColor(0x9A65B6))
        append(Component.literal("a").withColor(0xA65EB1))
        append(Component.literal("b").withColor(0xB357AB))
        append(Component.literal("l").withColor(0xBF50A6))
        append(Component.literal("e").withColor(0xCB48A1))
        append(Component.literal("r").withColor(0xD8419B))
        append(Component.literal("]").withColor(0xE43A96))
    }
}