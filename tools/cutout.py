"""Cut a statue out of its photo background (GrabCut seeded by brightness) and save an RGBA PNG."""
import sys
import cv2
import numpy as np
from scipy import ndimage

def cutout(src, dst, crop=None, thresh=40, close=21, fg_rect=None, fg_poly=None, blue_bg=False, bg_poly=None):
    img = cv2.imread(src)
    if crop:
        x0, y0, x1, y1 = crop
        img = img[y0:y1, x0:x1]
    h, w = img.shape[:2]
    hsv = cv2.cvtColor(img, cv2.COLOR_BGR2HSV)
    v = hsv[..., 2].astype(np.int32)

    bright = v > thresh
    # bridge dark inlay stripes (lapis on the nemes) so they count as part of the object
    k = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (close, close))
    solid = cv2.morphologyEx(bright.astype(np.uint8), cv2.MORPH_CLOSE, k)
    solid = ndimage.binary_fill_holes(solid)

    mask = np.where(solid, cv2.GC_PR_FGD, cv2.GC_PR_BGD).astype(np.uint8)
    core = cv2.erode(solid.astype(np.uint8), k, iterations=2)
    mask[core > 0] = cv2.GC_FGD
    far = cv2.dilate(solid.astype(np.uint8), k, iterations=2) == 0
    mask[far] = cv2.GC_BGD
    mask[:3, :] = mask[-3:, :] = cv2.GC_BGD
    mask[:, :3] = mask[:, -3:] = cv2.GC_BGD
    if fg_poly is not None:
        poly = np.array(fg_poly, np.int32) - (np.array(crop[:2]) if crop else 0)
        pm = np.zeros((h, w), np.uint8); cv2.fillPoly(pm, [poly], 1)
        solid = np.logical_or(solid, pm > 0)
        mask[pm > 0] = cv2.GC_PR_FGD
        mask[cv2.erode(pm, k) > 0] = cv2.GC_FGD
    if blue_bg:
        hue, sat = hsv[..., 0], hsv[..., 1]
        bluish = (hue >= 95) & (hue <= 130) & (sat > 120)
        mask[bluish & (mask != cv2.GC_FGD)] = cv2.GC_BGD
    bgm = None
    if bg_poly is not None:
        bp = np.array(bg_poly, np.int32) - (np.array(crop[:2]) if crop else 0)
        bgm = np.zeros((h, w), np.uint8); cv2.fillPoly(bgm, [bp], 1)
        mask[bgm > 0] = cv2.GC_BGD
    if fg_rect:
        x0, y0, x1, y1 = fg_rect
        mask[y0:y1, x0:x1] = cv2.GC_FGD

    bgd, fgd = np.zeros((1, 65), np.float64), np.zeros((1, 65), np.float64)
    cv2.grabCut(img, mask, None, bgd, fgd, 6, cv2.GC_INIT_WITH_MASK)
    fg = np.isin(mask, (cv2.GC_FGD, cv2.GC_PR_FGD))

    if bgm is not None:
        fg &= bgm == 0
    # keep the largest piece, fill holes, smooth the edge
    lab, n = ndimage.label(fg)
    if n > 1:
        sizes = ndimage.sum(fg, lab, range(1, n + 1))
        fg = lab == (1 + int(np.argmax(sizes)))
    fg = ndimage.binary_fill_holes(fg)
    fg = cv2.morphologyEx(fg.astype(np.uint8), cv2.MORPH_OPEN, cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (5, 5)))
    alpha = cv2.GaussianBlur(fg.astype(np.float32) * 255, (0, 0), 1.2)

    rgba = cv2.cvtColor(img, cv2.COLOR_BGR2BGRA)
    rgba[..., 3] = np.clip(alpha, 0, 255).astype(np.uint8)
    ys, xs = np.where(rgba[..., 3] > 10)
    rgba = rgba[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
    cv2.imwrite(dst, rgba)

if __name__ == "__main__":
    cutout("/tmp/photos/tut.jpg", "/tmp/photos/tut_cut.png", thresh=45, close=25)
    crown = [(82, 325), (150, 270), (240, 215), (340, 190), (440, 172), (495, 166), (510, 175), (560, 300),
             (590, 410), (500, 440), (440, 540), (370, 610), (290, 550), (190, 450), (85, 335)]
    cutout("/tmp/photos/nef.jpg", "/tmp/photos/nef_cut.png", crop=(52, 62, 742, 985), thresh=60, close=15,
           fg_poly=crown, blue_bg=True,
           bg_poly=[(52, 62), (742, 62), (742, 420), (605, 420), (566, 300), (514, 162), (495, 158), (440, 164), (340, 182), (240, 207), (150, 262), (80, 316), (52, 316)])
