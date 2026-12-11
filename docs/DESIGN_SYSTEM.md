<!-- Decision recorded 2026-12-11, approved by the owner -->

> **تعديل معتمد على النص الأساسي (v1.1):** النص الأساسي بقى كحلي `#13213C` بدل الأسود، والأسود `#000000` محجوز للعناوين الكبيرة والأرقام الضخمة بس. السبب إن الأسود الخالص على أبيض تقيل على العين في شاشة بتتقرأ كتير، والكحلي نسبته 16:1 يعني مقروء أكتر من كفاية، وبيخلي الأسود يبان لما بيتستخدم في العنوان أو الرقم الكبير. ملف التوكنز `docs/design-tokens.json` محدّث بالفعل على كده (`textPrimary` و`heading`).

# دبش — دليل الهوية البصرية
# Dabsh Design System · v1.0

ده المرجع الوحيد لهوية تطبيق دبش. أي شاشة جديدة أو أي مكوّن يتعمل بعد كده يتبع اللي في الملف ده. لو حاجة مش موجودة هنا، متخترعهاش لوحدك، اسأل الأول.

**الخط:** Cairo في كل حاجة.
**الألوان:** أبيض `#FFFFFF`، رمادي فاتح `#E5E5E5`، برتقالي `#FCA311`، كحلي `#13213C`، أسود `#000000`.
**الملفات المرافقة:** `dabsh_tokens.json` · `dabsh_theme.css` · `Theme.kt` · `dabsh_icons.svg` · `dabsh_identity_sheet.png`

---

## 0. قواعد سريعة قبل أي حاجة / Quick rules

1. البرتقالي `#FCA311` **مش لون نص** على أرضية فاتحة. هو لون أكسنت ومساحات بس.
2. النص الأساسي في الوضع الفاتح أسود `#000000`، ومش رمادي غامق ولا كحلي.
3. الكحلي `#13213C` هو سطح الكارت في الوضع الغامق، وخلفية الشريط العلوي في الفاتح.
4. كل المسافات مضاعفات 4.
5. كل زوايا التطبيق من سلم واحد: 6 / 10 / 12 / 16 / 24 / pill. مفيش 7 ولا 13 ولا 15.
6. الوزن 900 للعناوين الكبيرة والأرقام، 700 للعناوين الصغيرة والأزرار، 400 للنصوص. مفيش 500 ولا 600.
7. أي عنصر بيتلمس لازم 48×48 على الأقل.

---

## 1. الألوان / Colour

### 1.1 الألوان الخمسة الأساسية / Core palette

| اللون | HEX | الدور في التطبيق | التباين على الأبيض |
|---|---|---|---|
| أبيض White | `#FFFFFF` | خلفية الشاشة، سطح الكارت في الفاتح، نص في الغامق | — |
| رمادي فاتح Grey | `#E5E5E5` | أسطح ثانوية، حدود، فواصل، خلفية زر معطل، خلفية التابات | 1.3:1 (سطح) |
| برتقالي Amber | `#FCA311` | الأكسنت الوحيد: الزر الرئيسي، الحالة النشطة، رقم الدور، رقم الفريق المتقدم | 2.02:1 (**ممنوع كنص**) |
| كحلي Navy | `#13213C` | هوية العلامة، الشريط العلوي، سطح الكارت في الغامق، نص فوق البرتقالي | 16.02:1 |
| أسود Black | `#000000` | النص الأساسي في الفاتح، خلفية الوضع الغامق | 21:1 |

البرتقالي على الكحلي = **7.93:1**، فده الزوج الآمن للزر الأساسي (نص كحلي على خلفية برتقالية).

### 1.2 سلّم الأدوار / Role tokens

#### الوضع الفاتح / Light

