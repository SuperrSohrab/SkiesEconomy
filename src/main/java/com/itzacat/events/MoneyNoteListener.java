package com.itzacat.events;

import com.itzacat.economy.EconomyManager;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.NamespacedKey;

public class MoneyNoteListener implements Listener {
    private EconomyManager economyManager;
    private NamespacedKey noteValueKey;
    
    public MoneyNoteListener(JavaPlugin plugin, EconomyManager economyManager) {
        this.economyManager = economyManager;
        this.noteValueKey = new NamespacedKey(plugin, "money_note_value");
    }
    
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (!event.getAction().toString().contains("RIGHT")) {
            return;
        }
        
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        
        // Check if the item is a money note
        if (item == null || item.getType() != Material.PAPER) {
            return;
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        
        // Check if it has the money note display name
        if (!meta.getDisplayName().equals(ChatColor.GOLD + "Money Note")) {
            return;
        }
        
        event.setCancelled(true);
        
        // Get the value from NBT data
        PersistentDataContainer container = meta.getPersistentDataContainer();
        if (!container.has(noteValueKey, PersistentDataType.DOUBLE)) {
            player.sendMessage(ChatColor.RED + "This note is corrupted and cannot be redeemed!");
            return;
        }
        
        double amount = container.get(noteValueKey, PersistentDataType.DOUBLE);
        
        // Deposit the money
        economyManager.deposit(player, amount);
        
        // Remove one item from the stack
        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(null);
        }
        
        player.sendMessage(ChatColor.GREEN + "Deposited " + ChatColor.GOLD + economyManager.format(amount) + 
                          ChatColor.GREEN + " from the money note!");
    }
}
