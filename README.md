[![Fabric](https://img.shields.io/badge/Mod_Loader-Fabric-blue)](https://fabricmc.net/)
[![Minecraft](https://img.shields.io/badge/Minecraft-26.3-green)](https://www.minecraft.net/)
[![Java CI](https://github.com/umjammer/JustMap/actions/workflows/build.yml/badge.svg)](https://github.com/umjammer/JustMap/actions/workflows/build.yml)
[![GitHub Release Assets](https://github.com/umjammer/JustMap/actions/workflows/publish.yml/badge.svg)](https://github.com/umjammer/JustMap/actions/workflows/publish.yml)
![Java](https://img.shields.io/badge/Java-25-b07219)

# Remote PC Mod.

Run Any OS inside Minecraft!

<img alt="Screenshot" src="pre-pro/screenshot.png" width="480" />

**Warning:** currently in alpha.

This mod allows you to run any machine using VNC.

## Usage

### How to run

Currently, in it's alpha status this is the only way to run it right now:

 - Prepare `MINECRAFT_DIR/config/pcmod/config.properties`
```properties
host=vncserver
port=5900
username=you
password=password
```
 - Get yourself a screen (you could use `/give <username> pcmod:flatscreen`)
 - Right click to place it, and then right click on it again to open the screen and interact with it.
 - mac un-focus: L ctrl + L alt + delete (fn + delete)
 - re-itemize: sneak + right click
 - break the screen: left click (it drops back as an item)

## References

 * https://support.apple.com/guide/remote-desktop/virtual-network-computing-access-and-control-apde0dd523e/mac

### Special thanks

Huge shoutout to the devs at [MCVmComputers](https://github.com/Delta2Force/MCVmComputers) for making their mod. My mod reused a lot of their code to make this work.

## TODO

 * ~~keyboard, mouse doesn't work well~~
   * keyboard: return key doesn't work
   * ~~mouse: not smooth, untraceable cursor movement~~
   * mouse: wheel scrolling is not sent to the remote yet
 * make un-focus keys properties
 * make color depth a property