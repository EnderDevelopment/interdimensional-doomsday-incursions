package com.example.doomsdayinvasions;

import net.minecraft.server.MinecraftServer;

/** Global doomsday state. */
public final class DoomsdayConfig {
    /** Once true, the dimensions are fused and no more incursions happen. */
    public static boolean fused = false;

    private DoomsdayConfig() {
    }

    public static void resetInvasions() {
        InvasionManager.stopAllInvasions();
    }

    public static void serverStarting(MinecraftServer server) {
        // fusion state resets per server start (kept simple on purpose)
        fused = false;
    }
}
