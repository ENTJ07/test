package cdab.overenchant.logic;

import cdab.overenchant.OverEnchantPlugin;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

/**
 * 강화 시스템에서 인첸트 데이터를 관리하는 매니저 클래스.
 * PDC 기반으로 extra/safe 레벨을 저장하고,
 * 아이템의 unsafe 인첸트 레벨을 직접 제어합니다.
 */
public class EnchantManager {
    private final OverEnchantPlugin plugin;

    public EnchantManager(OverEnchantPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * 문자열 key로부터 Enchantment 객체를 찾습니다.
     * - minecraft 네임스페이스 키(efficiency, sharpness 등)
     * - 또는 Bukkit의 LEGACY 이름(DIG_SPEED, DAMAGE_ALL 등)을 모두 지원합니다.
     */
    public static Enchantment matchEnchantment(String key) {
        if (key == null || key.isEmpty()) return null;

        // 1️⃣ 정식 NamespacedKey 기반 탐색
        Enchantment ench = Enchantment.getByKey(NamespacedKey.minecraft(key.toLowerCase(Locale.ROOT)));
        if (ench != null) return ench;

        // 2️⃣ Enum-like fallback (DIG_SPEED, DAMAGE_ALL 같은 구식 이름 지원)
        for (Enchantment e : Enchantment.values()) {
            if (e.getKey().getKey().equalsIgnoreCase(key) || e.getName().equalsIgnoreCase(key)) {
                return e;
            }
        }
        return null;
    }

    private NamespacedKey extraKey(Enchantment ench) {
        return new NamespacedKey(plugin, plugin.keyExtraPrefix().getKey() + ench.getKey().getKey());
    }

    private NamespacedKey safeKey(Enchantment ench) {
        return new NamespacedKey(plugin, plugin.keyLastSafePrefix().getKey() + ench.getKey().getKey());
    }

    public int getBaseLevel(ItemStack item, Enchantment ench) {
        if (item == null || item.getItemMeta() == null) return 0;
        return item.getEnchantmentLevel(ench); // 현재 실제 레벨(unsafe 포함)
    }

    public int getExtra(ItemStack item, Enchantment ench) {
        if (item == null || item.getItemMeta() == null) return 0;
        PersistentDataContainer pdc = item.getItemMeta().getPersistentDataContainer();
        Integer v = pdc.get(extraKey(ench), PersistentDataType.INTEGER);
        return v == null ? 0 : v;
    }

    public void setExtra(ItemStack item, Enchantment ench, int extra, boolean alsoSafe) {
        if (item == null || ench == null) return;
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(extraKey(ench), PersistentDataType.INTEGER, Math.max(0, extra));
        if (alsoSafe) {
            pdc.set(safeKey(ench), PersistentDataType.INTEGER, Math.max(0, extra));
        }
        item.setItemMeta(meta);
    }

    public void restoreSafe(ItemStack item, Enchantment ench) {
        if (item == null || ench == null) return;
        ItemMeta meta = item.getItemMeta();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        Integer safe = pdc.get(safeKey(ench), PersistentDataType.INTEGER);
        if (safe == null) safe = 0;
        pdc.set(extraKey(ench), PersistentDataType.INTEGER, safe);
        item.setItemMeta(meta);
    }

    public void applyUnsafe(ItemStack item, Enchantment ench, int vanillaBase, int extra) {
        if (item == null || ench == null) return;
        int level = Math.max(0, vanillaBase + extra);
        item.removeEnchantment(ench);
        if (level > 0) {
            item.addUnsafeEnchantment(ench, level);
        }
    }

    public Map<Enchantment, Integer> getExistingEnchants(ItemStack item) {
        if (item == null || item.getItemMeta() == null) return Collections.emptyMap();
        return item.getEnchantments();
    }
}
