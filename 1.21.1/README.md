# 1.21.1 — 三加载器工程

本目录是 1.21.1 的**根 Gradle 工程**（Gradle 8.12，Java 21），一次可以构建 Fabric 与 NeoForge；`Forge/` 是另一个独立工程。

```text
1.21.1/
├─ Xplat/       三端共享：Java 源码 + 资源 + 数据生成输出
├─ Fabric/      Fabric 壳
├─ Neoforge/    NeoForge 壳（也是唯一的 datagen 真源）
├─ Forge/       独立工程（ForgeGradle 7，源码级复用 ../Xplat）
├─ buildSrc/    约定插件：multiloader-common / multiloader-loader
└─ libs/        Jade 编译期 jar
```

## 构建

```bash
# Fabric + NeoForge
cd 1.21.1
export JAVA_HOME=<JDK 21>
./gradlew :Fabric:build :Neoforge:build

# Forge（独立工程，需要另跑一次）
cd 1.21.1/Forge
./gradlew build
```

产物：

| 端 | 路径 | 文件名 |
|---|---|---|
| Fabric | `Fabric/build/libs/` | `fishweir-Fabric-1.21.1-3.1.0.jar` |
| NeoForge | `Neoforge/build/libs/` | `fishweir-Neoforge-1.21.1-3.1.0.jar` |
| Forge | `Forge/build/libs/` | `fishweir-forge-1.21.1-3.1.0-port.1.jar` |

## 改代码前必须知道

| 改动类型 | 要动哪里 |
|---|---|
| 纯逻辑 | 只改 `Xplat/src/main/java/...`，三端自动生效（各端把源码目录重新编译进自己的 jar） |
| 任何资源（lang / 模型 / 方块状态 / 配方 / 战利品表 / 贴图 / 标签） | `Xplat` 的 `resources` 或 `generated`，**并且**同步一份到 `Forge/src/main/resources/` |
| 注册 / 入口 / 客户端注册 | 各加载器壳分别改 |
| 数据生成 | 先改 `Neoforge/src/main/java/.../data/` 的 Provider，再 `./gradlew :Neoforge:runData` |

> `Xplat` 不是第四个加载器：Fabric / NeoForge 通过 `buildSrc` 的 `commonJava` / `xplatResources` 配置把它的源码目录和资源目录并进产物；Forge 在 `Forge/build.gradle` 里 `srcDirs '../Xplat/src/main/java'`，并排除 `FarmersDelight.java` 与 `integration/jade/**`。

## 开发运行

```bash
cd 1.21.1 && ./gradlew :Neoforge:runClient   # 或 :Fabric:runClient
cd 1.21.1/Forge && ./gradlew runClient       # 首次需接受 run/eula.txt
```

开发环境下钓鱼阈值会被压到 `48–80` tick，方便测试。

完整避雷清单与升降级指引见 [../docs/PORTING_GUIDE.md](../docs/PORTING_GUIDE.md)。
