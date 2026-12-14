package dev.novinity.clientid.packet;

import dev.novinity.clientid.ClientID;
import dev.novinity.clientid.utils.CheckUtils;
import dev.novinity.clientid.utils.PacketUtils;
import dev.novinity.clientid.utils.Version;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class ClientVersionPacketC2S {
    public static void onModListPacket(String channel, Player player, byte[] message) {
        if (!channel.equalsIgnoreCase(ClientID.NAMESPACE + ":clientversion")) return;
        if (CheckUtils.canPlayerBypass(player)) return;

        String decoded = PacketUtils.decodeString(message);

        try {
            Version version = Version.fromString(decoded);
            if (version == null) throw new NullPointerException("Version failed to convert.");

            if (ClientID.getInstance().clientMinimumVersion.compareTo(version) > 0)
                player.kickPlayer(ChatColor.RED + "The minimum version of ClientID required to join this server is "
                        + ClientID.getInstance().clientMinimumVersion.toString());
            else
                ClientID.getInstance().versionConfirmed.put(player, true);
        } catch (Exception e) {
            player.kickPlayer(ChatColor.translateAlternateColorCodes('&', "&cFailed to receive ClientID version."));
        }
    }
}
