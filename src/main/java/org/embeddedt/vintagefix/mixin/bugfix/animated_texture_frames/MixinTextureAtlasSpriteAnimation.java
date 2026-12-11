package org.embeddedt.vintagefix.mixin.bugfix.animated_texture_frames;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import org.embeddedt.vintagefix.annotation.ClientOnlyMixin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(TextureAtlasSprite.class)
@ClientOnlyMixin
public class MixinTextureAtlasSpriteAnimation {
    @Shadow
    protected List<int[][]> framesTextureData;

    @Shadow
    private AnimationMetadataSection animationMetadata;

    @Shadow
    protected int frameCounter;

    @Unique
    private List<int[][]> vintagefix$preMipmapFrames;

    /* vanilla drops null frames here, shifting every index after a hole */
    @Inject(method = "generateMipmaps", at = @At("HEAD"))
    private void captureFrameList(int level, CallbackInfo ci) {
        this.vintagefix$preMipmapFrames = this.framesTextureData;
    }

    @Inject(method = "generateMipmaps", at = @At("RETURN"))
    private void restoreFrameAlignment(int level, CallbackInfo ci) {
        List<int[][]> original = this.vintagefix$preMipmapFrames;
        this.vintagefix$preMipmapFrames = null;
        if (original == null || original.size() == this.framesTextureData.size())
            return;
        List<int[][]> mipmapped = this.framesTextureData;
        if (mipmapped.isEmpty() || mipmapped.get(0) == null)
            return;
        /* only undo vanilla's null-frame compaction; if some other transformer changed the list size, leave it alone */
        int nonNullFrames = 0;
        for (int[][] frame : original) {
            if (frame != null)
                nonNullFrames++;
        }
        if (nonNullFrames != mipmapped.size())
            return;
        List<int[][]> fixed = new ArrayList<>(original.size());
        int cursor = 0;
        for (int i = 0; i < original.size(); i++) {
            if (original.get(i) != null && cursor < mipmapped.size())
                fixed.add(mipmapped.get(cursor++));
            else
                fixed.add(mipmapped.get(0)); // never referenced by metadata, only keeps indices aligned
        }
        this.framesTextureData = fixed;
    }

    /* vanilla only bounds-checks the second index, and never checks for null */
    @Inject(method = "updateAnimationInterpolated", at = @At("HEAD"), cancellable = true)
    private void guardInterpolation(CallbackInfo ci) {
        int size = this.framesTextureData.size();
        int i = this.animationMetadata.getFrameIndex(this.frameCounter);
        if (i < 0 || i >= size || this.framesTextureData.get(i) == null) {
            ci.cancel();
            return;
        }
        int frameCount = this.animationMetadata.getFrameCount();
        int j = frameCount == 0 ? size : frameCount;
        int k = this.animationMetadata.getFrameIndex((this.frameCounter + 1) % j);
        if (k < 0 || k >= size || this.framesTextureData.get(k) == null)
            ci.cancel();
    }
}
