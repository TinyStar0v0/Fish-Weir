# 1.21.1/libs

这里放 **Jade** 的编译期依赖 jar（Fabric 与 NeoForge 各一份），仅供编译使用，不会被打进发布 jar：

| 文件 | 用于 |
|---|---|
| `Jade-1.21.1-Fabric-15.11.1.jar` | `Fabric/build.gradle` |
| `Jade-1.21.1-NeoForge-15.11.0.jar` | `Xplat/build.gradle`（Xplat 以 NeoForge 版的 Jade 类编译） |

- Forge 1.21.1 **没有** Jade 构建，所以 `Forge/` 的源码集里直接排除了 `integration/jade/**`。
- 不需要 Jade 集成时：删掉这里的 jar，去掉 `Xplat/build.gradle`、`Fabric/build.gradle`、`Neoforge/build.gradle` 里的 `compileOnly files(...)` 行，再删掉 `Fabric/src/main/resources/fabric.mod.json` 里的 `jade` entrypoint 与 `common/integration/jade/` 包。
- 想更新 Jade 版本：从 [Jade 的发布页](https://modrinth.com/mod/jade/versions) 下载对应加载器版本，替换这里的文件并同步修改上面几处 `files(...)` 的文件名。
