package cn.xulun.bazi

import cn.xulun.bazi.core.YunBoCalculator
import cn.xulun.bazi.model.BaziResult
import cn.xulun.bazi.model.DaYun
import cn.xulun.bazi.model.DaYunInfo
import cn.xulun.bazi.model.EarthlyBranch
import cn.xulun.bazi.model.Element
import cn.xulun.bazi.model.HeavenlyStem
import cn.xulun.bazi.model.LiuNian
import cn.xulun.bazi.model.Pillar
import cn.xulun.bazi.model.TenGod
import cn.xulun.bazi.model.WangXiang
import cn.xulun.bazi.model.WuJi
import cn.xulun.bazi.model.YinYang
import cn.xulun.bazi.model.YunBoGanXing
import cn.xulun.bazi.model.YunBoResult
import cn.xulun.bazi.model.YunBoShiHengType
import cn.xulun.bazi.model.YunBoShiShenLei
import cn.xulun.bazi.model.YunBoYinYangTai
import cn.xulun.bazi.model.YunBoYunShi
import cn.xulun.bazi.model.branchHiddenStems
import cn.xulun.bazi.model.tenGodOfStem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

/**
 * 云博道家八字 · 基础规则锚定（.yunbo-reference.md 第一章 阴阳五行、第二章 天干地支·十天干）。
 * 带有事实的案例锚定见 YunBoAnLiTest。
 */
class YunBoCalculatorTest {

    private val birth: LocalDateTime = LocalDateTime.of(1984, 2, 15, 12, 0)

    private fun pillar(name: String): Pillar = Pillar(
        stem = HeavenlyStem.entries.first { it.chinese == name.substring(0, 1) },
        branch = EarthlyBranch.entries.first { it.chinese == name.substring(1, 2) },
    )

    /** 合成盘（四柱各以干支名给定，不拘历法） */
    private fun chart(vararg names: String): BaziResult = BaziResult(
        yearPillar = pillar(names[0]),
        monthPillar = pillar(names[1]),
        dayPillar = pillar(names[2]),
        hourPillar = pillar(names[3]),
        birthDateTime = birth,
    )

    /** 年干、月干定为 [a]、[b]（各配同阴阳之支），日时固定壬子、癸亥——以测相邻二干之作用 */
    private fun pairChart(a: String, b: String): BaziResult {
        fun ganZhi(name: String) = Pillar(
            stem = HeavenlyStem.entries.first { it.chinese == name },
            branch = EarthlyBranch.entries[HeavenlyStem.entries.first { it.chinese == name }.ordinal],
        )
        return BaziResult(ganZhi(a), ganZhi(b), pillar("壬子"), pillar("癸亥"), birth)
    }

    private fun daYun(vararg names: String): DaYunInfo = DaYunInfo(
        forward = true,
        qiYunText = "",
        startDate = birth,
        yuns = names.mapIndexed { i, n ->
            DaYun(pillar = pillar(n), startAge = 3 + i * 10, startYear = 1986 + i * 10, liuNian = emptyList())
        },
    )

    /** 一步大运，十年流年按公历年取干支 */
    private fun daYunAt(name: String, startYear: Int): DaYunInfo = DaYunInfo(
        forward = true,
        qiYunText = "",
        startDate = birth,
        yuns = listOf(
            DaYun(
                pillar = pillar(name),
                startAge = 1,
                startYear = startYear,
                liuNian = (startYear until startYear + 10).map { LiuNian(year = it, pillar = Pillar.fromCycleIndex(it - 4)) },
            ),
        ),
    )

    private fun YunBoResult.phrases() = wuXing.shiHeng.map { it.type.chinese + "·" + it.phrase }

    // ── 第二章 · 十天干 ──

    @Test
    fun `阳干甲丙戊庚壬 十干五行属五方 与讲义相符`() {
        assertEquals("阳干：甲、丙、戊、庚、壬", "甲丙戊庚壬", HeavenlyStem.entries.filter { it.yang }.joinToString("") { it.chinese })
        assertEquals("甲乙为东方木…壬癸为北方水", "木木火火土土金金水水", HeavenlyStem.entries.joinToString("") { it.element.chinese })
        val fang = mapOf(Element.WOOD to "东方", Element.FIRE to "南方", Element.EARTH to "中央", Element.METAL to "西方", Element.WATER to "北方")
        HeavenlyStem.entries.forEach { s ->
            val g = YunBoCalculator.GAN_XING.getValue(s)
            assertEquals("甲为阳木、乙为阴木之类", if (s.yang) YinYang.YANG else YinYang.YIN, g.yinYang)
            assertEquals(s.element, g.element)
            assertEquals(fang.getValue(s.element), g.fangWei)
        }
    }

    @Test
    fun `十天干之性 名与性皆录讲义原文`() {
        assertEquals(
            listOf("大林之木", "花卉之木", "太阳之火", "灯光之火", "城恒之土", "田园只土", "刀剑之金", "首饰之金", "江河之水", "雨露之水"),
            HeavenlyStem.entries.map { YunBoCalculator.GAN_XING.getValue(it).name },
        )
        assertEquals("有参天之势，其性质坚硬，栋梁之材", YunBoCalculator.GAN_XING.getValue(HeavenlyStem.JIA).nature)
        assertEquals("有娇艳大地之美，其性柔质软，情满人间", YunBoCalculator.GAN_XING.getValue(HeavenlyStem.YI).nature)
        assertEquals("有光明天地之功，其性猛烈，欺霜傲雪，普照万物", YunBoCalculator.GAN_XING.getValue(HeavenlyStem.BING).nature)
        assertEquals("有照千家万户之功，其性柔弱", YunBoCalculator.GAN_XING.getValue(HeavenlyStem.DING).nature)
        assertEquals("为万物之司命，其性高昂，质硬而向阳，生育万物", YunBoCalculator.GAN_XING.getValue(HeavenlyStem.WU).nature)
        assertEquals("有培木止水之能，其性湿质软，低洼向阴，造福人间", YunBoCalculator.GAN_XING.getValue(HeavenlyStem.JI).nature)
        assertEquals("有刚健肃杀之力，其性刚质硬", YunBoCalculator.GAN_XING.getValue(HeavenlyStem.GENG).nature)
        assertEquals("有镶嵌装饰之用，其性柔软质润", YunBoCalculator.GAN_XING.getValue(HeavenlyStem.XIN).nature)
        assertEquals("周流而不息，其性猛烈，奔流向前", YunBoCalculator.GAN_XING.getValue(HeavenlyStem.REN).nature)
        assertEquals("资生万物，其性温制柔", YunBoCalculator.GAN_XING.getValue(HeavenlyStem.GUI).nature)
    }

    @Test
    fun `六十甲子 阳干必配阳支 干支同阴阳`() {
        (0..59).forEach { i ->
            val p = Pillar.fromCycleIndex(i)
            assertEquals("${p.fullName}", p.stem.yang, p.branch.ordinal % 2 == 0)
        }
    }

    // ── 第一章第二节 · 旺相休囚死 ──

