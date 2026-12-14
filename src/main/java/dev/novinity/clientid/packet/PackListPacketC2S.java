package dev.novinity.clientid.packet;

import dev.novinity.clientid.ClientID;
import dev.novinity.clientid.utils.CheckUtils;
import dev.novinity.clientid.utils.PacketUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.logging.Level;

public class PackListPacketC2S {
    public static void onPackListPacket(String channel, Player player, byte[] message) {
        if (!channel.equalsIgnoreCase(ClientID.NAMESPACE + ":packlist")) return;

        String decoded = PacketUtils.decodeString(message);

        String[] packs = decoded.split(",");
        ClientID.getInstance().enabledPacks.put(player, Arrays.stream(packs).toList());

        boolean shouldLog = ClientID.getInstance().getConfig().getBoolean("logModsOnJoin", true);

        ArrayList<String> caughtPacks = new ArrayList<>();

        ArrayList<String> keywordBans = PacketUtils.retrieveListLowercase("keywordBans");
        ArrayList<String> blacklist = PacketUtils.retrieveListLowercase("blacklist");
        ArrayList<String> whitelist = PacketUtils.retrieveListLowercase("whitelist");

        if (shouldLog) ClientID.getInstance().getLogger().info(player.getName() + "'s Enabled Packs:");
        for (String pack : ClientID.getInstance().enabledPacks.get(player)) {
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
                caughtPacks.add(lowercase);
                if (shouldLog) ClientID.getInstance().getLogger().log(Level.SEVERE, "- " + pack);
            } else {
                if (shouldLog) ClientID.getInstance().getLogger().info("- " + pack);
            }
        }
        if (CheckUtils.canPlayerBypass(player)) return;

        if (!caughtPacks.isEmpty()) {
            StringBuilder kickMessage = new StringBuilder(ChatColor.RED + "Failed ClientID check.\nOne of your resource packs was deemed to be malicious.\n\n");
            kickMessage.append("\nIf this is believed to be an error, please contact the server owner.");
            player.kickPlayer(kickMessage.toString());
        }
    }
}
