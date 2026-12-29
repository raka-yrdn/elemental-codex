package raka.stallguard.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import raka.stallguard.Guard;

/** A player's entity tick (with every mod's tick listeners) and a ridden vehicle's tick read blocks too. */
@Mixin(ServerLevel.class)
public abstract class LevelMixin {
    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void raka_stallguard$vehicle(Entity entity, CallbackInfo ci) {
        boolean player = entity instanceof ServerPlayer;
        if (!player && !entity.hasPassenger(e -> e instanceof ServerPlayer)) return;
        if (Guard.generated((ServerLevel) (Object) this, entity.getBoundingBox())) return;
        if (player) Guard.mark((ServerPlayer) entity);
        ci.cancel();
    }
}
