// Iraq, Syria, Tunisia, Algeria, Yemen, Iran, Indonesia, Malaysia. See scenes-1.mjs.

export const iq = {
  far(p) {
    p.far(0.18, 0.7); p.hills(0, 318, 180, 308, 360, 316, 560, 306, 852, 314);
    p.far(0.34); for (let i = 0; i < 22; i++) { const x = (i * 83) % 852; p.disc(x, 312 + ((i * 11) % 10), 9, 5); p.rect(x - 1, 312, 2, 30); }
  },
  near(p) {
    const sand = ['#CDA06A'], dark = ['#8A6236', 0.85];
    // The Malwiya of Samarra: a ramp winding up a cone
    p.own(...dark); p.rect(34, 338, 220); for (let i = 0; i < 11; i++) p.hemi(44 + i * 20, 340, 6, 1.2);
    p.own(...sand); p.rect(82, 344, 104);
    // Each turn climbs half a storey across the side we see, and steps in as it goes round.
    const h = 32;
    for (let i = 0; i < 5; i++) {
      const r = 49 - i * 8, y = 350 - i * h, q = r - 2.6;
      p.own(...sand); p.poly(134 - r, y, 134 + r, y - (i ? h / 2 : 0), 134 + q, y - h * 1.5, 134 - q, y - h);
      p.own(dark[0], dark[1], 0.5); p.poly(134 + r * 0.42, y - (i ? h * 0.36 : 0), 134 + r, y - (i ? h / 2 : 0), 134 + q, y - h * 1.5, 134 + q * 0.42, y - h * 1.36);
      p.own(...dark); p.g.begin(); p.g.move(134 - q, y - h); p.g.line(134 + q, y - h * 1.5); p.g.stroke(2.4);
    }
    p.own(...sand); p.rect(124, 174, 20, 18); p.hemi(134, 175, 10, 0.5); p.lamp(0.9); p.arch(134, 190, 5, 11); p.arch(134, 372, 14, 22);
    // A Baghdad mosque: glazed dome and minarets
    const brick = ['#C98F5C'], tile = ['#2C9AA6', 1.2], blue = ['#23539C', 1.15], sun = ['#F0C255', 1.25];
    for (const x of [642, 796]) {
      p.own(...brick); p.rect(x - 8, 236, 16); p.poly(x - 8, 244, x - 13, 233, x + 13, 233, x + 8, 244); p.rect(x - 13, 228, 26, 5); p.rect(x - 5.5, 204, 11, 26);
      p.own(...tile); p.onion(x, 205, 7, 20, 1.2); for (let i = 0; i < 4; i++) p.rect(x - 8, 254 + i * 28, 16, 7);
      p.own(...sun); p.finial(x, 186, 9); for (let i = 0; i < 4; i++) p.poly(x - 3, 257.5 + i * 28, x, 254.5 + i * 28, x + 3, 257.5 + i * 28, x, 260.5 + i * 28);
    }
    p.own(...brick); p.rect(646, 312, 148); p.merlons(646, 312, 148, 14, 7); p.rect(682, 262, 76, 52);
    p.own(...blue); p.rect(682, 266, 76, 16); p.lamp(0.9); p.arches(690, 300, 6, 14, 7, 10);
    p.own(...tile); p.onion(720, 263, 45, 78, 1.14);
    p.own(...sun); p.g.begin(); for (const q of [-1, 1]) { p.g.move(720 + q * 6, 262); p.g.curve(720 + q * 46, 250, 720 + q * 4, 226, 720 + q * 24, 212); p.g.curve(720 + q * 18, 204, 720 + q * 10, 208, 720 + q * 14, 218); } p.g.stroke(2);
    p.own(...blue); p.g.begin(); for (const q of [-1, 1]) { p.g.move(720 + q * 38, 252); p.g.curve(720 + q * 18, 240, 720 + q * 42, 222, 720 + q * 8, 198); } p.g.stroke(2.2);
    p.own(...sun); p.finial(720, 186, 12);
    p.own(...blue); p.rect(698, 308, 44, 64); p.own(...sun); p.rect(698, 308, 44, 2.6); p.own(...brick); p.arch(720, 372, 30, 52); p.lamp(); p.arch(720, 372, 17, 36); p.arches(662, 360, 9, 24, 2, 18); p.arches(760, 360, 9, 24, 2, 18);
    p.ground(); for (const [x, h, l] of [[232, 96, 8], [252, 70, 6], [52, 64, -5], [598, 88, -7], [834, 72, 5]]) p.palm(x, 378, h, l);
    p.foot();
  },
};

