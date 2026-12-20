// What the install page says, in both languages.
import brand from '../data/brand.json';
import news from '../data/news.json';

/** The short code for the TV's Downloader app (aftv.news/1952786). It leads to LINKS.tv; empty shows that address instead. */
export const CODE = '1952786';
export const VERSION = (brand as Record<string, string>).VERSION ?? '1.0.1';
export const LATEST_NEWS = news as Record<'ar' | 'en', string[][]>;

const repo = `https://github.com/${brand.REPO}`;
export const LINKS = {
  repo,
  release: `${repo}/releases/tag/v${VERSION}`,
  releases: `${repo}/releases/latest`,
  phone: `${repo}/releases/latest/download/sakinah-tv-phone.apk`,
  tv: `${repo}/releases/latest/download/sakinah-tv.apk`,
  issues: `${repo}/issues`,
  origin: brand.ORIGIN,
  coffee: (brand as Record<string, string>).COFFEE ?? '',
};

export type Lang = 'ar' | 'en';
type Shot = { file: string; title: string; text: string };
type Card = { title: string; text: string };

export const WORDS = {
  ar: {
    name: brand.NAME_AR, other: 'English',
    title: 'سكينة تي في (Sakinah TV) — شاشة رئيسية إسلامية لتلفاز أندرويد وGoogle TV | مواقيت الصلاة والأذان والقرآن بلا إعلانات',
    description: 'لانشر وشاشة رئيسية إسلامية مجانية ومفتوحة المصدر لأجهزة Android TV وGoogle TV بدون إعلانات: مواقيت الصلاة دون إنترنت لـ 245 مدينة، الأذان التلقائي فوق التطبيقات، القبلة، القرآن الكريم، إذاعات القرآن، وأذكار الصباح والمساء.',
    keywords: 'سكينة تي في, Sakinah TV, لانشر إسلامي لتلفاز أندرويد, شاشة رئيسية Android TV بدون إعلانات, برنامج الأذان للتلفاز الذكي, تطبيق الأذان Google TV, مواقيت الصلاة للتلفزيون بدون إنترنت, ساعة المسجد للتلفاز المنزلي, اتجاه القبلة على التلفاز, إذاعة القرآن الكريم القاهرة للتلفاز, تطبيق القرآن وأذكار الصباح والمساء للتلفزيون, بديل واجهة Google TV بدون إعلانات, أفنون, Afnon',
    lead: 'شاشة رئيسية هادئة لتلفاز أندرويد وGoogle TV، يدور يومها حول الصلاة: الأذان والمواقيت والقرآن والأذكار وتطبيقاتك. مجانية، بلا إعلانات ولا حساب.',
    release: { badge: 'أحدث إصدار', notes: 'سجل التغييرات', whatsNew: 'الجديد في الإصدار' },
    install: 'ثبّته على تلفازك', share: 'شارك الصفحة', copied: 'نُسخ الرابط',
    compatibility: {
      works: 'يعمل على', or: 'أو', version: 'أندرويد 8 أو أحدث', more: 'الأجهزة المجرّبة والمتوافقة',
      rows: [
        ['جرّبنا سكينة تي في على', 'تلفاز TCL Smart TV Pro بنظام Google TV وإصدار أندرويد 12.'],
        ['جُرّب أفنون على', 'تلفاز Xiaomi Mi TV وتلفاز Super General. لم نجرّب سكينة تي في عليهما بعد.'],
        ['أجهزة التلفاز والبث المتوافقة', 'أي تلفاز أو جهاز بث بنظام Android TV أو Google TV (8.0 فأحدث)، مثل Chromecast with Google TV وGoogle TV Streamer وXiaomi TV Box / Stick وNvidia Shield وتلفزيونات Sony Bravia وHisense وPhilips وToshiba.'],
        ['أنظمة غير مدعومة مباشرة', 'نظام Tizen على تلفزيونات سامسونج ونظام webOS على تلفزيونات LG (ويمكن تشغيله عليها بتوصيل أي جهاز بث صغير بنظام Android TV أو Google TV في منفذ HDMI).'],
      ],
    },
    hours: 'الشاشة مع ساعات اليوم',
    hour: ['الفجر', 'الظهر', 'المغرب', 'الليل الخافت'],
    installTitle: 'التثبيت',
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
    compareTitle: 'لماذا يختاره الناس بدل الشاشة الافتراضية أو التطبيقات المتفرقة؟',
    compareLead: 'يجمع في شاشة واحدة هادئة بين اللانشر النظيف الخالي من الإعلانات، وساعة المواقيت المنزلية، والأذان التلقائي، والقرآن والأذكار.',
    compareCards: [
      {
        title: 'بديل هادئ لواجهة التلفاز المزدحمة بالإعلانات',
        text: 'يستبدل واجهة Google TV وAndroid TV المليئة بالإعلانات والاقتراحات بشاشة نظيفة وسريعة — على غرار اللانشرات الخفيفة مفتوحة المصدر مثل FLauncher وProjectivy وAfnon — مصمّمة حول يوم الصلاة مع ترتيب تطبيقاتك بحسب استخدامك وتخصيص أزرار جهاز التحكم.',
      },
      {
        title: 'الأذان والتنبيهات فوق أي تطبيق أو فيديو',
        text: 'يرفع الأذان تلقائيًا بـ 16 صوتًا (مع أذان مخصّص للفجر) فوق يوتيوب أو القنوات أو أي تطبيق مفتوح، ثم يعود لما كنت تشاهده بعد انتهاء الأذان، مع تنبيه اختياري قبل الصلاة بـ 5 إلى 30 دقيقة أو إعلان صوتي قصير.',
      },
      {
        title: 'مواقيت دقيقة بلا إنترنت واتجاه القبلة في بيتك',
        text: 'يحسب المواقيت محليًا لـ 245 مدينة في 45 دولة بـ 12 طريقة حساب رسمية (أم القرى، رابطة العالم الإسلامي، الهيئة المصرية، ISNA، كراتشي، أوقاف عُمان، أوقاف المغرب وغيرها)، ومذهبي العصر، والقبلة من مجلسك — دون حاجة إلى شاشات المساجد السحابية أو حسابات مثل MAWAQIT.',
      },
      {
        title: 'القرآن الكريم وإذاعات القرآن وأذكار حصن المسلم',
        text: 'المصحف كاملًا (114 سورة) بـ 12 قارئًا مع حفظ الموضع، و9 إذاعات قرآن مباشرة (منها إذاعة القرآن الكريم من القاهرة 98.2 FM وإذاعة السعودية) مع إطفاء الشاشة أثناء الاستماع، وأذكار الصباح والمساء بمصادرها، وأوضاع الجمعة ورمضان والعيدين والوضع الليلي الخافت.',
      },
    ] as Card[],
    specs: [
      ['أحدث إصدار', `v${VERSION} (تحديثات اختيارية من داخل التلفاز)`],
      ['النظام المطلوب', 'Android TV أو Google TV بإصدار أندرويد 8.0 فأحدث'],
      ['مواقيت الصلاة', '245 مدينة · 45 دولة · 12 طريقة حساب · بدون إنترنت'],
      ['الصوتيات', '16 صوت أذان · 12 قارئًا لـ 114 سورة · 9 إذاعات قرآن مباشرة'],
      ['الأداء', 'خفيف جدًا (Java خالصة، سلس حتى على أجهزة بذاكرة 1.8 جيجابايت)'],
      ['الخصوصية والرخصة', 'مجاني ومفتوح المصدر (MIT) · بلا إعلانات ولا حساب ولا تتبّع'],
    ] as [string, string][],
    featureList: [
      'شاشة رئيسية (Launcher) خالية من الإعلانات لأجهزة Android TV وGoogle TV',
      'حساب مواقيت الصلاة دون إنترنت لـ 245 مدينة في 45 دولة عبر 12 طريقة معتمدة',
      'الأذان التلقائي فوق التطبيقات والفيديو بـ 16 صوتًا مع إغلاق تلقائي بعد الأذان',
      'تحديد اتجاه القبلة بالنسبة لمكان الجلوس أمام التلفاز',
      'تلاوة القرآن الكريم (114 سورة بـ 12 قارئًا) و9 إذاعات قرآن مباشرة مع وضع إطفاء الشاشة',
      'أذكار الصباح والمساء من حصن المسلم وأوضاع الجمعة ورمضان والعيدين والوضع الليلي',
    ],
    askTitle: 'قبل أن تبدأ',
    asks: [
      ['على أي تلفاز يعمل؟', 'يعمل على أجهزة Android TV وGoogle TV بإصدار أندرويد 8 أو أحدث (مثل تلفزيونات TCL وXiaomi وSony وHisense وPhilips وأجهزة Chromecast with Google TV وXiaomi Box وNvidia Shield). لا يعمل مباشرة على نظام Tizen من سامسونج ولا webOS من LG إلا عبر جهاز بث خارجي بنظام Android TV.'],
      ['ما الفرق بينه وبين اللانشرات الخفيفة أو تطبيقات شاشات المساجد؟', 'اللانشرات الخفيفة (مثل FLauncher وProjectivy) تنظّف الشاشة من الإعلانات لكنها لا تعرف مواقيت الصلاة أو الأذان، وتطبيقات المساجد (مثل MAWAQIT) مصمّمة لشاشات العرض في المسجد لا للاستخدام المنزلي اليومي. سكينة تي في يجمع الاثنين للبيت: شاشة رئيسية نظيفة مع تطبيقاتك، وأذان تلقائي فوق ما تشاهده، وقرآن وأذكار دون إنترنت أو حساب.'],
      ['هل يظهر الأذان أثناء مشاهدة يوتيوب أو القنوات؟', 'نعم، عند تفعيل خدمة التنبيهات يظهر الأذان فوق أي تطبيق مفتوح، ثم تُغلق شاشة الأذان وحدها بعد انتهائه وتعود إلى ما كنت تشاهده. ويمكنك اختيار الأذان الكامل أو إعلان الوقت صوتيًا فقط أو الصمت لكل صلاة على حدة.'],
      ['هل يمكن الرجوع إلى الشاشة القديمة؟', 'نعم، فلا يُحذف شيء من التلفاز. اختر الشاشة السابقة من إعدادات التلفاز. وإن ثبّته من الهاتف فافتح تطبيق الهاتف مرة أخرى، وفي خطوة التنظيف اختر «أعد تشغيلها».'],
      ['كيف تصل التحديثات؟', 'يبحث التلفاز عن إصدار جديد مرة في الأسبوع ويسألك قبل تثبيته بضغطة واحدة. ويمكنك إيقاف ذلك من الإعدادات.'],
      ['ماذا يعرف عني؟', 'لا حساب ولا إحصاءات. يتصل بالإنترنت للطقس (بإحداثيات المدينة التي اخترتها فقط) وللقرآن والإذاعة حين تشغّلها وللتحديثات، لا غير.'],
      ['رفض أندرويد تثبيت تطبيق الهاتف؟', 'التطبيق ليس على متجر Google Play، فيطلب أندرويد أولًا أن تسمح بالتثبيت من المتصفح. وإن بقي الرفض فاستخدم هاتفًا آخر، أو اتبع طريقة الحاسوب في صفحة الكود.'],
      ['عندي أفنون على التلفاز', 'أبقِ أحدهما فقط، وإلا سمعت الأذان مرتين. تطبيق الهاتف يعرض عليك إيقاف أفنون.'],
    ],
    foot: 'مجاني ومفتوح المصدر (MIT).', origin: 'مبني على مشروع أفنون', code: 'الكود والمساعدة', coffee: 'ادعمنا بفنجان قهوة',
    demo: 'الصور من التطبيق نفسه، والتطبيقات والطقس فيها للمثال.',
  },
  en: {
    name: brand.NAME, other: 'العربية',
    title: 'Sakinah TV — Ad-Free Islamic Android TV & Google TV Launcher (Prayer Times, Adhan & Quran)',
    description: 'Free, open-source, ad-free Islamic home screen launcher for Android TV and Google TV: offline prayer times for 245 cities, automatic Adhan (Azan) over apps, Qibla compass, 114 Quran surahs, live Quran radio, and morning & evening adhkar.',
    keywords: 'Sakinah TV, Islamic Android TV launcher, Muslim Google TV home screen, ad-free Android TV launcher, clean Google TV launcher without ads, Adhan app for Android TV, Azan on Google TV, Athan smart TV overlay, offline prayer times TV, mosque clock display for home TV, Qibla on smart TV, Quran app Android TV, Holy Quran Radio Cairo TV, morning and evening adhkar TV, FLauncher alternative, Projectivy Launcher alternative, MAWAQIT home TV alternative, Afnon',
    lead: 'A quiet, ad-free home screen for Android TV and Google TV built around the prayer day: offline prayer times, automatic adhan, Quran, adhkar, and your apps. Free, open source, with no account.',
    release: { badge: 'Latest release', notes: 'Release notes', whatsNew: 'What’s new in' },
    install: 'Put it on your TV', share: 'Share this page', copied: 'Link copied',
    compatibility: {
      works: 'Works with', or: 'or', version: 'Android 8 or later', more: 'Tested & compatible TVs',
      rows: [
        ['Tested with Sakinah TV', 'TCL Smart TV Pro running Google TV on Android 12.'],
        ['Tested with Afnon', 'Xiaomi Mi TV and Super General. We haven’t tested Sakinah TV on these sets yet.'],
        ['Compatible TVs & streaming boxes', 'Any TV, stick or box running Android TV or Google TV 8.0+, including Chromecast with Google TV, Google TV Streamer, Xiaomi TV Box / Stick, Nvidia Shield, Sony Bravia, TCL, Hisense, Philips and Toshiba Android TVs.'],
        ['Unsupported native systems', 'Samsung Tizen and LG webOS built-in systems (you can still use Sakinah TV on any Samsung or LG TV by plugging an Android TV or Google TV HDMI streaming stick into it).'],
      ],
    },
    hours: 'The screen through the day',
    hour: ['Dawn', 'Noon', 'Sunset', 'Dim night'],
    installTitle: 'Install',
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
    compareTitle: 'Why choose Sakinah TV over the stock launcher or separate apps?',
    compareLead: 'One quiet home screen combining an ad-free minimalist TV launcher, an offline home prayer clock, automatic adhan alerts, Quran recitation, and daily adhkar.',
    compareCards: [
      {
        title: 'Ad-free replacement for cluttered Google TV',
        text: 'Replaces promo banners, autoplay trailers and tracking on the stock Google TV / Android TV home screen with a calm, fast launcher — similar to minimalist open-source launchers like FLauncher, Projectivy Launcher and Afnon — ordered by the apps your family actually opens, with remote button mapping.',
      },
      {
        title: 'Automatic Adhan (Azan) over video and apps',
        text: 'Calls the adhan on time in 16 muezzin voices (with a separate Fajr adhan) right over YouTube, streaming apps or live TV, then closes automatically when the adhan ends so you return to what was playing. Choose full adhan, brief spoken time, or silent per prayer, plus 5–30 minute pre-prayer reminders.',
      },
      {
        title: 'Offline home prayer times & Qibla compass',
        text: 'Calculates prayer times 100% offline for 245 cities in 45 countries across 12 official mosque and ministry methods (Umm al-Qura, Muslim World League, ISNA, Egyptian Authority, Karachi, Oman Awqaf, Morocco Habous and more), Shafi‘i & Hanafi Asr, and Qibla direction from your sofa — without cloud accounts or masjid-signage setups like MAWAQIT.',
      },
      {
        title: 'Quran surahs, live Quran Radio & Hisn al-Muslim adhkar',
        text: 'Listen to all 114 surahs by 12 reciters with auto-resume, or 9 live 24/7 Quran radio stations (including Cairo 98.2 FM and Saudi Quran Radio) even with the TV panel turned off. Includes morning & evening adhkar with checked hadith sources, Friday Al-Kahf, Ramadan iftar/suhoor, Eid greetings, and a dim night mode.',
      },
    ] as Card[],
    specs: [
      ['Latest version', `v${VERSION} (one-press updates on the TV)`],
      ['Platform', 'Android TV & Google TV · Android 8.0 or later'],
      ['Offline prayer times', '245 cities · 45 countries · 12 calculation methods'],
      ['Audio library', '16 adhan voices · 12 Quran reciters · 9 live Quran radios'],
      ['Footprint', 'Plain Java · Smooth on budget TVs (~1.8 GB RAM)'],
      ['Privacy & licence', 'MIT open source · No ads · No accounts · No analytics'],
    ] as [string, string][],
    featureList: [
      'Ad-free Android TV and Google TV home screen launcher replacement',
      '100% offline prayer times for 245 cities in 45 countries across 12 calculation methods',
      'Automatic Adhan (Azan / Athan) overlay over running video and apps with 16 voices',
      'Qibla compass direction relative to where you sit facing the TV',
      'All 114 Quran surahs by 12 reciters and 9 live Quran radio stations with screen-off audio mode',
      'Morning and evening adhkar from Hisn al-Muslim, plus Ramadan, Eid, Friday and Night modes',
    ],
    askTitle: 'Before you start',
    asks: [
      ['Which TVs and streaming devices does it run on?', 'Any TV, box or stick running Android TV or Google TV with Android 8 or later (such as TCL, Xiaomi Mi TV / Box / Stick, Sony Bravia, Hisense, Philips, Chromecast with Google TV, Google TV Streamer and Nvidia Shield). It doesn’t run natively on Samsung Tizen or LG webOS unless you plug an Android TV / Google TV streaming stick into HDMI.'],
      ['How is it different from minimalist launchers or mosque prayer screens?', 'Minimalist launchers (like FLauncher or Projectivy Launcher) remove Google TV ads but have no prayer times or adhan, while mosque display apps (like MAWAQIT) turn a screen into a full-time masjid board and need an online setup. Sakinah TV combines both for home living rooms: a clean daily app launcher with offline prayer times, automatic adhan over video, Quran and adhkar.'],
      ['Does the adhan play over YouTube, Netflix or live TV?', 'Yes. With the reminders service turned on, the call screen opens over whatever app or video is playing and closes automatically when the adhan finishes, returning you right back to it. Each of the five prayers can be set to full adhan, spoken time announcement only, or silent.'],
      ['Can I go back to the old screen?', 'Yes, nothing is deleted from the TV. Choose the earlier home screen in the TV’s settings. If you installed from your phone, open the phone app again and pick “Turn them back on” in the clean-up step.'],
      ['How do updates arrive?', 'The TV looks for a new release once a week and asks before installing it with one press. You can turn automatic checks off in Settings.'],
      ['What does it know about me?', 'No account, no analytics. It goes online for the weather (with only your chosen city’s coordinates), for Quran and radio when you play them, and for updates. Nothing else.'],
      ['Android refuses the phone app?', 'It is not on Google Play, so Android first asks you to allow installs from your browser. If it still refuses, use another phone, or the computer route on the code page.'],
      ['I already have Afnon on the TV', 'Keep only one of them on, or you hear each adhan twice. The phone app offers to turn Afnon off.'],
    ],
    foot: 'Free and open source (MIT).', origin: 'Built on the Afnon project', code: 'Code and help', coffee: 'Buy us a coffee',
    demo: 'Pictures come from the app itself; the apps and weather in them are examples.',
  },
} as const;
