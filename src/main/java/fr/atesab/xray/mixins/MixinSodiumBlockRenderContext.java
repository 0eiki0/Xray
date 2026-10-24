package fr.atesab.xray.mixins;

import fr.atesab.xray.XrayMain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sodium side culling, Sodium doesn't use {@link net.minecraft.world.level.block.Block#shouldRenderFace}
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.model.AbstractBlockRenderContext")
public class MixinSodiumBlockRenderContext {
    @Shadow(remap = false)
    protected BlockAndTintGetter level;
    @Shadow(remap = false)
    protected BlockState state;
    @Shadow(remap = false)
    protected BlockPos pos;

    @Inject(at = @At("HEAD"), method = "shouldDrawSide", cancellable = true, remap = false)
    private void shouldDrawSide(Direction facing, CallbackInfoReturnable<Boolean> ci) {
        BlockState adjacentState = level.getBlockState(pos.relative(facing));
        XrayMain.getMod().shouldSideBeRendered(state, adjacentState, ci);
    }
}
