package com.example.util

import androidx.compose.runtime.compositionLocalOf

data class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val flag: String,
    val isRtl: Boolean = false,
)

data class AppStrings(
    // Bottom nav
    val navRooms: String = "Rooms",
    val navGames: String = "Games",
    val navInbox: String = "Inbox",
    val navMe: String = "Me",
    // Rooms
    val myBoards: String = "My Boards",
    val popular: String = "Popular",
    val searchBoards: String = "Search boards",
    // Games
    val starGames: String = "STAR Games",
    val gamesSubtitle: String = "20s auto-spin • Virtual coins",
    // Inbox
    val inboxTitle: String = "Inbox",
    val unreadLabel: String = "unread",
    // Profile
    val friend: String = "Friend",
    val following: String = "Following",
    val followers: String = "Followers",
    val visitors: String = "Visitors",
    val svip: String = "SVIP",
    val wallet: String = "Wallet",
    val coin: String = "Coin",
    val diamond: String = "Diamond",
    val dollar: String = "Dollar",
    val cash: String = "Cash",
    val invite: String = "Invite",
    val free: String = "Free",
    val cpSpace: String = "CP Space",
    val store: String = "Store",
    val dress: String = "Dress",
    val bag: String = "Bag",
    val medal: String = "Medal",
    val level: String = "Level",
    val cdKey: String = "CD-KEY",
    val countryRegion: String = "Country / Region",
    val language: String = "Language",
    val settings: String = "Settings",
    val customerService: String = "Customer service",
    val helpFeedback: String = "Help & Feedback",
    val signOut: String = "Sign out",
    // Wallet
    val balance: String = "balance:",
    val rechargeRecords: String = "Recharge\nrecords",
    val rechargeMethods: String = "Recharge methods",
    val diamondRecord: String = "Diamond Record",
    val salaryAccount: String = "Salary Account",
    val salaryRecords: String = "Salary\nRecords",
    // Settings page (matching screenshot)
    val settingTitle: String = "Setting",
    val messageNotification: String = "Message notification",
    val bindAccount: String = "Bind account",
    val languageSettings: String = "Language settings",
    val aboutStarParty: String = "About STAR Party",
    val feedback: String = "Feedback",
    val blacklist: String = "Blacklist",
    val privacyStatement: String = "Privacy statement",
    // Sub-pages & common
    val searchLanguage: String = "Search language or country...",
    val pushNotifications: String = "Message & push notifications",
    val soundEffects: String = "Sound effects",
    val vibration: String = "Vibration feedback",
    val roomChatAlerts: String = "Room chat alerts",
    val giftSalaryAlerts: String = "Gift & salary alerts",
    val boundStatus: String = "Bound",
    val save: String = "Save",
    val cancel: String = "Cancel",
    val submit: String = "Submit",
    val blockUser: String = "Block User",
    val unblock: String = "Unblock",
    val noBlockedUsers: String = "Your blacklist is empty.",
    val signOutConfirmTitle: String = "Sign out of STAR Party?",
    val signOutConfirmBody: String = "You can sign back in anytime with your Google account.",
)

