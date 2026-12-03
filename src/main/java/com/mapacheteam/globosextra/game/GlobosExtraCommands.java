package com.mapacheteam.globosextra.game;

import com.mapacheteam.globosextra.GlobosExtra;
import com.mapacheteam.globosextra.entity.GloboEntity;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Subcomandos extra bajo /globos (se fusionan con el /globos del mod principal). */
@Mod.EventBusSubscriber(modid = GlobosExtra.CONTAINER)
public class GlobosExtraCommands {

    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("globos").requires(s -> s.hasPermission(2))
                .then(Commands.literal("link_tool").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    ItemStack st = new ItemStack(GlobosExtra.LINK_TOOL.get());
                    if (!p.getInventory().add(st)) p.drop(st, false);
                    c.getSource().sendSuccess(() -> Component.literal("Link Tool entregada"), false);
                    return 1;
                }))
                .then(Commands.literal("grow")
                        .executes(c -> grow(c.getSource(), null))
                        .then(Commands.argument("jugador", EntityArgument.player())
                                .executes(c -> grow(c.getSource(), EntityArgument.getPlayer(c, "jugador")))))
                .then(Commands.literal("end").executes(c -> {
                    for (GloboEntity g : GloboEntity.all()) g.reset();
                    for (ServerPlayer p : c.getSource().getServer().getPlayerList().getPlayers()) SeatControl.release(p);
                    c.getSource().sendSuccess(() -> Component.literal("Globos reseteados y jugadores bajados de las sillas"), false);
                    return 1;
                }))
                .then(Commands.literal("growtime")
                        .then(Commands.argument("segundos", FloatArgumentType.floatArg(1f))
                                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(new String[]{"5", "10", "15", "30", "60"}, b))
                                .executes(c -> {
                                    GloboEntity.growSeconds = FloatArgumentType.getFloat(c, "segundos");
                                    c.getSource().sendSuccess(() -> Component.literal("Tiempo de crecimiento: " + GloboEntity.growSeconds + " s"), false);
                                    return 1;
                                })))
                .then(Commands.literal("wrongtime")
                        .then(Commands.argument("segundos", FloatArgumentType.floatArg(0f))
                                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(new String[]{"0", "1", "2", "3", "5"}, b))
                                .executes(c -> {
                                    GloboEntity.wrongSeconds = FloatArgumentType.getFloat(c, "segundos");
                                    c.getSource().sendSuccess(() -> Component.literal("Crecimiento extra por respuesta mala: " + GloboEntity.wrongSeconds + " s"), false);
                                    return 1;
                                })))
                .then(Commands.literal("seatlock")
                        .then(Commands.argument("activo", BoolArgumentType.bool())
                                .executes(c -> {
                                    SeatControl.lock = BoolArgumentType.getBool(c, "activo");
                                    c.getSource().sendSuccess(() -> Component.literal("Bloqueo de silla: " + SeatControl.lock), false);
                                    return 1;
                                })))
                .then(Commands.literal("release")
                        .executes(c -> {
                            for (ServerPlayer p : c.getSource().getServer().getPlayerList().getPlayers()) SeatControl.release(p);
                            return 1;
                        })
                        .then(Commands.argument("jugador", EntityArgument.player())
                                .executes(c -> {
                                    SeatControl.release(EntityArgument.getPlayer(c, "jugador"));
                                    return 1;
                                }))));
    }

    private static int grow(net.minecraft.commands.CommandSourceStack src, ServerPlayer target) {
        int n = CommonEvents.grow(target);
        src.sendSuccess(() -> Component.literal(n + " globo(s) creciendo"), false);
        return n;
    }
}
