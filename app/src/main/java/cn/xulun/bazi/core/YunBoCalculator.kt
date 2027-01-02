package cn.xulun.bazi.core

import cn.xulun.bazi.model.BaziResult
import cn.xulun.bazi.model.DaYun
import cn.xulun.bazi.model.DaYunInfo
import cn.xulun.bazi.model.EarthlyBranch
import cn.xulun.bazi.model.Element
import cn.xulun.bazi.model.Gender
import cn.xulun.bazi.model.HeavenlyStem
import cn.xulun.bazi.model.LiuNian
import cn.xulun.bazi.model.Pillar
import cn.xulun.bazi.model.PillarBranchLabels
import cn.xulun.bazi.model.PillarStemLabels
import cn.xulun.bazi.model.WangXiang
import cn.xulun.bazi.model.WuJi
import cn.xulun.bazi.model.YinYang
import cn.xulun.bazi.model.YunBoGanGuanXi
import cn.xulun.bazi.model.YunBoGanXing
import cn.xulun.bazi.model.YunBoLiuYue
import cn.xulun.bazi.model.YunBoResult
import cn.xulun.bazi.model.YunBoShiHeng
import cn.xulun.bazi.model.YunBoShiShenLei
import cn.xulun.bazi.model.YunBoShiHengType
import cn.xulun.bazi.model.YunBoWuXing
import cn.xulun.bazi.model.YunBoWuXingItem
import cn.xulun.bazi.model.YunBoYinYang
import cn.xulun.bazi.model.YunBoYinYangTai
import cn.xulun.bazi.model.YunBoYun
import cn.xulun.bazi.model.YunBoYunShi
import cn.xulun.bazi.model.YunBoZhiLiDu
import cn.xulun.bazi.model.YunBoZhiYong
import cn.xulun.bazi.model.YunBoZi
import cn.xulun.bazi.model.branchHiddenStems
import cn.xulun.bazi.model.tenGodOfBranch
import cn.xulun.bazi.model.tenGodOfStem
import java.lang.Math.floorMod
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * 云博道家八字分析引擎。讲义存档见 `.yunbo-reference.md`
 * （已落地：第一章 阴阳五行——阴阳观念四则／五行之性·相生·相克·旺相休囚死·亢乘；
 * 第二章 天干地支——十天干之性及人体脏腑之配／天干相生·相克反克·五合互绊·四冲／十二地支之阴阳五行与干土湿土·藏干／
 * 地支作用 1～9（力度簿，见 [YunBoDiZhi]）；
 * 第三章 推算八字——排盘口径（子时为日的分界线）；
 * 第四章 排大运及流年、第五章 十神——十神五类之定义、生克、代表；
 * 第六章 辰戌丑未四墓库 1～10；第七章 旺衰判断·一～九——令之帮扶与否、月令受制之数、月支空亡以年支为令、日支之力、
 * 坐下之根与印星生身、制神受伤则不任制、衰旺之度；第八章 用神忌神·一～六——身旺格或从弱格用财官伤忌印比、身弱格或从强格用印比忌财官伤；相邻二干相生者生者被化泄；
 * 第九章 八字分格·第一节 扶抑格——病药取用五则；第二节 从格——从弱（从财／从官杀／从食伤）、从强（从印／从比）之判【基线】；第三节 化格——只注不入格）。
 *
 * 口径总纲（第一章第一节·三）：「评判一个命局的好坏优劣，主要就是看其阴阳五行是否平衡」——
 * 本引擎只述阴阳之平衡消长、五行之旺衰与太过（反生为克／反克／亢乘）、干支之作用、日主之旺衰，
 * 格局（从旺、从弱）之判、用神、运断吉凶师未授，不作其断——大运只列阴阳消长、旺相休囚死、运岁干支与命局合冲刑之事实。
 *
 * 基线参数（阴阳平衡带、太过倍率、亢乘字数）师未明示量化口径——凡与事实冲突，以事实为准打补丁。
 * 带有事实的案例须同时走老引擎（传统综合引擎）分析对照（见 YunBoAnLiTest）。
 * 本模块独立于老引擎与盲派金镖门，只用基础排盘模型（干支五行），不调用二者任何计算器。
 */
object YunBoCalculator {

    // ── 基线参数（待案例校准） ──
    /**
     * 阴阳以阳数占比定（八字本字计、藏干不计）。六十甲子阳干必配阳支，故阳数必为偶——
     * 八字只有 4:4／6:2、2:6／8:0、0:8 三档之别。占比落于此闭区间＝阴阳平衡（八字 4:4；连运干支十字 4:6～6:4）
     */
    const val PING_HENG_LOW = 0.375
    const val PING_HENG_HIGH = 0.625
    /** 出平衡带而未越此界＝阳盛阴衰／阴盛阳衰（八字 2:6～6:2）；越界＝纯阳／纯阴（八字 8:0、0:8；连运 8:2 以上） */
    const val JI_LOW = 0.25
    const val JI_HIGH = 0.75
    /**
     * 太过倍率（五行、天干同此）：反生为克＝母字数≥此倍×子字数；反克＝被克者字数≥此倍×克者字数；
     * 且前者之季令不弱于后者（旺＞相＞休＞囚＞死之序）——讲义反生为克五句皆曰「多」故以字数论，
     * 反克五句曰「坚／重／旺」故加季令之门：季令弱者虽多不为太过。
     */
    const val TAI_GUO_COUNT_RATIO = 3
    /** 亢乘：当令一行字数≥此值＝亢极太过 */
    const val KANG_CHENG_MIN_COUNT = 5

    /**
     * 作用之力之注（第十章四节·（十三）论生、克、冲、合、刑、泄——明文）：师驳「合的力量最大」之说——「生、克、冲、合、刑、泄在相同的命局中力量是不一样的，
     * 它们与命局的作用无法去衡量谁的力量大，谁的力量小，力量大小是由命局本身决定的」；「合绊只是暂时被制不能发挥原有的作用，但应有作用力」
     * （其例 毛某 癸巳 甲子 丁酉 甲辰——局中甲木为用神而甚旺，己运己年合绊甲木而应大吉，丙运丙年泄之则去世）。故天干、地支作用诸条唯记同性、异性之力大力小
     * （第二章），不于生、克、冲、合、刑、泄之间排其序；一对支兼具数种关系时唯取其一列之，是列条之序、非力量之序。只列师语，吉凶不判。
     */
    const val ZUO_YONG_LI_NOTE = "第十章四节·（十三）论生、克、冲、合、刑、泄：「有人说合的力量最大，云博认为此说法不够正确」「合绊只是暂时被制不能发挥原有的作用，" +
        "但应有作用力」「生、克、冲、合、刑、泄在相同的命局中力量是不一样的，它们与命局的作用无法去衡量谁的力量大，谁的力量小，力量大小是由命局本身决定的」——" +
        "上列诸条之力大、力小唯别同性、异性（第二章），孰重孰轻视命局本身而定；一对支兼具数种关系时唯取其一列之（合先于冲、冲先于刑、刑先生克），" +
        "是列条之序、非力量之序；只列师语，不排其序，吉凶不判"

    // ── 关系表 ──
    /**
     * 十天干之性（第二章·一）——名与性皆录讲义原文（「城恒」「田园只土」「温制柔」原文如此，疑讹待师示）；
     * 人体、脏腑之配见第二章·天干作用·5、6（「庚为盘」原文如此，疑讹待师示）。
     */
    val GAN_XING: Map<HeavenlyStem, YunBoGanXing> = mapOf(
        HeavenlyStem.JIA to YunBoGanXing(HeavenlyStem.JIA, "大林之木", "有参天之势，其性质坚硬，栋梁之材", YinYang.YANG, Element.WOOD, "东方", "头", "胆"),
        HeavenlyStem.YI to YunBoGanXing(HeavenlyStem.YI, "花卉之木", "有娇艳大地之美，其性柔质软，情满人间", YinYang.YIN, Element.WOOD, "东方", "肩", "肝"),
        HeavenlyStem.BING to YunBoGanXing(HeavenlyStem.BING, "太阳之火", "有光明天地之功，其性猛烈，欺霜傲雪，普照万物", YinYang.YANG, Element.FIRE, "南方", "额", "小肠"),
        HeavenlyStem.DING to YunBoGanXing(HeavenlyStem.DING, "灯光之火", "有照千家万户之功，其性柔弱", YinYang.YIN, Element.FIRE, "南方", "齿舌", "心"),
        HeavenlyStem.WU to YunBoGanXing(HeavenlyStem.WU, "城恒之土", "为万物之司命，其性高昂，质硬而向阳，生育万物", YinYang.YANG, Element.EARTH, "中央", "鼻面", "胃"),
        HeavenlyStem.JI to YunBoGanXing(HeavenlyStem.JI, "田园只土", "有培木止水之能，其性湿质软，低洼向阴，造福人间", YinYang.YIN, Element.EARTH, "中央", "鼻面", "脾"),
        HeavenlyStem.GENG to YunBoGanXing(HeavenlyStem.GENG, "刀剑之金", "有刚健肃杀之力，其性刚质硬", YinYang.YANG, Element.METAL, "西方", "盘", "大肠"),
        HeavenlyStem.XIN to YunBoGanXing(HeavenlyStem.XIN, "首饰之金", "有镶嵌装饰之用，其性柔软质润", YinYang.YIN, Element.METAL, "西方", "胸", "肺"),
        HeavenlyStem.REN to YunBoGanXing(HeavenlyStem.REN, "江河之水", "周流而不息，其性猛烈，奔流向前", YinYang.YANG, Element.WATER, "北方", "胫", "膀胱"),
        HeavenlyStem.GUI to YunBoGanXing(HeavenlyStem.GUI, "雨露之水", "资生万物，其性温制柔", YinYang.YIN, Element.WATER, "北方", "足", "肾"),
    )

    /** 干土（第二章·二·十二地支）：未戌为干土（其中藏火），辰丑为湿土（其中含水） */
    fun ganTu(branch: EarthlyBranch): Boolean = branch == EarthlyBranch.WEI || branch == EarthlyBranch.XU

    /** 五行之墓库（阳干生于墓月皆以弱论）：木墓未、火墓戌、土墓戌、金墓丑、水墓辰 */
    private val MU_KU: Map<Element, EarthlyBranch> = mapOf(
        Element.WOOD to EarthlyBranch.WEI,
        Element.FIRE to EarthlyBranch.XU,
        Element.EARTH to EarthlyBranch.XU,
        Element.METAL to EarthlyBranch.CHOU,
        Element.WATER to EarthlyBranch.CHEN,
    )

    /**
     * 阳干生于墓月皆以弱论（日主旺衰章·2）：「甲木生于未月、丙戊土生于戌月、庚金生于丑月、壬水生于辰月。
     * 月令为墓说明此干的状态为弱。」——阴干不入。
     */
    fun shengYuMuYue(dayStem: HeavenlyStem, monthBranch: EarthlyBranch): Boolean =
        dayStem.yang && MU_KU.getValue(dayStem.element) == monthBranch

    /** 五行 [el] 之墓库支：木未、火戌、土戌、金丑、水辰 */
    fun muKuOf(el: Element): EarthlyBranch = MU_KU.getValue(el)

    /** 十二地支配身体（第二章·十二地支·三）——照录原文 */
    val ZHI_SHEN_TI: Map<EarthlyBranch, String> = mapOf(
        EarthlyBranch.ZI to "耳", EarthlyBranch.CHOU to "胞肚", EarthlyBranch.YIN to "手", EarthlyBranch.MAO to "指",
        EarthlyBranch.CHEN to "肩、胸", EarthlyBranch.SI to "面、咽喉", EarthlyBranch.WU to "眼", EarthlyBranch.WEI to "脊梁",
        EarthlyBranch.SHEN to "经络", EarthlyBranch.YOU to "精血", EarthlyBranch.XU to "命门、足", EarthlyBranch.HAI to "头",
    )

    /** 十二地支配脏腑（第二章·十二地支·四）——照录原文 */
    val ZHI_ZANG_FU: Map<EarthlyBranch, String> = mapOf(
        EarthlyBranch.ZI to "膀胱、三焦", EarthlyBranch.CHOU to "脾", EarthlyBranch.YIN to "胆", EarthlyBranch.MAO to "肝",
        EarthlyBranch.CHEN to "胃", EarthlyBranch.SI to "心", EarthlyBranch.WU to "小肠", EarthlyBranch.WEI to "脾",
        EarthlyBranch.SHEN to "大肠", EarthlyBranch.YOU to "肺", EarthlyBranch.XU to "胃", EarthlyBranch.HAI to "肾、心包",
    )

    /** 天干五合之一组（第二章·天干作用·3） */
    private class WuHe(val first: HeavenlyStem, val second: HeavenlyStem, val hua: Element, val heShu: String) {
        /** 正序之合名，如「甲己」 */
        val name: String get() = "${first.chinese}${second.chinese}"
    }

    /** 天干五合：甲己合化土（一六）／乙庚合化金（二七）／丙辛合化水（三八）／丁壬合化木（四九）／戊癸合化火（五十） */
    private val WU_HE_LIST = listOf(
        WuHe(HeavenlyStem.JIA, HeavenlyStem.JI, Element.EARTH, "一六之合"),
        WuHe(HeavenlyStem.YI, HeavenlyStem.GENG, Element.METAL, "二七之合"),
        WuHe(HeavenlyStem.BING, HeavenlyStem.XIN, Element.WATER, "三八之合"),
        WuHe(HeavenlyStem.DING, HeavenlyStem.REN, Element.WOOD, "四九之合"),
        WuHe(HeavenlyStem.WU, HeavenlyStem.GUI, Element.FIRE, "五十之合"),
    )

    /** 干 →（所合之干，所属之合）——正逆皆可查 */
    private val WU_HE: Map<HeavenlyStem, Pair<HeavenlyStem, WuHe>> =
        WU_HE_LIST.flatMap { listOf(it.first to (it.second to it), it.second to (it.first to it)) }.toMap()

    /** 天干四冲（第二章·天干作用·4）：甲庚／乙辛／丙壬／丁癸——干 → 所冲之干，正逆皆可查 */
    private val TIAN_GAN_CHONG: Map<HeavenlyStem, HeavenlyStem> = listOf(
        HeavenlyStem.JIA to HeavenlyStem.GENG,
        HeavenlyStem.YI to HeavenlyStem.XIN,
        HeavenlyStem.BING to HeavenlyStem.REN,
        HeavenlyStem.DING to HeavenlyStem.GUI,
    ).flatMap { listOf(it, it.second to it.first) }.toMap()

    /** 反生为克五句（第一章第二节·三）：母 →（子，断语） */
    private val FAN_SHENG_KE: Map<Element, Pair<Element, String>> = mapOf(
        Element.EARTH to (Element.METAL to "土多金埋"),
        Element.FIRE to (Element.EARTH to "火多土焦"),
        Element.WOOD to (Element.FIRE to "木多火塞"),
        Element.WATER to (Element.WOOD to "水多木漂"),
        Element.METAL to (Element.WATER to "金多水浊"),
    )

    /** 反克五句（第一章第二节·四）：克者 →（被克者，断语） */
    private val FAN_KE: Map<Element, Pair<Element, String>> = mapOf(
        Element.METAL to (Element.WOOD to "木坚金缺"),
        Element.WOOD to (Element.EARTH to "土重木折"),
        Element.EARTH to (Element.WATER to "水多土荡"),
        Element.WATER to (Element.FIRE to "火旺水乾"),
        Element.FIRE to (Element.METAL to "金多火熄"),
    )

    // ── 基础换算 ──

    /** 月支所属之季：寅卯春／巳午夏／申酉秋／亥子冬／辰戌丑未四季（土旺于四季之月） */
    fun wuJiOf(branch: EarthlyBranch): WuJi = when (branch) {
        EarthlyBranch.YIN, EarthlyBranch.MAO -> WuJi.CHUN
        EarthlyBranch.SI, EarthlyBranch.WU -> WuJi.XIA
        EarthlyBranch.SHEN, EarthlyBranch.YOU -> WuJi.QIU
        EarthlyBranch.HAI, EarthlyBranch.ZI -> WuJi.DONG
        else -> WuJi.SI_JI
    }

    /** 旺相休囚死（第一章第二节·五）：当令者旺，今生者相，生令者休，克令者囚，令克者死 */
    fun stateOf(el: Element, ling: Element): WangXiang = when {
        el == ling -> WangXiang.WANG
        ling.generates == el -> WangXiang.XIANG
        el.generates == ling -> WangXiang.XIU
        el.controls == ling -> WangXiang.QIU
        else -> WangXiang.SI
    }

    fun yinYangOf(stem: HeavenlyStem): YinYang = if (stem.yang) YinYang.YANG else YinYang.YIN

    /** 地支之阴阳（第二章·二·十二地支）：阳支子寅辰午申戌，阴支丑卯巳未酉亥 */
    fun yinYangOf(branch: EarthlyBranch): YinYang =
        if (branch.ordinal % 2 == 0) YinYang.YANG else YinYang.YIN

    /** 阴阳态势：以阳数占比定——平衡带内＝平衡；出带未越界＝阳盛阴衰／阴盛阳衰；越界＝阳极／阴极 */
    fun taiOf(yang: Int, total: Int): YunBoYinYangTai {
        val p = yang.toDouble() / total
        return when {
            p > JI_HIGH -> YunBoYinYangTai.YANG_JI
            p < JI_LOW -> YunBoYinYangTai.YIN_JI
            p > PING_HENG_HIGH -> YunBoYinYangTai.YANG_SHENG_YIN_SHUAI
            p < PING_HENG_LOW -> YunBoYinYangTai.YIN_SHENG_YANG_SHUAI
            else -> YunBoYinYangTai.PING_HENG
        }
    }

    /** 五行 [el] 对日主 [dayEl] 所属之十神五类（第五章·十神）：克我者官杀、生我者印枭、同我者比劫、我生者食伤、我克者财 */
    fun shiShenLeiOf(dayEl: Element, el: Element): YunBoShiShenLei = when {
        el == dayEl -> YunBoShiShenLei.BI_JIE
        dayEl.generates == el -> YunBoShiShenLei.SHI_SHANG
        dayEl.controls == el -> YunBoShiShenLei.CAI
        el.generates == dayEl -> YunBoShiShenLei.YIN_XIAO
        else -> YunBoShiShenLei.GUAN_SHA
    }

    /**
     * 衰旺之度（第七章·八）：「分析日元与月令的生克关系时，衰旺的程度分别为生于官杀月、依次为生于伤食月、生于财（才）月，
     * 生于印比月最旺。其余干支分析衰旺时也同日元一样分析，与日元为平等的」——以令为 [lingEl]、以所论之字 [el] 为「日主」：
     * 0 最衰（生于官杀月）、1 次衰（伤食月）、2 又次（财月）、3 最旺（印比月）。
     */
    fun shuaiWangDu(el: Element, lingEl: Element): Int = when (shiShenLeiOf(el, lingEl)) {
        YunBoShiShenLei.GUAN_SHA -> 0
        YunBoShiShenLei.SHI_SHANG -> 1
        YunBoShiShenLei.CAI -> 2
        else -> 3
    }

    private val WANG_DU_LEI = listOf("官杀", "伤食", "财", "印比")
    private val WANG_DU_MING = listOf("最衰", "次衰", "又次", "最旺")

    /**
     * 逐字衰旺之度（第七章·八）：日主与八字逐字皆以令论——「其余干支分析衰旺时也同日元一样分析，与日元为平等的」。
     * 返回（总说，日主之度，逐字之度）。
     */
    private fun wangDuNotes(bazi: BaziResult): List<String> {
        val ling = lingOf(bazi)
        val day = bazi.dayPillar.stem
        val d = shuaiWangDu(day.element, ling)
        val zi = bazi.pillars.flatMapIndexed { i, p ->
            listOf(
                Triple(PillarStemLabels[i], "${p.stem.chinese}${p.stem.element.chinese}", p.stem.element),
                Triple(PillarBranchLabels[i], "${p.branch.chinese}${p.branch.element.chinese}", p.branch.element),
            )
        }
        return listOf(
            "衰旺之度（第七章·八）：分析日元与月令的生克关系——生于官杀月最衰，依次生于伤食月、生于财（才）月，生于印比月最旺；" +
                "其余干支分析衰旺时也同日元一样分析，与日元为平等的",
            "日主${day.chinese}${day.element.chinese}：令为日主之${WANG_DU_LEI[d]}——${WANG_DU_MING[d]}",
            zi.joinToString("；") { (lab, name, el) ->
                val k = shuaiWangDu(el, ling)
                "${lab}${name}·令为之${WANG_DU_LEI[k]}·${WANG_DU_MING[k]}"
            },
        )
    }

    /** 八字一字之于日主：位名、字、十神五类、十神之名、地支（天干为 null） */
    private class ZiLei(val label: String, val name: String, val lei: YunBoShiShenLei, val god: String, val branch: EarthlyBranch?)

    /**
     * 用神忌神（第八章·一、二）：「用神，身旺格或从弱格：那么抑制日元旺的财、官、伤为用神，身弱格或从强格：那么扶持日元的
     * 印枭、比劫为用神」；忌神与之相对（二之原文疑两组成员互倒，见下）——扶抑格以身旺／身弱定之（身旺格用财官伤、忌印比；身弱格用印比、忌财官伤）；
     * 从格依所判之格局（【基线】）言之（2026-12-31 起——此前从格之判待授，唯注其反向）；扶抑格之句仍缀「若为从格则反是」。
     * 局中之字分三组：扶（印枭比劫）、抑（财官伤）、另列（五行之名虽为比劫、印枭而不帮扶者——辰丑之于戊己土、未戌之于庚辛金）；
     * 通根身库之日支为日主强根（第八章例2「未土为丁火强根为用」），归扶组。
     * 返回（断语，扶组，抑组，另列组（无则略）——身旺格扶、抑互换）；旺衰待决者断语两存之。
     */
    private fun yongShenNotes(bazi: BaziResult, verdict: String, geJu: String): List<String> {
        val day = bazi.dayPillar.stem
        val dayEl = day.element
        val zi = ziLeis(bazi)
        // 不帮扶：辰丑之于戊己土（第六章·4）、未戌之于庚辛金（第二章·地支作用·1）
        val buBang = { z: ZiLei ->
            z.branch != null && (
                (dayEl == Element.EARTH && (z.branch == EarthlyBranch.CHEN || z.branch == EarthlyBranch.CHOU)) ||
                    (dayEl == Element.METAL && ganTu(z.branch))
                )
        }
        val shenKuGen = { z: ZiLei -> z.label == "日支" && shenKuGen(day, z.branch!!) }
        val isFu = { z: ZiLei -> shenKuGen(z) || ((z.lei == YunBoShiShenLei.YIN_XIAO || z.lei == YunBoShiShenLei.BI_JIE) && !buBang(z)) }
        val isLing = { z: ZiLei -> !isFu(z) && (z.lei == YunBoShiShenLei.YIN_XIAO || z.lei == YunBoShiShenLei.BI_JIE) }
        fun text(z: ZiLei): String {
            val note = when {
                shenKuGen(z) -> "——通根身库·强根"
                isLing(z) && dayEl == Element.EARTH -> "——辰丑不帮扶戊己土"
                isLing(z) -> "——未戌不生金"
                else -> ""
            }
            return "${z.label}${z.name}（${z.god}${note}）"
        }
        fun group(pred: (ZiLei) -> Boolean) = zi.filter(pred).joinToString("、") { text(it) }.ifEmpty { "局中无" }
        val fu = "印枭·比劫（扶持日元）：${group(isFu)}"
        val xie = "财·官·伤（抑制日元）：${group { !isFu(it) && !isLing(it) }}"
        // 第八章·一（用神）、二（忌神）——二之原文「身旺格或从弱格：那么扶持日元旺的财、官、伤为忌神，身弱格或从强格：那么抑制日元的
        // 印枭、比劫为忌神」与一之文对观，疑两组成员互倒（二例1：身旺用财官伤，「年干甲木启忌神作用太大」——印为忌）；
        // 引擎取「忌神与用神相对」，存档标疑待师示
        val head = "第八章·一、二：用神——身旺格或从弱格：抑制日元旺的财、官、伤为用神；身弱格或从强格：扶持日元的印枭、比劫为用神；忌神与之相对。"
        val ling = zi.filter(isLing).joinToString("、") { text(it) }
        val lingNote = if (ling.isEmpty()) "" else "另列（五行之名虽为比劫、印枭而不帮扶）：$ling"
        // 2026-12-31 修注：从格之判自以【基线】行之。下二句书于「从格之判待授」之时——唯依旺衰而言、缀「若为从格则反是」；
        //   从格之盘遂与格局之名相抵（第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子——格局「从弱格·从官杀、从财」，而此句曰「本局身弱格：用神为印枭、比劫」）。
        //   今从格依所判之格局择语（第八章·一）；扶抑格之句如旧（「从格之判待授」谓其判法为基线、待师示）。
        val cong = when {
            geJu.startsWith("从弱格") -> "${head}本局${geJu}：用神为财、官、伤（抑制日元），忌神为印枭、比劫" +
                "（第八章·一「身旺格或从弱格：那么抑制日元旺的财、官、伤为用神」——格局之判为【基线】，待师示）。"
            geJu.startsWith("从强格") -> "${head}本局${geJu}：用神为印枭、比劫（扶持日元），忌神为财、官、伤" +
                "（第八章·一「身弱格或从强格：那么扶持日元的印枭、比劫为用神」——格局之判为【基线】，待师示）。"
            else -> ""
        }
        val base = when (verdict) {
            "身弱" -> listOf(
                cong.ifEmpty { "${head}本局身弱格：用神为印枭、比劫（扶持日元），忌神为财、官、伤；若为从弱格则反是（用财、官、伤，忌印枭、比劫）——从格之判待授。" },
                fu,
                xie,
            )
            "身旺" -> listOf(
                cong.ifEmpty { "${head}本局身旺格：用神为财、官、伤（抑制日元），忌神为印枭、比劫；若为从强格则反是（用印枭、比劫，忌财、官、伤）——从格之判待授。" },
                xie,
                fu,
            )
            else -> listOf(
                "${head}本局旺衰待决——用神忌神两存之：若身弱格或从强格，用神为印枭、比劫（忌财、官、伤）；若身旺格或从弱格，用神为财、官、伤（忌印枭、比劫）。",
                fu,
                xie,
            )
        }
        return if (lingNote.isEmpty()) base else base + lingNote
    }

    /** 八字逐字之于日主（日干除外） */
    private fun ziLeis(bazi: BaziResult): List<ZiLei> {
        val day = bazi.dayPillar.stem
        val dayEl = day.element
        return bazi.pillars.flatMapIndexed { i, p ->
            listOf(
                ZiLei(PillarStemLabels[i], p.stem.chinese, shiShenLeiOf(dayEl, p.stem.element), tenGodOfStem(day, p.stem).chinese, null),
                ZiLei(PillarBranchLabels[i], p.branch.chinese, shiShenLeiOf(dayEl, p.branch.element), tenGodOfBranch(day, p.branch).chinese, p.branch),
            )
        }.filter { it.label != "日干" }
    }

    /**
     * 病药取用（第九章·第一节 扶抑格 1～5）——「确立了日元旺衰，还要看日元之所以旺是因为印旺而生日元……还是因为比劫旺，
     * 而帮扶日元……日元之所以是弱，是因为命局中官杀旺而克身所致，还是因为食伤旺而泄身所致，或是因为财多身弱」：
     * 【基线】以局中各字之数（天干＋地支本气；辰丑之于戊己不计比劫、未戌之于庚辛不计印）较其多寡定病——
     * 1 旺·印旺生身→财星（无财则官杀或食伤）；2 旺·比劫多帮扶→官杀（无官杀则食神或财星）；
     * 3 弱·官杀旺强→印星（无印则比劫）；4 弱·财星旺→比劫（无比劫则印星）；5 弱·食伤旺→印星（无印则比劫）。
     * 多寡相当者两存之（官杀、食伤相当则皆取印星）；旺衰待决者为空串。
     */
    private fun bingYaoNote(bazi: BaziResult, verdict: String): String {
        val dayEl = bazi.dayPillar.stem.element
        val zi = ziLeis(bazi)
        val yin = zi.filter { it.lei == YunBoShiShenLei.YIN_XIAO && !(dayEl == Element.METAL && it.branch != null && ganTu(it.branch)) }
        val bi = zi.filter { it.lei == YunBoShiShenLei.BI_JIE && !(dayEl == Element.EARTH && it.branch != null && (it.branch == EarthlyBranch.CHEN || it.branch == EarthlyBranch.CHOU)) }
        val guan = zi.filter { it.lei == YunBoShiShenLei.GUAN_SHA }
        val shi = zi.filter { it.lei == YunBoShiShenLei.SHI_SHANG }
        val cai = zi.filter { it.lei == YunBoShiShenLei.CAI }
        fun names(zs: List<ZiLei>) = if (zs.isEmpty()) "局中无" else zs.joinToString("、") { "${it.label}${it.name}" }
        val head = "第九章·扶抑格（病药取用）："
        return when (verdict) {
            "身旺" -> {
                val h = "${head}日元旺——印星${yin.size}字（${names(yin)}）、比劫${bi.size}字（${names(bi)}）；"
                when {
                    yin.size > bi.size ->
                        "${h}病在印旺生身——首取财星为用（财制印，又能生官）；局中财星：${names(cai)}" +
                            (if (cai.isEmpty()) "——无财，亦可取官杀（${names(guan)}）或食伤（${names(shi)}）" else "")
                    bi.size > yin.size ->
                        "${h}病在比劫多帮扶——首取官杀为用（官杀制比劫，又能护财）；局中官杀：${names(guan)}" +
                            (if (guan.isEmpty()) "——无官杀，亦可取食伤（${names(shi)}）或财星（${names(cai)}）" else "")
                    else ->
                        "${h}印、比劫之多寡相当（各${yin.size}字）——病在印旺生身则取财星，病在比劫多帮扶则取官杀，视命局而定（待师示）"
                }
            }
            "身弱" -> {
                val h = "${head}日元弱——官杀${guan.size}字（${names(guan)}）、食伤${shi.size}字（${names(shi)}）、财${cai.size}字（${names(cai)}）；"
                val m = maxOf(guan.size, shi.size, cai.size)
                val top = listOf("官杀" to guan, "食伤" to shi, "财" to cai).filter { it.second.size == m && m > 0 }
                when {
                    top.isEmpty() -> "${h}官杀、食伤、财俱无——弱自何来，视命局而定（待师示）"
                    top.all { it.first != "财" } ->
                        "${h}病在${top.joinToString("、") { it.first }}旺（${if (top.any { it.first == "官杀" }) "克身" else ""}${if (top.size == 2) "、" else ""}${if (top.any { it.first == "食伤" }) "泄身" else ""}）" +
                            "——首取印星为用（${if (top.any { it.first == "官杀" }) "通关：化泄官杀、生扶日元" else "制食伤、生身"}）；局中印星：${names(yin)}" +
                            (if (yin.isEmpty()) "——无印，亦可取比劫（${names(bi)}）" else "")
                    top.size > 1 ->
                        "${h}官杀、食伤、财之多寡相当——病在官杀旺（克身）或食伤旺（泄身）取印星，病在财旺（耗身）取比劫，视命局而定（待师示）"
                    else ->
                        "${h}病在财星旺（财多身弱，耗日元之力）——首取比劫为用（帮身、共同制财）；局中比劫：${names(bi)}" +
                            (if (bi.isEmpty()) "——无比劫，亦可取印星（${names(yin)}）" else "")
                }
            }
            else -> ""
        }
    }

