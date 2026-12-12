package com.example.data

data class LocalizedCopy(
    val navHome: String,
    val navGaming: String,
    val navStudy: String,
    val navUpdates: String,
    val navSettings: String,
    val gamingSectionTitle: String,
    val gamingSectionSubtitle: String,
    val studySectionTitle: String,
    val studySectionSubtitle: String,
    val latestAnnouncements: String,
    val communityChannels: String,
    val youtubeLive: String,
    val liveOfflineMessage: String,
    val gamingFilesTitle: String,
    val studyLibraryTitle: String,
    val settingsTitle: String,
    val adminPortalTitle: String
)

fun localizedCopy(language: AppLanguage): LocalizedCopy = when (language) {
    AppLanguage.ENGLISH -> LocalizedCopy(
        navHome = "Home",
        navGaming = "Gaming",
        navStudy = "Study",
        navUpdates = "Updates",
        navSettings = "Settings",
        gamingSectionTitle = "GAMING ARENA",
        gamingSectionSubtitle = "Files, APKs, Live Streams & Community",
        studySectionTitle = "STUDY ACADEMY",
        studySectionSubtitle = "Class → Subject → Chapter → Material",
        latestAnnouncements = "Latest Announcements",
        communityChannels = "Official Channels",
        youtubeLive = "YouTube Live",
        liveOfflineMessage = "No live stream is currently active. Check back soon or subscribe on YouTube for instant alerts.",
        gamingFilesTitle = "Gaming Panel & Files",
        studyLibraryTitle = "Study Library",
        settingsTitle = "Settings",
        adminPortalTitle = "Administrator Portal"
    )
    AppLanguage.HINDI -> LocalizedCopy(
        navHome = "होम",
        navGaming = "गेमिंग",
        navStudy = "स्टडी",
        navUpdates = "अपडेट्स",
        navSettings = "सेटिंग्स",
        gamingSectionTitle = "गेमिंग एरीना",
        gamingSectionSubtitle = "फ़ाइलें, APK, लाइव स्ट्रीम और कम्युनिटी",
        studySectionTitle = "स्टडी एकेडमी",
        studySectionSubtitle = "कक्षा → विषय → अध्याय → सामग्री",
        latestAnnouncements = "ताज़ा घोषणाएँ",
        communityChannels = "आधिकारिक चैनल",
        youtubeLive = "यूट्यूब लाइव",
        liveOfflineMessage = "अभी कोई लाइव स्ट्रीम चालू नहीं है। जल्द ही वापस देखें या यूट्यूब पर सब्सक्राइब करें।",
        gamingFilesTitle = "गेमिंग पैनल और फ़ाइलें",
        studyLibraryTitle = "स्टडी लाइब्रेरी",
        settingsTitle = "सेटिंग्स",
        adminPortalTitle = "एडमिनिस्ट्रेटर पोर्टल"
    )
}
