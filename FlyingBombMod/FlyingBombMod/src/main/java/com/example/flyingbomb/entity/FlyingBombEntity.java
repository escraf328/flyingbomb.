package com.example.flyingbomb.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Bomba voladora: persigue al jugador, se le pega en la cabeza y explota en 5 segundos
 * si el jugador no pulsa ESPACIO 15 veces.
 */
public class FlyingBombEntity extends Monster {

    // ====== AJUSTES (cámbialos a tu gusto) ======
    public static final int REQUIRED_PRESSES = 15;   // pulsaciones de espacio necesarias
    public static final int FUSE_TICKS = 100;        // 100 ticks = 5 segundos
    public static final float DAMAGE = 14.0F;        // 14 = 7 corazones
    private static final double ACCEL = 0.03D;       // velocidad de persecución
    private static final double DETECT_RANGE = 40.0D;
    // ============================================

    private static final EntityDataAccessor<Integer> ATTACHED_ID =
            SynchedEntityData.defineId(FlyingBombEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PRESSES_LEFT =
            SynchedEntityData.defineId(FlyingBombEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FUSE =
            SynchedEntityData.defineId(FlyingBombEntity.class, EntityDataSerializers.INT);

    public FlyingBombEntity(EntityType<? extends FlyingBombEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.FOLLOW_RANGE, DETECT_RANGE);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ATTACHED_ID, -1);
        this.entityData.define(PRESSES_LEFT, REQUIRED_PRESSES);
        this.entityData.define(FUSE, FUSE_TICKS);
    }

    @Override
    protected void registerGoals() {
        // Sin IA de vanilla: el movimiento se controla en tick().
    }

    public int getAttachedId() {
        return this.entityData.get(ATTACHED_ID);
    }

    public boolean isAttached() {
        return getAttachedId() != -1;
    }

    public int getFuse() {
        return this.entityData.get(FUSE);
    }

    public int getPressesLeft() {
        return this.entityData.get(PRESSES_LEFT);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide) {
            if (isAttached()) {
                this.level().addParticle(ParticleTypes.SMOKE,
                        getX() + (random.nextDouble() - 0.5D) * 0.5D, getY() + 0.9D,
                        getZ() + (random.nextDouble() - 0.5D) * 0.5D, 0, 0.02D, 0);
            }
            return;
        }

        if (isAttached()) {
            tickAttached();
        } else {
            tickChase();
        }
    }

    private void tickChase() {
        Player target = this.level().getNearestPlayer(getX(), getY(), getZ(), DETECT_RANGE,
                EntitySelector.NO_CREATIVE_OR_SPECTATOR);
        if (target == null) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
            return;
        }

        Vec3 goal = target.getEyePosition().add(0, 0.6D, 0);
        Vec3 to = goal.subtract(this.position());
        if (to.length() < 1.6D) {
            attach(target);
            return;
        }

        Vec3 dir = to.normalize();
        Vec3 motion = this.getDeltaMovement().add(dir.scale(ACCEL));
        if (this.horizontalCollision) {
            motion = motion.add(0, 0.1D, 0);
        }
        this.setDeltaMovement(motion);
        this.setYRot((float) (Math.toDegrees(Math.atan2(-dir.x, dir.z))));
        this.yBodyRot = this.getYRot();
    }

    private void tickAttached() {
        Player player = getAttachedPlayer();
        if (player == null || !player.isAlive() || player.isSpectator()) {
            this.discard();
            return;
        }

        this.setDeltaMovement(Vec3.ZERO);
        this.setPos(player.getX(), player.getY() + player.getBbHeight() + 0.1D, player.getZ());

        int fuse = getFuse() - 1;
        this.entityData.set(FUSE, fuse);

        if (fuse % 10 == 0) {
            this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.TNT_PRIMED,
                    SoundSource.HOSTILE, 0.6F, 1.0F + (FUSE_TICKS - fuse) / 100.0F);
        }
        if (fuse % 5 == 0) {
            sendHint(player);
        }
        if (fuse <= 0) {
            explode(player);
        }
    }

    private Player getAttachedPlayer() {
        if (!isAttached()) return null;
        var e = this.level().getEntity(getAttachedId());
        return e instanceof Player p ? p : null;
    }

    private void attach(Player player) {
        this.entityData.set(ATTACHED_ID, player.getId());
        this.entityData.set(PRESSES_LEFT, REQUIRED_PRESSES);
        this.entityData.set(FUSE, FUSE_TICKS);
        this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.TNT_PRIMED,
                SoundSource.HOSTILE, 1.5F, 1.0F);
        sendHint(player);
    }

    private void sendHint(Player player) {
        float seconds = Math.max(0, getFuse()) / 20.0F;
        player.displayClientMessage(Component.literal(
                String.format("¡Pulsa ESPACIO! Faltan %d  (%.1fs)", getPressesLeft(), seconds)), true);
    }

    /** Llamado desde el servidor cuando el jugador pulsa espacio. */
    public void pressSpace(ServerPlayer player) {
        if (!isAttached() || getAttachedId() != player.getId()) return;

        int left = getPressesLeft() - 1;
        this.entityData.set(PRESSES_LEFT, left);
        this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.ARROW_HIT_PLAYER,
                SoundSource.HOSTILE, 0.5F, 1.2F);

        if (left <= 0) {
            disarm(player);
        } else {
            sendHint(player);
        }
    }

    private void disarm(ServerPlayer player) {
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.4D, getZ(), 15, 0.3D, 0.3D, 0.3D, 0.05D);
        }
        this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_LEVELUP,
                SoundSource.HOSTILE, 0.7F, 1.5F);
        player.displayClientMessage(Component.literal("¡Bomba desactivada!"), true);
        this.discard();
    }

    private void explode(Player player) {
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(), getZ(), 1, 0, 0, 0, 0);
        }
        this.level().playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE,
                SoundSource.HOSTILE, 4.0F, 1.0F);
        player.hurt(this.damageSources().explosion(this, this), DAMAGE);
        this.discard();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Mientras está pegada solo se quita con ESPACIO.
        if (isAttached() && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean isPushable() {
        return !isAttached();
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !isAttached();
    }
}
