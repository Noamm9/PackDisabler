package com.github.noamm9.packdisabler

import org.objectweb.asm.tree.ClassNode
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin
import org.spongepowered.asm.mixin.extensibility.IMixinInfo

class PackDisablerMixinPlugin: IMixinConfigPlugin {
    override fun acceptTargets(myTargets: Set<String>, otherTargets: Set<String>) {
        HypixelPackLoader.initialPack.start()
    }

    override fun postApply(targetClassName: String, targetClass: ClassNode, mixinClassName: String, mixinInfo: IMixinInfo) = Unit
    override fun preApply(targetClassName: String, targetClass: ClassNode, mixinClassName: String, mixinInfo: IMixinInfo) = Unit
    override fun shouldApplyMixin(targetClassName: String, mixinClassName: String) = true
    override fun getRefMapperConfig(): String? = null
    override fun onLoad(mixinPackage: String) = Unit
    override fun getMixins(): List<String>? = null
}