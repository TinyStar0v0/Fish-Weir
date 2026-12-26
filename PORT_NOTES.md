# Fish Weir: Bait & Wait — 多端移植笔记

> 目录结构：`1.21.1/{Xplat,Fabric,Neoforge,Forge}` 与 `1.18.2/Forge`。
> 本文中 `1.21.1/Forge` 指 1.21.1 的 Forge 工程，`1.18.2/Forge` 指 1.18.2 的独立工程。

本仓库基于上游 [Uraneptus/Fishermens-Trap](https://github.com/Uraneptus/Fishermens-Trap) 的 `1.21.1-multi-loader` 分支（3.1.0，MIT），现已按发布命名表统一改名：

| 位置 | 值 |
|---|---|
| 显示名 | Fish Weir: Bait & Wait |
| Modrinth slug | `fish-weir` |
| mod id（代码命名空间） | `fishweir` |
| 包名 | `com.tinystar.fishweir` |
| 游戏内方块 | Fish Weir / 鱼梁 |

第一阶段目标：在保持上游核心玩法的前提下，把模组补齐到 1.21.1 的 Fabric / NeoForge / Forge 三端，并补一个 1.18.2 Forge 端。

## 模块一览

| 目录 | 游戏版本 | 加载器 | 说明 |
|---|---|---|---|
| `Xplat`、`Fabric`、`Neoforge` | 1.21.1 | Fabric、NeoForge | 上游原有代码，仅做命名空间改名 |
| `1.21.1/Forge` | 1.21.1 | Forge (52.1.22) | 新增；复用 `Xplat` 公共源码，加 Forge 适配层 |
| `1.18.2/Forge` | 1.18.2 | Forge (40.3.12) | 新增；由上游 `1.19.2` 分支下移植并修正 1.18.2 API 差异 |

## 1.21.1/Forge

以独立 Gradle 工程构建（ForgeGradle 7，官方 mappings，JDK 21，无需 reobf）：

```bash
cd 1.21.1/Forge
./gradlew build
```

要点：

- `build.gradle` 把 `../Xplat/src/main/java` 加入编译源集，仅排除上游只给 NeoForge 用的 `FarmersDelight.java`（Forge 端没有编译期 Farmer's Delight 依赖）。
- Forge 适配：`FishWeirForge`（注册、配置、创造标签页事件）、`FishWeirForgeClient`（`MenuScreens` + `cutout` 渲染层）、`FTForgeImpl`（`FTAbstractions` 的 Forge 实现，`META-INF/services` 指定）、`FTConfigForge`（COMMON 配置，键名与 Neo/Fabric 对齐：`min_ticks` / `max_ticks` / `chance` / `enable_full_stack_catch`）。
- 资源：从 `Xplat` 的 `src/main/resources` 与 `src/main/generated` 合并而来。上游两张带 `neoforge:conditions` 的配方/进度已改为 Forge 1.21.1 的写法：配方在 JSON 顶层加单个 `forge:condition`（`forge:mod_loaded` / `forge:not`），进度使用 `advancements` 数组 + 条目内 `forge:condition`。
- `gradle.properties` 打开了 `net.minecraftforge.gradle.merge-source-sets=true`，让 FG7 把 classes 与 resources 合并到 `build/sourceSets/main`，这样 Forge 开发运行（`runServer`/`runClient`）才能把 `mods.toml` 与 `@Mod` 类识别为同一个模组。
- 群系标签：Forge 1.21.1 **不提供** `c:` 约定标签，因此 `can_fishtrap_fish` 除 `#c:is_aquatic` / `#c:is_swamp` 外还显式列出 `#minecraft:is_ocean` / `#minecraft:is_river`（见下节「群系标签修正」）。
- JEI 以 compile-only 依赖接入（`jei-1.21.1-common-api` / `jei-1.21.1-forge-api` 19.21.1.248）。

## 1.18.2/Forge

同样是独立 Gradle 工程（ForgeGradle 6，官方 mappings，JDK 17，带 `reobfJar`）：

```bash
cd 1.18.2/Forge
JAVA_HOME=/path/to/jdk-17 ./gradlew build
```

来源与改动：

- 源码取自上游 `1.19.2` 分支（Forge 单端实现），改为 1.18.2 工程，包名与其余模块统一为 `com.tinystar.fishweir`。
- 1.18.2 API 适配：
  - `RandomSource` → `java.util.Random`（`Level#getRandom()` 在 1.18.2 返回 `Random`）；
  - `Component.translatable/literal` → `TranslatableComponent` / `TextComponent`；
  - `NetworkHooks.openGui(...)` 替代 1.19 的 `openScreen`；
  - `ForgeRegistries.BLOCK_ENTITIES` / `CONTAINERS`、`CapabilityItemHandler.ITEM_HANDLER_CAPABILITY`；
  - `random.nextInt(min..max)` 手动实现（1.18.2 没有 `nextIntBetweenInclusive`）；
  - 补充客户端事件 `FTClientEvents`（`MenuScreens` 注册、`cutout` 渲染层、贴图缝合 `empty_slot_bait`）。
- 数据/资源保持 1.18.2 路径（`recipes`、`loot_tables`、`tags/items`），配方条件沿用 `forge:conditional` + `conditions`（1.18.2 的格式）；`pack.mcmeta` 为 1.18.2 的 `pack_format` 9。
- 群系标签使用 `#forge:is_water` / `#minecraft:is_beach` / `#forge:is_swamp`（已确认 Forge 1.18.2 自带这些标签）。
- 去掉了 1.19.2 分支里需要额外依赖的 datagen（`core/data`），资源改为静态文件。
- JEI 以 compile-only 依赖接入（`jei-1.18.2:9.7.2.1001:api`，`fg.deobf`）。

## 1.21.1 玩法扩展（升级插槽 / 升级物品 / 坚固鱼梁）

只作用于 1.21.1 三端（`Xplat` 公共代码 + 各端注册与资源），`1.18.2/Forge` 不含这些内容。

### 升级插槽（原版格子外观）

- 鱼梁容器 10 → 11 格：`0` 鱼饵、`1..9` 产出、`10` 升级槽（常量在 `FishtrapBlockEntity`：`CONTAINER_SIZE` / `BAIT_SLOT` / `FIRST_OUTPUT_SLOT` / `UPGRADE_SLOT`）。
- `FishtrapUpgradeSlot` 只接受 `#fishweir:weir_upgrades`、堆叠上限 1；`canPlaceItem` / `canTakeItem` 与 `FishtrapFillingBehavior` 都不会把产出写进或抽走升级槽。
- GUI 不新增贴图：升级槽格子用原版 `generic_54.png` 的 `(7,17,18,18)` 画在 `(98,14)`，与鱼饵槽同高、样式一致。
- 旧存档兼容：`loadAdditional` 按当前容器尺寸重建 `items`，旧 NBT 的 10 格数据照常载入。

### 升级物品

| id | 名称（zh_cn） | 效果 |
|---|---|---|
| `fishweir:speed_upgrade_1` | 速度升级 I | 等待时间 −10% |
| `fishweir:speed_upgrade_2` | 速度升级 II | 等待时间 −15% |
| `fishweir:speed_upgrade_3` | 速度升级 III | 等待时间 −20% |
| `fishweir:luck_upgrade_1` | 海之眷顾 I | 饵槽为空时 7% 抽原版宝藏表 |
| `fishweir:luck_upgrade_2` | 海之眷顾 II | 饵槽为空时 9% |
| `fishweir:luck_upgrade_3` | 海之眷顾 III | 饵槽为空时 12% |

- 等待时间：`getEffectiveWaitTicks()` = `max(1, ceil(waitTicks × (1 − 速度加成)))`；`SpeedUpgradeItem.adjustWaitTicks` 负责速度部分。Jade 的进度/秒数读同一方法，提示与实际一致。
- 海之眷顾：`rollCatchLootTable` 在鱼饵槽为空时按 `LuckUpgradeItem.rollTreasure` 掷概率，命中抽 `minecraft:gameplay/fishing/treasure`，否则仍抽 junk。
- 配方为**占位材料、可随时改**：`data/fishweir/recipe/speed_upgrade_*.json`、`luck_upgrade_*.json`，NeoForge `FTRecipeProvider` 同步。

### 坚固鱼梁 `sturdy_fishtrap`

- 槽位与普通鱼梁相同（`0` 鱼饵、`1..9` 一行产出、`10` 升级）——不再拼贴 GUI（曾出现过两排产出的 184 高界面），直接复用原版 `fishtrap.png` 与 `FishtrapScreen`，标题仍是「坚固鱼梁」。
- **产出槽强制满堆叠**：`FishtrapBlockEntity#allowsFullStackCatch()` 默认跟配置，坚固鱼梁覆写为 `true`；`FishtrapFillingBehavior.getCollectStackLimit` 与 `FishtrapCollectSlot#getMaxStackSize` 都读这个容器钩子，所以插入与 GUI 一致。
- 额外 −25% 等待时间（与速度升级相乘）：`max(1, ceil(wait × 0.75 × (1 − 速度加成)))`。
- 每次结算 25% 概率收获量翻倍（`SturdyFishtrapBlockEntity#shouldDoubleCatch`）。
- 每秒扫描**半径 1 格**（`AUTO_FISH_INFLATE = 1.0`，即贴紧方块的六个邻格）内的 `AbstractFish` / 鱿鱼 / 发光鱿鱼：用实体自己的战利品表抽掉落并 `discard()`，不给经验、不触发死亡掉落、不消耗鱼饵；容器放不下时跳过，不吞实体。
  - `LootContextParamSets.ENTITY` 的必需参数包含 `minecraft:damage_source`，因此传入 `level.damageSources().generic()`；这不是玩家击杀，`killed_by_player` 与抢夺加成都不生效。
- 合成：**中心 1 个鱼梁，四角 4 个铁锭，四边 4 个铁栅栏**（`XBX / B#B / XBX`）。
- 菜单：坚固鱼梁**复用** `fishweir:fishtrap_menu`（`FishtrapMenu.stillValid` 接受两种方块），因此 `SturdyFishtrapMenu` / `SturdyFishtrapScreen` / `sturdy_fishtrap_menu` 都已删除，三端客户端注册也跟着去掉了。

### 自己的创造标签页 `fishweir:main`

不再是往「功能性方块」里塞，而是单独的模组标签页（图标用坚固鱼梁，标题 `itemGroup.fishweir.main`：Fish Weir / 鱼梁 / 魚梁），内容为鱼梁、坚固鱼梁、6 个升级物品。

- `FTAbstractions#registerCreativeTab(String, Consumer<CreativeModeTab.Builder>)`：Xplat 只负责填标题/图标/内容，builder 由平台提供——1.21.1 的 vanilla `CreativeModeTab.builder()` 签名是 `builder(Row, int)`，所以不能写死 `Row.TOP, 0`（会与「建筑方块」重叠）：Fabric 用 `FabricItemGroup.builder()`，NeoForge / Forge 用它们 patch 出来的无参 `CreativeModeTab.builder()`，三者都会把模组标签页排在原版之后。
- `FTRegistries.TAB_ENTRIES` 与 `initTabEntries()` 已删除，三端 `BuildCreativeModeTabContentsEvent` / `ItemGroupEvents` 监听也一并清掉。

### 群系标签修正

`can_fishtrap_fish` 在 `#c:is_aquatic` / `#c:is_swamp` 之外显式加入 `#minecraft:is_ocean` / `#minecraft:is_river`。原因：Forge 1.21.1 不提供 `c:` 约定标签，原先只有沙滩群系能匹配，河流/海洋里鱼梁不产出；补上原版标签后三端行为一致。

## 已验证

- `1.21.1/Forge`：`./gradlew compileJava`、`./gradlew jar` 成功；产物 `1.21.1/Forge/build/libs/fishweir-forge-1.21.1-3.1.0-port.1.jar`，内含 `META-INF/services`、`mods.toml`、`assets/`、`data/`。
- `1.21.1/Forge` 运行时：`./gradlew runServer`（`run/eula.txt` 为 true）启动成功，日志 `Done (4.489s)!`，无模组加载/配方解析错误（仅有的 ERROR 是网络无法访问 Mojang 公共密钥/首次生成 server.properties，与本模组无关）。
- `1.18.2/Forge`：`./gradlew compileJava`、`./gradlew jar`（含 `reobfJar`）成功；产物 `1.18.2/Forge/build/libs/fishweir-forge-1.18.2-3.1.0-port.1.jar`，内含完整资源与 `mods.toml`。
- `1.18.2/Forge` 运行时：`./gradlew runServer -x downloadAssets`（跳过 FG6 的客户端资源下载）启动成功，日志 `Done (17.011s)!`；未安装 Farmer's Delight 时 `fishtrap_farmersdelight` 配方按条件跳过（日志为 “Skipping loading recipe ... as it's serializer returned null”，属 Forge 1.18.2 预期行为）。
- 1.21.1 三端 `build` 均成功（根工程 `:Fabric:build :Neoforge:build` + `1.21.1/Forge`），`1.21.1/dist/` 内三个 1.21.1 产物已更新，`1.18.2/dist/fishweir-forge-1.18.2-3.1.0-port.1.jar` 未动。
- `1.21.1/Forge` 服务端加载：`Loaded 1298 recipes` / `Loaded 1407 advancements`，无崩溃；`fishweir:sturdy_fishtrap` 正常注册（只有一条 Forge 的 ID 重排提示，属正常现象）。
- 放置 `fishweir:sturdy_fishtrap[waterlogged=true]` 后 `container.10` 可放 `speed_upgrade_3`、`container.11` 返回 `The target does not have slot 11`（确认 11 格：0 饵 / 1-9 产出 / 10 升级）。
- 坚固鱼梁新配方用**合成器（crafter）实机验证**：3×3 摆 `铁锭/铁栅栏/铁锭`、`铁栅栏/鱼梁/铁栅栏`、`铁锭/铁栅栏/铁锭`，红石脉冲后 9 格材料被消耗并弹出 `fishweir:sturdy_fishtrap`（`CRAFTED_STURDY_OK`）。
- 模组标签页：三端注册均通过，`fishweir:main` 进 `CREATIVE_MODE_TAB` 注册表（专用服务端无报错）。客户端标签页外观需你确认。
- 坚固鱼梁强制堆叠：与普通鱼梁同池对比，坚固鱼梁产出槽出现 `10× bone`、`7× rotten_flesh`、`5× leather`、`3× string`；普通鱼梁每槽仍为 1（`full_stack_catch` 默认 false），验证两个容器互不影响。
- 自动捕鱼半径：相邻格（1 格）召唤的 `cod` 1 秒内被吸收，3 格外的 `cod` 保持存活。
- Jade 重复：此前同一 tooltip 出现两组「进度 / 生效」，根因是 provider 同时注册在 `FishtrapBlockEntity` 与 `SturdyFishtrapBlockEntity`（父类注册本身已覆盖子类）；现已只保留基类注册，代码层面只剩一次注册（客户端表现待你确认）。
- 未在真实客户端验证：GUI 像素外观（坚固鱼梁现已改用原版 `FishtrapScreen`，与普通鱼梁完全一致）、Jade tooltip 文案、JEI 配方展示。

## 打包与工程指南

- `docs/PORTING_GUIDE.md`：工程结构、每端要点、避雷清单、关键库/接口索引、升/降级指引、验证清单。
- `docs/make_source_zip.py`：把源码树（排除 `build/`、`.gradle/`、`run/`、`.git/`、datagen `.cache/`）打成 `FishWeir-3.1.0-src-and-notes.zip`，内含 `dist/` 发布物与本文档。

```bash
cd FishWeir
python docs/make_source_zip.py            # 输出到工作区根目录
python docs/make_source_zip.py out.zip    # 指定输出
```

## 许可

上游 Fishermen's Trap 以 MIT 许可发布；本仓库整体以 GPL-3.0（或更新版本）传递（见根目录与各模块内 `LICENSE`），保留原作者署名：Uraneptus（代码）、toomanykitkats（创意与美术）。
