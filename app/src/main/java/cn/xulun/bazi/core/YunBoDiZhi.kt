package cn.xulun.bazi.core

import cn.xulun.bazi.model.BaziResult
import cn.xulun.bazi.model.EarthlyBranch
import cn.xulun.bazi.model.Element
import cn.xulun.bazi.model.LiuNian
import cn.xulun.bazi.model.PillarBranchLabels
import cn.xulun.bazi.model.WangXiang
import cn.xulun.bazi.model.YunBoWuXingItem
import cn.xulun.bazi.model.YunBoZhiLiDu
import cn.xulun.bazi.model.YunBoZhiYong
import cn.xulun.bazi.model.YunBoZhiYongType

/**
 * 云博 · 地支作用（第二章·地支作用 1～9）——干支力度簿。讲义存档见 `.yunbo-reference.md`「第二章 · 地支作用」。
 *
 * 已落地：
 * - 1 相生（**生金者唯湿土辰丑**——干土未戌不生金）；2 相克与反克（**克水者唯干土未戌**——湿土辰丑不克水）；
 *   同性力大、异性力小，反克依然；
 * - 3 六合合绊六条（命局相邻二支不以化论——合而不化为合绊）；
 * - 4 三合局（命局内三支齐备者**不论三合绊**——例七；运岁凑齐者以绊论，命局之支被绊，亦有不被绊之时）；
 * - 5 生地／墓地半合八条（巳酉、子辰、卯未不论何况皆互制）；
 * - 6 三会（命局内不成立；运岁凑齐有时以互绊论；三会之力大于三合）；
 * - 7 六冲（讲义列五组；辰戌冲据第六章·5 例补）；受冲两方均减力，临月令旺者减力小、弱者减力大；运岁冲命局，命局之支受伤；
 *   第十章·二：相合、相冲、相刑皆为双方均受伤，旺者受伤力轻、弱者受伤力重——相合、相刑之条注其孰旺孰弱；
 * - 8 相刑（寅巳——命局中相见论生、运岁作用时巳火旺论生弱论刑；子卯——命局中论生、运岁可论刑；丑戌互刑；辰未刑；
 *   未戌有时刑有时帮扶——条件待授，只注不计）；
 * - 9 相害（「意义不是很大，但有时必须以害论」——只注不计）。
 * 另：辰丑泄火（第六章·5「辰丑土之中藏水不克水，泄火」；例七「丑土晦巳火」；例十六「午火被月令辰土重伤」）。
 *
 * 【基线】（师未明示，保守取之，待案例校准）：
 * - 原局之地支作用**以相邻二支论**（年–月、月–日、日–时；六合章亦言「命局中的相临二支」）——师断凡言受制次数者，唯相邻论与之
 *   逐一吻合：例十三「午火受伤一次」（辰泄午）、第七章例一「未土一次受伤」（寅克未）、例二「巳火三次受制」（丑泄、子克、月干癸克）、
 *   例三「酉金两次受制」（戌克、未克）、例二十一酉金为戌所克、为卯所冲；隔位不计；
 * - 一对支有多种关系时，取其先者：六合／半合＞冲＞刑＞泄火＞生克；害另注不计增减；
 * - 生者泄（减力，别计不列于「受制」）、受生者得生（增力）；
 * - 运岁作用之「很弱」＝该命局支在原局力度簿已受制；
 * - 运岁作用之「巳火旺」＝火于原局月令为旺，否则论刑（例四丁巳运「巳火刑寅木」）。
 */
internal object YunBoDiZhi {

    private val CHOU = EarthlyBranch.CHOU
    private val CHEN = EarthlyBranch.CHEN
    private val WU = EarthlyBranch.WU
    private val WEI = EarthlyBranch.WEI
    private val XU = EarthlyBranch.XU
    private val HAI = EarthlyBranch.HAI

    private const val LIU_HE = "六合"
    private const val SHENG_DI = "生地半合"
    private const val MU_DI = "墓地半合"

    private fun key(a: EarthlyBranch, b: EarthlyBranch): String =
        if (a.ordinal <= b.ordinal) a.chinese + b.chinese else b.chinese + a.chinese

    private fun isYang(b: EarthlyBranch): Boolean = b.ordinal % 2 == 0

    private fun force(a: EarthlyBranch, b: EarthlyBranch, shengKe: String): String =
        if (isYang(a) == isYang(b)) "力大（同性相${shengKe}力大）" else "力小（异性相${shengKe}力小）"

    /**
     * 合之一条。[a][b]＝讲义之合名次序；[kind]＝六合／生地半合／墓地半合；[hua]＝合化之神；
     * [both]＝两方均减力（互制）；否则 [zeng] 增力、[jian] 减力；[weak]＝运岁作用时「很弱则亦减力」之支，[reason]＝其所以然。
     */
    private class HeRule(
        val a: EarthlyBranch,
        val b: EarthlyBranch,
        val kind: String,
        val hua: Element,
        val both: Boolean,
        val zeng: EarthlyBranch?,
        val jian: EarthlyBranch?,
        val weak: EarthlyBranch?,
        val reason: String?,
    ) {
        val name: String get() = a.chinese + b.chinese
    }

