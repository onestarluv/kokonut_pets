<img src="https://i.ibb.co/7RYYYZb/spigot-mcpets-banner.png" alt="MC Pets logo">

Welcome to MC Pets!

Navigate through the [wiki pages](https://mcpets.gitbook.io/mcpets/) to find whatever information you need about the plugin.
Looking for help ? Join the [Discord](https://discord.com/invite/p7QTm2gUyf) !

<img src="https://i.imgur.com/saPEOAJ.png" alt="Requirements">

✨ Check the [requirements on the Wiki](https://mcpets.gitbook.io/mcpets/common-issues/common-issues/requirements).

<img src="https://i.imgur.com/KadwjCO.png" alt="Features">

⭕ **3D modeled pets** with behaviors, skills, and effects from MythicMobs and Kokonut_Model

⭕ Create **mounts** using Kokonut_Model and use them with Kokonut_Pets

⭕ Unique **inventory** per pet

⭕ **Pet statistics** with MCPets 3.0.0 : experience, health, damage modifiers for skills and more

⭕ **Taming**, **evolutions** and **pet food** system with MCPets 3.0.0

⭕ Customizable **in-game GUI interface** : summon pets, show their stats, custom names, mount, skins, inventory... Organizable in categories

⭕ **Give orders** to your pets using the Signal Stick

⭕ Permission-based system and **customizable permission for each pet**, showing the pet or not in the GUI depending on the player having the permission for it

⭕ **Flags** to manage pet interactions with WorldGuard

⭕ MySQL support

⭕ **Velocity cross-server pet sync** — active pets follow players seamlessly between servers on a Velocity network *(see [mcpets-velocity/README.md](mcpets-velocity/README.md))*

✨ Need a demo pet to start with ? Check out [Sleepy the Otter](https://mcmodels.net/products/11051/sleepy-the-otter) !

---

## 에고버스: 펫 가방 재료 사용 (`PetBagService`)

`data/inventories/PetBags`가 Core `api/pet/PetBagService`를 Bukkit 서비스로 등록합니다. Kokonut-Enchants의 자동 수리 각인이 소환 중인 펫의 가방에서 아르카늄을 꺼내 쓸 때 부릅니다.

- 메인 스레드에서 메모리에 있는 가방만 봅니다. 가방 화면이 열려 있으면 화면과 같은 객체에서 빼므로 바로 반영됩니다.
- 펫을 소환하지 않았거나, 접속 직후 불러오는 중이거나, `/펫 리로드` 중이면 0개를 돌려줍니다.
- 쓴 즉시 DB 저장을 DB 스레드에 맡깁니다.

## 에고버스: 경험치·레벨 관리 명령어

관리자(`mcpets.admin`)만, 이 서버에 접속 중이고 그 펫을 가진 플레이어에게 씁니다. 바꾸는 즉시 소환 중인 펫에 반영하고 저장합니다.

- `/펫 경험치 설정 <플레이어> <펫ID> <값>`: 경험치를 그 값으로 바꾸고 레벨을 맞춥니다. 내릴 수도 있고 레벨업 알림은 없습니다.
- `/펫 경험치 추가 <플레이어> <펫ID> <값>`: 경험치를 더합니다. 기준을 넘으면 평소처럼 레벨업합니다(알림·스킬·진화).
- `/펫 레벨 <플레이어> <펫ID> <레벨>`: 그 레벨이 시작되는 경험치로 바꿉니다. 알림은 없습니다.

## 에고버스: 펫 데이터 저장과 서버 이동

플레이어 펫 데이터(가방·레벨·이름)는 `<접두사>mcpets_player_data`의 한 줄입니다. 어느 서버가 쓰는 중인지는 `<접두사>mcpets_player_session`(uuid, token)에 적습니다(`data/sql/PlayerSessions`, 시작할 때 자동 생성).

- 접속: 이전 서버가 마지막 저장을 끝내고 놓아줄 때까지 0.25초마다 확인하고 읽습니다. 이전 서버가 비정상 종료됐으면 10초 뒤 넘겨받습니다. DB 오류면 1초마다 다시 시도합니다. 그동안은 가방을 열거나 진화할 수 없고, 저장도 하지 않습니다.
- 저장: 접속해서 끝까지 불러온 플레이어만 저장합니다. 소유 확인·삭제·추가가 한 트랜잭션이고, 다른 서버가 넘겨받은 뒤의 늦은 저장은 버립니다. 저장할 때마다 메모리의 실제 가방 내용을 담습니다.
- 퇴장·서버 종료: 저장한 다음 놓아줍니다(`Databases.closePlayer`, `closeConnection`).
- 가방 화면은 연 사람이 아니라 가방 주인에게 저장합니다. `/펫 가방 <플레이어> <펫ID>`와 `/펫 통계초기화 <플레이어>`는 그 서버에 접속 중인 플레이어만 대상으로 합니다.
- 진화하면 가방 내용을 새 펫으로 옮기고 이전 펫 가방은 비웁니다. 넘치면 주인 인벤토리, 그다음 발밑입니다.
- 등급이 내려가 가방이 줄어도 아이템이 다 들어가지 않으면 크기를 유지합니다.
- **DB를 함께 쓰는 모든 서버의 Pets JAR를 같이 교체해야 합니다.** 옛 버전은 세션을 확인하지 않습니다.

---

## Velocity Cross-Server Sync

This fork adds a companion Velocity proxy plugin (`mcpets-velocity/`) that keeps a player's active pet consistent across all synced servers in your network.

**How it works:**
- When a player switches to a synced server, their active pet is saved to the shared MySQL database and automatically spawned on the destination server
- Revoking a pet on any server clears the record network-wide — no ghost spawns
- Only servers listed under `synced-servers` in the Velocity config participate; all other servers are unaffected

**Quick setup:**
1. Enable MySQL in MCPets and point all synced servers at the same database
2. Set `Velocity.Enabled: true` in MCPets `config.yml` on each synced server
3. Drop `MCPets-Velocity-<version>.jar` into your Velocity proxy's `plugins/` folder
4. Configure which servers to sync in `plugins/mcpets-velocity/config.yml` on the proxy

See [mcpets-velocity/README.md](mcpets-velocity/README.md) for full setup instructions and configuration options.

---

<img src="https://i.ibb.co/Sn460M4/patreon-advantages.png" alt="Patreon advantages">

⭕ Download some exclusive content and monthly releases on the [Patreon](https://www.patreon.com/tofnocsy_workshop)

⭕ Get involved in the creation progress by picking your favorite model in a monthly selection

⭕ Access a patron-only channel on my [Discord's workshop](https://discord.gg/p7QTm2gUyf)

# ✨ Partner ✨

Download more pets on [MCModels.net](https://mcmodels.net/)

![image](https://cdn.discordapp.com/attachments/884364895108366336/909534639650136064/partnered.png)

