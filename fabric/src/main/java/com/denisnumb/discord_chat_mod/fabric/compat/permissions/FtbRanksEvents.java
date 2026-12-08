package com.denisnumb.discord_chat_mod.fabric.compat.permissions;

import com.denisnumb.discord_chat_mod.compat.permissions.FtbRanksCompat;
import com.mojang.logging.LogUtils;
import dev.ftb.mods.ftbranks.api.fabric.FTBRanksEvents;
import net.fabricmc.loader.api.FabricLoader;

public final class FtbRanksEvents {
    private FtbRanksEvents() {}

    public static void init() {
        if (!FabricLoader.getInstance().isModLoaded("ftbranks"))
            return;

        try {
            register();
        } catch (LinkageError e) {
            LogUtils.getLogger().error("Could not register FTB Ranks event handlers", e);
        }
    }

    private static void register() {
        FTBRanksEvents.PLAYER_ADDED_TO_RANK.register(event ->
                FtbRanksCompat.onRankChanged(event.player().id(), event.rank().getId(), true));
        FTBRanksEvents.PLAYER_REMOVED_FROM_RANK.register(event ->
                FtbRanksCompat.onRankChanged(event.player().id(), event.rank().getId(), false));
    }
}