    /**
     * 局中所无之十神（第十章·第三节·六亲作用论 四、五）：「看命局中最需要的是什么，最忌的是什么，此干支出不出现在命局中，如此命局
     * 身旺印生身为忌，局中无财，一定是穷命」「分析八字对局中没有的干支不但看对命局的生克作用，也同样分析泄耗作用」——
     * 局中无某类之字（天干＋地支本气计，藏干不计），则记其所能起而未起之三作用：克（其所克之类）、泄（生之者为之所泄）、生（其所生之类）。
     * 例：六亲作用论例9 海伦某女「局中无官泄财」（无金以泄土）、例8「局中无财……财不泄戊己土伤食」、例1「局中无财不克丙火印星」「食伤不制寅木」。
     * 只列事实——孰为最需、孰为最忌、应吉应凶，其法未授。首行为总说，其后每缺一类一行；局中五类俱全者为空。
     */
    private fun queShiNotes(bazi: BaziResult): List<String> {
        val dayEl = bazi.dayPillar.stem.element
        val zi = ziLeis(bazi)
        val elOf = { lei: YunBoShiShenLei -> Element.entries.first { shiShenLeiOf(dayEl, it) == lei } }
        val que = YunBoShiShenLei.entries.filter { lei -> zi.none { it.lei == lei } }
        if (que.isEmpty()) return emptyList()
        // 所缺之类（五行 [el]）于 [target] 一类所缺之作用：[target] 在局中者列其字，亦不在局中者记之
        fun queText(el: Element, target: YunBoShiShenLei, verb: String, extra: String = ""): String {
            val t = zi.filter { it.lei == target }
            val where = if (t.isEmpty()) "${target.chinese}亦不在局中" else "${target.chinese}：${t.joinToString("、") { it.label + it.name }}"
            return "无${el.chinese}${verb}${elOf(target).chinese}（$where$extra）"
        }
        return listOf(
            "局中所无之十神（第十章三节·六亲作用论四、五：「看命局中最需要的是什么，最忌的是什么，此干支出不出现在命局中」" +
                "「分析八字对局中没有的干支不但看对命局的生克作用，也同样分析泄耗作用」）——只列所缺之作用，孰需孰忌不判：",
        ) + que.map { lei ->
            val el = elOf(lei)
            // 所泄之土皆未戌者，未戌本不生金（第二章·地支作用·1），金之缺不关其泄
            val tu = zi.filter { it.lei == lei.shengZhe }
            val xieExtra = if (el == Element.METAL && tu.isNotEmpty() && tu.all { it.branch != null && ganTu(it.branch) }) "——未戌土不生金" else ""
            "局中无${lei.chinese}（${el.chinese}）：" + listOf(
                queText(el, lei.ke, "克"),
                queText(el, lei.shengZhe, "泄", xieExtra),
                queText(el, lei.sheng, "生"),
            ).joinToString("；")
        }
    }

    /**
     * 六亲取法·父母（第十一章·一节 父母——明文）：「测算父母在八字中是以偏财为父，正印为母。无偏财正财亦为父，无正印偏印亦为母，
     * 正财为继父，偏印也为继母或干妈」——父星：局有偏财则偏财为父、正财为继父；无偏财则正财亦为父。母星：局有正印则正印为母、
     * 偏印为继母或干妈；无正印则偏印亦为母。以天干＋地支本气计（藏干不计）。
     * 「财、印在命局中为用逢生或旺相吉，衰弱或逢制凶；为忌神衰弱或受制主吉，逢生或旺时主凶。具体当应何吉或当应何凶，须视命局组合而定」
     * ——父母星之字逐一记其为用神、忌神（依格局——第八章·一、二：身旺格、从弱格用财官伤、忌印比；身弱格、从强格反之）、
     * 在局中之得失（支：空亡、受制之数、得生之数；干：同柱坐支、相邻二干之克生泄合）、季令之地。
     * 只列事实——父母之富贵贫贱吉凶寿夭、「父母星在八字中所起的作用大小以及对命主是吉是凶」不判。
     * 正印、偏印并见者，母行之末记「二母之相」（四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」——
     * 以并见为断）并记二者生身与否（以格局之判「生扶有力与否」为据），所应何事不判。
     * 首行为明文总说，次行父，三行母。
     * 六亲取法·兄弟姐妹（第十一章·第二节 兄弟姐妹——明文，2026-12-29 到）：「测算兄弟姐妹，在命局中看比肩劫财。比肩为同性，劫财为异性。
     * 看同事，朋友，同学也是从命局中的比肩劫财来论。」「简单归纳为一句话看命局中比肩劫财所启的作用大小及好坏作用而断」
     * ——比肩、劫财之字同父母星之例列其为用神、忌神、内外、得失、季令；所应兄弟抑姐妹，讲义二例不一（一例1：比肩为兄弟、劫财为姐妹；
     * 二之例〔乾〕：劫财〔月令申金〕为兄弟——哥哥），不别男女、只并列二例，待师示；手足之数与吉凶不判。四行。
     * 六亲取法·配偶（第十一章·第三节 婚姻——明文，2026-12-29 到）：「测算婚姻男命以正财为妻，无正财以偏财为妻，偏财亦为妾、情人；
     * 女命以正官为夫，无正官以偏官为夫，偏官亦为偏夫、情人。」「财官在局中在启作用大小及所启的作用好坏决定婚姻配偶能力。
     * 夫妻感情是财或官与日元的作用关系来定」——配偶星之字同上列其用忌、内外、得失、季令；乾坤依 [gender]（界面恒传之），未传者两读并列；
     * 配偶之能力、夫妻之感情不判。
 * 六亲取法·子女（第十一章·第四节 子女——明文，2026-12-30 到）：「测算子女是以命局中的伤官，食神来论断，男命食神为儿子，伤官为女儿。
 * 女命伤官为儿子，食神为女儿。」「子女的富贵贫贱是看子女星在命局中所启的作用大小及好坏作用而定」——子女星（食神、伤官）之字同上列其用忌、内外、得失、季令；
 * 乾坤依 [gender]；有食伤不必然有子女（「生男女根据命局中伤官，食神的喜忌大小，受制大小来定」「生男生女由大运流年对命局作用决定」）；
 * 「伤食在局中为用受制重或为忌力大时无子」——受制重、力大之衡未授；子女之有无、男女、富贵贫贱不判。末行，共六行。
 * **局中本气无食伤之字者**：①四土（辰戌丑未）所藏之食伤亦代表子女星（第十一章四节 坤 辛亥 乙未 甲寅 辛未「局中无火，未土之中藏火亦代表子女星」——2026-12-31；
 * 唯本气全无时列之，本气有其一时藏干仍不计；唯四土所藏——四、生女例 上集镇王某〔坤〕辛亥 庚寅 丁卯 辛亥「局中无子女星」而寅所藏之戊不取；待师示；
 * 第二例所本——五 克子女例 续例 上集从某〔乾〕甲辰 戊辰 乙未 庚辰「局中无伤食星，未土之中藏火亦为子女星」——2027-01-02：未藏丁为食神〔男命食神为子〕，
 * 而师云「此年丧一女儿」——子女星之男女于此例不拘乎，称异待问）；
 * ②大运之食伤亦为子女星（同例「辰土为子女星此运可生子女」——运干、运支本气、运支四土所藏之为食伤者，依 [analyze] 所传之大运；应期不判）。
     */
    private fun liuQinNotes(bazi: BaziResult, zhiLiDu: List<YunBoZhiLiDu>, geJu: String, gender: Gender?, yunPillars: List<Pillar>): List<String> {
        val zi = ziLeis(bazi)
        val ling = lingOf(bazi)
        val kong = kongZhiOf(bazi)
        val caiGuanShang = setOf(YunBoShiShenLei.CAI, YunBoShiShenLei.GUAN_SHA, YunBoShiShenLei.SHI_SHANG)
        val yinBi = setOf(YunBoShiShenLei.YIN_XIAO, YunBoShiShenLei.BI_JIE)
        val yong: Set<YunBoShiShenLei>
        val ji: Set<YunBoShiShenLei>
        when {
            geJu.startsWith("从弱格") || geJu.startsWith("身旺格") -> {
                yong = caiGuanShang
                ji = yinBi
            }
            geJu.startsWith("从强格") || geJu.startsWith("身弱格") -> {
                yong = yinBi
                ji = caiGuanShang
            }
            else -> {
                yong = emptySet()
                ji = emptySet()
            }
        }
        fun text(z: ZiLei): String = ziKuoZhu(bazi, zhiLiDu, kong, yong, ji, z)
        fun list(god: String) = zi.filter { it.god == god }
        fun join(zs: List<ZiLei>) = zs.joinToString("、") { text(it) }.ifEmpty { "局中无" }
        val pianCai = list("偏财")
        val zhengCai = list("正财")
        val zhengYin = list("正印")
        val pianYin = list("偏印")
        val biJian = list("比肩")
        val jieCai = list("劫财")
        val zhengGuan = list("正官")
        val pianGuan = list("七杀")
        // 四、命中有二母 例1 宝田村李某 丁卯 戊申 辛丑 庚寅「局中有正偏二印均生身，有二母之象。实际此人从小送人在养母家长大。
        // 丑土偏印坐下生身，养母对他很好」、例2 坤 戊申 丁巳 辛丑 庚寅「戊土为正印，丑土为偏印，此人有二母之相。丑土偏印坐下生身力大，
        // 从小送人在养母家长大，而且养母对她很好」——正印、偏印并见者记「二母之相」；例2 之正印在年干（不贴日干）而师亦断二母，
        // 是知其要在并见、不以「均生身」为限（初稿以皆生身为断，据例2 改）；二者生身与否仍并列之——以格局之判「生扶有力与否」为据
        // （[geJuNotes] 所记——干：贴日干而坐下有根、无伤；支：净受伤不逾一次……；空亡、年干不贴日干、年支不邻日支、时支之印衰于季令而不得生者不然）；
        // 所应何事（继母、干妈、养母……）「须视命局组合而定」，不判
        fun geZiOf(z: ZiLei): GeZi? = shengFuZi.firstOrNull { it.label == z.label + z.name } // 位名＋字
        fun shengShenText(z: ZiLei): String {
            val g = geZiOf(z)
            return if (g == null) "${z.label}${z.name}" else "${z.label}${z.name}" + (if (g.youLi) "生身" else "不生身（${g.why}）")
        }
        val erMu = if (zhengYin.isEmpty() || pianYin.isEmpty() || shengFuZi.isEmpty()) {
            ""
        } else {
            "——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）" +
                "；生身与否（以格局之判为据）：${(zhengYin + pianYin).joinToString("、") { shengShenText(it) }}；" +
                "所应何事——继母、干妈、养母——视命局组合而定，不判"
        }
        val fu = when {
            pianCai.isNotEmpty() -> "父——偏财为父：${join(pianCai)}；继父——正财：${join(zhengCai)}"
            zhengCai.isNotEmpty() -> "父——偏财：局中无；无偏财，正财亦为父：${join(zhengCai)}"
            else -> "父——偏财、正财：局中无（父星不现）"
        }
        val mu = when {
            zhengYin.isNotEmpty() -> "母——正印为母：${join(zhengYin)}；继母或干妈——偏印：${join(pianYin)}" + erMu
            pianYin.isNotEmpty() -> "母——正印：局中无；无正印，偏印亦为母：${join(pianYin)}"
            else -> "母——正印、偏印：局中无（母星不现）"
        }
        // 第十一章·第三节 婚姻（明文——2026-12-29 到）：「测算婚姻男命以正财为妻，无正财以偏财为妻，偏财亦为妾、情人；女命以正官为夫，
        // 无正官以偏官为夫，偏官亦为偏夫、情人。」「财官在局中在启作用大小及所启的作用好坏决定婚姻配偶能力。夫妻感情是财或官与日元的作用关系来定。」
        // ——配偶星之字同父母星之例列其为用神、忌神、内外、得失、季令；配偶之能力、夫妻之感情不判。
        // 乾坤依调用方所传入者（界面恒传之）；未传入者两读并列。
        fun qi() = when {
            zhengCai.isNotEmpty() -> "妻——正财为妻：${join(zhengCai)}；妾、情人——偏财：${join(pianCai)}"
            pianCai.isNotEmpty() -> "妻——正财：局中无；无正财，偏财亦为妻：${join(pianCai)}"
            else -> "妻星（正财、偏财）：局中不现"
        }
        fun fu() = when {
            zhengGuan.isNotEmpty() -> "夫——正官为夫：${join(zhengGuan)}；偏夫、情人——偏官（七杀）：${join(pianGuan)}"
            pianGuan.isNotEmpty() -> "夫——正官：局中无；无正官，偏官（七杀）亦为夫：${join(pianGuan)}"
            else -> "夫星（正官、偏官）：局中不现"
        }
        val peiOuBody = when (gender) {
            Gender.MALE -> "男命：${qi()}"
            Gender.FEMALE -> "女命：${fu()}"
            else -> "乾坤未定——男命：${qi()}；女命：${fu()}"
        }
        val peiOu =
            "配偶取法（第十一章·第三节 婚姻——明文）：「测算婚姻男命以正财为妻，无正财以偏财为妻，偏财亦为妾、情人；女命以正官为夫，" +
                "无正官以偏官为夫，偏官亦为偏夫、情人。」「财官在局中在启作用大小及所启的作用好坏决定婚姻配偶能力。夫妻感情是财或官与日元的作用关系来定。」" +
                "——以天干＋地支本气计（藏干不计），同父母星之例列其为用神、忌神（依格局）、在天干主外抑在地支主内、在局中之得失与季令之地；${peiOuBody}；" +
                "配偶之能力、夫妻之感情——视财官所启作用之大小好坏、财官与日元之作用关系而定，不判"
        // 第十一章·第四节 子女（明文——2026-12-30 到）：「测算子女是以命局中的伤官，食神来论断，男命食神为儿子，伤官为女儿。
        // 女命伤官为儿子，食神为女儿。但命局中并非男命有食神就有儿子，有伤官就有女儿，生男女根据命局中伤官，食神的喜忌大小，受制大小来定。
        // 另外生男生女由大运流年对命局作用决定。」「子女的富贵贫贱是看子女星在命局中所启的作用大小及好坏作用而定，子女在那方面启好作用就应那方面的吉，
        // 在那方面启坏作用就应那方面的坏事。伤食在局中为用受制重或为忌力大时无子。」——子女星之字（食神、伤官）同父母星之例列其为用神、忌神、内外、得失、季令；
        // 乾坤依 gender：男命食神为子、伤官为女；女命伤官为子、食神为女；未传者两读并列。有食伤不必然有子女——喜忌、受制之大小与应期不判；
        // 「为用受制重或为忌力大时无子」——受制重、力大之衡未授，不判（子女星为用者其受制之数、为忌者其季令，已列于各字之括注）；
        // 子女之有无、男女、富贵贫贱、贤孝——不判。
        val shiShen = list("食神")
        val shangGuan = list("伤官")
        fun ziNan() = "子——食神为子：${join(shiShen)}；女——伤官为女：${join(shangGuan)}"
        fun ziNvMing() = "子——伤官为子：${join(shangGuan)}；女——食神为女：${join(shiShen)}"
        val ziNvBody = when (gender) {
            Gender.MALE -> "男命：${ziNan()}"
            Gender.FEMALE -> "女命：${ziNvMing()}"
            else -> "乾坤未定——男命：${ziNan()}；女命：${ziNvMing()}"
        }
        // 第十一章四节 坤 辛亥 乙未 甲寅 辛未「局中无火，未土之中藏火亦代表子女星。未土在局中受制为吉，子女有能力。」（2026-12-31 到）——
        //   局中本气无食伤之字者：①四土（辰戌丑未）所藏之食伤亦代表子女星——唯本气全无时列之（本气有其一时藏干仍不计）；
        //   **唯四土所藏**（同日四、生女例 上集镇王某〔坤〕辛亥 庚寅 丁卯 辛亥「局中无子女星，看子女时应然看子女星」——月支寅所藏之戊〔伤官〕师不取；
        //   已授藏干取六亲三例皆四土所藏：未藏丁、丑藏癸〔第三节十一 克夫例「丑土中藏水克火为正官丈夫」——彼局中本有子水正官而取藏干，异式，不并入〕、
        //   此例寅藏戊不取；第二章·十「如辰戌丑未四土在很多八字中具有双重意义」——2026-12-31 收窄，待师示）；
        //   空亡之月支、时支（等于没有）所藏者不列；藏干之字之用忌依格局、得失随其支、季令以藏干之五行论。
        //   ②大运之食伤亦为子女星——同例「壬辰大运，辰土合绊寅卯木大吉，辰土为子女星此运可生子女。乙亥年，辰土无伤此年生女。」：
        //   列大运干支之为食伤者（运干、运支本气、运支四土所藏）；「此运可生子女」「此年生女」——应期不判。【唯此一例所本，待师示】
        val day = bazi.dayPillar.stem
        val dayEl = day.element
        val benQiWuShiShang = shiShen.isEmpty() && shangGuan.isEmpty()
        val cangShiShang = bazi.pillars.flatMapIndexed { i, p ->
            if (p.branch.element != Element.EARTH) {
                emptyList()
            } else {
                branchHiddenStems.getValue(p.branch)
                    .filter { h -> shiShenLeiOf(dayEl, h.element) == YunBoShiShenLei.SHI_SHANG && (i == 0 || i !in kong) }
                    .map { h -> Triple(i, h, tenGodOfStem(day, h).chinese) }
            }
        }
        fun cangJoin(god: String) = cangShiShang.filter { it.third == god }.joinToString("、") { (i, h, _) ->
            val facts = zhiJuZhongFacts(i, zhiLiDu, kong)
            val yongJi = when {
                YunBoShiShenLei.SHI_SHANG in yong -> "用神"
                YunBoShiShenLei.SHI_SHANG in ji -> "忌神"
                else -> "用忌未定（旺衰待决）"
            }
            "${PillarBranchLabels[i]}${bazi.pillars[i].branch.chinese}（藏干${h.chinese}——${tenGodOfStem(day, h).chinese}；${yongJi}；地支主内——内部环境；${facts.joinToString("、").ifEmpty { "不受制、不得生" }}；季令处${stateOf(h.element, ling).chinese}之地）"
        }.ifEmpty { "藏干亦无" }
        // ② 大运之食伤（运干、运支本气、运支四土所藏——本气不重列）
        val yunShiShang = yunPillars.flatMap { p ->
            val yun = "${p.fullName}运"
            fun isShiShang(g: String) = g == "食神" || g == "伤官"
            // 同一运之部位按十神聚合——「X运（运干戊、运支戌——伤官）」
            buildList {
                val gs = tenGodOfStem(day, p.stem).chinese
                if (isShiShang(gs)) add("运干${p.stem.chinese}" to gs)
                val gz = tenGodOfBranch(day, p.branch).chinese
                if (isShiShang(gz)) add("运支${p.branch.chinese}" to gz)
                if (p.branch.element == Element.EARTH) {
                    branchHiddenStems.getValue(p.branch).drop(1).forEach { h ->
                        val g = tenGodOfStem(day, h).chinese
                        if (isShiShang(g)) add("运支${p.branch.chinese}藏干${h.chinese}" to g)
                    }
                }
            }.groupBy { it.second }.map { (g, xs) -> "$yun（${xs.joinToString("、") { it.first }}——$g）" to g }
        }
        val cangBody = when (gender) {
            Gender.MALE -> "子——食神为子：${cangJoin("食神")}；女——伤官为女：${cangJoin("伤官")}"
            Gender.FEMALE -> "子——伤官为子：${cangJoin("伤官")}；女——食神为女：${cangJoin("食神")}"
            else -> "男命：子——食神为子：${cangJoin("食神")}；女——伤官为女：${cangJoin("伤官")}；女命：子——伤官为子：${cangJoin("伤官")}；女——食神为女：${cangJoin("食神")}"
        }
        fun yunJoin(god: String) = yunShiShang.filter { it.second == god }.joinToString("、") { it.first }.ifEmpty { "无" }
        val yunBody = when (gender) {
            Gender.MALE -> "子——食神为子：${yunJoin("食神")}；女——伤官为女：${yunJoin("伤官")}"
            Gender.FEMALE -> "子——伤官为子：${yunJoin("伤官")}；女——食神为女：${yunJoin("食神")}"
            else -> "男命：子——食神为子：${yunJoin("食神")}；女——伤官为女：${yunJoin("伤官")}；女命：子——伤官为子：${yunJoin("伤官")}；女——食神为女：${yunJoin("食神")}"
        }
        val parts = buildList {
            if (cangShiShang.isNotEmpty()) {
                add("四土（辰戌丑未）所藏之食伤亦代表子女星（第十一章四节 坤 辛亥 乙未 甲寅 辛未「局中无火，未土之中藏火亦代表子女星」）：${cangBody}")
            }
            if (yunShiShang.isNotEmpty()) {
                add("大运之食伤亦为子女星（第十一章四节·四 生女例 上集镇王某〔坤〕辛亥 庚寅 丁卯 辛亥「局中无子女星，看子女时应然看子女星」「辰土为子女星此运可生子女」）：${yunBody}")
            }
        }
        val cangNote = if (benQiWuShiShang && parts.isNotEmpty()) "；局中本气无食伤之字——${parts.joinToString("；")}" else ""
        val ziNv =
            "子女取法（第十一章·第四节 子女——明文）：「测算子女是以命局中的伤官，食神来论断，男命食神为儿子，伤官为女儿。女命伤官为儿子，食神为女儿。」" +
                "——以天干＋地支本气计（藏干不计），同父母星之例列其为用神、忌神（依格局）、在天干主外抑在地支主内、在局中之得失与季令之地；${ziNvBody}${cangNote}；" +
                "「但命局中并非男命有食神就有儿子，有伤官就有女儿，生男女根据命局中伤官，食神的喜忌大小，受制大小来定。另外生男生女由大运流年对命局作用决定。」" +
                "——喜忌、受制之大小与应期不判；「伤食在局中为用受制重或为忌力大时无子」——受制重、力大之衡未授，不判；" +
                "子女之富贵贫贱——「看子女星在命局中所启的作用大小及好坏作用而定」，不判"
        return listOf(
            "六亲取法·父母（第十一章·第一节 父母——明文）：「测算父母在八字中是以偏财为父，正印为母。无偏财正财亦为父，无正印偏印亦为母，" +
                "正财为继父，偏印也为继母或干妈。」「财、印在命局中为用逢生或旺相吉，衰弱或逢制凶；为忌神衰弱或受制主吉，逢生或旺时主凶。" +
                "具体当应何吉或当应何凶，须视命局组合而定。」——以天干＋地支本气计（藏干不计）；逐字列其为用神、忌神（依格局）、" +
                "在天干主外（外部环境）抑在地支主内（内部环境）——干支学说「天干主外，地支主内」，一节一例2「己土偏财代表外部环境……丑未土代表内部环境」——" +
                "在局中之得失与季令之地；父母之富贵贫贱吉凶寿夭不判：",
            fu,
            mu,
            // 第十一章·第二节 兄弟姐妹（明文——2026-12-29 到）：「测算兄弟姐妹，在命局中看比肩劫财。比肩为同性，劫财为异性。看同事，朋友，同学也是
            // 从命局中的比肩劫财来论。」「什么样的人兄弟情深，得朋友之力，确实具有手足之情，什么样的人兄弟反目，常犯小人，八字命局中自有定数。
            // 简单归纳为一句话看命局中比肩劫财所启的作用大小及好坏作用而断」——比肩、劫财之字同父母星之例列其为用神、忌神、内外、得失、季令；
            // 同性、异性对日主言之。所应兄弟抑姐妹，讲义二例不一——二节一例1 绥凌邓某 癸卯 乙丑 甲申 甲子「时干甲木比肩为兄弟」「月干乙木劫财逢年干癸水生，
            // 姐妹、朋友均有能力」；二之例（乾）丙午 丙申 辛亥 辛卯「月令申金为兄弟」（申之本气庚为劫财）「哥哥入狱」——初稿据一例1 别男女（男命比肩为兄弟、
            // 劫财为姐妹，女命反之），二之例到后知其不然（fix，2026-12-29），今只并列二例、不别男女，待师示。手足之数、情深反目、为官与否、得力与否，不判
            "兄弟姐妹取法（第十一章·第二节 兄弟姐妹——明文）：「测算兄弟姐妹，在命局中看比肩劫财。比肩为同性，劫财为异性。" +
                "看同事，朋友，同学也是从命局中的比肩劫财来论。」——比肩与日主同性、劫财与日主异性；所应兄弟抑姐妹，讲义二例不一：" +
                "二节一例1「时干甲木比肩为兄弟」「月干乙木劫财逢年干癸水生，姐妹、朋友均有能力」，二之例（乾）「月令申金为兄弟」（申为劫财）「哥哥入狱」——待师示；" +
                "比肩：${join(biJian)}；劫财：${join(jieCai)}；同事、朋友、同学亦从比肩劫财论；" +
                "「简单归纳为一句话看命局中比肩劫财所启的作用大小及好坏作用而断」——手足情深、得朋友之力，抑兄弟反目、常犯小人，不判",
            peiOu,
            ziNv,
        )
    }

    /**
     * 一字（六亲星、官星之字）之括注：用忌（依格局）、内外、在局中之得失、季令之地——[liuQinNotes]、[guanXingNotes] 所共用
     * （2027-01-02 第十二章到后自 liuQinNotes 之局部函数析出，文案不改）。
     */
    private fun ziKuoZhu(
        bazi: BaziResult,
        zhiLiDu: List<YunBoZhiLiDu>,
        kong: List<Int>,
        yong: Set<YunBoShiShenLei>,
        ji: Set<YunBoShiShenLei>,
        z: ZiLei,
    ): String {
        val i = if (z.branch == null) PillarStemLabels.indexOf(z.label) else PillarBranchLabels.indexOf(z.label)
        val (facts, none) = if (z.branch == null) {
            ganJuZhongFacts(bazi, i) to "无克、无生"
        } else {
            zhiJuZhongFacts(i, zhiLiDu, kong) to "不受制、不得生"
        }
        val el = if (z.branch == null) bazi.stems[i].element else z.branch.element
        val yongJi = when {
            z.lei in yong -> "用神"
            z.lei in ji -> "忌神"
            else -> "用忌未定（旺衰待决）"
        }
        // 干支学说「天干主外，地支主内」「天干主外部环境，地支主内容环境」——一节一例2 乾 乙亥 癸未 乙丑 己卯「其中己土偏财代表外部环境……
        // 丑未土代表内部环境」：父母星之字在天干者主外、在地支者主内（所应之事——「父为官经常外出」「父亲在当地为官」——不判）
        val waiNei = if (z.branch == null) "天干主外——外部环境" else "地支主内——内部环境"
        return "${z.label}${z.name}（${yongJi}；${waiNei}；${facts.joinToString("、").ifEmpty { none }}；季令处${stateOf(el, lingOf(bazi)).chinese}之地）"
    }

    /**
     * 官星取法（第十二章·官运、工作，明文——2027-01-02 开讲）：「在八字命理中，官运，工作，官灾，牢狱等，都是看官星的喜忌，受伤与受生的程度。」
     * 「官星为用不受制，官星旺或旺而逢生，或官星为忌不受生，官星弱或弱而受制，表示其对应的人。在官方面越吉。反之，如果命局表现为官星为用却受制，
     * 或受制越重，或官星为忌，受生越大，总之它发挥的坏作用越大，其对应的人在官方面越凶。凶的轻表现为官灾，如受官方处罚，官司诉讼等。」
     * 「凶的重为牢狱之灾，当应何灾，须视命局组合而定。」——官星（正官、七杀）之字同六亲星之例列其为用神、忌神（依格局）、内外、在局之得失（受制、得生）、季令之地；
     * 「出现官司的几种情况」「出现牢狱的几种情况」照录。官运、工作之吉凶与官灾、诉讼、牢狱——应否、轻重、应期不判
     * （「受制越重」「受生越大」与旺、弱之衡未授；「官司用神弱，为忌神旺」所指——疑「官司」当作「官星」，待师示）。首行为明文总说，次行列官星之字。
     */
    private fun guanXingNotes(bazi: BaziResult, zhiLiDu: List<YunBoZhiLiDu>, geJu: String): List<String> {
        val zi = ziLeis(bazi)
        val kong = kongZhiOf(bazi)
        // 用、忌之所属同 liuQinNotes：身旺格、从弱格以财官伤为用、印比为忌；身弱格、从强格反之（第八章·一）
        val caiGuanShang = setOf(YunBoShiShenLei.CAI, YunBoShiShenLei.GUAN_SHA, YunBoShiShenLei.SHI_SHANG)
        val yinBi = setOf(YunBoShiShenLei.YIN_XIAO, YunBoShiShenLei.BI_JIE)
        val (yong, ji) = when {
            geJu.startsWith("从弱格") || geJu.startsWith("身旺格") -> caiGuanShang to yinBi
            geJu.startsWith("从强格") || geJu.startsWith("身弱格") -> yinBi to caiGuanShang
            else -> emptySet<YunBoShiShenLei>() to emptySet<YunBoShiShenLei>()
        }
        val join = { zs: List<ZiLei> -> zs.joinToString("、") { ziKuoZhu(bazi, zhiLiDu, kong, yong, ji, it) }.ifEmpty { "局中无" } }
        val zhengGuan = zi.filter { it.god == "正官" }
        val pianGuan = zi.filter { it.god == "七杀" }
        // 第十二章 北京林某 丁未 辛亥 庚寅 己卯「丁火生下有强根，必为高官」（2027-01-02 到）——总说以官星「旺」为吉，师于此以「坐下有强根」言之：
        //   官星之干记其根（干之根落空亡者不计——第十一章四节·一「月干庚金生于寅年弱又无根」；通根身库——第六章·9「丙戌、丁未、壬辰、癸丑为
        //   天干通根身库，其力量大于通根」）；为官之高低不判。地支之官星不另记（其旺衰见上行之季令与得失）。
        val ganGuan = (zhengGuan + pianGuan).filter { it.branch == null }
        fun genOf(z: ZiLei): String {
            val i = PillarStemLabels.indexOf(z.label)
            val p = bazi.pillars[i]
            val tongZhu = "${z.name}${p.branch.chinese}"
            return when {
                i in kong -> "虚浮无根（坐下${p.branch.chinese}空亡——等于没有，分析旺衰时不予考虑）"
                tongZhu in SHEN_KU -> "通根身库（$tongZhu）"
                ganYouGen(p.stem, p.branch) -> "坐下有根（${p.branch.chinese}）"
                else -> "虚浮无根（坐下${p.branch.chinese}不比不生）"
            }
        }
        val genRow =
            "官星之干之根" + (if (ganGuan.isEmpty()) "——局中无官星之干" else "——" + ganGuan.joinToString("、") { "${it.label}${it.name}：${genOf(it)}" }) +
                (if (ganGuan.any { "${it.name}${bazi.pillars[PillarStemLabels.indexOf(it.label)].branch.chinese}" in SHEN_KU }) {
                    "（第六章·9「丙戌、丁未、壬辰、癸丑为天干通根身库，其力量大于通根」；第十二章 北京林某 丁未 辛亥 庚寅 己卯「丁火生下有强根，必为高官」——为官之高低不判）"
                } else {
                    ""
                })
        return listOf(
            "官星取法（第十二章·官运、工作——明文）：「在八字命理中，官运，工作，官灾，牢狱等，都是看官星的喜忌，受伤与受生的程度。官星为用不受制，官星旺或旺而逢生，" +
                "或官星为忌不受生，官星弱或弱而受制，表示其对应的人。在官方面越吉。反之，如果命局表现为官星为用却受制，或受制越重，或官星为忌，受生越大，总之它发挥的坏作用越大，" +
                "其对应的人在官方面越凶。凶的轻表现为官灾，如受官方处罚，官司诉讼等。」「凶的重为牢狱之灾，当应何灾，须视命局组合而定。」" +
                "出现官司的几种情况：「官司用神弱，为忌神旺，易出官司诉讼。」「官在局中起坏作用，但力微，易出诉讼。」" +
                "出现牢狱的几种情况：「身弱官杀旺克身。」「身旺用官，官星受伤重。」" +
                "——以天干＋地支本气计（藏干不计），列官星（正官、七杀）之字其为用神、忌神（依格局）、在天干主外抑在地支主内、在局中之得失（受制、得生）与季令之地；" +
                "官运、工作之吉凶与官灾、诉讼、牢狱——应否、轻重、应期不判（「受制越重」「受生越大」与旺、弱之衡未授；「官司用神弱，为忌神旺」所指待师示）",
            "官星——正官：${join(zhengGuan)}；七杀（偏官）：${join(pianGuan)}",
            genRow,
        )
    }

