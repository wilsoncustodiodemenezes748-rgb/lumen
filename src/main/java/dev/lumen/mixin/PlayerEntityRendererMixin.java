package dev.lumen.mixin;

import dev.lumen.Modules;
import dev.lumen.Theme;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Mãos de vidro: braço em primeira pessoa translúcido e tingido. */
@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {
    @Redirect(method = "renderArm", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/VertexConsumerProvider;getBuffer(Lnet/minecraft/client/render/RenderLayer;)Lnet/minecraft/client/render/VertexConsumer;"))
    private VertexConsumer lumen$layer(VertexConsumerProvider consumers, RenderLayer layer, MatrixStack matrices,
                                       VertexConsumerProvider ignored, int light, AbstractClientPlayerEntity player,
                                       ModelPart arm, ModelPart sleeve) {
        if (Modules.on("glasshands")) {
            return consumers.getBuffer(RenderLayer.getEntityTranslucent(player.getSkinTextures().texture()));
        }
        return consumers.getBuffer(layer);
    }

    @Redirect(method = "renderArm", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelPart;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;II)V"))
    private void lumen$glass(ModelPart part, MatrixStack matrices, VertexConsumer buffer, int light, int overlay) {
        if (Modules.on("glasshands")) {
            // Mistura o tema com branco para parecer vidro fosco.
            int c = Theme.color();
            int frosted = ((c & 0xFEFEFE) >> 1) + 0x7F7F7F;
            part.render(matrices, buffer, light, overlay, Theme.alpha(frosted, Modules.value("glasshands", "Opacidade")));
        } else {
            part.render(matrices, buffer, light, overlay);
        }
    }
}
