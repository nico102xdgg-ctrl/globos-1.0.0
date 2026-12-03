package com.mapacheteam.globosextra.entity;

import com.mapacheteam.globosextra.block.SillaBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/** Asiento invisible sobre el bloque silla. Se borra solo cuando nadie lo usa o cuando rompen la silla. */
public class SeatEntity extends Entity {
    private static final double FEET_Y = 0.26;  // pies del jugador: asiento (14 px = 0.875) menos 10 px de la pierna sentada (0.625)
    private static final double BACK = 0.16;    // corrido hacia el respaldo

    private BlockPos chair;
    private Direction facing = Direction.NORTH;

    public SeatEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void setup(BlockPos pos, Direction f) {
        this.chair = pos.immutable();
        this.facing = f;
        moveTo(pos.getX() + 0.5 - f.getStepX() * BACK, pos.getY() + FEET_Y, pos.getZ() + 0.5 - f.getStepZ() * BACK, f.toYRot(), 0f);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (chair == null || getPassengers().isEmpty() || !(level().getBlockState(chair).getBlock() instanceof SillaBlock)) {
            discard();
            return;
        }
        for (Entity p : getPassengers()) p.setYBodyRot(getYRot());
    }

    @Override
    protected void positionRider(Entity p, MoveFunction cb) {
        if (hasPassenger(p)) cb.accept(p, getX(), getY(), getZ());
    }

    @Override
    public void onPassengerTurned(Entity p) {
        p.setYBodyRot(getYRot());
        float d = Mth.wrapDegrees(p.getYRot() - getYRot());
        float c = Mth.clamp(d, -105f, 105f);
        p.yRotO += c - d;
        p.setYRot(p.getYRot() + c - d);
        p.setYHeadRot(p.getYRot());
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().isEmpty();
    }

    /** Al bajarte quedás parado delante de la silla (no adentro del bloque). */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity p) {
        if (chair != null) {
            Vec3 v = new Vec3(chair.getX() + 0.5 + facing.getStepX(), chair.getY(), chair.getZ() + 0.5 + facing.getStepZ());
            if (level().noCollision(p, p.getBoundingBox().move(v.subtract(p.position())))) return v;
        }
        return super.getDismountLocationForPassenger(p);
    }

    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
