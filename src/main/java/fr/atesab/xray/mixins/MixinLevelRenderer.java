package fr.atesab.xray.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import fr.atesab.xray.XrayMain;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.renderer.LevelRenderer;

/**
 * Disable the ambient occlusion of the compiled chunk sections while a block mode is enabled
 */
@Mixin(value = LevelRenderer.class)
public class MixinLevelRenderer {
	@Unique
	private static final OptionInstance<Boolean> XRAY_NO_AMBIENT_OCCLUSION = OptionInstance.createBoolean("options.ao", false);

	@Redirect(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;ambientOcclusion()Lnet/minecraft/client/OptionInstance;"), method = "invalidateCompiledGeometry")
	private OptionInstance<Boolean> ambientOcclusion(Options options) {
		if (XrayMain.getMod().getConfig().getSelectedBlockMode() != null) {
			return XRAY_NO_AMBIENT_OCCLUSION;
		}
		return options.ambientOcclusion();
	}
}
