package com.eynnzerr.telemetrycleaner.data

import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.eynnzerr.telemetrycleaner.R

/**
 * Risk groups for the Xiaomi preinstalled-package catalogue.
 * Based on TelemetryCleaner by Eynnzerr (MIT License, Copyright (c) 2026 Eynnzerr);
 * catalogue extended with Xiaomi/Redmi preinstalled packages and Chinese descriptions.
 */
internal enum class PackageFamily { SAFE, OPTIONAL, DANGER }

/** Supported device vendors; catalogue switches automatically by manufacturer, manual override in UI. */
internal enum class Vendor(val label: String) {
    XIAOMI("小米/Redmi"), OPPO("OPPO/一加/realme"), VIVO("vivo/iQOO"),
    HUAWEI("华为"), HONOR("荣耀"), SAMSUNG("三星"), MEIZU("魅族"), NUBIA("努比亚/红魔"), LENOVO("联想"),
    MOTOROLA("摩托罗拉"), TRANSSION("传音/itel/Infinix/Tecno"), COOLPAD("酷派"), BLACKSHARK("黑鲨"), ZTE("中兴"),
}

/** Exact component identities for scans, grouped by removal risk. */
internal object PackageDirectory {
    private val xiaomiGroups: Map<PackageFamily, List<PackageEntry>> = mapOf(
        PackageFamily.SAFE to listOf(
            PackageEntry("com.miui.analytics", "小米广告分析", emptySet(), R.string.purpose_xiaomi_0),
            PackageEntry("com.miui.systemAdSolution", "系统广告服务", emptySet(), R.string.purpose_xiaomi_1),
            PackageEntry("com.xiaomi.security.onetrack", "OneTrack 埋点", emptySet(), R.string.purpose_xiaomi_2),
            PackageEntry("com.miui.daemon", "MIUI Daemon", emptySet(), R.string.purpose_xiaomi_3),
            PackageEntry("com.miui.hybrid", "快应用框架", emptySet(), R.string.purpose_xiaomi_4),
            PackageEntry("com.miui.hybrid.accessory", "快应用配件", emptySet(), R.string.purpose_xiaomi_5),
            PackageEntry("com.mfashiongallery.emag", "小米画报", emptySet(), R.string.purpose_xiaomi_6),
            PackageEntry("com.miui.newhome", "负一屏短视频插件", emptySet(), R.string.purpose_xiaomi_7),
            PackageEntry("com.android.quicksearchbox", "全局搜索", emptySet(), R.string.purpose_xiaomi_8),
            PackageEntry("com.xiaomi.minigame", "小米快游戏", emptySet(), R.string.purpose_xiaomi_9),
            PackageEntry("com.xiaomi.gamecenter", "游戏中心", emptySet(), R.string.purpose_xiaomi_10),
            PackageEntry("com.xiaomi.gamecenter.sdk.service", "游戏中心服务", emptySet(), R.string.purpose_xiaomi_11),
            PackageEntry("com.xiaomi.ugd", "UGD 增长统计", emptySet(), R.string.purpose_xiaomi_12),
            PackageEntry("com.xiaomi.aireco", "AI 推荐引擎", emptySet(), R.string.purpose_xiaomi_13),
            PackageEntry("com.miui.misightservice", "MiSight 诊断", emptySet(), R.string.purpose_xiaomi_14),
            PackageEntry("com.miui.uireporter", "UI 上报器", emptySet(), R.string.purpose_xiaomi_15),
            PackageEntry("com.bsp.catchlog", "CatchLog 抓日志", emptySet(), R.string.purpose_xiaomi_16),
            PackageEntry("com.miui.bugreport", "用户反馈", emptySet(), R.string.purpose_xiaomi_17),
            PackageEntry("com.android.devicediagnostics", "设备诊断", emptySet(), R.string.purpose_xiaomi_18),
            PackageEntry("com.mobiletools.systemhelper", "联通 SystemHelper", emptySet(), R.string.purpose_xiaomi_19),
            PackageEntry("com.xiaomi.registration", "电信 AutoRegistration", emptySet(), R.string.purpose_xiaomi_20),
            PackageEntry("com.miui.dmregservice", "移动 RegService", emptySet(), R.string.purpose_xiaomi_21),
            PackageEntry("com.miui.contentcatcher", "内容抓取服务", emptySet(), R.string.purpose_xiaomi_22),
            PackageEntry("com.miui.contentextension", "传送门扩展", emptySet(), R.string.purpose_xiaomi_23),
            PackageEntry("com.miui.audiomonitor", "音频监控", emptySet(), R.string.purpose_xiaomi_24),
            PackageEntry("com.miui.greenguard", "绿色守护/防沉迷", emptySet(), R.string.purpose_xiaomi_25),
            PackageEntry("com.xiaomi.mis", "小米信息服务", emptySet(), R.string.purpose_xiaomi_26),
            PackageEntry("com.android.adservices.api", "谷歌广告服务API", emptySet(), R.string.purpose_xiaomi_27),
            PackageEntry("com.miui.miservice", "服务与反馈", emptySet(), R.string.purpose_xiaomi_28),
            PackageEntry("com.miui.thirdappassistant", "第三方应用分析", emptySet(), R.string.purpose_xiaomi_29),
            PackageEntry("com.miui.wmsvc", "WMService", emptySet(), R.string.purpose_xiaomi_30),
        ),
        PackageFamily.OPTIONAL to listOf(
            PackageEntry("com.android.browser", "小米浏览器", emptySet(), R.string.purpose_xiaomi_31),
            PackageEntry("com.android.music", "小米音乐", emptySet(), R.string.purpose_xiaomi_32),
            PackageEntry("com.duokan.reader", "多看阅读", emptySet(), R.string.purpose_xiaomi_33),
            PackageEntry("cn.kuwo.player", "酷我音乐小米版", emptySet(), R.string.purpose_xiaomi_34),
            PackageEntry("cn.wps.moffice_eng.xiaomi.lite", "WPS Office 小米版", emptySet(), R.string.purpose_xiaomi_35),
            PackageEntry("com.xiaomi.payment", "米币支付", emptySet(), R.string.purpose_xiaomi_36),
            PackageEntry("com.mipay.wallet", "小米钱包", emptySet(), R.string.purpose_xiaomi_37),
            PackageEntry("com.miui.voiceassist", "小爱同学", emptySet(), R.string.purpose_xiaomi_38),
            PackageEntry("com.xiaomi.aiasst.service", "小爱后台服务", emptySet(), R.string.purpose_xiaomi_39),
            PackageEntry("com.xiaomi.aiservice", "小爱核心服务", emptySet(), R.string.purpose_xiaomi_40),
            PackageEntry("com.xiaomi.mibrain.speech", "小爱语音识别", emptySet(), R.string.purpose_xiaomi_41),
            PackageEntry("com.xiaomi.xaee", "小爱推理引擎", emptySet(), R.string.purpose_xiaomi_42),
            PackageEntry("com.xiaomi.aiasst.vision", "小爱视觉", emptySet(), R.string.purpose_xiaomi_43),
            PackageEntry("com.sohu.inputmethod.sogou.xiaomi", "搜狗输入法小米版", emptySet(), R.string.purpose_xiaomi_44),
            PackageEntry("com.baidu.input_mi", "百度输入法小米版", emptySet(), R.string.purpose_xiaomi_45),
            PackageEntry("com.miui.yellowpage", "小米黄页", emptySet(), R.string.purpose_xiaomi_46),
            PackageEntry("com.duokan.phone.remotecontroller", "万能遥控", emptySet(), R.string.purpose_xiaomi_47),
            PackageEntry("com.miui.touchassistant", "悬浮球", emptySet(), R.string.purpose_xiaomi_48),
            PackageEntry("com.miui.vsimcore", "全球上网", emptySet(), R.string.purpose_xiaomi_49),
            PackageEntry("com.miui.carlink", "CarWith 车载互联", emptySet(), R.string.purpose_xiaomi_50),
            PackageEntry("com.xiaomi.mirror", "小米妙享桌面", emptySet(), R.string.purpose_xiaomi_51),
            PackageEntry("com.xiaomi.hypercomm", "HyperComm 协同", emptySet(), R.string.purpose_xiaomi_52),
            PackageEntry("com.xiaomi.macro", "自动化任务", emptySet(), R.string.purpose_xiaomi_53),
            PackageEntry("com.miui.cloudservice", "小米云服务", emptySet(), R.string.purpose_xiaomi_54),
            PackageEntry("com.miui.micloudsync", "小米云同步", emptySet(), R.string.purpose_xiaomi_55),
            PackageEntry("com.miui.cloudbackup", "小米云备份", emptySet(), R.string.purpose_xiaomi_56),
            PackageEntry("com.xiaomi.micloud.sdk", "小米云SDK", emptySet(), R.string.purpose_xiaomi_57),
            PackageEntry("com.miui.personalassistant", "智能助理(负一屏)", emptySet(), R.string.purpose_xiaomi_58),
            PackageEntry("com.xiaomi.joyose", "Joyose 调度", emptySet(), R.string.purpose_xiaomi_59),
            PackageEntry("com.miui.misound", "小米音效（分应用音量）", emptySet(), null, "干啥的：均衡器、耳机调音和单独应用音量调节。收集：未披露。卸了影响：单独应用音量调节入口和均衡器消失，之前被静音的应用无法恢复声音；用户反馈实测。需要分应用音量就别卸，卸了可在本 App 恢复。"),
        ),
        PackageFamily.DANGER to listOf(
            PackageEntry("com.miui.securitycenter", "手机管家核心", emptySet(), R.string.purpose_xiaomi_60),
            PackageEntry("com.lbe.security.miui", "权限核心", emptySet(), R.string.purpose_xiaomi_61),
            PackageEntry("com.miui.guardprovider", "安全组件", emptySet(), R.string.purpose_xiaomi_62),
            PackageEntry("com.miui.securityadd", "管家附加组件", emptySet(), R.string.purpose_xiaomi_63),
            PackageEntry("com.miui.cleanmaster", "垃圾清理引擎", emptySet(), R.string.purpose_xiaomi_64),
            PackageEntry("com.miui.packageinstaller", "应用包安装程序", emptySet(), R.string.purpose_xiaomi_65),
            PackageEntry("com.miui.powerkeeper", "电量与性能", emptySet(), R.string.purpose_xiaomi_66),
            PackageEntry("com.xiaomi.xmsf", "小米服务框架", emptySet(), R.string.purpose_xiaomi_67),
            PackageEntry("com.xiaomi.finddevice", "查找设备", emptySet(), R.string.purpose_xiaomi_68),
            PackageEntry("com.miui.home", "系统桌面", emptySet(), R.string.purpose_xiaomi_69),
            PackageEntry("com.android.settings", "系统设置", emptySet(), R.string.purpose_xiaomi_70),
            PackageEntry("com.xiaomi.metoknlp", "网络位置", emptySet(), R.string.purpose_xiaomi_71),
            PackageEntry("com.xiaomi.location.fused", "融合位置", emptySet(), R.string.purpose_xiaomi_72),
            PackageEntry("com.miui.miwallpaper", "小米壁纸", emptySet(), R.string.purpose_xiaomi_73),
            PackageEntry("com.android.htmlviewer", "HTML查看器", emptySet(), R.string.purpose_xiaomi_74),
        ),
    )

