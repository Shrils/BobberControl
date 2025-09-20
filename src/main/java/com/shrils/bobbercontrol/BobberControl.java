package com.shrils.bobbercontrol;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.logging.Logger;

public class BobberControl extends JavaPlugin implements Listener {

    private static final Logger log = Logger.getLogger("Minecraft");

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        log.info("bobbercontrol has been enabled!");
    }

    @Override
    public void onDisable() {
        log.info("bobbercontrol has been disabled!");
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK &&
            event.getMaterial() == Material.FISHING_ROD) {
            Block clickedBlock = event.getClickedBlock();
            if (clickedBlock != null) {
                if (clickedBlock.getType() == Material.NOTE_BLOCK ||
                    clickedBlock.getType() == Material.JUKEBOX) {
                    
                    event.setCancelled(true);
                    event.getPlayer().sendMessage(ChatColor.RED + "You cannot auto-fish here!");
                }
            }
        }
    }

    @EventHandler
    public void onPlayerFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.FISHING) {
            Projectile bobber = event.getHook();

            new BukkitRunnable() {
                @Override
                public void run() {
                    if (!bobber.isValid()) {
                        this.cancel();
                        return;
                    }

                    Block bobberBlock = bobber.getLocation().getBlock();

                    if (isPressurePlate(bobberBlock) ||
                        isPressurePlate(bobberBlock.getRelative(BlockFace.DOWN)) ||
                        isPressurePlate(bobberBlock.getRelative(BlockFace.UP)) ||
                        isPressurePlate(bobberBlock.getRelative(BlockFace.NORTH)) ||
                        isPressurePlate(bobberBlock.getRelative(BlockFace.SOUTH)) ||
                        isPressurePlate(bobberBlock.getRelative(BlockFace.EAST)) ||
                        isPressurePlate(bobberBlock.getRelative(BlockFace.WEST))) {
                        
                        log.info("Fishing bobber hit a pressure plate at " + bobber.getLocation());
                        
                        if (bobber.getShooter() instanceof Player) {
                            Player player = (Player) bobber.getShooter();
                            player.sendMessage(ChatColor.RED + "You cannot auto-fish here!");
                        }

                        bobber.remove();
                        this.cancel();
                    }
                }
            }.runTaskTimer(this, 0L, 5L);
        }
    }
    private boolean isPressurePlate(Block block) {
        return block.getType().toString().contains("PRESSURE_PLATE");
    }
}