export const sy = {
  far(p) {   // Qasioun, with the city climbing it
    p.far(0.26, 0.85); p.hills(0, 286, 130, 240, 300, 218, 460, 246, 620, 226, 760, 264, 852, 280);
    p.far(0.4); for (let i = 0; i < 46; i++) p.rect((i * 67) % 852, 296 + ((i * 31) % 30), 11 + (i % 3) * 4);
  },
  near(p) {
    const stone = ['#D3B88C'], dark = ['#876A45', 0.85];
    // Aleppo: the citadel on its mound, the gate and its bridge
    p.own('#A88758', 0.95); p.poly(22, 420, 66, 294, 206, 294, 250, 420);
    p.own(...stone); p.rect(62, 270, 148, 28); p.merlons(62, 270, 148, 14, 6); for (const x of [70, 104, 196]) { p.rect(x - 10, 252, 20, 46); p.merlons(x - 10, 252, 20, 3, 6); }
    p.rect(136, 232, 44, 66); p.merlons(136, 232, 44, 5, 7); p.rect(154, 298, 22, 34);
    p.poly(176, 318, 262, 366, 262, 378, 176, 378); p.own(...dark); for (let i = 0; i < 4; i++) p.arch(188 + i * 18, 376, 12, 46 - i * 10);
    p.own(...dark); p.arch(158, 298, 16, 30); p.lamp(); p.arch(158, 298, 8, 18); for (const x of [146, 158, 170]) p.rect(x - 2, 244, 4, 9);
    p.lamp(0.8); for (const x of [70, 104, 196]) p.rect(x - 2, 264, 4, 8);
    // The Umayyad Mosque
    const lead = ['#8E9AA0'], gold = ['#E2B548', 1.25], green = ['#4F8B5A', 1.1];
    p.own(...stone); p.rect(786, 222, 22); p.merlons(786, 222, 22, 4, 5); p.rect(790, 196, 14, 22); p.hemi(797, 197, 8, 1.1); p.finial(797, 188, 6);
    p.rect(604, 196, 20); p.rect(601, 226, 26, 5); p.rect(601, 194, 26, 5); p.rect(608, 164, 12, 32); p.poly(606, 166, 614, 130, 622, 166); p.finial(614, 132, 9);
    p.lamp(0.9); p.arch(797, 250, 6, 16); p.arch(797, 214, 5, 11); p.arch(614, 220, 5, 13); p.arch(614, 188, 4, 12); p.arch(614, 258, 6, 16);
    p.own(...stone); p.rect(618, 318, 196); p.own(...lead); p.poly(612, 318, 628, 304, 804, 304, 820, 318);
    p.own(...stone); p.rect(690, 268, 62); p.own(...lead); p.poly(682, 270, 721, 248, 760, 270);
    p.rect(697, 236, 48, 14); p.hemi(721, 238, 27, 1.12); p.finial(721, 208, 12); p.lamp(0.9); p.arches(703, 248, 4, 9, 5, 9);
    p.own(...green); p.rect(697, 276, 48, 26); p.own(...gold); p.hemi(721, 302, 18, 1.2); for (const x of [701, 741]) p.disc(x, 284, 3.4); p.rect(697, 274, 48, 2.4); p.own(...green); p.hemi(721, 302, 11, 1.1);
    p.own(...dark); p.arches(703, 366, 15, 46, 3, 18); p.lamp(); p.arches(703, 366, 8, 34, 3, 18);
    p.own(...dark); p.arches(630, 366, 13, 32, 4, 17); p.arches(764, 366, 13, 32, 3, 17); p.lamp(0.9); p.arches(630, 366, 6, 22, 4, 17); p.arches(764, 366, 6, 22, 3, 17); p.arches(630, 330, 4, 8, 4, 17); p.arches(764, 330, 4, 8, 3, 17);
    p.ground(); for (const x of [586, 838]) p.disc(x, 340, 7, 42); p.disc(48, 366, 17); p.disc(68, 370, 12);
    p.foot();
  },
};

