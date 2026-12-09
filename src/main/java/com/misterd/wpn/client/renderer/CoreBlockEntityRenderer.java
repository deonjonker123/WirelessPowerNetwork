package com.misterd.wpn.client.renderer;

import com.misterd.wpn.blockentity.custom.CoreBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

public class CoreBlockEntityRenderer implements BlockEntityRenderer<CoreBlockEntity, CoreBlockEntityRenderer.RenderState> {
    private static final int MODE_UNLINKED = 0;
    private static final int MODE_ONLINE = 1;
    private static final int MODE_CONFLICT = 2;
    private static final int CONFLICT_COLOR = 0xFF2A2A;
    private static final int UNLINKED_COLOR = 0x8A8A8A;
    private static final float CENTER = 0.5F;
    private static final float BOTTOM = 4 / 16F;
    private static final float TOP = 12 / 16F;
    private static final float EMITTER = 2 / 16F;
    private static final float PILLAR = 2 / 16F;
    private static final int BEAM_SEGMENTS = 16;
    private static final float[][] BEAM_LAYERS = {{0.022F, 0.95F, 0.8F}, {0.045F, 0.45F, 0.35F}, {0.08F, 0.14F, 0.0F}};
    private static final int CONFLICT_BOLTS = 5;
    private static final int CONFLICT_STRIKES = 3;
    private static final int BOLT_POINTS = 8;
    private static final int STRIKE_POINTS = 6;
    private static final float DAY = 24000.0F;

    public CoreBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static class RenderState extends BlockEntityRenderState {
        int mode;
        int color;
        float fill;
        boolean active;
        float time;
        long seed;
    }

    @Override
    public RenderState createRenderState() {
        return new RenderState();
    }

    @Override
    public void extractRenderState(CoreBlockEntity core, RenderState state, float partialTick, Vec3 cameraPos, ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderState.extractBase(core, state, crumblingOverlay);
        if (core.getNetworkId() == -1) {
            state.mode = MODE_UNLINKED;
            state.color = UNLINKED_COLOR;
        } else if (core.isOnline()) {
            state.mode = MODE_ONLINE;
            state.color = core.getColor();
        } else {
            state.mode = MODE_CONFLICT;
            state.color = CONFLICT_COLOR;
        }
        state.fill = core.getFill();
        state.active = core.isActive();
        state.time = (core.getLevel() == null ? 0 : core.getLevel().getGameTime() % (long) DAY) + partialTick;
        state.seed = core.getBlockPos().asLong();
    }

