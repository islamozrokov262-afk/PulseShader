package ru.handshader.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.handshader.HandLayers;
import ru.handshader.HandShaderMod;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("TAIL"))
    private void renderAurora(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, CallbackInfo ci) {
        if (!HandShaderMod.enabled || item.isEmpty()) return;
        
        ItemRenderState state = new ItemRenderState();
        ItemDisplayContext ctx = hand == Hand.MAIN_HAND ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        MinecraftClient.getInstance().getItemModelManager().clearAndUpdate(state, item, ctx, player.getEntityWorld(), player, player.getId() + ctx.ordinal());

        ItemRenderStateAccessor acc = (ItemRenderStateAccessor) state;
        ItemRenderState.LayerRenderState[] layers = acc.getLayers();
        boolean isLeft = ctx.isLeftHand();

        for (int i = 0; i < acc.getLayerCount(); i++) {
            ItemRenderState.LayerRenderState layer = layers[i];
            if (layer == null) continue;
            List<BakedQuad> quads = layer.getQuads();
            if (quads.isEmpty()) continue;

            Transformation tf = ((LayerRenderStateAccessor) layer).getTransform();
            Map<Identifier, List<BakedQuad>> map = new HashMap<>();
            for (BakedQuad q : quads) map.computeIfAbsent(q.sprite().getAtlasId(), k -> new ArrayList<>()).add(q);

            matrices.push();
            if (tf != null) tf.apply(isLeft, matrices.peek());
            
            for (Map.Entry<Identifier, List<BakedQuad>> entry : map.entrySet()) {
                RenderLayer rl = HandLayers.get(entry.getKey());
                if (rl != null) {
                    List<BakedQuad> list = entry.getValue();
                    queue.submitCustom(matrices, rl, (m, v) -> {
                        for (BakedQuad q : list) v.quad(m, q, 0.8f, 0.2f, 0.9f, 0.8f, 0, OverlayTexture.DEFAULT_UV);
                    });
                }
            }
            matrices.pop();
        }
    }
}