| Token | HEX | الاستخدام |
|---|---|---|
| `bg` | `#FFFFFF` | خلفية الشاشة |
| `bgAlt` | `#E5E5E5` | خلفية قسم ثانوي، التابات، حقل معطل |
| `surface` | `#FFFFFF` | الكروت والحوارات |
| `surfaceAlt` | `#E5E5E5` | صف قائمة داخل كارت، شريحة غير نشطة |
| `border` | `#E5E5E5` | حدود الكروت والحقول |
| `borderStrong` | `#C9C9C9` | حد عند الحاجة لتباين أعلى (فاصل داخل كارت) |
| `textPrimary` | `#000000` | كل نص أساسي |
| `textSecondary` | `#5B6273` | نص مساعد، وصف، تسميات (6.11:1) |
| `textMuted` | `#8A8F99` | placeholder، نص معطل، تسميات صغيرة |
| `textOnAccent` | `#13213C` | النص فوق البرتقالي |
| `brand` | `#13213C` | الشريط العلوي، الأزرار الثانوية، الأيقونات |
| `accent` | `#FCA311` | الزر الرئيسي، التحديد، رقم الدور |
| `accentPressed` | `#E08E00` | الزر الرئيسي مضغوط |
| `accentSoft` | `#FFF1D6` | خلفية شريحة نشطة، خلفية أيقونة |
| `accentRing` | `#47FCA311` | هالة التركيز حول الحقل (28%) |
| `success` | `#16A34A` | أيقونة/خلفية نجاح |
| `successText` | `#0B7A3E` | نص رسالة النجاح (5.43:1) |
| `successSoft` | `#E6F6EC` | خلفية تنبيه نجاح |
| `error` | `#D92D20` | حد الحقل الغلط، زر الخطر |
| `errorText` | `#B42318` | نص الخطأ (4.83:1 وأعلى) |
| `errorSoft` | `#FDECEA` | خلفية تنبيه خطأ |
| `warning` | `#FCA311` | أيقونة تحذير |
| `warningText` | `#8A5A00` | نص تحذير |
| `info` | `#13213C` | أيقونة معلومة |
| `infoSoft` | `#E8ECF3` | خلفية معلومة |
| `overlay` | `#73000000` | طبقة تعتيم تحت الحوار (45%) |
| `skeleton` | `#EFEFEF` | مكان التحميل |

#### الوضع الغامق / Dark

| Token | HEX | الاستخدام |
|---|---|---|
| `bg` | `#000000` | خلفية الشاشة |
| `bgAlt` | `#0A0F19` | خلفية قسم ثانوي |
| `surface` | `#13213C` | الكروت والحوارات |
| `surfaceAlt` | `#1B2C4E` | سطح مرتفع: تاب نشط، صف داخل كارت، شريط علوي |
| `border` | `#2A3A55` | حدود |
| `borderStrong` | `#42557A` | حد أقوى |
| `textPrimary` | `#FFFFFF` | كل نص أساسي |
| `textSecondary` | `#B3BCCC` | نص مساعد |
| `textMuted` | `#7C8798` | placeholder، نص معطل |
| `textOnAccent` | `#13213C` | النص فوق البرتقالي |
| `brand` | `#13213C` | نفس قيمة الفاتح |
| `accent` | `#FCA311` | الأكسنت (10.39:1 على الأسود) |
| `accentPressed` | `#FFB733` | مضغوط، أفتح مش أغمق |
| `accentSoft` | `#3A2E14` | خلفية شريحة نشطة |
| `accentRing` | `#5CFCA311` | هالة التركيز (36%) |
| `success` | `#34D399` | نجاح |
| `successSoft` | `#12301F` | خلفية نجاح |
| `error` | `#F87171` | خطأ |
| `errorSoft` | `#34181A` | خلفية خطأ |
| `warning` | `#FCA311` | تحذير |
| `info` | `#9DB2D8` | معلومة |
| `infoSoft` | `#1B2C4E` | خلفية معلومة |
| `overlay` | `#A6000000` | تعتيم الحوار (65%) |
| `skeleton` | `#13213C` | مكان التحميل |

### 1.3 قواعد اللون / Colour rules