    @Override
    public void submit(RenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        collector.submitCustomGeometry(poseStack, RenderTypes.lightning(), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            switch (state.mode) {
                case MODE_ONLINE -> {
                    emitters(consumer, matrix, state, 0.45F);
                    beam(consumer, matrix, state);
                    orb(consumer, matrix, state, false);
                }
                case MODE_CONFLICT -> {
                    RandomSource random = RandomSource.create(state.seed * 13 + (long) state.time);
                    emitters(consumer, matrix, state, 0.3F + random.nextFloat() * 0.6F);
                    brokenBeam(consumer, matrix, state, random);
                    orb(consumer, matrix, state, true);
                    chaos(consumer, matrix, state, random);
                }
                default -> emitters(consumer, matrix, state, 0.15F);
            }
        });
    }

    private static void emitters(VertexConsumer consumer, Matrix4f matrix, RenderState state, float strength) {
        float breathe = 0.5F + 0.5F * (float) Math.sin(state.time * 0.08F);
        float alpha = strength * (0.75F + 0.25F * breathe);
        int color = mix(state.color, 0xFFFFFF, 0.3F);
        horizontal(consumer, matrix, BOTTOM + 0.002F, EMITTER, color, alpha);
        horizontal(consumer, matrix, TOP - 0.002F, EMITTER, color, alpha);
    }

    private static void beam(VertexConsumer consumer, Matrix4f matrix, RenderState state) {
        float pulse = 1.0F + 0.08F * (float) Math.sin(state.time * 0.25F);
        float flow = state.active ? 0.35F : 0.12F;
        float speed = state.active ? 0.45F : 0.15F;
        double angle = state.time * 0.04;
        for (float[] layer : BEAM_LAYERS) {
            int color = mix(state.color, 0xFFFFFF, layer[2]);
            float half = layer[0] * pulse;
            for (int i = 0; i < BEAM_SEGMENTS; i++) {
                float t0 = i / (float) BEAM_SEGMENTS;
                float t1 = (i + 1) / (float) BEAM_SEGMENTS;
                float wave = (float) Math.sin((t0 + t1) * Math.PI * 2 - state.time * speed);
                float alpha = layer[1] * (1.0F - flow + flow * (0.5F + 0.5F * wave));
                prism(consumer, matrix, BOTTOM + (TOP - BOTTOM) * t0, BOTTOM + (TOP - BOTTOM) * t1, half, angle, 0, 0, color, alpha);
            }
        }
    }

    private static void brokenBeam(VertexConsumer consumer, Matrix4f matrix, RenderState state, RandomSource random) {
        for (float[] layer : BEAM_LAYERS) {
            int color = mix(state.color, 0xFFFFFF, layer[2] * random.nextFloat());
            for (int i = 0; i < BEAM_SEGMENTS; i++) {
                if (random.nextInt(5) < 2) {
                    continue;
                }
                float t0 = i / (float) BEAM_SEGMENTS;
                float t1 = (i + 1) / (float) BEAM_SEGMENTS;
                float ox = (random.nextFloat() - 0.5F) * 0.08F;
                float oz = (random.nextFloat() - 0.5F) * 0.08F;
                float half = layer[0] * (0.4F + random.nextFloat() * 1.4F);
                prism(consumer, matrix, BOTTOM + (TOP - BOTTOM) * t0, BOTTOM + (TOP - BOTTOM) * t1, half, random.nextDouble() * Math.PI, ox, oz, color, layer[1] * (0.4F + random.nextFloat() * 0.6F));
            }
        }
    }

    private static void prism(VertexConsumer consumer, Matrix4f matrix, float y0, float y1, float half, double angle, float ox, float oz, int color, float alpha) {
        float radius = half * (float) Math.sqrt(2);
        float[] xs = new float[4];
        float[] zs = new float[4];
        for (int k = 0; k < 4; k++) {
            double a = angle + Math.PI / 4 + k * Math.PI / 2;
            xs[k] = CENTER + ox + (float) Math.cos(a) * radius;
            zs[k] = CENTER + oz + (float) Math.sin(a) * radius;
        }
        for (int k = 0; k < 4; k++) {
            int n = (k + 1) % 4;
            quad(consumer, matrix,
                    xs[k], y0, zs[k],
                    xs[n], y0, zs[n],
                    xs[n], y1, zs[n],
                    xs[k], y1, zs[k],
                    color, alpha);
        }
    }

    private static void orb(VertexConsumer consumer, Matrix4f matrix, RenderState state, boolean conflict) {
        float radius = 0.035F + 0.065F * state.fill;
        if (conflict) {
            radius *= 0.4F + 1.2F * RandomSource.create(state.seed + (long) state.time).nextFloat();
        }
        float y = (BOTTOM + TOP) / 2;
        double angle = state.time * (conflict ? 0.5 : 0.12);
        int core = mix(state.color, 0xFFFFFF, 0.65F);
        star(consumer, matrix, y, radius, angle, core, 0.8F);
        star(consumer, matrix, y, radius * 2.2F, -angle * 0.6, state.color, 0.18F);
    }

    private static void star(VertexConsumer consumer, Matrix4f matrix, float y, float radius, double angle, int color, float alpha) {
        for (int i = 0; i < 2; i++) {
            double a = angle + i * Math.PI / 2;
            float dx = (float) Math.cos(a) * radius;
            float dz = (float) Math.sin(a) * radius;
            quad(consumer, matrix,
                    CENTER - dx, y - radius, CENTER - dz,
                    CENTER + dx, y - radius, CENTER + dz,
                    CENTER + dx, y + radius, CENTER + dz,
                    CENTER - dx, y + radius, CENTER - dz,
                    color, alpha);
        }
        float cos = (float) Math.cos(angle) * radius;
        float sin = (float) Math.sin(angle) * radius;
        quad(consumer, matrix,
                CENTER - cos + sin, y, CENTER - sin - cos,
                CENTER + cos + sin, y, CENTER + sin - cos,
                CENTER + cos - sin, y, CENTER + sin + cos,
                CENTER - cos - sin, y, CENTER - sin + cos,
                color, alpha);
    }

    private static void chaos(VertexConsumer consumer, Matrix4f matrix, RenderState state, RandomSource random) {
        for (int bolt = 0; bolt < CONFLICT_BOLTS; bolt++) {
            float[][] points = new float[BOLT_POINTS][];
            double start = random.nextDouble() * Math.PI * 2;
            double sweep = (random.nextBoolean() ? 1 : -1) * (Math.PI * 0.4 + random.nextDouble() * Math.PI * 1.4);
            float radius = 0.06F + random.nextFloat() * 0.16F;
            for (int i = 0; i < BOLT_POINTS; i++) {
                float t = i / (float) (BOLT_POINTS - 1);
                double angle = start + sweep * t;
                boolean end = i == 0 || i == BOLT_POINTS - 1;
                float r = end ? EMITTER * 0.8F : radius + (random.nextFloat() - 0.5F) * 0.18F;
                float y = BOTTOM + 0.01F + (TOP - BOTTOM - 0.02F) * t + (end ? 0 : (random.nextFloat() - 0.5F) * 0.06F);
                points[i] = new float[]{CENTER + (float) Math.cos(angle) * r, y, CENTER + (float) Math.sin(angle) * r};
            }
            bolt(consumer, matrix, points, state.color);
        }
        int strikes = 1 + random.nextInt(CONFLICT_STRIKES);
        for (int s = 0; s < strikes; s++) {
            float y = BOTTOM + (TOP - BOTTOM) * (0.15F + random.nextFloat() * 0.7F);
            float tx = random.nextBoolean() ? PILLAR : 1 - PILLAR;
            float tz = random.nextBoolean() ? PILLAR : 1 - PILLAR;
            float ty = random.nextInt(4) == 0 ? (random.nextBoolean() ? BOTTOM : TOP) : BOTTOM + (TOP - BOTTOM) * random.nextFloat();
            float[][] points = new float[STRIKE_POINTS][];
            for (int i = 0; i < STRIKE_POINTS; i++) {
                float p = i / (float) (STRIKE_POINTS - 1);
                boolean end = i == 0 || i == STRIKE_POINTS - 1;
                float j = end ? 0 : 0.08F;
                points[i] = new float[]{
                        CENTER + (tx - CENTER) * p + (random.nextFloat() - 0.5F) * 2 * j,
                        y + (ty - y) * p + (random.nextFloat() - 0.5F) * 2 * j,
                        CENTER + (tz - CENTER) * p + (random.nextFloat() - 0.5F) * 2 * j};
            }
            bolt(consumer, matrix, points, state.color);
        }
    }

    private static void bolt(VertexConsumer consumer, Matrix4f matrix, float[][] points, int color) {
        int core = mix(color, 0xFFFFFF, 0.85F);
        for (int i = 0; i < points.length - 1; i++) {
            ribbon(consumer, matrix, points[i], points[i + 1], 0.016F, core, 0.95F);
            ribbon(consumer, matrix, points[i], points[i + 1], 0.055F, color, 0.35F);
        }
    }

    private static void ribbon(VertexConsumer consumer, Matrix4f matrix, float[] a, float[] b, float width, int color, float alpha) {
        float h = width / 2;
        for (int axis = 0; axis < 3; axis++) {
            float ox = axis == 0 ? h : 0;
            float oy = axis == 1 ? h : 0;
            float oz = axis == 2 ? h : 0;
            quad(consumer, matrix,
                    a[0] - ox, a[1] - oy, a[2] - oz,
                    a[0] + ox, a[1] + oy, a[2] + oz,
                    b[0] + ox, b[1] + oy, b[2] + oz,
                    b[0] - ox, b[1] - oy, b[2] - oz,
                    color, alpha);
        }
    }

    private static void horizontal(VertexConsumer consumer, Matrix4f matrix, float y, float half, int color, float alpha) {
        quad(consumer, matrix,
                CENTER - half, y, CENTER - half,
                CENTER + half, y, CENTER - half,
                CENTER + half, y, CENTER + half,
                CENTER - half, y, CENTER + half,
                color, alpha);
    }

    private static void quad(VertexConsumer consumer, Matrix4f matrix,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3,
                             int color, float alpha) {
        float r = ((color >> 16) & 0xFF) / 255F;
        float g = ((color >> 8) & 0xFF) / 255F;
        float b = (color & 0xFF) / 255F;
        vertex(consumer, matrix, x0, y0, z0, r, g, b, alpha);
        vertex(consumer, matrix, x1, y1, z1, r, g, b, alpha);
        vertex(consumer, matrix, x2, y2, z2, r, g, b, alpha);
        vertex(consumer, matrix, x3, y3, z3, r, g, b, alpha);
        vertex(consumer, matrix, x3, y3, z3, r, g, b, alpha);
        vertex(consumer, matrix, x2, y2, z2, r, g, b, alpha);
        vertex(consumer, matrix, x1, y1, z1, r, g, b, alpha);
        vertex(consumer, matrix, x0, y0, z0, r, g, b, alpha);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z, float r, float g, float b, float a) {
        consumer.addVertex(matrix, x, y, z).setColor(r, g, b, a);
    }

    private static int mix(int from, int to, float amount) {
        int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * amount);
        int g = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * amount);
        int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * amount);
        return (r << 16) | (g << 8) | b;
    }
}