object AppLocalizer {
    val supportedLanguages: List<AppLanguage> = listOf(
        AppLanguage("en", "English", "English (Global)", "🇺🇸"),
        AppLanguage("bn", "বাংলা", "Bengali (Bangladesh / India)", "🇧🇩"),
        AppLanguage("hi", "हिन्दी", "Hindi (India)", "🇮🇳"),
        AppLanguage("ur", "اردو", "Urdu (Pakistan)", "🇵🇰", isRtl = true),
        AppLanguage("ar", "العربية", "Arabic (Middle East)", "🇸🇦", isRtl = true),
        AppLanguage("id", "Bahasa Indonesia", "Indonesian (Indonesia)", "🇮🇩"),
        AppLanguage("ms", "Bahasa Melayu", "Malay (Malaysia)", "🇲🇾"),
        AppLanguage("tr", "Türkçe", "Turkish (Turkey)", "🇹🇷"),
        AppLanguage("es", "Español", "Spanish (Spain / LatAm)", "🇪🇸"),
        AppLanguage("fr", "Français", "French (France)", "🇫🇷"),
        AppLanguage("de", "Deutsch", "German (Germany)", "🇩🇪"),
        AppLanguage("it", "Italiano", "Italian (Italy)", "🇮🇹"),
        AppLanguage("pt", "Português", "Portuguese (Brazil / PT)", "🇧🇷"),
        AppLanguage("ru", "Русский", "Russian (Russia)", "🇷🇺"),
        AppLanguage("zh", "中文 (简体)", "Chinese (Simplified)", "🇨🇳"),
        AppLanguage("ja", "日本語", "Japanese (Japan)", "🇯🇵"),
        AppLanguage("ko", "한국어", "Korean (South Korea)", "🇰🇷"),
        AppLanguage("th", "ไทย", "Thai (Thailand)", "🇹🇭"),
        AppLanguage("vi", "Tiếng Việt", "Vietnamese (Vietnam)", "🇻🇳"),
        AppLanguage("fil", "Filipino", "Filipino (Philippines)", "🇵🇭"),
        AppLanguage("fa", "فارسی", "Persian (Iran)", "🇮🇷", isRtl = true),
        AppLanguage("ne", "नेपाली", "Nepali (Nepal)", "🇳🇵"),
        AppLanguage("si", "සිංහල", "Sinhala (Sri Lanka)", "🇱🇰"),
        AppLanguage("sw", "Kiswahili", "Swahili (Kenya / Africa)", "🇰🇪"),
        AppLanguage("pl", "Polski", "Polish (Poland)", "🇵🇱"),
        AppLanguage("nl", "Nederlands", "Dutch (Netherlands)", "🇳🇱"),
    )

    fun findLanguage(codeOrName: String): AppLanguage {
        return supportedLanguages.firstOrNull {
            it.code.equals(codeOrName, ignoreCase = true) ||
                it.nativeName.equals(codeOrName, ignoreCase = true) ||
                it.englishName.contains(codeOrName, ignoreCase = true)
        } ?: supportedLanguages.first()
    }

