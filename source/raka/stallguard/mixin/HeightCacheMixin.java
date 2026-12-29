package raka.stallguard.mixin;

import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Structurify 2.0.43 keeps up to 16384 heights per worker thread, and every key holds on to the unfinished chunk
 * it was computed for, so memory fills up while exploring (github.com/Faboslav/structurify/issues/98).
 * A key can only hit again for that same chunk, so a small cache keeps the benefit.
 */
@Mixin(targets = "com.faboslav.structurify.common.world.level.chunk.ChunkGeneratorHeightCache$1", remap = false)
public abstract class HeightCacheMixin {
    @Inject(method = "removeEldestEntry", at = @At("HEAD"), cancellable = true, remap = false)
    private void raka_stallguard$cap(Map.Entry<?, ?> eldest, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(((Map<?, ?>) (Object) this).size() > 64);
    }
}