export const tn = {
  far(p) {   // Bou Kornine's two horns across the gulf
    p.far(0.24, 0.8); p.hills(0, 316, 150, 306, 300, 300, 372, 262, 416, 276, 456, 250, 520, 298, 640, 308, 852, 312);
    p.sky(1, 0.45, 0.9); p.rect(0, 322, 852);
    p.light(0.25); for (let i = 0; i < 18; i++) { const x = 250 + ((i * 61) % 340); p.rect(x, 328 + ((i * 7) % 26), 22, 1.4); }
  },
  near(p) {
    const stone = ['#D8B583'], dark = ['#8C6A42', 0.85], white = ['#F3F0E8', 1.08], blue = ['#2C7CC0', 1.25];
    // Kairouan: the three storeys of the oldest minaret
    p.own(...stone); p.poly(106, 246, 164, 246, 168, 420, 102, 420); p.merlons(104, 246, 62, 7, 8); p.rect(114, 212, 42, 30); p.merlons(112, 212, 46, 6, 7); p.rect(122, 186, 26, 22); p.merlons(121, 186, 28, 4, 5); p.hemi(135, 183, 12, 1.15); p.finial(135, 170, 9);
    p.own(...dark); for (const y of [272, 300, 326]) p.arch(135, y, 9, 15); p.arches(122, 238, 8, 18, 3, 13);
    p.lamp(0.9); p.arch(135, 206, 9, 16); p.arch(135, 272, 5, 10);
    p.own('#C7A06C', 0.9); p.rect(32, 320, 74); p.rect(164, 320, 82); p.merlons(32, 320, 72, 8, 7); p.merlons(166, 320, 80, 9, 7);
    p.own(...stone); p.rect(190, 300, 34, 22); p.hemi(207, 301, 17, 1.05); p.finial(207, 284, 8); p.own(...dark); for (const q of [-9, -3, 3, 9]) { p.g.begin(); p.g.move(207 + q, 300); p.g.quad(207 + q, 290, 207, 283); p.g.stroke(1.2); }
    p.own(...dark); p.arches(44, 364, 13, 30, 4, 17); p.arches(180, 364, 13, 30, 4, 17); p.lamp(0.9); p.arches(44, 364, 6, 20, 4, 17); p.arches(180, 364, 6, 20, 4, 17);
    // Sidi Bou Said: white and blue above the sea
    p.own('#5F7A4E', 0.7); p.poly(560, 420, 600, 366, 700, 340, 852, 322, 852, 420);
    const house = (x, y, w, h) => { p.own(...white); p.rect(x, y, w, h); p.rect(x - 2, y - 3, w + 4, 4); p.own('#B9C4CC', 0.95, 0.7); p.rect(x + w - 6, y, 6, h); };
    house(772, 236, 60, 140); house(700, 262, 70, 112); house(632, 304, 66, 72); house(746, 300, 62, 76); house(600, 338, 44, 44); house(672, 326, 60, 52);
    p.own(...white); p.rect(728, 204, 18, 60); p.rect(725, 202, 24, 4); p.rect(732, 186, 10, 18); p.hemi(737, 187, 6, 1.2); p.finial(737, 180, 7); p.hemi(796, 237, 21, 1.02); p.finial(796, 216, 8);
    p.own(...blue); for (const [x, y] of [[784, 262], [806, 262], [712, 276], [752, 276], [644, 318], [676, 314], [756, 314], [786, 314], [612, 350]]) { p.rect(x - 4, y, 9, 12); p.rect(x - 6, y + 12, 13, 2); }
    p.arch(702, 372, 20, 34); p.arch(778, 372, 17, 30); p.arch(628, 374, 12, 22); p.arch(737, 226, 6, 13);
    p.lamp(0.95); for (const [x, y] of [[785, 265], [713, 279], [677, 317], [787, 317]]) p.rect(x - 2.5, y, 5, 7);
    p.own('#D4468A', 1.1); for (const [x, y, r] of [[660, 340, 8], [668, 350, 7], [652, 350, 6], [818, 350, 9], [826, 360, 8], [808, 362, 6]]) p.disc(x, y, r);
    p.gulls([598, 206, 1], [622, 222, 0.8], [226, 226, 0.8]);
    p.ground(); p.palm(228, 378, 74, 6); p.palm(50, 378, 58, -4);
    p.foot();
  },
};

