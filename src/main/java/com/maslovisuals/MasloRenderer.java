package com.maslovisuals;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

public class MasloRenderer {
    private static final Deque<TrailPoint> TRAIL = new ArrayDeque<>();
    private static final List<RingEffect> RINGS = new ArrayList<>();
    private static final Identifier MD_SOURCE =
            Identifier.of("maslovisuals", "textures/md_crosshair.png");
    private static Identifier mdCutoutId = null;

    private record TrailPoint(Vec3d pos, long timeMs) {}
    private record RingEffect(Vec3d pos, long startMs, long durationMs, float maxRadius, boolean isHit) {}

    public static void clearEffects() {
        TRAIL.clear();
        RINGS.clear();
        mdCutoutId = null;
    }

    public static void spawnJumpCircle(Vec3d pos) {
        RINGS.add(new RingEffect(pos, System.currentTimeMillis(), 750L, 1.45f * MasloConfig.effectScale, false));
    }

    public static void spawnHitRing(Vec3d pos) {
        RINGS.add(new RingEffect(pos, System.currentTimeMillis(), 450L, 1.15f * MasloConfig.effectScale, true));
    }

    public static void tick(MinecraftClient client) {
        long now = System.currentTimeMillis();
        if (MasloConfig.trail && client.player != null) {
            Vec3d p = client.player.getPos().add(0, 0.12, 0);
            if (TRAIL.isEmpty() || TRAIL.peekLast().pos.squaredDistanceTo(p) > 0.0025) {
                TRAIL.addLast(new TrailPoint(p, now));
            }
        }
        while (!TRAIL.isEmpty() && now - TRAIL.peekFirst().timeMs > 650L) {
            TRAIL.removeFirst();
        }
        Iterator<RingEffect> it = RINGS.iterator();
        while (it.hasNext()) {
            RingEffect r = it.next();
            if (now - r.startMs > r.durationMs) it.remove();
        }
    }

    public static void renderWorld(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || context.matrixStack() == null) return;

        MatrixStack matrices = context.matrixStack();
        Vec3d cam = context.camera().getPos();
        long now = System.currentTimeMillis();

        int accent = MasloConfig.accent();
        int ar = (accent >> 16) & 0xFF;
        int ag = (accent >> 8) & 0xFF;
        int ab = accent & 0xFF;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f mat = matrices.peek().getPositionMatrix();

        if (MasloConfig.trail && TRAIL.size() > 1) {
            BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
            float h = 0.52f * MasloConfig.effectScale;
            for (TrailPoint tp : TRAIL) {
                float life = 1.0f - (now - tp.timeMs) / 650.0f;
                int alphaTop = (int) (life * 200);
                int alphaBot = (int) (life * 60);
                buf.vertex(mat, (float) tp.pos.x, (float) tp.pos.y + h, (float) tp.pos.z).color(255, 255, 255, alphaTop);
                buf.vertex(mat, (float) tp.pos.x, (float) tp.pos.y, (float) tp.pos.z).color(ar, ag, ab, alphaBot);
            }
            BufferRenderer.drawWithGlobalProgram(buf.end());
        }

        for (RingEffect r : RINGS) {
            float t = (now - r.startMs) / (float) r.durationMs;
            float ease = 1.0f - (1.0f - t) * (1.0f - t);
            float outer = r.maxRadius * ease;
            float inner = Math.max(0.02f, outer - (r.isHit ? 0.14f : 0.18f));
            int a = (int) ((1.0f - t) * 230);
            drawRing(mat, r.pos, inner, outer, r.isHit ? 255 : ar, r.isHit ? 255 : ag, r.isHit ? 255 : ab, a);
        }

        if (MasloConfig.targetHalo && client.crosshairTarget instanceof EntityHitResult hit) {
            Entity target = hit.getEntity();
            double phase = (now % 1600L) / 1600.0;
            double yOff = target.getHeight() * (0.5 + 0.45 * Math.sin(phase * Math.PI * 2.0));
            Vec3d center = target.getPos().add(0, yOff, 0);
            float rad = Math.max(0.45f, target.getWidth() * 0.85f) * MasloConfig.effectScale;
            drawRing(mat, center, rad - 0.08f, rad, ar, ag, ab, 220);
        }

        if (MasloConfig.chinaHat && !client.options.getPerspective().isFirstPerson()) {
            Vec3d head = client.player.getPos().add(0, client.player.getHeight() + 0.08, 0);
            drawHat(mat, head, 0.58f * MasloConfig.effectScale, 0.28f * MasloConfig.effectScale, ar, ag, ab);
        }

