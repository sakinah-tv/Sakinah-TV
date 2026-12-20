package tv.afnon.home;

import java.util.Locale;

import com.batoulapps.adhan.CalculationParameters;
import com.batoulapps.adhan.Madhab;

/** Launcher text, independent of the TV’s system language and number format. */
final class Text {
    // In the same order as languages(). Unsupported TV languages fall back to English.
    static final String[] LOCALES = {"system", "ar", "en", "es", "fr"};
    final Locale locale;
    final boolean ar, es, fr;
    /** Eastern Arabic digits (٠١٢٣). Its own setting; defaults to on in Arabic. */
    final boolean eastern;

    Text(String language, boolean eastern) {
        ar = "ar".equals(language);
        es = "es".equals(language);
        fr = "fr".equals(language);
        locale = ar || es || fr ? Locale.forLanguageTag(language) : Locale.UK;
        this.eastern = eastern;
    }

    /** Latin-script translations, in English, Spanish and French order. */
    String latin(String english, String spanish, String french) {
        return es ? spanish : fr ? french : english;
    }

    private String tr(String arabic, String english, String spanish, String french) {
        return ar ? arabic : latin(english, spanish, french);
    }

    String d(String s) {
        if (!eastern) return s;
        // "·" beside Eastern digits reads as a zero (٠); Arabic punctuation takes its own comma instead.
        s = s.replace(" · ", "، ");
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            b.append(c >= '0' && c <= '9' ? (char) ('٠' + (c - '0')) : c);
        }
        return b.toString();
    }

    /** The " · " between parts of a line; a comma where "·" would sit beside Eastern digits. */
    String sep() { return d(" · "); }

    /** The arch verse's reference (An-Nisa 4:103), in the screen's digits like every other number. */
    String ref() { return ar ? d("النساء 103") : d("An-Nisa 4:103"); }
    String nextPrayer() { return tr("الصلاة القادمة", "NEXT PRAYER", "PRÓXIMA ORACIÓN", "PROCHAINE PRIÈRE"); }
    String today() { return tr("مواقيت اليوم والقبلة", "Today & Qibla", "Hoy y alquibla", "Aujourd’hui et qibla"); }
    String settings() { return tr("إعدادات سكينة", "Sakinah settings", "Ajustes de Sakinah", "Paramètres de Sakinah"); }
    String settingsTitle() { return tr("الإعدادات", "Settings", "Ajustes", "Paramètres"); }
    String welcome() {
        return tr("مرحبًا بك في سكينة تي في",
            "Welcome to Sakinah TV", "Te damos la bienvenida a Sakinah TV",
            "Bienvenue sur Sakinah TV");
    }
    String setupIntro() {
        return tr("ثلاث خطوات قصيرة. تنقّل بالأسهم واختر بزر OK.",
            "Three short steps. Move with the arrows, choose with OK.",
            "Tres pasos. Usa las flechas y pulsa OK para elegir.", "Trois étapes. Utilisez les flèches et validez avec OK.");
    }
    String setupCity() { return tr("مدينة مواقيت الصلاة", "Prayer city", "Ciudad para los horarios", "Ville pour les horaires"); }
    String cityReason() {
        return tr("اختر أقرب مدينة لمواقيت الصلاة والقبلة والطقس.",
            "Choose the nearest city for prayer times, Qibla and weather.",
            "Elige la ciudad más cercana para los horarios de oración, la alquibla y el tiempo.", "Choisissez la ville la plus proche pour les horaires de prière, la qibla et la météo.");
    }
    String setupHome() { return tr("الشاشة الرئيسية", "Home button", "Botón de inicio", "Bouton Accueil"); }
    String homeReason() {
        return tr("اختر سكينة تي في ليفتح عند ضغط زر الرئيسية.",
            "Choose Sakinah TV to open when you press Home.",
            "Elige Sakinah TV para que se abra al pulsar Inicio.", "Choisissez Sakinah TV pour l’ouvrir avec le bouton Accueil.");
    }
    String setupAlerts() {
        return tr("التنبيهات وأزرار التحكّم",
            "Reminders & remote buttons", "Avisos y botones del mando", "Rappels et télécommande");
    }
    String alertReason() {
        return tr("للتنبيهات والأذان أثناء مشاهدة التطبيقات الأخرى.",
            "Get prayer alerts and the adhan while watching other apps.",
            "Recibe avisos y escucha el adhan mientras usas otras aplicaciones.", "Recevez les rappels et écoutez l’adhan dans les autres applications.");
    }
    /** What the service does, then the steps; the service's name is the exact label in the TV's list. */
    String alertConsent(String service) {
        return ar ? "خدمة تسهيل الاستخدام هذه تعرض التنبيهات وشاشة الأذان فوق التطبيقات الأخرى، وتشغّل اختصارات جهاز التحكّم. وتلاحظ أي تطبيق يُفتح لتوقف الصوت وترتّب تطبيقاتك. لا يغادر شيء هذا التلفاز.\n\n"
                + d("1") + ".  افتح تسهيل الاستخدام\n" + d("2") + ".  اختر «" + service + "»\n" + d("3") + ".  فعّلها، ثم اضغط رجوع حتى تعود إلى هنا"
            : latin("This accessibility service shows prayer alerts and the adhan over other apps, and runs your remote shortcuts. It notices which app opens, to stop playback and sort your apps. Nothing leaves this TV.\n\n",
                "Este servicio de accesibilidad muestra los avisos y el adhan sobre otras aplicaciones y activa los atajos del mando. Detecta qué aplicación abres para detener el audio y ordenar tus aplicaciones. Los datos se quedan en el televisor.\n\n",
                "Ce service d’accessibilité affiche les rappels et l’adhan par-dessus les autres applications et active les raccourcis de la télécommande. Il détecte l’application ouverte pour arrêter le son et trier vos applications. Ces données restent sur le téléviseur.\n\n")
                + latin("1.  Open Accessibility\n2.  Choose “",
                    "1.  Abre Accesibilidad\n2.  Elige «",
                    "1.  Ouvrez Accessibilité\n2.  Choisissez « ") + service + latin("”\n3.  Switch it on, then press Back until you are here again",
            "»\n3.  Activa el servicio y pulsa Atrás hasta volver aquí",
            " »\n3.  Activez le service et appuyez sur Retour pour revenir ici");
    }
    String reconnect(String service) {
        return ar ? "الخدمة مفعّلة في إعدادات التلفاز، لكنها لا تعمل الآن.\n\n"
                + d("1") + ".  افتح تسهيل الاستخدام\n" + d("2") + ".  اختر «" + service + "»\n" + d("3") + ".  أوقفها ثم فعّلها مجددًا، واضغط رجوع"
            : latin("The service is on in the TV’s settings, but it is not running.\n\n",
                "El servicio está activado en los ajustes del televisor, pero no funciona.\n\n",
                "Le service est activé dans les paramètres du téléviseur, mais il ne fonctionne pas.\n\n")
                + latin("1.  Open Accessibility\n2.  Choose “",
                    "1.  Abre Accesibilidad\n2.  Elige «",
                    "1.  Ouvrez Accessibilité\n2.  Choisissez « ") + service + latin("”\n3.  Switch it off and on again, then press Back",
            "»\n3.  Desactívalo, vuelve a activarlo y pulsa Atrás",
            " »\n3.  Désactivez-le, réactivez-le, puis appuyez sur Retour");
    }
    String alertsStopped() { return tr("توقّفت التنبيهات", "Reminders have stopped", "Los avisos se han detenido", "Les rappels se sont arrêtés"); }
    String alertsOn() { return tr("✓ متصلة", "✓ Connected", "✓ Conectado", "✓ Connecté"); }
    String alertsBroken() { return tr("تحتاج إلى انتباه", "Needs attention", "Requiere atención", "À vérifier"); }
    String alertsSkipped() { return tr("تم تخطّيها", "Skipped", "Omitido", "Ignoré"); }
    String alertsRow() { return tr("فوق التطبيقات الأخرى", "Over other apps", "Sobre otras aplicaciones", "Par-dessus les autres applis"); }
    String alertsHelp() {
        return tr("خدمة التنبيهات والأذان واختصارات جهاز التحكّم",
            "The service behind alerts, the adhan and remote shortcuts",
            "Servicio de avisos, adhan y atajos del mando", "Service des rappels, de l’adhan et des raccourcis");
    }
    String openAccess() { return tr("فتح تسهيل الاستخدام", "Open Accessibility", "Abrir Accesibilidad", "Ouvrir Accessibilité"); }
    String accessHelp() {
        return tr("الخدمة متوقفة. إن كانت مقيّدة، راجع معلومات التطبيق في إعدادات التلفاز.",
            "Service off. If the TV restricts access, check Sakinah TV’s App info in TV settings.",
            "Servicio inactivo. Si el televisor restringe el acceso, revisa la información de Sakinah TV en los ajustes.", "Service désactivé. Si l’accès est limité, consultez les infos de Sakinah TV dans les paramètres du téléviseur.");
    }
    String homeSkipped() {
        return tr("لم تتغيّر الرئيسية. يمكنك فتح سكينة تي في من التطبيقات.",
            "Home is unchanged. You can still open Sakinah TV from Apps.",
            "El inicio sigue igual. Puedes abrir Sakinah TV desde Aplicaciones.", "L’accueil reste inchangé. Ouvrez Sakinah TV depuis Applications.");
    }
    String setupDone() { return tr("تم", "Done", "Listo", "Terminé"); }
    String setupLater() {
        return tr("للعودة لاحقًا، افتح الإعدادات ثم هذا التلفاز ثم الإعداد السريع.",
            "Come back anytime from Settings → This TV → Quick setup.",
            "Puedes volver desde Ajustes → Este televisor → Configuración rápida.", "Pour revenir ici, ouvrez Paramètres → Ce téléviseur → Configuration rapide.");
    }
    String twice() {
        return tr("خدمة أفنون مفعّلة أيضًا، فستسمع كل أذان مرتين. أوقفها من إعدادات تسهيل الاستخدام في التلفاز.",
            "Afnon’s service is on too, so each prayer would be called twice. Turn it off in the TV’s Accessibility settings.",
            "El servicio de Afnon también está activo. Para evitar que el adhan suene dos veces, desactívalo en Accesibilidad.", "Le service d’Afnon est aussi actif. Pour éviter un double adhan, désactivez-le dans les paramètres d’accessibilité.");
    }
    String setupEnable() { return tr("تفعيل", "Set up", "Configurar", "Configurer"); }
    String homeCurrent() { return tr("✓ الحالية · إدارة", "✓ Current · Manage", "✓ Actual · Gestionar", "✓ Actuel · Gérer"); }
    // Which city's times: asked before setup ends, and shown until it is answered.
    String cityAsk() {
        return tr("لأي مدينة هذه المواقيت؟", "Which city are these times for?", "¿A qué ciudad corresponden estos horarios?",
            "Pour quelle ville afficher les horaires ?");
    }
    String cityAskWhy(String city) {
        return ar ? "إلى أن تختار، تُعرض مواقيت " + city + " ولا يعمل الأذان ولا التنبيهات، حتى لا تُنبَّه في غير وقتك."
            : latin("Until you choose, ", "Hasta que elijas una ciudad, verás los horarios de ",
                "En attendant votre choix, les horaires affichés sont ceux de ") + city + latin("’s times are shown and the adhan and reminders wait, so nothing calls at the wrong time for you.",
            ". El adhan y los avisos permanecerán en silencio para no sonar a destiempo.",
            ". L’adhan et les rappels restent en pause pour éviter de sonner au mauvais moment.");
    }
    String cityUse(String city) { return ar ? "اعتماد " + city : latin("Use ", "Usar ", "Choisir ") + city; }
    String cityKeep(String city) { return ar ? "إبقاء " + city : latin("Keep ", "Mantener ", "Garder ") + city; }
    String cityUseMine(String city) {
        return ar ? "اعتماد " + city + " مع طريقتي الحالية" : latin("Use ", "Usar ", "Choisir ") + city + latin(", keep my method", " y mantener mi método", " et garder ma méthode");
    }
    String cityChoose() { return tr("اختيار مدينة", "Choose a city", "Elegir ciudad", "Choisir une ville"); }
    String cityOther() { return tr("مدينة أخرى", "Choose another city", "Elegir otra ciudad", "Choisir une autre ville"); }
    String cityLater() { return tr("لاحقًا", "Decide later", "Decidir más tarde", "Décider plus tard"); }
    String cityCheck() {
        return tr("مواقيت اليوم هناك بساعة هذا التلفاز. قارنها بمواقيت مسجدك.",
            "Today’s times there, by this TV’s clock. Compare them with your mosque’s.",
            "Horarios de hoy según el reloj del televisor. Compáralos con los de tu mezquita.", "Horaires du jour selon l’horloge du téléviseur. Comparez-les à ceux de votre mosquée.");
    }
    String cityCheckShifted() {
        return tr("مواقيت اليوم هناك بساعة هذا التلفاز، ومعها الدقائق التي أضفتها في «تعديل المواقيت». قارنها بمواقيت مسجدك.",
            "Today’s times there, by this TV’s clock, with the minutes you added in Adjust the times. Compare them with your mosque’s.",
            "Horarios de hoy según el reloj del televisor, con los minutos añadidos en Ajustar horarios. Compáralos con los de tu mezquita.", "Horaires du jour selon l’horloge du téléviseur, avec vos ajustements en minutes. Comparez-les à ceux de votre mosquée.");
    }
    String cityUnsure() {
        return ar ? "لم تُختر بعد · الأذان والتنبيهات متوقفة" : d(latin("Not chosen yet · the adhan and reminders wait",
            "Sin elegir · adhan y avisos en pausa",
            "Ville à choisir · adhan et rappels en pause"));
    }
    String unconfirmed(String city) { return city + tr("، غير مؤكدة", ", not confirmed", ", sin confirmar", ", à confirmer"); }
    String finishSetup() {
        return tr("أكمل الإعداد: اختر مدينتك",
            "Finish setup: choose your city", "Elige tu ciudad para terminar", "Choisissez votre ville pour terminer");
    }
    String chosen() { return tr("المختار", "chosen", "elegido", "sélectionné"); }
    /** "3 of 14". */
    String position(int at, int of) { return d(at + tr(" من ", " of ", " de ", " sur ") + of); }
    String range(int from, int to, int of) { return d(ar ? from + "–" + to + " من " + of : from + "–" + to + latin(" of ", " de ", " sur ") + of); }
    String hintBackStep() { return tr("رجوع  السابق", "Back  Previous", "Atrás  Anterior", "Retour  Précédent"); }
    String hintListen() { return tr("◀  استماع", "▶  Listen", "▶  Escuchar", "▶  Écouter"); }
    String listenPlay() { return tr("استماع ◀", "Listen ▶", "Escuchar ▶", "Écouter ▶"); }
    String listenStop() { return tr("إيقاف ■", "Stop ■", "Parar ■", "Arrêter ■"); }
    String holdOptions() { return tr("اضغط مطولًا للخيارات", "Hold OK: options", "Mantén OK para ver opciones", "Maintenez OK pour les options"); }
    String quickSetup() { return tr("الإعداد السريع", "Quick setup", "Configuración rápida", "Configuration rapide"); }
    String setupHelp() {
        return tr("المدينة والشاشة الرئيسية والتنبيهات وأزرار التحكّم",
            "Prayer city, Home button, reminders and remote shortcuts",
            "Ciudad, botón de inicio, avisos y atajos del mando", "Ville, bouton Accueil, rappels et raccourcis");
    }
    String accessOff() { return tr("متوقف · اختياري", "Off · optional", "No · opcional", "Non · facultatif"); }
    String accessOn() { return tr("مسموح · إدارة", "Allowed · manage", "Permitido · gestionar", "Autorisé · gérer"); }
    String accessBlocked() { return tr("من إعدادات التطبيق", "Open app settings", "Abrir ajustes de la aplicación", "Paramètres de l’application"); }
    String askAndroid() { return tr("متابعة", "Continue", "Continuar", "Continuer"); }
    String appInfo() { return tr("معلومات التطبيق", "App info", "Información de la aplicación", "Infos sur l’application"); }
    String permissionHelp() {
        return tr("يمكنك تغيير الأذونات من معلومات التطبيق على التلفاز.",
            "You can change permissions in Sakinah TV’s App info on this TV.",
            "Puedes cambiar los permisos en la información de Sakinah TV en el televisor.", "Modifiez les autorisations dans les infos de Sakinah TV sur ce téléviseur.");
    }
    String barsTitle() { return tr("مؤشّر الصوت المباشر", "Live audio bars", "Barras de audio", "Barres audio"); }
    String barsHelp() {
        return tr("حركة مع الصوت في القرآن والإذاعة، ويعملان بدونها",
            "Moves with the sound; Radio and Quran work without it",
            "Se mueven con el sonido. La radio y el Corán funcionan sin ellas.", "Elles suivent le son. La radio et le Coran fonctionnent sans elles.");
    }
    String barsReason() {
        return tr("يطلب أندرويد إذن الميكروفون لتحريك المؤشّر مع الصوت. يحلّل التطبيق صوت المشغّل فقط ولا يسجّل صوت الغرفة أو يحفظه.",
            "Android asks for microphone access to animate the bars in time with playback. Sakinah TV analyzes only its own player audio. It does not record room sounds or save audio.",
            "Android pide acceso al micrófono para animar las barras. Sakinah TV solo analiza su propio audio. No graba el sonido de la sala ni guarda audio.", "Android demande l’accès au micro pour animer les barres. Sakinah TV analyse uniquement le son de son lecteur. L’application n’enregistre ni les sons de la pièce ni le contenu audio.");
    }
    String wifiTitle() { return tr("اسم شبكة الواي فاي", "Wi-Fi name", "Nombre de la red Wi-Fi", "Nom du réseau Wi-Fi"); }
    String wifiHelp() {
        return tr("يعرض اسم الشبكة هنا وفي الرئيسية",
            "Shows the network’s name here and on Home",
            "Muestra el nombre de la red aquí y en Inicio", "Affiche le nom du réseau ici et sur l’accueil");
    }
    String wifiReason() {
        return tr("يتطلّب عرض اسم الشبكة إذن الموقع الدقيق. اختر المدينة يدويًا لمواقيت الصلاة والطقس، فلا حاجة للإذن لذلك.",
            "Android requires precise location to show the Wi-Fi name. Your prayer times and weather use the city you choose and work without this permission.",
            "Android exige la ubicación precisa para mostrar el nombre de la red Wi-Fi. Los horarios y el tiempo usan la ciudad elegida y funcionan sin este permiso.", "Android exige la position précise pour afficher le nom du Wi-Fi. Les horaires et la météo utilisent la ville choisie et fonctionnent sans cette autorisation.");
    }
    String saverTitle() { return tr("شاشة التوقّف", "Screensaver", "Salvapantallas", "Économiseur d’écran"); }
    String saverHelp() {
        return tr("معالم العالم الإسلامي مع الساعة والصلاة القادمة",
            "Landmarks, with the clock and the next prayer",
            "Monumentos, reloj y próxima oración", "Monuments, heure et prochaine prière");
    }
    /** Which screensaver the TV uses: 1 this one, 0 another, -1 it won't say. */
    String saverChosen(int which) {
        return which == 1 ? (ar ? "✓ سكينة تي في" : "✓ Sakinah TV") : which == 0 ? tr("غيرها مختارة", "Another is chosen", "Hay otro seleccionado", "Un autre est sélectionné") : "";
    }
    String saverChoose() {
        return tr("اختيارها من إعدادات التلفاز",
            "Choose it in the TV’s settings", "Elegir en los ajustes del televisor",
            "Choisir dans les paramètres du téléviseur");
    }
    String saverTry() { return tr("تشغيلها الآن", "Start it now", "Iniciar ahora", "Démarrer maintenant"); }
    String installReason() {
        return tr("للتحديث من داخل التطبيق، اسمح لسكينة تي في بتثبيت التطبيقات ثم اضغط رجوع. يمكنك أيضًا تثبيت التحديث يدويًا.",
            "To install this update, allow Sakinah TV to install apps, then press Back. You can also install an update manually.",
            "Permite que Sakinah TV instale aplicaciones y pulsa Atrás. También puedes instalar la actualización manualmente.", "Autorisez Sakinah TV à installer des applications, puis appuyez sur Retour. Vous pouvez aussi installer la mise à jour manuellement.");
    }
    String openSettings() { return tr("فتح الإعدادات", "Open settings", "Abrir ajustes", "Ouvrir les paramètres"); }
    String settingMissing() {
        return tr("هذا الخيار غير متاح على هذا التلفاز.",
            "This setting is unavailable on this TV.",
            "Este ajuste no está disponible en este televisor.", "Ce réglage est indisponible sur ce téléviseur.");
    }
    String setDefault() { return tr("تعيين كتطبيق افتراضي", "Set as default", "Establecer por defecto", "Définir par défaut"); }
    String notNow() { return tr("ليس الآن", "Not now", "Ahora no", "Pas maintenant"); }
    String homeUnavailable() {
        return tr("يتعذّر فتح إعدادات الشاشة الرئيسية على هذا التلفزيون.",
            "This TV can’t open Home app settings.",
            "Este televisor no puede abrir los ajustes de la aplicación de inicio.", "Ce téléviseur ne peut pas ouvrir les paramètres de l’application d’accueil.");
    }
    /** The saved city in this language; set by {@link Screen#loadText}. */
    String cityName = "";
    String city() { return cityName; }
    String cityName(Prefs.City city) { return ar ? city.ar : localName(city.en); }
    String countryName(Prefs.City city) { return ar ? city.countryAr : localName(city.countryEn); }

    /** Keep the catalogue spelling for proper names that do not change. */
    private String localName(String name) {
        if (!es && !fr) return name;
        switch (name) {
            case "Abu Dhabi": return es ? "Abu Dabi" : "Abou Dabi";
            case "Aden": return es ? "Adén" : "Aden";
            case "Al Hoceima": return es ? "Alhucemas" : "Al Hoceïma";
            case "Aleppo": return es ? "Alepo" : "Alep";
            case "Alexandria": return es ? "Alejandría" : "Alexandrie";
            case "Amman": return es ? "Amán" : "Amman";
            case "Amsterdam": return es ? "Ámsterdam" : "Amsterdam";
            case "Aswan": return es ? "Asuán" : "Assouan";
            case "Australia": return es ? "Australia" : "Australie";
            case "Austria": return es ? "Austria" : "Autriche";
            case "Baghdad": return es ? "Bagdad" : "Bagdad";
            case "Bahrain": return es ? "Baréin" : "Bahreïn";
            case "Bangladesh": return es ? "Bangladés" : "Bangladesh";
            case "Basra": return es ? "Basora" : "Bassora";
            case "Beirut": return es ? "Beirut" : "Beyrouth";
            case "Belgium": return es ? "Bélgica" : "Belgique";
            case "Berlin": return es ? "Berlín" : "Berlin";
            case "Bethlehem": return es ? "Belén" : "Bethléem";
            case "Bosnia and Herzegovina": return es ? "Bosnia y Herzegovina" : "Bosnie-Herzégovine";
            case "Brunei": return es ? "Brunéi" : "Brunei";
            case "Brussels": return es ? "Bruselas" : "Bruxelles";
            case "Cairo": return es ? "El Cairo" : "Le Caire";
            case "Canada": return es ? "Canadá" : "Canada";
            case "Copenhagen": return es ? "Copenhague" : "Copenhague";
            case "Damascus": return es ? "Damasco" : "Damas";
            case "Denmark": return es ? "Dinamarca" : "Danemark";
            case "Dhaka": return es ? "Daca" : "Dacca";
            case "Dubai": return es ? "Dubái" : "Dubaï";
            case "Egypt": return es ? "Egipto" : "Égypte";
            case "Essaouira": return es ? "Esauira" : "Essaouira";
            case "Fes": return es ? "Fez" : "Fès";
            case "France": return es ? "Francia" : "France";
            case "Frankfurt": return es ? "Fráncfort" : "Francfort";
            case "Germany": return es ? "Alemania" : "Allemagne";
            case "Giza": return es ? "Guiza" : "Gizeh";
            case "Hebron": return es ? "Hebrón" : "Hébron";
            case "India": return es ? "India" : "Inde";
            case "Indonesia": return es ? "Indonesia" : "Indonésie";
            case "Iraq": return es ? "Irak" : "Irak";
            case "Istanbul": return es ? "Estambul" : "Istanbul";
            case "Italy": return es ? "Italia" : "Italie";
            case "Jakarta": return es ? "Yakarta" : "Jakarta";
            case "Japan": return es ? "Japón" : "Japon";
            case "Jeddah": return es ? "Yeda" : "Djeddah";
            case "Jericho": return es ? "Jericó" : "Jéricho";
            case "Jerusalem": return es ? "Jerusalén" : "Jérusalem";
            case "Johannesburg": return es ? "Johannesburgo" : "Johannesburg";
            case "Jordan": return es ? "Jordania" : "Jordanie";
            case "Kenitra": return es ? "Kenitra" : "Kénitra";
            case "Kenya": return es ? "Kenia" : "Kenya";
            case "Khenifra": return es ? "Jenifra" : "Khénifra";
            case "Kolkata": return es ? "Calcuta" : "Calcutta";
            case "Kuwait": return es ? "Kuwait" : "Koweït";
            case "Kuwait City": return es ? "Ciudad de Kuwait" : "Koweït";
            case "Lebanon": return es ? "Líbano" : "Liban";
            case "London": return es ? "Londres" : "Londres";
            case "Los Angeles": return es ? "Los Ángeles" : "Los Angeles";
            case "Luxor": return es ? "Lúxor" : "Louxor";
            case "Madinah": return es ? "Medina" : "Médine";
            case "Makkah": return es ? "La Meca" : "La Mecque";
            case "Malaysia": return es ? "Malasia" : "Malaisie";
            case "Maldives": return es ? "Maldivas" : "Maldives";
            case "Meknes": return es ? "Mequinez" : "Meknès";
            case "Montreal": return es ? "Montreal" : "Montréal";
            case "Morocco": return es ? "Marruecos" : "Maroc";
            case "Mosul": return es ? "Mosul" : "Mossoul";
            case "Mumbai": return es ? "Bombay" : "Bombay";
            case "Muscat": return es ? "Mascate" : "Mascate";
            case "Nablus": return es ? "Nablus" : "Naplouse";
            case "Netherlands": return es ? "Países Bajos" : "Pays-Bas";
            case "New York": return es ? "Nueva York" : "New York";
            case "New Zealand": return es ? "Nueva Zelanda" : "Nouvelle-Zélande";
            case "Oman": return es ? "Omán" : "Oman";
            case "Pakistan": return es ? "Pakistán" : "Pakistan";
            case "Palestine": return es ? "Palestina" : "Palestine";
            case "Paris": return es ? "París" : "Paris";
            case "Port Said": return es ? "Puerto Saíd" : "Port-Saïd";
            case "Qatar": return es ? "Catar" : "Qatar";
            case "Riyadh": return es ? "Riad" : "Riyad";
            case "Rome": return es ? "Roma" : "Rome";
            case "Sanaa": return es ? "Saná" : "Sanaa";
            case "Saudi Arabia": return es ? "Arabia Saudí" : "Arabie saoudite";
            case "Seoul": return es ? "Seúl" : "Séoul";
            case "Sidon": return es ? "Sidón" : "Sidon";
            case "Singapore": return es ? "Singapur" : "Singapour";
            case "South Africa": return es ? "Sudáfrica" : "Afrique du Sud";
            case "South Korea": return es ? "Corea del Sur" : "Corée du Sud";
            case "Spain": return es ? "España" : "Espagne";
            case "Switzerland": return es ? "Suiza" : "Suisse";
            case "Sydney": return es ? "Sídney" : "Sydney";
            case "Syria": return es ? "Siria" : "Syrie";
            case "Tangier": return es ? "Tánger" : "Tanger";
            case "Tetouan": return es ? "Tetuán" : "Tétouan";
            case "Thailand": return es ? "Tailandia" : "Thaïlande";
            case "Tokyo": return es ? "Tokio" : "Tokyo";
            case "Tripoli": return es ? "Trípoli" : "Tripoli";
            case "Turkey": return es ? "Turquía" : "Turquie";
            case "Tyre": return es ? "Tiro" : "Tyr";
            case "UAE": return es ? "Emiratos Árabes Unidos" : "Émirats arabes unis";
            case "United Kingdom": return es ? "Reino Unido" : "Royaume-Uni";
            case "United States": return es ? "Estados Unidos" : "États-Unis";
            case "Vienna": return es ? "Viena" : "Vienne";
            case "Yemen": return es ? "Yemen" : "Yémen";
            case "Zurich": return es ? "Zúrich" : "Zurich";
            default: return name;
        }
    }
    /** Home's tile: the label over the count. */
    String all(int n) { return allTitle() + sep() + d(String.valueOf(n)); }
    String ampm(boolean am) { return ar ? (am ? "ص" : "م") : (am ? "AM" : "PM"); }
    String adhanAt() { return tr("الأذان", "Adhan at", "Adhan a las", "Adhan à"); }
    String nowTag() { return tr("الآن", "NOW", "AHORA", "EN COURS"); }
    String nextTag() { return tr("التالية", "NEXT", "SIGUIENTE", "À VENIR"); }
    String jumuahLabel() { return tr("صلاة الجمعة", "JUMU'AH", "YUMUA", "JOUMOU’A"); }
    String jumuah() { return tr("الجمعة", "Jumu'ah", "Yumua", "Joumou’a"); }
    // The morning and evening adhkar: 0 the morning's, 1 the evening's.
    String adhkar(int which) {
        return which == Adhkar.MORNING ? tr("أذكار الصباح", "Morning adhkar", "Adhkar de la mañana", "Adhkar du matin") : tr("أذكار المساء", "Evening adhkar", "Adhkar de la tarde", "Adhkar du soir");
    }
    String adhkarAny() { return ar ? "الأذكار" : "Adhkar"; }
    String adhkarRow() { return tr("أذكار الصباح والمساء", "Morning and evening adhkar", "Adhkar de la mañana y la tarde", "Adhkar du matin et du soir"); }
    String adhkarHelp() {
        return tr("تظهر في الرئيسية في وقتها حتى تقرأها",
            "Offered on Home at their time, until you have read them",
            "Aparecen en Inicio a su hora hasta que los leas", "Affichés sur l’accueil à l’heure prévue jusqu’à leur lecture");
    }
    String adhkarRead() { return tr("قراءة الأذكار", "Read the adhkar", "Leer los adhkar", "Lire les adhkar"); }
    String adhkarReadHelp() {
        return tr("بالعدد والمصدر · وأيضًا من مواقيت اليوم",
            "With their counts and sources · also in Today’s prayers",
            "Con repeticiones y fuentes · también en Oraciones de hoy", "Avec répétitions et sources · aussi dans Prières du jour");
    }
    String adhkarNext() { return tr("التالي", "Next", "Siguiente", "Suivant"); }
    String adhkarCount() { return tr("عدّ", "Count", "Contar", "Compter"); }
    String adhkarTime(int n, int of) { return d(ar ? "المرة " + n + " من " + of : n + latin(" of ", " de ", " sur ") + of); }
    String adhkarSource(Adhkar.Dhikr entry) {
        if (ar) return entry.sourceAr;
        return entry.sourceEn.replace("The best prayer for forgiveness", latin("The best prayer for forgiveness",
            "La mejor súplica para pedir perdón", "La meilleure invocation pour demander pardon"));
    }
    String adhkarClosing() { return "تَقَبَّلَ اللَّهُ مِنَّا وَمِنْكُمْ"; }
    String adhkarDone(int which) {
        if (ar) return "أتممت " + adhkar(which);
        boolean morning = which == Adhkar.MORNING;
        if (es) return "Que Alá lo acepte de todos nosotros. Has terminado los adhkar de la " + (morning ? "mañana." : "tarde.");
        if (fr) return "Qu’Allah accepte nos œuvres et les vôtres. Vous avez terminé les adhkar du " + (morning ? "matin." : "soir.");
        return "May Allah accept it from us and from you. You have finished the " + (morning ? "morning" : "evening") + " adhkar.";
    }
    String hintTurn() {
        return tr("◀  التالي      ▶  السابق", "◀  Previous      ▶  Next", "◀  Anterior      ▶  Siguiente", "◀  Précédent      ▶  Suivant");
    }
    String hintPrevious() { return tr("▶  السابق", "◀  Previous", "◀  Anterior", "◀  Précédent"); }
    String kahf() { return tr("سورة الكهف اليوم", "Surat Al-Kahf today", "Hoy, sura Al-Kahf", "Sourate Al-Kahf aujourd’hui"); }
    String iftar() { return ar ? "الإفطار" : "Iftar"; }
    String iftarTag() { return ar ? "الإفطار" : "IFTAR"; }
    String suhoorTag() { return tr("الإمساك", "SUHOOR", "SUHUR", "SOUHOUR"); }
    String suhoorEnds(String time) { return d(ar ? "السحور حتى " + time : latin("Suhoor ends ", "Suhur hasta las ", "Fin du souhour à ") + time); }
    String comingSoon() {
        return tr("هذه الشاشة قادمة في التحديث التالي",
            "This screen comes in the next update",
            "Esta pantalla llegará en la próxima actualización", "Cet écran sera disponible à la prochaine mise à jour");
    }

    String hintOk(String what) { return "OK  " + what; }
    String hintApps() { return tr("▼  التطبيقات", "▼  Apps", "▼  Aplicaciones", "▼  Applis"); }
    String hintRadioMore(boolean reciter) {
        return tr("اضغط مطولًا  ", "Hold OK  ", "Mantén OK  ", "Maintenez OK  ") + (reciter ? tr("السور والقرّاء", "Surahs and reciters", "Suras y recitadores", "Sourates et récitateurs") : tr("المحطة والخيارات", "Station and options", "Emisora y opciones", "Station et options"));
    }
    String open(String app) { return ar ? "فتح " + app : latin("Open ", "Abrir ", "Ouvrir ") + app; }
    String network() { return tr("إعدادات الشبكة", "Network settings", "Ajustes de red", "Paramètres réseau"); }

    // Home's weather card (Weather) and its row in Settings → Display
    /** A temperature in °C, in the chosen unit: "21°". */
    String degrees(double celsius, boolean fahrenheit) {
        long n = Math.round(fahrenheit ? celsius * 9 / 5 + 32 : celsius);
        // Left-to-right embedding, or the minus would land after the number in an Arabic line.
        return "\u202A" + d(n + "°") + "\u202C";
    }
    /** The sky for a WMO weather code. */
    String sky(int code) {
        if (code == 0) return tr("صحو", "Clear", "Despejado", "Dégagé");
        if (code <= 2) return tr("غائم جزئيًا", "Partly cloudy", "Poco nuboso", "Peu nuageux");
        if (code == 3) return tr("غائم", "Cloudy", "Nublado", "Nuageux");
        if (code <= 48) return tr("ضباب", "Fog", "Niebla", "Brouillard");
        if (code <= 57) return tr("رذاذ", "Drizzle", "Llovizna", "Bruine");
        if (code >= 95) return tr("عاصفة رعدية", "Thunderstorm", "Tormenta", "Orage");
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) return tr("ثلوج", "Snow", "Nieve", "Neige");
        return tr("مطر", "Rain", "Lluvia", "Pluie");
    }
    String weatherNone() { return tr("لا تتوفر حالة الطقس الآن", "No weather right now", "Tiempo no disponible", "Météo indisponible"); }
    String weatherRow() { return tr("الطقس في الرئيسية", "Weather on Home", "El tiempo en Inicio", "Météo sur l’accueil"); }
    String weatherHelp() {
        return d(tr("من Open-Meteo.com · يُرسَل موقع المدينة المختارة فقط",
            "From Open-Meteo.com · sends only the chosen city's location",
            "Open-Meteo.com · solo se envía la ubicación de la ciudad", "Open-Meteo.com · seules les coordonnées de la ville sont envoyées"));
    }
    String[] weatherChoices() {
        return ar ? new String[] {"إيقاف", "°م", "°ف"} : new String[] {latin("Off", "No", "Non"), "°C", "°F"};
    }

    // The occasions Home celebrates (Occasion), their greeting and their row in Settings → Display
    /** In "Next prayer"'s place on Home. */
    String occasion(Occasion o, int hijriYear) {
        switch (o) {
            case RAMADAN: return tr("رمضان مبارك", "Ramadan Mubarak", "Ramadán mubarak", "Ramadan moubarak");
            case LAST_TEN: return ar ? d("العشر الأواخر · تحرَّوا ليلة القدر") : latin("The last ten nights", "Las diez últimas noches", "Les dix dernières nuits");
            case EID_FITR: return tr("عيد فطر مبارك", "Eid Mubarak", "Eid mubarak", "Aïd moubarak");
            case EID_ADHA: return tr("عيد أضحى مبارك", "Eid al-Adha Mubarak", "Eid al-Adha mubarak", "Aïd al-Adha moubarak");
            case NEW_YEAR: return d(tr("عام هجري جديد ", "New Hijri year ", "Año nuevo de la Hégira ", "Nouvel an de l’Hégire ") + hijriYear);
            default: return tr("المولد النبوي الشريف", "The Prophet’s birth · Mawlid", "Nacimiento del Profeta · Mawlid", "Naissance du Prophète · Mawlid");
        }
    }
    /** Full screen, over {@link #greetingPrayer}. */
    String greeting(Occasion o) {
        if (o == Occasion.RAMADAN) return tr("رمضان مبارك", "Ramadan Mubarak", "Ramadán mubarak", "Ramadan moubarak");
        return tr("عيد مبارك", "Eid Mubarak", "Eid mubarak", "Aïd moubarak");
    }
    String greetingPrayer(Occasion o) {
        if (o == Occasion.RAMADAN) return tr("تقبّل الله صيامكم وقيامكم",
            "May Allah accept your fasting and prayers",
            "Que Alá acepte vuestro ayuno y vuestras oraciones", "Qu’Allah accepte votre jeûne et vos prières");
        return tr("تقبّل الله منا ومنكم", "May Allah accept from us and from you",
            "Que Alá lo acepte de todos nosotros", "Qu’Allah accepte nos œuvres et les vôtres");
    }
    String greetingHint() { return tr("اضغط OK للرئيسية", "Press OK for Home", "Pulsa OK para ir a Inicio", "Appuyez sur OK pour revenir à l’accueil"); }
    /** One quiet line for the fasts of Arafah and Ashura ({@link Occasion#fast}), from the evening before. */
    String fast(int which, boolean tomorrow) {
        String day = which == Occasion.ARAFAH ? tr("يوم عرفة", "Arafah", "Arafat", "Arafat") : tr("عاشوراء", "Ashura", "Ashura", "Achoura");
        if (ar) return (tomorrow ? "غدًا " : "اليوم ") + day + "، " + "صيامه سُنّة";
        return day + (tomorrow ? latin(" tomorrow", " mañana", " demain") : latin(" today", " hoy", " aujourd’hui")) + d(" · ") + latin("Sunnah fast", "Ayuno de la sunna", "Jeûne de la sunna");
    }
    String iftarAt() { return ar ? "الإفطار" : "Iftar"; }
    String occasionsRow() { return tr("المناسبات الإسلامية", "Islamic occasions", "Festividades islámicas", "Fêtes islamiques"); }
    String occasionsHelp() {
        return tr("ألوان وتهنئة في الرئيسية: رمضان والعيدان ورأس السنة الهجرية والمولد",
            "Home’s colours in Ramadan, on the Eids and other days",
            "Colores de Inicio en Ramadán, los dos Eid y otras fechas", "Couleurs de l’accueil pendant le Ramadan, les deux Aïds et autres fêtes");
    }
    String[] occasionsChoices() {
        return ar ? new String[] {"إيقاف", "بلا المولد", "الكل"} : new String[] {latin("Off", "No", "Non"),
                latin("No Mawlid", "Sin Mawlid", "Sans Mawlid"),
                latin("All", "Todo", "Toutes")
            };
    }

    // Inputs panel (design/Inputs.dc.html)
    String inputs() { return tr("مصادر الإدخال", "Inputs", "Entradas", "Sources"); }
    String inputSwitch() { return tr("تبديل", "Switch", "Cambiar", "Changer"); }
    /** The panel's first row: the TV's own channels, from its built-in receiver. */
    String inputChannels() { return tr("قنوات التلفاز", "TV channels", "Canales de TV", "Chaînes TV"); }
    String inputOn() { return tr("متصل", "Connected", "Conectada", "Connectée"); }
    String inputsNone() { return tr("لم يُعثر على مصادر إدخال", "No inputs found", "No se han encontrado entradas", "Aucune source trouvée"); }
    String inputsRefresh() { return tr("تحديث القائمة", "Look again", "Volver a buscar", "Relancer la recherche"); }
    String inputFailed() {
        return ar ? "تعذّر فتحه · اضغط OK للمحاولة مجددًا" : d(latin("Couldn’t open it · press OK to try again",
            "No se pudo abrir · pulsa OK para reintentar",
            "Ouverture impossible · appuyez sur OK pour réessayer"));
    }
    String inputOff() { return tr("غير متصل", "Not connected", "Sin conexión", "Déconnectée"); }

    // Screensaver (design/Screensaver.dc.html)
    /**
     * The time left to a prayer, never in seconds: "10:36" from an hour up, then "27 min". It counts as the clock does, so a
     * minute that has begun is still whole. After "بعد", Arabic counts take their proper forms: دقيقة واحدة، دقيقتين،
     * ٣–١٠ دقائق، ١١+ دقيقة.
     */
    String left(long seconds) {
        long m = Math.max(1, (seconds + 59) / 60);
        if (m >= 60) return d(String.format(java.util.Locale.US, "%d:%02d", m / 60, m % 60));
        if (!ar) return d(m + " min");
        return m == 1 ? "دقيقة واحدة" : m == 2 ? "دقيقتين" : d(m + (m <= 10 ? " دقائق" : " دقيقة"));
    }

    // Reminder and call to prayer (design/Home.dc.html approach/now, design/ApproachVideo.dc.html)
    String apLabel() { return tr("اقتربت الصلاة", "PRAYER APPROACHING", "SE ACERCA LA ORACIÓN", "PRIÈRE IMMINENTE"); }
    /** "Asr in 13 minutes". */
    String apTitle(String prayer, long seconds) {
        String left = left(seconds);
        return prayer + " " + in(left.equals(d("1 min")) ? d(latin("1 minute", "1 minuto", "1 minute")) : left.replace(" min", latin(" minutes", " minutos", " minutes")));
    }
    String apOk() { return tr("حسنًا", "Got it", "Entendido", "Compris"); }
    String nowLabel() { return tr("حان الآن وقت صلاة", "IT'S TIME FOR", "ES LA HORA DE", "C’EST L’HEURE DE"); }
    String play() { return tr("تشغيل الأذان", "Play adhan", "Reproducir adhan", "Écouter l’adhan"); }
    String stop() { return tr("إيقاف الأذان", "Stop adhan", "Detener adhan", "Arrêter l’adhan"); }
    String dismiss() { return tr("إغلاق", "Close", "Cerrar", "Fermer"); }
    // Radio: Home's card and panel, the screen-off view, the screensaver line and the Settings section.
    String audioTitle(boolean reciter) {
        if (reciter) return tr("القرآن الكريم", "Quran", "Corán", "Coran");
        return ar ? "الإذاعة" : "Radio";
    }
    String sourceRow(boolean reciter) { return reciter ? tr("تلاوة متواصلة", "Non-stop", "Sin pausa", "En continu") : stationRow(); }
    String sourceLong(boolean reciter) {
        return reciter ? tr("تلاوة متواصلة", "Non-stop recitation", "Recitación continua", "Récitation en continu") : tr("محطة الإذاعة", "Radio station", "Emisora de radio", "Station de radio");
    }
    String reciterHelp() {
        return tr("قارئ واحد ليل نهار، لبطاقة القرآن في الرئيسية",
            "One reciter, day and night, for the Quran card on Home",
            "Un recitador día y noche en la tarjeta del Corán de Inicio", "Un récitateur jour et nuit sur la carte Coran de l’accueil");
    }
    String stationHelp() {
        return tr("لبطاقة الإذاعة في الرئيسية",
            "For the Radio card on Home", "Para la tarjeta de radio de Inicio", "Pour la carte Radio de l’accueil");
    }
    String playingRow(int state) {
        switch (state) {
            case Radio.PLAYING: return tr("يعمل الآن", "Playing now", "En reproducción", "En cours");
            case Radio.OFF: return tr("لا شيء يعمل الآن", "Nothing is playing", "Sin reproducción", "Aucune lecture en cours");
            default: return radioStatus(state);
        }
    }
    String station(Radio.Station s) {
        if (ar) return d(s.ar);
        if (!es && !fr) return d(s.en);
        if (s.surah != 0) return surah() + " " + Surahs.name(false, s.surah);
        return d(s.en.replace("Holy Quran Radio", latin("Holy Quran Radio", "Radio del Corán", "Radio du Coran"))
            .replace("Shabab FM Quran", latin("Shabab FM Quran", "Shabab FM Corán", "Shabab FM Coran")));
    }
    String stationWhere(Radio.Station s) {
        if (ar) return d(s.whereAr);
        if (!es && !fr) return d(s.whereEn);
        if (s.reciter && s.surah == 0) return latin(s.whereEn, "Recitación continua", "Récitation en continu");
        if (s.id.equals("cairo")) return d(latin(s.whereEn, "El Cairo · 98,2 FM", "Le Caire · 98,2 FM"));
        if (s.id.equals("oman")) return latin(s.whereEn, "Omán · Mascate", "Oman · Mascate");
        return localName(s.whereEn);
    }
    /** A station in a list: its name and place, since several are called إذاعة القرآن الكريم. */
    String stationChoice(Radio.Station s) { return s.reciter && s.surah == 0 ? station(s) : station(s) + sep() + stationWhere(s); }
    String stationRow() { return tr("المحطة", "Station", "Emisora", "Station"); }
    String[] stationGroups() {
        return ar ? new String[] {"إذاعات القرآن الكريم", "القرّاء"} : new String[] {
                latin("Quran radio stations", "Emisoras del Corán", "Radios du Coran"),
                latin("Reciters", "Recitadores", "Récitateurs")
            };
    }
    /** A surah isn't live: it plays, and its connection, not its signal, can fail. */
    String radioStatus(Radio.Station st, int s) {
        if (st.surah == 0) return radioStatus(s);
        if (s == Radio.PLAYING) return tr("تُتلى الآن", "Playing", "Reproduciendo", "Lecture en cours");
        if (s == Radio.RETRYING) return tr("انقطع الاتصال · نعيد المحاولة",
            "Connection lost · retrying", "Sin conexión · reintentando", "Connexion perdue · nouvel essai");
        return radioStatus(s);
    }
    String radioStatus(int s) {
        switch (s) {
            case Radio.PLAYING: return tr("على الهواء", "On air", "En directo", "En direct");
            case Radio.CONNECTING: return tr("جارٍ الاتصال…", "Connecting…", "Conectando…", "Connexion…");
            case Radio.RETRYING: return tr("انقطع البث · نعيد المحاولة",
                "Signal lost · retrying", "Sin señal · reintentando", "Signal perdu · nouvel essai");
            case Radio.PAUSED: return tr("متوقفة للأذان", "Paused for the adhan", "En pausa por el adhan", "En pause pour l’adhan");
            default: return tr("متوقفة", "Off", "Detenida", "À l’arrêt");
        }
    }
    /** A surah left halfway. */
    String radioResume() { return tr("متابعة", "Resume", "Reanudar", "Reprendre"); }
    String radioContinue(String at) { return radioResume() + tr(" من ", " at ", " desde ", " à ") + d(at); }
    String surah() { return tr("سورة", "Surah", "Sura", "Sourate"); }
    String surahPick() { return tr("اختر سورة", "Choose a surah", "Elegir sura", "Choisir une sourate"); }
    String surahItem(int n) { return d(n + "   ") + Surahs.name(ar, n); }
    String surahBy(int n) {
        return tr("سورة ", "Surah ", "Sura ", "Sourate ") + Surahs.name(ar, n) + tr(": بصوت من؟", ": recited by whom?", ". ¿Qué recitador prefieres?", " · Quel récitateur ?");
    }
    String surahReciter(int i) { return Surahs.RECITERS[i][ar ? 1 : 2]; }
    String surahRow() { return tr("القرآن سورة سورة", "Quran by surah", "Corán por suras", "Coran par sourate"); }
    String surahHelp() {
        return tr("لبطاقة القرآن · تتوالى السور من حيث توقفت",
            "For the Quran card · one surah after another, from where you stopped",
            "Una sura tras otra desde donde lo dejaste", "Une sourate après l’autre, là où vous en étiez");
    }
    String surahNone() { return tr("غير مختارة", "Not chosen", "Sin elegir", "Aucun choix"); }
    String kahfNote() { return tr("استمع إلى سورة الكهف", "Listen to Surat Al-Kahf", "Escuchar la sura Al-Kahf", "Écouter la sourate Al-Kahf"); }
    String radioPlay() { return tr("تشغيل", "Play", "Reproducir", "Écouter"); }
    String radioStop() { return tr("إيقاف", "Stop", "Parar", "Arrêter"); }
    String screenOff() { return tr("إطفاء الشاشة", "Turn screen off", "Apagar pantalla", "Éteindre l’écran"); }
    String playDark() { return tr("صوت بلا صورة", "Play, screen off", "Solo audio", "Écran éteint"); }
    String radioNote() {
        return d(tr("يستمر الصوت على الشاشة الرئيسية وشاشة التوقف ويتوقف عند فتح تطبيق آخر",
            "Playback continues on Home and the screensaver and stops when you open another app.",
            "El audio continúa en Inicio y en el salvapantallas. Se detiene al abrir otra aplicación.", "La lecture continue sur l’accueil et l’économiseur d’écran. Elle s’arrête à l’ouverture d’une autre application."));
    }
    String screenOffNote() {
        return tr("الصوت مستمر. اضغط OK لتعود الصورة",
            "The sound goes on. Press OK to bring the picture back",
            "El audio sigue. Pulsa OK para volver a ver la imagen.", "Le son continue. Appuyez sur OK pour rétablir l’image.");
    }
    String hintClose() { return tr("رجوع  إغلاق", "Back  Close", "Atrás  Cerrar", "Retour  Fermer"); }
    String sectionRadio() { return tr("القرآن والإذاعة", "Quran & radio", "Corán y radio", "Coran et radio"); }
    String afterAdhanRow() { return tr("بعد انتهاء الأذان", "When the adhan ends", "Al terminar el adhan", "À la fin de l’adhan"); }
    String afterAdhanHelp() {
        return tr("القرآن والإذاعة يتوقفان أثناء الأذان",
            "The Quran and radio pause for the adhan",
            "El Corán y la radio se pausan durante el adhan", "Le Coran et la radio s’interrompent pendant l’adhan");
    }
    String[] afterAdhanChoices() {
        return ar ? new String[] {"يستأنفان", "يبقيان متوقفين"} : new String[] {latin("Resume", "Reanudar", "Reprendre"), latin("Stay off", "No reanudar", "Ne pas reprendre")};
    }
    String radioDarkRow() {
        return tr("إطفاء الشاشة أثناء الاستماع",
            "Screen off while listening", "Apagar pantalla al escuchar", "Éteindre l’écran pendant l’écoute");
    }
    String radioDarkHelp() {
        return tr("من بدء شاشة توقف سكينة تي في · يستمر الصوت",
            "Counted from Sakinah’s screensaver · the sound goes on",
            "Desde que empieza el salvapantallas · el audio continúa", "À partir de l’économiseur d’écran · le son continue");
    }
    String[] radioDarkChoices() {
        return ar ? new String[] {"مع بدئها", "بعدها بـ 15 د", "أبدًا"} : new String[] {
                latin("As it starts", "Al empezar", "Au début"),
                latin("15 min later", "Tras 15 min", "Après 15 min"),
                latin("Never", "Nunca", "Jamais")
            };
    }

    /** The call screen's hint: how it closes by itself (Settings → Reminders); 0 is when the adhan ends. */
    /** The call screen's hint: left until it closes by itself ("9:41"), or null when the adhan's end closes it. */
    String nowHint(String left) {
        String back = tr("رجوع  إغلاق", "Back  Close", "Atrás  Cerrar", "Retour  Fermer");
        if (left == null) return back + "        " + tr("تُغلق وحدها بعد الأذان", "Closes by itself after the adhan", "Se cierra al terminar el adhan", "Fermeture automatique après l’adhan");
        return back + "        " + tr("تُغلق وحدها بعد ", "Closes by itself in ", "Se cierra en ", "Fermeture dans ") + left;
    }
    String mutedTv() { return tr("التلفاز صامت", "The TV is muted", "El televisor está silenciado", "Le téléviseur est en sourdine"); }
    String silencedAll() {
        return tr("كل أصوات الصلاة متوقفة", "All prayer sounds are off", "Sonidos de oración desactivados", "Sons de prière désactivés");
    }
    String adhanFailed() {
        return tr("تعذّر تشغيل الأذان", "The adhan couldn’t be played", "No se pudo reproducir el adhan", "Lecture de l’adhan impossible");
    }
    String retry() { return tr("حاول مجددًا", "Try again", "Reintentar", "Réessayer"); }
    String callCloseRow() { return tr("إغلاق شاشة الأذان", "Close the call screen", "Cerrar pantalla del adhan", "Fermer l’écran de l’adhan"); }
    String callCloseHelp() {
        return tr("ثم تعود إلى ما كنت تشاهده",
            "Then back to what you were watching",
            "Volverás a lo que estabas viendo", "Vous retrouverez votre programme");
    }
    /** In the order of the row's minutes: 0 (after the adhan), 1, 5, 10. */
    String[] callCloseChoices() {
        return ar ? new String[] {"بعد الأذان", "1 د", "5 د", "10 د"} : new String[] {
                latin("After adhan", "Tras el adhan", "Après l’adhan"), "1 min", "5 min", "10 min"};
    }
    String voiceRow() { return tr("صوت الأذان", "Adhan voice", "Voz del adhan", "Voix de l’adhan"); }
    String voiceHelp() {
        return tr("لكل الصلوات عدا الفجر", "Every prayer but Fajr", "Todas las oraciones salvo el Fajr", "Toutes les prières sauf le Fajr");
    }
    String fajrVoiceRow() { return tr("أذان الفجر", "Fajr adhan", "Adhan del Fajr", "Adhan du Fajr"); }
    String fajrVoiceHelp() {
        return tr("يُفضَّل أذان فيه «الصلاة خير من النوم»",
            "Best with “prayer is better than sleep”",
            "Mejor con «La oración es mejor que el sueño»", "De préférence avec « La prière vaut mieux que le sommeil »");
    }

    // All apps (design/AllApps.dc.html)
    String allTitle() { return tr("كل التطبيقات", "All apps", "Todas las aplicaciones", "Toutes les applis"); }
    String back() { return tr("رجوع", "Back", "Atrás", "Retour"); }
    /** "Asr in", followed by the countdown. */
    String chip(String prayer) { return ar ? prayer + " بعد" : prayer + latin(" in", " en", " dans"); }
    /** Under the focused app's name: what holding OK does, or that it can't be removed. */
    String holdUninstall() {
        return tr("اضغط مطولًا على OK لإلغاء التثبيت", "Hold OK to uninstall", "Mantén OK para desinstalar", "Maintenez OK pour désinstaller");
    }
    String builtIn() { return tr("من تطبيقات التلفاز", "Part of the TV", "Aplicación del televisor", "Intégrée au téléviseur"); }
    String hintOpen() { return tr("OK  فتح", "OK  Open", "OK  Abrir", "OK  Ouvrir"); }
    String mostUsed() { return tr("الأكثر استخدامًا أولًا", "Most used first", "Más usadas primero", "Les plus utilisées d’abord"); }
    String appOfTv() { return tr("نسخة التلفاز", "The TV’s own", "Del televisor", "Du téléviseur"); }
    String uninstallAsk(String app) { return ar ? "إلغاء تثبيت " + app + "؟" : latin("Uninstall ", "¿Desinstalar ", "Désinstaller ") + app + "?"; }
    String uninstallNote() {
        return tr("سيطلب التلفاز تأكيدًا أخيرًا",
            "The TV asks once more before it goes",
            "El televisor te pedirá confirmación", "Le téléviseur demandera confirmation");
    }
    String uninstall() { return tr("إلغاء تثبيت التطبيق", "Uninstall", "Desinstalar", "Désinstaller"); }
    String cancel() { return tr("إلغاء", "Cancel", "Cancelar", "Annuler"); }

    // Prayer day (design/PrayerDay.dc.html)
    String dayTitle() { return tr("مواقيت اليوم", "Today's prayers", "Oraciones de hoy", "Prières du jour"); }
    String home() { return tr("الرئيسية", "Home", "Inicio", "Accueil"); }
    String school(Madhab m) {
        if (m == Madhab.HANAFI) return tr("العصر: الحنفي", "Asr: Hanafi", "Asr hanafí", "Asr hanafite");
        return tr("العصر: الجمهور (شافعي)", "Asr: standard (Shafi‘i)", "Asr estándar (shafií)", "Asr standard (chaféite)");
    }

    String hanafi() { return tr("(الحنفي)", "(Hanafi)", "(hanafí)", "(hanafite)"); }
    String methodUsual(String method, String city) {
        return method + sep() + (ar ? "المعتاد في " + city : latin("usual in ", "habitual en ", "habituel à ") + city);
    }
    /** A name short enough for a line of times. */
    String methodShort(Method m) {
        switch (m.id) {
            case "KARACHI": return ar ? "كراتشي" : "Karachi";
            case "OMAN_AWQAF": return tr("أوقاف عُمان", "Awqaf, Oman", "Awqaf de Omán", "Awqaf d’Oman");
            case "MOROCCO_HABOUS": return tr("أوقاف المغرب", "Habous, Morocco", "Habús de Marruecos", "Habous du Maroc");
            case "UMM_AL_QURA": return ar ? "أم القرى" : "Umm al-Qura";
            case "NORTH_AMERICA": return "ISNA";
            case "EGYPTIAN": return tr("الهيئة المصرية", "Egyptian Authority", "Autoridad egipcia", "Autorité égyptienne");
            default: return methodName(m);
        }
    }

    String methodName(Method m) {
        switch (m.id) {
            case "UMM_AL_QURA": return tr("أم القرى، مكة المكرمة", "Umm al-Qura, Makkah", "Umm al-Qura, La Meca", "Umm al-Qura, La Mecque");
            case "MUSLIM_WORLD_LEAGUE": return tr("رابطة العالم الإسلامي", "Muslim World League", "Liga del Mundo Islámico", "Ligue islamique mondiale");
            case "KARACHI": return tr("جامعة العلوم الإسلامية، كراتشي",
                "University of Islamic Sciences, Karachi",
                "Universidad de Ciencias Islámicas de Karachi", "Université des sciences islamiques de Karachi");
            case "DUBAI": return tr("دبي", "Dubai", "Dubái", "Dubaï");
            case "KUWAIT": return tr("الكويت", "Kuwait", "Kuwait", "Koweït");
            case "QATAR": return tr("قطر", "Qatar", "Catar", "Qatar");
            case "NORTH_AMERICA": return tr("الجمعية الإسلامية لأمريكا الشمالية",
                "ISNA, North America", "ISNA, Norteamérica", "ISNA, Amérique du Nord");
            case "MOON_SIGHTING_COMMITTEE": return tr("لجنة رؤية الهلال", "Moonsighting Committee", "Comité de observación de la Luna", "Comité d’observation du croissant lunaire");
            case "SINGAPORE": return tr("سنغافورة", "Singapore", "Singapur", "Singapour");
            case "OMAN_AWQAF": return tr("وزارة الأوقاف والشؤون الدينية، سلطنة عُمان",
                "Ministry of Awqaf, Oman", "Ministerio de Awqaf de Omán", "Ministère des Awqaf d’Oman");
            case "MOROCCO_HABOUS": return tr("وزارة الأوقاف والشؤون الإسلامية، المملكة المغربية",
                "Ministry of Habous, Morocco", "Ministerio de Habús de Marruecos", "Ministère des Habous du Maroc");
            default: return tr("الهيئة المصرية العامة للمساحة",
                "Egyptian General Authority of Survey",
                "Autoridad General de Topografía de Egipto", "Autorité générale égyptienne de topographie");
        }
    }

    /**
     * "Fajr angle 19.5° · Isha 17.5°", or Isha as minutes after Maghrib where the method fixes it that way, and
     * the minutes a method adds to Dhuhr, Asr and Maghrib where it does.
     */
    String methodAngles(Method m) {
        CalculationParameters p = m.parameters();
        String fajr = tr("زاوية الفجر ", "Fajr angle ", "Ángulo del Fajr ", "Angle du Fajr ") + trim(p.fajrAngle) + "°";
        String isha = p.ishaInterval > 0
            ? (ar ? "العشاء بعد المغرب بـ " + p.ishaInterval + " دقيقة" : "Isha " + p.ishaInterval + latin(" min after Maghrib", " min después del Maghrib", " min après le Maghrib"))
                // PrayerDay makes Umm al-Qura's 120 in Ramadan.
                + (m == Method.UMM_AL_QURA ? tr(" (120 في رمضان)", " (120 in Ramadan)", " (120 en Ramadán)", " (120 pendant le Ramadan)") : "")
            : (ar ? "العشاء " : "Isha ") + trim(p.ishaAngle) + "°";
        int plus = m.dayAdjustment();
        String extra = m == Method.MOROCCO_HABOUS
            ? tr(" · الظهر +5 دقائق · أفق كل مدينة",
                " · Dhuhr +5 min · each city's horizon",
                " · Dhuhr +5 min · horizonte local", " · Dhuhr +5 min · horizon local")
            : plus == 0 ? ""
            : ar ? " · +" + plus + (plus == 1 ? " دقيقة" : " دقائق") + " للظهر والعصر والمغرب" : latin(" · Dhuhr, Asr and Maghrib +",
                " · Dhuhr, Asr y Maghrib +", " · Dhuhr, Asr et Maghrib +") + plus + " min";
        return d(fajr + " · " + isha + extra);
    }

    private static String trim(double v) {
        return v == Math.rint(v) ? String.valueOf((int) v) : String.valueOf(v);
    }

    // Settings (design/Settings.dc.html)
    String sectionPrayer() { return tr("مواقيت الصلاة", "Prayer times", "Horarios de oración", "Horaires de prière"); }
    String sectionAdjust() { return tr("تعديل المواقيت", "Adjust the times", "Ajustar horarios", "Ajuster les horaires"); }
    /** A time's adjustment between its − and + buttons: "+2", "0", "-3" (minutes). */
    String minutesSigned(int n) {
        // Left-to-right embedding: in an Arabic line the sign would otherwise land after the number ("2+").
        return "\u202A" + d(n > 0 ? "+" + n : String.valueOf(n)) + "\u202C";
    }
    /** Under each time's name: what it is with the adjustment (Fajr is tomorrow's after Isha), and what the buttons do. */
    String adjustTimeHelp(String before, String after, boolean tomorrow) {
        String day = tomorrow ? tr("غدًا ", "Tomorrow ", "Mañana ", "Demain ") : tr("اليوم ", "Today ", "Hoy ", "Aujourd’hui ");
        // Isolated, so the arrow keeps pointing from the old time to the new one in an Arabic line.
        return day + (before.equals(after) ? after : before + (ar ? " ← " : " → ") + after);
    }
    String sectionReminders() { return tr("التذكير قبل الصلاة", "Reminders", "Avisos", "Rappels"); }
    String sectionAdhan() { return tr("الأذان والصوت", "Adhan & sound", "Adhan y sonido", "Adhan et son"); }
    String sectionDisplay() { return tr("الشكل واللغة", "Look & language", "Aspecto e idioma", "Affichage et langue"); }
    String sectionDevice() { return tr("هذا التلفاز", "This TV", "Este televisor", "Ce téléviseur"); }
    String sectionNews() { return tr("التحديثات", "Updates", "Actualizaciones", "Mises à jour"); }
    /** A release's heading on the What's new page: «سكينة تي في 0.5» / "Sakinah TV 0.5", in the chosen digits. */
    String newsVersion(String version) {
        return (ar ? "سكينة تي في " : "Sakinah TV ") + version(version);
    }
    /** A version number in the chosen digits, with the Arabic decimal mark beside Eastern digits. */
    String version(String v) { return eastern ? d(v).replace('.', '٫') : v; }
    /**
     * Settings → What's new, newest release first: each group is a version (its heading, newsVersion), then a few
     * short lines, the same lines in the same order in every language. Each line goes through d(), so its numbers
     * follow the digits setting. Each release puts its group on top (gh.md, release step 3).
     */
    String[][] news() {
        if (ar) return new String[][] {
            {"1.0.1",
                "شاشة الأذان تُغلق وحدها بعد انتهاء الأذان افتراضيًا",
                "رابط دعم المشروع على الرئيسية وفي الإعدادات وصفحة التثبيت"},
            {"1.0",
                "شكل جديد كليًا: قبة واحدة في كل الشاشات بألوان السماء في كل ساعة",
                "نافذة الصلاة القادمة تريك كل يوم بلدًا مسلمًا، من 14 بلدًا",
                "شاشة توقف بمعالم العالم الإسلامي",
                "القرآن الكريم سورة سورة، وأذكار الصباح والمساء",
                "الطقس والإذاعة في الرئيسية، والتطبيقات بحسب استخدامك",
                "تنبيه حين يصدر تحديث، وتثبيته بضغطة واحدة"},
        };
        return new String[][] {
            {"1.0.1",
                latin("The call screen now closes when the adhan ends by default",
                    "La pantalla del adhan se cierra al terminar la llamada de forma predeterminada",
                    "Par défaut, l’écran de l’adhan se ferme à la fin de l’appel"),
                latin("A link to support the project on Home, in Settings and on the install page",
                    "Enlace para apoyar el proyecto en Inicio, en Ajustes y en la página de instalación",
                    "Lien de soutien sur l’accueil, dans les paramètres et sur la page d’installation")
            },
            {"1.0",
                latin("A new look throughout: one dome on every screen, in the colours of the hour's sky",
                    "Una cúpula en cada pantalla con los colores del cielo a cada hora",
                    "Une coupole sur chaque écran aux couleurs du ciel au fil des heures"),
                latin("The next prayer's window shows a Muslim country each day, from a set of 14",
                    "La ventana de la próxima oración muestra un país musulmán cada día entre 14",
                    "La fenêtre de la prochaine prière présente chaque jour un des 14 pays musulmans"),
                latin("A screensaver of landmarks across the Muslim world",
                    "Salvapantallas con monumentos del mundo islámico",
                    "Un économiseur d’écran avec des monuments du monde musulman"),
                latin("The Quran surah by surah, and the morning and evening adhkar",
                    "El Corán por suras y los adhkar de la mañana y la tarde",
                    "Le Coran sourate par sourate et les adhkar du matin et du soir"),
                latin("Weather and radio on Home, and apps ordered by how much you use them",
                    "El tiempo y la radio en Inicio, con las aplicaciones ordenadas por uso",
                    "Météo et radio sur l’accueil et applications triées par fréquence d’utilisation"),
                latin("A note when an update is out, installed with one press",
                    "Aviso cuando hay una actualización disponible",
                    "Un avis dès qu’une mise à jour est disponible")},
        };
    }
    String adjustReset() {
        return tr("إعادة كل المواقيت كما حُسبت",
            "Back to the calculated times", "Restaurar horarios calculados", "Rétablir les horaires calculés");
    }
    String adjustResetHelp(boolean any) {
        return any ? tr("يمسح الدقائق المضافة أعلاه",
            "Clears the minutes added above", "Borra los minutos añadidos arriba", "Efface les minutes ajoutées ci-dessus") : tr("لم تُضف دقائق", "No minutes are added", "No se han añadido minutos", "Aucune minute ajoutée");
    }
    String reset() { return tr("إعادة", "Reset", "Restablecer", "Réinitialiser"); }
    String preview() {
        return tr("العصر اليوم بهذه الإعدادات",
            "Asr today with these settings", "Asr hoy con estos ajustes", "Asr aujourd’hui avec ces réglages");
    }
    String location() { return tr("الموقع", "Location", "Ubicación", "Lieu"); }
    String country() { return tr("الدولة", "Country", "País", "Pays"); }
    String region() { return tr("المنطقة", "Region", "Región", "Région"); }
    /** Location's first step, in the order of Prefs.REGIONS. */
    String[] regions() {
        return ar ? new String[] {"الدول العربية", "آسيا", "أوروبا", "الأمريكتان", "أفريقيا", "أوقيانوسيا"}
            : new String[] {
                latin("Arab world", "Mundo árabe", "Monde arabe"),
                latin("Asia", "Asia", "Asie"),
                latin("Europe", "Europa", "Europe"),
                latin("Americas", "América", "Amériques"),
                latin("Africa", "África", "Afrique"),
                latin("Oceania", "Oceanía", "Océanie")
            };
    }
    String locationHelp(double lat, double lng) {
        String ns = lat >= 0 ? (ar ? "ش" : "N") : (ar ? "ج" : "S");
        String ew = lng >= 0 ? (ar ? "ق" : "E") : tr("غ", "W", "O", "O");
        return d(String.format(java.util.Locale.US, "%.2f° %s · %.2f° %s", Math.abs(lat), ns, Math.abs(lng), ew)
            + tr(" · يُختار من القائمة", " · chosen from the list", " · elegida de la lista", " · lieu choisi dans la liste"));
    }
    String place(String city, String country) { return city + (ar ? "، " : ", ") + country; }
    String method() { return tr("طريقة الحساب", "Calculation method", "Método de cálculo", "Méthode de calcul"); }
    String asrSchool() { return tr("مذهب العصر", "Asr school", "Escuela del Asr", "École pour Asr"); }
    String asrSchoolHelp(String asr) {
        return (ar ? "يغيّر العصر فقط · اليوم " : d(latin("Only changes Asr · today ",
            "Solo cambia el Asr · hoy ", "Seul Asr change · aujourd’hui "))) + asr;
    }
    String[] asrSchools() {
        return ar ? new String[] {"الجمهور", "الحنفي"} : new String[] {latin("Standard", "Estándar", "Standard"), latin("Hanafi", "Hanafí", "Hanafite")};
    }
    String hijriAdjust() { return tr("تعديل التاريخ الهجري", "Hijri date adjustment", "Ajustar fecha de la Hégira", "Ajuster la date hégirienne"); }
    String hijriToday(String date) { return tr("اليوم: ", "Today: ", "Hoy, ", "Aujourd’hui, ") + date; }
    String days(int n) {
        String sign = n > 0 ? "+" : "";
        if (!ar) return d(sign + n + (Math.abs(n) == 1 ? latin(" day", " día", " jour") : latin(" days", " días", " jours")));
        return d(sign + n + (Math.abs(n) == 2 ? " يومان" : " يوم"));
    }
    String roomRow() { return roomTitle(); }
    String roomHelp() {
        return tr("لمعرفة القبلة بالنسبة لمكان جلوسك",
            "So the Qibla is shown from where you sit",
            "Muestra la alquibla desde donde estás sentado", "Indique la qibla depuis votre place");
    }
    String notSet() { return tr("لم يُحدَّد", "Not set", "Sin definir", "Non défini"); }
    String remind() { return tr("التنبيه قبل الصلاة", "Remind me before prayer", "Avisar antes de la oración", "Rappel avant la prière"); }
    String remindHelp() {
        return tr("على الرئيسية وفوق الفيديو",
            "On Home and over video", "En Inicio y sobre los vídeos", "Sur l’accueil et par-dessus les vidéos");
    }
    String[] remindChoices() {
        return ar ? new String[] {"5 د", "10 د", "15 د", "20 د", "30 د", "إيقاف"}
                  : new String[] {"5 min", "10 min", "15 min", "20 min", "30 min", latin("Off", "No", "Non")};
    }
    String remindVoiceRow() { return tr("تذكير صوتي", "Spoken reminder", "Aviso de voz", "Rappel vocal"); }
    String remindVoiceHelp() {
        return tr("«اقترب موعد صلاة …» مع التذكير",
            "Says «اقترب موعد صلاة …» with the reminder",
            "El aviso dice «اقترب موعد صلاة …»", "Le rappel annonce «اقترب موعد صلاة …»");
    }
    // What is heard at each prayer (Settings → Adhan & sound, and each row of Prayer day)
    String silenceRow() { return tr("إيقاف كل أصوات الصلاة", "Silence all prayer sounds", "Silenciar todas las oraciones", "Couper les sons de prière"); }
    String silenceHelp() {
        return tr("تبقى التنبيهات وشاشة الأذان، بلا صوت",
            "Reminders and the call still show, without sound",
            "Los avisos y el adhan siguen visibles sin sonido", "Les rappels et l’adhan restent visibles sans son");
    }
    String silencedHere() {
        return tr("متوقف: كل أصوات الصلاة متوقفة",
            "Off: all prayer sounds are silenced",
            "Todos los sonidos de oración están desactivados", "Tous les sons de prière sont désactivés");
    }
    String beginsRow() { return tr("عند دخول الوقت", "When a prayer begins", "Al empezar la oración", "Au début de la prière"); }
    String beginsHelp() { return tr("لكل الصلوات", "For every prayer", "Para todas las oraciones", "Pour toutes les prières"); }
    String beginsMixed() {
        return tr("مختلف بين الصلوات؛ تجده في «مواقيت اليوم»",
            "Set per prayer, in Today & Qibla", "Por oración en Hoy y alquibla", "Par prière dans Aujourd’hui et qibla");
    }
    String[] sounds() {
        return ar ? new String[] {"الأذان كاملًا", "إعلان الوقت", "بلا صوت"} : new String[] {
                latin("Full adhan", "Adhan completo", "Adhan complet"),
                latin("Spoken time", "Anuncio", "Annonce"),
                latin("Silent", "Silencio", "Silence")
            };
    }
    String[] soundChoices() {
        return ar ? new String[] {"الأذان كاملًا\nشاشة الأذان والصوت فوق أي شيء يُعرض",
            "إعلان الوقت\n«حان الآن موعد صلاة …» دون شاشة", "بلا صوت\nلا شاشة ولا صوت؛ يبقى التذكير قبل الصلاة"}
            : new String[] {
                latin("Full adhan\nThe call screen and the adhan, over whatever is on",
                "Adhan completo\nPantalla y sonido del adhan sobre lo que estés viendo",
                "Adhan complet\nÉcran et son de l’adhan par-dessus votre programme"),
                latin("Spoken time\nOnly «حان الآن موعد صلاة …», no screen",
            "Anuncio\nSolo «حان الآن موعد صلاة …», sin pantalla",
            "Annonce\nUniquement «حان الآن موعد صلاة …», sans écran"),
                latin("Silent\nNo screen and no sound; the reminder before it stays",
                "Silencio\nSin pantalla ni sonido. Se mantiene el aviso previo",
                "Silence\nNi écran ni son. Le rappel préalable reste actif")
            };
    }
    String soundWhy() {
        return tr("ماذا يحدث عند دخول وقت هذه الصلاة؟",
            "What happens when this prayer begins?",
            "¿Qué ocurre al empezar esta oración?", "Que se passe-t-il au début de cette prière ?");
    }
    String soundFor() { return tr("صوت هذه الصلاة", "Sound for this prayer", "Sonido de esta oración", "Son de cette prière"); }
    String soundWaits() { return tr("بانتظار اختيار المدينة", "Waits for your city", "Elige tu ciudad", "Choisissez votre ville"); }
    String sunriseNote() {
        return ar ? "ينتهي وقت الفجر · لا أذان له" : d(latin("Fajr ends · no adhan", "Fin del Fajr · sin adhan", "Fin du Fajr · sans adhan"));
    }
    String mutedRow() { return tr("إذا كان التلفاز صامتًا", "When the TV is muted", "Con el televisor silenciado", "Si le téléviseur est en sourdine"); }
    String mutedHelp() {
        return tr("مستوى الأذان حينها، ثم يعود كما كان",
            "How loud the adhan is then; it goes back after",
            "Volumen del adhan. Después se restaura el anterior", "Volume de l’adhan avant le retour au niveau précédent");
    }
    String mutedSample() { return tr("هذا هو المستوى…", "This is how loud it would be…", "Así sonaría…", "Voici le volume choisi…"); }
    String[] mutedChoices() {
        return ar ? new String[] {"يبقى صامتًا", "10٪", "20٪", "35٪"} : new String[] {
                latin("Stay silent", "Silencio", "Silence"), "10%", "20%", "35%"};
    }
    String mutedNow() { return tr("التلفاز صامت الآن", "the TV is muted now", "televisor silenciado", "téléviseur en sourdine"); }
    /** "Next sound: Isha, 7:24 PM, full adhan". */
    String soundNext(String prayer, String time, int kind) {
        String what = kind == Reminders.Sound.REMINDER ? tr("تذكير صوتي", "spoken reminder", "aviso de voz", "rappel vocal") : kind == Prefs.FULL ? tr("الأذان كاملًا", "full adhan", "adhan completo", "adhan complet")
            : tr("إعلان الوقت", "spoken time", "anuncio", "annonce");
        return d(ar ? "الصوت القادم: " + prayer + " " + time + "، " + what : latin("Next sound: ", "Próximo sonido, ", "Prochain son, ") + prayer + latin(" at ", " a las ", " à ") + time + ", " + what);
    }
    String soundNone() {
        return tr("لن يُسمع شيء: كل الصلوات بلا صوت",
            "Nothing will be heard: every prayer is silent",
            "Todas las oraciones están en silencio", "Toutes les prières sont silencieuses");
    }
    String soundSilenced() {
        return tr("لن يُسمع شيء: أصوات الصلاة متوقفة",
            "Nothing will be heard: prayer sounds are silenced",
            "Los sonidos de oración están desactivados", "Les sons de prière sont désactivés");
    }
    String soundNoCity() {
        return tr("لن يُسمع شيء حتى تختار مدينتك",
            "Nothing will be heard until you choose your city",
            "No habrá sonido hasta que elijas tu ciudad", "Aucun son avant le choix de votre ville");
    }
    String soundNoService() {
        return tr("لن يُسمع شيء: خدمة التنبيهات متوقفة",
            "Nothing will be heard: the alerts service is off",
            "Sin sonido porque el servicio de avisos está desactivado", "Aucun son, le service de rappels est désactivé");
    }
    String onOff(boolean on) { return ar ? (on ? "مفعّل" : "متوقف") : (on ? latin("On", "Sí", "Oui") : latin("Off", "No", "Non")); }
    /** While a choice or an amount is edited, in the row itself. */
    String hintEditing() {
        return tr("◀▶ تغيير      OK حفظ      رجوع إلغاء",
            "◀▶ Change      OK Save      Back Cancel",
            "◀▶ Cambiar   OK Guardar   Atrás Cancelar", "◀▶ Modifier   OK Valider   Retour Annuler");
    }
    String between(String choice) { return "‹ " + choice + " ›"; }
    String language() { return tr("اللغة", "Language", "Idioma", "Langue"); }
    String languageHelp() {
        return tr("«التلفاز» يتبع لغة التلفاز",
            "“TV” follows the TV's language", "«TV» usa el idioma del televisor", "« TV » suit la langue du téléviseur");
    }
    String[] languages() { return new String[] {ar ? "التلفاز" : "TV", "العربية", "English", "Español", "Français"}; }
    String digits() { return tr("الأرقام", "Digits", "Dígitos", "Chiffres"); }
    String clockRow() { return tr("الساعة", "Clock", "Reloj", "Horloge"); }
    String clockHelp() {
        return tr("«التلفاز» يتبع إعداد الوقت في التلفاز",
            "“TV” follows the TV's time setting", "«TV» usa el formato del televisor", "« TV » suit le format horaire du téléviseur");
    }
    String[] clocks() { return ar ? new String[] {"التلفاز", "12 س", "24 س"} : new String[] {"TV", "12 h", "24 h"}; }
    // Night mode: Settings → Display, and the moon button beside Home's Settings.
    String nightRow() { return tr("الوضع الليلي", "Night mode", "Modo nocturno", "Mode nuit"); }
    String nightHelp() {
        return tr("ألوان أهدأ وأخفت للمشاهدة ليلًا",
            "Calmer, dimmer colours for watching at night",
            "Colores más suaves y tenues para la noche", "Couleurs douces et atténuées pour la nuit");
    }
    String nightOn() { return tr("تشغيل الوضع الليلي", "Night mode on", "Activar modo nocturno", "Activer le mode nuit"); }
    String nightOff() { return tr("إيقاف الوضع الليلي", "Night mode off", "Desactivar modo nocturno", "Désactiver le mode nuit"); }
    String networkRow() { return tr("الشبكة", "Network", "Red", "Réseau"); }
    String networkHelp() {
        return tr("واي فاي وإيثرنت، من إعدادات التلفاز",
            "Wi-Fi and Ethernet, in the TV’s settings",
            "Wi-Fi y Ethernet en los ajustes del televisor", "Wi-Fi et Ethernet dans les paramètres du téléviseur");
    }
    String deviceRow() { return tr("إعدادات التلفاز", "TV settings", "Ajustes del televisor", "Paramètres du téléviseur"); }
    String deviceHelp() {
        return tr("الصورة والصوت والتطبيقات والنظام",
            "Picture, sound, apps and system", "Imagen, sonido, aplicaciones y sistema",
            "Image, son, applications et système");
    }
    // Settings → Device → Sakinah TV updates (Updates): Sakinah TV contacts GitHub on demand or during a weekly check.
    String updateConfirm() {
        return tr("قد يوقف التلفاز التحديث مؤقتًا ويعرض نافذة تأكيد. لإكمال تحديث سكينة تي في، اختر «سماح» أو «تحديث» أو «تثبيت» بجهاز التحكّم.",
            "Your TV may pause the update and show a confirmation window. To finish updating Sakinah TV, use the remote to select Allow, Update or Install.",
            "El televisor puede pausar la actualización y mostrar una ventana de confirmación. Para terminar de actualizar Sakinah TV, elige Permitir, Actualizar o Instalar con el mando.",
            "Le téléviseur peut suspendre la mise à jour et afficher une fenêtre de confirmation. Pour terminer la mise à jour de Sakinah TV, choisissez Autoriser, Mettre à jour ou Installer avec la télécommande.");
    }
    String updateRow() { return tr("تحديث سكينة تي في", "Sakinah TV updates", "Actualizaciones de Sakinah TV", "Mises à jour de Sakinah TV"); }
    String updateHelp(int state, int failure, String current, String latest) {
        String now = version(current);
        switch (state) {
            case Updates.LATEST: return ar ? "الإصدار " + now + " هو الأحدث" : latin("Version ", "Versión ", "Version ") + now + latin(" is the latest", " al día", " à jour");
            case Updates.AVAILABLE: return ar ? "الإصدار " + now + sep() + "الإصدار " + version(latest) + " متاح"
                : latin("Version ", "Versión ", "Version ") + now + sep() + version(latest) + latin(" is out", " disponible", " disponible");
            case Updates.DOWNLOADING:
            case Updates.INSTALLING: return tr("يعود سكينة تي في وحده بعد التثبيت",
                "Sakinah TV comes back by itself once installed",
                "Sakinah TV se abrirá al terminar la instalación", "Sakinah TV redémarrera après l’installation");
            case Updates.NOT_ALLOWED: return tr("يحتاج التلفاز إلى إذنك للتثبيت: اضغط OK",
                "The TV needs your permission to install it: press OK",
                "Pulsa OK para autorizar la instalación en el televisor", "Appuyez sur OK pour autoriser l’installation sur le téléviseur");
            case Updates.FAILED:
                if (failure == Updates.OFFLINE) return tr("التلفاز غير متصل، أو تعذّر الوصول إلى GitHub",
                    "The TV is offline, or GitHub can’t be reached",
                    "Sin conexión a Internet o a GitHub", "Téléviseur hors ligne ou GitHub inaccessible");
                if (failure == Updates.NO_RELEASE) return tr("لم يُنشر إصدار بعد", "No release has been published yet", "Aún no se ha publicado ninguna versión",
                    "Aucune version publiée pour le moment");
                if (failure == Updates.CANCELLED) return tr("أُلغي التثبيت، ولم يتغيّر شيء",
                    "The install was cancelled; nothing changed",
                    "Instalación cancelada. No se ha cambiado nada.", "Installation annulée. Aucun changement.");
                if (failure == Updates.DOWNLOAD) return tr("انقطع التنزيل", "The download stopped", "Se interrumpió la descarga", "Téléchargement interrompu");
                return tr("رفض التلفاز تثبيت التحديث",
                    "The TV refused the update", "El televisor rechazó la actualización",
                    "Le téléviseur a refusé la mise à jour");
            default: return ar ? "الإصدار " + now + sep() + "اضغط OK للبحث عن إصدار أحدث"
                : latin("Version ", "Versión ", "Version ") + now + sep() + latin("press OK to look for a newer one",
                    "pulsa OK para buscar actualizaciones",
                    "appuyez sur OK pour chercher une mise à jour");
        }
    }
    String updateValue(int state, int percent, String latest) {
        switch (state) {
            case Updates.CHECKING: return tr("جارٍ التحقّق…", "Checking…", "Comprobando…", "Vérification…");
            case Updates.LATEST: return tr("محدَّث", "Up to date", "Al día", "À jour");
            case Updates.AVAILABLE: return ar ? "تحديث إلى " + version(latest) : latin("Update to ", "Actualizar a ", "Mettre à jour vers ") + version(latest);
            case Updates.DOWNLOADING: return d(tr("جارٍ التنزيل ", "Downloading ", "Descargando ", "Téléchargement ") + percent) + (eastern ? "٪" : "%");
            case Updates.INSTALLING: return tr("جارٍ التثبيت…", "Installing…", "Instalando…", "Installation…");
            case Updates.FAILED:
            case Updates.NOT_ALLOWED: return tr("حاول مجددًا", "Try again", "Reintentar", "Réessayer");
            default: return tr("تحقّق", "Check", "Comprobar", "Vérifier");
        }
    }
    String hintMove() { return tr("▲▼  تنقل", "▲▼  Move", "▲▼  Mover", "▲▼  Naviguer"); }
    String hintChange() { return tr("◀▶  تغيير القيمة", "◀▶  Change value", "◀▶  Cambiar valor", "◀▶  Modifier la valeur"); }
    String hintChoose() { return tr("OK  اختيار", "OK  Choose", "OK  Elegir", "OK  Choisir"); }
    String hintBackMenu() { return tr("رجوع  القائمة", "Back  Menu", "Atrás  Menú", "Retour  Menu"); }
    String hintEdit() { return tr("OK  تعديل", "OK  Edit", "OK  Editar", "OK  Modifier"); }
    String hintSwitch() { return tr("OK  تشغيل/إيقاف", "OK  On/Off", "OK  Sí/No", "OK  Oui/Non"); }
    String hintSave() { return tr("OK  حفظ", "OK  Save", "OK  Guardar", "OK  Valider"); }
    String hintBackCancel() { return tr("رجوع  إلغاء", "Back  Cancel", "Atrás  Cancelar", "Retour  Annuler"); }
    String saved() { return tr("✓  تم الحفظ", "✓  Saved", "✓  Guardado", "✓  Enregistré"); }
    String qibla() { return tr("القبلة", "QIBLA", "ALQUIBLA", "QIBLA"); }
    String north() { return tr("الشمال ▲", "▲ North", "▲ Norte", "▲ Nord"); }
    String qiblaHint() {
        return tr("وجّه الشمال على البوصلة نحو الشمال الحقيقي",
            "Line up the compass north with true north",
            "Alinea el norte de la brújula con el norte geográfico", "Alignez le nord de la boussole sur le nord géographique");
    }
    String hintBackHome() { return tr("رجوع  الرئيسية", "Back  Home", "Atrás  Inicio", "Retour  Accueil"); }
    String rowNow() { return tr("الآن", "now", "ahora", "maintenant"); }
    /** Sunrise is masculine in Arabic (الشروق مضى); the prayers are feminine (الصلاة مضت). */
    String passed(boolean sunrise) { return ar ? (sunrise ? "مضى" : "مضت") : latin("passed", "ya pasó", "passé"); }
    String in(String duration) { return d(ar ? "بعد " + duration : latin("in ", "en ", "dans ") + duration); }

    /** "South-east · from Cairo" for a bearing in degrees from true north. */
    String qiblaDirection(double bearing) {
        return octant(bearing) + tr(" · من ", " · from ", " · desde ", " · depuis ") + city();
    }

    String octant(double bearing) {
        String[] names = ar ? new String[] {"شمال", "شمال شرق", "شرق", "جنوب شرق", "جنوب", "جنوب غرب", "غرب", "شمال غرب"}
                            : new String[] {latin("North", "Norte", "Nord"),
                latin("North-east", "Noreste", "Nord-est"),
                latin("East", "Este", "Est"),
                latin("South-east", "Sureste", "Sud-est"),
                latin("South", "Sur", "Sud"),
                latin("South-west", "Suroeste", "Sud-ouest"),
                latin("West", "Oeste", "Ouest"),
                latin("North-west", "Noroeste", "Nord-ouest")
            };
        return names[sector(bearing)];
    }

    /**
     * Where the Qibla is for someone facing the TV, from its angle clockwise from straight ahead. Right and left
     * are the viewer's own, so they never mirror with the layout.
     */
    String qiblaRelative(double clockwise) {
        String[] where = ar
            ? new String[] {"أمامك", "أمامك إلى اليمين", "على يمينك", "خلفك إلى اليمين", "خلفك", "خلفك إلى اليسار", "على يسارك", "أمامك إلى اليسار"}
            : new String[] {
                latin("ahead of you", "delante de ti", "devant vous"),
                latin("ahead, to your right", "delante, a tu derecha", "devant à droite"),
                latin("to your right", "a tu derecha", "à votre droite"),
                latin("behind, to your right", "detrás, a tu derecha", "derrière à droite"),
                latin("behind you", "detrás de ti", "derrière vous"),
                latin("behind, to your left", "detrás, a tu izquierda", "derrière à gauche"),
                latin("to your left", "a tu izquierda", "à votre gauche"),
                latin("ahead, to your left", "delante, a tu izquierda", "devant à gauche")
            };
        return tr("القبلة ", "Qibla is ", "La alquibla está ", "La qibla est ") + where[sector(clockwise)];
    }

    /** "North-west · 320°". */
    String bearingLabel(int degrees) { return d(octant(degrees) + " · " + degrees + "°"); }

    String facingLine(int facing) { return tr("تجلس مواجهًا: ", "You face: ", "Miras hacia el ", "Vous faites face au ") + bearingLabel(facing); }
    String tvMarker() { return ar ? "التلفاز ▲" : "▲ TV"; }
    String roomButton(boolean set) {
        return set ? tr("تغيير اتجاه الغرفة", "Change room direction", "Cambiar orientación de la sala", "Modifier l’orientation")
            : tr("حدّد اتجاه الغرفة", "Set room direction", "Orientar la sala", "Définir l’orientation");
    }
    String roomTitle() { return tr("اتجاه الغرفة", "Room direction", "Orientación de la sala", "Orientation de la pièce"); }
    String roomTip() {
        return d(tr("1.  قف مواجهًا للتلفاز\n2.  افتح البوصلة في هاتفك، وأمسكه مستويًا أمامك\n3.  اضبط الرقم هنا على ما تقرؤه",
            "1.  Stand facing the TV\n2.  Open your phone’s compass and hold it flat in front of you\n3.  Set the number here to what it reads",
            "1.  Ponte frente al televisor\n2.  Abre la brújula del móvil y mantenlo horizontal ante ti\n3.  Introduce aquí el número que indique", "1.  Placez-vous face au téléviseur\n2.  Ouvrez la boussole du téléphone et tenez-le à plat devant vous\n3.  Reportez ici le nombre affiché"));
    }
    String roomPreview() {
        return tr("أدخل قراءة البوصلة", "Enter your compass reading", "Introduce la lectura de la brújula", "Entrez la valeur de la boussole");
    }
    /** ready: there is a reading to save. */
    String roomKeys(boolean ready) {
        return d(ar ? "◀ ▶  5°     ▲ ▼  45°     " + (ready ? "OK  حفظ الاتجاه     " : "") + "رجوع  إلغاء"
                    : "◀ ▶  5°     ▲ ▼  45°     " + (ready ? latin("OK  Save direction     ", "OK  Guardar rumbo     ", "OK  Valider la direction     ") : "") + latin("Back  Cancel", "Atrás  Cancelar", "Retour  Annuler"));
    }
    String hintQibla() { return tr("◀  القبلة", "▶  Qibla", "▶  Alquibla", "▶  Qibla"); }
    String hintTimes() { return tr("▶  المواقيت", "◀  Times", "◀  Horarios", "◀  Horaires"); }

    private static int sector(double degrees) {
        return (int) Math.round(((degrees % 360) + 360) % 360 / 45) % 8;
    }

    /** Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha. */
    String[] prayerNames() {
        return ar ? new String[] {"الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء"}
                  : new String[] {"Fajr", latin("Sunrise", "Amanecer", "Lever"), "Dhuhr", "Asr", "Maghrib", "Isha"};
    }

    String[] hijriMonths() {
        return ar ? new String[] {"محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
                                  "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"}
                  : new String[] {"Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Jumada al-Ula",
                                  "Jumada al-Akhirah", "Rajab", "Sha'ban", latin("Ramadan", "Ramadán", "Ramadan"), "Shawwal", "Dhu al-Qadah",
                                  "Dhu al-Hijjah"};
    }

    String hijriSuffix() { return tr(" هـ", " AH", " H", " H"); }

    // ---------------------------------------------------------------- Sakinah TV's own

    String viewToday(String place) { return tr("المشهد: ", "Scene: ", "Vista · ", "Vue · ") + place; }
    /** Before the weekday from Maghrib to midnight: the night of the Hijri day that has just begun. */
    String nightOf() { return tr("ليلة ", "Eve of ", "Víspera del ", "Veille de "); }
    String viewSaved() { return tr("المختار", "Saved", "Guardada", "Enregistrée"); }
    String viewRow() { return tr("مشهد بطاقة الصلاة", "Prayer card artwork", "Imagen de la oración", "Illustration de la prière"); }
    String viewHelp() {
        return tr("بلد مسلم كل يوم، أو بلد واحد. تتغيّر الصورة فقط",
            "A Muslim country each day, or one. Changes the picture only",
            "Un país musulmán al día o uno fijo. Solo cambia la imagen", "Un pays musulman par jour ou un seul. Seule l’image change");
    }
    String viewDaily() { return tr("بلد كل يوم", "One each day", "Uno al día", "Un par jour"); }
    String hintArrows() { return tr("▲▼ ◀▶  تنقل", "▲▼ ◀▶  Move", "▲▼ ◀▶  Mover", "▲▼ ◀▶  Naviguer"); }
    /** The line under each section's name in Settings. */
    String sectionHelp(int section, String asr) {
        switch (section) {
            case 0: return tr("العصر اليوم بهذه الإعدادات: ",
                "Asr today with these settings: ", "Asr hoy con estos ajustes, ", "Asr aujourd’hui avec ces réglages, ") + asr;
            case 1: return ar ? "بالدقائق، حتى " + d("30") + " دقيقة قبل الوقت المحسوب أو بعده" : latin("In minutes, up to ", "Hasta ", "Jusqu’à ") + d("30") + latin(" before or after the calculated time",
            " minutos antes o después del horario calculado",
            " minutes avant ou après l’heure calculée");
            case 2: return tr("ما يظهر ويُسمع قبل كل صلاة",
                "What is seen and heard before each prayer",
                "Lo que ves y oyes antes de cada oración", "Ce qui s’affiche et s’entend avant chaque prière");
            case 4: return tr("ما يُسمع من هذا التلفاز", "What this TV plays", "Lo que se escucha en este televisor",
                "Ce que diffuse ce téléviseur");
            case 5: return tr("ما تعرضه الشاشة الرئيسية وكيف",
                "What Home shows, and how", "Contenido y aspecto de Inicio", "Contenu et apparence de l’accueil");
            case 6: return tr("الإعداد والشبكة والأذونات وإعدادات التلفاز",
                "Setup, network, permissions and the TV’s own settings",
                "Configuración, red, permisos y ajustes del televisor", "Configuration, réseau, autorisations et paramètres du téléviseur");
            case 7: return tr("ما الجديد، والحصول على الأحدث",
                "What is new, and getting the latest",
                "Novedades y última versión", "Nouveautés et dernière version");
            default: return tr("مجاني وبلا إعلانات", "Free, with no ads", "Gratis y sin anuncios", "Gratuit et sans publicité");
        }
    }
    String updateWeekly() { return tr("إعلامي بالتحديثات", "Tell me about updates", "Avisarme de las actualizaciones", "M’avertir des mises à jour"); }
    String updateWeeklyHelp() {
        return tr("ينظر في GitHub مرة في الأسبوع، ولا يرسل شيئًا عنك أو عن تلفازك",
            "Looks at GitHub once a week; sends nothing about you or your TV",
            "Consulta GitHub cada semana sin enviar datos tuyos ni del televisor", "Vérifie GitHub chaque semaine sans envoyer vos données ni celles du téléviseur");
    }
    String updateReady() { return tr("تحديث جاهز", "An update is ready", "Actualización disponible", "Mise à jour disponible"); }
    String updateInstall() { return tr("تثبيت التحديث", "Install the update", "Instalar la actualización", "Installer la mise à jour"); }
    String support() { return tr("دعم المشروع", "Support the project", "Apoyar el proyecto", "Soutenir le projet"); }
    String shareRow() {
        return tr("شاركه مع أهلك وأصحابك", "Share it with family and friends", "Compartir con familiares y amigos", "Partager avec vos proches");
    }
    String shareHelp() {
        return tr("رمز يفتح صفحة التثبيت على الهاتف",
            "A code that opens the install page on a phone",
            "Código para abrir la página de instalación en el móvil", "Code pour ouvrir la page d’installation sur téléphone");
    }
    String shareBody() {
        return tr("من يمسح هذا الرمز يجد صفحة تشرح له كيف يثبّته على تلفازه، خطوة خطوة.",
            "Whoever scans this gets a page that shows how to put it on their own TV, step by step.",
            "Escanea el código para ver cómo instalar Sakinah TV paso a paso en otro televisor.", "Scannez ce code pour découvrir comment installer Sakinah TV sur un autre téléviseur, étape par étape.");
    }
    String coffeeRow() { return tr("ادعُني إلى فنجان قهوة", "Buy me a coffee", "Invítame a un café", "Offrez-moi un café"); }
    String coffeeHelp() {
        return tr("لمن أراد أن يشكر من يطوّره",
            "If you would like to thank the person who makes it",
            "Para dar las gracias al creador de la aplicación", "Pour remercier le créateur de l’application");
    }
    String coffeeBody() {
        return tr("هذا التطبيق مجاني وبلا إعلانات. إن نفع أهل بيتك، فيمكنك أن تشكر من يطوّره.",
            "This app is free, with no ads. If it is useful to your family, you can thank the person who makes it.",
            "Esta aplicación es gratuita y no tiene anuncios. Si le resulta útil a tu familia, puedes darle las gracias a su creador.", "Cette application est gratuite et sans publicité. Si elle est utile à votre famille, vous pouvez remercier son créateur.");
    }
    String scanPhone() { return tr("امسح الرمز بكاميرا هاتفك", "Scan with your phone", "Escanea con el móvil", "Scannez avec votre téléphone"); }
    String hintClosePage() { return tr("رجوع  إغلاق", "Back  Close", "Atrás  Cerrar", "Retour  Fermer"); }
}
