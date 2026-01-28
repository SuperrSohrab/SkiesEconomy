package com.itzacat;

import com.itzacat.commands.BalanceCommand;
import com.itzacat.commands.EcoCommand;
import com.itzacat.commands.PayCommand;
import com.itzacat.commands.WithdrawCommand;
import com.itzacat.economy.EconomyManager;
import com.itzacat.economy.VaultEconomyProvider;
import com.itzacat.events.MoneyNoteListener;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

/*
 * skieseconomy java plugin
 */
public class Plugin extends JavaPlugin
{
  private static final Logger LOGGER = Logger.getLogger("skieseconomy");
  private EconomyManager economyManager;
  private VaultEconomyProvider vaultEconomyProvider;

  @Override
  public void onEnable()
  {
    // Save default config
    saveDefaultConfig();
    
    // Initialize economy manager
    double startingBalance = getConfig().getDouble("economy.starting-balance", 1000.0);
    economyManager = new EconomyManager(getDataFolder(), startingBalance);
    
    // Register commands
    getCommand("balance").setExecutor(new BalanceCommand(economyManager));
    getCommand("pay").setExecutor(new PayCommand(economyManager));
    getCommand("eco").setExecutor(new EcoCommand(economyManager));
    getCommand("withdraw").setExecutor(new WithdrawCommand(economyManager, this));
    
    // Register event listeners
    getServer().getPluginManager().registerEvents(new MoneyNoteListener(this, economyManager), this);
    
    // Setup Vault integration if enabled
    if (getConfig().getBoolean("economy.use-vault", true)) {
      setupVault();
    }
    
    LOGGER.info("skieseconomy enabled");
  }

  @Override
  public void onDisable()
  {
    // Save all balances
    if (economyManager != null) {
      economyManager.saveBalances();
    }
    
    LOGGER.info("skieseconomy disabled");
  }
  
  private void setupVault() {
    if (getServer().getPluginManager().getPlugin("Vault") == null) {
      LOGGER.warning("Vault not found! Vault integration disabled.");
      return;
    }
    
    String currencySingular = getConfig().getString("economy.currency-name-singular", "Dollar");
    String currencyPlural = getConfig().getString("economy.currency-name-plural", "Dollars");
    
    vaultEconomyProvider = new VaultEconomyProvider(economyManager, currencySingular, currencyPlural);
    
    getServer().getServicesManager().register(
        Economy.class,
        vaultEconomyProvider,
        this,
        ServicePriority.Highest
    );
    
    LOGGER.info("Vault integration enabled!");
  }
  
  public EconomyManager getEconomyManager() {
    return economyManager;
  }
}
