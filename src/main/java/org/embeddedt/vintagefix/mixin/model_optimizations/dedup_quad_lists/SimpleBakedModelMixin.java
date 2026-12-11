package org.embeddedt.vintagefix.mixin.model_optimizations.dedup_quad_lists;

import org.embeddedt.vintagefix.annotation.ClientOnlyMixin;
import org.embeddedt.vintagefix.ducks.IMinimizableBakedModel;
import org.embeddedt.vintagefix.impl.ModelSidesImpl;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.SimpleBakedModel;
import net.minecraft.util.EnumFacing;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
import java.util.Map;

@Mixin(SimpleBakedModel.class)
@ClientOnlyMixin
public class SimpleBakedModelMixin implements IMinimizableBakedModel {
    @Shadow
    @Final
    @Mutable
    protected Map<EnumFacing, List<BakedQuad>> faceQuads;

    @Shadow
    @Final
    @Mutable
    protected List<BakedQuad> generalQuads;

    /**
     * Must only be called once the model is fully built, since it snapshots the quad lists.
     */
    @Override
    public void vfix$minimizeQuadLists() {
        this.generalQuads = ModelSidesImpl.minimizeUnculled(this.generalQuads);
        this.faceQuads = ModelSidesImpl.minimizeCulled(this.faceQuads);
    }
}
