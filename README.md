# الميزان (Al-Mizan) — تطبيق إدارة مكاتب المحاماة والقضايا (Android)

تطبيق أندرويد متكامل يعمل دون اتصال بالإنترنت (**Offline-First**) لإدارة مكاتب المحاماة والقضايا والجلسات والأتعاب وحاسبة المواريث والتقويم اليومي.

## البنية التقنية
- **اللغة والواجهة:** Kotlin + Jetpack Compose (Material 3) + دعم كامل للغة العربية RTL.
- **المعمارية:** MVVM + StateFlow + Navigation Compose.
- **قاعدة البيانات:** Room Database (محلية وآمنة).
- **نظام التنبيهات الذكي:** `AlarmManager` + `WorkManager` + شاشة منبه كاملة `FullScreenIntent` قبل الجلسة بيوم في الساعة المحددة (افتراضياً 8:00 مساءً) مع نغمة رنين واهتزاز مستمر.
- **الأمان والخصوصية:** قفل البصمة `BiometricPrompt` + نسخ احتياطي مشفر AES-256-GCM.
- **أدوات قانونية مدمجة:** التقويم اليومي، حاسبة المواعيد الإجرائية، حاسبة المواريث الشرعية، وتصدير تقارير PDF.

## خطوات التشغيل السريع
1. افتح المجلد في **Android Studio Ladybug / Meerkat** أو أحدث.
2. انتظر مزامنة Gradle تلقائياً (Kotlin 2.0 + Compose BOM).
3. شغّل التطبيق على جهاز أندرويد أو محاكي (API 26+).
4. لرفع المشروع على GitHub:
```bash
git init
git add .
git commit -m "Initial commit: Al-Mizan Law Firm Android App"
git branch -M main
git remote add origin https://github.com/USERNAME/almizan-lawfirm-android.git
git push -u origin main
```
