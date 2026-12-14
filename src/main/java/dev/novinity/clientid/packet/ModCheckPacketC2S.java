package dev.novinity.clientid.packet;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import dev.novinity.clientid.ClientID;
import dev.novinity.clientid.utils.PacketUtils;
import dev.novinity.clientid.utils.ReadHelpers;
import org.bukkit.entity.Player;

import java.nio.charset.StandardCharsets;

public class ModCheckPacketC2S {
    public static void onModCheckReceived(String channel, Player player, byte[] message) {
        if (!channel.equalsIgnoreCase(ClientID.NAMESPACE + ":modcheck")) return;

        String decoded = PacketUtils.decodeString(message);

        boolean shouldLog = ClientID.getInstance().getConfig().getBoolean("logModsOnJoin", true);
        if (shouldLog) ClientID.getInstance().getLogger().info("Received mod check from player " + player.getName() + ": " + decoded);

        ClientID.getInstance().modConfirmation.put(player, true);
    }
}