export const dz = {
  far(p) {   // Algiers on its hills
    p.far(0.22, 0.8); p.hills(0, 300, 140, 262, 300, 286, 470, 262, 640, 290, 852, 276);
    p.far(0.36); for (let i = 0; i < 52; i++) p.rect((i * 59) % 852, 294 + ((i * 23) % 32), 9 + (i % 4) * 3);
  },
  near(p) {
    // Ghardaïa: the houses of the M'zab climb to the minaret
    const tones = [['#D9A66C'], ['#E8D3AE'], ['#C98C54', 0.95], ['#8FB4C4', 0.95], ['#EFE3CC']];
    const rows = [[300, 92, 4], [322, 66, 6], [345, 40, 8]];
    p.own(...tones[0]); p.poly(124, 168, 148, 168, 157, 420, 115, 420);
    for (const x of [124, 148]) p.poly(x - 4, 170, x, 152, x + 4, 170); p.poly(131, 168, 136, 156, 141, 168);
    p.own('#8E6236', 0.85); for (const y of [196, 226, 256]) p.rect(133, y, 6, 12); p.lamp(0.9); p.rect(133, 196, 6, 12);
    rows.forEach(([y, x0, n], r) => { for (let i = 0; i < n; i++) {
      const w = 24, x = x0 + i * w, h = ((i * 13 + r * 7) % 4) * 4;
      p.own(...tones[(i * 2 + r) % 5]); p.rect(x, y - h, w + 0.6); p.own('#7A5330', 0.8, 0.6); p.rect(x + w - 2, y - h, 2.4, 40);
      i % 3 === 1 ? p.lamp(0.95) : p.own('#6D4A2C', 0.85); p.rect(x + 8, y - h + 8, 5, 7);
    } });
    p.own('#6D4A2C', 0.85); for (let i = 0; i < 5; i++) p.arch(58 + i * 38, 372, 15, 17);
    // Djamaa el Djazaïr
    const white = ['#EFE8DA', 1.05], warm = ['#CDBB98'], glass = ['#6FA3B8', 1.05];
    p.own(...white); p.rect(622, 136, 30); p.rect(618, 350, 38);
    p.own(...glass); p.rect(625, 118, 24, 46); p.own(...white); p.rect(622, 160, 30, 4); p.rect(625, 136, 24, 2.4);
    for (let i = 0; i < 4; i++) p.rect(625 + i * 7.4, 118, 1.8, 46);
    p.own(...warm); for (let i = 0; i < 5; i++) { p.rect(622, 198 + i * 32, 30, 3); for (let k = 0; k < 3; k++) for (let j = 0; j < 3; j++) { const x = 628 + j * 9, y = 173 + i * 32 + k * 8; p.poly(x - 2.8, y, x, y - 3.4, x + 2.8, y, x, y + 3.4); } }
    p.lamp(0.85); p.rect(627, 144, 20, 14);
    p.own(...white); p.rect(666, 300, 150); p.own(...warm); p.rect(666, 300, 150, 4); p.own(...white); p.rect(706, 262, 70, 40); p.rect(702, 260, 78, 4); p.hemi(741, 261, 35, 1.05); p.own('#E6C172', 1.2); p.finial(741, 225, 13);
    p.own(...warm); for (const q of [-0.7, -0.36, 0, 0.36, 0.7]) { p.g.begin(); p.g.move(741 + 35 * q, 260); p.g.quad(741 + 34 * q, 238, 741, 224); p.g.stroke(1.2); }
    p.lamp(0.9); p.arches(714, 292, 6, 20, 6, 10.8); p.own(...warm); p.arches(680, 366, 12, 46, 8, 17.4); p.lamp(0.95); p.arches(680, 366, 6, 34, 8, 17.4);
    p.own(...white); p.rect(660, 344, 160); p.own(...warm); for (let i = 0; i < 10; i++) p.rect(664 + i * 15, 350, 7, 24);
    p.ground(); for (const [x, h, l] of [[246, 84, 7], [38, 66, -5], [596, 78, -6], [836, 66, 4]]) p.palm(x, 378, h, l);
    p.foot();
  },
};

