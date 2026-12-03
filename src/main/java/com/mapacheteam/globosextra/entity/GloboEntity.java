package com.mapacheteam.globosextra.entity;

import com.mapacheteam.globosextra.block.PilarBlock;
import com.mapacheteam.globosextra.client.ClientHooks;
import com.mapacheteam.globosextra.item.LinkToolItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.joml.Vector3f;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Globo (modelo globo_geo). Tamaño 1.0 = máximo (cubo de 26 px, como la captura final).
 * Atado a la punta de un bloque pilar, inclinado, se mece en infinito (8) y crece cuando hay alguien
 * sentado en una silla cerca del pilar.
 */
public class GloboEntity extends BaseEntity {
    public static final float MIN_SIZE = 0.30f;
    public static float growSeconds = 20f;
    /** Cuánto "tiempo" de crecimiento se suma de golpe cuando el jugador responde mal (segundos). */
    public static float wrongSeconds = 1f;
    /** Radio (en bloques) alrededor del pilar donde cuenta una silla ocupada. */
    public static double seatRadius = 6.0;

    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(GloboEntity.class, EntityDataSerializers.FLOAT);
    private static final Set<GloboEntity> ALL = Collections.newSetFromMap(new IdentityHashMap<>());

    private BlockPos pilarPos;
    private boolean growing;
    public float renderSize = MIN_SIZE, renderSizeO = MIN_SIZE; // solo cliente (suavizado)
    /** Solo cliente: hacia dónde se inclina (grados, 0 = sur); apunta al lado contrario de la silla más cercana. */
    public float leanYaw, leanYawO;
    private boolean leanInit;

    public GloboEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    public static List<GloboEntity> all() { return new ArrayList<>(ALL); }

    @Override protected boolean solid() { return false; }

    @Override
    protected void defineSynchedData() {
        entityData.define(SIZE, MIN_SIZE);
    }

    public float getSize() { return entityData.get(SIZE); }
    public void setSize(float s) { entityData.set(SIZE, Mth.clamp(s, MIN_SIZE, 1f)); }
    public boolean isGrowing() { return growing; }

    /** El globo solo se puede tocar (y estorbar) cuando llevas el palo de enlace. */
    @Override
    public boolean isPickable() {
        return !level().isClientSide || ClientHooks.holdingLinkTool();
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(2.5);
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (!level().isClientSide) ALL.add(this);
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        ALL.remove(this);
    }

    public static Vec3 tipOf(BlockPos p) {
        return new Vec3(p.getX() + 0.5, p.getY() + PilarBlock.TIP_Y, p.getZ() + 0.5 + PilarBlock.TIP_Z);
    }

    public void link(BlockPos p) {
        pilarPos = p.immutable();
        setYRot(0f);
        this.yRotO = 0f;
        snapToTip();
        growing = false;
        setSize(MIN_SIZE);
    }

    public void unlink() {
        pilarPos = null;
        growing = false;
    }

    private void snapToTip() {
        Vec3 t = tipOf(pilarPos);
        if (position().distanceToSqr(t) > 1.0E-6) setPos(t.x, t.y, t.z);
    }

    /** Jugador sentado en alguna silla cerca del pilar de este globo. */
    public Player seatedPlayer() {
        if (pilarPos == null) return null;
        for (SeatEntity s : level().getEntitiesOfClass(SeatEntity.class, new AABB(pilarPos).inflate(seatRadius))) {
            if (s.getFirstPassenger() instanceof Player p) return p;
        }
        return null;
    }

    public boolean startGrow() {
        if (seatedPlayer() == null) return false;
        growing = true;
        return true;
    }

    /**
     * El jugador sentado terminó de responder: el globo deja de crecer. Si falló, crece de golpe como si
     * hubiera pasado {@link #wrongSeconds} segundo(s) más.
     */
    public void answered(boolean correct) {
        if (!growing) return;
        growing = false;
        if (!correct) {
            float step = (1f - MIN_SIZE) / Math.max(1f, growSeconds);
            setSize(getSize() + step * wrongSeconds);
            if (getSize() >= 1f) burst();
        }
    }

    /** Llegó al máximo: explota (sonido y partículas de vanilla, sin romper bloques) y el globo desaparece. */
    private void burst() {
        growing = false;
        if (level() instanceof ServerLevel sl) {
            double x = getX(), y = getY() + 0.9, z = getZ();
            sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 1, 0, 0, 0, 0);
            sl.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 25, 0.7, 0.7, 0.7, 0.1);
            sl.sendParticles(ParticleTypes.POOF, x, y, z, 40, 0.8, 0.8, 0.8, 0.12);
            sl.sendParticles(new DustParticleOptions(new Vector3f(0.85f, 0.1f, 0.1f), 2.5f), x, y, z, 60, 0.8, 0.8, 0.8, 0.05);
            sl.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 4.0f, 0.9f + random.nextFloat() * 0.2f);
        }
        discard();
    }

    public void reset() {
        growing = false;
        setSize(MIN_SIZE);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            renderSizeO = renderSize;
            if (getSize() < renderSize - 0.3f) renderSize = getSize(); // explotó: desaparece de golpe
            else renderSize += (getSize() - renderSize) * 0.2f;
            updateLean();
            return;
        }
        if (pilarPos != null && level().isLoaded(pilarPos)) {
            if (level().getBlockState(pilarPos).getBlock() instanceof PilarBlock) snapToTip();
            else unlink(); // rompieron el pilar
        }
        if (growing) {
            if (seatedPlayer() == null) {
                growing = false; // si se levanta, deja de crecer
            } else {
                float step = (1f - MIN_SIZE) / Math.max(1f, growSeconds * 20f);
                setSize(getSize() + step);
                if (getSize() >= 1f) burst();
            }
        }
    }

    /** Cliente: se inclina alejándose de la silla más cercana (así se ve el globo estirando la cuerda). */
    private void updateLean() {
        leanYawO = leanYaw;
        float target = -getYRot();
        if (tickCount % 10 == 0 || !leanInit) {
            SeatEntity best = null;
            double bd = Double.MAX_VALUE;
            for (SeatEntity se : level().getEntitiesOfClass(SeatEntity.class, getBoundingBox().inflate(seatRadius))) {
                double d = se.distanceToSqr(this);
                if (d < bd) { bd = d; best = se; }
            }
            if (best != null) {
                double dx = getX() - best.getX(), dz = getZ() - best.getZ();
                if (dx * dx + dz * dz > 1.0E-4) leanTarget = (float) Math.toDegrees(Math.atan2(dx, dz));
                else leanTarget = target;
            } else {
                leanTarget = target;
            }
        }
        if (!leanInit) { leanYaw = leanYawO = leanTarget; leanInit = true; }
        leanYaw = Mth.rotLerp(0.1f, leanYaw, leanTarget);
    }
    private float leanTarget;

    @Override
    public InteractionResult interact(Player p, InteractionHand hand) {
        if (holdingTool(p)) return LinkToolItem.clickGlobo(p, this);
        return InteractionResult.PASS;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        pilarPos = tag.contains("PilarPos") ? BlockPos.of(tag.getLong("PilarPos")) : null;
        growing = tag.getBoolean("Growing");
        if (tag.contains("Size")) {
            setSize(tag.getFloat("Size"));
            renderSize = renderSizeO = getSize();
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (pilarPos != null) tag.putLong("PilarPos", pilarPos.asLong());
        tag.putBoolean("Growing", growing);
        tag.putFloat("Size", getSize());
    }
}
