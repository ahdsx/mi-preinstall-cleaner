package com.eynnzerr.telemetrycleaner.data

import com.eynnzerr.telemetrycleaner.R

/**
 * Risk groups for the Xiaomi preinstalled-package catalogue.
 * Based on TelemetryCleaner by Eynnzerr (MIT License, Copyright (c) 2026 Eynnzerr);
 * catalogue extended with Xiaomi/Redmi preinstalled packages and Chinese descriptions.
 */
internal enum class PackageFamily { SAFE, OPTIONAL, DANGER }

/** Exact component identities for scans, grouped by removal risk. */
internal object PackageDirectory {
    val groups: Map<PackageFamily, List<PackageEntry>> = mapOf(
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

    val variants = groups.values.flatten().associateBy(PackageEntry::packageName)

    /** Packages that must never be uninstalled or disabled from this app (no uninstall button). */
    val dangerous: Set<String> = setOf(
        "com.miui.securitycenter",
        "com.lbe.security.miui",
        "com.miui.guardprovider",
        "com.miui.securityadd",
        "com.miui.cleanmaster",
        "com.miui.packageinstaller",
        "com.miui.powerkeeper",
        "com.xiaomi.xmsf",
        "com.xiaomi.finddevice",
        "com.miui.home",
        "com.android.settings",
        "com.xiaomi.metoknlp",
        "com.xiaomi.location.fused",
        "com.miui.miwallpaper",
        "com.android.htmlviewer",
    )

    val protectedByRom = emptySet<String>()
}
