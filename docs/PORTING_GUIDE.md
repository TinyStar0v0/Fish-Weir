# Fish Weir: Bait & Wait — 工程要点 / 避雷 / 升降级指南

> 适用版本：3.1.0（`fishweir`），Minecraft 1.21.1 + 1.18.2 双基线
> 本文是对 `PORT_NOTES.md` 的补充：`PORT_NOTES.md` 记录"改了什么"，本文记录"为什么这么做、以后怎么改"。
> 所有结论均来自本仓库实际构建与专用服务端实机验证，未验证项在文末单列。

---

## 0. 一页速查

| 项 | 值 |
|---|---|
| mod id / 包名 | `fishweir` / `com.tinystar.fishweir` |
| 版本 | `3.1.0`（Forge 系独立工程为 `3.1.0-port.1`） |
| 主基线 | Minecraft 1.21.1，Java 21 |
| 次基线 | Minecraft 1.18.2，Java 17 |
| 加载器 | Fabric、NeoForge、Forge（1.21.1 与 1.18.2 各一套） |
| 发布产物 | `dist/*.jar`（3 个 1.21.1 + 1 个 1.18.2） |
| 许可 | MIT（上游 Uraneptus / 美术 toomanykitkats） |

构建命令（JDK 21 用于 1.21.1，JDK 17 用于 1.18.2）：

```bash
# 1.21.1：Fabric + NeoForge（根工程，Gradle 8.12 wrapper）
export JAVA_HOME="$HOME/.gradle/jdks/eclipse_adoptium-21-amd64-windows.2"
./gradlew :Fabric:build :Neoforge:build

# 1.21.1：Forge（独立工程，Gradle 9.3.1 wrapper）
cd 1.21.1/Forge && ./gradlew build

# 1.18.2：Forge（独立工程，JDK 17 + reobfJar）
cd 1.18.2/Forge && JAVA_HOME=/path/to/jdk-17 ./gradlew build
# 只跑服务端时可加 -x downloadAssets 跳过客户端资源下载
```

---

## 1. 工程结构：一个 Xplat + 三个壳 + 一个独立老版本

```
FishWeir/
├─ Xplat/              共享 Java 源码 + 共享资源 + 数据生成输出（1.21.1 三端共用）
├─ Fabric/             壳：Fabric 注册实现、客户端入口、fabric.mod.json
├─ Neoforge/           壳：NeoForge 注册实现、数据生成器（datagen 唯一真源）、客户端事件
├─ 1.21.1/Forge/       独立 Gradle 工程，源码级复用 ../Xplat/src/main/java，静态资源自带副本
└─ 1.18.2/Forge/       完全独立的 1.18.2 工程（源码、资源、JEI 都是自己一份）
├─ buildSrc/           两个约定插件：multiloader-common / multiloader-loader
├─ libs/               Jade 编译期 jar（Fabric 与 NeoForge 各一份，Forge 1.21.1 不用）
├─ docs/renders/       坚固鱼梁贴图生成脚本与 3D 渲染图
├─ dist/               已构建的可分发 jar
└─ PORT_NOTES.md       移植日志
```

### 1.1 多加载器复用机制（改代码前必须理解）

`buildSrc/src/main/groovy/multiloader-common.gradle` 里，Xplat 暴露两个「可消费配置」：

- `commonJava`：`sourceSets.main.java.sourceDirectories`（源码目录，不是 class）
- `xplatResources`：`sourceSets.main.resources.sourceDirectories`

`multiloader-loader.gradle` 让 Fabric / NeoForge：

- `compileJava` 直接 `source(configurations.commonJava)` —— **Xplat 的 .java 是被重新编译进各端 jar 的**，不是依赖 jar；
- `processResources` 把 `xplatResources` 合并进来 —— 所以 Xplat 的资源会自动出现在 Fabric / NeoForge 产物里。

`1.21.1/Forge` 不用这套 Groovy 约定，而是在自己的 `build.gradle` 里：

```groovy
sourceSets.main.java.srcDirs 'src/main/java', '../Xplat/src/main/java'
exclude 'com/tinystar/fishweir/common/integration/FarmersDelight.java' // 仅 Neo 有 FD 依赖
exclude 'com/tinystar/fishweir/common/integration/jade/**'             // Jade 无 1.21.1 Forge 构建
```

**推论（最容易踩的一条）**：

