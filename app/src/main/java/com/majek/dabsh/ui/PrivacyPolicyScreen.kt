package com.majek.dabsh.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
                "لا يجمع أي بيانات، ولا يطلب أي أذونات، ولا يتصل بالإنترنت.",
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
            body = "لا شيء. لا يجمع دبش أي معلومات شخصية ولا يرسلها. لا يوجد حساب ولا تسجيل دخول. " +
                "لا يجمع التطبيق اسمك أو بريدك الإلكتروني أو رقم هاتفك أو جهات اتصالك أو موقعك " +
                "أو معرّفات الجهاز أو معرّف الإعلانات أو بيانات الاستخدام أو إحصاءات الأعطال " +
                "أو أي ملف على جهازك."
        )
        PolicySection(
            title = "٣. الأذونات",
            body = "لا يطلب دبش أي أذونات أندرويد على الإطلاق: لا إنترنت، ولا موقع، ولا كاميرا، " +
                "ولا ميكروفون، ولا جهات اتصال، ولا صور أو ملفات، ولا رسائل، ولا سجل مكالمات. " +
                "ولأن التطبيق لا يملك إذن الإنترنت، فهو غير قادر على إرسال أي شيء خارج جهازك " +
                "من تلقاء نفسه."
        )
        PolicySection(
            title = "٤. البيانات المحفوظة على جهازك",
            body = "لا يحفظ دبش أي شيء. أسماء اللاعبين ونقاط الجولات وهدف الفوز التي تدخلها تبقى " +
                "في ذاكرة التطبيق أثناء استخدامه فقط، وتُفقد عند إغلاق التطبيق. لا توجد قاعدة " +
                "بيانات ولا ملف إعدادات ولا نسخة احتياطية."
        )
        PolicySection(
            title = "٥. المشاركة",
            body = "يوجد في دبش زر مشاركة واحد. عند الضغط عليه يسلّم التطبيق ملخصًا نصيًا قصيرًا " +
                "للنقاط إلى قائمة المشاركة في أندرويد، وأنت تختار التطبيق الذي يستلمه. هذه هي " +
                "المرة الوحيدة التي يخرج فيها أي محتوى من دبش. لا يرسل التطبيق النص إلى أي جهة " +
                "بنفسه، ولا يحتفظ بنسخة، ولا يسجّل التطبيق الذي اخترته. وإذا شاركت النص فعلًا، " +
                "يتعامل التطبيق الذي اخترته معه وفق سياسة الخصوصية الخاصة به."
        )
        PolicySection(
            title = "٦. الأطراف الأخرى",
            body = "لا يحتوي دبش على أي إعلانات أو أدوات تحليل أو تتبّع أو إحصاءات أعطال أو أدوات " +
                "تواصل اجتماعي. لا توجد خدمات خارجية ولا ملفات تعريف ارتباط، ولا تُباع أي بيانات " +
                "أو تُشارك مع أي جهة."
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
