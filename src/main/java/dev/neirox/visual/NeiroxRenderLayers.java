package dev.neirox.visual;

import dev.neirox.visual.mixin.RenderPhaseAccessor;
import net.minecraft.client.render.RenderLayer;

public final class NeiroxRenderLayers {
    public static final RenderLayer THROUGH_WALL_LINES = RenderLayer.of(
        "neirox_through_wall_lines",
        RenderLayer.getLines().getVertexFormat(),
        RenderLayer.getLines().getDrawMode(),
        256,
        RenderLayer.MultiPhaseParameters.builder()
            .depthTest(RenderPhaseAccessor.neirox$getAlwaysDepthTest())
            .build(false)
    );

    private NeiroxRenderLayers() {}
}
