# مصروفاتي — Masroufati

تطبيق أندرويد محلي 100% (بدون إنترنت) لتسجيل المصروفات اليومية ومتابعة إجمالي الشهر وتوزيعه حسب الفئة، بالعربية (RTL) كأولوية مع دعم الإنجليزية (LTR).

## بناء ملف APK من الهاتف عبر GitHub Actions
1. ارفع محتويات المستودع (بما في ذلك مجلد `.github/workflows/android-ci.yml`) إلى مستودع جديد على GitHub (فرع `main`).
2. سيبدأ مسار **Android CI** تلقائياً:
   - توليد `gradlew` تلقائياً
   - تشغيل اختبارات الوحدة (`testDebugUnitTest`)
   - فحص `lintDebug` و`detekt`
   - بناء ملف Debug APK
3. من تبويب **Actions** ← اختر آخر تشغيل ← قسّم **Artifacts** ← حمّل **`masroufati-debug-apk`** وثبّته على هاتفك.

> ملاحظة: الإصدارات الموسومة بـ `# VERIFY` في `gradle/libs.versions.toml` و`.github/workflows/android-ci.yml` موثقة في `docs/FINDINGS.md` للتحقق منها في أول تشغيل لـ CI.
