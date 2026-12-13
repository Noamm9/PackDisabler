package com.github.noamm9.packdisabler.mixin

import com.github.noamm9.packdisabler.Utils.chat
import com.github.noamm9.packdisabler.Utils.rawNBT
import com.github.noamm9.packdisabler.controller.ItemController
import net.minecraft.client.Minecraft
//? if >=26.4
import net.minecraft.client.gui.components.inventory.SlotWidget
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.client.input.KeyEvent
import net.minecraft.world.inventory.Slot
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.Shadow
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.Inject
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable

@Mixin(AbstractContainerScreen::class)
abstract class MixinAbstractContainerScreen {
    //? if >=26.4 {
    @Shadow protected abstract fun getHoveredSlot(): SlotWidget?
    //?} else {
    /*@Shadow @JvmField protected var hoveredSlot: Slot? = null
    *///?}

    @Inject(method = ["keyPressed"], at = [At("HEAD")], cancellable = true)
    private fun onKeyPressed(event: KeyEvent, cir: CallbackInfoReturnable<Boolean>) {
        //~ if >=26.4 'hoveredSlot' -> 'getHoveredSlot()?.slot()'
        val stack = getHoveredSlot()?.slot()?.takeIf(Slot::hasItem)?.item ?: return
        when {
            ItemController.debugKeybind.matches(event) -> {
                Minecraft.getInstance().keyboardHandler.clipboard = stack.rawNBT
                chat("Copied raw item data to clipboard.")
            }
            ItemController.keybind.matches(event) -> ItemController.id(stack)?.let(ItemController::toggleWhitelist)
            else -> return
        }
        cir.returnValue = true
    }
}