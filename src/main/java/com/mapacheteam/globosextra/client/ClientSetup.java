package com.mapacheteam.globosextra.client;

import com.mapacheteam.globosextra.GlobosExtra;
import com.mapacheteam.globosextra.entity.SeatEntity;
import com.mapacheteam.globosextra.item.PlaceEggItem;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.client.renderer.entity.NoopRenderer;

public class ClientSetup {

    @Mod.EventBusSubscriber(modid = GlobosExtra.CONTAINER, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBus {
        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(GlobosExtra.SEAT.get(), NoopRenderer::new);
            e.registerEntityRenderer(GlobosExtra.GLOBO.get(), GloboRenderer::new);
        }

        @SubscribeEvent
        public static void colors(RegisterColorHandlersEvent.Item e) {
            e.register((stack, tint) -> ((PlaceEggItem) stack.getItem()).getColor(tint),
                    GlobosExtra.GLOBO_HUEVO.get());
        }
    }

    /** Quita el mensaje "Pulsa Shift para bajarte" al sentarte en la silla (sentarse custom, sin aviso). */
    @Mod.EventBusSubscriber(modid = GlobosExtra.CONTAINER, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeBus {
        private static Entity last;
        private static int ticks;

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent e) {
            if (e.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) { last = null; return; }
            Entity v = mc.player.getVehicle();
            if (v instanceof SeatEntity) {
                if (v != last) ticks = 10;
                last = v;
                if (ticks-- > 0) mc.gui.setOverlayMessage(Component.empty(), false);
            } else {
                last = null;
            }
        }
    }
}