- أي نص عادي لازم تباينه **4.5:1** على الأقل مع خلفيته. الأرقام الكبيرة (40px و900) ممكن تنزل لـ **3:1**.
- البرتقالي على الأبيض 2.02:1، فممنوع تمامًا كنص أو أيقونة رقيقة. مسموح كخلفية، أو كأيقونة 24px سميكة داخل شريط كحلي.
- الأبيض على البرتقالي 2.14:1، فممنوع. النص فوق البرتقالي دايمًا كحلي `#13213C`.
- لون واحد بس للأكسنت في الشاشة. لو عندك زر رئيسي برتقالي، مفيش عنصر تاني برتقالي بنفس الوزن البصري في نفس الشاشة.
- في الوضع الغامق: الخلفية سوداء تمامًا (مش رمادي غامق)، والارتفاع بيتعمل بسطح أفتح مش بظل.
- الحدود في الغامق أفتح من السطح، وفي الفاتح أغمق من السطح. عكس القاعدة دي بيخلي الواجهة تبان مقلوبة.

---

## 2. الوضع الغامق / Dark theme

الوضع الغامق مش نسخة معكوسة، هو نفس النظام على أرضية سوداء:

| العنصر | فاتح | غامق |
|---|---|---|
| خلفية الشاشة | `#FFFFFF` | `#000000` |
| الكارت | `#FFFFFF` + حد + ظل sm | `#13213C` بلا ظل |
| الشريط العلوي | `#13213C` | `#1B2C4E` |
| الزر الرئيسي | برتقالي + نص كحلي | برتقالي + نص كحلي (نفسه) |
| الزر الثانوي | كحلي + نص أبيض | شفاف + حد `#42557A` + نص أبيض |
| التاب النشط | أبيض + ظل | برتقالي + نص كحلي |
| النص الأساسي | `#000000` | `#FFFFFF` |

التبديل بيحصل على مستوى الـtheme، مش على مستوى الشاشة. الشاشة تكتب `colorScheme.surface` وهي هتاخد الصح لوحدها.

---

## 3. الخط / Typography

Cairo، تلات أوزان بس: **400 Regular**، **700 Bold**، **900 Black**.
الخط من Google Fonts وترخيصه SIL OFL، فمسموح تحطه جوه التطبيق.

| Token | الحجم | ارتفاع السطر | الوزن | الاستخدام |
|---|---|---|---|---|
| `display` | 40 | 44 | 900 | رقم النقاط الكبير، رقم الجولة |
| `h1` | 32 | 40 | 900 | عنوان الشاشة |
| `h2` | 24 | 32 | 700 | عنوان قسم |
| `h3` | 20 | 28 | 700 | عنوان كارت، عنوان حوار |
| `body` | 16 | 26 | 400 | النص العادي |
| `bodyStrong` | 16 | 26 | 700 | نص مهم جوه فقرة |
| `button` | 16 | 20 | 700 | نص الأزرار (tracking 0.2) |
| `caption` | 13 | 18 | 400 | شرح صغير، تسمية تحت الحقل |
| `overline` | 11 | 16 | 700 | تسمية فوق العنوان (tracking 1.2، uppercase) |

### 3.1 الأرقام / Numerals

- أرقام الجولات والنقاط تتعرض **tabular** عشان الأعمدة متتحركش: `font-feature-settings: 'tnum' 1` في الويب، و`FontFeatureSetting("tnum")` في Compose.
- اختار صيغة واحدة للأرقام وامشي عليها: إما `35` أو `٣٥`. **متخلطهمش في نفس الشاشة.** المقترح `35` لأنها أوضح في القراءة السريعة من مسافة على الترابيزة.

### 3.2 قواعد الخط / Type rules

- ممنوع أي خط تاني غير Cairo، ولا Italic، ولا وزن تحت 400.
- أصغر حجم مسموح 11px، وده للـoverline بس.
- الوزن 900 للعناوين والأرقام الكبيرة فقط. متستخدمهوش في نص طويل، بيقفل النص.
- ارتفاع السطر 1.5 إلى 1.6 للنصوص، و1.1 للعناوين الكبيرة.
- عنوان عربي جنبه إنجليزي: العربي الأول (يمين)، الإنجليزي بعده بوزن 400 وحجم أصغر بـ3px على الأقل.

---

## 4. المسافات / Spacing

