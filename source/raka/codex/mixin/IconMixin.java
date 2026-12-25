package raka.codex.mixin;

import dev.ftb.mods.ftblibrary.icon.Icon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import raka.codex.BossIcon;

/** "codex:textures/boss/<mod>/<mob>.png" becomes a live 3D portrait that falls back to that same PNG. */
@Mixin(value = Icon.class, remap = false)
public abstract class IconMixin {
    @Inject(method = "getIcon(Ljava/lang/String;)Ldev/ftb/mods/ftblibrary/icon/Icon;", at = @At("HEAD"), cancellable = true, remap = false)
    private static void codex$boss(String id, CallbackInfoReturnable<Icon> cir) {
        if (id != null && id.startsWith(BossIcon.PREFIX) && id.endsWith(".png")) {
            cir.setReturnValue(new BossIcon(id));
        }
    }
}
