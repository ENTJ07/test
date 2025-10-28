package cdab.overenchant.listeners;

import cdab.overenchant.OverEnchantPlugin;
import cdab.overenchant.tasks.RecoverAnimationTask;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * "강화 복구 시스템" GUI 클릭 처리:
 * - "복구 확인": 복구권 보유 확인 → 1개 소비 → 복구 애니메이션 시작
 * - "복구 포기": 창 닫고 안내
 */
public class RecoverGUIListener implements Listener {

    private final OverEnchantPlugin plugin;

    public RecoverGUIListener(OverEnchantPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRecoverClick(InventoryClickEvent e) {
        if (e.getView() == null || e.getView().getTitle() == null) return;
        // GUI 제목 체크
        if (!ChatColor.stripColor(e.getView().getTitle()).contains("강화 복구 시스템")) return;

        e.setCancelled(true); // GUI 내 이동 막기

        if (!(e.getWhoClicked() instanceof Player p)) return;
        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType() == Material.AIR) return;
        if (!clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) return;

        String rawName = clicked.getItemMeta().getDisplayName();
        String name = ChatColor.stripColor(rawName);

        // 버튼 분기
        if (name.equals("복구 포기")) {
            p.closeInventory();
            p.sendMessage("§c복구를 포기했습니다.");
            return;
        }

        if (name.equals("복구 확인")) {
            // config의 복구권 이름 불러오기 (& → § 치환, 비교는 색 제거)
            String cfgName = plugin.getConfig().getString("recovery.name", "§a강화 복구권")
                    .replace("&", "§");
            String plainCfgName = ChatColor.stripColor(cfgName);

            int slot = findRecoverTokenSlot(p, plainCfgName);
            if (slot == -1) {
                p.sendMessage("§c복구권이 없습니다!");
                p.closeInventory();
                return;
            }

            // 복구권 1개 소비
            consumeOne(p, slot);

            // 창 닫고 복구 애니메이션 시작 (항상 성공, 확률은 '복구량' 판정에만 사용)
            p.closeInventory();
            new RecoverAnimationTask(plugin, p).runTaskTimer(plugin, 0L, 5L);
        }
    }

    /**
     * 플레이어 인벤토리에서 복구권을 찾아 슬롯 인덱스를 반환 (없으면 -1)
     */
    private int findRecoverTokenSlot(Player p, String plainCfgName) {
        for (int i = 0; i < p.getInventory().getSize(); i++) {
            ItemStack it = p.getInventory().getItem(i);
            if (it == null || !it.hasItemMeta()) continue;
            ItemMeta meta = it.getItemMeta();
            if (!meta.hasDisplayName()) continue;

            String plainDisplay = ChatColor.stripColor(meta.getDisplayName());
            if (plainDisplay.equals(plainCfgName)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * 해당 슬롯의 아이템을 1개만 소비
     */
    private void consumeOne(Player p, int slot) {
        ItemStack t = p.getInventory().getItem(slot);
        if (t == null) return;
        if (t.getAmount() > 1) {
            t.setAmount(t.getAmount() - 1);
        } else {
            p.getInventory().setItem(slot, null);
        }
    }
}
