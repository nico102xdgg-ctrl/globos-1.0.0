package com.mapacheteam.globosextra.game;

import com.mapacheteam.globosextra.GlobosExtra;
import com.mapacheteam.globosextra.entity.GloboEntity;
import com.mapacheteam.globosextra.entity.SeatEntity;
import net.minecraft.world.entity.player.Player;
import com.mojang.brigadier.ParseResults;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GlobosExtra.CONTAINER)
public class CommonEvents {

    /** Engancha los comandos del mod Los Globos sin tocarlo: ask = crece, start/reset/end = vuelve al tamaño inicial. */
    @SubscribeEvent
    public static void onCommand(CommandEvent e) {
        ParseResults<CommandSourceStack> pr = e.getParseResults();
        String in = pr.getReader().getString().trim();
        if (in.startsWith("/")) in = in.substring(1);
        String[] t = in.split("\\s+");
        if (t.length < 2 || !t[0].equals("globos")) return;
        CommandSourceStack src = pr.getContext().getSource();
        if (!src.hasPermission(2)) return;
        MinecraftServer server = src.getServer();
        switch (t[1]) {
            case "ask" -> {
                ServerPlayer target = null;
                for (int i = 2; i < t.length && target == null; i++) target = server.getPlayerList().getPlayerByName(t[i]);
                grow(target);
            }
            case "start", "reset", "end" -> {
                for (GloboEntity g : GloboEntity.all()) g.reset();
                if (!t[1].equals("start")) {
                    for (ServerLevel l : server.getAllLevels())
                        for (ServerPlayer p : l.players()) SeatControl.release(p);
                }
            }
            default -> {}
        }
    }

    public static int grow(ServerPlayer target) {
        int n = 0;
        for (GloboEntity g : GloboEntity.all()) {
            Player pl = g.seatedPlayer();
            if (!(pl instanceof ServerPlayer sp)) continue;
            if (target != null && sp != target) continue;
            if (g.startGrow()) n++;
        }
        return n;
    }

    /** No te puedes bajar de la silla (Shift) mientras el bloqueo esté activo. */
    @SubscribeEvent
    public static void onMount(EntityMountEvent e) {
        if (!e.isDismounting() || e.getLevel().isClientSide()) return;
        Entity who = e.getEntityMounting(), veh = e.getEntityBeingMounted();
        if (who instanceof ServerPlayer p && veh instanceof SeatEntity s
                && SeatControl.lock && !SeatControl.allow && p.isAlive() && !s.isRemoved()) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) SeatControl.release(p);
    }
}
