package com.github.hespercq.fastprojectilefix.mixin;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.util.Mth;

@Mixin(value = ClientboundSetEntityMotionPacket.class, priority = 2000)
public class MixinClientboundSetEntityMotionPacket {

	// Using int instead of short, keeping same precision makes this the new cap
	public static final double MAX_DELTA_MOTION_COMPONENT = 268.4D;

	@Shadow
	@Final
	@Mutable
	private int id;

	@Shadow
	@Final
	@Mutable
	private int xa;

	@Shadow
	@Final
	@Mutable
	private int ya;

	@Shadow
	@Final
	@Mutable
	private int za;

	// ===========================================================================================
	// #region Constructor from Vector
	// ===========================================================================================

	// Redirect Mth.clamp(): Allow speeds up to MAX_DELTA_MOTION_COMPONENT
	@Redirect(method = "<init>(ILnet/minecraft/world/phys/Vec3;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(DDD)D"))
	private double maxDelaMotionComponentClamp(double value, double min, double max) {
		return Mth.clamp(value, -MAX_DELTA_MOTION_COMPONENT, MAX_DELTA_MOTION_COMPONENT);
	}

	// #endregion

	// ===========================================================================================
	// #region Write Packet
	// ===========================================================================================

	// Redirect first 3 writeShort(): writeInt()
	@Redirect(method = "write", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;writeShort(I)Lnet/minecraft/network/FriendlyByteBuf;", ordinal = 0))
	private FriendlyByteBuf writeXAInt(FriendlyByteBuf buffer, int value) {
		return buffer.writeInt(value);
	}

	@Redirect(method = "write", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;writeShort(I)Lnet/minecraft/network/FriendlyByteBuf;", ordinal = 1))
	private FriendlyByteBuf writeYAInt(FriendlyByteBuf buffer, int value) {
		return buffer.writeInt(value);
	}

	@Redirect(method = "write", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;writeShort(I)Lnet/minecraft/network/FriendlyByteBuf;", ordinal = 2))
	private FriendlyByteBuf writeZAInt(FriendlyByteBuf buffer, int value) {
		return buffer.writeInt(value);
	}

	// #endregion

	// ===========================================================================================
	// #region Constructor from Packet
	// ===========================================================================================

	// Redirect the first 3 readShort() (xa, ya, za): Keep buffer intact by skipping
	@Redirect(method = "<init>(Lnet/minecraft/network/FriendlyByteBuf;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;readShort()S", ordinal = 0))
	private short skipXAShortRead(FriendlyByteBuf buffer) {
		return 0;
	}

	@Redirect(method = "<init>(Lnet/minecraft/network/FriendlyByteBuf;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;readShort()S", ordinal = 1))
	private short skipYAShortRead(FriendlyByteBuf buffer) {
		return 0;
	}

	@Redirect(method = "<init>(Lnet/minecraft/network/FriendlyByteBuf;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;readShort()S", ordinal = 2))
	private short skipZAShortRead(FriendlyByteBuf buffer) {
		return 0;
	}

	// Inject after za field assignment: Read ints instead of shorts overriding
	// fields
	@Inject(method = "<init>(Lnet/minecraft/network/FriendlyByteBuf;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/network/protocol/game/ClientboundSetEntityMotionPacket;za:I", opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER))
	private void readCustomInts(FriendlyByteBuf buffer, CallbackInfo ci) {
		this.xa = buffer.readInt();
		this.ya = buffer.readInt();
		this.za = buffer.readInt();
	}

	// #endregion

}
