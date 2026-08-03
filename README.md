# HFC Safe Creeper — Forge 1.20.1 服务端模组

仅服务端安装的 Forge 1.20.1 模组，玩家客户端无需安装。

原 ATP Safe Creeper 数据包的事件驱动移植，功能一致：

- 苦力怕、恶魂大火球保留实体伤害，但不破坏地形；
- 可选完全无害模式（实体与地形均不受影响）；
- 受保护爆炸生成随机视觉烟花（默认纯视觉：无伤害、不破坏方块、无爆炸音效）；
- 首次出现的苦力怕有 5% 概率带电（可配置）；
- 不修改全局 `mobGriefing`。

## 配置

世界启动后生成 `world/serverconfig/hfc_safe_creeper-server.toml`：

- `creeperProtectionMode = "ALL_TERRAIN"`：苦力怕防爆模式（DISABLED / ALL_TERRAIN / NORMAL_ONLY / POWERED_ONLY / HARMLESS）
- `ghastFireballTerrainProtection = true`：恶魂火球防爆
- `fireworkMode = "CREEPER_AND_FIREBALL"`：烟花生成模式（DISABLED / CREEPER / CREEPER_AND_FIREBALL / FIREBALL）
- `visualFireworksDealDamage = false`：视觉烟花是否造成伤害
- `suppressFireworkLaunchSound = true`：抑制烟花发射音
- `naturalCreeperSounds = false`：苦力怕自然音效（世界重启生效）
- `poweredCreeperChance = 5`：苦力怕带电概率 %（世界重启生效）

## 从旧数据包迁移

1. 先从 `world/datapacks/` 移除或禁用旧 ATP Safe Creeper 数据包；若服务器恰在旧数据包切换 `mobGriefing` 的窗口停机，迁移前用 `/gamerule mobGriefing` 核对当前值（模组不会擅自修改）。
2. 将 JAR 放入服务端 `mods/` 后启动，模组会自动迁移旧实体（恢复爆炸半径、清除旧标签、抑制旧追踪实体）。
3. 使用 `/hfcsafecreeper status`（需权限 2）查看配置与本次运行迁移统计。

## 构建

要求：JDK 17，可访问 Gradle、NeoForged 和 Forge/Minecraft 依赖仓库。

Windows：

```bat
release-check.bat
```

Linux/macOS：`./release-check.sh`

全部检查通过后生成 `build/release/hfc_safe_creeper-1.20.1-1.0.3.jar` 及 SHA-256。只部署 `build/release/` 产物，勿使用 `build/libs/` 中可能残留的旧文件。

## 部署验收

正式服上线前至少验证：普通/闪电苦力怕爆炸时玩家受伤但方块完整；HARMLESS 模式实体与方块均无影响；恶魂大火球直接命中与爆炸伤害存在但方块完整；视觉烟花不产生附加伤害、不破坏方块、无爆炸音效；`mobGriefing` 始终保持管理员原值；旧数据包苦力怕迁移后正常爆炸；未安装模组的客户端可正常进入。

## 许可与署名

MIT。原数据包作者 Dreamy_Blaze；Forge 事件化移植说明见 `NOTICE.md`。
