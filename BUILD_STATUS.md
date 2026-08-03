# 构建状态

更新日期：2026-08-03  
版本：1.0.3

## 当前已通过

- Java 17 生产源码严格编译：`-Xlint:all -Werror`（详细 Forge/Minecraft API 边界桩）；
- 151 项穷举策略/迁移断言；
- 36 项事件、迁移、烟花、概率、调度器集成断言；
- JUnit 测试源码严格编译，并补充全部保护模式/带电状态/烟花模式和全部旧标签组合；
- 173 项离线源码、架构、版本与供应链完整性检查；
- 重复执行验证：已有 `build/`、`.gradle/` 输出不会再被误判为源码污染；
- 生成元数据、JSON、Access Transformer 静态检查；
- Gradle Wrapper JAR 与 8.12.1 分发包 SHA-256 固定；
- 构建脚本新增 `verifyBuiltJar`：检查最终 JAR 内的服务端元数据、AT、核心类，并拒绝旧数据包函数或客户端类；
- 发布隔离：每次 `check` 先删除旧发布目录；`prepareRelease` 再依赖完整 `check` 生命周期，只有架构、JUnit 与 JAR 门禁全部成功才向 `build/release/` 写入 JAR 与 SHA-256；
- 无客户端类、全实体 Tick 扫描、完整实体 NBT 序列化、私建线程或 `mobGriefing` 修改。

## 当前环境阻断

本容器无法解析外部域名。最终命令：

```text
./gradlew clean check build --no-daemon
```

在下载 Gradle 8.12.1 分发包前因 `UnknownHostException: services.gradle.org` 终止，尚未进入项目求值。该失败不是代码或 Gradle 脚本编译结果。

因此当前仍未在本环境完成：

- 真实 ModDevGradle/Forge 47.4.10 类路径构建；
- Access Transformer 真实目标应用；
- 真实 JUnit 执行；
- 专用服务端启动；
- Velocity/PCF 无客户端模组登录；
- 游戏内爆炸、恶魂火球、烟花与旧实体迁移实测。

## 最终命令

在联网且可使用 JDK 17 的机器运行：

```bat
release-check.bat
```

成功产物必须位于：

```text
build/release/atp_safe_creeper-1.20.1-1.0.3.jar
build/release/atp_safe_creeper-1.20.1-1.0.3.jar.sha256
```

在该命令和 README 实机验收全部通过前，本工程应称为源码发布候选版，不能虚假标记为“真实生产服已验证版”。
