package raka.stallguard.mixin;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import raka.stallguard.Guard;

/**
 * Vanilla runs collision checks on movement packets, and those block the whole server until the chunk is generated.
 * When the chunk is not there yet, take the client's position as it is; the checks resume once it exists.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class PacketMixin {
    @Shadow public ServerPlayer player;
    @Shadow private Vec3 awaitingPositionFromClient;
    @Shadow private double lastGoodX;
    @Shadow private double lastGoodY;
    @Shadow private double lastGoodZ;
    @Shadow private Entity lastVehicle;
    @Shadow private double vehicleLastGoodX;
    @Shadow private double vehicleLastGoodY;
    @Shadow private double vehicleLastGoodZ;
    @Shadow private boolean clientIsFloating;
    @Shadow private boolean clientVehicleIsFloating;

    private static final String AFTER_THREAD_CHECK =
            "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V";

    @Inject(method = "handleMovePlayer", cancellable = true,
            at = @At(value = "INVOKE", target = AFTER_THREAD_CHECK, shift = At.Shift.AFTER))
    private void raka_stallguard$move(ServerboundMovePlayerPacket packet, CallbackInfo ci) {
        ServerPlayer p = this.player;
        if (p.wonGame || p.tickCount == 0 || p.isPassenger() || p.isSleeping() || this.awaitingPositionFromClient != null) return;
        double x = packet.getX(p.getX()), y = packet.getY(p.getY()), z = packet.getZ(p.getZ());
        float yaw = packet.getYRot(p.getYRot()), pitch = packet.getXRot(p.getXRot());
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z) || !Float.isFinite(yaw) || !Float.isFinite(pitch)) return;
        x = Mth.clamp(x, -3.0E7, 3.0E7);
        y = Mth.clamp(y, -2.0E7, 2.0E7);
        z = Mth.clamp(z, -3.0E7, 3.0E7);
        ServerLevel level = p.serverLevel();
        if (Guard.generated(level, p.getBoundingBox().expandTowards(x - p.getX(), y - p.getY(), z - p.getZ()))) return;
        p.setKnownMovement(new Vec3(x - p.getX(), y - p.getY(), z - p.getZ()));
        Guard.moving = true;
        try {
            p.absMoveTo(x, y, z, Mth.wrapDegrees(yaw), Mth.wrapDegrees(pitch));
            p.setOnGround(false); // "on ground" would look up the supporting block, and wait for it
            p.resetFallDistance();
            level.getChunkSource().move(p);
        } finally {
            Guard.moving = false;
        }
        this.lastGoodX = p.getX();
        this.lastGoodY = p.getY();
        this.lastGoodZ = p.getZ();
        this.clientIsFloating = false;
        Guard.mark(p);
        Guard.skippedMoves++;
        ci.cancel();
    }

    @Inject(method = "handleMoveVehicle", cancellable = true,
            at = @At(value = "INVOKE", target = AFTER_THREAD_CHECK, shift = At.Shift.AFTER))
    private void raka_stallguard$vehicle(ServerboundMoveVehiclePacket packet, CallbackInfo ci) {
        ServerPlayer p = this.player;
        Entity v = p.getRootVehicle();
        if (v == p || v != this.lastVehicle || v.getControllingPassenger() != p || this.awaitingPositionFromClient != null) return;
        double x = packet.getX(), y = packet.getY(), z = packet.getZ();
        float yaw = packet.getYRot(), pitch = packet.getXRot();
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z) || !Float.isFinite(yaw) || !Float.isFinite(pitch)) return;
        x = Mth.clamp(x, -3.0E7, 3.0E7);
        y = Mth.clamp(y, -2.0E7, 2.0E7);
        z = Mth.clamp(z, -3.0E7, 3.0E7);
        ServerLevel level = p.serverLevel();
        if (Guard.generated(level, v.getBoundingBox().expandTowards(x - v.getX(), y - v.getY(), z - v.getZ()))) return;
        p.setKnownMovement(new Vec3(x - v.getX(), y - v.getY(), z - v.getZ()));
        Guard.moving = true;
        try {
            v.absMoveTo(x, y, z, Mth.wrapDegrees(yaw), Mth.wrapDegrees(pitch));
            for (Entity rider : v.getPassengers()) v.positionRider(rider); // chunk loading follows the player, not the vehicle
            level.getChunkSource().move(p);
        } finally {
            Guard.moving = false;
        }
        this.vehicleLastGoodX = v.getX();
        this.vehicleLastGoodY = v.getY();
        this.vehicleLastGoodZ = v.getZ();
        this.clientVehicleIsFloating = false;
        Guard.mark(p);
        Guard.skippedMoves++;
        ci.cancel();
    }
}