    /** Auto-detected vendor from Build fields; user can override manually. */
    val detectedVendor: Vendor = detectVendor()
    var vendor: Vendor by mutableStateOf(detectedVendor)
    val deviceLabel: String get() = "${Build.MANUFACTURER} ${Build.MODEL}".trim()

    val groups: Map<PackageFamily, List<PackageEntry>>
        get() = when (vendor) {
            Vendor.XIAOMI -> xiaomiGroups
            Vendor.OPPO -> VendorCatalogs.merge(VendorCatalogs.oppo, VendorCatalogs.oppoExtra)
            Vendor.VIVO -> VendorCatalogs.merge(VendorCatalogs.vivo, VendorCatalogs.vivoExtra)
            Vendor.HUAWEI -> VendorCatalogs.huawei
            Vendor.HONOR -> VendorCatalogs.honor
            Vendor.SAMSUNG -> VendorCatalogs.samsung
            Vendor.MEIZU -> VendorCatalogs.meizu
            Vendor.NUBIA -> VendorCatalogs.merge(VendorCatalogs.nubia, VendorCatalogs.nubiaExtra)
            Vendor.LENOVO -> VendorCatalogs.lenovo
            Vendor.MOTOROLA -> VendorCatalogs.motorola
            Vendor.TRANSSION -> VendorCatalogs.transsion
            Vendor.COOLPAD -> VendorCatalogs.coolpad
            Vendor.BLACKSHARK -> VendorCatalogs.blackshark
            Vendor.ZTE -> VendorCatalogs.zte
        }

