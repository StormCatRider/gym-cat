#!/usr/bin/env python3
"""
PLAIN-ENGLISH GUIDE — tools/images/prepare_drawings.py
Turns open how-to pictures into the small pictures the app alternates (start ↔ end),
like a tiny video. Four sources, tried in this order:

  ek  Everkinetic (Greg Priday)              CC BY-SA 4.0   line drawings, 2 positions
      https://github.com/everkinetic/data
  w   Workout Guide (Bryl Lim, after Everkinetic)  CC BY-SA 4.0   same style, 3 positions
      https://github.com/bryllim/workout-guide
  o   Open Exercise Illustrations            CC0 (public domain)  gray 3D figure, dark background
      https://github.com/hitmanrepo/open-exercise-illustrations
  a   Open Exercise Art (Alex Mollard)       CC BY-SA 4.0   line drawings, 1 position
      https://github.com/AlexMollard/Open-Exercise-Art

CC BY-SA: give credit, say what changed, keep the pictures under the same license.
Changes: same canvas for all positions, cropped, resized, recolored (lines), saved as WebP.

What it writes:
  res/drawable-nodpi/<source>_<name>_<a|b|c>.webp
  core/model/Drawings.kt     which exercise uses which picture, and whom to credit

Run:  clone the four repos into one folder, named  ek  workout-guide
      open-exercise-illustrations  Open-Exercise-Art ,  then
      python3 tools/images/prepare_drawings.py <that folder>
Every pair was checked by eye. If a picture did not show the same movement,
the exercise was left out on purpose.
"""
import glob, os, sys
from PIL import Image, ImageOps

