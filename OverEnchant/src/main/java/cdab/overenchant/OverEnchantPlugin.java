package cdab.overenchant;

import cdab.overenchant.logic.EnchantManager;
import cdab.overenchant.logic.EnhancementCalculator; // ✅ 수정됨
import cdab.overenchant.listeners.EnhanceGUIListener;
import cdab.overenchant.listeners.RecoverGUIListener;
import org.bukkit.plugin.java.JavaPlugin;

public class OverEnchantPlugin extends JavaPlugin {

    private EnchantManager enchantManager;
    private EnhancementCalculator calculator; // ✅ 수정됨

    @Override
    public void onEnable() {
        saveDefaultConfig();
        enchantManager = new EnchantManager(this);
        calculator = new EnhancementCalculator(this); // ✅ 수정됨

        getServer().getPluginManager().registerEvents(new EnhanceGUIListener(this), this);
        getServer().getPluginManager().registerEvents(new RecoverGUIListener(this), this);

        getCommand("강화").setExecutor(new cdab.overenchant.commands.CommandEnhance(this));
        getCommand("overenchant").setExecutor(new cdab.overenchant.commands.CommandOverEnchantAdmin(this));

        getLogger().info("OverEnchant 플러그인이 활성화되었습니다!");
    }

    public EnchantManager getEnchantManager() {
        return enchantManager;
    }

    public EnhancementCalculator calc() { // ✅ 수정됨
        return calculator;
    }
}