شبكة 4 بكسل. المسموح: **4 · 8 · 12 · 16 · 20 · 24 · 32 · 40 · 48 · 64**.

| الاستخدام | القيمة |
|---|---|
| هامش الشاشة (موبايل) | 16 |
| هامش الشاشة (تابلت) | 24 |
| المسافة بين الكروت | 12 |
| حشو الكارت الداخلي | 20 |
| المسافة بين عنوان ونصه | 8 |
| المسافة بين قسم وقسم | 32 |
| المسافة بين زرين جنب بعض | 12 |
| ارتفاع الشريط العلوي | 64 |
| أقل مساحة لمس | 48 |

ممنوع 7 أو 13 أو 15 أو 18. لو محتاج مسافة مش في السلم، خد أقرب واحدة.

---

## 5. الحواف والزوايا / Radius

| Token | القيمة | الاستخدام |
|---|---|---|
| `xs` | 6 | شرائح صغيرة، نقاط |
| `sm` | 10 | تاب نشط جوه حاوية |
| `md` | 12 | الأزرار، الحقول |
| `lg` | 16 | الكروت الصغيرة، الشريط العلوي لو منفصل |
| `xl` | 24 | الحوارات، الشيت |
| `pill` | 999 | الشرائح (دبش/دش)، الأفاتار |

قاعدة: العنصر اللي جوه عنصر، نصف قطره أصغر منه. حقل 12 جوه كارت 16، مش العكس.

---

## 6. الظلال / Elevation

| Token | القيمة | الاستخدام |
|---|---|---|
| `sm` | `0 1px 2px rgba(19,33,60,0.08)` | كارت عادي، تاب نشط |
| `md` | `0 4px 12px rgba(19,33,60,0.10)` | كارت مرتفع، قائمة منسدلة |
| `lg` | `0 12px 32px rgba(19,33,60,0.16)` | شيت، حوار |
| `xl` | `0 24px 48px rgba(19,33,60,0.22)` | عنصر عائم (FAB) |

- الظل لونه من الكحلي `rgba(19,33,60,…)` مش أسود خالص. الأسود الخالص بيبان وسخ على الأبيض.
- في الوضع الغامق: **مفيش ظل**. الارتفاع بيتعمل بسطح أفتح (`surface` ← `surfaceAlt`).

---

## 7. الأيقونات / Icons

- شبكة 24×24، سماكة خط 2، أطراف دائرية (`stroke-linecap: round`), زوايا دائرية 2.
- لون واحد بس: كحلي في الفاتح، أبيض في الغامق. الأكسنت للايقونة النشطة فقط.
- مقاسات العرض: 24 (افتراضي)، 20 (جوه زر)، 48 (شاشة فاضية).
- ممنوع أيقونة فيها أكتر من لون، أو أيقونة مليانة جنب أيقونة خط في نفس الصف.

الأيقونات المتاحة في `dabsh_icons.svg`: `plus` `minus` `undo` `check` `close` `trophy` `clock` `share` `grid` `tile` `users`

```html
<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="#13213C"
     stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
  <use href="dabsh_icons.svg#i-plus" />
</svg>
```

---

## 8. المكونات / Components

### 8.1 الزر / Button

| الحالة | الخلفية | النص | الحد |
|---|---|---|---|
| أساسي Primary | `accent` `#FCA311` | `textOnAccent` `#13213C` | لا |
| مضغوط Pressed | `accentPressed` `#E08E00` | نفسه | لا |
| ثانوي Secondary | `brand` `#13213C` | `#FFFFFF` | لا |
| خارجي Outline | شفاف | `brand` | 3px `brand` |
| خطر Danger | `error` `#D92D20` | `#FFFFFF` | لا |
| معطل Disabled | `bgAlt` `#E5E5E5` | `#9AA0A6` | لا |
| تحميل Loading | زي الأساسي | spinner | لا |

المقاس: ارتفاع 52، حشو أفقي 24، زاوية 12، نص `button` 16/20 وزن 700.
زر صغير (جوه كارت): ارتفاع 40، حشو 16، زاوية 10.
الزر الأساسي في الشاشة واحد بس. الباقي ثانوي أو خارجي.

