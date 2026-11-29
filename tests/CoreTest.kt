import ir.laghv11.poc.DetectionCore as D
import ir.laghv11.poc.NotificationGate as G

fun main() {
    var passed = 0
    fun checkCase(name: String, result: Boolean) { check(result) { "FAIL: $name" }; println("PASS: $name"); passed++ }
    fun checkMsg(name: String, sender: String?, body: String?, dismiss: Boolean) = checkCase(name, (D.classify(sender, body).decision == D.Decision.DISMISS_CANDIDATE) == dismiss)
    val promo = "فروش ویژه مبلمان با تخفیف ۴۰ درصد\nلغو11"
    val sender = "30004567"
    listOf("لغو11", "لغو 11", "لغو۱۱", "لغو ۱۱", "لغو:۱۱", "لغو:11", "لغو١١", "لغو\u200c۱۱", "لغو\u200f۱۱", "لغو ۱۱.", "لغو：１１", "لغو\n11").forEachIndexed { i, suffix -> checkMsg("suffix-$i", sender, "حراج مبلمان\n$suffix", true) }
    listOf("10001234","20001234","30001234","50001234","90001234","۳۰۰۰۴۵۶۷","٣٠٠٠٤٥٦٧").forEachIndexed { i, s -> checkMsg("bulk-$i",s,promo,true) }
    listOf("کد ورود شما ۱۲۳۴۵۶", "رمز یکبار مصرف همراه تخفیف لغو11", "سفارش شما ثبت شد. تخفیف لغو11", "برداشت از حساب. تخفیف لغو11", "پرداخت قبض تخفیف لغو11", "نوبت درمان تخفیف لغو11", "پرواز شما تغییر کرد تخفیف لغو11", "بسته اینترنت تخفیف لغو11", "تایید خرید تخفیف لغو11", "OTP حراج لغو11", "تخفیف ۱۲۳۴۵۶ لغو11", "حراج لغو11 ادامه پیام", "حراج لغو111", "حراج بدون لغو", "اطلاع رسانی عمومی لغو11", "حراج… لغو11", "حراج... لغو11", "", "حراج لغو11" + " ".repeat(4096)).forEachIndexed { i, s -> checkMsg("keep-$i",sender,s,false) }
    listOf(null,"", "09120000000", "3000", "فروشگاه", "3000-1234", "123456789", "3000 1234").forEachIndexed { i,s -> checkMsg("unknown-sender-$i",s,promo,false) }
    checkMsg("null-body",sender,null,false)
    val google = "com.google.android.apps.messaging"
    val samsung = "com.samsung.android.messaging"
    val base = G.Envelope(google,google,true,true,false,false,1,sender,promo)
    checkCase("eligible-google", G.eligible(base)); checkCase("eligible-samsung",G.eligible(base.copy(source=samsung, defaultSms=samsung)))
    listOf(base.copy(source="other"), base.copy(defaultSms=null), base.copy(defaultSms=samsung), base.copy(isMessage=false), base.copy(clearable=false), base.copy(summary=true), base.copy(groupConversation=true), base.copy(messageCount=2), base.copy(messageCount=0), base.copy(body="رمز ورود 123456"), base.copy(sender=null), base.copy(body=null)).forEachIndexed { i,e -> checkCase("gate-keep-$i", !G.eligible(e)) }
    println("TOTAL: $passed passed, 0 failed (synthetic JVM checks only)")
}
