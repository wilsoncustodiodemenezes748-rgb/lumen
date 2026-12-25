package dev.lumen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Modelos 3D feitos de caixas, presos ao seu personagem. */
final class Models {
    /** Sistema de coordenadas local: x = direita, y = cima, z = frente. */
    private record Basis(Vec3d origin, Vec3d right, Vec3d up, Vec3d forward) {
        Vec3d at(double x, double y, double z) {
            return origin.add(right.multiply(x)).add(up.multiply(y)).add(forward.multiply(z));
        }
    }

    private static Basis basis(Vec3d origin, double yawDeg, double pitchDeg) {
        double yaw = Math.toRadians(yawDeg), pitch = Math.toRadians(pitchDeg);
        Vec3d flat = new Vec3d(-Math.sin(yaw), 0, Math.cos(yaw));
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        Vec3d forward = flat.multiply(Math.cos(pitch)).add(0, -Math.sin(pitch), 0);
        Vec3d up = flat.multiply(Math.sin(pitch)).add(0, Math.cos(pitch), 0);
        return new Basis(origin, right, up, forward);
    }

    private static int shade(int color, double f) {
        int r = (int) ((color >> 16 & 255) * f), g = (int) ((color >> 8 & 255) * f), b = (int) ((color & 255) * f);
        return (color & 0xFF000000) | r << 16 | g << 8 | b;
    }

    /** Caixa com centro (x,y,z) e tamanho (w,h,d), com sombra por face. */
    private static void box(Basis s, double x, double y, double z, double w, double h, double d, int color) {
        Vec3d[] v = new Vec3d[8];
        for (int i = 0; i < 8; i++) {
            v[i] = s.at(x + ((i & 1) == 0 ? -w : w) / 2, y + ((i & 2) == 0 ? -h : h) / 2, z + ((i & 4) == 0 ? -d : d) / 2);
        }
        WorldFx.quad(v[2], v[3], v[7], v[6], color);
        WorldFx.quad(v[0], v[1], v[5], v[4], shade(color, 0.45));
        WorldFx.quad(v[4], v[5], v[7], v[6], shade(color, 0.85));
        WorldFx.quad(v[0], v[1], v[3], v[2], shade(color, 0.75));
        WorldFx.quad(v[1], v[5], v[7], v[3], shade(color, 0.6));
        WorldFx.quad(v[0], v[4], v[6], v[2], shade(color, 0.6));
    }

    static void render(MinecraftClient mc, Vec3d base, float delta, double time) {
        ClientPlayerEntity p = mc.player;
        int color = Theme.color();
        float bodyYaw = MathHelper.lerpAngleDegrees(delta, p.prevBodyYaw, p.bodyYaw);
        float headYaw = MathHelper.lerpAngleDegrees(delta, p.prevHeadYaw, p.headYaw);
        double crouch = p.isSneaking() ? 0.3 : 0;

        // Cabeça: origem no pescoço, acompanha o olhar. O topo fica em y = 0.5.
        Basis head = basis(base.add(0, 1.4 - crouch, 0), headYaw, p.getPitch(delta));
        Basis body = basis(base.add(0, 0.7 - crouch * 0.5, 0), bodyYaw, p.isSneaking() ? 25 : 0);

        if (Modules.on("crown")) {
            for (int side = -1; side <= 1; side += 2) {
                box(head, side * 0.24, 0.55, 0, 0.05, 0.09, 0.53, color);
                box(head, 0, 0.55, side * 0.24, 0.43, 0.09, 0.05, color);
            }
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    if (x != 0 || z != 0) box(head, x * 0.24, 0.65, z * 0.24, 0.05, 0.11, 0.05, color);
                }
            }
        }
        if (Modules.on("ears")) {
            for (int side = -1; side <= 1; side += 2) {
                box(head, side * 0.17, 0.56, 0, 0.15, 0.11, 0.07, color);
                box(head, side * 0.19, 0.65, 0, 0.08, 0.08, 0.07, color);
                box(head, side * 0.17, 0.55, 0.04, 0.07, 0.07, 0.02, 0xFFFFA8C0);
            }
        }
        if (Modules.on("horns")) {
            for (int side = -1; side <= 1; side += 2) {
                box(head, side * 0.2, 0.55, 0.14, 0.1, 0.12, 0.1, color);
                box(head, side * 0.25, 0.65, 0.14, 0.07, 0.11, 0.07, shade(color, 0.8));
                box(head, side * 0.27, 0.75, 0.14, 0.04, 0.1, 0.04, shade(color, 0.6));
            }
        }
        if (Modules.on("backpack")) {
            box(body, 0, 0.42, -0.26, 0.42, 0.5, 0.2, color);
            box(body, 0, 0.3, -0.39, 0.3, 0.2, 0.07, shade(color, 0.65));
        }
        if (Modules.on("sword")) {
            double z = Modules.on("backpack") ? -0.45 : -0.18;
            // Lâmina na diagonal, montada em pequenos cubos.
            for (int i = 0; i < 18; i++) {
                double t = i * 0.055;
                box(body, -0.35 + t * 0.7, -0.05 + t * 0.75, z, 0.08, 0.08, 0.04, i < 4 ? 0xFF6B4A2B : color);
            }
            box(body, -0.21, 0.1, z, 0.2, 0.05, 0.06, 0xFFE0B84C);
        }
        if (Modules.on("tail")) {
            for (int i = 0; i < 9; i++) {
                double sway = Math.sin(time * 2.5 - i * 0.45) * i * 0.022;
                double size = 0.11 - i * 0.007;
                box(body, sway, 0.05 - i * 0.04 + i * i * 0.008, -0.17 - i * 0.085, size, size, 0.1, color);
            }
        }
        if (Modules.on("pet")) {
            Basis pet = basis(base, bodyYaw, 0);
            Vec3d at = pet.at(0.85, 1.55 + Math.sin(time * 2) * 0.1, -0.2);
            Basis b = basis(at, headYaw, 0);
            box(b, 0, 0, 0, 0.3, 0.28, 0.3, color);
            for (int side = -1; side <= 1; side += 2) {
                box(b, side * 0.07, 0.03, 0.155, 0.05, 0.07, 0.01, 0xFF101014);
                box(b, side * 0.2, Math.sin(time * 12) * 0.05, -0.02, 0.1, 0.03, 0.16, 0xFFF2F2F5);
                box(b, side * 0.09, 0.18, 0, 0.07, 0.08, 0.07, shade(color, 0.8));
            }
        }
    }
}
