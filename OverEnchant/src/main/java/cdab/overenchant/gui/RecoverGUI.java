package cdab.overenchant.gui;

import cdab.overenchant.OverEnchantPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class RecoverGUI {
    private final OverEnchantPlugin plugin;
    private final Player player;
    private final ItemStack item;
    private final int currentRecover;
    private final int maxRecover;

    public RecoverGUI(OverEnchantPlugin plugin, Player player, ItemStack item, int currentRecover, int maxRecover) {
        this.plugin = plugin;
        this.player = player;
        this.item = item;
        this.currentRecover = currentRecover;
        this.maxRecover = maxRecover;
    }

    public void open() {
        Inventory inv = Bukkit.createInventory(null, 27, "§c강화 복구 시스템");

        // 버튼들
        ItemStack confirm = new ItemStack(Material.LIME_DYE);
        ItemMeta cMeta = confirm.getItemMeta();
        cMeta.setDisplayName("§a복구 확인");
        confirm.setItemMeta(cMeta);

        ItemStack cancel = new ItemStack(Material.RED_DYE);
        ItemMeta nMeta = cancel.getItemMeta();
        nMeta.setDisplayName("§c복구 포기");
        cancel.setItemMeta(nMeta);

        // 중앙 상태 표시
        ItemStack status = new ItemStack(Material.BOOK);
        ItemMeta sMeta = status.getItemMeta();
        sMeta.setDisplayName("§b현재 복구 상태");
        sMeta.setLore(java.util.Arrays.asList(
                "§7현재 §e" + currentRecover + "§7단계 / 최대 §e" + maxRecover + "§7단계"
        ));
        status.setItemMeta(sMeta);

        inv.setItem(11, confirm);
        inv.setItem(15, cancel);
        inv.setItem(13, status);

        player.openInventory(inv);
    }
}
