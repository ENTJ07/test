package cdab.overenchant.tasks;

import cdab.overenchant.OverEnchantPlugin;
import cdab.overenchant.logic.EnchantManager;
import cdab.overenchant.logic.ParticleEffect;
import cdab.overenchant.gui.RecoverGUI;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import java.util.*;

public class RecoverAnimationTask extends BukkitRunnable {

    private final OverEnchantPlugin plugin;
    private final Player player;
    private Item display;
    private int ticks = 0;
    private final Random random = new Random();

    public RecoverAnimationTask(OverEnchantPlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    @Override
    public void run() {
        ticks++;

        if (ticks == 1) {
            ItemStack item = getTargetItem();
            if (item == null) {
                player.sendMessage("§c복구할 아이템이 없습니다.");
                cancel();
                return;
            }
            display = player.getWorld().dropItem(player.getLocation().add(0, 1.5, 0), item);
            display.setPickupDelay(Integer.MAX_VALUE);
            display.setVelocity(new Vector(0, 0, 0));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
        }

        if (display != null && display.isValid()) {
            display.setRotation(display.getLocation().getYaw() + 15, 0);
        }

        if (ticks >= 40) {
            if (display != null && display.isValid()) display.remove();
            cancel();

            EnchantManager manager = new EnchantManager(plugin);
            ItemStack item = getTargetItem();
            if (item == null) return;

            Enchantment ench = item.getEnchantments().keySet().iterator().next();
            int current = manager.getExtra(item, ench);
            int safe = manager.getSafe(item, ench);

            if (current >= safe) {
                player.sendMessage("§a이미 최대 복구 단계에 도달했습니다!");
                return;
            }

            // ✅ 확률 기반 복구량 계산
            int recoverAmount = getRandomRecoverAmount();
            int newLevel = Math.min(current + recoverAmount, safe);

            manager.setExtra(item, ench, newLevel, false);
            manager.applyUnsafe(item, ench, ench.getMaxLevel(), newLevel);

            ParticleEffect.success(player, plugin.getConfig());
            player.sendTitle(
                    "§a복구 성공!",
                    "§e" + newLevel + "§7 / §e" + safe + "§7 단계 복구 완료",
                    10, 40, 10
            );
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);

            if (newLevel < safe) {
                // 아직 복구 가능 → 복구 GUI 재오픈
                new RecoverGUI(plugin, player, item, newLevel, safe).open();
            } else {
                player.sendMessage("§a최대 복구 단계까지 복구가 완료되었습니다!");
            }
        }
    }

    private int getRandomRecoverAmount() {
        Map<Integer, Integer> table = new HashMap<>();
        for (String key : plugin.getConfig().getConfigurationSection("recovery.chance").getKeys(false)) {
            int value = plugin.getConfig().getInt("recovery.chance." + key);
            table.put(Integer.parseInt(key), value);
        }

        int roll = random.nextInt(100) + 1;
        int cumulative = 0;
        for (Map.Entry<Integer, Integer> entry : table.entrySet()) {
            cumulative += entry.getValue();
            if (roll <= cumulative) {
                return entry.getKey();
            }
        }
        return 1; // fallback
    }

    private ItemStack getTargetItem() {
        for (ItemStack i : player.getInventory().getContents()) {
            if (i != null && !i.getEnchantments().isEmpty()) {
                return i;
            }
        }
        return null;
    }
}
