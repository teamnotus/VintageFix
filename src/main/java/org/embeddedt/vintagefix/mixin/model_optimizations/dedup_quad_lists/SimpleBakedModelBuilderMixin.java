package org.embeddedt.vintagefix.mixin.model_optimizations.dedup_quad_lists;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.SimpleBakedModel;
import org.embeddedt.vintagefix.annotation.ClientOnlyMixin;
import org.embeddedt.vintagefix.ducks.IMinimizableBakedModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimpleBakedModel.Builder.class)
@ClientOnlyMixin
public class SimpleBakedModelBuilderMixin {
    /**
     * Compress the quad lists once the builder is done with them. This is deliberately not done in the
     * {@link SimpleBakedModel} constructor, since some mods construct a model and then keep adding quads to the
     * lists they passed in.
     */
    @Inject(method = "makeBakedModel", at = @At("RETURN"))
    private void minimizeQuadLists(CallbackInfoReturnable<IBakedModel> cir) {
        IBakedModel built = cir.getReturnValue();
        if (built instanceof IMinimizableBakedModel) {
            ((IMinimizableBakedModel) built).vfix$minimizeQuadLists();
        }
    }
}
