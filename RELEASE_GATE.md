# 最终发布门禁

本工程采用失败关闭：只有 `release-check` 全部成功，才会在 `build/release/` 生成可部署 JAR 和 SHA-256。

## Windows

```bat
release-check.bat
```

## Linux/macOS

```sh
./release-check.sh
```

该命令依次执行：

1. 离线源码、架构、Wrapper 哈希与版本约束检查；
2. 真实 ModDevGradle/Forge 47.4.10 类路径编译；
3. Access Transformer 目标验证；
4. JUnit 策略与迁移组合测试；
5. 构建 JAR 内容检查；
6. 生成经过校验的 JAR 与 SHA-256。

成功产物：

```text
build/release/hfc_safe_creeper-1.20.1-1.0.3.jar
build/release/hfc_safe_creeper-1.20.1-1.0.3.jar.sha256
```

任何命令失败时，不要部署 `build/libs/` 中可能残留的旧文件。只使用 `build/release/` 中本轮生成的文件。

## 实机门禁

构建成功仍不能替代 Minecraft 实机验收。部署到隔离测试服后，按 README 的部署验收清单测试，并确认旧数据包已经禁用。