    val variants get() = groups.values.flatten().associateBy(PackageEntry::packageName)

    /** DANGER-group packages of every catalogue: never uninstallable, whichever vendor is selected. */
    val dangerous: Set<String> = listOf(
        xiaomiGroups, VendorCatalogs.oppo, VendorCatalogs.oppoExtra, VendorCatalogs.vivo, VendorCatalogs.vivoExtra, VendorCatalogs.nubiaExtra, VendorCatalogs.huawei,
        VendorCatalogs.honor, VendorCatalogs.samsung, VendorCatalogs.meizu, VendorCatalogs.nubia, VendorCatalogs.lenovo,
        VendorCatalogs.motorola, VendorCatalogs.transsion, VendorCatalogs.coolpad, VendorCatalogs.blackshark, VendorCatalogs.zte,
    ).flatMap { it[PackageFamily.DANGER].orEmpty() }.map { it.packageName }.toSet()

    /** ROM-protected: MIUI blocks Shizuku uninstall (verified on Redmi Note 11T Pro, Failure [-1000]). */
    val protectedByRom = setOf("com.mfashiongallery.emag", "com.miui.newhome")

    /**
     * Key replaceable apps (IME/browser/launcher/dialer/SMS/store): removing one before a
     * replacement is installed and set as default can leave the phone unusable
     * (no keyboard, no home screen, no dialer). Returns the category label resource, or null.
     */
    fun replacementCategory(packageName: String): Int? {
        val pkg = packageName.lowercase()
        return when {
            // Look-alikes that are not the key app itself: game/kids launchers,
            // secure keyboard, theme store, store widget.
            "gamelauncher" in pkg || "kidshome" in pkg || "securitykeyboard" in pkg ||
                "themestore" in pkg || "widgetapp" in pkg -> null
            "inputmethod" in pkg || "input_" in pkg || "baidu.input" in pkg ||
                "keyboard" in pkg || "honeyboard" in pkg || "sogou" in pkg ||
                "swiftkey" in pkg -> R.string.replacement_category_ime
            "browser" in pkg -> R.string.replacement_category_browser
            pkg.endsWith("launcher") || pkg.endsWith("launcher2") || pkg == "com.miui.home" ->
                R.string.replacement_category_launcher
            "dialer" in pkg || pkg.endsWith("contacts") -> R.string.replacement_category_dialer
            ".mms" in pkg || "messaging" in pkg || pkg.endsWith(".sms") ->
                R.string.replacement_category_sms
            // appmarket = Huawei/Honor, .market = OPPO software store.
            "appstore" in pkg || "appmarket" in pkg || pkg.endsWith(".market") ||
                "mstore" in pkg || "neostore" in pkg || "samsungapps" in pkg ->
                R.string.replacement_category_store
            else -> null
        }
    }


