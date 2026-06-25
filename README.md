# Cyber Expert — Android xavfsizlik ilovasi

Telefondagi shubhali/zararli ilovalarni aniqlaydigan, ekranda va ovozda (o'zbek tilida)
ogohlantiradigan, butun tahlilni faqat qurilmaning o'zida bajaradigan ilova.

## 1. Loyiha strukturasi

```
CyberExpert/
├── app/
│   ├── google-services.json   ← BU YERGA HAQIQIY FAYLNI QO'YING (pastga qarang)
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/cyberexpert/security/
│       │   ├── CyberExpertApp.kt           — anonim "o'rnatildi" hisoblagichi
│       │   ├── data/ScanModels.kt          — ma'lumot modellari
│       │   ├── scanner/                    — AppScanner, RiskScoreCalculator, PackageChangeReceiver
│       │   ├── whitelist/WhitelistManager.kt — false-positive himoyasi
│       │   ├── tts/AlertManager.kt         — ovozli ogohlantirish (TTS)
│       │   ├── service/                   — fon xizmati + boot receiver
│       │   ├── util/SettingsStore.kt       — sozlamalarni saqlash
│       │   └── ui/                         — Dashboard, Alert, Settings, History, PrivacyPolicy
│       └── res/
│           ├── values(-uz)/strings.xml     — barcha matnlar
│           ├── layout/                     — ekran tarhlari
│           └── drawable/                   — ikonkalar va fonlar
├── build.gradle.kts
└── settings.gradle.kts
```

## 2. Build qilishdan oldin — MAJBURIY qadamlar

### A) Firebase'ni ulang (anonim o'rnatish hisoblagichi uchun)
1. https://console.firebase.google.com ga kiring, yangi loyiha yarating (masalan "cyber-expert").
2. Android ilova qo'shing, paket nomi: `com.cyberexpert.security`
3. Yuklab olingan haqiqiy `google-services.json` faylini `app/google-services.json` o'rniga qo'ying.
4. Firebase Console > Analytics yoqilganligini tekshiring — shu orqali "nechta qurilmaga o'rnatilgani" statistikasi ko'rinadi (Firebase Console'ning o'zida, "anonymous_install" hodisasi bo'yicha).

### B) Oq ro'yxat xeshlarini to'ldiring (false-positive'larni kamaytirish uchun)
`WhitelistManager.kt` faylidagi `officialSignatures` map'i hozir **PLACEHOLDER** qiymatlar bilan to'ldirilgan. Productionga chiqarishdan oldin:
1. Har bir rasmiy ilovaning (TeamViewer, AnyDesk, Telegram va h.k.) haqiqiy APK faylini Play Store'dan yuklab oling.
2. SHA-256 imzo xeshini hisoblang (masalan `apksigner` yoki `keytool -printcert -jarfile app.apk` orqali).
3. Haqiqiy xeshlarni kodga qo'ying. Bu qadamni o'tkazib yuborsangiz, oq ro'yxat ishlamaydi va false-positive xavfi oshadi.

> Tavsiya: bu ro'yxatni 200-300+ ilova bilan to'ldirib, alohida `assets/whitelist.json` faylga ko'chirib, ilova ichida o'qish — kelajakda yangilashni osonlashtiradi.

## 3. Loyihani qurish

Android Studio (Ladybug yoki undan keyingi versiya) o'rnatilgan bo'lishi kerak.

1. Android Studio'da **Open** → `CyberExpert` papkasini tanlang.
2. Gradle sync avtomatik boshlanadi (birinchi marta internet kerak — kutubxonalarni yuklab oladi).
3. `Build > Generate Signed Bundle / APK` orqali:
   - **AAB (Android App Bundle)** — Play Store uchun shart bo'lgan format.
   - Yangi keystore yaratish (`Build > Generate Signed Bundle` ichida "Create new" tugmasi) — bu faylni **JUDA EHTIYOTLIK BILAN saqlang**, yo'qotilsa ilovani keyinchalik yangilab bo'lmaydi.

## 4. Telefonda sinash

```
adb install app/build/outputs/apk/debug/app-debug.apk
```
yoki shunchaki APK faylni telefonga ko'chirib, "Noma'lum manbalardan o'rnatish"ni yoqib, qo'lda o'rnatish mumkin.

Birinchi ishga tushganda quyidagilarni tasdiqlash kerak bo'ladi:
- Bildirishnoma yuborish ruxsati (Android 13+)
- Fon rejimida ishlash (ba'zi qurilmalarda batareya optimizatsiyasidan chiqarish so'raladi)

## 5. Play Store'ga chiqarish — qadamlar

