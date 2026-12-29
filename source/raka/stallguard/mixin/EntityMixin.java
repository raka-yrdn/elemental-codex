package raka.stallguard.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import raka.stallguard.Guard;

/** NeoForge makes every position change load the target chunk and wait for it; a guarded move must not. */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Redirect(method = "setPosRaw", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;getChunk(II)Lnet/minecraft/world/level/chunk/LevelChunk;"))
    private LevelChunk raka_stallguard$noWait(Level level, int x, int z) {
        return Guard.moving ? null : level.getChunk(x, z); // the caller discards the result
    }
}
