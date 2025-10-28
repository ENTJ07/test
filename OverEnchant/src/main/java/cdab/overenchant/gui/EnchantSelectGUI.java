package cdab.overenchant.gui;

import cdab.overenchant.OverEnchantPlugin;
import cdab.overenchant.logic.EnchantManager;
import cdab.overenchant.logic.EnhancementCalculator;
import cdab.overenchant.logic.ParticleEffect;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class EnchantSelectGUI implements InventoryHolder {
    private static final Random RANDOM = new Random();
    private static final String BOOK_NAME_TEMPLATE = "§b%s §7(%d → §f%d§7)";
    private static final String MSG_SUCCESS = "messages.success"; // config.yml
    private static final String MSG_FAIL = "messages.fail";       // config.yml
    private static final String MSG_MAXED = "messages.maxed";     // config.yml

    private final OverEnchantPlugin plugin;
    private final Player player;
    private final Inventory inv;
    private final ItemStack toolOriginal;
    private final int boosterBonus;

    public EnchantSelectGUI(OverEnchantPlugin plugin, Player player, ItemStack toolOriginal, int boosterBonus) {
        this.plugin = plugin;
        this.player = player;
        this.toolOriginal = toolOriginal.clone();
        this.boosterBonus = boosterBonus;

        int rows = plugin.getConfig().getInt("gui.select.rows", 5);
        String title = plugin.getConfig().getString("messages.select-title", "Select");
        inv = Bukkit.createInventory(this, rows * 9, title);
        draw();
    }

    public void open() {
        player.openInventory(inv);
    }

    private void draw() {
        EnchantManager enchManager = plugin.getEnchantManager();
        EnhancementCalculator calc = plugin.getCalculator();
        Map<Enchantment, Integer> enchMap = enchManager.getExistingEnchants(toolOriginal);
        int i = 0;

        for (var entry : enchMap.entrySet()) {
            if (i >= inv.getSize()) break;

            Enchantment ench = entry.getKey();
            int base = entry.getValue();
            int extra = enchManager.getExtra(toolOriginal, ench);
            int maxExtra = calc.getMaxExtra(ench);
            if (maxExtra <= 0) continue;

            ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
            EnchantmentStorageMeta meta = (EnchantmentStorageMeta) book.getItemMeta();
            if (meta == null) continue;

            int target = base + extra + 1;
            meta.addStoredEnchant(ench, Math.max(1, target), true);
            meta.setDisplayName(String.format(BOOK_NAME_TEMPLATE, ench.getKey().getKey(), base + extra, target));

            List<String> lore = List.of(
                "§7기본 확률: §f" + calc.baseChanceFor(extra + 1) + "%",
                "§7보정: §f+" + boosterBonus + "%",
                "§7최종 확률: §f" + calc.finalChance(extra + 1, boosterBonus) + "%",
                "§8허용 최대 추가: +" + maxExtra
            );
            meta.setLore(lore);

            book.setItemMeta(meta);
            inv.setItem(i++, book);
        }
    }

    public void handleClick(InventoryClickEvent e) {
        if (!e.getView().getTopInventory().equals(inv)) return;
        e.setCancelled(true);

        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType() != Material.ENCHANTED_BOOK) return;

        ItemMeta meta = clicked.getItemMeta();
        if (!(meta instanceof EnchantmentStorageMeta esm)) return;

        Enchantment selected = Arrays.stream(Enchantment.values())
            .filter(esm::hasStoredEnchant)
            .findFirst()
            .orElse(null);

        if (selected == null) return;

        EnchantManager enchManager = plugin.getEnchantManager();
        EnhancementCalculator calc = plugin.getCalculator();

        int baseLevel = toolOriginal.getEnchantmentLevel(selected);
        int extra = enchManager.getExtra(toolOriginal, selected);
        int maxExtra = calc.getMaxExtra(selected);

        if (extra >= maxExtra) {
            player.sendMessage(plugin.getConfig().getString(MSG_MAXED, "§c이미 최대 강화 상태입니다."));
            return;
        }

        int targetExtra = extra + 1;
        int chance = calc.finalChance(targetExtra, boosterBonus);
        boolean success = RANDOM.nextInt(100) < chance;

        if (success) {
            enchManager.setExtra(toolOriginal, selected, targetExtra, true);
            enchManager.applyUnsafe(toolOriginal, selected, baseLevel - extra, targetExtra);
            ParticleEffect.success(player, plugin.getConfig());
            player.sendMessage(plugin.getConfig().getString(MSG_SUCCESS, "§b성공! §7" + selected.getKey().getKey() + " §f" + baseLevel + "→" + (baseLevel + 1)));
            player.getInventory().addItem(toolOriginal);
        } else {
            enchManager.setExtra(toolOriginal, selected, 0, false);
            enchManager.applyUnsafe(toolOriginal, selected, baseLevel - extra, 0);
            ParticleEffect.fail(player, plugin.getConfig());
            player.sendMessage(plugin.getConfig().getString(MSG_FAIL, "§c실패하였습니다."));
            new RestoreGUI(plugin, player, toolOriginal, selected).open();
        }

        player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
    }

    public void handleClose(InventoryCloseEvent e) {
        // optional clean-up
    }

    @Override
    public Inventory getInventory() {
        return inv;
    }
}
