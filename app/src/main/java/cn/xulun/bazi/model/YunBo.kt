package cn.xulun.bazi.model

/**
 * 云博道家八字分析结果类型。讲义存档见 `.yunbo-reference.md`。
 *
 * 口径总纲（第一章第一节·三 阴阳平衡）：阴阳平衡和谐统一是宇宙间万事万物保持自身相对稳定的根本条件——
 * 「评判一个命局的好坏优劣，主要就是看其阴阳五行是否平衡」。
 * 本模块与老引擎（传统综合）、盲派金镖门三套口径并行，互不混用。
 */

/** 阴阳 */
enum class YinYang(val chinese: String) {
    YANG("阳"),
    YIN("阴"),
}

/**
 * 阴阳态势（第一章第一节）。
 * 六十甲子阳干必配阳支、阴干必配阴支——四柱各为纯阳／纯阴，故八字阳数必为偶：
 * 4:4＝平衡；6:2／2:6＝阳盛阴衰／阴盛阳衰（二·阴阳相克：阳盛则阴衰，阴盛则阳衰）；
 * 8:0／0:8＝纯阳／纯阴（一·阴阳相生：阴极生阳，阳极生阴——物极必反）。
 * [level]＝距平衡之等级（0 平衡／1 偏盛／2 极）。
 */
enum class YunBoYinYangTai(val chinese: String, val level: Int) {
    PING_HENG("阴阳平衡", 0),
    YANG_SHENG_YIN_SHUAI("阳盛阴衰", 1),
    YIN_SHENG_YANG_SHUAI("阴盛阳衰", 1),
    YANG_JI("纯阳·阳极", 2),
    YIN_JI("纯阴·阴极", 2),
}

/**
 * 五行旺相休囚死（第一章第二节·五：当令者旺，今生者相，生令者休，克令者囚，令克者死）。
 * 枚举之序即季令强弱之序：旺＞相＞休＞囚＞死（ordinal 值小者强）。
 */
enum class WangXiang(val chinese: String) {
    /** 处于强盛旺盛状态 */
    WANG("旺"),
    /** 处于次旺状态 */
    XIANG("相"),
    /** 处于休死养息的状态 */
    XIU("休"),
    /** 衰弱被囚的状态 */
    QIU("囚"),
    /** 被克制而处于死绝状态 */
    SI("死"),
}

/** 五季（月令所主之时令：木旺于春，火旺于夏，金旺于秋，水旺于冬，土旺于四季之月） */
enum class WuJi(val chinese: String, val ling: Element) {
    CHUN("春", Element.WOOD),
    XIA("夏", Element.FIRE),
    SI_JI("四季", Element.EARTH),
    QIU("秋", Element.METAL),
    DONG("冬", Element.WATER),
}

/** 八字逐字之阴阳五行 */
data class YunBoZi(
    val label: String,      // 年干／年支／月干…
    val chinese: String,    // 甲
    val isStem: Boolean,
    val yinYang: YinYang,
    val element: Element,
)

/**
 * 十神五类（第五章·十神）：以日干代表自身，按五行生克分——克我者官杀、生我者印枭、同我者比劫、我生者食伤、我克者财。
 * 枚举之序即相生之序：官杀→印枭→比劫→食伤→财→官杀；相克为隔二：官杀→比劫→财→印枭→食伤→官杀。
 * [daiBiao]＝十神代表（第五章·十神代表，照录）。
 */
enum class YunBoShiShenLei(val chinese: String, val daiBiao: List<String>) {
    GUAN_SHA("官杀", listOf("社会活动能力", "官运", "工作", "与领导关系", "官司", "牢狱", "夫（女命）")),
    YIN_XIAO("印枭", listOf("智力", "母亲", "姨妈", "文凭", "文书", "车", "房子", "心地善恶")),
    BI_JIE("比劫", listOf("兄弟姐妹", "同事", "领导", "义气")),
    SHI_SHANG("食伤", listOf("子女", "口才", "身体灵活性", "艺术天份")),
    CAI("财", listOf("父亲（看偏才）", "妻（男命）", "财富", "勤快"));