    /**
     * 化格之注（第九章·三）：「化格是八字预测术中一种特殊的格局，也是一种少见的格局……其特点是在分析论断六亲等方面仍以日元
     * 所属五行旺衰而论（与扶抑格及从格没什么两样），但其行运要求不同。以行化神运和生化神运为吉运，克、泄、耗化神运为凶运。
     * 这种格局必须具备特定的条件……两干虽合，但有合化合绊之分。合而不化不算化格」「化格是对日元而言，日元与月干合化，
     * 日元与时干合化，论化格。年干与月干，地支无论何支与何支，不论是否合化，概不以化格论」「所谓化，就是变化。日干随月干或
     * 时干合化而变，日干变性。月干、时干与日干合化而变，月干、时干变性。两种变性都称为化格」。
     * 合化之特定条件师未授，且第二章·三「命局中的相邻二干不以化论」——故引擎只注：日干与月干／时干相合（合身）者记其位与化神，
     * 本局作合绊、不入化格；年干与月干之合注「不论化格」。无相合者空串。
     */
    private fun huaGeNote(bazi: BaziResult): String {
        val stems = bazi.stems
        val day = stems[2]
        val he = WU_HE[day]
        val hits = listOf(1 to "月干", 3 to "时干").filter { he != null && stems[it.first] == he.first }
        return when {
            he != null && hits.isNotEmpty() ->
                "第九章·三 化格：日干${day.chinese}与${hits.joinToString("、") { it.second }}${he.first.chinese}相合（${he.second.name}合化${he.second.hua.chinese}——合身）" +
                    "——化格须合化（日干${day.chinese}随${he.second.name}合化而变性），合而不化不算化格；本局依第二章·三「命局中的相邻二干不以化论」作合绊，" +
                    "不入化格（合化之特定条件待师示）；若成化格：论断六亲等仍以日元所属五行旺衰而论，行运以化神${he.second.hua.chinese}运、" +
                    "生${he.second.hua.chinese}运为吉，克、泄、耗${he.second.hua.chinese}运为凶"
            WU_HE[stems[0]]?.first == stems[1] ->
                "第九章·三 化格：年干${stems[0].chinese}与月干${stems[1].chinese}相合（${WU_HE.getValue(stems[0]).second.name}合化${WU_HE.getValue(stems[0]).second.hua.chinese}）" +
                    "——年干与月干、地支之合，不论是否合化，概不以化格论"
            else -> ""
        }
    }

    /** 受伤次数之称 */
    private fun shouShangText(n: Int): String = when (n) {
        0 -> "不受制"
        1 -> "受伤一次"
        2 -> "二次受伤"
        3 -> "三次受伤"
        else -> "受伤${n}次"
    }

    /** 五类之克泄耗者（财、官杀、食伤） */
    private fun shiShenKeXie(lei: YunBoShiShenLei): Boolean =
        lei == YunBoShiShenLei.CAI || lei == YunBoShiShenLei.GUAN_SHA || lei == YunBoShiShenLei.SHI_SHANG

    /** 支生干（第二章·地支作用·1：生金者唯湿土辰丑——未戌不生金） */
    private fun zhiShengGan(b: EarthlyBranch, s: HeavenlyStem): Boolean =
        b.element.generates == s.element && !(ganTu(b) && s.element == Element.METAL)

    /** 衰旺之度（第八章·八），以令支论；金生于未戌月——未戌不生金而藏火克金（第七章·五例1「辛金日元生于未月弱」、七例3「生于戌月弱」），作最衰 */
    private fun wangDuOfZhi(el: Element, lingBranch: EarthlyBranch): Int =
        if (el == Element.METAL && ganTu(lingBranch)) 0 else shuaiWangDu(el, wuJiOf(lingBranch).ling)

    /**
     * 干之根（【基线】，从格之判用）：坐支本气与之同属或生之（戊己之于辰丑、庚辛之于未戌不为根——第六章·4、第二章·地支作用·1），
     * 或坐支藏干中有与之同属者（第八章例一「癸水……坐下有根」之类；壬辰、癸丑通根身库——第六章·9）
     */
    private fun ganYouGen(stem: HeavenlyStem, b: EarthlyBranch): Boolean {
        val el = stem.element
        val benQi = (b.element == el || zhiShengGan(b, stem)) &&
            !(el == Element.EARTH && (b == EarthlyBranch.CHEN || b == EarthlyBranch.CHOU)) &&
            !(el == Element.METAL && ganTu(b))
        val cang = branchHiddenStems.getValue(b).any { it.element == el } &&
            !(el == Element.EARTH && (b == EarthlyBranch.CHEN || b == EarthlyBranch.CHOU)) &&
            !(el == Element.METAL && ganTu(b))
        return benQi || cang
    }

    /**
     * 一字之于日主之生扶（【基线】，从格之判用）——印枭、比劫为生扶，余为克泄耗；不入生扶者：辰丑之于戊己土（第六章·4）、
     * 未戌之于庚辛金（第二章·地支作用·1）；以藏干入生扶者：未戌之于丙丁火（例十六「时支戌土可以帮身」、例二十「丁未……强根」）、
     * 辰丑之于壬癸水（第六章·9「壬辰、癸丑通根身库」、六例2「丑土……为癸水用神之根」）——**二者唯日支论**：
     * 通根身库者，天干坐于其库之上（第六章·9 所举丙戌、丁未、壬辰、癸丑皆干支一体），日主之库唯日支当之；
     * 他位之未戌、辰丑，于日主为财官，不入生扶（四节·（十五）又例 乙巳 癸未 癸未 丙辰「此命局从弱格」——
     * 时支辰为官杀；原宽读〔不拘位序〕于此作身弱格（扶抑），与师不合；收窄后已授诸盘无一翻动；第十一章三节·八 克妻二婚例 绥凌张某〔同盘重出〕「辰土虽为湿土却不为癸水之根」——他位之辰于壬癸日主不为根，师有明文，「唯日支论」仍为基线）。
     * 返回（五类，是否生扶）。
     */
    private var riZhi: EarthlyBranch? = null

    /**
     * 最近一次 [geJuNotes] 所判「一字之于日主」之表（生扶与否、有力与否、所以然）——供 [liuQinNotes] 记正印、偏印之生身与否
     * （第十一章一节·四例1「局中有正偏二印均生身，有二母之象」）；[geJuNotes] 每次调用先清后设。
     */
    private var shengFuZi: List<GeZi> = emptyList()

    private fun shengFuOf(dayEl: Element, el: Element, branch: EarthlyBranch?): Pair<YunBoShiShenLei, Boolean> {
        val lei = shiShenLeiOf(dayEl, el)
        val buBang = branch != null && (
            (dayEl == Element.EARTH && lei == YunBoShiShenLei.BI_JIE && (branch == EarthlyBranch.CHEN || branch == EarthlyBranch.CHOU)) ||
                (dayEl == Element.METAL && lei == YunBoShiShenLei.YIN_XIAO && ganTu(branch))
            )
        if (buBang) return lei to false
        val cangGen = branch != null && branch == riZhi &&
            ((dayEl == Element.FIRE && ganTu(branch)) || (dayEl == Element.WATER && (branch == EarthlyBranch.CHEN || branch == EarthlyBranch.CHOU)))
        if (cangGen) return YunBoShiShenLei.BI_JIE to true
        return lei to (lei == YunBoShiShenLei.YIN_XIAO || lei == YunBoShiShenLei.BI_JIE)
    }

    /** 一字之于日主：位名、字、五行、地支、五类、是否生扶、是否有力、所以然 */
    private class GeZi(
        val label: String,
        val name: String,
        val el: Element,
        val branch: EarthlyBranch?,
        val lei: YunBoShiShenLei,
        val shengFu: Boolean,
        val youLi: Boolean,
        val why: String,
        /** 空亡之支（月支、时支之落旬空者——第十章四节·一（一））：不以力论，不计其字 */
        val kong: Boolean = false,
    )