    /** 六合六条＋半合八条 */
    private val HE: Map<String, HeRule> = listOf(
        // 3、地支六合——合绊六条
        HeRule(EarthlyBranch.ZI, CHOU, LIU_HE, Element.EARTH, both = true, zeng = null, jian = null, weak = null, reason = null),
        HeRule(EarthlyBranch.YIN, HAI, LIU_HE, Element.WOOD, both = false, zeng = EarthlyBranch.YIN, jian = HAI, weak = EarthlyBranch.YIN, reason = "水多木漂"),
        HeRule(EarthlyBranch.MAO, XU, LIU_HE, Element.FIRE, both = true, zeng = null, jian = null, weak = null, reason = null),
        HeRule(CHEN, EarthlyBranch.YOU, LIU_HE, Element.METAL, both = false, zeng = EarthlyBranch.YOU, jian = CHEN, weak = EarthlyBranch.YOU, reason = "土多金埋"),
        HeRule(EarthlyBranch.SI, EarthlyBranch.SHEN, LIU_HE, Element.WATER, both = true, zeng = null, jian = null, weak = null, reason = null),
        HeRule(WU, WEI, LIU_HE, Element.EARTH, both = false, zeng = WEI, jian = WU, weak = WEI, reason = "火多土焦"),
        // 5、生地半合
        HeRule(EarthlyBranch.SHEN, EarthlyBranch.ZI, SHENG_DI, Element.WATER, both = false, zeng = EarthlyBranch.ZI, jian = EarthlyBranch.SHEN, weak = EarthlyBranch.ZI, reason = "金多水浊"),
        HeRule(EarthlyBranch.YIN, WU, SHENG_DI, Element.FIRE, both = false, zeng = WU, jian = EarthlyBranch.YIN, weak = WU, reason = "木多火塞"),
        HeRule(EarthlyBranch.SI, EarthlyBranch.YOU, SHENG_DI, Element.METAL, both = true, zeng = null, jian = null, weak = null, reason = null),
        HeRule(HAI, EarthlyBranch.MAO, SHENG_DI, Element.WOOD, both = false, zeng = EarthlyBranch.MAO, jian = HAI, weak = EarthlyBranch.MAO, reason = "水多木漂"),
        // 5、墓地半合
        HeRule(EarthlyBranch.ZI, CHEN, MU_DI, Element.WATER, both = true, zeng = null, jian = null, weak = null, reason = null),
        HeRule(WU, XU, MU_DI, Element.FIRE, both = false, zeng = XU, jian = WU, weak = XU, reason = "火多土焦"),
        HeRule(EarthlyBranch.YOU, CHOU, MU_DI, Element.METAL, both = false, zeng = EarthlyBranch.YOU, jian = CHOU, weak = EarthlyBranch.YOU, reason = "土多金埋"),
        HeRule(EarthlyBranch.MAO, WEI, MU_DI, Element.WOOD, both = true, zeng = null, jian = null, weak = null, reason = null),
    ).associateBy { key(it.a, it.b) }

    /** 7、相冲——讲义列五组（按讲义之序为名）；辰戌一组相冲节未列，而第六章·5 例明言「戌土冲时支辰土」，今补 */
    private val CHONG: Map<String, String> = listOf(
        EarthlyBranch.ZI to WU, CHOU to WEI, EarthlyBranch.YIN to EarthlyBranch.SHEN,
        EarthlyBranch.MAO to EarthlyBranch.YOU, EarthlyBranch.SI to HAI, CHEN to XU,
    ).associate { (x, y) -> key(x, y) to (x.chinese + y.chinese) }

    /** 9、相害六组（按讲义之序为名） */
    private val HAI_K: Map<String, String> = listOf(
        EarthlyBranch.ZI to WEI, CHOU to WU, EarthlyBranch.YIN to EarthlyBranch.SI,
        EarthlyBranch.MAO to CHEN, EarthlyBranch.YOU to XU, EarthlyBranch.SHEN to HAI,
    ).associate { (x, y) -> key(x, y) to (x.chinese + y.chinese) }

    private val K_CHOU_XU = key(CHOU, XU)
    private val K_CHEN_WEI = key(CHEN, WEI)
    private val K_WEI_XU = key(WEI, XU)
    private val K_YIN_SI = key(EarthlyBranch.YIN, EarthlyBranch.SI)
    private val K_ZI_MAO = key(EarthlyBranch.ZI, EarthlyBranch.MAO)

    /** 4、三合局（支集，化神，方位——三合无方位） */
    private val SAN_HE: List<Triple<Set<EarthlyBranch>, Element, String>> = listOf(
        Triple(setOf(EarthlyBranch.SHEN, EarthlyBranch.ZI, CHEN), Element.WATER, ""),
        Triple(setOf(EarthlyBranch.YIN, WU, XU), Element.FIRE, ""),
        Triple(setOf(EarthlyBranch.SI, EarthlyBranch.YOU, CHOU), Element.METAL, ""),
        Triple(setOf(HAI, EarthlyBranch.MAO, WEI), Element.WOOD, ""),
    )

    /** 6、三会局（支集，化神，方位——「寅卯辰三会东方木」） */
    private val SAN_HUI: List<Triple<Set<EarthlyBranch>, Element, String>> = listOf(
        Triple(setOf(EarthlyBranch.YIN, EarthlyBranch.MAO, CHEN), Element.WOOD, "东方"),
        Triple(setOf(HAI, EarthlyBranch.ZI, CHOU), Element.WATER, "北方"),
        Triple(setOf(EarthlyBranch.SHEN, EarthlyBranch.YOU, XU), Element.METAL, "西方"),
        Triple(setOf(EarthlyBranch.SI, WU, WEI), Element.FIRE, "南方"),
    )

