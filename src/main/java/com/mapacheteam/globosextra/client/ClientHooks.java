package com.mapacheteam.globosextra.client;

import com.mapacheteam.globosextra.item.LinkToolItem;
import net.minecraft.client.Minecraft;

/** Clase solo-cliente: se llama únicamente desde código que corre en el cliente. */
public final class ClientHooks {
    private ClientHooks() {}

    public static boolean holdingLinkTool() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && LinkToolItem.holding(mc.player);
    }
}
