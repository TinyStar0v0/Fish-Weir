# NOTICE — 版权与改动说明

本仓库是 [Fishermen's Trap](https://github.com/Uraneptus/Fishermens-Trap) 的多加载器移植与扩展版本。

## 上游

| 项 | 内容 |
|---|---|
| 项目 | Fishermen's Trap |
| 作者 | Uraneptus（代码）、toomanykitkats（创意与美术） |
| 许可 | MIT License |
| 来源 | https://github.com/Uraneptus/Fishermens-Trap （`1.21.1-multi-loader` 分支，3.1.0） |

上游以 MIT 许可发布（Copyright (c) 2023 Uraneptus）；MIT 与 GPL-3.0 兼容，本仓库整体以 GPL-3.0（或更新版本）传递，见 [LICENSE](LICENSE)。

## 本仓库的改动

相比上游，本仓库有以下新增与修改：

1. **重命名**：mod id `fishermens_trap` → `fishweir`，包名 `dev.uraneptus.fishermens_trap` → `com.tinystar.fishweir`，显示名改为 «Fish Weir: Bait & Wait»。
2. **新增 Forge 端**：1.21.1（ForgeGradle 7，源码级复用共享代码）与 1.18.2（ForgeGradle 6，由上游 1.19.2 分支下移）。
3. **升级插槽**：鱼梁容器 10 → 11 格，新增只接受 `#fishweir:weir_upgrades` 的升级槽，用原版容器格子绘制。
4. **6 个升级物品**：速度升级 I/II/III（等待 −10% / −15% / −20%）、海之眷顾升级 I/II/III（空饵槽时 7% / 9% / 12% 抽宝藏表）。
5. **新增方块「坚固鱼梁」**：额外 −25% 等待、25% 双倍收获、半径 1 格自动捕鱼、产出槽满堆叠，并配套 5 张新贴图。
6. **模组独立创造标签页**：`fishweir:main`，不再塞进「功能性方块」。
7. **群系标签补全**：`can_fishtrap_fish` 增加 `#minecraft:is_ocean` / `#minecraft:is_river`，修正 Forge 端没有 `c:` 约定标签导致的河流/海洋不产出。
8. **配套文档**：`PORT_NOTES.md`（改动记录）、`docs/PORTING_GUIDE.md`（工程要点与升降级指引）。

新增代码与文档以 GPL-3.0（或更新版本）发布。

## 第三方

| 组件 | 许可 | 用途 |
|---|---|---|
| Fabric Loader / Fabric API | Apache-2.0 | 加载器与 API |
| NeoForge | LGPL-2.1 | 加载器与 API |
| Minecraft Forge | LGPL-2.1 | 加载器与 API |
| Jade | MIT | 方块信息显示（`1.21.1/libs/` 仅编译期依赖，不打包进 jar） |
| JEI | MIT | 配方查看（仅编译期 API） |
| Farmer's Delight | MIT | 画布配方联动（运行时可选） |

仓库 `1.21.1/libs/` 里的两个 Jade jar 只用于编译，不会被打进发布产物；如果不需要 Jade 集成，可以删除并在 `Xplat` / `Fabric` / `Neoforge` 的 `build.gradle` 里去掉对应依赖。
