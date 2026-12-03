package com.mapacheteam.globosextra.game;

import com.mapacheteam.globosextra.entity.SeatEntity;
import net.minecraft.server.level.ServerPlayer;

public final class SeatControl {
    /** true = nadie se puede bajar de la silla con Shift (solo con /globos release o al terminar la partida). */
    public static boolean lock = true;
    static boolean allow = false;

    private SeatControl() {}

    public static void release(ServerPlayer p) {
        if (p.getVehicle() instanceof SeatEntity) {
            allow = true;
            try { p.stopRiding(); } finally { allow = false; }
        }
    }
}