    @Test
    fun `月令分季 寅卯春 巳午夏 申酉秋 亥子冬 辰戌丑未四季`() {
        listOf(EarthlyBranch.YIN, EarthlyBranch.MAO).forEach { assertEquals(WuJi.CHUN, YunBoCalculator.wuJiOf(it)) }
        listOf(EarthlyBranch.SI, EarthlyBranch.WU).forEach { assertEquals(WuJi.XIA, YunBoCalculator.wuJiOf(it)) }
        listOf(EarthlyBranch.SHEN, EarthlyBranch.YOU).forEach { assertEquals(WuJi.QIU, YunBoCalculator.wuJiOf(it)) }
        listOf(EarthlyBranch.HAI, EarthlyBranch.ZI).forEach { assertEquals(WuJi.DONG, YunBoCalculator.wuJiOf(it)) }
        listOf(EarthlyBranch.CHEN, EarthlyBranch.XU, EarthlyBranch.CHOU, EarthlyBranch.WEI).forEach {
            assertEquals(WuJi.SI_JI, YunBoCalculator.wuJiOf(it))
        }
    }

    @Test
    fun `旺相休囚死 十二月令合讲义之表`() {
        // 讲义表（列序：木 火 土 金 水）
        //   春 旺 相 死 囚 休／夏 休 旺 相 死 囚／季 囚 休 旺 相 死／秋 死 囚 休 旺 相／冬 相 死 囚 休 旺
        val table = mapOf(
            WuJi.CHUN to "旺相死囚休",
            WuJi.XIA to "休旺相死囚",
            WuJi.SI_JI to "囚休旺相死",
            WuJi.QIU to "死囚休旺相",
            WuJi.DONG to "相死囚休旺",
        )
        EarthlyBranch.entries.forEach { br ->
            val wuJi = YunBoCalculator.wuJiOf(br)
            val got = Element.entries.joinToString("") { YunBoCalculator.stateOf(it, wuJi.ling).chinese }
            assertEquals("${wuJi.chinese}·月支${br.chinese}", table.getValue(wuJi), got)
        }
        // 口诀：当令者旺，今生者相，生令者休，克令者囚，令克者死
        assertEquals(WangXiang.WANG, YunBoCalculator.stateOf(Element.METAL, Element.METAL))
        assertEquals(WangXiang.XIANG, YunBoCalculator.stateOf(Element.WATER, Element.METAL))
        assertEquals(WangXiang.XIU, YunBoCalculator.stateOf(Element.EARTH, Element.METAL))
        assertEquals(WangXiang.QIU, YunBoCalculator.stateOf(Element.FIRE, Element.METAL))
        assertEquals(WangXiang.SI, YunBoCalculator.stateOf(Element.WOOD, Element.METAL))
    }

    // ── 第一章第一节 · 阴阳 ──

    @Test
    fun `阴阳态势三档 阳数占比定`() {
        fun tai(yang: Int, total: Int = 8) = YunBoCalculator.taiOf(yang, total)
        assertEquals(YunBoYinYangTai.PING_HENG, tai(4))
        assertEquals(YunBoYinYangTai.YANG_SHENG_YIN_SHUAI, tai(6))
        assertEquals(YunBoYinYangTai.YIN_SHENG_YANG_SHUAI, tai(2))
        assertEquals(YunBoYinYangTai.YANG_JI, tai(8))
        assertEquals(YunBoYinYangTai.YIN_JI, tai(0))
        // 连运干支十字：4:6～6:4 平衡，8:2 以上为极
        assertEquals(YunBoYinYangTai.PING_HENG, tai(6, 10))
        assertEquals(YunBoYinYangTai.PING_HENG, tai(4, 10))
        assertEquals(YunBoYinYangTai.YANG_JI, tai(8, 10))
        assertEquals(YunBoYinYangTai.YIN_JI, tai(2, 10))
    }

    @Test
    fun `纯阳之局 四柱皆阳 阳极生阴 物极必反`() {
        val yy = YunBoCalculator.analyze(chart("甲子", "丙寅", "甲戌", "庚午"), null).yinYang
        assertEquals(8, yy.yang)
        assertEquals(0, yy.yin)
        assertEquals(YunBoYinYangTai.YANG_JI, yy.tai)
        assertTrue(yy.basis, yy.basis.contains("四柱皆阳") && yy.basis.contains("阳占100%"))
        assertTrue(yy.zhuanHua, yy.zhuanHua.startsWith("阳极生阴") && yy.zhuanHua.contains("物极必反"))
        assertTrue(yy.shenTi, yy.shenTi.contains("阳多而阴衰之应：浑身发热、口干舌燥"))
        assertEquals("年干", yy.zi.first().label)
        assertEquals("时支", yy.zi.last().label)
    }

    @Test
    fun `纯阴之局 四柱皆阴 阴极生阳 阴盛阳衰之应`() {
        val yy = YunBoCalculator.analyze(chart("乙丑", "丁卯", "己巳", "辛亥"), null).yinYang
        assertEquals(0, yy.yang)
        assertEquals(8, yy.yin)
        assertEquals(YunBoYinYangTai.YIN_JI, yy.tai)
        assertTrue(yy.zhuanHua, yy.zhuanHua.startsWith("阴极生阳"))
        assertTrue(yy.shenTi, yy.shenTi.contains("阴盛而阳衰之应：四肢无力、浑身发冷、未老先衰"))
    }

    @Test
    fun `阴阳平衡 四阳四阴 无盛衰之应亦无转化之机`() {
        val yy = YunBoCalculator.analyze(chart("甲子", "己巳", "甲子", "己巳"), null).yinYang
        assertEquals(4, yy.yang)
        assertEquals(4, yy.yin)
        assertEquals(YunBoYinYangTai.PING_HENG, yy.tai)
        assertEquals("", yy.shenTi)
        assertEquals("", yy.zhuanHua)
    }

    @Test
    fun `阳盛阴衰 三阳柱一阴柱`() {
        val yy = YunBoCalculator.analyze(chart("甲子", "丙寅", "甲戌", "辛未"), null).yinYang
        assertEquals(YunBoYinYangTai.YANG_SHENG_YIN_SHUAI, yy.tai)
        assertEquals("八字阳6阴2（阳占75%）——阳多于阴，阳盛则阴衰", yy.basis)
        assertTrue(yy.shenTi, yy.shenTi.contains("阳多而阴衰之应"))
        assertEquals("", yy.zhuanHua)
    }

    // ── 第一章第二节 · 五行之数与太过 ──

    @Test
    fun `五行字数 天干与本气地支计 藏干另列 卯月木旺火相土死金囚水休`() {
        val wx = YunBoCalculator.analyze(chart("甲子", "丁卯", "壬寅", "癸卯"), null).wuXing
        assertEquals(WuJi.CHUN, wx.wuJi)
        assertEquals("月令卯·春（木旺）", wx.monthNote)
        assertEquals(
            "当令者旺，今生者相，生令者休，克令者囚，令克者死——落到卯月",
            "木旺（当令者旺），火相（木所生者），水休（生木者），金囚（克木者），土死（木所克者）",
            wx.lingNote,
        )
        val byEl = wx.items.associateBy { it.element }
        assertEquals(listOf("年干甲", "月支卯", "日支寅", "时支卯"), byEl.getValue(Element.WOOD).chars)
        assertEquals(listOf("月干丁"), byEl.getValue(Element.FIRE).chars)
        assertEquals(listOf("年支子", "日干壬", "时干癸"), byEl.getValue(Element.WATER).chars)
        assertEquals(0, byEl.getValue(Element.EARTH).count)
        assertEquals(0, byEl.getValue(Element.METAL).count)
        // 寅所藏丙（火）、戊（土）异于本气——另列不计字数；寅所藏甲同本气不列
        assertEquals(listOf("日支寅藏丙"), byEl.getValue(Element.FIRE).cang)
        assertEquals(listOf("日支寅藏戊"), byEl.getValue(Element.EARTH).cang)
        assertEquals(WangXiang.WANG, byEl.getValue(Element.WOOD).state)
        assertEquals(WangXiang.XIANG, byEl.getValue(Element.FIRE).state)
        assertEquals(WangXiang.SI, byEl.getValue(Element.EARTH).state)
        assertEquals(WangXiang.QIU, byEl.getValue(Element.METAL).state)
        assertEquals(WangXiang.XIU, byEl.getValue(Element.WATER).state)
    }

