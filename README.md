<img align="right" src="https://github.com/AlexProgrammerDE/PistonQueue/blob/main/images/logo.png?raw=true" height="150" width="150">

[![modrinth](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/available/modrinth_vector.svg)](https://modrinth.com/plugin/pistonqueue)

[![discord](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/social/discord-singular_vector.svg)](https://discord.gg/J9bmJNuTJm) [![kofi](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/donate/kofi-singular_vector.svg)](https://ko-fi.com/alexprogrammerde)

# PistonQueue

**⏰️ Powerful queue plugin for anarchy/survival servers.**

## About

PistonQueue is a powerful, but easy to use queue plugin designed for anarchy and survival servers.
It is a recreation of the 2b2t.org queue system design, but adds a lot of features on top.

## Features

* BungeeCord and Velocity support.
* Queue system with reserved slots.
* Shadow-banning players.
* Built-in support for forcing people into the end void.
* Queue transfers from a lobby or login server after it requests a connection.

## Setup

Check out the [wiki](https://github.com/AlexProgrammerDE/PistonQueue/wiki) for a tutorial on how to set up PistonQueue.

- [Installation Guide](https://github.com/AlexProgrammerDE/PistonQueue/wiki/Installation)
- [Configuration](https://github.com/AlexProgrammerDE/PistonQueue/wiki/Configuration)
- [Commands & Permissions](https://github.com/AlexProgrammerDE/PistonQueue/wiki/Commands-and-Permissions)
- [FAQ & Troubleshooting](https://github.com/AlexProgrammerDE/PistonQueue/wiki/FAQ)

### After login, the player stays in the lobby

PistonQueue handles a proxy transfer request. Your login plugin or lobby
must request that transfer after login succeeds. PistonQueue does not
authenticate players or initiate the transfer. Keep the proxy's existing
authentication settings.

1. Set `enableSourceServer: true` in the proxy plugin's `config.yml`.
2. In the same queue group, add the lobby name to `sourceServers`, the game
   server to `targetServers` and the waiting server to `queueServers`.
   Use the names registered on the proxy.
3. Check that the lobby requests a transfer to the game server. A request
   for another server or a cancelled transfer leaves the queue unchanged.
4. With a free slot, the player reaches the game server. If the queue is
   required, the player enters the waiting server once. Check `alwaysQueue`,
   reserved slots and existing entries when the result differs.

### The waiting server is down

With `kickWhenDown: true`, the proxy requires every server in
`rawKickWhenDownServers` to be online. Keep `%QUEUE_SERVERS%` there if
waiting servers are mandatory. If direct joins should still work when the
game server has room, require only the game server.

```yaml
kickWhenDown: true
rawKickWhenDownServers:
  - '%TARGET_SERVER%'
```

In this configuration the proxy still checks the waiting servers. If a
player must queue, it chooses an online waiting server. If none are available,
the player sees `queueUnavailableMessage` and can reconnect after recovery.
The plugin creates no queue entry for that attempt. Allow the configured
number of successful checks in `minOnlineChecks` before retrying.

## 🌈 Community

Feel free to join our Discord community server:

[![Discord Banner](https://discord.com/api/guilds/739784741124833301/widget.png?style=banner2)](https://discord.gg/J9bmJNuTJm)

This project is in active development, so if you have any feature requests or issues please submit them here on GitHub. PRs are welcome, too. :octocat:

## Contributing and support

Read [the contribution guide](CONTRIBUTING.md) for development and review.
Use [the support guide](SUPPORT.md) for questions and issue routing.
