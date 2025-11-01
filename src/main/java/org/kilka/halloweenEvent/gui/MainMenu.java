package org.kilka.halloweenEvent.gui;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.kilka.halloweenEvent.HalloweenEvent;

import java.util.Arrays;

public class MainMenu implements Listener {

    private final HalloweenEvent plugin;
    private static final String MENU_TITLE = "§6§lХэллоуин Ивент";

    public MainMenu(HalloweenEvent plugin) {
        this.plugin = plugin;
    }

    public static void openMainMenu(Player player, HalloweenEvent plugin) {
        Inventory inventory = Bukkit.createInventory(null, 27, MENU_TITLE);

        ItemStack sign = createItem(Material.OAK_SIGN, "§e§lОб ивенте",
                "§7Собирайте светильники Джека и",
                "§7сдавайте их для участия в ивенте!",
                "§7Соревнуйтесь с другими игроками",
                "§7за место в топе лидеров!");
        inventory.setItem(4, sign);

        int playerPumpkins = plugin.getDataManager().getPumpkins(player.getName());
        ItemStack pumpkin = createItem(Material.JACK_O_LANTERN, "§6§lСчетчик светильников",
                "§7Сдано светильников: §e" + playerPumpkins);
        inventory.setItem(13, pumpkin);

        ItemStack leaderboard = createItem(Material.PAPER, "§b§lЛидер борд",
                "§7Посмотрите топ-10 игроков",
                "§7по количеству сданных тыкв!",
                "",
                "§eНажмите для просмотра");
        inventory.setItem(22, leaderboard);

        ItemStack close = createItem(Material.BARRIER, "§c§lЗакрыть",
                "§7Закрыть меню");
        inventory.setItem(18, close);

        player.openInventory(inventory);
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

        if (displayName.equals("§b§lЛидер борд")) {
            LeaderboardMenu.openLeaderboardMenu(player, plugin);
        }

        else if (displayName.equals("§c§lЗакрыть")) {
            player.closeInventory();
        }
    }

    public void handlePumpkinSubmission(Player player) {
        plugin.getDataManager().addPumpkins(player.getName(), 1);
    }
}
