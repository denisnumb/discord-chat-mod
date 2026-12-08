package com.denisnumb.discord_chat_mod.neoforge;

import com.denisnumb.discord_chat_mod.DiscordChatMod;
import com.denisnumb.discord_chat_mod.neoforge.compat.permissions.FtbRanksEvents;
import com.denisnumb.discord_chat_mod.api_impl.DiscordChatApiImpl;
import com.denisnumb.discord_chat_mod.config.configs.CommonConfig;
import com.denisnumb.discord_chat_mod.locale.LocaleStorage;
import com.denisnumb.discord_chat_mod.MinecraftEvents;
import com.denisnumb.discord_chat_mod.config.ConfigManager;
import com.denisnumb.discord_chat_mod.emoji.UnicodeEmojis;
import com.denisnumb.discord_chat_mod.neoforge.compat.vanish.NeoForgeVanishCompat;
import com.denisnumb.discord_chat_mod.neoforge.network.NeoForgePacketDistributor;
import com.denisnumb.discord_chat_mod.network.PlatformPacketDistributor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforgespi.language.IModInfo;

import static com.denisnumb.discord_chat_mod.locale.LocaleStorage.*;


@Mod(DiscordChatMod.MOD_ID)
public final class DiscordChatModNeoForge {
    public DiscordChatModNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeoForgeLocaleLoader localeLoader = new NeoForgeLocaleLoader();
        LocaleStorage.setLocaleLoader(localeLoader);
        modEventBus.addListener(localeLoader::loadLocalizationFromSetup);
        NeoForge.EVENT_BUS.register(this);
        ConfigManager.load(FMLEnvironment.getDist() == Dist.CLIENT);
        DiscordChatApiImpl.install();
        UnicodeEmojis.preloadAsync();
        PlatformPacketDistributor.setHandler(new NeoForgePacketDistributor());
        NeoForgeVanishCompat.init();
        FtbRanksEvents.init();
    }

    public static class NeoForgeLocaleLoader implements LocaleLoader{
        public void loadLocalizationFromSetup(final FMLCommonSetupEvent event) {
            loadLocalization();
        }

        public void loadLocalization() {
            ModList modList = ModList.get();
            String configLocale = CommonConfig.MOD_LOCALE.get();

            for (IModInfo modInfo : modList.getMods()){
                String namespace = modInfo.getNamespace();

                if (namespace.equals("minecraft") && !configLocale.equals("en_us")){
                    loadMinecraftLocale(configLocale);
                    continue;
                }

                loadLocaleFromResource(String.format("/assets/%s/lang/%s.json", namespace, configLocale));
            }
        }
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        MinecraftEvents.handleRegisterCommands(event.getDispatcher(), event.getBuildContext());
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        DiscordChatMod.onServerStarting(event.getServer());
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent ignored) {
        DiscordChatMod.onServerStarted();
    }

    @SubscribeEvent
    public void onServerStopped(ServerStoppedEvent ignored) {
        DiscordChatMod.onServerStopped();
    }
}
