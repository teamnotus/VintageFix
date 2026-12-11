package org.embeddedt.vintagefix.ducks;

/**
 * Implemented by baked models that can compress their quad lists after they are fully built.
 */
public interface IMinimizableBakedModel {
    void vfix$minimizeQuadLists();
}
