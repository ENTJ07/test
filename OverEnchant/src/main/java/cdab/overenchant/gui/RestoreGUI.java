package cdab.overenchant.gui;

import cdab.overenchant.OverEnchantPlugin;
import cdab.overenchant.items.BoosterManager;
import cdab.overenchant.logic.EnchantManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;

public class RestoreGUI implements InventoryHolder {
    private final OverEnchantPlugin plugin;
    private final Player player;
    private final Inventory inv;
    private final ItemStack tool;
    private final Enchantment target;

    private final int acceptSlot;
    private final int denySlot;

    public RestoreGUI(OverEnchantPlugin plugin, Player player, ItemStack tool, Enchantment target) {
        this.plugin = plugin;
        this.player = player;
        this.tool = tool;
        this.target = target;

        int rows = plugin.getConfig().getInt("gui.restore.rows", 3);
        inv = Bukkit.createInventory(this, rows * 9, plugin.getConfig().getString("messages.restore-title", "Restore?"));

        acceptSlot = plugin.getConfig().getInt("gui.restore.accept-slot", 12);
        denySlot = plugin.getConfig().getInt("gui.restore.deny-slot", 14);
        draw();
    }

    public void open() { player.openInventory(inv); }

    private void draw() {
        ItemStack accept = new ItemStack(Material.LIME_WOOL);
        ItemMeta am = accept.getItemMeta();
        am.setDisplayName("§a[복구권 사용]");
        accept.setItemMeta(am);

        ItemStack deny = new ItemStack(Material.RED_WOOL);
        ItemMeta dm = deny.getItemMeta();
        dm.setDisplayName("§c[취소]");
        deny.setItemMeta(dm);

        inv.setItem(acceptSlot, accept);
        inv.setItem(denySlot, deny);
    }

    public void handleClick(InventoryClickEvent e) {
        if (!e.getView().getTopInventory().equals(inv)) return;
        e.setCancelled(true);
        int raw = e.getRawSlot();
        if (raw == acceptSlot) {
            // 인벤토리에서 복구권 하나 소비
            BoosterManager bm = plugin.boosters();
            boolean consumed = consumeRestoreToken(player);
            if (!consumed) {
                player.sendMessage(plugin.getConfig().getString("messages.not-enough-token"));
                player.closeInventory();
                return;
            }
            // 복구
            plugin.ench().restoreSafe(tool, target);
            int base = tool.getEnchantmentLevel(target); // 현재 unsafe (0일 수 있음)
            int extra = plugin.ench().getExtra(tool, target);
            plugin.ench().applyUnsafe(tool, target, base - extra, extra);
            player.getInventory().addItem(tool);
            player.sendMessage(plugin.getConfig().getString("messages.restored"));
            player.closeInventory();
        } else if (raw == denySlot) {
            // 그대로 아이템 반환
            player.getInventory().addItem(tool);
            player.closeInventory();
        }
    }

    private boolean consumeRestoreToken(Player p) {
        for (int i = 0; i < p.getInventory().getSize(); i++) {
            ItemStack is = p.getInventory().getItem(i);
            if (plugin.boosters().isRestoreToken(is)) {
                int amt = is.getAmount();
                if (amt <= 1) p.getInventory().setItem(i, null);
                else is.setAmount(amt - 1);
                return true;
            }
        }
        return false;
    }

    public void handleClose(InventoryCloseEvent e) { /* no-op */ }
    @Override public Inventory getInventory() { return inv; }
}
