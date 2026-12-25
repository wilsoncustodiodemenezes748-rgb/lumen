package dev.lumen.mixin;

import dev.lumen.Modules;
import dev.lumen.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Chams: tinge jogadores visíveis. Mantém o teste de profundidade, então não atravessa paredes. */
@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Redirect(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;III)V"))
    @SuppressWarnings("rawtypes")
    private void lumen$chams(EntityModel model, MatrixStack matrices, VertexConsumer buffer, int light, int overlay,
                             int color, LivingEntity entity, float yaw, float delta, MatrixStack ignored,
                             VertexConsumerProvider consumers, int entityLight) {
        if (Modules.on("chams") && entity instanceof PlayerEntity
                && (entity != MinecraftClient.getInstance().player || Modules.value("chams", "Em você") > 0.5)) {
            color = (color & 0xFF000000) | (Theme.color() & 0xFFFFFF);
            light = 0xF000F0;
        }
        model.render(matrices, buffer, light, overlay, color);
    }
}
