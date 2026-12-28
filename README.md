# Xconn Search

![واجهة Xconn Search](docs/ui-mockup.webp)

## بالعربي

**Xconn Search** بحث موحّد لأجهزة الاستقبال Android TV من **Xconn** و **Aceconn**: العميل يكتب اسم الفيلم أو المباراة أو القناة مرة وحدة، وتطلع النتائج مرتبة حسب المصدر في صفحة وحدة:

- **قنوات الساتلايت** — بحث في أسماء القنوات ودليل البرامج (الآن/التالي)، وبضغطة يحوّل للقناة.
- **اشتراك IPTV** — بحث في قنوات وأفلام ومسلسلات اشتراك العميل نفسه، مثل تجربة TiviMate.
- **XconnTube / يوتيوب** — نتائج فيديو مع شارات الجودة لين 2160p HDR.
- **منصات البث** — بطاقات «ابحث في التطبيق» (Netflix، Shahid، Disney+ وغيرها) تفتح المنصة على نفس البحث، لأن المنصات ما تعطي مكتبتها لتطبيق خارجي.

### الحالة الحالية

نموذج أولي تفاعلي (`index.html`) ببيانات تجريبية: واجهة تلفزيون عربية RTL، لوحة مفاتيح على الشاشة (عربي/إنجليزي)، تنقّل بالأسهم مثل الريموت، وفلترة لحظية أثناء الكتابة.

### شرط أساسي

يثبّت كتطبيق عادي من متجر الجهاز أو ملف APK، **بدون خيارات مطوّر وبدون ADB** — المصنّع قافل خيارات المطوّر على هالأجهزة، فكل الشغل بصلاحيات تطبيق عادية.

### خطة الطريق

1. نموذج الواجهة التفاعلي (هذا المستودع).
2. تطبيق Android TV فعلي: بحث في قنوات/دليل الساتلايت من بيانات الجهاز، اشتراك IPTV يضيفه العميل، بحث XconnTube، وبطاقات منصات بروابط عميقة.
3. توزيع عبر متجر أجهزة Xconn/Aceconn وتحديثات من هذا المستودع.



### v0.9.1 — كيبورد مصمم داخل التطبيق

بطلب حسن مثل نور القرآن: كيبورد البحث المصمم داخل التطبيق صار الأساسي، بدون Gboard/كيبورد نظام للبحث (يبقى لحقول الاشتراك). تبديل عربي/English، أرقام، مسافة، حذف، مسح الكل، وتم، ونتائج مباشرة أثناء الكتابة، والرجوع يقفل الكيبورد أولًا. إصلاح استجابة أزرار الكيبورد لـOK.

### v0.9.1 — designed in-app keyboard

At Hassan's request, like Noor Al-Qur'an: the designed in-app keyboard is now the primary search keyboard, no Gboard/system IME for search (system keyboard remains for subscription fields). Arabic/English switch, digits, space, delete, clear all, Done, live results while typing, Back closes keyboard first. Fixed keyboard buttons not responding to OK.

### v0.9.0 — نتائج مباشرة لفريقك المفضل

بطلب حسن: بطاقات الفرق المفضلة ولوحة «مباريات اليوم» تعرض النتيجة الحالية والدقيقة وحالة المباراة أثناء اللعب (مباشر · الدقيقة · النتيجة)، وتتحدّث تلقائيًا كل دقيقة أثناء المباراة من مصدر المباريات، مع بقاء القناة الناقلة من اشتراك IPTV وكل مزايا v0.8.7 كما هي.

### v0.9.0 — live scores for your favorite team

At Hassan's request: favorite-team cards and the Today matches panel show the current score, minute and match status while playing (live · minute · score), auto-refreshing every minute during the match from the fixtures source, with the broadcasting channel from the IPTV subscription and all v0.8.7 features preserved.

### v0.8.7 — البحث ما يفتح مباريات اليوم

من فيديو حسن: OK على شريط البحث يفتح كيبورد النظام، وبعدها تفتح لوحة «مباريات اليوم» خلف الكيبورد. السبب المرجّح: زر OK نزل (DOWN) واستهلكه التطبيق، ثم انقلب وضع التحرير فتسرّب رفع الزر (UP) وولّد نقرة مصنّعة فعّلت اللوحة. الحل على أربع طبقات: التطبيق الأصلي يبتلع UP لأي زر استهلك DOWN مهما تغيّر وضع التحرير؛ وOK أثناء التحرير يُستهلك بالكامل ولا يعيد التفعيل؛ وأثناء تحرير البحث (و1.5 ثانية بعد فتحه) تُتجاهل نقرات «مباريات اليوم» والفرق والتحديثات والاشتراكات والاختصارات؛ ولو سرق أحدها التركيز أثناء البحث يرجع التركيز لحقل البحث.

### v0.8.7 — search no longer opens Today matches

From Hassan's video: OK on the search bar opened the system keyboard, then the Today matches panel opened behind it. Likely cause: the OK DOWN was consumed natively, editing flipped on, and the key UP leaked through synthesizing a click that activated the panel. Four-layer fix: native swallows the UP of any consumed DOWN regardless of editing state; OK while editing is fully consumed and never re-activates; while search is editing (and 1.5s after opening) clicks on Today/teams/updates/subscriptions/chips are ignored; and if one steals focus during search, focus returns to the search field.

### v0.8.6 — الكيبورد يفتح أكيد

حسن قال على v0.8.5 «ما فتح الكيبورد» بعد ما كان يفتح في v0.8.4. السبب: تجميد التخطيط قبل التركيز و`preventScroll` كسرا فتح كيبورد النظام، ولوحة المفاتيح المدمجة كانت تقفل نفسها فورًا لأن معالج التركيز اعتبر الانتقال لأزرارها خروجًا من الحقل. الحل: رجعنا لترتيب v0.8.4 المجرّب على الجهاز (الحقل قابل للتحرير ثم تركيز عادي ثم كيبورد قسري SHOW_FORCED)، وتجميد التخطيط صار يطبَّق فقط بعد ما يصغّر الكيبورد نافذة العرض فعلًا، وإذا ما صغّرت النافذة خلال 800ms تطلع اللوحة العربية المدمجة أكيد وتبقى مفتوحة للتنقّل بالريموت.

### v0.8.6 — keyboard opens, guaranteed

Hassan reported on v0.8.5 "the keyboard didn't open" after it opened in v0.8.4. Cause: locking the layout before focus plus `preventScroll` broke the system IME, and the built-in fallback keyboard closed itself instantly because the focus handler treated moving to its buttons as leaving the field. Fix: back to the device-proven v0.8.4 order (editable, then plain focus, then forced IME SHOW_FORCED); the layout lock now applies only after the IME actually shrinks the viewport; and if the viewport has not shrunk within 800ms the built-in Arabic keyboard is guaranteed to appear and stay open for remote navigation.

### v0.8.5 — ثبات الصفحة مع الكيبورد وبحث عربي

من فيديو حسن على v0.8.4: كيبورد النظام صار يفتح، بس الصفحة تقفز ويصير فراغ كبير تحت المنصات لأن الكيبورد يصغّر نافذة العرض فتنضغط الشبكة ويتغيّر التخطيط. الحل: قبل فتح الكيبورد نجمّد ارتفاع التخطيط على ارتفاع الشاشة الكامل ونحفظ مواضع التمرير، ومع ظهور الكيبورد نرفع الصفحة ككتلة وحدة بمقدار ارتفاعه فلا يتغيّر أي تخطيط ويبقى شريط البحث ظاهرًا فوق الكيبورد مباشرة، وعند الإغلاق يرجع كل شي لمكانه. وحقل البحث صار `lang="ar"` واتجاهه RTL حتى يفتح الكيبورد عربيًا، والفلترة المباشرة أثناء الكتابة كما هي، ولوحة المفاتيح المدمجة الاحتياطية باقية لو ما ظهر كيبورد النظام.

### v0.8.5 — keyboard stability + Arabic search

From Hassan's v0.8.4 video: the system keyboard now opens, but the page jumps and a huge empty space appears under the platforms because the IME shrinks the viewport and the grid reflows/compresses. Fix: before opening the IME, freeze the layout height at full screen height and save scroll positions; as the keyboard appears, lift the whole page as one block by the keyboard height so nothing reflows and the search bar stays visible right above the keyboard; on close everything restores. The search field now carries `lang="ar"` + RTL so the IME opens in Arabic; live filtering is unchanged and the built-in fallback keyboard remains if the system IME never appears.

### v0.8.4 — إصلاح البحث: الكيبورد يفتح والبحث يبحث

