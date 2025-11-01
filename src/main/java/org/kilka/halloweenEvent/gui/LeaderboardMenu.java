package org.kilka.halloweenEvent.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.kilka.halloweenEvent.HalloweenEvent;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class LeaderboardMenu implements Listener {

    private final HalloweenEvent plugin;
    private static final String MENU_TITLE = "§6§lЛидер борд - Топ 10";

    public LeaderboardMenu(HalloweenEvent plugin) {
        this.plugin = plugin;
    }

    public static void openLeaderboardMenu(Player player, HalloweenEvent plugin) {
        Inventory inventory = Bukkit.createInventory(null, 27, MENU_TITLE);

        List<Map.Entry<String, Integer>> topPlayers = plugin.getDataManager().getTopPlayers(10);

        for (int i = 0; i < topPlayers.size() && i < 10; i++) {
            Map.Entry<String, Integer> entry = topPlayers.get(i);
            String playerName = entry.getKey();
            int pumpkins = entry.getValue();

            ItemStack skull = createPlayerSkull(playerName, i + 1, pumpkins);
            inventory.setItem(i, skull);
        }

        ItemStack back = createItem(Material.ARROW, "§e§lНазад",
                "§7Вернуться в главное меню");
        inventory.setItem(22, back);

        player.openInventory(inventory);
    }

    private static ItemStack createPlayerSkull(String playerName, int position, int pumpkins) {
        ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) skull.getItemMeta();

        if (meta != null) {

            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerName);
            meta.setOwningPlayer(offlinePlayer);

            String positionColor = switch (position) {
                case 1 -> "§6§l";
                case 2 -> "§7§l";
                case 3 -> "§c§l";
                default -> "§f§l";
            };

            meta.setDisplayName(positionColor + "#" + position + " " + playerName);

            meta.setLore(Arrays.asList(
                    "§7Сдано светильников: §e" + pumpkins,
                    "",
                    "§7Место в рейтинге: §a#" + position
            ));

            skull.setItemMeta(meta);
        }

        return skull;
    }

    private static ItemStack createItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            if (lore.length > 0) {
                meta.setLore(Arrays.asList(lore));
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        String title = event.getView().getTitle();
        if (!title.equals(MENU_TITLE)) return;

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();
        ItemStack clicked = event.getCurrentItem();

        if (clicked == null || clicked.getType() == Material.AIR) return;
        if (!clicked.hasItemMeta() || !clicked.getItemMeta().hasDisplayName()) return;

        String displayName = clicked.getItemMeta().getDisplayName();

        if (displayName.equals("§e§lНазад")) {
            MainMenu.openMainMenu(player, plugin);
        }
    }
}