| 改动类型 | 需要动哪里 |
|---|---|
| 纯逻辑（Xplat 的 .java） | 只改 Xplat，三端自动生效 |
| 任何资源（lang / 模型 / 方块状态 / 配方 / 战利品表 / 贴图 / 标签） | Xplat（generated 或 resources）**加** `1.21.1/Forge/src/main/resources/` 的静态副本 |
| 注册 / 入口 / 客户端注册 | 各加载器壳分别改 |
| 1.18.2 | 全部独立，**默认不要碰** |

---

## 2. 每个加载器的要点

### 2.1 Fabric

- 依赖：Loom `1.10-SNAPSHOT`，Fabric API `0.115.1+1.21.1`，Loader `0.16.10`。
- 注册实现：`FabricImpl implements FTAbstractions`，通过 `META-INF/services/...FTAbstractions` 被 `ServiceLoader` 找到（三个加载器同一机制）。
- 注册方式：`Registry.register(BuiltInRegistries.X, FishWeir.modPrefix(id), object)`，**立即注册**（不是 Deferred）。
- 入口：`fabric.mod.json` 的 `main` / `client` / `jei_mod_plugin` / `jade` 四个 entrypoint。
- 菜单类型：`FabricMenuTypeExtension.create(...)`（带 `FriendlyByteBuf`，1.21.1 客户端需要额外数据）。
- 创造标签页：必须用 `FabricItemGroup.builder()`，Fabric API 会把模组页排在原版页之后。
- 资源：`sourceSets.main.resources { srcDir project(":Xplat").file('src/main/generated/') }`，同时 `Xplat/src/main/resources` 也参与。
- 运行时可选依赖（JEI / Jade）只 `modCompileOnly` / `compileOnly`，不进 jar。

### 2.2 NeoForge

- 依赖：ModDevGradle `2.0.78`，NeoForge `21.1.128`，NeoForm `1.21.1-20240808.144430`，Parchment `2024.11.17`。
- 注册实现：`FTNeoforgeImpl`，四个 `DeferredRegister`（BLOCK / ITEM / BLOCK_ENTITY_TYPE / MENU）+ `TABS`（创造标签页）。
- 数据生成：`Neoforge` 是**唯一的 datagen 真源**，`runData` 直接输出到 `../Xplat/src/main/generated/`。改任何资源前先改 `data/` 下的 Provider，否则下次 `runData` 会被覆盖。
- 客户端：`FishWeirNeoClient` 用 `RegisterMenuScreensEvent` 注册 `FishtrapScreen`。
- JEI：`compileOnly` API + `runtimeOnly` 完整模组（仅开发环境跑 JEI 用）。

### 2.3 Forge 1.21.1

- 依赖：ForgeGradle 7（`[7.0.3,8)`），Forge `1.21.1-52.1.22`，官方映射，JDK 21，**不需要 reobf**。
- 关键开关：`gradle.properties` 里 `net.minecraftforge.gradle.merge-source-sets=true`。
  没有它，`runServer` 会把 `mods.toml` 与 `@Mod` 类当成两个不同 mod，直接找不到模组。
- 注册实现：`FTForgeImpl`（`ForgeRegistries.BLOCKS/ITEMS/BLOCK_ENTITY_TYPES/MENU_TYPES` + `Registries.CREATIVE_MODE_TAB`）。
- 菜单类型：`IForgeMenuType.create(...)`。
- 资源：**不读 Xplat**。`1.21.1/Forge/src/main/resources/` 是手工维护的静态副本（blockstates / models / lang / recipes / loot_table / advancement / tags / textures）。
- 数据条件写法与 NeoForge 不同：
  - 配方：JSON 顶层单个 `forge:condition`（`forge:mod_loaded` / `forge:not`）；
  - 进度：`advancements` 数组 + 条目内 `forge:condition`。
  （NeoForge 是 `neoforge:conditions` 数组。）
- 开发运行：`./gradlew runServer`（`run/eula.txt` 已置 true；`run/config/fishweir-common.toml` 是实测时会改的配置）。

### 2.4 Forge 1.18.2

- 依赖：ForgeGradle 6（`[6.0,6.2)`），Forge `1.18.2-40.3.12`，JDK **17**，`jar.finalizedBy 'reobfJar'`。
- 与 1.21.1 完全不同的 API 面（详见 §5.3）：`java.util.Random`、`TranslatableComponent`、`NetworkHooks.openGui`、`ForgeRegistries`、手写 `nextInt(min..max)`。
- 数据包目录是旧格式：`recipes/`、`loot_tables/`、`tags/items/`；`pack.mcmeta` 用资源 8 / 数据 9；条件用 `forge:conditional` + `conditions`。
- 群系标签：`#forge:is_water` / `#minecraft:is_beach` / `#forge:is_swamp`（**没有** `c:` 命名空间）。
- JEI：`fg.deobf("mezz.jei:jei-1.18.2:9.7.2.1001:api")`，1.18.2 的 JEI 在 Forge 上是 deobf 依赖，不是 maven 坐标直取。