بطلب حسن بعد فيديو من جهازه: شريط البحث كان يتركّز ذهبي والكيبورد ما يفتح والبحث ما يبحث. السبب: الحقل كان يُركّز وهو readonly فما تنشأ وصلة إدخال، وطلب إظهار الكيبورد كان SHOW_IMPLICIT وهو لا يعمل على سوفتوير هالجهاز. الحل: الحقل يصير قابلًا للتحرير قبل التركيز، والكيبورد يُطلب قسرًا (SHOW_FORCED + restartInput) مع إعادة محاولة، وOK على شريط البحث وزر العدسة بالريموت والنقر على الشريط كله تفتح كيبورد النظام، والكتابة تفلتر مباشرة و«تم» يبقي الكلمة والنتائج. وإذا ما ظهر كيبورد النظام أبدًا، تطلع لوحة مفاتيح مدمجة عربية/إنجليزية بالريموت كبديل حتى ما يتعطل البحث. ارتفاع شريط البحث طبيعي.

### v0.8.4 — search fix: keyboard opens, search searches

Per Hassan's device video: the search bar focused gold but the keyboard never opened and search did not search. Cause: the field was focused while readonly so no input connection was created, and the IME was requested with SHOW_IMPLICIT, a no-op on this firmware. Fix: field becomes editable before focus, IME requested forced (SHOW_FORCED + restartInput) with retries; OK on the search bar, the remote magnifier, and clicking the whole bar open the system keyboard; typing live-filters and Done keeps query + results. If the system IME never appears, a built-in Arabic/English remote keyboard shows as fallback so search never dead-ends. Search bar height normalized.

### v0.8.3 — بطاقات وبحث أصغر، صفّان، وحروف أصغر

بطلب حسن: التنقّل بالأسهم كان أصعب شي، فبدل البطاقات الكبيرة فوق وصندوق البحث الكبير صغّرنا كل شي: بطاقتا المباريات فوق صارتا في صف واحد أضغط (ارتفاعها على التلفزيون 96px بدل 146)، وصندوق البحث السفلي صار شريطًا نحيفًا (خط 15px وأزرار أصغر)، وبطاقات النتائج صغرت (160×128 بدل 212×238) مع حروف أصغر داخل كل إطار وحشوة ومسافات أضيق، فصار صفّان من النتائج يظهران معًا على الشاشة وبطاقات أكثر في الصف الواحد — ضغطات أسهم أقل وكل شي قدام عينك. نموذج تركيز v0.8.2 كما هو بالحرف: الأسهم بين البطاقات كاملة بإطار ذهبي وامض، OK يدخّلك البطاقة، والرجوع/Exit يطلّعك منها.

### v0.8.3 — smaller cards and search, two rows, smaller text

Per Hassan, arrow navigation was still the hardest part, so instead of big cards on top and a big search box everything shrank: the two match cards sit in one compact row (96px tall on TV, was 146), the bottom search is a slim bar (15px text, smaller buttons/chips), and result cards are smaller (160×128, was 212×238) with smaller text inside every frame and tighter padding/gaps, so two result rows show together on screen with more cards per row — fewer arrow presses, everything in view. The v0.8.2 card focus model is preserved exactly: arrows move between whole cards with a gold pulsing frame, OK enters a card, Back/Exit leaves it.

### v0.8.2 — تنقّل بالبطاقات: OK للدخول ورجوع للخروج

بطلب حسن تغيّر نموذج التركيز: الأسهم تتنقّل بين **البطاقات كاملة** (بطاقات المباريات وبطاقات البوسترات) والبطاقة المختارة عليها إطار ذهبي **يومض**، والأزرار داخل البطاقة (القناة الناقلة / زر الفتح) ما توصلها الأسهم مباشرة. ضغطة **OK** تدخّلك داخل البطاقة فتتحرك الأسهم بين عناصرها، وزر **الرجوع/Exit** يطلّعك منها ويرجع التنقّل بين البطاقات للانتقال للبطاقة اللي بعدها. وانحذف سطر اسم المنصة الثاني (العربي تحت الشعار الإنجليزي) نهائيًا، وترويسة بطاقة المباراة صارت سطرًا واحدًا نظيفًا: البطولة والوقت فقط.

### v0.8.2 — card focus model: OK to enter, Back to exit

Per Hassan, focus now moves between **whole cards** (match cards and poster cards) with a gold **pulsing** frame on the selected card; inner buttons (broadcasting channel / open action) are not arrow-reachable. **OK** enters the card so arrows move inside it; **Back/Exit** leaves it and card-level navigation resumes to the next card. The duplicate platform subtitle name line (Arabic under the English logo) is removed entirely, and the match-card header is one clean line: competition and time only.

### v0.8.1 — تلميع التصميم الذهبي

من فيديو حسن بعد التصميم الجديد: اسم المنصة كان يتكرر في البطاقة (TOD TOD / Shahid Shahid) فصار الاسم مرة وحدة، وشريط البحث السفلي صار سطرًا واحدًا بدون تكرار أو كسر، وترويسة بطاقة المباراة (البطولة والتاريخ) سطر واحد بنقاط حذف بدون تداخل أو قصّ غريب، والنص المتحرك صار يتحرك فقط على زر القناة الناقلة المركّز عليه ومقصوصًا داخله (أسماء الفرق وعناوين البطاقات ثابتة)، وصفوف البوسترات صار ارتفاع بطاقاتها ثابتًا والتركيز إطار ذهبي فقط بدون قفزة عمودية.

### v0.8.1 — gold design polish

From Hassan's video after the redesign: platform cards duplicated the name (TOD TOD / Shahid Shahid) — now the name shows once; the bottom search bar is a single line with no duplication/wrap; the match-card header (competition/date) is one ellipsized line with no overlap; marquee text scrolls only on the focused broadcasting-channel button, clipped inside it (team names and card titles stay static); poster-row cards have a fixed height and focus is a gold ring only, with no vertical jump.

### v0.8.0 — تصميم جديد كامل (الذهبي السينمائي)

اعتمد حسن تصميمًا جديدًا («جميل جدًا») وبُنيت الواجهة عليه: خلفية داكنة سينمائية بلمسة ذهبية، ترويسة نحيفة (شعار XCONN SEARCH وأزرار حبوب: مباريات اليوم، فرقي، التحديثات، اشتراكات، والساعة)، بطاقتا مباراة متساويتان بأسلوب الملعب (اسم الفريقين وVS ذهبي والعدّاد وزر القناة الناقلة الذهبي)، تبويبات نظيفة محاذاة لليمين، وصفوف بوسترات أفقية لكل قسم (قنوات ساتلايت، IPTV، XconnTube، منصات البث) تتمرر بالريموت أفقيًا وعموديًا، وشريط بحث سفلي واحد «ابحث في كل المصادر» مع اختصارات (قنوات، أفلام، مباريات) وبحث صوتي. كل الميزات كما هي: الاشتراكات، فرقي، مباريات اليوم، التحديث داخل التطبيق، قفل Xconn/Aceconn، خط الثمانية، تنقّل الريموت الكامل، وكيبورد النظام بزر العدسة. التصميم المعتمد في `assets/design_v2.png`.

### v0.8.0 — full redesign (cinematic gold)