    /** [a] 生 [b]？——生金者唯湿土辰丑（干土未戌不生金） */
    fun sheng(a: EarthlyBranch, b: EarthlyBranch): Boolean {
        if (a.element.generates != b.element) return false
        return !(a.element == Element.EARTH && b.element == Element.METAL && (a == WEI || a == XU))
    }

    /** [a] 克 [b]？——克水者唯干土未戌（湿土辰丑不克水） */
    fun ke(a: EarthlyBranch, b: EarthlyBranch): Boolean {
        if (a.element.controls != b.element) return false
        return !(a.element == Element.EARTH && b.element == Element.WATER && (a == CHEN || a == CHOU))
    }

    /**
     * 二支之生、克、泄、晦（不含合、冲、刑、比和）——依命局力度簿之法：第六章·5「辰丑土之中藏水，不克水、泄火」，
     * 第六章·7「未戌为干土，不生金而其中藏火克金」。以作用者 [a]（运支／流年支）与其所对 [b]（命局之支／运支）述之；
     * 不相干者 null。用于运岁之支对命局之支、流年支对运支（第十章·四「大运流年对命局中的天干地支有刑、冲、合、害、泄、生、克、帮的作用关系」；
     * 三节七后之例 阎锡山「己未……运皆是火旺制官杀之运」——未土藏火克金）。
     */
    fun shengKeText(a: EarthlyBranch, b: EarthlyBranch, aName: String, bName: String): String? {
        if (a.element == b.element) return null
        fun ganTu(b: EarthlyBranch) = b == WEI || b == XU
        fun shiTu(b: EarthlyBranch) = b == CHEN || b == CHOU
        val hui = "——辰丑土之中藏水，不克水、泄火（晦火）"
        val cangHuo = "——未戌土之中藏火，克金"
        val buSheng = "——未戌为干土，不生金"
        val A = "${aName}${a.chinese}"
        val B = "${bName}${b.chinese}"
        // 条目皆以作用者（运岁之支）起首；其所对者反作用时曰「被……所克」「不被……所生」「泄于」
        return when {
            shiTu(a) && b.element == Element.FIRE -> "${A}泄${B}$hui"
            shiTu(b) && a.element == Element.FIRE -> "${A}泄于${B}$hui"
            ganTu(a) && b.element == Element.METAL -> "${A}克${B}$cangHuo"
            ganTu(b) && a.element == Element.METAL -> "${A}被${B}所克$cangHuo"
            sheng(a, b) -> "${A}生${B}·${a.element.chinese}生${b.element.chinese}"
            sheng(b, a) -> "${A}泄${B}（${B}生${A}）"
            a.element.generates == b.element -> "${A}不生${B}$buSheng"
            b.element.generates == a.element -> "${A}不被${B}所生$buSheng"
            ke(a, b) -> "${A}克${B}·${a.element.chinese}克${b.element.chinese}"
            ke(b, a) -> "${A}被${B}所克·${b.element.chinese}克${a.element.chinese}"
            else -> null
        }
    }

    // ── 原局 ──

    /** 原局相邻二支之作用（年–月、月–日、日–时）。 */
    fun inChart(bazi: BaziResult, byEl: Map<Element, YunBoWuXingItem>): List<YunBoZhiYong> {
        val br = bazi.branches
        val ling = YunBoCalculator.lingOf(bazi)
        val kong = YunBoCalculator.xunKongOf(bazi).toSet()
        return (0..2).flatMap { i -> pairYong(br[i], i, br[i + 1], i + 1, byEl, ling, kong) }
    }

