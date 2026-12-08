package com.denisnumb.discord_chat_mod.neoforge.compat.permissions;

import com.denisnumb.discord_chat_mod.compat.permissions.FtbRanksCompat;
import com.mojang.logging.LogUtils;
import dev.ftb.mods.ftbranks.api.neoforge.FTBRanksEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

public final class FtbRanksEvents {
    private FtbRanksEvents() {}

    public static void init() {
        if (!ModList.get().isLoaded("ftbranks"))
            return;

        try {
            register();
        } catch (LinkageError e) {
            LogUtils.getLogger().error("Could not register FTB Ranks event handlers", e);
        }
    }

    private static void register() {
        NeoForge.EVENT_BUS.addListener(FTBRanksEvent.PlayerAdded.class, event -> {
            var data = event.getEventData();
            FtbRanksCompat.onRankChanged(data.player().id(), data.rank().getId(), true);
        });
        NeoForge.EVENT_BUS.addListener(FTBRanksEvent.PlayerRemoved.class, event -> {
            var data = event.getEventData();
            FtbRanksCompat.onRankChanged(data.player().id(), data.rank().getId(), false);
        });
    }
}
