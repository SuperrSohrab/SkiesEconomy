package com.itzacat.commands;

import com.itzacat.economy.EconomyManager;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class WithdrawCommand implements CommandExecutor {
    private EconomyManager economyManager;
    private NamespacedKey noteValueKey;
    
    public WithdrawCommand(EconomyManager economyManager, JavaPlugin plugin) {
        this.economyManager = economyManager;
        this.noteValueKey = new NamespacedKey(plugin, "money_note_value");
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
            return true;
        }
        
        if (args.length != 1) {
            sender.sendMessage(ChatColor.RED + "Usage: /withdraw <amount>");
            return true;
        }
        
        Player player = (Player) sender;
        
        double amount;
        try {
            amount = Double.parseDouble(args[0]);
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Invalid amount!");
            return true;
        }
        
        if (amount <= 0) {
            sender.sendMessage(ChatColor.RED + "Amount must be positive!");
            return true;
        }
        
        if (!economyManager.has(player, amount)) {
            sender.sendMessage(ChatColor.RED + "You don't have enough money!");
            return true;
        }
        
        // Check if player has inventory space
        if (player.getInventory().firstEmpty() == -1) {
            sender.sendMessage(ChatColor.RED + "Your inventory is full!");
            return true;
        }
        
        // Withdraw money and give paper with value
        economyManager.withdraw(player, amount);
        
        ItemStack moneyNote = new ItemStack(Material.PAPER);
        ItemMeta meta = moneyNote.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Money Note");
        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GREEN + "Value: " + ChatColor.GOLD + economyManager.format(amount));
        
        // Store the amount value in NBT data so it can't be duplicated
        meta.getPersistentDataContainer().set(noteValueKey, PersistentDataType.DOUBLE, amount);
        
        lore.add(ChatColor.GRAY + "Right-click to deposit");
        meta.setLore(lore);
        moneyNote.setItemMeta(meta);
        
        player.getInventory().addItem(moneyNote);
        sender.sendMessage(ChatColor.GREEN + "Withdrew " + ChatColor.GOLD + economyManager.format(amount) + 
                          ChatColor.GREEN + " as a money note!");
        
        return true;
    }
}