    /**
     * 空亡之支不作用于人（第十章四节·一（一）空亡填实法则 2、3：月支空「等于没有，日元的旺衰以年支来确定，但在分析时必须与其他一样，
     * 看成弱即可」；时支空「空亡在分析旺衰时不予考虑，但在分析时必须与其他一样，看成弱即可」）——局中落旬空之月支、时支，
     * 其加于对方之效（受克、受冲、互刑、合绊减力、被泄火，并得生、增力）皆不计；对方加之于空亡之支者如常。
     * 所以然：五例1「巳火在出世时是空的，只是在出世的这个旬中空。出旬不空。巳生丑土助其身」、蒋介石例「局中戌土空为吉，
     * 戌土填实时泄巳火印星不吉」；师断凡言受伤之数而有空亡之支在其间者，亦唯此论与之吻合——三例1「坐下辰土一次受伤」
     * （辰酉合绊之月支酉空亡，唯计时支寅木克辰）、例二十「日支未土一次受伤」（时支寅空亡，唯计丑未冲）、二节五例1
     * 「时支子水空亡……丙火在局中无制」。逢流年刑、冲、合则填实（同节 5，见 YunBoCalculator.tianShiNotes）。
     * 年支虽在旬空亦不论空（同节 1「年支为太岁……太岁不能空，不以空亡而论」）。
     */
    private fun pairYong(
        a: EarthlyBranch,
        ia: Int,
        b: EarthlyBranch,
        ib: Int,
        byEl: Map<Element, YunBoWuXingItem>,
        ling: Element,
        kong: Set<EarthlyBranch>,
    ): List<YunBoZhiYong> {
        val raw = pairYongRaw(a, ia, b, ib, byEl, ling)
        // 第十章·四·一（一）1「空亡在年支出现不为空，年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论」——
        // 年支（位序 0）不论空，唯月支、时支之落旬空者论空
        val ka = ia != 0 && a in kong
        val kb = ib != 0 && b in kong
        val la = PillarBranchLabels[ia] + a.chinese
        val lb = PillarBranchLabels[ib] + b.chinese
        // 第十章·二「干支之间的相合，相冲，相刑为双方均受伤，旺者受伤力轻，弱者受伤力重」——
        // 相合（六合、半合）、相刑之条注其孰旺孰弱（相冲之条已具「临月令旺者减力小、弱者减力大」）；增减力之效不改，只注
        val ruo = weaker(a, b, ling, byEl)
        val annotated = raw.map { z ->
            val heOrXing = z.type == YunBoZhiYongType.LIU_HE || z.type == YunBoZhiYongType.BAN_HE || z.type == YunBoZhiYongType.XING
            if (ruo == null || z.effects.isEmpty() || !heOrXing) {
                z
            } else {
                val lw = if (ruo == a) lb else la
                val lr = if (ruo == a) la else lb
                val kind = if (z.type == YunBoZhiYongType.XING) "相刑" else "相合"
                z.copy(text = "${z.text}〔第十章·二：${kind}为双方均受伤，${lw}旺受伤力轻、${lr}弱受伤力重〕")
            }
        }
        fun kongSide(l: String) = (l == la && ka) || (l == lb && kb)
        if (!ka && !kb) return annotated
        // 空亡之支空则不作用于人：凡落在对方之效（受制、得生、增力）皆去之，空亡之支自身之效如常
        val tiao = if ((ka && ia == 1) || (kb && ib == 1)) "2" else "3"
        return annotated.map { z ->
            val kept = z.effects.filter { e -> kongSide(e.substringBefore(" ")) }
            if (kept.size == z.effects.size) {
                z
            } else {
                val kongZhe = if (ka && kb) "$la、$lb" else if (ka) la else lb
                val dropped = z.effects.filter { it !in kept }.joinToString("、") { it.replace(" ", "") }
                z.copy(
                    text = "${z.text}——然${kongZhe}空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）$tiao），空则不作用于人，不计${dropped}",
                    effects = kept,
                )
            }
        }
    }

    // ── 空亡填实（第十章四节·一（一）5「大运支，命局中月支，时支空亡时逢流年刑、冲、合后应与正常的作用关系论」） ──

    /**
     * 流年支 [s] 与空亡之支 [c] 所以为填实的关系：合（六合、半合）、冲、刑，或流年支即其支；不填实则 null。
     * 返回（合／冲／刑／即，其名）。流年支即空亡之支者亦是填实——蒋介石例「1922 年壬戌。戌土填实」；合——三节四例「乙酉年，酉绊丑丑填实」；
     * 刑——空亡填实法则例1 绥凌牟某「丁丑流年……戌土为官为盗，此年被盗破财」。
     * 寅巳依运岁作用之例（巳火旺论生、弱论刑）、子卯「运岁相作用时可论刑」、未戌「有时论刑、有时论帮扶」两存之。
     */
    fun tianShiRel(s: EarthlyBranch, c: EarthlyBranch, ling: Element): Pair<String, String>? {
        if (s == c) return "即" to ""
        val k = key(s, c)
        HE[k]?.let { r -> return "合" to "${r.name}合绊（${r.kind}）" }
        CHONG[k]?.let { name -> return "冲" to "${name}相冲" }
        return when (k) {
            K_CHOU_XU -> "刑" to "丑戌互刑"
            K_CHEN_WEI -> "刑" to "辰未相刑"
            K_WEI_XU -> "刑" to "未戌（有时论刑、有时论帮扶）"
            K_YIN_SI -> if (YunBoCalculator.stateOf(Element.FIRE, ling) == WangXiang.WANG) null else "刑" to "寅巳（巳火弱，论刑）"
            K_ZI_MAO -> "刑" to "子卯（运岁相作用可论刑）"
            else -> null
        }
    }

    /**
     * 流年支 [s] 与空亡之支 [c] 并另一支（运支 [yunZhi]，或命局之他支）凑成三合、三会者——亦「合」；无则 null
     * （流年支即其支者不属此，见 [tianShiRel]）
     */
    fun tianShiJu(s: EarthlyBranch, c: EarthlyBranch, bazi: BaziResult, yunZhi: EarthlyBranch?): String? {
        if (s == c) return null
        val jus = SAN_HE.map { it to "三合" } + SAN_HUI.map { it to "三会" }
        return jus.firstNotNullOfOrNull { p ->
            val trio = p.first.first
            val hua = p.first.second
            val dir = p.first.third
            val name = p.second
            if (s !in trio || c !in trio) return@firstNotNullOfOrNull null
            val t = (trio - s - c).first()
            if ((yunZhi != null && yunZhi == t) || bazi.branches.any { it == t }) "$name${dir}${hua.chinese}局" else null
        }
    }