---

## 3. 避雷点（全部是本仓库真实踩过并修掉的）

### 3.1 构建 / 工程

1. **1.21.1/Forge 不读 Xplat 资源**：新增 lang / 模型 / 配方只放 Xplat，Forge 端会显示 `item.fishweir.xxx` 原始键、模型紫黑方块。→ 每个资源都写两份。
2. **`merge-source-sets` 没开**：`runServer` 起得来但 `fishweir` 模组不加载。→ 保持 `gradle.properties` 那行。
3. **两个 Gradle wrapper 不要混**：根工程 8.12，`1.21.1/Forge` 9.3.1，`1.18.2/Forge` 是 FG6 自己的。用错 wrapper / JDK 会报 toolchain 或 plugin 不兼容。
4. **`1.18.2/Forge` 不能进 Xplat 编译**：它有自己的 `FishtrapBlockEntity` 等同名类，一旦被 sourceSet 捕获就类冲突。
5. **批量脚本必须白名单**：本仓库曾有脚本按 glob 改了 `1.18.2/Forge/.../can_fishtrap_fish.json`（该目录禁止改动），只能从已发布 jar 里按字节还原。任何 `glob("**/xxx.json")` 都要排除 1.18.2。

### 3.2 运行期（会用崩溃/异常表现）

6. **`LootContextParamSets.ENTITY` 必须传 `damage_source`**：否则 `IllegalArgumentException: Missing required parameters: [<parameter minecraft:damage_source>]`，服务端 tick 直接崩。
   自动捕鱼用 `level.damageSources().generic()` —— 非玩家击杀，`killed_by_player` / 抢夺都不生效。
7. **Jade provider 不能父子类各注册一次**：`FishtrapBlockEntity` 与 `SturdyFishtrapBlockEntity` 都注册会让 tooltip 出现两组「进度 / 生效」。父类注册本身覆盖子类，只注册基类。
8. **Forge 1.21.1 没有 `c:` 约定标签**：`#c:is_aquatic` 在 Forge 上解析不到任何群系，鱼梁只在沙滩生效。→ 标签里同时写 `#minecraft:is_ocean` / `#minecraft:is_river`。
9. **`Slot#getMaxStackSize` 与插入逻辑是两套**：只改 `FishtrapFillingBehavior` 而不管 `FishtrapCollectSlot`，会出现「背包能叠、漏斗只进 1 个」或反之。→ 用同一个容器钩子 `allowsFullStackCatch()`。
10. **GUI 不要手工拼贴图**：拉伸一行背景像素会吃掉第一排格子的边框、并在行间留下未绘制的透明洞（曾出现 1326 个透明像素）。→ 优先复用原版 Screen + 原版 `generic_54.png` 的 `(7,17,18,18)` 格子。
11. **`CreativeModeTab.builder()` 在 1.21.1 vanilla 只有 `builder(Row, int)`**：写死 `Row.TOP, 0` 会和「建筑方块」重叠。→ 用平台 builder（Fabric 的 `FabricItemGroup.builder()`，Forge/Neo 的 patched 无参 `CreativeModeTab.builder()`）。

### 3.3 资源 / 数据

12. **`runData` 会覆盖 `Xplat/src/main/generated`**：手改 generated 前先改 Provider，否则下次生成即丢失。Forge 端静态副本永远不会被自动同步。
13. **文件换行/编码**：`gradle.properties`、`Xplat` 部分 .java 是 CRLF 且 `\r\r\n` 混排过；写文件保持原换行，JSON 用 UTF-8 无 BOM，否则部分工具会报语法错。
14. **1.18.2 不是同一个数据包格式**：把 1.21.1 的 `recipe/` 直接拷过去会被忽略（应为 `recipes/`，资源 `pack_format 8` / 数据 9）。
15. **配方条件三套写法**：NeoForge `neoforge:conditions`；Forge 1.21.1 顶层 `forge:condition` + 进度 `advancements` 数组；Forge 1.18.2 `forge:conditional`。
16. **`pack.mcmeta` 的 `pack_format` 要跟着游戏版本改**：本仓库 `Xplat/src/main/resources/pack.mcmeta` 曾长期停留在 9（1.18.2 的值）。mod jar 里的 pack.mcmeta 通常被忽略，但把它当资源包分发、或被某些工具读取时会直接判为不兼容。1.21.1 = 34（数据 48），1.18.2 = 资源 8 / 数据 9。