        matrices.pop();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void drawRing(Matrix4f mat, Vec3d c, float inner, float outer, int r, int g, int b, int a) {
        int segs = 48;
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_STRIP, VertexFormats.POSITION_COLOR);
        for (int i = 0; i <= segs; i++) {
            double ang = (Math.PI * 2.0 * i) / segs;
            float cos = (float) Math.cos(ang);
            float sin = (float) Math.sin(ang);
            buf.vertex(mat, (float) c.x + cos * outer, (float) c.y, (float) c.z + sin * outer).color(r, g, b, a);
            buf.vertex(mat, (float) c.x + cos * inner, (float) c.y, (float) c.z + sin * inner).color(255, 255, 255, a / 2);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static void drawHat(Matrix4f mat, Vec3d base, float radius, float height, int r, int g, int b) {
        int segs = 40;
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        buf.vertex(mat, (float) base.x, (float) base.y + height, (float) base.z).color(255, 255, 255, 200);
        for (int i = 0; i <= segs; i++) {
            double ang = (Math.PI * 2.0 * i) / segs;
            buf.vertex(mat,
                    (float) base.x + (float) Math.cos(ang) * radius,
                    (float) base.y,
                    (float) base.z + (float) Math.sin(ang) * radius
            ).color(r, g, b, 155);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
    }

    private static Identifier getMdTexture(MinecraftClient client) {
        if (mdCutoutId != null) return mdCutoutId;
        try {
            var res = client.getResourceManager().getResource(MD_SOURCE);
            if (res.isEmpty()) return null;

            BufferedImage src;
            try (var in = res.get().getInputStream()) {
                src = ImageIO.read(in);
            }
            if (src == null) return null;

            int w = src.getWidth();
            int h = src.getHeight();
            NativeImage img = new NativeImage(NativeImage.Format.RGBA, w, h, true);

            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = src.getRGB(x, y);
                    int a = (argb >>> 24) & 0xFF;
                    int r = (argb >>> 16) & 0xFF;
                    int g = (argb >>> 8) & 0xFF;
                    int b = argb & 0xFF;
                    img.setColorArgb(x, y, (a << 24) | (r << 16) | (g << 8) | b);
                }
            }

            boolean[] visited = new boolean[w * h];
            ArrayDeque<Integer> queue = new ArrayDeque<>();
            for (int x = 0; x < w; x++) {
                queue.add(x);
                queue.add((h - 1) * w + x);
            }
            for (int y = 0; y < h; y++) {
                queue.add(y * w);
                queue.add(y * w + (w - 1));
            }

            while (!queue.isEmpty()) {
                int idx = queue.poll();
                if (idx < 0 || idx >= w * h || visited[idx]) continue;
                visited[idx] = true;
                int x = idx % w;
                int y = idx / w;
                int c = img.getColorArgb(x, y);
                int r = (c >>> 16) & 0xFF;
                int g = (c >>> 8) & 0xFF;
                int b = c & 0xFF;
                if (r > 232 && g > 232 && b > 232) {
                    img.setColorArgb(x, y, 0x00000000);
                    if (x > 0) queue.add(idx - 1);
                    if (x + 1 < w) queue.add(idx + 1);
                    if (y > 0) queue.add(idx - w);
                    if (y + 1 < h) queue.add(idx + w);
                }
            }

            NativeImageBackedTexture tex = new NativeImageBackedTexture(img);
            mdCutoutId = client.getTextureManager().registerDynamicTexture("maslo_md_crosshair", tex);
            return mdCutoutId;
        } catch (Exception e) {
            return null;
        }
    }

    public static void renderHud(DrawContext ctx, RenderTickCounter counter) {
MinecraftClient client = MinecraftClient.getInstance();
if (client.player == null) return;
int accent = MasloConfig.accent();
if (MasloConfig.watermark) {
String label = "MASLO VISUALS  |  " + client.getCurrentFps() + " FPS";
int w = client.textRenderer.getWidth(label) + 14;
int x = 8;
int y = 8;
ctx.fill(x, y, x + w, y + 18, 0xF5FFFFFF);
ctx.fill(x, y, x + 3, y + 18, accent);
ctx.drawBorder(x, y, w, 18, accent);
ctx.drawText(client.textRenderer, label, x + 7, y + 5, 0xFF0F2918, false);
}
if (client.currentScreen == null) {
int cx = ctx.getScaledWindowWidth() / 2;
int cy = ctx.getScaledWindowHeight() / 2;
if (MasloConfig.mdCrosshair) {
Identifier tex = getMdTexture(client);
if (tex != null) {
int size = Math.round(30 * MasloConfig.effectScale);
float angle = (System.currentTimeMillis() % 2400L) / 2400.0f * 360.0f;
var m = ctx.getMatrices();
m.push();
m.translate(cx, cy, 0);
m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(angle));
ctx.drawTexture(
RenderLayer::getGuiTextured,
tex,
-size / 2,
-size / 2,
0.0f,
0.0f,
size,
size,
size,
size
);
m.pop();
}
} else if (MasloConfig.customCrosshair) {
ctx.fill(cx - 6, cy, cx - 2, cy + 1, accent);
ctx.fill(cx + 3, cy, cx + 7, cy + 1, accent);
ctx.fill(cx, cy - 6, cx + 1, cy - 2, accent);
ctx.fill(cx, cy + 3, cx + 1, cy + 7, accent);
ctx.fill(cx, cy, cx + 1, cy + 1, 0xFFFFFFFF);
}
}
}
}
