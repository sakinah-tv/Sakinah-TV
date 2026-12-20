// Morocco, Egypt, Palestine, Türkiye, Saudi Arabia, Uzbekistan. Each view is drawn on the 852×408 window: `far` behind
// the words, `near` at the two sides of them (x 30–250 and 590–825), standing on y 372.

export const ma = {
  far(p) {   // the High Atlas, with snow
    p.far(0.26, 0.9);
    p.peaks(0, 300, 70, 250, 120, 272, 190, 214, 250, 262, 320, 226, 400, 284, 470, 238, 540, 276, 620, 208, 690, 258, 760, 222, 852, 286);
    p.snow(0.6, 0.7);
    for (const [x, y, w] of [[190, 214, 26], [320, 226, 22], [470, 238, 22], [620, 208, 30], [760, 222, 24]]) {
      p.poly(x, y, x + w, y + w * 0.82, x + w * 0.4, y + w * 0.62, x, y + w * 0.95, x - w * 0.45, y + w * 0.6, x - w, y + w * 0.78);
    }
  },
  near(p) {
    p.far(0.55);
    for (const [x, y, w] of [[34, 318, 60], [86, 300, 46], [128, 326, 70], [560, 330, 70], [790, 316, 70]]) { p.rect(x, y, w); p.merlons(x, y, w, 6, 5); }
    // Ait Benhaddou: earthen towers
    const clay = ['#B4643C', 0.9], dark = ['#7C3F28', 0.8];
    for (const [x, y, w] of [[58, 268, 34], [124, 252, 38], [186, 290, 32]]) {
      p.own(...clay); p.poly(x, y, x + w, y, x + w + 5, 420, x - 5, 420); p.teeth(x - 1, y, w + 2, 4, 9);
      p.own(...dark); for (let r = 0; r < 3; r++) for (let i = 0; i < 3; i++) p.rect(x + 6 + (i * (w - 15)) / 2, y + 12 + r * 13, 4, 7);
    }
    p.own(...clay); p.rect(88, 306, 40); p.rect(160, 320, 30);
    p.lamp(); p.arch(108, 356, 14, 24); p.arch(174, 360, 11, 20);
    // The Koutoubia
    const stone = ['#C98A5E'], tile = ['#2F9C8A', 1.1];
    p.own(...stone); p.rect(676, 190, 52); p.merlons(674, 190, 56, 6, 9);
    p.own(...tile); p.rect(676, 197, 52, 9);
    p.own('#8C5638'); for (const y of [222, 262, 304]) { p.arch(692, y + 24, 12, 24); p.arch(712, y + 24, 12, 24); }
    p.lamp(0.8); for (const y of [232, 272]) p.arch(702, y + 14, 5, 12);
    p.own(...stone); p.rect(690, 160, 24, 32); p.merlons(689, 160, 26, 4, 5); p.hemi(702, 156, 11, 1.1);
    p.own('#E8B84A', 1.3); for (const [y, r] of [[140, 4.6], [131, 3.6], [124, 2.6]]) p.disc(702, y, r);
    p.own('#A76242', 0.85); p.rect(600, 326, 80); p.rect(726, 322, 110); p.merlons(600, 326, 80, 8, 7); p.merlons(726, 322, 110, 10, 7);
    p.lamp(); p.arches(744, 360, 12, 26, 4, 24); p.arch(640, 362, 16, 28);
    p.ground(); p.palm(652, 376, 92, -8); p.palm(790, 376, 74, 8); p.palm(226, 376, 70, 6);
    p.foot();
  },
};

