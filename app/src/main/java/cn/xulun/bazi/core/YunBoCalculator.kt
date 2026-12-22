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
import cn.xulun.bazi.model.YunBoZi
import cn.xulun.bazi.model.branchHiddenStems
import kotlin.math.roundToInt

/**
 * 云博道家八字分析引擎。讲义存档见 `.yunbo-reference.md`
 * （已落地：第一章 阴阳五行——阴阳观念四则／五行之性·相生·相克·旺相休囚死·亢乘；
 * 第二章 天干地支——十天干之性及人体脏腑之配／天干相生·相克反克·五合互绊·四冲／十二地支之阴阳五行与干土湿土·藏干；
 * 第三章 推算八字——排盘口径（子时为日的分界线）；
 * 第四章 排大运及流年、第五章 十神——十神五类之定义、生克、代表）。
 *
 * 口径总纲（第一章第一节·三）：「评判一个命局的好坏优劣，主要就是看其阴阳五行是否平衡」——
 * 本引擎只述阴阳之平衡消长、五行之旺衰与太过（反生为克／反克／亢乘）、天干之作用，
 * 格局用神、运断吉凶师未授，不作其断——大运只列阴阳消长与旺相休囚死之事实。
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
    private val GAN_TU = setOf(EarthlyBranch.WEI, EarthlyBranch.XU)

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

    /** 太过之门一：前者之数≥此倍×后者之数 */
    private fun duo(qiang: Int, ruo: Int): Boolean = ruo > 0 && qiang >= TAI_GUO_COUNT_RATIO * ruo

    /** 太过之门二：前者之季令不弱于后者（旺＞相＞休＞囚＞死） */
    private fun jiLingBuRuoYu(qiang: WangXiang, ruo: WangXiang): Boolean = qiang.ordinal <= ruo.ordinal

    /** [v] 克 [k] 之反克：被克者 v 字数≥倍率×克者 k 字数，且 v 之季令不弱于 k（旺克衰、强克弱之逆） */
    fun isFanKe(v: Element, k: Element, byEl: Map<Element, YunBoWuXingItem>): Boolean {
        val vi = byEl.getValue(v)
        val ki = byEl.getValue(k)
        return duo(vi.count, ki.count) && jiLingBuRuoYu(vi.state, ki.state)
    }

    // ── 总入口 ──

    @Suppress("UNUSED_PARAMETER") // gender：格局／大运章待师传档后启用，先与老引擎、金镖门入口签名保持一致
    fun analyze(baziRaw: BaziResult, daYun: DaYunInfo?, gender: Gender? = null): YunBoResult {
        val (bazi, paiPanNote) = ziShiRiJie(baziRaw)
        val yinYang = yinYangPart(bazi)
        val wuXing = wuXingPart(bazi)
        val byEl = wuXing.items.associateBy { it.element }
        val ganGuanXi = ganGuanXiPart(bazi, byEl)
        val yuns = daYun?.yuns?.map { yunPing(bazi, yinYang, it, byEl) } ?: emptyList()
        val wangShuaiNote = wangShuaiNoteOf(bazi)
        val tuiDuNote = tuiDuNoteOf(bazi)
        return YunBoResult(
            kouJing = "云博道家八字 · 阴阳五行平衡为纲——评判命局好坏优劣，主要看阴阳五行是否平衡；" +
                "生中有克、克中有生，太过不及皆失其衡",
            paiPanNote = paiPanNote,
            wangShuaiNote = wangShuaiNote,
            tuiDuNote = tuiDuNote,
            muKuNotes = muKuNotes(bazi),
            dayMaster = GAN_XING.getValue(bazi.dayPillar.stem),
            yinYang = yinYang,
            wuXing = wuXing,
            ganGuanXi = ganGuanXi,
            huaNotes = huaNotes(bazi),
            xunKongNote = xunKongNote(bazi),
            zhiLeiXiang = bazi.branches.mapIndexed { i, br ->
                "${PillarBranchLabels[i]}${br.chinese}：${ZHI_SHEN_TI.getValue(br)}·${ZHI_ZANG_FU.getValue(br)}"
            },
            yuns = yuns,
            duanYu = duanYu(yinYang, wuXing, ganGuanXi, wangShuaiNote, tuiDuNote),
            note = "云博道家八字讲义已授：第一章 阴阳五行（阴阳观念四则／五行之性·相生·相克·旺相休囚死·亢乘）、" +
                "第二章 天干地支（十天干之性及人体脏腑之配／天干相生·相克反克·五合互绊·四冲／十二地支之阴阳五行·干土湿土·藏干）、" +
                "第三章 推算八字（六十花甲子·年月日时之排法——子时为日的分界线）、" +
                "第四章 排大运及流年（阳年男阴年女顺排、逆排反是·三日为一年）、" +
                "第五章 十神（十神定义·十神生克·十神代表）、" +
                "第六章 辰戌丑未四墓库（甲乙木见辰戌丑未均论财·阳干生于墓月皆以弱论——余条待传）。" +
                "基线参数（师未明示量化口径，以事实案例为准打补丁）：阴阳以八字本字计、藏干不计，" +
                "阳占37.5%～62.5%为平衡、出带至25%／75%为阳盛阴衰／阴盛阳衰、越界为纯阳／纯阴；" +
                "五行以天干＋地支本气计字数；太过＝字数≥3倍且季令不弱（母太过为反生为克、被克者太过为反克），" +
                "当令一行≥5字为亢乘；天干作用以相邻二干论（隔干是否作用待师示）；" +
                "相冲孰弱以原局＋所入运岁干支之字数较、同数以季令较；干生坐支而坐支当令＝干被旺化（据例三）。" +
                "日主旺衰：已授者唯「阳干生于墓月皆以弱论」「坐支墓为通根」二则；其余所出「推读」非师授，" +
                "系据已授诸例归纳（日主于月令旺相者旺、休囚死者弱），师授通法后以通法为准。" +
                "待师传档：合化条件其余各项、地支作用之落地、格局用神、子女星、运断。" +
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

    /**
     * 日主旺衰之已授判语（第六章·2、3）——
     * - 2「阳干生于墓月皆以弱论」：阳干生本行之墓月 → 日主弱；
     * - 3「阳干的墓库不在月令时，而出现在坐支时是日元的根，对日元有帮扶作用」——「丙火、戊土、壬水见坐支墓为通根。即是丙戌，戊戌，壬辰」
     *   （甲无甲未、庚无庚丑之柱，故唯此三者）→ 出通根之注，不独定旺衰。
     * 余法待师传，不属此二例者不判。
     */
    private fun wangShuaiNoteOf(bazi: BaziResult): String {
        val dayStem = bazi.dayPillar.stem
        val monthBranch = bazi.monthPillar.branch
        if (shengYuMuYue(dayStem, monthBranch)) {
            return "阳干生于墓月皆以弱论——${dayStem.chinese}${dayStem.element.chinese}生${monthBranch.chinese}月" +
                "（${dayStem.element.chinese}之墓），月令为墓说明此干的状态为弱：日主弱"
        }
        val mu = MU_KU.getValue(dayStem.element)
        if (dayStem.yang && bazi.dayPillar.branch == mu) {
            return "阳干之墓库不在月令而出现在坐支——${dayStem.chinese}坐${mu.chinese}（${dayStem.element.chinese}之墓）为通根，" +
                "是日元的根，对日元有帮扶作用"
        }
        return ""
    }

    /**
     * 旺衰推读——**非师授**。已授诸例师断之旺弱，与「日主于月令之旺相休囚死」逐一相符：
     * 旺、相者皆旺（例六丙生巳月、例八癸生亥月、例十乙生寅月、例十四戊生巳月）；
     * 休、囚、死者皆弱（例一壬生卯月、例二丙生丑月、例三癸生巳月、例四庚生寅月、例五癸生寅月、例七癸生巳月、
     * 例九戊生申月、例十三戊生申月）；阳干墓月者弱（第六章·2，已有明文——返回 null）。
     * 旺衰通法师未授——此处只作推读，师授通法后以通法为准。从强、从旺、从弱之别不在推读之列。
     */
    fun tuiDuOf(dayStem: HeavenlyStem, monthBranch: EarthlyBranch): String? {
        if (shengYuMuYue(dayStem, monthBranch)) return null
        val state = stateOf(dayStem.element, wuJiOf(monthBranch).ling)
        return if (state == WangXiang.WANG || state == WangXiang.XIANG) "身旺" else "身弱"
    }

    private fun tuiDuNoteOf(bazi: BaziResult): String {
        val dayStem = bazi.dayPillar.stem
        val monthBranch = bazi.monthPillar.branch
        val tui = tuiDuOf(dayStem, monthBranch) ?: return ""
        val state = stateOf(dayStem.element, wuJiOf(monthBranch).ling)
        val tongGen = if (dayStem.yang && bazi.dayPillar.branch == MU_KU.getValue(dayStem.element)) "；坐支墓通根，于帮扶为益" else ""
        return "推读（旺衰通法师未授，据已授诸例归纳）：日主${dayStem.chinese}${dayStem.element.chinese}于${monthBranch.chinese}月为「${state.chinese}」——" +
            "月令旺相者例证皆旺、休囚死者皆弱 → 推读${tui}${tongGen}"
    }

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
            val chenChou = bazi.branches.withIndex().filter { it.value == EarthlyBranch.CHEN || it.value == EarthlyBranch.CHOU }
            if (chenChou.isEmpty()) return emptyList()
            val hasChen = chenChou.any { it.value == EarthlyBranch.CHEN }
            return listOf(
                "${names(chenChou)}——辰丑土在命局中不帮扶戊己土：启水作用时论财、启土作用时论比劫（视命局而定——判法待师示）" +
                    (if (hasChen) "；辰又即论土又论水" else "") + "；在大运流年上有时亦会帮助戊己土",
            )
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

    private fun wuXingPart(bazi: BaziResult): YunBoWuXing {
        val monthBranch = bazi.monthPillar.branch
        val wuJi = wuJiOf(monthBranch)
        val ling = wuJi.ling
        val lingNote = "${ling.chinese}旺（当令者旺），${ling.generates.chinese}相（${ling.chinese}所生者），" +
            Element.entries.first { it.generates == ling }.chinese + "休（生${ling.chinese}者），" +
            Element.entries.first { it.controls == ling }.chinese + "囚（克${ling.chinese}者），" +
            "${ling.controls.chinese}死（${ling.chinese}所克者）"
        val items = Element.entries.map { wuXingItem(bazi, it, ling) }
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
        items.filter { it.state == WangXiang.WANG && it.count >= KANG_CHENG_MIN_COUNT }.forEach { x ->
            val ctrlEl = Element.entries.first { it.controls == x.element }
            val ctrl = byEl.getValue(ctrlEl)
            val youZhi = ctrl.count > 0
            val phrase = when {
                x.element == Element.METAL && youZhi -> "金旺得火，方成器皿"
                x.element == Element.METAL -> "金旺无火·亢极易折"
                youZhi -> "${x.element.chinese}旺得${ctrlEl.chinese}"
                else -> "${x.element.chinese}旺无${ctrlEl.chinese}·亢极易折"
            }
            out += YunBoShiHeng(
                type = YunBoShiHengType.KANG_CHENG,
                phrase = phrase,
                detail = "${x.element.chinese}当令而${x.count}字——亢极太过往往易折；" +
                    if (youZhi) "局中有${ctrlEl.chinese}（${ctrl.count}字）制之，亢而有制" else "局中无${ctrlEl.chinese}，亢极无制、太过易折",
            )
        }

        return YunBoWuXing(
            wuJi = wuJi,
            monthNote = "月令${monthBranch.chinese}·${wuJi.chinese}（${ling.chinese}旺）",
            lingNote = lingNote,
            items = items,
            tuNote = bazi.branches.filter { it.element == Element.EARTH }
                .takeIf { it.isNotEmpty() }
                ?.joinToString("、") { "${it.chinese}（${if (it in GAN_TU) "干土" else "湿土"}）" }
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
     * 相冲双方孰弱（基线）：以各所属五行在「原局＋所入之运岁干支」之字数较，字数同则以原局月令之季令较；
     * 均等则无孰弱。例三：辛未年冲月干乙——木1字、金得运干庚与流年干辛为2字，乙木弱而减力大。
     */
    private fun chongRuoZhe(x: Element, y: Element, byEl: Map<Element, YunBoWuXingItem>, extra: List<Element>): Element? {
        val cx = byEl.getValue(x).count + extra.count { it == x }
        val cy = byEl.getValue(y).count + extra.count { it == y }
        return when {
            cx != cy -> if (cx < cy) x else y
            byEl.getValue(x).state.ordinal != byEl.getValue(y).state.ordinal ->
                if (byEl.getValue(x).state.ordinal > byEl.getValue(y).state.ordinal) x else y
            else -> null
        }
    }

    /**
     * 干支同柱之旺化（据例三「乙木在局中被巳火旺化」）：干生其坐支，而坐支之五行当令——干被旺化。
     */
    private fun huaNotes(bazi: BaziResult): List<String> {
        val ling = wuJiOf(bazi.monthPillar.branch).ling
        return bazi.pillars.mapIndexedNotNull { i, p ->
            if (p.stem.element.generates == p.branch.element && p.branch.element == ling) {
                "${PillarStemLabels[i]}${p.stem.chinese}坐${PillarBranchLabels[i]}${p.branch.chinese}——" +
                    "${p.stem.chinese}${p.stem.element.chinese}生${p.branch.chinese}${p.branch.element.chinese}，" +
                    "${p.branch.chinese}${p.branch.element.chinese}当令旺，${p.stem.chinese}${p.stem.element.chinese}被${p.branch.chinese}${p.branch.element.chinese}旺化"
            } else {
                null
            }
        }
    }

    /** 日柱旬空：日柱所在旬（甲子／甲戌／甲申／甲午／甲辰／甲寅旬）之空亡二支 */
    private fun xunKongNote(bazi: BaziResult): String {
        val day = bazi.dayPillar
        val xunShou = Pillar.fromCycleIndex(day.cycleIndex / 10 * 10)
        val kong = (10..11).joinToString("") { EarthlyBranch.fromIndex(xunShou.branch.ordinal + it).chinese }
        return "日柱${day.fullName}属${xunShou.fullName}旬——旬空${kong}"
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

    // ── 大运（只列事实：运柱阴阳消长、运支之季与日主旺相休囚死、运岁之干与命局之合冲——师未授运断，不下吉凶） ──

    private fun yunPing(bazi: BaziResult, base: YunBoYinYang, yun: DaYun, byEl: Map<Element, YunBoWuXingItem>): YunBoYun {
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
            liuNianNotes = yun.liuNian.mapNotNull { liuNianNote(bazi, it, byEl, yunEl) },
        )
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

    /** 流年干与命局之干之相冲、相合（例三：辛未流年，辛金冲乙木）；无则 null */
    private fun liuNianNote(
        bazi: BaziResult,
        ln: LiuNian,
        byEl: Map<Element, YunBoWuXingItem>,
        yunEl: List<Element>,
    ): String? {
        val s = ln.pillar.stem
        val extra = yunEl + listOf(s.element, ln.pillar.branch.element)
        chongNoteOf(s, "流年干", bazi, byEl, extra).takeIf { it.isNotEmpty() }?.let { return "${ln.year}${ln.pillar.fullName}：$it" }
        val he = WU_HE[s]?.second ?: return null
        val partner = if (he.first == s) he.second else he.first
        val targets = bazi.stems.indices.filter { bazi.stems[it] == partner }
        if (targets.isEmpty()) return null
        val where = targets.joinToString("、") { PillarStemLabels[it] + bazi.stems[it].chinese }
        return "${ln.year}${ln.pillar.fullName}：流年干${s.chinese}合命局${where}（${he.name}合化${he.hua.chinese}）" +
            "——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"
    }

    // ── 小结 ──

    private fun duanYu(yy: YunBoYinYang, wx: YunBoWuXing, gx: List<YunBoGanGuanXi>, wangShuai: String, tuiDu: String): String = buildString {
        if (wangShuai.startsWith("阳干生于墓月")) {
            append("日主：日主弱（阳干生于墓月）。")
        } else {
            append("日主：")
            if (wangShuai.isNotEmpty()) append("坐支墓通根，对日元有帮扶作用；")
            if (tuiDu.isNotEmpty()) append("推读${tuiDu.substringAfterLast("→ 推读")}。")
        }
        append("阴阳：阳${yy.yang}阴${yy.yin}——${yy.tai.chinese}")
        if (yy.tai != YunBoYinYangTai.PING_HENG) append("（阴阳失衡）")
        append("。五行：${wx.monthNote}，")
        val top = wx.items.filter { it.count > 0 }
            .minWithOrNull(compareByDescending<YunBoWuXingItem> { it.count }.thenBy { it.state.ordinal })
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
    }

    private fun percent(part: Int, total: Int): Int = (part.toDouble() / total * 100).roundToInt()
}