    /**
     * 格局之判（第九章·一 扶抑格、二 从格）——【基线】，师未授机械之判法，取其定义之最狭读：
     * - **从弱**（「八字命局日元无根亦无印比帮扶，满局克泄日主」「弱而无根，或无半点生扶日元之物」；诸例又见虚浮无根、受伤无力之印比不改其从——
     *   四例4「时干庚金虚浮无根帮身力弱，此命只能从弱」、五例1「年支申金二次受伤无力帮身」）＝日元弱而**无有力之生扶**：
     *   生扶之支——净受伤（受制并「生同柱克泄耗之干」之泄伤、减得生）不逾一次者为有力（日支二次受伤而制神皆受伤者仍有生身之力——七例3）；
     *   **年支不邻日支，不直接生身**（第十章·一 4「年干年支不与日干日支发生直接作用」；第十一章一节二例3「年干支壬子水不生日元乙木」——「不发生直接作用」施于「生扶有力与否」为【基线】，待师示）；
     *   **日主无根（坐下之支不帮扶）而弱者，时支之印衰于季令（休、囚、死）又不得生者不生日元**（第十一章一节三例2「时支午火不生日元己土」；
     *   同式者第九章二例1「时支寅木印星……不生日元丙火」、第十章二节六例三「时支丑土受伤又不生辛金」——旺相于季令或得生者、日主有坐下之根者不在此例；【基线】，待师示）；
     *   **时支之印为偏印者，虽得生亦不生日元**（第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子「乙木日元从弱」、二节九例 绥凌刘某 甲午 丁丑 乙酉 丙子「此命局从弱格」——
     *   时支子得日支酉之生；正印得生者不在此例——光绪皇帝「时支寅木帮身为用」；2026-12-31，【基线·正偏印之别为归纳】，待师示）；
     *   生扶之干——唯贴日干之月干、时干（七例4「癸水在年干不直接生乙木」）坐下有根而不为邻干所克、所合、所冲、所化泄者为有力；
     *   生同柱克泄耗之干者，其支之生扶尽失（四例1「时支卯木又被时干丁火化泄」、第九章例一「时支寅木……被庚金盖头克」）；
     *   所从之五行取克泄耗之最多者（财／官杀／食伤）。
     * - **从强**（「日元生于印月，重重印来生扶日元……四柱中无比劫帮扶，财官食伤衰于月令或不见」为从印；「生于印比禄刃月，财官伤无或衰于月令，
     *   禄刃重重」为从比）＝日元旺而**生扶之字不啻三、克泄耗之字不见或皆无力**（虚浮无根、为邻干所克合冲泄、或不得令而净受伤——
     *   例八「丑戌互刑均受伤」、例十九「局中伤食被制已经担不起命局用神之力」；得令者虽伤犹有力——例十七「申虽两次受克但其根不拨」；
     *   **克泄耗之干坐于衰于月令而又受伤、不得生之支者，其根无力、干亦无力**——第十一章三节 续例 绥凌丁某「年支卯木生于申月很弱又被申金克伤，
     *   甲乙木自然无力耗身」；**月支（不空）即日主之禄刃而日元旺、财官皆无力者，不设「不啻三」之限**——同例「甲乙木自然无力耗身，庚金日元只能从强」（生扶唯月支申〔禄〕一字）；
     *   二者皆【基线·唯此一例所本，待师示】，唯施于从强之判；
     *   **与邻干相合（互绊）之干，其生坐支之得生不计**——第十一章三节·五 离婚 乙巳 庚辰 庚寅 甲申「年干乙木被月干庚金合绊无力，年支巳火生于辰月弱又被辰土晦伤，
     *   庚金日元从强格」（不受制之支不以此论——第八章二例二 医院田某；【基线·唯此一例所本，待师示】，唯施于从强之判）；
     *   **坐下（日支）为食伤、一次受伤犹可用而其五行不旺于（代）令者，碍从强**——第十一章三节·七 婚姻不顺例 2）绥凌史某 乙卯 戊子 丙辰 乙未「坐下辰土晦丙火，
     *   丙火虽旺不从，身旺用财官伤」（所本明文：第七章·八例「只有伤食旺于月令并且泄身有力时才可能从强用伤食」；【基线·唯此一例所本，待师示】，唯施于从强之判）。
     * - 余为扶抑格（「日元要么是旺，要么是弱，但都不至于太旺、太弱」）。
     * 返回（格局之名，判语诸行）；旺衰待决者（「待决」，空）。
     */
    private fun geJuNotes(
        bazi: BaziResult,
        zhiYong: List<YunBoZhiYong>,
        zhiLiDu: List<YunBoZhiLiDu>,
        verdict: String,
        riZhiJinShi: Boolean,
    ): Pair<String, List<String>> {
        shengFuZi = emptyList()
        if (verdict == "待决") return "待决" to emptyList()
        val day = bazi.dayPillar.stem
        val dayEl = day.element
        val lingBranch = lingBranchOf(bazi)
        val lingLi = if (lingIsMonth(bazi)) 1 else 0
        riZhi = bazi.dayPillar.branch
        // 令之制神皆受伤则不任制——令虽三次受制仍然有力量（第七章·七例1「月令子水虽然三次受制但是仍然有力量……并非从弱格」）
        val lingZs = zhiShen(PillarBranchLabels[lingLi] + lingBranch.chinese, bazi, zhiYong)
        val lingZhiShenJieShang = lingZs.isNotEmpty() && lingZs.all { it.second }
        val heRuoZhe = YunBoDiZhi.heRuoZhe(bazi, zhiYong)
        // 第十章四节·一（一）2、3：空亡之月支、时支「等于没有」「分析旺衰时不予考虑」——生扶、克泄耗皆不以力论，亦不计其字
        val kongZhi = kongZhiOf(bazi).toSet()
        // 日主无根——坐下之支不帮扶（非比劫之根、亦非印星；辰丑之于戊己土、未戌之于庚辛金不帮扶）
        val riZhiBuBangFu = !shengFuOf(dayEl, bazi.dayPillar.branch.element, bazi.dayPillar.branch).second
        val zi = mutableListOf<GeZi>()
        bazi.pillars.forEachIndexed { i, p ->
            val ls = "${PillarStemLabels[i]}${p.stem.chinese}"
            val lb = "${PillarBranchLabels[i]}${p.branch.chinese}"
            val (sl, ssf) = shengFuOf(dayEl, p.stem.element, null)
            if (i != 2) {
                // 干：唯月干、时干贴日干而能生身；须坐下有根，不为坐支或邻干所克、所合、所冲、所化泄
                val b = p.branch
                // 【明文所及·判法补及，2026-12-30】干之根落空亡（月支、时支之在旬空者——第十章四节·一（一）「月支，等于没有」
                //   「时支……分析旺衰时不予考虑」）者不计其根：第十一章四节·一 子女贤孝例（坤）戊寅 庚申 癸未 甲寅「月令申金空亡，癸水日元生于寅年弱，
                //   月干庚金生于寅年弱又无根」——月干庚坐申、申空亡，师曰无根；引擎原以庚坐申有根、无伤为有力之生扶，作身弱格（扶抑）。
                //   [youLiOfGan]、[tieGanYinBiYouLi]、合身之官杀干坐下有根之判同此。全量快照（二百一十六盘）：师断有格局之盘中格局之变者唯此盘
                //   （身弱格→从弱格·从食伤（从儿））；判语之变而格局不变者三（第八章例一 癸巳 甲子 丁酉 甲辰 之时干甲坐辰空亡、第七章六例3 之月干丁坐卯空亡、
                //   三之例1 绥凌田某之月干戊坐午空亡）。【唯此一例所本，待师示】
                val root = ganYouGen(p.stem, b) && i !in kongZhi
                val keJi = ganShouShang(bazi, i) || (b.element.controls == p.stem.element && !(p.stem.element == Element.WATER && (b == EarthlyBranch.CHEN || b == EarthlyBranch.CHOU)))
                val xie = listOf(i - 1, i + 1).filter { it in 0..3 && it != 2 }.any { p.stem.element.generates == bazi.stems[it].element }
                val youLi = tieGanYinBiYouLi(dayEl, bazi, i)
                val why = when {
                    !ssf -> "克泄耗"
                    i != 1 && i != 3 -> "不贴日干，不直接生身"
                    !root -> if (i in kongZhi && ganYouGen(p.stem, b)) "虚浮无根（坐下${b.chinese}空亡——等于没有，分析旺衰时不予考虑）" else "虚浮无根（坐下${b.chinese}不比不生）"
                    keJi -> "受伤（为坐支或邻干所克合冲）"
                    xie -> "为邻干所化泄"
                    else -> "贴日干、坐下有根、无伤——有力"
                }
                zi += GeZi(ls, p.stem.chinese, p.stem.element, null, sl, ssf, youLi, why)
            }
            val (bl, bsf) = shengFuOf(dayEl, p.branch.element, p.branch)
            val zd = zhiLiDu[i]
            val s = p.stem
            // 支生同柱之干者，是支之泄伤；干为日主或比劫者非伤（例十三戊午；第十章例2 月令巳生己土亦计）
            val (gl, _) = shengFuOf(dayEl, s.element, null)
            val diverted = s != day && zhiShengGan(p.branch, s) && s.element != dayEl
            // 四例1「日支子水受月令午火一次冲伤，又受时支卯木二次泄伤」——泄于他支亦计受伤；生同柱之干者别计
            val xieTa = zd.events.count { it.endsWith("→ 泄（减力）") && !it.contains("（同柱支生干）") }
            val net = maxOf(0, zd.zhi + xieTa + (if (diverted) 1 else 0) - zd.zeng)
            val isKong = i in kongZhi
            // 第十章·二「相合为双方均受伤，旺者受伤力轻，弱者受伤力重」——生扶之支为相合中减力之季令弱者，其合绊之伤以重计（多一次）：
            // 四节·（十四）张震寰将军 乙卯 丙戌 乙酉 壬午「年支卯木合绊戌土……本命局从弱格」——年支卯（比肩）合绊于当令之月支戌，受制虽止一次而无从帮扶。
            // 唯施于从格之判「生扶有力与否」——旺衰、力度簿不改（并入力度簿则二节例三 庚申日坐申合绊于巳者由旺转弱，翻相合之例）；【基线·待师示】
            val heRuo = i in heRuoZhe
            val net2 = net + (if (heRuo) 1 else 0)
            val byNet =
                net <= 1 || (i == 2 && net == 2 && !riZhiJinShi) || (i == lingLi && net <= 2) || (i == lingLi && lingZhiShenJieShang)
            // 【基线·待师示】年支之印比不邻日支，不直接生身——与年干「不贴日干，不直接生身」同出第十章·一 4「年干年支不与日干日支发生直接作用」（原句年干、年支并举——年支之不直接生身自此有明文可本，唯施于从格之判为其【基线】）；
            // 第十一章一节二例3 乾 壬子 戊申 乙未 辛巳「年干支壬子水不生日元乙木，乙木日元从弱格」（年支子为偏印、无伤而得申之合绊增力，
            // 引擎原计为有力之生扶、作身弱格——与师不合）。唯施于从格之判「生扶有力与否」——旺衰、力度簿、从强之「生扶之字」不改；
            // 代令之年支（月令空亡以年支为令）之于旺衰另由令之途论之。全量：已授诸盘之格局无一翻动。【基线所本唯此一例，请师核】
            val nianZhiBuShen = i == 0
            val youLi0 = bsf && !diverted && !isKong && !nianZhiBuShen && (
                net2 <= 1 || (i == 2 && net2 == 2 && !riZhiJinShi) || (i == lingLi && net2 <= 2) ||
                    (i == lingLi && lingZhiShenJieShang)
                )
            // 【基线·待师示】日主无根（坐下之支不帮扶——非比劫之根、亦非印星）而弱者，时支之印衰于季令（休、囚、死）又不得生者，不生日元——
            // 第十一章一节三例2 兰西县王某 庚申 庚辰 己酉 庚午「时支午火不生日元己土，己土日元从弱」（午·辰月休、不得生）；
            // 同式已授者二，皆由不合转合：第九章二例1 张某 癸未 戊午 丙辰 庚寅「时支寅木印星生于午月弱又被庚金克制，而且不生日元丙火」、
            // 第十章二节六例三 丙午 丁酉 辛未 己丑「时支丑土受伤又不生辛金，辛金日元从弱」。
            // 不在此例：时支之印旺相于季令或得生者（四节十一·论格局高低 2之例「时支寅木旺化官为用」、光绪皇帝「时支寅木帮身为用」）；
            // 日主有坐下之根或印星者（张作霖「辰、丑为局中最得力的用神」——庚坐辰为坐下之印，时支丑虽死于季令犹有力）；
            // 比劫之支为根（十一章一节一例2「时支卯木无伤可帮扶乙木」）；时干之印别论（第七章首例「时干丁火坐下有根生身为用」）。
            // 时支之印虽不生日元，犹为同柱比劫之根（第六章·3 例「时支午火受伤一次可生戊土比肩，身弱不从」）。
            // 唯施于从格之判「生扶有力与否」——旺衰、力度簿、从强之「生扶之字」不改。所不及（仍与师断不合）：四节二例2 小布什（时支辰·午月相——师「从弱」，
            // 以辰为壬水之根不以印论）、十一章一节三例1 绥凌田某（时干丙——师「生而不起」）〔二节九例 绥凌刘某 2026-12-31 由增「偏印虽得生亦不生日元」一端而及，见下〕
            // 【2026-12-31 增一端·基线，待师示】时支之印为**偏印（枭）**者，虽得生亦不生日元——第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子「乙木日元从弱，
            //   取财官伤为用」（时支子·戌月死、得日支酉之生一次，引擎原以之为有力之生扶，作身弱格〔扶抑〕）、同日时柱之二节九例 绥凌刘某 甲午 丁丑 乙酉 丙子
            //   「此命局从弱格……时支子水泄酉金不吉」：上列「不生日元」已授诸例，其印为偏印者五（午之于己、寅之于丙、丑之于辛、子之于乙、申之于壬；
            //   一节六例3 绥凌郑某「时支卯木不生身」之卯为丙之正印——彼以受制二次而无力论、不得生），
            //   而得生、旺相而师以为用者皆正印（光绪皇帝 辛未 丙申 丁亥 壬寅「时支寅木帮身为用」——申月死而得生二；四节十一·2之例 戊申 癸亥 丁亥 壬寅
            //   「时支寅木旺化官为用」；二节三例二 荣某「时支巳火泄卯木生时干己土比肩帮身为用」）。正印得生者仍不在此例。
            //   全量快照（二百一十九盘）：格局之变者四——本例、二节九例、第三节·六亲作用论 例2 乙巳 壬午 壬寅 戊申 由身弱格（扶抑）转从弱格（与师合），
            //   第七章例二十一 甲午 甲戌 丁酉 癸卯 转从弱格（师曰从强，仍不合）；相合之盘无一翻动。正偏印之别为归纳，师未言其由，请师示。
            val pianYin = tenGodOfBranch(day, p.branch).chinese == "偏印"
            val yinZhiBuSheng = riZhiBuBangFu && bsf && bl == YunBoShiShenLei.YIN_XIAO && i == 3 && youLi0 && (zd.zeng == 0 || pianYin) &&
                (zd.state == WangXiang.XIU || zd.state == WangXiang.QIU || zd.state == WangXiang.SI)
            val youLi = youLi0 && !yinZhiBuSheng
            // 因「受伤力重」而由可用转无力者——注文述其由
            val heDuo = bsf && !diverted && !isKong && heRuo && byNet && !youLi
            val why = when {
                !bsf -> if (shiShenKeXie(bl)) "克泄耗" else "不帮扶（另列）"
                diverted -> "生同柱之干${s.chinese}（${gl.chinese}）而化泄——生扶尽失"
                isKong -> "空亡——等于没有，分析旺衰时不予考虑，看成弱（第十章四节·一（一）${if (i == 1) "2" else "3"}）"
                nianZhiBuShen -> "不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」）"
                yinZhiBuSheng -> if (zd.zeng == 0) {
                    "印星在时支、衰于季令（${zd.state.chinese}之地）而不得生——不生日元（第十一章一节三例2「时支午火不生日元己土」）"
                } else {
                    "印星（偏印）在时支、衰于季令（${zd.state.chinese}之地），虽得生${zd.zeng}次亦不生日元（第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子「乙木日元从弱」；" +
                        "二节九例 绥凌刘某 甲午 丁丑 乙酉 丙子「此命局从弱格」——【基线，待师示】）"
                }
                heDuo -> "生扶、合绊之季令弱者受伤力重（第十章·二）——净受伤${net}次而无力"
                net == 0 -> "生扶、无伤"
                youLi && net >= 2 && i == lingLi && lingZhiShenJieShang -> "生扶、净受伤${net}次而制神皆受伤——仍然有力量（第七章·七例1）"
                youLi -> "生扶、净受伤${net}次（犹可用）"
                else -> "生扶、净受伤${net}次（无力）"
            }
            zi += GeZi(lb, p.branch.chinese, p.branch.element, p.branch, bl, bsf, youLi, why, kong = isKong)
        }
        shengFuZi = zi.toList()
        fun names(pred: (GeZi) -> Boolean) = zi.filter(pred).joinToString("、") { it.label }
        fun youLiNames() = zi.filter { it.shengFu && it.youLi }.joinToString("、") { "${it.label}（${it.why}）" }
        fun wuLiNames() = zi.filter { it.shengFu && !it.youLi }.joinToString("、") { "${it.label}（${it.why}）" }
        val head = "第九章·格局【基线】：扶抑格者日元或旺或弱而不至于太旺、太弱；从弱者「无根亦无印比帮扶，满局克泄日主」，" +
            "从强者「重重印比生扶，财官伤无或衰于月令」；生扶有力与否——支以净受伤不逾一次为限（日支二次受伤而制神皆受伤者犹有力），" +
            "相合中减力之季令弱者受伤力重、其伤以重计（第十章·二），" +
            "干唯贴日干而坐下有根、无伤者，年干不贴日干、年支不邻日支，皆不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」）；生同柱之干（非比劫）者其支之生扶尽失；" +
            "日主无根者，时支之印衰于季令而不得生者不生日元（第十一章一节三例2「时支午火不生日元己土」），其印为偏印者虽得生亦然（第十一章四节·三「乙木日元从弱」——【基线，待师示】）；" +
            "空亡之月支、时支等于没有、分析旺衰时不予考虑（第十章四节·一（一））。"
        if (verdict == "身弱") {
            val wuLi = wuLiNames()
            if (zi.any { it.shengFu && it.youLi }) {
                return "身弱格（扶抑）" to listOf(
                    "${head}本局：日元弱而犹有力之生扶——${youLiNames()}；" +
                        (if (wuLi.isNotEmpty()) "无力之生扶：$wuLi；" else "") +
                        "弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。",
                )
            }
            val groups = listOf(
                YunBoShiShenLei.GUAN_SHA to "从官杀", YunBoShiShenLei.CAI to "从财", YunBoShiShenLei.SHI_SHANG to "从食伤（从儿）",
            )
            val cnt = groups.associate { (lei, _) -> lei to zi.count { it.lei == lei && !it.shengFu && !it.kong } }
            val m = cnt.values.maxOrNull() ?: 0
            val top = groups.filter { cnt.getValue(it.first) == m && m > 0 }
            if (top.isEmpty()) {
                return "从弱格" to listOf("${head}本局：日元弱、生扶皆无力（${wuLi.ifEmpty { "局中无生扶" }}）而克泄耗亦无——无从所从，待师示。")
            }
            val sub = top.joinToString("、") { it.second }
            val desc = groups.joinToString("、") { "${it.second.substringBefore("（")}（${it.first.chinese}）${cnt.getValue(it.first)}字" }
            val quXiang = when {
                top.size > 1 -> ""
                // 判语加注（2027-01-02，判法不动）——第十一章四节·例 上集从某〔乾〕甲辰 戊辰 乙未 庚辰「乙木日元从弱」「（从弱格）」：
                // 「局中财星旺却不为富命，此命子女亦不吉。时干庚金官星旺合身却为官很小，仅为小队队长。此命为何不富，无官？ 易友按云博的分析方法可以断出。」——
                // 财星旺而非必富；其由此处未言、以为习题，待师示。贫富、官之大小不判，唯缀此条以免与师断相抵。
                top[0].first == YunBoShiShenLei.CAI -> "从财入格者，因财星独旺，得运助为大富之命；若有食神生之则更佳，必为富甲一方之人。" +
                    "（从财非必富——第十一章四节·例 上集从某〔乾〕甲辰 戊辰 乙未 庚辰「局中财星旺却不为富命，此命子女亦不吉。时干庚金官星旺合身却为官很小，仅为小队队长。此命为何不富，无官？ 易友按云博的分析方法可以断出。」——其由讲义于此未明言，待师示；贫富、官之大小不判）"
                top[0].first == YunBoShiShenLei.GUAN_SHA ->
                    "从官格主贵，尤其局中官杀逢生时主大贵；最喜财星生官杀，必主富贵双全；食伤制官杀而支中再现，必为凶。"
                else -> "从食伤者主智；食伤在局中具有两重以上功能时，主名声远大；官杀为喜用神，无财为美。"
            }
            // 【明文】用神之旺有其度（二）——第十章四节·（十一）论格局高低 8 之例 坤 丁巳 乙巳 庚午 丙戌「此命从官格……局中官过旺反而无官（物极必反），
            // 局中无印泄官反而不吉」：从官杀而官杀之五行当令、满亢乘之数（KANG_CHENG_MIN_COUNT）、局中无印来泄（空亡者不计）者，缀一条——
            // 只列事实，格局高低不判；从财、从儿未有其例，不缀（从财——第十一章四节·例 上集从某〔乾〕甲辰 戊辰 乙未 庚辰「局中财星旺却不为富命」「此命为何不富，
            // 无官？ 易友按云博的分析方法可以断出」：财土当令而五字、局中无食伤，师未言其由——物极必反与否未可知，故不缀此条，2027-01-02 起唯于从财之判语缀
            // 「从财非必富」一条〔见上 quXiang〕；从儿未有其例，不缀）
            val guanEl = Element.entries.first { it.controls == dayEl }
            val guanN = bazi.pillars.sumOf { p -> (if (p.stem.element == guanEl) 1 else 0) + (if (p.branch.element == guanEl) 1 else 0) }
            val guanWangJi = top.size == 1 && top[0].first == YunBoShiShenLei.GUAN_SHA && lingBranch.element == guanEl &&
                guanN >= KANG_CHENG_MIN_COUNT && zi.none { it.lei == YunBoShiShenLei.YIN_XIAO && !it.kong }
            return "从弱格·$sub" to listOf(
                "${head}本局：日元弱而无有力之生扶" + (if (wuLi.isNotEmpty()) "——$wuLi" else "——局中无印比之字") +
                    "；克泄耗：$desc——从其旺者：从弱格·$sub。",
                "用神为财、官、伤，忌神为印枭、比劫（与上方用神忌神之读同，以从格为准）；无论从官、从财、从儿皆以身弱为佳，以身旺运为忌——" +
                    "凡行身旺运不吉或应凶。" + quXiang +
                    (if (guanWangJi) {
                        "惟官杀之${guanEl.chinese}当令而${guanN}字、局中无印来泄——用神（官杀）旺极，物极必反（第十章四节·（十一）8「用神旺有一定限度，" +
                            "过旺者为物极必反，格局反而不高」；同节之例 坤 丁巳 乙巳 庚午 丙戌「局中官过旺反而无官（物极必反），局中无印泄官反而不吉」）——格局高低不判。"
                    } else {
                        ""
                    }),
            )
        }
        // 身旺（空亡之月支、时支等于没有——不计其字，不以力论）
        val shengFuN = zi.count { it.shengFu && !it.kong }
        val keXie = zi.filter { !it.shengFu && shiShenKeXie(it.lei) }
        // 【基线·待师示】与邻干五合（互绊）之干，其生坐支之得生不计——唯施于从强之判「财官支有力与否」：第十一章三节·五 离婚 乙巳 庚辰 庚寅 甲申
        // 「年干乙木被月干庚金合绊无力，年支巳火生于辰月弱又被辰土晦伤，庚金日元从强格」——年支巳（七杀）为月支辰所晦一次、得年干乙之生一次（同柱干生支），
        // 引擎原以相抵（净受伤 0）计为有力之官而碍从强；乙既与庚合绊，其生巳之力不计——巳净受伤一次、不得生而无力。不受制之支不以此论（第八章二例二 医院田某
        // 戊申 癸亥 甲午 丁卯——年干戊与月干癸合绊，年支申「泄戊土不吉为用神启了忌神作用」：申不受制，仍有力而碍从强）；干自身无伤者自不在此例；
        // 从弱之判（生扶之支得生）亦不涉。力度簿、旺衰不改。全量：已授诸盘之格局无一翻动。【基线所本唯此一例，请师核】
        val heBanGan = { i: Int -> listOf(i - 1, i + 1).any { j -> j in 0..3 && WU_HE[bazi.stems[i]]?.first == bazi.stems[j] } }
        val zengXiaoOf = { i: Int -> if (heBanGan(i)) zhiLiDu[i].events.count { it.contains("（同柱干生支）") } else 0 }
        val netOf = { g: GeZi ->
            if (g.branch == null) {
                -1
            } else {
                val i = PillarBranchLabels.indexOfFirst { g.label.startsWith(it) }
                val zd = zhiLiDu[i]
                val s = bazi.pillars[i].stem
                maxOf(0, zd.zhi + (if (s != day && s.element != dayEl && zhiShengGan(g.branch, s)) 1 else 0) - zd.zeng + zengXiaoOf(i))
            }
        }
        // 既逢生又受制者相抵——得生之支犹有力（第十章例1 绥凌庄某「坐下申金与时干庚金耗身为用，此命身旺不从」）
        val zhiWuLi = { g: GeZi ->
            if (g.branch == null) {
                false
            } else {
                val i = PillarBranchLabels.indexOfFirst { g.label.startsWith(it) }
                zhiLiDu[i].zeng - zengXiaoOf(i) == 0 && netOf(g) >= 1 && wangDuOfZhi(g.el, lingBranch) < 3
            }
        }
        // 【基线·待师示】克泄耗之干，其根（坐下之支）衰于月令而又受伤、不得生者——根无力，干亦无力（「虚浮无根」之延伸；判式同克泄耗之支之「不得令而净受伤」）：
        // 第十一章三节 续例 绥凌丁某 乙卯 甲申 庚子 壬午「时支午火官星被二次克伤无力，年支卯木生于申月很弱又被申金克伤，甲乙木自然无力耗身，
        // 庚金日元只能从强」——年干乙坐卯为根、无克无生，以卯（季令处死之地、为月支申所克一次、不得生）之故而无力。唯施于从强之判「财官有力与否」——
        // 旺衰、力度簿、生扶之干（tieGanYinBiYouLi——第十一章一节六之例6「时干庚金以时支申金为根（一次受伤）可生身为用」）不改。
        // 全量：已授诸盘之格局无一翻动。【基线所本唯此一例，请师核】
        val genWuLi = { g: GeZi ->
            val i = PillarStemLabels.indexOfFirst { g.label.startsWith(it) }
            val zd = zhiLiDu[i]
            zd.zhi >= 1 && zd.zeng == 0 && wangDuOfZhi(bazi.pillars[i].branch.element, lingBranch) < 3
        }
        // 【基线·待师示】贴日干之官杀干与日干五合（互绊）而坐下有根者，虽合绊受伤亦碍从强（计入「财官有力」——从旺不成，身旺用财官伤）：
        //   第十一章三节·十 续例二（坤）己亥 癸酉 乙卯 庚辰「时干庚金坐下有辰土生合身为用，身旺用财官伤」「乙庚合庚亦受伤，庚金无力」
        //   ——时干庚为日干乙所合绊（受伤）而坐下辰土生之；同「贴日干之官杀与日干相冲者，虽自身受伤亦碍从强」（第三节·九例3）之例。
        //   坐下无根者不涉（虚浮无根）；非官杀之干不涉；唯施于「财官有力与否」之判。【基线·唯此一例所本，待师示】
        val heShenYouGen = { g: GeZi ->
            g.branch == null && g.lei == YunBoShiShenLei.GUAN_SHA &&
                listOf(1, 3).any { j -> PillarStemLabels[j] + g.name == g.label && WU_HE[day]?.first == bazi.stems[j] && j !in kongZhi && ganYouGen(bazi.stems[j], bazi.pillars[j].branch) }
        }
        val youLi = { g: GeZi -> if (g.branch == null) ((youLiOfGan(bazi, g) && !genWuLi(g)) || heShenYouGen(g)) else !g.kong && !zhiWuLi(g) }
        // 【基线】从强（第九章·二「在从强格中，若有食伤出现，伤食在格局中泄身，行食伤运亦吉」；第八章例「只有伤食旺于月令并且泄身有力时
        // 才可能从强用伤食」）：财、官杀须皆有力者无；克泄耗之月令须净受伤逾二次方无力（月令本占 50%——二次受制犹「属身旺用酉」第七章例三）；
        // 食伤有力无力皆不碍——有力者曰「从强用伤食」（第十章二节二例2 海伦某女「伤食泄身为用，从强用伤食」、八章三例一之日干癸水）。
        val lingLabel = PillarBranchLabels[lingLi] + lingBranch.chinese
        val isLing = { g: GeZi -> g.label == lingLabel }
        val caiGuan = keXie.filter { !isLing(it) && it.lei != YunBoShiShenLei.SHI_SHANG }
        // 「启了好作用」（【基线】第十章二节六例2 王庆提供「亥水官星泄酉金财星启了好作用」）：有力之财官支，其在局中之力唯用以减
        // 克泄耗之支之力者，不碍从强（年支亥泄月令酉；八章五例之年支酉合绊月令辰——师曰「反旺必从」）；**与生扶之支六合合绊而令其增力者亦不碍**
        // （第十章四节·九例1 辛亥 庚寅 丙戌 辛卯「年支亥水生月令寅木不克身，丙火日元从旺格」——寅亥合绊、月支寅增力）；减生扶之支之力、克日元或
        // 生扶之干、或无减克泄耗之力者（八章二例二之年支申生月支亥——生而不合，师曰「为用神启了忌神作用」）则碍；有力之财官干恒碍（第十章二例3
        // 「身旺不从取官伤为用」——年干戊）
        val shengFuZhi = zi.filter { it.shengFu && it.branch != null }.map { it.label }.toSet()
        fun aiCongQiang(g: GeZi): Boolean {
            val gz = g.branch?.chinese ?: return true
            val i = PillarBranchLabels.indexOfFirst { g.label.startsWith(it) }
            val p = bazi.pillars[i]
            if ((i == 2 || p.stem.element == dayEl || p.stem.element.generates == dayEl) && p.branch.element.controls == p.stem.element) return true
            var jianKeXie = false
            for (z in zhiYong) {
                val parts = z.pair.split("—")
                if (parts.getOrNull(0) != g.label && parts.getOrNull(1) != g.label) continue
                val other = if (parts[0] == g.label) parts[1] else parts[0]
                // 六合合绊而令生扶之支增力——其力用以生扶而不克身（化官生印），不碍
                val heBan = z.text.contains("合绊") && z.text.take(2).contains(gz) && z.text.take(2).contains(other.last())
                if (heBan && other in shengFuZhi && z.effects.any { it.startsWith(other) && it.contains("增力") }) return false
                if (!z.effects.any { it.startsWith(other) && (it.contains("减力") || it.contains("受伤")) }) continue
                if (other in shengFuZhi) return true
                jianKeXie = true
            }
            return !jianKeXie
        }
        // 有力之财官，非「启了好作用」者碍从强
        val qiHao = caiGuan.filter { youLi(it) && !aiCongQiang(it) }
        val wuLiCaiGuan = caiGuan.none { youLi(it) && !qiHao.contains(it) }
        // 克泄耗之月令：受制二次而又生邻支泄之者，合为三次方无力（王庆提供「月令酉金三次受伤无力」——泄于亥、午克、丁克）——
        // 唯施于从强之判，不改旺衰（并计于旺衰则例二、例十六、三例二、八章三例二皆反旺，与师断弱相反）
        val wuLiLing = keXie.filter { isLing(it) }.all {
            netOf(it) + zhiLiDu[PillarBranchLabels.indexOfFirst { l -> it.label.startsWith(l) }]
                .events.count { e -> e.endsWith("→ 泄（减力）") && e.contains("生") && !e.contains("（同柱支生干）") } >= 3
        }
        // 【明文】第八章·八例「只有伤食旺于月令并且泄身有力时才可能从强用伤食」；第六章·8 冯玉祥（壬午 庚戌 己酉 庚午；第十章四节·（十一）6
        // 同盘重出「从旺用印比，伤被制」）「局中伤食被制已经担不起命局用神之力，己土日元必从旺。从旺用印比……有的书中认为冯玉祥的命局为
        // 身旺用伤是不对的」——**二次受制（及以上）之食伤支不得为「从强用伤食」之用**：虽得同柱之生相抵（净受伤一次）而犹可为根，已担不起
        // 用神之力；一次受制者犹可（第十章二节二例2 海伦某女 日支午受制一次——师曰「从强用伤食」）。唯施于此注，不改格局之判
        // 【基线·待师示】坐下（日支）为食伤而为月令（月支本位、不空）所克者——「重伤」，得生不抵：已担不起命局用神之力，不以伤食为用，亦不碍从强
        // （唯施于从强之判——旺衰、力度簿不改）：第十一章三节·十 丧夫例 海伦周某 癸巳 庚申 癸卯 癸丑「日支卯木生于申月弱又被月令申金重伤
        // 担不起命局用神之力，癸水日元从强」——日支卯（食神）季令处死之地、为月支申所克一次、得日干癸之生一次（相抵），引擎原依「坐下日支为食伤、
        // 一次受伤犹可用而不旺于令者碍从强」作身旺格（扶抑），与师不合；所本明文——第六章·8 冯玉祥「局中伤食被制已经担不起命局用神之力，
        // 己土日元必从旺。从旺用印比」（彼为二次受制，此为月令所克之「重伤」）。不在此例：日支食伤为他支所刑、伤者（第十一章三节·七 婚姻不顺例 2）
        // 绥凌史某 乙卯 戊子 丙辰 乙未——日支辰为时支未所刑一次，师曰「丙火虽旺不从」）；月令空亡者（月支等于没有，不克人）；食伤不在日支者不涉。
        // 全量：二百一十二盘快照按盘配对，读数之变者唯此一盘。【基线·唯此一例所本，待师示】
        val lingKeRiZhi = { g: GeZi ->
            g.branch != null && g.label.startsWith("日支") && 1 !in kongZhi &&
                zhiYong.any { z -> z.pair == "月支${bazi.pillars[1].branch.chinese}—${g.label}" && z.effects.any { it.startsWith(g.label) && it.contains("受克") } }
        }
        fun shouZhiBuYuYi(g: GeZi) = g.branch == null || (!lingKeRiZhi(g) && zhiLiDu[PillarBranchLabels.indexOfFirst { g.label.startsWith(it) }].zhi <= 1)
        val shangShiYouLi = keXie.filter { it.lei == YunBoShiShenLei.SHI_SHANG }.filter { youLi(it) && shouZhiBuYuYi(it) }
        val shangShiErZhi = keXie.filter { it.lei == YunBoShiShenLei.SHI_SHANG }.filter { youLi(it) && !shouZhiBuYuYi(it) }
        // 【基线】贴日干之官杀与日干相冲者（乙辛、丁癸……克身力大），虽自身受伤亦碍从强——从旺不成，身旺用官、伤：
        // 第十章三节九例3（戊寅 甲子 乙酉 辛巳）「此命局从旺不成只能身旺用官、伤。局中官为用被制重为官灾命」、
        // 第七章例八（壬寅 辛亥 乙丑 辛巳）「身旺格……时干辛金受伤，为官灾命」；三例一之月干丁克辛乃异性克力小、不相冲，不碍
        val chongShen = caiGuan.any { g ->
            g.lei == YunBoShiShenLei.GUAN_SHA && g.branch == null &&
                (g.label.startsWith("月干") || g.label.startsWith("时干")) &&
                HeavenlyStem.entries.first { it.chinese == g.name }.let { TIAN_GAN_CHONG[it] == day }
        }
        // 【基线·待师示】月支（不空）即日主之禄刃（比劫）而日元旺、财官皆无力（或唯启好作用）者——从比不设「生扶之字不啻三」之限：
        // 第九章·二「抑不住的称之为从强」「从比：四柱日元生于印比禄刃月，财官伤无或衰于月令，禄刃重重，强旺之极」；
        // 第十一章三节 续例 绥凌丁某 乙卯 甲申 庚子 壬午「庚金日元生于申月旺，时支午火官星被二次克伤无力，年支卯木生于申月很弱又被申金克伤，
        // 甲乙木自然无力耗身，庚金日元只能从强。壬、子水泄身为用，属从强用伤食」——生扶唯月支申（禄）一字而师断从强。
        // 不可再宽：并去字数之限而不拘月支（试读，全量快照）则翻六盘，其三师断身旺格——第十章三节九例2 己酉 甲戌 辛未 癸巳（月令戌空亡、以年支酉〔禄〕为令，
        // 「辛金日元反旺。取甲木、未土、癸水、巳火为用」）、四节（十五）甲寅 庚午 己亥 乙丑（「此命局身旺格易判，日支亥水为用神」）、
        // 第十一章一节六之例2 辛亥 庚寅 丁卯 辛亥（「庚金、辛金财星虽无根但寅卯木也不旺。综合平衡，丁火日元为偏旺不从旺」）——
        // 故唯月支本位为禄刃者论，代令之年支为禄刃者不在此例。唯施于从强之判——旺衰不改。全量：已授诸盘之格局无一翻动。【基线所本唯此一例，请师核】
        val lingLuRen = lingLi == 1 && 1 !in kongZhi && lingBangFu(day, lingBranch).first == YunBoShiShenLei.BI_JIE
        // 【基线·待师示】坐下（日支）为食伤、一次受伤犹可用而其五行不旺于（代）令者——泄身有力而不得为「从强用伤食」，碍从强（不从——身旺用财官伤）：
        // 第十一章三节·七 婚姻不顺例 2）绥凌史某 乙卯 戊子 丙辰 乙未「月令子水空亡，丙火日元生于卯年旺，坐下辰土晦丙火，丙火虽旺不从，身旺用财官伤」
        // （令＝年支卯；日支辰·食神，季令处死之地，为时支未所刑一次——引擎原以克泄耗之支「不得令而净受伤」计之无力，食伤皆无力而从强格·从印）；
        // 所本明文——第七章·八例「只有伤食旺于月令并且泄身有力时才可能从强用伤食」：食伤旺于令而泄身有力者从强用伤食（第十章二节二例2 海伦某女
        // 甲寅 丙寅 甲午 乙丑「日支午火生于寅月旺可以泄甲木日元。甲木日元从强，伤食泄身为用，从强用伤食」——日支午·寅月相；一节四之例1 丁未 戊申 辛亥 庚寅
        // 「辛金日元从强」——日支亥·申月相；三节续例 丁某「壬、子水泄身为用，属从强用伤食」——日支子·申月相），旺于令者不在此例，食伤不在日支者不涉。
        // 不可再宽：并及他位之食伤支（试读，全量快照）则翻第十章二节·六例2 王庆提供 辛亥 丁酉 丙午 乙未（时支未·酉月——引擎注「食伤时支未泄身为用——从强用伤食」，
        // 师曰「月令酉金三次受伤无力，年支亥水泄酉金不克日元丙火，丙火日元从强」）。
        // 唯施于从强之判——旺衰、力度簿不改。全量：已授诸盘之格局无一翻动。【基线所本唯此一例，请师核】
        val riZhiKeXieZi = zi.firstOrNull { it.label.startsWith("日支") && it.lei == YunBoShiShenLei.SHI_SHANG && !it.kong }
        val riZhiShiShangAi = riZhiKeXieZi != null && !lingKeRiZhi(riZhiKeXieZi) &&
            zhiLiDu[2].zhi + zhiLiDu[2].events.count { it.endsWith("→ 泄（减力）") && !it.contains("（同柱支生干）") } - zhiLiDu[2].zeng <= 1 &&
            zhiLiDu[2].state != WangXiang.WANG && zhiLiDu[2].state != WangXiang.XIANG
        // 从强之余条件皆具（唯为坐下食伤所碍者，判语述其由——他故不从者不缀）
        val congQiangYu = shengFuN >= (if (lingLuRen) 1 else 3) && wuLiCaiGuan && wuLiLing && !chongShen
        if (congQiangYu && !riZhiShiShangAi) {
            val yinN = zi.count { it.shengFu && it.lei == YunBoShiShenLei.YIN_XIAO }
            val biN = shengFuN - yinN
            val sub = if (yinN > biN && lingBangFu(day, lingBranch).first == YunBoShiShenLei.YIN_XIAO) "从印" else "从比"
            // 【明文】用神之旺有其度——第七章·九「从旺格按常理局中用神庚金旺吉，但是八字就是这样的……此八字局中庚金用神旺极，无伤食来泄
            // 反而不吉」、第十章四节·（十一）论格局高低 8「用神旺有一定限度，过旺者为物极必反，格局反而不高」（天生哑子 戊申 庚申 庚申 甲申
            // 同盘重出）：日主之五行（比劫——从强用神之主）当令而满亢乘之数（KANG_CHENG_MIN_COUNT）、局中无食伤来泄者，缀此一条——只列事实，格局高低不判
            val riZhuN = bazi.pillars.sumOf { p -> (if (p.stem.element == dayEl) 1 else 0) + (if (p.branch.element == dayEl) 1 else 0) }
            val wuShiShang = zi.none { it.lei == YunBoShiShenLei.SHI_SHANG && !it.kong }
            val yongWangJi = lingBranch.element == dayEl && riZhuN >= KANG_CHENG_MIN_COUNT && wuShiShang
            val keXieText = when {
                caiGuan.isEmpty() -> "局中无财官"
                qiHao.isEmpty() -> "财官皆无力——" + caiGuan.joinToString("、") { it.label }
                else -> {
                    val wu = caiGuan.filter { !qiHao.contains(it) }
                    // 启好之由：减克泄耗之支之力（六例2），或与生扶之支六合合绊而令其增力（四节·九例1）
                    val hao = qiHao.joinToString("；") { g ->
                        val gz = g.branch?.chinese ?: ""
                        val he = zhiYong.mapNotNull { z ->
                            val parts = z.pair.split("—")
                            val other = if (parts.getOrNull(0) == g.label) parts.getOrNull(1) else if (parts.getOrNull(1) == g.label) parts.getOrNull(0) else null
                            if (other != null && other in shengFuZhi && z.text.contains("合绊") && z.text.take(2).contains(gz) &&
                                z.effects.any { it.startsWith(other) && it.contains("增力") }
                            ) {
                                other
                            } else {
                                null
                            }
                        }.firstOrNull()
                        if (he != null) "${g.label}与${he}合绊而令其增力" else "${g.label}所减者唯克泄耗之支之力"
                    }
                    (if (wu.isEmpty()) "财官" else "财官${wu.joinToString("、") { it.label }}无力；") +
                        "${hao}——启了好作用（第十章二节六例2「亥水官星泄酉金财星启了好作用」、第十章四节·九例1「年支亥水生月令寅木不克身」【基线】）"
                }
            }
            val shangShiText = when {
                shangShiYouLi.isNotEmpty() -> "；食伤${shangShiYouLi.joinToString("、") { it.label }}泄身为用——从强用伤食"
                shangShiErZhi.isNotEmpty() ->
                    "；食伤" + shangShiErZhi.joinToString("、") { g ->
                        g.label + "（" + zhiLiDu[PillarBranchLabels.indexOfFirst { g.label.startsWith(it) }].zhiZhi +
                            // 新句唯于「受制一次而为月令所克」者缀——二次受制者本是冯玉祥明文之例，不重缀
                            (if (lingKeRiZhi(g) && zhiLiDu[PillarBranchLabels.indexOfFirst { g.label.startsWith(it) }].zhi <= 1)
                                "，为月令${bazi.pillars[1].branch.chinese}所克——重伤，得生不抵（第十一章三节·十 丧夫例「日支卯木生于申月弱又被月令申金重伤担不起命局用神之力」【基线·待师示】）"
                            else "") + "）"
                    } + "——已担不起用神之力，不以伤食为用（第六章·8 冯玉祥「局中伤食被制已经担不起命局用神之力，己土日元必从旺。从旺用印比」）"
                else -> ""
            }
            val luRenText =
                if (lingLuRen && shengFuN < 3) {
                    "——月支${lingBranch.chinese}为日元之禄刃（比劫），生于禄刃月而财官无力、抑不住（第九章·二「抑不住的称之为从强」），" +
                        "生扶虽未至重重亦从强【基线·待师示】"
                } else {
                    ""
                }
            // 财官支所得之生出自相合互绊之干者——述其不计之由（【基线·待师示】）
            val zengXiaoZi = caiGuan.filter { it.branch != null && zengXiaoOf(PillarBranchLabels.indexOfFirst { l -> it.label.startsWith(l) }) > 0 }
            val zengXiaoText =
                if (zengXiaoZi.isEmpty()) {
                    ""
                } else {
                    zengXiaoZi.joinToString("；", prefix = "；", postfix = "——其得生出自相合互绊之干，不计（【基线·待师示】）") { g ->
                        val i = PillarBranchLabels.indexOfFirst { l -> g.label.startsWith(l) }
                        val partner = listOf(i - 1, i + 1).first { j -> j in 0..3 && WU_HE[bazi.stems[i]]?.first == bazi.stems[j] }
                        "${g.label}之得生（${PillarStemLabels[i]}${bazi.pillars[i].stem.chinese}生${bazi.pillars[i].branch.chinese}）——" +
                            "${PillarStemLabels[i]}${bazi.pillars[i].stem.chinese}与${PillarStemLabels[partner]}${bazi.pillars[partner].stem.chinese}相合互绊"
                    }
                }
            // 判语加注（2027-01-02）：从强格之日支为日干所克者——此伤计入净受伤；师于绥凌庄某（十章三节例一／十一章四节例，同盘重出）曰「坐下申金一次受伤为用，
            //   身旺用财官伤」、于名模林某（十章二节八例一）曰「日支戌土生于亥月弱又被甲木盖头克」——日干克坐支之伤计否，讲义不一；
            //   实验四读皆翻相合之例（日支申另有寅申冲一伤——唯日干克坐支不计则零变；日支克泄耗扣之而净受伤≤1 者不无力——翻六盘相合之例），判法不落，唯注。
            val riGanKeZuoNote =
                if (zhiLiDu[2].events.any { it.contains("（同柱干克支）") && it.startsWith("日干") && it.endsWith("受克（减力）") && caiGuan.any { g -> g.label.startsWith("日支") } }) {
                    "（日支${bazi.pillars[2].branch.chinese}为日干${day.chinese}所克——此伤计入净受伤；师于绥凌庄某「坐下申金一次受伤为用，身旺用财官伤」，于名模林某「日支戌土生于亥月弱又被甲木盖头克」——日干克坐支之伤计否，讲义不一，待师示）"
                } else {
                    ""
                }
            return "从强格·$sub" to listOf(
                "${head}本局：日元旺，生扶${shengFuN}字（${names { it.shengFu && !it.kong }}）$luRenText，$keXieText$zengXiaoText$shangShiText——从强格·$sub。$riGanKeZuoNote",
                "用神为印枭、比劫，忌神为财、官（与上方用神忌神之读同，以从格为准）；行运以不破坏原有格局为美——" +
                    "有食伤者行食伤运亦吉，食伤生财者行财运亦吉；" +
                    (if (sub == "从印") "从印主名气，主人名声远大。" else "从比主富，主人富甲一方。") +
                    (if (yongWangJi) {
                        "惟${dayEl.chinese}当令而${riZhuN}字、局中无食伤来泄——用神旺极，物极必反（第七章·九「局中庚金用神旺极，无伤食来泄反而不吉」、" +
                            "第十章四节·（十一）8「用神旺有一定限度，过旺者为物极必反，格局反而不高」）——格局高低不判。"
                    } else {
                        ""
                    }),
            )
        }
        // 第十章四节·一（一）2、3：空亡之月支、时支等于没有——其名不入「克泄耗」之列（四节·四例7 坤 己未 乙亥 甲申 庚午：时支午空亡）
        val keXieShi = keXie.filter { !it.kong }
        return "身旺格（扶抑）" to listOf(
            "${head}本局：日元旺而克泄耗犹有力——" +
                (if (keXieShi.isEmpty()) "局中无财官伤" else keXieShi.joinToString("、") { it.label }) +
                (if (shengFuN < 3) "；生扶${shengFuN}字，未至重重" else "") +
                (if (congQiangYu && riZhiShiShangAi) {
                    "；坐下${riZhiKeXieZi!!.label}为食伤、季令处${zhiLiDu[2].state.chinese}之地——坐下泄身（如晦火）有力而不得为「从强用伤食」，" +
                        "从旺不成，身旺用财官伤（第七章·八例「只有伤食旺于月令并且泄身有力时才可能从强用伤食」【基线·待师示】）"
                } else {
                    ""
                }) +
                (if (shengFuN >= 3 && chongShen) {
                    "；贴日干之官杀与日干相冲——从旺不成，身旺用官、伤（第十章三节九例3「此命局从旺不成只能身旺用官、伤」【基线】）"
                } else {
                    ""
                }) +
                "；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。",
        )
    }

    /**
     * 干之有力（从强之判：克泄耗之干见而有力者不为从）：坐下有根而不为坐支或邻干所克合冲泄——
     * 泄者，干生邻干；**亦干生坐支而坐支当令者（干被旺化）**：第十章四节·五例5 乾 戊申 壬戌 壬申 庚戌「年干戊土被年支申金化泄已无力，
     * 壬水日元从强」（月令戌空亡以年支申为令——戊生申而申当令，戊被旺化；例三「乙木在局中被巳火旺化不吉」同之）；
     * 坐支非令之化泄不在此例（第十章一节例2 河北董某 甲辰 己巳 庚申 丙戌「局中只有时柱制身」——时干丙生戌、戌非令，丙犹有力）【基线·据此二例】。
     */
    private fun youLiOfGan(bazi: BaziResult, g: GeZi): Boolean {
        val i = PillarStemLabels.indexOfFirst { g.label.startsWith(it) }
        val p = bazi.pillars[i]
        val root = ganYouGen(p.stem, p.branch) && i !in kongZhiOf(bazi)
        val keJi = ganShouShang(bazi, i) || (p.branch.element.controls == p.stem.element && !(p.stem.element == Element.WATER && (p.branch == EarthlyBranch.CHEN || p.branch == EarthlyBranch.CHOU)))
        val xie = listOf(i - 1, i + 1).filter { it in 0..3 }.any { p.stem.element.generates == bazi.stems[it].element } ||
            (p.stem.element.generates == p.branch.element && p.branch.element == lingOf(bazi)) // 干生坐支而坐支当令——被旺化
        return root && !keJi && !xie
    }

    /**
     * 贴日干之印比干（月干、时干）是否有力——坐下有根，不为坐支或邻干所克、所合、所冲、所化泄（与 [geJuNotes] 生扶之干之判同式；
     * 亦用于令二次受伤后之综合评衡——第十章四节·四例4 河北李某「月令子水虽然二次受伤，但有年干癸水生甲木帮身，此命局为身旺」）。
     */
    private fun tieGanYinBiYouLi(dayEl: Element, bazi: BaziResult, i: Int): Boolean {
        if (i != 1 && i != 3) return false
        val p = bazi.pillars[i]
        val b = p.branch
        if (!shengFuOf(dayEl, p.stem.element, null).second) return false
        val root = ganYouGen(p.stem, b) && i !in kongZhiOf(bazi)
        val keJi = ganShouShang(bazi, i) || (b.element.controls == p.stem.element && !(p.stem.element == Element.WATER && (b == EarthlyBranch.CHEN || b == EarthlyBranch.CHOU)))
        val xie = listOf(i - 1, i + 1).filter { it in 0..3 && it != 2 }.any { p.stem.element.generates == bazi.stems[it].element }
        return root && !keJi && !xie
    }

    /** 小结论用神之一句（第八章·一）；旺衰待决者为空串。2027-01-02 起依所判之格局——从弱格用财、官、伤，从强格用印枭、比劫
     *  （原唯依旺衰：从格之盘此句与其格局之名相抵——绥凌史某 坤 乙巳 壬午 己未 庚午「从强用印比，财官伤为忌」而断语曰「用神：财、官、伤」；同 fix ebd34c3 之例）。 */
    fun yongShenDuanYu(verdict: String, geJu: String): String = when {
        geJu.startsWith("从弱格") -> "用神：财、官、伤（从弱格——第八章·一「身旺格或从弱格：那么抑制日元旺的财、官、伤为用神」）。"
        geJu.startsWith("从强格") -> "用神：印枭、比劫（从强格——第八章·一「身弱格或从强格：那么扶持日元的印枭、比劫为用神」）。"
        verdict == "身弱" -> "用神：印枭、比劫（身弱——第八章·一）。"
        verdict == "身旺" -> "用神：财、官、伤（身旺——第八章·一）。"
        else -> ""
    }

    /** 太过之门一：前者之数≥此倍×后者之数 */
    private fun duo(qiang: Int, ruo: Int): Boolean = ruo > 0 && qiang >= TAI_GUO_COUNT_RATIO * ruo

    /** 太过之门二：前者之季令不弱于后者（旺＞相＞囚＞休＞死——第七章·八之序，见 [WangXiang.rank]） */
    private fun jiLingBuRuoYu(qiang: WangXiang, ruo: WangXiang): Boolean = qiang.rank <= ruo.rank

    /** [v] 克 [k] 之反克：被克者 v 字数≥倍率×克者 k 字数，且 v 之季令不弱于 k（旺克衰、强克弱之逆） */
    fun isFanKe(v: Element, k: Element, byEl: Map<Element, YunBoWuXingItem>): Boolean {
        val vi = byEl.getValue(v)
        val ki = byEl.getValue(k)
        return duo(vi.count, ki.count) && jiLingBuRuoYu(vi.state, ki.state)
    }

    /**
     * 地支相克之反克（【基线】）：被克之一行须亢极——当令且字数满 [KANG_CHENG_MIN_COUNT]——并过太过之门。
     * 七例3「年支寅木克月支戌土使戌土刑丑土之力减弱」：土四字当令（戌、丑、戊、戊）对木一字，寅木克戌土仍作克论；
     * 讲义「辰戌丑未土旺反克寅卯木」之「旺」何所指，待师示。
     */
    fun zhiFanKe(v: Element, k: Element, byEl: Map<Element, YunBoWuXingItem>): Boolean {
        val vi = byEl.getValue(v)
        return vi.state == WangXiang.WANG && vi.count >= KANG_CHENG_MIN_COUNT && duo(vi.count, byEl.getValue(k).count)
    }

    // ── 总入口 ──

