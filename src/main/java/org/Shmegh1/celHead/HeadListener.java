package org.Shmegh1.celHead;

import org.Shmegh1.celHead.CelHead;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.ChatColor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Random;

public class HeadListener implements Listener {

    private final Random random = new Random();

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        // Проверяем, что убийца — игрок
        if (killer == null || !(killer instanceof Player)) {
            return;
        }

        // Получаем шанс из конфига
        int dropChance = CelHead.getInstance().getConfig().getInt("drop-chance", 10);

        // Рандомный шанс
        if (random.nextInt(100) >= dropChance) {
            return; // Не повезло
        }

        // Определяем предмет, которым убили
        String weaponName;
        ItemStack mainHand = killer.getInventory().getItemInMainHand();
        if (mainHand == null || mainHand.getType() == Material.AIR) {
            weaponName = "Кулаки";
        } else if (mainHand.getItemMeta() != null && mainHand.getItemMeta().hasDisplayName()) {
            weaponName = ChatColor.stripColor(mainHand.getItemMeta().getDisplayName());
        } else {
            weaponName = prettifyMaterial(mainHand.getType());
        }

        // Формат даты: ДД.ММ.ГГ ЧЧ:ММ
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yy HH:mm"));

        // Создаём голову
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();

        if (meta != null) {
            // Название: "&eГолова игрока - nick"
            String displayName = "&eГолова игрока - " + victim.getName();
            meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', displayName));

            // Lore — как на скриншоте: один атрибут на строку
            String lore =
                    "&7👤 Убит: &8" + killer.getName() + "\n" +
                            "&7🛠 С помощью: &8" + weaponName + "\n" +
                            "&7📅 Время: &8" + date;

            meta.setLore(Collections.singletonList(
                    ChatColor.translateAlternateColorCodes('&', lore)
            ));

            // Авата́р убитого
            meta.setOwningPlayer(victim);

            // Уникальность (чтобы не стакалось)
            NamespacedKey key = new NamespacedKey(CelHead.getInstance(), "phd_v1_3");
            meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, victim.getUniqueId().toString());

            head.setItemMeta(meta);
        }

        // Выбрасываем
        victim.getWorld().dropItem(victim.getLocation(), head);
    }

    // Улучшенное название предмета
    private String prettifyMaterial(Material material) {
        return switch (material) {
            case WOODEN_SWORD -> "Деревянный меч";
            case STONE_SWORD -> "Каменный меч";
            case IRON_SWORD -> "Железный меч";
            case GOLDEN_SWORD -> "Золотой меч";
            case DIAMOND_SWORD -> "Алмазный меч";
            case NETHERITE_SWORD -> "Незеритовый меч";

            case WOODEN_AXE -> "Деревянный топор";
            case STONE_AXE -> "Каменный топор";
            case IRON_AXE -> "Железный топор";
            case GOLDEN_AXE -> "Золотой топор";
            case DIAMOND_AXE -> "Алмазный топор";
            case NETHERITE_AXE -> "Незеритовый топор";

            case BOW -> "Лук";
            case CROSSBOW -> "Арбалет";
            case TRIDENT -> "Трезубец";

            case TOTEM_OF_UNDYING -> "Тотем бессмертия";

            default -> {
                String name = material.name().replace("_", " ").toLowerCase();
                yield capitalizeWords(name);
            }
        };
    }

    private String capitalizeWords(String input) {
        StringBuilder result = new StringBuilder();
        boolean capitalize = true;
        for (char c : input.toCharArray()) {
            if (c == ' ') {
                capitalize = true;
                result.append(c);
            } else if (capitalize) {
                result.append(Character.toUpperCase(c));
                capitalize = false;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}