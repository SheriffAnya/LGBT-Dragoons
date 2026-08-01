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
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public class LGBTDragoonsPlugin extends JavaPlugin implements Listener {

    private ResourcePackServer packServer;
    private String packHash;
    private File packFile;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        try {
            extractResourcePack();
        } catch (IOException e) {
            getLogger().severe("Не удалось подготовить resourcepack.zip: " + e.getMessage());
        }

        if (getConfig().getBoolean("resource-pack.enabled", true) && packFile != null) {
            int port = getConfig().getInt("resource-pack.port", 25566);
            try {
                packServer = new ResourcePackServer(this, packFile, port);
                packServer.start();
                getLogger().info("HTTP-сервер ресурспака запущен на порту " + port);
            } catch (IOException e) {
                getLogger().severe("Не удалось запустить HTTP-сервер ресурспака: " + e.getMessage());
            }
        }

        Bukkit.getPluginManager().registerEvents(this, this);
        renameExistingDragons();
        getLogger().info("LGBTDragoons включён!");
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

    @Override
    public void onDisable() {
        if (packServer != null) {
            packServer.stop();
        }
    }

    /** Копирует resourcepack.zip из jar в папку плагина и считает его SHA-1. */
    private void extractResourcePack() throws IOException {
        packFile = new File(getDataFolder(), "resourcepack.zip");
        getDataFolder().mkdirs();

        try (InputStream in = getResource("resourcepack.zip")) {
            if (in == null) {
                getLogger().warning("resourcepack.zip не найден внутри jar-файла плагина.");
                packFile = null;
                return;
            }
            Files.copy(in, packFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }

        packHash = Sha1.hex(packFile);
    }

    private String resolvePublicUrl() {
        String host = getConfig().getString("resource-pack.public-host", "");
        int port = getConfig().getInt("resource-pack.port", 25566);
        if (host == null || host.isBlank()) {
            host = Bukkit.getIp();
        }
        if (host == null || host.isBlank()) {
            host = "127.0.0.1";
        }
        return "http://" + host + ":" + port + "/resourcepack.zip";
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        if (packFile == null || packHash == null) {
            return;
        }
        if (!getConfig().getBoolean("resource-pack.enabled", true)) {
            return;
        }
        String url = resolvePublicUrl();
        try {
            event.getPlayer().setResourcePack(url, packHash);
        } catch (Exception e) {
            getLogger().warning("Не удалось отправить ресурспак игроку " + event.getPlayer().getName() + ": " + e.getMessage());
        }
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

    File getPackFile() {
        return packFile;
    }
}
