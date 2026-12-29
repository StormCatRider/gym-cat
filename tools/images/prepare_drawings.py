#!/usr/bin/env python3
"""
PLAIN-ENGLISH GUIDE — tools/images/prepare_drawings.py
Turns the Everkinetic line drawings into the two small pictures per exercise
that the app alternates (start position ↔ end position), like a tiny video.

Source : https://github.com/everkinetic/data  (by Greg Priday / Everkinetic)
License: Creative Commons Attribution-ShareAlike 4.0 (CC BY-SA 4.0)
         → we must give credit, say what we changed, and keep THESE PICTURES
           (also our edited copies) under the same license.
Changes: both positions placed on one same-size canvas, shrunk, saved as WebP.

What it writes:
  res/drawable-nodpi/ek_<number>_a.webp and _b.webp   (the pictures)
  core/model/Drawings.kt                              (which exercise uses which)

Run:  git clone https://github.com/everkinetic/data /tmp/ek
      python3 tools/images/prepare_drawings.py /tmp/ek
Every pair below was checked by eye. If a drawing did not show exactly the same
movement, the exercise was left out on purpose.
"""
import os, sys
from PIL import Image, ImageOps

MAP = {
 # chest
 "bb_bench_press": "0042", "db_bench_press": "0055", "smith_bench_press": "0078", "bb_incline_press": "0043",
 "db_incline_press": "0061", "bb_decline_press": "0051", "db_decline_press": "0052", "machine_chest_press": "0066",
 "db_fly": "0056", "cable_fly": "0048", "db_incline_fly": "0062", "cable_incline_fly": "0060",
 # back and hips
 "bb_deadlift": "0099", "bb_rdl": "0118", "tbar_row": "0029", "cable_row_seated": "0025",
 "lat_pulldown_close": "0096", "lat_pulldown_underhand": "0093", "straight_arm_pulldown": "0092",
 "db_pullover": "0046", "bb_shrug": "0030", "db_shrug": "0005", "cable_shrug": "0009",
 "back_extension": "0103", "good_morning": "0101",
 # shoulders
 "db_lateral_raise": "0018", "db_front_raise": "0033", "cable_front_raise": "0008", "db_rear_delt_fly": "0032",
 "cable_rear_delt_fly": "0017", "bb_upright_row": "0014", "cable_upright_row": "0015", "db_upright_row": "0016",
 # arms
 "bb_curl": "0211", "db_curl": "0224", "ez_curl": "0226", "cable_curl": "0212", "band_curl": "0261",
 "db_incline_curl": "0214", "concentration_curl": "0220", "spider_curl": "0225", "drag_curl": "0222",
 "zottman_curl": "0251", "ez_preacher_curl": "0239", "db_preacher_curl": "0237", "machine_preacher_curl": "0236",
 "hammer_curl": "0227", "cable_hammer_curl": "0216", "pushdown_bar": "0205", "pushdown_rope": "0206",
 "db_overhead_extension": "0198", "ez_overhead_extension": "0201", "ez_skull_crusher": "0183",
 "db_skull_crusher": "0184", "db_tate_press": "0203", "jm_press": "0175", "close_grip_bench": "0049", "db_kickback": "0204",
 # legs
 "bb_back_squat": "0122", "bb_front_squat": "0138", "smith_squat": "0124", "box_squat": "0133", "zercher_squat": "0161",
 "band_squat": "0155", "hack_squat": "0123", "leg_press": "0127", "db_lunge_walking": "0121", "bb_lunge": "0114",
 "db_reverse_lunge": "0129", "db_step_up": "0137", "leg_extension": "0142", "leg_curl_lying": "0117",
 "leg_curl_seated": "0119", "leg_curl_standing": "0120", "hip_abduction": "0156", "hip_adduction": "0157",
 "cable_glute_kickback": "0112", "calf_raise_standing": "0282", "calf_raise_seated": "0279", "calf_raise_leg_press": "0273",
 # body weight
 "crunch": "0291", "bicycle_crunch": "0284", "reverse_crunch": "0287", "side_plank": "0113", "lying_leg_raise": "0021",
 "pu_standard": "0077", "pu_decline": "0075", "pu_diamond": "0188", "dip_bench": "0162", "dip_parallel": "0172",
 "pl_pullup": "0087", "inverted_row": "0086", "glute_bridge_bw": "0109",
}
SIZE = 480          # longest side in pixels
MARGIN = 0.04       # empty border so lines never touch the edge

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
RES = os.path.join(ROOT, "app/src/main/res/drawable-nodpi")
KT = os.path.join(ROOT, "app/src/main/java/com/gymcat/app/core/model/Drawings.kt")


def main(src):
    total = 0
    for num in sorted(set(MAP.values())):
        frames = []
        for pos in ("relaxation", "tension"):
            im = Image.open(os.path.join(src, "dist/png", f"{num}-{pos}.png")).convert("RGBA")
            # Some files have a white background: put all on white, then "how dark" = how solid the line is.
            white = Image.new("RGBA", im.size, "white")
            ink = ImageOps.invert(Image.alpha_composite(white, im).convert("L"))
            frames.append(ink.crop(ink.point(lambda v: 255 if v > 40 else 0).getbbox()))
        # Same canvas for both, feet (bottom) lined up, so the figure keeps its size when it moves.
        w, h = max(f.width for f in frames), max(f.height for f in frames)
        k = SIZE * (1 - 2 * MARGIN) / max(w, h)
        for im, letter in zip(frames, "ab"):
            big = Image.new("L", (w, h), 0)
            big.paste(im, ((w - im.width) // 2, h - im.height))
            small = big.resize((max(1, round(w * k)), max(1, round(h * k))), Image.LANCZOS)
            small = small.point(lambda v: round(v / 17) * 17)            # 16 gray levels = much smaller file
            alpha = Image.new("L", (SIZE, SIZE), 0)
            alpha.paste(small, ((SIZE - small.width) // 2, (SIZE - small.height) // 2))
            out = Image.new("RGBA", (SIZE, SIZE), (20, 33, 61, 0))        # navy lines, like the cats' outlines
            out.putalpha(alpha)
            p = os.path.join(RES, f"ek_{num}_{letter}.webp")
            out.save(p, "WEBP", lossless=True, method=6)
            total += os.path.getsize(p)
    rows = "\n".join(f'        "{k}" to "ek_{v}",' for k, v in MAP.items())
    open(KT, "w", encoding="utf-8").write(f'''/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — core/model/Drawings.kt                       ║
║ Which how-to drawing belongs to each exercise.                    ║
║ "bb_curl" to "ek_0211" means the app alternates the two pictures   ║
║ res/drawable-nodpi/ek_0211_a.webp (start) and ek_0211_b.webp (end).║
║                                                                    ║
║ GENERATED by tools/images/prepare_drawings.py — edit there.        ║
║ Drawings: Everkinetic (Greg Priday), CC BY-SA 4.0.                 ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.core.model

object Drawings {{
    /** Shown under every drawing: the license asks for credit. */
    const val CREDIT = "Everkinetic · CC BY-SA 4.0"

    private val map: Map<String, String> = mapOf(
{rows}
    )

    /** "bb_curl" → "ek_0211", or null when that exercise has no drawing. */
    fun of(exerciseId: String?): String? = map[exerciseId]
}}
''')
    print(f"{len(MAP)} exercises, {2 * len(set(MAP.values()))} pictures, {total / 1e6:.2f} MB")


if __name__ == "__main__":
    main(sys.argv[1])
