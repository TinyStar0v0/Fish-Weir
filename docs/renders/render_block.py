#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
render_block.py
===============
FishWeir「坚固鱼梁 (sturdy_fishtrap)」方块 3D 渲染预览。

真 3D 流水线:
  1. 依据 models/block/fishtrap.json 的两个 cuboid 手工展开 6 面 x 2 三角形;
  2. 每顶点透视投影 (rotate_y -> rotate_x -> translate);
  3. 逐三角形光栅化: 重心坐标插值 + 1/w 透视校正 + z-buffer;
  4. 面贴图 16x16 RGBA, UV 映射 + 最近邻采样 + 整数倍放大;
  5. 面级方向光: 顶面最亮 / 左面中等 / 右面最暗; alpha 混合浅色背景。

输出:
  docs/renders/sturdy_fishtrap_3d.png      (>=640x640)
  docs/renders/fishtrap_reference_3d.png   (原版贴图, 同视角)

用法:
  python render_block.py [sturdy|reference|both]
"""

from __future__ import annotations

import math
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[2]  # FishWeir/
TEX = ROOT / "Xplat/src/main/resources/assets/fishweir/textures/block"
OUT_DIR = Path(__file__).resolve().parent

# 模型几何 (来自 Xplat/src/main/generated/assets/fishweir/models/block/fishtrap.json)
BOX_FROM = (0.0, 0.0, 3.0)
BOX_TO = (16.0, 10.0, 13.0)
HANDLE_FROM = (2.0, 10.0, 8.0)
HANDLE_TO = (14.0, 16.0, 8.0)

W, H = 800, 800          # 画布
SS = 2                   # 超采样倍数 (抗锯齿, 输出时缩回)
BG = (238, 236, 232)     # 浅色中性背景

# 方向光照 (RGB 乘数): 顶面最亮, 左面(北)中等, 右面(东)最暗
SHADE = {
    "up": (1.00, 0.98, 0.92),
    "north": (0.68, 0.66, 0.63),
    "south": (0.68, 0.66, 0.63),
    "west": (0.84, 0.82, 0.78),
    "east": (0.52, 0.51, 0.50),
    "down": (0.45, 0.44, 0.44),
    "handle": (0.90, 0.88, 0.84),
}


# ---------------------------------------------------------------- 几何
def cuboid_tris(lo, hi, tex_map, uvs):
    """展开一个 cuboid 为三角形列表。每个 tri: (v0,v1,v2, uv0,uv1,uv2, face)。
    UV: 面上四角对应的贴图像素坐标 (u 向右, v 向下)。"""
    x0, y0, z0 = lo
    x1, y1, z1 = hi
    tris = []

    def quad(p0, p1, p2, p3, face):
        t0, t1, t2, t3 = uvs[face]
        tris.append((p0, p1, p2, t0, t1, t2, face))
        tris.append((p0, p2, p3, t0, t2, t3, face))

    # up: 顶面 (y=y1)
    quad((x0, y1, z1), (x1, y1, z1), (x1, y1, z0), (x0, y1, z0), "up")
    # down: 底面 (y=y0)
    quad((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1), "down")
    # north: 前 (z=z0)
    quad((x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), "north")
    # south: 后 (z=z1)
    quad((x1, y0, z1), (x0, y0, z1), (x0, y1, z1), (x1, y1, z1), "south")
    # west: 左 (x=x0)
    quad((x0, y0, z1), (x0, y0, z0), (x0, y1, z0), (x0, y1, z1), "west")
    # east: 右 (x=x1)
    quad((x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0), "east")
    return tris


def build_scene(tex_map):
    """返回三角形列表 (世界坐标, 单位=模型像素)。"""
    uvs_box = {
        "up": ((0, 3), (16, 3), (16, 13), (0, 13)),
        "down": ((0, 3), (16, 3), (16, 13), (0, 13)),
        "north": ((0, 3), (16, 3), (16, 13), (0, 13)),
        "south": ((0, 3), (16, 3), (16, 13), (0, 13)),
        "west": ((3, 3), (13, 3), (13, 13), (3, 13)),
        "east": ((3, 3), (13, 3), (13, 13), (3, 13)),
    }
    uvs_hd = {
        "up": ((2, 7), (14, 7), (14, 13), (2, 13)),
        "down": ((2, 7), (14, 7), (14, 13), (2, 13)),
        "north": ((2, 7), (14, 7), (14, 13), (2, 13)),
        "south": ((2, 7), (14, 7), (14, 13), (2, 13)),
        "west": ((2, 7), (14, 7), (14, 13), (2, 13)),
        "east": ((2, 7), (14, 7), (14, 13), (2, 13)),
    }
    tris = []
    tris += cuboid_tris(BOX_FROM, BOX_TO, tex_map, uvs_box)

    # 提手是零厚度薄板 (z0==z1==8): 普通 cuboid 展开会全是退化三角形,
    # 特判为一张双面四边形 (两个三角形, 正反同贴图)。
    hx0, hy0, hz = HANDLE_FROM
    hx1, hy1, _ = HANDLE_TO
    t0, t1, t2, t3 = uvs_hd["north"]
    q = ((hx0, hy0, hz), (hx1, hy0, hz), (hx1, hy1, hz), (hx0, hy1, hz))
    tris.append((q[0], q[1], q[2], t0, t1, t2, "handle"))
    tris.append((q[0], q[2], q[3], t0, t2, t3, "handle"))
    return tris


# ---------------------------------------------------------------- 投影
def project(p, cy, sy, cx, sx, scale, center):
    """旋转 (Y then X) + 透视投影, 返回屏幕坐标和深度。"""
    x, y, z = p[0] - center[0], p[1] - center[1], p[2] - center[2]
    x, z = x * cy - z * sy, x * sy + z * cy
    y, z = y * cx - z * sx, y * sx + z * cx
    z += 46.0                       # 相机距离
    f = scale * W / (2.0 * z)       # 透视除法
    sx_ = W / 2 + x * f
    sy_ = H / 2 - y * f
    return sx_ * SS, sy_ * SS, z


# ---------------------------------------------------------------- 光栅化
def rasterize(tris, textures, yaw, pitch, scale, center):
    buf = Image.new("RGBA", (W * SS, H * SS), (*BG, 255))
    px = buf.load()
    zbuf = [[1e9] * (W * SS) for _ in range(H * SS)]

    cy, sy = math.cos(yaw), math.sin(yaw)
    cx, sx = math.cos(pitch), math.sin(pitch)

    for (p0, p1, p2, uv0, uv1, uv2, face) in tris:
        s0 = project(p0, cy, sy, cx, sx, scale, center)
        s1 = project(p1, cy, sy, cx, sx, scale, center)
        s2 = project(p2, cy, sy, cx, sx, scale, center)

        tex = textures[face]
        tw, th = tex.size
        shade = SHADE[face]

        minx = max(0, int(min(s0[0], s1[0], s2[0])))
        maxx = min(W * SS - 1, int(max(s0[0], s1[0], s2[0])) + 1)
        miny = max(0, int(min(s0[1], s1[1], s2[1])))
        maxy = min(H * SS - 1, int(max(s0[1], s1[1], s2[1])) + 1)

        ax, ay = s0[0], s0[1]
        bx, by = s1[0], s1[1]
        cxp, cyp = s2[0], s2[1]
        denom = (by - cyp) * (ax - cxp) + (cxp - bx) * (ay - cyp)
        if abs(denom) < 1e-9:
            continue

        for yy in range(miny, maxy + 1):
            for xx in range(minx, maxx + 1):
                fx, fy = xx + 0.5, yy + 0.5
                l0 = ((by - cyp) * (fx - cxp) + (cxp - bx) * (fy - cyp)) / denom
                l1 = ((cyp - ay) * (fx - cxp) + (ax - cxp) * (fy - cyp)) / denom
                l2 = 1.0 - l0 - l1
                if l0 < 0 or l1 < 0 or l2 < 0:
                    continue
                # 透视校正 (1/w 插值)
                w0 = l0 / s0[2]
                w1 = l1 / s1[2]
                w2 = l2 / s2[2]
                wsum = w0 + w1 + w2
                z = 1.0 / wsum
                if z >= zbuf[yy][xx]:
                    continue
                # UV 插值 -> 最近邻采样
                u = (w0 * uv0[0] + w1 * uv1[0] + w2 * uv2[0]) / wsum
                v = (w0 * uv0[1] + w1 * uv1[1] + w2 * uv2[1]) / wsum
                ti = min(tw - 1, max(0, int(u)))
                tj = min(th - 1, max(0, int(v)))
                r, g, b, a = tex.getpixel((ti, tj))
                if a < 8:
                    continue
                zbuf[yy][xx] = z
                r = min(255, int(r * shade[0]))
                g = min(255, int(g * shade[1]))
                b = min(255, int(b * shade[2]))
                px[xx, yy] = (r, g, b, 255)
    return buf.resize((W, H), Image.LANCZOS)


# ---------------------------------------------------------------- 主流程
def render(tex_dir, prefix, out_path):
    tex_map = {}
    for face in ("front", "side", "top", "bottom", "handles"):
        tex_map[face] = Image.open(tex_dir / f"{prefix}_{face}.png").convert("RGBA")
    # 面名 -> 贴图
    textures = {
        "up": tex_map["top"], "down": tex_map["bottom"],
        "north": tex_map["front"], "south": tex_map["front"],
        "west": tex_map["side"], "east": tex_map["side"],
        "handle": tex_map["handles"],
    }
    tris = build_scene(textures)
    center = (8.0, 8.0, 8.0)
    # pitch 取正: 模型 Rx(+20°) 后顶面法线朝向相机 (能俯视顶面,
    # 且顶面远边高、近边低, 透视正确); yaw=-35° 时可见三面 =
    # 顶面 + 南面(屏幕右, 最暗) + 西面(屏幕左, 中等亮度)
    yaw = math.radians(-35)
    pitch = math.radians(20)
    scale = 3.6   # 16px 箱体投影约 620px, 适配 800px 画布留边
    img = rasterize(tris, textures, yaw, pitch, scale, center)
    img.save(out_path, format="PNG", optimize=True)
    print(f"已渲染: {out_path.name}  {img.size[0]}x{img.size[1]}  {out_path.stat().st_size} bytes")


def main():
    which = "both"
    if len(sys.argv) > 1:
        which = sys.argv[1]
    if which in ("sturdy", "both"):
        render(TEX, "sturdy_fishtrap", OUT_DIR / "sturdy_fishtrap_3d.png")
    if which in ("reference", "both"):
        render(TEX, "fishtrap", OUT_DIR / "fishtrap_reference_3d.png")


if __name__ == "__main__":
    import sys
    raise SystemExit(main())