```kotlin
Button(
    onClick = { vm.startRound() },
    modifier = Modifier.fillMaxWidth().height(52.dp),
    shape = RoundedCornerShape(12.dp),
    colors = ButtonDefaults.buttonColors(
        containerColor = Amber,
        contentColor = Navy,
        disabledContainerColor = Grey,
        disabledContentColor = Color(0xFF9AA0A6)
    )
) { Text("ابدأ جولة", style = MaterialTheme.typography.labelLarge) }
```

### 8.2 الكارت / Card

خلفية `surface`، حد 1px `border`، زاوية 20، حشو 20، ظل `sm`.
كارت النتيجة: اسم الفريق `h2` 26/700 على اليمين، الرقم `display` 40/900 على الشمال، شريحة الدبش تحت.
في الغامق: خلفية `#13213C`، بدون حد وبدون ظل.

```kotlin
Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
) { Column(Modifier.padding(20.dp)) { /* ... */ } }
```

### 8.3 حقل الإدخال / Text field

| الحالة | الحد | الخلفية | النص |
|---|---|---|---|
| افتراضي | 1.5px `border` | `surface` | `textPrimary` / placeholder `textMuted` |
| تركيز Focus | 2px `accent` + هالة 4px `accentRing` | `surface` | `textPrimary` |
| خطأ Error | 2px `error` | `surface` | `textPrimary` + رسالة `errorText` 13 |
| معبأ Filled | 1.5px `border` | `surface` | `textPrimary` |
| معطل Disabled | 1.5px `border` | `bgAlt` | `textMuted` |

المقاس: ارتفاع 56، زاوية 14، حشو أفقي 16، خط `body` 16/26.
رسالة الخطأ تحت الحقل بمسافة 6، حجم 13، لون `errorText`، ومتتحركش مع حركة الحقل.

### 8.4 الشريط العلوي / Top app bar

ارتفاع 64، خلفية `brand` في الفاتح و`surfaceAlt` في الغامق، حشو أفقي 18.
العنوان `18/700` أبيض، في المنتصف أو على اليمين (RTL). الأيقونات 24 بيضاء، ومساحة لمسها 48.
مفيش ظل تحت الشريط. الفصل بيحصل بلون.

### 8.5 التابات / Segmented tabs

الحاوية: `bgAlt`، زاوية 14، ارتفاع 48، حشو 5.
التاب النشط: خلفية `surface` (أو `accent` في الغامق)، زاوية 11، ظل `sm`، نص `15/700` `textPrimary`.
التاب غير النشط: شفاف، نص `textSecondary` 700.
التبديل فوري بدون أنيميشن طويل: 180ms.

### 8.6 الحوار / Dialog

عرض 320 إلى 360، زاوية 24، حشو 24، خلفية `surface`، ظل `lg`.
تحته `overlay` `#73000000` (أو `#A6000000` في الغامق).
العنوان `h3` 20/700، النص `body` 16/400 بلون `textSecondary`، الأزرار تحت: خارجي (إلغاء) + أساسي (تأكيد)، بمسافة 12.
الحوار اللي بياخد قرار خطير (مسح جولة) زراره الأساسي `error`.

### 8.7 الرسائل / Snackbar and inline alert

**Snackbar:** ارتفاع 64، زاوية 14، خلفية `brand` (أو `surfaceAlt` في الغامق)، ظل `md`، حشو 18.
أيقونة 24 (check أخضر للنجاح، close أحمر للخطأ)، نص `15/700` أبيض، إجراء على الشمال بلون `accent`.
بتفضل 4 ثواني، وبتظهر فوق أي محتوى، مش جواه.

**تنبيه داخلي (inline):** خلفية `successSoft` أو `errorSoft`، حد جانبي 3px بلون `success`/`error`، زاوية 12، حشو 14، أيقونة 20 + نص `14/400` بلون `successText`/`errorText`.

### 8.8 الشرائح / Chips

ارتفاع 40، زاوية `pill`، حشو أفقي 16، نص `15/700`.
نشطة: خلفية `accent`، نص `textOnAccent`.
غير نشطة: خلفية `bgAlt`، نص `textSecondary`.
بتستخدم لعرض ورقة الجولة: `دبش ٥|٥` و`دش ٦|٦`.

