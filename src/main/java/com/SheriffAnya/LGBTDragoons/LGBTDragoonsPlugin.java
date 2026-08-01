package com.SheriffAnya.LGBTDragoons;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class LGBTDragoonsPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Bukkit.getPluginManager().registerEvents(this, this);
        renameExistingDragons();
        getLogger().info("LGBTDragoons включён! Ресурспак раздаётся отдельно через server.properties.");
    }

    private void renameExistingDragons() {
        for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntitiesByClass(EnderDragon.class)) {
                renameDragon((EnderDragon) entity);
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            renameExistingDragons();
            sender.sendMessage(ChatColor.LIGHT_PURPLE + "[LGBTDragoons] Конфигурация перезагружена.");
            return true;
        }
        sender.sendMessage(ChatColor.LIGHT_PURPLE + "[LGBTDragoons] Использование: /" + label + " reload");
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDragonSpawn(CreatureSpawnEvent event) {
        if (!(event.getEntity() instanceof EnderDragon dragon)) {
            return;
        }
        renameDragon(dragon);
    }

    public void renameDragon(EnderDragon dragon) {
        String name = getConfig().getString("dragon-name", "&dЛГБТ Дракон");
        dragon.setCustomName(ChatColor.translateAlternateColorCodes('&', name));
        dragon.setCustomNameVisible(true);
    }
}
