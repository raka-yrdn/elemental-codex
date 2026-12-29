package raka.stallguard.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import raka.stallguard.Guard;

/** The server-side player tick reads blocks around the player, which blocks in the same way. */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void raka_stallguard$tick(CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer p) || !p.serverLevel().getServer().isSameThread()) return;
        if (Guard.generated(p.serverLevel(), p.getBoundingBox())) return;
        Guard.mark(p);
        Guard.skippedTicks++;
        ci.cancel();
    }
}
