package cdab.overenchant.commands;

import cdab.overenchant.OverEnchantPlugin;
import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class CommandGiveEnhanceItem implements CommandExecutor {
    private final OverEnchantPlugin plugin;
    public CommandGiveEnhanceItem(OverEnchantPlugin plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        var m = plugin.getConfig().getConfigurationSection("messages");
        if (args.length < 3) {
            sender.sendMessage("§b사용법: /강화지급 <플레이어> <아이템ID> <수량>");
            return true;
        }
        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage("§c해당 플레이어를 찾을 수 없습니다.");
            return true;
        }
        String id = args[1];
        int amount;
        try { amount = Integer.parseInt(args[2]); } catch (Exception ex) { amount = 1; }

        ItemStack item = id.equalsIgnoreCase("restore-token")
                ? plugin.boosters().makeRestoreToken(amount)
                : plugin.boosters().makeBooster(id, amount);

        if (item == null) {
            sender.sendMessage(m.getString("invalid-id").replace("{ID}", id));
            return true;
        }
        target.getInventory().addItem(item);
        sender.sendMessage(
            m.getString("gave-item")
             .replace("{PLAYER}", target.getName())
             .replace("{ITEM}", item.getItemMeta().getDisplayName())
             .replace("{AMOUNT}", String.valueOf(amount))
        );
        return true;
    }
}
