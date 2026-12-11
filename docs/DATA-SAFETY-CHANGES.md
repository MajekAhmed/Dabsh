# Data Safety — التغييرات المطلوبة في Play Console

**المصدر الرسمي الوحيد اللي اتبني عليه الكلام ده:** صفحة جوجل لـGoogle Mobile Ads SDK
https://developers.google.com/admob/android/privacy/play-data-disclosure
(آخر تحديث للصفحة 2026-12-11، وبتوصف SDK إصدار 25.5.0.)

الصفحة بتقول حرفيًا إن الـSDK **بيجمع وبيشارك** أربع حاجات أوتوماتيك، لأغراض Advertising وAnalytics وFraud prevention:
1. IP address — «قد تُستخدم لتقدير الموقع العام للجهاز».
2. User product interactions — «تشمل فتح التطبيق، الضغطات، ومشاهدات الفيديو».
3. Diagnostic information — «crash logs، وقت الإقلاع، hang rate، استهلاك الطاقة».
4. Device and Account identifiers — «Android advertising (ad) ID، app set ID، ومعرّفات أخرى مرتبطة بحسابات مسجّلة على الجهاز».

وكل البيانات دي **مشفّرة أثناء النقل (TLS)**.

## الحالة الحالية في الكونسول
«التطبيق لا يجمع ولا يشارك أي بيانات» — بتبقى غلط بعد دخول AdMob.

## الحقول النهائية اللي هتتعلن
كلها **Collected = Yes** و**Shared = Yes** و**Ephemeral = No** و**Required** (مفيش نسخة من التطبيق شغالة من غير SDK الإعلانات).

| حقل Play Data Safety | ليه (من نص الصفحة) | الغرض |
|---|---|---|
| **Location → Approximate location** | «IP address … may be used to estimate the general location of a device» | Advertising or marketing · Analytics · Fraud prevention, security, and compliance |
| **App activity → App interactions** | «User product interactions … including app launch, taps» | Advertising or marketing · Analytics |
| **App info and performance → Crash logs** | «Diagnostic information … including crash logs» | Analytics · Fraud prevention, security, and compliance |
| **App info and performance → Diagnostics** | نفس البند: وقت الإقلاع، hang rate، استهلاك الطاقة (مش crash logs) | Analytics · Fraud prevention, security, and compliance |
| **Device or other IDs → Device or other IDs** | «Android advertising (ad) ID, app set ID» | Advertising or marketing · Analytics · Fraud prevention, security, and compliance |

الأغراض التلاتة (Advertising/Analytics/Fraud prevention) مذكورة في الصفحة كأغراض الـSDK، فمعلنة كلها.

## Security practices
- **Encrypted in transit:** Yes — الصفحة: «All of the user data collected … is encrypted in transit using TLS».
- **Data deletion request:** لا ينطبق على بيانات الإعلانات؛ المستخدم بيصفّر أو يمسح معرّف الإعلان من إعدادات أندرويد (الصفحة بتقول كده).

## Content rating (IARC)
- «هل التطبيق فيه إعلانات؟» → **Yes**، النوع banner بس. مش موجّه للأطفال.

## فرق إصدار لازم يكون في الحسبان
الصفحة الرسمية بتوصف **25.5.0**، وإحنا على **23.6.0** لأن 24+ بيرفع minSdk فوق 21. الصفحة نفسها بتقول: «If you are using a prior version … consider updating to ensure your app's disclosures are accurate». فالإقرار فوق مبني على اللي AdMob بتنشره النهارده (الأحدث)، وهو أوسع من غيره، ومش أقل منه. لو رفعنا الإصدار بعدين، الإقرار مش هيتغير.
