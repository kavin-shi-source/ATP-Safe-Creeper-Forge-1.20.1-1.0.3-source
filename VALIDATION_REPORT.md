# ATP Safe Creeper 1.0.3 验证报告

日期：2026-08-03

## 结论边界

修复后的离线门禁全部通过，当前没有已知的 P0/P1 静态阻断项。当前执行环境无法解析 `services.gradle.org`，因此真实 ModDevGradle/Forge 依赖解析、完整 Gradle 构建和专用服务器实机验证无法执行。

结论必须准确表述为：

> **1.0.3 是完整源码发布候选版；不是已经在真实 Forge/Velocity 生产环境完成验证的最终 JAR。**

## 已修复项目

| 级别 | 项目 | 结果 |
|---|---|---|
| P0 | 旧数据包实体保留 `ExplosionRadius=0` | 仅依据旧 ATP 标签迁移，恢复原版存储值 3 |
| P0 | 闪电苦力怕旧半径恢复错误 | 统一恢复存储值 3，带电倍率交由原版爆炸逻辑 |
| P1 | `instanceof` 误处理模组子类 | 限定精确 `EntityType.CREEPER/FIREBALL` |
| P1 | 其他监听器重新加入爆炸目标 | HIGHEST 预清理 + LOWEST 最终清理 |
| P1 | 旧 Unluck/ATP 标签残留 | 窄范围迁移并清理 |
| P1 | 0% 概率可被重新判定 | 首次出现即先写一次性标记 |
| P1 | 音效任务陈旧覆盖 | UUID + 单调 token 收敛 |
| P1 | 旧火球追踪盔甲架无明确移除原因 | `discard()` 后再取消加入 |
| P1 | 版本范围过宽 | Minecraft `[1.20.1,1.20.2)`；Forge `[47.4.10,48)` |
| P1 | 运行中修改烟花伤害配置改变在途火箭语义 | 每个烟花生成时固化 harmless 标记 |
| P1 | 第二次构建会被源码校验器误报 | 生成目录被安全忽略，源码目录外 class 仍失败关闭 |
| P1 | 构建成功但错误部署旧 `build/libs` JAR | 仅向 `build/release` 输出经 JAR 内容校验的发布物 |
| P1 | 测试尚未结束就提前写入发布目录 | `prepareRelease` 改为依赖完整 `check` 生命周期 |
| P1 | 本轮失败后残留上一轮发布物 | 每次 `check` 前删除旧 `build/release` |
| P1 | 构建产物缺少元数据/AT/核心类 | `verifyBuiltJar` 检查并失败关闭 |

## 已执行验证

- 穷举策略与迁移规则：`PASS ... checks=151`；
- 旧实体迁移集成：`PASS ... checks=10`；
- 爆炸事件集成：`PASS ... checks=10`；
- 闪电概率与烟花快照集成：`PASS ... checks=11`；
- 自然音效调度器：`PASS ... checks=5`；
- 生产源码：Java 17、`-Xlint:all -Werror` 编译通过（详细 API 边界桩）；
- JUnit 测试源码：Java 17、`-Xlint:all -Werror` 编译通过；
- 离线源码完整性：`PASS ... checks=173`；
- `gradlew` 与 `release-check.sh` shell 语法：通过；
- 验证器重复运行和生成目录容忍边界：通过；
- Gradle Wrapper JAR SHA-256：`2db75c40782f5e8ba1fc278a5574bab070adccb2d21ca5a6e5ed840888448046`；
- Gradle 8.12.1 分发包 SHA-256 已固定：`8d97a97984f6cbd2b85fe4c60a743440a347544bf18818048e611f5288d46c94`。

原始结果见 `VALIDATION_OUTPUT.txt`。

## 无法在当前环境完成的真实门禁

最终 Gradle 尝试在项目求值前失败：

```text
Downloading https://services.gradle.org/distributions/gradle-8.12.1-bin.zip
java.net.UnknownHostException: services.gradle.org
```

因此尚未执行：

- ModDevGradle 真实项目求值；
- Forge 47.4.10 真实类路径编译；
- Access Transformer 真实目标校验；
- JUnit 真实运行；
- JAR 内容门禁真实执行；
- 专用服务端启动；
- Velocity/PCF 无客户端模组登录；
- 游戏内行为和高峰 Spark 复测。

## 外部最终发布门禁

在联网的 JDK 17 环境运行：

```bat
release-check.bat
```

必须成功生成 `build/release/` 下的 JAR 和 SHA-256，随后按 README 完成隔离测试服验收。任何一步失败，都不应部署到正式服。
