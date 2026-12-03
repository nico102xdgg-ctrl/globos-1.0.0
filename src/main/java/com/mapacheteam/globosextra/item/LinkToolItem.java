package com.mapacheteam.globosextra.item;

import com.mapacheteam.globosextra.block.PilarBlock;
import com.mapacheteam.globosextra.entity.GloboEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Palo de enlace. Clic derecho en un bloque pilar y en un globo (en cualquier orden) = el globo queda atado a la
 * punta del pilar. Shift + clic derecho en el globo lo desata.
 */
public class LinkToolItem extends Item {
    private static final class Sel { BlockPos pilar; UUID globo; }
    private static final Map<UUID, Sel> SEL = new HashMap<>();

    public LinkToolItem(Properties p) {
        super(p);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    public static boolean holding(Player p) {
        return p.getMainHandItem().getItem() instanceof LinkToolItem || p.getOffhandItem().getItem() instanceof LinkToolItem;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        if (ctx.getPlayer() != null && level.getBlockState(pos).getBlock() instanceof PilarBlock) {
            return clickPilar(ctx.getPlayer(), level, pos);
        }
        return super.useOn(ctx);
    }

    public static InteractionResult clickPilar(Player p, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel sl)) return InteractionResult.SUCCESS;
        Sel s = SEL.computeIfAbsent(p.getUUID(), k -> new Sel());
        s.pilar = pos.immutable();
        msg(p, "Pilar seleccionado. Ahora tocá el globo.");
        tryLink(p, s, sl);
        return InteractionResult.SUCCESS;
    }

    public static InteractionResult clickGlobo(Player p, GloboEntity g) {
        if (!(p.level() instanceof ServerLevel sl)) return InteractionResult.SUCCESS;
        if (p.isShiftKeyDown()) {
            g.unlink();
            SEL.remove(p.getUUID());
            msg(p, "Globo desenlazado");
            return InteractionResult.SUCCESS;
        }
        Sel s = SEL.computeIfAbsent(p.getUUID(), k -> new Sel());
        s.globo = g.getUUID();
        msg(p, "Globo seleccionado. Ahora tocá el pilar.");
        tryLink(p, s, sl);
        return InteractionResult.SUCCESS;
    }

    private static void tryLink(Player p, Sel s, ServerLevel sl) {
        if (s.pilar == null || s.globo == null) return;
        Entity e = sl.getEntity(s.globo);
        if (e instanceof GloboEntity g) {
            g.link(s.pilar);
            msg(p, "Globo enlazado a la punta del pilar");
        } else {
            msg(p, "No encuentro ese globo, tocalo de nuevo");
        }
        SEL.remove(p.getUUID());
    }

    private static void msg(Player p, String s) {
        p.displayClientMessage(Component.literal(s), true);
    }
}