### 3.4 协作 / 流程

17. **子代理不一定有命令执行工具**：本仓库多个子代理只能读写文件，声称"已验证编译"不可信，必须由主代理实际跑 `gradlew`。
18. **实机验证优先于代码审阅**：自动捕鱼崩溃、标签页重叠、堆叠不生效，都是纯代码审阅看不出来、只有起服务端 / 开客户端才暴露的问题。

---

## 4. 关键库与关键接口索引（键库）

### 4.1 依赖矩阵

| 库 / 工具 | 版本 | 作用域 | 说明 |
|---|---|---|---|
| Java | 21（1.21.1）/ 17（1.18.2） | toolchain | 决定 class 版本，混用必炸 |
| Gradle | 8.12（1.21.1 根）/ 9.3.1（1.21.1/Forge） | wrapper | 两个工程各带一份 |
| fabric-loom | `1.10-SNAPSHOT` | 根插件 | 1.21.1 对应 |
| Fabric Loader | `0.16.10` | Fabric | `fabric.mod.json` 的 depends |
| Fabric API | `0.115.1+1.21.1` | Fabric | 物品组、渲染层、菜单扩展 |
| NeoForge | `21.1.128` | NeoForge | |
| ModDevGradle | `2.0.78` | 根插件 | NeoForm 解压/映射 |
| NeoForm | `1.21.1-20240808.144430` | Xplat/Neo | Xplat 以 NeoForm 映射编译 |
| Parchment | `1.21.1` / `2024.11.17` | 参数名映射 | 只影响可读性 |
| Forge（1.21.1） | `1.21.1-52.1.22` | `1.21.1/Forge` | FG7 |
| Forge（1.18.2） | `1.18.2-40.3.12` | `1.18.2/Forge` | FG6 + reobf |
| JEI | `19.21.1.248`（1.21.1）/ `9.7.2.1001`（1.18.2） | compileOnly / runtimeOnly | 1.18.2 需 `fg.deobf` |
| Jade | `15.11.1`（Fabric）/ `15.11.0`（NeoForge） | compileOnly jar（`libs/`） | **无 1.21.1 Forge 构建** |
| Farmer's Delight | `3.0.1`（Fabric refabricated）/ `6154807`（Neo curse） | Xplat implementation | Forge 端未接 |

### 4.2 关键接口 / 常量（改功能先看这些）

| 位置 | 名称 | 作用 |
|---|---|---|
| `xplat/FTAbstractions` | `registerBlock/Item/BlockEntityType/Menu/CreativeTab`、`createBlockEntity`、`createMenuType` | 三端注册唯一入口 |
| `common/registry/FTRegistries` | 全部 `Supplier` 常量 + `CREATIVE_TAB` | 注册表真源 |
| `common/tags/FTItemTags` | `FISH_BAIT`、`WEIR_UPGRADES` | 鱼饵 / 升级槽白名单 |
| `common/tags/FTBiomeTags` | `CAN_FISHTRAP_FISH` | 可捕鱼群系 |
| `common/blocks/FishtrapBlockEntity` | `CONTAINER_SIZE=11`、`BAIT_SLOT=0`、`FIRST_OUTPUT_SLOT=1`、`UPGRADE_SLOT=10`、`getEffectiveWaitTicks()`、`getProgressPercent()`、`rollCatchLootTable()`、`allowsFullStackCatch()`、`getUpgradeSlot()/getBaitSlot()` | 玩法核心与子类钩子 |
| `common/blocks/SturdyFishtrapBlockEntity` | `EXTRA_TIME_REDUCTION=0.25`、`DOUBLE_CATCH_CHANCE=0.25`、`AUTO_FISH_INTERVAL=20`、`AUTO_FISH_INFLATE=1.0` | 坚固鱼梁三效果参数 |
| `common/items/SpeedUpgradeItem` | `adjustWaitTicks(stack, base)` | 速度升级公式 |
| `common/items/LuckUpgradeItem` | `rollTreasure(stack, roll)` | 海之眷顾概率 |
| `common/blocks/FishtrapFillingBehavior` | `handleItemInsertion(..., doubleCatch, consumeBait, allowFullStack)` | 产出插入、堆叠、消耗鱼饵 |
| `common/blocks/container/FishtrapMenu` | `UPGRADE_SLOT_X=99`、`UPGRADE_SLOT_Y=15` | GUI 坐标 |
| `common/integration/jade/*` | `FishtrapJadeProvider`、`FishtrapJadePlugin` | Jade 显示（只注册基类） |
| `Neoforge/data/**` | 全部 Provider | 资源生成的唯一真源 |

