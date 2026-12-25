package dev.lumen;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

/** Passo de pós-processamento: poças com reflexo, chuva e desfoque de distância. */
public final class PostFx {
    private static ShaderProgram program;
    private static Framebuffer copy;
    private static float exposure;

    public static void register() {
        CoreShaderRegistrationCallback.EVENT.register(context -> context.register(
                Identifier.of("lumen", "lumen_post"), VertexFormats.POSITION, loaded -> program = loaded));
    }

    private static void set(String name, float value) {
        GlUniform u = program.getUniform(name);
        if (u != null) u.set(value);
    }

    private static void setMatrix(String name, Matrix4f value) {
        GlUniform u = program.getUniform(name);
        if (u != null) u.set(value);
    }

    public static void render(WorldRenderContext context) {
        boolean puddles = Modules.on("puddles"), rain = Modules.on("rain"), blur = Modules.on("fogblur");
        MinecraftClient mc = MinecraftClient.getInstance();
        if (program == null || mc.player == null || !(puddles || rain || blur)) return;

        Framebuffer main = mc.getFramebuffer();
        int w = main.textureWidth, h = main.textureHeight;
        if (copy == null) {
            copy = new SimpleFramebuffer(w, h, true, MinecraftClient.IS_SYSTEM_MAC);
        } else if (copy.textureWidth != w || copy.textureHeight != h) {
            copy.resize(w, h, MinecraftClient.IS_SYSTEM_MAC);
        }
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.fbo);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, copy.fbo);
        GL30.glBlitFramebuffer(0, 0, w, h, 0, 0, w, h,
                GL30.GL_COLOR_BUFFER_BIT | GL30.GL_DEPTH_BUFFER_BIT, GL30.GL_NEAREST);
        main.beginWrite(false);

        Matrix4f viewProj = new Matrix4f(context.projectionMatrix()).mul(context.positionMatrix());
        setMatrix("ViewProj", viewProj);
        setMatrix("InvViewProj", new Matrix4f(viewProj).invert());
        Vec3d cam = context.camera().getPos();
        GlUniform pos = program.getUniform("CamPos");
        // Módulo 256 para não perder precisão longe do centro do mundo.
        if (pos != null) pos.set((float) (cam.x % 256), (float) cam.y, (float) (cam.z % 256));

        // A chuva some aos poucos quando você está debaixo de um teto.
        float target = mc.world.isSkyVisible(mc.player.getBlockPos().up()) ? 1f : 0f;
        exposure += (target - exposure) * 0.05f;

        set("Time", (System.currentTimeMillis() % 3_600_000L) / 1000f);
        set("Puddles", puddles ? (float) Modules.value("puddles", "Quantidade") : 0f);
        set("Reflect", puddles ? (float) Modules.value("puddles", "Reflexo") : 0f);
        set("Rain", rain ? (float) Modules.value("rain", "Força") * exposure : 0f);
        set("Blur", blur ? (float) Modules.value("fogblur", "Força") : 0f);
        set("BlurStart", blur ? (float) Modules.value("fogblur", "Distância") : 64f);

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
        RenderSystem.setShaderTexture(0, copy.getColorAttachment());
        RenderSystem.setShaderTexture(1, copy.getDepthAttachment());
        RenderSystem.setShader(() -> program);
        BufferBuilder quad = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION);
        quad.vertex(-1, -1, 0);
        quad.vertex(1, -1, 0);
        quad.vertex(1, 1, 0);
        quad.vertex(-1, 1, 0);
        BufferRenderer.drawWithGlobalProgram(quad.end());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }
}