    private fun pairYongRaw(
        a: EarthlyBranch,
        ia: Int,
        b: EarthlyBranch,
        ib: Int,
        byEl: Map<Element, YunBoWuXingItem>,
        ling: Element,
    ): List<YunBoZhiYong> {
        val la = PillarBranchLabels[ia] + a.chinese
        val lb = PillarBranchLabels[ib] + b.chinese
        val pair = "$la—$lb"
        val k = key(a, b)
        val out = mutableListOf<YunBoZhiYong>()
        fun lab(x: EarthlyBranch) = if (x == a) la else lb
        fun add(type: YunBoZhiYongType, text: String, effects: List<String>) {
            out += YunBoZhiYong(type, pair, text, effects)
        }

        // 一、六合／半合——合而不化，合绊（增减依讲义之序：合名之前者先言）
        HE[k]?.let { r ->
            val hua = "${r.name}合绊（${r.kind}·合化${r.hua.chinese}）"
            val type = if (r.kind == LIU_HE) YunBoZhiYongType.LIU_HE else YunBoZhiYongType.BAN_HE
            if (r.both) {
                add(type, "$hua——两方均减力", listOf("$la 减力", "$lb 减力"))
            } else {
                val fa = if (a == r.zeng) "增力" else "减力"
                val fb = if (b == r.zeng) "增力" else "减力"
                add(type, "$hua——$la$fa、$lb$fb", listOf("$la $fa", "$lb $fb"))
            }
            return out
        }

        // 二、六冲
        CHONG[k]?.let { name ->
            val weak = weaker(a, b, ling, byEl)
            val head = "${name}相冲——受冲两方均减力，临月令旺者减力小、弱者减力大"
            if (weak == null) {
                add(YunBoZhiYongType.CHONG, "$head（二者之力均）", listOf("$la 减力", "$lb 减力"))
            } else {
                val strong = if (weak == a) b else a
                add(
                    YunBoZhiYongType.CHONG,
                    "$head（${lab(weak)}弱，受伤）",
                    listOf("${lab(weak)} 受伤（减力大）", "${lab(strong)} 减力（临月令旺，减力小）"),
                )
            }
            return out
        }

        // 三、相刑
        when (k) {
            K_CHOU_XU -> {
                add(YunBoZhiYongType.XING, "丑戌互刑——两方均受伤", listOf("$la 受伤（互刑）", "$lb 受伤（互刑）"))
                return out
            }
            K_CHEN_WEI -> {
                add(YunBoZhiYongType.XING, "辰未相刑——两方受伤", listOf("$la 受伤（相刑）", "$lb 受伤（相刑）"))
                return out
            }
            K_WEI_XU -> {
                add(YunBoZhiYongType.XING, "未戌——有时论刑、有时论帮扶（条件待授，不计增减）", emptyList())
                return out
            }
            K_YIN_SI -> {
                // 寅巳在命局中相见论生（例六「局中巳火旺逢寅木生更旺」）
                val yin = if (a == EarthlyBranch.YIN) a else b
                val si = if (yin == a) b else a
                add(
                    YunBoZhiYongType.SHENG,
                    "寅木生巳火——寅巳在命局中相见论生，不论刑·${force(yin, si, "生")}",
                    listOf("${lab(yin)} 泄（减力）", "${lab(si)} 得生"),
                )
                return out
            }
            K_ZI_MAO -> {
                val zi = if (a == EarthlyBranch.ZI) a else b
                val mao = if (zi == a) b else a
                add(
                    YunBoZhiYongType.SHENG,
                    "子水生卯木——子卯在命局中论生，不论刑·${force(zi, mao, "生")}",
                    listOf("${lab(zi)} 泄（减力）", "${lab(mao)} 得生"),
                )
                return out
            }
        }

        // 四、辰丑泄火（晦火）——第六章·5「辰丑土之中藏水不克水，泄火」；例七「丑土晦巳火」；例十六「午火被月令辰土重伤」
        listOf(a to b, b to a).firstOrNull { (tu, huo) -> (tu == CHEN || tu == CHOU) && huo.element == Element.FIRE }?.let { (tu, huo) ->
            add(
                YunBoZhiYongType.HUI_HUO,
                "${lab(tu)}泄${lab(huo)}——辰丑土之中藏水，不克水、泄火（晦火），${huo.chinese}${huo.element.chinese}减力",
                listOf("${lab(huo)} 减力（被泄晦）"),
            )
            return out
        }

        // 五、相生／相克（含反克）——生者泄（减力）、受生者得生（增力）：例十六「辰土……被申金、庚金制」即土生金之泄
        when {
            sheng(a, b) -> add(
                YunBoZhiYongType.SHENG,
                "$la${a.element.chinese}生$lb${b.element.chinese}·${force(a, b, "生")}",
                listOf("$la 泄（减力）", "$lb 得生"),
            )
            sheng(b, a) -> add(
                YunBoZhiYongType.SHENG,
                "$lb${b.element.chinese}生$la${a.element.chinese}·${force(b, a, "生")}",
                listOf("$lb 泄（减力）", "$la 得生"),
            )
            // 第六章·7「未戌土之中藏火克金」
            cangHuoKeJin(a, b) -> out += keYong(a, la, b, lb, byEl, "——未戌土之中藏火，克金")
            cangHuoKeJin(b, a) -> out += keYong(b, lb, a, la, byEl, "——未戌土之中藏火，克金")
            ke(a, b) -> out += keYong(a, la, b, lb, byEl, "")
            ke(b, a) -> out += keYong(b, lb, a, la, byEl, "")
        }

        // 六、相害——只注不计
        HAI_K[k]?.let { name ->
            add(YunBoZhiYongType.HAI, "${name}相害——地支相害意义不是很大，但有时必须以害论（何时待授）", emptyList())
        }
        return out
    }

