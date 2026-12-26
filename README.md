<div align="center">
  <img alt="logo" src="docs/image/logo.png" width="320">
  <h1 align="center" style="margin-top: 0">Fish Weir: Bait &amp; Wait</h1>
</div>

### 介绍

Fish Weir（鱼梁）是一个适用于 **Minecraft 1.21.1**（Fabric / NeoForge / Forge）与 **1.18.2**（Forge）的模组：把鱼梁放进流动或静止的水里，它会按配置的节奏自动捕鱼；鱼饵槽放上原版食物，就能按对应鱼饵的产物表出鱼。

模组沿用 [Fishermen's Trap](https://github.com/Uraneptus/Fishermens-Trap) 的玩法与美术（MIT），重做并移植为多加载器版本，同时加入了**升级插槽**、**6 个升级物品**与**坚固鱼梁**。

### 功能

- [X] **鱼梁**：11 格容器（1 鱼饵 + 9 产出 + 1 升级），只在可捕鱼群系且临水时工作，进度与「是否生效」会显示在 Jade 提示里
- [X] **升级插槽**：用原版容器格子贴图绘制，只接受 `#fishweir:weir_upgrades` 标签，堆叠上限 1；漏斗与产出都不会碰它
- [X] **速度升级 I/II/III**：钓鱼等待时间分别缩短 **10% / 15% / 20%**（`max(1, ceil(wait × (1 − 加成)))`）
- [X] **海之眷顾升级 I/II/III**：鱼饵槽为空时，分别有 **7% / 9% / 12%** 的概率从原版宝藏表 `fishing/treasure` 抽取，否则仍走垃圾表
- [X] **坚固鱼梁**：中心鱼梁 + 四角铁锭 + 四边铁栅栏合成；槽位、GUI 与普通鱼梁一致，但产出槽**强制满堆叠**
- [X] **坚固鱼梁三重加成**：额外 **−25%** 等待时间（与速度升级相乘）、每次结算 **25%** 概率收获量翻倍、每秒自动捕获**贴紧方块的六个邻格**里的鱼/鱿鱼/发光鱿鱼
- [X] **自动捕获不杀生**：只抽取实体自身的战利品表后 `discard()`，不给经验、不触发死亡掉落、不消耗鱼饵；容器放不下时跳过，不会吞掉实体
- [X] **JEI / Jade 兼容**：JEI 有独立分类，Jade 显示进度与生效状态（Forge 1.21.1 无 Jade 构建，只保留计时逻辑）
- [X] **多语言**：英语、简体中文、繁体中文，另保留上游的西/日/韩/俄/土/乌等翻译文件

### 安装

按你的游戏版本选择文件：

| 游戏版本 | 加载器 | 需要的依赖 | 发布包 |
|---|---|---|---|
| 1.21.1 | Fabric | Fabric Loader ≥ `0.16.10`、Fabric API `0.115.1+1.21.1` | `fishweir-Fabric-1.21.1-3.1.0.jar` |
| 1.21.1 | NeoForge | NeoForge `21.1.x` | `fishweir-Neoforge-1.21.1-3.1.0.jar` |
| 1.21.1 | Forge | Forge `52.1.22` | `fishweir-forge-1.21.1-3.1.0-port.1.jar` |
| 1.18.2 | Forge | Forge `40.3.12`（Java 17） | `fishweir-forge-1.18.2-3.1.0-port.1.jar` |

1. 安装对应版本的加载器与上表依赖
2. 把对应 jar 放进 `mods/`（客户端与服务端都要装，逻辑在服务端）
3. 启动一次游戏，生成 `config/fishweir-common.toml`
4. 在河流、海洋、沼泽或沙滩的**水边**放置鱼梁，右键打开界面，鱼饵槽放食物，升级槽放升级

> 1.21.1 需要 Java 21；1.18.2 需要 Java 17。
>
> 发布包在 [Releases](https://github.com/TinyStar0v0/Fish-Weir/releases) 下载，也可直接用仓库里对应版本的 `dist/` 目录（`1.21.1/dist/` 三个 jar、`1.18.2/dist/` 一个 jar）。

### 配置

配置文件为 `config/fishweir-common.toml`（Fabric 端走 Fiber 的配置界面），首次启动自动生成：

```toml
#The minimum amount of ticks that have to pass until the next item can be fished using the Fish Weir. Value must be below max value. (default = 4800)
min_ticks = 4800
#The maximum amount of ticks that may pass until the next item can be fished by the Fish Weir. Value must be above min value. (default = 8000)
max_ticks = 8000
#The chance with which a living fish is caught in a bucket if a water bucket is placed inside the Fish Weir. (default = 0.15)
chance = 0.15
#Makes the fish trap able to catch up to a full stack of fish per slot (default = false)
enable_full_stack_catch = false
```

- `min_ticks` / `max_ticks`：每次捕鱼在 `[min, max]` tick 里随机一个阈值，必须 `min < max`
- `chance`：产出槽里有水桶时，把鱼装进水桶的概率
- `enable_full_stack_catch`：`true` 时**普通鱼梁**的产出槽也能堆到整组；坚固鱼梁不受此项影响，始终满堆叠

> 开发环境（`runClient` / `runServer`）下阈值会被压到 `48–80` tick 方便测试。

### 合成

**鱼梁**（4 木棍 + 5 画布；未装 Farmer's Delight 时画布换成 5 个线，两份配方互斥）

```
木棍   画布   木棍
画布   画布   画布
木棍   画布   木棍
```

**坚固鱼梁**

```
铁锭    铁栅栏   铁锭
铁栅栏   鱼 梁   铁栅栏
铁锭    铁栅栏   铁锭
```

**升级物品**（材料为占位，可在 `data/fishweir/recipe/*.json` 或数据生成器里随时改）

| 升级 | 图案 |
|---|---|
| 速度 I | 铁锭围糖 + 中心红石 |
| 速度 II / III | 金锭 / 钻石围糖 + 中心上一级速度升级 |
| 海之眷顾 I | 铁锭围海晶碎片 + 中心青金石 |
| 海之眷顾 II / III | 金锭 / 钻石围海晶碎晶 + 中心上一级海之眷顾；III 用海洋之心 |

### 版本支持

| 版本 | Fabric | NeoForge | Forge | 说明 |
|---|---|---|---|---|
| 1.21.1 | ✅ | ✅ | ✅ | 主开发线：升级插槽 / 6 个升级 / 坚固鱼梁 / JEI / Jade |
| 1.18.2 | — | — | ✅ | 冻结基线，仅基础玩法，不含升级与坚固鱼梁 |

- 1.21.1：Java 21，单人 / 多人 / 专用服务器均已实机运行过
- 1.18.2：Java 17，ForgeGradle 6 + `reobfJar`
- Forge 1.21.1 **没有** Jade 构建，因此那端只有计时逻辑、没有 Jade 提示

### 仓库结构

代码按**游戏版本 → 加载器**分目录，每个版本都是独立可构建的 Gradle 工程：

```text
Fish-Weir/
├─ 1.21.1/                 ← 1.21.1 根工程（Gradle 8.12）
│  ├─ Xplat/               三端共享的 Java 源码 + 资源 + 数据生成输出
│  ├─ Fabric/              Fabric 壳（注册实现、客户端入口、fabric.mod.json）
│  ├─ Neoforge/            NeoForge 壳 + 唯一的 datagen 真源
│  ├─ Forge/               Forge 壳（复用 ../Xplat 源码 + 自带静态资源副本）
│  ├─ buildSrc/            两个约定插件：multiloader-common / multiloader-loader
│  └─ libs/                Jade 编译期依赖（不参与打包进 jar）
├─ 1.18.2/                 ← 1.18.2 独立工程（Gradle 8.x + ForgeGradle 6，Java 17）
│  └─ Forge/               完整独立实现，不复用 1.21.1 源码
├─ docs/
│  ├─ image/logo.png       README 用的 logo
│  ├─ PORTING_GUIDE.md     工程要点 / 避雷清单 / 键库 / 升降级指引
│  ├─ make_source_zip.py   打包脚本
│  └─ renders/             坚固鱼梁贴图生成脚本与 3D 渲染图
├─ PORT_NOTES.md           逐次改动记录
└─ LICENSE
```

> `Xplat` 不是第四个加载器，而是三端共享的公共代码：Fabric / NeoForge 通过 `buildSrc` 约定把它的**源码目录**直接编译进各自 jar，Forge 则在自己的 `build.gradle` 里 `srcDirs '../Xplat/src/main/java'`。

### 构建

```bash
# 1.21.1：Fabric + NeoForge（JDK 21）
cd 1.21.1
./gradlew :Fabric:build :Neoforge:build

# 1.21.1：Forge（独立工程，JDK 21）
cd 1.21.1/Forge
./gradlew build

# 1.18.2：Forge（JDK 17）
cd 1.18.2/Forge
./gradlew build
```

产物分别在 `1.21.1/Fabric/build/libs/`、`1.21.1/Neoforge/build/libs/`、`1.21.1/Forge/build/libs/`、`1.18.2/Forge/build/libs/`。

> 改资源时注意：Fabric / NeoForge 读 `Xplat` 的资源与 `generated`；**Forge 1.21.1 不读 Xplat 资源**，必须同步到 `1.21.1/Forge/src/main/resources/`。所有坑位见 [docs/PORTING_GUIDE.md](docs/PORTING_GUIDE.md)。

### Q&amp;A

> Q: 鱼梁放进水里却一直不产出？
>
> A: 三个条件都要满足：方块自身或相邻有水源、所在群系在 `#fishweir:can_fishtrap_fish` 里、Jade 显示「生效：是」。沙滩/河流/海洋/沼泽都算，其他群系不行。

> Q: 升级槽放不进物品？
>
> A: 升级槽只接受 `#fishweir:weir_upgrades` 标签里的物品（本模组的 6 个升级）。标签是数据驱动的，整合包可以用数据包加自己的升级。

> Q: 坚固鱼梁的自动捕鱼把附近的鱼刷没了？
>
> A: 只捕获**贴紧方块的六个邻格**（半径 1 格）内的鱼，且容器满时会跳过、不会吞掉实体。想改范围调 `SturdyFishtrapBlockEntity.AUTO_FISH_INFLATE`。

> Q: 为什么坚固鱼梁的产出槽能堆一整组，普通鱼梁不行？
>
> A: 坚固鱼梁覆写了 `allowsFullStackCatch()` 恒为 `true`（它只有一行产出）；普通鱼梁跟随配置项 `enable_full_stack_catch`。

> Q: Forge 1.21.1 没有 Jade 提示？
>
> A: Jade 没有 1.21.1 的 Forge 构建，所以那一端只保留计时逻辑。

### 许可

代码以 **GPL-3.0**（或更新版本）发布，见 [LICENSE](LICENSE)。

上游 [Fishermen's Trap](https://github.com/Uraneptus/Fishermens-Trap) 由 **Uraneptus** 以 MIT 发布，美术与创意来自 **toomanykitkats**；版权声明与改动说明见 [NOTICE.md](NOTICE.md)。

### 致谢

- **Uraneptus**：原始模组 [Fishermen's Trap](https://github.com/Uraneptus/Fishermens-Trap)
- **toomanykitkats**：原始创意与美术
- **Fabric / Fabric API / NeoForge / Forge**：加载器与 API 支持
- **Jade / JEI**：信息显示与配方查看
- **Farmer's Delight**：鱼梁的配方联动
