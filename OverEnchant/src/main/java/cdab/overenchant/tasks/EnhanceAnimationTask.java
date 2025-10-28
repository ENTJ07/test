package cdab.overenchant.tasks;

import cdab.overenchant.OverEnchantPlugin;
import cdab.overenchant.logic.EnchantManager;
import cdab.overenchant.logic.ParticleEffect;
import cdab.overenchant.gui.RestoreGUI;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.Random;

public class EnhanceAnimationTask extends BukkitRunnable {

    private final OverEnchantPlugin plugin;
    private final Player player;
    private final ItemStack item;
    private final Enchantment ench;
    private final int baseLevel;
    private final Random random = new Random();
    private int ticks = 0;
    private Item displayItem;

    public EnhanceAnimationTask(OverEnchantPlugin plugin, Player player, ItemStack item, Enchantment ench, int baseLevel) {
        this.plugin = plugin;
        this.player = player;
        this.item = item.clone();
        this.ench = ench;
        this.baseLevel = baseLevel;
    }

    @Override
    public void run() {
        ticks++;

        if (ticks == 1) {
            displayItem = player.getWorld().dropItem(player.getLocation().add(0, 1.5, 0), item);
            displayItem.setPickupDelay(Integer.MAX_VALUE);
            displayItem.setVelocity(new Vector(0, 0, 0));
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
        }

        if (displayItem != null && displayItem.isValid()) {
            displayItem.setRotation(displayItem.getLocation().getYaw() + 15, 0);
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.5f, 1.5f);
        }

        if (ticks >= 40) {
            if (displayItem != null && displayItem.isValid()) displayItem.remove();
            this.cancel();

            double configChance = plugin.getConfig().getDouble("enhance.default-success-chance", 0.5);
            boolean success = random.nextDouble() < configChance;

            EnchantManager enchManager = plugin.getEnchantManager();

            if (success) {
                ParticleEffect.success(player, plugin.getConfig());
                player.sendTitle("§a강화 성공!", "§7" + ench.getKey().getKey() + " Lv." + (baseLevel + 1), 10, 40, 10);
                player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
                enchManager.applyUnsafe(item, ench, baseLevel, 1);
                player.getInventory().addItem(item);
            } else {
                ParticleEffect.fail(player, plugin.getConfig());
                player.sendTitle("§c강화 실패!", "§7아이템이 파손되었습니다.", 10, 40, 10);
                player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1f, 0.8f);
                Bukkit.getScheduler().runTaskLater(plugin, () -> new RestoreGUI(plugin, player, item, ench).open(), 30L);
            }
        }
    }
}