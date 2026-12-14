package dev.novinity.clientid.commands.subcommands;

import dev.novinity.clientid.ClientID;
import dev.novinity.clientid.commands.SubCommand;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ReloadSC extends SubCommand {
    @Override
    public String getName() {
        return "reload";
    }

    @Override
    public String getDescription() {
        return "Reload the config";
    }

    @Override
    public String getSyntax() {
        return "/clientid reload";
    }

    @Override
    public String getRequiredPermission() {
        return "clientid.reload";
    }

    @Override
    public void perform(CommandSender sender, String[] args) {
        ClientID.getInstance().reloadConfig();
        ClientID.getInstance().getConfig().options().copyDefaults(true);
        ClientID.getInstance().saveConfig();

        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', ClientID.PREFIX + "&aReloaded config!"));

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.kickPlayer(ChatColor.RED + "Config reload. Please rejoin.");
        }
    }
}
