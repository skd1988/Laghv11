package ir.laghv11.poc

import android.app.Activity
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.provider.Telephony
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("protection", MODE_PRIVATE) }
    private lateinit var status: TextView
    private lateinit var count: TextView
    private lateinit var toggle: Button
    private lateinit var revoke: Button
    private val handler = Handler(Looper.getMainLooper())
    private val refresh = object : Runnable { override fun run() { render(); handler.postDelayed(this, 1000) } }
    private val component by lazy { ComponentName(this, SmsNotificationListener::class.java) }
    private fun granted() = getSystemService(NotificationManager::class.java).isNotificationListenerAccessGranted(component)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun label(text: String, size: Float, color: Int = Color.rgb(27, 47, 39)) = TextView(this).apply {
        this.text = text; textSize = size; setTextColor(color); gravity = Gravity.CENTER; setPadding(dp(4), dp(10), dp(4), dp(10))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; layoutDirection = View.LAYOUT_DIRECTION_RTL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(dp(24),dp(40),dp(24),dp(24)) }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(layout) }
        layout.addView(label("لغو۱۱", 32f)); layout.addView(label("محافظ اعلان پیامک • نسخه آزمایشی", 16f))
        status = label("", 22f); layout.addView(status)
        layout.addView(label("پیام‌رسان گوشی تغییر نمی‌کند. متن اعلان‌ها روی گوشی بررسی می‌شود و ذخیره یا ارسال نمی‌شود. مجوز اندروید امکان مشاهده اعلان سایر برنامه‌ها را هم می‌دهد؛ لغو۱۱ آنها را نادیده می‌گیرد.", 16f))
        layout.addView(label("این نسخه فقط اعلان تبلیغاتی را حذف می‌کند؛ پیامک در صندوق اصلی باقی می‌ماند. ممکن است صدا یا لرزش اولیه پخش شود.", 15f))
        count = label("", 16f); layout.addView(count)
        toggle = Button(this).apply { isAllCaps = false; setOnClickListener {
            if (prefs.getBoolean("enabled", false) && granted()) { prefs.edit().putBoolean("enabled", false).apply() }
            else { prefs.edit().putBoolean("enabled", true).apply(); if (!granted()) openAccessSettings() }
            render()
        } }; layout.addView(toggle, LinearLayout.LayoutParams(-1, -2))
        revoke = Button(this).apply { text = "مدیریت یا لغو مجوز اعلان"; isAllCaps = false; setOnClickListener { openAccessSettings() } }; layout.addView(revoke, LinearLayout.LayoutParams(-1,-2))
        setContentView(scroll)
    }
    private fun openAccessSettings() {
        if (Build.VERSION.SDK_INT >= 30) {
            try { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, component.flattenToString())); return } catch (_: Exception) { }
        }
        try { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) } catch (_: Exception) { prefs.edit().putBoolean("enabled", false).apply() }
    }
    private fun render() {
        val allowed = granted()
        val wanted = prefs.getBoolean("enabled", false)
        val supported = Telephony.Sms.getDefaultSmsPackage(this) in NotificationGate.supportedPackages
        status.text = when {
            !wanted -> "محافظت خاموش است"
            !allowed -> "در انتظار تأیید مجوز اعلان"
            !supported -> "پیام‌رسان فعلی هنوز پشتیبانی نمی‌شود"
            !ProtectionState.connected -> "سرویس متصل نیست"
            else -> "سرویس محافظ اعلان متصل است"
        }
        status.setTextColor(if (wanted && allowed && supported && ProtectionState.connected) Color.rgb(20,105,78) else Color.rgb(106,74,25))
        count.text = "درخواست‌های حذف اعلان: ${prefs.getLong("dismiss_requests", 0L)}\n(نه تعداد پیامک‌های منتقل‌شده به اسپم)"
        toggle.text = if (wanted && allowed) "توقف محافظت" else "فعال‌سازی محافظت"
        revoke.visibility = if (allowed || wanted) View.VISIBLE else View.GONE
    }
    override fun onResume() { super.onResume(); handler.removeCallbacks(refresh); handler.post(refresh) }
    override fun onPause() { handler.removeCallbacks(refresh); super.onPause() }
}
