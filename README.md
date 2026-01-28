# SkiesEconomy

A Spigot/Bukkit plugin that provides a comprehensive economy system with Vault integration support.

## Features

- **Economy Management**: Complete economy system with balance tracking
- **Player Commands**: Easy-to-use commands for economy interactions
  - `/balance` - Check your current balance
  - `/eco` - Economy administration commands
  - `/pay` - Transfer money to other players
  - `/withdraw` - Withdraw money from your account
- **Vault Integration**: Support for Vault economy provider
- **Persistent Storage**: Economy data management

## Installation

### Prerequisites
- Java 8 or higher
- Maven 3.6 or higher
- Spigot/Bukkit server

### Building from Source

1. Clone or download this repository
2. Navigate to the project directory
3. Run the following Maven command:
```bash
mvn clean package
```
4. The compiled plugin JAR will be available in the `target/` directory
5. Copy the JAR file to your server's `plugins/` folder
6. Restart your server

## Configuration

The plugin can be configured using the `config.yml` file located in the plugin's data folder after first run.

## Project Structure

```
skieseconomy/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/itzacat/
│   │   │       ├── Plugin.java
│   │   │       ├── commands/     (Command implementations)
│   │   │       └── economy/      (Economy management)
│   │   └── resources/           (Configuration files)
│   └── test/
│       └── java/                (Unit tests)
└── pom.xml                      (Maven configuration)
```

## Dependencies

- Spigot/Bukkit API
- Vault API (for economy integration)

## Testing

Run tests with:
```bash
mvn test
```

## License

[Add your license information here]

## Support

For issues, questions, or suggestions, please create an issue in the repository.