    /** 相克之一条：[k] 克 [v]；被克者旺（字数三倍且季令不弱）则反克——反克依然。[note]＝所以然之附注。 */
    private fun keYong(
        k: EarthlyBranch,
        lk: String,
        v: EarthlyBranch,
        lv: String,
        byEl: Map<Element, YunBoWuXingItem>,
        note: String,
    ): YunBoZhiYong {
        val f = force(k, v, "克")
        return if (YunBoCalculator.zhiFanKe(v.element, k.element, byEl)) {
            YunBoZhiYong(
                YunBoZhiYongType.FAN_KE,
                "$lk—$lv",
                "$lk${k.element.chinese}克$lv${v.element.chinese}·$f，${v.element.chinese}旺反克${k.chinese}——反克依然",
                listOf("$lk 受伤（反克）"),
            )
        } else {
            YunBoZhiYong(
                YunBoZhiYongType.KE,
                "$lk—$lv",
                "$lk${k.element.chinese}克$lv${v.element.chinese}·$f$note",
                listOf("$lv 受克（减力）"),
            )
        }
    }

    /** [a]（未戌）之中藏火克 [b]（金）？——第六章·7「未戌土之中藏火克金制水」 */
    fun cangHuoKeJin(a: EarthlyBranch, b: EarthlyBranch): Boolean =
        (a == WEI || a == XU) && b.element == Element.METAL

    /** 相冲二者孰弱：先以月令之季令较（旺＞相＞囚＞休＞死——第七章·八之序），同则以字数较；均等则无孰弱。 */
    private fun weaker(a: EarthlyBranch, b: EarthlyBranch, ling: Element, byEl: Map<Element, YunBoWuXingItem>): EarthlyBranch? {
        val sa = YunBoCalculator.stateOf(a.element, ling).rank
        val sb = YunBoCalculator.stateOf(b.element, ling).rank
        if (sa != sb) return if (sa > sb) a else b
        val ca = byEl.getValue(a.element).count
        val cb = byEl.getValue(b.element).count
        return when {
            ca < cb -> a
            cb < ca -> b
            else -> null
        }
    }

    /** 四支力度簿：各支得生、受制之次数与由来。 */
    fun ledger(bazi: BaziResult, zhiYong: List<YunBoZhiYong>): List<YunBoZhiLiDu> {
        val ling = YunBoCalculator.lingOf(bazi)
        return bazi.branches.mapIndexed { i, br ->
            val lab = PillarBranchLabels[i] + br.chinese
            val mine = zhiYong.flatMap { z -> z.effects.filter { it.startsWith(lab) }.map { z.text to it } }
            val isZeng = { e: String -> e.contains("得生") || e.contains("增力") }
            val isXie = { e: String -> e.contains("泄（减力）") }
            YunBoZhiLiDu(
                label = lab,
                branch = br,
                element = br.element,
                state = YunBoCalculator.stateOf(br.element, ling),
                zeng = mine.count { isZeng(it.second) },
                zhi = mine.count { !isZeng(it.second) && !isXie(it.second) },
                xie = mine.count { isXie(it.second) },
                // 力度簿之事件不载「〔第十章·二〕」之注（只注不计）
                events = mine.map { "${it.first.substringBefore("〔第十章·二")} → ${it.second.trim()}".replace("$lab ", "") },
            )
        }
    }

    /**
     * 相合（六合、半合）中「减力」之一方而为季令弱者之位序——第十章·二「干支之间的相合，相冲，相刑为双方均受伤，旺者受伤力轻，弱者受伤力重」。
     * 孰弱依季令（旺＞相＞囚＞休＞死），同则以字数较（与 [pairYong] 之注同法）；增力之一方不在其列。
     * 用于从格之判「生扶有力与否」（`YunBoCalculator.geJuNotes`）——四节·（十四）张震寰将军「年支卯木合绊戌土……本命局从弱格」。
     */
    fun heRuoZhe(bazi: BaziResult, zhiYong: List<YunBoZhiYong>): Set<Int> {
        val ling = YunBoCalculator.lingOf(bazi)
        fun cnt(el: Element) = bazi.pillars.count { it.stem.element == el } + bazi.pillars.count { it.branch.element == el }
        val out = mutableSetOf<Int>()
        for (z in zhiYong) {
            if (z.type != YunBoZhiYongType.LIU_HE && z.type != YunBoZhiYongType.BAN_HE) continue
            val p = z.pair.split("—")
            if (p.size != 2) continue
            val ia = PillarBranchLabels.indexOfFirst { p[0].startsWith(it) }
            val ib = PillarBranchLabels.indexOfFirst { p[1].startsWith(it) }
            if (ia < 0 || ib < 0) continue
            val a = bazi.branches[ia]
            val b = bazi.branches[ib]
            val sa = YunBoCalculator.stateOf(a.element, ling).rank
            val sb = YunBoCalculator.stateOf(b.element, ling).rank
            val r = when {
                sa != sb -> if (sa > sb) a else b
                else -> if (cnt(a.element) < cnt(b.element)) a else if (cnt(b.element) < cnt(a.element)) b else null
            } ?: continue
            val i = if (r == a) ia else ib
            val lab = PillarBranchLabels[i] + r.chinese
            if (z.effects.any { it.startsWith("$lab ") && it.contains("减力") }) out += i
        }
        return out
    }

    // ── 运岁 ──

    /** 运支与命局之支之合、冲、刑（含半合） */
    fun yunZhi(bazi: BaziResult, ledger: List<YunBoZhiLiDu>, yunZhi: EarthlyBranch): List<String> =
        suiNotes("运支", yunZhi, bazi, ledger, includeBanHe = true, otherSui = null, prefix = "")

