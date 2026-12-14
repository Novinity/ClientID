package dev.novinity.clientid.packet;

import dev.novinity.clientid.ClientID;
import dev.novinity.clientid.utils.CheckUtils;
import dev.novinity.clientid.utils.PacketUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;

public class ModListPacketC2S {
    public static void onModListPacket(String channel, Player player, byte[] message) {
        if (!channel.equalsIgnoreCase(ClientID.NAMESPACE + ":modlist")) return;
        if (message.length == 0) return;

        String decoded = PacketUtils.decodeString(message);
        if (decoded.isEmpty()) return;

        String[] mods = decoded.split(",");

        if (mods.length < 5) return;

        ClientID.getInstance().installedMods.put(player, Arrays.stream(mods).toList());

        ArrayList<String> bannedMods = CheckUtils.CheckIllicitMods(player);
        if (CheckUtils.canPlayerBypass(player)) return;

        if (!bannedMods.isEmpty()) {
            StringBuilder kickMessage = new StringBuilder(ChatColor.RED + "Failed ClientID check.\nThe following mods must be removed to play:\n\n");

            for (String mod : bannedMods) kickMessage.append(mod).append("\n");
            kickMessage.append("\nIf this is believed to be an error, please contact the server owner.");

            player.kickPlayer(kickMessage.toString());
        }
    }
}
