package fr.atesab.xray.mixins;

import fr.atesab.xray.XrayMain;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache")
public class MixinBlockOcclusionCache {
    @Inject(at = @At("HEAD"), method = "shouldDrawSide", cancellable = true, remap = false, require = 0)
    private void shouldDrawSide(BlockState selfBlockstate, BlockGetter view, BlockPos selfPos, Direction facing,
                                CallbackInfoReturnable<Boolean> ci) {
        BlockState adjacentState = view.getBlockState(selfPos.relative(facing));
        XrayMain.getMod().shouldSideBeRendered(selfBlockstate, adjacentState, ci);
    }
}
