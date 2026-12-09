package dev.novinity.clientid.listener;

import dev.novinity.clientid.ClientID;
import dev.novinity.clientid.records.*;
import dev.novinity.clientid.config.ConfigManager;
import dev.novinity.clientid.records.ModCheckC2SPayload;
import dev.novinity.clientid.records.ModListC2SPayload;
import dev.novinity.clientid.records.PackListC2SPayload;
import dev.novinity.clientid.records.VersionC2SPayload;
import dev.novinity.clientid.utils.CheckUtils;
import dev.novinity.clientid.utils.Version;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Arrays;

@Environment(EnvType.SERVER)
public class PacketListeners {
    public static void Register() {
        ServerPlayNetworking.registerGlobalReceiver(ModCheckC2SPayload.ID, (payload, ctx) -> {
            ServerPlayer player = ctx.player();
            ClientID.modConfirmed.put(player, true);
        });

        ServerPlayNetworking.registerGlobalReceiver(ModListC2SPayload.ID, (payload, ctx) -> {
            ServerPlayer player = ctx.player();

            String s = payload.list();

            if (s == null || s.isEmpty()) return;

            String[] mods = s.split(",");

            if (mods.length < 5) return;
            boolean f = false;
            for (String mod : mods) {
                if (mod.equals("clientid")) {
                    f = true;
                    break;
                }
            }
            if (!f) return;

            ClientID.modLists.put(player, Arrays.stream(mods).toList());

            if (ClientID.isPlayerBypassed(player)) return;

            ArrayList<String> bannedMods = CheckUtils.CheckIllicitMods(player);

            if (!bannedMods.isEmpty()) {
                StringBuilder kickMessage = new StringBuilder("Failed ClientID check.\nThe following mods must be removed to play:\n\n");
                for (String mod : bannedMods) {
                    kickMessage.append(mod).append("\n");
                }
                kickMessage.append("\nIf this is believed to be an error, please contact the server owner.");
                player.connection.disconnect(Component.literal(kickMessage.toString()).withColor(0xFF5555));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(PackListC2SPayload.ID, (payload, ctx) -> {
            ServerPlayer player = ctx.player();

            String s = payload.list();

            String[] packs = s.split(",");
            ClientID.packLists.put(player, Arrays.stream(packs).toList());

            ArrayList<String> bannedPacks = new ArrayList<>();

            ArrayList<String> keywordBans = new ArrayList<>() {{
                for (String s : ConfigManager.CONFIG.keywordBans) {
                    add(s.toLowerCase());
                }
            }};
            ArrayList<String> blacklist = new ArrayList<>() {{
                for (String s : ConfigManager.CONFIG.blacklist) {
                    add(s.toLowerCase());
                }
            }};
            ArrayList<String> whitelist = new ArrayList<>() {{
                for (String s : ConfigManager.CONFIG.whitelist) {
                    add(s.toLowerCase());
                }
            }};

            if (ConfigManager.CONFIG.logModsOnJoin) ClientID.LOGGER.info(player.getName() + "'s Enabled Packs:");
            for (String pack : ClientID.packLists.get(player)) {
                String lowercase = pack.toLowerCase();
                boolean illicit = false;
                if (!whitelist.contains(lowercase)) {
                    if (blacklist.contains(lowercase)) {
                        illicit = true;
                    } else {
                        for (String st : keywordBans) {
                            if (lowercase.contains(st)) {
                                illicit = true;
                            }
                        }
                    }
                }
                if (illicit) {
                    bannedPacks.add(lowercase);
                    if (ConfigManager.CONFIG.logModsOnJoin) ClientID.LOGGER.error("- " + pack);
                } else {
                    if (ConfigManager.CONFIG.logModsOnJoin) ClientID.LOGGER.info("- " + pack);
                }
            }

            if (ClientID.isPlayerBypassed(player)) return;

            if (!bannedPacks.isEmpty()) {
                StringBuilder kickMessage = new StringBuilder("Failed ClientID check.\nOne of your resource packs was deemed to be malicious.\n\n");
                kickMessage.append("\nIf this is believed to be an error, please contact the server owner.");

                player.connection.disconnect(Component.literal(kickMessage.toString()).withColor(0xFF5555));
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(VersionC2SPayload.ID, (payload, ctx) -> {
            ServerPlayer player = ctx.player();
            if (ClientID.isPlayerBypassed(player)) return;

            String s = payload.version();
            try {
                Version version = Version.fromString(s);
                if (version == null) {
                    throw new NullPointerException("Version failed to convert.");
                }

                if (ClientID.clientMinimumVersion.compareTo(version) > 0) {
                    player.connection.disconnect(Component.literal("The minimum version of ClientID required to join this server is "
                            + ClientID.clientMinimumVersion.toString()).withColor(0xFF5555));
                } else {
                    ClientID.versionConfirmed.put(player, true);
                }
            } catch (Exception e) {
                player.connection.disconnect(Component.literal("Failed to receive ClientID version.").withColor(0xFF5555));
            }
        });
    }
}
