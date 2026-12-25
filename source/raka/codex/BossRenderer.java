package raka.codex;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Map;

public final class BossRenderer {
    private static final Map<String, Entity> CACHE = new HashMap<>();
    private static final java.util.Set<java.util.UUID> SETTLED = new java.util.HashSet<>();
    private static Object cacheLevel;

    private BossRenderer() {}

    public static Entity entity(String id, String nbt) throws Exception {
        Minecraft mc = Minecraft.getInstance();
        if (cacheLevel != mc.level) {
            CACHE.clear();
            cacheLevel = mc.level;
        }
        String key = nbt == null ? id : id + nbt;
        Entity e = CACHE.get(key);
        if (e == null) {
            e = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id)).create(mc.level);
            if (e == null) throw new IllegalStateException("cannot create " + id);
            if (nbt != null) {
                CompoundTag t = e.saveWithoutId(new CompoundTag());
                t.merge(TagParser.parseTag(nbt));
                e.load(t);
            }
            e.setSilent(true);
            e.setYRot(0);
            e.setXRot(0);
            e.yRotO = 0;
            e.xRotO = 0;
            if (e instanceof LivingEntity l) {
                l.yBodyRot = l.yBodyRotO = l.yHeadRot = l.yHeadRotO = 0;
            }
            CACHE.put(key, e);
        }
        if (mc.player != null) {
            e.setPosRaw(mc.player.getX(), mc.player.getY(), mc.player.getZ());
            e.xo = e.xOld = e.getX();
            e.yo = e.yOld = e.getY();
            e.zo = e.zOld = e.getZ();
        }
        return e;
    }

    /** The fit maps model blocks to the icon square: scale = icon sizes per block, cx/cy = model centre in blocks. */
    public static void drawLive(GuiGraphics g, String id, JsonObject o, int x, int y, int w, int h) throws Exception {
        Entity e = entity(id, o.has("nbt") ? o.get("nbt").getAsString() : null);
        Minecraft mc = Minecraft.getInstance();
        int now = 2000 + (int) (net.minecraft.Util.getMillis() / 50L % 1_000_000L);
        float size = Math.min(w, h);
        float yaw = o.get("yaw").getAsFloat() + (float) Math.sin(net.minecraft.Util.getMillis() / 1900.0) * 28f;
        if (o.has("settle") && SETTLED.add(e.getUUID())) {
            // Mobs with a long entrance animation: play it through before the first visible frame.
            for (int t : new int[]{now - 1000, now - 500, now - 460}) {
                e.tickCount = t;
                draw(g, e, -9000, -9000, 1, 0, 0, yaw, 0, 1f);
            }
        }
        e.tickCount = now;
        draw(g, e, x + w / 2f, y + h / 2f, o.get("scale").getAsFloat() * size, o.get("cx").getAsFloat(), o.get("cy").getAsFloat(),
                yaw, o.get("pitch").getAsFloat(), mc.getTimer().getGameTimeDeltaPartialTick(true));
    }

    public static void draw(GuiGraphics g, Entity e, float px, float py, float scale, float cx, float cy, float yaw, float pitch, float pt) {
        EntityRenderDispatcher d = Minecraft.getInstance().getEntityRenderDispatcher();
        // Own stack: a mob renderer that throws half way cannot unbalance the GUI's one.
        PoseStack ps = new PoseStack();
        ps.last().pose().set(g.pose().last().pose());
        ps.last().normal().set(g.pose().last().normal());
        g.flush();
        try {
            ps.translate(px, py, 120);
            ps.scale(scale, scale, -scale);
            ps.translate(cx, cy, 0);
            ps.mulPose(Axis.ZP.rotationDegrees(180));
            ps.mulPose(Axis.XP.rotationDegrees(pitch));
            ps.mulPose(Axis.YP.rotationDegrees(yaw));
            Lighting.setupForEntityInInventory();
            d.overrideCameraOrientation(new Quaternionf().rotateY((float) Math.PI));
            d.setRenderShadow(false);
            RenderSystem.enableDepthTest();
            RenderSystem.runAsFancy(() -> d.render(e, 0, 0, 0, 0, pt, ps, g.bufferSource(), 0xF000F0));
            g.flush();
        } finally {
            d.setRenderShadow(true);
            Lighting.setupFor3DItems();
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
        }
    }
}