export const ye = {
  far(p) {   // Nuqum and its ridges
    p.far(0.28, 0.9); p.peaks(0, 270, 60, 244, 110, 258, 180, 216, 260, 250, 330, 232, 420, 268, 500, 226, 560, 240, 640, 206, 720, 244, 800, 222, 852, 248);
    p.far(0.42, 0.9); p.hills(0, 318, 160, 300, 360, 318, 560, 302, 852, 314);
  },
  near(p) {
    const rock = ['#A5653C', 0.85], brick = ['#B8794A', 0.95], white = ['#F1E7D2', 1.05];
    /** A tower house: floors marked in gypsum, coloured half moons over the windows. */
    const house = (x, y, w, floors, tone) => {
      p.own(tone, 0.95); p.rect(x, y, w); const f = (372 - y) / floors;
      p.own(...white); p.merlons(x, y, w, Math.round(w / 7), 5);
      for (let i = 0; i < floors; i++) {
        const top = y + i * f, n = Math.max(2, Math.round(w / 15));
        p.own(...white); p.g.begin(); for (let k = 0, m = Math.round(w / 4); k <= m; k++) p.g.line(x + (k * w) / m, top + 3 + (k % 2) * 3); p.g.stroke(1.3);
        for (let k = 0; k < n; k++) {
          const cx = x + ((k + 0.5) * w) / n, by = top + f * 0.86;
          p.own(...white); p.arch(cx, by, 9.4, f * 0.62);
          (i * 3 + k * 5 + Math.round(x)) % 4 ? p.lamp(0.95) : p.own('#5A3820', 0.8); p.rect(cx - 2.6, by - f * 0.3, 5.2, f * 0.28);
          p.own(['#D8573C', '#3D8FC4', '#E5B03C', '#3F9A6C'][(i + k * 3 + Math.round(x)) % 4], 1.3); p.hemi(cx, by - f * 0.33, 2.9, 1.1);
        }
      }
    };
    // Dar al-Hajar, the palace on its rock
    p.own(...rock); p.poly(58, 420, 76, 318, 94, 306, 102, 284, 176, 280, 190, 302, 206, 316, 226, 420); p.own('#7E4628', 0.8); p.poly(150, 420, 164, 282, 176, 280, 190, 302, 206, 316, 226, 420); p.poly(88, 420, 92, 330, 100, 330, 98, 420);
    p.own('#C08A58'); p.rect(112, 190, 48, 94); p.rect(98, 226, 66, 58); p.rect(162, 246, 20, 38);
    p.own(...white); p.merlons(112, 190, 48, 7, 6); p.merlons(98, 226, 14, 2, 5); p.merlons(162, 246, 20, 3, 5);
    for (const [x, y, n] of [[120, 198, 4], [106, 232, 5], [106, 258, 6]]) for (let i = 0; i < n; i++) { p.own(...white); p.arch(x + i * 12.5, y + 18, 8.4, 16); i % 2 ? p.lamp(0.95) : p.own('#5A3820', 0.8); p.rect(x + i * 12.5 - 2.2, y + 8, 4.4, 8); }
    p.own(...white); for (const [x, y, w] of [[112, 222, 48], [98, 252, 66]]) p.rect(x, y, w, 1.8);
    p.ground(0.1); p.rect(30, 356, 220); for (const [x, y, r] of [[46, 356, 14], [70, 362, 11], [232, 358, 15], [252, 364, 12]]) p.disc(x, y, r);
    // Old Sanaa
    house(604, 268, 42, 4, '#A8683E'); house(800, 258, 44, 4, '#A8683E'); house(752, 232, 46, 5, '#B8794A'); house(648, 236, 44, 5, '#C08654');
    p.own(...white); p.rect(724, 196, 15); p.rect(720, 228, 23, 5); p.rect(720, 194, 23, 5); p.rect(727, 176, 9, 20); p.hemi(731.5, 178, 7.5, 1.3); p.finial(731.5, 168, 8);
    p.own(...brick); for (let i = 0; i < 4; i++) for (let k = 0; k < 2; k++) { const x = 728 + k * 7.5, y = 208 + i * 9 + (i > 1 ? 10 : 0); p.poly(x - 2.4, y, x, y - 3, x + 2.4, y, x, y + 3); }
    house(690, 284, 58, 3, '#B8794A'); house(776, 300, 40, 3, '#C08654'); house(624, 312, 44, 2, '#B8794A');
    p.ground(); p.palm(590, 378, 62, -5); p.palm(838, 378, 60, 5);
    p.foot();
  },
};

