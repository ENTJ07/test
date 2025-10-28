package cdab.overenchant.listeners;

import cdab.overenchant.OverEnchantPlugin;
import cdab.overenchant.logic.EnchantManager;
import cdab.overenchant.logic.ParticleEffect;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public class EnhanceGUIListener implements Listener {

    private final OverEnchantPlugin plugin;
    private final EnchantManager enchManager;

    public EnhanceGUIListener(OverEnchantPlugin plugin) {
        this.plugin = plugin;
        this.enchManager = new EnchantManager(plugin);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (e.getView().getTitle() == null || !e.getView().getTitle().contains("강화 시스템")) return;
        e.setCancelled(true);
        Player p = (Player) e.getWhoClicked();

        int slot = e.getRawSlot();
        if (slot != 14) return; // 강화 시도 버튼 슬롯

        // 강화할 아이템 확인 (예: 슬롯 10)
        ItemStack target = e.getInventory().getItem(10);
        if (target == null || target.getType() == Material.AIR) {
            p.sendMessage(ChatColor.RED + "강화할 아이템을 넣어주세요!");
            return;
        }

        // 인첸트 확인: 바닐라 풀 인첸만 가능
        if (target.getEnchantments().isEmpty()) {
            p.sendMessage(ChatColor.RED + "인첸트된 아이템만 강화할 수 있습니다!");
            return;
        }

        Enchantment ench = target.getEnchantments().keySet().iterator().next();
        int level = target.getEnchantmentLevel(ench);
        int max = ench.getMaxLevel();

        if (level < max) {
            p.sendMessage(ChatColor.RED + "해당 인첸트가 최대 레벨(" + max + ")이 아닙니다!");
            return;
        }

        p.closeInventory();
        p.sendMessage(ChatColor.AQUA + "[OverEnchant] 강화 시도 중...");

        // ✅ 회전 애니메이션 시작
        new EnhanceAnimationTask(plugin, p, target, ench, level).runTaskTimer(plugin, 0L, 5L);
    }
}