export const eg = {
  far(p) {
    p.far(0.16, 0.6); p.hills(0, 316, 200, 300, 400, 312, 650, 300, 852, 312);
    for (const [x, y, w] of [[92, 226, 104], [196, 250, 82], [266, 284, 44]]) {
      p.far(0.34); p.poly(x - w, 340, x, y, x + w, 340);
      p.far(0.5); p.poly(x, y, x + w, 340, x + w * 0.24, 340);
    }
    p.far(0.3); p.rect(0, 339, 852);
  },
  near(p) {
    p.far(0.5); for (const [x, y, w] of [[560, 318, 50], [600, 306, 34], [806, 310, 60]]) p.rect(x, y, w);
    // A Mamluk mosque of Cairo
    const lime = ['#D2AE7C'], shade = ['#8E6C48'];
    p.own(...lime); p.rect(70, 306, 90); p.merlons(70, 306, 90, 9, 7); p.rect(104, 238, 24); p.poly(100, 240, 98, 232, 134, 232, 132, 240);
    p.rect(107, 200, 18, 36); p.poly(104, 204, 101, 196, 131, 196, 128, 204); for (const x of [109, 115, 121]) p.rect(x, 176, 2.6, 22);
    p.rect(106, 172, 20, 5); p.onion(116, 172, 8, 22, 1.3); p.finial(116, 151, 8); p.hemi(150, 306, 22, 1.05);
    p.own(...shade); p.arches(88, 352, 13, 32, 3, 27);
    p.lamp(0.9); p.arch(115, 352, 8, 22); p.arch(116, 262, 6, 14);
    // Muhammad Ali's mosque on the Citadel
    const pale = ['#D9C4A4'], lead = ['#A8B0B4', 0.95];
    p.own(...pale); p.rect(650, 276, 132, 48); p.pencil(662, 178, 9, [214, 250], 38); p.pencil(770, 178, 9, [214, 250], 38);
    p.own('#A98A62', 0.9); p.poly(590, 348, 606, 322, 826, 322, 852, 344, 852, 420, 590, 420); p.merlons(606, 322, 220, 20, 6);
    p.own(...lead); p.hemi(716, 256, 36, 1.02);
    p.own(...pale); p.rect(680, 255, 72, 22);
    p.own(...lead); p.hemi(676, 278, 19, 0.95); p.hemi(756, 278, 19, 0.95); p.hemi(698, 280, 12, 0.9); p.hemi(734, 280, 12, 0.9); p.finial(716, 220, 12);
    p.lamp(); p.arches(688, 272, 4.4, 10, 7, 9.4); p.arches(664, 316, 9, 20, 6, 21);
    p.ground(); p.palm(222, 376, 84, -6); p.palm(244, 378, 62, 6); p.palm(604, 376, 74, -6);
    p.foot();
  },
};

export const ps = {
  far(p) {
    p.far(0.2, 0.75); p.hills(0, 304, 120, 268, 260, 292, 420, 258, 600, 286, 740, 250, 852, 280);
    p.far(0.36); for (let i = 0; i < 26; i++) p.rect((i * 71) % 852, 292 + ((i * 37) % 26), 16 + (i % 3) * 6);
  },
  near(p) {
    const stone = ['#D8C29C'], dark = ['#8B7352'];
    // Bab al-Silsila's minaret and the Qibli mosque
    p.far(0.55); p.rect(30, 330, 220);
    p.own(...stone); p.rect(64, 222, 24); p.rect(60, 222, 32, 6); p.rect(58, 250, 36, 6); p.rect(68, 204, 16, 20); p.hemi(76, 205, 9, 1.1); p.finial(76, 195, 10);
    p.lamp(); for (const x of [70, 77]) p.arch(x + 2.4, 246, 4.4, 14); p.arch(76, 220, 5, 11);
    p.own(...stone); p.rect(108, 318, 128); p.poly(108, 318, 172, 300, 236, 318);
    p.own('#9AA3A0'); p.hemi(172, 304, 23, 1.1); p.finial(172, 279, 11);
    p.lamp(); p.arches(118, 362, 11, 28, 7, 18);
    // The Dome of the Rock
    const gold = ['#F0B83C', 1.28], blue = ['#2B6FA8', 1.12];
    p.own(...dark); p.poly(592, 362, 604, 350, 836, 350, 852, 362, 852, 420, 592, 420);
    p.own('#EADFC8'); p.poly(622, 352, 622, 300, 648, 293, 792, 293, 818, 300, 818, 352);
    p.own(...blue); p.poly(622, 326, 622, 301, 648, 294, 792, 294, 818, 301, 818, 326);
    p.own('#57A9BC', 1.1); p.rect(648, 294, 144, 5); p.rect(648, 320, 144, 3);
    p.lamp(); p.arches(658, 318, 8, 17, 7, 20.6); for (const x of [635, 805]) p.arch(x, 320, 7, 15);
    p.own(...dark); p.arches(658, 350, 9, 20, 7, 20.6);
    p.lamp(); p.arch(720, 351, 14, 25);
    p.own(...blue); p.rect(675, 268, 90, 26); p.own('#8FC6CE', 1.1); p.rect(675, 268, 90, 3.5); p.lamp(0.9); p.arches(682, 288, 5, 12, 8, 11);
    p.own(...gold); p.onion(720, 269, 49, 66, 1.02); p.finial(720, 204, 13);
    p.own('#FFE08A', 1.35, 0.5); p.g.begin(); p.g.move(686, 266); p.g.curve(676, 240, 692, 220, 712, 209); p.g.curve(698, 226, 692, 246, 700, 266); p.g.close(); p.g.fill();
    p.own(...stone); for (let i = 0; i < 4; i++) p.rect(598 + i * 8, 326, 2.4, 26); p.rect(596, 322, 30, 5);
    p.ground(); for (const [x, y, r] of [[262, 360, 20], [282, 366, 15], [574, 364, 17], [836, 362, 18]]) { p.disc(x, y, r); p.disc(x + r, y + 4, r * 0.7); }   // olive trees
    for (const x of [248, 586]) p.disc(x, 344, 6, 38);
    p.foot();
  },
};

