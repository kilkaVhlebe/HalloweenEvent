package org.kilka.halloweenEvent;

import org.bukkit.*;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.kilka.halloweenEvent.commands.HalloweenCommand;
import org.kilka.halloweenEvent.data.DataManager;
import org.kilka.halloweenEvent.gui.LeaderboardMenu;
import org.kilka.halloweenEvent.gui.MainMenu;

import java.util.ArrayList;

public final class HalloweenEvent extends JavaPlugin implements Listener {

    private static HalloweenEvent instance;
    private DataManager dataManager;
    private MainMenu mainMenu;
    public ArrayList<ArmorStand> stands = new ArrayList<>();
    public ArrayList<Player> trackedPlayers = new ArrayList<>();

    @Override
    public void onEnable() {
        instance = this;

        mainMenu = new MainMenu(this);
        dataManager = new DataManager(this);
        dataManager.loadData();

        getCommand("halloween").setExecutor(new HalloweenCommand(this));

        getServer().getPluginManager().registerEvents(new MainMenu(this), this);
        getServer().getPluginManager().registerEvents(new LeaderboardMenu(this), this);
        jackoRunner();

        getLogger().info("HalloweenEvent плагин успешно запущен!");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.saveData();
        }
        getLogger().info("HalloweenEvent плагин выключен!");
    }

    public static HalloweenEvent getInstance() {
        return instance;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public static ItemStack createCustomJackOLantern() {
        ItemStack item = new ItemStack(Material.JACK_O_LANTERN);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§5§lОсобый светильник Джека");
            NamespacedKey key = new NamespacedKey(HalloweenEvent.getInstance(), "eventJack");
            meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte)1);
            item.setItemMeta(meta);
        }
        return item;
    }

    public static boolean isCustomJackOLantern(ItemStack item) {
        if (item == null || item.getType() != Material.JACK_O_LANTERN) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        NamespacedKey key = new NamespacedKey(HalloweenEvent.getInstance(), "eventJack");
        Byte val = meta.getPersistentDataContainer().get(key, PersistentDataType.BYTE);
        return val != null && val == 1;
    }

    public void spawnFallingJackArmorStand(Player player) {
        Location spawnLoc = player.getLocation().add(0, 8, 0);
        World world = player.getWorld();
        ArmorStand stand = (ArmorStand) world.spawnEntity(spawnLoc, EntityType.ARMOR_STAND);
        stand.setInvisible(true);
        stand.setGravity(false);
        stand.setMarker(false);
        stand.setSmall(true);
        stand.setHelmet(createCustomJackOLantern());
        stand.setCustomName("§6§lКликни ПКМ, чтобы получить!");
        stand.setCustomNameVisible(true);
        stand.setPersistent(false);
        stand.setInvulnerable(false);


        stands.add(stand);

        world.playSound(spawnLoc, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1f, 1f);
        player.sendMessage("§6Рядом с вами упала тыква!");

        new BukkitRunnable() {
            @Override
            public void run() {
                if (!stand.isValid() || stand.isDead()) {
                    cancel();
                    return;
                }
                Location loc = stand.getLocation();

                if (loc.getY() <= player.getWorld().getHighestBlockYAt(loc) + 1) {
                    stand.teleport(new Location(loc.getWorld(), loc.getX(), player.getWorld().getHighestBlockYAt(loc) + 1.2, loc.getZ(), loc.getYaw(), loc.getPitch()));
                    cancel();
                    return;
                }

                stand.teleport(loc.add(0, -0.30, 0));
            }
        }.runTaskTimer(HalloweenEvent.getInstance(), 1L, 2L);
    }



    public void jackoRunner() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (ArmorStand stand : stands) {
                    stand.remove();
                }
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.getLocation().getBlockY() > player.getWorld().getHighestBlockYAt(player.getLocation())) {
                        if (Math.random() < 0.15) {
                            trackedPlayers.add(player);
                            spawnFallingJackArmorStand(player);
                        }
                    }
                }
            }
        }.runTaskTimer(this, 0, 20 * 180);

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : trackedPlayers) {
                    for (ItemStack item : player.getInventory()) {
                        if (isCustomJackOLantern(item)) {
                            mainMenu.handlePumpkinSubmission(player);
                            player.getInventory().remove(item);
                            player.sendMessage("§aВы получили особый светильник Джека!");
                            for (ArmorStand stand: stands) {
                                if (!isCustomJackOLantern(stand.getHelmet())) {
                                    stand.remove();
                                    stands.remove(stand);
                                }
                            }
                        }
                    }
                }
            }
        }.runTaskTimer(this, 0L, 2L);


    }

}
