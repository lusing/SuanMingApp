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
 * 五态强弱之序见 [rank]（旺＞相＞囚＞休＞死——第七章·八）；枚举之序（旺相休囚死）为讲义叙述之序。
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
    ;

    /**
     * 五态强弱之序（0 最强）：旺＞相＞囚＞休＞死——据第七章·八「分析日元与月令的生克关系时，衰旺的程度分别为生于官杀月、
     * 依次为生于伤食月、生于财（才）月，生于印比月最旺」（克令者囚 强于 生令者休）。
     */
    val rank: Int
        get() = when (this) {
            WANG -> 0
            XIANG -> 1
            QIU -> 2
            XIU -> 3
            SI -> 4
        }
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

    /** 生我之类（财生官杀、官杀生印枭、印枭生比劫、比劫生食伤、食伤生财）——我之所泄：局中无此类，则生我者无泄（第十章三节·六亲作用论五） */
    val shengZhe: YunBoShiShenLei get() = entries[(ordinal + 4) % 5]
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
    /** 运支与命局之支之合、冲、刑（第二章·地支作用）；无则空 */
    val yunZhiNotes: List<String>,
    /** 本运十年中，流年支与命局之支（并运支）成合、冲、刑、三合、三会之年；无则空 */
    val liuNianZhiNotes: List<String>,
    /** 运干之于命局之干：克、生、泄（命局之干生运干）、帮（第十章·四）；合、冲见 heNote、chongNote；无则空 */
    val yunGanNotes: List<String> = emptyList(),
    /** 本运十年中，流年干之于命局之干：克、生、泄、帮之年；合、冲见 liuNianNotes；无则空 */
    val liuNianGanNotes: List<String> = emptyList(),
    /** 运支之于命局之支：克、生、泄、帮（第十章·四）；已列合、冲、刑、三合、三会之对不重出；无则空 */
    val yunZhiShengKeNotes: List<String> = emptyList(),
    /** 本运十年中，流年支之于命局之支：克、生、泄、帮之年；已列合、冲、刑、三合、三会之对不重出；无则空 */
    val liuNianZhiShengKeNotes: List<String> = emptyList(),
    /** 命局之干支来到大运上（第十章三节四「戊午即是命局中的日干、日支来到大运上」）；运干支皆不在命局则空 */
    val laiYunNote: String = "",
    /** 本运十年中，命局之干支来到流年上之年；无则空 */
    val liuNianLaiYunNotes: List<String> = emptyList(),
    /** 本运十年中，流年干支与大运干支之间之作用（冲、合、刑、克、生、泄、帮——第十章三节七「亥水被巳火冲」）；无则空 */
    val liuNianDuiYunNotes: List<String> = emptyList(),
    /**
     * 运支空亡之注（第十章四节·一（一）4、6）：运支与局中空亡之月支、时支相同者——「月支、时支为空时则大运支亦空」；
     * 运支虽在旬空而与彼不同者——「大运支出现空亡不为空」（运支即命局年支者并记「年支不以空亡论，运支亦不空」——
     * 空亡填实法则例2「年支午火虽空但在年支不为空，运支午火即是年支午火也不为空」）；皆不然为空串
     */
    val yunKongNote: String = "",
    /**
     * 本运十年中之空亡填实之年（同节 5「大运支，命局中月支，时支空亡时逢流年刑、冲、合后应与正常的作用关系论」）——
     * 流年支与空亡之月支／时支（并空亡之运支）成合、冲、刑，或流年支即其支者；只列其年与所成之关系，吉凶不判；无则空
     */
    val tianShiNotes: List<String> = emptyList(),
    /**
     * 力量的转换规律（第十章四节·五例3 绥凌管某「申巳作用与庚乙作用都是从命局中的相互作用变成单向作用时力量会加强。
     * 我把这种方法叫力量的转换规律」）：本运之运干、运支有为命局之干支者（来到大运上——三节四），其与命局他字之相互作用
     * （干之相合互绊、相冲；支之合绊、相冲、互刑——两方俱损）变为单向作用（命局不回头作用大运——第二节·三），力量加强；
     * 只列事实，吉凶不判；无则空
     */
    val zhuanHuanNotes: List<String> = emptyList(),
    /** 本运十年中，流年之干、支有为命局之干支者之同上诸条（前缀「年干支：」）；无则空 */
    val liuNianZhuanHuanNotes: List<String> = emptyList(),
    /**
     * 社会规律（第十章四节·十一 2～4）：命局为自身环境，大运流年为社会环境；命局之干支来到大运流年上即人离开家来到社会上——
     * 在局中受制者被制力减轻、受生者被生力减轻（「千万不能理解成家里人不管了……远水解不了近火」）；局中旺者可变弱、弱者可变旺
     * （「旺衰是由命局决定的」）。本运之运干、运支有为命局之干支者，记其在局中所受之制、所得之生与季令之地；无则空。
     */
    val sheHuiNotes: List<String> = emptyList(),
    /** 本运十年中，流年之干、支有为命局之干支者之同上诸条（前缀「年干支：」）；无则空 */
    val liuNianSheHuiNotes: List<String> = emptyList(),
)

