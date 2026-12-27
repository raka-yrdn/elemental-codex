package raka.codex.mixin;

import dev.ftb.mods.ftblibrary.ui.BlankPanel;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.gui.quests.ViewQuestPanel;
import dev.ftb.mods.ftbquests.quest.Quest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The codex quest window has an 8 px painted frame, FTB lays text out 3 px from the edge and the 15 px title
 * font rises 4 px above its line. After FTB has laid everything out, grow the window and move its contents in.
 */
@Mixin(value = ViewQuestPanel.class, remap = false)
public abstract class ViewQuestPanelMixin {
    @Shadow private Quest quest;
    @Shadow private BlankPanel panelContent;

    private static final int CODEX$SIDE = 10, CODEX$TOP = 10, CODEX$BOTTOM = 11;

    private boolean codex$framed() {
        if (quest == null) return false;
        for (String tag : quest.getChapter().getTags()) if (tag.startsWith("codex_")) return true;
        return false;
    }

    @Inject(method = "addWidgets", at = @At("TAIL"), remap = false)
    private void codex$pad(CallbackInfo ci) {
        if (!codex$framed() || panelContent == null) return;
        ViewQuestPanel self = (ViewQuestPanel) (Object) this;
        for (Widget w : self.getWidgets()) {
            if (w.getClass().getSimpleName().equals("DepSidePanel")) continue;
            w.setPos(w.getPosX() + CODEX$SIDE, w.getPosY() + CODEX$TOP);
        }
        int wanted = self.height + CODEX$TOP + CODEX$BOTTOM;
        int height = Math.min(wanted, self.getParent().height - 4);
        self.setWidth(self.width + 2 * CODEX$SIDE);
        self.setHeight(height);
        // a window that hit the screen height scrolls a little more instead of spilling over its own frame
        panelContent.setHeight(Math.min(panelContent.height, height - panelContent.getPosY() - CODEX$BOTTOM));
        self.setPos((self.getParent().width - self.width) / 2, (self.getParent().height - height) / 2);
    }

    /** Quest icon beside the title. */
    @ModifyArg(method = "drawBackground", remap = false, index = 1,
            at = @At(value = "INVOKE", ordinal = 1, target = "Ldev/ftb/mods/ftblibrary/icon/Icon;draw(Lnet/minecraft/client/gui/GuiGraphics;IIII)V"))
    private int codex$iconX(int x) {
        return codex$framed() ? x + CODEX$SIDE : x;
    }

    @ModifyArg(method = "drawBackground", remap = false, index = 2,
            at = @At(value = "INVOKE", ordinal = 1, target = "Ldev/ftb/mods/ftblibrary/icon/Icon;draw(Lnet/minecraft/client/gui/GuiGraphics;IIII)V"))
    private int codex$iconY(int y) {
        return codex$framed() ? y + CODEX$TOP : y;
    }

    /** The rule under the title must stop at the frame. */
    @ModifyArg(method = "drawBackground", remap = false, index = 1,
            at = @At(value = "INVOKE", target = "Ldev/ftb/mods/ftblibrary/icon/Color4I;draw(Lnet/minecraft/client/gui/GuiGraphics;IIII)V"))
    private int codex$ruleX(int x) {
        return codex$framed() ? x + 7 : x;
    }

    @ModifyArg(method = "drawBackground", remap = false, index = 3,
            at = @At(value = "INVOKE", target = "Ldev/ftb/mods/ftblibrary/icon/Color4I;draw(Lnet/minecraft/client/gui/GuiGraphics;IIII)V"))
    private int codex$ruleW(int w) {
        return codex$framed() ? w - 14 : w;
    }
}