    /** 我生之类（官杀生印枭、印枭生日主劫比、日主劫比生伤食、伤食生正偏财、正偏财生官杀） */
    val sheng: YunBoShiShenLei get() = entries[(ordinal + 1) % 5]

    /** 我克之类（官杀克日主比劫、日主比劫克正偏财、正偏财克印枭、印枭克伤食、伤食克官杀） */
    val ke: YunBoShiShenLei get() = entries[(ordinal + 2) % 5]
}

/** 阴阳判读（第一章第一节） */
data class YunBoYinYang(
    val yang: Int,
    val yin: Int,
    /** 八字逐字（按年月日时柱，干先支后） */
    val zi: List<YunBoZi>,
    val tai: YunBoYinYangTai,
    val basis: String,
    /** 阴阳相克·人身之应（师训：阴盛而阳衰／阳多而阴衰之象）；平衡为空串 */
    val shenTi: String,
    /** 阴阳转化之机（阳极生阴／阴极生阳，物极必反）；无则空串 */
    val zhuanHua: String,
)

/** 五行一行在局之数与季令 */
data class YunBoWuXingItem(
    val element: Element,
    /** 字数：天干＋地支本气 */
    val count: Int,
    /** 本气之字，如「年干甲」「日支寅」 */
    val chars: List<String>,
    /** 藏于地支而异于本气者，如「月支寅藏丙」（参考，不计字数） */
    val cang: List<String>,
    /** 以月令定 */
    val state: WangXiang,
)

/** 五行失衡三型（第一章第二节·三～六） */
enum class YunBoShiHengType(val chinese: String) {
    /** 母太过，生之太过反成克：土多金埋／火多土焦／木多火塞／水多木漂／金多水浊 */
    FAN_SHENG_KE("反生为克"),
    /** 被克者旺强，克者反伤：木坚金缺／土重木折／水多土荡／火旺水乾／金多火熄 */
    FAN_KE("反克"),
    /** 亢极太过往往易折；有制则成器（金旺得火，方成器皿） */
    KANG_CHENG("亢乘"),
}

/** 一条五行失衡 */
data class YunBoShiHeng(
    val type: YunBoShiHengType,
    /** 讲义原句之断语，如「土多金埋」 */
    val phrase: String,
    /** 判据与释义 */
    val detail: String,
)

/** 五行判读（第一章第二节） */
data class YunBoWuXing(
    /** 月令所属之季 */
    val wuJi: WuJi,
    /** 如「月令卯·春（木旺）」 */
    val monthNote: String,
    /** 月令口诀落到本局：如「木旺（当令者旺），火相（木所生者），水休（生木者），金囚（克木者），土死（木所克者）」 */
    val lingNote: String,
    /** 五行之数与季令（木火土金水之序） */
    val items: List<YunBoWuXingItem>,
    /** 局中土之干湿（第二章·二·十二地支）：如「局中之土：戌（干土）、辰（湿土）——干土者其中藏火，湿土则其中含水」；无土则空串 */
    val tuNote: String,
    /** 失衡条目（反生为克→反克→亢乘） */
    val shiHeng: List<YunBoShiHeng>,
)

/** 十天干之性（第二章·一）——名与性皆录讲义原文 */
data class YunBoGanXing(
    val stem: HeavenlyStem,
    /** 如「大林之木」 */
    val name: String,
    /** 如「有参天之势，其性质坚硬，栋梁之材」 */
    val nature: String,
    val yinYang: YinYang,
    val element: Element,
    /** 五方：东方／南方／中央／西方／北方 */
    val fangWei: String,
    /** 十天干代表人体（第二章·天干作用·5）：甲为头、乙为肩、丙为额、丁齿舌、戊己鼻面、庚为盘、辛为胸、壬为胫、癸为足 */
    val renTi: String,
    /** 十天干代表脏腑（第二章·天干作用·6）：甲为胆、乙为肝、丙为小肠、丁为心、戊为胃、己为脾、庚为大肠、辛为肺、壬为膀胱、癸为肾 */
    val zangFu: String,
)

