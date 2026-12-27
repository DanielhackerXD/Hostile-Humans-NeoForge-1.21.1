package com.craftix.hostile_humans.mixin;

import com.craftix.hostile_humans.HumanUtil;
import com.craftix.hostile_humans.entity.entities.Human;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(value = WalkNodeEvaluator.class)
public abstract class WalkNodeMix extends NodeEvaluator {

    @Inject(method = "getPathTypeFromState", at = @At(value = "HEAD"), cancellable = true)
    private static void injected3(BlockGetter p_77644_, BlockPos p_77645_, CallbackInfoReturnable<PathType> cir) {
        BlockState blockstate = p_77644_.getBlockState(p_77645_);
        PathType type = blockstate.getBlockPathType(p_77644_, p_77645_, null);
        if (type != null) return;
        if (blockstate.getBlock() instanceof FenceGateBlock) {
            cir.setReturnValue(PathType.DOOR_IRON_CLOSED);
        }
    }

    // 1.20.1 converted door types one block at a time in evaluateBlockPathType, 1.21 does it while collecting them here
    @Inject(method = "getPathTypeWithinMobBB", at = @At(value = "RETURN"))
    public void injected(PathfindingContext context, int x, int y, int z, CallbackInfoReturnable<Set<PathType>> cir) {
        if (!(mob instanceof Human))
            return;
        Set<PathType> pathTypes = cir.getReturnValue();
        if (this.canOpenDoors() && this.canPassDoors() && pathTypes.remove(PathType.DOOR_IRON_CLOSED)) {
            pathTypes.add(PathType.WALKABLE_DOOR);
        }
    }

    @Inject(method = "getNeighbors", at = @At(value = "RETURN"), cancellable = true)
    public void injected2(Node[] p_77640_, Node p_77641_, CallbackInfoReturnable<Integer> cir) {
        if (!(mob instanceof Human))
            return;
        cir.setReturnValue(HumanUtil.createLadderNodeFor(cir.getReturnValue(), p_77640_, p_77641_, (p) -> getNode(p), this.currentContext.level(), this.mob));
    }
}
