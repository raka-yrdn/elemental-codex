package raka.elytrafix.mixin;

import com.kyanite.deeperdarker.DeeperDarkerConfig;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Elytra Slot 9.0.2 reads DeeperDarkerConfig.soulElytraCooldown as a static int. Deeper and Darker 1.4.1
 * made it a config value, so every soul elytra boost from the elytra slot threw NoSuchFieldError.
 */
@Mixin(targets = {
        "com.illusivesoulworks.elytraslot.common.integration.deeperdarker.SoulElytraBoostPayload",
        "com.illusivesoulworks.elytraslot.common.integration.deeperdarker.DeeperDarkerPlugin"}, remap = false)
public class SoulElytraCooldownMixin {
    @Redirect(method = {"lambda$handle$0", "tick"}, remap = false, at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
            target = "Lcom/kyanite/deeperdarker/DeeperDarkerConfig;soulElytraCooldown:I"))
    private static int raka$cooldown() {
        return DeeperDarkerConfig.CONFIG.soulElytraCooldown.get();
    }
}
