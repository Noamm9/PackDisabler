package com.github.noamm9.packdisabler.mixin

import com.github.noamm9.packdisabler.controller.UuidItemController
import com.llamalad7.mixinextras.injector.wrapoperation.Operation
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
import net.minecraft.client.renderer.entity.LivingEntityRenderer
import net.minecraft.core.component.DataComponentType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ResolvableProfile
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At

@Mixin(LivingEntityRenderer::class)
abstract class MixinLivingEntityRenderer {
    @WrapOperation(
        method = ["extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V"],
        at = [At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"
        )]
    )
    private fun replaceWornHeadProfile(instance: ItemStack, dataComponentType: DataComponentType<*>, original: Operation<ResolvableProfile?>): Any? {
        return UuidItemController.customSkullProfile(instance) ?: original.call(instance, dataComponentType)
    }
}