### 4.3 配置键（三端同名）

`min_ticks`（默认 4800）、`max_ticks`（8000）、`chance`（0.15，桶捕鱼概率）、`enable_full_stack_catch`（false）。
文件名：`fishweir-common.toml`（Forge / NeoForge），Fabric 走 Fiber 配置界面。

---

## 5. 版本迁移指引

> 通用原则：**不要凭记忆改 API**。先用 `javap` 看目标版本映射后的真实签名，再动代码。
> 例：`javap -classpath <merged-1.21.1.jar> net.minecraft.world.item.CreativeModeTab`。

### 5.1 向高版本升级（1.21.1 → 1.21.2 / 1.21.4 / 1.21.5+）

按依赖顺序升级，每一步都要能单独 `build` 通过再继续：

1. **工具链先动**：Gradle、Loom、ModDevGradle、NeoForge、Forge、Parchment、JEI、Jade 一起升到目标版本；Java 要求可能提到 21 以上（1.20.5+ 已是 21）。
2. **映射与 `javap` 校准**：新版本 `CreativeModeTab`、`Slot`、`Container`、`RenderType`、`RecipeInput` 等签名都会变。本项目已踩过的典型：`CreativeModeTab.builder()` 只有一个重载的问题。
3. **注册 API**：
   - NeoForge 21.2+ 的 `DeferredRegister` 与 `RegisterMenuScreensEvent` 大体仍在，但 `IMenuTypeExtension` 这类扩展接口很可能已被 vanilla `MenuType` 吸收，必须以 `javap` 复核；
   - Forge 在新版本上的跟进通常滞后甚至缺位：**先确认目标版本是否存在可用的 Forge 构建**，没有就只留 Fabric + NeoForge，`1.21.1/Forge` 目录转为历史参考。
4. **物品模型格式**（破坏性最大）：
   - 1.21.1：`assets/<ns>/models/item/xxx.json`（`parent: item/generated`）；
   - 1.21.4+：改为 `assets/<ns>/items/xxx.json` 的物品模型定义，`models/item` 不再被读取；
   - 方块状态在 1.21.5+ 也有 `blockstates` 与模型定义的拆分。
   → 迁移时 `FTItemModelProvider` / `FTBlockStateProvider` 要整体重写，Forge 静态副本同理。
5. **数据包目录**：1.21 起是单数 `recipe/`、`loot_table/`、`advancement/`；再往上 `pack_format` 继续涨，字段（如 `result.count` → 组件形式）会变。每次升级先跑 `runData` 看生成物差异。
6. **渲染层**：`RenderType.cutout()` / `ItemBlockRenderTypes` 在 1.21.2+ 有重构（部分版本改为常量或换类），客户端壳要按目标版本映射改，不要沿用旧写法。
7. **网络**：1.21.2+ 的自定义 payload 需要 `PayloadRegistrar`；本项目目前只用 vanilla `FriendlyByteBuf` 菜单数据，影响较小，但 `createMenuType` 的实现要复核。
8. **验证顺序**：`javap` 签名 → `build` → `runServer`（看 recipe/advancement 数量与异常）→ 客户端 GUI / Jade / JEI。
9. **`1.18.2/Forge` 永远不跟随**：它是冻结基线，只做安全修复。

### 5.2 向中间版本降级（1.21.1 → 1.20.1 / 1.19.4）