/** 命局相邻二干之作用（第二章·天干作用） */
data class YunBoGanGuanXi(
    /** 年干—月干／月干—日干／日干—时干 */
    val label: String,
    /** 如「甲（年干）—己（月干）」 */
    val pair: String,
    /** 相合／相冲／相生／相克（含反克）之逐条；比和者记「比和」 */
    val actions: List<String>,
)

/** 运柱之阴阳消长（第一章第一节·一：阳长阴消，阴长阳消） */
enum class YunBoYunShi(val chinese: String) {
    /** 运干支皆阳 */
    YANG_ZHANG("阳长阴消"),
    /** 运干支皆阴 */
    YIN_ZHANG("阴长阳消"),
    /** 一阳一阴（六十甲子阳干必配阳支，正排不遇；存之以备合成盘） */
    GE_BAN("一阳一阴·消长相抵"),
}

/** 大运判读——只列事实，不下吉凶（师未授运断） */
data class YunBoYun(
    /** 如「甲子运」 */
    val yunName: String,
    /** 如「4-13岁」 */
    val ageRange: String,
    /** 如「1982-1991」 */
    val yearRange: String,
    /** 运干支之阴阳，如「运干甲·阳　运支子·阳」 */
    val ganZhiNote: String,
    /** 运柱入局后之阴阳，如「原局阳6阴2＋运柱阳2 → 入局阳8阴2」 */
    val yinYangNote: String,
    /** 入局后之阴阳态势 */
    val ruJuTai: YunBoYinYangTai,
    val yunShi: YunBoYunShi,
    /** 运支所属之季（运支司权之时令） */
    val wuJi: WuJi,
    /** 日主五行于运令之旺相休囚死 */
    val riZhuState: WangXiang,
    /** 运干与命局之干五合（相化有极严格条件，不轻言化）；无则空串 */
    val heNote: String,
    /** 运干与命局之干相冲（旺者减力小、弱者减力大）；无则空串 */
    val chongNote: String,
    /** 本运十年中，流年干与命局之干相冲、相合之年（如「2021辛未：流年干辛冲月干乙……」） */
    val liuNianNotes: List<String>,
)

/** 云博道家八字分析总结果 */
data class YunBoResult(
    /** 口径说明（模块页眉展示） */
    val kouJing: String,
    /** 排盘口径注（第三章·子时为日的分界线）：生于 23 时之后者云博以次日之日柱论——此注说明与排盘引擎之别；非此时段为空串 */
    val paiPanNote: String,
    /** 日主旺衰之已授判语：阳干生于墓月皆以弱论（甲未·丙戊戌·庚丑·壬辰）／坐支墓为通根（丙戌·戊戌·壬辰）；不属此二例为空串（旺衰余法待师传） */
    val wangShuaiNote: String,
    /**
     * 旺衰推读——**非师授**：旺衰通法师未授，此据已授诸例归纳（日主于月令旺相者例证皆旺、休囚死者皆弱，阳干墓月则弱）；
     * 已有明文之判（墓月）者为空串。师授通法后以通法为准。
     */
    val tuiDuNote: String,
    /** 四墓库之论（第六章·已授者唯「甲乙木见辰戌丑未均论财」）：如「日支未——见甲乙木均论财（未土不为甲木之根）」；余日主待师传 */
    val muKuNotes: List<String>,
    /** 日主之性 */
    val dayMaster: YunBoGanXing,
    val yinYang: YunBoYinYang,
    val wuXing: YunBoWuXing,
    val ganGuanXi: List<YunBoGanGuanXi>,
    /** 干支同柱之旺化：干生其坐支而坐支当令——干被旺化（例三：乙木在局中被巳火旺化）；无则空 */
    val huaNotes: List<String>,
    /** 日柱旬空，如「日柱癸未属甲戌旬——旬空申酉」 */
    val xunKongNote: String,
    /** 四支类象（第二章·十二地支·三、四）：如「年支子：耳·膀胱、三焦」 */
    val zhiLeiXiang: List<String>,
    /** 大运判读（无大运时为空；只列事实，不下吉凶） */
    val yuns: List<YunBoYun>,
    /** 综合小结（只述阴阳之平衡消长与五行之太过，不作格局用神、运断吉凶之断） */
    val duanYu: String,
    /** 校准注记 */
    val note: String,
)