    /** [gender]——六亲取法·配偶（男命以财为妻、女命以官为夫——第十一章·第三节）依之取读；未传入者两读并列。 */
    fun analyze(baziRaw: BaziResult, daYun: DaYunInfo?, gender: Gender? = null): YunBoResult {
        val (bazi, paiPanNote) = ziShiRiJie(baziRaw)
        val yinYang = yinYangPart(bazi)
        val items = wuXingItems(bazi)
        val byEl = items.associateBy { it.element }
        val zhiYong = YunBoDiZhi.inChart(bazi, byEl)
        val zhiLiDu = withTongZhu(YunBoDiZhi.ledger(bazi, zhiYong), bazi)
        val wuXing = wuXingPart(bazi, items, zhiLiDu)
        val ganGuanXi = ganGuanXiPart(bazi, byEl)
        val yuns = daYun?.yuns?.map { yunPing(bazi, yinYang, it, byEl, zhiLiDu, zhiYong, ganGuanXi) } ?: emptyList()
        val ws = wangShuaiOf(bazi, zhiYong, zhiLiDu)
        val gj = geJuNotes(bazi, zhiYong, zhiLiDu, ws.verdict, ws.riZhiJinShi)
        val genJiNote = genJiNoteOf(bazi)
        return YunBoResult(
            kouJing = "云博道家八字 · 阴阳五行平衡为纲——评判命局好坏优劣，主要看阴阳五行是否平衡；" +
                "生中有克、克中有生，太过不及皆失其衡",
            paiPanNote = paiPanNote,
            wangShuaiNote = ws.note,
            wangShuai = ws.verdict,
            riZhiNote = ws.riZhiNote,
            wangDuNotes = wangDuNotes(bazi),
            yongShenNotes = yongShenNotes(bazi, ws.verdict, gj.first),
            bingYaoNote = bingYaoNote(bazi, ws.verdict),
            queShiNotes = queShiNotes(bazi),
            liuQinNotes = liuQinNotes(bazi, zhiLiDu, gj.first, gender, daYun?.yuns?.map { it.pillar } ?: emptyList()),
            guanXingNotes = guanXingNotes(bazi, zhiLiDu, gj.first),
            geJu = gj.first,
            geJuNotes = gj.second,
            huaGeNote = huaGeNote(bazi),
            genJiNote = genJiNote,
            muKuNotes = muKuNotes(bazi),
            dayMaster = GAN_XING.getValue(bazi.dayPillar.stem),
            yinYang = yinYang,
            wuXing = wuXing,
            ganGuanXi = ganGuanXi,
            huaNotes = huaNotes(bazi),
            ganHuaNotes = ganHuaNotes(bazi),
            xunKongNote = xunKongNote(bazi),
            kongWangNotes = kongWangNotes(bazi),
            zhiLeiXiang = bazi.branches.mapIndexed { i, br ->
                "${PillarBranchLabels[i]}${br.chinese}：${ZHI_SHEN_TI.getValue(br)}·${ZHI_ZANG_FU.getValue(br)}"
            },
            zhiYong = zhiYong,
            zhiLiDu = zhiLiDu,
            zuoYongLiNote = ZUO_YONG_LI_NOTE,
            tongZhuNotes = tongZhuNotes(bazi),
            qiYunQianLiuNianZhi = qiYunQianLiuNianZhi(bazi, daYun, zhiLiDu),
            qiYunQianLiuNianGan = qiYunQianLiuNianGan(bazi, daYun, byEl),
            qiYunQianTianShi = qiYunQianTianShi(bazi, daYun),
            yuns = yuns,
            duanYu = duanYu(yinYang, wuXing, ganGuanXi, ws, genJiNote, zhiLiDu) + yongShenDuanYu(ws.verdict, gj.first),
            note = "云博道家八字讲义已授：第一章 阴阳五行（阴阳观念四则／五行之性·相生·相克·旺相休囚死·亢乘）、" +
                "第二章 天干地支（十天干之性及人体脏腑之配／天干相生·相克反克·五合互绊·四冲／十二地支之阴阳五行·干土湿土·藏干）、" +
                "第三章 推算八字（六十花甲子·年月日时之排法——子时为日的分界线）、" +
                "第四章 排大运及流年（阳年男阴年女顺排、逆排反是·三日为一年）、" +
                "第五章 十神（十神定义·十神生克·十神代表）、" +
                "第六章 辰戌丑未四墓库（1 甲乙木见辰戌丑未均论财／2 阳干生于墓月皆以弱论／3 坐支墓为通根／4 辰丑土不帮扶戊己土／" +
                "5 辰丑土藏水不克水泄火／6 未戌土为戊己土之根·月令空亡以年支为令／7 未戌土藏火克金制水／8 巳午火生辰戌丑未土／" +
                "9 丙戌丁未壬辰癸丑通根身库／10 四土双重属性）。" +
                "地支作用（第二章·地支作用 1～9）已落地：原局以相邻二支论（年–月、月–日、日–时；同柱干克支计其支受制、支生干计其支泄；" +
                "空亡填实法则（第十章四节·一（一），明文）：年支虽在旬空不为空（太岁不能空）；月支、时支空亡者等于没有、分析旺衰时不予考虑，空则不作用于人，逢流年刑、冲、合则填实；" +
                "大运支不为空，与空亡之月支、时支相同者亦空；地支反克须被克者亢极（当令且≥5字）——【基线】，待师示），" +
                "六合合绊·半合·冲·刑·生克·泄火之增减入力度簿，运岁之支与命局之支论合冲刑及三合三会；" +
                "未戌有时刑有时帮扶、相害之用、三合化局之条件、谁绊谁之例外（例五）待授。" +
                "基线参数（师未明示量化口径，以事实案例为准打补丁）：阴阳以八字本字计、藏干不计，" +
                "阳占37.5%～62.5%为平衡、出带至25%／75%为阳盛阴衰／阴盛阳衰、越界为纯阳／纯阴；" +
                "五行以天干＋地支本气计字数；太过＝字数≥3倍且季令不弱（母太过为反生为克、被克者太过为反克），" +
                "当令一行≥5字为亢乘；天干作用以相邻二干论（隔干是否作用待师示）；" +
                "相冲孰弱以原局＋所入运岁干支之字数较、同数以季令较；干支同柱相生者生者被化泄——干生坐支：坐支当令曰干被旺化、非令曰化泄、火坐辰丑曰晦伤；支生干则支被化泄。" +
                "日主旺衰（第七章）：月令为旺衰之主宰——生于财官杀伤食月以弱论（辰丑之于戊己土不以比劫论、未戌之于庚辛金不以印论），" +
                "月令不帮扶而受制者，日主有坐下之根则以旺论（六），否则仍以弱论；令生印而印生身（化官生身）者三例二弱一旺，从众以弱论而注其异；" +
                "生于印枭比劫月：月令不受制则日干以旺论、一次受制为互伤（应占50%，益以日干所占——属旺）、二次受制应小于50%（身弱）、" +
                "三次受制月令之力小于30%（身弱）；月支空亡以年支为令，年支一次受制时应小于50%（得印星之干生身者仍以旺论）；" +
                "日支二次受制则力尽失；阳干墓月弱。受伤之程度决定干支是否有作用力——制神受伤则不任制、既逢生又受制则相抵，" +
                "非一见三次、二次受制即断无力；阴干生于墓月亦以弱论（第十一章一节一例2「乙木日元生于未月弱」；第七章例二十一「丁火日元生于戌月偏旺」为异，待师示）；" +
                "令生印而印生身者六例3断反旺、余二例断身弱，待师示。" +
                "衰旺之度（第八章·八）：生于官杀月最衰，依次伤食月、财月，印比月最旺，余字同日主论；" +
                "格局（第九章）【基线】：从弱＝日元弱而无有力之生扶（支净受伤不逾一次、干须贴身有根无伤者为有力，年干、年支不直接生身），所从取财官伤之最多者；" +
                "从强＝日元旺而生扶不啻三字而财官伤不见或皆无力（克泄耗之干坐于衰于月令而又受伤、不得生之支者无力；月支即日元之禄刃而财官皆无力者，生扶虽未至三字亦从强；" +
                "财官支所得之生出自相合互绊之干者不计；坐下日支为食伤、有力而不旺于令者碍从强）；余为扶抑格——师断从格者尚有与引擎不合者，详见存档；" +
                "月令不帮扶而净受伤三次（月令之力小于30%）——日元反旺（第八章五例、第十章例2）；命局作用之法（第十章·一）：年与月、月与日、日与时直接作用，" +
                "年不与日、月不与时直接作用（可经邻干支或大运流年间接作用），同柱干支互相作用、其力均等——引擎以相邻论与此合；" +
                "干支相合、相冲、相刑皆为双方均受伤，旺者受伤力轻、弱者受伤力重（第十章·二）；日元也和其它干支一样作用（第十章·三）；" +
                "墓月弱之例外：坐下印星得令而不受制则旺（第十章例3）【基线】；" +
                "令之净受伤＝受制之数并计令支生同柱克泄耗之干之泄伤、减去得生（既逢生又受制相抵）。" +
                "化格（第九章·三）：唯日干与月干、时干之合论之，合而不化不算化格——合化之特定条件待授，引擎只注不入格" +
                "（化格论断六亲仍以日元旺衰而论，行运以化神运、生化神运为吉，克泄耗化神运为凶）。" +
                "弱可扶、强可抑，弱极或旺极必从（第九章·九）——从格之判以【基线】行之，待师示。" +
                "用神忌神（第八章·一、二）：身旺格或从弱格用财、官、伤、忌印枭比劫，身弱格或从强格用印枭、比劫、忌财官伤——依所判之格局而定；" +
                "局中之字分扶（印比）、抑（财官伤）、另列（辰丑之于戊己、未戌之于庚辛不帮扶）三组，通根身库之日支为强根归扶组；" +
                "用神与忌神有时会在局中启两重作用（三）；相邻二干相生者生者被化泄（三例1）。" +
                "局中所无之十神只列所缺之克、泄、生（第十章三节·六亲作用论四、五），孰需孰忌、应吉应凶未授。" +
                "六亲取法（第十一章·一节 父母——明文）：偏财为父、正印为母，无偏财正财亦为父、无正印偏印亦为母，正财为继父、偏印为继母或干妈；" +
                "父母星为用逢生或旺相吉、衰弱或逢制凶，为忌神反之——应何吉凶视命局组合而定，引擎只列父母星之字与其为用为忌、在局中之得失，吉凶不判。" +
                "扶抑格病药取用（第九章·一）：旺——病在印取财星、病在比劫取官杀；弱——病在官杀或食伤取印星、病在财取比劫；" +
                "病以局中各字之多寡定之【基线】，相当者两存。" +
                "空亡者出世时是空的，只在出世的这个旬中空，出旬不空。从旺、从弱之别不在其列（待授——分格最难定者为从格与抑扶格之间）。" +
                "待师传档：合化条件其余各项、地支作用之余（未戌刑帮扶之辨、相害之用、三合化局之条件、谁绊谁之例外）、" +
                "旺衰之决之余（四土双重属性之判、根法、从旺从弱）、格局用神、子女星、运断。" +
                "师未授运断——大运只列阴阳消长、旺相休囚死、冲合之事实，不下吉凶。" +
                "带有事实的案例须同时以老引擎（上方传统综合区块）对照分析。",
        )
    }

    /**
     * 排盘口径（第三章·第二节（三）·2）：「一天是从交子时起至晚亥时末为今日，即子时为日的分界线」——23 时之后出生属次日。
     * 排盘引擎 `BaziCalculator` 于 23 时作「夜子时」（日柱不进、时干以次日之干起子时）；云博依讲义以次日之日柱论，
     * 时柱不变（本即以次日之干所起）。非 23 时者原样返回。返回（所用之盘， 口径注）。
     */
    private fun ziShiRiJie(bazi: BaziResult): Pair<BaziResult, String> {
        if (bazi.birthDateTime.hour != 23) return bazi to ""
        val nextDay = Pillar.fromCycleIndex(bazi.dayPillar.cycleIndex + 1)
        return bazi.copy(dayPillar = nextDay) to
            "生于 23 时之后——云博依讲义「子时为日的分界线」以次日论：日柱作${nextDay.fullName}" +
            "（排盘引擎作夜子时、日柱不进，为${bazi.dayPillar.fullName}）"
    }

    /** 天干通根身库之四柱（第六章·9）：丙戌、丁未、壬辰、癸丑 */
    private val SHEN_KU = setOf("丙戌", "丁未", "壬辰", "癸丑")

    /**
     * 令支之于日主帮扶与否（第七章·一：「月令是整个命局干支旺、衰的主宰……生于印、枭、比、劫以旺论，
     * 生于财、官、杀、伤、食月以弱论」）——**辰丑之于戊己土不以比劫论**（第六章·4「辰丑土在命局中不帮扶戊己土」；
     * 第七章例「戊土生于辰月弱」）。返回（令对日主之十神五类，是否帮扶，是否辰丑不帮扶）。
     */
    fun lingBangFu(dayStem: HeavenlyStem, lingBranch: EarthlyBranch): Triple<YunBoShiShenLei, Boolean, Boolean> {
        val lei = shiShenLeiOf(dayStem.element, lingBranch.element)
        val chenChouBuBang = dayStem.element == Element.EARTH && lingBranch.element == Element.EARTH &&
            (lingBranch == EarthlyBranch.CHEN || lingBranch == EarthlyBranch.CHOU)
        val bang = (lei == YunBoShiShenLei.YIN_XIAO || lei == YunBoShiShenLei.BI_JIE) && !chenChouBuBang &&
            !ganTuBuShengJin(dayStem, lingBranch)
        return Triple(lei, bang, chenChouBuBang)
    }

    /**
     * 未戌（干土）之于庚辛金：不生金、其中藏火克金（第二章·地支作用·1「辰丑土生申酉金」、第六章·7）——
     * 为令不以印论（第七章·五例1「辛金日元生于未月弱」、七例3「辛金日元生于戌月弱」）。
     */
    fun ganTuBuShengJin(dayStem: HeavenlyStem, lingBranch: EarthlyBranch): Boolean =
        dayStem.element == Element.METAL && (lingBranch == EarthlyBranch.WEI || lingBranch == EarthlyBranch.XU)

    /**
     * 日主坐下之根——日支与日主同属一行（【基线】据第七章·六例1「坐下寅木强根」、例十七「丁火坐巳为根」、
     * 第七章例三「属身旺」而日支未为己土之根推演；不受制者日主有强根，以身旺论）：
     * 辰丑之于戊己土不为根（第六章·4「辰丑土在命局中不帮扶戊己土」）、子之于壬水不为根（第七章·二·5 例 2「子水不是壬水之根」）。
     */
    fun zuoXiaGen(dayStem: HeavenlyStem, dayBranch: EarthlyBranch): Boolean =
        dayStem.element == dayBranch.element &&
            !(dayStem.element == Element.EARTH && (dayBranch == EarthlyBranch.CHEN || dayBranch == EarthlyBranch.CHOU)) &&
            !(dayStem == HeavenlyStem.REN && dayBranch == EarthlyBranch.ZI)

    /**
     * 通根身库（第六章·9「丙戌、丁未、壬辰、癸丑为天干通根身库，其力量大于通根」；第八章例2「未土为丁火强根为用」）——
     * 是日主之强根，用神归扶组；然不入「坐下之根则旺」之列：例七（癸酉 丁巳 癸丑 戊午）日柱癸丑而丑不受制，师断「此命为身弱」。
     */
    fun shenKuGen(dayStem: HeavenlyStem, dayBranch: EarthlyBranch): Boolean = Pillar(dayStem, dayBranch).fullName in SHEN_KU

    /** 阴干生于墓月（四土即论土又论日主之同类——第七章例二十一「丁火日元生于戌月偏旺……月令戌土即论土也论火」） */
    private fun yinGanMuYue(dayStem: HeavenlyStem, lingBranch: EarthlyBranch): Boolean =
        !dayStem.yang && MU_KU.getValue(dayStem.element) == lingBranch

    /**
     * 第 [i] 干是否受伤——为相邻之干所克、所冲、所合（互绊）。用于印星之干是否尚能生身、制神是否受伤。
     */
    private fun ganShouShang(bazi: BaziResult, i: Int): Boolean {
        val s = bazi.stems
        return listOf(i - 1, i + 1).filter { it in s.indices }.any { j ->
            s[j].element.controls == s[i].element || TIAN_GAN_CHONG[s[i]] == s[j] || WU_HE[s[i]]?.first == s[j]
        }
    }

    /**
     * 贴日干之印星之干（月干、时干）生身而其力未伤——例十八「月干戊土及时干戊土均可生身，庚金日元旺」、
     * 例十七「丁火坐巳为根又有甲木生为身旺格」、第七章·六例1「月干壬水……生日元甲木」。返回如「月干戊、时干戊」；无则空表。
     */
    private fun yinXingShengShen(bazi: BaziResult): List<String> {
        val dayEl = bazi.dayPillar.stem.element
        return listOf(1, 3).filter { i ->
            bazi.stems[i].element.generates == dayEl && !ganShouShang(bazi, i)
        }.map { PillarStemLabels[it] + bazi.stems[it].chinese }
    }

    /**
     * 令之制神（使令受制者）及其自身有无他伤（第七章·七）——
     * 「月令子水虽然三次受伤，但年干乙木克制年支丑土及月干戊土，时支卯木合绊日支未土……月令子水虽然三次受制但是仍然有力量」：
     * 制神除与令两相作用之外，另为第三者所克、所冲、所合绊、所泄火（并同柱之干克支）者曰受伤；受伤则不任制。
     * 返回（制神之位名，是否受伤）。
     */
    private fun zhiShen(lingLabel: String, bazi: BaziResult, zhiYong: List<YunBoZhiYong>): List<Pair<String, Boolean>> {
        val shouZhi = { e: String -> (e.contains("减力") || e.contains("受伤") || e.contains("受克")) && !e.contains("泄（减力）") }
        val pairs = zhiYong.map { it.pair.split("—") to it }
        fun tongZhuKe(label: String): Boolean {
            val i = PillarBranchLabels.indexOfFirst { label.startsWith(it) }
            return i >= 0 && bazi.pillars[i].stem.element.controls == bazi.pillars[i].branch.element
        }
        val out = mutableListOf<Pair<String, Boolean>>()
        pairs.forEach { (p, z) ->
            if (p.size != 2) return@forEach
            val i = p.indexOf(lingLabel)
            if (i < 0 || z.effects.none { it.startsWith(lingLabel) && shouZhi(it) }) return@forEach
            val other = p[1 - i]
            val hurt = pairs.any { (p2, z2) ->
                p2.size == 2 && other in p2 && lingLabel !in p2 && z2.effects.any { it.startsWith(other) && shouZhi(it) }
            } || tongZhuKe(other)
            out += other to hurt
        }
        // 同柱之干克令支——其干为相邻之干所克、所合者亦曰受伤
        val li = PillarBranchLabels.indexOfFirst { lingLabel.startsWith(it) }
        if (li >= 0 && bazi.pillars[li].stem.element.controls == bazi.pillars[li].branch.element) {
            out += (PillarStemLabels[li] + bazi.pillars[li].stem.chinese) to ganShouShang(bazi, li)
        }
        return out
    }

    /** 旺衰判读之三事：判语、结论字（身弱／身旺／待决）、日支之力注（无则空串） */
    private class WangShuai(val note: String, val verdict: String, val riZhiNote: String) {
        /** 日支之力尽失（第七章·四）——制神皆受伤不任制者（七例3「丑土虽然二次受伤应有生身之力」）不然 */
        val riZhiJinShi: Boolean get() = riZhiNote.isNotEmpty() && !riZhiNote.contains("仍有生身之力")
    }