    fun stringsFor(code: String): AppStrings = when (code.lowercase()) {
        "bn" -> AppStrings(
            navRooms = "রুম", navGames = "গেমস", navInbox = "ইনবক্স", navMe = "আমি",
            myBoards = "আমার বোর্ড", popular = "জনপ্রিয়", searchBoards = "বোর্ড খুঁজুন",
            starGames = "STAR গেমস", gamesSubtitle = "২০ সেকেন্ড অটো-স্পিন • ভার্চুয়াল কয়েন",
            inboxTitle = "ইনবক্স", unreadLabel = "অপঠিত",
            friend = "বন্ধু", following = "ফলোয়িং", followers = "ফলোয়ার", visitors = "ভিজিটর",
            svip = "SVIP", wallet = "ওয়ালেট", coin = "কয়েন", diamond = "ডায়মন্ড", dollar = "ডলার", cash = "ক্যাশ",
            invite = "ইনভাইট", free = "ফ্রি", cpSpace = "CP স্পেস", store = "স্টোর", dress = "ড্রেস",
            bag = "ব্যাগ", medal = "মেডেল", level = "লেভেল", cdKey = "CD-KEY",
            countryRegion = "দেশ / অঞ্চল", language = "ভাষা", settings = "সেটিংস",
            customerService = "কাস্টমার সার্ভিস", helpFeedback = "সাহায্য ও মতামত", signOut = "সাইন আউট",
            balance = "ব্যালেন্স:", rechargeRecords = "রিচার্জ\nরেকর্ড", rechargeMethods = "রিচার্জ পদ্ধতি",
            diamondRecord = "ডায়মন্ড রেকর্ড", salaryAccount = "স্যালারি অ্যাকাউন্ট", salaryRecords = "স্যালারি\nরেকর্ড",
            settingTitle = "সেটিং", messageNotification = "মেসেজ নোটিফিকেশন",
            bindAccount = "বাইন্ড অ্যাকাউন্ট", languageSettings = "ভাষা সেটিংস",
            aboutStarParty = "STAR Party সম্পর্কে", feedback = "ফিডব্যাক",
            blacklist = "ব্ল্যাকলিস্ট", privacyStatement = "প্রাইভেসি স্টেটমেন্ট",
            searchLanguage = "ভাষা বা দেশ খুঁজুন...",
            pushNotifications = "মেসেজ ও পুশ নোটিফিকেশন", soundEffects = "সাউন্ড ইফেক্ট",
            vibration = "ভাইব্রেশন", roomChatAlerts = "রুম চ্যাট অ্যালার্ট",
            giftSalaryAlerts = "গিফট ও স্যালারি অ্যালার্ট", boundStatus = "যুক্ত আছে",
            save = "সেভ করুন", cancel = "বাতিল", submit = "জমা দিন",
            blockUser = "ইউজার ব্লক করুন", unblock = "আনব্লক",
            noBlockedUsers = "আপনার ব্ল্যাকলিস্ট খালি আছে।",
            signOutConfirmTitle = "STAR Party থেকে সাইন আউট করবেন?",
            signOutConfirmBody = "যেকোনো সময় আপনার Google অ্যাকাউন্ট দিয়ে আবার লগইন করতে পারবেন।",
        )
        "hi" -> AppStrings(
            navRooms = "रूम्स", navGames = "गेम्स", navInbox = "इनबॉक्स", navMe = "प्रोफ़ाइल",
            myBoards = "मेरे बोर्ड", popular = "लोकप्रिय", searchBoards = "बोर्ड खोजें",
            starGames = "STAR गेम्स", gamesSubtitle = "20s ऑटो-स्पिन • वर्चुअल कॉइन्स",
            inboxTitle = "इनबॉक्स", unreadLabel = "अपठित",
            friend = "दोस्त", following = "फॉलोइंग", followers = "फॉलोअर्स", visitors = "विज़िटर्स",
            svip = "SVIP", wallet = "वॉलेट", coin = "कॉइन", diamond = "डायमंड", dollar = "डॉलर", cash = "कैश",
            invite = "आमंत्रित करें", free = "फ्री", cpSpace = "CP स्पेस", store = "स्टोर", dress = "ड्रेस",
            bag = "बैग", medal = "मेडल", level = "लेवल", cdKey = "CD-KEY",
            countryRegion = "देश / क्षेत्र", language = "भाषा", settings = "सेटिंग्स",
            customerService = "कस्टमर सर्विस", helpFeedback = "मदद और फीडबैक", signOut = "साइन आउट",
            balance = "बैलेंस:", rechargeRecords = "रिचार्ज\nरिकॉर्ड", rechargeMethods = "रिचार्ज तरीके",
            diamondRecord = "डायमंड रिकॉर्ड", salaryAccount = "सैलरी अकाउंट", salaryRecords = "सैलरी\nरिकॉर्ड",
            settingTitle = "सेटिंग", messageNotification = "मैसेज नोटिफिकेशन",
            bindAccount = "अकाउंट जोड़ें", languageSettings = "भाषा सेटिंग्स",
            aboutStarParty = "STAR Party के बारे में", feedback = "फीडबैक",
            blacklist = "ब्लैकलिस्ट", privacyStatement = "प्राइवेसी स्टेटमेंट",
            searchLanguage = "भाषा या देश खोजें...",
            pushNotifications = "मैसेज और पुश नोटिफिकेशन", soundEffects = "साउंड इफेक्ट",
            vibration = "वाइब्रेशन", roomChatAlerts = "रूम चैट अलर्ट",
            giftSalaryAlerts = "गिफ्ट और सैलरी अलर्ट", boundStatus = "लिंक है",
            save = "सेव करें", cancel = "रद्द करें", submit = "सबमिट",
            blockUser = "यूज़र ब्लॉक करें", unblock = "अनब्लॉक",
            noBlockedUsers = "आपकी ब्लैकलिस्ट खाली है।",
            signOutConfirmTitle = "STAR Party से साइन आउट करें?",
            signOutConfirmBody = "आप किसी भी समय Google अकाउंट से वापस साइन इन कर सकते हैं।",
        )
        "ur" -> AppStrings(
            navRooms = "رومز", navGames = "گیمز", navInbox = "ان باکس", navMe = "میں",
            myBoards = "میرے بورڈ", popular = "مقبول", searchBoards = "بورڈ تلاش کریں",
            starGames = "STAR گیمز", gamesSubtitle = "20s آٹو سپن • ورچوئل کوائنز",
            inboxTitle = "ان باکس", unreadLabel = "نہیں پڑھے",
            friend = "دوست", following = "فالوونگ", followers = "فالورز", visitors = "وزیٹرز",
            wallet = "والٹ", coin = "کوائن", diamond = "ڈائمنڈ", dollar = "ڈالر", cash = "کیش",
            invite = "دعوت دیں", free = "مفت", store = "اسٹور", dress = "ڈریس", bag = "بیگ",
            medal = "میڈل", level = "لیول", countryRegion = "ملک / علاقہ", language = "زبان",
            settings = "سیٹنگز", customerService = "کسٹمر سروس", helpFeedback = "مدد اور رائے", signOut = "سائن آؤٹ",
            settingTitle = "سیٹنگ", messageNotification = "میسج نوٹیفکیشن",
            bindAccount = "اکاؤنٹ لنک کریں", languageSettings = "زبان کی سیٹنگز",
            aboutStarParty = "STAR Party کے بارے میں", feedback = "فیڈ بیک",
            blacklist = "بلیک لسٹ", privacyStatement = "پرائیویسی اسٹیٹمنٹ",
            searchLanguage = "زبان یا ملک تلاش کریں...", save = "محفوظ کریں", cancel = "منسوخ", submit = "جمع کریں",
            unblock = "ان بلاک", blockUser = "بلاک کریں", noBlockedUsers = "بلیک لسٹ خالی ہے۔",
        )
        "ar" -> AppStrings(
            navRooms = "الغرف", navGames = "الألعاب", navInbox = "الرسائل", navMe = "حسابي",
            myBoards = "لوحاتي", popular = "الأكثر شهرة", searchBoards = "ابحث عن غرفة",
            starGames = "ألعاب STAR", gamesSubtitle = "دوران تلقائي 20ث • عملات افتراضية",
            inboxTitle = "الرسائل", unreadLabel = "غير مقروء",
            friend = "أصدقاء", following = "أتابع", followers = "متابعون", visitors = "الزوار",
            wallet = "المحفظة", coin = "عملة", diamond = "ماس", dollar = "دولار", cash = "نقد",
            invite = "دعوة", free = "مجاني", store = "المتجر", dress = "المظهر", bag = "الحقيبة",
            medal = "ميدالية", level = "المستوى", countryRegion = "البلد / المنطقة", language = "اللغة",
            settings = "الإعدادات", customerService = "خدمة العملاء", helpFeedback = "المساعدة", signOut = "تسجيل الخروج",
            balance = "الرصيد:", rechargeRecords = "سجل\nالشحن", rechargeMethods = "طرق الشحن",
            diamondRecord = "سجل الماس", salaryAccount = "حساب الراتب", salaryRecords = "سجل\nالراتب",
            settingTitle = "الإعدادات", messageNotification = "إشعارات الرسائل",
            bindAccount = "ربط الحساب", languageSettings = "إعدادات اللغة",
            aboutStarParty = "حول STAR Party", feedback = "ملاحظات",
            blacklist = "القائمة السوداء", privacyStatement = "بيان الخصوصية",
            searchLanguage = "ابحث عن لغة أو بلد...", save = "حفظ", cancel = "إلغاء", submit = "إرسال",
            unblock = "إلغاء الحظر", blockUser = "حظر مستخدم", noBlockedUsers = "القائمة السوداء فارغة.",
        )
        "es" -> AppStrings(
            navRooms = "Salas", navGames = "Juegos", navInbox = "Bandeja", navMe = "Yo",
            myBoards = "Mis Salas", popular = "Popular", searchBoards = "Buscar salas",
            starGames = "Juegos STAR", inboxTitle = "Mensajes", unreadLabel = "sin leer",
            friend = "Amigos", following = "Siguiendo", followers = "Seguidores", visitors = "Visitas",
            wallet = "Cartera", coin = "Moneda", diamond = "Diamante", dollar = "Dólar", cash = "Efectivo",
            invite = "Invitar", free = "Gratis", store = "Tienda", dress = "Estilo", bag = "Bolsa",
            medal = "Medalla", level = "Nivel", countryRegion = "País / Región", language = "Idioma",
            settings = "Ajustes", customerService = "Soporte", helpFeedback = "Ayuda", signOut = "Cerrar sesión",
            settingTitle = "Ajustes", messageNotification = "Notificaciones",
            bindAccount = "Vincular cuenta", languageSettings = "Idioma",
            aboutStarParty = "Acerca de STAR Party", feedback = "Comentarios",
            blacklist = "Lista negra", privacyStatement = "Privacidad",
            searchLanguage = "Buscar idioma...", save = "Guardar", cancel = "Cancelar", submit = "Enviar",
            unblock = "Desbloquear", blockUser = "Bloquear", noBlockedUsers = "Lista negra vacía.",
        )
        "fr" -> AppStrings(
            navRooms = "Salons", navGames = "Jeux", navInbox = "Messages", navMe = "Moi",
            myBoards = "Mes Salons", popular = "Populaire", searchBoards = "Rechercher",
            starGames = "Jeux STAR", inboxTitle = "Messages", unreadLabel = "non lus",
            friend = "Amis", following = "Abonnements", followers = "Abonnés", visitors = "Visiteurs",
            wallet = "Portefeuille", coin = "Pièce", diamond = "Diamant", dollar = "Dollar", cash = "Cash",
            invite = "Inviter", free = "Gratuit", store = "Boutique", dress = "Tenue", bag = "Sac",
            medal = "Médaille", level = "Niveau", countryRegion = "Pays / Région", language = "Langue",
            settings = "Paramètres", customerService = "Support", helpFeedback = "Aide", signOut = "Déconnexion",
            settingTitle = "Paramètres", messageNotification = "Notifications",
            bindAccount = "Lier le compte", languageSettings = "Langue",
            aboutStarParty = "À propos de STAR Party", feedback = "Avis",
            blacklist = "Liste noire", privacyStatement = "Confidentialité",
            searchLanguage = "Rechercher une langue...", save = "Enregistrer", cancel = "Annuler", submit = "Envoyer",
            unblock = "Débloquer", blockUser = "Bloquer", noBlockedUsers = "Liste noire vide.",
        )
        "id" -> AppStrings(
            navRooms = "Ruang", navGames = "Game", navInbox = "Pesan", navMe = "Saya",
            myBoards = "Ruang Saya", popular = "Populer", searchBoards = "Cari ruang",
            starGames = "Game STAR", inboxTitle = "Pesan", unreadLabel = "belum dibaca",
            friend = "Teman", following = "Mengikuti", followers = "Pengikut", visitors = "Pengunjung",
            wallet = "Dompet", coin = "Koin", diamond = "Berlian", dollar = "Dolar", cash = "Tunai",
            invite = "Undang", free = "Gratis", store = "Toko", dress = "Kostum", bag = "Tas",
            medal = "Medali", level = "Level", countryRegion = "Negara / Wilayah", language = "Bahasa",
            settings = "Pengaturan", customerService = "Layanan", helpFeedback = "Bantuan", signOut = "Keluar",
            settingTitle = "Pengaturan", messageNotification = "Notifikasi pesan",
            bindAccount = "Tautkan akun", languageSettings = "Pengaturan bahasa",
            aboutStarParty = "Tentang STAR Party", feedback = "Masukan",
            blacklist = "Daftar blokir", privacyStatement = "Privasi",
            searchLanguage = "Cari bahasa...", save = "Simpan", cancel = "Batal", submit = "Kirim",
            unblock = "Buka blokir", blockUser = "Blokir", noBlockedUsers = "Daftar blokir kosong.",
        )
        "ms" -> AppStrings(
            navRooms = "Bilik", navGames = "Permainan", navInbox = "Peti Masuk", navMe = "Saya",
            myBoards = "Bilik Saya", popular = "Popular", wallet = "Dompet", coin = "Syiling",
            diamond = "Berlian", dollar = "Dolar", cash = "Tunai", language = "Bahasa",
            settings = "Tetapan", settingTitle = "Tetapan", messageNotification = "Notifikasi mesej",
            bindAccount = "Paut akaun", languageSettings = "Tetapan bahasa",
            aboutStarParty = "Tentang STAR Party", feedback = "Maklum balas",
            blacklist = "Senarai hitam", privacyStatement = "Privasi", signOut = "Log keluar",
        )
        "tr" -> AppStrings(
            navRooms = "Odalar", navGames = "Oyunlar", navInbox = "Gelen", navMe = "Ben",
            myBoards = "Odalarım", popular = "Popüler", wallet = "Cüzdan", coin = "Jeton",
            diamond = "Elmas", dollar = "Dolar", cash = "Nakit", language = "Dil",
            settings = "Ayarlar", settingTitle = "Ayarlar", messageNotification = "Mesaj bildirimi",
            bindAccount = "Hesap bağla", languageSettings = "Dil ayarları",
            aboutStarParty = "STAR Party Hakkında", feedback = "Geri bildirim",
            blacklist = "Kara liste", privacyStatement = "Gizlilik", signOut = "Çıkış yap",
        )
        "de" -> AppStrings(
            navRooms = "Räume", navGames = "Spiele", navInbox = "Nachrichten", navMe = "Ich",
            myBoards = "Meine Räume", popular = "Beliebt", wallet = "Geldbörse", coin = "Münze",
            diamond = "Diamant", dollar = "Dollar", cash = "Cash", language = "Sprache",
            settings = "Einstellungen", settingTitle = "Einstellungen", messageNotification = "Benachrichtigungen",
            bindAccount = "Konto verknüpfen", languageSettings = "Spracheinstellungen",
            aboutStarParty = "Über STAR Party", feedback = "Feedback",
            blacklist = "Sperrliste", privacyStatement = "Datenschutz", signOut = "Abmelden",
        )
        "it" -> AppStrings(
            navRooms = "Stanze", navGames = "Giochi", navInbox = "Posta", navMe = "Io",
            myBoards = "Le mie stanze", popular = "Popolare", wallet = "Portafoglio", coin = "Moneta",
            diamond = "Diamante", dollar = "Dollaro", cash = "Contanti", language = "Lingua",
            settings = "Impostazioni", settingTitle = "Impostazioni", messageNotification = "Notifiche",
            bindAccount = "Collega account", languageSettings = "Lingua",
            aboutStarParty = "Info STAR Party", feedback = "Feedback",
            blacklist = "Lista nera", privacyStatement = "Privacy", signOut = "Esci",
        )
        "pt" -> AppStrings(
            navRooms = "Salas", navGames = "Jogos", navInbox = "Mensagens", navMe = "Eu",
            myBoards = "Minhas Salas", popular = "Popular", wallet = "Carteira", coin = "Moeda",
            diamond = "Diamante", dollar = "Dólar", cash = "Dinheiro", language = "Idioma",
            settings = "Configurações", settingTitle = "Configurações", messageNotification = "Notificações",
            bindAccount = "Vincular conta", languageSettings = "Idioma",
            aboutStarParty = "Sobre STAR Party", feedback = "Feedback",
            blacklist = "Lista negra", privacyStatement = "Privacidade", signOut = "Sair",
        )
        "ru" -> AppStrings(
            navRooms = "Комнаты", navGames = "Игры", navInbox = "Чаты", navMe = "Я",
            myBoards = "Мои комнаты", popular = "Популярное", wallet = "Кошелёк", coin = "Монета",
            diamond = "Алмаз", dollar = "Доллар", cash = "Кэш", language = "Язык",
            settings = "Настройки", settingTitle = "Настройки", messageNotification = "Уведомления",
            bindAccount = "Привязать аккаунт", languageSettings = "Язык приложения",
            aboutStarParty = "О STAR Party", feedback = "Обратная связь",
            blacklist = "Чёрный список", privacyStatement = "Конфиденциальность", signOut = "Выйти",
        )
        "zh" -> AppStrings(
            navRooms = "房间", navGames = "游戏", navInbox = "消息", navMe = "我",
            myBoards = "我的房间", popular = "热门", wallet = "钱包", coin = "金币",
            diamond = "钻石", dollar = "美元", cash = "现金", language = "语言",
            settings = "设置", settingTitle = "设置", messageNotification = "消息通知",
            bindAccount = "绑定账号", languageSettings = "语言设置",
            aboutStarParty = "关于 STAR Party", feedback = "意见反馈",
            blacklist = "黑名单", privacyStatement = "隐私声明", signOut = "退出登录",
        )
        "ja" -> AppStrings(
            navRooms = "ルーム", navGames = "ゲーム", navInbox = "受信箱", navMe = "マイページ",
            myBoards = "マイルーム", popular = "人気", wallet = "ウォレット", coin = "コイン",
            diamond = "ダイヤ", dollar = "ドル", cash = "キャッシュ", language = "言語",
            settings = "設定", settingTitle = "設定", messageNotification = "メッセージ通知",
            bindAccount = "アカウント連携", languageSettings = "言語設定",
            aboutStarParty = "STAR Partyについて", feedback = "フィードバック",
            blacklist = "ブラックリスト", privacyStatement = "プライバシー", signOut = "サインアウト",
        )
        "ko" -> AppStrings(
            navRooms = "룸", navGames = "게임", navInbox = "메시지", navMe = "내 정보",
            myBoards = "내 방", popular = "인기", wallet = "지갑", coin = "코인",
            diamond = "다이아", dollar = "달러", cash = "캐시", language = "언어",
            settings = "설정", settingTitle = "설정", messageNotification = "메시지 알림",
            bindAccount = "계정 연동", languageSettings = "언어 설정",
            aboutStarParty = "STAR Party 정보", feedback = "피드백",
            blacklist = "차단 목록", privacyStatement = "개인정보 처리방침", signOut = "로그아웃",
        )
        "th" -> AppStrings(
            navRooms = "ห้อง", navGames = "เกม", navInbox = "กล่องข้อความ", navMe = "ฉัน",
            myBoards = "ห้องของฉัน", popular = "ยอดนิยม", wallet = "กระเป๋าเงิน", coin = "เหรียญ",
            diamond = "เพชร", dollar = "ดอลลาร์", cash = "เงินสด", language = "ภาษา",
            settings = "ตั้งค่า", settingTitle = "ตั้งค่า", messageNotification = "แจ้งเตือนข้อความ",
            bindAccount = "ผูกบัญชี", languageSettings = "ตั้งค่าภาษา",
            aboutStarParty = "เกี่ยวกับ STAR Party", feedback = "ข้อเสนอแนะ",
            blacklist = "บัญชีดำ", privacyStatement = "นโยบายความเป็นส่วนตัว", signOut = "ออกจากระบบ",
        )
        "vi" -> AppStrings(
            navRooms = "Phòng", navGames = "Trò chơi", navInbox = "Hộp thư", navMe = "Tôi",
            myBoards = "Phòng của tôi", popular = "Phổ biến", wallet = "Ví", coin = "Xu",
            diamond = "Kim cương", dollar = "Đô la", cash = "Tiền mặt", language = "Ngôn ngữ",
            settings = "Cài đặt", settingTitle = "Cài đặt", messageNotification = "Thông báo tin nhắn",
            bindAccount = "Liên kết tài khoản", languageSettings = "Cài đặt ngôn ngữ",
            aboutStarParty = "Về STAR Party", feedback = "Phản hồi",
            blacklist = "Danh sách chặn", privacyStatement = "Bảo mật", signOut = "Đăng xuất",
        )
        "fil" -> AppStrings(
            navRooms = "Mga Silid", navGames = "Mga Laro", navInbox = "Inbox", navMe = "Ako",
            wallet = "Wallet", coin = "Coin", diamond = "Diamond", dollar = "Dolyar", cash = "Cash",
            language = "Wika", settings = "Settings", settingTitle = "Settings",
            messageNotification = "Notipikasyon", bindAccount = "I-link ang account",
            languageSettings = "Mga setting ng wika", aboutStarParty = "Tungkol sa STAR Party",
            feedback = "Feedback", blacklist = "Blacklist", privacyStatement = "Privacy", signOut = "Mag-sign out",
        )
        "fa" -> AppStrings(
            navRooms = "اتاق‌ها", navGames = "بازی‌ها", navInbox = "پیام‌ها", navMe = "من",
            wallet = "کیف پول", coin = "سکه", diamond = "الماس", dollar = "دلار", cash = "نقدی",
            language = "زبان", settings = "تنظیمات", settingTitle = "تنظیمات",
            messageNotification = "اعلان پیام", bindAccount = "اتصال حساب",
            languageSettings = "تنظیمات زبان", aboutStarParty = "درباره STAR Party",
            feedback = "بازخورد", blacklist = "لیست سیاه", privacyStatement = "حریم خصوصی", signOut = "خروج",
        )
        "ne" -> AppStrings(
            navRooms = "रुम", navGames = "गेम्स", navInbox = "इनबक्स", navMe = "म",
            wallet = "वालेट", coin = "क्वाइन", diamond = "डायमण्ड", dollar = "डलर", cash = "नगद",
            language = "भाषा", settings = "सेटिङ्स", settingTitle = "सेटिङ",
            messageNotification = "म्यासेज नोटिफिकेसन", bindAccount = "खाता जोड्नुहोस्",
            languageSettings = "भाषा सेटिङ्स", aboutStarParty = "STAR Party बारे",
            feedback = "प्रतिक्रिया", blacklist = "ब्ल्याकलिस्ट", privacyStatement = "गोपनीयता नीति", signOut = "साइन आउट",
        )
        "si" -> AppStrings(
            navRooms = "කාමර", navGames = "ක්‍රීඩා", navInbox = "පණිවිඩ", navMe = "මම",
            wallet = "පසුම්බිය", coin = "කාසි", diamond = "දියමන්ති", dollar = "ඩොලර්", cash = "මුදල්",
            language = "භාෂාව", settings = "සැකසුම්", settingTitle = "සැකසුම්",
            messageNotification = "පණිවිඩ දැනුම්දීම්", bindAccount = "ගිණුම සම්බන්ධ කරන්න",
            languageSettings = "භාෂා සැකසුම්", aboutStarParty = "STAR Party ගැන",
            feedback = "ප්‍රතිචාර", blacklist = "කළු ලැයිස්තුව", privacyStatement = "පෞද්ගලිකත්වය", signOut = "ඉවත් වන්න",
        )
        "sw" -> AppStrings(
            navRooms = "Vyumba", navGames = "Michezo", navInbox = "Ujumbe", navMe = "Mimi",
            wallet = "Pochi", coin = "Sarafu", diamond = "Almasi", dollar = "Dola", cash = "Fedha",
            language = "Lugha", settings = "Mipangilio", settingTitle = "Mipangilio",
            messageNotification = "Arifa za ujumbe", bindAccount = "Unganisha akaunti",
            languageSettings = "Mipangilio ya lugha", aboutStarParty = "Kuhusu STAR Party",
            feedback = "Maoni", blacklist = "Orodha ya waliokatazwa", privacyStatement = "Faragha", signOut = "Toka",
        )
        "pl" -> AppStrings(
            navRooms = "Pokoje", navGames = "Gry", navInbox = "Wiadomości", navMe = "Ja",
            wallet = "Portfel", coin = "Moneta", diamond = "Diament", dollar = "Dolar", cash = "Gotówka",
            language = "Język", settings = "Ustawienia", settingTitle = "Ustawienia",
            messageNotification = "Powiadomienia", bindAccount = "Połącz konto",
            languageSettings = "Język aplikacji", aboutStarParty = "O STAR Party",
            feedback = "Opinia", blacklist = "Czarna lista", privacyStatement = "Prywatność", signOut = "Wyloguj",
        )
        "nl" -> AppStrings(
            navRooms = "Kamers", navGames = "Spellen", navInbox = "Inbox", navMe = "Ik",
            wallet = "Portemonnee", coin = "Munt", diamond = "Diamant", dollar = "Dollar", cash = "Contant",
            language = "Taal", settings = "Instellingen", settingTitle = "Instellingen",
            messageNotification = "Meldingen", bindAccount = "Account koppelen",
            languageSettings = "Taalinstellingen", aboutStarParty = "Over STAR Party",
            feedback = "Feedback", blacklist = "Zwarte lijst", privacyStatement = "Privacy", signOut = "Uitloggen",
        )
        else -> AppStrings()
    }
}

val LocalAppStrings = compositionLocalOf { AppStrings() }
