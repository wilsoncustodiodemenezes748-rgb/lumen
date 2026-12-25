package dev.lumen;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class WorldFx {
    private static final Random RNG = new Random();
    private static final List<Vec3d> FIREFLIES = new ArrayList<>();
    private record Wave(Vec3d pos, long start) {}
    private static final List<Wave> WAVES = new ArrayList<>();
    private static boolean wasOnGround = true;
    private static final List<BlockPos> CIRCUIT = new ArrayList<>();

    private static double spread(double r) { return (RNG.nextDouble() * 2 - 1) * r; }

    private static DustParticleEffect dust() {
        int c = Theme.color();
        return new DustParticleEffect(new Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f), 1f);
    }

    private static void ambient(World world, Vec3d p, String id, ParticleEffect type, double height, double vy) {
        if (!Modules.on(id)) return;
        for (int i = 0; i < (int) Modules.value(id, "Quantidade"); i++) {
            world.addParticle(type, p.x + spread(12), p.y + height + spread(2), p.z + spread(12), 0, vy, 0);
        }
    }

    public static void tick(MinecraftClient mc) {
        World world = mc.world;
        var player = mc.player;
        Vec3d p = player.getPos();

        ambient(world, p, "snow", ParticleTypes.SNOWFLAKE, 5, -0.08);
        ambient(world, p, "cherry", ParticleTypes.CHERRY_LEAVES, 6, 0);
        ambient(world, p, "sparkles", ParticleTypes.END_ROD, 2, 0.005);
        ambient(world, p, "portal", ParticleTypes.PORTAL, 1, 0);

        boolean moving = player.getVelocity().horizontalLengthSquared() > 0.001;
        if (moving && Modules.on("trail")) world.addParticle(dust(), p.x + spread(0.2), p.y + 0.15, p.z + spread(0.2), 0, 0, 0);
        if (moving && Modules.on("flames")) world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, p.x + spread(0.2), p.y + 0.1, p.z + spread(0.2), 0, 0.01, 0);
        if (player.age % 6 == 0 && Modules.on("hearts")) world.addParticle(ParticleTypes.HEART, p.x + spread(0.8), p.y + 2.1, p.z + spread(0.8), 0, 0.05, 0);
        if (player.age % 5 == 0 && Modules.on("notes")) world.addParticle(ParticleTypes.NOTE, p.x + spread(1), p.y + 1.8 + spread(0.4), p.z + spread(1), RNG.nextDouble(), 0, 0);

        if (!Modules.on("cyber")) {
            CIRCUIT.clear();
        } else if (player.age % 5 == 0) {
            findCircuit(world, player.getBlockPos(), (int) Modules.value("cyber", "Raio"));
        }

        boolean ground = player.isOnGround();
        if (Modules.on("shockwave") && wasOnGround && !ground && player.getVelocity().y > 0.1) {
            WAVES.add(new Wave(new Vec3d(p.x, Math.floor(player.prevY * 16) / 16 + 0.03, p.z), System.currentTimeMillis()));
        }
        wasOnGround = ground;

        if (!Modules.on("fireflies")) {
            FIREFLIES.clear();
            return;
        }
        int count = (int) Modules.value("fireflies", "Quantidade");
        double radius = Modules.value("fireflies", "Raio");
        FIREFLIES.removeIf(f -> f.squaredDistanceTo(p) > radius * radius * 2.5);
        while (FIREFLIES.size() < count) FIREFLIES.add(p.add(spread(radius), RNG.nextDouble() * 4, spread(radius)));
        while (FIREFLIES.size() > count) FIREFLIES.remove(0);
        for (int i = 0; i < FIREFLIES.size(); i++) {
            FIREFLIES.set(i, FIREFLIES.get(i).add(spread(0.08), spread(0.04), spread(0.08)));
        }
    }

    /** Blocos com topo livre onde o circuito é desenhado. */
    private static void findCircuit(World world, BlockPos center, int radius) {
        CIRCUIT.clear();
        for (BlockPos pos : BlockPos.iterate(center.add(-radius, -4, -radius), center.add(radius, 2, radius))) {
            if (Math.floorMod(pos.asLong() * 31 + pos.getX() * 7 + pos.getZ(), 3) != 0) continue;
            if (world.getBlockState(pos).isOpaqueFullCube(world, pos) && world.getBlockState(pos.up()).isAir()) {
                CIRCUIT.add(pos.toImmutable());
            }
        }
    }

    private static void circuit(double time, int color) {
        for (BlockPos pos : CIRCUIT) {
            int seed = Math.floorMod(pos.getX() * 734287 + pos.getZ() * 912271, 997);
            double y = pos.getY() + 1.01;
            double bend = 0.25 + (seed % 3) * 0.25;
            boolean alongX = seed % 2 == 0;
            Vec3d a = alongX ? new Vec3d(pos.getX(), y, pos.getZ() + 0.5) : new Vec3d(pos.getX() + 0.5, y, pos.getZ());
            Vec3d b = alongX ? new Vec3d(pos.getX() + bend, y, pos.getZ() + 0.5) : new Vec3d(pos.getX() + 0.5, y, pos.getZ() + bend);
            Vec3d c = alongX ? new Vec3d(pos.getX() + bend, y, pos.getZ() + (seed % 5 < 2 ? 0.1 : 0.9))
                    : new Vec3d(pos.getX() + (seed % 5 < 2 ? 0.1 : 0.9), y, pos.getZ() + bend);
            line(a, b, 0.025, Theme.alpha(color, 0.5));
            line(b, c, 0.025, Theme.alpha(color, 0.5));
            double t = (time * 0.8 + seed / 97.0) % 1;
            orb(t < 0.5 ? a.lerp(b, t * 2) : b.lerp(c, t * 2 - 1), 0.02, color);
        }
    }

    public static void hit(World world, Entity target) {
        if (!Modules.on("hitfx")) return;
        for (int i = 0; i < (int) Modules.value("hitfx", "Quantidade"); i++) {
            world.addParticle(i % 2 == 0 ? dust() : ParticleTypes.ENCHANTED_HIT,
                    target.getX() + spread(0.4), target.getBodyY(0.5) + spread(0.5), target.getZ() + spread(0.4),
                    spread(0.3), spread(0.3), spread(0.3));
        }
    }

    // ---------- desenho ----------

    private static VertexConsumer buffer;
    private static Matrix4f matrix;
    private static Vec3d cam;

    private static void vertex(Vec3d v, int color) {
        buffer.vertex(matrix, (float) (v.x - cam.x), (float) (v.y - cam.y), (float) (v.z - cam.z)).color(color);
    }

    static void quad(Vec3d a, Vec3d b, Vec3d c, Vec3d d, int color) {
        vertex(a, color);
        vertex(b, color);
        vertex(c, color);
        vertex(d, color);
    }

    /** Linha com espessura, sempre virada para a câmera. */
    private static void line(Vec3d a, Vec3d b, double width, int color) {
        Vec3d side = b.subtract(a).crossProduct(cam.subtract(a)).normalize().multiply(width / 2);
        quad(a.add(side), b.add(side), b.subtract(side), a.subtract(side), color);
    }

    private static void circle(Vec3d center, double radius, double width, int color) {
        for (int i = 0; i < 32; i++) {
            double a = i * Math.PI / 16, b = (i + 1) * Math.PI / 16;
            line(center.add(Math.cos(a) * radius, 0, Math.sin(a) * radius),
                    center.add(Math.cos(b) * radius, 0, Math.sin(b) * radius), width, color);
        }
    }

    private static void orb(Vec3d p, double size, int color) {
        line(p.add(0, -size, 0), p.add(0, size, 0), size * 2, color);
        line(p.add(0, -size * 2, 0), p.add(0, size * 2, 0), size * 4, Theme.alpha(color, 0.18));
    }

    public static void render(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || context.consumers() == null || context.matrixStack() == null) return;
        buffer = context.consumers().getBuffer(RenderLayer.getDebugQuads());
        matrix = context.matrixStack().peek().getPositionMatrix();
        cam = context.camera().getPos();
        float delta = context.tickCounter().getTickDelta(true);
        double time = System.currentTimeMillis() / 1000.0;
        int color = Theme.color();

        for (int i = 0; i < FIREFLIES.size(); i++) {
            orb(FIREFLIES.get(i), 0.025, Theme.alpha(color, 0.55 + 0.45 * Math.sin(time * 3 + i)));
        }

        long now = System.currentTimeMillis();
        WAVES.removeIf(wave -> now - wave.start() > 700);
        if (!WAVES.isEmpty()) {
            double max = Modules.value("shockwave", "Tamanho");
            for (Wave wave : WAVES) {
                double t = (now - wave.start()) / 700.0;
                circle(wave.pos(), 0.2 + max * t, 0.08, Theme.alpha(color, 1 - t));
            }
        }

        circuit(time, color);

        var player = mc.player;
        // Em primeira pessoa os cosméticos ficariam na frente dos olhos.
        if (!context.camera().isThirdPerson() || player.isInvisible()) return;

        Vec3d base = player.getLerpedPos(delta);
        double yaw = Math.toRadians(player.prevBodyYaw + (player.bodyYaw - player.prevBodyYaw) * delta);
        Vec3d forward = new Vec3d(-Math.sin(yaw), 0, Math.cos(yaw));
        Vec3d right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        double head = player.isSneaking() ? 1.6 : 1.9;

        Models.render(mc, base, delta, time);
        if (Modules.on("ring")) circle(base.add(0, 0.05, 0), Modules.value("ring", "Raio"), 0.06, color);
        if (Modules.on("halo")) {
            double r = Modules.value("halo", "Raio");
            Vec3d c = base.add(0, head + 0.25 + Math.sin(time * 2) * 0.03, 0);
            circle(c, r, 0.05, color);
            circle(c, r, 0.14, Theme.alpha(color, 0.2));
        }
        if (Modules.on("hat")) {
            double r = Modules.value("hat", "Raio");
            Vec3d top = base.add(0, head + 0.35, 0);
            for (int i = 0; i < 32; i++) {
                double a = i * Math.PI / 16, b = (i + 1) * Math.PI / 16;
                Vec3d p1 = base.add(Math.cos(a) * r, head, Math.sin(a) * r);
                Vec3d p2 = base.add(Math.cos(b) * r, head, Math.sin(b) * r);
                quad(top, p1, p2, top, Theme.alpha(color, 0.45));
                line(p1, p2, 0.025, color);
            }
        }
        if (Modules.on("orbit")) {
            int n = (int) Modules.value("orbit", "Quantidade");
            for (int i = 0; i < n; i++) {
                double a = time * 2 + i * Math.PI * 2 / n;
                orb(base.add(Math.cos(a) * 0.9, 1 + Math.sin(a * 2) * 0.3, Math.sin(a) * 0.9), 0.05, color);
            }
        }
        if (Modules.on("wings")) {
            double s = Modules.value("wings", "Tamanho");
            double flap = Math.sin(time * 2.5 * Modules.value("wings", "Batida")) * 0.25;
            Vec3d root = base.add(forward.multiply(-0.25)).add(0, head - 0.65, 0);
            for (int side = -1; side <= 1; side += 2) {
                Vec3d out = right.multiply(side).add(forward.multiply(-0.2 + flap)).normalize();
                Vec3d elbow = root.add(out.multiply(0.7 * s)).add(0, 0.55 * s, 0);
                Vec3d tip = root.add(out.multiply(1.6 * s)).add(0, 0.25 * s, 0);
                line(root, elbow, 0.07, color);
                line(elbow, tip, 0.05, color);
                for (int i = 1; i <= 9; i++) {
                    double t = i / 9.0;
                    Vec3d start = elbow.lerp(tip, t);
                    Vec3d end = start.subtract(out.multiply(0.25 * s * (1 - t))).add(0, -(0.95 - 0.45 * t) * s, 0);
                    line(start, end, 0.035, Theme.alpha(color, 0.85));
                    orb(end, 0.015, color);
                }
            }
        }
    }

    public static boolean outline(WorldRenderContext context, WorldRenderContext.BlockOutlineContext block) {
        if (!Modules.on("outline") || context.consumers() == null) return true;
        BlockPos pos = block.blockPos();
        VoxelShape shape = block.blockState().getOutlineShape(context.world(), pos);
        if (shape.isEmpty()) return true;
        Box box = shape.getBoundingBox().offset(
                pos.getX() - block.cameraX(), pos.getY() - block.cameraY(), pos.getZ() - block.cameraZ()).expand(0.002);
        int c = Theme.color();
        WorldRenderer.drawBox(context.matrixStack(), context.consumers().getBuffer(RenderLayer.getLines()), box,
                (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1f);
        return false;
    }
}
