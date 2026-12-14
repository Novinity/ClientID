package dev.novinity.clientid.utils;

import dev.novinity.clientid.ClientID;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class CheckUtils {
    public static ArrayList<String> CheckIllicitMods(Player player) {
        ArrayList<String> bannedMods = new ArrayList<>();

        ArrayList<String> keywordBans = PacketUtils.retrieveListLowercase("keywordBans");
        ArrayList<String> blacklist = PacketUtils.retrieveListLowercase("blacklist");
        ArrayList<String> whitelist = PacketUtils.retrieveListLowercase("whitelist");

        boolean shouldLog = ClientID.getInstance().getConfig().getBoolean("logModsOnJoin", true);

        for (String mod : ClientID.getInstance().installedMods.get(player)) {
            String lowercase = mod.toLowerCase();
            boolean illicit = false;
            if (!whitelist.contains(lowercase)) {
                if (blacklist.contains(lowercase)) {
                    illicit = true;
                    continue;
                } else {
                    for (String st : keywordBans) {
                        if (!lowercase.contains(st)) continue;
                        illicit = true;
                    }
                }
            }
            if (illicit) {
                bannedMods.add(lowercase);
                if (shouldLog) ClientID.getInstance().getLogger().log(Level.SEVERE, "- " + mod);
            } else {
                if (shouldLog) ClientID.getInstance().getLogger().info("- " + mod);
            }
        }

        return bannedMods;
    }

    public static boolean canPlayerBypass(Player player) {
        List<String> bypassedPlayers = ClientID.getInstance().getConfig().getStringList("playerBypass");
        boolean reverse = ClientID.getInstance().getConfig().getBoolean("reversePlayerBypass", false);
        for (String s : bypassedPlayers) {
            if (player.getName().equalsIgnoreCase(s)) {
                return !reverse;
            }
        }
        return reverse;
    }
}
