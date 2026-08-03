# ATP Safe Creeper — Forge 1.20.1 Server Port

> 当前交付状态：1.0.3 完整源码发布候选版。生产源码严格编译、穷举策略测试、事件/迁移集成测试与可重复发布门禁均已通过；当前执行环境无法联网下载 Gradle/Forge 依赖，因此真实 Forge 构建和专用服实测仍须由 `release-check` 在联网环境完成。详见 `VALIDATION_REPORT.md`。

仅服务端 Forge 1.20.1 模组。玩家客户端不需要安装。

本项目将 ATP Safe Creeper 数据包改为事件驱动实现：

- 仅在苦力怕或恶魂大火球真实爆炸时处理，不再每 Tick 扫描实体；
- 清空爆炸受影响方块列表，保留原版实体伤害、距离、遮挡、护甲和附魔计算；
- 完全无害模式同时清空受影响实体列表；
- 烟花只在真实爆炸时生成，不再使用区域效果云、盔甲架和替代苦力怕；
- 闪电苦力怕概率只对每个原版苦力怕判定一次；
- 可选自然音效使用有界优先队列，不扫描全世界实体；
- 不修改全局 `mobGriefing`；
- 只处理精确的 `minecraft:creeper` 与 `minecraft:fireball`，不会误改模组子类。

## 默认配置

默认值与服务器当前启用状态一致：

```toml
[protection]
creeperProtectionMode = "ALL_TERRAIN"
ghastFireballTerrainProtection = true

[effects]
fireworkMode = "CREEPER_AND_FIREBALL"
visualFireworksDealDamage = false
suppressFireworkLaunchSound = true
naturalCreeperSounds = false

[spawning]
poweredCreeperChance = 5
```

世界启动后，配置生成于：

```text
world/serverconfig/atp_safe_creeper-server.toml
```

`poweredCreeperChance` 和 `naturalCreeperSounds` 为世界重启生效项，避免对已存在实体进行半途重判或遗漏调度。

## 保护模式对应原数据包 #1

| 模组值 | 原数据包值 | 行为 |
|---|---:|---|
| `DISABLED` | 0 | 原版行为 |
| `ALL_TERRAIN` | 1 | 所有苦力怕保留实体伤害，但不破坏方块 |
| `NORMAL_ONLY` | 2 | 仅普通苦力怕不破坏方块 |
| `POWERED_ONLY` | 3 | 仅闪电苦力怕不破坏方块 |
| `HARMLESS` | 4 | 所有苦力怕不伤害实体，也不破坏方块 |

## 从旧数据包迁移

1. **先从 `world/datapacks/` 移除或禁用旧 ATP Safe Creeper 数据包。** 同时保留会让旧 Tick Function 继续运行。旧数据包曾短暂切换全局 `mobGriefing`；若服务器恰好在切换窗口停机，请在迁移前使用 `/gamerule mobGriefing` 核对当前值。模组不会擅自覆盖管理员设置。
2. 将构建出的 JAR 放入后端服务器 `mods/`。
3. 客户端无需安装。
4. 启动后，模组会在旧实体加载时进行窄范围迁移：
   - 只处理带 `sc_environment`、`sc_no_damage`、`sc_cancel` 或 `sc_spawn_test` 的原版苦力怕；
   - 将旧数据包写入的 `ExplosionRadius` 恢复为原版存储值 `3`；
   - 清除旧的 Unluck 标记效果和 ATP 标签；
   - 将 `sc_spawn_test` 转换为模组的一次性判定标记，避免重复抽取；
   - 删除形态完全匹配旧数据包的 `sc_fl_fb` 火球追踪盔甲架。
5. 使用 `/atpsafecreeper status` 查看配置和本次运行迁移计数。

迁移不会无条件改写所有苦力怕，因此其他模组或管理员创建的自定义爆炸半径实体不会被误改。

旧 `safe_creeper`、`safe_creeper_timer` 记分板目标不会影响模组。确认不再回退数据包后，可人工删除。

## 构建

要求：

- JDK 17；
- 可访问 Gradle、NeoForged 和 Forge/Minecraft 开发依赖仓库。

Windows 最终门禁：

```bat
release-check.bat
```

也可以运行 `build.bat`，它会转交给同一个最终门禁。Linux/macOS 使用：

```sh
./release-check.sh
```

只有全部检查成功后，才会生成：

```text
build/release/atp_safe_creeper-1.20.1-1.0.3.jar
build/release/atp_safe_creeper-1.20.1-1.0.3.jar.sha256
```

不要部署 `build/libs/` 中可能来自旧构建的文件。完整门禁说明见 `RELEASE_GATE.md`。项目还附带 `tools/verify_source.py`、Gradle `verifyArchitecture`、`verifyBuiltJar`、JUnit 测试与 `.github/workflows/build.yml`。

## 与旧数据包的明确行为差异

- 旧数据包通过 `ExplosionRadius=0`、替代苦力怕和短暂修改 `mobGriefing` 复刻伤害；本模组直接修改 Forge 爆炸结果，不影响村民耕种、捡拾或其他依赖 `mobGriefing` 的行为。
- 旧数据包把恶魂火球 `ExplosionPower` 改为 0；本模组按“地形防爆”语义保留原版火球实体伤害和击退，只移除方块破坏。
- 旧数据包的 UUID 记分板取模可能受有符号余数影响；本模组使用真正的 0–99 随机判定，使 `5` 表示约 5%。
- 原数据包烟花可能造成额外伤害；本模组默认 `visualFireworksDealDamage=false`，烟花仅作视觉效果。

## 部署验收

至少完成以下测试后再放入正式服：

1. 普通苦力怕：玩家受伤，方块完整。
2. 闪电苦力怕：伤害明显高于普通苦力怕，方块完整。
3. `HARMLESS`：实体和方块均不受影响。
4. `NORMAL_ONLY`、`POWERED_ONLY`：只保护对应类型。
5. 恶魂大火球：直接命中和爆炸实体伤害存在，方块完整。
6. 默认烟花不产生额外伤害，且每次受保护爆炸只生成一次。
7. `/gamerule mobGriefing` 始终保持管理员原值。
8. 旧数据包苦力怕迁移后仍有正常爆炸伤害，且自定义无 ATP 标签苦力怕不被改写。
9. 仅后端安装模组时，未安装客户端可经 Velocity/PCF 正常进入。
10. Spark 中原 `ServerFunctionManager -> CommandFunction -> NbtPredicate -> Creeper.save` 热点消失。

详细验证状态见 `VALIDATION_REPORT.md` 和 `BUILD_STATUS.md`。

## 许可与署名

MIT。原数据包作者 Dreamy_Blaze；Forge 事件化移植说明见 `NOTICE.md`。
