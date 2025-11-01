package org.kilka.halloweenEvent.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.kilka.halloweenEvent.HalloweenEvent;
import org.kilka.halloweenEvent.gui.MainMenu;

public class HalloweenCommand implements CommandExecutor {

    private final HalloweenEvent plugin;

    public HalloweenCommand(HalloweenEvent plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cЭту команду может использовать только игрок!");
            return true;
        }

        Player player = (Player) sender;
        MainMenu.openMainMenu(player, plugin);
        return true;
    }
}