export const ir = {
  far(p) {   // the bare hills south of Isfahan
    p.far(0.24, 0.85); p.peaks(0, 296, 90, 268, 170, 284, 270, 240, 340, 262, 420, 224, 500, 258, 590, 236, 680, 270, 770, 248, 852, 274);
  },
  near(p) {
    const brick = ['#D3AC78'], tq = ['#2BAFB0', 1.25], co = ['#2459A6', 1.2], deep = ['#163A70', 0.95], cream = ['#E3C795', 1.1];
    // The arcades of Naqsh-e Jahan
    const arcade = (x, w) => { p.own(...brick); p.rect(x, 318, w); p.own(...co); p.rect(x, 318, w, 3); p.own('#9A7444', 0.85); const n = Math.round(w / 15), q = w / n; for (const y of [342, 368]) p.arches(x + q / 2, y, q * 0.68, 19, n, q); p.lamp(0.85); for (let i = 0; i < n; i++) if (i % 3 !== 1) p.arch(x + q * (i + 0.5), 342, q * 0.34, 12); };
    arcade(26, 228); arcade(586, 250);
    // Sheikh Lotfollah
    p.own(...co); p.rect(98, 278, 66, 14); p.own(...brick); p.rect(98, 290, 66, 30);
    p.own(...cream); p.onion(131, 279, 36, 62, 1.1);
    p.own(...tq); for (const q of [-1, 1]) { p.g.begin(); p.g.move(131, 276); p.g.curve(131 + q * 40, 262, 131 + q * 6, 248, 131 + q * 18, 234); p.g.stroke(2); p.g.begin(); p.g.move(131 + q * 30, 268); p.g.curve(131 + q * 14, 256, 131 + q * 30, 244, 131, 226); p.g.stroke(1.5); }
    p.own('#E9BC5A', 1.3); p.finial(131, 218, 10); p.lamp(0.85); p.arches(106, 312, 5, 12, 6, 10);
    p.own(...co); p.rect(112, 312, 38, 60); p.own(...tq); p.rect(114, 314, 34, 4); p.own(...deep); p.arch(131, 372, 26, 48); p.lamp(0.9); p.arch(131, 372, 10, 24);
    // The Shah Mosque
    const tower = (x, y) => { p.own(...tq); p.rect(x - 6, y, 12); p.own(...co); for (let i = 0; y + 12 + i * 15 < 330; i++) p.poly(x - 6, y + 19 + i * 15, x, y + 12 + i * 15, x + 6, y + 19 + i * 15, x, y + 26 + i * 15); p.own(...cream); p.poly(x - 6, y + 4, x - 10, y - 6, x + 10, y - 6, x + 6, y + 4); p.rect(x - 8, y - 22, 2, 18); p.rect(x + 6, y - 22, 2, 18); p.rect(x - 1, y - 22, 2, 18); p.rect(x - 10, y - 25, 20, 4); p.own(...tq); p.onion(x, y - 25, 7, 16, 1.1); };
    tower(708, 216); tower(794, 216);
    p.own(...brick); p.rect(711, 262, 80, 60); p.own(...co); p.rect(711, 266, 80, 18); p.lamp(0.85); p.arches(719, 310, 6, 16, 7, 10.8);
    p.own(...tq); p.onion(751, 264, 46, 80, 1.15);
    p.own(deep[0], 1, 0.7); p.ribs(751, 264, 46, 79, 1.5, [-0.8, -0.28, 0.28, 0.8]); p.own('#F0DDA8', 1.2, 0.9); for (const q of [-1, 1]) { p.g.begin(); p.g.move(751, 258); p.g.curve(751 + q * 52, 242, 751 + q * 6, 224, 751 + q * 22, 207); p.g.stroke(1.7); }
    p.own('#E9BC5A', 1.3); p.finial(751, 185, 9);
    for (const x of [614, 682]) tower(x, 250);
    p.own(...brick); p.rect(620, 268, 56); p.own(...co); p.rect(623, 271, 50, 101); p.own(...tq); p.rect(623, 271, 50, 5); p.rect(623, 276, 5, 96); p.rect(668, 276, 5, 96); p.own(...deep); p.arch(648, 372, 36, 88); p.own(...cream); for (let r = 0; r < 3; r++) for (let i = 0; i <= r + 1; i++) p.disc(648 + (i - (r + 1) / 2) * 7, 300 + r * 6, 2.2); p.lamp(0.95); p.arch(648, 372, 14, 34);
    p.foot(368); p.sky(1, 0.5, 0.9); p.poly(250, 378, 602, 378, 660, 420, 190, 420); p.light(0.22); for (let i = 0; i < 14; i++) p.rect(262 + ((i * 47) % 320), 383 + ((i * 11) % 22), 24, 1.4);
    p.ground(); p.disc(262, 350, 10, 30); p.disc(584, 348, 11, 32); p.disc(836, 352, 10, 30); p.disc(38, 352, 10, 30);
  },
};