    @Test
    fun `反生为克 木多火塞 四木一火 木旺不弱于火相`() {
        val r = YunBoCalculator.analyze(chart("甲子", "丁卯", "壬寅", "癸卯"), null)
        assertTrue(r.phrases().toString(), r.wuXing.shiHeng.any { it.type == YunBoShiHengType.FAN_SHENG_KE && it.phrase == "木多火塞" })
    }

    @Test
    fun `反生为克 土多金埋 土旺之月四土一金`() {
        // 戊戌 己未 壬子 庚午：未月土旺——土4字（戊、戌、己、未）、金1字（庚）
        val r = YunBoCalculator.analyze(chart("戊戌", "己未", "壬子", "庚午"), null)
        assertEquals(listOf("反生为克·土多金埋"), r.phrases())
        val detail = r.wuXing.shiHeng.single().detail
        assertTrue(detail, detail.startsWith("土4字·旺，金1字·相——土是生金的，但土太多，反而使金失去应有的作用"))
    }

    @Test
    fun `反生为克之季令门 土虽四倍于金而季令弱者不入`() {
        // 戊戌 己酉 戊子 壬午：酉月金旺土休——土4字、金1字，数虽倍而土之季令弱于金，不为土多金埋
        val r = YunBoCalculator.analyze(chart("戊戌", "己酉", "戊子", "壬午"), null)
        assertEquals(emptyList<String>(), r.phrases())
        val byEl = r.wuXing.items.associateBy { it.element }
        assertEquals(4, byEl.getValue(Element.EARTH).count)
        assertEquals(1, byEl.getValue(Element.METAL).count)
    }

    @Test
    fun `反克 水多土荡 水旺之令七水一土`() {
        val r = YunBoCalculator.analyze(chart("壬子", "壬子", "壬子", "戊子"), null)
        assertTrue(r.phrases().toString(), r.phrases().contains("反克·水多土荡"))
    }

    @Test
    fun `反克之季令门 水六土二而季令弱者不入`() {
        // 壬子 壬辰 癸亥 戊子：辰月土旺水死——水6字、土2字，数虽三倍而水之季令弱于土，不为水多土荡
        val r = YunBoCalculator.analyze(chart("壬子", "壬辰", "癸亥", "戊子"), null)
        assertEquals(6, r.wuXing.items.first { it.element == Element.WATER }.count)
        assertEquals(2, r.wuXing.items.first { it.element == Element.EARTH }.count)
        assertEquals(emptyList<String>(), r.phrases())
    }

    @Test
    fun `反克未及三倍者不入`() {
        // 金镖门案五同盘 己丑 丙子 丁亥 庚子：子月水3字、土2字——未及三倍，不为水多土荡
        val r = YunBoCalculator.analyze(chart("己丑", "丙子", "丁亥", "庚子"), null)
        assertEquals(emptyList<String>(), r.phrases())
    }

    @Test
    fun `亢乘 金旺得火 方成器皿`() {
        // 庚申 辛酉 庚申 辛巳：酉月金旺——金7字、火1字
        val r = YunBoCalculator.analyze(chart("庚申", "辛酉", "庚申", "辛巳"), null)
        val kc = r.wuXing.shiHeng.first { it.type == YunBoShiHengType.KANG_CHENG }
        assertEquals("金旺得火，方成器皿", kc.phrase)
        assertTrue(kc.detail, kc.detail.contains("金当令而7字") && kc.detail.contains("局中有火（1字）制之"))
        // 被克者金七倍于火且金旺不弱于火囚——金多火熄并见
        assertTrue(r.phrases().toString(), r.phrases().contains("反克·金多火熄"))
    }

    @Test
    fun `亢乘 金旺无火 亢极易折`() {
        val r = YunBoCalculator.analyze(chart("庚申", "辛酉", "庚申", "辛未"), null)
        val kc = r.wuXing.shiHeng.first { it.type == YunBoShiHengType.KANG_CHENG }
        assertEquals("金旺无火·亢极易折", kc.phrase)
        assertTrue(kc.detail, kc.detail.contains("局中无火，亢极无制、太过易折"))
    }

    @Test
    fun `亢乘 当令而未满五字者不入 未见太过`() {
        // 庚戌 辛酉 庚寅 癸亥：酉月金旺——金4字未满五
        val r = YunBoCalculator.analyze(chart("庚戌", "辛酉", "庚寅", "癸亥"), null)
        assertEquals(4, r.wuXing.items.first { it.element == Element.METAL }.count)
        assertEquals(WangXiang.WANG, r.wuXing.items.first { it.element == Element.METAL }.state)
        assertEquals(emptyList<String>(), r.phrases())
        assertTrue(r.duanYu, r.duanYu.contains("未见太过（无反生为克、反克、亢乘）"))
    }

    // ── 第二章 · 天干作用 ──

    @Test
    fun `天干相生 同性力大 异性力小 讲义四例`() {
        fun first(a: String, b: String) = YunBoCalculator.analyze(pairChart(a, b), null).ganGuanXi[0].actions
        assertTrue(first("丙", "戊").toString(), first("丙", "戊").any { it.startsWith("丙生戊·力大") })
        assertTrue(first("丁", "戊").toString(), first("丁", "戊").any { it.startsWith("丁生戊·力小") })
        assertTrue(first("丙", "己").toString(), first("丙", "己").any { it.startsWith("丙生己·力小") })
        assertTrue(first("丁", "己").toString(), first("丁", "己").any { it.startsWith("丁生己·力大") })
    }

    @Test
    fun `天干相克 同性力大 异性力小 讲义四例`() {
        fun first(a: String, b: String) = YunBoCalculator.analyze(pairChart(a, b), null).ganGuanXi[0].actions
        assertTrue(first("丙", "庚").toString(), first("丙", "庚").any { it.startsWith("丙克庚·力大") })
        assertTrue(first("丁", "庚").toString(), first("丁", "庚").any { it.startsWith("丁克庚·力小") })
        assertTrue(first("丙", "辛").toString(), first("丙", "辛").any { it.startsWith("丙克辛·力小") })
        assertTrue(first("丁", "辛").toString(), first("丁", "辛").any { it.startsWith("丁克辛·力大") })
    }