    /**
     * Runtime behaviour label, judged by component type (telemetry/push/sync services vs
     * user-opened tools), NOT measured per package on a real device. Shown in details so
     * users can tell background residents (battery/resource cost) from inert entries.
     */
    enum class RuntimeKind(val label: String) {
        RESIDENT("后台长驻 · 耗电耗资源"),
        PERIODIC("定时唤醒"),
        INERT("不自动运行 · 不占资源"),
        UNKNOWN("运行行为未实测"),
    }

    fun runtimeKind(entry: PackageEntry): RuntimeKind {
        val id = (entry.packageName + " " + entry.displayName).lowercase()
        val resident = listOf(
            "analytics", "telemetry", "onetrack", "track", "push", "daemon", "xmsf",
            "finddevice", "findphone", "location", "statistics", "statistical", "trancare",
            "hamal", "odm", "logsystem", "userexperience", "bugtogo", "xlog", "deviceid",
            "ads", "adservice", "systemad", "metis", "habit", "diagnostic", "misight",
            "catchlog", "bugreport", "logkit", "crashbox", "onetrace", "regservice",
            "registration", "systemhelper", "dmreg", "devicereg",
            "micloudsync", "securitycenter", "safecenter", "powerkeeper", "joyose",
            "abe", "pem", "sps", "pushservice", "pushagent", "hiview", "chr", "bd",
            "gamewatch", "xradio", "microintelligence", "coolreaper", "update.dmp",
            "motmetrics", "modemstats", "wifimetrics", "paramupdater", "lifetimedata",
            "owlsystem", "behaviordetection", "zdmdaemon", "aliveupdate", "heartyservice",
        )
        val periodic = listOf(
            "ota", "update", "upgrade", "magazine", "pictorial", "weather", "backup",
            "appstore", "appmarket", ".market", "store", "feedback", "tips", "discovery",
            "recommend", "aireco", "ugd", "contentcatcher", "personalassistant",
            "assistantscreen", "hiboard", "intelligent", "search", "quicksearch",
            "hybrid", "fastapp", "quickapp",
            "notification", "questionnaire", "nps", "survey", "smartfeed", "brapps", "sync", "cloud", "emag", "fashiongallery",
            "appupdate", "appupgrader", "plat.appupdate",
        )
        val inert = listOf(
            "browser", "music", "video", "reader", "calculator", "compass", "gallery",
            "photos", "camera", "theme", "wallpaper", "karaoke", "remotecontroller",
            "filemanager", "filebrowser", "notebook", "notes", "calendar", "clock",
            "deskclock", "email", "input", "keyboard", "sogou", "baidu.input",
            "demo", "tour", "manual", "guide", "setupwizard", "hiddenmenu", "test",
            "engineermode", "factory", "aging", "bsptest", "radioinfo", "legalinfo",
            "website", "space", "ewarranty", "repaircard", "childmode", "childrenspace",
            "brickmode", "zen", "focus", "misound", "gamecenter", "games", "minigame", "health", "sport", "translator", "dictionary",
            "fmradio", "radio", "compass", "scanner", "ocr", "omoji", "avatar",
            "sticker", "photoframe", "widget", "sidebar", "smartsidebar", "touchassistant",
            "yellowpage", "wallet", "payment", "pay", "membership", "member", "bbs",
            "forum", "community", "wezone", "mall", "shop", "coolmart",
        )
        return when {
            resident.any(id::contains) -> RuntimeKind.RESIDENT
            periodic.any(id::contains) -> RuntimeKind.PERIODIC
            inert.any(id::contains) -> RuntimeKind.INERT
            else -> RuntimeKind.UNKNOWN
        }
    }