---

## 9. الحركة / Motion

| Token | المدة | الاستخدام |
|---|---|---|
| `fast` | 120ms | تغيير لون زر، ضغط |
| `base` | 180ms | تبديل تاب، ظهور شريحة |
| `slow` | 260ms | فتح حوار، انتقال شاشة |

المنحنى: `cubic-bezier(0.2, 0, 0, 1)`.
ممنوع أي حركة أطول من 300ms جوه التطبيق. وممنوع حركة على الأرقام وهي بتتحدث أكتر من 180ms.

---

## 10. التخطيط / Layout

- هامش الشاشة 16، والمسافة بين العناصر 12 أو 16.
- كل عنصر تفاعلي 48×48 على الأقل، حتى لو شكله أصغر.
- الأرقام الكبيرة على الشمال، أسماء الفرق على اليمين (RTL).
- الشاشة بتقرأ من فوق لتحت: العنوان، الحالة، الإجراء الأساسي.
- متحطش أكتر من إجراء أساسي واحد في الشاشة.

---

## 11. اللي ممنوع / Don'ts

- ❌ برتقالي كنص على أبيض أو رمادي.
- ❌ نص أبيض على برتقالي.
- ❌ تدرجات لونية (gradients) في الواجهة. الألوان مسطحة.
- ❌ ظل في الوضع الغامق.
- ❌ خط تاني غير Cairo، أو وزن 500/600.
- ❌ زوايا أو مسافات خارج السلم.
- ❌ أكتر من لون أكسنت في الشاشة.
- ❌ حدود أغمق من الخلفية في الوضع الغامق.
- ❌ أيقونات ملونة أو مختلطة (خط + مليان) في نفس الصف.
- ❌ نص أصغر من 11px.
- ❌ تعتيم الخلفية بلون غير `overlay`.

---

## 12. الكود / Code

### 12.1 Tokens (JSON)

```json
{
  "core": {
    "white": "#FFFFFF", "grey": "#E5E5E5", "amber": "#FCA311",
    "navy": "#13213C", "black": "#000000"
  },
  "color": {
    "light": {
      "bg": "#FFFFFF", "bgAlt": "#E5E5E5", "surface": "#FFFFFF", "surfaceAlt": "#E5E5E5",
      "border": "#E5E5E5", "borderStrong": "#C9C9C9",
      "textPrimary": "#000000", "textSecondary": "#5B6273", "textMuted": "#8A8F99",
      "textOnAccent": "#13213C",
      "brand": "#13213C", "accent": "#FCA311", "accentPressed": "#E08E00",
      "accentSoft": "#FFF1D6", "accentRing": "#47FCA311",
      "success": "#16A34A", "successText": "#0B7A3E", "successSoft": "#E6F6EC",
      "error": "#D92D20", "errorText": "#B42318", "errorSoft": "#FDECEA",
      "warning": "#FCA311", "warningText": "#8A5A00",
      "info": "#13213C", "infoSoft": "#E8ECF3",
      "overlay": "#73000000", "skeleton": "#EFEFEF"
    },
    "dark": {
      "bg": "#000000", "bgAlt": "#0A0F19", "surface": "#13213C", "surfaceAlt": "#1B2C4E",
      "border": "#2A3A55", "borderStrong": "#42557A",
      "textPrimary": "#FFFFFF", "textSecondary": "#B3BCCC", "textMuted": "#7C8798",
      "textOnAccent": "#13213C",
      "brand": "#13213C", "accent": "#FCA311", "accentPressed": "#FFB733",
      "accentSoft": "#3A2E14", "accentRing": "#5CFCA311",
      "success": "#34D399", "successText": "#34D399", "successSoft": "#12301F",
      "error": "#F87171", "errorText": "#F87171", "errorSoft": "#34181A",
      "warning": "#FCA311", "warningText": "#FCA311",
      "info": "#9DB2D8", "infoSoft": "#1B2C4E",
      "overlay": "#A6000000", "skeleton": "#13213C"
    }
  },
  "type": {
    "display":    { "size": 40, "lineHeight": 44, "weight": 900 },
    "h1":         { "size": 32, "lineHeight": 40, "weight": 900 },
    "h2":         { "size": 24, "lineHeight": 32, "weight": 700 },
    "h3":         { "size": 20, "lineHeight": 28, "weight": 700 },
    "body":       { "size": 16, "lineHeight": 26, "weight": 400 },
    "bodyStrong": { "size": 16, "lineHeight": 26, "weight": 700 },
    "button":     { "size": 16, "lineHeight": 20, "weight": 700, "tracking": 0.2 },
    "caption":    { "size": 13, "lineHeight": 18, "weight": 400 },
    "overline":   { "size": 11, "lineHeight": 16, "weight": 700, "tracking": 1.2 }
  },
  "space": [4, 8, 12, 16, 20, 24, 32, 40, 48, 64],
  "radius": { "xs": 6, "sm": 10, "md": 12, "lg": 16, "xl": 24, "pill": 999 }
}
```