1. **组件系统是分水岭**：1.20.5 才引入 `DataComponents`。1.20.1 及以前 `ItemStack` 用 NBT（`getOrCreateTag()`），`isSameItemSameComponents` 要降级为 `isSameItemSameTags`（1.21.1 的 `DataComponents` 相关代码全部要换掉）。
2. **配方 / 战利品目录**：1.20.1 用 `recipes/`、`loot_tables/`、`tags/items/`（复数）；1.21.1 改为单数 `recipe/`、`loot_table/`、`tags/item/`。改名不是可选步骤，改完必须重跑加载验证。
3. **注册方式**：1.20.1 的 Forge 用 `DeferredRegister`（有），但 `CreativeModeTab` 在 1.19.3+ 才存在，1.18.2 必须回到 `ItemGroup` 事件。
4. **`RandomSource`**：1.20.1 有 `nextIntBetweenInclusive`；1.18.2 只有 `java.util.Random`，要手写 `nextInt(max - min + 1) + min`。
5. **文本组件**：1.19 起 `Component.translatable`；1.18.2 是 `new TranslatableComponent(...)`。
6. **菜单打开**：1.19+ `player.openMenu(...)` / `NetworkHooks.openScreen`；1.18.2 是 `NetworkHooks.openGui`。
7. **JEI / Jade 版本必须整体回退**，并注意 JEI 在 1.18.2 上要 `fg.deobf`。
8. **映射与工具链**：1.20.1 用 JDK 17 + Loom 1.3/FG6；1.18.2 用 JDK 17 + FG6 + reobf。

### 5.3 降级到 1.18.2（本仓库已有实现，可直接对照）

`1.18.2/Forge` 就是一次完整的 1.21.1 → 1.18.2 降级样本，逐项对照即可：

| 1.21.1 写法 | 1.18.2 写法 |
|---|---|
| `RandomSource` | `java.util.Random` |
| `Component.translatable(...)` | `new TranslatableComponent(...)` |
| `player.openMenu(...)` | `NetworkHooks.openGui(...)` |
| `BuiltInRegistries.X` | `ForgeRegistries.X` |
| `nextIntBetweenInclusive(min,max)` | `random.nextInt(max-min+1)+min` |
| `recipe/`、`loot_table/`、`advancement/` | `recipes/`、`loot_tables/`、`advancements/` |
| `#c:is_aquatic` | `#forge:is_water` |
| 资源 `pack_format 34` / 数据 48（1.21.1） | 资源 `pack_format 8` / 数据 9（1.18.2） |
| `jar.finalizedBy 'reobfJar'`（不需要） | **需要** |

其它注意：1.18.2 的 `BlockEntity` 没有 `HolderLookup.Provider` 版 `saveAdditional`，NBT 直接 `CompoundTag`；`MenuType` 注册走 `IForgeMenuType`；`Slot` 没有 `getMaxStackSize` 覆写点，堆叠逻辑只能落在容器层。

---

## 6. 验证清单（交付前逐项打勾）

- [ ] `./gradlew :Fabric:build :Neoforge:build` → BUILD SUCCESSFUL
- [ ] `cd 1.21.1/Forge && ./gradlew build` → BUILD SUCCESSFUL
- [ ] （若改过 1.18.2）`cd 1.18.2/Forge && JAVA_HOME=jdk17 ./gradlew build` → BUILD SUCCESSFUL
- [ ] 三个 1.21.1 jar + 1.18.2 jar 已复制到 `dist/`，文件名与版本一致
- [ ] `unzip -l` 确认 jar 内含：新增方块/物品的资源、lang、配方、标签、贴图
- [ ] `1.21.1/Forge` `runServer`：`Loaded N recipes` / `M advancements`，无 `Exception`
- [ ] 关键玩法实机：放置方块、升级槽放物品、合成器验证配方、自动捕鱼
- [ ] 客户端人工确认：GUI 外观、Jade tooltip、JEI 分类、创造标签页位置

### 已知未验证项（截至 3.1.0）

- 真实客户端里的 GUI 像素外观（仅用 Pillow 合成预览核对过）。
- Jade tooltip 在客户端的最终排版（服务端只验证了数据与注册）。
- JEI 配方页在客户端的展示。
- 模组创造标签页在创造菜单中的实际位置与外观（只验证了注册表项存在）。

---

## 7. 发布物清单

| 文件 | 目标 |
|---|---|
| `1.21.1/dist/fishweir-Fabric-1.21.1-3.1.0.jar` | Fabric 1.21.1 |
| `1.21.1/dist/fishweir-Neoforge-1.21.1-3.1.0.jar` | NeoForge 1.21.1 |
| `1.21.1/dist/fishweir-forge-1.21.1-3.1.0-port.1.jar` | Forge 1.21.1 |
| `1.18.2/dist/fishweir-forge-1.18.2-3.1.0-port.1.jar` | Forge 1.18.2（冻结基线） |

> 发布物与源码同包提供，方便对照；`build/`、`.gradle/`、`run/` 等生成目录不入包。
