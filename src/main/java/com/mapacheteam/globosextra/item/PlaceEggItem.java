package com.mapacheteam.globosextra.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

/** "Huevo" que coloca la entidad mirando al jugador y con la rotación ajustada a una rejilla (se queda quieta). */
public class PlaceEggItem extends Item {
    private final Supplier<? extends EntityType<?>> type;
    private final int bg, fg;
    private final float snap;

    public PlaceEggItem(Supplier<? extends EntityType<?>> type, int bg, int fg, float snap, Properties props) {
        super(props);
        this.type = type;
        this.bg = bg;
        this.fg = fg;
        this.snap = snap;
    }

    public int getColor(int tint) {
        return tint == 0 ? bg : fg;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!(level instanceof ServerLevel sl)) return InteractionResult.SUCCESS;
        BlockPos pos = ctx.getClickedPos();
        BlockState st = level.getBlockState(pos);
        BlockPos at = st.getCollisionShape(level, pos).isEmpty() ? pos : pos.relative(ctx.getClickedFace());
        Entity e = type.get().create(sl);
        if (e == null) return InteractionResult.FAIL;
        float yaw = Math.round((ctx.getRotation() + 180f) / snap) * snap;
        e.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0f);
        sl.addFreshEntity(e);
        if (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().instabuild) ctx.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
}
