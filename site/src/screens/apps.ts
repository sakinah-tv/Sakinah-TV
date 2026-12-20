// All apps (AllAppsActivity): example apps and the live next-prayer chip.
import type { Ctx, Model } from '../lib/ctx';
import { duration, secondsUntil } from '../lib/prayer';
import { prayerNames } from './home';

export type AppIcon = 'tv' | 'film' | 'book' | 'globe' | 'music' | 'bag' | 'play' | 'folder' | 'gear' | 'gamepad' | 'image' | 'sun' | 'news' | 'radio';

/** Example apps, the most used first (as Home). On the TV these are the viewer's own. `builtIn`: can't be removed. */
export const APPS: { ar: string; en: string; icon: AppIcon; builtIn?: boolean }[] = [
  { ar: 'يوتيوب', en: 'YouTube', icon: 'tv' },
  { ar: 'شاهد', en: 'Shahid', icon: 'film' },
  { ar: 'القرآن الكريم', en: 'Quran', icon: 'book' },
  { ar: 'المتصفح', en: 'Browser', icon: 'globe' },
  { ar: 'يوتيوب ميوزك', en: 'YouTube Music', icon: 'music' },
  { ar: 'متجر Play', en: 'Play Store', icon: 'bag', builtIn: true },
  { ar: 'مشغل الوسائط', en: 'Media Player', icon: 'play', builtIn: true },
  { ar: 'مدير الملفات', en: 'File Manager', icon: 'folder', builtIn: true },
  { ar: 'الإعدادات', en: 'Settings', icon: 'gear', builtIn: true },
  { ar: 'الألعاب', en: 'Games', icon: 'gamepad' },
  { ar: 'الصور', en: 'Photos', icon: 'image' },
  { ar: 'الطقس', en: 'Weather', icon: 'sun' },
  { ar: 'الأخبار', en: 'News', icon: 'news' },
  { ar: 'البودكاست', en: 'Podcasts', icon: 'radio' },
];

export function appsModel(c: Ctx): Model {
  const { t, day, now } = c;
  return {
    html: {
      chipLabel: t.chip(prayerNames(c)[day.nextIndex]),
      chipTime: t.d(duration(secondsUntil(day.nextTime, now), false)),
    },
  };
}
