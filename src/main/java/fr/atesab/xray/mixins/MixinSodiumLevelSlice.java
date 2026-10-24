package fr.atesab.xray.mixins;

import fr.atesab.xray.XrayMain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Disable the Sodium ambient occlusion while a block mode is enabled
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.LevelSlice")
public class MixinSodiumLevelSlice {
    @Inject(at = @At("HEAD"), method = "useAmbientOcclusion", cancellable = true, remap = false)
    private void useAmbientOcclusion(CallbackInfoReturnable<Boolean> ci) {
        if (XrayMain.getMod().getConfig().getSelectedBlockMode() != null) {
            ci.setReturnValue(false);
        }
    }
}
