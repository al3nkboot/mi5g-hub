package com.midroid.hub.data

/**
 * External open-source apps picked by @midroid5G. Every entry was verified
 * against its official source on 2026-12-28: latest release, APK asset name,
 * package name and signing-certificate SHA-256 (apksigner on the official APK).
 * Guides are legitimate-use only: these apps ship no content, and the user is
 * responsible for their own sources.
 */
object FeaturedApps {
  val apps =
    listOf(
      // ---- Entertainment & streaming ----
      AppEntry(
        "smarttube",
        "yuliskov/SmartTube",
        "org.smarttube.stable",
        listOf("109735aa24fe85e2e1623ebb3b1ecc4bf4263f4c6374e4411d646bfa2eda482a"),
        "SmartTube",
        "يوتيوب للتلفاز بواجهة ريموت · YouTube client for TV with a remote-first UI",
        featured = true,
        category = "entertainment",
        developer = "yuliskov",
        assetPattern = "universal\\.apk$",
        platform = AppPlatform.Tv,
        guideAr =
          """
          ما هو: عميل يوتيوب مفتوح المصدر مصمم للتلفاز والريموت، بلا إعلانات داخل الواجهة، مع دعم 4K وتخطي المقاطع الدعائية داخل الفيديو عند توفر بياناتها.

          أول إعداد:
          1. ثبّته من هنا ثم افتحه، واختر اللغة والبلد من الإعدادات.
          2. سجّل الدخول بحسابك من قسم الحساب إن أردت اشتراكاتك وسجل المشاهدة؛ يعمل أيضًا دون حساب.
          3. من إعدادات المشغّل فعّل الجودة المفضلة والترجمة الافتراضية.

          الاستخدام: تصفح الرئيسية والاشتراكات والبحث بالريموت، وزر القائمة أثناء التشغيل يفتح الجودة والسرعة والترجمة. المزامنة تكون عبر حسابك نفسه بين أجهزتك.

          مشاكل شائعة: إن توقف التشغيل فحدّث التطبيق أولًا (يوتيوب يغيّر واجهاته كثيرًا)، وامسح بيانات التطبيق إن بقيت المشكلة. إن لم يظهر في واجهة التلفاز فابحث عنه في قائمة التطبيقات.

          تنبيه: التطبيق لا يقدّم محتوى؛ يعرض ما هو متاح علنًا على يوتيوب، وأنت مسؤول عن استخدامك وحسابك.
          """.trimIndent(),
        guideEn =
          """
          What it is: an open-source YouTube client built for TV and remote control, with 4K support and in-video sponsor skipping where segment data exists.

          First setup:
          1. Install it here, open it, and pick language and country in Settings.
          2. Sign in from the Account section for your subscriptions and history; it also works signed out.
          3. In player settings, set your preferred quality and default subtitles.

          Use: browse Home, Subscriptions and Search with the remote; the menu button during playback opens quality, speed and subtitles. Sync happens through your own account across devices.

          Common problems: if playback breaks, update the app first (YouTube changes its interfaces often), then clear app data if it persists. If it is missing from the TV home screen, look in the full apps list.

          Note: the app provides no content; it shows what is publicly available on YouTube, and you are responsible for your use and account.
          """.trimIndent(),
      ),
      AppEntry(
        "nuvio-mobile",
        "NuvioMedia/NuvioMobile",
        "com.nuvio.app",
        listOf("1cba06fbdf978d0e3f9ad58de6ba3d69e24a948384adde3aed95451e830e5210"),
        "Nuvio",
        "مكتبة وسائط للجوال بمصادر يضيفها المستخدم · Mobile media library with user-added sources",
        featured = true,
        category = "entertainment",
        developer = "NuvioMedia",
        assetPattern = "full-.*-release\\.apk$",
        guideAr =
          """
          ما هو: تطبيق وسائط مفتوح المصدر للجوال ينظم مكتبتك ويشغّل من مصادر تضيفها أنت بنفسك. النسخة هنا هي نسخة GitHub الكاملة.

          أول إعداد:
          1. افتح التطبيق وأنشئ حساب Nuvio أو سجّل الدخول إن أردت المزامنة بين أجهزتك، أو تابع دون حساب إن ظهر الخيار.
          2. من الإعدادات اختر اللغة ولغة الترجمة المفضلة وجودة التشغيل.
          3. أضف مصادرك المشروعة بنفسك من قسم المصادر/الإضافات داخل التطبيق، فقط ما يحق لك الوصول إليه (مثل خادمك الشخصي أو خدمة اشتراكك).

          الاستخدام: ابحث في مكتبتك، تابع تقدم الحلقات، وبدّل مصدر التشغيل أو الترجمة من داخل المشغّل. المزامنة عبر حسابك تنقل المكتبة والتقدم إلى NuvioTV.

          مشاكل شائعة: مصدر لا يعمل يعني غالبًا أن مصدرك نفسه متوقف أو يحتاج تسجيل دخولك؛ جرّب مصدرًا آخر من مصادرك. إن تعطل التشغيل جرّب مشغّلًا خارجيًا من الإعدادات.

          تنبيه: التطبيق لا يقدّم أي محتوى ولا قنوات؛ كل ما يظهر يأتي من مصادر تضيفها أنت، وأنت المسؤول عن مشروعيتها.
          """.trimIndent(),
        guideEn =
          """
          What it is: an open-source mobile media app that organizes your library and plays from sources you add yourself. This is the full GitHub build.

          First setup:
          1. Open the app and create a Nuvio account or sign in for cross-device sync, or continue without one if offered.
          2. In Settings, pick language, preferred subtitle language and playback quality.
          3. Add your own legitimate sources from the sources/add-ons section inside the app, only what you have the right to access (such as your own server or your subscription service).

          Use: search your library, track episode progress, and switch source or subtitles inside the player. Account sync carries your library and progress to NuvioTV.

          Common problems: a dead source usually means your source itself is down or needs your sign-in; try another of your sources. If playback fails, try an external player in Settings.

          Note: the app provides no content or channels; everything shown comes from sources you add, and you are responsible for their legality.
          """.trimIndent(),
      ),
      AppEntry(
        "nuvio-tv",
        "NuvioMedia/NuvioTV",
        "com.nuvio.tv",
        listOf("1cba06fbdf978d0e3f9ad58de6ba3d69e24a948384adde3aed95451e830e5210"),
        "Nuvio TV",
        "مكتبة وسائط للتلفاز بمصادر يضيفها المستخدم · TV media library with user-added sources",
        featured = true,
        category = "entertainment",
        developer = "NuvioMedia",
        assetPattern = "full-universal-release\\.apk$",
        platform = AppPlatform.Tv,
        guideAr =
          """
          ما هو: نسخة التلفاز من Nuvio بواجهة ريموت، مفتوحة المصدر، وتشغّل من مصادر تضيفها أنت بنفسك.

          أول إعداد:
          1. ثبّته على التلفاز وافتحه، وسجّل الدخول بحساب Nuvio نفسه المستخدم على الجوال لتأتيك مكتبتك ومصادرك بالمزامنة.
          2. من الإعدادات اختر اللغة والترجمة المفضلة، وفعّل تمرير الصوت إن كان عندك نظام صوتي يدعمه.
          3. إن لم تستخدم حسابًا، أضف مصادرك المشروعة من داخل التطبيق فقط ما يحق لك الوصول إليه.

          الاستخدام: تنقل بالريموت بين الرئيسية والمكتبة والبحث، وأثناء التشغيل افتح القائمة لتبديل المصدر والترجمة والجودة.

          مشاكل شائعة: إن لم تتزامن المكتبة تأكد أن الحساب نفسه على الجهازين وحدّث التطبيقين. تقطيع التشغيل غالبًا من المصدر أو الشبكة؛ جرّب جودة أقل أو مصدرًا آخر من مصادرك.

          تنبيه: التطبيق لا يقدّم أي محتوى ولا قنوات؛ كل ما يظهر يأتي من مصادر تضيفها أنت، وأنت المسؤول عن مشروعيتها.
          """.trimIndent(),
        guideEn =
          """
          What it is: the TV version of Nuvio with a remote-first interface, open source, playing from sources you add yourself.

          First setup:
          1. Install it on the TV, open it, and sign in with the same Nuvio account as on your phone so your library and sources sync over.
          2. In Settings, pick language and preferred subtitles, and enable audio passthrough if your sound system supports it.
          3. Without an account, add your legitimate sources inside the app, only what you have the right to access.

          Use: move with the remote between Home, Library and Search; during playback open the menu to switch source, subtitles and quality.

          Common problems: if the library does not sync, check both devices use the same account and update both apps. Buffering usually comes from the source or network; try a lower quality or another of your sources.

          Note: the app provides no content or channels; everything shown comes from sources you add, and you are responsible for their legality.
          """.trimIndent(),
      ),
      AppEntry(
        "stremio",
        "",
        "com.stremio.one",
        listOf("7e6a979c968f771e3fbcf2c2e8718ce61e708d87caf91fc13e2d4c19a8022c6b"),
        "Stremio",
        "مركز وسائط بإضافات يختارها المستخدم · Media center with user-chosen add-ons",
        featured = true,
        category = "entertainment",
        developer = "Stremio (Smart Code OOD)",
        officialUrl = "https://www.stremio.com/downloads",
        guideAr =
          """
          ما هو: مركز وسائط يجمع مكتبتك من خدمات وإضافات تختارها أنت، للجوال والتلفاز والحاسوب. لا ينشر إصدارات على GitHub، لذا بطاقته هنا رابط رسمي: نزّله من صفحة Stremio الرسمية أو متجر جهازك، وسيتعرف Mi5G Manager على نسختك المثبتة.

          أول إعداد:
          1. ثبّته من المصدر الرسمي وافتحه، وأنشئ حساب Stremio أو سجّل الدخول؛ الحساب يزامن مكتبتك وإضافاتك بين أجهزتك.
          2. من قسم الإضافات داخل التطبيق فعّل فقط الإضافات الرسمية أو المشروعة التي يحق لك استخدامها (مثل كتالوجات وخدمات اشتراكك).
          3. من الإعدادات اختر لغة الترجمة المفضلة وحجمها.

          الاستخدام: ابحث عن عنوان، أضفه لمكتبتك، وشغّله من مصادرك المفعّلة. تقدم المشاهدة يتزامن عبر حسابك.

          مشاكل شائعة: إضافة لا تظهر نتائجها يعني غالبًا أنها تحتاج تحديثًا أو تسجيل دخولك لخدمتها؛ حدّث الإضافة أو عطّلها. تجنب أي نسخ معدّلة من مواقع مجهولة.

          تنبيه: التطبيق لا يقدّم محتوى؛ ما تشاهده يأتي من إضافات وخدمات تختارها أنت، وأنت المسؤول عن مشروعيتها.
          """.trimIndent(),
        guideEn =
          """
          What it is: a media center that gathers your library from services and add-ons you choose, for phone, TV and computer. It publishes no GitHub releases, so its card here is an official link: get it from Stremio's official page or your device store, and Mi5G Manager will recognize your installed copy.

          First setup:
          1. Install it from the official source, open it, and create a Stremio account or sign in; the account syncs your library and add-ons across devices.
          2. In the add-ons section inside the app, enable only official or legitimate add-ons you have the right to use (such as catalogs and your subscription services).
          3. In Settings, pick your preferred subtitle language and size.

          Use: search for a title, add it to your library, and play it from your enabled sources. Watch progress syncs through your account.

          Common problems: an add-on returning no results usually needs an update or your sign-in to its service; update or disable it. Avoid modified builds from unknown sites.

          Note: the app provides no content; what you watch comes from add-ons and services you choose, and you are responsible for their legality.
          """.trimIndent(),
      ),
      AppEntry(
        "cloudstream",
        "recloudstream/cloudstream",
        "com.lagradost.cloudstream3",
        listOf("9b4f6c87eeb70b257c7f968e65b15616824bce33e9cc74a07ad3dd26632a1db7"),
        "CloudStream",
        "مشغّل وسائط بإضافات يضيفها المستخدم · Media player with user-added extensions",
        featured = true,
        category = "entertainment",
        developer = "recloudstream community",
        guideAr =
          """
          ما هو: مشغّل وسائط مفتوح المصدر للجوال والتلفاز، يأتي فارغًا تمامًا: لا مصادر ولا محتوى مدمجًا، ويعمل بإضافات يضيفها المستخدم.

          أول إعداد:
          1. افتح التطبيق واختر اللغة من الإعدادات، وفعّل واجهة التلفاز إن كنت على شاشة كبيرة.
          2. من الإعدادات ثم الإضافات، أضف فقط ما تثق به ويحق لك استخدامه من مصادر مشروعة؛ التطبيق لا يقترح عليك مصادر.
          3. اختر لغة الترجمة المفضلة من إعدادات المشغّل، وفعّل النسخ الاحتياطي لإعداداتك.

          الاستخدام: ابحث داخل إضافاتك المفعّلة، تابع مكتبتك وتقدم الحلقات، وبدّل المصدر أو الترجمة من المشغّل. لا حساب ولا مزامنة سحابية؛ احتفظ بنسخة احتياطية من الإعدادات عند تغيير الجهاز.

          مشاكل شائعة: إضافة توقفت يعني غالبًا أنها تحتاج تحديثًا من مطوّرها؛ حدّث الإضافات من داخل التطبيق أو عطّل المعطلة. تجنب النسخ المعدّلة بأسماء مثل Pro أو Premium فليست رسمية. على التلفاز اكتب في Downloader العنوان github.com/recloudstream/cloudstream/releases/latest ونزّل ملف APK من قسم Assets.

          تنبيه: التطبيق لا يقدّم أي محتوى؛ كل ما يظهر يأتي من إضافات تضيفها أنت، وأنت المسؤول عن مشروعيتها.
          """.trimIndent(),
        guideEn =
          """
          What it is: an open-source media player for phone and TV that ships completely empty: no built-in sources or content, working through extensions the user adds.

          First setup:
          1. Open the app, pick your language in Settings, and enable the TV interface on a big screen.
          2. In Settings, then Extensions, add only what you trust and have the right to use from legitimate sources; the app suggests none.
          3. Pick your preferred subtitle language in player settings, and back up your settings.

          Use: search inside your enabled extensions, track your library and episode progress, and switch source or subtitles in the player. There is no account or cloud sync; keep a settings backup when changing devices.

          Common problems: a broken extension usually needs an update from its developer; update extensions inside the app or disable the broken one. Avoid modified builds named Pro or Premium; they are not official. On TV, type github.com/recloudstream/cloudstream/releases/latest into Downloader and download the APK from Assets.

          Note: the app provides no content; everything shown comes from extensions you add, and you are responsible for their legality.
          """.trimIndent(),
      ),
      AppEntry(
        "stremio-origin",
        "stremio-origin/android-phone",
        "app.stremioorigin.phone",
        listOf("59f97d0bea67465f5e70ddc5b552d0ddb1bc9b8dc02ba53b774221e2bc50de85"),
        "Stremio Origin",
        "عميل Stremio غير رسمي للجوال · Unofficial Stremio client for phone",
        featured = true,
        category = "entertainment",
        developer = "stremio-origin community (unofficial)",
        assetPattern = "stremio-origin-phone-.*-(arm64-v8a|armeabi-v7a)\\.apk$",
        guideAr =
          """
          ما هو: عميل مفتوح المصدر غير رسمي وغير تابع لـ Stremio، يعمل بحساب Stremio الخاص بك وإضافاتك المشروعة المفعّلة على حسابك، ويشحن فارغًا بلا أي محتوى. هذه بطاقة نسخة الجوال؛ للتلفاز توجد نسخة Stremio Origin TV من نفس المشروع، وكود Downloader الخاص بها 2557412 في قسم أكواد Downloader أسفل هذا التبويب.

          أول إعداد:
          1. افتح التطبيق وسجّل الدخول بحساب Stremio نفسه الذي تستخدمه على أجهزتك الأخرى؛ مكتبتك وإضافاتك المفعّلة على الحساب تظهر تلقائيًا.
          2. من الإعدادات اختر لغة الواجهة ولغة الترجمة المفضلة وحجمها، وجودة التشغيل الافتراضية.
          3. فعّل أو عطّل الإضافات من حسابك في Stremio نفسه؛ التطبيق يعرض فقط ما فعّلته أنت من إضافات مشروعة يحق لك استخدامها.

          الاستخدام: ابحث عن عنوان، أضفه لمكتبتك، وشغّله من مصادرك المفعّلة، وبدّل المصدر أو الترجمة من داخل المشغّل. تقدم المشاهدة والمكتبة يتزامنان عبر حسابك مع بقية أجهزتك.

          مشاكل شائعة: إن لم تظهر إضافتك فتأكد أنها مفعّلة على حسابك وحدّث التطبيق؛ وإن فشل مصدر فجرّب مصدرًا آخر من مصادرك. لأنه عميل غير رسمي قد تتأخر مواكبته لتغييرات Stremio أحيانًا.

          تنبيه: التطبيق لا يقدّم محتوى ولا إضافات؛ كل ما تشاهده يأتي من حسابك وإضافات اخترتها أنت، وأنت المسؤول عن مشروعيتها.
          """.trimIndent(),
        guideEn =
          """
          What it is: an unofficial open-source client, not affiliated with Stremio, that works with your own Stremio account and the legitimate add-ons enabled on it, shipping empty with no content. This card is the phone build; for TV there is Stremio Origin TV from the same project, with Downloader code 2557412 in the Downloader codes section below in this tab.

          First setup:
          1. Open the app and sign in with the same Stremio account you use on your other devices; your library and account-enabled add-ons appear automatically.
          2. In Settings, pick interface language, preferred subtitle language and size, and default playback quality.
          3. Enable or disable add-ons on your Stremio account itself; the app only shows legitimate add-ons you enabled and have the right to use.

          Use: search for a title, add it to your library, play it from your enabled sources, and switch source or subtitles inside the player. Watch progress and library sync through your account with your other devices.

          Common problems: if an add-on is missing, check it is enabled on your account and update the app; if a source fails, try another of your sources. As an unofficial client it may occasionally lag behind Stremio changes.

          Note: the app provides no content or add-ons; everything you watch comes from your account and add-ons you chose, and you are responsible for their legality.
          """.trimIndent(),
      ),
      AppEntry(
        "stream-goat",
        "sherazi5110/stream-goat",
        "io.github.sherazi5110.cloudstream",
        listOf("4bd6323e90096e32d6d7cbd46a111e4e8afe2a45756b6feac2b8e1233d2c3024"),
        "Stream Goat",
        "مشغّل وسائط بإضافات CloudStream وStremio · Media player for CloudStream and Stremio add-ons",
        featured = true,
        category = "entertainment",
        developer = "sherazi5110",
        assetPattern = "streamgoat-android-(arm64-v8a|armeabi-v7a|universal)\\.apk$",
        guideAr =
          """
          ما هو: مشغّل وسائط مفتوح المصدر للجوال والتلفاز يشغّل إضافات CloudStream وإضافات Stremio في تطبيق واحد، ويشحن بلا أي مصادر محتوى: فارغ حتى تضيف أنت ما يحق لك استخدامه. للتلفاز كودا Downloader ‏4564305 و2193283 في قسم أكواد Downloader أسفل هذا التبويب.

          أول إعداد:
          1. افتح التطبيق واختر اللغة من الإعدادات، وفعّل واجهة التلفاز إن كنت على شاشة كبيرة.
          2. من قسم الإضافات أضف فقط ما تثق به ويحق لك استخدامه من إضافات CloudStream أو Stremio المشروعة؛ التطبيق لا يقترح عليك مصادر.
          3. اختر لغة الترجمة المفضلة من إعدادات المشغّل، واحتفظ بنسخة احتياطية من إعداداتك إن أتاحها التطبيق.

          الاستخدام: ابحث داخل إضافاتك المفعّلة، تابع مكتبتك وتقدم الحلقات، وبدّل المصدر أو الترجمة من داخل المشغّل.

          مشاكل شائعة: إضافة توقفت يعني غالبًا أنها تحتاج تحديثًا من مطوّرها؛ حدّث الإضافات من داخل التطبيق أو عطّل المعطلة، وحدّث Stream Goat نفسه من هنا عند صدور إصدار جديد.

          تنبيه: التطبيق لا يقدّم أي محتوى ولا قنوات؛ كل ما يظهر يأتي من إضافات تضيفها أنت، وأنت المسؤول عن مشروعيتها.
          """.trimIndent(),
        guideEn =
          """
          What it is: an open-source media player for phone and TV that runs both CloudStream extensions and Stremio add-ons in one app, shipping with no content sources at all: empty until you add what you have the right to use. For TV, Downloader codes 4564305 and 2193283 are in the Downloader codes section below in this tab.

          First setup:
          1. Open the app, pick your language in Settings, and enable the TV interface on a big screen.
          2. In the add-ons section, add only trusted CloudStream or Stremio add-ons you have the right to use; the app suggests none.
          3. Pick your preferred subtitle language in player settings, and back up your settings if the app offers it.

          Use: search inside your enabled add-ons, track your library and episode progress, and switch source or subtitles inside the player.

          Common problems: a broken add-on usually needs an update from its developer; update add-ons inside the app or disable the broken one, and update Stream Goat itself from here when a new release ships.

          Note: the app provides no content or channels; everything shown comes from add-ons you add, and you are responsible for their legality.
          """.trimIndent(),
      ),
      AppEntry(
        "euthopiar",
        "TheARCreactorGUY/Euthopiar",
        "com.euthopiar",
        listOf("bc7bd099b899b6fa30b6b582c2d065b5ffdfda1fee2a8d86596a93d42ae7d589"),
        "Euthopiar",
        "تتبع أفلام ومسلسلات وأنمي للهاتف · Movie, series and anime tracker for phone",
        featured = true,
        category = "entertainment",
        developer = "TheARCreactorGUY",
        assetPattern = "^Euthopiar-v[0-9.]+\\.apk$",
        guideAr =
          """
          ما هو: تطبيق هاتف لتتبع الأفلام والمسلسلات والأنمي وتنظيم مكتبتك وتقدم الحلقات، بواجهة عربية RTL، ويدعم إضافات Nuvio وStremio ومزامنة اختيارية بحسابك.

          أول إعداد:
          1. ثبّته من هنا وافتحه، واختر اللغة العربية من الإعدادات إن لم تظهر تلقائيًا.
          2. سجّل الدخول إن أردت المزامنة بين أجهزتك، أو تابع دون حساب.
          3. أضف إضافاتك بنفسك من قسم الإضافات إن احتجتها.

          الاستخدام: ابحث وتابع مكتبتك وتقدمك، واربط نسخة التلفاز بمسح رمز QR أو عنوان IP من داخل التطبيق للتحكم بالريموت وتسليم التشغيل.

          مشاكل شائعة: نسختا الهاتف والتلفاز تحملان اسم الحزمة نفسه بشهادتين مختلفتين، فلا تثبّتهما معًا على جهاز واحد؛ كل نسخة لجهازها. إن توقفت إضافة فحدّثها من داخل التطبيق أو عطّلها.

          تنبيه: التطبيق لا يستضيف محتوى؛ المصادر من إضافات تضيفها أنت، وأنت مسؤول عن مشروعيتها. يصف مطوره المشروع بأنه مفتوح المصدر، ولا ملف ترخيص ظاهر في المستودع عند فحصنا.
          """.trimIndent(),
        guideEn =
          """
          What it is: a phone app for tracking movies, series and anime, organizing your library and episode progress, with Arabic RTL, Nuvio and Stremio add-on support and optional account sync.

          First setup:
          1. Install it here, open it, and pick Arabic in Settings if it does not appear automatically.
          2. Sign in if you want sync across devices, or continue without an account.
          3. Add your own add-ons from the add-ons section if you need them.

          Use: search, follow your library and progress, and pair the TV version by QR code or IP address inside the app for remote control and playback handoff.

          Common problems: the phone and TV builds share the same package name with different signing certificates, so do not install both on one device; each build is for its own device. If an add-on breaks, update it inside the app or disable it.

          Note: the app hosts no content; sources come from add-ons you add, and you are responsible for their legality. Its developer describes it as open source, with no license file visible in the repository when we checked.
          """.trimIndent(),
      ),
      AppEntry(
        "euthopiar-tv",
        "TheARCreactorGUY/EuthopiarTV",
        "com.euthopiar",
        listOf("73f67fef3ab5f22e6eced3c55934084495839c3887c63bd86067216555276b08"),
        "Euthopiar TV",
        "رفيق Euthopiar لشاشات التلفاز · Euthopiar companion for TV screens",
        featured = true,
        category = "entertainment",
        developer = "TheARCreactorGUY",
        assetPattern = "^Euthopiar-TV-.*\\.apk$",
        platform = AppPlatform.Tv,
        guideAr =
          """
          ما هو: نسخة التلفاز من Euthopiar بواجهة ريموت، تتزامن مع نسخة الهاتف وإضافاتها.

          أول إعداد:
          1. ثبّتها على التلفاز من هنا وافتحها.
          2. اربطها بنسخة الهاتف بمسح رمز QR أو إدخال عنوان IP الظاهر على الشاشة، على نفس شبكة الواي فاي.
          3. سجّل الدخول بحسابك نفسه إن أردت مكتبتك وتقدمك على الشاشة.

          الاستخدام: تصفح بالريموت، واستعمل الهاتف ريموتًا ولوحة مفاتيح، وسلّم التشغيل من الهاتف إلى التلفاز.

          مشاكل شائعة: النسخة ما زالت Beta. نسختا الهاتف والتلفاز تحملان اسم الحزمة نفسه بشهادتين مختلفتين، فلا تثبّتهما معًا على جهاز واحد. إن لم يتم الربط تأكد أن الجهازين على الشبكة نفسها.

          تنبيه: التطبيق لا يستضيف محتوى؛ المصادر من إضافات تضيفها أنت، وأنت مسؤول عن مشروعيتها. يصف مطوره المشروع بأنه مفتوح المصدر، ولا ملف ترخيص ظاهر في المستودع عند فحصنا.
          """.trimIndent(),
        guideEn =
          """
          What it is: the TV version of Euthopiar with a remote-first interface, syncing with the phone version and its add-ons.

          First setup:
          1. Install it on the TV here and open it.
          2. Pair it with the phone version by scanning the QR code or entering the IP address shown on screen, on the same Wi-Fi.
          3. Sign in with the same account if you want your library and progress on the big screen.

          Use: browse with the remote, use the phone as a remote and keyboard, and hand playback off from phone to TV.

          Common problems: this build is still Beta. The phone and TV builds share the same package name with different signing certificates, so do not install both on one device. If pairing fails, check both devices are on the same network.

          Note: the app hosts no content; sources come from add-ons you add, and you are responsible for their legality. Its developer describes it as open source, with no license file visible in the repository when we checked.
          """.trimIndent(),
      ),
      AppEntry(
        "lumora",
        "fahadalijaved/Lumora",
        "com.fahadali.lumora",
        listOf("f4fb005d298737a62e120af6a9cb87ebca0c1e26e7c1de838e54abae61c52693"),
        "Lumora",
        "مشغّل IPTV وStremio للجوال والتلفاز بمصادر تضيفها أنت · IPTV + Stremio player for phone and TV with user-added sources",
        featured = true,
        category = "entertainment",
        developer = "fahadalijaved",
        license = "GPL-3.0",
        assetPattern = "Lumora-[0-9.]+\\.apk$",
        platform = AppPlatform.Both,
        guideAr =
          """
          ما هو: مشغّل مفتوح المصدر يجمع خدمات الفيديو التي تضيفها أنت في واجهة واحدة تعمل باللمس والريموت: M3U وXtream Codes وStalker Portal وJellyfin وPlex وإضافات Stremio.

          أول إعداد:
          1. ثبّته من هنا ثم افتحه واختر لغتك.
          2. أضف قوائمك وخدماتك المشروعة (اشتراك IPTV أو خادم Jellyfin/Plex الخاص بك أو إضافات Stremio المتاحة لك).
          3. نزّل بيانات القناة EPG داخل التطبيق لترى أسماء البرامج وأوقاتها.

          الاستخدام: الرئيسية تجمع كل مصادرك معًا، والبحث يشغّل مباشرة، ويعمل على الجوال والتلفاز بواجهة D-pad على التلفاز. العرض عبر مشغّل داخلي بترجمة واختيار جودة.

          مشاكل شائعة: قائمة لا تعمل تعني أن رابط قائمتك انتهى أو خادم مزوّدك متوقف؛ جرّب قائمة أخرى. إن لم تعمل الإضافات فحدّثها من قسمها.

          تنبيه: التطبيق لا يقدّم أي قنوات أو محتوى؛ يقرأ ما تضيفه أنت فقط، وأنت مسؤول عن مشروعية اشتراكاتك ومصادرك.
          """.trimIndent(),
        guideEn =
          """
          What it is: an open-source player that unifies video services you add yourself in one touch and remote-friendly UI: M3U, Xtream Codes, Stalker Portal, Jellyfin, Plex and Stremio add-ons.

          First setup:
          1. Install it here, open it, and pick your language.
          2. Add your own legitimate services (an IPTV subscription, your own Jellyfin/Plex server, or Stremio add-ons you have access to).
          3. Fetch EPG data inside the app to see programme names and times.

          Use: Home merges all your sources, search plays directly, and it runs on phone and TV with a D-pad UI on television. Playback uses a built-in player with subtitles and quality selection.

          Common problems: a failing playlist usually means your playlist URL expired or your provider's server is down; try another playlist. If add-ons fail, update them from their section.

          Note: the app provides no channels or content; it reads only what you add, and you are responsible for the legality of your subscriptions and sources.
          """.trimIndent(),
      ),
      AppEntry(
        "meetube-tv",
        "yashoncode/meetube-tv",
        "io.yash.meetube.tv",
        listOf("b2f94a9a0952648553928649b71855c46053941fd02b7275e9920a48aeb4da29"),
        "MeeTube TV",
        "عميل يوتيوب أنيق للتلفاز بلا إعلانات · Aesthetic YouTube TV client without ads",
        featured = true,
        category = "entertainment",
        developer = "yashoncode",
        license = "GPL-3.0",
        assetPattern = "MeeTubeTV_[0-9.]+_standard\\.apk$",
        platform = AppPlatform.Tv,
        guideAr =
          """
          ما هو: عميل يوتيوب مفتوح المصدر مخصص للتلفاز (Android TV وGoogle TV وFire TV) بواجهة زجاجية أنيقة، بلا إعلانات، مع Shorts وبدء التشغيل الفوري بمجرد الضغط على OK.

          أول إعداد:
          1. ثبّته من هنا ثم افتحه واختر لغتك.
          2. سجّل الدخول بحسابك من داخل التطبيق إن أردت اشتراكاتك وسجل المشاهدة، أو استخدمه دون حساب.
          3. اضبط جودة التشغيل الافتراضية والترجمة من الإعدادات.

          الاستخدام: تصفح الرئيسية والاشتراكات والبحث بالريموت، وشغّل Shorts والقوائم، وزر الرجوع يخرج من الفيديو. الدخول بحسابك يزامن قوائمك وأوقات المشاهدة.

          مشاكل شائعة: إن توقف التشغيل فحدّث التطبيق أولًا لأن يوتيوب يغيّر واجهاته كثيرًا، ثم امسح بيانات التطبيق إن استمرت المشكلة. لا يظهر في واجهة التلفاز؟ ابحث في قائمة التطبيقات.

          تنبيه: التطبيق لا يقدّم محتوى؛ يعرض ما هو متاح علنًا على يوتيوب، وأنت مسؤول عن حسابك واستخدامك.
          """.trimIndent(),
        guideEn =
          """
          What it is: an open-source YouTube client built for TV (Android TV, Google TV, Fire TV) with a clean glass UI, no ads, proper Shorts, and playback that starts the moment you press OK.

          First setup:
          1. Install it here, open it, and pick your language.
          2. Sign in with your account inside the app for subscriptions and history, or use it signed out.
          3. Set default playback quality and subtitles in Settings.

          Use: browse Home, Subscriptions and Search with the remote, play Shorts and playlists; the back button exits the video. Signing in syncs your lists and watch progress.

          Common problems: if playback breaks, update the app first (YouTube changes its interfaces often), then clear app data if it persists. Not showing on the TV home screen? Look in the full apps list.

          Note: the app provides no content; it shows what is publicly available on YouTube, and you are responsible for your account and use.
          """.trimIndent(),
      ),
      // ---- Tools & security ----
      AppEntry(
        "localsend",
        "localsend/localsend",
        "org.localsend.localsend_app",
        listOf("3220c353a73cfbd0c2f3052471c445324cf452bcba26de1c473a52fe5c44e1d6"),
        "LocalSend",
        "إرسال ملفات بين الأجهزة محليًا · Send files between devices locally",
        featured = true,
        category = "tools",
        developer = "LocalSend contributors",
        assetPattern = "android-(arm64v8|arm32v7|x64)\\.apk$",
        guideAr =
          "ثبّته على الجهازين وافتحه فيهما على نفس شبكة الواي فاي، اختر الملفات من قسم الإرسال ثم اختر الجهاز المستقبِل ووافق على الاستلام فيه. لا حساب ولا سحابة؛ النقل محلي ومشفّر. إن لم يظهر الجهاز تأكد أن الشبكة نفسها وأن عزل العملاء غير مفعّل في الراوتر.",
        guideEn =
          "Install and open it on both devices on the same Wi-Fi, pick files in Send, choose the receiving device and accept there. No account or cloud; transfers are local and encrypted. If a device does not appear, check both are on the same network and client isolation is off on the router.",
      ),
      AppEntry(
        "aegis",
        "beemdevelopment/Aegis",
        "com.beemdevelopment.aegis",
        listOf("c6db80a8e14e5230c1de8415ef820d13dc901d8fe33cf3acb57b6862d858a823"),
        "Aegis Authenticator",
        "رموز تحقق بخطوتين مشفّرة محليًا · Locally encrypted two-factor codes",
        featured = true,
        category = "tools",
        developer = "beemdevelopment",
        guideAr =
          "أنشئ خزنة بكلمة مرور قوية، ثم أضف حساباتك بمسح رمز QR من إعدادات الأمان في كل خدمة. فعّل النسخ الاحتياطي المشفّر من الإعدادات واحفظه مكانًا آمنًا؛ دون النسخة وكلمة المرور لا يمكن استرجاع الرموز عند فقدان الجهاز.",
        guideEn =
          "Create a vault with a strong password, then add accounts by scanning the QR code from each service's security settings. Enable encrypted backups in Settings and store them safely; without the backup and password, codes cannot be recovered if the device is lost.",
      ),
      AppEntry(
        "keepassdx",
        "Kunzisoft/KeePassDX",
        "com.kunzisoft.keepass.free",
        listOf("7d55b8af210381aabf960f07e17cf7857b6d2a642ca2da6bf0bdf1b200362f04"),
        "KeePassDX",
        "مدير كلمات مرور محلي · Local password manager",
        featured = true,
        category = "tools",
        developer = "Kunzisoft",
        assetPattern = "-free\\.apk$",
        guideAr =
          "أنشئ قاعدة بيانات جديدة بكلمة مرور رئيسية قوية أو افتح قاعدة KeePass موجودة، وأضف مدخلاتك في مجموعات. فعّل الملء التلقائي من إعدادات النظام إن أردته، واحتفظ بنسخة احتياطية من ملف القاعدة؛ نسيان كلمة المرور الرئيسية يعني فقدان الوصول.",
        guideEn =
          "Create a new database with a strong master password or open an existing KeePass database, and organize entries in groups. Enable autofill in system settings if you want it, and keep a backup of the database file; forgetting the master password means losing access.",
      ),
      AppEntry(
        "breezy-weather",
        "breezy-weather/breezy-weather",
        "org.breezyweather",
        listOf("29d435f70aa9aec3c1faff7f7ffa6e15785088d87f06ecfcab9c3cc62dc269d8"),
        "Breezy Weather",
        "طقس خفيف بتصميم جميل · Lightweight weather with a clean design",
        featured = true,
        category = "tools",
        developer = "Breezy Weather contributors",
        assetPattern = "weather-v[0-9.]+_standard\\.apk$",
        guideAr =
          "أضف مدينتك بالبحث أو الموقع، واختر مصدر الطقس والوحدات من الإعدادات، ثم فعّل الويدجت والإشعارات إن أردتها. إن اختلفت القراءة عن مصدرك المعتاد جرّب مصدر طقس آخر من داخل التطبيق.",
        guideEn =
          "Add your city by search or location, choose the weather source and units in Settings, then enable widgets and notifications if you want them. If readings differ from your usual source, try another weather source inside the app.",
      ),
      AppEntry(
        "heliboard",
        "Helium314/HeliBoard",
        "helium314.keyboard",
        listOf("5ec0a5313aa43558ee75b20b58ccd8194cdbf066df94a43ba288d933d60b86ce"),
        "HeliBoard",
        "كيبورد مفتوح المصدر دون تتبّع · Open-source keyboard with no tracking",
        featured = true,
        category = "tools",
        developer = "Helium314",
        assetPattern = "-release\\.apk$",
        guideAr =
          "فعّله من إعدادات النظام ثم اختره كيبوردًا افتراضيًا، وأضف العربية من إعدادات اللغات داخل التطبيق، وخصّص التخطيط والصف العلوي والاهتزاز. الكتابة بالسحب تحتاج مكتبة إضافية اختيارية من داخل الإعدادات.",
        guideEn =
          "Enable it in system settings, set it as the default keyboard, add Arabic in the app's language settings, and customize layout, number row and vibration. Glide typing needs an optional extra library from inside Settings.",
      ),
      AppEntry(
        "hail",
        "aistra0528/Hail",
        "com.aistra.hail",
        listOf("17c2463c1e002b99cb502cdcda067e8352c630ffc4d7af3fd442926e54dd3e78"),
        "Hail",
        "تجميد التطبيقات وإخفاؤها · Freeze and hide apps",
        featured = true,
        category = "tools",
        developer = "aistra0528",
        guideAr =
          "اختر طريقة العمل المناسبة لجهازك (Shizuku أو مالك الجهاز أو الروت) من الإعدادات، ثم حدّد التطبيقات التي تريد تجميدها. التطبيق المجمّد لا يعمل ولا يستهلك موارد حتى تذيبه من Hail نفسه؛ لا تجمّد تطبيقات نظام لا تعرف وظيفتها.",
        guideEn =
          "Pick the working mode for your device (Shizuku, device owner, or root) in Settings, then select apps to freeze. A frozen app does not run or use resources until you unfreeze it in Hail; do not freeze system apps you do not recognize.",
      ),
      AppEntry(
        "shizuku",
        "RikkaApps/Shizuku",
        "moe.shizuku.privileged.api",
        listOf("268b5590e868fb08bae7e0ac413564cd1ff88f5ccff74af9dbd0dc918e30db30"),
        "Shizuku",
        "صلاحيات نظام متقدمة دون روت · Advanced system access without root",
        featured = true,
        category = "tools",
        developer = "RikkaApps",
        guideAr =
          "فعّل خيارات المطوّر والتصحيح اللاسلكي، ثم شغّل Shizuku من داخل التطبيق بإقران رمز الاقتران، وبعدها امنح الصلاحية للتطبيقات التي تطلبها من قائمته. يحتاج إعادة تشغيل بعد كل إعادة إقلاع للجهاز ما لم يكن عندك روت.",
        guideEn =
          "Enable developer options and wireless debugging, start Shizuku inside the app using the pairing code, then grant access to apps that request it from its list. It must be restarted after each reboot unless you have root.",
      ),
      // ---- App stores & patchers (verified 2026-12-19 from official sources) ----
      AppEntry(
        "aurora-store",
        "",
        "com.aurora.store",
        listOf("4c626157ad02bda3401a7263555f68a79663fc3e13a4d4369a12570941aa280f"),
        "Aurora Store",
        "بديل متجر Play مفتوح المصدر دون حساب جوجل · Open-source Google Play client without a Google account",
        featured = true,
        category = "tools",
        developer = "Aurora OSS",
        officialUrl = "https://auroraoss.com/files/AuroraStore/Release",
        guideAr =
          """
          ما هو: متجر مفتوح المصدر يبحث في كتالوج Play ويحمل التطبيقات عليه، بلا حساب جوجل وبلا خدمات جوجل، مع إمكانية الدخول بحسابك إن أردت تطبيقاتك المشتراة. لا يستضيف شيئًا؛ كل ما يظهر يأتي من Play مباشرة.

          أول إعداد:
          1. لا تصدر إصدارات على GitHub، لذا بطاقته رابط رسمي: نزّل AuroraStore-4.8.6.apk من صفحة AuroraOSS الرسمية وثبّته.
          2. افتحه واختر "حساب مجهول" للدخول دون حساب، أو "حسابك" لتظهر تطبيقاتك واشتراكاتك.
          3. من الإعدادات اختر الدفع لسوقك (المنطقة) وسياسة SPoA المشتركة إن أردت سرعة أكبر.

          الاستخدام: ابحث وحمّل وحدّث تطبيقاتك من تبويب "تحديثات"، ويمكنك تنزيل ملف APK للنسخ القديمة من صفحة أي تطبيق. لا يعدّل التطبيقات ولا يقدّمها؛ هو واجهة فقط.

          مشاكل شائعة: رسائل "أجهزة غير متوافقة" أو تعذر الدخول تكون غالبًا مؤقتة من حسابات الطرف الثالث؛ أعد المحاولة أو استخدم حسابًا مجهولًا. إن فشل التثبيت تأكد من "سماح من مصادر غير معروفة" للسماح لـAurora نفسه.

          تنبيه: التطبيق مجاني ومفتوح المصدر وبلا إعلانات وتتبّع، وأنت مسؤول عن محتوى تحمّله بحسابك.
          """.trimIndent(),
        guideEn =
          """
          What it is: an open-source store that searches the Play catalog and downloads apps from it, with no Google account and no Google services, or with your own account for your purchased apps. It hosts nothing; everything comes straight from Play.

          First setup:
          1. It publishes no GitHub releases, so its card here is an official link: download AuroraStore-4.8.6.apk from the official AuroraOSS page and install it.
          2. Open it and pick Anonymous account to sign in without an account, or Your account to see your apps and purchases.
          3. In Settings choose your market region and the shared SPoA policy if you want faster sessions.

          Use: search, install and update from the Updates tab; older APK versions are available on each app's page. Aurora only serves the catalog; it never modifies apps.

          Common problems: "device not compatible" or sign-in errors are usually temporary third-party account issues; retry or use an anonymous session. If installs fail, allow Aurora to install from unknown sources.

          Note: the app is free, open-source, ad-free and tracker-free, and you are responsible for what you download with your account.
          """.trimIndent(),
      ),
      AppEntry(
        "orion-store",
        "RookieEnough/Orion-Store",
        "com.orion.store",
        listOf("8b33662c973523c997703acbe403aaa35bb38e578b70b138eac5d8b3f325c0d5"),
        "Orion Store",
        "متجر تطبيقات مفتوحة ومجموعة مختارة · Store for open-source and cleaned apps",
        featured = true,
        category = "tools",
        developer = "RookieEnough",
        assetPattern = "app-release\\.apk$",
        guideAr =
          """
          ما هو: متجر يختار له تطبيقات مفتوحة المصدر ونسخًا "منظّفة" من تطبيقات معروفة، بواجهة حديثة وبحث سهل، مع دعم Shizuku للتثبيت الصامت.

          أول إعداد:
          1. ثبّته من هنا ثم افتحه واختر لغتك (العربية مدعومة).
          2. إن كان عندك Shizuku فعّله من الإعدادات للتثبيت دون نقرات إضافية؛ وإن لم يكن، فعّل "سماح من مصادر غير معروفة" لـOrion نفسه.

          الاستخدام: تصفح الأقسام أو ابحث، وحمّل مباشرة. التطبيقات فيه تُجلب من صفحات مشاريعها الرسمية.

          تنبيه مهم: أحدث فحص لمتتبعات إعلان اكتشف في الحزمة متعقبَين: Unity3d Ads وironSource. التطبيق يبقى مفتوح المصدر، لكنه ليس خاليًا من التتبع — إن كان التتبع لديك حساسًا فاستخدم متجرًا آخر مثل ShizuStore أو F-Droid لهذا الغرض.

          مشاكل شائعة: فشل تحميل يعني غالبًا أن مصدر التطبيق المختار يغيّر روابطه؛ انتظر تحديث المتجر. لا تثق ببطاقة تطبيق لا يعرف مصدرها.
          """.trimIndent(),
        guideEn =
          """
          What it is: a store that curates open-source apps and "cleaned" builds of popular ones, with a modern interface and easy search, plus silent installs through Shizuku.

          First setup:
          1. Install it here, open it, and pick your language (Arabic included).
          2. If you run Shizuku, enable it in Settings for one-tap installs; otherwise allow Orion itself to install from unknown sources.

          Use: browse categories or search and download directly. Listed apps are fetched from their official project pages.

          Important note: a recent tracker scan found two ad trackers in the package: Unity3d Ads and ironSource. The app stays open-source, but it is not tracker-free — if tracking matters to you, use another store such as ShizuStore or F-Droid for this purpose.

          Common problems: a failed download usually means the upstream source changed its links; wait for a store update. Do not trust a card for an app whose source you cannot identify.
          """.trimIndent(),
      ),
      AppEntry(
        "morphe",
        "MorpheApp/morphe-manager",
        "app.morphe.manager",
        listOf("0b6c9515afb195fac59601696ba0a7907a0b217ccf720b43148427ccf64343e7"),
        "Morphe",
        "أداة ترقيع مبنية على ReVanced Manager · User-friendly patcher based on Universal-ReVanced-Manager",
        featured = true,
        category = "tools",
        developer = "MorpheApp",
        assetPattern = "morphe-manager-[0-9.]+\\.apk$",
        guideAr =
          """
          ما هو: أداة مفتوحة المصدر ترقّع تطبيقًا لديك مسبقًا وتثبّت نسخة معدّلة منه، مبنية على Universal-ReVanced-Manager بواجهة أبسط.

          أول إعداد:
          1. ثبّته من هنا وافتحه، وامنحه صلاحية التثبيت عند أول ترقيع.
          2. اختر التطبيق المراد ترقيعه من القائمة (يحصل على الحزمة الأصلية الرسمية بنفسه) وحدّد الرقع من قائمة الرقع.

          الاستخدام: اضغط ترقيع وانتظر، ثم ثبّت الناتج؛ بعد التحديث الذاتي للتطبيق يُعاد فتحه تلقائيًا. يعمل مع Shizuku للتثبيت الصامت.

          مشاكل شائعة: إن فشل الترقيع غالبًا تغيّر التطبيق الأصلي؛ حدّث الرقع من داخله أو انتظر إصلاحًا. الترقيع يُلغي شهادة النسخة الأصلية، فلا تثبّت النسخة المعدّلة فوق الأصلية مباشرة — ألغِ تثبيت الأصلية أولًا، وبعض التطبيقات (مثل حساباتك) تحتاج تسجيل دخول من جديد.

          تنبيه: التطبيق بحد ذاته لا يحمل ولا يقدّم محتوى؛ أنت من يختار الرقع والتطبيق، وأنت مسؤول عن استخدامك وحقوق الخدمات التي تعتمد عليها.
          """.trimIndent(),
        guideEn =
          """
          What it is: an open-source tool that patches an app already on your device and installs a modified build of it, based on Universal-ReVanced-Manager with a simpler interface.

          First setup:
          1. Install it here, open it, and grant install permission at the first patch.
          2. Pick the app to patch from the list (it downloads the original official APK itself) and select the patches you want.

          Use: press patch, wait, then install the output; after the manager self-updates it reopens automatically. Works with Shizuku for silent installs.

          Common problems: a failed patch usually means the original app changed; update patches from inside the app or wait for a fix. Patching invalidates the original signature, so uninstall the original before installing the patched build, and accounts may need signing in again.

          Note: the app itself hosts and provides no content; you choose the app and patches, and you are responsible for your use and the terms of the services you rely on.
          """.trimIndent(),
      ),
      AppEntry(
        "openshelf",
        "wingedpanther/openshelf",
        "io.github.wingedpanther.openshelf",
        listOf("6565a3f09d5afc1dc30b2bcbab239348e6e597acf9462178d4b3f299ce87fcfb"),
        "Open Shelf",
        "متجر تطبيقات تلفاز مفتوحة المصدر · Open-source TV app store",
        featured = true,
        category = "tools",
        developer = "wingedpanther",
        license = "GPL-3.0",
        assetPattern = "^OpenShelf-[0-9.]+\\.apk$",
        platform = AppPlatform.Tv,
        guideAr =
          """
          ما هو: متجر لشاشات التلفاز يعرض آلاف تطبيقات التلفاز مفتوحة المصدر من GitHub في تصنيفات، مع تثبيت وتحديث بالريموت فقط واختيار ملف APK المناسب لمعالج جهازك، وواجهة عربية RTL. مفتوح المصدر برخصة GPL-3.0.

          أول إعداد:
          1. على التلفاز: ثبّته من هنا، أو أدخل كود Downloader الرسمي 3399820 ليجلب أحدث نسخة دائمًا.
          2. افتحه وامنحه صلاحية تثبيت التطبيقات عند أول تثبيت.
          3. تصفح التصنيفات أو ابحث بالاسم أو الصوت أو كود من خمسة أرقام.

          الاستخدام: يتحقق من مفتاح توقيع التطبيق قبل تحديثه ويعرض نتائج فحص الملف، ويحدّث نفسه بنفسه. رفيق الهاتف عبر رمز QR لتصفح الكتالوج وإرسال التطبيقات للتلفاز.

          مشاكل شائعة: المشروع حديث وإصداراته سريعة، وقد يحذّر Play Protect لحداثة مفتاح توقيعه وقدرته على تثبيت تطبيقات؛ ثبّت فقط ما تعرفه وتثق بمصدره. يحتاج إنترنت للاتصال بـ GitHub وكتالوجه.

          تنبيه: المتجر يعرض تطبيقات مطورين آخرين من GitHub؛ أنت مسؤول عما تثبّته وعن مشروعية استعماله.
          """.trimIndent(),
        guideEn =
          """
          What it is: a TV app store listing thousands of open-source TV apps from GitHub in categories, with remote-only install and update, picking the APK that fits your device processor, and an Arabic RTL interface. Open source under GPL-3.0.

          First setup:
          1. On the TV: install it here, or enter the official Downloader code 3399820 to always fetch the latest version.
          2. Open it and grant install permission at the first install.
          3. Browse categories or search by name, voice, or a five-digit code.

          Use: it verifies an app's signing key before updating it, shows file scan results, and updates itself. A phone companion over QR code lets you browse the catalog and send apps to the TV.

          Common problems: the project is young with fast releases, and Play Protect may warn because its signing key is new and it can install apps; only install what you know and trust. It needs internet to reach GitHub and its catalog.

          Note: the store lists other developers' apps from GitHub; you are responsible for what you install and for using it lawfully.
          """.trimIndent(),
      ),
      AppEntry(
        "maglev",
        "Kaos599/Maglev",
        "com.maglev",
        // v2 and v3 signing blocks carry different certificates (key rotation); accept both.
        listOf(
          "63e332b8961385b3ec06b5d0a20f5a41ef0adb41099e99c8633b0de2ded4da68",
          "9913874a02ec5ba8dc9ae4c7adc7384d369cac0241cc367ab19a775b4de22510",
        ),
        "Maglev",
        "محمّل فيديو وملفات وتورنت · Video, file and torrent downloader",
        featured = true,
        category = "tools",
        developer = "Kaos599",
        license = "GPL-3.0",
        assetPattern = "arm64-v8a\\.apk$",
        guideAr =
          """
          ما هو: محمّل فيديو وملفات وتورنت مجاني بلا إعلانات أو تتبع، مفتوح المصدر برخصة GPL-3.0، يعمل على أندرويد 7 فأعلى. النسخة هنا لمعمارية arm64.

          أول إعداد:
          1. ثبّته من هنا وافتحه، وامنحه صلاحية التخزين أو الإشعارات عند طلبها.
          2. اختر مجلد التنزيل من الإعدادات إن أردت غير الافتراضي.

          الاستخدام: الصق رابط فيديو أو ملف أو رابط مغناطيسي وابدأ التنزيل، وتابع التقدم والسرعة من قائمة التنزيلات، وأوقف واستأنف متى شئت.

          مشاكل شائعة: بعض المواقع تغيّر صفحاتها فتفشل روابطها حتى يحدّث المطور دعمه؛ حدّث التطبيق من هنا أولًا. التنزيلات الكبيرة تحتاج مساحة واتصالًا ثابتًا، وفعّل استثناء البطارية إن توقفت التنزيلات في الخلفية.

          تنبيه: التطبيق أداة تنزيل فقط؛ نزّل فقط ما تملك حق تنزيله، وأنت مسؤول عن المحتوى الذي تحصل عليه.
          """.trimIndent(),
        guideEn =
          """
          What it is: a free video, file and torrent downloader with no ads or tracking, open source under GPL-3.0, for Android 7 and up. This build is for arm64 devices.

          First setup:
          1. Install it here, open it, and grant storage or notification permission when asked.
          2. Pick a download folder in Settings if you want a different one.

          Use: paste a video or file link or a magnet link and start the download, follow progress and speed in the downloads list, and pause or resume anytime.

          Common problems: some sites change their pages and their links break until the developer updates support; update the app from here first. Large downloads need space and a stable connection, and exempt it from battery optimization if background downloads stop.

          Note: the app is only a download tool; download only what you have the right to download, and you are responsible for the content you obtain.
          """.trimIndent(),
      ),
      AppEntry(
        "artcraft-launcher",
        "MostafaXS1/artcraft-android",
        "com.artcraft.launcher",
        listOf("418ccf40e98d16cbe60b0066f8debfe7a6a5b969b415f0ba65cde45cc8573f46"),
        "ArtCraft Launcher",
        "منصّة أدوات إبداعية سطح المكتب على أندرويد · Creative desktop tools from PC, on Android",
        featured = true,
        category = "tools",
        developer = "MostafaXS1",
        license = "MIT",
        assetPattern = "Artcraft-launcher\\.apk$",
        guideAr =
          """
          ما هو: مشغّل (launcher) يقدّم عائلة ArtCraft — عشرات أدوات التصميم والرسم والفيديو وغيرها المعروفة على الحاسوب — كتطبيقات أندرويد معرّبة الجهاز تدعم اللمس ولوحات المفاتيح والفأرة، ويستخدمه لتثبيت التطبيقات وتحديثها من مصدرها الرسمي.

          أول إعداد:
          1. ثبّت المشغّل من هنا ثم افتحه.
          2. اختر الأداة التي تريدها من كتالوج المشغّل (مثل PhotoCraft وPDFCraft وWordCraft) وثبّتها منه؛ هو المسؤول عن التحميل والتحديث.
          3. أدوات التصميم تعمل بشكل أفضل مع فأرة ولوحة مفاتيح؛ على اللمس وحده تتوفر نظيرات مكيّفة.

          الاستخدام: افتح أي أداة من المشغّل، واحفظ ملفاتك على الجهاز أو عبر اختيار ملفات النظام (SAF). التحديث من داخل المشغّل يحافظ على تقدمك.

          مشاكل شائعة: إن رفض التحديث غالبًا لأن نسخة الأداة مثبتة من مصدر آخر — ثبّتها من المشغّل نفسه فقط. إن نقص خط أو مكوّن فأعد تحميل الأداة من المشغّل.

          تنبيه: هذا المشروع مستقل غير رسمي وغير تابع لـArtCraft/Storytold ويعمل بترخيص MIT، ويركّب حزمًا مبنية محليًا من المستودعات الرسمية. شهادة المشغّل نفسه ثابتة عبر آخر ثلاث إصدارات (تحقق 2026-12-23)، لكن توقيع تطبيقات العائلة قد يتغيّر بين الإصدارات؛ عند تحديث أداة فشل فألغِ تثبيتها وأعد تثبيتها من المشغّل.
          """.trimIndent(),
        guideEn =
          """
          What it is: a launcher that brings the ArtCraft family — dozens of known desktop creative tools for design, drawing, video and more — to Android as device-adapted apps supporting touch, keyboards and mice, and uses it to install and update those apps from their official source.

          First setup:
          1. Install the launcher here, then open it.
          2. Pick the tool you want from the launcher's catalog (such as PhotoCraft, PDFCraft, WordCraft) and install it through the launcher; it handles download and updates.
          3. The design tools work best with a mouse and keyboard; touch-only devices get adapted equivalents.

          Use: open any tool from the launcher and save files on the device or through system file picking (SAF). Updating from inside the launcher keeps your progress.

          Common problems: an update refusing to install usually means the tool was installed from another source — install tools through this launcher only. A missing font or component means re-download the tool from the launcher.

          Note: this is an independent unofficial project, not affiliated with ArtCraft/Storytold, licensed MIT, and ships locally built packages from official repositories. The launcher's own certificate is stable across the last three releases (verified 2026-12-23), but suite apps' signatures can change between versions; if a tool update fails, uninstall it and reinstall it through the launcher.
          """.trimIndent(),
      ),
      AppEntry(
        "meetube",
        "yashoncode/meetube",
        "io.yash.meetube",
        listOf("b2f94a9a0952648553928649b71855c46053941fd02b7275e9920a48aeb4da29"),
        "MeeTube",
        "عميل يوتيوب ويوتيوب ميوزيك للجوال بواجهة زجاجية · YouTube and YouTube Music client for phone with a liquid glass UI",
        featured = true,
        category = "entertainment",
        developer = "yashoncode",
        license = "GPL-3.0",
        assetPattern = "MeeTube_[0-9.]+_universal\\.apk$",
        platform = AppPlatform.Phone,
        guideAr =
          """
          ما هو: عميل مفتوح المصدر ليوتيوب ويوتيوب ميوزيك في تطبيق واحد بواجهة زجاجية أنيقة، بلا إعلانات.

          أول إعداد:
          1. ثبّته من هنا وافتحه واختر لغتك.
          2. سجّل الدخول بحسابك إن أردت اشتراكاتك وسجلّك، أو استخدمه دون حساب.
          3. اضبط جودة التشغيل الافتراضية والتنزيل من الإعدادات.

          الاستخدام: تصفّح الرئيسية والاشتراكات والبحث، شغّل الصوتيات في الخلفية مع كلمات الأغاني المزامنة، ونزّل الفيديو للاستخدام دون إنترنت.

          مشاكل شائعة: إن توقف التشغيل فحدّث التطبيق أولًا لأن يوتيوب يغيّر واجهاته باستمرار. لشاشة التلفاز ثبّت بطاقة MeeTube TV.

          تنبيه: التطبيق لا يقدّم محتوى؛ يعرض ما هو متاح علنًا على يوتيوب، وأنت مسؤول عن حسابك واستخدامك.
          """.trimIndent(),
        guideEn =
          """
          What it is: an open-source client that combines YouTube and YouTube Music in one app with a clean liquid-glass UI and no ads.

          First setup:
          1. Install it here, open it and pick your language.
          2. Sign in with your account for subscriptions and history, or use it signed out.
          3. Set default playback quality and downloads in Settings.

          Use: browse Home, Subscriptions and Search; play audio in the background with synced lyrics; download videos for offline use.

          Common problems: if playback stops, update the app first because YouTube changes its interfaces often. For TV screens install the MeeTube TV card.

          Note: the app provides no content; it shows only what is publicly available on YouTube, and you are responsible for your account and use.
          """.trimIndent(),
      ),
      AppEntry(
        "jellyfin-androidtv",
        "jellyfin/jellyfin-androidtv",
        "org.jellyfin.androidtv",
        listOf("d881796ed2a67ff6ef9f676828723c6b1fa18e09388962cba4abc4a594a69131"),
        "Jellyfin for Android TV",
        "عميل Jellyfin الرسمي للتلفاز لبثّ مكتبتك من سيرفرك · Official Jellyfin client for Android TV, streaming your own server library",
        featured = true,
        category = "entertainment",
        developer = "Jellyfin",
        license = "GPL-2.0",
        assetPattern = "jellyfin-androidtv-v[0-9.]+-release\\.apk$",
        platform = AppPlatform.Tv,
        guideAr =
          """
          ما هو: عميل Jellyfin الرسمي لشاشات التلفاز، يشغّل مكتبتك الخاصة من أفلام ومسلسلات وموسيقى من سيرفر Jellyfin الذي تديره أنت.

          أول إعداد:
          1. ثبّته على التلفاز وافتحه.
          2. أدخل عنوان سيرفر Jellyfin على شبكتك المنزلية.
          3. سجّل الدخول بحساب السيرفر واختر المكتبة، أو استخدم الدخول السريع برمز من المتصفح.

          الاستخدام: تنقّل بالريموت بين المكتبات وأكمل ما توقّفت عنده، واختر الصوت والترجمة قبل التشغيل.

          مشاكل شائعة: إن لم يتصل بالسيرفر فتأكد أن التلفاز والسيرفر على الشبكة نفسها وأن العنوان والمنفذ صحيحان. مشاكل الصوت أو الترجمة غالبًا من إعدادات السيرفر لا التطبيق.

          تنبيه: التطبيق مشغّل فقط؛ لا يوفّر أي محتوى. هذا الإصدار للتلفاز فقط.
          """.trimIndent(),
        guideEn =
          """
          What it is: the official Jellyfin client for Android TV. It plays your own movie, series and music library from the Jellyfin server you run.

          First setup:
          1. Install it on the TV and open it.
          2. Enter your Jellyfin server address on the home network.
          3. Sign in with the server account and pick a library, or use quick connect with a code from your browser.

          Use: move between libraries with the remote and resume where you stopped; pick audio and subtitles before playback.

          Common problems: if the server is not reachable, check that the TV and the server share the network and that the address and port are right. Audio or subtitle issues usually come from the server settings, not the app.

          Note: the app is a player only and provides no content. This build is for TV only.
          """.trimIndent(),
      ),
      AppEntry(
        "moonlight",
        "moonlight-stream/moonlight-android",
        "com.limelight",
        listOf("d6ce3a4df15060fe488fe52441a549dee4ba199b36e2cb1ed9085cca8bfa1aca"),
        "Moonlight",
        "بث ألعاب الكمبيوتر إلى الجوال والتلفاز بجودة عالية · Stream your PC games to phone and TV at high quality",
        featured = true,
        category = "entertainment",
        developer = "Moonlight Stream",
        license = "GPL-3.0",
        assetPattern = "^app-nonRoot-release\\.apk$",
        platform = AppPlatform.Both,
        guideAr =
          """
          ما هو: عميل بثّ ألعاب مفتوح المصدر يستقبل شاشة الكمبيوتر وألعابه على الجوال والتلفاز عبر Sunshine أو NVIDIA GameStream، بجودة عالية وزمن استجابة منخفض.

          أول إعداد:
          1. ثبّت Sunshine على الكمبيوتر (أو استخدم GameStream على كروت NVIDIA المدعومة).
          2. ثبّته هنا واتركه يبحث عن الكمبيوتر على الشبكة نفسها.
          3. اربط الجهاز برقم PIN يظهر على الشاشة في الطرفين.

          الاستخدام: اختر سطح المكتب أو أي لعبة من قائمة الكمبيوتر، وأضف أزرار تحكّم لمسية أو اربط يدًا أو جهاز تحكم.

          مشاكل شائعة: إن لم يظهر الكمبيوتر فتأكد من الشبكة نفسها ومن إذن جدار الحماية لـSunshine. معالج الضعيف في التلفاز قد يحتاج تقليل الدقة أو معدل البت.
          """.trimIndent(),
        guideEn =
          """
          What it is: an open-source game-streaming client that shows your PC screen and games on phone and TV through Sunshine or NVIDIA GameStream, at high quality and low latency.

          First setup:
          1. Install Sunshine on the PC (or use GameStream on supported NVIDIA cards).
          2. Install it here and let it find the PC on the same network.
          3. Pair the device with the PIN shown on screen on both sides.

          Use: pick the desktop or any game from the PC list, and add on-screen touch controls or pair a controller.

          Common problems: if the PC is not listed, check that both devices share the network and allow Sunshine through the firewall. A weak TV chip may need lower resolution or bitrate.
          """.trimIndent(),
      ),
      AppEntry(
        "voice",
        "PaulWoitaschek/Voice",
        "de.ph1b.audiobook",
        listOf("11a4caee0ba3eb5a352d1125abd32925209e896015a5d9ca0fd9f82dae204faa"),
        "Voice",
        "مشغّل كتب صوتية هادئ بلا إعلانات لملفاتك · Calm ad-free audiobook player for your own files",
        featured = true,
        category = "entertainment",
        developer = "Paul Woitaschek",
        license = "GPL-3.0",
        assetPattern = "^voice-foss-release\\.apk$",
        platform = AppPlatform.Phone,
        guideAr =
          """
          ما هو: مشغّل كتب صوتية هادئ وبسيط بلا إعلانات، يشغّل ملفاتك الصوتية المحفوظة على جهازك مباشرة.

          أول إعداد:
          1. ثبّته وافتحه ووافق على إذن الوصول للملفات.
          2. اختر المجلدات التي تحفظ فيها كتبك الصوتية.
          3. اضبط سرعة القراءة ومؤقّت النوم وباقي الخيارات من الإعدادات.

          الاستخدام: يستأنف من حيث توقّفت تلقائيًا، ويدعم الفصول والعلامات وسرعات القراءة، ويعمل مع سماعاتك وAndroid Auto.

          تنبيه: هذه هي النسخة المفتوحة المصدر (FOSS) بلا أي مكوّن غير حر.
          """.trimIndent(),
        guideEn =
          """
          What it is: a calm, simple audiobook player with no ads that plays DRM-free audio files already saved on your device.

          First setup:
          1. Install and open it, then allow file access.
          2. Pick the folders where you keep your audiobooks.
          3. Set playback speed, sleep timer and other options in Settings.

          Use: it resumes automatically where you stopped, and supports chapters, bookmarks and speed control, and works with headphones and Android Auto.

          Note: this is the free open-source (FOSS) build with no non-free components.
          """.trimIndent(),
      ),
      AppEntry(
        "k9mail",
        "thunderbird/thunderbird-android",
        "com.fsck.k9",
        listOf("55c8a523b97335f5bf60dfe8a9f3e1dde744516d9357e80a925b7b22e4f55524"),
        "K-9 Mail",
        "بريد إلكتروني مفتوح المصدر لحسابات متعددة · Open-source email client for multiple accounts",
        featured = true,
        category = "tools",
        developer = "Thunderbird",
        license = "Apache-2.0",
        assetPattern = "^k9mail-[0-9][0-9.]*\\.apk$",
        platform = AppPlatform.Phone,
        guideAr =
          """
          ما هو: تطبيق بريد إلكتروني مفتوح المصدر من عائلة Thunderbird، يدعم عدة حسابات IMAP وPOP3.

          أول إعداد:
          1. ثبّته وأضف بريدك؛ يكتشف الإعدادات تلقائيًا في أغلب المزوّدين.
          2. اسمح بالإشعارات إن أردت تنبيهات فورية.
          3. اختر الصناديق التي تريد مزامنتها.

          الاستخدام: صندوق موحّد لكل حساباتك، وبحث سريع، وتصوّر HTML، وتوقيع وتنظيم بالوسوم.

          مشاكل شائعة: فشل الدخول مع Gmail أو Yahoo أو غيرهما يحتاج كلمة مرور تطبيق أو موافقة OAuth من المزوّد.
          """.trimIndent(),
        guideEn =
          """
          What it is: an open-source email client from the Thunderbird family that supports several IMAP and POP3 accounts.

          First setup:
          1. Install it and add your email; setup is detected automatically for most providers.
          2. Allow notifications if you want instant alerts.
          3. Choose which folders to sync.

          Use: one unified inbox for all accounts, fast search, HTML view, signatures and tag-based organization.

          Common problems: sign-in failures with Gmail, Yahoo or others usually need an app password or OAuth approval from the provider.
          """.trimIndent(),
      ),
      AppEntry(
        "gentv",
        "Elaine-Lynn/GenTV",
        "com.gentv.tv",
        listOf("8d5b5378f9056880f3036d44bc2f4a48322141fbb8d8bc91951d61a4652d997f"),
        "GenTV",
        "لانشر تلفاز بلا إعلانات مع رفيق جوال · Ad-free Android TV launcher with a phone companion",
        featured = true,
        category = "entertainment",
        developer = "Elaine-Lynn",
        license = "MIT",
        assetPattern = "^gentv-tv-v[0-9.]+-code[0-9]+\\.apk$",
        platform = AppPlatform.Tv,
        guideAr =
          """
          ما هو: لانشر بديل لشاشات Android TV وGoogle TV بلا إعلانات، مع رفيق جوال اختياري للتثبيت والتنظيف والتحكم.

          أول إعداد:
          1. ثبّته على التلفاز وافتحه.
          2. اجعله الشاشة الرئيسية الافتراضية عند طلب النظام.
          3. رتّب تطبيقاتك وخلفياتك من الإعدادات أو من التطبيق الرفيق على الجوال.

          الاستخدام: شاشة رئيسية بصفوف تطبيقات منسّقة وخلفيات حيّة، مع دعم كامل للريموت ومدخلات المصادر.

          مشاكل شائعة: إن لم يظهر كخيار رئيسية فافتح إعدادات التلفاز ثم التطبيقات الافتراضية واختر GenTV. رفيق الجوال متاح من موقع المشروع الرسمي.

          تنبيه: التطبيق لا يوفّر محتوى، وأي تغيير في تطبيقات النظام يتم بتأكيدك ويمكن التراجع عنه.
          """.trimIndent(),
        guideEn =
          """
          What it is: an ad-free alternative launcher for Android TV and Google TV, with an optional phone companion for setup, cleanup and remote control.

          First setup:
          1. Install it on the TV and open it.
          2. Make it the default home when the system asks.
          3. Arrange your apps and wallpapers from its settings or from the companion app on your phone.

          Use: a clean home with tidy app rows and live wallpapers, fully remote-friendly, plus input-source switching.

          Common problems: if it is not offered as home, open TV settings, then default apps, and pick GenTV. The phone companion is available from the project's official site.

          Note: the app provides no content; any change to system apps is made with your confirmation and can be reverted.
          """.trimIndent(),
      ),
      AppEntry(
        "oneplay",
        "xskysharma/1-play",
        "app.bbmtube.player",
        listOf("ffa386eedfb46e2431ec1b3be727c57a66ee3ecbf636c5b4039051adb5edb5ba"),
        "1-play",
        "عميل يوتيوب بديل بلا حساب جوجل · Independent YouTube player without a Google account",
        featured = true,
        category = "entertainment",
        developer = "Aakash Sharma",
        license = "GPL-3.0",
        assetPattern = "^1-play-[0-9.]+\\.apk$",
        platform = AppPlatform.Phone,
        guideAr =
          """
          ما هو: عميل يوتيوب بديل (BBM-Tube سابقًا) يعمل دون حساب جوجل: تتابع القنوات من قائمة محلية وتشغّل الصوت والفيديو في الخلفية.

          أول إعداد:
          1. ثبّته وافتحه واختر لغتك.
          2. انقل اشتراكاتك من نسخة احتياطية إن كانت لديك.
          3. اضبط الجودة الافتراضية من الإعدادات.

          الاستخدام: تابع القنوات دون حساب، شغّل في الخلفية، ارجع بالبث المباشر، وانقل اشتراكاتك بين أجهزتك عبر رمز QR على شبكتك.

          مشاكل شائعة: إن توقف التشغيل فحدّث التطبيق أولًا. لشاشة التلفاز ثبّت بطاقة 1-play TV.

          تنبيه: التطبيق لا يقدّم محتوى؛ يعرض ما هو متاح علنًا على يوتيوب.
          """.trimIndent(),
        guideEn =
          """
          What it is: an independent YouTube player (formerly BBM-Tube) that works without a Google account: follow channels from a local list and play audio and video in the background.

          First setup:
          1. Install it, open it and pick your language.
          2. Bring your subscriptions over from a backup if you have one.
          3. Set default quality in Settings.

          Use: follow channels without an account, play in the background, rewind live streams, and move subscriptions between devices by QR code on your own network.

          Common problems: if playback stops, update the app first. For TV screens install the 1-play TV card.

          Note: the app provides no content; it shows only what is publicly available on YouTube.
          """.trimIndent(),
      ),
      AppEntry(
        "oneplay-tv",
        "xskysharma/1-play",
        "app.bbmtube.tv",
        listOf("ffa386eedfb46e2431ec1b3be727c57a66ee3ecbf636c5b4039051adb5edb5ba"),
        "1-play TV",
        "نسخة 1-play لشاشات التلفاز بلا حساب جوجل · The 1-play build for Android TV screens, no Google account",
        featured = true,
        category = "entertainment",
        developer = "Aakash Sharma",
        license = "GPL-3.0",
        assetPattern = "^1-play-Android-TV-[0-9.]+\\.apk$",
        platform = AppPlatform.Tv,
        guideAr =
          """
          ما هو: نسخة 1-play لشاشات Android TV من عميل يوتيوب البديل (BBM-Tube سابقًا)، تعمل دون حساب جوجل وبريموت التحكم.

          أول إعداد:
          1. ثبّته على التلفاز وافتحه واختر لغتك.
          2. تابع قنواتك من قائمة محلية، أو امسح رمز QR لنقل اشتراكاتك من تطبيق 1-play على جوالك.
          3. اضبط الجودة الافتراضية من الإعدادات.

          الاستخدام: تنقّل بالريموت بين الرئيسية والاشتراكات والبحث، وشغّل الفيديو وارجع بالبث المباشر.

          مشاكل شائعة: إن توقف التشغيل فحدّث التطبيق أولًا لأن يوتيوب يغيّر واجهاته باستمرار.

          تنبيه: التطبيق لا يقدّم محتوى؛ يعرض ما هو متاح علنًا على يوتيوب. هذا الإصدار للتلفاز فقط.
          """.trimIndent(),
        guideEn =
          """
          What it is: the Android TV build of the independent YouTube player 1-play (formerly BBM-Tube), working without a Google account and built for the remote.

          First setup:
          1. Install it on the TV, open it and pick your language.
          2. Follow channels from a local list, or scan the QR code to move subscriptions from 1-play on your phone.
          3. Set default quality in Settings.

          Use: browse Home, Subscriptions and Search with the remote, play videos and rewind live streams.

          Common problems: if playback stops, update the app first because YouTube changes its interfaces often.

          Note: the app provides no content; it shows only what is publicly available on YouTube. This build is for TV only.
          """.trimIndent(),
      ),
    )
}
