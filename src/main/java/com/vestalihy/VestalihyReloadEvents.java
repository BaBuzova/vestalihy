package com.vestalihy;

import com.vestalihy.client.ballistics.BallisticProfileReloadListener;
import net.neoforged.neoforge.event.AddReloadListenerEvent;

public final class VestalihyReloadEvents {
    private VestalihyReloadEvents() {
    }

    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(BallisticProfileReloadListener.INSTANCE);
    }
}
