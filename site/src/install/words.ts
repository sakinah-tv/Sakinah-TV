// What the install page says, in both languages.
import brand from '../data/brand.json';

/** The short code for the TV's Downloader app (aftv.news/1952786). It leads to LINKS.tv; empty shows that address instead. */
export const CODE = '1952786';

const repo = `https://github.com/${brand.REPO}`;
export const LINKS = {
  repo,
  phone: `${repo}/releases/latest/download/sakinah-tv-phone.apk`,
  tv: `${repo}/releases/latest/download/sakinah-tv.apk`,
  issues: `${repo}/issues`,
  origin: brand.ORIGIN,
  coffee: (brand as Record<string, string>).COFFEE ?? '',
};

export type Lang = 'ar' | 'en';
type Shot = { file: string; title: string; text: string };

export const WORDS = {
  ar: {
    name: brand.NAME_AR, other: 'English',
    title: 'سكينة تي في: شاشة رئيسية لتلفازك حول يوم الصلاة',
    description: 'شاشة رئيسية مجانية لتلفاز أندرويد: مواقيت الصلاة والأذان في وقته والقبلة والقرآن وأذكار الصباح والمساء، بلا إعلانات ولا حساب.',
    lead: 'شاشة رئيسية هادئة لتلفاز أندرويد، يدور يومها حول الصلاة. مجانية، بلا إعلانات ولا حساب.',
    install: 'ثبّته على تلفازك', share: 'شارك الصفحة', copied: 'نُسخ الرابط',
    compatibility: {
      works: 'يعمل على', or: 'أو', version: 'أندرويد 8 أو أحدث', more: 'الأجهزة المجرّبة',
      rows: [
        ['جرّبنا سكينة تي في على', 'تلفاز TCL Smart TV Pro بنظام Google TV وإصدار أندرويد 12.'],
        ['جُرّب أفنون على', 'تلفاز Xiaomi Mi TV وتلفاز Super General. لم نجرّب سكينة تي في عليهما بعد.'],
        ['أنظمة غير مدعومة', 'نظام Tizen على تلفزيونات سامسونج ونظام webOS على تلفزيونات LG.'],
      ],
    },
    hours: 'الشاشة مع ساعات اليوم',
    hour: ['الفجر', 'الظهر', 'المغرب', 'الليل الخافت'],
    installTitle: 'التثبيت',
    installNote: 'سكينة تي في تطبيق مستقل وغير متاح على Google Play. جرّبناه على تلفاز TCL بنظام Google TV وأندرويد 12؛ وقد يختلف عمله على الأجهزة الأخرى. ويمكنك العودة إلى الشاشة الرئيسية السابقة في أي وقت.',
    phone: {
      tag: 'الأسهل', title: 'من هاتفك', need: 'هاتف أندرويد على شبكة الواي فاي نفسها، ونحو عشر دقائق.',
      steps: ['نزّل تطبيق الهاتف وافتحه. سيسألك أندرويد عن السماح بالتثبيت من هذا المصدر، فاسمح به.',
        'يرشدك التطبيق إلى أربع خطوات بجهاز تحكم التلفاز.',
        'اختر تلفازك. يُنزّل التطبيق سكينة تي في ويرسله ويضبطه، ثم تختار مدينتك.'],
      button: 'نزّل تطبيق الهاتف', scan: 'تتصفح من حاسوب؟ امسح الرمز بهاتفك.',
    },
    tv: {
      tag: 'بلا هاتف أندرويد', title: 'من التلفاز نفسه', need: 'تطبيق Downloader المجاني من متجر التلفاز.',
      steps: ['ثبّت Downloader من متجر التطبيقات على التلفاز وافتحه.',
        'اكتب فيه هذا الرمز:', 'اكتب فيه هذا العنوان:',
        'اسمح له بتثبيت التطبيقات حين يسألك التلفاز، ثم ثبّت وافتح سكينة تي في واتبع خطوات الترحيب الثلاث.'],
      note: 'بعض أجهزة Google TV تُبقي شاشتها الرئيسية مهما اخترت. تطبيق الهاتف يغيّرها، وكذلك اسم الواي فاي ومؤقت النوم وأزرار بعض أجهزة التحكم.',
      button: 'ملف التلفاز (APK)',
    },
    support: {
      title: 'دعم المشروع',
      text: 'سكينة تي في مجاني وبلا إعلانات. إن نفع أهل بيتك، يمكنك شكر من يطوّره ودعم استمراره.',
    },
    seeTitle: 'ما الذي ستراه',
    shots: [
      { file: 'prayer-day', title: 'مواقيت اليوم والقبلة', text: 'ست مواقيت تُحسب على التلفاز دون إنترنت، وصوت لكل صلاة على حدة، والقبلة من مكان جلوسك.' },
      { file: 'call', title: 'الأذان في وقته', text: 'تظهر الشاشة فوق ما تشاهده ويُرفع الأذان. وإن كان التلفاز صامتًا بقي صامتًا، إلا إن اخترت غير ذلك.' },
      { file: 'adhkar', title: 'أذكار الصباح والمساء', text: 'ذكر واحد في كل صفحة مع مصدره وعدد مرات قراءته.' },
      { file: 'quran', title: 'القرآن والإذاعة', text: 'السور كلها بأصوات اثني عشر قارئًا، وتلاوة متواصلة، وإذاعات القرآن، ولو كانت الشاشة مطفأة.' },
      { file: 'ramadan', title: 'رمضان والعيدان', text: 'تتزيّن الشاشة وتعدّ للإفطار والسحور. ويمكن إيقاف المناسبات من الإعدادات.' },
      { file: 'screensaver', title: 'بلد كل يوم', text: 'أربعة عشر معلمًا من بلاد المسلمين، من مراكش إلى آتشيه، خلف النافذة وفي شاشة التوقف.' },
    ] as Shot[],
    askTitle: 'قبل أن تبدأ',
    asks: [
      ['على أي تلفاز يعمل؟', 'يعمل على أجهزة Android TV وGoogle TV بإصدار أندرويد 8 أو أحدث. يعتمد التوافق على نظام التلفاز. لا يعمل على نظام Tizen من سامسونج ولا على نظام webOS من LG.'],
      ['هل يمكن الرجوع إلى الشاشة القديمة؟', 'نعم، فلا يُحذف شيء من التلفاز. اختر الشاشة السابقة من إعدادات التلفاز. وإن ثبّته من الهاتف فافتح تطبيق الهاتف مرة أخرى، وفي خطوة التنظيف اختر «أعد تشغيلها».'],
      ['كيف تصل التحديثات؟', 'يبحث التلفاز عن إصدار جديد مرة في الأسبوع ويسألك قبل تثبيته. ويمكنك إيقاف ذلك.'],
      ['ماذا يعرف عني؟', 'لا حساب ولا إحصاءات. يتصل بالإنترنت للطقس (بإحداثيات المدينة التي اخترتها فقط) وللقرآن والإذاعة حين تشغّلها وللتحديثات، لا غير.'],
      ['رفض أندرويد تثبيت تطبيق الهاتف؟', 'التطبيق ليس على متجر Google Play. في البرازيل وإندونيسيا وسنغافورة وتايلاند قد يمنع أندرويد تطبيقات المطوّرين الذين لم يوثّقهم. استخدم هاتفًا آخر، أو اتبع طريقة الحاسوب في صفحة الكود.'],
      ['عندي أفنون على التلفاز', 'أبقِ أحدهما فقط، وإلا سمعت الأذان مرتين. تطبيق الهاتف يعرض عليك إيقاف أفنون.'],
    ],
    foot: 'مجاني ومفتوح المصدر (MIT).', origin: 'مبني على مشروع أفنون', code: 'الكود والمساعدة', coffee: 'ادعمنا بفنجان قهوة',
    demo: 'الصور من التطبيق نفسه، والتطبيقات والطقس فيها للمثال.',
  },
  en: {
    name: brand.NAME, other: 'العربية',
    title: 'Sakinah TV: a home screen for your TV, built around the prayer day',
    description: 'A free home screen for Android TV: prayer times, the adhan on time, Qibla, the Quran, and the morning and evening adhkar. No ads, no account.',
    lead: 'A quiet home screen for Android TV whose day turns around prayer. Free, with no ads and no account.',
    install: 'Put it on your TV', share: 'Share this page', copied: 'Link copied',
    compatibility: {
      works: 'Works with', or: 'or', version: 'Android 8 or later', more: 'Tested TVs',
      rows: [
        ['Tested with Sakinah TV', 'TCL Smart TV Pro running Google TV on Android 12.'],
        ['Tested with Afnon', 'Xiaomi Mi TV and Super General. We haven’t tested Sakinah TV on these sets yet.'],
        ['Unsupported systems', 'Samsung Tizen and LG webOS.'],
      ],
    },
    hours: 'The screen through the day',
    hour: ['Dawn', 'Noon', 'Sunset', 'Dim night'],
    installTitle: 'Install',
    installNote: 'Sakinah TV is an independent app, not listed on Google Play. We’ve tested it on a TCL Google TV running Android 12; other models may behave differently. You can switch back to your previous home screen at any time.',
    phone: {
      tag: 'Easiest', title: 'From your phone', need: 'An Android phone on the same Wi-Fi, and about ten minutes.',
      steps: ['Download the phone app and open it. Android asks whether to allow installs from this source: allow it.',
        'It shows you four steps to do with the TV’s remote.',
        'Pick your TV. The app downloads Sakinah TV, sends it over and sets it up, then you choose your city.'],
      button: 'Get the phone app', scan: 'On a computer? Scan this with your phone.',
    },
    tv: {
      tag: 'No Android phone', title: 'On the TV itself', need: 'The free Downloader app from the TV’s app store.',
      steps: ['Install Downloader from the TV’s app store and open it.',
        'Type this code into it:', 'Type this address into it:',
        'Allow it to install apps when the TV asks, then install, open Sakinah TV and follow the three welcome steps.'],
      note: 'Some Google TVs keep their own home screen whatever you choose. The phone app can change that, along with the Wi-Fi name, the sleep timer and some remotes’ buttons.',
      button: 'TV file (APK)',
    },
    support: {
      title: 'Support the project',
      text: 'Sakinah TV is free, with no ads. If it is useful to your family, you can thank the person who makes it.',
    },
    seeTitle: 'What you get',
    shots: [
      { file: 'prayer-day', title: 'Today’s prayers and Qibla', text: 'Six times worked out on the TV, offline. A sound for each prayer, and the Qibla from where you sit.' },
      { file: 'call', title: 'The adhan on time', text: 'The call comes up over what you are watching. A muted TV stays quiet, unless you choose otherwise.' },
      { file: 'adhkar', title: 'Morning and evening adhkar', text: 'One to a page, with its source and how many times to say it.' },
      { file: 'quran', title: 'Quran and radio', text: 'Every surah by twelve reciters, non-stop recitation and Quran radio stations, even with the screen off.' },
      { file: 'ramadan', title: 'Ramadan and the two Eids', text: 'Home dresses up and counts down to iftar and suhoor. Occasions can be turned off in Settings.' },
      { file: 'screensaver', title: 'A country a day', text: 'Fourteen landmarks of the Muslim world, from Marrakesh to Aceh, in the window and the screensaver.' },
    ] as Shot[],
    askTitle: 'Before you start',
    asks: [
      ['Which TVs does it run on?', 'Look for Android TV or Google TV with Android 8 or later. Compatibility depends on your TV’s operating system. Sakinah TV doesn’t run on Samsung Tizen or LG webOS.'],
      ['Can I go back to the old screen?', 'Yes, nothing is deleted from the TV. Choose the earlier home screen in the TV’s settings. If you installed from your phone, open the phone app again and pick “Turn them back on” in the clean-up step.'],
      ['How do updates arrive?', 'The TV looks for a new version once a week and asks before installing it. You can turn that off.'],
      ['What does it know about me?', 'No account, no analytics. It goes online for the weather (with only your chosen city’s coordinates), for Quran and radio when you play them, and for updates. Nothing else.'],
      ['Android refuses the phone app?', 'It is not on Google Play. In Brazil, Indonesia, Singapore and Thailand, Android may block apps from developers it has not verified. Use another phone, or the computer route on the code page.'],
      ['I already have Afnon on the TV', 'Keep only one of them on, or you hear each adhan twice. The phone app offers to turn Afnon off.'],
    ],
    foot: 'Free and open source (MIT).', origin: 'Built on the Afnon project', code: 'Code and help', coffee: 'Buy us a coffee',
    demo: 'Pictures come from the app itself; the apps and weather in them are examples.',
  },
} as const;
