package cdab.overenchant.commands;

import cdab.overenchant.OverEnchantPlugin;
import cdab.overenchant.util.ItemBuilder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandOverEnchantAdmin implements CommandExecutor {
    private final OverEnchantPlugin plugin;

    public CommandOverEnchantAdmin(OverEnchantPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage("/overenchant <givebooster|giverecover|reload>");
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            sender.sendMessage("§a[OverEnchant] 설정을 다시 불러왔습니다.");
            return true;
        }

        if (!(sender instanceof Player p)) return true;
        if (args[0].equalsIgnoreCase("givebooster")) {
            p.getInventory().addItem(ItemBuilder.boosterItem(plugin.getConfig(), "book"));
            p.sendMessage("§b부스터 아이템을 지급했습니다!");
        } else if (args[0].equalsIgnoreCase("giverecover")) {
            p.getInventory().addItem(ItemBuilder.recoverItem(plugin.getConfig()));
            p.sendMessage("§a복구권을 지급했습니다!");
        }
        return true;
    }
}
