# Security policy

## Supported versions

Only the latest release gets fixes. Sakinah TV is debug-signed on purpose, so every release installs over the
previous one: update rather than staying on an old APK.

## What counts

Sakinah TV runs with more access than most apps, so these matter most:

- **The accessibility service** (`RemoteKeys`). It can see key presses. Anything that makes it read, keep or
  send more than the buttons it handles is a security bug.
- **Secure settings.** With the `WRITE_SECURE_SETTINGS` grant Sakinah TV writes TCL's button mappings
  (`CustomKeyList`, `CustomKey_<n>`). A way to make it write other settings, or mappings that crash or take
  over the TV, is a security bug.
- **Network.** The only connections allowed are the chosen station's or reciter's stream (`Radio.STATIONS`,
  `Surahs`), with plain HTTP for the Cairo stream only; Open-Meteo for the weather, over HTTPS; and GitHub for the
  weekly update check, over HTTPS. Any other request, or a way to point one elsewhere, is a security bug.
- **Updates** (`Updates`). Anything that gets an APK installed that did not come from the repo's own release, or
  installed without the TV's confirmation, is a security bug.
- **Exported components and intents** that let another app start the call, change settings or launch apps
  as Sakinah TV.
- **The phone app** (`installer/`). It runs shell commands on the TV over ADB. A way to make it run others, or to
  connect it to a TV its user did not pick, is a security bug.
- **The page to share** (`site/`) if it can be made to run script from somewhere else.

Not in scope: the TV's firmware itself, someone with physical access to the remote or to ADB, and the radio
stations' own servers.

## Reporting

Please don't open a public issue. Report privately through GitHub:
[**Report a vulnerability**](https://github.com/engao2011-coder/islamic--clear-tv-launcher/security/advisories/new).

Include the TV model and Android version, the Sakinah TV version, steps to reproduce and what an attacker gains.
Leave out your Wi-Fi name, IP addresses and serial numbers.

You'll get a reply within a week. Once a fix is released, the advisory is published with credit to you,
unless you'd rather stay anonymous.