1. **Google Play Console** hisobini oching: https://play.google.com/console (bir martalik $25 ro'yxatdan o'tish to'lovi).
2. **Yangi ilova yarating** → nomi: "Cyber Expert", toifasi: Tools yoki Security.
3. **Store listing**:
   - Qisqa tavsif (80 belgi) va to'liq tavsif (4000 belgigacha) — o'zbek va ingliz tillarida tayyorlang.
   - Skrinshotlar: kamida 2 ta telefon skrinshoti (min 320px, max 3840px) — Dashboard, Alert, Settings ekranlaridan oling.
   - Ilova ikonkasi: 512×512px PNG (yuqorida yaratilgan `ic_shield_foreground` asosida dizaynerda to'liq ikonka tayyorlang).
   - Feature graphic: 1024×500px banner.
4. **Maxfiylik siyosati URL** — bu MAJBURIY. `privacy_policy_full_text` matnini oddiy veb-sahifaga (masalan GitHub Pages, Google Sites) joylashtirib, URL'ni Play Console'ning "Privacy policy" maydoniga qo'ying.
5. **Data safety** bo'limi (Play Console'da) — bu yerda quyidagicha belgilang:
   - "App activity" / "App info and performance" → **yo'q** deb belgilang, chunki skanerlash ma'lumotlari serverga yuborilmaydi.
   - Faqat anonim "App interactions" (Firebase Analytics install hodisasi) ni belgilang, "anonymized" deb ko'rsating.
6. **Content rating** so'rovnomasini to'ldiring (Tools/Utility toifasi uchun odatda oddiy).
7. **Target audience**: kattalar (xavfsizlik ilovasi bolalar uchun emas).
8. AAB faylni yuklang, "Internal testing" orqali avval o'zingiz va bir nechta kishi bilan sinab ko'ring, keyin "Production"ga chiqaring.
9. Google tomonidan tekshirilish (review) odatda 1-7 kun davom etadi. **Diqqat**: Google bildirishnoma/fon xizmati ruxsatlarini qattiq tekshiradi — "Foreground Service" maqsadini aniq tushuntirgan tavsif yozing (yuqoridagi Manifest'da `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` allaqachon kiritilgan).

## 6. Muhim cheklov — halol eslatma

Android xavfsizlik siyosatiga ko'ra, hech qanday ilova boshqa ilovani **avtomatik** o'chira olmaydi yoki bloklay olmaydi (bu — Google tomonidan ataylab taqiqlangan, aks holda bu virusning o'zi qiladigan ishga aylanadi). Shu sababli "Ilovani ko'rib chiqish" tugmasi tizimning standart "Dastur haqida ma'lumot" sahifasini ochadi, va foydalanuvchi o'chirish/to'xtatish qarorini **o'zi** qabul qiladi. Bu — Play Store siyosatiga to'liq mos va ilovaning ishonchliligini oshiradi.

## 7. Keyingi yaxshilanishlar (tavsiya)

- Room database orqali skanerlash tarixini saqlash (hozir har safar qaytadan skanerlanadi).
- Oq ro'yxatni `assets/whitelist.json` ga ko'chirib, masofadan (Firebase Remote Config orqali, fayl tarkibini YUBORMASDAN) yangilab turish imkoniyati.
- Ingliz tilini ham `values-en` papkasiga qo'shish (hozir o'zbek va rus tillari mavjud).

## 8. Tillar

Ilova ikki tilda ishlaydi:
- **O'zbek** (`values-uz/strings.xml`) — asosiy til, shuningdek default (`values/strings.xml`) sifatida ham o'rnatilgan.
- **Rus** (`values-ru/strings.xml`) — zaxira til. Qurilma tili rus tiliga o'rnatilgan bo'lsa, Android avtomatik shu resursni tanlaydi. Maxfiylik siyosatining to'liq matni ham rus tilida tarjima qilingan.

Qurilma tili boshqa (masalan ingliz) bo'lsa, ilova standart `values/strings.xml` (o'zbekcha) ni ko'rsatadi — bu ataylab shunday qilingan, chunki ilovaning asosiy auditoriyasi o'zbek tilida so'zlashadi.

## 9. Batareya tejash

Ilova batareyani quyidagi yondashuvlar orqali tejaydi:

1. **Doimiy emas, davriy tekshiruv**: butun vaqt ishlaydigan og'ir fon jarayoni o'rniga, `WorkManager` orqali engil, vaqti-vaqtida ishlaydigan vazifa (`BackgroundScanWorker`) ishlatiladi — u ishini tugatib, darhol xotirani bo'shatadi.
2. **Batareya kam bo'lganda avtomatik kechiktirish**: `setRequiresBatteryNotLow(true)` sharti tufayli, agar tizim batareyani "kam" deb belgilagan bo'lsa, tekshiruv o'zi to'xtab, batareya tiklanganda davom etadi — bu uchun foydalanuvchi hech narsa qilishi shart emas.
3. **3 darajali tezlik tanlovi** (Sozlamalar > Skanerlash):
   - *Tez-tez* — har 2 soatda (maksimal himoya, ko'proq batareya);
   - *Muvozanatli* — har 6 soatda (standart, tavsiya etiladi);
   - *Batareyani tejash* — kuniga 1 marta (minimal sarf).
4. **"Batareya tejash rejimi" tugmasi**: yoqilganda, foydalanuvchi "Tez-tez" tanlovidan qat'i nazar, tizim avtomatik ravishda kamida "Muvozanatli" darajasiga tushiriladi — bu foydalanuvchini ortiqcha sozlamalar bilan charchatmaydigan, lekin batareyani hurmat qiluvchi standart xulq-atvor.
5. **WAKE_LOCK ishlatilmaydi**: ilova qurilmani uyqudan sun'iy ravishda uyg'otib turmaydi — barcha tekshiruvlar tizim allaqachon faol bo'lgan vaqtlarda (ekran yoniq, yoki WorkManager o'zi mos vaqtni tanlaganda) bajariladi.
6. **Doimiy bildirishnomani butunlay o'chirish imkoniyati**: "Fonda doimiy kuzatish" sozlamasi o'chirilganda, ham bildirishnoma, ham WorkManager vazifasi to'xtaydi — foydalanuvchi xohlasa, ilovani faqat "qo'lda tekshirish" rejimida ishlatishi mumkin, bu holda batareya sarfi deyarli nolga teng bo'ladi.