### 12.2 CSS variables

```css
:root {
  --d-bg: #FFFFFF;
  --d-surface: #FFFFFF;
  --d-border: #E5E5E5;
  --d-textPrimary: #000000;
  --d-textSecondary: #5B6273;
  --d-accent: #FCA311;
  --d-textOnAccent: #13213C;
  --d-brand: #13213C;
  --d-radius-md: 12px;
  --d-radius-lg: 16px;
  --d-shadow-sm: 0 1px 2px rgba(19,33,60,0.08);
  --d-space-4: 16px;
}
[data-theme="dark"] {
  --d-bg: #000000;
  --d-surface: #13213C;
  --d-border: #2A3A55;
  --d-textPrimary: #FFFFFF;
  --d-textSecondary: #B3BCCC;
}
.d-btn-primary {
  background: var(--d-accent);
  color: var(--d-textOnAccent);
  border: 0; border-radius: var(--d-radius-md);
  height: 52px; padding: 0 24px;
  font: 700 16px/20px 'Cairo', sans-serif;
}
```

### 12.3 Compose theme

```kotlin
val Amber = Color(0xFFFCA311)
val Navy  = Color(0xFF13213C)
val Grey  = Color(0xFFE5E5E5)

val Cairo = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_bold, FontWeight.Bold),
    Font(R.font.cairo_black, FontWeight.Black)
)

private val LightColors = lightColorScheme(
    primary = Navy, onPrimary = Color.White,
    secondary = Amber, onSecondary = Navy,
    background = Color.White, onBackground = Color.Black,
    surface = Color.White, onSurface = Color.Black,
    surfaceVariant = Grey, outline = Grey, error = Color(0xFFB42318)
)
```

الملف الكامل `Theme.kt` فيه الـColorScheme للوضعين، والـTypography، والـShapes، و`LocalSpacing`.

### 12.4 الخط في أندرويد

حط الملفات في `res/font/`:
`cairo_regular.ttf` · `cairo_bold.ttf` · `cairo_black.ttf`

وبعدها كل نص في التطبيق بياخد الخط من `MaterialTheme.typography`، ومفيش `fontFamily` مكتوب في الشاشات.

---

## 13. الملفات المسلّمة / Files

| الملف | إيه فيه |
|---|---|
| `dabsh_identity_sheet.png` | معاينة واحدة كبيرة: ألوان، خط، مكونات، مسافات، أيقونات، على أرضية فاتحة وغامقة |
| `dabsh_tokens.json` | كل التوكنز للاستخدام في أي منصة |
| `dabsh_theme.css` | متغيرات CSS + كلاسات أساسية للويب |
| `Theme.kt` | ثيم Compose كامل جاهز للرمي في المشروع |
| `dabsh_icons.svg` | 11 أيقونة بنفس الروح، 24×24، stroke 2 |
| `DESIGN_SYSTEM.md` | الملف ده، المرجع |

---

**الإصدار:** 1.0 · **الخط:** Cairo · **آخر تحديث:** ديسمبر ٢٠٢٦
