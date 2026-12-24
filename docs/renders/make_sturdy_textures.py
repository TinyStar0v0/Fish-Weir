#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
make_sturdy_textures.py
=======================
FishWeir「坚固鱼梁 (sturdy_fishtrap)」方块贴图生成器。

以现有 fishtrap_{front,side,top,bottom,handles}.png 为基础做像素级改造:
  - 保留原木质框架横梁的木色 (仅在确认是网面/金属的位置替换)
  - 四角区域换成铁锭色 (#e8e8e8 -> #c8c8c8 -> #9a9a9a, 带 1px 过渡)
  - 网面换成铁栅栏灰 (#8a8a8a 主体 + #5c5c5c 缝隙 + #a8a8a8 边缘高光)
  - handles 全部换铁色 (保留透明背景)

用法:
  python make_sturdy_textures.py            # 生成 5 张贴图到双资源树
  python make_sturdy_textures.py --check    # 仅校验双树字节一致

输出 (两处字节一致):
  Xplat/src/main/resources/assets/fishweir/textures/block/sturdy_fishtrap_*.png
  Forge-1.21.1/src/main/resources/assets/fishweir/textures/block/sturdy_fishtrap_*.png
"""

from __future__ import annotations

import sys
from pathlib import Path

from PIL import Image

# ---------------------------------------------------------------- 路径
ROOT = Path(__file__).resolve().parents[2]  # FishWeir/
SRC_TEX = ROOT / "Xplat/src/main/resources/assets/fishweir/textures/block"
DST_TREES = [
    ROOT / "Xplat/src/main/resources/assets/fishweir/textures/block",
    ROOT / "Forge-1.21.1/src/main/resources/assets/fishweir/textures/block",
]
FACES = ("front", "side", "top", "bottom", "handles")

# ---------------------------------------------------------------- 色板
# 铁锭四角三段色 + 1px 过渡
IRON_LIGHT = (232, 232, 232)   # e8e8e8  角最亮 (高光)
IRON_MID = (200, 200, 200)     # c8c8c8  角主体
IRON_DARK = (154, 154, 154)    # 9a9a9a  角边缘/过渡
IRON_TRANS = (177, 177, 177)   # b1b1b1  角->网面 1px 过渡

# 铁栅栏网面
MESH_BODY = (138, 138, 138)    # 8a8a8a  网面主体
MESH_GAP = (92, 92, 92)        # 5c5c5c  网格缝隙 (竖条之间)
MESH_HIGHLIGHT = (168, 168, 168)  # a8a8a8  网面边缘高光


def luminance(px) -> float:
    r, g, b = px[0], px[1], px[2]
    return 0.2126 * r + 0.7152 * g + 0.0722 * b


# 原贴图的调色板 (逐像素实测):
#   木质框架 (深木色)  : 846b45 / 735d3e / 634f35 / 51402e / 433423 / 3a2b1c
#   网面 (浅木色条纹)  : c2a27d / b89060 (亮条)  a37946 / 956a36 (暗条)
#   原金属角帽 (灰)    : 9a9182 / a99c8a
# 网面与框架同为木色系, 不能靠"是否偏黄"区分, 必须按调色板精确归类。
NET_COLORS = {
    (0xc2, 0xa2, 0x7d): MESH_HIGHLIGHT,  # 最亮条
    (0xb8, 0x90, 0x60): MESH_BODY,       # 次亮条
    (0xa3, 0x79, 0x46): MESH_GAP,        # 暗条
    (0x95, 0x6a, 0x36): MESH_GAP,        # 最暗条
}
CORNER_CAP_COLORS = {(0x9a, 0x91, 0x82), (0xa9, 0x9c, 0x8a)}


def classify_front_side(img: Image.Image, face: str):
    """返回每个像素的类别: 'wood' / 'mesh' / 'corner' / 'transition'。"""
    w, h = img.size  # 16x16
    rgb = img.convert("RGBA").load()
    cls = [["wood"] * w for _ in range(h)]

    for y in range(h):
        for x in range(w):
            r, g, b, a = rgb[x, y]
            if a == 0:
                cls[y][x] = "transparent"
            elif (r, g, b) in NET_COLORS:
                cls[y][x] = "mesh"
            elif (r, g, b) in CORNER_CAP_COLORS:
                cls[y][x] = "corner"
            else:
                cls[y][x] = "wood"

    # --- 四角: 以可见面外接矩形的 4 个角为锚, 2x2 铁角核心 + 1px 过渡圈（只过渡木框） ---
    xs = [x for y in range(h) for x in range(w) if cls[y][x] != "transparent"]
    ys = [y for y in range(h) for x in range(w) if cls[y][x] != "transparent"]
    corners = [(min(xs), min(ys)), (max(xs), min(ys)),
               (min(xs), max(ys)), (max(xs), max(ys))]
    for (cx, cy) in corners:
        for y in range(max(0, cy - 2), min(h, cy + 3)):
            for x in range(max(0, cx - 2), min(w, cx + 3)):
                if cls[y][x] == "transparent":
                    continue
                d = max(abs(x - cx), abs(y - cy))
                if d <= 1:
                    cls[y][x] = "corner"
                elif d == 2 and cls[y][x] == "wood":
                    cls[y][x] = "transition"
    return cls


def corner_shade(x: int, y: int, bounds: tuple) -> tuple:
    """按 1px 过渡给四角选三段色 (离可见面角最近最亮, 外缘暗, 立体感)。"""
    x0, y0, x1, y1 = bounds
    d = min(
        max(abs(x - x0), abs(y - y0)),
        max(abs(x - x1), abs(y - y0)),
        max(abs(x - x0), abs(y - y1)),
        max(abs(x - x1), abs(y - y1)),
    )
    if d <= 0:
        return IRON_LIGHT
    return IRON_MID


def convert_face(img: Image.Image, face: str) -> Image.Image:
    """对一张 16x16 贴图做铁化改造, 返回新 RGBA 图。"""
    w, h = img.size
    src = img.convert("RGBA")
    rgb = src.load()
    out = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    px = out.load()

    cls = classify_front_side(src, face)
    stats = {"wood": 0, "corner": 0, "transition": 0, "mesh": 0, "transparent": 0}
    vis = [(x, y) for y in range(h) for x in range(w) if cls[y][x] != "transparent"]
    bounds = (min(p[0] for p in vis), min(p[1] for p in vis),
              max(p[0] for p in vis), max(p[1] for p in vis))

    for y in range(h):
        for x in range(w):
            r, g, b, a = rgb[x, y]
            if a == 0:
                px[x, y] = (0, 0, 0, 0)  # 保持透明
                stats["transparent"] += 1
                continue

            # 木框: 一律保留原色
            if cls[y][x] == "wood":
                px[x, y] = (r, g, b, a)
                stats["wood"] += 1
                continue

            stats[cls[y][x]] += 1

            if cls[y][x] == "transition":
                px[x, y] = (*IRON_TRANS, a)
                continue

            if cls[y][x] == "corner":
                px[x, y] = (*corner_shade(x, y, bounds), a)
                continue

            # --- mesh (网面): 铁栅栏灰, 沿用原图亮/暗条纹的明暗排布 ---
            px[x, y] = (*NET_COLORS[(r, g, b)], a)
    print(f"  {face:8s} 分类统计: {stats}")
    return out


def convert_handles(img: Image.Image) -> Image.Image:
    """handles: 保留轮廓/透明区, 有色部分全部换铁色 (亮部 light, 暗部 dark)。"""
    w, h = img.size
    rgb = img.convert("RGBA").load()
    out = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    px = out.load()
    for y in range(h):
        for x in range(w):
            r, g, b, a = rgb[x, y]
            if a == 0:
                continue
            lum = luminance((r, g, b))
            if lum >= 200:
                px[x, y] = (*IRON_LIGHT, a)
            elif lum >= 140:
                px[x, y] = (*IRON_MID, a)
            elif lum >= 80:
                px[x, y] = (*IRON_DARK, a)
            else:
                px[x, y] = (*MESH_GAP, a)  # 提手暗部
    return out


def main() -> int:
    do_check = "--check" in sys.argv
    if do_check:
        ok = True
        for f in FACES:
            blobs = []
            for tree in DST_TREES:
                p = tree / f"sturdy_fishtrap_{f}.png"
                blobs.append(p.read_bytes() if p.exists() else None)
            same = blobs[0] is not None and blobs[0] == blobs[1]
            print(f"{f:8s} {'一致' if same else '不一致/缺失'}")
            ok &= same
        return 0 if ok else 1

    for face in FACES:
        src_path = SRC_TEX / f"fishtrap_{face}.png"
        img = Image.open(src_path)
        converted = convert_handles(img) if face == "handles" else convert_face(img, face)

        for tree in DST_TREES:
            tree.mkdir(parents=True, exist_ok=True)
            dst = tree / f"sturdy_fishtrap_{face}.png"
            converted.save(dst, format="PNG", optimize=True)

        print(f"sturdy_fishtrap_{face}.png: {converted.size[0]}x{converted.size[1]} "
              f"({dst.stat().st_size} bytes @ {dst.parent.name})")

    # 双树字节一致性校验
    print()
    ok = True
    for face in FACES:
        blobs = [(tree / f"sturdy_fishtrap_{face}.png").read_bytes() for tree in DST_TREES]
        same = blobs[0] == blobs[1]
        print(f"{face:8s} Xplat==Forge-1.21.1: {same}")
        ok &= same
    return 0 if ok else 1


if __name__ == "__main__":
    raise SystemExit(main())
