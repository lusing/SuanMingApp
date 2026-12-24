package cn.xulun.bazi

import cn.xulun.bazi.core.BaziCalculator
import cn.xulun.bazi.core.DaYunCalculator
import cn.xulun.bazi.core.JinBiaoCalculator
import cn.xulun.bazi.core.WenPingCalculator
import cn.xulun.bazi.model.BaziResult
import cn.xulun.bazi.model.DaYun
import cn.xulun.bazi.model.DaYunInfo
import cn.xulun.bazi.model.DayStrength
import cn.xulun.bazi.model.EarthlyBranch
import cn.xulun.bazi.model.Element
import cn.xulun.bazi.model.Gender
import cn.xulun.bazi.model.HeavenlyStem
import cn.xulun.bazi.model.JinBiaoQuYongWay
import cn.xulun.bazi.model.JinBiaoQingZhuo
import cn.xulun.bazi.model.JinBiaoHealth
import cn.xulun.bazi.model.JinBiaoRuoJiType
import cn.xulun.bazi.model.JinBiaoStance
import cn.xulun.bazi.model.JinBiaoVerdict
import cn.xulun.bazi.model.JinBiaoWangJiType
import cn.xulun.bazi.model.Pillar
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 盲派金镖门 · 案例锚定库（.jinbiao-reference.md 第一～三讲）。
 *
 * 双引擎铁律：带有事实的案例必须同时以老引擎分析对照——
 * 金镖门引擎（JinBiaoCalculator）独立断盘，老引擎（WenPing/HunYin 等）锚定事实，
 * 两盘并列展示于 UI（金镖门模块在前，老引擎分区在后）。
 */
class JinBiaoAnLiTest {

    private fun chart(y: Int, m: Int, d: Int, h: Int) =
        BaziCalculator.calculate(LocalDateTime.of(y, m, d, h, 0))

    /** 合成盘：己未 丁未 癸未 戊午（癸水孤立无气，满盘财官）。 */
    private fun syntheticRuoJi(): BaziResult = BaziResult(
        yearPillar = Pillar(HeavenlyStem.JI, EarthlyBranch.WEI),
        monthPillar = Pillar(HeavenlyStem.DING, EarthlyBranch.WEI),
        dayPillar = Pillar(HeavenlyStem.GUI, EarthlyBranch.WEI),
        hourPillar = Pillar(HeavenlyStem.WU, EarthlyBranch.WU),
        birthDateTime = LocalDateTime.of(1982, 7, 1, 12, 0),
    )

    /** 合成盘·旺极：甲木四柱全比劫印枭，无一点克耗泄。[yinZhong] 二印（子×2——案一百一十八：一二印枭＝印轻、地支不成局）/ 一印（子×1）。 */
    private fun syntheticWangJi(yinZhong: Boolean): BaziResult =
        if (yinZhong) {
            BaziResult(
                yearPillar = Pillar(HeavenlyStem.JIA, EarthlyBranch.ZI),
                monthPillar = Pillar(HeavenlyStem.YI, EarthlyBranch.MAO),
                dayPillar = Pillar(HeavenlyStem.JIA, EarthlyBranch.ZI),
                hourPillar = Pillar(HeavenlyStem.YI, EarthlyBranch.MAO),
                birthDateTime = LocalDateTime.of(1984, 3, 1, 12, 0),
            )
        } else {
            BaziResult(
                yearPillar = Pillar(HeavenlyStem.YI, EarthlyBranch.MAO),
                monthPillar = Pillar(HeavenlyStem.YI, EarthlyBranch.MAO),
                dayPillar = Pillar(HeavenlyStem.JIA, EarthlyBranch.ZI),
                hourPillar = Pillar(HeavenlyStem.YI, EarthlyBranch.MAO),
                birthDateTime = LocalDateTime.of(1984, 3, 1, 12, 0),
            )
        }

    // ── 第一讲 · 立场法：五行五关系 ──

    @Test
    fun `立场法 以用神为中心 五行五关系全覆盖`() {
        // 用神=木：同木帮、水生帮；木生火泄、木克土耗、金克木克——皆损
        assertEquals(JinBiaoStance.BANG to "同用神", JinBiaoCalculator.stanceAction(Element.WOOD, Element.WOOD))
        assertEquals(JinBiaoStance.BANG to "生用神", JinBiaoCalculator.stanceAction(Element.WOOD, Element.WATER))
        assertEquals(JinBiaoStance.SUN to "泄用神", JinBiaoCalculator.stanceAction(Element.WOOD, Element.FIRE))
        assertEquals(JinBiaoStance.SUN to "耗用神", JinBiaoCalculator.stanceAction(Element.WOOD, Element.EARTH))
        assertEquals(JinBiaoStance.SUN to "克用神", JinBiaoCalculator.stanceAction(Element.WOOD, Element.METAL))
    }

    // ── 第三讲 · 弱极从势（权威定论 100% 应验） ──

    @Test
    fun `弱极型一 孤立无气 官旺随官 用神取官杀`() {
        val r = JinBiaoCalculator.analyze(syntheticRuoJi(), null)
        assertTrue("印比全无（一点根都没有，全是克耗泄）——弱极型一", r.ruoJi && r.ruoJiType == JinBiaoRuoJiType.GU_LI)
        assertTrue("官党独大——官旺则要随官", r.quYongWay == JinBiaoQuYongWay.SUI_GUAN)
        assertEquals("用神五行=官杀之土", Element.EARTH, r.yongShenElement)
        assertTrue("己土透年干——七杀为用神代称", r.yongShenGod.chinese == "七杀")
        assertTrue("断语须含弱极从势与随官权威断", r.duanYu.contains("弱极") && r.duanYu.contains("随官"))
    }

    @Test
    fun `弱极从官 行比劫印运必大凶 行财官运必发达`() {
        val daYun = DaYunInfo(
            forward = true,
            qiYunText = "合成",
            startDate = LocalDateTime.of(1982, 7, 1, 0, 0),
            yuns = listOf(
                DaYun(Pillar(HeavenlyStem.GENG, EarthlyBranch.SHEN), 4, 1982, emptyList()),   // 庚申纯印
                DaYun(Pillar(HeavenlyStem.REN, EarthlyBranch.ZI), 14, 1992, emptyList()),     // 壬子纯比劫
                DaYun(Pillar(HeavenlyStem.BING, EarthlyBranch.CHEN), 24, 2002, emptyList()),  // 丙辰财官
            ),
        )
        val r = JinBiaoCalculator.analyze(syntheticRuoJi(), daYun)
        val yinYun = r.yuns[0]
        val biYun = r.yuns[1]
        val caiGuanYun = r.yuns[2]
        assertTrue("庚申印运——弱极行印地必凶无疑", yinYun.verdict == JinBiaoVerdict.XIONG)
        assertTrue("壬子比劫运——弱极行比劫地必凶无疑", biYun.verdict == JinBiaoVerdict.XIONG)
        assertTrue("印/比劫运标注大凶级别（勿看流年）",
            (yinYun.items + biYun.items).all { it.action.contains("必大凶") })
        assertTrue("丙辰财官运——随官之命走财官运必发达", caiGuanYun.verdict == JinBiaoVerdict.JI)
        assertTrue("大凶断语：轻则破大财重则牢狱死亡", r.duanYu.contains("破大财"))
    }

    // ── 第三讲续 · 旺极专旺 ──

    @Test
    fun `旺极 比劫当势随旺神 用神取比劫 好坏取决于大运`() {
        val r = JinBiaoCalculator.analyze(syntheticWangJi(yinZhong = true), null)
        assertTrue("四柱全比劫、无一点克耗泄——旺极", r.wangJi && r.wangJiType == JinBiaoWangJiType.BI_DANG_SHI)
        assertTrue("必然随其旺神——用神取比劫", r.quYongWay == JinBiaoQuYongWay.SUI_WANG)
        assertEquals("用神五行=日主本行之木", Element.WOOD, r.yongShenElement)
        assertTrue("年干甲透——比肩为用神代称", r.yongShenGod.chinese == "比肩")
        assertTrue("断语含旺极运断铁律", r.duanYu.contains("富贵自然显达") && r.duanYu.contains("九死一生"))
    }

    @Test
    fun `旺极运断 比印富贵显达 官杀凶祸即至 财地九死一生`() {
        val daYun = DaYunInfo(
            forward = true,
            qiYunText = "合成",
            startDate = LocalDateTime.of(1988, 3, 1, 0, 0),
            yuns = listOf(
                DaYun(Pillar(HeavenlyStem.REN, EarthlyBranch.ZI), 4, 1988, emptyList()),    // 壬子纯印
                DaYun(Pillar(HeavenlyStem.JIA, EarthlyBranch.YIN), 14, 1998, emptyList()),  // 甲寅比劫
                DaYun(Pillar(HeavenlyStem.GENG, EarthlyBranch.SHEN), 24, 2008, emptyList()), // 庚申官杀
                DaYun(Pillar(HeavenlyStem.WU, EarthlyBranch.CHEN), 34, 2018, emptyList()),   // 戊辰财
            ),
        )
        val r = JinBiaoCalculator.analyze(syntheticWangJi(yinZhong = true), daYun)
        assertTrue("壬子印运——运行比劫印绶富贵自然显达", r.yuns[0].verdict == JinBiaoVerdict.JI)
        assertTrue("甲寅比劫运——同旺神亦吉", r.yuns[1].verdict == JinBiaoVerdict.JI)
        assertTrue("庚申官运——运行官杀犯旺必然大凶", r.yuns[2].verdict == JinBiaoVerdict.XIONG)
        assertTrue("官杀运标注犯旺", r.yuns[2].items.any { it.action.contains("犯旺") })
        assertTrue("戊辰财运——立断九死一生", r.yuns[3].verdict == JinBiaoVerdict.XIONG)
        assertTrue("财运标注九死一生", r.yuns[3].items.all { it.action.contains("九死一生") })
    }

    @Test
    fun `旺极食伤运 印轻顺泄也是好运 两印支地支不成局走食伤运没事 地支印成局枭夺干支一体皆凶`() {
        val daYun = DaYunInfo(
            forward = true,
            qiYunText = "合成",
            startDate = LocalDateTime.of(1988, 3, 1, 0, 0),
            yuns = listOf(
                DaYun(Pillar(HeavenlyStem.DING, EarthlyBranch.SI), 4, 1988, emptyList()), // 丁巳纯食伤
            ),
        )
        val yinQing = JinBiaoCalculator.analyze(syntheticWangJi(yinZhong = false), daYun)   // 子×1：印轻
        val liangYin = JinBiaoCalculator.analyze(syntheticWangJi(yinZhong = true), daYun)   // 子×2：一二印枭——地支不成局
        val deJu = JinBiaoCalculator.analyze(syntheticQiangJi(deJu = true), daYun)          // 子×3＋亥：地支印成局
        assertTrue("局中印轻——食伤顺泄而行也是好运（吉）", yinQing.yuns[0].verdict == JinBiaoVerdict.JI)
        assertTrue("印轻食伤运标注顺泄可行", yinQing.yuns[0].items.all { it.action.contains("泄") })
        // 案一百一十八（师反事实「去掉两午火还没事」）：两印支＝一二印枭、地支不成局——走食伤运没事
        // （原基线「印党力≥2 即夺」据此改校为「地支印成局〔本气≥3／三合支全〕方夺」）
        assertTrue("两印支地支不成局——走食伤运没事（吉）", liangYin.yuns[0].verdict == JinBiaoVerdict.JI &&
            liangYin.yuns[0].items.none { it.action.contains("枭夺") })
        assertTrue("地支印成局——走食伤运枭神夺食：干支一体皆凶（走食伤运一定会出灾）",
            deJu.yuns[0].verdict == JinBiaoVerdict.XIONG &&
                deJu.yuns[0].items.all { it.xiongOverride && it.action.contains("一定会出灾") })
    }

    /** 合成盘·强极：[deJu] 印星得局（壬子 癸亥 甲子 壬子——剩下一两个比劫全是印）/ 未得局（甲子 乙卯 甲子 甲子——印比相当）。 */
    private fun syntheticQiangJi(deJu: Boolean): BaziResult =
        if (deJu) {
            BaziResult(
                yearPillar = Pillar(HeavenlyStem.REN, EarthlyBranch.ZI),
                monthPillar = Pillar(HeavenlyStem.GUI, EarthlyBranch.HAI),
                dayPillar = Pillar(HeavenlyStem.JIA, EarthlyBranch.ZI),
                hourPillar = Pillar(HeavenlyStem.REN, EarthlyBranch.ZI),
                birthDateTime = LocalDateTime.of(1984, 3, 1, 12, 0),
            )
        } else {
            BaziResult(
                yearPillar = Pillar(HeavenlyStem.JIA, EarthlyBranch.ZI),
                monthPillar = Pillar(HeavenlyStem.YI, EarthlyBranch.MAO),
                dayPillar = Pillar(HeavenlyStem.JIA, EarthlyBranch.ZI),
                hourPillar = Pillar(HeavenlyStem.JIA, EarthlyBranch.ZI),
                birthDateTime = LocalDateTime.of(1984, 3, 1, 12, 0),
            )
        }

    @Test
    fun `强极 印比同心 印比运定可亨通 印星得局化煞生印 财地触怒强神`() {
        val daYun = DaYunInfo(
            forward = true,
            qiYunText = "合成",
            startDate = LocalDateTime.of(1988, 3, 1, 0, 0),
            yuns = listOf(
                DaYun(Pillar(HeavenlyStem.REN, EarthlyBranch.ZI), 4, 1988, emptyList()),    // 壬子纯印
                DaYun(Pillar(HeavenlyStem.GENG, EarthlyBranch.SHEN), 14, 1998, emptyList()), // 庚申纯官杀
                DaYun(Pillar(HeavenlyStem.WU, EarthlyBranch.CHEN), 24, 2008, emptyList()),   // 戊辰纯财
            ),
        )
        val r = JinBiaoCalculator.analyze(syntheticQiangJi(deJu = true), daYun)
        assertTrue("命局印比叠叠、绝无财官食伤——强极印比同心", r.wangJi && r.wangJiType == JinBiaoWangJiType.YIN_BI_TONG_XIN)
        assertTrue("随其旺神——用神取比劫", r.quYongWay == JinBiaoQuYongWay.SUI_WANG)
        assertTrue("运行印比——人生定可亨通显达", r.yuns[0].verdict == JinBiaoVerdict.JI)
        assertTrue("庚干直克身——犯旺激怒（命一：官干无合化之路，虽得局亦不可触犯）", r.yuns[1].verdict == JinBiaoVerdict.XIONG)
        assertTrue("申支无合局——化煞生印之注仍存", r.yuns[1].items.any { it.action.contains("化煞生印") })
        assertTrue("行财地——财克印犯印之旺，大凶", r.yuns[2].verdict == JinBiaoVerdict.XIONG)
        assertTrue("财运标注犯印之旺出大灾", r.yuns[2].items.all { it.action.contains("犯印之旺") })
    }

    @Test
    fun `强极印未得局 官杀运无印可化仍大凶`() {
        val daYun = DaYunInfo(
            forward = true,
            qiYunText = "合成",
            startDate = LocalDateTime.of(1988, 3, 1, 0, 0),
            yuns = listOf(
                DaYun(Pillar(HeavenlyStem.GENG, EarthlyBranch.SHEN), 4, 1988, emptyList()), // 庚申纯官杀
            ),
        )
        val r = JinBiaoCalculator.analyze(syntheticQiangJi(deJu = false), daYun)
        assertTrue(r.wangJi && r.wangJiType == JinBiaoWangJiType.YIN_BI_TONG_XIN)
        assertTrue("印未得局——官杀运无印可化，仍大凶", r.yuns[0].verdict == JinBiaoVerdict.XIONG)
        assertTrue("断语标注印未得局走官运必大凶", r.duanYu.contains("印未得局") && r.duanYu.contains("必大凶"))
    }

    // ── 案一 · 坤造 壬戌 戊申 丁亥 庚戌（1982-09-01 戌时）——事实：未活过南方火运 ──

    @Test
    fun `案一 坤 壬戌戊申丁亥庚戌 弱极微浮印比 财解围 南方火运必大凶去世`() {
        val bazi = chart(1982, 9, 1, 19)
        assertTrue(bazi.fullBazi.startsWith("壬戌 戊申 丁亥 庚戌"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)

        // 大运与师传表一致：逆行 丁未(1990) 丙午 乙巳 甲辰 癸卯 壬寅 辛丑 庚子
        assertTrue(
            "逆行南方运与师传大运表一致",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("丁未(1990)", "丙午(2000)", "乙巳(2010)", "甲辰(2020)"),
        )

        // 金镖门：秋金肃杀、戌申西方得局、地支金水无一丝木火——弱极微浮印比（戌中丁借根无用）
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("弱极·微浮印比自顾不暇", jb.ruoJi && jb.ruoJiType == JinBiaoRuoJiType.WEI_FU)
        assertTrue("判据含藏根叛向（戌中丁火随秋金走）", jb.ruoJiBasis!!.contains("借根无用"))
        assertTrue("财官食并存——必要财运解围，用神取财（金）",
            jb.quYongWay == JinBiaoQuYongWay.CAI_JIE_WEI && jb.yongShenElement == Element.METAL)

        // 事实锚定：上来三步南方火运（丁未丙午乙巳）必凶无疑——命主在南方运中去世，没有活过南方运
        val south = jb.yuns.take(3)
        assertTrue("南方三步火运皆大凶（勿看流年）", south.all { it.verdict == JinBiaoVerdict.XIONG })
        assertTrue("比劫印地标注必大凶", south.flatMap { it.items }.any { it.action.contains("必大凶") })
        assertTrue("断语含大灾级别（破大财/牢狱/死亡）", jb.duanYu.contains("牢狱、死亡"))

        // 老引擎对照（双引擎铁律）：正财格成格、身弱——老引擎按身弱喜扶，金镖门判弱极帮之反害，
        // 事实（南方火运去世）站在金镖门口径——两引擎分歧点即此案教学点。
        val geju = cn.xulun.bazi.core.GeJuCalculator.determine(bazi)
        assertTrue("老引擎定正财格且身弱", geju.name == "正财格" && geju.strength == DayStrength.WEAK)
    }

    // ── 案二 · 乾造 癸卯 丙辰 庚寅 丁亥（1963-04-17 亥时）——事实：卯寅财运中考上大学 ──

    @Test
    fun `案二 乾 癸卯丙辰庚寅丁亥 三会叛局弱极 财解围 卯寅两运好运考上大学 帮身必凶`() {
        val bazi = chart(1963, 4, 17, 21)
        assertTrue(bazi.fullBazi.startsWith("癸卯 丙辰 庚寅 丁亥"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("乙卯(1967)", "甲寅(1977)", "癸丑(1987)", "壬子(1997)"),
        )

        // 金镖门：春天寅卯辰三会木局——辰印跟着木走等于没有，一点帮扶都没有
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("弱极·孤立无气（三会叛局）", jb.ruoJi && jb.ruoJiType == JinBiaoRuoJiType.GU_LI)
        assertTrue("判据含三会叛向与财坏印反好", jb.ruoJiBasis!!.contains("三会") && jb.ruoJiBasis.contains("财坏印"))
        assertTrue("财官食并存、伤官制杀——财和解食伤与官杀，用神取财（木）",
            jb.quYongWay == JinBiaoQuYongWay.CAI_JIE_WEI && jb.yongShenElement == Element.WOOD)
        assertTrue("取用依据含通关机理（气静和平）", jb.quYongBasis.contains("气静和平"))

        // 事实锚定：第一步乙卯、第二步甲寅走财运没帮身——自然是好运（那个年代考上大学）
        assertTrue("卯寅两运必好运", jb.yuns[0].verdict == JinBiaoVerdict.JI && jb.yuns[1].verdict == JinBiaoVerdict.JI)

        // 帮之反害：癸丑（丑印地）、庚戌（比劫）皆大凶；辛亥运辛金无根全生亥水——干化于支以食论（案三补丁），中平
        assertTrue("走帮身必大凶（癸丑丑印地、庚戌比劫）", listOf(2, 5).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
        assertTrue("辛亥运干化于支——以食伤论中平", jb.yuns[4].verdict == JinBiaoVerdict.PING &&
            jb.yuns[4].items.any { it.action.contains("干化于支") })

        // 老引擎对照（双引擎铁律）
        val geju = cn.xulun.bazi.core.GeJuCalculator.determine(bazi)
        assertTrue("老引擎定伤官格且身弱", geju.name == "伤官格" && geju.strength == DayStrength.WEAK)
    }

    // ── 案三 · 乾造 丙午 戊戌 戊午 丁巳（1966-10-26 巳时）——事实：金水运贫寒不死、寅运合印局大发 ──

    @Test
    fun `案三 乾 丙午戊戌戊午丁巳 强极印星得局 藏根作废 财地软档不死 寅卯运大发`() {
        val bazi = chart(1966, 10, 26, 9)
        assertTrue(bazi.fullBazi.startsWith("丙午 戊戌 戊午 丁巳"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("己亥(1971)", "庚子(1981)", "辛丑(1991)"),
        )

        // 金镖门：印比之支所藏财官食（戌中辛、巳中庚）跟着走作废——强极；印旺于比——印星得局
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("强极·印比同心", jb.wangJi && jb.wangJiType == JinBiaoWangJiType.YIN_BI_TONG_XIN)
        assertTrue("判据含藏根作废", jb.wangJiBasis!!.contains("借根无用") && jb.wangJiBasis.contains("同心"))
        assertTrue("得局——化煞生印、合印局则大发", jb.quYongBasis.contains("化煞生印") && jb.quYongBasis.contains("大发"))
        assertTrue("随旺神用神取比劫（土）", jb.quYongWay == JinBiaoQuYongWay.SUI_WANG && jb.yongShenElement == Element.EARTH)

        // 事实锚定：三步北方金水运家境贫寒但不至死亡（通关/盖头顺泄，大难不死必有后福）
        assertTrue(
            "己亥庚子财地软档——贫寒不顺，不至大凶",
            listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG && jb.yuns[it].items.any { a -> a.action.contains("不至大凶") } },
        )

        // 事实锚定：壬寅运壬水无根全生寅木——干化于支以寅论，寅午戌合印局——发达发大财；癸卯卯戌合火——发财很大
        assertTrue(
            "壬寅癸卯官杀化煞合印局大发（寒门贵客）",
            listOf(3, 4).all { jb.yuns[it].verdict == JinBiaoVerdict.JI && jb.yuns[it].items.any { a -> a.action.contains("大发") } },
        )
        assertTrue("壬寅运标注干化于支", jb.yuns[3].items.any { it.action.contains("干化于支") })

        // 老引擎对照（双引擎铁律）：建禄格身强
        val geju = cn.xulun.bazi.core.GeJuCalculator.determine(bazi)
        assertTrue("老引擎定建禄格且身强", geju.name.contains("建禄") && geju.strength == DayStrength.STRONG)
    }

    // ── 案四 · 乾造 癸亥 癸亥 戊辰 甲寅（1983-12-06 寅时）——辰虚土随财杀，财官食皆吉唯帮身贫凶 ──

    @Test
    fun `案四 乾 癸亥癸亥戊辰甲寅 辰虚土寅亥化木弱极随财杀 帮身反害贫凶`() {
        val bazi = chart(1983, 12, 6, 3)
        assertTrue(bazi.fullBazi.startsWith("癸亥 癸亥 戊辰 甲寅"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("壬戌(1993)", "辛酉(2003)", "庚申(2013)", "己未(2023)"),
        )

        // 金镖门：寅亥合化木满盘财杀——辰为东方虚土（水库随水），敌势滔天辰根作废→帮扶归零
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("弱极·孤立无气（辰虚土＋寅亥化木）", jb.ruoJi && jb.ruoJiType == JinBiaoRuoJiType.GU_LI)
        assertTrue("判据含寅亥合化木与辰虚土作废",
            jb.ruoJiBasis!!.contains("寅亥合化木") && jb.ruoJiBasis.contains("辰为东方虚土"))
        assertTrue("财旺独大——随财（杀一体），用神取财（水）",
            jb.quYongWay == JinBiaoQuYongWay.SUI_CAI && jb.yongShenElement == Element.WATER)

        // 随势皆吉：辛酉庚申（食生财顺）、乙卯（随财杀走官亦富贵）
        assertTrue(
            "走财走官走食伤皆顺皆吉",
            listOf(1, 2, 7).all { jb.yuns[it].verdict == JinBiaoVerdict.JI },
        )
        assertTrue("官运标注随财杀亦富贵", jb.yuns[7].items.any { it.action.contains("随财杀") })

        // 帮之反害：己未戊午丁巳丙辰（印比帮身）皆凶贫
        assertTrue(
            "走印比帮身运帮之反害，必大凶或贫穷",
            listOf(3, 4, 5, 6).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG },
        )
        assertTrue("断语含随势而走与帮之反害", jb.duanYu.contains("随势而走") && jb.duanYu.contains("帮之反害"))

        // 老引擎对照（双引擎铁律）：七杀格身弱（相神丙印化杀，成中有败）
        val geju = cn.xulun.bazi.core.GeJuCalculator.determine(bazi)
        assertTrue("老引擎定七杀格且身弱", geju.name == "七杀格" && geju.strength == DayStrength.WEAK)
    }

    // ── 案五 · 乾造 己丑 丙子 丁亥 庚子（2009-12-08 子时）——亥子丑方局弱极随官，南方方局破败 ──

    @Test
    fun `案五 乾 己丑丙子丁亥庚子 丙火自顾不暇方局弱极 财官运高人一等 南方连行破败`() {
        val bazi = chart(2009, 12, 8, 0)
        assertTrue(bazi.fullBazi.startsWith("己丑 丙子 丁亥 庚子"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运与师传表一致（起运极早）",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("乙亥(2010)", "甲戌(2020)", "癸酉(2030)"),
        )

        // 金镖门：丙火透干无根气＋亥子丑北方方局＋庚金财生杀＋湿土晦火——丙火比劫自顾不暇，弱极
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("弱极·微浮印比自顾不暇（丙火无根被克）", jb.ruoJi && jb.ruoJiType == JinBiaoRuoJiType.WEI_FU)
        assertTrue("判据含亥子丑方局叛向", jb.ruoJiBasis!!.contains("亥子丑"))
        assertTrue("官旺随官，用神取杀（水）", jb.quYongWay == JinBiaoQuYongWay.SUI_GUAN && jb.yongShenElement == Element.WATER)

        // 事实锚定：癸酉壬申财官运——比任何人都要高人一等、富贵发达
        assertTrue("癸酉壬申财官运必发达", listOf(2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })

        // 南方巳午未连行方局（辛未庚午己巳）——未午巳皆随火作比劫论，破败
        assertTrue("南方连行方局皆帮身破败", listOf(4, 5, 6).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
        assertTrue("辛未运标注随连行方局论", jb.yuns[4].items.any { it.action.contains("随连行方局") })
        assertTrue("乙亥甲戌印运帮之反害（顶多不死也必贫穷）", listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })

        // 老引擎对照（双引擎铁律）：七杀格身弱（成格，相神己食神制杀）
        val geju = cn.xulun.bazi.core.GeJuCalculator.determine(bazi)
        assertTrue("老引擎定七杀格且身弱", geju.name == "七杀格" && geju.strength == DayStrength.WEAK)
    }

    // ── 案七 · 乾造 戊午 壬戌 丁卯 癸卯（1978-11-01 卯时）——地支不载官寡去之，坎卦官运无成 ──

    @Test
    fun `案七 乾 戊午壬戌丁卯癸卯 官透两见地支不载 去寡 坎卦官运一事无成 木火好运`() {
        val bazi = chart(1978, 11, 1, 5)
        assertTrue(bazi.fullBazi.startsWith("戊午 壬戌 丁卯 癸卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("癸亥(1981)", "甲子(1991)", "乙丑(2001)"),
        )

        // 金镖门：天干一官一杀两透而地支不载——力量主要在地支，无根气＝无用之官，去寡优先于制杀
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("去寡·用神取伤官（土）", jb.quYongWay == JinBiaoQuYongWay.QU_GUA && jb.yongShenElement == Element.EARTH)
        assertTrue("取用依据含地支主宰与不用之官尽可去", jb.quYongBasis.contains("地支主宰") && jb.quYongBasis.contains("不用之官尽可去"))

        // 坎卦亥子官杀得禄强旺——顺着官杀，一事无成
        assertTrue("癸亥甲子官运皆凶", listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
        assertTrue("官运标注一世无成", jb.yuns[0].items.any { it.action.contains("一世无成") })

        // 木火运印旺身旺食伤亦旺——好运（寅卯辰连行方局亦随木作印论）
        assertTrue("丙寅丁卯木火运皆吉", listOf(3, 4).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("断语含违背官杀好运", jb.duanYu.contains("违背官杀") && jb.duanYu.contains("不可用水激"))

        // 老引擎对照（双引擎铁律）：伤官格——老引擎判身弱，金镖门地支主宰判身旺，强弱分歧即此案教学点
        val geju = cn.xulun.bazi.core.GeJuCalculator.determine(bazi)
        assertTrue("老引擎定伤官格", geju.name == "伤官格")
    }

    // ── 案八 · 乾造 癸丑 壬戌 丙午 庚寅（1973-11-06 寅时）——官有根财生非去寡，身旺用官 ──

    @Test
    fun `案八 乾 癸丑壬戌丙午庚寅 三条件差一点都不对 官有根财生则用官 财官运好制化运差`() {
        val bazi = chart(1973, 11, 6, 3)
        assertTrue(bazi.fullBazi.startsWith("癸丑 壬戌 丙午 庚寅"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("辛酉(1983)", "庚申(1993)", "己未(2003)"),
        )

        // 金镖门：寅午戌三合坐刃身旺，但丑中癸＝官有根气、庚财透干来生——条件②破，非去寡
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("身旺用官（配财），用神取官杀（水）", jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.WATER)
        assertTrue("取用依据含财滋弱杀与帮官杀好运", jb.quYongBasis.contains("财滋弱杀") && jb.quYongBasis.contains("帮官杀之运"))

        // 事实锚定：辛酉庚申财生官——帮官之运好运；己未之后食制印化比劫皆违官——差运
        assertTrue("辛酉庚申财运皆吉", listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("己未起六步制化比皆凶", (2..7).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
        assertTrue("断语含身旺用官总纲", jb.duanYu.contains("帮助官的运"))

        // 老引擎对照（双引擎铁律）：食神格（成格，相神庚食神生财）——财运两派同吉，官运金镖门独吉
        val geju = cn.xulun.bazi.core.GeJuCalculator.determine(bazi)
        assertTrue("老引擎定食神格", geju.name == "食神格")
    }

    // ── 案九 · 乾造 壬申 戊申 庚辰 甲申（1992-09-01 申时）——有泄路非旺极，用壬泄刚煞，戊土为病 ──

    @Test
    fun `案九 乾 壬申戊申庚辰甲申 非旺极有泄路 用壬泄刚煞 戊土为病 水运发富甲寅去病`() {
        val bazi = chart(1992, 9, 1, 15)
        assertTrue(bazi.fullBazi.startsWith("壬申 戊申 庚辰 甲申"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("己酉(1994)", "庚戌(2004)", "辛亥(2014)"),
        )

        // 金镖门：壬透通根申中壬（秋水通源、透干通根者不废）——有泄路，非旺极不从；无官必用食伤泄刚煞
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("壬水有劲有泄路——非旺极非弱极", !jb.wangJi && !jb.ruoJi)
        assertTrue("用神取食伤（水）", jb.quYongWay == JinBiaoQuYongWay.SHI_SHENG_CAI && jb.yongShenElement == Element.WATER)
        assertTrue("取用依据含泄刚煞与地支不载", jb.quYongBasis.contains("泄刚煞") && jb.quYongBasis.contains("地支不载"))
        assertTrue("断语含印为格局之病", jb.duanYu.contains("印为格局之病"))

        // 土金运病来皆差；水运帮用神发富；财运去病更佳
        assertTrue("己酉庚戌土金运皆凶", listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
        assertTrue("壬子水运帮用神发富", jb.yuns[3].verdict == JinBiaoVerdict.JI)
        assertTrue("甲寅乙卯财运去病更佳", listOf(5, 6).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("财运标注去病", jb.yuns[5].items.any { it.action.contains("去病") })

        // 老引擎对照（双引擎铁律）：建禄格成格——相神壬食伤生财，两派同取壬水
        val geju = cn.xulun.bazi.core.GeJuCalculator.determine(bazi)
        assertTrue("老引擎定建禄格", geju.name.contains("建禄"))
    }

    // ── 基础模型三命（第五讲口授：权在一人／昆仑之水）──

    @Test
    fun `命一 四庚辰 权在一人 天干可泄地支被夺 官干犯旺激怒 顺者当官丙运死`() {
        val bazi = BaziResult(
            yearPillar = Pillar(HeavenlyStem.GENG, EarthlyBranch.CHEN),
            monthPillar = Pillar(HeavenlyStem.GENG, EarthlyBranch.CHEN),
            dayPillar = Pillar(HeavenlyStem.GENG, EarthlyBranch.CHEN),
            hourPillar = Pillar(HeavenlyStem.GENG, EarthlyBranch.CHEN),
            birthDateTime = LocalDateTime.of(2000, 4, 15, 8, 0),
        )
        val daYun = DaYunInfo(
            forward = true, qiYunText = "合成",
            startDate = LocalDateTime.of(2004, 4, 15, 0, 0),
            yuns = listOf(
                DaYun(Pillar(HeavenlyStem.REN, EarthlyBranch.SHEN), 4, 2004, emptyList()),  // 壬申：食干泄＋比支顺
                DaYun(Pillar(HeavenlyStem.BING, EarthlyBranch.XU), 14, 2014, emptyList()),   // 丙戌：官干犯旺
            ),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("天干全比地支全印无一丝财官——旺强极", jb.wangJi)
        assertTrue("壬申——天干泄秀可行＋西方比地顺：好运（当官）", jb.yuns[0].verdict == JinBiaoVerdict.JI)
        assertTrue("壬干标注天干泄秀", jb.yuns[0].items.any { it.action.contains("天干泄秀") })
        assertTrue("丙戌——官干直克犯旺激怒：大凶（丙运死亡）", jb.yuns[1].verdict == JinBiaoVerdict.XIONG)
        assertTrue("丙干标注犯旺激怒", jb.yuns[1].items.any { it.action.contains("犯旺激怒") })
    }

    @Test
    fun `命二 癸酉甲子庚辰甲申 金水两旺顺金水 昆仑之势 火土逆则刑妻克子贫乏`() {
        val bazi = BaziResult(
            yearPillar = Pillar(HeavenlyStem.GUI, EarthlyBranch.YOU),
            monthPillar = Pillar(HeavenlyStem.JIA, EarthlyBranch.ZI),
            dayPillar = Pillar(HeavenlyStem.GENG, EarthlyBranch.CHEN),
            hourPillar = Pillar(HeavenlyStem.JIA, EarthlyBranch.SHEN),
            birthDateTime = LocalDateTime.of(1993, 12, 15, 15, 0),
        )
        val daYun = DaYunInfo(
            forward = true, qiYunText = "合成",
            startDate = LocalDateTime.of(1997, 12, 15, 0, 0),
            yuns = listOf(
                DaYun(Pillar(HeavenlyStem.GENG, EarthlyBranch.ZI), 4, 1997, emptyList()),  // 庚子：金水顺
                DaYun(Pillar(HeavenlyStem.WU, EarthlyBranch.WU), 14, 2007, emptyList()),    // 戊午：火土逆
            ),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("申子辰三合水局配酉金生源——昆仑之水顺金水", jb.quYongWay == JinBiaoQuYongWay.KUN_LUN && jb.yongShenElement == Element.WATER)
        assertTrue("庚子金水顺——当官好运", jb.yuns[0].verdict == JinBiaoVerdict.JI)
        assertTrue("戊午火土逆——刑妻克子贫乏", jb.yuns[1].verdict == JinBiaoVerdict.XIONG)
    }

    @Test
    fun `命三 壬子辛亥乙亥丙子 地支四水配金昆仑 不以日主论 木顺好运火逆倾家荡产`() {
        val bazi = BaziResult(
            yearPillar = Pillar(HeavenlyStem.REN, EarthlyBranch.ZI),
            monthPillar = Pillar(HeavenlyStem.XIN, EarthlyBranch.HAI),
            dayPillar = Pillar(HeavenlyStem.YI, EarthlyBranch.HAI),
            hourPillar = Pillar(HeavenlyStem.BING, EarthlyBranch.ZI),
            birthDateTime = LocalDateTime.of(1972, 11, 15, 0, 0),
        )
        val daYun = DaYunInfo(
            forward = true, qiYunText = "合成",
            startDate = LocalDateTime.of(1976, 11, 15, 0, 0),
            yuns = listOf(
                DaYun(Pillar(HeavenlyStem.GENG, EarthlyBranch.ZI), 4, 1976, emptyList()),  // 庚子：金水顺
                DaYun(Pillar(HeavenlyStem.JIA, EarthlyBranch.YIN), 14, 1986, emptyList()), // 甲寅：东方木顺泄
                DaYun(Pillar(HeavenlyStem.WU, EarthlyBranch.WU), 24, 1996, emptyList()),   // 戊午：火土逆
            ),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("地支四水配辛金——昆仑之水，围绕水说事", jb.quYongWay == JinBiaoQuYongWay.KUN_LUN && jb.yongShenElement == Element.WATER)
        assertTrue("取用依据含昆仑与不以日主论", jb.quYongBasis.contains("昆仑") && jb.quYongBasis.contains("不一定指日主"))
        assertTrue("庚子金水顺、甲寅东方木顺泄——皆好运", listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("甲寅标注顺泄", jb.yuns[1].items.any { it.action.contains("顺泄") })
        assertTrue("戊午火土逆——倾家荡产", jb.yuns[2].verdict == JinBiaoVerdict.XIONG)
    }

    // ── 案十/案十一 · 清浊章案例（第六讲） ──

    @Test
    fun `案十 癸酉甲子丙寅乙未 弱中变旺用官喜财生 半浊半清 庚申发财己未病运`() {
        val bazi = chart(1993, 12, 11, 13)
        assertTrue(bazi.fullBazi.startsWith("癸酉 甲子 丙寅 乙未"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("癸亥(1995)", "壬戌(2005)", "辛酉(2015)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("坐寅贴身印＋甲通根未，官被寅泄未克转衰——弱中变旺", jb.strength == DayStrength.STRONG && jb.strengthBasis.contains("弱中变旺"))
        assertTrue("旺则首选财官——用神取官（子水），喜酉金财生官", jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.WATER)
        assertTrue("未土克用神＋火克喜神财——双浊源，半浊半清（非清命）",
            jb.qingZhuo == JinBiaoQingZhuo.BAN_QING && jb.qingZhuoBasis.contains("兼病"))

        // 事实锚定：庚申运家业丰裕（申冲去寅、助起官星）发财——金水帮官皆吉
        assertTrue("癸亥辛酉庚申金水运皆吉", listOf(0, 2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        // 己未起火土病运皆凶（未克子水用神、丁得根克酉金喜神）
        assertTrue("己未戊午丁巳丙辰火土皆凶", listOf(4, 5, 6, 7).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
        assertTrue("断语含多成多败（跟清命不一样）", jb.duanYu.contains("多成多败"))

        // 老引擎对照：正官格
        val geju = cn.xulun.bazi.core.GeJuCalculator.determine(bazi)
        assertTrue("老引擎定正官格", geju.name == "正官格")
    }

    @Test
    fun `案十一 甲子丙寅己亥辛未 水生木官旺身弱用丙火印 水不透干通关相生 清命南方火运富贵`() {
        // 甲子年丙寅月无己亥日（1984 寅月内无）——教学例，按原文四柱合成盘
        val bazi = BaziResult(
            yearPillar = Pillar(HeavenlyStem.JIA, EarthlyBranch.ZI),
            monthPillar = Pillar(HeavenlyStem.BING, EarthlyBranch.YIN),
            dayPillar = Pillar(HeavenlyStem.JI, EarthlyBranch.HAI),
            hourPillar = Pillar(HeavenlyStem.XIN, EarthlyBranch.WEI),
            birthDateTime = LocalDateTime.of(1984, 2, 20, 13, 0),
        )
        val daYun = DaYunInfo(
            forward = true, qiYunText = "合成（顺行自丙寅）",
            startDate = LocalDateTime.of(1988, 2, 20, 0, 0),
            yuns = listOf(
                DaYun(Pillar(HeavenlyStem.DING, EarthlyBranch.MAO), 4, 1988, emptyList()),   // 丁卯
                DaYun(Pillar(HeavenlyStem.WU, EarthlyBranch.CHEN), 14, 1998, emptyList()),    // 戊辰
                DaYun(Pillar(HeavenlyStem.JI, EarthlyBranch.SI), 24, 2008, emptyList()),      // 己巳
                DaYun(Pillar(HeavenlyStem.GENG, EarthlyBranch.WU), 34, 2018, emptyList()),    // 庚午
                DaYun(Pillar(HeavenlyStem.XIN, EarthlyBranch.WEI), 44, 2028, emptyList()),    // 辛未
                DaYun(Pillar(HeavenlyStem.REN, EarthlyBranch.SHEN), 54, 2038, emptyList()),   // 壬申
            ),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("寅月官旺＋水生木财生官——身弱（未极，未土独根被克而印可用）",
            jb.strength == DayStrength.WEAK && !jb.ruoJi)
        assertTrue("身弱用印——丙火得用为用神", jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.FIRE)
        assertTrue("病神水不透干、经官木通关转而相生——丙火没被克：清命",
            jb.qingZhuo == JinBiaoQingZhuo.QING && jb.qingZhuoBasis.contains("相生有情"))
        // 走南方火运——印旺化杀、身衰补起：富贵（用印局印比连行方局整运作吉）
        assertTrue("南方巳午未连行火印运皆吉（杀旺印旺身衰补起，富贵）",
            listOf(2, 3, 4).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案十二 · 乙亥 庚辰 戊戌 丁巳（教学合成盘——乙亥年辰月无戊戌日）——三废全浊 ──

    @Test
    fun `案十二 乙亥庚辰戊戌丁巳 官食财三废 全浊用神无着落 一事无成`() {
        val bazi = BaziResult(
            yearPillar = Pillar(HeavenlyStem.YI, EarthlyBranch.HAI),
            monthPillar = Pillar(HeavenlyStem.GENG, EarthlyBranch.CHEN),
            dayPillar = Pillar(HeavenlyStem.WU, EarthlyBranch.XU),
            hourPillar = Pillar(HeavenlyStem.DING, EarthlyBranch.SI),
            birthDateTime = LocalDateTime.of(1995, 4, 20, 9, 0),
        )
        val daYun = DaYunInfo(
            forward = false, qiYunText = "合成（逆行自庚辰）",
            startDate = LocalDateTime.of(1999, 4, 20, 0, 0),
            yuns = listOf(
                DaYun(Pillar(HeavenlyStem.JI, EarthlyBranch.MAO), 4, 1999, emptyList()),
                DaYun(Pillar(HeavenlyStem.WU, EarthlyBranch.YIN), 14, 2009, emptyList()),
                DaYun(Pillar(HeavenlyStem.DING, EarthlyBranch.CHOU), 24, 2019, emptyList()),
                DaYun(Pillar(HeavenlyStem.BING, EarthlyBranch.ZI), 34, 2029, emptyList()),
            ),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("辰月土旺、火随土走比劫旺克财——身旺", jb.strength == DayStrength.STRONG)
        assertTrue("官被庚金克且财源亥被巳冲断——官废不能用（不用之官尽可去）；只能用食神泄我去官",
            jb.quYongWay == JinBiaoQuYongWay.SHI_SHENG_CAI && jb.yongShenElement == Element.METAL)
        assertTrue("官食财三废俱浊——全浊", jb.qingZhuo == JinBiaoQingZhuo.QUAN_ZHUO && jb.qingZhuoBasis.contains("三者俱废"))
        assertTrue("断语一事无成", jb.duanYu.contains("一事无成"))
    }

    // ── 案十三 · 癸亥 己未 丙午 己丑（1983-07-17 丑时）——伤官得局旺中变弱，用木两用，卯寅补拱发财 ──

    @Test
    fun `案十三 乾 癸亥己未丙午己丑 伤官得局旺中变弱 用木疏土生身 乙卯甲寅补拱发财`() {
        val bazi = chart(1983, 7, 17, 1)
        assertTrue(bazi.fullBazi.startsWith("癸亥 己未 丙午 己丑"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("戊午", "丁巳", "丙辰").mapIndexed { i, s -> s + "(${daYun.yuns[i].startYear})" }.map { it },
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("未月季土晦火、伤官得局泄过——旺中变弱（身弱）", jb.strength == DayStrength.WEAK && !jb.ruoJi)
        assertTrue("用神取印木——两用：疏土克伤官局＋生身",
            jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.WOOD && jb.quYongBasis.contains("印两用"))

        // 事实锚定：乙卯甲寅运——亥卯未拱局补成／寅亥合木，用神木到，发财
        val yunNames = jb.yuns.map { it.yunName }
        val yiMao = jb.yuns[yunNames.indexOfFirst { it.startsWith("乙卯") }]
        val jiaYin = jb.yuns[yunNames.indexOfFirst { it.startsWith("甲寅") }]
        assertTrue("乙卯运亥卯未补成印局大发", yiMao.verdict == JinBiaoVerdict.JI && yiMao.items.any { it.action.contains("补成") })
        assertTrue("甲寅运寅亥合木用神到位——发财", jiaYin.verdict == JinBiaoVerdict.JI)
    }

    // ── 案十四 · 丁卯 丁未 庚午 己卯（1987-07-20 卯时）——火炎土焦清枯，好运仅温饱 ──

    @Test
    fun `案十四 乾 丁卯丁未庚午己卯 木火两旺身弱只能用印 火炎土焦清枯 东方运一事无成`() {
        val bazi = chart(1987, 7, 20, 5)
        assertTrue(bazi.fullBazi.startsWith("丁卯 丁未 庚午 己卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("丙午(1991)", "乙巳(2001)", "甲辰(2011)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("木生火木克土木火两旺、庚无根——身弱", jb.strength == DayStrength.WEAK && !jb.ruoJi)
        assertTrue("只能用印（土）——最起码土帮我扛了一下火",
            jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.EARTH)
        assertTrue("火炎土焦（燥土难生金）＋木克土——病太大一点救没有：清枯",
            jb.qingZhuo == JinBiaoQingZhuo.QING_KU && jb.qingZhuoBasis.contains("火炎土焦"))
        assertTrue("断语含温饱与一事无成", jb.duanYu.contains("温饱") && jb.duanYu.contains("一事无成"))

        // 好运稍好（丙午官生印——温饱）；东方运（癸卯壬寅木地——干化于支）克用生忌，一事无成
        assertTrue("丙午好运——稍好温饱", jb.yuns[0].verdict == JinBiaoVerdict.JI)
        assertTrue("癸卯壬寅东方木运皆凶", listOf(3, 4).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
    }

    // ── 案十五~案二十一 · 气象调候七例（寒甚要暖有气，暖至要寒有根） ──

    @Test
    fun `案十五 甲申丙子庚辰戊寅 偏寒丙火有气 用丙调候 木火运当官`() {
        val bazi = chart(2004, 12, 27, 3)
        assertTrue(bazi.fullBazi.startsWith("甲申 丙子 庚辰 戊寅"))
        val daYun = DaYunInfo(true, "合成", LocalDateTime.of(2008, 12, 27, 0, 0), listOf(
            DaYun(Pillar(HeavenlyStem.JIA, EarthlyBranch.YIN), 4, 2008, emptyList()),
            DaYun(Pillar(HeavenlyStem.REN, EarthlyBranch.ZI), 14, 2018, emptyList()),
        ))
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("偏寒而丙有气（甲贴丙＋寅根）——气象调候用火", jb.quYongWay == JinBiaoQuYongWay.TIAO_HOU && jb.yongShenElement == Element.FIRE)
        assertTrue("得气之寒遇暖而发——甲寅木火运当官", jb.yuns[0].verdict == JinBiaoVerdict.JI)
        assertTrue("壬子金水助寒——差", jb.yuns[1].verdict == JinBiaoVerdict.XIONG)
    }

    @Test
    fun `案十六 己酉丙子庚辰甲申 辰化金甲隔位不载 丙无气不调候 火运一事无成`() {
        val bazi = BaziResult(
            Pillar(HeavenlyStem.JI, EarthlyBranch.YOU), Pillar(HeavenlyStem.BING, EarthlyBranch.ZI),
            Pillar(HeavenlyStem.GENG, EarthlyBranch.CHEN), Pillar(HeavenlyStem.JIA, EarthlyBranch.SHEN),
            LocalDateTime.of(1969, 12, 20, 3, 0),
        )
        val daYun = DaYunInfo(false, "合成", LocalDateTime.of(1973, 12, 20, 0, 0), listOf(
            DaYun(Pillar(HeavenlyStem.DING, EarthlyBranch.SI), 4, 1973, emptyList()),
            DaYun(Pillar(HeavenlyStem.REN, EarthlyBranch.SHEN), 14, 1983, emptyList()),
        ))
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("金局夺辰、甲隔位地支不载——丙无气，不顺调候顺金水", jb.quYongWay == JinBiaoQuYongWay.KUN_LUN && jb.yongShenElement == Element.WATER)
        assertTrue("走丁巳助火调候——一事无成", jb.yuns[0].verdict == JinBiaoVerdict.XIONG && jb.yuns[0].items.any { it.action.contains("不调候") })
        assertTrue("金水顺——好运", jb.yuns[1].verdict == JinBiaoVerdict.JI)
    }

    @Test
    fun `案十七 丁丑丙午丙午壬辰 仲夏燥壬水有根 可调候 金水运当官富贵`() {
        val bazi = chart(1997, 7, 3, 7)
        assertTrue(bazi.fullBazi.startsWith("丁丑 丙午 丙午 壬辰"))
        val daYun = DaYunInfo(true, "合成", LocalDateTime.of(2001, 7, 3, 0, 0), listOf(
            DaYun(Pillar(HeavenlyStem.GENG, EarthlyBranch.SHEN), 4, 2001, emptyList()),
            DaYun(Pillar(HeavenlyStem.BING, EarthlyBranch.WU), 14, 2011, emptyList()),
        ))
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("燥而壬坐辰库有根——可调候用水", jb.quYongWay == JinBiaoQuYongWay.TIAO_HOU && jb.yongShenElement == Element.WATER)
        assertTrue("庚申金水运——当官富贵（得大气象）", jb.yuns[0].verdict == JinBiaoVerdict.JI)
        assertTrue("丙午火运——凶", jb.yuns[1].verdict == JinBiaoVerdict.XIONG)
    }

    @Test
    fun `案十八 癸未丁巳丙午癸巳 癸水无根不能调 走水运犯火之旺一败如灰`() {
        val bazi = chart(2003, 6, 2, 9)
        assertTrue(bazi.fullBazi.startsWith("癸未 丁巳 丙午 癸巳"))
        val daYun = DaYunInfo(true, "合成", LocalDateTime.of(2007, 6, 2, 0, 0), listOf(
            DaYun(Pillar(HeavenlyStem.REN, EarthlyBranch.ZI), 4, 2007, emptyList()),
        ))
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("壬子水运——调候神无根强走犯火之旺：一败如灰",
            jb.yuns[0].verdict == JinBiaoVerdict.XIONG && jb.yuns[0].items.any { it.action.contains("犯火之旺") })
    }

    @Test
    fun `案十九 丙辰辛丑庚辰丙子 暖无气 走丙午丁未离婚克子一事无成`() {
        val bazi = chart(1977, 1, 23, 0)
        assertTrue(bazi.fullBazi.startsWith("丙辰 辛丑 庚辰 丙子"))
        val daYun = DaYunInfo(false, "合成", LocalDateTime.of(1981, 1, 23, 0, 0), listOf(
            DaYun(Pillar(HeavenlyStem.BING, EarthlyBranch.WU), 4, 1981, emptyList()),
            DaYun(Pillar(HeavenlyStem.DING, EarthlyBranch.WEI), 14, 1991, emptyList()),
        ))
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("丙火地支无根无气（隔位无贴生）——强走火运调候反凶",
            listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG } &&
                jb.yuns.all { it.items.any { i -> i.action.contains("不调候") } })
    }

    @Test
    fun `案二十 丁未壬子庚戌丙戌 戌戌火库藏丁 火有根气可以调候`() {
        val bazi = chart(1967, 12, 12, 19)
        assertTrue(bazi.fullBazi.startsWith("丁未 壬子 庚戌 丙戌"))
        val jb = JinBiaoCalculator.analyze(bazi, null)
        assertTrue("子月寒而丁丙透、戌戌未藏丁——火有根气，气象调候用火",
            jb.quYongWay == JinBiaoQuYongWay.TIAO_HOU && jb.yongShenElement == Element.FIRE)
    }

    @Test
    fun `案二十一 癸未丁巳甲午庚午 癸无根不能调 走壬水犯火之旺死`() {
        val bazi = BaziResult(
            Pillar(HeavenlyStem.GUI, EarthlyBranch.WEI), Pillar(HeavenlyStem.DING, EarthlyBranch.SI),
            Pillar(HeavenlyStem.JIA, EarthlyBranch.WU), Pillar(HeavenlyStem.GENG, EarthlyBranch.WU),
            LocalDateTime.of(2003, 5, 21, 11, 0),
        )
        val daYun = DaYunInfo(true, "合成", LocalDateTime.of(2007, 5, 21, 0, 0), listOf(
            DaYun(Pillar(HeavenlyStem.REN, EarthlyBranch.SHEN), 4, 2007, emptyList()),
        ))
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("巳午未三会火局叛向——甲木无援从儿，顺火之势", jb.quYongWay == JinBiaoQuYongWay.SUI_SHI && jb.yongShenElement == Element.FIRE)
        assertTrue("壬申水运——犯火之旺：死", jb.yuns[0].verdict == JinBiaoVerdict.XIONG && jb.yuns[0].items.any { it.action.contains("犯火之旺") })
    }

    // ── 案廿二 · 己酉 丙寅 庚申 庚辰（1969-02-14 辰时）——财滋弱杀·财被劫大运解病 ──

    @Test
    fun `案廿二 己酉丙寅庚申庚辰 财滋弱杀 财被劫杀弱无妨 北方水运解病一样富贵`() {
        val bazi = chart(1969, 2, 14, 7)
        assertTrue(bazi.fullBazi.startsWith("己酉 丙寅 庚申 庚辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("乙丑(1972)", "甲子(1982)", "癸亥(1992)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("土金两旺身强、丙杀露而无食伤——有财有官杀优先用杀（财滋弱杀）",
            jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.FIRE)
        assertTrue("财被劫（寅申冲）杀弱无妨——大运解病一样富贵，勿断贫",
            jb.quYongBasis.contains("勿见杀弱财弱断贫") && jb.quYongBasis.contains("解病"))

        // 北方水运泄金生木通关解病——一样发富发贵；西方金地加重金克木之病——差
        assertTrue("甲子癸亥水运药神到——吉", listOf(1, 2).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("辛酉庚申金地助病——凶", listOf(4, 5).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
    }

    // ── 案廿三 · 丙申 庚寅 庚申 辛巳（1956-02-23 巳时）——财滋弱杀·火运双用当官 ──

    @Test
    fun `案廿三 丙申庚寅庚申辛巳 巳随金走杀真弱通寅根不去杀 火运双用当官 西方差`() {
        val bazi = chart(1956, 2, 23, 9)
        assertTrue(bazi.fullBazi.startsWith("丙申 庚寅 庚申 辛巳"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("辛卯(1959)", "壬辰(1969)", "癸巳(1979)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("两申贴克寅＋天干三金——身旺；巳随金走不作火根、丙杀真弱而通寅根",
            jb.strength == DayStrength.STRONG && jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.FIRE)
        assertTrue("杀有根气不能去杀——必须财滋弱杀、禁制杀（制杀贫穷欠债）",
            jb.quYongBasis.contains("巳随") && jb.quYongBasis.contains("禁制杀"))

        // 火运双用（杀通根＋克金护寅）——当官；西方土金助病差
        assertTrue("癸巳甲午火运皆吉", listOf(2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("巳午火运标注双用当官", jb.yuns[2].items.any { it.action.contains("当官") } || jb.yuns[3].items.any { it.action.contains("当官") })
        assertTrue("戊戌西方土金凶", jb.yuns[7].verdict == JinBiaoVerdict.XIONG)
    }

    // ── 案廿四 · 癸未 甲子 戊午 癸亥（2003-12-11 亥时，坤）——财党杀攻身·财滋弱杀反例 ──

    @Test
    fun `案廿四 坤 癸未甲子戊午癸亥 身弱财党杀攻身财破印 非贫即夭 丙寅化杀稍安`() {
        val bazi = chart(2003, 12, 11, 21)
        assertTrue(bazi.fullBazi.startsWith("癸未 甲子 戊午 癸亥"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("乙丑(2012)", "丙寅(2022)", "丁卯(2032)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("旺财党杀攻身＋财先破印＋坐下有根非从——财党杀攻身档",
            jb.quYongWay == JinBiaoQuYongWay.GONG_SHEN && jb.yongShenElement == Element.EARTH)
        assertTrue("取用依据含反例框架（身强用杀才行财滋弱杀）", jb.quYongBasis.contains("反例") && jb.quYongBasis.contains("非贫即夭"))
        assertTrue("断语含肾病与非贫即夭", jb.duanYu.contains("非贫即夭") && jb.duanYu.contains("肾病"))

        // 丙寅印透化杀——好运稍安（然身太衰难救本）；壬申财滋杀——最忌
        assertTrue("丙寅运化杀稍安（中平）", jb.yuns[1].verdict == JinBiaoVerdict.PING)
        assertTrue("壬申财地凶", jb.yuns[7].verdict == JinBiaoVerdict.XIONG)
    }

    // ── 案廿五 · 壬戌 乙巳 戊戌 壬戌（1982-05-15 戌时，坤）——财滋弱官同格·女命官断 ──

    @Test
    fun `案廿五 坤 壬戌乙巳戊戌壬戌 财滋弱官同格不区分 女命用官家庭主妇夫收入佳`() {
        val bazi = chart(1982, 5, 15, 19)
        assertTrue(bazi.fullBazi.startsWith("壬戌 乙巳 戊戌 壬戌"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("甲辰(1985)", "癸卯(1995)", "壬寅(2005)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("身强＋用官＋财生——财滋弱杀/弱官同格不区分", jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.WOOD)
        assertTrue("取用依据含同格不区分", jb.quYongBasis.contains("不区分"))
        assertTrue("女命用官——家庭主妇或官方工作断（事实：家庭主妇，夫收入不错）",
            jb.duanYu.contains("家庭主妇") && jb.duanYu.contains("百分之百"))

        // 走帮官杀财之运即好运（调候让位）：癸卯壬寅官杀得地吉；戊戌比劫夺财凶
        assertTrue("癸卯壬寅官杀得地皆吉", listOf(1, 2).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("戊戌比劫夺财凶", jb.yuns[6].verdict == JinBiaoVerdict.XIONG)
    }

    // ── 案廿六 · 戊子 甲寅 戊午 甲寅（合成盘，乾）——杀重用印·坐下有情 ──

    @Test
    fun `案廿六 乾 戊子甲寅戊午甲寅 杀重用印坐下印有情 子午冲寅隔属友情`() {
        val bazi = BaziResult(
            Pillar(HeavenlyStem.WU, EarthlyBranch.ZI), Pillar(HeavenlyStem.JIA, EarthlyBranch.YIN),
            Pillar(HeavenlyStem.WU, EarthlyBranch.WU), Pillar(HeavenlyStem.JIA, EarthlyBranch.YIN),
            LocalDateTime.of(2008, 2, 15, 3, 0),
        )
        val daYun = DaYunInfo(true, "合成（顺行自甲寅）", LocalDateTime.of(2012, 2, 15, 0, 0), listOf(
            DaYun(Pillar(HeavenlyStem.DING, EarthlyBranch.SI), 4, 2012, emptyList()),  // 丁巳火印帮身
            DaYun(Pillar(HeavenlyStem.GENG, EarthlyBranch.SHEN), 14, 2022, emptyList()), // 庚申金党杀
        ))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("官杀党力10压倒性、印比3.5——杀重身弱不翻（护栏）", jb.strength == DayStrength.WEAK)
        assertTrue("杀重用印格——用神取坐下印（午火）",
            jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.FIRE)
        assertTrue("取用依据含化之以德与坐下有情", jb.quYongBasis.contains("化之以德") && jb.quYongBasis.contains("情分"))
        assertTrue("子午之冲有寅卡中属友情——冲化为生不作冲伤",
            jb.health.supports.any { it.contains("情分") } && jb.health.damages.none { it.contains("冲") })
        assertTrue("丁巳火运帮身吉、庚申金党杀凶", jb.yuns[0].verdict == JinBiaoVerdict.JI && jb.yuns[1].verdict == JinBiaoVerdict.XIONG)
    }

    // ── 案廿七 · 戊辰 庚申 甲子 甲子（1988-09-06 早子时，乾）——杀重用印·昆仑让位 ──

    @Test
    fun `案廿七 乾 戊辰庚申甲子甲子 辰贴申生金会局被夺 杀重用印坐下印有情`() {
        val bazi = chart(1988, 9, 6, 0)
        assertTrue(bazi.fullBazi.startsWith("戊辰 庚申 甲子 甲子"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("辛酉(1989)", "壬戌(1999)", "癸亥(2009)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("申月金旺辰生金——金旺杀重、甲无载身弱（干多不如支重）", jb.strength == DayStrength.WEAK)
        assertTrue("杀重用印格（昆仑让位）——用神取坐下印（子水）",
            jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.WATER)
        assertTrue("取用依据含辰贴申生金与情分与寒木向阳",
            jb.quYongBasis.contains("辰贴申必生金") && jb.quYongBasis.contains("情分") && jb.quYongBasis.contains("寒木向阳"))

        // 金水帮印身皆吉（没火一样当官）；土止水凶
        assertTrue("辛酉癸亥甲子金水运皆吉", listOf(0, 2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("壬戌运戌土止水——非吉（干支分论偏凶）", jb.yuns[1].verdict != JinBiaoVerdict.JI)
    }

    // ── 案廿八 · 戊午 丙辰 庚寅 丙戌（合成盘，乾）——杀重用印·湿土晦火·财病化有情 ──

    @Test
    fun `案廿八 乾 戊午丙辰庚寅丙戌 火局克庚不昆仑 杀重用印湿土晦火 寅病化有情当官富贵`() {
        val bazi = BaziResult(
            Pillar(HeavenlyStem.WU, EarthlyBranch.WU), Pillar(HeavenlyStem.BING, EarthlyBranch.CHEN),
            Pillar(HeavenlyStem.GENG, EarthlyBranch.YIN), Pillar(HeavenlyStem.BING, EarthlyBranch.XU),
            LocalDateTime.of(1978, 4, 20, 19, 0),
        )
        val daYun = DaYunInfo(true, "合成（顺行自丙辰）", LocalDateTime.of(1982, 4, 20, 0, 0), listOf(
            DaYun(Pillar(HeavenlyStem.DING, EarthlyBranch.SI), 4, 1982, emptyList()),
            DaYun(Pillar(HeavenlyStem.GENG, EarthlyBranch.SHEN), 34, 2012, emptyList()),
        ))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("火局克庚——杀旺身弱非昆仑（局克日主不为顺）", jb.quYongWay != JinBiaoQuYongWay.KUN_LUN)
        assertTrue("印辰有气不随杀走——杀重用印格，用神取印（土）",
            jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.EARTH)
        assertTrue("湿土晦火养金＋寅病经火化有情＋豁免旺衰",
            jb.quYongBasis.contains("湿土") && jb.quYongBasis.contains("不受木的克") && jb.quYongBasis.contains("有情豁免"))
        assertTrue("财不透干经官通关——清（当官富贵）", jb.qingZhuo == JinBiaoQingZhuo.QING)
    }

    // ── 案廿九 · 癸亥 癸亥 丁卯 癸卯（1983-12-05 卯时，乾）——众杀混行一仁可化 ──

    @Test
    fun `案廿九 乾 癸亥癸亥丁卯癸卯 三癸两亥杀旺 坐下卯仁化杀有情 金运伤用运过即复`() {
        val bazi = chart(1983, 12, 5, 5)
        assertTrue(bazi.fullBazi.startsWith("癸亥 癸亥 丁卯 癸卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("壬戌(1992)", "辛酉(2002)", "庚申(2012)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("杀旺无疑、印化之以德、坐下卯——杀重用印格", jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.WOOD)
        assertTrue("众杀混行一仁可化＋运过即复入据", jb.quYongBasis.contains("众杀混行，一仁可化") && jb.quYongBasis.contains("运一过功能即复"))
        assertTrue("坐下有情——官杀全往坐下来生拱，外界有情即富贵", jb.quYongBasis.contains("情分"))

        // 庚申辛酉金克木用神被伤——事业很差（一事无成甚至贫夭）
        assertTrue("辛酉庚申金运皆凶", listOf(1, 2).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
    }

    // ── 案三十 · 戊辰 戊午 壬辰 甲辰（1988-06-06 辰时，乾）——食神制杀·日主通根三辰 ──

    @Test
    fun `案三十 乾 戊辰戊午壬辰甲辰 壬通根三辰有根气 食神制杀成格 妙在无金一将当关`() {
        val bazi = chart(1988, 6, 6, 7)
        assertTrue(bazi.fullBazi.startsWith("戊辰 戊午 壬辰 甲辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { it.pillar.fullName } == listOf("己未", "庚申", "辛酉"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("日主通根三个辰（辰中癸）＝有根气，不弱极——足以食神制杀卫身成格",
            !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.ZHI_SHA && jb.yongShenElement == Element.WOOD)
        assertTrue("取用依据含通根三支、妙在无金、一将当关",
            jb.quYongBasis.contains("通根三支") && jb.quYongBasis.contains("妙在无金") && jb.quYongBasis.contains("一将当关"))
        assertTrue("有根气豁免替换贫穷断", !jb.duanYu.contains("贫穷汉"))

        // 妙在无金——金运（庚申辛酉）印夺食反凶；水木帮身食皆吉
        assertTrue("庚申辛酉金运（印夺食）皆凶", listOf(1, 2).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
        assertTrue("癸亥甲子乙丑水木运皆吉", listOf(4, 5, 6).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案卅一 · 庚申 庚辰 甲戌 丙寅（1980-05-01 寅时，乾）——食神制杀·气贯生时 ──

    @Test
    fun `案卅一 乾 庚申庚辰甲戌丙寅 时支寅木气贯生时 辰戌冲砍余气根 食神制杀印运夺食不可`() {
        val bazi = chart(1980, 5, 1, 3)
        assertTrue(bazi.fullBazi.startsWith("庚申 庚辰 甲戌 丙寅"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { it.pillar.fullName } == listOf("辛巳", "壬午", "癸未"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("时支寅本气根（气贯生时）＋杀旺＋丙食有力＋印微不夺食——食神制杀格",
            jb.quYongWay == JinBiaoQuYongWay.ZHI_SHA && jb.yongShenElement == Element.FIRE)
        assertTrue("取用依据含气贯生时、辰戌冲砍根、印运夺食",
            jb.quYongBasis.contains("气贯生时") && jb.quYongBasis.contains("藏金暗相砍木") && jb.quYongBasis.contains("印运夺食"))

        // 壬午癸未干头水在南方力减——终究差一点（非大凶）；午地支帮食伤
        assertTrue("壬午癸未非凶（干头印在南方力减）", listOf(1, 2).all { jb.yuns[it].verdict != JinBiaoVerdict.XIONG })
    }

    // ── 案卅二 · 壬子 壬子 丙戌 戊戌（1972-12-21 戌时，乾）——食神制杀·退而求其次 ──

    @Test
    fun `案卅二 乾 壬子壬子丙戌戊戌 杀旺无印 丙两处库根通根 退而求其次食神制杀`() {
        val bazi = chart(1972, 12, 21, 19)
        assertTrue(bazi.fullBazi.startsWith("壬子 壬子 丙戌 戊戌"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("癸丑(1977)", "甲寅(1987)", "乙卯(1997)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("杀极旺无印食透藏根两处——不弱极，退而求其次食神制杀",
            !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.ZHI_SHA && jb.yongShenElement == Element.EARTH)
        assertTrue("取用依据含首先考虑印、退而求其次、没有用印的厉害",
            jb.quYongBasis.contains("首先考虑有没有印") && jb.quYongBasis.contains("退而求其次") && jb.quYongBasis.contains("没有用印的厉害"))

        // 壬子型（不是克就是泄、身无力）——印运反是好运：大运补印化杀帮身（师断「走印运克食神反而好」）
        assertTrue("甲寅乙卯印运化杀帮身皆吉", listOf(1, 2).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("丙辰之辰随寅卯辰方局作印论——亦吉", jb.yuns[3].verdict == JinBiaoVerdict.JI)
        assertTrue("丁巳戊午火土皆吉", listOf(4, 5).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案卅三 · 壬戌 壬子 丙戌 己丑（1982-12-29 丑时，乾）——退而求其次·印运反好 ──

    @Test
    fun `案卅三 乾 壬戌壬子丙戌己丑 杀旺无印食制退而求其次 印运反好甲寅本科乙卯得财`() {
        val bazi = chart(1982, 12, 29, 1)
        assertTrue(bazi.fullBazi.startsWith("壬戌 壬子 丙戌 己丑"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("癸丑(1985)", "甲寅(1995)", "乙卯(2005)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("杀旺无印、丙通两根得气——退而求其次食制，不弱极",
            !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.ZHI_SHA && jb.yongShenElement == Element.EARTH)
        assertTrue("取用依据含不如印化层次高与印运好运",
            jb.quYongBasis.contains("不如印化层次高") && jb.quYongBasis.contains("印运反是好运"))

        // 事实锚定：甲寅运本科、乙卯运做生意得财——印运化杀帮身好运
        assertTrue("甲寅乙卯印运皆吉（本科/得财）", listOf(1, 2).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("丁巳戊午火土亦吉", listOf(4, 5).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案卅四 · 壬申 丙午 庚午 丙戌（1992-06-23 戌时，乾）——食神制杀·禄根型做官 ──

    @Test
    fun `案卅四 乾 壬申丙午庚午丙戌 申为庚禄不克泄 禄根型食制 金水俱吉做官`() {
        val bazi = chart(1992, 6, 23, 19)
        assertTrue(bazi.fullBazi.startsWith("壬申 丙午 庚午 丙戌"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("丁未(1996)", "戊申(2006)", "己酉(2016)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("杀旺食透禄根——禄根型食制（非调候面）",
            jb.quYongWay == JinBiaoQuYongWay.ZHI_SHA && jb.yongShenElement == Element.WATER)
        assertTrue("取用依据含禄根不克泄与做官",
            jb.quYongBasis.contains("禄根不克泄") && jb.quYongBasis.contains("要做官"))

        // 帮食（水）兼帮身（金）俱吉——金水好运做官；火土凶
        assertTrue("庚戌辛亥壬子癸丑金水四步皆吉", listOf(3, 4, 5, 6).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("丁未火土凶", jb.yuns[0].verdict == JinBiaoVerdict.XIONG)
    }

    // ── 案卅五 · 癸丑 戊午 丙午 壬辰（合成盘，乾）——合官留杀·清格 ──

    @Test
    fun `案卅五 乾 癸丑戊午丙午壬辰 两刃身旺官杀先用 戊癸合官留杀清格 有情豁免旺衰当官`() {
        val bazi = BaziResult(
            Pillar(HeavenlyStem.GUI, EarthlyBranch.CHOU), Pillar(HeavenlyStem.WU, EarthlyBranch.WU),
            Pillar(HeavenlyStem.BING, EarthlyBranch.WU), Pillar(HeavenlyStem.REN, EarthlyBranch.CHEN),
            LocalDateTime.of(1973, 6, 20, 7, 0),
        )
        val daYun = DaYunInfo(true, "合成（顺行自戊午）", LocalDateTime.of(1977, 6, 20, 0, 0), listOf(
            DaYun(Pillar(HeavenlyStem.DING, EarthlyBranch.SI), 4, 1977, emptyList()),
            DaYun(Pillar(HeavenlyStem.BING, EarthlyBranch.CHEN), 14, 1987, emptyList()),
            DaYun(Pillar(HeavenlyStem.YI, EarthlyBranch.MAO), 24, 1997, emptyList()),
            DaYun(Pillar(HeavenlyStem.JIA, EarthlyBranch.YIN), 34, 2007, emptyList()),
            DaYun(Pillar(HeavenlyStem.WU, EarthlyBranch.CHEN), 44, 2017, emptyList()),
        ))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("两刃身旺、官杀在局先用；癸合戊＝合官留杀清格，留下壬水为用",
            jb.quYongWay == JinBiaoQuYongWay.HE_LIU && jb.yongShenElement == Element.WATER)
        assertTrue("取用依据含有情豁免旺衰与留一即可",
            jb.quYongBasis.contains("合官留杀") && jb.quYongBasis.contains("有情豁免旺衰") && jb.quYongBasis.contains("留一即可"))

        // 乙卯甲寅印运制戊留壬——解病清格好运
        assertTrue("乙卯甲寅制戊留壬皆吉", listOf(2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案卅六 · 癸巳 戊午 丙午 壬辰（1953-06-24 辰时，乾）——合而化火·无情 ──

    @Test
    fun `案卅六 乾 癸巳戊午丙午壬辰 戊癸化火无情 癸丑运前一事无成多灾多难`() {
        val bazi = chart(1953, 6, 24, 7)
        assertTrue(bazi.fullBazi.startsWith("癸巳 戊午 丙午 壬辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("丁巳(1959)", "丙辰(1969)", "乙卯(1979)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("癸根太弱（仅辰一弱根）火炎当令——戊癸化火＝合而化·无情",
            jb.quYongWay == JinBiaoQuYongWay.HUA_WU_QING && jb.yongShenElement == Element.WATER)
        assertTrue("取用依据含化火无情与一事无成",
            jb.quYongBasis.contains("化火") && jb.quYongBasis.contains("无情") && jb.quYongBasis.contains("一事无成"))

        // 癸丑运之前（丁巳丙辰乙卯甲寅）皆凶；癸丑壬子帮官方转
        assertTrue("癸丑前四步皆凶", listOf(0, 1, 2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
        assertTrue("癸丑壬子帮官方转吉", listOf(4, 5).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案卅七 · 戊申 癸亥 丙午 壬辰（1968-12-02 辰时，乾）——合去混杂·有情 ──

    @Test
    fun `案卅七 乾 戊申癸亥丙午壬辰 身弱官杀混杂 戊合去癸留壬 有情豁免旺衰`() {
        val bazi = chart(1968, 12, 2, 7)
        assertTrue(bazi.fullBazi.startsWith("戊申 癸亥 丙午 壬辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("甲子(1970)", "乙丑(1980)", "丙寅(1990)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身弱官杀混杂、戊合去癸——合去混杂有情，留壬为用",
            jb.quYongWay == JinBiaoQuYongWay.HE_LIU && jb.yongShenElement == Element.WATER)
        assertTrue("取用依据含混杂两律与豁免",
            jb.quYongBasis.contains("不喜混杂") && jb.quYongBasis.contains("混杂能加力") && jb.quYongBasis.contains("不用考虑"))

        // 食干被官干合住——不能制杀（案卅七戒）
        assertTrue("非食制路径（食在合中）", jb.quYongWay != JinBiaoQuYongWay.ZHI_SHA)
    }

    // ── 案卅八 · 壬申 丁未 丁未 癸卯（1992-07-30 卯时，乾）——比肩合官·不宜合 ──

    @Test
    fun `案卅八 乾 壬申丁未丁未癸卯 身旺通两根 比肩合去壬官不宜合 幸坐申不化金水补`() {
        val bazi = chart(1992, 7, 30, 5)
        assertTrue(bazi.fullBazi.startsWith("壬申 丁未 丁未 癸卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { it.pillar.fullName } == listOf("戊申", "己酉", "庚戌"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("丁通两未根＋卯印——身旺；身旺官杀先用——财滋弱官（壬癸）",
            jb.strength == DayStrength.STRONG && jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.WATER)
        assertTrue("取用依据含不宜合与合而不化",
            jb.quYongBasis.contains("不宜合") && jb.quYongBasis.contains("合而不化"))

        // 合而不化——走一路金水运把官杀补起来
        assertTrue("庚戌辛亥壬子癸丑金水四步皆吉", listOf(2, 3, 4, 5).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案卅九 · 戊午 癸亥 丙戌 壬辰（1978-11-20 辰时，乾）——合去混杂·有情有格局 ──

    @Test
    fun `案卅九 乾 戊午癸亥丙戌壬辰 身弱混杂戊去一官 化不化不论有情有格局 帮身运当官`() {
        val bazi = chart(1978, 11, 20, 7)
        assertTrue(bazi.fullBazi.startsWith("戊午 癸亥 丙戌 壬辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("甲子(1984)", "乙丑(1994)", "丙寅(2004)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身弱官杀混杂、戊去一癸——合去混杂有情",
            jb.quYongWay == JinBiaoQuYongWay.HE_LIU && jb.yongShenElement == Element.WATER)
        assertTrue("化不化不论——有情就是有格局，不在命局旺弱",
            jb.quYongBasis.contains("化不化不论") && jb.quYongBasis.contains("不在于命局旺弱"))

        // 虽仍身弱，八字有格局——走帮身运（印比）也当官
        assertTrue("甲子乙丑印运当官吉", listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("丙寅比运帮身当官吉", jb.yuns[2].verdict == JinBiaoVerdict.JI)
    }

    // ── 案四十 · 甲辰 己巳 戊辰 乙卯（1964-05-19 卯时，乾）——去杀留官·取清 ──

    @Test
    fun `案四十 乾 甲辰己巳戊辰乙卯 官杀通三根混杂重 己合去甲取清 依然当官`() {
        val bazi = chart(1964, 5, 19, 5)
        assertTrue(bazi.fullBazi.startsWith("甲辰 己巳 戊辰 乙卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚午(1970)", "辛未(1980)", "壬申(1990)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("官杀通三根（卯辰辰）两透混杂、己劫合去甲杀——去杀留官取清",
            jb.quYongWay == JinBiaoQuYongWay.HE_LIU && jb.yongShenElement == Element.WOOD)
        assertTrue("取用依据含取清与依然当官", jb.quYongBasis.contains("取清") && jb.quYongBasis.contains("依然当官"))
    }

    // ── 案四十一 · 丙辰 辛卯 庚申 丁丑（1976-03-09 丑时，乾）——合去病神·有情 ──

    @Test
    fun `案四十一 乾 丙辰辛卯庚申丁丑 丙辛合去劫解放卯财有情 用丁官喜卯 南方火运双功当官`() {
        val bazi = chart(1976, 3, 9, 1)
        assertTrue(bazi.fullBazi.startsWith("丙辰 辛卯 庚申 丁丑"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("壬辰(1985)", "癸巳(1995)", "甲午(2005)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("土金两旺身旺、官杀优先——财滋弱官（用丁留丙去）",
            jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.FIRE)
        assertTrue("取用依据含怕劫护财、合去病神有情、火克金卫护",
            jb.quYongBasis.contains("怕劫克财") && jb.quYongBasis.contains("合去病神") && jb.quYongBasis.contains("卫护"))

        // 南方火运双功：助官＋克金卫卯——当官（甲午乙未火财连吉；癸巳干头伤官不论）
        assertTrue("甲午乙未南方火财皆吉", listOf(2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案四十二 · 丙辰 辛卯 乙酉 庚辰（1976-04-03 辰时，坤）——旺中变弱·合杀留官 ──

    @Test
    fun `案四十二 坤 丙辰辛卯乙酉庚辰 辰酉化金旺中变弱 丙辛合杀留官有情 地级市领导夫团长`() {
        val bazi = chart(1976, 4, 3, 7)
        assertTrue(bazi.fullBazi.startsWith("丙辰 辛卯 乙酉 庚辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚寅(1985)", "己丑(1995)", "戊子(2005)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("两辰合酉化金、金旺克木冲木（卯酉冲）——旺中变弱", jb.strength == DayStrength.WEAK)
        assertTrue("丙辛合杀留官——合去混杂有情有格局",
            jb.quYongWay == JinBiaoQuYongWay.HE_LIU && jb.yongShenElement == Element.METAL)
        assertTrue("取用依据含化不化不论", jb.quYongBasis.contains("化不化不论"))
        assertTrue("女命官星双得断（命主地级市领导、夫团长）", jb.duanYu.contains("官星双得"))
    }

    // ── 案四十三 · 丙寅 辛丑 乙亥 庚辰（1987-01-26 辰时，坤）——辰水辩证·合杀有情 ──

    @Test
    fun `案四十三 坤 丙寅辛丑乙亥庚辰 丑辰两土贴亥辰克水印伤 丙合七杀寅亥化木 合掉一个有情`() {
        val bazi = chart(1987, 1, 26, 7)
        assertTrue(bazi.fullBazi.startsWith("丙寅 辛丑 乙亥 庚辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚子(1993)", "己亥(2003)", "戊戌(2013)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("丑月财当令身弱、官杀混杂——丙合辛杀留庚官，合掉一个有情",
            jb.quYongWay == JinBiaoQuYongWay.HE_LIU && jb.yongShenElement == Element.METAL)
        assertTrue("取用依据含辰水辩证（火土多辰克水）与寅亥化木帮身",
            jb.quYongBasis.contains("辰水辩证") && jb.quYongBasis.contains("必克水") && jb.quYongBasis.contains("寅亥化木"))
    }

    // ── 案四十四 · 壬辰 壬子 丙寅 癸巳（合成盘，乾）——官杀混杂格·杀旺用印 ──

    @Test
    fun `案四十四 乾 壬辰壬子丙寅癸巳 三壬一癸杀旺混杂加力 坐下寅印一仁可化 帮身运当官`() {
        val bazi = BaziResult(
            Pillar(HeavenlyStem.REN, EarthlyBranch.CHEN), Pillar(HeavenlyStem.REN, EarthlyBranch.ZI),
            Pillar(HeavenlyStem.BING, EarthlyBranch.YIN), Pillar(HeavenlyStem.GUI, EarthlyBranch.SI),
            LocalDateTime.of(1952, 12, 20, 9, 0),
        )
        val daYun = DaYunInfo(true, "合成（顺行自壬子）", LocalDateTime.of(1956, 12, 20, 0, 0), listOf(
            DaYun(Pillar(HeavenlyStem.GUI, EarthlyBranch.CHOU), 4, 1956, emptyList()),  // 癸丑
            DaYun(Pillar(HeavenlyStem.JIA, EarthlyBranch.YIN), 14, 1966, emptyList()),  // 甲寅印
            DaYun(Pillar(HeavenlyStem.YI, EarthlyBranch.MAO), 24, 1976, emptyList()),   // 乙卯印
        ))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("杀旺混杂（更得用印）——杀重用印格，用神取印（寅木）",
            jb.strength == DayStrength.WEAK && jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.WOOD)
        assertTrue("众杀混行一仁可化＋坐下有情入据",
            jb.quYongBasis.contains("众杀混行，一仁可化") && jb.quYongBasis.contains("情分"))

        // 走一路帮身（印比）——就要当官
        assertTrue("甲寅乙卯印运帮身皆吉", listOf(1, 2).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案四十五 · 甲子 乙亥 己巳 丁卯（1984-12-01 卯时，乾）——亥巳冲毁印·卯半救·寅运绝处逢生 ──

    @Test
    fun `案四十五 乾 甲子乙亥己巳丁卯 官杀混杂必用印 亥巳冲毁印根卯半救 寅运合去冲神绝处逢生`() {
        val bazi = chart(1984, 12, 1, 5)
        assertTrue(bazi.fullBazi.startsWith("甲子 乙亥 己巳 丁卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("丙子(1986)", "丁丑(1996)", "戊寅(2006)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("财杀两旺官杀混杂——必用坐下印化之以德（官杀混杂必要用印绶化之以德）",
            jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.FIRE)
        assertTrue("亥巳贴身冲无通关——支神只以冲为重毁用神印根",
            jb.health.damages.any { it.contains("支神只以冲为重") })
        assertTrue("卯生巳——家里还有生的把印星补起来（半救）",
            jb.health.supports.any { it.contains("半救") && it.contains("卯") })

        // 戊寅运：寅亥化木合去冲神——巳火绝处逢生，彻底有情（戊干泄火截脚，支神为重）
        assertTrue("寅运合去亥冲神——绝处逢生非凶且注明",
            jb.yuns[2].verdict != JinBiaoVerdict.XIONG && jb.yuns[2].items.any { it.action.contains("绝处逢生") })
    }

    // ── 案四十六 · 辛卯 戊戌 丙辰 壬辰（2011-10-28 辰时，乾）——制杀太过·公务员没当官 ──

    @Test
    fun `案四十六 乾 辛卯戊戌丙辰壬辰 戊通四支制杀太过 喜印克食护杀 杀太弱公务员没当官`() {
        val bazi = chart(2011, 10, 28, 7)
        assertTrue(bazi.fullBazi.startsWith("辛卯 戊戌 丙辰 壬辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运与师传表一致",
            daYun.yuns.take(3).map { it.pillar.fullName } == listOf("丁酉", "丙申", "乙未"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("戌月土旺食伤制杀、杀仅存余气（壬坐辰藏癸）——用印（卯，木克土）护杀生身",
            jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.WOOD)
        assertTrue("取用依据含制杀太过与公务员没当官",
            jb.quYongBasis.contains("制杀太过") && jb.quYongBasis.contains("护卫七杀") && jb.quYongBasis.contains("公务员"))
    }

    // ── 案四十七 · 甲寅 戊辰 壬辰 壬寅（1974-04-21 寅时，乾）——制杀太过兼过泄·印运护杀帮身 ──

    @Test
    fun `案四十七 乾 甲寅戊辰壬辰壬寅 春木旺土虚食伤得局过泄 制杀太过 印运护杀帮身`() {
        val bazi = chart(1974, 4, 21, 3)
        assertTrue(bazi.fullBazi.startsWith("甲寅 戊辰 壬辰 壬寅"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己巳(1979)", "庚午(1989)", "辛未(1999)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("官杀（土）有力食伤（木）得局——食神制杀格", jb.quYongWay == JinBiaoQuYongWay.ZHI_SHA && jb.yongShenElement == Element.WOOD)
        assertTrue("取用依据含制杀太过兼过泄与印两用（护杀帮身）",
            jb.quYongBasis.contains("制杀太过") && jb.quYongBasis.contains("护杀") && jb.quYongBasis.contains("帮身"))

        // 一定要走印运——庚午辛未壬申癸酉（金）：护杀帮身，非凶
        assertTrue("庚午辛未壬申癸酉金印运非凶", listOf(1, 2, 3, 4).all { jb.yuns[it].verdict != JinBiaoVerdict.XIONG })
    }

    // ── 案四十八 · 丙寅 壬辰 庚辰 壬午（1986-04-06 午时，乾）——身旺食制杀旺官二代 ──

    @Test
    fun `案四十八 乾 丙寅壬辰庚辰壬午 印得局身旺 食伤制杀杀旺可制 官二代`() {
        val bazi = chart(1986, 4, 6, 11)
        assertTrue(bazi.fullBazi.startsWith("丙寅 壬辰 庚辰 壬午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("癸巳(1996)", "甲午(2006)", "乙未(2016)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("印得局（两辰＋火生土）身旺——坐下印者不翻弱", jb.strength == DayStrength.STRONG)
        assertTrue("杀旺（丙寅午）＋食有力（壬壬）——食伤制杀，用神取食神（水）",
            jb.quYongWay == JinBiaoQuYongWay.ZHI_SHA && jb.yongShenElement == Element.WATER)
        assertTrue("取用依据含杀旺可制官贵与普通人之别",
            jb.quYongBasis.contains("杀旺可制") && jb.quYongBasis.contains("官贵"))

        // 金支生用神（干火盖头→干支分论非凶）；火运（杀党）非吉
        assertTrue("丙申丁酉金支生用非凶", listOf(3, 4).all { jb.yuns[it].verdict != JinBiaoVerdict.XIONG })
        assertTrue("甲午乙未火运非吉", listOf(1, 2).all { jb.yuns[it].verdict != JinBiaoVerdict.JI })
    }

    // ── 案四十九 · 壬戌 己酉 戊戌 乙卯（1982-09-12 卯时，乾）——土金伤官反喜官 ──

    @Test
    fun `案四十九 乾 壬戌己酉戊戌乙卯 两戌厚土身旺伤官生财被劫 官克比劫用神转官当官显贵`() {
        val bazi = chart(1982, 9, 12, 5)
        assertTrue(bazi.fullBazi.startsWith("壬戌 己酉 戊戌 乙卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚戌(1991)", "辛亥(2001)", "壬子(2011)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("酉月两戌厚土＋己透比劫——身旺（月干比透＋坐下比劫本气根补臂）", jb.strength == DayStrength.STRONG)
        assertTrue("伤官生财被劫、乙卯官克比劫救财——用神转官（伤官可以见官）",
            jb.quYongWay == JinBiaoQuYongWay.SHANG_JIAN_GUAN && jb.yongShenElement == Element.WOOD)
        assertTrue("取用依据含破口诀与用神中心论",
            jb.quYongBasis.contains("伤官格可以见官") && jb.quYongBasis.contains("用神转官") && jb.quYongBasis.contains("土金伤官"))

        // 壬子泄金生木（水生木帮用）吉——当官显贵；癸丑丑生酉克卯病大非吉
        assertTrue("壬子水运泄金生木皆吉", jb.yuns[2].verdict == JinBiaoVerdict.JI)
        assertTrue("癸丑丑生酉克用神卯非吉", jb.yuns[3].verdict != JinBiaoVerdict.JI)
    }

    // ── 案五十 · 戊子 辛酉 戊午 丁巳（1948-09-30 巳时，乾）——枭神夺食不可见官 ──

    @Test
    fun `案五十 乾 戊子辛酉戊午丁巳 身旺坐禄刃印贴生 枭神夺食财护为药 官生枭见官祸百端`() {
        val bazi = chart(1948, 9, 30, 9)
        assertTrue(bazi.fullBazi.startsWith("戊子 辛酉 戊午 丁巳"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { it.pillar.fullName } == listOf("壬戌", "癸亥", "甲子"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("坐午刃巳禄＋丁巳印贴生——身旺（坐下印克月令食伤补臂）", jb.strength == DayStrength.STRONG)
        assertTrue("身旺无官食伤泄秀——用神取食伤（金）", jb.quYongWay == JinBiaoQuYongWay.SHI_SHENG_CAI && jb.yongShenElement == Element.METAL)
        assertTrue("取用依据含枭神夺食不可见官", jb.quYongBasis.contains("枭神夺食") && jb.quYongBasis.contains("不可见官"))

        // 亥子丑坎卦（水财运克忌神火印）好运；丙寅丁卯官星来凶（官生枭夺食）
        assertTrue("癸亥水运好运", jb.yuns[1].verdict == JinBiaoVerdict.JI)
        assertTrue("丙寅丁卯官运凶", listOf(4, 5).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
        assertTrue("官运标注见官为祸百端", jb.yuns[4].items.any { it.action.contains("祸百端") })
    }

    // ── 案五十一 · 辛酉 丁酉 戊午 辛酉（1981-10-07 酉时，乾）——伤官配印喜见官忌见财 ──

    @Test
    fun `案五十一 乾 辛酉丁酉戊午辛酉 三酉泄体过身弱伤官配印 官生印喜见官 财坏印大忌`() {
        val bazi = chart(1981, 10, 7, 17)
        assertTrue(bazi.fullBazi.startsWith("辛酉 丁酉 戊午 辛酉"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { it.pillar.fullName } == listOf("丙申", "乙未", "甲午"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("三酉泄体过——身弱伤官配印（用神丁午火印）", jb.strength == DayStrength.WEAK && jb.quYongWay == JinBiaoQuYongWay.FU_SHEN && jb.yongShenElement == Element.FIRE)
        assertTrue("喜见官不可见财", jb.quYongBasis.contains("喜见官") && jb.quYongBasis.contains("不可见财"))
        // 甲午乙未印运吉；癸巳巳印亦吉；壬辰财坏印非纯吉（干支分论）
        assertTrue("甲午乙未印运皆吉", listOf(1, 2).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("癸巳巳印吉", jb.yuns[3].verdict == JinBiaoVerdict.JI)
        assertTrue("壬辰财坏印非吉", jb.yuns[4].verdict != JinBiaoVerdict.JI)
    }

    // ── 案五十二 · 癸亥 辛酉 戊申 己未（1983-09-17 未时，乾）——伤官用劫·祸百端正例 ──

    @Test
    fun `案五十二 乾 癸亥辛酉戊申己未 金水旺泄体过无印用劫 比劫夺财是好事 一路印比吉可以做官 乙卯填成亥卯未凶`() {
        val bazi = chart(1983, 9, 17, 14)
        assertTrue(bazi.fullBazi.startsWith("癸亥 辛酉 戊申 己未"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "阴年乾造逆行大运与师传表一致",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚申(1986)", "己未(1996)", "戊午(2006)", "丁巳(2016)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("酉月申酉辛金泄体过——身弱", jb.strength == DayStrength.WEAK)
        assertTrue("印只藏未中丁不算有印——伤官用劫，用神己未（土比劫）",
            jb.quYongWay == JinBiaoQuYongWay.SHANG_YONG_JIE && jb.yongShenElement == Element.EARTH)
        assertTrue("取用依据含用劫四要：夺财是好事、最怕见官、祸百端、配印之效",
            jb.quYongBasis.contains("比劫夺财是好事") && jb.quYongBasis.contains("最怕见官") &&
                jb.quYongBasis.contains("为祸百端") && jb.quYongBasis.contains("伤官配印之效"))

        // 庚申泄己未——没什么大事（毕竟没有被克）→中平；己未戊午丁巳丙辰一路帮比劫皆吉
        assertTrue("庚申泄用神非克——中平（没什么大事）", jb.yuns[0].verdict == JinBiaoVerdict.PING)
        assertTrue("己未戊午丁巳丙辰四步印比帮用神皆吉（用神得助可承载食伤生财做官）",
            listOf(1, 2, 3, 4).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        // 乙卯：亥未拱木待卯，运支填成亥卯未——木旺克掉用神己未，出事（伤官见官为祸百端）
        assertTrue("乙卯运填成三合木局克用神——凶", jb.yuns[5].verdict == JinBiaoVerdict.XIONG)
        assertTrue("乙卯运标注三合成局出事", jb.yuns[5].items.any { it.action.contains("三合") && it.action.contains("出事") })
        assertTrue("甲寅官杀克比劫亦非吉", jb.yuns[6].verdict != JinBiaoVerdict.JI)
    }

    // ── 案五十三 · 己丑 辛未 丙寅 己丑（1949-08-04 丑时，乾）——伤官配印·丑未冲三层·去忌神 ──

    @Test
    fun `案五十三 乾 己丑辛未丙寅己丑 丑未冲三层旺中变弱 配印用寅木 干支异途病不贴克 丁卯丙寅去辛金当官`() {
        val bazi = chart(1949, 8, 4, 2)
        assertTrue(bazi.fullBazi.startsWith("己丑 辛未 丙寅 己丑"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "阴年乾造逆行大运与师传表一致",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚午(1958)", "己巳(1968)", "戊辰(1978)", "丁卯(1988)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("两丑冲未灭木火余气＋湿土晦火——旺中变弱身弱", jb.strength == DayStrength.WEAK)
        assertTrue("伤官配印——用神坐下寅木（印）",
            jb.quYongWay == JinBiaoQuYongWay.FU_SHEN && jb.yongShenElement == Element.WOOD)
        assertTrue("取用依据含丑未冲三层、旺中变弱、帮身、忌神潜伏、去忌神",
            jb.quYongBasis.contains("丑未冲三层") && jb.quYongBasis.contains("财坏印于支内") &&
                jb.quYongBasis.contains("旺中变弱") && jb.quYongBasis.contains("泄体过必须帮身") &&
                jb.quYongBasis.contains("忌神潜伏律") && jb.quYongBasis.contains("去忌神之运最好"))
        assertTrue("辛透干无本气根＋用神坐日支本气根——干支异途病不贴克，有格局行运不违背即好命",
            jb.qingZhuo == JinBiaoQingZhuo.QING && jb.qingZhuoBasis.contains("干支异途"))

        // 庚午己巳：干忌金耗土、支午巳比劫帮身——干支分论；丁卯丙寅去辛金忌神最好当官；甲子癸亥官生印吉
        assertTrue("庚午己巳干凶支帮身——干支分论", listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.GAN_ZHI_FEN })
        assertTrue("丁卯丙寅克去透干忌神辛——最好的运",
            listOf(3, 4).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("丁丙标注去忌神", listOf(3, 4).all { i -> jb.yuns[i].items.any { it.action.contains("去忌神") } })
        assertTrue("甲子癸亥官生印皆吉", listOf(6, 7).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案五十四 · 丙申 戊戌 丁卯 乙巳（1956-10-27 巳时，乾）——身旺食伤生财用财星·寅运死亡 ──

    @Test
    fun `案五十四 乾 丙申戊戌丁卯乙巳 卯戌合火身旺食伤生财 用神申金财 通关化劫无官配置不足 寅运比劫见根死亡`() {
        val bazi = chart(1956, 10, 27, 10)
        assertTrue(bazi.fullBazi.startsWith("丙申 戊戌 丁卯 乙巳"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己亥(1960)", "庚子(1970)", "辛丑(1980)", "壬寅(1990)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("卯戌六合化火叛向——身强（坐下印归禄帮身）", jb.strength == DayStrength.STRONG)
        assertTrue("财星有力（申本气根戌生金）——用神即财星申金",
            jb.quYongWay == JinBiaoQuYongWay.SHI_CAI_YONG_CAI && jb.yongShenElement == Element.METAL)
        assertTrue("取用依据含用财、通关化劫、官护财配置论",
            jb.quYongBasis.contains("用神肯定就是财星") && jb.quYongBasis.contains("通关化劫") &&
                jb.quYongBasis.contains("有官星就一直富") && jb.quYongBasis.contains("配置不足"))
        assertTrue("通关化病而水官全无——半浊半清（配置不足起伏大）",
            jb.qingZhuo == JinBiaoQingZhuo.BAN_QING && jb.qingZhuoBasis.contains("配置不足"))

        // 亥子平常（泄用）；辛丑丑生申金发财；壬寅寅戌拱火＋丙见根——死亡级大祸
        assertTrue("己亥庚子泄用平常——干支分论", listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.GAN_ZHI_FEN })
        assertTrue("辛丑运丑生申金——发财", jb.yuns[2].verdict == JinBiaoVerdict.JI)
        assertTrue("壬寅运比劫见根拱火克用——大凶（死亡级）", jb.yuns[3].verdict == JinBiaoVerdict.XIONG)
        assertTrue("寅运标注丙见根拱火通关被焚死亡级", jb.yuns[3].items.any { it.action.contains("见根") && it.action.contains("通关之神被焚") })
        assertTrue("寅运干壬官护财注记", jb.yuns[3].items.any { it.action.contains("官护财") })
    }

    // ── 案五十五 · 壬申 辛亥 辛酉 庚寅（1992-12-11 寅时·农历月界合成盘，乾）——破格→有情救格 ──

    private fun an55(): cn.xulun.bazi.model.BaziResult = cn.xulun.bazi.model.BaziResult(
        yearPillar = Pillar(HeavenlyStem.REN, EarthlyBranch.SHEN),
        monthPillar = Pillar(HeavenlyStem.XIN, EarthlyBranch.HAI),
        dayPillar = Pillar(HeavenlyStem.XIN, EarthlyBranch.YOU),
        hourPillar = Pillar(HeavenlyStem.GENG, EarthlyBranch.YIN),
        birthDateTime = LocalDateTime.of(1992, 12, 11, 4, 0),
    )

    @Test
    fun `案五十五 乾 壬申辛亥辛酉庚寅 三金两禄身旺用财 财被围克已破格 寅亥化木绝处逢生有情 北方东方水木发大财`() {
        // 排盘口径：节气界壬申年亥月无辛酉日（1992/1932皆无）；1992-12-11农历十月十八仍在亥月——农历月界合成盘
        val bazi = an55()
        assertTrue(bazi.fullBazi == "壬申 辛亥 辛酉 庚寅")
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("壬子(2001)", "癸丑(2011)", "甲寅(2021)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("三金两禄——弱中变旺身旺", jb.strength == DayStrength.STRONG)
        assertTrue("身旺食伤喜生财——用神财星寅木",
            jb.quYongWay == JinBiaoQuYongWay.SHI_CAI_YONG_CAI && jb.yongShenElement == Element.WOOD)
        assertTrue("取用依据含破格→有情救格与救财两途",
            jb.quYongBasis.contains("已破格") && jb.quYongBasis.contains("绝处逢生") &&
                jb.quYongBasis.contains("食伤能把财彻底救起来也行"))
        assertTrue("寅亥化木补用神入 supports",
            jb.health.supports.any { it.contains("寅亥合化木") && it.contains("化局补用神") })
        assertTrue("破格→有情救格——清（有情就有格局）",
            jb.qingZhuo == JinBiaoQingZhuo.QING && jb.qingZhuoBasis.contains("有情救格"))

        // 北方坎（壬子通关之神到——通关更力反吉）→东方震（甲寅乙卯食伤生财）——一路水木发大财
        assertTrue("壬子通关之神到反吉", jb.yuns[0].verdict == JinBiaoVerdict.JI)
        assertTrue("甲寅乙卯食伤生财发财", listOf(2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案五十六 · 壬子 戊申 戊戌 辛酉（1972-09-04 酉时，乾）——三会化劫·用神无力 ──

    @Test
    fun `案五十六 乾 壬子戊申戊戌辛酉 申酉戌三会把比劫都化了 身弱用劫用神无力格局不高 金水穷困 甲寅七杀死亡`() {
        val bazi = chart(1972, 9, 4, 18)
        assertTrue(bazi.fullBazi.startsWith("壬子 戊申 戊戌 辛酉"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己酉(1973)", "庚戌(1983)", "辛亥(1993)", "壬子(2003)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("申酉戌三会金局泄体——身弱", jb.strength == DayStrength.WEAK)
        assertTrue("身弱用神肯定是比劫（土）", jb.quYongWay == JinBiaoQuYongWay.SHANG_YONG_JIE && jb.yongShenElement == Element.EARTH)
        assertTrue("三会化劫入据：把比劫都化了、用神无力、格局不高、财越旺越穷",
            jb.quYongBasis.contains("三会化劫") && jb.quYongBasis.contains("把比劫都化了") &&
                jb.quYongBasis.contains("用神无力") && jb.quYongBasis.contains("财越旺他越穷"))
        assertTrue("戌申随三会局化尽——用神无气受伤",
            jb.health.level == JinBiaoHealth.WU_QI && jb.health.rootNote.contains("随三会局化"))
        assertTrue("用神无力格局不高——浊档（穷困潦倒，唯火土小富）",
            jb.qingZhuo == JinBiaoQingZhuo.MAN_ZHUO && jb.qingZhuoBasis.contains("用神无力") && jb.qingZhuoBasis.contains("小富"))

        // 西北金水穷困潦倒；甲寅乙卯七杀克比劫用神——死亡；丙辰火土帮比劫可小富
        assertTrue("辛亥壬子西北金水——穷困潦倒（泄耗不作中平）", listOf(2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
        assertTrue("甲寅运七杀死亡", jb.yuns[5].verdict == JinBiaoVerdict.XIONG)
        assertTrue("甲寅运标注七杀死亡", jb.yuns[5].items.any { it.action.contains("死亡") })
        assertTrue("丙辰火土帮比劫——可小富", jb.yuns[7].verdict == JinBiaoVerdict.JI)
    }

    // ── 案五十七 · 庚辰 乙酉 丁丑 乙巳（1940-10-01 巳时，乾）——昆仑让位·财得局坏印清枯 ──

    @Test
    fun `案五十七 乾 庚辰乙酉丁丑乙巳 金局得局然两印贴身有禄不从 用印财得局坏印 财有多旺他就有多穷 印运温饱食伤财运负债`() {
        val bazi = chart(1940, 10, 1, 10)
        assertTrue(bazi.fullBazi.startsWith("庚辰 乙酉 丁丑 乙巳"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运与师传表一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("丙戌(1943)", "丁亥(1953)", "戊子(1963)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("金局得局而两印贴身＋有禄——肯定不是从格：不作昆仑正常分析", jb.quYongWay != JinBiaoQuYongWay.KUN_LUN)
        assertTrue("身弱首要用印——用神乙木（两印贴身）",
            jb.strength == DayStrength.WEAK && jb.quYongWay == JinBiaoQuYongWay.FU_SHEN && jb.yongShenElement == Element.WOOD)
        assertTrue("财得局坏印入据：财有多旺他就有多穷、温饱、身无分文负债",
            jb.quYongBasis.contains("财星得局坏印") && jb.quYongBasis.contains("财有多旺他就有多穷") &&
                jb.quYongBasis.contains("温饱") && jb.quYongBasis.contains("身无分文"))
        assertTrue("清枯第二型（财坏印——印运温饱食伤财运负债）",
            jb.qingZhuo == JinBiaoQingZhuo.QING_KU && jb.qingZhuoBasis.contains("财坏"))

        // 丙戌己丑食伤生财之运——身无分文负债（凶）；庚寅辛卯干财凶支印温饱（分论）
        assertTrue("丙戌己丑食伤生财运负债——凶", listOf(0, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
        assertTrue("庚寅辛卯干财坏印凶、支印温饱——干支分论", listOf(4, 5).all { jb.yuns[it].verdict == JinBiaoVerdict.GAN_ZHI_FEN })
    }

    // ── 案五十八 · 庚申 己卯 癸卯 乙卯（1980-03-31 卯时，乾）——子女章首例·木坚金缺无儿有女 ──

    @Test
    fun `案五十八 乾 庚申己卯癸卯乙卯 三卯食伤得局身太衰用神庚申印 印为儿木坚金缺生女儿 南方火运更无儿`() {
        val bazi = chart(1980, 3, 31, 6)
        assertTrue(bazi.fullBazi.startsWith("庚申 己卯 癸卯 乙卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚辰(1981)", "辛巳(1991)", "壬午(2001)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("三卯木得局食伤过泄＋己杀克——克泄交加身太衰", jb.strength == DayStrength.WEAK)
        assertTrue("印透坐禄有力可依——不作昆仑，肯定要用印星帮身（用神庚申）",
            jb.quYongWay != JinBiaoQuYongWay.KUN_LUN &&
                jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.METAL)

        // 子女章：身衰印做儿——印星就是我的儿子；木坚金缺剩一点气——没儿子，可生闺女
        val zn = jb.ziNv!!
        assertTrue("无儿有女（四情况之三）", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.WU_ER_YOU_NV)
        assertTrue("子星＝正印庚申（印星就是我的儿子）", zn.ziXing == cn.xulun.bazi.model.TenGod.ZHENG_YIN && zn.ziEl == Element.METAL)
        assertTrue("判据含印为儿、木坚金缺、生闺女",
            zn.basis.contains("印为儿") && zn.basis.contains("木坚金缺") && zn.basis.contains("可生闺女"))
        assertTrue("运注火为子星克神——南方运生不出儿子", zn.basis.contains("辛巳") && zn.basis.contains("壬午"))

        // 庚辰金旺早年出身不错；辛巳巳火克印（学历不高）；壬午午财坏印凶（二十多岁南方运更生不出儿子）
        assertTrue("庚辰金旺帮印——早年吉", jb.yuns[0].verdict == JinBiaoVerdict.JI)
        assertTrue("辛巳支火克印非吉", jb.yuns[1].verdict != JinBiaoVerdict.JI)
        assertTrue("壬午午财坏印——凶", jb.yuns[2].verdict == JinBiaoVerdict.XIONG)
    }

    // ── 案五十九 · 癸亥 乙卯 壬戌 甲辰（1983-04-04 辰时，乾）——子女章次例·凑合生子终损 ──

    @Test
    fun `案五十九 乾 癸亥乙卯壬戌甲辰 克泄交加无印用比劫癸亥 比劫子星被克泄太重 凑合生子终损 生女儿百分之百 财富取决于用神`() {
        val bazi = chart(1983, 4, 4, 8)
        assertTrue(bazi.fullBazi.startsWith("癸亥 乙卯 壬戌 甲辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "阴年乾造逆行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("甲寅(1992)", "癸丑(2002)", "壬子(2012)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("卯月木旺泄体＋坐两杀克泄交加——百分之百身弱", jb.strength == DayStrength.WEAK)
        assertTrue("印唯戌中辛孤藏不算有印——用神比劫癸亥（财富值取决于比劫之力）",
            jb.quYongWay == JinBiaoQuYongWay.SHANG_YONG_JIE && jb.yongShenElement == Element.WATER)
        assertTrue("取用依据含财富取决于用神论",
            jb.quYongBasis.contains("财富值取决于用神比劫之力") && jb.quYongBasis.contains("用神好财才是真的好"))

        // 子女章：无印比劫当儿——子星被两杀克＋卯泄＋亥卯会泄根，克泄太重：凑合生子终损＋生女儿
        val zn = jb.ziNv!!
        assertTrue("无儿有女（凑合生子终损型）", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.WU_ER_YOU_NV)
        assertTrue("子星＝劫财癸亥", zn.ziXing == cn.xulun.bazi.model.TenGod.JIE_CAI && zn.ziEl == Element.WATER)
        assertTrue("判据含凑合生子必损、墓中送出、生女儿",
            zn.basis.contains("凑合生出来儿子") && zn.basis.contains("损子") &&
                zn.basis.contains("墓中子星要送出") && zn.basis.contains("生女儿"))

        // 壬子运帮身把比劫帮起来（2012壬辰年生子窗口）；甲寅泄子星早年平常
        assertTrue("壬子运帮身——吉（凑合生子之窗）", jb.yuns[2].verdict == JinBiaoVerdict.JI)
        assertTrue("甲寅运泄子星——平（早年无子）", jb.yuns[0].verdict == JinBiaoVerdict.PING)
    }

    // ── 案六十一 · 壬寅 癸丑 戊午 丙辰（1963-01-15 辰时，坤）——子女章四例·土得局夺财生女 ──

    @Test
    fun `案六十一 坤 壬寅癸丑戊午丙辰 土得局身旺喜财坏印用神水财 地支不载没生儿子 戌运火局生闺女 金水运高学历`() {
        val bazi = chart(1963, 1, 15, 8)
        assertTrue(bazi.fullBazi.startsWith("壬寅 癸丑 戊午 丙辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "阳年坤造逆行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("壬子(1966)", "辛亥(1976)", "庚戌(1986)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("丑月土得局＋午刃丙印——身旺", jb.strength == DayStrength.STRONG)
        assertTrue("官不透而弱不用官——身旺印重喜财坏印，用神壬癸水财（寅木不旺，拿金水取用）",
            jb.quYongWay == JinBiaoQuYongWay.HUAI_YIN && jb.yongShenElement == Element.WATER)

        // 子女章：身旺财为子——土得局夺财地支不载：没生儿子；亥运可生儿；戌运火局生闺女
        val zn = jb.ziNv!!
        assertTrue("无儿有女", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.WU_ER_YOU_NV)
        assertTrue("子星＝偏财水", zn.ziXing == cn.xulun.bazi.model.TenGod.PIAN_CAI && zn.ziEl == Element.WATER)
        assertTrue("判据含地支不载、没生儿子、生女儿、火土局生女",
            zn.basis.contains("地支不载") && zn.basis.contains("没生儿子") &&
                zn.basis.contains("生女儿") && zn.basis.contains("必是闺女"))

        // 壬子辛亥金水旺——高学历（医生）；戌运火土局克用——生女之运非吉
        assertTrue("壬子辛亥金水运皆吉（高学历应期）", listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("庚戌运戌支克用非吉（火局生女之运）", jb.yuns[2].verdict != JinBiaoVerdict.JI)
    }

    // ── 案六十二 · 甲辰 乙亥 丙寅 辛卯（1964-11-13 卯时，乾）——子女章五例·身旺无依 ──

    @Test
    fun `案六十二 乾 甲辰乙亥丙寅辛卯 寅卯辰三会印局身旺无依克耗泄全废 财虚透未被克生育能力在 丑运得子运过损子判前妻`() {
        val bazi = chart(1964, 11, 13, 6)
        assertTrue(bazi.fullBazi.startsWith("甲辰 乙亥 丙寅 辛卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("丙子(1972)", "丁丑(1982)", "戊寅(1992)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("寅卯辰三会印局＋亥寅化木——身旺", jb.strength == DayStrength.STRONG)
        assertTrue("官被化尽、财不载无根、食伤根随局化——身旺无依（喜用全废一事无成）",
            jb.quYongWay == JinBiaoQuYongWay.SHEN_WANG_WU_YI && jb.yongShenElement == Element.METAL)
        assertTrue("取用依据含身旺无依、一事无成、帮不起来论",
            jb.quYongBasis.contains("身旺无依") && jb.quYongBasis.contains("一事无成") && jb.quYongBasis.contains("帮不起来"))

        // 子女章：财虚透没被比劫克——生育能力在（贫富两轨）；丑运财得根得子；运过损子（离婚判前妻即破解）
        val zn = jb.ziNv!!
        assertTrue("必有儿（生育能力在）", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("子星＝正财辛金", zn.ziXing == cn.xulun.bazi.model.TenGod.ZHENG_CAI && zn.ziEl == Element.METAL)
        assertTrue("判据含贫富两轨、走财得根运得子、离婚判对方破解",
            zn.basis.contains("贫富与子嗣两轨") && zn.basis.contains("不代表穷人就生不了儿子") &&
                zn.basis.contains("走财得根的大运是得儿子的") && zn.basis.contains("丁丑") &&
                zn.basis.contains("离婚判给对方"))
    }

    // ── 案六十三 · 丙午 辛丑 乙亥 丁亥（1967-01-11 亥时，乾）——子女章六例·调候优先 ──

    @Test
    fun `案六十三 乾 丙午辛丑乙亥丁亥 寒局用暖丙午有根 走东南生火不用分析生克 必然有儿子有孙子没有缺陷`() {
        val bazi = chart(1967, 1, 11, 22)
        assertTrue(bazi.fullBazi.startsWith("丙午 辛丑 乙亥 丁亥"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("壬寅(1975)", "癸卯(1985)", "甲辰(1995)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("丑月寒冬两亥水——寒局；暖须有气有根：丙午有根——用暖（调候）",
            jb.quYongWay == JinBiaoQuYongWay.TIAO_HOU && jb.yongShenElement == Element.FIRE)

        // 调候优先：走东南暖运就是好——必然有儿子有孙子，没有缺陷
        val zn = jb.ziNv!!
        assertTrue("调候局必有儿（无缺陷有儿有孙）", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("判据含调候优先、不用分析生克、必然有儿子有孙子",
            zn.basis.contains("调候优先") && zn.basis.contains("不用分析生克") && zn.basis.contains("必然有儿子、有孙子"))

        // 东南暖运皆吉（什么都有什么都顺）；辅证：坐印足以食伤制杀——食伤偏弱帮起即好
        assertTrue("甲辰乙巳丙午丁未东南暖运皆吉", listOf(2, 3, 4, 5).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案六十四（＝案四十二盘复看子女）· 丙辰 辛卯 乙酉 庚辰（1976-04-03 辰时，坤）──

    @Test
    fun `案六十四 坤 丙辰辛卯乙酉庚辰复看子女 金贴身冲比劫子星根 没儿子只能生女儿 富贵与子嗣两轨`() {
        val bazi = chart(1976, 4, 3, 7)
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)

        // 官杀欺衰无印——比劫子星之根被官杀贴身冲克（酉贴卯＋辰酉化金力大）——没儿子只能生女儿
        val zn = jb.ziNv!!
        assertTrue("无儿有女", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.WU_ER_YOU_NV)
        assertTrue("子星＝比肩木（身衰印做儿而无印——比劫线）", zn.ziXing == cn.xulun.bazi.model.TenGod.BI_JIAN && zn.ziEl == Element.WOOD)
        assertTrue("判据含贴身冲克、没儿子只能生女儿、没有这个能力和功能、运化忌不救子嗣",
            zn.basis.contains("贴身冲克") && zn.basis.contains("没儿子，只能生女儿") &&
                zn.basis.contains("没有这个能力和功能") && zn.basis.contains("不能说明有儿子"))

        // 己丑金旺助忌——提升不了（中平）；提升在北方运（丁亥泄金生木）
        assertTrue("己丑运生官助忌——提升不了（非吉）", jb.yuns[1].verdict != JinBiaoVerdict.JI)
        assertTrue("丁亥运北方化杀——提升之运吉", jb.yuns[3].verdict == JinBiaoVerdict.JI)
    }

    // ── 案六十五 · 丙寅 戊戌 丙午 庚寅（1986-10-29 寅时，乾）——子女章八例·季节至上 ──

    @Test
    fun `案六十五 乾 丙寅戊戌丙午庚寅 戌月秋金有气季节至上 得气帮得起用财 庚子去刃病 食伤隔劫更可以生儿子`() {
        val bazi = chart(1986, 10, 29, 4)
        assertTrue(bazi.fullBazi.startsWith("丙寅 戊戌 丙午 庚寅"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己亥(1990)", "庚子(2000)", "辛丑(2010)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("寅午戌三合火局然戌月秋金有气——身旺食伤生财用神财庚（得月令之气）",
            jb.quYongWay == JinBiaoQuYongWay.SHI_CAI_YONG_CAI && jb.yongShenElement == Element.METAL)
        assertTrue("取用依据含季节至上（夏雨不冷）、月令季节＞局势",
            jb.quYongBasis.contains("得月令之气") && jb.quYongBasis.contains("季节至上"))

        // 子女：比劫被食伤隔开＋财得月气——更可以生儿子（对勘案六二无气帮不起）
        val zn = jb.ziNv!!
        assertTrue("必有儿", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("判据含隔劫不贴克、更可以生儿子、得气帮得起无气帮不起",
            zn.basis.contains("隔着——不贴克") && zn.basis.contains("更可以生儿子") &&
                zn.basis.contains("得气帮得起，无气帮不起"))

        // 庚子运冲去午刃之病——学习好财运好（吉）；辛丑北方金水帮财吉
        assertTrue("庚子运去羊刃病——吉", jb.yuns[1].verdict == JinBiaoVerdict.JI)
        assertTrue("庚子运标注去刃病", jb.yuns[1].items.any { it.action.contains("去掉这个病") })
        assertTrue("辛丑运帮财——吉", jb.yuns[2].verdict == JinBiaoVerdict.JI)
    }

    // ── 案六十六 · 甲辰 甲戌 庚戌 庚辰（1964-10-28 辰时，乾）——子女章九例·贴克无儿 ──

    @Test
    fun `案六十六 乾 甲辰甲戌庚戌庚辰 四土双冲身旺用财 比劫贴克财纵走三十年财运也生不了儿子 包工头发财`() {
        val bazi = chart(1964, 10, 28, 8)
        assertTrue(bazi.fullBazi.startsWith("甲辰 甲戌 庚戌 庚辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("乙亥(1968)", "丙子(1978)", "丁丑(1988)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("四土得局双冲而比劫透干——不作昆仑：土金旺身旺足以用财（用神甲木财）",
            jb.quYongWay == JinBiaoQuYongWay.HUAI_YIN && jb.yongShenElement == Element.WOOD)

        // 子女：比劫贴克财（天干贴克＋地支戌冲辰砍伐）——纵走三十年财运发财也生不了儿子
        val zn = jb.ziNv!!
        assertTrue("必无儿（贴克无儿）", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER)
        assertTrue("判据含贴着克财、生不了儿子、有钱不一定有儿子",
            zn.basis.contains("贴着克财") && zn.basis.contains("生不了儿子") &&
                zn.basis.contains("有钱不一定有儿子"))

        // 寅卯辰三十年支皆财地（干支分论）——助起财星发财（包工头）；纵发财亦不救子嗣
        assertTrue("戊寅己卯庚辰寅卯辰支皆财地（发财运非凶）", listOf(3, 4, 5).all { jb.yuns[it].verdict != JinBiaoVerdict.XIONG })
    }

    // ── 案六十七 · 丁卯 庚戌 癸丑 己未（1987-10-31 未时，坤）——子女章十例·财贴克印 ──

    @Test
    fun `案六十七 坤 丁卯庚戌癸丑己未 杀重化官生印财贴克印 忌神深重贴克运去病不修复生育程序 生闺女必无子`() {
        val bazi = chart(1987, 10, 31, 14)
        assertTrue(bazi.fullBazi.startsWith("丁卯 庚戌 癸丑 己未"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "阴年坤造顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("辛亥(1990)", "壬子(2000)", "癸丑(2010)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("丑戌未三刑官杀重——化官生印用神庚金（身弱怕财坏印）",
            jb.strength == DayStrength.WEAK && jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.METAL)
        assertTrue("取用依据含财贴克印病药论、有病得药加分、财富取决于印",
            jb.quYongBasis.contains("财贴克印") && jb.quYongBasis.contains("有病得药，要加分") &&
                jb.quYongBasis.contains("财富值一定取决于印"))

        // 子女：财贴克印——忌神深重贴克：运去病也不修复生育程序——生闺女、必无子
        val zn = jb.ziNv!!
        assertTrue("无儿有女（解放生女）", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.WU_ER_YOU_NV)
        assertTrue("判据含贴着我的印来克、生不出来儿子、八字程序、生闺女、必无子",
            zn.basis.contains("贴着我的印来克") && zn.basis.contains("生不出来儿子") &&
                zn.basis.contains("八字程序") && zn.basis.contains("能生个闺女") && zn.basis.contains("必无子之命"))

        // 北方壬癸去丁病——好运学习好工作好；东方甲寅乙卯生火助病——破大财凶
        assertTrue("壬子癸丑北方去病运皆吉", listOf(1, 2).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("甲寅乙卯东方生火助病——凶", listOf(3, 4).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
    }

    // ── 案六十八 · 癸亥 丁巳 丁巳 辛丑（1983-05-29 丑时，坤）——子女章十一例·去火存金 ──

    @Test
    fun `案六十八 坤 癸亥丁巳丁巳辛丑 亥巳冲去火存金巳丑拱金旺中变弱 比劫卡杀有儿 身弱财大负债论 西方运凶`() {
        val bazi = chart(1983, 5, 29, 2)
        assertTrue(bazi.fullBazi.startsWith("癸亥 丁巳 丁巳 辛丑"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "阴年坤造顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("戊午(1986)", "己未(1996)", "庚申(2006)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("亥巳冲去火存金＋巳丑拱金——金旺财得局：旺中变弱（身弱）", jb.strength == DayStrength.WEAK)
        assertTrue("取用依据含去火存金与身弱财大负债论",
            jb.quYongBasis.contains("去火存金") && jb.quYongBasis.contains("身弱财大＝负债论"))

        // 子女：比劫卡杀（月干丁挡住年杀癸）——身弱怕克被卡＝有儿（功能在）；身旺反向卡＝无儿有侄儿
        val zn = jb.ziNv!!
        assertTrue("必有儿（比劫卡杀）", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("判据含卡住、有这个功能、反向侄儿",
            zn.basis.contains("卡住") && zn.basis.contains("有这个功能") && zn.basis.contains("侄儿"))

        // 戊午己未帮身吉；庚申辛酉西方金运——财生杀攻身在财上出事负债——凶
        assertTrue("戊午己未帮身运吉", listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("庚申辛酉西方运不行（负债）——凶", listOf(2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
    }

    // ── 案六十九 · 庚午 己卯 乙酉 乙酉（1990-03-21 酉时，坤）——子女章十二例·身体条件论 ──

    @Test
    fun `案六十九 坤 庚午己卯乙酉乙酉 两酉冲一卯日主有力量而敌人更有力 食神制杀以威有格局出身大富 身体不行无儿流产`() {
        val bazi = chart(1990, 3, 21, 18)
        assertTrue(bazi.fullBazi.startsWith("庚午 己卯 乙酉 乙酉"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "阳年坤造逆行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("戊寅(1995)", "丁丑(2005)", "丙子(2015)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("两酉冲一卯——比劫禄没有杀旺：旺中变弱", jb.strength == DayStrength.WEAK)
        assertTrue("根强拿得起刀——午一位制杀卫护身体：食神制杀以威有格局（出身大富）",
            jb.quYongWay == JinBiaoQuYongWay.ZHI_SHA && jb.yongShenElement == Element.FIRE)

        // 子女：克泄交加无一印——身体条件不行：八字不具备生儿子功能（怀孕流掉——己亥年）
        val zn = jb.ziNv!!
        assertTrue("必无儿（身体条件档）", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER)
        assertTrue("判据含身体条件、不具备功能、流产、没格局两轨",
            zn.basis.contains("身体条件") && zn.basis.contains("不具备生儿子") &&
                zn.basis.contains("流产") && zn.basis.contains("没生出来不代表八字没格局"))
    }

    // ── 案七十 · 丙寅 庚子 癸卯 甲寅（1986-12-25 寅时，坤）——子女章十三例·因果全息 ──

    @Test
    fun `案七十 坤 丙寅庚子癸卯甲寅 子月建禄然三木过泄旺中变弱 财贴克印没有生儿子功能 人一出生就决定 因果全息`() {
        val bazi = chart(1986, 12, 25, 4)
        assertTrue(bazi.fullBazi.startsWith("丙寅 庚子 癸卯 甲寅"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "阳年坤造逆行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己亥(1992)", "戊戌(2002)", "丁酉(2012)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("子月建禄然地支三木过泄食伤混杂——旺中变弱", jb.strength == DayStrength.WEAK)
        assertTrue("身衰印做儿——用神庚金印（调候神丙贴克印——调候让位生克线）",
            jb.quYongWay == JinBiaoQuYongWay.FU_SHEN && jb.yongShenElement == Element.METAL)

        // 子女：丙贴庚财贴克印——没有生儿子的功能（人一出生就决定）；因果全息（祖坟/父风/婆德）
        val zn2 = jb.ziNv!!
        assertTrue("无儿有女（贴克档）", zn2.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.WU_ER_YOU_NV)
        assertTrue("判据含人一出生就决定、因果全息、祖坟",
            zn2.basis.contains("人一出生就决定了") && zn2.basis.contains("因果全息") && zn2.basis.contains("祖坟"))
    }

    // ── 案七十一（＝案四盘复看子女）· 癸亥 癸亥 戊辰 甲寅（1983-12-06 寅时，乾）──

    @Test
    fun `案七十一 乾 癸亥癸亥戊辰甲寅复看子女 弱极从势特殊格局不走正常树 走好运就可以生儿子 辰为震位虚土自顾不暇`() {
        val bazi = chart(1983, 12, 6, 3)
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("弱极孤立无气从势随财（旧锚案四）", jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.SUI_CAI)

        // 从势局子女另裁：特殊格局——只要走好运（顺势之运）就可以生儿子；最忌帮身
        val zn = jb.ziNv!!
        assertTrue("从势局必有儿（走好运即生）", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("判据含特殊格局不走正常树、走好运生儿、辰为震位虚土、最忌帮身",
            zn.basis.contains("特殊格局") && zn.basis.contains("只要走好运") &&
                zn.basis.contains("震位虚土") && zn.basis.contains("最忌帮身"))

        // 辛酉庚申金顺势吉（事业不错）；戌运比劫帮身逆局——凶（学习不好）
        assertTrue("辛酉庚申金顺势皆吉", listOf(1, 2).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("壬戌比劫帮身逆局——凶（学习不好）", jb.yuns[0].verdict == JinBiaoVerdict.XIONG)
    }

    // ── 案七十二（＝案廿五盘复看子女）· 壬戌 乙巳 戊戌 壬戌（1982-05-15 戌时，坤）──

    @Test
    fun `案七十二 坤 壬戌乙巳戊戌壬戌复看子女 明以官杀为子暗仍以财星为子 官虚透无贴克看大运 东方运信号接收生儿子`() {
        val bazi = chart(1982, 5, 15, 19)
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("身旺财滋弱官（旧锚案廿五）", jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.WOOD)

        // 明暗子星：财被三戌劫——官护财克劫——明以官杀为子暗仍以财星为子；官虚透（乙被巳化）无贴克——看大运
        val zn2 = jb.ziNv!!
        assertTrue("明官暗财——东方运信号接收——必有儿", zn2.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("子星＝正官乙木（明）", zn2.ziXing == cn.xulun.bazi.model.TenGod.ZHENG_GUAN && zn2.ziEl == Element.WOOD)
        assertTrue("判据含明以官杀为子暗仍以财星为子、等投胎、接收信号、贴克不看运",
            zn2.basis.contains("明以官杀为子，暗仍以财星为子") && zn2.basis.contains("等投胎") &&
                zn2.basis.contains("接收得到信号") && zn2.basis.contains("若有贴克则不看大运"))
    }

    // ── 案七十三 · 辛酉 癸巳 丁酉 壬寅（1981-05-19 寅时，坤）——子女章十六例·异性轻克 ──

    @Test
    fun `案七十三 坤 辛酉癸巳丁酉壬寅 巳酉化金火根尽化旺中变弱取弱印 酉是小刀寅是树异性轻克 弱代表穷不代表生不了儿子 儿子学习随印运`() {
        val bazi = chart(1981, 5, 19, 4)
        assertTrue(bazi.fullBazi.startsWith("辛酉 癸巳 丁酉 壬寅"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "阴年坤造顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("甲午(1987)", "乙未(1997)", "丙申(2007)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("巳酉化金×2——巳火不专火根尽化＋官杀混杂加力——旺中变弱", jb.strength == DayStrength.WEAK)
        assertTrue("取这个弱印——用神寅木正印（一切由印星决定）",
            jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.WOOD)

        // 子女：酉贴寅异性轻克（小刀刻不断树）＋壬坐寅官生印——弱而不废：可以生儿子；印弱＝穷；儿子学习随印运
        val zn3 = jb.ziNv!!
        assertTrue("必有儿（异性轻克档——弱而不废）", zn3.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("判据含小刀刻不断树、弱代表穷不代表生不了、一切由印星决定、儿子学习随印运",
            zn3.basis.contains("小刀刻不断树") && zn3.basis.contains("弱代表她穷，不代表她生不了儿子") &&
                zn3.basis.contains("一切由印星决定") && zn3.basis.contains("儿子学习随印运"))

        // 申运克寅——财富值低（贫穷）；儿子学习差
        assertTrue("丙申运申克印——凶（财富值低）", jb.yuns[2].verdict != JinBiaoVerdict.JI)
    }

    // ── 案七十四 · 丙辰 甲午 丙申 丁酉（1976-06-13 酉时，乾）——子女章十七例·羊刃肆逞 ──

    @Test
    fun `案七十四 乾 丙辰甲午丙申丁酉 羊刃当令带印生飞刃透干肆逞 无官制刃功能废 投胎待不住流产克子 食伤生财享妻家福`() {
        val bazi = chart(1976, 6, 13, 18)
        assertTrue(bazi.fullBazi.startsWith("丙辰 甲午 丙申 丁酉"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("乙未(1984)", "丙申(1994)", "丁酉(2004)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("夏天火加成羊刃当令印生刃——身旺用财（申酉）", jb.strength == DayStrength.STRONG &&
            jb.quYongWay == JinBiaoQuYongWay.SHI_CAI_YONG_CAI && jb.yongShenElement == Element.METAL)

        // 子女：羊刃肆逞（带源＋飞刃）贴克财而无官制刃——功能废：必无儿（纵生流产/童子命/早年克子）
        val zn4 = jb.ziNv!!
        assertTrue("必无儿（羊刃肆逞功能废）", zn4.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER)
        assertTrue("判据含羊刃肆逞、飞刃、精卵气血、投胎、流产克子",
            zn4.basis.contains("羊刃肆逞") && zn4.basis.contains("飞刃") &&
                zn4.basis.contains("精卵") && zn4.basis.contains("投胎") &&
                zn4.basis.contains("流产") && zn4.basis.contains("克子"))
    }

    // ── 案七十五 · 庚申 乙酉 己丑 乙丑（1980-09-13 丑时，乾）——子女章十八例·虚劫不管事 ──

    @Test
    fun `案七十五 乾 庚申乙酉己丑乙丑 秋金会局王炸大王 比劫虚土不管事必须找印无印没有功能生闺女 用神弱财富低好运积蓄非发富`() {
        val bazi = chart(1980, 9, 13, 2)
        assertTrue(bazi.fullBazi.startsWith("庚申 乙酉 己丑 乙丑"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("丙戌(1989)", "丁亥(1999)", "戊子(2009)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("秋金会局＋金库＝王炸大王——日主过泄克泄交加（制杀也没用不如不制）——用劫（劫弱财富低）",
            jb.strength == DayStrength.WEAK && jb.quYongWay == JinBiaoQuYongWay.SHANG_YONG_JIE && jb.yongShenElement == Element.EARTH)

        // 子女：比劫都虚了（辰丑虚土古训）不管事——必须找印；无印＝没有功能——不能生儿子生闺女
        val zn5 = jb.ziNv!!
        assertTrue("无儿有女（虚劫不管事档）", zn5.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.WU_ER_YOU_NV)
        assertTrue("判据含虚了不管事、辰丑虚土古训、王炸大王、没有功能、穷人也可以生女儿、用神弱财富低",
            zn5.basis.contains("不管事") && zn5.basis.contains("辰丑之土非彼未戌月之实也") &&
                zn5.basis.contains("王炸大王") && zn5.basis.contains("没有这个功能") &&
                zn5.basis.contains("穷人也可以生女儿") && zn5.basis.contains("用神弱了财富值才低"))
    }

    // ── 案七十六 · 庚戌 庚辰 辛巳 辛卯（1970-05-01 卯时，坤）——子女章十九例·盖头官救 ──

    @Test
    fun `案七十六 坤 庚戌庚辰辛巳辛卯 两魁罡比劫旺 卯被辛盖头贴克然巳官未被克转官有功能生儿子 亥运去火存金破财`() {
        val bazi = chart(1970, 5, 1, 6)
        assertTrue(bazi.fullBazi.startsWith("庚戌 庚辰 辛巳 辛卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "阳年坤造逆行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己卯(1978)", "戊寅(1988)", "丁丑(1998)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("两魁罡比劫旺身旺——财坏印用神卯木（小弱而无克无捣乱）",
            jb.strength == DayStrength.STRONG && jb.quYongWay == JinBiaoQuYongWay.HUAI_YIN && jb.yongShenElement == Element.WOOD)

        // 子女：卯被辛盖头贴克——转官：巳火未被克（无水）——有官就有儿子（官年应期）
        val zn6 = jb.ziNv!!
        assertTrue("必有儿（盖头官救档）", zn6.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("判据含盖头贴克、转官、没有被克、官来的年就生了、能生儿子不代表能发财",
            zn6.basis.contains("盖头贴克") && zn6.basis.contains("转官了") &&
                zn6.basis.contains("没有被克") && zn6.basis.contains("官来的年就生了") &&
                zn6.basis.contains("能生儿子不代表能发财"))

        // 亥运亥巳冲去火存金——比劫复旺克财老破财（凶）
        assertTrue("乙亥运去火存金——老破财（凶）", jb.yuns[4].verdict == JinBiaoVerdict.XIONG)
        assertTrue("乙亥运标注去火存金破财", jb.yuns[4].items.any { it.action.contains("去火存金") && it.action.contains("老破财") })
    }

    // ── 案七十七 · 壬寅 己酉 乙卯 壬午（1962-09-14 午时，乾）——子女章二十例·隔克不算克 ──

    @Test
    fun `案七十七 乾 壬寅己酉乙卯壬午 两禄被冲旺中变弱仍本强足以食制 卯隔克不算克一印独存功能在 百分之百有儿子 印运平庸木运处长`() {
        val bazi = chart(1962, 9, 14, 12)
        assertTrue(bazi.fullBazi.startsWith("壬寅 己酉 乙卯 壬午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚戌(1970)", "辛亥(1980)", "壬子(1990)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("两禄被酉冲克被午耗泄——旺中变弱（然本强足以食制有格局）", jb.strength == DayStrength.WEAK)
        assertTrue("食神制杀格——用神火（午火护卫）", jb.quYongWay == JinBiaoQuYongWay.ZHI_SHA && jb.yongShenElement == Element.FIRE)

        // 子女：己贴年壬（财贴克一印）然时壬隔开未被贴克——隔克不算克：功能在——百分之百有儿子
        val zn7 = jb.ziNv!!
        assertTrue("必有儿（隔克不算克档）", zn7.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("判据含隔克不算克、一印独存、百分之百有儿子、对勘案六十七",
            zn7.basis.contains("隔克不算克") && zn7.basis.contains("一印独存") &&
                zn7.basis.contains("百分之百有儿子") && zn7.basis.contains("案六十七"))

        // 印运化杀亦解题——不过平庸算可以（中平非凶）；甲寅乙卯木运好运（快退休当处长）
        assertTrue("辛亥壬子癸丑印运——平庸算可以（中平）", listOf(1, 2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.PING })
        assertTrue("甲寅乙卯木运好运——当处长", listOf(4, 5).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案七十八 · 辛酉 丁酉 戊午 癸亥（1981-10-07 亥时，坤——案五十一同日异时）──

    @Test
    fun `案七十八 坤 辛酉丁酉戊午癸亥 癸隔位不贴丁隔克不算克印弱儿子衰能生 财运差用神一字定之 寅亥化木翻身三十年河东河西`() {
        val bazi = chart(1981, 10, 7, 22)
        assertTrue(bazi.fullBazi.startsWith("辛酉 丁酉 戊午 癸亥"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "阴年坤造顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("戊戌(1982)", "己亥(1992)", "庚子(2002)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("两酉伤官旺泄体＋癸财克丁印——身弱配印（用神火）",
            jb.strength == DayStrength.WEAK && jb.quYongWay == JinBiaoQuYongWay.FU_SHEN && jb.yongShenElement == Element.FIRE)

        // 子女：癸隔位不贴丁——隔克不算克：印弱＝儿子不给力生得衰——不代表生不了儿子（能生）
        val zn8 = jb.ziNv!!
        assertTrue("必有儿（隔克不算克——儿子衰但能生）", zn8.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("判据含没有贴着克、儿子不给力生得衰、不代表生不了、寅亥化木翻身",
            zn8.basis.contains("没有贴着") && zn8.basis.contains("儿子不给力") &&
                zn8.basis.contains("不代表我生不了儿子") && zn8.basis.contains("翻身"))

        // 壬寅运寅亥化木（合去坏印财根＋木生火）——翻身吉覆写
        assertTrue("壬寅运寅亥化木翻身——吉覆写（支）", jb.yuns[4].items.any { it.action.contains("寅亥化木") && it.action.contains("翻身") })
    }

    // ── 案七十九 · 癸卯 乙卯 壬子 甲辰（1963-03-10 辰时，乾）——子女章廿二例·刃库扛泄 ──

    @Test
    fun `案七十九 乾 癸卯乙卯壬子甲辰 自坐刃通身库比劫透弱中变旺 伤官泄秀没财也有儿 刃98公斤扛食伤100 丁未土克刃去世`() {
        val bazi = chart(1963, 3, 10, 8)
        assertTrue(bazi.fullBazi.startsWith("癸卯 乙卯 壬子 甲辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("甲寅(1964)", "癸丑(1974)", "壬子(1984)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("自坐刃（刃重于禄）＋通根身库＋癸透——食伤泄虽过亦弱中变旺（伤官强不代表日主衰）",
            jb.strength == DayStrength.STRONG)
        assertTrue("身旺无财无官——伤官泄秀（秀气流行）——用神食伤木", jb.quYongWay == JinBiaoQuYongWay.SHI_SHENG_CAI)

        // 子女：食伤秀气——没财也有儿子（多子）；走帮身运绝对有儿（水运把壬子补成一百公斤）
        val zn9 = jb.ziNv!!
        assertTrue("必有儿（食伤泄秀——没财也有儿子）", zn9.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("子星＝伤官木（食伤秀气为儿）", zn9.ziEl == Element.WOOD)
    }

    // ── 案八十 · 丙午 庚子 庚申 丙戌（1966-12-27 戌时，乾）——子女章廿三例·拔根罪加一等 ──

    @Test
    fun `案八十 乾 丙午庚子庚申丙戌 坐禄戌随申身旺无财官煞为儿 子午贴冲拔根罪加一等 壬癸干克官百分之百不生 寅卯救官只救财富不救生育生闺女`() {
        val bazi = chart(1966, 12, 27, 20)
        assertTrue(bazi.fullBazi.startsWith("丙午 庚子 庚申 丙戌"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("辛丑(1970)", "壬寅(1980)", "癸卯(1990)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("坐禄＋戌随申——身旺（弱中变旺）", jb.strength == DayStrength.STRONG)

        // 子女：无财官煞为儿——子午贴冲拔根（罪加一等）——没儿子生闺女；寅卯救官只救财富不救生育
        val zn10 = jb.ziNv!!
        assertTrue("无儿有女（拔根档）", zn10.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.WU_ER_YOU_NV)
        assertTrue("判据含拔根罪加一等、百分之百生不出来、只说明财富好、生闺女",
            zn10.basis.contains("拔根比虚透罪加一等") && zn10.basis.contains("百分之百生不出来") &&
                zn10.basis.contains("只说明财富好") && zn10.basis.contains("生闺女"))

        // 木火皆喜用（木化水生火）——一辈子平坦（核电站国企、有积蓄、会过日子攒钱不发大财）
        assertTrue("壬寅癸卯寅卯救官支——财富好（吉）", listOf(1, 2).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案八十一 · 庚戌 辛巳 乙未 丙子（1970-05-15 子时，乾）——子女章廿四例·一印双象 ──

    @Test
    fun `案八十一 乾 庚戌辛巳乙未丙子 财官重克耗泄身弱用印财坏印 一印双象贫而无子 未运穿子蹲牢 戌运活不成`() {
        val bazi = chart(1970, 5, 15, 0)
        assertTrue(bazi.fullBazi.startsWith("庚戌 辛巳 乙未 丙子"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("壬午(1977)", "癸未(1987)", "甲申(1997)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("财官重克耗泄——身弱用印（子水独印）财坏印——清枯", jb.strength == DayStrength.WEAK &&
            jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.qingZhuo == JinBiaoQingZhuo.QING_KU)

        // 子女：财坏印坏成——一印双象（既当财富也当儿子）——贫而无子（温饱而已发不了财生不了儿）
        val zn11 = jb.ziNv!!
        assertTrue("必无儿", zn11.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER)
        assertTrue("判据含一印双象、贫而无子、无子五象、未运穿克蹲牢",
            zn11.basis.contains("一印双象") && zn11.basis.contains("贫而无子") &&
                zn11.basis.contains("无子五象") && zn11.basis.contains("穿克"))

        // 走戌运基本活不成（夭）——大凶
        assertTrue("丙戌运走戌——基本活不成（凶）", jb.yuns[4].verdict == JinBiaoVerdict.XIONG)
    }

    // ── 案八十二 · 己未 壬申 庚午 丁亥（1979-08-31 亥时，乾）——子女章廿五例·印护官 ──

    @Test
    fun `案八十二 乾 己未壬申庚午丁亥 印贴食护官解放官百分之百有儿子富贵得子 走南方事业发财 儿子有出息`() {
        val bazi = chart(1979, 8, 31, 22)
        assertTrue(bazi.fullBazi.startsWith("己未 壬申 庚午 丁亥"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("辛未(1987)", "庚午(1997)", "己巳(2007)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("建禄当令秋金身旺——印护官格（己贴壬看住食伤——把官给解放了：身旺是用官的）",
            jb.strength == DayStrength.STRONG && jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.FIRE)
        assertTrue("取用依据含印看住食伤不使犯官、走官地事业发财、儿子有出息",
            jb.quYongBasis.contains("不让他犯官去") && jb.quYongBasis.contains("事业") &&
                jb.quYongBasis.contains("儿子也有出息"))

        // 子女：午亥暗克非冲不拔根＋壬克丁隔开＋印护官解放——百分之百有儿子（富贵得子）
        val zn12 = jb.ziNv!!
        assertTrue("必有儿", zn12.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("判据含暗克非冲不拔根、把官给解放了、百分之百有儿子、富贵得子、辟谬",
            zn12.basis.contains("暗克非冲不拔根") && zn12.basis.contains("把官给解放了") &&
                zn12.basis.contains("百分之百有儿子") && zn12.basis.contains("富贵得子") && zn12.basis.contains("辟谬"))

        // 走南方官地——事业发财（吉）
        assertTrue("丁卯丙寅南方官地——事业发财皆吉", listOf(4, 5).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
    }

    // ── 案八十三 · 己酉 壬申 乙丑 辛巳（1969-08-18 巳时，乾）——子女章廿六例·贴克三态 ──

    @Test
    fun `案八十三 乾 己酉壬申乙丑辛巳 支全金局杀旺身弱用印秋水通源 财贴克印然印有劲异性克财被金局泄没了 生儿子穷人也生儿子`() {
        val bazi = chart(1969, 8, 18, 10)
        assertTrue(bazi.fullBazi.startsWith("己酉 壬申 乙丑 辛巳"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("辛未(1973)", "庚午(1983)", "己巳(1993)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("巳酉丑支全金局杀旺——身弱用印（秋水通源有通根——非从格）", jb.strength == DayStrength.WEAK &&
            jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.WATER)

        // 子女：财贴克印三态（印有劲＋异性克＋财被金局泄化——土完了）——生儿子（穷人也生儿子）
        val zn13 = jb.ziNv!!
        assertTrue("必有儿（贴克三态——生儿子态）", zn13.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("判据含贴克三态、秋水通源、土完了、穷人也生儿子、对勘系谱",
            zn13.basis.contains("贴克三态") && zn13.basis.contains("秋水通源") &&
                zn13.basis.contains("土完了") && zn13.basis.contains("穷人也生儿子") && zn13.basis.contains("对勘系谱"))
    }

    // ── 案八十四 · 己未 壬申 辛未 己亥（1979-09-01 亥时，乾）——子女章廿七例·财气通门户 ──

    @Test
    fun `案八十四 乾 己未壬申辛未己亥 秋土凉必生金身旺 枭夺食找财亥未拱木玄机暗里存 财气通门户不在乎旺衰 有子有钱卯运填拱发大财 克富老丈人`() {
        val bazi = chart(1979, 9, 1, 22)
        assertTrue(bazi.fullBazi.startsWith("己未 壬申 辛未 己亥"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("辛未(1987)", "庚午(1997)", "己巳(2007)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("秋土凉生金＋申月劫刃——身旺（非火多土烫）", jb.strength == DayStrength.STRONG)

        // 格局：身旺没露财用伤官泄秀被印夺——找财：亥未拱木暗存——财气通门户（有情不论旺衰）
        assertTrue("枭夺食找财亥未拱木——财气通门户（清——非满盘浊）",
            jb.qingZhuo == JinBiaoQingZhuo.QING && jb.qingZhuoBasis.contains("财气通门户"))
        assertTrue("取用依据含玄机暗里存、不在乎财星旺衰、选对行",
            jb.quYongBasis.contains("玄机暗里存") && jb.quYongBasis.contains("不在乎财星旺衰") &&
                jb.quYongBasis.contains("选对行"))

        // 子女：有暗财＝有子有钱；运支卯填拱——一下就有子（儿子有出息）
        val zn14 = jb.ziNv!!
        assertTrue("必有儿（拱暗财——不仅有子还有钱）", zn14.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("判据含拱局暗存、有暗财、一下就有子、取象",
            zn14.basis.contains("拱局暗存") && zn14.basis.contains("有暗财的") &&
                zn14.basis.contains("一下就有子了") && zn14.basis.contains("取象"))

        // 卯运填拱——财局兑现发大财
        assertTrue("丁卯运卯填亥未拱局——发大财＋得子应期", jb.yuns[4].items.any { it.action.contains("填木拱局") && it.action.contains("发大财") })
    }

    // ── 案八十五 · 乙丑 乙酉 甲戌 甲子（1985-10-02 子时，坤）——子女章廿八例·干多不如支重 ──

    @Test
    fun `案八十五 坤 乙丑乙酉甲戌甲子 三比劫透地支不载干多不如支重 戌大实土贴克子一克没儿子 印一字定之官再旺没用经济困难`() {
        val bazi = chart(1985, 10, 2, 0)
        assertTrue(bazi.fullBazi.startsWith("乙丑 乙酉 甲戌 甲子"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("丙戌(1987)", "丁亥(1997)", "戊子(2007)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("三比劫透而地支不载（干多不如支重）——官旺欺衰只能用印（子水独印）——清枯",
            jb.strength == DayStrength.WEAK && jb.quYongWay == JinBiaoQuYongWay.HUA_SHA &&
                jb.qingZhuo == JinBiaoQingZhuo.QING_KU)
        assertTrue("取用依据含干多不如支重、地支不载、官再旺没有用",
            jb.quYongBasis.contains("干多不如支重") && jb.quYongBasis.contains("地支不载") &&
                jb.quYongBasis.contains("官再旺没有用"))

        // 子女：戌大实土贴身克子——一克没儿子（官杀旺也化不了——经济困难还没儿子）
        val zn15 = jb.ziNv!!
        assertTrue("必无儿", zn15.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER)
        assertTrue("判据含大实土贴身克本气支、一克没儿子、完全指着印星一字定之",
            zn15.basis.contains("大实土贴身克") && zn15.basis.contains("一克没儿子") &&
                zn15.basis.contains("完全指着印星一字定之"))
    }

    // ── 案八十六 · 庚戌 丙戌 丁丑 戊申（1970-10-24 申时，乾）——子女章廿九例·比劫为子本质 ──

    @Test
    fun `案八十六 乾 庚戌丙戌丁丑戊申 通根身库也在秋伤官生财得局泄体 比劫没法帮你生 明比劫暗财没儿子 跟着比劫挣钱银行上班`() {
        val bazi = chart(1970, 10, 24, 16)
        assertTrue(bazi.fullBazi.startsWith("庚戌 丙戌 丁丑 戊申"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("丁亥(1975)", "戊子(1985)", "己丑(1995)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("通根身库（戌中丁）不作昆仑——地支食伤得局泄体——身弱用劫（财富比劫一子定之）",
            jb.strength == DayStrength.WEAK && jb.quYongWay == JinBiaoQuYongWay.SHANG_YONG_JIE &&
                jb.yongShenElement == Element.FIRE)

        // 子女：明以比劫为子暗仍以财星为子——比劫被土泄太重没帮到身旺——比劫没法帮你生——没儿子
        val zn16 = jb.ziNv!!
        assertTrue("必无儿", zn16.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER)
        assertTrue("判据含明以比劫为子暗仍以财星为子、没法帮你生、不是你的儿子、说的是事业",
            zn16.basis.contains("明以比劫为子，暗仍以财星为子") && zn16.basis.contains("没法帮你生儿子") &&
                zn16.basis.contains("比劫生的儿子不是你的儿子") && zn16.basis.contains("这说的是事业"))
    }

    // ── 案八十七 · 戊午 甲寅 甲辰 甲戌（1978-02-11 戌时，坤）——子女章三十例·食伤半通关 ──

    @Test
    fun `案八十七 坤 戊午甲寅甲辰甲戌 三甲建禄身旺用财 食伤午火化劫半通关财富全凭食伤一字定之 戌填寅午才挣钱 没官没儿子不孝婆婆戌运和解`() {
        val bazi = chart(1978, 2, 11, 20)
        assertTrue(bazi.fullBazi.startsWith("戊午 甲寅 甲辰 甲戌"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "阳年坤造逆行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("癸丑(1980)", "壬子(1990)", "辛亥(2000)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("三甲建禄身旺用财（土）——食伤午火为喜神", jb.quYongWay == JinBiaoQuYongWay.SHI_CAI_YONG_CAI && jb.yongShenElement == Element.EARTH)
        assertTrue("食伤半通关——财富全凭食伤一字定之（半浊半清非满盘浊）",
            jb.qingZhuo == JinBiaoQingZhuo.BAN_QING && jb.qingZhuoBasis.contains("食伤半通关") &&
                jb.qingZhuoBasis.contains("财富全凭食伤一字定之"))

        // 子女：比劫贴克财＋没官——一定没有儿子（有钱也不一定有儿子——功能层面废）
        val zn17 = jb.ziNv!!
        assertTrue("必无儿", zn17.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER)

        // 庚戌运戌填寅午戌火局——通关化劫兑现才挣到钱（此前子水运穷困潦倒）
        assertTrue("庚戌运戌临火食伤三合局——才挣到钱", jb.yuns[3].items.any { it.action.contains("食伤三合局") && it.action.contains("才挣到钱") })
        assertTrue("壬子水运克食伤之源——穷困潦倒（凶）", jb.yuns[1].verdict == JinBiaoVerdict.XIONG)
    }

    // ── 案六十补柱 · 乙巳 戊寅 乙未 己卯（1965-02-10 卯时，坤）——理发师八字 ──

    @Test
    fun `案六十补柱 坤 乙巳戊寅乙未己卯 比劫旺夺财无官没儿子 巳火食伤也不管事 不孝婆婆婆媳差`() {
        val bazi = chart(1965, 2, 10, 6)
        assertTrue(bazi.fullBazi.startsWith("乙巳 戊寅 乙未 己卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue("逆行运：己卯1973 庚辰 辛巳 壬午 癸未", daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己卯(1973)", "庚辰(1983)", "辛巳(1993)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("春木比劫旺身旺用财（木火土三行无官无印）", jb.quYongWay == JinBiaoQuYongWay.SHI_CAI_YONG_CAI && jb.yongShenElement == Element.EARTH)
        assertTrue("比劫旺夺财没官——没儿子（巳火食伤也不管事）", jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER)
    }

    // ── 案八十八 · 丁未 癸卯 乙亥 壬午（1967-03-12 午时，坤）——子女章卅一例·多生终得一子 ──

    @Test
    fun `案八十八 坤 丁未癸卯乙亥壬午 亥卯未合局身旺财被劫尽 然木火两旺转而生土 多生终得一子生四个才出一个 儿子也好不了`() {
        val bazi = chart(1967, 3, 12, 12)
        assertTrue(bazi.fullBazi.startsWith("丁未 癸卯 乙亥 壬午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("甲辰(1975)", "乙巳(1985)", "丙午(1995)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("亥卯未三合木局＋双印——身旺（食伤火泄秀）", jb.strength == DayStrength.STRONG && jb.quYongWay == JinBiaoQuYongWay.SHI_SHENG_CAI && jb.yongShenElement == Element.FIRE)

        // 子女：比劫得局夺财基本上生不出——然木火两旺转而生土：多生终得一子（生四个才出一个——南方运碰好流年）
        val zn18 = jb.ziNv!!
        assertTrue("必有儿（多生终得一子——使劲生）", zn18.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("判据含木火两旺转而生土、生四个才出一个、生一百个也生不出来、儿子也好不了",
            zn18.basis.contains("两旺转而生") && zn18.basis.contains("生四个才出一个") &&
                zn18.basis.contains("生一百个也生不出来") && zn18.basis.contains("儿子也好不了"))

        // 南方火运（丙午丁未）——食伤得地帮通关（好流年窗口）；甲辰乙巳帮身凶
        assertTrue("丙午丁未南方火运吉（不停地生之窗）", listOf(2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("甲辰乙巳帮身运凶", listOf(0, 1).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
    }

    // ── 案八十九 · 乙丑 庚辰 戊寅 乙卯（1985-04-09 卯时，乾）——子女章卅二例·官杀得局废比劫 ──

    @Test
    fun `案八十九 乾 乙丑庚辰戊寅乙卯 寅卯辰方局官杀得局 比劫根尽随局虚土全废 生不出儿子 食神去混杂牙医有层次白领存不住钱`() {
        val bazi = chart(1985, 4, 9, 6)
        assertTrue(bazi.fullBazi.startsWith("乙丑 庚辰 戊寅 乙卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "逆行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己卯(1986)", "戊寅(1996)", "丁丑(2006)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("寅卯辰三会官杀得局＋乙乙双透庚合其一——食神去混杂（合留）", jb.quYongWay == JinBiaoQuYongWay.HE_LIU && jb.yongShenElement == Element.WOOD)

        // 子女：官杀得局废比劫（辰随局丑虚土）——没这功能生不出来（走火运也不能）
        val zn19 = jb.ziNv!!
        assertTrue("必无儿", zn19.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER)
        assertTrue("判据含官杀得局废比劫、没这功能、白领存不住钱、邪淫破财",
            zn19.basis.contains("官杀得局废比劫") && zn19.basis.contains("没这功能") &&
                zn19.basis.contains("白领层次发不了财") && zn19.basis.contains("邪淫"))
    }

    // ── 案九十 · 庚午 戊寅 丙辰 丙申（1990-02-20 申时，坤）——子女章卅三例·飞刃贴克财支 ──

    @Test
    fun `案九十 坤 庚午戊寅丙辰丙申 寅木生羊刃身旺财为子 比劫飞刃贴克财支生女儿 食伤生财只主财富不管子事 B超说儿子也没用`() {
        val bazi = chart(1990, 2, 20, 16)
        assertTrue(bazi.fullBazi.startsWith("庚午 戊寅 丙辰 丙申"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("丁丑(1995)", "丙子(2005)", "乙亥(2015)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("寅月初春木旺火相寅生羊刃——身旺", jb.strength == DayStrength.STRONG)

        // 子女：时干比劫（丙）通根坐申贴克财——羊刃飞出来贴着捣乱——生女儿不生儿（B超也没用）
        val zn20 = jb.ziNv!!
        assertTrue("无儿有女", zn20.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.WU_ER_YOU_NV)
        assertTrue("判据含羊刃飞出来贴着捣乱、食伤生财是指财富、B超",
            zn20.basis.contains("贴着捣乱") && zn20.basis.contains("食伤生财是指财富") &&
                zn20.basis.contains("B超"))
    }

    // ── 案九十一 · 丁未 壬寅 癸亥 癸亥（1967-02-28 亥时，坤）——婚姻章开讲·情缘线 ──

    @Test
    fun `案九十一 坤 丁未壬寅癸亥癸亥 两亥帝旺身强用财 丁壬合化木财变没了 劫有力生不出儿子只能生闺女 财是情缘线克夫念头论`() {
        val bazi = chart(1967, 2, 28, 22)
        assertTrue(bazi.fullBazi.startsWith("丁未 壬寅 癸亥 癸亥"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("癸卯(1969)", "甲辰(1979)", "乙巳(1989)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("两亥帝旺＋癸透——身强有力胜任财官", jb.strength == DayStrength.STRONG)

        // 子女：财干丁被劫干壬合化木（化神得势财变没了）＋劫通根有力——生不出儿子只能生闺女
        val zn21 = jb.ziNv!!
        assertTrue("无儿有女（劫合化财——财变没了）", zn21.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.WU_ER_YOU_NV)
        assertTrue("判据含财干被劫干合化、只能生闺女、财是情缘线、念头",
            zn21.basis.contains("财干被劫干合化") && zn21.basis.contains("只能生闺女") &&
                zn21.basis.contains("财是命中情缘线") && zn21.basis.contains("念头"))
    }

    // ── 案九十二 · 壬戌 戊申 癸亥 乙卯（1982-08-08 卯时，乾）——婚姻章·官看比劫 ──

    @Test
    fun `案九十二 乾 壬戌戊申癸亥乙卯 秋水通源身旺 月令印化官必须用官 食克官病无学历财富低 官弱管不住比劫必离婚 官杀为儿不看运`() {
        val bazi = chart(1982, 8, 8, 6)
        assertTrue(bazi.fullBazi.startsWith("壬戌 戊申 癸亥 乙卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "顺行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己酉(1992)", "庚戌(2002)", "辛亥(2012)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("秋水通源金水旺身强", jb.strength == DayStrength.STRONG)
        assertTrue("月令印当令化官＋比劫通根——必须用官（非去寡非食制——官弱不任制）",
            jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.EARTH)
        assertTrue("取用依据含必须用官、没有学历、财富值也低、看着妻子的力度",
            jb.quYongBasis.contains("必须得用官") && jb.quYongBasis.contains("没有学历") &&
                jb.quYongBasis.contains("财富值也低") && jb.quYongBasis.contains("看着妻子"))

        // 子女：有官杀贴着克——不管走什么运一定有儿子（具备生儿子的功能——不看大运）
        val zn22 = jb.ziNv!!
        assertTrue("必有儿（官杀克劫护财——不看大运）", zn22.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
    }

    // ── 案九十三 · 乙亥 癸未 辛亥 丁酉（1995-07-19 酉时，乾）——婚姻章·财星三合看妻 ──

    @Test
    fun `案九十三 乾 乙亥癸未辛亥丁酉 亥未拱财乙透引化旺中变弱印星为用 拱财坏印克妻两义 印做儿走火运生儿子但他得离婚`() {
        val bazi = chart(1995, 7, 19, 18)
        assertTrue(bazi.fullBazi.startsWith("乙亥 癸未 辛亥 丁酉"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "阴年乾造逆行大运起运年与师传年标一致",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("壬午(1999)", "辛巳(2009)", "庚辰(2019)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("未月印＋酉禄本可论旺，然亥未拱财乙透引化（拱局透干则实——财得局坏印）——旺中变弱",
            jb.strength == DayStrength.WEAK)
        assertTrue("印星为用（未土印）", jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.EARTH)
        assertTrue("取用依据含拱局透干则实、最不喜欢财星得局来财坏印、克妻两义、口诀辨析",
            jb.quYongBasis.contains("拱局透干则实") && jb.quYongBasis.contains("最不喜欢财星得局来财坏印") &&
                jb.quYongBasis.contains("离婚或丧妻两义") && jb.quYongBasis.contains("不是官局三合就丧贤妻"))
        assertTrue("财星三合看妻：财坏印了或财党杀了这时才丧妻", jb.quYongBasis.contains("这时才丧妻"))

        // 子女：身衰印做儿——财没露出来贴着克（隔不贴克）功能在：生得出儿子、走火运生儿子；然拱财坏印他得离婚
        val zn23 = jb.ziNv!!
        assertTrue("必有儿（印做儿·未土当令）",
            zn23.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER && zn23.ziEl == Element.EARTH)
        assertTrue("判据含财毕竟没有露出来贴着克、走火运的时候生儿子、他得离婚、反事实",
            zn23.basis.contains("没有露出来贴着克") && zn23.basis.contains("走火运的时候生儿子") &&
                zn23.basis.contains("他得离婚") && zn23.basis.contains("不光离婚，而且也生不出来儿子"))

        // 老引擎对照（双引擎铁律）：七杀格食神制杀成格——癸为相神；金镖门以印为用、拱财坏印为病——同一颗癸两派一贵一贱
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎七杀格·食神制杀", old.geJuName.contains("七杀格") && old.xiangShenRole.contains("食神制杀"))

        // 己卯运填拱：坏印之财局兑现（不作财气通门户论）——凶
        assertTrue("己卯运卯填亥未拱局——财局兑现坏印成真（克妻之应）",
            jb.yuns[3].verdict == JinBiaoVerdict.XIONG && jb.yuns[3].items.any { it.action.contains("财坏印成真") })
    }

    // ── 案九十四 · 辛酉 辛丑 己酉 丙寅（乾，1982-01-26 寅时）——比劫当令食伤得局过泄配印·学历章开讲 ──
    // 排盘口径：师示四柱为准（用户材料日期误书 1982-01-19——该日为壬寅日；己酉日对应 1982-01-26）。

    @Test
    fun `案九十四 乾 辛酉辛丑己酉丙寅 比劫当令金多过泄配印用丙火 异性克不拔根层次高能当官发大财 学历不高脑子没问题 有儿子`() {
        val bazi = chart(1982, 1, 26, 4)
        assertTrue(bazi.fullBazi.startsWith("辛酉 辛丑 己酉 丙寅"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "阴年乾造逆行：庚子1988 己亥1998 戊戌2008 丁酉2018（材料年标1987属进位口径之差）",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚子(1988)", "己亥(1998)", "戊戌(2008)", "丁酉(2018)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("丑月土寒终究是土（虚一点而终是实——异于辰之虚），然金多得局两透——日主肯定就过泄了→身弱",
            jb.strength == DayStrength.WEAK && jb.strengthBasis.contains("过泄") && jb.strengthBasis.contains("终究是土"))
        assertTrue("伤官配印（案五十一型）——用神露出来的丙火",
            jb.quYongWay == JinBiaoQuYongWay.FU_SHEN && jb.yongShenElement == Element.FIRE && jb.yongShenGod.chinese == "正印")
        assertTrue("取用依据含丑辰之辨、命主一切由丙火决定",
            jb.quYongBasis.contains("辰才是虚土") && jb.quYongBasis.contains("命主的一切就要由火来决定"))
        assertTrue("异性之克不至于拔根＋支神只以冲为重＋层次高能当官发大财",
            jb.quYongBasis.contains("异性之克不至于把火的根拔了") && jb.quYongBasis.contains("支神只以冲为重") &&
                jb.quYongBasis.contains("能当官发大财"))
        assertTrue("酉换申（同性贴冲）根拔——反事实：走好木火运帮得起来但只能老百姓里算好的",
            jb.quYongBasis.contains("换成申") && jb.quYongBasis.contains("老百姓里面算好的"))
        assertTrue("清命（病水微藏不透、药土制之——贵命）", jb.qingZhuo == JinBiaoQingZhuo.QING)

        // 子女：身衰印做儿——命主有儿子
        val zn94 = jb.ziNv!!
        assertTrue("身衰印做儿——必有儿",
            zn94.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER && zn94.ziEl == Element.FIRE && zn94.basis.contains("印做儿"))

        // 学历：印原局没坏（脑子没问题）；求学走庚子己亥北方晦火——学历不高但学习不错好学
        val xl = jb.xueLi!!
        assertTrue("学历不高·脑子没问题好学（火最怕湿土来晦）",
            xl.yinWanHao && xl.level == cn.xulun.bazi.model.JinBiaoXueLiLevel.BU_GAO &&
                xl.basis.contains("没毛病") && xl.basis.contains("湿土来晦"))

        // 运：早年北方水地凶；丙申运申贴冲寅——用神之根被拔（支神只以冲为重）；乙未甲午木火运吉
        assertTrue("庚子己亥凶（北方晦火克印）", jb.yuns[0].verdict == JinBiaoVerdict.XIONG && jb.yuns[1].verdict == JinBiaoVerdict.XIONG)
        assertTrue("丙申运申贴冲寅——拔根注（帮得起来但成就打折）",
            jb.yuns[4].items.any { it.action.contains("根被拔") && it.action.contains("支神只以冲为重") })
        assertTrue("乙未甲午木火运吉——走好木火运把丙火帮起来",
            jb.yuns[5].verdict == JinBiaoVerdict.JI && jb.yuns[6].verdict == JinBiaoVerdict.JI)

        // 双引擎对照（双引擎铁律）：老引擎身弱同向、学业同断「学历不高」；格局取用分歧（建禄食神生财 vs 配印）
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎同判身弱", old.geJuName.contains("建禄格"))
        val wp = WenPingCalculator.analyze(bazi, daYun)
        assertTrue("老引擎学业同断学历不高（双引擎互证）", wp.level.contains("学历不高"))
    }

    // ── 案九十五 · 辛亥 辛丑 己酉 丁卯（乾，1972-01-19 卯时）——丑月金多过泄配印（源头拔）·学历章（印坏端＋源头三态） ──

    @Test
    fun `案九十五 乾 辛亥辛丑己酉丁卯 丑月金多一酉亦过泄配印用丁 卯被酉冲源头拔层次降不如案九十四 学历低脑子灵光 财全藏不透有儿子 戌丁两运发财`() {
        val bazi = chart(1972, 1, 19, 6)
        assertTrue(bazi.fullBazi.startsWith("辛亥 辛丑 己酉 丁卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "阴年乾造逆行：庚子1976 己亥1986 戊戌1996 丁酉2006（与材料年标逐年吻合）",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚子(1976)", "己亥(1986)", "戊戌(1996)", "丁酉(2006)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("丑月土本来旺（虚于未戌）然金多（一酉两透党力6）——日主肯定就过泄了→身弱",
            jb.strength == DayStrength.WEAK && jb.strengthBasis.contains("过泄") && jb.strengthBasis.contains("亦虚于未戌"))
        assertTrue("必须用丁火——伤官配印（过泄为主不走杀重用印）",
            jb.quYongWay == JinBiaoQuYongWay.FU_SHEN && jb.yongShenElement == Element.FIRE && jb.yongShenGod.chinese == "偏印")
        assertTrue("卯被酉贴冲——丑酉半合金力大把卯拔了：源头直接被拔、虚丁完全指着大运",
            jb.quYongBasis.contains("把卯拔了") || jb.quYongBasis.contains("源头直接被拔") && jb.quYongBasis.contains("完全指着大运"))
        assertTrue("层次降：火用神木喜神——喜神力量不一样层次差好多（不如案九十四能当官）；戌丁两运还是发了财的",
            jb.quYongBasis.contains("喜神的力量上不一样") && jb.quYongBasis.contains("戌丁两运还是发了财的"))

        // 子女：财全藏支不透（没贴着克丁）——丁没事儿有儿子；反事实去火存金则没儿
        val zn95 = jb.ziNv!!
        assertTrue("身衰印做儿——必有儿（卯被拔只降层次不碍子）",
            zn95.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER && zn95.ziEl == Element.FIRE &&
                zn95.basis.contains("没事儿——有儿子") && zn95.basis.contains("去火存金"))

        // 学历：印原局没坏（脑子灵光知书达理好学）＋源头被拔＋己土晦火——学历低没学历
        val xl = jb.xueLi!!
        assertTrue("学历不高·脑子没问题好学＋源头拔（虚丁完全指着大运）＋若木旺即使坏运也能考上大学",
            xl.yinWanHao && xl.level == cn.xulun.bazi.model.JinBiaoXueLiLevel.BU_GAO &&
                xl.basis.contains("己土给他晦火") && xl.basis.contains("完全指着大运") &&
                xl.basis.contains("即使走坏运，也能考上大学") && xl.basis.contains("知书达理"))

        // 运：庚子己亥凶（求学晦火）；戌丁两运发财（用神库根／用神透干——分论不作凶）；乙未填亥卯喜神变旺好运
        assertTrue("庚子己亥凶（北方晦火克印）", jb.yuns[0].verdict == JinBiaoVerdict.XIONG && jb.yuns[1].verdict == JinBiaoVerdict.XIONG)
        assertTrue("戊戌运支戌为火用神之库——发财之运（不作凶）",
            jb.yuns[2].items.any { it.action.contains("用神之库") && it.action.contains("发财之运") } &&
                jb.yuns[2].verdict == JinBiaoVerdict.GAN_ZHI_FEN)
        assertTrue("丁酉运干丁用神透干——发财之运（支酉贴冲卯——拔根注在）",
            jb.yuns[3].items.any { it.action.contains("发财之运") } &&
                jb.yuns[3].items.any { it.action.contains("支神只以冲为重") })
        assertTrue("乙未运填亥卯喜神拱局——喜神变旺还是好运（金木交战无碍——卯木不是用神）",
            jb.yuns[5].verdict == JinBiaoVerdict.JI &&
                jb.yuns[5].items.any { it.action.contains("喜神变旺") && it.action.contains("不是用神") })

        // 双引擎对照（双引擎铁律）：老引擎同判身弱、学业同断学历不高；建禄格食神生财取用分歧
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎建禄格食神生财（成中有败）", old.geJuName.contains("建禄格") && old.xiangShenRole.contains("食神生财"))
        val wp = WenPingCalculator.analyze(bazi, daYun)
        assertTrue("老引擎学业同断学历不高（双引擎互证）", wp.level.contains("学历不高"))
    }

    // ── 案九十六 · 壬辰 壬寅 甲寅 庚午（乾，2012-02-23 午时）——强众敌寡·群劫争财不破寡·去官杀之寡用食伤泄秀 ──
    // 排盘口径：四柱对应 2012-02-23 午时（独立复算甲寅日无误）；材料起运年标 2022 无法复算
    // （顺数至惊蛰约11天→3年8个月→2015上运），六岁之差不动大运干支顺序——引擎按自排年标。

    @Test
    fun `案九十六 乾 壬辰壬寅甲寅庚午 建禄身强强众敌寡群劫争财不破寡 去官杀之寡用火泄秀 丙运同性去尽 子女特殊格局另裁有儿子`() {
        val bazi = chart(2012, 2, 23, 12)
        assertTrue(bazi.fullBazi.startsWith("壬辰 壬寅 甲寅 庚午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "阳年乾造顺行：癸卯2015 甲辰2025 乙巳2035 丙午2045（材料年标2022系来源工具之误）",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("癸卯(2015)", "甲辰(2025)", "乙巳(2035)", "丙午(2045)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("建禄身强（生助占比95%）", jb.strength == DayStrength.STRONG)
        assertTrue("强众敌寡：庚寅月不得气地支无根＋群劫争财（财在而不可用不破寡）——去官杀之寡，用神火泄秀",
            jb.quYongWay == JinBiaoQuYongWay.QU_GUA && jb.yongShenElement == Element.FIRE)
        assertTrue("取用依据含辰挪月令庚进气反事实、杀反生水转来转去还是木旺、群劫争财、顺逆之机口诀",
            jb.quYongBasis.contains("进气了，那就不行了") && jb.quYongBasis.contains("转来转去最后还是木旺") &&
                jb.quYongBasis.contains("群劫争财") && jb.quYongBasis.contains("顺逆之机须理会"))
        assertTrue("不用之财尽可劫口诀入档", jb.quYongBasis.contains("不用之财尽可劫") && jb.quYongBasis.contains("可用之财不可劫"))

        // 子女：特殊格局另裁——泄秀泄得好有儿子（不用之财尽可劫随便劫）；从旺无食神不这样论
        val zn96 = jb.ziNv!!
        assertTrue("必有儿（泄＝生育能力＋走好运）",
            zn96.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER && zn96.ziEl == Element.FIRE &&
                zn96.basis.contains("泄秀泄得好就有儿子") && zn96.basis.contains("从旺没有食神") &&
                zn96.basis.contains("给憋住了"))

        // 运：癸卯凶（水激之——北方水运把食神憋住）；乙巳丙午丁未吉（帮用神火成格）；丙午丙干同性克庚去尽（丙比丁好）；西方金运凶（帮七杀越不行）
        assertTrue("癸卯凶（印水激身克用）", jb.yuns[0].verdict == JinBiaoVerdict.XIONG &&
            jb.yuns[0].items.any { it.action.contains("不可用水激之") && it.action.contains("憋住") })
        assertTrue("丙午运吉且丙干同性克庚去尽——伤官伤尽始为奇、丙运要比丁运好",
            jb.yuns[3].verdict == JinBiaoVerdict.JI &&
                jb.yuns[3].items.any { it.action.contains("把官杀去尽") && it.action.contains("丙运要比丁运好") })
        assertTrue("乙巳丁未南方火地成格好运", jb.yuns[2].verdict == JinBiaoVerdict.JI && jb.yuns[4].verdict == JinBiaoVerdict.JI)
        assertTrue("戊申己酉庚戌西方金运凶——官星得地一世无成（大运越是帮七杀的越不行）",
            listOf(5, 6, 7).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })

        // 双引擎对照（双引擎铁律）：老引擎建禄格用庚七杀配壬印（杀印相生成格）——
        // 两壬的角色分歧（金镖门忌〔激旺克用〕vs 老引擎相神）；学业老引擎高学历
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎建禄格用庚七杀配壬印", old.geJuName.contains("建禄格") && old.yongShen?.stem?.chinese == "庚")
        val wp = WenPingCalculator.analyze(bazi, daYun)
        assertTrue("老引擎学业高学历（硕博之才）——金镖门学历档不适用（用神非印）留对照", wp.level.contains("高学历"))
    }

    // ── 案九十七 · 癸酉 甲子 癸亥 辛酉（乾，1993-12-08 酉时）——一片金水昆仑之水·顺逆之机·枭夺食之辨（反例待授） ──

    @Test
    fun `案九十七 乾 癸酉甲子癸亥辛酉 一片金水才是昆仑之水 水木顺土逆止不住 层次由中年运定 子女看顺逆 木来根非金木交战`() {
        val bazi = chart(1993, 12, 8, 18)
        assertTrue(bazi.fullBazi.startsWith("癸酉 甲子 癸亥 辛酉"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "阴年乾造逆行当年上运：癸亥1994 壬戌2004 辛酉2014 庚申2024 己未2034",
            daYun.yuns.take(5).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("癸亥(1994)", "壬戌(2004)", "辛酉(2014)", "庚申(2024)", "己未(2034)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("地支酉子亥酉全是金水本气配辛金生源——一片金水＝昆仑之水（不是枭夺食泄秀线）",
            jb.quYongWay == JinBiaoQuYongWay.KUN_LUN && jb.yongShenElement == Element.WATER)
        assertTrue("昆仑判据：不要见着金生水就叫昆仑——全局一片金水才算；年月土仅日时金水不是",
            jb.quYongBasis.contains("一片金水才是昆仑之水") && jb.quYongBasis.contains("不要见着金生水就叫昆仑"))
        assertTrue("木来根了也不是金木交战——泄它非逆（没有来金好但来了也没事）；枭夺食反例（全金+水日主）待后续",
            jb.quYongBasis.contains("不是金木交战") && jb.quYongBasis.contains("枭神夺食"))
        assertTrue("土两功能只论逆不论功——止不住的；层次完全由大运决定、主要看中年",
            jb.quYongBasis.contains("止不住的") && jb.quYongBasis.contains("只论逆不论功") &&
                jb.quYongBasis.contains("完全是由大运决定") && jb.quYongBasis.contains("中年运决定"))

        // 子女：昆仑顺局看运——顺多有儿；逆则没儿子（被克了或离婚跟对方）
        val zn97 = jb.ziNv!!
        assertTrue("必有儿（前五运顺4逆2）",
            zn97.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER && zn97.ziEl == Element.WOOD &&
                zn97.basis.contains("逆着它就没有儿子") && zn97.basis.contains("离婚儿子跟对方"))

        // 运：水金一路顺吉（壬戌之戌亦随金局）；己未起土火逆凶（土生金亦不抵克水）
        assertTrue("癸亥壬戌辛酉庚申金水顺——吉", listOf(0, 1, 2, 3).all { jb.yuns[it].verdict == JinBiaoVerdict.JI })
        assertTrue("己未土止水凶——土虽生金亦不抵克水之逆（两功能只论逆）",
            jb.yuns[4].verdict == JinBiaoVerdict.XIONG &&
                jb.yuns[4].items.any { it.action.contains("只论逆不论功") && it.action.contains("止不住的") })
        assertTrue("戊午丁巳丙辰火土逆——凶", listOf(5, 6, 7).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })

        // 双引擎对照（双引擎铁律）：老引擎建禄格用甲伤官佩辛印成格高学历——
        // 金镖门以全局一片金水昆仑顺局论（木是泄不是夺）——枭夺食vs配印vs昆仑三辨
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎建禄格伤官佩印成格（分歧点：金镖门作昆仑顺局）",
            old.geJuName.contains("建禄格") && old.xiangShenRole.contains("伤官佩印"))
    }

    // ── 案九十八 · 辛酉 己亥 壬子 戊申（乾，1981-11-30 申时）——昆仑之水透克神（两土皆病）·去寡须食伤·性格断 ──

    @Test
    fun `案九十八 乾 辛酉己亥壬子戊申 昆仑顺局透土为病 泄克之辨 露一个也不行 无食伤没法去寡运来食神才可 甲乙木运支火土不管事 性格叛逆不服`() {
        val bazi = chart(1981, 11, 30, 16)
        assertTrue(bazi.fullBazi.startsWith("辛酉 己亥 壬子 戊申"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "阴年乾造逆行：戊戌1989 丁酉1999 丙申2009 乙未2019 甲午2029",
            daYun.yuns.take(5).map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("戊戌(1989)", "丁酉(1999)", "丙申(2009)", "乙未(2019)", "甲午(2029)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("地支申酉亥子一片金水——昆仑之水顺局（承案九十七判据）",
            jb.quYongWay == JinBiaoQuYongWay.KUN_LUN && jb.yongShenElement == Element.WATER)
        assertTrue("透克神＝病：上个透木是泄的、这个透土是克的——从本质上看就混不了；两土都是病去了才能好",
            jb.quYongBasis.contains("昆仑透克神＝病") && jb.quYongBasis.contains("一个是泄") &&
                jb.quYongBasis.contains("一个是克") && jb.quYongBasis.contains("才能好得了"))
        assertTrue("露一个也不行不管露几个；土虚力不大然随时是隐患（火土运帮起来力量就大）",
            jb.quYongBasis.contains("露一个也不行") && jb.quYongBasis.contains("随时都是个隐患"))
        assertTrue("去寡之辨：没有食神（都是印）没法去寡——大运来了食神才能去寡（时柱透食神甲申之属就好了）",
            jb.quYongBasis.contains("没法去寡") && jb.quYongBasis.contains("大运来了食神才能去寡"))
        assertTrue("甲子乙亥水木运去病有层次；实走甲乙木而支南方火——来了木也不管事总体过得非常差",
            jb.quYongBasis.contains("来了木也不管事") && jb.quYongBasis.contains("总体肯定是过得非常差"))
        assertTrue("性格断：叛逆经常不服、越不服越不行——做人的方式决定成就",
            jb.quYongBasis.contains("叛逆") && jb.quYongBasis.contains("越不服输越不行"))

        // 运：乙未甲午干食伤到（去病——稍好）然支火土助病——凶（坏事多总体差）
        assertTrue("乙未甲午凶（干去病支助病——来了木也不管事）",
            jb.yuns[3].verdict == JinBiaoVerdict.XIONG && jb.yuns[4].verdict == JinBiaoVerdict.XIONG &&
                jb.yuns[3].items.any { it.action.contains("大运来了食神才能去寡") } &&
                jb.yuns[4].items.any { it.action.contains("来了木也不管事") })
        assertTrue("戊戌早年土止水凶", jb.yuns[0].verdict == JinBiaoVerdict.XIONG)

        // 双引擎对照（双引擎铁律）：老引擎建禄格用己正官配辛印（印护官·成中有败）——以官为用；
        // 金镖门以官为逆神（两土皆病）——昆仑顺局内之官杀角色分歧
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎建禄格用己正官配辛印", old.geJuName.contains("建禄格") && old.yongShen?.stem?.chinese == "己")
    }

    // ── 案九十九 · 丁亥 庚戌 甲辰 壬申（乾，2007-11-06 申时）——一制一化有情格·戌月进气 ──
    // 排盘口径：材料未附日期——四柱自洽唯一解为 2007-11-06 申时（甲辰日于丁亥年戌月仅此一日）。

    @Test
    fun `案九十九 乾 丁亥庚戌甲辰壬申 一制一化有情格 丁克庚壬化申离得远就有情 戌月甲木进气 通根身库 有情就是有格局`() {
        val bazi = chart(2007, 11, 6, 16)
        assertTrue(bazi.fullBazi.startsWith("丁亥 庚戌 甲辰 壬申"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "阴年乾造逆行：己酉2017 戊申2027 丁未2037 丙午2047",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己酉(2017)", "戊申(2027)", "丁未(2037)", "丙午(2047)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身弱财杀大（土6.5金4）——然戌月木进气（绝地之方末月物极必反）根气由此赋",
            jb.strength == DayStrength.WEAK && jb.strengthBasis.contains("进气") && jb.strengthBasis.contains("物极必反"))
        assertTrue("一制一化有情格——丁克庚＋壬化申：用神壬水偏印",
            jb.quYongWay == JinBiaoQuYongWay.YI_ZHI_YI_HUA && jb.yongShenElement == Element.WATER)
        assertTrue("离得远就有情（隔位不合绊——丁壬遥隔）；贴着就不行没层次；一个在天上制一个在地下化亦可",
            jb.quYongBasis.contains("离得远就有情") && jb.quYongBasis.contains("若贴着就不行") &&
                jb.quYongBasis.contains("一个在地下化"))
        assertTrue("通根身库＋辰戌冲暗坎木根＋进气赋予根气＋财坏印戌克亥",
            jb.quYongBasis.contains("通根身库") && jb.quYongBasis.contains("把木根坎了一下") &&
                jb.quYongBasis.contains("进气赋予") && jb.quYongBasis.contains("戌克亥"))
        assertTrue("丁弱无妨在于情分；丁制一下总比单壬化旺杀好",
            jb.quYongBasis.contains("在于情分") && jb.quYongBasis.contains("总比一个水印星去化"))
        assertTrue("丁壬隔位不合绊（健全度无合绊损伤）", jb.health.damages.none { it.contains("合绊") })
        assertTrue("清·有情就是有格局（不虑旺衰）",
            jb.qingZhuo == JinBiaoQingZhuo.QING && jb.qingZhuoBasis.contains("有情就是有格局"))
        assertTrue("断语含一制一化有情", jb.duanYu.contains("一制一化有情"))

        // 双引擎对照（双引擎铁律）：老引擎伤官格用丁伤官佩壬印（成中有败）·高学历——
        // 佩印vs化杀vs一制一化的三重结构（制化两神各就其位）
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎伤官格佩印（分歧点：金镖门作一制一化有情）", old.geJuName.contains("伤官格"))
    }

    // ── 案一百 · 乙亥 庚辰 甲戌 壬申（乾，1995-04-13 申时）——进退气之辨·合化从杀反助其暴·学历取决于原局 ──

    @Test
    fun `案一百 乾 乙亥庚辰甲戌壬申 辰月金进气木退气 乙庚合化金反助其暴 辰申隔位不拱水 单壬化不了旺杀 学历财坏印好运也学不好`() {
        val bazi = chart(1995, 4, 13, 16)
        assertTrue(bazi.fullBazi.startsWith("乙亥 庚辰 甲戌 壬申"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "阴年乾造逆行：己卯1997 戊寅2007 丁丑2017 丙子2027",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己卯(1997)", "戊寅(2007)", "丁丑(2017)", "丙子(2027)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("辰月木退气（旺地之方末月——飞龙在天再上即亢龙有悔）：退气也算通根——辅助非绝对",
            jb.strengthBasis.contains("退气") && jb.strengthBasis.contains("亢龙有悔") && jb.strengthBasis.contains("辅助"))
        assertTrue("杀重用印——用神壬水偏印（单化）", jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.WATER)
        assertTrue("合化从杀反助其暴：辰月金进气（魁罡之旺）、辰土克亥水（水库仍土水少则克）、戌坎辰中乙——乙无力从庚＝合化金",
            jb.quYongBasis.contains("反助其暴") && jb.quYongBasis.contains("进气") && jb.quYongBasis.contains("辰土克亥水") &&
                jb.quYongBasis.contains("戌把辰里乙木坎了") && jb.quYongBasis.contains("从了对方＝合化"))
        assertTrue("指望一个壬水化不了这么旺的杀＋九九对勘天渊之隔（位置一变力量就变——一切看力量）",
            jb.quYongBasis.contains("化不了这么旺的杀") && jb.quYongBasis.contains("天渊之隔"))

        // 学历：财坏印型（印根辰被财支戌贴冲）——原局无学习灵感：来了好运学习也不会太好（取决于原局，区别于虚透型）
        val xl = jb.xueLi!!
        assertTrue("财坏印——学习取决于原局：好运也学不好；印和食伤不能伤",
            xl.level == cn.xulun.bazi.model.JinBiaoXueLiLevel.YIN_HUAI && !xl.yinWanHao &&
                xl.basis.contains("坏印") && xl.basis.contains("学习取决于原局") && xl.basis.contains("印和食伤不能伤"))

        // 双引擎对照（双引擎铁律）：老引擎偏财格用戊财配庚杀（官杀护财·成中有败）——以财为用；
        // 金镖门以财为病神（财坏印）——财之角色分歧
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎偏财格用戊配庚（分歧点：金镖门以财为病）", old.geJuName.contains("偏财格"))
    }

    // ── 案一百零一 · 甲戌 甲戌 戊寅 庚申（乾，1994-10-19 申时）——食神制杀·原局四方有力·好命不怕大运 ──
    // 事实：2020 庚子年（丙子运）抖音卖体育用品发财千万；现为老师，父教授亦教体育。

    @Test
    fun `案一百零一 乾 甲戌甲戌戊寅庚申 两甲叠透通根进气 杀旺贴身两戌实土足以食制 地支制杀也好 原局四方有力走什么运都没事 庚子年发财千万`() {
        val bazi = chart(1994, 10, 19, 16)
        assertTrue(bazi.fullBazi.startsWith("甲戌 甲戌 戊寅 庚申"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue(
            "阳年乾造顺行：乙亥2001 丙子2011 丁丑2021 戊寅2031",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("乙亥(2001)", "丙子(2011)", "丁丑(2021)", "戊寅(2031)"),
        )
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("食神制杀格——用神庚金食神（坐申禄）", jb.quYongWay == JinBiaoQuYongWay.ZHI_SHA && jb.yongShenElement == Element.METAL)
        assertTrue("原局四方有力注：甲坐戌月进气相当于坐一个辰、两戌实土足以食制（不属于身弱）、地支制杀也好、艮坤怕冲宜静让位于杀旺必制",
            jb.quYongBasis.contains("相当于坐一个辰") && jb.quYongBasis.contains("足以食神制杀") &&
                jb.quYongBasis.contains("地支制杀也好") && jb.quYongBasis.contains("若在艮坤，怕冲宜静"))
        assertTrue("好命不怕大运：走什么运都没事（水化金有两戌生着、木旺金也有力——天生富贵命；若没有两戌杀旺走木运就不行）",
            jb.quYongBasis.contains("走什么运都没事") && jb.quYongBasis.contains("天生的富贵命") &&
                jb.quYongBasis.contains("再走木运就不行了"))
        assertTrue("庚子年发财千万应期＋庚金经络寅申瑜伽体育取象",
            jb.quYongBasis.contains("庚子年发大财") && jb.quYongBasis.contains("抖音卖体育用品") &&
                jb.quYongBasis.contains("经络"))

        // 运：财星到＝食神生财发财（子水/壬干★吉覆写——杀已被制财来即富）
        assertTrue("丙子运子水财星——食神生财发财★", jb.yuns[1].items.any { it.action.contains("食神生财") && it.action.contains("发财千万") })

        // 双引擎对照（双引擎铁律）：老引擎建禄格用甲七杀配庚食神（食神制杀·成中有败）——双引擎同向食制线，分歧仅在成败判定
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎建禄格食神制杀（同向——金镖门清·贵命 vs 老引擎成中有败）",
            old.geJuName.contains("建禄格") && old.xiangShenRole.contains("食神制杀"))
    }

    // ── 双引擎铁律：带有事实的案例同时走老引擎 ──

    @Test
    fun `档五十一双引擎 金镖门独立断盘 老引擎锚定印化七杀硕士`() {
        val bazi = chart(1978, 9, 17, 4)
        assertTrue(bazi.fullBazi.startsWith("戊午 辛酉 壬午 壬寅"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)

        // 金镖门引擎（新口径独立断盘）
        val jb = JinBiaoCalculator.analyze(bazi, daYun)
        assertTrue("金镖门断语一律锚定用神", jb.duanYu.contains("用神"))
        assertTrue("身衰遇官煞枭印乃可化——与老引擎印化七杀同断（五理③）",
            jb.quYongWay == JinBiaoQuYongWay.HUA_SHA && jb.yongShenElement == Element.METAL)
        assertTrue("大运流年逐年评断齐备", jb.yuns.isNotEmpty() && jb.yuns.flatMap { it.years }.any { it.year == 2007 })
        assertTrue("模块注记双引擎对照要求", jb.note.contains("老引擎"))

        // 老引擎（事实锚定：印化七杀——硕士；2007 丁亥晋升见 ShiChuanAnLiTest）
        val wp = WenPingCalculator.analyze(bazi, daYun)
        assertTrue("老引擎事实锚定——印化七杀", wp.favorable.any { it.title.contains("印化七杀") })
    }

    // ── 取用一致性：卷一锚定库全量过盘 ──

    @Test
    fun `卷一锚定库 取用路径与日主强弱自洽`() {
        val cases = listOf(
            "档四十四" to chart(1974, 1, 20, 6),
            "档四十七" to chart(1987, 9, 23, 4),
            "档四十八" to chart(1990, 3, 14, 6),
            "档五十" to chart(1970, 4, 5, 4),
            "档五十一" to chart(1978, 9, 17, 4),
        )
        cases.forEach { (name, bazi) ->
            val r = JinBiaoCalculator.analyze(bazi, null)
            val category = r.daiMing.first { it.element == r.yongShenElement }.category
            if (r.ruoJi) {
                assertTrue("$name 弱极从势——用神必为财官食之一", category in setOf("财星", "官杀", "食伤"))
                assertTrue(
                    "$name 弱极取用必为从势路径",
                    r.quYongWay in setOf(
                        JinBiaoQuYongWay.SUI_GUAN, JinBiaoQuYongWay.SUI_CAI,
                        JinBiaoQuYongWay.CAI_JIE_WEI, JinBiaoQuYongWay.SUI_SHI,
                    ),
                )
            } else {
                when (r.strength) {
                    DayStrength.WEAK ->
                        assertTrue(
                            "$name 身弱取用——印比扶身或枭印化杀",
                            r.quYongWay in setOf(JinBiaoQuYongWay.FU_SHEN, JinBiaoQuYongWay.HUA_SHA, JinBiaoQuYongWay.SHANG_YONG_JIE) &&
                                category in setOf("比劫", "印绶"),
                        )
                    DayStrength.STRONG ->
                        if (r.wangJi) {
                            assertTrue("$name 旺极随旺神——用神必为比劫", r.quYongWay == JinBiaoQuYongWay.SUI_WANG && category == "比劫")
                        } else {
                            assertTrue(
                                "$name 身强取用——五理路径皆财官食",
                                r.quYongWay in setOf(
                                    JinBiaoQuYongWay.YI_SHEN, JinBiaoQuYongWay.ZHI_SHA,
                                    JinBiaoQuYongWay.PEI_CAI, JinBiaoQuYongWay.HUAI_YIN,
                                    JinBiaoQuYongWay.SHI_SHENG_CAI, JinBiaoQuYongWay.QU_GUA,
                                    JinBiaoQuYongWay.SHI_CAI_YONG_CAI, JinBiaoQuYongWay.SHEN_WANG_WU_YI,
                                ) && category in setOf("财星", "官杀", "食伤"),
                            )
                        }
                    DayStrength.BALANCED ->
                        assertTrue("$name 中和取月令", r.quYongWay == JinBiaoQuYongWay.ZHONG_HE)
                }
            }
        }
    }


    // ── 案一百零二 · 甲子 戊辰 庚申 壬午（乾，1924-04-11 午时）——枭夺食用财·三选一之筛·用神无力悖运无层次 ──
    @Test
    fun `案一百零二 乾 甲子戊辰庚申壬午 透戊坐禄身旺无疑 申子辰局不夺透印 官被盖头食被枭夺只能用财甲 用神无力悖运无层次 用神即儿肯定有儿子`() {
        val bazi = chart(1924, 4, 11, 12)
        assertTrue(bazi.fullBazi.startsWith("甲子 戊辰 庚申 壬午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：己巳1932 庚午1942 辛未1952", daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己巳(1932)", "庚午(1942)", "辛未(1952)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("透戊坐禄身旺无疑（三合局不夺透干之印）", jb.strength == DayStrength.STRONG && jb.strengthBasis.contains("属土党"))
        assertTrue("枭夺食用财——用神甲木财（三选一之筛：官被盖头局克不行、食被枭夺不能用、财轻有气可用）",
            jb.quYongWay == JinBiaoQuYongWay.SHI_CAI_YONG_CAI && jb.yongShenElement == Element.WOOD &&
                jb.quYongBasis.contains("三选一之筛") && jb.quYongBasis.contains("枭神夺食") && jb.quYongBasis.contains("绝对有气，可用的") &&
                jb.quYongBasis.contains("男怕选错行"))
        assertTrue("用神无力×悖运＝没有层次＋卯换辰反事实＋财轻通门户运不违背就有钱",
            jb.quYongBasis.contains("一辈子悖运") && jb.quYongBasis.contains("就没有层次了") && jb.quYongBasis.contains("走悖运日子也过得不错"))
        assertTrue("用神即儿肯定有儿子＋宫位因果＋德行＋出身好物被劫",
            jb.quYongBasis.contains("肯定有儿子") && jb.quYongBasis.contains("他儿子也不行") &&
                jb.quYongBasis.contains("只有德行") && jb.quYongBasis.contains("有好东西出身也不好"))
        val zn = jb.ziNv!!
        assertTrue("子女必有儿（身旺财为子）", zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎偏印格用戊配丁败格（分歧：金镖门用财）", old.geJuName.contains("偏印格"))
    }

    // ── 案一百零三 · 丙子 己亥 乙丑 壬午（乾，1996-11-24 午时）——印重为病用财坏印·暖是锦上添花 ──
    @Test
    fun `案一百零三 乾 丙子己亥乙丑壬午 亥子丑印得局用财坏印 财通两根有力就是好命 寒木向阳锦上添花局长正科半级 暖非命根子 木运不怕火护卫土实根`() {
        val bazi = chart(1996, 11, 24, 12)
        assertTrue(bazi.fullBazi.startsWith("丙子 己亥 乙丑 壬午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：庚子2001 辛丑2011 壬寅2021", daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚子(2001)", "辛丑(2011)", "壬寅(2021)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("印重为病用财坏印（水多木漂——身弱不受生）——用神己土财（丑＋午中己两根）",
            jb.quYongWay == JinBiaoQuYongWay.HUAI_YIN && jb.yongShenElement == Element.EARTH && jb.quYongBasis.contains("印重为病"))
        assertTrue("调候让位：暖是锦上添花——有火局长无火正科半级差、暖不是命根子、哪有去暖的",
            jb.quYongBasis.contains("锦上添花") && jb.quYongBasis.contains("正科") && jb.quYongBasis.contains("不是命局的命根子") && jb.quYongBasis.contains("哪有去暖的"))
        assertTrue("木运之辨：不怕木运（火护卫土＋实根经克）；丙己至少一个强根——都虚则壬寅就完了",
            jb.quYongBasis.contains("不怕木运") && jb.quYongBasis.contains("最起码得有一个有强根") && jb.quYongBasis.contains("寅亥化木"))
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正印格用壬配辛（分歧：金镖门以印为病用财）", old.geJuName.contains("正印格"))
    }

    // ── 案一百零四 · 庚午 甲申 乙丑 乙酉（坤，1990-08-28 酉时）——藤萝系甲足以食伤制杀·病神取象 ──
    // 事实：南方运成绩优异名牌研究生毕业、成绩非常好的律师；同性恋充当男性角色。
    @Test
    fun `案一百零四 坤 庚午甲申乙丑乙酉 乙木无根甲透藤萝系甲自旺顶羊刃 足以食伤制杀去病 反事实日甲月乙没层次过泄 病神取象排斥男人 晚婚刻舟求剑之诫`() {
        val bazi = chart(1990, 8, 28, 18)
        assertTrue(bazi.fullBazi.startsWith("庚午 甲申 乙丑 乙酉"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue("阳年坤造逆行：癸未1997 壬午2007 辛巳2017", daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("癸未(1997)", "壬午(2007)", "辛巳(2017)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("藤萝系甲——乙木无根甲透直接自旺顶个羊刃可春可秋（甲任何位置皆可；庚卡甲乙中间则差多了；可别藤萝系乙）",
            jb.strengthBasis.contains("藤萝系甲") && jb.strengthBasis.contains("顶个羊刃") && jb.strengthBasis.contains("可别藤萝系乙") && jb.strengthBasis.contains("全力之藤"))
        assertTrue("藤萝系甲足以用食伤制杀——庚克甲只是病把病克了就好（克泄交加之诫被藤萝豁免）；反事实日甲月乙没层次过泄——乙木特性",
            jb.quYongWay == JinBiaoQuYongWay.ZHI_SHA && jb.yongShenElement == Element.FIRE &&
                jb.quYongBasis.contains("藤萝系甲足以用食伤制金") && jb.quYongBasis.contains("把病克了就好") && jb.quYongBasis.contains("这是乙木的特性"))
        assertTrue("病神取象：病=官杀庚=男人——排斥这个杀即排斥男人；婚期变通——最忌男人晚婚、刻舟求剑之诫",
            jb.quYongBasis.contains("排斥男人") && jb.quYongBasis.contains("最起码是要晚婚的") && jb.quYongBasis.contains("刻舟求剑"))
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正官格用庚配己成格（对照：金镖门藤萝制杀）", old.geJuName.contains("正官格"))
    }

    // ── 案一百零五 · 甲寅 壬申 癸巳 癸亥（乾，1974-08-20 亥时）——坏绝档·冲为重·刑穿正解 ──
    @Test
    fun `案一百零五 乾 甲寅壬申癸巳癸亥 寅申巳亥四生两冲三刑 身旺没儿子网测有儿必出事 克妻至死或和尚命终态无妻无子 原局坏绝好运只温饱`() {
        val bazi = chart(1974, 8, 20, 22)
        assertTrue(bazi.fullBazi.startsWith("甲寅 壬申 癸巳 癸亥"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：癸酉1980 甲戌1990 乙亥2000", daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("癸酉(1980)", "甲戌(1990)", "乙亥(2000)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身旺无官食伤泄秀——用神甲木伤官坐寅禄", jb.quYongWay == JinBiaoQuYongWay.SHI_SHENG_CAI && jb.yongShenElement == Element.WOOD)
        val zn = jb.ziNv!!
        assertTrue("身旺没儿子（坏绝档）——财被劫贴冲＋食根被枭冲拔；网测有儿必出事；克妻至死或和尚命终态无妻无子；好运只温饱",
            zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER &&
                zn.basis.contains("没儿子") && zn.basis.contains("蹲监狱") && zn.basis.contains("无妻无子") &&
                zn.basis.contains("把妻子克死了") && zn.basis.contains("只能温饱") && zn.basis.contains("两个"))
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正印格用申庚败格（对照）", old.geJuName.contains("正印格"))
    }

    // ── 案一百零六 · 癸巳 癸亥 甲寅 壬申（乾，1893-11-13 申时）——合解冲绝处逢生·有情无情定发财 ──
    @Test
    fun `案一百零六 乾 癸巳癸亥甲寅壬申 申被水化不能用巳独食被亥冲本夭亡 寅亥化木绝处逢生无情转有情 反事实子午冲照样夭 发财不在财星旺衰在有情无情 正官配印不如乘马 合解冲救子有儿`() {
        val bazi = chart(1893, 11, 13, 16)
        assertTrue(bazi.fullBazi.startsWith("癸巳 癸亥 甲寅 壬申"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：壬戌1895 辛酉1905 庚申1915 己未1925", daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("壬戌(1895)", "辛酉(1905)", "庚申(1915)", "己未(1925)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身旺食伤泄秀——用神巳火", jb.quYongWay == JinBiaoQuYongWay.SHI_SHENG_CAI && jb.yongShenElement == Element.FIRE)
        assertTrue("合解冲绝处逢生有情：申无力被化、独食被冲本夭亡、寅亥化木转有情、合解冲特殊规则、反事实子午不叫有情照样夭",
            jb.quYongBasis.contains("绝处逢生") && jb.quYongBasis.contains("夭亡的命") && jb.quYongBasis.contains("转而有情") &&
                jb.quYongBasis.contains("不叫有情") && jb.quYongBasis.contains("蹲大牢"))
        assertTrue("发财不在财星旺衰在有情无情＋正官配印不如乘马＋申病不大己未运财开始发",
            jb.quYongBasis.contains("在有情还是无情两字") && jb.quYongBasis.contains("不如乘马") && jb.quYongBasis.contains("己未运财开始发"))
        val zn = jb.ziNv!!
        assertTrue("合解冲救子——必有儿（有生儿子的巧劲）",
            zn.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER && zn.basis.contains("又有儿子了") && zn.basis.contains("巧劲"))
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎偏印格用壬配庚败格（对照）", old.geJuName.contains("偏印格"))
    }

    // ── 案一百零七 · 辛卯 丁酉 戊子 戊午（乾，1831-09-14 午时）——伤官配印而印根被财拔·财神反不真 ──
    // 排盘口径：辛卯年酉月戊子日唯 1831 有（1891/1951 无）——道光十一年古命。
    @Test
    fun `案一百零七 乾 辛卯丁酉戊子戊午 伤官配印用丁 子冲拔午根财坏印 卯官被月令酉劫住 层次小康或不如小康 财神反不真 印透初运干不克学习还不错普通大学`() {
        val bazi = chart(1831, 9, 14, 12)
        assertTrue(bazi.fullBazi.startsWith("辛卯 丁酉 戊子 戊午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：丙申1833 乙未1843 甲午1853",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("丙申(1833)", "乙未(1843)", "甲午(1853)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("伤官配印——用神丁火正印（午本气根）",
            jb.quYongWay == JinBiaoQuYongWay.FU_SHEN && jb.yongShenElement == Element.FIRE)
        assertTrue("子水有金生力量大冲拔午根——财坏印；卯官本可生印然月令酉劫住；层次高不了运再好也只能小康或不如小康",
            jb.quYongBasis.contains("财坏印拔根") && jb.quYongBasis.contains("把根拔了") &&
                jb.quYongBasis.contains("劫住了") && jb.quYongBasis.contains("小康"))
        assertTrue("清浊降档：不再是清·贵命——财神反不真罪加一等（财起坏作用财不找你）",
            jb.qingZhuo == JinBiaoQingZhuo.BAN_QING && jb.qingZhuoBasis.contains("财神反不真") &&
                !jb.duanYu.contains("走什么运都不怕"))
        val xl = jb.xueLi!!
        assertTrue("学历：印透干、初运干未走克印之运——学习还不错，考个普通大学；事业层次取决于用神午火之力",
            !xl.yinWanHao && xl.level == cn.xulun.bazi.model.JinBiaoXueLiLevel.YOU &&
                xl.basis.contains("学习还不错") && xl.basis.contains("普通的大学") && xl.basis.contains("瘦死的骆驼比马大"))
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎伤官格伤官佩印成中有败（同向配印线）", old.geJuName.contains("伤官格") && old.xiangShenRole.contains("伤官佩印"))
    }

    // ── 案一百零八 · 辛未 辛丑 戊辰 壬戌（乾，1932-01-08 戌时）——土众身旺食伤吐秀·秀气流行 ──
    // 排盘口径：引擎在 1932/1992 两个丑月窗口中唯 1932-01-08 合此四柱。
    @Test
    fun `案一百零八 乾 辛未辛丑戊辰壬戌 四库全身旺得局不翻弱 用伤官金吐秀非土重金埋 壬护卫金润土养金 水运平金运发酉丑化金 秀气流行有儿子`() {
        val bazi = chart(1932, 1, 8, 20)
        assertTrue(bazi.fullBazi.startsWith("辛未 辛丑 戊辰 壬戌"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：庚子1932 己亥1942 戊戌1952 丁酉1962",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚子(1932)", "己亥(1942)", "戊戌(1952)", "丁酉(1962)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("四库全日主得局——身强（丑月过泄翻弱不适用）", jb.strength == DayStrength.STRONG)
        assertTrue("用伤官金吐秀（非比劫、非财）",
            jb.quYongWay == JinBiaoQuYongWay.SHI_SHENG_CAI && jb.yongShenElement == Element.METAL)
        assertTrue("秀气流行非土重金埋；最怕火没火是好事；壬护卫金润土养金；官杀冲去尽不要紧；水运平金运发",
            jb.quYongBasis.contains("秀气流行") && jb.quYongBasis.contains("不是土重金埋") &&
                jb.quYongBasis.contains("润") && jb.quYongBasis.contains("养") &&
                jb.quYongBasis.contains("去不去尽都不要紧") && jb.quYongBasis.contains("酉丑化") && jb.quYongBasis.contains("巅峰"))
        assertTrue("子女：秀气流行有儿子",
            jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER && jb.ziNv!!.basis.contains("发泄能力强") &&
                jb.ziNv!!.basis.contains("劫财见财必破财是有条件的"))
        assertTrue("运：水运平（庚子中平）；比劫运不喜（戊戌不作吉）；丁酉支会金局层次巅峰；火运凶（乙未甲午）",
            jb.yuns[0].verdict == JinBiaoVerdict.PING && jb.yuns[2].verdict == JinBiaoVerdict.PING &&
                jb.yuns[3].items.any { it.action.contains("层次达到巅峰") } &&
                jb.yuns[5].verdict == JinBiaoVerdict.XIONG && jb.yuns[6].verdict == JinBiaoVerdict.XIONG)
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎阳刃格用己劫配壬财（对照：金镖门用伤官金）", old.geJuName.contains("阳刃格"))
    }

    // ── 案一百零九 · 戊辰 壬戌 辛未 己丑（乾，1868-10-12 丑时）——土重金埋·印过旺用财破印而财根被冲伐尽 ──
    // 排盘口径：三个戊辰年（1868/1928/1988）的戌月中唯 1868-10-12 为辛未日——同治七年古命。
    @Test
    fun `案一百零九 乾 戊辰壬戌辛未己丑 印旺身旺土重金埋 壬水泄秀被印克回 印过旺用财破印 藏财之支被贴冲砍伐尽财都没了 直断克妻无子 辟冲开财库必发刻舟求剑`() {
        val bazi = chart(1868, 10, 12, 2)
        assertTrue(bazi.fullBazi.startsWith("戊辰 壬戌 辛未 己丑"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：癸亥1877 甲子1887 乙丑1897",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("癸亥(1877)", "甲子(1887)", "乙丑(1897)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("地支印旺肯定身旺——土重金埋", jb.strength == DayStrength.STRONG)
        assertTrue("壬水泄秀被印克回不能用——印过旺用财破印，用神木（不再取壬水）",
            jb.quYongWay == JinBiaoQuYongWay.HUAI_YIN && jb.yongShenElement == Element.WOOD)
        assertTrue("财藏辰未、两组贴冲藏金暗相坎伐——财都没了就完了；直断克妻无子；辟冲开财库必发——刻舟求剑",
            jb.quYongBasis.contains("土重金埋") && jb.quYongBasis.contains("克回去了") && jb.quYongBasis.contains("用") &&
                jb.quYongBasis.contains("财都没了，就完了") && jb.quYongBasis.contains("刻舟求剑") &&
                jb.quYongBasis.contains("财官临库喜刑冲") && jb.quYongBasis.contains("两个馒头"))
        assertTrue("清浊：清枯（用神无着）——不是半浊半清",
            jb.qingZhuo == JinBiaoQingZhuo.QING_KU && jb.qingZhuoBasis.contains("冲开财库必发"))
        assertTrue("子女：必无儿",
            jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER && jb.ziNv!!.basis.contains("克妻，无子"))
        assertTrue("运：原局坏绝——水木好运也只是多要一个馒头（中平）；己巳庚午凶",
            listOf(0, 1, 2, 3, 4).all { jb.yuns[it].verdict == JinBiaoVerdict.PING } &&
                listOf(6, 7).all { jb.yuns[it].verdict == JinBiaoVerdict.XIONG })
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正印格用戊配丁败格（旺衰与金镖门相反：身弱）", old.geJuName.contains("正印格"))
    }

    // ── 案一百一十 · 丙子 辛卯 壬子 癸卯（乾，卯时）——坐两刃身旺·卯木泄秀·闲神 ──
    // 排盘口径：此四柱在两个丙子年的卯月各有一天（1936-03-31、1996-03-16）——年份待用户/师定；两盘四柱与大运干支序相同，
    // 故锚点不断言大运起运年。
    @Test
    fun `案一百一十 乾 丙子辛卯壬子癸卯 坐两刃又露飞刃身旺 丙辛化水 取用卯木泄秀子卯刑没用 走财运好劫不碍 怕酉金冲卯 财为闲神非调候`() {
        val bazi = chart(1996, 3, 16, 6)
        assertTrue(bazi.fullBazi.startsWith("丙子 辛卯 壬子 癸卯"))
        assertTrue("同四柱亦见于 1936-03-31 卯时", chart(1936, 3, 31, 6).fullBazi.startsWith("丙子 辛卯 壬子 癸卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：壬辰 癸巳 甲午 乙未",
            daYun.yuns.take(4).map { it.pillar.fullName } == listOf("壬辰", "癸巳", "甲午", "乙未"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身旺泄秀——用神卯木", jb.strength == DayStrength.STRONG &&
            jb.quYongWay == JinBiaoQuYongWay.SHI_SHENG_CAI && jb.yongShenElement == Element.WOOD)
        assertTrue("坐两刃又露飞刃身旺；丙火虽猛逢辛乃怯；子卯刑没用；走财运好；没有食伤走财运才叫群劫争财",
            jb.quYongBasis.contains("坐两刃身旺") && jb.quYongBasis.contains("乃怯") &&
                jb.quYongBasis.contains("子卯刑有用吗？没用") && jb.quYongBasis.contains("走财运好") &&
                jb.quYongBasis.contains("群劫争财"))
        assertTrue("丙为闲神非调候（没根不算调候）；怕走酉金运冲卯",
            jb.quYongBasis.contains("闲神") && jb.quYongBasis.contains("没根不算调候") && jb.quYongBasis.contains("怕走酉运冲卯"))
        assertTrue("子女：必有儿（秀气流行）",
            jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        assertTrue("运：巳午财运吉；丁酉运酉冲卯——凶（不再因丁克辛而作去忌神最好）",
            jb.yuns[1].verdict == JinBiaoVerdict.JI && jb.yuns[2].verdict == JinBiaoVerdict.JI &&
                jb.yuns[5].verdict == JinBiaoVerdict.XIONG && jb.yuns[5].items.any { it.action.contains("闲神立功") })
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎伤官格用乙伤官配丙财成中有败（同向身强）", old.geJuName.contains("伤官格"))
    }

    // ── 案一百一十一 · 辛未 乙未 庚辰 丁亥（乾，亥时）——印旺身旺用官·财生出官·螳螂捕蝉黄雀在后 ──
    // 排盘口径：此四柱在两个辛未年的未月各有一天（1991-07-09、1931-07-24）——年份待用户/师定；两盘四柱与大运干支序相同，
    // 故锚点不断言大运起运年。
    @Test
    fun `案一百一十一 乾 辛未乙未庚辰丁亥 印旺身旺不因拱财引化翻弱 用官不用食伤丁亥自合不碍官 劫贴克财就财论无子 财生出官有儿子生得费劲 事业还好当官`() {
        val bazi = chart(1991, 7, 9, 22)
        assertTrue(bazi.fullBazi.startsWith("辛未 乙未 庚辰 丁亥"))
        assertTrue("同四柱亦见于 1931-07-24 亥时", chart(1931, 7, 24, 22).fullBazi.startsWith("辛未 乙未 庚辰 丁亥"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：甲午 癸巳 壬辰 辛卯",
            daYun.yuns.take(4).map { it.pillar.fullName } == listOf("甲午", "癸巳", "壬辰", "辛卯"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("印旺身旺——坐下辰印贴身生，不因亥未拱财引化翻弱（案九十三档让位）",
            jb.strength == DayStrength.STRONG && jb.strengthBasis.contains("印旺身旺") && jb.strengthBasis.contains("亦不翻弱"))
        assertTrue("用官（财官）——不是用印、不是用财、不用食伤",
            jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.FIRE)
        assertTrue("就财论没儿子；螳螂捕蝉黄雀在后——财生出官；用神是官不是用财；克不尽；挨着层次更高；这局不用食伤；官坐其上不碍官；当官",
            jb.quYongBasis.contains("就财论是没儿子的") && jb.quYongBasis.contains("螳螂捕蝉黄雀在后") &&
                jb.quYongBasis.contains("用神是官、不是用财") && jb.quYongBasis.contains("不是说克一下就没了") &&
                jb.quYongBasis.contains("挨着层次更高") && jb.quYongBasis.contains("这局不用食伤") &&
                jb.quYongBasis.contains("不碍官") && jb.quYongBasis.contains("当官"))
        assertTrue("丁亥自合不碍官：亥被土克着没力量、跟木一伙且润土养木",
            jb.health.supports.any { it.contains("自合") && it.contains("克着没力量") && it.contains("不碍") })
        assertTrue("子女：必有儿——子星官（财生出官），生得费劲",
            jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER &&
                jb.ziNv!!.ziXing == cn.xulun.bazi.model.TenGod.ZHENG_GUAN &&
                jb.ziNv!!.basis.contains("财生出官来了") && jb.ziNv!!.basis.contains("生儿子挺费劲"))
        assertTrue("运：辛卯运卯填拱——用官局作财旺生官（不作案八十四财气通门户论）",
            jb.yuns[3].items.any { it.action.contains("财旺生官") } &&
                jb.yuns[3].items.none { it.action.contains("财气通门户应期") })
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正官格财生官成格（与师断同向）", old.geJuName.contains("正官格") && old.xiangShenRole.contains("财生官"))
    }

    // ── 案一百一十二 · 辛未 乙未 庚辰 丁丑（乾，丑时）——用官局喜用两伤·两丑未冲拔乙根·克妻损子·上学笨（案一百一十一同盘异时对照） ──
    // 排盘口径：此四柱在两个辛未年的未月各有一天（1991-07-09、1931-07-24）——年份待用户/师定；不断言起运年。
    @Test
    fun `案一百一十二 乾 辛未乙未庚辰丁丑 同样用官丑泄丁 两丑未冲拔乙根辰中乙只值10分 丑未冲克丁 喜用两伤 克妻损子劫刃肆逞离婚 财不行找官官也不行没儿子 劫财见财上学笨笨不笨取决于官星`() {
        val bazi = chart(1991, 7, 9, 2)
        assertTrue(bazi.fullBazi.startsWith("辛未 乙未 庚辰 丁丑"))
        assertTrue("同四柱亦见于 1931-07-24 丑时", chart(1931, 7, 24, 2).fullBazi.startsWith("辛未 乙未 庚辰 丁丑"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：甲午 癸巳 壬辰 辛卯",
            daYun.yuns.take(4).map { it.pillar.fullName } == listOf("甲午", "癸巳", "壬辰", "辛卯"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身旺——同样用官",
            jb.strength == DayStrength.STRONG && jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.FIRE)
        assertTrue("丑泄丁；两丑未冲乙的根就拔了（上一个辛克乙克不尽）；丑未冲克丁；喜用两伤就完了；只值 10 分；直断克妻损子",
            jb.quYongBasis.contains("喜用两伤") && jb.quYongBasis.contains("两丑未冲，木的根就拔了") &&
                jb.quYongBasis.contains("克不尽") && jb.quYongBasis.contains("丑未冲**克火**") &&
                jb.quYongBasis.contains("只值 10 分") && jb.quYongBasis.contains("直断：克妻损子") &&
                jb.quYongBasis.contains("劫刃肆逞，离婚") && jb.quYongBasis.contains("官也不行，没儿子"))
        assertTrue("不再误作案一百一十一「财生出官」／「这局不用食伤」",
            !jb.quYongBasis.contains("财生出官来了") && !jb.quYongBasis.contains("这局不用食伤"))
        assertTrue("清浊：清枯（喜用两伤——档位为落地映射）",
            jb.qingZhuo == JinBiaoQingZhuo.QING_KU && jb.qingZhuoBasis.contains("喜用两伤"))
        assertTrue("子女：必无儿——身旺财为子，财不行找官，官也不行；劫刃肆逞离婚",
            jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER &&
                jb.ziNv!!.basis.contains("财不行找官，官也不行") && jb.ziNv!!.basis.contains("只值 10 分") &&
                jb.ziNv!!.basis.contains("劫刃肆逞"))
        assertTrue("学历：上学笨——劫财见财的人念书一定笨，笨不笨取决于官星（官代表主见、思路）",
            jb.xueLi!!.level == cn.xulun.bazi.model.JinBiaoXueLiLevel.SHANG_XUE_BEN &&
                jb.xueLi!!.basis.contains("念书的时候一定笨") && jb.xueLi!!.basis.contains("官代表主见、思路"))
        assertTrue("断语直断克妻损子、上学不行", jb.duanYu.contains("克妻损子") && jb.duanYu.contains("上学笨"))
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正官格成中有败（官星〔月令〕被冲）——取用同向",
            old.geJuName.contains("正官格") && old.chengBai.chinese.contains("成中有败"))
    }

    // ── 案一百一十三 · 庚戌 乙酉 甲寅 庚午（乾，午时）——食伤泄过为病·要印补身·暗冲暗会尤为喜 ──
    // 排盘口径：此四柱见 1970-10-01 午时（另 2030-09-16 同柱——尚未出生）。
    @Test
    fun `案一百一十三 乾 庚戌乙酉甲寅庚午 金旺当令寅午戌火局泄过身弱 身强方可制之以威 反以泄日主为病要印水补身 量与辨证 暗冲暗会尤为喜 子午暗冲发福最大亥克午次之丑穿午力弱`() {
        val bazi = chart(1970, 10, 1, 12)
        assertTrue(bazi.fullBazi.startsWith("庚戌 乙酉 甲寅 庚午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：丙戌1973 丁亥1983 戊子1993",
            daYun.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("丙戌(1973)", "丁亥(1983)", "戊子(1993)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身弱（日主一禄根——不算弱极）", jb.strength == DayStrength.WEAK && !jb.ruoJi)
        assertTrue("食伤寅午戌泄过——不取食制，要印水补身（原局不现以虚神论）",
            jb.quYongWay == JinBiaoQuYongWay.GUO_XIE_QIU_YIN && jb.yongShenElement == Element.WATER &&
                jb.yongShenStars.isEmpty() && jb.xiElements == listOf(Element.METAL, Element.WATER))
        assertTrue("金旺当令、火局、身强方可制之以威、泄过了、克泄交加、反以泄日主为病、泻药之喻、暗冲暗会尤为喜、药跟药有区别",
            jb.quYongBasis.contains("身强才可以火制之以威") && jb.quYongBasis.contains("寅午戌泄过了") &&
                jb.quYongBasis.contains("克泄交加") && jb.quYongBasis.contains("反以泄日主为病") &&
                jb.quYongBasis.contains("泻药吃多了要拉肚子") && jb.quYongBasis.contains("暗冲暗会尤为喜") &&
                jb.quYongBasis.contains("药跟药有区别"))
        assertTrue("不再出「以食伤强制——定是贫穷汉」之断", !jb.duanYu.contains("定是贫穷汉"))
        assertTrue("清浊：半浊半清（病在而待药——档位为落地映射）",
            jb.qingZhuo == JinBiaoQingZhuo.BAN_QING && jb.qingZhuoBasis.contains("泄日主过甚为病"))
        assertTrue("运：戊子——子午暗冲去病发福最大；丁亥——亥克午有效不如暗冲；己丑——丑穿午药力最弱归中平",
            jb.yuns[2].items.any { it.action.contains("暗冲病支午") && it.action.contains("发福也是最大") } &&
                jb.yuns[1].items.any { it.action.contains("克病支午") } &&
                jb.yuns[3].verdict == JinBiaoVerdict.PING && jb.yuns[3].items.any { it.action.contains("穿病支午") })
        assertTrue("丙戌助火局之病——凶；壬辰——用神透干不化于支（不作案凶）",
            jb.yuns[0].verdict == JinBiaoVerdict.XIONG && jb.yuns[0].items[0].action.contains("助火局之病") &&
                jb.yuns[6].verdict != JinBiaoVerdict.XIONG && jb.yuns[6].items[0].stance == JinBiaoStance.BANG)
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正官格身弱成中有败（官杀混杂）——喜正印（印护官）",
            old.geJuName.contains("正官格") && old.xiJi.any { it.desc.contains("印护官") })
    }

    // ── 案一百一十四 · 丁巳 癸丑 丁卯 丙午（乾，午时）——身旺用暗处的财·暗冲暗会尤为喜 ──
    // 排盘口径：此四柱唯 1918-01-20 午时（民国七年腊月；1978／2038 丑月无此日）。
    @Test
    fun `案一百一十四 乾 丁巳癸丑丁卯丙午 丑虽当令木火一片身旺 身旺忌印喜用食伤财官哪个好用用哪个 杀露坐土不行 食伤被卯克不能为用 财藏丑中未破用暗处财喜食伤 酉运暗冲去卯病加暗会财局更发 戌运合卯化火拱火旺不行离婚`() {
        val bazi = chart(1918, 1, 20, 12)
        assertTrue(bazi.fullBazi.startsWith("丁巳 癸丑 丁卯 丙午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：壬子1922 辛亥1932 庚戌1942 己酉1952",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("壬子(1922)", "辛亥(1932)", "庚戌(1942)", "己酉(1952)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身旺——丑虽当令，整个局木火一片",
            jb.strength == DayStrength.STRONG && jb.strengthBasis.contains("整个局火木一片"))
        assertTrue("用财（金）——暗处的财；喜食伤（土）；不再取杀",
            jb.quYongWay == JinBiaoQuYongWay.SHI_CAI_YONG_CAI && jb.yongShenElement == Element.METAL &&
                jb.xiElements == listOf(Element.EARTH, Element.METAL) && !jb.quYongBasis.contains("财滋弱杀"))
        assertTrue("哪个好用用哪个；杀露坐土不行；食伤被卯克；财藏丑中未破；故用暗处的财；没有丑这财也不行；木是忌讳的",
            jb.quYongBasis.contains("哪个好用用哪个") && jb.quYongBasis.contains("杀也不行") &&
                jb.quYongBasis.contains("卯克丑") && jb.quYongBasis.contains("巳丑拱酉") &&
                jb.quYongBasis.contains("故最终用暗处的财") && jb.quYongBasis.contains("这财也不行") &&
                jb.quYongBasis.contains("木是忌讳的"))
        assertTrue("清浊：半浊半清（食伤半通关——财富全凭食伤一字定之；档位为落地映射）",
            jb.qingZhuo == JinBiaoQingZhuo.BAN_QING && jb.qingZhuoBasis.contains("食伤半通关") && jb.qingZhuoBasis.contains("暗处的财"))
        assertTrue("运：己酉——暗冲去卯病＋暗会金局，更发（吉）",
            jb.yuns[3].verdict == JinBiaoVerdict.JI &&
                jb.yuns[3].items.any { it.action.contains("暗冲暗会尤为喜") && it.action.contains("就更发") })
        assertTrue("运：庚戌——戌合卯化火拱火旺，不行、离婚（凶；不随连行方局以金论）",
            jb.yuns[2].verdict == JinBiaoVerdict.XIONG &&
                jb.yuns[2].items[1].action.contains("拱火旺") && jb.yuns[2].items[1].action.contains("离婚") &&
                jb.yuns[2].items[1].element == Element.FIRE)
        assertTrue("断语：身旺用暗处之财", jb.duanYu.contains("用暗处之财"))
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎七杀格身强成格（食神制杀）——以杀为用，与师断弃杀用财分歧",
            old.geJuName.contains("七杀格") && old.xiangShenRole.contains("食神制杀"))
    }

    // ── 案一百一十五 · 庚寅 辛巳 丙寅 辛卯（乾，卯时）——身旺印旺用财坏印·财透无根·暗冲暗会定发财大小 ──
    // 排盘口径：此四柱在两个庚寅年的巳月各有一天（1950-05-31、2010-05-16）——年份待用户/师定；不断言起运年。
    @Test
    fun `案一百一十五 乾 庚寅辛巳丙寅辛卯 身旺印旺用财坏印 财三透无根巳跟木火一伙根之向背 去寡只论官杀 用之为财不可劫 申运暗冲寅暗会巳发大财 酉运也能发财不如申 暗冲暗会定发财大小`() {
        val bazi = chart(1950, 5, 31, 6)
        assertTrue(bazi.fullBazi.startsWith("庚寅 辛巳 丙寅 辛卯"))
        assertTrue("同四柱亦见于 2010-05-16 卯时", chart(2010, 5, 16, 6).fullBazi.startsWith("庚寅 辛巳 丙寅 辛卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：壬午 癸未 甲申 乙酉",
            daYun.yuns.take(4).map { it.pillar.fullName } == listOf("壬午", "癸未", "甲申", "乙酉"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身旺——印旺用财坏印",
            jb.strength == DayStrength.STRONG && jb.quYongWay == JinBiaoQuYongWay.HUAI_YIN &&
                jb.yongShenElement == Element.METAL && jb.strengthBasis.contains("身旺印旺"))
        assertTrue("财三透无根：巳是根没错，但巳跟木火一伙——根之向背",
            jb.health.level == JinBiaoHealth.WU_QI && jb.health.rootNote.startsWith("无根虚浮") &&
                jb.health.rootNote.contains("根之向背"))
        assertTrue("取用依据：没根、巳还是跟木火一伙了、去寡只论官杀、用之为财不可劫、暗冲暗会尤为喜、暗冲暗会定发财大小",
            jb.quYongBasis.contains("但没根") && jb.quYongBasis.contains("巳还是跟木火一伙了") &&
                jb.quYongBasis.contains("去寡只论官杀") && jb.quYongBasis.contains("用之为财不可劫") &&
                jb.quYongBasis.contains("暗冲暗会尤为喜") && jb.quYongBasis.contains("暗冲暗会定发财大小") &&
                jb.quYongBasis.contains("酉运也能发财，不如申"))
        assertTrue("运：甲申——暗冲寅去印病＋暗会巳，发大财（吉）",
            jb.yuns[2].verdict == JinBiaoVerdict.JI &&
                jb.yuns[2].items.any { it.action.contains("暗冲病支寅") && it.action.contains("暗会巳") && it.action.contains("发大财") })
        assertTrue("运：乙酉——暗冲卯，也能发财、不如申（吉）",
            jb.yuns[3].verdict == JinBiaoVerdict.JI &&
                jb.yuns[3].items.any { it.action.contains("暗冲病支卯") && it.action.contains("也能发财") })
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎建禄格身强成格——用辛财（同向用财）",
            old.geJuName.contains("建禄格") && old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_CAI)
    }

    // ── 案一百一十六 · 戊辰 辛酉 丙午 癸巳（乾，巳时）——羊刃自旺承载食伤生财·旺者冲衰衰者拔·牢狱首条 ──
    // 排盘口径：此四柱唯 1868-09-17 巳时（清同治七年——与案一百零九同为戊辰年；另 2048-10-03 同柱尚未出生）。
    @Test
    fun `案一百一十六 乾 戊辰辛酉丙午癸巳 自坐羊刃配巳禄身旺承载食伤生财 癸露巳上为病无木生身 子运癸得根克巳子午冲拔午旺者冲衰衰者拔蹲大牢 干头甲生我被金克关系不大 丑运巳酉丑化金湿土晦火不好 木火运大财 地支有寅来子都没事`() {
        val bazi = chart(1868, 9, 17, 10)
        assertTrue(bazi.fullBazi.startsWith("戊辰 辛酉 丙午 癸巳"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：壬戌1875 癸亥1885 甲子1895 乙丑1905",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("壬戌(1875)", "癸亥(1885)", "甲子(1895)", "乙丑(1905)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身旺——羊刃自旺（自坐午刃、又配巳禄），用财承载食伤生财",
            jb.strength == DayStrength.STRONG && jb.quYongWay == JinBiaoQuYongWay.SHI_CAI_YONG_CAI &&
                jb.yongShenElement == Element.METAL && jb.strengthBasis.contains("羊刃自旺"))
        assertTrue("癸露巳上为病；无木生身——身旺亦怕财党官杀；旺者冲衰衰者拔；官杀拔根——蹲大牢；湿土晦火；地支有寅来子都没事",
            jb.quYongBasis.contains("就是个隐患是个病") && jb.quYongBasis.contains("稍微还是有点偏弱") &&
                jb.quYongBasis.contains("旺者冲衰衰者拔") && jb.quYongBasis.contains("蹲大牢") &&
                jb.quYongBasis.contains("湿土晦火") && jb.quYongBasis.contains("来子都没事"))
        assertTrue("运：甲子——凶（子：癸得根克巳、子午冲拔午——牢狱；甲：生我被金克、关系大在午被拔）",
            jb.yuns[2].verdict == JinBiaoVerdict.XIONG &&
                jb.yuns[2].items[1].action.contains("午被拔了没根就完了") && jb.yuns[2].items[1].action.contains("蹲大牢") &&
                jb.yuns[2].items[0].action.contains("关系大在午被拔"))
        assertTrue("运：乙丑——凶（巳酉丑化金而丑泄／穿午——湿土晦火）；不再作去刃病吉论",
            jb.yuns[3].verdict == JinBiaoVerdict.XIONG &&
                jb.yuns[3].items[1].action.contains("巳酉丑化金") && jb.yuns[3].items[1].action.contains("湿土晦火") &&
                jb.yuns[3].items.none { it.action.contains("去掉这个病") })
        assertTrue("运：丙寅、丁卯——吉（木火运——大财）",
            jb.yuns[4].verdict == JinBiaoVerdict.JI && jb.yuns[5].verdict == JinBiaoVerdict.JI &&
                jb.yuns[4].items.any { it.action.contains("来木运就是好运") } && jb.yuns[4].items.any { it.action.contains("承载之运") })
        assertTrue("断语：羊刃自旺承载食伤生财之命", jb.duanYu.contains("羊刃自旺承载食伤生财之命"))
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正财格成中有败（相神戊逢癸合）——用辛财（同向用财）",
            old.geJuName.contains("正财格") && old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_CAI)
    }

    // ── 案一百一十七 · 辛卯 辛卯 辛卯 辛卯（乾，卯时）——干多不如支重·财旺不载·四辛不能从财 ──
    // 排盘口径：此四柱在两个辛卯年的卯月各有一天（1831-03-21、1891-03-06）——年份待用户/师定；不断言起运年。
    @Test
    fun `案一百一十七 乾 四辛卯 干多不如支重辛金地支不载承载不了这么旺的财 四辛不能从财 身弱无印仍取比劫然用神无力 好运仅温饱 晚婚克妻离婚 不能有儿子运补暂生运过损子 去掉两辛则从财好命`() {
        val bazi = chart(1891, 3, 6, 6)
        assertTrue(bazi.fullBazi.startsWith("辛卯 辛卯 辛卯 辛卯"))
        assertTrue("同四柱亦见于 1831-03-21 卯时", chart(1831, 3, 21, 6).fullBazi.startsWith("辛卯 辛卯 辛卯 辛卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：庚寅 己丑 戊子 丁亥",
            daYun.yuns.take(4).map { it.pillar.fullName } == listOf("庚寅", "己丑", "戊子", "丁亥"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身弱不从财（四辛——比劫透干多）；身弱无印仍取比劫——然用神无根无力",
            jb.strength == DayStrength.WEAK && !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.SHANG_YONG_JIE &&
                jb.yongShenElement == Element.METAL && jb.health.level == JinBiaoHealth.WU_QI &&
                jb.strengthBasis.contains("干多不如支重"))
        assertTrue("取用依据：地支不载、承载不了、晚婚、克妻离婚、不能有儿子、走好运仅温饱、不能从财、反事实去两辛则从财、对比力量",
            jb.quYongBasis.contains("地支不载") && jb.quYongBasis.contains("承载不了这么旺的") &&
                jb.quYongBasis.contains("晚婚") && jb.quYongBasis.contains("克妻离婚") &&
                jb.quYongBasis.contains("不能有儿子") && jb.quYongBasis.contains("也就是个温饱") &&
                jb.quYongBasis.contains("不能从财") && jb.quYongBasis.contains("去掉两个") &&
                jb.quYongBasis.contains("以不变应万遍") && jb.quYongBasis.contains("用神无力"))
        assertTrue("清浊：清枯（走好运也仅温饱——档位为落地映射）",
            jb.qingZhuo == JinBiaoQingZhuo.QING_KU && jb.qingZhuoBasis.contains("走好运也仅温饱"))
        assertTrue("子女：必无儿——纵印运生子，运过子没或离婚子跟对方",
            jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER &&
                jb.ziNv!!.basis.contains("不能有儿子") && jb.ziNv!!.basis.contains("好运过去儿子也得没了"))
        assertTrue("运：己丑好运亦仅温饱（中平）；丁亥凶",
            jb.yuns[1].verdict == JinBiaoVerdict.PING && jb.yuns[3].verdict == JinBiaoVerdict.XIONG)
        assertTrue("断语直断", jb.duanYu.contains("晚婚、克妻离婚") && jb.duanYu.contains("走好运也仅温饱"))
        // 反事实（师）：去掉两个辛——从财好命（合成盘校验）
        val two = BaziResult(
            yearPillar = Pillar(HeavenlyStem.GUI, EarthlyBranch.MAO),
            monthPillar = Pillar(HeavenlyStem.XIN, EarthlyBranch.MAO),
            dayPillar = Pillar(HeavenlyStem.XIN, EarthlyBranch.MAO),
            hourPillar = Pillar(HeavenlyStem.GUI, EarthlyBranch.MAO),
            birthDateTime = LocalDateTime.of(1891, 3, 6, 6, 0),
        )
        val jt = JinBiaoCalculator.analyze(two, null, Gender.MALE)
        assertTrue("反事实：日主外只剩一个比劫——弱极微浮从财",
            jt.ruoJi && jt.quYongWay == JinBiaoQuYongWay.SUI_CAI && jt.yongShenElement == Element.WOOD)
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎偏财格身弱败格（比劫夺财）——同向", old.geJuName.contains("偏财格") && old.chengBai.chinese.contains("败格"))
    }

    // ── 案一百一十八 · 戊午 戊午 戊午 戊午（乾，午时）——旺强极无食伤憋着生不出来·印得局走泄他的也不行（金运一定出灾） ──
    // 排盘口径：此四柱在世唯 1978-06-25 午时（引擎全量扫描 1800–2100——另 2038-06-10 尚未出生）；阳年乾造顺行，起运 1982。
    @Test
    fun `案一百一十八 乾 四戊午 印比同心地支印成局 走好运一样没儿子身旺全憋着无处发泄只能说刚猛 走金运一定会出灾来了金就是枭神夺食 干支一体同夺 去掉两午火则没事`() {
        val bazi = chart(1978, 6, 25, 12)
        assertTrue(bazi.fullBazi.startsWith("戊午 戊午 戊午 戊午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：己未1982 庚申1992 辛酉2002 壬戌2012",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("己未(1982)", "庚申(1992)", "辛酉(2002)", "壬戌(2012)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("地支四午全是印、天干四戊全是比肩——强极印比同心；用神取比劫（土）",
            jb.wangJi && jb.wangJiType == JinBiaoWangJiType.YIN_BI_TONG_XIN &&
                jb.quYongWay == JinBiaoQuYongWay.SUI_WANG && jb.yongShenElement == Element.EARTH)
        assertTrue("取用依据：印多、走泄他的也是不行的、地支全是火、来了金就是枭神夺食、走金运一定会出灾、全憋着、刚猛、走好运一样没儿子、反事实去掉两午",
            jb.quYongBasis.contains("印多") && jb.quYongBasis.contains("走泄他的也是不行的") &&
                jb.quYongBasis.contains("地支午午午午全是火") && jb.quYongBasis.contains("枭神夺食") &&
                jb.quYongBasis.contains("走金运一定会出灾") && jb.quYongBasis.contains("去掉两个午") &&
                jb.quYongBasis.contains("全憋着了") && jb.quYongBasis.contains("刚猛") &&
                jb.quYongBasis.contains("走好运（土运）一样没儿子"))
        assertTrue("子女：必无儿——憋着生不出来（走土运戊辰没有、走好运己未一样没儿子）",
            jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER &&
                jb.ziNv!!.basis.contains("憋着生不出来") && jb.ziNv!!.basis.contains("戊辰之属") &&
                jb.ziNv!!.basis.contains("己未之属") && jb.ziNv!!.basis.contains("走金运一定会出灾"))
        assertTrue("运：己未——吉（印比顺运）", jb.yuns[0].verdict == JinBiaoVerdict.JI)
        assertTrue("运：庚申、辛酉——凶（干支一体同被枭夺——走金运一定会出灾；不再判「天干泄秀可行」）",
            listOf(1, 2).all { k ->
                jb.yuns[k].verdict == JinBiaoVerdict.XIONG &&
                    jb.yuns[k].items.all { it.xiongOverride && it.action.contains("一定会出灾") } &&
                    jb.yuns[k].items[0].action.contains("干支一体") &&
                    jb.yuns[k].items.none { it.favorOverride || it.action.contains("顺其旺势，可行") }
            })
        assertTrue("断语直断：没儿子（走好运亦然）；走金运一定会出灾",
            jb.duanYu.contains("直断") && jb.duanYu.contains("没儿子") && jb.duanYu.contains("走金运一定会出灾"))
        // 反事实（师）：去掉两午火——印减至两支、地支不成局，走金运没事（合成盘校验：年月去午／年时去午两式）
        val jinYun = DaYunInfo(
            forward = true, qiYunText = "合成", startDate = LocalDateTime.of(1982, 8, 2, 0, 0),
            yuns = listOf(
                DaYun(Pillar(HeavenlyStem.GENG, EarthlyBranch.SHEN), 15, 1992, emptyList()),
                DaYun(Pillar(HeavenlyStem.XIN, EarthlyBranch.YOU), 25, 2002, emptyList()),
            ),
        )
        fun siWu(brs: List<EarthlyBranch>) = JinBiaoCalculator.analyze(
            BaziResult(
                yearPillar = Pillar(HeavenlyStem.WU, brs[0]),
                monthPillar = Pillar(HeavenlyStem.WU, brs[1]),
                dayPillar = Pillar(HeavenlyStem.WU, brs[2]),
                hourPillar = Pillar(HeavenlyStem.WU, brs[3]),
                birthDateTime = LocalDateTime.of(1978, 6, 25, 12, 0),
            ),
            jinYun,
            Gender.MALE,
        )
        val liangWu = listOf(
            listOf(EarthlyBranch.XU, EarthlyBranch.XU, EarthlyBranch.WU, EarthlyBranch.WU),   // 戊戌 戊戌 戊午 戊午
            listOf(EarthlyBranch.XU, EarthlyBranch.WU, EarthlyBranch.WU, EarthlyBranch.XU),   // 戊戌 戊午 戊午 戊戌（月令仍午）
        ).map { siWu(it) }
        assertTrue("反事实：两午——地支印不成局，庚申辛酉走金运没事（不作枭神夺食凶、不注「一定会出灾」）",
            liangWu.all { r ->
                r.wangJi && r.yuns.all { y ->
                    y.verdict != JinBiaoVerdict.XIONG &&
                        y.items.none { i -> i.xiongOverride || i.action.contains("被印枭夺") || i.action.contains("一定会出灾") } &&
                        y.items.any { i -> i.action.contains("走金运没事") }
                }
            })
        val sanWu = siWu(listOf(EarthlyBranch.WU, EarthlyBranch.WU, EarthlyBranch.WU, EarthlyBranch.XU))   // 三午一戌：地支印仍成局
        assertTrue("边界：三午一戌——地支印仍成局（本气三支），走金运仍出灾",
            sanWu.yuns.all { it.verdict == JinBiaoVerdict.XIONG && it.items.all { i -> i.xiongOverride } })
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正印格成格（用丁正印、相神戊比劫护印；喜官杀「杀印相生」、忌财「贪财坏印」）——以印为用",
            old.geJuName.contains("正印格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_YIN &&
                old.xiJi.any { it.kind == cn.xulun.bazi.model.XiJi.XI && it.tenGod == cn.xulun.bazi.model.TenGod.QI_SHA })
    }

    // ── 案一百一十九 · 丙子 己亥 乙亥 丙子（乾，早子时）——印旺用财·维持平衡·火土虚透无根（走火土运小康） ──
    // 排盘口径：此四柱在世唯 1996-12-04 早子时（引擎全量扫描 1800–2100——另 1816-11-18、2056-11-19）；
    // 案一百零三（丙子己亥乙丑壬午）姊妹盘——同丙子年己亥月乙日，大运干支相同、起运年异（彼庚子 2001 起）。
    @Test
    fun `案一百一十九 乾 丙子己亥乙亥丙子 地支四印无金不是昆仑之水 印得局要维持平衡无非用财克印 火土虚透无根用神无力 走火土运肯定能小康 水木运把丙火己土都伤了没有作为 单天干木运一般 地支走木更差 丑湿土止不了水 印旺用财怕劫财 没有去财星之寡`() {
        val bazi = chart(1996, 12, 4, 0)
        assertTrue(bazi.fullBazi.startsWith("丙子 己亥 乙亥 丙子"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：庚子1997 辛丑2007 壬寅2017 癸卯2027",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("庚子(1997)", "辛丑(2007)", "壬寅(2017)", "癸卯(2027)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("地支四印得局、无金——不是昆仑之水；印旺用财维持平衡（先于身旺食伤泄秀）——用神己土财",
            jb.strength == DayStrength.STRONG && jb.quYongWay == JinBiaoQuYongWay.HUAI_YIN &&
                jb.yongShenElement == Element.EARTH && !jb.wangJi)
        assertTrue("取用依据：不是昆仑之水／维持平衡无非用财克印／平衡总纲／虚透没有根用神无力／没有金就是好事／走火土之运肯定能小康／水木运差没有作为／单天干木运一般／地支走木不如天干／丑湿土止不了水／对勘案一百零三午火根／印旺用财怕劫财／没有去财星之寡",
            jb.quYongBasis.contains("不是昆仑之水") && jb.quYongBasis.contains("要维持平衡，无非就用土财来克印") &&
                jb.quYongBasis.contains("任何八字都讲究平衡") && jb.quYongBasis.contains("虚透没有根——用神无力") &&
                jb.quYongBasis.contains("没有金就是好事") && jb.quYongBasis.contains("走火土之运肯定能小康") &&
                jb.quYongBasis.contains("把火伤了、把土也伤了") && jb.quYongBasis.contains("就没有作为了") &&
                jb.quYongBasis.contains("单天干木运") && jb.quYongBasis.contains("一般的运") &&
                jb.quYongBasis.contains("地支走木") && jb.quYongBasis.contains("还不如天干走木") &&
                jb.quYongBasis.contains("起不到止水的作用") && jb.quYongBasis.contains("亥子丑") &&
                jb.quYongBasis.contains("午火根") && jb.quYongBasis.contains("印旺用财，怕劫财") &&
                jb.quYongBasis.contains("没有「去财星之寡」这么一说"))
        assertTrue("用神健全度：无气受伤、无根虚浮（年时两丙生用）",
            jb.health.level == JinBiaoHealth.WU_QI && jb.health.rootNote.contains("无根虚浮"))
        assertTrue("清浊：半浊半清（用神无力——走火土运小康；档位为落地映射）",
            jb.qingZhuo == JinBiaoQingZhuo.BAN_QING && jb.qingZhuoBasis.contains("用神无力") &&
                jb.qingZhuoBasis.contains("印旺用财怕劫财"))
        assertTrue("庚子——凶（水生印又失衡）", jb.yuns[0].verdict == JinBiaoVerdict.XIONG)
        assertTrue("辛丑——凶：丑是湿土，基本上起不到止水的用（毕竟有个亥子丑）",
            jb.yuns[1].verdict == JinBiaoVerdict.XIONG && jb.yuns[1].items[1].action.contains("起不到止水的作用"))
        assertTrue("壬寅、癸卯——凶：水木运肯定是差运（把丙火伤了、把土也伤了——没有作为）；地支走木还不如天干走木",
            listOf(2, 3).all { k ->
                jb.yuns[k].verdict == JinBiaoVerdict.XIONG &&
                    jb.yuns[k].items[0].action.contains("水木运肯定是差运") &&
                    jb.yuns[k].items[1].action.contains("还不如天干走木")
            })
        assertTrue("甲辰——中平：单天干木运不能算好运但也不算差，一般的运",
            jb.yuns[4].verdict == JinBiaoVerdict.PING && jb.yuns[4].items[0].action.contains("一般的运"))
        assertTrue("乙巳、丙午、丁未——吉：走火土之运肯定能小康",
            listOf(5, 6, 7).all { k -> jb.yuns[k].verdict == JinBiaoVerdict.JI && jb.yuns[k].items.any { it.action.contains("肯定能小康") } })
        assertTrue("断语：印旺用财之命——走火土之运肯定能小康；不从（没有去财星之寡）",
            jb.duanYu.contains("此为印旺用财之命") && jb.duanYu.contains("肯定能小康") &&
                jb.duanYu.contains("没有「去财星之寡」这么一说"))
        // 对勘案一百零三（丙子己亥乙丑壬午）：有午火根——地支来木也没事（生午火了）；木运不如火土运
        val b3 = chart(1996, 11, 24, 12)
        val j3 = JinBiaoCalculator.analyze(b3, DaYunCalculator.compute(b3, Gender.MALE), Gender.MALE)
        assertTrue("案一百零三：有午火根——地支来木也没事（壬寅癸卯甲辰不作凶）",
            j3.quYongWay == JinBiaoQuYongWay.HUAI_YIN && j3.yongShenElement == Element.EARTH &&
                listOf(2, 3, 4).all { j3.yuns[it].verdict == JinBiaoVerdict.PING && j3.yuns[it].items[1].action.contains("地支来木也没事") })
        // 反事实（师）：把子水换成未土——来木还是一样不行（印旺用财怕劫财——地支没有火；合成盘校验）
        val ziWei = BaziResult(
            yearPillar = Pillar(HeavenlyStem.BING, EarthlyBranch.ZI),
            monthPillar = Pillar(HeavenlyStem.JI, EarthlyBranch.HAI),
            dayPillar = Pillar(HeavenlyStem.YI, EarthlyBranch.HAI),
            hourPillar = Pillar(HeavenlyStem.BING, EarthlyBranch.WEI),
            birthDateTime = LocalDateTime.of(1996, 12, 4, 0, 0),
        )
        val jw = JinBiaoCalculator.analyze(ziWei, daYun, Gender.MALE)
        assertTrue("反事实：子换未——仍印旺用财（调候让位），壬寅癸卯来木还是一样不行",
            jw.quYongWay == JinBiaoQuYongWay.HUAI_YIN && jw.yongShenElement == Element.EARTH &&
                jw.quYongBasis.contains("来木还是一样不行") && listOf(2, 3).all { jw.yuns[it].verdict == JinBiaoVerdict.XIONG })
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正印格成中有败（以印为用、忌财「贪财坏印」）——与师断「用财克印维持平衡」相反",
            old.geJuName.contains("正印格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG_ZHONG_BAI &&
                old.xiJi.any { it.kind == cn.xulun.bazi.model.XiJi.JI && it.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_CAI })
    }

    // ── 案一百二十 · 戊午 乙卯 癸卯 癸亥（乾，亥时）——伤官用劫·不从格找平衡·克泄交加（蹲大牢／死；没有印富裕不了） ──
    // 排盘口径：此四柱在世唯 1858-03-11 亥时（引擎全量扫描 1800–2100——另 2038-03-27、2098-03-12；1978 年卯月无癸卯日）。
    // **事实：戊午运死亡**（讲死亡的单说——细则待授）。
    @Test
    fun `案一百二十 乾 戊午乙卯癸卯癸亥 有帮身带地支根不从格 木泄水太过无印必用比劫 直断蹲大牢不蹲大牢得死 没有印富裕不了 来水运仅温饱 金克木方平衡 戊午运克泄交加死亡 亥卯合局给木加分壬子时更强 戊癸隔位不论合化`() {
        val bazi = chart(1858, 3, 11, 22)
        assertTrue(bazi.fullBazi.startsWith("戊午 乙卯 癸卯 癸亥"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：丙辰1866 丁巳1876 戊午1886 己未1896",
            daYun.yuns.take(4).map { "${it.pillar.fullName}(${it.startYear})" } == listOf("丙辰(1866)", "丁巳(1876)", "戊午(1886)", "己未(1896)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("不从格（有帮身、带地支根）——伤官用劫：用神比劫（癸亥）",
            jb.strength == DayStrength.WEAK && !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.SHANG_YONG_JIE &&
                jb.yongShenElement == Element.WATER)
        assertTrue("取用依据：不从格之由／木泄水太过必须帮身／没有印肯定用比劫／直断蹲大牢不蹲大牢得死／克一下木才能平衡得要金克／戊土克泄交加／没有印富裕不了／亥卯合局给木加分／壬子时更强／戊癸离得远／平衡俩字儿",
            jb.quYongBasis.contains("肯定不是从格") && jb.quYongBasis.contains("木泄水太过了，必须帮身") &&
                jb.quYongBasis.contains("没有印——肯定用比劫") && jb.quYongBasis.contains("蹲大牢，不蹲大牢的得死") &&
                jb.quYongBasis.contains("克一下木才能平衡，得要金克") && jb.quYongBasis.contains("命局克泄交加") &&
                jb.quYongBasis.contains("没有印，富裕不了") && jb.quYongBasis.contains("亥卯合局要给木加分") &&
                jb.quYongBasis.contains("就要比癸亥强") && jb.quYongBasis.contains("不能以合化论") &&
                jb.quYongBasis.contains("一个平衡俩字儿"))
        assertTrue("旺衰注：有帮身、带地支根——肯定不是从格；找平衡",
            jb.strengthBasis.contains("肯定不是从格") && jb.strengthBasis.contains("找平衡"))
        assertTrue("清浊：清枯（印全无而官杀透——克泄交加；没有印富裕不了；档位为落地映射）",
            jb.qingZhuo == JinBiaoQingZhuo.QING_KU && jb.qingZhuoBasis.contains("克泄交加") &&
                jb.qingZhuoBasis.contains("富裕不了"))
        assertTrue("戊午运——凶：克泄交加，死亡（讲死亡的单说）",
            jb.yuns[2].verdict == JinBiaoVerdict.XIONG && jb.yuns[2].items[0].action.contains("戊午运克泄交加") &&
                jb.yuns[2].items[0].action.contains("死亡") && jb.yuns[2].items[0].xiongOverride)
        assertTrue("壬戌、癸亥运——中平：来水运也仅仅是温饱（没有印，富裕不了）",
            listOf(6, 7).all { k -> jb.yuns[k].verdict == JinBiaoVerdict.PING && jb.yuns[k].items.any { it.action.contains("仅仅是温饱") } })
        assertTrue("庚申、辛酉运——吉：金克木——克一下木才能平衡（伤官配印）",
            listOf(4, 5).all { k -> jb.yuns[k].verdict == JinBiaoVerdict.JI && jb.yuns[k].items.all { it.action.contains("克一下木才能平衡") } })
        assertTrue("断语直断：蹲大牢／死、没有印富裕不了、清枯之命",
            jb.duanYu.contains("蹲大牢，不蹲大牢的得死") && jb.duanYu.contains("富裕不了") && jb.duanYu.contains("此为清枯之命"))
        // 反事实（师）：时柱换壬子——无亥卯合局（不给木加分），要比癸亥强
        val renZi = BaziResult(
            yearPillar = bazi.yearPillar,
            monthPillar = bazi.monthPillar,
            dayPillar = bazi.dayPillar,
            hourPillar = Pillar(HeavenlyStem.REN, EarthlyBranch.ZI),
            birthDateTime = LocalDateTime.of(1858, 3, 11, 0, 30),
        )
        val jz = JinBiaoCalculator.analyze(renZi, daYun, Gender.MALE)
        assertTrue("反事实：壬子时——仍用比劫，用神通根子（无亥卯合泄之注）",
            jz.quYongWay == JinBiaoQuYongWay.SHANG_YONG_JIE && jz.health.rootNote.contains("子") &&
                !jz.quYongBasis.contains("合局要给木加分"))
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎食神格成格（以食神为用、忌偏印「枭神夺食」）——与金镖门「以食伤为泄、得要金克」相反",
            old.geJuName.contains("食神格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.xiJi.any { it.kind == cn.xulun.bazi.model.XiJi.JI && it.tenGod == cn.xulun.bazi.model.TenGod.PIAN_YIN })
    }

    // ── 案一百二十一 · 己亥 丁卯 庚申 庚辰（乾，辰时）——身旺用官·平衡与情份·闲神护卫（走什么都不怕） ──
    // 排盘口径：**年份未定**——此四柱在世两日同柱：2019-03-24（现年 7 岁，丙寅 2025 起）与 1839-03-08（道光十九年，丙寅 1839 起）；
    // 大运干支序同、仅起运年异，待用户／师定；不断言起运年。案廿二（己酉丙寅庚申庚辰）姊妹盘。
    @Test
    fun `案一百二十一 乾 己亥丁卯庚申庚辰 身旺财官旺不纠结皆有力 木当令有源金旺克之亦平衡 日主身有力承载财官首用官 己土闲神护卫丁火 走什么都不怕一生平安 无己土则癸亥运犯官灾 食伤反生官之源头友情`() {
        val bazi = chart(2019, 3, 24, 8)
        assertTrue(bazi.fullBazi.startsWith("己亥 丁卯 庚申 庚辰"))
        assertTrue("同四柱亦见于 1839-03-08 辰时", chart(1839, 3, 8, 8).fullBazi.startsWith("己亥 丁卯 庚申 庚辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：丙寅 乙丑 甲子 癸亥 壬戌 辛酉 庚申 己未",
            daYun.yuns.map { it.pillar.fullName } == listOf("丙寅", "乙丑", "甲子", "癸亥", "壬戌", "辛酉", "庚申", "己未"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身旺用官（财滋弱官）——用神丁火；财当令",
            jb.strength == DayStrength.STRONG && !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.PEI_CAI &&
                jb.yongShenElement == Element.FIRE)
        assertTrue("取用依据：俩都旺不纠结／即使被克了也有平衡／身有力承载财官首用官／己土护卫丁火／闲神／走什么都不怕一生平安／反事实犯官灾／友情／对勘案九十五",
            jb.quYongBasis.contains("俩都旺——都有力量") && jb.quYongBasis.contains("即使被克了也有平衡") &&
                jb.quYongBasis.contains("一定要用官用财；官没有问题首先要用官") && jb.quYongBasis.contains("己土可以护卫丁火") &&
                jb.quYongBasis.contains("闲神") && jb.quYongBasis.contains("走什么都不怕，一生平安") &&
                jb.quYongBasis.contains("犯官灾") && jb.quYongBasis.contains("都算友情") && jb.quYongBasis.contains("案九十五"))
        assertTrue("旺衰注：身旺与财官旺不纠结——身有力足以承载",
            jb.strengthBasis.contains("不纠结") && jb.strengthBasis.contains("承载"))
        assertTrue("清浊：清（病神经木通关有情——平衡＋情份）",
            jb.qingZhuo == JinBiaoQingZhuo.QING && jb.qingZhuoBasis.contains("走什么都不怕，一生平安"))
        assertTrue("丙寅——吉（财生官）", jb.yuns[0].verdict == JinBiaoVerdict.JI)
        assertTrue("其余七运——走什么都不怕（中平：闲神立功；不再作凶论）",
            (1..7).all { k -> jb.yuns[k].verdict == JinBiaoVerdict.PING && jb.yuns[k].items.none { it.xiongOverride } })
        assertTrue("水运（甲子癸亥壬戌）——伤官克官有土闲神挡住护卫",
            listOf(2, 3, 4).all { k -> jb.yuns[k].items.any { it.action.contains("闲神挡住护卫") } })
        assertTrue("断语：走什么都不怕，一生平安（印为闲神）",
            jb.duanYu.contains("走什么都不怕，一生平安") && jb.duanYu.contains("闲神"))
        // 反事实（师）：无己土（年干换乙）——命局亦平衡，然癸亥运命主得犯官灾
        val fan = BaziResult(
            yearPillar = Pillar(HeavenlyStem.YI, EarthlyBranch.HAI),
            monthPillar = bazi.monthPillar,
            dayPillar = bazi.dayPillar,
            hourPillar = bazi.hourPillar,
            birthDateTime = LocalDateTime.of(2019, 3, 24, 8, 0),
        )
        val jf = JinBiaoCalculator.analyze(fan, daYun, Gender.MALE)
        assertTrue("反事实：无印护卫——仍用官、无闲神之注；癸亥运凶（伤官克官无印护卫：犯官灾）",
            jf.quYongWay == JinBiaoQuYongWay.PEI_CAI && !jf.quYongBasis.contains("闲神") &&
                jf.yuns[3].verdict == JinBiaoVerdict.XIONG && jf.yuns[3].items.all { it.action.contains("犯官灾") })
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正财格成格（以财为用、相神丁「官杀护财」；喜食神「食伤生财」忌比肩）——水运吉凶与金镖门相反",
            old.geJuName.contains("正财格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.xiJi.any { it.kind == cn.xulun.bazi.model.XiJi.XI && it.tenGod == cn.xulun.bazi.model.TenGod.SHI_SHEN })
    }

    // ── 案一百二十二 · 己酉 丁卯 庚辰 甲申（乾，申时）——身强用官而病太大·找源头（找平衡＝找生他的） ──
    // 排盘口径：**年份未定**——此四柱在世三日同柱：1969-03-06（丙寅 1969 起）、1909-03-21（丙寅 1914 起）、1849-04-04（丙寅 1859 起）；
    // 大运干支序同、仅起运年异，待用户／师定；不断言起运年。案廿二／案一百二十一姊妹盘。
    @Test
    fun `案一百二十二 乾 己酉丁卯庚辰甲申 辰酉辰申生金得局虽木当令亦身强 得用财官丁火没被伤优先用官 官只指卯木全让金克了不平衡 甲木地支不载不起作用 找地支有没有水没水就不行 辰中乙木补救不了 卯剩一小口气能吃口饭 来水一定好然病太大只凑合化水局挣钱多 申辰无水不拱土生金 金运彻底完了 找平衡即找源头`() {
        val bazi = chart(1969, 3, 6, 16)
        assertTrue(bazi.fullBazi.startsWith("己酉 丁卯 庚辰 甲申"))
        assertTrue("同四柱亦见于 1909-03-21、1849-04-04 申时",
            chart(1909, 3, 21, 16).fullBazi.startsWith("己酉 丁卯 庚辰 甲申") &&
                chart(1849, 4, 4, 16).fullBazi.startsWith("己酉 丁卯 庚辰 甲申"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：丙寅 乙丑 甲子 癸亥 壬戌 辛酉 庚申 己未",
            daYun.yuns.map { it.pillar.fullName } == listOf("丙寅", "乙丑", "甲子", "癸亥", "壬戌", "辛酉", "庚申", "己未"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("金得局——虽木当令亦身强（不再是身弱财党杀攻身）；身强用官（丁火没被伤）",
            jb.strength == DayStrength.STRONG && jb.quYongWay == JinBiaoQuYongWay.PEI_CAI &&
                jb.yongShenElement == Element.FIRE && jb.strengthBasis.contains("金得局"))
        assertTrue("取用依据：优先用官／卯木全让金给克了不平衡／甲木地支不载／找地支有没有水／没水那就不行／绝症／能吃口饭／换位克尽死／土肯定要生金／找源头",
            jb.quYongBasis.contains("优先用官") && jb.quYongBasis.contains("全让金给克了") &&
                jb.quYongBasis.contains("地支不载，起不到实质性作用") && jb.quYongBasis.contains("找地支有没有水") &&
                jb.quYongBasis.contains("没水那就不行") && jb.quYongBasis.contains("绝症") &&
                jb.quYongBasis.contains("能吃口饭") && jb.quYongBasis.contains("就克尽死了") &&
                jb.quYongBasis.contains("土肯定要生金的") && jb.quYongBasis.contains("找平衡之法——找源头") &&
                !jb.quYongBasis.contains("一样发富发贵"))
        assertTrue("清浊：清枯（病太大——来水仅凑合；档位为落地映射）",
            jb.qingZhuo == JinBiaoQingZhuo.QING_KU && jb.qingZhuoBasis.contains("病太大"))
        assertTrue("甲子——中平：申子辰化水局挣钱多（相对其层次而言）",
            jb.yuns[2].verdict == JinBiaoVerdict.PING && jb.yuns[2].items[1].action.contains("化水局了肯定挣钱多"))
        assertTrue("癸亥——中平：来水一定好，衣食无忧（病太大只凑合）",
            jb.yuns[3].verdict == JinBiaoVerdict.PING && jb.yuns[3].items.all { it.action.contains("衣食无忧") })
        assertTrue("辛酉、庚申——凶：金运太不平衡，彻底完了",
            listOf(5, 6).all { k -> jb.yuns[k].verdict == JinBiaoVerdict.XIONG && jb.yuns[k].items.all { it.action.contains("彻底完了") } })
        assertTrue("断语直断：病太大、没水那就不行；金运彻底完了",
            jb.duanYu.contains("病太大") && jb.duanYu.contains("彻底完了") && jb.duanYu.contains("此为清枯之命"))
        // 反事实（师）：「或者甲木换成壬水，就要拱水的」——有水则维持平衡，不入「病太大」之档
        val ren = BaziResult(
            yearPillar = bazi.yearPillar,
            monthPillar = bazi.monthPillar,
            dayPillar = bazi.dayPillar,
            hourPillar = Pillar(HeavenlyStem.REN, EarthlyBranch.SHEN),
            birthDateTime = LocalDateTime.of(1969, 3, 6, 16, 0),
        )
        val jr = JinBiaoCalculator.analyze(ren, daYun, Gender.MALE)
        assertTrue("反事实：时干换壬——不入病太大之档（无清枯「病太大」之注）",
            !jr.quYongBasis.contains("病太大") && jr.qingZhuo != JinBiaoQingZhuo.QING_KU)
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎身强、正财格成中有败（相神丁坐卯被冲；以财为用、忌比肩）——旺衰同向，水运喜忌相反",
            old.geJuName.contains("正财格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG_ZHONG_BAI &&
                old.xiJi.any { it.kind == cn.xulun.bazi.model.XiJi.XI && it.tenGod == cn.xulun.bazi.model.TenGod.SHI_SHEN })
    }

    // ── 案一百二十三 · 庚申 壬午 辛酉 癸巳（乾，巳时）——用官喜帮火·基本平衡（午火孤：被水克、无源、巳被合走） ──
    // 排盘口径：**年份未定**——此四柱在世两日同柱：1980-06-17（癸未 1987 起）与 1920-07-02（癸未 1922 起）；
    // 大运干支序同、仅起运年异，待用户／师定；不断言起运年。
    @Test
    fun `案一百二十三 乾 庚申壬午辛酉癸巳 金有力年柱专旺帮身力大 巳酉化金不燥 午火当令基本平衡 水通根有源而旺克火 火无源稍不平衡 喜帮火 不错的命好命不得志当不上官 不是说官没源就不好 必须有木 不属去寡 不泄金 丙戌火通根肯定旺 木运也行不如丙戌 走水就完了 土泄火`() {
        val bazi = chart(1980, 6, 17, 10)
        assertTrue(bazi.fullBazi.startsWith("庚申 壬午 辛酉 癸巳"))
        assertTrue("同四柱亦见于 1920-07-02 巳时", chart(1920, 7, 2, 10).fullBazi.startsWith("庚申 壬午 辛酉 癸巳"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：癸未 甲申 乙酉 丙戌 丁亥 戊子 己丑 庚寅",
            daYun.yuns.map { it.pillar.fullName } == listOf("癸未", "甲申", "乙酉", "丙戌", "丁亥", "戊子", "己丑", "庚寅"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("金有力（年柱专旺）——身强；用官（午火）——不再走「弱而根气足·食神制杀」",
            jb.strength == DayStrength.STRONG && jb.quYongWay == JinBiaoQuYongWay.PEI_CAI &&
                jb.yongShenElement == Element.FIRE && jb.xiElements.contains(Element.WOOD) && jb.xiElements.contains(Element.FIRE))
        assertTrue("旺衰注：年柱一柱专旺帮身力大；基本上平衡",
            jb.strengthBasis.contains("年柱一柱专旺") && jb.strengthBasis.contains("基本上平衡"))
        assertTrue("取用依据：金有力／巳酉化金／基本上平衡／水也旺／稍微有点儿不平衡／火没有源头／喜帮火／午火有点孤／不错的命／好命但当不上官儿／不是说官没有源头就不好／肯定是官命／必须得有木／不属于去寡／没有泄金的道理／丙戌火通根肯定旺／走水就完了",
            jb.quYongBasis.contains("金有力的") && jb.quYongBasis.contains("巳酉化金") &&
                jb.quYongBasis.contains("基本上平衡") && jb.quYongBasis.contains("水也旺") &&
                jb.quYongBasis.contains("稍微有点儿不平衡") && jb.quYongBasis.contains("火没有源头") &&
                jb.quYongBasis.contains("喜帮火了") && jb.quYongBasis.contains("午火就有点孤了") &&
                jb.quYongBasis.contains("不错的命") && jb.quYongBasis.contains("是好命，但当不上官儿") &&
                jb.quYongBasis.contains("不是说官没有源头就不好") && jb.quYongBasis.contains("肯定是官命") &&
                jb.quYongBasis.contains("必须得有木") && jb.quYongBasis.contains("不属于去寡") &&
                jb.quYongBasis.contains("没有泄金的道理") && jb.quYongBasis.contains("火通根，肯定旺") &&
                jb.quYongBasis.contains("走水就完了"))
        assertTrue("清浊：清而稍有病——好命而不得志（档位为落地映射）",
            jb.qingZhuo == JinBiaoQingZhuo.QING && jb.qingZhuoBasis.contains("午火有点孤") && jb.qingZhuoBasis.contains("不得志"))
        assertTrue("丙戌——吉：火通根，肯定旺；天干也克金——火维持平衡",
            jb.yuns[3].verdict == JinBiaoVerdict.JI && jb.yuns[3].items[1].action.contains("肯定旺") &&
                jb.yuns[3].items[1].favorOverride)
        assertTrue("甲申、乙酉——中平：木补午火之源——肯定也行，不如丙戌",
            listOf(1, 2).all { k -> jb.yuns[k].verdict == JinBiaoVerdict.PING && jb.yuns[k].items[0].action.contains("不如丙戌") })
        assertTrue("走水——凶（癸未之干、丁亥之支、戊子之支）：走水就去火了，走水就完了",
            listOf(0, 4, 5).all { k -> jb.yuns[k].verdict == JinBiaoVerdict.XIONG && jb.yuns[k].items.any { it.action.contains("走水就完了") } })
        assertTrue("土——既生金也泄火（这局火不旺）：癸未之支、己丑之支",
            jb.yuns[0].items[1].action.contains("也泄火") && jb.yuns[6].items[1].action.contains("也泄火"))
        assertTrue("断语：好命而不得志；必须得有木、喜帮火；丙戌火通根肯定旺；走水就完了；稍有病",
            jb.duanYu.contains("好命而不得志") && jb.duanYu.contains("必须得有木") &&
                jb.duanYu.contains("火通根——肯定旺") && jb.duanYu.contains("走水就完了") && jb.duanYu.contains("稍有病"))
        // 反事实（师）：「没有壬水，这局也是相对平衡了，他肯定是官命」——月干换戊之合成盘不入「用官喜帮火」之档
        val fan = BaziResult(
            yearPillar = bazi.yearPillar,
            monthPillar = Pillar(HeavenlyStem.WU, bazi.monthPillar.branch),
            dayPillar = bazi.dayPillar,
            hourPillar = bazi.hourPillar,
            birthDateTime = LocalDateTime.of(1980, 6, 17, 10, 0),
        )
        val jf = JinBiaoCalculator.analyze(fan, daYun, Gender.MALE)
        assertTrue("反事实：无壬——不入用官喜帮火之档", !jf.quYongBasis.contains("喜帮火了"))
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎七杀格成格（相神癸「食神制杀」）——以食伤制杀为相，与师断「用火、走水就完了」相反",
            old.geJuName.contains("七杀格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.xiJi.any { it.kind == cn.xulun.bazi.model.XiJi.XI && it.tenGod == cn.xulun.bazi.model.TenGod.SHI_SHEN })
    }

    // ── 案一百二十四 · 辛未 庚寅 庚午 丙子（乾，早子时）——有力就能食神制杀·病在午火、药在子水 ──
    // 排盘口径：用户附起运年表（己丑 1999 起）→ 1991-03-01 早子时（8 岁起运）；另 1811-02-13、2051-02-14 同柱、起运年异。
    @Test
    fun `案一百二十四 乾 辛未庚寅庚午丙子 年柱辛未有印非特殊格局 没力量要补有力量要抑制 财生杀旺病在午火 天干三金无根辛未有点力 有力就能食神制杀非虚透无力强制 子水去火之药 存金不对局里没有金 非克泄交加 杀有源制而不绝还是平衡 用神子水 子水运去病发大财 戊子统看也可以 戌运克药神拱火大灾 申运帮身好运 子换未层次不高换丑层次高`() {
        val bazi = chart(1991, 3, 1, 0)
        assertTrue(bazi.fullBazi.startsWith("辛未 庚寅 庚午 丙子"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：己丑1999 戊子2009 丁亥2019 丙戌2029 乙酉2039 甲申2049 癸未2059 壬午2069",
            daYun.yuns.map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("己丑(1999)", "戊子(2009)", "丁亥(2019)", "丙戌(2029)", "乙酉(2039)", "甲申(2049)", "癸未(2059)", "壬午(2069)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身弱（日主有点力）——食神制杀（先于「杀重用印」）：用神子水",
            jb.strength == DayStrength.WEAK && !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.ZHI_SHA &&
                jb.yongShenElement == Element.WATER)
        assertTrue("旺衰注：日主不旺但有点力——有力就能食神制杀",
            jb.strengthBasis.contains("有点力") && jb.strengthBasis.contains("有力就能食神制杀"))
        assertTrue("取用依据：起码是个印／没力量的要补、有力量的要抑制／财生杀旺病在午火／子水就是去火的药／去火对存金不对／三个金无根／有点力／虚透无力强制之别／有丑土来化更好／不是克泄交加／杀有源制而不绝／用神肯定是子水／去病发大财／统看也可以／戌运大灾／比劫运好运／子换未、换丑／思考要往问题点上",
            jb.quYongBasis.contains("起码是个印") && jb.quYongBasis.contains("没有力量的要补上，有力量的要抑制") &&
                jb.quYongBasis.contains("生火旺——病在午火") && jb.quYongBasis.contains("子水就是去火的药") &&
                jb.quYongBasis.contains("存金不对") && jb.quYongBasis.contains("天干露3个金") &&
                jb.quYongBasis.contains("日主不旺，但日主是有点力") && jb.quYongBasis.contains("虚透无力强制杀") &&
                jb.quYongBasis.contains("有丑土来化更好") && jb.quYongBasis.contains("不是克泄交加") &&
                jb.quYongBasis.contains("还是平衡的") && jb.quYongBasis.contains("用神肯定是子水") &&
                jb.quYongBasis.contains("去病发大财") && jb.quYongBasis.contains("统看也可以") &&
                jb.quYongBasis.contains("戌运（印来了）肯定有大灾") && jb.quYongBasis.contains("肯定是好运") &&
                jb.quYongBasis.contains("子换未") && jb.quYongBasis.contains("换丑") &&
                jb.quYongBasis.contains("思考要往问题点上去动"))
        assertTrue("清浊：清而病杀有药（病在午火、药在子水——制而不绝）",
            jb.qingZhuo == JinBiaoQingZhuo.QING && jb.qingZhuoBasis.contains("病在午火、药在子水"))
        assertTrue("己丑——吉：丑土印化杀（泄火生金）", jb.yuns[0].verdict == JinBiaoVerdict.JI && jb.yuns[0].items[1].action.contains("泄火生金"))
        assertTrue("戊子——吉：子水去火之药——去病发大财；戊土泄火生金——统看也可以",
            jb.yuns[1].verdict == JinBiaoVerdict.JI && jb.yuns[1].items[1].action.contains("去病发大财") &&
                jb.yuns[1].items[0].action.contains("统看也可以"))
        assertTrue("丙戌——凶：印来了却克药神、而且拱火——肯定有大灾",
            jb.yuns[3].verdict == JinBiaoVerdict.XIONG && jb.yuns[3].items[1].action.contains("肯定有大灾") &&
                jb.yuns[3].items[1].xiongOverride)
        assertTrue("乙酉、甲申——吉：比劫帮身——肯定是好运",
            listOf(4, 5).all { k -> jb.yuns[k].verdict == JinBiaoVerdict.JI && jb.yuns[k].items[1].action.contains("肯定是好运") })
        assertTrue("丁亥、癸未、壬午——水（药神）到位之运皆吉",
            listOf(2, 6, 7).all { k -> jb.yuns[k].verdict == JinBiaoVerdict.JI })
        assertTrue("断语：病在午火、药在子水；水运去病发大财；戌运大灾",
            jb.duanYu.contains("病在午火") && jb.duanYu.contains("药在子水") &&
                jb.duanYu.contains("去病发大财") && jb.duanYu.contains("戌运肯定有大灾"))
        // 反事实（师）：「没有子，换成未——层次就不高了，也管事；换成丑——层次就高了」——皆不入「有力就能食神制杀」之档
        fun syn(br: EarthlyBranch) = BaziResult(
            yearPillar = bazi.yearPillar,
            monthPillar = bazi.monthPillar,
            dayPillar = bazi.dayPillar,
            hourPillar = Pillar(bazi.hourPillar.stem, br),
            birthDateTime = LocalDateTime.of(1991, 3, 1, 0, 0),
        )
        assertTrue("反事实：时支子换未／换丑——不入食神制杀之档（仍走印化杀）",
            listOf(syn(EarthlyBranch.WEI), syn(EarthlyBranch.CHOU)).all {
                it.let { JinBiaoCalculator.analyze(it, daYun, Gender.MALE) }.let { r ->
                    r.quYongWay != JinBiaoQuYongWay.ZHI_SHA && !r.quYongBasis.contains("有力就能食神制杀")
                }
            })
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎身弱七杀格成格（相神未中己「印化杀」；以杀为格、印化为相）——与金镖门「用子水食神制杀」取用不同",
            old.geJuName.contains("七杀格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.xiJi.any { it.kind == cn.xulun.bazi.model.XiJi.XI && it.tenGod == cn.xulun.bazi.model.TenGod.SHI_SHEN })
    }

    // ── 案一百二十五 · 己亥 甲戌 丁卯 甲辰（乾，辰时）——假去寡·印护官·当兵（兵卒）——当兵专项首例 ──
    // 排盘口径：用户附起运年表（癸酉 1960 起）→ 1959-10-12 辰时（1 岁起运）；另 1899-10-26 同柱、起运年异。
    // **事实：当兵（兵卒）；午运发财；2012 年厂房拆迁拿了拆迁款；未运没发财。**
    @Test
    fun `案一百二十五 乾 己亥甲戌丁卯甲辰 身旺去寡用官两可得看走什么大运 用官不如去寡有层次 用神打架木克土 身旺不能伤官制官 印护官了当兵 没有甲木印就是犯法 独官去不尽才犯法 浊不浊就是军官 兵卒学历低出身差 金水运只能用官没层次 未运亥卯未木旺没法去寡没发财 午运发财 假去寡但也叫去寡`() {
        val bazi = chart(1959, 10, 12, 8)
        assertTrue(bazi.fullBazi.startsWith("己亥 甲戌 丁卯 甲辰"))
        assertTrue("同四柱亦见于 1899-10-26 辰时", chart(1899, 10, 26, 8).fullBazi.startsWith("己亥 甲戌 丁卯 甲辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：癸酉1960 壬申1970 辛未1980 庚午1990 己巳2000 戊辰2010 丁卯2020 丙寅2030",
            daYun.yuns.map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("癸酉(1960)", "壬申(1970)", "辛未(1980)", "庚午(1990)", "己巳(2000)", "戊辰(2010)", "丁卯(2020)", "丙寅(2030)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身旺——食伤泄秀之路（假去寡：走火土运则去寡、走金水运则用官）；用神食伤（土）",
            jb.strength == DayStrength.STRONG && !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.SHI_SHENG_CAI &&
                jb.yongShenElement == Element.EARTH)
        assertTrue("旺衰注：身旺没争议——去寡／用官两可；用神打架（木克土）需火通关；假去寡也叫去寡",
            jb.strengthBasis.contains("去寡（火土运）／用官（金水运）两可") && jb.strengthBasis.contains("用神打架（木克土）需火通关") &&
                jb.strengthBasis.contains("假去寡也叫去寡"))
        assertTrue("取用依据：去寡用官两可看大运／用官不如去寡有层次／用神打架／身旺不能伤官制官／印护官了当兵／没有甲木印就是犯法／独官／假去寡／没有死定义要学活／肯定浊不浊就是军官／未运没发财／午运发财／2012 拆迁款／兵卒的命",
            jb.quYongBasis.contains("假去寡·印护官——当兵") && jb.quYongBasis.contains("说去寡也对，用官也对，得看命主走什么大运") &&
                jb.quYongBasis.contains("用官肯定不如去寡有层次") && jb.quYongBasis.contains("用神打架") &&
                jb.quYongBasis.contains("身旺肯定不能伤官制官") && jb.quYongBasis.contains("印护官了，当兵") &&
                jb.quYongBasis.contains("要是没有这个甲甲木印就是犯法") && jb.quYongBasis.contains("独官") &&
                jb.quYongBasis.contains("假去寡，但也叫去寡") && jb.quYongBasis.contains("没有死定义，一定要学活") &&
                jb.quYongBasis.contains("肯定浊——不浊就是军官") && jb.quYongBasis.contains("未运没发财") &&
                jb.quYongBasis.contains("午运发财") && jb.quYongBasis.contains("2012") &&
                jb.quYongBasis.contains("厂房拆迁拿了拆迁款") && jb.quYongBasis.contains("兵卒的命") &&
                !jb.quYongBasis.contains("印为格局之病"))
        assertTrue("清浊：半浊半清而注「浊」——不浊就是军官而不是兵卒",
            jb.qingZhuo == JinBiaoQingZhuo.BAN_QING && jb.qingZhuoBasis.contains("浊（案一百二十五）") &&
                jb.qingZhuoBasis.contains("不浊就是军官"))
        assertTrue("学历：学历不高（兵卒之命——学历低、出身差）",
            jb.xueLi!!.level == cn.xulun.bazi.model.JinBiaoXueLiLevel.BU_GAO &&
                jb.xueLi!!.basis.contains("兵卒") && jb.xueLi!!.basis.contains("学历低"))
        assertTrue("癸酉、壬申——中平：金水运只能用官——用神太弱，没有层次",
            listOf(0, 1).all { k -> jb.yuns[k].verdict == JinBiaoVerdict.PING && jb.yuns[k].items.all { it.action.contains("只能用官") } })
        assertTrue("辛未——中平：亥卯未木旺护官——没法去寡，没发财（不作「填局出事」凶论）",
            jb.yuns[2].verdict == JinBiaoVerdict.PING && jb.yuns[2].items[1].action.contains("没法去寡——没发财") &&
                jb.yuns[2].items.none { it.xiongOverride })
        assertTrue("庚午——吉：午火去官星之寡（火通关）——发财",
            jb.yuns[3].verdict == JinBiaoVerdict.JI && jb.yuns[3].items[1].action.contains("发财"))
        assertTrue("戊辰——吉：土起了好作用——2012 壬辰年厂房拆迁拿了拆迁款",
            jb.yuns[5].verdict == JinBiaoVerdict.JI && jb.yuns[5].items[1].action.contains("厂房拆迁拿了拆迁款") &&
                jb.yuns[5].years.first { it.year == 2012 }.verdict == JinBiaoVerdict.JI)
        assertTrue("丁卯、丙寅——中平：木旺护官没法去寡",
            listOf(6, 7).all { k -> jb.yuns[k].verdict == JinBiaoVerdict.PING })
        assertTrue("断语：印护官——当兵（兵卒之命）；浊——不浊就是军官；假去寡，但也叫去寡",
            jb.duanYu.contains("假去寡·印护官") && jb.duanYu.contains("印护官——当兵（兵卒之命）") &&
                jb.duanYu.contains("不浊就是军官") && jb.duanYu.contains("假去寡，但也叫去寡"))
        // 反事实（师）：「要是没有这个甲木印就是犯法」——去印（月时干换戊庚）不入「假去寡·印护官」之档；
        // 「如果再有个子水那肯定就是犯法」——非独官（时支辰换子）亦不入此档
        fun syn(mStem: HeavenlyStem, hStem: HeavenlyStem, hBranch: EarthlyBranch) = BaziResult(
            yearPillar = bazi.yearPillar,
            monthPillar = Pillar(mStem, bazi.monthPillar.branch),
            dayPillar = bazi.dayPillar,
            hourPillar = Pillar(hStem, hBranch),
            birthDateTime = LocalDateTime.of(1959, 10, 12, 8, 0),
        )
        assertTrue("反事实：无印（月时干换戊庚）／非独官（时支换子）——不入「印护官当兵」之档",
            listOf(syn(HeavenlyStem.WU, HeavenlyStem.GENG, EarthlyBranch.CHEN), syn(HeavenlyStem.JIA, HeavenlyStem.JIA, EarthlyBranch.ZI)).all {
                JinBiaoCalculator.analyze(it, daYun, Gender.MALE).let { r -> !r.quYongBasis.contains("印护官——当兵") }
            })
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎伤官格成中有败（相神甲「伤官佩印」）——以伤官为格、印为相；旺衰同向（身强）",
            old.geJuName.contains("伤官格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG_ZHONG_BAI)
    }

    // ── 案一百二十六 · 辛酉 庚寅 己未 戊辰（乾，辰时）——坐下暗印·印护官·吉神深藏终身之福——当兵专项第二例 ──
    // 排盘口径：用户附起运年表（己丑 1983 起）→ 1981-02-10 辰时（3 岁起运）；另 1921-02-25 同柱、起运年异。
    // **事实：当兵（丁丑戊寅己卯）；没学历（初学毕业）；有儿子；犯过法（当村干部老打人被判一年；丁亥年殴打上访群众——进去了也没事儿）。**
    // 各步大运之吉凶师未断——运层 verdict 为通则映射，不作断言。
    @Test
    fun `案一百二十六 乾 辛酉庚寅己未戊辰 用印还是用官用印 孟春土虚 伤官见官克泄交加 身旺中变弱必须用印用未中丁火 身弱不用官 无理之人犯法 吉神深藏终身之福 印能护官当兵 没有印就是贱人犯官 流年印露当一年兵跟应期没关系 印没发露没学历初学毕业 未中丁火不伤有儿子 犯过法判一年进去也没事儿 伤官见官不可刻舟求剑 没有劫财抗杀一样当兵 辰换戌身也强但虚了整体把握`() {
        val bazi = chart(1981, 2, 10, 8)
        assertTrue(bazi.fullBazi.startsWith("辛酉 庚寅 己未 戊辰"))
        assertTrue("同四柱亦见于 1921-02-25 辰时", chart(1921, 2, 25, 8).fullBazi.startsWith("辛酉 庚寅 己未 戊辰"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：己丑1983 戊子1993 丁亥2003 丙戌2013 乙酉2023 甲申2033 癸未2043 壬午2053",
            daYun.yuns.map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("己丑(1983)", "戊子(1993)", "丁亥(2003)", "丙戌(2013)", "乙酉(2023)", "甲申(2033)", "癸未(2043)", "壬午(2053)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身弱（身旺中变弱）——扶身用印（坐下暗印；先于身弱「伤官用劫」——藏支之印于此亦为有印）：用神火（印）",
            jb.strength == DayStrength.WEAK && !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.FU_SHEN &&
                jb.yongShenElement == Element.FIRE)
        assertTrue("旺衰注：身旺中变弱——孟春土虚、伤官见官克泄交加，必须用印（坐下未中丁火暗印）",
            jb.strengthBasis.contains("身旺中变弱——孟春土虚") && jb.strengthBasis.contains("必须用印（坐下未中丁火暗印）"))
        assertTrue("取用依据：坐下暗印印护官当兵／用印还是用官用印／孟春土虚（水生夏天火生冬天之喻）／庚与寅打架克泄交加／坐未有力但偏弱／身旺中变弱必须用印用未中丁火／身弱不用官／无理／吉神深藏终身之福／丁丑戊寅己卯当兵／有印护官国家的东西给保卫了／不露流年也当兵跟应期没关系／贱人犯官／没有法律概念就犯法／伤官见官不可刻舟求剑／一切都跟喜用有关系／没有劫财抗杀／没学历初学毕业／未中丁火不伤／犯过法判一年丁亥年／辰换戌虚了整体把握",
            jb.quYongBasis.contains("坐下暗印·印护官——当兵") && jb.quYongBasis.contains("用印还是用官？**用印**") &&
                jb.quYongBasis.contains("己土生在孟春（寅月）土虚") &&
                jb.quYongBasis.contains("春天土虚，相当于水生在夏天、火生冬天一样") &&
                jb.quYongBasis.contains("庚与寅（木）打架叫**克泄交加**") &&
                jb.quYongBasis.contains("日主坐未是有力，但是偏弱的") &&
                jb.quYongBasis.contains("身旺中变弱了，必须用印，用未中丁火") &&
                jb.quYongBasis.contains("此时身弱不用官") && jb.quYongBasis.contains("这样也叫无理") &&
                jb.quYongBasis.contains("吉神深藏，终身之福") && jb.quYongBasis.contains("丁丑戊寅己卯当兵") &&
                jb.quYongBasis.contains("有印护官了，国家的东西给保卫了——有印就代表他能去参军") &&
                jb.quYongBasis.contains("这人不露流年也当兵") && jb.quYongBasis.contains("跟应期没关系") &&
                jb.quYongBasis.contains("贱人犯官") && jb.quYongBasis.contains("没有这个概念就犯法") &&
                jb.quYongBasis.contains("不能刻舟求剑") && jb.quYongBasis.contains("一切都跟喜用有关系") &&
                jb.quYongBasis.contains("根本没有什么劫财抗杀，一样当兵") &&
                jb.quYongBasis.contains("没学历**（初学毕业）") && jb.quYongBasis.contains("印没发露读不了书") &&
                jb.quYongBasis.contains("未中丁火不伤") && jb.quYongBasis.contains("事儿跟事儿不一样") &&
                jb.quYongBasis.contains("犯过法**——当村干部老打人、被判了一年") &&
                jb.quYongBasis.contains("丁亥年殴打上访群众") &&
                jb.quYongBasis.contains("时支换戌——身也强，但克泄交加、又在春，虚了") &&
                jb.quYongBasis.contains("需要整体把握，不要单看某个字") &&
                // 工程陷阱（案一百一十七之诫）：五行枚举名不得漏进文案
                !jb.quYongBasis.contains("EARTH"))
        assertTrue("清浊：清（档位为落地映射——师未点名清浊）而注「吉神深藏，终身之福」",
            jb.qingZhuo == JinBiaoQingZhuo.QING && jb.qingZhuoBasis.contains("吉神深藏，终身之福（案一百二十六）") &&
                jb.qingZhuoBasis.contains("清浊档位沿用通则——师未点名"))
        assertTrue("子女：必有儿——身衰印做儿、未中丁火不伤（学历无、儿子有——事儿跟事儿不一样）",
            jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER &&
                jb.ziNv!!.ziEl == Element.FIRE && jb.ziNv!!.basis.contains("未中丁火不伤，有儿子") &&
                jb.ziNv!!.basis.contains("事儿跟事儿不一样"))
        assertTrue("学历：学历不高——印没发露读不了书（初学毕业）",
            jb.xueLi!!.level == cn.xulun.bazi.model.JinBiaoXueLiLevel.BU_GAO &&
                jb.xueLi!!.basis.contains("印没发露——没学历（初学毕业）"))
        assertTrue("丁丑（17 岁）——流年印露：当一年兵（有印就代表能去参军）",
            jb.yuns[1].years.first { it.year == 1997 }.let { y ->
                y.pillarName == "丁丑" && y.items[0].action.contains("流年干丁火——印露：**当一年兵**")
            })
        assertTrue("参军之龄外（丁卯 7 岁、丙戌 26 岁、丁亥 27 岁、丁丑 77 岁）与大运干丁丙——不注「当一年兵」（二十多岁人家也不要你——得切合实际）",
            listOf(jb.yuns[0].years.first { it.year == 1987 }, jb.yuns[2].years.first { it.year == 2006 },
                jb.yuns[2].years.first { it.year == 2007 }, jb.yuns[7].years.first { it.year == 2057 })
                .all { y -> y.items.none { it.action.contains("当一年兵") } } &&
                jb.yuns[2].items.none { it.action.contains("当一年兵") } &&
                jb.yuns[3].items.none { it.action.contains("当一年兵") })
        assertTrue("断语：印护官——当兵（兵卒）；没学历（初学毕业）；有儿子；犯过法；吉神深藏终身之福（替「贵命、走什么运都不怕」通句）",
            jb.duanYu.contains("印护官——当兵（兵卒）") && jb.duanYu.contains("没学历**（初学毕业）") &&
                jb.duanYu.contains("有儿子**——未中丁火不伤") && jb.duanYu.contains("犯过法**（当村干部老打人、被判一年") &&
                jb.duanYu.contains("丁亥年殴打上访群众") && jb.duanYu.contains("吉神深藏，终身之福") &&
                !jb.duanYu.contains("贵命，走什么运都不怕"))
        // 反事实（师）：「辰变成戌是不是身就强了——这个身也强，但克泄交加，又在春天，虚了」——仍身弱用印；事实性断语不套
        val xu = BaziResult(
            yearPillar = bazi.yearPillar,
            monthPillar = bazi.monthPillar,
            dayPillar = bazi.dayPillar,
            hourPillar = Pillar(HeavenlyStem.WU, EarthlyBranch.XU),
            birthDateTime = LocalDateTime.of(1981, 2, 10, 8, 0),
        )
        val jx = JinBiaoCalculator.analyze(xu, daYun, Gender.MALE)
        assertTrue("反事实：时支辰换戌——身也强但虚了：仍身弱用印；事实性断语不套",
            jx.strength == DayStrength.WEAK && jx.quYongWay == JinBiaoQuYongWay.FU_SHEN &&
                jx.quYongBasis.contains("坐下暗印·印护官") && !jx.quYongBasis.contains("丁丑戊寅己卯当兵") &&
                !jx.quYongBasis.contains("初学毕业"))
        // 「要是没有印，那就是贱人犯官」——日支未换丑（无暗印）不入此档：走身弱「伤官用劫」（案五十二）
        val chou = BaziResult(
            yearPillar = bazi.yearPillar,
            monthPillar = bazi.monthPillar,
            dayPillar = Pillar(HeavenlyStem.JI, EarthlyBranch.CHOU),
            hourPillar = bazi.hourPillar,
            birthDateTime = LocalDateTime.of(1981, 2, 10, 8, 0),
        )
        val jc = JinBiaoCalculator.analyze(chou, daYun, Gender.MALE)
        assertTrue("反事实：无暗印（日支未换丑）——不入「坐下暗印·印护官」之档",
            !jc.quYongBasis.contains("印护官——当兵") && jc.quYongWay != JinBiaoQuYongWay.FU_SHEN)
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正官格成中有败（伤官见官；以官为用、财生官）——与金镖门「身旺中变弱、用未中丁火印」取用不同",
            old.geJuName.contains("正官格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG_ZHONG_BAI &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_GUAN)
    }

    // ── 案一百二十七 · 丁巳 己酉 丁亥 丙午（乾，午时）——财官旺·比劫硬扛·当兵之气势——当兵专项第三例（④类） ──
    // 排盘口径：用户附起运年表（戊申 1984 起）→ 1977-09-27 午时（8 岁起运）；另 2037-09-12 同柱、起运年异。
    // **事实：当兵（兵卒）；学习不好（没有印）；没有儿子。**（「命主要是走子水大运，肯定要犯法的」为师举之反事实——本盘无子水大运）
    // 各步大运之吉凶师未断——运层 verdict 为通则映射，不作断言。
    @Test
    fun `案一百二十七 乾 丁巳己酉丁亥丙午 身弱用印比 酉金配亥水俩王得找平衡 午火隔亥不克财 巳亥冲去火存金 没有印就要用劫 亥水还是水 这局没有印用劫 巳火帮金 肯定用神是午火比劫 用神比劫不一定当兵要找气势 财当令财生官旺拿比劫硬扛不成从杀格 不服当兵 兵卒的命学习不好 中间卡个印就不当兵 子水大运犯法 男命官为国家女命官为夫 身衰印做儿没有印没儿子`() {
        val bazi = chart(1977, 9, 27, 12)
        assertTrue(bazi.fullBazi.startsWith("丁巳 己酉 丁亥 丙午"))
        assertTrue("午时 11:00–13:00 皆丙午时", chart(1977, 9, 27, 11).fullBazi.startsWith("丁巳 己酉 丁亥 丙午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阴年乾造逆行：戊申1984 丁未1994 丙午2004 乙巳2014 甲辰2024 癸卯2034 壬寅2044 辛丑2054",
            daYun.yuns.map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("戊申(1984)", "丁未(1994)", "丙午(2004)", "乙巳(2014)", "甲辰(2024)", "癸卯(2034)", "壬寅(2044)", "辛丑(2054)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身弱——身弱用劫（取用走伤官用劫之路；文案整体换为「财官旺·比劫硬扛」）：用神比劫（火）",
            jb.strength == DayStrength.WEAK && !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.SHANG_YONG_JIE &&
                jb.yongShenElement == Element.FIRE)
        assertTrue("肯定用神是午火比劫——巳随金走（巳火当然帮金了），不入用神之位",
            jb.yongShenStars.contains("时支午本气（比肩）") && jb.yongShenStars.none { it.contains("巳") })
        assertTrue("旺衰注：身弱——酉金配亥水俩王（财官旺）；亥巳冲去火存金；午火硬扛不服——不成从杀格",
            jb.strengthBasis.contains("身弱——酉金配亥水俩王") && jb.strengthBasis.contains("亥巳冲去火存金") &&
                jb.strengthBasis.contains("不成从杀格"))
        assertTrue("取用依据：财官旺比劫硬扛当兵／身弱用印比财当令／俩王得找平衡／午火隔亥不克财／巳亥冲去火存金水克火贴着克／没有印就要用劫／亥水还是水／有块糖不按印走／巳酉拱金亥巳去火存金全是财官／肯定用神是午火比劫／要找一股气势／拿比劫硬扛不成从杀格／不服当兵／劫财七杀两相连／兵卒的命／中间卡个印就不当兵／子水大运犯法／男命官为国家女命官为夫",
            jb.quYongBasis.contains("财官旺·比劫硬扛——当兵（案一百二十七") && jb.quYongBasis.contains("身弱用印比") &&
                jb.quYongBasis.contains("丁火生酉月**财当令**") && jb.quYongBasis.contains("酉金配亥水是俩王了") &&
                jb.quYongBasis.contains("得找平衡") && jb.quYongBasis.contains("午火隔着一个亥水能克这个财吗？不行") &&
                jb.quYongBasis.contains("巳亥冲——**去火存金是一方面**") && jb.quYongBasis.contains("水克火贴着克也厉害") &&
                jb.quYongBasis.contains("没有印就要用劫") && jb.quYongBasis.contains("亥中虽藏甲木（算吉神深藏），然**亥水还是水**") &&
                jb.quYongBasis.contains("亥里头有块糖") && jb.quYongBasis.contains("这局没有印，用劫") &&
                jb.quYongBasis.contains("巳酉拱金、亥巳去火存金——全是财官了") && jb.quYongBasis.contains("巳火当然帮金了") &&
                jb.quYongBasis.contains("肯定用神是午火比劫") && jb.quYongBasis.contains("用神比劫不一定就当兵——要找一股气势") &&
                jb.quYongBasis.contains("完全是拿比劫硬扛") && jb.quYongBasis.contains("午火不占月令——若占月令则不是这回事") &&
                jb.quYongBasis.contains("不服，不成从杀格") && jb.quYongBasis.contains("他就当兵") &&
                jb.quYongBasis.contains("劫财七杀两相连，早早离家去戍边") && jb.quYongBasis.contains("非得有这种气势才当兵") &&
                jb.quYongBasis.contains("兵卒的命") && jb.quYongBasis.contains("中间卡个印就不当兵了") &&
                jb.quYongBasis.contains("走子水大运肯定要犯法") && jb.quYongBasis.contains("男命拿官当国家") &&
                jb.quYongBasis.contains("女命拿官当你的丈夫"))
        assertTrue("清浊：档位沿用通则（师未点名清浊）而注「层次不高：兵卒的命」",
            jb.qingZhuo == JinBiaoQingZhuo.QING && jb.qingZhuoBasis.contains("层次不高：兵卒的命（案一百二十七）") &&
                jb.qingZhuoBasis.contains("师未点名清浊"))
        assertTrue("子女：必无儿——身衰印做儿，没有印，没儿子（亥中甲不算有印）",
            jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER &&
                jb.ziNv!!.basis.contains("身衰印做儿，没有印——没儿子") && jb.ziNv!!.basis.contains("亥水还是水——不算有印"))
        assertTrue("学历：学历不高——没有印，学习不好（兵卒之命）",
            jb.xueLi!!.level == cn.xulun.bazi.model.JinBiaoXueLiLevel.BU_GAO &&
                jb.xueLi!!.basis.contains("没有印——学习不好"))
        assertTrue("断语：财官旺·比劫硬扛；当兵（兵卒）；学习不好；没有儿子；子水大运犯法；层次不高——兵卒的命（替「贵命」通句）",
            jb.duanYu.contains("财官旺·比劫硬扛（身弱用劫——当兵之气势）") &&
                jb.duanYu.contains("当兵（兵卒）——财官旺、比劫硬扛的气势") &&
                jb.duanYu.contains("学习不好**（没有印——层次不高）") && jb.duanYu.contains("没有儿子**（身衰印做儿，没有印）") &&
                jb.duanYu.contains("走子水大运肯定要犯法") && jb.duanYu.contains("层次不高——兵卒的命") &&
                !jb.duanYu.contains("贵命，走什么运都不怕") && !jb.duanYu.contains("脑子没问题好学"))
        // 女命：不断当兵（女命拿官当丈夫）
        val jf = JinBiaoCalculator.analyze(bazi, DaYunCalculator.compute(bazi, Gender.FEMALE), Gender.FEMALE)
        assertTrue("女命——不断当兵：男命拿官当国家、女命拿官当你的丈夫（取用同）",
            jf.quYongWay == JinBiaoQuYongWay.SHANG_YONG_JIE && jf.quYongBasis.contains("女命——不断当兵") &&
                jf.quYongBasis.contains("女命拿官当你的丈夫") && !jf.quYongBasis.contains("他就当兵"))
        // 师：「命主要是走子水大运，肯定要犯法的，因为官杀要克他」——合成子水大运验证运注（本盘原无子水大运）；流年不论
        val synDy = DaYunInfo(
            forward = false, qiYunText = "syn", startDate = bazi.birthDateTime,
            yuns = listOf(DaYun(Pillar(HeavenlyStem.GENG, EarthlyBranch.ZI), 8, 1984, emptyList())),
        )
        val jz = JinBiaoCalculator.analyze(bazi, synDy, Gender.MALE)
        assertTrue("子水大运——凶：官杀克比劫，肯定要犯法",
            jz.yuns[0].verdict == JinBiaoVerdict.XIONG && jz.yuns[0].items[1].action.contains("肯定要犯法") &&
                jz.yuns[0].items[1].xiongOverride)
        assertTrue("流年子水（1996 丙子）不套「子水大运」之注",
            jb.yuns[1].years.first { it.year == 1996 }.items.none { it.action.contains("肯定要犯法") })
        // 反事实（师）：「要是亥午中间有个印，我就不是当兵的了」「午火要占月令，还不是这回事」——皆不入此档
        fun syn(mStem: HeavenlyStem, mBranch: EarthlyBranch, hStem: HeavenlyStem) = BaziResult(
            yearPillar = bazi.yearPillar,
            monthPillar = Pillar(mStem, mBranch),
            dayPillar = bazi.dayPillar,
            hourPillar = Pillar(hStem, bazi.hourPillar.branch),
            birthDateTime = LocalDateTime.of(1977, 9, 27, 12, 0),
        )
        assertTrue("反事实：中间卡印（时干换乙）／午占月令（月支换午）——不入「财官旺·比劫硬扛」之档",
            listOf(syn(HeavenlyStem.JI, bazi.monthPillar.branch, HeavenlyStem.YI), syn(HeavenlyStem.BING, EarthlyBranch.WU, HeavenlyStem.BING))
                .all { JinBiaoCalculator.analyze(it, daYun, Gender.MALE).quYongBasis.let { q -> !q.contains("比劫硬扛") } })
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎偏财格成格（相神己「食伤生财」；救应比劫夺财——透食伤化劫或官杀制劫）——与金镖门「身弱用劫、财官旺」相反",
            old.geJuName.contains("偏财格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG)
    }

    // ── 案一百二十八 · 壬申 乙巳 庚寅 壬午（乾，午时）——财生杀旺·全靠比劫扛杀——当兵专项④类之反例（师未断当兵） ──
    // 排盘口径：用户附起运年表（丙午 1999 起）→ 1992-05-14 午时（8 岁起运）；另 1932-05-29 同柱、起运年异。
    // **事实：学习不好（没有印）；没有儿子（目前未反馈）。**
    // 各步大运之吉凶师未断——运层 verdict 为通则映射，不作断言。
    @Test
    fun `案一百二十八 乾 壬申乙巳庚寅壬午 身弱全靠比劫申扛杀 合不合杀无所谓 财生杀旺 一点壬水不但不能克火反而生木助火 食药为忌 申中戊不行 印藏比劫支不可用 这局金水旺就是用劫 没有印不能有儿子 学习不好 一般当兵族那种都是学习不好的 没有儿子目前未反馈`() {
        val bazi = chart(1992, 5, 14, 12)
        assertTrue(bazi.fullBazi.startsWith("壬申 乙巳 庚寅 壬午"))
        assertTrue("午时 11:00–13:00 皆壬午时", chart(1992, 5, 14, 11).fullBazi.startsWith("壬申 乙巳 庚寅 壬午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：丙午1999 丁未2009 戊申2019 己酉2029 庚戌2039 辛亥2049 壬子2059 癸丑2069",
            daYun.yuns.map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("丙午(1999)", "丁未(2009)", "戊申(2019)", "己酉(2029)", "庚戌(2039)", "辛亥(2049)", "壬子(2059)", "癸丑(2069)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身弱——身弱用劫（取用走伤官用劫之路；文案整体换为「财生杀旺·全靠比劫扛杀」）：用神比劫（金）",
            jb.strength == DayStrength.WEAK && !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.SHANG_YONG_JIE &&
                jb.yongShenElement == Element.METAL)
        assertTrue("用神仅年支申本气（比肩）——食（壬壬）为忌不列",
            jb.yongShenStars == listOf("年支申本气（比肩）"))
        assertTrue("旺衰注：全靠比劫申扛杀——财生杀旺、一点水反助火；合不合杀无所谓",
            jb.strengthBasis.contains("全靠比劫申扛杀") && jb.strengthBasis.contains("财生杀旺") &&
                jb.strengthBasis.contains("合不合杀无所谓"))
        assertTrue("取用依据：财生杀旺全靠比劫扛杀／合不合杀无所谓／一点壬水反助火／食药为忌／申中戊不行／印藏比劫支不可用／这局金水旺就是用劫／没有印不能有儿子／学习不好／一般当兵族那种都是学习不好的／反事实寅巳换位层次高",
            jb.quYongBasis.contains("财生杀旺·全靠比劫扛杀（案一百二十八）") &&
                jb.quYongBasis.contains("合不合杀无所谓的") && jb.quYongBasis.contains("一点壬水不但不能克火") &&
                jb.quYongBasis.contains("反而生木助火") && jb.quYongBasis.contains("食药为忌") &&
                jb.quYongBasis.contains("申中戊不行") && jb.quYongBasis.contains("印藏比劫支不可用") &&
                jb.quYongBasis.contains("这局金水旺，就是用劫的") && jb.quYongBasis.contains("没有印，不能有儿子") &&
                jb.quYongBasis.contains("学习肯定不好") && jb.quYongBasis.contains("一般当兵族那种都是学习不好的") &&
                jb.quYongBasis.contains("**反事实**：寅和巳换一个位置也是木火旺") && jb.quYongBasis.contains("不会层次更低") &&
                jb.quYongBasis.contains("层次会比这个高的"))
        assertTrue("清浊：档位沿用通则（师未点名清浊）而注「全靠比劫扛杀」——满盘浊气（师未断穷）",
            jb.qingZhuo == JinBiaoQingZhuo.MAN_ZHUO && jb.qingZhuoBasis.contains("全靠比劫扛杀（案一百二十八）") &&
                jb.qingZhuoBasis.contains("师未点名"))
        assertTrue("子女：必无儿——没有印，不能有儿子（目前未反馈）",
            jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER &&
                jb.ziNv!!.basis.contains("没有印——没有儿子") && jb.ziNv!!.basis.contains("不能有儿子") &&
                jb.ziNv!!.basis.contains("目前未反馈"))
        assertTrue("学历：学历不高——没有印，学习不好",
            jb.xueLi!!.level == cn.xulun.bazi.model.JinBiaoXueLiLevel.BU_GAO &&
                jb.xueLi!!.basis.contains("没有印——学习不好"))
        assertTrue("断语：财生杀旺·全靠比劫扛杀；学习不好；没有儿子；替「贵命」通句；替「差命穷命」通句",
            jb.duanYu.contains("财生杀旺·全靠比劫扛杀（身弱用劫——壬水反助火）") &&
                jb.duanYu.contains("学习不好**（没有印——一般当兵族那种都是学习不好的）") &&
                jb.duanYu.contains("没有儿子**（没有印，不能有儿子——目前未反馈）") &&
                !jb.duanYu.contains("贵命，走什么运都不怕") && !jb.duanYu.contains("差命穷命，走什么运也好不了") &&
                jb.duanYu.contains("全靠比劫扛杀之命") && jb.duanYu.contains("师未断穷"))
        // 反事实（师）：「寅和巳换一个位置也是木火旺——不会层次更低，层次会比这个高的」——合成盘不入此档（财党杀攻身）
        val swap = BaziResult(
            yearPillar = bazi.yearPillar,
            monthPillar = Pillar(HeavenlyStem.YI, EarthlyBranch.YIN),
            dayPillar = bazi.dayPillar,
            hourPillar = bazi.hourPillar,
            birthDateTime = LocalDateTime.of(1992, 5, 14, 12, 0),
        )
        val js = JinBiaoCalculator.analyze(swap, daYun, Gender.MALE)
        assertTrue("反事实：寅巳换位——不入「全靠比劫扛杀」之档（财党杀攻身）",
            js.quYongWay == JinBiaoQuYongWay.GONG_SHEN && !js.quYongBasis.contains("全靠比劫扛杀"))
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎七杀格成中有败（相神年干壬「食神制杀」；败：相神壬坐支申被冲）——与金镖门「身弱用劫、全靠比劫扛杀」取用不同",
            old.geJuName.contains("七杀格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG_ZHONG_BAI &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.QI_SHA)
    }

    // ── 案一百二十九 · 甲辰 辛未 丙戌 甲午（坤，午时）——火土伤官生财·燥土夺财·忌神深藏——兄弟章开讲（首例） ──
    // 排盘口径：用户附起运年表（庚午 2029 起）→ 2024-07-21 午时（6 岁起运）；另 2084-07-06 同柱、起运年异。
    // **师断（皆未验之断）：出身好（父亲不错）、有钱而得财不大；必有兄弟——死兄弟加离婚；病在火旺（忌神入五脏）；
    //   乙丑年结婚又离婚；己巳戊辰运发财、丁卯运一无所有；生不出来儿子。** 学历师未断。
    @Test
    fun `案一百二十九 坤 甲辰辛未丙戌甲午 用财辛金火土伤官生财格 出身好父亲不错 火燥有人要跟她分财 比劫忌神深藏成养虎之患 兄弟章比劫为兄弟不可刻舟求剑 与劫财扯上关系的喜用论兄弟兼论夫 食伤旺必有兄弟 死兄弟加离婚 病在火旺忌神入五脏唯修心 己巳戊辰运发财 丁卯运非常差一无所有 乙丑年结婚又离婚 身旺财为子有甲木无秀生不出来儿子`() {
        val bazi = chart(2024, 7, 21, 12)
        assertTrue(bazi.fullBazi.startsWith("甲辰 辛未 丙戌 甲午"))
        assertTrue("午时 11:00–13:00 皆甲午时", chart(2024, 7, 21, 11).fullBazi.startsWith("甲辰 辛未 丙戌 甲午"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue("阳年坤造顺行：庚午2029 己巳2039 戊辰2049 丁卯2059 丙寅2069 乙丑2079 甲子2089 癸亥2099",
            daYun.yuns.map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("庚午(2029)", "己巳(2039)", "戊辰(2049)", "丁卯(2059)", "丙寅(2069)", "乙丑(2079)", "甲子(2089)", "癸亥(2099)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("身旺——火土伤官生财格（取用走身旺食伤生财·用财星；先于身弱「伤官配印」——甲甲两印为忌不为用）：用神财（金）",
            jb.strength == DayStrength.STRONG && !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.SHI_CAI_YONG_CAI &&
                jb.yongShenElement == Element.METAL)
        assertTrue("用神之位仅财辛（月干、戌中）——印（甲甲）为忌不列",
            jb.yongShenStars == listOf("月干辛（正财）", "日支戌中辛（正财）"))
        assertTrue("旺衰注：身旺——火土伤官生财格（旺衰之理师未展开）",
            jb.strengthBasis.contains("身旺——火土伤官生财格") && jb.strengthBasis.contains("旺衰之理师未展开"))
        assertTrue("取用依据：火土伤官生财燥土夺财忌神深藏／用财辛金／出身好／有人要跟她分财／兄弟章——十神取象不可刻舟求剑、官杀是兄弟、食伤也是兄弟、与劫财扯上关系的喜用论兄弟兼论夫／必有兄弟／死兄弟加离婚／病在火旺、忌神入五脏、唯修心",
            jb.quYongBasis.contains("火土伤官生财·燥土夺财·忌神深藏（案一百二十九）") && jb.quYongBasis.contains("用财辛金") &&
                jb.quYongBasis.contains("火土伤官生财格") && jb.quYongBasis.contains("父亲不错，命主比一般人出身都强") &&
                jb.quYongBasis.contains("火燥，实际上是有人要跟她分财") && jb.quYongBasis.contains("未戌燥土中藏火比劫") &&
                jb.quYongBasis.contains("成养虎之患") && jb.quYongBasis.contains("甲甲木印") &&
                jb.quYongBasis.contains("比劫为兄弟姐妹＝官杀为丈夫＝财为妻子＝财为父亲＝食伤为孩子") &&
                jb.quYongBasis.contains("十神取象不可刻舟求剑") && jb.quYongBasis.contains("劫刃肆逞") &&
                jb.quYongBasis.contains("官杀是兄弟") && jb.quYongBasis.contains("食伤也是兄弟") &&
                jb.quYongBasis.contains("必须要与劫财扯上关系") &&
                jb.quYongBasis.contains("与劫财扯上关系的喜用，一定可以用这个喜用来论断兄弟") &&
                jb.quYongBasis.contains("只代表夫") && jb.quYongBasis.contains("它跟比劫扯上关系了") &&
                jb.quYongBasis.contains("说明她必有兄弟") && jb.quYongBasis.contains("她就得死兄弟") &&
                jb.quYongBasis.contains("她是死兄弟加离婚的命") && jb.quYongBasis.contains("病在心") &&
                jb.quYongBasis.contains("忌神入五脏") && jb.quYongBasis.contains("唯一能治的就是修心"))
        assertTrue("清浊：档位沿用通则（师未点名清浊）而注「比劫忌神深藏，成养虎之患」",
            jb.qingZhuo == JinBiaoQingZhuo.BAN_QING && jb.qingZhuoBasis.contains("比劫忌神深藏，成养虎之患（案一百二十九）") &&
                jb.qingZhuoBasis.contains("师未点名清浊"))
        assertTrue("子女：必无儿——身旺财为子，财在戌有根，然甲木克土、没有丝毫的秀可言（反事实：无甲能生；换丁火能生）",
            jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER && jb.ziNv!!.ziEl == Element.METAL &&
                jb.ziNv!!.basis.contains("身旺财为子——生不出来儿子") && jb.ziNv!!.basis.contains("财在戌有根") &&
                jb.ziNv!!.basis.contains("一个人身旺得有秀") && jb.ziNv!!.basis.contains("没有丝毫的秀可言") &&
                jb.ziNv!!.basis.contains("她就是能生儿子") && jb.ziNv!!.basis.contains("换丁火"))
        assertTrue("学历：师未断——不判", jb.xueLi == null)
        assertTrue("己巳、戊辰——吉：虽未戌燥还有个辰——可以生财、可以发财",
            listOf(1, 2).all { k -> jb.yuns[k].verdict == JinBiaoVerdict.JI && jb.yuns[k].items.all { it.favorOverride && it.action.contains("可以生财、可以发财") } })
        assertTrue("丁卯——凶（非常差）：忌神深藏之虎出来——破财、离婚、死兄弟，一无所有",
            jb.yuns[3].verdict == JinBiaoVerdict.XIONG && jb.yuns[3].items[0].action.contains("非常差") &&
                jb.yuns[3].items.all { it.action.contains("一无所有") && it.xiongOverride })
        assertTrue("丙寅（比劫干坐印支——与丁卯同构）：仅注「师未断此运」，不改判",
            jb.yuns[4].items[0].action.contains("师未断此运") && !jb.yuns[4].items[0].xiongOverride)
        val ln2045 = jb.yuns[1].years.first { it.year == 2045 }
        assertTrue("乙丑年（2045）——结婚：财见根，没有拦截的就结了（结婚又离婚）",
            ln2045.pillarName == "乙丑" && ln2045.items[0].action.contains("乙丑年结婚") && ln2045.items[0].action.contains("结婚又离婚"))
        val ln2046 = jb.yuns[1].years.first { it.year == 2046 }
        assertTrue("流年见比劫（丙寅、丁卯）——凶：忌神比劫露出来，她就得死兄弟（同时克夫）",
            ln2046.verdict == JinBiaoVerdict.XIONG && ln2046.items[0].action.contains("她就得死兄弟") &&
                jb.yuns[1].years.first { it.year == 2047 }.verdict == JinBiaoVerdict.XIONG)
        assertTrue("断语：火土伤官生财；出身好；必有兄弟；死兄弟加离婚；病在火旺；生不出来儿子；替「普通人之命」通句",
            jb.duanYu.contains("火土伤官生财（身旺用财——燥土夺财·忌神深藏）") && jb.duanYu.contains("出身好（父亲不错") &&
                jb.duanYu.contains("必有兄弟") && jb.duanYu.contains("死兄弟加离婚") && jb.duanYu.contains("病在火旺") &&
                jb.duanYu.contains("生不出来儿子") && jb.duanYu.contains("比劫忌神深藏成养虎之患") &&
                !jb.duanYu.contains("普通人之命：多成多败"))
        // 反事实（师）：「没有甲木，她当然能生儿子」「换丁火当然能生了儿子了——丁火能泄甲木，丁火也能生这个土」
        //   ——皆不入「火土伤官生财·燥土夺财」之档（去甲合成盘之子女通则仍判无儿——师曰能生，未动，待案例）
        fun syn(yStem: HeavenlyStem, mStem: HeavenlyStem, hStem: HeavenlyStem) = BaziResult(
            yearPillar = Pillar(yStem, bazi.yearPillar.branch),
            monthPillar = Pillar(mStem, bazi.monthPillar.branch),
            dayPillar = bazi.dayPillar,
            hourPillar = Pillar(hStem, bazi.hourPillar.branch),
            birthDateTime = LocalDateTime.of(2024, 7, 21, 12, 0),
        )
        val jQuJia = JinBiaoCalculator.analyze(syn(HeavenlyStem.WU, bazi.monthPillar.stem, HeavenlyStem.GENG), daYun, Gender.FEMALE)
        val jHuanDing = JinBiaoCalculator.analyze(syn(bazi.yearPillar.stem, HeavenlyStem.DING, bazi.hourPillar.stem), daYun, Gender.FEMALE)
        assertTrue("反事实：去甲（年时干换戊庚）／辛换丁——不入此档",
            !jQuJia.quYongBasis.contains("火土伤官生财·燥土夺财") && !jHuanDing.quYongBasis.contains("火土伤官生财·燥土夺财"))
        assertTrue("反事实：辛换丁——身旺泄秀之路，子女判有儿（师：「当然能生了儿子了」）",
            jHuanDing.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_YOU_ER)
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎伤官格成格（相神月干辛「伤官生财」）——取用与师断同向（旺衰判身弱为异）",
            old.geJuName.contains("伤官格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.SHANG_GUAN &&
                old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.ZHENG_CAI)
    }

    // ── 案一百三十 · 丙辰 甲午 丙申 丁酉（乾，酉时）——案七十四复看·劫刃肆逞·食伤生财——兄弟章男命次例 ──
    // 排盘口径：同案七十四（1976-06-13 酉时；乙未 1984 起，9 岁起运）；用户未附起运年表——另 1916-06-28 同柱、起运年异。
    // **师断：食伤生财，比劫争财有点过；劫刃肆逞都有兄弟（申酉金财没被克绝尽）；去申／去酉辰则没有兄弟；
    //   没儿子（比劫争财太狠——身体有缺陷：肾水不足、肝肾都有毛病；中医调理找对大夫能调出来，但纵有不如无）。**
    @Test
    fun `案一百三十 乾 丙辰甲午丙申丁酉复看 食伤生财比劫争财有点过 劫刃肆逞都有兄弟 申酉金财没被克绝尽 去申去酉辰没有兄弟 辰收火之烈 比劫见财没官就没儿子是言传还有意会 比劫争财太过身体有缺陷 心火旺肝肾都有毛病肾水不足 辰挺干 中医调理纵有不如无 这局一般就是没有儿子的`() {
        val bazi = chart(1976, 6, 13, 18)
        assertTrue(bazi.fullBazi.startsWith("丙辰 甲午 丙申 丁酉"))
        assertTrue("酉时 17:00–19:00 皆丁酉时", chart(1976, 6, 13, 17).fullBazi.startsWith("丙辰 甲午 丙申 丁酉"))
        val daYun = DaYunCalculator.compute(bazi, Gender.MALE)
        assertTrue("阳年乾造顺行：乙未1984 丙申1994 丁酉2004 戊戌2014 己亥2024 庚子2034 辛丑2044 壬寅2054",
            daYun.yuns.map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("乙未(1984)", "丙申(1994)", "丁酉(2004)", "戊戌(2014)", "己亥(2024)", "庚子(2034)", "辛丑(2044)", "壬寅(2054)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.MALE)
        assertTrue("身强——身旺食伤生财·用财星（先于身旺通则：文案整体换为「劫刃肆逞·食伤生财」）：用神财（金）",
            jb.strength == DayStrength.STRONG && !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.SHI_CAI_YONG_CAI &&
                jb.yongShenElement == Element.METAL)
        assertTrue("旺衰注：劫刃肆逞——羊刃当令、印生刃、飞刃透干",
            jb.strengthBasis.contains("劫刃肆逞——羊刃当令、印生刃、飞刃透干"))
        assertTrue("取用依据：食伤生财比劫争财有点过／劫刃肆逞都有兄弟——申酉金财没被克绝尽／去申去酉辰没有兄弟／辰收火之烈／言传与意会／身体有缺陷／心火旺肝肾都有毛病肾水不足／辰挺干／中医调理纵有不如无",
            jb.quYongBasis.contains("劫刃肆逞·食伤生财·比劫争财有点过（案一百三十＝案七十四复看）") &&
                jb.quYongBasis.contains("食伤生财，比劫争财有点过") && jb.quYongBasis.contains("这个劫刃肆逞都有兄弟") &&
                jb.quYongBasis.contains("是因为申酉金财没被克绝尽") && jb.quYongBasis.contains("把申去了——就没有兄弟了") &&
                jb.quYongBasis.contains("供不供水，辰都收火之烈") && jb.quYongBasis.contains("再把酉还有辰都去了") &&
                jb.quYongBasis.contains("午火克申金") && jb.quYongBasis.contains("纵然这个申金里边带水") &&
                jb.quYongBasis.contains("辰收火之烈") && jb.quYongBasis.contains("是言传，还有意会") &&
                jb.quYongBasis.contains("只可意会不可言传") && jb.quYongBasis.contains("一般他身体都有缺陷了") &&
                jb.quYongBasis.contains("心火旺，肝一定也有问题") && jb.quYongBasis.contains("辰滋不了水") &&
                jb.quYongBasis.contains("肺金给克了，就不能下生肾水") && jb.quYongBasis.contains("肾水不足，肝肾都有毛病") &&
                jb.quYongBasis.contains("反正挺干的") && jb.quYongBasis.contains("找对大夫能给你调出来") &&
                jb.quYongBasis.contains("但纵有不如无") && jb.quYongBasis.contains("这局一般就是没有儿子的") &&
                // 既有缺陷之修：案五十五「水木运发大财／土金旺运则破／申酉戌西方比劫之地」硬编码文案不再串入本案
                !jb.quYongBasis.contains("北方坎、东方震") && !jb.quYongBasis.contains("西方比劫之地"))
        assertTrue("清浊：档位沿用通则（师未点名清浊）而注「比劫争财有点过」",
            jb.qingZhuo == JinBiaoQingZhuo.BAN_QING && jb.qingZhuoBasis.contains("比劫争财有点过（案一百三十）") &&
                jb.qingZhuoBasis.contains("师未点名清浊"))
        assertTrue("子女：羊刃肆逞必无儿（案七十四）＋复看续注——比劫争财太狠身体有缺陷、中医调理纵有不如无",
            jb.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER &&
                jb.ziNv!!.basis.contains("羊刃肆逞") && jb.ziNv!!.basis.contains("复看（案一百三十）") &&
                jb.ziNv!!.basis.contains("肾水不足") && jb.ziNv!!.basis.contains("但纵有不如无"))
        assertTrue("断语：劫刃肆逞·食伤生财；有兄弟；没有儿子；替「普通人之命」通句",
            jb.duanYu.contains("劫刃肆逞·食伤生财（身旺用财——比劫争财有点过）") && jb.duanYu.contains("有兄弟**（申酉金财没被克绝尽）") &&
                jb.duanYu.contains("这局一般就是没有儿子的") && jb.duanYu.contains("比劫争财有点过**（劫刃肆逞") &&
                !jb.duanYu.contains("普通人之命：多成多败"))
        // 反事实（师）：「把申金去了……就没有兄弟了」「把酉金还有辰都去了……也一样没有」——皆不入此档（子女仍羊刃肆逞必无儿）
        val quShen = BaziResult(
            yearPillar = bazi.yearPillar, monthPillar = bazi.monthPillar,
            dayPillar = Pillar(bazi.dayPillar.stem, EarthlyBranch.WU), hourPillar = bazi.hourPillar,
            birthDateTime = LocalDateTime.of(1976, 6, 13, 18, 0),
        )
        val quYouChen = BaziResult(
            yearPillar = Pillar(bazi.yearPillar.stem, EarthlyBranch.WU), monthPillar = bazi.monthPillar,
            dayPillar = bazi.dayPillar, hourPillar = Pillar(bazi.hourPillar.stem, EarthlyBranch.WU),
            birthDateTime = LocalDateTime.of(1976, 6, 13, 18, 0),
        )
        assertTrue("反事实：去申（日支换午）／去酉辰（年时支换午）——不入「劫刃肆逞都有兄弟」之档",
            listOf(quShen, quYouChen).all {
                JinBiaoCalculator.analyze(it, daYun, Gender.MALE).let { r ->
                    !r.quYongBasis.contains("劫刃肆逞都有兄弟") &&
                        r.ziNv!!.qingKuang == cn.xulun.bazi.model.JinBiaoZiNvQingKuang.BI_WU_ER
                }
            })
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎阳刃格成中有败（相神甲「财印辅官杀」；败：阳刃无官杀制伏）——「无官制刃」与师断同向",
            old.geJuName.contains("阳刃格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.CHENG_ZHONG_BAI &&
                old.yongShen?.tenGod == cn.xulun.bazi.model.TenGod.JIE_CAI &&
                old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.PIAN_YIN)
    }

    // ── 案一百三十一 · 庚戌 庚辰 辛巳 辛卯（坤，卯时）——劫争财严重·兄弟章女命次例（有兄弟，兄弟是残疾） ──
    // 排盘口径：用户附起运年表（己卯 1978 起）→ 1970-05-01 卯时（9 岁起运）；另 2030-04-16 同柱、起运年异。
    // **师断：劫争财严重；有兄弟，兄弟是残疾（过得不好、不和睦）——财是没克尽的；非官杀护财（官管不住）。**
    // 取用师未断（沿用通则「身旺印坏·财星坏印」）；子女、婚姻、各运师未断。
    @Test
    fun `案一百三十一 坤 庚戌庚辰辛巳辛卯 劫争财严重 言传劫争财无兄弟 意会有兄弟的本质 有兄弟兄弟是残疾 官杀护财是表面官管不住 财是没克尽的 拿辰来当兄弟肯定没有兄弟戌把辰砍伐了 生时是卯春天的木力量还是大 卯木克泄交加但是春天的卯木时辰 辰戌冲有关系兄弟过得不好兄弟不和睦 有益思考无益断对`() {
        val bazi = chart(1970, 5, 1, 6)
        assertTrue(bazi.fullBazi.startsWith("庚戌 庚辰 辛巳 辛卯"))
        assertTrue("卯时 05:00–07:00 皆辛卯时", chart(1970, 5, 1, 5).fullBazi.startsWith("庚戌 庚辰 辛巳 辛卯"))
        val daYun = DaYunCalculator.compute(bazi, Gender.FEMALE)
        assertTrue("阳年坤造逆行：己卯1978 戊寅1988 丁丑1998 丙子2008 乙亥2018 甲戌2028 癸酉2038 壬申2048",
            daYun.yuns.map { "${it.pillar.fullName}(${it.startYear})" } ==
                listOf("己卯(1978)", "戊寅(1988)", "丁丑(1998)", "丙子(2008)", "乙亥(2018)", "甲戌(2028)", "癸酉(2038)", "壬申(2048)"))
        val jb = JinBiaoCalculator.analyze(bazi, daYun, Gender.FEMALE)
        assertTrue("身强——身旺印坏·财星坏印（取用师未断——沿用通则）：用神财（木）",
            jb.strength == DayStrength.STRONG && !jb.ruoJi && jb.quYongWay == JinBiaoQuYongWay.HUAI_YIN &&
                jb.yongShenElement == Element.WOOD)
        assertTrue("旺衰注：劫争财严重——比劫成林，财（卯木——春天的木）被盖头克泄交加而没克尽",
            jb.strengthBasis.contains("劫争财严重——比劫成林") && jb.strengthBasis.contains("春天的木"))
        assertTrue("取用依据：通则文案（身旺印坏·财星坏印）仍在＋兄弟章附注——劫争财严重／言传劫争财无兄弟／意会有兄弟的本质／有兄弟兄弟是残疾／官杀护财是表面官管不住／财是没克尽的／拿辰来当兄弟肯定没有兄弟戌把辰砍伐了／生时是卯春天的木／卯木克泄交加但是春天的卯木时辰／辰戌冲有关系兄弟过得不好兄弟不和睦／有益思考无益断对",
            jb.quYongBasis.contains("身旺印坏") && jb.quYongBasis.contains("财星坏印") &&
                jb.quYongBasis.contains("劫争财严重·兄弟章（女命次例）（案一百三十一）") &&
                jb.quYongBasis.contains("——劫争财无兄弟") && jb.quYongBasis.contains("有兄弟的本质是什么") &&
                jb.quYongBasis.contains("有兄弟，兄弟是残疾") && jb.quYongBasis.contains("搞客观事实，不要牵强附会") &&
                jb.quYongBasis.contains("根本就管不住") && jb.quYongBasis.contains("财是没克尽的") &&
                jb.quYongBasis.contains("拿辰（中藏木）来当兄弟，肯定是没有兄弟的，因为戌把辰砍伐了") &&
                jb.quYongBasis.contains("生时就是卯时，春天的木") && jb.quYongBasis.contains("卯的力量还是大的") &&
                jb.quYongBasis.contains("卯木是克泄交加没错") && jb.quYongBasis.contains("春天的卯木时辰") &&
                jb.quYongBasis.contains("戌辰冲绝对有关系") && jb.quYongBasis.contains("她兄弟肯定过得不好") &&
                jb.quYongBasis.contains("而且兄弟也不和睦") && jb.quYongBasis.contains("有益思考无益断对"))
        assertTrue("清浊：档位沿用通则（师未点名清浊）而注「劫争财严重」",
            jb.qingZhuoBasis.contains("劫争财严重（案一百三十一）") && jb.qingZhuoBasis.contains("师未点名清浊"))
        assertTrue("断语：劫争财严重——有兄弟，兄弟是残疾；兄弟过得不好、不和睦",
            jb.duanYu.contains("劫争财严重——有兄弟，兄弟是残疾") && jb.duanYu.contains("兄弟过得不好、兄弟不和睦"))
        // 对勘：财不被盖头（时干换癸）／时支非财（时柱换辛酉）——不入此档
        val gaiTouQu = BaziResult(
            yearPillar = bazi.yearPillar, monthPillar = bazi.monthPillar, dayPillar = bazi.dayPillar,
            hourPillar = Pillar(HeavenlyStem.GUI, EarthlyBranch.MAO), birthDateTime = LocalDateTime.of(1970, 5, 1, 6, 0),
        )
        val shiZhiYou = BaziResult(
            yearPillar = bazi.yearPillar, monthPillar = bazi.monthPillar, dayPillar = bazi.dayPillar,
            hourPillar = Pillar(HeavenlyStem.XIN, EarthlyBranch.YOU), birthDateTime = LocalDateTime.of(1970, 5, 1, 6, 0),
        )
        assertTrue("对勘：财不被盖头（时干换癸）／时支非财（时柱换辛酉）——不入「劫争财严重」之档",
            listOf(gaiTouQu, shiZhiYou).all {
                JinBiaoCalculator.analyze(it, daYun, Gender.FEMALE).quYongBasis.let { q -> !q.contains("劫争财严重·兄弟章") }
            })
        val old = cn.xulun.bazi.core.YongShenCalculator.analyze(bazi)
        assertTrue("老引擎正印格败（相神年干庚「比劫护印」；败：相神庚坐支戌被冲）——另判土金毓秀格",
            old.geJuName.contains("正印格") && old.chengBai == cn.xulun.bazi.model.GeJuChengBai.BAI &&
                old.xiangShen?.tenGod == cn.xulun.bazi.model.TenGod.JIE_CAI)
    }

    // ── 回归（2026-12-25）：案一百二十一之式而**地支无印之支**——庚寅 癸未 甲寅 庚午（乾，1950-07-18 午时；云博讲义第十章四节·一例四之盘）──
    // 身旺用官、财当令、食伤之支合财支（午未）、印透干（癸）而地支无水：qingFen121Basis 原径取「印之支」之 first，
    // 无则抛 NoSuchElementException（界面无兜底即崩）。今改述比劫通根；有印之支者文辞不变（案一百二十一 己亥 丁卯 庚申 庚辰——辰生金仍在）。
    @Test
    fun `回归 案一百二十一之式 印透干而无印之支 庚寅癸未甲寅庚午 不崩 改述比劫通根`() {
        val bazi = chart(1950, 7, 18, 11)
        assertEquals("庚寅 癸未 甲寅 庚午", bazi.fullBazi)
        val jb = JinBiaoCalculator.analyze(bazi, null, Gender.MALE)
        assertTrue("身强——身旺官弱·财滋弱杀：用神杀（金）",
            jb.strength == DayStrength.STRONG && jb.quYongWay == JinBiaoQuYongWay.PEI_CAI && jb.yongShenElement == Element.METAL)
        assertTrue("取用依据：案一百二十一之附注仍在；地支无水——改述「木通根寅寅」，不再取印之支",
            jb.quYongBasis.contains("身旺用官·平衡与情份（案一百二十一）") &&
                jb.quYongBasis.contains("午生未、未当令——土肯定旺；木通根寅寅——木肯定旺") &&
                !jb.quYongBasis.contains("水生木——木肯定旺"))
        assertTrue("癸水可以护卫庚金——闲神护卫之文仍在", jb.quYongBasis.contains("癸水可以护卫庚金") && jb.duanYu.contains("走什么都不怕，一生平安"))
        // 有印之支者文辞不变：案一百二十一（己亥 丁卯 庚申 庚辰）——亥生卯、辰生金
        val duiZhao = JinBiaoCalculator.analyze(chart(2019, 3, 24, 8), null, Gender.MALE)
        // （案一百二十一为庚申日、庚辰时——「一个专旺的、一个是魁罡」之括注在「辰生金」与「金肯定旺」之间）
        assertTrue(
            "案一百二十一：亥生卯、卯当令——木肯定旺；辰生金（魁罡括注）——金肯定旺",
            duiZhao.quYongBasis.contains("亥生卯、卯当令——木肯定旺；辰生金（庚申、庚辰——一个专旺的、一个是魁罡）——金肯定旺"),
        )
    }
}
