# Data Safety — التغييرات المطلوبة في Play Console

الحالة الحالية في الكونسول: «التطبيق لا يجمع ولا يشارك أي بيانات».
بعد دخول AdMob (بانر بس)، الإجابة دي بتبقى غلط ولازم تتغير كده:

## 1. Data collection and security
- **Does your app collect or share any of the required user data types?** ← من «No» لـ **Yes**.

## 2. Data types
| النوع | Collected | Shared | Ephemeral | Required/Optional | الغرض |
|---|---|---|---|---|---|
| Device or other IDs → **Device or other IDs** | نعم | نعم | لا | Required | Advertising or marketing |
| App activity → **App interactions** (اختياري حسب ما جوجل بتصنّف عرض الإعلان) | نعم | نعم | لا | Required | Advertising or marketing |
| App info and performance → **Crash logs / Diagnostics** | لا | لا | — | — | — (إحنا مش بنجمعها) |

ملاحظة: البيانات دي بتتجمع بواسطة Google Mobile Ads SDK مش بكودنا، لكن Play بيسأل عن التطبيق ككل، فبتتحسب.

## 3. لكل نوع متجمّع
- **Is this data collected, shared, or both?** → Both (بتتجمع وتُشارك مع Google).
- **Is this data processed ephemerally?** → No.
- **Is this data required or optional?** → Required (مفيش طريقة تستخدم التطبيق من غير SDK الإعلانات في النسخة اللي فيها إعلانات).
- **Why is this data collected?** → Advertising or marketing.

## 4. Security practices
- **Is all of the user data encrypted in transit?** → Yes (HTTPS من SDK جوجل).
- **Do you provide a way for users to request that their data be deleted?** → لا ينطبق على بيانات الإعلانات؛ بتتدار من إعدادات جوجل (Ads settings). لو حبّيت، تقدر تختار «No» وتكتب في الشرح إن بيانات الإعلانات بتتحكم فيها من حساب جوجل.

## 5. سياسة الخصوصية
- الرابط يفضل هو هو: https://majekahmed.github.io/Dabsh/
- لازم تكون محدّثة بسكشن الإعلانات قبل ما الفورم يتغيّر، وإلا الكونسول هيرفض أو هيبقى فيه تناقض.

## 6. Content rating / ads declaration
- في IARC: «هل التطبيق يحتوي على إعلانات؟» ← **Yes**. النوع: banner بس.
- **مفيش** إعلانات موجهة للأطفال، والتطبيق مش في فئة الأطفال.