    /**
     * 流年支与命局之支（并运支）之合（六合、半合——第十章三节四例 龚某「乙酉年，酉绊丑」）、冲、刑、三合、三会；
     * 起运前之流年 [yunZhi] 传 null
     */
    fun liuNianZhi(
        bazi: BaziResult,
        ledger: List<YunBoZhiLiDu>,
        yunZhi: EarthlyBranch?,
        ln: LiuNian,
    ): List<String> =
        suiNotes("流年支", ln.pillar.branch, bazi, ledger, includeBanHe = true, otherSui = yunZhi, prefix = "${ln.year}${ln.pillar.fullName}：")

    /**
     * 流月支之于命局之支之合（六合、半合）、冲、刑、三合、三会（并大运支 [yunZhi]）——第十章四节·（十七）浅谈流月
     * 「流月的断法与流年有很大的相同之处」；该年不在大运之内者 [yunZhi] 传 null
     */
    fun liuYueZhi(yueZhi: EarthlyBranch, bazi: BaziResult, ledger: List<YunBoZhiLiDu>, yunZhi: EarthlyBranch?, prefix: String): List<String> =
        suiNotes("流月支", yueZhi, bazi, ledger, includeBanHe = true, otherSui = yunZhi, prefix = prefix, actor = "流月")

    /** 流月支与流年支（并命局一支）凑成之三合、三会——流月与流年之间的补足（流月与运支者已见 [liuYueZhi]） */
    fun liuYueJuNian(yueZhi: EarthlyBranch, nianZhi: EarthlyBranch, bazi: BaziResult, prefix: String): List<String> =
        juNotes("流月支", yueZhi, bazi, nianZhi, prefix, "三合", SAN_HE,
            "三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）", otherName = "流年支") +
            juNotes("流月支", yueZhi, bazi, nianZhi, prefix, "三会", SAN_HUI,
                "三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论", otherName = "流年支")

    /**
     * 流月支与另一运岁之支（[bZhi]——运支或流年支，名 [bName]）之合（六合、半合）、冲、刑——流月之断法与流年同
     * （第十章四节·（十七））；相冲孰受伤讲义于流月未言，不注
     */
    fun yueDuiZhi(yueZhi: EarthlyBranch, bZhi: EarthlyBranch, bName: String, bazi: BaziResult, prefix: String): List<String> {
        val k = key(yueZhi, bZhi)
        val a = "流月支${yueZhi.chinese}"
        val b = "$bName${bZhi.chinese}"
        HE[k]?.let { r ->
            return listOf(
                "$prefix${a}合${b}（${r.name}合绊·${r.kind}·合化${r.hua.chinese}）——" +
                    (if (r.both) "两方均减力" else "${r.zeng!!.chinese}增力、${r.jian!!.chinese}减力"),
            )
        }
        CHONG[k]?.let { name -> return listOf("$prefix${a}冲${b}（${name}相冲）——受冲两方均减力") }
        return when (k) {
            K_CHOU_XU -> listOf("$prefix${a}与${b}（丑戌）互刑——两方均受伤")
            K_CHEN_WEI -> listOf("$prefix${a}与${b}（辰未）相刑——两方受伤")
            K_WEI_XU -> listOf("$prefix${a}与${b}（未戌）——有时论刑、有时论帮扶（条件待授）")
            K_YIN_SI -> if (YunBoCalculator.stateOf(Element.FIRE, YunBoCalculator.lingOf(bazi)) == WangXiang.WANG) {
                listOf("$prefix${a}与${b}（寅巳）——巳火旺，论生")
            } else {
                listOf("$prefix${a}与${b}（寅巳）——巳火弱，论刑（木多火塞），两方均受伤")
            }
            K_ZI_MAO -> listOf("$prefix${a}与${b}（子卯）——命局中论生不论刑；运岁相作用时可论刑")
            else -> emptyList()
        }
    }

    /**
     * 流年支与大运支之合（六合、半合）、冲、刑——运与年之间（第十章三节七例 林彪「巳火冲局中最有力的用神亥水必出大凶。
     * 遇辛亥流年，亥水被巳火冲大凶」）；生、克、泄、帮另在 YunBoCalculator；无则空
     */
    fun yunLiuZhi(yunZhi: EarthlyBranch, lnZhi: EarthlyBranch, bazi: BaziResult, prefix: String): List<String> {
        val k = key(lnZhi, yunZhi)
        val a = "流年支${lnZhi.chinese}"
        val b = "运支${yunZhi.chinese}"
        HE[k]?.let { r ->
            return listOf(
                "$prefix${a}合${b}（${r.name}合绊·${r.kind}·合化${r.hua.chinese}）——" +
                    (if (r.both) "两方均减力" else "${r.zeng!!.chinese}增力、${r.jian!!.chinese}减力"),
            )
        }
        CHONG[k]?.let { name ->
            return listOf("$prefix${a}冲${b}（${name}相冲）——受冲两方均减力；运与年相冲，大运之支受伤")
        }
        return when (k) {
            K_CHOU_XU -> listOf("$prefix${a}与${b}（丑戌）互刑——两方均受伤")
            K_CHEN_WEI -> listOf("$prefix${a}与${b}（辰未）相刑——两方受伤")
            K_WEI_XU -> listOf("$prefix${a}与${b}（未戌）——有时论刑、有时论帮扶（条件待授）")
            K_YIN_SI -> if (YunBoCalculator.stateOf(Element.FIRE, YunBoCalculator.lingOf(bazi)) == WangXiang.WANG) {
                listOf("$prefix${a}与${b}（寅巳）——巳火旺，论生")
            } else {
                listOf("$prefix${a}与${b}（寅巳）——巳火弱，论刑（木多火塞），两方均受伤")
            }
            K_ZI_MAO -> listOf("$prefix${a}与${b}（子卯）——命局中论生不论刑；运岁相作用时可论刑")
            else -> emptyList()
        }
    }

