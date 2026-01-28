package com.itzacat.commands;

import com.itzacat.economy.EconomyManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BalanceCommand implements CommandExecutor {
    private EconomyManager economyManager;
    
    public BalanceCommand(EconomyManager economyManager) {
        this.economyManager = economyManager;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            // Check own balance
            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + "Console must specify a player!");
                return true;
            }
            
            Player player = (Player) sender;
            double balance = economyManager.getBalance(player);
            sender.sendMessage(ChatColor.GREEN + "Your balance: " + ChatColor.GOLD + economyManager.format(balance));
            return true;
        } else if (args.length == 1) {
            // Check other player's balance
            if (!sender.hasPermission("skieseconomy.balance.others")) {
                sender.sendMessage(ChatColor.RED + "You don't have permission to check other players' balances!");
                return true;
            }
            
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
            double balance = economyManager.getBalance(target);
            sender.sendMessage(ChatColor.GREEN + target.getName() + "'s balance: " + ChatColor.GOLD + economyManager.format(balance));
            return true;
        }
        
        return false;
    }
}
