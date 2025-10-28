package cdab.overenchant.commands;

import cdab.overenchant.OverEnchantPlugin;
import cdab.overenchant.gui.EnhanceMainGUI;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandEnhance implements CommandExecutor {
    private final OverEnchantPlugin plugin;
    public CommandEnhance(OverEnchantPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            sender.sendMessage("Players only.");
            return true;
        }
        new EnhanceMainGUI(plugin, p).open();
        return true;
    }
}