export const tr = {
  far(p) {
    p.far(0.2, 0.7); p.hills(0, 306, 160, 280, 340, 300, 520, 284, 700, 300, 852, 282);
    p.far(0.36); for (let i = 0; i < 40; i++) p.rect((i * 53) % 852, 296 + ((i * 29) % 20), 13);
    p.far(0.42); for (const x of [270, 330]) p.pencil(x, 258, 4, [280], 16); p.hemi(300, 300, 20); p.rect(278, 300, 44);
  },
  near(p) {
    const roof = ['#A8523A'], wall = ['#C9B79E', 0.9];
    // Galata
    for (let i = 0; i < 6; i++) {
      const x = 34 + i * 33, y = 318 + ((i * 17) % 22);
      i % 2 ? p.own(...wall) : p.own('#B89A7C', 0.8); p.rect(x, y, 31);
      p.own(...roof); p.poly(x - 2, y, x + 15, y - 11, x + 33, y);
      p.lamp(0.8); for (const k of [0, 1]) p.rect(x + 7 + k * 11, y + 9, 5, 8);
    }
    p.own(...wall); p.rect(116, 226, 38); p.rect(112, 222, 46, 8); p.rect(119, 204, 32, 18);
    p.own('#5C6470'); p.poly(112, 205, 135, 152, 158, 205); p.rect(134, 142, 2, 12);
    p.lamp(); p.arches(122, 220, 5, 12, 4, 9); p.arch(128, 262, 6, 13); p.arch(142, 262, 6, 13);
    // Sultanahmet
    const lead = ['#8FA3B2'], stone = ['#CFC4B2'];
    p.own(...stone); p.pencil(606, 196, 7.5, [226, 258], 36); p.pencil(826, 206, 7.5, [236, 266], 36);
    p.pencil(644, 168, 8.5, [200, 232, 264], 40); p.pencil(790, 168, 8.5, [200, 232, 264], 40);
    p.rect(640, 310, 154); p.rect(664, 284, 106, 30);
    p.own(...lead); p.hemi(717, 252, 41, 0.98); p.own(...stone); p.rect(676, 251, 82, 12);
    p.own(...lead); for (const [x, y, r, f] of [[688, 284, 27, 0.8], [746, 284, 27, 0.8], [717, 286, 33, 0.82], [656, 311, 15, 1], [778, 311, 15, 1], [690, 312, 12, 1], [717, 312, 12, 1], [744, 312, 12, 1]]) p.hemi(x, y, r, f);
    p.own(...stone); p.rect(664, 283, 106, 5);
    p.lamp(); p.arches(681, 262, 4, 8.5, 9, 9); p.arches(672, 300, 5, 10, 8, 13); p.arches(652, 344, 9, 20, 8, 18.6);
    p.own('#E9BC5A', 1.3); for (const [x, y] of [[717, 211], [644, 128], [790, 128], [606, 160], [826, 170]]) { p.rect(x - 0.8, y - 10, 1.6, 12); p.disc(x, y - 11, 2.2); }
    // The Bosphorus, a ferry and gulls
    p.water(358);
    p.ground(); p.poly(176, 366, 250, 366, 242, 378, 184, 378); p.rect(190, 354, 46, 13); p.rect(208, 342, 6, 12);
    p.lamp(); for (let i = 0; i < 5; i++) p.rect(194 + i * 8, 358, 4, 4);
    p.gulls([196, 190, 1], [222, 206, 0.8], [186, 224, 0.7], [592, 236, 0.8]);
  },
};

