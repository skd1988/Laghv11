# Laghv11 Android Core v0.1 (engineering PoC)

این پروژه نمونه آزمایشی محافظ اعلان پیامک فارسی است، نه محصول آماده انتشار. هیچ پیامکی را منتقل، حذف، ارسال، گزارش یا مسدود نمی‌کند. فقط درخواست حذف اعلان واجد شرایط را ارسال می‌کند. صدا و لرزش اولیه ممکن است پخش شود.

## ساخت و اجرا
- Android Studio، JDK 17، Android SDK 35 و Gradle 8.9 لازم است. AGP 8.7.3 و Kotlin 2.0.21 در پروژه مشخص شده‌اند.
- پروژه را در Android Studio باز کنید و Gradle Sync انجام دهید. اگر IDE نیاز به wrapper داشت، با Gradle 8.9 نصب‌شده در پوشه پروژه `gradle wrapper --gradle-version 8.9` اجرا کنید. فایل باینری wrapper در این بسته موجود نیست.
- `gradle :app:assembleDebug` یا Build APK در IDE؛ خروجی مورد انتظار `app/build/outputs/apk/debug/app-debug.apk`.
- فقط روی گوشی آزمایشی Android 11 (API 30) به بالا نصب کنید. ابتدا با پیام‌های ساختگی تست کنید؛ فعلاً روی گوشی اصلی استفاده نکنید.
- روی فعال‌سازی محافظت بزنید و مجوز دسترسی اعلان را در تنظیمات سیستم تأیید کنید. برای لغو مجوز دکمه مدیریت مجوز وجود دارد؛ توقف محافظت پردازش را خاموش می‌کند.
- تست JVM مستقل: `bash tests/run-core-tests.sh` با Kotlin CLI و JDK؛ نتایج ثبت‌شده در `docs/core-test-results.txt`.

## سیاست محافظه‌کارانه
فقط اعلان جدید از Google Messages یا Samsung Messages که واقعاً پیام‌رسان پیش‌فرض باشد، دسته message داشته باشد، قابل حذف باشد، خلاصه/گروهی نباشد و دقیقاً یک پیام MessagingStyle با نام نمایشی عددی مطابق عنوان داشته باشد، واجد بررسی است. سرشماره انبوه + عبارت انتهایی لغو۱۱ + عبارت تبلیغاتی باید همزمان وجود داشته باشند؛ الگوهای ضروری یا مبهم مانع اقدام می‌شوند. اعلان‌های ناشناخته، گروهی، محتوای ناقص و خطاها بدون دخالت باقی می‌مانند. نام نمایشی فرستنده سند احراز هویت نیست؛ RCS و SMS از اعلان همیشه قابل تفکیک نیستند. هیچ دسترسی مستقیم به SMS یا مخاطبان وجود ندارد.

## حریم خصوصی
Manifest فاقد uses-permission (از جمله INTERNET، READ_SMS، RECEIVE_SMS، SEND_SMS، READ_CONTACTS، Accessibility) است. سرویس با مجوز سیستمی BIND_NOTIFICATION_LISTENER_SERVICE محافظت شده و کاربر جداگانه دسترسی اعلان را تأیید می‌کند. این مجوز امکان مشاهده سایر اعلان‌ها را دارد؛ کد قبل از استخراج محتوا بسته پیام‌رسان را بررسی می‌کند. فقط وضعیت فعال‌سازی و شمارنده درخواست حذف در SharedPreferences ذخیره می‌شود؛ نه متن یا شناسه فرستنده. نسخه نهایی نیازمند بررسی merged manifest، پشتیبان‌گیری و مسیرهای logging و تست شبکه است.

## وضعیت و محدودیت‌ها
۶۱ بررسی مصنوعی JVM موفق؛ نه برآورد دقت روی پیام واقعی، نه تست اندروید. محیط تولید این بسته فاقد SDK/Gradle/ADB بود؛ APK ساخته نشده و فایل‌های وابسته به Android هنوز کامپایل یا اجرا نشده‌اند. نسخه‌های سازگار Google/Samsung باید روی گوشی تایید شوند. تشخیص کامل و حذف اعلان تضمین نیست؛ رقابت زمانی بین دریافت اعلان و cancelNotification باقی می‌ماند و ممکن است اعلان تغییر کند. شمارنده فقط درخواست حذف ثبت می‌کند. اندروید ۱۵ به بعد محتوای OTP را ممکن است پنهان کند. در صورت ابهام هیچ اقدامی انجام نمی‌شود. انتقال به Spam & Blocked گوگل حل نشده و خارج از این نسخه است.

## منابع رسمی
- https://developer.android.com/reference/android/service/notification/NotificationListenerService
- https://developer.android.com/reference/android/app/Notification.MessagingStyle.Message
- https://developer.android.com/reference/android/provider/Settings
- https://developer.android.com/reference/android/provider/Telephony.Sms
- https://developer.android.com/about/versions/15/behavior-changes-all
- https://developer.android.com/build/releases/agp-8-7-0-release-notes
