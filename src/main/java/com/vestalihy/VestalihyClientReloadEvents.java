package com.vestalihy;

import com.vestalihy.client.ballistics.BallisticProfileReloadListener;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

public final class VestalihyClientReloadEvents {
    private VestalihyClientReloadEvents() {
    }

    public static void onClientReload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(BallisticProfileReloadListener.INSTANCE);
    }
}
