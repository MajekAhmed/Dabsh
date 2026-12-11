package com.majek.dabsh.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The privacy policy, in full, inside the app.
 *
 * The text is the same policy as the hosted page (https://majekahmed.github.io/Dabsh/), kept
 * here word for word in meaning so the screen still tells the truth with no connection and
 * nothing to load. There is no link to open: an earlier version built an ACTION_VIEW intent
 * and never started it, which left a dead link on a screen that Play reviews.
 */
@Composable
fun PrivacyPolicyScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .testTag("privacy-screen"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "🔐 سياسة الخصوصية",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "تطبيق دبش · com.majek.dabsh\nآخر تحديث: 11 ديسمبر 2026",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "دبش تطبيق لحساب نقاط الجولات في الدومينو والألعاب المشابهة. " +
                "التطبيق نفسه لا يجمع أي بيانات، ويعمل بدون إنترنت؛ والشيء الوحيد الذي يستخدم " +
                "الاتصال هو شريط الإعلان في أسفل الشاشة.",
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 26.sp
        )

        PolicySection(
            title = "١. ماذا يفعل دبش",
            body = "يسجّل دبش نقاط كل جولة من ٢ إلى ٤ لاعبين، ويعرض المجاميع، ويبيّن من وصل " +
                "إلى نقاط الفوز أولًا. يعمل التطبيق بالكامل على جهازك."
        )
        PolicySection(
            title = "٢. البيانات التي نجمعها",
            body = "لا شيء. لا يجمع دبش أي معلومات شخصية ولا يرسلها، ولا يوجد حساب ولا تسجيل " +
                "دخول. لا يجمع التطبيق اسمك أو بريدك الإلكتروني أو رقم هاتفك أو جهات اتصالك " +
                "أو موقعك أو أي ملف على جهازك، ولا يرسل إليه شيئًا. الاستثناء الوحيد هو إعلان " +
                "Google AdMob: جوجل هي التي تختار الإعلان وقد تستخدم معرّف الإعلانات في جهازك " +
                "لعرض إعلان مناسب، وذلك وفق سياسة خصوصية جوجل، وليس عند دبش أي وصول إلى هذه " +
                "البيانات."
        )
        PolicySection(
            title = "٣. الأذونات",
            body = "إذن واحد فقط: الإنترنت، ولا سبب له غير شريط الإعلان. لا يطلب دبش الموقع ولا " +
                "الكاميرا ولا الميكروفون ولا جهات الاتصال ولا الصور أو الملفات ولا الرسائل ولا " +
                "سجل المكالمات. وإذا لم يوجد اتصال، يعمل الحساب بالكامل ويختفي شريط الإعلان " +
                "وحده."
        )
        PolicySection(
            title = "٤. البيانات المحفوظة على جهازك",
            body = "أسماء اللاعبين ونقاط الجولات وهدف الفوز تبقى على جهازك وحده. تُحفظ حالة " +
                "اللعبة في ذاكرة التطبيق عشان ترجع لنفس الجولة لو النظام أغلق التطبيق، وتُفقد " +
                "عند إغلاقه من قائمة التطبيقات. لا توجد قاعدة بيانات ولا ملف إعدادات ولا نسخة " +
                "احتياطية، ولا يخرج أي منها من الجهاز."
        )
        PolicySection(
            title = "٥. المشاركة",
            body = "في شاشة الفوز زرّان: مشاركة كارت صورة، ومشاركة النتيجة كنص. الاثنان يسلّمان " +
                "المحتوى إلى قائمة المشاركة في أندرويد وأنت تختار التطبيق الذي يستلمه؛ لا يرسل " +
                "دبش شيئًا بنفسه ولا يحتفظ بنسخة ولا يسجّل التطبيق الذي اخترته. وإذا شاركت، " +
                "يتعامل التطبيق الذي اخترته مع المحتوى وفق سياسته."
        )
        PolicySection(
            title = "٦. الأطراف الأخرى",
            body = "الطرف الخارجي الوحيد هو Google AdMob لشريط الإعلان، وسياسة جوجل تحكم ما " +
                "تجمعه: policies.google.com/privacy. لا توجد أدوات تحليل ولا تتبّع ولا إحصاءات " +
                "أعطال ولا أدوات تواصل اجتماعي، ولا تُباع أي بيانات أو تُشارك مع أي جهة أخرى. " +
                "ولمستخدمي أوروبا: يظهر نموذج موافقة الإعلانات مرة واحدة، وتقدر تغيّر اختيارك " +
                "في أي وقت من زر «إعدادات الخصوصية» في هذه الشاشة."
        )
        PolicySection(
            title = "٧. الأطفال",
            body = "التطبيق غير موجّه للأطفال، ولأنه لا يجمع بيانات من أي شخص فهو لا يجمعها من الأطفال."
        )
        PolicySection(
            title = "٨. حذف البيانات",
            body = "لا توجد بيانات محفوظة لحذفها. إزالة التطبيق تحذف التطبيق وأي حالة لعب موجودة " +
                "في الذاكرة."
        )
        PolicySection(
            title = "٩. التغييرات على هذه السياسة",
            body = "إذا تغيّر التطبيق بشكل يؤثر على هذه السياسة، ستُحدَّث هذه الشاشة والصفحة " +
                "المنشورة معًا، وسيتغيّر التاريخ في الأعلى."
        )
        PolicySection(
            title = "١٠. التواصل",
            body = "لأي سؤال عن هذه السياسة: owen.ar2002@gmail.com"
        )

        val consent = LocalAdConsent.current
        val context = LocalContext.current
        if (consent.privacyOptionsRequired) {
            val activity = context as? android.app.Activity
            if (activity != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { consent.showPrivacyOptions(activity) }
                        .testTag("privacy-options"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "إعدادات الخصوصية",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Text(
            text = "النسخة المنشورة على الإنترنت، بنفس النص: majekahmed.github.io/Dabsh",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PolicySection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 26.sp
        )
    }
}