    /**
     * 日主旺衰之师授判语——返回（判语，结论字「身弱／身旺／待决」，日支之力注）。
     * - 第六章·2「阳干生于墓月皆以弱论」；
     * - 第七章·一：令为日主之财官杀伤食（并辰丑之于戊己、未戌之于庚辛）→ 以弱论；
     * - 第七章·二·4：令帮扶日元（印枭比劫）而**月令在局中不受制** → 日干以旺论；
     * - 第七章·二·1～3：令帮扶而月令受制（受制之数取自力度簿）——一次受制为互伤应占50%、益以日干所占——属旺（例一）；
     *   二次受制应小于50%、生身之力大减——身弱（例四）；三次受制月令之力小于30%——身弱（例二「却不从弱」、七例2「无力……从弱」——从与不从之别待授）；
     * - 第七章·三：月支空亡以年支定旺衰（年支与月支同字者亦是代令——[lingIsMonth]），**年支一次受制时应小于50%**——代令帮扶而一次受制者以弱论
     *   （【基线】据二·2 推演）；【基线·待师示】代令不帮扶而被制一次（被克、被冲、被合绊、被刑——令生同柱之干之泄伤不计）而日主另有时支不受制之比劫根者，
     *   综合评衡以旺论（第十一章四节 六 无子例 藤州市王某 甲辰 戊辰 丙申 甲午「年支辰土被制不旺，丙火日元旺」——唯此一例所本）；
     *   无根者仍以弱论（同式之上集从某 甲辰 戊辰 乙未 庚辰「乙木日元从弱」）；
     * - 第七章·六（【基线】）：令不帮扶而日主有坐下之根（不受制，或力未尽失而得印星之干生身）——以旺论；余以弱论（诸例师皆断弱）；
     *   令生月干之印星而印星生日元（「化官生身」）者从众以弱论——第八章例一、四例3 断弱，第七章·六例3 同式断「反旺」，注其异待师示。
     * - 第七章·七：受伤之程度决定其是否有作用力——制神皆受伤则不任制。
     * 令之净受伤：受制之数并计「令支生同柱克泄耗之干」之泄伤、减去得生之数（第七章·七「既逢生又受制作用会相互抵消」）。
     * 从格之判见 [geJuNotes]。
     */
    private fun wangShuaiOf(
        bazi: BaziResult,
        zhiYong: List<YunBoZhiYong>,
        zhiLiDu: List<YunBoZhiLiDu>,
    ): WangShuai {
        val dayStem = bazi.dayPillar.stem
        val dayEl = dayStem.element
        val day = "${dayStem.chinese}${dayEl.chinese}"
        val lingBranch = lingBranchOf(bazi)
        val isMonth = lingIsMonth(bazi)
        val where = if (isMonth) "生${lingBranch.chinese}月" else "以年支${lingBranch.chinese}为令（月令${bazi.monthPillar.branch.chinese}空亡）"
        val riZhiNote = riZhiLiZhiNote(zhiLiDu[2], bazi, zhiYong)
        // 第六章·2
        // 【基线】墓月弱之例外：坐下印星得令（旺、相）而不受制，旺而生身——第十章例3（戊戌 丙辰 壬申 甲辰）「壬水日元生于辰月
        // 虽不太旺，但是坐下申金印星生于辰月旺而生身……身旺不从取官伤为用」（例十一之日支午火生于戌月休、例十二局中无印，仍弱）
        val riZhiMu = zhiLiDu[2]
        if (shengYuMuYue(dayStem, lingBranch) && riZhiMu.element.generates == dayEl && riZhiMu.zhi == 0 &&
            (riZhiMu.state == WangXiang.WANG || riZhiMu.state == WangXiang.XIANG)
        ) {
            return WangShuai(
                "阳干生于墓月本以弱论——${day}${where}（${dayEl.chinese}之墓）；然坐下${riZhiMu.branch.chinese}${riZhiMu.element.chinese}" +
                    "（印星）生于${lingBranch.chinese}月${riZhiMu.state.chinese}而不受制，旺而生身（第十章例3「坐下申金印星生于辰月旺而生身……" +
                    "身旺不从」——【基线】墓月弱之例外，待师示）：日主旺",
                "身旺",
                riZhiNote,
            )
        }
        if (shengYuMuYue(dayStem, lingBranch)) {
            return WangShuai(
                "阳干生于墓月皆以弱论——${day}${where}（${dayEl.chinese}之墓），月令为墓说明此干的状态为弱：日主弱",
                "身弱",
                riZhiNote,
            )
        }
        val (lei, bang, chenChou) = lingBangFu(dayStem, lingBranch)
        val ganTu = ganTuBuShengJin(dayStem, lingBranch)
        val lingLabel = PillarBranchLabels[if (isMonth) 1 else 0] + lingBranch.chinese
        val du = zhiLiDu.first { it.label == lingLabel }
        // 令之净受伤（【基线】据第七章·七「有时既逢生又受制作用会相互抵消」）：受制之数，并计「令支生同柱克泄耗之干」之泄伤
        // （第九章例一「月令午火被年支未土一次绊伤，月干戊土二次泄伤，日支辰土三次晦伤无力」——同柱支生干者，是支之泄伤；
        //   干为比劫者非伤——例十三「时支午火受伤一次」之时柱戊午；第十章例2「月令巳火被三次制」——干为己土（印）亦计），
        //   减去得生之数（例六「巳火旺逢寅木生更旺」——巳为子所克而两逢寅生）
        val lingLi = if (isMonth) 1 else 0
        val lingGan = bazi.pillars[lingLi].stem
        val lingGanLei = shiShenLeiOf(dayEl, lingGan.element)
        // 第十章例2「月令巳火被三次制」——辰晦之、申绊之、生同柱之干己（印）泄之：干为印亦计；干为比劫者非伤（例十三戊午）
        val lingXie = lingGan != dayStem && zhiShengGan(lingBranch, lingGan) && lingGan.element != dayEl
        // 【基线】令得邻支比和者如得帮扶，与受制相抵——第十章二节二例2 海伦某女（甲寅 丙寅 甲午 乙丑）「甲木日元生于寅月旺，
        //   年支寅木帮扶月令寅木，甲木日元旺无凝」：寅午合绊、寅生月干丙而泄，计之则二次受伤，师断仍旺。
        // 【明文所及·判法补及】空亡之月支不以比和帮扶论——第十章四节·一（一）空亡填实法则 2「月支，等于没有，日元的旺衰以年支来确定」：代令为年支时其邻之月支必空，
        //   同字者（甲辰 戊辰）原计为帮扶而与年支之受制相抵——第十一章四节 六 无子例 藤州市王某 甲辰 戊辰 丙申 甲午「年支辰土被制不旺」（2027-01-02）
        val lingBiHe = (listOf(lingLi - 1, lingLi + 1).filter { it in 0..3 && it !in kongZhiOf(bazi) })
            .map { PillarBranchLabels[it] + bazi.pillars[it].branch.chinese }
            .filter { it.endsWith(lingBranch.chinese) }
        // 第十章·二「相刑为双方均受伤，旺者受伤力轻，弱者受伤力重」——令与它支相刑，令为旺者，其伤力轻，不计；
        // 它支为弱者，其伤力重（【基线】第十章二节七例1 绥凌粮库张某 辛卯 戊戌 己丑 丙寅：丑戌互刑，师曰「日支丑土生于戌月弱又二次
        // 受伤无力耗身」，而日主「生于戌月偏旺」——卯戌合绊一伤而已）
        val lingXing = du.events.filter { it.contains("刑") && (it.endsWith("受伤（互刑）") || it.endsWith("受伤（相刑）")) }
        // 第七章·七「受伤之程度视制神之力」——克令之支自身在局中力尽失（净受伤二次以上）者不任克，不计其伤（【基线】第十章二节八例1
        // 名模林某 甲寅 乙亥 甲戌 丁卯：「甲木日元生于亥月旺相无疑，日支戌土生于亥月弱又被甲木盖头克，时支卯木合绊」——戌弱而受制重，
        // 其克月令亥水不计）
        val buRenKe = du.events.filter { e ->
            e.contains("克$lingLabel") && e.endsWith("受克（减力）") &&
                zhiLiDu.firstOrNull { z -> z.label != lingLabel && e.startsWith("${z.label}${z.element.chinese}克") }?.let { z ->
                    z.zhi + z.events.count { it.endsWith("→ 泄（减力）") && !it.contains("（同柱支生干）") } - z.zeng >= 2
                } == true
        }
        // 【基线·待师示】令之同柱干克令者，其干**虚浮无根又为邻干所化泄**——不任克，不计其克令之伤（唯施于旺衰之判、唯月令本位）：
        //   第十一章四节·例 绥凌史某（坤）乙巳 壬午 己未 庚午「己土日元生于午月旺，月干壬水无根又被年干乙木化泄，时干庚金生于午月弱，
        //   己土日元从强。」——月令午为午未合绊所伤一次、为同柱之月干壬所克一次，引擎原计二次受伤判弱；师语点名「无根」「被……化泄」二端，仍以生于午月旺。
        //   所本第七章·七「受伤之程度视制神之力」——克者无力则不任克（同下『克令之支自身力尽失者不任克』之例：彼以力尽失〔二次以上〕为限，此以干之无根而被化泄为限）。
        //   实验三读（全量快照二百二十二盘）：无力之干〔无根／受伤／被化泄任一〕不任克——翻八盘相合之例；唯虚浮无根——翻四盘；
        //   **虚浮无根且被邻干化泄——旺衰、格局之变者唯此盘**（身弱→身旺，身弱格〔扶抑〕→从强格·从印）。
        val keLingGanBuRen =
            isMonth && lingGan != dayStem && lingGan.element.controls == lingBranch.element &&
                du.events.any { it.contains("${PillarStemLabels[lingLi]}${lingGan.chinese}${lingGan.element.chinese}克$lingLabel") && it.endsWith("受克（减力）") } &&
                !(ganYouGen(lingGan, lingBranch) && lingLi !in kongZhiOf(bazi)) &&
                listOf(lingLi - 1, lingLi + 1).filter { it in 0..3 }.any { lingGan.element.generates == bazi.stems[it].element }
        val shang = maxOf(0, du.zhi - lingXing.size - buRenKe.size - (if (keLingGanBuRen) 1 else 0) + (if (lingXie) 1 else 0) - du.zeng - lingBiHe.size)
        val shangText = if (shang == du.zhi) du.zhiZhi else shouShangText(shang)
        val lingXieText = if (lingXie) {
            "${lingLabel}${lingBranch.element.chinese}生${PillarStemLabels[lingLi]}${lingGan.chinese}${lingGan.element.chinese}（同柱支生干，干为${lingGanLei.chinese}） → 泄伤"
        } else {
            ""
        }
        val shouZhiEvents = du.events.filter { !it.endsWith("→ 增力") && !it.endsWith("→ 得生") && !it.endsWith("→ 泄（减力）") }
        val shouZhi = "（${(shouZhiEvents + listOfNotNull(lingXieText.takeIf { it.isNotEmpty() })).joinToString("；")}）"
        val shangNote0 = if (shang == du.zhi && lingBiHe.isEmpty() && lingXing.isEmpty() && buRenKe.isEmpty()) {
            ""
        } else {
            "（力度簿计${du.zhiZhi}${if (lingXie) "、又生同柱之干而泄伤" else ""}${if (du.zeng > 0) "、得生${du.zeng}" else ""}" +
                "${if (lingBiHe.isNotEmpty()) "、得${lingBiHe.joinToString("、")}比和帮扶（【基线】第十章二节二例2「年支寅木帮扶月令寅木」）" else ""}" +
                "${if (lingXing.isNotEmpty()) "；其中" + lingXing.joinToString("；") { it.substringBefore(" → ") } + "——令为旺者受伤力轻，不计（第十章·二；二节七例1【基线】）" else ""}" +
                "${if (buRenKe.isNotEmpty()) "；其中" + buRenKe.joinToString("；") { it.substringBefore(" → ") } + "——克者自身在局中力尽失，不任克，不计（第七章·七；二节八例1【基线】）" else ""}" +
                "——既逢生又受制，作用相互抵消，净受伤${shang}次：第七章·七）"
        }
        val shangNote = shangNote0 + if (keLingGanBuRen) {
            "；其中${PillarStemLabels[lingLi]}${lingGan.chinese}${lingGan.element.chinese}克${lingLabel}——克者虚浮无根、又为邻干所化泄，不任克，不计（第七章·七；第十一章四节·例 绥凌史某〔坤〕乙巳 壬午 己未 庚午「月干壬水无根又被年干乙木化泄」——【基线，待师示】）"
        } else {
            ""
        }
        // 第七章·七：制神皆受伤则不任制
        val zs = zhiShen(lingLabel, bazi, zhiYong)
        val zhiShenNote = if (shang >= 2 && zs.isNotEmpty() && zs.all { it.second }) {
            "；制神${zs.joinToString("、") { it.first }}皆受伤——受伤则不任制，${lingLabel}虽${shangText}仍然有力量" +
                "（第七章·七「并非一见到月令三次受制就断无力」）"
        } else {
            ""
        }
        val qiJie = "（受伤之程度视制神之力、是否逢生而定——第七章·七）"

        if (!bang) {
            val tail = when {
                chenChou -> "——辰丑土不帮扶戊己土，不以比劫论（第六章·4）"
                ganTu -> "——未戌为干土，不生金而其中藏火克金，不以印论（第二章·地支作用·1、第六章·7）"
                else -> ""
            }
            val head = "第七章·一：月令为命局干支旺衰之主宰——${day}${where}，令为日主之${lei.chinese}$tail"
            val riZhi = zhiLiDu[2]
            val yinSheng = yinXingShengShen(bazi)
            // 日支之力尽失（四）——制神皆受伤者不然（七例3）
            val riZhiJinShi = riZhiNote.isNotEmpty() && !riZhiNote.contains("仍有生身之力")
            // 令生月干之印星、印星生日元（「化官生身」）——已授三例：第八章例一（癸巳 甲子 丁酉 甲辰）「此命身弱，甲木生身为用神」、
            // 第八章四例3（甲子 丙寅 己丑 甲子）「有月干丙火化官生身，此命身弱」皆弱；唯第七章·六例3（甲寅 丁卯 己酉 庚午）
            // 同式而断「官星之力通过丁火反而助日元，己土反旺」——二弱一旺：月令本位者引擎从众以弱论；**唯代令者以旺论**（见下，2027-01-02）
            val yueGan = bazi.monthPillar.stem
            val huaGuan = yueGan.element.generates == dayEl && lingBranch.element.generates == yueGan.element && !ganShouShang(bazi, 1)
            val huaGuanNote = if (huaGuan) {
                "（月干${yueGan.chinese}（印星）为令${lingBranch.chinese}${lingBranch.element.chinese}所生而生日元——官有印化而生身：" +
                    "第八章例一「此命身弱，甲木生身为用神」、四例3「化官生身，此命身弱」；第七章·六例3 甲寅 丁卯 己酉 庚午 同式而月令空亡、以年支为令——师断「己土反旺」，" +
                    "引擎唯于代令以旺论（【基线，待师示】）；月令本位者从众以弱论，待师示）"
            } else {
                ""
            }
            // 【基线·待师示】**代令不帮扶而化官生身者以旺论**——令生月干之印星、月干旺相于令而生日元；月令本位者仍从众以弱论——
            //   第七章·六例3 乾 甲寅 丁卯 己酉 庚午「月令卯木空亡以年支寅木为令，己土日元生于寅年虽弱，但是月干丁火旺化官生身，这样官星之力通过丁火
            //   反而助日元，己土反旺。取官伤为用」；同盘重出于第十一章四节 六 无子例 续例 绥凌梁某（2027-01-02）「月令卯木空亡，己土日元生于寅年看似不旺，
            //   但是月干丁火旺又化官生身。己土日元反而变旺。属身旺用财官伤。」。同式而师断弱者二——第八章例一 癸巳 甲子 丁酉 甲辰、四例3 甲子 丙寅 己丑 甲子
            //   ——皆月令本位（子、寅不空）；师语两见皆以「月令卯木空亡」起句，故以代令为界。实验（全量快照二百二十四盘）：化官生身一律以旺论——翻上列二例；
            //   唯代令者以旺论——唯此盘变（身弱·身弱格 → 身旺·身旺格）。唯施于旺衰之判；唯此一例（同盘两见）所本。
            val yueGanWang = stateOf(yueGan.element, lingBranch.element).let { it == WangXiang.WANG || it == WangXiang.XIANG }
            if (!isMonth && huaGuan && yueGanWang) {
                return WangShuai(
                    "$head，本以弱论；然月干${yueGan.chinese}（印星）旺相于令、为令${lingBranch.chinese}${lingBranch.element.chinese}所生而生日元——化官生身，" +
                        "日主反旺（第七章·六例3 乾 甲寅 丁卯 己酉 庚午「月令卯木空亡以年支寅木为令，己土日元生于寅年虽弱，但是月干丁火旺化官生身，这样官星之力通过丁火反而助日元，己土反旺」；" +
                        "同盘重出于第十一章四节 六 无子例 续例 绥凌梁某「月干丁火旺又化官生身。己土日元反而变旺」——月令本位者从众以弱论：第八章例一「此命身弱，甲木生身为用神」、" +
                        "四例3「化官生身，此命身弱」；【基线·唯代令论，待师示】）：日主旺",
                    "身旺",
                    riZhiNote,
                )
            }
            // 令不帮扶而净受伤 0 者「以弱论」（第七章·一）——唯先观坐下强根：第七章·六例1（丙辰 壬辰 甲寅 乙亥）「甲木生于辰月弱，但坐下寅木强根」属旺
            val riZuoJing = riZhi.zhi +
                riZhi.events.count { it.endsWith("→ 泄（减力）") && !it.contains("（同柱支生干）") } - riZhi.zeng
            if (shang == 0 && !(zuoXiaGen(dayStem, riZhi.branch) && !riZhiJinShi && riZuoJing <= 0)) {
                return WangShuai("$head，以弱论$huaGuanNote$shangNote：日主弱", "身弱", riZhiNote)
            }
            // 【基线】月令不帮扶而净受伤三次——「月令三次受制时月令之力小于30%」（第七章·二·3），不足以制身，日元反旺：
            // 第八章五例「月令辰土在此命局中三次受制已无力，丙火日元反旺必从」、第十章例2「月令三次被制，局中只有时柱制身，
            // 综合分析庚金日元旺」——二例制神亦皆受伤而师仍断反旺（「局中只有时柱制身」，综合评衡）；「制神皆受伤则令仍然有力量」
            // （第七章·七例1）师唯施于帮扶之令，不施于此——何以异之待师示
            if (shang >= 3) {
                return WangShuai(
                    "$head，本以弱论；然${lingLabel}在局中${shangText}$shouZhi$shangNote——月令三次受伤，月令之力小于30%" +
                        "（第七章·二·3），不足以制身——日元反旺（第八章五例「月令辰土……三次受制已无力，丙火日元反旺必从」、" +
                        "第十章例2「月令三次被制……综合分析庚金日元旺」）：日主旺",
                    "身旺",
                    riZhiNote,
                )
            }
            // 【基线·待师示】令（上方口径）二次受伤而又泄于邻支者，合为三次——日主有坐下之根（一次受伤、力未尽失）者以身旺论：
            //   第十一章三节·十 续例二（坤）己亥 癸酉 乙卯 庚辰「月令酉金三次受伤无力，乙木日元有坐下卯木一次受伤可帮身，乙木日元偏旺」
            //   ——酉泄于年支亥、泄于月干癸、卯酉冲；引擎原计二次（受制一次、泄同柱之干一次——泄于邻支不计）以身弱论。
            //   无坐下之根者不在此例：第九章例二 丙子 辛丑 丙申 戊子同式（令丑合绊于子、泄于辛、泄于申）而师曰「此命从财格」——
            //   并计于一切之令则翻四例（例二、辛未 丙申 丁亥 壬寅、癸卯 乙丑 甲申 甲子、庚申 庚辰 己酉 庚午）。
            //   唯施于旺衰之判；力度簿不改。【基线·唯此一例所本，待师示】
            val lingXieLin = du.events.count { it.endsWith("→ 泄（减力）") && !it.contains("（同柱支生干）") }
            if (shang + lingXieLin >= 3 && zuoXiaGen(dayStem, riZhi.branch) && !riZhiJinShi && riZuoJing <= 1) {
                return WangShuai(
                    "$head，本以弱论；然${lingLabel}在局中${shangText}$shouZhi$shangNote，又泄于邻支${lingXieLin}次——合为三次受伤，月令之力小于30%"
                        + "（第七章·二·3），不足以制身（第八章五例「月令辰土……三次受制已无力，丙火日元反旺必从」）；"
                        + "日支${riZhi.branch.chinese}${riZhi.element.chinese}为日主坐下之根，一次受伤犹可用——可帮身（第十一章三节·十 续例二〔坤〕己亥 癸酉 乙卯 庚辰" +
                        "「月令酉金三次受伤无力，乙木日元有坐下卯木一次受伤可帮身，乙木日元偏旺」【基线·待师示】）：日主旺",
                    "身旺",
                    riZhiNote,
                )
            }
            // 坐下之根（【基线】）：日支与日主同属一行——
            //   不受制者，日主有强根（第七章·六例1「坐下寅木强根」；例三「属身旺」）；
            //   受伤而力未尽失（一次受伤，或二次受伤而制神皆受伤——七例3）者，得印星之干生身则以身旺论
            //   （例十七「丁火坐巳为根又有甲木生为身旺格」——巳二次受伤（巳申合绊、辰泄巳）而申为午克、辰为甲克；七例5「乙木日元反旺」）；
            //   力尽失者不为根（例五、例十六）；坐下之根受伤而无印生者仍弱（例十六「午火羊刃被月令辰土重伤无力帮身」）；
            //   坐下之根之受伤以净数论（受制并泄于他支、减得生——第七章·七相抵）：第十章二节例3（癸丑 丁巳 庚申 庚辰）
            //   「坐下申金」为巳所合绊而得辰生，净受伤 0——仍为强根（「月令巳火二次受制，庚金日元反旺」）
            if (zuoXiaGen(dayStem, riZhi.branch) && !riZhiJinShi) {
                val shouZhi = riZhi.events.filter { !it.endsWith("→ 增力") && !it.endsWith("→ 得生") && !it.endsWith("→ 泄（减力）") }
                val riXieTa = riZhi.events.count { it.endsWith("→ 泄（减力）") && !it.contains("（同柱支生干）") }
                val riJing = maxOf(0, riZhi.zhi + riXieTa - riZhi.zeng)
                val riJingNote = if (riJing == riZhi.zhi) {
                    ""
                } else {
                    "（力度簿计${riZhi.zhiZhi}${if (riXieTa > 0) "、泄于他支${riXieTa}" else ""}${if (riZhi.zeng > 0) "、得生${riZhi.zeng}" else ""}" +
                        "——既逢生又受制，作用相互抵消，净受伤${riJing}次：第七章·七）"
                }
                if (riJing == 0) {
                    return WangShuai(
                        "$head，本以弱论；然日支${riZhi.branch.chinese}${riZhi.element.chinese}为日主坐下之根（与日主同属${dayEl.chinese}），在局中不受制$riJingNote——" +
                            "日主有强根（第七章·六例1「坐下寅木强根」；例三「属身旺」）：日主旺",
                        "身旺",
                        riZhiNote,
                    )
                }
                if (yinSheng.isNotEmpty()) {
                    val zhiText = if (shouZhi.size >= 2) {
                        "在局中二次受伤而制神皆受伤、力未尽失（第七章·七例3）"
                    } else if (riJing != riZhi.zhi) {
                        "在局中净受伤${riJing}次$riJingNote"
                    } else {
                        "在局中${riZhi.zhiZhi}（${shouZhi.joinToString("；")}）"
                    }
                    return WangShuai(
                        "$head，本以弱论；然日支${riZhi.branch.chinese}${riZhi.element.chinese}为日主坐下之根，$zhiText，" +
                            "又得${yinSheng.joinToString("、")}生身——以身旺论（例十七「丁火坐巳为根又有甲木生为身旺格」）：日主旺",
                        "身旺",
                        riZhiNote,
                    )
                }
            }
            // 【基线·待师示】代令不帮扶而**被制一次**——第七章·三「月支空亡，以年支定旺哀，但年支一次受制时应小于50%」（原文如此——「旺哀」疑当作「旺衰」）：令之力不足以定弱，
            //   日主另有时支之根（比劫之支，不空、不受制——「时支卯木无伤可帮扶乙木」）者，综合评衡以旺论——第十一章四节 六 无子例 藤州市王某 甲辰 戊辰 丙申 甲午
            //   「年支辰土被制不旺，丙火日元旺」「（身旺格）」：代令年支辰（食神）为年干甲所克一次（同柱干克支；月支辰空亡、不以比和帮扶论），
            //   日主无坐下之根（日支申为财），而时支午火劫财不受制、得时干甲之生；时干甲虽贴日干而坐午无根——虚浮之印干不为据
            //   （第七章·三例2「辛金无根不受年干己土生」之类）。
            //   「受制」唯指被克、被冲、被合绊、被刑——令生同柱之干之泄伤不计（明文曰「受制」）：第七章·三例2 乾 己巳 辛未 辛卯 戊子（代令巳泄于年干己
            //   「为从弱格」）、一节三之例1 绥凌田某 癸酉 戊午 己丑 丙寅（代令酉泄于年干癸）不在例——实验：泄伤并计而施此例，纵限以贴日干之印星生身，亦翻此二盘。
            //   **无根者不在此例**——第十一章四节 例 上集从某 乾 甲辰 戊辰 乙未 庚辰：代令辰同为年干甲所克一次，乙木无根（年干甲不贴日干），
            //   师曰「乙木日元从弱」，仍以弱论（实验：不问根之宽读翻之）。**月令本位不在此例**——令不帮扶而一次受制者，日主有时支无伤之根、贴日干之印星
            //   而师断弱（第十一章一例2 乾 乙亥 癸未 乙丑 己卯「乙木日元生于未月弱，时支卯木无伤可帮扶乙木。月干癸水可生日元，乙木日元弱却不从弱」）。
            //   唯施于旺衰之判；唯此一例所本。实验五读（全量快照二百二十四盘）：①受制并计泄伤、限贴身印干——翻三例2、绥凌田某二相合之例；
            //   ②被克一次而不问根——翻上集从某；③被克一次而限贴身印干（未伤）、④另加不受制之印比支与有力之印比干——唯此盘；
            //   今取⑤最窄——被克一次而另有时支不受制之比劫根（唯此盘）。
            val shangKe = shang - (if (lingXie) 1 else 0)
            val zd3 = zhiLiDu[3]
            val shiZhiGen = bazi.pillars[3].branch.element == dayEl && 3 !in kongZhiOf(bazi) &&
                zd3.zhi + zd3.events.count { it.endsWith("→ 泄（减力）") && !it.contains("（同柱支生干）") } - zd3.zeng <= 0
            if (!isMonth && shangKe == 1 && shiZhiGen) {
                return WangShuai(
                    "$head，本以弱论；然${lingLabel}在局中${shangText}$shouZhi$shangNote——第七章·三：年支一次受制时应小于50%，令之力不足以定弱；" +
                        "日主又有时支${bazi.pillars[3].branch.chinese}${dayEl.chinese}为根，在局中不受制、可帮扶日元（第十一章一节一例2「时支卯木无伤可帮扶乙木」）——" +
                        "综合评衡，日主旺（第十一章四节 六 无子例 藤州市王某 甲辰 戊辰 丙申 甲午「年支辰土被制不旺，丙火日元旺」——【基线，待师示】）：日主旺",
                    "身旺",
                    riZhiNote,
                )
            }
            // 阴干生于墓月（四土即论土又论日主之同类——第六章·10）：月令不帮扶而受制者，**以弱论**——第十一章一节一例2 乾 乙亥 癸未 乙丑 己卯
            // 「乙木日元生于未月弱，时支卯木无伤可帮扶乙木。月干癸水可生日元，乙木日元弱却不从弱，属身弱用印比」（未为丑所冲、受制一次）；
            // 此前于此作「待决」（论土抑论同类待师示）——2026-12-28 从师此例决之。第七章例二十一 甲午 甲戌 丁酉 癸卯「丁火日元生于戌月偏旺……
            // 月令戌土即论土也论火」为异（该盘月令净受伤 0，走「令不受制以弱论」之途，与师不合如故）——二例何以别之，待师示。
            val muYueNote = if (yinGanMuYue(dayStem, lingBranch)) {
                "；${dayStem.chinese}为阴干而生于墓月（${lingBranch.chinese}为${dayEl.chinese}之墓）——四土即论土又论日主之同类：" +
                    "师曰「乙木日元生于未月弱」（第十一章一节一例2），以弱论；第七章例二十一「丁火日元生于戌月偏旺……月令戌土即论土也论火」为异，何以别之待师示"
            } else {
                ""
            }
            // 第七章·三例1（代令一次受制）、四例1（月令一次受制）、例七、例十三……——令不帮扶而受制，日主无坐下强根、不得令生印星之助者，师皆断弱
            val daiLing = if (!isMonth) "——第七章·三：年支一次受制时应小于50%——" else "——"
            // 通根身库（丙戌、丁未、壬辰、癸丑——第六章·9「丙戌、丁未、壬辰、癸丑为天干通根身库，其力量大于通根」）是日主之根，唯不入『坐下之根则旺』之列
            //   （第七章 例七 癸酉 丁巳 癸丑 戊午「不论巳酉丑三合绊，只论酉巳互绊，丑土晦巳火，此命为身弱」）——判语于此不可曰「既无坐下强根」：
            //   第十一章四节·二 子女有文凭例 绥凌粮库杨某 戊戌 乙卯 壬辰 辛丑「坐下辰土为根，时干辛金生身为用，身弱用印比」
            val zuoXiaNote =
                if (shenKuGen(dayStem, riZhi.branch) && !riZhiJinShi) {
                    "日主坐下${riZhi.branch.chinese}土通根身库（第六章·9）、其力大于通根，唯通根身库不入『坐下之根则旺』之列" +
                        "（第七章 例七 癸酉 丁巳 癸丑 戊午「此命为身弱」）"
                } else {
                    "日主既无坐下强根"
                }
            return WangShuai(
                "$head，本以弱论；${lingLabel}在局中${shangText}$shouZhi$shangNote$daiLing" +
                    zuoXiaNote + "、亦无令生印星之助——仍以弱论$huaGuanNote$muYueNote：日主弱",
                "身弱",
                riZhiNote,
            )
        }

        val head = "第七章·二：月令帮扶日元——${day}${where}，令为日主之${lei.chinese}，决定了日干有50%的旺之可能；"
        val li = when (shang) {
            0 -> "${lingLabel}在局中不受制$shangNote——日干以旺论（第七章·二·4）：日主旺" to "身旺"
            // 第七章例一（庚子 癸未 戊寅 壬子）：「戊土日元生于未月旺，未土一次受伤应占50%，加上日元戊土所占的比例，戊土属旺」
            1 -> if (isMonth) {
                "${lingLabel}在局中${shangText}$shouZhi$shangNote——月令一次受伤应占50%，加上日干${day}自身所占的比例——属旺（第七章例一）：日主旺" to "身旺"
            } else {
                // 第七章·三「月支空亡，以年支定旺衰，但年支一次受制时应小于50%」——代令一次受制，令之力不足以定旺，
                // 以弱论（【基线】据二·2「应小于50%」之例推演；已授诸例无此式——例十八之月支寅空亡不克年支辰，代令不受制）
                "${lingLabel}在局中${shangText}$shouZhi$shangNote——第七章·三：年支一次受制时应小于50%，令之力不足以定旺——以弱论：日主弱" to "身弱"
            }
            // 第七章例四（癸卯 乙丑 辛巳 丁酉）：「辛金生于丑月应该为旺，但丑被卯乙双克，生辛之力大减……为身弱命（这就是月令两次受伤）」；
            // 【基线】令二次受伤（应小于50%）而另有贴日干、坐下有根、无伤之印比干帮身者，以身旺论——第十章四节·四例4 河北李某
            //   「月令子水虽然二次受伤，但有年干癸水生甲木帮身，此命局为身旺」：二次受伤之后仍须综合其余之生扶与克泄耗（例四「辛又被巳丁双克」
            //   而无贴日干之印比——弱）；四节一例2 绥凌医院张某「综合分析……偏旺」无贴日干之印比，仍不合——待师示
            2 -> {
                val bangShen = listOf(1, 3).filter { tieGanYinBiYouLi(dayEl, bazi, it) }
                    .joinToString("、") { PillarStemLabels[it] + bazi.stems[it].chinese + bazi.stems[it].element.chinese }
                if (bangShen.isNotEmpty()) {
                    "${lingLabel}在局中${shangText}$shouZhi$shangNote——月令二次受伤，应小于50%，生身之力大减（第七章例四「这就是月令两次受伤」）$qiJie；" +
                        "然${bangShen}贴日干帮身（坐下有根、无伤）——综合评衡，日主仍旺（第十章四节·四例4 河北李某「月令子水虽然二次受伤，" +
                        "但有年干癸水生甲木帮身，此命局为身旺」——【基线】，待师示）：日主旺" to "身旺"
                } else {
                    "${lingLabel}在局中${shangText}$shouZhi$shangNote——月令二次受伤，应小于50%，生身之力大减" +
                        "（第七章例四「这就是月令两次受伤」）$qiJie：日主弱" to "身弱"
                }
            }
            // 第七章例二（辛丑 癸巳 丙子 丁酉）：「月令巳火虽三次受制却不从弱，巳火其根不拨……身弱用比」；
            // 七例2（辛亥 癸巳 己酉 戊辰）：「月令巳火三次受制无力，己土日元从弱」——从与不从之别待授
            else -> {
                val times = if (shang == 3) "月令三次受伤，月令之力小于30%（第七章·二·3）" else "月令受伤${shang}次，月令之力愈小"
                // 制神皆受伤者出「不任制」之注；否则出通注
                "${lingLabel}在局中${shangText}$shouZhi$shangNote——$times${zhiShenNote.ifEmpty { qiJie }}：日主弱" to "身弱"
            }
        }
        // 令为辰丑而邻支（不空）有巳午火——火生土（第六章·8「巳午火生辰戌丑未土」）：引擎于辰丑遇火只记「泄火（晦火）」（第六章·5），未计其得生；
        //   判弱者注之——第十一章四节 乾 壬子 甲辰 辛巳 丙申「月令辰土虽二次受制，但又有日支巳火相生，仍不弱。综合平衡分析辛金日元旺，取财官伤为用」；
        //   然第七章例四 癸卯 乙丑 辛巳 丁酉 同式（辛金日主、湿土当令二次受伤、日支巳），师曰「丑被卯乙双克，生辛之力大减，辛又被巳丁双克，为身弱命」——
        //   计其得生则二例皆翻为旺（全量快照二百一十八盘之变者唯此二盘；唯旺衰之判、力度簿两读皆然），二例异断，何以别之待师示。判法不动，唯注。
        val huoShengNote =
            if (li.second == "身弱" && (lingBranch == EarthlyBranch.CHEN || lingBranch == EarthlyBranch.CHOU)) {
                val huo = listOf(lingLi - 1, lingLi + 1)
                    .filter { it in 0..3 && it !in kongZhiOf(bazi) && bazi.pillars[it].branch.element == Element.FIRE }
                    .joinToString("、") { PillarBranchLabels[it] + bazi.pillars[it].branch.chinese }
                if (huo.isEmpty()) {
                    ""
                } else {
                    "（${huo}生${lingLabel}土——第六章·8「巳午火生辰戌丑未土」；引擎未计其得生（辰丑遇火只记泄火〔晦火〕——第六章·5）：" +
                        "计之则与受制相抵、令一次受伤而以旺论——第十一章四节 乾 壬子 甲辰 辛巳 丙申「月令辰土虽二次受制，但又有日支巳火相生，仍不弱。综合平衡分析辛金日元旺」；" +
                        "然第七章例四 癸卯 乙丑 辛巳 丁酉 同式，师曰「丑被卯乙双克，生辛之力大减，辛又被巳丁双克，为身弱命」——二例异断，何以别之待师示）"
                }
            } else {
                ""
            }
        return WangShuai(head + li.first + huoShengNote, li.second, riZhiNote)
    }

    /**
     * 日支之力（第七章·四「日支二次受制时，日支之力尽失」；七「并非……日支二次受制就无力，有时既逢生又受制作用会相互抵消」）：
     * - 四例1「日支子水受月令午火一次冲伤，又受时支卯木二次泄伤已无生身之力」——冲伤、泄伤并计；
     * - 七例3「日支丑土虽然二次受制应有力，只因年支寅木克月支戌土使戌土刑丑土之力减弱，时干戊土克坐下子水，
     *   子水合绊丑土之力也减弱，那么丑土虽然二次受伤应有生身之力」——制神皆受伤则不任制。
     * 受伤二次者出注，余为空串。
     */
    private fun riZhiLiZhiNote(riZhi: YunBoZhiLiDu, bazi: BaziResult, zhiYong: List<YunBoZhiYong>): String {
        // 冲伤、泄于他支并计；同柱支生干之化泄别列不计
        val tongXie = riZhi.events.count { it.contains("（同柱支生干）") }
        val shang = riZhi.zhi + riZhi.xie - tongXie
        if (shang < 2) return ""
        val xie = if (riZhi.xie - tongXie > 0) "、因生他支而泄${riZhi.xie - tongXie}" else ""
        val tong = if (tongXie > 0) "；又生同柱之干而泄（化泄）" else ""
        val fengSheng = if (riZhi.zeng > 0) "；日支既逢生${riZhi.zeng}又受伤——作用相互抵消" else ""
        val head = "日支${riZhi.branch.chinese}${riZhi.element.chinese}在局中受伤${shang}次（受制${riZhi.zhi}$xie）$tong——" +
            "日支二次受制时，日支之力尽失（第七章·四）；然"
        val zs = zhiShen(riZhi.label, bazi, zhiYong)
        return if (zs.isNotEmpty() && zs.all { it.second }) {
            "${head}制神${zs.joinToString("、") { it.first }}皆受伤——受伤则不任制，日支虽二次受伤仍有生身之力" +
                "（第七章·七例3）$fengSheng"
        } else {
            "${head}受伤之程度视制神之力、是否逢生而定，非一见二次受制即断无力（第七章·七）$fengSheng"
        }
    }

    /**
     * 根气之注（第六章·3、9）——
     * - 9「丙戌、丁未、壬辰、癸丑为天干通根身库，其力量大于通根」（丙丁火通根于未戌所藏之火、壬癸水通根于辰丑所藏之水）；
     * - 3「丙火、戊土、壬水见坐支墓为通根……阳干的墓库不在月令时，而出现在坐支时是日元的根，对日元有帮扶作用」
     *   （甲无甲未、庚无庚丑之柱；丙戌、壬辰已从第 9 条，故此处唯戊戌）。
     */
    private fun genJiNoteOf(bazi: BaziResult): String {
        val dayStem = bazi.dayPillar.stem
        if (bazi.dayPillar.fullName in SHEN_KU) {
            val ku = if (dayStem.element == Element.FIRE) "未戌" else "辰丑"
            val cang = if (dayStem.element == Element.FIRE) "火" else "水"
            return "丙戌、丁未、壬辰、癸丑为天干通根身库——日柱${bazi.dayPillar.fullName}：" +
                "${dayStem.chinese}${dayStem.element.chinese}通根身库（${ku}中藏${cang}），其力量大于通根"
        }
        val mu = MU_KU.getValue(dayStem.element)
        // 「阳干的墓库**不在月令时**，而出现在坐支时是日元的根」——墓库在令者已从「墓月弱」，不曰通根
        if (dayStem.yang && bazi.dayPillar.branch == mu && lingBranchOf(bazi) != mu) {
            return "阳干之墓库不在月令而出现在坐支——${dayStem.chinese}坐${mu.chinese}（${dayStem.element.chinese}之墓）为通根，" +
                "是日元的根，对日元有帮扶作用"
        }
        return ""
    }

    /**
     * 同柱支克干——**辰丑土之中藏水，不克水**（第六章·5）：水干坐辰、丑者不以克论。干有力与否之判（[geJuNotes]、[youLiOfGan]、
     * [tieGanYinBiYouLi]）早已然之；同柱之注与社会规律之注今从之——此前二注于水干坐辰、丑者仍作「辰／丑土克壬／癸水」，
     * 与明文及判法相抵（2026-12-28 锚第十一章一节 父母例1 丁巳 癸丑 壬午 壬寅〔月柱癸丑〕时修）。
     */
    private fun zhiKeGan(b: EarthlyBranch, s: HeavenlyStem): Boolean =
        b.element.controls == s.element && !(s.element == Element.WATER && (b == EarthlyBranch.CHEN || b == EarthlyBranch.CHOU))

    /**
     * 同柱干支之克（第六章·7、9）——「天干作用地支」：
     * - 干克支（例二十「年干己土克亥水」——官星为忌被制）；支克干（水干坐辰丑者不然——见 [zhiKeGan]，改注「不克」）；
     *   未戌之中藏火克金干（例十八「取坐下戌土可克日元庚金为用」）。同柱而论；隔柱之干支是否作用待师示。
     */
    private fun tongZhuNotes(bazi: BaziResult): List<String> {
        val out = mutableListOf<String>()
        bazi.pillars.forEachIndexed { i, p ->
            val lg = "${PillarStemLabels[i]}${p.stem.chinese}"
            val lz = "${PillarBranchLabels[i]}${p.branch.chinese}"
            val same = p.stem.yang == (p.branch.ordinal % 2 == 0)
            val f = if (same) "力大（同性）" else "力小（异性）"
            when {
                p.stem.element.controls == p.branch.element ->
                    out += "$lg${p.stem.element.chinese}克$lz${p.branch.element.chinese}·$f——天干作用地支，${lz}减力"
                zhiKeGan(p.branch, p.stem) ->
                    out += "$lz${p.branch.element.chinese}克$lg${p.stem.element.chinese}·$f——地支作用天干，${lg}减力"
                p.branch.element.controls == p.stem.element ->
                    out += "$lz${p.branch.element.chinese}不克$lg${p.stem.element.chinese}——辰丑土之中藏水，不克水（第六章·5）"
                (p.branch == EarthlyBranch.WEI || p.branch == EarthlyBranch.XU) && p.stem.element == Element.METAL ->
                    out += "${lz}克${lg}——未戌土之中藏火，克金·$f"
            }
        }
        return out
    }

    /**
     * 同柱干支之生克——「天干作用地支」：
     * - 干克支（例二十「年干己土克亥水」；第七章例二「月令巳火虽三次受制」，其一即月干癸水克月支巳火）——其支受制，计入力度簿；
     * - 支生干（第七章·四例1「时支卯木又被时干丁火化泄」）——其支因生而泄，别计；
     * - 干生支（第十章四节·四例2「时支子水虽被日支午火冲伤，但得时干庚金相生可作日元壬水之根」）——其支得生（增力），别计。
     */
    private fun withTongZhu(ledger: List<YunBoZhiLiDu>, bazi: BaziResult): List<YunBoZhiLiDu> =
        ledger.mapIndexed { i, zd ->
            val p = bazi.pillars[i]
            val lg = "${PillarStemLabels[i]}${p.stem.chinese}"
            when {
                p.stem.element.controls == p.branch.element -> zd.copy(
                    zhi = zd.zhi + 1,
                    events = zd.events + "${lg}${p.stem.element.chinese}克${zd.label}${p.branch.element.chinese}（同柱干克支） → 受克（减力）",
                )
                // 未戌（干土）不生金干（第二章·地支作用·1）
                p.branch.element.generates == p.stem.element && !(ganTu(p.branch) && p.stem.element == Element.METAL) -> zd.copy(
                    xie = zd.xie + 1,
                    events = zd.events + "${zd.label}${p.branch.element.chinese}生${lg}${p.stem.element.chinese}（同柱支生干） → 泄（减力）",
                )
                // 干生坐支——坐支得生（第十章四节·四例2 绥凌薄某「时支子水虽被日支午火冲伤，但得时干庚金相生可作日元壬水之根」）：
                // 「支生干则支泄」之反面；火坐辰丑曰晦伤（第六章·5），不计辰丑得生——与邻支「辰丑泄火」之不计得生同
                p.stem.element.generates == p.branch.element &&
                    !(p.stem.element == Element.FIRE && (p.branch == EarthlyBranch.CHEN || p.branch == EarthlyBranch.CHOU)) ->
                    zd.copy(
                        zeng = zd.zeng + 1,
                        events = zd.events + "${lg}${p.stem.element.chinese}生${zd.label}${p.branch.element.chinese}（同柱干生支） → 得生",
                    )
                else -> zd
            }
        }

    /**
     * 局中空亡之支的位序（第十章四节·一（一）空亡填实法则：「空亡是以日柱为主，局中年、月、时支见者为空」——
     * 而 1「空亡在年支出现不为空，年支为太岁……太岁不能空，不以空亡而论」）：唯月支（1）、时支（3）之落旬空者论空。
     */
    fun kongZhiOf(bazi: BaziResult): List<Int> {
        val kong = xunKongOf(bazi)
        return listOf(1, 3).filter { bazi.branches[it] in kong }
    }

    /** 旬空二支：日柱所在旬（甲子／甲戌／甲申／甲午／甲辰／甲寅旬）之空亡 */
    fun xunKongOf(bazi: BaziResult): List<EarthlyBranch> {
        val xunShou = Pillar.fromCycleIndex(bazi.dayPillar.cycleIndex / 10 * 10)
        return (10..11).map { EarthlyBranch.fromIndex(xunShou.branch.ordinal + it) }
    }

    /**
     * 令支——第六章·6「月令丑土空亡，以年支寅木为令」、第六章·7「月令寅木及时支寅木皆空亡，以年支辰土为令」：
     * 月支落旬空者以年支为令（旺相休囚死、墓月、旺衰皆以令支论）；年支亦空者何以代之待师示，仍以年支论。
     */
    fun lingBranchOf(bazi: BaziResult): EarthlyBranch =
        if (bazi.monthPillar.branch in xunKongOf(bazi)) bazi.yearPillar.branch else bazi.monthPillar.branch

