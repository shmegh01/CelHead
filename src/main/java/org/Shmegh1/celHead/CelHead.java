package org.Shmegh1.celHead;

import org.bukkit.plugin.java.JavaPlugin;

import javax.swing.plaf.basic.BasicTreeUI;

public final class CelHead extends JavaPlugin {

    private static CelHead instance;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        // Ограничиваем шанс от 0 до 100
        int chance = getConfig().getInt("drop-chance", 10);
        if (chance < 0) chance = 0;
        if (chance > 100) chance = 100;
        getConfig().set("drop-chance", chance);
        saveConfig();

        getServer().getPluginManager().registerEvents(new HeadListener(), this);
        getLogger().info("PlayerHeadDrop v1.3 загружен! Шанс: " + chance + "%");
    }

    public static CelHead getInstance() {
        return instance;
    }
}