Hassan approved a new design mockup and the home UI was rebuilt to match: dark cinematic background with gold accents, slim header (XCONN SEARCH logo, pill buttons for today's matches / my teams / updates / subscriptions, clock), two equal stadium-style match cards (team names, gold VS, countdown, gold broadcasting-channel button), clean right-aligned tabs, horizontal poster rows per section (satellite channels, IPTV, XconnTube, streaming platforms) scrolling horizontally and vertically with the remote, and one bottom search bar «ابحث في كل المصادر» with quick chips (channels, movies, matches) and voice search. All features unchanged: subscriptions, my teams, today's matches, in-app updater, Xconn/Aceconn gate, Thmanyah font, full remote navigation, and system keyboard via the remote search button. Approved mockup: `assets/design_v2.png`.

### v0.7.3 — أقرب مباراتين جنب بعض والنتائج ظاهرة

من فيديو حسن: ٣ بطاقات مباريات صارت وحدة طويلة يسار وبطاقتين متراكبتين يمين وفراغ، وأقسام النتائج تحت التبويبات برا الشاشة. v0.7.3: الرئيسية تعرض **أقرب مباراتين فقط** متساويتين جنب بعض في صف واحد ثابت الارتفاع (158px على التلفزيون) وبطاقات أضغط، وباقي الفرق في «مباريات اليوم» و«فرقي». صغّرنا صفوف الترويسة والتبويبات والبحث حتى تبقى التبويبات وأول صف نتائج ظاهرة على شاشة التلفزيون، والتنقّل بالريموت يمرّر حاوية النتائج نفسها بسلاسة للوصول لكل الأقسام.

### v0.7.3 — next two matches side by side, results visible

From Hassan's video: 3 match cards became one tall card on the left, two stacked on the right, empty space, and the results sections below the tabs were off screen. v0.7.3: home shows only the **next two matches**, equal side by side in one fixed-height compact row (158px on TV); other teams live in «مباريات اليوم» / «فرقي». Header/tabs/search rows slimmed so tabs + first results row stay visible on the TV viewport, and remote navigation scrolls the results container itself smoothly to reach every section.

### v0.7.2 — إصلاح الرئيسية: الأقسام ظاهرة والبطاقات متساوية

من فيديو وصوت حسن: أقسام الساتلايت والمنصات اختفت من التصميم الجديد، وبطاقات المباريات غير متساوية (وحدة ضخمة يسار وبطاقتين يمين وفراغ)، وشريط التبويبات شكله غريب. السبب إن البطاقات غير المتساوية ضغطت صف النتائج برا الشاشة. v0.7.2: بطاقات مباريات متساوية الارتفاع في شبكة عمودين (بحد أقصى ٤، `grid-auto-rows:1fr` وتمدد كامل وأزرار القنوات أسفل البطاقة)، وتبويبات نظيفة بعرض كامل (الكل، ساتلايت، IPTV، XconnTube، منصات) مع عدّادات، وأقسام نتائج مضغوطة تظهر كلها بدون بحث (ساتلايت وIPTV تجريبي وXconnTube ومنصات) والبحث يفلتر الكل.

### v0.7.2 — home fix: sections visible, equal match cards

From Hassan's video and voice note: the satellite/platforms sections disappeared in the new design, match cards were unequal (one huge on the left, two on the right, empty space), and the tabs bar looked odd — the unequal cards squeezed the results row off screen. v0.7.2: equal-height match cards in a two-column grid (cap 4, `grid-auto-rows:1fr`, full stretch, channel buttons pinned to the card bottom), clean full-width tabs (الكل، ساتلايت، IPTV، XconnTube، منصات) with counts, and compact result groups all visible with no query (demo satellite, IPTV, XconnTube, platforms) while search filters everything.

### v0.7.1 — خط الثمانية

بطلب حسن صارت الواجهة العربية بخط **الثمانية**: النصوص بـ **Thmanyah Sans** والعناوين بـ **Thmanyah Serif Display**، مع خط النظام بديلًا عند عدم توفر الاتصال. الخط يُحمّل من CDN فقط (`https://cdn.jsdelivr.net/npm/@dawod/thmanyah-font-web/index.css`) ولا تُوزّع ملفات الخط داخل المستودع أو الـ APK. شكرًا لفريق/قناة الثمانية على الخط الجميل، ولمشروع `thmanyah-font-web` على إتاحته للويب.

### v0.7.1 — Thmanyah Arabic font

At Hassan's request the Arabic UI now uses the **Thmanyah** typeface: body text in **Thmanyah Sans** and headings in **Thmanyah Serif Display**, falling back to the system font when offline. The font is loaded from CDN only (`https://cdn.jsdelivr.net/npm/@dawod/thmanyah-font-web/index.css`); no font files are redistributed in this repo or the APK. Credit and thanks to Thmanyah for the beautiful typeface and to the `thmanyah-font-web` project for the web package.

### v0.7.0 — ترتيب رئيسية نظيف

من فيديو حسن: الرئيسية كانت مكسورة — بطاقة المباراة عمود ضيق في النص لأنها كانت تُرسم داخل عمود النتائج، والكيبورد ماخذ النصف الأيمن، والنتائج مقطوعة من اليسار، والنص المتحرك ينزلق فوق جيرانه وزر «ضد»، وتركيز الريموت في لوحة «فرقي» يقفز/يلف لأزرار الترويسة أثناء التمرير. v0.7.0: بطاقات المباريات صارت في صفها الخاص بعرض الشاشة كامل (عمودان) تحت الترويسة مباشرة، وتحتّها البحث والكيبورد في قسم والتبويبات والنتائج في قسم ثاني منفصل بدون تداخل أو قطع. النص المتحرك صار يتحرك فقط على العنصر المركّز عليه بالريموت، مقصوصًا داخل صندوقه وبسرعة أبطأ، وبدون ما يغطي زر «ضد». وتركيز اللوحات محبوس داخلها فعليًا: إحداثيات عناصر اللوحة تُحسب طازجة كل ضغطة (بدون كاش قديم أثناء التمرير)، وأي محاولة هروب للتركيز لأزرار الترويسة ترجع داخل اللوحة فورًا، وEnter برا اللوحة ما يضغط أزرار الترويسة. وبفكرة حسن الإضافية في نفس النسخة: **انحذفت لوحة المفاتيح الداخلية نهائيًا** — الرئيسية صارت ترويسة، بطاقات مباريات، تبويبات، نتائج، وشريط بحث واحد أسفل الشاشة «ابحث في كل المصادر». زر البحث (العدسة) في الريموت أو OK على مربع البحث يفتح كيبورد النظام/قوقل مباشرة، والكتابة تحدّث النتائج لحظيًا، وDone أو الرجوع يخفي الكيبورد.

### v0.7.0 — clean home layout overhaul

From Hassan's video: the home screen was broken — the match card was a narrow column in the middle because it rendered inside the results column, the keyboard took the right half, results were truncated on the left, marquee text slid over neighbours and the «ضد» badge, and remote focus in the team picker jumped/wrapped to header buttons while scrolling. v0.7.0: match cards now live in their own full-width two-column row directly under the header; below it, search+keyboard and tabs+results are separate clear sections with no overlap or truncation. Marquee text now scrolls only on the remote-focused element, clipped inside its box, slower, never covering the «ضد» badge. Panel focus is truly trapped: panel item geometry is recomputed fresh on every press (no stale cache while scrolling), any focus escape to header buttons is pulled straight back inside, and Enter outside the panel cannot click header buttons. Plus Hassan's same-version idea: **the on-screen keyboard is removed entirely** — home is header, match cards, tabs, results, and one bottom search bar «ابحث في كل المصادر». The remote SEARCH (magnifier) button or OK on the search box opens the Google/system IME directly, typing updates results live, and Done/Back hides the keyboard.

### v0.6.9 — اللوجو النهائي بالشعار الكامل

اللوجو المبهر نفسه بعد ملاحظة حسن على الشعار: صار مكتوبًا تحت الاسم **Search. Stream. Matches Today. Everything.** حتى يشمل مباريات اليوم (`assets/logo_final2.png`، 1280×720). رُكّب بانرًا بكل الكثافات (160×90 إلى 640×360) وأيقونة مقصوصة من قلب العدسة بكل كثافات mipmap. هذي النسخة الوحيدة اللي تُنشر من سلسلة اللوجو (v0.6.6–v0.6.8 ما نُشرت إصداراتها).

### v0.6.9 — final logo with full tagline

The same wow logo after Hassan's tagline note: it now reads **Search. Stream. Matches Today. Everything.** under the name, so it covers today's matches too (`assets/logo_final2.png`, 1280x720). Installed as the banner at all densities (160x90 to 640x360) and as an icon cropped from the lens center at all mipmap densities. This is the only release published from the logo series (v0.6.6-v0.6.8 releases were not published).

### v0.6.8 — اللوجو المبهر النهائي

اللوجو النهائي المبهر اللي اعتمده حسن بحماس: مكبرة ذهبية زجاجية بانعكاس وإضاءة سينمائية لامّة كل شيء حولها وداخلها — منصات ومباريات وساتلايت وأفلام وقنوات، بدون تركيز على مصدر واحد (`assets/logo_final.png`، 1280×720). رُكّب بانرًا بكل الكثافات (160×90 إلى 640×360) وأيقونة مقصوصة من قلب العدسة بكل كثافات mipmap. هذي النسخة تحل محل v0.6.6 و v0.6.7 اللي ما نُشرت إصداراتهما.

### v0.6.8 — final wow logo

The final wow logo Hassan enthusiastically approved: a golden glass magnifier with reflection and cinematic lighting gathering everything inside and around it — platforms, matches, satellite, movies, and channels, with no single source dominating (`assets/logo_final.png`, 1280x720). Installed as the banner at all densities (160x90 to 640x360) and as an icon cropped from the lens center at all mipmap densities. This release supersedes v0.6.6 and v0.6.7, whose releases were not published.

### v0.6.7 — اللوجو النهائي

اللوجو النهائي بعد تصحيح حسن: مكبرة زجاجية بانعكاس لامّة كل شيء **بالتساوي** — بداخلها بلاطات يوتيوب والمنصات والمباريات والساتلايت بحجم واحد بدون تركيز على يوتيوب وبدون تكراره، وحولها بلاطات بقية المصادر (`assets/logo_f.png`). رُكّب بانرًا بكل الكثافات (160×90 إلى 640×360) وأيقونة مقصوصة من قلب المكبرة بكل كثافات mipmap. هذي النسخة تحل محل v0.6.6 اللي ما نُشرت.

### v0.6.7 — final logo

Final logo after Hassan's correction: a glass magnifier with reflection gathering everything **equally** — inside it, same-size tiles for YouTube, platforms, matches, and satellite with no focus on or repetition of YouTube, surrounded by the other source tiles (`assets/logo_f.png`). Installed as the banner at all densities (160x90 to 640x360) and as an icon cropped from the magnifier center at all mipmap densities. This release supersedes the unpublished v0.6.6.

### v0.6.6 — لوجو جديد

لوجو جديد مختلف عن XconnTube اعتمده حسن: مكبرة صفراء لامّة كل شيء — بداخلها زر تشغيل يوتيوب وحولها بلاطات المنصات والمباريات والساتلايت اللي يدوّر عليها التطبيق (`assets/logo_d.png`). رُكّب بانرًا بكل الكثافات (160×90 إلى 640×360) وأيقونة مقصوصة من قلب المكبرة بكل كثافات mipmap.

### v0.6.6 — new logo

A new logo distinct from XconnTube, approved by Hassan: a yellow magnifier gathering everything — a YouTube play button inside it, surrounded by tiles for the platforms, matches, and satellite the app searches (`assets/logo_d.png`). Installed as the banner at all densities (160x90 to 640x360) and as an icon cropped from the magnifier center at all mipmap densities.

### v0.6.5 — بطاقات المباريات عمودين على التلفزيون فعليًا

على جهاز حسن بقيت بطاقات مباريات الرئيسية عمودًا واحدًا ضخمًا (ريال مدريد بعرض الشاشة وآرسنال تحته) رغم v0.6.4 — السبب إن عرض متصفح التلفزيون بالبكسل البرمجي 900 أو أقل، فانطبق شرط الشاشات الضيقة وانهار العمودان لعمود واحد. v0.6.5: في وضع التلفزيون تُفرض شبكة عمودين جنب بعض مهما كان العرض (`!important`)، ببطاقات أقصر (حشو وخطوط وزر «ضد» وأزرار قنوات أصغر، وبحد أقصى زرّي قناة مثل قبل). نفس الفرض على قائمة «مباريات اليوم» عمودين. وشرط الانهيار لعمود واحد صار للجوال الضيق فقط (620px).

### v0.6.5 — match cards really two columns on TV

On Hassan's TV the home match cards stayed one huge column (Real Madrid full width, Arsenal below) despite v0.6.4 — the TV WebView CSS viewport is 900px or less, so the narrow-screen breakpoint collapsed the two columns into one. v0.6.5: in TV mode a two-column side-by-side grid is forced regardless of width (`!important`), with shorter cards (smaller padding, fonts, «ضد» badge, and channel buttons; still max two channel buttons). Same forcing for the today's-matches list. The one-column collapse now only applies to narrow phones (620px).

### v0.6.4 — بطاقات مباريات الرئيسية بعمودين

بطاقات مباريات الفرق المفضلة في الصفحة الرئيسية كانت ضخمة ومكدسة فوق بعضها وبأزرار قنوات كثيرة، فالتنقّل فيها بالريموت مزعج. v0.6.4: البطاقات شبكة عمودين جنب بعض (عمود واحد على الشاشات الضيقة)، مضغوطة بخطوط وحشو أصغر وزر «ضد» أصغر، وبحد أقصى زرّي قناة في البطاقة. أضيفت أسماء عربية لفرق منافسة ما كانت في القائمة (إيفرتون، كريستال بالاس وغيرها من الدوريات الكبرى والسعودي)، مع عزل اتجاه النص (bdi) لأسماء الفرق والبطولة والقنوات حتى ما تتداخل العربي والإنجليزي. والنص اللي ما يكفيه مكانه (اسم فريق أو قناة أو عنوان بطاقة) يصير سطر واحد يتحرك ببطء مثل الشريط المتحرك حتى تقرأ الجزء المقطوع بدل ما ينكسر سطرين، ويتحرك أسرع عند التركيز عليه بالريموت، ومع تقليل الحركة يرجع نقاط حذف.

### v0.6.4 — two-column home match cards

Favorite-team match cards on the home page were huge, stacked, and crowded with channel buttons, making remote navigation ugly. v0.6.4: cards are a compact two-column grid side by side (one column on narrow screens) with smaller fonts/padding and a smaller «ضد» badge, and at most two channel buttons per card. Arabic names were added for opponent teams not in the picker (Everton, Crystal Palace, and others across the big leagues and Saudi), with bidi isolation (bdi) on team, competition, and channel names so Arabic and English never overlap. Text that does not fit its box (team name, channel, or card title) stays on one line and scrolls slowly like a marquee so the cut-off part can be read instead of wrapping to two lines; it scrolls faster on remote focus/hover, and falls back to ellipsis with reduced motion.

### v0.6.3 — لوحة فرقي بعرض كامل

شكل لوحة «فرقي» كان مكسور: الفرق محصورة في عمودين ضيقين وباقي الشاشة فاضي وعناوين الدوريات مزاحة — السبب إن حاوية الفرق نفسها كانت شبكة، فصارت عناوين الدوريات والشبكات الداخلية عناصر فيها. v0.6.3: اللوحة بعرض الشاشة كامل، كل دوري قسم بعرض كامل عنوانه واضح وتحته شبكة فرق ٤ أعمدة بأزرار مضغوطة، وتمرير التركيز داخل اللوحة فقط بأقل حركة بدون قفزات. نفس الإصلاح على لوحات مباريات اليوم (عمودان) والاشتراكات والتحديثات: عرض كامل وفتح بدون قفزة تمرير.

### v0.6.3 — full-width team picker

The «فرقي» panel layout was broken: teams squeezed into two narrow columns, huge empty space, league labels displaced — the outer container was itself a grid, so league headings and the nested per-league grids became its items. v0.6.3: the panel is full-width, each league is a full-width section with a clear title row and a 4-column team grid with compact buttons, and focus scrolling moves only the panel by the minimal delta (no jumps). Same treatment for today's-matches (2 columns), subscriptions, and updates panels: full width, opens without a scroll jump.

### v0.6.2 — فرقي بدون لاق + خاص بأجهزة Xconn و Aceconn

لوحة «فرقي» كانت تلق أول دقيقة أو دقيقتين عند فتحها ثم تصير سلسة — السبب تحميل المباريات ومطابقة القناة الناقلة من آلاف عناصر الاشتراك على نفس خيط الواجهة. v0.6.2: اللوحة تفتح فورًا، مطابقة القنوات صارت مجزأة غير حاجبة (فريق كل نبضة) ومن مجموعة قنوات حية/رياضية مختصرة بدل كل العناصر، إعادة رسم الرئيسية مدمجة ومؤجلة لين تقفل اللوحة، جلب المباريات متدرج وينتخطى الكاش الطازج (أقل من ٦ ساعات)، وبحث دليل البرامج ينتظر إغلاق اللوحة.

وقفل جهاز مثل XconnTube: التطبيق خاص بأجهزة **Xconn** و **Aceconn** — فحص أصلي لبيانات الجهاز (المصنّع/العلامة/الموديل) أو وجود حزمة القنوات `com.excellence.osd.gulf` أو تطبيق LiveTV/DVBPlay، وغيرها تطلع شاشة «هذا التطبيق خاص بأجهزة Xconn و Aceconn». التثبيتات الحالية اللي عندها اشتراك أو فرق محفوظة مستثناة (ما تنقفل على العملاء)، وأي خطأ في الفحص يفتح التطبيق بدل ما يقفله.

### v0.6.2 — team picker without lag + Xconn/Aceconn devices only

The «فرقي» panel lagged for a minute or two on first open, then went smooth — fixture loading and broadcasting-channel matching over thousands of subscription entries ran on the UI thread. v0.6.2: the panel opens instantly, channel matching is chunked async (one team per tick) over a live/sports candidate subset instead of every entry, home re-renders are coalesced and deferred until the panel closes, fixture fetches are staggered and skip a fresh (<6h) cache, and EPG lookup waits for the panel to close.

Plus a device gate like XconnTube: the app is for **Xconn** and **Aceconn** devices only — a native check of Build manufacturer/brand/model/device, the DVB package `com.excellence.osd.gulf`, or a LiveTV/DVBPlay app; anything else gets a full-screen «هذا التطبيق خاص بأجهزة Xconn و Aceconn» lock. Existing installs with a saved subscription or teams are grandfathered (customers never locked out), and any check error fails open.

### v0.4.3 — تحويل قنوات صادق + محاولات متعددة + تشخيص

تجربة الجهاز: الرسالة قالت «حوّلنا على قناة 105» لكن القناة ما تغيّرت — أمر shell أبلغ نجاحًا والأزرار ما وصلت. v0.4.3: نجاح صارم (خروج 0 وبدون أي مخرجات)، محاولات متباعدة (أرقام+OK، أرقام+ENTER بعد انتظار أطول، numpad، `input keyboard text`، حقن InputManager بمصدر لوحة مفاتيح)، ورسالة صادقة: «أرسلنا رقم القناة» أو «السوفتوير ما قبل كتابة الرقم — يحتاج ربط رسمي من المصنع». تشخيص آخر محاولة (الطريقة وأكواد الخروج) يظهر أسفل لوحة اشتراكات IPTV للتصوير. طبقة TvView الرسمية تبقى أولًا.

### v0.4.3 — honest tuning, multiple attempts, diagnostics

Device test: toast claimed channel 105 switched but it never changed — shell reported success while keys never landed. v0.4.3: strict success (exit 0, both streams empty), spaced attempts (digits+OK, digits+ENTER after longer settle, numpad, `input keyboard text`, InputManager inject with keyboard source), honest toasts, and last-attempt diagnostic (method + exit codes) shown at the bottom of the IPTV subscriptions panel for screenshots. TvView layer remains first.


### v0.4.7 — فهرسة Xtream عبر player_api.php

تشخيص الجهاز: كل صيغ `get.php` ردّت HTTP 403 لكن `player_api.php` قبل البيانات (والاشتراك ينتهي 2026-12-27). v0.4.7 تفهرس اشتراكات Xtream من الـ API مباشرة أولًا: دخول + فئات وقنوات مباشرة وأفلام ومسلسلات (`get_live_streams`/`get_vod_streams`/`get_series`)، وروابط تشغيل `/live|movie|series/...`، وتاريخ انتهاء الاشتراك يظهر بالعربي في قائمة الاشتراكات ورسالة التحميل. سلسلة `get.php` تبقى بديلًا إذا فشل الـ API. التشخيص يسجل كل محاولة بدون بيانات دخول.

### v0.4.7 — Xtream indexing via player_api.php

Device diagnostic: every `get.php` variant returned HTTP 403 but `player_api.php` accepted the credentials (subscription expiring 2026-12-27). v0.4.7 indexes Xtream subscriptions via the API first: auth + categories and live/VOD/series (`get_live_streams`/`get_vod_streams`/`get_series`), playable `/live|movie|series/...` URLs, and the subscription expiry shown in Arabic in the subscription list and load message. The `get.php` chain remains as fallback if the API fails. Diagnostics record every attempt without credentials.

### v0.4.6 — تجاوز رفض 403 من سيرفر IPTV

تشخيص الجهاز: البيانات وصلت وصحيحة الشكل لكن السيرفر رد HTTP 403 على القائمة. v0.4.6 تجرّب سلسلة بدائل وتوقف عند أول قائمة ناجحة: `m3u_plus/ts` بهوية TiviMate، ثم `m3u_plus/m3u8` بهوية VLC، ثم `m3u/ts` بهوية Smarters، ثم الرابط الأصلي الملصوق كما هو إن وُجد. روابط M3U المباشرة تدوّر الهوية عند 403. وإذا فشل الكل، فحص `player_api.php` يفرّق بين بيانات غلط/اشتراك منتهي وبين سيرفر يرفض القائمة رغم صحة البيانات. التشخيص أسفل لوحة الاشتراكات يسجل كل محاولة ونتيجتها — بدون أي قيم أو بيانات دخول.

### v0.4.6 — IPTV server 403 fallback chain

Device diagnostic: data arrived and validated, but the server answered HTTP 403 for the playlist. v0.4.6 tries a fallback chain, stopping at the first successful playlist: `m3u_plus/ts` as TiviMate, then `m3u_plus/m3u8` as VLC, then `m3u/ts` as Smarters, then the original pasted link as-is when present. Direct M3U links rotate identity on 403. If all fail, a `player_api.php` probe distinguishes bad/expired credentials from a server refusing the playlist despite valid data. The subscriptions-panel diagnostic records every attempt and result — never values or credentials.

### v0.4.5 — إضافة اشتراك ذكية من الجوال

إصلاح إضافة IPTV من الجوال: الصق أي صيغة — رابط `get.php` الكامل (يستخرج اسم المستخدم وكلمة المرور منه)، أو سيرفر بدون `http://`، أو رابط `.m3u` في خانة السيرفر — في صفحة الجوال أو نموذج الجهاز. رسائل خطأ محددة تسمّي الحقل الناقص، والقيم المُدخلة تبقى في النموذج عند الخطأ (ما عدا كلمة المرور). دعم إرسال chunked من متصفحات الجوال، وتشخيص آخر إضافة من الجوال أسفل لوحة الاشتراكات (وجود الحقول ونتيجة التحقق والجلب وعدد العناصر — بدون أي قيم). بيانات الاشتراك تبقى على الجهاز فقط.

### v0.4.5 — smart phone subscription setup

Fixes phone IPTV setup: paste any format — a full `get.php` link (username/password extracted), a server without `http://`, or an `.m3u` link in the server box — on the phone page or the TV form. Specific errors name the missing field, entered values survive an error re-render (except the password), chunked POST bodies from phone browsers are handled, and a last-phone-setup diagnostic sits in the subscriptions panel (field presence, validation and fetch result, entry count — never values). Credentials stay on-device only.

### v0.4.4 — حقن مباشر فقط، بدون shell

تشخيص الجهاز (قناة 105، `com.excellence.osd.gulf`): كل محاولات shell انقتلت (exit=137 Killed) والحقن أبلغ نجاحًا بدون ما تتغيّر القناة ولا تظهر رسالة. v0.4.4: حذف shell نهائيًا، حقن InputManager أولًا، وكل المتغيرات تُجرَّب متباعدة ~ثانيتين (مصدر لوحة مفاتيح/DPAD/بدون مصدر، أرقام عادية/numpad، OK/ENTER/بدون تأكيد، deviceId ‎-1/0) لأن إبلاغ النجاح مو دليل تحويل وإعادة إرسال نفس الرقم آمنة. انتظار ثانيتين بعد ظهور تطبيق القنوات، ورسالة طويلة تظهر دايمًا في النهاية فوق تطبيق القنوات. التشخيص يسجل كل متغير.

### v0.4.4 — inject-only tuning, no shell

Device diagnostic (channel 105, `com.excellence.osd.gulf`): every shell attempt was Killed (exit=137) and inject reported success without the channel changing or a toast showing. v0.4.4 removes shell entirely, injects first, and runs all variants spaced ~2s apart (keyboard/DPAD/no source, digits/numpad, OK/ENTER/no-confirm, deviceId -1/0) since a reported success is not proof of tuning and re-sending the same number is harmless. Waits 2s after the DVB app foregrounds; a long toast always shows at the end over the DVB app. Diagnostic records every variant.
### v0.3.2 — تحويل القناة فعليًا (خدمة إمكانية وصول + طبقات احتياطية)

تجربة v0.3.1 على الجهاز: LiveTV/DVBPlay يفتح لكنه يتجاهل رقم القناة ويرجع لآخر قناة. أندرويد ما يعطي تطبيقًا عاديًا أي طريقة رسمية لحقن أزرار ريموت داخل تطبيق ثاني، فنسخة v0.3.2 تجرّب طبقات بالترتيب:

1. **TvView/TvContract الرسمية**: إذا وُجد مدخل تيونر وقناة برقم العرض المطلوب، تُعرض القناة داخل Xconn Search نفسه (رجوع للإغلاق). غالبًا تحتاج صلاحية مميزة لقائمة القنوات، فإذا ما انحلّت تتخطى بهدوء.
2. **خدمة إمكانية وصول** «خدمة تحويل قنوات Xconn Search» (تفعيل مرة وحدة من زر «تفعيل خدمة التحويل» في الواجهة > الإعدادات > إمكانية الوصول، بدون خيارات مطوّر): تلاحظ فتح LiveTV/DVBPlay ثم تحاول كتابة رقم القناة + OK مثل الريموت عبر أمر `input keyevent` أو حقن InputManager — الاثنان يعتمدان على تساهل سوفتوير المصنّع.
3. بدون تفعيل الخدمة: نفس محاولة الأزرار بعد تأخير ثابت.
4. آخر حل: فتح تطبيق القنوات فقط (سلوك v0.3.1).

الخدمة ما تقرأ محتوى الشاشة ولا تجمع بيانات. نجاح الطبقة الثانية على سوفتوير Xconn غير مضمون — تجربة الجهاز تحكم، والحل المضمون يبقى مواصفة ربط رسمية من المصنّع.

### v0.3.2 — actual channel tuning (accessibility service + layered fallbacks)

v0.3.1 device test: LiveTV/DVBPlay opens but ignores the channel number and returns to the last channel. Android gives a normal app no public API to inject remote keys into another app, so v0.3.2 tries layers in order:

1. **Official TvView/TvContract**: if a tuner input and a channel with the requested display number resolve, the channel plays inside Xconn Search (Back closes). Channel listing usually needs a privileged permission, so this silently skips when unresolvable.
2. **Accessibility service** "خدمة تحويل قنوات Xconn Search" (enable once via the in-app «تفعيل خدمة التحويل» button > Settings > Accessibility; no developer options): detects LiveTV/DVBPlay foreground, then tries typing the channel number + OK like a remote via `input keyevent` shell command or InputManager injection — both depend on firmware permissiveness.
3. Service not enabled: same key attempt after a fixed delay.
4. Last resort: launch the DVB app only (v0.3.1 behaviour).

The service does not read screen content or collect data. Layer 2 success on Xconn firmware is not guaranteed — the device test decides; the guaranteed fix remains a manufacturer intent spec.

### v0.3.1 — تحويل قنوات الساتلايت إلى LiveTV / DVBPlay

الضغط على قناة ساتلايت في النتائج يفتح تطبيق DVB على الجهاز ويرسل له رقم القناة. الجهاز فيه اسمان: **LiveTV** و **DVBPlay**، فالتطبيق يبحث عنهما بالاسم (ثم أي تطبيق DVB/Satellite) ويجرّب بالترتيب لين يفتح واحد، ويحفظ اللي نجح للمرة الجاية. قائمة القنوات ما زالت تجريبية؛ التحويل الدقيق على الرقم يعتمد على قبول تطبيق DVB لرقم القناة من تطبيق خارجي — تجربة الجهاز هي الحكم، وإذا فتح بدون تحويل نطلب مواصفة الربط الرسمية من المصنّع.

### v0.3.1 — Satellite tuning via LiveTV / DVBPlay

Tapping a satellite channel opens the device DVB app and passes the channel number. The device shows two names, **LiveTV** and **DVBPlay**, so the app searches by label (then any DVB/Satellite app), tries candidates in ranked order, and remembers the winner. The channel list is still demo data; exact tuning depends on the DVB app accepting a channel number from another app — the on-device test decides, and if it opens without tuning we request the manufacturer's official intent spec.

### v0.2.1 — إصلاح لوحة المفاتيح المزدوجة

خانة البحث تستخدم لوحة المفاتيح العربية المدمجة فقط (`readonly` + `inputmode="none"` تمنع لوحة مفاتيح النظام من الظهور فوقها)، ولوحة المفاتيح الفعلية ما زالت تكتب. حقول الاشتراك (Xtream/M3U) تبقي لوحة مفاتيح النظام لأنها تحتاج إدخال روابط وبيانات، مع تمرير تلقائي يخلي الحقل المركّز ظاهر فوقها (`adjustResize` + `scrollIntoView`). لوحة الاشتراكات صارت طبقة تفتح بزر «اشتراكات IPTV» على التلفزيون، ووضع التلفزيون المضغوط صار يشتغل فعليًا.

### v0.2.1 — double-keyboard fix

The search box uses only the built-in Arabic keyboard (`readonly` + `inputmode="none"` stops the system IME opening on top of it); physical keyboards still type. Subscription fields keep the system keyboard (they need URL/credential entry) with auto-scroll keeping the focused field visible (`adjustResize` + `scrollIntoView`). The subscription panel is now an overlay opened from the "اشتراكات IPTV" button on TV, and the compact TV layout now actually activates.

### v0.3.0 — إضافة الاشتراك من الجوال (نسخ ولصق)

بدل الكتابة بالريموت: من لوحة «اشتراكات IPTV» اضغط «📱 إضافة من الجوال»، وبيطلع على الشاشة رابط `http://<IP-الجهاز>:8282` ورمز PIN من ٤ أرقام. افتح الرابط في متصفح جوالك (نفس الشبكة)، الصق بيانات الاشتراك (Xtream أو M3U) مع رمز PIN، وبتوصل للجهاز وتبدأ الفهرسة مباشرة. أمانًا: الصفحة تشتغل فقط أثناء فتح اللوحة، وتقفل بعد الإرسال الناجح أو ١٠ دقائق أو إغلاق اللوحة/التطبيق، والبيانات ما تطلع برا الشبكة المحلية ولا تُسجَّل.

### v0.3.0 — add subscription from phone (copy & paste)

No more remote typing: in the IPTV subscriptions panel, tap "📱 إضافة من الجوال" and the TV shows `http://<device-ip>:8282` plus a 4-digit PIN. Open it in your phone browser (same network), paste the subscription (Xtream or M3U) with the PIN, and it lands on the device and starts indexing. Security: the page runs only while the panel is open, stops after a successful submit, after 10 minutes, or when the panel/app closes; credentials never leave the LAN and are never logged.

---

## English

**Xconn Search** is a unified search app for **Xconn** and **Aceconn** Android TV satellite receivers: the user types a movie, match, or channel name once, and results from every source appear grouped on one page:

- **Satellite channels** — search channel names and the EPG (now/next); one press tunes to the channel.
- **IPTV subscription** — search the user's own subscription channels, movies, and series, TiviMate-style.
- **XconnTube / YouTube** — video results with quality badges up to 2160p HDR.
- **Streaming platforms** — "search in app" cards (Netflix, Shahid, Disney+, …) that open the platform on the same search, since platforms don't expose their catalogs to third-party apps.

### Current status

Interactive prototype (`index.html`) with demo data: Arabic RTL TV UI, on-screen keyboard (Arabic/English), remote-style arrow-key navigation, and live filtering as you type.

### Hard constraint

Installs as a normal app from the device app store or an APK, **with no developer options and no ADB** — the manufacturer locks developer options on these devices, so everything uses normal app permissions only.

### Roadmap

1. Interactive UI prototype (this repo).
2. Real Android TV app: satellite channel/EPG search from device data, user-added IPTV subscription, XconnTube search, and platform deep-link cards.
3. Distribution through the Xconn/Aceconn device app store, updates from this repo.

---

## Android TV prototype APK / نسخة أندرويد تجريبية

- `android/` — Android TV app source (package `com.xconn.search`, Leanback launcher, WebView shell around the prototype UI). Build with `android/build.sh` (aapt2 + javac + d8 + zipalign + apksigner; needs JDK 17, Android build-tools, `android.jar`, and a signing keystore — paths configurable via env vars in the script).
- Release asset: `XconnSearch-arm.apk` — install via Downloader from the latest release:
  `https://github.com/xcyberxconn-4k/xconn-search/releases/latest/download/XconnSearch-arm.apk`
- Prototype with demo data. Installs normally, **no developer options / ADB required**.
- نموذج أولي ببيانات تجريبية، يثبّت تثبيت عادي من Downloader، **بدون خيارات مطوّر**.

---

## v0.2.0 — اشتراك IPTV حقيقي / Real IPTV subscription

- **بالعربي:** من نسخة v0.2.0 يقدر العميل يضيف اشتراكه داخل التطبيق: **Xtream Codes** (رابط السيرفر + اسم المستخدم + كلمة المرور) أو **رابط M3U**. التطبيق يحمّل القائمة ويفهرس القنوات والأفلام والمسلسلات (لين 20,000 عنصر)، والبحث الموحّد يشملها، والتشغيل يفتح في مشغّل الجهاز. **الخصوصية:** بيانات الاشتراك تُحفظ داخل الجهاز فقط (localStorage) ولا تُرسل لأي خادم آخر، ولا توجد أي بيانات اشتراك داخل الكود أو المستودع. باقي المصادر (ساتلايت/XconnTube/منصات) ما زالت بيانات تجريبية في هالنموذج، والمنصات المعروضة: Netflix، Shahid، StarzPlay، TOD، Apple TV، Hulu وغيرها.
- **English:** From v0.2.0 the user can add their own subscription inside the app: **Xtream Codes** (server URL + username + password) or an **M3U playlist URL**. The app downloads and indexes channels/movies/series (up to 20,000 entries), unified search covers them, and playback opens in the device player. **Privacy:** subscription credentials are stored only on the device (localStorage), never sent anywhere else, and no credentials exist in the code or repo. Other sources (satellite/XconnTube/platforms) are still demo data in this prototype; platforms shown include Netflix, Shahid, StarzPlay, TOD, Apple TV, and Hulu.

---

## v0.4.0 — التحديث من داخل التطبيق / In-app updater

- **بالعربي:** من نسخة v0.4.0 التطبيق يفحص التحديثات بنفسه من مستودع حسن على GitHub (`xcyberxconn-4k/xconn-search`) عند كل تشغيل، وزر **التحديثات** في الواجهة للفحص اليدوي. إذا فيه إصدار أحدث تطلع لوحة فيها الإصدار الحالي والجديد وملاحظات الإصدار وزر **حدّث الآن** مع شريط تقدّم التنزيل، وبعدها يفتح مثبّت أندرويد. رابط التنزيل مقفل على إصدارات هالمستودع فقط. أول مرة قد يطلب الجهاز السماح بتثبيت التطبيقات من Xconn Search (إعداد عادي مرة وحدة، بدون خيارات مطوّر). نسخة v0.4.0 نفسها تُثبّت من Downloader، والتحديثات اللي بعدها من داخل التطبيق.
- **English:** From v0.4.0 the app checks Hassan's GitHub repo (`xcyberxconn-4k/xconn-search`) for updates on each launch, with a manual **التحديثات** (Updates) button in the header. When a newer release exists, a panel shows current/latest versions, release notes, and an **Update now** button with download progress, then opens the Android installer. The download URL is hard-locked to this repo's releases. The device may ask once to allow installs from Xconn Search (a normal setting, no developer options). v0.4.0 itself is installed via Downloader; later updates happen in-app.

---

## v0.4.1 — إصلاح ترويسة التلفزيون / TV header fix

- **بالعربي:** زر **تفعيل خدمة التحويل** كان ممكن يختفي برا الشاشة على التلفزيون بسبب ازدحام الترويسة. في v0.4.1 الترويسة صارت صفين مضغوطين: الشعار والساعة فوق، وتحتَها أزرار **التحديثات** و**تفعيل خدمة التحويل** و**اشتراكات IPTV** بعرض متساوٍ ودايمًا ظاهرة وقابلة للوصول بالريموت. التحديث من داخل التطبيق من v0.4.0 أو من Downloader.
- **English:** The **Enable tune service** button could overflow off-screen on TV due to header crowding. In v0.4.1 the TV header is a compact two rows: brand + clock on top, then **Updates**, **Enable tune service**, and **IPTV subscriptions** buttons at equal width, always visible and D-pad reachable. Update in-app from v0.4.0 or via Downloader.

## v0.4.2 — فتح حقيقي ليوتيوب والمنصات / Real YouTube & platform open actions

- **بالعربي:** الضغط على نتيجة XconnTube صار يفتح البحث فعليًا داخل XconnTube (أو يوتيوب/المتصفح إذا ما كان مثبّت)، وبطاقات المنصات (Netflix وShahid وStarzPlay وTOD وApple TV وHulu وDisney+ وPrime Video وOSN+) تفتح صفحة بحث المنصة بنفس كلمة البحث، فيعترضها تطبيق المنصة إذا كان مثبّتًا. وإذا بحثت عن كلمة تطلع بطاقة «ابحث عنها في XconnTube» حتى لو ما فيه نتائج تجريبية مطابقة. قائمة النتائج نفسها لا زالت تجريبية، لكن فعل الفتح حقيقي. التحديث من داخل التطبيق أو Downloader، بدون خيارات مطوّر.
- **English:** Tapping an XconnTube result now actually opens the search inside XconnTube (falling back to YouTube/browser), and platform cards (Netflix, Shahid, StarzPlay, TOD, Apple TV, Hulu, Disney+, Prime Video, OSN+) open each platform's search page with the same query, intercepted by the platform app when installed. Searching a word also shows a "search it in XconnTube" card even with no matching demo results. The result list is still demo data, but the open action is real. Update in-app or via Downloader, no developer options.

## v0.5.0 — تنبيه مباريات فريقك + ريموت سلس / Match alerts + smooth remote

- **بالعربي:** زر **⚽ فريقي** في الترويسة: اختر فريقك المفضل (الهلال، النصر، الاتحاد، الأهلي، الشباب، الاتفاق، القادسية، التعاون، وفرق عالمية، أو اكتب فريقك). بطاقة مباراته الجاية تظهر بأناقة في الرئيسية: الفريقان والبطولة والوقت بتوقيت السعودية وعدّاد عربي، والقناة الناقلة **من اشتراك IPTV حقك أنت** (مطابقة قنوات رياضية مثل SSC وbeIN وثمانية + دليل مزودك الإلكتروني عبر `get_short_epg` قبل المباراة) — ضغطة وتشتغل، وكل شيء داخل تطبيق واحد. تنبيه أنيق صغير إذا المباراة خلال ١٥ دقيقة أو جارية. مواعيد المباريات من TheSportsDB وتُحفظ محليًا للعمل بدون إنترنت. **الريموت:** تنقّل D-pad منطقي في كل مكان (الترويسة، البحث، اللوحات، اختيار الفريق) مع إطار تركيز واضح دايمًا، حصر التنقّل داخل اللوحة المفتوحة، تمرير تلقائي للعنصر المركّز، وزر الرجوع يقفل اللوحات بدل الخروج من التطبيق — بدون وضع فأرة. بدون خيارات مطوّر.
- **English:** **⚽ فريقي (My team)** header button: pick a favorite team (Saudi + international, or custom). An elegant next-match card appears on the home screen with teams, competition, Saudi kickoff time, Arabic countdown, and the broadcasting channel **from your own IPTV subscription** (sports-channel matching such as SSC/beIN/Thmanyah plus your provider's EPG via `get_short_epg` near kickoff) — tap to play, all in one app. A slim banner appears within 15 minutes of kickoff or while live. Fixtures from TheSportsDB, cached locally for offline use. **Remote:** logical D-pad navigation everywhere (header, search, panels, team picker), always-visible focus ring, modal focus trap inside open panels, scroll-into-view on focus, and Back closes panels instead of exiting — no mouse mode needed. No developer options.


## v0.6.1 — إصلاح مباريات اليوم + بحث الفرق + إزالة خدمة التحويل / Today-matches fix + team search + tune service removed

- **بالعربي:** إصلاح تداخل أسماء الفرق العربية والإنجليزية في مباريات اليوم وبطاقات المباريات (عزل اتجاه النص، الاسم الأساسي فقط)، وبطاقات مباريات اليوم صارت مضغوطة وأنيقة بدل الكبيرة الفاضية. الفريق غير الموجود في القائمة: اكتب اسمه بالعربي أو الإنجليزي واضغط **بحث وإضافة** — التطبيق يبحث في قاعدة بيانات TheSportsDB ويعرض النتائج لتختار فريقك بالريموت، ويُضاف باسمه ورقمه الصحيحين. وأزلنا **خدمة التحويل** وزرها نهائيًا (السوفتوير يتجاهل كتابة الرقم والمصنع لن يفتح ربطًا رسميًا): الضغط على قناة ساتلايت يفتح تطبيق القنوات LiveTV/DVBPlay فقط مع تنبيه صادق لاختيار الرقم بالريموت هناك، والترويسة صارت أنظف. قنوات الساتلايت باقية في نتائج البحث برقميها: رقمها في قائمة قمرها (مثل النيلسات) ورقمها في قائمة كل الأقمار — البنية جاهزة لاستيراد ملف قنوات حقيقي لاحقًا. حدّث من داخل التطبيق أو Downloader. بدون خيارات مطوّر.
- **English:** Fixed Arabic/English team-name overlap in today's matches and match cards (bidi isolation, primary name only) and made today-match cards compact instead of huge and empty. Team not in the list? Type its name in Arabic or English and press **بحث وإضافة (Search & add)** — the app searches TheSportsDB, shows results to pick with the remote, and adds the team with its correct name and ID. The **tune service** and its button are removed entirely (firmware ignores synthetic channel keys and the manufacturer won't open an official interface): tapping a satellite channel now only opens LiveTV/DVBPlay with an honest prompt to pick the number there, and the header is cleaner. Satellite channels stay in search results with both numbers: their number in their satellite's list (e.g. Nilesat) and in the all-satellites list — structure ready for a real channel-file import later. Update in-app or via Downloader. No developer options.

## v0.6.0 — مباريات اليوم / Today's matches

- **بالعربي:** زر **📅 مباريات اليوم** في الترويسة: جدول مباريات اليوم بتوقيت السعودية من TheSportsDB، مفلتر على الدوريات اللي نتابعها (السعودي، الإنجليزي، الإسباني، الإيطالي، الألماني، الفرنسي، أبطال أوروبا، أبطال آسيا)، وفرقك المفضلة تظهر أولًا بعلامة ⭐. كل مباراة فيها الفريقان بالعربي والبطولة والوقت والعدّاد، والقناة الناقلة مطابقة بالكلمات المفتاحية (اسم الفريق مثل الهلال + البطولة + SSC/beIN/ثمانية/الكاس) **من اشتراك IPTV حقك أنت** — اضغط عليها وتنتقل للقناة وتشتغل. تردد الساتلايت يظهر للقنوات المعروفة فقط ومكتوب عليه «تقريبي». الجدول يُحفظ محليًا لليوم نفسه، والتنقّل كامل بالريموت وزر الرجوع يقفل اللوحة. حدّث من داخل التطبيق أو Downloader. بدون خيارات مطوّر.
- **English:** **📅 مباريات اليوم (Today's matches)** header button: today's fixtures in Saudi time from TheSportsDB, filtered to the leagues we follow (Saudi, Premier League, La Liga, Serie A, Bundesliga, Ligue 1, Champions League, AFC Champions League), with your favorite teams first (⭐). Each match shows Arabic team names, competition, kickoff and countdown, and the broadcasting channel keyword-matched (team names like الهلال + competition + SSC/beIN/Thmanyah/Alkass) **from your own IPTV subscription** — tap it to jump to the channel and play. Satellite frequency is shown only for well-known channels and labeled approximate. The schedule is cached locally for the day, fully remote-navigable, and Back closes the panel. Update in-app or via Downloader. No developer options.

## v0.5.5 — كيبورد الخانات بزر OK / Form keyboard only on OK

- **بالعربي:** الوقوف على خانة (اسم الاشتراك، رابط السيرفر، اسم المستخدم، كلمة المرور، رابط M3U، فريق مخصص) ما عاد يطلّع الكيبورد من نفسه. الخانات مقفولة للتحرير (readonly) والتنقّل بينها بالأسهم، وإذا ضغطت OK على الخانة يظهر الكيبورد للكتابة، وزر Next في الكيبورد ينقلك للخانة اللي بعدها والكيبورد باقي، وDone أو الرجوع يخفي الكيبورد ويرجع الخانة مقفولة والتركيز عليها — بدون ضغط Exit كل مرة. حدّث من داخل التطبيق أو Downloader. بدون خيارات مطوّر.
- **English:** Focusing a form field (subscription name, server, username, password, M3U link, custom team) no longer pops the keyboard by itself. Fields are readonly and D-pad navigable; pressing OK on a field shows the keyboard for typing, the IME Next key moves to the next field keeping the keyboard open, and Done/Back hides it, restores readonly, and keeps focus on the field — no repeated Exit presses. Update in-app or via Downloader. No developer options.

## v0.5.4 — التشخيص مخفي خلف زر / Diagnostics hidden behind a button

- **بالعربي:** نصوص التشخيص (آخر إضافة من الجوال وآخر تحويل قناة) ما عاد تظهر في لوحة الاشتراكات من نفسها وتشوّه الشاشة. صارت مخفية خلف زر صغير **«التشخيص»** أسفل اللوحة: ما تظهر إلا إذا وقفت على الزر بالريموت وضغطت OK، وضغطة ثانية تخفيها، وكل ما فتحت اللوحة ترجع مخفية. جمع بيانات التشخيص نفسه ما تغيّر. حدّث من داخل التطبيق أو Downloader. بدون خيارات مطوّر.
- **English:** Diagnostic text (last phone setup and last channel tune) no longer shows by itself in the subscriptions panel and clutters the screen. It is hidden behind a small **«التشخيص» (Diagnostics)** button at the bottom of the panel: it only appears when you focus the button with the remote and press OK, a second press hides it, and reopening the panel hides it again. Diagnostic data collection is unchanged. Update in-app or via Downloader. No developer options.

## v0.5.3 — إصلاح لاق الريموت / Remote lag fix

- **بالعربي:** الريموت صار يستجيب فورًا بدون لاق: مواقع العناصر تُحسب مرة وتُخزّن مؤقتًا بدل إعادة حسابها مع كل ضغطة، التمرير فوري بدون أنيميشن يتراكم مع الضغط السريع، مهلة منع التكرار قلّت من 180 إلى 60 مللي ثانية حتى ما تنأكل الضغطات السريعة، ونتائج الاشتراك المعروضة محدودة بـ ٦٠ بطاقة (مع إظهار العدد الكلي) حتى ما تثقل الشاشة. حدّث من داخل التطبيق أو Downloader. بدون خيارات مطوّر.
- **English:** Remote responds instantly with no lag: focusable element geometry is cached instead of recomputed on every press, scrolling is instant with no animation queue building up under rapid presses, the dedupe window dropped from 180ms to 60ms so fast presses are not eaten, and rendered subscription results are capped at 60 cards (total count still shown) to keep the screen light. Update in-app or via Downloader. No developer options.

## v0.5.2 — دوريات كاملة + ريموت أصلي / League-complete picker + native remote

اختيار الفرق صار بالدوريات جاهزًا: السعودي، الإنجليزي، الإسباني، الإيطالي، الألماني، الفرنسي، أبطال أوروبا، وأبطال آسيا (الهلال والنصر والاتحاد والأهلي والعين والسد والدحيل وبيرسبوليس والاستقلال وأوراوا وغيرها) — اختيار متعدد عبر الدوريات + فريق مخصص.

والريموت إصلاح جذري: التطبيق يعترض أزرار الأسهم وOK أصليًا (`dispatchKeyEvent`) ويمررها لتنقّل التركيز المكاني في الصفحة (`window.__xconnKey`)، فتوصل الأزرار دائمًا حتى لو الـ WebView ما عنده تركيز أندرويد — مثل تطبيقات التلفزيون (Netflix وأشباهها): الأسهم تنقّل التركيز عنصرًا عنصرًا بشكل ظاهر، وOK يفعّل، والرجوع يرجع، بدون وضع فأرة أبدًا. أثناء الكتابة في حقل نصي حقيقي تمر الأزرار للوحة مفاتيح النظام. أزرار القنوات +/- تنقّل التركيز، وأزرار الوسائط والصوت تمر كما هي.

Team picker is now league-complete and ready-made: Saudi, Premier League, La Liga, Serie A, Bundesliga, Ligue 1, Champions League, and AFC Champions League (Al-Hilal, Al-Nassr, Al-Ittihad, Al-Ahli, Al Ain, Al Sadd, Al Duhail, Persepolis, Esteghlal, Urawa, …) — multi-select across leagues plus custom teams.

Remote root-cause fix: the app intercepts DPAD/OK natively (`dispatchKeyEvent`) and hands them to the page's spatial focus navigation (`window.__xconnKey`), so keys always arrive even when the WebView lacks Android focus — TV-app standard like Netflix: arrows move visible focus element to element, OK activates, Back goes back, no mouse mode ever. While editing a real text field, keys pass to the system keyboard. Channel +/- move focus; media/volume keys pass through.

## v0.5.1 — فرق مفضلة متعددة حسب الدوري + ريموت أكمل / Multi-team favorites by league + fuller remote

- **بالعربي:** زر **⚽ فرقي**: اختر أكثر من فريق، مرتبة حسب الدوري (السعودي، الإنجليزي، الإسباني، أبطال أوروبا/عالمي) — مثلًا النصر وآرسنال وريال مدريد مع بعض — واضغط مرة ثانية للإلغاء، أو أضف فريقك بنفسك. بطاقات مباريات فرقك الجاية تظهر في الرئيسية مرتبة بالأقرب (حتى ٤ بطاقات) مع القناة الناقلة من اشتراكك، والتنبيه الأنيق لأقرب مباراة. اختيارك القديم لفريق واحد ينتقل تلقائيًا. **الريموت أكمل:** إعادة رسم النتائج ما عاد تضيّع مكان التركيز، الأسهم يمين/يسار تطلع من خانة البحث للأزرار اللي جنبها بدل الحبس، Enter في خانة البحث ينقلك للوحة المفاتيح/النتائج، والتنقّل يفضّل الصفوف والأعمدة المتحاذية — كل العناصر قابلة للوصول بالريموت بدون وضع فأرة. بدون خيارات مطوّر.
- **English:** **⚽ فرقي (My teams)**: pick multiple favorite teams grouped by league (Saudi, Premier League, La Liga, Champions League/world) — e.g. Al-Nassr, Arsenal and Real Madrid together — tap again to remove, or add a custom team. Their next-match cards appear on the home screen sorted by kickoff (up to 4) with the broadcasting channel from your own subscription, and the slim banner fires for the soonest match. A previous single-team pick migrates automatically. **Fuller remote:** re-rendering results no longer loses focus, Left/Right escape the search box to neighbouring buttons instead of trapping, Enter in the search box jumps to the keyboard/results, and navigation prefers aligned rows/columns — everything D-pad reachable, no mouse mode. No developer options.