    @Test
    fun `天干五合 五组 相邻二干不以化论`() {
        val cases = listOf("甲己" to "土", "乙庚" to "金", "丙辛" to "水", "丁壬" to "木", "戊癸" to "火")
        val heShu = listOf("一六之合", "二七之合", "三八之合", "四九之合", "五十之合")
        cases.forEachIndexed { i, (pair, hua) ->
            val acts = YunBoCalculator.analyze(pairChart(pair.substring(0, 1), pair.substring(1, 2)), null).ganGuanXi[0].actions
            val he = acts.first { it.contains("相合") }
            assertTrue(he, he == "${pair}相合·合化$hua（${heShu[i]}）——命局相邻二干不以化论，相合为互绊")
        }
    }

    @Test
    fun `一干夹于两合之间 两对皆论合互绊`() {
        // 例二同式：丙（年干）辛（月干）丙（日干）——年月、月日两对皆丙辛相合
        val gx = YunBoCalculator.analyze(chart("丙子", "辛丑", "丙申", "戊子"), null).ganGuanXi
        assertTrue(gx[0].actions.toString(), gx[0].actions.contains("丙辛相合·合化水（三八之合）——命局相邻二干不以化论，相合为互绊"))
        assertTrue(gx[1].actions.toString(), gx[1].actions.contains("丙辛相合·合化水（三八之合）——命局相邻二干不以化论，相合为互绊"))
        assertTrue(gx[2].actions.toString(), gx[2].actions.none { it.contains("相合") })
    }

    @Test
    fun `五合正逆皆论 后者在前亦合`() {
        // 己（年干）甲（月干）、壬（年干）丁（月干）——合名以正序出（甲己、丁壬）
        val jiJia = YunBoCalculator.analyze(pairChart("己", "甲"), null).ganGuanXi[0].actions
        assertTrue(jiJia.toString(), jiJia.contains("甲己相合·合化土（一六之合）——命局相邻二干不以化论，相合为互绊"))
        val renDing = YunBoCalculator.analyze(pairChart("壬", "丁"), null).ganGuanXi[0].actions
        assertTrue(renDing.toString(), renDing.contains("丁壬相合·合化木（四九之合）——命局相邻二干不以化论，相合为互绊"))
    }

    @Test
    fun `运干与命局之干五合 不轻言化`() {
        // 原局 甲子 丙寅 壬子 癸卯：运干丁与日干壬合；运干戊与时干癸合；运干庚（合辛）无合
        val base = chart("甲子", "丙寅", "壬子", "癸卯")
        val yuns = YunBoCalculator.analyze(base, daYun("丁卯", "戊辰", "庚午"), null).yuns
        assertEquals("运干丁合命局日干壬（丁壬合化木）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", yuns[0].heNote)
        assertEquals("运干戊合命局时干癸（戊癸合化火）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", yuns[1].heNote)
        assertEquals("", yuns[2].heNote)
        // 运干甲合命局两己——并列
        val liangJi = YunBoCalculator.analyze(chart("甲子", "己巳", "甲子", "己巳"), daYun("甲子"), null).yuns.single()
        assertEquals("运干甲合命局月干己、时干己（甲己合化土）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", liangJi.heNote)
    }

    @Test
    fun `运干流年干与命局之干相冲 例三同式 庚戌运辛未年 辛金冲乙木 乙木减力大`() {
        // 壬午 乙巳 癸未 壬戌：庚戌运（取 1985–1994 十年，含 1991 辛未）——
        // 运干庚合月干乙（庚冲甲，局中无甲，不冲）；辛未流年干辛冲月干乙：木1字、金得运干庚与流年干辛为2字——乙木弱，减力大
        val y = YunBoCalculator.analyze(chart("壬午", "乙巳", "癸未", "壬戌"), daYunAt("庚戌", 1985), null).yuns.single()
        assertEquals("运干庚合命局月干乙（乙庚合化金）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", y.heNote)
        assertEquals("", y.chongNote)
        assertEquals(
            listOf(
                // 丙冲年干壬、时干壬：水3字·囚，火得流年干丙为3字·旺——同数而水季令弱
                "1986丙寅：流年干丙冲命局年干壬、时干壬：丙壬相冲——相冲双方均减力，旺者减力小，弱者减力大（壬之水力弱，减力大）",
                "1987丁卯：流年干丁冲命局日干癸：丁癸相冲——相冲双方均减力，旺者减力小，弱者减力大（癸之水力弱，减力大）",
                "1988戊辰：流年干戊合命局日干癸（戊癸合化火）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化",
                "1990庚午：流年干庚合命局月干乙（乙庚合化金）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化",
                "1991辛未：流年干辛冲命局月干乙：乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大（乙之木力弱，减力大）",
            ),
            y.liuNianNotes,
        )
    }

    @Test
    fun `运干冲命局之干 旺者减力小弱者减力大`() {
        // 乙丑 丁卯 壬寅 癸卯（卯月）：辛未运——运干辛冲年干乙；木4字·旺，金原局无、得运干为1字——辛减力大
        val y = YunBoCalculator.analyze(chart("乙丑", "丁卯", "壬寅", "癸卯"), daYunAt("辛未", 2030), null).yuns.single()
        assertEquals(
            "运干辛冲命局年干乙：乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大（辛之金力弱，减力大）",
            y.chongNote,
        )
    }

    @Test
    fun `五合隔干不论`() {
        // 甲子 丙寅 己巳 癸酉：年干甲与日干己隔月干——不相邻，不论合
        val gx = YunBoCalculator.analyze(chart("甲子", "丙寅", "己巳", "癸酉"), null).ganGuanXi
        assertEquals(listOf("年干—月干", "月干—日干", "日干—时干"), gx.map { it.label })
        assertTrue(gx.toString(), gx.none { g -> g.actions.any { it.contains("相合") } })
    }

    @Test
    fun `天干四冲 甲庚乙辛丙壬丁癸 正逆皆论冲 冲名以干序居首`() {
        fun first(a: String, b: String) = YunBoCalculator.analyze(pairChart(a, b), null).ganGuanXi[0].actions
        assertTrue(first("甲", "庚").toString(), first("甲", "庚").any { it.startsWith("甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大") })
        assertTrue(first("辛", "乙").toString(), first("辛", "乙").any { it.startsWith("乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大") })
        assertTrue(first("丙", "壬").toString(), first("丙", "壬").any { it.startsWith("丙壬相冲——") })
        assertTrue(first("丁", "癸").toString(), first("丁", "癸").any { it.startsWith("丁癸相冲——") })
        // 同性相克而非四冲者（甲戊、戊壬、庚丙、壬甲）不论冲
        listOf("甲" to "戊", "戊" to "壬", "庚" to "丙", "壬" to "甲", "甲" to "己", "戊" to "癸").forEach { (a, b) ->
            assertTrue("$a$b", first(a, b).none { it.contains("相冲") })
        }
    }

