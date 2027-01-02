package cn.xulun.bazi

import cn.xulun.bazi.core.BaziCalculator
import cn.xulun.bazi.core.DaYunCalculator
import cn.xulun.bazi.core.GeJuCalculator
import cn.xulun.bazi.core.JinBiaoCalculator
import cn.xulun.bazi.core.StrengthEngine
import cn.xulun.bazi.core.TeShuGeJuCalculator
import cn.xulun.bazi.core.YongShenCalculator
import cn.xulun.bazi.core.YunBoCalculator
import cn.xulun.bazi.model.BaziResult
import cn.xulun.bazi.model.EarthlyBranch
import cn.xulun.bazi.model.Element
import cn.xulun.bazi.model.Gender
import cn.xulun.bazi.model.HeavenlyStem
import cn.xulun.bazi.model.Pillar
import cn.xulun.bazi.model.WangXiang
import cn.xulun.bazi.model.YunBoShiHengType
import cn.xulun.bazi.model.tenGodOfBranch
import cn.xulun.bazi.model.tenGodOfStem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

/**
 * 云博道家八字 · 案例锚定库（.yunbo-reference.md）。
 *
 * 三引擎铁律：带有事实的案例必须同时以老引擎（传统综合）分析对照，另列盲派金镖门之读以备三盘互勘——
 * 分歧处即教学点。云博引擎（YunBoCalculator）独立断盘，不调用另二者任何计算器。
 */
class YunBoAnLiTest {

    // ── 例一 · 甲子 丁卯 壬寅 癸卯（第二章·天干作用·3 合化条件之例；讲义原注十神：食 财 日元 劫） ──
    // **师断：日月丁壬相合，月令为木，局中木旺也不以化论。此命从弱格，从弱用财伤，局中无印印上必吉。
    //   实际此人为大学生，家庭富裕。**
    // 乾坤讲义未注明（「此人为大学生」以乾造论）；出生时刻讲义未附——以真实历法反推同柱之时，
    // 取最近之甲子年 1984（卯月壬寅日癸卯时）。
    // 从弱格、用财伤、印上必吉——格局用神章师未传档，云博引擎暂不落地（见待授清单）。
    @Test
    fun `例一 甲子丁卯壬寅癸卯 日月丁壬相合 月令为木局中木旺也不以化论`() {
        val bazi = chartOf(
            HeavenlyStem.JIA, EarthlyBranch.ZI,
            HeavenlyStem.DING, EarthlyBranch.MAO,
            HeavenlyStem.REN, EarthlyBranch.YIN,
            HeavenlyStem.GUI, EarthlyBranch.MAO,
            fromYear = 1984, toYear = 1984,
        )
        println("[云博例一] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}")
        val yb = YunBoCalculator.analyze(bazi, null, Gender.MALE)

        // 讲义原注十神：食 财 日元 劫
        assertEquals("食神", tenGodOfStem(HeavenlyStem.REN, bazi.yearPillar.stem).chinese)
        assertEquals("正财", tenGodOfStem(HeavenlyStem.REN, bazi.monthPillar.stem).chinese)
        assertEquals("劫财", tenGodOfStem(HeavenlyStem.REN, bazi.hourPillar.stem).chinese)

        // 日月丁壬相合——命局相邻二干不以化论
        val riYue = yb.ganGuanXi[1]
        assertEquals("月干—日干", riYue.label)
        assertEquals("丁（月干）—壬（日干）", riYue.pair)
        assertTrue(riYue.actions.toString(), riYue.actions.contains("丁壬相合·合化木（四九之合）——命局相邻二干不以化论，相合为互绊"))

        // 月令为木，局中木旺（甲、卯、寅、卯四字当令）——也不以化论
        assertEquals("月令卯·春（木旺）", yb.wuXing.monthNote)
        val mu = yb.wuXing.items.first { it.element == Element.WOOD }
        assertEquals(4, mu.count)
        assertEquals(WangXiang.WANG, mu.state)
        assertTrue("化神木旺而仍不以化论", riYue.actions.none { it.contains("化木——") && !it.contains("不以化论") })

        // 阴阳：甲子、壬寅二柱纯阳，丁卯、癸卯二柱纯阴——阳4阴4，平衡
        assertEquals(4, yb.yinYang.yang)
        assertEquals(4, yb.yinYang.yin)
        // 局中无印：壬水之印为金，八字无一金字
        assertEquals("局中无印（金0字）", 0, yb.wuXing.items.first { it.element == Element.METAL }.count)
        // 小结不含运断吉凶之语（断语末句之用神自 fix e7f0319 起依所判之格局立言——格局之名入句，原以 !contains("从弱") 判「不含格局」之作废）
        assertTrue("小结不含运断吉凶之语", !yb.duanYu.contains("吉"))
        assertTrue(yb.duanYu.endsWith("用神：财、官、伤（从弱格——第八章·一「身旺格或从弱格：那么抑制日元旺的财、官、伤为用神」）。")) // 例一为从弱格·从食伤（从儿）

        // ── 三盘互勘（分歧处即教学点） ──
        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, null, Gender.MALE)
        // 老引擎：身弱（扶1.21 对 耗4.35）；子平伤官格成格——用神乙（伤官·月支本气）、相神丁（正财），伤官生财
        assertTrue(
            "老引擎日主身弱",
            strength.verdict == cn.xulun.bazi.model.DayStrength.WEAK && old.strength == cn.xulun.bazi.model.DayStrength.WEAK,
        )
        assertTrue(
            "老引擎子平：伤官格成格，用神乙（伤官）、相神丁（正财），伤官生财——与师断「从弱用财伤」同向而名目异",
            old.geJuName == "伤官格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.SHANG_GUAN && old.yongShen?.stem == HeavenlyStem.YI &&
                old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_CAI && old.xiangShen?.stem == HeavenlyStem.DING &&
                old.xiangShenRole == "伤官生财",
        )
        // 老引擎特殊格局未判从格——与师断「此命从弱格」之分歧
        assertEquals("老引擎特殊格局未判从格", null, teShu)
        // 金镖门：昆仑得局·顺其势（地支一五行得局配生源，不以日主论）——与师断「从弱」同向
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.KUN_LUN, jb.quYongWay)
        assertEquals(Element.WOOD, jb.yongShenElement)

        println("[云博例一·老引擎·强弱] $strength")
        println("[云博例一·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例一·老引擎·断语] ${old.duanYu}")
        println("[云博例一·老引擎·特殊格局] $teShu")
        println("[云博例一·老引擎·定格] ${GeJuCalculator.determine(bazi)}")
        println("[云博例一·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}")
        println("[云博例一·金镖门·断语] ${jb.duanYu}")
        println("[云博例一·云博] ${yb.duanYu}")
        println("[云博例一·云博·天干] ${yb.ganGuanXi.map { it.actions }}")
        println("[云博例一·云博·太过] ${yb.wuXing.shiHeng.map { it.phrase to it.detail }}")
    }

    // ── 例二 · 丙子 辛丑 丙申 戊子（第二章·天干作用·3 合化之例二；讲义原注十神：比 财 日元 食） ──
    // **师断：此命从财格，丙辛相合为互绊。此人为官，而且官职不小。**
    // 乾坤讲义未注明（「此人为官」以乾造论）；出生时刻讲义未附——以真实历法反推同柱之时
    // （丙子年丑月丙申日戊子时＝1937 年 1 月）。
    // 从财格——格局用神章师未传档，云博引擎暂不落地（见待授清单）。
    @Test
    fun `例二 丙子辛丑丙申戊子 丙辛相合为互绊`() {
        val bazi = chartOf(
            HeavenlyStem.BING, EarthlyBranch.ZI,
            HeavenlyStem.XIN, EarthlyBranch.CHOU,
            HeavenlyStem.BING, EarthlyBranch.SHEN,
            HeavenlyStem.WU, EarthlyBranch.ZI,
            fromYear = 1936, toYear = 1937,
        )
        println("[云博例二] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}")
        val yb = YunBoCalculator.analyze(bazi, null, Gender.MALE)

        // 讲义原注十神：比 财 日元 食
        assertEquals("比肩", tenGodOfStem(HeavenlyStem.BING, bazi.yearPillar.stem).chinese)
        assertEquals("正财", tenGodOfStem(HeavenlyStem.BING, bazi.monthPillar.stem).chinese)
        assertEquals("食神", tenGodOfStem(HeavenlyStem.BING, bazi.hourPillar.stem).chinese)

        // 丙辛相合为互绊：年干丙与月干辛、月干辛与日干丙——两对相邻皆合
        val he = yb.ganGuanXi.filter { g -> g.actions.any { it.contains("丙辛相合") } }
        assertEquals(listOf("年干—月干", "月干—日干"), he.map { it.label })
        assertTrue(
            "合而不化，相合为互绊",
            he.all { g -> g.actions.contains("丙辛相合·合化水（三八之合）——命局相邻二干不以化论，相合为互绊") },
        )

        // 阴阳：丙子、丙申、戊子三柱纯阳，辛丑一柱纯阴——阳6阴2
        assertEquals(6, yb.yinYang.yang)
        assertEquals(2, yb.yinYang.yin)
        assertEquals(cn.xulun.bazi.model.YunBoYinYangTai.YANG_SHENG_YIN_SHUAI, yb.yinYang.tai)
        // 五行：丑月土旺——木0、火2、土2、金2、水2，四行均分未见太过
        assertEquals("月令丑·四季（土旺）", yb.wuXing.monthNote)
        assertEquals(listOf(0 to "囚", 2 to "休", 2 to "旺", 2 to "相", 2 to "死"), yb.wuXing.items.map { it.count to it.state.chinese })
        assertTrue(yb.wuXing.shiHeng.isEmpty())

        // ── 三盘互勘（分歧处即教学点） ──
        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, null, Gender.MALE)
        // 老引擎：身弱（扶0.20 对 耗2.85）；子平正财格成格——用神辛（正财）、相神戊（食神），食伤生财
        assertTrue(
            "老引擎日主身弱",
            strength.verdict == cn.xulun.bazi.model.DayStrength.WEAK && old.strength == cn.xulun.bazi.model.DayStrength.WEAK,
        )
        assertTrue(
            "老引擎子平：正财格成格，用神辛（正财）、相神戊（食神），食伤生财——格取财，与师断「从财格」同取财；" +
                "其成败依据载「比劫夺财」之救应——年干比肩丙本夺财，师以「丙辛相合为互绊」解之",
            old.geJuName == "正财格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_CAI && old.yongShen?.stem == HeavenlyStem.XIN &&
                old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.SHI_SHEN && old.xiangShen?.stem == HeavenlyStem.WU &&
                old.xiangShenRole == "食伤生财" && old.chengBaiReason.contains("比劫夺财"),
        )
        // 老引擎特殊格局未判从格——与师断「此命从财格」之分歧
        assertEquals("老引擎特殊格局未判从格", null, teShu)
        // 金镖门：弱极·微浮从势，食伤独旺从儿——与师断「从财」同为从势而所从之神异（金镖门取食伤土）
        assertEquals(cn.xulun.bazi.model.JinBiaoRuoJiType.WEI_FU, jb.ruoJiType)
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.SUI_SHI, jb.quYongWay)

        println("[云博例二·老引擎·强弱] $strength")
        println("[云博例二·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例二·老引擎·成败依据] ${old.chengBaiReason}")
        println("[云博例二·老引擎·断语] ${old.duanYu}")
        println("[云博例二·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例二·老引擎·定格] ${GeJuCalculator.determine(bazi)}")
        println("[云博例二·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}")
        println("[云博例二·金镖门·取用依据] ${jb.quYongBasis}")
        println("[云博例二·金镖门·断语] ${jb.duanYu}")
        println("[云博例二·云博·阴阳] ${yb.yinYang.basis}")
        println("[云博例二·云博·五行] ${yb.wuXing.monthNote}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}")
        println("[云博例二·云博·天干] ${yb.ganGuanXi.map { it.actions }}")
        println("[云博例二·云博] ${yb.duanYu}")
    }

    // ── 例三 · 乾 壬午 乙巳 癸未 壬戌（第二章·天干作用·4 天干相冲之例「命中克女」；讲义原注十神：劫 食 日元 劫；（申酉空）（从弱格）） ──
    // 讲义原注大运（财 才 官 杀 印）：丙午 丁未 戊申 己酉 庚戌。
    // **师断：此命局从弱格，局中乙木为子女星。乙木在局中被巳火旺化不吉子女有灾。
    //   庚戌运，辛未流年，辛金冲乙木，乙木受伤女儿车祸亡。**
    // 出生时刻讲义未附——以真实历法反推同柱之时（壬午年巳月癸未日壬戌时＝1942 年 5 月，戌时）。
    // 从弱格、子女星——格局用神、子女章师未传档，云博引擎暂不落地（见待授清单）。
    @Test
    fun `例三 乾 壬午乙巳癸未壬戌 乙木被巳火旺化 庚戌运辛未流年辛金冲乙木 乙木受伤`() {
        val bazi = chartOf(
            HeavenlyStem.REN, EarthlyBranch.WU,
            HeavenlyStem.YI, EarthlyBranch.SI,
            HeavenlyStem.GUI, EarthlyBranch.WEI,
            HeavenlyStem.REN, EarthlyBranch.XU,
            fromYear = 1942, toYear = 1942,
        )
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        println("[云博例三] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}")
        println("[云博例三] ${daYun.qiYunText}｜${daYun.yuns.map { "${it.pillar.fullName}(${it.startYear}-${it.endYear})" }}")
        val yb = YunBoCalculator.analyze(bazi, daYun, Gender.MALE)

        // 讲义原注十神：劫 食 日元 劫；（申酉空）
        assertEquals("劫财", tenGodOfStem(HeavenlyStem.GUI, bazi.yearPillar.stem).chinese)
        assertEquals("食神", tenGodOfStem(HeavenlyStem.GUI, bazi.monthPillar.stem).chinese)
        assertEquals("劫财", tenGodOfStem(HeavenlyStem.GUI, bazi.hourPillar.stem).chinese)
        assertEquals("日柱癸未属甲戌旬——旬空申酉", yb.xunKongNote)

        // 局中乙木被巳火旺化：月干乙生月支巳，巳火当令
        assertEquals(listOf("月干乙坐月支巳——乙木生巳火，巳火当令旺，乙木被巳火旺化"), yb.huaNotes)
        // 原局相邻二干无冲无合（壬生乙、癸生乙、壬癸比和）
        assertTrue(
            yb.ganGuanXi.toString(),
            yb.ganGuanXi.none { g -> g.actions.any { it.contains("相冲") || it.contains("相合") } },
        )
        // 讲义原注大运：丙午 丁未 戊申 己酉 庚戌
        assertEquals(
            listOf("丙午运", "丁未运", "戊申运", "己酉运", "庚戌运"),
            yb.yuns.take(5).map { it.yunName },
        )

        // 庚戌运，辛未流年，辛金冲乙木，乙木受伤——乙木弱（原局木1字；金得运干庚、流年干辛为2字），减力大
        val gengXu = yb.yuns.first { it.yunName == "庚戌运" }
        println("[云博例三·庚戌运] ${gengXu.yearRange}｜合：${gengXu.heNote}｜冲：${gengXu.chongNote}")
        println("[云博例三·庚戌运·流年] ${gengXu.liuNianNotes}")
        assertTrue("庚戌运须含辛未流年（1991）", gengXu.liuNianNotes.any { it.startsWith("1991辛未") })
        assertEquals(
            "1991辛未：流年干辛冲命局月干乙：乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大（乙之木力弱，减力大）",
            gengXu.liuNianNotes.first { it.startsWith("1991辛未") },
        )

        // ── 三盘互勘（分歧处即教学点） ──
        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        // 老引擎：身弱（扶1.12 对 耗3.54）；特殊格局判「假从财格，取火→土」——与师断「从弱格」同向
        assertTrue(
            "老引擎日主身弱",
            strength.verdict == cn.xulun.bazi.model.DayStrength.WEAK && old.strength == cn.xulun.bazi.model.DayStrength.WEAK,
        )
        assertEquals("老引擎特殊格局：假从财格", cn.xulun.bazi.model.TeShuKind.JIA_CONG, teShu?.kind)
        assertTrue(
            "老引擎假从财格取火土——与师断「从弱格」同向",
            teShu?.name?.contains("从财") == true && teShu.yongShen.first() == Element.FIRE,
        )
        assertTrue(
            "老引擎子平：正财格成格，用神丙（正财·月支本气）、相神乙（食神），食伤生财；成败依据载「比劫夺财」之救应",
            old.geJuName == "正财格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_CAI && old.yongShen?.stem == HeavenlyStem.BING &&
                old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.SHI_SHEN && old.xiangShen?.stem == HeavenlyStem.YI &&
                old.xiangShenRole == "食伤生财" && old.chengBaiReason.contains("比劫夺财"),
        )
        // 金镖门：伤官用劫（身弱无印）；子女档「必有儿」——二家取子女星之法各异（金镖门取比劫，云博以乙木食神为子女星）
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.SHANG_YONG_JIE, jb.quYongWay)
        assertEquals(cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER, jb.ziNv?.qingKuang)

        println("[云博例三·老引擎·强弱] $strength")
        println("[云博例三·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例三·老引擎·成败依据] ${old.chengBaiReason}")
        println("[云博例三·老引擎·断语] ${old.duanYu}")
        println("[云博例三·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例三·老引擎·定格] ${GeJuCalculator.determine(bazi)}")
        println("[云博例三·老引擎·子女] ${cn.xulun.bazi.core.ZiNvCalculator.analyze(bazi, Gender.MALE).toString().take(300)}")
        println("[云博例三·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜${jb.ruoJiType}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}｜用神=${jb.yongShenElement}${jb.yongShenGod}")
        println("[云博例三·金镖门·子女] ${jb.ziNv}")
        println("[云博例三·云博·阴阳] ${yb.yinYang.basis}")
        println("[云博例三·云博·五行] ${yb.wuXing.monthNote}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}｜${yb.wuXing.shiHeng.map { it.phrase }}")
        println("[云博例三·云博·天干] ${yb.ganGuanXi.map { it.actions }}")
        println("[云博例三·云博] ${yb.duanYu}")
    }

    // ── 例四 · 乾 戊午 甲寅 庚子 丁丑（第二章·地支作用·3 地支六合之例；讲义原注十神：枭 才 日元 官） ──
    // **师断：「此命为从弱格。丁巳大运，丁亥年，巳火刑寅木，亥水合寅木寅木弱减力，财被制不吉，此年赌博输掉20 万。
    //   巳为官为事业，亥为伤为赌博，因干赌博的事业而破财。」**
    // 应期在支：巳刑寅（刑法未授）、亥合寅（寅亥合绊——寅木弱时寅也减力）——地支作用已存档待落地，
    // 本锚定先锁十神、旬空、大运与应期之年，并列三盘读数。
    @Test
    fun `例四 乾 戊午甲寅庚子丁丑 丁巳运丁亥年 亥水合寅木寅木弱减力 财被制 赌博输二十万`() {
        val bazi = chartOf(
            HeavenlyStem.WU, EarthlyBranch.WU,
            HeavenlyStem.JIA, EarthlyBranch.YIN,
            HeavenlyStem.GENG, EarthlyBranch.ZI,
            HeavenlyStem.DING, EarthlyBranch.CHOU,
            fromYear = 1978, toYear = 1978,
        )
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        println("[云博例四] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}")
        println("[云博例四] ${daYun.qiYunText}｜${daYun.yuns.map { "${it.pillar.fullName}(${it.startYear}-${it.endYear})" }}")
        val yb = YunBoCalculator.analyze(bazi, daYun, Gender.MALE)

        // 讲义原注十神：枭 才 日元 官
        assertEquals("偏印", tenGodOfStem(HeavenlyStem.GENG, bazi.yearPillar.stem).chinese)
        assertEquals("偏财", tenGodOfStem(HeavenlyStem.GENG, bazi.monthPillar.stem).chinese)
        assertEquals("正官", tenGodOfStem(HeavenlyStem.GENG, bazi.hourPillar.stem).chinese)
        assertEquals("日柱庚子属甲午旬——旬空辰巳", yb.xunKongNote)

        // 丁巳大运自 2007 年起——丁亥年（2007）即该运第一年；阳年乾造顺行：乙卯、丙辰、丁巳……
        assertEquals("乙卯运", yb.yuns[0].yunName)
        val dingSi = yb.yuns.first { it.yunName == "丁巳运" }
        assertEquals("2007-2016", dingSi.yearRange)
        // 应期在支（巳刑寅、亥合寅），干上无冲合：运干丁、流年干丁所合之壬、所冲之癸皆不在局
        assertEquals("", dingSi.heNote)
        assertEquals("", dingSi.chongNote)
        assertTrue(dingSi.liuNianNotes.none { it.startsWith("2007丁亥") })

        // 云博已授部分：原局月干甲—日干庚相邻——甲庚相冲；木2字·旺、金1字·囚，庚减力大（日主弱）；丑为湿土
        assertEquals("甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（庚之金力弱，减力大）", yb.ganGuanXi[1].actions.first { it.contains("相冲") })
        assertEquals("局中之土：丑（湿土）——干土者其中藏火，湿土则其中含水", yb.wuXing.tuNote)
        assertEquals(cn.xulun.bazi.model.YunBoYinYangTai.YANG_SHENG_YIN_SHUAI, yb.yinYang.tai)

        // ── 三盘互勘（分歧处即教学点） ──
        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        // 老引擎：强弱「中和」（扶1.78 对 耗1.64）而子平取身弱；特殊格局判「从财格，取木→火→土」——与师断「从弱格」同向；
        //        子平偏财格成格——用神甲（偏财）、相神丁（正官），官杀护财
        assertTrue(strength.verdict == cn.xulun.bazi.model.DayStrength.BALANCED && old.strength == cn.xulun.bazi.model.DayStrength.WEAK)
        assertTrue(
            "老引擎从财格取木火土——与师断「从弱格」同向",
            teShu != null && teShu.name.contains("从财") && teShu.yongShen.first() == Element.WOOD,
        )
        assertTrue(
            "老引擎子平：偏财格成格，用神甲（偏财）、相神丁（正官），官杀护财",
            old.geJuName == "偏财格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.PIAN_CAI && old.yongShen?.stem == HeavenlyStem.JIA &&
                old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_GUAN && old.xiangShen?.stem == HeavenlyStem.DING &&
                old.xiangShenRole == "官杀护财",
        )
        // 金镖门：身衰遇官煞·枭印化杀，清枯
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.HUA_SHA, jb.quYongWay)

        println("[云博例四·老引擎·强弱] $strength")
        println("[云博例四·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例四·老引擎·成败依据] ${old.chengBaiReason}")
        println("[云博例四·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例四·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜${jb.ruoJiType}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}｜用神=${jb.yongShenElement}${jb.yongShenGod}")
        jb.yuns.firstOrNull { it.yunName.startsWith("丁巳") }?.let { ds ->
            val ln = ds.years.firstOrNull { it.year == 2007 }
            println("[云博例四·金镖门·丁巳运] ${ds.yearRange}｜${ds.verdict}｜2007：${ln?.verdict}｜${ln?.items?.joinToString("　") { "${it.chinese}${it.action}" }}")
        }
        println("[云博例四·云博·阴阳] ${yb.yinYang.basis}")
        println("[云博例四·云博·五行] ${yb.wuXing.monthNote}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}｜${yb.wuXing.shiHeng.map { it.phrase }}｜${yb.wuXing.tuNote}")
        println("[云博例四·云博·天干] ${yb.ganGuanXi.map { it.actions }}")
        println("[云博例四·云博·丁巳运] ${dingSi.yinYangNote}｜合：${dingSi.heNote}｜冲：${dingSi.chongNote}｜流年：${dingSi.liuNianNotes}")
        println("[云博例四·云博] ${yb.duanYu}")
    }

    // ── 例五 · 乾 丙午 庚寅 癸亥 乙卯（第二章·地支作用·4 三合局之例；讲义原注十神：财 印 日元 食） ──
    // **师断：「此命从弱格。乙未大运，丁亥年。亥卯未三合绊，安常理未土绊住亥水吉，亥被未制有事业。
    //   但是此命局亥水却不被制出大凶，此年因倒炸药被官方罚款20万，入狱又离婚。」**
    // 「三合绊并非三者皆被绊……一般来说大运流年与命局相绊是命局之支被绊，但也有不被绊的时候」之反例——
    // 三合绊已存档待落地；本锚定先锁十神、旬空、大运与应期之年，并列三盘读数。
    @Test
    fun `例五 乾 丙午庚寅癸亥乙卯 乙未运丁亥年 亥卯未三合绊 亥水不被制 出大凶`() {
        val bazi = chartOf(
            HeavenlyStem.BING, EarthlyBranch.WU,
            HeavenlyStem.GENG, EarthlyBranch.YIN,
            HeavenlyStem.GUI, EarthlyBranch.HAI,
            HeavenlyStem.YI, EarthlyBranch.MAO,
            fromYear = 1966, toYear = 1966,
        )
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        println("[云博例五] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}")
        println("[云博例五] ${daYun.qiYunText}｜${daYun.yuns.map { "${it.pillar.fullName}(${it.startYear}-${it.endYear})" }}")
        val yb = YunBoCalculator.analyze(bazi, daYun, Gender.MALE)

        // 讲义原注十神：财 印 日元 食
        assertEquals("正财", tenGodOfStem(HeavenlyStem.GUI, bazi.yearPillar.stem).chinese)
        assertEquals("正印", tenGodOfStem(HeavenlyStem.GUI, bazi.monthPillar.stem).chinese)
        assertEquals("食神", tenGodOfStem(HeavenlyStem.GUI, bazi.hourPillar.stem).chinese)

        // 阳年乾造顺行：辛卯、壬辰、癸巳、甲午、乙未……；乙未运 2006–2015，丁亥年（2007）在其中
        assertEquals("辛卯运", yb.yuns[0].yunName)
        val yiWei = yb.yuns.first { it.yunName == "乙未运" }
        assertEquals("2006-2015", yiWei.yearRange)

        // 云博已授部分：旬空子丑；阴阳阳4阴4平衡；寅月木旺——木3、火2、金1、水2、土0：反克·木坚金缺（木3字·旺，金1字·囚）
        assertEquals("日柱癸亥属甲寅旬——旬空子丑", yb.xunKongNote)
        assertEquals(4, yb.yinYang.yang)
        assertEquals(4, yb.yinYang.yin)
        assertEquals(listOf("反克·木坚金缺"), yb.wuXing.shiHeng.map { "${it.type.chinese}·${it.phrase}" })
        // 乙未运：运干乙合月干庚；丁亥年干上——流年干丁冲日干癸，癸之水力弱减力大（应在支之亥卯未三合绊待落地）
        assertEquals("运干乙合命局月干庚（乙庚合化金）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", yiWei.heNote)
        assertTrue(
            yiWei.liuNianNotes.contains("2007丁亥：流年干丁冲命局日干癸：丁癸相冲——相冲双方均减力，旺者减力小，弱者减力大（癸之水力弱，减力大）"),
        )

        // ── 三盘互勘（分歧处即教学点） ──
        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        // 老引擎：身弱（扶0.08 对 耗3.60）；子平正财格成中有败——用神丙（正财）、相神乙（食神），食伤生财；
        //        特殊格局判「水木火三气成象」——与师断「从弱格」异名
        assertTrue(
            "老引擎日主身弱",
            strength.verdict == cn.xulun.bazi.model.DayStrength.WEAK && old.strength == cn.xulun.bazi.model.DayStrength.WEAK,
        )
        assertEquals(cn.xulun.bazi.model.TeShuKind.SAN_QI, teShu?.kind)
        assertTrue(
            "老引擎子平：正财格成中有败，用神丙（正财）、相神乙（食神），食伤生财",
            old.geJuName == "正财格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG_ZHONG_BAI &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_CAI && old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.SHI_SHEN &&
                old.xiangShenRole == "食伤生财",
        )
        // 金镖门：身弱扶身（用神正印），清枯
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.FU_SHEN, jb.quYongWay)

        println("[云博例五·乙未运] ${yiWei.yinYangNote}｜合：${yiWei.heNote}｜冲：${yiWei.chongNote}｜流年：${yiWei.liuNianNotes}")
        println("[云博例五·老引擎·强弱] $strength")
        println("[云博例五·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例五·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例五·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜${jb.ruoJiType}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}｜用神=${jb.yongShenElement}${jb.yongShenGod}")
        jb.yuns.firstOrNull { it.yunName.startsWith("乙未") }?.let { yw ->
            val ln = yw.years.firstOrNull { it.year == 2007 }
            println("[云博例五·金镖门·乙未运] ${yw.yearRange}｜${yw.verdict}｜2007：${ln?.verdict}｜${ln?.items?.joinToString("　") { "${it.chinese}${it.action}" }}")
        }
        println("[云博例五·云博] ${yb.xunKongNote}｜${yb.yinYang.basis}")
        println("[云博例五·云博·五行] ${yb.wuXing.monthNote}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}｜${yb.wuXing.shiHeng.map { it.phrase }}｜${yb.wuXing.tuNote}")
        println("[云博例五·云博·天干] ${yb.ganGuanXi.map { it.actions }}｜旺化：${yb.huaNotes}")
        println("[云博例五·云博] ${yb.duanYu}")
    }

    // ── 例六 · 甲寅 己巳 丙子 庚寅（第二章·地支作用·8 相刑节之例一——讲义原题「例1」；讲义原注十神：印 伤 日元 才） ──
    // **师断：「局中巳火旺逢寅木生更旺，此命身旺。」**——寅巳在命局中相见论生之例（非从格）。
    // 地支相生（寅木生巳火）待落地；本锚定先锁十神、月令旺衰与三盘读数。
    @Test
    fun `例六 甲寅己巳丙子庚寅 局中巳火旺逢寅木生更旺 此命身旺`() {
        val bazi = chartOf(
            HeavenlyStem.JIA, EarthlyBranch.YIN,
            HeavenlyStem.JI, EarthlyBranch.SI,
            HeavenlyStem.BING, EarthlyBranch.ZI,
            HeavenlyStem.GENG, EarthlyBranch.YIN,
            fromYear = 1974, toYear = 1974,
        )
        println("[云博例六] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}")
        val yb = YunBoCalculator.analyze(bazi, null, Gender.MALE)

        // 讲义原注十神：印 伤 日元 才
        assertEquals("偏印", tenGodOfStem(HeavenlyStem.BING, bazi.yearPillar.stem).chinese)
        assertEquals("伤官", tenGodOfStem(HeavenlyStem.BING, bazi.monthPillar.stem).chinese)
        assertEquals("偏财", tenGodOfStem(HeavenlyStem.BING, bazi.hourPillar.stem).chinese)

        // 局中巳火旺（月令巳·夏火旺），逢寅木生（年支寅、时支寅皆为木——木3字；寅木生巳火之地支相生待落地）
        assertEquals("月令巳·夏（火旺）", yb.wuXing.monthNote)
        assertEquals(WangXiang.WANG, yb.wuXing.items.first { it.element == Element.FIRE }.state)
        assertEquals(3, yb.wuXing.items.first { it.element == Element.WOOD }.count)
        // 云博已授部分：旬空申酉；阴阳阳6阴2阳盛阴衰；木3休·火2旺·土1相·金1死·水1囚——反克·木坚金缺；
        // 天干：年干甲—月干己甲己相合互绊
        assertEquals("日柱丙子属甲戌旬——旬空申酉", yb.xunKongNote)
        assertEquals(cn.xulun.bazi.model.YunBoYinYangTai.YANG_SHENG_YIN_SHUAI, yb.yinYang.tai)
        assertEquals(listOf("反克·木坚金缺"), yb.wuXing.shiHeng.map { "${it.type.chinese}·${it.phrase}" })
        assertTrue(
            yb.ganGuanXi[0].actions.contains("甲己相合·合化土（一六之合）——命局相邻二干不以化论，相合为互绊"),
        )

        // ── 三盘互勘 ──
        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, null, Gender.MALE)
        // 老引擎：子平建禄格成中有败、取身强——与师断「此命身旺」同向；强弱打分「中和」（扶1.68 对 耗1.67）临界；
        //        无特殊格局——本例非从格；金镖门：身强·食伤泄秀
        assertEquals(cn.xulun.bazi.model.DayStrength.BALANCED, strength.verdict)
        assertEquals(cn.xulun.bazi.model.DayStrength.STRONG, old.strength)
        assertEquals("建禄格", old.geJuName)
        assertEquals(null, teShu)
        assertEquals(cn.xulun.bazi.model.DayStrength.STRONG, jb.strength)
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.SHI_SHENG_CAI, jb.quYongWay)

        println("[云博例六·云博] ${yb.xunKongNote}｜${yb.yinYang.basis}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}｜${yb.wuXing.shiHeng.map { it.phrase }}｜${yb.wuXing.tuNote}")
        println("[云博例六·云博·天干] ${yb.ganGuanXi.map { it.actions }}｜旺化：${yb.huaNotes}｜${yb.duanYu}")
        println("[云博例六·老引擎·强弱] $strength")
        println("[云博例六·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例六·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例六·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜${jb.wangJiType}｜身${jb.strength}｜清浊=${jb.qingZhuo}｜用神=${jb.yongShenElement}${jb.yongShenGod}")
    }

    // ── 例七 · 癸酉 丁巳 癸丑 戊午（第二章·地支作用·8 相刑节之例二——讲义原题「例2」；讲义原注十神：比 才 日元 官） ──
    // **师断：「不论巳酉丑三合绊，只论酉巳互绊，丑土晦巳火，此命为身弱。」**
    // 命局中年支酉、月支巳、日支丑三支齐备——师明示**命局之中不论三合绊**，只论巳酉互绊（半合：巳酉什么情况下皆互制）、丑土晦巳火。
    // 地支作用待落地；本锚定先锁十神、月令旺衰、天干之冲合与三盘读数。
    @Test
    fun `例七 癸酉丁巳癸丑戊午 不论巳酉丑三合绊 只论酉巳互绊丑土晦巳火 此命为身弱`() {
        val bazi = chartOf(
            HeavenlyStem.GUI, EarthlyBranch.YOU,
            HeavenlyStem.DING, EarthlyBranch.SI,
            HeavenlyStem.GUI, EarthlyBranch.CHOU,
            HeavenlyStem.WU, EarthlyBranch.WU,
            fromYear = 1993, toYear = 1993,
        )
        println("[云博例七] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}")
        val yb = YunBoCalculator.analyze(bazi, null, Gender.MALE)

        // 讲义原注十神：比 才 日元 官
        assertEquals("比肩", tenGodOfStem(HeavenlyStem.GUI, bazi.yearPillar.stem).chinese)
        assertEquals("偏财", tenGodOfStem(HeavenlyStem.GUI, bazi.monthPillar.stem).chinese)
        assertEquals("正官", tenGodOfStem(HeavenlyStem.GUI, bazi.hourPillar.stem).chinese)
        // 年支酉、月支巳、日支丑——巳酉丑三支在局
        assertEquals(listOf(EarthlyBranch.YOU, EarthlyBranch.SI, EarthlyBranch.CHOU), bazi.branches.take(3))

        // 云博已授部分：月令巳·夏火旺——火3、土2（丑·湿土）、水2、金1、木0，未见太过；阴阳阳2阴6阴盛阳衰；
        // 天干：月干丁—日干癸丁癸相冲（水2字·囚、火3字·旺——癸减力大，日主弱）；日干癸—时干戊戊癸相合互绊
        assertEquals("月令巳·夏（火旺）", yb.wuXing.monthNote)
        assertEquals(listOf(0 to "休", 3 to "旺", 2 to "相", 1 to "死", 2 to "囚"), yb.wuXing.items.map { it.count to it.state.chinese })
        assertTrue(yb.wuXing.shiHeng.isEmpty())
        assertEquals("局中之土：丑（湿土）——干土者其中藏火，湿土则其中含水", yb.wuXing.tuNote)
        assertEquals(cn.xulun.bazi.model.YunBoYinYangTai.YIN_SHENG_YANG_SHUAI, yb.yinYang.tai)
        assertEquals("丁癸相冲——相冲双方均减力，旺者减力小，弱者减力大（癸之水力弱，减力大）", yb.ganGuanXi[1].actions.first { it.contains("相冲") })
        assertTrue(
            yb.ganGuanXi[2].actions.contains("戊癸相合·合化火（五十之合）——命局相邻二干不以化论，相合为互绊"),
        )
        assertEquals("日柱癸丑属甲辰旬——旬空寅卯", yb.xunKongNote)

        // ── 三盘互勘 ──
        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, null, Gender.MALE)
        // 老引擎：子平正官格成格——用神戊（正官）、相神丁（偏财），财生官，身弱——与师断「此命为身弱」同向；
        //        强弱打分「中和」（扶2.00 对 耗2.38）；特殊格局判「从印格，取金」——与师断异（师以酉被巳互制）
        assertTrue(
            "老引擎子平：正官格成格，用神戊（正官）、相神丁（偏财），财生官，身弱",
            old.geJuName == "正官格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_GUAN && old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.PIAN_CAI &&
                old.xiangShenRole == "财生官" && old.strength == cn.xulun.bazi.model.DayStrength.WEAK,
        )
        assertEquals(cn.xulun.bazi.model.DayStrength.BALANCED, strength.verdict)
        assertTrue("老引擎特殊格局：从印格取金——与师断异", teShu != null && teShu.name.contains("从印") && teShu.yongShen.first() == Element.METAL)
        // 金镖门：气象调候·遇暖而发，身弱，满盘浊气，用神比肩（水）
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.TIAO_HOU, jb.quYongWay)
        assertEquals(cn.xulun.bazi.model.DayStrength.WEAK, jb.strength)

        println("[云博例七·云博] ${yb.xunKongNote}｜${yb.yinYang.basis}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}｜${yb.ganGuanXi.map { it.actions }}｜旺化：${yb.huaNotes}｜${yb.duanYu}")
        println("[云博例七·老引擎·强弱] $strength")
        println("[云博例七·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例七·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例七·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜${jb.ruoJiType}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}｜用神=${jb.yongShenElement}${jb.yongShenGod}")
    }

    // ── 例八 · 癸丑 癸亥 癸丑 壬戌（第二章·地支作用·8 相刑节之例三——讲义原题「例3」；讲义原注十神：比 比 日元 劫） ──
    // **师断：「丑戌为互刑均受伤，此命为从强格。」**——丑戌互刑之例；「从强格」为讲义首见之格局名（格局章未授）。
    // 相刑之落地待行；本锚定先锁十神、季令旺衰、亢乘与三盘读数。
    @Test
    fun `例八 癸丑癸亥癸丑壬戌 丑戌为互刑均受伤 此命为从强格`() {
        val bazi = chartOf(
            HeavenlyStem.GUI, EarthlyBranch.CHOU,
            HeavenlyStem.GUI, EarthlyBranch.HAI,
            HeavenlyStem.GUI, EarthlyBranch.CHOU,
            HeavenlyStem.REN, EarthlyBranch.XU,
            fromYear = 1973, toYear = 1973,
        )
        println("[云博例八] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}")
        val yb = YunBoCalculator.analyze(bazi, null, Gender.MALE)

        // 讲义原注十神：比 比 日元 劫
        assertEquals("比肩", tenGodOfStem(HeavenlyStem.GUI, bazi.yearPillar.stem).chinese)
        assertEquals("比肩", tenGodOfStem(HeavenlyStem.GUI, bazi.monthPillar.stem).chinese)
        assertEquals("劫财", tenGodOfStem(HeavenlyStem.GUI, bazi.hourPillar.stem).chinese)

        // 云博已授部分：亥月水旺——水5字（癸癸癸壬亥）·旺，土3字（丑丑戌）·囚：亢乘·水旺得土（局中有土3字）亢而有制；
        // 阴阳阳2阴6阴盛阳衰；四干皆水比和；旬空午未
        assertEquals("月令亥·冬（水旺）", yb.wuXing.monthNote)
        assertEquals(listOf(0 to "相", 0 to "死", 3 to "囚", 0 to "休", 5 to "旺"), yb.wuXing.items.map { it.count to it.state.chinese })
        assertEquals("水旺得土·制神受伤", yb.wuXing.shiHeng.single().phrase)
        assertEquals(cn.xulun.bazi.model.YunBoYinYangTai.YIN_SHENG_YANG_SHUAI, yb.yinYang.tai)
        assertTrue(yb.ganGuanXi.all { g -> g.actions.single().contains("比和") })
        assertEquals("日柱癸丑属甲辰旬——旬空寅卯", yb.xunKongNote)
        assertEquals("局中之土：丑（湿土）、丑（湿土）、戌（干土）——干土者其中藏火，湿土则其中含水", yb.wuXing.tuNote)
        // 引擎读「制神受伤」：日支丑与时支戌丑戌互刑均受伤——土不任制（据例八师断从强格；从格之判待授）
        assertEquals("丑戌互刑——两方均受伤", yb.zhiYong.first { it.pair == "日支丑—时支戌" }.text)
        assertEquals(1, yb.zhiLiDu.first { it.label == "日支丑" }.zhi)
        // 时支戌与日支丑、年支丑两两皆丑戌互刑（四支不拘相邻）——二度受制
        assertEquals(1, yb.zhiLiDu.first { it.label == "时支戌" }.zhi)
        assertTrue(
            yb.wuXing.shiHeng.single().detail.contains("局中有土（3字）制之，然日支丑、时支戌已受制——制神受伤则不任制"),
        )

        // ── 三盘互勘 ──
        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, null, Gender.MALE)
        // 老引擎：身强（扶7.53 对 耗2.05）；子平月劫格·格偏（无相无破）；特殊格局「土水池沼格，取土→水」（两气成象）；
        // 金镖门：身强抑泄，清，用神七杀（土）——三盘皆取土为用，与师断「从强」（土互刑受伤不为用）不同向
        assertTrue(
            "老引擎身强·月劫格格偏·土水池沼格",
            strength.verdict == cn.xulun.bazi.model.DayStrength.STRONG && old.strength == cn.xulun.bazi.model.DayStrength.STRONG &&
                old.geJuName == "月劫格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.PIAN &&
                teShu?.kind == cn.xulun.bazi.model.TeShuKind.LIANG_QI && teShu.yongShen.first() == Element.EARTH,
        )
        assertEquals(cn.xulun.bazi.model.DayStrength.STRONG, jb.strength)
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.YI_SHEN, jb.quYongWay)

        println("[云博例八·云博] ${yb.xunKongNote}｜${yb.yinYang.basis}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}｜${yb.wuXing.shiHeng.map { it.phrase to it.detail }}｜${yb.wuXing.tuNote}｜${yb.ganGuanXi.map { it.actions }}｜${yb.duanYu}")
        println("[云博例八·老引擎·强弱] $strength")
        println("[云博例八·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例八·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例八·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜${jb.ruoJiType}｜旺极=${jb.wangJi}｜${jb.wangJiType}｜身${jb.strength}｜清浊=${jb.qingZhuo}｜用神=${jb.yongShenElement}${jb.yongShenGod}")
    }

    // ── 例九 · 坤 庚寅 甲申 戊辰 丁巳（第五章·十神代表之例，出《神峰通考》——讲义作「《神峰考》」；讲义原注十神：食 杀 日元 印） ──
    // **师断：「庚金为食神，甲木为七杀，丁火为正印，寅木为七杀，申金为食神，辰土为比肩，巳火为正印。其中辰中藏水克火亦可论财。
    //   此命从弱格，寅木、甲木为夫，在局中弱又受伤严重必克夫。此人连克七夫。」**
    // 十神代表「女测夫看官杀」之首例；地支寅申冲（年支寅—月支申）之受伤待落地，本锚定先锁干上之冲与三盘读数。
    @Test
    fun `例九 坤 庚寅甲申戊辰丁巳 寅木甲木为夫在局中弱又受伤严重 必克夫 连克七夫`() {
        // 明代原命，今历无对应——取庚寅年自近及远反推同柱之时（1950 年申月无戊辰日）
        val bazi = listOf(2010, 1950, 1890).firstNotNullOfOrNull { y ->
            runCatching {
                chartOf(
                    HeavenlyStem.GENG, EarthlyBranch.YIN,
                    HeavenlyStem.JIA, EarthlyBranch.SHEN,
                    HeavenlyStem.WU, EarthlyBranch.CHEN,
                    HeavenlyStem.DING, EarthlyBranch.SI,
                    fromYear = y, toYear = y,
                )
            }.getOrNull()
        } ?: error("庚寅年甲申月戊辰日丁巳时：1890–2010 诸庚寅年均未找到")
        println("[云博例九] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}")
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        val yb = YunBoCalculator.analyze(bazi, daYun, Gender.FEMALE)

        // 讲义原注十神：食 杀 日元 印；地支：寅木为七杀、申金为食神、辰土为比肩、巳火为正印
        assertEquals("食神", tenGodOfStem(HeavenlyStem.WU, bazi.yearPillar.stem).chinese)
        assertEquals("七杀", tenGodOfStem(HeavenlyStem.WU, bazi.monthPillar.stem).chinese)
        assertEquals("正印", tenGodOfStem(HeavenlyStem.WU, bazi.hourPillar.stem).chinese)
        assertEquals("七杀", tenGodOfBranch(HeavenlyStem.WU, bazi.yearPillar.branch).chinese)
        assertEquals("食神", tenGodOfBranch(HeavenlyStem.WU, bazi.monthPillar.branch).chinese)
        assertEquals("比肩", tenGodOfBranch(HeavenlyStem.WU, bazi.dayPillar.branch).chinese)
        // 巳藏丙火——丙对戊为偏印，师以「巳火为正印」论（以火生土言）；辰中藏癸水——对戊为正财（「辰中藏水克火亦可论财」）
        assertEquals("偏印", tenGodOfBranch(HeavenlyStem.WU, bazi.hourPillar.branch).chinese)
        assertEquals("正财", tenGodOfStem(HeavenlyStem.WU, HeavenlyStem.GUI).chinese)

        // 云博已授部分：月令申·秋金旺——金2·旺、木2·死（甲、寅）、土2·休、火2·囚、水0；阴阳阳6阴2；
        // 天干：年干庚—月干甲**甲庚相冲——甲之木力弱，减力大**（夫星甲木受冲）、庚克甲·力大；月干甲—日干戊「甲克戊·力大」；日干戊—时干丁「丁生戊·力小」
        assertEquals("月令申·秋（金旺）", yb.wuXing.monthNote)
        assertEquals(listOf(2 to "死", 2 to "囚", 2 to "休", 2 to "旺", 0 to "相"), yb.wuXing.items.map { it.count to it.state.chinese })
        assertTrue(yb.wuXing.shiHeng.isEmpty())
        assertEquals(cn.xulun.bazi.model.YunBoYinYangTai.YANG_SHENG_YIN_SHUAI, yb.yinYang.tai)
        assertEquals("甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（甲之木力弱，减力大）", yb.ganGuanXi[0].actions.first { it.contains("相冲") })
        assertTrue(yb.ganGuanXi[0].actions.contains("庚克甲·力大（同性相克力大）"))
        assertEquals("日柱戊辰属甲子旬——旬空戌亥", yb.xunKongNote)
        println("[云博例九·云博] ${yb.xunKongNote}｜${yb.yinYang.basis}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}｜${yb.ganGuanXi.map { it.actions }}｜旺化：${yb.huaNotes}｜${yb.wuXing.tuNote}｜${yb.duanYu}")

        // ── 三盘互勘（分歧处即教学点） ──
        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        // 老引擎：强弱「身强」（扶2.27 对 耗0.86）而子平取身弱；食神格败格——用神庚（食神）、相神甲（七杀），食神带杀（弃食就杀印）；无特殊格局
        assertEquals(cn.xulun.bazi.model.DayStrength.STRONG, strength.verdict)
        assertEquals(cn.xulun.bazi.model.DayStrength.WEAK, old.strength)
        assertTrue(
            "老引擎子平：食神格败格，用神庚（食神）、相神甲（七杀），食神带杀",
            old.geJuName == "食神格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.BAI &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.SHI_SHEN && old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.QI_SHA,
        )
        assertEquals(null, teShu)
        // 金镖门：一制一化·有情格，身弱，清
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.YI_ZHI_YI_HUA, jb.quYongWay)
        println("[云博例九·老引擎·强弱] $strength")
        println("[云博例九·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例九·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例九·老引擎·大运] ${daYun.qiYunText}｜${daYun.yuns.map { "${it.pillar.fullName}(${it.startYear}-${it.endYear})" }}")
        println("[云博例九·老引擎·婚姻] ${cn.xulun.bazi.core.HunYinCalculator.analyze(bazi, Gender.FEMALE, daYun).toString().take(400)}")
        println("[云博例九·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜${jb.ruoJiType}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}｜用神=${jb.yongShenElement}${jb.yongShenGod}")
    }

    // ── 例十 · 明崇祯命造 辛亥 庚寅 乙未 己卯（第五章·十神代表之例；讲义原注十神：杀 官 日元 才；（辰巳空）（从旺格）） ──
    // **师断：「日支未土为财星，两次受制无力，局中官星虚浮无根，乙木日元从旺。局中辛金七杀被印化大吉，庚金正官被乙木合绊。
    //   官星被制命主为君王。帝王八字的组成绝不会同常人一样，成就帝王霸业必须经历艰辛的，所以他的周围必须存在敌人。
    //   八字其实就是人生的缩影。此八字如果没有官星忌神怎会格大贵呢？」**
    // 地支之制（未土两次受制）、从旺格待授／待落地；本锚定先锁十神、旬空、干上之合、官杀虚浮与三盘读数。
    @Test
    fun `例十 明崇祯 辛亥庚寅乙未己卯 从旺格 官星虚浮无根 庚金正官被乙木合绊 官星被制命主为君王`() {
        // 崇祯生于万历三十八年十二月（1611-02-06）——先排 1611，排盘表不及则退取最近之辛亥年 1971
        val bazi = listOf(1611, 1971).firstNotNullOfOrNull { y ->
            runCatching {
                chartOf(
                    HeavenlyStem.XIN, EarthlyBranch.HAI,
                    HeavenlyStem.GENG, EarthlyBranch.YIN,
                    HeavenlyStem.YI, EarthlyBranch.WEI,
                    HeavenlyStem.JI, EarthlyBranch.MAO,
                    fromYear = y, toYear = y,
                )
            }.getOrNull()
        } ?: error("辛亥年庚寅月乙未日己卯时：1611、1971 均未找到")
        println("[云博例十] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}")
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        val yb = YunBoCalculator.analyze(bazi, daYun, Gender.MALE)

        // 讲义原注十神：杀 官 日元 才；（辰巳空）
        assertEquals("七杀", tenGodOfStem(HeavenlyStem.YI, bazi.yearPillar.stem).chinese)
        assertEquals("正官", tenGodOfStem(HeavenlyStem.YI, bazi.monthPillar.stem).chinese)
        assertEquals("偏财", tenGodOfStem(HeavenlyStem.YI, bazi.hourPillar.stem).chinese)
        assertEquals("偏财", tenGodOfBranch(HeavenlyStem.YI, bazi.dayPillar.branch).chinese)   // 日支未土为财星
        assertEquals("日柱乙未属甲午旬——旬空辰巳", yb.xunKongNote)

        // 庚金正官被乙木合绊：月干庚—日干乙乙庚相合互绊（合而不化）
        assertTrue(
            yb.ganGuanXi[1].actions.contains("乙庚相合·合化金（二七之合）——命局相邻二干不以化论，相合为互绊"),
        )
        // 局中官星虚浮无根：金（辛、庚）二字皆在天干，四支本气与所藏皆无金
        val jin = yb.wuXing.items.first { it.element == Element.METAL }
        assertEquals(listOf("年干辛", "月干庚"), jin.chars)
        assertTrue(bazi.branches.none { br -> cn.xulun.bazi.model.branchHiddenStems.getValue(br).any { it.element == Element.METAL } })

        // 云博已授部分：寅月木旺——木3（乙、寅、卯）·旺、土2（未·干土）·死、金2·囚、水1（亥）·休、火0，未见太过；阴阳阳2阴6
        assertEquals("月令寅·春（木旺）", yb.wuXing.monthNote)
        assertEquals(listOf(3 to "旺", 0 to "相", 2 to "死", 2 to "囚", 1 to "休"), yb.wuXing.items.map { it.count to it.state.chinese })
        assertTrue(yb.wuXing.shiHeng.isEmpty())
        assertEquals("局中之土：未（干土）——干土者其中藏火，湿土则其中含水", yb.wuXing.tuNote)
        assertEquals(cn.xulun.bazi.model.YunBoYinYangTai.YIN_SHENG_YANG_SHUAI, yb.yinYang.tai)

        // ── 三盘互勘（分歧处即教学点） ──
        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        // 老引擎：身强（扶2.52 对 耗0.64）；子平月劫格成中有败——用神庚（正官）、相神己（偏财），财生官；无特殊格局；
        // 金镖门：身旺官弱·用官配财，清——二家皆取官为用，与师断「官星为忌、被制而格大贵」相反
        assertEquals(cn.xulun.bazi.model.DayStrength.STRONG, strength.verdict)
        assertTrue(
            "老引擎子平：月劫格成中有败，用神庚（正官）、相神己（偏财），财生官，身强",
            old.geJuName == "月劫格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG_ZHONG_BAI &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_GUAN && old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.PIAN_CAI &&
                old.xiangShenRole == "财生官" && old.strength == cn.xulun.bazi.model.DayStrength.STRONG,
        )
        assertEquals(null, teShu)
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.PEI_CAI, jb.quYongWay)
        assertEquals(cn.xulun.bazi.model.DayStrength.STRONG, jb.strength)
        // 第六章·1「甲乙木见辰戌丑未均论财」：日支未为财星（「未土不为甲木之根」）；局中有未而金在——亦以伤食论（伤食克官杀——「官星被制」之所本）
        assertEquals(
            listOf(
                "日支未——辰戌丑未在局中见日元甲乙木均论财（未土不为甲木之根）",
                "日支未（干土）在局中起克金作用——亦以伤食论",
            ),
            yb.muKuNotes,
        )
        // 非阳干生于墓月（乙为阴干）——旺衰不判
        assertEquals("身旺", yb.wangShuai)

        println("[云博例十·云博] ${yb.xunKongNote}｜${yb.yinYang.basis}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}｜${yb.ganGuanXi.map { it.actions }}｜旺化：${yb.huaNotes}｜${yb.wuXing.tuNote}｜${yb.duanYu}")
        println("[云博例十·老引擎·强弱] $strength")
        println("[云博例十·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例十·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例十·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜${jb.ruoJiType}｜旺极=${jb.wangJi}｜${jb.wangJiType}｜身${jb.strength}｜清浊=${jb.qingZhuo}｜用神=${jb.yongShenElement}${jb.yongShenGod}")
    }

    // ── 例十一 · 某老师 戊申 壬戌 戊午 甲寅（第六章·2 阳干生于墓月之例一——讲义原题「例1：某老师」；讲义原注十神：比 才 日元 杀；（子丑空）（身弱用印比）） ──
    // **师断：「戊土日元生于戌月弱，时干甲木克身，此命身弱。」**——讲义首条日主旺衰明文之例。
    // 「身弱用印比」——取用之法待授；本锚定锁墓月弱之判、时干克身、旬空与三盘读数。
    @Test
    fun `例十一 某老师 戊申壬戌戊午甲寅 戊土日元生于戌月弱 时干甲木克身 此命身弱`() {
        val bazi = chartOf(
            HeavenlyStem.WU, EarthlyBranch.SHEN,
            HeavenlyStem.REN, EarthlyBranch.XU,
            HeavenlyStem.WU, EarthlyBranch.WU,
            HeavenlyStem.JIA, EarthlyBranch.YIN,
            fromYear = 1968, toYear = 1968,
        )
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        println("[云博例十一] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}｜${daYun.qiYunText}｜${daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" }}")
        val yb = YunBoCalculator.analyze(bazi, daYun, Gender.MALE)

        // 讲义原注十神：比 才 日元 杀；（子丑空）
        assertEquals("比肩", tenGodOfStem(HeavenlyStem.WU, bazi.yearPillar.stem).chinese)
        assertEquals("偏财", tenGodOfStem(HeavenlyStem.WU, bazi.monthPillar.stem).chinese)
        assertEquals("七杀", tenGodOfStem(HeavenlyStem.WU, bazi.hourPillar.stem).chinese)
        assertEquals("日柱戊午属甲寅旬——旬空子丑", yb.xunKongNote)

        // 云博：阳干生于墓月皆以弱论——戊土生戌月：日主弱（师断「此命身弱」✓）；时干甲木克身——甲克戊·力大
        assertEquals("阳干生于墓月皆以弱论——戊土生戌月（土之墓），月令为墓说明此干的状态为弱：日主弱", yb.wangShuaiNote)
        assertEquals(listOf("甲克戊·力大（同性相克力大）"), yb.ganGuanXi[2].actions)
        // 八字纯阳；戌月土旺——土3·旺、木2·囚、金1·相、火1·休、水1·死：反生为克·土多金埋（局中土3字当令而日主断弱——墓月之律先于字数）
        assertEquals(8, yb.yinYang.yang)
        assertEquals(listOf(2 to "囚", 1 to "休", 3 to "旺", 1 to "相", 1 to "死"), yb.wuXing.items.map { it.count to it.state.chinese })
        assertEquals(listOf("反生为克·土多金埋"), yb.wuXing.shiHeng.map { "${it.type.chinese}·${it.phrase}" })

        // ── 三盘互勘（分歧处即教学点） ──
        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        // 老引擎：强弱「身强」（扶3.03 对 耗0.18）；子平建禄格败格——用神甲（七杀）、相神庚（食神），食神制杀，身强；
        //        特殊格局却判「从印格，取火（日主无有效根）」；金镖门：伤官喜官，身强——二家皆以字数党众判身强，与师断身弱相反
        assertEquals(cn.xulun.bazi.model.DayStrength.STRONG, strength.verdict)
        assertTrue(
            "老引擎子平：建禄格败格，用神甲（七杀）、相神庚（食神），食神制杀，身强",
            old.geJuName == "建禄格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.BAI &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.QI_SHA && old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.SHI_SHEN &&
                old.strength == cn.xulun.bazi.model.DayStrength.STRONG,
        )
        assertTrue("老引擎特殊格局：从印格取火", teShu != null && teShu.name.contains("从印") && teShu.yongShen.first() == Element.FIRE)
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.SHANG_JIAN_GUAN, jb.quYongWay)
        assertEquals(cn.xulun.bazi.model.DayStrength.STRONG, jb.strength)

        println("[云博例十一·云博] ${yb.yinYang.basis}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}｜${yb.wuXing.shiHeng.map { it.phrase }}｜${yb.wuXing.tuNote}｜${yb.ganGuanXi.map { it.actions }}｜旺化：${yb.huaNotes}｜${yb.muKuNotes}｜${yb.duanYu}")

        println("[云博例十一·老引擎·强弱] $strength")
        println("[云博例十一·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例十一·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例十一·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜${jb.ruoJiType}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}｜用神=${jb.yongShenElement}${jb.yongShenGod}")
    }

    // ── 例十二 · 绥凌王姓学生（女） 辛未 戊戌 丙辰 戊子（第六章·2 阳干生于墓月之例二——讲义原题「例2：绥凌王姓学生」；讲义原注十神：财 食 日元 食） ──
    // **师断：「丙火生于戌月弱，月干戊土、日支辰土、时干戊土皆泄身，丙火日元只能从弱。
    //   此命局从弱伤官泄身为用，局中无印大吉，此女学习遥遥领先。」**
    // 从弱格、取用待授；本锚定锁墓月弱之判、泄身之象、旬空与三盘读数。
    @Test
    fun `例十二 绥凌王姓学生 辛未戊戌丙辰戊子 丙火生于戌月弱 土皆泄身只能从弱 局中无印大吉 学习遥遥领先`() {
        val bazi = chartOf(
            HeavenlyStem.XIN, EarthlyBranch.WEI,
            HeavenlyStem.WU, EarthlyBranch.XU,
            HeavenlyStem.BING, EarthlyBranch.CHEN,
            HeavenlyStem.WU, EarthlyBranch.ZI,
            fromYear = 1991, toYear = 1991,
        )
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        println("[云博例十二] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}｜${daYun.qiYunText}｜${daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" }}")
        val yb = YunBoCalculator.analyze(bazi, daYun, Gender.FEMALE)

        // 讲义原注十神：财 食 日元 食；（子丑空）
        assertEquals("正财", tenGodOfStem(HeavenlyStem.BING, bazi.yearPillar.stem).chinese)
        assertEquals("食神", tenGodOfStem(HeavenlyStem.BING, bazi.monthPillar.stem).chinese)
        assertEquals("食神", tenGodOfStem(HeavenlyStem.BING, bazi.hourPillar.stem).chinese)
        assertEquals("日柱丙辰属甲寅旬——旬空子丑（局中时支子空亡）", yb.xunKongNote)
        assertEquals(
            listOf(
                "时支子空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）",
                "空亡之支空则不作用于人（第九章五例1「巳火在出世时是空的，只是在出世的这个旬中空。出旬不空」、第十章二节例2 蒋介石" +
                    "「局中戌土空为吉，戌土填实时泄巳火印星不吉」）；逢流年刑、冲、合后则填实，应与正常的作用关系论（5）——" +
                    "即用神被制凶，反之则吉，忌神被制吉，反之则凶（吉凶不判）；大运支出现空亡不为空（4），" +
                    "唯与局中空亡之时支子相同者则大运支亦空（6）；空亡之支在命局断事时必需考虑（8）——断事之法未授",
            ),
            yb.kongWangNotes,
        )

        // 云博：阳干生于墓月皆以弱论——丙火生戌月：日主弱（师断「丙火生于戌月弱」✓）；
        //       日干丙坐日支辰——丙火生辰土、辰丑藏水泄火（晦火）：丙火被坐下辰土晦伤（即「日支辰土泄身」；第七章·五例2「被坐下丑土晦伤」）；
        //       月干、时干戊土——丙生戊·力大；土5字当令——亢乘·土旺无木；局中无印（木0字）
        assertEquals("阳干生于墓月皆以弱论——丙火生戌月（火之墓），月令为墓说明此干的状态为弱：日主弱", yb.wangShuaiNote)
        assertEquals(listOf("日干丙坐日支辰——丙火生辰土，辰丑土之中藏水、泄火（晦火），丙火被坐下辰土晦伤"), yb.huaNotes)
        assertEquals(listOf("年支未", "月干戊", "月支戌", "日支辰", "时干戊"), yb.wuXing.items.first { it.element == Element.EARTH }.chars)
        assertEquals(listOf("丙生戊·力大（同性相生力大）"), yb.ganGuanXi[1].actions)
        assertEquals(listOf("丙生戊·力大（同性相生力大）"), yb.ganGuanXi[2].actions)
        // 土5字当令：反生为克·土多金埋（土5字·旺，金1字·相）＋亢乘·土旺无木；局中无印（木0字）
        assertEquals(listOf("反生为克·土多金埋", "亢乘·土旺无木·亢极易折"), yb.wuXing.shiHeng.map { "${it.type.chinese}·${it.phrase}" })
        assertEquals(0, yb.wuXing.items.first { it.element == Element.WOOD }.count)
        println("[云博例十二·云博] ${yb.yinYang.basis}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}｜${yb.wuXing.shiHeng.map { it.detail }}｜${yb.wuXing.tuNote}｜${yb.ganGuanXi.map { it.actions }}｜${yb.muKuNotes}｜${yb.duanYu}")

        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        // 三盘同向：老引擎强弱「身弱（扶0 对 耗5.13）」；子平食神格成格——用神戊（食神）、相神辛（正财），食神生财；
        //            特殊格局「从儿格，取土→金→水」（日主无有效根，弃命从土金水）；金镖门「弱极·微浮，食伤独旺·从儿，用神食神（土），清」
        //            ——皆与师断「从弱、伤官（食伤）泄身为用」同向
        assertEquals(cn.xulun.bazi.model.DayStrength.WEAK, strength.verdict)
        assertTrue(
            "老引擎子平：食神格成格，用神戊（食神）、相神辛（正财），食神生财，身弱",
            old.geJuName == "食神格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.SHI_SHEN && old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_CAI &&
                old.xiangShenRole == "食神生财" && old.strength == cn.xulun.bazi.model.DayStrength.WEAK,
        )
        assertTrue(
            "老引擎特殊格局：从儿格取土金水",
            teShu != null && teShu.name.contains("从儿") && teShu.yongShen.first() == Element.EARTH,
        )
        assertEquals(cn.xulun.bazi.model.YunBoYinYangTai.YANG_SHENG_YIN_SHUAI, yb.yinYang.tai)
        assertTrue(jb.ruoJi && jb.ruoJiType == cn.xulun.bazi.model.JinBiaoRuoJiType.WEI_FU)
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.SUI_SHI, jb.quYongWay)
        assertEquals(Element.EARTH, jb.yongShenElement)
        println("[云博例十二·老引擎·强弱] $strength")
        println("[云博例十二·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例十二·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例十二·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜${jb.ruoJiType}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}｜用神=${jb.yongShenElement}${jb.yongShenGod}")
    }

    // ── 例十三 · 乾 庚戌 甲申 戊辰 戊午（第六章·3 坐支墓之例；讲义原注十神：食 杀 日元 比；（戌亥空）（身弱用印比）） ──
    // **师断：「戊土日元生于申月弱，时支午火受伤一次可生戊土比肩，身弱不从。局中戌土，戊土，午火为用神。身弱用印比。
    //   其中辰土在局中即论土又论水。」**
    // 「生申月弱」之法（非墓月）、「午火受伤一次」（午戌半合——待落地）、取用待授；本锚定锁十神、旬空、辰之双重意义与三盘读数。
    @Test
    fun `例十三 乾 庚戌甲申戊辰戊午 戊土日元生于申月弱 时支午火受伤一次可生戊土比肩 身弱不从 辰土即论土又论水`() {
        val bazi = chartOf(
            HeavenlyStem.GENG, EarthlyBranch.XU,
            HeavenlyStem.JIA, EarthlyBranch.SHEN,
            HeavenlyStem.WU, EarthlyBranch.CHEN,
            HeavenlyStem.WU, EarthlyBranch.WU,
            fromYear = 1970, toYear = 1970,
        )
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        println("[云博例十三] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}｜${daYun.qiYunText}｜${daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" }}")
        val yb = YunBoCalculator.analyze(bazi, daYun, Gender.MALE)

        // 讲义原注十神：食 杀 日元 比；（戌亥空）
        assertEquals("食神", tenGodOfStem(HeavenlyStem.WU, bazi.yearPillar.stem).chinese)
        assertEquals("七杀", tenGodOfStem(HeavenlyStem.WU, bazi.monthPillar.stem).chinese)
        assertEquals("比肩", tenGodOfStem(HeavenlyStem.WU, bazi.hourPillar.stem).chinese)
        // 第十章四节·一（一）1「空亡在年支出现不为空，年支为太岁……太岁不能空，不以空亡而论」——年支戌不以空亡论，其藏火克月支申照计
        assertEquals("日柱戊辰属甲子旬——旬空戌亥", yb.xunKongNote)
        assertEquals(
            listOf("年支戌虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"),
            yb.kongWangNotes,
        )
        assertEquals("受制一次", yb.zhiLiDu.first { it.label == "月支申" }.zhiZhi)

        // 云博已授部分：戊辰日——坐支辰非戊之墓（墓在戌）；第七章·一：戊土生申月（食伤）本以弱论，月支申为年支戌所克一次
        // （未戌藏火克金）——月令不帮扶而受制，日主无坐下强根（辰丑之于戊己土不为根），仍以弱论（师断「戊土日元生于申月弱」✓）；
        // 「辰土在局中即论土又论水」；年支戌——未戌土为戊己土之根；八字纯阳；申月金旺——土4·休、金2·旺、木1·死、火1·囚、水0·相；
        // 天干：年干庚—月干甲甲庚相冲（甲之木力弱减力大）、庚克甲·力大；月干甲—日干戊甲克戊·力大（杀克身）；日时干戊戊比和
        assertEquals("身弱", yb.wangShuai)
        assertEquals("时支午为日支辰所泄——「午火受伤一次」", 1, yb.zhiLiDu.first { it.label == "时支午" }.zhi)
        assertEquals(
            listOf(
                "日支辰——辰丑土在命局中不帮扶戊己土：启水作用时论财、启土作用时论比劫（视命局而定——判法待师示）；辰又即论土又论水；在大运流年上有时亦会帮助戊己土",
                "年支戌——未戌土是戊己土的根，能帮扶戊己土",
            ),
            yb.muKuNotes,
        )
        assertEquals(cn.xulun.bazi.model.YunBoYinYangTai.YANG_JI, yb.yinYang.tai)
        assertEquals(listOf(1 to "死", 1 to "囚", 4 to "休", 2 to "旺", 0 to "相"), yb.wuXing.items.map { it.count to it.state.chinese })
        // 木1字（甲）克土4字·休——被克者三倍于克者而季令不弱：反克·土重木折
        assertEquals(listOf("反克·土重木折"), yb.wuXing.shiHeng.map { "${it.type.chinese}·${it.phrase}" })
        assertEquals("甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（甲之木力弱，减力大）", yb.ganGuanXi[0].actions.first { it.contains("相冲") })
        // 月干甲克日干戊——然土4字三倍于木而季令不弱：土旺反克甲（与五行「土重木折」呼应）
        assertEquals(listOf("甲克戊，土旺反克甲·力大（同性相克力大）"), yb.ganGuanXi[1].actions)
        println("[云博例十三·云博] ${yb.yinYang.basis}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}｜${yb.wuXing.tuNote}｜${yb.ganGuanXi.map { it.actions }}｜旺化：${yb.huaNotes}｜${yb.muKuNotes}｜${yb.duanYu}")

        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        // 老引擎：强弱「身强」（扶3.10 对 耗1.49）；子平食神格成格——用神庚（食神）、相神甲（七杀），食神带杀（弃食就杀印），身中和；无特殊格局；
        // 金镖门：身旺食伤生财·用神财星（偏财·水），身强，半浊半清——二家皆判身不弱，与师断身弱相反（与例十一同型）
        assertEquals(cn.xulun.bazi.model.DayStrength.STRONG, strength.verdict)
        assertTrue(
            "老引擎子平：食神格成格，用神庚（食神）、相神甲（七杀），食神带杀",
            old.geJuName == "食神格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.SHI_SHEN && old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.QI_SHA &&
                old.strength == cn.xulun.bazi.model.DayStrength.BALANCED,
        )
        assertEquals(null, teShu)
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.SHI_CAI_YONG_CAI, jb.quYongWay)
        assertEquals(cn.xulun.bazi.model.DayStrength.STRONG, jb.strength)
        assertEquals(Element.WATER, jb.yongShenElement)
        println("[云博例十三·老引擎·强弱] $strength")
        println("[云博例十三·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例十三·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例十三·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜${jb.ruoJiType}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}｜用神=${jb.yongShenElement}${jb.yongShenGod}")
    }

    // ── 例十四 · 乾 戊寅 丁巳 戊辰 乙卯（第六章·4 辰丑土之例一——讲义原题「例1：乾」；讲义原注十神：比 印 日元 官；（戌亥空）（身旺用财官伤）） ──
    // **师断：「戊土日元生于巳月旺，年支寅木又生月令巳火，戊土日元旺。辰土坐下不帮日元戊土泄身为用，
    //   辰土之中藏水晦巳火，辰土亦为戊土之偏财，此命有外遇。」**
    @Test
    fun `例十四 乾 戊寅丁巳戊辰乙卯 戊土日元生于巳月旺 辰土坐下不帮日元 此命有外遇`() {
        val bazi = chartOf(
            HeavenlyStem.WU, EarthlyBranch.YIN,
            HeavenlyStem.DING, EarthlyBranch.SI,
            HeavenlyStem.WU, EarthlyBranch.CHEN,
            HeavenlyStem.YI, EarthlyBranch.MAO,
            fromYear = 1998, toYear = 1998,
        )
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        println("[云博例十四] 排盘 ${bazi.birthDateTime} ${bazi.fullBazi}｜${daYun.qiYunText}｜${daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" }}")
        val yb = YunBoCalculator.analyze(bazi, daYun, Gender.MALE)

        // 讲义原注十神：比 印 日元 官；（戌亥空）
        assertEquals("比肩", tenGodOfStem(HeavenlyStem.WU, bazi.yearPillar.stem).chinese)
        assertEquals("正印", tenGodOfStem(HeavenlyStem.WU, bazi.monthPillar.stem).chinese)
        assertEquals("正官", tenGodOfStem(HeavenlyStem.WU, bazi.hourPillar.stem).chinese)
        assertEquals("日柱戊辰属甲子旬——旬空戌亥", yb.xunKongNote)

        // 云博已授部分：第七章·二·4——戊土生巳月（印），月令巳在局中不受制（寅、卯生巳；巳生辰为泄不计受制）——日干以旺论，
        // 与师断「戊土日元旺」同向；年支寅生月支巳（寅巳在命局中相见论生）；辰丑土不帮扶戊己土——「辰土坐下不帮日元戊土」；阴阳阳4阴4平衡
        assertEquals("身旺", yb.wangShuai)
        assertEquals(
            listOf("日支辰——辰丑土在命局中不帮扶戊己土：启水作用时论财、启土作用时论比劫（视命局而定——判法待师示）；辰又即论土又论水；在大运流年上有时亦会帮助戊己土"),
            yb.muKuNotes,
        )
        assertEquals(4, yb.yinYang.yang)
        assertEquals(4, yb.yinYang.yin)
        assertEquals(listOf(3 to "休", 2 to "旺", 3 to "相", 0 to "死", 0 to "囚"), yb.wuXing.items.map { it.count to it.state.chinese })
        assertTrue(yb.wuXing.shiHeng.isEmpty())
        assertEquals(listOf("丁生戊·力小（异性相生力小）"), yb.ganGuanXi[0].actions)
        assertEquals(listOf("丁生戊·力小（异性相生力小）"), yb.ganGuanXi[1].actions)
        assertEquals(listOf("乙克戊·力小（异性相克力小）"), yb.ganGuanXi[2].actions)
        // 辰中所藏癸水——对戊为正财（师曰「辰土亦为戊土之偏财」，以财论）
        assertEquals("正财", tenGodOfStem(HeavenlyStem.WU, HeavenlyStem.GUI).chinese)
        println("[云博例十四·云博] ${yb.yinYang.basis}｜${yb.wuXing.items.map { "${it.element.chinese}${it.count}字·${it.state.chinese}" }}｜${yb.wuXing.tuNote}｜${yb.ganGuanXi.map { it.actions }}｜${yb.wangShuai}｜${yb.wangShuaiNote}｜${yb.muKuNotes}｜${yb.duanYu}")

        val old = YongShenCalculator.analyze(bazi)
        val strength = StrengthEngine.analyze(bazi)
        val teShu = TeShuGeJuCalculator.analyze(bazi)
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        // 三盘同向：老引擎强弱「身强」（扶5.88 对 耗0.46）；子平偏印格成格——用神丙（偏印·月支本气）、相神乙（正官），杀印相生，身强；
        //            特殊格局「木火土三气成象」；金镖门「身旺官弱·用官配财，身强，半浊半清，用神正官（木）」——皆与师断「戊土日元旺」同向
        assertEquals(cn.xulun.bazi.model.DayStrength.STRONG, strength.verdict)
        assertTrue(
            "老引擎子平：偏印格成格，用神丙（偏印）、相神乙（正官），杀印相生，身强",
            old.geJuName == "偏印格" && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.PIAN_YIN && old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_GUAN &&
                old.xiangShenRole == "杀印相生" && old.strength == cn.xulun.bazi.model.DayStrength.STRONG,
        )
        assertTrue(teShu?.kind == cn.xulun.bazi.model.TeShuKind.SAN_QI)
        assertEquals(cn.xulun.bazi.model.JinBiaoQuYongWay.PEI_CAI, jb.quYongWay)
        assertEquals(cn.xulun.bazi.model.DayStrength.STRONG, jb.strength)
        println("[云博例十四·老引擎·强弱] $strength")
        println("[云博例十四·老引擎·子平] ${old.geJuName}｜${old.chengBai}｜用神=${old.yongShen}｜相神=${old.xiangShen}｜${old.xiangShenRole}｜身${old.strength}")
        println("[云博例十四·老引擎·特殊格局] $teShu｜${teShu?.basis}")
        println("[云博例十四·金镖门] 取用=${jb.quYongWay}｜弱极=${jb.ruoJi}｜${jb.ruoJiType}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}｜用神=${jb.yongShenElement}${jb.yongShenGod}")
    }

    // ── 第六章、第七章诸例·集中锚定（讲义未附出生时刻——以真实历法反推同柱之时；列三盘读数） ──
    //
    // | 例 | 四柱 | 师断 | 引擎旺衰 |
    // | 例十五 上集镇战某 | 癸丑 甲寅 己丑 甲子 | 从弱格（己土日元从弱）；日支丑二次受制，此命克兄弟 | 身弱 |
    // | 例十六 郑孝胥 | 庚申 庚辰 丙午 戊戌 | 身弱格（丙火日元弱不从） | 身弱 |
    // | 例十七 上集张某 | 戊午 庚申 丁巳 甲辰 | 「为身旺格」（讲义又标从弱格——疑） | 身旺（丁火坐巳为根又有甲木生） |
    // | 例十八 绥凌县乔某 | 丙辰 戊寅 庚戌 戊寅 | 庚金旺（身旺用财官伤） | 身旺（月令空亡以年支为令） |
    // | 例十九 冯玉祥 | 壬午 庚戌 己酉 庚午 | 从旺格 | 身旺 |
    // | 例二十 王市长 | 己亥 丁丑 丁未 壬寅 | 身弱用印比 | 身弱 |
    // | 例二十一 梅兰芳 | 甲午 甲戌 丁酉 癸卯 | 从旺格（偏旺） | 身弱（令戌为甲克而得午合绊之生，净受伤0——与师断不合） |
    // | 第七章首例（《四柱预测学》） | 甲午 戊辰 戊申 丁巳 | 身弱格 | 身弱 |
    // | 第七章例一 | 庚子 癸未 戊寅 壬子 | 戊土属旺 | 身旺 |
    // | 第七章例二（《算命一百法》） | 辛丑 癸巳 丙子 丁酉 | 身弱用比（月令巳火三次受制却不从弱） | 身弱 |
    // | 第七章例三 | 庚戌 乙酉 己未 辛未 | 属身旺 | 身旺（日支未为己土之根，不受制） |
    // | 第七章例四（山西盂县） | 癸卯 乙丑 辛巳 丁酉 | 身弱命（月令两次受伤） | 身弱 |
    // | 第七章例五（山西盂县孙家庄） | 辛未 壬辰 乙亥 己卯 | 身弱格（「辰土在局中不受制」） | 身弱（引擎计辰未刑一次——与师断之数不合，待师示） |
    // | 第七章例六 | 丁巳 癸卯 壬申 庚子 | 身弱格（壬水生于卯月弱） | 身弱 |
    // | 第七章例七（《八字预测真踪》） | 甲申 辛未 戊寅 甲寅 | 戊土日元身旺 | 身旺 |
    // | 第七章例八（易友张洪英提供） | 壬寅 辛亥 乙丑 辛巳 | 身旺格（月令亥水空亡，以年支寅木为令） | 身旺 |
    // | 第七章例九 | 丁巳 壬子 丙寅 己亥 | 应为身弱 | 身弱 |
    // | 三例1（坤） | 乙卯 乙酉 庚辰 戊寅 | 身弱用辰土 | 身弱 |
    // | 三例2（乾） | 己巳 辛未 辛卯 戊子 | 从弱格 | 身弱 |
    // | 四例1 绥凌孙某 | 己酉 庚午 甲子 丁卯 | 从弱（日支子水二次受伤，印比皆伤） | 身弱 |
    // | 五例1（乾） | 丙申 乙未 辛丑 癸巳 | 从弱格（辛金生于未月弱） | 身弱 |
    // | 五例2 上集康某 | 己巳 戊辰 庚寅 丁丑 | 从强格（庚金日元生于辰月旺） | 身旺 |
    // | 六例1（乾） | 丙辰 壬辰 甲寅 乙亥 | 甲木日元旺（坐下寅木强根） | 身旺 |
    // | 六例2（乾） | 丁丑 癸丑 甲子 甲子 | 身弱用印比 | 身弱 |
    // | 六例3（乾） | 甲寅 丁卯 己酉 庚午 | 己土反旺（月干丁火旺化官生身） | 身旺（原「身弱」——同式三例二弱一旺，从众、与师断不合；2027-01-02 同盘重出于第十一章四节 六 无子例 续例 绥凌梁某后，以「代令而化官生身者以旺论」转合；锚点见「云博案例锚点续五」） |
    // | 七例1 某中学生 | 乙丑 戊子 癸未 乙卯 | 身弱用比劫，并非从弱格 | 身弱 |
    // | 七例2 绥凌县毛某 | 辛亥 癸巳 己酉 戊辰 | 从弱（月令巳火三次受制无力） | 身弱 |
    // | 七例3 上集镇庄某 | 戊寅 壬戌 辛丑 戊子 | 弱而不从弱（日支丑二次受伤，制神受伤则应有生身之力） | 身弱 |
    // | 七例4（王庆提供） | 癸丑 辛酉 乙丑 丁亥 | 身弱用印比（非从弱） | 身弱 |
    // | 七例5（乾） | 乙卯 癸未 乙卯 壬午 | 乙木日元反旺 | 身旺 |
    // | 八例（坤） | 壬寅 甲辰 乙未 丁亥 | 乙木日元太旺必从旺 | 身旺 |
    // | 九例 天生哑子 | 戊申 庚申 庚申 甲申 | 从旺格 | 身旺 |
    // | 第八章例一（乾） | 癸巳 甲子 丁酉 甲辰 | 身弱用印比 | 身弱 |
    // | 第八章例二 王市长 | 己亥 丁丑 丁未 壬寅 | 身弱用印比（未土为丁火强根为用） | 身弱 |
    // | 第八章二例一 北京鹏某 | 甲寅 己巳 丙子 庚寅 | 身旺用财官伤（讲义标从旺格） | 身旺 |
    // | 第八章二例二 医院田某 | 戊申 癸亥 甲午 丁卯 | 身旺用财官伤 | 身旺 |
    // | 第八章三例一 河北王某 | 戊申 丁巳 辛丑 庚寅 | 从强格（辛金日元生于申年旺） | 身旺 |
    // | 第八章三例二 易友提供 | 己未 丙寅 庚申 癸未 | 从弱格（日支申金二次受伤无力帮身） | 身弱 |
    // | 第八章四例一 上集镇张某 | 癸未 戊午 丙辰 庚寅 | 从弱格（寅木为局中最大的忌神） | 身弱 |
    // | 第八章四例二 上集镇章某 | 甲辰 癸酉 戊辰 壬子 | 从弱格（辰土不帮戊土） | 身弱 |
    // | 第八章四例三 古代刘中堂 | 甲子 丙寅 己丑 甲子 | 身弱（有月干丙火化官生身；讲义标从弱格） | 身弱 |
    // | 第八章四例四 上集镇王某 | 壬子 壬寅 辛卯 庚寅 | 从弱格（时干庚金虚浮无根帮身力弱） | 身弱 |
    // | 第八章五例 易友提供 | 丁酉 甲辰 丙寅 乙未 | 讲义标身弱格，文曰「反旺必从」（月令辰土三次受制已无力） | 身旺（月令不帮扶而三次受伤——日元反旺） |
    // | 第八章六例一 上集镇占某 | 癸丑 甲寅 己丑 甲子 | 从弱格（丑为湿土不帮己土，全局皆为用神——格局不高） | 身弱 |
    // | 第九章例一 上集镇陈某 | 丙戌 庚子 壬申 壬寅 | 身旺用财官伤 | 身旺 |
    // | 第九章二例二 《滴天髓》命例 | 乙亥 戊寅 丙子 甲午 | 从强格 | 身旺（从强格·从印） |
    // | 第十章一例一 高官林某 | 丁未 辛亥 庚寅 己卯 | 从弱格 | 身弱（从弱格·从财） |
    // | 第十章一例二 河北董某 | 甲辰 己巳 庚申 丙戌 | 讲义标从弱格，文曰「综合分析庚金日元旺」 | 身旺 |
    // | 第十章二例一 蔡成勋命造 | 壬申 庚戌 乙卯 乙酉 | 从弱格 | 身弱（从弱格·从官杀） |
    // | 第十章二例二 《滴天髓》命例 | 丙申 庚寅 庚申 辛巳 | 身旺不从用财官 | 身旺 |
    // | 第十章二例三 | 戊戌 丙辰 壬申 甲辰 | 身旺用官伤 | 身旺（墓月弱之例外） |
    // | 第十章三例一 绥凌庄某 | 甲寅 戊辰 丙申 庚寅 | 身旺用财官伤 | 身旺 |
    // | 第十章二节例一 北京姜某 | 庚寅 丙戌 戊子 癸丑 | 身弱用印比 | 身弱 |
    // | 第十章二节例二 蒋介石 | 丁亥 庚戌 己巳 庚午 | 身弱用印比 | 身弱 |
    // | 第十章二节例三 | 癸丑 丁巳 庚申 庚辰 | 身旺格 | 身旺 |
    // | 第十章二节二例一 绥凌高某 | 壬寅 戊申 己丑 甲子 | 从弱格 | 身弱 |
    @Test
    fun `第六章第七章诸例 真实历法排盘 旬空 旺衰与地支作用 三盘读数`() {
        class C(
            val tag: String, val p: Array<String>, val gender: Gender, val from: Int, val to: Int,
            val shi: String, val wang: String, val kong: String,
        )
        fun s(c: String) = HeavenlyStem.entries.first { it.chinese == c }
        fun b(c: String) = EarthlyBranch.entries.first { it.chinese == c }
        val M = Gender.MALE
        val F = Gender.FEMALE
        val cases = listOf(
            C("例十五 上集镇战某", arrayOf("癸", "丑", "甲", "寅", "己", "丑", "甲", "子"), M, 1973, 1973, "从弱格；日支丑二次受制，此命克兄弟", "身弱", "午未"),
            C("例十六 郑孝胥", arrayOf("庚", "申", "庚", "辰", "丙", "午", "戊", "戌"), M, 1860, 1860, "身弱格（丙火日元弱不从）", "身弱", "寅卯"),
            // 例十七：讲义注「午未空」，而丁巳日在甲寅旬、旬空子丑——与讲义不合，待师示（此处锚定引擎之旬空）
            // 第十一章一节·父母 二、例2「绥凌张某」＝此盘同盘重出（第三次，2026-12-28 到）——讲义首列大运「辛酉 壬戌 癸亥 甲子 乙丑」，顺排，与此锚（男）合；新锚见「云博案例锚点续二」
            // 第十一章三节·婚姻 四、结婚应期例 2）乾造＝同盘重出（第四次，2026-12-29 到）——**讲义前后两断相反**：前三见皆曰「丁火坐巳为根又有甲木生为身旺格」（与此行同），
            //   今曰「（从弱格）」「丁火日元生于申月弱……丁火日元从弱」——从今文计，旺衰、格局皆改计不合（见 YunBoCalculatorTest 旺弱核对、格局核对之「不合」）；此行仍从例十七之文
            C("例十七 上集张某（三节四之例2 重出曰从弱——今文计不合）", arrayOf("戊", "午", "庚", "申", "丁", "巳", "甲", "辰"), M, 1978, 1978, "身旺格", "身旺", "子丑"),
            C("例十九 冯玉祥", arrayOf("壬", "午", "庚", "戌", "己", "酉", "庚", "午"), M, 1882, 1882, "从旺格", "身旺", "寅卯"),
            // 例二十 王市长＝第八章例二＝第十章四节·三 干支学说例1（2026-12-25 重出，讲义附大运「戊寅 己卯 庚辰 辛巳 壬午」顺排）：坤造——前二例初到时讲义未列大运，锚作男，今从讲义改女
            C("例二十 王市长", arrayOf("己", "亥", "丁", "丑", "丁", "未", "壬", "寅"), F, 1959, 1960, "身弱用印比", "身弱", "寅卯"),
            C("例二十一 梅兰芳", arrayOf("甲", "午", "甲", "戌", "丁", "酉", "癸", "卯"), M, 1894, 1894, "从旺格（偏旺）", "身弱", "辰巳"),
            C("第七章首例", arrayOf("甲", "午", "戊", "辰", "戊", "申", "丁", "巳"), M, 1954, 1954, "身弱格（戊土生于辰月弱）", "身弱", "寅卯"),
            C("第七章例一", arrayOf("庚", "子", "癸", "未", "戊", "寅", "壬", "子"), M, 1900, 2020, "戊土属旺", "身旺", "申酉"),
            C("第七章例二", arrayOf("辛", "丑", "癸", "巳", "丙", "子", "丁", "酉"), M, 1900, 2021, "身弱用比（月令巳火三次受制）", "身弱", "申酉"),
            C("第七章例三", arrayOf("庚", "戌", "乙", "酉", "己", "未", "辛", "未"), F, 1900, 2020, "属身旺（月令酉金两次受制）", "身旺", "子丑"),
            C("第七章例四", arrayOf("癸", "卯", "乙", "丑", "辛", "巳", "丁", "酉"), F, 1900, 2023, "身弱命（月令两次受伤）", "身弱", "申酉"),
            C("第七章例五", arrayOf("辛", "未", "壬", "辰", "乙", "亥", "己", "卯"), F, 1991, 1991, "身弱格（辰土在局中不受制）", "身弱", "申酉"),
            C("第七章例六", arrayOf("丁", "巳", "癸", "卯", "壬", "申", "庚", "子"), F, 1977, 1977, "身弱格（壬水生于卯月弱）", "身弱", "戌亥"),
            C("第七章例七", arrayOf("甲", "申", "辛", "未", "戊", "寅", "甲", "寅"), F, 1944, 1944, "戊土日元身旺", "身旺", "申酉"),
            C("第七章例八", arrayOf("壬", "寅", "辛", "亥", "乙", "丑", "辛", "巳"), M, 1962, 1962, "身旺格（月令亥水空亡，以年支寅木为令）", "身旺", "戌亥"),
            C("第七章例九", arrayOf("丁", "巳", "壬", "子", "丙", "寅", "己", "亥"), M, 1977, 1978, "应为身弱", "身弱", "戌亥"),
            C("三例1", arrayOf("乙", "卯", "乙", "酉", "庚", "辰", "戊", "寅"), F, 1975, 1975, "身弱用辰土", "身弱", "申酉"),
            C("三例2", arrayOf("己", "巳", "辛", "未", "辛", "卯", "戊", "子"), M, 1989, 1989, "从弱格", "身弱", "午未"),
            C("四例1 绥凌孙某", arrayOf("己", "酉", "庚", "午", "甲", "子", "丁", "卯"), M, 1909, 1969, "从弱（日支二次受伤，印比皆伤）", "身弱", "戌亥"),
            C("五例1", arrayOf("丙", "申", "乙", "未", "辛", "丑", "癸", "巳"), M, 1956, 1956, "从弱格", "身弱", "辰巳"),
            C("五例2 上集康某", arrayOf("己", "巳", "戊", "辰", "庚", "寅", "丁", "丑"), M, 1929, 1929, "从强格（庚金日元生于辰月旺）", "身旺", "午未"),
            C("六例1", arrayOf("丙", "辰", "壬", "辰", "甲", "寅", "乙", "亥"), M, 1976, 1976, "甲木日元旺", "身旺", "子丑"),
            C("六例2", arrayOf("丁", "丑", "癸", "丑", "甲", "子", "甲", "子"), M, 1937, 1997, "身弱用印比", "身弱", "戌亥"),
            // 六例3（＝第十一章四节·六 无子例 续例 绥凌梁某，同盘重出第二次）：原记「身弱」（引擎从众以弱论、与师断不合——不合之数曾计九）；
            //   2027-01-02 同盘重出后以「代令而化官生身者以旺论」转合——不合之数自此八
            C("六例3", arrayOf("甲", "寅", "丁", "卯", "己", "酉", "庚", "午"), M, 1974, 1974, "己土反旺", "身旺", "寅卯"),
            C("七例1 某中学生", arrayOf("乙", "丑", "戊", "子", "癸", "未", "乙", "卯"), M, 1985, 1985, "身弱用比劫，并非从弱格", "身弱", "申酉"),
            C("七例2 绥凌县毛某", arrayOf("辛", "亥", "癸", "巳", "己", "酉", "戊", "辰"), M, 1971, 1971, "从弱（月令巳火三次受制无力）", "身弱", "寅卯"),
            C("七例3 上集镇庄某", arrayOf("戊", "寅", "壬", "戌", "辛", "丑", "戊", "子"), M, 1998, 1998, "弱而不从弱", "身弱", "辰巳"),
            C("七例4", arrayOf("癸", "丑", "辛", "酉", "乙", "丑", "丁", "亥"), F, 1973, 1973, "身弱用印比", "身弱", "戌亥"),
            C("七例5", arrayOf("乙", "卯", "癸", "未", "乙", "卯", "壬", "午"), M, 1975, 1975, "乙木日元反旺", "身旺", "子丑"),
            C("八例", arrayOf("壬", "寅", "甲", "辰", "乙", "未", "丁", "亥"), F, 1962, 1962, "乙木日元太旺必从旺", "身旺", "辰巳"),
            C("九例 天生哑子", arrayOf("戊", "申", "庚", "申", "庚", "申", "甲", "申"), M, 1968, 1968, "从旺格", "身旺", "子丑"),
            // 第八章例一——第十章四节一例三「湖南毛某」同盘重出（2026-12-25）：丙辰年 1976 在丙辰运中，生年自 1953（初到时反推之占位）改取 1893；同盘不另计核对数
            C("第八章例一（四节一例三 湖南毛某 同盘重出）", arrayOf("癸", "巳", "甲", "子", "丁", "酉", "甲", "辰"), M, 1893, 1893, "身弱用印比", "身弱", "辰巳"),
            C("第八章二例一 北京鹏某", arrayOf("甲", "寅", "己", "巳", "丙", "子", "庚", "寅"), F, 1974, 1974, "身旺用财官伤", "身旺", "申酉"),
            C("第八章二例二 医院田某", arrayOf("戊", "申", "癸", "亥", "甲", "午", "丁", "卯"), F, 1968, 1968, "身旺用财官伤", "身旺", "辰巳"),
            // 第八章三例一——第十一章一节·父母 四、命中有二母 例2「例2：坤、」同盘重出（2026-12-28 到）：据师题「坤」（文称「养母对她很好」）改锚女；
            //   然前例所列大运「戊午 己未 庚申 辛酉 壬戌」为顺排、师断「辛酉大运，辛巳年」唯阳年男可锚——乾坤请师核；乾造读数见「云博案例锚点续二」
            C("第八章三例一 河北王某", arrayOf("戊", "申", "丁", "巳", "辛", "丑", "庚", "寅"), F, 1968, 1968, "从强格", "身旺", "辰巳"),
            // 第十一章一节·父母 二、父母官灾 例1「乾、」＝此盘同盘重出（2026-12-28 到）——前未标乾坤、初锚误以坤论，据师题「乾」改锚男（阴年生男逆排——
            //   与讲义所列大运乙丑 甲子 癸亥 壬戌 辛酉合）；锚点见「云博案例锚点续二」
            C("第八章三例二", arrayOf("己", "未", "丙", "寅", "庚", "申", "癸", "未"), M, 1979, 1979, "从弱格", "身弱", "子丑"),
            // 八章四例一（＝第九章二例1、十章三节一例 同盘）——「时支寅木印星生于午月弱又被庚金克制，而且不生日元丙火」：格局原不合，2026-12-28 据三例2 之基线转合（从弱格·从食伤（从儿））
            C("第八章四例一 上集镇张某", arrayOf("癸", "未", "戊", "午", "丙", "辰", "庚", "寅"), M, 2003, 2003, "从弱格", "身弱", "子丑"),
            C("第八章四例二 上集镇章某", arrayOf("甲", "辰", "癸", "酉", "戊", "辰", "壬", "子"), M, 1964, 1964, "从弱格", "身弱", "戌亥"),
            C("第八章四例三 古代刘中堂", arrayOf("甲", "子", "丙", "寅", "己", "丑", "甲", "子"), M, 1504, 1804, "身弱（化官生身）", "身弱", "午未"),
            // 四例四（上集镇王某）——第十一章一节·父母 五、父母病伤 例1「例1：乾、」同盘重出（第三次，2026-12-28 到）：前未标乾坤、初锚以男，与师题「乾」合
            C("第八章四例四 上集镇王某", arrayOf("壬", "子", "壬", "寅", "辛", "卯", "庚", "寅"), M, 1972, 1972, "从弱格", "身弱", "午未"),
            C("第八章五例", arrayOf("丁", "酉", "甲", "辰", "丙", "寅", "乙", "未"), F, 1957, 1957, "反旺必从（讲义标身弱格）", "身旺", "戌亥"),
            C("第八章六例一 上集镇占某", arrayOf("癸", "丑", "甲", "寅", "己", "丑", "甲", "子"), M, 1973, 1973, "从弱格", "身弱", "午未"),
            C("第九章例一 上集镇陈某", arrayOf("丙", "戌", "庚", "子", "壬", "申", "壬", "寅"), M, 1946, 1946, "身旺用财官伤", "身旺", "戌亥"),
            C("第九章二例二 滴天髓", arrayOf("乙", "亥", "戊", "寅", "丙", "子", "甲", "午"), M, 1935, 1995, "从强格", "身旺", "申酉"),
            C("第十章一例一 高官林某（林彪）", arrayOf("丁", "未", "辛", "亥", "庚", "寅", "己", "卯"), M, 1907, 1907, "从弱格", "身弱", "午未"),
            // 十章一例二（河北董某）——第十一章一节·父母 五、父母病伤 例2「例2：乾、」同盘重出（2026-12-28 到）：前未标乾坤、初锚以男，与师题「乾」合；
            //   旺衰仍合（前例文曰「综合分析庚金日元旺」）；格局改计不合——今师曰「此命从弱格易判」（标两见皆作「从弱格」），引擎作身旺格（扶抑）
            C("第十章一例二 河北董某", arrayOf("甲", "辰", "己", "巳", "庚", "申", "丙", "戌"), M, 1964, 2024, "综合分析庚金日元旺", "身旺", "子丑"),
            C("第十章二例一 蔡成勋", arrayOf("壬", "申", "庚", "戌", "乙", "卯", "乙", "酉"), M, 1932, 1932, "从弱格", "身弱", "子丑"),
            C("第十章二例二 滴天髓", arrayOf("丙", "申", "庚", "寅", "庚", "申", "辛", "巳"), M, 1956, 1956, "身旺不从用财官", "身旺", "子丑"),
            C("第十章二例三", arrayOf("戊", "戌", "丙", "辰", "壬", "申", "甲", "辰"), M, 1958, 1958, "身旺用官伤", "身旺", "戌亥"),
            C("第十章三例一 绥凌庄某", arrayOf("甲", "寅", "戊", "辰", "丙", "申", "庚", "寅"), M, 1974, 1974, "身旺用财官伤", "身旺", "辰巳"),
            C("第十章二节例一 北京姜某", arrayOf("庚", "寅", "丙", "戌", "戊", "子", "癸", "丑"), M, 1950, 2010, "身弱用印比", "身弱", "午未"),
            C("第十章二节例二 蒋介石", arrayOf("丁", "亥", "庚", "戌", "己", "巳", "庚", "午"), M, 1887, 1887, "身弱用印比", "身弱", "戌亥"),
            C("第十章二节例三", arrayOf("癸", "丑", "丁", "巳", "庚", "申", "庚", "辰"), M, 1973, 1973, "身旺格", "身旺", "子丑"),
            C("第十章二节二例一 绥凌高某", arrayOf("壬", "寅", "戊", "申", "己", "丑", "甲", "子"), M, 1962, 1962, "从弱格", "身弱", "午未"),
            C("第十章二节二例二 海伦某女（六亲作用论例9 同盘重出）", arrayOf("甲", "寅", "丙", "寅", "甲", "午", "乙", "丑"), F, 1974, 2034, "从强用伤食", "身旺", "辰巳"),
            C("第十章二节三例一 北大村从某", arrayOf("乙", "巳", "壬", "午", "乙", "卯", "己", "卯"), M, 1965, 2025, "身弱用印比", "身弱", "子丑"),
            C("第十章二节三例二 长山乡荣某", arrayOf("乙", "巳", "己", "丑", "己", "卯", "己", "巳"), M, 1965, 2025, "身弱用印比", "身弱", "申酉"),
            C("第十章二节四例一 长山乡马某", arrayOf("乙", "巳", "己", "卯", "辛", "巳", "庚", "寅"), M, 1965, 1965, "从弱格", "身弱", "申酉"),
            C("第十章二节四例二 易友提供", arrayOf("癸", "卯", "戊", "午", "乙", "酉", "辛", "巳"), M, 1963, 1963, "身旺用财官伤", "身旺", "午未"),
            C("第十章二节五例一 绥凌孙某", arrayOf("戊", "戌", "甲", "寅", "庚", "申", "丙", "子"), M, 1958, 1958, "身弱用印比", "身弱", "子丑"),
            C("第十章二节六例一 湖北召某", arrayOf("丙", "申", "庚", "寅", "壬", "戌", "丙", "午"), M, 1956, 1956, "从弱格", "身弱", "子丑"),
            C("第十章二节六例二 王庆提供", arrayOf("辛", "亥", "丁", "酉", "丙", "午", "乙", "未"), M, 1971, 1971, "从强格", "身旺", "寅卯"),
            // 二节六例三——「时支丑土受伤又不生辛金」：格局原不合（时支丑一次受伤犹计可用），2026-12-28 据「日主无根者，时支之印衰于季令而不得生者不生日元」转合（从弱格·从官杀）
            C("第十章二节六例三 易友所送", arrayOf("丙", "午", "丁", "酉", "辛", "未", "己", "丑"), M, 1966, 1966, "从弱格", "身弱", "戌亥"),
            // 第十一章一节·父母 六、丧父丧母 例7「上集镇张某」＝此盘同盘重出（第二次，2026-12-29 到）——讲义列大运「丁酉 丙申 乙未 甲午 癸巳 壬辰」逆排，与此锚（男）合；新锚见「云博案例锚点续二」
            C("第十章二节七例一 绥凌粮库张某", arrayOf("辛", "卯", "戊", "戌", "己", "丑", "丙", "寅"), M, 1951, 1951, "从强格", "身旺", "午未"),
            C("第十章二节七例三 上集镇某儿童张某", arrayOf("癸", "未", "丁", "巳", "丙", "午", "戊", "戌"), M, 2003, 2003, "从强用伤食", "身旺", "寅卯"),
            C("第十章二节八例一 名模林某", arrayOf("甲", "寅", "乙", "亥", "甲", "戌", "丁", "卯"), F, 1974, 1974, "从强用伤食", "身旺", "申酉"),
            C("第十章二节九例 绥凌刘某", arrayOf("甲", "午", "丁", "丑", "乙", "酉", "丙", "子"), M, 1954, 1955, "从弱格", "身弱", "午未"),
            C("第十章三节一例 重出八章四例一", arrayOf("癸", "未", "戊", "午", "丙", "辰", "庚", "寅"), M, 1943, 1943, "从弱格", "身弱", "子丑"),
            C("第十章三节二例 绥凌管某", arrayOf("壬", "子", "乙", "巳", "庚", "申", "甲", "申"), M, 1972, 1972, "身弱用印比", "身弱", "子丑"),
            C("第十章三节四例 龚某", arrayOf("壬", "辰", "癸", "丑", "戊", "午", "庚", "申"), M, 1952, 1953, "身弱格", "身弱", "子丑"),
            C("阎锡山命造", arrayOf("癸", "未", "辛", "酉", "乙", "酉", "丁", "亥"), M, 1883, 1883, "身弱格（有旺印化泄却不从弱）", "身弱", "午未"),
            C("第十章三节八例 乾", arrayOf("癸", "巳", "癸", "亥", "丙", "子", "戊", "戌"), M, 1953, 1953, "身弱格（讲义标从弱格）", "身弱", "申酉"),
            C("第十章三节九例二 乾", arrayOf("己", "酉", "甲", "戌", "辛", "未", "癸", "巳"), M, 1969, 1969, "身旺格", "身旺", "戌亥"),
            C("第十章三节九例三 某书中命例", arrayOf("戊", "寅", "甲", "子", "乙", "酉", "辛", "巳"), M, 1938, 1938, "身旺格（从旺不成）", "身旺", "午未"),
            C("第十章三节十例二 易友之子", arrayOf("辛", "酉", "庚", "子", "甲", "子", "甲", "子"), M, 1981, 1982, "身旺格", "身旺", "戌亥"),
            C("第十章三节十例三 坤 盲派专版", arrayOf("乙", "巳", "乙", "酉", "庚", "寅", "甲", "申"), F, 1965, 1965, "身旺格", "身旺", "午未"),
            C("第十章三节十例四 乾 盲派专版", arrayOf("己", "卯", "癸", "酉", "甲", "寅", "戊", "辰"), M, 1939, 1939, "身弱格", "身弱", "子丑"),
            C("第十章三节十例五 乾 盲派专版", arrayOf("辛", "卯", "庚", "子", "辛", "亥", "辛", "卯"), M, 1951, 1952, "身弱格", "身弱", "寅卯"),
            C("第十章三节六亲作用论例1 绥凌李某", arrayOf("丙", "午", "戊", "戌", "己", "未", "丙", "寅"), M, 1966, 1966, "从强格", "身旺", "子丑"),
            C("第十章三节六亲作用论例2 易友提供", arrayOf("乙", "巳", "壬", "午", "壬", "寅", "戊", "申"), M, 1965, 1965, "从弱格", "身弱", "辰巳"),
            C("第十章三节六亲作用论例3 绥凌荣某", arrayOf("癸", "卯", "庚", "申", "庚", "寅", "庚", "辰"), F, 1963, 1963, "身旺用财官伤", "身旺", "午未"),
            C("第十章三节六亲作用论例4 一书中命例", arrayOf("丙", "申", "庚", "子", "辛", "酉", "戊", "戌"), M, 1956, 1956, "身弱而不从（讲义标从强格）", "身弱", "子丑"),
            C("第十章三节六亲作用论例5 长山彤某", arrayOf("壬", "子", "丙", "午", "癸", "巳", "庚", "申"), M, 1972, 1972, "从强格", "身旺", "午未"),
            // 第十一章一节·父母 一、例3「北京某市长之子」＝此盘同盘重出（2026-12-28 到）——前未标乾坤，据题「之子」定乾造；锚点见「云博案例锚点续二」
            C("第十章三节六亲作用论例6 王吉海提供", arrayOf("甲", "寅", "丁", "卯", "己", "巳", "癸", "酉"), M, 1974, 1974, "身弱用印比", "身弱", "戌亥"),
            C("第十章三节六亲作用论例7 乾", arrayOf("壬", "子", "壬", "寅", "辛", "巳", "乙", "未"), M, 1972, 1972, "从弱格", "身弱", "申酉"),
            C("第十章三节六亲作用论例8 乾", arrayOf("己", "卯", "甲", "戌", "丙", "戌", "戊", "子"), M, 1900, 2050, "身弱（讲义标从强格）", "身弱", "午未"),
            // 第十章四节·一（一）空亡填实法则 例2 绥凌医院张某——「综合分析庚金日元应是偏旺」而引擎以身弱论（令帮扶而二次受伤），与师断不合
            C("第十章四节一例二 绥凌医院张某", arrayOf("丙", "午", "丁", "酉", "庚", "寅", "甲", "申"), F, 1966, 1966, "身旺用财官伤（综合分析庚金日元应是偏旺）", "身弱", "午未"),
            C("第十章四节一例四 某书中命例", arrayOf("庚", "寅", "癸", "未", "甲", "寅", "庚", "午"), M, 1950, 1950, "身弱用印比", "身弱", "子丑"),
            C("第十章四节一例五 乾", arrayOf("辛", "亥", "乙", "未", "庚", "子", "癸", "未"), M, 1971, 1971, "从弱格", "身弱", "辰巳"),
            C("第十章四节二例一 乾隆皇帝", arrayOf("辛", "卯", "丁", "酉", "庚", "午", "丙", "子"), M, 1711, 1711, "从官格", "身弱", "戌亥"),
            C("第十章四节四例二 绥凌薄某", arrayOf("丁", "卯", "癸", "卯", "壬", "午", "庚", "子"), M, 1987, 1987, "身弱用印比", "身弱", "申酉"),
            // 第十章四节四例三 乾——「此命局为身旺格」而引擎作从强格·从比（财官皆无力、伤官有力），与师断不合
            C("第十章四节四例三 乾", arrayOf("丁", "未", "戊", "申", "辛", "亥", "庚", "寅"), M, 1967, 1967, "身旺用财官伤（身旺格）", "身旺", "寅卯"),
            // 第十章四节四例四 河北李某——「月令子水虽然二次受伤，但有年干癸水生甲木帮身，此命局为身旺」：令二次受伤而月干甲贴日干帮身——以身旺论（自本例落地）
            C("第十章四节四例四 河北李某", arrayOf("癸", "丑", "甲", "子", "乙", "未", "丙", "子"), M, 1973, 1973, "身旺用财官伤", "身旺", "辰巳"),
            C("第十章四节四例五 上集镇李某", arrayOf("己", "酉", "丁", "丑", "己", "亥", "丁", "卯"), M, 1969, 1970, "身弱用印比", "身弱", "辰巳"),
            // 第十章四节四例七 坤——讲义标「（身旺用印比）」而文曰「克制亥水作用大吉」，从其文（身旺用财官伤）
            C("第十章四节四例七 坤", arrayOf("己", "未", "乙", "亥", "甲", "申", "庚", "午"), F, 1979, 1980, "身旺格", "身旺", "午未"),
            // 第十章四节二例二 小布什——「此命从弱」而引擎作身弱格（扶抑）（时支辰作印、无伤），与师断不合
            C("第十章四节二例二 小布什", arrayOf("丙", "戌", "甲", "午", "辛", "巳", "壬", "辰"), M, 1946, 1946, "从弱格", "身弱", "申酉"),
            C("第十章四节三例二 广东冯某", arrayOf("辛", "卯", "壬", "辰", "甲", "辰", "癸", "酉"), M, 1951, 1951, "身弱用印比", "身弱", "寅卯"),
            // 第十章四节四例一 坤 乙未 己丑 庚寅 戊寅——「庚金日元从弱格」而引擎作身弱格（扶抑）（月支丑二次受伤而制神皆受伤——仍有力量），与师断不合
            C("第十章四节四例一 坤", arrayOf("乙", "未", "己", "丑", "庚", "寅", "戊", "寅"), F, 1955, 1956, "从弱格", "身弱", "午未"),
            // 第十章四节五例4 乾 丙戌 庚子 甲辰 乙丑——「月令子水二次受制，甲木日元从弱」而引擎以身旺论（月令子二次受制而月干庚金生之——既逢生又受制，
            //   净受伤一次），旺衰、格局皆与师断不合；讲义此盘近世无之——丙戌年子月甲辰日见于 1826、1886、2066，锚于 1886（丙寅年 1926 在甲辰运中）
            C("第十章四节五例4 乾", arrayOf("丙", "戌", "庚", "子", "甲", "辰", "乙", "丑"), M, 1886, 1887, "身弱用印比（月令子水二次受制，甲木日元从弱）", "身旺", "寅卯"),
            // 第十章四节五例5 乾 戊申 壬戌 壬申 庚戌——「年干戊土被年支申金化泄已无力，壬水日元从强」：年干戊生年支申而申为令（月令戌空亡以年支申为令）——
            //   被旺化无力，财官皆无力，从强格·从印（合；「克泄耗之干生坐支而坐支当令者无力」自本例落地）
            C("第十章四节五例5 乾", arrayOf("戊", "申", "壬", "戌", "壬", "申", "庚", "戌"), M, 1968, 1968, "从强格", "身旺", "戌亥"),
            // 第十章四节六例1 上集江某 癸丑 壬戌 甲辰 戊辰——「甲木日元从弱，取财官伤为用」：月干壬被坐下戌土克、年干癸不贴日干——无有力之生扶，从弱格·从财（合）；
            //   讲义列大运「癸亥 甲子 乙丑 丙寅 丁卯」顺排——锚为坤造（师断「己未大运」与所列不合，存疑）
            C("第十章四节六例1 上集江某", arrayOf("癸", "丑", "壬", "戌", "甲", "辰", "戊", "辰"), F, 1973, 1973, "从弱格", "身弱", "寅卯"),
            // 第十章四节七例1 黑龙江王某 乙巳 庚辰 戊午 甲寅——「戊土日元顺其自然从弱」而引擎作身弱格（扶抑）（年支巳、日支午各受制一次——辰晦火——犹计有力），格局与师断不合
            C("第十章四节七例1 黑龙江王某", arrayOf("乙", "巳", "庚", "辰", "戊", "午", "甲", "寅"), M, 1965, 1965, "从弱格", "身弱", "子丑"),
            // 第十章四节七例2 伟人邓某 甲辰 壬申 戊子 庚申——「此命从弱格」：局中无印比之字（年支辰——辰丑不帮扶戊己土），从弱格·从食伤（从儿）（合）
            C("第十章四节七例2 伟人邓某", arrayOf("甲", "辰", "壬", "申", "戊", "子", "庚", "申"), M, 1904, 1904, "从弱格", "身弱", "午未"),
            // 第十章四节八例 泥尔河赵某 癸巳 庚申 丙午 庚寅——「（身弱用印比）」「丙火日元弱」而引擎以身旺论（日支午为坐下之根、不受制），旺衰、格局皆与师断不合
            C("第十章四节八例 泥尔河赵某", arrayOf("癸", "巳", "庚", "申", "丙", "午", "庚", "寅"), M, 1953, 1953, "身弱用印比", "身旺", "寅卯"),
            // 第十章四节九例1 书中命例 辛亥 庚寅 丙戌 辛卯——讲义标「（身旺格）」而文曰「丙火日元从旺格」，从其文：局中庚、辛金在天干无根，年支亥水生月令寅木不克身——
            //   从强格·从印（合；「财官支与生扶之支六合合绊而令其增力者不碍从强」自本例落地）；壬辰、甲午为顺排第二、四步——辛阴年生女，锚为坤造
            C("第十章四节九例1 书中命例", arrayOf("辛", "亥", "庚", "寅", "丙", "戌", "辛", "卯"), F, 1971, 1971, "身旺格（文曰：丙火日元从旺格）", "身旺", "午未"),
            // 第十章四节九例2 书中例坤 丙戌 丁酉 庚戌 壬午——「此命从弱」：月令酉三次受制（年支戌克、日支戌克、月干丁克），戌不生金——从弱格·从官杀（合）
            C("第十章四节九例2 书中例坤", arrayOf("丙", "戌", "丁", "酉", "庚", "戌", "壬", "午"), F, 1946, 1946, "此命从弱", "身弱", "寅卯"),
            // 第十章四节九例3 周某 癸卯 甲子 丁酉 辛丑——「此命身弱用印」：月干甲贴日干、坐下有根、无伤——身弱格（扶抑）（合；讲义未标乾坤，暂以乾造锚之）
            C("第十章四节九例3 周某", arrayOf("癸", "卯", "甲", "子", "丁", "酉", "辛", "丑"), M, 1963, 1964, "身弱格（身弱用印）", "身弱", "辰巳"),
            // 第十章四节九例4 风尘女子 庚午 戊子 戊辰 乙卯——「此命从弱格易判」而引擎以身旺论（月令子三次受制——不足以制身、日元反旺之基线），旺衰、格局皆与师断不合
            C("第十章四节九例4 风尘女子", arrayOf("庚", "午", "戊", "子", "戊", "辰", "乙", "卯"), F, 1990, 1991, "从弱格", "身旺", "戌亥"),
            // 第十章四节十一例 泰字市冷藏厂张某 己亥 甲戌 辛巳 癸巳——「此命从官格」：局中无有力之生扶（年干己不贴日干），官杀二字、食伤二字并称——从弱格（合）
            C("第十章四节十一例 泰字市冷藏厂张某", arrayOf("己", "亥", "甲", "戌", "辛", "巳", "癸", "巳"), M, 1959, 1959, "从官格", "身弱", "申酉"),
            // 第十章四节十一例2 某书中命例 丙戌 庚寅 丙子 癸巳——「时干癸水不受制可为用神」：月令寅帮扶不受制——身旺·身旺格（扶抑）（合）
            C("第十章四节十一例2 某书中命例", arrayOf("丙", "戌", "庚", "寅", "丙", "子", "癸", "巳"), M, 1946, 1946, "身旺用财官伤（时干癸水可为用神）", "身旺", "申酉"),
            // 第十章四节十一例4 张作霖 乙亥 己卯 庚辰 丁丑——「（身弱用印比）」：日支辰、时支丑为有力之印——身弱格（扶抑）（合）
            C("第十章四节十一例4 张作霖", arrayOf("乙", "亥", "己", "卯", "庚", "辰", "丁", "丑"), M, 1875, 1875, "身弱用印比", "身弱", "申酉"),
            // 第十章四节十一例5 汪精卫 癸未 丙辰 戊申 丁巳——「此命局必为从弱格」而引擎作身弱格（扶抑）（年支未、时干丁、时支巳为有力之生扶），格局与师断不合
            C("第十章四节十一例5 汪精卫", arrayOf("癸", "未", "丙", "辰", "戊", "申", "丁", "巳"), M, 1883, 1883, "从弱格（此命局必为从弱格）", "身弱", "寅卯"),
            // 第十章四节十一·论格局高低 1 之例2 上集镇张某 壬子 壬子 庚寅 己卯（与八章四例一「上集镇张某」癸未 戊午 丙辰 庚寅 同名异盘）——「此命亦是从弱格」：
            //   时干己虚浮无根，食伤四字、财二字——从弱格·从食伤（从儿）（合；讲义未标乾坤，据「妻子」以男命锚之）
            C("第十章四节十一·论格局高低 1 之例2 上集镇张某", arrayOf("壬", "子", "壬", "子", "庚", "寅", "己", "卯"), M, 1972, 1973, "从弱格", "身弱", "午未"),
            // 第十章四节十一·论格局高低 2 之例 乾 戊申 癸亥 丁亥 壬寅——「时支寅木旺化官为用，身弱用印」：时支寅为有力之印——身弱格（扶抑）（合）
            C("第十章四节十一·论格局高低 2 之例 乾", arrayOf("戊", "申", "癸", "亥", "丁", "亥", "壬", "寅"), M, 1968, 1968, "身弱用印", "身弱", "午未"),
            // 第十章四节十一·论格局高低 2 之又例二 伊通周先生 乙酉 己卯 庚辰 丁丑（与张作霖同年月日时、唯年支异——张亥、周酉）——讲义未注格局，
            //   文曰「丁火为忌神官星」：身弱·身弱格（扶抑）（合；讲义未标乾坤，以「周先生」锚男命）
            C("第十章四节十一·论格局高低 2 之又例二 伊通周先生", arrayOf("乙", "酉", "己", "卯", "庚", "辰", "丁", "丑"), M, 1945, 1945, "（未注格局——丁火为忌神官星，身弱用印）", "身弱", "申酉"),
            // 第十章四节十一·论格局高低 3 之例 光绪皇帝 辛未 丙申 丁亥 壬寅——「（身弱用印比）」「身弱不从」：时支寅为有力之印——身弱格（扶抑）（合）
            C("第十章四节十一·论格局高低 3 之例 光绪皇帝", arrayOf("辛", "未", "丙", "申", "丁", "亥", "壬", "寅"), M, 1871, 1871, "身弱用印比", "身弱", "午未"),
            // 第十章四节十一·论格局高低 8 之又例 坤 丁巳 乙巳 庚午 丙戌——「此命从官格……局中官过旺反而无官（物极必反），局中无印泄官反而不吉」：
            //   时支戌（偏印）空亡——局中无印比之字；官杀五字当令——从弱格·从官杀（合）
            C("第十章四节十一·论格局高低 8 之又例 坤", arrayOf("丁", "巳", "乙", "巳", "庚", "午", "丙", "戌"), F, 1977, 1977, "从官格", "身弱", "戌亥"),
            // 第十章四节十一·论格局高低 8 之又例二 坤 癸亥 甲子 丙寅 己丑——「此命局身弱」「（身弱格）」：印旺化官为用；癸亥年子月之丙寅日见于 1864、1923——
            //   据「高中毕业为人打工」取 1923（生年待师核）：月干甲、日支寅为有力之印——身弱格（扶抑）（合）
            C("第十章四节十一·论格局高低 8 之又例二 坤", arrayOf("癸", "亥", "甲", "子", "丙", "寅", "己", "丑"), F, 1923, 1924, "身弱格", "身弱", "戌亥"),
            // 第十章四节十一·论格局高低 9 之例 李嘉诚先生命造 戊辰 戊午 甲申 甲子——「甲木日元生于辰年弱，幸好时支子水化日支申金生甲木为用，
            //   属身弱用印比」「（身弱格）」：月令午空亡以年支辰为令；时干甲、时支子为有力之生扶——身弱格（扶抑）（合；讲义未附生辰，戊辰年午月之甲申日
            //   见于 1868-06-27、1928-06-13，据「造就一代富翁」取 1928——生年待师核）
            C("第十章四节十一·论格局高低 9 之例 李嘉诚", arrayOf("戊", "辰", "戊", "午", "甲", "申", "甲", "子"), M, 1928, 1928, "身弱格", "身弱", "午未"),
            // 第十章四节十二·论大运流年的作用的序延性 例1 坤 壬辰 辛亥 己未 丙寅——「此命身弱用印比，时干丙火正印为母，丙火坐下逢生吉」：时干丙贴日干、坐下有根、
            //   无伤，日支未净受伤一次犹可用——身弱格（扶抑）（合；讲义未附生辰，壬辰年亥月之己未日见于 1892-11-23、1952-11-09，据「此丙午大运从93年5 月——03 年5 月」取 1952）
            C("第十章四节十二·序延性 例1 坤", arrayOf("壬", "辰", "辛", "亥", "己", "未", "丙", "寅"), F, 1952, 1953, "身弱用印比", "身弱", "子丑"),
            // 第十章四节十二·论大运流年的作用的序延性 例2 绥棱宋某 癸卯 癸亥 丁丑 壬寅——「看似为从弱格，但局中寅、卯木旺化官有力，此命应该为身弱」「（身弱格）」：
            //   年支卯、时支寅不受制而得生——有力之生扶，身弱格（扶抑）（合；讲义未附生辰，癸卯年亥月之丁丑日见于 1963-11-30、2023-11-15，
            //   据「丁卯大运，庚辰年……甲申年」取 1963）
            C("第十章四节十二·序延性 例2 绥棱宋某", arrayOf("癸", "卯", "癸", "亥", "丁", "丑", "壬", "寅"), F, 1963, 1964, "身弱格", "身弱", "申酉"),
            // 第十章四节十四·论虚实 张震寰将军 乙卯 丙戌 乙酉 壬午——「本命局从弱格」：年支卯（比肩）合绊于当令之月支戌——相合之季令弱者受伤力重，无从帮扶——
            //   从弱格·从官杀、从财、从食伤（从儿）（合；讲义未附生辰，乙卯年戌月之乙酉日见于 1855-11-04、1915-10-21，据「辛巳大运，辛丑流年」取 1915）
            C("第十章四节十四·论虚实 张震寰将军", arrayOf("乙", "卯", "丙", "戌", "乙", "酉", "壬", "午"), M, 1915, 1916, "从弱格", "身弱", "午未"),
            // 第十章四节十四·论虚实 又例二 某书中命例 乾 辛亥 己亥 壬子 壬寅——「月干己土被年干辛金化无力，时支寅空，壬水日元从强格」：月干己泄于年干辛、虚浮无根——
            //   财官皆无力；时支寅（食神）空亡——从强格·从比（合；讲义未附生辰，辛亥年亥月之壬子日见于 1911-12-08、1971-11-23，据「84 年甲子……93 年癸酉」取 1971）
            C("第十章四节十四·论虚实 又例二 某书中命例 乾", arrayOf("辛", "亥", "己", "亥", "壬", "子", "壬", "寅"), M, 1971, 1972, "从旺格", "身旺", "寅卯"),
            // 第十章四节十五·特殊的命局 例 乾 叔嫂同床 甲寅 庚午 己亥 乙丑——「此命局身旺格易判，日支亥水为用神」：月令午帮扶、得年支寅合绊之增力——身旺；
            //   克泄耗犹有力（年干甲、年支寅、月干庚、日支亥、时干乙）——身旺格（扶抑）（合；讲义未附生辰，甲寅年午月之己亥日唯 1974-06-27 丑时）
            C("第十章四节十五·特殊的命局 例 乾 叔嫂同床", arrayOf("甲", "寅", "庚", "午", "己", "亥", "乙", "丑"), M, 1974, 1975, "身旺格", "身旺", "辰巳"),
            // 第十章四节十五·特殊的命局 又例 乙巳 癸未 癸未 丙辰——「此命局从弱格，时干丙火正财为用神」：时支辰为官杀而非生扶（辰丑之于壬癸水唯日支论通根身库——
            //   2026-12-28 收窄），月干癸虚浮无根——从弱格·从官杀（合；讲义未附生辰，乙巳年未月之癸未日见于 1965-07-28、2025-07-13（皆辰时），据「上中学」取 1965）
            //   〔2026-12-30：第十一章三节·八 克妻二婚例「绥凌张某」＝此盘同盘重出（第二次）——「辰土虽为湿土却不为癸水之根」（他位之辰于壬癸日主不为根——明文）；新锚见「云博案例锚点续四」〕
            C("第十章四节十五·特殊的命局 又例", arrayOf("乙", "巳", "癸", "未", "癸", "未", "丙", "辰"), M, 1965, 1966, "从弱格", "身弱", "申酉"),
            // 第十章四节十六·信息的同步性 例 小男孩 丁丑 辛亥 甲子 癸酉——「月令戌空〔当作月令亥空〕，以年支丑土为令，甲木日元生于丑年弱……此甲木日元必弱」：
            //   月支亥空亡以年支丑为令；日支子、时干癸为有力之生扶——身弱格（扶抑）（旺衰合；讲义未注格局之名；讲义未附生辰，丁丑年亥月之甲子日见于 1937-12-03、
            //   1997-11-18（皆酉时），据「庚戌大运，丁亥年」取 1997）
            C("第十章四节十六·信息的同步性 例 小男孩", arrayOf("丁", "丑", "辛", "亥", "甲", "子", "癸", "酉"), M, 1997, 1998, "（未注格局——此甲木日元必弱）", "身弱", "戌亥"),
            // 第十章四节十六·信息的同步性 例2 其父 癸丑 丁巳 甲子 戊辰——「月令巳火二次受伤不旺，日支子水也受伤。综合分析此命局为身弱，取印比为用」：日支子（印）
            //   净受伤一次犹可用——身弱格（扶抑）（合；讲义未附生辰，癸丑年巳月之甲子日见于 1973-05-28、2033-05-13（皆辰时），据「甲寅大运，丁亥年」取 1973）
            C("第十章四节十六·信息的同步性 例2 其父", arrayOf("癸", "丑", "丁", "巳", "甲", "子", "戊", "辰"), M, 1973, 1974, "身弱（取印比为用）", "身弱", "戌亥"),
            // 第十章四节十七·浅谈流月 例1 彭德怀元帅 戊戌 壬戌 庚申 戊寅——「日支申金二次受制无力，庚金日元从弱」：日支申二次受制（月支戌克、时支寅冲）；
            //   年干戊不贴日干、时干戊为坐支所克——生扶皆无力，从弱格·从财、从食伤（从儿）（合；讲义未附生辰，戊戌年戌月之庚申日见于 1898-10-24、
            //   1958-10-10（皆寅时），据「戊辰大运，己亥年」「庚午大运……甲寅流年」取 1898）
            C("第十章四节十七·浅谈流月 例1 彭德怀元帅", arrayOf("戊", "戌", "壬", "戌", "庚", "申", "戊", "寅"), M, 1898, 1899, "从弱格", "身弱", "子丑"),
            // 第十章四节十七·浅谈流月 例2 乾 丙申 辛丑 戊戌 癸亥——「日支戌土一次受制，戊土日元身弱不从」：日支戌受制一次（丑戌互刑）犹可用——
            //   身弱格（扶抑）（合；讲义未附生辰，丙申年丑月之戊戌日唯 1957-01-26 亥时）；
            //   讲义注「（午未空）」，而戊戌日在甲午旬、旬空辰巳——与讲义不合，待师示（此处锚定引擎之旬空）
            C("第十章四节十七·浅谈流月 例2", arrayOf("丙", "申", "辛", "丑", "戊", "戌", "癸", "亥"), M, 1957, 1957, "身弱格", "身弱", "辰巳"),
            // 第十一章一节·父母 一、例1 学生冯某 丁巳 癸丑 壬午 壬寅——「壬水日元从强」「（从强格）」：令不帮扶以弱论、月干癸为年干丁所冲、时干壬虚浮无根——
            //   从弱格·从财（**旺衰、格局皆不合**——师以午火、寅木、巳火皆弱而断从强；此处锚引擎之旺衰；讲义未附生辰，丁巳年丑月之壬寅时见于
            //   1918-02-04、1978-01-20，皆寅时，据「学生冯某」取 1978）
            C("第十一章一节·父母 一例1 学生冯某", arrayOf("丁", "巳", "癸", "丑", "壬", "午", "壬", "寅"), M, 1978, 1978, "从强格（壬水日元从强）", "身弱", "申酉"),
            // 第十一章一节·父母 一、例2 乾 乙亥 癸未 乙丑 己卯——「乙木日元生于未月弱，时支卯木无伤可帮扶乙木。月干癸水可生日元，乙木日元弱却不从弱，
            //   属身弱用印比」：乙为阴干生于墓月（未为木之墓）、未为丑所冲受制一次——以弱论（「待决」之途自此决之）；年支亥净受伤一次犹可用、时支卯无伤——
            //   身弱格（扶抑）（合；讲义未附生辰，乙亥年未月之己卯时唯 1995-08-02 卯时）
            C("第十一章一节·父母 一例2 乾", arrayOf("乙", "亥", "癸", "未", "乙", "丑", "己", "卯"), M, 1995, 1996, "身弱用印比", "身弱", "戌亥"),
            // 第十一章一节·父母 一、4 绥凌某局长之子 戊辰 壬戌 甲辰 甲子（讲义题作「4：绥凌某局长之子」）——「甲木日元生于戌月弱，时干甲木比肩有坐下子水相生
            //   可帮日元甲木。日元弱取印比为用」：时干甲贴日干、坐下子水有根、无伤——有力——身弱格（扶抑）（合；讲义未附生辰与大运，戊辰年戌月之甲子时见于
            //   1928-10-31、1988-10-16，皆子时，据「绥凌某局长之子」取 1988）
            C("第十一章一节·父母 一例4 绥凌某局长之子", arrayOf("戊", "辰", "壬", "戌", "甲", "辰", "甲", "子"), M, 1988, 1989, "身弱用印比", "身弱", "寅卯"),
            // 第十一章一节·父母 二、父母官灾 例3 乾 壬子 戊申 乙未 辛巳——「年干支壬子水不生日元乙木，乙木日元从弱格」：年干壬不贴日干、年支子不邻日支——
            //   皆不直接生身（【基线】据此一例，2026-12-28 落）——从弱格·从官杀、从财（合；讲义未附生辰，壬子年申月之辛巳时见于 1972-09-01、2032-08-17，皆巳时，
            //   据「辛亥大运……流年己卯」取 1972；顺排，壬（阳年）生男）
            C("第十一章一节·父母 二例3 乾", arrayOf("壬", "子", "戊", "申", "乙", "未", "辛", "巳"), M, 1972, 1973, "从弱格", "身弱", "辰巳"),
            // 第十一章一节·父母 三、父母离婚 例1 绥凌田某 癸酉 戊午 己丑 丙寅——「月令午火空亡，己土日元生于酉年弱……己土日元弱极逢丙火生而不起，
            //   （弱不逢生）己土日元从弱」：身弱合；格局不合——时干丙（正印）贴日干、坐寅有根、无伤，引擎计为有力之生扶，作身弱格（扶抑）；讲义此盘近世无之
            //   （1700～2100 年唯 1753-07-05、2053-06-22 二见），锚于 1753-07-05 寅时；未标乾坤、未列大运——暂锚男
            C("第十一章一节·父母 三例1 绥凌田某", arrayOf("癸", "酉", "戊", "午", "己", "丑", "丙", "寅"), M, 1753, 1753, "从弱格", "身弱", "午未"),
            // 第十一章一节·父母 三、父母离婚 例2 兰西县王某 庚申 庚辰 己酉 庚午——「时支午火不生日元己土，己土日元从弱」「此命为从儿格」：
            //   旺衰、格局皆合——新基线「日主无根者，时支之印衰于季令而不得生者不生日元」据此盘而落（同日九章二例1、二节六例三由不合转合）；
            //   讲义未附生辰，庚申年辰月之己酉日庚午时见于 1860-05-05、1920-04-21、1980-04-06，据「文化不高初中未毕业」取 1980；
            //   未标乾坤、未列大运——暂锚男
            C("第十一章一节·父母 三例2 兰西县王某", arrayOf("庚", "申", "庚", "辰", "己", "酉", "庚", "午"), M, 1980, 1980, "从弱格（从儿格）", "身弱", "寅卯"),
            // 第十一章一节·父母 四、命中有二母 例1 宝田村李某 丁卯 戊申 辛丑 庚寅——「辛金日元生于申月旺，年干丁火生月干戊土而不克身，时支寅木弱又被庚金克，
            //   辛金日元从强」：旺衰、格局皆合；讲义未附生辰，丁卯年申月之辛丑日庚寅时见于 1747-08-18、1927-09-04、1987-08-20，皆寅时，据「从小送人在养母家长大」取 1987；
            //   未标乾坤、未列大运——暂锚男
            C("第十一章一节·父母 四例1 宝田村李某", arrayOf("丁", "卯", "戊", "申", "辛", "丑", "庚", "寅"), M, 1987, 1987, "从强格", "身旺", "辰巳"),
            // 第十一章一节·父母 六、丧父丧母 例2 医院王某 辛亥 庚寅 丁卯 辛亥——「综合平衡，丁火日元为偏旺不从旺」「（身旺用财官伤）」：旺衰、格局皆合；
            //   讲义未附生辰，辛亥年寅月之丁卯日辛亥时见于 1731-02-09、1911-02-26、1971-02-11，据「医院王某」「雨水前」取 1971-02-11 亥时；大运顺排、文称「此女」——坤造
            C("第十一章一节·父母 六例2 医院王某", arrayOf("辛", "亥", "庚", "寅", "丁", "卯", "辛", "亥"), F, 1971, 1971, "身旺用财官伤", "身旺", "戌亥"),
            // 第十一章一节·父母 六、丧父丧母 例3 绥凌郑某 己酉 丁丑 丙申 辛卯——「时支卯木不生身，丙火日元从弱」：旺衰、格局皆合；
            //   讲义未附生辰，己酉年丑月之丙申日辛卯时见于 1730-01-14、1910-01-31、1970-01-16，皆卯时，据「绥凌郑某」与「己卯大运，遇己巳流年」取 1970-01-16；
            //   大运顺排——己（阴年）生女，坤造
            C("第十一章一节·父母 六例3 绥凌郑某", arrayOf("己", "酉", "丁", "丑", "丙", "申", "辛", "卯"), F, 1969, 1970, "从弱格", "身弱", "辰巳"),
            // 第十一章一节·父母 六、丧父丧母 例4 坤 乙酉 甲申 甲午 己巳——「此命局为从弱格」：旺衰、格局皆合；
            //   讲义未附生辰，乙酉年申月之甲午日己巳时见于 1765-09-05、1825-08-22、2005-09-07，皆巳时，据「乙酉大运」「丁亥年」取 2005-09-07；坤造
            C("第十一章一节·父母 六例4 坤", arrayOf("乙", "酉", "甲", "申", "甲", "午", "己", "巳"), F, 2005, 2005, "从弱格", "身弱", "辰巳"),
            // 第十一章一节·父母 六、丧父丧母 例5 乾 丙申 壬辰 戊午 壬戌——「戊土日元生于辰月弱」：旺衰合；格局不合——「时支戌土生于辰月弱难为戊土之根，戊土日元从弱」，
            //   引擎以时支戌（无伤、得午戌合绊之增力）为有力之生扶，作身弱格（扶抑）；讲义未附生辰，丙申年辰月之戊午日壬戌时见于 1716-04-19、1956-04-21、2016-04-06，
            //   据「丁酉大运」「壬午年」取 1956-04-21；大运顺排——丙（阳年）生男，乾造
            C("第十一章一节·父母 六例5 乾", arrayOf("丙", "申", "壬", "辰", "戊", "午", "壬", "戌"), M, 1956, 1956, "从弱格", "身弱", "子丑"),
            // 第十一章一节·父母 六、丧父丧母 例6 五马村李某 丁亥 癸卯 癸巳 庚申——「癸水日元生于卯月弱，时干庚金以时支申金为根（一次受伤）可生身为用。属身弱用印比」：
            //   旺衰、格局皆合；讲义未附生辰，丁亥年卯月之癸巳日庚申时见于 1707-03-13、1887-03-29、1947-03-15，据「五马村李某」与「戊戌大运，癸酉年」取 1947-03-15；
            //   大运逆排——丁（阴年）生男，乾造
            C("第十一章一节·父母 六例6 五马村李某", arrayOf("丁", "亥", "癸", "卯", "癸", "巳", "庚", "申"), M, 1947, 1947, "身弱用印比", "身弱", "午未"),
            // 第十一章二节·兄弟姐妹 一、兄弟姐妹有能力为官 例1 绥凌邓某 癸卯 乙丑 甲申 甲子——「甲木日元生于丑月弱，时干甲木有坐下子水生身可帮助日元，甲木日元弱取印比为用」：
            //   旺衰、格局皆合；讲义未附生辰——癸卯年丑月之甲申日甲子时近世唯 1964-02-05 立春前之子时（零时至一时；日柱甲申而立春在子时之后——chartOf 自 2026-12-29
            //   起于交节当日亦逐时复查），古历另见 1724-02-03、1784-01-19（皆零时），2024-01-21 零时；未标乾坤、未列大运——初据「比肩为兄弟」「劫财……姐妹」
            //   （比肩为同性）暂锚乾造；二之例（乾）以劫财为兄弟，知兄弟抑姐妹之别未定——乾坤唯暂锚，请师核
            C("第十一章二节·兄弟姐妹 一例1 绥凌邓某", arrayOf("癸", "卯", "乙", "丑", "甲", "申", "甲", "子"), M, 1963, 1964, "身弱用印比", "身弱", "午未"),
            // 第十一章二节·兄弟姐妹 二、兄弟姐妹官灾 例 乾 丙午 丙申 辛亥 辛卯——「月令申金三次受制应有力，时干辛金无伤能帮日元，辛金日元弱」「（身弱格）」：
            //   旺衰合（身弱）；格局不合——师身弱格，引擎以月支申净受伤三次、时干辛虚浮无根为无力之生扶，作从弱格·从官杀；
            //   讲义标「乾」；未附生辰——丙午年申月之辛亥日辛卯时见于 1906-09-04、1966-08-20，皆卯时，据「己亥大运，辛巳年」（乾造己亥运 1993–2002 含 2001 辛巳）取 1966
            C("第十一章二节·兄弟姐妹 二 兄弟姐妹官灾 乾", arrayOf("丙", "午", "丙", "申", "辛", "亥", "辛", "卯"), M, 1966, 1966, "身弱格", "身弱", "寅卯"),
            // 第十一章三节·婚姻 绥凌高某 癸卯 庚申 庚子 辛巳——「庚金日元生于申月旺……庚金日元从强……属从强用伤食」「（从强用伤食）」：
            //   旺衰合（身旺）；格局不合——师从强用伤食，引擎以年支卯（正财——为月支申所克一次、得年干癸之生一次，相抵）为有力之财而碍从强，作身旺格（扶抑）；
            //   讲义未标乾坤、未附生辰——「时支巳火正官为丈夫」、大运顺排，癸（阴年）顺排为女；癸卯年申月之庚子日辛巳时见于 1963-08-25、2023-08-10，皆巳时，
            //   据「癸亥大运，乙亥年」「甲子大运，戊寅年……甲申年」取 1963-08-25（坤造癸亥运 1988–1997、甲子运 1998–2007）
            C("第十一章三节·婚姻 绥凌高某", arrayOf("癸", "卯", "庚", "申", "庚", "子", "辛", "巳"), F, 1963, 1963, "从强用伤食", "身旺", "辰巳"),
            // 第十一章三节·婚姻 绥凌石某 己酉 癸酉 乙巳 壬午——「乙木日元生于酉月弱……月令癸水生于酉月旺，一次受伤可生日元乙木。时干壬水旺生乙木，乙木日元弱用印比」：
            //   旺衰合（身弱）；格局不合——师身弱用印比，引擎以月干癸（为年干己所克——受伤）、时干壬（坐午无根——虚浮）为无力之生扶，作从弱格·从官杀、从食伤（从儿）；
            //   讲义未标乾坤、未附生辰——「酉金偏官为夫」「此女」，大运顺排，己（阴年）顺排为女；己酉年酉月之乙巳日壬午时见于 1969-09-27、2029-09-12，皆午时，
            //   据「乙亥大运，壬申流年」取 1969-09-27（坤造乙亥运 1983–1992 含壬申年 1992）
            C("第十一章三节·婚姻 绥凌石某", arrayOf("己", "酉", "癸", "酉", "乙", "巳", "壬", "午"), F, 1969, 1969, "身弱用印比", "身弱", "寅卯"),
            // 第十一章三节·婚姻 续例（未标题序，承「三、外遇」）绥凌丁某 乙卯 甲申 庚子 壬午——「庚金日元生于申月旺，时支午火官星被二次克伤无力，年支卯木生于申月很弱
            //   又被申金克伤，甲乙木自然无力耗身，庚金日元只能从强。壬、子水泄身为用，属从强用伤食」「（从强用伤食）」：
            //   旺衰合（身旺）、格局合（从强格·从比，食伤日支子泄身为用——从强用伤食）——**新基线二据此盘而落**（【基线·唯此一例所本，待师示】，唯施于从强之判；
            //   规则测试见 YunBoCalculatorTest「第十一章三节续例 克泄耗之干坐于衰于月令…」）：①克泄耗之干坐于衰于月令而又受伤、不得生之支者无力（年干乙坐卯）；
            //   ②月支即日主之禄刃而财官皆无力者，从比不设生扶字数之限（生扶唯月支申一字）——落地前「身旺格（扶抑）」；
            //   讲义未标乾坤、未附生辰——「命主与妻子分居」、大运「癸未 壬午 辛巳 庚辰 己卯」逆排，乙（阴年）逆排为男——乾造；乙卯年申月之庚子日壬午时见于 1915-09-06、
            //   1975-08-22，皆午时；据「壬午大运，丁丑流年」「辛巳大运，癸未流年……丙戌流年」取 1975-08-22——乾造壬午运 1990–1999 含丙子年 1996、丁丑年 1997，
            //   辛巳运 2000–2009 含癸未年 2003、丙戌年 2006；1915-09-06 之乾造运年亦合（壬午运 1935–1944、辛巳运 1945–1954）——以「参加工作在银行上班」「提升为银行行长」
            //   取近世 1975-08-22，生年请师核
            C("第十一章三节·婚姻 续例 绥凌丁某", arrayOf("乙", "卯", "甲", "申", "庚", "子", "壬", "午"), M, 1975, 1975, "从强用伤食", "身旺", "辰巳"),
            // 第十一章三节·婚姻 四、结婚应期例 1）泥尔河刘某 甲子 乙亥 乙丑 丙子——「月令亥水空亡，乙木生于子年旺，坐下丑土、时干丙火均一次受伤可用，
            //   乙木日元旺却不从旺，属身旺用财、伤」「（身旺用财官伤）」：
            //   旺衰合（身旺）；格局不合——师身旺格，引擎以日支丑（偏财——子丑合绊、日干乙克，受制二次）为无力之财，作从强格·从印
            //   （同式之四节四例4 河北李某 癸丑 甲子 乙未 丙子「（身旺用财官伤）」亦不合——「丑土合绊子水」有力抑或无力，待师示）；
            //   未标乾坤、未附生辰——「以丑土偏财为妻」「妻子能干」「此年结婚」、大运顺排，甲（阳年）生男——乾造；
            //   甲子年亥月之乙丑日丙子时近世（1900～2043）唯 1984-11-27 零时，下一次见 2044-11-12——乾造丁丑运 1998–2007 含壬午年 2002
            C("第十一章三节四·结婚应期例 泥尔河刘某", arrayOf("甲", "子", "乙", "亥", "乙", "丑", "丙", "子"), M, 1984, 1984, "身旺用财官伤", "身旺", "戌亥"),
            // 第十一章三节·婚姻 四、结婚应期例 3）某女教师 戊申 壬戌 戊午 乙卯——「戊土日元生于戌月弱，时干乙木克身，戊土日元弱。坐下午火逢时支卯木生可生日元，身弱用印比」
            //   「（身弱用印比）」：旺衰合（身弱——阳干生于墓月皆以弱论）、格局合（身弱格（扶抑）——月支戌、日支午〔受制一次、得生一次〕为有力之生扶）；
            //   未附生辰——「丈夫」、大运「辛酉 庚申 己未 戊午 丁巳」逆排，戊（阳年）逆排为女——坤造；戊申年戌月之戊午日乙卯时见于 1908-10-30、1968-10-15，皆卯时，
            //   两生年之坤造运年皆合「庚申大运，庚午年」（1908 生者庚申运 1925–1934 含 1930；1968 生者庚申运 1981–1990 含 1990）——取近世 1968-10-15，生年请师核
            C("第十一章三节四·结婚应期例 某女教师", arrayOf("戊", "申", "壬", "戌", "戊", "午", "乙", "卯"), F, 1968, 1968, "身弱用印比", "身弱", "子丑"),
            // 第十一章三节·婚姻 五、离婚 乙巳 庚辰 庚寅 甲申——「庚金日元生于辰月旺，月支寅木生于辰月弱又被时支申金旺冲，寅木无力，时干甲木自然无力，
            //   年干乙木被月干庚金合绊无力，年支巳火生于辰月弱又被辰土晦伤，庚金日元从强格」「（从强格）」：
            //   旺衰合（身旺）、格局合（从强格·从比）——**新基线「与邻干相合（互绊）之干，其生坐支之得生不计——唯施于从强之判」据此盘而落**：
            //   年支巳为月支辰所晦一次、得年干乙之生一次，乙与月干庚合绊——其生巳之得生不计，巳无力（落地前「身旺格（扶抑）」）；
            //   未附生辰——「巳火官星为丈夫」、大运「辛巳 壬午 癸未 甲申 乙酉」顺排，乙（阴年）顺排为女——坤造；乙巳年辰月之庚寅日甲申时见于 1905-04-21、
            //   1965-04-06，皆申时，两生年之坤造运年皆合「辛巳大运，癸亥流年」「壬午大运，戊辰年」（1905 生者辛巳运 1910–1919 含 1923、壬午运 1920–1929 含 1928；
            //   1965 生者辛巳运 1975–1984 含 1983、壬午运 1985–1994 含 1988）——取近世 1965-04-06，生年请师核
            C("第十一章三节五·离婚", arrayOf("乙", "巳", "庚", "辰", "庚", "寅", "甲", "申"), F, 1965, 1965, "从强格", "身旺", "午未"),
            // 第十一章三节·婚姻 七、婚姻不顺例 2）绥凌史某 乙卯 戊子 丙辰 乙未——「月令子水空亡，丙火日元生于卯年旺，坐下辰土晦丙火，丙火虽旺不从，身旺用财官伤」
            //   「（身旺用财官伤）」：旺衰合（身旺——月令子空亡以年支卯为令、不受制）、格局合（身旺格（扶抑）——**新基线「坐下（日支）为食伤、一次受伤犹可用
            //   而其五行不旺于（代）令者，碍从强」据此盘而落**；落地前「从强格·从印」；规则测试见 YunBoCalculatorTest「第十一章三节七 婚姻不顺例 坐下日支为食伤…」）；
            //   未附生辰——「辛金正财合身吉结婚」（男命以正财为妻）、大运「丁亥 丙戌 乙酉 甲申 癸未」逆排，乙（阴年）逆排为男——乾造；乙卯年子月之丙辰日乙未时
            //   见于 1976-01-05（乙卯年子月——小寒前）、2035-12-21，皆未时，两生年之乾造运年皆合「丙戌大运，辛巳」（1976 生者丙戌运 1995–2004 含辛巳年 2001；
            //   2035 生者丙戌运 2050–2059 含辛巳年 2061）——取近世 1976-01-05 未时
            C("第十一章三节七·婚姻不顺例 2）绥凌史某", arrayOf("乙", "卯", "戊", "子", "丙", "辰", "乙", "未"), M, 1975, 1976, "身旺用财官伤", "身旺", "子丑"),
            // 第十一章三节·婚姻 七、婚姻不顺例 3）海伦周某 己未 壬申 壬戌 丙午——「月令申金二次受制弱，月干壬水一次受伤又得坐下申金生可帮日元，日元壬水弱，取印比为用」
            //   「（身弱用印比）」：旺衰合（身弱——月令申二次受伤、应小于 50%）、格局合（身弱格（扶抑）——月干壬一次受伤则不为有力之印比干帮身，令二次受伤仍以弱论）；
            //   未附生辰——「因争对象与他人打架……出官司耗财」「因财或女人出官司」、大运「辛未 庚午 己巳 戊辰 丁卯」逆排，己（阴年）逆排为男——乾造；
            //   己未年申月之壬戌日丙午时见于 1919-09-07、1979-08-23，皆午时，两生年之乾造运年皆合「庚午大运，己卯年」「庚午大运，辛巳年」
            //   （1919 生者庚午运 1939–1948 含 1939、1941；1979 生者庚午运 1994–2003 含 1999、2001）——取近世 1979-08-23，生年请师核
            C("第十一章三节七·婚姻不顺例 3）海伦周某", arrayOf("己", "未", "壬", "申", "壬", "戌", "丙", "午"), M, 1979, 1979, "身弱用印比", "身弱", "子丑"),
            // 第十一章三节·婚姻 八、克妻二婚例 续例 绥化刘某 辛亥 己亥 戊午 癸丑——「时支丑土空亡，日支午火一次受伤可生日元戊土，戊土日元弱，取印比为用」
            //   「（身弱用印比）」：旺衰合（身弱——戊土生亥月以弱论）、格局合（身弱格（扶抑）——时支丑空亡、其晦午之力不计，日支午〔正印〕唯受月支亥一次克——犹可用）；
            //   未附生辰——「妻子离婚后再嫁」「此年又再婚」（男命以正财为妻）、大运「戊戌 丁酉 丙申 乙未 甲午」逆排，辛（阴年）逆排为男——乾造；
            //   辛亥年亥月之戊午日癸丑时见于 1971-11-29、2031-11-14，皆丑时（1911 之亥月无戊午日），唯 1971 生者之乾造运年合「丁酉大运，丙子年」「丁酉大运，丁丑年」
            //   「丙申大运，辛巳年」（丁酉运 1988–1997 含 1996、1997；丙申运 1998–2007 含 2001）——取近世 1971-11-29 丑时，生年请师核
            C("第十一章三节八·克妻二婚例 续例 绥化刘某", arrayOf("辛", "亥", "己", "亥", "戊", "午", "癸", "丑"), M, 1971, 1971, "身弱用印比", "身弱", "子丑"),
            // 第十一章三节·婚姻 九、丧妻例 税务杨某 乙巳 己丑 庚辰 丙子——「庚金日元生于丑月不旺，但坐下辰土及月干己土生身，时干丙火克身，时支子水合日支辰土。
            //   庚金日元弱，取印比为用」「（身弱格）」：旺衰合（身弱——阳干生于墓月皆以弱论）、格局合（身弱格（扶抑）——月支丑无伤、日支辰一次受伤犹可用；
            //   月干己坐丑无根——无力之生扶，师曰「月干己土生身」）；未附生辰——「早丧妻之命」「此年丧妻」（男命以财为妻）、大运「戊子 丁亥 丙戌 乙酉 甲申」逆排，
            //   乙（阴年）逆排为男——乾造；乙巳年丑月之庚辰日丙子时见于 1906-02-05、1966-01-21，皆零时；庚辰年之末月（2001-01-05 至立春）在 1966 生者之乙酉运
            //   （1906 生者庚辰年 1940 全在丙戌运）——取近世 1966-01-21 零时，生年请师核
            C("第十一章三节九·丧妻例 税务杨某", arrayOf("乙", "巳", "己", "丑", "庚", "辰", "丙", "子"), M, 1965, 1966, "身弱格", "身弱", "申酉"),
            // 第十一章三节·婚姻 十、丧妻例 海伦周某 癸巳 庚申 癸卯 癸丑——「癸水日元生于申月旺，年支巳火二次受伤无力，日支卯木生于申月弱又被月令申金重伤
            //   担不起命局用神之力，癸水日元从强」「（从强格）」：旺衰合（身旺）、格局合（从强格·从比——**新基线「坐下日支为食伤而为月令所克者，重伤」据此盘而落**；
            //   落地前「身旺格（扶抑）」）；未附生辰——「丧夫」「丈夫」（女命以官为夫）、大运「辛酉 壬戌 癸亥 甲子 乙丑」顺排，癸（阴年）顺排为女——坤造；
            //   癸巳年申月之癸卯日癸丑时近世唯 1953-08-20 丑时（2013 年之申月无此盘）
            C("第十一章三节十·丧夫例 海伦周某", arrayOf("癸", "巳", "庚", "申", "癸", "卯", "癸", "丑"), F, 1953, 1953, "从强格", "身旺", "辰巳"),
            // 第十一章三节·婚姻 十、丧夫例 续例 绥凌孙某（坤）乙未 辛巳 庚辰 丙戌——「庚金日元生于巳月弱，坐下辰土一次受伤可生日元庚金，庚金日元弱，取印比为用」
            //   「（身弱用印比）」：旺衰合（身弱）、格局合（身弱格（扶抑）——日支辰为戌所冲一次、犹可用）；未附生辰——「丈夫」「丧夫」（女命以官为夫）、
            //   大运「壬午 癸未 甲申 乙酉 丙戌」顺排，乙（阴年）顺排为女——坤造；乙未年巳月之庚辰日丙戌时近世唯 1955-05-19 戌时（2015 年之巳月无此盘），
            //   坤造乙酉运 1991–2000 含辛未年 1991
            C("第十一章三节十·丧夫例 续例 绥凌孙某", arrayOf("乙", "未", "辛", "巳", "庚", "辰", "丙", "戌"), F, 1955, 1955, "身弱用印比", "身弱", "申酉"),
            // 第十一章三节·婚姻 十、丧夫例 续例二 坤 己亥 癸酉 乙卯 庚辰——「月令酉金三次受伤无力，乙木日元有坐下卯木一次受伤可帮身，乙木日元偏旺。
            //   时干庚金坐下有辰土生合身为用，身旺用财官伤」「（身旺用财官伤）」：旺衰合、格局合（**新基线二据此盘而落**——旺衰：令二次受伤而又泄于邻支、
            //   日主有坐下之根者以身旺论；从强：合身之官杀干坐下有根者碍从强；落地前「身弱·身弱格（扶抑）」）；未附生辰——讲义明题「坤、」、大运
            //   「甲戌 乙亥 丙子 丁丑 戊寅」顺排，己（阴年）顺排为女——坤造；己亥年酉月之乙卯日庚辰时见于 1959-09-30、2019-09-15，皆辰时，
            //   坤造丁丑运 1992–2001 含辛巳年 2001——取近世 1959-09-30 辰时，生年请师核
            C("第十一章三节十·丧夫例 续例二 坤", arrayOf("己", "亥", "癸", "酉", "乙", "卯", "庚", "辰"), F, 1959, 1959, "身旺用财官伤", "身旺", "子丑"),
            // 第十一章三节·婚姻 十一、克夫例 坤 戊午 乙丑 丙子 己丑——「月干乙木弱而无根生身力微，此命局为从弱格」「（从弱格）」：旺衰合（身弱）、
            //   格局合（从弱格·从食伤（从儿）——月干乙虚浮无根、年支午生同柱之干戊而化泄，生扶皆无力）；讲义明题「坤、」、未附生辰——大运
            //   「甲子 癸亥 壬戌 辛酉 庚申」顺排，戊（阳年）顺排为女——坤造；戊午年丑月之丙子日己丑时近世唯 1979-01-09 丑时（2038 年之丑月无此盘），
            //   坤造壬戌运 1999–2008 含壬午年 2002
            C("第十一章三节十一·克夫例 坤", arrayOf("戊", "午", "乙", "丑", "丙", "子", "己", "丑"), F, 1978, 1979, "从弱格", "身弱", "申酉"),
            // 第十一章四节·一 子女贤孝例 坤 戊寅 庚申 癸未 甲寅——「月令申金空亡，癸水日元生于寅年弱，月干庚金生于寅年弱又无根，……癸水日元从弱，取财官伤为用」
            //   「（从弱格)」：旺衰合（身弱——月令申空亡以年支寅为令）、格局合（从弱格·从食伤〔从儿〕——月干庚坐申而申空亡，**空亡及于干之根**：
            //   根落空亡者不计其根，feat e18c6c4；落地前以庚坐申有根为有力之生扶，作身弱格〔扶抑〕）；未附生辰——讲义明题「坤 、」，戊（阳年）顺排为女——坤造；
            //   戊寅年申月之癸未日甲寅时近世唯 1938-08-19 寅时（1998 年之申月无此盘）
            C("第十一章四节一·子女贤孝例 坤", arrayOf("戊", "寅", "庚", "申", "癸", "未", "甲", "寅"), F, 1938, 1939, "从弱格", "身弱", "申酉"),
            // 第十一章四节·二 子女有文凭例 绥凌粮库杨某 戊戌 乙卯 壬辰 辛丑——「壬水日元生于卯月弱，坐下辰土为根，时干辛金生身为用，身弱用印比」
            //   「（身弱用印比）」：旺衰合、格局合（身弱格（扶抑）——日柱壬辰通根身库而不入「坐下之根则旺」之列、时干辛贴日干有力生身）；
            //   未题乾坤、未附生辰——大运「丙辰 丁巳 戊午 己未 庚申」顺排，戊（阳年）顺排为男——乾造（「女儿」合男命伤官为女）；
            //   戊戌年卯月之壬辰日辛丑时近世唯 1958-03-16 丑时（2018 年之卯月无此盘），乾造己未运 1995–2004 含辛巳年 2001
            C("第十一章四节二·子女有文凭例 绥凌粮库杨某", arrayOf("戊", "戌", "乙", "卯", "壬", "辰", "辛", "丑"), M, 1958, 1959, "身弱用印比", "身弱", "午未"),
            // 第十一章四节·二 子女有文凭例 续例 乾 壬子 甲辰 辛巳 丙申——「辛金生于辰月，月令辰土虽二次受制，但又有日支巳火相生，仍不弱。综合平衡分析辛金日元旺，取财官伤为用」
            //   （讲义括注「（身旺用印官伤）」疑当作「身旺用财官伤」）：**旺衰不合**（引擎以身弱论——月令辰二次受伤〔子辰合绊、月干甲克〕；日支巳生辰之得生未计——
            //   第七章例四 癸卯 乙丑 辛巳 丁酉 同式而师断弱，二例异断待师示，判法不落、判语加注 fix bd4110f）、格局扶抑同（师身旺格、引擎身弱格（扶抑））；
            //   未标题序（承「二、子女有文凭例」）、未附生辰——讲义明题「乾、」；壬子年辰月之辛巳日丙申时近世唯 1972-04-20 申时（2012 年之辰月无此盘；同柱另见 1912-05-05）
            C("第十一章四节二·子女有文凭例 续例 乾", arrayOf("壬", "子", "甲", "辰", "辛", "巳", "丙", "申"), M, 1972, 1973, "身旺用财官伤（括注「身旺用印官伤」疑讹）", "身弱", "申酉"),
            // 第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子——「乙木日元从弱，取财官伤为用」「（从弱格）」：旺衰合（身弱）、格局合（从弱格·从官杀、从财——
            //   **时支之印为偏印者虽得生亦不生日元**据此盘而落，feat da312fd；落地前以时支子〔偏印〕得日支酉之生为有力之生扶，作身弱格〔扶抑〕）；
            //   讲义题「三、生男例」「乾、」——明题乾造；未附生辰——大运「丁酉 丙申 乙未 甲午 癸巳」逆排，辛（阴年）逆排为男，与题合；
            //   辛亥年戌月之乙酉日丙子时近世唯 1971-10-27 零时（1911 年之戌月无此盘），乾造乙未运 1997–2006 含丁丑年 1997
            C("第十一章四节三·生男例 乾", arrayOf("辛", "亥", "戊", "戌", "乙", "酉", "丙", "子"), M, 1971, 1972, "从弱格", "身弱", "午未"),
            // 第十一章四节·三 生男例 续例 坤 辛亥 乙未 甲寅 辛未——「甲木日元生于未月弱，坐下寅木帮身有力，身弱用印比」「（身弱用印比）」：旺衰合、格局合
            //   （身弱格（扶抑）——阳干生于墓月以弱论；日支寅比肩不受制为根；月干乙为年干辛所克、又克月支未——受伤）；未题人名、未附生辰——讲义明题「坤、」；
            //   大运「丙申 丁酉 戊戌 己亥 庚子」顺排，辛（阴年）顺排为女，与题合；辛亥年未月之甲寅日辛未时近世唯 1971-07-28 未时（1911 年之未月无此盘），
            //   坤造戊戌运 1995–2004 含丁丑年 1997——与师言合
            C("第十一章四节三·生男例 续例 坤", arrayOf("辛", "亥", "乙", "未", "甲", "寅", "辛", "未"), F, 1971, 1972, "身弱用印比", "身弱", "子丑"),
            // 第十一章四节·例（未标题序，承「四、生女例」）绥凌董某 乾 丁未 甲辰 庚子 丙子——「月令辰土空亡，庚金日元从弱」「（从弱格）」：旺衰合（身弱）、格局合
            //   （从弱格·从官杀、从食伤（从儿）——月令辰空亡以年支未为令、未戌不生金不以印论；年支未另列，生扶皆无力）；未题乾坤、未附生辰——大运「癸卯 壬寅 辛丑 庚子 己亥」
            //   逆排，丁（阴年）逆排为男——乾造（「子水食神（儿子）」合男命食神为子）；丁未年辰月之庚子日丙子时见于 1907-04-21、1967-04-06，皆零时——乾造取 1967-04-06（辛丑运 1987–1996
            //   交脱 1997-04-27，丁丑年 1997 立春后两个余月仍在辛丑运）
            C("第十一章四节·例 绥凌董某 乾", arrayOf("丁", "未", "甲", "辰", "庚", "子", "丙", "子"), M, 1967, 1968, "从弱格", "身弱", "辰巳"),
            // 第十一章四节·例（未标题序，承「四、生女例」）绥凌史某 坤 乙巳 壬午 己未 庚午——「己土日元生于午月旺，月干壬水无根又被年干乙木化泄，时干庚金生于午月弱，己土日元从强。」「（从强格）」：旺衰合（身旺——
            //   **令之同柱干克令者虚浮无根又为邻干所化泄则不任克**，feat b0d85ce 据此盘而落；落地前月令午计二次受伤〔午未合绊、月干壬克午〕判弱）、格局合
            //   （从强格·从印）；未题乾坤、未附生辰——大运「癸未 甲申 乙酉 丙戌 丁亥」顺排，乙（阴年）顺排为女——坤造（「此女」）；乙巳年午月之己未日庚午时
            //   近世唯 1965-07-04 午时（1905 年无此盘）；讲义旬空括注「（辰巳空）」讹——己未属甲寅旬、旬空子丑，cases 以引擎之旬空锚；丙戌运 1996–2005 含庚辰年 2000、辛巳年 2001
            C("第十一章四节·例 绥凌史某 坤", arrayOf("乙", "巳", "壬", "午", "己", "未", "庚", "午"), F, 1965, 1966, "从强格", "身旺", "子丑"),
            // 第十一章四节·例（未标题序，承「五、克子女例」）上集从某 乾 甲辰 戊辰 乙未 庚辰——「乙木日元从弱。」「（从弱格）」：旺衰合（身弱）、格局合（从弱格·从财）；
            //   未题乾坤、未附生辰——大运「己巳 庚午 辛未 壬申 癸酉」顺排，甲（阳年）顺排为男——乾造；甲辰年辰月之乙未日庚辰时近世唯 1964-04-16 辰时（1904-05-01 同柱另见；
            //   2024 年无此盘）；月令辰空亡以年支辰为令、年干甲不贴日干——生扶皆无力；庚午运 1980–1989 含戊辰年 1988、辛未运 1990–1999 含丁丑年 1997；
            //   「局中无伤食星，未土之中藏火亦为子女星」——四土所藏之食伤亦为子女星之第二例所本（feat a5058aa ①）
            C("第十一章四节·例 上集从某 乾", arrayOf("甲", "辰", "戊", "辰", "乙", "未", "庚", "辰"), M, 1964, 1965, "从弱格", "身弱", "辰巳"),
            // 第十一章四节·六 无子例 藤州市王某 甲辰 戊辰 丙申 甲午——「年支辰土被制不旺，丙火日元旺。」「（身旺格）」：旺衰合（身旺）、格局合（身旺格〔扶抑〕）；
            //   未题乾坤、未附生辰与大运——暂锚乾造（生年、乾坤请师核）；甲辰年辰月之丙申日甲午时近世唯 1964-04-17 午时（1904-05-02 同柱另见；2024 年无此盘）；
            //   月令辰空亡以年支辰为令（年支与月支同字——自 fix 72a2e3f 起正作代令，原误作月令本位）；代令年支辰为年干甲所克一次、时支午火为根不受制——
            //   **旺衰之合赖『代令不帮扶而被制一次、日主另有时支不受制之比劫根者以旺论』**（据此盘而落；同式之上集从某 乙木无根，仍从弱）
            C("第十一章四节·六 无子例 藤州市王某", arrayOf("甲", "辰", "戊", "辰", "丙", "申", "甲", "午"), M, 1964, 1965, "身旺格", "身旺", "辰巳"),
        )
        // 核对循环之盘数——新盘入列，此数与存档之数须一并改。
        //   存档旺衰核对所称「一百八十二盘」自 2026-12-29 起为**去重之盘数**＝此循环去重之数（现 164——同盘重出者各占一行：例十五 上集镇战某＝第八章六例一 上集镇占某、
        //   第八章四例一 上集镇张某＝第十章三节一例 重出八章四例一）＋循环外十八（YunBoCalculatorTest「旺弱核对」二表之不在本表者十三、直接构造者二〔绥凌牟某、绥凌于某——
        //   讲义四柱自相矛盾，锚见「云博案例锚点续二」「续三」〕、补锚旺衰之三盘〔第二章例二 丙子 辛丑 丙申 戊子、三节五例 岳飞、三节十例一——断言在彼〕）。
        //   旧以「此数（行数）＋循环外十五」计：循环外实为十四、行数含同盘两行，而三盘旧唯锚格局未锚旺衰——数虽同而由来不可复核（2026-12-29 以脚本逐源枚举方觉，build/yunbo_cross6.py）
        assertEquals("核对循环之盘数", 166, cases.size)
        assertEquals("核对循环去重之盘数", 164, cases.map { it.p.joinToString("") }.distinct().size)
        assertEquals("旺衰核对之盘数（去重）＝核对循环去重之数＋循环外十八", 182, cases.map { it.p.joinToString("") }.distinct().size + 18)
        cases.forEach { c ->
            val q = c.p
            val bazi = chartOf(s(q[0]), b(q[1]), s(q[2]), b(q[3]), s(q[4]), b(q[5]), s(q[6]), b(q[7]), fromYear = c.from, toYear = c.to)
            val full = q.toList().chunked(2).joinToString(" ") { it.joinToString("") }
            assertEquals("${c.tag} 四柱", full, bazi.fullBazi)
            val yb = YunBoCalculator.analyze(bazi, null, c.gender)
            assertEquals("${c.tag} 师断：${c.shi}", c.wang, yb.wangShuai)
            assertTrue("${c.tag} 旬空：${yb.xunKongNote}", yb.xunKongNote.contains("旬空${c.kong}"))
            val old = YongShenCalculator.analyze(bazi)
            val strength = StrengthEngine.analyze(bazi)
            val teShu = TeShuGeJuCalculator.analyze(bazi)
            val jb = JinBiaoCalculator.analyze(bazi, null, c.gender)
            println(
                "[云博${c.tag}] ${bazi.birthDateTime} ${bazi.fullBazi}｜师断：${c.shi}｜云博：${yb.wangShuai}——${yb.wangShuaiNote}" +
                    "｜${yb.xunKongNote}｜地支：${yb.zhiYong.map { it.text }}｜受制：${yb.zhiLiDu.filter { it.zhi > 0 }.map { it.label + it.zhiZhi }}",
            )
            println(
                "[云博${c.tag}·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 旬空与讲义不合者二：例十七讲义注「午未空」，而丁巳日在甲寅旬、旬空子丑；四节（十七）例2 讲义注「午未空」，而戊戌日在甲午旬、旬空辰巳——待师示
        // 旺衰与讲义不合者（第七例）：第十一章一节·父母例1 学生冯某 丁巳 癸丑 壬午 壬寅——令不帮扶以弱论（月干癸为年干丁所冲、时干壬虚浮无根），
        //   师「壬水日元生于丑月虽不旺，但坐下午火……弱极逢寅木生而不起……壬水日元从强」——令不帮扶而克泄耗皆弱时综看敌我之力，待师示
        // 旺衰与讲义不合者（又一例，2026-12-31；不合之数自此九——第八例为例十七 上集张某，三节四之例2 重出从今文计，见 cases）：第十一章四节二·子女有文凭例 续例 乾 壬子 甲辰 辛巳 丙申——
        //   师「月令辰土虽二次受制，但又有日支巳火相生，仍不弱。综合平衡分析辛金日元旺」；引擎未计月令辰得日支巳之生（第六章·8「巳午火生辰戌丑未土」）以身弱论——
        //   计之则翻第七章例四 癸卯 乙丑 辛巳 丁酉（同式而师曰「为身弱命」），二例异断，待师示（判语加注 fix bd4110f）
        // 不合转合一例（2027-01-02；不合之数自此八）：第七章六例3 甲寅 丁卯 己酉 庚午——原以「化官生身三例二弱一旺，从众以弱论」计不合（其一）；
        //   同盘重出于第十一章四节·六 无子例 续例 绥凌梁某「月令卯木空亡，己土日元生于寅年看似不旺，但是月干丁火旺又化官生身。己土日元反而变旺」后，
        //   以「代令而化官生身者以旺论」转合（师语两见皆以「月令卯木空亡」起句、另二例皆月令本位；全量快照唯此盘变）
        // 年柱月柱不相配者一：例十八 丙辰年（丙年寅月应为庚寅）而月柱作戊寅——疑讲义有讹，以讲义所列四柱论（见 YunBoCalculatorTest）
        // 第七章例五：年支未与月支辰相邻，引擎依第二章·8「辰未论刑」计月支辰受伤一次——而师断「辰土在局中不受制」；辰未之刑何以不计，待师示
        // 第七章例六：月支卯为日支申所克一次、又生年支巳而泄——「卯又泄月干癸水」（月干癸生月支卯，癸被卯木旺化）
        // 第七章例八：月令亥空亡以年支寅为令，寅亥合绊寅增力——年支寅不受制，日干以旺论（「又得年干壬水生」）
        // 第七章例九：月支子（官）不受制；月支子生日支寅（「日支寅木化官生身」）；年支巳与日支寅隔位（「局中寅木不生巳火」）
        // 冯玉祥命造：日支酉二次受制——戌藏火克、时支午克（年支午隔位不计）
        // 王市长命造：时支寅落空（「时支寅木空亡」）；日支未一次受伤（丑未冲）——「日支未土一次受伤可帮助日元为用」
    }

    @Test
    fun `第十章二节七 未行大运之前流年与命局作用 庄某辛巳年 张某壬辰年`() {
        fun s(c: String) = HeavenlyStem.entries.first { it.chinese == c }
        fun b(c: String) = EarthlyBranch.entries.first { it.chinese == c }
        // 二节七例2 绥凌某儿童庄某（＝第七章·七例3 重出）戊寅 壬戌 辛丑 戊子（1998）：「辛巳年命主尚未行运。巳火直接作用于命局，
        //   巳火泄寅木不吉，寅木受伤戌土无制此年命主患白血病严重。」——引擎：首运自 2004 年起，辛巳年（2001）在首运之前，列于「起运前之流年」
        val zhuang = chartOf(s("戊"), b("寅"), s("壬"), b("戌"), s("辛"), b("丑"), s("戊"), b("子"), fromYear = 1998, toYear = 1998)
        val yz = YunBoCalculator.analyze(zhuang, DaYunCalculator.compute(zhuang, Gender.MALE), Gender.MALE)
        assertEquals("1998-10-21T00:00", zhuang.birthDateTime.toString())
        assertTrue("${yz.yuns.first().yearRange}", yz.yuns.first().yearRange.startsWith("2004"))
        // 寅受伤则一——引擎以「巳火弱，论刑（木多火塞），两方均受伤」言之，师以「巳火泄寅木」言之，何者为是待师示
        assertTrue("${yz.qiYunQianLiuNianZhi}", yz.qiYunQianLiuNianZhi.any { it.startsWith("2001辛巳：流年支巳与命局年支寅（寅巳）") })
        assertEquals("身弱", yz.wangShuai) // 「辛金日元虽弱却不从弱」
        assertEquals("身弱格（扶抑）", yz.geJu)
        // 二节七例1 绥凌粮库张某 辛卯 戊戌 己丑 丙寅（1951）：「壬辰年命主尚未行运。辰土作用于命局，辰土冲戌土合绊寅卯木。」
        //   ——引擎：首运自 1954 年起，壬辰年（1952）列于「起运前之流年」：辰冲月支戌；辰与年支卯、时支寅成三会东方木局（以互绊论）
        val zhang = chartOf(s("辛"), b("卯"), s("戊"), b("戌"), s("己"), b("丑"), s("丙"), b("寅"), fromYear = 1951, toYear = 1951)
        val yz2 = YunBoCalculator.analyze(zhang, DaYunCalculator.compute(zhang, Gender.MALE), Gender.MALE)
        assertEquals("1951-10-16T03:00", zhang.birthDateTime.toString())
        assertTrue("${yz2.yuns.first().yearRange}", yz2.yuns.first().yearRange.startsWith("1954"))
        assertTrue("${yz2.qiYunQianLiuNianZhi}", yz2.qiYunQianLiuNianZhi.any { it.startsWith("1952壬辰：流年支辰冲命局月支戌（辰戌相冲）") })
        assertTrue("${yz2.qiYunQianLiuNianZhi}", yz2.qiYunQianLiuNianZhi.any { it.startsWith("1952壬辰：流年支辰与命局年支卯、时支寅成三会东方木局") })
        // 二节七例三 上集镇某儿童张某 癸未 丁巳 丙午 戊戌（2003）：「癸未年，命主尚未行运。癸水官星直接克日元丙火绊戊土不吉」——
        //   引擎：首运自 2012 年起；起运前之流年干列「流年干癸克日干丙」「流年干癸合命局时干戊」（第十章·四「大运流年对命局中的天干地支有
        //   刑、冲、合、害、泄、生、克、帮的作用关系」——干之克、生、泄、帮自此列之，四冲与五合仍另列）
        val ertong = chartOf(s("癸"), b("未"), s("丁"), b("巳"), s("丙"), b("午"), s("戊"), b("戌"), fromYear = 2003, toYear = 2003)
        val ye = YunBoCalculator.analyze(ertong, DaYunCalculator.compute(ertong, Gender.MALE), Gender.MALE)
        assertEquals("2003-06-02T19:00", ertong.birthDateTime.toString())
        assertTrue("${ye.yuns.first().yearRange}", ye.yuns.first().yearRange.startsWith("2012"))
        val guiWei = ye.qiYunQianLiuNianGan.filter { it.startsWith("2003癸未：") }
        assertTrue("$guiWei", guiWei.any { it.startsWith("2003癸未：流年干癸克日干丙·力小（异性相克力小）") }) // 「癸水官星直接克日元丙火」
        assertTrue("$guiWei", guiWei.any { it.startsWith("2003癸未：流年干癸合命局时干戊（戊癸合化火）") }) // 「绊戊土」
        assertTrue("$guiWei", guiWei.any { it.startsWith("2003癸未：流年干癸帮年干癸（同属水）") })
        assertEquals(
            listOf(
                "2003癸未：流年干癸帮年干癸（同属水）",
                "2003癸未：流年干癸克月干丁·力大（同性相克力大）", // 丁癸四冲之对——冲（另列）、克并陈（六亲作用论例9「庚金官星直接克日元甲木」）
                "2003癸未：流年干癸克日干丙·力小（异性相克力小）",
            ),
            ye.qiYunQianLiuNianGan.filter { it.startsWith("2003癸未：流年干癸") && !it.contains("合命局") && !it.contains("冲命局") },
        )
        // 第十章四节·六例2 儿童张某——同盘重出（此为其节文——「相对论」之例；核对数不另计）：「丙火日元生于巳月旺，年干癸水弱又被坐下未土克制已无力，丙火日元从强。
        //   时干戊土旺又有戌土强根也为用。为从强用伤食。局中癸水虽弱又受制，但在从强格中必有不吉之处。癸未当年，命主尚未行运。癸水冲丁火合戊土不吉，
        //   命主当年因肠套叠而手术。（在水旺之亥月。）」——前例未补之条：从强用伤食之注、年支未克年干癸、流年干癸冲月干丁
        assertEquals("从强格·从比", ye.geJu) // 「丙火日元从强」
        assertTrue(ye.geJuNotes[0], ye.geJuNotes[0].contains("食伤年支未、时干戊、时支戌泄身为用——从强用伤食——从强格·从比。")) // 「为从强用伤食」「时干戊土旺又有戌土强根也为用」
        assertEquals(listOf("年支未土克年干癸水·力大（同性）——地支作用天干，年干癸减力"), ye.tongZhuNotes) // 「年干癸水弱又被坐下未土克制已无力」
        assertEquals(
            listOf("2003癸未：流年干癸冲命局月干丁：丁癸相冲——相冲双方均减力，旺者减力小，弱者减力大（癸之水力弱，减力大）"),
            ye.qiYunQianLiuNianGan.filter { it.startsWith("2003癸未：") && it.contains("冲命局") },
        ) // 「癸水冲丁火」
        assertEquals(
            listOf("2003癸未：流年干癸合命局时干戊（戊癸合化火）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
            ye.qiYunQianLiuNianGan.filter { it.startsWith("2003癸未：") && it.contains("合命局") },
        ) // 「合戊土」
        // 「局中癸水虽弱又受制，但在从强格中必有不吉之处」——相对论（通则未授细则，不落）；「因肠套叠而手术」「在水旺之亥月」——应事、流月（未授），不判
        // 第十章四节·七例1 黑龙江王某 乙巳 庚辰 戊午 甲寅（1965-05-04 寅时；逆排，乙阴年生男）：大运「己卯 戊寅 丁丑 丙子 乙亥」；「戊土日元生于辰月弱，坐下午火
        //   生于辰月弱逢寅木生而不起，午火担不起命局用神之力，戊土日元顺其自然从弱。辰土财星在局中晦火作用非凡，故此命大富。午火，巳火印星弱又受制，
        //   此人名气必大。丁丑大运，丁火泄年干乙木大吉。此运为吉运，此运必发财，出名，名气很大。乙木被制庚金泄身有力，此运发财必与庚金食神有关。
        //   食神代表口才与技术，现在的社会重视文化科技与言论自由，命主才会有如此高的格局。丙子大运，亦为佳运」——旺衰合；格局不合（师从弱格；引擎身弱格（扶抑）：
        //   年支巳、日支午各受制一次——辰晦火——犹计有力；寅午合绊引擎记日支午增力，师曰「逢寅木生而不起」）；运之条皆合
        val wangHL = chartOf(s("乙"), b("巳"), s("庚"), b("辰"), s("戊"), b("午"), s("甲"), b("寅"), fromYear = 1965, toYear = 1965)
        val yWangHL = YunBoCalculator.analyze(wangHL, DaYunCalculator.compute(wangHL, Gender.MALE), Gender.MALE)
        assertEquals("1965-05-04T03:00", wangHL.birthDateTime.toString())
        assertEquals(listOf("己卯运", "戊寅运", "丁丑运", "丙子运", "乙亥运"), yWangHL.yuns.take(5).map { it.yunName })
        assertEquals("日柱戊午属甲寅旬——旬空子丑", yWangHL.xunKongNote) // 「（子丑空）」
        assertEquals("身弱", yWangHL.wangShuai) // 「戊土日元生于辰月弱」
        assertEquals("身弱格（扶抑）", yWangHL.geJu) // 师「戊土日元顺其自然从弱」——不合
        assertEquals(1, yWangHL.zhiLiDu.first { it.label == "年支巳" }.zhi) // 「巳火印星弱又受制」
        assertEquals(1, yWangHL.zhiLiDu.first { it.label == "日支午" }.zhi) // 「午火……弱」
        assertEquals("月支辰泄年支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", yWangHL.zhiYong.first { it.pair == "年支巳—月支辰" }.text) // 「辰土……晦火作用非凡」
        assertEquals("月支辰泄日支午——辰丑土之中藏水，不克水、泄火（晦火），午火减力", yWangHL.zhiYong.first { it.pair == "月支辰—日支午" }.text)
        assertTrue("${yWangHL.zhiYong}", yWangHL.zhiYong.first { it.pair == "日支午—时支寅" }.text.startsWith("寅午合绊（生地半合·合化火）——日支午增力、时支寅减力")) // 「逢寅木生」
        assertEquals(
            listOf("乙庚相合·合化金（二七之合）——命局相邻二干不以化论，相合为互绊", "庚克乙·力小（异性相克力小）"),
            yWangHL.ganGuanXi[0].actions,
        ) // 「乙木被制庚金泄身有力」
        val dingChou7 = yWangHL.yuns.single { it.yunName.startsWith("丁丑") }
        assertEquals("1994-2003", dingChou7.yearRange)
        assertEquals("运支丑虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", dingChou7.yunKongNote)
        assertEquals(
            listOf(
                "运干丁泄年干乙（年干乙生运干丁）·力大（同性相生力大）",
                "运干丁克月干庚·力小（异性相克力小）",
                "运干丁生日干戊·力小（异性相生力小）",
                "运干丁泄时干甲（时干甲生运干丁）·力小（异性相生力小）",
            ),
            dingChou7.yunGanNotes,
        ) // 「丁丑大运，丁火泄年干乙木」
        assertTrue("${dingChou7.yunZhiShengKeNotes}", dingChou7.yunZhiShengKeNotes.contains("运支丑泄命局日支午——辰丑土之中藏水，不克水、泄火（晦火）"))
        assertEquals("2004-2013", yWangHL.yuns.single { it.yunName.startsWith("丙子") }.yearRange) // 「丙子大运，亦为佳运」
        // 「此运必发财，出名」「故此命大富」「此人名气必大」——运断吉凶，不判；「辰土财星」——戊土日主辰为比肩（辰丑不帮扶），师曰财星——待问；
        // 社会现实性之总说（「什么时期创造什么样的八字」）——通则，不落
        // 第十章四节·七例2 伟人邓某 甲辰 壬申 戊子 庚申（1904-08-22 申时；顺排，甲阳年生男）：大运「癸酉 甲戌 乙亥 丙子 丁丑 戊寅 己卯 庚辰 辛巳」；「此命从弱格，
        //   年干甲木克制辰土作用非凡，故为高官。子水财星旺所以此人当权时人民富足，食神旺生财代表着富裕的原因为科技兴国。此人当权之时人民富余，重视科教兴国。
        //   壬水旺被甲木泄亦说明此阶段富裕的同时难免有个别贪官出现」——旺衰、格局皆合；取象（社会现实性）不判
        val deng7 = chartOf(s("甲"), b("辰"), s("壬"), b("申"), s("戊"), b("子"), s("庚"), b("申"), fromYear = 1904, toYear = 1904)
        val yDeng7 = YunBoCalculator.analyze(deng7, DaYunCalculator.compute(deng7, Gender.MALE), Gender.MALE)
        assertEquals("1904-08-22T15:00", deng7.birthDateTime.toString())
        assertEquals(listOf("癸酉运", "甲戌运", "乙亥运", "丙子运", "丁丑运", "戊寅运", "己卯运", "庚辰运"), yDeng7.yuns.take(8).map { it.yunName }) // 讲义列九步，引擎排八步
        assertEquals("日柱戊子属甲申旬——旬空午未", yDeng7.xunKongNote) // 「（午未空）」
        assertEquals("身弱", yDeng7.wangShuai) // 「此命从弱格」
        assertEquals("从弱格·从食伤（从儿）", yDeng7.geJu) // 师「从弱格」
        assertEquals(
            listOf(
                "年干甲木克年支辰土·力大（同性）——天干作用地支，年支辰减力",
                "日干戊土克日支子水·力大（同性）——天干作用地支，日支子减力",
            ),
            yDeng7.tongZhuNotes,
        ) // 「年干甲木克制辰土作用非凡」
        assertEquals("月干壬生年干甲——壬水生甲木，月干壬水被年干甲木化泄", yDeng7.ganHuaNotes[0]) // 「壬水旺被甲木泄」
        assertEquals("月支申生月干壬——申金生壬水，月支申金被月干壬水化泄", yDeng7.huaNotes[0]) // 「食神旺生财」
        assertEquals(2, yDeng7.zhiLiDu.first { it.label == "日支子" }.zeng) // 「子水财星旺」——申子合绊者二
        assertEquals(2, yDeng7.zhiYong.count { it.text.startsWith("申子合绊（生地半合·合化水）——") })
        // 「故为高官」「人民富足」「富裕的原因为科技兴国」「难免有个别贪官出现」——社会现实性之取象，不判
        // 第十章四节·八例 泥尔河赵某 癸巳 庚申 丙午 庚寅（1953-08-23 寅时；逆排，癸阴年生男；起运「58.6 68.6 78.6 88.6 98.6」）：大运「己未 戊午 丁巳 丙辰 乙卯」；
        //   「月令申金二次受制不旺，但是月干庚金及时干庚金耗身，丙火日元生于申月又弱，丙火日元弱取坐下午火及年支巳火帮身为用。此命身弱，年干癸水官星泄月干庚金
        //   启了好作用为官命，或者说癸水不克日元丙火。为村支书记，申金偏财二次受制，此命偏富，二婚命。丁巳大运，己未年、未土合绊巳火、午火。申金财星无制此年丧妻，
        //   偏才为忌不受制，财星作用不利时先应妻子。丁巳大运、壬戌年，戌土合绊午火泄巳火、申金偏财无制、此年丧父。乙卯大运、戊寅年，戊土合绊癸水官星此年升为村支书」
        //   ——旺衰、格局皆不合（师身弱用印比；引擎身旺·身旺格（扶抑）：日支午为坐下之根、不受制——「日主有强根」之基线；试「月干、时干皆克泄耗贴身者不以强根论旺」
        //   则第七章例三翻异，故不落）；命局与运岁之条皆合
        val zhao8 = chartOf(s("癸"), b("巳"), s("庚"), b("申"), s("丙"), b("午"), s("庚"), b("寅"), fromYear = 1953, toYear = 1953)
        val yZhao8 = YunBoCalculator.analyze(zhao8, DaYunCalculator.compute(zhao8, Gender.MALE), Gender.MALE)
        assertEquals("1953-08-23T03:00", zhao8.birthDateTime.toString())
        assertEquals(listOf("己未运", "戊午运", "丁巳运", "丙辰运", "乙卯运"), yZhao8.yuns.take(5).map { it.yunName })
        assertTrue(yZhao8.yuns[0].yearRange, yZhao8.yuns[0].yearRange.startsWith("1958")) // 「58.6」
        assertEquals("日柱丙午属甲辰旬——旬空寅卯（局中时支寅空亡）", yZhao8.xunKongNote) // 「（寅卯空）」——时支寅空
        assertEquals(2, yZhao8.zhiLiDu.first { it.label == "月支申" }.zhi) // 「月令申金二次受制」「申金偏财二次受制」（巳申合绊、日支午克）
        assertEquals("身旺", yZhao8.wangShuai) // 师「丙火日元弱」——不合
        assertEquals("身旺格（扶抑）", yZhao8.geJu) // 师「身弱用印比」——不合
        assertEquals("月干庚生年干癸——庚金生癸水，月干庚金被年干癸水化泄", yZhao8.ganHuaNotes[0]) // 「年干癸水官星泄月干庚金」
        assertEquals(listOf("庚生癸·力小（异性相生力小）"), yZhao8.ganGuanXi[0].actions) // 「癸水不克日元丙火」——年干不与日干直接作用
        val dingSi8 = yZhao8.yuns.single { it.yunName.startsWith("丁巳") }
        assertEquals("1978-1987", dingSi8.yearRange) // 「78.6」
        assertTrue("${dingSi8.liuNianZhiNotes}", dingSi8.liuNianZhiNotes.contains("1979己未：流年支未与命局年支巳、日支午成三会南方火局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论")) // 「未土合绊巳火、午火」
        assertTrue("${dingSi8.liuNianZhiNotes}", dingSi8.liuNianZhiNotes.contains("1979己未：流年支未合命局日支午（午未合绊·六合·合化土）——未增力、午减力"))
        assertTrue("${dingSi8.liuNianZhiNotes}", dingSi8.liuNianZhiNotes.contains("1982壬戌：流年支戌合命局日支午（午戌合绊·墓地半合·合化火）——戌增力、午减力")) // 「戌土合绊午火」
        assertTrue("${dingSi8.liuNianZhiShengKeNotes}", dingSi8.liuNianZhiShengKeNotes.contains("1982壬戌：流年支戌泄命局年支巳（命局年支巳生戌）")) // 「泄巳火」
        val yiMao8 = yZhao8.yuns.single { it.yunName.startsWith("乙卯") }
        assertEquals("1998-2007", yiMao8.yearRange) // 「98.6」
        assertTrue("${yiMao8.liuNianNotes}", yiMao8.liuNianNotes.contains("1998戊寅：流年干戊合命局年干癸（戊癸合化火）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化")) // 「戊土合绊癸水官星」
        // 「此年丧妻」「此年丧父」「此年升为村支书」「二婚命」「偏富」——双重性（财星先应妻、后应父）之应事，不判
        // 第十章四节·九例1 书中命例 辛亥 庚寅 丙戌 辛卯（1971-03-02 卯时；讲义未列大运——壬辰为顺排第二步、甲午为第四步，辛阴年生女，锚为坤造）：
        //   讲义标「（身旺格）」而文曰「局中庚、辛金在天干无根，年支亥水生月令寅木不克身，丙火日元从旺格」——从其文；「壬辰大运，壬丙相冲。辰土绊住寅卯木。
        //   印星受制此运克母。丁卯年，寅卯辰三会绊卯正印母去世，寅偏印受制爷爷去世。甲午大运，寅午戌三合绊不吉，甲冲庚凶。甲申年，甲冲庚，申冲寅，
        //   姐姐被有癫痫病的姐夫打死。戌为姐姐，寅木克戌土为戌土的官星即代表姐夫，寅木亦代表头部，申冲寅姐夫有癫痫病。……姐夫用金属打死姐姐」——
        //   旺衰、格局皆合（自本例「财官支与生扶之支六合合绊而令其增力者不碍从强」落地）；运岁之条皆合
        val shu9 = chartOf(s("辛"), b("亥"), s("庚"), b("寅"), s("丙"), b("戌"), s("辛"), b("卯"), fromYear = 1971, toYear = 1971)
        val yShu9 = YunBoCalculator.analyze(shu9, DaYunCalculator.compute(shu9, Gender.FEMALE), Gender.FEMALE)
        assertEquals("1971-03-02T05:00", shu9.birthDateTime.toString())
        assertEquals(listOf("辛卯运", "壬辰运", "癸巳运", "甲午运", "乙未运"), yShu9.yuns.take(5).map { it.yunName })
        assertEquals("日柱丙戌属甲申旬——旬空午未", yShu9.xunKongNote) // 「（午未空）」
        assertEquals("身旺", yShu9.wangShuai) // 「丙火日元从旺格」
        assertEquals("从强格·从印", yShu9.geJu) // 从其文（讲义标「身旺格」）
        assertTrue("${yShu9.zhiYong}", yShu9.zhiYong.first { it.pair == "年支亥—月支寅" }.text.startsWith("寅亥合绊（六合·合化木）——年支亥减力、月支寅增力")) // 「年支亥水生月令寅木不克身」
        val renChen9 = yShu9.yuns.single { it.yunName.startsWith("壬辰") }
        assertEquals("1982-1991", renChen9.yearRange) // 丁卯年（1987）在其中
        assertTrue(renChen9.chongNote, renChen9.chongNote.startsWith("运干壬冲命局日干丙：丙壬相冲")) // 「壬辰大运，壬丙相冲」
        assertTrue("${renChen9.yunZhiNotes}", renChen9.yunZhiNotes.contains("运支辰与命局月支寅、时支卯成三会东方木局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论")) // 「辰土绊住寅卯木」
        assertTrue("${renChen9.liuNianZhiNotes}", renChen9.liuNianZhiNotes.contains("1987丁卯：流年支卯与运支辰、命局月支寅成三会东方木局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论")) // 「丁卯年，寅卯辰三会」
        assertTrue("${renChen9.liuNianZhiNotes}", renChen9.liuNianZhiNotes.contains("1987丁卯：流年支卯合命局日支戌（卯戌合绊·六合·合化火）——两方均减力"))
        val jiaWu9 = yShu9.yuns.single { it.yunName.startsWith("甲午") }
        assertEquals("2002-2011", jiaWu9.yearRange) // 甲申年（2004）在其中
        assertTrue(jiaWu9.chongNote, jiaWu9.chongNote.startsWith("运干甲冲命局月干庚：甲庚相冲")) // 「甲冲庚凶」
        assertTrue("${jiaWu9.yunZhiNotes}", jiaWu9.yunZhiNotes.contains("运支午与命局月支寅、日支戌成三合火局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）")) // 「寅午戌三合绊」
        assertEquals("2004甲申：流年干甲冲命局月干庚：甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（庚之金力弱，减力大）", jiaWu9.liuNianNotes.single { it.startsWith("2004甲申：") }) // 「甲申年，甲冲庚」
        assertEquals("2004甲申：流年支申冲命局月支寅（寅申相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤", jiaWu9.liuNianZhiNotes.single { it.startsWith("2004甲申：") }) // 「申冲寅」
        // 「戌为姐姐，寅木克戌土为戌土的官星即代表姐夫」「姐夫用金属打死姐姐」「母去世」「爷爷去世」——变通规律之取象、应事，不判
        // 第十章四节·九例2 书中例坤 丙戌 丁酉 庚戌 壬午（1946-10-03 午时；逆排，丙阳年生女；辽宁易友提供）：「此命从弱，壬水食神为子，午火为壬水的偏财即代表女人钱财，
        //   午火为用壬水克坐下午火必不吉，戌土为壬水的官星不克壬水子有官灾。子的官灾与女人或钱财有关。壬辰大运，辰冲戌戌减力不吉，戌减力制庚金力小，庚有力生壬旺，
        //   壬旺克午有力子有官灾，另外壬运壬合丁冲丙子官灾在外面发生。子有官灾的原因在自己没有头脑（庚为壬的印）。辛卯大运，丙戌年，卯合绊戌大凶，夫亡。……
        //   实际此人之夫患胃癌死与丙戌年巳月，其子犯强奸在辰运入狱至今未出」——旺衰、格局皆合；运岁之条皆合。【疑讹】「死与丙戌年」当作「死于丙戌年」
        val kun92 = chartOf(s("丙"), b("戌"), s("丁"), b("酉"), s("庚"), b("戌"), s("壬"), b("午"), fromYear = 1946, toYear = 1946)
        val yKun92 = YunBoCalculator.analyze(kun92, DaYunCalculator.compute(kun92, Gender.FEMALE), Gender.FEMALE)
        assertEquals("1946-10-03T11:00", kun92.birthDateTime.toString())
        assertEquals(listOf("丙申运", "乙未运", "甲午运", "癸巳运", "壬辰运", "辛卯运"), yKun92.yuns.take(6).map { it.yunName })
        assertEquals("日柱庚戌属甲辰旬——旬空寅卯", yKun92.xunKongNote) // 「（寅卯空）」
        assertEquals(3, yKun92.zhiLiDu.first { it.label == "月支酉" }.zhi) // 月令酉三次受制（年支戌克、日支戌克、月干丁克）
        assertEquals("身弱", yKun92.wangShuai) // 「此命从弱」
        assertEquals("从弱格·从官杀", yKun92.geJu)
        assertEquals(
            listOf(
                "月干丁火克月支酉金·力大（同性）——天干作用地支，月支酉减力",
                "日支戌克日干庚——未戌土之中藏火，克金·力大（同性）",
                "时干壬水克时支午火·力大（同性）——天干作用地支，时支午减力",
            ),
            yKun92.tongZhuNotes,
        ) // 「壬水克坐下午火」
        assertEquals(listOf("庚生壬·力大（同性相生力大）"), yKun92.ganGuanXi[2].actions) // 「庚有力生壬」
        val renChen92 = yKun92.yuns.single { it.yunName.startsWith("壬辰") }
        assertEquals("1995-2004", renChen92.yearRange) // 「在辰运入狱」
        assertTrue(renChen92.heNote, renChen92.heNote.startsWith("运干壬合命局月干丁（丁壬合化木）")) // 「壬合丁」
        assertTrue(renChen92.chongNote, renChen92.chongNote.startsWith("运干壬冲命局年干丙：丙壬相冲")) // 「冲丙」
        assertEquals(
            listOf(
                "运支辰冲命局年支戌（辰戌相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
                "运支辰合命局月支酉（辰酉合绊·六合·合化金）——酉增力、辰减力；然月支酉在原局已受制（很弱），亦减力（土多金埋）",
                "运支辰冲命局日支戌（辰戌相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
            ),
            renChen92.yunZhiNotes,
        ) // 「辰冲戌戌减力」
        val xinMao92 = yKun92.yuns.single { it.yunName.startsWith("辛卯") }
        assertEquals("2005-2014", xinMao92.yearRange) // 丙戌年（2006）在其中
        assertEquals("运支卯虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", xinMao92.yunKongNote)
        assertEquals(
            listOf(
                "运支卯合命局年支戌（卯戌合绊·六合·合化火）——两方均减力",
                "运支卯冲命局月支酉（卯酉相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
                "运支卯合命局日支戌（卯戌合绊·六合·合化火）——两方均减力",
            ),
            xinMao92.yunZhiNotes,
        ) // 「卯合绊戌」
        assertEquals("2006丙戌：流年干丙冲命局时干壬：丙壬相冲——相冲双方均减力，旺者减力小，弱者减力大（壬之水力弱，减力大）", xinMao92.liuNianNotes.single { it.startsWith("2006丙戌：") })
        // 「子有官灾」「夫亡」「戌土为胃卯为肝」「死于丙戌年巳月」——变通规律之取象、应事与流月，不判
        // 第十章四节·九例3 周某 癸卯 甲子 丁酉 辛丑（1963-12-20 丑时；讲义未标乾坤、未列大运，暂以乾造锚之）：「此命身弱用印。局中酉金偏财为父，子水泄酉金
        //   起了好作用，父有些能力，子水为酉金的伤官，伤官代表口才有关的职业。实际上父为教师。从酉金的角度去分析六亲即为变通之法」——旺衰、格局皆合；取象不判
        val zhou93 = chartOf(s("癸"), b("卯"), s("甲"), b("子"), s("丁"), b("酉"), s("辛"), b("丑"), fromYear = 1963, toYear = 1964)
        val yZhou93 = YunBoCalculator.analyze(zhou93, DaYunCalculator.compute(zhou93, Gender.MALE), Gender.MALE)
        assertEquals("1963-12-20T01:00", zhou93.birthDateTime.toString())
        assertEquals("日柱丁酉属甲午旬——旬空辰巳", yZhou93.xunKongNote) // 「（辰巳空）」
        assertEquals("身弱", yZhou93.wangShuai) // 「此命身弱用印」
        assertEquals("身弱格（扶抑）", yZhou93.geJu)
        assertTrue(yZhou93.geJuNotes[0], yZhou93.geJuNotes[0].contains("有力之生扶——月干甲（贴日干、坐下有根、无伤——有力）；无力之生扶：年支卯（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））")) // 「用印」
        assertEquals("日支酉金生月支子水·力小（异性相生力小）", yZhou93.zhiYong.first { it.pair == "月支子—日支酉" }.text) // 「子水泄酉金」
        // 「酉金偏财为父」「子水为酉金的伤官，伤官代表口才有关的职业……父为教师」——变通规律之取象，不判
        // 第十章四节·九例4 风尘女子 庚午 戊子 戊辰 乙卯（1990-12-29 卯时；女命；讲义未列大运）：「此命从弱格易判。年支午为忌，月令子水克之大吉，辰土制子水不吉，财发必是辰土
        //   被制之时。时支卯木克辰土大吉，也就是说官星对财有力，因官而得财。辰五行为土，代表腹部器官，亦代表女性器官。官星通过女性器官而使此女子发财，自然为风尘女子。
        //   局中官旺此女客人不少，庚金泄戊为用此女口齿伶俐。但此女堕为风尘只是阶段性的」——旺衰、格局皆不合（师从弱格；引擎身旺·身旺格（扶抑）：月令子三次受制——子午相冲、
        //   子辰合绊、月干戊克——依「月令三次受伤、不足以制身——日元反旺」之基线；试「日主须另有生扶可恃方反旺」则滴天髓例等三盘翻异，故不落）；命局之条皆合
        val feng94 = chartOf(s("庚"), b("午"), s("戊"), b("子"), s("戊"), b("辰"), s("乙"), b("卯"), fromYear = 1990, toYear = 1991)
        val yFeng94 = YunBoCalculator.analyze(feng94, DaYunCalculator.compute(feng94, Gender.FEMALE), Gender.FEMALE)
        assertEquals("1990-12-29T05:00", feng94.birthDateTime.toString())
        assertEquals("日柱戊辰属甲子旬——旬空戌亥", yFeng94.xunKongNote) // 「（戌亥空）」
        assertEquals(3, yFeng94.zhiLiDu.first { it.label == "月支子" }.zhi) // 月令子三次受制（子午相冲、子辰合绊、月干戊克）
        assertEquals("身旺", yFeng94.wangShuai) // 师「此命从弱格易判」——不合
        assertEquals("身旺格（扶抑）", yFeng94.geJu) // 师从弱格——不合
        assertEquals("子午相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（年支午弱，受伤）", yFeng94.zhiYong.first { it.pair == "年支午—月支子" }.text) // 「年支午为忌，月令子水克之大吉」
        assertEquals(
            "子辰合绊（墓地半合·合化水）——两方均减力〔第十章·二：相合为双方均受伤，月支子旺受伤力轻、日支辰弱受伤力重〕",
            yFeng94.zhiYong.first { it.pair == "月支子—日支辰" }.text,
        ) // 「辰土制子水不吉」——引擎作子辰合绊
        assertEquals("时支卯木克日支辰土·力小（异性相克力小）", yFeng94.zhiYong.first { it.pair == "时支卯—日支辰" }.text) // 「时支卯木克辰土大吉」
        assertEquals(
            listOf(
                "年支午火克年干庚金·力大（同性）——地支作用天干，年干庚减力",
                "月干戊土克月支子水·力大（同性）——天干作用地支，月支子减力",
            ),
            yFeng94.tongZhuNotes,
        )
        assertEquals("月干戊生年干庚——戊土生庚金，月干戊土被年干庚金化泄", yFeng94.ganHuaNotes[0]) // 「庚金泄戊为用」
        // 「因官而得财」「官星通过女性器官而使此女子发财……风尘女子」「客人不少」「口齿伶俐」「只是阶段性的」——取象、应事，不判
        // 第十章四节·十例1 上集政府某干部 壬寅 戊申 己丑 甲子——同盘重出（第十章二节二例一 绥凌高某；此为其节文——「大运流年自然运行规律」之例；核对数不另计）：
        //   「此命为官，但易有官灾。首先断出那步大运为利官运。辛亥大运，亥水泄申金合寅木官星大吉，此运为升官运。乙亥流年，亥水合寅木官星提升。辛亥大运之前的
        //   庚戌运也为利官运，但不会象辛亥运一样。此运亥年只不过是工作顺利升小官。戊寅流年又是寅亥正合大吉升官。有些易友认为是用神到位，而实际上用神到位有时应吉
        //   有时应凶。壬子大运，壬午流年，二壬水用神到位却出官灾……出官灾的原因是子水离开又被午冲甲木无生」——格局不合同前（师从弱格、引擎身弱格（扶抑）：月干戊得申中藏戊为根）；
        //   运岁之条皆合——前例未锚
        val ganBu10 = chartOf(s("壬"), b("寅"), s("戊"), b("申"), s("己"), b("丑"), s("甲"), b("子"), fromYear = 1962, toYear = 1962)
        val yGanBu10 = YunBoCalculator.analyze(ganBu10, DaYunCalculator.compute(ganBu10, Gender.MALE), Gender.MALE)
        assertEquals("1962-08-19T00:00", ganBu10.birthDateTime.toString())
        assertEquals(listOf("己酉运", "庚戌运", "辛亥运", "壬子运", "癸丑运"), yGanBu10.yuns.take(5).map { it.yunName })
        assertEquals("日柱己丑属甲申旬——旬空午未", yGanBu10.xunKongNote) // 「（午未空）」
        assertEquals("身弱", yGanBu10.wangShuai)
        assertEquals("身弱格（扶抑）", yGanBu10.geJu) // 师「（从弱格）」——不合（同二节二例一）
        assertTrue("${yGanBu10.ganGuanXi[2].actions}", yGanBu10.ganGuanXi[2].actions.contains("甲己相合·合化土（一六之合）——命局相邻二干不以化论，相合为互绊")) // 「此命为官」（二节二例一「时干甲木官星合身」）
        assertEquals("寅申相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（年支寅弱，受伤）", yGanBu10.zhiYong.first { it.pair == "年支寅—月支申" }.text)
        val xinHai10 = yGanBu10.yuns.single { it.yunName.startsWith("辛亥") }
        assertEquals("1989-1998", xinHai10.yearRange) // 乙亥年（1995）、戊寅年（1998）在其中
        assertTrue("${xinHai10.yunZhiNotes}", xinHai10.yunZhiNotes.contains("运支亥合命局年支寅（寅亥合绊·六合·合化木）——寅增力、亥减力；然年支寅在原局已受制（很弱），亦减力（水多木漂）")) // 「亥水合寅木官星」
        assertTrue("${xinHai10.yunZhiShengKeNotes}", xinHai10.yunZhiShengKeNotes.contains("运支亥泄命局月支申（命局月支申生亥）")) // 「亥水泄申金」
        assertTrue("${xinHai10.liuNianZhiNotes}", xinHai10.liuNianZhiNotes.contains("1995乙亥：流年支亥合命局年支寅（寅亥合绊·六合·合化木）——寅增力、亥减力；然年支寅在原局已受制（很弱），亦减力（水多木漂）")) // 「乙亥流年，亥水合寅木官星提升」
        assertTrue("${xinHai10.liuNianDuiYunNotes}", xinHai10.liuNianDuiYunNotes.contains("1998戊寅：流年支寅合运支亥（寅亥合绊·六合·合化木）——寅增力、亥减力")) // 「戊寅流年又是寅亥正合」
        val gengXu10 = yGanBu10.yuns.single { it.yunName.startsWith("庚戌") }
        assertEquals("1979-1988", gengXu10.yearRange) // 亥年（癸亥 1983）在其中
        assertTrue("${gengXu10.liuNianZhiNotes}", gengXu10.liuNianZhiNotes.contains("1983癸亥：流年支亥合命局年支寅（寅亥合绊·六合·合化木）——寅增力、亥减力；然年支寅在原局已受制（很弱），亦减力（水多木漂）")) // 「此运亥年……升小官」
        val renZi10 = yGanBu10.yuns.single { it.yunName.startsWith("壬子") }
        assertEquals("1999-2008", renZi10.yearRange) // 壬午年（2002）在其中
        assertTrue("${renZi10.laiYunNote}", renZi10.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干壬即命局年干壬、支子即命局时支子——运岁干支与大运流年直接作用时，以命局之干支被作用论；干支同时离开此运必不吉（师断，引擎不判吉凶）")) // 「子水离开」
        assertTrue("${renZi10.liuNianZhiNotes}", renZi10.liuNianZhiNotes.contains("2002壬午：流年支午冲命局时支子（子午相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤")) // 「又被午冲」
        assertEquals(listOf("2002壬午：流年干壬帮年干壬（同属水）", "2002壬午：流年干壬生时干甲·力大（同性相生力大）"), renZi10.liuNianGanNotes.filter { it.startsWith("2002壬午：") }) // 「二壬水用神到位」
        // 「用神到位有时应吉有时应凶」「出官灾」——运断吉凶，不判；总说（「大运流年根本就不分虚实」「流年与命局作用必须以大运为前提」）——通则，不落
        // 第十章四节·十一例3 书中官灾一例 壬寅 戊申 己丑 甲子——同盘重出（二节二例一 绥凌高某、四节十例1 上集政府某干部；第三次；核对数不另计）：
        //   「己土日元为从弱，取财官伤为用。局中寅木、甲木官星均逢生，甲木又合身，命主为官。但寅木官星被申金冲伤不吉易有官灾。壬子大运，壬离开寅变弱不吉，
        //   但壬能生甲木吉，子离开不吉，但可化申金大吉，可以看出此运即升官又易出官灾。壬午年，午火冲时支子大凶，子水受伤不生甲木官星，午火又泄年支寅木官星，
        //   此年因行贿被免职入狱3 个月。午为忌被下属告发。二壬水为实用相同却应凶，看来一些所谓的虚实之论并非可取」——前例未补之条：壬子运之社会规律注、
        //   运支子合月支申、午合年支寅；格局不合同前（师从弱格、引擎身弱格（扶抑））
        val sheHuiTailX = "——人离开家来到社会上：在局中所受之制、所得之生皆减轻，然并非全无；旺者可变弱、弱者可变旺，旺衰由命局定（社会规律 2～4）"
        assertEquals(
            listOf(
                "运干壬即命局年干壬：局中泄于坐下年支寅、为月干戊所克、季令处相之地$sheHuiTailX",
                "运支子即命局时支子：局中受制1次、季令处相之地$sheHuiTailX",
            ),
            renZi10.sheHuiNotes,
        ) // 「壬离开寅变弱不吉」「子离开不吉」
        assertTrue("${renZi10.yunGanNotes}", renZi10.yunGanNotes.contains("运干壬生时干甲·力大（同性相生力大）")) // 「壬能生甲木吉」
        assertTrue("${renZi10.yunZhiNotes}", renZi10.yunZhiNotes.contains("运支子合命局月支申（申子合绊·生地半合·合化水）——子增力、申减力")) // 「子……可化申金大吉」
        assertTrue("${renZi10.liuNianZhiNotes}", renZi10.liuNianZhiNotes.contains("2002壬午：流年支午合命局年支寅（寅午合绊·生地半合·合化火）——午增力、寅减力")) // 「午火又泄年支寅木官星」
        assertTrue("${renZi10.liuNianSheHuiNotes}", renZi10.liuNianSheHuiNotes.contains("2002壬午：流年干壬即命局年干壬：局中泄于坐下年支寅、为月干戊所克、季令处相之地$sheHuiTailX")) // 「二壬水」
        // 「即升官又易出官灾」「被免职入狱」「午为忌被下属告发」——应事，不判；「虚实之论并非可取」——师驳之，引擎本无虚实之说
        // 第十章四节·十一例 泰字市冷藏厂张某 己亥 甲戌 辛巳 癸巳（1959-10-26 巳时；逆排，己阴年生男；《八字预测真踪》90 页从官格例）：「此命从官格，书中讲：
        //   本命为从官格，日干越弱越好。时上癸水在局中泄日干，为大吉，癸水在局中不克官星，辛未大运癸酉年时，命局中癸水泄日干的大吉组合，在年运出现，应必大吉，
        //   为官者升官自为吉事。……局中巳火官星为用，在局中受癸水克制不吉，……只有癸水变弱时巳火才能发挥作用而升官。辛未大运，辛金离开命局生癸力减，……
        //   遇癸酉流年，癸离开巳变旺升迁。（升官必须与官有关。）」——旺衰、格局皆合；运岁之条皆有；社会规律 2～4 自本节落地
        val zhangBS = chartOf(s("己"), b("亥"), s("甲"), b("戌"), s("辛"), b("巳"), s("癸"), b("巳"), fromYear = 1959, toYear = 1959)
        val yZhangBS = YunBoCalculator.analyze(zhangBS, DaYunCalculator.compute(zhangBS, Gender.MALE), Gender.MALE)
        assertEquals("1959-10-26T09:00", zhangBS.birthDateTime.toString())
        assertEquals(listOf("癸酉运", "壬申运", "辛未运", "庚午运", "己巳运"), yZhangBS.yuns.take(5).map { it.yunName })
        assertEquals("日柱辛巳属甲戌旬——旬空申酉", yZhangBS.xunKongNote)
        assertEquals("身弱", yZhangBS.wangShuai) // 「从官格」
        assertEquals("从弱格·从官杀、从食伤（从儿）", yZhangBS.geJu) // 师「从官格」——官杀二字、食伤二字并称
        assertEquals("日干辛生时干癸——辛金生癸水，日干辛金被时干癸水化泄", yZhangBS.ganHuaNotes[0]) // 「时上癸水在局中泄日干」
        assertTrue("${yZhangBS.tongZhuNotes}", yZhangBS.tongZhuNotes.contains("时干癸水克时支巳火·力大（同性）——天干作用地支，时支巳减力")) // 「巳火官星……在局中受癸水克制」
        assertEquals(1, yZhangBS.zhiLiDu.first { it.label == "时支巳" }.zhi)
        val xinWeiBS = yZhangBS.yuns.single { it.yunName.startsWith("辛未") }
        assertEquals("1985-1994", xinWeiBS.yearRange) // 癸酉年（1993）在其中
        assertTrue(xinWeiBS.laiYunNote, xinWeiBS.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干辛即命局日干辛、支未不在命局")) // 「辛金离开命局」
        assertTrue("${xinWeiBS.yunGanNotes}", xinWeiBS.yunGanNotes.contains("运干辛生时干癸·力大（同性相生力大）")) // 「生癸」——师曰「力减」（社会规律 3）
        val sheHuiTail = "——人离开家来到社会上：在局中所受之制、所得之生皆减轻，然并非全无；旺者可变弱、弱者可变旺，旺衰由命局定（社会规律 2～4）"
        assertEquals(listOf("运干辛即命局日干辛：局中为坐下日支巳所克、克月干甲、泄于时干癸、季令处相之地$sheHuiTail"), xinWeiBS.sheHuiNotes)
        assertTrue("${xinWeiBS.liuNianLaiYunNotes}", xinWeiBS.liuNianLaiYunNotes.contains("1993癸酉：命局之干支来到流年上——流年干癸即命局时干癸、支酉不在命局")) // 「癸离开巳」
        assertTrue("${xinWeiBS.liuNianSheHuiNotes}", xinWeiBS.liuNianSheHuiNotes.contains("1993癸酉：流年干癸即命局时干癸：局中克坐下时支巳、得日干辛之生、季令处死之地$sheHuiTail"))
        assertTrue("${xinWeiBS.liuNianGanNotes}", xinWeiBS.liuNianGanNotes.contains("1993癸酉：流年干癸泄日干辛（日干辛生流年干癸）·力大（同性相生力大）")) // 「癸水泄日干的大吉组合，在年运出现」
        assertEquals(
            listOf(
                "1993癸酉：流年支酉合命局日支巳（巳酉合绊·生地半合·合化金）——两方均减力",
                "1993癸酉：流年支酉合命局时支巳（巳酉合绊·生地半合·合化金）——两方均减力",
            ),
            xinWeiBS.liuNianZhiNotes.filter { it.startsWith("1993癸酉：") },
        )
        // 「升官」「升迁」——运断吉凶（社会规律 5：大运把命局中用忌神变旺变弱而应事），不判
        // 第十章四节·十一例2 某书中命例 丙戌 庚寅 丙子 癸巳（1946-03-03 巳时；顺排，丙阳年生男）：大运「辛卯 壬辰 癸巳 甲午 乙未」；「此命组合不佳，日支子水一次受伤，
        //   时干癸水不受制可为用神。此命局官被印化必有牢狱之灾，并非反断论所说时干癸水用神太弱反断为忌，地支有根主牢狱。……断官灾看子水、癸水最弱之时。
        //   癸巳大运，癸离开不吉，并非用神到位皆吉，遇庚戌流年，庚离开又被癸化，寅变旺化子有力出官灾。……戌来到流年上克子水亦为官星受伤。另外癸化庚为大忌，
        //   庚为此局中唯一能制印的用神启能伤，官灾定与女人或钱财有关。壬辰大运，辰制子水，丙变旺克庚有力为丧父运，遇庚子年，壬化掉庚父亡」——旺衰、格局合；
        //   运岁之条皆有；牢狱、丧父之应不判
        val shuZhong11 = chartOf(s("丙"), b("戌"), s("庚"), b("寅"), s("丙"), b("子"), s("癸"), b("巳"), fromYear = 1946, toYear = 1946)
        val yShuZhong11 = YunBoCalculator.analyze(shuZhong11, DaYunCalculator.compute(shuZhong11, Gender.MALE), Gender.MALE)
        assertEquals("1946-03-03T09:00", shuZhong11.birthDateTime.toString())
        assertEquals(listOf("辛卯运", "壬辰运", "癸巳运", "甲午运", "乙未运"), yShuZhong11.yuns.take(5).map { it.yunName })
        assertEquals("日柱丙子属甲戌旬——旬空申酉", yShuZhong11.xunKongNote)
        assertEquals("身旺", yShuZhong11.wangShuai)
        assertEquals("身旺格（扶抑）", yShuZhong11.geJu) // 「时干癸水……可为用神」——身旺用财官伤
        assertEquals("日支子水生月支寅木·力大（同性相生力大）", yShuZhong11.zhiYong.first { it.pair == "月支寅—日支子" }.text) // 「日支子水一次受伤」（泄于寅）；「官被印化」
        assertEquals(1, yShuZhong11.zhiLiDu.first { it.label == "日支子" }.xie)
        assertEquals(
            listOf(
                "月干庚金克月支寅木·力大（同性）——天干作用地支，月支寅减力",
                "日支子水克日干丙火·力大（同性）——地支作用天干，日干丙减力",
                "时干癸水克时支巳火·力大（同性）——天干作用地支，时支巳减力",
            ),
            yShuZhong11.tongZhuNotes,
        ) // 时干癸不受制——反克坐下
        assertEquals(listOf("丙克庚·力大（同性相克力大）"), yShuZhong11.ganGuanXi[0].actions) // 「局中比争财」
        assertEquals(listOf("癸克丙·力小（异性相克力小）"), yShuZhong11.ganGuanXi[2].actions) // 「时干癸水……可为用神」
        val guiSi11 = yShuZhong11.yuns.single { it.yunName.startsWith("癸巳") }
        assertEquals("1967-1976", guiSi11.yearRange) // 庚戌年（1970）在其中
        assertTrue(guiSi11.laiYunNote, guiSi11.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干癸即命局时干癸、支巳即命局时支巳——")) // 「癸离开」
        assertEquals(
            listOf(
                "运干癸克年干丙·力小（异性相克力小）",
                "运干癸泄月干庚（月干庚生运干癸）·力小（异性相生力小）",
                "运干癸克日干丙·力小（异性相克力小）",
                "运干癸帮时干癸（同属水）",
            ),
            guiSi11.yunGanNotes,
        ) // 「癸化庚为大忌」
        assertTrue("${guiSi11.liuNianLaiYunNotes}", guiSi11.liuNianLaiYunNotes.contains("1970庚戌：命局之干支来到流年上——流年干庚即命局月干庚、支戌即命局年支戌")) // 「庚离开」「戌来到流年上」
        assertTrue("${guiSi11.liuNianZhiShengKeNotes}", guiSi11.liuNianZhiShengKeNotes.contains("1970庚戌：流年支戌克命局日支子·土克水")) // 「戌来到流年上克子水亦为官星受伤」
        assertTrue("${guiSi11.liuNianDuiYunNotes}", guiSi11.liuNianDuiYunNotes.contains("1970庚戌：流年干庚生运干癸·力小（异性相生力小）")) // 「庚离开又被癸化」
        val sheHuiTail11 = "——人离开家来到社会上：在局中所受之制、所得之生皆减轻，然并非全无；旺者可变弱、弱者可变旺，旺衰由命局定（社会规律 2～4）"
        assertTrue("${guiSi11.sheHuiNotes}", guiSi11.sheHuiNotes.contains("运干癸即命局时干癸：局中克坐下时支巳、克日干丙、季令处休之地$sheHuiTail11"))
        assertTrue("${guiSi11.liuNianSheHuiNotes}", guiSi11.liuNianSheHuiNotes.contains("1970庚戌：流年干庚即命局月干庚：局中克坐下月支寅、为年干丙所克、为日干丙所克、季令处囚之地$sheHuiTail11")) // 「庚为此局中唯一能制印的用神」
        val renChen11 = yShuZhong11.yuns.single { it.yunName.startsWith("壬辰") }
        assertEquals("1957-1966", renChen11.yearRange) // 庚子年（1960）在其中
        assertTrue("${renChen11.yunZhiNotes}", renChen11.yunZhiNotes.contains("运支辰合命局日支子（子辰合绊·墓地半合·合化水）——两方均减力")) // 「辰制子水」
        assertTrue("${renChen11.yunGanNotes}", renChen11.yunGanNotes.contains("运干壬泄月干庚（月干庚生运干壬）·力大（同性相生力大）")) // 「壬化掉庚」
        assertTrue("${renChen11.liuNianDuiYunNotes}", renChen11.liuNianDuiYunNotes.contains("1960庚子：流年干庚生运干壬·力大（同性相生力大）"))
        assertTrue("${renChen11.liuNianLaiYunNotes}", renChen11.liuNianLaiYunNotes.contains("1960庚子：命局之干支来到流年上——流年干庚即命局月干庚、支子即命局日支子"))
        // 「牢狱之灾」「自己主观上的犯罪」「必有同伙」「官灾定与女人或钱财有关」「丧父运」「父亡」——应事、取象，不判；「反断论」——师驳之（用神太弱反断为忌），引擎无此说
        // 二节四例一 长山乡马某 乙巳 己卯 辛巳 庚寅（1965）：乙亥大运「壬午年，壬水泄庚金生乙木大吉」「乙木合绊庚金」
        val ma = chartOf(s("乙"), b("巳"), s("己"), b("卯"), s("辛"), b("巳"), s("庚"), b("寅"), fromYear = 1965, toYear = 1965)
        val ym = YunBoCalculator.analyze(ma, DaYunCalculator.compute(ma, Gender.MALE), Gender.MALE)
        val yiHai = ym.yuns.single { it.yunName.startsWith("乙亥") }
        assertTrue(yiHai.heNote, yiHai.heNote.startsWith("运干乙合命局时干庚（乙庚合化金）")) // 「乙木合绊庚金」
        assertEquals(listOf("运干乙帮年干乙（同属木）", "运干乙克月干己·力大（同性相克力大）"), yiHai.yunGanNotes)
        assertEquals(
            listOf(
                "2002壬午：流年干壬生年干乙·力小（异性相生力小）",
                "2002壬午：流年干壬泄日干辛（日干辛生流年干壬）·力小（异性相生力小）",
                "2002壬午：流年干壬泄时干庚（时干庚生流年干壬）·力大（同性相生力大）",
            ),
            yiHai.liuNianGanNotes.filter { it.startsWith("2002壬午：") },
        )
        // 二节八例一 名模林某 甲寅 乙亥 甲戌 丁卯（坤造，1974）：大运「甲戌 癸酉 壬申 辛未 庚午」；「壬申大运，申金冲寅木（日元甲木之根）
        //   克卯木……其中申金也生亥水」「乙酉流年，酉金冲卯木大凶」——运支、流年支之于命局之支：已列合、冲、刑、会之对外，另列克、生、泄、帮
        val linBazi = chartOf(s("甲"), b("寅"), s("乙"), b("亥"), s("甲"), b("戌"), s("丁"), b("卯"), fromYear = 1974, toYear = 1974)
        val yl = YunBoCalculator.analyze(linBazi, DaYunCalculator.compute(linBazi, Gender.FEMALE), Gender.FEMALE)
        assertEquals("1974-11-29T05:00", linBazi.birthDateTime.toString())
        assertEquals("${yl.yuns.take(5).map { it.yunName }}", listOf("甲戌运", "癸酉运", "壬申运", "辛未运", "庚午运"), yl.yuns.take(5).map { it.yunName })
        val renShen = yl.yuns.single { it.yunName.startsWith("壬申") }
        assertTrue(renShen.yearRange, renShen.yearRange.startsWith("2001"))
        assertTrue("${renShen.yunZhiNotes}", renShen.yunZhiNotes.any { it.startsWith("运支申冲命局年支寅（寅申相冲）") }) // 「申金冲寅木」
        assertEquals(
            listOf(
                "运支申生命局月支亥·金生水", // 「其中申金也生亥水」
                "运支申被命局日支戌所克——未戌土之中藏火，克金", // 生克依力度簿之法（第六章·7）——戌为干土，不生金而藏火克金
                "运支申克命局时支卯·金克木", // 「克卯木」
            ),
            renShen.yunZhiShengKeNotes,
        )
        assertTrue("${renShen.liuNianZhiNotes}", renShen.liuNianZhiNotes.any { it.startsWith("2005乙酉：流年支酉冲命局时支卯（卯酉相冲）") }) // 「酉金冲卯木」
        assertTrue("${renShen.liuNianZhiNotes}", renShen.liuNianZhiNotes.any { it.startsWith("2005乙酉：流年支酉与运支申、命局日支戌成三会西方金局") })
        assertEquals(
            listOf("2005乙酉：流年支酉克命局年支寅·金克木", "2005乙酉：流年支酉生命局月支亥·金生水"),
            renShen.liuNianZhiShengKeNotes.filter { it.startsWith("2005乙酉：") },
        )
        // 二节九例 绥凌刘某 甲午 丁丑 乙酉 丙子（乾造，1955）：大运「戊寅 己卯 庚辰 辛巳 壬午」；「庚辰大运，庚金合绊日元乙木，辰土合绊局中
        //   子水生酉金官星大吉」「丁卯年。丁火用神又到位，丁火用神无伤泄乙木有力……卯木冲酉金为忌」——第十章·九「大运流年与命局的
        //   基本作用方式为天干与天干作用，地支与地支作用」：运干庚合日干乙、流年干丁泄日干乙（干与干）；运支辰合时支子、日支酉，
        //   流年支卯冲日支酉（支与支）
        val liuBazi = chartOf(s("甲"), b("午"), s("丁"), b("丑"), s("乙"), b("酉"), s("丙"), b("子"), fromYear = 1954, toYear = 1955)
        val yl2 = YunBoCalculator.analyze(liuBazi, DaYunCalculator.compute(liuBazi, Gender.MALE), Gender.MALE)
        assertEquals("1955-01-24T00:00", liuBazi.birthDateTime.toString())
        assertEquals(listOf("戊寅运", "己卯运", "庚辰运", "辛巳运", "壬午运"), yl2.yuns.take(5).map { it.yunName })
        val gengChen = yl2.yuns.single { it.yunName.startsWith("庚辰") }
        assertTrue(gengChen.heNote, gengChen.heNote.startsWith("运干庚合命局日干乙（乙庚合化金）")) // 「庚金合绊日元乙木」
        assertTrue("${gengChen.yunZhiNotes}", gengChen.yunZhiNotes.any { it.startsWith("运支辰合命局时支子（子辰合绊") }) // 「辰土合绊局中子水」
        assertTrue("${gengChen.yunZhiNotes}", gengChen.yunZhiNotes.any { it.startsWith("运支辰合命局日支酉（辰酉合绊") && it.contains("酉增力") }) // 「生酉金官星」
        assertEquals(
            listOf(
                "1987丁卯：流年干丁泄年干甲（年干甲生流年干丁）·力小（异性相生力小）",
                "1987丁卯：流年干丁帮月干丁（同属火）",
                "1987丁卯：流年干丁泄日干乙（日干乙生流年干丁）·力大（同性相生力大）", // 「丁火……泄乙木有力」
                "1987丁卯：流年干丁帮时干丙（同属火）",
            ),
            gengChen.liuNianGanNotes.filter { it.startsWith("1987丁卯：") },
        )
        assertTrue("${gengChen.liuNianZhiNotes}", gengChen.liuNianZhiNotes.any { it.startsWith("1987丁卯：流年支卯冲命局日支酉（卯酉相冲）") }) // 「卯木冲酉金」
        // 第十章三节·1 例（乾 癸未 戊午 丙辰 庚寅——第八章·四例1 重出，1943）：大运「丁巳 丙辰 乙卯 甲寅 癸丑 壬子」，起运之年
        //   「50.4 60.4 70.4 80.4 90.4 00.4」；「庚金为财星，在局中被日元丙火克制，只有丙火受制的大运才能发挥作用而发财。
        //   从大运来看癸丑，壬子大运克制丙火必发财」——引擎：大运丁巳（1950）……癸丑（1990）、壬子（2000）与讲义合；
        //   癸丑运「运干癸克日干丙」，壬子运「运干壬冲命局日干丙」
        val zhang1943 = chartOf(s("癸"), b("未"), s("戊"), b("午"), s("丙"), b("辰"), s("庚"), b("寅"), fromYear = 1943, toYear = 1943)
        val yz3 = YunBoCalculator.analyze(zhang1943, DaYunCalculator.compute(zhang1943, Gender.MALE), Gender.MALE)
        assertEquals("1943-06-27T03:00", zhang1943.birthDateTime.toString())
        assertEquals(
            listOf("丁巳运 1950-1959", "丙辰运 1960-1969", "乙卯运 1970-1979", "甲寅运 1980-1989", "癸丑运 1990-1999", "壬子运 2000-2009"),
            yz3.yuns.take(6).map { "${it.yunName} ${it.yearRange}" },
        )
        val guiChou = yz3.yuns.single { it.yunName.startsWith("癸丑") }
        assertTrue(guiChou.yunGanNotes.toString(), guiChou.yunGanNotes.contains("运干癸克日干丙·力小（异性相克力小）")) // 「癸丑……克制丙火」
        val renZi = yz3.yuns.single { it.yunName.startsWith("壬子") }
        assertTrue(renZi.chongNote, renZi.chongNote.startsWith("运干壬冲命局日干丙：丙壬相冲")) // 「壬子大运克制丙火」
        assertTrue(renZi.yunGanNotes.toString(), renZi.yunGanNotes.contains("运干壬泄时干庚（时干庚生运干壬）·力大（同性相生力大）")) // 庚金为财星
        // 第十章三节二例 绥凌管某 壬子 乙巳 庚申 甲申（乾造，1972）：大运「丙午 丁未 戊申 己酉 庚戌」；「戊申大运，申金生子水合巳火。
        //   戊土克壬水，壬水减力吉，此运为生官运。庚辰年，庚金合绊乙木，乙木受制巳火官星无生自然升官」
        val guanBazi = chartOf(s("壬"), b("子"), s("乙"), b("巳"), s("庚"), b("申"), s("甲"), b("申"), fromYear = 1972, toYear = 1972)
        val yg = YunBoCalculator.analyze(guanBazi, DaYunCalculator.compute(guanBazi, Gender.MALE), Gender.MALE)
        assertEquals("1972-05-29T15:00", guanBazi.birthDateTime.toString())
        assertEquals(listOf("丙午运", "丁未运", "戊申运", "己酉运", "庚戌运"), yg.yuns.take(5).map { it.yunName })
        val wuShen = yg.yuns.single { it.yunName.startsWith("戊申") }
        assertTrue(wuShen.yearRange, wuShen.yearRange.startsWith("1994"))
        assertEquals(listOf("运干戊克年干壬·力大（同性相克力大）", "运干戊生日干庚·力大（同性相生力大）"), wuShen.yunGanNotes) // 「戊土克壬水」
        assertTrue("${wuShen.yunZhiNotes}", wuShen.yunZhiNotes.any { it.startsWith("运支申合命局年支子（申子合绊") && it.contains("子增力") }) // 「申金生子水」
        assertTrue("${wuShen.yunZhiNotes}", wuShen.yunZhiNotes.any { it.startsWith("运支申合命局月支巳（巳申合绊") }) // 「合巳火」
        // 庚辰年：流年干庚既冲时干甲、又合月干乙——并陈（此前逢冲即返，「庚金合绊乙木」之条漏列）
        assertEquals(
            listOf(
                "2000庚辰：流年干庚冲命局时干甲：甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（甲之木力弱，减力大）",
                "2000庚辰：流年干庚合命局月干乙（乙庚合化金）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化",
            ),
            wuShen.liuNianNotes.filter { it.startsWith("2000庚辰：") },
        )
        // 第十章四节·五例3 绥凌管某——同盘重出（此为其节文——「中心规律与固定规律」之例；核对数不另计）：「月令巳火官星二次受制，命主为官，但巳火
        //   同时也合绊日支申金不吉，所以为官不会大，为单位内部官员。命局中存在子水克巳火，申金与巳火互绊相互制约，乙木生巳火的固定组合。
        //   ……只有乙木被制时巳火无生才会变弱。戊申大运，申金离开吉，与巳火的相互作用变成申金只能制约巳火的作用关系（命局不回头作用大运流年）。
        //   ……庚辰年，庚金合绊乙木，乙木受制巳火官星无生自然升官。其中庚金逢戊土大运生力量加强。其中申巳作用与庚乙作用都是从命局中的相互
        //   作用变成单向作用时力量会加强。我把这种方法叫力量的转换规律。……此命局很多易友首先会去断申子辰三合绊，巳火无制官方不顺。而实际
        //   情况是庚金逢戊土生有力合绊乙木，乙木为巳火的根源，乙木被制巳火无生。此年提升为科主任……围绕命局为中心的作用规律即为中心规律」
        //   ——前例未补之条：月令巳二次受制之数、子克巳、巳申互绊、乙生巳、壬生乙（乙木逢生）、力量的转换规律诸条、流年支辰之三合水局（师驳之断）
        assertEquals("身弱格（扶抑）", yg.geJu) // 「（身弱用印比）」
        assertEquals(2, yg.zhiLiDu.first { it.label == "月支巳" }.zhi) // 「月令巳火官星二次受制」
        assertEquals("年支子水克月支巳火·力小（异性相克力小）", yg.zhiYong.first { it.pair == "年支子—月支巳" }.text) // 「子水克巳火」
        assertTrue("${yg.zhiYong}", yg.zhiYong.any { it.pair == "月支巳—日支申" && it.text.startsWith("巳申合绊（六合·合化水）——两方均减力") }) // 「申金与巳火互绊相互制约」
        assertEquals(1, yg.zhiLiDu.first { it.label == "月支巳" }.zeng) // 月干乙生月支巳——「乙木生巳火的固定组合」
        assertEquals("月干乙坐月支巳——乙木生巳火，巳火当令旺，乙木被巳火旺化", yg.huaNotes[0])
        assertEquals("年干壬生月干乙——壬水生乙木，年干壬水被月干乙木化泄", yg.ganHuaNotes[0]) // 「乙木逢生」
        // 力量的转换规律（本例所名）：戊申运——运支申即命局日支申、时支申：巳申互绊变为申单向制巳；庚辰年——流年干庚即命局日干庚：庚乙互绊变为庚单向合绊乙
        assertEquals(
            listOf(
                "运支申即命局日支申：命局中日支申与月支巳巳申合绊（六合·合化水）（相互）——运支申来到大运上，命局不回头作用大运（第十章·二·三）：" +
                    "运支申单向作用于月支巳——由相互作用变单向作用，力量加强（力量的转换规律——第十章四节·五例3）",
            ),
            wuShen.zhuanHuanNotes,
        )
        assertTrue(
            "${wuShen.liuNianZhuanHuanNotes}",
            wuShen.liuNianZhuanHuanNotes.contains(
                "2000庚辰：流年干庚即命局日干庚：命局中日干庚与月干乙乙庚相合·合化金（二七之合）（相互）——流年干庚来到流年上，命局不回头作用流年（第十章·二·三）：" +
                    "流年干庚单向作用于月干乙——由相互作用变单向作用，力量加强（力量的转换规律——第十章四节·五例3）",
            ),
        )
        assertTrue("${wuShen.liuNianDuiYunNotes}", wuShen.liuNianDuiYunNotes.contains("2000庚辰：流年干庚泄运干戊（运干戊生流年干庚）·力大（同性相生力大）")) // 「庚金逢戊土大运生力量加强」
        // 「此命局很多易友首先会去断申子辰三合绊」——引擎列其事实（以绊论）；师以此断为非——以命局之组合为中心；「提升为科主任」之应不判
        assertTrue("${wuShen.liuNianZhiNotes}", wuShen.liuNianZhiNotes.contains("2000庚辰：流年支辰与运支申、命局年支子成三合水局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）"))
        // 第十章四节·五例4 乾 丙戌 庚子 甲辰 乙丑（讲义近世无此盘——丙戌年子月甲辰日见于 1826、1886、2066；锚于 1886-12-10 丑时）：大运「辛丑 壬寅 癸卯
        //   甲辰 乙巳」（顺排，丙阳年生男）；「月令子水二次受制，甲木日元从弱。局中辰土偏财为父，被甲木克制大吉。辰土被甲木克为命局的固定组合规律，一但
        //   甲木被制，辰土偏财无制必会丧父。甲辰大运，丙寅年。丙火泄甲木不吉，甲木受伤不克辰土，辰土偏财无制此年丧父。易友也许会问寅木克辰土，
        //   辰土同样受制为何丧父？这是面授内容，现在暂时保守。……寅木克辰土只不过是外因，甲木受伤才会引起辰土无制这个变化。固定规律与中心规律是
        //   相辅相成缺一不可的」——旺衰、格局与师断不合（师从弱；引擎身旺·身旺格（扶抑）：月令子二次受制而月干庚金生之，净受伤一次）；运岁之条皆合
        val gu4 = chartOf(s("丙"), b("戌"), s("庚"), b("子"), s("甲"), b("辰"), s("乙"), b("丑"), fromYear = 1886, toYear = 1887)
        val yg4 = YunBoCalculator.analyze(gu4, DaYunCalculator.compute(gu4, Gender.MALE), Gender.MALE)
        assertEquals("1886-12-10T01:00", gu4.birthDateTime.toString())
        assertEquals(listOf("辛丑运", "壬寅运", "癸卯运", "甲辰运", "乙巳运"), yg4.yuns.take(5).map { it.yunName })
        assertEquals("日柱甲辰属甲辰旬——旬空寅卯", yg4.xunKongNote) // 「（寅卯空）」
        assertEquals(2, yg4.zhiLiDu.first { it.label == "月支子" }.zhi) // 「月令子水二次受制」（年支戌克、子辰合绊）
        assertEquals(1, yg4.zhiLiDu.first { it.label == "月支子" }.zeng) // 月干庚金生月支子水——引擎以得生抵消一次受制：净受伤一次
        assertEquals("身旺", yg4.wangShuai) // 师「甲木日元从弱」——不合
        assertEquals("身旺格（扶抑）", yg4.geJu) // 师从弱——不合
        assertEquals(
            listOf(
                "日干甲木克日支辰土·力大（同性）——天干作用地支，日支辰减力",
                "时干乙木克时支丑土·力大（同性）——天干作用地支，时支丑减力",
            ),
            yg4.tongZhuNotes,
        ) // 「辰土偏财为父，被甲木克制」「辰土被甲木克为命局的固定组合规律」
        val jiaChen4 = yg4.yuns.single { it.yunName.startsWith("甲辰") }
        assertEquals("1925-1934", jiaChen4.yearRange) // 丙寅年（1926）在其中
        assertTrue(jiaChen4.laiYunNote, jiaChen4.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干甲即命局日干甲、支辰即命局日支辰")) // 甲辰运即日柱
        assertEquals(listOf("1926丙寅：流年干丙泄日干甲（日干甲生流年干丙）·力大（同性相生力大）"), jiaChen4.liuNianGanNotes.filter { it.startsWith("1926丙寅：") && it.contains("日干甲") }) // 「丙火泄甲木不吉，甲木受伤」
        assertTrue("${jiaChen4.liuNianDuiYunNotes}", jiaChen4.liuNianDuiYunNotes.contains("1926丙寅：流年干丙泄运干甲（运干甲生流年干丙）·力大（同性相生力大）"))
        assertTrue("${jiaChen4.liuNianZhiShengKeNotes}", jiaChen4.liuNianZhiShengKeNotes.contains("1926丙寅：流年支寅克命局日支辰·木克土")) // 「寅木克辰土……只不过是外因」
        assertTrue("${jiaChen4.liuNianDuiYunNotes}", jiaChen4.liuNianDuiYunNotes.contains("1926丙寅：流年支寅克运支辰·木克土"))
        assertEquals(listOf("1926丙寅：命局之干支来到流年上——流年干丙即命局年干丙、支寅不在命局"), jiaChen4.liuNianLaiYunNotes.filter { it.startsWith("1926丙寅：") })
        // 力量的转换规律（四节·五例3）：运干甲即日干甲——与月干庚甲庚相冲；运支辰即日支辰——与月支子子辰合绊；丙寅年——流年干丙即年干丙、流年支寅不在命局，无
        assertEquals(
            listOf(
                "运干甲即命局日干甲：命局中日干甲与月干庚甲庚相冲（相互）——运干甲来到大运上，命局不回头作用大运（第十章·二·三）：运干甲单向作用于月干庚——由相互作用变单向作用，力量加强（力量的转换规律——第十章四节·五例3）",
                "运支辰即命局日支辰：命局中日支辰与月支子子辰合绊（墓地半合·合化水）（相互）——运支辰来到大运上，命局不回头作用大运（第十章·二·三）：运支辰单向作用于月支子——由相互作用变单向作用，力量加强（力量的转换规律——第十章四节·五例3）",
            ),
            jiaChen4.zhuanHuanNotes,
        )
        assertTrue("${jiaChen4.liuNianZhuanHuanNotes}", jiaChen4.liuNianZhuanHuanNotes.none { it.startsWith("1926丙寅：") })
        // 「此年丧父」——应事不判；「辰土偏财为父」——十神之代表；「面授内容」——未授
        // 第十章四节·五例5 乾 戊申 壬戌 壬申 庚戌（1968）：大运「癸亥 甲子 乙丑 丙寅 丁卯」（顺排，丙阳年生男）；「月支戌土与日支戌土空亡，年干戊土
        //   被年支申金化泄已无力，壬水日元从强。年干戊土克月干壬水为命局之大忌，但戊土被申金化泄大吉。一但这个固定组合被破坏时就会应事，也就是申金
        //   被制戊土无制时必有官方不顺。丙寅大运，寅木冲申金，此运不吉。辛巳流年，巳火合绊申金大凶。申金受制无力泄戊土官星，此年开车撞死人破财出官司。
        //   寅申相冲，申为道路为金属为车。寅为头部与四肢。车撞伤别人头部及四肢死亡。巳火财星合绊申金（印星）破财与车有关」——旺衰、格局皆合；运岁之条皆合；
        //   【疑讹】「月支戌土与日支戌土空亡」——日支申也，当作「时支戌土」
        val wk5 = chartOf(s("戊"), b("申"), s("壬"), b("戌"), s("壬"), b("申"), s("庚"), b("戌"), fromYear = 1968, toYear = 1968)
        val yWk5 = YunBoCalculator.analyze(wk5, DaYunCalculator.compute(wk5, Gender.MALE), Gender.MALE)
        assertEquals("1968-10-29T19:00", wk5.birthDateTime.toString())
        assertEquals(listOf("癸亥运", "甲子运", "乙丑运", "丙寅运", "丁卯运"), yWk5.yuns.take(5).map { it.yunName })
        assertEquals("日柱壬申属甲子旬——旬空戌亥（局中月支戌、时支戌空亡）——月令戌空亡，以年支申为令", yWk5.xunKongNote) // 「（戌亥空）」「月支戌土与〔时支〕戌土空亡」
        assertEquals("年干戊坐年支申——戊土生申金，申金当令旺，戊土被申金旺化", yWk5.huaNotes[0]) // 「年干戊土被年支申金化泄已无力」
        assertEquals(listOf("戊克壬·力大（同性相克力大）"), yWk5.ganGuanXi[0].actions) // 「年干戊土克月干壬水为命局之大忌」
        assertEquals("身旺", yWk5.wangShuai) // 「壬水日元从强」
        assertEquals("从强格·从印", yWk5.geJu)
        val bingYin5 = yWk5.yuns.single { it.yunName.startsWith("丙寅") }
        assertEquals("2001-2010", bingYin5.yearRange) // 辛巳年（2001）在其中
        assertEquals(
            listOf(
                "运支寅冲命局年支申（寅申相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
                "运支寅冲命局日支申（寅申相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
            ),
            bingYin5.yunZhiNotes.filter { it.contains("寅申相冲") },
        ) // 「丙寅大运，寅木冲申金，此运不吉」
        assertEquals(
            listOf(
                "2001辛巳：流年支巳合命局年支申（巳申合绊·六合·合化水）——两方均减力",
                "2001辛巳：流年支巳合命局日支申（巳申合绊·六合·合化水）——两方均减力",
            ),
            bingYin5.liuNianZhiNotes.filter { it.startsWith("2001辛巳：") },
        ) // 「辛巳流年，巳火合绊申金大凶」
        assertTrue("${bingYin5.liuNianDuiYunNotes}", bingYin5.liuNianDuiYunNotes.contains("2001辛巳：流年干辛合运干丙（丙辛合化水）——运与年之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        // 「固定组合被破坏时就会应事……申金被制戊土无制时必有官方不顺」「开车撞死人破财出官司」「申为道路为金属为车。寅为头部与四肢」——应事、取象，不判
        // 第十章四节·六例1 上集江某 癸丑 壬戌 甲辰 戊辰（讲义列大运「癸亥 甲子 乙丑 丙寅 丁卯」——顺排，癸（阴年）生女，锚为坤造；师断曰「己未大运」——己未为逆排
        //   （乾造）第三步，与所列大运不合：按顺排，己卯年（1999）在乙丑运 1995–2004；按逆排，己未运 2002–2011 不含己卯年（1999 在庚申运）——存疑待师核）：
        //   「甲木日元生于戌月弱，月干壬水有年干癸水相帮有生甲木之力，但壬水被坐下戌土克生身力微。甲木日元从弱，取财官伤为用。此格局中印星生身不吉，
        //   局中关键为月令戌土克壬水为吉，但戌土在局中已经二次受伤克壬水之力已减。己未大运，己土合绊甲木，甲木被绊不克坐下辰土。辰土无制冲戌力大。
        //   己卯流年，卯木再一次绊伤月令戌土。壬水无制，命主当年因肝病死亡。木为肝，壬为水。（命主为肝硬化。）」——旺衰、格局皆合；运岁之条皆合
        val jiang6 = chartOf(s("癸"), b("丑"), s("壬"), b("戌"), s("甲"), b("辰"), s("戊"), b("辰"), fromYear = 1973, toYear = 1973)
        val yJiang6 = YunBoCalculator.analyze(jiang6, DaYunCalculator.compute(jiang6, Gender.FEMALE), Gender.FEMALE)
        assertEquals("1973-11-04T07:00", jiang6.birthDateTime.toString())
        assertEquals(listOf("癸亥运", "甲子运", "乙丑运", "丙寅运", "丁卯运"), yJiang6.yuns.take(5).map { it.yunName }) // 讲义所列（顺排）
        assertEquals("日柱甲辰属甲辰旬——旬空寅卯", yJiang6.xunKongNote) // 「（寅卯空）」
        assertEquals("身弱", yJiang6.wangShuai) // 「甲木日元生于戌月弱」
        assertEquals("从弱格·从财", yJiang6.geJu) // 「甲木日元从弱，取财官伤为用」
        assertEquals(listOf("癸壬比和（同属水，无生克合）"), yJiang6.ganGuanXi[0].actions) // 「月干壬水有年干癸水相帮」
        assertEquals(listOf("壬生甲·力大（同性相生力大）"), yJiang6.ganGuanXi[1].actions) // 「有生甲木之力」
        assertEquals(
            listOf(
                "年支丑土不克年干癸水——辰丑土之中藏水，不克水（第六章·5）", // 年柱癸丑——水干坐丑者不以克论（原注误作「丑土克年干癸水」，2026-12-28 修；「月干壬水有年干癸水相帮」——癸不为丑所克，方有余力相帮）
                "月支戌土克月干壬水·力大（同性）——地支作用天干，月干壬减力",
                "日干甲木克日支辰土·力大（同性）——天干作用地支，日支辰减力",
            ),
            yJiang6.tongZhuNotes,
        ) // 「壬水被坐下戌土克生身力微」「局中关键为月令戌土克壬水为吉」「甲木……克坐下辰土」
        assertEquals(2, yJiang6.zhiLiDu.first { it.label == "月支戌" }.zhi) // 「戌土在局中已经二次受伤」（丑戌互刑、辰戌相冲）
        assertTrue("${yJiang6.zhiYong}", yJiang6.zhiYong.any { it.pair == "月支戌—日支辰" && it.text.startsWith("辰戌相冲") }) // 「辰土……冲戌」
        val yiChou6 = yJiang6.yuns.single { it.yunName.startsWith("乙丑") }
        assertEquals("1995-2004", yiChou6.yearRange) // 己卯年（1999）在其中
        assertTrue("${yiChou6.yunZhiNotes}", yiChou6.yunZhiNotes.contains("运支丑与命局月支戌（丑戌）互刑——两方均受伤")) // 「再一次」——运先刑戌
        assertTrue("${yiChou6.liuNianNotes}", yiChou6.liuNianNotes.contains("1999己卯：流年干己合命局日干甲（甲己合化土）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化")) // 「己土合绊甲木」——己为己卯年之干
        assertTrue("${yiChou6.liuNianZhiNotes}", yiChou6.liuNianZhiNotes.contains("1999己卯：流年支卯合命局月支戌（卯戌合绊·六合·合化火）——两方均减力")) // 「卯木再一次绊伤月令戌土」
        // 乾造（逆排）则己未运 2002–2011（运干己合日干甲），而己卯年 1999 在庚申运——师断「己未大运」与讲义所列大运（顺排）不合，存疑
        val yJiang6M = YunBoCalculator.analyze(jiang6, DaYunCalculator.compute(jiang6, Gender.MALE), Gender.MALE)
        val jiWei6 = yJiang6M.yuns.single { it.yunName.startsWith("己未") }
        assertEquals("2002-2011", jiWei6.yearRange)
        assertTrue(jiWei6.heNote, jiWei6.heNote.startsWith("运干己合命局日干甲（甲己合化土）"))
        assertEquals("庚申运", yJiang6M.yuns.single { it.yearRange.split("-")[0].toInt() <= 1999 && it.yearRange.split("-")[1].toInt() >= 1999 }.yunName)
        // 相对论之总说（「不同格局中六亲的旺衰所占的相对百分比不同……在不同的格局就会有吉凶大小之分」）——通则未授细则，引擎不落；「因肝病死亡」之应不判
        // 第十章三节三例（乾 癸丑 丁巳 庚申 庚辰——第二节·一例3 重出，1973）：大运「丙辰 乙卯 甲寅 癸丑 壬子」；「甲寅大运，丁亥年，
        //   甲木财星生丁火官星，寅木冲申金大吉财发千万」——引擎：甲寅运自 1999 年至 2008 年，丁亥年（2007）在其中；
        //   「寅木冲申金」＝运支寅冲命局日支申；「甲木财星生丁火官星」——甲为运干、丁为流年干（运与年之间）兼命局月干，运干甲生月干丁
        val er3 = chartOf(s("癸"), b("丑"), s("丁"), b("巳"), s("庚"), b("申"), s("庚"), b("辰"), fromYear = 1973, toYear = 1973)
        val ye3 = YunBoCalculator.analyze(er3, DaYunCalculator.compute(er3, Gender.MALE), Gender.MALE)
        val jiaYin = ye3.yuns.single { it.yunName.startsWith("甲寅") }
        assertEquals("1999-2008", jiaYin.yearRange)
        assertTrue("${jiaYin.yunZhiNotes}", jiaYin.yunZhiNotes.any { it.startsWith("运支寅冲命局日支申（寅申相冲）") }) // 「寅木冲申金」
        assertTrue("${jiaYin.yunGanNotes}", jiaYin.yunGanNotes.any { it == "运干甲生月干丁·力小（异性相生力小）" }) // 财星生官星（命局月干丁）
        assertEquals(
            listOf(
                "2007丁亥：流年干丁帮月干丁（同属火）",
                "2007丁亥：流年干丁克日干庚·力小（异性相克力小）",
                "2007丁亥：流年干丁克时干庚·力小（异性相克力小）",
            ),
            jiaYin.liuNianGanNotes.filter { it.startsWith("2007丁亥：") },
        )
        assertTrue("${jiaYin.liuNianZhiNotes}", jiaYin.liuNianZhiNotes.any { it.startsWith("2007丁亥：流年支亥冲命局月支巳（巳亥相冲）") })
        assertTrue(
            "${jiaYin.liuNianDuiYunNotes}",
            jiaYin.liuNianDuiYunNotes.any { it == "2007丁亥：流年干丁泄运干甲（运干甲生流年干丁）·力小（异性相生力小）" }, // 「甲木财星生丁火官星」——运与年之间
        )
        // 第十章三节四例 龚某 壬辰 癸丑 戊午 庚申（乾造，1953）：大运「甲寅 乙卯 丙辰 丁巳 戊午」；「乙卯大运为官星出现被制即升……
        //   也可看成乙木官星合绊庚金启了好作用升官」「戊午大运，戊午即是命局中的日干、日支来到大运上……癸未年，未土合绊午火，印星
        //   直接被制丧母。甲申年，甲木直接克戊土患上肝癌……乙酉年，酉绊丑丑填实泄午火大凶」
        val gongBazi = chartOf(s("壬"), b("辰"), s("癸"), b("丑"), s("戊"), b("午"), s("庚"), b("申"), fromYear = 1952, toYear = 1953)
        val ygo = YunBoCalculator.analyze(gongBazi, DaYunCalculator.compute(gongBazi, Gender.MALE), Gender.MALE)
        assertEquals("1953-01-07T15:00", gongBazi.birthDateTime.toString())
        assertEquals(listOf("甲寅运", "乙卯运", "丙辰运", "丁巳运", "戊午运"), ygo.yuns.take(5).map { it.yunName })
        val yiMao = ygo.yuns.single { it.yunName.startsWith("乙卯") }
        assertTrue(yiMao.heNote, yiMao.heNote.startsWith("运干乙合命局时干庚（乙庚合化金）")) // 「乙木官星合绊庚金」
        // 命局之干支来到流年上——分干支论（三节四；三节九例1）：干支全同者三，另有一支或一干同至者
        val lai = yiMao.liuNianLaiYunNotes.joinToString("\n")
        assertTrue(lai, lai.contains("1973癸丑：命局之干支来到流年上——流年干癸即命局月干癸、支丑即命局月支丑"))
        assertTrue(lai, lai.contains("1978戊午：命局之干支来到流年上——流年干戊即命局日干戊、支午即命局日支午"))
        assertTrue(lai, lai.contains("1980庚申：命局之干支来到流年上——流年干庚即命局时干庚、支申即命局时支申"))
        assertTrue(lai, lai.contains("1976丙辰：命局之干支来到流年上——流年干丙不在命局、支辰即命局年支辰"))
        assertEquals("", yiMao.laiYunNote)
        val wuWu = ygo.yuns.single { it.yunName.startsWith("戊午") }
        assertTrue(wuWu.yearRange, wuWu.yearRange.startsWith("2002"))
        assertEquals(
            "命局之干支来到大运上（第十章三节四）：运干戊即命局日干戊、支午即命局日支午——运岁干支与大运流年直接作用时，以命局之干支被作用论" +
                "；干支同时离开此运必不吉（师断，引擎不判吉凶）",
            wuWu.laiYunNote,
        )
        assertTrue("${wuWu.liuNianZhiNotes}", wuWu.liuNianZhiNotes.any { it.startsWith("2003癸未：流年支未合命局日支午（午未合绊") }) // 「未土合绊午火」
        assertTrue("${wuWu.liuNianGanNotes}", wuWu.liuNianGanNotes.any { it == "2004甲申：流年干甲克日干戊·力大（同性相克力大）" }) // 「甲木直接克戊土」
        // 「酉绊丑」——流年支之半合自此亦列（此前流年支只列六合）
        assertTrue("${wuWu.liuNianZhiNotes}", wuWu.liuNianZhiNotes.any { it.startsWith("2005乙酉：流年支酉合命局月支丑（酉丑合绊·墓地半合·合化金）") })
        assertTrue("${wuWu.liuNianZhiShengKeNotes}", wuWu.liuNianZhiShengKeNotes.none { it.startsWith("2005乙酉：") && it.contains("月支丑") })
        // 运与年之间（第十章三节七后列之）：「庚申年制乙卯」「丁卯年，卯木制辰土」
        assertTrue(
            "${yiMao.liuNianDuiYunNotes}",
            yiMao.liuNianDuiYunNotes.any { it == "1980庚申：流年干庚合运干乙（乙庚合化金）——运与年之五合，相化有极其严格的条件，并不是所有的五合皆论化" } &&
                yiMao.liuNianDuiYunNotes.any { it == "1980庚申：流年支申克运支卯·金克木" },
        )
        val bingChen = ygo.yuns.single { it.yunName.startsWith("丙辰") }
        assertTrue("${bingChen.liuNianDuiYunNotes}", bingChen.liuNianDuiYunNotes.any { it == "1987丁卯：流年支卯克运支辰·木克土" })
        // 第十章四节·四例6 上集龚某——同盘重出（此为其节文；核对数不另计）：「身弱无官为吉，命主为官。局中无官星，升官必在大运流年官星对命局作用有利时。
        //   乙卯大运，乙木官星泄癸水合庚金为吉。庚申流年，乙庚正合此年提升为陪审员。丙辰大运，丁卯流年。卯木官星克局中最大的忌神辰土大吉，
        //   此年提升为法厅厅长（卯木官星启了好作用）」——对前例「升为陪审元」「法庭厅长」；【疑讹】「法厅厅长」疑当作「法庭厅长」。
        //   前例未补之条：局中无官杀、运干乙泄月干癸、流年支卯克命局年支辰
        assertEquals("身弱格（扶抑）", ygo.geJu) // 「（身弱用印比）」
        assertTrue("${ygo.queShiNotes}", ygo.queShiNotes.contains("局中无官杀（木）：无木克土（比劫：年支辰、月支丑）；无木泄水（财：年干壬、月干癸）；无木生火（印枭：日支午）")) // 「局中无官星」
        assertTrue("${yiMao.yunGanNotes}", yiMao.yunGanNotes.contains("运干乙泄月干癸（月干癸生运干乙）·力大（同性相生力大）")) // 「乙木官星泄癸水」
        assertTrue("${yiMao.yunZhiShengKeNotes}", yiMao.yunZhiShengKeNotes.contains("运支卯克命局年支辰·木克土"))
        assertTrue("${bingChen.yunZhiShengKeNotes}", bingChen.yunZhiShengKeNotes.contains("运支辰泄命局日支午——辰丑土之中藏水，不克水、泄火（晦火）")) // 前例「辰土制火为忌」
        assertTrue("${bingChen.liuNianZhiShengKeNotes}", bingChen.liuNianZhiShengKeNotes.contains("1987丁卯：流年支卯克命局年支辰·木克土")) // 「卯木官星克局中最大的忌神辰土」
        // 「局中最大的忌神辰土」——引擎之忌神列为财官伤（年干壬、月干癸、时干庚、时支申），年支辰在「另列」组（比肩——辰丑不帮扶戊己土）而泄用神日支午火：
        //   忌神之序未授，不判
        // 第十章三节五例 岳飞 癸未 乙卯 甲子 己巳（1103）：引擎历法于 1103 年节气不准（1103-03-31 已作丙辰月），四柱不能经真实历法排出，
        //   以直接构造四柱、生辰取 1103-03-31 巳时锚定（此日在引擎历法为甲子日；儒略历 1103-03-24 即史载崇宁二年二月十五日）；
        //   大运「甲寅 癸丑 壬子 辛亥」；「辛亥大运，亥卯未三合绊，从强格制其卯木旺神必出大凶，辛酉流年，酉又冲卯必出大凶，
        //   况且辛金冲乙木」——引擎：辛亥运 1133–1142，辛酉年（1141）在其中（起运之年系于节气之算，古历未必精确，存疑）
        val yue = BaziResult(
            Pillar(s("癸"), b("未")), Pillar(s("乙"), b("卯")), Pillar(s("甲"), b("子")), Pillar(s("己"), b("巳")),
            LocalDateTime.of(1103, 3, 31, 10, 0),
        )
        val yy = YunBoCalculator.analyze(yue, DaYunCalculator.compute(yue, Gender.MALE), Gender.MALE)
        assertEquals(listOf("甲寅运", "癸丑运", "壬子运", "辛亥运"), yy.yuns.take(4).map { it.yunName })
        val xinHai = yy.yuns.single { it.yunName.startsWith("辛亥") }
        assertEquals("1133-1142", xinHai.yearRange)
        assertTrue(xinHai.chongNote, xinHai.chongNote.startsWith("运干辛冲命局月干乙：乙辛相冲")) // 「辛金冲乙木」
        assertTrue("${xinHai.yunZhiNotes}", xinHai.yunZhiNotes.any { it.startsWith("运支亥与命局年支未、月支卯成三合木局") }) // 「亥卯未三合绊」
        assertTrue("${xinHai.liuNianZhiNotes}", xinHai.liuNianZhiNotes.any { it.startsWith("1141辛酉：流年支酉冲命局月支卯（卯酉相冲）") }) // 「酉又冲卯」
        assertTrue("${xinHai.liuNianNotes}", xinHai.liuNianNotes.any { it.startsWith("1141辛酉：流年干辛冲命局月干乙：乙辛相冲") }) // 「辛金冲乙木」
        run {
            val old = YongShenCalculator.analyze(yue)
            val strength = StrengthEngine.analyze(yue)
            val teShu = TeShuGeJuCalculator.analyze(yue)
            val jb = JinBiaoCalculator.analyze(yue, null, Gender.MALE)
            println("[云博第十章三节五例 岳飞] ${yue.birthDateTime} ${yue.fullBazi}｜云博：${yy.wangShuai}｜${yy.geJu}｜${yy.xunKongNote}")
            println(
                "[云博第十章三节五例 岳飞·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 〔第十章四节·（十一）论格局高低 5「局中有忌神被制格局才高」之又例 民族英雄岳飞——同盘重出（2026-12-26 到）：「此命从强格。局中未土、己土为大忌，
        //   卯木制未、甲制己大吉，己、未被制格局方成从强。从强用劫力大，局中无官必为官命。如果没有此未土、己土格局不会如此之高。」——较前出增「己土」于「大忌」、
        //   「甲制己」「己、未被制格局方成从强」，「但是若无未、己二土格局不会如此之高」改作「如果没有此未土、己土格局不会如此之高」，不载大运吉凶诸句；
        //   名作「民族英雄岳飞」，十神、四柱、大运同；身旺、从强格·从比同前——判法无改，核对数不另计〕
        // 「局中未土、己土为大忌」——年支未、时干己皆正财；从强格之忌神为财、官（引擎以格局定用忌——此例与师合）
        assertEquals("正财", tenGodOfBranch(yue.dayPillar.stem, yue.yearPillar.branch).chinese)
        assertEquals("正财", tenGodOfStem(yue.dayPillar.stem, yue.hourPillar.stem).chinese)
        assertEquals("用神为印枭、比劫，忌神为财、官（与上方用神忌神之读同，以从格为准）", yy.geJuNotes[1].substringBefore("；"))
        assertEquals("财·官·伤（抑制日元）：年支未（正财）、时干己（正财）、时支巳（食神）", yy.yongShenNotes.first { it.startsWith("财·官·伤（抑制日元）") })
        // 「卯木制未」——引擎曰合绊：卯未墓地半合、两方均减力，月支卯旺受伤力轻、年支未弱受伤力重（卯月土处死之地）；年支未受制一次
        assertEquals("SI", yy.zhiLiDu.first { it.label == "年支未" }.state.name)
        assertEquals(1, yy.zhiLiDu.first { it.label == "年支未" }.zhi)
        assertEquals(listOf("年支未 减力", "月支卯 减力"), yy.zhiYong.first { it.pair == "年支未—月支卯" }.effects)
        // 「甲制己」——日干—时干：甲己相合互绊，并列其克
        assertEquals(listOf("甲己相合·合化土（一六之合）——命局相邻二干不以化论，相合为互绊", "甲克己·力小（异性相克力小）"), yy.ganGuanXi[2].actions)
        // 「己、未被制格局方成从强」——财官皆无力——年支未、时干己 → 从强格·从比（「此命从强格」✓；「从强用劫力大」——引擎所从曰从比，另注时支巳「从强用伤食」）
        assertTrue("${yy.geJuNotes}", yy.geJuNotes[0].contains("生扶4字（年干癸、月干乙、月支卯、日支子），财官皆无力——年支未、时干己；食伤时支巳泄身为用——从强用伤食——从强格·从比"))
        // 「局中无官」
        assertTrue("${yy.queShiNotes}", yy.queShiNotes.contains("局中无官杀（金）：无金克木（比劫：月干乙、月支卯）；无金泄土（财：年支未、时干己）；无金生水（印枭：年干癸、日支子）"))
        // 大运十神「比 印 枭 官」
        assertEquals(listOf("比肩", "正印", "偏印", "正官"), listOf("甲", "癸", "壬", "辛").map { c -> tenGodOfStem(yue.dayPillar.stem, s(c)).chinese })
        // 「必为官命」「格局不会如此之高」——格局高低、应事之法，细则未授，不判
        // 第十章三节六例 绥凌孙某 己酉 庚午 甲子 丁卯（乾造，1969；第七章·四例1 重出）：大运「己巳 戊辰 丁卯 丙寅 乙丑」；
        //   「局中印比皆伤甲木日元只能顺其自然从弱。……戊辰大运，辰土生酉，酉增力泄己力大此运克父。辛未年，未土财星合绊
        //   月令午火不吉，午火受伤庚旺泄己有力丧父」
        val sun69 = chartOf(s("己"), b("酉"), s("庚"), b("午"), s("甲"), b("子"), s("丁"), b("卯"), fromYear = 1969, toYear = 1969)
        val ys = YunBoCalculator.analyze(sun69, DaYunCalculator.compute(sun69, Gender.MALE), Gender.MALE)
        assertEquals("1969-06-18T05:00", sun69.birthDateTime.toString())
        assertEquals(listOf("己巳运", "戊辰运", "丁卯运", "丙寅运", "乙丑运"), ys.yuns.take(5).map { it.yunName })
        assertEquals("从弱格·从官杀、从食伤（从儿）", ys.geJu) // 「局中印比皆伤……从弱」——日支子水冲伤一次、又泄于时支卯木
        val wuChen = ys.yuns.single { it.yunName.startsWith("戊辰") }
        assertTrue(wuChen.yearRange, wuChen.yearRange.startsWith("1983"))
        assertTrue("${wuChen.yunZhiNotes}", wuChen.yunZhiNotes.any { it.startsWith("运支辰合命局年支酉（辰酉合绊") && it.contains("酉增力") }) // 「辰土生酉，酉增力」
        assertTrue("${wuChen.liuNianZhiNotes}", wuChen.liuNianZhiNotes.any { it.startsWith("1991辛未：流年支未合命局月支午（午未合绊") }) // 「未土财星合绊月令午火」
        // 第十章三节七例 林彪元帅 丁未 辛亥 庚寅 己卯（乾造，1907；第十章·一例1「高官林某」重出）：大运「庚戌 己酉 戊申 丁未 丙午 乙巳」；
        //   「丁未、丙午大运中官星旺制身……丙午为所谓的虚用神运却克身为吉运，云博这里大运的虚实可不分……乙巳大运，乙木生丁火冲辛金，
        //   此运官升，但巳火冲局中最有力的用神亥水必出大凶。遇辛亥流年，亥水被巳火冲大凶」
        val linBiao = chartOf(s("丁"), b("未"), s("辛"), b("亥"), s("庚"), b("寅"), s("己"), b("卯"), fromYear = 1907, toYear = 1907)
        val ylb = YunBoCalculator.analyze(linBiao, DaYunCalculator.compute(linBiao, Gender.MALE), Gender.MALE)
        assertEquals("1907-12-07T05:00", linBiao.birthDateTime.toString())
        assertEquals(listOf("庚戌运", "己酉运", "戊申运", "丁未运", "丙午运", "乙巳运"), ylb.yuns.take(6).map { it.yunName })
        assertEquals("从弱格·从财", ylb.geJu) // 「此命局为从弱格易判」
        val dingWei = ylb.yuns.single { it.yunName.startsWith("丁未") }
        assertTrue(dingWei.yunGanNotes.toString(), dingWei.yunGanNotes.contains("运干丁克日干庚·力小（异性相克力小）")) // 「官星旺制身」
        val bingWu = ylb.yuns.single { it.yunName.startsWith("丙午") }
        assertTrue(bingWu.yunGanNotes.toString(), bingWu.yunGanNotes.contains("运干丙克日干庚·力大（同性相克力大）"))
        val yiSi = ylb.yuns.single { it.yunName.startsWith("乙巳") }
        assertTrue(yiSi.chongNote, yiSi.chongNote.startsWith("运干乙冲命局月干辛：乙辛相冲")) // 「冲辛金」（讲义作「冲乙木」，疑讹）
        assertTrue("${yiSi.yunGanNotes}", yiSi.yunGanNotes.contains("运干乙生年干丁·力大（同性相生力大）")) // 「乙木生丁火」
        assertTrue("${yiSi.yunZhiNotes}", yiSi.yunZhiNotes.any { it.startsWith("运支巳冲命局月支亥（巳亥相冲）") }) // 「巳火冲……亥水」
        // 「遇辛亥流年，亥水被巳火冲」——运与年之间；辛亥又即命局月柱，命局之干支来到流年上
        assertTrue("${yiSi.liuNianDuiYunNotes}", yiSi.liuNianDuiYunNotes.any { it == "1971辛亥：流年支亥冲运支巳（巳亥相冲）——受冲两方均减力；运与年相冲，大运之支受伤" })
        // 冲名以干序之先者居首（第二章·4「乙辛相冲」），与命局、运岁之于命局之冲名一律
        assertTrue("${yiSi.liuNianDuiYunNotes}", yiSi.liuNianDuiYunNotes.any { it == "1971辛亥：流年干辛冲运干乙：乙辛相冲——相冲双方均减力" })
        // 命局之干支来到流年上——分干支论（三节四）：干支全同者二（丁未＝年柱、辛亥＝月柱），一干或一支同至者亦列
        val laiL = yiSi.liuNianLaiYunNotes.joinToString("\n")
        assertTrue(laiL, laiL.contains("1967丁未：命局之干支来到流年上——流年干丁即命局年干丁、支未即命局年支未"))
        assertTrue(laiL, laiL.contains("1971辛亥：命局之干支来到流年上——流年干辛即命局月干辛、支亥即命局月支亥"))
        assertTrue(laiL, laiL.contains("1974甲寅：命局之干支来到流年上——流年干甲不在命局、支寅即命局日支寅"))
        // 阎锡山命造 癸未 辛酉 乙酉 丁亥（乾造，1883）：大运「庚申 己未 戊午 丁巳 丙辰 乙卯 甲寅 癸丑」；「局中官杀虽旺，有旺印
        //   化泄却不从弱。……己未、戊午、丁巳、丙辰运皆是火旺制官杀之运，乙卯、甲寅运是帮身之旺运，癸丑大运，丑冲未又合而待用
        //   必为寿终运。癸丑大运，庚子年，亥子丑三会绊亥水被制，丑旺冲未，局中官旺无制克身死于台湾」
        val yan = chartOf(s("癸"), b("未"), s("辛"), b("酉"), s("乙"), b("酉"), s("丁"), b("亥"), fromYear = 1883, toYear = 1883)
        val yya = YunBoCalculator.analyze(yan, DaYunCalculator.compute(yan, Gender.MALE), Gender.MALE)
        assertEquals("1883-10-08T21:00", yan.birthDateTime.toString()) // 史载阎锡山生于 1883 年 10 月 8 日
        assertEquals(listOf("庚申运", "己未运", "戊午运", "丁巳运", "丙辰运", "乙卯运", "甲寅运", "癸丑运"), yya.yuns.take(8).map { it.yunName })
        assertEquals("身弱格（扶抑）", yya.geJu) // 「有旺印化泄却不从弱」
        // 〔2026-12-25：（十一）论格局高低 3 之后又重出此盘——「局中官杀虽旺，有旺印化泄却不从弱。局中官杀旺被制大吉，命主官居高位，统领一方土地。
        //   癸丑大运，庚子年，亥子丑三会绊亥水被制，丑旺冲未，局中官旺无制克身死于台湾」——文字尽见前出，核对数不另计；补前例未锚之命局二条〕
        assertTrue("${yya.zhiYong}", yya.zhiYong.first { it.pair == "年支未—月支酉" }.text.startsWith("年支未土克月支酉金")) // 「局中官杀旺被制」——未土制杀（年支不以空亡论）
        assertTrue("${yya.zhiYong}", yya.zhiYong.first { it.pair == "日支酉—时支亥" }.text.startsWith("日支酉金生时支亥水")) // 「有旺印化泄」
        val jiWei = yya.yuns.single { it.yunName.startsWith("己未") }
        // 「己未……火旺制官杀之运」——未为燥土、藏火克金（第六章·7），不作土生金论
        assertTrue("${jiWei.yunZhiShengKeNotes}", jiWei.yunZhiShengKeNotes.any { it == "运支未克命局月支酉——未戌土之中藏火，克金" })
        val wuWuY = yya.yuns.single { it.yunName.startsWith("戊午") }
        assertTrue("${wuWuY.yunZhiShengKeNotes}", wuWuY.yunZhiShengKeNotes.any { it == "运支午克命局月支酉·火克金" })
        val dingSi = yya.yuns.single { it.yunName.startsWith("丁巳") }
        assertTrue("${dingSi.yunGanNotes}", dingSi.yunGanNotes.contains("运干丁克月干辛·力大（同性相克力大）"))
        val bingChenY = yya.yuns.single { it.yunName.startsWith("丙辰") }
        assertTrue("${bingChenY.yunGanNotes}", bingChenY.yunGanNotes.contains("运干丙克月干辛·力小（异性相克力小）"))
        val yiMaoY = yya.yuns.single { it.yunName.startsWith("乙卯") }
        assertTrue("${yiMaoY.yunGanNotes}", yiMaoY.yunGanNotes.contains("运干乙帮日干乙（同属木）")) // 「帮身之旺运」
        val jiaYinY = yya.yuns.single { it.yunName.startsWith("甲寅") }
        assertTrue("${jiaYinY.yunGanNotes}", jiaYinY.yunGanNotes.contains("运干甲帮日干乙（同属木）"))
        val guiChouY = yya.yuns.single { it.yunName.startsWith("癸丑") }
        assertTrue("${guiChouY.yunZhiNotes}", guiChouY.yunZhiNotes.any { it.startsWith("运支丑冲命局年支未（丑未相冲）") }) // 「丑冲未」
        assertTrue("${guiChouY.yunZhiNotes}", guiChouY.yunZhiNotes.any { it.startsWith("运支丑合命局月支酉（酉丑合绊") }) // 「又合而待用」
        // 「亥子丑三会绊亥水被制」——流年支子、运支丑、命局时支亥成三会北方水局。引擎所排癸丑运自 1963 年起，庚子年（1960）在甲寅运，
        // 与师断「癸丑大运，庚子年」差三年（起运之数存疑）——三会之式见同运壬子年（1972）
        assertTrue("${guiChouY.liuNianZhiNotes}", guiChouY.liuNianZhiNotes.any { it.startsWith("1972壬子：流年支子与运支丑、命局时支亥成三会北方水局") })
        // 第十章三节八例 乾 癸巳 癸亥 丙子 戊戌（1953）：大运「壬戌 辛酉 庚申 己未 戊午」；「庚申大运，壬戌年。壬水逢庚金生克丙有力，
        //   偏财作用不吉此年父亲病重耗财。癸亥年，癸亥逢庚申生必不吉」——运与年之间：运干庚生流年干壬、流年干癸，运支申生流年支亥
        val xu8 = chartOf(s("癸"), b("巳"), s("癸"), b("亥"), s("丙"), b("子"), s("戊"), b("戌"), fromYear = 1953, toYear = 1953)
        val yx8 = YunBoCalculator.analyze(xu8, DaYunCalculator.compute(xu8, Gender.MALE), Gender.MALE)
        assertEquals("1953-11-21T19:00", xu8.birthDateTime.toString())
        assertEquals(listOf("壬戌运", "辛酉运", "庚申运", "己未运", "戊午运"), yx8.yuns.take(5).map { it.yunName })
        assertEquals("从弱格·从官杀", yx8.geJu) // 讲义标从弱格（文曰身弱格）
        val gengShen = yx8.yuns.single { it.yunName.startsWith("庚申") }
        assertEquals("1978-1987", gengShen.yearRange) // 壬戌年（1982）、癸亥年（1983）在其中
        assertEquals("", gengShen.laiYunNote) // 庚申之干支皆不在命局
        assertTrue("${gengShen.liuNianNotes}", gengShen.liuNianNotes.any { it.startsWith("1982壬戌：流年干壬冲命局日干丙：丙壬相冲") }) // 「壬水……克丙有力」
        assertTrue("${gengShen.liuNianDuiYunNotes}", gengShen.liuNianDuiYunNotes.any { it == "1982壬戌：流年干壬泄运干庚（运干庚生流年干壬）·力大（同性相生力大）" }) // 「壬水逢庚金生」
        assertEquals(
            listOf(
                "1983癸亥：流年支亥泄运支申（运支申生流年支亥）", // 「癸亥逢庚申生」
                "1983癸亥：流年干癸泄运干庚（运干庚生流年干癸）·力小（异性相生力小）",
            ),
            gengShen.liuNianDuiYunNotes.filter { it.startsWith("1983癸亥：") },
        )
        val lai8 = gengShen.liuNianLaiYunNotes.joinToString("\n")
        assertTrue(lai8, lai8.contains("1983癸亥：命局之干支来到流年上——流年干癸即命局年干癸、月干癸、支亥即命局月支亥"))
        assertTrue(lai8, lai8.contains("1982壬戌：命局之干支来到流年上——流年干壬不在命局、支戌即命局时支戌"))
        // 第十章三节九例1 乾 癸丑 甲寅 己丑 甲子（乾造，1973；第七章·例十五、第八章·六例1 重出）：「日支丑土不帮日元己土为用，己土日元
        //   从弱。局中无印星……辛亥大运甲申年，辛金克制甲木，甲木为命局中出现即辛金克制甲木，申金又冲局中寅木大凶。印星为火，
        //   金为忌无火克制火必不吉，火印为母此年母去世」
        val zhan = chartOf(s("癸"), b("丑"), s("甲"), b("寅"), s("己"), b("丑"), s("甲"), b("子"), fromYear = 1973, toYear = 1973)
        val yz9 = YunBoCalculator.analyze(zhan, DaYunCalculator.compute(zhan, Gender.MALE), Gender.MALE)
        assertEquals("1973-02-22T00:00", zhan.birthDateTime.toString())
        assertEquals(listOf("癸丑运", "壬子运", "辛亥运", "庚戌运"), yz9.yuns.take(4).map { it.yunName })
        assertEquals("从弱格·从官杀", yz9.geJu) // 「己土日元从弱」
        val xinHai9 = yz9.yuns.single { it.yunName.startsWith("辛亥") }
        assertEquals("1999-2008", xinHai9.yearRange) // 甲申年（2004）在其中
        assertTrue("${xinHai9.yunGanNotes}", xinHai9.yunGanNotes.contains("运干辛克月干甲·力小（异性相克力小）")) // 「辛金克制甲木」
        assertTrue("${xinHai9.liuNianZhiNotes}", xinHai9.liuNianZhiNotes.any { it.startsWith("2004甲申：流年支申冲命局月支寅（寅申相冲）") }) // 「申金又冲局中寅木」
        // 「甲木为命局中出现即辛金克制甲木」——流年干甲即命局月干、时干：命局之干来到流年上（三节四，唯干同至者亦是）；运干辛克之
        assertTrue("${xinHai9.liuNianLaiYunNotes}", xinHai9.liuNianLaiYunNotes.contains("2004甲申：命局之干支来到流年上——流年干甲即命局月干甲、时干甲、支申不在命局"))
        assertTrue("${xinHai9.liuNianDuiYunNotes}", xinHai9.liuNianDuiYunNotes.contains("2004甲申：运干辛克流年干甲·力小（异性相克力小）"))
        assertTrue("${xinHai9.liuNianDuiYunNotes}", xinHai9.liuNianDuiYunNotes.contains("2004甲申：流年支申生运支亥·金生水"))
        // 第十章四节·十例2 某个体户 癸丑 甲寅 己丑 甲子——同盘重出（第七章例十五、第八章六例一、第十章三节九例1；此为其节文——「大运流年自然运行规律」之例；
        //   核对数不另计）：「日支丑土不帮日元己土为用，己土日元从弱。局中无印星，断母亲应然看印星。辛亥大运甲申年，辛金克制甲木申金冲局中寅木大凶，此年母去世。
        //   读者从此命局举一反三来熟悉命局六亲不全的断法，此断法并非是百神论」——前例未补之条：旬空、局中无印枭；运岁之条同上
        assertEquals("日柱己丑属甲申旬——旬空午未", yz9.xunKongNote) // 「（午未空）」
        assertTrue("${yz9.queShiNotes}", yz9.queShiNotes.contains("局中无印枭（火）：无火克金（食伤亦不在局中）；无火泄木（官杀：月干甲、月支寅、时干甲）；无火生土（比劫：年支丑、日支丑）")) // 「局中无印星」
        assertTrue("${xinHai9.liuNianZhiNotes}", xinHai9.liuNianZhiNotes.contains("2004甲申：流年支申冲命局月支寅（寅申相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤")) // 「申金冲局中寅木」
        // 「断母亲应然看印星」「此年母去世」——命局六亲不全之断法（师言「并非是百神论」），细则未授，不判
        // 第十章三节九例2 乾 己酉 甲戌 辛未 癸巳（1969）：大运「癸酉 壬申 辛未 庚午 己巳」；「月令戌土空亡，辛金日元反旺。取甲木、未土、
        //   癸水、巳火为用。……庚午大运，庚金冲甲木力大。巳午未三合绊不吉，此运甲木受伤为伤灾运。……丙年绊辛克庚不会受伤，庚年庚不增力
        //   亦不会受伤，辛年泄己也不会受伤，丁亥年丁冲癸力大，辛旺克甲伤灾。……实际此人在07 年被坍塌的楼板砸折双腿。……丁克庚只是
        //   外因与外因作用，庚金被克应有力量作用于命局」
        val e9 = chartOf(s("己"), b("酉"), s("甲"), b("戌"), s("辛"), b("未"), s("癸"), b("巳"), fromYear = 1969, toYear = 1969)
        val y92 = YunBoCalculator.analyze(e9, DaYunCalculator.compute(e9, Gender.MALE), Gender.MALE)
        assertEquals("1969-10-23T09:00", e9.birthDateTime.toString())
        assertEquals(listOf("癸酉运", "壬申运", "辛未运", "庚午运", "己巳运"), y92.yuns.take(5).map { it.yunName })
        assertEquals("身旺格（扶抑）", y92.geJu)
        val gengWu = y92.yuns.single { it.yunName.startsWith("庚午") }
        assertEquals("2004-2013", gengWu.yearRange) // 丁亥年（2007）在其中
        assertEquals(
            "运干庚冲命局月干甲：甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（甲之木力弱，减力大）",
            gengWu.chongNote, // 「庚金冲甲木力大」
        )
        assertTrue("${gengWu.yunZhiNotes}", gengWu.yunZhiNotes.any { it.startsWith("运支午与命局日支未、时支巳成三会南方火局") }) // 「巳午未三合绊」——巳午未为三会
        val d9 = gengWu.liuNianDuiYunNotes.joinToString("\n")
        assertTrue(d9, d9.contains("2006丙戌：流年干丙克运干庚·力大（同性相克力大）")) // 「丙年绊辛克庚」
        assertTrue("${gengWu.liuNianNotes}", gengWu.liuNianNotes.any { it.startsWith("2006丙戌：流年干丙合命局日干辛（丙辛合化水）") }) // 「绊辛」
        assertTrue(d9, d9.contains("2010庚寅：流年干庚帮运干庚（同属金）")) // 「庚年庚不增力亦不会受伤」
        assertTrue("${gengWu.liuNianGanNotes}", gengWu.liuNianGanNotes.contains("2011辛卯：流年干辛泄年干己（年干己生流年干辛）·力大（同性相生力大）")) // 「辛年泄己」
        assertTrue(
            "${gengWu.liuNianNotes}",
            gengWu.liuNianNotes.any { it.startsWith("2007丁亥：流年干丁冲命局时干癸：丁癸相冲") && it.contains("（癸之水力弱，减力大）") }, // 「丁亥年丁冲癸力大」
        )
        assertTrue(d9, d9.contains("2007丁亥：流年干丁克运干庚·力小（异性相克力小）")) // 「丁克庚只是外因与外因作用」
        // 第十章三节九例3 某书中命例 乾 戊寅 甲子 乙酉 辛巳（1938）：大运「乙丑 丙寅 丁卯 戊辰 己巳」；「此命局从旺不成只能身旺用官、伤。
        //   局中官为用被制重为官灾命。乙丑大运。丑土为偏财为父，51 年辛卯，卯木克丑土为同性相克力大，当年丧父。丙寅大运，丙火合绊辛金，
        //   此运即为官灾运。丁酉流年，丁火又克辛金，辛金受伤大凶命主此年因政治犯罪入狱被判15 年，直到丁卯运的72 年壬子才出来。
        //   壬克丁，卯刑子官被救出狱」
        val s9 = chartOf(s("戊"), b("寅"), s("甲"), b("子"), s("乙"), b("酉"), s("辛"), b("巳"), fromYear = 1938, toYear = 1938)
        val ys3 = YunBoCalculator.analyze(s9, DaYunCalculator.compute(s9, Gender.MALE), Gender.MALE)
        assertEquals("1938-12-19T09:00", s9.birthDateTime.toString())
        assertEquals(listOf("乙丑运", "丙寅运", "丁卯运", "戊辰运", "己巳运"), ys3.yuns.take(5).map { it.yunName })
        assertEquals("身旺格（扶抑）", ys3.geJu) // 「从旺不成只能身旺用官、伤」
        val yiChou = ys3.yuns.single { it.yunName.startsWith("乙丑") }
        assertEquals("1945-1954", yiChou.yearRange) // 辛卯年（1951）在其中
        assertTrue("${yiChou.liuNianDuiYunNotes}", yiChou.liuNianDuiYunNotes.contains("1951辛卯：流年支卯克运支丑·木克土")) // 「卯木克丑土」——父（偏财）受克
        val bingYin = ys3.yuns.single { it.yunName.startsWith("丙寅") }
        assertEquals("1955-1964", bingYin.yearRange) // 丁酉年（1957）在其中
        assertTrue(bingYin.heNote, bingYin.heNote.startsWith("运干丙合命局时干辛（丙辛合化水）")) // 「丙火合绊辛金」
        assertTrue("${bingYin.liuNianGanNotes}", bingYin.liuNianGanNotes.contains("1957丁酉：流年干丁克时干辛·力大（同性相克力大）")) // 「丁火又克辛金」
        val dingMao = ys3.yuns.single { it.yunName.startsWith("丁卯") }
        assertEquals("1965-1974", dingMao.yearRange) // 壬子年（1972）在其中
        assertTrue("${dingMao.yunZhiNotes}", dingMao.yunZhiNotes.any { it.startsWith("运支卯与命局月支子（子卯）") }) // 「卯刑子」
        assertTrue("${dingMao.liuNianDuiYunNotes}", dingMao.liuNianDuiYunNotes.any { it.startsWith("1972壬子：流年干壬合运干丁（丁壬合化木）") }) // 「壬克丁」——壬丁为五合（讲义曰克）
        // 第十章三节九例4 易友提供命例 乾 丙午 庚寅 癸亥 乙卯（1966；第七章·五例重出）：大运「辛卯 壬辰 癸巳 甲午 乙未」；「日支亥水二次受制，
        //   月干庚金弱而受制，癸水日元从弱。乙未大运，未土合绊局中亥水、卯木……丁亥流年，亥卯未正合……大运未土合绊年支午火，丁火泄时支乙木
        //   不吉，此年离婚。实际此人07 年因倒炸药被官方拘留罚款20 万元，当年又离婚」
        val e4 = chartOf(s("丙"), b("午"), s("庚"), b("寅"), s("癸"), b("亥"), s("乙"), b("卯"), fromYear = 1966, toYear = 1966)
        val y94 = YunBoCalculator.analyze(e4, DaYunCalculator.compute(e4, Gender.MALE), Gender.MALE)
        assertEquals("1966-03-05T05:00", e4.birthDateTime.toString())
        assertEquals(listOf("辛卯运", "壬辰运", "癸巳运", "甲午运", "乙未运"), y94.yuns.take(5).map { it.yunName })
        assertEquals("从弱格·从食伤（从儿）", y94.geJu) // 「癸水日元从弱」
        val yiWei = y94.yuns.single { it.yunName.startsWith("乙未") }
        assertEquals("2006-2015", yiWei.yearRange) // 丁亥年（2007）在其中
        assertTrue("${yiWei.yunZhiNotes}", yiWei.yunZhiNotes.any { it.startsWith("运支未与命局日支亥、时支卯成三合木局") }) // 「未土合绊局中亥水、卯木」
        assertTrue("${yiWei.yunZhiNotes}", yiWei.yunZhiNotes.any { it.startsWith("运支未合命局时支卯（卯未合绊") })
        assertTrue("${yiWei.yunZhiNotes}", yiWei.yunZhiNotes.any { it.startsWith("运支未合命局年支午（午未合绊") }) // 「大运未土合绊年支午火」
        assertTrue("${yiWei.liuNianZhiNotes}", yiWei.liuNianZhiNotes.any { it.startsWith("2007丁亥：流年支亥与运支未、命局时支卯成三合木局") }) // 「丁亥流年，亥卯未正合」
        assertTrue("${yiWei.liuNianGanNotes}", yiWei.liuNianGanNotes.contains("2007丁亥：流年干丁泄时干乙（时干乙生流年干丁）·力大（同性相生力大）")) // 「丁火泄时支乙木」——时干乙
        assertEquals(listOf("2007丁亥：命局之干支来到流年上——流年干丁不在命局、支亥即命局日支亥"), yiWei.liuNianLaiYunNotes.filter { it.startsWith("2007丁亥：") })
        // 第十章三节十例1 某书中命例 壬寅 乙巳 戊辰 丙戌——讲义四柱自相矛盾：戊日之戌时为壬戌（丙戌时属乙日、庚日），真实历法排不出；
        //   以直接构造四柱、生辰取 1962-05-26（巳月之内，使戊申运涵盖师断之 1986～1994 年）锚定，起运之数存疑。师断：「戊土日元生于巳月旺，
        //   年支寅木生巳火，戊土日元偏旺。坐下辰土耗身，月干乙木在年支有根又有年干壬水相生可克戊土为用。戊申大运。申金绊巳火，戊土克壬水，
        //   偏财在天干地支皆受制为克父运。……86 年丙寅，丙火冲壬水……父亡。……87 年丁卯，寅卯辰三会东方木……丧母。……88 年戊辰，
        //   申金直接泄辰土不吉……90 年庚午，庚金泄戊土大吉……93 年癸酉，财合日元吉，发财。94 年甲戌，戌土冲辰土不吉」
        val e10 = BaziResult(
            Pillar(s("壬"), b("寅")), Pillar(s("乙"), b("巳")), Pillar(s("戊"), b("辰")), Pillar(s("丙"), b("戌")),
            LocalDateTime.of(1962, 5, 26, 20, 0),
        )
        val y10 = YunBoCalculator.analyze(e10, DaYunCalculator.compute(e10, Gender.MALE), Gender.MALE)
        assertEquals(listOf("丙午运", "丁未运", "戊申运", "己酉运", "庚戌运"), y10.yuns.take(5).map { it.yunName })
        assertEquals("身旺格（扶抑）", y10.geJu) // 「戊土日元偏旺」
        val ws10 = y10.yuns.single { it.yunName.startsWith("戊申") }
        assertEquals("1985-1994", ws10.yearRange) // 涵盖 1986～1994
        assertTrue("${ws10.yunGanNotes}", ws10.yunGanNotes.contains("运干戊克年干壬·力大（同性相克力大）")) // 「戊土克壬水」
        assertTrue("${ws10.yunZhiNotes}", ws10.yunZhiNotes.any { it.startsWith("运支申合命局月支巳（巳申合绊") }) // 「申金绊巳火」
        assertTrue("${ws10.yunZhiNotes}", ws10.yunZhiNotes.any { it.startsWith("运支申冲命局年支寅（寅申相冲）") }) // 「申金冲寅木」
        assertTrue("${ws10.yunZhiShengKeNotes}", ws10.yunZhiShengKeNotes.contains("运支申泄命局日支辰（命局日支辰生申）")) // 「又泄辰土」
        assertTrue("${ws10.liuNianNotes}", ws10.liuNianNotes.any { it.startsWith("1986丙寅：流年干丙冲命局年干壬：丙壬相冲") }) // 「丙火冲壬水」
        assertTrue("${ws10.liuNianZhiNotes}", ws10.liuNianZhiNotes.any { it.startsWith("1987丁卯：流年支卯与命局年支寅、日支辰成三会东方木局") }) // 「寅卯辰三会」
        assertTrue("${ws10.liuNianDuiYunNotes}", ws10.liuNianDuiYunNotes.contains("1988戊辰：流年支辰生运支申·土生金")) // 「申金直接泄辰土」
        assertTrue("${ws10.liuNianGanNotes}", ws10.liuNianGanNotes.contains("1990庚午：流年干庚泄日干戊（日干戊生流年干庚）·力大（同性相生力大）")) // 「庚金泄戊土」
        assertTrue("${ws10.liuNianNotes}", ws10.liuNianNotes.any { it.startsWith("1993癸酉：流年干癸合命局日干戊（戊癸合化火）") }) // 「财合日元」
        assertTrue("${ws10.liuNianZhiNotes}", ws10.liuNianZhiNotes.any { it.startsWith("1994甲戌：流年支戌冲命局日支辰（辰戌相冲）") }) // 「戌土冲辰土」
        run {
            val old = YongShenCalculator.analyze(e10)
            val strength = StrengthEngine.analyze(e10)
            val teShu = TeShuGeJuCalculator.analyze(e10)
            val jb = JinBiaoCalculator.analyze(e10, null, Gender.MALE)
            println("[云博第十章三节十例一] ${e10.fullBazi}｜云博：${y10.wangShuai}｜${y10.geJu}｜戊申运 ${ws10.yearRange}")
            println(
                "[云博第十章三节十例一·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十章三节十例2 易友之子 辛酉 庚子 甲子 甲子（1981；起运之年「83.4 93.4 03.4 13.4 23.4」）：大运「己亥 戊戌 丁酉 丙申 乙未」；
        //   「甲木生于子月旺无疑，月干庚金在年支有根可克身为有，为身旺不从。取局中庚、辛、酉为用。身旺官克身为用被子印化不吉有官灾。
        //   丁酉大运，乙酉年，乙木合绊庚金入狱」
        val zi = chartOf(s("辛"), b("酉"), s("庚"), b("子"), s("甲"), b("子"), s("甲"), b("子"), fromYear = 1981, toYear = 1982)
        val y102 = YunBoCalculator.analyze(zi, DaYunCalculator.compute(zi, Gender.MALE), Gender.MALE)
        assertEquals("1981-12-12T00:00", zi.birthDateTime.toString())
        assertEquals(listOf("己亥运", "戊戌运", "丁酉运", "丙申运", "乙未运"), y102.yuns.take(5).map { it.yunName })
        assertEquals("身旺格（扶抑）", y102.geJu) // 「为身旺不从」
        val dingYou = y102.yuns.single { it.yunName.startsWith("丁酉") }
        assertEquals("2003-2012", dingYou.yearRange) // 起运 03.4；乙酉年（2005）在其中
        assertTrue("${dingYou.liuNianNotes}", dingYou.liuNianNotes.any { it.startsWith("2005乙酉：流年干乙合命局月干庚（乙庚合化金）") }) // 「乙木合绊庚金」
        // 第十章三节十例3 盲派命理专版中的命例 坤 乙巳 乙酉 庚寅 甲申（1965）：大运「丙戌 丁亥 戊子 己丑 庚寅」；「此命身旺格，局中的用神甲、寅
        //   均受伤无力，幸好年支巳火逢乙木生克制月令酉金有力，但巳在局中也受伤。巳火为此命局中的第一用神，伤之大凶。己丑大运，丑三合巳酉。
        //   遇流年庚辰，庚合去乙木巳火无生，此年命主车祸身亡」
        val mp = chartOf(s("乙"), b("巳"), s("乙"), b("酉"), s("庚"), b("寅"), s("甲"), b("申"), fromYear = 1965, toYear = 1965)
        val y103 = YunBoCalculator.analyze(mp, DaYunCalculator.compute(mp, Gender.FEMALE), Gender.FEMALE)
        assertEquals("1965-10-03T15:00", mp.birthDateTime.toString())
        assertEquals(listOf("丙戌运", "丁亥运", "戊子运", "己丑运", "庚寅运"), y103.yuns.take(5).map { it.yunName })
        assertEquals("身旺格（扶抑）", y103.geJu) // 「此命身旺格」
        val jiChou = y103.yuns.single { it.yunName.startsWith("己丑") }
        assertEquals("1997-2006", jiChou.yearRange) // 庚辰年（2000）在其中
        assertTrue("${jiChou.yunZhiNotes}", jiChou.yunZhiNotes.any { it.startsWith("运支丑与命局年支巳、月支酉成三合金局") }) // 「丑三合巳酉」
        assertTrue("${jiChou.liuNianNotes}", jiChou.liuNianNotes.any { it.startsWith("2000庚辰：流年干庚合命局年干乙、月干乙（乙庚合化金）") }) // 「庚合去乙木」
        // 第十章四节·五例1 坤——同盘重出（此为其节文——「中心规律与固定规律」之例；核对数不另计）：「庚金日元生于酉月旺，年支巳火得年干乙木相生
        //   可克月令酉金。庚金日元虽旺不从。局中甲寅二木均弱而受制力量有限，年支巳火克酉金为局中的关键组合。其中年干乙木生巳火为大吉组合。
        //   但乙木巳火在局中均弱。此命不吉。断此命时以乙木巳火为中心，一但乙木巳火被伤必出大凶。己丑大运，丑土合绊巳火，巳火受伤严重，
        //   但乙木无伤可生巳火。巳火应有力量担扶命局。庚辰流年，庚金合绊乙木冲甲木大凶。命主当年出车祸身亡」——前例未补之条：年支巳得生
        //   （干生支则支得生——四节·四例2）、流年干庚冲时干甲
        assertEquals("身旺", y103.wangShuai) // 「庚金日元生于酉月旺……虽旺不从」
        assertEquals(1, y103.zhiLiDu.first { it.label == "年支巳" }.zeng) // 「年支巳火得年干乙木相生」
        assertTrue("${y103.zhiLiDu}", y103.zhiLiDu.first { it.label == "年支巳" }.events.contains("年干乙木生年支巳火（同柱干生支） → 得生"))
        assertEquals("年干乙坐年支巳——乙木生巳火，乙木被坐下巳火化泄", y103.huaNotes[0]) // 「年干乙木生巳火为大吉组合」
        assertEquals(3, y103.zhiLiDu.first { it.label == "日支寅" }.zhi) // 「局中甲寅二木均弱而受制力量有限」
        assertTrue("${jiChou.yunZhiNotes}", jiChou.yunZhiNotes.contains("运支丑合命局月支酉（酉丑合绊·墓地半合·合化金）——酉增力、丑减力；然月支酉在原局已受制（很弱），亦减力（土多金埋）"))
        assertTrue("${jiChou.liuNianNotes}", jiChou.liuNianNotes.contains("2000庚辰：流年干庚冲命局时干甲：甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（甲之木力弱，减力大）")) // 「冲甲木」
        // 「以乙木巳火为中心」「一但乙木巳火被伤必出大凶」——中心规律、固定规律之通则未授，引擎不判
        // 第十章三节十例4 盲派命理专版中的命例 乾 己卯 癸酉 甲寅 戊辰（1939；己卯年取 1939——戊辰年 1988 在戊辰大运中）：
        //   「此命身弱格，局中癸水化酉金为用。戊辰大运，戊辰流年。戊土合绊癸水癸水受伤，辰土三合寅卯有力大凶。此年被车撞成重伤。」
        val mp4 = chartOf(s("己"), b("卯"), s("癸"), b("酉"), s("甲"), b("寅"), s("戊"), b("辰"), fromYear = 1939, toYear = 1939)
        val y104 = YunBoCalculator.analyze(mp4, DaYunCalculator.compute(mp4, Gender.MALE), Gender.MALE)
        assertEquals("1939-09-14T07:00", mp4.birthDateTime.toString())
        assertEquals(listOf("壬申运", "辛未运", "庚午运", "己巳运", "戊辰运"), y104.yuns.take(5).map { it.yunName })
        assertEquals("身弱格（扶抑）", y104.geJu) // 「此命身弱格」
        val wuChen4 = y104.yuns.single { it.yunName.startsWith("戊辰") }
        assertEquals("1981-1990", wuChen4.yearRange) // 戊辰年（1988）在其中
        assertTrue(wuChen4.heNote, wuChen4.heNote.startsWith("运干戊合命局月干癸（戊癸合化火）")) // 「戊土合绊癸水」
        assertTrue("${wuChen4.yunZhiNotes}", wuChen4.yunZhiNotes.any { it.startsWith("运支辰与命局年支卯、日支寅成三会东方木局") }) // 「辰土三合寅卯」——寅卯辰为三会
        assertTrue("${wuChen4.laiYunNote}", wuChen4.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干戊即命局时干戊、支辰即命局时支辰")) // 戊辰运即时柱
        assertTrue("${wuChen4.liuNianNotes}", wuChen4.liuNianNotes.any { it.startsWith("1988戊辰：流年干戊合命局月干癸（戊癸合化火）") })
        assertEquals(listOf("1988戊辰：命局之干支来到流年上——流年干戊即命局时干戊、支辰即命局时支辰"), wuChen4.liuNianLaiYunNotes.filter { it.startsWith("1988戊辰：") })
        // 第十章四节·五例2 乾——同盘重出（此为其节文——「中心规律与固定规律」之例；核对数不另计）：「甲木生于酉月弱，坐下寅木一次受伤可帮日元。月干癸水
        //   酉月旺可生甲木。甲木日元弱取印比为用。分析：本局中月令酉金克日支寅木为本局之大忌，但酉金被年支卯木冲月干癸水泄为有制。年干己土克月干
        //   癸水不吉。己土又被坐下卯木克制。……围绕酉克寅为中心来断。戊辰大运，戊土合绊癸水，癸水受伤不泄坐下酉金。辰土合绊寅卯木，进一步使寅木
        //   变弱。戊辰流年增加了这种作用。……其中甲木泄癸水自己开车出车祸。此伤必在头部与四肢」——前例未补之条：酉克寅、卯冲酉、酉生癸、己克癸、卯克己、甲泄癸
        assertEquals("身弱", y104.wangShuai) // 「甲木生于酉月弱」
        assertEquals("月支酉金克日支寅木·力小（异性相克力小）", y104.zhiYong.first { it.pair == "月支酉—日支寅" }.text) // 「月令酉金克日支寅木为本局之大忌」
        assertEquals(1, y104.zhiLiDu.first { it.label == "日支寅" }.zhi) // 「坐下寅木一次受伤可帮日元」
        assertTrue("${y104.zhiYong}", y104.zhiYong.any { it.pair == "年支卯—月支酉" && it.text.startsWith("卯酉相冲") }) // 「酉金被年支卯木冲」
        assertEquals("月支酉生月干癸——酉金生癸水，月支酉金被月干癸水化泄", y104.huaNotes[0]) // 「（月干）癸水泄（酉金）」「癸水受伤不泄坐下酉金」
        assertEquals(listOf("己克癸·力大（同性相克力大）"), y104.ganGuanXi[0].actions) // 「年干己土克月干癸水不吉」
        assertEquals(listOf("年支卯木克年干己土·力大（同性）——地支作用天干，年干己减力"), y104.tongZhuNotes) // 「己土又被坐下卯木克制」
        assertEquals("月干癸生日干甲——癸水生甲木，月干癸水被日干甲木化泄", y104.ganHuaNotes[0]) // 「甲木泄癸水自己开车出车祸」
        assertTrue("${wuChen4.yunGanNotes}", wuChen4.yunGanNotes.contains("运干戊克月干癸·力小（异性相克力小）"))
        assertTrue("${wuChen4.liuNianZhiNotes}", wuChen4.liuNianZhiNotes.contains("1988戊辰：流年支辰与命局年支卯、日支寅成三会东方木局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论")) // 「辰土合绊寅卯木」
        // 「围绕酉克寅为中心来断」——固定规律：酉克寅有制（卯冲、癸泄）；戊合绊癸、辰会寅卯则规律破——应伤灾；「寅木代表四肢和头部」——取象；引擎不判
        // 第十章三节十例5 盲派命理专版中的命例 乾 辛卯 庚子 辛亥 辛卯（辛卯年取 1951——乙亥年 1995 在丙申大运中）：大运「己亥 戊戌 丁酉
        //   丙申 乙未」；「此命身弱格，局中庚、辛在局中均受伤但也为用神。丙申大运，丙火合住辛金，遇乙亥流年，乙木合住庚金，用神伤尽
        //   命主车祸身亡。……亥水逢申金生泄身大凶」——格局与师断不合（师身弱格；引擎从弱格），运岁之条皆合
        val mp5 = chartOf(s("辛"), b("卯"), s("庚"), b("子"), s("辛"), b("亥"), s("辛"), b("卯"), fromYear = 1951, toYear = 1952)
        val y105 = YunBoCalculator.analyze(mp5, DaYunCalculator.compute(mp5, Gender.MALE), Gender.MALE)
        assertEquals("1952-01-06T05:00", mp5.birthDateTime.toString())
        assertEquals(listOf("己亥运", "戊戌运", "丁酉运", "丙申运", "乙未运"), y105.yuns.take(5).map { it.yunName })
        val bingShen5 = y105.yuns.single { it.yunName.startsWith("丙申") }
        assertEquals("1991-2000", bingShen5.yearRange) // 乙亥年（1995）在其中
        assertTrue(bingShen5.heNote, bingShen5.heNote.startsWith("运干丙合命局年干辛、日干辛、时干辛（丙辛合化水）")) // 「丙火合住辛金」
        assertTrue("${bingShen5.yunZhiShengKeNotes}", bingShen5.yunZhiShengKeNotes.contains("运支申生命局日支亥·金生水")) // 「亥水逢申金生」
        assertTrue("${bingShen5.liuNianNotes}", bingShen5.liuNianNotes.any { it.startsWith("1995乙亥：流年干乙合命局月干庚（乙庚合化金）") }) // 「乙木合住庚金」
        assertTrue("${bingShen5.liuNianDuiYunNotes}", bingShen5.liuNianDuiYunNotes.contains("1995乙亥：流年支亥泄运支申（运支申生流年支亥）")) // 「泄身」
        // 第十章第三节·六亲作用论 例1 绥凌李某 丙午 戊戌 己未 丙寅（1966）：大运「己亥 庚子 辛丑 壬寅 癸卯」；「时支寅木生于戌月弱又被丙火
        //   通关生身，己土日元从强。……辛丑大运中，辛金食神合绊丙火不吉，食神为儿子，此运为克子运……壬寅大运中……此运虽为实忌神运但此运官运顺畅」
        val liSui = chartOf(s("丙"), b("午"), s("戊"), b("戌"), s("己"), b("未"), s("丙"), b("寅"), fromYear = 1966, toYear = 1966)
        val ylSui = YunBoCalculator.analyze(liSui, DaYunCalculator.compute(liSui, Gender.MALE), Gender.MALE)
        assertEquals("1966-10-27T03:00", liSui.birthDateTime.toString())
        assertEquals(listOf("己亥运", "庚子运", "辛丑运", "壬寅运", "癸卯运"), ylSui.yuns.take(5).map { it.yunName })
        assertEquals("从强格·从比", ylSui.geJu) // 「己土日元从强」
        val xinChou = ylSui.yuns.single { it.yunName.startsWith("辛丑") }
        assertTrue(xinChou.heNote, xinChou.heNote.startsWith("运干辛合命局年干丙、时干丙（丙辛合化水）")) // 「辛金食神合绊丙火」
        val renYin = ylSui.yuns.single { it.yunName.startsWith("壬寅") }
        assertTrue(renYin.chongNote, renYin.chongNote.startsWith("运干壬冲命局年干丙、时干丙：丙壬相冲")) // 「实忌神运」
        assertTrue("${renYin.laiYunNote}", renYin.laiYunNote.contains("支寅即命局时支寅")) // 命局之干支来到大运上
        // 第三节·六亲作用论 例3 绥凌荣某 癸卯 庚申 庚寅 庚辰（1963；讲义未标乾坤——大运辛酉、壬戌、癸亥、甲子、乙丑为顺排，癸年顺排
        //   为坤造；壬戌运庚午年（1990）、癸亥运壬申年（1992）与己卯年（1999）各在其运）：「年干癸水生于申月旺泄庚金有力，日支寅木虽二次
        //   受伤，庚金日元身旺却不从旺。……壬戌大运，庚午年。寅午戌三合绊不吉，寅木用神被制不吉。……癸亥大运，壬申年，亥水泄申金大吉，
        //   癸水用神到位，此年结婚生女。癸亥大运，己卯年，己土克癸水不吉，寅卯辰三合绊不吉，此年离婚」——格局与师断不合，运岁之条皆合
        val rong = chartOf(s("癸"), b("卯"), s("庚"), b("申"), s("庚"), b("寅"), s("庚"), b("辰"), fromYear = 1963, toYear = 1963)
        val yr = YunBoCalculator.analyze(rong, DaYunCalculator.compute(rong, Gender.FEMALE), Gender.FEMALE)
        assertEquals("1963-08-15T07:00", rong.birthDateTime.toString())
        assertEquals(listOf("辛酉运", "壬戌运", "癸亥运", "甲子运", "乙丑运"), yr.yuns.take(5).map { it.yunName })
        val renXu = yr.yuns.single { it.yunName.startsWith("壬戌") }
        assertTrue("${renXu.liuNianZhiNotes}", renXu.liuNianZhiNotes.any { it.startsWith("1990庚午：流年支午与运支戌、命局日支寅成三合火局") }) // 「寅午戌三合绊」
        val guiHai = yr.yuns.single { it.yunName.startsWith("癸亥") }
        assertTrue("${guiHai.laiYunNote}", guiHai.laiYunNote.contains("运干癸即命局年干癸")) // 「癸水用神到位」
        assertTrue("${guiHai.yunZhiShengKeNotes}", guiHai.yunZhiShengKeNotes.contains("运支亥泄命局月支申（命局月支申生亥）")) // 「亥水泄申金大吉」
        assertTrue("${guiHai.liuNianZhiNotes}", guiHai.liuNianZhiNotes.any { it.startsWith("1999己卯：流年支卯与命局日支寅、时支辰成三会东方木局") }) // 「寅卯辰三合绊」——寅卯辰为三会
        assertTrue("${guiHai.liuNianGanNotes}", guiHai.liuNianGanNotes.contains("1999己卯：流年干己克年干癸·力大（同性相克力大）")) // 「己土克癸水」
        // 第三节·六亲作用论 例4 一书中命例 丙申 庚子 辛酉 戊戌（1956）：大运「辛丑 壬寅 癸卯 甲辰 乙巳」；「月令子水空，以年支申金为令。
        //   辛金生于申年虽旺。但年干丙火克制申金、庚金。时支戌土制坐下酉金。时干戊土坐下有强根戌土生身，辛金日元弱而不从。……乙巳大运，
        //   辛巳年，乙木冲辛金合庚金，巳火官星合绊申金、酉金大凶」——引擎所排乙巳运自 2002 年起（起运之年取整），辛巳年（2001）列于甲辰运；
        //   师断之「乙巳运」当自 2001 年中起（辛巳年庚子月在其内），运年之界存疑；流年作用之条皆有其条
        val shu = chartOf(s("丙"), b("申"), s("庚"), b("子"), s("辛"), b("酉"), s("戊"), b("戌"), fromYear = 1956, toYear = 1956)
        val ys4 = YunBoCalculator.analyze(shu, DaYunCalculator.compute(shu, Gender.MALE), Gender.MALE)
        assertEquals("1956-12-20T19:00", shu.birthDateTime.toString())
        assertEquals(listOf("辛丑运", "壬寅运", "癸卯运", "甲辰运", "乙巳运"), ys4.yuns.take(5).map { it.yunName })
        assertEquals("身弱格（扶抑）", ys4.geJu) // 「辛金日元弱而不从」（讲义标从强格，与文不合——从其文）
        val yiSi4 = ys4.yuns.single { it.yunName.startsWith("乙巳") }
        assertTrue(yiSi4.heNote, yiSi4.heNote.startsWith("运干乙合命局月干庚（乙庚合化金）")) // 「乙木……合庚金」——乙为运干
        assertTrue(yiSi4.chongNote, yiSi4.chongNote.startsWith("运干乙冲命局日干辛：乙辛相冲")) // 「乙木冲辛金」
        assertTrue("${yiSi4.yunZhiNotes}", yiSi4.yunZhiNotes.any { it.startsWith("运支巳合命局年支申（巳申合绊") }) // 「巳火官星合绊申金」——巳为运支
        assertTrue("${yiSi4.yunZhiNotes}", yiSi4.yunZhiNotes.any { it.startsWith("运支巳合命局日支酉（巳酉合绊") }) // 「……酉金」
        val lnHe = ys4.yuns.flatMap { it.liuNianNotes }.filter { it.startsWith("2001辛巳：") }
        assertTrue("$lnHe", lnHe.any { it.startsWith("2001辛巳：流年干辛合命局年干丙（丙辛合化水）") }) // 辛巳年流年干辛合年干丙
        // 第三节·六亲作用论 例5 长山彤某 壬子 丙午 癸巳 庚申（1972）：大运「丁未 戊申 己酉 庚戌 辛亥」；「月令午火空亡，癸水日元生于子年旺，
        //   月干丙火及时支巳火均弱又被制无力耗身，癸水日元从强。……己酉大运，丙子年，子水用神逢生冲午火正财有力，己土化泄丙火正财
        //   大吉，此年结婚。己酉大运，丁丑年。丑土合绊年支子水大凶，丁合壬。财星无制，此年离婚」
        val tong = chartOf(s("壬"), b("子"), s("丙"), b("午"), s("癸"), b("巳"), s("庚"), b("申"), fromYear = 1972, toYear = 1972)
        val yt5 = YunBoCalculator.analyze(tong, DaYunCalculator.compute(tong, Gender.MALE), Gender.MALE)
        assertEquals("1972-07-01T15:00", tong.birthDateTime.toString())
        assertEquals(listOf("丁未运", "戊申运", "己酉运", "庚戌运", "辛亥运"), yt5.yuns.take(5).map { it.yunName })
        assertEquals("从强格·从比", yt5.geJu) // 「癸水日元从强」
        val jiYou = yt5.yuns.single { it.yunName.startsWith("己酉") }
        assertEquals("1994-2003", jiYou.yearRange) // 丙子年（1996）、丁丑年（1997）在其中
        assertTrue("${jiYou.yunGanNotes}", jiYou.yunGanNotes.contains("运干己泄月干丙（月干丙生运干己）·力小（异性相生力小）")) // 「己土化泄丙火正财」
        val lnZhi5 = jiYou.liuNianZhiNotes
        assertTrue("$lnZhi5", lnZhi5.any { it.startsWith("1996丙子：流年支子冲命局月支午（子午相冲）") }) // 「冲午火正财」
        assertTrue("$lnZhi5", lnZhi5.any { it.startsWith("1997丁丑：流年支丑合命局年支子（子丑合绊") }) // 「丑土合绊年支子水」
        assertTrue("${jiYou.liuNianDuiYunNotes}", jiYou.liuNianDuiYunNotes.contains("1996丙子：流年支子泄运支酉（运支酉生流年支子）")) // 「子水用神逢生」
        assertTrue("${jiYou.liuNianNotes}", jiYou.liuNianNotes.any { it.startsWith("1997丁丑：流年干丁合命局年干壬（丁壬合化木）") }) // 「丁合壬」
        // 第三节·六亲作用论 例9 海伦市某女 甲寅 丙寅 甲午 乙丑（1974；第十章二节·二例2 同盘重出）：大运「乙丑 甲子 癸亥 壬戌 辛酉」；
        //   「甲木日元生于寅月很旺，时支丑土生于寅月很弱。甲木日元旺极必从旺。丙火、午火生于寅月也很旺，属从强用伤食。此命局中时支
        //   丑土克日支午火为命局组合的大忌，丑土财星为忌，局中无官泄财官上必不吉，婚姻不顺。甲子大运，庚午流年，庚金官星直接克日元
        //   甲木不吉。官星为忌，此年在上学路上被人强奸」
        val hai = chartOf(s("甲"), b("寅"), s("丙"), b("寅"), s("甲"), b("午"), s("乙"), b("丑"), fromYear = 1974, toYear = 1974)
        val yh = YunBoCalculator.analyze(hai, DaYunCalculator.compute(hai, Gender.FEMALE), Gender.FEMALE)
        assertEquals("1974-02-22T01:00", hai.birthDateTime.toString())
        assertEquals(listOf("乙丑运", "甲子运", "癸亥运", "壬戌运", "辛酉运"), yh.yuns.take(5).map { it.yunName })
        assertEquals("身旺", yh.wangShuai) // 「甲木日元生于寅月很旺」
        assertEquals("从强格·从比", yh.geJu) // 「甲木日元旺极必从旺」
        assertTrue("${yh.geJuNotes}", yh.geJuNotes.first().contains("食伤月干丙、日支午泄身为用——从强用伤食")) // 「属从强用伤食」
        // 「时支丑土克日支午火」——第六章·1「辰丑土在局中起克火作用」之谓（同盘二节二例二作「晦日支午火」；第六章·5「泄火」）
        assertTrue("${yh.zhiYong}", yh.zhiYong.any { it.pair == "日支午—时支丑" && it.text.startsWith("时支丑泄日支午——辰丑土之中藏水，不克水、泄火（晦火）") })
        // 六亲作用论四、五「此干支出不出现在命局中」「对局中没有的干支不但看对命局的生克作用，也同样分析泄耗作用」——「局中无官泄财」：
        //   只列所缺之克、泄、生（孰需孰忌、应吉应凶不判）
        assertEquals(
            listOf(
                "局中无官杀（金）：无金克木（比劫：年干甲、年支寅、月支寅、时干乙）；无金泄土（财：时支丑）；无金生水（印枭亦不在局中）",
                "局中无印枭（水）：无水克火（食伤：月干丙、日支午）；无水泄金（官杀亦不在局中）；无水生木（比劫：年干甲、年支寅、月支寅、时干乙）",
            ),
            yh.queShiNotes.drop(1),
        )
        assertTrue("${yh.queShiNotes.first()}", yh.queShiNotes.first().startsWith("局中所无之十神（第十章三节·六亲作用论四、五："))
        val jiaZi = yh.yuns.single { it.yunName.startsWith("甲子") }
        assertEquals("1989-1998", jiaZi.yearRange) // 庚午年（1990）在其中
        assertTrue("${jiaZi.yunZhiNotes}", jiaZi.yunZhiNotes.any { it.startsWith("运支子冲命局日支午（子午相冲）") })
        assertTrue("${jiaZi.yunZhiNotes}", jiaZi.yunZhiNotes.any { it.startsWith("运支子合命局时支丑（子丑合绊") })
        // 甲子运庚午年：「庚金官星直接克日元甲木不吉」（二节二例二「庚金偏官克甲木日元……官星为忌力大」）——甲庚四冲之对，
        //   冲（另列）之外运岁之干克命局之干者并列其克（四冲之对皆同性，克力大）
        assertTrue("${jiaZi.liuNianNotes}", jiaZi.liuNianNotes.contains("1990庚午：流年干庚冲命局年干甲、日干甲：甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（庚之金力弱，减力大）"))
        assertEquals(
            listOf(
                "1990庚午：流年干庚克年干甲·力大（同性相克力大）",
                "1990庚午：流年干庚克日干甲·力大（同性相克力大）", // 「庚金官星直接克日元甲木」
                "1990庚午：流年干庚克时干乙·力小（异性相克力小）",
            ),
            jiaZi.liuNianGanNotes.filter { it.startsWith("1990庚午：") },
        )
        // 二节二例二同盘所举之馀年（引擎皆有其条，吉凶不下）：辛未年「辛金官星克甲木，此年辍学」；乙亥年「亥子丑三会绊大吉，丑土被制
        //   大吉此年结婚」；丁丑年「丁火泄时支乙木，乙木受伤丑土无制离婚」（乙为时干）
        assertTrue("${jiaZi.liuNianGanNotes}", jiaZi.liuNianGanNotes.contains("1991辛未：流年干辛克日干甲·力小（异性相克力小）"))
        assertTrue("${jiaZi.liuNianZhiNotes}", jiaZi.liuNianZhiNotes.any { it.startsWith("1995乙亥：流年支亥与运支子、命局时支丑成三会北方水局") })
        assertTrue("${jiaZi.liuNianGanNotes}", jiaZi.liuNianGanNotes.contains("1997丁丑：流年干丁泄时干乙（时干乙生流年干丁）·力大（同性相生力大）"))
        // 「局中所无」之馀例：例1「局中无财不克丙火印星大吉」「局中无食伤泄身子女吉，但食伤不制寅木子女凶」；例8「局中无财不吉，
        //   财不泄戊己土伤食不吉」；例三（壬午 乙巳 癸未 壬戌）所泄之土皆未戌——未戌土不生金，注之
        val li1 = chartOf(s("丙"), b("午"), s("戊"), b("戌"), s("己"), b("未"), s("丙"), b("寅"), fromYear = 1966, toYear = 1966)
        assertEquals(
            listOf(
                "局中无食伤（金）：无金克木（官杀：时支寅）；无金泄土（比劫：月干戊、月支戌、日支未）；无金生水（财亦不在局中）",
                "局中无财（水）：无水克火（印枭：年干丙、年支午、时干丙）；无水泄金（食伤亦不在局中）；无水生木（官杀：时支寅）",
            ),
            YunBoCalculator.analyze(li1, null, null).queShiNotes.drop(1),
        )
        val m8 = chartOf(s("己"), b("卯"), s("甲"), b("戌"), s("丙"), b("戌"), s("戊"), b("子"), fromYear = 1900, toYear = 2050)
        assertEquals(
            listOf(
                "局中无比劫（火）：无火克金（财亦不在局中）；无火泄木（印枭：年支卯、月干甲）；无火生土（食伤：年干己、月支戌、日支戌、时干戊）",
                "局中无财（金）：无金克木（印枭：年支卯、月干甲）；无金泄土（食伤：年干己、月支戌、日支戌、时干戊）；无金生水（官杀：时支子）",
            ),
            YunBoCalculator.analyze(m8, null, null).queShiNotes.drop(1),
        )
        val li3 = chartOf(s("壬"), b("午"), s("乙"), b("巳"), s("癸"), b("未"), s("壬"), b("戌"), fromYear = 1942, toYear = 1942)
        assertEquals(
            listOf("局中无印枭（金）：无金克木（食伤：月干乙）；无金泄土（官杀：日支未、时支戌——未戌土不生金）；无金生水（比劫：年干壬、时干壬）"),
            YunBoCalculator.analyze(li3, null, null).queShiNotes.drop(1),
        )
        // ── 第十章四节·一（一）空亡填实法则 例1 绥凌牟某 丁亥 庚戌 壬申 甲戌——讲义四柱自相矛盾：壬日之戌时为庚戌（甲戌时属甲日、己日），
        //   真实历法排不出；以直接构造四柱锚定，占位生辰取 1947 年戌月内之壬申日 1947-10-20 戌时（丁亥年、逆排、起运约四年——
        //   乙巳运 1991–2000 含丁丑年 1997，甲辰运 2001–2010 含壬午年 2002，与师断合；起运之数存疑）。大运「己酉 戊申 丁未 丙午 乙巳」
        //   （师断又及甲辰）：「月令戌土及时支戌土空亡。壬水日元生于亥年旺，年干丁火财星生于亥年弱又被亥水克，壬水日元从强格。时干甲木
        //   生于亥年亦旺泄身有力，从强用伤食，甲木亦为用神。丁火虽弱但在此局中必有不吉之处。乙巳大运，巳火财星合绊申金冲年支亥水大凶，
        //   乙木合绊庚金不吉，此运财上应凶。丁丑流年，丁火财上逢生不吉。戌土为官为盗，此年被盗破财一万余元。甲辰大运，壬午年，
        //   午火财星合绊戌土，午火偏财启了坏作用，此年丧父」
        val mouBazi = BaziResult(
            Pillar(s("丁"), b("亥")), Pillar(s("庚"), b("戌")), Pillar(s("壬"), b("申")), Pillar(s("甲"), b("戌")),
            LocalDateTime.of(1947, 10, 20, 20, 0),
        )
        val yMou = YunBoCalculator.analyze(mouBazi, DaYunCalculator.compute(mouBazi, Gender.MALE), Gender.MALE)
        assertEquals(listOf("己酉运", "戊申运", "丁未运", "丙午运", "乙巳运", "甲辰运"), yMou.yuns.take(6).map { it.yunName })
        // 「月令戌土及时支戌土空亡」——年支亥虽在旬空，太岁不能空（1），师未以为空而以为令；月支（2、7）、时支（3）
        assertEquals("日柱壬申属甲子旬——旬空戌亥（局中月支戌、时支戌空亡）——月令戌空亡，以年支亥为令", yMou.xunKongNote)
        assertEquals(
            listOf(
                "年支亥虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）",
                "月支戌空亡——月令为地方官，可以没有：月支等于没有，日元的旺衰以年支亥来确定，分析时与其他一样，看成弱即可（2）；" +
                    "月令空亡，年支与日支也不直接发生作用（7）",
                "时支戌空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）",
                "空亡之支空则不作用于人（第九章五例1「巳火在出世时是空的，只是在出世的这个旬中空。出旬不空」、第十章二节例2 蒋介石" +
                    "「局中戌土空为吉，戌土填实时泄巳火印星不吉」）；逢流年刑、冲、合后则填实，应与正常的作用关系论（5）——" +
                    "即用神被制凶，反之则吉，忌神被制吉，反之则凶（吉凶不判）；大运支出现空亡不为空（4），" +
                    "唯与局中空亡之月支戌、时支戌相同者则大运支亦空（6）；空亡之支在命局断事时必需考虑（8）——断事之法未授",
            ),
            yMou.kongWangNotes,
        )
        assertEquals("身旺", yMou.wangShuai) // 「壬水日元生于亥年旺」
        assertEquals("从强格·从比", yMou.geJu) // 「壬水日元从强格」
        assertTrue(yMou.geJuNotes[0], yMou.geJuNotes[0].contains("生扶3字（年支亥、月干庚、日支申），财官皆无力——年干丁、月支戌、时支戌"))
        // 「时干甲木生于亥年亦旺泄身有力，从强用伤食」——引擎以时干甲坐戌无根不以力论（未注「从强用伤食」）：干之有力可否由得令而定，待师示
        assertTrue(yMou.geJuNotes[0], !yMou.geJuNotes[0].contains("从强用伤食"))
        // 空亡之月支戌、时支戌不作用于人：不克年支亥（亥不受制——以旺论）、不克日支申
        assertEquals(0, yMou.zhiLiDu.first { it.label == "年支亥" }.zhi)
        assertEquals(0, yMou.zhiLiDu.first { it.label == "日支申" }.zhi)
        assertEquals("月支戌土克年支亥水·力小（异性相克力小）——然月支戌空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）2），空则不作用于人，不计年支亥受克（减力）", yMou.zhiYong.first { it.pair == "月支戌—年支亥" }.text)
        assertEquals("时支戌土克日支申金·力大（同性相克力大）——未戌土之中藏火，克金——然时支戌空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）3），空则不作用于人，不计日支申受克（减力）", yMou.zhiYong.first { it.pair == "时支戌—日支申" }.text)
        // 「年干丁火财星生于亥年弱又被亥水克」；「丁火虽弱但在此局中必有不吉之处」——丁克月干庚（枭）；时干甲「泄身」
        assertTrue(yMou.tongZhuNotes.any { it.startsWith("年支亥水克年干丁火") })
        assertEquals(listOf("丁克庚·力小（异性相克力小）"), yMou.ganGuanXi[0].actions)
        assertEquals(listOf("壬生甲·力大（同性相生力大）"), yMou.ganGuanXi[2].actions)
        // 起运前之填实：1949 己丑——丑刑空亡之月支戌、时支戌
        assertEquals(
            listOf("1949己丑：流年支丑刑命局月支戌、命局时支戌（丑戌互刑）——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"),
            yMou.qiYunQianTianShi,
        )
        // 乙巳大运（1991–2000）：「巳火财星合绊申金冲年支亥水大凶，乙木合绊庚金不吉」
        val mouYiSi = yMou.yuns.single { it.yunName.startsWith("乙巳") }
        assertEquals("1991-2000", mouYiSi.yearRange) // 丁丑年（1997）在其中
        assertTrue(mouYiSi.heNote, mouYiSi.heNote.startsWith("运干乙合命局月干庚（乙庚合化金）")) // 「乙木合绊庚金」
        assertEquals(
            listOf(
                "运支巳冲命局年支亥（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤", // 「冲年支亥水」
                "运支巳合命局日支申（巳申合绊·六合·合化水）——两方均减力", // 「巳火财星合绊申金」
            ),
            mouYiSi.yunZhiNotes,
        )
        // 丁丑流年：「戌土为官为盗，此年被盗破财」——流年支丑刑空亡之月支戌、时支戌：填实（法则 5）；「丁火财上逢生」——运干乙生流年干丁
        assertTrue("${mouYiSi.tianShiNotes}", mouYiSi.tianShiNotes.contains("1997丁丑：流年支丑刑命局月支戌、命局时支戌（丑戌互刑）——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"))
        assertEquals(6, mouYiSi.tianShiNotes.size) // 辛未（未戌）、癸酉（三会西方金局）、甲戌（流年支即空亡之支）、丁丑（丑戌互刑）、己卯（卯戌合）、庚辰（辰戌冲）
        assertTrue("${mouYiSi.liuNianZhiNotes}", mouYiSi.liuNianZhiNotes.contains("1997丁丑：流年支丑与命局月支戌（丑戌）互刑——两方均受伤"))
        assertTrue("${mouYiSi.liuNianDuiYunNotes}", mouYiSi.liuNianDuiYunNotes.contains("1997丁丑：流年干丁泄运干乙（运干乙生流年干丁）·力大（同性相生力大）"))
        // 甲辰大运（2001–2010）壬午年：「午火财星合绊戌土，午火偏财启了坏作用，此年丧父」——流年支午合空亡之月支戌、时支戌：填实
        val mouJiaChen = yMou.yuns.single { it.yunName.startsWith("甲辰") }
        assertEquals("2001-2010", mouJiaChen.yearRange) // 壬午年（2002）在其中
        assertTrue("${mouJiaChen.tianShiNotes}", mouJiaChen.tianShiNotes.contains("2002壬午：流年支午合命局月支戌、命局时支戌（午戌合绊（墓地半合））——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"))
        assertTrue("${mouJiaChen.liuNianZhiNotes}", mouJiaChen.liuNianZhiNotes.contains("2002壬午：流年支午合命局月支戌（午戌合绊·墓地半合·合化火）——戌增力、午减力"))
        // 旧例回验：蒋介石（丁亥 庚戌 己巳 庚午，月令戌空亡）——「1922 年壬戌。戌土填实可帮助日元吉，但是戌土泄巳火印星不吉」
        //   （流年支即空亡之支）、「1927 年丁卯。卯木合绊月令戌土，戌土填实泄巳火印星不吉」（合）；龚某（月令丑空亡）——
        //   「乙酉年，酉绊丑丑填实泄午火大凶」（酉丑墓地半合）
        val jiangBazi = chartOf(s("丁"), b("亥"), s("庚"), b("戌"), s("己"), b("巳"), s("庚"), b("午"), fromYear = 1887, toYear = 1887)
        val yJiang = YunBoCalculator.analyze(jiangBazi, DaYunCalculator.compute(jiangBazi, Gender.MALE), Gender.MALE)
        val jiangDingWei = yJiang.yuns.single { it.yunName.startsWith("丁未") }
        assertTrue("${jiangDingWei.tianShiNotes}", jiangDingWei.tianShiNotes.contains("1922壬戌：流年支戌即命局月支戌——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"))
        val jiangBingWu = yJiang.yuns.single { it.yunName.startsWith("丙午") }
        assertTrue("${jiangBingWu.tianShiNotes}", jiangBingWu.tianShiNotes.contains("1927丁卯：流年支卯合命局月支戌（卯戌合绊（六合））——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"))
        assertEquals("", jiangBingWu.yunKongNote) // 运支午不在旬空
        val gongWuWu = ygo.yuns.single { it.yunName.startsWith("戊午") }
        assertTrue("${gongWuWu.tianShiNotes}", gongWuWu.tianShiNotes.contains("2005乙酉：流年支酉合命局月支丑（酉丑合绊（墓地半合））——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"))
        // ── 第十章四节·一（一）空亡填实法则 例2 绥凌医院张某 丙午 丁酉 庚寅 甲申——「（午未空）（身旺用财官伤）」；大运「丙申 乙未 甲午 癸巳
        //   壬辰」逆排，丙（阳年）生女，坤造（讲义未标乾坤）：「年支午空不为空，月令酉金二次受伤虽然不旺，但是日支寅木二次受伤耗身无力，
        //   丁火官星生于酉月亦弱，综合分析庚金日元应是偏旺。年支午火虽空但在年支不为空，运支午火即是年支午火也不为空。甲午大运，午火为
        //   大运支即不为空。己卯年，己土合绊财星甲木，午火逢卯木生有力泄日支寅木财星，此年被外遇男友骗破财。午为外遇，寅木为财。
        //   甲午大运，庚辰年，辰土晦午火，应为破财之年」
        val zhangYY = chartOf(s("丙"), b("午"), s("丁"), b("酉"), s("庚"), b("寅"), s("甲"), b("申"), fromYear = 1966, toYear = 1966)
        val yZhangYY = YunBoCalculator.analyze(zhangYY, DaYunCalculator.compute(zhangYY, Gender.FEMALE), Gender.FEMALE)
        assertEquals("1966-09-28T15:00", zhangYY.birthDateTime.toString())
        assertEquals(listOf("丙申运", "乙未运", "甲午运", "癸巳运", "壬辰运"), yZhangYY.yuns.take(5).map { it.yunName })
        // 「（午未空）」「年支午空不为空」——空亡之注唯年支一行（局中月支、时支皆不在旬空；无空亡之月支时支，故无「空亡填实」之年）
        assertEquals("日柱庚寅属甲申旬——旬空午未", yZhangYY.xunKongNote)
        assertEquals(listOf("年支午虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"), yZhangYY.kongWangNotes)
        assertTrue("${yZhangYY.qiYunQianTianShi}", yZhangYY.qiYunQianTianShi.isEmpty())
        // 「年支午火虽空但在年支不为空」——年支午克月令酉照计；「月令酉金二次受伤」——年支午克之、月干丁克之（同柱干克支），之数恰合
        assertEquals("年支午火克月支酉金·力小（异性相克力小）", yZhangYY.zhiYong.first { it.pair == "年支午—月支酉" }.text)
        assertEquals(0, yZhangYY.zhiLiDu.first { it.label == "年支午" }.zhi)
        assertEquals(2, yZhangYY.zhiLiDu.first { it.label == "月支酉" }.zhi)
        assertEquals("月干丁火克月支酉金·力大（同性）——天干作用地支，月支酉减力", yZhangYY.tongZhuNotes[0])
        // 「日支寅木二次受伤耗身无力」——月支酉克之、时支申冲之；引擎并计日干庚金克同柱之日支寅（受制三次）：之数不合，而「无力」之结论同
        assertEquals(3, yZhangYY.zhiLiDu.first { it.label == "日支寅" }.zhi)
        assertEquals("日干庚金克日支寅木·力大（同性）——天干作用地支，日支寅减力", yZhangYY.tongZhuNotes[1])
        assertEquals(1, yZhangYY.zhiLiDu.first { it.label == "时支申" }.zhi) // 时支申（比肩）为日支寅所冲一次，临月令旺减力小
        // 「丁火官星生于酉月亦弱」——逐字衰旺之度（第七章·八）
        assertTrue("${yZhangYY.wangDuNotes}", yZhangYY.wangDuNotes[2].contains("月干丁火·令为之财·又次"))
        // 「综合分析庚金日元应是偏旺」——**与师断不合**：第七章·二「二次受伤应小于50%，生身之力大减」，引擎以身弱论；师以敌我之力综合评衡
        //   （「日支寅木二次受伤耗身无力，丁火官星生于酉月亦弱」）——令帮扶而二次受伤，第七章例四（癸卯 乙丑 辛巳 丁酉）断弱、本例断偏旺，
        //   何以异之待师示；不另立特判
        assertEquals("身弱", yZhangYY.wangShuai)
        // 「（身旺用财官伤）」——扶抑同（引擎作身弱格，取印比），旺弱之判不合
        assertEquals("身弱格（扶抑）", yZhangYY.geJu)
        // 局中所无之十神：无印（土）、无食伤（水）
        assertEquals(
            listOf(
                "局中无印枭（土）：无土克水（食伤亦不在局中）；无土泄火（官杀：年干丙、年支午、月干丁）；无土生金（比劫：月支酉、时支申）",
                "局中无食伤（水）：无水克火（官杀：年干丙、年支午、月干丁）；无水泄金（比劫：月支酉、时支申）；无水生木（财：日支寅、时干甲）",
            ),
            yZhangYY.queShiNotes.drop(1),
        )
        // 乙未运（1983–1992）：运支未亦在旬空而与年支不同——唯「大运支出现空亡不为空」
        assertEquals("运支未虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", yZhangYY.yuns[1].yunKongNote)
        // 甲午大运（1993–2002）：「年支午火虽空但在年支不为空，运支午火即是年支午火也不为空」「甲午大运，午火为大运支即不为空」——
        //   运支在旬空：大运支不为空（4）；又即命局年支——年支不以空亡论（1），运支亦不空；空则不施，故无「填实之年后方论」之注
        val zhangYYJiaWu = yZhangYY.yuns.single { it.yunName.startsWith("甲午") }
        assertEquals("1993-2002", zhangYYJiaWu.yearRange) // 己卯年（1999）、庚辰年（2000）皆在其中
        assertEquals(
            "运支午虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）；运支午即是命局年支午——年支不以空亡论（同节 1），运支亦不空",
            zhangYYJiaWu.yunKongNote,
        )
        assertTrue("${zhangYYJiaWu.yunZhiNotes}", zhangYYJiaWu.yunZhiNotes.none { it.contains("填实之年后方论") })
        assertTrue("${zhangYYJiaWu.tianShiNotes}", zhangYYJiaWu.tianShiNotes.isEmpty())
        assertEquals(listOf("运支午帮命局年支午（同属火）", "运支午克命局月支酉·火克金", "运支午克命局时支申·火克金"), zhangYYJiaWu.yunZhiShengKeNotes)
        // 「午火……泄日支寅木财星」——寅午生地半合，寅木生午火而减力（师以泄言之）
        assertEquals(listOf("运支午合命局日支寅（寅午合绊·生地半合·合化火）——午增力、寅减力"), zhangYYJiaWu.yunZhiNotes)
        assertTrue("${zhangYYJiaWu.laiYunNote}", zhangYYJiaWu.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干甲即命局时干甲、支午即命局年支午"))
        // 己卯年（1999）：「己土合绊财星甲木」——流年干己合命局时干甲（并合运干甲）；「午火逢卯木生有力泄日支寅木财星」——流年支卯生运支午
        assertTrue("${zhangYYJiaWu.liuNianNotes}", zhangYYJiaWu.liuNianNotes.contains("1999己卯：流年干己合命局时干甲（甲己合化土）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        assertTrue("${zhangYYJiaWu.liuNianDuiYunNotes}", zhangYYJiaWu.liuNianDuiYunNotes.contains("1999己卯：流年支卯生运支午·木生火"))
        assertTrue("${zhangYYJiaWu.liuNianDuiYunNotes}", zhangYYJiaWu.liuNianDuiYunNotes.contains("1999己卯：流年干己合运干甲（甲己合化土）——运与年之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        assertTrue("${zhangYYJiaWu.liuNianZhiShengKeNotes}", zhangYYJiaWu.liuNianZhiShengKeNotes.contains("1999己卯：流年支卯生命局年支午·木生火"))
        assertTrue("${zhangYYJiaWu.liuNianZhiNotes}", zhangYYJiaWu.liuNianZhiNotes.contains("1999己卯：流年支卯冲命局月支酉（卯酉相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        // 庚辰年（2000）：「辰土晦午火，应为破财之年」——流年支辰泄运支午（辰丑泄火）；并辰酉合绊、晦命局年支午
        assertTrue("${zhangYYJiaWu.liuNianDuiYunNotes}", zhangYYJiaWu.liuNianDuiYunNotes.contains("2000庚辰：流年支辰泄运支午——辰丑土之中藏水，不克水、泄火（晦火）"))
        assertTrue("${zhangYYJiaWu.liuNianZhiNotes}", zhangYYJiaWu.liuNianZhiNotes.contains("2000庚辰：流年支辰合命局月支酉（辰酉合绊·六合·合化金）——酉增力、辰减力；然月支酉在原局已受制（很弱），亦减力（土多金埋）"))
        assertTrue("${zhangYYJiaWu.liuNianZhiShengKeNotes}", zhangYYJiaWu.liuNianZhiShengKeNotes.contains("2000庚辰：流年支辰泄命局年支午——辰丑土之中藏水，不克水、泄火（晦火）"))
        // 「此年被外遇男友骗破财」「应为破财之年」——取象（午为外遇）与运断吉凶之法未授，引擎不判
        // ── 第十章四节·一（一）空亡填实法则 例3 湖南毛某 癸巳 甲子 丁酉 甲辰——第八章例一（用神·一之例 1）同盘重出；「（辰巳空）（身弱用印比）」；
        //   大运「癸亥 壬戌 辛酉 庚申 己未 戊午 丁巳 丙辰」逆排，癸（阴年）生男，乾造（讲义未标乾坤）：「丁火日元身弱，时支辰土空。
        //   丙辰大运，丙辰年，二辰土绊子水生酉金大凶，甲木无生，故此逝世。」——同盘重出，旺衰、格局核对不另计；生年取 1893
        //   （丙辰年 1976 在丙辰运中；第八章例一初到时讲义未载年界，锚于 1953-12-12，今改从之）
        val maoHN = chartOf(s("癸"), b("巳"), s("甲"), b("子"), s("丁"), b("酉"), s("甲"), b("辰"), fromYear = 1893, toYear = 1893)
        val yMaoHN = YunBoCalculator.analyze(maoHN, DaYunCalculator.compute(maoHN, Gender.MALE), Gender.MALE)
        assertEquals("1893-12-26T07:00", maoHN.birthDateTime.toString())
        assertEquals(listOf("癸亥运", "壬戌运", "辛酉运", "庚申运", "己未运", "戊午运", "丁巳运", "丙辰运"), yMaoHN.yuns.take(8).map { it.yunName })
        // 「（辰巳空）」「时支辰土空」——年支巳虽在旬空不为空（1），唯时支辰空亡（3）：空则不作用于人——辰酉合绊不计日支酉增力
        assertEquals("日柱丁酉属甲午旬——旬空辰巳（局中时支辰空亡）", yMaoHN.xunKongNote)
        assertEquals(
            listOf(
                "年支巳虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）",
                "时支辰空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）",
                "空亡之支空则不作用于人（第九章五例1「巳火在出世时是空的，只是在出世的这个旬中空。出旬不空」、第十章二节例2 蒋介石" +
                    "「局中戌土空为吉，戌土填实时泄巳火印星不吉」）；逢流年刑、冲、合后则填实，应与正常的作用关系论（5）——" +
                    "即用神被制凶，反之则吉，忌神被制吉，反之则凶（吉凶不判）；大运支出现空亡不为空（4），" +
                    "唯与局中空亡之时支辰相同者则大运支亦空（6）；空亡之支在命局断事时必需考虑（8）——断事之法未授",
            ),
            yMaoHN.kongWangNotes,
        )
        assertTrue(
            "${yMaoHN.zhiYong}",
            yMaoHN.zhiYong.any {
                it.pair == "日支酉—时支辰" && it.text.endsWith("——然时支辰空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）3），空则不作用于人，不计日支酉增力")
            },
        )
        assertEquals(0, yMaoHN.zhiLiDu.first { it.label == "日支酉" }.zeng)
        // 「丁火日元身弱」「（身弱用印比）」——同第八章例一（同盘重出，核对数不另计）
        assertEquals("身弱", yMaoHN.wangShuai)
        assertEquals("身弱格（扶抑）", yMaoHN.geJu)
        // 丁巳运：运支巳在旬空——大运支不为空（4）；又即命局年支——年支不以空亡论，运支亦不空（例2 之注）
        assertEquals(
            "运支巳虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）；运支巳即是命局年支巳——年支不以空亡论（同节 1），运支亦不空",
            yMaoHN.yuns[6].yunKongNote,
        )
        // 丙辰大运（1970–1979）：「丙辰大运，丙辰年」——运支辰与局中空亡之时支辰相同：大运支亦空（6）——已授诸例中之首见
        val maoBingChen = yMaoHN.yuns.single { it.yunName.startsWith("丙辰") }
        assertEquals("1970-1979", maoBingChen.yearRange) // 丙辰年（1976）在其中
        assertEquals(
            "运支辰与局中空亡之时支辰相同——月支、时支为空时则大运支亦空（第十章四节·一（一）6）：空则不作用于人，逢流年刑、冲、合则填实（见「空亡填实」）",
            maoBingChen.yunKongNote,
        )
        assertEquals(
            listOf(
                "运支辰合命局月支子（子辰合绊·墓地半合·合化水）——两方均减力——运支辰空亡（空亡填实法则6），填实之年后方论", // 「二辰土绊子水」——运支之辰
                "运支辰合命局日支酉（辰酉合绊·六合·合化金）——酉增力、辰减力；然日支酉在原局已受制（很弱），亦减力（土多金埋）——" +
                    "运支辰空亡（空亡填实法则6），填实之年后方论", // 「生酉金」——运支之辰
            ),
            maoBingChen.yunZhiNotes,
        )
        assertEquals(
            listOf(
                "运干丙泄月干甲（月干甲生运干丙）·力大（同性相生力大）", // 第八章例一「丙火泄甲木大凶」——二丙之运干
                "运干丙帮日干丁（同属火）",
                "运干丙泄时干甲（时干甲生运干丙）·力大（同性相生力大）",
            ),
            maoBingChen.yunGanNotes,
        )
        assertTrue("${maoBingChen.laiYunNote}", maoBingChen.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干丙不在命局、支辰即命局时支辰"))
        // 空亡填实（5）：丙辰年「流年支辰即命局时支辰、运支辰」——填实，此后与正常的作用关系论；本运另有关合冲之年
        assertEquals(
            listOf(
                "1970庚戌：流年支戌冲命局时支辰、运支辰（辰戌相冲）——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）",
                "1972壬子：流年支子合命局时支辰、运支辰（子辰合绊（墓地半合））——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）",
                "1976丙辰：流年支辰即命局时支辰、运支辰——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）",
                "1979己未：流年支未刑命局时支辰、运支辰（辰未相刑）——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）",
            ),
            maoBingChen.tianShiNotes,
        )
        // 丙辰年：「二辰土绊子水」——流年支辰合命局月支子（子辰合绊）；「生酉金」——流年支辰合命局日支酉（辰酉合绊，酉增力）；
        //   并帮时支辰、帮运支辰；第八章例一又曰「丙火泄甲木大凶，甲木无生又被泄」——流年干丙泄月干甲、时干甲；
        //   「甲木无生」（子水被绊则不生甲木）为运断之链——逝世之应不下
        assertEquals(
            listOf(
                "1976丙辰：流年支辰合命局月支子（子辰合绊·墓地半合·合化水）——两方均减力",
                "1976丙辰：流年支辰合命局日支酉（辰酉合绊·六合·合化金）——酉增力、辰减力；然日支酉在原局已受制（很弱），亦减力（土多金埋）",
            ),
            maoBingChen.liuNianZhiNotes.filter { it.startsWith("1976丙辰：") },
        )
        assertEquals(
            listOf(
                "1976丙辰：流年干丙泄月干甲（月干甲生流年干丙）·力大（同性相生力大）",
                "1976丙辰：流年干丙帮日干丁（同属火）",
                "1976丙辰：流年干丙泄时干甲（时干甲生流年干丙）·力大（同性相生力大）",
            ),
            maoBingChen.liuNianGanNotes.filter { it.startsWith("1976丙辰：") },
        )
        assertEquals(
            listOf(
                "1976丙辰：流年支辰泄命局年支巳——辰丑土之中藏水，不克水、泄火（晦火）",
                "1976丙辰：流年支辰帮命局时支辰（同属土）",
            ),
            maoBingChen.liuNianZhiShengKeNotes.filter { it.startsWith("1976丙辰：") },
        )
        assertEquals(
            listOf("1976丙辰：流年支辰帮运支辰（同属土）", "1976丙辰：流年干丙帮运干丙（同属火）"),
            maoBingChen.liuNianDuiYunNotes.filter { it.startsWith("1976丙辰：") },
        )
        assertTrue("${maoBingChen.liuNianLaiYunNotes}", maoBingChen.liuNianLaiYunNotes.contains("1976丙辰：命局之干支来到流年上——流年干丙不在命局、支辰即命局时支辰"))
        assertTrue("${maoBingChen.liuNianNotes}", maoBingChen.liuNianNotes.none { it.startsWith("1976丙辰：") }) // 二丙比和；辰与辰不为合冲
        // ── 第十章四节·一（一）空亡填实法则 例4 某书中命例 庚寅 癸未 甲寅 庚午——「（子丑空）（身弱用印比）」；大运「甲申 乙酉 丙戌 丁亥 戊子」
        //   顺排，庚（阳年）生男，乾造（讲义未标乾坤）：「甲木日元生于未月弱，坐下寅木一次受伤可用。甲木日元弱。局中关键组合月干癸水化官生身
        //   大吉，此命为官。但癸水在局中弱又被未土克伤不吉，易有官灾。此命是当官而易有官灾之命，而且局中未土财星克癸水不吉组合，官灾必因财
        //   而起。丁亥大运，丁卯年。亥卯未三合绊大吉，未土被制癸水无伤化官有力，此年升官。戊子大运，戊土合绊癸水，子水冲午火不吉，此运为
        //   官灾运。戊寅年，戊癸正合大凶，庚金无制此年入狱」——局中无空亡之支（子丑不在局），空亡填实法则所涉唯「大运支出现空亡不为空」（戊子运）
        val shuLi4 = chartOf(s("庚"), b("寅"), s("癸"), b("未"), s("甲"), b("寅"), s("庚"), b("午"), fromYear = 1950, toYear = 1950)
        val yShuLi4 = YunBoCalculator.analyze(shuLi4, DaYunCalculator.compute(shuLi4, Gender.MALE), Gender.MALE)
        assertEquals("1950-07-18T11:00", shuLi4.birthDateTime.toString())
        assertEquals(listOf("甲申运", "乙酉运", "丙戌运", "丁亥运", "戊子运"), yShuLi4.yuns.take(5).map { it.yunName })
        // 「（子丑空）」——局中无空亡之支：旬空唯记其名，空亡之注为空
        assertEquals("日柱甲寅属甲寅旬——旬空子丑", yShuLi4.xunKongNote)
        assertTrue("${yShuLi4.kongWangNotes}", yShuLi4.kongWangNotes.isEmpty())
        assertTrue("${yShuLi4.qiYunQianTianShi}", yShuLi4.qiYunQianTianShi.isEmpty())
        // 「甲木日元生于未月弱」「甲木日元弱」——阳干生于墓月以弱论（未为木之墓）；「坐下寅木一次受伤可用」——日支寅为时支午所合绊，受制一次，
        //   引擎记「犹可用」；年支寅为年干庚所克（同柱）亦一次
        assertEquals("身弱", yShuLi4.wangShuai)
        assertEquals("阳干生于墓月皆以弱论——甲木生未月（木之墓），月令为墓说明此干的状态为弱：日主弱", yShuLi4.wangShuaiNote)
        assertEquals(1, yShuLi4.zhiLiDu.first { it.label == "日支寅" }.zhi)
        assertEquals("寅午合绊（生地半合·合化火）——日支寅减力、时支午增力〔第十章·二：相合为双方均受伤，日支寅旺受伤力轻、时支午弱受伤力重〕", yShuLi4.zhiYong.first { it.pair == "日支寅—时支午" }.text)
        // 「（身弱用印比）」——扶抑；月干癸（正印）虚浮无根（坐下未不比不生）而生日元——「化官生身」
        assertEquals("身弱格（扶抑）", yShuLi4.geJu)
        assertTrue("${yShuLi4.geJuNotes}", yShuLi4.geJuNotes[0].contains("有力之生扶——日支寅（生扶、净受伤1次（犹可用））；无力之生扶：年支寅（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、月干癸（虚浮无根（坐下未不比不生））"))
        // 「局中关键组合月干癸水化官生身」——年干庚生月干癸、月干癸生日干甲；「癸水在局中弱又被未土克伤」——月支未克月干癸（同柱）；
        //   时干庚（杀）与日干甲相冲并克之
        assertEquals(listOf("庚生癸·力小（异性相生力小）"), yShuLi4.ganGuanXi[0].actions)
        assertEquals(listOf("癸生甲·力小（异性相生力小）"), yShuLi4.ganGuanXi[1].actions)
        assertEquals("月支未土克月干癸水·力大（同性）——地支作用天干，月干癸减力", yShuLi4.tongZhuNotes[1])
        assertEquals(listOf("甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（庚之金力弱，减力大）", "庚克甲·力大（同性相克力大）"), yShuLi4.ganGuanXi[2].actions)
        // 丁亥大运（1987–1996）丁卯年：「亥卯未三合绊大吉，未土被制癸水无伤化官有力，此年升官」
        val shuLi4DingHai = yShuLi4.yuns.single { it.yunName.startsWith("丁亥") }
        assertEquals("1987-1996", shuLi4DingHai.yearRange) // 丁卯年（1987）在其中
        assertTrue("${shuLi4DingHai.liuNianZhiNotes}", shuLi4DingHai.liuNianZhiNotes.contains("1987丁卯：流年支卯与运支亥、命局月支未成三合木局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）")) // 「亥卯未三合绊」
        assertTrue("${shuLi4DingHai.liuNianZhiNotes}", shuLi4DingHai.liuNianZhiNotes.contains("1987丁卯：流年支卯合命局月支未（卯未合绊·墓地半合·合化木）——两方均减力")) // 「未土被制」
        assertTrue("${shuLi4DingHai.liuNianDuiYunNotes}", shuLi4DingHai.liuNianDuiYunNotes.contains("1987丁卯：流年支卯合运支亥（亥卯合绊·生地半合·合化木）——卯增力、亥减力"))
        assertTrue("${shuLi4DingHai.liuNianNotes}", shuLi4DingHai.liuNianNotes.contains("1987丁卯：流年干丁冲命局月干癸：丁癸相冲——相冲双方均减力，旺者减力小，弱者减力大（癸之水力弱，减力大）")) // 师不言之条（「癸水无伤」指未土被制）——只列事实
        // 戊子大运（1997–2006）：「戊土合绊癸水，子水冲午火不吉，此运为官灾运」——运支子虽在旬空：大运支出现空亡不为空（第十章四节·一（一）4），故冲午照列
        val shuLi4WuZi = yShuLi4.yuns.single { it.yunName.startsWith("戊子") }
        assertEquals("1997-2006", shuLi4WuZi.yearRange) // 戊寅年（1998）在其中
        assertEquals("运支子虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", shuLi4WuZi.yunKongNote)
        assertTrue("${shuLi4WuZi.yunZhiNotes}", shuLi4WuZi.yunZhiNotes.none { it.contains("填实之年后方论") })
        assertTrue("${shuLi4WuZi.tianShiNotes}", shuLi4WuZi.tianShiNotes.isEmpty())
        assertTrue("${shuLi4WuZi.heNote}", shuLi4WuZi.heNote.startsWith("运干戊合命局月干癸（戊癸合化火）")) // 「戊土合绊癸水」
        assertEquals(
            listOf("运支子冲命局时支午（子午相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"), // 「子水冲午火」
            shuLi4WuZi.yunZhiNotes,
        )
        assertEquals(
            listOf("运干戊生年干庚·力大（同性相生力大）", "运干戊克月干癸·力小（异性相克力小）", "运干戊生时干庚·力大（同性相生力大）"),
            shuLi4WuZi.yunGanNotes,
        )
        // 戊寅年（1998）：「戊癸正合大凶，庚金无制此年入狱」——流年干戊合命局月干癸（二戊合癸——流年干戊并帮运干戊）；戊生年干庚、时干庚
        assertTrue("${shuLi4WuZi.liuNianNotes}", shuLi4WuZi.liuNianNotes.contains("1998戊寅：流年干戊合命局月干癸（戊癸合化火）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        assertEquals(
            listOf(
                "1998戊寅：流年干戊生年干庚·力大（同性相生力大）",
                "1998戊寅：流年干戊克月干癸·力小（异性相克力小）",
                "1998戊寅：流年干戊生时干庚·力大（同性相生力大）",
            ),
            shuLi4WuZi.liuNianGanNotes.filter { it.startsWith("1998戊寅：") },
        )
        assertEquals(
            listOf("1998戊寅：流年支寅泄运支子（运支子生流年支寅）", "1998戊寅：流年干戊帮运干戊（同属土）"),
            shuLi4WuZi.liuNianDuiYunNotes.filter { it.startsWith("1998戊寅：") },
        )
        assertTrue("${shuLi4WuZi.liuNianLaiYunNotes}", shuLi4WuZi.liuNianLaiYunNotes.contains("1998戊寅：命局之干支来到流年上——流年干戊不在命局、支寅即命局年支寅、日支寅"))
        // 「此命为官」「易有官灾」「官灾必因财而起」「此年升官」「此运为官灾运」「此年入狱」——六亲、应期、运断吉凶之法未授，引擎不判
        // ── 第十章四节·一（一）空亡填实法则 例5 乾 辛亥 乙未 庚子 癸未——「（辰巳空）（从弱格）」；大运「甲午 癸巳 壬辰 辛卯 庚寅」逆排，辛（阴年）
        //   生男，乾造（讲义标「乾」）：「庚金日元从弱。壬辰大运，辰土不空合绊子水不吉，逢流年壬申，申子辰三合绊，此年破财二万元。」——
        //   「辰土不空」即四「大运支出现空亡不为空」。【存疑】引擎所排起运「出生后 2 年 1 个月 21 天」（1973-09-04）——壬辰运 1993–2002，
        //   壬申年（1992）在癸巳运（1983–1992）之末年，不在壬辰运内：师断「壬辰大运……逢流年壬申」与引擎所排运年之界差一年（起运之数与
        //   运年之界存疑——同阎锡山例、六亲作用论例4）
        val wu5 = chartOf(s("辛"), b("亥"), s("乙"), b("未"), s("庚"), b("子"), s("癸"), b("未"), fromYear = 1971, toYear = 1971)
        val dyWu5 = DaYunCalculator.compute(wu5, Gender.MALE)
        assertEquals("1971-07-14T13:00", wu5.birthDateTime.toString())
        assertEquals("出生后 2 年 1 个月 21 天起运", dyWu5.qiYunText)
        val yWu5 = YunBoCalculator.analyze(wu5, dyWu5, Gender.MALE)
        assertEquals(listOf("甲午运", "癸巳运", "壬辰运", "辛卯运", "庚寅运"), yWu5.yuns.take(5).map { it.yunName })
        // 「（辰巳空）」——局中无空亡之支
        assertEquals("日柱庚子属甲午旬——旬空辰巳", yWu5.xunKongNote)
        assertTrue("${yWu5.kongWangNotes}", yWu5.kongWangNotes.isEmpty())
        assertTrue("${yWu5.qiYunQianTianShi}", yWu5.qiYunQianTianShi.isEmpty())
        // 「庚金日元从弱」——未戌不生金，令不以印论；日元弱而无有力之生扶（年干辛不贴日干）——从弱格·从食伤（从儿）
        assertEquals("身弱", yWu5.wangShuai)
        assertEquals("从弱格·从食伤（从儿）", yWu5.geJu)
        assertTrue("${yWu5.geJuNotes}", yWu5.geJuNotes[0].contains("克泄耗：从官杀（官杀）0字、从财（财）1字、从食伤（食伤）3字——从其旺者：从弱格·从食伤（从儿）"))
        // 「壬辰大运，辰土不空合绊子水不吉」——运支辰虽在旬空：大运支出现空亡不为空（第十章四节·一（一）4），合绊日支子照列、不注「填实之年后方论」
        val wu5RenChen = yWu5.yuns.single { it.yunName.startsWith("壬辰") }
        assertEquals("1993-2002", wu5RenChen.yearRange)
        assertEquals("运支辰虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", wu5RenChen.yunKongNote)
        assertTrue("${wu5RenChen.yunZhiNotes}", wu5RenChen.yunZhiNotes.contains("运支辰合命局日支子（子辰合绊·墓地半合·合化水）——两方均减力")) // 「合绊子水」
        assertTrue("${wu5RenChen.yunZhiNotes}", wu5RenChen.yunZhiNotes.none { it.contains("填实之年后方论") })
        assertTrue("${wu5RenChen.tianShiNotes}", wu5RenChen.tianShiNotes.isEmpty())
        // 【存疑】壬申年（1992）在引擎所排癸巳运之末年，不在壬辰运内——无「申子辰三合水局」之条；癸巳运之运支巳亦在旬空而不空
        val wu5Notes = yWu5.yuns.flatMap { it.liuNianNotes + it.liuNianGanNotes + it.liuNianZhiNotes + it.liuNianZhiShengKeNotes + it.liuNianLaiYunNotes + it.liuNianDuiYunNotes }
        assertTrue("${wu5Notes}", wu5Notes.none { it.startsWith("1992壬申：") && it.contains("三合水局") })
        val wu5GuiSi = yWu5.yuns.single { it.yunName.startsWith("癸巳") }
        assertEquals("1983-1992", wu5GuiSi.yearRange)
        assertEquals("运支巳虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", wu5GuiSi.yunKongNote)
        assertTrue("${wu5GuiSi.liuNianZhiNotes}", wu5GuiSi.liuNianZhiNotes.contains("1992壬申：流年支申合命局日支子（申子合绊·生地半合·合化水）——子增力、申减力；然日支子在原局已受制（很弱），亦减力（金多水浊）"))
        // 师断之运年（壬申年在壬辰运）下引擎所列之条——同四柱而挪占位生辰三日，使起运不满一年一月（壬辰运 1992–2001）：申子辰三合水局。
        //   只为验引擎之条目，非此盘之真生辰
        val wu5Nuo = BaziResult(wu5.yearPillar, wu5.monthPillar, wu5.dayPillar, wu5.hourPillar, LocalDateTime.of(1971, 7, 11, 13, 0))
        val yWu5Nuo = YunBoCalculator.analyze(wu5Nuo, DaYunCalculator.compute(wu5Nuo, Gender.MALE), Gender.MALE)
        val wu5NuoRenChen = yWu5Nuo.yuns.single { it.yunName.startsWith("壬辰") }
        assertEquals("1992-2001", wu5NuoRenChen.yearRange)
        assertTrue("${wu5NuoRenChen.liuNianZhiNotes}", wu5NuoRenChen.liuNianZhiNotes.contains("1992壬申：流年支申与运支辰、命局日支子成三合水局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）")) // 「申子辰三合绊」
        assertTrue("${wu5NuoRenChen.liuNianDuiYunNotes}", wu5NuoRenChen.liuNianDuiYunNotes.contains("1992壬申：流年支申泄运支辰（运支辰生流年支申）"))
        // 「不吉」「此年破财二万元」——运断吉凶之法未授，引擎不判
        // ── 第十章四节·二 八字的社会性 例1 乾隆皇帝 辛卯 丁酉 庚午 丙子——「（戌亥空）（从官格）」；讲义未列大运（乾造逆排：丙申 乙未 甲午
        //   癸巳 壬辰 辛卯 庚寅 己丑）：「月令酉金羊刃三次受制，庚金日元从官，局中官星为用力大官高无上。子午相冲为伤官见官，却成就了一代
        //   帝王。子为臣民，午为管制。说明这个朝代的皇帝是至高无上的，皇帝就是天意。大运流年制住子水时就是乾隆皇帝的鼎盛时期，而他的大运
        //   走向正符合此」——「八字的社会性是指什么时代造就什么样的命局」：通则与「更深一层的涵义」未授，引擎不落
        val qianLong = chartOf(s("辛"), b("卯"), s("丁"), b("酉"), s("庚"), b("午"), s("丙"), b("子"), fromYear = 1711, toYear = 1711)
        val dyQianLong = DaYunCalculator.compute(qianLong, Gender.MALE)
        val yQianLong = YunBoCalculator.analyze(qianLong, dyQianLong, Gender.MALE)
        assertEquals("1711-09-25T00:00", qianLong.birthDateTime.toString()) // 八月十三子时
        assertEquals("出生后 5 年 5 个月 1 天起运", dyQianLong.qiYunText)
        assertEquals(listOf("丙申运", "乙未运", "甲午运", "癸巳运", "壬辰运", "辛卯运", "庚寅运", "己丑运"), yQianLong.yuns.take(8).map { it.yunName })
        // 「（戌亥空）」——局中无空亡之支
        assertEquals("日柱庚午属甲子旬——旬空戌亥", yQianLong.xunKongNote)
        assertTrue("${yQianLong.kongWangNotes}", yQianLong.kongWangNotes.isEmpty())
        // 「月令酉金羊刃三次受制」——年支卯冲之、日支午克之、月干丁克之（同柱），之数恰合；月令之力小于30%
        assertEquals(3, yQianLong.zhiLiDu.first { it.label == "月支酉" }.zhi)
        assertTrue(
            "${yQianLong.wangShuaiNote}",
            yQianLong.wangShuaiNote.contains("月支酉在局中三次受制") && yQianLong.wangShuaiNote.contains("月令三次受伤，月令之力小于30%"),
        )
        assertEquals("身弱", yQianLong.wangShuai)
        // 「庚金日元从官」——日元弱而无有力之生扶（年干辛不贴日干、月支酉三次受伤），从其旺者：官杀三字（月干丁、日支午、时干丙）
        assertEquals("从弱格·从官杀", yQianLong.geJu)
        assertTrue("${yQianLong.geJuNotes}", yQianLong.geJuNotes[0].contains("克泄耗：从官杀（官杀）3字、从财（财）1字、从食伤（食伤）1字——从其旺者：从弱格·从官杀"))
        // 「局中官星为用力大」——月干丁克日干庚、时干丙克日干庚、日支午克日干庚（同柱）；「子午相冲为伤官见官」——日支午—时支子相冲；
        //   「子为臣民，午为管制」「皇帝就是天意」——取象（社会性），未授
        assertEquals(listOf("丁克庚·力小（异性相克力小）"), yQianLong.ganGuanXi[1].actions)
        assertEquals(listOf("丙克庚·力大（同性相克力大）"), yQianLong.ganGuanXi[2].actions)
        assertTrue("${yQianLong.tongZhuNotes}", yQianLong.tongZhuNotes.contains("日支午火克日干庚金·力大（同性）——地支作用天干，日干庚减力"))
        assertTrue("${yQianLong.zhiYong}", yQianLong.zhiYong.any { it.pair == "日支午—时支子" && it.text.startsWith("子午相冲——受冲两方均减力") })
        // 「大运流年制住子水时就是乾隆皇帝的鼎盛时期，而他的大运走向正符合此」——乙未运（1727–1736）未克时支子、甲午运（1737–1746）午冲时支子；
        //   只列事实，鼎盛与否不判
        val qianLongYiWei = yQianLong.yuns[1]
        assertEquals("1727-1736", qianLongYiWei.yearRange)
        assertTrue("${qianLongYiWei.yunZhiShengKeNotes}", qianLongYiWei.yunZhiShengKeNotes.contains("运支未克命局时支子·土克水"))
        val qianLongJiaWu = yQianLong.yuns[2]
        assertEquals("1737-1746", qianLongJiaWu.yearRange)
        assertTrue("${qianLongJiaWu.yunZhiNotes}", qianLongJiaWu.yunZhiNotes.contains("运支午冲命局时支子（子午相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        // 〔第十章四节·（十一）论格局高低 5「局中有忌神被制格局才高，如乾隆皇帝」之例 乾隆皇帝——同盘重出（2026-12-25 到）：
        //   「月令酉金羊刃三次受制，庚金日元从官，局中官星为用力大官高无上，时支子水被制格局方成。」——断语取前出之首句（「官高无上」后之句号作逗号），
        //   增「时支子水被制格局方成」，不载取象、运断二段；名（去「例1：」）、十神、四柱、括注同；身弱、从弱格·从官杀同前——判法无改，核对数不另计〕
        // 「时支子水被制」——忌神即时支子（伤官，冲官星日支午——前出「子午相冲为伤官见官」）；日支午冲之：时支子受制一次
        assertEquals("伤官", tenGodOfBranch(qianLong.dayPillar.stem, qianLong.hourPillar.branch).chinese)
        assertEquals("正官", tenGodOfBranch(qianLong.dayPillar.stem, qianLong.dayPillar.branch).chinese)
        assertEquals(1, yQianLong.zhiLiDu.first { it.label == "时支子" }.zhi)
        assertEquals("XIANG", yQianLong.zhiLiDu.first { it.label == "时支子" }.state.name) // 酉月水处相之地
        assertEquals(
            listOf("日支午 受伤（减力大）", "时支子 减力（临月令旺，减力小）"),
            yQianLong.zhiYong.first { it.pair == "日支午—时支子" }.effects,
        ) // 引擎依「旺者减力小、弱者减力大」以季令论之（酉月火囚）——午受伤重、子减力小；师曰「时支子水被制」，孰伤重待师示
        // 引擎以格局定用忌（第八章·一、二——从弱格：用财官伤、忌印比）：忌神为比劫（年干辛、月支酉；局中无印），时支子列于用列——师此处以之为「忌神」（制官杀之食伤），一节之异，待师示；
        //   格局注所引第九章·二「食伤制官杀而支中再现，必为凶」——此局食伤（时支子）冲官杀（日支午）而支中再现，师以「时支子水被制」明其格局方成；
        //   「格局才高」「格局方成」「官高无上」——格局高低、成败之法，细则未授，不判
        assertTrue("${yQianLong.yongShenNotes}", yQianLong.yongShenNotes.any { it.startsWith("财·官·伤（抑制日元）") && it.contains("时支子（伤官）") })
        assertTrue("${yQianLong.yongShenNotes}", yQianLong.yongShenNotes.any { it.startsWith("印枭·比劫（扶持日元）：年干辛（劫财）、月支酉（劫财）") }) // 从弱格之忌神（印枭、比劫）即此二字——局中无印
        assertTrue("${yQianLong.geJuNotes}", yQianLong.geJuNotes[1].contains("食伤制官杀而支中再现，必为凶"))
        // ── 第十章四节·四 应事学说 例2 绥凌薄某 丁卯 癸卯 壬午 庚子——「（申酉空）（身弱用印比）」；大运「壬寅 辛丑 庚子 己亥 戊戌」逆排，丁（阴年）
        //   生男，乾造（讲义未标乾坤）：「壬水日元生于卯月弱，时支子水虽被日支午火冲伤，但得时干庚金相生可作日元壬水之根，壬水弱而不从。
        //   壬寅大运，壬水离开对午火不吉，流年庚辰，辰土合绊子水，午火偏财无制又逢生，此年父去世。」——「干生支则支得生」自本例落地：
        //   时支子为午所冲（受制一次）、得时干庚金之生（同柱干生支）——净受伤 0，可作根
        val baoMou = chartOf(s("丁"), b("卯"), s("癸"), b("卯"), s("壬"), b("午"), s("庚"), b("子"), fromYear = 1987, toYear = 1987)
        val dyBaoMou = DaYunCalculator.compute(baoMou, Gender.MALE)
        val yBaoMou = YunBoCalculator.analyze(baoMou, dyBaoMou, Gender.MALE)
        assertEquals("1987-04-03T00:00", baoMou.birthDateTime.toString())
        assertEquals("出生后 9 年 2 个月 6 天起运", dyBaoMou.qiYunText)
        assertEquals(listOf("壬寅运", "辛丑运", "庚子运", "己亥运", "戊戌运"), yBaoMou.yuns.take(5).map { it.yunName })
        // 「（申酉空）」——局中无空亡之支
        assertEquals("日柱壬午属甲戌旬——旬空申酉", yBaoMou.xunKongNote)
        assertTrue("${yBaoMou.kongWangNotes}", yBaoMou.kongWangNotes.isEmpty())
        // 「壬水日元生于卯月弱」
        assertEquals("身弱", yBaoMou.wangShuai)
        // 「时支子水虽被日支午火冲伤，但得时干庚金相生可作日元壬水之根，壬水弱而不从」——时支子受制一次（子午相冲）、得生一次（同柱干生支）：
        //   净受伤 0，为有力之生扶——身弱格（扶抑）；「得时干庚金相生」之外，时干庚亦生身（「庚生壬」）
        assertEquals("身弱格（扶抑）", yBaoMou.geJu)
        assertTrue("${yBaoMou.geJuNotes}", yBaoMou.geJuNotes[0].contains("有力之生扶——时支子（生扶、无伤）；无力之生扶：月干癸（虚浮无根（坐下卯不比不生））、时干庚（虚浮无根（坐下子不比不生））"))
        assertEquals(1, yBaoMou.zhiLiDu.first { it.label == "时支子" }.zhi)
        assertEquals(1, yBaoMou.zhiLiDu.first { it.label == "时支子" }.zeng)
        assertTrue("${yBaoMou.zhiLiDu}", yBaoMou.zhiLiDu.first { it.label == "时支子" }.events.contains("时干庚金生时支子水（同柱干生支） → 得生"))
        assertTrue("${yBaoMou.zhiYong}", yBaoMou.zhiYong.any { it.pair == "日支午—时支子" && it.text.startsWith("子午相冲") })
        assertEquals("时干庚坐时支子——庚金生子水，庚金被坐下子水化泄", yBaoMou.huaNotes.last())
        assertEquals(listOf("庚生壬·力大（同性相生力大）"), yBaoMou.ganGuanXi[2].actions)
        // 日支午（正财）：为月支卯所生、为日干壬所克（同柱）、为时支子所冲——二次受制、得生一次
        val baoWu = yBaoMou.zhiLiDu.first { it.label == "日支午" }
        assertEquals(2, baoWu.zhi)
        assertEquals(1, baoWu.zeng)
        assertEquals(listOf("日干壬水克日支午火·力大（同性）——天干作用地支，日支午减力"), yBaoMou.tongZhuNotes)
        // 壬寅大运（1996–2005）：「壬水离开对午火不吉」——运干壬即命局日干壬（命局之干支来到大运上）；「午火……逢生」——运支寅合日支午（午增力）
        val baoMouRenYin = yBaoMou.yuns.single { it.yunName.startsWith("壬寅") }
        assertEquals("1996-2005", baoMouRenYin.yearRange) // 庚辰年（2000）在其中
        assertTrue("${baoMouRenYin.laiYunNote}", baoMouRenYin.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干壬即命局日干壬、支寅不在命局"))
        assertEquals(
            listOf("运支寅合命局日支午（寅午合绊·生地半合·合化火）——午增力、寅减力；然日支午在原局已受制（很弱），亦减力（木多火塞）"),
            baoMouRenYin.yunZhiNotes,
        )
        assertTrue("${baoMouRenYin.yunZhiShengKeNotes}", baoMouRenYin.yunZhiShengKeNotes.contains("运支寅泄命局时支子（命局时支子生寅）"))
        // 庚辰年（2000）：「辰土合绊子水」——流年支辰合命局时支子；「午火偏财无制又逢生」——子被合绊则不冲午、运支寅生午；
        //   师未言者引擎照列——流年支辰泄命局日支午（晦火）、流年支辰与运支寅、命局年支卯成三会东方木局；「此年父去世」之应不下
        assertTrue("${baoMouRenYin.liuNianZhiNotes}", baoMouRenYin.liuNianZhiNotes.contains("2000庚辰：流年支辰合命局时支子（子辰合绊·墓地半合·合化水）——两方均减力"))
        assertTrue("${baoMouRenYin.liuNianZhiNotes}", baoMouRenYin.liuNianZhiNotes.contains("2000庚辰：流年支辰与运支寅、命局年支卯成三会东方木局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论"))
        assertTrue("${baoMouRenYin.liuNianZhiShengKeNotes}", baoMouRenYin.liuNianZhiShengKeNotes.contains("2000庚辰：流年支辰泄命局日支午——辰丑土之中藏水，不克水、泄火（晦火）"))
        assertEquals(
            listOf(
                "2000庚辰：流年干庚生月干癸·力小（异性相生力小）",
                "2000庚辰：流年干庚生日干壬·力大（同性相生力大）",
                "2000庚辰：流年干庚帮时干庚（同属金）",
            ),
            baoMouRenYin.liuNianGanNotes.filter { it.startsWith("2000庚辰：") },
        )
        assertTrue("${baoMouRenYin.liuNianLaiYunNotes}", baoMouRenYin.liuNianLaiYunNotes.contains("2000庚辰：命局之干支来到流年上——流年干庚即命局时干庚、支辰不在命局"))
        // 「壬水离开」之谓——运干壬即日干壬：吉凶不判（「离开」之法未授）
        // ── 第十章四节·四 应事学说 例3 乾 丁未 戊申 辛亥 庚寅——「（寅卯空）（身旺用财官伤）」；大运「丁未 丙午 乙巳 甲辰 癸卯」逆排，丁（阴年）
        //   逆排为乾造（讲义标「乾」）：「月令申金看似二次被制，但被丁火生戊土戊土生申金，申金应然占50%，时干庚金帮身，此命局为身旺格。取财、官、伤为用。
        //   局中戊土正印为母，局中寅木财星为父亲。丙午大运，丙火合绊辛金虽然为吉，但是日元辛金受伤不泄戊土印星对戊土印星来说却为凶，此运克母。
        //   那种日元为静的被动作用是极端错误的。庚申流年，午火直接克申金不吉。申金受伤不泄戊土，制戊土唯一的用神也受伤。戊土正印无制此年丧母。
        //   丙午大运，午火泄寅木财星父亦不吉。丁卯年，卯木合绊亥水大凶，寅木无生，此年丧父。」
        val gan3 = chartOf(s("丁"), b("未"), s("戊"), b("申"), s("辛"), b("亥"), s("庚"), b("寅"), fromYear = 1967, toYear = 1967)
        val dyGan3 = DaYunCalculator.compute(gan3, Gender.MALE)
        val yGan3 = YunBoCalculator.analyze(gan3, dyGan3, Gender.MALE)
        assertEquals("1967-08-15T03:00", gan3.birthDateTime.toString())
        assertEquals("出生后 2 年 2 个月 7 天起运", dyGan3.qiYunText)
        assertEquals(listOf("丁未运", "丙午运", "乙巳运", "甲辰运", "癸卯运"), yGan3.yuns.take(5).map { it.yunName })
        // 「（寅卯空）」——时支寅空亡（3）；师于此例未言空亡
        assertEquals("日柱辛亥属甲辰旬——旬空寅卯（局中时支寅空亡）", yGan3.xunKongNote)
        assertEquals("时支寅空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）", yGan3.kongWangNotes[0])
        // 「月令申金看似二次被制，但被丁火生戊土戊土生申金，申金应然占50%」——年支未克月支申（未戌藏火克金）、申生亥而泄；月干戊生同柱之月支申
        //   （干生支则支得生——四节·四例2）——力度簿：受制一次、得生一次、泄一次；引擎以净受伤 0 论旺，师以「应然占50%」论旺——途异而结论同
        val gan3Shen = yGan3.zhiLiDu.first { it.label == "月支申" }
        assertEquals(1, gan3Shen.zhi)
        assertEquals(1, gan3Shen.zeng)
        assertEquals(1, gan3Shen.xie)
        assertTrue("${gan3Shen.events}", gan3Shen.events.contains("月干戊土生月支申金（同柱干生支） → 得生"))
        assertEquals("年支未土克月支申金·力小（异性相克力小）——未戌土之中藏火，克金", yGan3.zhiYong.first { it.pair == "年支未—月支申" }.text)
        assertEquals("月干戊坐月支申——戊土生申金，申金当令旺，戊土被申金旺化", yGan3.huaNotes[1])
        assertEquals("年干丁生月干戊——丁火生戊土，年干丁火被月干戊土化泄", yGan3.ganHuaNotes[0]) // 「丁火生戊土」
        assertEquals("身旺", yGan3.wangShuai) // 「此命局为身旺格」
        // 「时干庚金帮身」——时干庚（劫）与日干辛比和
        assertEquals(listOf("辛庚比和（同属金，无生克合）"), yGan3.ganGuanXi[2].actions)
        // 「取财、官、伤为用」——**格局与师断不合**：师断身旺格（扶抑），引擎作从强格·从比——生扶 3 字（月干戊、月支申、时干庚），财官皆无力
        //   （年干丁生月干戊而被泄；时支寅空亡），食伤日支亥有力（得生二次：申生亥、辛生亥）——「食伤有力不碍从强」之基线与师断不合
        //   （与「从强与伤食」旧问同：海伦例从强用伤食、七章例八同式断身旺格）；不另立特判
        assertEquals("从强格·从比", yGan3.geJu)
        // 「局中戊土正印为母，局中寅木财星为父亲」——月干戊（正印）、时支寅（正财）
        assertTrue("${yGan3.yongShenNotes}", yGan3.yongShenNotes[2].contains("月干戊（正印）") && yGan3.yongShenNotes[1].contains("时支寅（正财）"))
        // 「那种日元为静的被动作用是极端错误的」——第十章·一·三「日元也和其它干支一样作用」；本局日元辛金泄印星戊土（月干戊生日干辛，戊土被化泄）
        assertEquals("月干戊生日干辛——戊土生辛金，月干戊土被日干辛金化泄", yGan3.ganHuaNotes[1])
        // 丙午大运（1979–1988）：「丙火合绊辛金」——运干丙合命局日干辛；「午火直接克申金」——运支午克命局月支申；「午火泄寅木财星」——运支午合绊时支寅
        val gan3BingWu = yGan3.yuns.single { it.yunName.startsWith("丙午") }
        assertEquals("1979-1988", gan3BingWu.yearRange) // 庚申年（1980）、丁卯年（1987）皆在其中
        assertTrue("${gan3BingWu.heNote}", gan3BingWu.heNote.startsWith("运干丙合命局日干辛（丙辛合化水）"))
        assertTrue("${gan3BingWu.yunZhiShengKeNotes}", gan3BingWu.yunZhiShengKeNotes.contains("运支午克命局月支申·火克金"))
        assertTrue("${gan3BingWu.yunZhiNotes}", gan3BingWu.yunZhiNotes.contains("运支午合命局时支寅（寅午合绊·生地半合·合化火）——午增力、寅减力"))
        assertTrue("${gan3BingWu.yunGanNotes}", gan3BingWu.yunGanNotes.contains("运干丙生月干戊·力大（同性相生力大）"))
        // 庚申年（1980）：「午火直接克申金不吉。申金受伤不泄戊土，制戊土唯一的用神也受伤。戊土正印无制此年丧母」——流年支申被运支午所克、
        //   流年支申帮命局月支申、流年干庚泄月干戊；流年支申冲空亡之时支寅——填实
        assertTrue("${gan3BingWu.liuNianDuiYunNotes}", gan3BingWu.liuNianDuiYunNotes.contains("1980庚申：流年支申被运支午所克·火克金"))
        assertTrue("${gan3BingWu.liuNianZhiShengKeNotes}", gan3BingWu.liuNianZhiShengKeNotes.contains("1980庚申：流年支申帮命局月支申（同属金）"))
        assertTrue("${gan3BingWu.liuNianGanNotes}", gan3BingWu.liuNianGanNotes.contains("1980庚申：流年干庚泄月干戊（月干戊生流年干庚）·力大（同性相生力大）"))
        assertTrue("${gan3BingWu.liuNianLaiYunNotes}", gan3BingWu.liuNianLaiYunNotes.contains("1980庚申：命局之干支来到流年上——流年干庚即命局时干庚、支申即命局月支申"))
        assertTrue("${gan3BingWu.tianShiNotes}", gan3BingWu.tianShiNotes.contains("1980庚申：流年支申冲命局时支寅（寅申相冲）——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"))
        // 丁卯年（1987）：「卯木合绊亥水大凶，寅木无生，此年丧父」——流年支卯合命局日支亥（并成三合木局）、帮时支寅；其前一年丙寅（1986）流年支寅即
        //   空亡之时支寅——填实
        assertTrue("${gan3BingWu.liuNianZhiNotes}", gan3BingWu.liuNianZhiNotes.contains("1987丁卯：流年支卯合命局日支亥（亥卯合绊·生地半合·合化木）——卯增力、亥减力"))
        assertTrue("${gan3BingWu.liuNianZhiNotes}", gan3BingWu.liuNianZhiNotes.contains("1987丁卯：流年支卯与命局年支未、日支亥成三合木局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）"))
        assertTrue("${gan3BingWu.liuNianZhiShengKeNotes}", gan3BingWu.liuNianZhiShengKeNotes.contains("1987丁卯：流年支卯帮命局时支寅（同属木）"))
        assertTrue("${gan3BingWu.tianShiNotes}", gan3BingWu.tianShiNotes.contains("1986丙寅：流年支寅即命局时支寅——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"))
        // 「此运克母」「此年丧母」「此年丧父」——应事不判
        // ── 第十章四节·四 应事学说 4 河北李某 癸丑 甲子 乙未 丙子（讲义题作「4：河北李某」，疑脱「例」字）——「（辰巳空）（身旺用财官伤）」；
        //   大运「癸亥 壬戌 辛酉 庚申 己未」逆排，癸（阴年）逆排为乾造（讲义未标乾坤）：「月令子水虽然二次受伤，但有年干癸水生甲木帮身，此命局为身旺，
        //   局中年支丑土绊月支子水有力为局中之大吉组合。辛酉大运，酉金合而待用，遇辛巳流年，巳酉丑三合绊不吉。丑土被伤不制子水为大忌，命主此年
        //   被热水烫伤。流年巳火启了坏作用，如无巳火此三合局不成，也就是巳火对子水启了坏作用，所以被热水烫伤。」——「令帮扶而二次受伤、另有贴日干
        //   有力之印比干帮身者以身旺论」之【基线】自本例落地（引擎判法之改）
        val liHebei = chartOf(s("癸"), b("丑"), s("甲"), b("子"), s("乙"), b("未"), s("丙"), b("子"), fromYear = 1973, toYear = 1973)
        val dyLiHebei = DaYunCalculator.compute(liHebei, Gender.MALE)
        val yLiHebei = YunBoCalculator.analyze(liHebei, dyLiHebei, Gender.MALE)
        assertEquals("1973-12-25T00:00", liHebei.birthDateTime.toString())
        assertEquals("出生后 5 年 9 个月 19 天起运", dyLiHebei.qiYunText)
        assertEquals(listOf("癸亥运", "壬戌运", "辛酉运", "庚申运", "己未运"), yLiHebei.yuns.take(5).map { it.yunName })
        // 「（辰巳空）」——局中无空亡之支
        assertEquals("日柱乙未属甲午旬——旬空辰巳", yLiHebei.xunKongNote)
        assertTrue("${yLiHebei.kongWangNotes}", yLiHebei.kongWangNotes.isEmpty())
        // 「月令子水虽然二次受伤」——年支丑合绊之、日支未克之，之数恰合；「但有年干癸水生甲木帮身，此命局为身旺」——月干甲（劫）贴日干、坐下有根、无伤：
        //   二次受伤之后综合评衡，以身旺论（【基线】据本例——第七章例四「辛又被巳丁双克」无此，仍弱）
        assertEquals(2, yLiHebei.zhiLiDu.first { it.label == "月支子" }.zhi)
        assertEquals("身旺", yLiHebei.wangShuai)
        assertTrue(
            "${yLiHebei.wangShuaiNote}",
            yLiHebei.wangShuaiNote.contains("月支子在局中二次受制") &&
                yLiHebei.wangShuaiNote.contains("然月干甲木贴日干帮身（坐下有根、无伤）——综合评衡，日主仍旺（第十章四节·四例4 河北李某"),
        )
        assertEquals("年干癸生月干甲——癸水生甲木，年干癸水被月干甲木化泄", yLiHebei.ganHuaNotes[0]) // 「年干癸水生甲木」
        assertEquals(listOf("甲乙比和（同属木，无生克合）"), yLiHebei.ganGuanXi[1].actions) // 甲木帮身
        // 「局中年支丑土绊月支子水有力」——子丑合绊；「（身旺用财官伤）」——**格局与师断不合**：引擎作从强格·从印——生扶 4 字，财官皆无力
        //   （年支丑合绊一次、日支未为日干乙所克一次——不得令而净受伤）；师以年支丑「绊月支子水有力」——克泄耗之支一次受伤是否即无力，待师示
        assertEquals("子丑合绊（六合·合化土）——两方均减力〔第十章·二：相合为双方均受伤，月支子旺受伤力轻、年支丑弱受伤力重〕", yLiHebei.zhiYong.first { it.pair == "年支丑—月支子" }.text)
        assertEquals("从强格·从印", yLiHebei.geJu)
        assertTrue("${yLiHebei.geJuNotes}", yLiHebei.geJuNotes[0].contains("生扶4字（年干癸、月干甲、月支子、时支子），财官皆无力——年支丑、日支未——从强格·从印"))
        // 扶抑之读（病药）：身旺、病在印旺——首取财星（年支丑、日支未）为用，与师「取财、官、伤为用」「丑土绊子水为大吉」同向
        assertTrue(
            "${yLiHebei.bingYaoNote}",
            yLiHebei.bingYaoNote.contains("日元旺——印星3字（年干癸、月支子、时支子）、比劫1字（月干甲）；病在印旺生身——首取财星为用（财制印，又能生官）；局中财星：年支丑、日支未"),
        )
        // 辛酉大运（1999–2008）：「酉金合而待用」——运支酉合命局年支丑（酉丑墓地半合）而待巳；运干辛合时干丙、冲日干乙
        val liHebeiXinYou = yLiHebei.yuns.single { it.yunName.startsWith("辛酉") }
        assertEquals("1999-2008", liHebeiXinYou.yearRange) // 辛巳年（2001）在其中
        assertEquals(
            listOf("运支酉合命局年支丑（酉丑合绊·墓地半合·合化金）——酉增力、丑减力"),
            liHebeiXinYou.yunZhiNotes,
        )
        assertTrue("${liHebeiXinYou.heNote}", liHebeiXinYou.heNote.startsWith("运干辛合命局时干丙（丙辛合化水）"))
        assertTrue("${liHebeiXinYou.chongNote}", liHebeiXinYou.chongNote.startsWith("运干辛冲命局日干乙：乙辛相冲"))
        assertEquals(
            listOf("运支酉生命局月支子·金生水", "运支酉被命局日支未所克——未戌土之中藏火，克金", "运支酉生命局时支子·金生水"),
            liHebeiXinYou.yunZhiShengKeNotes,
        )
        assertTrue("${liHebeiXinYou.tianShiNotes}", liHebeiXinYou.tianShiNotes.isEmpty())
        // 辛巳年（2001）：「巳酉丑三合绊不吉」——流年支巳与运支酉、命局年支丑成三合金局（流年支巳虽落旬空，照样成局——师未言空亡）；
        //   「丑土被伤不制子水为大忌」——年支丑被合绊；「巳火对子水启了坏作用」——引擎列流年支巳为月支子、时支子所克（只列事实）；
        //   流年干辛冲日干乙、合时干丙——「被热水烫伤」之应不判
        assertTrue("${liHebeiXinYou.liuNianZhiNotes}", liHebeiXinYou.liuNianZhiNotes.contains("2001辛巳：流年支巳与运支酉、命局年支丑成三合金局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）"))
        assertEquals(
            listOf(
                "2001辛巳：流年支巳被命局月支子所克·水克火",
                "2001辛巳：流年支巳生命局日支未·火生土",
                "2001辛巳：流年支巳被命局时支子所克·水克火",
            ),
            liHebeiXinYou.liuNianZhiShengKeNotes.filter { it.startsWith("2001辛巳：") },
        )
        assertEquals(
            listOf("2001辛巳：流年支巳合运支酉（巳酉合绊·生地半合·合化金）——两方均减力", "2001辛巳：流年干辛帮运干辛（同属金）"),
            liHebeiXinYou.liuNianDuiYunNotes.filter { it.startsWith("2001辛巳：") },
        )
        assertTrue("${liHebeiXinYou.liuNianNotes}", liHebeiXinYou.liuNianNotes.contains("2001辛巳：流年干辛冲命局日干乙：乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大（乙之木力弱，减力大）"))
        assertTrue("${liHebeiXinYou.liuNianNotes}", liHebeiXinYou.liuNianNotes.contains("2001辛巳：流年干辛合命局时干丙（丙辛合化水）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        // ── 第十章四节·四 应事学说 例5 上集镇李某 己酉 丁丑 己亥 丁卯——「（辰巳空）（身弱用印比）」；大运「丙子 乙亥 甲戌 癸酉 壬申」逆排，己（阴年）
        //   逆排为乾造（讲义未标乾坤）：「此命局身弱格易判。日支亥水偏财为父亲，在局中受卯木化和日元己土克制为吉。乙亥大运，流年癸酉，酉金冲卯木生亥水。
        //   亥水偏财无制又逢生必丧父。甲戌大运，戌土合绊卯木。遇流年壬午，壬水合绊丁火印星母去世。」
        val liShangJi = chartOf(s("己"), b("酉"), s("丁"), b("丑"), s("己"), b("亥"), s("丁"), b("卯"), fromYear = 1969, toYear = 1970)
        val dyLiShangJi = DaYunCalculator.compute(liShangJi, Gender.MALE)
        val yLiShangJi = YunBoCalculator.analyze(liShangJi, dyLiShangJi, Gender.MALE)
        assertEquals("1970-01-19T05:00", liShangJi.birthDateTime.toString()) // 己酉年之丑月在 1970 年初（立春前）
        assertEquals("出生后 4 年 4 个月 15 天起运", dyLiShangJi.qiYunText)
        assertEquals(listOf("丙子运", "乙亥运", "甲戌运", "癸酉运", "壬申运"), yLiShangJi.yuns.take(5).map { it.yunName })
        // 「（辰巳空）」——局中无空亡之支
        assertEquals("日柱己亥属甲午旬——旬空辰巳", yLiShangJi.xunKongNote)
        assertTrue("${yLiShangJi.kongWangNotes}", yLiShangJi.kongWangNotes.isEmpty())
        // 「此命局身弱格易判」「（身弱用印比）」——辰丑不帮扶戊己土，令不以比劫论；时干丁（枭）贴日干、坐下有根（卯木生丁火）、无伤——身弱格（扶抑）
        assertEquals("身弱", yLiShangJi.wangShuai)
        assertEquals("身弱格（扶抑）", yLiShangJi.geJu)
        assertTrue("${yLiShangJi.geJuNotes}", yLiShangJi.geJuNotes[0].contains("有力之生扶——时干丁（贴日干、坐下有根、无伤——有力）；无力之生扶：年干己（不贴日干，不直接生身）、月干丁（虚浮无根（坐下丑不比不生））"))
        // 「日支亥水偏财为父亲，在局中受卯木化和日元己土克制为吉」——日支亥为时支卯所合绊（「化」）、为日干己所克（同柱）——受制二次；
        //   〔十神之名：师曰「偏财」，引擎以亥中壬水（阳）对己（阴）作「正财」——「偏财为父」乃取象之常，记之〕
        assertEquals("亥卯合绊（生地半合·合化木）——日支亥减力、时支卯增力〔第十章·二：相合为双方均受伤，时支卯旺受伤力轻、日支亥弱受伤力重〕", yLiShangJi.zhiYong.first { it.pair == "日支亥—时支卯" }.text)
        assertEquals(listOf("日干己土克日支亥水·力大（同性）——天干作用地支，日支亥减力"), yLiShangJi.tongZhuNotes)
        assertEquals(2, yLiShangJi.zhiLiDu.first { it.label == "日支亥" }.zhi)
        assertTrue("${yLiShangJi.yongShenNotes}", yLiShangJi.yongShenNotes[2].contains("日支亥（正财）"))
        // 乙亥大运（1984–1993）：运支亥即命局日支（命局之干支来到大运上）
        val liShangJiYiHai = yLiShangJi.yuns.single { it.yunName.startsWith("乙亥") }
        assertEquals("1984-1993", liShangJiYiHai.yearRange) // 癸酉年（1993）在其中（末年）
        assertTrue("${liShangJiYiHai.laiYunNote}", liShangJiYiHai.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干乙不在命局、支亥即命局日支亥"))
        // 癸酉年（1993）：「酉金冲卯木生亥水。亥水偏财无制又逢生必丧父」——流年支酉冲命局时支卯、生命局日支亥；流年干癸冲、克月干丁、时干丁
        assertEquals(
            listOf(
                "1993癸酉：流年支酉合命局月支丑（酉丑合绊·墓地半合·合化金）——酉增力、丑减力",
                "1993癸酉：流年支酉冲命局时支卯（卯酉相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
            ),
            liShangJiYiHai.liuNianZhiNotes.filter { it.startsWith("1993癸酉：") },
        )
        assertTrue("${liShangJiYiHai.liuNianZhiShengKeNotes}", liShangJiYiHai.liuNianZhiShengKeNotes.contains("1993癸酉：流年支酉生命局日支亥·金生水"))
        assertTrue("${liShangJiYiHai.liuNianNotes}", liShangJiYiHai.liuNianNotes.contains("1993癸酉：流年干癸冲命局月干丁、时干丁：丁癸相冲——相冲双方均减力，旺者减力小，弱者减力大（丁之火力弱，减力大）"))
        assertTrue("${liShangJiYiHai.liuNianLaiYunNotes}", liShangJiYiHai.liuNianLaiYunNotes.contains("1993癸酉：命局之干支来到流年上——流年干癸不在命局、支酉即命局年支酉"))
        assertTrue("${liShangJiYiHai.liuNianDuiYunNotes}", liShangJiYiHai.liuNianDuiYunNotes.contains("1993癸酉：流年支酉生运支亥·金生水"))
        // 甲戌大运（1994–2003）：「戌土合绊卯木」——运支戌合命局时支卯；运干甲合命局年干己、日干己（甲己合）
        val liShangJiJiaXu = yLiShangJi.yuns.single { it.yunName.startsWith("甲戌") }
        assertEquals("1994-2003", liShangJiJiaXu.yearRange) // 壬午年（2002）在其中
        assertTrue("${liShangJiJiaXu.yunZhiNotes}", liShangJiJiaXu.yunZhiNotes.contains("运支戌合命局时支卯（卯戌合绊·六合·合化火）——两方均减力"))
        assertTrue("${liShangJiJiaXu.heNote}", liShangJiJiaXu.heNote.startsWith("运干甲合命局年干己、日干己（甲己合化土）"))
        // 壬午年（2002）：「壬水合绊丁火印星母去世」——流年干壬合命局月干丁、时干丁（丁壬合）
        assertTrue("${liShangJiJiaXu.liuNianNotes}", liShangJiJiaXu.liuNianNotes.contains("2002壬午：流年干壬合命局月干丁、时干丁（丁壬合化木）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        assertTrue("${liShangJiJiaXu.liuNianZhiShengKeNotes}", liShangJiJiaXu.liuNianZhiShengKeNotes.contains("2002壬午：流年支午泄命局时支卯（命局时支卯生午）"))
        assertTrue("${liShangJiJiaXu.liuNianDuiYunNotes}", liShangJiJiaXu.liuNianDuiYunNotes.contains("2002壬午：流年支午合运支戌（午戌合绊·墓地半合·合化火）——戌增力、午减力"))
        // 「必丧父」「母去世」——应事不判
        // ── 第十章四节·四 应事学说 例7 坤 己未 乙亥 甲申 庚午——「（午未空）（身旺用印比）」；大运「丙子 丁丑 戊寅 己卯 庚辰」顺排，己（阴年）
        //   顺排为女，坤造（讲义标「坤」）：「此命局身旺格，月干乙木为兄弟，坐下逢亥水旺生不吉，但是年支未土克制亥水作用大吉。亥水受制生乙木之力减弱，
        //   一但未土受制亥水无制生乙有力必克兄弟。丁丑大运，丑土冲未土此运克兄弟，遇辛巳流年，巳午未三合绊大凶。此年妹妹被车撞死。」——
        //   讲义标「（身旺用印比）」而文曰「年支未土克制亥水作用大吉」（印受制为吉）——标与文不合，从其文（身旺用财官伤）
        val kun7Bazi = chartOf(s("己"), b("未"), s("乙"), b("亥"), s("甲"), b("申"), s("庚"), b("午"), fromYear = 1979, toYear = 1980)
        val dyKun7 = DaYunCalculator.compute(kun7Bazi, Gender.FEMALE)
        val yKun7 = YunBoCalculator.analyze(kun7Bazi, dyKun7, Gender.FEMALE)
        assertEquals("1979-11-13T11:00", kun7Bazi.birthDateTime.toString())
        assertEquals("出生后 8 年 2 个月 11 天起运", dyKun7.qiYunText)
        assertEquals(listOf("丙子运", "丁丑运", "戊寅运", "己卯运", "庚辰运"), yKun7.yuns.take(5).map { it.yunName })
        // 「（午未空）」——年支未虽在旬空不为空（1）；时支午空亡（3）
        assertEquals("日柱甲申属甲申旬——旬空午未（局中时支午空亡）", yKun7.xunKongNote)
        assertEquals("年支未虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）", yKun7.kongWangNotes[0])
        assertEquals("时支午空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）", yKun7.kongWangNotes[1])
        // 「此命局身旺格」——月令亥（印）为年支未所克一次、得日支申之生一次，相抵净受伤 0；时支午（空亡）克日支申不计
        assertEquals("身旺", yKun7.wangShuai)
        assertTrue("${yKun7.wangShuaiNote}", yKun7.wangShuaiNote.contains("月支亥在局中不受制（力度簿计受制一次、得生1——既逢生又受制，作用相互抵消，净受伤0次：第七章·七）"))
        assertTrue("${yKun7.zhiYong}", yKun7.zhiYong.any { it.pair == "时支午—日支申" && it.text.endsWith("——然时支午空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）3），空则不作用于人，不计日支申受克（减力）") })
        // 「（身旺用印比）」——标与文不合：身旺格之读为用财官伤、忌印比（文曰「克制亥水作用大吉」——印受制为吉），从其文；
        //   格局注「克泄耗犹有力」之列自空亡之支（时支午）剔除
        assertEquals("身旺格（扶抑）", yKun7.geJu)
        assertTrue("${yKun7.geJuNotes}", yKun7.geJuNotes[0].contains("本局：日元旺而克泄耗犹有力——年干己、年支未、日支申、时干庚；生扶2字，未至重重；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。"))
        assertTrue("${yKun7.yongShenNotes}", yKun7.yongShenNotes[0].contains("本局身旺格：用神为财、官、伤（抑制日元），忌神为印枭、比劫"))
        // 「月干乙木为兄弟，坐下逢亥水旺生不吉」——月支亥生月干乙（亥水被乙木化泄）；「年支未土克制亥水作用大吉」——年支未克月支亥
        assertEquals(listOf("月支亥生月干乙——亥水生乙木，月支亥水被月干乙木化泄"), yKun7.huaNotes)
        assertEquals("年支未土克月支亥水·力大（同性相克力大）", yKun7.zhiYong.first { it.pair == "年支未—月支亥" }.text)
        assertEquals(1, yKun7.zhiLiDu.first { it.label == "月支亥" }.zhi)
        assertEquals(1, yKun7.zhiLiDu.first { it.label == "月支亥" }.zeng)
        assertEquals(0, yKun7.zhiLiDu.first { it.label == "年支未" }.zhi)
        // 丁丑大运（1998–2007）：「丑土冲未土此运克兄弟」——运支丑冲命局年支未
        val kun7DingChou = yKun7.yuns.single { it.yunName.startsWith("丁丑") }
        assertEquals("1998-2007", kun7DingChou.yearRange) // 辛巳年（2001）在其中
        assertTrue("${kun7DingChou.yunZhiNotes}", kun7DingChou.yunZhiNotes.contains("运支丑冲命局年支未（丑未相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        // 辛巳年（2001）：「巳午未三合绊大凶」——流年支巳与命局年支未、时支午成三会南方火局（巳午未为三会），并冲月支亥、合日支申；
        //   流年支巳合空亡之时支午（三会）——填实；流年干辛冲、克月干乙（兄弟）——「此年妹妹被车撞死」之应不判
        assertTrue("${kun7DingChou.liuNianZhiNotes}", kun7DingChou.liuNianZhiNotes.contains("2001辛巳：流年支巳与命局年支未、时支午成三会南方火局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论"))
        assertTrue("${kun7DingChou.liuNianZhiNotes}", kun7DingChou.liuNianZhiNotes.contains("2001辛巳：流年支巳冲命局月支亥（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        assertTrue("${kun7DingChou.tianShiNotes}", kun7DingChou.tianShiNotes.contains("2001辛巳：流年支巳合命局时支午（三会南方火局）——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"))
        assertTrue("${kun7DingChou.liuNianNotes}", kun7DingChou.liuNianNotes.contains("2001辛巳：流年干辛冲命局月干乙：乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大（乙之木力弱，减力大）"))
        assertTrue("${kun7DingChou.liuNianGanNotes}", kun7DingChou.liuNianGanNotes.contains("2001辛巳：流年干辛克月干乙·力大（同性相克力大）"))
        // ── 第十章四节·三 干支学说 例1 咸宁市王市长 己亥 丁丑 丁未 壬寅——第六章·9 例二十、第八章例二 同盘重出（讲义附大运「伤 食 印 枭 官：戊寅 己卯
        //   庚辰 辛巳 壬午」顺排——己（阴年）顺排为女，坤造；前二例初到时讲义未列大运，锚作男，今从讲义改女）：「时支寅木空亡，日支未土一次受伤，
        //   未土又为丁火身库，日元丁火不从为身弱。时干壬水官星生于丑月弱，年支亥水官星生于丑月弱，又被己土盖头克，丁壬相合也为官星受制，
        //   故为官。辛巳大运，乙亥流年。乙木生日元丁火，巳火冲年支亥水官星大吉此年升官。有的书上说是从弱格，官合身为官命，实则此命为身弱官星弱
        //   而受制为官。」——核对数不另计（同盘重出）
        val wangSZ = chartOf(s("己"), b("亥"), s("丁"), b("丑"), s("丁"), b("未"), s("壬"), b("寅"), fromYear = 1959, toYear = 1960)
        val dwWangSZ = DaYunCalculator.compute(wangSZ, Gender.FEMALE)
        val yWangSZ = YunBoCalculator.analyze(wangSZ, dwWangSZ, Gender.FEMALE)
        assertEquals("1960-01-20T03:00", wangSZ.birthDateTime.toString())
        assertEquals("出生后 5 年 4 个月 2 天起运", dwWangSZ.qiYunText)
        assertEquals(listOf("戊寅运", "己卯运", "庚辰运", "辛巳运", "壬午运"), yWangSZ.yuns.take(5).map { it.yunName })
        // 「时支寅木空亡」；「日支未土一次受伤」「未土又为丁火身库」；「日元丁火不从为身弱」
        assertEquals("日柱丁未属甲辰旬——旬空寅卯（局中时支寅空亡）", yWangSZ.xunKongNote)
        assertEquals("丙戌、丁未、壬辰、癸丑为天干通根身库——日柱丁未：丁火通根身库（未戌中藏火），其力量大于通根", yWangSZ.genJiNote)
        assertEquals("身弱", yWangSZ.wangShuai)
        assertEquals("身弱格（扶抑）", yWangSZ.geJu) // 「有的书上说是从弱格……实则此命为身弱」
        val wangWei = yWangSZ.zhiLiDu.first { it.label == "日支未" }
        assertEquals(1, wangWei.zhi)
        assertEquals(1, wangWei.zeng)
        // 「年支亥水官星……被己土盖头克」「丁壬相合也为官星受制」
        assertEquals(listOf("年干己土克年支亥水·力大（同性）——天干作用地支，年支亥减力"), yWangSZ.tongZhuNotes)
        assertEquals(listOf("丁壬相合·合化木（四九之合）——命局相邻二干不以化论，相合为互绊", "壬克丁·力小（异性相克力小）"), yWangSZ.ganGuanXi[2].actions)
        // 辛巳大运（1995–2004）乙亥流年（1995）：「巳火冲年支亥水官星大吉」「乙木生日元丁火」
        val xsWang = yWangSZ.yuns.single { it.yunName.startsWith("辛巳") }
        assertEquals("1995-2004", xsWang.yearRange) // 乙亥年（1995）为其首年
        assertTrue("${xsWang.yunZhiNotes}", xsWang.yunZhiNotes.contains("运支巳冲命局年支亥（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        assertEquals(1, xsWang.liuNianGanNotes.count { it.startsWith("1995乙亥：") && it.contains("生日干丁") })
        assertTrue("${xsWang.liuNianGanNotes}", xsWang.liuNianGanNotes.contains("1995乙亥：流年干乙生日干丁·力大（同性相生力大）"))
        // 流年支亥合空亡之时支寅——填实；「此年升官」之应不判
        assertTrue("${xsWang.tianShiNotes}", xsWang.tianShiNotes.contains("1995乙亥：流年支亥合命局时支寅（寅亥合绊（六合））——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"))
        // ── 第十章四节·三 干支学说 例2 广东冯某 辛卯 壬辰 甲辰 癸酉——「（寅卯空）（身弱用印比）」；讲义未列大运、未标乾坤（锚作近世 1951 年男命）：
        //   「甲木日元生于辰月弱，月干壬水及时干癸水逢生可生日干，甲木日元弱。此命局组合中，年干辛金官星生壬水作用大吉，时支酉金生癸水作用非凡，
        //   此命为官，且官职不小。辛金天干为外，政府官员，酉金地支为内，企业领导。实际此人即为政府官员，又是一大企业领导，很有领导能力。」
        val fengGd = chartOf(s("辛"), b("卯"), s("壬"), b("辰"), s("甲"), b("辰"), s("癸"), b("酉"), fromYear = 1951, toYear = 1951)
        val yFengGd = YunBoCalculator.analyze(fengGd, DaYunCalculator.compute(fengGd, Gender.MALE), Gender.MALE)
        assertEquals("1951-05-04T17:00", fengGd.birthDateTime.toString())
        // 「（寅卯空）」——年支卯虽在旬空不为空；局中无空亡之支
        assertEquals("日柱甲辰属甲辰旬——旬空寅卯", yFengGd.xunKongNote)
        assertEquals(listOf("年支卯虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"), yFengGd.kongWangNotes)
        // 「甲木日元生于辰月弱」「甲木日元弱」「（身弱用印比）」
        assertEquals("身弱", yFengGd.wangShuai)
        assertEquals("身弱格（扶抑）", yFengGd.geJu)
        assertTrue("${yFengGd.geJuNotes}", yFengGd.geJuNotes[0].contains("有力之生扶——月干壬（贴日干、坐下有根、无伤——有力）、时干癸（贴日干、坐下有根、无伤——有力）；无力之生扶：年支卯（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））"))
        // 「月干壬水及时干癸水……可生日干」；「年干辛金官星生壬水作用大吉」「时支酉金生癸水作用非凡」
        assertEquals(
            listOf(
                "年干辛生月干壬——辛金生壬水，年干辛金被月干壬水化泄",
                "月干壬生日干甲——壬水生甲木，月干壬水被日干甲木化泄",
                "时干癸生日干甲——癸水生甲木，时干癸水被日干甲木化泄",
            ),
            yFengGd.ganHuaNotes,
        )
        assertEquals(listOf("时支酉生时干癸——酉金生癸水，时支酉金被时干癸水化泄"), yFengGd.huaNotes)
        assertEquals(listOf("辛生壬·力小（异性相生力小）"), yFengGd.ganGuanXi[0].actions)
        assertTrue("${yFengGd.yongShenNotes}", yFengGd.yongShenNotes[2].contains("年干辛（正官）") && yFengGd.yongShenNotes[2].contains("时支酉（正官）"))
        // 「辛金天干为外，政府官员，酉金地支为内，企业领导」——干支学说之取象（天干主外、地支主内），引擎不判
        // ── 第十章四节·四 应事学说 例1 坤 乙未 己丑 庚寅 戊寅——「（午未空）（从弱格）」；大运「比 劫 食 伤 才：庚寅 辛卯 壬辰 癸巳 甲午」顺排，乙（阴年）
        //   顺排为女，坤造（讲义标「坤、」）：「庚金日元生于丑月弱，月干己土及时干戊土均被克伤无力生身，庚金日元从弱格。甲午大运，辛巳年。巳火刑寅木
        //   财星不吉，此年丈夫有官灾破财，巳火官星启了坏作用。巳火官星对寅木财星不利，丈夫官灾耗财。甲午大运，壬午年，二午火泄寅木大凶，此命局寅木
        //   太重要不能伤。寅木为头为财，午火为丈夫。丈夫被车撞伤头部耗财。此命局官星不现，断丈夫应看官星，从大运流年中去断。……决不会随便用别的
        //   天干地支来代替」
        val kunYW = chartOf(s("乙"), b("未"), s("己"), b("丑"), s("庚"), b("寅"), s("戊"), b("寅"), fromYear = 1955, toYear = 1956)
        val dkKunYW = DaYunCalculator.compute(kunYW, Gender.FEMALE)
        val yKunYW = YunBoCalculator.analyze(kunYW, dkKunYW, Gender.FEMALE)
        assertEquals("1956-01-24T03:00", kunYW.birthDateTime.toString())
        assertEquals("出生后 4 年 0 个月 6 天起运", dkKunYW.qiYunText)
        assertEquals(listOf("庚寅运", "辛卯运", "壬辰运", "癸巳运", "甲午运"), yKunYW.yuns.take(5).map { it.yunName })
        // 「（午未空）」——年支未虽在旬空不为空；局中无空亡之支
        assertEquals("日柱庚寅属甲申旬——旬空午未", yKunYW.xunKongNote)
        assertEquals(listOf("年支未虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"), yKunYW.kongWangNotes)
        // 「庚金日元生于丑月弱」；「月干己土及时干戊土均被克伤无力生身」——月干己为年干乙所克（虚浮无根）、时干戊为坐下寅木所克；
        //   **「庚金日元从弱格」——格局与师断不合**：引擎作身弱格（扶抑）——月支丑（印）二次受伤（丑未冲、日支寅克）而制神皆受伤（年支未、日支寅各受制），
        //   引擎依第七章·七例1「月令子水虽然三次受制但是仍然有力量」之基线仍计为有力之生扶；师不以为帮扶——月令二次受伤而制神皆受伤者何时仍有力量、
        //   何时从弱，待师示；不另立特判
        assertEquals("身弱", yKunYW.wangShuai)
        assertEquals("阳干生于墓月皆以弱论——庚金生丑月（金之墓），月令为墓说明此干的状态为弱：日主弱", yKunYW.wangShuaiNote)
        assertEquals("身弱格（扶抑）", yKunYW.geJu)
        assertTrue("${yKunYW.geJuNotes}", yKunYW.geJuNotes[0].contains("有力之生扶——月支丑（生扶、净受伤2次而制神皆受伤——仍然有力量（第七章·七例1））；无力之生扶：月干己（虚浮无根（坐下丑不比不生））、时干戊（受伤（为坐支或邻干所克合冲））"))
        assertEquals(2, yKunYW.zhiLiDu.first { it.label == "月支丑" }.zhi)
        assertEquals("乙克己·力大（同性相克力大）", yKunYW.ganGuanXi[0].actions[0])
        assertEquals("时支寅木克时干戊土·力大（同性）——地支作用天干，时干戊减力", yKunYW.tongZhuNotes[2])
        // 「此命局官星不现」——局中无官杀（火）
        assertTrue("${yKunYW.queShiNotes}", yKunYW.queShiNotes.contains("局中无官杀（火）：无火克金（比劫亦不在局中）；无火泄木（财：年干乙、日支寅、时支寅）；无火生土（印枭：年支未、月干己、月支丑、时干戊）"))
        // 甲午大运（2000–2009）：运支午虽在旬空——大运支不为空；「二午火泄寅木」——运支午合绊日支寅、时支寅（午增力、寅减力）
        val jwKunYW = yKunYW.yuns.single { it.yunName.startsWith("甲午") }
        assertEquals("2000-2009", jwKunYW.yearRange) // 辛巳年（2001）、壬午年（2002）在其中
        assertEquals("运支午虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", jwKunYW.yunKongNote)
        assertTrue("${jwKunYW.heNote}", jwKunYW.heNote.startsWith("运干甲合命局月干己（甲己合化土）"))
        assertTrue("${jwKunYW.chongNote}", jwKunYW.chongNote.startsWith("运干甲冲命局日干庚：甲庚相冲"))
        assertEquals(
            listOf(
                "运支午合命局年支未（午未合绊·六合·合化土）——未增力、午减力；然年支未在原局已受制（很弱），亦减力（火多土焦）",
                "运支午合命局日支寅（寅午合绊·生地半合·合化火）——午增力、寅减力",
                "运支午合命局时支寅（寅午合绊·生地半合·合化火）——午增力、寅减力",
            ),
            jwKunYW.yunZhiNotes,
        )
        // 辛巳年（2001）：「巳火刑寅木财星不吉……巳火官星启了坏作用」——流年支巳刑日支寅、时支寅（寅巳——巳火弱，论刑），并与运支午、年支未成三会南方火局
        assertEquals(
            listOf(
                "2001辛巳：流年支巳与命局日支寅（寅巳）——巳火弱，论刑（木多火塞），两方均受伤",
                "2001辛巳：流年支巳与命局时支寅（寅巳）——巳火弱，论刑（木多火塞），两方均受伤",
                "2001辛巳：流年支巳与运支午、命局年支未成三会南方火局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论",
            ),
            jwKunYW.liuNianZhiNotes.filter { it.startsWith("2001辛巳：") },
        )
        assertTrue("${jwKunYW.liuNianDuiYunNotes}", jwKunYW.liuNianDuiYunNotes.contains("2001辛巳：流年支巳帮运支午（同属火）"))
        // 壬午年（2002）：「二午火泄寅木大凶」——运支午、流年午皆合绊日支寅、时支寅
        assertEquals(
            listOf(
                "2002壬午：流年支午合命局年支未（午未合绊·六合·合化土）——未增力、午减力；然年支未在原局已受制（很弱），亦减力（火多土焦）",
                "2002壬午：流年支午合命局日支寅（寅午合绊·生地半合·合化火）——午增力、寅减力",
                "2002壬午：流年支午合命局时支寅（寅午合绊·生地半合·合化火）——午增力、寅减力",
            ),
            jwKunYW.liuNianZhiNotes.filter { it.startsWith("2002壬午：") },
        )
        assertTrue("${jwKunYW.liuNianDuiYunNotes}", jwKunYW.liuNianDuiYunNotes.contains("2002壬午：流年支午帮运支午（同属火）"))
        // 「丈夫有官灾破财」「丈夫被车撞伤头部耗财」——应事不判（应事学说之通则待落地）
        // ── 第十章四节·二 八字的社会性 例2 小布什 丙戌 甲午 辛巳 壬辰——「（申酉空）（从弱格）」；讲义未列大运（乾造顺排：乙未 丙申 丁酉 戊戌 己亥
        //   庚子 辛丑 壬寅）：「此命从弱，局中官杀旺制身为用，时伤坐下有强根泄身大吉。当今时代的帝王必须是人民拥戴的，伤即代表子民，伤旺官必大。
        //   庚子大运，庚辰年，子水制住辰土（那种认为辰土不作用子水的说法是不对的），巳火无伤大吉一跃成为总统。其中辰土为选票，子水为选民，
        //   子制辰选举成为总统。」——（二）只有两例（用户示）
        val buShi = chartOf(s("丙"), b("戌"), s("甲"), b("午"), s("辛"), b("巳"), s("壬"), b("辰"), fromYear = 1946, toYear = 1946)
        val dBuShi = DaYunCalculator.compute(buShi, Gender.MALE)
        val yBuShi = YunBoCalculator.analyze(buShi, dBuShi, Gender.MALE)
        assertEquals("1946-07-06T07:00", buShi.birthDateTime.toString())
        assertEquals("出生后 0 年 7 个月 6 天起运", dBuShi.qiYunText)
        assertEquals(listOf("乙未运", "丙申运", "丁酉运", "戊戌运", "己亥运", "庚子运", "辛丑运", "壬寅运"), yBuShi.yuns.take(8).map { it.yunName })
        // 「（申酉空）」——局中无空亡之支
        assertEquals("日柱辛巳属甲戌旬——旬空申酉", yBuShi.xunKongNote)
        assertTrue("${yBuShi.kongWangNotes}", yBuShi.kongWangNotes.isEmpty())
        // 「此命从弱」——旺衰：身弱（辛金生午月，令为官杀）；**格局与师断不合**：引擎作身弱格（扶抑）——时支辰（湿土，正印）无伤，为有力之生扶；
        //   师以时支辰为「时伤坐下之强根」（辰中藏水——伤官之根），不以印论——四土双重属性「视命局而定」（第六章·10）之判法未授，待师示；不另立特判
        assertEquals("身弱", yBuShi.wangShuai)
        assertEquals("身弱格（扶抑）", yBuShi.geJu)
        assertTrue("${yBuShi.geJuNotes}", yBuShi.geJuNotes[0].contains("有力之生扶——时支辰（生扶、无伤）"))
        assertEquals(0, yBuShi.zhiLiDu.first { it.label == "时支辰" }.zhi)
        // 「局中官杀旺制身为用」；「时伤坐下有强根泄身」——时干壬（伤官）坐辰，日干辛生时干壬而被化泄
        assertTrue("${yBuShi.yongShenNotes}", yBuShi.yongShenNotes[2].contains("年干丙（正官）") && yBuShi.yongShenNotes[2].contains("月支午（七杀）") && yBuShi.yongShenNotes[2].contains("日支巳（正官）"))
        assertEquals("日干辛生时干壬——辛金生壬水，日干辛金被时干壬水化泄", yBuShi.ganHuaNotes[1])
        assertEquals("时支辰泄日支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", yBuShi.zhiYong.first { it.pair == "日支巳—时支辰" }.text)
        // 庚子大运（1997–2006）庚辰年（2000）：「子水制住辰土」——运支子合命局时支辰（子辰合绊，两方均减力）——辰土与子水相互作用；
        //   流年支辰帮时支辰、冲年支戌、泄日支巳（晦火——师曰「巳火无伤」，引擎另列流年之辰泄巳）——「一跃成为总统」之应不判
        val gengZi = yBuShi.yuns.single { it.yunName.startsWith("庚子") }
        assertEquals("1997-2006", gengZi.yearRange) // 庚辰年（2000）在其中
        assertTrue("${gengZi.yunZhiNotes}", gengZi.yunZhiNotes.contains("运支子合命局时支辰（子辰合绊·墓地半合·合化水）——两方均减力"))
        assertTrue("${gengZi.yunZhiNotes}", gengZi.yunZhiNotes.contains("运支子冲命局月支午（子午相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        assertTrue("${gengZi.liuNianZhiNotes}", gengZi.liuNianZhiNotes.contains("2000庚辰：流年支辰冲命局年支戌（辰戌相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        assertTrue("${gengZi.liuNianZhiShengKeNotes}", gengZi.liuNianZhiShengKeNotes.contains("2000庚辰：流年支辰泄命局日支巳——辰丑土之中藏水，不克水、泄火（晦火）"))
        assertTrue("${gengZi.liuNianLaiYunNotes}", gengZi.liuNianLaiYunNotes.contains("2000庚辰：命局之干支来到流年上——流年干庚不在命局、支辰即命局时支辰"))
        assertTrue("${gengZi.liuNianDuiYunNotes}", gengZi.liuNianDuiYunNotes.contains("2000庚辰：流年支辰合运支子（子辰合绊·墓地半合·合化水）——两方均减力"))
        // 「辰土为选票，子水为选民，子制辰选举成为总统」「伤即代表子民，伤旺官必大」——取象与社会性，引擎不判
    }

    // 第四节（十一）断大运高级技巧——社会规律 例4～5、（十）大运流年自然运行规律 例1、（九）变通规律 例3～4、论格局高低 诸例——
    //   自「第十章二节七 未行大运之前流年与命局作用……」之大方法移出（其体量逾 JVM 一方法之限）；断言无改
    @Test
    fun `云博案例锚点续一 四节十一社会规律例4至论格局高低诸例`() {
        fun s(c: String) = HeavenlyStem.entries.first { it.chinese == c }
        fun b(c: String) = EarthlyBranch.entries.first { it.chinese == c }
        // 第十章四节·十一例4 张作霖 乙亥 己卯 庚辰 丁丑（1875-03-19 丑时；逆排，乙阴年生男）：大运「戊寅 丁丑 丙子 乙亥 甲戌」；「庚金日元生于卯月弱，坐下辰土可生庚金为用，
        //   时支丑土为根，庚金日元弱，取局中辰土、丑土、己土为用。时干丁火被制贵为官命。乙亥大运。乙木离开己土变旺，亥水离开卯木变弱大吉，此运必是张作霖的鼎盛时期。
        //   亥水来到运上并不是一些书中所说破财运，反而亥水被制时发财。丙辰年，辰旺统一奉天。己未年，未制亥卯大吉统一东北」——旺衰、格局合（「己土为用」——引擎以月干己
        //   虚浮无根、为坐下卯所克而无力，一节之异）；运岁之条皆有；运年之界：引擎乙亥运 1909–1918（整年计），己未年 1919 列于甲戌运——按起运月日（出生后 34 年 2 个月 30 天，
        //   1909 年中起）则己未年上半年尚在乙亥运，存疑
        val zhangZL = chartOf(s("乙"), b("亥"), s("己"), b("卯"), s("庚"), b("辰"), s("丁"), b("丑"), fromYear = 1875, toYear = 1875)
        val yZhangZL = YunBoCalculator.analyze(zhangZL, DaYunCalculator.compute(zhangZL, Gender.MALE), Gender.MALE)
        assertEquals("1875-03-19T01:00", zhangZL.birthDateTime.toString())
        assertEquals(listOf("戊寅运", "丁丑运", "丙子运", "乙亥运", "甲戌运"), yZhangZL.yuns.take(5).map { it.yunName })
        assertEquals("日柱庚辰属甲戌旬——旬空申酉", yZhangZL.xunKongNote) // 「（申酉空）」
        assertEquals("身弱", yZhangZL.wangShuai) // 「庚金日元生于卯月弱」
        assertEquals("身弱格（扶抑）", yZhangZL.geJu) // 「（身弱用印比）」
        assertTrue(yZhangZL.geJuNotes[0], yZhangZL.geJuNotes[0].contains("日支辰（生扶、净受伤1次（犹可用））、时支丑（生扶、无伤）")) // 「坐下辰土可生庚金为用，时支丑土为根」
        assertTrue("${yZhangZL.huaNotes}", yZhangZL.huaNotes.contains("日支辰生日干庚——辰土生庚金，日支辰土被日干庚金化泄"))
        assertTrue("${yZhangZL.huaNotes}", yZhangZL.huaNotes.contains("时干丁坐时支丑——丁火生丑土，辰丑土之中藏水、泄火（晦火），丁火被坐下丑土晦伤")) // 「时干丁火被制」
        val yiHaiZL = yZhangZL.yuns.single { it.yunName.startsWith("乙亥") }
        assertEquals("1909-1918", yiHaiZL.yearRange) // 丙辰年（1916）在其中
        assertTrue(yiHaiZL.laiYunNote, yiHaiZL.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干乙即命局年干乙、支亥即命局年支亥——")) // 「乙木离开」「亥水离开」
        val sheHuiTailZL = "——人离开家来到社会上：在局中所受之制、所得之生皆减轻，然并非全无；旺者可变弱、弱者可变旺，旺衰由命局定（社会规律 2～4）"
        assertEquals(
            listOf(
                "运干乙即命局年干乙：局中得坐下年支亥之生、克月干己、季令处旺之地$sheHuiTailZL", // 「乙木离开己土变旺」
                "运支亥即命局年支亥：局中受制1次、季令处休之地$sheHuiTailZL", // 「亥水离开卯木变弱」
            ),
            yiHaiZL.sheHuiNotes,
        )
        assertEquals(listOf("1916丙辰：命局之干支来到流年上——流年干丙不在命局、支辰即命局日支辰"), yiHaiZL.liuNianLaiYunNotes.filter { it.startsWith("1916丙辰：") }) // 「丙辰年，辰旺」
        assertEquals(listOf("1916丙辰：流年支辰即命局日支辰：局中受制1次、季令处死之地$sheHuiTailZL"), yiHaiZL.liuNianSheHuiNotes.filter { it.startsWith("1916丙辰：") })
        val jiaXuZL = yZhangZL.yuns.single { it.yunName.startsWith("甲戌") }
        assertEquals("1919-1928", jiaXuZL.yearRange) // 己未年（1919）——引擎以整年计，列于此运
        assertTrue("${jiaXuZL.liuNianZhiNotes}", jiaXuZL.liuNianZhiNotes.contains("1919己未：流年支未与命局年支亥、月支卯成三合木局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）")) // 「未制亥卯」
        assertTrue("${jiaXuZL.liuNianZhiNotes}", jiaXuZL.liuNianZhiNotes.contains("1919己未：流年支未合命局月支卯（卯未合绊·墓地半合·合化木）——两方均减力"))
        // 「鼎盛时期」「破财运」「发财」「统一奉天」「统一东北」——运断吉凶与史事，不判
        // （十一）论格局高低 2 之又例 张作霖 乙亥 己卯 庚辰 丁丑——**（十一）例4 同盘重出**（核对数不另计）：「……取局中辰土、丑土、己土为用。月干己土弱而受制生身力微，
        //   辰、丑为局中最得力的用神。一但受伤必出大凶。月干己土弱而受制，所以张作霖无文化，但是辰、丑印星在局中生身大吉，张作霖必是聪明能干，名镇四方。……
        //   时干丁火被制贵为官命，丁火被制多大就当多大的官。丁火生于卯月旺所以能拥兵百万极乐一时。……此局中忌神财星旺不吉，但是张作霖并非穷命之人，
        //   只是少年时代贫困而矣」——前例未补之条：月干己为坐下卯所克（「弱而受制生身力微」——前出「取……己土为用」之异已解）；辰、丑于甲戌运受伤之条
        assertEquals("月支卯木克月干己土·力大（同性）——地支作用天干，月干己减力", yZhangZL.tongZhuNotes[0]) // 「月干己土弱而受制」
        assertTrue(yZhangZL.geJuNotes[0], yZhangZL.geJuNotes[0].contains("无力之生扶：月干己（虚浮无根（坐下卯不比不生））")) // 「生身力微」
        assertEquals("WANG", yZhangZL.zhiLiDu.first { it.label == "月支卯" }.state.name) // 「忌神财星旺」——月支卯当令、不受制
        assertTrue("${jiaXuZL.yunZhiNotes}", jiaXuZL.yunZhiNotes.contains("运支戌冲命局日支辰（辰戌相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤")) // 「辰……一但受伤必出大凶」
        assertTrue("${jiaXuZL.yunZhiNotes}", jiaXuZL.yunZhiNotes.contains("运支戌与命局时支丑（丑戌）互刑——两方均受伤")) // 「丑……一但受伤必出大凶」
        assertEquals(listOf("1928戊辰：命局之干支来到流年上——流年干戊不在命局、支辰即命局日支辰"), jiaXuZL.liuNianLaiYunNotes.filter { it.startsWith("1928戊辰：") }) // 戊辰年——辰来到流年上（史：张作霖卒于 1928 年，讲义未言）
        assertTrue("${jiaXuZL.liuNianDuiYunNotes}", jiaXuZL.liuNianDuiYunNotes.contains("1928戊辰：流年支辰冲运支戌（辰戌相冲）——受冲两方均减力；运与年相冲，大运之支受伤"))
        // 「无文化」「聪明能干，名镇四方」「贵为官命」「丁火被制多大就当多大的官」「拥兵百万」「少年时代贫困」——格局高低、才性、官阶之应事，不判
        // （十一）论格局高低 2 之又例二 伊通周先生 乙酉 己卯 庚辰 丁丑（1945-03-12 丑时；逆排，乙阴年生男；与张作霖同年月日时、唯年支异——张亥、周酉；
        //   讲义未注格局、未列大运）：「此命局与张作霖命局只差一个字，但是张作霖为东北王，周先生只是企业领导。……某人在书中论道：一、出生地点的五行旺衰不同，
        //   二、先天风水不同，三、天时之差甚远……这三点云博不敢苟同……实际上地域不同的八字中的五行旺衰是相同的。第二点先天风水……以剖腹产的时辰预测是准确的。
        //   第三点天时，如双胞胎……1、张作霖的时支丑土旺于伊通周先生的时支丑土，丑旺制丁火力大自然官大于周。2、……什么样的时代造就什么样的命局。……
        //   张亥水生月令卯木，周酉金克月令卯木。这样可以得出一个结论，张的月令卯木必然旺于周的月令卯木，那么张的时干丁火必然旺于周的丁火，丁火为忌神官星
        //   越旺被制越应吉大，所以张作霖贵为东北王。而周先生丁火弱于张作霖所以格局必低于张作霖为企业领导。张作霖坐下辰土被制弱于周先生，所以张无文化身体黑瘦，
        //   周有文化身高貌美。所以忌神弱而受制应吉的理论是不对的」——身弱·身弱格（扶抑）（丁火为忌神官星——身弱用印比，合）；
        //   两盘对勘：月令卯——张得年支亥之生（增力一、不受制），周为年支酉所冲（减力）——「张的月令卯木必然旺于周」✓；
        //   「周酉金克月令卯木」引擎作卯酉相冲（两方均减力）；「张的时支丑土旺于周」「张作霖坐下辰土被制弱于周」——引擎两盘之时支丑皆不受制、日支辰皆为月支卯所克一次，旺弱之差不辨，待师示
        val zhouYT = chartOf(s("乙"), b("酉"), s("己"), b("卯"), s("庚"), b("辰"), s("丁"), b("丑"), fromYear = 1945, toYear = 1945)
        val yZhouYT = YunBoCalculator.analyze(zhouYT, DaYunCalculator.compute(zhouYT, Gender.MALE), Gender.MALE)
        assertEquals("1945-03-12T01:00", zhouYT.birthDateTime.toString())
        assertEquals("身弱", yZhouYT.wangShuai) // 庚金生于卯月弱
        assertEquals("身弱格（扶抑）", yZhouYT.geJu) // 「丁火为忌神官星」——身弱用印比
        assertEquals("日柱庚辰属甲戌旬——旬空申酉", yZhouYT.xunKongNote)
        assertEquals("卯酉相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（年支酉弱，受伤）", yZhouYT.zhiYong.first { it.pair == "年支酉—月支卯" }.text) // 「周酉金克月令卯木」——引擎作相冲
        assertEquals(0, yZhouYT.zhiLiDu.first { it.label == "月支卯" }.zeng) // 周之月令卯不得生（张得年支亥之生一）
        assertEquals(1, yZhouYT.zhiLiDu.first { it.label == "月支卯" }.zhi) // 且为年支酉所冲（张之月令卯不受制）
        assertEquals(1, yZhangZL.zhiLiDu.first { it.label == "月支卯" }.zeng)
        assertEquals(0, yZhangZL.zhiLiDu.first { it.label == "月支卯" }.zhi)
        assertEquals(0, yZhouYT.zhiLiDu.first { it.label == "时支丑" }.zhi) // 「张的时支丑土旺于周」——引擎两盘时支丑皆不受制，差不辨
        assertEquals(0, yZhangZL.zhiLiDu.first { it.label == "时支丑" }.zhi)
        assertEquals(1, yZhouYT.zhiLiDu.first { it.label == "日支辰" }.zhi) // 「张作霖坐下辰土被制弱于周」——引擎两盘日支辰皆为月支卯所克一次，差不辨
        assertEquals(1, yZhangZL.zhiLiDu.first { it.label == "日支辰" }.zhi)
        assertEquals("时干丁坐时支丑——丁火生丑土，辰丑土之中藏水、泄火（晦火），丁火被坐下丑土晦伤", yZhouYT.huaNotes[1]) // 「丑……制丁火」
        // 「企业领导」「东北王」「无文化身体黑瘦」「有文化身高貌美」——格局高低、才性之应事，不判；「地域不同五行旺衰相同」「无先天风水」「八字的社会性」——通则，不落
        // 第十章四节·十一例5 汪精卫 癸未 丙辰 戊申 丁巳（1883-05-04 巳时；逆排，癸阴年生男；讲义未注格局——文曰「必为从弱格」）：大运「乙卯 甲寅 癸丑 壬子 辛亥 庚戌」；
        //   「戊土日元生于辰月弱，时支巳火生于辰月弱极又被申金绊伤已无力生身，此命局必为从弱格。坐下申金旺泄身有力必为官命，时干丁火生身为忌，汪晚年名节不保，
        //   这与汪的不抗日而求和正相符。汪精卫在乙卯、甲寅运中生巳火贫困不顺，而在癸丑、壬子、辛亥运中制巳火大吉，汪在这些年中一路顺畅，官财二旺。庚戌大运，戌冲辰，
        //   辰土被制申金无生巳火无制必出大凶。甲申年，申离开被制死亡」——旺衰合；格局不合（师从弱格；引擎身弱格（扶抑）：年支未（净受伤一次犹可用）、时干丁（贴日干、
        //   坐下有根、无伤）、时支巳（净受伤一次犹可用）为有力之生扶——师唯论巳「弱极被绊无力」，于未、丁未言，且曰「时干丁火生身为忌」）；运岁之条皆有
        val wangJW = chartOf(s("癸"), b("未"), s("丙"), b("辰"), s("戊"), b("申"), s("丁"), b("巳"), fromYear = 1883, toYear = 1883)
        val yWangJW = YunBoCalculator.analyze(wangJW, DaYunCalculator.compute(wangJW, Gender.MALE), Gender.MALE)
        assertEquals("1883-05-04T09:00", wangJW.birthDateTime.toString())
        assertEquals(listOf("乙卯运", "甲寅运", "癸丑运", "壬子运", "辛亥运", "庚戌运"), yWangJW.yuns.take(6).map { it.yunName })
        assertEquals("日柱戊申属甲辰旬——旬空寅卯", yWangJW.xunKongNote) // 「（寅卯空）」
        assertEquals("身弱", yWangJW.wangShuai) // 「戊土日元生于辰月弱」
        assertEquals("身弱格（扶抑）", yWangJW.geJu) // 师「此命局必为从弱格」——不合
        assertTrue("${yWangJW.zhiYong}", yWangJW.zhiYong.first { it.pair == "日支申—时支巳" }.text.startsWith("巳申合绊（六合·合化水）——两方均减力")) // 「（巳火）被申金绊伤」
        assertEquals(1, yWangJW.zhiLiDu.first { it.label == "时支巳" }.zhi)
        assertEquals(2, yWangJW.zhiLiDu.first { it.label == "日支申" }.zeng) // 「坐下申金旺」——得月支辰之生、得日干戊之生
        assertEquals("日干戊坐日支申——戊土生申金，戊土被坐下申金化泄", yWangJW.huaNotes[1]) // 「泄身」
        assertEquals("时干丁生日干戊——丁火生戊土，时干丁火被日干戊土化泄", yWangJW.ganHuaNotes[1]) // 「时干丁火生身」
        val gengXuJW = yWangJW.yuns.single { it.yunName.startsWith("庚戌") }
        assertEquals("1942-1951", gengXuJW.yearRange) // 甲申年（1944）在其中
        assertTrue("${gengXuJW.yunZhiNotes}", gengXuJW.yunZhiNotes.contains("运支戌冲命局月支辰（辰戌相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤")) // 「戌冲辰，辰土被制」
        assertEquals(listOf("1944甲申：命局之干支来到流年上——流年干甲不在命局、支申即命局日支申"), gengXuJW.liuNianLaiYunNotes.filter { it.startsWith("1944甲申：") }) // 「申离开」
        assertTrue("${gengXuJW.liuNianZhiShengKeNotes}", gengXuJW.liuNianZhiShengKeNotes.contains("1944甲申：流年支申被命局年支未所克——未戌土之中藏火，克金")) // 「被制」
        assertTrue("${gengXuJW.liuNianDuiYunNotes}", gengXuJW.liuNianDuiYunNotes.contains("1944甲申：流年支申被运支戌所克——未戌土之中藏火，克金"))
        assertEquals(
            listOf("1944甲申：流年支申即命局日支申：局中受制1次、得生2次、季令处相之地——人离开家来到社会上：在局中所受之制、所得之生皆减轻，然并非全无；旺者可变弱、弱者可变旺，旺衰由命局定（社会规律 2～4）"),
            gengXuJW.liuNianSheHuiNotes.filter { it.startsWith("1944甲申：") },
        )
        // 「必为官命」「名节不保」「贫困不顺」「一路顺畅」「死亡」——运断吉凶与史事，不判
        // （十一）论格局高低之后半（讲义题「（十一）、论格局高低」——与前半「断大运高级技巧」同号，同为一部；用户示「论格局高低是第十章理论知识的第四节预测技巧的第十一部分」）
        //   之 1「并非所说的用神旺而逢生的格局高，
        //   忌神弱而受制的格局底」——例 上集镇王某 壬子 壬寅 辛卯 庚寅（1972-03-01 寅时；**第八章四例四 同盘重出**；核对数不另计）：「此命从弱。寅木财星旺极又逢生，但此人不富
        //   且婚姻不顺，格局很低。只是因为寅木财星化泄局中的重要用神壬水，财星不起好作用何来之富」——前例未锚之条：寅木得生二次、壬水被寅木旺化
        val wangSz8 = chartOf(s("壬"), b("子"), s("壬"), b("寅"), s("辛"), b("卯"), s("庚"), b("寅"), fromYear = 1972, toYear = 1972)
        val yWangSz8 = YunBoCalculator.analyze(wangSz8, null, Gender.MALE)
        assertEquals("1972-03-01T03:00", wangSz8.birthDateTime.toString())
        assertEquals("日柱辛卯属甲申旬——旬空午未", yWangSz8.xunKongNote) // 「（午未空）」
        assertEquals("身弱", yWangSz8.wangShuai) // 「此命从弱」
        assertEquals("从弱格·从财、从食伤（从儿）", yWangSz8.geJu) // 从弱格——财三字、食伤三字并称
        assertEquals(2, yWangSz8.zhiLiDu.first { it.label == "月支寅" }.zeng) // 「寅木财星旺极又逢生」——得年支子、月干壬之生
        assertEquals("年支子水生月支寅木·力大（同性相生力大）", yWangSz8.zhiYong.first { it.pair == "年支子—月支寅" }.text)
        assertEquals("月干壬坐月支寅——壬水生寅木，寅木当令旺，壬水被寅木旺化", yWangSz8.huaNotes[0]) // 「寅木财星化泄局中的重要用神壬水」
        // 「此人不富且婚姻不顺，格局很低」——格局高低之法（师曰「有病方为贵」「财星不起好作用何来之富」），通则未授细则，不判
        // （十一）论格局高低 1 之例2 上集镇张某 壬子 壬子 庚寅 己卯（1972-12-25 卯时；讲义未标乾坤、未列大运，据「妻子」以男命锚之；与八章四例一「上集镇张某」
        //   癸未 戊午 丙辰 庚寅 同名异盘）：「此命亦是从弱格。局中寅木财星旺又逢生，但此人不为富，收入一般。但婚姻美满，妻子漂亮能力一般。实际此人以开出租车为生，
        //   妻子为人打工，收入平常而已」——旺衰、格局合；「不为富」「婚姻美满」「开出租车」——格局高低、六亲与职业之应事，不判
        val zhangSJ = chartOf(s("壬"), b("子"), s("壬"), b("子"), s("庚"), b("寅"), s("己"), b("卯"), fromYear = 1972, toYear = 1973)
        val yZhangSJ = YunBoCalculator.analyze(zhangSJ, DaYunCalculator.compute(zhangSJ, Gender.MALE), Gender.MALE)
        assertEquals("1972-12-25T05:00", zhangSJ.birthDateTime.toString())
        assertEquals("日柱庚寅属甲申旬——旬空午未", yZhangSJ.xunKongNote) // 「（午未空）」
        assertEquals("身弱", yZhangSJ.wangShuai) // 「从弱格」
        assertEquals("从弱格·从食伤（从儿）", yZhangSJ.geJu) // 食伤四字、财二字——从其旺者
        assertTrue(yZhangSJ.geJuNotes[0], yZhangSJ.geJuNotes[0].contains("日元弱而无有力之生扶——时干己（虚浮无根（坐下卯不比不生））")) // 时干己（印）虚浮无根
        assertEquals("月支子水生日支寅木·力大（同性相生力大）", yZhangSJ.zhiYong.first { it.pair == "月支子—日支寅" }.text) // 「寅木财星……逢生」
        assertEquals(1, yZhangSJ.zhiLiDu.first { it.label == "日支寅" }.zeng)
        assertEquals("XIANG", yZhangSJ.zhiLiDu.first { it.label == "日支寅" }.state.name) // 「寅木财星旺」——季令处相之地
        assertEquals("日干庚金克日支寅木·力大（同性）——天干作用地支，日支寅减力", yZhangSJ.tongZhuNotes[0]) // 日干庚克坐下寅——财星受克一次
        // 「此人不为富，收入一般」「婚姻美满，妻子漂亮能力一般」「开出租车为生」——格局高低、六亲、职业之应事，不判
        // （十一）论格局高低 2「实际上忌神旺而受制重的格局高，用神弱受制重的格局底」之例（乾 戊申 癸亥 丁亥 壬寅——1968-11-13 寅时；顺排，戊阳年生男；
        //   讲义未注格局；出自《新伯乐资讯》2007 年第 20 期）：「丁火生于亥月弱，时支寅木旺化官为用，身弱用印。局中官杀为忌旺被制大吉。此人为亿万富豪，
        //   地产界的精英，名车别墅应有尽有」——旺衰、格局合；「亿万富豪」——格局高低之应事，不判
        val fuHao = chartOf(s("戊"), b("申"), s("癸"), b("亥"), s("丁"), b("亥"), s("壬"), b("寅"), fromYear = 1968, toYear = 1968)
        val yFuHao = YunBoCalculator.analyze(fuHao, DaYunCalculator.compute(fuHao, Gender.MALE), Gender.MALE)
        assertEquals("1968-11-13T03:00", fuHao.birthDateTime.toString())
        assertEquals("日柱丁亥属甲申旬——旬空午未", yFuHao.xunKongNote) // 「（午未空）」
        assertEquals("身弱", yFuHao.wangShuai) // 「丁火生于亥月弱」
        assertEquals("身弱格（扶抑）", yFuHao.geJu) // 「身弱用印」
        assertTrue(yFuHao.geJuNotes[0], yFuHao.geJuNotes[0].contains("日元弱而犹有力之生扶——时支寅（生扶、无伤）；弱而扶得起——身弱格（扶抑格）"))
        assertEquals(2, yFuHao.zhiLiDu.first { it.label == "时支寅" }.zeng) // 「时支寅木旺」——寅亥合绊增力、时干壬生之
        assertTrue("${yFuHao.zhiYong}", yFuHao.zhiYong.first { it.pair == "日支亥—时支寅" }.text.startsWith("寅亥合绊（六合·合化木）——日支亥减力、时支寅增力")) // 「化官」
        assertEquals("时干壬坐时支寅——壬水生寅木，壬水被坐下寅木化泄", yFuHao.huaNotes[1]) // 时干官星泄于坐下之印
        assertEquals("年支申金生月支亥水·力小（异性相生力小）", yFuHao.zhiYong.first { it.pair == "年支申—月支亥" }.text) // 「官杀……旺」——月支亥得生
        assertTrue("${yFuHao.ganGuanXi[0].actions}", yFuHao.ganGuanXi[0].actions.contains("戊癸相合·合化火（五十之合）——命局相邻二干不以化论，相合为互绊")) // 月干七杀为年干所合绊
        assertTrue("${yFuHao.ganGuanXi[2].actions}", yFuHao.ganGuanXi[2].actions.contains("丁壬相合·合化木（四九之合）——命局相邻二干不以化论，相合为互绊")) // 时干官星与日干合绊
        // 「局中官杀为忌旺被制大吉」「亿万富豪」「地产界的精英」——格局高低之应事，不判
        // （十一）论格局高低 3「被制住的忌神部分当用神论，即制住多大的忌神当多大的官」（「比如一只猛虎被制被我用，又如一只猫被制又能有多大力量」）之例
        //   光绪皇帝 辛未 丙申 丁亥 壬寅（1871-08-14 寅时；逆排，辛阴年生男）：大运「乙未 甲午 癸巳 壬辰」；「丁火日元生于申月弱，年支未土、月干丙火、
        //   时支寅木帮身为用，身弱不从。局中壬水、亥水官星为忌生于申月旺但被时支寅木泄大吉，旺官被印化必为至高无上。如果没有旺官被化不会成为无上至尊。
        //   所以忌神弱而受制格局高在很大程度上误导了很多易学爱好者」——旺衰、格局合（「年支未土……帮身」——引擎以年支未为食神、不入生扶（未戌之于丙丁
        //   唯日支入生扶之基线），月干丙虚浮无根——一节之异，不碍局）；「至高无上」「无上至尊」——格局高低之应事，不判
        val guangXu = chartOf(s("辛"), b("未"), s("丙"), b("申"), s("丁"), b("亥"), s("壬"), b("寅"), fromYear = 1871, toYear = 1871)
        val yGuangXu = YunBoCalculator.analyze(guangXu, DaYunCalculator.compute(guangXu, Gender.MALE), Gender.MALE)
        assertEquals("1871-08-14T03:00", guangXu.birthDateTime.toString())
        assertEquals(listOf("乙未运", "甲午运", "癸巳运", "壬辰运"), yGuangXu.yuns.take(4).map { it.yunName })
        assertEquals("日柱丁亥属甲申旬——旬空午未", yGuangXu.xunKongNote) // 「（午未空）」
        assertEquals(listOf("年支未虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"), yGuangXu.kongWangNotes)
        assertEquals("身弱", yGuangXu.wangShuai) // 「丁火日元生于申月弱」
        assertEquals("身弱格（扶抑）", yGuangXu.geJu) // 「身弱不从」「（身弱用印比）」
        assertTrue(yGuangXu.geJuNotes[0], yGuangXu.geJuNotes[0].contains("日元弱而犹有力之生扶——时支寅（生扶、无伤）；无力之生扶：月干丙（虚浮无根（坐下申不比不生））"))
        assertEquals("月支申金生日支亥水·力小（异性相生力小）", yGuangXu.zhiYong.first { it.pair == "月支申—日支亥" }.text) // 「亥水官星……生于申月旺」
        assertEquals("XIANG", yGuangXu.zhiLiDu.first { it.label == "日支亥" }.state.name)
        assertEquals("时干壬坐时支寅——壬水生寅木，壬水被坐下寅木化泄", yGuangXu.huaNotes[0]) // 「壬水……被时支寅木泄」
        assertTrue("${yGuangXu.zhiYong}", yGuangXu.zhiYong.first { it.pair == "日支亥—时支寅" }.text.startsWith("寅亥合绊（六合·合化木）——日支亥减力、时支寅增力")) // 「亥水……被时支寅木泄」
        assertEquals(2, yGuangXu.zhiLiDu.first { it.label == "时支寅" }.zeng) // 印星得官星之生（寅亥合绊增力、时干壬生之）——「旺官被印化」
        // 「年支未土……帮身为用」——引擎以年支未为食神（未戌之于丙丁唯日支入生扶之基线），一节之异；「至高无上」「无上至尊」——格局高低之应事，不判
        // （十一）论格局高低 3 之又例 长山乡荣某 乙巳 己丑 己卯 己巳（1966-01-20 巳时；据讲义大运「戊子 丁亥 丙戌 乙酉 甲申」逆排——乙阴年逆排为男；
        //   **第十章二节三例二 同盘重出**；核对数不另计）：「己土日元生于丑月弱，日支卯木克身。己土日元弱，时支巳火泄卯木生时干己土比肩帮身为用。
        //   局中卯坐下被制吉命主有官，卯木不旺命主为官不大。丙戌大运，戌土合绊局中卯木，己卯年，戌卯正合官星被制此年提升小主任。
        //   乙酉大运，癸未年，未土合绊卯木官星大吉，卯木官星不回头合绊未土，此年又提升卫生院副院长」——旺衰、格局合；运岁之条皆有（前例未锚）
        val rongSJ = chartOf(s("乙"), b("巳"), s("己"), b("丑"), s("己"), b("卯"), s("己"), b("巳"), fromYear = 1965, toYear = 1966)
        val yRongSJ = YunBoCalculator.analyze(rongSJ, DaYunCalculator.compute(rongSJ, Gender.MALE), Gender.MALE)
        assertEquals("1966-01-20T09:00", rongSJ.birthDateTime.toString())
        assertEquals(listOf("戊子运", "丁亥运", "丙戌运", "乙酉运", "甲申运"), yRongSJ.yuns.take(5).map { it.yunName })
        assertEquals("身弱", yRongSJ.wangShuai) // 「己土日元生于丑月弱」
        assertEquals("身弱格（扶抑）", yRongSJ.geJu) // 「（身弱用印比）」
        assertEquals("日支卯木克日干己土·力大（同性）——地支作用天干，日干己减力", yRongSJ.tongZhuNotes[0]) // 「日支卯木克身」
        assertEquals("日支卯木生时支巳火·力大（同性相生力大）", yRongSJ.zhiYong.first { it.pair == "日支卯—时支巳" }.text) // 「时支巳火泄卯木」「卯坐下被制」
        assertEquals("时支巳生时干己——巳火生己土，时支巳火被时干己土化泄", yRongSJ.huaNotes[1]) // 「生时干己土比肩帮身为用」
        assertEquals("QIU", yRongSJ.zhiLiDu.first { it.label == "日支卯" }.state.name) // 「卯木不旺」——季令处囚之地、泄于时支巳
        val bingXuRong = yRongSJ.yuns.single { it.yunName.startsWith("丙戌") }
        assertEquals("1990-1999", bingXuRong.yearRange) // 己卯年（1999）在其中
        assertTrue("${bingXuRong.yunZhiNotes}", bingXuRong.yunZhiNotes.contains("运支戌合命局日支卯（卯戌合绊·六合·合化火）——两方均减力")) // 「戌土合绊局中卯木」
        assertEquals(listOf("1999己卯：命局之干支来到流年上——流年干己即命局月干己、日干己、时干己、支卯即命局日支卯"), bingXuRong.liuNianLaiYunNotes.filter { it.startsWith("1999己卯：") })
        assertEquals(listOf("1999己卯：流年支卯合运支戌（卯戌合绊·六合·合化火）——两方均减力"), bingXuRong.liuNianDuiYunNotes.filter { it.startsWith("1999己卯：") && it.contains("合运支戌") }) // 「戌卯正合官星被制」
        val yiYouRong = yRongSJ.yuns.single { it.yunName.startsWith("乙酉") }
        assertEquals("2000-2009", yiYouRong.yearRange) // 癸未年（2003）在其中
        assertEquals("运支酉虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", yiYouRong.yunKongNote)
        assertEquals(listOf("2003癸未：流年支未合命局日支卯（卯未合绊·墓地半合·合化木）——两方均减力"), yiYouRong.liuNianZhiNotes.filter { it.startsWith("2003癸未：") && it.contains("日支卯") }) // 「未土合绊卯木官星大吉」
        // 「卯木官星不回头合绊未土」——命局不作用大运流年（第二节·三）：引擎唯列流年支未合命局日支卯，不列其反向；「命主有官」「为官不大」「提升小主任」「提升卫生院副院长」——应事，不判
        // （十一）论格局高低 4「忌神（用神）起多大用神作用就应吉多大，如毛泽东八字」之例 刘中堂命造 甲子 丙寅 己丑 甲子（1504-02-22 子时——古命，唯取同柱；
        //   **第八章四例三 同盘重出**；讲义此标「（身弱格）」——前出标「从弱格」；核对数不另计）：「此命身弱，局中官旺有印化而生身，此命为高官，
        //   局中寅旺生丙火有力，寅启作用大为官必大。（这是《滴天髓》上记载的刘中堂的命造。相当于现代的总理。」——旺衰、格局合；「寅启作用大」——寅当令、得年支子之生
        val liuZT = chartOf(s("甲"), b("子"), s("丙"), b("寅"), s("己"), b("丑"), s("甲"), b("子"), fromYear = 1504, toYear = 1504)
        val yLiuZT = YunBoCalculator.analyze(liuZT, null, Gender.MALE)
        assertEquals("1504-02-22T00:00", liuZT.birthDateTime.toString())
        assertEquals("日柱己丑属甲申旬——旬空午未", yLiuZT.xunKongNote) // 「（午未空）」
        assertEquals("身弱", yLiuZT.wangShuai) // 「此命身弱」
        assertEquals("身弱格（扶抑）", yLiuZT.geJu) // 「（身弱格）」
        assertTrue(yLiuZT.geJuNotes[0], yLiuZT.geJuNotes[0].contains("日元弱而犹有力之生扶——月干丙（贴日干、坐下有根、无伤——有力）")) // 「局中官旺有印化而生身」
        assertEquals("月干丙生日干己——丙火生己土，月干丙火被日干己土化泄", yLiuZT.ganHuaNotes[1]) // 印生身
        assertEquals("月支寅生月干丙——寅木生丙火，月支寅木被月干丙火化泄", yLiuZT.huaNotes[1]) // 「局中寅旺生丙火有力」
        assertEquals(1, yLiuZT.zhiLiDu.first { it.label == "月支寅" }.zeng) // 「寅旺」——当令、得年支子之生
        assertEquals(0, yLiuZT.zhiLiDu.first { it.label == "月支寅" }.zhi)
        assertEquals("WANG", yLiuZT.zhiLiDu.first { it.label == "月支寅" }.state.name)
        // 「寅启作用大为官必大」「此命为高官」「相当于现代的总理」——格局高低之应事，不判；毛泽东八字讲义未附
        // 〔讲义重出本条（2026-12-25）：题去「，如毛泽东八字」，末句作「（这是《滴天髓》上记载的刘中堂的命造）」——括号已闭、
        //   去「相当于现代的总理」；四柱、括注、断语馀文同——判法无改〕
        // （十一）论格局高低 6「局中伤、食为用力大或为忌旺被制重的格局高，如蒋介石，康熙，冯玉祥等」之例 冯玉祥命造 壬午 庚戌 己酉 庚午——
        //   **第六章·8 之例 同盘重出**（核对数不另计）：「局中伤食被制已经担不起命局用神之力，己土日元必从旺。从旺用印比，伤被制，局中无官必为官命，
        //   局中伤旺被制吉格局必高。有的书中认为冯玉祥的命局为身旺用伤是不对的。」——较前出：名去「例：」，首段同，次段「旺伤被制」作「伤被制」、
        //   增「局中伤旺被制吉格局必高」，「为身旺用伤是不对的」后「如果是身旺用伤……有边缘性」诸句不载；身旺、从强格·从比同前；
        //   **注修一处**：原注「食伤日支酉泄身为用——从强用伤食」与师「从旺用印比，伤被制」相抵，改注「食伤日支酉（二次受制）——已担不起用神之力，
        //   不以伤食为用」（规则测试见 YunBoCalculatorTest「第十章四节十一之六」）
        val fengYuXiang = chartOf(s("壬"), b("午"), s("庚"), b("戌"), s("己"), b("酉"), s("庚"), b("午"), fromYear = 1882, toYear = 1882)
        val yFengYuXiang = YunBoCalculator.analyze(fengYuXiang, null, Gender.MALE)
        assertEquals("1882-11-06T11:00", fengYuXiang.birthDateTime.toString()) // 午时——与史实（1882 年 11 月 6 日）合
        assertEquals("日柱己酉属甲辰旬——旬空寅卯", yFengYuXiang.xunKongNote) // 「（寅卯空）」——局中无空亡之支
        assertTrue("${yFengYuXiang.kongWangNotes}", yFengYuXiang.kongWangNotes.isEmpty())
        assertEquals("身旺", yFengYuXiang.wangShuai) // 「己土日元必从旺」
        assertEquals("从强格·从比", yFengYuXiang.geJu) // 「（从旺格）」
        assertEquals("正财", tenGodOfStem(fengYuXiang.dayPillar.stem, fengYuXiang.yearPillar.stem).chinese) // 「才」
        assertEquals("伤官", tenGodOfStem(fengYuXiang.dayPillar.stem, fengYuXiang.monthPillar.stem).chinese) // 「伤」
        assertEquals("伤官", tenGodOfStem(fengYuXiang.dayPillar.stem, fengYuXiang.hourPillar.stem).chinese) // 「伤」
        assertEquals("食神", tenGodOfBranch(fengYuXiang.dayPillar.stem, fengYuXiang.dayPillar.branch).chinese)
        // 「局中伤食被制」——伤食三字皆受制：月干庚（月支戌克之，同柱）、日支酉（月支戌克、时支午克——二次受制）、时干庚（时支午克之，同柱）
        assertTrue("${yFengYuXiang.tongZhuNotes}", yFengYuXiang.tongZhuNotes.contains("月支戌克月干庚——未戌土之中藏火，克金·力大（同性）"))
        assertTrue("${yFengYuXiang.tongZhuNotes}", yFengYuXiang.tongZhuNotes.contains("时支午火克时干庚金·力大（同性）——地支作用天干，时干庚减力"))
        assertEquals("月支戌土克日支酉金·力小（异性相克力小）——未戌土之中藏火，克金", yFengYuXiang.zhiYong.first { it.pair == "月支戌—日支酉" }.text)
        assertEquals("时支午火克日支酉金·力小（异性相克力小）", yFengYuXiang.zhiYong.first { it.pair == "时支午—日支酉" }.text)
        assertEquals("二次受制", yFengYuXiang.zhiLiDu.first { it.label == "日支酉" }.zhiZhi)
        // 「从旺用印比」——生扶三字（年支午、月支戌、时支午）；注不曰「从强用伤食」
        assertTrue("${yFengYuXiang.geJuNotes}", yFengYuXiang.geJuNotes[0].contains("生扶3字（年支午、月支戌、时支午），财官皆无力——年干壬；食伤日支酉（二次受制）——已担不起用神之力，不以伤食为用"))
        assertTrue("${yFengYuXiang.geJuNotes}", !yFengYuXiang.geJuNotes[0].contains("从强用伤食"))
        assertEquals("用神为印枭、比劫，忌神为财、官（与上方用神忌神之读同，以从格为准）", yFengYuXiang.geJuNotes[1].substringBefore("；"))
        // 「局中伤旺被制吉」——从旺格伤食泄身为忌：用忌之列
        assertEquals("财·官·伤（抑制日元）：年干壬（正财）、月干庚（伤官）、日支酉（食神）、时干庚（伤官）", yFengYuXiang.yongShenNotes.first { it.startsWith("财·官·伤（抑制日元）") })
        // 「局中无官」
        assertTrue("${yFengYuXiang.queShiNotes}", yFengYuXiang.queShiNotes.contains("局中无官杀（木）：无木克土（比劫：月支戌）；无木泄水（财：年干壬）；无木生火（印枭：年支午、时支午）"))
        // 「必为官命」「格局必高」——格局高低、应事之法，细则未授，不判；蒋介石（第二节例二之盘已录）、康熙（讲义未附）——本条未重出其断
        // （十一）论格局高低 8「用神旺有一定限度，过旺者为物极必反，格局反而不高」之例 天生哑子 戊申 庚申 庚申 甲申——**第七章九例 同盘重出**（核对数不另计）：
        //   「此命局为从旺，局中庚金旺极，无伤食来泄反而不吉，伤食为口才，金主肺故为哑子。」——较前出摘其要、去时干甲木诸句；十神、四柱、括注同；
        //   通则重出：「人与万事万物一样，弱可扶，强可抑，弱极或旺极必从，但是凡事有度。」（去「否则为以卵击石」）；
        //   **注增一条**：从强格而日主之五行当令满亢乘之数、局中无食伤来泄者，记「用神旺极，物极必反」（规则测试见 YunBoCalculatorTest「第七章九」）
        val yaZi = chartOf(s("戊"), b("申"), s("庚"), b("申"), s("庚"), b("申"), s("甲"), b("申"), fromYear = 1968, toYear = 1968)
        val yYaZi = YunBoCalculator.analyze(yaZi, null, Gender.MALE)
        assertEquals("1968-08-18T15:00", yaZi.birthDateTime.toString()) // 申时（反推同柱之时）
        assertEquals("日柱庚申属甲寅旬——旬空子丑", yYaZi.xunKongNote) // 「（子丑空）」——局中无空亡之支
        assertTrue("${yYaZi.kongWangNotes}", yYaZi.kongWangNotes.isEmpty())
        assertEquals("身旺", yYaZi.wangShuai)
        assertEquals("从强格·从比", yYaZi.geJu) // 「此命局为从旺」「（从旺格）」
        assertEquals("偏印", tenGodOfStem(yaZi.dayPillar.stem, yaZi.yearPillar.stem).chinese) // 「枭」
        assertEquals("比肩", tenGodOfStem(yaZi.dayPillar.stem, yaZi.monthPillar.stem).chinese) // 「比」
        assertEquals("偏财", tenGodOfStem(yaZi.dayPillar.stem, yaZi.hourPillar.stem).chinese) // 「才」
        // 「局中庚金旺极」——金六字当令：亢乘·金旺无火·亢极易折
        assertEquals(6, yYaZi.wuXing.items.first { it.element == Element.METAL }.count)
        assertEquals(listOf("亢乘·金旺无火·亢极易折"), yYaZi.wuXing.shiHeng.map { "${it.type.chinese}·${it.phrase}" })
        // 「无伤食来泄」——局中无食伤（水）
        assertTrue("${yYaZi.queShiNotes}", yYaZi.queShiNotes.contains("局中无食伤（水）：无水克火（官杀亦不在局中）；无水泄金（比劫：年支申、月干庚、月支申、日支申、时支申）；无水生木（财：时干甲）"))
        assertTrue("${yYaZi.geJuNotes}", yYaZi.geJuNotes[1].endsWith("从比主富，主人富甲一方。惟金当令而6字、局中无食伤来泄——用神旺极，物极必反（第七章·九「局中庚金用神旺极，无伤食来泄反而不吉」、第十章四节·（十一）8「用神旺有一定限度，过旺者为物极必反，格局反而不高」）——格局高低不判。"))
        // 「反而不吉」「格局反而不高」「故为哑子」——格局高低、应事与取象（伤食为口才、金主肺），不判
        // （十一）论格局高低 8「用神旺有一定限度，过旺者为物极必反，格局反而不高」之又例 坤 丁巳 乙巳 庚午 丙戌——**新盘**（讲义未附生辰；丁巳年唯 1977，
        //   同柱之时 1977-05-13 戌时；顺排，丁阴年生女）：「此命从官格，按常理局中无印应该有文凭，局中官杀旺应该有好工作为官。但此人无文凭小学毕业，
        //   12 岁就开始打工，现在经商，开两个店铺，财运好。局中官过旺反而无官（物极必反），局中无印泄官反而不吉，所以无文凭。局中官旺财弱，财弱不生官财上反吉为富。」
        val kunCongGuan = chartOf(s("丁"), b("巳"), s("乙"), b("巳"), s("庚"), b("午"), s("丙"), b("戌"), fromYear = 1977, toYear = 1977)
        val yKunCongGuan = YunBoCalculator.analyze(kunCongGuan, DaYunCalculator.compute(kunCongGuan, Gender.FEMALE), Gender.FEMALE)
        assertEquals("1977-05-13T19:00", kunCongGuan.birthDateTime.toString()) // 戌时
        assertEquals(listOf("丙午运", "丁未运", "戊申运", "己酉运", "庚戌运"), yKunCongGuan.yuns.take(5).map { it.yunName }) // 顺排——丁（阴年）生女
        assertEquals("日柱庚午属甲子旬——旬空戌亥（局中时支戌空亡）", yKunCongGuan.xunKongNote) // 「（戌亥空）」
        assertEquals("时支戌空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）", yKunCongGuan.kongWangNotes[0]) // 「局中无印」——时支戌（偏印）空亡
        assertEquals("身弱", yKunCongGuan.wangShuai)
        assertEquals("从弱格·从官杀", yKunCongGuan.geJu) // 「此命从官格」「（从官格）」
        assertEquals("正官", tenGodOfStem(kunCongGuan.dayPillar.stem, kunCongGuan.yearPillar.stem).chinese) // 「官」
        assertEquals("正财", tenGodOfStem(kunCongGuan.dayPillar.stem, kunCongGuan.monthPillar.stem).chinese) // 「财」
        assertEquals("七杀", tenGodOfStem(kunCongGuan.dayPillar.stem, kunCongGuan.hourPillar.stem).chinese) // 「杀」
        assertEquals("偏印", tenGodOfBranch(kunCongGuan.dayPillar.stem, kunCongGuan.hourPillar.branch).chinese) // 时支戌——空亡
        // 「局中官杀旺」「局中官过旺」——官杀五字当令（年干丁、年支巳、月支巳、日支午、时干丙）：火五字——亢乘·火旺无水·亢极易折
        assertTrue(
            "${yKunCongGuan.geJuNotes}",
            yKunCongGuan.geJuNotes[0].endsWith("局中无印比之字；克泄耗：从官杀（官杀）5字、从财（财）1字、从食伤（食伤）0字——从其旺者：从弱格·从官杀。"),
        )
        assertEquals(5, yKunCongGuan.wuXing.items.first { it.element == Element.FIRE }.count)
        assertTrue("${yKunCongGuan.wuXing.shiHeng}", yKunCongGuan.wuXing.shiHeng.any { it.phrase == "火旺无水·亢极易折" })
        // 「局中无印泄官」——印枭之列空（时支戌另列：空亡、未戌不生金）
        assertEquals("印枭·比劫（扶持日元）：局中无", yKunCongGuan.yongShenNotes.first { it.startsWith("印枭·比劫") })
        // 从弱格注自此缀「物极必反」之条（规则测试见 YunBoCalculatorTest「第十章四节十一之八」）
        assertTrue(
            "${yKunCongGuan.geJuNotes}",
            yKunCongGuan.geJuNotes[1].endsWith(
                "食伤制官杀而支中再现，必为凶。惟官杀之火当令而5字、局中无印来泄——用神（官杀）旺极，物极必反（第十章四节·（十一）8「用神旺有一定限度，" +
                    "过旺者为物极必反，格局反而不高」；同节之例 坤 丁巳 乙巳 庚午 丙戌「局中官过旺反而无官（物极必反），局中无印泄官反而不吉」）——格局高低不判。",
            ),
        )
        // 「局中官旺财弱」——月干乙（正财）被坐下巳火旺化、生年干丁而泄、与日干庚相合互绊（「财弱不生官」）
        assertEquals("月干乙坐月支巳——乙木生巳火，巳火当令旺，乙木被巳火旺化", yKunCongGuan.huaNotes[0])
        assertEquals("月干乙生年干丁——乙木生丁火，月干乙木被年干丁火化泄", yKunCongGuan.ganHuaNotes[0])
        assertEquals(listOf("乙庚相合·合化金（二七之合）——命局相邻二干不以化论，相合为互绊", "庚克乙·力小（异性相克力小）"), yKunCongGuan.ganGuanXi[1].actions)
        // 「反而无官」「反而不吉」「无文凭」「财上反吉为富」「12 岁打工」「开两个店铺」——格局高低、应事与应期之法，不判
        run {
            val old = YongShenCalculator.analyze(kunCongGuan)
            val strength = StrengthEngine.analyze(kunCongGuan)
            val teShu = TeShuGeJuCalculator.analyze(kunCongGuan)
            val jb = JinBiaoCalculator.analyze(kunCongGuan, null, Gender.FEMALE)
            println("[云博第十章四节十一·论格局高低 8 之又例 坤] ${kunCongGuan.birthDateTime} ${kunCongGuan.fullBazi}｜云博：${yKunCongGuan.wangShuai}｜${yKunCongGuan.geJu}｜${yKunCongGuan.xunKongNote}")
            println(
                "[云博第十章四节十一·论格局高低 8 之又例 坤·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // （十一）论格局高低 8「用神旺有一定限度，过旺者为物极必反，格局反而不高」之又例二 坤 癸亥 甲子 丙寅 己丑——**新盘**（讲义未附生辰；癸亥年子月之丙寅日
        //   见于 1864-01-02、1923-12-19，据「高中毕业为人打工」取 1923——生年待师核；顺排，癸阴年生女）：「此命局身弱，按常理局中印旺化官为用，命主应有高文凭为官为富，
        //   最起码有个好工作。但命主仅为高中毕业为人打工，收入一般。此人之母个高漂亮能干。文凭不高的原因为局中印星过旺反而格局不高，我断此人之夫必能干为官。」
        val yinWang = chartOf(s("癸"), b("亥"), s("甲"), b("子"), s("丙"), b("寅"), s("己"), b("丑"), fromYear = 1923, toYear = 1924)
        val yYinWang = YunBoCalculator.analyze(yinWang, DaYunCalculator.compute(yinWang, Gender.FEMALE), Gender.FEMALE)
        assertEquals("1923-12-19T01:00", yinWang.birthDateTime.toString()) // 丑时
        assertEquals(listOf("乙丑运", "丙寅运", "丁卯运", "戊辰运", "己巳运"), yYinWang.yuns.take(5).map { it.yunName }) // 顺排——癸（阴年）生女
        assertEquals("日柱丙寅属甲子旬——旬空戌亥", yYinWang.xunKongNote) // 「（戌亥空）」
        assertEquals(listOf("年支亥虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"), yYinWang.kongWangNotes)
        assertEquals("身弱", yYinWang.wangShuai) // 「此命局身弱」
        assertEquals("身弱格（扶抑）", yYinWang.geJu) // 「（身弱格）」
        assertEquals("正官", tenGodOfStem(yinWang.dayPillar.stem, yinWang.yearPillar.stem).chinese) // 「官」
        assertEquals("偏印", tenGodOfStem(yinWang.dayPillar.stem, yinWang.monthPillar.stem).chinese) // 「枭」
        assertEquals("伤官", tenGodOfStem(yinWang.dayPillar.stem, yinWang.hourPillar.stem).chinese) // 「伤」
        // 「局中印旺化官为用」——官杀三字当令（年干癸、年支亥、月支子），其力生于印；印生身
        assertEquals(3, yYinWang.wuXing.items.first { it.element == Element.WATER }.count)
        assertEquals("年干癸生月干甲——癸水生甲木，年干癸水被月干甲木化泄", yYinWang.ganHuaNotes[0])
        assertEquals("月干甲生日干丙——甲木生丙火，月干甲木被日干丙火化泄", yYinWang.ganHuaNotes[1])
        assertEquals(listOf("月支子生月干甲——子水生甲木，月支子水被月干甲木化泄", "日支寅生日干丙——寅木生丙火，日支寅木被日干丙火化泄"), yYinWang.huaNotes)
        assertEquals("月支子水生日支寅木·力大（同性相生力大）", yYinWang.zhiYong.first { it.pair == "月支子—日支寅" }.text)
        assertTrue("${yYinWang.yongShenNotes}", yYinWang.yongShenNotes.contains("印枭·比劫（扶持日元）：月干甲（偏印）、日支寅（偏印）"))
        assertTrue(
            "${yYinWang.geJuNotes}",
            yYinWang.geJuNotes[0].endsWith("日元弱而犹有力之生扶——月干甲（贴日干、坐下有根、无伤——有力）、日支寅（生扶、无伤）；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"),
        )
        // 「局中印星过旺反而格局不高」——印二字皆得官之生；引擎「物极必反」之注以亢乘（一行当令满五字）为度，此局木止二字、不注（「过旺」之度待师示）
        assertEquals(2, yYinWang.wuXing.items.first { it.element == Element.WOOD }.count)
        assertTrue("${yYinWang.geJuNotes}", yYinWang.geJuNotes.none { it.contains("物极必反") })
        // 「高文凭为官为富」「好工作」「高中毕业」「为人打工」「收入一般」「母个高漂亮能干」「夫必能干为官」——六亲取象与应事之法，不判
        run {
            val old = YongShenCalculator.analyze(yinWang)
            val strength = StrengthEngine.analyze(yinWang)
            val teShu = TeShuGeJuCalculator.analyze(yinWang)
            val jb = JinBiaoCalculator.analyze(yinWang, null, Gender.FEMALE)
            println("[云博第十章四节十一·论格局高低 8 之又例二 坤] ${yinWang.birthDateTime} ${yinWang.fullBazi}｜云博：${yYinWang.wangShuai}｜${yYinWang.geJu}｜${yYinWang.xunKongNote}")
            println(
                "[云博第十章四节十一·论格局高低 8 之又例二 坤·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // （十一）论格局高低 9「忌神贴身受制，格局未必低。」之例 李嘉诚先生命造 戊辰 戊午 甲申 甲子——**新盘**（选自《算命一百法》；讲义未附生辰；戊辰年午月之甲申日
        //   见于 1868-06-27、1928-06-13，据「造就一代富翁」取 1928——生年待师核；顺排，戊阳年生男）：「月令午空以年支辰土为令，甲木日元生于辰年弱，幸好时支子水化日支申金
        //   生甲木为用，属身弱用印比。局中偏财旺被制必富，杀旺被化事业必大。运行一路生助旺水之运造就一代富翁，闻名天下。」——「格局高低还有更高的层次，
        //   云博将保留在弟子班及弟子函授班中，聪明的易友在实践中一定能悟出。」
        val liJiaCheng = chartOf(s("戊"), b("辰"), s("戊"), b("午"), s("甲"), b("申"), s("甲"), b("子"), fromYear = 1928, toYear = 1928)
        val yLiJiaCheng = YunBoCalculator.analyze(liJiaCheng, DaYunCalculator.compute(liJiaCheng, Gender.MALE), Gender.MALE)
        assertEquals("1928-06-13T00:00", liJiaCheng.birthDateTime.toString()) // 子时
        assertEquals(listOf("己未运", "庚申运", "辛酉运", "壬戌运", "癸亥运", "甲子运", "乙丑运", "丙寅运"), yLiJiaCheng.yuns.take(8).map { it.yunName }) // 顺排——戊（阳年）生男
        assertEquals("日柱甲申属甲申旬——旬空午未（局中月支午空亡）——月令午空亡，以年支辰为令", yLiJiaCheng.xunKongNote) // 「（午未空）」「月令午空以年支辰土为令」
        assertEquals("身弱", yLiJiaCheng.wangShuai) // 「甲木日元生于辰年弱」
        assertEquals("身弱格（扶抑）", yLiJiaCheng.geJu) // 「（身弱格）」「属身弱用印比」
        assertEquals("偏财", tenGodOfStem(liJiaCheng.dayPillar.stem, liJiaCheng.yearPillar.stem).chinese) // 「才」
        assertEquals("偏财", tenGodOfStem(liJiaCheng.dayPillar.stem, liJiaCheng.monthPillar.stem).chinese) // 「才」
        assertEquals("比肩", tenGodOfStem(liJiaCheng.dayPillar.stem, liJiaCheng.hourPillar.stem).chinese) // 「比」
        assertEquals("七杀", tenGodOfBranch(liJiaCheng.dayPillar.stem, liJiaCheng.dayPillar.branch).chinese) // 「杀旺被化」之日支申
        assertEquals("正印", tenGodOfBranch(liJiaCheng.dayPillar.stem, liJiaCheng.hourPillar.branch).chinese) // 「时支子水」
        // 「幸好时支子水化日支申金生甲木为用」——申子合绊（申减力、子增力）；时支子生时干甲；用神之列时干甲、时支子
        assertTrue(
            "${yLiJiaCheng.zhiYong}",
            yLiJiaCheng.zhiYong.any { it.pair == "日支申—时支子" && it.text.startsWith("申子合绊（生地半合·合化水）——日支申减力、时支子增力") },
        )
        assertEquals(listOf("月支午生月干戊——午火生戊土，月支午火被月干戊土化泄", "时支子生时干甲——子水生甲木，时支子水被时干甲木化泄"), yLiJiaCheng.huaNotes)
        assertTrue("${yLiJiaCheng.yongShenNotes}", yLiJiaCheng.yongShenNotes.contains("印枭·比劫（扶持日元）：时干甲（比肩）、时支子（正印）"))
        assertTrue(
            "${yLiJiaCheng.geJuNotes}",
            yLiJiaCheng.geJuNotes[0].endsWith("日元弱而犹有力之生扶——时干甲（贴日干、坐下有根、无伤——有力）、时支子（生扶、无伤）；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"),
        )
        // 「局中偏财旺被制」——偏财三字（年干戊、年支辰、月干戊）；月干戊贴日干，为日干甲所克（同性力大）——忌神（财）贴身受制
        assertTrue("${yLiJiaCheng.bingYaoNote}", yLiJiaCheng.bingYaoNote.contains("财3字（年干戊、年支辰、月干戊）"))
        assertTrue("${yLiJiaCheng.ganGuanXi}", yLiJiaCheng.ganGuanXi.any { it.pair == "戊（月干）—甲（日干）" && "甲克戊·力大（同性相克力大）" in it.actions })
        assertEquals(WangXiang.WANG, yLiJiaCheng.zhiLiDu.first().state) // 年支辰为令
        assertEquals(0, yLiJiaCheng.zhiLiDu.first().zhi) // 年支辰不受制
        // 「杀旺被化」——日支申七杀坐下，与时支子申子合绊（受制一次）；日支申季令处相之地
        assertEquals(1, yLiJiaCheng.zhiLiDu.first { it.label == "日支申" }.zhi)
        assertEquals(WangXiang.XIANG, yLiJiaCheng.zhiLiDu.first { it.label == "日支申" }.state)
        // 「运行一路生助旺水之运」——庚申、辛酉（金生水）、壬戌、癸亥、甲子（水）之运干（运断吉凶不判）
        assertEquals(listOf("运干庚", "运干辛", "运干壬", "运干癸", "运干甲"), yLiJiaCheng.yuns.drop(1).take(5).map { it.ganZhiNote.take(3) })
        // 「忌神贴身受制，格局未必低」「必富」「事业必大」「一代富翁，闻名天下」「更高的层次」——格局高低、应事与运断之法，细则未授，不判
        run {
            val old = YongShenCalculator.analyze(liJiaCheng)
            val strength = StrengthEngine.analyze(liJiaCheng)
            val teShu = TeShuGeJuCalculator.analyze(liJiaCheng)
            val jb = JinBiaoCalculator.analyze(liJiaCheng, null, Gender.MALE)
            println("[云博第十章四节十一·论格局高低 9 之例 李嘉诚] ${liJiaCheng.birthDateTime} ${liJiaCheng.fullBazi}｜云博：${yLiJiaCheng.wangShuai}｜${yLiJiaCheng.geJu}｜${yLiJiaCheng.xunKongNote}")
            println(
                "[云博第十章四节十一·论格局高低 9 之例 李嘉诚·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // （十二）论大运流年的作用的序延性 例1 坤 壬辰 辛亥 己未 丙寅——**新盘**（讲义标「例1：坤、」；未附生辰——壬辰年亥月之己未日见于 1892-11-23、1952-11-09（皆寅时），
        //   据「此丙午大运从93年5 月——03 年5 月」取 1952；逆排，壬阳年生女）：「此命身弱用印比，时干丙火正印为母，丙火坐下逢生吉，母寿长。丙午大运，癸酉流年，
        //   酉金克寅木，癸水克丙火大凶，此年母亲因病去世。我当时断丙运壬年必丧母，因为壬克丙为同性力大。但是对方告诉我为癸酉年，回来我反复思考才明白，
        //   癸年为此大运的第一年，也就是说没有等到壬年母已去世了。（此丙午大运从93年5 月——03 年5 月）丙火在此年已经被制其力已无。」
        val xuYan = chartOf(s("壬"), b("辰"), s("辛"), b("亥"), s("己"), b("未"), s("丙"), b("寅"), fromYear = 1952, toYear = 1953)
        val dyXuYan = DaYunCalculator.compute(xuYan, Gender.FEMALE)
        val yXuYan = YunBoCalculator.analyze(xuYan, dyXuYan, Gender.FEMALE)
        assertEquals("1952-11-09T03:00", xuYan.birthDateTime.toString()) // 寅时
        assertEquals("出生后 0 年 5 个月 8 天起运", dyXuYan.qiYunText)
        assertEquals(listOf("庚戌运", "己酉运", "戊申运", "丁未运", "丙午运", "乙巳运", "甲辰运", "癸卯运"), yXuYan.yuns.take(8).map { it.yunName }) // 逆排——壬（阳年）生女
        assertEquals("日柱己未属甲寅旬——旬空子丑", yXuYan.xunKongNote) // 「（子丑空）」
        assertEquals(emptyList<String>(), yXuYan.kongWangNotes) // 子丑不在局中——无空亡之支
        assertEquals("身弱", yXuYan.wangShuai) // 「此命身弱用印比」
        assertEquals("身弱格（扶抑）", yXuYan.geJu) // 「（身弱用印比）」
        assertEquals("正财", tenGodOfStem(xuYan.dayPillar.stem, xuYan.yearPillar.stem).chinese) // 「财」
        assertEquals("食神", tenGodOfStem(xuYan.dayPillar.stem, xuYan.monthPillar.stem).chinese) // 「食」
        assertEquals("正印", tenGodOfStem(xuYan.dayPillar.stem, xuYan.hourPillar.stem).chinese) // 「印」
        // 「时干丙火正印为母，丙火坐下逢生吉」——时支寅生时干丙；时支寅不受制；用神之列日支未、时干丙
        assertTrue("${yXuYan.huaNotes}", yXuYan.huaNotes.contains("时支寅生时干丙——寅木生丙火，时支寅木被时干丙火化泄"))
        assertEquals(0, yXuYan.zhiLiDu.first { it.label == "时支寅" }.zhi)
        assertTrue("${yXuYan.yongShenNotes}", yXuYan.yongShenNotes.contains("印枭·比劫（扶持日元）：日支未（比肩）、时干丙（正印）"))
        assertTrue(
            "${yXuYan.geJuNotes}",
            yXuYan.geJuNotes[0].endsWith("日元弱而犹有力之生扶——日支未（生扶、净受伤1次（犹可用））、时干丙（贴日干、坐下有根、无伤——有力）；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"),
        )
        // 「此丙午大运从93年5 月——03 年5 月」——起运「出生后 0 年 5 个月 8 天」（1953-05），丙午运第五步：1993-05 至 2003-05（引擎以整年计 1993–2002）
        val bingWu = yXuYan.yuns.first { it.yunName == "丙午运" }
        assertEquals("1993-2002", bingWu.yearRange)
        assertTrue("${bingWu.laiYunNote}", bingWu.laiYunNote.contains("运干丙即命局时干丙")) // 「丙午大运」——运干丙即命局时干丙
        // 「丙午大运，癸酉流年，酉金克寅木，癸水克丙火」「癸年为此大运的第一年」——1993 癸酉为丙午运之首年
        assertTrue("${bingWu.liuNianGanNotes}", bingWu.liuNianGanNotes.any { it == "1993癸酉：流年干癸克时干丙·力小（异性相克力小）" })
        assertTrue("${bingWu.liuNianZhiShengKeNotes}", bingWu.liuNianZhiShengKeNotes.any { it == "1993癸酉：流年支酉克命局时支寅·金克木" })
        assertTrue("${bingWu.liuNianDuiYunNotes}", bingWu.liuNianDuiYunNotes.any { it == "1993癸酉：流年干癸克运干丙·力小（异性相克力小）" })
        // 「我当时断丙运壬年必丧母，因为壬克丙为同性力大」——本运之壬年为壬午 2002（运之末年）：壬、癸同属水，癸先至而力小、壬后至而力大
        assertTrue("${bingWu.liuNianGanNotes}", bingWu.liuNianGanNotes.any { it == "2002壬午：流年干壬克时干丙·力大（同性相克力大）" })
        // 「大凶」「母亲因病去世」「母寿长」「丙火在此年已经被制其力已无」——运断吉凶、应期与六亲应事，不判；序延性（「没有等到壬年母已去世了」）为应期之通则，不落
        run {
            val old = YongShenCalculator.analyze(xuYan)
            val strength = StrengthEngine.analyze(xuYan)
            val teShu = TeShuGeJuCalculator.analyze(xuYan)
            val jb = JinBiaoCalculator.analyze(xuYan, null, Gender.FEMALE)
            println("[云博第十章四节十二·序延性 例1 坤] ${xuYan.birthDateTime} ${xuYan.fullBazi}｜云博：${yXuYan.wangShuai}｜${yXuYan.geJu}｜${yXuYan.xunKongNote}")
            println(
                "[云博第十章四节十二·序延性 例1 坤·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // （十二）论大运流年的作用的序延性 例2 绥棱宋某 癸卯 癸亥 丁丑 壬寅——**新盘**（讲义标「例2：绥棱宋某、」；未附生辰——癸卯年亥月之丁丑日见于 1963-11-30、
        //   2023-11-15（皆寅时），据「丁卯大运，庚辰年……甲申年」取 1963；顺排，癸阴年生女）：「丁火生于亥月弱，月干、日支、时干均克丁火。看似为从弱格，但局中寅、卯木旺化官
        //   有力，此命应该为身弱。取局中寅、卯印星为用，癸、亥、壬、丑为忌。局中官杀皆被印制，丈夫及情人皆有能力为官。」「丁卯大运，庚辰年。寅卯辰三合绊，局中官星无制大凶，
        //   此年丈夫意外身亡。甲申年，申金克卯木，亥水偏官无制，此年情人因病而亡。我当时认为是乙酉年，酉冲卯生亥力大情人死亡，而实际上未到乙酉年的甲申年就已经发生了。
        //   因为申克卯力小于酉，但卯毕竟也被制不泄亥而情人亡。」
        val song = chartOf(s("癸"), b("卯"), s("癸"), b("亥"), s("丁"), b("丑"), s("壬"), b("寅"), fromYear = 1963, toYear = 1964)
        val dySong = DaYunCalculator.compute(song, Gender.FEMALE)
        val ySong = YunBoCalculator.analyze(song, dySong, Gender.FEMALE)
        assertEquals("1963-11-30T03:00", song.birthDateTime.toString()) // 寅时
        assertEquals("出生后 2 年 8 个月 6 天起运", dySong.qiYunText)
        assertEquals(listOf("甲子运", "乙丑运", "丙寅运", "丁卯运", "戊辰运"), ySong.yuns.take(5).map { it.yunName }) // 顺排——癸（阴年）生女
        assertEquals(listOf(1966, 1976, 1986, 1996, 2006), ySong.yuns.take(5).map { it.yearRange.substringBefore("-").toInt() }) // 「66、6 76、6 86、6 96、6 06、6」
        assertEquals(listOf("正印", "偏印", "劫财", "比肩", "伤官"), listOf("甲", "乙", "丙", "丁", "戊").map { tenGodOfStem(song.dayPillar.stem, s(it)).chinese }) // 「印 枭 劫 比 伤」
        assertEquals("日柱丁丑属甲戌旬——旬空申酉", ySong.xunKongNote) // 「（申酉空）」
        assertEquals(emptyList<String>(), ySong.kongWangNotes) // 申酉不在局中——无空亡之支
        assertEquals("身弱", ySong.wangShuai) // 「丁火生于亥月弱」「此命应该为身弱」
        assertEquals("身弱格（扶抑）", ySong.geJu) // 「（身弱格）」——「看似为从弱格」而不从
        assertEquals("七杀", tenGodOfStem(song.dayPillar.stem, song.yearPillar.stem).chinese) // 「杀」
        assertEquals("七杀", tenGodOfStem(song.dayPillar.stem, song.monthPillar.stem).chinese) // 「杀」
        assertEquals("正官", tenGodOfStem(song.dayPillar.stem, song.hourPillar.stem).chinese) // 「官」
        // 「月干、日支、时干均克丁火」——月干癸克日干丁；日支丑晦伤日干丁（第六章·1「辰丑土在局中起克火作用」）；时干壬克日干丁（并丁壬相合互绊）
        assertTrue("${ySong.ganGuanXi}", ySong.ganGuanXi.any { it.pair == "癸（月干）—丁（日干）" && "癸克丁·力大（同性相克力大）" in it.actions })
        assertTrue("${ySong.huaNotes}", ySong.huaNotes.contains("日干丁坐日支丑——丁火生丑土，辰丑土之中藏水、泄火（晦火），丁火被坐下丑土晦伤"))
        assertTrue("${ySong.ganGuanXi}", ySong.ganGuanXi.any { it.pair == "丁（日干）—壬（时干）" && "壬克丁·力小（异性相克力小）" in it.actions })
        // 「看似为从弱格，但局中寅、卯木旺化官有力」——年支卯、时支寅不受制而得生（有力之生扶）；官杀之化于印：年干癸化泄于年支卯、月支亥合年支卯而减力、时干壬化泄于时支寅
        assertTrue(
            "${ySong.geJuNotes}",
            ySong.geJuNotes[0].endsWith("日元弱而犹有力之生扶——时支寅（生扶、无伤）；无力之生扶：年支卯（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"),
        )
        assertEquals(listOf(0, 0), ySong.zhiLiDu.filter { it.label == "年支卯" || it.label == "时支寅" }.map { it.zhi })
        assertEquals(listOf(2, 1), ySong.zhiLiDu.filter { it.label == "年支卯" || it.label == "时支寅" }.map { it.zeng })
        assertTrue("${ySong.huaNotes}", ySong.huaNotes.contains("年干癸坐年支卯——癸水生卯木，癸水被坐下卯木化泄"))
        assertTrue("${ySong.huaNotes}", ySong.huaNotes.contains("时干壬坐时支寅——壬水生寅木，壬水被坐下寅木化泄"))
        assertEquals(
            "亥卯合绊（生地半合·合化木）——年支卯增力、月支亥减力〔第十章·二：相合为双方均受伤，月支亥旺受伤力轻、年支卯弱受伤力重〕",
            ySong.zhiYong.first { it.pair == "年支卯—月支亥" }.text,
        )
        // 「取局中寅、卯印星为用，癸、亥、壬、丑为忌」——用神之列、忌神之列皆与师合
        assertTrue("${ySong.yongShenNotes}", ySong.yongShenNotes.contains("印枭·比劫（扶持日元）：年支卯（偏印）、时支寅（正印）"))
        assertTrue("${ySong.yongShenNotes}", ySong.yongShenNotes.contains("财·官·伤（抑制日元）：年干癸（七杀）、月干癸（七杀）、月支亥（正官）、日支丑（食神）、时干壬（正官）"))
        // 「丁卯大运」——运干丁即命局日干丁、支卯即命局年支卯（1996-08-05 至 2006-08-04）
        val dingMao = ySong.yuns.first { it.yunName == "丁卯运" }
        assertEquals("1996-2005", dingMao.yearRange)
        assertTrue("${dingMao.laiYunNote}", dingMao.laiYunNote.contains("运干丁即命局日干丁、支卯即命局年支卯"))
        // 「庚辰年。寅卯辰三合绊」——流年支辰与命局年支卯、时支寅成东方木局（引擎作三会；四节九例1「丁卯年，寅卯辰三会」师自作三会——此曰三合，称异而绊同）
        assertTrue(
            "${dingMao.liuNianZhiNotes}",
            dingMao.liuNianZhiNotes.any { it == "2000庚辰：流年支辰与命局年支卯、时支寅成三会东方木局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论" },
        )
        assertTrue("${dingMao.liuNianGanNotes}", dingMao.liuNianGanNotes.any { it == "2000庚辰：流年干庚生时干壬·力大（同性相生力大）" }) // 「局中官星无制」之年，庚金（局中所无之五行）生官星时干壬
        // 「甲申年，申金克卯木，亥水偏官无制」——流年支申克命局年支卯、生命局月支亥（并冲时支寅）
        assertTrue("${dingMao.liuNianZhiShengKeNotes}", dingMao.liuNianZhiShengKeNotes.any { it == "2004甲申：流年支申克命局年支卯·金克木" })
        assertTrue("${dingMao.liuNianZhiShengKeNotes}", dingMao.liuNianZhiShengKeNotes.any { it == "2004甲申：流年支申生命局月支亥·金生水" })
        assertTrue(
            "${dingMao.liuNianZhiNotes}",
            dingMao.liuNianZhiNotes.any { it == "2004甲申：流年支申冲命局时支寅（寅申相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤" },
        )
        // 「乙酉年，酉冲卯生亥力大」——流年支酉冲命局年支卯、生命局月支亥
        assertTrue(
            "${dingMao.liuNianZhiNotes}",
            dingMao.liuNianZhiNotes.any { it == "2005乙酉：流年支酉冲命局年支卯（卯酉相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤" },
        )
        assertTrue("${dingMao.liuNianZhiShengKeNotes}", dingMao.liuNianZhiShengKeNotes.any { it == "2005乙酉：流年支酉生命局月支亥·金生水" })
        // 「未到乙酉年的甲申年就已经发生了」「申克卯力小于酉」——申、酉同属金：申阳卯阴（异性，力小）先至，酉卯皆阴（同性，力大）后至
        assertEquals(false, YunBoCalculator.yinYangOf(EarthlyBranch.MAO) == YunBoCalculator.yinYangOf(EarthlyBranch.SHEN)) // 申阳卯阴——异性相克，力小
        assertEquals(true, YunBoCalculator.yinYangOf(EarthlyBranch.MAO) == YunBoCalculator.yinYangOf(EarthlyBranch.YOU)) // 酉卯皆阴——同性（相冲），力大
        assertEquals(true, YunBoCalculator.yinYangOf(EarthlyBranch.HAI) == YunBoCalculator.yinYangOf(EarthlyBranch.YOU)) // 酉生亥——同性相生，力大
        // 「（申酉空）」——甲申、乙酉年之流年支即旬空之支，师以之照常克、冲、生，引擎亦照常列之
        // 「大凶」「丈夫意外身亡」「情人因病而亡」「皆有能力为官」——运断吉凶、应期与六亲应事，不判；序延性为应期之通则，不落
        run {
            val old = YongShenCalculator.analyze(song)
            val strength = StrengthEngine.analyze(song)
            val teShu = TeShuGeJuCalculator.analyze(song)
            val jb = JinBiaoCalculator.analyze(song, null, Gender.FEMALE)
            println("[云博第十章四节十二·序延性 例2 绥棱宋某] ${song.birthDateTime} ${song.fullBazi}｜云博：${ySong.wangShuai}｜${ySong.geJu}｜${ySong.xunKongNote}")
            println(
                "[云博第十章四节十二·序延性 例2 绥棱宋某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // （十三）论生、克、冲、合、刑、泄 所举 毛某 癸巳 甲子 丁酉 甲辰——**第八章例一、四节·一（一）例3 同盘重出（第三见；不另计核对数）**：「局中甲木为用神，
        //   为何在丙运去世而不在己运，己运己年合绊甲木却应了大吉。我认为合绊只是暂时被制不能发挥原有的作用，但应有作用力，况且甲木在此局中甚旺，丙泄则不同，
        //   正所谓木旺火更旺。生、克、冲、合、刑、泄在相同的命局中力量是不一样的，它们与命局的作用无法去衡量谁的力量大，谁的力量小，力量大小是由命局本身决定的。」
        val maoSY = chartOf(s("癸"), b("巳"), s("甲"), b("子"), s("丁"), b("酉"), s("甲"), b("辰"), fromYear = 1893, toYear = 1893)
        val yMaoSY = YunBoCalculator.analyze(maoSY, DaYunCalculator.compute(maoSY, Gender.MALE), Gender.MALE)
        assertEquals("1893-12-26T07:00", maoSY.birthDateTime.toString()) // 同八章例一、四节一例三
        // 「局中甲木为用神」「甲木在此局中甚旺」——用神之列有月干甲、时干甲；月干甲得坐下月支子之生、得年干癸之生，季令处相之地（水旺木相）
        assertTrue("${yMaoSY.yongShenNotes}", yMaoSY.yongShenNotes.contains("印枭·比劫（扶持日元）：年支巳（劫财）、月干甲（正印）、时干甲（正印）"))
        assertTrue("${yMaoSY.wangDuNotes}", yMaoSY.wangDuNotes.any { it.contains("月干甲木·令为之印比·最旺") })
        assertEquals(WangXiang.XIANG, yMaoSY.wuXing.items.first { it.element == Element.WOOD }.state)
        // 「己运己年合绊甲木却应了大吉」——己未运（1940–1949）：运干己合命局月干甲、时干甲；己丑年（1949）：流年干己合命局月干甲、时干甲
        //   （「合绊只是暂时被制不能发挥原有的作用，但应有作用力」——引擎于相合唯记合绊，不以全失其力论；吉凶不判）
        val jiWeiSY = yMaoSY.yuns.first { it.yunName == "己未运" }
        assertEquals("1940-1949", jiWeiSY.yearRange)
        assertEquals("运干己合命局月干甲、时干甲（甲己合化土）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", jiWeiSY.heNote)
        assertTrue(
            "${jiWeiSY.liuNianNotes}",
            jiWeiSY.liuNianNotes.contains("1949己丑：流年干己合命局月干甲、时干甲（甲己合化土）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        // 「为何在丙运去世」「丙泄则不同，正所谓木旺火更旺」——丙辰运（1970–1979）：运干丙泄月干甲、时干甲；丙辰年（1976）：流年干丙泄月干甲、时干甲
        //   （丙辰年之二辰绊子水、空亡填实已锚于四节·一（一）例3）
        val bingChenSY = yMaoSY.yuns.first { it.yunName == "丙辰运" }
        assertTrue("${bingChenSY.yunGanNotes}", bingChenSY.yunGanNotes.contains("运干丙泄月干甲（月干甲生运干丙）·力大（同性相生力大）"))
        assertTrue("${bingChenSY.liuNianGanNotes}", bingChenSY.liuNianGanNotes.contains("1976丙辰：流年干丙泄月干甲（月干甲生流年干丙）·力大（同性相生力大）"))
        // 「力量大小是由命局本身决定的」——新落 YunBoResult.zuoYongLiNote（只列师语、不排其序）；「应了大吉」「去世」——运断吉凶与应期不判
        assertEquals(YunBoCalculator.ZUO_YONG_LI_NOTE, yMaoSY.zuoYongLiNote)
        // （十四）论虚实 所举 张震寰将军 乙卯 丙戌 乙酉 壬午——**新盘**（讲义题「张震寰将军」；未附生辰——乙卯年戌月之乙酉日见于 1855-11-04、1915-10-21（皆午时），
        //   据「辛巳大运，辛丑流年……被授予少将军衔」取 1915（辛丑年 1961 在辛巳运 1959–1968 中）；逆排，乙阴年生男）：「本命局从弱格。辛巳大运，辛丑流年，
        //   如按某些书中所说的为虚用大运与虚用流年相同应凶才对，而此年张将军最吉，被授予少将军衔。此为辛金冲乙木，丑刑戌，仅此而已。……张将军为官的原因是
        //   年支卯木合绊戌土，时支午空。坐下酉金受伤力轻克乙木有力。但是张将军的格局之高还有一个重要的规律，就是月干丙火伤官逢生。」
        val zhenHuan = chartOf(s("乙"), b("卯"), s("丙"), b("戌"), s("乙"), b("酉"), s("壬"), b("午"), fromYear = 1915, toYear = 1916)
        val dyZhenHuan = DaYunCalculator.compute(zhenHuan, Gender.MALE)
        val yZhenHuan = YunBoCalculator.analyze(zhenHuan, dyZhenHuan, Gender.MALE)
        assertEquals("1915-10-21T11:00", zhenHuan.birthDateTime.toString()) // 午时
        assertEquals("出生后 3 年 10 个月 28 天起运", dyZhenHuan.qiYunText)
        assertEquals(listOf("乙酉运", "甲申运", "癸未运", "壬午运", "辛巳运", "庚辰运", "己卯运", "戊寅运"), yZhenHuan.yuns.take(8).map { it.yunName }) // 逆排——乙（阴年）生男
        assertEquals("日柱乙酉属甲申旬——旬空午未（局中时支午空亡）", yZhenHuan.xunKongNote) // 「（午未空）」
        assertEquals("比肩", tenGodOfStem(zhenHuan.dayPillar.stem, zhenHuan.yearPillar.stem).chinese) // 「比」
        assertEquals("伤官", tenGodOfStem(zhenHuan.dayPillar.stem, zhenHuan.monthPillar.stem).chinese) // 「伤」
        assertEquals("正印", tenGodOfStem(zhenHuan.dayPillar.stem, zhenHuan.hourPillar.stem).chinese) // 十神栏但书干名「壬」
        assertEquals("身弱", yZhenHuan.wangShuai) // 「本命局从弱格」
        assertEquals("从弱格·从官杀、从财、从食伤（从儿）", yZhenHuan.geJu) // 「（从弱格）」「本命局从弱格」——年支卯合绊于当令之戌、受伤力重而无力
        // 「年支卯木合绊戌土」「时支午空」——卯戌合绊（两方均减力；月支戌旺受伤力轻、年支卯弱受伤力重）；时支午空亡
        assertTrue(
            "${yZhenHuan.zhiYong}",
            yZhenHuan.zhiYong.any { it.pair == "年支卯—月支戌" && it.text.startsWith("卯戌合绊（六合·合化火）——两方均减力〔第十章·二：相合为双方均受伤，月支戌旺受伤力轻、年支卯弱受伤力重〕") },
        )
        assertEquals(listOf("时支午空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）"), yZhenHuan.kongWangNotes.take(1))
        // 「坐下酉金受伤力轻克乙木有力」——日支酉受月支戌克一次（戌中藏火克酉金）；时支午（空亡）之克不计；酉克同柱日干乙
        assertTrue("${yZhenHuan.zhiYong}", yZhenHuan.zhiYong.any { it.pair == "月支戌—日支酉" && it.text.startsWith("月支戌土克日支酉金") })
        assertTrue("${yZhenHuan.zhiYong}", yZhenHuan.zhiYong.any { it.pair == "时支午—日支酉" && it.text.contains("然时支午空亡") })
        assertEquals(1, yZhenHuan.zhiLiDu.first { it.label == "日支酉" }.zhi)
        assertTrue(yZhenHuan.tongZhuNotes.contains("日支酉金克日干乙木·力大（同性）——地支作用天干，日干乙减力"))
        // 「月干丙火伤官逢生」——年干乙生月干丙；「局中戌克酉就为伤官见官」——戌中藏火克酉金
        assertTrue("${yZhenHuan.ganHuaNotes}", yZhenHuan.ganHuaNotes.contains("年干乙生月干丙——乙木生丙火，年干乙木被月干丙火化泄"))
        // 「辛巳大运，辛丑流年……此为辛金冲乙木，丑刑戌，仅此而已」——「虚用大运与虚用流年相同」：运干辛、流年干辛皆不在命局而照常作用
        //   （「大运流年不管是虚神还是实神皆对命局有刑、冲、克、合、泄、生的作用关系」）
        val xinSi = yZhenHuan.yuns.first { it.yunName == "辛巳运" }
        assertEquals("1959-1968", xinSi.yearRange)
        assertEquals("", xinSi.laiYunNote) // 辛巳干支皆不在命局
        assertEquals("运干辛冲命局年干乙、日干乙：乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大（辛之金力弱，减力大）", xinSi.chongNote)
        assertEquals(listOf("运干辛克年干乙·力大（同性相克力大）", "运干辛克日干乙·力大（同性相克力大）", "运干辛生时干壬·力小（异性相生力小）"), xinSi.yunGanNotes)
        assertTrue(
            "${xinSi.liuNianNotes}",
            xinSi.liuNianNotes.contains("1961辛丑：流年干辛冲命局年干乙、日干乙：乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大（乙之木力弱，减力大）"),
        )
        assertTrue("${xinSi.liuNianZhiNotes}", xinSi.liuNianZhiNotes.contains("1961辛丑：流年支丑与命局月支戌（丑戌）互刑——两方均受伤"))
        assertTrue("${xinSi.liuNianDuiYunNotes}", xinSi.liuNianDuiYunNotes.contains("1961辛丑：流年干辛帮运干辛（同属金）"))
        // （十四）论虚实 又例 民族英雄岳飞 癸未 乙卯 甲子 己巳——**第十章三节五例、四节·（十一）论格局高低 5 之又例 同盘重出（第三见；不另计核对数）**（2026-12-28 到）：
        //   「此命从强格。局中未土为大忌，卯木制未大吉，从强用劫力大，局中无官必为官命。甲寅、癸丑、壬子大运皆为帮身之吉运。辛亥大运，亥卯未三合绊，
        //   从强格制其旺神必出大凶。辛酉流年，如按虚实之法为虚忌神相同为官上大吉。……又虚忌神相同应大吉，今应凶作何解释？我这样断,辛金为虚应克乙木不吉，
        //   酉冲卯必出大凶。……实际此命局卯旺制未启了非凡作用，无官克制必为官命，就好比身弱用印局中无财为富命一个道理。」
        val yueXuShi = BaziResult(
            Pillar(s("癸"), b("未")), Pillar(s("乙"), b("卯")), Pillar(s("甲"), b("子")), Pillar(s("己"), b("巳")),
            LocalDateTime.of(1103, 3, 31, 10, 0), // 同三节五例——古例，四柱直接构造（引擎历法于 1103 年节气不准），生辰为锚定之占位
        )
        val yYueXuShi = YunBoCalculator.analyze(yueXuShi, DaYunCalculator.compute(yueXuShi, Gender.MALE), Gender.MALE)
        assertEquals(listOf("甲寅运", "癸丑运", "壬子运", "辛亥运"), yYueXuShi.yuns.take(4).map { it.yunName })
        assertEquals("从强格·从比", yYueXuShi.geJu) // 「此命从强格」——同前
        assertTrue("${yYueXuShi.queShiNotes}", yYueXuShi.queShiNotes.contains("局中无官杀（金）：无金克木（比劫：月干乙、月支卯）；无金泄土（财：年支未、时干己）；无金生水（印枭：年干癸、日支子）")) // 「局中无官」
        // 「甲寅、癸丑、壬子大运皆为帮身之吉运」——运干支之事实（吉凶不判）：甲寅（比）帮日干、帮月干乙，运支寅帮月支卯；癸丑（印）生身；壬子（枭）生身，运支子帮日支子
        assertTrue("${yYueXuShi.yuns[0].yunGanNotes}", yYueXuShi.yuns[0].yunGanNotes.contains("运干甲帮日干甲（同属木）"))
        assertTrue("${yYueXuShi.yuns[0].yunZhiShengKeNotes}", yYueXuShi.yuns[0].yunZhiShengKeNotes.contains("运支寅帮命局月支卯（同属木）"))
        assertTrue("${yYueXuShi.yuns[1].yunGanNotes}", yYueXuShi.yuns[1].yunGanNotes.contains("运干癸生日干甲·力小（异性相生力小）"))
        assertTrue("${yYueXuShi.yuns[2].yunGanNotes}", yYueXuShi.yuns[2].yunGanNotes.contains("运干壬生日干甲·力大（同性相生力大）"))
        assertTrue("${yYueXuShi.yuns[2].yunZhiShengKeNotes}", yYueXuShi.yuns[2].yunZhiShengKeNotes.contains("运支子帮命局日支子（同属水）"))
        val xinHaiXuShi = yYueXuShi.yuns[3]
        assertEquals("1133-1142", xinHaiXuShi.yearRange) // 辛酉年 1141 在其中（起运之数系于节气之算，古历存疑——同三节五例）
        // 「辛亥大运，亥卯未三合绊」——运支亥与命局年支未、月支卯成三合木局（以绊论）；「制其旺神必出大凶」——不判
        assertTrue("${xinHaiXuShi.yunZhiNotes}", xinHaiXuShi.yunZhiNotes.any { it.startsWith("运支亥与命局年支未、月支卯成三合木局") })
        // 「虚忌神相同」——运干辛（正官，从强格之忌神）与流年干辛相同，运干支、流年干支皆不在命局（世俗所谓虚神）
        assertEquals("", xinHaiXuShi.laiYunNote)
        assertTrue("${xinHaiXuShi.liuNianDuiYunNotes}", xinHaiXuShi.liuNianDuiYunNotes.contains("1141辛酉：流年干辛帮运干辛（同属金）"))
        assertTrue("${xinHaiXuShi.liuNianLaiYunNotes}", xinHaiXuShi.liuNianLaiYunNotes.none { it.startsWith("1141") })
        assertTrue("${xinHaiXuShi.yunGanNotes}", xinHaiXuShi.yunGanNotes.contains("运干辛克月干乙·力大（同性相克力大）"))
        // 「一些人在书中讲虚神不与命局发生作用」——虚神照常作用：「辛金为虚应克乙木不吉，酉冲卯必出大凶」
        assertTrue("${xinHaiXuShi.liuNianNotes}", xinHaiXuShi.liuNianNotes.any { it.startsWith("1141辛酉：流年干辛冲命局月干乙：乙辛相冲") })
        assertTrue("${xinHaiXuShi.liuNianGanNotes}", xinHaiXuShi.liuNianGanNotes.contains("1141辛酉：流年干辛克月干乙·力大（同性相克力大）"))
        assertTrue("${xinHaiXuShi.liuNianZhiNotes}", xinHaiXuShi.liuNianZhiNotes.any { it.startsWith("1141辛酉：流年支酉冲命局月支卯（卯酉相冲）") })
        // 「帮身之吉运」「必出大凶」「为官上大吉」「官方小人迫害而死」「奸臣秦会」「就好比身弱用印局中无财为富命」——运断吉凶、取象与格局高低之法，不判
        // 「被授予少将军衔」「最吉」「格局之高」「为官的原因」——运断吉凶、格局高低与应事，不判
        run {
            val old = YongShenCalculator.analyze(zhenHuan)
            val strength = StrengthEngine.analyze(zhenHuan)
            val teShu = TeShuGeJuCalculator.analyze(zhenHuan)
            val jb = JinBiaoCalculator.analyze(zhenHuan, null, Gender.MALE)
            println("[云博第十章四节十四·论虚实 张震寰将军] ${zhenHuan.birthDateTime} ${zhenHuan.fullBazi}｜云博：${yZhenHuan.wangShuai}｜${yZhenHuan.geJu}｜${yZhenHuan.xunKongNote}")
            println(
                "[云博第十章四节十四·论虚实 张震寰将军·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // （十四）论虚实 又例二 某书中命例 乾 辛亥 己亥 壬子 壬寅——**新盘**（讲义题「某书中命例，乾：」；未附生辰——辛亥年亥月之壬子日见于 1911-12-08、
        //   1971-11-23（皆寅时），据「84 年甲子……93 年癸酉」取 1971（甲子年 1984 在戊戌运、己巳年 1989 至癸酉年 1993 在丁酉运）；逆排，辛阴年生男）：
        //   「月干己土被年干辛金化无力，时支寅空，壬水日元从强格。局中己土官星虽弱，但根据相对论从强格中官为忌弱贴身必有不吉之处，运不及时易有官灾。
        //   戊戌大运，戊戌为所谓的虚忌大运，按“虚实论”虚忌大运应吉。可是命主在此运多病多灾，家庭姐妹多又穷。84 年甲子，戌土直接克子水为凶，此年被开水严重烫伤。
        //   丁酉大运，丁火为所谓的虚忌大运却合绊用神壬水，此运为官灾运。89 年己巳，丁火生己土，官星为忌逢生出官灾。……90年庚午，丁火克庚金，午火冲子水。
        //   午火财星为忌当年被捉，判刑3 年。93 年癸酉，癸水克丁火为所谓的虚虚作用——虚神作用应反断，即丁火越被制越旺。但是此年出狱，又做生意发财2万。
        //   出狱的原因就为流年癸水克制大运丁火，丁火被制不克辛金不生己土而出狱。本来古人留下清晰的大运流年作用反而被虚实论弄得不知所属。」
        val xuJi = chartOf(s("辛"), b("亥"), s("己"), b("亥"), s("壬"), b("子"), s("壬"), b("寅"), fromYear = 1971, toYear = 1972)
        val dyXuJi = DaYunCalculator.compute(xuJi, Gender.MALE)
        val yXuJi = YunBoCalculator.analyze(xuJi, dyXuJi, Gender.MALE)
        assertEquals("1971-11-23T03:00", xuJi.birthDateTime.toString()) // 寅时
        assertEquals("出生后 4 年 10 个月 25 天起运", dyXuJi.qiYunText)
        assertEquals(listOf("戊戌运", "丁酉运", "丙申运", "乙未运", "甲午运"), yXuJi.yuns.take(5).map { it.yunName }) // 逆排——辛（阴年）生男
        assertEquals(listOf(1976, 1986, 1996, 2006, 2016), yXuJi.yuns.take(5).map { it.yearRange.substringBefore("-").toInt() }) // 甲子年 1984 在戊戌运、己巳年 1989 至癸酉年 1993 在丁酉运
        assertEquals(listOf("七杀", "正财", "偏财", "伤官", "食神"), listOf("戊", "丁", "丙", "乙", "甲").map { tenGodOfStem(xuJi.dayPillar.stem, s(it)).chinese }) // 「杀 财 才 伤 食」
        assertEquals("日柱壬子属甲辰旬——旬空寅卯（局中时支寅空亡）", yXuJi.xunKongNote) // 「（寅卯空）」
        assertEquals("正印", tenGodOfStem(xuJi.dayPillar.stem, xuJi.yearPillar.stem).chinese) // 「印」
        assertEquals("正官", tenGodOfStem(xuJi.dayPillar.stem, xuJi.monthPillar.stem).chinese) // 「官」
        assertEquals("比肩", tenGodOfStem(xuJi.dayPillar.stem, xuJi.hourPillar.stem).chinese) // 「比」
        assertEquals("身旺", yXuJi.wangShuai) // 「（从旺格）」
        assertEquals("从强格·从比", yXuJi.geJu) // 「壬水日元从强格」
        // 「月干己土被年干辛金化无力」——月干己生年干辛，己土被化泄（又虚浮无根——坐下亥不比不克）；「时支寅空」——时支（食神）空亡：财官皆无力——从强格·从比
        assertTrue("${yXuJi.ganHuaNotes}", yXuJi.ganHuaNotes.contains("月干己生年干辛——己土生辛金，月干己土被年干辛金化泄"))
        assertEquals(listOf("时支寅空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）"), yXuJi.kongWangNotes.take(1))
        assertTrue("${yXuJi.geJuNotes}", yXuJi.geJuNotes[0].endsWith("生扶5字（年干辛、年支亥、月支亥、日支子、时干壬），财官皆无力——月干己——从强格·从比。"))
        // 引擎并缀「物极必反」之注（水当令而五字、食神时支寅空亡如无）——师于此未言格局高低，不判
        assertTrue("${yXuJi.geJuNotes}", yXuJi.geJuNotes[1].contains("惟水当令而5字、局中无食伤来泄——用神旺极，物极必反"))
        // 「戊戌为所谓的虚忌大运」——戊戌之干支皆不在命局（世俗所谓虚神），照常作用
        val wuXu = yXuJi.yuns[0]
        assertEquals("1976-1985", wuXu.yearRange)
        assertEquals("", wuXu.laiYunNote)
        assertEquals(listOf("运干戊生年干辛·力小（异性相生力小）", "运干戊帮月干己（同属土）", "运干戊克日干壬·力大（同性相克力大）", "运干戊克时干壬·力大（同性相克力大）"), wuXu.yunGanNotes)
        // 「84 年甲子，戌土直接克子水为凶」——运支戌克命局日支子；流年支子（即命局日支子）为运支戌所克
        assertTrue("${wuXu.yunZhiShengKeNotes}", wuXu.yunZhiShengKeNotes.contains("运支戌克命局日支子·土克水"))
        assertTrue("${wuXu.liuNianDuiYunNotes}", wuXu.liuNianDuiYunNotes.contains("1984甲子：流年支子被运支戌所克·土克水"))
        assertTrue("${wuXu.liuNianLaiYunNotes}", wuXu.liuNianLaiYunNotes.contains("1984甲子：命局之干支来到流年上——流年干甲不在命局、支子即命局日支子"))
        // 「丁火为所谓的虚忌大运却合绊用神壬水」「丁火被制不克辛金不生己土」——丁酉运：运干丁合命局日干壬、时干壬；运干丁克年干辛、生月干己
        val dingYou = yXuJi.yuns[1]
        assertEquals("1986-1995", dingYou.yearRange)
        assertEquals("", dingYou.laiYunNote)
        assertEquals("运干丁合命局日干壬、时干壬（丁壬合化木）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", dingYou.heNote)
        assertEquals(listOf("运干丁克年干辛·力大（同性相克力大）", "运干丁生月干己·力大（同性相生力大）"), dingYou.yunGanNotes)
        // 「89 年己巳，丁火生己土，官星为忌逢生出官灾」——运干丁生流年干己；流年干己即命局月干己（官星来到流年上）
        assertTrue("${dingYou.liuNianDuiYunNotes}", dingYou.liuNianDuiYunNotes.contains("1989己巳：流年干己泄运干丁（运干丁生流年干己）·力大（同性相生力大）"))
        assertTrue("${dingYou.liuNianLaiYunNotes}", dingYou.liuNianLaiYunNotes.contains("1989己巳：命局之干支来到流年上——流年干己即命局月干己、支巳不在命局"))
        // 「90年庚午，丁火克庚金，午火冲子水」——运干丁克流年干庚；流年支午冲命局日支子
        assertTrue("${dingYou.liuNianDuiYunNotes}", dingYou.liuNianDuiYunNotes.contains("1990庚午：运干丁克流年干庚·力小（异性相克力小）"))
        assertTrue("${dingYou.liuNianZhiNotes}", dingYou.liuNianZhiNotes.any { it.startsWith("1990庚午：流年支午冲命局日支子（子午相冲）") })
        // 「癸水克丁火」「流年癸水克制大运丁火」——流年干癸与大运干丁为四冲之对：冲、克并陈（四冲之对皆同性，克力大）
        assertTrue("${dingYou.liuNianDuiYunNotes}", dingYou.liuNianDuiYunNotes.contains("1993癸酉：流年干癸冲运干丁：丁癸相冲——相冲双方均减力"))
        assertTrue("${dingYou.liuNianDuiYunNotes}", dingYou.liuNianDuiYunNotes.contains("1993癸酉：流年干癸克运干丁·力大（同性相克力大）"))
        // 「多病多灾，家庭姐妹多又穷」「被开水严重烫伤」「官灾」「进班房」「被捉，判刑3 年」「出狱」「发财2万」及「虚神作用应反断」（师驳之）、「相对论」——运断吉凶、应事与取象，不判
        run {
            val old = YongShenCalculator.analyze(xuJi)
            val strength = StrengthEngine.analyze(xuJi)
            val teShu = TeShuGeJuCalculator.analyze(xuJi)
            val jb = JinBiaoCalculator.analyze(xuJi, null, Gender.MALE)
            println("[云博第十章四节十四·论虚实 又例二 某书中命例 乾] ${xuJi.birthDateTime} ${xuJi.fullBazi}｜云博：${yXuJi.wangShuai}｜${yXuJi.geJu}｜${yXuJi.xunKongNote}")
            println(
                "[云博第十章四节十四·论虚实 又例二 某书中命例 乾·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // （十五）特殊的命局 之例 乾 叔嫂同床 甲寅 庚午 己亥 乙丑——**新盘**（讲义题「乾，叔嫂同床」；未附生辰——甲寅年午月之己亥日唯 1974-06-27 丑时；
        //   顺排，甲阳年生男；讲义未列大运）：「此命局身旺格易判，日支亥水为用神。时支丑土为兄，丑与亥为夫妻。亥为用丑不克亥，兄对其嫂好，
        //   日干己土坐在亥水之上克之，此人与嫂子同床并对嫂子不好。其兄丑土被制，兄无能敢怒不敢言。」
        val shuSao = chartOf(s("甲"), b("寅"), s("庚"), b("午"), s("己"), b("亥"), s("乙"), b("丑"), fromYear = 1974, toYear = 1975)
        val dyShuSao = DaYunCalculator.compute(shuSao, Gender.MALE)
        val yShuSao = YunBoCalculator.analyze(shuSao, dyShuSao, Gender.MALE)
        assertEquals("1974-06-27T01:00", shuSao.birthDateTime.toString()) // 丑时
        assertEquals(listOf("辛未运", "壬申运", "癸酉运", "甲戌运"), yShuSao.yuns.take(4).map { it.yunName }) // 顺排——甲（阳年）生男（讲义未列大运）
        assertEquals("日柱己亥属甲午旬——旬空辰巳", yShuSao.xunKongNote) // 「（辰巳空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yShuSao.kongWangNotes)
        assertEquals("正官", tenGodOfStem(shuSao.dayPillar.stem, shuSao.yearPillar.stem).chinese) // 「官」
        assertEquals("伤官", tenGodOfStem(shuSao.dayPillar.stem, shuSao.monthPillar.stem).chinese) // 「伤」
        assertEquals("七杀", tenGodOfStem(shuSao.dayPillar.stem, shuSao.hourPillar.stem).chinese) // 「杀」
        assertEquals("正财", tenGodOfBranch(shuSao.dayPillar.stem, shuSao.dayPillar.branch).chinese) // 日支亥——财（妻星）
        assertEquals("比肩", tenGodOfBranch(shuSao.dayPillar.stem, shuSao.hourPillar.branch).chinese) // 时支丑——「为兄」（比肩）
        // 「此命局身旺格易判」——月令午（印）帮扶、得年支寅合绊之增力；克泄耗犹有力——身旺、身旺格（扶抑）
        assertEquals("身旺", yShuSao.wangShuai)
        assertEquals("身旺格（扶抑）", yShuSao.geJu)
        assertTrue(
            "${yShuSao.geJuNotes}",
            yShuSao.geJuNotes[0].endsWith("日元旺而克泄耗犹有力——年干甲、年支寅、月干庚、日支亥、时干乙；生扶1字，未至重重；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。"),
        )
        // 「日支亥水为用神」——用神之列有日支亥（正财）；病药「病在印旺生身——首取财星为用；局中财星：日支亥」
        assertTrue("${yShuSao.yongShenNotes}", yShuSao.yongShenNotes.contains("财·官·伤（抑制日元）：年干甲（正官）、年支寅（正官）、月干庚（伤官）、日支亥（正财）、时干乙（七杀）"))
        assertTrue("${yShuSao.bingYaoNote}", yShuSao.bingYaoNote.endsWith("病在印旺生身——首取财星为用（财制印，又能生官）；局中财星：日支亥"))
        // 「丑不克亥」——丑为湿土，不克水（第六章·5「辰丑土之中藏水不克水」）：日支亥—时支丑之间无克条；日支亥唯受同柱日干之克
        assertTrue("${yShuSao.zhiYong}", yShuSao.zhiYong.none { it.pair == "日支亥—时支丑" })
        assertEquals(listOf("日干己土克日支亥水（同柱干克支） → 受克（减力）"), yShuSao.zhiLiDu.first { it.label == "日支亥" }.events)
        // 「日干己土坐在亥水之上克之」；「其兄丑土被制」——时干乙木克同柱时支丑
        assertTrue(yShuSao.tongZhuNotes.contains("日干己土克日支亥水·力大（同性）——天干作用地支，日支亥减力"))
        assertTrue(yShuSao.tongZhuNotes.contains("时干乙木克时支丑土·力大（同性）——天干作用地支，时支丑减力"))
        assertEquals(1, yShuSao.zhiLiDu.first { it.label == "时支丑" }.zhi)
        // 「兄对其嫂好」「与嫂子同床并对嫂子不好」「兄无能敢怒不敢言」——六亲取象与应事（变通之法），不判
        run {
            val old = YongShenCalculator.analyze(shuSao)
            val strength = StrengthEngine.analyze(shuSao)
            val teShu = TeShuGeJuCalculator.analyze(shuSao)
            val jb = JinBiaoCalculator.analyze(shuSao, null, Gender.MALE)
            println("[云博第十章四节十五·特殊的命局 例 乾 叔嫂同床] ${shuSao.birthDateTime} ${shuSao.fullBazi}｜云博：${yShuSao.wangShuai}｜${yShuSao.geJu}｜${yShuSao.xunKongNote}")
            println(
                "[云博第十章四节十五·特殊的命局 例 乾 叔嫂同床·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // （十五）特殊的命局 又例 乙巳 癸未 癸未 丙辰——**新盘**（讲义未标题、未附生辰——乙巳年未月之癸未日见于 1965-07-28、2025-07-13（皆辰时），
        //   据「上中学」取 1965；据「妻」以男命锚之，逆排）：「此命局从弱格，时干丙火正财为用神，丙火为妻，被坐下辰土重克必不吉。……癸水弱不克丙火，命主对妻子很好。」
        val qiQi = chartOf(s("乙"), b("巳"), s("癸"), b("未"), s("癸"), b("未"), s("丙"), b("辰"), fromYear = 1965, toYear = 1966)
        val dyQiQi = DaYunCalculator.compute(qiQi, Gender.MALE)
        val yQiQi = YunBoCalculator.analyze(qiQi, dyQiQi, Gender.MALE)
        assertEquals("1965-07-28T07:00", qiQi.birthDateTime.toString()) // 辰时
        assertEquals("出生后 6 年 10 个月 13 天起运", dyQiQi.qiYunText)
        assertEquals(listOf("壬午运", "辛巳运", "庚辰运", "己卯运"), yQiQi.yuns.take(4).map { it.yunName }) // 逆排——乙（阴年）生男（讲义未列大运）
        assertEquals("日柱癸未属甲戌旬——旬空申酉", yQiQi.xunKongNote) // 「（申酉空）」
        assertEquals(emptyList<String>(), yQiQi.kongWangNotes)
        assertEquals("食神", tenGodOfStem(qiQi.dayPillar.stem, qiQi.yearPillar.stem).chinese) // 「食」
        assertEquals("比肩", tenGodOfStem(qiQi.dayPillar.stem, qiQi.monthPillar.stem).chinese) // 「比」
        assertEquals("正财", tenGodOfStem(qiQi.dayPillar.stem, qiQi.hourPillar.stem).chinese) // 「财」——「时干丙火正财」
        assertEquals("身弱", yQiQi.wangShuai)
        // 「此命局从弱格」——时支辰为官杀、不入生扶（辰丑之于壬癸水唯日支论通根身库——2026-12-28 收窄；原宽读于此作身弱格（扶抑），与师不合）；
        //   月干癸虚浮无根——从弱格·从官杀
        assertEquals("从弱格·从官杀", yQiQi.geJu)
        assertEquals("正官", tenGodOfBranch(qiQi.dayPillar.stem, qiQi.hourPillar.branch).chinese) // 时支辰
        assertTrue(
            "${yQiQi.geJuNotes}",
            yQiQi.geJuNotes[0].endsWith("日元弱而无有力之生扶——月干癸（虚浮无根（坐下未不比不生））；克泄耗：从官杀（官杀）3字、从财（财）2字、从食伤（食伤）1字——从其旺者：从弱格·从官杀。"),
        )
        // 「时干丙火正财为用神」——用神之列（财官伤）有时干丙（正财）
        assertTrue("${yQiQi.yongShenNotes}", yQiQi.yongShenNotes.contains("财·官·伤（抑制日元）：年干乙（食神）、年支巳（正财）、月支未（七杀）、日支未（七杀）、时干丙（正财）、时支辰（正官）"))
        // 「被坐下辰土重克」——时干丙坐时支辰：丙火生辰土，被坐下辰土晦伤（引擎曰晦伤，师曰重克）；时支辰与日支未相刑
        assertTrue("${yQiQi.huaNotes}", yQiQi.huaNotes.contains("时干丙坐时支辰——丙火生辰土，辰丑土之中藏水、泄火（晦火），丙火被坐下辰土晦伤"))
        assertEquals(listOf("日支未 受伤（相刑）", "时支辰 受伤（相刑）"), yQiQi.zhiYong.first { it.pair == "日支未—时支辰" }.effects)
        // 「癸水弱不克丙火」——引擎列日干—时干之克（癸克丙·力小）与同柱日支未之克为事实；「弱不克」为师断（应事），不判
        assertTrue("${yQiQi.ganGuanXi}", yQiQi.ganGuanXi.any { it.pair == "癸（日干）—丙（时干）" && "癸克丙·力小（异性相克力小）" in it.actions })
        assertTrue(yQiQi.tongZhuNotes.contains("日支未土克日干癸水·力大（同性）——地支作用天干，日干癸减力"))
        // 「丙火为妻」「必不吉」「命主对妻子很好」——六亲取象与应事，不判
        run {
            val old = YongShenCalculator.analyze(qiQi)
            val strength = StrengthEngine.analyze(qiQi)
            val teShu = TeShuGeJuCalculator.analyze(qiQi)
            val jb = JinBiaoCalculator.analyze(qiQi, null, Gender.MALE)
            println("[云博第十章四节十五·特殊的命局 又例] ${qiQi.birthDateTime} ${qiQi.fullBazi}｜云博：${yQiQi.wangShuai}｜${yQiQi.geJu}｜${yQiQi.xunKongNote}")
            println(
                "[云博第十章四节十五·特殊的命局 又例·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // （十六）信息的同步性 例 小男孩 丁丑 辛亥 甲子 癸酉——**新盘**（讲义未附生辰——丁丑年亥月之甲子日见于 1937-12-03、1997-11-18（皆酉时），据「庚戌大运，丁亥年……
        //   此男孩被车撞伤左腿」取 1997；逆排，丁阴年生男）：「月令戌空，以年支丑土为令，甲木日元生于丑年弱，年干丁火生丑土，此甲木日元必弱。身弱辛金贴身相克不吉，易有伤灾。
        //   庚戌大运，丁亥年。丁火离开辛旺，亥离开被制不吉，庚冲甲，此男孩被车撞伤左腿。甲为阳故为左腿。」
        val xiaoNanHai = chartOf(s("丁"), b("丑"), s("辛"), b("亥"), s("甲"), b("子"), s("癸"), b("酉"), fromYear = 1997, toYear = 1998)
        val dyXiaoNanHai = DaYunCalculator.compute(xiaoNanHai, Gender.MALE)
        val yXiaoNanHai = YunBoCalculator.analyze(xiaoNanHai, dyXiaoNanHai, Gender.MALE)
        assertEquals("1997-11-18T17:00", xiaoNanHai.birthDateTime.toString()) // 酉时
        assertEquals("出生后 3 年 7 个月 29 天起运", dyXiaoNanHai.qiYunText)
        assertEquals(listOf("庚戌运", "己酉运", "戊申运", "丁未运", "丙午运"), yXiaoNanHai.yuns.take(5).map { it.yunName }) // 逆排——丁（阴年）生男
        assertEquals(listOf("七杀", "正财", "偏财", "伤官", "食神"), listOf("庚", "己", "戊", "丁", "丙").map { tenGodOfStem(xiaoNanHai.dayPillar.stem, s(it)).chinese }) // 「杀 财 才 伤 食」
        assertEquals("伤官", tenGodOfStem(xiaoNanHai.dayPillar.stem, xiaoNanHai.yearPillar.stem).chinese) // 「伤」
        assertEquals("正官", tenGodOfStem(xiaoNanHai.dayPillar.stem, xiaoNanHai.monthPillar.stem).chinese) // 「官」
        assertEquals("正印", tenGodOfStem(xiaoNanHai.dayPillar.stem, xiaoNanHai.hourPillar.stem).chinese) // 「印」
        // 「（戌亥空）」「以年支丑土为令」——月支亥空亡（讲义「月令戌空」当作「月令亥空」——月令乃亥）
        assertEquals("日柱甲子属甲子旬——旬空戌亥（局中月支亥空亡）——月令亥空亡，以年支丑为令", yXiaoNanHai.xunKongNote)
        assertEquals("月支亥空亡——月令为地方官，可以没有：月支等于没有，日元的旺衰以年支丑来确定，分析时与其他一样，看成弱即可（2）；月令空亡，年支与日支也不直接发生作用（7）", yXiaoNanHai.kongWangNotes[0])
        assertEquals("身弱", yXiaoNanHai.wangShuai) // 「甲木日元生于丑年弱」「此甲木日元必弱」
        assertEquals("身弱格（扶抑）", yXiaoNanHai.geJu) // 「身弱」（讲义未注格局之名）
        // 「年干丁火生丑土」——年干丁坐年支丑；「辛金贴身相克」——月干辛克日干甲
        assertTrue("${yXiaoNanHai.huaNotes}", yXiaoNanHai.huaNotes.contains("年干丁坐年支丑——丁火生丑土，辰丑土之中藏水、泄火（晦火），丁火被坐下丑土晦伤"))
        assertTrue("${yXiaoNanHai.ganGuanXi}", yXiaoNanHai.ganGuanXi.any { it.pair == "辛（月干）—甲（日干）" && "辛克甲·力小（异性相克力小）" in it.actions })
        // 「庚戌大运，丁亥年。丁火离开辛旺，亥离开被制不吉，庚冲甲」——运干庚冲、克日干甲，帮月干辛（辛旺）；2007 丁亥：流年干丁即命局年干丁、流年支亥即命局月支亥
        //   （来到流年上），流年支亥为运支戌所克，流年干丁克月干辛·力大
        val gengXu = yXiaoNanHai.yuns[0]
        assertEquals("2001-2010", gengXu.yearRange) // 丁亥年（2007）在其中
        assertEquals("运干庚冲命局日干甲：甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（甲之木力弱，减力大）", gengXu.chongNote)
        assertEquals(listOf("运干庚帮月干辛（同属金）", "运干庚克日干甲·力大（同性相克力大）", "运干庚生时干癸·力小（异性相生力小）"), gengXu.yunGanNotes)
        assertTrue("${gengXu.liuNianLaiYunNotes}", gengXu.liuNianLaiYunNotes.contains("2007丁亥：命局之干支来到流年上——流年干丁即命局年干丁、支亥即命局月支亥"))
        assertTrue("${gengXu.liuNianDuiYunNotes}", gengXu.liuNianDuiYunNotes.contains("2007丁亥：流年支亥被运支戌所克·土克水"))
        assertTrue("${gengXu.liuNianGanNotes}", gengXu.liuNianGanNotes.contains("2007丁亥：流年干丁克月干辛·力大（同性相克力大）"))
        assertTrue("${gengXu.liuNianZhiNotes}", gengXu.liuNianZhiNotes.any { it.startsWith("2007丁亥：流年支亥与命局年支丑、日支子成三会北方水局") })
        assertTrue("${gengXu.tianShiNotes}", gengXu.tianShiNotes.contains("2007丁亥：流年支亥即命局月支亥——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"))
        // 「被车撞伤左腿」「甲为阳故为左腿」「易有伤灾」——应事与取象，不判
        run {
            val old = YongShenCalculator.analyze(xiaoNanHai)
            val strength = StrengthEngine.analyze(xiaoNanHai)
            val teShu = TeShuGeJuCalculator.analyze(xiaoNanHai)
            val jb = JinBiaoCalculator.analyze(xiaoNanHai, null, Gender.MALE)
            println("[云博第十章四节十六·信息的同步性 例 小男孩] ${xiaoNanHai.birthDateTime} ${xiaoNanHai.fullBazi}｜云博：${yXiaoNanHai.wangShuai}｜${yXiaoNanHai.geJu}｜${yXiaoNanHai.xunKongNote}")
            println(
                "[云博第十章四节十六·信息的同步性 例 小男孩·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // （十六）信息的同步性 例2 其父 癸丑 丁巳 甲子 戊辰——**新盘**（讲义未附生辰——癸丑年巳月之甲子日见于 1973-05-28、2033-05-13（皆辰时），据「甲寅大运，丁亥年」取 1973；
        //   逆排，癸阴年生男）：「此命局格局难定，月令巳火二次受伤不旺，日支子水也受伤。综合分析此命局为身弱，取印比为用。巳火为子女。甲寅大运，丁亥年，甲生丁不吉，
        //   亥子丑三会不吉，巳火无制子女有灾。丁火泄甲木戊土无制因子女而破财。亥冲巳吉子女有灾无生命危险。……」
        val qiFu = chartOf(s("癸"), b("丑"), s("丁"), b("巳"), s("甲"), b("子"), s("戊"), b("辰"), fromYear = 1973, toYear = 1974)
        val dyQiFu = DaYunCalculator.compute(qiFu, Gender.MALE)
        val yQiFu = YunBoCalculator.analyze(qiFu, dyQiFu, Gender.MALE)
        assertEquals("1973-05-28T07:00", qiFu.birthDateTime.toString()) // 辰时
        assertEquals("出生后 7 年 5 个月 6 天起运", dyQiFu.qiYunText)
        assertEquals(listOf("丙辰运", "乙卯运", "甲寅运", "癸丑运", "壬子运"), yQiFu.yuns.take(5).map { it.yunName }) // 逆排——癸（阴年）生男
        assertEquals(listOf("食神", "劫财", "比肩", "正印", "偏印"), listOf("丙", "乙", "甲", "癸", "壬").map { tenGodOfStem(qiFu.dayPillar.stem, s(it)).chinese }) // 「食 劫 比 印 枭」
        assertEquals("正印", tenGodOfStem(qiFu.dayPillar.stem, qiFu.yearPillar.stem).chinese) // 「印」
        assertEquals("伤官", tenGodOfStem(qiFu.dayPillar.stem, qiFu.monthPillar.stem).chinese) // 「伤」
        assertEquals("偏财", tenGodOfStem(qiFu.dayPillar.stem, qiFu.hourPillar.stem).chinese) // 「才」
        assertEquals("日柱甲子属甲子旬——旬空戌亥", yQiFu.xunKongNote) // 「（戌亥空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yQiFu.kongWangNotes)
        // 「月令巳火二次受伤不旺」——年支丑泄巳（晦火）、日支子克巳；「日支子水也受伤」——子辰合绊（两方均减力）
        assertEquals(2, yQiFu.zhiLiDu.first { it.label == "月支巳" }.zhi)
        assertEquals(1, yQiFu.zhiLiDu.first { it.label == "日支子" }.zhi)
        assertTrue("${yQiFu.zhiYong}", yQiFu.zhiYong.any { it.pair == "日支子—时支辰" && it.text.startsWith("子辰合绊（墓地半合·合化水）——两方均减力") })
        // 「综合分析此命局为身弱，取印比为用」——身弱、身弱格（扶抑）；用神之列年干癸、日支子（皆正印）
        assertEquals("身弱", yQiFu.wangShuai)
        assertEquals("身弱格（扶抑）", yQiFu.geJu)
        assertTrue("${yQiFu.yongShenNotes}", yQiFu.yongShenNotes.contains("印枭·比劫（扶持日元）：年干癸（正印）、日支子（正印）"))
        assertEquals("食神", tenGodOfBranch(qiFu.dayPillar.stem, qiFu.monthPillar.branch).chinese) // 「巳火为子女」
        // 「甲寅大运，丁亥年，甲生丁不吉，亥子丑三会不吉，巳火无制子女有灾」——运干甲即命局日干甲；2007 丁亥：流年干丁泄日干甲、生时干戊；
        //   流年支亥与年支丑、日支子成三会北方水局，冲月支巳
        val jiaYin = yQiFu.yuns[2]
        assertEquals("2000-2009", jiaYin.yearRange) // 丁亥年（2007）在其中——与其子之丁亥年（2007）同步
        assertTrue("${jiaYin.laiYunNote}", jiaYin.laiYunNote.contains("运干甲即命局日干甲"))
        assertTrue("${jiaYin.liuNianLaiYunNotes}", jiaYin.liuNianLaiYunNotes.contains("2007丁亥：命局之干支来到流年上——流年干丁即命局月干丁、支亥不在命局"))
        assertTrue("${jiaYin.liuNianGanNotes}", jiaYin.liuNianGanNotes.contains("2007丁亥：流年干丁泄日干甲（日干甲生流年干丁）·力小（异性相生力小）"))
        assertTrue("${jiaYin.liuNianGanNotes}", jiaYin.liuNianGanNotes.contains("2007丁亥：流年干丁生时干戊·力小（异性相生力小）"))
        assertTrue("${jiaYin.liuNianZhiNotes}", jiaYin.liuNianZhiNotes.any { it.startsWith("2007丁亥：流年支亥与命局年支丑、日支子成三会北方水局") })
        assertTrue("${jiaYin.liuNianZhiNotes}", jiaYin.liuNianZhiNotes.any { it.startsWith("2007丁亥：流年支亥冲命局月支巳（巳亥相冲）") })
        // 「子女有灾」「因子女而破财」「无生命危险」「经常外出」「好色有外财」「工作很好」「妻子支持他而且孝顺婆婆就是能力一般」——应事与取象，不判
        run {
            val old = YongShenCalculator.analyze(qiFu)
            val strength = StrengthEngine.analyze(qiFu)
            val teShu = TeShuGeJuCalculator.analyze(qiFu)
            val jb = JinBiaoCalculator.analyze(qiFu, null, Gender.MALE)
            println("[云博第十章四节十六·信息的同步性 例2 其父] ${qiFu.birthDateTime} ${qiFu.fullBazi}｜云博：${yQiFu.wangShuai}｜${yQiFu.geJu}｜${yQiFu.xunKongNote}")
            println(
                "[云博第十章四节十六·信息的同步性 例2 其父·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // （十六）信息的同步性 例三 伟人邓某 甲辰 壬申 戊子 庚申——**第十章四节·（七）社会现实性例2 同盘重出**（讲义未标题序——承（十六）；2026-12-28 到；不另计核对数）：
        //   「此命局从弱格。年支辰土虽然生申金启了好作用，但是为日元戊土的比肩应为忌，甲木克之大吉，命主为官，甲木逢偏才壬水旺生官职不小一代君王。
        //   子水坐下逢旺生，此人当政之时人民富足科技兴国。年支辰土亦代表毛，甲木克之，辰为至高无上之高官。辰生申，邓在辰的基础上兴国安民。
        //   己卯大运，流年丙辰，己绊甲木，丙火又泄甲木，辰土无制此年辰土代表之人去世。」
        val dengXX = chartOf(s("甲"), b("辰"), s("壬"), b("申"), s("戊"), b("子"), s("庚"), b("申"), fromYear = 1904, toYear = 1904)
        val dyDengXX = DaYunCalculator.compute(dengXX, Gender.MALE)
        val yDengXX = YunBoCalculator.analyze(dengXX, dyDengXX, Gender.MALE)
        assertEquals("1904-08-22T15:00", dengXX.birthDateTime.toString()) // 申时——同四节七例2
        assertEquals("出生后 5 年 7 个月 8 天起运", dyDengXX.qiYunText)
        assertEquals(listOf("癸酉运", "甲戌运", "乙亥运", "丙子运", "丁丑运", "戊寅运", "己卯运", "庚辰运"), yDengXX.yuns.take(8).map { it.yunName }) // 顺排——甲（阳年）生男（讲义列九步，引擎排八步）
        assertEquals(listOf("正财", "七杀", "正官", "偏印", "正印", "比肩", "劫财", "食神", "伤官"), listOf("癸", "甲", "乙", "丙", "丁", "戊", "己", "庚", "辛").map { tenGodOfStem(dengXX.dayPillar.stem, s(it)).chinese }) // 「财 杀 官 枭 印 比 劫 食 伤」
        assertEquals("日柱戊子属甲申旬——旬空午未", yDengXX.xunKongNote) // 「（午未空）」
        assertEquals("身弱", yDengXX.wangShuai)
        assertEquals("从弱格·从食伤（从儿）", yDengXX.geJu) // 「（从弱格）」「此命局从弱格」——同四节七例2
        // 「年支辰土虽然生申金启了好作用，但是为日元戊土的比肩应为忌，甲木克之大吉」——年支辰生月支申；年支辰比肩（另列——辰丑不帮扶戊己土）；年干甲克年支辰
        assertEquals("年支辰土生月支申金·力大（同性相生力大）", yDengXX.zhiYong.first { it.pair == "年支辰—月支申" }.text)
        assertEquals("比肩", tenGodOfBranch(dengXX.dayPillar.stem, dengXX.yearPillar.branch).chinese)
        assertTrue("${yDengXX.yongShenNotes}", yDengXX.yongShenNotes.contains("另列（五行之名虽为比劫、印枭而不帮扶）：年支辰（比肩——辰丑不帮扶戊己土）"))
        assertTrue(yDengXX.tongZhuNotes.contains("年干甲木克年支辰土·力大（同性）——天干作用地支，年支辰减力"))
        // 「甲木逢偏才壬水旺生官职不小」——月干壬（偏财）生年干甲（七杀）；「子水坐下逢旺生」——日支子得月支申、时支申之生（申子合绊者二）
        assertEquals("月干壬生年干甲——壬水生甲木，月干壬水被年干甲木化泄", yDengXX.ganHuaNotes[0])
        assertEquals(2, yDengXX.zhiLiDu.first { it.label == "日支子" }.zeng)
        // 「己卯大运，流年丙辰，己绊甲木，丙火又泄甲木，辰土无制」——运干己合命局年干甲；1976 丙辰流年干丙泄年干甲、流年支辰即命局年支辰（来到流年上）；
        //   师曰「辰土无制」——引擎并列运支卯克年支辰、流年支辰为运支卯所克（称异待问）
        val jiMao = yDengXX.yuns[6]
        assertEquals("1970-1979", jiMao.yearRange) // 丙辰年（1976）在其中
        assertEquals("运干己合命局年干甲（甲己合化土）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", jiMao.heNote)
        assertEquals(listOf("运干己克月干壬·力小（异性相克力小）", "运干己帮日干戊（同属土）", "运干己生时干庚·力小（异性相生力小）"), jiMao.yunGanNotes)
        assertTrue("${jiMao.yunZhiShengKeNotes}", jiMao.yunZhiShengKeNotes.contains("运支卯克命局年支辰·木克土"))
        assertTrue("${jiMao.liuNianGanNotes}", jiMao.liuNianGanNotes.contains("1976丙辰：流年干丙泄年干甲（年干甲生流年干丙）·力大（同性相生力大）"))
        assertTrue("${jiMao.liuNianLaiYunNotes}", jiMao.liuNianLaiYunNotes.contains("1976丙辰：命局之干支来到流年上——流年干丙不在命局、支辰即命局年支辰"))
        assertTrue("${jiMao.liuNianDuiYunNotes}", jiMao.liuNianDuiYunNotes.contains("1976丙辰：流年支辰被运支卯所克·木克土"))
        // 「命主为官」「一代君王」「人民富足科技兴国」「年支辰土亦代表毛」「辰为至高无上之高官」「兴国安民」「辰土代表之人去世」——取象与应事（同步之验——以邓局见毛之逝），不判
        // （十七）浅谈流月 例1 彭德怀元帅 戊戌 壬戌 庚申 戊寅——**新盘**（讲义未附生辰——戊戌年戌月之庚申日见于 1898-10-24、1958-10-10（皆寅时），
        //   据「戊辰大运，己亥年……此年被罢免国防部长职务」「庚午大运……遇甲寅流年，彭元帅此年去世」取 1898；顺排，戊阳年生男）：
        //   「日支申金二次受制无力，庚金日元从弱。戌土中藏火为官克申有力，此命为官。戌旺在月令官职不小为一代英雄人物。
        //   戊辰大运，己亥年，辰冲戌为大忌，戊己混杂生身不吉。……庚午大运，从弱行比运为忌，午合绊局中二大用神戌、寅为凶，
        //   遇甲寅流年，寅午戌正合，彭元帅此年去世。时在己亥月，亥合寅，寅弱减力为水多木漂。……」
        val peng = chartOf(s("戊"), b("戌"), s("壬"), b("戌"), s("庚"), b("申"), s("戊"), b("寅"), fromYear = 1898, toYear = 1899)
        val dyPeng = DaYunCalculator.compute(peng, Gender.MALE)
        val yPeng = YunBoCalculator.analyze(peng, dyPeng, Gender.MALE)
        assertEquals("1898-10-24T03:00", peng.birthDateTime.toString()) // 寅时
        assertEquals("出生后 4 年 10 个月 10 天起运", dyPeng.qiYunText)
        assertEquals(listOf("癸亥运", "甲子运", "乙丑运", "丙寅运", "丁卯运", "戊辰运", "己巳运", "庚午运"), yPeng.yuns.take(8).map { it.yunName }) // 顺排——戊（阳年）生男
        assertEquals(listOf("伤官", "偏财", "正财", "七杀", "正官", "偏印", "正印", "比肩"), listOf("癸", "甲", "乙", "丙", "丁", "戊", "己", "庚").map { tenGodOfStem(peng.dayPillar.stem, s(it)).chinese }) // 「伤 才 财 杀 官 枭 印 比」
        assertEquals("日柱庚申属甲寅旬——旬空子丑", yPeng.xunKongNote) // 「（子丑空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yPeng.kongWangNotes)
        assertEquals("偏印", tenGodOfStem(peng.dayPillar.stem, peng.yearPillar.stem).chinese) // 「枭」
        assertEquals("食神", tenGodOfStem(peng.dayPillar.stem, peng.monthPillar.stem).chinese) // 「才」
        assertEquals("偏印", tenGodOfStem(peng.dayPillar.stem, peng.hourPillar.stem).chinese) // 「枭」
        assertEquals("身弱", yPeng.wangShuai) // 「庚金日元从弱」
        assertEquals("从弱格·从财、从食伤（从儿）", yPeng.geJu) // 「（从弱格）」——所从之名师未言
        // 「日支申金二次受制无力」——月支戌克日支申（戌中藏火克金）、时支寅冲日支申；「戌土中藏火为官克申有力」；「戌旺在月令」
        assertEquals(2, yPeng.zhiLiDu.first { it.label == "日支申" }.zhi)
        assertEquals("月支戌土克日支申金·力大（同性相克力大）——未戌土之中藏火，克金", yPeng.zhiYong.first { it.pair == "月支戌—日支申" }.text)
        assertTrue("${yPeng.zhiYong}", yPeng.zhiYong.any { it.pair == "日支申—时支寅" && it.text.startsWith("寅申相冲") })
        assertEquals(WangXiang.WANG, yPeng.zhiLiDu.first { it.label == "月支戌" }.state)
        assertTrue(
            "${yPeng.geJuNotes}",
            yPeng.geJuNotes[0].endsWith("日元弱而无有力之生扶——年干戊（不贴日干，不直接生身）、日支申（生扶、净受伤2次（无力））、时干戊（受伤（为坐支或邻干所克合冲））；克泄耗：从官杀（官杀）0字、从财（财）1字、从食伤（食伤）1字——从其旺者：从弱格·从财、从食伤（从儿）。"),
        )
        // 「戊辰大运，己亥年，辰冲戌为大忌，戊己混杂生身不吉」——运支辰冲年支戌、月支戌；运干戊生身，流年干己生身
        val wuChen = yPeng.yuns[5]
        assertEquals("1953-1962", wuChen.yearRange) // 己亥年（1959）在其中
        assertEquals(2, wuChen.yunZhiNotes.count { it.startsWith("运支辰冲命局") && it.contains("辰戌相冲") })
        assertTrue("${wuChen.yunGanNotes}", wuChen.yunGanNotes.contains("运干戊生日干庚·力大（同性相生力大）"))
        assertTrue("${wuChen.liuNianGanNotes}", wuChen.liuNianGanNotes.contains("1959己亥：流年干己生日干庚·力小（异性相生力小）"))
        assertTrue("${wuChen.liuNianGanNotes}", wuChen.liuNianGanNotes.contains("1959己亥：流年干己帮年干戊（同属土）"))
        // 「庚午大运，从弱行比运为忌，午合绊局中二大用神戌、寅为凶，遇甲寅流年，寅午戌正合」——运干庚帮日干庚；运支午合年支戌、月支戌、时支寅；
        //   1974 甲寅流年支寅与运支午、年支戌成三合火局
        val gengWu = yPeng.yuns[7]
        assertEquals("1973-1982", gengWu.yearRange) // 甲寅年（1974）在其中
        assertTrue("${gengWu.yunGanNotes}", gengWu.yunGanNotes.contains("运干庚帮日干庚（同属金）"))
        assertTrue("${gengWu.yunZhiNotes}", gengWu.yunZhiNotes.contains("运支午合命局年支戌（午戌合绊·墓地半合·合化火）——戌增力、午减力"))
        assertTrue("${gengWu.yunZhiNotes}", gengWu.yunZhiNotes.contains("运支午合命局月支戌（午戌合绊·墓地半合·合化火）——戌增力、午减力"))
        assertTrue("${gengWu.yunZhiNotes}", gengWu.yunZhiNotes.contains("运支午合命局时支寅（寅午合绊·生地半合·合化火）——午增力、寅减力"))
        assertTrue("${gengWu.liuNianZhiNotes}", gengWu.liuNianZhiNotes.any { it.startsWith("1974甲寅：流年支寅与运支午、命局年支戌成三合火局") })
        // 流月（「流月的断法与流年有很大的相同之处」）：甲寅年十二月——丙寅、丁卯、戊辰、己巳、庚午、辛未、壬申、癸酉、甲戌、乙亥、丙子、丁丑；
        //   亥月为乙亥（五虎遁：甲己之年丙作首——讲义作「己亥月」，疑讹）：「亥合寅，寅弱减力为水多木漂」——流月支亥合命局时支寅，
        //   寅在原局已受制（很弱），亦减力（水多木漂）
        val yue1974 = YunBoCalculator.liuYue(peng, dyPeng, 1974)
        assertEquals(listOf("正月", "二月", "三月", "四月", "五月", "六月", "七月", "八月", "九月", "十月", "十一月", "十二月"), yue1974.map { it.ming })
        assertEquals(listOf("寅月", "卯月", "辰月", "巳月", "午月", "未月", "申月", "酉月", "戌月", "亥月", "子月", "丑月"), yue1974.map { it.zhiMing })
        assertEquals(listOf("丙寅", "丁卯", "戊辰", "己巳", "庚午", "辛未", "壬申", "癸酉", "甲戌", "乙亥", "丙子", "丁丑"), yue1974.map { it.yueZhu })
        assertEquals("立冬 11-08 03:18 ～ 大雪 12-07 20:05", yue1974[9].qiZhi)
        assertTrue(
            "${yue1974[9].zhiNotes}",
            yue1974[9].zhiNotes.contains("十月乙亥：流月支亥合命局时支寅（寅亥合绊·六合·合化木）——寅增力、亥减力；然时支寅在原局已受制（很弱），亦减力（水多木漂）"),
        )
        assertTrue("${yue1974[9].duiNianNotes}", yue1974[9].duiNianNotes.contains("十月乙亥：流月支亥合流年支寅（寅亥合绊·六合·合化木）——寅增力、亥减力"))
        assertEquals("十月乙亥：流月干乙合命局日干庚（乙庚合化金）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", yue1974[9].heNote)
        // 流月之于大运、流年（法同流年之于大运）：正月丙寅——流月支寅合运支午、流月干丙克运干庚；十一月丙子——流月支子冲运支午、生命局时支寅
        assertTrue("${yue1974[0].duiYunNotes}", yue1974[0].duiYunNotes.contains("正月丙寅：流月支寅合运支午（寅午合绊·生地半合·合化火）——午增力、寅减力"))
        assertTrue("${yue1974[0].duiYunNotes}", yue1974[0].duiYunNotes.contains("正月丙寅：流月干丙克运干庚·力大（同性相克力大）"))
        assertTrue("${yue1974[10].duiYunNotes}", yue1974[10].duiYunNotes.contains("十一月丙子：流月支子冲运支午（子午相冲）——受冲两方均减力"))
        assertTrue("${yue1974[10].zhiShengKeNotes}", yue1974[10].zhiShengKeNotes.contains("十一月丙子：流月支子生命局时支寅·水生木"))
        assertEquals("命局之干支来到流月上——流月干丙不在命局、支寅即命局时支寅", yue1974[0].laiYueNote)
        // 同一条不重出（流月支与运支相同者，三合之条不两见）；该年不在大运之内——大运一侧不列
        assertEquals(yue1974[4].zhiNotes.size, yue1974[4].zhiNotes.distinct().size)
        assertTrue(YunBoCalculator.liuYue(peng, null, 1974).all { it.duiYunNotes.isEmpty() })
        // 「为一代英雄人物」「被罢免国防部长职务」「此年去世」「最终因病去世」——应事与取象，不判
        run {
            val old = YongShenCalculator.analyze(peng)
            val strength = StrengthEngine.analyze(peng)
            val teShu = TeShuGeJuCalculator.analyze(peng)
            val jb = JinBiaoCalculator.analyze(peng, null, Gender.MALE)
            println("[云博第十章四节十七·浅谈流月 例1 彭德怀元帅] ${peng.birthDateTime} ${peng.fullBazi}｜云博：${yPeng.wangShuai}｜${yPeng.geJu}｜${yPeng.xunKongNote}")
            println(
                "[云博第十章四节十七·浅谈流月 例1 彭德怀元帅·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // （十七）浅谈流月 例2 乾 丙申 辛丑 戊戌 癸亥——**新盘**（讲义未附生辰——丙申年丑月之戊戌日唯 1957-01-26 亥时（1896–1897 年之丑月无戊戌日）；
        //   顺排，丙（阳年）生男）：
        //   「日支戌土一次受制，戊土日元身弱不从。
        //   丙午大运，甲申年，午火克申金必为凶。那种认为午火为虚神不与命局发生作用是错误的。午申正克，申金受伤丑土无制大凶，命主当年因病而亡。
        //   时在壬申月己卯日寅时，寅申相冲，卯合戌。虽为申月申却不旺，己卯日为申酉空，命主在申金最弱之时而亡。」
        val bingShen = chartOf(s("丙"), b("申"), s("辛"), b("丑"), s("戊"), b("戌"), s("癸"), b("亥"), fromYear = 1957, toYear = 1957)
        val dyBingShen = DaYunCalculator.compute(bingShen, Gender.MALE)
        val yBingShen = YunBoCalculator.analyze(bingShen, dyBingShen, Gender.MALE)
        assertEquals("1957-01-26T21:00", bingShen.birthDateTime.toString()) // 亥时
        assertEquals("出生后 2 年 10 个月 5 天起运", dyBingShen.qiYunText)
        assertEquals(listOf("壬寅运", "癸卯运", "甲辰运", "乙巳运", "丙午运"), yBingShen.yuns.take(5).map { it.yunName }) // 顺排——丙（阳年）生男
        assertEquals(listOf("偏财", "正财", "七杀", "正官", "偏印"), listOf("壬", "癸", "甲", "乙", "丙").map { tenGodOfStem(bingShen.dayPillar.stem, s(it)).chinese }) // 「才 财 杀 官 枭」
        assertEquals("日柱戊戌属甲午旬——旬空辰巳", yBingShen.xunKongNote) // 讲义注「（午未空）」——戊戌日在甲午旬、旬空辰巳，与讲义不合，待师示
        assertEquals(emptyList<String>(), yBingShen.kongWangNotes) // 局中无旬空之支
        assertEquals("偏印", tenGodOfStem(bingShen.dayPillar.stem, bingShen.yearPillar.stem).chinese) // 「枭」
        assertEquals("伤官", tenGodOfStem(bingShen.dayPillar.stem, bingShen.monthPillar.stem).chinese) // 「伤」
        assertEquals("正财", tenGodOfStem(bingShen.dayPillar.stem, bingShen.hourPillar.stem).chinese) // 「财」
        // 「日支戌土一次受制，戊土日元身弱不从」「（身弱格）」——丑戌互刑，日支戌受制一次犹可用——身弱格（扶抑）
        assertEquals(1, yBingShen.zhiLiDu.first { it.label == "日支戌" }.zhi)
        assertEquals("丑戌互刑——两方均受伤", yBingShen.zhiYong.first { it.pair == "月支丑—日支戌" }.text)
        assertEquals("身弱", yBingShen.wangShuai)
        assertEquals("身弱格（扶抑）", yBingShen.geJu)
        assertTrue(
            "${yBingShen.geJuNotes}",
            yBingShen.geJuNotes[0].endsWith("本局：日元弱而犹有力之生扶——日支戌（生扶、净受伤1次（犹可用））；无力之生扶：年干丙（不贴日干，不直接生身）；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"),
        )
        // 「丙午大运，甲申年，午火克申金」「午申正克」——运支午克年支申；2004 甲申流年支申（即年支申——来到流年上）被运支午所克
        val bingWuBingShen = yBingShen.yuns[4]
        assertEquals("1999-2008", bingWuBingShen.yearRange) // 甲申年（2004）在其中
        assertTrue("${bingWuBingShen.yunZhiShengKeNotes}", bingWuBingShen.yunZhiShengKeNotes.contains("运支午克命局年支申·火克金"))
        assertTrue("${bingWuBingShen.liuNianDuiYunNotes}", bingWuBingShen.liuNianDuiYunNotes.contains("2004甲申：流年支申被运支午所克·火克金"))
        assertTrue("${bingWuBingShen.liuNianLaiYunNotes}", bingWuBingShen.liuNianLaiYunNotes.contains("2004甲申：命局之干支来到流年上——流年干甲不在命局、支申即命局年支申"))
        // 「那种认为午火为虚神不与命局发生作用是错误的」——运支午不在命局，其合、克、泄之条俱列（第十章四节·（十四）论虚实）
        assertTrue("${bingWuBingShen.laiYunNote}", bingWuBingShen.laiYunNote.contains("运干丙即命局年干丙、支午不在命局"))
        assertTrue(
            "${bingWuBingShen.yunZhiNotes}",
            bingWuBingShen.yunZhiNotes.contains("运支午合命局日支戌（午戌合绊·墓地半合·合化火）——戌增力、午减力；然日支戌在原局已受制（很弱），亦减力（火多土焦）"),
        )
        assertTrue("${bingWuBingShen.yunZhiShengKeNotes}", bingWuBingShen.yunZhiShengKeNotes.contains("运支午泄于命局月支丑——辰丑土之中藏水，不克水、泄火（晦火）"))
        // 「申金受伤丑土无制」——命局「月支丑土生年支申金」（丑泄于申——师所谓申「制」丑）；2004 甲申流年支申泄月支丑
        assertEquals("月支丑土生年支申金·力小（异性相生力小）", yBingShen.zhiYong.first { it.pair == "年支申—月支丑" }.text)
        assertTrue("${bingWuBingShen.liuNianZhiShengKeNotes}", bingWuBingShen.liuNianZhiShengKeNotes.contains("2004甲申：流年支申泄命局月支丑（命局月支丑生申）"))
        assertTrue("${bingWuBingShen.liuNianZhiShengKeNotes}", bingWuBingShen.liuNianZhiShengKeNotes.contains("2004甲申：流年支申被命局日支戌所克——未戌土之中藏火，克金"))
        // 「时在壬申月」——流月（甲申年十二月：丙寅、丁卯、戊辰、己巳、庚午、辛未、壬申、癸酉、甲戌、乙亥、丙子、丁丑）：七月壬申；
        //   引擎于此月所列：流月支申即命局年支申（来到流月上），为运支午所克、为命局日支戌所克（未戌土之中藏火，克金）——师曰「虽为申月申却不旺」
        val yue2004 = YunBoCalculator.liuYue(bingShen, dyBingShen, 2004)
        assertEquals(listOf("丙寅", "丁卯", "戊辰", "己巳", "庚午", "辛未", "壬申", "癸酉", "甲戌", "乙亥", "丙子", "丁丑"), yue2004.map { it.yueZhu })
        assertEquals("七月", yue2004[6].ming)
        assertEquals("申月", yue2004[6].zhiMing)
        assertEquals("立秋 08-07 12:20 ～ 白露 09-07 15:13", yue2004[6].qiZhi)
        assertEquals("命局之干支来到流月上——流月干壬不在命局、支申即命局年支申", yue2004[6].laiYueNote)
        assertTrue("${yue2004[6].duiYunNotes}", yue2004[6].duiYunNotes.contains("七月壬申：流月支申被运支午所克·火克金"))
        assertTrue("${yue2004[6].zhiShengKeNotes}", yue2004[6].zhiShengKeNotes.contains("七月壬申：流月支申被命局日支戌所克——未戌土之中藏火，克金"))
        assertTrue("${yue2004[6].zhiShengKeNotes}", yue2004[6].zhiShengKeNotes.contains("七月壬申：流月支申泄命局月支丑（命局月支丑生申）"))
        // 「己卯日」「寅时」「己卯日为申酉空」——历法事实：2004-08-28 己卯日，寅时之时柱丙寅；己卯日在甲戌旬——旬空申酉。
        //   流日、流时之作用（「寅申相冲，卯合戌」「虽为申月申却不旺」）——师于此例首及流日、流时，未言通则，引擎未开流日接口（待师授）；
        //   同式之条引擎于流月有之（正月丙寅寅申相冲、二月丁卯卯戌合绊），姑录之以备
        val jiMaoRi = chartOf(s("甲"), b("申"), s("壬"), b("申"), s("己"), b("卯"), s("丙"), b("寅"), fromYear = 2004, toYear = 2004)
        assertEquals("2004-08-28T03:00", jiMaoRi.birthDateTime.toString()) // 己卯日寅时（03:00 起）
        assertEquals(listOf("申", "酉"), YunBoCalculator.xunKongOf(jiMaoRi).map { it.chinese }) // 「己卯日为申酉空」
        assertTrue("${yue2004[0].zhiNotes}", yue2004[0].zhiNotes.contains("正月丙寅：流月支寅冲命局年支申（寅申相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；流月冲命局，命局中之支受伤"))
        assertTrue("${yue2004[1].zhiNotes}", yue2004[1].zhiNotes.contains("二月丁卯：流月支卯合命局日支戌（卯戌合绊·六合·合化火）——两方均减力"))
        // 「必为凶」「大凶」「命主当年因病而亡」「命主在申金最弱之时而亡」——吉凶与应期，不判
        run {
            val old = YongShenCalculator.analyze(bingShen)
            val strength = StrengthEngine.analyze(bingShen)
            val teShu = TeShuGeJuCalculator.analyze(bingShen)
            val jb = JinBiaoCalculator.analyze(bingShen, null, Gender.MALE)
            println("[云博第十章四节十七·浅谈流月 例2] ${bingShen.birthDateTime} ${bingShen.fullBazi}｜云博：${yBingShen.wangShuai}｜${yBingShen.geJu}｜${yBingShen.xunKongNote}")
            println(
                "[云博第十章四节十七·浅谈流月 例2·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
    }

    @Test
    fun `空亡填实法则 大运支不为空 唯与局中空亡之月支时支相同者亦空 逢流年刑冲合则填实`() {
        fun s(c: String) = HeavenlyStem.entries.first { it.chinese == c }
        fun b(c: String) = EarthlyBranch.entries.first { it.chinese == c }
        fun k(vararg names: String) = BaziResult(
            Pillar(s(names[0]), b(names[1])), Pillar(s(names[2]), b(names[3])), Pillar(s(names[4]), b(names[5])), Pillar(s(names[6]), b(names[7])),
            LocalDateTime.of(1984, 2, 15, 12, 0),
        )
        // 第十章四节·一（一）4「大运支出现空亡不为空」；6「大运支与命局中月支、时支相同，月支、时支为空时则大运支亦空」；
        //   5「大运支，命局中月支，时支空亡时逢流年刑、冲、合后应与正常的作用关系论」——首到时已授诸例无运支与空亡之月支、时支相同者，以合成盘锚定
        //   （第十章四节一例三 湖南毛某 癸巳 甲子 丁酉 甲辰 之后到——丙辰运同此式，见 YunBoAnLiTest 之大方法）
        // 合成盘 壬子 甲辰 壬寅 乙巳（日柱壬寅属甲午旬——旬空辰巳：月支辰、时支巳皆空亡）；壬年男顺排——首运乙巳：
        //   运支巳与时支巳相同——大运支亦空；次运丙午不在旬空——不空
        val a = k("壬", "子", "甲", "辰", "壬", "寅", "乙", "巳")
        val ya = YunBoCalculator.analyze(a, DaYunCalculator.compute(a, Gender.MALE), Gender.MALE)
        assertEquals("日柱壬寅属甲午旬——旬空辰巳（局中月支辰、时支巳空亡）——月令辰空亡，以年支子为令", ya.xunKongNote)
        assertEquals(listOf("乙巳运", "丙午运"), ya.yuns.take(2).map { it.yunName })
        val yiSi = ya.yuns.first()
        assertEquals("运支巳与局中空亡之时支巳相同——月支、时支为空时则大运支亦空（第十章四节·一（一）6）：空则不作用于人，逢流年刑、冲、合则填实（见「空亡填实」）", yiSi.yunKongNote)
        assertTrue("${yiSi.yunZhiNotes}", yiSi.yunZhiNotes.isNotEmpty() && yiSi.yunZhiNotes.all { it.endsWith("——运支巳空亡（空亡填实法则6），填实之年后方论") })
        assertTrue("${yiSi.yunZhiShengKeNotes}", yiSi.yunZhiShengKeNotes.all { it.endsWith("——运支巳空亡（空亡填实法则6），填实之年后方论") })
        // 填实之年：流年支与空亡之运支巳（并时支巳）——寅年刑（巳火于子年不旺，论刑）、申年合、亥年冲
        assertTrue("${yiSi.tianShiNotes}", yiSi.tianShiNotes.any { it.contains("流年支寅刑命局时支巳、运支巳（寅巳（巳火弱，论刑））") })
        assertTrue("${yiSi.tianShiNotes}", yiSi.tianShiNotes.any { it.contains("流年支申合命局时支巳、运支巳（巳申合绊（六合））") })
        assertTrue("${yiSi.tianShiNotes}", yiSi.tianShiNotes.any { it.contains("流年支亥冲命局时支巳、运支巳（巳亥相冲）") })
        assertEquals("", ya.yuns[1].yunKongNote) // 丙午运：运支午不在旬空
        assertTrue("${ya.yuns[1].yunZhiNotes}", ya.yuns[1].yunZhiNotes.none { it.contains("填实之年后方论") })
        // 运支在旬空而与局中空亡之支不同者不为空：壬子 甲辰 壬寅 乙未（唯月支辰空亡）——首运乙巳，巳虽在旬空而不空
        val c = k("壬", "子", "甲", "辰", "壬", "寅", "乙", "未")
        val yc = YunBoCalculator.analyze(c, DaYunCalculator.compute(c, Gender.MALE), Gender.MALE)
        assertEquals("运支巳虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", yc.yuns.first().yunKongNote)
        assertTrue("${yc.yuns.first().yunZhiNotes}", yc.yuns.first().yunZhiNotes.none { it.contains("填实之年后方论") })
    }

    @Test
    fun `云博案例锚点续二 第十一章六亲诸例`() {
        fun s(c: String) = HeavenlyStem.entries.first { it.chinese == c }
        fun b(c: String) = EarthlyBranch.entries.first { it.chinese == c }
        // 第十一章一节·父母 一、父母有能力为官 例1 学生冯某 丁巳 癸丑 壬午 壬寅——**新盘**（讲义未附生辰——丁巳年丑月之壬寅时见于 1918-02-04、1978-01-20，
        //   皆寅时，据「学生冯某」取 1978；逆排——丁（阴年）生男）：
        //   「壬水日元生于丑月虽不旺，但坐下午火生于丑月弱极逢寅木生而不起。时支寅木生于丑月很弱生午火之力不大，年支巳火生于丑月弱又被丑土克，
        //   壬水日元从强，时支寅木亦为用神。
        //   午火偏财为父，被壬水克制其父为官，且官职不小。局中无印，财印不作用父母感情好。无印生身母亲能力一般。
        //   在壬子大运中午火偏财受制父亲官运顺畅。」
        val feng = chartOf(s("丁"), b("巳"), s("癸"), b("丑"), s("壬"), b("午"), s("壬"), b("寅"), fromYear = 1978, toYear = 1978)
        val dyFeng = DaYunCalculator.compute(feng, Gender.MALE)
        val yFeng = YunBoCalculator.analyze(feng, dyFeng, Gender.MALE)
        assertEquals("1978-01-20T03:00", feng.birthDateTime.toString()) // 寅时
        assertEquals("出生后 4 年 8 个月 11 天起运", dyFeng.qiYunText)
        assertEquals(listOf("壬子运", "辛亥运", "庚戌运", "己酉运", "戊申运"), yFeng.yuns.take(5).map { it.yunName }) // 逆排——丁（阴年）生男
        assertEquals(listOf("比肩", "正印", "偏印", "正官", "七杀"), listOf("壬", "辛", "庚", "己", "戊").map { tenGodOfStem(feng.dayPillar.stem, s(it)).chinese }) // 「比 印 枭 官 杀」
        assertEquals("日柱壬午属甲戌旬——旬空申酉", yFeng.xunKongNote) // 「（申酉空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yFeng.kongWangNotes)
        assertEquals("正财", tenGodOfStem(feng.dayPillar.stem, feng.yearPillar.stem).chinese) // 「财」
        assertEquals("劫财", tenGodOfStem(feng.dayPillar.stem, feng.monthPillar.stem).chinese) // 「劫」
        assertEquals("比肩", tenGodOfStem(feng.dayPillar.stem, feng.hourPillar.stem).chinese) // 「比」
        // 「壬水日元生于丑月虽不旺」「（从强格）」「壬水日元从强」——**旺衰、格局皆不合**：引擎以月令丑不帮扶以弱论（辰丑之于壬癸水唯日支论通根身库——
        //   他位之丑为官杀），月干癸为年干丁所冲、时干壬虚浮无根——无有力之生扶，作从弱格·从财；师以午火、寅木、巳火皆弱而断从强——
        //   令不帮扶而克泄耗皆弱时何以从强，待师示
        assertEquals("身弱", yFeng.wangShuai)
        assertEquals("从弱格·从财", yFeng.geJu)
        assertEquals("第七章·一：月令为命局干支旺衰之主宰——壬水生丑月，令为日主之官杀，以弱论：日主弱", yFeng.wangShuaiNote)
        assertTrue(
            "${yFeng.geJuNotes}",
            yFeng.geJuNotes[0].endsWith("本局：日元弱而无有力之生扶——月干癸（受伤（为坐支或邻干所克合冲））、时干壬（虚浮无根（坐下寅不比不生））；克泄耗：从官杀（官杀）1字、从财（财）3字、从食伤（食伤）1字——从其旺者：从弱格·从财。"),
        )
        assertEquals(listOf("丁癸相冲——相冲双方均减力，旺者减力小，弱者减力大（癸之水力弱，减力大）", "癸克丁·力大（同性相克力大）"), yFeng.ganGuanXi[0].actions) // 月干癸为年干丁所冲——「受伤」之由
        // 「坐下午火生于丑月弱极逢寅木生而不起」「时支寅木……很弱生午火之力不大」——寅午生地半合：午得生一次、又受制二次（丑泄午〔晦火〕、日干壬克午），
        //   相合之季令弱者（午）受伤力重；「年支巳火生于丑月弱又被丑土克」——引擎作「月支丑泄年支巳」（晦火——师曰克）
        assertEquals(WangXiang.XIU, yFeng.zhiLiDu.first { it.label == "日支午" }.state)
        assertEquals(1, yFeng.zhiLiDu.first { it.label == "日支午" }.zeng)
        assertEquals(2, yFeng.zhiLiDu.first { it.label == "日支午" }.zhi)
        assertEquals(WangXiang.QIU, yFeng.zhiLiDu.first { it.label == "时支寅" }.state)
        assertEquals(WangXiang.XIU, yFeng.zhiLiDu.first { it.label == "年支巳" }.state)
        assertEquals("寅午合绊（生地半合·合化火）——日支午增力、时支寅减力〔第十章·二：相合为双方均受伤，时支寅旺受伤力轻、日支午弱受伤力重〕", yFeng.zhiYong.first { it.pair == "日支午—时支寅" }.text)
        assertEquals("月支丑泄日支午——辰丑土之中藏水，不克水、泄火（晦火），午火减力", yFeng.zhiYong.first { it.pair == "月支丑—日支午" }.text)
        assertEquals("月支丑泄年支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", yFeng.zhiYong.first { it.pair == "年支巳—月支丑" }.text)
        // 「时支寅木亦为用神」——引擎从弱格用财、官、伤：时支寅（食神）在用之列
        assertEquals("财·官·伤（抑制日元）：年干丁（正财）、年支巳（偏财）、月支丑（正官）、日支午（正财）、时支寅（食神）", yFeng.yongShenNotes[2])
        // 「午火偏财为父」——壬水日元，午之本气丁为正财，偏财为年支巳（称异待问）；「被壬水克制」——日干壬克日支午
        assertEquals("偏财", tenGodOfBranch(feng.dayPillar.stem, feng.yearPillar.branch).chinese)
        assertEquals("正财", tenGodOfBranch(feng.dayPillar.stem, feng.dayPillar.branch).chinese)
        // 月柱癸丑——水干坐丑者不以克论（第六章·5「辰丑土之中藏水，不克水」——判法早已然之，注自 2026-12-28 从之）
        assertEquals(
            listOf(
                "月支丑土不克月干癸水——辰丑土之中藏水，不克水（第六章·5）",
                "日干壬水克日支午火·力大（同性）——天干作用地支，日支午减力",
            ),
            yFeng.tongZhuNotes,
        )
        // 六亲取法·父母（明文「以偏财为父，正印为母……正财为继父」）：父——偏财年支巳，正财（继父）年干丁、日支午；母——局中无印（「局中无印」）
        assertEquals(
            "父——偏财为父：年支巳（用神；地支主内——内部环境；受制1次；季令处休之地）；继父——正财：年干丁（用神；天干主外——外部环境；为月干癸所克；季令处休之地）、日支午（用神；地支主内——内部环境；受制2次、得生1次；季令处休之地）",
            yFeng.liuQinNotes[1],
        )
        assertEquals("母——正印、偏印：局中无（母星不现）", yFeng.liuQinNotes[2])
        assertTrue("${yFeng.queShiNotes}", yFeng.queShiNotes.contains("局中无印枭（金）：无金克木（食伤：时支寅）；无金泄土（官杀：月支丑）；无金生水（比劫：月干癸、时干壬）"))
        // 「在壬子大运中午火偏财受制」——运支子冲日支午；并运干壬合年干丁、克年干丁，运支子克年支巳
        val renZi = yFeng.yuns[0]
        assertEquals("1982-1991", renZi.yearRange)
        assertTrue("${renZi.yunZhiNotes}", renZi.yunZhiNotes.contains("运支子冲命局日支午（子午相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        assertTrue("${renZi.yunZhiShengKeNotes}", renZi.yunZhiShengKeNotes.contains("运支子克命局年支巳·水克火"))
        assertTrue("${renZi.yunGanNotes}", renZi.yunGanNotes.contains("运干壬克年干丁·力小（异性相克力小）"))
        assertEquals("运干壬合命局年干丁（丁壬合化木）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", renZi.heNote)
        // 「其父为官，且官职不小」「父母感情好」「母亲能力一般」「父亲官运顺畅」——取象与吉凶应期，不判
        run {
            val old = YongShenCalculator.analyze(feng)
            val strength = StrengthEngine.analyze(feng)
            val teShu = TeShuGeJuCalculator.analyze(feng)
            val jb = JinBiaoCalculator.analyze(feng, null, Gender.MALE)
            println("[云博第十一章一节·父母例1 学生冯某] ${feng.birthDateTime} ${feng.fullBazi}｜云博：${yFeng.wangShuai}｜${yFeng.geJu}｜${yFeng.xunKongNote}")
            println(
                "[云博第十一章一节·父母例1 学生冯某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 一、父母有能力为官 例2 乾 乙亥 癸未 乙丑 己卯——**新盘**（讲义未附生辰——乙亥年未月之己卯时唯 1995-08-02 卯时
        //   （1955、2035 年之未月无此日柱）；逆排——乙（阴年）生男）：
        //   「乙木日元生于未月弱，时支卯木无伤可帮扶乙木。月干癸水可生日元，乙木日元弱却不从弱，属身弱用印比。
        //   局中未土、丑土、己土偏财皆为父。未丑相冲，未丑偏财皆受制，卯木又克丑土，己土，偏财忌神受制父亲为官有能力。其中己土偏财代表外部环境
        //   可断成父为官经常外出，丑未土代表内部环境，父亲在当地为官。实际此人之父为一正处级干部，很有工作能力。」
        val yiHai = chartOf(s("乙"), b("亥"), s("癸"), b("未"), s("乙"), b("丑"), s("己"), b("卯"), fromYear = 1995, toYear = 1996)
        val dyYiHai = DaYunCalculator.compute(yiHai, Gender.MALE)
        val yYiHai = YunBoCalculator.analyze(yiHai, dyYiHai, Gender.MALE)
        assertEquals("1995-08-02T05:00", yiHai.birthDateTime.toString()) // 卯时
        assertEquals("出生后 8 年 5 个月 5 天起运", dyYiHai.qiYunText)
        assertEquals(listOf("壬午运", "辛巳运", "庚辰运", "己卯运", "戊寅运"), yYiHai.yuns.take(5).map { it.yunName }) // 逆排——乙（阴年）生男
        assertEquals(listOf("比肩", "偏印", "偏财"), listOf("乙", "癸", "己").map { tenGodOfStem(yiHai.dayPillar.stem, s(it)).chinese }) // 「比 枭 日元 才」
        assertEquals("日柱乙丑属甲子旬——旬空戌亥", yYiHai.xunKongNote) // 「（戌亥空）」
        assertEquals(listOf("年支亥虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"), yYiHai.kongWangNotes) // 年支亥不以空亡论
        // 「乙木日元生于未月弱」「（身弱用印比）」「乙木日元弱却不从弱」——身弱·身弱格（扶抑）：乙为阴干而生于墓月（未为木之墓）、未为丑所冲受制一次——
        //   以弱论（此前此式作「待决」——师此例决之）；「时支卯木无伤可帮扶乙木」——时支卯（生扶、无伤）；「月干癸水可生日元」——「癸生乙·力大」，
        //   惟月干癸坐未无根，引擎列于无力之生扶（称异——结局同）
        assertEquals("身弱", yYiHai.wangShuai)
        assertEquals("身弱格（扶抑）", yYiHai.geJu)
        assertTrue(
            "${yYiHai.wangShuaiNote}",
            yYiHai.wangShuaiNote.endsWith("仍以弱论；乙为阴干而生于墓月（未为木之墓）——四土即论土又论日主之同类：师曰「乙木日元生于未月弱」（第十一章一节一例2），以弱论；第七章例二十一「丁火日元生于戌月偏旺……月令戌土即论土也论火」为异，何以别之待师示：日主弱"),
        )
        assertTrue(
            "${yYiHai.geJuNotes}",
            yYiHai.geJuNotes[0].endsWith("本局：日元弱而犹有力之生扶——时支卯（生扶、无伤）；无力之生扶：年干乙（不贴日干，不直接生身）、年支亥（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、月干癸（虚浮无根（坐下未不比不生））；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"),
        )
        assertEquals(WangXiang.QIU, yYiHai.zhiLiDu.first { it.label == "时支卯" }.state)
        assertEquals(0, yYiHai.zhiLiDu.first { it.label == "时支卯" }.zhi) // 「无伤」
        assertEquals(listOf("癸生乙·力大（同性相生力大）"), yYiHai.ganGuanXi[1].actions) // 「月干癸水可生日元」
        // 「局中未土、丑土、己土偏财皆为父」——月支未、日支丑、时干己本气皆偏财；「未丑相冲，未丑偏财皆受制」；「卯木又克丑土，己土」
        assertEquals("财·官·伤（抑制日元）：月支未（偏财）、日支丑（偏财）、时干己（偏财）", yYiHai.yongShenNotes[2])
        assertEquals("丑未相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（二者之力均）", yYiHai.zhiYong.first { it.pair == "月支未—日支丑" }.text)
        assertEquals(1, yYiHai.zhiLiDu.first { it.label == "月支未" }.zhi)
        assertEquals(3, yYiHai.zhiLiDu.first { it.label == "日支丑" }.zhi) // 丑未相冲、时支卯克、日干乙克
        assertEquals("时支卯木克日支丑土·力大（同性相克力大）", yYiHai.zhiYong.first { it.pair == "时支卯—日支丑" }.text)
        assertTrue("${yYiHai.tongZhuNotes}", yYiHai.tongZhuNotes.contains("时支卯木克时干己土·力大（同性）——地支作用天干，时干己减力")) // 「卯木又克……己土」
        // 六亲取法·父母：偏财之字皆为父（地支者主内、天干者主外）；母——正印年支亥，偏印月干癸（继母或干妈）
        assertEquals(
            "父——偏财为父：月支未（忌神；地支主内——内部环境；受制1次；季令处旺之地）、日支丑（忌神；地支主内——内部环境；受制3次；季令处旺之地）、" +
                "时干己（忌神；天干主外——外部环境；为坐下时支卯所克、为日干乙所克；季令处旺之地）；继父——正财：局中无",
            yYiHai.liuQinNotes[1],
        )
        assertEquals(
            "母——正印为母：年支亥（用神；地支主内——内部环境；受制1次；季令处死之地）；继母或干妈——偏印：月干癸（用神；天干主外——外部环境；为坐下月支未所克、泄于年干乙、泄于日干乙；季令处死之地）——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；生身与否（以格局之判为据）：年支亥不生身（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、月干癸不生身（虚浮无根（坐下未不比不生））；所应何事——继母、干妈、养母——视命局组合而定，不判",
            yYiHai.liuQinNotes[2],
        )
        // 「偏财忌神受制父亲为官有能力」「父为官经常外出」「父亲在当地为官」「此人之父为一正处级干部，很有工作能力」——吉凶、取象与应事，不判
        run {
            val old = YongShenCalculator.analyze(yiHai)
            val strength = StrengthEngine.analyze(yiHai)
            val teShu = TeShuGeJuCalculator.analyze(yiHai)
            val jb = JinBiaoCalculator.analyze(yiHai, null, Gender.MALE)
            println("[云博第十一章一节·父母 一例2 乾] ${yiHai.birthDateTime} ${yiHai.fullBazi}｜云博：${yYiHai.wangShuai}｜${yYiHai.geJu}｜${yYiHai.xunKongNote}")
            println(
                "[云博第十一章一节·父母 一例2 乾·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 一、父母有能力为官 例3 北京某市长之子 甲寅 丁卯 己巳 癸酉——**同盘重出**（第十章三节·六亲作用论例六 易友王吉海提供一命例；
        //   1974-03-29 酉时，同柱另见 2034-03-14；前未标乾坤，今据题「……之子」锚乾造——顺排；核对数不另计）：
        //   「己土日元生于卯月弱，月干丁火印星与日支巳火印星均可化官生身为用神。身弱用印比。
        //   局中时干癸水偏财忌神为父亲，在局中被日元己土克制大吉，父亲为官。也可以看成己土是癸水的官星，日元己土又有丁、巳火生身不弱克癸水偏财有力，
        //   父为官不小。癸水不克丁火吉，父亲不但为官而且财运很好。」
        val jiaYin = chartOf(s("甲"), b("寅"), s("丁"), b("卯"), s("己"), b("巳"), s("癸"), b("酉"), fromYear = 1974, toYear = 1975)
        val dyJiaYin = DaYunCalculator.compute(jiaYin, Gender.MALE)
        val yJiaYin = YunBoCalculator.analyze(jiaYin, dyJiaYin, Gender.MALE)
        assertEquals("1974-03-29T17:00", jiaYin.birthDateTime.toString()) // 酉时
        assertEquals("出生后 2 年 3 个月 5 天起运", dyJiaYin.qiYunText)
        assertEquals(listOf("戊辰运", "己巳运", "庚午运", "辛未运", "壬申运"), yJiaYin.yuns.take(5).map { it.yunName }) // 顺排——甲（阳年）生男
        assertEquals(listOf("正官", "偏印", "偏财"), listOf("甲", "丁", "癸").map { tenGodOfStem(jiaYin.dayPillar.stem, s(it)).chinese }) // 「官 枭 日元 才」
        assertEquals("日柱己巳属甲子旬——旬空戌亥", yJiaYin.xunKongNote) // 「（戌亥空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yJiaYin.kongWangNotes)
        // 「己土日元生于卯月弱」「身弱用印比」——身弱·身弱格（扶抑）（前例已合）；「月干丁火印星与日支巳火印星均可化官生身为用神」——月干丁、日支巳皆有力之印
        assertEquals("身弱", yJiaYin.wangShuai)
        assertEquals("身弱格（扶抑）", yJiaYin.geJu)
        assertTrue(
            "${yJiaYin.geJuNotes}",
            yJiaYin.geJuNotes[0].endsWith("本局：日元弱而犹有力之生扶——月干丁（贴日干、坐下有根、无伤——有力）、日支巳（生扶、无伤）；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"),
        )
        assertEquals("印枭·比劫（扶持日元）：月干丁（偏印）、日支巳（正印）", yJiaYin.yongShenNotes[1])
        assertEquals(listOf("甲生丁·力小（异性相生力小）"), yJiaYin.ganGuanXi[0].actions) // 年干甲生月干丁——官生印
        assertEquals(listOf("丁生己·力大（同性相生力大）"), yJiaYin.ganGuanXi[1].actions) // 「丁……火生身」
        assertEquals("财·官·伤（抑制日元）：年干甲（正官）、年支寅（正官）、月支卯（七杀）、时干癸（偏财）、时支酉（食神）", yJiaYin.yongShenNotes[2])
        assertEquals(listOf("己克癸·力大（同性相克力大）"), yJiaYin.ganGuanXi[2].actions) // 「时干癸水偏财忌神为父亲，在局中被日元己土克制」
        assertTrue("${yJiaYin.huaNotes}", yJiaYin.huaNotes.contains("时支酉生时干癸——酉金生癸水，时支酉金被时干癸水化泄")) // 前例「癸水偏财坐下逢生不弱」
        // 「癸水不克丁火」——天干以相邻论：时干癸与月干丁隔位，不相作用（局中干关系唯年干—月干、月干—日干、日干—时干三条）
        assertEquals(listOf("年干—月干", "月干—日干", "日干—时干"), yJiaYin.ganGuanXi.map { it.label })
        // 六亲取法·父母：父——偏财时干癸（忌神；天干主外；得坐下时支酉之生、为日干己所克）；母——正印日支巳，偏印月干丁（继母或干妈）
        assertEquals(
            "父——偏财为父：时干癸（忌神；天干主外——外部环境；得坐下时支酉之生、为日干己所克；季令处休之地）；继父——正财：局中无",
            yJiaYin.liuQinNotes[1],
        )
        assertEquals(
            "母——正印为母：日支巳（用神；地支主内——内部环境；受制1次、得生1次；季令处相之地）；继母或干妈——偏印：月干丁（用神；天干主外——外部环境；得坐下月支卯之生、得年干甲之生、泄于日干己；季令处相之地）——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；生身与否（以格局之判为据）：日支巳生身、月干丁生身；所应何事——继母、干妈、养母——视命局组合而定，不判",
            yJiaYin.liuQinNotes[2],
        )
        // 「父亲为官」「也可以看成己土是癸水的官星」（以父星为日主之变通取象——四节·（九）变通规律）「父为官不小」「财运很好」——取象与吉凶，不判
        // 第十一章一节·父母 一、4 绥凌某局长之子 戊辰 壬戌 甲辰 甲子（讲义题作「4：绥凌某局长之子」）——**新盘**（讲义未附生辰与大运——戊辰年戌月之甲子时
        //   见于 1928-10-31、1988-10-16，皆子时，据「绥凌某局长之子」取 1988；顺排——戊（阳年）生男）：
        //   「甲木日元生于戌月弱，时干甲木比肩有坐下子水相生可帮日元甲木。日元弱取印比为用。
        //   局中日支辰土偏财为父，辰戌相冲偏财皆受伤大吉，日支辰土被甲木日元克制，父亲为官。辰土合绊时之子水不吉，父亲虽然为官但是财运一般。
        //   可断出父为官清正。实际此人之父为局长，清正廉洁。」
        val juZhang = chartOf(s("戊"), b("辰"), s("壬"), b("戌"), s("甲"), b("辰"), s("甲"), b("子"), fromYear = 1988, toYear = 1989)
        val dyJuZhang = DaYunCalculator.compute(juZhang, Gender.MALE)
        val yJuZhang = YunBoCalculator.analyze(juZhang, dyJuZhang, Gender.MALE)
        assertEquals("1988-10-16T00:00", juZhang.birthDateTime.toString()) // 子时
        assertEquals("出生后 7 年 6 个月 4 天起运", dyJuZhang.qiYunText)
        assertEquals(listOf("癸亥运", "甲子运", "乙丑运", "丙寅运", "丁卯运"), yJuZhang.yuns.take(5).map { it.yunName }) // 顺排——戊（阳年）生男
        assertEquals(listOf("偏财", "偏印", "比肩"), listOf("戊", "壬", "甲").map { tenGodOfStem(juZhang.dayPillar.stem, s(it)).chinese }) // 「才 枭 日元 比」
        assertEquals("日柱甲辰属甲辰旬——旬空寅卯", yJuZhang.xunKongNote) // 「（寅卯空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yJuZhang.kongWangNotes)
        // 「甲木日元生于戌月弱」「（身弱用印比）」「日元弱取印比为用」——身弱·身弱格（扶抑）
        assertEquals("身弱", yJuZhang.wangShuai)
        assertEquals("身弱格（扶抑）", yJuZhang.geJu)
        assertEquals(
            "第七章·一：月令为命局干支旺衰之主宰——甲木生戌月，令为日主之财，本以弱论；月支戌在局中二次受制（辰戌相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（二者之力均） → 减力；" +
                "辰戌相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（二者之力均） → 减力）——日主既无坐下强根、亦无令生印星之助——仍以弱论：日主弱",
            yJuZhang.wangShuaiNote,
        )
        assertTrue(
            "${yJuZhang.geJuNotes}",
            yJuZhang.geJuNotes[0].endsWith("本局：日元弱而犹有力之生扶——时干甲（贴日干、坐下有根、无伤——有力）；无力之生扶：月干壬（虚浮无根（坐下戌不比不生））、时支子（生扶、合绊之季令弱者受伤力重（第十章·二）——净受伤1次而无力）；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"),
        )
        // 「时干甲木比肩有坐下子水相生可帮日元甲木」——时支子生时干甲（同柱支生干）；时干甲与日干甲比和
        assertTrue("${yJuZhang.huaNotes}", yJuZhang.huaNotes.contains("时支子生时干甲——子水生甲木，时支子水被时干甲木化泄"))
        assertEquals(listOf("甲甲比和（同属木，无生克合）"), yJuZhang.ganGuanXi[2].actions)
        // 「局中日支辰土偏财为父」——甲木见辰戌皆偏财（年干戊、年支辰、月支戌、日支辰，师举日支辰）；「辰戌相冲偏财皆受伤」——年支辰—月支戌、月支戌—日支辰两冲；
        //   「日支辰土被甲木日元克制」——日干甲克日支辰；「辰土合绊时之子水不吉」——日支辰—时支子子辰合绊，时支子为季令弱者受伤力重
        assertEquals("财·官·伤（抑制日元）：年干戊（偏财）、年支辰（偏财）、月支戌（偏财）、日支辰（偏财）", yJuZhang.yongShenNotes[2])
        assertEquals(2, yJuZhang.zhiYong.count { it.text.startsWith("辰戌相冲") })
        assertEquals(2, yJuZhang.zhiLiDu.first { it.label == "月支戌" }.zhi)
        assertEquals(3, yJuZhang.zhiLiDu.first { it.label == "日支辰" }.zhi) // 辰戌相冲、子辰合绊、日干甲克
        assertEquals(
            listOf(
                "月支戌土克月干壬水·力大（同性）——地支作用天干，月干壬减力",
                "日干甲木克日支辰土·力大（同性）——天干作用地支，日支辰减力",
            ),
            yJuZhang.tongZhuNotes,
        )
        assertEquals("子辰合绊（墓地半合·合化水）——两方均减力〔第十章·二：相合为双方均受伤，日支辰旺受伤力轻、时支子弱受伤力重〕", yJuZhang.zhiYong.first { it.pair == "日支辰—时支子" }.text)
        // 六亲取法·父母：父——偏财年干戊（天干主外；克月干壬）、年支辰、月支戌、日支辰（地支主内）；母——正印时支子，偏印月干壬（继母或干妈）
        assertEquals(
            "父——偏财为父：年干戊（忌神；天干主外——外部环境；克月干壬；季令处旺之地）、年支辰（忌神；地支主内——内部环境；受制1次；季令处旺之地）、月支戌（忌神；地支主内——内部环境；受制2次；季令处旺之地）、日支辰（忌神；地支主内——内部环境；受制3次；季令处旺之地）；继父——正财：局中无",
            yJuZhang.liuQinNotes[1],
        )
        assertEquals(
            "母——正印为母：时支子（用神；地支主内——内部环境；受制1次；季令处死之地）；继母或干妈——偏印：月干壬（用神；天干主外——外部环境；为坐下月支戌所克、为年干戊所克、泄于日干甲；季令处死之地）——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；生身与否（以格局之判为据）：时支子不生身（生扶、合绊之季令弱者受伤力重（第十章·二）——净受伤1次而无力）、月干壬不生身（虚浮无根（坐下戌不比不生））；所应何事——继母、干妈、养母——视命局组合而定，不判",
            yJuZhang.liuQinNotes[2],
        )
        // 「辰戌相冲偏财皆受伤大吉」「父亲为官」「父亲虽然为官但是财运一般」「可断出父为官清正」「此人之父为局长，清正廉洁」——吉凶、取象与应事，不判
        run {
            val old = YongShenCalculator.analyze(juZhang)
            val strength = StrengthEngine.analyze(juZhang)
            val teShu = TeShuGeJuCalculator.analyze(juZhang)
            val jb = JinBiaoCalculator.analyze(juZhang, null, Gender.MALE)
            println("[云博第十一章一节·父母 一例4 绥凌某局长之子] ${juZhang.birthDateTime} ${juZhang.fullBazi}｜云博：${yJuZhang.wangShuai}｜${yJuZhang.geJu}｜${yJuZhang.xunKongNote}")
            println(
                "[云博第十一章一节·父母 一例4 绥凌某局长之子·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 二、父母官灾 例1 乾 己未 丙寅 庚申 癸未——**同盘重出**（第八章三例二 易友提供一命例〔两重作用〕；讲义前未标乾坤、
        //   初锚误以坤论，今据题「乾」改锚乾造——逆排，与讲义所列大运乙丑 甲子 癸亥 壬戌 辛酉合；1979-02-22 未时，同柱另见 2039-02-07；核对数不另计）：
        //   「日支申金二次受制无力帮身，庚金日元从弱。
        //   局中年干己土正印为母，在局中有月干丙火生身不吉。月令寅木为己土的官星，寅木不克己土反而通过丙火相生使己土更旺。也就是对己土来说为印化官生身不吉，
        //   母亲有官灾。局中日支申金可克制寅木使己土之力变弱，一但申金受伤寅木无制母必应官灾。
        //   甲子大运，庚辰流年，申子辰三合绊不吉，母入狱。实际此人之母当年入狱。」
        val guanZai = chartOf(s("己"), b("未"), s("丙"), b("寅"), s("庚"), b("申"), s("癸"), b("未"), fromYear = 1979, toYear = 1980)
        val dyGuanZai = DaYunCalculator.compute(guanZai, Gender.MALE)
        val yGuanZai = YunBoCalculator.analyze(guanZai, dyGuanZai, Gender.MALE)
        assertEquals("1979-02-22T13:00", guanZai.birthDateTime.toString()) // 未时
        assertEquals("出生后 5 年 11 个月 4 天起运", dyGuanZai.qiYunText)
        assertEquals(listOf("乙丑运", "甲子运", "癸亥运", "壬戌运", "辛酉运"), yGuanZai.yuns.take(5).map { it.yunName }) // 逆排——己（阴年）生男
        assertEquals(listOf("正财", "偏财", "伤官", "食神", "劫财"), listOf("乙", "甲", "癸", "壬", "辛").map { tenGodOfStem(guanZai.dayPillar.stem, s(it)).chinese }) // 「财 才 伤 食 劫」
        assertEquals(listOf("正印", "七杀", "伤官"), listOf("己", "丙", "癸").map { tenGodOfStem(guanZai.dayPillar.stem, s(it)).chinese }) // 「印 杀 日元 伤」
        assertEquals("日柱庚申属甲寅旬——旬空子丑", yGuanZai.xunKongNote) // 「（子丑空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yGuanZai.kongWangNotes)
        // 「日支申金二次受制无力帮身，庚金日元从弱」「（从弱格）」——身弱·从弱格（前例已合）：日支申受制二次（寅申相冲、时支未克）
        assertEquals("身弱", yGuanZai.wangShuai)
        assertEquals("从弱格·从官杀、从财、从食伤（从儿）", yGuanZai.geJu)
        assertEquals(2, yGuanZai.zhiLiDu.first { it.label == "日支申" }.zhi)
        assertTrue("${yGuanZai.zhiYong}", yGuanZai.zhiYong.any { it.pair == "月支寅—日支申" && it.text.startsWith("寅申相冲") })
        assertEquals("时支未土克日支申金·力小（异性相克力小）——未戌土之中藏火，克金", yGuanZai.zhiYong.first { it.pair == "时支未—日支申" }.text)
        // 「局中年干己土正印为母，在局中有月干丙火生身不吉」——「丙生己·力小」；母星为从弱格之所忌，逢生
        assertEquals(listOf("丙生己·力小（异性相生力小）"), yGuanZai.ganGuanXi[0].actions)
        assertTrue("${yGuanZai.ganHuaNotes}", yGuanZai.ganHuaNotes.contains("月干丙生年干己——丙火生己土，月干丙火被年干己土化泄"))
        // 「月令寅木为己土的官星，寅木不克己土反而通过丙火相生使己土更旺」——年干己与月支寅异柱，干支不相作用；寅生丙（同柱支生干）、丙生己
        assertTrue("${yGuanZai.huaNotes}", yGuanZai.huaNotes.contains("月支寅生月干丙——寅木生丙火，月支寅木被月干丙火化泄"))
        assertEquals(listOf("年干—月干", "月干—日干", "日干—时干"), yGuanZai.ganGuanXi.map { it.label })
        // 「局中日支申金可克制寅木」——寅申相冲（见上）；「甲子大运，庚辰流年，申子辰三合绊」——2000 庚辰在甲子运 1995–2004
        val jiaZi = yGuanZai.yuns[1]
        assertEquals("1995-2004", jiaZi.yearRange)
        assertEquals("运支子虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", jiaZi.yunKongNote) // 运支子在旬空而不空
        assertTrue("${jiaZi.yunZhiNotes}", jiaZi.yunZhiNotes.contains("运支子合命局日支申（申子合绊·生地半合·合化水）——子增力、申减力"))
        assertTrue(
            "${jiaZi.liuNianZhiNotes}",
            jiaZi.liuNianZhiNotes.contains("2000庚辰：流年支辰与运支子、命局日支申成三合水局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）"),
        )
        assertTrue("${jiaZi.liuNianDuiYunNotes}", jiaZi.liuNianDuiYunNotes.contains("2000庚辰：流年支辰合运支子（子辰合绊·墓地半合·合化水）——两方均减力"))
        assertTrue("${jiaZi.liuNianLaiYunNotes}", jiaZi.liuNianLaiYunNotes.contains("2000庚辰：命局之干支来到流年上——流年干庚即命局日干庚、支辰不在命局"))
        // 六亲取法·父母：父——偏财月支寅（用神）；母——正印年干己（忌神；得月干丙之生）、年支未、时支未
        assertEquals("父——偏财为父：月支寅（用神；地支主内——内部环境；受制1次；季令处旺之地）；继父——正财：局中无", yGuanZai.liuQinNotes[1])
        assertEquals(
            "母——正印为母：年干己（忌神；天干主外——外部环境；得月干丙之生；季令处死之地）、年支未（忌神；地支主内——内部环境；受制1次；季令处死之地）、时支未（忌神；地支主内——内部环境；不受制、不得生；季令处死之地）；继母或干妈——偏印：局中无",
            yGuanZai.liuQinNotes[2],
        )
        assertEquals("另列（五行之名虽为比劫、印枭而不帮扶）：年支未（正印——未戌不生金）、时支未（正印——未戌不生金）", yGuanZai.yongShenNotes[3])
        // 「母亲有官灾」「母必应官灾」「申子辰三合绊不吉，母入狱」「实际此人之母当年入狱」——吉凶与应事，不判；
        //   「对己土来说为印化官生身」「月令寅木为己土的官星」——以母星为日主之变通取象，不判
        // 第十一章一节·父母 二、父母官灾 例2 绥凌张某 戊午 庚申 丁巳 甲辰——**同盘重出**（第六章·5 例十七 上集张某、第七章七例六——第三次；
        //   1978-08-23 辰时，同柱另见 2038-08-08；讲义首列大运「辛酉 壬戌 癸亥 甲子 乙丑」——顺排，戊（阳年）生男，与前锚合；核对数不另计）：
        //   「此八字定格局有一定难度。日支巳火与年支午火夹克月支申金，丁火坐巳为根又有甲木生为身旺格。戊、庚、申、辰为用，申虽两次受克但其根不拨。
        //   局中财星申金为用受伤父亲易有官灾。
        //   局中无偏财，申金正财为父。年干戊土泄年支午火生月干庚金大吉，父在外有能力。午火、巳火克申金不吉，父亦有官灾。
        //   壬戌流年，命主尚未行大运。戌土冲时支辰土，辰土被制不泄日支巳火大凶，巳火有力克申金财星，此年父亲因官司入狱。
        //   此命局为辰土克巳火对父亲吉，父有能力。辰土受伤不克巳火，财星被制父应官灾。
        //   辛酉大运，丁卯年。酉金合绊巳火，丁火生年干戊土父出狱。
        //   甲木正印与庚金正财为偏配，母找二婚之人，实际情况是父亲离婚后与母亲结婚。」
        val mianZhang = chartOf(s("戊"), b("午"), s("庚"), b("申"), s("丁"), b("巳"), s("甲"), b("辰"), fromYear = 1978, toYear = 1979)
        val dyMianZhang = DaYunCalculator.compute(mianZhang, Gender.MALE)
        val yMianZhang = YunBoCalculator.analyze(mianZhang, dyMianZhang, Gender.MALE)
        assertEquals("1978-08-23T07:00", mianZhang.birthDateTime.toString()) // 辰时
        assertEquals("出生后 5 年 4 个月 5 天起运", dyMianZhang.qiYunText)
        assertEquals(listOf("辛酉运", "壬戌运", "癸亥运", "甲子运", "乙丑运"), yMianZhang.yuns.take(5).map { it.yunName }) // 顺排——戊（阳年）生男
        assertEquals(listOf("偏财", "正官", "七杀", "正印", "偏印"), listOf("辛", "壬", "癸", "甲", "乙").map { tenGodOfStem(mianZhang.dayPillar.stem, s(it)).chinese }) // 「才 官 杀 印 枭」
        assertEquals(listOf("伤官", "正财", "正印"), listOf("戊", "庚", "甲").map { tenGodOfStem(mianZhang.dayPillar.stem, s(it)).chinese }) // 「伤 财 日元 印」
        assertEquals("日柱丁巳属甲寅旬——旬空子丑", yMianZhang.xunKongNote) // 「（子丑空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yMianZhang.kongWangNotes)
        // 「丁火坐巳为根又有甲木生为身旺格」（讲义标「（从弱格）」与文不合，从其文——前例已合）；「戊、庚、申、辰为用」
        assertEquals("身旺", yMianZhang.wangShuai)
        assertEquals("身旺格（扶抑）", yMianZhang.geJu)
        assertEquals("财·官·伤（抑制日元）：年干戊（伤官）、月干庚（正财）、月支申（正财）、时支辰（伤官）", yMianZhang.yongShenNotes[1])
        // 「申虽两次受克但其根不拨」——月支申受制二次（年支午克、巳申合绊；师曰「巳火克申金」，引擎依六合之表作合绊）；
        //   「辰土克巳火」「辰土被制不泄日支巳火」——引擎作「辰泄巳」（晦火）：师于同段兼言克、泄
        assertEquals(2, yMianZhang.zhiLiDu.first { it.label == "月支申" }.zhi)
        assertEquals("年支午火克月支申金·力大（同性相克力大）", yMianZhang.zhiYong.first { it.pair == "年支午—月支申" }.text)
        assertEquals("巳申合绊（六合·合化水）——两方均减力〔第十章·二：相合为双方均受伤，月支申旺受伤力轻、日支巳弱受伤力重〕", yMianZhang.zhiYong.first { it.pair == "月支申—日支巳" }.text)
        assertEquals("时支辰泄日支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", yMianZhang.zhiYong.first { it.pair == "日支巳—时支辰" }.text)
        // 「年干戊土泄年支午火生月干庚金」——年支午生年干戊（同柱支生干）、年干戊生月干庚
        assertTrue("${yMianZhang.huaNotes}", yMianZhang.huaNotes.contains("年支午生年干戊——午火生戊土，年支午火被年干戊土化泄"))
        assertEquals(listOf("戊生庚·力大（同性相生力大）"), yMianZhang.ganGuanXi[0].actions)
        // 「壬戌流年，命主尚未行大运。戌土冲时支辰土」——1982 壬戌在起运前（首运自 1983 起）
        assertTrue(
            "${yMianZhang.qiYunQianLiuNianZhi}",
            yMianZhang.qiYunQianLiuNianZhi.contains("1982壬戌：流年支戌冲命局时支辰（辰戌相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        // 「辛酉大运，丁卯年。酉金合绊巳火，丁火生年干戊土」——1987 丁卯在辛酉运 1983–1992
        val xinYou = yMianZhang.yuns[0]
        assertEquals("1983-1992", xinYou.yearRange)
        assertTrue("${xinYou.yunZhiNotes}", xinYou.yunZhiNotes.contains("运支酉合命局日支巳（巳酉合绊·生地半合·合化金）——两方均减力"))
        assertTrue("${xinYou.yunZhiNotes}", xinYou.yunZhiNotes.contains("运支酉合命局时支辰（辰酉合绊·六合·合化金）——酉增力、辰减力"))
        assertTrue("${xinYou.liuNianGanNotes}", xinYou.liuNianGanNotes.contains("1987丁卯：流年干丁生年干戊·力小（异性相生力小）"))
        assertTrue("${xinYou.liuNianGanNotes}", xinYou.liuNianGanNotes.contains("1987丁卯：流年干丁帮日干丁（同属火）"))
        assertTrue("${xinYou.liuNianDuiYunNotes}", xinYou.liuNianDuiYunNotes.contains("1987丁卯：流年支卯冲运支酉（卯酉相冲）——受冲两方均减力；运与年相冲，大运之支受伤"))
        // 六亲取法·父母：「局中无偏财，申金正财为父」——无偏财，正财亦为父：月干庚（天干主外）、月支申（地支主内），皆为用神；母——正印时干甲
        assertEquals(
            "父——偏财：局中无；无偏财，正财亦为父：月干庚（用神；天干主外——外部环境；得年干戊之生、为日干丁所克；季令处旺之地）、月支申（用神；地支主内——内部环境；受制2次；季令处旺之地）",
            yMianZhang.liuQinNotes[1],
        )
        assertEquals("母——正印为母：时干甲（忌神；天干主外——外部环境；克坐下时支辰、泄于日干丁；季令处死之地）；继母或干妈——偏印：局中无", yMianZhang.liuQinNotes[2])
        // 「父亲易有官灾」「父在外有能力」「父亦有官灾」「此年父亲因官司入狱」「父出狱」——吉凶与应事，不判；
        //   「甲木正印与庚金正财为偏配，母找二婚之人，实际情况是父亲离婚后与母亲结婚」——父母之配（偏配）之法未授，不判
        // 第十一章一节·父母 二、父母官灾 例3 乾 壬子 戊申 乙未 辛巳——**新盘**（讲义未附生辰——壬子年申月之辛巳时见于 1972-09-01、2032-08-17，皆巳时，
        //   据「辛亥大运……遇流年己卯」取 1972；顺排——壬（阳年）生男）：
        //   「年干支壬子水不生日元乙木，乙木日元从弱格。
        //   日支未土偏财为父，未土为用被日元乙木克制不吉，父有官灾。未土偏财不克子水正印，父母感情一般，但未土克申金间接使子水印星减弱，父母不会离婚。
        //   戊土正财克正印壬水母有外遇。
        //   辛亥大运，亥水合而待用，遇流年己卯，亥卯未三合绊，未土偏财被卯木制，（卯木是未土的官星）父有官灾入狱。」
        val renZiGz3 = chartOf(s("壬"), b("子"), s("戊"), b("申"), s("乙"), b("未"), s("辛"), b("巳"), fromYear = 1972, toYear = 1973)
        val dyRenZi = DaYunCalculator.compute(renZiGz3, Gender.MALE)
        val yRenZi = YunBoCalculator.analyze(renZiGz3, dyRenZi, Gender.MALE)
        assertEquals("1972-09-01T09:00", renZiGz3.birthDateTime.toString()) // 巳时
        assertEquals("出生后 2 年 2 个月 1 天起运", dyRenZi.qiYunText)
        assertEquals(listOf("己酉运", "庚戌运", "辛亥运", "壬子运", "癸丑运"), yRenZi.yuns.take(5).map { it.yunName }) // 顺排——壬（阳年）生男
        assertEquals(listOf("偏财", "正官", "七杀", "正印", "偏印"), listOf("己", "庚", "辛", "壬", "癸").map { tenGodOfStem(renZiGz3.dayPillar.stem, s(it)).chinese }) // 「才 官 杀 印 枭」
        assertEquals(listOf("正印", "正财", "七杀"), listOf("壬", "戊", "辛").map { tenGodOfStem(renZiGz3.dayPillar.stem, s(it)).chinese }) // 「印 财 日元 杀」
        assertEquals("日柱乙未属甲午旬——旬空辰巳（局中时支巳空亡）", yRenZi.xunKongNote) // 「（辰巳空）」——时支巳空亡
        // 「年干支壬子水不生日元乙木，乙木日元从弱格」——身弱·从弱格（基线：年干不贴日干、年支不邻日支，皆不直接生身——据此例而落，2026-12-28）
        assertEquals("身弱", yRenZi.wangShuai)
        assertEquals("从弱格·从官杀、从财", yRenZi.geJu)
        assertTrue(
            "${yRenZi.geJuNotes}",
            yRenZi.geJuNotes[0].endsWith("本局：日元弱而无有力之生扶——年干壬（不贴日干，不直接生身）、年支子（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））；克泄耗：从官杀（官杀）2字、从财（财）2字、从食伤（食伤）0字——从其旺者：从弱格·从官杀、从财。"),
        )
        // 「日支未土偏财为父，未土为用被日元乙木克制」——偏财唯日支未一字，从弱格之所用；日干乙克日支未
        assertEquals("偏财", tenGodOfBranch(renZiGz3.dayPillar.stem, renZiGz3.dayPillar.branch).chinese)
        assertEquals("财·官·伤（抑制日元）：月干戊（正财）、月支申（正官）、日支未（偏财）、时干辛（七杀）、时支巳（伤官）", yRenZi.yongShenNotes[2])
        assertEquals("日干乙木克日支未土·力大（同性）——天干作用地支，日支未减力", yRenZi.tongZhuNotes[0])
        // 「未土偏财不克子水正印」——年支子与日支未隔位，不相作用；「但未土克申金间接使子水印星减弱」——日支未克月支申，而月支申与年支子申子合绊
        assertEquals("日支未土克月支申金·力小（异性相克力小）——未戌土之中藏火，克金", yRenZi.zhiYong.first { it.pair == "日支未—月支申" }.text)
        assertEquals("申子合绊（生地半合·合化水）——年支子增力、月支申减力〔第十章·二：相合为双方均受伤，月支申旺受伤力轻、年支子弱受伤力重〕", yRenZi.zhiYong.first { it.pair == "年支子—月支申" }.text)
        assertTrue("${yRenZi.zhiYong}", yRenZi.zhiYong.none { it.pair == "年支子—日支未" })
        // 「戊土正财克正印壬水」——月干戊克年干壬
        assertEquals(listOf("戊克壬·力大（同性相克力大）"), yRenZi.ganGuanXi[0].actions)
        // 「辛亥大运，亥水合而待用」——1994–2003；运支亥与日支未不成半合（待卯）；「遇流年己卯，亥卯未三合绊」——1999 己卯：
        //   流年支卯与运支亥、命局日支未成三合木局；「未土偏财被卯木制，（卯木是未土的官星）」——木克土
        val xinHaiGz3 = yRenZi.yuns[2]
        assertEquals("1994-2003", xinHaiGz3.yearRange) // 己卯年（1999）在其中
        assertTrue("${xinHaiGz3.yunZhiNotes}", xinHaiGz3.yunZhiNotes.none { it.contains("命局日支未") })
        assertTrue(
            "${xinHaiGz3.liuNianZhiNotes}",
            xinHaiGz3.liuNianZhiNotes.contains("1999己卯：流年支卯与运支亥、命局日支未成三合木局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）"),
        )
        assertTrue("${xinHaiGz3.liuNianZhiNotes}", xinHaiGz3.liuNianZhiNotes.contains("1999己卯：流年支卯合命局日支未（卯未合绊·墓地半合·合化木）——两方均减力"))
        assertTrue("${xinHaiGz3.liuNianDuiYunNotes}", xinHaiGz3.liuNianDuiYunNotes.contains("1999己卯：流年支卯合运支亥（亥卯合绊·生地半合·合化木）——卯增力、亥减力"))
        assertTrue("${xinHaiGz3.liuNianGanNotes}", xinHaiGz3.liuNianGanNotes.contains("1999己卯：流年干己克年干壬·力小（异性相克力小）"))
        // 六亲取法·父母：父——偏财日支未（用神；地支主内；受制1次），正财月干戊（继父；天干主外；克年干壬）；母——正印年干壬（忌神；为月干戊所克），偏印年支子（继母或干妈）
        assertEquals(
            "父——偏财为父：日支未（用神；地支主内——内部环境；受制1次；季令处休之地）；继父——正财：月干戊（用神；天干主外——外部环境；泄于坐下月支申、克年干壬、为日干乙所克；季令处休之地）",
            yRenZi.liuQinNotes[1],
        )
        assertEquals(
            "母——正印为母：年干壬（忌神；天干主外——外部环境；为月干戊所克；季令处相之地）；继母或干妈——偏印：年支子（忌神；地支主内——内部环境；得生1次；季令处相之地）——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；生身与否（以格局之判为据）：年干壬不生身（不贴日干，不直接生身）、年支子不生身（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））；所应何事——继母、干妈、养母——视命局组合而定，不判",
            yRenZi.liuQinNotes[2],
        )
        // 「父有官灾」「父母感情一般」「父母不会离婚」「母有外遇」「父有官灾入狱」——吉凶、取象与应事，不判；「卯木是未土的官星」——变通取象，不判
        run {
            val old = YongShenCalculator.analyze(renZiGz3)
            val strength = StrengthEngine.analyze(renZiGz3)
            val teShu = TeShuGeJuCalculator.analyze(renZiGz3)
            val jb = JinBiaoCalculator.analyze(renZiGz3, null, Gender.MALE)
            println("[云博第十一章一节·父母 二例3 乾] ${renZiGz3.birthDateTime} ${renZiGz3.fullBazi}｜云博：${yRenZi.wangShuai}｜${yRenZi.geJu}｜${yRenZi.xunKongNote}")
            println(
                "[云博第十一章一节·父母 二例3 乾·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 三、父母离婚 例1 绥凌田某 癸酉 戊午 己丑 丙寅——**新盘**（讲义此盘近世无之：癸酉年午月之己丑日见于 1753-07-05、2053-06-22，
        //   锚于前者；未标乾坤、未列大运——暂锚男）：
        //   「月令午火空亡，己土日元生于酉年弱，月干戊土被年干癸水合绊不帮日元，时支寅木生于酉年弱生丙火力微，丙火生于酉年亦弱，
        //   己土日元弱极逢丙火生而不起，（弱不逢生）己土日元从弱。
        //   丙火正印为母，癸水偏财为父。丙火正印为忌，癸水不克丙火不吉，父母离婚。
        //   实际此人出生8 个月时父母离婚。」
        val tianMou = chartOf(s("癸"), b("酉"), s("戊"), b("午"), s("己"), b("丑"), s("丙"), b("寅"), fromYear = 1753, toYear = 1753)
        val dyTianMou = DaYunCalculator.compute(tianMou, Gender.MALE)
        val yTianMou = YunBoCalculator.analyze(tianMou, dyTianMou, Gender.MALE)
        assertEquals("1753-07-05T03:00", tianMou.birthDateTime.toString()) // 寅时
        assertEquals("出生后 9 年 8 个月 15 天起运", dyTianMou.qiYunText)
        assertEquals(listOf("丁巳运", "丙辰运", "乙卯运", "甲寅运", "癸丑运"), yTianMou.yuns.take(5).map { it.yunName }) // 逆排——癸（阴年）生男
        assertEquals(listOf("偏财", "劫财", "正印"), listOf("癸", "戊", "丙").map { tenGodOfStem(tianMou.dayPillar.stem, s(it)).chinese }) // 「才 劫 日元 印」
        assertEquals("日柱己丑属甲申旬——旬空午未（局中月支午空亡）——月令午空亡，以年支酉为令", yTianMou.xunKongNote) // 「（午未空）」「月令午火空亡」
        // 「月令午火空亡，己土日元生于酉年弱」——以年支酉为令（食伤），本以弱论
        assertEquals(
            "第七章·一：月令为命局干支旺衰之主宰——己土以年支酉为令（月令午空亡），令为日主之食伤，本以弱论；年支酉在局中受伤一次（年支酉金生年干癸水（同柱支生干，干为财） → 泄伤）" +
                "（力度簿计不受制、又生同柱之干而泄伤——既逢生又受制，作用相互抵消，净受伤1次：第七章·七）——第七章·三：年支一次受制时应小于50%——日主既无坐下强根、亦无令生印星之助——仍以弱论：日主弱",
            yTianMou.wangShuaiNote,
        )
        assertEquals("身弱", yTianMou.wangShuai) // 「己土日元弱极」
        // 「月干戊土被年干癸水合绊不帮日元」——戊癸相合为互绊；月干戊受伤（为邻干所合）
        assertEquals(listOf("戊癸相合·合化火（五十之合）——命局相邻二干不以化论，相合为互绊", "戊克癸·力小（异性相克力小）"), yTianMou.ganGuanXi[0].actions)
        assertTrue("${yTianMou.geJuNotes}", yTianMou.geJuNotes[0].contains("无力之生扶：月干戊（虚浮无根（坐下午空亡——等于没有，分析旺衰时不予考虑））")) // 2026-12-30 空亡及于干之根（feat e18c6c4）：月干戊坐午空亡——原判「受伤」，今判「虚浮无根」；格局不变
        // 「时支寅木生于酉年弱生丙火力微，丙火生于酉年亦弱」——逐字衰旺：时支寅木·令为之官杀·最衰、时干丙火·令为之财·又次；时支寅生时干丙
        assertTrue("${yTianMou.wangDuNotes}", yTianMou.wangDuNotes.last().endsWith("时干丙火·令为之财·又次；时支寅木·令为之官杀·最衰"))
        assertTrue("${yTianMou.huaNotes}", yTianMou.huaNotes.contains("时支寅生时干丙——寅木生丙火，时支寅木被时干丙火化泄"))
        // 「己土日元弱极逢丙火生而不起，（弱不逢生）己土日元从弱」「（从弱格）」——**格局不合**：日支丑不帮扶戊己土（日元无根），而时干丙（正印）
        //   贴日干、坐寅有根、无伤——引擎计为有力之生扶，作身弱格（扶抑）；月支午空亡不以力论
        assertEquals("身弱格（扶抑）", yTianMou.geJu)
        assertTrue(
            "${yTianMou.geJuNotes}",
            yTianMou.geJuNotes[0].endsWith("本局：日元弱而犹有力之生扶——时干丙（贴日干、坐下有根、无伤——有力）；无力之生扶：月干戊（虚浮无根（坐下午空亡——等于没有，分析旺衰时不予考虑））、月支午（空亡——等于没有，分析旺衰时不予考虑，看成弱（第十章四节·一（一）2））；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"),
        )
        assertEquals("另列（五行之名虽为比劫、印枭而不帮扶）：日支丑（比肩——辰丑不帮扶戊己土）", yTianMou.yongShenNotes[3])
        assertEquals("财·官·伤（抑制日元）：年干癸（偏财）、年支酉（食神）、时支寅（正官）", yTianMou.yongShenNotes[2])
        // 「丙火正印为母，癸水偏财为父」——母：正印时干丙（并偏印月支午——空亡）；父：偏财年干癸，正财局中无；「癸水不克丙火」——年干癸与时干丙隔位，不相作用
        assertEquals(
            "父——偏财为父：年干癸（忌神；天干主外——外部环境；得坐下年支酉之生、与月干戊相合（互绊）、为月干戊所克；季令处相之地）；继父——正财：局中无",
            yTianMou.liuQinNotes[1],
        )
        assertEquals(
            "母——正印为母：时干丙（用神；天干主外——外部环境；得坐下时支寅之生、泄于日干己；季令处囚之地）；继母或干妈——偏印：月支午（用神；地支主内——内部环境；空亡（等于没有，分析旺衰时不予考虑）、受制1次；季令处囚之地）——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；生身与否（以格局之判为据）：时干丙生身、月支午不生身（空亡——等于没有，分析旺衰时不予考虑，看成弱（第十章四节·一（一）2））；所应何事——继母、干妈、养母——视命局组合而定，不判",
            yTianMou.liuQinNotes[2],
        )
        assertEquals(listOf("年干—月干", "月干—日干", "日干—时干"), yTianMou.ganGuanXi.map { it.label }) // 干关系唯相邻三条——年干癸不与时干丙相作用
        // 「丙火正印为忌」——师就从弱格立论（忌印比）；引擎作身弱格（扶抑）——印为用，称异随格局之不合；「癸水不克丙火不吉，父母离婚」「实际此人出生 8 个月时父母离婚」——吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(tianMou)
            val strength = StrengthEngine.analyze(tianMou)
            val teShu = TeShuGeJuCalculator.analyze(tianMou)
            val jb = JinBiaoCalculator.analyze(tianMou, null, Gender.MALE)
            println("[云博第十一章一节·父母 三例1 绥凌田某] ${tianMou.birthDateTime} ${tianMou.fullBazi}｜云博：${yTianMou.wangShuai}｜${yTianMou.geJu}｜${yTianMou.xunKongNote}")
            println(
                "[云博第十一章一节·父母 三例1 绥凌田某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 三、父母离婚 例2 兰西县王某 庚申 庚辰 己酉 庚午——**新盘**（讲义未附生辰——庚申年辰月之己酉日庚午时见于 1860-05-05、1920-04-21、1980-04-06，
        //   皆午时，据「文化不高初中未毕业」取 1980；未标乾坤、未列大运——暂锚男；四柱自洽——己日午时为庚午）：
        //   「时支午火不生日元己土，己土日元从弱。
        //   此命为从儿格。时支午火正印克酉金、庚金为局中之大忌。
        //   局中无财星克午火正印，正印为忌，财不克印父母离婚。印星为忌文化不高初中未毕业。」
        val lanXi = chartOf(s("庚"), b("申"), s("庚"), b("辰"), s("己"), b("酉"), s("庚"), b("午"), fromYear = 1980, toYear = 1980)
        val dyLanXi = DaYunCalculator.compute(lanXi, Gender.MALE)
        val yLanXi = YunBoCalculator.analyze(lanXi, dyLanXi, Gender.MALE)
        assertEquals("1980-04-06T11:00", lanXi.birthDateTime.toString()) // 午时
        assertEquals("出生后 9 年 8 个月 29 天起运", dyLanXi.qiYunText)
        assertEquals(listOf("辛巳运", "壬午运", "癸未运", "甲申运", "乙酉运"), yLanXi.yuns.take(5).map { it.yunName }) // 顺排——庚（阳年）生男（讲义未列大运）
        assertEquals(listOf("伤官", "伤官", "伤官"), listOf("庚", "庚", "庚").map { tenGodOfStem(lanXi.dayPillar.stem, s(it)).chinese }) // 「伤 伤 日元 伤」
        assertEquals("日柱己酉属甲辰旬——旬空寅卯", yLanXi.xunKongNote) // 「（寅卯空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yLanXi.kongWangNotes)
        // 「己土日元从弱」——月令辰不帮扶戊己土（第六章·4）、日支酉为食神——日元无根：身弱 ✓
        assertEquals("身弱", yLanXi.wangShuai)
        assertTrue(
            yLanXi.wangShuaiNote,
            yLanXi.wangShuaiNote.startsWith("第七章·一：月令为命局干支旺衰之主宰——己土生辰月，令为日主之比劫——辰丑土不帮扶戊己土，不以比劫论（第六章·4），本以弱论；") &&
                yLanXi.wangShuaiNote.endsWith("日主既无坐下强根、亦无令生印星之助——仍以弱论：日主弱"),
        )
        // 「时支午火不生日元己土……己土日元从弱」「（从弱格）」「此命为从儿格」——**旺衰、格局皆合**（新基线「日主无根者，时支之印衰于季令而不得生者不生日元」
        //   据此盘而落——落地前：时支午（生扶、无伤）为有力之生扶，作身弱格（扶抑））：己土坐酉无根，时支午（偏印）生于辰月休、不得生、不受制
        assertEquals("从弱格·从食伤（从儿）", yLanXi.geJu)
        assertTrue(
            yLanXi.geJuNotes[0],
            yLanXi.geJuNotes[0].endsWith(
                "本局：日元弱而无有力之生扶——时支午（印星在时支、衰于季令（休之地）而不得生——不生日元（第十一章一节三例2「时支午火不生日元己土」））；" +
                    "克泄耗：从官杀（官杀）0字、从财（财）0字、从食伤（食伤）5字——从其旺者：从弱格·从食伤（从儿）。",
            ),
        )
        assertEquals(WangXiang.XIU, yLanXi.zhiLiDu.first { it.label == "时支午" }.state) // 午·辰月休
        assertEquals(0, yLanXi.zhiLiDu.first { it.label == "时支午" }.zeng) // 不得生
        assertEquals(0, yLanXi.zhiLiDu.first { it.label == "时支午" }.zhi) // 不受制——非以伤论
        assertEquals("偏印", tenGodOfBranch(lanXi.dayPillar.stem, lanXi.hourPillar.branch).chinese) // 「时支午火正印」——午之本气丁为偏印，正印丙局中无（称异，同一例1「午火偏财为父」）
        // 「时支午火正印克酉金、庚金为局中之大忌」——时支午克日支酉（食神）、克时干庚（伤官）；日干己生月干庚、时干庚——满局伤食
        assertEquals("时支午火克日支酉金·力小（异性相克力小）", yLanXi.zhiYong.first { it.pair == "时支午—日支酉" }.text)
        assertEquals(listOf("时支午火克时干庚金·力大（同性）——地支作用天干，时干庚减力"), yLanXi.tongZhuNotes)
        assertEquals(listOf("己生庚·力小（异性相生力小）"), yLanXi.ganGuanXi[1].actions)
        assertEquals(listOf("己生庚·力小（异性相生力小）"), yLanXi.ganGuanXi[2].actions)
        assertEquals("月支辰土生年支申金·力大（同性相生力大）", yLanXi.zhiYong.first { it.pair == "年支申—月支辰" }.text)
        // 「局中无财星克午火正印」——局中无水（财）
        assertEquals(0, yLanXi.wuXing.items.first { it.element == Element.WATER }.count)
        assertTrue("${yLanXi.queShiNotes}", yLanXi.queShiNotes.any { it.startsWith("局中无财（水）：无水克火（印枭：时支午）") })
        // 六亲取法之注——父：偏财、正财局中无；母：正印局中无，偏印时支午亦为母（一节总说「无正印偏印亦为母」）——从弱格，印为忌（「正印为忌」合）
        assertEquals("父——偏财、正财：局中无（父星不现）", yLanXi.liuQinNotes[1])
        assertEquals("母——正印：局中无；无正印，偏印亦为母：时支午（忌神；地支主内——内部环境；不受制、不得生；季令处休之地）", yLanXi.liuQinNotes[2])
        // 「正印为忌，财不克印父母离婚」「印星为忌文化不高初中未毕业」——吉凶、应事，不判
        run {
            val old = YongShenCalculator.analyze(lanXi)
            val strength = StrengthEngine.analyze(lanXi)
            val teShu = TeShuGeJuCalculator.analyze(lanXi)
            val jb = JinBiaoCalculator.analyze(lanXi, null, Gender.MALE)
            println("[云博第十一章一节·父母 三例2 兰西县王某] ${lanXi.birthDateTime} ${lanXi.fullBazi}｜云博：${yLanXi.wangShuai}｜${yLanXi.geJu}｜${yLanXi.xunKongNote}")
            println(
                "[云博第十一章一节·父母 三例2 兰西县王某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 四、命中有二母 例1 宝田村李某 丁卯 戊申 辛丑 庚寅——**新盘**（讲义未附生辰——丁卯年申月之辛丑日庚寅时见于 1747-08-18、1927-09-04、1987-08-20，
        //   皆寅时，据「从小送人在养母家长大」取 1987；未标乾坤、未列大运——暂锚男；四柱自洽——辛日寅时为庚寅）：
        //   「辛金日元生于申月旺，年干丁火生月干戊土而不克身，时支寅木弱又被庚金克，辛金日元从强。
        //   局中有正偏二印均生身，有二母之象。实际此人从小送人在养母家长大。丑土偏印坐下生身，养母对他很好。」
        val baoTian = chartOf(s("丁"), b("卯"), s("戊"), b("申"), s("辛"), b("丑"), s("庚"), b("寅"), fromYear = 1987, toYear = 1987)
        val dyBaoTian = DaYunCalculator.compute(baoTian, Gender.MALE)
        val yBaoTian = YunBoCalculator.analyze(baoTian, dyBaoTian, Gender.MALE)
        assertEquals("1987-08-20T03:00", baoTian.birthDateTime.toString()) // 寅时
        assertEquals("出生后 3 年 10 个月 28 天起运", dyBaoTian.qiYunText)
        assertEquals(listOf("丁未运", "丙午运", "乙巳运", "甲辰运", "癸卯运"), yBaoTian.yuns.take(5).map { it.yunName }) // 逆排——丁（阴年）生男（讲义未列大运；女命则顺排己酉、庚戌……）
        assertEquals(listOf("七杀", "正印", "劫财"), listOf("丁", "戊", "庚").map { tenGodOfStem(baoTian.dayPillar.stem, s(it)).chinese }) // 「杀 印 日元 劫」
        assertEquals("日柱辛丑属甲午旬——旬空辰巳", yBaoTian.xunKongNote) // 「（辰巳空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yBaoTian.kongWangNotes)
        // 「辛金日元生于申月旺」——月令申帮扶、不受制：身旺 ✓
        assertEquals("身旺", yBaoTian.wangShuai)
        assertEquals(
            "第七章·二：月令帮扶日元——辛金生申月，令为日主之比劫，决定了日干有50%的旺之可能；月支申在局中不受制——日干以旺论（第七章·二·4）：日主旺",
            yBaoTian.wangShuaiNote,
        )
        // 「年干丁火生月干戊土而不克身」——年干丁为月干戊所化泄；干关系唯相邻三条，年干丁与日干辛之间无条
        assertEquals(listOf("丁生戊·力小（异性相生力小）"), yBaoTian.ganGuanXi[0].actions)
        assertTrue("${yBaoTian.ganHuaNotes}", yBaoTian.ganHuaNotes.contains("年干丁生月干戊——丁火生戊土，年干丁火被月干戊土化泄"))
        assertEquals(listOf("年干—月干", "月干—日干", "日干—时干"), yBaoTian.ganGuanXi.map { it.label })
        // 「时支寅木弱又被庚金克」——时干庚克时支寅；时支寅季令处死之地
        assertEquals(listOf("时干庚金克时支寅木·力大（同性）——天干作用地支，时支寅减力"), yBaoTian.tongZhuNotes)
        assertEquals(WangXiang.SI, yBaoTian.zhiLiDu.first { it.label == "时支寅" }.state)
        assertEquals(1, yBaoTian.zhiLiDu.first { it.label == "时支寅" }.zhi)
        assertEquals("月支申金克年支卯木·力小（异性相克力小）", yBaoTian.zhiYong.first { it.pair == "月支申—年支卯" }.text) // 年支卯为月支申所克——师未言
        // 「辛金日元从强」「（从强格）」——**旺衰、格局皆合**：生扶四字，财官皆无力
        assertEquals("从强格·从比", yBaoTian.geJu)
        assertTrue(
            yBaoTian.geJuNotes[0],
            yBaoTian.geJuNotes[0].endsWith("本局：日元旺，生扶4字（月干戊、月支申、日支丑、时干庚），财官皆无力——年干丁、年支卯、时支寅——从强格·从比。"),
        )
        assertEquals("印枭·比劫（扶持日元）：月干戊（正印）、月支申（劫财）、日支丑（偏印）、时干庚（劫财）", yBaoTian.yongShenNotes[2])
        // 「局中有正偏二印均生身」——正印月干戊、偏印日支丑；「丑土偏印坐下生身」——日支丑生同柱日干辛
        assertEquals("正印", tenGodOfStem(baoTian.dayPillar.stem, baoTian.monthPillar.stem).chinese)
        assertEquals("偏印", tenGodOfBranch(baoTian.dayPillar.stem, baoTian.dayPillar.branch).chinese)
        assertTrue("${yBaoTian.huaNotes}", yBaoTian.huaNotes.contains("日支丑生日干辛——丑土生辛金，日支丑土被日干辛金化泄"))
        // 六亲取法之注——「有二母之象」（feat 6ea6340：正印、偏印并见者记其生身与否，皆生身者记其合讲义之式；所应何事不判）
        assertEquals(
            "父——偏财为父：年支卯（忌神；地支主内——内部环境；受制1次；季令处死之地）；继父——正财：时支寅（忌神；地支主内——内部环境；受制1次；季令处死之地）",
            yBaoTian.liuQinNotes[1],
        )
        assertEquals(
            "母——正印为母：月干戊（用神；天干主外——外部环境；泄于坐下月支申、得年干丁之生、泄于日干辛；季令处休之地）；" +
                "继母或干妈——偏印：日支丑（用神；地支主内——内部环境；受制1次；季令处休之地）" +
                "——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；生身与否（以格局之判为据）：月干戊生身、日支丑生身；" +
                "所应何事——继母、干妈、养母——视命局组合而定，不判",
            yBaoTian.liuQinNotes[2],
        )
        // 「实际此人从小送人在养母家长大」「丑土偏印坐下生身，养母对他很好」——所应何事与吉凶，不判
        run {
            val old = YongShenCalculator.analyze(baoTian)
            val strength = StrengthEngine.analyze(baoTian)
            val teShu = TeShuGeJuCalculator.analyze(baoTian)
            val jb = JinBiaoCalculator.analyze(baoTian, null, Gender.MALE)
            println("[云博第十一章一节·父母 四例1 宝田村李某] ${baoTian.birthDateTime} ${baoTian.fullBazi}｜云博：${yBaoTian.wangShuai}｜${yBaoTian.geJu}｜${yBaoTian.xunKongNote}")
            println(
                "[云博第十一章一节·父母 四例1 宝田村李某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 四、命中有二母 例2 坤 戊申 丁巳 辛丑 庚寅——**同盘重出**：第八章三例一 河北王某（第二次，2026-12-28 到；排盘 1968-05-31 寅时同前）。
        //   **乾坤订正**：前例未标乾坤、初锚以男；今师题「例2：坤、」（文称「养母对她很好」）——改锚女。然前例所列大运「戊午 己未 庚申 辛酉 壬戌」为顺排、
        //   师断「辛酉大运，辛巳年」——顺排者阳年男也（坤造逆排无辛酉运），乾坤请师核；乾造读数并录于下：
        //   「月令巳火空亡，辛金日元生于申年旺，月令丁火官星被年干戊土化泄克身力微，时支寅木被庚金克制无力，辛金日元从强。
        //   戊土为正印，丑土为偏印，此人有二母之相。丑土偏印坐下生身力大，从小送人在养母家长大，而且养母对她很好。丁火官星弱又被戊土印星化，此人为官。
        //   时干庚金克寅木，姐妹富。丁火偏官贴身相克为忌，婚姻不顺。」
        val heBeiK = chartOf(s("戊"), b("申"), s("丁"), b("巳"), s("辛"), b("丑"), s("庚"), b("寅"), fromYear = 1968, toYear = 1968)
        val dyHeBeiK = DaYunCalculator.compute(heBeiK, Gender.FEMALE)
        val yHeBeiK = YunBoCalculator.analyze(heBeiK, dyHeBeiK, Gender.FEMALE)
        assertEquals("1968-05-31T03:00", heBeiK.birthDateTime.toString()) // 寅时
        assertEquals("出生后 8 年 5 个月 10 天起运", dyHeBeiK.qiYunText)
        assertEquals(listOf("丙辰运", "乙卯运", "甲寅运", "癸丑运", "壬子运"), yHeBeiK.yuns.take(5).map { it.yunName }) // 坤造逆排——戊（阳年）生女；与前例所列大运不合
        // 乾造读数并录——前例所列大运与「辛酉大运，辛巳年」唯此可锚
        val dyHeBeiQ = DaYunCalculator.compute(heBeiK, Gender.MALE)
        assertEquals("出生后 1 年 11 个月 12 天起运", dyHeBeiQ.qiYunText)
        assertEquals(listOf("戊午", "己未", "庚申", "辛酉", "壬戌"), dyHeBeiQ.yuns.take(5).map { it.pillar.fullName }) // 顺排——与讲义前例所列大运合
        val yHeBeiQ = YunBoCalculator.analyze(heBeiK, dyHeBeiQ, Gender.MALE)
        val xinYouQ = yHeBeiQ.yuns.first { it.yunName.startsWith("辛酉") }
        assertEquals("2000-2009", xinYouQ.yearRange)
        assertTrue(
            "${xinYouQ.liuNianZhiNotes}",
            xinYouQ.liuNianZhiNotes.any { it.startsWith("2001辛巳：流年支巳与运支酉、命局日支丑成三合金局") }, // 「辛酉大运，辛巳年，巳火官星受制」
        )
        assertEquals(listOf("正印", "七杀", "劫财"), listOf("戊", "丁", "庚").map { tenGodOfStem(heBeiK.dayPillar.stem, s(it)).chinese }) // 「印 杀 日元 劫」
        assertEquals("日柱辛丑属甲午旬——旬空辰巳（局中月支巳空亡）——月令巳空亡，以年支申为令", yHeBeiK.xunKongNote) // 「（辰巳空）」「月令巳火空亡」
        // 「月令巳火空亡，辛金日元生于申年旺」——以年支申为令（比劫）：身旺 ✓
        assertEquals("身旺", yHeBeiK.wangShuai)
        assertEquals(
            "第七章·二：月令帮扶日元——辛金以年支申为令（月令巳空亡），令为日主之比劫，决定了日干有50%的旺之可能；年支申在局中不受制——日干以旺论（第七章·二·4）：日主旺",
            yHeBeiK.wangShuaiNote,
        )
        // 「月令丁火官星被年干戊土化泄克身力微」——丁为月干（讲义称「月令丁火」，疑当作「月干」）；丁之于辛为七杀（偏官——下文自作「丁火偏官」）
        assertEquals(listOf("丁生戊·力小（异性相生力小）"), yHeBeiK.ganGuanXi[0].actions)
        assertTrue("${yHeBeiK.ganHuaNotes}", yHeBeiK.ganHuaNotes.contains("月干丁生年干戊——丁火生戊土，月干丁火被年干戊土化泄"))
        // 「时支寅木被庚金克制无力」
        assertEquals(listOf("时干庚金克时支寅木·力大（同性）——天干作用地支，时支寅减力"), yHeBeiK.tongZhuNotes)
        // 「辛金日元从强」「（从强格）」——**旺衰、格局皆合**（读数同前）
        assertEquals("从强格·从比", yHeBeiK.geJu)
        assertTrue(
            yHeBeiK.geJuNotes[0],
            yHeBeiK.geJuNotes[0].endsWith("本局：日元旺，生扶4字（年干戊、年支申、日支丑、时干庚），财官皆无力——月干丁、月支巳、时支寅——从强格·从比。"),
        )
        // 「丁火偏官贴身相克为忌」——月干丁贴日干、克身力大
        assertEquals(listOf("丁克辛·力大（同性相克力大）"), yHeBeiK.ganGuanXi[1].actions)
        // 「戊土为正印，丑土为偏印」；「丑土偏印坐下生身力大」——日支丑生同柱日干辛
        assertEquals("正印", tenGodOfStem(heBeiK.dayPillar.stem, heBeiK.yearPillar.stem).chinese)
        assertEquals("偏印", tenGodOfBranch(heBeiK.dayPillar.stem, heBeiK.dayPillar.branch).chinese)
        assertTrue("${yHeBeiK.huaNotes}", yHeBeiK.huaNotes.contains("日支丑生日干辛——丑土生辛金，日支丑土被日干辛金化泄"))
        // 六亲取法之注——「此人有二母之相」（feat eb692e7：正印、偏印并见即记二母之相——正印在年干不贴日干，师亦断二母；生身与否并列之）
        assertEquals(
            "父——偏财：局中无；无偏财，正财亦为父：时支寅（忌神；地支主内——内部环境；受制1次；季令处死之地）",
            yHeBeiK.liuQinNotes[1],
        )
        assertEquals(
            "母——正印为母：年干戊（用神；天干主外——外部环境；泄于坐下年支申、得月干丁之生；季令处休之地）；" +
                "继母或干妈——偏印：日支丑（用神；地支主内——内部环境；受制1次；季令处休之地）" +
                "——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；" +
                "生身与否（以格局之判为据）：年干戊不生身（不贴日干，不直接生身）、日支丑生身；所应何事——继母、干妈、养母——视命局组合而定，不判",
            yHeBeiK.liuQinNotes[2],
        )
        // 「此人为官」「时干庚金克寅木，姐妹富」「婚姻不顺」——取象、吉凶与应事不判（兄弟、配偶之取法未授）
        run {
            val old = YongShenCalculator.analyze(heBeiK)
            val strength = StrengthEngine.analyze(heBeiK)
            val teShu = TeShuGeJuCalculator.analyze(heBeiK)
            val jb = JinBiaoCalculator.analyze(heBeiK, null, Gender.FEMALE)
            println("[云博第十一章一节·父母 四例2 坤（＝八章三例一 河北王某 同盘重出）] ${heBeiK.birthDateTime} ${heBeiK.fullBazi}｜云博：${yHeBeiK.wangShuai}｜${yHeBeiK.geJu}｜${yHeBeiK.xunKongNote}")
            println(
                "[云博第十一章一节·父母 四例2 坤·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 五、父母病伤 例1 乾 壬子 壬寅 辛卯 庚寅——**同盘重出**：第八章四例四 上集镇王某（第三次：八章四例四→十章四节·（十一）论格局高低 1 之例→此；
        //   2026-12-28 到；排盘 1972-03-01 寅时同前；前例未标乾坤、初锚以男，今师题「例1：乾、」合）：
        //   「此命从弱格。
        //   此人 04 年找我测算婚姻，我当时断婚姻不吉，且不富，父右上肢轻度残疾而且无头发，果然。我今年想写这本书时才记起此例。
        //   局中卯为父，被日元辛金克制不吉，卯代表上肢，卯为阴为右所以右上肢残疾，辛弱克力，轻残疾为轻度。卯木被辛金盖头克故为无发。」
        val wangSz5 = chartOf(s("壬"), b("子"), s("壬"), b("寅"), s("辛"), b("卯"), s("庚"), b("寅"), fromYear = 1972, toYear = 1972)
        val dyWangSz5 = DaYunCalculator.compute(wangSz5, Gender.MALE)
        val yWangSz5 = YunBoCalculator.analyze(wangSz5, dyWangSz5, Gender.MALE)
        assertEquals("1972-03-01T03:00", wangSz5.birthDateTime.toString()) // 寅时
        assertEquals("出生后 1 年 6 个月 22 天起运", dyWangSz5.qiYunText)
        assertEquals(listOf("癸卯运", "甲辰运", "乙巳运", "丙午运", "丁未运"), yWangSz5.yuns.take(5).map { it.yunName }) // 顺排——壬（阳年）生男
        assertEquals(listOf("伤官", "伤官", "劫财"), listOf("壬", "壬", "庚").map { tenGodOfStem(wangSz5.dayPillar.stem, s(it)).chinese }) // 「伤 伤 日元 劫」
        assertEquals("日柱辛卯属甲申旬——旬空午未", yWangSz5.xunKongNote) // 「（午未空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yWangSz5.kongWangNotes)
        // 「此命从弱格」——读数同前：身弱·从弱格·从财、从食伤（从儿）
        assertEquals("身弱", yWangSz5.wangShuai)
        assertEquals("从弱格·从财、从食伤（从儿）", yWangSz5.geJu)
        // 「局中卯为父」——偏财唯日支卯一字；「被日元辛金克制」「卯木被辛金盖头克」——日干克同柱坐支
        assertEquals("偏财", tenGodOfBranch(wangSz5.dayPillar.stem, wangSz5.dayPillar.branch).chinese)
        assertEquals("日干辛金克日支卯木·力大（同性）——天干作用地支，日支卯减力", yWangSz5.tongZhuNotes.first { it.startsWith("日干辛") })
        assertEquals(1, yWangSz5.zhiLiDu.first { it.label == "日支卯" }.zhi)
        // 「辛弱克力」——日主弱（引擎之「力大」唯别同性、异性——第二章；师以克者之旺衰言其轻重，称异待问）
        assertEquals("辛弱克力之日主：身弱", "辛弱克力之日主：" + yWangSz5.wangShuai)
        // 「卯为阴为右」——卯为阴支；「卯代表上肢」——引擎四支类象（第二章·十二地支）作「日支卯：指·肝」，称异待问
        assertEquals("日支卯：指·肝", yWangSz5.zhiLeiXiang[2])
        // **六亲取法之注**——父：偏财日支卯（用神；受制1次——为日干所克），正财（继父）月支寅、时支寅；母：局中无
        assertEquals(
            "父——偏财为父：日支卯（用神；地支主内——内部环境；受制1次；季令处旺之地）；" +
                "继父——正财：月支寅（用神；地支主内——内部环境；得生2次；季令处旺之地）、时支寅（用神；地支主内——内部环境；受制1次；季令处旺之地）",
            yWangSz5.liuQinNotes[1],
        )
        assertEquals("母——正印、偏印：局中无（母星不现）", yWangSz5.liuQinNotes[2])
        // 「此人 04 年找我测算婚姻」——2004 甲申在丙午运（2003–2012）
        val bingWu5 = yWangSz5.yuns.first { it.yunName.startsWith("丙午") }
        assertEquals("2003-2012", bingWu5.yearRange)
        assertTrue("${bingWu5.liuNianZhiNotes}", bingWu5.liuNianZhiNotes.any { it.startsWith("2004甲申：流年支申冲命局月支寅") })
        assertTrue(
            "${bingWu5.liuNianNotes}",
            bingWu5.liuNianNotes.contains("2004甲申：流年干甲冲命局时干庚：甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（庚之金力弱，减力大）"),
        )
        // 「婚姻不吉，且不富」「父右上肢轻度残疾而且无头发」——婚姻之取法未授；病伤之取象（卯为上肢、阴为右、克者弱则轻、盖头克则无发）与吉凶应事，不判
        run {
            val old = YongShenCalculator.analyze(wangSz5)
            val strength = StrengthEngine.analyze(wangSz5)
            val teShu = TeShuGeJuCalculator.analyze(wangSz5)
            val jb = JinBiaoCalculator.analyze(wangSz5, null, Gender.MALE)
            println("[云博第十一章一节·父母 五例1 乾（＝八章四例四 上集镇王某 同盘重出）] ${wangSz5.birthDateTime} ${wangSz5.fullBazi}｜云博：${yWangSz5.wangShuai}｜${yWangSz5.geJu}｜${yWangSz5.xunKongNote}")
            println(
                "[云博第十一章一节·父母 五例1 乾·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 五、父母病伤 例2 乾 甲辰 己巳 庚申 丙戌——**同盘重出**：第十章一例二 河北董某（第二次，2026-12-28 到；排盘 1964-05-11 戌时同前；
        //   前例未标乾坤、初锚以男，今师题「例2：乾、」合）：
        //   「此命从弱格易判。局中甲木为父，甲弱又被己土合绊不吉，父左腿因病而残。」
        val dongMou = chartOf(s("甲"), b("辰"), s("己"), b("巳"), s("庚"), b("申"), s("丙"), b("戌"), fromYear = 1964, toYear = 1964)
        val dyDongMou = DaYunCalculator.compute(dongMou, Gender.MALE)
        val yDongMou = YunBoCalculator.analyze(dongMou, dyDongMou, Gender.MALE)
        assertEquals("1964-05-11T19:00", dongMou.birthDateTime.toString()) // 戌时
        assertEquals("出生后 8 年 4 个月 26 天起运", dyDongMou.qiYunText)
        assertEquals(listOf("庚午运", "辛未运", "壬申运", "癸酉运", "甲戌运"), yDongMou.yuns.take(5).map { it.yunName }) // 顺排——甲（阳年）生男
        assertEquals(listOf("偏财", "正印", "七杀"), listOf("甲", "己", "丙").map { tenGodOfStem(dongMou.dayPillar.stem, s(it)).chinese }) // 「才 印 日元 杀」
        assertEquals("日柱庚申属甲寅旬——旬空子丑", yDongMou.xunKongNote) // 「（子丑空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yDongMou.kongWangNotes)
        // 「此命从弱格」「（从弱格）」——**格局不合**（读数同前例）：引擎依「月令三次受伤——日元反旺」之基线作身旺、身旺格（扶抑）。讲义前后两断相反：前例（第十章一例二）
        //   标「（从弱格）」而文曰「月令三次被制，局中只有时柱制身，综合分析庚金日元旺」；今标「（从弱格）」、文曰「此命从弱格易判」——从其标与今文计不合，待师示
        assertEquals("身旺", yDongMou.wangShuai) // 前例文曰「综合分析庚金日元旺」
        assertTrue(
            yDongMou.wangShuaiNote,
            yDongMou.wangShuaiNote.endsWith(
                "不足以制身——日元反旺（第八章五例「月令辰土……三次受制已无力，丙火日元反旺必从」、第十章例2「月令三次被制……综合分析庚金日元旺」）：日主旺",
            ),
        )
        assertEquals(2, yDongMou.zhiLiDu.first { it.label == "月支巳" }.zhi) // 年支辰泄（晦）、巳申合绊
        assertEquals(1, yDongMou.zhiLiDu.first { it.label == "月支巳" }.xie) // 生同柱月干己——泄伤
        assertEquals("身旺格（扶抑）", yDongMou.geJu)
        // 「局中甲木为父」——偏财唯年干甲一字；「甲弱」——季令处休之地；「被己土合绊」——年干甲与月干己甲己相合为互绊
        assertEquals("偏财", tenGodOfStem(dongMou.dayPillar.stem, dongMou.yearPillar.stem).chinese)
        assertEquals("甲己相合·合化土（一六之合）——命局相邻二干不以化论，相合为互绊", yDongMou.ganGuanXi[0].actions[0])
        // **六亲取法之注**——父：偏财年干甲（用神；与月干己相合互绊）；母：正印月干己、偏印年支辰、时支戌（皆忌神——引擎作身旺格）——并见，记二母之相
        assertEquals(
            "父——偏财为父：年干甲（用神；天干主外——外部环境；克坐下年支辰、与月干己相合（互绊）、克月干己；季令处休之地）；继父——正财：局中无",
            yDongMou.liuQinNotes[1],
        )
        assertEquals(
            "母——正印为母：月干己（忌神；天干主外——外部环境；得坐下月支巳之生、与年干甲相合（互绊）、为年干甲所克、泄于日干庚；季令处相之地）；" +
                "继母或干妈——偏印：年支辰（忌神；地支主内——内部环境；受制1次；季令处相之地）、时支戌（忌神；地支主内——内部环境；得生1次；季令处相之地）" +
                "——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；" +
                "生身与否（以格局之判为据）：月干己不生身（受伤（为坐支或邻干所克合冲））、年支辰不生身（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、" +
                "时支戌不生身（不帮扶（另列））；所应何事——继母、干妈、养母——视命局组合而定，不判",
            yDongMou.liuQinNotes[2],
        )
        // 「甲弱又被己土合绊不吉，父左腿因病而残」——用神弱而受制（合绊）与总说「为用……逢制凶」同向；左腿、因病之取象与吉凶应事，不判
        run {
            val old = YongShenCalculator.analyze(dongMou)
            val strength = StrengthEngine.analyze(dongMou)
            val teShu = TeShuGeJuCalculator.analyze(dongMou)
            val jb = JinBiaoCalculator.analyze(dongMou, null, Gender.MALE)
            println("[云博第十一章一节·父母 五例2 乾（＝十章一例二 河北董某 同盘重出）] ${dongMou.birthDateTime} ${dongMou.fullBazi}｜云博：${yDongMou.wangShuai}｜${yDongMou.geJu}｜${yDongMou.xunKongNote}")
            println(
                "[云博第十一章一节·父母 五例2 乾·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 六、丧父丧母 例1 上集镇牟某 丁亥 庚戌 壬申 甲戌——**同盘重出**：第十章四节·一（一）空亡填实法则 例1 绥凌牟某（第二次，2026-12-29 到；
        //   地名前后不一——绥凌、上集镇；讲义四柱自相矛盾〔壬日戌时为庚戌，甲戌时属甲日、己日〕——直接构造四柱、占位生辰 1947-10-20 戌时同前；
        //   未标乾坤——大运逆排，丁（阴年）生男，与前锚合）：
        //   「月令戌土、时支戌土皆空亡。壬水日元生于亥年旺，年干丁火弱，但时干甲木旺泄身为用壬水日元旺不从。
        //   甲辰大运，遇流年壬午，午火合绊戌土，辰冲戌，亥旺克丁此年丧父。午火偏财启了坏作用父为凶。」
        val mouLiu = BaziResult(
            Pillar(s("丁"), b("亥")), Pillar(s("庚"), b("戌")), Pillar(s("壬"), b("申")), Pillar(s("甲"), b("戌")),
            LocalDateTime.of(1947, 10, 20, 20, 0),
        )
        val dyMouLiu = DaYunCalculator.compute(mouLiu, Gender.MALE)
        val yMouLiu = YunBoCalculator.analyze(mouLiu, dyMouLiu, Gender.MALE)
        assertEquals("出生后 3 年 9 个月 12 天起运", dyMouLiu.qiYunText)
        assertEquals(listOf("己酉运", "戊申运", "丁未运", "丙午运", "乙巳运", "甲辰运"), yMouLiu.yuns.take(6).map { it.yunName }) // 逆排——丁（阴年）生男；与讲义所列合
        assertEquals(listOf("正财", "偏印", "食神"), listOf("丁", "庚", "甲").map { tenGodOfStem(mouLiu.dayPillar.stem, s(it)).chinese }) // 「财 枭 日元 食」
        assertEquals("日柱壬申属甲子旬——旬空戌亥（局中月支戌、时支戌空亡）——月令戌空亡，以年支亥为令", yMouLiu.xunKongNote) // 「（戌亥空）」「月令戌土、时支戌土皆空亡」
        assertEquals("身旺", yMouLiu.wangShuai) // 「壬水日元生于亥年旺」
        // 「时干甲木旺泄身为用壬水日元旺不从」「（身旺格）」——**格局不合（讲义前后两断相反）**：前例（第十章四节·一例1）曰「壬水日元从强格……时干甲木生于亥年亦旺
        //   泄身有力，从强用伤食」，引擎作从强格·从比（时干甲坐戌无根，虚浮不以力论）——与前例合；今曰「旺不从」、标「（身旺格）」——从今文计不合。
        //   师两言时干甲「旺」（生于亥年）——干之有力可否由得令而定，待师示
        assertEquals("从强格·从比", yMouLiu.geJu)
        // 「年干丁火弱」——季令处死之地；「亥旺克丁」——年支亥克同柱年干丁
        assertTrue("${yMouLiu.tongZhuNotes}", yMouLiu.tongZhuNotes.any { it.startsWith("年支亥水克年干丁火") })
        // **六亲取法之注**——局中无偏财，正财亦为父：年干丁（忌神；为坐下年支亥所克）；无正印，偏印亦为母：月干庚、日支申
        assertEquals(
            "父——偏财：局中无；无偏财，正财亦为父：年干丁（忌神；天干主外——外部环境；为坐下年支亥所克、克月干庚；季令处死之地）",
            yMouLiu.liuQinNotes[1],
        )
        assertEquals(
            "母——正印：局中无；无正印，偏印亦为母：月干庚（用神；天干主外——外部环境；得坐下月支戌之生、为年干丁所克、泄于日干壬；季令处休之地）、" +
                "日支申（用神；地支主内——内部环境；不受制、不得生；季令处休之地）",
            yMouLiu.liuQinNotes[2],
        )
        // 「甲辰大运，遇流年壬午」——甲辰运 2001–2010，2002 壬午
        val mouJiaChen6 = yMouLiu.yuns.single { it.yunName.startsWith("甲辰") }
        assertEquals("2001-2010", mouJiaChen6.yearRange)
        // 「午火合绊戌土」——流年支午合空亡之月支戌、时支戌（填实）；「辰冲戌」——运支辰冲月支戌、时支戌
        assertTrue(
            "${mouJiaChen6.tianShiNotes}",
            mouJiaChen6.tianShiNotes.contains("2002壬午：流年支午合命局月支戌、命局时支戌（午戌合绊（墓地半合））——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"),
        )
        assertTrue(
            "${mouJiaChen6.yunZhiNotes}",
            mouJiaChen6.yunZhiNotes.contains("运支辰冲命局月支戌（辰戌相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        assertTrue(
            "${mouJiaChen6.liuNianZhiNotes}",
            mouJiaChen6.liuNianZhiNotes.contains("2002壬午：流年支午合命局月支戌（午戌合绊·墓地半合·合化火）——戌增力、午减力"),
        )
        // 「亥旺克丁」——年支亥克年干丁（局中）；是年流年干壬合年干丁、克年干丁；流年干壬即日干壬（来到流年上）
        assertTrue(
            "${mouJiaChen6.liuNianNotes}",
            mouJiaChen6.liuNianNotes.contains("2002壬午：流年干壬合命局年干丁（丁壬合化木）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        assertTrue("${mouJiaChen6.liuNianGanNotes}", mouJiaChen6.liuNianGanNotes.contains("2002壬午：流年干壬克年干丁·力小（异性相克力小）"))
        // 「午火偏财启了坏作用父为凶」——午之本气丁于壬水为正财，偏财丙局中亦无（称异——同一例1「午火偏财为父」而午为正财；父星之取，待问）
        assertEquals("正财", tenGodOfBranch(mouLiu.dayPillar.stem, b("午")).chinese)
        // 「此年丧父」「午火偏财启了坏作用父为凶」——吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(mouLiu)
            val strength = StrengthEngine.analyze(mouLiu)
            val teShu = TeShuGeJuCalculator.analyze(mouLiu)
            val jb = JinBiaoCalculator.analyze(mouLiu, null, Gender.MALE)
            println("[云博第十一章一节·父母 六例1 上集镇牟某（＝十章四节一例1 绥凌牟某 同盘重出）] ${mouLiu.birthDateTime} ${mouLiu.fullBazi}｜云博：${yMouLiu.wangShuai}｜${yMouLiu.geJu}｜${yMouLiu.xunKongNote}")
            println(
                "[云博第十一章一节·父母 六例1·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 六、丧父丧母 例2 医院王某 辛亥 庚寅 丁卯 辛亥——**新盘**（讲义未标乾坤、未附生辰——大运「辛卯 壬辰 癸巳 甲午 乙未」顺排，辛（阴年）顺排为女，
        //   文称「此女」——坤造；辛亥年寅月之丁卯日辛亥时见于 1731-02-09、1911-02-26、1971-02-11，皆亥时，据「医院王某」与「雨水前寅木弱」取 1971-02-11——
        //   是年雨水 2 月 19 日，生于其前；1911-02-26 已过雨水）：
        //   「雨水前寅木弱，丁火日元坐下卯木相生不弱。庚金、辛金财星虽无根但寅卯木也不旺。综合平衡，丁火日元为偏旺不从旺。
        //   局中寅木正印为母亲，辛金偏财为父亲，庚金正财为继父。
        //   庚金正财克正印寅木为用，偏财辛金却不克寅木正印。母有二婚之象。而且继父对母亲很好。
        //   辛卯大运，癸亥年。辛金偏财被癸水化泄，流年亥水填实又化泄辛金偏财，偏财辛金被化之力尽失，此年父去世。
        //   壬辰大运，乙亥年。壬水化泄庚金，乙木合绊庚金，庚金被化无力克制寅木，寅木正印无制此年丧母。
        //   实际此女早丧父，母亲改嫁。」
        val yiWang = chartOf(s("辛"), b("亥"), s("庚"), b("寅"), s("丁"), b("卯"), s("辛"), b("亥"), fromYear = 1971, toYear = 1971)
        val dyYiWang = DaYunCalculator.compute(yiWang, Gender.FEMALE)
        val yYiWang = YunBoCalculator.analyze(yiWang, dyYiWang, Gender.FEMALE)
        assertEquals("1971-02-11T21:00", yiWang.birthDateTime.toString()) // 亥时
        assertEquals("出生后 7 年 6 个月 23 天起运", dyYiWang.qiYunText)
        assertEquals(listOf("辛卯运", "壬辰运", "癸巳运", "甲午运", "乙未运"), yYiWang.yuns.take(5).map { it.yunName }) // 顺排——辛（阴年）生女；与讲义所列合
        assertEquals(listOf("偏财", "正财", "偏财"), listOf("辛", "庚", "辛").map { tenGodOfStem(yiWang.dayPillar.stem, s(it)).chinese }) // 「才 财 日元 才」
        assertEquals("日柱丁卯属甲子旬——旬空戌亥（局中时支亥空亡）", yYiWang.xunKongNote) // 「（戌亥空）」
        // 「丁火日元为偏旺不从旺」「（身旺用财官伤）」——**旺衰、格局皆合**：身旺·身旺格（扶抑）
        assertEquals("身旺", yYiWang.wangShuai)
        assertEquals("身旺格（扶抑）", yYiWang.geJu)
        assertTrue(
            yYiWang.geJuNotes[0],
            yYiWang.geJuNotes[0].endsWith("本局：日元旺而克泄耗犹有力——年干辛、年支亥、月干庚、时干辛；生扶2字，未至重重；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。"),
        )
        // 「丁火日元坐下卯木相生不弱」——日支卯生同柱日干丁；「雨水前寅木弱」——节令先后（立春后、雨水前）之旺衰，引擎未立此法，待师示
        assertTrue("${yYiWang.huaNotes}", yYiWang.huaNotes.contains("日支卯生日干丁——卯木生丁火，日支卯木被日干丁火化泄"))
        // 「庚金正财克正印寅木为用，偏财辛金却不克寅木正印」——月干庚克同柱月支寅；年干辛、时干辛与月支寅异柱，不相作用
        assertEquals(listOf("月干庚金克月支寅木·力大（同性）——天干作用地支，月支寅减力"), yYiWang.tongZhuNotes)
        assertEquals("正印", tenGodOfBranch(yiWang.dayPillar.stem, yiWang.monthPillar.branch).chinese) // 「寅木正印为母亲」
        // **六亲取法之注**——父：偏财年干辛、时干辛（皆用神）；继父：正财月干庚（用神；克坐下月支寅）；母：正印月支寅（忌神）、偏印日支卯并见——注记「二母之相」
        //   （师于此例未言二母，而言「母有二婚之象」——称异待问）
        assertEquals(
            "父——偏财为父：年干辛（用神；天干主外——外部环境；泄于坐下年支亥；季令处囚之地）、时干辛（用神；天干主外——外部环境；泄于坐下时支亥、为日干丁所克；季令处囚之地）；" +
                "继父——正财：月干庚（用神；天干主外——外部环境；克坐下月支寅、为日干丁所克；季令处囚之地）",
            yYiWang.liuQinNotes[1],
        )
        assertEquals(
            "母——正印为母：月支寅（忌神；地支主内——内部环境；受制1次、得生1次；季令处旺之地）；" +
                "继母或干妈——偏印：日支卯（忌神；地支主内——内部环境；不受制、不得生；季令处旺之地）" +
                "——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；" +
                "生身与否（以格局之判为据）：月支寅生身、日支卯生身；所应何事——继母、干妈、养母——视命局组合而定，不判",
            yYiWang.liuQinNotes[2],
        )
        // 「辛卯大运，癸亥年」——辛卯运 1978–1987，1983 癸亥：「辛金偏财被癸水化泄」——流年干癸泄年干辛、时干辛；
        //   「流年亥水填实」——流年支亥即空亡之时支亥；「又化泄辛金偏财」——辛坐亥，辛金被坐下亥水化泄
        val xinMao6 = yYiWang.yuns.single { it.yunName.startsWith("辛卯") }
        assertEquals("1978-1987", xinMao6.yearRange)
        assertTrue(
            "${xinMao6.tianShiNotes}",
            xinMao6.tianShiNotes.contains("1983癸亥：流年支亥即命局时支亥——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"),
        )
        assertTrue(
            "${xinMao6.liuNianGanNotes}",
            xinMao6.liuNianGanNotes.containsAll(
                listOf("1983癸亥：流年干癸泄年干辛（年干辛生流年干癸）·力大（同性相生力大）", "1983癸亥：流年干癸泄时干辛（时干辛生流年干癸）·力大（同性相生力大）"),
            ),
        )
        assertTrue(
            "${yYiWang.huaNotes}",
            yYiWang.huaNotes.containsAll(listOf("年干辛坐年支亥——辛金生亥水，辛金被坐下亥水化泄", "时干辛坐时支亥——辛金生亥水，辛金被坐下亥水化泄")),
        )
        // 「壬辰大运，乙亥年」——壬辰运 1988–1997，1995 乙亥：「壬水化泄庚金」——运干壬泄月干庚；「乙木合绊庚金」——流年干乙合月干庚；流年支亥填实
        val renChen6 = yYiWang.yuns.single { it.yunName.startsWith("壬辰") }
        assertEquals("1988-1997", renChen6.yearRange)
        assertTrue("${renChen6.yunGanNotes}", renChen6.yunGanNotes.contains("运干壬泄月干庚（月干庚生运干壬）·力大（同性相生力大）"))
        assertTrue(
            "${renChen6.liuNianNotes}",
            renChen6.liuNianNotes.contains("1995乙亥：流年干乙合命局月干庚（乙庚合化金）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        assertTrue(
            "${renChen6.tianShiNotes}",
            renChen6.tianShiNotes.contains("1995乙亥：流年支亥即命局时支亥——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"),
        )
        // 「此年父去世」「此年丧母」「母有二婚之象」「继父对母亲很好」「实际此女早丧父，母亲改嫁」——吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(yiWang)
            val strength = StrengthEngine.analyze(yiWang)
            val teShu = TeShuGeJuCalculator.analyze(yiWang)
            val jb = JinBiaoCalculator.analyze(yiWang, null, Gender.FEMALE)
            println("[云博第十一章一节·父母 六例2 医院王某] ${yiWang.birthDateTime} ${yiWang.fullBazi}｜云博：${yYiWang.wangShuai}｜${yYiWang.geJu}｜${yYiWang.xunKongNote}")
            println(
                "[云博第十一章一节·父母 六例2 医院王某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 六、丧父丧母 例3 绥凌郑某 己酉 丁丑 丙申 辛卯——**新盘**（讲义未标乾坤、未附生辰——大运「戊寅 己卯 庚辰 辛巳 壬午」顺排，己（阴年）顺排为女——坤造；
        //   己酉年丑月之丙申日辛卯时见于 1730-01-14、1910-01-31、1970-01-16，皆卯时，据「绥凌郑某」与「己卯大运，遇己巳流年」取 1970-01-16——
        //   坤造己卯运 1986–1995 含己巳年 1989）：
        //   「时支卯木不生身，丙火日元从弱。
        //   日支申金偏财为父，时支卯木正印为母。
        //   己卯大运，卯木为食神可克制月令丑土，丑土为局中唯一生申金偏财，日支申金偏财无生，此运父不吉。
        //   遇己巳流年，巳火合绊申金偏财，申金之力尽失此年丧父。」
        val zhengMou = chartOf(s("己"), b("酉"), s("丁"), b("丑"), s("丙"), b("申"), s("辛"), b("卯"), fromYear = 1969, toYear = 1970)
        val dyZhengMou = DaYunCalculator.compute(zhengMou, Gender.FEMALE)
        val yZhengMou = YunBoCalculator.analyze(zhengMou, dyZhengMou, Gender.FEMALE)
        assertEquals("1970-01-16T05:00", zhengMou.birthDateTime.toString()) // 卯时
        assertEquals("出生后 6 年 5 个月 14 天起运", dyZhengMou.qiYunText)
        assertEquals(listOf("戊寅运", "己卯运", "庚辰运", "辛巳运", "壬午运"), yZhengMou.yuns.take(5).map { it.yunName }) // 顺排——己（阴年）生女；与讲义所列合
        assertEquals(listOf("伤官", "劫财", "正财"), listOf("己", "丁", "辛").map { tenGodOfStem(zhengMou.dayPillar.stem, s(it)).chinese }) // 「伤 劫 日元 财」
        assertEquals("日柱丙申属甲午旬——旬空辰巳", yZhengMou.xunKongNote) // 「（辰巳空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yZhengMou.kongWangNotes)
        // 「时支卯木不生身，丙火日元从弱」「（从弱格）」——**旺衰、格局皆合**：身弱·从弱格·从财（财三字独多）。
        //   「时支卯木不生身」——时支卯（正印）为日支申所克、时干辛所克，净受伤二次而无力（与三例2「时支午火不生日元己土」同语——时支之印不生日元之又一证）
        assertEquals("身弱", yZhengMou.wangShuai)
        assertEquals("从弱格·从财", yZhengMou.geJu)
        assertTrue(
            yZhengMou.geJuNotes[0],
            yZhengMou.geJuNotes[0].endsWith(
                "本局：日元弱而无有力之生扶——月干丁（虚浮无根（坐下丑不比不生））、时支卯（生扶、净受伤2次（无力））；" +
                    "克泄耗：从官杀（官杀）0字、从财（财）3字、从食伤（食伤）2字——从其旺者：从弱格·从财。",
            ),
        )
        assertEquals(2, yZhengMou.zhiLiDu.first { it.label == "时支卯" }.zhi)
        assertEquals("日支申金克时支卯木·力小（异性相克力小）", yZhengMou.zhiYong.first { it.pair == "日支申—时支卯" }.text)
        assertEquals("时干辛金克时支卯木·力大（同性）——天干作用地支，时支卯减力", yZhengMou.tongZhuNotes.last())
        // 「日支申金偏财为父，时支卯木正印为母」
        assertEquals("偏财", tenGodOfBranch(zhengMou.dayPillar.stem, zhengMou.dayPillar.branch).chinese)
        assertEquals("正印", tenGodOfBranch(zhengMou.dayPillar.stem, zhengMou.hourPillar.branch).chinese)
        // **六亲取法之注**——父：偏财日支申（用神；得月支丑之生）；继父：正财年支酉、时干辛；母：正印时支卯（忌神；受制2次）
        assertEquals(
            "父——偏财为父：日支申（用神；地支主内——内部环境；受制1次、得生1次；季令处相之地）；" +
                "继父——正财：年支酉（用神；地支主内——内部环境；得生2次；季令处相之地）、" +
                "时干辛（用神；天干主外——外部环境；克坐下时支卯、与日干丙相合（互绊）、为日干丙所克；季令处相之地）",
            yZhengMou.liuQinNotes[1],
        )
        assertEquals("母——正印为母：时支卯（忌神；地支主内——内部环境；受制2次；季令处囚之地）；继母或干妈——偏印：局中无", yZhengMou.liuQinNotes[2])
        // 「丑土为局中唯一生申金偏财」——局中生日支申者唯月支丑
        assertEquals("月支丑土生日支申金·力小（异性相生力小）", yZhengMou.zhiYong.first { it.pair == "月支丑—日支申" }.text)
        assertEquals(1, yZhengMou.zhiLiDu.first { it.label == "日支申" }.zeng)
        // 「己卯大运」——己卯运 1986–1995：「卯木……克制月令丑土」——运支卯克月支丑（卯之于丙为正印，讲义称「食神」——称异）
        val jiMao6 = yZhengMou.yuns.single { it.yunName.startsWith("己卯") }
        assertEquals("1986-1995", jiMao6.yearRange) // 己巳年（1989）在其中
        assertTrue("${jiMao6.yunZhiShengKeNotes}", jiMao6.yunZhiShengKeNotes.contains("运支卯克命局月支丑·木克土"))
        assertEquals("正印", tenGodOfBranch(zhengMou.dayPillar.stem, b("卯")).chinese) // 「卯木为食神」——卯之于丙为正印
        // 「遇己巳流年，巳火合绊申金偏财」——流年支巳合日支申
        assertTrue(
            "${jiMao6.liuNianZhiNotes}",
            jiMao6.liuNianZhiNotes.contains("1989己巳：流年支巳合命局日支申（巳申合绊·六合·合化水）——两方均减力"),
        )
        // 「日支申金偏财无生，此运父不吉」「申金之力尽失此年丧父」——吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(zhengMou)
            val strength = StrengthEngine.analyze(zhengMou)
            val teShu = TeShuGeJuCalculator.analyze(zhengMou)
            val jb = JinBiaoCalculator.analyze(zhengMou, null, Gender.FEMALE)
            println("[云博第十一章一节·父母 六例3 绥凌郑某] ${zhengMou.birthDateTime} ${zhengMou.fullBazi}｜云博：${yZhengMou.wangShuai}｜${yZhengMou.geJu}｜${yZhengMou.xunKongNote}")
            println(
                "[云博第十一章一节·父母 六例3 绥凌郑某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 六、丧父丧母 例4 坤 乙酉 甲申 甲午 己巳——**新盘**（讲义题「例4：坤：」——坤造；未附生辰——乙酉年申月之甲午日己巳时见于
        //   1765-09-05、1825-08-22、2005-09-07，皆巳时，据「乙酉大运」「丁亥年」取 2005-09-07——坤造乙酉运 2005–2014 含丁亥年 2007）：
        //   「此命局为从弱格。
        //   局中己土为父。乙酉大运，酉金合巳火不吉。丁亥年，亥水冲巳火大凶，己土无生被合此年父车祸身亡。」
        val li4 = chartOf(s("乙"), b("酉"), s("甲"), b("申"), s("甲"), b("午"), s("己"), b("巳"), fromYear = 2005, toYear = 2005)
        val dyLi4 = DaYunCalculator.compute(li4, Gender.FEMALE)
        val yLi4 = YunBoCalculator.analyze(li4, dyLi4, Gender.FEMALE)
        assertEquals("2005-09-07T09:00", li4.birthDateTime.toString()) // 巳时
        assertEquals("出生后 0 年 1 个月 30 天起运", dyLi4.qiYunText)
        assertEquals(listOf("乙酉运", "丙戌运", "丁亥运", "戊子运", "己丑运"), yLi4.yuns.take(5).map { it.yunName }) // 顺排——乙（阴年）生女
        assertEquals(listOf("劫财", "比肩", "正财"), listOf("乙", "甲", "己").map { tenGodOfStem(li4.dayPillar.stem, s(it)).chinese }) // 「劫 比 日元 财」
        assertEquals("日柱甲午属甲午旬——旬空辰巳（局中时支巳空亡）", yLi4.xunKongNote) // 「（辰巳空）」
        // 「此命局为从弱格」「（从弱格）」——**旺衰、格局皆合**：身弱·从弱格·从官杀（年干乙不贴日干、月干甲虚浮无根——生扶皆无力；时支巳空亡不计其字）
        assertEquals("身弱", yLi4.wangShuai)
        assertEquals("从弱格·从官杀", yLi4.geJu)
        assertTrue(
            yLi4.geJuNotes[0],
            yLi4.geJuNotes[0].endsWith(
                "本局：日元弱而无有力之生扶——年干乙（不贴日干，不直接生身）、月干甲（虚浮无根（坐下申不比不生））；" +
                    "克泄耗：从官杀（官杀）2字、从财（财）1字、从食伤（食伤）1字——从其旺者：从弱格·从官杀。",
            ),
        )
        // 「局中己土为父」——局中无偏财，正财亦为父：时干己（得坐下时支巳之生、与日干甲相合互绊）
        assertEquals("正财", tenGodOfStem(li4.dayPillar.stem, li4.hourPillar.stem).chinese)
        assertEquals(
            "父——偏财：局中无；无偏财，正财亦为父：时干己（用神；天干主外——外部环境；得坐下时支巳之生、与日干甲相合（互绊）、为日干甲所克；季令处休之地）",
            yLi4.liuQinNotes[1],
        )
        assertEquals("母——正印、偏印：局中无（母星不现）", yLi4.liuQinNotes[2])
        assertEquals("时支巳生时干己——巳火生己土，时支巳火被时干己土化泄", yLi4.huaNotes.last()) // 「己土无生」之「生」——坐下巳火
        assertEquals("甲己相合·合化土（一六之合）——命局相邻二干不以化论，相合为互绊", yLi4.ganGuanXi[2].actions[0]) // 「被合」——日干甲合时干己
        // 「乙酉大运，酉金合巳火不吉」——乙酉运 2005–2014：运支酉合空亡之时支巳
        val yiYou6 = yLi4.yuns.single { it.yunName.startsWith("乙酉") }
        assertEquals("2005-2014", yiYou6.yearRange) // 丁亥年（2007）在其中
        assertEquals(listOf("运支酉合命局时支巳（巳酉合绊·生地半合·合化金）——两方均减力"), yiYou6.yunZhiNotes)
        // 「丁亥年，亥水冲巳火大凶」——2007 丁亥：流年支亥冲时支巳（空亡填实）
        assertTrue(
            "${yiYou6.liuNianZhiNotes}",
            yiYou6.liuNianZhiNotes.contains("2007丁亥：流年支亥冲命局时支巳（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        assertTrue(
            "${yiYou6.tianShiNotes}",
            yiYou6.tianShiNotes.contains("2007丁亥：流年支亥冲命局时支巳（巳亥相冲）——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"),
        )
        // 「不吉」「大凶」「己土无生被合此年父车祸身亡」——吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(li4)
            val strength = StrengthEngine.analyze(li4)
            val teShu = TeShuGeJuCalculator.analyze(li4)
            val jb = JinBiaoCalculator.analyze(li4, null, Gender.FEMALE)
            println("[云博第十一章一节·父母 六例4 坤] ${li4.birthDateTime} ${li4.fullBazi}｜云博：${yLi4.wangShuai}｜${yLi4.geJu}｜${yLi4.xunKongNote}")
            println(
                "[云博第十一章一节·父母 六例4 坤·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 六、丧父丧母 例5 乾 丙申 壬辰 戊午 壬戌——**新盘**（讲义题「例5：乾、」——乾造；未附生辰——丙申年辰月之戊午日壬戌时见于
        //   1716-04-19、1956-04-21、2016-04-06，皆戌时，据「丁酉大运」「壬午年」取 1956-04-21——乾造丁酉运 2001–2010 含壬午年 2002）：
        //   「戊土日元生于辰月弱，坐下午火二次受伤无力生身，时支戌土生于辰月弱难为戊土之根，戊土日元从弱。
        //   局中无正印，午火偏印为母。
        //   丁酉大运，丁火印星合绊壬水不吉，申酉戌三合绊不吉，酉金合绊辰土为凶，戌土、辰土均受制。午火印星无制，此运克母。
        //   壬午年，丁壬正合，午火忌神旺不受制，此年丧母。」
        val li5 = chartOf(s("丙"), b("申"), s("壬"), b("辰"), s("戊"), b("午"), s("壬"), b("戌"), fromYear = 1956, toYear = 1956)
        val dyLi5 = DaYunCalculator.compute(li5, Gender.MALE)
        val yLi5 = YunBoCalculator.analyze(li5, dyLi5, Gender.MALE)
        assertEquals("1956-04-21T19:00", li5.birthDateTime.toString()) // 戌时
        assertEquals("出生后 4 年 8 个月 11 天起运", dyLi5.qiYunText)
        assertEquals(listOf("癸巳运", "甲午运", "乙未运", "丙申运", "丁酉运"), yLi5.yuns.take(5).map { it.yunName }) // 顺排——丙（阳年）生男；与讲义所列合
        assertEquals(listOf("偏印", "偏财", "偏财"), listOf("丙", "壬", "壬").map { tenGodOfStem(li5.dayPillar.stem, s(it)).chinese }) // 「枭 才 日元 才」
        assertEquals("日柱戊午属甲寅旬——旬空子丑", yLi5.xunKongNote) // 「（子丑空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yLi5.kongWangNotes)
        // 「戊土日元生于辰月弱」——身弱 ✓；「坐下午火二次受伤无力生身」——日支午为月支辰所泄（晦）、与时支戌合绊，净受伤二次 ✓
        assertEquals("身弱", yLi5.wangShuai)
        assertTrue(
            yLi5.geJuNotes[0],
            yLi5.geJuNotes[0].contains("无力之生扶：年干丙（不贴日干，不直接生身）、日支午（生扶、净受伤2次（无力））"),
        )
        assertEquals(2, yLi5.zhiLiDu.first { it.label == "日支午" }.zhi)
        assertEquals("月支辰泄日支午——辰丑土之中藏水，不克水、泄火（晦火），午火减力", yLi5.zhiYong.first { it.pair == "月支辰—日支午" }.text)
        assertEquals("午戌合绊（墓地半合·合化火）——日支午减力、时支戌增力〔第十章·二：相合为双方均受伤，时支戌旺受伤力轻、日支午弱受伤力重〕", yLi5.zhiYong.first { it.pair == "日支午—时支戌" }.text)
        // 「时支戌土生于辰月弱难为戊土之根，戊土日元从弱」「（从弱格）」——**格局不合**：引擎以时支戌（比肩，季令处旺之地、不受制、得午戌合绊之增力）
        //   为有力之生扶，作身弱格（扶抑）；师曰戌「生于辰月弱」——何以致弱（辰戌相冲乎？隔位；湿土当令燥土弱乎），待师示
        assertEquals(WangXiang.WANG, yLi5.zhiLiDu.first { it.label == "时支戌" }.state)
        assertEquals(1, yLi5.zhiLiDu.first { it.label == "时支戌" }.zeng)
        assertEquals("身弱格（扶抑）", yLi5.geJu)
        assertTrue(
            yLi5.geJuNotes[0],
            yLi5.geJuNotes[0].endsWith("本局：日元弱而犹有力之生扶——时支戌（生扶、无伤）；无力之生扶：年干丙（不贴日干，不直接生身）、日支午（生扶、净受伤2次（无力））；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"),
        )
        // 「局中无正印，午火偏印为母」——称异：午之本气丁于戊土为正印，偏印为年干丙（局中有丙）；引擎以本气论
        assertEquals("正印", tenGodOfBranch(li5.dayPillar.stem, li5.dayPillar.branch).chinese)
        assertEquals("偏印", tenGodOfStem(li5.dayPillar.stem, li5.yearPillar.stem).chinese)
        // **六亲取法之注**——父：偏财月干壬、时干壬（皆忌神）；母：正印日支午（用神；受制2次），偏印年干丙并见——注记「二母之相」（师未言二母，称异待问）
        assertEquals(
            "父——偏财为父：月干壬（忌神；天干主外——外部环境；克年干丙、为日干戊所克；季令处死之地）、" +
                "时干壬（忌神；天干主外——外部环境；为坐下时支戌所克、为日干戊所克；季令处死之地）；继父——正财：局中无",
            yLi5.liuQinNotes[1],
        )
        assertTrue(
            yLi5.liuQinNotes[2],
            yLi5.liuQinNotes[2].startsWith(
                "母——正印为母：日支午（用神；地支主内——内部环境；受制2次；季令处休之地）；继母或干妈——偏印：年干丙（用神；天干主外——外部环境；克坐下年支申、为月干壬所克；季令处休之地）" +
                    "——正印、偏印并见：二母之相（",
            ),
        )
        // 「丁酉大运」——丁酉运 2001–2010：「丁火印星合绊壬水不吉」——运干丁合月干壬、时干壬
        val dingYou6 = yLi5.yuns.single { it.yunName.startsWith("丁酉") }
        assertEquals("2001-2010", dingYou6.yearRange) // 壬午年（2002）在其中
        assertEquals("运干丁合命局月干壬、时干壬（丁壬合化木）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", dingYou6.heNote)
        // 「申酉戌三合绊不吉」——运支酉与年支申、时支戌成西方金局（引擎作三会，讲义称「三合」——称异）；「酉金合绊辰土为凶」——辰酉合绊
        assertEquals(
            listOf(
                "运支酉合命局月支辰（辰酉合绊·六合·合化金）——酉增力、辰减力",
                "运支酉与命局年支申、时支戌成三会西方金局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论",
            ),
            dingYou6.yunZhiNotes,
        )
        // 「壬午年，丁壬正合」——2002 壬午：流年干壬合运干丁；「午火忌神旺不受制」——流年支午即日支午（来到流年上）、流年干壬即月干壬、时干壬
        assertTrue(
            "${dingYou6.liuNianDuiYunNotes}",
            dingYou6.liuNianDuiYunNotes.contains("2002壬午：流年干壬合运干丁（丁壬合化木）——运与年之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        assertTrue(
            "${dingYou6.liuNianLaiYunNotes}",
            dingYou6.liuNianLaiYunNotes.contains("2002壬午：命局之干支来到流年上——流年干壬即命局月干壬、时干壬、支午即命局日支午"),
        )
        assertTrue("${dingYou6.liuNianZhiShengKeNotes}", dingYou6.liuNianZhiShengKeNotes.contains("2002壬午：流年支午帮命局日支午（同属火）"))
        // 「不吉」「为凶」「戌土、辰土均受制」「午火印星无制，此运克母」「午火忌神旺不受制，此年丧母」——吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(li5)
            val strength = StrengthEngine.analyze(li5)
            val teShu = TeShuGeJuCalculator.analyze(li5)
            val jb = JinBiaoCalculator.analyze(li5, null, Gender.MALE)
            println("[云博第十一章一节·父母 六例5 乾] ${li5.birthDateTime} ${li5.fullBazi}｜云博：${yLi5.wangShuai}｜${yLi5.geJu}｜${yLi5.xunKongNote}")
            println(
                "[云博第十一章一节·父母 六例5 乾·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 六、丧父丧母 例6 五马村李某 丁亥 癸卯 癸巳 庚申——**新盘**（讲义未标乾坤、未附生辰——大运「壬寅 辛丑 庚子 己亥 戊戌」逆排，丁（阴年）逆排为男——乾造；
        //   丁亥年卯月之癸巳日庚申时见于 1707-03-13、1887-03-29、1947-03-15，皆申时，据「五马村李某」与「戊戌大运，癸酉年」取 1947-03-15——乾造戊戌运 1990–1999 含癸酉年 1993）：
        //   「癸水日元生于卯月弱，时干庚金以时支申金为根（一次受伤）可生身为用。属身弱用印比。
        //   日支巳火偏财为父，时支申金正印为母。
        //   戊戌大运，癸酉年。戊土合绊癸水日元，日元癸水受伤不克偏财巳火。申酉戌三会绊不吉，时支申金被绊也不制偏财巳火，
        //   与此同时申金正印也被重伤。此年父母双双去世。」
        val li6 = chartOf(s("丁"), b("亥"), s("癸"), b("卯"), s("癸"), b("巳"), s("庚"), b("申"), fromYear = 1947, toYear = 1947)
        val dyLi6 = DaYunCalculator.compute(li6, Gender.MALE)
        val yLi6 = YunBoCalculator.analyze(li6, dyLi6, Gender.MALE)
        assertEquals("1947-03-15T15:00", li6.birthDateTime.toString()) // 申时
        assertEquals("出生后 2 年 11 个月 14 天起运", dyLi6.qiYunText)
        assertEquals(listOf("壬寅运", "辛丑运", "庚子运", "己亥运", "戊戌运"), yLi6.yuns.take(5).map { it.yunName }) // 逆排——丁（阴年）生男；与讲义所列合
        assertEquals(listOf("偏财", "比肩", "正印"), listOf("丁", "癸", "庚").map { tenGodOfStem(li6.dayPillar.stem, s(it)).chinese }) // 「才 比 日元 印」
        assertEquals("日柱癸巳属甲申旬——旬空午未", yLi6.xunKongNote) // 「（午未空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yLi6.kongWangNotes)
        // 「癸水日元生于卯月弱」「属身弱用印比」「（身弱用印比）」——**旺衰、格局皆合**：身弱·身弱格（扶抑）
        assertEquals("身弱", yLi6.wangShuai)
        assertEquals("身弱格（扶抑）", yLi6.geJu)
        assertTrue(
            yLi6.geJuNotes[0],
            yLi6.geJuNotes[0].endsWith(
                "本局：日元弱而犹有力之生扶——时干庚（贴日干、坐下有根、无伤——有力）；" +
                    "无力之生扶：年支亥（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、月干癸（虚浮无根（坐下卯不比不生））、" +
                    "时支申（生扶、合绊之季令弱者受伤力重（第十章·二）——净受伤1次而无力）；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。",
            ),
        )
        // 「时干庚金以时支申金为根（一次受伤）可生身为用」——时干庚坐申有根；时支申与日支巳合绊一次（相合之季令弱者受伤力重）
        assertEquals("巳申合绊（六合·合化水）——两方均减力〔第十章·二：相合为双方均受伤，日支巳旺受伤力轻、时支申弱受伤力重〕", yLi6.zhiYong.first { it.pair == "日支巳—时支申" }.text)
        assertEquals(1, yLi6.zhiLiDu.first { it.label == "时支申" }.zhi)
        assertEquals("庚生癸·力小（异性相生力小）", yLi6.ganGuanXi[2].actions[0]) // 「可生身为用」
        // 「日支巳火偏财为父，时支申金正印为母」——称异：癸水见巳（本气丙）为正财，偏财为年干丁；时支申（本气庚）为正印✓
        assertEquals("正财", tenGodOfBranch(li6.dayPillar.stem, li6.dayPillar.branch).chinese) // 「日支巳火偏财」——巳之本气丙为正财
        assertEquals("偏财", tenGodOfStem(li6.dayPillar.stem, li6.yearPillar.stem).chinese) // 局中偏财——年干丁
        assertEquals("正印", tenGodOfBranch(li6.dayPillar.stem, li6.hourPillar.branch).chinese) // 「时支申金正印」
        // **六亲取法之注**——父：偏财年干丁（忌神）；继父：正财日支巳（忌神）；母：正印时干庚、时支申（皆用神）
        assertEquals(
            "父——偏财为父：年干丁（忌神；天干主外——外部环境；为坐下年支亥所克、为月干癸所克；季令处相之地）；" +
                "继父——正财：日支巳（忌神；地支主内——内部环境；受制2次、得生1次；季令处相之地）",
            yLi6.liuQinNotes[1],
        )
        assertEquals(
            "母——正印为母：时干庚（用神；天干主外——外部环境；泄于日干癸；季令处囚之地）、时支申（用神；地支主内——内部环境；受制1次；季令处囚之地）；继母或干妈——偏印：局中无",
            yLi6.liuQinNotes[2],
        )
        // 「戊戌大运，癸酉年」——戊戌运 1990–1999，1993 癸酉
        val wuXu6 = yLi6.yuns.single { it.yunName.startsWith("戊戌") }
        assertEquals("1990-1999", wuXu6.yearRange)
        // 「戊土合绊癸水日元」——运干戊合月干癸、日干癸；是年流年干癸又合运干戊
        assertEquals("运干戊合命局月干癸、日干癸（戊癸合化火）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", wuXu6.heNote)
        assertTrue(
            "${wuXu6.liuNianDuiYunNotes}",
            wuXu6.liuNianDuiYunNotes.contains("1993癸酉：流年干癸合运干戊（戊癸合化火）——运与年之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        // 「申酉戌三会绊不吉」——流年支酉与运支戌、命局时支申成三会西方金局
        assertTrue(
            "${wuXu6.liuNianZhiNotes}",
            wuXu6.liuNianZhiNotes.contains("1993癸酉：流年支酉与运支戌、命局时支申成三会西方金局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论"),
        )
        // 「时支申金被绊也不制偏财巳火」——命局申、巳本相合绊（两方均减力）；「申金正印也被重伤」「日元癸水受伤不克偏财巳火」「此年父母双双去世」——吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(li6)
            val strength = StrengthEngine.analyze(li6)
            val teShu = TeShuGeJuCalculator.analyze(li6)
            val jb = JinBiaoCalculator.analyze(li6, null, Gender.MALE)
            println("[云博第十一章一节·父母 六例6 五马村李某] ${li6.birthDateTime} ${li6.fullBazi}｜云博：${yLi6.wangShuai}｜${yLi6.geJu}｜${yLi6.xunKongNote}")
            println(
                "[云博第十一章一节·父母 六例6 五马村李某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章一节·父母 六、丧父丧母 例7 上集镇张某 辛卯 戊戌 己丑 丙寅＝第十章二节七例一 绥凌粮库张某 **同盘重出（第二次，2026-12-29 到）**——
        //   地名前后不一（绥凌粮库、上集镇）；讲义未标乾坤、未附生辰——辛卯年戌月之己丑日丙寅时见于 1711-10-14、1891-10-30、1951-10-16，皆寅时，
        //   同前锚取 1951-10-16 寅时（壬辰年 1952 尚未行运）；今列大运「丁酉 丙申 乙未 甲午 癸巳 壬辰」逆排，辛（阴年）逆排为男——与前锚合；
        //   乾造壬辰运 2004–2013 含丁亥年 2007（坤造顺排无壬辰运）。**旺衰、格局皆合**（同盘重出，不另计；引擎无改、注文无改）：
        //   「日支丑土二次受制无力，年支卯木与时支寅木又不克身，己土日元只能从强。
        //   时干丙火正印为母亲，坐下逢寅木生吉。
        //   壬辰大运，辰土三会绊寅卯木，寅木被制不吉。壬水冲丙火，此运丧母。遇流年丁亥，亥合寅，此年丧母。」
        val zhang7 = chartOf(s("辛"), b("卯"), s("戊"), b("戌"), s("己"), b("丑"), s("丙"), b("寅"), fromYear = 1951, toYear = 1951)
        val dyZhang7 = DaYunCalculator.compute(zhang7, Gender.MALE)
        val yZhang7 = YunBoCalculator.analyze(zhang7, dyZhang7, Gender.MALE)
        assertEquals("1951-10-16T03:00", zhang7.birthDateTime.toString()) // 寅时
        assertEquals("出生后 2 年 2 个月 22 天起运", dyZhang7.qiYunText)
        assertEquals(listOf("丁酉运", "丙申运", "乙未运", "甲午运", "癸巳运", "壬辰运"), yZhang7.yuns.take(6).map { it.yunName }) // 逆排——辛（阴年）生男；与讲义所列合
        assertEquals(listOf("食神", "劫财", "正印"), listOf("辛", "戊", "丙").map { tenGodOfStem(zhang7.dayPillar.stem, s(it)).chinese }) // 「食 劫 日元 印」
        assertEquals(
            listOf("偏印", "正印", "七杀", "正官", "偏财", "正财"),
            listOf("丁", "丙", "乙", "甲", "癸", "壬").map { tenGodOfStem(zhang7.dayPillar.stem, s(it)).chinese },
        ) // 大运「枭 印 杀 官 才 财」——运干之十神
        assertEquals("日柱己丑属甲申旬——旬空午未", yZhang7.xunKongNote) // 「（午未空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yZhang7.kongWangNotes)
        // 「（从强格）」「己土日元只能从强」——身旺·从强格·从比✓
        assertEquals("身旺", yZhang7.wangShuai)
        assertEquals("从强格·从比", yZhang7.geJu)
        // 「日支丑土二次受制无力」——丑戌互刑、时支寅木克之：二次受制（辰丑之于戊己土不帮扶，本不以生扶论）
        assertEquals(2, yZhang7.zhiLiDu.first { it.label == "日支丑" }.zhi)
        // 「年支卯木……不克身」——卯戌合绊（相合之季令弱者受伤力重）、年干辛金克之：二次受制；年支不邻日支，不直接克身
        assertEquals(2, yZhang7.zhiLiDu.first { it.label == "年支卯" }.zhi)
        // 「时支寅木……不克身」——生同柱时干丙（前例之文「通过时干丙火通关来生日元己土」）而泄、季令处囚
        assertEquals(0, yZhang7.zhiLiDu.first { it.label == "时支寅" }.zhi)
        assertEquals(1, yZhang7.zhiLiDu.first { it.label == "时支寅" }.xie)
        assertTrue("${yZhang7.huaNotes}", yZhang7.huaNotes.contains("时支寅生时干丙——寅木生丙火，时支寅木被时干丙火化泄"))
        // 「时干丙火正印为母亲，坐下逢寅木生吉」——正印为母✓；「得坐下时支寅之生」✓（用神逢生——与通则「为用逢生或旺相吉」同向；吉凶不判）
        assertEquals("正印", tenGodOfStem(zhang7.dayPillar.stem, zhang7.hourPillar.stem).chinese)
        assertEquals("父——偏财、正财：局中无（父星不现）", yZhang7.liuQinNotes[1])
        assertEquals(
            "母——正印为母：时干丙（用神；天干主外——外部环境；得坐下时支寅之生、泄于日干己；季令处休之地）；继母或干妈——偏印：局中无",
            yZhang7.liuQinNotes[2],
        )
        // 「壬辰大运」——2004–2013
        val renChen7 = yZhang7.yuns.single { it.yunName.startsWith("壬辰") }
        assertEquals("2004-2013", renChen7.yearRange)
        // 「辰土三会绊寅卯木」——运支辰与年支卯、时支寅成三会东方木局（师此曰「三会」，与引擎之名合；前例〔壬辰年〕曰「辰土冲戌土合绊寅卯木」——冲戌之条引擎亦列）
        assertTrue(
            "${renChen7.yunZhiNotes}",
            renChen7.yunZhiNotes.contains("运支辰与命局年支卯、时支寅成三会东方木局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论"),
        )
        assertTrue(
            "${renChen7.yunZhiNotes}",
            renChen7.yunZhiNotes.contains("运支辰冲命局月支戌（辰戌相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        // 「壬水冲丙火」——运干壬冲命局时干丙（冲、克并陈）；孰弱——引擎以字数（入运干壬则水一、火一）比季令（水死、火休）谓壬减力大，
        //   师以此冲断母星之伤：冲之孰伤重（第十章四节·（十一）5 乾隆例）之又一证，待师示
        assertEquals("运干壬冲命局时干丙：丙壬相冲——相冲双方均减力，旺者减力小，弱者减力大（壬之水力弱，减力大）", renChen7.chongNote)
        assertTrue("${renChen7.yunGanNotes}", renChen7.yunGanNotes.contains("运干壬克时干丙·力大（同性相克力大）"))
        // 「遇流年丁亥，亥合寅」——2007 丁亥在壬辰运；流年支亥合命局时支寅；是年流年干丁合运干壬（师未言，引擎并记）
        assertTrue(
            "${renChen7.liuNianZhiNotes}",
            renChen7.liuNianZhiNotes.contains("2007丁亥：流年支亥合命局时支寅（寅亥合绊·六合·合化木）——寅增力、亥减力"),
        )
        assertTrue(
            "${renChen7.liuNianDuiYunNotes}",
            renChen7.liuNianDuiYunNotes.contains("2007丁亥：流年干丁合运干壬（丁壬合化木）——运与年之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        // 「寅木被制不吉」「此运丧母」「此年丧母」——吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(zhang7)
            val strength = StrengthEngine.analyze(zhang7)
            val teShu = TeShuGeJuCalculator.analyze(zhang7)
            val jb = JinBiaoCalculator.analyze(zhang7, null, Gender.MALE)
            println("[云博第十一章一节·父母 六例7 上集镇张某（同盘重出）] ${zhang7.birthDateTime} ${zhang7.fullBazi}｜云博：${yZhang7.wangShuai}｜${yZhang7.geJu}｜${yZhang7.xunKongNote}")
            println(
                "[云博第十一章一节·父母 六例7 上集镇张某（同盘重出）·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章二节·兄弟姐妹 一、兄弟姐妹有能力为官 例1 绥凌邓某 癸卯 乙丑 甲申 甲子——**新盘**（2026-12-29 到；讲义未标乾坤、未列大运、未附生辰——
        //   癸卯年丑月之甲申日甲子时：近世唯 1964-02-05 立春前之子时〔日柱甲申、立春在子时之后——零时至一时为癸卯 乙丑 甲申 甲子，正午已是甲辰 丙寅〕，
        //   古历另见 1724-02-03、1784-01-19 零时，2024-01-21 零时；据「绥凌邓某」取 1964；「时干甲木比肩为兄弟」「月干乙木劫财……姐妹」——比肩为同性，暂锚乾造）：
        //   「甲木日元生于丑月弱，时干甲木有坐下子水生身可帮助日元，甲木日元弱取印比为用。时干甲木比肩为兄弟，坐下逢生，兄弟有能力为官。
        //   也可以看成申金官星生子水印星，印星又生甲木比肩，所以兄弟为官。
        //   月干乙木劫财逢年干癸水生，姐妹、朋友均有能力。比劫贴近帮日克，朋友兄弟关系好，得兄弟朋友之助。
        //   实际此人有一个哥哥一个弟弟和一个妹妹均有能力为官，而且此人朋友很多人缘非常好，常得兄弟，朋友之力。」
        val deng = chartOf(s("癸"), b("卯"), s("乙"), b("丑"), s("甲"), b("申"), s("甲"), b("子"), fromYear = 1963, toYear = 1964)
        assertEquals("1964-02-05T00:00", deng.birthDateTime.toString()) // 立春前之子时
        assertEquals("甲辰 丙寅 甲申 庚午", BaziCalculator.calculate(LocalDateTime.of(1964, 2, 5, 12, 0)).fullBazi) // 同日正午已过立春
        val dyDeng = DaYunCalculator.compute(deng, Gender.MALE)
        val yDeng = YunBoCalculator.analyze(deng, dyDeng, Gender.MALE)
        assertEquals("出生后 9 年 9 个月 13 天起运", dyDeng.qiYunText)
        assertEquals(listOf("甲子运", "癸亥运", "壬戌运", "辛酉运"), yDeng.yuns.take(4).map { it.yunName }) // 逆排——癸（阴年）生男
        assertEquals(listOf("甲子运1973-1982", "癸亥运1983-1992", "壬戌运1993-2002", "辛酉运2003-2012"), yDeng.yuns.take(4).map { it.yunName + it.yearRange })
        assertEquals(listOf("正印", "劫财", "比肩"), listOf("癸", "乙", "甲").map { tenGodOfStem(deng.dayPillar.stem, s(it)).chinese }) // 「印 劫 日元 比」
        assertEquals("日柱甲申属甲申旬——旬空午未", yDeng.xunKongNote) // 「（午未空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yDeng.kongWangNotes)
        // 「甲木日元生于丑月弱」「甲木日元弱取印比为用」「（身弱用印比）」——**旺衰、格局皆合**：身弱·身弱格（扶抑）
        assertEquals("身弱", yDeng.wangShuai)
        assertEquals("身弱格（扶抑）", yDeng.geJu)
        assertTrue(yDeng.geJuNotes[0], yDeng.geJuNotes[0].contains("有力之生扶——时干甲（贴日干、坐下有根、无伤——有力）、时支子（生扶、无伤）"))
        // 「时干甲木有坐下子水生身可帮助日元」——时支子生同柱时干甲；时干甲与日干甲比和
        assertTrue("${yDeng.huaNotes}", yDeng.huaNotes.contains("时支子生时干甲——子水生甲木，时支子水被时干甲木化泄"))
        assertEquals(listOf("甲甲比和（同属木，无生克合）"), yDeng.ganGuanXi[2].actions)
        // 「也可以看成申金官星生子水印星，印星又生甲木比肩」（以比肩甲为其「日主」之变通取象，不判）——引擎：日支申与时支子申子合绊（生地半合）——申减力、子增力；时支子生时干甲
        assertEquals("申子合绊（生地半合·合化水）——日支申减力、时支子增力〔第十章·二：相合为双方均受伤，日支申旺受伤力轻、时支子弱受伤力重〕", yDeng.zhiYong.first { it.pair == "日支申—时支子" }.text)
        // 「月干乙木劫财逢年干癸水生」✓；「比劫贴近帮日克」——月干乙、时干甲与日干甲皆比和（「帮日克」疑当作「帮日元」）
        assertEquals(listOf("癸生乙·力大（同性相生力大）"), yDeng.ganGuanXi[0].actions)
        assertEquals(listOf("乙甲比和（同属木，无生克合）"), yDeng.ganGuanXi[1].actions)
        // **六亲取法之注**——「时干甲木比肩为兄弟，坐下逢生」「月干乙木劫财逢年干癸水生，姐妹、朋友均有能力」（feat eca1e89：末行「兄弟姐妹取法」）
        assertEquals("父——偏财：局中无；无偏财，正财亦为父：月支丑（忌神；地支主内——内部环境；受制2次；季令处旺之地）", yDeng.liuQinNotes[1])
        assertEquals(
            "母——正印为母：年干癸（用神；天干主外——外部环境；泄于坐下年支卯、泄于月干乙；季令处死之地）、时支子（用神；地支主内——内部环境；得生1次；季令处死之地）；继母或干妈——偏印：局中无",
            yDeng.liuQinNotes[2],
        )
        assertTrue(
            yDeng.liuQinNotes[3],
            yDeng.liuQinNotes[3].endsWith(
                "比肩：时干甲（用神；天干主外——外部环境；得坐下时支子之生；季令处囚之地）；" +
                    "劫财：年支卯（用神；地支主内——内部环境；得生1次；季令处囚之地）、月干乙（用神；天干主外——外部环境；克坐下月支丑、得年干癸之生；季令处囚之地）；" +
                    "同事、朋友、同学亦从比肩劫财论；" +
                    "「简单归纳为一句话看命局中比肩劫财所启的作用大小及好坏作用而断」——手足情深、得朋友之力，抑兄弟反目、常犯小人，不判",
            ),
        )
        // 坤造读数并录（讲义未标乾坤）：顺排——丙寅 1964–1973
        val dyDengF = DaYunCalculator.compute(deng, Gender.FEMALE)
        assertEquals(listOf("丙寅运1964-1973", "丁卯运1974-1983"), YunBoCalculator.analyze(deng, dyDengF, Gender.FEMALE).yuns.take(2).map { it.yunName + it.yearRange })
        // 「兄弟有能力为官」「姐妹、朋友均有能力」「实际此人有一个哥哥一个弟弟和一个妹妹」「人缘非常好」——手足之数、为官与否、得力与否，不判
        run {
            val old = YongShenCalculator.analyze(deng)
            val strength = StrengthEngine.analyze(deng)
            val teShu = TeShuGeJuCalculator.analyze(deng)
            val jb = JinBiaoCalculator.analyze(deng, null, Gender.MALE)
            println("[云博第十一章二节·兄弟姐妹 一例1 绥凌邓某] ${deng.birthDateTime} ${deng.fullBazi}｜云博：${yDeng.wangShuai}｜${yDeng.geJu}｜${yDeng.xunKongNote}")
            println(
                "[云博第十一章二节·兄弟姐妹 一例1 绥凌邓某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章二节·兄弟姐妹 一、兄弟姐妹有能力为官 例2 医院陈某 丙戌 庚子 壬申 壬寅＝第九章例一 上集镇陈某 **同盘重出（第二次，2026-12-29 到）**——
        //   地名前后不一（上集镇、医院）；未标乾坤、未列大运、未附生辰——丙戌年子月之壬申日壬寅时见于 1946-12-24、2006-12-09，皆寅时，
        //   据「医院陈某」「兄弟五人……其余四人皆为官」取 1946-12-24 寅时（同前锚）；大运顺排、丙（阳年）——乾造（与前锚合）。
        //   **旺衰、格局皆合**（同盘重出，不另计；引擎无改、注文无改）：
        //   「壬水日元生于子月旺，年支戌土官星无伤克子水比肩有力，年于丙火无伤又有根克庚金印星有力。身旺却不从旺，取财官伤为用。
        //   此命局中月令子水，及时干壬水均受制，兄弟皆比本人强。
        //   戌土克子水，兄弟为官。
        //   实际此人兄弟五人，本人工作平平，其余四人皆为官。」
        val chen2 = chartOf(s("丙"), b("戌"), s("庚"), b("子"), s("壬"), b("申"), s("壬"), b("寅"), fromYear = 1946, toYear = 1947)
        val dyChen2 = DaYunCalculator.compute(chen2, Gender.MALE)
        val yChen2 = YunBoCalculator.analyze(chen2, dyChen2, Gender.MALE)
        assertEquals("1946-12-24T03:00", chen2.birthDateTime.toString()) // 寅时
        assertEquals("出生后 4 年 5 个月 15 天起运", dyChen2.qiYunText)
        assertEquals(listOf("辛丑运1951-1960", "壬寅运1961-1970", "癸卯运1971-1980", "甲辰运1981-1990"), yChen2.yuns.take(4).map { it.yunName + it.yearRange }) // 顺排——丙（阳年）生男
        assertEquals(listOf("偏财", "偏印", "比肩"), listOf("丙", "庚", "壬").map { tenGodOfStem(chen2.dayPillar.stem, s(it)).chinese }) // 「才 枭 日元 比」
        assertEquals("日柱壬申属甲子旬——旬空戌亥", yChen2.xunKongNote) // 「（戌亥空）」——年支戌虽在旬空，太岁不能空
        assertEquals(
            listOf("年支戌虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"),
            yChen2.kongWangNotes,
        )
        // 「壬水日元生于子月旺」「身旺却不从旺，取财官伤为用」「（身旺用财官伤）」——身旺·身旺格（扶抑）✓
        assertEquals("身旺", yChen2.wangShuai)
        assertEquals("身旺格（扶抑）", yChen2.geJu)
        assertTrue(yChen2.geJuNotes[0], yChen2.geJuNotes[0].contains("本局：日元旺而克泄耗犹有力——年干丙、年支戌、时支寅；抑得住——身旺格（扶抑格），用神取财、官、伤"))
        // 「年支戌土官星无伤克子水比肩有力」——年支戌不受制、克月支子·力大；「官星」——戌本气戊为七杀（官杀通称）；「子水比肩」称异：子之本气癸于壬水为劫财
        assertEquals("年支戌土克月支子水·力大（同性相克力大）", yChen2.zhiYong.first { it.pair == "年支戌—月支子" }.text)
        assertEquals(0, yChen2.zhiLiDu.first { it.label == "年支戌" }.zhi)
        assertEquals("七杀", tenGodOfBranch(chen2.dayPillar.stem, chen2.yearPillar.branch).chinese)
        assertEquals("劫财", tenGodOfBranch(chen2.dayPillar.stem, chen2.monthPillar.branch).chinese)
        // 「年于丙火无伤又有根克庚金印星有力」（「年于」疑当作「年干」）——年干丙克月干庚·力大；月干庚生身、与时干壬比和
        assertEquals(listOf("丙克庚·力大（同性相克力大）"), yChen2.ganGuanXi[0].actions)
        assertEquals(listOf("庚生壬·力大（同性相生力大）"), yChen2.ganGuanXi[1].actions)
        assertEquals(listOf("壬壬比和（同属水，无生克合）"), yChen2.ganGuanXi[2].actions)
        // 「月令子水，及时干壬水均受制」——月支子：力度簿受制一次（戌克）而得生二次（申子合绊之增力、月干庚生之），净受伤 0；
        //   时干壬：「时干壬坐时支寅——壬水生寅木，壬水被坐下寅木化泄」——师统谓之受制（称异：得生相抵者师仍言受制）
        assertEquals(1, yChen2.zhiLiDu.first { it.label == "月支子" }.zhi)
        assertEquals(2, yChen2.zhiLiDu.first { it.label == "月支子" }.zeng)
        assertTrue("${yChen2.huaNotes}", yChen2.huaNotes.contains("时干壬坐时支寅——壬水生寅木，壬水被坐下寅木化泄"))
        // **六亲取法之注**——比肩：时干壬；劫财：月支子（身旺格——比劫皆忌神）
        assertTrue(
            yChen2.liuQinNotes[3],
            yChen2.liuQinNotes[3].contains(
                "比肩：时干壬（忌神；天干主外——外部环境；泄于坐下时支寅；季令处旺之地）；劫财：月支子（忌神；地支主内——内部环境；受制1次、得生2次；季令处旺之地）；",
            ),
        )
        // 「兄弟皆比本人强」「戌土克子水，兄弟为官」「兄弟五人，本人工作平平，其余四人皆为官」——手足之数、为官与否、本人之平，不判
        run {
            val old = YongShenCalculator.analyze(chen2)
            val strength = StrengthEngine.analyze(chen2)
            val teShu = TeShuGeJuCalculator.analyze(chen2)
            val jb = JinBiaoCalculator.analyze(chen2, null, Gender.MALE)
            println("[云博第十一章二节·兄弟姐妹 一例2 医院陈某（同盘重出）] ${chen2.birthDateTime} ${chen2.fullBazi}｜云博：${yChen2.wangShuai}｜${yChen2.geJu}｜${yChen2.xunKongNote}")
            println(
                "[云博第十一章二节·兄弟姐妹 一例2 医院陈某（同盘重出）·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章二节·兄弟姐妹 二、兄弟姐妹官灾 例 乾 丙午 丙申 辛亥 辛卯——**新盘**（2026-12-29 到；讲义题「例：乾、」——乾造；未附生辰——
        //   丙午年申月之辛亥日辛卯时见于 1906-09-04、1966-08-20，皆卯时，据「己亥大运，辛巳年」取 1966-08-20 卯时——乾造己亥运 1993–2002 含辛巳年 2001
        //   （与讲义所列大运「丁酉 戊戌 己亥 庚子 辛丑」合）。**旺衰合、格局不合**——「月令申金三次受制应有力，时干辛金无伤能帮日元，辛金日元弱」「（身弱格）」：
        //   引擎身弱✓；师身弱格，引擎以月支申净受伤三次（年支午克、月干丙克、生亥泄）、时干辛虚浮无根（坐下卯不比不生，且卯空亡）为无力之生扶，作从弱格·从官杀。
        //   「月令申金为兄弟，在局中受制兄弟不吉易有官灾。辛金比肩靠近日元，兄弟感情好。
        //   己亥大运，辛巳年。巳火冲申金不吉，哥哥入狱。」
        val erGuanZai = chartOf(s("丙"), b("午"), s("丙"), b("申"), s("辛"), b("亥"), s("辛"), b("卯"), fromYear = 1966, toYear = 1966)
        val dyErGuanZai = DaYunCalculator.compute(erGuanZai, Gender.MALE)
        val yErGuanZai = YunBoCalculator.analyze(erGuanZai, dyErGuanZai, Gender.MALE)
        assertEquals("1966-08-20T05:00", erGuanZai.birthDateTime.toString()) // 卯时
        assertEquals("出生后 6 年 4 个月 28 天起运", dyErGuanZai.qiYunText)
        assertEquals(
            listOf("丁酉运1973-1982", "戊戌运1983-1992", "己亥运1993-2002", "庚子运2003-2012", "辛丑运2013-2022"),
            yErGuanZai.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——丙（阳年）生男；与讲义所列合
        assertEquals(listOf("正官", "正官", "比肩"), listOf("丙", "丙", "辛").map { tenGodOfStem(erGuanZai.dayPillar.stem, s(it)).chinese }) // 「官 官 日元 比」
        assertEquals("日柱辛亥属甲辰旬——旬空寅卯（局中时支卯空亡）", yErGuanZai.xunKongNote) // 「（寅卯空）」——局中时支卯空亡
        assertTrue("${yErGuanZai.kongWangNotes}", yErGuanZai.kongWangNotes[0].startsWith("时支卯空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）"))
        // 「辛金日元弱」——**旺衰合**：月支申二次受制（年支午克、月干丙克）
        assertEquals("身弱", yErGuanZai.wangShuai)
        assertTrue(
            yErGuanZai.wangShuaiNote,
            yErGuanZai.wangShuaiNote.contains(
                "月支申在局中二次受制（年支午火克月支申金·力大（同性相克力大） → 受克（减力）；月干丙火克月支申金（同柱干克支） → 受克（减力））——月令二次受伤，应小于50%",
            ),
        )
        assertEquals("年支午火克月支申金·力大（同性相克力大）", yErGuanZai.zhiYong.first { it.pair == "年支午—月支申" }.text)
        assertEquals("月支申金生日支亥水·力小（异性相生力小）", yErGuanZai.zhiYong.first { it.pair == "月支申—日支亥" && it.text.startsWith("月支申金生日支亥水") }.text)
        assertEquals(2, yErGuanZai.zhiLiDu.first { it.label == "月支申" }.zhi)
        assertEquals(1, yErGuanZai.zhiLiDu.first { it.label == "月支申" }.xie) // 生日支亥——泄；师并谓之「三次受制」（克二、泄一）
        assertEquals(0, yErGuanZai.zhiLiDu.first { it.label == "年支午" }.zhi)
        // 「时干辛金无伤能帮日元」「辛金比肩靠近日元」——日干辛—时干辛比和；时干辛局中所受唯「克坐下时支卯」
        assertEquals(listOf("丙丙比和（同属火，无生克合）"), yErGuanZai.ganGuanXi[0].actions)
        assertEquals(
            listOf("丙辛相合·合化水（三八之合）——命局相邻二干不以化论，相合为互绊", "丙克辛·力小（异性相克力小）"),
            yErGuanZai.ganGuanXi[1].actions,
        )
        assertEquals(listOf("辛辛比和（同属金，无生克合）"), yErGuanZai.ganGuanXi[2].actions)
        // 「（身弱格）」——**格局不合**：引擎以月支申净受伤三次、时干辛虚浮无根为无力之生扶，作从弱格·从官杀
        assertEquals("从弱格·从官杀", yErGuanZai.geJu)
        assertTrue(
            yErGuanZai.geJuNotes[0],
            yErGuanZai.geJuNotes[0].contains(
                "本局：日元弱而无有力之生扶——月支申（生扶、净受伤3次（无力））、时干辛（虚浮无根（坐下卯不比不生））；" +
                    "克泄耗：从官杀（官杀）3字、从财（财）0字、从食伤（食伤）1字——从其旺者：从弱格·从官杀",
            ),
        )
        // 「月令申金为兄弟」「哥哥入狱」——申之本气庚于辛金为劫财（师以之为兄弟——二节总说「比肩为同性，劫财为异性」、一例1「月干乙木劫财……姐妹」于此不一，注已改并列二例）
        assertEquals("劫财", tenGodOfBranch(erGuanZai.dayPillar.stem, erGuanZai.monthPillar.branch).chinese)
        assertEquals("比肩", tenGodOfStem(erGuanZai.dayPillar.stem, erGuanZai.hourPillar.stem).chinese)
        assertTrue(
            yErGuanZai.liuQinNotes[3],
            yErGuanZai.liuQinNotes[3].contains("二之例（乾）「月令申金为兄弟」（申为劫财）「哥哥入狱」——待师示；"),
        )
        assertTrue(
            yErGuanZai.liuQinNotes[3],
            yErGuanZai.liuQinNotes[3].contains(
                "比肩：时干辛（忌神；天干主外——外部环境；克坐下时支卯；季令处旺之地）；劫财：月支申（忌神；地支主内——内部环境；受制2次；季令处旺之地）；",
            ),
        ) // 引擎从弱格——比劫为忌神；师身弱格——比劫为用神（用忌之别随格局之不合）
        // 「己亥大运」——1993–2002；「辛巳年」——2001 在其中
        val jiHai = yErGuanZai.yuns.single { it.yunName.startsWith("己亥") }
        assertEquals("1993-2002", jiHai.yearRange)
        assertEquals(
            listOf("运支亥合命局时支卯（亥卯合绊·生地半合·合化木）——卯增力、亥减力；然时支卯在原局已受制（很弱），亦减力（水多木漂）"),
            jiHai.yunZhiNotes,
        )
        assertTrue("${jiHai.yunGanNotes}", jiHai.yunGanNotes.containsAll(listOf("运干己泄月干丙（月干丙生运干己）·力小（异性相生力小）", "运干己生日干辛·力大（同性相生力大）", "运干己生时干辛·力大（同性相生力大）")))
        assertTrue("${jiHai.yunZhiShengKeNotes}", jiHai.yunZhiShengKeNotes.contains("运支亥泄命局月支申（命局月支申生亥）"))
        assertEquals("命局之干支来到大运上（第十章三节四）：运干己不在命局、支亥即命局日支亥——运岁干支与大运流年直接作用时，以命局之干支被作用论", jiHai.laiYunNote)
        // 「辛巳年。巳火冲申金不吉」——引擎：流年支巳与月支申巳申合绊（六合——师曰冲，称异）、冲日支亥、冲运支亥；流年干辛合年干丙、月干丙
        assertTrue("${jiHai.liuNianZhiNotes}", jiHai.liuNianZhiNotes.contains("2001辛巳：流年支巳合命局月支申（巳申合绊·六合·合化水）——两方均减力"))
        assertTrue(
            "${jiHai.liuNianZhiNotes}",
            jiHai.liuNianZhiNotes.contains("2001辛巳：流年支巳冲命局日支亥（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        assertTrue(
            "${jiHai.liuNianNotes}",
            jiHai.liuNianNotes.contains("2001辛巳：流年干辛合命局年干丙、月干丙（丙辛合化水）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        assertTrue(
            "${jiHai.liuNianDuiYunNotes}",
            jiHai.liuNianDuiYunNotes.contains("2001辛巳：流年支巳冲运支亥（巳亥相冲）——受冲两方均减力；运与年相冲，大运之支受伤"),
        )
        // 坤造读数并录（师题「乾」——讲义所列大运顺排，亦唯乾造可锚）：逆排乙未 1970–1979、甲午 1980–1989，无己亥运
        assertEquals("出生后 3 年 11 个月 16 天起运", DaYunCalculator.compute(erGuanZai, Gender.FEMALE).qiYunText)
        assertEquals(
            listOf("乙未运1970-1979", "甲午运1980-1989"),
            YunBoCalculator.analyze(erGuanZai, DaYunCalculator.compute(erGuanZai, Gender.FEMALE), Gender.FEMALE).yuns.take(2).map { it.yunName + it.yearRange },
        )
        // 「兄弟不吉易有官灾」「兄弟感情好」「哥哥入狱」——兄弟星受制之应与应期，不判
        run {
            val old = YongShenCalculator.analyze(erGuanZai)
            val strength = StrengthEngine.analyze(erGuanZai)
            val teShu = TeShuGeJuCalculator.analyze(erGuanZai)
            val jb = JinBiaoCalculator.analyze(erGuanZai, null, Gender.MALE)
            println("[云博第十一章二节·兄弟姐妹 二 兄弟姐妹官灾 乾] ${erGuanZai.birthDateTime} ${erGuanZai.fullBazi}｜云博：${yErGuanZai.wangShuai}｜${yErGuanZai.geJu}｜${yErGuanZai.xunKongNote}")
            println(
                "[云博第十一章二节·兄弟姐妹 二 兄弟姐妹官灾 乾·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章二节·兄弟姐妹 三、克兄弟姐妹 例 北大村占某 癸丑 甲寅 己丑 甲子＝第七章例十五 上集镇战某、第八章六例一 上集镇占某、第十章三节九例一 乾、
        //   四节十例2 某个体户 **同盘重出（第五次，2026-12-29 到）**——地名前后不一（上集镇、北大村）；未标乾坤、未列大运、未附生辰——癸丑年寅月之己丑日甲子时
        //   见于 1973-02-22、2033-02-07，皆零时（子时），同前锚取 1973-02-22 子时；乾坤从三节九例一之「乾」。
        //   **旺衰、格局皆合**（同盘重出，不另计；引擎无改、注文无改）：
        //   「日支丑土不帮扶己土日元，己土日元从弱。
        //   局中丑土为兄弟，丑土在局中二次受制之力全无，此人克兄弟姐妹。
        //   实际此人之母共生兄弟姐妹十一人，现只剩命主一人，其余十人全部夭拆。」
        val zhanMou3 = chartOf(s("癸"), b("丑"), s("甲"), b("寅"), s("己"), b("丑"), s("甲"), b("子"), fromYear = 1973, toYear = 1973)
        val dyZhanMou3 = DaYunCalculator.compute(zhanMou3, Gender.MALE)
        val yZhanMou3 = YunBoCalculator.analyze(zhanMou3, dyZhanMou3, Gender.MALE)
        assertEquals("1973-02-22T00:00", zhanMou3.birthDateTime.toString()) // 子时
        assertEquals("出生后 5 年 10 个月 25 天起运", dyZhanMou3.qiYunText)
        assertEquals(
            listOf("癸丑运1979-1988", "壬子运1989-1998", "辛亥运1999-2008", "庚戌运2009-2018"),
            yZhanMou3.yuns.take(4).map { it.yunName + it.yearRange },
        ) // 逆排——癸（阴年）生男；三节九例一之「辛亥大运甲申年」在辛亥运 1999–2008
        assertEquals(listOf("偏财", "正官", "正官"), listOf("癸", "甲", "甲").map { tenGodOfStem(zhanMou3.dayPillar.stem, s(it)).chinese }) // 「才 官 日元 官」
        assertEquals("日柱己丑属甲申旬——旬空午未", yZhanMou3.xunKongNote) // 「（午未空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yZhanMou3.kongWangNotes)
        // 「日支丑土不帮扶己土日元，己土日元从弱」「（从弱格）」——身弱·从弱格·从官杀✓：局中无印比之字（辰丑之于戊己土不帮扶）
        assertEquals("身弱", yZhanMou3.wangShuai)
        assertEquals("从弱格·从官杀", yZhanMou3.geJu)
        assertTrue(
            yZhanMou3.geJuNotes[0],
            yZhanMou3.geJuNotes[0].contains("本局：日元弱而无有力之生扶——局中无印比之字；克泄耗：从官杀（官杀）3字、从财（财）2字、从食伤（食伤）0字——从其旺者：从弱格·从官杀"),
        )
        // 「局中丑土为兄弟」——丑之本气己于己土为比肩（年支丑、日支丑）；「丑土在局中二次受制之力全无」——日支丑：月支寅克之、时支子合绊之，二次受制；年支丑：寅克一次
        assertEquals("比肩", tenGodOfBranch(zhanMou3.dayPillar.stem, zhanMou3.dayPillar.branch).chinese)
        assertEquals("比肩", tenGodOfBranch(zhanMou3.dayPillar.stem, zhanMou3.yearPillar.branch).chinese)
        assertEquals("月支寅木克日支丑土·力小（异性相克力小）", yZhanMou3.zhiYong.first { it.pair == "月支寅—日支丑" }.text)
        assertEquals("月支寅木克年支丑土·力小（异性相克力小）", yZhanMou3.zhiYong.first { it.pair == "月支寅—年支丑" }.text)
        assertEquals(
            "子丑合绊（六合·合化土）——两方均减力〔第十章·二：相合为双方均受伤，时支子旺受伤力轻、日支丑弱受伤力重〕",
            yZhanMou3.zhiYong.first { it.pair == "日支丑—时支子" }.text,
        )
        assertEquals(2, yZhanMou3.zhiLiDu.first { it.label == "日支丑" }.zhi)
        assertEquals(1, yZhanMou3.zhiLiDu.first { it.label == "年支丑" }.zhi)
        assertTrue(yZhanMou3.riZhiNote, yZhanMou3.riZhiNote.startsWith("日支丑土在局中受伤2次（受制2）——日支二次受制时，日支之力尽失（第七章·四）"))
        // **六亲取法之注**——比肩：年支丑、日支丑（从弱格——忌神）；劫财：局中无
        assertTrue(
            yZhanMou3.liuQinNotes[3],
            yZhanMou3.liuQinNotes[3].contains(
                "比肩：年支丑（忌神；地支主内——内部环境；受制1次；季令处死之地）、日支丑（忌神；地支主内——内部环境；受制2次；季令处死之地）；劫财：局中无；",
            ),
        )
        // 「此人克兄弟姐妹」「共生兄弟姐妹十一人，现只剩命主一人，其余十人全部夭拆」（「夭拆」疑当作「夭折」）——手足之数与克兄弟姐妹之应，不判
        run {
            val old = YongShenCalculator.analyze(zhanMou3)
            val strength = StrengthEngine.analyze(zhanMou3)
            val teShu = TeShuGeJuCalculator.analyze(zhanMou3)
            val jb = JinBiaoCalculator.analyze(zhanMou3, null, Gender.MALE)
            println("[云博第十一章二节·兄弟姐妹 三 克兄弟姐妹 北大村占某（同盘重出）] ${zhanMou3.birthDateTime} ${zhanMou3.fullBazi}｜云博：${yZhanMou3.wangShuai}｜${yZhanMou3.geJu}｜${yZhanMou3.xunKongNote}")
            println(
                "[云博第十一章二节·兄弟姐妹 三 克兄弟姐妹 北大村占某（同盘重出）·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
    }

    @Test
    fun `云博案例锚点续三 第十一章三节婚姻诸例`() {
        fun s(c: String) = HeavenlyStem.entries.first { it.chinese == c }
        fun b(c: String) = EarthlyBranch.entries.first { it.chinese == c }
        // 第十一章三节·婚姻 绥凌高某 癸卯 庚申 庚子 辛巳——**新盘**（2026-12-29 到；讲义未标题序、未标乾坤、未附生辰——「时支巳火正官为丈夫」、
        //   大运「辛酉 壬戌 癸亥 甲子 乙丑」顺排，癸（阴年）顺排为女——坤造；癸卯年申月之庚子日辛巳时见于 1963-08-25、2023-08-10，皆巳时，
        //   据「绥凌高某」与「癸亥大运，乙亥年」「甲子大运，戊寅年……甲申年」取 1963-08-25 巳时——坤造癸亥运 1988–1997 含乙亥年 1995，
        //   甲子运 1998–2007 含戊寅年 1998、辛巳年 2001、壬午年 2002、甲申年 2004）。**旺衰合、格局不合**——「庚金日元生于申月旺」身旺✓；
        //   「庚金日元从强……属从强用伤食」「（从强用伤食）」，引擎以年支卯（正财——为月支申所克一次、得年干癸之生一次，相抵净受伤 0）为有力之财而碍从强，
        //   作身旺格（扶抑）：
        //   「庚金日元生于申月旺，年支卯木生于申月弱无力耗身，时支巳火空亡。庚金日元从强，日支子水生于申月旺泄身有力，伤食也为用神。属从强用伤食。
        //   时支巳火正官为丈夫，子水克之，丈夫有能力为官，自己亦为官，婚姻美满。
        //   癸亥大运，乙亥年，流年亥水冲巳火，巳火受制为吉，丈夫提升。
        //   甲子大运，戊寅年，寅木刑巳火（木多火弱），巳火官星受制大吉，丈夫又升官。
        //   甲子大运，辛巳年，流年巳火官星填实又受制，此年丈夫又升职。
        //   甲子大运，壬午年，午火官星冲日支子水，子水受伤巳火官星无制，此年丈夫官灾免职入狱。
        //   甲子大运，甲申年，申金合绊巳火官星，巳火填实受制大吉，此年丈夫官灾结束。」
        val gao = chartOf(s("癸"), b("卯"), s("庚"), b("申"), s("庚"), b("子"), s("辛"), b("巳"), fromYear = 1963, toYear = 1963)
        val dyGao = DaYunCalculator.compute(gao, Gender.FEMALE)
        val yGao = YunBoCalculator.analyze(gao, dyGao, Gender.FEMALE)
        assertEquals("1963-08-25T09:00", gao.birthDateTime.toString()) // 巳时
        assertEquals("出生后 4 年 9 个月 11 天起运", dyGao.qiYunText)
        assertEquals(
            listOf("辛酉运1968-1977", "壬戌运1978-1987", "癸亥运1988-1997", "甲子运1998-2007", "乙丑运2008-2017"),
            yGao.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——癸（阴年）生女；与讲义所列合
        assertEquals(listOf("伤官", "比肩", "劫财"), listOf("癸", "庚", "辛").map { tenGodOfStem(gao.dayPillar.stem, s(it)).chinese }) // 「伤 比 日元 劫」
        assertEquals(
            listOf("劫财", "食神", "伤官", "偏财", "正财"),
            listOf("辛", "壬", "癸", "甲", "乙").map { tenGodOfStem(gao.dayPillar.stem, s(it)).chinese },
        ) // 大运「劫 食 伤 才 财」——运干之十神
        assertEquals("日柱庚子属甲午旬——旬空辰巳（局中时支巳空亡）", yGao.xunKongNote) // 「（辰巳空）」「时支巳火空亡」
        assertTrue("${yGao.kongWangNotes}", yGao.kongWangNotes[0].startsWith("时支巳空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）"))
        // 「庚金日元生于申月旺」——**旺衰合**：身旺
        assertEquals("身旺", yGao.wangShuai)
        // 「年支卯木生于申月弱无力耗身」——年支卯为月支申所克一次、得年干癸之生一次（同柱干生支），季令处死之地；引擎计净受伤 0——有力之财
        assertEquals("月支申金克年支卯木·力小（异性相克力小）", yGao.zhiYong.first { it.pair == "月支申—年支卯" }.text)
        assertEquals(1, yGao.zhiLiDu.first { it.label == "年支卯" }.zhi)
        assertEquals(1, yGao.zhiLiDu.first { it.label == "年支卯" }.zeng)
        // 「日支子水生于申月旺泄身有力」——日支子季令处相之地、得生二次（申子合绊之增力、日干庚之生）、不受制
        assertEquals(
            "申子合绊（生地半合·合化水）——月支申减力、日支子增力〔第十章·二：相合为双方均受伤，月支申旺受伤力轻、日支子弱受伤力重〕",
            yGao.zhiYong.first { it.pair == "月支申—日支子" }.text,
        )
        assertEquals(2, yGao.zhiLiDu.first { it.label == "日支子" }.zeng)
        assertEquals(0, yGao.zhiLiDu.first { it.label == "日支子" }.zhi)
        // 「庚金日元从强……属从强用伤食」「（从强用伤食）」——**格局不合**：引擎以年支卯为有力之财而碍从强，作身旺格（扶抑）；
        //   试读「财官之支季令处死地而受制者无力（得生不抵）——唯施于从强之判」：本盘转从强格·从比（从强用伤食），而翻第十章三节·六亲作用论例3
        //   绥凌荣某 癸卯 庚申 庚寅 庚辰（同年月柱；师「庚金日元身旺却不从旺」——由合转不合），不落；两盘同年月柱而断异（其别在日时柱），待师示
        assertEquals("身旺格（扶抑）", yGao.geJu)
        assertTrue(yGao.geJuNotes[0], yGao.geJuNotes[0].contains("本局：日元旺而克泄耗犹有力——年干癸、年支卯、日支子；抑得住——身旺格（扶抑格）"))
        // 「时支巳火正官为丈夫」——称异：巳之本气丙于庚金为七杀（师以支之阴阳论：巳为阴支、庚为阳干——正官）；无正官，偏官亦为夫——同一字
        assertEquals("七杀", tenGodOfBranch(gao.dayPillar.stem, gao.hourPillar.branch).chinese)
        assertTrue(
            yGao.liuQinNotes[4],
            yGao.liuQinNotes[4].contains(
                "女命：夫——正官：局中无；无正官，偏官（七杀）亦为夫：时支巳（用神；地支主内——内部环境；空亡（等于没有，分析旺衰时不予考虑）、受制1次；季令处囚之地）；",
            ),
        ) // 引擎身旺格——财官为用；师从强格则官为忌
        // 「子水克之」——日支子水克时支巳火
        assertEquals("日支子水克时支巳火·力小（异性相克力小）", yGao.zhiYong.first { it.pair == "日支子—时支巳" }.text)
        assertEquals(1, yGao.zhiLiDu.first { it.label == "时支巳" }.zhi)
        // 「丈夫有能力为官，自己亦为官，婚姻美满」——应事，不判
        // 「癸亥大运，乙亥年」——癸亥运 1988–1997；「流年亥水冲巳火」——流年支亥冲命局时支巳，并空亡填实（运支亥亦冲时支巳）
        val guiHai = yGao.yuns.single { it.yunName.startsWith("癸亥") }
        assertEquals("1988-1997", guiHai.yearRange)
        assertTrue(
            "${guiHai.yunZhiNotes}",
            guiHai.yunZhiNotes.contains("运支亥冲命局时支巳（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        assertTrue(
            "${guiHai.liuNianZhiNotes}",
            guiHai.liuNianZhiNotes.contains("1995乙亥：流年支亥冲命局时支巳（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        assertTrue(
            "${guiHai.tianShiNotes}",
            guiHai.tianShiNotes.contains("1995乙亥：流年支亥冲命局时支巳（巳亥相冲）——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"),
        )
        // 「甲子大运」——1998–2007
        val jiaZi = yGao.yuns.single { it.yunName.startsWith("甲子") }
        assertEquals("1998-2007", jiaZi.yearRange)
        // 「戊寅年，寅木刑巳火（木多火弱）」——1998：流年支寅与时支巳——巳火弱，论刑（木多火塞）；并空亡填实
        assertTrue(
            "${jiaZi.liuNianZhiNotes}",
            jiaZi.liuNianZhiNotes.contains("1998戊寅：流年支寅与命局时支巳（寅巳）——巳火弱，论刑（木多火塞），两方均受伤"),
        )
        assertTrue(
            "${jiaZi.tianShiNotes}",
            jiaZi.tianShiNotes.contains("1998戊寅：流年支寅刑命局时支巳（寅巳（巳火弱，论刑））——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"),
        )
        // 「辛巳年，流年巳火官星填实又受制」——2001：流年支巳即时支巳——填实；为日支子所克
        assertTrue(
            "${jiaZi.tianShiNotes}",
            jiaZi.tianShiNotes.contains("2001辛巳：流年支巳即命局时支巳——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"),
        )
        assertTrue("${jiaZi.liuNianZhiShengKeNotes}", jiaZi.liuNianZhiShengKeNotes.contains("2001辛巳：流年支巳被命局日支子所克·水克火"))
        // 「壬午年，午火官星冲日支子水」——2002：子午相冲；「子水受伤巳火官星无制」——推断，不判
        assertTrue(
            "${jiaZi.liuNianZhiNotes}",
            jiaZi.liuNianZhiNotes.contains("2002壬午：流年支午冲命局日支子（子午相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        // 「甲申年，申金合绊巳火官星，巳火填实受制」——2004：流年支申合时支巳（巳申合绊）；并空亡填实
        assertTrue("${jiaZi.liuNianZhiNotes}", jiaZi.liuNianZhiNotes.contains("2004甲申：流年支申合命局时支巳（巳申合绊·六合·合化水）——两方均减力"))
        assertTrue(
            "${jiaZi.tianShiNotes}",
            jiaZi.tianShiNotes.contains("2004甲申：流年支申合命局时支巳（巳申合绊（六合））——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"),
        )
        // 「丈夫提升」「丈夫又升官」「丈夫又升职」「丈夫官灾免职入狱」「丈夫官灾结束」——吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(gao)
            val strength = StrengthEngine.analyze(gao)
            val teShu = TeShuGeJuCalculator.analyze(gao)
            val jb = JinBiaoCalculator.analyze(gao, null, Gender.FEMALE)
            println("[云博第十一章三节·婚姻 绥凌高某] ${gao.birthDateTime} ${gao.fullBazi}｜云博：${yGao.wangShuai}｜${yGao.geJu}｜${yGao.xunKongNote}")
            println(
                "[云博第十一章三节·婚姻 绥凌高某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 二、丈夫为官克夫例 绥凌宋某 癸卯 癸亥 丁丑 壬寅＝第十章四节·（十二）序延性 例二 绥棱宋某 **同盘重出（第二次，2026-12-29 到）**——
        //   地名前后不一（绥棱、绥凌）；未标乾坤、未附生辰——癸卯年亥月之丁丑日壬寅时见于 1963-11-30、2023-11-15，皆寅时，同前锚取 1963-11-30 寅时
        //   （坤造丁卯运 1996–2005 含庚辰年 2000）；大运「甲子 乙丑 丙寅 丁卯 戊辰」顺排，癸（阴年）——坤造，与前锚合。
        //   **旺衰、格局皆合**（同盘重出，不另计；引擎无改、注文无改）：
        //   「丁火日元生于亥月弱，年支卯木及时支寅木生于亥月旺又逢生，寅卯木虽然不生日元丁火但是在局中很旺又逢生。丁火日元不从弱，身弱用印比。
        //   壬水为正官，癸水为偏官，身弱正偏官贴近克身，命主必婚姻不顺有情人。壬水正官合身夫妻感情不好，壬水坐下寅木旺泄，丈夫有能力为官。
        //   丁卯大运，庚辰年。寅卯辰三会绊，寅木被绊不制壬水，庚金又生壬水正官，壬水正官无制又逢生大凶，丈夫溺水身亡。」
        val songKe = chartOf(s("癸"), b("卯"), s("癸"), b("亥"), s("丁"), b("丑"), s("壬"), b("寅"), fromYear = 1963, toYear = 1963)
        val dySongKe = DaYunCalculator.compute(songKe, Gender.FEMALE)
        val ySongKe = YunBoCalculator.analyze(songKe, dySongKe, Gender.FEMALE)
        assertEquals("1963-11-30T03:00", songKe.birthDateTime.toString()) // 寅时
        assertEquals("出生后 2 年 8 个月 6 天起运", dySongKe.qiYunText)
        assertEquals(
            listOf("甲子运1966-1975", "乙丑运1976-1985", "丙寅运1986-1995", "丁卯运1996-2005", "戊辰运2006-2015"),
            ySongKe.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——癸（阴年）生女；与讲义所列合
        assertEquals(listOf("七杀", "七杀", "正官"), listOf("癸", "癸", "壬").map { tenGodOfStem(songKe.dayPillar.stem, s(it)).chinese }) // 「杀 杀 日元 官」
        assertEquals(
            listOf("正印", "偏印", "劫财", "比肩", "伤官"),
            listOf("甲", "乙", "丙", "丁", "戊").map { tenGodOfStem(songKe.dayPillar.stem, s(it)).chinese },
        ) // 大运「印 枭 劫 比 伤」——运干之十神
        assertEquals("日柱丁丑属甲戌旬——旬空申酉", ySongKe.xunKongNote) // 「（申酉空）」——局中无空亡之支
        assertEquals(emptyList<String>(), ySongKe.kongWangNotes)
        // 「丁火日元生于亥月弱」「丁火日元不从弱，身弱用印比」「（身弱用印比）」——**旺衰、格局皆合**：身弱·身弱格（扶抑）
        assertEquals("身弱", ySongKe.wangShuai)
        assertEquals("身弱格（扶抑）", ySongKe.geJu)
        assertTrue(
            ySongKe.geJuNotes[0],
            ySongKe.geJuNotes[0].contains(
                "本局：日元弱而犹有力之生扶——时支寅（生扶、无伤）；无力之生扶：年支卯（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））；" +
                    "弱而扶得起——身弱格（扶抑格）",
            ),
        )
        // 「年支卯木及时支寅木生于亥月旺又逢生」——卯、寅季令处相之地；卯得生二次（亥卯合绊之增力、年干癸之生），寅得生一次（时干壬之生）、皆不受制；
        //   「寅卯木虽然不生日元丁火但是在局中很旺又逢生」——称异：引擎以时支寅（邻日支、无伤）为有力之生扶、年支卯不直接生身；师谓寅卯皆不生日元而以「很旺又逢生」断不从弱——结局同
        assertEquals("亥卯合绊（生地半合·合化木）——年支卯增力、月支亥减力〔第十章·二：相合为双方均受伤，月支亥旺受伤力轻、年支卯弱受伤力重〕", ySongKe.zhiYong.first { it.pair == "年支卯—月支亥" }.text)
        assertEquals(2, ySongKe.zhiLiDu.first { it.label == "年支卯" }.zeng)
        assertEquals(1, ySongKe.zhiLiDu.first { it.label == "时支寅" }.zeng)
        assertEquals(0, ySongKe.zhiLiDu.first { it.label == "时支寅" }.zhi)
        // 「壬水为正官，癸水为偏官，身弱正偏官贴近克身」——月干癸贴日干克身（年干癸不贴）；「壬水正官合身」——日干丁—时干壬丁壬相合互绊（并壬克丁）
        assertEquals(
            listOf("丁癸相冲——相冲双方均减力，旺者减力小，弱者减力大（丁之火力弱，减力大）", "癸克丁·力大（同性相克力大）"),
            ySongKe.ganGuanXi[1].actions,
        )
        assertEquals(
            listOf("丁壬相合·合化木（四九之合）——命局相邻二干不以化论，相合为互绊", "壬克丁·力小（异性相克力小）"),
            ySongKe.ganGuanXi[2].actions,
        )
        // 「壬水坐下寅木旺泄」——「时干壬坐时支寅——壬水生寅木，壬水被坐下寅木化泄」
        assertTrue("${ySongKe.huaNotes}", ySongKe.huaNotes.contains("时干壬坐时支寅——壬水生寅木，壬水被坐下寅木化泄"))
        // **六亲取法之注（配偶）**——夫：正官 月支亥（本气壬）、时干壬；偏夫、情人：偏官（七杀）年干癸、月干癸（皆忌神——身弱格）——「命主必婚姻不顺有情人」之情人即偏官
        assertTrue(
            ySongKe.liuQinNotes[4],
            ySongKe.liuQinNotes[4].contains(
                "女命：夫——正官为夫：月支亥（忌神；地支主内——内部环境；受制1次；季令处旺之地）、时干壬（忌神；天干主外——外部环境；泄于坐下时支寅、与日干丁相合（互绊）、克日干丁；季令处旺之地）；" +
                    "偏夫、情人——偏官（七杀）：年干癸（忌神；天干主外——外部环境；泄于坐下年支卯；季令处旺之地）、月干癸（忌神；天干主外——外部环境；克日干丁；季令处旺之地）；",
            ),
        )
        // 「丁卯大运」——1996–2005；「庚辰年」——2000 在其中；「寅卯辰三会绊」——流年支辰与年支卯、时支寅成三会东方木局（前例〔四节十二例二〕曰「三合绊」——今曰三会，与引擎之名合）；
        //   「庚金又生壬水正官」——流年干庚生时干壬·力大
        val dingMaoKe = ySongKe.yuns.single { it.yunName.startsWith("丁卯") }
        assertEquals("1996-2005", dingMaoKe.yearRange)
        assertEquals("运干丁合命局时干壬（丁壬合化木）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", dingMaoKe.heNote)
        assertTrue(
            "${dingMaoKe.liuNianZhiNotes}",
            dingMaoKe.liuNianZhiNotes.contains("2000庚辰：流年支辰与命局年支卯、时支寅成三会东方木局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论"),
        )
        assertTrue("${dingMaoKe.liuNianGanNotes}", dingMaoKe.liuNianGanNotes.contains("2000庚辰：流年干庚生时干壬·力大（同性相生力大）"))
        // 「寅木被绊不制壬水」「壬水正官无制又逢生大凶，丈夫溺水身亡」——推断与应事，不判
        run {
            val old = YongShenCalculator.analyze(songKe)
            val strength = StrengthEngine.analyze(songKe)
            val teShu = TeShuGeJuCalculator.analyze(songKe)
            val jb = JinBiaoCalculator.analyze(songKe, null, Gender.FEMALE)
            println("[云博第十一章三节·婚姻 二 丈夫为官克夫例 绥凌宋某（同盘重出）] ${songKe.birthDateTime} ${songKe.fullBazi}｜云博：${ySongKe.wangShuai}｜${ySongKe.geJu}｜${ySongKe.xunKongNote}")
            println(
                "[云博第十一章三节·婚姻 二 丈夫为官克夫例 绥凌宋某（同盘重出）·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 三、外遇 绥凌于某 戊午 甲子 壬申 己未——**新盘**（2026-12-29 到；讲义四柱自相矛盾——壬日之未时为丁未（日上起时），己未时属戊日、癸日
        //   （1979-01-05 壬申日未时实为 丁未，翌日癸酉日未时方为 己未）；十神栏「杀 食 日元 官」与师断「壬水日元……坐下申金生身」「时干己土坐下有未土为根」日、时皆指着——
        //   何字有讹待师示；以直接构造四柱锚定，占位生辰取 **1979-01-05 未时**（戊午年子月之壬申日；起运「出生后 0 年 2 个月 23 天」，丁卯运 1999–2008 涵盖师断己卯年 1999、
        //   辛巳年 2001、壬午年 2002——起运之数系于占位之日，存疑）；未标乾坤——大运「乙丑 丙寅 丁卯 戊辰 己巳」顺排，戊（阳年）生男；「午火偏财为妻」——乾造
        //   （坤造逆排癸亥 1988–1997、壬戌 1998–2007，无丁卯运）。**旺衰、格局皆合**——「壬水日元生于子月旺，坐下申金生身，日元旺」「身旺取财、官、伤为用」
        //   「（身旺用财官伤）」：
        //   「壬水日元生于子月旺，坐下申金生身，日元旺，时干己土坐下有未土为根克身有力，身旺取财、官、伤为用。午火偏财为妻，冲子水启了好作用也易有外遇。
        //   丁卯大运，己卯年，丁火正财合身吉，丁火正财启了好作用此年结婚。
        //   丁卯大运，辛巳年，巳午未三会绊不吉，午火财星被制，此年离婚。
        //   丁卯大运，壬午年，午火财星逢生，此年又复婚。卯木绊时支未土官星（未中藏火克日元申金又启了财星作用）不吉，此年又因外遇被官方罚款三千。」
        val yuMou3 = BaziResult(
            Pillar(s("戊"), b("午")), Pillar(s("甲"), b("子")), Pillar(s("壬"), b("申")), Pillar(s("己"), b("未")),
            LocalDateTime.of(1979, 1, 5, 14, 0),
        )
        val dyYuMou3 = DaYunCalculator.compute(yuMou3, Gender.MALE)
        val yYuMou3 = YunBoCalculator.analyze(yuMou3, dyYuMou3, Gender.MALE)
        assertEquals("戊午 甲子 壬申 丁未", BaziCalculator.calculate(LocalDateTime.of(1979, 1, 5, 14, 0)).fullBazi) // 真实历法：壬日之未时为丁未——讲义时柱己未排不出
        assertEquals("出生后 0 年 2 个月 23 天起运", dyYuMou3.qiYunText)
        assertEquals(
            listOf("乙丑运1979-1988", "丙寅运1989-1998", "丁卯运1999-2008", "戊辰运2009-2018", "己巳运2019-2028"),
            yYuMou3.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——戊（阳年）生男；与讲义所列合
        assertEquals(listOf("七杀", "食神", "正官"), listOf("戊", "甲", "己").map { tenGodOfStem(yuMou3.dayPillar.stem, s(it)).chinese }) // 「杀 食 日元 官」
        assertEquals(
            listOf("伤官", "偏财", "正财", "七杀", "正官"),
            listOf("乙", "丙", "丁", "戊", "己").map { tenGodOfStem(yuMou3.dayPillar.stem, s(it)).chinese },
        ) // 大运「伤 才 财 杀 官」——运干之十神
        assertEquals("日柱壬申属甲子旬——旬空戌亥", yYuMou3.xunKongNote) // 「（戌亥空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yYuMou3.kongWangNotes)
        // 「壬水日元生于子月旺，坐下申金生身，日元旺」「身旺取财、官、伤为用」「（身旺用财官伤）」——**旺衰、格局皆合**：身旺·身旺格（扶抑）
        assertEquals("身旺", yYuMou3.wangShuai)
        assertEquals("身旺格（扶抑）", yYuMou3.geJu)
        assertTrue(
            yYuMou3.geJuNotes[0],
            yYuMou3.geJuNotes[0].contains("本局：日元旺而克泄耗犹有力——年干戊、年支午、月干甲、时干己、时支未；生扶2字，未至重重；抑得住——身旺格（扶抑格）"),
        )
        // 「坐下申金生身」——日支申（偏印）生日干壬；然为申子合绊所减力、为时支未所克（净受伤二次）——身旺之由在月令（子水比劫一次受伤应占 50%）
        assertTrue("${yYuMou3.huaNotes}", yYuMou3.huaNotes.contains("日支申生日干壬——申金生壬水，日支申金被日干壬水化泄"))
        assertEquals(2, yYuMou3.zhiLiDu.first { it.label == "日支申" }.zhi)
        // 「时干己土坐下有未土为根克身有力」——时干己—日干壬「己克壬·力小」（时干己坐未——同气为根）
        assertEquals(listOf("己克壬·力小（异性相克力小）"), yYuMou3.ganGuanXi[2].actions)
        // 「午火……冲子水」——年支午—月支子子午相冲（年支午弱，受伤）；「未中藏火克日元申金」——时支未克日支申（未戌土之中藏火，克金）
        assertEquals("子午相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（年支午弱，受伤）", yYuMou3.zhiYong.first { it.pair == "年支午—月支子" }.text)
        assertEquals("时支未土克日支申金·力小（异性相克力小）——未戌土之中藏火，克金", yYuMou3.zhiYong.first { it.pair == "时支未—日支申" }.text)
        // 「午火偏财为妻」——称异：午之本气丁于壬水为正财（师以支之阴阳论：午为阳支、壬为阳干——偏财）
        assertEquals("正财", tenGodOfBranch(yuMou3.dayPillar.stem, yuMou3.yearPillar.branch).chinese)
        assertTrue(
            yYuMou3.liuQinNotes[4],
            yYuMou3.liuQinNotes[4].contains("男命：妻——正财为妻：年支午（用神；地支主内——内部环境；受制1次；季令处死之地）；妾、情人——偏财：局中无；"),
        )
        // 「丁卯大运」——1999–2008；「丁火正财合身」——运干丁合命局日干壬；「卯木绊时支未土官星」——运支卯合命局时支未（卯未合绊）
        val dingMao3 = yYuMou3.yuns.single { it.yunName.startsWith("丁卯") }
        assertEquals("1999-2008", dingMao3.yearRange)
        assertEquals("运干丁合命局日干壬（丁壬合化木）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", dingMao3.heNote)
        assertTrue("${dingMao3.yunZhiNotes}", dingMao3.yunZhiNotes.contains("运支卯合命局时支未（卯未合绊·墓地半合·合化木）——两方均减力"))
        assertTrue("${dingMao3.yunZhiShengKeNotes}", dingMao3.yunZhiShengKeNotes.contains("运支卯生命局年支午·木生火"))
        // 「己卯年……此年结婚」——1999：流年支卯合命局时支未（卯未合绊）、生命局年支午
        assertTrue("${dingMao3.liuNianZhiNotes}", dingMao3.liuNianZhiNotes.contains("1999己卯：流年支卯合命局时支未（卯未合绊·墓地半合·合化木）——两方均减力"))
        // 「辛巳年，巳午未三会绊」——2001：流年支巳与年支午、时支未成三会南方火局
        assertTrue(
            "${dingMao3.liuNianZhiNotes}",
            dingMao3.liuNianZhiNotes.contains("2001辛巳：流年支巳与命局年支午、时支未成三会南方火局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论"),
        )
        // 「壬午年，午火财星逢生」——2002：流年支午泄运支卯（运支卯生流年支午）；流年支午即年支午（来到流年上）、冲月支子、合时支未；流年干壬合运干丁
        assertTrue("${dingMao3.liuNianDuiYunNotes}", dingMao3.liuNianDuiYunNotes.contains("2002壬午：流年支午泄运支卯（运支卯生流年支午）"))
        assertTrue("${dingMao3.liuNianLaiYunNotes}", dingMao3.liuNianLaiYunNotes.contains("2002壬午：命局之干支来到流年上——流年干壬即命局日干壬、支午即命局年支午"))
        assertTrue("${dingMao3.liuNianZhiNotes}", dingMao3.liuNianZhiNotes.contains("2002壬午：流年支午合命局时支未（午未合绊·六合·合化土）——未增力、午减力"))
        // 「冲子水启了好作用也易有外遇」「此年结婚」「此年离婚」「此年又复婚」「不吉，此年又因外遇被官方罚款三千」——吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(yuMou3)
            val strength = StrengthEngine.analyze(yuMou3)
            val teShu = TeShuGeJuCalculator.analyze(yuMou3)
            val jb = JinBiaoCalculator.analyze(yuMou3, null, Gender.MALE)
            println("[云博第十一章三节·婚姻 三 外遇 绥凌于某] ${yuMou3.birthDateTime} ${yuMou3.fullBazi}｜云博：${yYuMou3.wangShuai}｜${yYuMou3.geJu}｜${yYuMou3.xunKongNote}")
            println(
                "[云博第十一章三节·婚姻 三 外遇 绥凌于某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 绥凌石某 己酉 癸酉 乙巳 壬午（讲义未标题序，承「三、外遇」；**新盘**，2026-12-29 到；未标乾坤、未附生辰——「酉金偏官为夫」「此女必有外遇」、
        //   大运「甲戌 乙亥 丙子 丁丑 戊寅」顺排，己（阴年）顺排为女——坤造；己酉年酉月之乙巳日壬午时见于 1969-09-27、2029-09-12，皆午时，据「乙亥大运，壬申流年」
        //   取 1969-09-27 午时——坤造乙亥运 1983–1992 含壬申年 1992。**旺衰合、格局不合**——「乙木日元生于酉月弱」身弱✓；「乙木日元弱用印比」「（身弱用印比）」，
        //   引擎以月干癸（坐酉有根、为年干己所克——受伤）、时干壬（坐午无根——虚浮）为无力之生扶，作从弱格·从官杀、从食伤（从儿）：
        //   「乙木日元生于酉月弱，月令癸水生于酉月旺，一次受伤可生日元乙木。时干壬水旺生乙木，乙木日元弱用印比。
        //   酉金偏官为夫虽为忌神，但生月干癸水，泄年干己土，绊日支巳火启了非凡作用，丈夫能干对自己很好。但酉金偏官在局中生印生身又泄忌神财星启了好作用，
        //   因偏官而得财此女必有外遇，且外遇之人与丈夫常在一起之人，外遇之人亦有能力。
        //   乙亥大运，壬申流年。申金正官合绊日支巳火大吉，此年结婚。」
        val shiMou = chartOf(s("己"), b("酉"), s("癸"), b("酉"), s("乙"), b("巳"), s("壬"), b("午"), fromYear = 1969, toYear = 1969)
        val dyShiMou = DaYunCalculator.compute(shiMou, Gender.FEMALE)
        val yShiMou = YunBoCalculator.analyze(shiMou, dyShiMou, Gender.FEMALE)
        assertEquals("1969-09-27T11:00", shiMou.birthDateTime.toString()) // 午时
        assertEquals("出生后 3 年 9 个月 11 天起运", dyShiMou.qiYunText)
        assertEquals(
            listOf("甲戌运1973-1982", "乙亥运1983-1992", "丙子运1993-2002", "丁丑运2003-2012", "戊寅运2013-2022"),
            yShiMou.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——己（阴年）生女；与讲义所列合
        assertEquals(listOf("偏财", "偏印", "正印"), listOf("己", "癸", "壬").map { tenGodOfStem(shiMou.dayPillar.stem, s(it)).chinese }) // 「才 枭 日元 印」
        assertEquals(
            listOf("劫财", "比肩", "伤官", "食神", "正财"),
            listOf("甲", "乙", "丙", "丁", "戊").map { tenGodOfStem(shiMou.dayPillar.stem, s(it)).chinese },
        ) // 大运「劫 比 伤 食 财」——运干之十神
        assertEquals("日柱乙巳属甲辰旬——旬空寅卯", yShiMou.xunKongNote) // 「（寅卯空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yShiMou.kongWangNotes)
        // 「乙木日元生于酉月弱」——**旺衰合**：身弱
        assertEquals("身弱", yShiMou.wangShuai)
        // 「月令癸水生于酉月旺，一次受伤可生日元乙木」——称异：「月令癸水」当作「月干癸水」；月干癸坐酉有根、季令处相之地，为年干己所克（一次受伤）——
        //   师谓可生日元；「时干壬水旺生乙木」——时干壬季令处相之地、坐午无根——师谓旺生乙木；引擎以二者为无力之生扶——**格局不合**：
        //   试读「贴日干之印比干无根而其五行于月令旺相者有力」：二百零二盘快照格局之变者五——本盘转身弱格（合）、第七章例二 辛丑 癸巳 丙子 丁酉 转身弱格（合），
        //   而三之例2 己巳 辛未 辛卯 戊子、七例2 辛亥 癸巳 己酉 戊辰 由合转不合、二之例 官灾例 丙午 丙申 辛亥 辛卯 连旺衰亦翻——不落；贴日干无根之印比干何以「能生身」
        //   （二之例 时干辛比肩、三节十例5 月干庚时干辛、本盘时干壬正印并月干癸一次受伤），待师示
        assertEquals("从弱格·从官杀、从食伤（从儿）", yShiMou.geJu)
        assertTrue(
            yShiMou.geJuNotes[0],
            yShiMou.geJuNotes[0].contains(
                "本局：日元弱而无有力之生扶——月干癸（受伤（为坐支或邻干所克合冲））、时干壬（虚浮无根（坐下午不比不生））；" +
                    "克泄耗：从官杀（官杀）2字、从财（财）1字、从食伤（食伤）2字——从其旺者：从弱格·从官杀、从食伤（从儿）",
            ),
        )
        assertEquals(listOf("己克癸·力大（同性相克力大）"), yShiMou.ganGuanXi[0].actions) // 月干癸一次受伤
        assertEquals(listOf("癸生乙·力大（同性相生力大）"), yShiMou.ganGuanXi[1].actions)
        assertEquals(listOf("壬生乙·力小（异性相生力小）"), yShiMou.ganGuanXi[2].actions) // 「时干壬水旺生乙木」
        // 「酉金偏官为夫虽为忌神」——酉本气辛于乙木为七杀（偏官）；「生月干癸水，泄年干己土，绊日支巳火」——月支酉生月干癸、年干己生年支酉（泄）、月支酉与日支巳巳酉合绊
        assertEquals("七杀", tenGodOfBranch(shiMou.dayPillar.stem, shiMou.monthPillar.branch).chinese)
        assertTrue("${yShiMou.huaNotes}", yShiMou.huaNotes.containsAll(listOf("年干己坐年支酉——己土生酉金，酉金当令旺，己土被酉金旺化", "月支酉生月干癸——酉金生癸水，月支酉金被月干癸水化泄")))
        assertEquals("巳酉合绊（生地半合·合化金）——两方均减力〔第十章·二：相合为双方均受伤，月支酉旺受伤力轻、日支巳弱受伤力重〕", yShiMou.zhiYong.first { it.pair == "月支酉—日支巳" }.text)
        assertTrue(
            yShiMou.liuQinNotes[4],
            yShiMou.liuQinNotes[4].contains(
                "女命：夫——正官：局中无；无正官，偏官（七杀）亦为夫：年支酉（用神；地支主内——内部环境；得生1次；季令处旺之地）、" +
                    "月支酉（用神；地支主内——内部环境；受制1次；季令处旺之地）；",
            ),
        ) // 引擎从弱格——官杀为用；师身弱格则官为忌（「虽为忌神」）——用忌之别随格局之不合
        // 「乙亥大运」——1983–1992；运干乙即日干乙（来到大运上）、运支亥冲日支巳；「壬申流年」——1992：「流年支申合命局日支巳（巳申合绊）」——申金正官
        val yiHai = yShiMou.yuns.single { it.yunName.startsWith("乙亥") }
        assertEquals("1983-1992", yiHai.yearRange)
        assertEquals("命局之干支来到大运上（第十章三节四）：运干乙即命局日干乙、支亥不在命局——运岁干支与大运流年直接作用时，以命局之干支被作用论", yiHai.laiYunNote)
        assertTrue("${yiHai.yunGanNotes}", yiHai.yunGanNotes.containsAll(listOf("运干乙克年干己·力大（同性相克力大）", "运干乙泄月干癸（月干癸生运干乙）·力大（同性相生力大）")))
        assertTrue("${yiHai.liuNianZhiNotes}", yiHai.liuNianZhiNotes.contains("1992壬申：流年支申合命局日支巳（巳申合绊·六合·合化水）——两方均减力"))
        // 「申金正官」✓（申本气庚）；「丈夫能干对自己很好」「此女必有外遇……外遇之人亦有能力」「大吉，此年结婚」——吉凶与应事，不判
        assertEquals("正官", tenGodOfBranch(shiMou.dayPillar.stem, EarthlyBranch.entries.first { it.chinese == "申" }).chinese)
        run {
            val old = YongShenCalculator.analyze(shiMou)
            val strength = StrengthEngine.analyze(shiMou)
            val teShu = TeShuGeJuCalculator.analyze(shiMou)
            val jb = JinBiaoCalculator.analyze(shiMou, null, Gender.FEMALE)
            println("[云博第十一章三节·婚姻 绥凌石某] ${shiMou.birthDateTime} ${shiMou.fullBazi}｜云博：${yShiMou.wangShuai}｜${yShiMou.geJu}｜${yShiMou.xunKongNote}")
            println(
                "[云博第十一章三节·婚姻 绥凌石某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 续例（未标题序，承「三、外遇」）绥凌丁某 乙卯 甲申 庚子 壬午（**新盘**，2026-12-29 到；未标乾坤、未附生辰——「命主与妻子分居」、
        //   大运「癸未 壬午 辛巳 庚辰 己卯」逆排，乙（阴年）逆排为男——乾造；乙卯年申月之庚子日壬午时见于 1915-09-06、1975-08-22，皆午时；据「壬午大运，丁丑流年」
        //   「辛巳大运，癸未流年……丙戌流年」取 1975-08-22 午时——乾造壬午运 1990–1999 含丙子年 1996、丁丑年 1997，辛巳运 2000–2009 含癸未年 2003、丙戌年 2006；
        //   1915-09-06 之乾造运年亦合（壬午运 1935–1944、辛巳运 1945–1954），以「参加工作在银行上班」「提升为银行行长」取近世——生年请师核）。
        //   **旺衰、格局皆合**——「庚金日元生于申月旺」身旺✓；「庚金日元只能从强」「属从强用伤食」「（从强用伤食）」，引擎从强格·从比、食伤日支子泄身为用——
        //   从强用伤食✓（**新基线二据此盘而落**，【基线·唯此一例所本，待师示】，唯施于从强之判——规则测试见 YunBoCalculatorTest「第十一章三节续例 克泄耗之干坐于…」；
        //   落地前「身旺格（扶抑）」——生扶唯月支申一字、未至重重，年干乙坐卯有根而有力）：
        //   「庚金日元生于申月旺，时支午火官星被二次克伤无力，年支卯木生于申月很弱又被申金克伤，甲乙木自然无力耗身，庚金日元只能从强。壬、子水泄身为用，属从强用伤食。
        //   时支午火官星弱又被制，命主为官命，午火不旺为官不会大。局中正财偏财多现，婚姻不美。庚金克甲木偏财（甲木为忌庚金克之，也就是日元庚金对甲木偏财好，自然有外遇。）
        //   命主有外遇，局中财星受制命为主富命。壬午大运，丁丑流年。丁火合绊壬水，丑土合绊子水，二水被制庚金、申金无伤克制财星有力，此年命主结婚。
        //   壬午大运，丙子流年。子午相冲，午火官星受制，命主当年参加工作在银行上班。辛巳大运，癸未流年。未土合绊午火大吉，午火官星被制此年提升为主任。
        //   申金受伤不制卯木财星，此年命主与妻子分居。辛巳大运，丙戌流年。戌土合绊时支午火官星，此年命主又提升为银行行长。」
        val dingMou = chartOf(s("乙"), b("卯"), s("甲"), b("申"), s("庚"), b("子"), s("壬"), b("午"), fromYear = 1975, toYear = 1975)
        val dyDingMou = DaYunCalculator.compute(dingMou, Gender.MALE)
        val yDingMou = YunBoCalculator.analyze(dingMou, dyDingMou, Gender.MALE)
        assertEquals("1975-08-22T11:00", dingMou.birthDateTime.toString()) // 午时
        assertEquals("出生后 4 年 7 个月 26 天起运", dyDingMou.qiYunText)
        assertEquals(
            listOf("癸未运1980-1989", "壬午运1990-1999", "辛巳运2000-2009", "庚辰运2010-2019", "己卯运2020-2029"),
            yDingMou.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 逆排——乙（阴年）生男；与讲义所列合
        assertEquals(listOf("正财", "偏财", "食神"), listOf("乙", "甲", "壬").map { tenGodOfStem(dingMou.dayPillar.stem, s(it)).chinese }) // 「财 才 日元 食」
        assertEquals(
            listOf("伤官", "食神", "劫财", "比肩", "正印"),
            listOf("癸", "壬", "辛", "庚", "己").map { tenGodOfStem(dingMou.dayPillar.stem, s(it)).chinese },
        ) // 大运「伤 食 劫 比 印」——运干之十神
        assertEquals("日柱庚子属甲午旬——旬空辰巳", yDingMou.xunKongNote) // 「（辰巳空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yDingMou.kongWangNotes)
        // 「庚金日元生于申月旺」——**旺衰合**：月令申帮扶、受制一次（申子合绊），属旺
        assertEquals("身旺", yDingMou.wangShuai)
        // 「时支午火官星被二次克伤无力」——时支午受制二次（子午相冲、时干壬克）✓；「年支卯木生于申月很弱又被申金克伤」——卯季令处死之地、为月支申所克一次✓；
        //   「甲乙木自然无力耗身」——月干甲为坐支申、日干庚所克✓；年干乙坐卯、无克无生——以卯（衰于月令、受伤、不得生）之根无力而无力（新基线①）；
        //   「庚金日元只能从强。壬、子水泄身为用，属从强用伤食」「（从强用伤食）」——**格局合**：从强格·从比，食伤日支子泄身为用——从强用伤食
        //   （新基线②：月支申即庚之禄而财官皆无力——生扶虽只月支申一字亦从强）
        assertEquals("从强格·从比", yDingMou.geJu)
        assertTrue(
            yDingMou.geJuNotes[0],
            yDingMou.geJuNotes[0].endsWith(
                "本局：日元旺，生扶1字（月支申）——月支申为日元之禄刃（比劫），生于禄刃月而财官无力、抑不住（第九章·二「抑不住的称之为从强」），" +
                    "生扶虽未至重重亦从强【基线·待师示】，财官皆无力——年干乙、年支卯、月干甲、时支午；食伤日支子泄身为用——从强用伤食——从强格·从比。"
            ),
        )
        assertEquals(2, yDingMou.zhiLiDu.first { it.label == "时支午" }.zhi) // 「二次克伤」
        assertEquals("月支申金克年支卯木·力小（异性相克力小）", yDingMou.zhiYong.first { it.pair == "月支申—年支卯" }.text) // 「被申金克伤」
        assertEquals(
            listOf("月支申金克月干甲木·力大（同性）——地支作用天干，月干甲减力", "时干壬水克时支午火·力大（同性）——天干作用地支，时支午减力"),
            yDingMou.tongZhuNotes,
        )
        assertEquals("正官", tenGodOfBranch(dingMou.dayPillar.stem, dingMou.hourPillar.branch).chinese) // 「午火官星」——午本气丁于庚为正官
        // 「庚金克甲木偏财（甲木为忌庚金克之……自然有外遇。）」「局中财星受制命为主富命」——「庚克甲·力大（同性相克力大）」✓（并甲庚相冲）；
        //   **六亲取法之注（配偶）**——从强格，财为忌神（师「甲木为忌」✓）：「局中正财偏财多现」——正财 年干乙、年支卯；偏财 月干甲
        assertEquals(
            listOf("甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（庚之金力弱，减力大）", "庚克甲·力大（同性相克力大）"),
            yDingMou.ganGuanXi[1].actions,
        )
        assertTrue(
            yDingMou.liuQinNotes[4],
            yDingMou.liuQinNotes[4].contains(
                "男命：妻——正财为妻：年干乙（忌神；天干主外——外部环境；无克、无生；季令处死之地）、" +
                    "年支卯（忌神；地支主内——内部环境；受制1次；季令处死之地）；妾、情人——偏财：月干甲（忌神；天干主外——外部环境；为坐下月支申所克、为日干庚所克；季令处死之地）；"
            ),
        )
        // 「壬午大运，丁丑流年。丁火合绊壬水，丑土合绊子水」——1997：「流年干丁合命局时干壬（丁壬合化木）」（并合运干壬）、「流年支丑合命局日支子（子丑合绊）」✓；
        //   「二水被制庚金、申金无伤」——流年支丑生命局月支申；引擎并记「流年干丁克日干庚·力小」，师谓庚金无伤——推断，不判
        val renWu = yDingMou.yuns.single { it.yunName.startsWith("壬午") }
        assertEquals("1990-1999", renWu.yearRange)
        assertEquals(
            "命局之干支来到大运上（第十章三节四）：运干壬即命局时干壬、支午即命局时支午——运岁干支与大运流年直接作用时，以命局之干支被作用论；干支同时离开此运必不吉（师断，引擎不判吉凶）",
            renWu.laiYunNote,
        )
        assertTrue("${renWu.liuNianNotes}", renWu.liuNianNotes.contains("1997丁丑：流年干丁合命局时干壬（丁壬合化木）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        assertTrue("${renWu.liuNianZhiNotes}", renWu.liuNianZhiNotes.contains("1997丁丑：流年支丑合命局日支子（子丑合绊·六合·合化土）——两方均减力"))
        assertTrue("${renWu.liuNianZhiShengKeNotes}", renWu.liuNianZhiShengKeNotes.contains("1997丁丑：流年支丑生命局月支申·土生金"))
        // 「壬午大运，丙子流年。子午相冲，午火官星受制」——1996：「流年支子冲命局时支午（子午相冲）」✓（流年支子即命局日支子——来到流年上，单向作用于时支午）
        assertTrue(
            "${renWu.liuNianZhiNotes}",
            renWu.liuNianZhiNotes.contains("1996丙子：流年支子冲命局时支午（子午相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        assertTrue(
            "${renWu.liuNianZhuanHuanNotes}",
            renWu.liuNianZhuanHuanNotes.contains("1996丙子：流年支子即命局日支子：命局中日支子与时支午子午相冲（相互）——流年支子来到流年上，命局不回头作用流年（第十章·二·三）：流年支子单向作用于时支午——由相互作用变单向作用，力量加强（力量的转换规律——第十章四节·五例3）"),
        )
        // 「辛巳大运，癸未流年。未土合绊午火大吉」「申金受伤不制卯木财星」——2003：「流年支未合命局时支午（午未合绊）」、「流年支未克命局月支申」✓；
        //   「丙戌流年。戌土合绊时支午火官星」——2006：「流年支戌合命局时支午（午戌合绊）」✓
        val xinSi = yDingMou.yuns.single { it.yunName.startsWith("辛巳") }
        assertEquals("2000-2009", xinSi.yearRange)
        assertEquals("运支巳虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", xinSi.yunKongNote)
        assertEquals("运支巳合命局月支申（巳申合绊·六合·合化水）——两方均减力", xinSi.yunZhiNotes.single())
        assertTrue(
            "${xinSi.liuNianZhiNotes}",
            xinSi.liuNianZhiNotes.containsAll(
                listOf(
                    "2003癸未：流年支未合命局时支午（午未合绊·六合·合化土）——未增力、午减力",
                    "2006丙戌：流年支戌合命局时支午（午戌合绊·墓地半合·合化火）——戌增力、午减力",
                ),
            ),
        )
        assertTrue("${xinSi.liuNianZhiShengKeNotes}", xinSi.liuNianZhiShengKeNotes.contains("2003癸未：流年支未克命局月支申——未戌土之中藏火，克金"))
        // 「命主为官命，午火不旺为官不会大」「婚姻不美」「自然有外遇」「命为主富命」「此年命主结婚」「参加工作在银行上班」「提升为主任」「与妻子分居」
        //   「又提升为银行行长」「大吉」——吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(dingMou)
            val strength = StrengthEngine.analyze(dingMou)
            val teShu = TeShuGeJuCalculator.analyze(dingMou)
            val jb = JinBiaoCalculator.analyze(dingMou, null, Gender.MALE)
            println("[云博第十一章三节·婚姻 续例 绥凌丁某] ${dingMou.birthDateTime} ${dingMou.fullBazi}｜云博：${yDingMou.wangShuai}｜${yDingMou.geJu}｜${yDingMou.xunKongNote}")
            println(
                "[云博第十一章三节·婚姻 续例 绥凌丁某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 四、结婚应期例 1）泥尔河刘某 甲子 乙亥 乙丑 丙子（**新盘**，2026-12-29 到；讲义题「四、结婚应期例」「1）、泥尔河刘某」——「四」之目自此开讲；
        //   未标乾坤、未附生辰——「以丑土偏财为妻」「妻子能干」「此年结婚」、大运「丙子 丁丑 戊寅 己卯 庚辰」顺排，甲（阳年）生男——乾造；
        //   甲子年亥月之乙丑日丙子时近世（1900～2043）唯 1984-11-27 零时（乙日之丙子时——零时至一时），下一次见 2044-11-12；乾造丁丑运 1998–2007 含壬午年 2002。
        //   **旺衰合、格局不合**——「乙木生于子年旺」身旺✓；「乙木日元旺却不从旺，属身旺用财、伤」「（身旺用财官伤）」，引擎作从强格·从印：
        //   「月令亥水空亡，乙木生于子年旺，坐下丑土、时干丙火均一次受伤可用，乙木日元旺却不从旺，属身旺用财、伤。局中无正财，以丑土偏财为妻，
        //   丑土合绊子水作用非凡，妻子能干。丁丑大运，壬午流年。丁火泄日元乙木，午火生丑土冲子水大吉。乙木、子水皆被制，丑土财星无伤此年结婚。」
        val liuMou = chartOf(s("甲"), b("子"), s("乙"), b("亥"), s("乙"), b("丑"), s("丙"), b("子"), fromYear = 1984, toYear = 1984)
        val dyLiuMou = DaYunCalculator.compute(liuMou, Gender.MALE)
        val yLiuMou = YunBoCalculator.analyze(liuMou, dyLiuMou, Gender.MALE)
        assertEquals("1984-11-27T00:00", liuMou.birthDateTime.toString()) // 子时
        assertEquals("出生后 3 年 5 个月 2 天起运", dyLiuMou.qiYunText)
        assertEquals(
            listOf("丙子运1988-1997", "丁丑运1998-2007", "戊寅运2008-2017", "己卯运2018-2027", "庚辰运2028-2037"),
            yLiuMou.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——甲（阳年）生男；与讲义所列合
        assertEquals(listOf("劫财", "比肩", "伤官"), listOf("甲", "乙", "丙").map { tenGodOfStem(liuMou.dayPillar.stem, s(it)).chinese }) // 「劫 比 日元 伤」
        assertEquals(
            listOf("伤官", "食神", "正财", "偏财", "正官"),
            listOf("丙", "丁", "戊", "己", "庚").map { tenGodOfStem(liuMou.dayPillar.stem, s(it)).chinese },
        ) // 大运「伤 食 财 才 官」——运干之十神
        assertEquals("日柱乙丑属甲子旬——旬空戌亥（局中月支亥空亡）——月令亥空亡，以年支子为令", yLiuMou.xunKongNote) // 「（戌亥空）」「月令亥水空亡」
        // 「乙木生于子年旺」——**旺衰合**：月令亥空亡以年支子为令、不受制——日干以旺论
        assertEquals("身旺", yLiuMou.wangShuai)
        // 「坐下丑土、时干丙火均一次受伤可用」——称异：引擎计日支丑受制二次（子丑合绊、日干乙克日支丑〔同柱干克支〕——第七章五例二 上集康某
        //   「日支寅木财星生于辰月弱又被庚金盖头克无力」，师以日干之克为伤），师谓一次受伤；时干丙——「时支子水克时干丙火·力大（同性）」一次受伤✓（师不言其无根）
        assertEquals(
            listOf("子丑合绊（六合·合化土）——两方均减力 → 减力", "日干乙木克日支丑土（同柱干克支） → 受克（减力）"),
            yLiuMou.zhiLiDu.first { it.label == "日支丑" }.events,
        )
        assertEquals("子丑合绊（六合·合化土）——两方均减力〔第十章·二：相合为双方均受伤，时支子旺受伤力轻、日支丑弱受伤力重〕", yLiuMou.zhiYong.first { it.pair == "日支丑—时支子" }.text)
        assertEquals("时支子水克时干丙火·力大（同性）——地支作用天干，时干丙减力", yLiuMou.tongZhuNotes[1])
        // 「乙木日元旺却不从旺，属身旺用财、伤」「（身旺用财官伤）」——**格局不合**：师身旺格，引擎「本局：日元旺，生扶4字（年干甲、年支子、月干乙、时支子），
        //   财官皆无力——日支丑——从强格·从印」；**改基线之全量实验（皆不落）**：（一）日干克坐支不计其支受制——翻三盘：本盘仍从强（丑犹有合绊一伤），
        //   第七章五例二 上集康某 己巳 戊辰 庚寅 丁丑、第七章·八例 坤 壬寅 甲辰 乙未 丁亥 由合转不合（师明言「被庚金盖头克」「日支未土已经担不起命局用神之力」），
        //   唯第十章四节四之4 河北李某 癸丑 甲子 乙未 丙子 由不合转合；（二）克泄耗之支与生扶之支六合合绊者（财星绊印）不以无力论——翻九盘，其七为合例
        //   （第十章三节·六亲作用论例5 长山彤某 壬子 丙午 癸巳 庚申 等——同式〔月令空亡、生于子年、日支财合绊时支印〕而师断「均弱又被制无力耗身，癸水日元从强」）；
        //   （三）令帮扶而受制二次及以上者不从强——翻二盘（河北李某转合，第十章二节·八例1 名模林某 甲寅 乙亥 甲戌 丁卯 由合转不合——师曰「甲木日元生于亥月旺相无疑」）；
        //   「一次受伤可用」之界（丁某「年支卯木生于申月很弱又被申金克伤」、高某「年支卯木生于申月弱无力耗身」、康某之日支寅皆以弱而被克为无力），待师示
        assertEquals("从强格·从印", yLiuMou.geJu)
        assertTrue(
            yLiuMou.geJuNotes[0],
            // 判语缀注（fix 1a9f2f3）——日支丑为日干乙所克：此伤计入净受伤；师两度曰此盘「坐下丑土……一次受伤可用」「身旺用财官伤」——日干克坐支之伤计否，讲义不一
            yLiuMou.geJuNotes[0].endsWith("本局：日元旺，生扶4字（年干甲、年支子、月干乙、时支子），财官皆无力——日支丑——从强格·从印。（日支丑为日干乙所克——此伤计入净受伤；师于绥凌庄某「坐下申金一次受伤为用，身旺用财官伤」，于名模林某「日支戌土生于亥月弱又被甲木盖头克」——日干克坐支之伤计否，讲义不一，待师示）"),
        )
        // 「局中无正财，以丑土偏财为妻」——明文「无正财以偏财为妻」之首个实例（男命）：丑本气己于乙木为偏财✓；
        //   **六亲取法之注（配偶）**——「男命：妻——正财：局中无；无正财，偏财亦为妻：日支丑（忌神；……受制2次；季令处囚之地）」——引擎从强格故财为忌神，
        //   师身旺格则为用神——用忌之别随格局之不合；母星之注记「正印、偏印并见：二母之相」（月支亥正印——空亡，年支子、时支子偏印）而讲义未言二母——待师示
        assertEquals("偏财", tenGodOfBranch(liuMou.dayPillar.stem, liuMou.dayPillar.branch).chinese)
        assertTrue(
            yLiuMou.liuQinNotes[4],
            yLiuMou.liuQinNotes[4].contains("男命：妻——正财：局中无；无正财，偏财亦为妻：日支丑（忌神；地支主内——内部环境；受制2次；季令处囚之地）；"),
        )
        assertTrue(yLiuMou.liuQinNotes[2], yLiuMou.liuQinNotes[2].contains("——正印、偏印并见：二母之相"))
        // 「丑土合绊子水作用非凡，妻子能干」——「子丑合绊」✓；引擎谓「时支子旺受伤力轻、日支丑弱受伤力重」，师谓丑土一次受伤可用、作用非凡——孰伤重，称异；
        //   「妻子能干」不判
        // 「丁丑大运，壬午流年。丁火泄日元乙木」——丁丑运 1998–2007：运支丑即命局日支丑（来到大运上）、合命局年支子、时支子；
        //   「运干丁泄日干乙（日干乙生运干丁）·力大」✓；2002：「流年干壬冲命局时干丙」、合运干丁——师未言
        val dingChou = yLiuMou.yuns.single { it.yunName.startsWith("丁丑") }
        assertEquals("1998-2007", dingChou.yearRange)
        assertEquals(
            "命局之干支来到大运上（第十章三节四）：运干丁不在命局、支丑即命局日支丑——运岁干支与大运流年直接作用时，以命局之干支被作用论",
            dingChou.laiYunNote,
        )
        assertTrue("${dingChou.yunGanNotes}", dingChou.yunGanNotes.contains("运干丁泄日干乙（日干乙生运干丁）·力大（同性相生力大）"))
        assertTrue("${dingChou.liuNianNotes}", dingChou.liuNianNotes.contains("2002壬午：流年干壬冲命局时干丙：丙壬相冲——相冲双方均减力，旺者减力小，弱者减力大（丙之火力弱，减力大）"))
        assertTrue("${dingChou.liuNianDuiYunNotes}", dingChou.liuNianDuiYunNotes.contains("2002壬午：流年干壬合运干丁（丁壬合化木）——运与年之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        // 「午火生丑土冲子水大吉」——2002：「流年支午冲命局年支子」「流年支午冲命局时支子」✓；「午火生丑土」——引擎自辰丑泄火一面列之：
        //   「流年支午泄于命局日支丑——辰丑土之中藏水，不克水、泄火（晦火）」
        assertTrue(
            "${dingChou.liuNianZhiNotes}",
            dingChou.liuNianZhiNotes.containsAll(
                listOf(
                    "2002壬午：流年支午冲命局年支子（子午相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
                    "2002壬午：流年支午冲命局时支子（子午相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
                ),
            ),
        )
        assertTrue("${dingChou.liuNianZhiShengKeNotes}", dingChou.liuNianZhiShengKeNotes.contains("2002壬午：流年支午泄于命局日支丑——辰丑土之中藏水，不克水、泄火（晦火）"))
        // 「乙木、子水皆被制，丑土财星无伤」——乙木被泄（运干丁）、子水被冲（流年支午）✓；「大吉」「此年结婚」——吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(liuMou)
            val strength = StrengthEngine.analyze(liuMou)
            val teShu = TeShuGeJuCalculator.analyze(liuMou)
            val jb = JinBiaoCalculator.analyze(liuMou, null, Gender.MALE)
            println("[云博第十一章三节四·结婚应期例 泥尔河刘某] ${liuMou.birthDateTime} ${liuMou.fullBazi}｜云博：${yLiuMou.wangShuai}｜${yLiuMou.geJu}｜${yLiuMou.xunKongNote}")
            println(
                "[云博第十一章三节四·结婚应期例 泥尔河刘某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 四、结婚应期例 2）乾造 戊午 庚申 丁巳 甲辰——**同盘重出**（第六章·5 例十七 上集张某、第七章七例六 张某、第十一章一节二之例2 绥凌张某——第四次，
        //   2026-12-29 到；讲义明题「乾造」——与锚合；1978-08-23 辰时同前锚；大运「辛酉 壬戌 癸亥 甲子 乙丑」与讲义所列合，壬戌运 1993–2002 含壬午年 2002；核对之盘数不另计——
        //   **然讲义前后两断相反，从今文计：旺衰、格局皆改计不合**）：前三见皆曰「丁火坐巳为根又有甲木生为身旺格」（标「（从弱格）」与文不合，从其文——此前相合）；
        //   今曰「（从弱格）」「丁火日元生于申月弱……丁火日元从弱」——
        //   「丁火日元生于申月弱，年支午火被年干戊土化泄无力，日支巳火二次受伤已无力帮身，时干甲木生于申月弱又无根，丁火日元从弱，辰土晦巳火作用非凡。
        //   申金正财为妻，临月令旺妻长相漂亮。结婚必在申金财星不受伤之年，日支巳火被辰土重克几平无克申之力，年支午虽被年干戊土泄，但戊土生于申月弱又被庚金旺泄，
        //   戊土泄午火力微，制住午火时财星无伤才能结婚。壬戌大运，壬午年。二壬水合绊丁火，戌土合绊年支午火大吉，申金正财无伤，此年结婚。」
        val jieHun2 = chartOf(s("戊"), b("午"), s("庚"), b("申"), s("丁"), b("巳"), s("甲"), b("辰"), fromYear = 1978, toYear = 1979)
        val dyJieHun2 = DaYunCalculator.compute(jieHun2, Gender.MALE)
        val yJieHun2 = YunBoCalculator.analyze(jieHun2, dyJieHun2, Gender.MALE)
        assertEquals("1978-08-23T07:00", jieHun2.birthDateTime.toString()) // 辰时
        assertEquals("日柱丁巳属甲寅旬——旬空子丑", yJieHun2.xunKongNote) // 「（子丑空）」——局中无空亡之支
        // 「丁火日元生于申月弱」——**旺衰不合（从今文计）**：引擎依前三见之文以身旺论——日支巳火为日主坐下之根，二次受伤而制神皆受伤、力未尽失（第七章·七例3），又得时干甲生身
        assertEquals("身旺", yJieHun2.wangShuai)
        assertTrue(yJieHun2.wangShuaiNote, yJieHun2.wangShuaiNote.endsWith("以身旺论（例十七「丁火坐巳为根又有甲木生为身旺格」）：日主旺"))
        // 「年支午火被年干戊土化泄无力」——「年支午生年干戊——午火生戊土，年支午火被年干戊土化泄」✓
        assertTrue("${yJieHun2.huaNotes}", yJieHun2.huaNotes.contains("年支午生年干戊——午火生戊土，年支午火被年干戊土化泄"))
        // 「日支巳火二次受伤已无力帮身」「辰土晦巳火作用非凡」「日支巳火被辰土重克」——日支巳受制二次（巳申合绊、时支辰泄巳〔晦火〕）✓；「已无力帮身」——称异：
        //   引擎「日支虽二次受伤仍有生身之力（第七章·七例3）」（制神月支申为年支午所克、时支辰为时干甲所克——受伤则不任制）
        assertEquals(
            listOf("巳申合绊（六合·合化水）——两方均减力 → 减力", "时支辰泄日支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力 → 减力（被泄晦）"),
            yJieHun2.zhiLiDu.first { it.label == "日支巳" }.events,
        )
        assertEquals("时支辰泄日支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", yJieHun2.zhiYong.first { it.pair == "日支巳—时支辰" }.text)
        assertTrue(yJieHun2.riZhiNote, yJieHun2.riZhiNote.contains("然制神月支申、时支辰皆受伤——受伤则不任制，日支虽二次受伤仍有生身之力（第七章·七例3）"))
        // 「时干甲木生于申月弱又无根」——称异：引擎以甲坐辰藏干乙为根（贴日干、坐下有根、无伤——有力；第八章例一 癸巳 甲子 丁酉 甲辰「甲木生身为用神」同式）
        // 「丁火日元从弱」「（从弱格）」——**格局不合（从今文计）**：引擎身旺格（扶抑）
        assertEquals("身旺格（扶抑）", yJieHun2.geJu)
        assertTrue(
            yJieHun2.geJuNotes[0],
            yJieHun2.geJuNotes[0].endsWith("本局：日元旺而克泄耗犹有力——年干戊、月干庚、月支申、时支辰；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。"),
        )
        // 「戊土生于申月弱又被庚金旺泄，戊土泄午火力微」——「年干戊生月干庚——戊土生庚金，年干戊土被月干庚金化泄」✓、「戊生庚·力大（同性相生力大）」
        assertTrue("${yJieHun2.ganHuaNotes}", yJieHun2.ganHuaNotes.contains("年干戊生月干庚——戊土生庚金，年干戊土被月干庚金化泄"))
        assertEquals(listOf("戊生庚·力大（同性相生力大）"), yJieHun2.ganGuanXi[0].actions)
        // 「申金正财为妻，临月令旺」——月支申本气庚于丁火为正财✓、季令处旺之地；**六亲取法之注（配偶）**——「男命：妻——正财为妻：月干庚（用神；……）、月支申（用神；……受制2次；
        //   季令处旺之地）；妾、情人——偏财：局中无」（引擎身旺格、师今文从弱格——财皆为用神，此注不随格局之不合而异）；「妻长相漂亮」「结婚必在申金财星不受伤之年」
        //   「制住午火时财星无伤才能结婚」——取象与应期，不判
        assertEquals("正财", tenGodOfBranch(jieHun2.dayPillar.stem, jieHun2.monthPillar.branch).chinese)
        assertTrue(
            yJieHun2.liuQinNotes[4],
            yJieHun2.liuQinNotes[4].contains(
                "男命：妻——正财为妻：月干庚（用神；天干主外——外部环境；得年干戊之生、为日干丁所克；季令处旺之地）、" +
                    "月支申（用神；地支主内——内部环境；受制2次；季令处旺之地）；妾、情人——偏财：局中无；"
            ),
        )
        // 「壬戌大运，壬午年。二壬水合绊丁火」——壬戌运 1993–2002：「运干壬合命局日干丁（丁壬合化木）」、2002「流年干壬合命局日干丁（丁壬合化木）」✓；
        //   「戌土合绊年支午火」——「运支戌合命局年支午（午戌合绊·墓地半合·合化火）——戌增力、午减力」✓（2002 流年支午即命局年支午、合运支戌）；
        //   「申金正财无伤」——引擎并列「流年支午克命局月支申·火克金」、运「运支戌克命局月支申——未戌土之中藏火，克金」，师谓无伤（午为戌所合绊）——推断，不判；
        //   「大吉」「此年结婚」——吉凶与应事，不判
        val renXu = yJieHun2.yuns.single { it.yunName.startsWith("壬戌") }
        assertEquals("1993-2002", renXu.yearRange)
        assertEquals("运干壬合命局日干丁（丁壬合化木）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", renXu.heNote)
        assertTrue("${renXu.yunZhiNotes}", renXu.yunZhiNotes.contains("运支戌合命局年支午（午戌合绊·墓地半合·合化火）——戌增力、午减力"))
        assertTrue("${renXu.yunZhiShengKeNotes}", renXu.yunZhiShengKeNotes.contains("运支戌克命局月支申——未戌土之中藏火，克金"))
        assertTrue("${renXu.liuNianNotes}", renXu.liuNianNotes.contains("2002壬午：流年干壬合命局日干丁（丁壬合化木）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        assertTrue("${renXu.liuNianDuiYunNotes}", renXu.liuNianDuiYunNotes.contains("2002壬午：流年支午合运支戌（午戌合绊·墓地半合·合化火）——戌增力、午减力"))
        assertTrue("${renXu.liuNianLaiYunNotes}", renXu.liuNianLaiYunNotes.contains("2002壬午：命局之干支来到流年上——流年干壬不在命局、支午即命局年支午"))
        assertTrue("${renXu.liuNianZhiShengKeNotes}", renXu.liuNianZhiShengKeNotes.contains("2002壬午：流年支午克命局月支申·火克金"))
        run {
            val old = YongShenCalculator.analyze(jieHun2)
            val strength = StrengthEngine.analyze(jieHun2)
            val teShu = TeShuGeJuCalculator.analyze(jieHun2)
            val jb = JinBiaoCalculator.analyze(jieHun2, null, Gender.MALE)
            println("[云博第十一章三节四·结婚应期例 乾造 戊午 庚申 丁巳 甲辰] ${jieHun2.birthDateTime} ${jieHun2.fullBazi}｜云博：${yJieHun2.wangShuai}｜${yJieHun2.geJu}｜${yJieHun2.xunKongNote}")
            println(
                "[云博第十一章三节四·结婚应期例 乾造 戊午 庚申 丁巳 甲辰·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 四、结婚应期例 3）某女教师 戊申 壬戌 戊午 乙卯（**新盘**，2026-12-29 到；讲义题「3）、某女教师」；未附生辰——「丈夫」、大运「辛酉 庚申 己未 戊午 丁巳」
        //   逆排，戊（阳年）逆排为女——坤造；戊申年戌月之戊午日乙卯时见于 1908-10-30、1968-10-15，皆卯时，两生年之坤造运年皆合「庚申大运，庚午年」（1908 生者庚申运 1925–1934
        //   含庚午年 1930；1968 生者庚申运 1981–1990 含庚午年 1990）——取近世 1968-10-15 卯时，生年请师核。**旺衰、格局皆合**：
        //   「戊土日元生于戌月弱，时干乙木克身，戊土日元弱。坐下午火逢时支卯木生可生日元，身弱用印比。时支卯木及时干乙木正官为丈夫，丈夫在家又在外工作之人。
        //   卯木官星生日支午火大吉，乙木克制日元戊土不吉，结婚必是制住乙木之时。庚申大运，庚午年，二庚金合绊乙木，午火用神又到，此年结婚。」
        val nvJiaoShi = chartOf(s("戊"), b("申"), s("壬"), b("戌"), s("戊"), b("午"), s("乙"), b("卯"), fromYear = 1968, toYear = 1968)
        val dyNvJiaoShi = DaYunCalculator.compute(nvJiaoShi, Gender.FEMALE)
        val yNvJiaoShi = YunBoCalculator.analyze(nvJiaoShi, dyNvJiaoShi, Gender.FEMALE)
        assertEquals("1968-10-15T05:00", nvJiaoShi.birthDateTime.toString()) // 卯时
        assertEquals("出生后 2 年 2 个月 17 天起运", dyNvJiaoShi.qiYunText)
        assertEquals(
            listOf("辛酉运1971-1980", "庚申运1981-1990", "己未运1991-2000", "戊午运2001-2010", "丁巳运2011-2020"),
            yNvJiaoShi.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 逆排——戊（阳年）生女；与讲义所列合
        assertEquals(listOf("比肩", "偏财", "正官"), listOf("戊", "壬", "乙").map { tenGodOfStem(nvJiaoShi.dayPillar.stem, s(it)).chinese }) // 「比 才 日元 官」
        assertEquals(
            listOf("伤官", "食神", "劫财", "比肩", "正印"),
            listOf("辛", "庚", "己", "戊", "丁").map { tenGodOfStem(nvJiaoShi.dayPillar.stem, s(it)).chinese },
        ) // 大运「伤 食 劫 比 印」——运干之十神
        assertEquals("日柱戊午属甲寅旬——旬空子丑", yNvJiaoShi.xunKongNote) // 「（子丑空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yNvJiaoShi.kongWangNotes)
        // 「戊土日元生于戌月弱」——**旺衰合**：阳干生于墓月皆以弱论
        assertEquals("身弱", yNvJiaoShi.wangShuai)
        assertEquals("阳干生于墓月皆以弱论——戊土生戌月（土之墓），月令为墓说明此干的状态为弱：日主弱", yNvJiaoShi.wangShuaiNote)
        // 「时干乙木克身」——「乙克戊·力小（异性相克力小）」✓
        assertEquals(listOf("乙克戊·力小（异性相克力小）"), yNvJiaoShi.ganGuanXi[2].actions)
        // 「坐下午火逢时支卯木生可生日元」——「时支卯木生日支午火·力小（异性相生力小）」「日支午生日干戊——午火生戊土」；日支午受制一次（午戌合绊）、得生一次——
        //   净受伤为零而有力✓；「身弱用印比」「（身弱用印比）」——**格局合**：身弱格（扶抑）——月支戌（生扶、无伤）、日支午（生扶、无伤）
        assertEquals("时支卯木生日支午火·力小（异性相生力小）", yNvJiaoShi.zhiYong.first { it.pair == "日支午—时支卯" }.text)
        assertEquals(
            listOf(
                "午戌合绊（墓地半合·合化火）——月支戌增力、日支午减力 → 减力",
                "时支卯木生日支午火·力小（异性相生力小） → 得生",
                "日支午火生日干戊土（同柱支生干） → 泄（减力）",
            ),
            yNvJiaoShi.zhiLiDu.first { it.label == "日支午" }.events,
        )
        assertTrue("${yNvJiaoShi.huaNotes}", yNvJiaoShi.huaNotes.contains("日支午生日干戊——午火生戊土，日支午火被日干戊土化泄"))
        assertEquals("身弱格（扶抑）", yNvJiaoShi.geJu)
        assertTrue(
            yNvJiaoShi.geJuNotes[0],
            yNvJiaoShi.geJuNotes[0].endsWith(
                "本局：日元弱而犹有力之生扶——月支戌（生扶、无伤）、日支午（生扶、无伤）；无力之生扶：年干戊（不贴日干，不直接生身）；" +
                    "弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"
            ),
        )
        // 「时支卯木及时干乙木正官为丈夫」——乙于戊为正官✓、卯本气乙亦正官✓；**六亲取法之注（配偶）**——「女命：夫——正官为夫：时干乙（忌神；天干主外——外部环境；克日干戊；
        //   季令处囚之地）、时支卯（忌神；地支主内——内部环境；不受制、不得生；季令处囚之地）；偏夫、情人——偏官（七杀）：局中无」；
        //   「丈夫在家又在外工作之人」——夫星在时干（主外）又在时支（主内）之取象（干支学说「天干主外，地支主内」——第十一章一节一例2「己土偏财代表外部环境……丑未土代表内部环境」同法），不判
        assertEquals("正官", tenGodOfBranch(nvJiaoShi.dayPillar.stem, nvJiaoShi.hourPillar.branch).chinese)
        assertTrue(
            yNvJiaoShi.liuQinNotes[4],
            yNvJiaoShi.liuQinNotes[4].contains(
                "女命：夫——正官为夫：时干乙（忌神；天干主外——外部环境；克日干戊；季令处囚之地）、时支卯（忌神；地支主内——内部环境；不受制、不得生；季令处囚之地）；" +
                    "偏夫、情人——偏官（七杀）：局中无；"
            ),
        )
        // 「卯木官星生日支午火大吉」「乙木克制日元戊土不吉」「结婚必是制住乙木之时」——吉凶与应期，不判
        // 「庚申大运，庚午年，二庚金合绊乙木」——庚申运 1981–1990：「运干庚合命局时干乙（乙庚合化金）」、1990「流年干庚合命局时干乙（乙庚合化金）」✓；
        //   「午火用神又到」——「命局之干支来到流年上——流年干庚不在命局、支午即命局日支午」「流年支午帮命局日支午（同属火）」✓；「此年结婚」——应事，不判
        val gengShen = yNvJiaoShi.yuns.single { it.yunName.startsWith("庚申") }
        assertEquals("1981-1990", gengShen.yearRange)
        assertEquals("运干庚合命局时干乙（乙庚合化金）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", gengShen.heNote)
        assertTrue("${gengShen.yunGanNotes}", gengShen.yunGanNotes.contains("运干庚克时干乙·力小（异性相克力小）"))
        assertTrue(
            "${gengShen.liuNianNotes}",
            gengShen.liuNianNotes.contains("1990庚午：流年干庚合命局时干乙（乙庚合化金）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        assertTrue("${gengShen.liuNianLaiYunNotes}", gengShen.liuNianLaiYunNotes.contains("1990庚午：命局之干支来到流年上——流年干庚不在命局、支午即命局日支午"))
        assertTrue("${gengShen.liuNianZhiShengKeNotes}", gengShen.liuNianZhiShengKeNotes.contains("1990庚午：流年支午帮命局日支午（同属火）"))
        run {
            val old = YongShenCalculator.analyze(nvJiaoShi)
            val strength = StrengthEngine.analyze(nvJiaoShi)
            val teShu = TeShuGeJuCalculator.analyze(nvJiaoShi)
            val jb = JinBiaoCalculator.analyze(nvJiaoShi, null, Gender.FEMALE)
            println("[云博第十一章三节四·结婚应期例 某女教师] ${nvJiaoShi.birthDateTime} ${nvJiaoShi.fullBazi}｜云博：${yNvJiaoShi.wangShuai}｜${yNvJiaoShi.geJu}｜${yNvJiaoShi.xunKongNote}")
            println(
                "[云博第十一章三节四·结婚应期例 某女教师·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
    }

    /** 第三节「五、离婚」起——续三体量已大，另立于此。 */
    @Test
    fun `云博案例锚点续四 第十一章三节婚姻诸例（五 离婚起）`() {
        fun s(c: String) = HeavenlyStem.entries.first { it.chinese == c }
        fun b(c: String) = EarthlyBranch.entries.first { it.chinese == c }
        // 第十一章三节·婚姻 五、离婚 乙巳 庚辰 庚寅 甲申（**新盘**，2026-12-29 到；讲义题「五、离婚」——「五」之目自此开讲；未附生辰——「巳火官星为丈夫」、
        //   大运「辛巳 壬午 癸未 甲申 乙酉」顺排，乙（阴年）顺排为女——坤造；乙巳年辰月之庚寅日甲申时见于 1905-04-21、1965-04-06，皆申时，两生年之坤造运年皆合
        //   （1905 生者辛巳运 1910–1919 含癸亥年 1923、壬午运 1920–1929 含戊辰年 1928；1965 生者辛巳运 1975–1984 含 1983、壬午运 1985–1994 含 1988）——
        //   取近世 1965-04-06 申时，生年请师核。**旺衰、格局皆合**（格局之合赖**新基线**，据此盘而落——与邻干相合（互绊）之干，其生坐支之得生不计，唯施于从强之判）：
        //   「庚金日元生于辰月旺，月支寅木生于辰月弱又被时支申金旺冲，寅木无力，时干甲木自然无力，年干乙木被月干庚金合绊无力，年支巳火生于辰月弱又被辰土晦伤，庚金日元从强格。
        //   巳火官星为丈夫，在局中逢乙木生不吉，从强格官星逢生，婚姻不顺。辛巳大运，癸亥流年。亥水冲巳火官星，巳火官星被制大吉，此年结婚。
        //   壬午大运，戊辰年。壬水泄庚金生乙木，乙木生巳火官星有力，巳火官星逢生变旺离婚。」
        val liHun = chartOf(s("乙"), b("巳"), s("庚"), b("辰"), s("庚"), b("寅"), s("甲"), b("申"), fromYear = 1965, toYear = 1965)
        val dyLiHun = DaYunCalculator.compute(liHun, Gender.FEMALE)
        val yLiHun = YunBoCalculator.analyze(liHun, dyLiHun, Gender.FEMALE)
        assertEquals("1965-04-06T15:00", liHun.birthDateTime.toString()) // 申时
        assertEquals("出生后 9 年 9 个月 24 天起运", dyLiHun.qiYunText)
        assertEquals(
            listOf("辛巳运1975-1984", "壬午运1985-1994", "癸未运1995-2004", "甲申运2005-2014", "乙酉运2015-2024"),
            yLiHun.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——乙（阴年）生女；与讲义所列合
        assertEquals(listOf("正财", "比肩", "偏财"), listOf("乙", "庚", "甲").map { tenGodOfStem(liHun.dayPillar.stem, s(it)).chinese }) // 「财 比 日元 才」
        assertEquals(
            listOf("劫财", "食神", "伤官", "偏财", "正财"),
            listOf("辛", "壬", "癸", "甲", "乙").map { tenGodOfStem(liHun.dayPillar.stem, s(it)).chinese },
        ) // 大运「劫 食 伤 才 财」——运干之十神
        assertEquals("日柱庚寅属甲申旬——旬空午未", yLiHun.xunKongNote) // 「（午未空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yLiHun.kongWangNotes)
        // 「庚金日元生于辰月旺」——**旺衰合**：月令辰帮扶、不受制（克者日支寅自身力尽失，不任克）
        assertEquals("身旺", yLiHun.wangShuai)
        // 「月支寅木生于辰月弱又被时支申金旺冲」——称异：寅为日支（月支为辰），当作「日支寅木」；「寅申相冲——……（日支寅弱，受伤）」✓（并日干庚克日支寅）
        assertEquals("寅申相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（日支寅弱，受伤）", yLiHun.zhiYong.first { it.pair == "日支寅—时支申" }.text)
        // 「时干甲木自然无力」——时干甲坐申无根、「庚克甲·力大（同性相克力大）」「时支申金克时干甲木·力大（同性）」✓
        assertEquals(
            listOf("甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（甲之木力弱，减力大）", "庚克甲·力大（同性相克力大）"),
            yLiHun.ganGuanXi[2].actions,
        )
        assertEquals("时支申金克时干甲木·力大（同性）——地支作用天干，时干甲减力", yLiHun.tongZhuNotes[1])
        // 「年干乙木被月干庚金合绊无力」——「乙庚相合·合化金（二七之合）——命局相邻二干不以化论，相合为互绊」「庚克乙·力小」✓
        assertEquals(
            listOf("乙庚相合·合化金（二七之合）——命局相邻二干不以化论，相合为互绊", "庚克乙·力小（异性相克力小）"),
            yLiHun.ganGuanXi[0].actions,
        )
        // 「年支巳火生于辰月弱又被辰土晦伤」——巳季令处休之地、「月支辰泄年支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力」✓；
        //   力度簿并记「年干乙木生年支巳火（同柱干生支） → 得生」（师曰「在局中逢乙木生」）
        assertEquals("月支辰泄年支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", yLiHun.zhiYong.first { it.pair == "年支巳—月支辰" }.text)
        assertEquals(
            listOf("月支辰泄年支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力 → 减力（被泄晦）", "年干乙木生年支巳火（同柱干生支） → 得生"),
            yLiHun.zhiLiDu.first { it.label == "年支巳" }.events,
        )
        // 「庚金日元从强格」「（从强格）」——**格局合**（**新基线据此盘而落**，唯施于从强之判）：落地前「身旺格（扶抑）」——年支巳受制一次、得生一次相抵而有力，碍从强；
        //   年干乙与月干庚相合互绊，其生巳之得生不计——巳净受伤一次、不得生而无力，财官皆无力——从强格·从比（生扶3字：月干庚、月支辰、时支申）；
        //   全量快照（二百零七盘按盘配对）格局之变者唯此盘；试读「财官之支衰于月令而受制者无力，得生不抵」亦合此盘，而翻第十章三节·六亲作用论例3 绥凌荣某——不落
        assertEquals("从强格·从比", yLiHun.geJu)
        assertTrue(
            yLiHun.geJuNotes[0],
            yLiHun.geJuNotes[0].endsWith(
                "本局：日元旺，生扶3字（月干庚、月支辰、时支申），财官皆无力——年干乙、年支巳、日支寅、时干甲；" +
                    "年支巳之得生（年干乙生巳）——年干乙与月干庚相合互绊——其得生出自相合互绊之干，不计（【基线·待师示】）——从强格·从比。" +
                    "（日支寅为日干庚所克——此伤计入净受伤；师于绥凌庄某「坐下申金一次受伤为用，身旺用财官伤」，于名模林某「日支戌土生于亥月弱又被甲木盖头克」——日干克坐支之伤计否，讲义不一，待师示）"
            ),
        )
        // 「巳火官星为丈夫」——称异：巳本气丙于庚金为七杀（师以支之阴阳论：巳为阴支、庚为阳干——正官，累见）；**六亲取法之注（配偶）**——
        //   「女命：夫——正官：局中无；无正官，偏官（七杀）亦为夫：年支巳（忌神；……受制1次、得生1次；季令处休之地）」——引擎从强格故官为忌神（师「从强格官星逢生……婚姻不顺」同）
        assertEquals("七杀", tenGodOfBranch(liHun.dayPillar.stem, liHun.yearPillar.branch).chinese)
        assertTrue(
            yLiHun.liuQinNotes[4],
            yLiHun.liuQinNotes[4].contains("女命：夫——正官：局中无；无正官，偏官（七杀）亦为夫：年支巳（忌神；地支主内——内部环境；受制1次、得生1次；季令处休之地）；"),
        )
        // 「在局中逢乙木生不吉，从强格官星逢生，婚姻不顺」——吉凶与应事，不判
        // 「辛巳大运，癸亥流年。亥水冲巳火官星」——辛巳运 1975–1984（运支巳即命局年支巳——来到大运上）；1983「流年支亥冲命局年支巳（巳亥相冲）」✓、
        //   并「流年支亥冲运支巳」、合命局日支寅（寅亥合绊）；「巳火官星被制大吉」「此年结婚」——吉凶与应事，不判
        val xinSi = yLiHun.yuns.single { it.yunName.startsWith("辛巳") }
        assertEquals("1975-1984", xinSi.yearRange)
        assertEquals(
            "命局之干支来到大运上（第十章三节四）：运干辛不在命局、支巳即命局年支巳——运岁干支与大运流年直接作用时，以命局之干支被作用论",
            xinSi.laiYunNote,
        )
        assertTrue(
            "${xinSi.liuNianZhiNotes}",
            xinSi.liuNianZhiNotes.contains("1983癸亥：流年支亥冲命局年支巳（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        assertTrue("${xinSi.liuNianDuiYunNotes}", xinSi.liuNianDuiYunNotes.contains("1983癸亥：流年支亥冲运支巳（巳亥相冲）——受冲两方均减力；运与年相冲，大运之支受伤"))
        // 「壬午大运，戊辰年。壬水泄庚金生乙木，乙木生巳火官星有力」——壬午运 1985–1994：「运干壬泄日干庚（日干庚生运干壬）·力大」「运干壬生年干乙·力小」✓；
        //   乙生巳——命局「年干乙木生年支巳火（同柱干生支）」；1988 戊辰：流年干戊克运干壬·力大、流年支辰泄命局年支巳（晦火）——师未言；
        //   「巳火官星逢生变旺离婚」——吉凶与应事，不判
        val renWu = yLiHun.yuns.single { it.yunName.startsWith("壬午") }
        assertEquals("1985-1994", renWu.yearRange)
        assertTrue(
            "${renWu.yunGanNotes}",
            renWu.yunGanNotes.containsAll(
                listOf("运干壬生年干乙·力小（异性相生力小）", "运干壬泄日干庚（日干庚生运干壬）·力大（同性相生力大）"),
            ),
        )
        assertTrue("${renWu.liuNianDuiYunNotes}", renWu.liuNianDuiYunNotes.contains("1988戊辰：流年干戊克运干壬·力大（同性相克力大）"))
        assertTrue("${renWu.liuNianZhiShengKeNotes}", renWu.liuNianZhiShengKeNotes.contains("1988戊辰：流年支辰泄命局年支巳——辰丑土之中藏水，不克水、泄火（晦火）"))
        run {
            val old = YongShenCalculator.analyze(liHun)
            val strength = StrengthEngine.analyze(liHun)
            val teShu = TeShuGeJuCalculator.analyze(liHun)
            val jb = JinBiaoCalculator.analyze(liHun, null, Gender.FEMALE)
            println("[云博第十一章三节五·离婚] ${liHun.birthDateTime} ${liHun.fullBazi}｜云博：${yLiHun.wangShuai}｜${yLiHun.geJu}｜${yLiHun.xunKongNote}")
            println(
                "[云博第十一章三节五·离婚·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 五、离婚 2）绥凌田某 戊申 癸亥 甲午 丁卯——**同盘重出**（第八章二例二「例2：坤、医院田某」——第二次，2026-12-29 到；讲义题「2）、绥凌田某」；
        //   第八章题「坤」、今曰「此女」——坤造；大运「壬戌 辛酉 庚申 己未 戊午」逆排，戊（阳年）逆排为女——合；未附生辰——戊申年亥月之甲午日丁卯时见于 1908-12-05、
        //   1968-11-20，皆卯时，唯 1968 生者之坤造运年合「辛酉大运，壬申年」「庚申大运，甲戌年」（辛酉运 1983–1992 含 1992、庚申运 1993–2002 含 1994；1908 生者甲戌年 1934
        //   在辛酉运 1927–1936——不合）——同前锚取 1968-11-20 卯时；核对数不另计。**旺衰、格局皆合**：
        //   「甲木日元生于亥月旺，月干癸水帮身，身旺取财、官、伤为用。局中无正官，申金偏官为夫，申金官星生月令亥水泄年干戊土不吉，官星未启好作用不吉，此女一生必婚姻不顺。
        //   辛酉大运，壬申年，申金官星无伤大吉，申金官星旺此年结婚。庚申大运，甲戌年，戌土脆申金，申金官星受制，此年离婚。至今未婚。庚申大运中申金用神到位有一外遇男友。」
        val tianMou2 = chartOf(s("戊"), b("申"), s("癸"), b("亥"), s("甲"), b("午"), s("丁"), b("卯"), fromYear = 1968, toYear = 1968)
        val dyTianMou2 = DaYunCalculator.compute(tianMou2, Gender.FEMALE)
        val yTianMou2 = YunBoCalculator.analyze(tianMou2, dyTianMou2, Gender.FEMALE)
        assertEquals("1968-11-20T05:00", tianMou2.birthDateTime.toString()) // 卯时
        assertEquals("出生后 4 年 2 个月 3 天起运", dyTianMou2.qiYunText)
        assertEquals(
            listOf("壬戌运1973-1982", "辛酉运1983-1992", "庚申运1993-2002", "己未运2003-2012", "戊午运2013-2022"),
            yTianMou2.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 逆排——戊（阳年）生女；与讲义所列合
        assertEquals(listOf("偏财", "正印", "伤官"), listOf("戊", "癸", "丁").map { tenGodOfStem(tianMou2.dayPillar.stem, s(it)).chinese }) // 「才 印 日元 伤」
        assertEquals(
            listOf("偏印", "正官", "七杀", "正财", "偏财"),
            listOf("壬", "辛", "庚", "己", "戊").map { tenGodOfStem(tianMou2.dayPillar.stem, s(it)).chinese },
        ) // 大运「枭 官 杀 财 才」——运干之十神
        assertEquals("日柱甲午属甲午旬——旬空辰巳", yTianMou2.xunKongNote) // 「（辰巳空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yTianMou2.kongWangNotes)
        // 「甲木日元生于亥月旺，月干癸水帮身」——**旺衰合**：月令亥帮扶、不受制——日干以旺论；「癸生甲·力小（异性相生力小）」
        assertEquals("身旺", yTianMou2.wangShuai)
        assertEquals(listOf("癸生甲·力小（异性相生力小）"), yTianMou2.ganGuanXi[1].actions)
        // 「身旺取财、官、伤为用」「（身旺用财官伤）」——**格局合**：身旺格（扶抑）
        assertEquals("身旺格（扶抑）", yTianMou2.geJu)
        assertTrue(
            yTianMou2.geJuNotes[0],
            yTianMou2.geJuNotes[0].endsWith("本局：日元旺而克泄耗犹有力——年干戊、年支申、日支午、时干丁；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。"),
        )
        // 「局中无正官，申金偏官为夫」——申本气庚于甲木为七杀✓（女命「无正官以偏官为夫」之第二例）；**六亲取法之注（配偶）**——
        //   「女命：夫——正官：局中无；无正官，偏官（七杀）亦为夫：年支申（用神；地支主内——内部环境；得生1次；季令处休之地）」
        assertEquals("七杀", tenGodOfBranch(tianMou2.dayPillar.stem, tianMou2.yearPillar.branch).chinese)
        assertTrue(
            yTianMou2.liuQinNotes[4],
            yTianMou2.liuQinNotes[4].contains("女命：夫——正官：局中无；无正官，偏官（七杀）亦为夫：年支申（用神；地支主内——内部环境；得生1次；季令处休之地）；"),
        )
        // 「申金官星生月令亥水泄年干戊土不吉，官星未启好作用不吉」——「年支申金生月支亥水·力小（异性相生力小）」「年干戊坐年支申——戊土生申金，戊土被坐下申金化泄」✓；
        //   对第八章之文「申金虽为甲木官星但生亥水，泄戊土不吉为用神启了忌神作用」——同义（彼曰「启了忌神作用」，今曰「未启好作用」）；「此女一生必婚姻不顺」——吉凶与应事，不判
        assertEquals("年支申金生月支亥水·力小（异性相生力小）", yTianMou2.zhiYong.first { it.pair == "年支申—月支亥" && it.text.startsWith("年支申金生") }.text)
        assertTrue("${yTianMou2.huaNotes}", yTianMou2.huaNotes.contains("年干戊坐年支申——戊土生申金，戊土被坐下申金化泄"))
        // 「辛酉大运，壬申年，申金官星无伤大吉，申金官星旺此年结婚」——辛酉运 1983–1992；1992「命局之干支来到流年上——流年干壬不在命局、支申即命局年支申」、
        //   「流年支申帮命局年支申（同属金）」「流年支申帮运支酉（同属金）」✓；引擎并记「流年支申被命局日支午所克·火克金」——师谓「申金官星无伤」；
        //   「大吉」「此年结婚」——吉凶与应事，不判
        val xinYou2 = yTianMou2.yuns.single { it.yunName.startsWith("辛酉") }
        assertEquals("1983-1992", xinYou2.yearRange)
        assertTrue("${xinYou2.yunZhiShengKeNotes}", xinYou2.yunZhiShengKeNotes.contains("运支酉帮命局年支申（同属金）"))
        assertTrue("${xinYou2.liuNianLaiYunNotes}", xinYou2.liuNianLaiYunNotes.contains("1992壬申：命局之干支来到流年上——流年干壬不在命局、支申即命局年支申"))
        assertTrue(
            "${xinYou2.liuNianZhiShengKeNotes}",
            xinYou2.liuNianZhiShengKeNotes.containsAll(listOf("1992壬申：流年支申帮命局年支申（同属金）", "1992壬申：流年支申被命局日支午所克·火克金")),
        )
        assertTrue("${xinYou2.liuNianDuiYunNotes}", xinYou2.liuNianDuiYunNotes.contains("1992壬申：流年支申帮运支酉（同属金）"))
        // 「庚申大运中申金用神到位」——庚申运 1993–2002：运支申即命局年支申（来到大运上）；「甲戌年，戌土脆申金，申金官星受制」——1994
        //   「流年支戌克命局年支申——未戌土之中藏火，克金」✓（并克运支申）；「此年离婚」「至今未婚」（第八章曰「离婚至今未再婚」——疑当作「至今未再婚」）、
        //   「有一外遇男友」——应事与取象，不判
        val gengShen2 = yTianMou2.yuns.single { it.yunName.startsWith("庚申") }
        assertEquals("1993-2002", gengShen2.yearRange)
        assertEquals(
            "命局之干支来到大运上（第十章三节四）：运干庚不在命局、支申即命局年支申——运岁干支与大运流年直接作用时，以命局之干支被作用论",
            gengShen2.laiYunNote,
        )
        assertTrue("${gengShen2.liuNianZhiShengKeNotes}", gengShen2.liuNianZhiShengKeNotes.contains("1994甲戌：流年支戌克命局年支申——未戌土之中藏火，克金"))
        assertTrue("${gengShen2.liuNianDuiYunNotes}", gengShen2.liuNianDuiYunNotes.contains("1994甲戌：流年支戌克运支申——未戌土之中藏火，克金"))
        run {
            val old = YongShenCalculator.analyze(tianMou2)
            val strength = StrengthEngine.analyze(tianMou2)
            val teShu = TeShuGeJuCalculator.analyze(tianMou2)
            val jb = JinBiaoCalculator.analyze(tianMou2, null, Gender.FEMALE)
            println("[云博第十一章三节五·离婚 2）绥凌田某] ${tianMou2.birthDateTime} ${tianMou2.fullBazi}｜云博：${yTianMou2.wangShuai}｜${yTianMou2.geJu}｜${yTianMou2.xunKongNote}")
            println(
                "[云博第十一章三节五·离婚 2）绥凌田某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 六、外遇克夫例 卫生张某 丙午 丁酉 庚寅 甲申——**同盘重出**（第十章四节·一（一）空亡填实法则 例2 绥凌医院张某——第二次，2026-12-29 到；
        //   讲义题「六、外遇克夫例」「卫生张某」——「六」之目自此开讲；「此女」、大运「丙申 乙未 甲午 癸巳 壬辰」逆排，丙（阳年）逆排为女——坤造，与前锚合；
        //   未附生辰——丙午年酉月之庚寅日甲申时见于 1966-09-28、2026-09-13，皆申时，唯 1966 生者之坤造运年合师断（乙未运 1983–1992 含丙寅年 1986、丁卯年 1987；
        //   甲午运 1993–2002 含壬午年 2002；癸巳运 2003–2012 含癸未年 2003）——同前锚；核对数不另计。**旺衰不合、扶抑同**（同前）：
        //   「庚金日元生于酉月，月令酉金虽二次受制不旺，但日支寅木也二次受伤无力，寅木无力时干甲木自然无力。午火、丁火生于酉月亦不旺。综合平衡，庚金日元仍为偏旺，取财官为用。
        //   丁火正官为丈夫，丙火偏官为情人，身旺官杀同现却克身。此女易有外遇，丁火正官贴身相克吉，虽有外遇不会离婚。丙火偏官坐下有根，情人能力强于丈夫。
        //   午火偏官克酉金吉，午火与酉金为正配，情人亦为有妇之人。乙未大运，丙寅年。丙火偏官逢生，此年外遇。乙未大运，丁卯年，丁火正官逢生，此年结婚。
        //   甲午大运中午火偏官到与外遇男友关系密切。甲午大运，壬午年。壬水合绊丁火正官，丈夫患病严重。癸巳大运，癸未年。巳午未三会绊，丁火之根午火被伤，丈夫病情亦旧严重。」
        val weiSheng = chartOf(s("丙"), b("午"), s("丁"), b("酉"), s("庚"), b("寅"), s("甲"), b("申"), fromYear = 1966, toYear = 1966)
        val dyWeiSheng = DaYunCalculator.compute(weiSheng, Gender.FEMALE)
        val yWeiSheng = YunBoCalculator.analyze(weiSheng, dyWeiSheng, Gender.FEMALE)
        assertEquals("1966-09-28T15:00", weiSheng.birthDateTime.toString()) // 申时
        assertEquals("出生后 6 年 8 个月 22 天起运", dyWeiSheng.qiYunText)
        assertEquals(
            listOf("丙申运1973-1982", "乙未运1983-1992", "甲午运1993-2002", "癸巳运2003-2012", "壬辰运2013-2022"),
            yWeiSheng.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 逆排——丙（阳年）生女；与讲义所列合
        assertEquals(listOf("七杀", "正官", "偏财"), listOf("丙", "丁", "甲").map { tenGodOfStem(weiSheng.dayPillar.stem, s(it)).chinese }) // 「杀 官 日元 才」
        assertEquals(
            listOf("七杀", "正财", "偏财", "伤官", "食神"),
            listOf("丙", "乙", "甲", "癸", "壬").map { tenGodOfStem(weiSheng.dayPillar.stem, s(it)).chinese },
        ) // 大运「杀 财 才 伤 食」——运干之十神
        assertEquals("日柱庚寅属甲申旬——旬空午未", yWeiSheng.xunKongNote) // 「（午未空）」——年支午在旬空而不为空
        // 「庚金日元仍为偏旺」「（身旺用财官伤）」——**旺衰不合（同前）**：引擎以身弱论（月令酉二次受伤——第七章·二）；**扶抑同**：身弱格（扶抑）——
        //   师取财官为用、引擎取印比为用，而扶抑之类别同
        assertEquals("身弱", yWeiSheng.wangShuai)
        assertEquals("身弱格（扶抑）", yWeiSheng.geJu)
        assertEquals(2, yWeiSheng.zhiLiDu.first { it.label == "月支酉" }.zhi) // 「月令酉金虽二次受制」
        assertEquals(3, yWeiSheng.zhiLiDu.first { it.label == "日支寅" }.zhi) // 「日支寅木也二次受伤」——称异：引擎并计日干庚克日支寅，三次
        // 「丁火正官为丈夫，丙火偏官为情人」——月干丁于庚为正官✓、年干丙为七杀✓；「午火偏官」——称异：午本气丁于庚为正官（师以支之阴阳论：午为阳支）；
        //   **六亲取法之注（配偶）**——「女命：夫——正官为夫：年支午（忌神；……）、月干丁（忌神；……克日干庚；……）；偏夫、情人——偏官（七杀）：年干丙（忌神；……）」
        //   ——引擎身弱格故官杀为忌神，师身旺格则官杀为用神——用忌之别随旺衰之不合
        assertEquals("正官", tenGodOfBranch(weiSheng.dayPillar.stem, weiSheng.yearPillar.branch).chinese)
        assertTrue(
            yWeiSheng.liuQinNotes[4],
            yWeiSheng.liuQinNotes[4].contains(
                "女命：夫——正官为夫：年支午（忌神；地支主内——内部环境；不受制、不得生；季令处囚之地）、" +
                    "月干丁（忌神；天干主外——外部环境；克坐下月支酉、克日干庚；季令处囚之地）；偏夫、情人——偏官（七杀）：年干丙（忌神；天干主外——外部环境；无克、无生；季令处囚之地）；"
            ),
        )
        // 「丁火正官贴身相克吉」「身旺官杀同现却克身」——「丁克庚·力小（异性相克力小）」✓；「丙火偏官坐下有根」——丙坐年支午；「午火偏官克酉金吉」——「年支午火克月支酉金·力小」✓；
        //   「午火与酉金为正配，情人亦为有妇之人」「虽有外遇不会离婚」「情人能力强于丈夫」——配偶之「配」之法未授、吉凶与应事，不判
        assertEquals(listOf("丁克庚·力小（异性相克力小）"), yWeiSheng.ganGuanXi[1].actions)
        assertEquals("年支午火克月支酉金·力小（异性相克力小）", yWeiSheng.zhiYong.first { it.pair == "年支午—月支酉" }.text)
        // 「乙未大运，丙寅年。丙火偏官逢生」——乙未运 1983–1992：运干乙生年干丙；1986 流年干丙即命局年干丙、支寅即命局日支寅（来到流年上）；
        //   「乙未大运，丁卯年，丁火正官逢生」——运干乙生月干丁·力大；1987 流年干丁即命局月干丁、流年支卯生命局年支午（丁之根）；「此年外遇」「此年结婚」——应事，不判
        val yiWei = yWeiSheng.yuns.single { it.yunName.startsWith("乙未") }
        assertEquals("1983-1992", yiWei.yearRange)
        assertTrue(
            "${yiWei.yunGanNotes}",
            yiWei.yunGanNotes.containsAll(listOf("运干乙生年干丙·力小（异性相生力小）", "运干乙生月干丁·力大（同性相生力大）")),
        )
        assertTrue(
            "${yiWei.liuNianLaiYunNotes}",
            yiWei.liuNianLaiYunNotes.containsAll(
                listOf(
                    "1986丙寅：命局之干支来到流年上——流年干丙即命局年干丙、支寅即命局日支寅",
                    "1987丁卯：命局之干支来到流年上——流年干丁即命局月干丁、支卯不在命局",
                ),
            ),
        )
        assertTrue("${yiWei.liuNianZhiShengKeNotes}", yiWei.liuNianZhiShengKeNotes.contains("1987丁卯：流年支卯生命局年支午·木生火"))
        // 「甲午大运中午火偏官到与外遇男友关系密切」——甲午运 1993–2002：运支午即命局年支午（来到大运上）；「甲午大运，壬午年。壬水合绊丁火正官，丈夫患病严重」——
        //   2002「流年干壬合命局月干丁（丁壬合化木）」✓（并冲年干丙）；「癸巳大运，癸未年。巳午未三会绊，丁火之根午火被伤」——癸巳运 2003–2012：2003
        //   「流年支未与运支巳、命局年支午成三会南方火局」✓、「流年支未合命局年支午（午未合绊·六合·合化土）——未增力、午减力」；流年干癸冲、克月干丁——师未言；
        //   「丈夫患病严重」「丈夫病情亦旧严重」（「亦旧」疑当作「依旧」）——应事，不判
        val jiaWu = yWeiSheng.yuns.single { it.yunName.startsWith("甲午") }
        assertEquals("1993-2002", jiaWu.yearRange)
        assertTrue("${jiaWu.laiYunNote}", jiaWu.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干甲即命局时干甲、支午即命局年支午"))
        assertTrue(
            "${jiaWu.liuNianNotes}",
            jiaWu.liuNianNotes.contains("2002壬午：流年干壬合命局月干丁（丁壬合化木）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        val guiSi = yWeiSheng.yuns.single { it.yunName.startsWith("癸巳") }
        assertEquals("2003-2012", guiSi.yearRange)
        assertTrue(
            "${guiSi.liuNianZhiNotes}",
            guiSi.liuNianZhiNotes.containsAll(
                listOf(
                    "2003癸未：流年支未合命局年支午（午未合绊·六合·合化土）——未增力、午减力",
                    "2003癸未：流年支未与运支巳、命局年支午成三会南方火局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论",
                ),
            ),
        )
        assertTrue("${guiSi.liuNianGanNotes}", guiSi.liuNianGanNotes.contains("2003癸未：流年干癸克月干丁·力大（同性相克力大）"))
        run {
            val old = YongShenCalculator.analyze(weiSheng)
            val strength = StrengthEngine.analyze(weiSheng)
            val teShu = TeShuGeJuCalculator.analyze(weiSheng)
            val jb = JinBiaoCalculator.analyze(weiSheng, null, Gender.FEMALE)
            println("[云博第十一章三节六·外遇克夫例 卫生张某] ${weiSheng.birthDateTime} ${weiSheng.fullBazi}｜云博：${yWeiSheng.wangShuai}｜${yWeiSheng.geJu}｜${yWeiSheng.xunKongNote}")
            println(
                "[云博第十一章三节六·外遇克夫例 卫生张某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 七、婚姻不顺例 1）上集镇王某 壬子 壬寅 辛卯 庚寅——**同盘重出**（第八章四例四「例4；上集镇王某」、第十章四节·（十一）论格局高低 1 之例、
        //   第十一章一节五之例1——第四次，2026-12-29 到；讲义题「七、婚姻不顺例」「1）、上集镇王某」——「七」之目自此开讲；未题乾坤——同前锚（1972-03-01 寅时，乾造；
        //   一节五之例1 师题「乾」）；核对数不另计。**旺衰、格局皆合**（同前）：
        //   「辛金日元从弱格。局中财星旺又逢生，本为富命，但此人贫穷，婚姻不顺。只因局中唯一化泄日元的壬水的用神被寅木正财化泄不吉，财星未启好作用，何来之富。
        //   卯木偏财与时干庚金为正配，结婚之人必为二婚之人。卯木偏财为父，受日元辛金克制不吉父亲有一上臂受伤轻度残疾。实际此人现在至令未婚，处一对象为离婚之人，不富。」
        val shangJiWang7 = chartOf(s("壬"), b("子"), s("壬"), b("寅"), s("辛"), b("卯"), s("庚"), b("寅"), fromYear = 1972, toYear = 1972)
        val yShangJiWang7 = YunBoCalculator.analyze(shangJiWang7, DaYunCalculator.compute(shangJiWang7, Gender.MALE), Gender.MALE)
        assertEquals("1972-03-01T03:00", shangJiWang7.birthDateTime.toString()) // 寅时
        assertEquals(listOf("伤官", "伤官", "劫财"), listOf("壬", "壬", "庚").map { tenGodOfStem(shangJiWang7.dayPillar.stem, s(it)).chinese }) // 「伤 伤 日元 劫」
        assertEquals("日柱辛卯属甲申旬——旬空午未", yShangJiWang7.xunKongNote) // 「（午未空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yShangJiWang7.kongWangNotes)
        // 「辛金日元从弱格」「（从弱格）」——身弱·从弱格·从财、从食伤（从儿）
        assertEquals("身弱", yShangJiWang7.wangShuai)
        assertEquals("从弱格·从财、从食伤（从儿）", yShangJiWang7.geJu)
        // 「局中财星旺又逢生」——月支寅季令处旺之地、得生二次（年支子、月干壬）；「局中唯一化泄日元的壬水」——日干辛生月干壬（伤官）；
        //   「用神被寅木正财化泄」——「月干壬坐月支寅——壬水生寅木，寅木当令旺，壬水被寅木旺化」（引擎自「被旺化」一面言之——第十章四节·五例5 同式）；
        //   「本为富命，但此人贫穷」「财星未启好作用，何来之富」——吉凶与应事，不判
        assertEquals(2, yShangJiWang7.zhiLiDu.first { it.label == "月支寅" }.zeng)
        assertEquals(
            listOf("年支子水生月支寅木·力大（同性相生力大） → 得生", "月干壬水生月支寅木（同柱干生支） → 得生"),
            yShangJiWang7.zhiLiDu.first { it.label == "月支寅" }.events,
        )
        assertTrue("${yShangJiWang7.ganHuaNotes}", yShangJiWang7.ganHuaNotes.contains("日干辛生月干壬——辛金生壬水，日干辛金被月干壬水化泄"))
        assertEquals(listOf("月干壬坐月支寅——壬水生寅木，寅木当令旺，壬水被寅木旺化"), yShangJiWang7.huaNotes)
        // 「卯木偏财与时干庚金为正配，结婚之人必为二婚之人」——卯本气乙于辛金为偏财✓；「正配」——配偶之「配」之法未授（同节六 卫生张某「午火与酉金为正配」、
        //   一节二之例2「甲木正印与庚金正财为偏配」），不判；**六亲取法之注（配偶）**——「男命：妻——正财为妻：月支寅（……得生2次……）、时支寅（……受制1次……）；
        //   妾、情人——偏财：日支卯（……受制1次……）」——师以偏财卯言其「配」
        assertEquals("偏财", tenGodOfBranch(shangJiWang7.dayPillar.stem, shangJiWang7.dayPillar.branch).chinese)
        assertTrue(
            yShangJiWang7.liuQinNotes[4],
            yShangJiWang7.liuQinNotes[4].contains(
                "男命：妻——正财为妻：月支寅（用神；地支主内——内部环境；得生2次；季令处旺之地）、时支寅（用神；地支主内——内部环境；受制1次；季令处旺之地）；" +
                    "妾、情人——偏财：日支卯（用神；地支主内——内部环境；受制1次；季令处旺之地）；"
            ),
        )
        // 「卯木偏财为父，受日元辛金克制不吉」——同第十一章一节五之例1「局中卯为父，被日元辛金克制不吉」：「日干辛金克日支卯木·力大（同性）」✓；
        //   「父亲有一上臂受伤轻度残疾」——对一节五之例1「父右上肢轻度残疾而且无头发」——取象与应事，不判；
        //   「实际此人现在至令未婚，处一对象为离婚之人，不富」——「至令」疑当作「至今」；对第八章四例四「实际上此人之妻为二婚之人，与前夫已生有一子。与命主结婚后避孕不要孩子」——
        //   婚否前后不合（彼曰已结婚、此曰至今未婚），待师示；「不富」——应事，不判
        assertEquals("日干辛金克日支卯木·力大（同性）——天干作用地支，日支卯减力", yShangJiWang7.tongZhuNotes.first { it.startsWith("日干辛") })
        run {
            val old = YongShenCalculator.analyze(shangJiWang7)
            val strength = StrengthEngine.analyze(shangJiWang7)
            val teShu = TeShuGeJuCalculator.analyze(shangJiWang7)
            val jb = JinBiaoCalculator.analyze(shangJiWang7, null, Gender.MALE)
            println("[云博第十一章三节七·婚姻不顺例 1）上集镇王某] ${shangJiWang7.birthDateTime} ${shangJiWang7.fullBazi}｜云博：${yShangJiWang7.wangShuai}｜${yShangJiWang7.geJu}｜${yShangJiWang7.xunKongNote}")
            println(
                "[云博第十一章三节七·婚姻不顺例 1）上集镇王某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 七、婚姻不顺例 2）绥凌史某 乙卯 戊子 丙辰 乙未（**新盘**，2026-12-29 到；讲义题「2）、绥凌史某」；未附生辰——「辛金正财合身吉结婚」（男命以正财为妻）、
        //   大运「丁亥 丙戌 乙酉 甲申 癸未」逆排，乙（阴年）逆排为男——乾造；乙卯年子月之丙辰日乙未时见于 1976-01-05（乙卯年子月——小寒前）、2035-12-21，皆未时，
        //   两生年之乾造运年皆合「丙戌大运，辛巳」（1976 生者丙戌运 1995–2004 含辛巳年 2001；2035 生者丙戌运 2050–2059 含辛巳年 2061）——取近世 1976-01-05 未时。
        //   **旺衰、格局皆合**（格局之合赖**新基线**，据此盘而落——坐下〔日支〕为食伤、一次受伤犹可用而其五行不旺于〔代〕令者，碍从强，唯施于从强之判）：
        //   「月令子水空亡，丙火日元生于卯年旺，坐下辰土晦丙火，丙火虽旺不从，身旺用财官伤。局中乙木印星旺为忌，无财制印不吉，婚姻必不顺。
        //   印主名声，此人必名声不佳。辰土坐下晦火，此人有工作。实际此人乱搞男女关系，到辛巳年才免强结婚，臭名远扬。丙戌大运，辛巳，辛金正财合身吉结婚。」
        val shiMou7 = chartOf(s("乙"), b("卯"), s("戊"), b("子"), s("丙"), b("辰"), s("乙"), b("未"), fromYear = 1975, toYear = 1976)
        val dyShiMou7 = DaYunCalculator.compute(shiMou7, Gender.MALE)
        val yShiMou7 = YunBoCalculator.analyze(shiMou7, dyShiMou7, Gender.MALE)
        assertEquals("1976-01-05T13:00", shiMou7.birthDateTime.toString()) // 未时
        assertEquals("出生后 9 年 5 个月 26 天起运", dyShiMou7.qiYunText)
        assertEquals(
            listOf("丁亥运1985-1994", "丙戌运1995-2004", "乙酉运2005-2014", "甲申运2015-2024", "癸未运2025-2034"),
            yShiMou7.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 逆排——乙（阴年）生男；与讲义所列合
        assertEquals(listOf("正印", "食神", "正印"), listOf("乙", "戊", "乙").map { tenGodOfStem(shiMou7.dayPillar.stem, s(it)).chinese }) // 「印 食 日元 印」
        assertEquals(
            listOf("劫财", "比肩", "正印", "偏印", "正官"),
            listOf("丁", "丙", "乙", "甲", "癸").map { tenGodOfStem(shiMou7.dayPillar.stem, s(it)).chinese },
        ) // 大运「劫 比 印 枭 官」——运干之十神
        // 「（子丑空）」「月令子水空亡」——旬空子丑✓（日柱丙辰属甲寅旬），月支子空亡，以年支卯为令
        assertEquals("日柱丙辰属甲寅旬——旬空子丑（局中月支子空亡）——月令子空亡，以年支卯为令", yShiMou7.xunKongNote)
        assertTrue("${yShiMou7.kongWangNotes}", yShiMou7.kongWangNotes[0].startsWith("月支子空亡——月令为地方官，可以没有：月支等于没有，日元的旺衰以年支卯来确定"))
        // 「丙火日元生于卯年旺」——**旺衰合**：令为年支卯（印）、不受制——日干以旺论
        assertEquals("身旺", yShiMou7.wangShuai)
        assertEquals(
            "第七章·二：月令帮扶日元——丙火以年支卯为令（月令子空亡），令为日主之印枭，决定了日干有50%的旺之可能；年支卯在局中不受制——日干以旺论（第七章·二·4）：日主旺",
            yShiMou7.wangShuaiNote,
        )
        // 「坐下辰土晦丙火」——「日干丙坐日支辰——丙火生辰土，辰丑土之中藏水、泄火（晦火），丙火被坐下辰土晦伤」✓（日支辰为时支未所刑一次、季令处死之地）
        assertEquals(listOf("日干丙坐日支辰——丙火生辰土，辰丑土之中藏水、泄火（晦火），丙火被坐下辰土晦伤"), yShiMou7.huaNotes)
        assertEquals(listOf("辰未相刑——两方受伤 → 受伤（相刑）"), yShiMou7.zhiLiDu.first { it.label == "日支辰" }.events)
        // 「丙火虽旺不从，身旺用财官伤」「（身旺用财官伤）」——**格局合**（**新基线据此盘而落**，唯施于从强之判）：落地前「从强格·从印」——生扶3字皆印、局中无财官，
        //   引擎原以克泄耗之支「不得令而净受伤」计日支辰为无力，食伤皆无力而从强；坐下辰土一次受伤犹可用而不旺于令——坐下泄身有力而不得为「从强用伤食」
        //   （所本明文：第七章·八例「只有伤食旺于月令并且泄身有力时才可能从强用伤食」）——从旺不成；全量快照（二百零八盘按盘配对）格局之变者唯此盘；
        //   试读「有力之食伤不拘位、不旺于令者碍从强」——翻第十章二节·六例2 王庆提供 辛亥 丁酉 丙午 乙未（时支未·酉月，师曰从强），不落
        assertEquals("身旺格（扶抑）", yShiMou7.geJu)
        assertTrue(
            yShiMou7.geJuNotes[0],
            yShiMou7.geJuNotes[0].endsWith(
                "本局：日元旺而克泄耗犹有力——月干戊、日支辰、时支未；坐下日支辰为食伤、季令处死之地——坐下泄身（如晦火）有力而不得为「从强用伤食」，" +
                    "从旺不成，身旺用财官伤（第七章·八例「只有伤食旺于月令并且泄身有力时才可能从强用伤食」【基线·待师示】）；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。"
            ),
        )
        // 「局中乙木印星旺为忌」——身旺格：印为忌神（年干乙、年支卯、时干乙）；「无财制印」——局中无财；「男命以正财为妻」——妻星局中不现；
        //   「婚姻必不顺」「印主名声，此人必名声不佳」「辰土坐下晦火，此人有工作」——吉凶、取象与应事，不判
        assertTrue(
            yShiMou7.liuQinNotes[2],
            yShiMou7.liuQinNotes[2].contains("母——正印为母：年干乙（忌神；天干主外——外部环境；克月干戊；季令处旺之地）、年支卯（忌神；地支主内——内部环境；不受制、不得生；季令处旺之地）"),
        )
        assertTrue("${yShiMou7.queShiNotes}", yShiMou7.queShiNotes.any { it.startsWith("局中无财（金）") })
        assertTrue(yShiMou7.liuQinNotes[4], yShiMou7.liuQinNotes[4].contains("男命：妻星（正财、偏财）：局中不现；"))
        // 「丙戌大运，辛巳，辛金正财合身吉结婚」——丙戌运 1995–2004（运干丙即命局日干丙——来到大运上）；2001「流年干辛合命局日干丙（丙辛合化水）」✓；
        //   流年干辛并冲、克年干乙、时干乙（印——「财制印」之事实）；「此年结婚」「吉」——吉凶与应事，不判；「到辛巳年才免强结婚」——「免强」疑当作「勉强」
        val bingXu = yShiMou7.yuns.single { it.yunName.startsWith("丙戌") }
        assertEquals("1995-2004", bingXu.yearRange)
        assertTrue(
            "${bingXu.laiYunNote}",
            bingXu.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干丙即命局日干丙、支戌不在命局"),
        )
        assertTrue("${bingXu.yunZhiNotes}", bingXu.yunZhiNotes.contains("运支戌冲命局日支辰（辰戌相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        assertTrue(
            "${bingXu.liuNianNotes}",
            bingXu.liuNianNotes.contains("2001辛巳：流年干辛合命局日干丙（丙辛合化水）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        assertTrue(
            "${bingXu.liuNianGanNotes}",
            bingXu.liuNianGanNotes.containsAll(listOf("2001辛巳：流年干辛克年干乙·力大（同性相克力大）", "2001辛巳：流年干辛克时干乙·力大（同性相克力大）")),
        )
        run {
            val old = YongShenCalculator.analyze(shiMou7)
            val strength = StrengthEngine.analyze(shiMou7)
            val teShu = TeShuGeJuCalculator.analyze(shiMou7)
            val jb = JinBiaoCalculator.analyze(shiMou7, null, Gender.MALE)
            println("[云博第十一章三节七·婚姻不顺例 2）绥凌史某] ${shiMou7.birthDateTime} ${shiMou7.fullBazi}｜云博：${yShiMou7.wangShuai}｜${yShiMou7.geJu}｜${yShiMou7.xunKongNote}")
            println(
                "[云博第十一章三节七·婚姻不顺例 2）绥凌史某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 七、婚姻不顺例 3）海伦周某 己未 壬申 壬戌 丙午（**新盘**，2026-12-29 到；讲义题「3）、海伦周某」；未附生辰——「因争对象与他人打架……出官司耗财」
        //   「因财或女人出官司」、大运「辛未 庚午 己巳 戊辰 丁卯」逆排，己（阴年）逆排为男——乾造；己未年申月之壬戌日丙午时见于 1919-09-07、1979-08-23，皆午时，
        //   两生年之乾造运年皆合「庚午大运，己卯年」「庚午大运，辛巳年」（1919 生者庚午运 1939–1948 含己卯年 1939、辛巳年 1941；1979 生者庚午运 1994–2003 含己卯年 1999、
        //   辛巳年 2001）——取近世 1979-08-23 午时，生年请师核。**旺衰、格局皆合**：
        //   「月令申金二次受制弱，月干壬水一次受伤又得坐下申金生可帮日元，日元壬水弱，取印比为用。此命局用神受伤，此命不吉。
        //   局中戌土脆金又克水启了双重作用，未土脆金为火，此命火旺克申金印星，婚姻必不顺。时支午火财星又生日支戌土官星，必会因财或女人出官司。
        //   庚午大运，己卯年。卯木合绊日支戌土生时支午火，戌土被绊不泄午火，午火偏财无制又逢生此年丧父。
        //   庚午大运，辛巳年。巳火财星合绊申金大凶，此年因争对象与他人打架将他人砍成重伤出官司耗财。巳火同时也能绊住午火与未土，虽有官司却未入狱，只是耗财。」
        val zhouMou = chartOf(s("己"), b("未"), s("壬"), b("申"), s("壬"), b("戌"), s("丙"), b("午"), fromYear = 1979, toYear = 1979)
        val dyZhouMou = DaYunCalculator.compute(zhouMou, Gender.MALE)
        val yZhouMou = YunBoCalculator.analyze(zhouMou, dyZhouMou, Gender.MALE)
        assertEquals("1979-08-23T11:00", zhouMou.birthDateTime.toString()) // 午时
        assertEquals("出生后 4 年 11 个月 29 天起运", dyZhouMou.qiYunText)
        assertEquals(
            listOf("辛未运1984-1993", "庚午运1994-2003", "己巳运2004-2013", "戊辰运2014-2023", "丁卯运2024-2033"),
            yZhouMou.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 逆排——己（阴年）生男；与讲义所列合
        assertEquals(listOf("正官", "比肩", "偏财"), listOf("己", "壬", "丙").map { tenGodOfStem(zhouMou.dayPillar.stem, s(it)).chinese }) // 「官 比 日元 才」
        assertEquals(
            listOf("正印", "偏印", "正官", "七杀", "正财"),
            listOf("辛", "庚", "己", "戊", "丁").map { tenGodOfStem(zhouMou.dayPillar.stem, s(it)).chinese },
        ) // 大运「印 枭 官 杀 财」——运干之十神
        assertEquals("日柱壬戌属甲寅旬——旬空子丑", yZhouMou.xunKongNote) // 「（子丑空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yZhouMou.kongWangNotes)
        // 「月令申金二次受制弱」——月支申受制二次（年支未克、日支戌克——未戌土之中藏火，克金）✓；「月干壬水一次受伤又得坐下申金生」——年干己克月干壬·力小（一次受伤）、
        //   「月支申生月干壬——申金生壬水，月支申金被月干壬水化泄」✓；「日元壬水弱」「取印比为用」——**旺衰合、格局合**：身弱·身弱格（扶抑）——月干壬一次受伤则不为
        //   「有力之印比干帮身」，令二次受伤仍以弱论（不入第十章四节·四例4「另有贴日干有力之印比干帮身者以身旺论」之途）；「此命局用神受伤，此命不吉」——
        //   用神（月支申）净受伤二次——吉凶不判
        assertEquals("身弱", yZhouMou.wangShuai)
        assertTrue(
            yZhouMou.wangShuaiNote,
            yZhouMou.wangShuaiNote.contains(
                "月支申在局中二次受制（年支未土克月支申金·力小（异性相克力小）——未戌土之中藏火，克金 → 受克（减力）；" +
                    "日支戌土克月支申金·力大（同性相克力大）——未戌土之中藏火，克金 → 受克（减力））——月令二次受伤，应小于50%，生身之力大减"
            ) && yZhouMou.wangShuaiNote.endsWith("：日主弱"),
        )
        assertEquals("身弱格（扶抑）", yZhouMou.geJu)
        assertTrue(
            yZhouMou.geJuNotes[0],
            yZhouMou.geJuNotes[0].endsWith(
                "本局：日元弱而犹有力之生扶——月支申（生扶、净受伤2次（犹可用））；无力之生扶：月干壬（受伤（为坐支或邻干所克合冲））；" +
                    "弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"
            ),
        )
        assertEquals(listOf("己克壬·力小（异性相克力小）"), yZhouMou.ganGuanXi[0].actions) // 「月干壬水一次受伤」
        assertEquals(listOf("月支申生月干壬——申金生壬水，月支申金被月干壬水化泄"), yZhouMou.huaNotes) // 「得坐下申金生」
        // 「戌土脆金又克水启了双重作用」——「日支戌土克月支申金·力大（同性相克力大）——未戌土之中藏火，克金」「日支戌土克日干壬水·力大（同性）」✓；
        //   「未土脆金为火」——「年支未土克月支申金·力小（异性相克力小）——未戌土之中藏火，克金」✓；「此命火旺克申金印星」——克金之注（第六章·7）；
        //   「婚姻必不顺」「必会因财或女人出官司」——吉凶与应事，不判
        assertEquals("日支戌土克月支申金·力大（同性相克力大）——未戌土之中藏火，克金", yZhouMou.zhiYong.first { it.pair == "日支戌—月支申" }.text)
        assertEquals("年支未土克月支申金·力小（异性相克力小）——未戌土之中藏火，克金", yZhouMou.zhiYong.first { it.pair == "年支未—月支申" }.text)
        assertEquals("日支戌土克日干壬水·力大（同性）——地支作用天干，日干壬减力", yZhouMou.tongZhuNotes[0])
        // 「时支午火财星又生日支戌土官星」——称异：引擎作「午戌合绊（墓地半合·合化火）——日支戌增力、时支午减力」（师以生言之）；午本气丁于壬为正财（师称偏财——称异）、
        //   戌本气戊为七杀（师称官星——通称）；**六亲取法之注（配偶）**——「男命：妻——正财为妻：时支午（忌神；……受制1次……）；妾、情人——偏财：时干丙（忌神；……）」
        //   ——身弱格：财为忌神（师「因财或女人出官司」同向）
        assertEquals(
            "午戌合绊（墓地半合·合化火）——日支戌增力、时支午减力〔第十章·二：相合为双方均受伤，时支午旺受伤力轻、日支戌弱受伤力重〕",
            yZhouMou.zhiYong.first { it.pair == "日支戌—时支午" }.text,
        )
        assertEquals("正财", tenGodOfBranch(zhouMou.dayPillar.stem, zhouMou.hourPillar.branch).chinese) // 「午火偏财」——称异：午本气丁为正财
        assertEquals("七杀", tenGodOfBranch(zhouMou.dayPillar.stem, zhouMou.dayPillar.branch).chinese) // 「日支戌土官星」——戌本气戊为七杀（通称）
        assertTrue(
            yZhouMou.liuQinNotes[4],
            yZhouMou.liuQinNotes[4].contains(
                "男命：妻——正财为妻：时支午（忌神；地支主内——内部环境；受制1次；季令处囚之地）；妾、情人——偏财：时干丙（忌神；天干主外——外部环境；为日干壬所克；季令处囚之地）；"
            ),
        )
        // 「庚午大运，己卯年。卯木合绊日支戌土生时支午火，戌土被绊不泄午火」——庚午运 1994–2003（运支午即命局时支午——来到大运上）；1999
        //   「流年支卯合命局日支戌（卯戌合绊·六合·合化火）——两方均减力」「流年支卯生命局时支午·木生火」✓；「午火偏财无制又逢生此年丧父」——应事，不判；
        //   流年干己即命局年干己（来到流年上）、并克月干壬、日干壬——师未言
        // 「庚午大运，辛巳年。巳火财星合绊申金大凶」——2001「流年支巳合命局月支申（巳申合绊·六合·合化水）——两方均减力」✓；「巳火同时也能绊住午火与未土」——
        //   「流年支巳与命局年支未、时支午成三会南方火局——……以互绊论」✓（并与运支午、年支未成三会）；流年干辛合命局时干丙——师未言；
        //   「大凶」「出官司耗财」「虽有官司却未入狱，只是耗财」——吉凶与应事，不判
        val gengWu = yZhouMou.yuns.single { it.yunName.startsWith("庚午") }
        assertEquals("1994-2003", gengWu.yearRange)
        assertTrue(
            "${gengWu.laiYunNote}",
            gengWu.laiYunNote.startsWith("命局之干支来到大运上（第十章三节四）：运干庚不在命局、支午即命局时支午"),
        )
        assertTrue(
            "${gengWu.liuNianZhiNotes}",
            gengWu.liuNianZhiNotes.containsAll(
                listOf(
                    "1999己卯：流年支卯合命局日支戌（卯戌合绊·六合·合化火）——两方均减力",
                    "2001辛巳：流年支巳合命局月支申（巳申合绊·六合·合化水）——两方均减力",
                    "2001辛巳：流年支巳与命局年支未、时支午成三会南方火局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论",
                ),
            ),
        )
        assertTrue("${gengWu.liuNianZhiShengKeNotes}", gengWu.liuNianZhiShengKeNotes.contains("1999己卯：流年支卯生命局时支午·木生火"))
        assertTrue("${gengWu.liuNianDuiYunNotes}", gengWu.liuNianDuiYunNotes.contains("1999己卯：流年支卯生运支午·木生火"))
        assertTrue("${gengWu.liuNianLaiYunNotes}", gengWu.liuNianLaiYunNotes.contains("1999己卯：命局之干支来到流年上——流年干己即命局年干己、支卯不在命局"))
        assertTrue(
            "${gengWu.liuNianNotes}",
            gengWu.liuNianNotes.contains("2001辛巳：流年干辛合命局时干丙（丙辛合化水）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        run {
            val old = YongShenCalculator.analyze(zhouMou)
            val strength = StrengthEngine.analyze(zhouMou)
            val teShu = TeShuGeJuCalculator.analyze(zhouMou)
            val jb = JinBiaoCalculator.analyze(zhouMou, null, Gender.MALE)
            println("[云博第十一章三节七·婚姻不顺例 3）海伦周某] ${zhouMou.birthDateTime} ${zhouMou.fullBazi}｜云博：${yZhouMou.wangShuai}｜${yZhouMou.geJu}｜${yZhouMou.xunKongNote}")
            println(
                "[云博第十一章三节七·婚姻不顺例 3）海伦周某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 八、克妻二婚例 绥凌张某 乙巳 癸未 癸未 丙辰（**同盘重出第二次**，2026-12-30 到；讲义题「八、克妻二婚例」「绥凌张某」——「八」之目自此开讲；
        //   ＝第十章四节·（十五）特殊的命局 又例（2026-12-28 到）；未附生辰——乙巳年未月之癸未日丙辰时见于 1965-07-28、2025-07-13（皆辰时；1905 之未月无此日），
        //   据「上中学」取 1965；「其妻」「命主会有二婚命」——男命；同前锚 1965-07-28 辰时，乾造。**旺衰、格局皆合**（读数同前，核对数不另计）：
        //   「癸水日元生于未月弱，月令癸水无根又受制，辰土虽为湿土却不为癸水之根，癸水日元从弱。辰土偏官晦丙火正财为凶，辰土又不受制，断其妻结婚之前受过男人污辱。
        //   未土坐下克身此人为老板命。实际此人之妻在上中学时被男人污辱。我断此人之妻会亡于己前，命主会有二婚命。」）
        val zhangKeQi = chartOf(s("乙"), b("巳"), s("癸"), b("未"), s("癸"), b("未"), s("丙"), b("辰"), fromYear = 1965, toYear = 1966)
        val dyZhangKeQi = DaYunCalculator.compute(zhangKeQi, Gender.MALE)
        val yZhangKeQi = YunBoCalculator.analyze(zhangKeQi, dyZhangKeQi, Gender.MALE)
        assertEquals("1965-07-28T07:00", zhangKeQi.birthDateTime.toString()) // 辰时
        assertEquals("出生后 6 年 10 个月 13 天起运", dyZhangKeQi.qiYunText)
        assertEquals(listOf("壬午运", "辛巳运", "庚辰运", "己卯运", "戊寅运"), yZhangKeQi.yuns.take(5).map { it.yunName }) // 逆排——乙（阴年）生男（讲义未列大运）
        assertEquals("日柱癸未属甲戌旬——旬空申酉", yZhangKeQi.xunKongNote) // 「（申酉空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yZhangKeQi.kongWangNotes)
        assertEquals(listOf("食神", "比肩", "正财"), listOf("乙", "癸", "丙").map { tenGodOfStem(zhangKeQi.dayPillar.stem, s(it)).chinese }) // 「食 比 日元 财」
        // 「癸水日元生于未月弱」——身弱✓；「月令癸水无根又受制」——「月令」当作「月干」（月支为未；同三节续例 绥凌石某）：月干癸虚浮无根（坐下未不比不生）、
        //   为坐下月支未所克、泄于年干乙✓
        assertEquals("身弱", yZhangKeQi.wangShuai)
        assertTrue(
            yZhangKeQi.wangShuaiNote,
            yZhangKeQi.wangShuaiNote.startsWith("第七章·一：月令为命局干支旺衰之主宰——癸水生未月，令为日主之官杀，以弱论") && yZhangKeQi.wangShuaiNote.endsWith("：日主弱"),
        )
        assertEquals(
            listOf("月支未土克月干癸水·力大（同性）——地支作用天干，月干癸减力", "日支未土克日干癸水·力大（同性）——地支作用天干，日干癸减力"),
            yZhangKeQi.tongZhuNotes,
        ) // 「月干癸水……受制」「未土坐下克身」
        assertEquals(listOf("月干癸生年干乙——癸水生乙木，月干癸水被年干乙木化泄"), yZhangKeQi.ganHuaNotes)
        // 「辰土虽为湿土却不为癸水之根」「癸水日元从弱」「（从弱格）」——格局合（同前锚）：时支辰为官杀、不入生扶（辰丑之于壬癸水唯日支论通根身库——2026-12-28 收窄；
        //   今师明文「辰土虽为湿土却不为癸水之根」——他位之辰于壬癸日主不为根），月干癸虚浮无根——从弱格·从官杀
        assertEquals("从弱格·从官杀", yZhangKeQi.geJu)
        assertTrue(
            yZhangKeQi.geJuNotes[0],
            yZhangKeQi.geJuNotes[0].endsWith("本局：日元弱而无有力之生扶——月干癸（虚浮无根（坐下未不比不生））；克泄耗：从官杀（官杀）3字、从财（财）2字、从食伤（食伤）1字——从其旺者：从弱格·从官杀。"),
        )
        assertEquals("印枭·比劫（扶持日元）：月干癸（比肩）", yZhangKeQi.yongShenNotes[1]) // 生扶之列无时支辰——「不为癸水之根」
        assertEquals("正官", tenGodOfBranch(zhangKeQi.dayPillar.stem, zhangKeQi.hourPillar.branch).chinese) // 「辰土偏官」——称异：辰本气戊为正官
        // 「辰土偏官晦丙火正财为凶」——时干丙正财✓；「晦」——时干丙坐时支辰，丙火被坐下辰土晦伤✓（前见〔四节·（十五）又例〕曰「重克」，今曰「晦」——与引擎同）；
        //   「为凶」——吉凶不判
        assertEquals("正财", tenGodOfStem(zhangKeQi.dayPillar.stem, zhangKeQi.hourPillar.stem).chinese) // 「丙火正财」
        assertTrue(
            "${yZhangKeQi.huaNotes}",
            yZhangKeQi.huaNotes.contains("时干丙坐时支辰——丙火生辰土，辰丑土之中藏水、泄火（晦火），丙火被坐下辰土晦伤"),
        )
        // 「辰土又不受制」——**称异**：引擎依第二章·8「辰未论刑」记日支未—时支辰相刑、时支辰受伤一次；师曰不受制（第七章例五「辰土在局中不受制」——年支未、月支辰相邻，
        //   同此）——待师示，判法不改
        assertEquals("辰未相刑——两方受伤", yZhangKeQi.zhiYong.first { it.pair == "日支未—时支辰" }.text)
        assertEquals(1, yZhangKeQi.zhiLiDu[3].zhi) // 时支辰受制一次（相刑）
        // 「丙火为妻」「晦丙火正财」——**六亲取法之注（配偶）**：妻星（正财）年支巳、时干丙并见（引擎并列），师独举时干丙（一节四之例1「偏财四字师独举日支辰」同）；
        //   从弱格：财官为用神——「时干丙（用神；……泄于坐下时支辰、为日干癸所克……）」；「妾、情人——偏财：局中无」
        assertTrue(
            yZhangKeQi.liuQinNotes[4],
            yZhangKeQi.liuQinNotes[4].contains(
                "男命：妻——正财为妻：年支巳（用神；地支主内——内部环境；得生1次；季令处休之地）、时干丙（用神；天干主外——外部环境；泄于坐下时支辰、为日干癸所克；季令处休之地）；妾、情人——偏财：局中无；",
            ),
        )
        // 「断其妻结婚之前受过男人污辱」「此人为老板命」「此人之妻会亡于己前」「命主会有二婚命」——取象、吉凶与应事，不判
        run {
            val old = YongShenCalculator.analyze(zhangKeQi)
            val strength = StrengthEngine.analyze(zhangKeQi)
            val teShu = TeShuGeJuCalculator.analyze(zhangKeQi)
            val jb = JinBiaoCalculator.analyze(zhangKeQi, null, Gender.MALE)
            println("[云博第十一章三节八·克妻二婚例 绥凌张某] ${zhangKeQi.birthDateTime} ${zhangKeQi.fullBazi}｜云博：${yZhangKeQi.wangShuai}｜${yZhangKeQi.geJu}｜${yZhangKeQi.xunKongNote}")
            println(
                "[云博第十一章三节八·克妻二婚例 绥凌张某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 八、克妻二婚例 续例 绥化刘某 辛亥 己亥 戊午 癸丑（**新盘**，2026-12-30 到；讲义未标题序——承「八、克妻二婚例」，题「绥化刘某」；
        //   未附生辰——「妻子离婚后再嫁」「此年又再婚」（男命以正财为妻）、大运「戊戌 丁酉 丙申 乙未 甲午」逆排，辛（阴年）逆排为男——乾造；
        //   辛亥年亥月之戊午日癸丑时见于 1971-11-29、2031-11-14，皆丑时（1911 之亥月无戊午日）；唯 1971 生者之乾造运年合「丁酉大运，丙子年」「丁酉大运，丁丑年」
        //   「丙申大运，辛巳年」（丁酉运 1988–1997 含丙子年 1996、丁丑年 1997；丙申运 1998–2007 含辛巳年 2001）——取 1971-11-29 丑时，生年请师核。
        //   **旺衰、格局皆合**：「时支丑土空亡，日支午火一次受伤可生日元戊土，戊土日元弱，取印比为用。时干癸水正财为妻，癸水生在亥月旺又合日元戊土，婚姻必不吉。
        //   己土劫财克亥水帮身，己土与亥水为偏配，妻子离婚后再嫁，二婚之妻也为离婚之人。丁酉大运，丙子年，丙火合绊辛金大吉，辛金受伤不泄己土，
        //   己土无伤克亥水正财有力，另外亥子丑三会绊大吉，局中财星被制，此年结婚。丁酉大运，丁丑年，丑土填实，癸水有根合身有力，财星为忌，此年又离婚。
        //   丙申大运，辛巳年，丙火合绊辛金，巳火冲亥水大吉，亥水财星受制，此年又再婚。」）
        val suiHuaLiu = chartOf(s("辛"), b("亥"), s("己"), b("亥"), s("戊"), b("午"), s("癸"), b("丑"), fromYear = 1971, toYear = 1971)
        val dySuiHuaLiu = DaYunCalculator.compute(suiHuaLiu, Gender.MALE)
        val ySuiHuaLiu = YunBoCalculator.analyze(suiHuaLiu, dySuiHuaLiu, Gender.MALE)
        assertEquals("1971-11-29T01:00", suiHuaLiu.birthDateTime.toString()) // 丑时
        assertEquals("出生后 6 年 10 个月 15 天起运", dySuiHuaLiu.qiYunText)
        assertEquals(
            listOf("戊戌运1978-1987", "丁酉运1988-1997", "丙申运1998-2007", "乙未运2008-2017", "甲午运2018-2027"),
            ySuiHuaLiu.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 逆排——辛（阴年）生男；与讲义所列之序合
        assertEquals(listOf("伤官", "劫财", "正财"), listOf("辛", "己", "癸").map { tenGodOfStem(suiHuaLiu.dayPillar.stem, s(it)).chinese }) // 「伤 劫 日元 财」
        assertEquals(
            listOf("比肩", "正印", "偏印", "正官", "七杀"),
            listOf("戊", "丁", "丙", "乙", "甲").map { tenGodOfStem(suiHuaLiu.dayPillar.stem, s(it)).chinese },
        ) // 大运「比 印 枭 官 杀」——运干之十神
        assertEquals("日柱戊午属甲寅旬——旬空子丑（局中时支丑空亡）", ySuiHuaLiu.xunKongNote) // 「（子丑空）」「时支丑土空亡」
        assertEquals(2, ySuiHuaLiu.kongWangNotes.size)
        assertTrue("${ySuiHuaLiu.kongWangNotes}", ySuiHuaLiu.kongWangNotes[0].startsWith("时支丑空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）"))
        // 「日支午火一次受伤可生日元戊土」——日支午（正印）唯受月支亥一次克；时支丑泄日支午（晦火）——时支丑空亡，不计；「日支午生日干戊」✓；
        //   「戊土日元弱」「取印比为用」「（身弱用印比）」——**旺衰合、格局合**：身弱·身弱格（扶抑）
        assertEquals("身弱", ySuiHuaLiu.wangShuai)
        assertTrue(
            ySuiHuaLiu.wangShuaiNote,
            ySuiHuaLiu.wangShuaiNote.startsWith("第七章·一：月令为命局干支旺衰之主宰——戊土生亥月，令为日主之财，以弱论") && ySuiHuaLiu.wangShuaiNote.endsWith("：日主弱"),
        )
        assertEquals("正印", tenGodOfBranch(suiHuaLiu.dayPillar.stem, suiHuaLiu.dayPillar.branch).chinese) // 日支午
        assertEquals("月支亥水克日支午火·力小（异性相克力小）", ySuiHuaLiu.zhiYong.first { it.pair == "月支亥—日支午" }.text)
        assertTrue(
            "${ySuiHuaLiu.zhiYong}",
            ySuiHuaLiu.zhiYong.first { it.pair == "日支午—时支丑" }.let {
                it.text.startsWith("时支丑泄日支午——辰丑土之中藏水，不克水、泄火（晦火），午火减力——然时支丑空亡（等于没有，分析旺衰时不予考虑") && it.effects.isEmpty()
            },
        )
        assertEquals(1, ySuiHuaLiu.zhiLiDu[2].zhi) // 日支午受制一次
        assertEquals("身弱格（扶抑）", ySuiHuaLiu.geJu)
        assertTrue(
            ySuiHuaLiu.geJuNotes[0],
            ySuiHuaLiu.geJuNotes[0].endsWith(
                "本局：日元弱而犹有力之生扶——日支午（生扶、净受伤1次（犹可用））；无力之生扶：月干己（虚浮无根（坐下亥不比不生））；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。",
            ),
        )
        assertTrue("${ySuiHuaLiu.huaNotes}", ySuiHuaLiu.huaNotes.contains("日支午生日干戊——午火生戊土，日支午火被日干戊土化泄"))
        assertEquals("印枭·比劫（扶持日元）：月干己（劫财）、日支午（正印）", ySuiHuaLiu.yongShenNotes[1])
        // 「时干癸水正财为妻」——癸于戊为正财✓；「癸水生在亥月旺又合日元戊土」——时干癸季令处旺之地；日干戊—时干癸戊癸相合（互绊）✓；「婚姻必不吉」——吉凶不判；
        //   **六亲取法之注（配偶）**：「男命：妻——正财为妻：时干癸（忌神；……与日干戊相合（互绊）、为日干戊所克；季令处旺之地）」——身弱格：财为忌神（师后文「财星为忌」同向）
        assertEquals("正财", tenGodOfStem(suiHuaLiu.dayPillar.stem, suiHuaLiu.hourPillar.stem).chinese) // 「时干癸水正财」
        assertTrue(
            "${ySuiHuaLiu.ganGuanXi}",
            ySuiHuaLiu.ganGuanXi.any { it.pair == "戊（日干）—癸（时干）" && "戊癸相合·合化火（五十之合）——命局相邻二干不以化论，相合为互绊" in it.actions },
        )
        assertTrue(
            ySuiHuaLiu.liuQinNotes[4],
            ySuiHuaLiu.liuQinNotes[4].contains(
                "男命：妻——正财为妻：时干癸（忌神；天干主外——外部环境；与日干戊相合（互绊）、为日干戊所克；季令处旺之地）；" +
                    "妾、情人——偏财：年支亥（忌神；地支主内——内部环境；得生1次；季令处旺之地）、月支亥（忌神；地支主内——内部环境；受制1次；季令处旺之地）；",
            ),
        )
        // 「己土劫财克亥水帮身」——「月干己土克月支亥水·力大（同性）——天干作用地支，月支亥减力」✓（称异：师以己为帮身之用，引擎以月干己虚浮无根为无力之生扶——日支午一字已足）；
        //   「己土与亥水为偏配」——六亲之「配」四见（法未授，不判）；「亥水正财」——称异：亥本气壬于戊为偏财
        assertEquals(
            listOf("月干己土克月支亥水·力大（同性）——天干作用地支，月支亥减力", "时支丑土不克时干癸水——辰丑土之中藏水，不克水（第六章·5）"),
            ySuiHuaLiu.tongZhuNotes,
        )
        assertEquals("偏财", tenGodOfBranch(suiHuaLiu.dayPillar.stem, suiHuaLiu.monthPillar.branch).chinese) // 「亥水正财」——称异
        assertEquals(listOf("月干己生年干辛——己土生辛金，月干己土被年干辛金化泄"), ySuiHuaLiu.ganHuaNotes) // 「辛金……泄己土」
        // 「丁酉大运，丙子年，丙火合绊辛金大吉，辛金受伤不泄己土」——丁酉运 1988–1997；1996「流年干丙合命局年干辛（丙辛合化水）」✓；「己土无伤克亥水正财有力」——月干己克月支亥（命局之条）；
        //   「亥子丑三会绊大吉，局中财星被制」——「流年支子与命局年支亥、时支丑成三会北方水局」——年支亥、月支亥同字，各成一组（引擎原唯列年支——2026-12-30 修）；
        //   时支丑空亡逢流年子合而填实；「大吉」「此年结婚」——吉凶与应事，不判
        val dingYou = ySuiHuaLiu.yuns.single { it.yunName.startsWith("丁酉") }
        assertEquals("1988-1997", dingYou.yearRange)
        assertEquals("运干丁冲命局时干癸：丁癸相冲——相冲双方均减力，旺者减力小，弱者减力大（丁之火力弱，减力大）", dingYou.chongNote) // 师未言
        assertTrue("${dingYou.liuNianNotes}", dingYou.liuNianNotes.contains("1996丙子：流年干丙合命局年干辛（丙辛合化水）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        assertTrue(
            "${dingYou.liuNianGanNotes}",
            dingYou.liuNianGanNotes.containsAll(
                listOf("1996丙子：流年干丙克年干辛·力小（异性相克力小）", "1996丙子：流年干丙生月干己·力小（异性相生力小）", "1996丙子：流年干丙生日干戊·力大（同性相生力大）"),
            ),
        )
        assertTrue(
            "${dingYou.liuNianZhiNotes}",
            dingYou.liuNianZhiNotes.containsAll(
                listOf(
                    "1996丙子：流年支子冲命局日支午（子午相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
                    "1996丙子：流年支子与命局年支亥、时支丑成三会北方水局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论",
                    "1996丙子：流年支子与命局月支亥、时支丑成三会北方水局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论",
                ),
            ),
        )
        //   同字之支自此处理一律：月支亥既入三会，则依「合先于……刑先生克」之序不再列「流年支子帮命局月支亥」（年支亥原即如此；全量对照见 fix 之说明）
        assertTrue("${dingYou.liuNianZhiShengKeNotes}", dingYou.liuNianZhiShengKeNotes.none { it.startsWith("1996丙子：流年支子帮命局月支亥") })
        assertTrue(
            "${dingYou.tianShiNotes}",
            dingYou.tianShiNotes.contains("1996丙子：流年支子合命局时支丑（子丑合绊（六合））——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"),
        )
        // 「丁酉大运，丁丑年，丑土填实，癸水有根合身有力，财星为忌，此年又离婚」——1997 丁丑：流年支丑即命局时支丑——空亡填实✓；「癸水有根」——时支丑藏干癸（填实后为根）；
        //   「合身」——命局戊癸合；「财星为忌」——身弱格✓；流年干丁冲命局时干癸——师未言；「此年又离婚」——应事，不判
        assertTrue(
            "${dingYou.tianShiNotes}",
            dingYou.tianShiNotes.contains("1997丁丑：流年支丑即命局时支丑——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"),
        )
        assertTrue("${dingYou.liuNianLaiYunNotes}", dingYou.liuNianLaiYunNotes.contains("1997丁丑：命局之干支来到流年上——流年干丁不在命局、支丑即命局时支丑"))
        assertTrue("${dingYou.liuNianNotes}", dingYou.liuNianNotes.contains("1997丁丑：流年干丁冲命局时干癸：丁癸相冲——相冲双方均减力，旺者减力小，弱者减力大（丁之火力弱，减力大）"))
        assertTrue("${dingYou.liuNianZhiShengKeNotes}", dingYou.liuNianZhiShengKeNotes.contains("1997丁丑：流年支丑泄命局日支午——辰丑土之中藏水，不克水、泄火（晦火）"))
        // 「丙申大运，辛巳年，丙火合绊辛金，巳火冲亥水大吉，亥水财星受制，此年又再婚」——丙申运 1998–2007：「运干丙合命局年干辛（丙辛合化水）」✓；
        //   2001 辛巳「流年支巳冲命局年支亥」「流年支巳冲命局月支亥」✓；「大吉」「此年又再婚」——吉凶与应事，不判
        val bingShen = ySuiHuaLiu.yuns.single { it.yunName.startsWith("丙申") }
        assertEquals("1998-2007", bingShen.yearRange)
        assertEquals("运干丙合命局年干辛（丙辛合化水）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", bingShen.heNote)
        assertTrue(
            "${bingShen.liuNianZhiNotes}",
            bingShen.liuNianZhiNotes.containsAll(
                listOf(
                    "2001辛巳：流年支巳冲命局年支亥（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
                    "2001辛巳：流年支巳冲命局月支亥（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
                ),
            ),
        )
        run {
            val old = YongShenCalculator.analyze(suiHuaLiu)
            val strength = StrengthEngine.analyze(suiHuaLiu)
            val teShu = TeShuGeJuCalculator.analyze(suiHuaLiu)
            val jb = JinBiaoCalculator.analyze(suiHuaLiu, null, Gender.MALE)
            println("[云博第十一章三节八·克妻二婚例 续例 绥化刘某] ${suiHuaLiu.birthDateTime} ${suiHuaLiu.fullBazi}｜云博：${ySuiHuaLiu.wangShuai}｜${ySuiHuaLiu.geJu}｜${ySuiHuaLiu.xunKongNote}")
            println(
                "[云博第十一章三节八·克妻二婚例 续例 绥化刘某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 九、丧妻例 税务杨某 乙巳 己丑 庚辰 丙子（**新盘**，2026-12-30 到；讲义题「九、丧妻例」「税务杨某」——「九」之目自此开讲；
        //   未附生辰——「早丧妻之命」「此年丧妻」（男命以财为妻）、大运「戊子 丁亥 丙戌 乙酉 甲申」逆排，乙（阴年）逆排为男——乾造；
        //   乙巳年丑月之庚辰日丙子时见于 1906-02-05、1966-01-21，皆零时（丑月〔小寒至立春〕在公历次年）；庚辰年与乙酉运——1906 生者乙酉运自 1945-11-29 起、
        //   庚辰年 1940 全在丙戌运，不合；1966 生者起运 1971-01-05、乙酉运自 2001-01-05 起，庚辰年之末月（2001-01-05 至立春）已在乙酉运（引擎以整年系于丙戌运 1991–2000）
        //   ——取近世 1966-01-21 零时，生年请师核。**旺衰、格局皆合**：
        //   「庚金日元生于丑月不旺，但坐下辰土及月干己土生身，时干丙火克身，时支子水合日支辰土。庚金日元弱，取印比为用。乙木财星克月干己土未启好作用必婚姻不美，
        //   年支巳火被月支丑土重伤无力泄乙木财星，乙木财星在局中无制属早丧妻之命。此命不富，丙火官星克身为忌无工作。
        //   乙酉大运，庚辰年，乙木财星合绊日元庚金大凶，此年丧妻。」）
        val shuiWuYang = chartOf(s("乙"), b("巳"), s("己"), b("丑"), s("庚"), b("辰"), s("丙"), b("子"), fromYear = 1965, toYear = 1966)
        val dyShuiWuYang = DaYunCalculator.compute(shuiWuYang, Gender.MALE)
        val yShuiWuYang = YunBoCalculator.analyze(shuiWuYang, dyShuiWuYang, Gender.MALE)
        assertEquals("1966-01-21T00:00", shuiWuYang.birthDateTime.toString()) // 零时——早子时
        assertEquals("出生后 4 年 11 个月 15 天起运", dyShuiWuYang.qiYunText)
        assertEquals("1971-01-05T00:00", dyShuiWuYang.startDate.toString()) // 乙酉运自 2001-01-05 起
        assertEquals(
            listOf("戊子运1971-1980", "丁亥运1981-1990", "丙戌运1991-2000", "乙酉运2001-2010", "甲申运2011-2020"),
            yShuiWuYang.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 逆排——乙（阴年）生男；与讲义所列之序合
        assertEquals(listOf("正财", "正印", "七杀"), listOf("乙", "己", "丙").map { tenGodOfStem(shuiWuYang.dayPillar.stem, s(it)).chinese }) // 「财 印 日元 杀」
        assertEquals(
            listOf("偏印", "正官", "七杀", "正财", "偏财"),
            listOf("戊", "丁", "丙", "乙", "甲").map { tenGodOfStem(shuiWuYang.dayPillar.stem, s(it)).chinese },
        ) // 大运「枭 官 杀 财 才」——运干之十神
        assertEquals("日柱庚辰属甲戌旬——旬空申酉", yShuiWuYang.xunKongNote) // 「（申酉空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yShuiWuYang.kongWangNotes)
        // 「庚金日元生于丑月不旺」——身弱✓（阳干生于墓月皆以弱论）；「坐下辰土……生身」——「日支辰生日干庚——辰土生庚金」✓；「月干己土生身」——
        //   「月干己生日干庚——己土生庚金，月干己土被日干庚金化泄」✓（称异：引擎以月干己坐丑无根〔第六章·4 辰丑土不帮扶戊己土〕为无力之生扶，师以己生身——
        //   同三节八续例 绥化刘某「己土劫财克亥水帮身」；结局同）；「时干丙火克身」——「丙克庚·力大（同性相克力大）」✓；「时支子水合日支辰土」——
        //   「子辰合绊（墓地半合·合化水）——两方均减力」✓
        assertEquals("身弱", yShuiWuYang.wangShuai)
        assertEquals(
            "阳干生于墓月皆以弱论——庚金生丑月（金之墓），月令为墓说明此干的状态为弱：日主弱",
            yShuiWuYang.wangShuaiNote,
        )
        assertEquals(listOf("日支辰生日干庚——辰土生庚金，日支辰土被日干庚金化泄"), yShuiWuYang.huaNotes.drop(1))
        assertEquals(listOf("月干己生日干庚——己土生庚金，月干己土被日干庚金化泄"), yShuiWuYang.ganHuaNotes)
        assertEquals("正印", tenGodOfBranch(shuiWuYang.dayPillar.stem, shuiWuYang.monthPillar.branch).chinese) // 月支丑——庚金之印
        assertEquals("偏印", tenGodOfBranch(shuiWuYang.dayPillar.stem, shuiWuYang.dayPillar.branch).chinese) // 日支辰
        assertTrue(
            "${yShuiWuYang.ganGuanXi}",
            yShuiWuYang.ganGuanXi.any { it.pair == "庚（日干）—丙（时干）" && it.actions == listOf("丙克庚·力大（同性相克力大）") },
        )
        assertEquals(
            "子辰合绊（墓地半合·合化水）——两方均减力〔第十章·二：相合为双方均受伤，日支辰旺受伤力轻、时支子弱受伤力重〕",
            yShuiWuYang.zhiYong.first { it.pair == "日支辰—时支子" }.text,
        )
        assertEquals(listOf("时支子水克时干丙火·力大（同性）——地支作用天干，时干丙减力"), yShuiWuYang.tongZhuNotes) // 师未言
        // 「庚金日元弱，取印比为用」「（身弱格）」——**旺衰合、格局合**：身弱格（扶抑）——月支丑（生扶、无伤）、日支辰（一次受伤犹可用）
        assertEquals("身弱格（扶抑）", yShuiWuYang.geJu)
        assertTrue(
            yShuiWuYang.geJuNotes[0],
            yShuiWuYang.geJuNotes[0].endsWith(
                "本局：日元弱而犹有力之生扶——月支丑（生扶、无伤）、日支辰（生扶、净受伤1次（犹可用））；无力之生扶：月干己（虚浮无根（坐下丑不比不生））；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。",
            ),
        )
        assertEquals("印枭·比劫（扶持日元）：月干己（正印）、月支丑（正印）、日支辰（偏印）", yShuiWuYang.yongShenNotes[1])
        assertEquals(0, yShuiWuYang.zhiLiDu[1].zhi + yShuiWuYang.zhiLiDu[1].xie) // 月支丑无伤
        // 「乙木财星克月干己土未启好作用必婚姻不美」——「乙克己，土旺反克乙·力大（同性相克力大）」（称异：引擎并言「土旺反克乙」——土当令，第一章五行反克）；
        //   「必婚姻不美」——吉凶不判；「年支巳火被月支丑土重伤无力泄乙木财星」——「月支丑泄年支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力」✓；
        //   称异：引擎计一次、且年干乙生年支巳得生一次（相抵），并记「年干乙坐年支巳——乙木生巳火，乙木被坐下巳火化泄」；师谓「重伤」「无力泄乙木财星」；
        //   「乙木财星在局中无制」——局中无比劫（金）克年干乙✓（年干乙不与日干庚相邻——无合无克）；「属早丧妻之命」——应事，不判
        assertEquals(
            listOf("乙克己，土旺反克乙·力大（同性相克力大）"),
            yShuiWuYang.ganGuanXi.first { it.pair == "乙（年干）—己（月干）" }.actions,
        )
        assertEquals("月支丑泄年支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", yShuiWuYang.zhiYong.first { it.pair == "年支巳—月支丑" }.text)
        assertEquals("年干乙坐年支巳——乙木生巳火，乙木被坐下巳火化泄", yShuiWuYang.huaNotes[0])
        assertEquals(1, yShuiWuYang.zhiLiDu[0].zhi + yShuiWuYang.zhiLiDu[0].xie) // 年支巳受制一次（被晦）
        assertEquals(1, yShuiWuYang.zhiLiDu[0].zeng) // 得年干乙之生一次
        assertTrue("${yShuiWuYang.queShiNotes}", yShuiWuYang.queShiNotes.contains("局中无比劫（金）：无金克木（财：年干乙）；无金泄土（印枭：月干己、月支丑、日支辰）；无金生水（食伤：时支子）"))
        // 「此命不富」——应事，不判；「丙火官星克身为忌无工作」——时干丙七杀（师称官星——通称）；身弱格：官杀为忌神✓；「无工作」——应事，不判；
        //   **六亲取法之注（配偶）**：「男命：妻——正财为妻：年干乙（忌神；……泄于坐下年支巳、克月干己；季令处囚之地）；妾、情人——偏财：局中无」——
        //   身弱格：财为忌神；母星之注记「正印、偏印并见：二母之相」（月干己、月支丑正印，日支辰偏印）而讲义未言二母——并见即记之又一反例
        assertEquals("七杀", tenGodOfStem(shuiWuYang.dayPillar.stem, shuiWuYang.hourPillar.stem).chinese) // 「丙火官星」——本气论为七杀
        assertTrue(
            yShuiWuYang.liuQinNotes[4],
            yShuiWuYang.liuQinNotes[4].contains("男命：妻——正财为妻：年干乙（忌神；天干主外——外部环境；泄于坐下年支巳、克月干己；季令处囚之地）；妾、情人——偏财：局中无；"),
        )
        assertTrue("${yShuiWuYang.liuQinNotes[2]}", yShuiWuYang.liuQinNotes[2].contains("正印、偏印并见：二母之相"))
        // 「乙酉大运，庚辰年，乙木财星合绊日元庚金大凶，此年丧妻」——乙酉运（整年系 2001–2010，自 2001-01-05 起）：「运干乙合命局日干庚（乙庚合化金）」✓；
        //   运干乙即命局年干乙（来到大运上）；庚辰年 2000 引擎以整年系于丙戌运（1991–2000）——按月日，庚辰年之末月（2001-01-05 至立春）已在乙酉运；
        //   2000「流年干庚合命局年干乙（乙庚合化金）」「流年干庚克年干乙·力小」「流年干庚帮日干庚（同属金）」「流年支辰合命局时支子（子辰合绊·墓地半合·合化水）
        //   ——两方均减力」「命局之干支来到流年上——流年干庚即命局日干庚、支辰即命局日支辰」；「大凶」「此年丧妻」——吉凶与应事，不判
        val yiYouYang = yShuiWuYang.yuns.single { it.yunName.startsWith("乙酉") }
        assertEquals("2001-2010", yiYouYang.yearRange)
        assertEquals("运干乙合命局日干庚（乙庚合化金）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", yiYouYang.heNote)
        assertEquals(
            "命局之干支来到大运上（第十章三节四）：运干乙即命局年干乙、支酉不在命局——运岁干支与大运流年直接作用时，以命局之干支被作用论",
            yiYouYang.laiYunNote,
        )
        assertTrue("${yiYouYang.liuNianNotes}", yiYouYang.liuNianNotes.none { it.startsWith("2000庚辰") }) // 乙酉运之流年自 2001 起
        val bingXuYang = yShuiWuYang.yuns.single { it.yunName.startsWith("丙戌") }
        assertEquals("1991-2000", bingXuYang.yearRange)
        assertTrue(
            "${bingXuYang.liuNianNotes}",
            bingXuYang.liuNianNotes.contains("2000庚辰：流年干庚合命局年干乙（乙庚合化金）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        assertTrue(
            "${bingXuYang.liuNianGanNotes}",
            bingXuYang.liuNianGanNotes.containsAll(
                listOf("2000庚辰：流年干庚克年干乙·力小（异性相克力小）", "2000庚辰：流年干庚帮日干庚（同属金）"),
            ),
        )
        assertTrue(
            "${bingXuYang.liuNianZhiNotes}",
            bingXuYang.liuNianZhiNotes.contains("2000庚辰：流年支辰合命局时支子（子辰合绊·墓地半合·合化水）——两方均减力"),
        )
        assertTrue("${bingXuYang.liuNianLaiYunNotes}", bingXuYang.liuNianLaiYunNotes.contains("2000庚辰：命局之干支来到流年上——流年干庚即命局日干庚、支辰即命局日支辰"))
        run {
            val old = YongShenCalculator.analyze(shuiWuYang)
            val strength = StrengthEngine.analyze(shuiWuYang)
            val teShu = TeShuGeJuCalculator.analyze(shuiWuYang)
            val jb = JinBiaoCalculator.analyze(shuiWuYang, null, Gender.MALE)
            println("[云博第十一章三节九·丧妻例 税务杨某] ${shuiWuYang.birthDateTime} ${shuiWuYang.fullBazi}｜云博：${yShuiWuYang.wangShuai}｜${yShuiWuYang.geJu}｜${yShuiWuYang.xunKongNote}")
            println(
                "[云博第十一章三节九·丧妻例 税务杨某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 十、丧夫例 海伦周某 癸巳 庚申 癸卯 癸丑（**新盘**，2026-12-30 到；讲义题「十、丧夫例」「海伦周某」——「十」之目自此开讲；
        //   未附生辰——「丧夫」「丈夫」（女命以官为夫）、大运「辛酉 壬戌 癸亥 甲子 乙丑」顺排，癸（阴年）顺排为女——坤造；癸巳年申月之癸卯日癸丑时
        //   近世唯 1953-08-20 丑时（2013 年之申月无此盘）——坤造甲子运 1990–1999 含己卯年 1999✓。**旺衰合、格局合（赖新基线——feat de24333）**：
        //   「癸水日元生于申月旺，年支巳火二次受伤无力，日支卯木生于申月弱又被月令申金重伤担不起命局用神之力，癸水日元从强。局中丑土应为癸水日元的官星，
        //   丑土不克日元癸水，夫妻感情好。申金在局中对丑土官星有力，申金为丑土的伤官，此人丈夫为用口才工作之人。实际此人丈夫为学易之人。
        //   丑土官星在局中被日支卯木克伤，卯木被申金克制吉，一但申金受伤卯木无制必克夫。甲子大运，己卯年。子水泄月令申金生日支卯木，
        //   卯木逢生克丑土官星有力，子水又合绊丑土，丑土官星受伤重，此年丧夫。」）
        val haiLunZhou = chartOf(s("癸"), b("巳"), s("庚"), b("申"), s("癸"), b("卯"), s("癸"), b("丑"), fromYear = 1953, toYear = 1953)
        val dyHaiLunZhou = DaYunCalculator.compute(haiLunZhou, Gender.FEMALE)
        val yHaiLunZhou = YunBoCalculator.analyze(haiLunZhou, dyHaiLunZhou, Gender.FEMALE)
        assertEquals("1953-08-20T01:00", haiLunZhou.birthDateTime.toString()) // 丑时
        assertEquals("出生后 6 年 4 个月 29 天起运", dyHaiLunZhou.qiYunText)
        assertEquals("1960-01-18T01:00", dyHaiLunZhou.startDate.toString())
        assertEquals(
            listOf("辛酉运1960-1969", "壬戌运1970-1979", "癸亥运1980-1989", "甲子运1990-1999", "乙丑运2000-2009"),
            yHaiLunZhou.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——癸（阴年）生女；与讲义所列之序合
        // 讲义十神栏「比 枭 日元 比」——月干庚于癸为正印（讲义作「枭」——【疑讹】）；大运「枭 印 比 劫 食」——辛偏印✓、壬劫财（讲义作「印」）、癸比肩✓、
        //   甲伤官（讲义作「劫」）、乙食神✓——【疑讹】
        assertEquals(listOf("比肩", "正印", "比肩"), listOf("癸", "庚", "癸").map { tenGodOfStem(haiLunZhou.dayPillar.stem, s(it)).chinese })
        assertEquals(listOf("偏印", "劫财", "比肩", "伤官", "食神"), listOf("辛", "壬", "癸", "甲", "乙").map { tenGodOfStem(haiLunZhou.dayPillar.stem, s(it)).chinese })
        assertEquals("日柱癸卯属甲午旬——旬空辰巳", yHaiLunZhou.xunKongNote) // 「（辰巳空）」✓
        assertEquals(listOf("年支巳虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"), yHaiLunZhou.kongWangNotes)
        // 「癸水日元生于申月旺」——身旺✓；「年支巳火二次受伤无力」——年支巳受制二次（巳申合绊、年干癸克——同柱干克支）✓；
        //   「日支卯木生于申月弱又被月令申金重伤担不起命局用神之力」——日支卯（食神）季令处死之地、为月支申所克一次、得日干癸之生一次（相抵）——
        //   **新基线「坐下日支为食伤而为月令（月支本位、不空）所克者——重伤，不以伤食为用、亦不碍从强」据此盘而落**（feat de24333；唯施于从强之判；
        //   规则测试见 YunBoCalculatorTest「第十一章三节十 丧夫例 坐下日支为食伤而为月令所克者重伤…」）；「癸水日元从强」「（从强格）」——格局合
        //   （落地前「身旺格（扶抑）」——依「坐下日支为食伤、一次受伤犹可用而不旺于令者碍从强」）
        assertEquals("身旺", yHaiLunZhou.wangShuai)
        assertTrue(
            yHaiLunZhou.wangShuaiNote,
            yHaiLunZhou.wangShuaiNote.startsWith("第七章·二：月令帮扶日元——癸水生申月，令为日主之印枭") && yHaiLunZhou.wangShuaiNote.endsWith("：日主旺"),
        )
        assertEquals("从强格·从比", yHaiLunZhou.geJu)
        assertTrue(
            yHaiLunZhou.geJuNotes[0],
            yHaiLunZhou.geJuNotes[0].endsWith(
                "本局：日元旺，生扶4字（年干癸、月干庚、月支申、时干癸），财官皆无力——年支巳、时支丑；" +
                    "食伤日支卯（受制一次，为月令申所克——重伤，得生不抵（第十一章三节·十 丧夫例「日支卯木生于申月弱又被月令申金重伤担不起命局用神之力」【基线·待师示】））——" +
                    "已担不起用神之力，不以伤食为用（第六章·8 冯玉祥「局中伤食被制已经担不起命局用神之力，己土日元必从旺。从旺用印比」）——从强格·从比。",
            ),
        )
        assertEquals(
            "巳申合绊（六合·合化水）——两方均减力〔第十章·二：相合为双方均受伤，月支申旺受伤力轻、年支巳弱受伤力重〕",
            yHaiLunZhou.zhiYong.first { it.pair == "年支巳—月支申" }.text,
        )
        assertEquals(2, yHaiLunZhou.zhiLiDu[0].zhi) // 年支巳二次受制（巳申合绊、年干癸克）
        assertEquals("月支申金克日支卯木·力小（异性相克力小）", yHaiLunZhou.zhiYong.first { it.pair == "月支申—日支卯" }.text) // 「被月令申金重伤」
        assertEquals(listOf("日支卯 受克（减力）"), yHaiLunZhou.zhiYong.first { it.pair == "月支申—日支卯" }.effects)
        assertEquals("日支卯木克时支丑土·力大（同性相克力大）", yHaiLunZhou.zhiYong.first { it.pair == "日支卯—时支丑" }.text) // 「丑土官星在局中被日支卯木克伤」
        assertEquals(listOf("日干癸坐日支卯——癸水生卯木，癸水被坐下卯木化泄"), yHaiLunZhou.huaNotes)
        assertEquals(listOf("月干庚生年干癸——庚金生癸水，月干庚金被年干癸水化泄", "月干庚生日干癸——庚金生癸水，月干庚金被日干癸水化泄"), yHaiLunZhou.ganHuaNotes)
        // 「局中丑土应为癸水日元的官星」——丑本气己于癸为七杀（偏官——女命「无正官以偏官为夫」）；「丑土不克日元癸水」——「时支丑土不克时干癸水——辰丑土之中藏水，
        //   不克水（第六章·5）」✓；「申金在局中对丑土官星有力」「申金为丑土的伤官，此人丈夫为用口才工作之人。实际此人丈夫为学易之人」——以丑土为中心之变通取象
        //   （月支申与时支丑隔位，引擎无此条），不判；「一但申金受伤卯木无制必克夫」——推断，不判；
        //   **六亲取法之注（配偶）**：「女命：夫——正官：局中无；无正官，偏官（七杀）亦为夫：时支丑（忌神；……受制1次……）」——从强格：官为忌神
        assertEquals("七杀", tenGodOfBranch(haiLunZhou.dayPillar.stem, haiLunZhou.hourPillar.branch).chinese) // 「丑土……官星」——称异：丑本气己为七杀
        assertTrue(yHaiLunZhou.tongZhuNotes.contains("时支丑土不克时干癸水——辰丑土之中藏水，不克水（第六章·5）"))
        assertTrue(
            yHaiLunZhou.liuQinNotes[4],
            yHaiLunZhou.liuQinNotes[4].contains("女命：夫——正官：局中无；无正官，偏官（七杀）亦为夫：时支丑（忌神；地支主内——内部环境；受制1次；季令处休之地）；"),
        )
        // 「甲子大运，己卯年。子水泄月令申金生日支卯木」——甲子运 1990–1999：运支子合月支申（申子合绊——子增力、申减力）；运支子与日支卯——引擎列「子卯」之条
        //   （命局中论生不论刑；运岁作用于命局时可论刑），师以生言之；「卯木逢生克丑土官星有力」——1999 己卯：流年支卯即命局日支卯（来到流年上）、帮日支卯、克时支丑✓；
        //   「子水又合绊丑土」——运支子合命局时支丑（子丑合绊）✓；流年干己克年干癸、日干癸、时干癸·力大，生月干庚，合运干甲；运干甲冲月干庚——师未言；
        //   「丑土官星受伤重，此年丧夫」——应事，不判
        val jiaZi = yHaiLunZhou.yuns.single { it.yunName.startsWith("甲子") }
        assertEquals("1990-1999", jiaZi.yearRange)
        assertEquals("运干甲冲命局月干庚：甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（甲之木力弱，减力大）", jiaZi.chongNote)
        assertTrue(
            "${jiaZi.yunZhiNotes}",
            jiaZi.yunZhiNotes.containsAll(
                listOf(
                    "运支子合命局月支申（申子合绊·生地半合·合化水）——子增力、申减力",
                    "运支子与命局日支卯（子卯）——命局中论生不论刑；运岁作用于命局时可论刑",
                    "运支子合命局时支丑（子丑合绊·六合·合化土）——两方均减力",
                ),
            ),
        )
        assertTrue("${jiaZi.liuNianLaiYunNotes}", jiaZi.liuNianLaiYunNotes.contains("1999己卯：命局之干支来到流年上——流年干己不在命局、支卯即命局日支卯"))
        assertTrue(
            "${jiaZi.liuNianZhiShengKeNotes}",
            jiaZi.liuNianZhiShengKeNotes.containsAll(
                listOf("1999己卯：流年支卯帮命局日支卯（同属木）", "1999己卯：流年支卯克命局时支丑·木克土", "1999己卯：流年支卯被命局月支申所克·金克木"),
            ),
        )
        assertTrue("${jiaZi.liuNianDuiYunNotes}", jiaZi.liuNianDuiYunNotes.contains("1999己卯：流年干己合运干甲（甲己合化土）——运与年之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        run {
            val old = YongShenCalculator.analyze(haiLunZhou)
            val strength = StrengthEngine.analyze(haiLunZhou)
            val teShu = TeShuGeJuCalculator.analyze(haiLunZhou)
            val jb = JinBiaoCalculator.analyze(haiLunZhou, null, Gender.FEMALE)
            println("[云博第十一章三节十·丧夫例 海伦周某] ${haiLunZhou.birthDateTime} ${haiLunZhou.fullBazi}｜云博：${yHaiLunZhou.wangShuai}｜${yHaiLunZhou.geJu}｜${yHaiLunZhou.xunKongNote}")
            println(
                "[云博第十一章三节十·丧夫例 海伦周某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 十、丧夫例 续例 绥凌孙某（坤）乙未 辛巳 庚辰 丙戌（**新盘**，2026-12-30 到；讲义未标题序——承「十、丧夫例」，题「绥凌孙某」；
        //   未附生辰——「丈夫」「丧夫」（女命以官为夫）、大运「壬午 癸未 甲申 乙酉 丙戌」顺排，乙（阴年）顺排为女——坤造；乙未年巳月之庚辰日丙戌时
        //   近世唯 1955-05-19 戌时（2015 年之巳月无此盘）——坤造乙酉运 1991–2000 含辛未年 1991✓。**旺衰、格局皆合**：
        //   「庚金日元生于巳月弱，坐下辰土一次受伤可生日元庚金，庚金日元弱，取印比为用。巳火正官为夫，丙火偏官为偏夫，巳火不克日元庚金，丈夫与自己感情好，
        //   丙火克庚金第二次婚姻不吉。巳火正官被辰土泄吉，丈夫有能力。但辰土被戌土冲伤不吉，辰土受伤重时，巳火无制必丧夫。
        //   乙酉大运，辛未年。乙辛相冲，酉金绊辰有力，辰土为车祸标志，此年丈夫车祸身亡。」）
        val suiLingSun = chartOf(s("乙"), b("未"), s("辛"), b("巳"), s("庚"), b("辰"), s("丙"), b("戌"), fromYear = 1955, toYear = 1955)
        val dySuiLingSun = DaYunCalculator.compute(suiLingSun, Gender.FEMALE)
        val ySuiLingSun = YunBoCalculator.analyze(suiLingSun, dySuiLingSun, Gender.FEMALE)
        assertEquals("1955-05-19T19:00", suiLingSun.birthDateTime.toString()) // 戌时
        assertEquals("出生后 6 年 0 个月 4 天起运", dySuiLingSun.qiYunText)
        assertEquals("1961-05-23T19:00", dySuiLingSun.startDate.toString())
        assertEquals(
            listOf("壬午运1961-1970", "癸未运1971-1980", "甲申运1981-1990", "乙酉运1991-2000", "丙戌运2001-2010"),
            ySuiLingSun.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——乙（阴年）生女；与讲义所列之序合
        assertEquals(listOf("正财", "劫财", "七杀"), listOf("乙", "辛", "丙").map { tenGodOfStem(suiLingSun.dayPillar.stem, s(it)).chinese }) // 「财 劫 日元 杀」
        assertEquals(listOf("食神", "伤官", "偏财", "正财", "七杀"), listOf("壬", "癸", "甲", "乙", "丙").map { tenGodOfStem(suiLingSun.dayPillar.stem, s(it)).chinese }) // 大运「枭 伤 才 财 杀」——壬为食神（讲义「枭」疑讹），余合
        assertEquals("日柱庚辰属甲戌旬——旬空申酉", ySuiLingSun.xunKongNote) // 「（申酉空）」——局中无空亡之支
        assertEquals(emptyList<String>(), ySuiLingSun.kongWangNotes)
        // 「庚金日元生于巳月弱」——身弱✓；「坐下辰土一次受伤可生日元庚金」——日支辰（偏印）为时支戌所冲一次、「日支辰生日干庚——辰土生庚金」✓；
        //   「庚金日元弱，取印比为用」「（身弱用印比）」——**旺衰合、格局合**：身弱格（扶抑）
        assertEquals("身弱", ySuiLingSun.wangShuai)
        assertTrue(
            ySuiLingSun.wangShuaiNote,
            ySuiLingSun.wangShuaiNote.startsWith("第七章·一：月令为命局干支旺衰之主宰——庚金生巳月，令为日主之官杀，本以弱论") &&
                ySuiLingSun.wangShuaiNote.endsWith("：日主弱"),
        )
        assertEquals("偏印", tenGodOfBranch(suiLingSun.dayPillar.stem, suiLingSun.dayPillar.branch).chinese) // 日支辰
        assertEquals("辰戌相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（二者之力均）", ySuiLingSun.zhiYong.first { it.pair == "日支辰—时支戌" }.text) // 「辰土被戌土冲伤」
        assertEquals(listOf("日支辰 减力", "时支戌 减力"), ySuiLingSun.zhiYong.first { it.pair == "日支辰—时支戌" }.effects)
        assertEquals(1, ySuiLingSun.zhiLiDu[2].zhi) // 日支辰受制一次
        assertEquals(listOf("日支辰生日干庚——辰土生庚金，日支辰土被日干庚金化泄", "时干丙坐时支戌——丙火生戌土，丙火被坐下戌土化泄"), ySuiLingSun.huaNotes)
        assertEquals("身弱格（扶抑）", ySuiLingSun.geJu)
        assertTrue(
            ySuiLingSun.geJuNotes[0],
            ySuiLingSun.geJuNotes[0].endsWith(
                "本局：日元弱而犹有力之生扶——日支辰（生扶、净受伤1次（犹可用））；无力之生扶：月干辛（受伤（为坐支或邻干所克合冲））；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。",
            ),
        )
        assertEquals("印枭·比劫（扶持日元）：月干辛（劫财）、日支辰（偏印）", ySuiLingSun.yongShenNotes[1])
        // 「巳火正官为夫，丙火偏官为偏夫」——巳本气丙于庚金为七杀（师称「正官」——称异；女命「无正官以偏官为夫」）；「巳火不克日元庚金」——月支巳与日干非同柱、非相邻支，
        //   引擎无「巳克庚」之条✓（月支巳唯克同柱之月干辛）；「丙火克庚金第二次婚姻不吉」——「丙克庚·力大（同性相克力大）」✓；
        //   **六亲取法之注（配偶）**：「女命：夫——正官：局中无；无正官，偏官（七杀）亦为夫：月支巳（忌神；……）、时干丙（忌神；……泄于坐下时支戌、克日干庚……）」——
        //   身弱格：官杀为忌神；偏夫、情人亦即偏官
        assertEquals("七杀", tenGodOfBranch(suiLingSun.dayPillar.stem, suiLingSun.monthPillar.branch).chinese) // 「巳火正官」——称异：巳本气丙为七杀
        assertEquals("七杀", tenGodOfStem(suiLingSun.dayPillar.stem, suiLingSun.hourPillar.stem).chinese) // 「丙火偏官」✓
        assertTrue(
            "${ySuiLingSun.ganGuanXi}",
            ySuiLingSun.ganGuanXi.any { it.pair == "庚（日干）—丙（时干）" && it.actions == listOf("丙克庚·力大（同性相克力大）") },
        )
        assertEquals(listOf("年干乙木克年支未土·力大（同性）——天干作用地支，年支未减力", "月支巳火克月干辛金·力大（同性）——地支作用天干，月干辛减力"), ySuiLingSun.tongZhuNotes) // 月支巳不克日干庚
        assertTrue(
            ySuiLingSun.liuQinNotes[4],
            ySuiLingSun.liuQinNotes[4].contains(
                "女命：夫——正官：局中无；无正官，偏官（七杀）亦为夫：月支巳（忌神；地支主内——内部环境；受制1次；季令处旺之地）、" +
                    "时干丙（忌神；天干主外——外部环境；泄于坐下时支戌、克日干庚；季令处旺之地）；",
            ),
        )
        // 「巳火正官被辰土泄吉，丈夫有能力」——「日支辰泄月支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力」✓（引擎自晦火一面言之：巳减力、辰不得生）；
        //   「丈夫与自己感情好」「第二次婚姻不吉」「吉」「丈夫有能力」「辰土受伤重时，巳火无制必丧夫」——取象、吉凶与推断，不判
        assertEquals("日支辰泄月支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", ySuiLingSun.zhiYong.first { it.pair == "月支巳—日支辰" }.text)
        assertEquals(listOf("月支巳 减力（被泄晦）"), ySuiLingSun.zhiYong.first { it.pair == "月支巳—日支辰" }.effects)
        // 「乙酉大运，辛未年。乙辛相冲，酉金绊辰有力」——乙酉运 1991–2000：「运干乙冲命局月干辛：乙辛相冲」「运支酉合命局日支辰（辰酉合绊·六合·合化金）——酉增力、辰减力」✓；
        //   运干乙即命局年干乙（来到大运上）、合命局日干庚（乙庚合）；运支酉合月支巳（巳酉合绊），并为年支未、时支戌所克（未戌土之中藏火，克金）——师未言；
        //   1991 辛未：流年干辛即命局月干辛、流年支未即命局年支未（来到流年上）；流年干辛冲年干乙（乙辛相冲）、合时干丙；流年支未刑日支辰（辰未相刑）、
        //   与命局时支戌为未戌（有时论刑、有时论帮扶）、泄月支巳、克运支酉——师未言；「辰土为车祸标志，此年丈夫车祸身亡」——取象与应事，不判
        val yiYouSun = ySuiLingSun.yuns.single { it.yunName.startsWith("乙酉") }
        assertEquals("1991-2000", yiYouSun.yearRange)
        assertEquals("运干乙冲命局月干辛：乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大（乙之木力弱，减力大）", yiYouSun.chongNote) // 「乙辛相冲」
        assertEquals("运干乙合命局日干庚（乙庚合化金）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", yiYouSun.heNote) // 师未言
        assertTrue(
            "${yiYouSun.yunZhiNotes}",
            yiYouSun.yunZhiNotes.containsAll(
                listOf(
                    "运支酉合命局月支巳（巳酉合绊·生地半合·合化金）——两方均减力",
                    "运支酉合命局日支辰（辰酉合绊·六合·合化金）——酉增力、辰减力",
                ),
            ),
        )
        assertEquals(
            listOf("运支酉被命局年支未所克——未戌土之中藏火，克金", "运支酉被命局时支戌所克——未戌土之中藏火，克金"),
            yiYouSun.yunZhiShengKeNotes,
        ) // 运支酉受制——师未言（师曰「酉金绊辰有力」）
        assertEquals(
            "命局之干支来到大运上（第十章三节四）：运干乙即命局年干乙、支酉不在命局——运岁干支与大运流年直接作用时，以命局之干支被作用论",
            yiYouSun.laiYunNote,
        )
        assertTrue("${yiYouSun.liuNianNotes}", yiYouSun.liuNianNotes.contains("1991辛未：流年干辛冲命局年干乙：乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大（乙之木力弱，减力大）"))
        assertTrue(
            "${yiYouSun.liuNianZhiNotes}",
            yiYouSun.liuNianZhiNotes.containsAll(
                listOf(
                    "1991辛未：流年支未与命局日支辰（辰未）相刑——两方受伤",
                    "1991辛未：流年支未与命局时支戌（未戌）——有时论刑、有时论帮扶（条件待授）",
                ),
            ),
        )
        assertTrue(
            "${yiYouSun.liuNianZhiShengKeNotes}",
            yiYouSun.liuNianZhiShengKeNotes.containsAll(
                listOf("1991辛未：流年支未泄命局月支巳（命局月支巳生未）", "1991辛未：流年支未帮命局年支未（同属土）"),
            ),
        )
        assertTrue("${yiYouSun.liuNianLaiYunNotes}", yiYouSun.liuNianLaiYunNotes.contains("1991辛未：命局之干支来到流年上——流年干辛即命局月干辛、支未即命局年支未"))
        assertTrue(
            "${yiYouSun.liuNianDuiYunNotes}",
            yiYouSun.liuNianDuiYunNotes.containsAll(
                listOf(
                    "1991辛未：流年支未克运支酉——未戌土之中藏火，克金",
                    "1991辛未：流年干辛冲运干乙：乙辛相冲——相冲双方均减力",
                ),
            ),
        )
        run {
            val old = YongShenCalculator.analyze(suiLingSun)
            val strength = StrengthEngine.analyze(suiLingSun)
            val teShu = TeShuGeJuCalculator.analyze(suiLingSun)
            val jb = JinBiaoCalculator.analyze(suiLingSun, null, Gender.FEMALE)
            println("[云博第十一章三节十·丧夫例 续例 绥凌孙某] ${suiLingSun.birthDateTime} ${suiLingSun.fullBazi}｜云博：${ySuiLingSun.wangShuai}｜${ySuiLingSun.geJu}｜${ySuiLingSun.xunKongNote}")
            println(
                "[云博第十一章三节十·丧夫例 续例 绥凌孙某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 十、丧夫例 续例二（坤）己亥 癸酉 乙卯 庚辰（**新盘**，2026-12-30 到；讲义题「坤、」——明题坤造，未标题序，承「十、丧夫例」；
        //   未附生辰——大运「甲戌 乙亥 丙子 丁丑 戊寅」顺排，己（阴年）顺排为女，与题合；己亥年酉月之乙卯日庚辰时见于 1959-09-30、2019-09-15，皆辰时；
        //   坤造丁丑运 1992–2001 含辛巳年 2001——取近世 1959-09-30 辰时，生年请师核。**旺衰、格局皆合（赖新基线二——feat a1fa00a）**：
        //   「月令酉金三次受伤无力，乙木日元有坐下卯木一次受伤可帮身，乙木日元偏旺。时干庚金坐下有辰土生合身为用，身旺用财官伤。
        //   时干庚金正官为夫。乙庚合庚亦受伤，庚金无力坐下辰土又被卯木克伤，断其夫会亡于命主前。在命局中乙庚相合，丈夫对命主好，
        //   但乙庚相合庚金也被绊受伤不吉。丁丑大运，丑土虽空但合而待用，遇流年辛巳，巳酉丑三合绊，酉金官星再伤，丈夫车祸身亡。
        //   辰土，丑土为车祸标志。」）
        val kunJiHai = chartOf(s("己"), b("亥"), s("癸"), b("酉"), s("乙"), b("卯"), s("庚"), b("辰"), fromYear = 1959, toYear = 1959)
        val dyKunJiHai = DaYunCalculator.compute(kunJiHai, Gender.FEMALE)
        val yKunJiHai = YunBoCalculator.analyze(kunJiHai, dyKunJiHai, Gender.FEMALE)
        assertEquals("1959-09-30T07:00", kunJiHai.birthDateTime.toString()) // 辰时
        assertEquals("出生后 3 年 0 个月 11 天起运", dyKunJiHai.qiYunText)
        assertEquals("1962-10-11T07:00", dyKunJiHai.startDate.toString())
        assertEquals(
            listOf("甲戌运1962-1971", "乙亥运1972-1981", "丙子运1982-1991", "丁丑运1992-2001", "戊寅运2002-2011"),
            yKunJiHai.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——己（阴年）生女；与讲义所列之序合
        assertEquals(listOf("偏财", "偏印", "正官"), listOf("己", "癸", "庚").map { tenGodOfStem(kunJiHai.dayPillar.stem, s(it)).chinese }) // 「才 枭 日元 官」
        assertEquals(
            listOf("劫财", "比肩", "伤官", "食神", "正财"),
            listOf("甲", "乙", "丙", "丁", "戊").map { tenGodOfStem(kunJiHai.dayPillar.stem, s(it)).chinese },
        ) // 大运「劫 比 伤 食 财」
        assertEquals("日柱乙卯属甲寅旬——旬空子丑", yKunJiHai.xunKongNote) // 「（子丑空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yKunJiHai.kongWangNotes)
        // 「月令酉金三次受伤无力，乙木日元有坐下卯木一次受伤可帮身，乙木日元偏旺」——**旺衰合**（落地前以身弱论）：月令酉受制一次（卯酉冲）、泄于同柱月干癸一次、
        //   又泄于邻支年支亥一次——**新基线「令二次受伤而又泄于邻支者合为三次——日主有坐下之根（一次受伤犹可用）者以身旺论」据此盘而落**（feat a1fa00a；唯施于旺衰之判；
        //   规则测试见 YunBoCalculatorTest「第十一章三节十 丧夫例续例二 令二次受伤而又泄于邻支者…」）；日支卯为坐下之根、一次受伤犹可用
        assertEquals("身旺", yKunJiHai.wangShuai)
        assertTrue(
            yKunJiHai.wangShuaiNote,
            yKunJiHai.wangShuaiNote.endsWith(
                "又泄于邻支1次——合为三次受伤，月令之力小于30%（第七章·二·3），不足以制身（第八章五例「月令辰土……三次受制已无力，丙火日元反旺必从」）；" +
                    "日支卯木为日主坐下之根，一次受伤犹可用——可帮身（第十一章三节·十 续例二〔坤〕己亥 癸酉 乙卯 庚辰「月令酉金三次受伤无力，" +
                    "乙木日元有坐下卯木一次受伤可帮身，乙木日元偏旺」【基线·待师示】）：日主旺",
            ),
        )
        assertEquals("月支酉金生年支亥水·力大（同性相生力大）", yKunJiHai.zhiYong.first { it.pair == "年支亥—月支酉" }.text) // 「三次」之泄于邻支
        assertEquals("卯酉相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（日支卯弱，受伤）", yKunJiHai.zhiYong.first { it.pair == "月支酉—日支卯" }.text)
        assertEquals(listOf("月支酉金生年支亥水·力大（同性相生力大） → 泄（减力）", "卯酉相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（日支卯弱，受伤） → 减力（临月令旺，减力小）", "月支酉金生月干癸水（同柱支生干） → 泄（减力）"), yKunJiHai.zhiLiDu[1].events)
        assertEquals(1, yKunJiHai.zhiLiDu[1].zhi) // 力度簿不改：月令酉受制一次
        assertEquals(2, yKunJiHai.zhiLiDu[1].xie) // 泄二次（年支亥、月干癸）
        assertEquals(1, yKunJiHai.zhiLiDu[2].zhi) // 日支卯受制一次——「一次受伤可帮身」
        assertEquals("比肩", tenGodOfBranch(kunJiHai.dayPillar.stem, kunJiHai.dayPillar.branch).chinese) // 坐下卯木
        // 「时干庚金坐下有辰土生合身为用，身旺用财官伤」「（身旺用财官伤）」——**格局合**（落地前「身弱格（扶抑）」）：时干庚（正官）贴日干、坐辰有根、
        //   与日干乙相合（互绊）而受伤——**新基线「贴日干之官杀干与日干五合（互绊）而坐下有根者，虽合绊受伤亦碍从强」据此盘而落**（feat a1fa00a；
        //   不施此条则反旺后作从强格·从比，与师「身旺用财官伤」不合）
        assertEquals("身旺格（扶抑）", yKunJiHai.geJu)
        assertTrue(
            yKunJiHai.geJuNotes[0],
            yKunJiHai.geJuNotes[0].endsWith("本局：日元旺而克泄耗犹有力——年干己、月支酉、时干庚、时支辰；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。"),
        )
        assertEquals("正官", tenGodOfStem(kunJiHai.dayPillar.stem, kunJiHai.hourPillar.stem).chinese) // 「时干庚金正官」✓
        assertTrue(
            "${yKunJiHai.ganGuanXi}",
            yKunJiHai.ganGuanXi.any {
                it.pair == "乙（日干）—庚（时干）" && it.actions == listOf("乙庚相合·合化金（二七之合）——命局相邻二干不以化论，相合为互绊", "庚克乙·力小（异性相克力小）")
            },
        ) // 「乙庚相合」「合身为用」——互绊而受伤
        assertTrue("${yKunJiHai.huaNotes}", yKunJiHai.huaNotes.containsAll(listOf("时支辰生时干庚——辰土生庚金，时支辰土被时干庚金化泄", "月支酉生月干癸——酉金生癸水，月支酉金被月干癸水化泄")))
        assertEquals("日支卯木克时支辰土·力小（异性相克力小）", yKunJiHai.zhiYong.first { it.pair == "日支卯—时支辰" && it.text.startsWith("日支卯木克时支辰土") }.text) // 「坐下辰土又被卯木克伤」（并记卯辰相害）
        assertEquals(1, yKunJiHai.zhiLiDu[3].zhi) // 时支辰受制一次
        // **六亲取法之注（配偶）**：「女命：夫——正官为夫：时干庚（用神；……得坐下时支辰之生、与日干乙相合（互绊）、克日干乙……）；偏夫、情人——偏官（七杀）：月支酉（用神；……）」
        //   ——身旺格：官为用神（师「时干庚金……为用」同向）；月支酉本气辛为七杀（师称「酉金官星」——通称）
        assertTrue(
            yKunJiHai.liuQinNotes[4],
            yKunJiHai.liuQinNotes[4].contains(
                "女命：夫——正官为夫：时干庚（用神；天干主外——外部环境；得坐下时支辰之生、与日干乙相合（互绊）、克日干乙；季令处旺之地）；" +
                    "偏夫、情人——偏官（七杀）：月支酉（用神；地支主内——内部环境；受制1次；季令处旺之地）；",
            ),
        )
        assertEquals("七杀", tenGodOfBranch(kunJiHai.dayPillar.stem, kunJiHai.monthPillar.branch).chinese) // 「酉金官星」——称异：酉本气辛为七杀
        // 「断其夫会亡于命主前」「丈夫对命主好」「庚金也被绊受伤不吉」——取象、吉凶与应事，不判
        // 「丁丑大运，丑土虽空但合而待用」——丁丑运 1992–2001：运支丑在旬空——引擎依空亡填实法则四「大运支出现空亡不为空」（称异：师曰「虽空」）；
        //   「合而待用」——「运支丑合命局月支酉（酉丑合绊·墓地半合·合化金）——酉增力、丑减力；然月支酉在原局已受制（很弱），亦减力（土多金埋）」✓；
        //   运干丁冲月干癸、生年干己、泄日干乙、克时干庚·力小——师未言；
        //   「遇流年辛巳，巳酉丑三合绊，酉金官星再伤」——2001「流年支巳与运支丑、命局月支酉成三合金局——三合局成化要求很严格，一般均以绊论；
        //   大运流年与命局相绊，命局之支被绊（亦有不被绊之时）」✓；并「流年支巳合命局月支酉（巳酉合绊·生地半合·合化金）——两方均减力」「流年支巳冲命局年支亥」；
        //   流年干辛冲、克日干乙，帮时干庚——师未言；「丈夫车祸身亡」「辰土，丑土为车祸标志」——取象与应事，不判
        val dingChou = yKunJiHai.yuns.single { it.yunName.startsWith("丁丑") }
        assertEquals("1992-2001", dingChou.yearRange)
        assertEquals("运支丑虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", dingChou.yunKongNote) // 「丑土虽空」——称异
        assertEquals(
            listOf("运支丑合命局月支酉（酉丑合绊·墓地半合·合化金）——酉增力、丑减力；然月支酉在原局已受制（很弱），亦减力（土多金埋）"),
            dingChou.yunZhiNotes,
        ) // 「合而待用」
        assertTrue(
            "${dingChou.liuNianZhiNotes}",
            dingChou.liuNianZhiNotes.containsAll(
                listOf(
                    "2001辛巳：流年支巳与运支丑、命局月支酉成三合金局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）",
                    "2001辛巳：流年支巳合命局月支酉（巳酉合绊·生地半合·合化金）——两方均减力",
                    "2001辛巳：流年支巳冲命局年支亥（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
                ),
            ),
        )
        assertTrue("${dingChou.liuNianDuiYunNotes}", dingChou.liuNianDuiYunNotes.containsAll(listOf("2001辛巳：流年支巳泄于运支丑——辰丑土之中藏水，不克水、泄火（晦火）", "2001辛巳：运干丁克流年干辛·力大（同性相克力大）")))
        assertTrue("${dingChou.liuNianNotes}", dingChou.liuNianNotes.contains("2001辛巳：流年干辛冲命局日干乙：乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大（乙之木力弱，减力大）"))
        run {
            val old = YongShenCalculator.analyze(kunJiHai)
            val strength = StrengthEngine.analyze(kunJiHai)
            val teShu = TeShuGeJuCalculator.analyze(kunJiHai)
            val jb = JinBiaoCalculator.analyze(kunJiHai, null, Gender.FEMALE)
            println("[云博第十一章三节十·丧夫例 续例二 坤] ${kunJiHai.birthDateTime} ${kunJiHai.fullBazi}｜云博：${yKunJiHai.wangShuai}｜${yKunJiHai.geJu}｜${yKunJiHai.xunKongNote}")
            println(
                "[云博第十一章三节十·丧夫例 续例二 坤·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章三节·婚姻 十一、克夫例（坤）戊午 乙丑 丙子 己丑（**新盘**，2026-12-30 到；讲义题「十一、克夫例」「坤、」——「十一」之目自此开讲，明题坤造；
        //   未附生辰——大运「甲子 癸亥 壬戌 辛酉 庚申」顺排，戊（阳年）顺排为女，与题合；戊午年丑月之丙子日己丑时近世唯 1979-01-09 丑时（2038 年之丑月无此盘）；
        //   坤造壬戌运 1999–2008 含壬午年 2002——「此命例是2002 年好友王吉海提供的」合。**旺衰、格局皆合**：
        //   「月干乙木弱而无根生身力微，此命局为从弱格。丑土中藏水克火为正官丈夫，子水偏官为情人。局中丑土正官被乙木克伤一次，子水绊伤二次，此命克夫。
        //   子水偏官被二丑土合绊，此命又克情人。壬戌大运，戌土刑丑土，此运丈夫为凶。壬午年，午火冲子水，子水偏官（情人）被制不吉。
        //   此年丈夫将命主的情人杀死。此命局组合丑子互绊双双受伤。此命例是2002 年好友王吉海提供的。」）
        val keFu = chartOf(s("戊"), b("午"), s("乙"), b("丑"), s("丙"), b("子"), s("己"), b("丑"), fromYear = 1978, toYear = 1979)
        val dyKeFu = DaYunCalculator.compute(keFu, Gender.FEMALE)
        val yKeFu = YunBoCalculator.analyze(keFu, dyKeFu, Gender.FEMALE)
        assertEquals("1979-01-09T01:00", keFu.birthDateTime.toString()) // 丑时（戊午年丑月——在公历次年）
        assertEquals("出生后 0 年 11 个月 2 天起运", dyKeFu.qiYunText)
        assertEquals("1979-12-11T01:00", dyKeFu.startDate.toString())
        assertEquals(
            listOf("甲子运1979-1988", "癸亥运1989-1998", "壬戌运1999-2008", "辛酉运2009-2018", "庚申运2019-2028"),
            yKeFu.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——戊（阳年）生女；与讲义所列之序合
        assertEquals(listOf("食神", "正印", "伤官"), listOf("戊", "乙", "己").map { tenGodOfStem(keFu.dayPillar.stem, s(it)).chinese }) // 「食 印 日元 伤」
        assertEquals(
            listOf("偏印", "正官", "七杀", "正财", "偏财"),
            listOf("甲", "癸", "壬", "辛", "庚").map { tenGodOfStem(keFu.dayPillar.stem, s(it)).chinese },
        ) // 大运「枭 官 杀 财 才」
        assertEquals("日柱丙子属甲戌旬——旬空申酉", yKeFu.xunKongNote) // 「（申酉空）」——局中无空亡之支
        assertEquals(emptyList<String>(), yKeFu.kongWangNotes)
        // 「月干乙木弱而无根生身力微，此命局为从弱格」「（从弱格）」——**旺衰合、格局合**：身弱·从弱格·从食伤（从儿）——月干乙虚浮无根（坐下丑不比不生）、
        //   年支午生同柱之干戊而化泄（生扶尽失）；所从之名（从食伤——食伤四字独多）师未言
        assertEquals("身弱", yKeFu.wangShuai)
        assertEquals(
            // feat b0d85ce（令之同柱干克令者虚浮无根又为邻干所化泄则不任克）——月干乙虚浮无根（坐丑不比不生）、生日干丙而化泄：其克丑不计；子丑合绊一伤仍在，仍弱
            "第七章·一：月令为命局干支旺衰之主宰——丙火生丑月，令为日主之食伤，本以弱论；月支丑在局中受伤一次（子丑合绊（六合·合化土）——两方均减力 → 减力；" +
                "月干乙木克月支丑土（同柱干克支） → 受克（减力））（力度簿计二次受制——既逢生又受制，作用相互抵消，净受伤1次：第七章·七）；" +
                "其中月干乙木克月支丑——克者虚浮无根、又为邻干所化泄，不任克，不计（第七章·七；第十一章四节·例 绥凌史某〔坤〕乙巳 壬午 己未 庚午「月干壬水无根又被年干乙木化泄」——【基线，待师示】）" +
                "——日主既无坐下强根、亦无令生印星之助——仍以弱论：日主弱",
            yKeFu.wangShuaiNote,
        )
        assertEquals("从弱格·从食伤（从儿）", yKeFu.geJu)
        assertTrue(
            yKeFu.geJuNotes[0],
            yKeFu.geJuNotes[0].endsWith(
                "本局：日元弱而无有力之生扶——年支午（生同柱之干戊（食伤）而化泄——生扶尽失）、月干乙（虚浮无根（坐下丑不比不生））；" +
                    "克泄耗：从官杀（官杀）1字、从财（财）0字、从食伤（食伤）4字——从其旺者：从弱格·从食伤（从儿）。",
            ),
        )
        assertEquals("印枭·比劫（扶持日元）：年支午（劫财）、月干乙（正印）", yKeFu.yongShenNotes[1])
        assertEquals("财·官·伤（抑制日元）：年干戊（食神）、月支丑（伤官）、日支子（正官）、时干己（伤官）、时支丑（伤官）", yKeFu.yongShenNotes[2])
        // 「局中丑土正官被乙木克伤一次」——「月干乙木克月支丑土·力大（同性）——天干作用地支，月支丑减力」✓（一次）；「子水绊伤二次」「子水偏官被二丑土合绊」
        //   「此命局组合丑子互绊双双受伤」——日支子为月支丑、时支丑合绊各一次（二次）✓；
        //   **称异**：「丑土中藏水克火为正官丈夫」——丑本气己于丙火为伤官，藏干癸为正官（引擎以天干＋地支本气计、藏干不计）；「子水偏官为情人」——子本气癸于丙火为正官
        //   （引擎以日支子为夫星）
        assertEquals("月干乙木克月支丑土·力大（同性）——天干作用地支，月支丑减力", yKeFu.tongZhuNotes[0])
        assertEquals("伤官", tenGodOfBranch(keFu.dayPillar.stem, keFu.monthPillar.branch).chinese) // 「丑土……正官」——称异：丑本气己为伤官
        assertEquals("正官", tenGodOfBranch(keFu.dayPillar.stem, keFu.dayPillar.branch).chinese) // 「子水偏官」——称异：子本气癸为正官
        assertEquals(
            "子丑合绊（六合·合化土）——两方均减力〔第十章·二：相合为双方均受伤，月支丑旺受伤力轻、日支子弱受伤力重〕",
            yKeFu.zhiYong.first { it.pair == "月支丑—日支子" }.text,
        )
        assertEquals(
            "子丑合绊（六合·合化土）——两方均减力〔第十章·二：相合为双方均受伤，时支丑旺受伤力轻、日支子弱受伤力重〕",
            yKeFu.zhiYong.first { it.pair == "日支子—时支丑" }.text,
        )
        assertEquals(2, yKeFu.zhiLiDu[1].zhi) // 月支丑——乙克一次（「被乙木克伤一次」）并子丑合绊减力一次
        assertEquals(2, yKeFu.zhiLiDu[2].zhi) // 日支子受制二次（二丑合绊）
        assertEquals(1, yKeFu.zhiLiDu[3].zhi) // 时支丑受制一次（合绊）
        // **六亲取法之注（配偶）**：「女命：夫——正官为夫：日支子（用神；……受制2次……）；偏夫、情人——偏官（七杀）：局中无」——从弱格：官为用神；
        //   师以丑（藏干癸）为夫、以子（本气正官）为情人——与引擎之所列相反（称异，见上）
        assertTrue(
            yKeFu.liuQinNotes[4],
            yKeFu.liuQinNotes[4].contains("女命：夫——正官为夫：日支子（用神；地支主内——内部环境；受制2次；季令处死之地）；偏夫、情人——偏官（七杀）：局中无；"),
        )
        // 「此命克夫」「此命又克情人」——取象与吉凶，不判
        // 「壬戌大运，戌土刑丑土，此运丈夫为凶」——壬戌运 1999–2008：「运支戌与命局月支丑（丑戌）互刑——两方均受伤」「运支戌与命局时支丑（丑戌）互刑——两方均受伤」✓；
        //   运支戌合年支午（午戌合绊）、克日支子；运干壬冲、克日干丙，生月干乙——师未言；「此运丈夫为凶」——吉凶，不判；
        //   「壬午年，午火冲子水，子水偏官（情人）被制不吉」——2002「流年支午冲命局日支子（子午相冲）」✓（流年支午即命局年支午——来到流年上；并合运支戌、晦月支丑、时支丑）；
        //   流年干壬冲、克日干丙，生月干乙，帮运干壬——师未言；「此年丈夫将命主的情人杀死」——应事，不判
        val renXu = yKeFu.yuns.single { it.yunName.startsWith("壬戌") }
        assertEquals("1999-2008", renXu.yearRange)
        assertEquals(
            listOf(
                "运支戌合命局年支午（午戌合绊·墓地半合·合化火）——戌增力、午减力",
                "运支戌与命局月支丑（丑戌）互刑——两方均受伤",
                "运支戌与命局时支丑（丑戌）互刑——两方均受伤",
            ),
            renXu.yunZhiNotes,
        ) // 「戌土刑丑土」
        assertEquals(listOf("运支戌克命局日支子·土克水"), renXu.yunZhiShengKeNotes)
        assertEquals("运干壬冲命局日干丙：丙壬相冲——相冲双方均减力，旺者减力小，弱者减力大（壬之水力弱，减力大）", renXu.chongNote) // 师未言
        assertTrue("${renXu.liuNianZhiNotes}", renXu.liuNianZhiNotes.contains("2002壬午：流年支午冲命局日支子（子午相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        assertTrue("${renXu.liuNianLaiYunNotes}", renXu.liuNianLaiYunNotes.contains("2002壬午：命局之干支来到流年上——流年干壬不在命局、支午即命局年支午"))
        assertTrue(
            "${renXu.liuNianDuiYunNotes}",
            renXu.liuNianDuiYunNotes.containsAll(
                listOf("2002壬午：流年支午合运支戌（午戌合绊·墓地半合·合化火）——戌增力、午减力", "2002壬午：流年干壬帮运干壬（同属水）"),
            ),
        )
        assertTrue("${renXu.liuNianNotes}", renXu.liuNianNotes.contains("2002壬午：流年干壬冲命局日干丙：丙壬相冲——相冲双方均减力，旺者减力小，弱者减力大（壬之水力弱，减力大）"))
        run {
            val old = YongShenCalculator.analyze(keFu)
            val strength = StrengthEngine.analyze(keFu)
            val teShu = TeShuGeJuCalculator.analyze(keFu)
            val jb = JinBiaoCalculator.analyze(keFu, null, Gender.FEMALE)
            println("[云博第十一章三节十一·克夫例 坤] ${keFu.birthDateTime} ${keFu.fullBazi}｜云博：${yKeFu.wangShuai}｜${yKeFu.geJu}｜${yKeFu.xunKongNote}")
            println(
                "[云博第十一章三节十一·克夫例 坤·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
    }

    @Test
    fun `云博案例锚点续五 第十一章四节子女诸例`() {
        fun s(c: String) = HeavenlyStem.entries.first { it.chinese == c }
        fun b(c: String) = EarthlyBranch.entries.first { it.chinese == c }
        // 第十一章四节·一 子女贤孝例 坤 戊寅 庚申 癸未 甲寅（**新盘**，「第四节 子女」首例，2026-12-30 到；讲义题「一、子女贤孝例」「坤 、」——明题坤造；
        //   未附生辰、未列大运——戊寅年申月之癸未日甲寅时近世唯 1938-08-19 寅时（1998 年之申月无此盘），坤造顺排。
        //   **旺衰合、格局合**（格局之合赖「空亡及于干之根」——feat e18c6c4）：「月令申金空亡，癸水日元生于寅年弱，月干庚金生于寅年弱又无根，
        //   年干戊土生于寅年弱又被年支寅木克伤无力生庚金，癸水日元从弱，取财官伤为用。时柱甲木伤官为了女星，甲木生于寅年旺有坐下有根，泄癸水有力，
        //   子女贤孝漂亮。寅木克未土不吉，子女无官。」）
        val ziNvXiao = chartOf(s("戊"), b("寅"), s("庚"), b("申"), s("癸"), b("未"), s("甲"), b("寅"), fromYear = 1938, toYear = 1939)
        val dyZiNvXiao = DaYunCalculator.compute(ziNvXiao, Gender.FEMALE)
        val yZiNvXiao = YunBoCalculator.analyze(ziNvXiao, dyZiNvXiao, Gender.FEMALE)
        assertEquals("1938-08-19T03:00", ziNvXiao.birthDateTime.toString()) // 寅时
        assertEquals("出生后 3 年 6 个月 9 天起运", dyZiNvXiao.qiYunText)
        assertEquals("1942-02-28T03:00", dyZiNvXiao.startDate.toString())
        assertEquals(
            listOf("己未运1942-1951", "戊午运1952-1961", "丁巳运1962-1971", "丙辰运1972-1981", "乙卯运1982-1991"),
            yZiNvXiao.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——戊（阳年）生女（讲义未列大运）
        assertEquals(listOf("正官", "正印", "伤官"), listOf("戊", "庚", "甲").map { tenGodOfStem(ziNvXiao.dayPillar.stem, s(it)).chinese }) // 「官 印 日元 伤」
        assertEquals("日柱癸未属甲戌旬——旬空申酉（局中月支申空亡）——月令申空亡，以年支寅为令", yZiNvXiao.xunKongNote) // 「（申酉空）」「月令申金空亡」
        assertEquals(
            "月支申空亡——月令为地方官，可以没有：月支等于没有，日元的旺衰以年支寅来确定，分析时与其他一样，看成弱即可（2）；月令空亡，年支与日支也不直接发生作用（7）",
            yZiNvXiao.kongWangNotes[0],
        )
        // 「癸水日元生于寅年弱」——**旺衰合**：身弱✓（以年支寅为令，令为日主之食伤，以弱论）；
        //   「月干庚金生于寅年弱又无根」——**空亡及于干之根**（feat e18c6c4）：月干庚坐申、申空亡——「虚浮无根（坐下申空亡——等于没有，分析旺衰时不予考虑）」
        //   （所本明文——空亡填实法则「月支，等于没有」「分析旺衰时不予考虑」；引擎原以庚坐申有根、无伤为「有力之生扶」，作身弱格（扶抑））；
        //   「年干戊土生于寅年弱又被年支寅木克伤」——「年支寅木克年干戊土·力大（同性）」✓、季令处死之地；「无力生庚金」——称异：引擎仍列「戊生庚·力大」，
        //   不以受伤废其生；「癸水日元从弱，取财官伤为用」「（从弱格)」——**格局合**：从弱格·从食伤（从儿）——食伤三字独多（所从之名师未言）
        assertEquals("身弱", yZiNvXiao.wangShuai)
        assertEquals("第七章·一：月令为命局干支旺衰之主宰——癸水以年支寅为令（月令申空亡），令为日主之食伤，以弱论：日主弱", yZiNvXiao.wangShuaiNote)
        assertEquals("从弱格·从食伤（从儿）", yZiNvXiao.geJu)
        assertTrue(
            yZiNvXiao.geJuNotes[0],
            yZiNvXiao.geJuNotes[0].endsWith(
                "本局：日元弱而无有力之生扶——月干庚（虚浮无根（坐下申空亡——等于没有，分析旺衰时不予考虑））、月支申（空亡——等于没有，分析旺衰时不予考虑，看成弱（第十章四节·一（一）2））；" +
                    "克泄耗：从官杀（官杀）2字、从财（财）0字、从食伤（食伤）3字——从其旺者：从弱格·从食伤（从儿）。",
            ),
        )
        assertEquals("财·官·伤（抑制日元）：年干戊（正官）、年支寅（伤官）、日支未（七杀）、时干甲（伤官）、时支寅（伤官）", yZiNvXiao.yongShenNotes[2]) // 「取财官伤为用」
        assertTrue("${yZiNvXiao.tongZhuNotes}", yZiNvXiao.tongZhuNotes.contains("年支寅木克年干戊土·力大（同性）——地支作用天干，年干戊减力")) // 「被年支寅木克伤」
        assertTrue(
            "${yZiNvXiao.ganGuanXi}",
            yZiNvXiao.ganGuanXi.any { it.pair == "戊（年干）—庚（月干）" && it.actions == listOf("戊生庚·力大（同性相生力大）") },
        ) // 「无力生庚金」——引擎仍列其生（称异）
        // 「时柱甲木伤官为了女星」——「为了女星」疑讹（女命伤官为子——当作「为子女星」乎，待师示）；「甲木生于寅年旺有坐下有根」——时干甲季令处旺之地、坐寅（本气同属）有根；
        //   「泄癸水有力」——「日干癸生时干甲——癸水生甲木，日干癸水被时干甲木化泄」✓；「寅木克未土」——「时支寅木克日支未土·力小（异性相克力小）」✓
        //   （年支寅与日支未隔位，且月令空亡「年支与日支也不直接发生作用」）；「子女贤孝漂亮」「子女无官」——取象（总说「子女的富贵贫贱是看子女星在命局中所启的作用大小
        //   及好坏作用而定」），不判
        assertEquals("伤官", tenGodOfStem(ziNvXiao.dayPillar.stem, ziNvXiao.hourPillar.stem).chinese) // 「时柱甲木伤官」
        assertTrue("${yZiNvXiao.ganHuaNotes}", yZiNvXiao.ganHuaNotes.contains("日干癸生时干甲——癸水生甲木，日干癸水被时干甲木化泄"))
        assertEquals("时支寅木克日支未土·力小（异性相克力小）", yZiNvXiao.zhiYong.first { it.pair == "时支寅—日支未" }.text)
        // **六亲取法之注（子女）**——「第四节 子女」总说明文新落（feat cf71153）：「女命：子——伤官为子：年支寅（用神；……）、时干甲（用神；……）、时支寅（用神；……）；女——食神为女：局中无」
        //   ——从弱格：食伤为用神；liuQinNotes 自此六行（首行总说、父、母、兄弟姐妹、配偶、子女）
        assertEquals(6, yZiNvXiao.liuQinNotes.size)
        assertTrue(
            yZiNvXiao.liuQinNotes[5],
            yZiNvXiao.liuQinNotes[5].contains(
                "女命：子——伤官为子：年支寅（用神；地支主内——内部环境；不受制、不得生；季令处旺之地）、时干甲（用神；天干主外——外部环境；得日干癸之生；季令处旺之地）、" +
                    "时支寅（用神；地支主内——内部环境；不受制、不得生；季令处旺之地）；女——食神为女：局中无；",
            ),
        )
        // 配偶注（[4]）仍在——女命：夫——正官为夫：年干戊（用神……）；偏夫、情人——偏官（七杀）：日支未（用神……）
        assertTrue(
            yZiNvXiao.liuQinNotes[4],
            yZiNvXiao.liuQinNotes[4].contains("女命：夫——正官为夫：年干戊（用神；天干主外——外部环境；为坐下年支寅所克、泄于月干庚；季令处死之地）；偏夫、情人——偏官（七杀）：日支未（用神；"),
        )
        run {
            val old = YongShenCalculator.analyze(ziNvXiao)
            val strength = StrengthEngine.analyze(ziNvXiao)
            val teShu = TeShuGeJuCalculator.analyze(ziNvXiao)
            val jb = JinBiaoCalculator.analyze(ziNvXiao, null, Gender.FEMALE)
            println("[云博第十一章四节·一 子女贤孝例 坤] ${ziNvXiao.birthDateTime} ${ziNvXiao.fullBazi}｜云博：${yZiNvXiao.wangShuai}｜${yZiNvXiao.geJu}｜${yZiNvXiao.xunKongNote}")
            println(
                "[云博第十一章四节·一 子女贤孝例 坤·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章四节·二 子女有文凭例 绥凌粮库杨某 乾 戊戌 乙卯 壬辰 辛丑（**新盘**，2026-12-30 到；讲义题「二、子女有文凭例」「绥凌粮库杨某」——未题乾坤、未附生辰；
        //   大运「丙辰 丁巳 戊午 己未 庚申」顺排，戊（阳年）顺排为男——乾造（「女儿」亦合男命伤官为女）。
        //   **旺衰合、格局合**（引擎判法无改；判语修注一处——日柱通根身库者称其根）：「壬水日元生于卯月弱，坐下辰土为根，时干辛金生身为用，身弱用印比。
        //   月支卯木为子女星（伤官）女儿，月干乙木也为女儿。乙木伤官克制戊土，卯木合绊戌土或者说戌土合绊卯木。官星对子女星启了好作用，女儿有工作日后为官。
        //   己未大运，辛巳年，辛金正印逢己土生冲乙木伤官有力当年女儿以优异成绩考上大学。」）
        val liangKuYang = chartOf(s("戊"), b("戌"), s("乙"), b("卯"), s("壬"), b("辰"), s("辛"), b("丑"), fromYear = 1958, toYear = 1959)
        val dyLiangKuYang = DaYunCalculator.compute(liangKuYang, Gender.MALE)
        val yLiangKuYang = YunBoCalculator.analyze(liangKuYang, dyLiangKuYang, Gender.MALE)
        assertEquals("1958-03-16T01:00", liangKuYang.birthDateTime.toString()) // 丑时（同柱另见 1898-03-30 丑时——其己未运 1930–1939 不含辛巳年 1941）
        assertEquals("出生后 6 年 10 个月 11 天起运", dyLiangKuYang.qiYunText)
        assertEquals("1965-01-27T01:00", dyLiangKuYang.startDate.toString())
        assertEquals(
            listOf("丙辰运1965-1974", "丁巳运1975-1984", "戊午运1985-1994", "己未运1995-2004", "庚申运2005-2014"),
            yLiangKuYang.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 讲义「丙辰 丁巳 戊午 己未 庚申」——顺排
        assertEquals(
            listOf("偏财", "正财", "七杀", "正官", "偏印"),
            listOf("丙", "丁", "戊", "己", "庚").map { tenGodOfStem(liangKuYang.dayPillar.stem, s(it)).chinese },
        ) // 运之十神「才 财 杀 官 枭」
        assertEquals(listOf("七杀", "伤官", "正印"), listOf("戊", "乙", "辛").map { tenGodOfStem(liangKuYang.dayPillar.stem, s(it)).chinese }) // 「杀 伤 日元 印」
        assertEquals("日柱壬辰属甲申旬——旬空午未", yLiangKuYang.xunKongNote) // 「（午未空）」——与引擎合（局中午未不现，无空亡）
        assertTrue("${yLiangKuYang.kongWangNotes}", yLiangKuYang.kongWangNotes.isEmpty())
        // 「壬水日元生于卯月弱」——**旺衰合**：身弱；「坐下辰土为根」——日柱壬辰通根身库（第六章·9 明文），唯通根身库不入『坐下之根则旺』之列
        //   （第七章 例七「此命为身弱」）——判语修注：原作「日主既无坐下强根」，与师语相抵
        assertEquals("身弱", yLiangKuYang.wangShuai)
        assertEquals(
            "第七章·一：月令为命局干支旺衰之主宰——壬水生卯月，令为日主之食伤，本以弱论；月支卯在局中受制一次（卯戌合绊（六合·合化火）——两方均减力 → 减力）——" +
                "日主坐下辰土通根身库（第六章·9）、其力大于通根，唯通根身库不入『坐下之根则旺』之列（第七章 例七 癸酉 丁巳 癸丑 戊午「此命为身弱」）、" +
                "亦无令生印星之助——仍以弱论：日主弱",
            yLiangKuYang.wangShuaiNote,
        )
        assertEquals("身弱格（扶抑）", yLiangKuYang.geJu) // 「身弱用印比」——**格局合**
        assertTrue(
            yLiangKuYang.geJuNotes[0],
            yLiangKuYang.geJuNotes[0].endsWith(
                "本局：日元弱而犹有力之生扶——日支辰（生扶、净受伤1次（犹可用））、时干辛（贴日干、坐下有根、无伤——有力）；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。",
            ),
        )
        assertEquals("印枭·比劫（扶持日元）：日支辰（七杀——通根身库·强根）、时干辛（正印）", yLiangKuYang.yongShenNotes[1]) // 「坐下辰土为根，时干辛金生身为用」——用神
        // 「时干辛金生身为用」——「辛生壬·力小（异性相生力小）」✓；时支丑生时干辛（坐下有根）
        assertTrue(
            "${yLiangKuYang.ganGuanXi}",
            yLiangKuYang.ganGuanXi.any { it.pair == "壬（日干）—辛（时干）" && it.actions == listOf("辛生壬·力小（异性相生力小）") },
        )
        assertTrue(
            "${yLiangKuYang.ganHuaNotes}｜${yLiangKuYang.huaNotes}",
            yLiangKuYang.ganHuaNotes.contains("时干辛生日干壬——辛金生壬水，时干辛金被日干壬水化泄") &&
                yLiangKuYang.huaNotes.contains("时支丑生时干辛——丑土生辛金，时支丑土被时干辛金化泄"),
        )
        // 「月支卯木为子女星（伤官）女儿，月干乙木也为女儿」——男命伤官为女（总说明文「男命食神为儿子，伤官为女儿」之首例）：
        //   子女取法之注（feat cf71153）——「男命：子——食神为子：局中无；女——伤官为女：月干乙（忌神；……）、月支卯（忌神；……）」✓；
        //   本局伤官为忌（身弱格）而当令、得日主之生——师仍断有女（「伤食在局中为用受制重或为忌力大时无子」之「力大」其界，待师示）
        assertEquals(6, yLiangKuYang.liuQinNotes.size)
        assertTrue(
            yLiangKuYang.liuQinNotes[5],
            yLiangKuYang.liuQinNotes[5].contains(
                "男命：子——食神为子：局中无；女——伤官为女：月干乙（忌神；天干主外——外部环境；克年干戊、得日干壬之生；季令处旺之地）、" +
                    "月支卯（忌神；地支主内——内部环境；受制1次；季令处旺之地）；",
            ),
        )
        // 「乙木伤官克制戊土」——「乙克戊·力小（异性相克力小）」✓
        assertTrue(
            "${yLiangKuYang.ganGuanXi}",
            yLiangKuYang.ganGuanXi.any { it.pair == "戊（年干）—乙（月干）" && it.actions == listOf("乙克戊·力小（异性相克力小）") },
        )
        // 「卯木合绊戌土或者说戌土合绊卯木」——「卯戌合绊（六合·合化火）——两方均减力」✓（第十章·二：相合为双方均受伤）
        assertEquals("卯戌合绊（六合·合化火）——两方均减力〔第十章·二：相合为双方均受伤，月支卯旺受伤力轻、年支戌弱受伤力重〕", yLiangKuYang.zhiYong.first { it.pair == "年支戌—月支卯" }.text)
        assertEquals(1, yLiangKuYang.zhiLiDu.first { it.label == "年支戌" }.zhi)
        assertEquals(1, yLiangKuYang.zhiLiDu.first { it.label == "月支卯" }.zhi)
        // 「官星对子女星启了好作用，女儿有工作日后为官」——取象，不判；上文明言「乙木伤官克制戊土」「卯木合绊戌土」（子女星作用官星）——
        //   此句主宾疑倒，待师示；「己未大运，辛巳年」——己未运 1995–2004 含辛巳年 2001 ✓；「辛金正印逢己土生冲乙木伤官有力」——
        //   运干己生命局时干辛·力大、流年干辛泄运干己（运干己生流年干辛）·力大、流年干辛冲命局月干乙——条目皆有；
        //   「有力」——引擎谓「辛之金力弱，减力大」：只以命局两干之季令论强弱，未计流年干得运干之生（称异）；「当年女儿以优异成绩考上大学」——应期与应事，不判
        val yunJiWei = yLiangKuYang.yuns.first { it.yunName == "己未运" }
        assertEquals("1995-2004", yunJiWei.yearRange)
        assertTrue(yunJiWei.yunGanNotes.contains("运干己生时干辛·力大（同性相生力大）"))
        assertTrue(
            "${yunJiWei.liuNianNotes}",
            yunJiWei.liuNianNotes.any { it.startsWith("2001辛巳：流年干辛冲命局月干乙：乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大") },
        )
        assertTrue(
            "${yunJiWei.liuNianGanNotes}",
            yunJiWei.liuNianGanNotes.contains("2001辛巳：流年干辛克月干乙·力大（同性相克力大）") &&
                yunJiWei.liuNianGanNotes.contains("2001辛巳：流年干辛生日干壬·力小（异性相生力小）") &&
                yunJiWei.liuNianGanNotes.contains("2001辛巳：流年干辛帮时干辛（同属金）"),
        )
        assertTrue(yunJiWei.liuNianDuiYunNotes.contains("2001辛巳：流年干辛泄运干己（运干己生流年干辛）·力大（同性相生力大）"))
        assertTrue(yunJiWei.liuNianLaiYunNotes.contains("2001辛巳：命局之干支来到流年上——流年干辛即命局时干辛、支巳不在命局"))
        assertTrue(
            "${yunJiWei.yunZhiNotes}",
            yunJiWei.yunZhiNotes.contains("运支未合命局月支卯（卯未合绊·墓地半合·合化木）——两方均减力") &&
                yunJiWei.yunZhiNotes.contains("运支未冲命局时支丑（丑未相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        ) // 师所未言：运支未冲时支丑（时干辛之根）——只列事实
        assertEquals("运支未虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", yunJiWei.yunKongNote)
        run {
            val old = YongShenCalculator.analyze(liangKuYang)
            val strength = StrengthEngine.analyze(liangKuYang)
            val teShu = TeShuGeJuCalculator.analyze(liangKuYang)
            val jb = JinBiaoCalculator.analyze(liangKuYang, null, Gender.MALE)
            println("[云博第十一章四节·二 子女有文凭例 绥凌粮库杨某] ${liangKuYang.birthDateTime} ${liangKuYang.fullBazi}｜云博：${yLiangKuYang.wangShuai}｜${yLiangKuYang.geJu}｜${yLiangKuYang.xunKongNote}")
            println(
                "[云博第十一章四节·二 子女有文凭例 绥凌粮库杨某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章四节·二 子女有文凭例 续例 乾 壬子 甲辰 辛巳 丙申（**新盘**，2026-12-31 到；讲义未标题序——承「二、子女有文凭例」（「女儿……有文凭」），明题「乾、」；未附生辰、未列大运。
        //   **旺衰不合、格局扶抑同**（师「综合平衡分析辛金日元旺，取财官伤为用」；引擎以身弱论——月令辰二次受伤〔子辰合绊、月干甲克〕，日支巳生辰之得生未计；
        //   第七章例四 癸卯 乙丑 辛巳 丁酉 同式而师曰「为身弱命」——二例异断，判法不落，判语加注 fix bd4110f）：「时支申金空亡。辛金生于辰月，月令辰土虽二次受制，
        //   但又有日支巳火相生，仍不弱。综合平衡分析辛金日元旺，取财官伤为用。局子壬子水为伤官女儿，在局中绊辰土，生甲木作用非凡，女儿有能力，有文凭，财运好。
        //   局中甲木财星逢生，一生必发木财，实际此人干木材生意。有一女儿上小学，学习非常好。」）
        val muCai = chartOf(s("壬"), b("子"), s("甲"), b("辰"), s("辛"), b("巳"), s("丙"), b("申"), fromYear = 1972, toYear = 1973)
        val dyMuCai = DaYunCalculator.compute(muCai, Gender.MALE)
        val yMuCai = YunBoCalculator.analyze(muCai, dyMuCai, Gender.MALE)
        assertEquals("1972-04-20T15:00", muCai.birthDateTime.toString()) // 申时（同柱另见 1912-05-05 申时）
        assertEquals("出生后 5 年 0 个月 15 天起运", dyMuCai.qiYunText)
        assertEquals("1977-05-05T15:00", dyMuCai.startDate.toString())
        assertEquals(
            listOf("乙巳运1977-1986", "丙午运1987-1996", "丁未运1997-2006", "戊申运2007-2016", "己酉运2017-2026"),
            yMuCai.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排（讲义未列大运；「有一女儿上小学」——2000 年代，取 1972 年生者）
        assertEquals(listOf("伤官", "正财", "正官"), listOf("壬", "甲", "丙").map { tenGodOfStem(muCai.dayPillar.stem, s(it)).chinese }) // 「伤 财 日元 官」
        assertEquals("日柱辛巳属甲戌旬——旬空申酉（局中时支申空亡）", yMuCai.xunKongNote) // 「（申酉空）」「时支申金空亡」
        assertEquals("时支申空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）", yMuCai.kongWangNotes[0])
        // 「辛金生于辰月」——令为日主之印枭；「月令辰土虽二次受制」——子辰合绊、月干甲克辰 ✓；「但又有日支巳火相生，仍不弱。综合平衡分析辛金日元旺」——
        //   **旺衰不合**：引擎于辰丑遇火只记「泄火（晦火）」（第六章·5），未计月令辰之得生，以身弱论；第六章·8「巳午火生辰戌丑未土」是明文——
        //   然计其得生则第七章例四 癸卯 乙丑 辛巳 丁酉（同式）亦翻为旺、与师「为身弱命」不合——二例异断，判法不落（判语加注 fix bd4110f）
        assertEquals("身弱", yMuCai.wangShuai)
        assertEquals(
            "第七章·二：月令帮扶日元——辛金生辰月，令为日主之印枭，决定了日干有50%的旺之可能；月支辰在局中二次受制（子辰合绊（墓地半合·合化水）——两方均减力 → 减力；" +
                "月干甲木克月支辰土（同柱干克支） → 受克（减力））——月令二次受伤，应小于50%，生身之力大减（第七章例四「这就是月令两次受伤」）" +
                "（受伤之程度视制神之力、是否逢生而定——第七章·七）：日主弱" +
                "（日支巳生月支辰土——第六章·8「巳午火生辰戌丑未土」；引擎未计其得生（辰丑遇火只记泄火〔晦火〕——第六章·5）：" +
                "计之则与受制相抵、令一次受伤而以旺论——第十一章四节 乾 壬子 甲辰 辛巳 丙申「月令辰土虽二次受制，但又有日支巳火相生，仍不弱。综合平衡分析辛金日元旺」；" +
                "然第七章例四 癸卯 乙丑 辛巳 丁酉 同式，师曰「丑被卯乙双克，生辛之力大减，辛又被巳丁双克，为身弱命」——二例异断，何以别之待师示）",
            yMuCai.wangShuaiNote,
        )
        assertEquals(2, yMuCai.zhiLiDu.first { it.label == "月支辰" }.zhi) // 「二次受制」
        assertEquals(0, yMuCai.zhiLiDu.first { it.label == "月支辰" }.zeng) // 日支巳之生未计（判语已注）
        assertEquals("月支辰泄日支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", yMuCai.zhiYong.first { it.pair == "月支辰—日支巳" }.text)
        // 「取财官伤为用」「（身旺用印官伤）」——括注疑当作「身旺用财官伤」；引擎身弱格（扶抑）——用神取印枭、比劫（**格局扶抑同、用神相反**）
        assertEquals("身弱格（扶抑）", yMuCai.geJu)
        assertTrue(
            yMuCai.geJuNotes[0],
            yMuCai.geJuNotes[0].endsWith(
                "本局：日元弱而犹有力之生扶——月支辰（生扶、净受伤2次（犹可用））；无力之生扶：时支申（空亡——等于没有，分析旺衰时不予考虑，看成弱（第十章四节·一（一）3））；" +
                    "弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。",
            ),
        )
        assertEquals("印枭·比劫（扶持日元）：月支辰（正印）、时支申（劫财）", yMuCai.yongShenNotes[1])
        assertEquals("财·官·伤（抑制日元）：年干壬（伤官）、年支子（食神）、月干甲（正财）、日支巳（正官）、时干丙（正官）", yMuCai.yongShenNotes[2])
        // 时支申空亡——其合绊日支巳之力不计（空则不作用于人）
        assertTrue(
            "${yMuCai.zhiYong}",
            yMuCai.zhiYong.any { it.pair == "日支巳—时支申" && it.text.endsWith("然时支申空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）3），空则不作用于人，不计日支巳减力") },
        )
        // 「局子壬子水为伤官女儿」（「局子」疑当作「局中」）——年干壬为伤官 ✓、年支子本气癸为食神（称异——总说「男命食神为儿子，伤官为女儿」）；
        //   子女取法之注——「男命：子——食神为子：年支子（忌神；……）；女——伤官为女：年干壬（忌神；……）」
        assertEquals(6, yMuCai.liuQinNotes.size)
        assertTrue(
            yMuCai.liuQinNotes[5],
            yMuCai.liuQinNotes[5].contains(
                "男命：子——食神为子：年支子（忌神；地支主内——内部环境；受制1次；季令处死之地）；女——伤官为女：年干壬（忌神；天干主外——外部环境；泄于月干甲；季令处死之地）；",
            ),
        )
        // 「在局中绊辰土」——子辰合绊 ✓；「生甲木作用非凡」——「壬生甲·力大（同性相生力大）」✓；「局中甲木财星逢生」✓
        assertEquals("子辰合绊（墓地半合·合化水）——两方均减力〔第十章·二：相合为双方均受伤，月支辰旺受伤力轻、年支子弱受伤力重〕", yMuCai.zhiYong.first { it.pair == "年支子—月支辰" }.text)
        assertTrue(
            "${yMuCai.ganGuanXi}",
            yMuCai.ganGuanXi.any { it.pair == "壬（年干）—甲（月干）" && it.actions == listOf("壬生甲·力大（同性相生力大）") },
        )
        assertTrue("${yMuCai.ganHuaNotes}", yMuCai.ganHuaNotes.contains("年干壬生月干甲——壬水生甲木，年干壬水被月干甲木化泄"))
        // 「女儿有能力，有文凭，财运好」「一生必发木财，实际此人干木材生意」「有一女儿上小学，学习非常好」——取象与应事，不判
        run {
            val old = YongShenCalculator.analyze(muCai)
            val strength = StrengthEngine.analyze(muCai)
            val teShu = TeShuGeJuCalculator.analyze(muCai)
            val jb = JinBiaoCalculator.analyze(muCai, null, Gender.MALE)
            println("[云博第十一章四节·二 子女有文凭例 续例 乾] ${muCai.birthDateTime} ${muCai.fullBazi}｜云博：${yMuCai.wangShuai}｜${yMuCai.geJu}｜${yMuCai.xunKongNote}")
            println(
                "[云博第十一章四节·二 子女有文凭例 续例 乾·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子（**新盘**，2026-12-31 到；讲义题「三、生男例」「乾、」——「三」之目自此开讲，明题乾造；未附生辰、未列大运年——
        //   大运「丁酉 丙申 乙未 甲午 癸巳」逆排，辛（阴年）逆排为男，与题合。**旺衰合、格局合**（格局之合赖**『时支之印为偏印者虽得生亦不生日元』**——feat da312fd 据此盘而落）：
        //   「乙木日元从弱，取财官伤为用。局中丙火伤官为子女星，丙火在局中泄乙木启了好作用，子女孝顺，子水克丙火不吉，此命不利女孩。
        //   乙未大运，丁丑年，丁火食神泄乙木日元大吉，食神为儿子，此年生一男孩。」）
        val shengNan = chartOf(s("辛"), b("亥"), s("戊"), b("戌"), s("乙"), b("酉"), s("丙"), b("子"), fromYear = 1971, toYear = 1972)
        val dyShengNan = DaYunCalculator.compute(shengNan, Gender.MALE)
        val yShengNan = YunBoCalculator.analyze(shengNan, dyShengNan, Gender.MALE)
        assertEquals("1971-10-27T00:00", shengNan.birthDateTime.toString()) // 子时（零时；1911 年之戌月无此盘）
        assertEquals("出生后 5 年 10 个月 25 天起运", dyShengNan.qiYunText)
        assertEquals("1977-09-21T00:00", dyShengNan.startDate.toString())
        assertEquals(
            listOf("丁酉运1977-1986", "丙申运1987-1996", "乙未运1997-2006", "甲午运2007-2016", "癸巳运2017-2026"),
            yShengNan.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 逆排——讲义「丁酉 丙申 乙未 甲午 癸巳」
        assertEquals(
            listOf("食神", "伤官", "比肩", "劫财", "偏印"),
            listOf("丁", "丙", "乙", "甲", "癸").map { tenGodOfStem(shengNan.dayPillar.stem, s(it)).chinese },
        ) // 运之十神「食 伤 比 劫 枭」
        assertEquals(listOf("七杀", "正财", "伤官"), listOf("辛", "戊", "丙").map { tenGodOfStem(shengNan.dayPillar.stem, s(it)).chinese }) // 「杀 财 日元 伤」
        assertEquals("日柱乙酉属甲申旬——旬空午未", yShengNan.xunKongNote) // 「（午未空）」——局中午未不现，无空亡
        assertTrue("${yShengNan.kongWangNotes}", yShengNan.kongWangNotes.isEmpty())
        // 「乙木日元从弱」——**旺衰合**：身弱（令为日主之财，以弱论）；「（从弱格）」「取财官伤为用」——**格局合**：从弱格·从官杀、从财——
        //   时支子（偏印）戌月死、得日支酉之生一次：引擎原以之为有力之生扶，作身弱格（扶抑）；**『日主无根而弱者，时支之印为偏印者虽得生亦不生日元』**据此盘而落
        //   （feat da312fd——同日时柱之二节九例 绥凌刘某 甲午 丁丑 乙酉 丙子「此命局从弱格」同转合；正印得生者不在此例——光绪皇帝「时支寅木帮身为用」）
        assertEquals("身弱", yShengNan.wangShuai)
        assertEquals("第七章·一：月令为命局干支旺衰之主宰——乙木生戌月，令为日主之财，以弱论：日主弱", yShengNan.wangShuaiNote)
        assertEquals("从弱格·从官杀、从财", yShengNan.geJu)
        assertTrue(
            yShengNan.geJuNotes[0],
            yShengNan.geJuNotes[0].endsWith(
                "本局：日元弱而无有力之生扶——年支亥（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、时支子（印星（偏印）在时支、衰于季令（死之地），虽得生1次亦不生日元（第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子「乙木日元从弱」；二节九例 绥凌刘某 甲午 丁丑 乙酉 丙子「此命局从弱格」——【基线，待师示】））；克泄耗：从官杀（官杀）2字、从财（财）2字、从食伤（食伤）1字——从其旺者：从弱格·从官杀、从财。",
            ),
        )
        assertEquals(1, yShengNan.zhiLiDu.first { it.label == "时支子" }.zeng) // 得日支酉之生——力度簿不改（判法唯施于从格之判）
        assertEquals("日支酉金生时支子水·力小（异性相生力小）", yShengNan.zhiYong.first { it.pair == "日支酉—时支子" }.text)
        assertEquals("财·官·伤（抑制日元）：年干辛（七杀）、月干戊（正财）、月支戌（正财）、日支酉（七杀）、时干丙（伤官）", yShengNan.yongShenNotes[2]) // 「取财官伤为用」
        assertTrue(
            "${yShengNan.yongShenNotes}",
            yShengNan.yongShenNotes[0].endsWith(
                "本局从弱格·从官杀、从财：用神为财、官、伤（抑制日元），忌神为印枭、比劫（第八章·一「身旺格或从弱格：那么抑制日元旺的财、官、伤为用神」——格局之判为【基线】，待师示）。",
            ),
        ) // 用神忌神栏依格局立言（fix ebd34c3——此前从格之盘亦曰「本局身弱格：用神为印枭、比劫」）
        // 「局中丙火伤官为子女星」——男命伤官为女：子女取法之注——「男命：子——食神为子：局中无；女——伤官为女：时干丙（用神；……）」
        assertEquals(6, yShengNan.liuQinNotes.size)
        assertTrue(
            yShengNan.liuQinNotes[5],
            yShengNan.liuQinNotes[5].contains(
                "男命：子——食神为子：局中无；女——伤官为女：时干丙（用神；天干主外——外部环境；为坐下时支子所克、得日干乙之生；季令处休之地）；",
            ),
        )
        // 「丙火在局中泄乙木启了好作用」——「日干乙生时干丙——乙木生丙火，日干乙木被时干丙火化泄」✓；
        //   「子水克丙火不吉」——「时支子水克时干丙火·力大（同性）——地支作用天干，时干丙减力」✓
        assertTrue(
            "${yShengNan.ganGuanXi}",
            yShengNan.ganGuanXi.any { it.pair == "乙（日干）—丙（时干）" && it.actions == listOf("乙生丙·力小（异性相生力小）") },
        )
        assertTrue("${yShengNan.ganHuaNotes}", yShengNan.ganHuaNotes.contains("日干乙生时干丙——乙木生丙火，日干乙木被时干丙火化泄"))
        assertTrue("${yShengNan.tongZhuNotes}", yShengNan.tongZhuNotes.contains("时支子水克时干丙火·力大（同性）——地支作用天干，时干丙减力"))
        // 「子女孝顺」「此命不利女孩」——取象，不判；「乙未大运，丁丑年」——乙未运 1997–2006 含丁丑年 1997✓；「丁火食神泄乙木日元大吉」——
        //   「1997丁丑：流年干丁泄日干乙（日干乙生流年干丁）·力大（同性相生力大）」✓；「食神为儿子，此年生一男孩」——总说「男命食神为儿子」之例；「大吉」与生育之应期不判
        val yunYiWei = yShengNan.yuns.first { it.yunName == "乙未运" }
        assertEquals("1997-2006", yunYiWei.yearRange)
        assertTrue(yunYiWei.liuNianGanNotes.contains("1997丁丑：流年干丁泄日干乙（日干乙生流年干丁）·力大（同性相生力大）"))
        assertTrue(yunYiWei.liuNianGanNotes.contains("1997丁丑：流年干丁帮时干丙（同属火）"))
        assertTrue(
            "${yunYiWei.liuNianZhiNotes}",
            yunYiWei.liuNianZhiNotes.any { it.startsWith("1997丁丑：流年支丑合命局日支酉（酉丑合绊·墓地半合·合化金）——酉增力、丑减力；然日支酉在原局已受制（很弱），亦减力（土多金埋）") } &&
                yunYiWei.liuNianZhiNotes.contains("1997丁丑：流年支丑合命局时支子（子丑合绊·六合·合化土）——两方均减力"),
        ) // 师所未言：流年支丑合日支酉、时支子，与月支戌互刑，冲运支未——只列事实
        assertTrue(yunYiWei.liuNianDuiYunNotes.contains("1997丁丑：流年干丁泄运干乙（运干乙生流年干丁）·力大（同性相生力大）"))
        assertEquals("运支未虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", yunYiWei.yunKongNote)
        run {
            val old = YongShenCalculator.analyze(shengNan)
            val strength = StrengthEngine.analyze(shengNan)
            val teShu = TeShuGeJuCalculator.analyze(shengNan)
            val jb = JinBiaoCalculator.analyze(shengNan, null, Gender.MALE)
            println("[云博第十一章四节·三 生男例 乾] ${shengNan.birthDateTime} ${shengNan.fullBazi}｜云博：${yShengNan.wangShuai}｜${yShengNan.geJu}｜${yShengNan.xunKongNote}")
            println(
                "[云博第十一章四节·三 生男例 乾·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章四节·三 生男例 续例 坤 辛亥 乙未 甲寅 辛未（**新盘**，2026-12-31 到；讲义首行「坤、」——未标题序、未题人名，承「三、生男例」（「此年生一男孩」）；明题坤造；未附生辰、未列大运年——
        //   大运「丙申 丁酉 戊戌 己亥 庚子」顺排，辛（阴年）顺排为女，与题合。**旺衰合、格局合**（身弱·身弱格（扶抑））；**「六亲取法·子女」增一端——局中本气无食伤之字者，
        //   地支所藏之食伤亦代表子女星**（feat cc32e9a，据此盘而落）：「甲木日元生于未月弱，坐下寅木帮身有力，身弱用印比。局中无火，未土之中藏火亦代表子女星。
        //   未土在局中受制为吉，子女有能力。戊戌大运，丁丑流年，丑土冲未土大吉，丁火伤官克制辛金应吉，伤官为儿子，此年生一男孩。」）
        val cangHuo = chartOf(s("辛"), b("亥"), s("乙"), b("未"), s("甲"), b("寅"), s("辛"), b("未"), fromYear = 1971, toYear = 1972)
        val dyCangHuo = DaYunCalculator.compute(cangHuo, Gender.FEMALE)
        val yCangHuo = YunBoCalculator.analyze(cangHuo, dyCangHuo, Gender.FEMALE)
        assertEquals("1971-07-28T13:00", cangHuo.birthDateTime.toString()) // 未时（1911 年之未月无此盘）
        assertEquals("出生后 3 年 7 个月 28 天起运", dyCangHuo.qiYunText)
        assertEquals("1975-03-28T13:00", dyCangHuo.startDate.toString())
        assertEquals(
            listOf("丙申运1975-1984", "丁酉运1985-1994", "戊戌运1995-2004", "己亥运2005-2014", "庚子运2015-2024"),
            yCangHuo.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——讲义「丙申 丁酉 戊戌 己亥 庚子」
        assertEquals(
            listOf("食神", "伤官", "偏财", "正财", "七杀"),
            listOf("丙", "丁", "戊", "己", "庚").map { tenGodOfStem(cangHuo.dayPillar.stem, s(it)).chinese },
        ) // 运之十神「食 伤 才 财 杀」
        assertEquals(listOf("正官", "劫财", "正官"), listOf("辛", "乙", "辛").map { tenGodOfStem(cangHuo.dayPillar.stem, s(it)).chinese }) // 「官 劫 日元 官」
        assertEquals("日柱甲寅属甲寅旬——旬空子丑", yCangHuo.xunKongNote) // 「（子丑空）」——局中子丑不现，无空亡
        assertTrue("${yCangHuo.kongWangNotes}", yCangHuo.kongWangNotes.isEmpty())
        // 「甲木日元生于未月弱」——**旺衰合**：身弱✓（第六章·2 阳干生于墓月皆以弱论）；「坐下寅木帮身有力」——日支寅（比肩）不受制；
        //   「身弱用印比」——**格局合**：身弱格（扶抑）
        assertEquals("身弱", yCangHuo.wangShuai)
        assertEquals("阳干生于墓月皆以弱论——甲木生未月（木之墓），月令为墓说明此干的状态为弱：日主弱", yCangHuo.wangShuaiNote)
        assertEquals("身弱格（扶抑）", yCangHuo.geJu)
        assertTrue(
            yCangHuo.geJuNotes[0],
            yCangHuo.geJuNotes[0].endsWith(
                "本局：日元弱而犹有力之生扶——日支寅（生扶、无伤）；无力之生扶：年支亥（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、月干乙（受伤（为坐支或邻干所克合冲））；" +
                    "弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。",
            ),
        )
        assertEquals("印枭·比劫（扶持日元）：年支亥（偏印）、月干乙（劫财）、日支寅（比肩）", yCangHuo.yongShenNotes[1]) // 「身弱用印比」
        // 「局中无火」——局中无食伤（本气）；「未土之中藏火亦代表子女星」——**『局中本气无食伤之字者，四土（辰戌丑未）所藏之食伤亦代表子女星』**据此盘而落（feat cc32e9a；
        //   feat a5058aa 收窄为唯四土所藏——同日四、生女例 上集镇王某 辛亥 庚寅 丁卯 辛亥「局中无子女星」而月支寅所藏之戊不取）：未藏己丁乙——丁于甲为伤官（女命伤官为子）；
        //   日支寅所藏之丙（食神）原并列之（师独举未土——称异），收窄后不列，与师合；「大运之食伤亦为子女星」（同上例所落）——丙申（运干丙——食神）、丁酉（运干丁——伤官）、戊戌（运支戌藏干丁——伤官）
        //   ——师断「戊戌大运，丁丑流年，丁火伤官克制辛金应吉，伤官为儿子，此年生一男孩」正落在戊戌运
        assertTrue("${yCangHuo.queShiNotes}", yCangHuo.queShiNotes[1].startsWith("局中无食伤（火）：无火克金（官杀：年干辛、时干辛）"))
        assertEquals(6, yCangHuo.liuQinNotes.size)
        assertTrue(
            yCangHuo.liuQinNotes[5],
            yCangHuo.liuQinNotes[5].contains(
                "女命：子——伤官为子：局中无；女——食神为女：局中无；局中本气无食伤之字——四土（辰戌丑未）所藏之食伤亦代表子女星（第十一章四节 坤 辛亥 乙未 甲寅 辛未「局中无火，未土之中藏火亦代表子女星」）：" +
                    "子——伤官为子：月支未（藏干丁——伤官；忌神；地支主内——内部环境；受制2次；季令处休之地）、时支未（藏干丁——伤官；忌神；地支主内——内部环境；受制1次；季令处休之地）；女——食神为女：藏干亦无；" +
                    "大运之食伤亦为子女星（第十一章四节·四 生女例 上集镇王某〔坤〕辛亥 庚寅 丁卯 辛亥「局中无子女星，看子女时应然看子女星」「辰土为子女星此运可生子女」）：子——伤官为子：丁酉运（运干丁——伤官）、戊戌运（运支戌藏干丁——伤官）；女——食神为女：丙申运（运干丙——食神）；",
            ),
        )
        // 「未土在局中受制为吉」——月支未受制二次（日支寅克、月干乙克）、时支未受制一次（日支寅克）✓；「为吉」「子女有能力」——取象，不判
        assertEquals(2, yCangHuo.zhiLiDu.first { it.label == "月支未" }.zhi)
        assertEquals(1, yCangHuo.zhiLiDu.first { it.label == "时支未" }.zhi)
        assertEquals("日支寅木克月支未土·力小（异性相克力小）", yCangHuo.zhiYong.first { it.pair == "日支寅—月支未" }.text)
        assertTrue("${yCangHuo.tongZhuNotes}", yCangHuo.tongZhuNotes.contains("月干乙木克月支未土·力大（同性）——天干作用地支，月支未减力"))
        // 「戊戌大运，丁丑流年」——戊戌运 1995–2004 含丁丑年 1997✓（起运月日与师言合）；「丑土冲未土大吉」——「流年支丑冲命局月支未（丑未相冲）」「流年支丑冲命局时支未（丑未相冲）」✓；
        //   「丁火伤官克制辛金应吉」——「流年干丁克年干辛·力大（同性相克力大）」「流年干丁克时干辛·力大（同性相克力大）」✓；「伤官为儿子，此年生一男孩」——女命伤官为子（总说）；「大吉」「应吉」与生育之应期不判
        val yunWuXu = yCangHuo.yuns.first { it.yunName == "戊戌运" }
        assertEquals("1995-2004", yunWuXu.yearRange)
        assertTrue(
            "${yunWuXu.liuNianZhiNotes}",
            yunWuXu.liuNianZhiNotes.contains("1997丁丑：流年支丑冲命局月支未（丑未相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤") &&
                yunWuXu.liuNianZhiNotes.contains("1997丁丑：流年支丑冲命局时支未（丑未相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        assertTrue(
            "${yunWuXu.liuNianGanNotes}",
            yunWuXu.liuNianGanNotes.contains("1997丁丑：流年干丁克年干辛·力大（同性相克力大）") &&
                yunWuXu.liuNianGanNotes.contains("1997丁丑：流年干丁克时干辛·力大（同性相克力大）"),
        )
        // 师所未言而引擎列之者——流年干丁泄日干甲、泄月干乙；流年支丑被日支寅所克、与运支戌互刑；运支戌与月支未、时支未（未戌）——有时论刑、有时论帮扶（条件待授）
        assertTrue(yunWuXu.liuNianGanNotes.contains("1997丁丑：流年干丁泄日干甲（日干甲生流年干丁）·力小（异性相生力小）"))
        assertTrue("${yunWuXu.liuNianZhiShengKeNotes}", yunWuXu.liuNianZhiShengKeNotes.contains("1997丁丑：流年支丑被命局日支寅所克·木克土"))
        run {
            val old = YongShenCalculator.analyze(cangHuo)
            val strength = StrengthEngine.analyze(cangHuo)
            val teShu = TeShuGeJuCalculator.analyze(cangHuo)
            val jb = JinBiaoCalculator.analyze(cangHuo, null, Gender.FEMALE)
            println("[云博第十一章四节·三 生男例 续例 坤] ${cangHuo.birthDateTime} ${cangHuo.fullBazi}｜云博：${yCangHuo.wangShuai}｜${yCangHuo.geJu}｜${yCangHuo.xunKongNote}")
            println(
                "[云博第十一章四节·三 生男例 续例 坤·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章四节·四 生女例 上集镇王某 坤 辛亥 庚寅 丁卯 辛亥（**同盘重出**：第十一章一节·父母 六、丧父丧母 例2 医院王某——第二次，2026-12-31 到；人名前后不一——医院王某、上集镇王某；
        //   讲义题「四、生女例」「上集镇王某」——「四」之目自此开讲；未题乾坤、未附生辰——大运「辛卯 壬辰 癸巳 甲午 乙未」顺排，辛（阴年）顺排为女，同前锚 1971-02-11 亥时；
        //   **旺衰、格局皆合**（同前，不另计）：「丁火日元旺，取财官伤为用」「（身旺用财官伤）」。**「六亲取法·子女」两端据此盘而落**（feat a5058aa）：
        //   ①藏干之列收窄为四土所藏——「局中无子女星」而月支寅所藏之戊〔伤官〕不取（feat cc32e9a 原列之，相抵）；②「大运之食伤亦为子女星」——
        //   「壬辰大运，辰土合绊寅卯木大吉，辰土为子女星此运可生子女。乙亥年，辰土无伤此年生女。」）
        val shengNv = chartOf(s("辛"), b("亥"), s("庚"), b("寅"), s("丁"), b("卯"), s("辛"), b("亥"), fromYear = 1971, toYear = 1971)
        val dyShengNv = DaYunCalculator.compute(shengNv, Gender.FEMALE)
        val yShengNv = YunBoCalculator.analyze(shengNv, dyShengNv, Gender.FEMALE)
        assertEquals("1971-02-11T21:00", shengNv.birthDateTime.toString()) // 亥时——同前锚
        assertEquals("身旺", yShengNv.wangShuai) // 「丁火日元旺」——同前
        assertEquals("身旺格（扶抑）", yShengNv.geJu) // 「（身旺用财官伤）」——同前
        assertEquals("伤官", tenGodOfBranch(shengNv.dayPillar.stem, b("辰")).chinese) // 「辰土为子女星」——辰之本气戊于丁为伤官
        // 「局中无子女星」——本气无食伤；四土藏干亦无（月支寅所藏之戊不取——藏干之列收窄为四土所藏，feat a5058aa）；
        //   「看子女时应然看子女星」（「应然」疑当作「仍然」）；「辰土为子女星此运可生子女」——大运之食伤亦为子女星（女命伤官为子：壬辰运、戊戌运；食神为女：乙未运）
        assertTrue("${yShengNv.queShiNotes}", yShengNv.queShiNotes[2].startsWith("局中无食伤（土）：无土克水（官杀：年支亥、时支亥）"))
        assertTrue(
            yShengNv.liuQinNotes[5],
            yShengNv.liuQinNotes[5].contains(
                "女命：子——伤官为子：局中无；女——食神为女：局中无；局中本气无食伤之字——大运之食伤亦为子女星（第十一章四节·四 生女例 上集镇王某〔坤〕辛亥 庚寅 丁卯 辛亥「局中无子女星，看子女时应然看子女星」「辰土为子女星此运可生子女」）：" +
                    "子——伤官为子：壬辰运（运支辰——伤官）、戊戌运（运干戊、运支戌——伤官）；女——食神为女：乙未运（运支未——食神）；",
            ),
        ) // 丁火之日主：食神为己、伤官为戊——辰、戌之本气戊为伤官，未之本气己为食神（未所藏之丁为比肩、非食伤）；引擎所排大运八步，讲义列五步（至乙未）——戊戌运在其后（丙申、丁酉之后）
        // 「壬辰大运」——1988–1997，含乙亥年 1995✓；「辰土合绊寅卯木大吉」——运支辰与月支寅、日支卯成三会东方木局——有时以互绊论✓；
        //   「乙亥年，辰土无伤」——1995 乙亥对大运唯「流年干乙泄运干壬」，流年支亥与运支辰无作用✓；「大吉」「此运可生子女」「此年生女」——吉凶与应期不判；
        //   同年之前见（一节六例2）曰「此年丧母」——同年丧母又生女（信息的同步性，不判）
        val yunRenChen = yShengNv.yuns.single { it.yunName.startsWith("壬辰") }
        assertEquals("1988-1997", yunRenChen.yearRange)
        assertEquals(listOf("运支辰与命局月支寅、日支卯成三会东方木局——三会之力大于三合；三会局在命局中不成立，大运流年命局出现有时以互绊论"), yunRenChen.yunZhiNotes)
        assertEquals(listOf("1995乙亥：流年干乙泄运干壬（运干壬生流年干乙）·力小（异性相生力小）"), yunRenChen.liuNianDuiYunNotes.filter { it.startsWith("1995乙亥") })
        assertTrue(
            "${yunRenChen.liuNianZhiNotes}",
            yunRenChen.liuNianZhiNotes.contains("1995乙亥：流年支亥合命局月支寅（寅亥合绊·六合·合化木）——寅增力、亥减力；然月支寅在原局已受制（很弱），亦减力（水多木漂）") &&
                yunRenChen.liuNianZhiNotes.contains("1995乙亥：流年支亥合命局日支卯（亥卯合绊·生地半合·合化木）——卯增力、亥减力"),
        )
        // 第十一章四节·例（未标题序，承「四、生女例」）绥凌田某 坤 戊申 癸亥 甲午 丁卯（**同盘重出**：第八章二例二「例2：坤、医院田某」、第十一章三节·婚姻 五、离婚 2）「2）、绥凌田某」——第三次，
        //   2026-12-31 到；讲义题「绥凌田某」——承「四、生女例」（「此年生一女儿」）；未题乾坤、未附生辰——大运「壬戌 辛酉 庚申 己未 戊午」逆排，戊（阳年）逆排为女，同前锚 1968-11-20 卯时；
        //   「午火食神为女儿，丁火伤官为儿子」——女命伤官为子、食神为女，与坤造合。**旺衰、格局皆合**（同前，不另计）：「甲木日元旺，取财官伤为用」「（身旺用财官伤）」）
        val tianZiNv = chartOf(s("戊"), b("申"), s("癸"), b("亥"), s("甲"), b("午"), s("丁"), b("卯"), fromYear = 1968, toYear = 1968)
        val dyTianZiNv = DaYunCalculator.compute(tianZiNv, Gender.FEMALE)
        val yTianZiNv = YunBoCalculator.analyze(tianZiNv, dyTianZiNv, Gender.FEMALE)
        assertEquals("1968-11-20T05:00", tianZiNv.birthDateTime.toString()) // 卯时——同前锚
        assertEquals("1973-01-23T05:00", dyTianZiNv.startDate.toString()) // 「出生后 4 年 2 个月 3 天起运」——辛酉运自 1983-01-23 至 1993-01-23
        assertEquals("身旺", yTianZiNv.wangShuai) // 「甲木日元旺」——同前
        assertEquals("身旺格（扶抑）", yTianZiNv.geJu) // 「（身旺用财官伤）」——同前
        // 「局中午火，丁火皆为子女星」（「女子星」——子女星）——子女取法之注：女命伤官为子——日支午、时干丁；【称异】师以午火为食神（女命食神为女）、丁火为伤官——
        //   地支十神以支之阴阳论（午阳支对甲阳干→食神），引擎以午本气丁为伤官——「食神为女：局中无」，与师「午火食神为女儿」不合（地支十神之阴阳，待师示）
        assertEquals("伤官", tenGodOfBranch(tianZiNv.dayPillar.stem, tianZiNv.dayPillar.branch).chinese)
        assertTrue(
            yTianZiNv.liuQinNotes[5],
            yTianZiNv.liuQinNotes[5].contains(
                "女命：子——伤官为子：日支午（用神；地支主内——内部环境；受制1次、得生2次；季令处死之地）、时干丁（用神；天干主外——外部环境；得坐下时支卯之生、得日干甲之生；季令处死之地）；女——食神为女：局中无；",
            ),
        )
        // 「生男生女视大运流年对命局作用而定」——总说之明文（已有）；「辛酉大运」——1983–1992（交脱 1993-01-23）：「运干辛生月干癸·力大」「运干辛克日干甲·力小」「运支酉冲命局时支卯」
        val yunXinYou3 = yTianZiNv.yuns.single { it.yunName.startsWith("辛酉") }
        assertEquals("1983-1992", yunXinYou3.yearRange)
        assertTrue(yunXinYou3.yunGanNotes.contains("运干辛生月干癸·力大（同性相生力大）"))
        assertEquals(listOf("运支酉冲命局时支卯（卯酉相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"), yunXinYou3.yunZhiNotes)
        // 「癸酉年」——1993（节气自 1993-02-04）在辛酉运交脱（1993-01-23）之后，引擎系于庚申运 1993–2002——**运年之界差一月余，存疑待问**（公历 1993 年 1 月 1–23 日仍在辛酉运；不改起运凑师）；
        //   「癸水忌神逢生虽然不吉」——「流年干癸帮月干癸（同属水）」「流年支酉生命局月支亥·金生水」（正印于身旺格为忌）；「癸水旺生甲木日元」——「流年干癸生日干甲·力小（异性相生力小）」；
        //   「甲木日元旺可以生午火时神」（「时神」疑当作「食神」）——「日干甲坐日支午——甲木生午火，甲木被坐下午火化泄」；
        //   「癸水旺克时干丁火不吉」「丁火……被制」——「流年干癸克时干丁·力大（同性相克力大）」「流年干癸冲命局时干丁：丁癸相冲……」✓
        //   （命局中月干癸与时干丁不相邻——引擎不列癸克丁，师以癸旺论之，称异）；「午火……却逢生」——命局「时支卯木生日支午火」「日干甲木生日支午火」，
        //   是年「流年支酉冲命局时支卯」；「此年生一女儿」——应期不判
        val yunGengShen3 = yTianZiNv.yuns.single { it.yunName.startsWith("庚申") }
        assertEquals("1993-2002", yunGengShen3.yearRange)
        assertTrue("${yunGengShen3.liuNianDuiYunNotes}", yunGengShen3.liuNianDuiYunNotes.contains("1993癸酉：流年支酉帮运支申（同属金）")) // 引擎以癸酉年系于庚申运
        assertTrue(
            "${yunGengShen3.liuNianGanNotes}",
            yunGengShen3.liuNianGanNotes.containsAll(
                listOf("1993癸酉：流年干癸帮月干癸（同属水）", "1993癸酉：流年干癸生日干甲·力小（异性相生力小）", "1993癸酉：流年干癸克时干丁·力大（同性相克力大）"),
            ),
        )
        assertTrue("${yunGengShen3.liuNianZhiShengKeNotes}", yunGengShen3.liuNianZhiShengKeNotes.contains("1993癸酉：流年支酉生命局月支亥·金生水"))
        assertTrue(
            "${yunGengShen3.liuNianNotes}",
            yunGengShen3.liuNianNotes.contains("1993癸酉：流年干癸冲命局时干丁：丁癸相冲——相冲双方均减力，旺者减力小，弱者减力大（丁之火力弱，减力大）"),
        )
        assertTrue(
            "${yunGengShen3.liuNianZhiNotes}",
            yunGengShen3.liuNianZhiNotes.contains("1993癸酉：流年支酉冲命局时支卯（卯酉相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        assertTrue("${yTianZiNv.huaNotes}", yTianZiNv.huaNotes.contains("日干甲坐日支午——甲木生午火，甲木被坐下午火化泄"))
        assertEquals("时支卯木生日支午火·力小（异性相生力小）", yTianZiNv.zhiYong.first { it.pair == "日支午—时支卯" }.text)
        // 第十一章四节·例（未标题序，承「四、生女例」）绥凌董某 乾 丁未 甲辰 庚子 丙子（**新盘**，2027-01-01 到；讲义题「绥凌董某」——承「四、生女例」（「此年只能生女儿」）；未题乾坤、未附生辰——
        //   大运「癸卯 壬寅 辛丑 庚子 己亥」逆排，丁（阴年）逆排为男——乾造（「子水食神（儿子）」合男命食神为子）。**旺衰合、格局合**：「月令辰土空亡，庚金日元从弱」「（从弱格）」）
        val dongMou = chartOf(s("丁"), b("未"), s("甲"), b("辰"), s("庚"), b("子"), s("丙"), b("子"), fromYear = 1967, toYear = 1968)
        val dyDongMou = DaYunCalculator.compute(dongMou, Gender.MALE)
        val yDongMou = YunBoCalculator.analyze(dongMou, dyDongMou, Gender.MALE)
        assertEquals("1967-04-06T00:00", dongMou.birthDateTime.toString()) // 子时（零时；同柱另见 1907-04-21——其乾造辛丑运 1932–1941 亦含丁丑年 1937）
        assertEquals("出生后 0 年 0 个月 21 天起运", dyDongMou.qiYunText)
        assertEquals("1967-04-27T00:00", dyDongMou.startDate.toString())
        assertEquals(
            listOf("癸卯运1967-1976", "壬寅运1977-1986", "辛丑运1987-1996", "庚子运1997-2006", "己亥运2007-2016"),
            yDongMou.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 逆排——讲义「癸卯 壬寅 辛丑 庚子 己亥」；辛丑运交脱 1997-04-27
        assertEquals(
            listOf("伤官", "食神", "劫财", "比肩", "正印"),
            listOf("癸", "壬", "辛", "庚", "己").map { tenGodOfStem(dongMou.dayPillar.stem, s(it)).chinese },
        ) // 运之十神「伤 食 劫 比 印」
        assertEquals(listOf("正官", "偏财", "七杀"), listOf("丁", "甲", "丙").map { tenGodOfStem(dongMou.dayPillar.stem, s(it)).chinese }) // 「官 才 日元 杀」
        assertEquals("日柱庚子属甲午旬——旬空辰巳（局中月支辰空亡）——月令辰空亡，以年支未为令", yDongMou.xunKongNote) // 「（辰巳空）」「月令辰土空亡」
        assertEquals("月支辰空亡——月令为地方官，可以没有：月支等于没有，日元的旺衰以年支未来确定，分析时与其他一样，看成弱即可（2）；月令空亡，年支与日支也不直接发生作用（7）", yDongMou.kongWangNotes[0])
        // 「庚金日元从弱」——**旺衰合**：身弱（以年支未为令——未戌为干土，不生金，不以印论）；「（从弱格）」——**格局合**：从弱格·从官杀、从食伤（从儿）——
        //   月支辰空亡等于没有、年支未不邻日支不直接生身——生扶皆无力（所从之名师未言）
        assertEquals("身弱", yDongMou.wangShuai)
        assertEquals(
            "第七章·一：月令为命局干支旺衰之主宰——庚金以年支未为令（月令辰空亡），令为日主之印枭——未戌为干土，不生金而其中藏火克金，不以印论（第二章·地支作用·1、第六章·7），以弱论：日主弱",
            yDongMou.wangShuaiNote,
        )
        assertEquals("从弱格·从官杀、从食伤（从儿）", yDongMou.geJu)
        assertTrue(
            yDongMou.geJuNotes[0],
            yDongMou.geJuNotes[0].endsWith(
                "本局：日元弱而无有力之生扶——月支辰（空亡——等于没有，分析旺衰时不予考虑，看成弱（第十章四节·一（一）2））；克泄耗：从官杀（官杀）2字、从财（财）1字、从食伤（食伤）2字——从其旺者：从弱格·从官杀、从食伤（从儿）。",
            ),
        )
        assertEquals("财·官·伤（抑制日元）：年干丁（正官）、月干甲（偏财）、日支子（伤官）、时干丙（七杀）、时支子（伤官）", yDongMou.yongShenNotes[2])
        assertEquals("印枭·比劫（扶持日元）：月支辰（偏印）", yDongMou.yongShenNotes[1]) // 空亡之月支——另列于生扶之列，格局不以力论
        assertEquals("另列（五行之名虽为比劫、印枭而不帮扶）：年支未（正印——未戌不生金）", yDongMou.yongShenNotes[3])
        // 「局中子水为子女星，子水食神泄日元庚金吉，子水食神克时干丙火不吉」——日支子、时支子泄日元庚金（「日干庚坐日支子——庚金生子水，庚金被坐下子水化泄」）、
        //   时支子克时干丙（「时支子水克时干丙火·力大（同性）」）✓；【称异】师曰「子水食神（儿子）」——子阳支对庚阳干曰食神（地支十神以支之阴阳论，累见）；
        //   引擎以子本气癸为伤官——子女注「男命：子——食神为子：局中无；女——伤官为女：日支子、时支子」——子女之男女与师相反（待师定）；「吉」「不吉」——吉凶不判；
        //   「生男生女视大运，流年作用决定」——总说明文
        assertEquals("伤官", tenGodOfBranch(dongMou.dayPillar.stem, dongMou.dayPillar.branch).chinese)
        assertTrue("${yDongMou.liuQinNotes[5]}", yDongMou.liuQinNotes[5].contains("男命：子——食神为子：局中无；女——伤官为女：日支子（用神；地支主内——内部环境；得生1次；季令处死之地）、时支子（用神；地支主内——内部环境；不受制、不得生；季令处死之地）；"))
        assertTrue("${yDongMou.huaNotes}", yDongMou.huaNotes.contains("日干庚坐日支子——庚金生子水，庚金被坐下子水化泄"))
        assertTrue("${yDongMou.tongZhuNotes}", yDongMou.tongZhuNotes.contains("时支子水克时干丙火·力大（同性）——地支作用天干，时干丙减力"))
        assertTrue("${yDongMou.tongZhuNotes}", yDongMou.tongZhuNotes.contains("月干甲木克月支辰土·力大（同性）——天干作用地支，月支辰减力")) // 「月干甲木克辰土有力」
        // 「辛丑大运，辛金合绊时干丙火」——辛丑运 1987–1996：「运干辛合命局时干丙（丙辛合化水）……」✓；运支丑冲年支未、合日支子、时支子；「丙火被制庚金变旺生子水有力，此运力子女」
        //   （「力」疑当作「利」）——取象与推断之链，不判；「丁丑年」——1997（节气自 1997-02-04）在辛丑运交脱（1997-04-27）之前两个余月——**与师言合**（引擎整年系于庚子运，
        //   其对命局之条如下）；「丑土冲年支未土，未土受伤」✓；「丁火无力这样一来月干甲木克辰土有力，辰土被制子水食神获救」——取象与推断之链（月支辰空亡：命局「子辰合绊……
        //   然月支辰空亡……不计日支子减力」），不判；「丑土合绊子水不吉」——「流年支丑合命局日支子（子丑合绊·六合·合化土）——两方均减力」「流年支丑合命局时支子（……）」✓；
        //   「子水食神（儿子）被制此年只能生女儿」——应期不判
        val yunXinChou = yDongMou.yuns.single { it.yunName.startsWith("辛丑") }
        assertEquals("1987-1996", yunXinChou.yearRange)
        assertEquals("运干辛合命局时干丙（丙辛合化水）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", yunXinChou.heNote)
        assertEquals(listOf("运干辛克月干甲·力小（异性相克力小）", "运干辛帮日干庚（同属金）"), yunXinChou.yunGanNotes)
        assertEquals(
            listOf(
                "运支丑冲命局年支未（丑未相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
                "运支丑合命局日支子（子丑合绊·六合·合化土）——两方均减力",
                "运支丑合命局时支子（子丑合绊·六合·合化土）——两方均减力",
            ),
            yunXinChou.yunZhiNotes,
        )
        val yunGengZi = yDongMou.yuns.single { it.yunName.startsWith("庚子") }
        assertEquals("1997-2006", yunGengZi.yearRange) // 丁丑年 1997 整年系于庚子运——辛丑运交脱 1997-04-27，丁丑年立春后两个余月仍在辛丑运
        assertTrue("${yunGengZi.liuNianZhiNotes}", yunGengZi.liuNianZhiNotes.contains("1997丁丑：流年支丑冲命局年支未（丑未相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        assertTrue(
            "${yunGengZi.liuNianZhiNotes}",
            yunGengZi.liuNianZhiNotes.containsAll(listOf("1997丁丑：流年支丑合命局日支子（子丑合绊·六合·合化土）——两方均减力", "1997丁丑：流年支丑合命局时支子（子丑合绊·六合·合化土）——两方均减力")),
        )
        assertTrue("${yunGengZi.liuNianZhiShengKeNotes}", yunGengZi.liuNianZhiShengKeNotes.contains("1997丁丑：流年支丑帮命局月支辰（同属土）"))
        assertTrue(
            "${yunGengZi.liuNianGanNotes}",
            yunGengZi.liuNianGanNotes.containsAll(listOf("1997丁丑：流年干丁帮年干丁（同属火）", "1997丁丑：流年干丁泄月干甲（月干甲生流年干丁）·力小（异性相生力小）", "1997丁丑：流年干丁克日干庚·力小（异性相克力小）", "1997丁丑：流年干丁帮时干丙（同属火）")),
        )
        assertTrue("${yunGengZi.liuNianLaiYunNotes}", yunGengZi.liuNianLaiYunNotes.contains("1997丁丑：命局之干支来到流年上——流年干丁即命局年干丁、支丑不在命局"))
        run {
            val old = YongShenCalculator.analyze(dongMou)
            val strength = StrengthEngine.analyze(dongMou)
            val teShu = TeShuGeJuCalculator.analyze(dongMou)
            val jb = JinBiaoCalculator.analyze(dongMou, null, Gender.MALE)
            println("[云博第十一章四节·例 绥凌董某 乾] ${dongMou.birthDateTime} ${dongMou.fullBazi}｜云博：${yDongMou.wangShuai}｜${yDongMou.geJu}｜${yDongMou.xunKongNote}")
            println(
                "[云博第十一章四节·例 绥凌董某 乾·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章四节·例（未标题序，承「四、生女例」）绥凌史某 坤 乙巳 壬午 己未 庚午（**新盘**，2027-01-02 到；讲义题「绥凌史某」——承「四、生女例」（「到辛巳年才生一女儿」）；与三节七之2 绥凌史某 乙卯 戊子 丙辰 乙未 同名异盘；
        //   未题乾坤、未附生辰——大运「癸未 甲申 乙酉 丙戌 丁亥」顺排，乙（阴年）顺排为女——坤造（「此女」）。**旺衰合、格局合**（旺衰之合赖**『令之同柱干克令者虚浮无根又为邻干所化泄，不任克』**——feat b0d85ce 据此盘而落）：
        //   「己土日元生于午月旺，月干壬水无根又被年干乙木化泄，时干庚金生于午月弱，己土日元从强。时干庚金生于午月弱不能泄身为用。从强用印比，财官伤为忌。
        //   局中庚金为子女星，日支未土合绊时支午火，午火被制不克庚金不吉。庚金在局中不受制泄日元己土不吉，此命日后定为子女操心。只有庚金被制时方可怀孕。
        //   丙戌大运，庚辰年，丙火克庚金怀孕。丙戌大运，辛巳年生一女儿。实际此女结婚已经10 年，多方治疗也未怀孕，到辛巳年才生一女儿。」）
        val shiMou268 = chartOf(s("乙"), b("巳"), s("壬"), b("午"), s("己"), b("未"), s("庚"), b("午"), fromYear = 1965, toYear = 1966)
        val dyShiMou268 = DaYunCalculator.compute(shiMou268, Gender.FEMALE)
        val yShiMou268 = YunBoCalculator.analyze(shiMou268, dyShiMou268, Gender.FEMALE)
        assertEquals("1965-07-04T11:00", shiMou268.birthDateTime.toString()) // 午时（1905 年无此盘）
        assertEquals("出生后 1 年 0 个月 27 天起运", dyShiMou268.qiYunText)
        assertEquals("1966-07-31T11:00", dyShiMou268.startDate.toString())
        assertEquals(
            listOf("癸未运1966-1975", "甲申运1976-1985", "乙酉运1986-1995", "丙戌运1996-2005", "丁亥运2006-2015"),
            yShiMou268.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——讲义「癸未 甲申 乙酉 丙戌 丁亥」；丙戌运含庚辰年 2000、辛巳年 2001
        assertEquals(
            listOf("偏财", "正官", "七杀", "正印", "偏印"),
            listOf("癸", "甲", "乙", "丙", "丁").map { tenGodOfStem(shiMou268.dayPillar.stem, s(it)).chinese },
        ) // 运之十神「才 官 杀 印 枭」
        assertEquals(listOf("七杀", "正财", "伤官"), listOf("乙", "壬", "庚").map { tenGodOfStem(shiMou268.dayPillar.stem, s(it)).chinese }) // 「杀 财 日元 伤」
        assertEquals("日柱己未属甲寅旬——旬空子丑", yShiMou268.xunKongNote) // 讲义括注「（辰巳空）」讹——己未属甲寅旬；局中子丑不现，无空亡
        assertTrue("${yShiMou268.kongWangNotes}", yShiMou268.kongWangNotes.isEmpty())
        // 「己土日元生于午月旺」——**旺衰合**（feat b0d85ce 落地后）：月令午为午未合绊所伤一次、为同柱之月干壬所克一次——月干壬虚浮无根（坐午不比不生）
        //   又为年干乙所化泄，不任克、不计——净受伤一次，「月令一次受伤应占50%，加上日干己土自身所占的比例——属旺（第七章例一）」；落地前计二次受伤判弱
        assertEquals("身旺", yShiMou268.wangShuai)
        assertEquals(
            "第七章·二：月令帮扶日元——己土生午月，令为日主之印枭，决定了日干有50%的旺之可能；月支午在局中受伤一次（午未合绊（六合·合化土）——月支午减力、日支未增力 → 减力；" +
                "月干壬水克月支午火（同柱干克支） → 受克（减力））（力度簿计二次受制——既逢生又受制，作用相互抵消，净受伤1次：第七章·七）；" +
                "其中月干壬水克月支午——克者虚浮无根、又为邻干所化泄，不任克，不计（第七章·七；第十一章四节·例 绥凌史某〔坤〕乙巳 壬午 己未 庚午「月干壬水无根又被年干乙木化泄」——【基线，待师示】）" +
                "——月令一次受伤应占50%，加上日干己土自身所占的比例——属旺（第七章例一）：日主旺",
            yShiMou268.wangShuaiNote,
        )
        assertEquals(2, yShiMou268.zhiLiDu.first { it.label == "月支午" }.zhi) // 力度簿照记二次受制（判法唯施于旺衰之判）
        assertEquals("月干壬生年干乙——壬水生乙木，月干壬水被年干乙木化泄", yShiMou268.ganHuaNotes.first()) // 「月干壬水无根又被年干乙木化泄」
        assertEquals("月干壬水克月支午火·力大（同性）——天干作用地支，月支午减力", yShiMou268.tongZhuNotes.first())
        // 「己土日元从强」「（从强格）」「从强用印比，财官伤为忌」——**格局合**：从强格·从印——生扶四字（巳午未午），财官伤皆无力（年干乙不贴日干；月干壬虚浮无根、被化泄；
        //   「时干庚金生于午月弱不能泄身为用」——时干庚虚浮无根）；用神忌神栏自 fix ebd34c3 起依格局立言、断语末句自 fix e7f0319 起亦然（原曰「本局身旺格：用神为财、官、伤」「用神：财、官、伤（身旺）」，与格局之名相抵）
        assertEquals("从强格·从印", yShiMou268.geJu)
        assertTrue(
            yShiMou268.geJuNotes[0],
            yShiMou268.geJuNotes[0].endsWith("本局：日元旺，生扶4字（年支巳、月支午、日支未、时支午），财官皆无力——年干乙、月干壬——从强格·从印。"),
        )
        assertTrue(
            yShiMou268.yongShenNotes[0],
            yShiMou268.yongShenNotes[0].endsWith("本局从强格·从印：用神为印枭、比劫（扶持日元），忌神为财、官、伤（第八章·一「身弱格或从强格：那么扶持日元的印枭、比劫为用神」——格局之判为【基线】，待师示）。"),
        )
        assertEquals("印枭·比劫（扶持日元）：年支巳（正印）、月支午（偏印）、日支未（比肩）、时支午（偏印）", yShiMou268.yongShenNotes[2]) // 「从强用印比」
        assertEquals("财·官·伤（抑制日元）：年干乙（七杀）、月干壬（正财）、时干庚（伤官）", yShiMou268.yongShenNotes[1]) // 「财官伤为忌」
        assertTrue(
            "${yShiMou268.duanYu}",
            yShiMou268.duanYu.endsWith("地支受制：月支午二次受制、时支午受制一次。用神：印枭、比劫（从强格——第八章·一「身弱格或从强格：那么扶持日元的印枭、比劫为用神」）。"),
        )
        // 「局中庚金为子女星」——时干庚为伤官，女命伤官为子：子女取法之注「女命：子——伤官为子：时干庚（忌神；……为坐下时支午所克、得日干己之生……）；女——食神为女：局中无」
        //   ——从强格：食伤为忌✓；「日支未土合绊时支午火」——「午未合绊（六合·合化土）——日支未增力、时支午减力」✓；「午火被制不克庚金不吉」「庚金在局中不受制」——
        //   称异：引擎仍记「时支午火克时干庚金·力大（同性）——地支作用天干，时干庚减力」（同柱支克干不以受制一次而废——「受制之支不克其干」唯此一例，未落）；「不吉」「泄日元己土不吉」——
        //   「日干己生时干庚——己土生庚金，日干己土被时干庚金化泄」✓，吉凶不判；「此命日后定为子女操心」「只有庚金被制时方可怀孕」——取象与应期，不判
        assertEquals("伤官", tenGodOfStem(shiMou268.dayPillar.stem, s("庚")).chinese)
        assertEquals(6, yShiMou268.liuQinNotes.size)
        assertTrue(
            yShiMou268.liuQinNotes[5],
            yShiMou268.liuQinNotes[5].contains("女命：子——伤官为子：时干庚（忌神；天干主外——外部环境；为坐下时支午所克、得日干己之生；季令处死之地）；女——食神为女：局中无；"),
        )
        assertEquals("午未合绊（六合·合化土）——日支未增力、时支午减力〔第十章·二：相合为双方均受伤，时支午旺受伤力轻、日支未弱受伤力重〕", yShiMou268.zhiYong.first { it.pair == "日支未—时支午" }.text)
        assertEquals(1, yShiMou268.zhiLiDu.first { it.label == "时支午" }.zhi)
        assertTrue("${yShiMou268.tongZhuNotes}", yShiMou268.tongZhuNotes.contains("时支午火克时干庚金·力大（同性）——地支作用天干，时干庚减力"))
        assertTrue("${yShiMou268.ganHuaNotes}", yShiMou268.ganHuaNotes.contains("日干己生时干庚——己土生庚金，日干己土被时干庚金化泄"))
        // 「丙戌大运，庚辰年，丙火克庚金怀孕」——丙戌运 1996–2005 含庚辰年 2000✓；「丙火克庚金」——「运干丙克时干庚·力大（同性相克力大）」✓、「运干丙克流年干庚·力大」；
        //   「丙戌大运，辛巳年生一女儿」——2001 辛巳：「流年干辛泄日干己（日干己生流年干辛）·力大（同性相生力大）」「流年干辛帮时干庚（同属金）」「流年干辛合运干丙（丙辛合化水）」——
        //   流年干辛为食神（女命食神为女）；「怀孕」「生一女儿」——应期不判
        val yunBingXu268 = yShiMou268.yuns.single { it.yunName.startsWith("丙戌") }
        assertEquals("1996-2005", yunBingXu268.yearRange)
        assertEquals(listOf("运干丙泄年干乙（年干乙生运干丙）·力小（异性相生力小）", "运干丙生日干己·力小（异性相生力小）", "运干丙克时干庚·力大（同性相克力大）"), yunBingXu268.yunGanNotes)
        assertTrue("${yunBingXu268.liuNianDuiYunNotes}", yunBingXu268.liuNianDuiYunNotes.contains("2000庚辰：运干丙克流年干庚·力大（同性相克力大）"))
        assertTrue("${yunBingXu268.liuNianGanNotes}", yunBingXu268.liuNianGanNotes.contains("2000庚辰：流年干庚帮时干庚（同属金）"))
        assertTrue("${yunBingXu268.liuNianGanNotes}", yunBingXu268.liuNianGanNotes.contains("2001辛巳：流年干辛泄日干己（日干己生流年干辛）·力大（同性相生力大）"))
        assertTrue("${yunBingXu268.liuNianGanNotes}", yunBingXu268.liuNianGanNotes.contains("2001辛巳：流年干辛帮时干庚（同属金）"))
        assertTrue("${yunBingXu268.liuNianDuiYunNotes}", yunBingXu268.liuNianDuiYunNotes.contains("2001辛巳：流年干辛合运干丙（丙辛合化水）——运与年之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        assertEquals("食神", tenGodOfStem(shiMou268.dayPillar.stem, s("辛")).chinese) // 辛巳年之流年干辛——食神（女命食神为女）
        run {
            val old = YongShenCalculator.analyze(shiMou268)
            val strength = StrengthEngine.analyze(shiMou268)
            val teShu = TeShuGeJuCalculator.analyze(shiMou268)
            val jb = JinBiaoCalculator.analyze(shiMou268, null, Gender.FEMALE)
            println("[云博第十一章四节·例 绥凌史某 坤] ${shiMou268.birthDateTime} ${shiMou268.fullBazi}｜云博：${yShiMou268.wangShuai}｜${yShiMou268.geJu}｜${yShiMou268.xunKongNote}")
            println(
                "[云博第十一章四节·例 绥凌史某 坤·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章四节·五 克子女例 绥凌李某 乾 丙午 戊戌 己未 丙寅（**同盘重出**：第十章三节·六亲作用论 例1 绥凌李某——第二次，2027-01-02 到；讲义题「五、克子女例」「绥凌李某」——「五」之目自此开讲；
        //   同前锚 1966-10-27 寅时、乾造；**旺衰、格局皆合**（同前，不另计）：「从强格」。本段所增——「局中无伤食泄身，可断子女吉。但寅木官星为忌局中无伤食制官可断子女在寅木方面不吉。
        //   吉凶视大运流年来定。辛丑大运，辛金食神合绊局中丙火不吉，伤食在此运启了坏作用，此运定克子女。实际此人在新丑大运中生一男孩患先天性疾病，后又有一孩子流产。
        //   壬寅大运，壬午年，午火泄寅木官星大吉，此年生一男孩健康。壬寅大运不为克子女之运，生子女必健康。」）
        val keZiNv = chartOf(s("丙"), b("午"), s("戊"), b("戌"), s("己"), b("未"), s("丙"), b("寅"), fromYear = 1966, toYear = 1966)
        val dyKeZiNv = DaYunCalculator.compute(keZiNv, Gender.MALE)
        val yKeZiNv = YunBoCalculator.analyze(keZiNv, dyKeZiNv, Gender.MALE)
        assertEquals("1966-10-27T03:00", keZiNv.birthDateTime.toString()) // 寅时——同前锚
        assertEquals("身旺", yKeZiNv.wangShuai) // 同前
        assertEquals("从强格·从比", yKeZiNv.geJu) // 「（从强格）」——同前（「木命从强格」之「木命」疑讹——己土日主）
        assertEquals("日柱己未属甲寅旬——旬空子丑", yKeZiNv.xunKongNote) // 「（子丑空）」——合（局中子丑不现）
        assertEquals(
            listOf("比肩", "伤官", "食神", "正财", "偏财"),
            listOf("己", "庚", "辛", "壬", "癸").map { tenGodOfStem(keZiNv.dayPillar.stem, s(it)).chinese },
        ) // 运之十神「比 伤 食 财 才」
        // 「局中无伤食泄身」——本气无金；「寅木官星为忌」——从强格官为忌（「财·官·伤（抑制日元）：时支寅（正官）」）；子女注（feat cc32e9a／a5058aa）：
        //   ①四土所藏——月支戌藏辛（食神）亦列（师曰「局中无伤食」——戌藏辛师未言，称异）；②大运之食伤——「辛丑运（运干辛、运支丑藏干辛——食神）」「庚子运（运干庚——伤官）」
        //   ——师「辛金食神合绊局中丙火不吉，伤食在此运启了坏作用」：**『大运之食伤亦为子女星』之第二例所本**（首例 四节·四 生女例 上集镇王某）；
        //   「可断子女在寅木方面不吉」——总说「子女在那方面启坏作用就应那方面的坏事」之「那方面」＝子女星所不制之官星（取象，不判）；「吉凶视大运流年来定」——应期
        assertEquals(6, yKeZiNv.liuQinNotes.size)
        val ziNvKe = yKeZiNv.liuQinNotes[5]
        assertTrue(ziNvKe, ziNvKe.contains("男命：子——食神为子：局中无；女——伤官为女：局中无；局中本气无食伤之字——四土（辰戌丑未）所藏之食伤亦代表子女星"))
        assertTrue(ziNvKe, ziNvKe.contains("子——食神为子：月支戌（藏干辛——食神；忌神；地支主内——内部环境；得生1次；季令处相之地）；女——伤官为女：藏干亦无；"))
        assertTrue(ziNvKe, ziNvKe.contains("大运之食伤亦为子女星"))
        assertTrue(ziNvKe, ziNvKe.contains("子——食神为子：辛丑运（运干辛、运支丑藏干辛——食神）；女——伤官为女：庚子运（运干庚——伤官）；"))
        assertEquals("财·官·伤（抑制日元）：时支寅（正官）", yKeZiNv.yongShenNotes[1]) // 「寅木官星为忌」
        assertEquals("时支寅木克日支未土·力小（异性相克力小）", yKeZiNv.zhiYong.first { it.pair == "时支寅—日支未" }.text) // 前见「寅木又克日支未土启了坏作用」
        // 「辛丑大运，辛金食神合绊局中丙火不吉」——辛丑运 1990–1999：「运干辛合命局年干丙、时干丙（丙辛合化水）……」✓；「此运定克子女」「生一男孩患先天性疾病」
        //   「后又有一孩子流产」——应期与应事，不判（「新丑大运」疑当作「辛丑」）；运支丑与月支戌互刑、冲日支未；运支丑虽在旬空而不为空
        val yunXinChouKe = yKeZiNv.yuns.single { it.yunName.startsWith("辛丑") }
        assertEquals("1990-1999", yunXinChouKe.yearRange)
        assertEquals("运干辛合命局年干丙、时干丙（丙辛合化水）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", yunXinChouKe.heNote)
        assertEquals(listOf("运干辛泄月干戊（月干戊生运干辛）·力小（异性相生力小）", "运干辛泄日干己（日干己生运干辛）·力大（同性相生力大）"), yunXinChouKe.yunGanNotes)
        assertEquals("运支丑虽在旬空——大运支出现空亡不为空（第十章四节·一（一）4）", yunXinChouKe.yunKongNote)
        // 「壬寅大运，壬午年，午火泄寅木官星大吉」——壬寅运 2000–2009 含壬午年 2002✓；运支寅即命局时支寅（来到大运上）；2002「流年支午合命局时支寅（寅午合绊·生地半合·合化火）
        //   ——午增力、寅减力」✓；并「流年支午与命局月支戌、时支寅成三合火局……」「流年干壬冲命局年干丙、时干丙」；「此年生一男孩健康」「壬寅大运不为克子女之运，生子女必健康」——应期，不判
        val yunRenYinKe = yKeZiNv.yuns.single { it.yunName.startsWith("壬寅") }
        assertEquals("2000-2009", yunRenYinKe.yearRange)
        assertEquals("命局之干支来到大运上（第十章三节四）：运干壬不在命局、支寅即命局时支寅——运岁干支与大运流年直接作用时，以命局之干支被作用论", yunRenYinKe.laiYunNote)
        assertTrue(
            "${yunRenYinKe.liuNianZhiNotes}",
            yunRenYinKe.liuNianZhiNotes.contains("2002壬午：流年支午合命局时支寅（寅午合绊·生地半合·合化火）——午增力、寅减力"),
        )
        assertTrue(
            "${yunRenYinKe.liuNianZhiNotes}",
            yunRenYinKe.liuNianZhiNotes.contains("2002壬午：流年支午与命局月支戌、时支寅成三合火局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）"),
        )
        assertTrue(yunRenYinKe.liuNianNotes.contains("2002壬午：流年干壬冲命局年干丙、时干丙：丙壬相冲——相冲双方均减力，旺者减力小，弱者减力大（壬之水力弱，减力大）"))
        assertTrue(yunRenYinKe.liuNianLaiYunNotes.contains("2002壬午：命局之干支来到流年上——流年干壬不在命局、支午即命局年支午"))
        assertTrue(yunRenYinKe.liuNianDuiYunNotes.contains("2002壬午：流年支午合运支寅（寅午合绊·生地半合·合化火）——午增力、寅减力"))
        // 第十一章四节·例（未标题序，承「五、克子女例」）绥凌庄某（父）乾 甲寅 戊辰 丙申 庚寅＋其子 戊寅 壬戌 辛丑 戊子（2027-01-02 到；讲义题「绥凌庄某」——承「五、克子女例」；**两盘皆同盘重出**：
        //   父＝第十章三节 例一 绥凌庄某（第二次）；子＝第七章七例3 上集镇庄某／第十章二节七例2 绥凌某儿童庄某（第三次）；未题乾坤、未附生辰——父：大运「（己）巳 庚午 辛未 壬申 癸酉」顺排，甲（阳年）顺排为男——乾造，
        //   同前锚 1974-04-25 寅时；子：同前锚 1998-10-21 零时。**父：旺衰合、格局不合（同前，不另计）**；**子：旺衰、格局皆合（同前，不另计）**）
        val zhuangFu270 = chartOf(s("甲"), b("寅"), s("戊"), b("辰"), s("丙"), b("申"), s("庚"), b("寅"), fromYear = 1974, toYear = 1975)
        val dyZhuangFu270 = DaYunCalculator.compute(zhuangFu270, Gender.MALE)
        val yZhuangFu270 = YunBoCalculator.analyze(zhuangFu270, dyZhuangFu270, Gender.MALE)
        assertEquals("1974-04-25T03:00", zhuangFu270.birthDateTime.toString()) // 寅时——同前锚
        assertEquals("身旺", yZhuangFu270.wangShuai) // 「丙火日元生于寅年旺」——同前
        assertEquals("从强格·从印", yZhuangFu270.geJu) // **格局不合**（同前）：师两见皆曰「身旺不从」「身旺用财官伤」；今明言「坐下申金一次受伤为用」
        assertEquals("日柱丙申属甲午旬——旬空辰巳（局中月支辰空亡）——月令辰空亡，以年支寅为令", yZhuangFu270.xunKongNote) // 「月令辰土空亡」
        assertEquals(
            listOf("伤官", "偏财", "正财", "七杀", "正官"),
            listOf("己", "庚", "辛", "壬", "癸").map { tenGodOfStem(zhuangFu270.dayPillar.stem, s(it)).chinese },
        ) // 运之十神「伤 才 财 杀 官」——讲义首运脱天干「己」（前见作「己巳」）
        assertEquals(2, yZhuangFu270.zhiLiDu.first { it.label == "日支申" }.zhi) // 引擎计日支申二次受伤：时支寅申冲、日干丙火克申（同柱干克支）——师曰「一次」
        assertEquals("寅申相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（日支申弱，受伤）", yZhuangFu270.zhiYong.first { it.pair == "日支申—时支寅" }.text)
        assertTrue("${yZhuangFu270.tongZhuNotes}", yZhuangFu270.tongZhuNotes.contains("日干丙火克日支申金·力大（同性）——天干作用地支，日支申减力"))
        // 判语加注（fix 1a9f2f3）：实验四读皆翻相合之例，判法不落——师于名模林某以「被甲木盖头克」为日支之一伤，于此例则曰「一次受伤为用」——日干克坐支之伤计否，讲义不一
        assertTrue(
            "${yZhuangFu270.geJuNotes}",
            yZhuangFu270.geJuNotes[0].endsWith(
                "本局：日元旺，生扶3字（年干甲、年支寅、时支寅），财官皆无力——日支申、时干庚——从强格·从印。" +
                    "（日支申为日干丙所克——此伤计入净受伤；师于绥凌庄某「坐下申金一次受伤为用，身旺用财官伤」，于名模林某「日支戌土生于亥月弱又被甲木盖头克」——日干克坐支之伤计否，讲义不一，待师示）",
            ),
        )
        // 「局中戊土食神为儿子」——月干戊为食神，男命食神为子：子女注「男命：子——食神为子：月干戊（忌神；……为年干甲所克、得日干丙之生；季令处死之地）、月支辰（忌神；……空亡……）」
        //   （师未言月支辰亦食神；「忌神」——因从强格；若依师断身旺格则为用神）；「在局中弱」（季令处死之地）「又被年干……克制」——「甲克戊·力大（同性相克力大）」✓
        //   （「年干寅木」讹——前见作「年干甲木」）；「戊土食神有日元丙火相生」——「日干丙生月干戊——丙火生戊土，日干丙被月干戊化泄」✓
        assertEquals("食神", tenGodOfStem(zhuangFu270.dayPillar.stem, s("戊")).chinese) // 「局中戊土食神」
        assertEquals("食神", tenGodOfBranch(zhuangFu270.dayPillar.stem, zhuangFu270.monthPillar.branch).chinese) // 月支辰本气亦食神——师未言
        assertTrue(
            yZhuangFu270.liuQinNotes[5],
            yZhuangFu270.liuQinNotes[5].contains("男命：子——食神为子：月干戊（忌神；天干主外——外部环境；为年干甲所克、得日干丙之生；季令处死之地）、月支辰（忌神；地支主内——内部环境；空亡（等于没有，分析旺衰时不予考虑）、受制1次；季令处死之地）；"),
        )
        assertEquals("甲克戊·力大（同性相克力大）", yZhuangFu270.ganGuanXi[0].actions.single())
        assertEquals("丙生戊·力大（同性相生力大）", yZhuangFu270.ganGuanXi[1].actions.single())
        // 「辛未大运」——1998–2007 含辛巳年 2001、癸未年 2003✓；「辛金合绊日元丙火」——「运干辛合命局日干丙（丙辛合化水）」；「辛巳年，二辛金合绊日元丙火」——运干、流年干皆合日干丙✓；
        //   「戊土食神无生」——「流年干辛泄月干戊（月干戊生流年干辛）·力小」；「巳火合绊申金财星耗财」——「流年支巳合命局日支申（巳申合绊·六合·合化水）——两方均减力」✓；
        //   「癸水合绊戊土」——「流年干癸合命局月干戊（戊癸合化火）」✓；「此年儿子患白血病耗财数万元」「儿子有病依然严重」——应事与应期，不判
        val yunXinWei270 = yZhuangFu270.yuns.single { it.yunName.startsWith("辛未") }
        assertEquals("1998-2007", yunXinWei270.yearRange)
        assertEquals("运干辛合命局日干丙（丙辛合化水）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", yunXinWei270.heNote)
        assertTrue("${yunXinWei270.liuNianNotes}", yunXinWei270.liuNianNotes.contains("2001辛巳：流年干辛合命局日干丙（丙辛合化水）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        assertTrue("${yunXinWei270.liuNianZhiNotes}", yunXinWei270.liuNianZhiNotes.contains("2001辛巳：流年支巳合命局日支申（巳申合绊·六合·合化水）——两方均减力"))
        assertTrue("${yunXinWei270.liuNianNotes}", yunXinWei270.liuNianNotes.contains("2003癸未：流年干癸合命局月干戊（戊癸合化火）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        assertTrue("${yunXinWei270.liuNianDuiYunNotes}", yunXinWei270.liuNianDuiYunNotes.contains("2001辛巳：流年干辛帮运干辛（同属金）")) // 「二辛金」
        // 其子 戊寅 壬戌 辛丑 戊子（1998-10-21 零时，乾造——同前锚）：「辛金日元生于戌月弱」——身弱✓；「日支丑土看似二次受制……但是应有力」——「日支丑（生扶、净受伤2次（犹可用））」
        //   「日支虽二次受伤，制神皆受伤不任制，仍有生身之力（第七章·七例3）」✓；「时干戊土克子水」——「时干戊土克时支子水·力大（同性）」✓；「时干戊土虽弱但在局中不受制，
        //   可生辛金为用」——引擎以时干戊虚浮无根（坐下子不比不生）列无力之生扶（格局之合靠日支丑）——称异；「属身弱用印比」「（身弱用印比）」✓；「为夭命」——取象，不判
        val zhuangZi270 = chartOf(s("戊"), b("寅"), s("壬"), b("戌"), s("辛"), b("丑"), s("戊"), b("子"), fromYear = 1998, toYear = 1998)
        val dyZhuangZi270 = DaYunCalculator.compute(zhuangZi270, Gender.MALE)
        val yZhuangZi270 = YunBoCalculator.analyze(zhuangZi270, dyZhuangZi270, Gender.MALE)
        assertEquals("1998-10-21T00:00", zhuangZi270.birthDateTime.toString())
        assertTrue("${dyZhuangZi270.startDate}", dyZhuangZi270.startDate.toString().startsWith("2004")) // 「辛巳年命主尚未行运」——首运自 2004 起；壬午 2002、癸未 2003 亦在其前
        assertEquals("身弱", yZhuangZi270.wangShuai)
        assertEquals("身弱格（扶抑）", yZhuangZi270.geJu)
        assertEquals("印枭·比劫（扶持日元）：年干戊（正印）、日支丑（偏印）、时干戊（正印）", yZhuangZi270.yongShenNotes[1]) // 「身弱用印比」
        assertTrue("${yZhuangZi270.geJuNotes}", yZhuangZi270.geJuNotes[0].endsWith("本局：日元弱而犹有力之生扶——日支丑（生扶、净受伤2次（犹可用））；无力之生扶：年干戊（不贴日干，不直接生身）、时干戊（虚浮无根（坐下子不比不生））；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"))
        assertEquals("时干戊土克时支子水·力大（同性）——天干作用地支，时支子减力", yZhuangZi270.tongZhuNotes.last { it.startsWith("时干") })
        assertEquals("年支寅木克月支戌土·力大（同性相克力大）", yZhuangZi270.zhiYong.first { it.pair == "年支寅—月支戌" }.text) // 「寅木……不克月令戌土」之所反
        // 「太岁巳火刑年支寅木不吉，寅木受伤不克月令戌土，这样一来戌土刑日支丑土有力。此年命主患白血病严重。」——2001 辛巳（起运前）：「流年支巳与命局年支寅（寅巳）——巳火弱，论刑（木多火塞），两方均受伤」
        //   ✓（前见曰「巳火泄寅木」——称异，同前）；「壬午年，午火合绊戌土寅木冲时支子水大吉，丑土无伤此年病情好转」——2002 壬午：「流年支午合命局年支寅（寅午合绊……）」
        //   「流年支午合命局月支戌（午戌合绊……）」「流年支午冲命局时支子（子午相冲）」✓；「癸未年，癸水合绊戊土，未土冲丑土大凶此年病情又严重」——2003 癸未：
        //   「流年干癸合命局年干戊、时干戊（戊癸合化火）」「流年支未冲命局日支丑（丑未相冲）」✓；病情之吉凶——应事，不判
        assertEquals(
            listOf(
                "2001辛巳：流年支巳与命局年支寅（寅巳）——巳火弱，论刑（木多火塞），两方均受伤",
                "2002壬午：流年支午合命局年支寅（寅午合绊·生地半合·合化火）——午增力、寅减力",
                "2002壬午：流年支午合命局月支戌（午戌合绊·墓地半合·合化火）——戌增力、午减力；然月支戌在原局已受制（很弱），亦减力（火多土焦）",
                "2002壬午：流年支午冲命局时支子（子午相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
                "2002壬午：流年支午与命局年支寅、月支戌成三合火局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）",
                "2003癸未：流年支未与命局月支戌（未戌）——有时论刑、有时论帮扶（条件待授）",
                "2003癸未：流年支未冲命局日支丑（丑未相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤",
            ),
            yZhuangZi270.qiYunQianLiuNianZhi.filter { it.startsWith("2001") || it.startsWith("2002") || it.startsWith("2003") },
        )
        assertTrue("${yZhuangZi270.qiYunQianLiuNianGan}", yZhuangZi270.qiYunQianLiuNianGan.contains("2003癸未：流年干癸合命局年干戊、时干戊（戊癸合化火）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"))
        // 第十一章四节·例（未标题序，承「五、克子女例」）上集从某 乾 甲辰 戊辰 乙未 庚辰（**新盘**，2027-01-02 到；讲义题「上集从某」——承「五、克子女例」（「此命子女亦不吉」「此年丧一女儿」）；
        //   未题乾坤、未附生辰——大运「己巳 庚午 辛未 壬申 癸酉」顺排，甲（阳年）顺排为男——乾造（「此年结婚」以财星填实——男命以财为妻）。**旺衰合、格局合**（身弱·从弱格·从财）；
        //   判法无改、判语加注一处（从财格之判语缀「从财非必富」一条——引擎之注语，引师语为据：师「局中财星旺却不为富命」「此命为何不富，无官？ 易友按云博的分析方法可以断出」，其由讲义未明言）：
        //   「乙木日元从弱。
        //   局中财星旺却不为富命，此命子女亦不吉。时干庚金官星旺合身却为官很小，仅为小队队长。此命为何不富，无官？ 易友按云博的分析方法可以断出。局中无伤食星，未土之中藏火亦为子女星。
        //   庚午大运，戊辰年，辰土财星填实生庚金大吉此年结婚。
        //   辛未大运，丁丑流年，丁克辛不吉，此年丧一女儿。」）
        val congMou271 = chartOf(s("甲"), b("辰"), s("戊"), b("辰"), s("乙"), b("未"), s("庚"), b("辰"), fromYear = 1964, toYear = 1965)
        val dyCongMou271 = DaYunCalculator.compute(congMou271, Gender.MALE)
        val yCongMou271 = YunBoCalculator.analyze(congMou271, dyCongMou271, Gender.MALE)
        assertEquals("1964-04-16T07:00", congMou271.birthDateTime.toString()) // 辰时——甲辰年辰月之乙未日庚辰时近世唯此一解（1904-05-01 同柱另见；2024 年无此盘）
        assertEquals("出生后 6 年 6 个月 4 天起运", dyCongMou271.qiYunText)
        assertEquals("1970-10-20T07:00", dyCongMou271.startDate.toString())
        assertEquals(
            listOf("己巳运1970-1979", "庚午运1980-1989", "辛未运1990-1999", "壬申运2000-2009", "癸酉运2010-2019"),
            yCongMou271.yuns.take(5).map { it.yunName + it.yearRange },
        ) // 顺排——讲义「己巳 庚午 辛未 壬申 癸酉」；庚午运含戊辰年 1988、辛未运含丁丑年 1997
        assertEquals(
            listOf("偏财", "正官", "七杀", "正印", "偏印"),
            listOf("己", "庚", "辛", "壬", "癸").map { tenGodOfStem(congMou271.dayPillar.stem, s(it)).chinese },
        ) // 运之十神「才 官 杀 印 枭」
        assertEquals(listOf("劫财", "正财", "正官"), listOf("甲", "戊", "庚").map { tenGodOfStem(congMou271.dayPillar.stem, s(it)).chinese }) // 「劫 财 日元 官」
        assertEquals("日柱乙未属甲午旬——旬空辰巳（局中月支辰、时支辰空亡）——月令辰空亡，以年支辰为令", yCongMou271.xunKongNote) // 「（辰巳空）」
        // 「乙木日元从弱」——**旺衰合**：月令辰空亡以年支辰为令，令为日主之财——以弱论；年干甲不贴日干、不直接生身。
        //   〔2027-01-02 fix——六 无子例 藤州市王某 甲辰 戊辰 丙申 甲午 到后察出：年支与月支同字而月支空亡者，引擎原误作月令本位（读月支辰之力度簿、
        //   以年支辰之比和帮扶相抵）；今正为代令——年支辰为年干甲所克一次，代令被制而乙木无根（年干甲不贴日干），仍以弱论，结论如故〕
        assertEquals("身弱", yCongMou271.wangShuai)
        assertEquals(
            "第七章·一：月令为命局干支旺衰之主宰——乙木以年支辰为令（月令辰空亡），令为日主之财，本以弱论；" +
                "年支辰在局中受制一次（年干甲木克年支辰土（同柱干克支） → 受克（减力））——第七章·三：年支一次受制时应小于50%——日主既无坐下强根、亦无令生印星之助——仍以弱论：日主弱",
            yCongMou271.wangShuaiNote,
        )
        // 「（从弱格）」——**格局合**：从弱格·从财——日元弱而无有力之生扶（年干甲不贴日干）；财三字（年支辰、日支未、时支辰）独多
        assertEquals("从弱格·从财", yCongMou271.geJu)
        assertTrue(
            yCongMou271.geJuNotes[0],
            yCongMou271.geJuNotes[0].endsWith("本局：日元弱而无有力之生扶——年干甲（不贴日干，不直接生身）；克泄耗：从官杀（官杀）1字、从财（财）3字、从食伤（食伤）0字——从其旺者：从弱格·从财。"),
        )
        // 格局栏之判语——第九章「从财入格者，因财星独旺，得运助为大富之命；若有食神生之则更佳，必为富甲一方之人」之后缀注：师于此盘曰「局中财星旺却不为富命」「此命为何不富，
        //   无官？ 易友按云博的分析方法可以断出」——其由讲义未明言；贫富、官之大小不判
        assertTrue(
            "${yCongMou271.geJuNotes[1]}",
            yCongMou271.geJuNotes[1].endsWith(
                "从财入格者，因财星独旺，得运助为大富之命；若有食神生之则更佳，必为富甲一方之人。" +
                    "（从财非必富——第十一章四节·例 上集从某〔乾〕甲辰 戊辰 乙未 庚辰「局中财星旺却不为富命，此命子女亦不吉。时干庚金官星旺合身却为官很小，仅为小队队长。此命为何不富，无官？ 易友按云博的分析方法可以断出。」——其由讲义于此未明言，待师示；贫富、官之大小不判）",
            ),
        )
        assertTrue(
            yCongMou271.yongShenNotes[0],
            yCongMou271.yongShenNotes[0].endsWith("本局从弱格·从财：用神为财、官、伤（抑制日元），忌神为印枭、比劫（第八章·一「身旺格或从弱格：那么抑制日元旺的财、官、伤为用神」——格局之判为【基线】，待师示）。"),
        )
        assertEquals("印枭·比劫（扶持日元）：年干甲（劫财）", yCongMou271.yongShenNotes[1])
        assertEquals(
            "财·官·伤（抑制日元）：年支辰（正财）、月干戊（正财）、月支辰（正财）、日支未（偏财）、时干庚（正官）、时支辰（正财）",
            yCongMou271.yongShenNotes[2],
        ) // 「局中财星旺」「时干庚金官星」——从弱格：财官为用
        assertTrue(
            "${yCongMou271.duanYu}",
            yCongMou271.duanYu.endsWith("地支受制：年支辰受制一次、月支辰受制一次、日支未受制一次、时支辰受制一次。用神：财、官、伤（从弱格——第八章·一「身旺格或从弱格：那么抑制日元旺的财、官、伤为用神」）。"),
        )
        assertTrue("${yCongMou271.duanYu}", yCongMou271.duanYu.contains("五行：月令辰空亡——以年支辰为令·四季（土旺），土最多（5字·旺）；太过：反生为克·土多金埋、亢乘·土旺得木。天干：乙庚相合。")) // 「局中财星旺」（五行注自 2027-01-02 fix 起曰「月令辰空亡——以年支辰为令」）
        // 「时干庚金官星旺合身」——「乙庚相合·合化金（二七之合）——命局相邻二干不以化论，相合为互绊」✓；得坐下时支辰之生、季令处相之地；
        //   「却为官很小，仅为小队队长」——应事，不判；忌神年干甲克用神月干戊，而甲在局中无制（干关系唯三条，无克甲者）
        assertTrue("${yCongMou271.ganGuanXi}", yCongMou271.ganGuanXi.first { it.label == "日干—时干" }.actions.contains("乙庚相合·合化金（二七之合）——命局相邻二干不以化论，相合为互绊"))
        assertTrue("${yCongMou271.ganGuanXi}", yCongMou271.ganGuanXi.first { it.label == "年干—月干" }.actions.contains("甲克戊·力大（同性相克力大）"))
        assertEquals(3, yCongMou271.ganGuanXi.size)
        assertTrue("${yCongMou271.huaNotes}", yCongMou271.huaNotes.contains("时支辰生时干庚——辰土生庚金，时支辰土被时干庚金化泄"))
        // 「局中无伤食星，未土之中藏火亦为子女星」——本气无火✓；子女注列四土所藏之食伤（feat a5058aa ①）：日支未藏丁——食神（用神——从弱格食伤为用）；
        //   『四土所藏之食伤亦代表子女星』之第二例所本（首例 三 生男例 续例 坤 辛亥 乙未 甲寅 辛未）；大运之食伤亦列（庚午运午、辛未运未藏丁——食神；己巳运巳——伤官）——师此段未言；
        //   **称异**：总说「男命食神为儿子，伤官为女儿」——局中子女星唯未所藏之丁〔食神，男命为子〕，而师云「此命子女亦不吉」「此年丧一女儿」；吉凶与应事，不判
        assertEquals(6, yCongMou271.liuQinNotes.size)
        assertEquals("食神", tenGodOfStem(congMou271.dayPillar.stem, s("丁")).chinese) // 未所藏之丁——食神（男命食神为子）
        assertTrue(
            yCongMou271.liuQinNotes[5],
            yCongMou271.liuQinNotes[5].contains("男命：子——食神为子：局中无；女——伤官为女：局中无；局中本气无食伤之字——四土（辰戌丑未）所藏之食伤亦代表子女星（第十一章四节 坤 辛亥 乙未 甲寅 辛未「局中无火，未土之中藏火亦代表子女星」）：子——食神为子：日支未（藏干丁——食神；用神；地支主内——内部环境；受制1次；季令处休之地）；女——伤官为女：藏干亦无；"),
        )
        assertTrue(
            yCongMou271.liuQinNotes[5],
            yCongMou271.liuQinNotes[5].contains("大运之食伤亦为子女星（第十一章四节·四 生女例 上集镇王某〔坤〕辛亥 庚寅 丁卯 辛亥「局中无子女星，看子女时应然看子女星」「辰土为子女星此运可生子女」）：子——食神为子：庚午运（运支午——食神）、辛未运（运支未藏干丁——食神）、甲戌运（运支戌藏干丁——食神）；女——伤官为女：己巳运（运支巳——伤官）、丙子运（运干丙——伤官）；"),
        )
        // 「庚午大运，戊辰年，辰土财星填实生庚金大吉此年结婚。」——庚午运 1980–1989 含戊辰年 1988✓；「辰土财星填实」——「流年支辰即命局月支辰、命局时支辰——空亡填实」✓；
        //   「生庚金」——「流年干戊生时干庚·力大（同性相生力大）」「流年干戊生运干庚·力大（同性相生力大）」✓；「大吉」「此年结婚」——应期与应事，不判
        val yunGengWu271 = yCongMou271.yuns.single { it.yunName.startsWith("庚午") }
        assertEquals("1980-1989", yunGengWu271.yearRange)
        assertTrue("${yunGengWu271.liuNianGanNotes}", yunGengWu271.liuNianGanNotes.contains("1988戊辰：流年干戊生时干庚·力大（同性相生力大）"))
        assertTrue("${yunGengWu271.liuNianDuiYunNotes}", yunGengWu271.liuNianDuiYunNotes.contains("1988戊辰：流年干戊生运干庚·力大（同性相生力大）"))
        assertTrue("${yunGengWu271.liuNianZhiNotes}", yunGengWu271.liuNianZhiNotes.contains("1988戊辰：流年支辰与命局日支未（辰未）相刑——两方受伤"))
        assertTrue("${yunGengWu271.liuNianLaiYunNotes}", yunGengWu271.liuNianLaiYunNotes.contains("1988戊辰：命局之干支来到流年上——流年干戊即命局月干戊、支辰即命局年支辰、月支辰、时支辰"))
        assertTrue("${yunGengWu271.tianShiNotes}", yunGengWu271.tianShiNotes.contains("1988戊辰：流年支辰即命局月支辰、命局时支辰——空亡填实：此后与正常的作用关系论（空亡填实法则5；用神被制凶、忌神被制吉——吉凶不判）"))
        // 「辛未大运，丁丑流年，丁克辛不吉，此年丧一女儿。」——辛未运 1990–1999 含丁丑年 1997✓；「丁克辛」——「流年干丁克运干辛·力大（同性相克力大）」✓；
        //   并「流年支丑冲命局日支未」「流年支丑冲运支未」——子女星所在之日支未、运支未皆受冲；「不吉」「丧一女儿」——吉凶与应事，不判
        val yunXinWei271 = yCongMou271.yuns.single { it.yunName.startsWith("辛未") }
        assertEquals("1990-1999", yunXinWei271.yearRange)
        assertTrue("${yunXinWei271.liuNianDuiYunNotes}", yunXinWei271.liuNianDuiYunNotes.contains("1997丁丑：流年干丁克运干辛·力大（同性相克力大）"))
        assertTrue("${yunXinWei271.liuNianZhiNotes}", yunXinWei271.liuNianZhiNotes.contains("1997丁丑：流年支丑冲命局日支未（丑未相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        assertTrue("${yunXinWei271.liuNianDuiYunNotes}", yunXinWei271.liuNianDuiYunNotes.contains("1997丁丑：流年支丑冲运支未（丑未相冲）——受冲两方均减力；运与年相冲，大运之支受伤"))
        run {
            val old = YongShenCalculator.analyze(congMou271)
            val strength = StrengthEngine.analyze(congMou271)
            val teShu = TeShuGeJuCalculator.analyze(congMou271)
            val jb = JinBiaoCalculator.analyze(congMou271, null, Gender.MALE)
            println("[云博第十一章四节·例 上集从某 乾] ${congMou271.birthDateTime} ${congMou271.fullBazi}｜云博：${yCongMou271.wangShuai}｜${yCongMou271.geJu}｜${yCongMou271.xunKongNote}")
            println(
                "[云博第十一章四节·例 上集从某 乾·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章四节·六 无子例 藤州市王某 甲辰 戊辰 丙申 甲午（**新盘**，2027-01-02 到；讲义题「六、无子例」「藤州市王某」——「六」之目自此开讲；「此例出自《八字预测真踪》子女篇」；
        //   未题乾坤、未附生辰与大运——暂锚乾造（「此人」；生年、乾坤请师核）。**旺衰合、格局合**（身旺·身旺格〔扶抑〕）——旺衰之合赖**新基线**『代令不帮扶而被制一次、
        //   日主另有时支不受制之比劫根者以旺论』（据此盘而落）与同轮之 fix 72a2e3f（年支与月支同字而月支空亡者正作代令——原误作月令本位）：
        //   「年支辰土被制不旺，丙火日元旺。局中辰土、戊土为子女，在局中被甲木克制不吉，甲木在局中无制，此人无子女。」）
        val wangMou272 = chartOf(s("甲"), b("辰"), s("戊"), b("辰"), s("丙"), b("申"), s("甲"), b("午"), fromYear = 1964, toYear = 1965)
        val dyWangMou272 = DaYunCalculator.compute(wangMou272, Gender.MALE)
        val yWangMou272 = YunBoCalculator.analyze(wangMou272, dyWangMou272, Gender.MALE)
        assertEquals("1964-04-17T11:00", wangMou272.birthDateTime.toString()) // 午时——甲辰年辰月之丙申日甲午时近世唯此一解（1904-05-02 同柱另见；2024 年无此盘）
        assertEquals("出生后 6 年 1 个月 14 天起运", dyWangMou272.qiYunText)
        assertEquals("1970-05-31T11:00", dyWangMou272.startDate.toString())
        assertEquals(
            listOf("偏印", "食神", "偏印"),
            listOf("甲", "戊", "甲").map { tenGodOfStem(wangMou272.dayPillar.stem, s(it)).chinese },
        ) // 「枭 食 日元 枭」
        assertEquals("日柱丙申属甲午旬——旬空辰巳（局中月支辰空亡）——月令辰空亡，以年支辰为令", yWangMou272.xunKongNote) // 「（辰巳空）」
        // 「年支辰土被制不旺，丙火日元旺」——**旺衰合**（新基线据此盘而落）：年支与月支同字（辰）而月支空亡——令为代令年支辰（非月令本位）；
        //   年支辰为年干甲所克一次（同柱干克支；月支辰空亡、不以比和帮扶论）；丙火无坐下之根（日支申为财），而时支午火劫财不受制、得时干甲之生——
        //   第七章·三「月支空亡，以年支定旺哀，但年支一次受制时应小于50%」（原文如此——「旺哀」疑当作「旺衰」）：令之力不足以定弱，综合评衡以旺论
        assertEquals("身旺", yWangMou272.wangShuai)
        assertEquals(
            "第七章·一：月令为命局干支旺衰之主宰——丙火以年支辰为令（月令辰空亡），令为日主之食伤，本以弱论；然" +
                "年支辰在局中受制一次（年干甲木克年支辰土（同柱干克支） → 受克（减力））——第七章·三：年支一次受制时应小于50%，令之力不足以定弱；" +
                "日主又有时支午火为根，在局中不受制、可帮扶日元（第十一章一节一例2「时支卯木无伤可帮扶乙木」）——" +
                "综合评衡，日主旺（第十一章四节 六 无子例 藤州市王某 甲辰 戊辰 丙申 甲午「年支辰土被制不旺，丙火日元旺」——【基线，待师示】）：日主旺",
            yWangMou272.wangShuaiNote,
        )
        assertEquals("年干甲木克年支辰土·力大（同性）——天干作用地支，年支辰减力", yWangMou272.tongZhuNotes.first()) // 「年支辰土被制」
        assertEquals(1, yWangMou272.zhiLiDu.first { it.label == "年支辰" }.zhi)
        assertEquals(0, yWangMou272.zhiLiDu.first { it.label == "时支午" }.zhi) // 时支午不受制
        assertEquals(1, yWangMou272.zhiLiDu.first { it.label == "时支午" }.zeng) // 得时干甲之生
        // 「（身旺格）」——**格局合**：身旺格（扶抑）——日元旺而克泄耗犹有力（年支辰、月干戊、日支申）
        assertEquals("身旺格（扶抑）", yWangMou272.geJu)
        assertTrue(
            yWangMou272.geJuNotes[0],
            yWangMou272.geJuNotes[0].endsWith("本局：日元旺而克泄耗犹有力——年支辰、月干戊、日支申；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。"),
        )
        assertTrue(
            yWangMou272.yongShenNotes[0],
            yWangMou272.yongShenNotes[0].contains("本局身旺格：用神为财、官、伤（抑制日元），忌神为印枭、比劫；"),
        )
        assertEquals("财·官·伤（抑制日元）：年支辰（食神）、月干戊（食神）、月支辰（食神）、日支申（偏财）", yWangMou272.yongShenNotes[1])
        assertEquals("印枭·比劫（扶持日元）：年干甲（偏印）、时干甲（偏印）、时支午（劫财）", yWangMou272.yongShenNotes[2])
        assertTrue(
            "${yWangMou272.duanYu}",
            yWangMou272.duanYu.contains("五行：月令辰空亡——以年支辰为令·四季（土旺），土最多（3字·旺）；"),
        ) // 五行注自同轮 fix 起曰「月令辰空亡——以年支辰为令」（原误作「月令辰」——年支与月支同字）
        assertTrue(
            "${yWangMou272.duanYu}",
            yWangMou272.duanYu.endsWith("地支受制：年支辰受制一次、日支申二次受制。用神：财、官、伤（身旺——第八章·一）。"),
        )
        // 「局中辰土、戊土为子女」——丙火之食神即子女星：年支辰、月干戊（月支辰亦食神而空亡）；身旺格——食伤为用神
        assertEquals(6, yWangMou272.liuQinNotes.size)
        assertTrue(
            yWangMou272.liuQinNotes[5],
            yWangMou272.liuQinNotes[5].contains("男命：子——食神为子：年支辰（用神；地支主内——内部环境；受制1次；季令处旺之地）、月干戊（用神；天干主外——外部环境；为年干甲所克、得日干丙之生；季令处旺之地）、月支辰（用神；地支主内——内部环境；空亡（等于没有，分析旺衰时不予考虑）；季令处旺之地）；女——伤官为女：局中无；"),
        )
        // 「在局中被甲木克制不吉」——年支辰「年干甲木克年支辰土（同柱干克支） → 受克（减力）」、月干戊「甲克戊·力大（同性相克力大）」✓；
        //   「甲木在局中无制」——局中干关系唯三条，无克、冲、合年干甲者（年干甲反克月干戊）✓；「此人无子女」——
        //   总说「伤食在局中为用受制重或为忌力大时无子」之式：子女星为用而被忌神（印）所克制、克神无制——「受制重」之衡未授（此例子女星各受制一次），不判
        assertEquals(
            listOf(listOf("甲克戊·力大（同性相克力大）"), listOf("丙生戊·力大（同性相生力大）"), listOf("甲生丙·力大（同性相生力大）")),
            yWangMou272.ganGuanXi.map { it.actions },
        )
        run {
            val old = YongShenCalculator.analyze(wangMou272)
            val strength = StrengthEngine.analyze(wangMou272)
            val teShu = TeShuGeJuCalculator.analyze(wangMou272)
            val jb = JinBiaoCalculator.analyze(wangMou272, null, Gender.MALE)
            println("[云博第十一章四节·六 无子例 藤州市王某] ${wangMou272.birthDateTime} ${wangMou272.fullBazi}｜云博：${yWangMou272.wangShuai}｜${yWangMou272.geJu}｜${yWangMou272.xunKongNote}")
            println(
                "[云博第十一章四节·六 无子例 藤州市王某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十一章四节·六 无子例 续例 绥凌梁某 甲寅 丁卯 己酉 庚午（**同盘重出**：第七章·六例3 乾 甲寅 丁卯 己酉 庚午——第二次，2027-01-02 到；讲义题「绥凌梁某」，承「六、无子例」（「伤食受制重无子女」）；
        //   同前锚 1974-03-09 午时、乾造。前见引擎「身弱」与师断「己土反旺」不合（化官生身「三例二弱一旺，从众以弱论」）——**今旺衰转合、格局合**（身旺·身旺格〔扶抑〕；「（身旺用财官伤）」）：
        //   **旺衰之合赖『代令而化官生身者以旺论』**（据此盘同盘重出而落——师语两见皆以「月令卯木空亡」起句、另二例〔第八章例一、四例3〕皆月令本位；
        //   全量快照二百二十四盘唯此盘变；化官生身一律以旺论则翻彼二例）；此盘同时补入 YunBoCalculatorTest 旺弱核对二表（此前唯以表外断言锚其不合；cases 之「六例3」行自「身弱」改「身旺」）：
        //   「月令卯木空亡，己土日元生于寅年看似不旺，但是月干丁火旺又化官生身。己土日元反而变旺。属身旺用财官伤。
        //   局中日支酉金食神与时干庚金伤官为用，庚金、酉金在局中均弱又被午火重伤不吉。伤食受制重无子女。局中印旺克伤食为忌不吉，不生子女的原因为妻子。实际此人之妻因病做了子宫切除手术。」）
        val liangMou273 = chartOf(s("甲"), b("寅"), s("丁"), b("卯"), s("己"), b("酉"), s("庚"), b("午"), fromYear = 1974, toYear = 1974)
        val dyLiangMou273 = DaYunCalculator.compute(liangMou273, Gender.MALE)
        val yLiangMou273 = YunBoCalculator.analyze(liangMou273, dyLiangMou273, Gender.MALE)
        assertEquals("1974-03-09T11:00", liangMou273.birthDateTime.toString()) // 午时——同前锚
        assertEquals(
            listOf("正官", "偏印", "伤官"),
            listOf("甲", "丁", "庚").map { tenGodOfStem(liangMou273.dayPillar.stem, s(it)).chinese },
        ) // 「官 枭 日元 伤」
        assertEquals("日柱己酉属甲辰旬——旬空寅卯（局中月支卯空亡）——月令卯空亡，以年支寅为令", yLiangMou273.xunKongNote) // 「（寅卯空）」「月令卯木空亡」
        // 「月干丁火旺又化官生身。己土日元反而变旺。属身旺用财官伤。」「（身旺用财官伤）」——**旺衰合**（新基线落地后；前「身弱」不合）：
        //   代令年支寅（官）不帮扶、不受制；月干丁（印）旺相于令（寅木）、为令寅木所生而生日元——化官生身
        assertEquals("身旺", yLiangMou273.wangShuai)
        assertEquals(
            "第七章·一：月令为命局干支旺衰之主宰——己土以年支寅为令（月令卯空亡），令为日主之官杀，本以弱论；" +
                "然月干丁（印星）旺相于令、为令寅木所生而生日元——化官生身，日主反旺（第七章·六例3 乾 甲寅 丁卯 己酉 庚午「月令卯木空亡以年支寅木为令，" +
                "己土日元生于寅年虽弱，但是月干丁火旺化官生身，这样官星之力通过丁火反而助日元，己土反旺」；" +
                "同盘重出于第十一章四节 六 无子例 续例 绥凌梁某「月干丁火旺又化官生身。己土日元反而变旺」——月令本位者从众以弱论：" +
                "第八章例一「此命身弱，甲木生身为用神」、四例3「化官生身，此命身弱」；【基线·唯代令论，待师示】）：日主旺",
            yLiangMou273.wangShuaiNote,
        )
        assertEquals("不受制", yLiangMou273.zhiLiDu.first { it.label == "年支寅" }.zhiZhi) // 代令不受制
        assertTrue("${yLiangMou273.ganHuaNotes}", yLiangMou273.ganHuaNotes.contains("年干甲生月干丁——甲木生丁火，年干甲木被月干丁火化泄")) // 「月干丁火旺」——得年干甲之生
        assertTrue("${yLiangMou273.ganHuaNotes}", yLiangMou273.ganHuaNotes.contains("月干丁生日干己——丁火生己土，月干丁火被日干己土化泄")) // 「化官生身」
        assertTrue("${yLiangMou273.huaNotes}", yLiangMou273.huaNotes.contains("月支卯生月干丁——卯木生丁火，月支卯木被月干丁火化泄"))
        assertEquals("身旺格（扶抑）", yLiangMou273.geJu) // **格局合**（前扶抑同——引擎身弱格；今身旺格）
        assertTrue(
            yLiangMou273.geJuNotes[0],
            yLiangMou273.geJuNotes[0].endsWith("本局：日元旺而克泄耗犹有力——年干甲、年支寅、日支酉、时干庚；生扶2字，未至重重；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。"),
        )
        assertEquals(
            "财·官·伤（抑制日元）：年干甲（正官）、年支寅（正官）、月支卯（七杀）、日支酉（食神）、时干庚（伤官）",
            yLiangMou273.yongShenNotes[1],
        ) // 「身旺用财官伤」「局中日支酉金食神与时干庚金伤官为用」
        assertEquals("印枭·比劫（扶持日元）：月干丁（偏印）、时支午（偏印）", yLiangMou273.yongShenNotes[2]) // 印为忌——「局中印旺克伤食为忌」
        assertTrue("${yLiangMou273.duanYu}", yLiangMou273.duanYu.endsWith("地支受制：月支卯受制一次、日支酉受制一次。用神：财、官、伤（身旺——第八章·一）。"))
        // 「庚金、酉金在局中均弱又被午火重伤不吉」——日支酉、时干庚「季令处囚之地」（均弱）；「时支午火克日支酉金·力小（异性相克力小）」
        //   「时支午火克时干庚金·力大（同性）——地支作用天干，时干庚减力」✓（酉另得日干己之生——净受伤 0；「重伤」之衡未授，不判）；「不吉」——吉凶不判
        assertEquals("时支午火克日支酉金·力小（异性相克力小）", yLiangMou273.zhiYong.first { it.pair == "时支午—日支酉" }.text)
        assertEquals(listOf("时支午火克时干庚金·力大（同性）——地支作用天干，时干庚减力"), yLiangMou273.tongZhuNotes)
        assertEquals(1, yLiangMou273.zhiLiDu.first { it.label == "日支酉" }.zhi)
        assertEquals(1, yLiangMou273.zhiLiDu.first { it.label == "日支酉" }.zeng)
        // 「局中日支酉金食神与时干庚金伤官为用」——身旺格：食伤为用神✓；「伤食受制重无子女」——总说「伤食在局中为用受制重或为忌力大时无子」之第二例
        //   （首例 藤州市王某）——「受制重」之衡未授，不判；「局中印旺克伤食为忌」——印为忌神、时支午克酉克庚✓；「不生子女的原因为妻子」「其妻因病做了子宫切除手术」——
        //   取象与应事，不判（前见曰「卵巢摘出手术」——称异；局中无财星〔妻星不现〕——前见「局中无财星不吉」）
        assertEquals(6, yLiangMou273.liuQinNotes.size)
        assertTrue(
            yLiangMou273.liuQinNotes[5],
            yLiangMou273.liuQinNotes[5].contains("男命：子——食神为子：日支酉（用神；地支主内——内部环境；受制1次、得生1次；季令处囚之地）；女——伤官为女：时干庚（用神；天干主外——外部环境；为坐下时支午所克、得日干己之生；季令处囚之地）；"),
        )
        assertTrue("${yLiangMou273.liuQinNotes[4]}", yLiangMou273.liuQinNotes[4].contains("男命：妻星（正财、偏财）：局中不现；")) // 局中无财星——妻星不现
        assertTrue("${yLiangMou273.queShiNotes}", yLiangMou273.queShiNotes.contains("局中无财（水）：无水克火（印枭：月干丁、时支午）；无水泄金（食伤：日支酉、时干庚）；无水生木（官杀：年干甲、年支寅、月支卯）"))
        run {
            val old = YongShenCalculator.analyze(liangMou273)
            val strength = StrengthEngine.analyze(liangMou273)
            val teShu = TeShuGeJuCalculator.analyze(liangMou273)
            val jb = JinBiaoCalculator.analyze(liangMou273, null, Gender.MALE)
            println("[云博第十一章四节·六 无子例 续例 绥凌梁某] ${liangMou273.birthDateTime} ${liangMou273.fullBazi}｜云博：${yLiangMou273.wangShuai}｜${yLiangMou273.geJu}｜${yLiangMou273.xunKongNote}")
            println(
                "[云博第十一章四节·六 无子例 续例 绥凌梁某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
    }

    @Test
    fun `云博案例锚点续六 第十二章诸例`() {
        fun s(c: String) = HeavenlyStem.entries.first { it.chinese == c }
        fun b(c: String) = EarthlyBranch.entries.first { it.chinese == c }

        // 第十二章·官运、工作 高官例 光绪皇帝 辛未 丙申 丁亥 壬寅（**同盘重出**：第十章四节十一·论格局高低 3 之例——第二次，2027-01-02 到；讲义题「高官例」「光绪皇帝」——
        //   第十二章开讲之首例；同前锚 1871-08-14 寅时、乾造。**旺衰合、格局合**（同前，不另计）：身弱·身弱格〔扶抑〕；「（身弱用印比）」。本段所增——
        //   父母之断、四步大运与戊申流年、官星取法栏（feat——新落「官星取法」：第十二章总说明文，列官星之字与其为用为忌、得失、季令，吉凶不判）：
        //   「丁火日元生于申月弱，年支未土、月干丙火、时支寅木帮身为用。局中壬水、亥水官星被时支寅木泄大吉，官星被印化必为至高无上。年干辛金偏财为父，被制重父为至高无上之高官，
        //   时支寅木为母，被局中官生大吉，母为至高无上之高官。但是时支寅木孤独无助为官不长。
        //   乙未、甲午大运中印化官生身，一路顺畅。癸巳大运，癸水官星克身会有不顺，但是亥水官星被制应为吉。壬辰大运官星变旺为凶，遇戊申流年申金冲时支寅木大凶，
        //   寅木被制官星无制克身崩于瀛台。」）
        val guangXu274 = chartOf(s("辛"), b("未"), s("丙"), b("申"), s("丁"), b("亥"), s("壬"), b("寅"), fromYear = 1871, toYear = 1871)
        val dyGuangXu274 = DaYunCalculator.compute(guangXu274, Gender.MALE)
        val yGuangXu274 = YunBoCalculator.analyze(guangXu274, dyGuangXu274, Gender.MALE)
        assertEquals("1871-08-14T03:00", guangXu274.birthDateTime.toString()) // 寅时——同前锚
        assertEquals("出生后 1 年 11 个月 1 天起运", dyGuangXu274.qiYunText)
        assertEquals("1873-07-15T03:00", dyGuangXu274.startDate.toString())
        assertEquals(
            listOf("乙未运1873-1882", "甲午运1883-1892", "癸巳运1893-1902", "壬辰运1903-1912"),
            yGuangXu274.yuns.take(4).map { it.yunName + it.yearRange },
        ) // 大运「乙未 甲午 癸巳 壬辰」——逆排，辛（阴年）逆排为男；壬辰运含戊申年 1908
        assertEquals(
            listOf("偏印", "正印", "七杀", "正官"),
            listOf("乙", "甲", "癸", "壬").map { tenGodOfStem(guangXu274.dayPillar.stem, s(it)).chinese },
        ) // 运之十神「枭 印 杀 官」
        assertEquals(
            listOf("偏财", "劫财", "正官"),
            listOf("辛", "丙", "壬").map { tenGodOfStem(guangXu274.dayPillar.stem, s(it)).chinese },
        ) // 「才 劫 日元 官」
        assertEquals("日柱丁亥属甲申旬——旬空午未", yGuangXu274.xunKongNote) // 「（午未空）」
        assertEquals("身弱", yGuangXu274.wangShuai) // 「丁火日元生于申月弱」
        assertEquals("身弱格（扶抑）", yGuangXu274.geJu) // 「（身弱用印比）」
        // 「年干辛金偏财为父，被制重」——父星之注：年干辛「与月干丙相合（互绊）、为月干丙所克」——丙辛一合二记，师曰「被制重」（称异——「重」之衡未授）
        assertTrue(
            yGuangXu274.liuQinNotes[1],
            yGuangXu274.liuQinNotes[1].contains("父——偏财为父：年干辛（忌神；天干主外——外部环境；得坐下年支未之生、与月干丙相合（互绊）、为月干丙所克；季令处旺之地）"),
        )
        // 「时支寅木为母，被局中官生大吉」——母星之注：时支寅「得生2次」（日支亥水生之〔寅亥合绊——寅增力〕、时干壬水生之）
        assertTrue(
            yGuangXu274.liuQinNotes[2],
            yGuangXu274.liuQinNotes[2].contains("母——正印为母：时支寅（用神；地支主内——内部环境；得生2次；季令处死之地）"),
        )
        assertEquals(
            "寅亥合绊（六合·合化木）——日支亥减力、时支寅增力〔第十章·二：相合为双方均受伤，日支亥旺受伤力轻、时支寅弱受伤力重〕",
            yGuangXu274.zhiYong.first { it.pair == "日支亥—时支寅" }.text,
        )
        assertTrue("${yGuangXu274.huaNotes}", yGuangXu274.huaNotes.contains("时干壬坐时支寅——壬水生寅木，壬水被坐下寅木化泄")) // 「局中壬水、亥水官星被时支寅木泄」
        // 「官星被印化必为至高无上」「被制重父为至高无上之高官」「被局中官生大吉，母为至高无上之高官」「时支寅木孤独无助为官不长」——格局高低与六亲之取象，不判
        // 官星取法（第十二章总说明文——feat）：官星（正官：日支亥、时干壬）为忌神（身弱格）——列用忌、得失、季令；官运、官灾、牢狱之应不判
        assertEquals(3, yGuangXu274.guanXingNotes.size) // 三行——2027-01-02 第十二章 北京林某 到后增「官星之干之根」一行
        assertEquals("官星之干之根——时干壬：虚浮无根（坐下寅不比不生）", yGuangXu274.guanXingNotes[2])
        assertTrue(
            yGuangXu274.guanXingNotes[0],
            yGuangXu274.guanXingNotes[0].startsWith("官星取法（第十二章·官运、工作——明文）：「在八字命理中，官运，工作，官灾，牢狱等，都是看官星的喜忌，受伤与受生的程度。"),
        )
        assertEquals(
            "官星——正官：日支亥（忌神；地支主内——内部环境；受制1次、得生1次；季令处相之地）、时干壬（忌神；天干主外——外部环境；泄于坐下时支寅、与日干丁相合（互绊）、克日干丁；季令处相之地）；七杀（偏官）：局中无",
            yGuangXu274.guanXingNotes[1],
        )
        // 「乙未、甲午大运中印化官生身」——运干乙、甲（印）生日干丁、泄时干壬（官）；「一路顺畅」——运断，不判
        val yunYiWei274 = yGuangXu274.yuns.single { it.yunName.startsWith("乙未") }
        assertEquals("1873-1882", yunYiWei274.yearRange)
        assertEquals(
            listOf("运干乙生月干丙·力小（异性相生力小）", "运干乙生日干丁·力大（同性相生力大）", "运干乙泄时干壬（时干壬生运干乙）·力小（异性相生力小）"),
            yunYiWei274.yunGanNotes,
        )
        val yunJiaWu274 = yGuangXu274.yuns.single { it.yunName.startsWith("甲午") }
        assertEquals("1883-1892", yunJiaWu274.yearRange)
        assertTrue("${yunJiaWu274.yunGanNotes}", yunJiaWu274.yunGanNotes.contains("运干甲生日干丁·力小（异性相生力小）"))
        assertTrue("${yunJiaWu274.yunGanNotes}", yunJiaWu274.yunGanNotes.contains("运干甲泄时干壬（时干壬生运干甲）·力大（同性相生力大）"))
        // 「癸巳大运，癸水官星克身会有不顺，但是亥水官星被制应为吉」——运干癸（七杀）克日干丁；运支巳冲日支亥（官）；吉凶不判
        val yunGuiSi274 = yGuangXu274.yuns.single { it.yunName.startsWith("癸巳") }
        assertEquals("1893-1902", yunGuiSi274.yearRange)
        assertTrue("${yunGuiSi274.yunGanNotes}", yunGuiSi274.yunGanNotes.contains("运干癸克日干丁·力大（同性相克力大）"))
        assertTrue(
            "${yunGuiSi274.yunZhiNotes}",
            yunGuiSi274.yunZhiNotes.contains("运支巳冲命局日支亥（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        // 「壬辰大运官星变旺为凶，遇戊申流年申金冲时支寅木大凶」——运干壬（正官）帮时干壬；1908 戊申：流年支申冲命局时支寅；吉凶不判
        val yunRenChen274 = yGuangXu274.yuns.single { it.yunName.startsWith("壬辰") }
        assertEquals("1903-1912", yunRenChen274.yearRange)
        assertTrue("${yunRenChen274.yunGanNotes}", yunRenChen274.yunGanNotes.contains("运干壬帮时干壬（同属水）"))
        assertTrue(
            "${yunRenChen274.liuNianZhiNotes}",
            yunRenChen274.liuNianZhiNotes.contains("1908戊申：流年支申冲命局时支寅（寅申相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"),
        )
        run {
            val old = YongShenCalculator.analyze(guangXu274)
            val strength = StrengthEngine.analyze(guangXu274)
            val teShu = TeShuGeJuCalculator.analyze(guangXu274)
            val jb = JinBiaoCalculator.analyze(guangXu274, null, Gender.MALE)
            println("[云博第十二章·高官例 光绪皇帝] ${guangXu274.birthDateTime} ${guangXu274.fullBazi}｜云博：${yGuangXu274.wangShuai}｜${yGuangXu274.geJu}｜${yGuangXu274.xunKongNote}")
            println(
                "[云博第十二章·高官例 光绪皇帝·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十二章·例 北京林某 丁未 辛亥 庚寅 己卯（**同盘重出**：第十章一例一 高官林某、第十章三节七例 林彪元帅——第三次，2027-01-02 到；讲义题「北京林某」；
        //   同前锚 1907-12-07 卯时、乾造。**旺衰合、格局合**（同前，不另计）：身弱·从弱格·从财；「庚金日元从弱」「（从弱格）」。本段所增——官星之断（克制忌神劫财、坐下强根、
        //   不克庚金）、丁未丙午运、乙巳运壬子年，与官星取法栏之三行（三行「官星之干之根」据此盘而增）：
        //   「庚金日元从弱，局中辛金帮身为忌，年干丁火克制辛金作用非凡，此命为官。丁火生下有强根，必为高官。但丁火克辛金不克庚金，此命易有官灾。
        //   丁未，丙午大运中官运享通。乙巳大运，巳火官星冲月令亥水泄日支寅木及时支卯木不吉，此运为凶。遇流年壬子，壬水合绊丁火大凶，丁火，亥水被制此年官灾身亡。」）
        val linMou275 = chartOf(s("丁"), b("未"), s("辛"), b("亥"), s("庚"), b("寅"), s("己"), b("卯"), fromYear = 1907, toYear = 1907)
        val dyLinMou275 = DaYunCalculator.compute(linMou275, Gender.MALE)
        val yLinMou275 = YunBoCalculator.analyze(linMou275, dyLinMou275, Gender.MALE)
        assertEquals("1907-12-07T05:00", linMou275.birthDateTime.toString()) // 卯时——同前锚
        assertEquals("出生后 9 年 5 个月 7 天起运", dyLinMou275.qiYunText)
        assertEquals("1917-05-14T05:00", dyLinMou275.startDate.toString())
        assertEquals(
            listOf("庚戌运1917-1926", "己酉运1927-1936", "戊申运1937-1946", "丁未运1947-1956", "丙午运1957-1966", "乙巳运1967-1976"),
            yLinMou275.yuns.take(6).map { it.yunName + it.yearRange },
        ) // 大运「庚戌 己酉 戊申 丁未 丙午 乙巳」——逆排，丁（阴年）逆排为男；乙巳运含壬子年 1972、辛亥年 1971
        assertEquals(
            listOf("比肩", "正印", "偏印", "正官", "七杀", "正财"),
            listOf("庚", "己", "戊", "丁", "丙", "乙").map { tenGodOfStem(linMou275.dayPillar.stem, s(it)).chinese },
        ) // 运之十神「比 印 枭 官 杀 财」
        assertEquals(
            listOf("正官", "劫财", "正印"),
            listOf("丁", "辛", "己").map { tenGodOfStem(linMou275.dayPillar.stem, s(it)).chinese },
        ) // 「官 劫 日元 印」
        assertEquals("日柱庚寅属甲申旬——旬空午未", yLinMou275.xunKongNote) // 「（午未空）」
        assertEquals("身弱", yLinMou275.wangShuai) // 「庚金日元从弱」
        assertEquals("从弱格·从财", yLinMou275.geJu) // 「（从弱格）」
        // 官星取法栏（第十二章总说明文——feat）：从弱格官为用神——「年干丁（用神；……克月干辛；季令处死之地）」；「丁火生下有强根」——三行「官星之干之根」据此盘而增：
        //   年干丁坐未，通根身库（第六章·9「丙戌、丁未、壬辰、癸丑为天干通根身库，其力量大于通根」）；「此命为官」「必为高官」「易有官灾」——应事，不判
        assertEquals(3, yLinMou275.guanXingNotes.size)
        assertEquals("官星——正官：年干丁（用神；天干主外——外部环境；泄于坐下年支未、克月干辛；季令处死之地）；七杀（偏官）：局中无", yLinMou275.guanXingNotes[1])
        assertEquals(
            "官星之干之根——年干丁：通根身库（丁未）（第六章·9「丙戌、丁未、壬辰、癸丑为天干通根身库，其力量大于通根」；第十二章 北京林某 丁未 辛亥 庚寅 己卯「丁火生下有强根，必为高官」——为官之高低不判）",
            yLinMou275.guanXingNotes[2],
        )
        // 「局中辛金帮身为忌」——月干辛（劫财）为忌神（从弱格），虚浮无根（坐亥）；「年干丁火克制辛金」「丁火克辛金不克庚金」——干关系唯「丁克辛·力大」「辛庚比和」「己生庚」：
        //   年干克月干、年干与日干隔位不作用✓；「作用非凡」——不判
        assertEquals("丁克辛·力大（同性相克力大）", yLinMou275.ganGuanXi.first { it.label == "年干—月干" }.actions.first())
        assertEquals(3, yLinMou275.ganGuanXi.size) // 年干—日干无条——「不克庚金」
        assertTrue("${yLinMou275.huaNotes}", yLinMou275.huaNotes.contains("月干辛坐月支亥——辛金生亥水，亥水当令旺，辛金被亥水旺化"))
        // 「丁未，丙午大运中官运享通」——运干丁（正官）帮年干丁、克月干辛、克日干庚；运干丙（七杀）帮年干丁、克月干辛、克日干庚·力大；「官运享通」——运断，不判
        val yunDingWei275 = yLinMou275.yuns.single { it.yunName.startsWith("丁未") }
        assertEquals("1947-1956", yunDingWei275.yearRange)
        assertTrue("${yunDingWei275.yunGanNotes}", yunDingWei275.yunGanNotes.containsAll(listOf("运干丁帮年干丁（同属火）", "运干丁克月干辛·力大（同性相克力大）", "运干丁克日干庚·力小（异性相克力小）")))
        val yunBingWu275 = yLinMou275.yuns.single { it.yunName.startsWith("丙午") }
        assertEquals("1957-1966", yunBingWu275.yearRange)
        assertTrue("${yunBingWu275.yunGanNotes}", yunBingWu275.yunGanNotes.containsAll(listOf("运干丙帮年干丁（同属火）", "运干丙克月干辛·力小（异性相克力小）", "运干丙克日干庚·力大（同性相克力大）")))
        // 「乙巳大运，巳火官星冲月令亥水泄日支寅木及时支卯木不吉，此运为凶」——运支巳冲月支亥✓；泄时支卯✓（卯生巳）；日支寅——引擎记「寅巳」之刑
        //   （「运支巳与命局日支寅（寅巳）——巳火弱，论刑（木多火塞），两方均受伤」），师曰「泄」——称异；「巳火官星」——巳对庚为七杀（师通称官星）；「不吉」「为凶」——不判
        val yunYiSi275 = yLinMou275.yuns.single { it.yunName.startsWith("乙巳") }
        assertEquals("1967-1976", yunYiSi275.yearRange)
        assertTrue("${yunYiSi275.yunZhiNotes}", yunYiSi275.yunZhiNotes.contains("运支巳冲命局月支亥（巳亥相冲）——受冲两方均减力，临月令旺者减力小、弱者减力大；大运流年冲命局，命局中之支受伤"))
        assertTrue("${yunYiSi275.yunZhiShengKeNotes}", yunYiSi275.yunZhiShengKeNotes.contains("运支巳泄命局时支卯（命局时支卯生巳）"))
        assertTrue("${yunYiSi275.yunZhiNotes}", yunYiSi275.yunZhiNotes.contains("运支巳与命局日支寅（寅巳）——巳火弱，论刑（木多火塞），两方均受伤"))
        // 「遇流年壬子，壬水合绊丁火大凶」——1972 壬子：「流年干壬合命局年干丁（丁壬合化木）」✓；「丁火，亥水被制」——丁为壬所合、亥为运支巳所冲（上条）；
        //   「此年官灾身亡」——应事，不判。〔前见之流年不一：第十章一例一同曰「壬子流年」，第十章三节七例（林彪）曰「辛亥流年」——史载亡于 1971 辛亥年；两存之〕
        assertTrue(
            "${yunYiSi275.liuNianNotes}",
            yunYiSi275.liuNianNotes.contains("1972壬子：流年干壬合命局年干丁（丁壬合化木）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        assertTrue("${yunYiSi275.liuNianDuiYunNotes}", yunYiSi275.liuNianDuiYunNotes.contains("1972壬子：流年支子克运支巳·水克火"))
        assertTrue("${yunYiSi275.liuNianDuiYunNotes}", yunYiSi275.liuNianDuiYunNotes.contains("1971辛亥：流年支亥冲运支巳（巳亥相冲）——受冲两方均减力；运与年相冲，大运之支受伤"))
        run {
            val old = YongShenCalculator.analyze(linMou275)
            val strength = StrengthEngine.analyze(linMou275)
            val teShu = TeShuGeJuCalculator.analyze(linMou275)
            val jb = JinBiaoCalculator.analyze(linMou275, null, Gender.MALE)
            println("[云博第十二章·例 北京林某] ${linMou275.birthDateTime} ${linMou275.fullBazi}｜云博：${yLinMou275.wangShuai}｜${yLinMou275.geJu}｜${yLinMou275.xunKongNote}")
            println(
                "[云博第十二章·例 北京林某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
        // 第十二章·例 伟人邓某 甲辰 壬申 戊子 庚申（**同盘重出**：第十章四节·（七）社会现实性 例2、（十六）信息的同步性 例三——第三次，2027-01-02 到；讲义题「伟人邓某」；
        //   同前锚 1904-08-22 申时、乾造。**旺衰合、格局合**（同前，不另计）：身弱·从弱格·从食伤（从儿）；「此命从弱，从儿格。」「（从弱格）」。本段所增——官星之断
        //   （偏官泄偏财、偏财坐下逢生、为用不克日元）、辛巳运丁丑年——**在第九步大运**：讲义列八步至庚辰，所断之「辛巳大运」为第九步；界面与既有锚点用默认之八步
        //   （DaYunCalculator.compute 之 yunCount 缺省 8——覆盖约八十年），此块显式传 yunCount = 10：
        //   「此命从弱，从儿格。年干甲木偏官泄月干壬水作用非凡（易友不要以为甲木泄壬水不吉，此命局组合甲木启了很大好作用，易友可以自行参悟）。
        //   官为极品，至高无上。偏财坐下逢生，此人当政之时必人民富裕。甲木偏官为用不克日元戊土，早年工作定会有波拆。
        //   辛巳大运，丁丑年，巳火合绊申金，丑土合绊子水，丁火合绊壬水，此年福禄而终。」）
        val dengMou276 = chartOf(s("甲"), b("辰"), s("壬"), b("申"), s("戊"), b("子"), s("庚"), b("申"), fromYear = 1904, toYear = 1904)
        val dyDengMou276 = DaYunCalculator.compute(dengMou276, Gender.MALE, yunCount = 10) // 显式排十步——辛巳运为第九步
        val yDengMou276 = YunBoCalculator.analyze(dengMou276, dyDengMou276, Gender.MALE)
        assertEquals("1904-08-22T15:00", dengMou276.birthDateTime.toString()) // 申时——同前锚
        assertEquals("出生后 5 年 7 个月 8 天起运", dyDengMou276.qiYunText)
        assertEquals("1910-03-30T15:00", dyDengMou276.startDate.toString())
        assertEquals(
            listOf("癸酉运1910-1919", "甲戌运1920-1929", "乙亥运1930-1939", "丙子运1940-1949", "丁丑运1950-1959", "戊寅运1960-1969", "己卯运1970-1979", "庚辰运1980-1989", "辛巳运1990-1999"),
            yDengMou276.yuns.take(9).map { it.yunName + it.yearRange },
        ) // 讲义列大运「癸酉 甲戌 乙亥 丙子 丁丑 戊寅 己卯 庚辰」八步；「辛巳大运」为第九步（前见·十章四节七例2 讲义列九步至辛巳）；辛巳运含丁丑年 1997
        assertEquals(
            listOf("正财", "七杀", "正官", "偏印", "正印", "比肩", "劫财", "食神"),
            listOf("癸", "甲", "乙", "丙", "丁", "戊", "己", "庚").map { tenGodOfStem(dengMou276.dayPillar.stem, s(it)).chinese },
        ) // 运之十神「财 杀 官 枭 印 比 劫 食」
        assertEquals(
            listOf("七杀", "偏财", "食神"),
            listOf("甲", "壬", "庚").map { tenGodOfStem(dengMou276.dayPillar.stem, s(it)).chinese },
        ) // 「杀 才 日元 食」
        assertEquals("日柱戊子属甲申旬——旬空午未", yDengMou276.xunKongNote) // 「（午未空）」
        assertEquals("身弱", yDengMou276.wangShuai) // 「此命从弱」
        assertEquals("从弱格·从食伤（从儿）", yDengMou276.geJu) // 「（从弱格）」「从儿格」——所从者为食伤三字（申、子、申中之食神）
        // 「年干甲木偏官泄月干壬水作用非凡」——「月干壬生年干甲——壬水生甲木，月干壬水被年干甲木化泄」✓；「作用非凡」「启了很大好作用」——不判
        assertEquals("壬生甲·力大（同性相生力大）", yDengMou276.ganGuanXi.first { it.label == "年干—月干" }.actions.first())
        assertEquals("月干壬生年干甲——壬水生甲木，月干壬水被年干甲木化泄", yDengMou276.ganHuaNotes[0])
        // 「偏财坐下逢生」——月干壬（偏财）「得坐下月支申之生」；「此人当政之时必人民富裕」——应事，不判
        assertEquals("月支申生月干壬——申金生壬水，月支申金被月干壬水化泄", yDengMou276.huaNotes[0])
        assertTrue(
            yDengMou276.liuQinNotes[1],
            yDengMou276.liuQinNotes[1].contains("父——偏财为父：月干壬（用神；天干主外——外部环境；得坐下月支申之生、泄于年干甲、为日干戊所克；季令处相之地）"),
        )
        // 官星取法栏——「甲木偏官为用不克日元戊土」：从弱格官杀为用神✓；干关系唯「壬生甲」「戊克壬」「戊生庚」三条，年干与日干隔位无条✓；
        //   三行「官星之干之根——年干甲：坐下有根（辰）」；「官为极品，至高无上」「早年工作定会有波拆」——应事，不判
        assertEquals(
            "官星——正官：局中无；七杀（偏官）：年干甲（用神；天干主外——外部环境；克坐下年支辰、得月干壬之生；季令处死之地）",
            yDengMou276.guanXingNotes[1],
        )
        assertEquals("官星之干之根——年干甲：坐下有根（辰）", yDengMou276.guanXingNotes[2])
        assertEquals(3, yDengMou276.guanXingNotes.size)
        assertEquals(3, yDengMou276.ganGuanXi.size)
        // 「辛巳大运，丁丑年，巳火合绊申金」——辛巳运 1990–1999：「运支巳合命局月支申（巳申合绊·六合·合化水）」「……时支申……」✓；
        //   「丑土合绊子水」——「1997丁丑：流年支丑合命局日支子（子丑合绊·六合·合化土）——两方均减力」✓；「丁火合绊壬水」——「1997丁丑：流年干丁合命局月干壬（丁壬合化木）」✓；
        //   「此年福禄而终」——应事，不判
        val yunXinSi276 = yDengMou276.yuns.single { it.yunName.startsWith("辛巳") }
        assertEquals("1990-1999", yunXinSi276.yearRange)
        assertEquals(
            listOf("运支巳合命局月支申（巳申合绊·六合·合化水）——两方均减力", "运支巳合命局时支申（巳申合绊·六合·合化水）——两方均减力"),
            yunXinSi276.yunZhiNotes,
        )
        assertTrue(
            "${yunXinSi276.liuNianZhiNotes}",
            yunXinSi276.liuNianZhiNotes.contains("1997丁丑：流年支丑合命局日支子（子丑合绊·六合·合化土）——两方均减力"),
        )
        assertTrue(
            "${yunXinSi276.liuNianNotes}",
            yunXinSi276.liuNianNotes.contains("1997丁丑：流年干丁合命局月干壬（丁壬合化木）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化"),
        )
        run {
            val old = YongShenCalculator.analyze(dengMou276)
            val strength = StrengthEngine.analyze(dengMou276)
            val teShu = TeShuGeJuCalculator.analyze(dengMou276)
            val jb = JinBiaoCalculator.analyze(dengMou276, null, Gender.MALE)
            println("[云博第十二章·例 伟人邓某] ${dengMou276.birthDateTime} ${dengMou276.fullBazi}｜云博：${yDengMou276.wangShuai}｜${yDengMou276.geJu}｜${yDengMou276.xunKongNote}")
            println(
                "[云博第十二章·例 伟人邓某·老引擎] 强弱=$strength｜子平=${old.geJuName}｜${old.chengBai}｜身${old.strength}｜特殊格局=$teShu" +
                    "｜金镖门=${jb.quYongWay}｜${jb.quYongWay.chinese}｜弱极=${jb.ruoJi}｜旺极=${jb.wangJi}｜身${jb.strength}｜清浊=${jb.qingZhuo}",
            )
        }
    }
}
