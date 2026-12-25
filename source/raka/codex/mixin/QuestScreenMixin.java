package raka.codex.mixin;

import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import dev.ftb.mods.ftbquests.quest.Chapter;

/** First opening: choose the zoom that shows a whole 28 x 17.75 chapter painting. Later the player's own zoom is kept. */
@Mixin(value = QuestScreen.class, remap = false)
public abstract class QuestScreenMixin {
    @Shadow int zoom;
    @Shadow Chapter selectedChapter;

    // FTB adds theme spacing to node coordinates but scales artwork by button size alone.
    @Inject(method = "getQuestButtonSpacing", at = @At("HEAD"), cancellable = true, remap = false)
    private void codex$alignPainting(CallbackInfoReturnable<Double> result) {
        if (selectedChapter == null) return;
        for (String tag : selectedChapter.getTags()) {
            if (tag.startsWith("codex_")) {
                result.setReturnValue(0.0);
                return;
            }
        }
    }

    @Inject(method = "<init>", at = @At("RETURN"), remap = false)
    private void codex$fit(ClientQuestFile file, QuestScreen.PersistedData kept, CallbackInfo ci) {
        if (kept == null) {
            var win = Minecraft.getInstance().getWindow();
            double unit = Math.min((win.getGuiScaledWidth() - 44) / 28.0, (win.getGuiScaledHeight() - 6) / 17.75);
            zoom = Mth.clamp((int) (unit / 1.5), 4, 28);
        }
    }
}