    @Test
    fun `相冲孰弱 同数以季令较 字数悬殊以字数较`() {
        // 甲子 庚午 壬子 癸亥（午月）：木1字·休、金1字·死——同数而金季令弱：庚减力大；四冲之对亦为同性之克
        val acts = YunBoCalculator.analyze(pairChart("甲", "庚"), null).ganGuanXi[0].actions
        assertEquals("甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（庚之金力弱，减力大）", acts.first { it.contains("相冲") })
        assertTrue(acts.contains("庚克甲·力大（同性相克力大）"))
        // 甲子 庚申 庚辰 庚午：木1字、金4字——甲减力大
        val duo = YunBoCalculator.analyze(chart("甲子", "庚申", "庚辰", "庚午"), null).ganGuanXi[0].actions
        assertEquals("甲庚相冲——相冲双方均减力，旺者减力小，弱者减力大（甲之木力弱，减力大）", duo.first { it.contains("相冲") })
    }

    @Test
    fun `干被坐支旺化 干生坐支而坐支当令`() {
        // 例三同盘 壬午 乙巳 癸未 壬戌（巳月）：月干乙生月支巳，巳火当令——乙木被巳火旺化
        val notes = YunBoCalculator.analyze(chart("壬午", "乙巳", "癸未", "壬戌"), null).huaNotes
        assertEquals(listOf("月干乙坐月支巳——乙木生巳火，巳火当令旺，乙木被巳火旺化"), notes)
        // 甲午 丁卯 戊申 庚子（卯月）：甲坐午、戊坐申、庚子虽皆干生支，然坐支皆非当令——不注旺化
        assertTrue(YunBoCalculator.analyze(chart("甲午", "丁卯", "戊申", "庚子"), null).huaNotes.isEmpty())
    }

    @Test
    fun `日柱旬空`() {
        assertEquals("日柱癸未属甲戌旬——旬空申酉", YunBoCalculator.analyze(chart("壬午", "乙巳", "癸未", "壬戌"), null).xunKongNote)
        assertEquals("日柱壬寅属甲午旬——旬空辰巳", YunBoCalculator.analyze(chart("甲子", "丁卯", "壬寅", "癸卯"), null).xunKongNote)
        assertEquals("日柱甲子属甲子旬——旬空戌亥", YunBoCalculator.analyze(chart("壬申", "丁未", "甲子", "庚午"), null).xunKongNote)
        assertEquals("日柱甲戌属甲戌旬——旬空申酉", YunBoCalculator.analyze(chart("甲子", "丙寅", "甲戌", "庚午"), null).xunKongNote)
    }

    @Test
    fun `相邻二干比和`() {
        val gx = YunBoCalculator.analyze(chart("甲子", "甲戌", "甲申", "乙丑"), null).ganGuanXi
        assertEquals(listOf("甲甲比和（同属木，无生克合）"), gx[0].actions)
        assertEquals(listOf("甲甲比和（同属木，无生克合）"), gx[1].actions)
        assertEquals(listOf("甲乙比和（同属木，无生克合）"), gx[2].actions)
    }

    @Test
    fun `天干反克 戊己土旺反克甲乙木`() {
        // 戊戌 己未 甲子 庚午：未月土旺——月干己与日干甲相邻，甲木克己土而土5字·旺，反克
        val r = YunBoCalculator.analyze(chart("戊戌", "己未", "甲子", "庚午"), null)
        val act = r.ganGuanXi[1].actions.first { it.contains("克") }
        assertEquals("甲克己，土旺反克甲·力小（异性相克力小）", act)
    }

    // ── 大运（只列事实） ──

    @Test
    fun `大运 运柱入局之阴阳消长与日主旺相 不下吉凶`() {
        val base = chart("甲子", "丙寅", "甲戌", "辛未")   // 原局阳6阴2（阳盛阴衰）
        val yuns = YunBoCalculator.analyze(base, daYun("甲子", "乙丑", "己巳"), null).yuns
        assertEquals(3, yuns.size)

        val yangZhang = yuns[0]
        assertEquals("甲子运", yangZhang.yunName)
        assertEquals("3-12岁", yangZhang.ageRange)
        assertEquals("1986-1995", yangZhang.yearRange)
        assertEquals("运干甲·阳　运支子·阳", yangZhang.ganZhiNote)
        assertEquals(YunBoYunShi.YANG_ZHANG, yangZhang.yunShi)
        assertEquals("原局阳6阴2＋运柱阳2阴0 → 入局阳8阴2", yangZhang.yinYangNote)
        assertEquals(YunBoYinYangTai.YANG_JI, yangZhang.ruJuTai)
        assertEquals("运支子属冬（水旺）——甲木得水生为相", WangXiang.XIANG, yangZhang.riZhuState)
        assertEquals(WuJi.DONG, yangZhang.wuJi)
        assertEquals("", yangZhang.heNote)

        val yinZhang = yuns[1]
        assertEquals(YunBoYunShi.YIN_ZHANG, yinZhang.yunShi)
        assertEquals("原局阳6阴2＋运柱阳0阴2 → 入局阳6阴4", yinZhang.yinYangNote)
        assertEquals(YunBoYinYangTai.PING_HENG, yinZhang.ruJuTai)
        assertEquals("运支丑属四季（土旺）——木囚", WangXiang.QIU, yinZhang.riZhuState)

        val he = yuns[2]
        assertEquals("运干己合命局年干甲、日干甲（甲己合化土）——运与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化", he.heNote)
        assertEquals("运支巳属夏（火旺）——木休", WangXiang.XIU, he.riZhuState)
    }

    @Test
    fun `无大运时大运栏为空`() {
        assertTrue(YunBoCalculator.analyze(chart("甲子", "丙寅", "甲戌", "庚午"), null).yuns.isEmpty())
    }

    // ── 日主与小结 ──

    @Test
    fun `日主之性 随日干而取`() {
        val r = YunBoCalculator.analyze(chart("庚申", "辛酉", "庚申", "辛巳"), null)
        assertEquals(
            YunBoGanXing(HeavenlyStem.GENG, "刀剑之金", "有刚健肃杀之力，其性刚质硬", YinYang.YANG, Element.METAL, "西方", "盘", "大肠"),
            r.dayMaster,
        )
    }

    @Test
    fun `十干配人体脏腑 照录讲义`() {
        // 甲为头、乙为肩、丙为额、丁齿舌、戊己鼻面、庚为盘、辛为胸、壬为胫、癸为足
        assertEquals("头肩额齿舌鼻面鼻面盘胸胫足", HeavenlyStem.entries.joinToString("") { YunBoCalculator.GAN_XING.getValue(it).renTi })
        // 甲为胆、乙为肝、丙为小肠、丁为心、戊为胃、己为脾、庚为大肠、辛为肺、壬为膀胱、癸为肾
        assertEquals("胆肝小肠心胃脾大肠肺膀胱肾", HeavenlyStem.entries.joinToString("") { YunBoCalculator.GAN_XING.getValue(it).zangFu })
    }

