package com.helimod.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * Helicopter - a rideable flying vehicle. Right click to climb in.
 * W/A/S/D fly, Space goes up, Ctrl goes down, left click fires a fireball.
 */
public class HeliEntity extends PathfinderMob {
    /** Ticks between shots. */
    private static final int FIRE_COOLDOWN_TICKS = 10;
    /** How high above the origin the pilot sits (blocks). */
    private static final double SEAT_HEIGHT = 1.2D;
    /** How far in front of the origin the pilot sits (blocks). */
    private static final double SEAT_FORWARD_OFFSET = 0.5D;

    private static final double MAX_SPEED = 0.45D;
    private static final double VERTICAL_SPEED = 0.3D;
    /** 0..1, how fast the velocity moves towards the wanted velocity each tick. */
    private static final double ACCELERATION = 0.1D;

    /** Set every tick by the client of the pilot (see ClientForgeEvents). */
    public boolean inputUp;
    public boolean inputDown;

    private int fireCooldown = 0;

    public HeliEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.fireCooldown > 0) {
            this.fireCooldown--;
        }
        // Rotor sound while somebody is flying it.
        if (!this.level().isClientSide && this.isVehicle() && this.tickCount % 5 == 0) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.PHANTOM_FLAP, SoundSource.NEUTRAL, 0.7F, 0.6F);
        }
    }

    // ------------------------------------------------------------------
    // Riding
    // ------------------------------------------------------------------

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide) {
            if (player.startRiding(this)) {
                player.displayClientMessage(Component.translatable("message.helimod.controls"), true);
            }
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        return first instanceof Player player ? player : null;
    }

    @Override
    public double getPassengersRidingOffset() {
        return SEAT_HEIGHT;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction moveFunction) {
        if (!this.hasPassenger(passenger)) {
            return;
        }
        float yawRad = this.getYRot() * ((float) Math.PI / 180F);
        // Forward direction of the vehicle is (-sin(yaw), cos(yaw)).
        double dx = -Mth.sin(yawRad) * SEAT_FORWARD_OFFSET;
        double dz = Mth.cos(yawRad) * SEAT_FORWARD_OFFSET;
        double y = this.getY() + this.getPassengersRidingOffset() + passenger.getMyRidingOffset();
        moveFunction.accept(passenger, this.getX() + dx, y, this.getZ() + dz);
    }

    // ------------------------------------------------------------------
    // Flight
    // ------------------------------------------------------------------

    @Override
    public void travel(Vec3 travelVector) {
        LivingEntity driver = this.getControllingPassenger();
        if (this.isVehicle() && driver != null) {
            // The helicopter turns to wherever the pilot is looking.
            this.setYRot(driver.getYRot());
            this.yRotO = this.getYRot();
            this.setXRot(driver.getXRot());
            this.setRot(this.getYRot(), this.getXRot());
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.yBodyRot;

            if (this.isControlledByLocalInstance()) {
                float yawRad = this.getYRot() * ((float) Math.PI / 180F);
                double sin = Mth.sin(yawRad);
                double cos = Mth.cos(yawRad);
                float forward = driver.zza;
                float strafe = driver.xxa;

                double targetX = (strafe * cos - forward * sin) * MAX_SPEED;
                double targetZ = (forward * cos + strafe * sin) * MAX_SPEED;
                double targetY = 0.0D;
                if (this.inputUp) {
                    targetY += VERTICAL_SPEED;
                }
                if (this.inputDown) {
                    targetY -= VERTICAL_SPEED;
                }
                // Do not fly out of the world.
                if (this.getY() > this.level().getMaxBuildHeight() - 4) {
                    targetY = Math.min(targetY, 0.0D);
                }

                Vec3 current = this.getDeltaMovement();
                this.setDeltaMovement(
                        current.x + (targetX - current.x) * ACCELERATION,
                        current.y + (targetY - current.y) * ACCELERATION,
                        current.z + (targetZ - current.z) * ACCELERATION);
                this.move(MoverType.SELF, this.getDeltaMovement());
            } else {
                this.setDeltaMovement(Vec3.ZERO);
            }
            this.calculateEntityAnimation(false);
            return;
        }

        // Nobody is flying: glide gently down to the ground.
        this.inputUp = false;
        this.inputDown = false;
        Vec3 current = this.getDeltaMovement();
        double y = Math.max(current.y - 0.02D, -0.2D);
        this.setDeltaMovement(current.x * 0.8D, y, current.z * 0.8D);
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.calculateEntityAnimation(false);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    // ------------------------------------------------------------------
    // Weapon
    // ------------------------------------------------------------------

    /** Called on the server when the pilot presses the fire button. */
    public void fire(Player shooter) {
        Level level = this.level();
        if (level.isClientSide || this.fireCooldown > 0) {
            return;
        }
        this.fireCooldown = FIRE_COOLDOWN_TICKS;

        Vec3 look = shooter.getLookAngle();
        Vec3 spawnPos = shooter.getEyePosition().add(look.scale(3.0D));

        LargeFireball fireball = new LargeFireball(level, shooter, look.x, look.y, look.z, 1);
        fireball.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        level.addFreshEntity(fireball);

        level.playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE, 1.5F, 1.1F);
    }

    // ------------------------------------------------------------------
    // Misc
    // ------------------------------------------------------------------

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Explosions caused by our own pilot's fireballs don't hurt the helicopter.
        Entity cause = source.getEntity();
        if (source.is(DamageTypeTags.IS_EXPLOSION) && cause != null && this.hasPassenger(cause)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