## 10. Telegram/Yuklab olishlardagi APK fayllarni kuzatish (APK Guard)

Bu funksiya foydalanuvchi Telegram, WhatsApp yoki boshqa messenjer orqali olgan `.apk` faylni **ochishga/o'rnatishga ulgurmasdan oldin** ogohlantiradi.

### Qanday ishlaydi

1. **`ApkFolderWatcher`** — `FileObserver` orqali Telegram (`Telegram/Telegram Documents`), WhatsApp va umumiy Yuklab olishlar papkalarini kuzatadi. Yangi `.apk` fayl paydo bo'lishi bilan signal beradi.
2. **`ApkFileAnalyzer`** — faylni `PackageManager.getPackageArchiveInfo()` orqali, hali o'rnatilmagan holatda o'qiydi: paket nomi, ruxsatlar, imzo.
3. **`ApkFileRiskCalculator`** — fayl manbasiga (Telegram +30, boshqa messenjer +25, Yuklab olishlar +15) va ruxsatlarga qarab ball hisoblaydi — xuddi asosiy skanerlashdagi false-positive balansi tamoyili bilan.
4. **`ApkInstallGuardActivity`** — shubhali/xavfli deb topilgan faylga duch kelinganda, foydalanuvchi faylni ochishdan oldin to'liq ekranli ogohlantirish ko'rsatadi: **ekranda va ovozda** (xuddi o'rnatilgan ilovalar uchun bo'lgani kabi), uch tanlov bilan — *Faylni o'chirish*, *Yopish*, yoki *Baribir ochish* (oxirgisi tavsiya etilmaydi, lekin foydalanuvchining yakuniy huquqi).

### MUHIM — kerakli ruxsat va uning narxi

Bu funksiya **`MANAGE_EXTERNAL_STORAGE`** ("Barcha fayllarga kirish") ruxsatini talab qiladi — bu Android'dagi eng kuchli fayl ruxsatlaridan biri. Shu sababli:

- **Standart holatda O'CHIRILGAN** — foydalanuvchi buni Sozlamalarda **ongli ravishda** yoqishi kerak ("Telegram/Yuklab olishlardagi APK fayllarni kuzatish").
- Yoqilganda, ilova foydalanuvchini to'g'ridan-to'g'ri tizimning ruxsat berish ekraniga yo'naltiradi (`ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION`).
- **Play Store siyosati**: Google bu ruxsatni faqat ilovaning **asosiy vazifasi** fayllarni boshqarish/tekshirish bilan bog'liq bo'lganda tasdiqlaydi. Play Console'ga yuklashda, "Permissions declaration" formasida bu ruxsat uchun alohida izoh yozish (va kerak bo'lsa, demo video yuklash) talab qilinishi mumkin — bu odatiy review jarayonidan bir oz uzunroq bo'lishi mumkin.
- Agar bu qo'shimcha tekshiruv murakkab bo'lib tuyulsa, ilovani **bu funksiyasiz** ham chiqarish to'liq mumkin — `ApkGuardService`, `ApkFolderWatcher` shunchaki ishlatilmay qoladi, qolgan barcha funksiyalar (o'rnatilgan ilovalarni skanerlash) ta'sirlanmaydi.

### Cheklov — halol eslatma

Android Telegram (yoki boshqa ilova) ICHIDA foydalanuvchi qaysi faylni bosganini ko'rishga ruxsat bermaydi — bu boshqa ilovaning xususiy holatiga kirish bo'lardi. Shu sababli kuzatuv **diskdagi papka darajasida** ishlaydi: fayl Telegram orqali diskka saqlangan zahoti aniqlanadi, lekin "foydalanuvchi hali bosmagan, faqat ko'rib turgan" holatni ushlab bo'lmaydi. Amalda bu farq deyarli ahamiyatsiz, chunki fayl diskka tushgan zahoti ogohlantirish chiqadi — odatda foydalanuvchi faylni ochishdan oldin.