    @Test
    fun `十二地支 阳支子寅辰午申戌 阴支丑卯巳未酉亥 配身体脏腑照录讲义`() {
        assertEquals("子寅辰午申戌", EarthlyBranch.entries.filter { YunBoCalculator.yinYangOf(it) == YinYang.YANG }.joinToString("") { it.chinese })
        assertEquals("丑卯巳未酉亥", EarthlyBranch.entries.filter { YunBoCalculator.yinYangOf(it) == YinYang.YIN }.joinToString("") { it.chinese })
        assertEquals(
            "子为耳，丑为胞肚，寅为手，卯为指，辰为肩、胸，巳为面、咽喉，午为眼，未为脊梁，申为经络，酉为精血，戌为命门、足，亥为头",
            "耳胞肚手指肩、胸面、咽喉眼脊梁经络精血命门、足头",
            EarthlyBranch.entries.joinToString("") { YunBoCalculator.ZHI_SHEN_TI.getValue(it) },
        )
        assertEquals(
            "寅为胆，卯为肝，巳为心，午为小肠，辰戌为胃，丑未为脾，申为大肠，酉为肺，亥为肾、心包，子为膀胱、三焦",
            "膀胱、三焦脾胆肝胃心小肠脾大肠肺胃肾、心包",
            EarthlyBranch.entries.joinToString("") { YunBoCalculator.ZHI_ZANG_FU.getValue(it) },
        )
    }

    @Test
    fun `土分干湿 未戌为干土 辰丑为湿土`() {
        assertEquals(
            "局中之土：辰（湿土）——干土者其中藏火，湿土则其中含水",
            YunBoCalculator.analyze(chart("壬子", "壬辰", "癸亥", "戊子"), null).wuXing.tuNote,
        )
        assertEquals(
            "局中之土：未（干土）、戌（干土）——干土者其中藏火，湿土则其中含水",
            YunBoCalculator.analyze(chart("壬午", "乙巳", "癸未", "壬戌"), null).wuXing.tuNote,
        )
        assertEquals("", YunBoCalculator.analyze(chart("甲子", "丁卯", "壬寅", "癸卯"), null).wuXing.tuNote)
    }

    @Test
    fun `四支类象 身体与脏腑`() {
        val r = YunBoCalculator.analyze(chart("壬午", "乙巳", "癸未", "壬戌"), null)
        assertEquals(listOf("年支午：眼·小肠", "月支巳：面、咽喉·心", "日支未：脊梁·脾", "时支戌：命门、足·胃"), r.zhiLeiXiang)
    }

    // ── 第二章 · 十、地支藏干 ──

    @Test
    fun `地支藏干 十二支所藏与讲义逐支相符`() {
        // 子中藏癸水／丑中藏己土辛金癸水／寅中藏甲木丙火戊土／卯中藏乙木／辰中藏戊土癸水乙木／巳中藏丙火庚金戊土／
        // 午中藏己土丁火／未中藏丁火己土乙木／申中藏庚金戊土壬水／酉中藏辛金／戌中藏戊土丁火辛金／亥中藏甲木壬水
        // （讲义列干之序与通例本气序不同处，待师示——此处只核集合）
        val lecture = mapOf(
            "子" to "癸", "丑" to "己辛癸", "寅" to "甲丙戊", "卯" to "乙", "辰" to "戊癸乙", "巳" to "丙庚戊",
            "午" to "己丁", "未" to "丁己乙", "申" to "庚戊壬", "酉" to "辛", "戌" to "戊丁辛", "亥" to "甲壬",
        )
        assertEquals("十二支俱全", EarthlyBranch.entries.map { it.chinese }.toSet(), lecture.keys)
        EarthlyBranch.entries.forEach { br ->
            assertEquals(
                "${br.chinese}中所藏",
                lecture.getValue(br.chinese).toCharArray().sorted().joinToString(""),
                branchHiddenStems.getValue(br).map { it.chinese }.sorted().joinToString(""),
            )
        }
    }

    // ── 第五章 · 十神 ──

    @Test
    fun `十神 日干代表自身 以五行生克与阴阳同异定十种 照讲义`() {
        // 以壬水日主为例：我克者为财（正财异性、偏财同性）／克我者为官（正官异性、偏官同性）／
        // 我生者为食伤（伤官异性、食神同性）／生我者为印绶（正印异性、偏印同性）／同我者为比劫（劫财异性、比肩同性）
        val dm = HeavenlyStem.REN
        assertEquals(TenGod.BI_JIAN, tenGodOfStem(dm, HeavenlyStem.REN))
        assertEquals(TenGod.JIE_CAI, tenGodOfStem(dm, HeavenlyStem.GUI))
        assertEquals(TenGod.SHI_SHEN, tenGodOfStem(dm, HeavenlyStem.JIA))
        assertEquals(TenGod.SHANG_GUAN, tenGodOfStem(dm, HeavenlyStem.YI))
        assertEquals(TenGod.PIAN_CAI, tenGodOfStem(dm, HeavenlyStem.BING))
        assertEquals(TenGod.ZHENG_CAI, tenGodOfStem(dm, HeavenlyStem.DING))
        assertEquals(TenGod.QI_SHA, tenGodOfStem(dm, HeavenlyStem.WU))
        assertEquals(TenGod.ZHENG_GUAN, tenGodOfStem(dm, HeavenlyStem.JI))
        assertEquals(TenGod.PIAN_YIN, tenGodOfStem(dm, HeavenlyStem.GENG))
        assertEquals(TenGod.ZHENG_YIN, tenGodOfStem(dm, HeavenlyStem.XIN))
        // 十种各自之阴阳同异：正者皆异性、偏者皆同性（比劫反是——比肩同性、劫财异性）
        HeavenlyStem.entries.forEach { other ->
            val same = other.yang == dm.yang
            when (val g = tenGodOfStem(dm, other)) {
                TenGod.ZHENG_CAI, TenGod.ZHENG_GUAN, TenGod.SHANG_GUAN, TenGod.ZHENG_YIN -> assertEquals("$g 异性", false, same)
                TenGod.PIAN_CAI, TenGod.QI_SHA, TenGod.SHI_SHEN, TenGod.PIAN_YIN, TenGod.BI_JIAN -> assertEquals("$g 同性", true, same)
                TenGod.JIE_CAI -> assertEquals("劫财 异性", false, same)
            }
        }
    }

    @Test
    fun `十神五类生克 官杀生印枭…官杀克比劫… 与五行生克全同`() {
        // 相生：官杀生印枭，印枭生日主劫比，日主劫比生伤食，伤食生正偏财，正偏财生官杀
        assertEquals(YunBoShiShenLei.YIN_XIAO, YunBoShiShenLei.GUAN_SHA.sheng)
        assertEquals(YunBoShiShenLei.BI_JIE, YunBoShiShenLei.YIN_XIAO.sheng)
        assertEquals(YunBoShiShenLei.SHI_SHANG, YunBoShiShenLei.BI_JIE.sheng)
        assertEquals(YunBoShiShenLei.CAI, YunBoShiShenLei.SHI_SHANG.sheng)
        assertEquals(YunBoShiShenLei.GUAN_SHA, YunBoShiShenLei.CAI.sheng)
        // 相克：官杀克日主比劫，日主比劫克正偏财，正偏财克印枭，印枭克伤食，伤食克官杀
        assertEquals(YunBoShiShenLei.BI_JIE, YunBoShiShenLei.GUAN_SHA.ke)
        assertEquals(YunBoShiShenLei.CAI, YunBoShiShenLei.BI_JIE.ke)
        assertEquals(YunBoShiShenLei.YIN_XIAO, YunBoShiShenLei.CAI.ke)
        assertEquals(YunBoShiShenLei.SHI_SHANG, YunBoShiShenLei.YIN_XIAO.ke)
        assertEquals(YunBoShiShenLei.GUAN_SHA, YunBoShiShenLei.SHI_SHANG.ke)
        // 以任一日主五行逐类核：十神五类之生克＝五行之生克
        Element.entries.forEach { dayEl ->
            assertEquals("同我者比劫", YunBoShiShenLei.BI_JIE, YunBoCalculator.shiShenLeiOf(dayEl, dayEl))
            Element.entries.forEach { el ->
                val lei = YunBoCalculator.shiShenLeiOf(dayEl, el)
                assertEquals("$dayEl 之${lei.chinese}所生", lei.sheng, YunBoCalculator.shiShenLeiOf(dayEl, el.generates))
                assertEquals("$dayEl 之${lei.chinese}所克", lei.ke, YunBoCalculator.shiShenLeiOf(dayEl, el.controls))
            }
        }
    }

