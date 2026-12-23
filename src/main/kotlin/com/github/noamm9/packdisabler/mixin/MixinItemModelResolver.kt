package com.github.noamm9.packdisabler.mixin

import com.github.noamm9.packdisabler.*
import com.github.noamm9.packdisabler.Utils.customData
import com.github.noamm9.packdisabler.Utils.skyblockId
import com.github.noamm9.packdisabler.config.Config
import com.github.noamm9.packdisabler.controller.ItemController
import com.github.noamm9.packdisabler.controller.UuidItemController
import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
import net.minecraft.client.renderer.item.ItemModelResolver
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.resources.Identifier
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.ModifyVariable

@Mixin(ItemModelResolver::class)
abstract class MixinItemModelResolver {
    private val `packdisabler$arrow` by lazy(LazyThreadSafetyMode.NONE) { Items.ARROW.components()[DataComponents.ITEM_MODEL] }

    //~ if >=26.4 'at = At("HEAD")' -> 'at = [At("HEAD")]'
    @ModifyVariable(method = ["appendItemLayers"], at = [At("HEAD")], argsOnly = true)
    private fun applyReplacementGlint(item: ItemStack): ItemStack {
        val state = Config.replacementGlints[ItemController.id(item)] ?: return item

        return item.copy().apply { set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, state == "on") }
    }

    @WrapOperation(
        method = ["appendItemLayers"],
        at = [At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"
        )]
    )
    private fun appendItemLayerHook(instance: ItemStack, dataComponentType: DataComponentType<*>, original: Operation<Identifier?>): Any? {
        val currentModel = original.call(instance, dataComponentType) ?: return null
        val id = ItemController.id(instance)

        UuidItemController.replacement(instance)?.let(PackDisabler.vanillaItemModels::get)?.let { return it }
        if (currentModel.namespace != HypixelPackLoader.packId) return currentModel
        if (id in Config.whitelist) return currentModel

        val customData = instance.customData
        val skyblockID = skyblockId(customData)

        val oldModel = when {
            skyblockID != null -> PackDisabler.idToLocation[skyblockID]
            customData.contains("quiver_arrow") -> `packdisabler$arrow`
            else -> null
        } ?: return currentModel

        return skyblockID?.let { DynamicItemModels.resolve(it, instance, customData, currentModel, oldModel) } ?: oldModel
    }
}