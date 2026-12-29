package raka.codex;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Story narration. A quest's function runs "/playsound codex:voice.<id>"; this catches it, plays the lines one
 * after another (a gate boss also opens the next act, so two arrive together) and shows the words while they are
 * spoken. Volume follows the game's Voice/Speech slider.
 */
public final class Narrator {
    private static final Deque<ResourceLocation> WAITING = new ArrayDeque<>();
    private static Line current;
    private static int age, gap;

    /** Marks our own playback so it is not queued again. */
    private static final class Line extends SimpleSoundInstance {
        Line(ResourceLocation id) {
            super(id, SoundSource.VOICE, 1f, 1f, SoundInstance.createUnseededRandom(), false, 0,
                    SoundInstance.Attenuation.NONE, 0, 0, 0, true);
        }
    }

    static void init() {
        NeoForge.EVENT_BUS.addListener(Narrator::catchLine);
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> tick());
        NeoForge.EVENT_BUS.addListener((RenderGuiEvent.Post e) -> caption(e.getGuiGraphics()));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> stop());
    }

    private static void catchLine(PlaySoundEvent e) {
        SoundInstance s = e.getSound();
        if (s == null || s instanceof Line) return;
        ResourceLocation id = s.getLocation();
        if (!id.getNamespace().equals("codex") || !id.getPath().startsWith("voice.")) return;
        e.setSound(null);
        if (!WAITING.contains(id)) WAITING.add(id);
    }

    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        if (current != null) {
            if (++age < 20 || mc.getSoundManager().isActive(current)) return;
            current = null;
            gap = 15;
        }
        if (gap > 0) gap--;
        else if (!WAITING.isEmpty()) {
            current = new Line(WAITING.poll());
            age = 0;
            mc.getSoundManager().play(current);
            LogUtils.getLogger().info("codex narration: {}", current.getLocation());
        }
    }

    private static void stop() {
        if (current != null) Minecraft.getInstance().getSoundManager().stop(current);
        current = null;
        WAITING.clear();
    }

    private static void caption(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (current == null || mc.options.hideGui || mc.options.getSoundSourceVolume(SoundSource.VOICE) <= 0) return;
        Font font = mc.font;
        String key = "codex." + current.getLocation().getPath();
        int width = Math.min(320, g.guiWidth() - 40);
        List<FormattedCharSequence> lines = font.split(Component.translatable(key), width);
        // three lines at a time, turning the page in step with the voice (about 2.3 words a second)
        int pages = (lines.size() + 2) / 3;
        int words = Component.translatable(key).getString().split(" ").length;
        int page = Math.min(pages - 1, (int) (age / (words * 20 / 2.3f) * pages));
        List<FormattedCharSequence> shown = lines.subList(page * 3, Math.min(lines.size(), page * 3 + 3));
        int top = g.guiHeight() - 68 - shown.size() * 11;
        g.fill(g.guiWidth() / 2 - width / 2 - 6, top - 4, g.guiWidth() / 2 + width / 2 + 6, top + shown.size() * 11 + 2, 0x99000000);
        for (int i = 0; i < shown.size(); i++)
            g.drawCenteredString(font, shown.get(i), g.guiWidth() / 2, top + i * 11, 0xFFE9DFC7);
    }
}