    fun runtimeBehavior(entry: PackageEntry): String =
        runtimeKind(entry).label + "（按组件类型判断，未逐项实测）"

    private fun detectVendor(): Vendor {
        val id = "${Build.MANUFACTURER} ${Build.BRAND}".lowercase()
        return when {
            listOf("xiaomi", "redmi", "poco").any(id::contains) -> Vendor.XIAOMI
            listOf("oppo", "oneplus", "realme", "oplus").any(id::contains) -> Vendor.OPPO
            listOf("vivo", "iqoo").any(id::contains) -> Vendor.VIVO
            "honor" in id -> Vendor.HONOR
            "huawei" in id -> Vendor.HUAWEI
            "samsung" in id -> Vendor.SAMSUNG
            "meizu" in id -> Vendor.MEIZU
            listOf("nubia", "redmagic").any(id::contains) -> Vendor.NUBIA
            listOf("lenovo", "legion").any(id::contains) -> Vendor.LENOVO
            listOf("motorola", "moto").any(id::contains) -> Vendor.MOTOROLA
            listOf("transsion", "itel", "infinix", "tecno").any(id::contains) -> Vendor.TRANSSION
            listOf("coolpad", "yulong").any(id::contains) -> Vendor.COOLPAD
            "blackshark" in id -> Vendor.BLACKSHARK
            "zte" in id -> Vendor.ZTE
            else -> Vendor.XIAOMI
        }
    }
}
