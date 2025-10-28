package cdab.overenchant.gui;

import cdab.overenchant.OverEnchantPlugin;
import cdab.overenchant.items.BoosterManager;
import cdab.overenchant.logic.EnchantManager;
import cdab.overenchant.logic.EnhancementCalculator;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class EnhanceMainGUI implements InventoryHolder {
    private final OverEnchantPlugin plugin;
    private final Player player;
    private final Inventory inv;

    private final int toolSlot;
    private final int trySlot;
    private final int cancelSlot;
    private final int chanceSlot;
    private final List<Integer> boosterSlots;

    public EnhanceMainGUI(OverEnchantPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;

        FileConfiguration c = plugin.getConfig();
        int rows = c.getInt("gui.main.rows", 5);
        inv = Bukkit.createInventory(this, rows * 9, c.getString("theme.title", "강화"));

        toolSlot = c.getInt("gui.main.tool-slot", 22);
        trySlot = c.getInt("gui.main.try-button-slot", 31);
        cancelSlot = c.getInt("gui.main.cancel-button-slot", 27);
        chanceSlot = c.getInt("gui.main.chance-display-slot", 13);
        boosterSlots = c.getIntegerList("gui.main.booster-slots");

        draw();
    }

    public void open() { player.openInventory(inv); }

    private ItemStack backgroundPane() {
        Material m = Material.matchMaterial(plugin.getConfig().getString("theme.background-item", "CYAN_STAINED_GLASS_PANE"));
        ItemStack is = new ItemStack(m);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(" ");
        is.setItemMeta(meta);
        return is;
    }

    private ItemStack configuredItem(String path) {
        var c = plugin.getConfig();
        Material m = Material.matchMaterial(c.getString("items." + path + ".material", "BARRIER"));
        ItemStack is = new ItemStack(m);
        ItemMeta meta = is.getItemMeta();
        meta.setDisplayName(c.getString("items." + path + ".name", path));
        meta.setLore(c.getStringList("items." + path + ".lore"));
        is.setItemMeta(meta);
        return is;
    }

    private void draw() {
        ItemStack bg = backgroundPane();
        for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, bg);

        inv.setItem(toolSlot, new ItemStack(Material.AIR));

        inv.setItem(trySlot, configuredItem("try-button"));
        inv.setItem(cancelSlot, configuredItem("cancel-button"));
        updateChanceItem();
    }

    private void updateChanceItem() {
        ItemStack tool = inv.getItem(toolSlot);
        int base = 0;
        int bonus = 0;
        int cap = plugin.calc().getCap();

        if (tool != null && tool.getType() != Material.AIR) {
            Map<Enchantment, Integer> existing = plugin.ench().getExistingEnchants(tool);
            if (!existing.isEmpty()) {
                // 임시로 첫 강화 타겟의 +1 기본 확률을 보여줌(선택 GUI에서 확정)
                base = plugin.calc().baseChanceFor(1);
            }
            BoosterManager bm = plugin.boosters();
            for (int slot : boosterSlots) {
                bonus += bm.getBonus(inv.getItem(slot));
            }
        }

        ItemStack is = configuredItem("chance-display");
        ItemMeta meta = is.getItemMeta();
        String nameFmt = plugin.getConfig().getString("items.chance-display.name-format", "Chance: {CHANCE}%");
        meta.setDisplayName(nameFmt
                .replace("{CHANCE}", String.valueOf(Math.min(cap, base + bonus))));
        List<String> lore = new ArrayList<>();
        for (String line : plugin.getConfig().getStringList("items.chance-display.lore")) {
            lore.add(line.replace("{BASE}", String.valueOf(base))
                         .replace("{BONUS}", String.valueOf(bonus))
                         .replace("{CAP}", String.valueOf(cap)));
        }
        meta.setLore(lore);
        is.setItemMeta(meta);
        inv.setItem(chanceSlot, is);
    }

    public void handleClick(InventoryClickEvent e) {
        if (e.getClickedInventory() == null) return;

        boolean top = e.getView().getTopInventory().equals(inv);
        if (!top) return;

        int raw = e.getRawSlot();
        if (raw >= inv.getSize()) return;

        // 허용된 슬롯: toolSlot, boosterSlots 만 아이템 이동 허용
        if (raw == toolSlot || boosterSlots.contains(raw)) {
            if (e.getAction() == InventoryAction.PICKUP_ALL ||
                e.getAction() == InventoryAction.PLACE_ALL ||
                e.getAction() == InventoryAction.SWAP_WITH_CURSOR ||
                e.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
                // 허용
            } else {
                e.setCancelled(true);
            }
            Bukkit.getScheduler().runTaskLater(plugin, this::updateChanceItem, 1L);
            return;
        }

        e.setCancelled(true);

        if (raw == cancelSlot) {
            e.getWhoClicked().closeInventory();
            return;
        }
        if (raw == trySlot) {
            ItemStack tool = inv.getItem(toolSlot);
            if (tool == null || tool.getType() == Material.AIR) {
                e.getWhoClicked().sendMessage(plugin.getConfig().getString("messages.no-item"));
                return;
            }
            Map<Enchantment, Integer> enchMap = plugin.ench().getExistingEnchants(tool);
            if (enchMap.isEmpty()) {
                e.getWhoClicked().sendMessage(plugin.getConfig().getString("messages.no-enchants"));
                return;
            }
            int bonus = 0;
            for (int slot : boosterSlots) bonus += plugin.boosters().getBonus(inv.getItem(slot));
            new EnchantSelectGUI(plugin, (Player) e.getWhoClicked(), tool.clone(), bonus).open();
            return;
        }
    }

    public void handleClose(InventoryCloseEvent e) {
        // 닫을 때 GUI 내 아이템(도구/부스터) 자동 반환
        List<Integer> ret = new ArrayList<>(boosterSlots);
        ret.add(toolSlot);
        for (int slot : ret) {
            ItemStack it = inv.getItem(slot);
            if (it != null && it.getType() != Material.AIR) {
                Map<Integer, ItemStack> overflow = e.getPlayer().getInventory().addItem(it);
                overflow.values().forEach(item -> e.getPlayer().getWorld().dropItemNaturally(e.getPlayer().getLocation(), item));
                inv.setItem(slot, null);
            }
        }
    }

    @Override public Inventory getInventory() { return inv; }
}