    /** 令之五行 */
    fun lingOf(bazi: BaziResult): Element = wuJiOf(lingBranchOf(bazi)).ling

    /**
     * 令是否即月支本位（月支不落旬空）——月支空亡则以年支为令（[lingBranchOf]），**年支与月支同字者（甲辰 戊辰）亦然**：
     * 不可以「令支==月支」判之（fix——2027-01-02，第十一章四节 六 无子例 藤州市王某 甲辰 戊辰 丙申 甲午 到后察出：
     * 此前同字而月支空亡者误作月令本位——旺衰读月支之力度簿而非代令年支之、令之制神取月支、五行注曰「月令辰」而不曰「以年支辰为令」）。
     */
    private fun lingIsMonth(bazi: BaziResult): Boolean = bazi.monthPillar.branch !in xunKongOf(bazi)

    /**
     * 四墓库之论——已授者唯第六章·1「甲乙木见辰戌丑未均论财」：
     * 「辰戌丑未在局中见日元甲乙木均论财，未土不为甲木之根。但辰丑土在局中起克火作用时也以印枭论，
     *   未戌土在局中起克金作用时也以伤食论。」
     * 【基线】「起克火／克金作用」姑以局中有火／有金（天干或地支本气）为据——何谓「起作用」待师示。余日主之论待师传。
     */
    private fun muKuNotes(bazi: BaziResult): List<String> {
        val dayEl = bazi.dayPillar.stem.element
        // 第六章·4：「辰丑土在命局中不帮扶戊己土……但在大运流年上有时也会帮助戊己土。辰丑土见戊己土日元启水作用时论财，
        //            启土作用时论比劫，视命局而定。」；第六章·3：「辰土在局中即论土又论水」。【基线】土日主（戊己）见辰丑皆注；
        //            「启水／启土作用」之判法待师示，此处两存其说。
        if (dayEl == Element.EARTH) {
            val out = mutableListOf<String>()
            val chenChou = bazi.branches.withIndex().filter { it.value == EarthlyBranch.CHEN || it.value == EarthlyBranch.CHOU }
            if (chenChou.isNotEmpty()) {
                val hasChen = chenChou.any { it.value == EarthlyBranch.CHEN }
                out += "${names(chenChou)}——辰丑土在命局中不帮扶戊己土：启水作用时论财、启土作用时论比劫（视命局而定——判法待师示）" +
                    (if (hasChen) "；辰又即论土又论水" else "") + "；在大运流年上有时亦会帮助戊己土"
            }
            // 第六章·6：「未戌土是戊己土的根，未戌土能帮扶戊己土」
            val weiXu = bazi.branches.withIndex().filter { it.value == EarthlyBranch.WEI || it.value == EarthlyBranch.XU }
            if (weiXu.isNotEmpty()) out += "${names(weiXu)}——未戌土是戊己土的根，能帮扶戊己土"
            return out
        }
        if (dayEl != Element.WOOD) return emptyList()
        val tu = bazi.branches.withIndex().filter { it.value.element == Element.EARTH }
        if (tu.isEmpty()) return emptyList()
        val hasFire = bazi.stems.any { it.element == Element.FIRE } || bazi.branches.any { it.element == Element.FIRE }
        val hasMetal = bazi.stems.any { it.element == Element.METAL } || bazi.branches.any { it.element == Element.METAL }
        val out = mutableListOf<String>()
        out += "${names(tu)}——辰戌丑未在局中见日元甲乙木均论财（未土不为甲木之根）"
        val chenChou = tu.filter { it.value == EarthlyBranch.CHEN || it.value == EarthlyBranch.CHOU }
        if (hasFire && chenChou.isNotEmpty()) out += "${names(chenChou)}（湿土）在局中起克火作用——亦以印枭论"
        val weiXu = tu.filter { it.value == EarthlyBranch.WEI || it.value == EarthlyBranch.XU }
        if (hasMetal && weiXu.isNotEmpty()) out += "${names(weiXu)}（干土）在局中起克金作用——亦以伤食论"
        return out
    }

    /** 支之位名串，如「年支辰、日支辰」 */
    private fun names(bs: List<IndexedValue<EarthlyBranch>>): String =
        bs.joinToString("、") { "${PillarBranchLabels[it.index]}${it.value.chinese}" }

    // ── 第一章第一节 · 阴阳 ──

    private fun yinYangPart(bazi: BaziResult): YunBoYinYang {
        val zi = mutableListOf<YunBoZi>()
        bazi.pillars.forEachIndexed { i, p ->
            zi += YunBoZi(PillarStemLabels[i], p.stem.chinese, isStem = true, yinYangOf(p.stem), p.stem.element)
            zi += YunBoZi(PillarBranchLabels[i], p.branch.chinese, isStem = false, yinYangOf(p.branch), p.branch.element)
        }
        val yang = zi.count { it.yinYang == YinYang.YANG }
        val yin = zi.size - yang
        val tai = taiOf(yang, zi.size)
        return YunBoYinYang(
            yang = yang,
            yin = yin,
            zi = zi,
            tai = tai,
            basis = "八字阳${yang}阴${yin}（阳占${percent(yang, zi.size)}%）——" + when (tai) {
                YunBoYinYangTai.PING_HENG -> "阳阴相当，阴阳平衡、和谐统一"
                YunBoYinYangTai.YANG_SHENG_YIN_SHUAI -> "阳多于阴，阳盛则阴衰"
                YunBoYinYangTai.YIN_SHENG_YANG_SHUAI -> "阴多于阳，阴盛则阳衰"
                YunBoYinYangTai.YANG_JI -> "四柱皆阳，八字纯阳，阳盛至极"
                YunBoYinYangTai.YIN_JI -> "四柱皆阴，八字纯阴，阴盛至极"
            },
            shenTi = when (tai) {
                YunBoYinYangTai.YIN_SHENG_YANG_SHUAI, YunBoYinYangTai.YIN_JI -> "阴盛而阳衰之应：四肢无力、浑身发冷、未老先衰"
                YunBoYinYangTai.YANG_SHENG_YIN_SHUAI, YunBoYinYangTai.YANG_JI -> "阳多而阴衰之应：浑身发热、口干舌燥"
                YunBoYinYangTai.PING_HENG -> ""
            },
            zhuanHua = when (tai) {
                YunBoYinYangTai.YANG_JI -> "阳极生阴——阴极生阳，阳极生阴；物极必反"
                YunBoYinYangTai.YIN_JI -> "阴极生阳——阴极生阳，阳极生阴；物极必反"
                else -> ""
            },
        )
    }

    // ── 第一章第二节 · 五行 ──

    private fun wuXingItems(bazi: BaziResult): List<YunBoWuXingItem> =
        Element.entries.map { wuXingItem(bazi, it, lingOf(bazi)) }

    private fun wuXingPart(bazi: BaziResult, items: List<YunBoWuXingItem>, zhiLiDu: List<YunBoZhiLiDu>): YunBoWuXing {
        val lingBranch = lingBranchOf(bazi)
        val wuJi = wuJiOf(lingBranch)
        val ling = wuJi.ling
        val monthNote = if (lingIsMonth(bazi)) {
            "月令${lingBranch.chinese}·${wuJi.chinese}（${ling.chinese}旺）"
        } else {
            "月令${bazi.monthPillar.branch.chinese}空亡——以年支${lingBranch.chinese}为令·${wuJi.chinese}（${ling.chinese}旺）"
        }
        val lingNote = "${ling.chinese}旺（当令者旺），${ling.generates.chinese}相（${ling.chinese}所生者），" +
            Element.entries.first { it.generates == ling }.chinese + "休（生${ling.chinese}者），" +
            Element.entries.first { it.controls == ling }.chinese + "囚（克${ling.chinese}者），" +
            "${ling.controls.chinese}死（${ling.chinese}所克者）"
        val byEl = items.associateBy { it.element }
        val out = mutableListOf<YunBoShiHeng>()

        // 反生为克：母太过，生之太过反成克（凡事皆有个限度，物极必反）
        Element.entries.forEach { child ->
            val mother = Element.entries.first { it.generates == child }
            val m = byEl.getValue(mother)
            val c = byEl.getValue(child)
            if (duo(m.count, c.count) && jiLingBuRuoYu(m.state, c.state)) {
                out += YunBoShiHeng(
                    type = YunBoShiHengType.FAN_SHENG_KE,
                    phrase = FAN_SHENG_KE.getValue(mother).second,
                    detail = "${mother.chinese}${m.count}字·${m.state.chinese}，${child.chinese}${c.count}字·${c.state.chinese}" +
                        "——${mother.chinese}是生${child.chinese}的，但${mother.chinese}太多，反而使${child.chinese}失去应有的作用",
                )
            }
        }

        // 反克：旺克衰、强克弱——被克者旺强，克者反受其伤
        Element.entries.forEach { k ->
            val v = k.controls
            if (isFanKe(v, k, byEl)) {
                val vi = byEl.getValue(v)
                val ki = byEl.getValue(k)
                out += YunBoShiHeng(
                    type = YunBoShiHengType.FAN_KE,
                    phrase = FAN_KE.getValue(k).second,
                    detail = "${v.chinese}${vi.count}字·${vi.state.chinese}，${k.chinese}${ki.count}字·${ki.state.chinese}" +
                        "——${k.chinese}能克${v.chinese}，然${v.chinese}旺强，${k.chinese}反受其伤",
                )
            }
        }

        // 亢乘：亢极太过往往易折；有制则成器（「金旺得火，方成器皿」）
        // 例八补正：「有制」须看制神自身是否受伤——癸丑癸亥癸丑壬戌：水5字当令而土3字在局，然丑戌互刑受伤、土不任制，师断从强格
        items.filter { it.state == WangXiang.WANG && it.count >= KANG_CHENG_MIN_COUNT }.forEach { x ->
            val ctrlEl = Element.entries.first { it.controls == x.element }
            val ctrl = byEl.getValue(ctrlEl)
            val youZhi = ctrl.count > 0
            val zhiShang = zhiLiDu.filter { it.element == ctrlEl && it.zhi > 0 }
            val phrase = when {
                x.element == Element.METAL && youZhi && zhiShang.isEmpty() -> "金旺得火，方成器皿"
                x.element == Element.METAL && youZhi -> "金旺得火·制神受伤"
                x.element == Element.METAL -> "金旺无火·亢极易折"
                youZhi && zhiShang.isEmpty() -> "${x.element.chinese}旺得${ctrlEl.chinese}"
                youZhi -> "${x.element.chinese}旺得${ctrlEl.chinese}·制神受伤"
                else -> "${x.element.chinese}旺无${ctrlEl.chinese}·亢极易折"
            }
            out += YunBoShiHeng(
                type = YunBoShiHengType.KANG_CHENG,
                phrase = phrase,
                detail = "${x.element.chinese}当令而${x.count}字——亢极太过往往易折；" +
                    if (!youZhi) {
                        "局中无${ctrlEl.chinese}，亢极无制、太过易折"
                    } else if (zhiShang.isEmpty()) {
                        "局中有${ctrlEl.chinese}（${ctrl.count}字）制之，亢而有制"
                    } else {
                        val shang = zhiShang.filter { it.branch.element == ctrlEl }.joinToString("、") { it.label }
                        "局中有${ctrlEl.chinese}（${ctrl.count}字）制之，然${shang}已受制——制神受伤则不任制（据例八：师断从强格——【基线】）"
                    },
            )
        }

        return YunBoWuXing(
            wuJi = wuJi,
            monthNote = monthNote,
            lingNote = lingNote,
            items = items,
            tuNote = bazi.branches.filter { it.element == Element.EARTH }
                .takeIf { it.isNotEmpty() }
                ?.joinToString("、") { "${it.chinese}（${if (ganTu(it)) "干土" else "湿土"}）" }
                ?.let { "局中之土：$it——干土者其中藏火，湿土则其中含水" }
                ?: "",
            shiHeng = out,
        )
    }

    /** 一行之数：天干与本气地支计字数，藏干之异于本气者另列（参考）。 */
    private fun wuXingItem(bazi: BaziResult, el: Element, ling: Element): YunBoWuXingItem {
        val chars = mutableListOf<String>()
        val cang = mutableListOf<String>()
        bazi.pillars.forEachIndexed { i, p ->
            if (p.stem.element == el) chars += "${PillarStemLabels[i]}${p.stem.chinese}"
            if (p.branch.element == el) chars += "${PillarBranchLabels[i]}${p.branch.chinese}"
            branchHiddenStems.getValue(p.branch)
                .filter { it.element == el && it.element != p.branch.element }
                .forEach { cang += "${PillarBranchLabels[i]}${p.branch.chinese}藏${it.chinese}" }
        }
        return YunBoWuXingItem(el, chars.size, chars, cang, stateOf(el, ling))
    }

    // ── 第二章 · 天干 ──

    /** 命局相邻二干之作用：相合→相冲→相生→相克（含反克）；比和者记比和。 */
    private fun ganGuanXiPart(bazi: BaziResult, byEl: Map<Element, YunBoWuXingItem>): List<YunBoGanGuanXi> {
        val stems = bazi.stems
        return (0..2).map { i ->
            val a = stems[i]
            val b = stems[i + 1]
            val acts = listOfNotNull(heAction(a, b), chongAction(a, b, byEl), shengAction(a, b), keAction(a, b, byEl))
            YunBoGanGuanXi(
                label = "${PillarStemLabels[i]}—${PillarStemLabels[i + 1]}",
                pair = "${a.chinese}（${PillarStemLabels[i]}）—${b.chinese}（${PillarStemLabels[i + 1]}）",
                actions = acts.ifEmpty { listOf("${a.chinese}${b.chinese}比和（同属${a.element.chinese}，无生克合）") },
            )
        }
    }

    /**
     * 天干五合（第二章·天干作用·3）：
     * - 合化条件A：命局中的相邻二干不以化论——例一「日月丁壬相合，月令为木，局中木旺也不以化论」；
     * - 例二：「丙辛相合为互绊」——合而不化，两干互相牵绊。正逆皆论合。
     */
    private fun heAction(a: HeavenlyStem, b: HeavenlyStem): String? {
        val (partner, he) = WU_HE[a] ?: return null
        if (partner != b) return null
        return "${he.name}相合·合化${he.hua.chinese}（${he.heShu}）——命局相邻二干不以化论，相合为互绊"
    }

    /** 天干四冲（第二章·天干作用·4）：甲庚／乙辛／丙壬／丁癸——正逆皆论冲 */
    private fun chongAction(a: HeavenlyStem, b: HeavenlyStem, byEl: Map<Element, YunBoWuXingItem>): String? {
        if (TIAN_GAN_CHONG[a] != b) return null
        return chongText(a, b, byEl, emptyList())
    }

    /** 冲名以干序之先者居首，如「甲庚相冲」「乙辛相冲」 */
    private fun chongName(a: HeavenlyStem, b: HeavenlyStem): String =
        listOf(a, b).sortedBy { it.ordinal }.joinToString("") { it.chinese }

    /**
     * 相冲之断语：「相冲双方均减力，旺者减力小，弱者减力大」——孰弱见 [chongRuoZhe]。
     * [extra]＝所入之运岁干支所属五行（论原局相邻之冲时为空）。
     */
    private fun chongText(a: HeavenlyStem, b: HeavenlyStem, byEl: Map<Element, YunBoWuXingItem>, extra: List<Element>): String {
        val ruo = chongRuoZhe(a.element, b.element, byEl, extra)
        val tail = when (ruo) {
            a.element -> "（${a.chinese}之${a.element.chinese}力弱，减力大）"
            b.element -> "（${b.chinese}之${b.element.chinese}力弱，减力大）"
            else -> "（二者之力均，各减其力）"
        }
        return "${chongName(a, b)}相冲——相冲双方均减力，旺者减力小，弱者减力大$tail"
    }

    /**
     * 相冲双方孰弱（基线）：以各所属五行在「原局＋所入之运岁干支」之字数较，字数同则以原局月令之季令较（旺＞相＞囚＞休＞死）；
     * 均等则无孰弱。例三：辛未年冲月干乙——木1字、金得运干庚与流年干辛为2字，乙木弱而减力大。
     */
    private fun chongRuoZhe(x: Element, y: Element, byEl: Map<Element, YunBoWuXingItem>, extra: List<Element>): Element? {
        val cx = byEl.getValue(x).count + extra.count { it == x }
        val cy = byEl.getValue(y).count + extra.count { it == y }
        return when {
            cx != cy -> if (cx < cy) x else y
            byEl.getValue(x).state.rank != byEl.getValue(y).state.rank ->
                if (byEl.getValue(x).state.rank > byEl.getValue(y).state.rank) x else y
            else -> null
        }
    }

    /**
     * 干支同柱之化泄（生者被泄）：
     * - 干生坐支——坐支之五行当令者曰「旺化」（例三「乙木在局中被巳火旺化」）；非令者曰「化泄」
     *   （例二十一「时干癸水虚浮无根又被坐下卯木化泄」）；干为火而坐支为辰丑者曰「晦伤」
     *   （五例2「时干丁火……又被坐下丑土晦伤」——第六章·5 辰丑土之中藏水，泄火）；
     * - 支生干——支被化泄（第七章·四例1「时支卯木又被时干丁火化泄」）。
     */
    private fun huaNotes(bazi: BaziResult): List<String> {
        val ling = lingOf(bazi)
        return bazi.pillars.mapIndexedNotNull { i, p ->
            val lg = "${PillarStemLabels[i]}${p.stem.chinese}"
            val lz = "${PillarBranchLabels[i]}${p.branch.chinese}"
            val gs = "${p.stem.chinese}${p.stem.element.chinese}"
            val zs = "${p.branch.chinese}${p.branch.element.chinese}"
            when {
                p.stem.element.generates == p.branch.element -> when {
                    // 火坐辰丑——辰丑藏水泄火（晦火），曰晦伤（五例2「时干丁火……被坐下丑土晦伤」）
                    p.stem.element == Element.FIRE && (p.branch == EarthlyBranch.CHEN || p.branch == EarthlyBranch.CHOU) ->
                        "${lg}坐${lz}——${gs}生${zs}，辰丑土之中藏水、泄火（晦火），${gs}被坐下${zs}晦伤"
                    p.branch.element == ling -> "${lg}坐${lz}——${gs}生${zs}，${zs}当令旺，${gs}被${zs}旺化"
                    else -> "${lg}坐${lz}——${gs}生${zs}，${gs}被坐下${zs}化泄"
                }
                p.branch.element.generates == p.stem.element && !(ganTu(p.branch) && p.stem.element == Element.METAL) ->
                    "${lz}生${lg}——${zs}生${gs}，${lz}${p.branch.element.chinese}被${lg}${p.stem.element.chinese}化泄"
                else -> null
            }
        }
    }

    /**
     * 旬空之注：日柱所在旬之空亡二支；月支空亡者记「以年支为令」（第六章·6、7；第十章四节·一（一）2）。
     * 年支虽在旬空亦不以空亡论（同节 1「太岁不能空」），不列；空亡之义用见 [kongWangNotes]。
     */
    private fun xunKongNote(bazi: BaziResult): String {
        val day = bazi.dayPillar
        val kong = xunKongOf(bazi)
        val xunShou = Pillar.fromCycleIndex(day.cycleIndex / 10 * 10)
        val base = "日柱${day.fullName}属${xunShou.fullName}旬——旬空${kong.joinToString("") { it.chinese }}"
        val kongZhi = kongZhiOf(bazi)
        if (kongZhi.isEmpty()) return base
        val labels = kongZhi.joinToString("、") { PillarBranchLabels[it] + bazi.branches[it].chinese }
        return if (bazi.monthPillar.branch in kong) {
            "$base（局中${labels}空亡）——月令${bazi.monthPillar.branch.chinese}空亡，以年支${bazi.yearPillar.branch.chinese}为令"
        } else {
            "$base（局中${labels}空亡）"
        }
    }

    /**
     * 空亡填实法则（第十章四节·一（一）1～8）之落在本局者：年支虽在旬空而不以空亡论（1）、月支空亡（2、7）、时支空亡（3）各一行，
     * 有空亡之支者末述其义用（空则不作用于人、逢流年刑冲合则填实——5；大运支不空而与空亡之月支时支相同者亦空——4、6；断事时必需考虑——8）。
     * 局中月支、时支、年支皆不在旬空者为空。只列事实——「用神被制凶，反之则吉，忌神被制吉，反之则凶」「空亡之支在命局断事时
     * 必需考虑」，吉凶与断事之法未授，不判。
     */
    private fun kongWangNotes(bazi: BaziResult): List<String> {
        val kong = xunKongOf(bazi)
        val br = bazi.branches
        val kongZhi = kongZhiOf(bazi)
        val out = mutableListOf<String>()
        if (br[0] in kong) out += "年支${br[0].chinese}虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"
        if (1 in kongZhi) {
            out += "月支${br[1].chinese}空亡——月令为地方官，可以没有：月支等于没有，日元的旺衰以年支${br[0].chinese}来确定，" +
                "分析时与其他一样，看成弱即可（2）；月令空亡，年支与日支也不直接发生作用（7）"
        }
        if (3 in kongZhi) out += "时支${br[3].chinese}空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）"
        if (kongZhi.isEmpty()) return out
        val kongZhe = kongZhi.joinToString("、") { PillarBranchLabels[it] + br[it].chinese }
        return out + (
            "空亡之支空则不作用于人（第九章五例1「巳火在出世时是空的，只是在出世的这个旬中空。出旬不空」、第十章二节例2 蒋介石" +
                "「局中戌土空为吉，戌土填实时泄巳火印星不吉」）；逢流年刑、冲、合后则填实，应与正常的作用关系论（5）——" +
                "即用神被制凶，反之则吉，忌神被制吉，反之则凶（吉凶不判）；大运支出现空亡不为空（4），" +
                "唯与局中空亡之${kongZhe}相同者则大运支亦空（6）；空亡之支在命局断事时必需考虑（8）——断事之法未授"
            )
    }

    /** 起运前诸流年之空亡填实之年（空亡填实法则5——无运支）；无运、无空亡之支或无填实者空 */
    private fun qiYunQianTianShi(bazi: BaziResult, daYun: DaYunInfo?): List<String> {
        val first = daYun?.yuns?.firstOrNull() ?: return emptyList()
        return tianShiNotes(
            bazi, null,
            (bazi.birthDateTime.year until first.startYear).take(15).map { LiuNian(year = it, pillar = Pillar.fromCycleIndex(it - 4)) },
        )
    }

    /**
     * 空亡填实之年（第十章四节·一（一）5「大运支，命局中月支，时支空亡时逢流年刑、冲、合后应与正常的作用关系论」）：
     * 诸流年中，流年支与空亡之月支／时支（并空亡之运支 [kongYunZhi]——6）成合、冲、刑，或流年支即其支者。
     * 例：空亡填实法则例1 绥凌牟某「丁丑流年……戌土为官为盗，此年被盗破财」（丑戌互刑）、「甲辰大运，壬午年，午火财星合绊戌土」（午戌合）；
     * 蒋介石例「1922 年壬戌。戌土填实」（流年支即空亡之支）。只列其年与所成之关系——吉凶不判。
     */
    private fun tianShiNotes(bazi: BaziResult, kongYunZhi: EarthlyBranch?, liuNians: List<LiuNian>): List<String> {
        val kongIdx = kongZhiOf(bazi)
        if (kongIdx.isEmpty() && kongYunZhi == null) return emptyList()
        val ling = lingOf(bazi)
        val targets = kongIdx.map { "命局${PillarBranchLabels[it]}${bazi.branches[it].chinese}" to bazi.branches[it] } +
            listOfNotNull(kongYunZhi?.let { "运支${it.chinese}" to it })
        return liuNians.flatMap { ln ->
            val s = ln.pillar.branch
            val rels = targets.mapNotNull { (name, c) ->
                val r = YunBoDiZhi.tianShiRel(s, c, ling)
                val ju = YunBoDiZhi.tianShiJu(s, c, bazi, kongYunZhi)
                when {
                    r != null -> Triple(r.first, r.second, name)
                    ju != null -> Triple("合", ju, name)
                    else -> null
                }
            }
            if (rels.isEmpty()) return@flatMap emptyList()
            rels.groupBy { it.first to it.second }.map { (rel, ts) ->
                "${ln.year}${ln.pillar.fullName}：流年支${s.chinese}${rel.first}${ts.joinToString("、") { it.third }}" +
                    (if (rel.second.isEmpty()) "" else "（${rel.second}）") +
                    "——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"
            }
        }
    }

    /**
     * 相邻二干相生者，生者被化泄（第八章·三例 1「月干丁火被年干戊土化泄」；五例 2「癸水泄庚金」——与地支「生者泄」、
     * 同柱「干生坐支则干被化泄」同一机理）。
     */
    private fun ganHuaNotes(bazi: BaziResult): List<String> {
        val stems = bazi.stems
        return (0..2).mapNotNull { i ->
            val a = stems[i]
            val b = stems[i + 1]
            val la = "${PillarStemLabels[i]}${a.chinese}"
            val lb = "${PillarStemLabels[i + 1]}${b.chinese}"
            when {
                a.element.generates == b.element -> "${la}生${lb}——${a.chinese}${a.element.chinese}生${b.chinese}${b.element.chinese}，${la}${a.element.chinese}被${lb}${b.element.chinese}化泄"
                b.element.generates == a.element -> "${lb}生${la}——${b.chinese}${b.element.chinese}生${a.chinese}${a.element.chinese}，${lb}${b.element.chinese}被${la}${a.element.chinese}化泄"
                else -> null
            }
        }
    }

    /** 天干相生：同性相生力大，异性相生力小 */
    private fun shengAction(a: HeavenlyStem, b: HeavenlyStem): String? = when {
        a.element.generates == b.element -> "${a.chinese}生${b.chinese}·" + force(a, b, "生")
        b.element.generates == a.element -> "${b.chinese}生${a.chinese}·" + force(b, a, "生")
        else -> null
    }

    /** 天干相克与反克：同性相克力大，异性相克力小；被克者旺则反克（反克依然） */
    private fun keAction(a: HeavenlyStem, b: HeavenlyStem, byEl: Map<Element, YunBoWuXingItem>): String? {
        val k: HeavenlyStem
        val v: HeavenlyStem
        when {
            a.element.controls == b.element -> { k = a; v = b }
            b.element.controls == a.element -> { k = b; v = a }
            else -> return null
        }
        val f = force(k, v, "克")
        return if (isFanKe(v.element, k.element, byEl)) {
            "${k.chinese}克${v.chinese}，${v.element.chinese}旺反克${k.chinese}·$f"
        } else {
            "${k.chinese}克${v.chinese}·$f"
        }
    }

    private fun force(x: HeavenlyStem, y: HeavenlyStem, shengKe: String): String =
        if (x.yang == y.yang) "力大（同性相${shengKe}力大）" else "力小（异性相${shengKe}力小）"

    // ── 大运（只列事实：运柱阴阳消长、运支之季与日主旺相休囚死、运岁之干支与命局之合冲刑——师未授运断，不下吉凶） ──

    private fun yunPing(
        bazi: BaziResult,
        base: YunBoYinYang,
        yun: DaYun,
        byEl: Map<Element, YunBoWuXingItem>,
        zhiLiDu: List<YunBoZhiLiDu>,
        zhiYong: List<YunBoZhiYong>,
        ganGuanXi: List<YunBoGanGuanXi>,
    ): YunBoYun {
        val gan = yun.pillar.stem
        val zhi = yun.pillar.branch
        val addYang = (if (yinYangOf(gan) == YinYang.YANG) 1 else 0) + (if (yinYangOf(zhi) == YinYang.YANG) 1 else 0)
        val yang = base.yang + addYang
        val total = base.yang + base.yin + 2
        val tai = taiOf(yang, total)
        val wuJi = wuJiOf(zhi)
        val yunEl = listOf(gan.element, zhi.element)
        val he = WU_HE[gan]
        val heTargets = if (he == null) emptyList() else bazi.stems.indices.filter { bazi.stems[it] == he.first }
        val yunZhiNotes = YunBoDiZhi.yunZhi(bazi, zhiLiDu, zhi)
        val liuNianZhiNotes = yun.liuNian.flatMap { YunBoDiZhi.liuNianZhi(bazi, zhiLiDu, zhi, it) }
        // 第十章四节·一（一）4、6：大运支出现空亡不为空；唯与局中空亡之月支、时支相同者，大运支亦空——
        // 空则不作用于人，逢流年刑、冲、合则填实（5）：运支之合冲刑、生克泄帮诸条注「填实之年后方论」，填实之年另列
        val yunKong = kongZhiOf(bazi).any { bazi.branches[it] == zhi }
        val kongTail = if (yunKong) "——运支${zhi.chinese}空亡（空亡填实法则6），填实之年后方论" else ""
        val yunKongNote = when {
            yunKong -> "运支${zhi.chinese}与局中空亡之" +
                kongZhiOf(bazi).filter { bazi.branches[it] == zhi }.joinToString("、") { PillarBranchLabels[it] + zhi.chinese } +
                "相同——月支、时支为空时则大运支亦空（第十章四节·一（一）6）：空则不作用于人，逢流年刑、冲、合则填实（见「空亡填实」）"
            // 空亡填实法则例2 绥凌医院张某「年支午火虽空但在年支不为空，运支午火即是年支午火也不为空」——
            // 运支即命局年支者，年支不以空亡论（1），运支亦不空
            zhi in xunKongOf(bazi) -> "运支${zhi.chinese}虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）" +
                (if (bazi.yearPillar.branch == zhi) "；运支${zhi.chinese}即是命局年支${zhi.chinese}——年支不以空亡论（同节 1），运支亦不空" else "")
            else -> ""
        }
        // 运支、流年支之于命局之支：生、克、泄、帮（第十章·四）——已列合、冲、刑、三合、三会之对不重出
        val yunZhiShengKe = suiZhiNotes(zhi, "运支", bazi, yunZhiNotes.filter { it.contains("命局") })
        val liuNianZhiShengKe = yun.liuNian.flatMap { ln ->
            val pre = "${ln.year}${ln.pillar.fullName}："
            suiZhiNotes(ln.pillar.branch, "流年支", bazi, liuNianZhiNotes.filter { it.startsWith(pre) && it.contains("命局") }, pre)
        }
        // 第十章四节·五例3「力量的转换规律」：运岁之干支有为命局之干支者，其与命局他字之相互作用变为单向作用、力量加强
        val zhuanHuan = zhuanHuanNotes(bazi, zhiYong, ganGuanXi, gan, zhi, "运干", "运支", "大运", "")
        val liuNianZhuanHuan = yun.liuNian.flatMap { ln ->
            zhuanHuanNotes(bazi, zhiYong, ganGuanXi, ln.pillar.stem, ln.pillar.branch, "流年干", "流年支", "流年", "${ln.year}${ln.pillar.fullName}：")
        }
        return YunBoYun(
            yunName = "${yun.pillar.fullName}运",
            ageRange = "${yun.startAge}-${yun.endAge}岁",
            yearRange = "${yun.startYear}-${yun.endYear}",
            ganZhiNote = "运干${gan.chinese}·${yinYangOf(gan).chinese}　运支${zhi.chinese}·${yinYangOf(zhi).chinese}",
            yinYangNote = "原局阳${base.yang}阴${base.yin}＋运柱阳${addYang}阴${2 - addYang} → 入局阳${yang}阴${total - yang}",
            ruJuTai = tai,
            yunShi = when (addYang) {
                2 -> YunBoYunShi.YANG_ZHANG
                0 -> YunBoYunShi.YIN_ZHANG
                else -> YunBoYunShi.GE_BAN
            },
            wuJi = wuJi,
            riZhuState = stateOf(bazi.dayPillar.stem.element, wuJi.ling),
            heNote = if (he == null || heTargets.isEmpty()) "" else {
                val where = heTargets.joinToString("、") { PillarStemLabels[it] + bazi.stems[it].chinese }
                "运干${gan.chinese}合命局${where}（${he.second.name}合化${he.second.hua.chinese}）" +
                    "——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"
            },
            chongNote = chongNoteOf(gan, "运干", bazi, byEl, yunEl),
            liuNianNotes = yun.liuNian.flatMap { liuNianNote(bazi, it, byEl, yunEl) },
            yunZhiNotes = yunZhiNotes.map { it + kongTail },
            liuNianZhiNotes = liuNianZhiNotes,
            yunZhiShengKeNotes = yunZhiShengKe.map { it + kongTail },
            yunKongNote = yunKongNote,
            tianShiNotes = tianShiNotes(bazi, if (yunKong) zhi else null, yun.liuNian),
            zhuanHuanNotes = zhuanHuan,
            liuNianZhuanHuanNotes = liuNianZhuanHuan,
            sheHuiNotes = sheHuiNotes(bazi, zhiLiDu, gan, zhi, "运干", "运支"),
            liuNianSheHuiNotes = yun.liuNian.flatMap { ln ->
                sheHuiNotes(bazi, zhiLiDu, ln.pillar.stem, ln.pillar.branch, "流年干", "流年支", "${ln.year}${ln.pillar.fullName}：")
            },
            liuNianZhiShengKeNotes = liuNianZhiShengKe,
            yunGanNotes = suiGanNotes(gan, "运干", bazi),
            liuNianGanNotes = yun.liuNian.flatMap { ln ->
                suiGanNotes(ln.pillar.stem, "流年干", bazi, "${ln.year}${ln.pillar.fullName}：")
            },
            laiYunNote = laiZhiText(gan, zhi, bazi)?.let { t ->
                "命局之干支来到大运上（第十章三节四）：运$t——运岁干支与大运流年直接作用时，以命局之干支被作用论" +
                    (if (bazi.stems.contains(gan) && bazi.branches.contains(zhi)) "；干支同时离开此运必不吉（师断，引擎不判吉凶）" else "")
            } ?: "",
            // 流年之干、支有与命局相同者即列（第十章三节四「大运流年的天干地支为命局中的天干地支时」——分干支论；
            // 三节九例1「甲木为命局中出现即辛金克制甲木」——唯干同至者亦是）
            liuNianLaiYunNotes = yun.liuNian.mapNotNull { ln ->
                laiZhiText(ln.pillar.stem, ln.pillar.branch, bazi)?.let {
                    "${ln.year}${ln.pillar.fullName}：命局之干支来到流年上——流年$it"
                }
            },
            liuNianDuiYunNotes = yun.liuNian.flatMap { ln ->
                val pre = "${ln.year}${ln.pillar.fullName}："
                val zNotes = YunBoDiZhi.yunLiuZhi(zhi, ln.pillar.branch, bazi, pre).ifEmpty {
                    suiZhiDuiText(ln.pillar.branch, zhi, "流年支", "运支")?.let { listOf(pre + it) } ?: emptyList()
                }
                zNotes + (ganDuiText(ln.pillar.stem, gan, "流年干", "运干")?.let { listOf(pre + it) } ?: emptyList()) +
                    (ganChongKeText(ln.pillar.stem, gan, "流年干", "运干")?.let { listOf(pre + it) } ?: emptyList())
            },
        )
    }

