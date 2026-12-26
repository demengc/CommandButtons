# CommandButtons

CommandButtons runs commands when a player clicks a block or steps on a pressure plate. Each button
can have several locations, commands, and messages, with its own permission, cooldown, and cost.

Downloads, setup, commands, permissions, and configuration are covered on the [SpigotMC
page](https://www.spigotmc.org/resources/60991/).

## Requirements

- Spigot or Paper for the latest Minecraft version. Older versions are not supported.
- Java 25
- [Vault](https://www.spigotmc.org/resources/34315/) and an economy plugin (optional, for button
  costs)

## Development

Building needs Maven and JDK 25. Newer JDKs don't work with the Lombok version in `pom.xml`. If you
use [mise](https://mise.jdx.dev/), `mise install` installs the right JDK.

```bash
git clone https://github.com/demengc/CommandButtons.git
cd CommandButtons
mvn package
```

The plugin is `target/CommandButtons-<version>.jar`. The `original-` JAR next to it lacks the
bundled libraries and won't run on a server.

Commands, menus, configuration files, and most utilities come from
[PluginBase](https://demeng.gitbook.io/pluginbase). The code is in
`src/main/java/dev/demeng/commandbuttons`:

| Path | Contents |
|---|---|
| `CommandButtons.java` | Startup, configuration files, and the Vault hook |
| `command` | The `/commandbuttons` command |
| `listeners` | Block interactions that trigger buttons |
| `manager` | Loading and saving buttons in `data.yml` |
| `menus` | The button list and editor |
| `model` | A button and what happens when it is used |
| `util` | Location format used in `data.yml` |

When you change something, keep existing servers working:

- **Saved buttons:** buttons in `data.yml` from earlier versions must still load.
- **Configuration files:** servers keep their old files after an update. If a change makes old files
  unusable, raise `config-version` in the file and its constant in `CommandButtons.java`. The plugin
  then refuses to load older files.
- **Minecraft updates:** update `spigot-api` in `pom.xml` and `api-version` in `plugin.yml`, then
  test on both Spigot and Paper.

## Contributing

Bug reports and pull requests are welcome. For larger changes, open an issue first. You can also ask
questions on [Discord](https://demeng.dev/discord).

## License

[MIT](LICENSE.txt)