    // ── 第六章 · 辰戌丑未四墓库 ──

    @Test
    fun `阳干生于墓月皆以弱论 甲未 丙戊戌 庚丑 壬辰 阴干不入`() {
        // 「甲木生于未月、丙戊土生于戌月、庚金生于丑月、壬水生于辰月。月令为墓说明此干的状态为弱。」
        assertTrue(YunBoCalculator.shengYuMuYue(HeavenlyStem.JIA, EarthlyBranch.WEI))
        assertTrue(YunBoCalculator.shengYuMuYue(HeavenlyStem.BING, EarthlyBranch.XU))
        assertTrue(YunBoCalculator.shengYuMuYue(HeavenlyStem.WU, EarthlyBranch.XU))
        assertTrue(YunBoCalculator.shengYuMuYue(HeavenlyStem.GENG, EarthlyBranch.CHOU))
        assertTrue(YunBoCalculator.shengYuMuYue(HeavenlyStem.REN, EarthlyBranch.CHEN))
        val mu = mapOf(Element.WOOD to EarthlyBranch.WEI, Element.FIRE to EarthlyBranch.XU, Element.EARTH to EarthlyBranch.XU, Element.METAL to EarthlyBranch.CHOU, Element.WATER to EarthlyBranch.CHEN)
        // 阳干唯生于本行之墓月为真；阴干一律不入
        HeavenlyStem.entries.forEach { s ->
            EarthlyBranch.entries.forEach { b ->
                assertEquals("${s.chinese}生${b.chinese}月", s.yang && b == mu.getValue(s.element), YunBoCalculator.shengYuMuYue(s, b))
            }
        }
    }

    @Test
    fun `阳干生于墓月 判日主弱 戊土生戌月`() {
        // 例十一同盘 戊申 壬戌 戊午 甲寅：戊土日元生于戌月弱——师断「此命身弱」
        val r = YunBoCalculator.analyze(chart("戊申", "壬戌", "戊午", "甲寅"), null)
        assertEquals("阳干生于墓月皆以弱论——戊土生戌月（土之墓），月令为墓说明此干的状态为弱：日主弱", r.wangShuaiNote)
        assertTrue(r.duanYu.startsWith("日主：日主弱（阳干生于墓月）。阴阳："))
        // 不属此例者不判
        assertEquals("", YunBoCalculator.analyze(chart("甲子", "丁卯", "壬寅", "癸卯"), null).wangShuaiNote)
    }

    @Test
    fun `坐支墓为通根 丙戌 戊戌 壬辰 墓库不在月令而现于坐支`() {
        // 「丙火、戊土、壬水见坐支墓为通根。即是丙戌，戊戌，壬辰。」「阳干的墓库不在月令时，而出现在坐支时是日元的根，
        //   对日元有帮扶作用。」——甲无甲未、庚无庚丑之柱，故唯此三者
        val pillars = (0..59).map { Pillar.fromCycleIndex(it) }
        assertEquals(
            setOf("丙戌", "戊戌", "壬辰"),
            pillars.filter { it.stem.yang && it.branch == YunBoCalculator.muKuOf(it.stem.element) }.map { it.fullName }.toSet(),
        )
        assertEquals(3, pillars.count { it.stem.yang && it.branch == YunBoCalculator.muKuOf(it.stem.element) })
        fun note(day: String, month: String): String {
            val r = YunBoCalculator.analyze(chart("庚戌", month, day, "戊午"), null)
            return r.wangShuaiNote
        }
        assertEquals(
            "阳干之墓库不在月令而出现在坐支——丙坐戌（火之墓）为通根，是日元的根，对日元有帮扶作用",
            note("丙戌", "甲申"),
        )
        assertEquals(
            "阳干之墓库不在月令而出现在坐支——戊坐戌（土之墓）为通根，是日元的根，对日元有帮扶作用",
            note("戊戌", "甲申"),
        )
        assertEquals(
            "阳干之墓库不在月令而出现在坐支——壬坐辰（水之墓）为通根，是日元的根，对日元有帮扶作用",
            note("壬辰", "甲申"),
        )
        // 墓库在月令者从「墓月弱」——戊戌日生戌月：弱；通根之注不出
        assertEquals("阳干生于墓月皆以弱论——戊土生戌月（土之墓），月令为墓说明此干的状态为弱：日主弱", note("戊戌", "戊戌"))
        // 坐支非墓者不注（戊辰、丙午、壬寅）
        listOf("戊辰", "丙午", "壬寅", "甲子", "庚申").forEach { assertEquals("$it 之日", "", note(it, "甲申")) }
        // 小结随之为「坐支墓通根」＋推读
        assertTrue(
            YunBoCalculator.analyze(chart("庚戌", "甲申", "戊戌", "戊午"), null).duanYu.startsWith("日主：坐支墓通根，对日元有帮扶作用；推读身弱"),
        )
    }

    @Test
    fun `土日主见辰丑 命局中不帮扶戊己土 启水论财启土论比劫`() {
        // 第六章·4：「辰丑土在命局中不帮扶戊己土……但在大运流年上有时也会帮助戊己土。辰丑土见戊己土日元启水作用时论财，
        //            启土作用时论比劫，视命局而定。」；第六章·3：「辰土在局中即论土又论水」
        assertEquals(
            listOf(
                "日支辰——辰丑土在命局中不帮扶戊己土：启水作用时论财、启土作用时论比劫（视命局而定——判法待师示）；" +
                    "辰又即论土又论水；在大运流年上有时亦会帮助戊己土",
            ),
            YunBoCalculator.analyze(chart("庚戌", "甲申", "戊辰", "戊午"), null).muKuNotes,
        )
        // 己丑日主见丑不见辰——不注「辰又即论土又论水」；见戌未（干土）者不属此条
        assertEquals(
            listOf("日支丑——辰丑土在命局中不帮扶戊己土：启水作用时论财、启土作用时论比劫（视命局而定——判法待师示）；在大运流年上有时亦会帮助戊己土"),
            YunBoCalculator.analyze(chart("庚戌", "甲申", "己丑", "戊午"), null).muKuNotes,
        )
        assertTrue(YunBoCalculator.analyze(chart("庚戌", "甲申", "戊戌", "戊午"), null).muKuNotes.isEmpty())
    }

    // ── 旺衰推读（非师授——据已授诸例归纳） ──