export const sa = {
  far(p) {
    p.far(0.24, 0.85);
    p.poly(0, 420, 0, 262, 90, 258, 108, 276, 210, 272, 236, 296, 330, 292, 352, 312, 520, 312, 548, 284, 640, 280, 668, 262, 780, 260, 800, 246, 852, 244, 852, 420);
  },
  near(p) {
    // Quba
    const white = ['#F1ECE0', 1.05];
    p.own(...white); p.rect(52, 318, 192); p.merlons(52, 318, 192, 18, 6);
    for (const x of [66, 226]) {
      p.rect(x - 8, 248, 16); p.rect(x - 11, 246, 22, 5); p.rect(x - 5.5, 222, 11, 25); p.rect(x - 8, 220, 16, 4);
      p.onion(x, 220, 5.5, 15, 1.2); p.finial(x, 206, 8); p.rect(x - 10, 284, 20, 4);
    }
    for (const [x, r] of [[106, 15], [146, 21], [186, 15]]) { p.rect(x - r, 306, 2 * r, 14); p.hemi(x, 307, r, 1.08); p.finial(x, 307 - r * 1.06, 9); }
    p.own('#B9B4A8', 0.9); p.arches(66, 358, 13, 28, 8, 23);
    p.lamp(0.9); p.arches(66, 358, 7, 19, 8, 23); for (const x of [66, 226]) p.arch(x, 270, 5, 13);
    // At-Turaif, Diriyah: Najdi mud brick
    const mud = ['#C99A66'], cut = ['#7C5734', 0.8];
    const tower = (x, y, w, n) => {
      p.own(...mud); p.poly(x + 3, y, x + w - 3, y, x + w + 4, 420, x - 4, 420); p.teeth(x + 3, y, w - 6, n, 10);
      p.own(...cut);
      for (let r = 0; r < 2; r++) for (let i = 0; i < n - 1; i++) {
        const cx = x + 9 + (i * (w - 18)) / Math.max(1, n - 2), cy = y + 16 + r * 14;
        p.poly(cx - 3.6, cy + 6, cx, cy, cx + 3.6, cy + 6);
      }
    };
    tower(772, 292, 70, 7); tower(612, 300, 64, 6); tower(690, 268, 88, 8); tower(664, 218, 34, 4);
    p.lamp(0.9); for (const [x, y] of [[626, 344], [652, 344], [716, 330], [744, 330], [794, 340], [818, 340]]) p.rect(x, y, 7, 11);
    p.own(...cut); p.arch(730, 374, 18, 30);
    p.ground(); for (const [x, h, l] of [[594, 96, -7], [612, 70, 6], [266, 80, 6], [836, 84, 5]]) p.palm(x, 378, h, l);
    p.foot();
  },
};

export const uz = {
  far(p) { p.far(0.2, 0.75); p.hills(0, 300, 140, 262, 300, 290, 460, 254, 620, 284, 760, 256, 852, 284); },
  near(p) {
    const brick = ['#CFA271'], tq = ['#2FB3B5', 1.25], co = ['#2758A8', 1.2], deep = ['#17386F', 0.9];
    // Gur-e-Amir
    p.own(...brick); p.rect(58, 316, 168); p.rect(112, 268, 58, 50);
    for (const x of [72, 212]) {
      p.own(...brick); p.rect(x - 6, 226, 12); p.poly(x - 6, 228, x - 10, 219, x + 10, 219, x + 6, 228);
      p.own(...co); for (let i = 0; i < 6; i++) p.poly(x - 6, 246 + i * 15, x, 240 + i * 15, x + 6, 246 + i * 15, x, 252 + i * 15);
    }
    p.own(...co); p.rect(112, 274, 58, 14);
    p.own(...tq); p.onion(141, 269, 35, 76, 1.16);
    p.own(deep[0], deep[1], 0.75); p.ribs(141, 269, 35, 75, 1.5);
    p.own('#E9BC5A', 1.3); p.finial(141, 194, 10);
    p.own(...deep); p.arch(141, 366, 34, 46); p.lamp(0.8); p.arch(141, 366, 13, 25);
    // The Registan
    for (const x of [624, 834]) {
      p.own(...brick); p.poly(x - 7, 214, x + 7, 214, x + 9, 420, x - 9, 420); p.poly(x - 7, 216, x - 11, 206, x + 11, 206, x + 7, 216);
      p.own(...tq); for (let i = 0; i < 8; i++) p.poly(x - 7, 238 + i * 16, x, 231 + i * 16, x + 7, 238 + i * 16, x, 245 + i * 16);
    }
    p.own(...brick); p.rect(630, 312, 204);
    p.own(...tq); for (const x of [662, 798]) p.onion(x, 297, 19, 44, 1.14);
    p.own(...co); for (const x of [662, 798]) p.rect(x - 16, 296, 32, 17);
    const [x, y, w] = [684, 238, 92];
    p.own(...brick); p.rect(x, y, w);
    p.own(...co); p.rect(x + 4, y + 4, w - 8, 8); p.rect(x + 4, y + 16, 7, 120); p.rect(x + w - 11, y + 16, 7, 120);
    p.own(...tq); for (let i = 0; i < 5; i++) for (const q of [x + 7.5, x + w - 7.5]) p.poly(q - 3.5, y + 30 + i * 18, q, y + 24 + i * 18, q + 3.5, y + 30 + i * 18, q, y + 36 + i * 18);
    p.own(...deep); p.arch(x + w / 2, 372, w - 34, 372 - y - 22); p.lamp(0.8); p.arch(x + w / 2, 372, 18, 38);
    p.own(...deep); for (const q of [648, 668, 792, 812]) p.arch(q, 366, 13, 34);
    p.ground(); for (const q of [250, 606]) p.disc(q, 352, 13, 32);
    p.foot();
  },
};