    private fun suiNotes(
        what: String,
        s: EarthlyBranch,
        bazi: BaziResult,
        ledger: List<YunBoZhiLiDu>,
        includeBanHe: Boolean,
        otherSui: EarthlyBranch?,
        prefix: String,
        actor: String = "大运流年",
    ): List<String> {
        val out = mutableListOf<String>()
        val ling = YunBoCalculator.lingOf(bazi)
        bazi.branches.forEachIndexed { i, c ->
            val lc = PillarBranchLabels[i] + c.chinese
            val k = key(s, c)
            HE[k]?.let { r ->
                if (r.kind != LIU_HE && !includeBanHe) return@let
                val text = StringBuilder("$prefix$what${s.chinese}合命局$lc（${r.name}合绊·${r.kind}·合化${r.hua.chinese}）")
                if (r.both) {
                    text.append("——两方均减力")
                } else {
                    text.append("——${r.zeng!!.chinese}增力、${r.jian!!.chinese}减力")
                    // 「X很弱时X也减力」——【基线】命局之支在原局已受制者为很弱
                    if (c == r.zeng && c == r.weak && ledger[i].zhi > 0) {
                        text.append("；然${lc}在原局已受制（很弱），亦减力（${r.reason}）")
                    }
                }
                out += text.toString()
                return@forEachIndexed
            }
            CHONG[k]?.let { name ->
                out += "$prefix$what${s.chinese}冲命局$lc（${name}相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；${actor}冲命局，命局中之支受伤"
                return@forEachIndexed
            }
            when (k) {
                K_CHOU_XU -> {
                    out += "$prefix$what${s.chinese}与命局$lc（丑戌）互刑——两方均受伤"
                    return@forEachIndexed
                }
                K_CHEN_WEI -> {
                    out += "$prefix$what${s.chinese}与命局$lc（辰未）相刑——两方受伤"
                    return@forEachIndexed
                }
                K_WEI_XU -> {
                    out += "$prefix$what${s.chinese}与命局$lc（未戌）——有时论刑、有时论帮扶（条件待授）"
                    return@forEachIndexed
                }
                K_YIN_SI -> {
                    if (YunBoCalculator.stateOf(Element.FIRE, ling) == WangXiang.WANG) {
                        out += "$prefix$what${s.chinese}与命局$lc（寅巳）——巳火旺，论生"
                    } else {
                        out += "$prefix$what${s.chinese}与命局$lc（寅巳）——巳火弱，论刑（木多火塞），两方均受伤"
                    }
                    return@forEachIndexed
                }
                K_ZI_MAO -> {
                    out += "$prefix$what${s.chinese}与命局$lc（子卯）——命局中论生不论刑；运岁作用于命局时可论刑"
                    return@forEachIndexed
                }
            }
        }
        out += juNotes(what, s, bazi, otherSui, prefix, "三合", SAN_HE, "三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）")
        out += juNotes(what, s, bazi, otherSui, prefix, "三会", SAN_HUI, "三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论")
        return out
    }

    /** 运岁之支凑齐三合／三会：[s] 与命局二支，或 [s] 与另一运岁之支及命局一支。 */
    private fun juNotes(
        what: String,
        s: EarthlyBranch,
        bazi: BaziResult,
        otherSui: EarthlyBranch?,
        prefix: String,
        juName: String,
        jus: List<Triple<Set<EarthlyBranch>, Element, String>>,
        tail: String,
        otherName: String = "运支",
    ): List<String> {
        val out = mutableListOf<String>()
        jus.forEach { (trio, hua, dir) ->
            if (s !in trio) return@forEach
            val others = trio - s
            val (o1, o2) = others.toList()
            val br = bazi.branches
            fun labelOf(i: Int) = PillarBranchLabels[i] + br[i].chinese
            // 另二支皆在命局——命局中同字之支逐一列之（年支亥、月支亥并见者各成一组；原唯取其首——第十一章三节·八 绥化刘某
            //   辛亥 己亥 戊午 癸丑「亥子丑三会绊大吉，局中财星被制」：月支亥漏列，2026-12-30 修）
            val idx1 = br.indices.filter { br[it] == o1 }
            val idx2 = br.indices.filter { br[it] == o2 }
            idx1.flatMap { a -> idx2.filter { b -> b != a }.map { b -> listOf(a, b).sorted() } }.distinct().forEach { p ->
                val ming = p.joinToString("、") { labelOf(it) }
                out += "$prefix$what${s.chinese}与命局${ming}成$juName${dir}${hua.chinese}局——$tail"
            }
            // 另一运岁之支补其一（流年支＋运支＋命局一支）——命局同字之支亦逐一列之
            if (otherSui != null && otherSui in others) {
                val third = others.first { it != otherSui }
                br.indices.filter { br[it] == third }.forEach { i ->
                    out += "$prefix$what${s.chinese}与${otherName}${otherSui.chinese}、命局${labelOf(i)}成$juName${dir}${hua.chinese}局——$tail"
                }
            }
        }
        return out
    }
}
