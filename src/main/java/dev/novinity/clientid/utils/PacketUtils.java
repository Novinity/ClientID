package dev.novinity.clientid.utils;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteStreams;
import dev.novinity.clientid.ClientID;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class PacketUtils {
    public static ArrayList<String> retrieveListLowercase(String key) {
        ArrayList<String> list = new ArrayList<>() {{
            for (String s : ClientID.getInstance().getConfig().getStringList(key)) {
                add(s.toLowerCase());
            }
        }};
        return list;
    }

    public static String decodeString(byte[] message) {
        ByteArrayDataInput in = ByteStreams.newDataInput(message);

        int length = ReadHelpers.readVarInt(in);
        byte[] bytes = new byte[length];
        in.readFully(bytes);

        return new String(bytes, StandardCharsets.UTF_8);
    }
}
