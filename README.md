# Mi5G Manager

تطبيق **Mi5G Manager** يجمع تطبيقات Midroid ويفحص إصدارات GitHub Releases. الواجهة عربية افتراضياً وتدعم الإنجليزية، الهواتف وAndroid TV، والوضعين الفاتح والداكن.

## لقطات الشاشة

![الرئيسية على الهاتف](docs/screenshots/home_phone.png)

![الإعدادات](docs/screenshots/settings_phone.png)

![حول التطبيق](docs/screenshots/about_phone.png)

![الرئيسية على Android TV](docs/screenshots/home_tv.png)

## الميزات

- فحص إصدارات GitHub مع ETag والتعامل مع حدود الطلبات.
- تنزيل APK بعد اختيار الإصدار، والتحقق من SHA-256 وتوقيع التطبيق قبل التثبيت.
- فتح التطبيقات المثبتة، وعرض سجل التغييرات.
- فحص تلقائي دوري عبر WorkManager وإشعارات اختيارية.
- التطبيق لا يحدّث نفسه؛ مستودع Mi5G Manager خاص، لذا نزّل النسخ الجديدة يدوياً.

## التطبيقات

| التطبيق | الحزمة | المستودع |
| --- | --- | --- |
| Mi5G Manager | `com.midroid.hub` | [mi5g-hub](https://github.com/al3nkboot/mi5g-hub) |
| Mi5G TV | `com.midroid.mi5gtv` | [mi5g-tv](https://github.com/al3nkboot/mi5g-tv) |
| Mi5G DL | `com.midroid.mi5gdl` | [mi5g-dl](https://github.com/al3nkboot/mi5g-dl) |
| Mi5G Check | `com.midroid.mi5gcheck` | [mi5g-check](https://github.com/al3nkboot/mi5g-check) |
| مصاريفي | `com.midroid.masarifi` | [masarifi](https://github.com/al3nkboot/masarifi) |
| مواقيتي | `com.midroid.prayertimes` | [Mi5G-prayer-2.0](https://github.com/al3nkboot/Mi5G-prayer-2.0) |
| عالم الكتب | `com.midroid5g.booksworld` | [books-world](https://github.com/al3nkboot/books-world) |
| Mi5G Debloat | `com.midroid.debloat` | [mi5g-debloat](https://github.com/al3nkboot/mi5g-debloat) |
| مواقيتي TV | `com.midroid.mawaqititv` | [mawaqiti-tv](https://github.com/al3nkboot/mawaqiti-tv) |
| Mi5G Drive | `com.midroid.mi5gdrive` | [mi5g-drive](https://github.com/al3nkboot/mi5g-drive) |
| AgentOne | `com.midroid.agentone` | [agentone-android](https://github.com/al3nkboot/agentone-android) |
| BitChord Mi5G Lite | `com.music.bitchord.mi5g` | [BitChord-Mi5G](https://github.com/al3nkboot/BitChord-Mi5G) |

## تطبيقات مميزة

قسم مستقل لتطبيقات خارجية مفتوحة المصدر من اختيار @midroid5G، مع تعليمات استخدام عربية وإنجليزية داخل التطبيق. التثبيت والتحديث من إصدارات مطوّريها الرسمية على GitHub مع التحقق من بصمة التوقيع، عدا Stremio فبطاقته رابط لصفحته الرسمية لعدم نشره إصدارات GitHub. هذه التطبيقات لا تقدّم محتوى؛ المستخدم مسؤول عن مصادره.

- ترفيه وبث: SmartTube، Nuvio، Nuvio TV، Stremio، CloudStream، Stremio Origin، Stream Goat
- أدوات وأمان: LocalSend، Aegis Authenticator، KeePassDX، Breezy Weather، HeliBoard، Hail، Shizuku

## البناء

يتطلب JDK 21 لتشغيل Gradle وAndroid SDK 35 (يُبنى الكود على Java 17). شغّل `./gradlew --no-daemon assembleRelease`.
للتوقيع، عيّن `MI5G_HUB_SIGNING` إلى ملف خصائص خارجي يحوي `storeFile`, `storePassword`, `keyAlias`, `keyPassword`. المسار الافتراضي `/workspace/apps/mi5g-hub-release-keystore/signing.properties`. لا تضع ملف التوقيع أو المفتاح في المستودع. عند غيابه يُبنى APK غير موقّع.

## الروابط والخصوصية

- PayPal: https://paypal.me/Midroid5G
- X: [@midroid5G](https://x.com/midroid5G)
- [سياسة الخصوصية](docs/privacy-policy.md)

---

# Mi5G Manager

A bilingual Android app for checking GitHub releases for Midroid apps.

## Screenshots

![Home on phone](docs/screenshots/home_phone.png)

![Settings](docs/screenshots/settings_phone.png)

![About](docs/screenshots/about_phone.png)

![Home on Android TV](docs/screenshots/home_tv.png) It supports phones and Android TV, light and dark themes, release caching, APK downloads with SHA-256 and signing-certificate verification, periodic update checks, and optional notifications.

Mi5G Manager updates itself from its public GitHub releases: it appears in its own catalog, checks the latest release, verifies the signing certificate, and installs only when you tap Update.

| App | Package | Repository |
| --- | --- | --- |
| Mi5G TV | `com.midroid.mi5gtv` | [mi5g-tv](https://github.com/al3nkboot/mi5g-tv) |
| Mi5G DL | `com.midroid.mi5gdl` | [mi5g-dl](https://github.com/al3nkboot/mi5g-dl) |
| Mi5G Check | `com.midroid.mi5gcheck` | [mi5g-check](https://github.com/al3nkboot/mi5g-check) |
| مصاريفي | `com.midroid.masarifi` | [masarifi](https://github.com/al3nkboot/masarifi) |
| مواقيتي | `com.midroid.prayertimes` | [Mi5G-prayer-2.0](https://github.com/al3nkboot/Mi5G-prayer-2.0) |
| عالم الكتب | `com.midroid5g.booksworld` | [books-world](https://github.com/al3nkboot/books-world) |
| Mi5G Debloat | `com.midroid.debloat` | [mi5g-debloat](https://github.com/al3nkboot/mi5g-debloat) |
| مواقيتي TV | `com.midroid.mawaqititv` | [mawaqiti-tv](https://github.com/al3nkboot/mawaqiti-tv) |
| Mi5G Drive | `com.midroid.mi5gdrive` | [mi5g-drive](https://github.com/al3nkboot/mi5g-drive) |
| AgentOne | `com.midroid.agentone` | [agentone-android](https://github.com/al3nkboot/agentone-android) |
| BitChord Mi5G Lite | `com.music.bitchord.mi5g` | [BitChord-Mi5G](https://github.com/al3nkboot/BitChord-Mi5G) |

## Featured apps

A separate section of external open-source apps picked by @midroid5G, with Arabic and English how-to guides inside the app. Installs and updates come from their developers' official GitHub releases with signing-certificate verification, except Stremio, whose card links to its official page because it publishes no GitHub releases. These apps provide no content; users are responsible for their own sources.

- Entertainment & streaming: SmartTube, Nuvio, Nuvio TV, Stremio, CloudStream, Stremio Origin, Stream Goat
- Tools & security: LocalSend, Aegis Authenticator, KeePassDX, Breezy Weather, HeliBoard, Hail, Shizuku

Build with JDK 21 and Android SDK 35 using `./gradlew --no-daemon assembleRelease`. Set `MI5G_HUB_SIGNING` to an external properties file containing `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`; default path: `/workspace/apps/mi5g-hub-release-keystore/signing.properties`. Never commit signing credentials. Missing signing properties produce an unsigned release APK.

Support: [PayPal](https://paypal.me/Midroid5G) · [@midroid5G](https://x.com/midroid5G) · [Privacy policy](docs/privacy-policy.md).