export const id = {
  far(p) {   // two volcanoes over the rice terraces
    p.far(0.2, 0.75); p.g.begin(); p.g.move(120, 420); p.g.quad(268, 318, 330, 218); p.g.line(352, 214); p.g.line(368, 222); p.g.quad(430, 316, 600, 420); p.g.close(); p.g.fill();
    p.far(0.3, 0.8); p.g.begin(); p.g.move(400, 420); p.g.quad(560, 330, 622, 240); p.g.line(640, 236); p.g.line(654, 244); p.g.quad(710, 330, 852, 388); p.g.line(852, 420); p.g.close(); p.g.fill();
    p.light(0.28); p.g.begin(); p.g.move(350, 212); p.g.curve(362, 196, 344, 188, 372, 176); p.g.curve(392, 168, 384, 158, 414, 154); p.g.stroke(5);
    p.own('#5E9A52', 0.8, 0.85); p.hills(0, 340, 200, 326, 420, 344, 640, 328, 852, 338); p.snow(0.4, 0.28); for (let i = 0; i < 4; i++) { p.g.begin(); p.g.move(0, 350 + i * 9); p.g.quad(220, 334 + i * 10, 430, 352 + i * 8); p.g.quad(640, 338 + i * 10, 852, 348 + i * 8); p.g.stroke(1.6); }
  },
  near(p) {
    // Demak: the three roofs of old Javanese mosques
    const tile = ['#9C4A33', 0.95], wood = ['#6A4128', 0.85];
    for (const [y, w, t, h] of [[322, 92, 46, 40], [280, 62, 30, 34], [244, 40, 5, 42]]) {
      p.own(...wood); p.rect(140 - t * 0.9, y, t * 1.8, 12);
      p.own(...tile); p.poly(140 - w, y, 140 - t, y - h, 140 + t, y - h, 140 + w, y); p.own('#6E3022', 0.9); p.rect(140 - w, y - 1, w * 2, 3);
      for (let i = 1; i < 4; i++) { const u = i / 4; p.rect(140 - w + (w - t) * u, y - h * u, 2 * (w - (w - t) * u), 1.2); }
    }
    p.own('#E9BC5A', 1.25); p.rect(139, 188, 2, 16); p.disc(140, 196, 3.4); p.disc(140, 188, 2.2);
    p.own('#EFE6D2'); p.rect(72, 334, 136); p.own(...wood); for (let i = 0; i < 8; i++) p.rect(54 + i * 24, 322, 4.5, 52); p.lamp(0.95); for (const x of [92, 116, 164, 188]) p.rect(x - 5, 342, 10, 26); p.own(...wood); p.arch(140, 374, 18, 36); p.lamp(0.9); p.arch(140, 374, 8, 26);
    // Baiturrahman, Banda Aceh
    const white = ['#F2EEE4', 1.08], black = ['#20222C', 0.9], shade = ['#B7B8BC', 0.95];
    for (const x of [612, 806]) { p.own(...white); p.rect(x - 8, 244, 16); p.rect(x - 12, 272, 24, 5); p.rect(x - 12, 240, 24, 5); p.rect(x - 5, 222, 10, 20); p.own(...black); p.onion(x, 223, 8.5, 25, 1.25); p.own('#E9BC5A', 1.25); p.finial(x, 199, 6); p.lamp(0.9); p.arch(x, 268, 5, 15); p.arch(x, 298, 5, 15); }
    p.own(...white); p.rect(630, 318, 168); p.rect(690, 290, 62); p.rect(696, 262, 50, 30); for (const x of [656, 786]) p.rect(x - 16, 292, 32, 28);
    p.own(...black); p.onion(721, 263, 33, 66, 1.18); for (const x of [656, 786]) p.onion(x, 293, 21, 42, 1.18); for (const x of [694, 748]) p.onion(x, 292, 9, 20, 1.15);
    p.own('#E9BC5A', 1.25); p.finial(721, 198, 12); for (const x of [656, 786]) p.finial(x, 252, 9);
    p.snow(0.5, 0.35); p.g.begin(); p.g.move(702, 256); p.g.curve(694, 238, 704, 222, 716, 210); p.g.stroke(2.4);
    p.own(...shade); p.poly(690, 322, 721, 296, 752, 322); p.arches(642, 366, 13, 36, 3, 18); p.arches(764, 366, 13, 36, 3, 18); p.arches(702, 366, 15, 42, 3, 19);
    p.lamp(0.95); p.arches(642, 366, 7, 26, 3, 18); p.arches(764, 366, 7, 26, 3, 18); p.arches(702, 366, 9, 32, 3, 19); p.arches(704, 284, 5, 14, 4, 11.4); for (const x of [656, 786]) p.arches(x - 8, 312, 5, 13, 3, 8);
    p.ground(); p.palm(228, 378, 104, 12); p.palm(250, 378, 78, 8); p.palm(46, 378, 82, -8); p.palm(594, 378, 84, -8); p.palm(838, 378, 66, 4);
    p.foot();
  },
};

