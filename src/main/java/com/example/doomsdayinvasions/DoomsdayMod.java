package com.example.doomsdayinvasions;

import net.fabricmc.api.ModInitializer;

public final class DoomsdayMod implements ModInitializer {
    public static final String MOD_ID = "doomsday_invasions";

    @Override
    public void onInitialize() {
        ModItems.init();
        InvasionManager.init();
        ModCommands.init();
    }
}