# exercise → Everkinetic number
EK = {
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

# exercise → source:name  (Workout Guide also says which of its 3 frames, in order)
MORE = dict(line.split() for line in """
bb_floor_press o:barbell-floor-press
db_floor_press o:dumbbell-floor-press
smith_incline_press o:smith-machine-incline-press
machine_incline_press o:plate-loaded-incline-chest-press
cable_chest_press o:standing-cable-chest-press
band_chest_press o:band-chest-press
pec_deck w:pec-deck:31
cable_crossover_low o:cable-fly-low-to-high
landmine_press w:landmine-press:31
trap_bar_deadlift w:trap-bar-deadlift:31
sumo_deadlift w:sumo-deadlift:31
rack_pull w:rack-pull:31
kb_deadlift o:kettlebell-deadlift
bb_row w:barbell-row:31
pendlay_row w:pendlay-row:31
smith_row o:smith-machine-bent-over-row
meadows_row w:meadows-row:31
band_row o:band-row
kb_row o:kettlebell-row
db_row_one_arm w:one-arm-dumbbell-row:31
kroc_row w:one-arm-dumbbell-row:31
db_chest_supported_row o:chest-supported-dumbbell-row
machine_row w:machine-row:31
seal_row o:seal-row
lat_pulldown_wide w:wide-grip-lat-pulldown:31
assisted_pullup_machine w:assisted-pull-up:31
machine_pullover o:machine-pullover
reverse_hyper w:reverse-hyperextension:31
glute_ham_raise o:glute-ham-raise
kb_swing w:kettlebell-swing:31
cable_pull_through w:cable-pull-through:31
face_pull w:face-pull:31
band_face_pull w:banded-face-pull:31
band_pull_apart w:band-pull-apart:31
bb_ohp w:overhead-press:31
db_shoulder_press_seated w:seated-dumbbell-press:31
db_shoulder_press_standing w:standing-dumbbell-press:31
machine_shoulder_press w:machine-shoulder-press:31
smith_shoulder_press o:smith-machine-overhead-press
band_overhead_press o:band-overhead-press
kb_press o:kettlebell-press
push_press w:push-press:31
arnold_press w:arnold-press:31
cable_lateral_raise w:cable-lateral-raise:31
machine_lateral_raise w:machine-lateral-raise:31
band_lateral_raise o:band-lateral-raise
plate_front_raise w:plate-front-raise:31
reverse_pec_deck w:reverse-pec-deck:31
ez_reverse_curl w:reverse-curl:31
band_pushdown o:band-tricep-pushdown
cable_overhead_extension o:cable-overhead-triceps-extension
cable_kickback_triceps o:cable-triceps-kickback
wrist_curl o:dumbbell-wrist-curl
reverse_wrist_curl o:dumbbell-reverse-wrist-curl
farmers_carry w:farmer-carry:31
pause_squat w:squat:31
db_goblet_squat w:goblet-squat:31
kb_goblet_squat o:kettlebell-goblet-squat
belt_squat w:belt-squat:31
pendulum_squat o:pendulum-squat
v_squat o:v-squat
leg_press_single o:single-leg-leg-press
lateral_lunge w:dumbbell-lateral-lunge:31
db_bulgarian w:bulgarian-split-squat:31
smith_bulgarian w:smith-machine-bulgarian-split-squat:31
db_rdl w:dumbbell-romanian-deadlift:31
db_rdl_single w:single-leg-romanian-deadlift:31
stiff_leg_deadlift o:romanian-deadlift
bb_hip_thrust w:hip-thrust:31
machine_hip_thrust o:hip-thrust-machine
bb_glute_bridge w:barbell-glute-bridge:31
db_hip_thrust w:dumbbell-hip-thrust:31
smith_hip_thrust w:smith-machine-hip-thrust:31
calf_raise_single_db w:single-leg-calf-raise:31
calf_raise_smith o:smith-machine-calf-raise
sissy_squat w:sissy-squat:31
nordic_curl w:nordic-hamstring-curl:31
power_clean o:power-clean
hang_clean o:hang-clean
kb_clean o:kettlebell-clean
kb_snatch o:kettlebell-snatch
turkish_getup o:turkish-get-up
kb_windmill o:kettlebell-windmill
cable_crunch o:cable-crunch
machine_crunch o:machine-abdominal-crunch
decline_situp w:decline-sit-up:31
v_up w:v-up:31
hanging_knee_raise w:hanging-knee-raise:31
hanging_leg_raise w:hanging-leg-raise:31
toes_to_bar o:toes-to-bar
plank w:plank:1
copenhagen_plank w:copenhagen-plank:1
hollow_hold w:hollow-body-hold:1
dead_bug w:dead-bug:31
bird_dog w:bird-dog:21
russian_twist w:weighted-russian-twist:31
pallof_press w:pallof-press:31
band_pallof w:banded-pallof-press:31
cable_woodchop w:cable-woodchop:31
ab_wheel o:ab-wheel-rollout
mountain_climber w:mountain-climber:21
flutter_kicks w:flutter-kick:31
heel_taps w:heel-tap:31
side_plank_dip w:side-plank-hip-dip:31
dragon_flag w:dragon-flag:31
pu_wall w:wall-push-up:31
pu_incline w:incline-push-up:31
pu_knee w:knee-push-up:31
pu_wide w:wide-push-up:31
pu_archer w:archer-push-up:31
pu_one_arm a:one-arm-push-up
burpee w:burpee:231
pl_dead_hang w:dead-hang:1
pl_scap_pull w:scapular-pull-up:31
pl_negative w:negative-pull-up:31
pl_chinup w:chin-up:31
pl_weighted w:weighted-pull-up:31
pl_lsit_pullup w:l-sit-pull-up:31
pl_archer a:archer-pull-up
pl_one_arm_negative a:one-arm-pull-up
muscle_up o:muscle-up
sq_assisted o:suspension-assisted-squat
sq_bodyweight w:bodyweight-squat:31
jump_squat w:jump-squat:31
sumo_squat_hold w:wall-sit:1
sq_bulgarian_bw a:bulgarian-split-squat
sq_shrimp w:shrimp-squat:31
sq_pistol w:pistol-squat:31
single_leg_hip_thrust w:single-leg-glute-bridge:31
tuck_lsit a:tuck-l-sit
lsit w:l-sit-hold:1
tuck_front_lever a:tuck-front-lever
tuck_planche_lean a:planche-lean
pike_pushup w:pike-push-up:31
pike_pushup_elevated w:feet-elevated-pike-push-up:31
wall_handstand_hold a:wall-handstand
hspu_wall w:wall-handstand-push-up:31
dip_weighted w:weighted-dip:31
dip_ring a:ring-dip
assisted_dip_machine o:assisted-dip-machine
treadmill_run w:running:31
outdoor_run a:running
walk a:walking
incline_walk w:treadmill-incline-walk:31
hike a:trail-running
stationary_bike w:cycling:31
indoor_cycling_bike a:cycling
rowing_machine w:rowing:31
elliptical w:elliptical:31
stair_climber w:stair-climber:31
jump_rope w:jump-rope:31
swimming a:swimming
hiit w:high-knees:31
air_bike w:assault-bike:31
battle_ropes w:battle-ropes:31
sprints a:running
st_hamstring_fold a:stretching
st_hamstring_seated o:seated-hamstring-stretch
st_quad_standing w:standing-quad-stretch:1
st_hip_flexor w:kneeling-hip-flexor-stretch:31
st_pigeon o:pigeon-stretch
st_figure4 o:figure-four-stretch
st_butterfly w:butterfly-stretch:1
st_9090 o:ninety-ninety-hip-stretch
st_calf_wall w:wall-calf-stretch:1
st_ankle_knee_wall a:knee-to-wall-dorsiflexion
st_chest_doorway w:doorway-chest-stretch:1
st_cross_body_shoulder w:cross-body-shoulder-stretch:1
st_triceps_overhead o:overhead-triceps-stretch
st_lat_side_bend o:overhead-lat-side-bend
st_child_pose w:childs-pose:1
st_cat_cow w:cat-cow-stretch:31
st_cobra o:cobra-stretch
st_down_dog o:downward-dog
st_spinal_twist o:lying-spinal-twist
st_neck_side o:neck-side-stretch
st_wrist_flexor o:wrist-flexor-stretch
st_worlds_greatest w:worlds-greatest-stretch:31
st_squat_hold a:deep-squat-hold
""".split("\n") if line)

# A close movement, for exercises without their own picture. The app says "similar movement".
SIMILAR = dict(line.split() for line in """
db_bench_neutral 0059
deficit_deadlift 0099
bb_bulgarian w:bulgarian-split-squat:31
lat_pulldown_single 0096
pushdown_single 0205
pl_band w:assisted-pull-up:31
kb_front_squat o:kettlebell-goblet-squat
trap_bar_shrug 0005
band_good_morning 0101
plate_press o:dumbbell-squeeze-press
incline_y_raise o:prone-y-raise
bayesian_curl o:single-arm-cable-curl
pu_pseudo_planche a:planche-lean
muscle_up_jumping o:muscle-up
outdoor_ride a:cycling
landmine_row w:meadows-row:31
z_press 0004
dip_straight_bar 0172
pl_high_pullup 0087
st_glute_seated o:figure-four-stretch
st_thoracic_open_book o:thoracic-rotations
""".split("\n") if line)

SIZE = 480          # longest side in pixels
MARGIN = 0.04       # empty border so lines never touch the edge
INK = (20, 33, 61)  # navy lines, like the cats' outlines
DARK = (8, 9, 11)   # background of the gray 3D figures (same color as the tile in the app)

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
RES = os.path.join(ROOT, "app/src/main/res/drawable-nodpi")
KT = os.path.join(ROOT, "app/src/main/java/com/gymcat/app/core/model/Drawings.kt")


def union(boxes):
    return (min(b[0] for b in boxes), min(b[1] for b in boxes), max(b[2] for b in boxes), max(b[3] for b in boxes))


def save_lines(masks, name):
    """masks = how solid each pixel of the line is (0–255), all on the same canvas."""
    box = union([m.point(lambda v: 255 if v > 40 else 0).getbbox() for m in masks])
    k = SIZE * (1 - 2 * MARGIN) / max(box[2] - box[0], box[3] - box[1])
    for m, letter in zip(masks, "abc"):
        c = m.crop(box)
        c = c.resize((max(1, round(c.width * k)), max(1, round(c.height * k))), Image.LANCZOS)
        top = max(c.getextrema()[1], 1)                                  # some files are half transparent
        c = c.point(lambda v: round(min(255, v * 255 / top) / 17) * 17)  # 16 levels = much smaller file
        alpha = Image.new("L", (SIZE, SIZE), 0)
        alpha.paste(c, ((SIZE - c.width) // 2, (SIZE - c.height) // 2))
        out = Image.new("RGBA", (SIZE, SIZE), INK + (0,))
        out.putalpha(alpha)
        out.save(os.path.join(RES, f"{name}_{letter}.webp"), "WEBP", lossless=True, method=6)


def save_photos(ims, name):
    """Gray 3D figures: crop the empty dark part, keep the camera the same in every frame."""
    boxes = []
    for im in ims:
        g = im.convert("L")
        boxes.append(g.point(lambda v: 255 if v > 45 else 0).getbbox())
    b = union(boxes)
    pad = round(0.10 * max(b[2] - b[0], b[3] - b[1]))
    b = (max(0, b[0] - pad), max(0, b[1] - pad), min(ims[0].width, b[2] + pad), min(ims[0].height, b[3] + pad))
    for im, letter in zip(ims, "abc"):
        c = im.convert("RGB").crop(b)
        c.thumbnail((SIZE, SIZE), Image.LANCZOS)
        out = Image.new("RGB", (SIZE, SIZE), DARK)
        out.paste(c, ((SIZE - c.width) // 2, (SIZE - c.height) // 2))
        out.save(os.path.join(RES, f"{name}_{letter}.webp"), "WEBP", quality=78, method=6)


def everkinetic(src, num):
    inks = []
    for pos in ("relaxation", "tension"):
        im = Image.open(os.path.join(src, "ek/dist/png", f"{num}-{pos}.png")).convert("RGBA")
        # Some files have a white background: put all on white, then "how dark" = how solid the line is.
        ink = ImageOps.invert(Image.alpha_composite(Image.new("RGBA", im.size, "white"), im).convert("L"))
        inks.append(ink.crop(ink.point(lambda v: 255 if v > 40 else 0).getbbox()))
    # Feet (bottom) lined up, so the figure keeps its place when it moves.
    w, h = max(i.width for i in inks), max(i.height for i in inks)
    masks = []
    for i in inks:
        m = Image.new("L", (w, h), 0)
        m.paste(i, ((w - i.width) // 2, h - i.height))
        masks.append(m)
    save_lines(masks, f"ek_{num}")
    return f"ek_{num}", 2


def other(src, spec):
    p = spec.split(":")
    kind, slug = p[0], p[1]
    if kind == "w":
        name = "wg_" + slug.replace("-", "_")
        files = [os.path.join(src, "workout-guide/packages/workout-guide/assets", slug, f"frame-{n}.png") for n in p[2]]
        save_lines([Image.open(f).convert("RGBA").getchannel("A") for f in files], name)
    elif kind == "a":
        name = "oa_" + slug.replace("-", "_")
        files = [os.path.join(src, "Open-Exercise-Art/png", slug + ".png")]
        save_lines([Image.open(files[0]).convert("RGBA").getchannel("A")], name)
    else:
        name = "oi_" + slug.replace("-", "_")
        d = os.path.join(src, "open-exercise-illustrations/images", slug)
        files = [os.path.join(d, f) for f in ("start.webp", "mid.webp", "end.webp", "hold.webp") if os.path.exists(os.path.join(d, f))]
        save_photos([Image.open(f) for f in files], name)
    return name, len(files)


def main(src):
    for f in glob.glob(os.path.join(RES, "[ewo][kgia]_*.webp")):
        os.remove(f)                                                     # start clean
    done, rows = {}, []
    for ex, spec in list(EK.items()) + list(MORE.items()) + list(SIMILAR.items()):
        if spec not in done:
            done[spec] = other(src, spec) if ":" in spec else everkinetic(src, spec)
        name, n = done[spec]
        rows.append(f'        "{ex}" to Drawing("{name}", {n}{", similar = True" if ex in SIMILAR else ""}),'.replace("True", "true"))
    assert len(rows) == len(set(r.split('"')[1] for r in rows)), "an exercise is listed twice"
    open(KT, "w", encoding="utf-8").write(HEAD + "\n".join(rows) + TAIL)
    files = glob.glob(os.path.join(RES, "[ewo][kgia]_*.webp"))
    print(f"{len(rows)} exercises, {len(files)} pictures, {sum(map(os.path.getsize, files)) / 1e6:.2f} MB")


HEAD = '''/*
╔══════════════════════════════════════════════════════════════════╗
║ PLAIN-ENGLISH GUIDE — core/model/Drawings.kt                       ║
║ Which how-to picture belongs to each exercise.                    ║
║ "bb_curl" to Drawing("ek_0211", 2) means the app alternates the    ║
║ 2 pictures res/drawable-nodpi/ek_0211_a.webp and ek_0211_b.webp.   ║
║ 1 picture = it doesn't move (holds and stretches).                 ║
║ similar = true → a close movement, not exactly the same; the app   ║
║ says so under the picture.                                         ║
║ The first letters say where it comes from and whom to credit.      ║
║                                                                    ║
║ GENERATED by tools/images/prepare_drawings.py — edit there.        ║
╚══════════════════════════════════════════════════════════════════╝
*/
package com.gymcat.app.core.model

data class Drawing(val name: String, val frames: Int, val similar: Boolean = false) {
    /** File names in order: name_a, name_b, name_c. */
    val files: List<String> get() = listOf("a", "b", "c").take(frames).map { name + "_" + it }
    /** The one used as a small icon: the last position. */
    val icon: String get() = files.last()
    /** Gray 3D figures have a dark background; line drawings are dark lines on a light tile. */
    val dark: Boolean get() = name.startsWith("oi_")
    /** Shown under the picture. Most licenses require it. */
    val credit: String get() = when (name.take(2)) {
        "ek" -> "Everkinetic · CC BY-SA 4.0"
        "wg" -> "Bryl Lim, Everkinetic · CC BY-SA 4.0"
        "oa" -> "Open Exercise Art, Alex Mollard · CC BY-SA 4.0"
        else -> "Open Exercise Illustrations · CC0"
    }
}

object Drawings {
    private val map: Map<String, Drawing> = mapOf(
'''
TAIL = '''
    )

    /** null when that exercise has no picture. */
    fun of(exerciseId: String?): Drawing? = map[exerciseId]
}
'''

if __name__ == "__main__":
    main(sys.argv[1])