export const my = {
  far(p) {   // rain-forest hills
    p.far(0.18, 0.75); p.hills(0, 300, 120, 268, 260, 290, 400, 256, 560, 284, 700, 258, 852, 288);
    p.own('#3E7A52', 0.75, 0.8); p.hills(0, 330, 150, 312, 320, 328, 500, 310, 680, 326, 852, 316);
    p.far(0.4); for (const [x, y, w] of [[40, 286, 22], [66, 262, 16], [196, 276, 20], [220, 250, 15], [240, 292, 24]]) p.rect(x, y, w);
  },
  near(p) {
    // The Petronas Towers, on a plan of two crossed squares
    const steel = ['#BFD0DA', 1.05], dim = ['#6F8798', 0.95];
    for (const x of [108, 164]) {
      const tiers = [[372, 14.5, 252], [252, 13, 212], [212, 11, 184], [184, 8.6, 164], [164, 6, 150], [150, 3.4, 140]];
      for (const [y, r, t] of tiers) { p.own(...steel); p.poly(x - r, y, x - r + 0.8, t, x + r - 0.8, t, x + r, y); p.own(...dim); p.rect(x + r * 0.3, t, r * 0.62, y - t); p.rect(x - r, t, r * 2, 1.6); }
      p.own(...steel); p.rect(x - 0.9, 112, 1.8, 30); p.disc(x, 124, 2.4);
      p.lamp(0.85); for (let y = 220; y < 360; y += 8) for (const q of [-0.62, -0.1]) if ((y / 8 + (q < -0.3 ? 1 : 0) + x) % 4 !== 1) p.rect(x + 13 * q, y, 5, 3.4); for (const y of [174, 192, 202]) p.rect(x - 5, y, 6, 3);
    }
    p.own(...steel); p.rect(120, 268, 32, 7); p.rect(120, 279, 32, 2); p.g.begin(); p.g.move(136, 276); p.g.line(121, 306); p.g.move(136, 276); p.g.line(151, 306); p.g.stroke(2.4);
    p.own(...dim); for (const [x, y, w] of [[42, 324, 30], [74, 308, 18], [182, 316, 26], [210, 332, 34]]) p.rect(x, y, w); p.lamp(0.7); for (const [x, y] of [[48, 332], [60, 340], [78, 318], [188, 326], [198, 338], [216, 342], [232, 350]]) p.rect(x, y, 5, 4);
    // The Putra Mosque by its lake
    const rose = ['#D98C86', 1.15], deep = ['#A9584F', 1.05], sand = ['#E2B79C', 1.02];
    p.own(...sand); p.rect(603, 200, 18); p.rect(598, 232, 28, 5); p.rect(598, 198, 28, 5); p.rect(606, 166, 12, 34); p.rect(602, 164, 20, 4); p.own(...rose); p.poly(604, 165, 612, 130, 620, 165); p.own('#E9BC5A', 1.25); p.finial(612, 132, 9); p.lamp(0.9); p.arch(612, 226, 6, 16); p.arch(612, 192, 5, 14); p.arch(612, 264, 6, 18); p.arch(612, 300, 6, 18);
    p.own(...sand); p.rect(650, 316, 166); p.rect(688, 280, 88, 38);
    p.own(...rose); p.onion(732, 282, 47, 74, 1.06); p.own(...deep); for (let r = 0; r < 4; r++) for (let i = 0; i < 7 - r; i++) { const x = 732 + (i - (6 - r) / 2) * (12.4 - r), y = 272 - r * 14; p.poly(x - 4, y, x, y - 5.4, x + 4, y, x, y + 5.4); } p.own('#E9BC5A', 1.25); p.finial(732, 209, 12);
    for (const x of [668, 796]) { p.own(...sand); p.rect(x - 13, 300, 26, 18); p.own(...rose); p.onion(x, 301, 15, 25, 1.08); p.own('#E9BC5A', 1.25); p.finial(x, 277, 7); }
    p.own(...deep); p.rect(688, 283, 88, 4); p.lamp(0.9); p.arches(696, 310, 7, 18, 7, 12); p.own(...deep); p.arches(662, 360, 13, 34, 3, 17); p.arches(772, 360, 13, 34, 3, 17); p.arch(732, 360, 34, 46); p.lamp(0.95); p.arches(662, 360, 7, 24, 3, 17); p.arches(772, 360, 7, 24, 3, 17); p.arch(732, 360, 18, 34);
    p.ground(); p.rect(0, 356, 590); for (const [x, y, r] of [[44, 354, 14], [66, 358, 11], [206, 354, 15], [228, 358, 12], [248, 362, 10], [586, 354, 13], [634, 358, 9]]) p.disc(x, y, r); p.rect(590, 360, 262);
    p.water(366);
    p.own(rose[0], 1, 0.35); p.g.begin(); p.g.move(692, 368); p.g.quad(732, 420, 772, 368); p.g.close(); p.g.fill();
  },
};
