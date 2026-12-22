# RMO FLASH TOOL — جميع أجهزة Android. منصة إصلاح احترافية واحدة

مشروع متكامل يتكوّن من تطبيق أندرويد أصلي (**Kotlin + Jetpack Compose**) ومنصة ويب سحابية (**Node.js + HTML/CSS/JS**).

## محتويات المستودع
- `android-app/` — الكود المصدري لتطبيق **RMO FLASH TOOL** (USB OTG Fastboot، مستخرج صور الروم `.zip`، التحميل الجانبي ADB Sideload، مدير الروت، ومكتبات الأجهزة والشرائح الداخلية).
- `web-platform/` — الموقع الرسمي والمنصة السحابية مع واجهات API، فحص التوافق الذكي، لوحة الإدارة، ودعم Docker وNode.js.

## تشغيل الموقع محلياً أو على الاستضافة
```bash
cd web-platform
node server.js
```
أو عبر Docker:
```bash
cd web-platform
docker build -t rmo-flash-web .
docker run -d -p 3000:3000 rmo-flash-web
```
