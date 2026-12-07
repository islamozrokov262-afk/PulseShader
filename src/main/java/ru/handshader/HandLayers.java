package ru.handshader;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.Identifier;
import ru.handshader.mixin.RenderLayerAccessor;

public final class HandLayers {
    private static final VertexFormat FORMAT = VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL;
    public static final RenderPipeline AURORA_PIPE = RenderPipeline.builder()
        .withLocation(Identifier.of("handshader", "pipeline/hand_aurora"))
        .withVertexShader(Identifier.of("handshader", "core/hand_silhouette"))
        .withFragmentShader(Identifier.of("handshader", "core/hand_silhouette_aurora"))
        .withVertexFormat(FORMAT, VertexFormat.DrawMode.QUADS)
        .withCull(false)
        .withBlend(BlendFunction.TRANSLUCENT)
        .withDepthWrite(false)
        .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
        .withSampler("Sampler0")
        .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
        .withUniform("Projection", UniformType.UNIFORM_BUFFER)
        .build();

    public static final RenderLayer BLOCKS = RenderLayerAccessor.invokeOf("handshader:aurora_blocks", RenderSetup.builder(AURORA_PIPE).texture("Sampler0", SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE).translucent().expectedBufferSize(1536).build());
    public static final RenderLayer ITEMS = RenderLayerAccessor.invokeOf("handshader:aurora_items", RenderSetup.builder(AURORA_PIPE).texture("Sampler0", SpriteAtlasTexture.ITEMS_ATLAS_TEXTURE).translucent().expectedBufferSize(1536).build());

    public static RenderLayer get(Identifier tex) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE.equals(tex) ? BLOCKS : ITEMS;
    }
    private HandLayers() {}
}
