package org.embeddedt.vintagefix.core;

import com.llamalad7.mixinextras.MixinExtrasBootstrap;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Bootstraps the shaded (relocated) MixinExtras copy.
 *
 * <p>Do not skip this when the platform already provides MixinExtras. That was tried in #183 and reverted:
 * the platform copy only understands its own {@code com.llamalad7.mixinextras} package, so VintageFix's
 * {@code org.embeddedt.vintagefix.mixinextras} sugar annotations would not be processed and the mixins using
 * them would silently stop working. The "bootstrapped too late" warnings are the accepted cost.
 */
public class MixinExtrasBootstrapPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String s) {
        MixinExtrasBootstrap.init();
    }

    @Override
    public String getRefMapperConfig() {
        return "";
    }

    @Override
    public boolean shouldApplyMixin(String s, String s1) {
        return false;
    }

    @Override
    public void acceptTargets(Set<String> set, Set<String> set1) {

    }

    @Override
    public List<String> getMixins() {
        return Collections.emptyList();
    }

    @Override
    public void preApply(String s, ClassNode classNode, String s1, IMixinInfo iMixinInfo) {

    }

    @Override
    public void postApply(String s, ClassNode classNode, String s1, IMixinInfo iMixinInfo) {

    }
}
