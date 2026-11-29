package ir.laghv11.poc

import java.text.Normalizer

/** Pure local rules. No Android dependency, IO, logging or retained message contents. */
object DetectionCore {
    enum class Decision { KEEP, DISMISS_CANDIDATE }
    enum class Reason { ESSENTIAL_OR_AMBIGUOUS, NO_VALID_SENDER, NO_SUFFIX, NO_PROMO, HIGH_CONFIDENCE, INVALID_TEXT }
    data class Result(val decision: Decision, val reason: Reason)
    private val controls = Regex("[\\p{Cf}\\u0640]")
    private val marks = Regex("[\\u064B-\\u065F\\u0670]")
    private val whitespace = Regex("[\\s\\p{Z}]+")
    private val suffix = Regex("(?:^|\\s|[.!،؛:])لغو\\s*[:：=\\-]?\\s*11[\\s.!،؛:]*$")
    private val bulk = Regex("(?:1000|2000|3000|5000|9000)[0-9]{2,12}")
    private val essential = Regex("رمز|کد|ورود|تایید|تأیید|احراز|حساب|بانک|تراکنش|برداشت|واریز|موجودی|سفارش|مرسوله|ارسال شد|تحویل|قبض|پرداخت|بدهی|نوبت|درمان|بیمار|نسخه|پرواز|بلیط|بلیت|رزرو|مدرسه|دانشگاه|هشدار|امنیت|گذرواژه|بسته اینترنت|اشتراک|عضویت|فاکتور|رسید|otp|verification|password|login|security", RegexOption.IGNORE_CASE)
    private val promo = Regex("تخفیف|حراج|فروش\\s+ویژه|جشنواره\\s+فروش|خرید\\s+اقساطی|پیشنهاد\\s+ویژه|فروش\\s+فوق\\s*العاده|قیمت\\s+استثنایی")
    fun normalize(input: String): String {
        val canonical = Normalizer.normalize(input, Normalizer.Form.NFKC).map { c ->
            when (c) {
                in '۰'..'۹' -> '0' + (c - '۰')
                in '٠'..'٩' -> '0' + (c - '٠')
                'ي', 'ى' -> 'ی'; 'ك' -> 'ک'; '\u200c', '\u200d' -> ' '
                else -> c
            }
        }.joinToString("")
        return whitespace.replace(marks.replace(controls.replace(canonical, ""), ""), " ").trim()
    }
    private fun keep(reason: Reason) = Result(Decision.KEEP, reason)
    fun classify(sender: String?, text: String?): Result {
        if (text.isNullOrBlank() || text.length > 4096 || text.contains('…') || text.contains("...")) return keep(Reason.INVALID_TEXT)
        val body = normalize(text)
        // Guards intentionally overmatch; a missed advertisement is preferable to a missed essential alert.
        if (essential.containsMatchIn(body) || Regex("(?<![0-9])[0-9]{4,8}(?![0-9])").containsMatchIn(body)) return keep(Reason.ESSENTIAL_OR_AMBIGUOUS)
        if (sender == null || sender.length > 64 || !bulk.matches(normalize(sender))) return keep(Reason.NO_VALID_SENDER)
        if (!suffix.containsMatchIn(body)) return keep(Reason.NO_SUFFIX)
        if (!promo.containsMatchIn(body)) return keep(Reason.NO_PROMO)
        return Result(Decision.DISMISS_CANDIDATE, Reason.HIGH_CONFIDENCE)
    }
}

/** Fail-open gate for notifications; deliberately restrict this PoC to known default apps and single messages. */
object NotificationGate {
    val supportedPackages = setOf("com.google.android.apps.messaging", "com.samsung.android.messaging")
    data class Envelope(val source: String, val defaultSms: String?, val isMessage: Boolean,
        val clearable: Boolean, val summary: Boolean, val groupConversation: Boolean,
        val messageCount: Int, val sender: String?, val body: String?)
    fun eligible(e: Envelope): Boolean = e.source in supportedPackages && e.source == e.defaultSms &&
        e.isMessage && e.clearable && !e.summary && !e.groupConversation && e.messageCount == 1 &&
        DetectionCore.classify(e.sender, e.body).decision == DetectionCore.Decision.DISMISS_CANDIDATE
}
