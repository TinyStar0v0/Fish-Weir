# 1.18.2 — Forge

独立工程，**不复用** 1.21.1 的任何源码或资源：源码、资源、JEI 集成都在 `Forge/` 内自成一份。

```text
1.18.2/
└─ Forge/
   ├─ src/main/java/com/tinystar/fishweir/   完整实现（含 JEI 分类）
   ├─ src/main/resources/                     1.18.2 格式的静态资源
   ├─ gradle/ + gradlew                       自带的 Gradle wrapper
   └─ build.gradle                            ForgeGradle 6 + reobfJar
```

## 构建

```bash
cd 1.18.2/Forge
JAVA_HOME=<JDK 17> ./gradlew build
```

产物：`Forge/build/libs/fishweir-forge-1.18.2-3.1.0-port.1.jar`
目标环境：Forge `40.3.12`、Java 17。

只跑服务端时可以加 `-x downloadAssets` 跳过 FG6 的客户端资源下载：

```bash
JAVA_HOME=<JDK 17> ./gradlew runServer -x downloadAssets
```

## 这一端的特殊性

| 项 | 1.18.2 写法 | 对应 1.21.1 写法 |
|---|---|---|
| 随机数 | `java.util.Random` | `RandomSource` |
| 文本组件 | `new TranslatableComponent(...)` | `Component.translatable(...)` |
| 打开菜单 | `NetworkHooks.openGui(...)` | `player.openMenu(...)` |
| 注册表 | `ForgeRegistries.*` | `BuiltInRegistries.*` |
| 区间随机 | `random.nextInt(max - min + 1) + min` | `nextIntBetweenInclusive(min, max)` |
| 数据包目录 | `recipes/`、`loot_tables/`、`advancements/`、`tags/items/` | `recipe/`、`loot_table/`、`advancement/`、`tags/item/` |
| `pack.mcmeta` | 资源 8 / 数据 9 | 资源 34 / 数据 48 |
| 群系标签 | `#forge:is_water`、`#forge:is_swamp` | `#c:is_aquatic`（+ 原版 `#minecraft:is_ocean/river`） |
| 混淆 | `jar.finalizedBy 'reobfJar'`（必需） | 不需要 |
| 堆叠上限 | 只能落在容器层（`Slot` 没有覆写点） | `FishtrapCollectSlot#getMaxStackSize` |

## 这一端**没有**的功能

1.18.2 是**冻结基线**，只保留上游的基础玩法：

- 没有升级插槽、没有 6 个升级物品
- 没有坚固鱼梁
- 没有模组独立创造标签页（方块仍注册在装饰性方块 `TAB_DECORATIONS`）
- 没有 Jade 集成

这些功能只在 1.21.1 三端提供。除非要专门维护 1.18.2，否则请勿在此目录做批量改动——它和 1.21.1 的类名相同但实现不同，脚本误改会直接破坏历史基线。