/**
 * 流月判读——只列事实，不下吉凶（第十章四节·（十七）浅谈流月：「断流月是八字预测中不可却少的一相技术，也是把事情详细断到月份的
 * 重要依据」「流月的断法与流年有很大的相同之处」）。流月以节令定（正月建寅——立春交节起，逐节而换），月干依流年之干五虎遁；
 * 其干支之于命局之干支、大运之干支、流年之干支的作用，法同流年（合、冲、刑、克、生、泄、帮）。
 * 空亡填实、社会规律、力量的转换诸法讲义唯言流年——流月不列（待师示）。
 */
data class YunBoLiuYue(
    /** 月名——正月…十二月（节气月） */
    val ming: String,
    /** 月支之名，如「寅月」 */
    val zhiMing: String,
    /** 月柱干支，如「丙寅」 */
    val yueZhu: String,
    /** 交节之起讫，如「立春 02-04 04:27 ～ 惊蛰 03-05 22:36」 */
    val qiZhi: String,
    /** 流月干与命局之干五合（运岁与命局之五合，相化有极严格条件）；无则空串 */
    val heNote: String,
    /** 流月干与命局之干相冲（旺者减力小、弱者减力大）；无则空串 */
    val chongNote: String,
    /** 流月干之于命局之干：克、生、泄（命局之干生流月干）、帮；无则空 */
    val ganNotes: List<String>,
    /** 流月支之于命局之支：合（六合、半合）、冲、刑、三合、三会（并大运支、流年支）；无则空 */
    val zhiNotes: List<String>,
    /** 流月支之于命局之支：克、生、泄、帮（已列合冲刑之对不重出）；无则空 */
    val zhiShengKeNotes: List<String>,
    /** 命局之干支来到流月上（流月之干、支有与命局相同者——分干支论）；无则空串 */
    val laiYueNote: String,
    /** 流月干支与大运干支之间之作用（冲、合、刑、克、生、泄、帮——法同流年之于大运）；该年不在大运之内则空 */
    val duiYunNotes: List<String>,
    /** 流月干支与流年干支之间之作用（冲、合、刑、克、生、泄、帮）；无则空 */
    val duiNianNotes: List<String>,
)

/** 地支作用之类型（第二章·地支作用 1～9） */
enum class YunBoZhiYongType(val chinese: String) {
    /** 相生（含寅巳、子卯在命局中「论生不论刑」） */
    SHENG("相生"),
    KE("相克"),
    FAN_KE("反克"),
    /** 辰丑泄火（晦火）——第六章·5「辰丑土之中藏水不克水，泄火」；例七「丑土晦巳火」 */
    HUI_HUO("泄火"),
    /** 六合——合而不化，合绊 */
    LIU_HE("六合合绊"),
    /** 生地半合／墓地半合 */
    BAN_HE("半合"),
    CHONG("相冲"),
    XING("相刑"),
    /** 相害——「意义不是很大，但有时必须以害论」，只列不计增减 */
    HAI("相害"),
}

