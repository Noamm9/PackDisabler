package com.github.noamm9.packdisabler.mixin

import com.github.noamm9.packdisabler.HypixelPackLoader
import net.minecraft.client.Minecraft
import net.minecraft.server.packs.repository.Pack
import net.minecraft.server.packs.repository.RepositorySource
import org.spongepowered.asm.mixin.Mixin
import org.spongepowered.asm.mixin.injection.At
import org.spongepowered.asm.mixin.injection.ModifyArg
import java.util.function.*

@Mixin(Minecraft::class)
abstract class MixinMinecraft {
    @ModifyArg(
        method = ["<init>"],
        //~ if >=26.4 'at = At(' -> 'at = [At('
        at = [At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/packs/repository/PackRepository;<init>([Lnet/minecraft/server/packs/repository/RepositorySource;)V"
        //~ if >=26.4 '),' -> ')],'
        )],
        index = 0
    )
    private fun addHypixelPackSource(repositorySources: Array<RepositorySource>): Array<RepositorySource> {
        return repositorySources + object: RepositorySource {
            override fun loadPacks(onLoad: Consumer<Pack>) = onLoad.accept(HypixelPackLoader.INSTANCE.activePack)
        }
    }
}