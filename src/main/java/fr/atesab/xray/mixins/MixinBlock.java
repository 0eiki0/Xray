package fr.atesab.xray.mixins;

import fr.atesab.xray.XrayMain;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Block.class)
public class MixinBlock {
	@Inject(at = @At("RETURN"), method = "shouldRenderFace(" + "Lnet/minecraft/world/level/block/state/BlockState;" + // state
			"Lnet/minecraft/world/level/block/state/BlockState;" + // adjacentState
			"Lnet/minecraft/core/Direction;" + // side (unused)
			")Z", // ci
			cancellable = true)
	private static void shouldDrawSide(BlockState state, BlockState adjacentState, Direction side,
			CallbackInfoReturnable<Boolean> ci) {
		XrayMain.getMod().shouldSideBeRendered(state, adjacentState, ci);
	}

	private MixinBlock() {
	}
}
