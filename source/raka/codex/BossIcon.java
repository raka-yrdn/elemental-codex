package raka.codex;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.ImageIcon;
import dev.ftb.mods.ftblibrary.math.PixelBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Reader;
import java.util.HashSet;
import java.util.Set;

/** Baked portrait at map size, live model once it is drawn large. */
public class BossIcon extends ImageIcon {
    public static final String PREFIX = "codex:textures/boss/";
    private static final Logger LOG = LoggerFactory.getLogger("codex");
    private static final ResourceLocation FIT = ResourceLocation.fromNamespaceAndPath("codex", "boss_fit.json");
    /** Below this many GUI pixels the baked image is sharper than the model. */
    private static final int LIVE_MIN = 16;
    private static final Set<String> BROKEN = new HashSet<>();
    private static JsonObject fit;

    private final String raw;
    private final String entity;
    private final ImageIcon small;

    public BossIcon(String id) {
        super(ResourceLocation.parse(id));
        raw = id;
        String p = id.substring(PREFIX.length(), id.length() - 4);
        int s = p.indexOf('/');
        entity = p.substring(0, s) + ":" + p.substring(s + 1);
        small = new ImageIcon(ResourceLocation.fromNamespaceAndPath("codex", "textures/boss_small/" + p + ".png"));
    }

    private static JsonObject fits() {
        if (fit == null) {
            fit = new JsonObject();
            try (Reader r = Minecraft.getInstance().getResourceManager().openAsReader(FIT)) {
                fit = JsonParser.parseReader(r).getAsJsonObject();
            } catch (Exception e) {
                LOG.warn("No portrait fit data, using flat portraits: {}", e.toString());
            }
        }
        return fit;
    }

    @Override
    public void draw(GuiGraphics g, int x, int y, int w, int h) {
        JsonElement f = Math.min(w, h) >= LIVE_MIN && !BROKEN.contains(entity) ? fits().get(entity) : null;
        if (f != null && Minecraft.getInstance().level != null) {
            JsonObject o = f.getAsJsonObject();
            if (!o.has("live") || o.get("live").getAsBoolean()) {
                try {
                    BossRenderer.drawLive(g, entity, o, x, y, w, h);
                    return;
                } catch (Throwable t) {
                    BROKEN.add(entity);
                    LOG.warn("Live portrait of {} failed, using the flat one", entity, t);
                }
            }
        }
        if (Math.min(w, h) < LIVE_MIN) small.draw(g, x, y, w, h);
        else super.draw(g, x, y, w, h);
    }

    @Override
    public BossIcon copy() {
        return new BossIcon(raw);
    }

    @Override
    public String toString() {
        return raw;
    }
}