    /**
     * 力量的转换规律（第十章四节·五例3 绥凌管某「申巳作用与庚乙作用都是从命局中的相互作用变成单向作用时力量会加强。我把这种方法叫
     * 力量的转换规律」）：运岁之干、支有为命局之干支者（命局之干支来到大运流年上——第十章三节四），其与命局他字之**相互作用**
     * （干之相合互绊、相冲；支之合绊、相冲、互刑——两方俱损）变为**单向作用**（命局不回头作用大运流年——第十章二节·三）：来到者单向
     * 作用于对方，力量加强。例：戊申大运「申金离开吉，与巳火的相互作用变成申金只能制约巳火的作用关系」、庚辰年「庚金合绊乙木」。
     * 只列事实与师语，吉凶不判。
     */
    private fun zhuanHuanNotes(
        bazi: BaziResult,
        zhiYong: List<YunBoZhiYong>,
        ganGuanXi: List<YunBoGanGuanXi>,
        gan: HeavenlyStem,
        zhi: EarthlyBranch,
        ganWhat: String,
        zhiWhat: String,
        where: String,
        prefix: String = "",
    ): List<String> {
        val out = mutableListOf<String>()
        val tail = "——由相互作用变单向作用，力量加强（力量的转换规律——第十章四节·五例3）"
        // 干：命局中与来到者同字之干，及其与邻干之相合（互绊）、相冲
        bazi.stems.indices.filter { bazi.stems[it] == gan }.forEach { j ->
            ganGuanXi.forEach { g ->
                val ab = g.label.split("—")
                if (ab.size != 2 || ab.none { it == PillarStemLabels[j] }) return@forEach
                val k = PillarStemLabels.indexOf(ab.first { it != PillarStemLabels[j] })
                val self = PillarStemLabels[j] + gan.chinese
                val other = PillarStemLabels[k] + bazi.stems[k].chinese
                g.actions.filter { it.contains("相合") || it.contains("相冲") }.forEach { act ->
                    out += "$prefix${ganWhat}${gan.chinese}即命局${self}：命局中${self}与${other}${act.substringBefore("——")}（相互）——${ganWhat}${gan.chinese}来到${where}上，" +
                        "命局不回头作用${where}（第十章·二·三）：${ganWhat}${gan.chinese}单向作用于${other}$tail"
                }
            }
        }
        // 支：命局中与来到者同字之支，及其与他支之合绊、相冲、互刑（两方俱损）
        bazi.branches.indices.filter { bazi.branches[it] == zhi }.forEach { j ->
            val me = PillarBranchLabels[j] + zhi.chinese
            zhiYong.forEach { z ->
                if (!(z.text.contains("合绊") || z.text.contains("相冲") || z.text.contains("互刑"))) return@forEach
                val ab = z.pair.split("—")
                if (ab.size != 2 || ab.none { it == me }) return@forEach
                val k = PillarBranchLabels.indexOf(ab.first { it != me }.let { l -> l.substring(0, 2) })
                val other = PillarBranchLabels[k] + bazi.branches[k].chinese
                out += "$prefix${zhiWhat}${zhi.chinese}即命局${me}：命局中${me}与${other}${z.text.substringBefore("——")}（相互）——${zhiWhat}${zhi.chinese}来到${where}上，" +
                    "命局不回头作用${where}（第十章·二·三）：${zhiWhat}${zhi.chinese}单向作用于${other}$tail"
            }
        }
        return out
    }

    /**
     * 社会规律（第十章四节·十一 断大运高级技巧）：1「命局为自身环境，大运流年为社会环境」；2「命局中的干支来到大运流年上即为人离开家
     * 来到社会上」；3「在命局中受制的干支来到大运流年上时，被制力减轻，但是并非一点不被制的；在命局中受生的干支来到大运流年上时，
     * 被生力减轻，但是并非一点不生的……千万不能理解成家里人不管了，可以理解成远水解不了近火」；4「命局中旺的干支来到大运上可变弱，
     * 命局中弱的干支来到大运上可变旺，旺衰是由命局决定的」。运岁之干、支有为命局之干支者，记其在局中之所受（克、生、泄、受制之数、
     * 季令之地）——只列事实；5「断大运即大运对命局的作用——大运把命局中用忌神变旺变弱而应事」之吉凶不判。
     */
    private fun sheHuiNotes(
        bazi: BaziResult,
        zhiLiDu: List<YunBoZhiLiDu>,
        gan: HeavenlyStem,
        zhi: EarthlyBranch,
        ganWhat: String,
        zhiWhat: String,
        prefix: String = "",
    ): List<String> {
        val out = mutableListOf<String>()
        val tail = "——人离开家来到社会上：在局中所受之制、所得之生皆减轻，然并非全无；旺者可变弱、弱者可变旺，旺衰由命局定（社会规律 2～4）"
        val ling = lingOf(bazi)
        val kong = kongZhiOf(bazi)
        bazi.stems.indices.filter { bazi.stems[it] == gan }.forEach { i ->
            val s = bazi.stems[i]
            out += "$prefix${ganWhat}${s.chinese}即命局${PillarStemLabels[i]}${s.chinese}：局中${ganJuZhongFacts(bazi, i).joinToString("、").ifEmpty { "无克、无生" }}、" +
                "季令处${stateOf(s.element, ling).chinese}之地$tail"
        }
        bazi.branches.indices.filter { bazi.branches[it] == zhi }.forEach { j ->
            out += "$prefix${zhiWhat}${zhi.chinese}即命局${PillarBranchLabels[j]}${zhi.chinese}：局中${zhiJuZhongFacts(j, zhiLiDu, kong).joinToString("、").ifEmpty { "不受制、不得生" }}、" +
                "季令处${stateOf(zhi.element, ling).chinese}之地$tail"
        }
        return out
    }

    /**
     * 命局之干（第 [i] 柱之干）在局中所受——同柱坐支之克、生、泄（支克干者，水干坐辰丑不以克论——[zhiKeGan]）、
     * 相邻二干之克、生、泄、合（相冲之对不列于此）；社会规律之注、六亲取法之注共之。
     */
    private fun ganJuZhongFacts(bazi: BaziResult, i: Int): List<String> {
        val s = bazi.stems[i]
        val b = bazi.branches[i]
        val facts = mutableListOf<String>()
        if (zhiKeGan(b, s)) facts += "为坐下${PillarBranchLabels[i]}${b.chinese}所克"
        if (b.element.generates == s.element) facts += "得坐下${PillarBranchLabels[i]}${b.chinese}之生"
        if (s.element.generates == b.element) facts += "泄于坐下${PillarBranchLabels[i]}${b.chinese}"
        if (s.element.controls == b.element) facts += "克坐下${PillarBranchLabels[i]}${b.chinese}"
        for (j in listOf(i - 1, i + 1).filter { it in bazi.stems.indices }) {
            val o = bazi.stems[j]
            val on = PillarStemLabels[j] + o.chinese
            // 五合之对（甲己、乙庚、丙辛、丁壬、戊癸）必兼相克或相生——相合互绊别列、不为其所掩
            // （原置于 when 之末而不可达：第十一章一节·五例2 乾 甲辰 己巳 庚申 丙戌「局中甲木为父，甲弱又被己土合绊不吉」）
            if (WU_HE[s]?.first == o) facts += "与${on}相合（互绊）"
            when {
                o.element.controls == s.element -> facts += "为${on}所克"
                o.element.generates == s.element -> facts += "得${on}之生"
                s.element.generates == o.element -> facts += "泄于${on}"
                s.element.controls == o.element -> facts += "克${on}"
            }
        }
        return facts
    }

    /** 命局之支（第 [j] 柱之支）在局中所受——空亡、受制之数、得生之数（力度簿）；社会规律之注、六亲取法之注共之 */
    private fun zhiJuZhongFacts(j: Int, zhiLiDu: List<YunBoZhiLiDu>, kong: List<Int>): List<String> {
        val zd = zhiLiDu[j]
        val facts = mutableListOf<String>()
        if (j in kong) facts += "空亡（等于没有，分析旺衰时不予考虑）"
        if (zd.zhi > 0) facts += "受制${zd.zhi}次"
        if (zd.zeng > 0) facts += "得生${zd.zeng}次"
        return facts
    }

    /** 「命局中的天干地支来到这个大运流年上」——运岁之干支有与命局相同者，述其所同之位（第十章三节四）；皆不同则 null */
    private fun laiZhiText(gan: HeavenlyStem, zhi: EarthlyBranch, bazi: BaziResult): String? {
        val lg = bazi.stems.indices.filter { bazi.stems[it] == gan }.joinToString("、") { PillarStemLabels[it] + bazi.stems[it].chinese }
        val lz = bazi.branches.indices.filter { bazi.branches[it] == zhi }.joinToString("、") { PillarBranchLabels[it] + bazi.branches[it].chinese }
        if (lg.isEmpty() && lz.isEmpty()) return null
        return "干${gan.chinese}" + (if (lg.isNotEmpty()) "即命局$lg" else "不在命局") +
            "、支${zhi.chinese}" + (if (lz.isNotEmpty()) "即命局$lz" else "不在命局")
    }

    /**
     * 流年干与大运干之间之作用（运与年之间——第十章三节七「乙木生丁火」、三节二「庚申年制乙卯」、三节三「甲木财星生丁火官星」）：
     * 冲、合、克、生、泄（被生）、帮；无则 null
     */
    private fun ganDuiText(a: HeavenlyStem, b: HeavenlyStem, aName: String, bName: String, tail: String = "运与年之五合"): String? = when {
        TIAN_GAN_CHONG[a] == b -> "${aName}${a.chinese}冲${bName}${b.chinese}：${chongName(a, b)}相冲——相冲双方均减力"
        WU_HE[a]?.first == b -> "${aName}${a.chinese}合${bName}${b.chinese}（${WU_HE.getValue(a).second.name}合化${WU_HE.getValue(a).second.hua.chinese}）" +
            "——${tail}，相化有极其严格的条件，并不是所有的五合皆论化"
        a.element.controls == b.element -> "${aName}${a.chinese}克${bName}${b.chinese}·${force(a, b, "克")}"
        b.element.controls == a.element -> "${bName}${b.chinese}克${aName}${a.chinese}·${force(b, a, "克")}"
        a.element.generates == b.element -> "${aName}${a.chinese}生${bName}${b.chinese}·${force(a, b, "生")}"
        b.element.generates == a.element -> "${aName}${a.chinese}泄${bName}${b.chinese}（${bName}${b.chinese}生${aName}${a.chinese}）·${force(b, a, "生")}"
        a.element == b.element -> "${aName}${a.chinese}帮${bName}${b.chinese}（同属${a.element.chinese}）"
        else -> null
    }

    /**
     * 流年干与大运干为四冲之对（甲庚、乙辛、丙壬、丁癸）者，其克与冲并陈——与运岁之干之于命局之干同法（[suiGanNotes]）：
     * 四冲之对皆相克（庚克甲、辛克乙、壬克丙、癸克丁），师断或曰冲（三节五例 岳飞「辛金冲乙木」）、或曰克
     * （四节·（十四）又例二 某书中命例「癸水克丁火」「流年癸水克制大运丁火」）。以克者为主述之；非四冲之对则 null（其克已见 [ganDuiText]）。
     */
    private fun ganChongKeText(a: HeavenlyStem, b: HeavenlyStem, aName: String, bName: String): String? {
        if (TIAN_GAN_CHONG[a] != b) return null
        return when {
            a.element.controls == b.element -> "${aName}${a.chinese}克${bName}${b.chinese}·${force(a, b, "克")}"
            b.element.controls == a.element -> "${bName}${b.chinese}克${aName}${a.chinese}·${force(b, a, "克")}"
            else -> null
        }
    }

    /** 流年支与大运支之间之克、生、泄、帮（合、冲、刑另由 YunBoDiZhi.yunLiuZhi 列；生克依力度簿之法——YunBoDiZhi.shengKeText）；无则 null */
    private fun suiZhiDuiText(a: EarthlyBranch, b: EarthlyBranch, aName: String, bName: String): String? =
        if (a.element == b.element) "${aName}${a.chinese}帮${bName}${b.chinese}（同属${a.element.chinese}）" else YunBoDiZhi.shengKeText(a, b, aName, bName)

    /**
     * 运岁之干（运干／流年干）之于命局之干：克、生、泄（命局之干生运岁之干）、帮——第十章第二节·四「大运流年对命局中的天干地支有
     * 刑、冲、合、害、泄、生、克、帮的作用关系」；例：二节七例3「癸水官星直接克日元丙火绊戊土」、二节四例1「壬水泄庚金生乙木」、
     * 二节六例1「癸水克制年干丙火」。合、冲另列（heNote、chongNote、liuNianNotes）。
     * 四冲之对（甲庚、乙辛、丙壬、丁癸）冲、克并陈：第二章·2「庚辛金克甲乙木」与·4「甲庚相冲」并存，师断于运岁之干或曰冲
     * （例三「辛金冲乙木」）、或曰克（二节二例二「庚金偏官克甲木日元……官星为忌力大」、六亲作用论例9「庚金官星直接克日元甲木」——
     * 四冲之对皆同性，克力大）；命局之干克运岁之干者不列（命局不作用大运流年——第十章·三），唯列其冲。只列事实，不下吉凶。
     */
    private fun suiGanNotes(gan: HeavenlyStem, what: String, bazi: BaziResult, prefix: String = ""): List<String> =
        bazi.stems.indices.mapNotNull { i ->
            val t = bazi.stems[i]
            val where = PillarStemLabels[i] + t.chinese
            val act = when {
                gan.element.controls == t.element -> "${gan.chinese}克${where}·${force(gan, t, "克")}"
                TIAN_GAN_CHONG[gan] == t -> null // 四冲另列（heNote、chongNote、liuNianNotes、起运前流年干之冲）——运岁之干不克命局之干者唯列其冲
                t.element.generates == gan.element -> "${gan.chinese}泄${where}（${where}生${what}${gan.chinese}）·${force(t, gan, "生")}"
                gan.element.generates == t.element -> "${gan.chinese}生${where}·${force(gan, t, "生")}"
                gan.element == t.element -> "${gan.chinese}帮${where}（同属${gan.element.chinese}）"
                else -> null
            }
            act?.let { "$prefix${what}$it" }
        }

    /**
     * 运岁之支（运支／流年支）之于命局之支：克、生、泄（命局之支生运岁之支）、帮——第十章第二节·四；例：二节八例1 壬申大运
     * 「申金冲寅木（日元甲木之根）克卯木……其中申金也生亥水」。已见于合、冲、刑、三合、三会诸条之对（[listed]）不重出。只列事实，不下吉凶。
     */
    private fun suiZhiNotes(
        zhi: EarthlyBranch,
        what: String,
        bazi: BaziResult,
        listed: List<String>,
        prefix: String = "",
    ): List<String> = bazi.branches.indices.mapNotNull { i ->
        val b = bazi.branches[i]
        val label = PillarBranchLabels[i] + b.chinese
        if (listed.any { it.contains("命局$label") }) return@mapNotNull null
        // 生克依命局力度簿之法（辰丑不克水、泄火；未戌不生金、藏火克金——YunBoDiZhi.shengKeText）
        val act = if (zhi.element == b.element) {
            "${zhi.chinese}帮命局${label}（同属${zhi.element.chinese}）"
        } else {
            YunBoDiZhi.shengKeText(zhi, b, "", "命局" + PillarBranchLabels[i])
        }
        act?.let { "$prefix${what}$it" }
    }

    /** [what]之干（运干／流年干）与命局之干相冲之断语（旺者减力小、弱者减力大）；无则空串 */
    private fun chongNoteOf(
        gan: HeavenlyStem,
        what: String,
        bazi: BaziResult,
        byEl: Map<Element, YunBoWuXingItem>,
        extra: List<Element>,
    ): String {
        val partner = TIAN_GAN_CHONG[gan] ?: return ""
        val targets = bazi.stems.indices.filter { bazi.stems[it] == partner }
        if (targets.isEmpty()) return ""
        val where = targets.joinToString("、") { PillarStemLabels[it] + bazi.stems[it].chinese }
        return "${what}${gan.chinese}冲命局${where}：" + chongText(gan, partner, byEl, extra)
    }

    /**
     * 流年干与命局之干之相冲、相合（例三：辛未流年，辛金冲乙木；第十章三节二例 庚辰年「庚金合绊乙木」——同一年干既冲又合者并陈，
     * 冲先合后）；无则空
     */
    private fun liuNianNote(
        bazi: BaziResult,
        ln: LiuNian,
        byEl: Map<Element, YunBoWuXingItem>,
        yunEl: List<Element>,
    ): List<String> {
        val s = ln.pillar.stem
        val pre = "${ln.year}${ln.pillar.fullName}："
        val extra = yunEl + listOf(s.element, ln.pillar.branch.element)
        val chong = chongNoteOf(s, "流年干", bazi, byEl, extra).takeIf { it.isNotEmpty() }?.let { listOf(pre + it) } ?: emptyList()
        val he = WU_HE[s]?.second
        val partner = he?.let { if (it.first == s) it.second else it.first }
        val targets = if (partner == null) emptyList() else bazi.stems.indices.filter { bazi.stems[it] == partner }
        val heNote = if (he == null || targets.isEmpty()) {
            emptyList()
        } else {
            val where = targets.joinToString("、") { PillarStemLabels[it] + bazi.stems[it].chinese }
            listOf(
                "${pre}流年干${s.chinese}合命局${where}（${he.name}合化${he.hua.chinese}）" +
                    "——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化",
            )
        }
        return chong + heNote
    }

    /** 起运前之流年（出生年至首运之前一年）——流年支与命局之支之合、冲、刑、三合、三会（无运支；例十七）。 */
    private fun qiYunQianLiuNianZhi(bazi: BaziResult, daYun: DaYunInfo?, zhiLiDu: List<YunBoZhiLiDu>): List<String> {
        val first = daYun?.yuns?.firstOrNull() ?: return emptyList()
        return (bazi.birthDateTime.year until first.startYear).take(15).flatMap { y ->
            YunBoDiZhi.liuNianZhi(bazi, zhiLiDu, null, LiuNian(year = y, pillar = Pillar.fromCycleIndex(y - 4)))
        }
    }

    /**
     * 起运前之流年干与命局之干之合、冲、克、生、泄、帮——第十章第二节·七「在未行大运之前，流年与命局作用」；
     * 例3（癸未年）「癸水官星直接克日元丙火绊戊土」。只列事实，不下吉凶。
     */
    private fun qiYunQianLiuNianGan(bazi: BaziResult, daYun: DaYunInfo?, byEl: Map<Element, YunBoWuXingItem>): List<String> {
        val first = daYun?.yuns?.firstOrNull() ?: return emptyList()
        return (bazi.birthDateTime.year until first.startYear).take(15).flatMap { y ->
            val pillar = Pillar.fromCycleIndex(y - 4)
            val s = pillar.stem
            val prefix = "${y}${pillar.fullName}："
            val heEntry = WU_HE[s]
            val heTargets = if (heEntry == null) emptyList() else bazi.stems.indices.filter { bazi.stems[it] == heEntry.first }
            val heNotes = if (heEntry == null || heTargets.isEmpty()) {
                emptyList()
            } else {
                listOf(
                    "$prefix" + "流年干${s.chinese}合命局${heTargets.joinToString("、") { PillarStemLabels[it] + bazi.stems[it].chinese }}" +
                        "（${heEntry.second.name}合化${heEntry.second.hua.chinese}）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化",
                )
            }
            val chong = chongNoteOf(s, "流年干", bazi, byEl, listOf(s.element)).takeIf { it.isNotEmpty() }?.let { listOf("$prefix$it") } ?: emptyList()
            heNotes + chong + suiGanNotes(s, "流年干", bazi, prefix)
        }
    }

    // ── 流月（第十章四节·（十七）浅谈流月——只列事实，不下吉凶） ──

    /** 五虎遁：流年之干序模 5 → 寅月起干之序（丙2、戊4、庚6、壬8、甲0）——与 BaziCalculator 同法 */
    private val WU_HU_DUN = intArrayOf(2, 4, 6, 8, 0)
    private val YUE_MING = listOf("正月", "二月", "三月", "四月", "五月", "六月", "七月", "八月", "九月", "十月", "十一月", "十二月")
    private val YUE_QI_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm")

    /**
     * 流月（第十章四节·（十七）浅谈流月「断流月是八字预测中不可却少的一相技术，也是把事情详细断到月份的一个重要依据」
     * 「云博……知道流月的断法与流年有很大的相同之处」）：某流年十二节气月之干支（正月建寅——立春交节起，逐节而换；月干依流年之干
     * 五虎遁），及其干支之于命局之干支（合、冲、刑、三合、三会、克、生、泄、帮）、大运之干支、流年之干支的作用——法同流年
     * （其例：彭德怀元帅 甲寅年「时在己亥月，亥合寅，寅弱减力为水多木漂」）。
     * [nian]＝流年（引擎纪年——立春换年，干支取 nian − 4 之序）；[daYun] 为 null 或该年不在任何一步大运之内者，大运一侧不列。
     * 只列事实——何月应何事、吉凶不判；空亡填实、社会规律、力量的转换诸法讲义唯言流年，流月不列（待师示）。
     */
    fun liuYue(baziRaw: BaziResult, daYun: DaYunInfo?, nian: Int): List<YunBoLiuYue> {
        val (bazi, _) = ziShiRiJie(baziRaw)
        val byEl = wuXingItems(bazi).associateBy { it.element }
        val zhiYong = YunBoDiZhi.inChart(bazi, byEl)
        val zhiLiDu = withTongZhu(YunBoDiZhi.ledger(bazi, zhiYong), bazi)
        val nianPillar = Pillar.fromCycleIndex(nian - 4)
        val nianGan = nianPillar.stem
        val nianZhi = nianPillar.branch
        val yun = daYun?.yuns?.firstOrNull { nian in it.startYear..it.endYear }
        val yunGan = yun?.pillar?.stem
        val yunZhi = yun?.pillar?.branch
        val termsThis = SolarTerm.getYearSolarTerms(nian)
        val termsNext = SolarTerm.getYearSolarTerms(nian + 1)
        val yinStemStart = WU_HU_DUN[nianGan.ordinal % 5]
        return (0 until 12).map { m ->
            val gan = HeavenlyStem.fromIndex(floorMod(yinStemStart + m, 10))
            val zhi = EarthlyBranch.fromIndex(floorMod(2 + m, 12))
            val startT = termsThis[2 * m]
            val endT = if (m < 11) termsThis[2 * m + 2] else termsNext[0]
            val endName = if (m < 11) SolarTerm.termNames[2 * m + 2] else SolarTerm.termNames[0]
            val pre = "${YUE_MING[m]}${gan.chinese}${zhi.chinese}："
            // 流月干之于命局之干：克、生、泄、帮，并其冲、合（冲先合后——法同流年）
            val ganNotes = suiGanNotes(gan, "流月干", bazi, pre)
            val heChong = suiYueGanHeChong(
                gan, bazi, byEl, listOfNotNull(yunGan?.element, yunZhi?.element, nianGan.element, nianZhi.element, gan.element, zhi.element), pre,
            )
            // 流月支之于命局之支：合、冲、刑、三合、三会（并大运支、流年支）；已列合冲刑之对不重出生克泄帮
            val zhiNotes = (YunBoDiZhi.liuYueZhi(zhi, bazi, zhiLiDu, yunZhi, pre) +
                (if (yunZhi == nianZhi) emptyList() else YunBoDiZhi.liuYueJuNian(zhi, nianZhi, bazi, pre))).distinct()
            val zhiShengKe = suiZhiNotes(zhi, "流月支", bazi, zhiNotes.filter { it.contains("命局") }, pre)
            YunBoLiuYue(
                ming = YUE_MING[m],
                zhiMing = "${zhi.chinese}月",
                yueZhu = "${gan.chinese}${zhi.chinese}",
                qiZhi = "${SolarTerm.termNames[2 * m]} ${startT.format(YUE_QI_FORMAT)} ～ $endName ${endT.format(YUE_QI_FORMAT)}",
                heNote = heChong.firstOrNull { it.contains("合命局") } ?: "",
                chongNote = heChong.firstOrNull { it.contains("冲命局") } ?: "",
                ganNotes = ganNotes,
                zhiNotes = zhiNotes,
                zhiShengKeNotes = zhiShengKe,
                laiYueNote = laiZhiText(gan, zhi, bazi)?.let { "命局之干支来到流月上——流月$it" } ?: "",
                duiYunNotes = if (yunGan == null || yunZhi == null) emptyList() else yueDuiSui(gan, zhi, yunGan, yunZhi, "运干", "运支", bazi, pre),
                duiNianNotes = yueDuiSui(gan, zhi, nianGan, nianZhi, "流年干", "流年支", bazi, pre),
            )
        }
    }

    /** 流月干与命局之干之相冲、相合（法同流年——冲先合后）；无则空 */
    private fun suiYueGanHeChong(
        gan: HeavenlyStem,
        bazi: BaziResult,
        byEl: Map<Element, YunBoWuXingItem>,
        extra: List<Element>,
        prefix: String,
    ): List<String> {
        val chong = chongNoteOf(gan, "流月干", bazi, byEl, extra).takeIf { it.isNotEmpty() }?.let { listOf(prefix + it) } ?: emptyList()
        val he = WU_HE[gan]?.second
        val partner = he?.let { if (it.first == gan) it.second else it.first }
        val targets = if (partner == null) emptyList() else bazi.stems.indices.filter { bazi.stems[it] == partner }
        val heNote = if (he == null || targets.isEmpty()) {
            emptyList()
        } else {
            val where = targets.joinToString("、") { PillarStemLabels[it] + bazi.stems[it].chinese }
            listOf(
                "${prefix}流月干${gan.chinese}合命局${where}（${he.name}合化${he.hua.chinese}）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化",
            )
        }
        return chong + heNote
    }

    /** 流月干支与另一运岁之干支（[bGan]、[bZhi]——大运或流年，名 [bGanName]、[bZhiName]）之作用——法同流年之于大运 */
    private fun yueDuiSui(
        gan: HeavenlyStem,
        zhi: EarthlyBranch,
        bGan: HeavenlyStem,
        bZhi: EarthlyBranch,
        bGanName: String,
        bZhiName: String,
        bazi: BaziResult,
        prefix: String,
    ): List<String> {
        val zNotes = YunBoDiZhi.yueDuiZhi(zhi, bZhi, bZhiName, bazi, prefix).ifEmpty {
            suiZhiDuiText(zhi, bZhi, "流月支", bZhiName)?.let { listOf(prefix + it) } ?: emptyList()
        }
        return zNotes +
            listOfNotNull(ganDuiText(gan, bGan, "流月干", bGanName, "运岁之间之五合")?.let { prefix + it }, ganChongKeText(gan, bGan, "流月干", bGanName)?.let { prefix + it })
    }

    // ── 小结 ──

    private fun duanYu(
        yy: YunBoYinYang,
        wx: YunBoWuXing,
        gx: List<YunBoGanGuanXi>,
        ws: WangShuai,
        genJi: String,
        zhiLiDu: List<YunBoZhiLiDu>,
    ): String = buildString {
        when (ws.verdict) {
            "身弱" -> append("日主：日主弱。")
            "身旺" -> append("日主：日主旺。")
            else -> append("日主：旺衰待决（详见日主旺衰之注）。")
        }
        if (ws.riZhiJinShi) {
            append("日支：日支之力尽失（在局中受伤二次——第七章·四）。")
        } else if (ws.riZhiNote.isNotEmpty()) {
            append("日支：日支虽二次受伤，制神皆受伤不任制，仍有生身之力（第七章·七例3）。")
        }
        if (genJi.isNotEmpty()) append("根气：${genJi.substringAfter("——")}。")
        append("阴阳：阳${yy.yang}阴${yy.yin}——${yy.tai.chinese}")
        if (yy.tai != YunBoYinYangTai.PING_HENG) append("（阴阳失衡）")
        append("。五行：${wx.monthNote}，")
        val top = wx.items.filter { it.count > 0 }
            .minWithOrNull(compareByDescending<YunBoWuXingItem> { it.count }.thenBy { it.state.rank })
        append(if (top == null) "五行俱无" else "${top.element.chinese}最多（${top.count}字·${top.state.chinese}）")
        if (wx.shiHeng.isEmpty()) {
            append("；未见太过（无反生为克、反克、亢乘）")
        } else {
            append("；太过：")
            append(wx.shiHeng.joinToString("、") { "${it.type.chinese}·${it.phrase}" })
        }
        val actions = gx.flatMap { it.actions }
        val he = actions.filter { it.contains("相合") }.map { it.substringBefore("·") }
        val chong = actions.filter { it.contains("相冲") }.map { it.substringBefore("——") }
        val fanKe = actions.filter { it.contains("反克") }
        append("。天干：")
        append(
            if (he.isEmpty() && chong.isEmpty() && fanKe.isEmpty()) "相邻二干无相合、相冲、反克"
            else (he + chong + fanKe).joinToString("；"),
        )
        append("。")
        val zhiShouZhi = zhiLiDu.filter { it.zhi > 0 }
        if (zhiShouZhi.isNotEmpty()) {
            append("地支受制：")
            append(zhiShouZhi.joinToString("、") { "${it.label}${it.zhiZhi}" })
            append("。")
        }
    }

    private fun percent(part: Int, total: Int): Int = (part.toDouble() / total * 100).roundToInt()
}