/** 原局地支作用之一条 */
data class YunBoZhiYong(
    val type: YunBoZhiYongType,
    /** 如「月支寅—日支丑」 */
    val pair: String,
    /** 如「月支寅克日支丑·力小（异性相克力小）」 */
    val text: String,
    /** 对各支之增减，如「日支丑受克」「时支午减力」 */
    val effects: List<String>,
)

/** 一支在原局之力度（力度簿） */
data class YunBoZhiLiDu(
    /** 年支／月支／日支／时支 */
    val label: String,
    val branch: EarthlyBranch,
    val element: Element,
    /** 以令定 */
    val state: WangXiang,
    /** 得生增力之次数 */
    val zeng: Int,
    /** 受制之次数——被克、被冲、互刑、合绊减力、被泄火（师所谓「受伤一次」「二次受制」；第七章「月令一次受制」） */
    val zhi: Int,
    /** 因生他支而泄之次数（生者泄——不列于「受制」，别计） */
    val xie: Int,
    val events: List<String>,
) {
    /** 「不受制」「受制一次」「二次受制」「三次受制」…… */
    val zhiZhi: String
        get() = when (zhi) {
            0 -> "不受制"
            1 -> "受制一次"
            2 -> "二次受制"
            3 -> "三次受制"
            4 -> "四次受制"
            else -> "${zhi}次受制"
        }
}

