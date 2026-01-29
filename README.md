# EYserver Clans

A client-side Fabric mod for Minecraft 1.21.11 that adds a clan/team tagging system. Create clans, manage members with ranked hierarchies, and display clan tags above player nametags in real time.

Built for the EYserver community at `play.eyserver.com`, but configurable for use on any server.

## Features

### Clan Management
- Create and manage clans with a unique name and short tag (e.g. `[ADF]`)
- Customizable tag colors from a palette or hex input
- One clan per player (owner). Members can belong to one clan at a time.
- Disband, leave, or transfer ownership

### Rank Hierarchy
- Four default ranks: Leader, Officer, Member, Recruit
- Create custom ranks with configurable permission levels
- Granular permission system controlling who can invite, kick, promote, demote, modify settings, manage ranks, set relations, or disband
- Promotion restricted to ranks below the promoter's own level
- Demotion restricted to members below the demoter's rank

### Player Relations
- Mark players as **Ally** (green indicator), **Enemy** (red indicator), or **K.O.S.** (Kill on Sight, large red label)
- Relation indicators render above targeted players for all clan members
- Commands: `/clan ally`, `/clan enemy`, `/clan kos`, `/clan unmark`

### Tag Rendering
- Clan tags render above player nametags via entity renderer injection
- K.O.S. players display a prominent red **K.O.S.** label
- Ally/Enemy indicators display alongside clan tags
- Configurable tag format, style (bold/normal), and visibility toggles
- Distance-limited rendering (64 blocks)

### Display Scope
- **Main Server**: Only show tags on `play.eyserver.com`
- **Global**: Show tags on all servers
- **Specific Servers**: Show tags on a custom server list

### GUI
- In-game clan menu (default keybind: `K`)
- Clan creation screen with color picker and tag preview
- Clan management screen with tabbed views for members, relations, and ranks
- Configuration screen for all display and behavior settings
- Admin panel for full oversight of all clans (restricted to a single configured admin UUID)

### Commands

All commands are client-side and use the `/clan` prefix. `/team` is available as an alias.

| Command | Description |
|---|---|
| `/clan create <name> <tag> [color]` | Create a new clan |
| `/clan disband` | Disband your clan (owner only) |
| `/clan invite <player>` | Add a player to your clan |
| `/clan kick <player>` | Remove a member |
| `/clan leave` | Leave your current clan |
| `/clan promote <player>` | Promote a member |
| `/clan demote <player>` | Demote a member |
| `/clan kos <player>` | Mark a player as Kill on Sight |
| `/clan ally <player>` | Mark a player as an ally |
| `/clan enemy <player>` | Mark a player as an enemy |
| `/clan unmark <player>` | Remove a relation marker |
| `/clan info [team]` | View clan information |
| `/clan list` | List all clans |
| `/clan rank create <id> <name> <level>` | Create a custom rank |
| `/clan rank delete <id>` | Delete a rank |
| `/clan rank permission <rank> <perm> grant/revoke` | Modify rank permissions |
| `/clan gui` | Open the clan menu |
| `/clan config` | Open settings |
| `/clan admin` | Open admin panel |
| `/clan reload` | Reload data from disk |

## Installation

1. Install [Fabric Loader](https://fabricmc.net/) 0.18.4+ for Minecraft 1.21.11
2. Install [Fabric API](https://modrinth.com/mod/fabric-api) 0.141.1+
3. Place the mod JAR in your `.minecraft/mods/` folder
4. Launch the game

## Configuration

All settings are stored in `.minecraft/config/eyclans/config.json` and can be edited in-game via `/clan config` or the settings screen.

Clan data is stored in `.minecraft/config/eyclans/teams.json`.

## Building from Source

Requires Java 21+.

```
git clone https://github.com/HackerADF/EYserverClans.git
cd EYserverClans
./gradlew build
```

The built JAR will be at `build/libs/eyclans-<version>.jar`.

## License

Copyright (c) 2026 ADF. All rights reserved.