    @Test
    fun `旺衰推读 月令旺相者旺 休囚死者弱 已授十四例师断逐一相符`() {
        // 非师授：已授诸例中师断之旺弱，与日主于月令之旺相休囚死逐一相符（阳干墓月者另有明文）
        val cases = listOf(
            // 例一 甲子丁卯壬寅癸卯：壬生卯月·休——师断从弱格
            Triple("甲子 丁卯 壬寅 癸卯", "休", "身弱"),
            // 例二 辛未戊戌丙辰戊子：丙生戌月·休——从弱；又是阳干墓月，明文判弱（推读不出）
            Triple("辛未 戊戌 丙辰 戊子", "休", null),
            // 例三 壬午乙巳癸未壬戌：癸生巳月·囚——从弱格
            Triple("壬午 乙巳 癸未 壬戌", "囚", "身弱"),
            // 例四 戊午甲寅庚子丁丑：庚生寅月·囚——从弱格
            Triple("戊午 甲寅 庚子 丁丑", "囚", "身弱"),
            // 例五 丙午庚寅癸亥乙卯：癸生寅月·休——从弱格
            Triple("丙午 庚寅 癸亥 乙卯", "休", "身弱"),
            // 例六 甲寅己巳丙子庚寅：丙生巳月·旺——此命身旺
            Triple("甲寅 己巳 丙子 庚寅", "旺", "身旺"),
            // 例七 癸酉丁巳癸丑戊午：癸生巳月·囚——此命为身弱
            Triple("癸酉 丁巳 癸丑 戊午", "囚", "身弱"),
            // 例八 癸丑癸亥癸丑壬戌：癸生亥月·旺——从强格
            Triple("癸丑 癸亥 癸丑 壬戌", "旺", "身旺"),
            // 例九 庚寅甲申戊辰丁巳：戊生申月·休——从弱格
            Triple("庚寅 甲申 戊辰 丁巳", "休", "身弱"),
            // 例十 辛亥庚寅乙未己卯：乙生寅月·旺——从旺格
            Triple("辛亥 庚寅 乙未 己卯", "旺", "身旺"),
            // 例十一 戊申壬戌戊午甲寅：戊生戌月·旺——墓月明文判弱（推读不出）
            Triple("戊申 壬戌 戊午 甲寅", "旺", null),
            // 例十二 辛未戊戌丙辰戊子：同例二（墓月明文判弱）
            // 例十三 庚戌甲申戊辰戊午：戊生申月·休——戊土日元生于申月弱
            Triple("庚戌 甲申 戊辰 戊午", "休", "身弱"),
            // 例十四 戊寅丁巳戊辰乙卯：戊生巳月·相——戊土日元旺
            Triple("戊寅 丁巳 戊辰 乙卯", "相", "身旺"),
        )
        cases.forEach { (name, state, tui) ->
            val p = name.split(" ")
            val r = YunBoCalculator.analyze(chart(p[0], p[1], p[2], p[3]), null)
            assertEquals("$name 之日主于月令", state, r.wuXing.items.first { it.element == r.dayMaster.element }.state.chinese)
            if (tui == null) {
                assertTrue("$name 已有明文之判", r.wangShuaiNote.startsWith("阳干生于墓月") && r.tuiDuNote.isEmpty())
            } else {
                assertEquals("$name", "", r.wangShuaiNote)
                assertTrue("$name 之推读须为${tui}：${r.tuiDuNote}", r.tuiDuNote.endsWith("→ 推读$tui"))
            }
        }
        // 例十四之推读全文
        assertEquals(
            "推读（旺衰通法师未授，据已授诸例归纳）：日主戊土于巳月为「相」——月令旺相者例证皆旺、休囚死者皆弱 → 推读身旺",
            YunBoCalculator.analyze(chart("戊寅", "丁巳", "戊辰", "乙卯"), null).tuiDuNote,
        )
    }

    @Test
    fun `甲乙木见辰戌丑未均论财 未土不为甲木之根`() {
        // 例十同盘 辛亥 庚寅 乙未 己卯：日支未土为财星；局中有未（干土）而金（辛、庚）在——亦以伤食论
        val r = YunBoCalculator.analyze(chart("辛亥", "庚寅", "乙未", "己卯"), null)
        assertEquals(
            listOf(
                "日支未——辰戌丑未在局中见日元甲乙木均论财（未土不为甲木之根）",
                "日支未（干土）在局中起克金作用——亦以伤食论",
            ),
            r.muKuNotes,
        )
        // 戊辰 丙辰 甲子 丁丑：甲木日元，辰丑在局而火（丙、丁）在——湿土起克火作用，亦以印枭论；局中无金不注伤食
        assertEquals(
            listOf(
                "年支辰、月支辰、时支丑——辰戌丑未在局中见日元甲乙木均论财（未土不为甲木之根）",
                "年支辰、月支辰、时支丑（湿土）在局中起克火作用——亦以印枭论",
            ),
            YunBoCalculator.analyze(chart("戊辰", "丙辰", "甲子", "丁丑"), null).muKuNotes,
        )
        // 日元非甲乙木者不论（余日主之论待师传）；甲乙木而局无辰戌丑未者亦不注
        assertTrue(YunBoCalculator.analyze(chart("壬午", "乙巳", "癸未", "壬戌"), null).muKuNotes.isEmpty())
        assertTrue(YunBoCalculator.analyze(chart("甲子", "丁卯", "壬寅", "癸卯"), null).muKuNotes.isEmpty())
    }

    @Test
    fun `十神代表 照录讲义`() {
        // 官杀：测人社会活动能力，官运，工作，与领导关系，官司，牢狱皆看官杀，女测夫看官杀。
        assertEquals(
            listOf("社会活动能力", "官运", "工作", "与领导关系", "官司", "牢狱", "夫（女命）"),
            YunBoShiShenLei.GUAN_SHA.daiBiao,
        )
        // 印枭：测人智力、母亲、姨妈、文凭、文书、车、房子、心地善恶等都看印枭。
        assertEquals(
            listOf("智力", "母亲", "姨妈", "文凭", "文书", "车", "房子", "心地善恶"),
            YunBoShiShenLei.YIN_XIAO.daiBiao,
        )
        // 伤食：测子女，口才，身体灵活性，艺术天份看伤食。
        assertEquals(listOf("子女", "口才", "身体灵活性", "艺术天份"), YunBoShiShenLei.SHI_SHANG.daiBiao)
        // 比劫：测兄弟姐妹，同事，领导，义气看比劫。
        assertEquals(listOf("兄弟姐妹", "同事", "领导", "义气"), YunBoShiShenLei.BI_JIE.daiBiao)
        // 财：测父亲看偏才，男测妻，财富，勤快看财星。
        assertEquals(listOf("父亲（看偏才）", "妻（男命）", "财富", "勤快"), YunBoShiShenLei.CAI.daiBiao)
    }

    @Test
    fun `小结 只述阴阳五行之太过 不作格局用神运断`() {
        val r = YunBoCalculator.analyze(chart("甲子", "丁卯", "壬寅", "癸卯"), null)
        assertTrue(
            r.duanYu,
            r.duanYu.startsWith("日主：推读身弱。阴阳：阳4阴4——阴阳平衡。五行：月令卯·春（木旺），木最多（4字·旺）；太过：反生为克·木多火塞。天干：丁壬相合。"),
        )
        assertTrue(r.note, r.note.contains("师未授运断") && r.note.contains("待师传档"))
    }
}