/** 云博道家八字分析总结果 */
data class YunBoResult(
    /** 口径说明（模块页眉展示） */
    val kouJing: String,
    /** 排盘口径注（第三章·子时为日的分界线）：生于 23 时之后者云博以次日之日柱论——此注说明与排盘引擎之别；非此时段为空串 */
    val paiPanNote: String,
    /**
     * 日主旺衰之师授判语（第六章·2；第七章·一～七）——生于财官杀伤食月以弱论（月令不帮扶而受制者，日主有坐下之根、
     * 或令生印星而印星生身则以旺论，否则仍以弱论）；生于印枭比劫月：月令不受制则日干以旺论，一次受制为互伤应占50%属旺、
     * 二次应小于50%身弱、三次月令之力小于30%身弱；月支空亡以年支为令，年支一次受制时应小于50%；阳干墓月弱；
     * 辰丑之于戊己土不以比劫论（第六章·4）、未戌之于庚辛金不以印论；制神皆受伤则不任制。
     */
    val wangShuaiNote: String,
    /** 旺衰之结论字：身弱／身旺（「待决」之途——阴干生于墓月而月令受制者——自第十一章一节一例2「乙木日元生于未月弱」起以弱论，不复出） */
    val wangShuai: String,
    /**
     * 日支之力之注（第七章·四「日支二次受制时，日支之力尽失」；七「并非……日支二次受制就无力」）——
     * 日支在局中受伤二次（受制并泄）者出注；否则为空串。
     */
    val riZhiNote: String,
    /**
     * 逐字衰旺之度（第七章·八）：「分析日元与月令的生克关系时，衰旺的程度分别为生于官杀月、依次为生于伤食月、生于财（才）月，
     * 生于印比月最旺。其余干支分析衰旺时也同日元一样分析，与日元为平等的」——首行为总说，次行为日主，末行为八字逐字。
     */
    val wangDuNotes: List<String>,
    /**
     * 用神忌神（第八章·一）：「用神，身旺格或从弱格：那么抑制日元旺的财、官、伤为用神，身弱格或从强格：那么扶持日元的印枭、
     * 比劫为用神」——首行为断语（从格之判待授，只注其反向），后二行为局中扶（印比）、抑（财官伤）两组之字（身旺格互换），
     * 另列组（辰丑之于戊己、未戌之于庚辛——名比劫印枭而不帮扶）有则第四行；旺衰待决者断语两存之。
     */
    val yongShenNotes: List<String>,
    /**
     * 病药取用（第九章·第一节 扶抑格 1～5）：「确立了日元旺衰，还要看日元之所以旺是因为印旺而生日元……还是因为比劫旺，
     * 而帮扶日元……日元之所以是弱，是因为命局中官杀旺而克身所致，还是因为食伤旺而泄身所致，或是因为财多身弱」——
     * 旺：病在印取财星（无财则官杀或食伤）、病在比劫取官杀（无官杀则食神或财星）；
     * 弱：病在官杀取印星、病在食伤取印星（无印则比劫）、病在财取比劫（无比劫则印星）；多寡相当者两存之；
     * 旺衰待决者为空串。
     */
    val bingYaoNote: String,
    /**
     * 局中所无之十神（第十章·第三节·六亲作用论 四、五）：「看命局中最需要的是什么，最忌的是什么，此干支出不出现在命局中」
     * 「分析八字对局中没有的干支不但看对命局的生克作用，也同样分析泄耗作用」——局中无某类之字，则记其所能起而未起之三作用：
     * 克（其所克之类）、泄（生之者为之所泄——例9「局中无官泄财」、例8「财不泄戊己土伤食」）、生（其所生之类）。
     * 只列事实——孰为最需、孰为最忌、应吉应凶，其法未授。首行为总说，其后每缺一类一行；局中五类俱全者为空。
     * 以天干＋地支本气计（藏干不计）。
     */
    val queShiNotes: List<String> = emptyList(),
    /**
     * 六亲取法——讲义已授者：父母（第十一章·第一节 父母，明文）：「测算父母在八字中是以偏财为父，正印为母。无偏财正财亦为父，
     * 无正印偏印亦为母，正财为继父，偏印也为继母或干妈」；「财、印在命局中为用逢生或旺相吉，衰弱或逢制凶；为忌神衰弱或受制主吉，
     * 逢生或旺时主凶。具体当应何吉或当应何凶，须视命局组合而定」——列父母星之字（以天干＋地支本气计，藏干不计）与其为用神、忌神
     * （依格局）、在局中之得失、季令之地。只列事实——父母之富贵贫贱吉凶寿夭不判。首行为明文总说，次行父，三行母。
     * 兄弟姐妹（第十一章·第二节 兄弟姐妹，明文）：「测算兄弟姐妹，在命局中看比肩劫财。比肩为同性，劫财为异性。看同事，朋友，同学也是
     * 从命局中的比肩劫财来论。」「简单归纳为一句话看命局中比肩劫财所启的作用大小及好坏作用而断」——末行列比肩、劫财之字与其为用神、忌神、
     * 内外、得失、季令之地（所应兄弟抑姐妹，讲义二例不一——一例1 比肩为兄弟、劫财为姐妹，二之例〔乾〕以劫财〔月令申金〕为兄弟；待师示）；手足之数与吉凶不判。
     */
    val liuQinNotes: List<String> = emptyList(),
    /**
     * 格局（第九章）：从弱格·从财／从官杀／从食伤（从儿）、从强格·从印／从比、身弱格（扶抑）、身旺格（扶抑）、待决——
     * 从格之判为【基线】（判法见 [geJuNotes] 首行），师断从格者尚有与引擎不合者，详见存档。
     */
    val geJu: String,
    /**
     * 格局之判语（第九章·一 扶抑格、二 从格）：首行为结论与判法，次行为从格之用神忌神与取象（扶抑格无次行）。
     */
    val geJuNotes: List<String>,
    /**
     * 化格之注（第九章·三）：「化格是对日元而言，日元与月干合化，日元与时干合化，论化格。年干与月干，地支无论何支与何支，
     * 不论是否合化，概不以化格论」「合而不化不算化格」——合化之特定条件待师授，引擎只注不入格；无相合者空串。
     */
    val huaGeNote: String,
    /** 根气之注（第六章·3、9）：丙戌丁未壬辰癸丑通根身库、戊戌坐支墓通根；无则空串 */
    val genJiNote: String,
    /** 四墓库之论（第六章·已授者唯「甲乙木见辰戌丑未均论财」）：如「日支未——见甲乙木均论财（未土不为甲木之根）」；余日主待师传 */
    val muKuNotes: List<String>,
    /** 日主之性 */
    val dayMaster: YunBoGanXing,
    val yinYang: YunBoYinYang,
    val wuXing: YunBoWuXing,
    val ganGuanXi: List<YunBoGanGuanXi>,
    /** 干支同柱之化泄（生者被泄）：干生其坐支——坐支当令曰干被旺化（例三）、非令曰化泄（例二十一）、火坐辰丑曰晦伤；支生干则支被化泄；无则空 */
    val huaNotes: List<String>,
    /** 相邻二干相生者，生者被化泄（第八章·三例 1「月干丁火被年干戊土化泄」；五例 2「癸水泄庚金」）；无则空 */
    val ganHuaNotes: List<String>,
    /** 日柱旬空，如「日柱癸未属甲戌旬——旬空申酉」；月支空亡者并记「以年支为令」 */
    val xunKongNote: String,
    /**
     * 空亡填实法则（第十章四节·一（一）1～8）之落在本局者：年支虽在旬空而不以空亡论（1——年支为太岁，太岁不能空）、
     * 月支空亡（2「等于没有，日元的旺衰以年支来确定……看成弱即可」、7）、时支空亡（3「分析旺衰时不予考虑……看成弱即可」）各一行，
     * 有空亡之支者末述其义用：空则不作用于人，逢流年刑、冲、合则填实（5）、大运支不空而与空亡之月支时支相同者亦空（4、6）、
     * 断事时必需考虑（8）。只列事实——吉凶与断事之法未授，不判。局中月支、时支、年支皆不在旬空者为空。
     */
    val kongWangNotes: List<String> = emptyList(),
    /** 四支类象（第二章·十二地支·三、四）：如「年支子：耳·膀胱、三焦」 */
    val zhiLeiXiang: List<String>,
    /** 原局地支作用（第二章·地支作用）：六合合绊／半合／冲／刑／生克／晦火／害 */
    val zhiYong: List<YunBoZhiYong>,
    /** 四支力度簿：各支得生、受制之次数与由来 */
    val zhiLiDu: List<YunBoZhiLiDu>,
    /**
     * 作用之力之注（第十章四节·（十三）论生、克、冲、合、刑、泄）：「有人说合的力量最大，云博认为此说法不够正确」「合绊只是暂时被制不能发挥原有的作用，
     * 但应有作用力」「生、克、冲、合、刑、泄在相同的命局中力量是不一样的，它们与命局的作用无法去衡量谁的力量大，谁的力量小，力量大小是由命局本身决定的」——
     * 天干作用、地支作用诸条之力大、力小唯别同性、异性（第二章），孰重孰轻视命局本身而定；一对支兼具数种关系时唯取其一列之（合先于冲、冲先于刑、
     * 刑先生克），是列条之序、非力量之序。只列师语，不排其序，吉凶不判。
     */
    val zuoYongLiNote: String,
    /** 同柱干支之克（第六章·7、9「天干作用地支」）：干克支、支克干、未戌藏火克金干 */
    val tongZhuNotes: List<String>,
    /** 起运前诸流年之支与命局之支之合、冲、刑、三合、三会（例十七「壬戌年命主尚未行大运，戌土冲时支辰土」） */
    val qiYunQianLiuNianZhi: List<String>,
    /** 起运前诸流年之干与命局之干之合、冲、克、生、泄、帮（第十章二节·七例3「癸水官星直接克日元丙火绊戊土」）；无则空 */
    val qiYunQianLiuNianGan: List<String> = emptyList(),
    /** 起运前诸流年中，流年支刑、冲、合局中空亡之月支／时支（或流年支即其支）之年——空亡填实（第十章四节·一（一）5）；无则空 */
    val qiYunQianTianShi: List<String> = emptyList(),
    /** 大运判读（无大运时为空；只列事实，不下吉凶） */
    val yuns: List<YunBoYun>,
    /** 综合小结（只述阴阳之平衡消长与五行之太过，不作格局用神、运断吉凶之断） */
    val duanYu: String,
    /** 校准注记 */
    val note: String,
)
