# دليل المعتمر 1.0

افتح مجلد UmrahGuide في Android Studio باستخدام JDK 17 وAndroid SDK 35 ثم نفّذ مزامنة Gradle واضغط Run. يحتاج تنزيل أدوات البناء أول مرة إلى الإنترنت. يدعم التطبيق أندرويد 8 فأحدث.

لإنشاء ملف APK تجريبي من المجلد الرئيسي شغّل `gradlew.bat assembleDebug` على ويندوز أو `./gradlew assembleDebug` على لينكس وماك. ستجد الناتج في `app/build/outputs/apk/debug/app-debug.apk`.

- الواجهة والرسوم والأدعية والعدادات في `app/src/main/assets/index.html` وتعتمد وظائف الصوت والنسخ على أندرويد.
- تكامل أندرويد في `app/src/main/java/com/zaid/umrahguide/Guide.java`.
- الأيقونة في `app/src/main/res/drawable/icon.xml`.
- النسخة التجريبية تحمل لاحقة .debug لتعمل بجانب النسخة الأصلية ببيانات مستقلة. لا يحتوي الأرشيف على مفاتيح التوقيع. يتطلب تحديث النسخة الأصلية في مكانها مفتاحها الأصلي.

## طريقة بديلة اختُبرت على لينكس

ثبّت Java وأدوات Android Build Tools 35.0.0 ومنصة 35 وzip وopenssl ومترجم Eclipse ECJ 3.39.0. عيّن ANDROID_HOME لمجلد SDK وECJ_JAR للمسار الكامل لملف المترجم ثم نفّذ `./build-local.sh`. الناتج `build/UmrahGuide-debug.apk`. يولّد السكربت مفتاح اختبار مستقلًا عن مفتاح Android Studio. اختر طريقة بناء واحدة لتحديث النسخة التجريبية.

## التنزيل والتحديثات

[تنزيل الإصدار 1.0 الموقّع](releases/UmrahGuide.apk) · [شهادة التحقق العامة](signing/guide-public.pem)

للتوقيع الآلي افتح Settings ثم Secrets and variables ثم Actions وأضف سرّين من نوع Repository secrets.

- `UMRAH_KEYSTORE_BASE64` محتوى ملف التوقيع الأصلي بصيغة Base64 في سطر واحد.
- `UMRAH_KEY_PASSWORD` كلمة مرور المفتاح الأصلي.

لا تضع القيم في ملفات المشروع أو سجل Git. اسم المفتاح داخل الحاوية هو `guide`. عند توفر السرّين ينتج البناء على main ملفًا موقّعًا ضمن Artifacts. عند غيابهما يقتصر العمل على فحص البناء. ارفع versionCode عند إصدار تحديث جديد.
