package com.mapacheteam.globosextra.game;

import com.mapacheteam.globosextra.GlobosExtra;
import com.mapacheteam.globosextra.entity.GloboEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Se entera de cuándo el jugador escogido (/globos ask) termina de responder, mirando las sesiones de pregunta del
 * mod principal (LooseAsk.SESSIONS; Session.result: 0 = sin responder, 1 = bien, 2 = mal / se acabó el tiempo).
 * Se hace por reflexión porque el mod principal va compilado aparte; si algo no existe, simplemente no hace nada.
 */
@Mod.EventBusSubscriber(modid = GlobosExtra.CONTAINER)
public class AnswerWatch {
    private static boolean broken;
    private static Field sessions, result;
    /** Última sesión vista y su resultado, por jugador. */
    private static final Map<UUID, Object[]> SEEN = new HashMap<>();

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || broken) return;
        try {
            if (sessions == null) {
                Class<?> la = Class.forName("com.mapacheteam.globos.game.LooseAsk");
                sessions = la.getDeclaredField("SESSIONS");
                sessions.setAccessible(true);
                result = Class.forName("com.mapacheteam.globos.game.LooseAsk$Session").getDeclaredField("result");
                result.setAccessible(true);
            }
            Map<?, ?> map = (Map<?, ?>) sessions.get(null);
            if (map == null || map.isEmpty()) { SEEN.clear(); return; }
            SEEN.keySet().removeIf(id -> !map.containsKey(id));
            for (Map.Entry<?, ?> en : new ArrayList<>(map.entrySet())) {
                UUID id = (UUID) en.getKey();
                Object session = en.getValue();
                int res = result.getInt(session);
                Object[] prev = SEEN.get(id);
                int prevRes = (prev != null && prev[0] == session) ? (Integer) prev[1] : 0;
                SEEN.put(id, new Object[]{session, res});
                if (prevRes == 0 && res != 0) {
                    ServerPlayer p = e.getServer().getPlayerList().getPlayer(id);
                    if (p != null) answered(p, res == 1);
                }
            }
        } catch (Throwable t) {
            broken = true; // el mod principal no tiene esa estructura: no molestamos más
        }
    }

    private static void answered(ServerPlayer p, boolean correct) {
        for (GloboEntity g : GloboEntity.all()) {
            if (g.seatedPlayer() == p) g.answered(correct);
        }
    }
}
