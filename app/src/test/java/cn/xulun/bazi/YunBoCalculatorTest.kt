package cn.xulun.bazi

import cn.xulun.bazi.core.YunBoCalculator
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
        // 庚申 辛酉 庚申 辛巳：酉月金旺——金7字、火1字（时支巳）
        val r = YunBoCalculator.analyze(chart("庚申", "辛酉", "庚申", "辛巳"), null)
        val kc = r.wuXing.shiHeng.first { it.type == YunBoShiHengType.KANG_CHENG }
        // 制神巳与日支申、时支申巳申合绊（两方均减力）——制神已受制：亢而「制神受伤」（例八补正）
        assertEquals("金旺得火·制神受伤", kc.phrase)
        assertTrue(kc.detail, kc.detail.contains("金当令而7字") && kc.detail.contains("局中有火（1字）制之，然时支巳已受制——制神受伤则不任制"))
        // 被克者金七倍于火且金旺不弱于火囚——金多火熄并见
        assertTrue(r.phrases().toString(), r.phrases().contains("反克·金多火熄"))
        // 庚申 辛酉 庚申 丙戌：制神之火在时干（不在支），不受地支作用——亢而有制，方成器皿
        val r2 = YunBoCalculator.analyze(chart("庚申", "辛酉", "庚申", "丙戌"), null)
        val kc2 = r2.wuXing.shiHeng.first { it.type == YunBoShiHengType.KANG_CHENG }
        assertEquals("金旺得火，方成器皿", kc2.phrase)
        assertTrue(kc2.detail, kc2.detail.contains("金当令而6字") && kc2.detail.contains("局中有火（1字）制之，亢而有制"))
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
                // 同一年干既冲又合者并陈（冲先合后）——第十章三节二例 庚辰年「庚金合绊乙木」：此前逢冲即返，合绊之条漏列
                "1987丁卯：流年干丁合命局年干壬、时干壬（丁壬合化木）——运岁与命局之五合，相化有极其严格的条件，并不是所有的五合皆论化",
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
    fun `干支同柱之化泄 干生坐支 坐支当令曰旺化 非令曰化泄 火坐辰丑曰晦伤 支生干则支被化泄`() {
        // 例三同盘 壬午 乙巳 癸未 壬戌（巳月）：月干乙生月支巳，巳火当令——乙木被巳火旺化
        val notes = YunBoCalculator.analyze(chart("壬午", "乙巳", "癸未", "壬戌"), null).huaNotes
        assertEquals(listOf("月干乙坐月支巳——乙木生巳火，巳火当令旺，乙木被巳火旺化"), notes)
        // 甲午 丁卯 戊申 庚子：日柱戊申——旬空寅卯，月支卯空亡，以年支午为令：年干甲生年支午而午当令——曰旺化；
        //   日干戊生申、时干庚生子而坐支非令——曰化泄（例二十一「时干癸水……被坐下卯木化泄」）；
        //   月支卯生月干丁——支生干，支被化泄（第七章·四例1「时支卯木又被时干丁火化泄」）
        assertEquals(
            listOf(
                "年干甲坐年支午——甲木生午火，午火当令旺，甲木被午火旺化",
                "月支卯生月干丁——卯木生丁火，月支卯木被月干丁火化泄",
                "日干戊坐日支申——戊土生申金，戊土被坐下申金化泄",
                "时干庚坐时支子——庚金生子水，庚金被坐下子水化泄",
            ),
            YunBoCalculator.analyze(chart("甲午", "丁卯", "戊申", "庚子"), null).huaNotes,
        )
        // 火坐辰丑——辰丑藏水泄火，曰晦伤（第七章·五例2「时干丁火……又被坐下丑土晦伤」）
        assertTrue(
            YunBoCalculator.analyze(chart("己巳", "戊辰", "庚寅", "丁丑"), null).huaNotes.contains(
                "时干丁坐时支丑——丁火生丑土，辰丑土之中藏水、泄火（晦火），丁火被坐下丑土晦伤",
            ),
        )
        // 未戌（干土）不生金干：辛未——未土不生年干辛金，而言「未戌土之中藏火，克金」
        assertTrue(YunBoCalculator.analyze(chart("辛未", "戊戌", "丙辰", "戊子"), null).huaNotes.none { it.startsWith("年支未生年干辛") })
        // 干生坐支而坐支空亡者仍论（空亡之于化泄待授，暂同论）——此处不设例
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
    fun `阳干生于墓月 判日主弱 戊土生戌月 余月依第七章一`() {
        // 例十一同盘 戊申 壬戌 戊午 甲寅：戊土日元生于戌月弱——师断「此命身弱」
        val r = YunBoCalculator.analyze(chart("戊申", "壬戌", "戊午", "甲寅"), null)
        assertEquals("阳干生于墓月皆以弱论——戊土生戌月（土之墓），月令为墓说明此干的状态为弱：日主弱", r.wangShuaiNote)
        assertEquals("身弱", r.wangShuai)
        assertTrue(r.duanYu.startsWith("日主：日主弱。阴阳："))
        // 非墓月者依第七章·一：例一同盘 甲子 丁卯 壬寅 癸卯——壬生卯月（伤官）以弱论
        val e1 = YunBoCalculator.analyze(chart("甲子", "丁卯", "壬寅", "癸卯"), null)
        assertEquals("身弱", e1.wangShuai)
        assertEquals("第七章·一：月令为命局干支旺衰之主宰——壬水生卯月，令为日主之食伤，以弱论：日主弱", e1.wangShuaiNote)
    }

    @Test
    fun `阳干坐支为墓库者唯丙戌 戊戌 壬辰三柱`() {
        // 「丙火、戊土、壬水见坐支墓为通根。即是丙戌，戊戌，壬辰」——甲无甲未、庚无庚丑之柱，故唯此三者
        val pillars = (0..59).map { Pillar.fromCycleIndex(it) }
        assertEquals(
            setOf("丙戌", "戊戌", "壬辰"),
            pillars.filter { it.stem.yang && it.branch == YunBoCalculator.muKuOf(it.stem.element) }.map { it.fullName }.toSet(),
        )
        assertEquals(3, pillars.count { it.stem.yang && it.branch == YunBoCalculator.muKuOf(it.stem.element) })
    }

    @Test
    fun `土日主见辰丑 命局中不帮扶戊己土 启水论财启土论比劫`() {
        // 第六章·4：「辰丑土在命局中不帮扶戊己土……但在大运流年上有时也会帮助戊己土。辰丑土见戊己土日元启水作用时论财，
        //            启土作用时论比劫，视命局而定。」；第六章·3：「辰土在局中即论土又论水」
        // 第六章·4：「辰丑土在命局中不帮扶戊己土……但在大运流年上有时也会帮助戊己土。辰丑土见戊己土日元启水作用时论财，
        //            启土作用时论比劫，视命局而定。」；第六章·3：「辰土在局中即论土又论水」；第六章·6：「未戌土是戊己土的根」
        fun notes(vararg names: String) = YunBoCalculator.analyze(chart(*names), null).muKuNotes
        assertEquals(
            listOf(
                "日支辰——辰丑土在命局中不帮扶戊己土：启水作用时论财、启土作用时论比劫（视命局而定——判法待师示）；" +
                    "辰又即论土又论水；在大运流年上有时亦会帮助戊己土",
                "年支戌——未戌土是戊己土的根，能帮扶戊己土",
            ),
            notes("庚戌", "甲申", "戊辰", "戊午"),
        )
        // 己丑日主见丑不见辰——不注「辰又即论土又论水」
        assertEquals(
            listOf(
                "日支丑——辰丑土在命局中不帮扶戊己土：启水作用时论财、启土作用时论比劫（视命局而定——判法待师示）；在大运流年上有时亦会帮助戊己土",
                "年支戌——未戌土是戊己土的根，能帮扶戊己土",
            ),
            notes("庚戌", "甲申", "己丑", "戊午"),
        )
        // 但见戌未（干土）者——只出「未戌为根」一条
        assertEquals(listOf("年支戌、日支戌——未戌土是戊己土的根，能帮扶戊己土"), notes("庚戌", "甲申", "戊戌", "戊午"))
        assertTrue(notes("庚申", "甲申", "戊子", "戊午").isEmpty())
    }

    // ── 第七章 · 旺衰判断（师授：月令为命局干支旺衰之主宰） ──

    private fun YunBoResult.ld(label: String) = zhiLiDu.first { it.label == label }

    private fun r0(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)

    private fun lei(day: String, ling: String) =
        YunBoCalculator.lingBangFu(HeavenlyStem.entries.first { it.chinese == day }, EarthlyBranch.entries.first { it.chinese == ling })

    @Test
    fun `第七章一 令为财官杀伤食者以弱论 令为印枭比劫者帮扶 辰丑之于戊己土不以比劫论 未戌之于庚辛金不以印论`() {
        // 甲木：亥子（水）印、寅卯（木）比劫——帮扶；巳午（火）食伤、辰戌丑未（土）财、申酉（金）官杀——不帮扶
        assertEquals(YunBoShiShenLei.YIN_XIAO, lei("甲", "子").first)
        assertEquals(YunBoShiShenLei.BI_JIE, lei("甲", "卯").first)
        assertEquals(YunBoShiShenLei.SHI_SHANG, lei("甲", "午").first)
        assertEquals(YunBoShiShenLei.CAI, lei("甲", "辰").first)
        assertEquals(YunBoShiShenLei.GUAN_SHA, lei("甲", "申").first)
        assertTrue(lei("甲", "子").second && lei("甲", "卯").second)
        assertTrue(!lei("甲", "午").second && !lei("甲", "辰").second && !lei("甲", "申").second)
        // 十干 × 十二令逐一核：帮扶者唯印枭比劫
        HeavenlyStem.entries.forEach { d ->
            EarthlyBranch.entries.forEach { b ->
                val (l, bang, _) = lei(d.chinese, b.chinese)
                val expectBang = l == YunBoShiShenLei.YIN_XIAO || l == YunBoShiShenLei.BI_JIE
                val chenChou = d.element == Element.EARTH && b.element == Element.EARTH && (b == EarthlyBranch.CHEN || b == EarthlyBranch.CHOU)
                // 未戌（干土）之于庚辛金不以印论（第七章·五例1「辛金日元生于未月弱」）
                val ganTu = d.element == Element.METAL && (b == EarthlyBranch.WEI || b == EarthlyBranch.XU)
                assertEquals("${d.chinese}日主以${b.chinese}为令", expectBang && !chenChou && !ganTu, bang)
                assertEquals(ganTu, YunBoCalculator.ganTuBuShengJin(d, b))
            }
        }
        // 戊己土：辰丑不帮扶（第六章·4；第七章例「戊土生于辰月弱」）；未戌帮扶；巳午印帮扶；寅卯官杀、申酉食伤、亥子财不帮扶
        assertTrue(!lei("戊", "辰").second && lei("戊", "辰").third && !lei("己", "丑").second && lei("己", "丑").third)
        assertTrue(lei("戊", "未").second && lei("己", "戌").second && lei("戊", "巳").second)
        assertTrue(!lei("戊", "寅").second && !lei("戊", "申").second && !lei("戊", "亥").second)
    }

    @Test
    fun `第七章一 生于财官杀伤食月以弱论 辰丑之于戊己土不以比劫论 月令受制而无根者仍以弱论 既逢生又受制则相抵`() {
        fun ws(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 第七章之例（出《四柱预测学》）甲午 戊辰 戊申 丁巳：「戊土生于辰月弱」——「一些书中认为辰土为戊之根可帮扶戊土，
        // 那么此命就会错误的判断为身旺」——辰丑不帮扶戊己土，不以比劫论
        val ec = ws("甲午", "戊辰", "戊申", "丁巳")
        assertEquals("身弱", ec.wangShuai)
        assertEquals(
            "第七章·一：月令为命局干支旺衰之主宰——戊土生辰月，令为日主之比劫——辰丑土不帮扶戊己土，不以比劫论（第六章·4），以弱论：日主弱",
            ec.wangShuaiNote,
        )
        assertTrue(ec.duanYu.startsWith("日主：日主弱。阴阳："))
        // 月令不帮扶而受制——第七章例七（癸酉 丁巳 癸丑 戊午）：「只论酉巳互绊，丑土晦巳火，此命为身弱」——月令巳二次受制，仍以弱论
        val e7 = ws("癸酉", "丁巳", "癸丑", "戊午")
        assertEquals("二次受制", e7.ld("月支巳").zhiZhi)
        assertEquals("身弱", e7.wangShuai)
        assertTrue(
            e7.wangShuaiNote,
            e7.wangShuaiNote.startsWith("第七章·一：月令为命局干支旺衰之主宰——癸水生巳月，令为日主之财，本以弱论；月支巳在局中二次受制") &&
                e7.wangShuaiNote.endsWith(
                    "日主坐下丑土通根身库（第六章·9）、其力大于通根，唯通根身库不入『坐下之根则旺』之列（第七章 例七 癸酉 丁巳 癸丑 戊午「此命为身弱」）、亦无令生印星之助——仍以弱论：日主弱",
                ), // 日柱癸丑通根身库——判语称其根而不入『坐下之根则旺』之列（第十一章四节·二 子女有文凭例「坐下辰土为根」之修注）
        )
        // 例二十一（甲午 甲戌 丁酉 癸卯）：令戌为月干甲所克而得年支午合绊之生——既逢生又受制，作用相互抵消，净受伤0次
        // （第七章·七），以弱论——与师断「丁火日元生于戌月偏旺……只能从强」不合（「月令戌土即论土也论火」——四土双重属性之判待师示）
        val e21 = ws("甲午", "甲戌", "丁酉", "癸卯")
        assertEquals("身弱", e21.wangShuai)
        assertTrue(
            e21.wangShuaiNote,
            e21.wangShuaiNote.startsWith("第七章·一：月令为命局干支旺衰之主宰——丁火生戌月，令为日主之食伤，以弱论") &&
                e21.wangShuaiNote.contains("既逢生又受制，作用相互抵消，净受伤0次"),
        )
    }

    @Test
    fun `第七章二 月令帮扶 不受制则日干以旺论 一次受制属旺 二次受伤则弱 三次月令之力小于30%`() {
        fun ws(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 不受制——合成盘 壬寅 癸卯 甲子 乙丑：甲木生卯月（比劫），月支卯唯与年支寅相邻（比和），月柱癸卯干不克支
        val e0 = ws("壬寅", "癸卯", "甲子", "乙丑")
        assertEquals("身旺", e0.wangShuai)
        assertEquals(
            "第七章·二：月令帮扶日元——甲木生卯月，令为日主之比劫，决定了日干有50%的旺之可能；月支卯在局中不受制——日干以旺论（第七章·二·4）：日主旺",
            e0.wangShuaiNote,
        )
        // 例十同盘 辛亥 庚寅 乙未 己卯：乙木生寅月（比劫），寅亥合绊寅增力，月柱庚寅同柱干克支——月令受制一次，仍属旺
        // （师断从旺格）
        assertEquals("受制一次", ws("辛亥", "庚寅", "乙未", "己卯").ld("月支寅").zhiZhi)
        assertEquals("身旺", ws("辛亥", "庚寅", "乙未", "己卯").wangShuai)
        // 一次受制——第七章例一 庚子 癸未 戊寅 壬子：「戊土日元生于未月旺，未土一次受伤应占50%，加上日元戊土所占的比例，戊土属旺」
        val e = ws("庚子", "癸未", "戊寅", "壬子")
        assertEquals("身旺", e.wangShuai)
        assertEquals(listOf("日支寅木克月支未土·力小（异性相克力小） → 受克（减力）"), e.ld("月支未").events)
        assertEquals("受制一次", e.ld("月支未").zhiZhi)
        assertEquals(
            "第七章·二：月令帮扶日元——戊土生未月，令为日主之比劫，决定了日干有50%的旺之可能；月支未在局中受制一次" +
                "（日支寅木克月支未土·力小（异性相克力小） → 受克（减力））——月令一次受伤应占50%，加上日干戊土自身所占的比例——属旺（第七章例一）：日主旺",
            e.wangShuaiNote,
        )
        // 二次受制——身弱：庚子 乙未 戊寅 壬子（寅克未、月干乙克未）——第七章例四「这就是月令两次受伤」
        val e2 = ws("庚子", "乙未", "戊寅", "壬子")
        assertEquals("二次受制", e2.ld("月支未").zhiZhi)
        assertEquals("身弱", e2.wangShuai)
        assertTrue(
            e2.wangShuaiNote,
            e2.wangShuaiNote.contains("月支未在局中二次受制") &&
                e2.wangShuaiNote.contains("月令二次受伤，应小于50%，生身之力大减（第七章例四「这就是月令两次受伤」）") &&
                e2.wangShuaiNote.endsWith("（受伤之程度视制神之力、是否逢生而定——第七章·七）：日主弱"),
        )
        // 第七章例四同盘 癸卯 乙丑 辛巳 丁酉：辛金生于丑月应该为旺，但丑被卯（年支）、乙（月干）双克——月令两次受伤，为身弱命
        val e4 = ws("癸卯", "乙丑", "辛巳", "丁酉")
        assertEquals(
            listOf("年支卯木克月支丑土·力大（同性相克力大） → 受克（减力）", "月干乙木克月支丑土（同柱干克支） → 受克（减力）"),
            e4.ld("月支丑").events,
        )
        assertEquals("二次受制", e4.ld("月支丑").zhiZhi)
        assertEquals("身弱", e4.wangShuai)
        // 三次受制——身弱而不从：辛丑 乙未 戊寅 壬子（丑未冲、寅克未、月干乙克未）
        val e3 = ws("辛丑", "乙未", "戊寅", "壬子")
        assertEquals("三次受制", e3.ld("月支未").zhiZhi)
        assertEquals("身弱", e3.wangShuai)
        assertTrue(
            e3.wangShuaiNote,
            e3.wangShuaiNote.contains("月支未在局中三次受制") && e3.wangShuaiNote.contains("月令三次受伤，月令之力小于30%（第七章·二·3）") &&
                e3.wangShuaiNote.endsWith("（受伤之程度视制神之力、是否逢生而定——第七章·七）：日主弱"),
        )
    }

    @Test
    fun `例十八 月令空亡以年支为令 月支寅空亡不克年支辰 代令不受制日干以旺论`() {
        // 丙辰 戊寅 庚戌 甲子（第六章·7 之例）：月令寅空亡，以年支辰为令（辰为庚之印）；辰唯与月支寅相邻，为寅所克——
        // 然月支寅空亡——「月支等于没有……分析旺衰时不予考虑」（第十章四节·一（一）2），空则不作用于人，不计年支辰受制：代令帮扶而不受制，
        // 「日元庚金生于辰年旺，月干戊土及时干戊土均可生身，庚金日元旺」。
        // 【疑】年柱丙辰与月柱戊寅按讲义年上起月表不相配（丙年寅月为庚寅）——以讲义所列四柱论
        val e18 = YunBoCalculator.analyze(chart("丙辰", "戊寅", "庚戌", "甲子"), null)
        assertEquals("月令寅空亡——以年支辰为令·四季（土旺）", e18.wuXing.monthNote)
        assertEquals(
            "日柱庚戌属甲辰旬——旬空寅卯（局中月支寅空亡）——月令寅空亡，以年支辰为令",
            e18.xunKongNote,
        )
        assertEquals("不受制", e18.ld("年支辰").zhiZhi)
        assertEquals("身旺", e18.wangShuai)
        assertEquals(
            "第七章·二：月令帮扶日元——庚金以年支辰为令（月令寅空亡），令为日主之印枭，决定了日干有50%的旺之可能；" +
                "年支辰在局中不受制——日干以旺论（第七章·二·4）：日主旺",
            e18.wangShuaiNote,
        )
        assertTrue(
            e18.zhiYong.toString(),
            e18.zhiYong.any {
                it.pair == "月支寅—年支辰" && it.text.startsWith("月支寅木克年支辰土") &&
                    it.text.endsWith("——然月支寅空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）2），空则不作用于人，不计年支辰受克（减力）") && it.effects.isEmpty()
            },
        )
        // 「月干戊土及时干戊土均可生身」——月干戊土生身；【疑】师曰「时干戊土」，而讲义时柱作甲子（时干甲）
        assertEquals(listOf("戊生庚·力大（同性相生力大）"), e18.ganGuanXi[1].actions)
        assertEquals("甲", e18.yinYang.zi.first { it.label == "时干" }.chinese)
    }
    @Test
    fun `第七章三 月支空亡以年支定旺衰 年支一次受制时应小于50% 空亡之支空则不作用于人`() {
        fun r(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 例1（坤 乙卯 乙酉 庚辰 戊寅）：「月令酉金空亡以年支卯木为令，庚金日元生于卯年弱，月干乙木合身，庚金日元弱，
        // 坐下辰土一次受伤可用，身弱用辰土」——代令卯（财）以弱论；月支酉空亡，其冲卯、合绊辰皆不计（空亡之支空则不作用于人——第十章四节·一（一）2）——
        // 日支辰唯计时支寅木之克，「一次受伤」与师断之数恰合
        val e1 = r("乙卯", "乙酉", "庚辰", "戊寅")
        assertEquals("日柱庚辰属甲戌旬——旬空申酉（局中月支酉空亡）——月令酉空亡，以年支卯为令", e1.xunKongNote)
        assertEquals("不受制", e1.ld("年支卯").zhiZhi)
        assertEquals("身弱", e1.wangShuai)
        assertEquals("第七章·一：月令为命局干支旺衰之主宰——庚金以年支卯为令（月令酉空亡），令为日主之财，以弱论：日主弱", e1.wangShuaiNote)
        assertEquals(
            listOf("时支寅木克日支辰土·力大（同性相克力大） → 受克（减力）"),
            e1.ld("日支辰").events.filter { it.endsWith("受克（减力）") },
        )
        assertEquals(1, e1.ld("日支辰").xie) // 辰土生同柱之日干庚金——别计于受制之外
        assertEquals("受制一次", e1.ld("日支辰").zhiZhi)
        assertEquals("", e1.riZhiNote)
        assertTrue(
            e1.zhiYong.toString(),
            e1.zhiYong.any {
                it.pair == "年支卯—月支酉" && it.text.startsWith("卯酉相冲") &&
                    it.text.endsWith("——然月支酉空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）2），空则不作用于人，不计年支卯减力（临月令旺，减力小）") &&
                    it.effects == listOf("月支酉 受伤（减力大）")
            },
        )
        assertTrue(
            e1.zhiYong.any {
                it.pair == "月支酉—日支辰" && it.text.startsWith("辰酉合绊") && it.text.endsWith("不计日支辰减力") &&
                    it.effects == listOf("月支酉 增力")
            },
        )
        // 「月干乙木合身」
        assertEquals("乙（月干）—庚（日干）", e1.ganGuanXi[1].pair)
        assertTrue(e1.ganGuanXi[1].actions.any { it.startsWith("乙庚相合") && it.endsWith("相合为互绊") })
        // 例2（乾 己巳 辛未 辛卯 戊子）：「月令未土空亡，以年支巳火为令。辛金日元生于巳年弱，辛金无根不受年干己土生。
        // 为从弱格」——代令巳（官）不受制，以弱论（从弱格之判待授）
        val e2 = r("己巳", "辛未", "辛卯", "戊子")
        assertEquals("日柱辛卯属甲申旬——旬空午未（局中月支未空亡）——月令未空亡，以年支巳为令", e2.xunKongNote)
        assertEquals("不受制", e2.ld("年支巳").zhiZhi)
        assertEquals("身弱", e2.wangShuai)
        // 代令巳生年干己（印）——同柱支生干亦计泄伤（第十章例2「月令巳火被三次制」之类），年支一次受伤、以弱论（结论同）
        assertTrue(
            e2.wangShuaiNote,
            e2.wangShuaiNote.startsWith(
                "第七章·一：月令为命局干支旺衰之主宰——辛金以年支巳为令（月令未空亡），令为日主之官杀，本以弱论；" +
                    "年支巳在局中受伤一次（年支巳火生年干己土（同柱支生干，干为印枭） → 泄伤）",
            ) && e2.wangShuaiNote.endsWith("仍以弱论：日主弱"),
        )
        // 「年干己土生月干辛金，月干辛金来助日干辛金」
        assertEquals(listOf("己生辛·力大（同性相生力大）"), e2.ganGuanXi[0].actions)
        assertEquals(listOf("辛辛比和（同属金，无生克合）"), e2.ganGuanXi[1].actions)
        // 月支未（空亡）合绊日支卯——不计
        assertTrue(e2.zhiYong.any { it.pair == "月支未—日支卯" && it.text.endsWith("不计日支卯减力") })
        // 例二十（己亥 丁丑 丁未 壬寅）：「日支未土一次受伤可帮助日元为用」——时支寅空亡，其克未不计，唯计丑未冲
        assertEquals("受制一次", r("己亥", "丁丑", "丁未", "壬寅").ld("日支未").zhiZhi)
        // 例八（乾 壬寅 辛亥 乙丑 辛巳）：月令亥水空亡以年支寅木为令，寅亥合绊——亥空亡不作用于人，寅之增力亦不计，寅亦不受制——代令帮扶而不受制，日干以旺论
        assertEquals("身旺", r("壬寅", "辛亥", "乙丑", "辛巳").wangShuai)
        // 例十八（丙辰 戊寅 庚戌 甲子）：月支寅空亡不克年支辰——代令不受制，「日元庚金生于辰年旺」（见例十八之测）
        // 代令帮扶而一次受制——「年支一次受制时应小于50%」，以弱论（【基线】据二·2 推演；已授诸例无此式）：
        // 合成盘 甲辰 庚午 庚寅 丁亥（日柱庚寅属甲申旬，月支午空亡）——年支辰（印）为令，为同柱年干甲木所克一次
        val d1 = r("甲辰", "庚午", "庚寅", "丁亥")
        assertEquals("月令午空亡——以年支辰为令·四季（土旺）", d1.wuXing.monthNote)
        assertEquals("受制一次", d1.ld("年支辰").zhiZhi)
        assertEquals("身弱", d1.wangShuai)
        assertTrue(d1.wangShuaiNote, d1.wangShuaiNote.endsWith("——第七章·三：年支一次受制时应小于50%，令之力不足以定旺——以弱论：日主弱"))
        // 同式易年干为壬（不克辰）——代令不受制，日干以旺论
        assertEquals("身旺", r("壬辰", "丙午", "庚寅", "丁亥").wangShuai)
    }
    @Test
    fun `第七章四 日支二次受制时日支之力尽失 冲伤泄伤并计 同柱支生干则支被化泄`() {
        fun r(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 例1（绥凌孙某 己酉 庚午 甲子 丁卯）：「日支子水受月令午火一次冲伤，又受时支卯木二次泄伤已无生身之力，
        // 时支卯木又被时干丁火化泄，局中印比皆伤甲木日元只能顺其自然从弱」
        val e = r("己酉", "庚午", "甲子", "丁卯")
        assertEquals("日柱甲子属甲子旬——旬空戌亥", e.xunKongNote)
        assertEquals(1, e.ld("日支子").zhi)
        // 泄：生时支卯木（「二次泄伤」）、生同柱之日干甲木（同柱化泄——别列不计）
        assertEquals(2, e.ld("日支子").xie)
        assertTrue(e.ld("日支子").events.any { it.startsWith("子午相冲") && it.endsWith("→ 受伤（减力大）") })
        assertTrue(e.ld("日支子").events.any { it.startsWith("子水生卯木") && it.endsWith("→ 泄（减力）") })
        assertEquals(
            "日支子水在局中受伤2次（受制1、因生他支而泄1）；又生同柱之干而泄（化泄）——日支二次受制时，日支之力尽失（第七章·四）；" +
                "然受伤之程度视制神之力、是否逢生而定，非一见二次受制即断无力（第七章·七）",
            e.riZhiNote,
        )
        assertTrue(e.duanYu.contains("日支：日支之力尽失（在局中受伤二次——第七章·四）。"))
        // 「时支卯木又被时干丁火化泄」——同柱支生干，支被化泄
        assertTrue(e.huaNotes.toString(), e.huaNotes.contains("时支卯生时干丁——卯木生丁火，时支卯木被时干丁火化泄"))
        assertEquals(1, e.ld("时支卯").xie)
        assertTrue(e.ld("时支卯").events.any { it == "时支卯木生时干丁火（同柱支生干） → 泄（减力）" })
        // 「局中印比皆伤」：印（日支子）二次受伤、比劫（时支卯）被化泄——甲木生午月（伤）本以弱论，月支午为日支子所冲一次，仍以弱论
        assertEquals("身弱", e.wangShuai)
        assertTrue(e.wangShuaiNote, e.wangShuaiNote.contains("月支午在局中受制一次") && e.wangShuaiNote.endsWith("仍以弱论：日主弱"))
        // 受伤一次者不出注：五例1 日支丑（丑未冲一次）「虽一次受伤，但也担不起命局用神之力」
        assertEquals("", r("丙申", "乙未", "辛丑", "癸巳").riZhiNote)
        assertEquals("", r("辛未", "壬辰", "乙亥", "己卯").riZhiNote)
    }

    @Test
    fun `第七章五 金日主生于未月弱 年支申二次受伤 日支丑一次受伤 旬空出旬不空`() {
        // 例1（乾 丙申 乙未 辛丑 癸巳）：「辛金日元生于未月弱，年支申金二次受伤无力帮身，日支丑土虽一次受伤，
        // 但也担不起命局用神之力。此命为从弱格」
        val e = YunBoCalculator.analyze(chart("丙申", "乙未", "辛丑", "癸巳"), null)
        assertEquals("日柱辛丑属甲午旬——旬空辰巳（局中时支巳空亡）", e.xunKongNote)
        assertEquals("身弱", e.wangShuai)
        assertTrue(
            e.wangShuaiNote,
            e.wangShuaiNote.startsWith(
                "第七章·一：月令为命局干支旺衰之主宰——辛金生未月，令为日主之印枭——未戌为干土，不生金而其中藏火克金，不以印论" +
                    "（第二章·地支作用·1、第六章·7），本以弱论；月支未在局中二次受制",
            ) && e.wangShuaiNote.endsWith("仍以弱论：日主弱"),
        )
        // 「年支申金二次受伤」——月支未土克年支申金（未戌藏火克金）、年干丙火克年支申金（「丙火克申金作用非凡」）
        assertEquals(
            listOf(
                "月支未土克年支申金·力小（异性相克力小）——未戌土之中藏火，克金 → 受克（减力）",
                "年干丙火克年支申金（同柱干克支） → 受克（减力）",
            ),
            e.ld("年支申").events,
        )
        assertEquals("二次受制", e.ld("年支申").zhiZhi)
        // 「日支丑土虽一次受伤」——丑未相冲
        assertEquals("受制一次", e.ld("日支丑").zhiZhi)
        assertEquals("", e.riZhiNote)
        // 「未土冲丑土作用非凡」
        assertTrue(e.zhiYong.any { it.pair == "月支未—日支丑" && it.text.startsWith("丑未相冲") })
        // 「巳生丑土助其身」——日支丑泄时支巳（辰丑藏水泄火；空亡之支出旬不空，照常作用）
        assertTrue(e.zhiYong.any { it.pair == "日支丑—时支巳" && it.text.startsWith("日支丑泄时支巳") })
        // 「巳火在出世时是空的，只是在出世的这个旬中空。出旬不空」
        assertTrue(e.note, e.note.contains("空亡者出世时是空的，只在出世的这个旬中空，出旬不空"))
        // 例2（上集康某 己巳 戊辰 庚寅 丁丑）：「庚金日元生于辰月旺……此命必为从强格」——辰（湿土）生金，帮扶而不受制
        val e2 = YunBoCalculator.analyze(chart("己巳", "戊辰", "庚寅", "丁丑"), null)
        assertEquals("身旺", e2.wangShuai)
        // 「日支寅木财星生于辰月弱又被庚金盖头克无力」；「时干丁火……又被坐下丑土晦伤」；「丁火之根年支巳火也被辰土重伤」
        assertTrue(e2.ld("日支寅").events.any { it.startsWith("日干庚金克日支寅木（同柱干克支）") })
        assertEquals("时干丁坐时支丑——丁火生丑土，辰丑土之中藏水、泄火（晦火），丁火被坐下丑土晦伤", e2.huaNotes.first { it.startsWith("时干丁") })
        assertEquals("受制一次", e2.ld("年支巳").zhiZhi)
    }

    @Test
    fun `第七章六 坐下有根得印生则以旺论 无根则以弱论 令生印而印生身者从众以弱论`() {
        fun r(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 例1（乾 丙辰 壬辰 甲寅 乙亥）：「甲木日元生于辰月……不旺……但实际上此八字甲木日元旺，只因月干壬水坐下辰土为根
        // 生日元甲木，甲木又有坐下寅木强根」
        val e1 = r("丙辰", "壬辰", "甲寅", "乙亥")
        assertEquals("日柱甲寅属甲寅旬——旬空子丑", e1.xunKongNote)
        assertEquals("受制一次", e1.ld("月支辰").zhiZhi) // 日支寅木克月支辰土
        assertEquals("不受制", e1.ld("日支寅").zhiZhi)
        assertEquals("身旺", e1.wangShuai)
        assertTrue(
            e1.wangShuaiNote,
            e1.wangShuaiNote.startsWith("第七章·一：月令为命局干支旺衰之主宰——甲木生辰月，令为日主之财，本以弱论；然日支寅木为日主坐下之根（与日主同属木），在局中不受制——日主有强根") &&
                e1.wangShuaiNote.endsWith("（第七章·六例1「坐下寅木强根」；例三「属身旺」）：日主旺"),
        )
        // 例2（乾 丁丑 癸丑 甲子 甲子）：「甲木日元生于丑月弱，年支丑土帮助月支丑土，甲木日元弱，取月干癸水及坐下子水生身为用，
        // 属身弱用印比」——坐下子水为印而非比劫之根
        val e2 = r("丁丑", "癸丑", "甲子", "甲子")
        assertEquals("受制一次", e2.ld("月支丑").zhiZhi) // 子丑合绊
        assertEquals("身弱", e2.wangShuai)
        assertTrue(
            e2.wangShuaiNote,
            e2.wangShuaiNote.startsWith("第七章·一：月令为命局干支旺衰之主宰——甲木生丑月，令为日主之财，以弱论（力度簿计受制一次、得年支丑比和帮扶") &&
                e2.wangShuaiNote.endsWith("净受伤0次：第七章·七）：日主弱"),
        )
        // 例3（乾 甲寅 丁卯 己酉 庚午）：「月令卯木空亡以年支寅木为令，己土日元生于寅年虽弱，但是月干丁火旺化官生身，
        // 这样官星之力通过丁火反而助日元，己土反旺」——令生月干之印、印生日元；同式三例此断「反旺」，而第八章例一
        // （癸巳 甲子 丁酉 甲辰）「此命身弱，甲木生身为用神」、四例3（甲子 丙寅 己丑 甲子）「化官生身，此命身弱」皆弱——
        // 〔2026-12-23～2027-01-02 引擎从众以弱论、与师断不合；2027-01-02 同盘重出于第十一章四节 六 无子例 续例 绥凌梁某
        //   「月令卯木空亡，己土日元生于寅年看似不旺，但是月干丁火旺又化官生身。己土日元反而变旺。属身旺用财官伤」——
        //   师语两见皆以「月令卯木空亡」起句、另二例皆月令本位：**代令而化官生身者以旺论**据此而落（全量快照二百二十四盘唯此盘变），
        //   自此**旺衰合**（身旺）；旺弱核对二表同时补入此盘（此前唯以表外断言锚其「不合」；此盘在 YunBoAnLiTest cases 之内，旺衰核对之盘数不变）〕
        val e3 = r("甲寅", "丁卯", "己酉", "庚午")
        assertEquals("日柱己酉属甲辰旬——旬空寅卯（局中月支卯空亡）——月令卯空亡，以年支寅为令", e3.xunKongNote) // 年支寅虽在旬空——太岁不能空，不以空亡论（第十章四节·一（一）1）；月令空亡以年支为令
        assertEquals("不受制", e3.ld("年支寅").zhiZhi)
        assertEquals("身旺", e3.wangShuai)
        assertEquals(
            "第七章·一：月令为命局干支旺衰之主宰——己土以年支寅为令（月令卯空亡），令为日主之官杀，本以弱论；" +
                "然月干丁（印星）旺相于令、为令寅木所生而生日元——化官生身，日主反旺（第七章·六例3 乾 甲寅 丁卯 己酉 庚午「月令卯木空亡以年支寅木为令，" +
                "己土日元生于寅年虽弱，但是月干丁火旺化官生身，这样官星之力通过丁火反而助日元，己土反旺」；" +
                "同盘重出于第十一章四节 六 无子例 续例 绥凌梁某「月干丁火旺又化官生身。己土日元反而变旺」——月令本位者从众以弱论：" +
                "第八章例一「此命身弱，甲木生身为用神」、四例3「化官生身，此命身弱」；【基线·唯代令论，待师示】）：日主旺",
            e3.wangShuaiNote,
        )
        // 「月干丁火旺化官生身」——月支卯生月干丁（卯木被丁火化泄）
        assertTrue(e3.huaNotes.toString(), e3.huaNotes.contains("月支卯生月干丁——卯木生丁火，月支卯木被月干丁火化泄"))
        // 「局中伤食星皆被时支午火旺克」——时支午火克日支酉金；月支卯（空亡）冲酉不计
        assertEquals("受制一次", e3.ld("日支酉").zhiZhi)
        // 例十七（上集张某 戊午 庚申 丁巳 甲辰）：「丁火坐巳为根又有甲木生为身旺格」——坐下之根受制一次（巳申合绊），得时干甲生身
        // ——日支巳二次受伤（巳申合绊、时支辰泄巳）而制神皆受伤（申为年支午所克、辰为时干甲所克），力未尽失；得时干甲生身
        val e17 = r("戊午", "庚申", "丁巳", "甲辰")
        assertEquals("二次受制", e17.ld("月支申").zhiZhi)
        assertEquals("二次受制", e17.ld("日支巳").zhiZhi)
        assertEquals("身旺", e17.wangShuai)
        assertTrue(
            e17.wangShuaiNote,
            e17.wangShuaiNote.contains("然日支巳火为日主坐下之根，在局中二次受伤而制神皆受伤、力未尽失（第七章·七例3），又得时干甲生身——以身旺论") &&
                e17.wangShuaiNote.endsWith("（例十七「丁火坐巳为根又有甲木生为身旺格」）：日主旺"),
        )
        assertTrue(
            e17.riZhiNote,
            e17.riZhiNote.contains("然制神月支申、时支辰皆受伤——受伤则不任制，日支虽二次受伤仍有生身之力（第七章·七例3）"),
        )
        // 例十六（郑孝胥 庚申 庚辰 丙午 戊戌）：「日支午火羊刃被月令辰土重伤无力帮身」——坐下之根受伤（辰泄午、午戌合绊）而无印生，仍弱
        assertEquals("二次受制", r("庚申", "庚辰", "丙午", "戊戌").ld("日支午").zhiZhi)
        assertEquals("身弱", r("庚申", "庚辰", "丙午", "戊戌").wangShuai)
        // 例五（丙午 庚寅 癸亥 乙卯）：坐下亥水二次受制（寅亥合绊、亥卯合绊皆亥减力）——仍弱（师断从弱格）
        assertEquals("二次受制", r("丙午", "庚寅", "癸亥", "乙卯").ld("日支亥").zhiZhi)
        assertEquals("身弱", r("丙午", "庚寅", "癸亥", "乙卯").wangShuai)
        // 第七章例五（辛未 壬辰 乙亥 己卯）：月干壬水为印而坐下辰土为其根（「辰土……为癸水用神之根」之例同），
        // 然坐下亥水为印非比劫之根——「日元弱」
        assertEquals("身弱", r("辛未", "壬辰", "乙亥", "己卯").wangShuai)
        // 根之例外：辰丑之于戊己土不为根、子之于壬水不为根
        assertTrue(YunBoCalculator.zuoXiaGen(HeavenlyStem.JIA, EarthlyBranch.YIN))
        assertTrue(!YunBoCalculator.zuoXiaGen(HeavenlyStem.WU, EarthlyBranch.CHEN) && !YunBoCalculator.zuoXiaGen(HeavenlyStem.JI, EarthlyBranch.CHOU))
        assertTrue(!YunBoCalculator.zuoXiaGen(HeavenlyStem.REN, EarthlyBranch.ZI) && YunBoCalculator.zuoXiaGen(HeavenlyStem.GUI, EarthlyBranch.ZI))
        assertTrue(YunBoCalculator.zuoXiaGen(HeavenlyStem.WU, EarthlyBranch.XU) && YunBoCalculator.zuoXiaGen(HeavenlyStem.JI, EarthlyBranch.WEI))
    }

    @Test
    fun `第七章七 受伤之程度决定作用力 制神皆受伤则不任制`() {
        fun r(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 例1（某中学生 乙丑 戊子 癸未 乙卯）：「月令子水虽然三次受伤，但年干乙木克制年支丑土及月干戊土，时支卯木合绊日支未土。
        // 月令子水虽然三次受制但是仍然有力量，此命局为身弱用比劫，并非从弱格」
        val e = r("乙丑", "戊子", "癸未", "乙卯")
        assertEquals("日柱癸未属甲戌旬——旬空申酉", e.xunKongNote)
        assertEquals("三次受制", e.ld("月支子").zhiZhi)
        assertEquals(
            listOf(
                "子丑合绊（六合·合化土）——两方均减力 → 减力",
                "日支未土克月支子水·力小（异性相克力小） → 受克（减力）",
                "月干戊土克月支子水（同柱干克支） → 受克（减力）",
            ),
            e.ld("月支子").events,
        )
        assertEquals("身弱", e.wangShuai)
        assertTrue(
            e.wangShuaiNote,
            e.wangShuaiNote.contains("——月令三次受伤，月令之力小于30%（第七章·二·3）；制神年支丑、日支未、月干戊皆受伤——受伤则不任制，月支子虽三次受制仍然有力量" +
                "（第七章·七「并非一见到月令三次受制就断无力」）：日主弱"),
        )
        // 制神之伤：年支丑为年干乙木所克（同柱）、日支未为时支卯木所合绊、月干戊为年干乙木所克
        assertTrue(e.ld("年支丑").events.any { it.startsWith("年干乙木克年支丑土（同柱干克支）") })
        assertTrue(e.ld("日支未").events.any { it.startsWith("卯未合绊") })
        assertEquals(listOf("乙克戊·力小（异性相克力小）"), e.ganGuanXi[0].actions)
        // 「食神乙、卯克制局中官杀作用非凡，局中无印」——局中无金（印）
        assertEquals(0, e.wuXing.items.first { it.element == Element.METAL }.count)
        // 例2（绥凌县毛某 辛亥 癸巳 己酉 戊辰）：「月令巳火三次受制无力，己土日元从弱」——制神未皆受伤（亥、酉唯与令互伤），
        // 不出「仍然有力量」之注；从弱与否待授，引擎作身弱
        val e2 = r("辛亥", "癸巳", "己酉", "戊辰")
        assertEquals("日柱己酉属甲辰旬——旬空寅卯", e2.xunKongNote)
        assertEquals("三次受制", e2.ld("月支巳").zhiZhi)
        assertEquals("身弱", e2.wangShuai)
        assertTrue(e2.wangShuaiNote, e2.wangShuaiNote.contains("月令三次受伤，月令之力小于30%（第七章·二·3）") && !e2.wangShuaiNote.contains("仍然有力量"))
        // 第七章例二（辛丑 癸巳 丙子 丁酉）：「月令巳火虽三次受制却不从弱，巳火其根不拨……身弱用比」
        assertTrue(r("辛丑", "癸巳", "丙子", "丁酉").wangShuaiNote.endsWith("（受伤之程度视制神之力、是否逢生而定——第七章·七）：日主弱"))
        // 例3（上集镇庄某 戊寅 壬戌 辛丑 戊子）：「辛金日元生于戌月弱，日支丑土虽然二次受制应有力，只因年支寅木克月支戌土
        // 使戌土刑丑土之力减弱，时干戊土克坐下子水，子水合绊丑土之力也减弱，那么丑土虽然二次受伤应有生身之力，
        // 辛金日元虽然弱却不从弱」
        val e3 = r("戊寅", "壬戌", "辛丑", "戊子")
        assertEquals("日柱辛丑属甲午旬——旬空辰巳", e3.xunKongNote)
        assertEquals("身弱", e3.wangShuai)
        assertTrue(
            e3.wangShuaiNote,
            e3.wangShuaiNote.startsWith(
                "第七章·一：月令为命局干支旺衰之主宰——辛金生戌月，令为日主之印枭——未戌为干土，不生金而其中藏火克金，不以印论" +
                    "（第二章·地支作用·1、第六章·7），本以弱论；月支戌在局中受伤一次",
            ) && e3.wangShuaiNote.contains("其中丑戌互刑——两方均受伤——令为旺者受伤力轻，不计（第十章·二；二节七例1【基线】）") &&
                e3.wangShuaiNote.endsWith("仍以弱论：日主弱"), // 师以戌为刑丑之主（「寅木克月支戌土使戌土刑丑土之力减弱」），戌自身之刑伤不计
        )
        assertEquals("二次受制", e3.ld("日支丑").zhiZhi)
        assertEquals(
            "日支丑土在局中受伤2次（受制2）；又生同柱之干而泄（化泄）——日支二次受制时，日支之力尽失（第七章·四）；" +
                "然制神月支戌、时支子皆受伤——受伤则不任制，日支虽二次受伤仍有生身之力（第七章·七例3）",
            e3.riZhiNote,
        )
        assertTrue(e3.duanYu.contains("日支：日支虽二次受伤，制神皆受伤不任制，仍有生身之力（第七章·七例3）。"))
        // 制神之伤：年支寅木克月支戌土（「使戌土刑丑土之力减弱」——土四字当令对木一字，不作反克）、
        // 时干戊土克时支子水（「子水合绊丑土之力也减弱」）
        assertEquals(
            listOf("年支寅木克月支戌土·力大（同性相克力大） → 受克（减力）", "丑戌互刑——两方均受伤 → 受伤（互刑）"),
            e3.ld("月支戌").events,
        )
        assertTrue(e3.ld("时支子").events.any { it == "时干戊土克时支子水（同柱干克支） → 受克（减力）" })
        // 例4（王庆提供 癸丑 辛酉 乙丑 丁亥）：「乙木日元生于酉月弱，乙木身弱无疑。年干癸水印星生于酉月旺又坐下有根，
        // 但是癸水在年干不直接生乙木……此命局为身弱用印比……癸水虽然不生身，但是在此命局中确占了很大的比例。
        // 分析命局的衰旺实际上就是敌我双方的力量大小，到了一定程度才能顺从」
        val e4 = r("癸丑", "辛酉", "乙丑", "丁亥")
        assertEquals("日柱乙丑属甲子旬——旬空戌亥（局中时支亥空亡）", e4.xunKongNote)
        assertEquals("身弱", e4.wangShuai)
        assertEquals("第七章·一：月令为命局干支旺衰之主宰——乙木生酉月，令为日主之官杀，以弱论：日主弱", e4.wangShuaiNote)
        // 年干癸与日干乙隔月干辛——不直接生身（天干作用以相邻二干论）
        assertEquals(listOf("辛生癸·力大（同性相生力大）"), e4.ganGuanXi[0].actions)
        // 格局与师断不合（第十章四节·一（一）3 落地后由合转不合）：时支亥（印）空亡——「分析旺衰时不予考虑」，引擎不以力论；
        //   师不從之由是年干癸水印星「生于酉月旺又坐下有根……在此命局中确占了很大的比例」（隔位而旺之印星亦计敌我之力）——
        //   引擎基线干须贴日干方为有力，故作从弱格（格局核对见「第九章二 从格之判」）
        assertEquals("从弱格·从官杀、从财", e4.geJu)
        assertTrue(e4.geJuNotes[0], e4.geJuNotes[0].contains("时支亥（空亡——等于没有，分析旺衰时不予考虑，看成弱（第十章四节·一（一）3））"))
        assertTrue(e4.ganGuanXi[1].actions.any { it.startsWith("辛克乙") })
        // 例5（乾 乙卯 癸未 乙卯 壬午）：「月令未土二次受伤不旺，时支午火又被时干壬水克伤，这样一来午火泄日支卯木之力就减弱，
        // 乙木日元反旺」——坐下卯木一次受伤（卯未互制）而得月干癸水生身，以身旺论
        val e5 = r("乙卯", "癸未", "乙卯", "壬午")
        assertEquals("日柱乙卯属甲寅旬——旬空子丑", e5.xunKongNote)
        assertEquals("二次受制", e5.ld("月支未").zhiZhi)
        assertTrue(e5.ld("时支午").events.any { it == "时干壬水克时支午火（同柱干克支） → 受克（减力）" })
        assertEquals("受制一次", e5.ld("日支卯").zhiZhi)
        assertEquals("身旺", e5.wangShuai)
    }
    @Test
    fun `第七章八 衰旺之度 生于官杀月最衰 依次伤食月财月 印比月最旺 余字同日主论`() {
        // 「分析日元与月令的生克关系时，衰旺的程度分别为生于官杀月、依次为生于伤食月、生于财（才）月，生于印比月最旺。
        //   其余干支分析衰旺时也同日元一样分析，与日元为平等的」——以木令言之
        assertEquals(0, YunBoCalculator.shuaiWangDu(Element.EARTH, Element.WOOD)) // 土生于木月——官杀
        assertEquals(3, YunBoCalculator.shuaiWangDu(Element.FIRE, Element.WOOD)) // 火生于木月——印
        assertEquals(2, YunBoCalculator.shuaiWangDu(Element.METAL, Element.WOOD)) // 金生于木月——财
        assertEquals(1, YunBoCalculator.shuaiWangDu(Element.WATER, Element.WOOD)) // 水生于木月——伤食
        assertEquals(3, YunBoCalculator.shuaiWangDu(Element.WOOD, Element.WOOD)) // 木生于木月——比劫
        // 五态强弱之序随之：旺＞相＞囚＞休＞死（克令者囚强于生令者休）
        assertEquals(listOf(0, 1, 2, 3, 4), listOf(WangXiang.WANG, WangXiang.XIANG, WangXiang.QIU, WangXiang.XIU, WangXiang.SI).map { it.rank })
        // 例（坤 壬寅 甲辰 乙未 丁亥）：「月令辰土空亡，乙木日元生于寅年旺……日元乙木太旺必从旺，时支丁火在寅年也很旺
        // 必是从旺用伤食。只有伤食旺于月令并且泄身有力时才可能从强用伤食」——从旺之判待授，引擎作身旺
        val e = YunBoCalculator.analyze(chart("壬寅", "甲辰", "乙未", "丁亥"), null)
        assertEquals("日柱乙未属甲午旬——旬空辰巳（局中月支辰空亡）——月令辰空亡，以年支寅为令", e.xunKongNote)
        assertEquals("身旺", e.wangShuai)
        assertEquals(
            listOf(
                "衰旺之度（第七章·八）：分析日元与月令的生克关系——生于官杀月最衰，依次生于伤食月、生于财（才）月，生于印比月最旺；" +
                    "其余干支分析衰旺时也同日元一样分析，与日元为平等的",
                "日主乙木：令为日主之印比——最旺",
                "年干壬水·令为之伤食·次衰；年支寅木·令为之印比·最旺；月干甲木·令为之印比·最旺；月支辰土·令为之官杀·最衰；" +
                    "日干乙木·令为之印比·最旺；日支未土·令为之官杀·最衰；时干丁火·令为之印比·最旺；时支亥水·令为之伤食·次衰",
            ),
            e.wangDuNotes,
        )
    }

    @Test
    fun `第七章九 弱极或旺极必从 凡事有度 天生哑子例`() {
        // 「弱可扶，强可抑，弱极或旺极必从，否则为以卵击石。但是凡事有度」；天生哑子例（戊申 庚申 庚申 甲申，从旺格）：
        // 「时干甲木弱而无根必从旺……局中庚金用神旺极，无伤食来泄反而不吉，伤食为口才，金主肺。肺司声，伤食为忌故为哑子」
        val e = YunBoCalculator.analyze(chart("戊申", "庚申", "庚申", "甲申"), null)
        assertEquals("日柱庚申属甲寅旬——旬空子丑", e.xunKongNote)
        assertEquals("身旺", e.wangShuai) // 月令申金帮扶而不受制（「此命局为从旺」——格局从强格·从比，见下）
        // 金六字当令、局中无火——亢乘·金旺无火
        assertEquals(6, e.wuXing.items.first { it.element == Element.METAL }.count)
        assertEquals(listOf("亢乘·金旺无火·亢极易折"), e.wuXing.shiHeng.map { "${it.type.chinese}·${it.phrase}" })
        // 「时干甲木弱而无根」——甲木生于申月：令为之官杀，最衰；局中无水木之根（甲木一字）
        assertEquals(0, YunBoCalculator.shuaiWangDu(Element.WOOD, Element.METAL))
        assertEquals(1, e.wuXing.items.first { it.element == Element.WOOD }.count)
        // 〔第十章四节十一·论格局高低 8「用神旺有一定限度，过旺者为物极必反，格局反而不高」——同盘重出（2026-12-26 到）：「此命局为从旺，局中庚金旺极，
        //   无伤食来泄反而不吉」；从强格注自此缀一条——日主之五行当令而满亢乘之数（KANG_CHENG_MIN_COUNT）、局中无食伤来泄者，记「用神旺极，物极必反」
        //   （只列事实，格局高低不判）；全量按盘配对，注文之变者唯此一盘〕
        assertEquals("从强格·从比", e.geJu) // 「（从旺格）」
        assertTrue(
            e.geJuNotes[0],
            e.geJuNotes[0].endsWith("生扶6字（年干戊、年支申、月干庚、月支申、日支申、时支申），财官皆无力——时干甲——从强格·从比。"),
        )
        assertTrue(
            e.geJuNotes[1],
            e.geJuNotes[1].endsWith("从比主富，主人富甲一方。惟金当令而6字、局中无食伤来泄——用神旺极，物极必反（第七章·九「局中庚金用神旺极，无伤食来泄反而不吉」、第十章四节·（十一）8「用神旺有一定限度，过旺者为物极必反，格局反而不高」）——格局高低不判。"),
        )
        // 局中有食伤、或日主之五行未满亢乘之数者不缀此条——二节二例2 海伦某女（从强格·从比，食伤月干丙、日支午；木四字）
        val h0 = YunBoCalculator.analyze(chart("甲寅", "丙寅", "甲午", "乙丑"), null)
        assertEquals("从强格·从比", h0.geJu)
        assertTrue(h0.geJuNotes[1], h0.geJuNotes[1].endsWith("从比主富，主人富甲一方。") && !h0.geJuNotes[1].contains("物极必反"))
    }

    @Test
    fun `第八章一二 用神忌神 身旺格或从弱格用财官伤 身弱格或从强格用印比 忌神与之相对`() {
        fun r(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 例1（乾 癸巳 甲子 丁酉 甲辰，辰巳空，身弱用印比）：「此命身弱，甲木生身为用神，癸水、子水在局中生甲木为忌神启用神作用，
        // 但是应为忌神」「日支酉金财星弱」「酉金生子水使巳火直接受伤，巳火为命主的比肩同事」
        val e = r("癸巳", "甲子", "丁酉", "甲辰")
        assertEquals("日柱丁酉属甲午旬——旬空辰巳（局中时支辰空亡）", e.xunKongNote) // 年支巳不以空亡论——太岁不能空（第十章四节·一（一）1）
        // 月干甲（印）为令子水所生而生日元（化官生身）——同式三例二弱一旺（六例3 断反旺），引擎从众以弱论：此例师断「身弱用印比」✓
        //   〔2027-01-02：六例3 同盘重出后，引擎唯于**代令**（月令空亡以年支为令）以旺论；月令本位者如此例仍从众以弱论〕
        assertEquals("身弱", e.wangShuai)
        assertTrue(
            e.wangShuaiNote,
            e.wangShuaiNote.startsWith("第七章·一：月令为命局干支旺衰之主宰——丁火生子月，令为日主之官杀，以弱论（月干甲（印星）为令子水所生而生日元") &&
                e.wangShuaiNote.endsWith("引擎唯于代令以旺论（【基线，待师示】）；月令本位者从众以弱论，待师示）：日主弱"),
        )
        assertEquals(
            listOf(
                "第八章·一、二：用神——身旺格或从弱格：抑制日元旺的财、官、伤为用神；身弱格或从强格：扶持日元的印枭、比劫为用神；忌神与之相对。" +
                    "本局身弱格：用神为印枭、比劫（扶持日元），忌神为财、官、伤；若为从弱格则反是（用财、官、伤，忌印枭、比劫）——从格之判待授。",
                "印枭·比劫（扶持日元）：年支巳（劫财）、月干甲（正印）、时干甲（正印）",
                "财·官·伤（抑制日元）：年干癸（七杀）、月支子（七杀）、日支酉（偏财）、时支辰（伤官）",
            ),
            e.yongShenNotes,
        )
        // 「甲木生身为用神」——月干、时干皆贴日干而生日元
        assertEquals(listOf("甲生丁·力小（异性相生力小）"), e.ganGuanXi[1].actions)
        assertEquals(listOf("甲生丁·力小（异性相生力小）"), e.ganGuanXi[2].actions)
        // 「癸水、子水在局中生甲木」——年干癸生月干甲
        assertEquals(listOf("癸生甲·力小（异性相生力小）"), e.ganGuanXi[0].actions)
        assertTrue(e.zhiYong.any { it.text.startsWith("月支子水克年支巳火") }) // 「酉金生子水使巳火直接受伤」
        assertTrue(e.duanYu.startsWith("日主：日主弱。") && e.duanYu.endsWith("用神：印枭、比劫（身弱——第八章·一）。"))
        // 身弱用印比——第七章首例（甲午 戊辰 戊申 丁巳）：「时干丁火坐下有根生身为用，身弱用印比」
        val s0 = r("甲午", "戊辰", "戊申", "丁巳")
        assertEquals("身弱", s0.wangShuai)
        assertEquals(
            listOf(
                "第八章·一、二：用神——身旺格或从弱格：抑制日元旺的财、官、伤为用神；身弱格或从强格：扶持日元的印枭、比劫为用神；忌神与之相对。" +
                    "本局身弱格：用神为印枭、比劫（扶持日元），忌神为财、官、伤；若为从弱格则反是（用财、官、伤，忌印枭、比劫）——从格之判待授。",
                "印枭·比劫（扶持日元）：年支午（正印）、月干戊（比肩）、时干丁（正印）、时支巳（偏印）",
                "财·官·伤（抑制日元）：年干甲（七杀）、日支申（食神）",
                "另列（五行之名虽为比劫、印枭而不帮扶）：月支辰（比肩——辰丑不帮扶戊己土）",
            ),
            s0.yongShenNotes,
        )
        assertTrue(s0.duanYu.endsWith("用神：印枭、比劫（身弱——第八章·一）。"))
        // 身旺格用财官伤——第七章例一（庚子 癸未 戊寅 壬子，戊土属旺）
        val w = r("庚子", "癸未", "戊寅", "壬子")
        assertEquals("身旺", w.wangShuai)
        assertEquals(
            "财·官·伤（抑制日元）：年干庚（食神）、年支子（正财）、月干癸（正财）、日支寅（七杀）、时干壬（偏财）、时支子（正财）",
            w.yongShenNotes[1],
        )
        assertEquals("印枭·比劫（扶持日元）：月支未（劫财）", w.yongShenNotes[2])
        assertTrue(w.yongShenNotes[0], w.yongShenNotes[0].contains("本局身旺格：用神为财、官、伤（抑制日元），忌神为印枭、比劫；若为从强格则反是"))
        assertTrue(w.duanYu.endsWith("用神：财、官、伤（身旺——第八章·一）。"))
        // 〔第十章四节十一·论格局高低 7「官、财为用在年上者多享父母或前辈之福，在日时多为自己奋斗中晚年发福者」之例——同盘重出（2026-12-26 到）：
        //   「此命身旺。局中财生官为用力大，行吉运时必大发。财官在日时必是先贫后富之人。」——较前出：「局中财生官为用」作「为用力大」，增「财官在日时必是
        //   先贫后富之人」；身旺、身旺格（扶抑）同前——判法与核对数无改〕
        assertEquals("身旺格（扶抑）", w.geJu) // 「此命身旺」——用神取财、官、伤
        assertEquals("日柱戊寅属甲戌旬——旬空申酉", w.xunKongNote) // 「（申酉空）」——局中无空亡之支
        assertTrue("${w.kongWangNotes}", w.kongWangNotes.isEmpty())
        assertEquals("时支子水生日支寅木·力大（同性相生力大）", w.zhiYong.first { it.pair == "日支寅—时支子" }.text) // 「局中财生官为用力大」——正财生七杀
        assertEquals(listOf("时支子 泄（减力）", "日支寅 得生"), w.zhiYong.first { it.pair == "日支寅—时支子" }.effects)
        assertEquals("不受制", w.ld("日支寅").zhiZhi) // 「财官在日时」——官在日支
        assertEquals("不受制", w.ld("时支子").zhiZhi) // 财在时柱
        assertEquals("受制一次", w.ld("年支子").zhiZhi) // 年支子亦正财——为月支未所克（又得年干庚之生）；月干癸亦正财——与日干相合：师曰「财官在日时」，此二字何以不与，待师示
        assertEquals(listOf("戊癸相合·合化火（五十之合）——命局相邻二干不以化论，相合为互绊", "戊克癸·力小（异性相克力小）"), w.ganGuanXi[1].actions)
        // 「行吉运时必大发」「先贫后富」「享父母或前辈之福」「中晚年发福」——运断、应事与宫位应期之法，不判
        // 辰丑之于戊己土、未戌之于庚辛金——五行之名虽为比劫、印枭而不帮扶，另列（例十三、五例1 皆身弱，扶组居次行）
        assertEquals(
            listOf(
                "印枭·比劫（扶持日元）：年支戌（比肩）、时干戊（比肩）、时支午（正印）",
                "财·官·伤（抑制日元）：年干庚（食神）、月干甲（七杀）、月支申（食神）",
                "另列（五行之名虽为比劫、印枭而不帮扶）：日支辰（比肩——辰丑不帮扶戊己土）",
            ),
            r("庚戌", "甲申", "戊辰", "戊午").yongShenNotes.drop(1),
        )
        assertEquals(
            listOf(
                "印枭·比劫（扶持日元）：年支申（劫财）、日支丑（偏印）",
                "财·官·伤（抑制日元）：年干丙（正官）、月干乙（偏财）、时干癸（食神）、时支巳（正官）",
                "另列（五行之名虽为比劫、印枭而不帮扶）：月支未（偏印——未戌不生金）",
            ),
            r("丙申", "乙未", "辛丑", "癸巳").yongShenNotes.drop(1),
        )
        assertEquals(3, r("甲午", "甲戌", "丁酉", "癸卯").yongShenNotes.size) // 例二十一（身弱）：扶、抑两组，无另列
    }

    @Test
    fun `第八章例二 王市长 己亥丁丑丁未壬寅 身弱用印比 未土为丁火强根为用 年干己土克亥水`() {
        // 「此命身弱，未土为丁火强根为用，年干己土克亥水大吉，己土为忌神启用神作用，己土受制时定会有工作不顺。」
        val e = YunBoCalculator.analyze(chart("己亥", "丁丑", "丁未", "壬寅"), null)
        assertEquals("身弱", e.wangShuai)
        assertTrue(e.wangShuaiNote, e.wangShuaiNote.contains("月支丑在局中受制一次") && e.wangShuaiNote.endsWith("仍以弱论：日主弱"))
        // 「未土为丁火强根为用」——丁未为天干通根身库；未一次受伤（丑未冲）而无印星之干生身，故仍弱而未为用
        // 通根身库四柱皆强根；然身库之根不入「坐下之根则旺」——例七（癸丑）日支不受制而师断身弱
        assertTrue(YunBoCalculator.shenKuGen(HeavenlyStem.DING, EarthlyBranch.WEI) && !YunBoCalculator.zuoXiaGen(HeavenlyStem.DING, EarthlyBranch.WEI))
        assertTrue(YunBoCalculator.shenKuGen(HeavenlyStem.BING, EarthlyBranch.XU) && YunBoCalculator.shenKuGen(HeavenlyStem.REN, EarthlyBranch.CHEN))
        assertTrue(YunBoCalculator.shenKuGen(HeavenlyStem.GUI, EarthlyBranch.CHOU) && !YunBoCalculator.shenKuGen(HeavenlyStem.DING, EarthlyBranch.CHOU))
        assertEquals("身弱", YunBoCalculator.analyze(chart("癸酉", "丁巳", "癸丑", "戊午"), null).wangShuai)
        assertEquals("受制一次", e.zhiLiDu.first { it.label == "日支未" }.zhiZhi)
        assertEquals(
            listOf(
                "第八章·一、二：用神——身旺格或从弱格：抑制日元旺的财、官、伤为用神；身弱格或从强格：扶持日元的印枭、比劫为用神；忌神与之相对。" +
                    "本局身弱格：用神为印枭、比劫（扶持日元），忌神为财、官、伤；若为从弱格则反是（用财、官、伤，忌印枭、比劫）——从格之判待授。",
                "印枭·比劫（扶持日元）：月干丁（比肩）、日支未（食神——通根身库·强根）、时支寅（正印）",
                "财·官·伤（抑制日元）：年干己（食神）、年支亥（正官）、月支丑（食神）、时干壬（正官）",
            ),
            e.yongShenNotes,
        )
        // 「年干己土克亥水大吉」「己土为忌神启用神作用」——年干己土（食神，忌神）克年支亥水（官星，忌神）
        assertEquals("年干己土克年支亥水·力大（同性）——天干作用地支，年支亥减力", e.tongZhuNotes.first { it.startsWith("年干己") })
        assertTrue(e.duanYu.endsWith("用神：印枭、比劫（身弱——第八章·一）。"))
    }

    @Test
    fun `第八章二例一 北京鹏某 甲寅己巳丙子庚寅 身旺用财官伤 年干甲木合绊己土`() {
        // 「丙火日元生于巳月旺，年支寅木又生巳火，丙火日元旺无疑，日支子水及时干庚金在局中弱，属身旺用财官伤。
        //   己土伤官生于巳月旺可以泄身为用，惜年干甲木合绊己土不吉，己土被绊此命克子女。实际此人之夫患有无精症怎能有子。
        //   年干甲木启忌神作用太大，很难有子女。」——讲义标「从旺格」，而文曰「属身旺用财官伤」（甲木为忌神，即身旺忌印之证）
        val e = YunBoCalculator.analyze(chart("甲寅", "己巳", "丙子", "庚寅"), null)
        assertEquals("日柱丙子属甲戌旬——旬空申酉", e.xunKongNote)
        assertEquals("身旺", e.wangShuai)
        assertTrue(e.wangShuaiNote, e.wangShuaiNote.contains("月支巳在局中受制一次") && e.wangShuaiNote.contains("属旺（第七章例一）"))
        assertEquals(
            listOf(
                "第八章·一、二：用神——身旺格或从弱格：抑制日元旺的财、官、伤为用神；身弱格或从强格：扶持日元的印枭、比劫为用神；忌神与之相对。" +
                    "本局身旺格：用神为财、官、伤（抑制日元），忌神为印枭、比劫；若为从强格则反是（用印枭、比劫，忌财、官、伤）——从格之判待授。",
                "财·官·伤（抑制日元）：月干己（伤官）、日支子（正官）、时干庚（偏财）",
                "印枭·比劫（扶持日元）：年干甲（偏印）、年支寅（偏印）、月支巳（比肩）、时支寅（偏印）",
            ),
            e.yongShenNotes,
        )
        // 「年支寅木又生巳火」（寅巳在命局中相见论生）；「惜年干甲木合绊己土」——忌神（甲木·印）合绊用神（己土·伤官）
        assertTrue(e.zhiYong.any { it.pair == "年支寅—月支巳" && it.text.startsWith("寅木生巳火") })
        assertTrue(e.ganGuanXi[0].actions.first().startsWith("甲己相合") && e.ganGuanXi[0].actions.first().endsWith("相合为互绊"))
        assertTrue(e.duanYu.endsWith("用神：财、官、伤（身旺——第八章·一）。"))
    }

    @Test
    fun `第八章二例二 医院田某 戊申癸亥甲午丁卯 身旺用财官伤 申金生亥水泄戊土为用神启了忌神作用`() {
        // 「甲木日元生于亥月旺，年支申金生月令亥水，甲木日元旺，申金虽为甲木官星但生亥水，泄戊土不吉为用神启了忌神作用，
        //   申金为官此命婚姻不顺。实际此人离婚至今未再婚。」——用神（申金·官）生忌神（亥水·印）、泄用神（戊土·财）之链，待授
        val e = YunBoCalculator.analyze(chart("戊申", "癸亥", "甲午", "丁卯"), null)
        assertEquals("日柱甲午属甲午旬——旬空辰巳", e.xunKongNote)
        assertEquals("身旺", e.wangShuai)
        assertEquals(
            "第七章·二：月令帮扶日元——甲木生亥月，令为日主之印枭，决定了日干有50%的旺之可能；月支亥在局中不受制——日干以旺论（第七章·二·4）：日主旺",
            e.wangShuaiNote,
        )
        assertTrue(e.zhiYong.any { it.pair == "年支申—月支亥" && it.text.startsWith("年支申金生月支亥水") }) // 「年支申金生月令亥水」
        assertEquals(
            listOf(
                "第八章·一、二：用神——身旺格或从弱格：抑制日元旺的财、官、伤为用神；身弱格或从强格：扶持日元的印枭、比劫为用神；忌神与之相对。" +
                    "本局身旺格：用神为财、官、伤（抑制日元），忌神为印枭、比劫；若为从强格则反是（用印枭、比劫，忌财、官、伤）——从格之判待授。",
                "财·官·伤（抑制日元）：年干戊（偏财）、年支申（七杀）、日支午（伤官）、时干丁（伤官）",
                "印枭·比劫（扶持日元）：月干癸（正印）、月支亥（偏印）、时支卯（劫财）",
            ),
            e.yongShenNotes,
        )
    }

    @Test
    fun `第八章三例一 河北王某 戊申丁巳辛丑庚寅 月令巳火空亡以年支申金为令 月干丁火被年干戊土化泄 庚金盖头克寅`() {
        // 「用神与忌神有时会在局中启两重作用，即启好作用又启坏作用，分析时视命局组合而定。」
        // 「月令巳火空亡，以年支申金为令。辛金日元生于申年旺，月干丁火被年干戊土化泄克身力微，时支寅支生于申月弱又被庚金
        //   盖头克伤，辛金日元从强。庚金克坐下寅木是本命局的关键，有的书中说天干对地支的作用力小是不对的，天干与地支是对立统一。
        //   他们之间的作用是相互同等的。局中丁火官星克日元辛金为忌但力很小，丁火又被戊土化泄官星被制此命为官。」
        val e = YunBoCalculator.analyze(chart("戊申", "丁巳", "辛丑", "庚寅"), null)
        assertEquals("日柱辛丑属甲午旬——旬空辰巳（局中月支巳空亡）——月令巳空亡，以年支申为令", e.xunKongNote)
        assertEquals("月令巳空亡——以年支申为令·秋（金旺）", e.wuXing.monthNote)
        assertEquals("身旺", e.wangShuai) // 代令申金（劫财）帮扶，为月支巳（空亡）所合绊不计——不受制；师断从强格（从格之判待授）
        assertTrue(
            e.wangShuaiNote,
            e.wangShuaiNote.startsWith("第七章·二：月令帮扶日元——辛金以年支申为令（月令巳空亡），令为日主之比劫，决定了日干有50%的旺之可能；年支申在局中不受制——日干以旺论"),
        )
        // 「月干丁火被年干戊土化泄」——相邻二干相生，生者被化泄
        assertEquals(listOf("月干丁生年干戊——丁火生戊土，月干丁火被年干戊土化泄"), e.ganHuaNotes)
        // 「时支寅支……又被庚金盖头克伤」「庚金克坐下寅木是本命局的关键」——同柱干克支
        assertEquals("时干庚金克时支寅木·力大（同性）——天干作用地支，时支寅减力", e.tongZhuNotes.first { it.startsWith("时干庚") })
        assertEquals("受制一次", e.zhiLiDu.first { it.label == "时支寅" }.zhiZhi)
        // 用神忌神（身旺格之读；师断从强格则反是——庚金克寅木于从强为用神制忌神）
        assertEquals(
            listOf(
                "财·官·伤（抑制日元）：月干丁（七杀）、月支巳（正官）、时支寅（正财）",
                "印枭·比劫（扶持日元）：年干戊（正印）、年支申（劫财）、日支丑（偏印）、时干庚（劫财）",
            ),
            e.yongShenNotes.drop(1),
        )
        // 八·一例一（癸巳 甲子 丁酉 甲辰）：「癸水、子水在局中生甲木」——年干癸生月干甲，年干癸水被月干甲木化泄
        assertEquals(
            "年干癸生月干甲——癸水生甲木，年干癸水被月干甲木化泄",
            r0("癸巳", "甲子", "丁酉", "甲辰").ganHuaNotes.first(),
        )

        // 三例2（坤 己未 丙寅 庚申 癸未，子丑空，从弱格）：「日支申金二次受伤无力帮身，年干己土又不生庚金，庚金日元从弱。
        //   局中年干己土正印泄丙火官星不吉，母有官灾。……此命局关键组合寅木冲申金生丙火大吉，但寅木生丙火的同时也可使己土
        //   增力不吉。从母亲的角度寅木是母亲的官星……如果不懂此方法有的人就会把此命局看成身弱格。」
        val q = r0("己未", "丙寅", "庚申", "癸未")
        assertEquals("日柱庚申属甲寅旬——旬空子丑", q.xunKongNote)
        assertEquals("身弱", q.wangShuai) // 令为日主之财而不受制；师断从弱格（从格之判待授）
        // 「日支申金二次受伤」——月支寅冲之（寅当令，申受伤）、时支未藏火克之；制神未受伤——日支之力尽失，不为根
        assertEquals("二次受制", q.ld("日支申").zhiZhi)
        assertTrue(q.zhiYong.any { it.pair == "月支寅—日支申" && it.text.startsWith("寅申相冲") && it.text.contains("日支申弱，受伤") })
        assertTrue(q.zhiYong.any { it.pair == "时支未—日支申" && it.text.startsWith("时支未土克日支申金") && it.text.contains("未戌土之中藏火，克金") })
        assertTrue(q.riZhiNote, q.riZhiNote.startsWith("日支申金在局中受伤2次（受制2）——日支二次受制时，日支之力尽失（第七章·四）；然受伤之程度"))
        assertTrue(q.duanYu.contains("日支：日支之力尽失（在局中受伤二次——第七章·四）。"))
        // 「年干己土又不生庚金」——年干与日干隔月干，不直接生身（天干作用以相邻二干论）
        assertEquals("己（年干）—丙（月干）", q.ganGuanXi[0].pair)
        assertEquals("丙（月干）—庚（日干）", q.ganGuanXi[1].pair)
        assertTrue(q.ganGuanXi.none { g -> g.pair.contains("己（年干）") && g.pair.contains("庚（日干）") })
        // 「年干己土正印泄丙火官星」——月干丙生年干己，丙火被化泄；「寅木生丙火」——月支寅生月干丙
        assertEquals("月干丙生年干己——丙火生己土，月干丙火被年干己土化泄", q.ganHuaNotes.first())
        assertTrue(q.huaNotes.contains("月支寅生月干丙——寅木生丙火，月支寅木被月干丙火化泄"))
    }

    @Test
    fun `第八章四例一 上集镇张某 癸未戊午丙辰庚寅 月令午二次受制 时干庚金克时支寅木`() {
        // 「分析命局，对局中用神、忌神分析同等重要，吉凶大小视作用大小而定。」「此命局为从弱格，寅木为局中最大的忌神。
        //   时支庚金才星虽不旺但是在局中克寅木作用非凡，偏才为用财发必大，此人为几百万富翁。」（「时支庚金」当作「时干庚金」）
        val e = YunBoCalculator.analyze(chart("癸未", "戊午", "丙辰", "庚寅"), null)
        assertEquals("日柱丙辰属甲寅旬——旬空子丑", e.xunKongNote)
        assertEquals("身弱", e.wangShuai) // 月令午（劫财）二次受制（午未合绊午减力、日支辰泄午）；师断从弱格（从格之判待授）
        assertEquals("二次受制", e.ld("月支午").zhiZhi)
        assertEquals("时干庚金克时支寅木·力大（同性）——天干作用地支，时支寅减力", e.tongZhuNotes.first { it.startsWith("时干庚") })
        assertTrue("${e.yongShenNotes[0]}", e.yongShenNotes[0].contains("本局从弱格·从食伤（从儿）：用神为财、官、伤（抑制日元），忌神为印枭、比劫")) // 2026-12-31 fix ebd34c3 前，从格之盘此句作「本局身弱格：用神为印枭、比劫」
        // 四例2（上集镇章某 甲辰 癸酉 戊辰 壬子，戌亥空，从弱格）：「辰土不帮戊土，此命局为从弱格。局中财星虽旺但是此人不富，
        //   仅温饱而以。因为财星在局中所起的好作用不大，月干癸水财星被年干甲木化，日支辰土又和时支子水互绊，用神相战怎能富贵。」
        val z = YunBoCalculator.analyze(chart("甲辰", "癸酉", "戊辰", "壬子"), null)
        assertEquals("日柱戊辰属甲子旬——旬空戌亥", z.xunKongNote)
        assertEquals("身弱", z.wangShuai)
        assertEquals("第七章·一：月令为命局干支旺衰之主宰——戊土生酉月，令为日主之食伤，以弱论：日主弱", z.wangShuaiNote)
        assertEquals("月干癸生年干甲——癸水生甲木，月干癸水被年干甲木化泄", z.ganHuaNotes.first()) // 「月干癸水财星被年干甲木化」
        assertTrue(z.zhiYong.any { it.pair == "日支辰—时支子" && it.text.startsWith("子辰合绊") && it.text.contains("两方均减力") }) // 「互绊」
        assertEquals("另列（五行之名虽为比劫、印枭而不帮扶）：年支辰（比肩——辰丑不帮扶戊己土）、日支辰（比肩——辰丑不帮扶戊己土）", z.yongShenNotes[3])
        // 四例3（古代刘中堂命造 甲子 丙寅 己丑 甲子，午未空，讲义标「从弱格」）：「己土日元生于寅月弱，但有月干丙火化官生身，
        //   此命身弱。官有印化而生身，此命为高官。时干甲木合身不吉，一但丙火被制时必有官灾。」
        val l = YunBoCalculator.analyze(chart("甲子", "丙寅", "己丑", "甲子"), null)
        assertEquals("日柱己丑属甲申旬——旬空午未", l.xunKongNote)
        assertEquals("身弱", l.wangShuai)
        assertEquals(
            "第七章·一：月令为命局干支旺衰之主宰——己土生寅月，令为日主之官杀，以弱论" +
                "（月干丙（印星）为令寅木所生而生日元——官有印化而生身：第八章例一「此命身弱，甲木生身为用神」、四例3「化官生身，此命身弱」；" +
                "第七章·六例3 甲寅 丁卯 己酉 庚午 同式而月令空亡、以年支为令——师断「己土反旺」，引擎唯于代令以旺论（【基线，待师示】）；月令本位者从众以弱论，待师示）：日主弱",
            l.wangShuaiNote,
        )
        // 「时干甲木合身不吉」——甲己相合互绊
        assertTrue(l.ganGuanXi[2].actions.first().startsWith("甲己相合"))
        assertTrue(l.yongShenNotes[1].contains("月干丙（正印）"))
        // 四例4（上集镇王某 壬子 壬寅 辛卯 庚寅，午未空，从弱格）：「时干庚金虚浮无根帮身力弱，此命只能从弱。寅木财星虽旺
        //   但是泄壬水用神起了坏作用，用神相战格局不高。局中财化子女星，无子的原因在妻子……」
        val w4 = YunBoCalculator.analyze(chart("壬子", "壬寅", "辛卯", "庚寅"), null)
        assertEquals("日柱辛卯属甲申旬——旬空午未", w4.xunKongNote)
        assertEquals("身弱", w4.wangShuai)
        assertEquals("第七章·一：月令为命局干支旺衰之主宰——辛金生寅月，令为日主之财，以弱论：日主弱", w4.wangShuaiNote)
        assertEquals("日干辛生月干壬——辛金生壬水，日干辛金被月干壬水化泄", w4.ganHuaNotes.first()) // 时干庚金虚浮、日干泄于壬
        assertEquals(listOf("月干壬坐月支寅——壬水生寅木，寅木当令旺，壬水被寅木旺化"), w4.huaNotes) // 「寅木……泄壬水」——寅当令，曰旺化
    }

    @Test
    fun `第九章一 扶抑格病药取用 旺病在印取财病在比劫取官杀 弱病在官杀食伤取印病在财取比劫`() {
        fun r(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 例1（上集镇陈某 丙戌 庚子 壬申 壬寅，戌亥空，身旺用财官伤）：「壬水日元生于子月旺，日支申金，月干庚金生身，时干壬水帮身，
        //   壬水日元身旺。年干丙火坐下戌土可克庚金，年支戌土克子水有力，时支寅木泄壬水冲申金为用神。子水、庚金、申金、壬水为忌神。」
        val e = r("丙戌", "庚子", "壬申", "壬寅")
        // 第十章四节·一（一）1「空亡在年支出现不为空，年支为太岁……太岁不能空，不以空亡而论」——年支戌不以空亡论，
        // 其克月支子照计（师曰「年支戌土克子水有力」✓——原「空亡之支不制人」基线之五反例皆年支落旬空者，至此皆有其解）；
        // 子得日支申申子合绊之生，既逢生又受制相抵，净受伤 0，仍以旺论；第十章四节·四例2 落地后并计月干庚金生同柱之月支子
        //   （「干生支则支得生」——「月干庚金生身」之外亦生其坐支），得生 2
        assertEquals("日柱壬申属甲子旬——旬空戌亥", e.xunKongNote)
        assertEquals(listOf("年支戌虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"), e.kongWangNotes)
        assertEquals("身旺", e.wangShuai)
        assertTrue(
            e.wangShuaiNote,
            e.wangShuaiNote.contains("月支子在局中不受制（力度簿计受制一次、得生2——既逢生又受制，作用相互抵消，净受伤0次：第七章·七）——日干以旺论"),
        )
        assertEquals("年支戌土克月支子水·力大（同性相克力大）", e.zhiYong.first { it.pair == "年支戌—月支子" }.text)
        assertEquals(listOf("月支子 受克（减力）", "月支子 增力"), e.zhiYong.flatMap { it.effects }.filter { it.startsWith("月支子") })
        assertEquals(
            listOf(
                "财·官·伤（抑制日元）：年干丙（偏财）、年支戌（七杀）、时支寅（食神）", // 「为用神」
                "印枭·比劫（扶持日元）：月干庚（偏印）、月支子（劫财）、日支申（偏印）、时干壬（比肩）", // 「为忌神」
            ),
            e.yongShenNotes.drop(1),
        )
        // 病：印二（庚、申）、比劫二（子、壬）相当——财官伤皆可为用
        assertEquals(
            "第九章·扶抑格（病药取用）：日元旺——印星2字（月干庚、日支申）、比劫2字（月支子、时干壬）；" +
                "印、比劫之多寡相当（各2字）——病在印旺生身则取财星，病在比劫多帮扶则取官杀，视命局而定（待师示）",
            e.bingYaoNote,
        )
        // 1 旺·印旺生身取财——例六（甲寅 己巳 丙子 庚寅）：印三（甲、寅、寅）、比劫一（巳）→ 取财星（时干庚）
        assertTrue(
            r("甲寅", "己巳", "丙子", "庚寅").bingYaoNote.endsWith(
                "病在印旺生身——首取财星为用（财制印，又能生官）；局中财星：时干庚",
            ),
        )
        // 4 弱·财旺取比劫——六例2（丁丑 癸丑 甲子 甲子）：财二（丑、丑）、食伤一（丁）、官杀无、比劫一（时干甲）→ 首取比劫（时干甲）；
        //   【与师断之取用不合】师断「取月干癸水及坐下子水生身为用，属身弱用印比」——局有比劫而师取印星，待师示
        assertEquals(
            "第九章·扶抑格（病药取用）：日元弱——官杀0字（局中无）、食伤1字（年干丁）、财2字（年支丑、月支丑）；" +
                "病在财星旺（财多身弱，耗日元之力）——首取比劫为用（帮身、共同制财）；局中比劫：时干甲",
            r("丁丑", "癸丑", "甲子", "甲子").bingYaoNote,
        )
        // 5 弱·食伤旺取印——第八章例二（己亥 丁丑 丁未 壬寅）：食伤三（己、丑、未）、官杀二（亥、壬）、财无 → 印星（时支寅）
        assertTrue(
            r("己亥", "丁丑", "丁未", "壬寅").bingYaoNote.endsWith(
                "病在食伤旺（泄身）——首取印星为用（制食伤、生身）；局中印星：时支寅",
            ),
        )
        // 官杀、食伤相当皆取印——第七章首例（甲午 戊辰 戊申 丁巳）：官杀一（甲）、食伤一（申）；师断「时干丁火坐下有根生身为用，身弱用印比」
        assertEquals(
            "第九章·扶抑格（病药取用）：日元弱——官杀1字（年干甲）、食伤1字（日支申）、财0字（局中无）；" +
                "病在官杀、食伤旺（克身、泄身）——首取印星为用（通关：化泄官杀、生扶日元）；局中印星：年支午、时干丁、时支巳",
            r("甲午", "戊辰", "戊申", "丁巳").bingYaoNote,
        )
        // 3 弱·官杀旺取印，无印则比劫——合成盘：壬子 壬子 丙午 癸巳（官杀五：壬、子、壬、子、癸；印无）
        val g = r("壬子", "壬子", "丙午", "癸巳")
        assertEquals("身弱", g.wangShuai)
        assertEquals(
            "第九章·扶抑格（病药取用）：日元弱——官杀5字（年干壬、年支子、月干壬、月支子、时干癸）、食伤0字（局中无）、财0字（局中无）；" +
                "病在官杀旺（克身）——首取印星为用（通关：化泄官杀、生扶日元）；局中印星：局中无——无印，亦可取比劫（日支午、时支巳）",
            g.bingYaoNote,
        )
        // 4 弱·财旺取比劫——合成盘：丙午 丁未 壬子 癸卯（壬生未月弱；财三：丙、午、丁；官杀一：月支未；食伤一：卯）→ 取比劫（子、癸）
        val c = r("丙午", "丁未", "壬子", "癸卯")
        assertEquals("身弱", c.wangShuai)
        assertEquals(
            "第九章·扶抑格（病药取用）：日元弱——官杀1字（月支未）、食伤1字（时支卯）、财3字（年干丙、年支午、月干丁）；" +
                "病在财星旺（财多身弱，耗日元之力）——首取比劫为用（帮身、共同制财）；局中比劫：日支子、时干癸",
            c.bingYaoNote,
        )
        // 旺衰待决者病药为空——现已无待决之例
    }

    @Test
    fun `第九章二 从格之判 从弱从强扶抑 诸例核对 一百五十五例相合 二十七例不合`() {
        fun g(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 师断从格而引擎亦从（六十例）——所从之五行（财／官杀／食伤、印／比）为引擎基线，与师标之名不必尽同
        // （核对表共一百八十二盘：从六十八、扶抑八十七、不合二十七——相合一百五十五例，实数之（从列之行数、扶抑列去重之数，分列相加须等于相合）；
        //   旧记「一百一十六」自 2026-12-25「续题 1 之例2 到后」起多计二（其时从四十二、扶抑五十六而记「一百」——分列之数与总盘数不误），2026-12-28 订正；
        //   更早旧记「从三十二、八十例相合」于从列差一——标与文不一者按师文计：九章例一…等；八章五例已入从列；三节八例从其标；
        //   七章七例4、十章三例一 绥凌庄某 自第十章四节·一（一）空亡填实法则落地后由扶抑转不合；四节一例二 绥凌医院张某入扶抑列——旺弱之判不合而扶抑同；
        //   四节一例四 某书中命例、四节四例二 绥凌薄某、四节三例二 广东冯某入扶抑列；四节一例五 乾、四节二例一 乾隆皇帝、四节五例5 乾 戊申 壬戌 壬申 庚戌、四节六例1 上集江某 癸丑 壬戌 甲辰 戊辰、四节七例2 伟人邓某 甲辰 壬申 戊子 庚申、四节九例1 书中命例 辛亥 庚寅 丙戌 辛卯、四节九例2 书中例坤 丙戌 丁酉 庚戌 壬午、四节十一例 泰字市冷藏厂张某 己亥 甲戌 辛巳 癸巳、四节十一·论格局高低 1 之例2 上集镇张某 壬子 壬子 庚寅 己卯、8 之又例 坤 丁巳 乙巳 庚午 丙戌入从列；2026-12-26 第十章四节·（十四）张震寰将军例落地「生扶之支为相合中减力之季令弱者，其伤以重计
        //   ——唯施于从格之判」（第十章·二「相合为双方均受伤，旺者受伤力轻，弱者受伤力重」）后，例四 戊午 甲寅 庚子 丁丑由不合转从、张震寰将军 乙卯 丙戌 乙酉 壬午入从列；四节一例三 湖南毛某＝八章例一 同盘重出，不另计；
        //   四节三例一 王市长＝例二十、八章例二 同盘重出，不另计（讲义附大运，改从坤造）；
        //   六亲作用论例3 绥凌荣某自第十章四节·四例2「干生支则支得生」落地后由不合转扶抑；四节四例三 乾 丁未 戊申 辛亥 庚寅、四节四例四 河北李某 癸丑 甲子 乙未 丙子
        //   入不合——师身旺格（扶抑）、引擎从强格；四节四例一 坤 乙未 己丑 庚寅 戊寅、四节二例二 小布什 丙戌 甲午 辛巳 壬辰入不合——师从弱格、引擎身弱格（扶抑）；
        //   四节五例4 乾 丙戌 庚子 甲辰 乙丑入不合——师从弱、引擎身旺格（扶抑）（月令子二次受制而月干庚生之，净受伤一次）；四节七例1 黑龙江王某 乙巳 庚辰 戊午 甲寅入不合——
        //   师从弱、引擎身弱格（扶抑）（年支巳、日支午各受制一次——辰晦火——犹计有力）；四节八例 泥尔河赵某 癸巳 庚申 丙午 庚寅入不合——师身弱用印比、引擎身旺格（扶抑）
        //   （日支午为坐下之根、不受制——「日主有强根」；师以月干、时干两庚耗身断弱）〔2026-12-28 改按「扶抑同」计，移入扶抑列〕；四节九例4 风尘女子 庚午 戊子 戊辰 乙卯入不合——师从弱格、引擎身旺格（扶抑）
        //   （月令子三次受制——「不足以制身、日元反旺」之基线）；四节十一例5 汪精卫 癸未 丙辰 戊申 丁巳入不合——师从弱格、引擎身弱格（扶抑）
        //   （年支未、时干丁、时支巳为有力之生扶）；第十一章一节·父母例1 学生冯某 丁巳 癸丑 壬午 壬寅入不合——师从强格、引擎从弱格·从财（令不帮扶而克泄耗皆弱——师综看敌我之力断从强）；
        //   〔2026-12-28 第十一章一节三例2 兰西县王某到后，新基线「日主无根者，时支之印衰于季令而不得生者不生日元」落地：第九章二例1 张某（＝八章四例一 上集镇张某）
        //   「时支寅木印星生于午月弱又被庚金克制，而且不生日元丙火」、第十章二节六例三「时支丑土受伤又不生辛金」由不合转从，入从列；
        //   〔2026-12-28 第十一章一节四例2 到后，以脚本互核旺衰核对之盘集与此表之盘集，发现五盘自格局核对表建立以来未入列，今补列：第十章一例一 高官林某
        //   丁未 辛亥 庚寅 己卯（「此命局为从弱格」）入从列；第九章一例1 上集镇陈某 丙戌 庚子 壬申 壬寅（「身旺用财官伤」）、第七章例三 庚戌 乙酉 己未 辛未（「属身旺」）、
        //   第十章一例2 河北董某 甲辰 己巳 庚申 丙戌（标「从弱格」而文曰「综合分析庚金日元旺」「局中只有时柱制身」，从其文〔同日随第十一章一节五例2 重出、师曰「此命从弱格易判」，改计不合，见不合之列〕）、六例3 甲寅 丁卯 己酉 庚午（「己土反旺」——
        //   扶抑同而旺衰不合，同四节一例二 绥凌医院张某之例）入扶抑列〔2027-01-02 今按：六例3 同盘重出于第十一章四节 六 无子例 续例 绥凌梁某后，引擎以「代令而化官生身者以旺论」判旺，旺衰亦合〕；四节八例 泥尔河赵某 癸巳 庚申 丙午 庚寅——师身弱用印比、引擎身旺格，亦扶抑同而旺衰不合，
        //   前与他例别计而列于不合，今同张某之例移入扶抑列（旺衰之不合仍在旺衰核对）——此表以从／扶抑之类别相合为「相合」，旺衰之不合另计；
        //   〔同日第十一章一节·父母 五例2 乾 甲辰 己巳 庚申 丙戌 重出第十章一例二 河北董某，师曰「此命从弱格易判」（标亦作「从弱格」）——
        //   此前按十章之文「综合分析庚金日元旺」计合者，改计不合：引擎依「月令三次受伤→日元反旺」作身旺格（扶抑）〕；
        //   〔2026-12-29 第十一章一节·六例7 到后，以「从列之行数＋扶抑列去重之数＋独有于不合段之盘」实数此表，发现并集 156 而三列之和 155——
        //   一盘自格局核对表建立以来未入从列：第七章五例二 上集康某 己巳 戊辰 庚寅 丁丑「此命必为从强格」。此盘在旺衰核对之循环（身旺✓）；
        //   2026-12-28 互核旺衰表与此表之盘集时，脚本以核对测试体内凡 g(…) 断言之盘皆计为此表之盘，而康某唯以「从格之判语举例」之断言（从印主名气）
        //   见于体内，遂被掩而未觉；今入从列——相合之数自此一百三十二、盘数一百五十六〕；
        //   〔2026-12-29 第十一章二节·兄弟姐妹 一例1 绥凌邓某 癸卯 乙丑 甲申 甲子「（身弱用印比）」入扶抑列——新盘：讲义此盘近世唯 1964-02-05 立春前之子时
        //   （零时至一时；日柱甲申而立春在子时之后），`chartOf` 自此于交节当日亦逐时复查——相合之数自此一百三十三、盘数一百五十七〕；
        //   〔同日第十一章二节·二 兄弟姐妹官灾 乾 丙午 丙申 辛亥 辛卯「（身弱格）」入不合——师身弱格、引擎从弱格·从官杀；盘数自此一百五十八、不合二十五〕；
        //   〔同日第十一章三节·婚姻 绥凌高某（坤）癸卯 庚申 庚子 辛巳「（从强用伤食）」入不合——师从强格、引擎身旺格（扶抑）；盘数自此一百五十九、不合二十六〕；
        //   〔同日第十一章三节·婚姻 三、外遇 绥凌于某 戊午 甲子 壬申 己未「（身旺用财官伤）」入扶抑列——新盘（讲义四柱自相矛盾，直接构造）——相合之数自此一百三十四、盘数一百六十〕；
        //   〔同日第十一章三节·婚姻 绥凌石某（坤）己酉 癸酉 乙巳 壬午「（身弱用印比）」入不合——师身弱格、引擎从弱格·从官杀、从食伤（从儿）；盘数自此一百六十一、不合二十七〕；
        //   〔同日第十一章三节·婚姻 续例 绥凌丁某（乾）乙卯 甲申 庚子 壬午「（从强用伤食）」入从列——新盘；**新基线二据此盘而落**（【基线·唯此一例所本，待师示】，唯施于从强之判，
        //   见本类「第十一章三节续例 克泄耗之干坐于衰于月令…」）：①克泄耗之干坐于衰于月令而又受伤、不得生之支者无力（年干乙坐卯）；②月支即日主之禄刃而财官皆无力者，
        //   从比不设生扶字数之限（生扶唯月支申一字）——落地前「身旺格（扶抑）」；全量快照格局之变者唯此盘；相合之数自此一百三十五、盘数一百六十二〕；
        //   〔同日第十一章三节·婚姻 四、结婚应期例 1）泥尔河刘某（乾）甲子 乙亥 乙丑 丙子「（身旺用财官伤）」入不合——师身旺格「坐下丑土、时干丙火均一次受伤可用，
        //   乙木日元旺却不从旺」、引擎从强格·从印（日支丑受制二次〔子丑合绊、日干乙克〕为无力之财）；改基线之全量实验三读皆翻合例，不落；盘数自此一百六十三、不合二十八〕；
        //   〔同日第十一章三节·婚姻 四、结婚应期例 2）乾造 戊午 庚申 丁巳 甲辰 重出（第四次：第六章·5 例十七 上集张某、第七章七例六、第十一章一节二之例2 绥凌张某）——
        //   **讲义前后两断相反**：前三见皆曰「丁火坐巳为根又有甲木生为身旺格」（标「（从弱格）」与文不合，从其文——此前在扶抑列），今曰「丁火日元生于申月弱……丁火日元从弱」——
        //   从今文计，自扶抑列移入不合（引擎仍依前三见之文：身旺、身旺格）：相合之数自此一百三十四、不合二十九〕；
        //   〔同日第十一章三节·婚姻 四、结婚应期例 3）某女教师（坤）戊申 壬戌 戊午 乙卯「（身弱用印比）」入扶抑列——新盘：阳干生于墓月以弱论，月支戌、日支午（受制一次、
        //   得生一次——「坐下午火逢时支卯木生可生日元」）为有力之生扶——身弱格（扶抑）；相合之数自此一百三十五、盘数一百六十四〕；
        //   〔同日第十一章三节·婚姻 五、离婚（坤）乙巳 庚辰 庚寅 甲申「（从强格）」入从列——新盘；**新基线「与邻干相合（互绊）之干，其生坐支之得生不计——唯施于从强之判」据此盘而落**
        //   （见本类「第十一章三节五 离婚 与邻干相合互绊之干…」）：年支巳为月支辰所晦一次、得年干乙之生一次，乙与月干庚合绊——其生巳之得生不计，巳无力；落地前「身旺格（扶抑）」；
        //   全量快照格局之变者唯此盘；相合之数自此一百三十六、盘数一百六十五〕；
        //   〔同日第十一章三节·婚姻 七、婚姻不顺例 2）绥凌史某（乾）乙卯 戊子 丙辰 乙未「（身旺用财官伤）」入扶抑列——新盘；**新基线「坐下（日支）为食伤、一次受伤犹可用
        //   而其五行不旺于（代）令者，碍从强」据此盘而落**（见本类「第十一章三节七 婚姻不顺例 坐下日支为食伤…」）：月令子空亡以年支卯为令，生扶3字皆印、局中无财官，
        //   引擎原作从强格·从印；师曰「坐下辰土晦丙火，丙火虽旺不从，身旺用财官伤」；全量快照格局之变者唯此盘；相合之数自此一百三十七、盘数一百六十六〕；
        //   〔同日第十一章三节·婚姻 七、婚姻不顺例 3）海伦周某（乾）己未 壬申 壬戌 丙午「（身弱用印比）」入扶抑列——新盘：月令申二次受伤（年支未克、日支戌克）、
        //   月干壬一次受伤（年干己克）则不为有力之印比干帮身——令二次受伤仍以弱论，身弱格（扶抑）；相合之数自此一百三十八、盘数一百六十七〕；
        //   〔2026-12-30 第十一章三节·婚姻 八、克妻二婚例 续例 绥化刘某（乾）辛亥 己亥 戊午 癸丑「（身弱用印比）」入扶抑列——新盘：时支丑空亡、其晦午之力不计，
        //   日支午（正印）唯受月支亥一次克——犹可用；相合之数自此一百三十九、盘数一百六十八〕；
        //   〔2026-12-30 第十一章三节·婚姻 九、丧妻例 税务杨某（乾）乙巳 己丑 庚辰 丙子「（身弱格）」入扶抑列——新盘：阳干生于墓月以弱论；
        //   月支丑（生扶、无伤）、日支辰（子辰合绊一次受伤犹可用）；相合之数自此一百四十、盘数一百六十九〕；
        //   〔2026-12-30 第十一章三节·婚姻 十、丧夫例 海伦周某（坤）癸巳 庚申 癸卯 癸丑「（从强格）」入从列——新盘：日支卯（食神）为月令申所克——重伤，
        //   担不起用神之力、不以伤食为用、不碍从强——**新基线「坐下日支为食伤而为月令所克者，重伤」据此盘而落**（feat de24333）；相合之数自此一百四十一、盘数一百七十〕；
        //   〔2026-12-30 第十一章三节·婚姻 十、丧夫例 续例 绥凌孙某（坤）乙未 辛巳 庚辰 丙戌「（身弱用印比）」入扶抑列——新盘：日支辰为时支戌所冲一次、犹可用；相合之数自此一百四十二、盘数一百七十一〕；
        //   〔2026-12-30 第十一章三节·婚姻 十、丧夫例 续例二（坤）己亥 癸酉 乙卯 庚辰「（身旺用财官伤）」入扶抑列——新盘：**新基线二据此盘而落**（feat a1fa00a——旺衰：令二次受伤而又泄于邻支、日主有坐下之根者以身旺论；从强：合身之官杀干坐下有根者碍从强）；相合之数自此一百四十三、盘数一百七十二〕；
        //   〔2026-12-30 第十一章三节·婚姻 十一、克夫例（坤）戊午 乙丑 丙子 己丑「（从弱格）」入从列——新盘：月干乙虚浮无根、年支午生同柱之干戊而化泄——生扶皆无力，食伤四字独多；相合之数自此一百四十四、盘数一百七十三〕；
        //   〔2026-12-30 第十一章四节·一 子女贤孝例（坤）戊寅 庚申 癸未 甲寅「（从弱格)」入从列——新盘：月令申空亡、月干庚坐申空亡——根落空亡者不计其根（feat e18c6c4），从弱格·从食伤（从儿）；相合之数自此一百四十五、盘数一百七十四〕；
        //   〔2026-12-30 第十一章四节·二 子女有文凭例 绥凌粮库杨某（乾）戊戌 乙卯 壬辰 辛丑「（身弱用印比）」入扶抑列——新盘：日柱壬辰通根身库而不入「坐下之根则旺」之列（第七章 例七「此命为身弱」）、时干辛贴日干有力生身，身弱格（扶抑）；同日判语修注——通根身库者称其根（fix 74510ba）；相合之数自此一百四十六、盘数一百七十五〕；
        //   〔2026-12-31 第十一章四节·二 子女有文凭例 续例 乾 壬子 甲辰 辛巳 丙申「取财官伤为用」「（身旺用印官伤）」入扶抑列——新盘：师身旺格、引擎身弱格，扶抑同而旺衰不合（引擎未计月令辰得日支巳之生〔第六章·8〕——计之则翻第七章例四 癸卯 乙丑 辛巳 丁酉，二例异断待师示；判语加注 fix bd4110f）；相合之数自此一百四十七、盘数一百七十六〕）；
        //   〔2026-12-31 第十一章四节·三 生男例（乾）辛亥 戊戌 乙酉 丙子「乙木日元从弱，取财官伤为用」「（从弱格）」入从列——新盘：时支子（偏印）戌月死、得日支酉之生，
        //   **「时支之印为偏印者虽得生亦不生日元」据此盘而落**（feat da312fd）；同日第十章二节九例 绥凌刘某 甲午 丁丑 乙酉 丙子「（从弱格）」自不合移入从列（此前在此测试之末以「所不及」钉其格局）、
        //   第三节·六亲作用论 例2 乙巳 壬午 壬寅 戊申「（从弱格）」自不合移入从列；第七章例二十一 甲午 甲戌 丁酉 癸卯 转从弱格（师曰从强，仍不合）；
        //   相合之数自此一百五十、盘数一百七十七〕；
        //   〔2026-12-31 第十一章四节·三 生男例 续例 坤 辛亥 乙未 甲寅 辛未「身弱用印比」入扶抑列——新盘：阳干生于墓月以弱论、日支寅比肩不受制为根，身弱格（扶抑）；子女取法增一端——局中本气无食伤者藏干之食伤亦为子女星（feat cc32e9a，据此盘而落）；相合之数自此一百五十一、盘数一百七十八〕；
        //   〔2027-01-01 第十一章四节·例（未标题序，承「四、生女例」）绥凌董某（乾）丁未 甲辰 庚子 丙子「（从弱格）」入从列——新盘：月令辰空亡等于没有、以年支未为令（未戌不生金，不以印论）且年支不邻日支不直接生身，生扶皆无力，从弱格·从官杀、从食伤（从儿）；称异——师「子水食神（儿子）」，引擎以子本气癸为伤官（地支十神之阴阳，累见待师定）；相合之数自此一百五十二、盘数一百七十九〕；
        //   〔2027-01-02 第十一章四节·例（未标题序，承「四、生女例」）绥凌史某（坤）乙巳 壬午 己未 庚午「（从强格）」入从列——新盘：**旺衰之合赖『令之同柱干克令者虚浮无根又为邻干所化泄，不任克』**（feat b0d85ce 据此盘而落——月令午为午未合绊所伤一次、月干壬所克一次〔壬无根、被年干乙化泄——不计〕，净受伤一次属旺；落地前身弱·身弱格〔扶抑〕），从强格·从印；相合之数自此一百五十三、盘数一百八十〕；
        //   〔2027-01-02 第十一章四节·例（未标题序，承「五、克子女例」）上集从某（乾）甲辰 戊辰 乙未 庚辰「（从弱格）」入从列——新盘：月令辰空亡以年支辰为令、生扶唯年干甲（不贴日干），从弱格·从财；「局中无伤食星，未土之中藏火亦为子女星」——四土所藏之食伤亦为子女星之第二例所本（feat a5058aa ①，首例 三 生男例 续例 坤 辛亥 乙未 甲寅 辛未）；称异——男命食神为子〔未藏丁〕而师云「丧一女儿」；判语加注——从财格之判语缀「从财非必富」一条（引擎之注语，引师语为据；师「局中财星旺却不为富命」「此命为何不富，无官？」其由未明言）；相合之数自此一百五十四、盘数一百八十一〕；
        //   〔2027-01-02 第十一章四节·六 无子例 藤州市王某 甲辰 戊辰 丙申 甲午「年支辰土被制不旺，丙火日元旺」「（身旺格）」入扶抑列——新盘：月令辰空亡以年支辰为令（年支与月支同字——同轮 fix 72a2e3f 正作代令，原误作月令本位），代令年支辰为年干甲所克一次、丙火无坐下之根而时支午火劫财不受制——**『代令不帮扶而被制一次（克冲合绊刑，泄伤不计），日主另有时支不受制之比劫根者以旺论』据此盘而落**（实验五读：泄伤并计翻三例2、绥凌田某二相合之例；不问根翻上集从某；最窄读唯此盘）；同轮 fix：空亡之月支不以比和帮扶论；相合之数自此一百五十五、盘数一百八十二〕）
        val congLie = listOf(
            "甲子 丁卯 壬寅 癸卯" to "从弱格·从食伤（从儿）", // 例一——师：从弱格（从弱用财伤）
            "丙子 辛丑 丙申 戊子" to "从弱格·从官杀、从财、从食伤（从儿）", // 例二——师：从财格
            "壬午 乙巳 癸未 壬戌" to "从弱格·从官杀、从财", // 例三——师：从弱格
            "丙午 庚寅 癸亥 乙卯" to "从弱格·从食伤（从儿）", // 例五——师：从弱格（日支亥二次受伤，力尽失）
            "辛未 戊戌 丙辰 戊子" to "从弱格·从食伤（从儿）", // 例十二——师：从弱（土皆泄身，局中无印）
            "癸丑 甲寅 己丑 甲子" to "从弱格·从官杀", // 例十五＝八章六例一——师：从弱（辰丑不帮戊己；全局皆为用神）
            "己巳 辛未 辛卯 戊子" to "从弱格·从官杀、从财、从食伤（从儿）", // 三例2——师：从弱（辛金无根；月干辛、时干戊虚浮无根）
            "己酉 庚午 甲子 丁卯" to "从弱格·从官杀、从食伤（从儿）", // 四例1——师：从弱（子二次受伤；卯生同柱丁火而化泄）
            "辛亥 癸巳 己酉 戊辰" to "从弱格·从财、从食伤（从儿）", // 七例2——师：从弱（令巳三次受伤无力；时干戊坐辰无根）
            "己未 丙寅 庚申 癸未" to "从弱格·从官杀、从财、从食伤（从儿）", // 八章三例2——师：从弱（申二次受伤无力帮身）
            "甲辰 癸酉 戊辰 壬子" to "从弱格·从财", // 八章四例2——师：从弱
            "壬子 壬寅 辛卯 庚寅" to "从弱格·从财、从食伤（从儿）", // 八章四例4 上集镇王某——师：从弱（时干庚虚浮无根）；第十一章一节·父母 五例1「例1：乾、」同盘重出（第三次，2026-12-28），不另计
            "癸丑 癸亥 癸丑 壬戌" to "从强格·从比", // 例八——师：从强格（丑戌互刑均受伤）
            "辛亥 庚寅 乙未 己卯" to "从强格·从比", // 例十——师：从旺格
            "壬午 庚戌 己酉 庚午" to "从强格·从比", // 例十九——师：从旺格（伤食被制）；四节十一·论格局高低 6 之例 同盘重出
            "壬寅 甲辰 乙未 丁亥" to "从强格·从比", // 八章例——师：从旺（日支未衰于月令）
            "戊申 丁巳 辛丑 庚寅" to "从强格·从比", // 八章三例一 河北王某——师：从强格（丁被戊化泄、寅被庚盖头克）；第十一章一节·父母 四例2「例2：坤、」同盘重出（2026-12-28），不另计
            "丁未 辛亥 庚寅 己卯" to "从弱格·从财", // 第十章一例一 高官林某——「此命局为从弱格」：月干辛、时干己虚浮无根；2026-12-28 补列（格局核对表建立时未入）
            "戊申 庚申 庚申 甲申" to "从强格·从比", // 九章例——师：从旺格（四节十一·论格局高低 8 之例 同盘重出——用神旺极，无伤食来泄反而不吉）
            "乙亥 戊寅 丙子 甲午" to "从强格·从印", // 九章例二（《滴天髓》命例）——师：从强格
            "壬申 庚戌 乙卯 乙酉" to "从弱格·从官杀", // 第十章二例一 蔡成勋命造——日支卯木二次受伤无力帮身，乙木日元从弱
            "甲寅 丙寅 甲午 乙丑" to "从强格·从比", // 第十章二节二例二 海伦某女——时支丑土弱而被乙木盖头克无力，伤食泄身为用，从强用伤食
            "乙巳 己卯 辛巳 庚寅" to "从弱格·从财", // 第十章二节四例一 长山乡马某——月干己土无根又被乙木、卯木克制无力生身，辛金日元从弱
            "丙申 庚寅 壬戌 丙午" to "从弱格·从财", // 第十章二节六例一 湖北召某——年干丙火克制二金，生扶皆无力，壬水日元从弱
            "丁酉 甲辰 丙寅 乙未" to "从强格·从比", // 第八章五例——师文「月令辰土……三次受制已无力，丙火日元反旺必从」（讲义标「身弱格」与文不合）
            "辛亥 丁酉 丙午 乙未" to "从强格·从比", // 第十章二节六例二 王庆提供——月令酉金三次受伤无力，年支亥水泄酉金不克日元，丙火日元从强
            "辛卯 戊戌 己丑 丙寅" to "从强格·从比", // 第十章二节七例一 绥凌粮库张某——丑戌互刑令旺者受伤力轻不计，日主偏旺，己土必从强格
            "癸未 丁巳 丙午 戊戌" to "从强格·从比", // 第十章二节七例三 上集镇某儿童张某——年干癸水弱又被坐下未土克制无力，从强用伤食
            "甲寅 乙亥 甲戌 丁卯" to "从强格·从比", // 第十章二节八例一 名模林某——甲木日元生于亥月旺相无疑，日支戌土弱而被制重，从强用伤食
            "癸未 乙卯 甲子 己巳" to "从强格·从比", // 第十章三节五例 岳飞——卯木制未大吉，从强用劫力大，局中无官必为官命（四节十一·论格局高低 5 之又例 同盘重出——己、未被制格局方成从强）
            "癸巳 癸亥 丙子 戊戌" to "从弱格·从官杀", // 第十章三节八例 乾——局中官星旺必不吉（讲义标从弱格，文曰身弱格）
            "丙午 戊戌 己未 丙寅" to "从强格·从比", // 第十章第三节·六亲作用论 例1 绥凌李某——时支寅木生于戌月弱又被丙火通关生身，己土日元从强
            "壬子 丙午 癸巳 庚申" to "从强格·从比", // 第十章第三节·六亲作用论 例5 长山彤某——月令午火空亡，癸水日元生于子年旺，从强
            "壬子 壬寅 辛巳 乙未" to "从弱格·从食伤（从儿）", // 第十章第三节·六亲作用论 例7 乾——此命局从弱格，月令寅木财星旺而逢生
            "辛亥 乙未 庚子 癸未" to "从弱格·从食伤（从儿）", // 第十章四节一例五 乾——庚金日元从弱
            "辛卯 丁酉 庚午 丙子" to "从弱格·从官杀", // 第十章四节二例一 乾隆皇帝——月令酉金羊刃三次受制，庚金日元从官（四节十一·论格局高低 5 之例 同盘重出——时支子水被制格局方成）
            "戊申 壬戌 壬申 庚戌" to "从强格·从印", // 第十章四节五例5 乾——月支戌、时支戌空亡，年干戊土被年支申金化泄已无力（申为令——旺化），壬水日元从强
            "癸丑 壬戌 甲辰 戊辰" to "从弱格·从财", // 第十章四节六例1 上集江某——月干壬水被坐下戌土克生身力微，甲木日元从弱
            "甲辰 壬申 戊子 庚申" to "从弱格·从食伤（从儿）", // 第十章四节七例2 伟人邓某——「此命从弱格」：局中无印比之字（年支辰——辰丑不帮扶戊己土）
            "辛亥 庚寅 丙戌 辛卯" to "从强格·从印", // 第十章四节九例1 书中命例——「年支亥水生月令寅木不克身，丙火日元从旺格」（寅亥合绊、月支寅增力）
            "丙戌 丁酉 庚戌 壬午" to "从弱格·从官杀", // 第十章四节九例2 书中例坤——「此命从弱」：月令酉三次受制（两戌克、丁克），戌不生金
            "己亥 甲戌 辛巳 癸巳" to "从弱格·从官杀、从食伤（从儿）", // 第十章四节十一例 泰字市冷藏厂张某——「此命从官格」（官杀二字、食伤二字并称）
            "壬子 壬子 庚寅 己卯" to "从弱格·从食伤（从儿）", // 第十章四节十一·论格局高低 1 之例2 上集镇张某——「此命亦是从弱格」（食伤四字）
            "丁巳 乙巳 庚午 丙戌" to "从弱格·从官杀", // 第十章四节十一·论格局高低 8 之又例 坤——「此命从官格」：时支戌空亡、局中无印，官杀五字当令（官过旺反而无官——物极必反）
            "戊午 甲寅 庚子 丁丑" to "从弱格·从官杀、从财", // 例四（地支六合合绊之例）——「此命为从弱格」：时支丑（印）合绊于日支子（子丑合绊）、为季令弱者受伤力重——2026-12-26 由不合转从
            "乙卯 丙戌 乙酉 壬午" to "从弱格·从官杀、从财、从食伤（从儿）", // 第十章四节十四·论虚实 张震寰将军——「本命局从弱格」：年支卯（比肩）合绊于当令之月支戌（卯戌合绊）、受伤力重
            "辛亥 己亥 壬子 壬寅" to "从强格·从比", // 第十章四节十四·论虚实 又例二 某书中命例 乾——「月干己土被年干辛金化无力，时支寅空，壬水日元从强格」：财官皆无力，生扶五字
            "乙巳 癸未 癸未 丙辰" to "从弱格·从官杀", // 第十章四节十五·特殊的命局 又例——「此命局从弱格」：时支辰为官杀、不入生扶（辰丑之于壬癸水唯日支论通根身库），月干癸虚浮无根；
            //   2026-12-30 第十一章三节·八 克妻二婚例 绥凌张某 同盘重出（第二次）——「辰土虽为湿土却不为癸水之根」（他位之辰于壬癸日主不为根——明文）
            "戊戌 壬戌 庚申 戊寅" to "从弱格·从财、从食伤（从儿）", // 第十章四节十七·浅谈流月 例1 彭德怀元帅——「日支申金二次受制无力，庚金日元从弱」：生扶皆无力，财一字、食伤一字
            "壬子 戊申 乙未 辛巳" to "从弱格·从官杀、从财", // 第十一章一节·父母 二例3 乾——「年干支壬子水不生日元乙木，乙木日元从弱格」：年干壬不贴日干、年支子不邻日支——皆不直接生身（【基线】据此一例）
            "癸未 戊午 丙辰 庚寅" to "从弱格·从食伤（从儿）", // 第九章二例1 张某（＝八章四例一 上集镇张某）——「时支寅木印星生于午月弱又被庚金克制，而且不生日元丙火，丙火日元从弱」：
            //   时支寅（印）衰于季令（午月休）而不得生——不生日元（【基线】据十一章一节三例2；2026-12-28 由不合转从）
            "丙午 丁酉 辛未 己丑" to "从弱格·从官杀", // 第十章二节六例三 易友送一命例——「时支丑土受伤又不生辛金，辛金日元从弱」：时支丑（印）衰于季令（酉月休）而不得生——不生日元
            //   （【基线】据十一章一节三例2；2026-12-28 由不合转从）
            "庚申 庚辰 己酉 庚午" to "从弱格·从食伤（从儿）", // 第十一章一节·父母 三例2 兰西县王某——「时支午火不生日元己土，己土日元从弱」「此命为从儿格」：
            //   时支午（偏印）衰于季令（辰月休）而不得生——不生日元（【基线】据此盘而落；新盘，2026-12-28）
            "己酉 丁丑 丙申 辛卯" to "从弱格·从财", // 第十一章一节·父母 六例3 绥凌郑某——「时支卯木不生身，丙火日元从弱」「（从弱格）」：
            //   时支卯（正印）为日支申、时干辛所克，净受伤二次而无力——生扶皆无力，财三字独多——新盘，2026-12-29（坤造，1970-01-16 卯时）
            "乙酉 甲申 甲午 己巳" to "从弱格·从官杀", // 第十一章一节·父母 六例4 坤——「此命局为从弱格」「（从弱格）」：
            //   年干乙不贴日干、月干甲虚浮无根——生扶皆无力；时支巳空亡不计其字，官杀二字独多——新盘，2026-12-29（坤造，2005-09-07 巳时）
            "丁卯 戊申 辛丑 庚寅" to "从强格·从比", // 第十一章一节·父母 四例1 宝田村李某——「辛金日元生于申月旺，年干丁火生月干戊土而不克身，时支寅木弱又被庚金克，
            //   辛金日元从强」「（从强格）」：生扶4字（月干戊、月支申、日支丑、时干庚），财官皆无力（年干丁泄于戊、年支卯为申所克、时支寅为庚所克）——新盘，2026-12-28
            "己巳 戊辰 庚寅 丁丑" to "从强格·从印", // 第七章五例二 上集康某——「庚金日元生于辰月旺……丁火和寅木担不起命局用神之力，庚金日元必从强」：
            //   生扶4字（年干己、月干戊、月支辰、时支丑），财官皆无力（年支巳、日支寅、时干丁）——2026-12-29 补列（格局核对表建立时未入；见上「实数此表」之注）
            "乙卯 甲申 庚子 壬午" to "从强格·从比", // 第十一章三节·婚姻 续例 绥凌丁某——「庚金日元生于申月旺，时支午火官星被二次克伤无力，年支卯木生于申月很弱又被申金克伤，
            //   甲乙木自然无力耗身，庚金日元只能从强」「（从强用伤食）」：月支申为庚之禄而财官皆无力（年干乙坐卯——卯衰于月令而受伤、不得生，根无力），
            //   生扶虽只月支申一字亦从强；食伤日支子泄身为用——从强用伤食——新盘，2026-12-29（乾造，1975-08-22 午时）；新基线二据此盘而落
            "乙巳 庚辰 庚寅 甲申" to "从强格·从比", // 第十一章三节·婚姻 五、离婚（坤）——「庚金日元生于辰月旺，月支寅木生于辰月弱又被时支申金旺冲，寅木无力，时干甲木自然无力，
            //   年干乙木被月干庚金合绊无力，年支巳火生于辰月弱又被辰土晦伤，庚金日元从强格」「（从强格）」：生扶3字（月干庚、月支辰、时支申）；财官皆无力——年支巳为月支辰所晦一次、
            //   得年干乙之生一次，乙与月干庚相合互绊——其生巳之得生不计（新基线据此盘而落）；日支寅（寅申冲、日干庚克）、年干乙（无根、合绊）、时干甲（无根）皆无力——新盘，2026-12-29（坤造，1965-04-06 申时）
            "癸巳 庚申 癸卯 癸丑" to "从强格·从比", // 第十一章三节·婚姻 十、丧夫例 海伦周某（坤）——「年支巳火二次受伤无力，日支卯木生于申月弱又被月令申金重伤担不起命局用神之力，
            //   癸水日元从强」「（从强格）」：生扶4字（年干癸、月干庚、月支申、时干癸）；财官皆无力（年支巳二次受制、时支丑为卯所克一次）；日支卯（食神）为月令申所克——重伤，
            //   担不起用神之力，不以伤食为用、不碍从强（**新基线「坐下日支为食伤而为月令所克者，重伤」据此盘而落**；见本类「第十一章三节十 丧夫例 坐下日支为食伤而为月令所克者重伤…」）
            //   ——新盘，2026-12-30（坤造，1953-08-20 丑时）
            "戊午 乙丑 丙子 己丑" to "从弱格·从食伤（从儿）", // 第十一章三节·婚姻 十一、克夫例（坤）——「月干乙木弱而无根生身力微，此命局为从弱格」「（从弱格）」：
            //   月干乙虚浮无根（坐下丑不比不生）、年支午生同柱之干戊而化泄（生扶尽失）——生扶皆无力；食伤四字独多——新盘，2026-12-30（坤造，1979-01-09 丑时）
            "戊寅 庚申 癸未 甲寅" to "从弱格·从食伤（从儿）", // 第十一章四节·一 子女贤孝例（坤）——「月令申金空亡，癸水日元生于寅年弱，月干庚金生于寅年弱又无根，……癸水日元从弱」
            //   「（从弱格)」：月令申空亡以年支寅为令；月干庚坐申而申空亡——根落空亡者不计其根（空亡及于干之根，feat e18c6c4），生扶皆无力；食伤三字独多——新盘，2026-12-30（坤造，1938-08-19 寅时）
            "辛亥 戊戌 乙酉 丙子" to "从弱格·从官杀、从财", // 第十一章四节·三 生男例（乾）——「乙木日元从弱，取财官伤为用」「（从弱格）」：
            //   时支子（偏印）戌月死、得日支酉之生——**时支之印为偏印者虽得生亦不生日元**（feat da312fd 据此盘而落；此前以之为有力之生扶，作身弱格〔扶抑〕）；
            //   年支亥不邻日支不直接生身——生扶皆无力；官杀2字、财2字——新盘，2026-12-31（乾造，1971-10-27 零时）
            "甲午 丁丑 乙酉 丙子" to "从弱格·从食伤（从儿）", // 第十章二节九例 绥凌刘某（乾造，1955）——「此命局从弱格，酉金坐下逢月支丑土相生，此命为官，时支子水泄酉金不吉为官不大」：
            //   时支子（偏印）丑月死、得日支酉之生——偏印虽得生亦不生日元（feat da312fd 落地后由不合转合；2026-12-31 自不合移入——此前在本测试之末以「所不及」钉其格局）；食伤3字独多
            "乙巳 壬午 壬寅 戊申" to "从弱格·从财、从食伤（从儿）", // 第三节·六亲作用论 例2 易友提供命例——「壬水日元从弱，戊土官星为用，戊土生于午月虽旺，但被下申金泄伤不吉」
            //   「（从弱格）」：时支申（偏印）午月死、得生——偏印虽得生亦不生日元（feat da312fd 落地后由不合转合，2026-12-31 自不合移入）；财2字、食伤2字
            "丁未 甲辰 庚子 丙子" to "从弱格·从官杀、从食伤（从儿）", // 第十一章四节·例（未标题序，承「四、生女例」）绥凌董某（乾）——「月令辰土空亡，庚金日元从弱」「（从弱格）」：
            //   月令辰空亡等于没有、以年支未为令（未戌不生金，不以印论）且年支不邻日支不直接生身——生扶皆无力；官杀2字、财1字、食伤2字——新盘，2027-01-01（乾造，1967-04-06 零时）
            "乙巳 壬午 己未 庚午" to "从强格·从印", // 第十一章四节·例（未标题序，承「四、生女例」）绥凌史某（坤）——「己土日元生于午月旺，月干壬水无根又被年干乙木化泄，时干庚金生于午月弱，己土日元从强」「（从强格）」：
            //   **旺衰之合赖『令之同柱干克令者虚浮无根又为邻干所化泄，不任克』**（feat b0d85ce 据此盘而落——月令午为午未合绊所伤一次、月干壬所克一次〔壬无根、被年干乙化泄——不计〕，净受伤一次属旺；落地前身弱）；生扶四字（巳午未午）、财官伤皆无力（年干乙不贴日干、月干壬与时干庚皆虚浮无根）——从强格·从印——新盘，2027-01-02（坤造，1965-07-04 午时）
            "甲辰 戊辰 乙未 庚辰" to "从弱格·从财", // 第十一章四节·例（未标题序，承「五、克子女例」）上集从某（乾）——「乙木日元从弱。」「（从弱格）」：
            //   月令辰空亡以年支辰为令（令为日主之财）、年干甲不贴日干不直接生身——生扶皆无力；财三字（年支辰、日支未、时支辰）独多——新盘，2027-01-02（乾造，1964-04-16 辰时）
        )
        congLie.forEach { (name, geJu) ->
            val r = g(*name.split(" ").toTypedArray())
            assertEquals(name, geJu, r.geJu)
            assertTrue(name, r.geJuNotes.size == 2 && r.geJuNotes[1].contains("以从格为准"))
        }
        // 师断扶抑（身旺／身弱而不从）而引擎亦扶抑（七十三例；2026-12-28 补列四盘——六例3、四节八例 泥尔河赵某（见列末），并第九章一例1 上集镇陈某、
        //   第七章例三；2026-12-28 增第十一章一节·父母 一例4 绥凌某局长之子 戊辰 壬戌 甲辰 甲子——「（身弱用印比）」；
        //   同日增第十一章一节·父母 一例2 乾 乙亥 癸未 乙丑 己卯——「（身弱用印比）」；
        //   同日增四节十七·浅谈流月 例2 乾 丙申 辛丑 戊戌 癸亥——「（身弱格）」；
        //   同日增四节十六·信息的同步性 例 小男孩 丁丑 辛亥 甲子 癸酉、例2 其父 癸丑 丁巳 甲子 戊辰；
        //   同日增四节十五·特殊的命局 例 乾 叔嫂同床 甲寅 庚午 己亥 乙丑；
        //   此前增四节十二·序延性 例2 绥棱宋某 癸卯 癸亥 丁丑 壬寅、四节十二·序延性 例1 坤 壬辰 辛亥 己未 丙寅、
        //   四节十一·论格局高低 9 之例 李嘉诚 戊辰 戊午 甲申 甲子；此前增 8 之又例二 坤 癸亥 甲子 丙寅 己丑——旧记「五十三例」漏改）
        val fuYiLie = listOf(
            "辛卯 壬辰 甲辰 癸酉", // 第十章四节三例二 广东冯某——「甲木日元弱」「身弱用印比」
            "己未 乙亥 甲申 庚午", // 第十章四节四例七 坤——「此命局身旺格」（讲义标「身旺用印比」，文曰「克制亥水作用大吉」，从其文）
            "己酉 丁丑 己亥 丁卯", // 第十章四节四例五 上集镇李某——「此命局身弱格易判」「身弱用印比」
            "丙午 丁酉 庚寅 甲申", // 第十章四节一例二 绥凌医院张某——「综合分析庚金日元应是偏旺」「身旺用财官伤」：扶抑同，而引擎以身弱论（旺衰不合）
            "庚寅 癸未 甲寅 庚午", // 第十章四节一例四 某书中命例——「甲木日元弱」「身弱用印比」
            "丁卯 癸卯 壬午 庚子", // 第十章四节四例二 绥凌薄某——时支子水虽被日支午火冲伤，但得时干庚金相生可作根，壬水弱而不从
            "癸卯 庚申 庚寅 庚辰", // 六亲作用论例3 绥凌荣某——「庚金日元身旺却不从旺」：年干癸生年支卯，财星有得生而有力（四节四例2 落地后由不合转合）
            "甲寅 己巳 丙子 庚寅", "癸酉 丁巳 癸丑 戊午", "戊申 壬戌 戊午 甲寅", "庚戌 甲申 戊辰 戊午",
            "戊寅 丁巳 戊辰 乙卯", "丙辰 戊寅 庚戌 甲子",
            "己亥 丁丑 丁未 壬寅", "甲午 戊辰 戊申 丁巳", "庚子 癸未 戊寅 壬子", "癸卯 乙丑 辛巳 丁酉",
            "辛未 壬辰 乙亥 己卯", "丁巳 癸卯 壬申 庚子", "甲申 辛未 戊寅 甲寅", "乙巳 壬午 乙卯 己卯", // 二节三例一 北大村从某——坐下卯木一次受伤可用
            "丁巳 壬子 丙寅 己亥", "乙卯 乙酉 庚辰 戊寅", "丙辰 壬辰 甲寅 乙亥", "丁丑 癸丑 甲子 甲子",
            "乙丑 戊子 癸未 乙卯", // 七例1——「月令子水虽然三次受制但是仍然有力量……并非从弱格」（制神皆受伤）
            "戊寅 壬戌 辛丑 戊子", "乙卯 癸未 乙卯 壬午", "癸巳 甲子 丁酉 甲辰",
            "甲寅 己巳 丙子 庚寅", "戊申 癸亥 甲午 丁卯", "甲子 丙寅 己丑 甲子",
            "丙申 庚寅 庚申 辛巳", // 第十章二例二（《滴天髓》命例）——身旺不从用财官（四节十一·论格局高低 5 之又例二 同盘重出——比劫（忌神）旺被官杀制格局必高）
            "戊戌 丙辰 壬申 甲辰", // 第十章二例三——坐下申金印星生于辰月旺而生身，身旺不从
            "庚寅 丙戌 戊子 癸丑", // 第十章二节例一 北京姜某——月干丙火坐下有根可生身不从弱
            "丁亥 庚戌 己巳 庚午", // 第十章二节例二 蒋介石——综合分析偏弱，取印比为用
            "癸丑 丁巳 庚申 庚辰", // 第十章二节例三——月令巳火二次受制，庚金日元反旺
            "乙巳 己丑 己卯 己巳", // 第十章二节三例二 长山乡荣某——时支巳火泄卯木生时干己土比肩帮身为用
            "癸卯 戊午 乙酉 辛巳", // 第十章二节四例二（易友提供）——月令午空亡以年支卯为令，身旺用财官伤
            "壬子 乙巳 庚申 甲申", // 第十章三节二例 绥凌管某——月令巳火官星二次受制，身弱用印比
            "壬辰 癸丑 戊午 庚申", // 第十章三节四例 龚某——月令丑空，此命身弱
            "癸未 辛酉 乙酉 丁亥", // 阎锡山命造——局中官杀虽旺，有旺印化泄却不从弱
            "己酉 甲戌 辛未 癸巳", // 第十章三节九例二 乾——月令戌土空亡，辛金日元反旺，身旺格
            "壬寅 辛亥 乙丑 辛巳", // 第七章例八——身旺格：时干辛金受伤，为官灾命（从旺不成）
            "戊寅 甲子 乙酉 辛巳", // 第十章三节九例三 乾——此命局从旺不成只能身旺用官、伤
            "壬寅 乙巳 戊辰 丙戌", // 第十章三节十例一 某书中命例——戊土日元生于巳月旺，日元偏旺（讲义四柱自相矛盾，以所列论）
            "辛酉 庚子 甲子 甲子", // 第十章三节十例二 易友之子——月干庚金在年支有根可克身为有，为身旺不从
            "乙巳 乙酉 庚寅 甲申", // 第十章三节十例三 坤 盲派专版——此命身旺格，巳火为第一用神
            "己卯 癸酉 甲寅 戊辰", // 第十章三节十例四 乾 盲派专版——此命身弱格，局中癸水化酉金为用
            "丙申 庚子 辛酉 戊戌", // 第十章三节六亲作用论例四 一书中命例——月令子空以年支申为令，一次受制，辛金日元弱而不从（讲义标从强格，从其文）
            "甲寅 丁卯 己巳 癸酉", // 第十章三节六亲作用论例六 易友王吉海提供——己土日元生于卯月弱，印旺化官生身，身弱用印比
            "己卯 甲戌 丙戌 戊子", // 第十章三节六亲作用论例八 乾——丙火日元生戌月不旺，时支子水克身，日元弱（讲义标从强格，从其文）
            "戊戌 甲寅 庚申 丙子", // 第十章二节五例一 绥凌孙某——庚金生于寅月以弱论，时干丙火克庚金，取印比为用
            "癸卯 甲子 丁酉 辛丑", // 第十章四节九例3 周某——此命身弱用印（月干甲贴日干、坐下有根、无伤）
            "丙戌 庚寅 丙子 癸巳", // 第十章四节十一例2 某书中命例——「时干癸水不受制可为用神」：月令寅帮扶不受制——身旺用财官伤
            "乙亥 己卯 庚辰 丁丑", // 第十章四节十一例4 张作霖——身弱用印比（日支辰、时支丑为有力之印）
            "戊申 癸亥 丁亥 壬寅", // 第十章四节十一·论格局高低 2 之例 乾——身弱用印（时支寅为有力之印）
            "乙酉 己卯 庚辰 丁丑", // 第十章四节十一·论格局高低 2 之又例二 伊通周先生——丁火为忌神官星：身弱用印比（与张作霖唯年支异）
            "辛未 丙申 丁亥 壬寅", // 第十章四节十一·论格局高低 3 之例 光绪皇帝——身弱不从、身弱用印比（时支寅为有力之印）
            "癸亥 甲子 丙寅 己丑", // 第十章四节十一·论格局高低 8 之又例二 坤——「此命局身弱」「（身弱格）」：印旺化官为用（月干甲、日支寅有力）；师曰「局中印星过旺反而格局不高」——木止二字不亢乘，引擎不注物极必反（「过旺」之度待师示）
            "戊辰 戊午 甲申 甲子", // 第十章四节十一·论格局高低 9 之例 李嘉诚先生命造——「甲木日元生于辰年弱……属身弱用印比」「（身弱格）」：月令午空亡以年支辰为令，时干甲、时支子有力（「格局未必低」——格局高低不判）
            "壬辰 辛亥 己未 丙寅", // 第十章四节十二·论大运流年的作用的序延性 例1 坤——「此命身弱用印比，时干丙火正印为母，丙火坐下逢生吉」：时干丙贴日干、坐下有根、无伤（序延性为应期之通则——不落）
            "癸卯 癸亥 丁丑 壬寅", // 第十章四节十二·论大运流年的作用的序延性 例2 绥棱宋某——「看似为从弱格，但局中寅、卯木旺化官有力，此命应该为身弱」：年支卯、时支寅不受制而得生
            "甲寅 庚午 己亥 乙丑", // 第十章四节十五·特殊的命局 例 乾 叔嫂同床——「此命局身旺格易判，日支亥水为用神」：月令午（印）帮扶，克泄耗犹有力
            "丁丑 辛亥 甲子 癸酉", // 第十章四节十六·信息的同步性 例 小男孩——「以年支丑土为令，甲木日元生于丑年弱……此甲木日元必弱」：月令亥空亡，日支子、时干癸为有力之生扶
            "癸丑 丁巳 甲子 戊辰", // 第十章四节十六·信息的同步性 例2 其父——「月令巳火二次受伤不旺，日支子水也受伤。综合分析此命局为身弱，取印比为用」
            "丙申 辛丑 戊戌 癸亥", // 第十章四节十七·浅谈流月 例2 乾——「日支戌土一次受制，戊土日元身弱不从」「（身弱格）」：日支戌受制一次（丑戌互刑）犹可用
            "乙亥 癸未 乙丑 己卯", // 第十一章一节·父母 一例2 乾——「乙木日元生于未月弱，时支卯木无伤可帮扶乙木。月干癸水可生日元，乙木日元弱却不从弱，属身弱用印比」：
            //   阴干生于墓月而月令受制（丑未相冲）者以弱论；年支亥净受伤一次犹可用、时支卯无伤
            "戊辰 壬戌 甲辰 甲子", // 第十一章一节·父母 一例4 绥凌某局长之子——「甲木日元生于戌月弱，时干甲木比肩有坐下子水相生可帮日元甲木。日元弱取印比为用」：
            //   时干甲贴日干、坐下子水有根、无伤——有力；月干壬虚浮无根、时支子为子辰合绊之季令弱者受伤力重
            "辛亥 庚寅 丁卯 辛亥", // 第十一章一节·父母 六例2 医院王某——「综合平衡，丁火日元为偏旺不从旺」「（身旺用财官伤）」：身旺格（坤造，1971-02-11 亥时）
            "丁亥 癸卯 癸巳 庚申", // 第十一章一节·父母 六例6 五马村李某——「时干庚金以时支申金为根（一次受伤）可生身为用。属身弱用印比」「（身弱用印比）」：
            //   时干庚贴日干、坐下有根、无伤——有力；时支申合绊于日支巳而无力（乾造，1947-03-15 申时）——新盘，2026-12-29
            "癸卯 乙丑 甲申 甲子", // 第十一章二节·兄弟姐妹 一例1 绥凌邓某——「甲木日元生于丑月弱，时干甲木有坐下子水生身可帮助日元，甲木日元弱取印比为用」「（身弱用印比）」：
            //   时干甲贴日干、坐下子水有根、无伤——有力；时支子生扶、无伤；月干乙虚浮无根（暂锚乾造，1964-02-05 立春前之子时）——新盘，2026-12-29
            "戊午 甲子 壬申 己未", // 第十一章三节·婚姻 三、外遇 绥凌于某——「壬水日元生于子月旺，坐下申金生身，日元旺，时干己土坐下有未土为根克身有力，身旺取财、官、伤为用」「（身旺用财官伤）」：
            //   克泄耗犹有力（年干戊、年支午、月干甲、时干己、时支未），生扶2字未至重重；讲义四柱自相矛盾（壬日之未时为丁未）——直接构造，占位 1979-01-05 未时，暂锚乾造——新盘，2026-12-29
            "戊申 壬戌 戊午 乙卯", // 第十一章三节·婚姻 四、结婚应期例 3）某女教师——「戊土日元生于戌月弱，时干乙木克身，戊土日元弱。坐下午火逢时支卯木生可生日元，身弱用印比」
            //   「（身弱用印比）」：阳干生于墓月以弱论；月支戌（生扶、无伤）、日支午（午戌合绊受制一次、时支卯生之得生一次——生扶、无伤）——身弱格（扶抑）——新盘，2026-12-29（坤造，1968-10-15 卯时）
            "乙卯 戊子 丙辰 乙未", // 第十一章三节·婚姻 七、婚姻不顺例 2）绥凌史某——「月令子水空亡，丙火日元生于卯年旺，坐下辰土晦丙火，丙火虽旺不从，身旺用财官伤」
            //   「（身旺用财官伤）」：月令子空亡以年支卯为令，生扶3字皆印、局中无财官——坐下日支辰（食神）一次受伤犹可用而季令处死之地，碍从强（新基线据此盘而落）——身旺格（扶抑）
            //   ——新盘，2026-12-29（乾造，1976-01-05 未时——乙卯年子月）
            "己未 壬申 壬戌 丙午", // 第十一章三节·婚姻 七、婚姻不顺例 3）海伦周某——「月令申金二次受制弱，月干壬水一次受伤又得坐下申金生可帮日元，日元壬水弱，取印比为用」
            //   「（身弱用印比）」：月支申二次受伤——令二次受伤应小于 50%，身弱；月干壬一次受伤（年干己克）——无力之生扶，不取「另有贴日干有力之印比干帮身者以身旺论」之途；
            //   身弱格（扶抑）——新盘，2026-12-29（乾造，1979-08-23 午时）
            "辛亥 己亥 戊午 癸丑", // 第十一章三节·婚姻 八、克妻二婚例 续例 绥化刘某——「时支丑土空亡，日支午火一次受伤可生日元戊土，戊土日元弱，取印比为用」「（身弱用印比）」：
            //   时支丑空亡——其晦午之力不计，日支午（正印）唯受月支亥一次克——犹可用；月干己虚浮无根；身弱格（扶抑）——新盘，2026-12-30（乾造，1971-11-29 丑时）
            "乙巳 己丑 庚辰 丙子", // 第十一章三节·婚姻 九、丧妻例 税务杨某——「庚金日元生于丑月不旺，但坐下辰土及月干己土生身，时干丙火克身，时支子水合日支辰土。庚金日元弱，取印比为用」「（身弱格）」：
            //   阳干生于墓月以弱论；月支丑（生扶、无伤）、日支辰（子辰合绊一次受伤犹可用）；月干己坐丑无根——无力之生扶；身弱格（扶抑）——新盘，2026-12-30（乾造，1966-01-21 零时）
            "乙未 辛巳 庚辰 丙戌", // 第十一章三节·婚姻 十、丧夫例 续例 绥凌孙某（坤）——「庚金日元生于巳月弱，坐下辰土一次受伤可生日元庚金，庚金日元弱，取印比为用」
            //   「（身弱用印比）」：日支辰（偏印）为时支戌所冲一次——犹可用；月干辛为坐下巳所克、与年干乙相冲——无力之生扶；身弱格（扶抑）——新盘，2026-12-30（坤造，1955-05-19 戌时）
            "己亥 癸酉 乙卯 庚辰", // 第十一章三节·婚姻 十、丧夫例 续例二（坤）——「月令酉金三次受伤无力，乙木日元有坐下卯木一次受伤可帮身，乙木日元偏旺。
            //   时干庚金坐下有辰土生合身为用，身旺用财官伤」「（身旺用财官伤）」：月令酉——卯酉冲一次、泄于月干癸一次、又泄于年支亥一次——合为三次，月令之力小于 30%；日支卯为坐下之根、一次受伤犹可用——身旺；
            //   时干庚为日干乙所合绊（受伤）而坐下辰土生之——碍从强，身旺格（扶抑）（**新基线二据此盘而落**；见本类「第十一章三节十 丧夫例续例二 令二次受伤而又泄于邻支者…」）——新盘，2026-12-30（坤造，1959-09-30 辰时）
            // 2026-12-28 补列四盘（格局核对表建立时未入；互核旺衰表方觉）——〔第十章一例2 河北董某 甲辰 己巳 庚申 丙戌同日一度补列于此（从十章之文），随第十一章一节五例2 重出、
            //   师曰「此命从弱格易判」，移入下方不合之列〕
            "丙戌 庚子 壬申 壬寅", // 第九章一例1 上集镇陈某——「（身旺用财官伤）」；第十一章二节·兄弟姐妹 一例2「例2：医院陈某」同盘重出（第二次，2026-12-29），不另计
            "庚戌 乙酉 己未 辛未", // 第七章例三——「属身旺」
            "甲寅 丁卯 己酉 庚午", // 六例3——「己土反旺」：原扶抑同而旺衰不合（引擎以身弱论）；2027-01-02 同盘重出于第十一章四节 六 无子例 续例 绥凌梁某「月干丁火旺又化官生身。己土日元反而变旺」后，
            //   『代令而化官生身者以旺论』据此而落（月令空亡以年支为令；月令本位者从众以弱论——第八章例一、四例3），引擎身旺格，旺衰亦合
            "癸巳 庚申 丙午 庚寅", // 四节八例 泥尔河赵某——师身弱用印比、引擎身旺格：扶抑同而旺衰不合，同张某之例；2026-12-28 自不合移入
            "戊戌 乙卯 壬辰 辛丑", // 第十一章四节·二 子女有文凭例 绥凌粮库杨某（乾）——「壬水日元生于卯月弱，坐下辰土为根，时干辛金生身为用，身弱用印比」「（身弱用印比）」：
            //   日柱壬辰通根身库而不入「坐下之根则旺」之列（第七章 例七「此命为身弱」）——判语修注称其根；时干辛贴日干、坐下有根、无伤——有力；身弱格（扶抑）——新盘，2026-12-30（乾造，1958-03-16 丑时）
            "壬子 甲辰 辛巳 丙申", // 第十一章四节·二 子女有文凭例 续例 乾——「辛金生于辰月，月令辰土虽二次受制，但又有日支巳火相生，仍不弱。综合平衡分析辛金日元旺，取财官伤为用」「（身旺用印官伤）」（疑当作「身旺用财官伤」）：
            //   师身旺格、引擎身弱格——扶抑同而旺衰不合（引擎未计月令辰得日支巳之生〔第六章·8〕；计之则翻第七章例四——二例异断待师示，判语加注 fix bd4110f）——新盘，2026-12-31（乾造，1972-04-20 申时）
            "辛亥 乙未 甲寅 辛未", // 第十一章四节·三 生男例 续例 坤——「甲木日元生于未月弱，坐下寅木帮身有力，身弱用印比」「（身弱用印比）」：
            //   阳干生于墓月以弱论；日支寅（比肩）不受制为根；月干乙为年干辛所克、又克月支未——受伤；身弱格（扶抑）——新盘，2026-12-31（坤造，1971-07-28 未时）
            "甲辰 戊辰 丙申 甲午", // 第十一章四节·六 无子例 藤州市王某——「年支辰土被制不旺，丙火日元旺」「（身旺格）」：
            //   月令辰空亡以年支辰为令（年支与月支同字——自 2027-01-02 fix 起正作代令），代令为年干甲所克一次、丙火无坐下之根而时支午火劫财不受制——**代令不帮扶而被制一次、日主另有时支不受制之比劫根者以旺论**（新基线据此盘而落）；日元旺而克泄耗犹有力——身旺格（扶抑）——新盘，2027-01-02（暂锚乾造，1964-04-17 午时）
        ).distinct()
        // 相合之数＝从列之行数＋扶抑列去重之数——须与测试名之数一致（2026-12-28：此数曾自「续题 1 之例2 到后」起逐轮手加而多计二，三日后以脚本实数方觉；
        //   自此以断言守之——新盘入列，此数与测试名须一并改）
        assertEquals("相合之数（从列＋扶抑列）", 155, congLie.size + fuYiLie.size)
        assertEquals("从列之数", 68, congLie.size)
        assertEquals("扶抑列去重之数", 87, fuYiLie.size)
        fuYiLie.forEach { name ->
            val r = g(*name.split(" ").toTypedArray())
            assertTrue("$name → ${r.geJu}", r.geJu.endsWith("（扶抑）"))
        }
        // 与师断不合（二十七例；从格之判为基线，待师示——此「不合」以从／扶抑之类别别之，旺衰相反而扶抑同者不计于此、见旺衰核对）：
        //   师从而引擎不从——〔例四 戊午 甲寅 庚子 丁丑——2026-12-26 已解：时支丑为子丑合绊之季令弱者，受伤力重，作从弱格·从官杀、从财，移入从列〕、
        //   例九（年支戌为比肩之根）、〔九章例一＝八章四例一（时支寅印一次受伤——「不生日元丙火」）——2026-12-28 已解：「日主无根者，时支之印衰于季令
        //   而不得生者不生日元」，移入从列；二节六例三（时支丑受伤——「又不生辛金」）同日解，移入从列〕；
        //   师不从而引擎从——第七章例二（「却不从弱……其根不拨」，师自谓其理更深）、例十六（「时支戌土可以帮身」——丙丁之于未戌唯日支入生扶）；
        //   另例二十一（师：从旺格）——令戌为甲克而得午合绊之生，净受伤0，引擎作从弱格·从官杀、从财、从食伤（从儿）
        //   〔2026-12-31 前作身弱格（扶抑）——时支卯为丁之偏印、戌月囚而得生，「偏印虽得生亦不生日元」（feat da312fd）〕
        assertEquals("身弱格（扶抑）", g("庚寅", "甲申", "戊辰", "丁巳").geJu)
        // 第七章七例4（王庆提供 癸丑 辛酉 乙丑 丁亥）：师断「此命局为身弱用印比……癸水虽然不生身，但是在此命局中确占了很大的比例。
        //   分析命局的衰旺实际上就是敌我双方的力量大小，到了一定程度才能顺从」——原以时支亥（印）无伤有力而相合；
        //   第十章四节·一（一）3「空亡在时支出现为空……空亡在分析旺衰时不予考虑」落地后，时支亥空亡不以力论，而年干癸（印旺坐根、
        //   隔位不直接生身）引擎基线不以为有力——作从弱格·从官杀、从财（由合转不合）：隔位而旺之印星是否计入敌我之力，待师示
        assertEquals("从弱格·从官杀、从财", g("癸丑", "辛酉", "乙丑", "丁亥").geJu)
        // 第十章三例一 绥凌庄某（甲寅 戊辰 丙申 庚寅）：师断「月令辰土空亡，以年支寅木为令，丙火日元生于寅年旺，但坐下申金与时干庚金
        //   耗身为用，此命身旺不从」——原以日支申得月支辰之生（既逢生又受制相抵）而有力相合；第十章四节·一（一）2「月支，等于没有……」落地后，
        //   空亡之月支辰不生申（第九章五例1「巳火在出世时是空的……出旬不空。巳生丑土助其身」），申为月支寅、时支寅所冲二次受伤、不得生——
        //   引擎基线以克泄耗之支二次受伤者为无力，遂作从强格·从印（由合转不合）：克泄耗之支受伤而不得生，何时犹有力
        //   （师于此曰「坐下申金与时干庚金耗身为用」），待师示
        assertEquals("从强格·从印", g("甲寅", "戊辰", "丙申", "庚寅").geJu)
        // 所从之名：克泄耗之字以不空亡者计——时支酉（财）空亡不计，财唯年干辛一字，官杀二字（月干癸、日支子）独多（原「从官杀、从财」）
        assertEquals("从弱格·从官杀", g("辛丑", "癸巳", "丙子", "丁酉").geJu)
        assertEquals("从弱格·从财、从食伤（从儿）", g("庚申", "庚辰", "丙午", "戊戌").geJu)
        assertEquals("从弱格·从官杀、从财、从食伤（从儿）", g("甲午", "甲戌", "丁酉", "癸卯").geJu) // 2026-12-31 前作身弱格（扶抑）——时支卯（偏印）虽得生亦不生日元；师曰从强，仍不合
        // 九章例二（《滴天髓》命例 乙亥 戊寅 丙子 甲午）：「丙火生于寅月旺，坐下子水二次受伤无力，月干戊土二次受制无力。丙火日元从强。」
        // ——引擎：从强格·从印（生扶四字：年干乙、月支寅、时干甲、时支午；财官伤皆无力：月干戊为年干乙所克、年支亥为月支寅合绊减力、
        //   日支子为时支午所冲又生月支寅而泄——二次受伤，之数恰合）
        val d = g("乙亥", "戊寅", "丙子", "甲午")
        assertEquals("身旺", d.wangShuai)
        assertEquals("从强格·从印", d.geJu)
        assertTrue(
            d.geJuNotes[0],
            d.geJuNotes[0].contains("生扶4字（年干乙、月支寅、时干甲、时支午），财官皆无力——年支亥、日支子——从强格·从印"),
        )
        assertEquals(1, d.zhiLiDu.first { it.label == "日支子" }.zhi)
        assertEquals(1, d.zhiLiDu.first { it.label == "日支子" }.xie)
        assertTrue(d.zhiYong.any { it.pair == "日支子—时支午" && it.text.startsWith("子午相冲") })
        assertTrue(d.zhiYong.any { it.text.startsWith("月支寅木生日支".replace("生日支", "受日支所生")) || it.text.startsWith("日支子水生月支寅木") })
        assertTrue(d.geJuNotes[1].contains("从印主名气") && d.geJuNotes[1].contains("行运以不破坏原有格局为美"))
        // 五例1（丙申 乙未 辛丑 癸巳）：师从弱——「日支丑土虽一次受伤，但也担不起命局用神之力」；引擎以丑一次受伤犹可用，作扶抑（不合）
        assertEquals("身弱格（扶抑）", g("丙申", "乙未", "辛丑", "癸巳").geJu)
        // 二节二例一 绥凌高某（壬寅 戊申 己丑 甲子）：师从弱（「月干戊土弱而无根」）——引擎以月干戊得申中藏戊为根而有力，作扶抑（不合）；
        // 申中戊土何以不为根，待师示
        assertEquals("身弱格（扶抑）", g("壬寅", "戊申", "己丑", "甲子").geJu)
        // 第十章三节十例5 盲派专版命例 乾 辛卯 庚子 辛亥 辛卯：师断「此命身弱格，局中庚、辛在局中均受伤但也为用神」——引擎以月干庚、
        //   时干辛皆虚浮无根（坐下子、卯不比不生）为无力，作从弱格·从食伤（不合）：虚浮之比劫干何以为用，待师示
        //   （高官林某 月干辛、时干己皆虚浮而师断从弱格；例一 时干癸虚浮而师断从弱格——同式而断异）；
        //   所从之名：年支卯、时支卯（财）空亡不计其字（第十章四节·一（一）3「分析旺衰时不予考虑」），克泄耗唯食伤二字（月支子、日支亥）——原「从财、从食伤」
        assertEquals("从弱格·从食伤（从儿）", g("辛卯", "庚子", "辛亥", "辛卯").geJu)
        // 第三节·六亲作用论 例2 易友提供命例 乙巳 壬午 壬寅 戊申：师断「壬水日元从弱，戊土官星为用，戊土生于午月虽旺，但被坐下申金
        //   泄伤不吉，为官星受伤，命主有官灾」——引擎以时支申（印）寅申冲一次受伤犹可用，作身弱格（扶抑）（不合）：印比一次受伤孰可用
        //   孰无力之又一例（师以申金泄戊土为官星受伤之由——申之为字，启坏作用）
        //   〔2026-12-31：feat da312fd「日主无根而弱者，时支之印为偏印者虽得生亦不生日元」落地后——时支申（壬之偏印）不生日元，作从弱格·从财、从食伤（从儿），
        //     与师「（从弱格）」合，移入上方从列〕
        // 第三节·六亲作用论 例3 绥凌荣某 癸卯 庚申 庚寅 庚辰：师断「年干癸水生于申月旺泄庚金有力，日支寅木虽二次受伤，庚金日元身旺却不从旺」
        //   （身旺用财官伤）——引擎以食伤有力不碍从强（二节二例2 海伦例「从强用伤食」、六例2 王庆例同）作从强格·从比（不合）：食伤有力
        //   何以海伦例从强而此例不从，待师示
        //   〔2026-12-25：第十章四节·四例2「时支子水……得时干庚金相生」——干生支则支得生——落地后，年干癸生年支卯，财星有得生而有力、碍从强，
        //     引擎作身旺格（扶抑），与师断「庚金日元身旺却不从旺」相合——由不合移入上方扶抑列；师之理由（癸水泄庚有力）与引擎之途（卯木得生）仍异，并注待师示〕
        assertEquals("身旺格（扶抑）", g("癸卯", "庚申", "庚寅", "庚辰").geJu)
        // 第十章四节·四例3 乾 丁未 戊申 辛亥 庚寅：师断「月令申金看似二次被制，但被丁火生戊土戊土生申金，申金应然占50%，时干庚金帮身，
        //   此命局为身旺格。取财、官、伤为用」——引擎：生扶 3 字（月干戊、月支申、时干庚），财官皆无力（年干丁生月干戊而被泄；时支寅空亡），
        //   食伤日支亥得生二次而有力——作从强格·从比（不合）：「从强与伤食」之问又添一例（海伦例从强用伤食、七章例八同式断身旺格）；
        //   「戊土生申金」即干生坐支则坐支得生（四节·四例2）——月支申受制一次（年支未克）、得生一次，净受伤 0——身旺与师断合
        assertEquals("从强格·从比", g("丁未", "戊申", "辛亥", "庚寅").geJu)
        // 第十章四节·四例4 河北李某 癸丑 甲子 乙未 丙子：师断「此命局为身旺，局中年支丑土绊月支子水有力为局中之大吉组合」「（身旺用财官伤）」——
        //   引擎：身旺（令二次受伤而月干甲贴日干帮身——四节·四例4 之基线），生扶 4 字，财官皆无力（年支丑子丑合绊一次、日支未为日干乙所克一次——
        //   不得令而净受伤）——作从强格·从印（不合）：师以年支丑「绊月支子水有力」，引擎基线以克泄耗之支不得令而一次受伤者为无力——待师示
        assertEquals("从强格·从印", g("癸丑", "甲子", "乙未", "丙子").geJu)
        // 第十章四节·四例1 坤 乙未 己丑 庚寅 戊寅：师断「庚金日元生于丑月弱，月干己土及时干戊土均被克伤无力生身，庚金日元从弱格」——
        //   引擎：月干己为年干乙所克（虚浮无根）、时干戊为坐下寅木所克——无力；而月支丑（印）二次受伤（丑未冲、日支寅克）且制神皆受伤
        //   （年支未、日支寅各受制一次），引擎依第七章·七例1「月令子水虽然三次受制但是仍然有力量」之基线仍计为有力之生扶——作身弱格（扶抑）（不合）：
        //   月令二次受伤而制神之伤在冲与同柱干克者，何时仍有力量、何时从弱，待师示
        assertEquals("身弱格（扶抑）", g("乙未", "己丑", "庚寅", "戊寅").geJu)
        // 第十章四节·二例2 小布什 丙戌 甲午 辛巳 壬辰：师断「此命从弱，局中官杀旺制身为用，时伤坐下有强根泄身大吉」——引擎：时支辰（湿土，正印）
        //   无伤，为有力之生扶——作身弱格（扶抑）（不合）；师以时支辰为时干壬水（伤官）坐下之强根（辰中藏水），不以印论——四土双重属性
        //   「视命局而定」（第六章·10）之判法未授，待师示
        assertEquals("身弱格（扶抑）", g("丙戌", "甲午", "辛巳", "壬辰").geJu)
        // 第十章四节·五例4 乾 丙戌 庚子 甲辰 乙丑：师断「月令子水二次受制，甲木日元从弱」——引擎：月令子（印）二次受制（年支戌克、子辰合绊）而
        //   月干庚金生之（同柱干生支得生）——既逢生又受制，净受伤一次（第七章·七之基线）：月令一次受伤应占50%，加以日干自身——身旺；时干乙（劫）虚浮
        //   无根不以力论；作身旺格（扶抑）（不合）：师径以「二次受制」论，不计同柱之干所生之抵消——得生是否抵消受制，待师示（讲义此盘近世无之——丙戌年
        //   子月甲辰日见于 1826、1886、2066，锚于 1886，丙寅年 1926 在甲辰运中）
        assertEquals("身旺格（扶抑）", g("丙戌", "庚子", "甲辰", "乙丑").geJu)
        // 第十章四节·七例1 黑龙江王某 乙巳 庚辰 戊午 甲寅：师断「戊土日元生于辰月弱，坐下午火生于辰月弱逢寅木生而不起，午火担不起命局用神之力，
        //   戊土日元顺其自然从弱……午火，巳火印星弱又受制」——引擎：年支巳为月支辰所晦（受制一次）、得年干乙之生（净受伤零）；日支午为月支辰所晦（受制一次）、
        //   寅午合绊增力、又生同柱之日干（净受伤不逾一次）——皆计有力之生扶；作身弱格（扶抑）（不合）：印星生于休月、被土所晦，得一次生（寅午之合）者
        //   何时「不起」、何时犹有力，待师示
        assertEquals("身弱格（扶抑）", g("乙巳", "庚辰", "戊午", "甲寅").geJu)
        // 第十章四节·八例 泥尔河赵某 癸巳 庚申 丙午 庚寅：师断「月令申金二次受制不旺，但是月干庚金及时干庚金耗身，丙火日元生于申月又弱，丙火日元弱取坐下午火
        //   及年支巳火帮身为用」「（身弱用印比）」——引擎：日支午为坐下之根、在局中不受制（时支寅空亡不计寅午之增力）——「日主有强根」作身旺、身旺格（扶抑）
        //   （旺衰不合、扶抑同——2026-12-28 同四节一例二 绥凌医院张某之例移入上方扶抑列，断言在彼）；
        //   试以「月干、时干皆克泄耗贴身者不以强根论旺」收之，则第七章例三（庚戌 乙酉 己未 辛未「属身旺」——月干乙克、时干辛泄）翻异，故不落——坐下强根与贴身克泄耗
        //   孰重，待师示
        // 第十章一例二 河北董某 甲辰 己巳 庚申 丙戌（2026-12-28 自扶抑列移入）：讲义标「（从弱格）」而文曰「庚金日元看似弱，但是月令三次被制，局中只有时柱制身，
        //   综合分析庚金日元旺」——初按其文计合（引擎依「月令三次受伤→日元反旺」作身旺格（扶抑））；同日第十一章一节·父母 五、父母病伤 例2 重出此盘（题「例2：乾、」），
        //   师曰「此命从弱格易判。局中甲木为父，甲弱又被己土合绊不吉，父左腿因病而残」——讲义前后两断相反，从其标（两见皆作「从弱格」）与今文，改计不合：
        //   令三次受制何以「反旺」（第八章五例 丁酉 甲辰 丙寅 乙未）、何以「从弱格易判」（四节九例4 风尘女子、本盘），待师示
        assertEquals("身旺格（扶抑）", g("甲辰", "己巳", "庚申", "丙戌").geJu)
        // 第十章四节·一（一）空亡填实法则 例1 绥凌牟某 丁亥 庚戌 壬申 甲戌（2026-12-29 补列——四柱自相矛盾〔壬日戌时为庚戌〕，直接构造；占位生辰 1947-10-20 戌时；
        //   此前唯于 YunBoAnLiTest 逐盘锚定旺衰、未入此表）：前例标「（从强用伤食）」、文曰「壬水日元从强格……时干甲木生于亥年亦旺泄身有力，从强用伤食」——
        //   引擎作从强格·从比（时干甲坐戌无根，虚浮不以力论），与前例合；同日第十一章一节·父母 六、丧父丧母 例1 重出此盘（题「上集镇牟某」——地名前后不一），
        //   标「（身旺格）」、文曰「时干甲木旺泄身为用壬水日元旺不从」——讲义前后两断相反，从今文计不合；师两言时干甲「旺」（生于亥年）——干之有力可否由得令而定，待师示
        assertEquals("从强格·从比", g("丁亥", "庚戌", "壬申", "甲戌").geJu)
        // 第十一章一节·父母 六、丧父丧母 例5 乾 丙申 壬辰 戊午 壬戌（新盘，2026-12-29；1956-04-21 戌时）：师断「戊土日元生于辰月弱，坐下午火二次受伤无力生身，
        //   时支戌土生于辰月弱难为戊土之根，戊土日元从弱」「（从弱格）」——日支午净受伤二次而无力，与师合；而时支戌（比肩）季令处旺之地、不受制、得午戌合绊之增力，
        //   引擎计为有力之生扶，作身弱格（扶抑）（不合）：师曰戌「生于辰月弱」——何以致弱（辰戌相冲乎〔月支与时支隔位〕？湿土当令而燥土弱乎？），
        //   待师示；第六章·六 甲寅 丁丑 己未 甲子「坐下未土帮身为用」则未在丑月为根——同气之支为根与否之界
        assertEquals("身弱格（扶抑）", g("丙申", "壬辰", "戊午", "壬戌").geJu)
        // 第十章四节·九例4 风尘女子 庚午 戊子 戊辰 乙卯：师断「此命从弱格易判。年支午为忌，月令子水克之大吉，辰土制子水不吉……时支卯木克辰土大吉」——
        //   引擎：月令子三次受制（子午相冲、子辰合绊、月干戊克）——「月令三次受伤，月令之力小于30%，不足以制身——日元反旺」（第八章五例、第十章一节例2 河北董某所本），
        //   作身旺、身旺格（扶抑）（不合）；试「令无力后日主须另有生扶可恃方反旺」收之，则第十章二例二 滴天髓例、丙申 庚寅 庚申 辛巳 诸盘翻异，故不落——
        //   令三次受制何以有时反旺、有时仍从弱，待师示
        assertEquals("身旺格（扶抑）", g("庚午", "戊子", "戊辰", "乙卯").geJu)
        // 第十章四节·十一例5 汪精卫 癸未 丙辰 戊申 丁巳：师断「戊土日元生于辰月弱，时支巳火生于辰月弱极又被申金绊伤已无力生身，此命局必为从弱格」——
        //   引擎：年支未（辰未相刑一次——犹可用）、时干丁（贴日干、坐下有根、无伤——有力）、时支巳（巳申合绊一次——犹可用）皆计有力之生扶，
        //   作身弱格（扶抑）（不合）：师唯论巳「弱极被绊无力」，于年支未、时干丁未言，且曰「时干丁火生身为忌」——
        //   季令弱极之印比支一次受制即无力之条件、余二之生扶何以不碍从弱，待师示
        assertEquals("身弱格（扶抑）", g("癸未", "丙辰", "戊申", "丁巳").geJu)
        // 第十一章一节·父母 一例1 学生冯某 丁巳 癸丑 壬午 壬寅：师断「壬水日元从强」「（从强格）」——「壬水日元生于丑月虽不旺，但坐下午火……弱极
        //   逢寅木生而不起。时支寅木……很弱……年支巳火……弱又被丑土克」；引擎：月令丑不帮扶以弱论（他位之丑于壬癸为官杀——第六章·9 唯日支论通根身库），
        //   月干癸为年干丁所冲、时干壬虚浮无根——无有力之生扶，作从弱格·从财（不合）：令不帮扶而克泄耗皆弱时，何以综看敌我之力而断从强，待师示
        assertEquals("从弱格·从财", g("丁巳", "癸丑", "壬午", "壬寅").geJu)
        // 第十一章一节·父母 三例1 绥凌田某 癸酉 戊午 己丑 丙寅（讲义此盘近世无之——1700～2100 年唯 1753-07-05 寅时、2053-06-22 二见，锚于前者）：
        //   师断「（从弱格）」——「时支寅木生于酉年弱生丙火力微，丙火生于酉年亦弱，己土日元弱极逢丙火生而不起，（弱不逢生）己土日元从弱」；
        //   引擎：月令午空亡以年支酉为令、日支丑不帮扶——日元无根；而时干丙（正印）贴日干、坐寅有根、无伤——有力之生扶，作身弱格（扶抑）（不合）。
        //   试「印比干与其坐支之五行皆衰于季令（囚、死）者生而不起」——翻十一章一节一例4（戊辰 壬戌 甲辰 甲子「时干甲木比肩有坐下子水相生可帮日元」），
        //   不落；「弱不逢生」之界（同为贴身有根之印比干，何以彼起而此不起）待师示
        assertEquals("身弱格（扶抑）", g("癸酉", "戊午", "己丑", "丙寅").geJu)
        // 第十一章二节·二 兄弟姐妹官灾 乾 丙午 丙申 辛亥 辛卯（新盘，2026-12-29；1966-08-20 卯时）：师断「（身弱格）」——「月令申金三次受制应有力，
        //   时干辛金无伤能帮日元，辛金日元弱」；引擎：月支申净受伤三次（年支午克、月干丙克、生亥泄）无力，时干辛虚浮无根（坐下卯不比不生，且卯空亡）——
        //   无有力之生扶，作从弱格·从官杀（**不合**）：贴日干虚浮无根之比肩干何以「能帮日元」——与三节十例5 乾 辛卯 庚子 辛亥 辛卯 同式
        //   （日时柱同：辛亥日辛卯时、时支卯空亡——「局中庚、辛在局中均受伤但也为用神」），而高官林某（月干辛、时干己虚浮）、例一（时干癸虚浮）、
        //   张震寰（时干壬印虚浮）师断从弱——待师示
        assertEquals("从弱格·从官杀", g("丙午", "丙申", "辛亥", "辛卯").geJu)
        // 第十一章三节·婚姻 绥凌高某（坤）癸卯 庚申 庚子 辛巳（新盘，2026-12-29；1963-08-25 巳时）：师断「（从强用伤食）」——「庚金日元生于申月旺，年支卯木生于申月弱
        //   无力耗身，时支巳火空亡。庚金日元从强，日支子水生于申月旺泄身有力，伤食也为用神。属从强用伤食」；引擎：年支卯（正财）为月支申所克一次、得年干癸之生一次
        //   （同柱干生支——四节·四例2「干生支则支得生」），相抵净受伤 0，计为有力之财而碍从强——作身旺格（扶抑）（**不合**）。
        //   试读「财官之支季令处死地而受制者无力（得生不抵）——唯施于从强之判」：本盘转从强格·从比（从强用伤食），而翻第十章三节·六亲作用论例3 绥凌荣某
        //   癸卯 庚申 庚寅 庚辰（同年月柱；师「庚金日元身旺却不从旺」，现合），不落——两盘年月柱同而断异（荣某日支寅财「虽二次受伤」犹曰用神、高某时支巳官空亡），
        //   「年支卯木生于申月弱无力耗身」之弱何所指，待师示
        assertEquals("身旺格（扶抑）", g("癸卯", "庚申", "庚子", "辛巳").geJu)
        // 第十一章三节·婚姻 绥凌石某（坤）己酉 癸酉 乙巳 壬午（新盘，2026-12-29；1969-09-27 午时）：师断「（身弱用印比）」——「月令癸水生于酉月旺，一次受伤可生日元乙木。
        //   时干壬水旺生乙木，乙木日元弱用印比」；引擎：月干癸（坐酉有根、为年干己所克——受伤）、时干壬（坐午无根——虚浮）皆无力之生扶——无有力之生扶，
        //   作从弱格·从官杀、从食伤（从儿）（**不合**）：贴日干无根之印比干何以「能生身」——与二之例（时干辛比肩）、三节十例5 同问；
        //   试读「无根而其五行于月令旺相者有力」翻三之例2、七例2（由合转不合）与二之例（连旺衰亦翻），不落
        assertEquals("从弱格·从官杀、从食伤（从儿）", g("己酉", "癸酉", "乙巳", "壬午").geJu)
        // 第十一章三节·婚姻 四、结婚应期例 1）泥尔河刘某（乾）甲子 乙亥 乙丑 丙子（新盘，2026-12-29；1984-11-27 子时）：师断「（身旺用财官伤）」——「月令亥水空亡，乙木生于子年旺，
        //   坐下丑土、时干丙火均一次受伤可用，乙木日元旺却不从旺，属身旺用财、伤」；引擎：生扶4字（年干甲、年支子、月干乙、时支子），日支丑（偏财——子丑合绊、日干乙克，
        //   受制二次）无力——作从强格·从印（**不合**）：同式之第十章三节·六亲作用论例5 长山彤某 壬子 丙午 癸巳 庚申（月令空亡、生于子年、日支财合绊时支印）师断
        //   「月干丙火及时支巳火均弱又被制无力耗身，癸水日元从强」；二节·八例1 名模林某 甲寅 乙亥 甲戌 丁卯（日支财被日干盖头克、合绊时支劫）师断从强；
        //   第七章五例二 上集康某（日支财「生于辰月弱又被庚金盖头克无力」）师断从强——「一次受伤可用」之界，待师示；
        //   同式之四节四之4 河北李某 癸丑 甲子 乙未 丙子「（身旺用财官伤）」「局中年支丑土绊月支子水有力」亦不合（见下）。试读三皆翻合例，不落：
        //   ①日干克坐支不计其支受制（翻康某、七章·八例 坤 壬寅 甲辰 乙未 丁亥）；②克泄耗之支合绊生扶之支者不以无力论（翻九盘，七为合例）；
        //   ③令帮扶而受制二次及以上者不从强（翻名模林某）
        assertEquals("从强格·从印", g("甲子", "乙亥", "乙丑", "丙子").geJu)
        // 第十一章三节·婚姻 四、结婚应期例 2）乾造 戊午 庚申 丁巳 甲辰（同盘重出第四次，2026-12-29；1978-08-23 辰时——第六章·5 例十七 上集张某、第七章七例六、
        //   第十一章一节二之例2 绥凌张某）：**讲义前后两断相反，从今文计**——前三见皆曰「丁火坐巳为根又有甲木生为身旺格」（与引擎合，此前在扶抑列），今曰「（从弱格）」
        //   「丁火日元生于申月弱，年支午火被年干戊土化泄无力，日支巳火二次受伤已无力帮身，时干甲木生于申月弱又无根，丁火日元从弱」；引擎仍以身旺论（日支巳二次受伤而制神
        //   皆受伤、力未尽失——第七章·七例3；又得时干甲生身——甲坐辰以藏干乙为根）、作身旺格（扶抑）（**不合**）：日支二次受伤而制神皆受伤者犹有力乎（第七章七例3
        //   「丑土虽然二次受伤应有生身之力」同式）；甲木坐辰有根乎（第八章例一 癸巳 甲子 丁酉 甲辰「甲木生身为用神」）；孰是待师示——老引擎、金镖门于此盘皆判弱，与今文同向
        assertEquals("身旺格（扶抑）", g("戊午", "庚申", "丁巳", "甲辰").geJu)
        // 七章例八（壬寅 辛亥 乙丑 辛巳）：师断身旺格（「日支丑土得巳火生，可为用神」）——贴日干之官杀与日干相冲（时干辛冲日干乙）者
        // 虽受伤亦碍从强【基线】：从旺不成，身旺用官、伤（三节九例3「此命局从旺不成只能身旺用官、伤」同式）；
        // 月支亥空亡（旬空戌亥）「等于没有、分析旺衰时不予考虑」（第十章四节·一（一）2）——生扶唯年支寅、日支丑二字，未至重重（判语自此途）
        val b8 = g("壬寅", "辛亥", "乙丑", "辛巳")
        assertEquals("身旺格（扶抑）", b8.geJu)
        assertTrue(b8.geJuNotes[0], b8.geJuNotes[0].contains("日元旺而克泄耗犹有力——月干辛、日支丑、时干辛、时支巳；生扶2字，未至重重"))
        // 第十章三节九例3 某书中命例（戊寅 甲子 乙酉 辛巳）：「此命局从旺不成只能身旺用官、伤。局中官为用被制重为官灾命。」——
        //   生扶 3 字（年支寅、月干甲、月支子），财官虽皆无力（年干戊、日支酉、时干辛），时干辛（杀）与日干乙相冲——从旺不成
        //   （运岁之条另见 YunBoAnLiTest）
        val s3 = g("戊寅", "甲子", "乙酉", "辛巳")
        assertEquals("日柱乙酉属甲申旬——旬空午未", s3.xunKongNote)
        assertEquals("身旺", s3.wangShuai)
        assertEquals("身旺格（扶抑）", s3.geJu)
        assertEquals(listOf("乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大（辛之金力弱，减力大）", "辛克乙·力大（同性相克力大）"), s3.ganGuanXi[2].actions) // 官星克身
        assertTrue(s3.tongZhuNotes.any { it.startsWith("时支巳火克时干辛金") }) // 「局中官为用被制重」
        assertTrue(s3.geJuNotes[0], s3.geJuNotes[0].contains("日元旺而克泄耗犹有力——年干戊、日支酉、时干辛、时支巳；贴日干之官杀与日干相冲——从旺不成，身旺用官、伤"))
        // 二节二例二 海伦某女（甲寅 丙寅 甲午 乙丑）：「甲木日元生于寅月旺，年支寅木帮扶月令寅木……甲木日元从强，伤食泄身为用，从强用伤食」——
        // 月令寅午合绊、生月干丙而泄，得年支寅比和帮扶相抵，净受伤一次；时支丑「生于寅月弱又被乙木盖头克制无力」——财官无力、食伤丙午有力不碍从强
        val h = g("甲寅", "丙寅", "甲午", "乙丑")
        assertEquals("身旺", h.wangShuai)
        assertTrue(h.wangShuaiNote, h.wangShuaiNote.contains("得年支寅比和帮扶（【基线】第十章二节二例2「年支寅木帮扶月令寅木」）") && h.wangShuaiNote.contains("净受伤1次"))
        assertTrue(h.geJuNotes[0], h.geJuNotes[0].contains("财官皆无力——时支丑；食伤月干丙、日支午泄身为用——从强用伤食"))
        assertTrue(h.zhiYong.any { it.pair == "日支午—时支丑" && it.text.startsWith("时支丑泄日支午") }) // 「时支丑土财星晦日支午火」
        // 二节三例一 北大村从某（乙巳 壬午 乙卯 己卯）：「乙木日元生于午月弱，年支巳火又帮扶月令午火，乙木日元弱，坐下卯木一次受伤可用，身弱用印比」
        val bc = g("乙巳", "壬午", "乙卯", "己卯")
        assertEquals("日柱乙卯属甲寅旬——旬空子丑", bc.xunKongNote)
        assertEquals("身弱", bc.wangShuai)
        assertEquals("身弱格（扶抑）", bc.geJu)
        assertTrue(bc.geJuNotes[0], bc.geJuNotes[0].contains("日元弱而犹有力之生扶——日支卯（生扶、净受伤1次（犹可用））、时支卯（生扶、无伤）"))
        assertTrue(bc.zhiYong.any { it.pair == "月支午—日支卯" && it.text.startsWith("日支卯木生月支午火") }) // 坐下卯木一次受伤（泄于月令）
        // 二节三例二 长山乡荣某（乙巳 己丑 己卯 己巳）：「己土日元生于丑月弱，日支卯木克身。己土日元弱，时支巳火泄卯木生时干己土比肩帮身为用。」
        val rong = g("乙巳", "己丑", "己卯", "己巳")
        assertEquals("日柱己卯属甲戌旬——旬空申酉", rong.xunKongNote)
        assertEquals("身弱", rong.wangShuai)
        assertEquals("身弱格（扶抑）", rong.geJu)
        // 年支巳为月支丑所泄一次（巳生丑）、得年干乙之生（同柱干生支——第十章四节·四例2）——净受伤 0（原「净受伤1次（犹可用）」）
        assertTrue(
            rong.geJuNotes[0],
            rong.geJuNotes[0].contains("日元弱而犹有力之生扶——时干己（贴日干、坐下有根、无伤——有力）、时支巳（生扶、无伤）；无力之生扶：年支巳（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、月干己（虚浮无根（坐下丑不比不生））"),
        )
        assertTrue(rong.tongZhuNotes.any { it.startsWith("日支卯木克日干己土") }) // 「日支卯木克身」
        assertTrue(rong.zhiYong.any { it.pair == "日支卯—时支巳" && it.text.startsWith("日支卯木生时支巳火") }) // 「时支巳火泄卯木」
        assertTrue(rong.huaNotes.contains("时支巳生时干己——巳火生己土，时支巳火被时干己土化泄")) // 「生时干己土比肩帮身为用」
        // 二节四例一 长山乡马某（乙巳 己卯 辛巳 庚寅）：「辛金日元生于卯月弱，月干己土无根又被年干乙木、月支卯木克制无力生身。
        //   辛金日元从弱。辛金日元坐下巳火官星逢寅卯木生克身有力，命主有官。但年支巳火官星化泄乙木、卯木为命局之大忌。……庚金克寅木组合不吉」
        val ma = g("乙巳", "己卯", "辛巳", "庚寅")
        assertEquals("日柱辛巳属甲戌旬——旬空申酉", ma.xunKongNote)
        assertEquals("身弱", ma.wangShuai)
        assertEquals("从弱格·从财", ma.geJu)
        assertEquals(listOf("乙克己·力大（同性相克力大）"), ma.ganGuanXi[0].actions) // 「被年干乙木……克制」
        assertTrue(ma.tongZhuNotes.any { it.startsWith("月支卯木克月干己土") }) // 「月干己土无根又被……月支卯木克制」
        assertTrue(ma.tongZhuNotes.any { it.startsWith("日支巳火克日干辛金") }) // 「坐下巳火官星……克身有力」
        assertTrue(ma.huaNotes.contains("年干乙坐年支巳——乙木生巳火，乙木被坐下巳火化泄")) // 「年支巳火官星化泄乙木」
        assertTrue(ma.tongZhuNotes.any { it.startsWith("时干庚金克时支寅木") }) // 「庚金克寅木组合不吉」
        // 二节四例二（易友提供 癸卯 戊午 乙酉 辛巳）：「月令午火空亡，乙木日元生于卯年旺，卯木又得年干癸水生，乙木日元旺，取坐下酉金，
        //   时干辛金为用。酉金辛金官星为用受巳火克伤，此命易有官灾，官星在局中受伤无生，一生官灾必重。」
        val yi = g("癸卯", "戊午", "乙酉", "辛巳")
        assertEquals("日柱乙酉属甲申旬——旬空午未（局中月支午空亡）——月令午空亡，以年支卯为令", yi.xunKongNote)
        assertEquals("身旺", yi.wangShuai)
        assertEquals("身旺格（扶抑）", yi.geJu)
        // 「克泄耗犹有力」之列自空亡之支剔除（第十章四节·一（一）2、3——月支午空亡等于没有；2026-12-25 自四节·四例7 起）
        assertTrue(yi.geJuNotes[0], yi.geJuNotes[0].contains("日元旺而克泄耗犹有力——月干戊、日支酉、时干辛、时支巳；生扶2字，未至重重"))
        assertTrue(yi.huaNotes.contains("年干癸坐年支卯——癸水生卯木，卯木当令旺，癸水被卯木旺化")) // 「卯木又得年干癸水生」
        assertTrue(yi.zhiYong.any { it.pair == "日支酉—时支巳" && it.text.startsWith("巳酉合绊") && it.text.contains("两方均减力") }) // 「酉金……受巳火克伤」
        assertTrue(yi.tongZhuNotes.any { it.startsWith("时支巳火克时干辛金") }) // 「辛金官星为用受巳火克伤」
        assertTrue(yi.ganGuanXi[0].actions.first().startsWith("戊癸相合")) // 年干癸与月干戊相合互绊
        // 二节五例一 绥凌孙某（戊戌 甲寅 庚申 丙子）：「月令虽为雨水前寅木，但庚金生于寅月应以弱论。时干丙火克庚金，庚金日元弱，
        //   取印比为用。此八字组合时支子水空亡不吉，丙火官虽不旺但在局中无制又克庚金日元，易有官灾。……寅木财星为雨水前弱又受申金冲」
        val sun = g("戊戌", "甲寅", "庚申", "丙子")
        assertEquals("日柱庚申属甲寅旬——旬空子丑（局中时支子空亡）", sun.xunKongNote)
        assertEquals("身弱", sun.wangShuai)
        assertEquals("身弱格（扶抑）", sun.geJu)
        assertEquals(listOf("丙克庚·力大（同性相克力大）"), sun.ganGuanXi[2].actions) // 「时干丙火克庚金」
        assertTrue(sun.zhiYong.any { it.pair == "月支寅—日支申" && it.text.startsWith("寅申相冲") }) // 「寅木财星……受申金冲」
        assertTrue(sun.zhiYong.any { it.pair == "日支申—时支子" && it.text.endsWith("空则不作用于人，不计日支申减力") }) // 时支子空亡——「空亡在时支出现为空……分析旺衰时不予考虑」（第十章四节·一（一）3）
        assertTrue(sun.geJuNotes[0], sun.geJuNotes[0].contains("日元弱而犹有力之生扶——日支申（生扶、净受伤1次（犹可用））")) // 「取印比为用」——坐下申金一次受伤犹可用
        // 二节六例一 湖北召某（丙申 庚寅 壬戌 丙午）：「此命为从弱格易判。戌土官星在局中被寅木克伤，易有官灾。但是寅木被二金克制大吉，
        //   局中年干丙火克制二金不吉。一但丙火变旺时易有官灾。……甲午大运，午火又合绊寅戌，戌土官星受伤。」
        val zhao = g("丙申", "庚寅", "壬戌", "丙午")
        assertEquals("日柱壬戌属甲寅旬——旬空子丑", zhao.xunKongNote)
        assertEquals("身弱", zhao.wangShuai)
        assertEquals("从弱格·从财", zhao.geJu)
        assertTrue(zhao.zhiYong.any { it.pair == "月支寅—日支戌" && it.text.startsWith("月支寅木克日支戌土") }) // 「戌土官星在局中被寅木克伤」
        assertTrue(zhao.zhiYong.any { it.pair == "年支申—月支寅" && it.text.startsWith("寅申相冲") }) // 「寅木被二金克制」
        assertEquals(listOf("丙克庚·力大（同性相克力大）"), zhao.ganGuanXi[0].actions) // 「年干丙火克制二金」——月干庚
        assertTrue(zhao.tongZhuNotes.any { it.startsWith("年干丙火克年支申金") }) // 「年干丙火克制二金」——年支申
        assertTrue(zhao.tongZhuNotes.any { it.startsWith("月干庚金克月支寅木") })
        assertTrue(zhao.zhiYong.any { it.pair == "日支戌—时支午" && it.text.startsWith("午戌合绊") }) // 「午火又合绊寅戌」
        assertTrue(zhao.geJuNotes[0], zhao.geJuNotes[0].contains("日元弱而无有力之生扶——年支申（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、月干庚（虚浮无根（坐下寅不比不生））"))
        // 二节六例二 王庆提供（辛亥 丁酉 丙午 乙未）：「月令酉金三次受伤无力，年支亥水泄酉金不克日元丙火，丙火日元从强。局中酉金财星旺受制重
        //   必为大富，亥水官星泄酉金财星启了好作用」——引擎：身旺（坐下午火为根一次受伤、得时干乙木生）；从强格·从比【基线】：月令酉受制二次
        //   （午克、丁克）而生年支亥泄之，合为三次方无力（唯施于从强之判）；年支亥（官）虽得生有力，而所减者唯月令酉之力——启了好作用，不碍从强
        val wq = g("辛亥", "丁酉", "丙午", "乙未")
        assertEquals("身旺", wq.wangShuai)
        assertEquals("从强格·从比", wq.geJu)
        assertEquals("二次受制", wq.ld("月支酉").zhiZhi)
        assertTrue(wq.zhiYong.any { it.pair == "年支亥—月支酉" && it.text.startsWith("月支酉金生年支亥水") }) // 「年支亥水泄酉金」
        assertTrue(wq.zhiYong.any { it.pair == "日支午—月支酉" && it.text.startsWith("日支午火克月支酉金") }) // 「午克」
        assertTrue(wq.tongZhuNotes.any { it.startsWith("月干丁火克月支酉金") }) // 「丁克」
        // 第八章五例（丁酉 甲辰 丙寅 乙未）：「月令辰土……三次受制已无力，丙火日元反旺必从」——年支酉（财）唯合绊月令辰，启了好作用，从强格·从比
        assertEquals("从强格·从比", g("丁酉", "甲辰", "丙寅", "乙未").geJu)
        // 二节六例三（易友送一命例 丙午 丁酉 辛未 己丑）：「月令酉金三次受到制无力，时干己土弱，时支丑土受伤又不生辛金，辛金日元从弱。」
        //   ——月令三次受制（午克、未克、丁克）与师断恰合；时干己土虚浮无根亦合；时支丑土（金印）一次受伤（丑未冲）、生于酉月休、不得生——
        //   「受伤又不生辛金」：**2026-12-28 由不合转合**——【基线】日主无根（辛坐未，未戌不生金）者，时支之印衰于季令而不得生者不生日元
        //   （第十一章一节三例2「时支午火不生日元己土」）；原以丑一次受伤犹计可用，作身弱格（扶抑）
        val yi3 = g("丙午", "丁酉", "辛未", "己丑")
        assertEquals("日柱辛未属甲子旬——旬空戌亥", yi3.xunKongNote)
        assertEquals("身弱", yi3.wangShuai)
        assertEquals("三次受制", yi3.ld("月支酉").zhiZhi)
        assertEquals("从弱格·从官杀", yi3.geJu)
        assertTrue(
            yi3.geJuNotes[0],
            yi3.geJuNotes[0].endsWith(
                "本局：日元弱而无有力之生扶——月支酉（生扶、净受伤3次（无力））、时干己（虚浮无根（坐下丑不比不生））、" +
                    "时支丑（印星在时支、衰于季令（休之地）而不得生——不生日元（第十一章一节三例2「时支午火不生日元己土」））；克泄耗：从官杀（官杀）3字、从财（财）0字、从食伤（食伤）0字——从其旺者：从弱格·从官杀。",
            ),
        )
        assertTrue(yi3.zhiYong.any { it.pair == "日支未—月支酉" && it.text.startsWith("日支未土克月支酉金") }) // 「未戌土之中藏火，克金」
        assertTrue(yi3.zhiYong.any { it.pair == "日支未—时支丑" && it.text.startsWith("丑未相冲") }) // 「时支丑土受伤」
        assertEquals(listOf("丁克辛·力大（同性相克力大）"), yi3.ganGuanXi[1].actions) // 月干丁火七杀克身——「局中官星作用非凡」
        // 二节七例一 绥凌粮库张某（辛卯 戊戌 己丑 丙寅）：「己土日元生于戌月偏旺，年支卯木被月令戌土合绊，时支寅木通过时干丙火通关来
        //   生日元己土，日支丑土生于戌月弱又二次受伤无力耗身，己土日元必从强格。」——丑戌互刑：令为旺者受伤力轻不计（第十章·二【基线】），
        //   日支丑二次受伤（丑戌刑、时支寅木克之）无力；年支卯为月令戌所合绊、时支寅泄于时干丙——财官皆无力，从强格·从比
        val zs = g("辛卯", "戊戌", "己丑", "丙寅")
        assertEquals("日柱己丑属甲申旬——旬空午未", zs.xunKongNote)
        assertEquals("身旺", zs.wangShuai)
        assertEquals("从强格·从比", zs.geJu)
        assertTrue(
            zs.wangShuaiNote,
            zs.wangShuaiNote.contains("月支戌在局中受伤一次") &&
                zs.wangShuaiNote.contains("其中丑戌互刑——两方均受伤——令为旺者受伤力轻，不计（第十章·二；二节七例1【基线】）") &&
                zs.wangShuaiNote.endsWith("属旺（第七章例一）：日主旺"),
        )
        assertEquals("二次受制", zs.ld("日支丑").zhiZhi)
        assertTrue(zs.zhiYong.any { it.pair == "年支卯—月支戌" && it.text.startsWith("卯戌合绊") }) // 「年支卯木被月令戌土合绊」
        assertTrue(zs.huaNotes.contains("时支寅生时干丙——寅木生丙火，时支寅木被时干丙火化泄")) // 「时支寅木通过时干丙火通关」
        assertEquals(listOf("丙生己·力小（异性相生力小）"), zs.ganGuanXi[2].actions) // 时干丙火生日元己土
        assertTrue(zs.geJuNotes[0], zs.geJuNotes[0].contains("日元旺，生扶3字（月干戊、月支戌、时干丙），财官皆无力——年支卯、时支寅——从强格·从比"))
        // 二节七例三 上集镇某儿童张某（癸未 丁巳 丙午 戊戌）：「丙火日元生于巳月旺，年干癸水弱又被坐下未土克制已经无力。丙火日元从强，
        //   时干戊土旺又有坐下戌土强根也为用。属从强用伤食。」——流年干（癸未年）之于命局之干：合绊时干戊、克日元丙，另见 YunBoAnLiTest
        val et = g("癸未", "丁巳", "丙午", "戊戌")
        assertEquals("日柱丙午属甲辰旬——旬空寅卯", et.xunKongNote)
        assertEquals("身旺", et.wangShuai)
        assertEquals("从强格·从比", et.geJu)
        assertTrue(et.tongZhuNotes.any { it.startsWith("年支未土克年干癸水") }) // 「年干癸水弱又被坐下未土克制已经无力」
        assertTrue(et.geJuNotes[0], et.geJuNotes[0].contains("财官皆无力——年干癸；食伤年支未、时干戊、时支戌泄身为用——从强用伤食")) // 「时干戊土旺又有坐下戌土强根也为用」
        // 二节八例一 名模林某（甲寅 乙亥 甲戌 丁卯）：「甲木日元生于亥月旺相无疑，日支戌土生于亥月弱又被甲木盖头克，时支卯木合绊，
        //   甲木日元从强。时支丁火泄身也为用。」——克令之支（日支戌）自身净受伤二次、力尽失者不任克，不计其伤（第七章·七【基线】）：
        //   月令亥唯寅亥合绊一伤，日主旺；财官唯日支戌无力、时干丁泄身为用——从强用伤食（运岁之条另见 YunBoAnLiTest）
        val lin = g("甲寅", "乙亥", "甲戌", "丁卯")
        assertEquals("日柱甲戌属甲戌旬——旬空申酉", lin.xunKongNote)
        assertEquals("身旺", lin.wangShuai)
        assertEquals("从强格·从比", lin.geJu)
        assertTrue(
            lin.wangShuaiNote,
            lin.wangShuaiNote.contains("月支亥在局中受伤一次") &&
                lin.wangShuaiNote.contains("其中日支戌土克月支亥水·力小（异性相克力小）——克者自身在局中力尽失，不任克，不计（第七章·七；二节八例1【基线】）") &&
                lin.wangShuaiNote.endsWith("属旺（第七章例一）：日主旺"),
        )
        assertEquals("二次受制", lin.ld("日支戌").zhiZhi) // 「日支戌土生于亥月弱又被甲木盖头克，时支卯木合绊」
        assertTrue(lin.tongZhuNotes.any { it.startsWith("日干甲木克日支戌土") }) // 「被甲木盖头克」
        assertTrue(lin.zhiYong.any { it.pair == "日支戌—时支卯" && it.text.startsWith("卯戌合绊") }) // 「时支卯木合绊」「戌土合绊卯木」
        assertTrue(lin.zhiYong.any { it.pair == "日支戌—月支亥" && it.text.startsWith("日支戌土克月支亥水") }) // 「戌土财星克亥水印星为局中之大忌」
        assertTrue(
            lin.geJuNotes[0],
            lin.geJuNotes[0].contains("日元旺，生扶5字（年干甲、年支寅、月干乙、月支亥、时支卯），财官皆无力——日支戌；食伤时干丁泄身为用——从强用伤食"),
        )
        // 二节九例 绥凌刘某（甲午 丁丑 乙酉 丙子）：「此命局从弱格，酉金坐下逢月支丑土相生，此命为官，时支子水泄酉金不吉为官不大。」
        //   ——**2026-12-31 feat da312fd 落地后与师断之格局相合**：时支子（偏印）丑月死、得日支酉之生——偏印虽得生亦不生日元，作从弱格·从食伤（从儿）；
        //   此前引擎以时支子（印）无伤、又得日支酉之生为有力之生扶，作身弱格（扶抑）（不合）（运岁之条另见 YunBoAnLiTest）
        val liu = g("甲午", "丁丑", "乙酉", "丙子")
        assertEquals("日柱乙酉属甲申旬——旬空午未", liu.xunKongNote) // 年支午不以空亡论——太岁不能空（第十章四节·一（一）1）
        assertEquals(listOf("年支午虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"), liu.kongWangNotes)
        assertEquals("身弱", liu.wangShuai)
        assertEquals("从弱格·从食伤（从儿）", liu.geJu)
        assertTrue(
            liu.geJuNotes[0],
            liu.geJuNotes[0].endsWith("本局：日元弱而无有力之生扶——年干甲（不贴日干，不直接生身）、时支子（印星（偏印）在时支、衰于季令（死之地），虽得生1次亦不生日元（第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子「乙木日元从弱」；二节九例 绥凌刘某 甲午 丁丑 乙酉 丙子「此命局从弱格」——【基线，待师示】））；克泄耗：从官杀（官杀）1字、从财（财）1字、从食伤（食伤）3字——从其旺者：从弱格·从食伤（从儿）。"),
        )
        assertTrue(liu.zhiYong.any { it.pair == "月支丑—日支酉" && it.text.startsWith("酉丑合绊") && it.text.contains("日支酉增力") }) // 「酉金坐下逢月支丑土相生」
        assertTrue(liu.zhiYong.any { it.pair == "日支酉—时支子" && it.text.startsWith("日支酉金生时支子水") }) // 「时支子水泄酉金」
        assertTrue(liu.tongZhuNotes.any { it.startsWith("日支酉金克日干乙木") }) // 坐下七杀——「此命为官」
        // 第十章三节二例 绥凌管某（壬子 乙巳 庚申 甲申）：「月令巳火官星二次受制，命主为官，但巳火同时也被乙木生，所以为官不会大……
        //   命局中存在子水克巳火，申金与巳火互绊相互制约，乙木生巳火的固定组合。」——身弱用印比（运岁之条另见 YunBoAnLiTest）。
        //   师计月令巳火「二次受制」（子水克之、申金绊之）——年支子虽在旬空，太岁不能空（第十章四节·一（一）1），其克照计：之数恰合
        val guan = g("壬子", "乙巳", "庚申", "甲申")
        assertEquals("日柱庚申属甲寅旬——旬空子丑", guan.xunKongNote)
        assertEquals(listOf("年支子虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"), guan.kongWangNotes)
        assertEquals("二次受制", guan.ld("月支巳").zhiZhi) // 「月令巳火官星二次受制」
        assertEquals("年支子水克月支巳火·力小（异性相克力小）", guan.zhiYong.first { it.pair == "年支子—月支巳" }.text)
        assertEquals("身弱", guan.wangShuai)
        assertEquals("身弱格（扶抑）", guan.geJu)
        assertTrue(
            guan.geJuNotes[0],
            guan.geJuNotes[0].contains("日元弱而犹有力之生扶——日支申（生扶、净受伤1次（犹可用））、时支申（生扶、无伤）"),
        )
        assertTrue(guan.zhiYong.any { it.pair == "年支子—月支巳" && it.text.startsWith("年支子水克月支巳火") }) // 「子水克巳火」
        assertTrue(guan.zhiYong.any { it.pair == "月支巳—日支申" && it.text.startsWith("巳申合绊") && it.text.contains("两方均减力") }) // 「申金与巳火互绊相互制约」
        assertTrue(guan.huaNotes.any { it.startsWith("月干乙坐月支巳") && it.contains("乙木生巳火") }) // 「乙木生巳火的固定组合」
        // 第十章三节四例 龚某（壬辰 癸丑 戊午 庚申）：「月令丑空，此命身弱。身弱用印局中有食被制必为官命……」（运岁之条另见 YunBoAnLiTest）
        val gong = g("壬辰", "癸丑", "戊午", "庚申")
        assertEquals("日柱戊午属甲寅旬——旬空子丑（局中月支丑空亡）——月令丑空亡，以年支辰为令", gong.xunKongNote)
        assertEquals("身弱", gong.wangShuai)
        assertEquals("身弱格（扶抑）", gong.geJu)
        assertTrue(
            gong.geJuNotes[0],
            gong.geJuNotes[0].contains("日元弱而犹有力之生扶——日支午（生扶、无伤）；弱而扶得起——身弱格（扶抑格）"),
        )
        assertTrue(gong.zhiYong.any { it.pair == "月支丑—日支午" && it.text.endsWith("空则不作用于人，不计日支午减力（被泄晦）") }) // 月支丑空亡不泄日支午——「局中唯一的用神」（午火印星）无伤
        assertTrue(gong.zhiYong.any { it.pair == "日支午—时支申" && it.text.startsWith("日支午火克时支申金") }) // 印克食——「局中有食被制」
        // 第十章三节五例 岳飞（癸未 乙卯 甲子 己巳）：「此命从强格。局中未土为大忌，卯木制未大吉，从强用劫力大，局中无官必为官命，
        //   但是若无未、己二土格局不会如此之高。」（运岁之条另见 YunBoAnLiTest）——时干己（财）为日干甲所合绊、年支未为月令卯所绊：
        //   财官皆无力，从强格·从比（师曰「从强用劫」）〔第十章四节十一·论格局高低 5 之又例 同盘重出（2026-12-26 到）：「局中未土、己土为大忌，卯木制未、甲制己大吉，
        //   己、未被制格局方成从强」——「甲制己」即此「甲克己」之条；忌神之名（从强格忌财官）与师合；运岁之条、重出之锚另见 YunBoAnLiTest〕
        val yue = g("癸未", "乙卯", "甲子", "己巳")
        assertEquals("日柱甲子属甲子旬——旬空戌亥", yue.xunKongNote)
        assertEquals("身旺", yue.wangShuai)
        assertEquals("从强格·从比", yue.geJu)
        assertTrue(yue.zhiYong.any { it.pair == "年支未—月支卯" && it.text.startsWith("卯未合绊") }) // 「卯木制未」——引擎以卯未墓地半合、两方均减力言之
        assertEquals(
            listOf("甲己相合·合化土（一六之合）——命局相邻二干不以化论，相合为互绊", "甲克己·力小（异性相克力小）"),
            yue.ganGuanXi[2].actions, // 时干己（财）与日干相合互绊——无力
        )
        assertTrue(
            yue.geJuNotes[0],
            yue.geJuNotes[0].contains("日元旺，生扶4字（年干癸、月干乙、月支卯、日支子），财官皆无力——年支未、时干己") &&
                yue.geJuNotes[0].contains("食伤时支巳泄身为用——从强用伤食"),
        )
        // 阎锡山命造（癸未 辛酉 乙酉 丁亥）：「局中官杀虽旺，有旺印化泄却不从弱。局中官杀旺被制大吉，命主官居高位，统领一方土地。
        //   局中亥水、癸水、未土制局中杀星大吉。」（运岁之条另见 YunBoAnLiTest）
        val yan = g("癸未", "辛酉", "乙酉", "丁亥")
        assertEquals("日柱乙酉属甲申旬——旬空午未", yan.xunKongNote) // 年支未不以空亡论——「未土制局中杀星」照计
        assertEquals(listOf("年支未虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"), yan.kongWangNotes)
        assertEquals("年支未土克月支酉金·力大（同性相克力大）——未戌土之中藏火，克金", yan.zhiYong.first { it.pair == "年支未—月支酉" }.text)
        assertEquals("身弱", yan.wangShuai)
        assertEquals("身弱格（扶抑）", yan.geJu)
        assertTrue(yan.zhiYong.any { it.pair == "日支酉—时支亥" && it.text.startsWith("日支酉金生时支亥水") }) // 「有旺印化泄」
        assertTrue(yan.tongZhuNotes.any { it.startsWith("时支亥水克时干丁火") }) // 时支亥水克同柱时干丁火（「亥水……制局中杀星」之何以言制杀，待师示）
        assertEquals(listOf("乙辛相冲——相冲双方均减力，旺者减力小，弱者减力大（乙之木力弱，减力大）", "辛克乙·力大（同性相克力大）"), yan.ganGuanXi[1].actions)
        assertTrue(
            yan.geJuNotes[0],
            yan.geJuNotes[0].contains("日元弱而犹有力之生扶——时支亥（生扶、无伤）；无力之生扶：年干癸（不贴日干，不直接生身）"),
        )
        // 例二十一之判语：令戌为月干甲所克而得年支午合绊之生——既逢生又受制，作用相互抵消
        val e21 = g("甲午", "甲戌", "丁酉", "癸卯")
        assertTrue(e21.wangShuaiNote, e21.wangShuaiNote.contains("既逢生又受制，作用相互抵消，净受伤0次"))
        // 从格之判语举例：例一——印比之字皆无力
        val e1 = g("甲子", "丁卯", "壬寅", "癸卯")
        assertTrue(e1.geJuNotes[0], e1.geJuNotes[0].contains("日元弱而无有力之生扶——年支子（生同柱之干甲（食伤）而化泄——生扶尽失）、时干癸（虚浮无根（坐下卯不比不生））"))
        // 从弱之用神与取象
        assertTrue(e1.geJuNotes[1].contains("用神为财、官、伤，忌神为印枭、比劫") && e1.geJuNotes[1].contains("从食伤者主智"))
        assertTrue(g("甲辰", "癸酉", "戊辰", "壬子").geJuNotes[1].contains("从财入格者，因财星独旺，得运助为大富之命"))
        assertTrue(g("癸丑", "甲寅", "己丑", "甲子").geJuNotes[1].contains("从官格主贵"))
        assertTrue(g("己巳", "戊辰", "庚寅", "丁丑").geJuNotes[1].contains("从印主名气"))
    }

    @Test
    fun `第九章三 化格 唯日干与月干时干之合论之 合而不化不算化格 年干月干之合不论`() {
        fun g(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 三例1（乙卯 乙酉 庚辰 戊寅）：日干庚与月干乙相合——「月干乙木合身」；化神金
        val a = g("乙卯", "乙酉", "庚辰", "戊寅").huaGeNote
        assertTrue(
            a,
            a.startsWith("第九章·三 化格：日干庚与月干乙相合（乙庚合化金——合身）——化格须合化（日干庚随乙庚合化而变性），合而不化不算化格；") &&
                a.contains("本局依第二章·三「命局中的相邻二干不以化论」作合绊，不入化格（合化之特定条件待师示）") &&
                a.endsWith("行运以化神金运、生金运为吉，克、泄、耗金运为凶"),
        )
        // 四例三 刘中堂（甲子 丙寅 己丑 甲子）：日干己与时干甲相合——「时干甲木合身不吉」；化神土
        val b = g("甲子", "丙寅", "己丑", "甲子").huaGeNote
        assertTrue(b, b.startsWith("第九章·三 化格：日干己与时干甲相合（甲己合化土——合身）") && b.endsWith("行运以化神土运、生土运为吉，克、泄、耗土运为凶"))
        // 八章二例一（甲寅 己巳 丙子 庚寅）：年干甲与月干己相合——不论化格
        assertEquals(
            "第九章·三 化格：年干甲与月干己相合（甲己合化土）——年干与月干、地支之合，不论是否合化，概不以化格论",
            g("甲寅", "己巳", "丙子", "庚寅").huaGeNote,
        )
        // 日干无合、年月亦无合者——空
        assertEquals("", g("丙午", "庚寅", "癸亥", "乙卯").huaGeNote)
        assertEquals("", g("乙亥", "戊寅", "丙子", "甲午").huaGeNote)
    }

    @Test
    fun `第十章一 命局作用七条 相邻直接作用 隔位不直接作用 例1高官林某从弱 例2河北董某月令三次被制反旺`() {
        fun g(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 一～三：年与月、月与日、日与时直接作用；四～五：年不与日、月不与时直接作用（引擎以相邻论）
        val e = g("丁未", "辛亥", "庚寅", "己卯")
        assertEquals(listOf("年干—月干", "月干—日干", "日干—时干"), e.ganGuanXi.map { it.label })
        fun idx(label: String) = PillarBranchLabels.indexOfFirst { label.startsWith(it) }
        e.zhiYong.forEach { z ->
            val (p, q) = z.pair.split("—")
            assertEquals("唯相邻二支直接作用：${z.pair}", 1, kotlin.math.abs(idx(p) - idx(q)))
        }
        assertTrue(e.zhiYong.none { z -> z.pair.contains("年支") && z.pair.contains("日支") })
        assertTrue(e.zhiYong.none { z -> z.pair.contains("月支") && z.pair.contains("时支") })
        // 例1（高官林某 丁未 辛亥 庚寅 己卯，午未空，从弱格）：「庚金生于亥月弱，月干辛金、时干己土弱而无根。此命局为从弱格，
        //   丁火官星不直接克庚金但克辛金使辛金受制不帮日元庚金，丁火官星启了好作用为官……日支寅木不克年支未土，时干己土不生月干辛金，
        //   月令亥水不生时支卯木。年支未土克月令亥水，月令亥水生日支寅木，卯木帮扶寅木，己土生庚金」
        assertEquals("日柱庚寅属甲申旬——旬空午未", e.xunKongNote)
        assertEquals(listOf("年支未虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"), e.kongWangNotes)
        assertEquals("身弱", e.wangShuai)
        assertEquals("从弱格·从财", e.geJu)
        assertTrue(
            e.geJuNotes[0],
            e.geJuNotes[0].contains("日元弱而无有力之生扶——月干辛（虚浮无根") && e.geJuNotes[0].contains("时干己（虚浮无根"),
        )
        assertEquals(listOf("丁克辛·力大（同性相克力大）"), e.ganGuanXi[0].actions) // 「丁火官星……直接克辛金而不克日元庚金」
        assertEquals(listOf("己生庚·力小（异性相生力小）"), e.ganGuanXi[2].actions) // 「己土生庚金」
        // 「年支未土克月令亥水」——年支未虽在旬空，太岁不能空（第十章四节·一（一）1），其克照计：月令亥二次受制（未克之、寅亥合绊之）
        assertEquals("年支未土克月支亥水·力大（同性相克力大）", e.zhiYong.first { it.pair == "年支未—月支亥" }.text)
        assertEquals("二次受制", e.ld("月支亥").zhiZhi)
        // 「月令亥水生日支寅木」——寅亥相邻为六合合绊（寅增力、亥减力），即亥生寅之用
        assertTrue(e.zhiYong.any { it.pair == "月支亥—日支寅" && it.text.startsWith("寅亥合绊") && it.text.contains("日支寅增力") })
        // 例2（河北董某 甲辰 己巳 庚申 丙戌，子丑空）：「庚金日元生于巳月弱，但是月令巳火被三次制力量已经很小了……月令三次被制，
        //   局中只有时柱制身，综合分析庚金日元旺」；「日支申金被月令巳火、时支戌土二次克伤帮身力小，月干己土又被年干甲木合绊生身力微」
        val d = g("甲辰", "己巳", "庚申", "丙戌")
        assertEquals("日柱庚申属甲寅旬——旬空子丑", d.xunKongNote)
        assertEquals("身旺", d.wangShuai)
        assertEquals("身旺格（扶抑）", d.geJu) // 讲义标「从弱格」而文曰「庚金日元旺」——标与文不一
        assertEquals(3, d.ld("月支巳").zhi + 1 - d.ld("月支巳").zeng) // 力度簿二次受制＋生同柱月干己（印）之泄伤
        assertTrue(
            d.wangShuaiNote,
            d.wangShuaiNote.contains("月支巳在局中三次受伤") &&
                d.wangShuaiNote.contains("月支巳火生月干己土（同柱支生干，干为印枭） → 泄伤") &&
                d.wangShuaiNote.endsWith("不足以制身——日元反旺（第八章五例「月令辰土……三次受制已无力，丙火日元反旺必从」、第十章例2「月令三次被制……综合分析庚金日元旺」）：日主旺"),
        )
        assertEquals("二次受制", d.ld("日支申").zhiZhi) // 「日支申金被月令巳火、时支戌土二次克伤」
        assertTrue(d.ganGuanXi[0].actions.first().startsWith("甲己相合")) // 「月干己土又被年干甲木合绊」
        assertEquals("第九章·三 化格：年干甲与月干己相合（甲己合化土）——年干与月干、地支之合，不论是否合化，概不以化格论", d.huaGeNote)
    }

    @Test
    fun `第十章二三诸例 蔡成勋从弱 滴天髓例身旺不从 例三墓月弱之例外 绥凌庄某身旺不从 姜某蒋介石身弱 二节例三坐下根净受伤为零`() {
        fun g(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 二·例1 蔡成勋命造（壬申 庚戌 乙卯 乙酉，子丑空，从弱格）：「日支卯木二次受伤无力帮身。乙木日元从弱。其中月支戌土与
        //   日支卯木合绊，戌土旺卯木弱卯木受伤力大。日支卯木与时支酉金相冲，卯木已经受伤一次，酉金必然旺于卯木。卯酉相冲卯木受伤力大」
        val c = g("壬申", "庚戌", "乙卯", "乙酉")
        assertEquals("日柱乙卯属甲寅旬——旬空子丑", c.xunKongNote)
        assertEquals("身弱", c.wangShuai)
        assertEquals("从弱格·从官杀", c.geJu)
        assertEquals("二次受制", c.ld("日支卯").zhiZhi)
        assertEquals(
            "卯戌合绊（六合·合化火）——两方均减力〔第十章·二：相合为双方均受伤，月支戌旺受伤力轻、日支卯弱受伤力重〕",
            c.zhiYong.first { it.pair == "月支戌—日支卯" }.text,
        )
        assertTrue(c.zhiYong.any { it.pair == "日支卯—时支酉" && it.text.startsWith("卯酉相冲") && it.text.contains("（日支卯弱，受伤）") })
        // 二·例2《滴天髓》命例（丙申 庚寅 庚申 辛巳）：「月令寅木看似三次受伤无力，但是有年干丙火克制庚申二金。寅木虽然受伤三次
        //   但是应有力……属身旺不从用财官」——引擎：月令三次受伤日元反旺，身旺而不从（克泄耗之年干丙、时支巳犹有力）
        val d = g("丙申", "庚寅", "庚申", "辛巳")
        assertEquals("身旺", d.wangShuai)
        assertEquals("身旺格（扶抑）", d.geJu)
        assertEquals("三次受制", d.ld("月支寅").zhiZhi)
        assertEquals(listOf("丙克庚·力大（同性相克力大）"), d.ganGuanXi[0].actions) // 「年干丙火克制庚申二金」
        assertTrue(d.zhiYong.any { it.pair == "日支申—时支巳" && it.text.startsWith("巳申合绊") && it.text.contains("时支巳旺受伤力轻、日支申弱受伤力重") }) // 「时支巳火合克辛申二金」
        // 〔第十章四节十一·论格局高低 5 之又例二 同盘重出（2026-12-26 到）：「此命局有巳、丙二火方成局，局中比劫（忌神）旺被官杀制格局必高。」——
        //   较前出增「局中比劫（忌神）旺被官杀制格局必高」（「方成局」后句号作逗号），名去「例2：」，余同；身旺、身旺格（扶抑）同前——判法与核对数无改〕
        // 「局中比劫（忌神）旺被官杀制」——比劫四字（年支申、月干庚、日支申、时干辛）：身旺格之忌神为印枭、比劫（忌神之名与师合）；
        //   官杀（年干丙、时支巳）制之——年干丙克月干庚（上）、克年支申（同柱）；时支巳合日支申（巳申合绊）、克时干辛（同柱）
        assertEquals("印枭·比劫（扶持日元）：年支申（比肩）、月干庚（比肩）、日支申（比肩）、时干辛（劫财）", d.yongShenNotes.first { it.startsWith("印枭·比劫（扶持日元）") })
        assertEquals("财·官·伤（抑制日元）：年干丙（七杀）、月支寅（偏财）、时支巳（七杀）", d.yongShenNotes.first { it.startsWith("财·官·伤（抑制日元）") })
        assertTrue("${d.tongZhuNotes}", d.tongZhuNotes.contains("年干丙火克年支申金·力大（同性）——天干作用地支，年支申减力")) // 「克制庚申二金」之申
        assertTrue("${d.tongZhuNotes}", d.tongZhuNotes.contains("时支巳火克时干辛金·力大（同性）——地支作用天干，时干辛减力")) // 「合克辛申二金」之辛
        assertEquals(listOf("日支申 减力", "时支巳 减力"), d.zhiYong.first { it.pair == "日支申—时支巳" }.effects) // 「合克辛申二金」之申
        // 「比劫旺」——比劫四字；「格局必高」「必为高官」「一生官运亨通」「省长之职位」——格局高低、应事之法，细则未授，不判
        // 二·例3（戊戌 丙辰 壬申 甲辰，戌亥空，身旺用官伤）：「壬水日元生于辰月虽不太旺，但是坐下申金印星生于辰月旺而生身……
        //   身旺不从取官伤为用。其中辰戌相冲，辰土旺于月令受伤力小，戌土受伤力大」——阳干墓月弱之例外【基线】
        val t = g("戊戌", "丙辰", "壬申", "甲辰")
        assertEquals("身旺", t.wangShuai)
        assertEquals("身旺格（扶抑）", t.geJu)
        assertTrue(
            t.wangShuaiNote,
            t.wangShuaiNote.startsWith("阳干生于墓月本以弱论——壬水生辰月（水之墓）；然坐下申金（印星）生于辰月相而不受制，旺而生身") &&
                t.wangShuaiNote.endsWith("身旺不从」——【基线】墓月弱之例外，待师示）：日主旺"),
        )
        // 师断「辰土旺于月令受伤力小，戌土受伤力大」——年支戌虽在旬空，太岁不能空（第十章四节·一（一）1），辰戌之冲照计
        assertEquals(
            "辰戌相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（二者之力均）",
            t.zhiYong.first { it.pair == "年支戌—月支辰" }.text,
        )
        assertEquals("受制一次", t.ld("月支辰").zhiZhi)
        // 三·例1 绥凌庄某（甲寅 戊辰 丙申 庚寅，辰巳空，身旺用财官伤）：「月令辰土空亡，以年支寅木为令，丙火日元生于寅年旺，
        //   但坐下申金与时干庚金耗身为用，此命身旺不从」——**格局与师断不合（自第十章四节·一（一）落地后由合转不合）**：原以日支申得
        //   月支辰之生（既逢生又受制相抵）而有力；今空亡之月支辰「等于没有」不生申（第九章五例1「巳火在出世时是空的……出旬不空。
        //   巳生丑土助其身」），申为月支寅、时支寅所冲二次受伤、不得生——引擎基线以克泄耗之支二次受伤者为无力，作从强格·从印
        val z = g("甲寅", "戊辰", "丙申", "庚寅")
        assertEquals("日柱丙申属甲午旬——旬空辰巳（局中月支辰空亡）——月令辰空亡，以年支寅为令", z.xunKongNote)
        assertEquals("身旺", z.wangShuai)
        assertEquals("从强格·从印", z.geJu)
        assertEquals(0, z.ld("日支申").zeng) // 辰空亡不生申
        assertEquals("二次受制", z.ld("日支申").zhiZhi) // 月支寅、时支寅冲之
        assertEquals(
            "月支辰土生日支申金·力大（同性相生力大）——然月支辰空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）2），空则不作用于人，不计日支申得生",
            z.zhiYong.first { it.pair == "月支辰—日支申" }.text,
        )
        assertEquals(listOf("丙克庚·力大（同性相克力大）"), z.ganGuanXi[2].actions) // 「日元也和其它干支一样作用」——日元丙克时干庚
        assertTrue(z.huaNotes.isEmpty() && z.ganHuaNotes.contains("日干丙生月干戊——丙火生戊土，日干丙火被月干戊土化泄")) // 「丙火日元生月干戊土」——日元也作用他干
        // 二节·例1 北京姜某（庚寅 丙戌 戊子 癸丑，午未空，身弱用印比）：「戊土日元生于戌月弱，时干癸水合绊戊土，戊土日元身弱，
        //   月干丙火坐下有根可生身不从弱」
        val j = g("庚寅", "丙戌", "戊子", "癸丑")
        assertEquals("身弱", j.wangShuai)
        assertEquals("身弱格（扶抑）", j.geJu)
        assertTrue(j.geJuNotes[0], j.geJuNotes[0].contains("日元弱而犹有力之生扶——月干丙（贴日干、坐下有根、无伤——有力）、月支戌"))
        assertTrue(j.ganGuanXi[2].actions.first().startsWith("戊癸相合")) // 「时干癸水合绊戊土」（讲义作「时支」）
        assertEquals(listOf("丙克庚·力大（同性相克力大）"), j.ganGuanXi[0].actions) // 「年干庚金食神克制年支寅木官星」——年支寅另为年干庚所克
        assertTrue(j.tongZhuNotes.any { it.startsWith("年干庚金克年支寅木") })
        assertEquals(
            "子丑合绊（六合·合化土）——两方均减力〔第十章·二：相合为双方均受伤，时支丑旺受伤力轻、日支子弱受伤力重〕",
            j.zhiYong.first { it.pair == "日支子—时支丑" }.text,
        )
        // 二节·例2 蒋介石（丁亥 庚戌 己巳 庚午，戌亥空，身弱用印比）：「月令戌土空亡为真空，以年支亥水为令。日元己土在亥月不旺偏弱。
        //   己土有坐下巳火生身，年支亥水在局中无伤，又有庚金坐在月上泄己土，日元己土综合分析偏弱」
        val kc = g("丁亥", "庚戌", "己巳", "庚午")
        assertEquals("身弱", kc.wangShuai)
        assertEquals("身弱格（扶抑）", kc.geJu)
        // 第十章四节·一（一）：年支亥虽在旬空——太岁不能空，不以空亡论（1）；月令戌空亡以年支亥为令（2）——原「月令、年支皆空亡，
        //   何以代令待师示」之疑至此有其解；月支戌空亡不作用于人——「年支亥水在局中无伤」✓（「局中戌土空为吉，戌土填实时泄巳火印星不吉」）
        assertEquals("日柱己巳属甲子旬——旬空戌亥（局中月支戌空亡）——月令戌空亡，以年支亥为令", kc.xunKongNote)
        assertEquals(
            listOf(
                "年支亥虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）",
                "月支戌空亡——月令为地方官，可以没有：月支等于没有，日元的旺衰以年支亥来确定，分析时与其他一样，看成弱即可（2）；" +
                    "月令空亡，年支与日支也不直接发生作用（7）",
                "空亡之支空则不作用于人（第九章五例1「巳火在出世时是空的，只是在出世的这个旬中空。出旬不空」、第十章二节例2 蒋介石" +
                    "「局中戌土空为吉，戌土填实时泄巳火印星不吉」）；逢流年刑、冲、合后则填实，应与正常的作用关系论（5）——" +
                    "即用神被制凶，反之则吉，忌神被制吉，反之则凶（吉凶不判）；大运支出现空亡不为空（4），" +
                    "唯与局中空亡之月支戌相同者则大运支亦空（6）；空亡之支在命局断事时必需考虑（8）——断事之法未授",
            ),
            kc.kongWangNotes,
        )
        assertEquals("不受制", kc.ld("年支亥").zhiZhi) // 「年支亥水在局中无伤」
        assertEquals(
            "月支戌土克年支亥水·力小（异性相克力小）——然月支戌空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）2），空则不作用于人，不计年支亥受克（减力）",
            kc.zhiYong.first { it.pair == "月支戌—年支亥" }.text,
        )
        // 日支巳原记「净受伤1次」（泄于月支戌）——今空亡之戌不受其生，巳无伤（「局中戌土空为吉」「己土有坐下巳火生身」✓）
        assertTrue(kc.geJuNotes[0], kc.geJuNotes[0].contains("日元弱而犹有力之生扶——日支巳（生扶、无伤）、时支午（生扶、无伤）"))
        assertTrue(kc.tongZhuNotes.any { it.startsWith("年支亥水克年干丁火") }) // 「丁火印星为权力，被坐下亥水克」
        // 二节·例3（癸丑 丁巳 庚申 庚辰，子丑空，身旺格）：「月令巳火二次受制，庚金日元反旺」——坐下申金（禄根）为巳所合绊而得辰生，
        //   既逢生又受制相抵，净受伤 0，仍为强根
        val q = g("癸丑", "丁巳", "庚申", "庚辰")
        assertEquals("日柱庚申属甲寅旬——旬空子丑", q.xunKongNote) // 年支丑不以空亡论——太岁不能空（第十章四节·一（一）1）
        assertEquals("二次受制", q.ld("月支巳").zhiZhi) // 「月令巳火二次受制」——年支丑泄之（辰丑泄火）、日支申合绊之
        assertEquals("年支丑泄月支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", q.zhiYong.first { it.pair == "年支丑—月支巳" }.text)
        assertEquals("身旺", q.wangShuai)
        assertEquals("身旺格（扶抑）", q.geJu)
        assertTrue(
            q.wangShuaiNote,
            q.wangShuaiNote.contains("然日支申金为日主坐下之根（与日主同属金），在局中不受制（力度簿计受制一次、得生1——既逢生又受制，作用相互抵消，净受伤0次：第七章·七）——日主有强根"),
        )
        // 第十章·三「日元也和其它干支一样作用」——日干生克他干者，生者被化泄
        assertEquals(listOf("日干己生月干庚——己土生庚金，日干己土被月干庚金化泄", "日干己生时干庚——己土生庚金，日干己土被时干庚金化泄"), kc.ganHuaNotes)
    }

    @Test
    fun `第十章二节二 例1绥凌高某从弱 命局断应事年运断应期`() {
        // 「局中丑土不帮扶日元己土，月干戊土弱而无根无力帮扶己土。己土日元从弱。时干甲木官星合身，甲木有坐下子水生，
        //   寅木又有年干壬水生，可断此命为官。但局中寅木官星被日支申金冲伤，子水财星被丑土绊伤易有官灾。」
        val e = YunBoCalculator.analyze(chart("壬寅", "戊申", "己丑", "甲子"), null)
        assertEquals("日柱己丑属甲申旬——旬空午未", e.xunKongNote)
        assertEquals("身弱", e.wangShuai)
        // 【与师断之格局不合】师断从弱（「月干戊土弱而无根」）；引擎以月干戊得坐下申中藏戊（余气）为根、贴日干无伤而有力，作身弱格（扶抑）——
        // 申中戊土何以不为月干戊之根，待师示（时干甲坐辰得藏乙为根——八章例一「甲木生身为用神」、月干壬坐辰——例五，则师以为有根）
        assertEquals("身弱格（扶抑）", e.geJu)
        assertTrue(
            e.geJuNotes[0],
            e.geJuNotes[0].contains("日元弱而犹有力之生扶——月干戊（贴日干、坐下有根、无伤——有力）"),
        )
        // 「时干甲木官星合身」「甲木有坐下子水生」「寅木又有年干壬水生」
        assertTrue(e.ganGuanXi[2].actions.first().startsWith("甲己相合"))
        assertTrue(e.huaNotes.contains("时支子生时干甲——子水生甲木，时支子水被时干甲木化泄"))
        assertTrue(e.ganGuanXi[0].actions.first().startsWith("壬生甲".let { "戊克壬" }.let { "戊克壬" }) || e.ganGuanXi[0].actions.any { it.startsWith("戊克壬") })
        // 「局中寅木官星被日支申金冲伤」（讲义作「日支」，实为月支申）「子水财星被丑土绊伤」
        assertTrue(e.zhiYong.any { it.pair == "年支寅—月支申" && it.text.startsWith("寅申相冲") && it.text.contains("（年支寅弱，受伤）") })
        assertTrue(e.zhiYong.any { it.pair == "日支丑—时支子" && it.text.startsWith("子丑合绊") })
    }

    @Test
    fun `根气 通根身库四柱 坐支墓通根戊戌 并入小结`() {
        fun g(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 第六章·9：「丙戌、丁未、壬辰、癸丑为天干通根身库，其力量大于通根」——六十甲子逐柱核，唯此四柱
        val shenKu = (0..59).map { Pillar.fromCycleIndex(it) }
            .filter { g("庚申", "甲申", it.fullName, "戊午").genJiNote.startsWith("丙戌、丁未、壬辰、癸丑为天干通根身库") }
        assertEquals(listOf("丙戌", "壬辰", "丁未", "癸丑"), shenKu.map { it.fullName })
        assertEquals(
            "丙戌、丁未、壬辰、癸丑为天干通根身库——日柱丁未：丁火通根身库（未戌中藏火），其力量大于通根",
            g("己亥", "丁丑", "丁未", "壬寅").genJiNote,
        )
        assertEquals(
            "丙戌、丁未、壬辰、癸丑为天干通根身库——日柱癸丑：癸水通根身库（辰丑中藏水），其力量大于通根",
            g("癸酉", "丁巳", "癸丑", "戊午").genJiNote,
        )
        // 第六章·3：戊戌——阳干之墓库不在月令而出现在坐支，是日元的根（丙戌、壬辰已从第 9 条）
        val tg = g("庚戌", "甲申", "戊戌", "戊午")
        assertEquals("阳干之墓库不在月令而出现在坐支——戊坐戌（土之墓）为通根，是日元的根，对日元有帮扶作用", tg.genJiNote)
        // 此盘日支戌为戊土坐下之根（未戌土是戊己土之根）而不受制——第七章·六（【基线】坐下之根不受制者，日主有强根）：日主旺；根气并入小结
        assertTrue(tg.duanYu, tg.duanYu.startsWith("日主：日主旺。根气：戊坐戌（土之墓）为通根，是日元的根，对日元有帮扶作用。阴阳："))
        // 墓库在月令者从「墓月弱」——通根之注不出
        val mu = g("庚戌", "戊戌", "戊戌", "戊午")
        assertEquals("阳干生于墓月皆以弱论——戊土生戌月（土之墓），月令为墓说明此干的状态为弱：日主弱", mu.wangShuaiNote)
        assertEquals("", mu.genJiNote)
        // 坐支非墓者不注
        listOf("戊辰", "丙午", "壬寅", "甲子", "庚申").forEach { assertEquals("$it 之日", "", g("庚戌", "甲申", it, "戊午").genJiNote) }
    }

    @Test
    fun `第七章 已授诸例之旺弱核对 五十七例相符 三例不合`() {
        fun ws(vararg names: String) = YunBoCalculator.analyze(chart(*names), null).wangShuai
        val wangRuoYi = listOf(
            "甲子 丁卯 壬寅 癸卯" to "身弱",      // 例一：壬生卯月·伤官——师断从弱格
            "辛未 戊戌 丙辰 戊子" to "身弱",      // 例二：丙生戌月——墓月弱——师断从弱格
            "壬午 乙巳 癸未 壬戌" to "身弱",      // 例三：癸生巳月·财——师断从弱格
            "甲寅 己巳 丙子 庚寅" to "身旺",      // 例六：丙生巳月·比劫，巳为日支子所克一次受制——师断身旺
            "癸丑 癸亥 癸丑 壬戌" to "身旺",      // 例八：癸生亥月·比劫，月令不受制——师断从强格
            "辛亥 庚寅 乙未 己卯" to "身旺",      // 例十：乙生寅月·比劫——师断从旺格
            "戊申 壬戌 戊午 甲寅" to "身弱",      // 例十一：戊生戌月——墓月弱——身弱
            "戊寅 丁巳 戊辰 乙卯" to "身旺",      // 例十四：戊生巳月·印——戊土日元旺
            "癸丑 甲寅 己丑 甲子" to "身弱",      // 例十五：己生寅月·官杀——己土日元从弱
            "庚申 庚辰 丙午 戊戌" to "身弱",      // 例十六：郑孝胥——丙火日元弱不从
            "壬午 庚戌 己酉 庚午" to "身旺",      // 例十九：冯玉祥——己生戌月·比劫——师断从旺格
            "丙辰 戊寅 庚戌 甲子" to "身旺",      // 例十八：绥凌县乔某——庚金生于辰年旺（月支寅空亡不克年支辰，代令不受制）
            "甲午 戊辰 戊申 丁巳" to "身弱",      // 第七章之例（出《四柱预测学》）——戊土生于辰月弱
            "庚子 癸未 戊寅 壬子" to "身旺",      // 第七章例一——未土一次受伤应占50%，戊土属旺（四节十一·论格局高低 7 之例 同盘重出——财生官为用力大，财官在日时）
            "辛丑 癸巳 丙子 丁酉" to "身弱",      // 第七章例二——月令巳火三次受制，身弱用比
            "癸卯 乙丑 辛巳 丁酉" to "身弱",      // 第七章例四——丑被卯乙双克，月令两次受伤，为身弱命
            "甲申 辛未 戊寅 甲寅" to "身旺",      // 第七章例七——未土一次受伤应占50%，戊土日元身旺
            "壬寅 辛亥 乙丑 辛巳" to "身旺",      // 第七章例八——月令亥水空亡以年支寅为令，寅不受制，身旺
            "丁巳 壬子 丙寅 己亥" to "身弱",      // 第七章例九——丙火生于子月弱，应为身弱
        )
        // 原待决十一例（月令不帮扶而受制）——第七章·三～七到后皆有所决：
        //   师断弱／从弱——例四、例五、例九、例十三、例二十、第七章例五（引擎计辰未刑一次，与师断「不受制」之数不合而结论同）、第七章例六
        //     ——日主无坐下强根、不得令生印星之助，仍以弱论；
        //   师断旺——例十七「丁火坐巳为根又有甲木生为身旺格」（坐下之根一次受制而得印生）〔2026-12-29 移于表外：第十一章三节·四之例2 重出曰「丁火日元生于申月弱……丁火日元从弱」，
        //     前后两断相反，从今文计不合——见下〕、
        //     第七章例三「属身旺」（日支未为己土之根，不受制）；
        //   第七章·三～七诸例：三例1（代令一次受制）、三例2、四例1、五例1（辛金生未月弱——未戌不生金）、六例2 皆弱；
        //     六例1（坐下寅木强根）旺；五例2 旺（庚金生于辰月旺）；七例1、七例2 皆弱（月令三次受制）；六例3 师断反旺——
        //     〔2027-01-02 起引擎亦旺：同盘重出于第十一章四节 六 无子例 续例 绥凌梁某后，『代令而化官生身者以旺论』据此而落（月令本位者从众以弱论——
        //       第八章例一、四例3 不改），自表外之「不合」断言移入本表（此盘在 YunBoAnLiTest cases 之内，旺衰核对之盘数不变）〕
        val wangRuoEr = listOf(
            "戊午 甲寅 庚子 丁丑" to "身弱",      // 例四——师断从弱格（月支寅为午所合绊）
            "丙午 庚寅 癸亥 乙卯" to "身弱",      // 例五——师断从弱格（日支亥水二次受制，力尽失）
            "癸酉 丁巳 癸丑 戊午" to "身弱",      // 例七——此命为身弱（月令巳二次受制）
            "庚寅 甲申 戊辰 丁巳" to "身弱",      // 例九——师断从弱格
            "庚戌 甲申 戊辰 戊午" to "身弱",      // 例十三——戊土日元生于申月弱
            "己亥 丁丑 丁未 壬寅" to "身弱",      // 例二十——丁火日元生于丑月弱
            "辛未 壬辰 乙亥 己卯" to "身弱",      // 第七章例五——日元弱（引擎计辰未刑一次，与师断「辰土在局中不受制」之数不合）
            "丁巳 癸卯 壬申 庚子" to "身弱",      // 第七章例六——壬水生于卯月弱
            "庚戌 乙酉 己未 辛未" to "身旺",      // 第七章例三——属身旺（日支未为己土之根）
            "乙卯 乙酉 庚辰 戊寅" to "身弱",      // 三例1——庚金日元弱，身弱用辰土
            "己巳 辛未 辛卯 戊子" to "身弱",      // 三例2——辛金日元生于巳年弱（师断从弱格）
            "己酉 庚午 甲子 丁卯" to "身弱",      // 四例1——甲木日元只能顺其自然从弱
            "丙申 乙未 辛丑 癸巳" to "身弱",      // 五例1——辛金日元生于未月弱（师断从弱格）
            "己巳 戊辰 庚寅 丁丑" to "身旺",      // 五例2——庚金日元生于辰月旺（师断从强格）
            "丙辰 壬辰 甲寅 乙亥" to "身旺",      // 六例1——甲木日元旺（坐下寅木强根）
            "丁丑 癸丑 甲子 甲子" to "身弱",      // 六例2——身弱用印比
            "甲寅 丁卯 己酉 庚午" to "身旺",      // 六例3——月令卯木空亡以年支寅木为令，月干丁火旺化官生身，己土反旺（代令而化官生身者以旺论——2027-01-02 落；同盘重出于第十一章四节 六 无子例 续例 绥凌梁某）
            "乙丑 戊子 癸未 乙卯" to "身弱",      // 七例1——月令子水三次受制仍然有力量，身弱用比劫
            "辛亥 癸巳 己酉 戊辰" to "身弱",      // 七例2——月令巳火三次受制无力（师断从弱格）
            "戊寅 壬戌 辛丑 戊子" to "身弱",      // 七例3——辛金日元生于戌月弱，弱而不从弱（日支丑二次受伤而制神受伤）
            "癸丑 辛酉 乙丑 丁亥" to "身弱",      // 七例4——乙木身弱无疑，身弱用印比（非从弱）
            "乙卯 癸未 乙卯 壬午" to "身旺",      // 七例5——月令未土二次受伤不旺，乙木日元反旺
            "壬寅 甲辰 乙未 丁亥" to "身旺",      // 八例——月令辰土空亡，乙木日元生于寅年旺（师断从旺）
            "戊申 庚申 庚申 甲申" to "身旺",      // 九例——天生哑子：时干甲木弱而无根必从旺（师断从旺格）
            "甲寅 己巳 丙子 庚寅" to "身旺",      // 第八章二例一——丙火日元旺无疑，属身旺用财官伤（讲义标从旺格）
            "戊申 癸亥 甲午 丁卯" to "身旺",      // 第八章二例二——甲木日元生于亥月旺，身旺用财官伤
            "戊申 丁巳 辛丑 庚寅" to "身旺",      // 第八章三例一——辛金日元生于申年旺（师断从强格）
            "己未 丙寅 庚申 癸未" to "身弱",      // 第八章三例二——庚金日元从弱（日支申金二次受伤无力帮身）
            "癸未 戊午 丙辰 庚寅" to "身弱",      // 第八章四例一——从弱格，寅木为局中最大的忌神
            "甲辰 癸酉 戊辰 壬子" to "身弱",      // 第八章四例二——辰土不帮戊土，从弱格
            "癸巳 甲子 丁酉 甲辰" to "身弱",      // 第八章例一——此命身弱，甲木生身为用神（化官生身而身弱）
            "甲子 丙寅 己丑 甲子" to "身弱",      // 第八章四例三——有月干丙火化官生身，此命身弱（刘中堂）
            "壬子 壬寅 辛卯 庚寅" to "身弱",      // 第八章四例四——时干庚金虚浮无根帮身力弱，此命只能从弱
            "癸丑 甲寅 己丑 甲子" to "身弱",      // 第八章六例一——丑为湿土不帮己土，此命从弱格
            "丙戌 庚子 壬申 壬寅" to "身旺",      // 第九章例一——壬水日元生于子月旺，身旺用财官伤
            "丁未 辛亥 庚寅 己卯" to "身弱",      // 第十章例一——庚金生于亥月弱，从弱格
            "甲辰 己巳 庚申 丙戌" to "身旺",      // 第十章例二——月令三次被制，综合分析庚金日元旺
        )
        (wangRuoYi + wangRuoEr).forEach { (name, wang) ->
            val p = name.split(" ")
            assertEquals(name, wang, ws(p[0], p[1], p[2], p[3]))
        }
        // 旺衰核对之盘数之守（2026-12-29）——存档所称「旺衰核对一百五十六盘」自此为**去重之盘数**＝YunBoAnLiTest 核对循环去重之数（139）＋循环外十七：
        //   本二表之不在彼表者十三、绥凌牟某（直接构造，锚在彼）、并下补锚之三盘。旧以「循环之行数 141＋循环外十五」计——循环之中同盘重出者两行、
        //   循环外实为十四，而三盘旧唯锚格局、未锚旺衰：数虽相合而由来不可复核，今以断言与脚本（build/yunbo_cross6.py）守之
        assertEquals("旺弱核对二表之行", 56, wangRuoYi.size + wangRuoEr.size)
        assertEquals("旺弱核对二表去重之数", 54, (wangRuoYi + wangRuoEr).map { it.first }.distinct().size)
        // 补锚三盘之旺衰（讲义之旺衰自其格局之标而出；此前唯锚格局——旺衰核对之盘与格局核对之盘自此同为一百五十六）：
        //   第二章例二 丙子 辛丑 丙申 戊子「此命从财格」；第十章三节五例 岳飞 癸未 乙卯 甲子 己巳「此命从强格」；
        //   第十章三节十例一 壬寅 乙巳 戊辰 丙戌「戊土日元偏旺」（四柱自相矛盾、直接构造，锚见 YunBoAnLiTest）
        assertEquals("身弱", ws("丙子", "辛丑", "丙申", "戊子"))
        assertEquals("身旺", ws("癸未", "乙卯", "甲子", "己巳"))
        assertEquals("身旺", ws("壬寅", "乙巳", "戊辰", "丙戌"))
        // 与师断不合一例（续）：例二十一 梅兰芳「丁火日元生于戌月偏旺……只能从强」——令戌为甲所克而得午合绊之生，
        // 净受伤0次（既逢生又受制，作用相互抵消），以弱论
        assertEquals("身弱", ws("甲午", "甲戌", "丁酉", "癸卯"))
        // 〔原「与师断不合一例：六例3（甲寅 丁卯 己酉 庚午）「月干丁火旺化官生身……己土反旺」——同式三例（第八章例一、四例3 皆断身弱），引擎从众以弱论」
        //   ——2027-01-02 同盘重出（第十一章四节 六 无子例 续例 绥凌梁某「月令卯木空亡，己土日元生于寅年看似不旺，但是月干丁火旺又化官生身。己土日元反而变旺」）后，
        //   以代令为界落地「代令而化官生身者以旺论」，此盘转合、移入上表〕
        // 与师断不合一例（续）：第十章四节一例二 绥凌医院张某（丙午 丁酉 庚寅 甲申）「月令酉金二次受伤虽然不旺，但是日支寅木二次受伤耗身无力，
        // 丁火官星生于酉月亦弱，综合分析庚金日元应是偏旺」——令帮扶而二次受伤：第七章·二「应小于50%，生身之力大减」、第七章例四断弱，
        // 引擎以身弱论；师于此以敌我之力综合评衡而断偏旺——何以异之待师示
        assertEquals("身弱", ws("丙午", "丁酉", "庚寅", "甲申"))
        // 与师断不合一例（续）：例十七 上集张某 戊午 庚申 丁巳 甲辰——第六章·5、第七章七例六、第十一章一节二之例2 三见皆曰「丁火坐巳为根又有甲木生为身旺格」（与引擎合，
        // 此前在表内）；第十一章三节·婚姻 四、结婚应期例 2）乾造 重出（第四次，2026-12-29）曰「丁火日元生于申月弱，年支午火被年干戊土化泄无力，日支巳火二次受伤已无力帮身，
        // 时干甲木生于申月弱又无根，丁火日元从弱」——**讲义前后两断相反，从今文计不合**（引擎仍依前三见之文：日支巳二次受伤而制神皆受伤、力未尽失——第七章·七例3
        // 「丑土虽然二次受伤应有生身之力」；又得时干甲生身）：孰是待师示；老引擎、金镖门于此盘皆判弱，与今文同向
        assertEquals("身旺", ws("戊午", "庚申", "丁巳", "甲辰"))
        // 第八章五例（丁酉 甲辰 丙寅 乙未）「月令辰土在此命局中三次受制已无力，丙火日元反旺必从」——月令不帮扶而净受伤三次
        // （辰酉合绊减力、日支寅克辰、月支辰生月干甲而泄伤）：月令之力小于30%，不足以制身——日元反旺（【基线】）
        val w5 = YunBoCalculator.analyze(chart("丁酉", "甲辰", "丙寅", "乙未"), null)
        assertEquals("三次受制", w5.ld("月支辰").zhiZhi)
        assertEquals("身旺", w5.wangShuai)
        assertTrue(
            w5.wangShuaiNote,
            w5.wangShuaiNote.contains("月令三次受伤，月令之力小于30%") &&
                w5.wangShuaiNote.endsWith("第十章例2「月令三次被制……综合分析庚金日元旺」）：日主旺"),
        )
        // 六例一（上集镇占某 癸丑 甲寅 己丑 甲子）：「丑为湿土不帮己土，此命从弱格。全局皆为用神，官旺而逢生，
        //   但此人无工作更淡不上什么官……」「没有忌神且组合不佳的命局格局不高」——扶组无字（二丑另列），财官伤即全局
        val z6 = YunBoCalculator.analyze(chart("癸丑", "甲寅", "己丑", "甲子"), null)
        assertEquals("日柱己丑属甲申旬——旬空午未", z6.xunKongNote)
        assertEquals("身弱", z6.wangShuai)
        assertEquals(
            listOf(
                "印枭·比劫（扶持日元）：局中无",
                "财·官·伤（抑制日元）：年干癸（偏财）、月干甲（正官）、月支寅（正官）、时干甲（正官）、时支子（偏财）",
                "另列（五行之名虽为比劫、印枭而不帮扶）：年支丑（比肩——辰丑不帮扶戊己土）、日支丑（比肩——辰丑不帮扶戊己土）",
            ),
            z6.yongShenNotes.drop(1),
        )
        // 从旺、从弱（及从强、从财）之格：师断从者十二例（例一、二、三、四、五、九、十二、十五、三例2、四例1、五例1、七例2）、
        // 弱而不从者七例（例七、十三、十六、二十、三例1、六例2、七例1、七例3）——引擎皆只作「身弱」，从与不从之别待授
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
            r.duanYu.startsWith("日主：日主弱。阴阳：阳4阴4——阴阳平衡。五行：月令卯·春（木旺），木最多（4字·旺）；太过：反生为克·木多火塞。天干：丁壬相合。"),
        )
        assertTrue(r.note, r.note.contains("师未授运断") && r.note.contains("待师传档"))
    }

    @Test
    fun `第十章四节四例2 同柱干生支则坐支得生 受伤之支得同柱干之生可作根 火坐辰丑之晦伤不计`() {
        // 绥凌薄某 丁卯 癸卯 壬午 庚子：「时支子水虽被日支午火冲伤，但得时干庚金相生可作日元壬水之根，壬水弱而不从」——
        //   时支子为日支午所冲（受制一次）、得时干庚金之生（同柱干生支）——净受伤 0，为有力之生扶：身弱格（扶抑）；
        //   此前力度簿唯计「支生干则支泄」，未计「干生支则支得生」
        val r = YunBoCalculator.analyze(chart("丁卯", "癸卯", "壬午", "庚子"), null)
        assertEquals("身弱", r.wangShuai)
        assertEquals("身弱格（扶抑）", r.geJu)
        val zi = r.zhiLiDu.first { it.label == "时支子" }
        assertEquals(1, zi.zhi)
        assertEquals(1, zi.zeng)
        assertTrue("${zi.events}", zi.events.contains("时干庚金生时支子水（同柱干生支） → 得生"))
        assertTrue("${r.geJuNotes}", r.geJuNotes[0].contains("有力之生扶——时支子（生扶、无伤）"))
        // 月干癸生月支卯（「月干癸坐月支卯——癸水生卯木，卯木当令旺，癸水被卯木旺化」）——令卯得生；日支午为月支卯所生（邻支之生如常）
        assertEquals(1, r.zhiLiDu.first { it.label == "月支卯" }.zeng)
        assertEquals(1, r.zhiLiDu.first { it.label == "日支午" }.zeng)
        // 「支生干则支泄」「干生支则支得生」互为反面——支生干不计支之得生：第七章·四例1（己酉 庚午 甲子 丁卯）之时支卯生时干丁——卯泄
        //   （时支卯之得生另有一处：日支子生卯——邻支之生，如常）
        val s1 = YunBoCalculator.analyze(chart("己酉", "庚午", "甲子", "丁卯"), null)
        assertEquals(listOf("时支卯木生时干丁火（同柱支生干） → 泄（减力）"), s1.zhiLiDu.first { it.label == "时支卯" }.events.filter { it.contains("同柱") })
        assertEquals(1, s1.zhiLiDu.first { it.label == "时支卯" }.xie)
        // 火坐辰丑曰晦伤（第六章·5 五例2「时干丁火……又被坐下丑土晦伤」）——不计辰丑得生（与邻支「辰丑泄火」之不计得生同）
        val k = YunBoCalculator.analyze(chart("己巳", "戊辰", "庚寅", "丁丑"), null)
        assertTrue(k.huaNotes.contains("时干丁坐时支丑——丁火生丑土，辰丑土之中藏水、泄火（晦火），丁火被坐下丑土晦伤"))
        assertEquals(0, k.zhiLiDu.first { it.label == "时支丑" }.zeng)
        // 对照：火坐未戌为常生，未戌得生（六亲作用论例8 己卯 甲戌 丙戌 戊子——日干丙火生日支戌）
        val f = YunBoCalculator.analyze(chart("己卯", "甲戌", "丙戌", "戊子"), null)
        assertEquals(1, f.zhiLiDu.first { it.label == "日支戌" }.zeng)
        assertTrue("${f.zhiLiDu}", f.zhiLiDu.first { it.label == "日支戌" }.events.contains("日干丙火生日支戌土（同柱干生支） → 得生"))
        // 全量：同柱干生支之已授诸盘三十五（从格、扶抑两列八十三盘中），旺衰无一翻动；格局——六亲作用论例3 绥凌荣某（癸卯 庚申 庚寅 庚辰）由「从强格·从比」转扶抑，
        //   与师断「庚金日元身旺却不从旺」相合（年干癸生年支卯——财星有得生而有力，碍从强），见「第九章二 从格之判」
    }

    @Test
    fun `第十章四节四例4 令帮扶而二次受伤 另有贴日干有力之印比干帮身者以身旺论 无者仍弱`() {
        // 河北李某 癸丑 甲子 乙未 丙子：「月令子水虽然二次受伤，但有年干癸水生甲木帮身，此命局为身旺」——月支子二次受制（子丑合绊、日支未克）；
        //   月干甲（劫）贴日干、坐下有根（子水生甲木）、无伤——二次受伤之后综合评衡，以身旺论（【基线】据本例；全量：已授诸盘无一翻动）
        val r = YunBoCalculator.analyze(chart("癸丑", "甲子", "乙未", "丙子"), null)
        assertEquals(2, r.zhiLiDu.first { it.label == "月支子" }.zhi)
        assertEquals("身旺", r.wangShuai)
        assertTrue(
            r.wangShuaiNote,
            r.wangShuaiNote.contains("月令二次受伤，应小于50%，生身之力大减") &&
                r.wangShuaiNote.contains("然月干甲木贴日干帮身（坐下有根、无伤）——综合评衡，日主仍旺（第十章四节·四例4 河北李某"),
        )
        // 第七章例四（癸卯 乙丑 辛巳 丁酉）：「丑被卯乙双克，生辛之力大减，辛又被巳丁双克，为身弱命（这就是月令两次受伤）」——无贴日干之印比，仍以弱论
        assertEquals("身弱", YunBoCalculator.analyze(chart("癸卯", "乙丑", "辛巳", "丁酉"), null).wangShuai)
        // 第十章四节一例2 绥凌医院张某（丙午 丁酉 庚寅 甲申）：令酉二次受伤，无贴日干之印比（月干丁官、时干甲财）——仍以弱论（与师断「偏旺」不合，待师示）
        assertEquals("身弱", YunBoCalculator.analyze(chart("丙午", "丁酉", "庚寅", "甲申"), null).wangShuai)
    }

    @Test
    fun `第十章四节五例3 力量的转换规律 命局中相互作用之干支其一来到大运流年上 则由相互变单向 力量加强`() {
        // 绥凌管某 壬子 乙巳 庚申 甲申（第十章三节二例 同盘重出）：「戊申大运，申金离开吉，与巳火的相互作用变成申金只能制约巳火的作用关系
        //   （命局不回头作用大运流年）」「庚辰年，庚金合绊乙木……其中申巳作用与庚乙作用都是从命局中的相互作用变成单向作用时力量会加强。
        //   我把这种方法叫力量的转换规律」——运岁之干、支有为命局之干支者（来到大运流年上），其与命局他字之相互作用（干之相合互绊、相冲；
        //   支之合绊、相冲、互刑——两方俱损）变为单向作用，力量加强；只列事实，吉凶不判
        val y = YunBoCalculator.analyze(chart("壬子", "乙巳", "庚申", "甲申"), daYunAt("戊申", 1994)).yuns.single()
        val tail = "——由相互作用变单向作用，力量加强（力量的转换规律——第十章四节·五例3）"
        assertEquals(
            listOf(
                "运支申即命局日支申：命局中日支申与月支巳巳申合绊（六合·合化水）（相互）——运支申来到大运上，命局不回头作用大运（第十章·二·三）：" +
                    "运支申单向作用于月支巳$tail",
            ),
            y.zhuanHuanNotes,
        )
        assertEquals(
            listOf(
                "2000庚辰：流年干庚即命局日干庚：命局中日干庚与月干乙乙庚相合·合化金（二七之合）（相互）——流年干庚来到流年上，命局不回头作用流年（第十章·二·三）：" +
                    "流年干庚单向作用于月干乙$tail",
                "2000庚辰：流年干庚即命局日干庚：命局中日干庚与时干甲甲庚相冲（相互）——流年干庚来到流年上，命局不回头作用流年（第十章·二·三）：" +
                    "流年干庚单向作用于时干甲$tail",
            ),
            y.liuNianZhuanHuanNotes.filter { it.startsWith("2000庚辰：") },
        )
        // 同运馀年亦有之：1994甲戌——流年干甲即时干甲（甲庚相冲）；1995乙亥——流年干乙即月干乙（乙庚相合）
        assertTrue("${y.liuNianZhuanHuanNotes}", y.liuNianZhuanHuanNotes.any { it.startsWith("1994甲戌：流年干甲即命局时干甲：命局中时干甲与日干庚甲庚相冲（相互）") })
        assertTrue("${y.liuNianZhuanHuanNotes}", y.liuNianZhuanHuanNotes.any { it.startsWith("1995乙亥：流年干乙即命局月干乙：命局中月干乙与日干庚乙庚相合·合化金（二七之合）（相互）") })
        // 支之相冲：乙卯 乙酉 庚辰 戊寅，己卯运——运支卯即命局年支卯，命局中年支卯与月支酉卯酉相冲（相互）
        assertEquals(
            listOf(
                "运支卯即命局年支卯：命局中年支卯与月支酉卯酉相冲（相互）——运支卯来到大运上，命局不回头作用大运（第十章·二·三）：" +
                    "运支卯单向作用于月支酉$tail",
            ),
            YunBoCalculator.analyze(chart("乙卯", "乙酉", "庚辰", "戊寅"), daYunAt("己卯", 1986)).yuns.single().zhuanHuanNotes,
        )
        // 不列者：运干、运支皆不为命局之干支（丙午运）；来者与他字在命局中但为相生、相克而非相互作用者——
        //   己卯 癸酉 甲寅 戊辰，戊辰运（运干戊即时干戊、运支辰即时支辰）：时干戊与日干甲但相克，时支辰与日支寅但相克
        assertTrue(YunBoCalculator.analyze(chart("壬子", "乙巳", "庚申", "甲申"), daYunAt("丙午", 1984)).yuns.single().zhuanHuanNotes.isEmpty())
        val y2 = YunBoCalculator.analyze(chart("己卯", "癸酉", "甲寅", "戊辰"), daYunAt("戊辰", 1981)).yuns.single()
        assertTrue("${y2.zhuanHuanNotes}", y2.zhuanHuanNotes.isEmpty())
    }

    @Test
    fun `第十章四节五例5 克泄耗之干生坐支而坐支当令者被旺化无力 坐支非令者不在此例`() {
        // 乾 戊申 壬戌 壬申 庚戌：「月支戌土与日支戌土空亡，年干戊土被年支申金化泄已无力，壬水日元从强」——月令戌空亡以年支申为令，
        //   年干戊生申而申当令——戊被旺化，无力；月支戌、时支戌空亡不计其字——财官皆无力，从强格·从印（例三「乙木在局中被巳火旺化不吉」同之）
        val r = YunBoCalculator.analyze(chart("戊申", "壬戌", "壬申", "庚戌"), null)
        assertEquals("日柱壬申属甲子旬——旬空戌亥（局中月支戌、时支戌空亡）——月令戌空亡，以年支申为令", r.xunKongNote)
        assertEquals("年干戊坐年支申——戊土生申金，申金当令旺，戊土被申金旺化", r.huaNotes[0])
        assertEquals("身旺", r.wangShuai)
        assertEquals("从强格·从印", r.geJu)
        assertTrue(r.geJuNotes[0], r.geJuNotes[0].endsWith("财官皆无力——年干戊、月支戌、时支戌——从强格·从印。"))
        // 坐支非令之化泄不在此例：戊申 壬子 壬申 庚子——年干戊生申而申非令（子为令），戊犹有力，身旺格（扶抑）；
        //   第十章一节例2 河北董某 甲辰 己巳 庚申 丙戌「局中只有时柱制身」——时干丙生戌、戌非令，丙犹有力（全量：已授诸盘无一翻动）
        val r2 = YunBoCalculator.analyze(chart("戊申", "壬子", "壬申", "庚子"), null)
        assertEquals("年干戊坐年支申——戊土生申金，戊土被坐下申金化泄", r2.huaNotes[0])
        assertEquals("身旺格（扶抑）", r2.geJu)
        assertEquals("身旺格（扶抑）", YunBoCalculator.analyze(chart("甲辰", "己巳", "庚申", "丙戌"), null).geJu)
    }

    @Test
    fun `第十章四节九例1 财官支与生扶之支六合合绊而令其增力者不碍从强 生而不合者仍碍`() {
        // 书中命例 辛亥 庚寅 丙戌 辛卯：「局中庚、辛金在天干无根，年支亥水生月令寅木不克身，丙火日元从旺格」——年支亥（杀）与月支寅（印）寅亥合绊、
        //   月支寅增力：其力用以生扶而不克身，不碍从强；年干辛、月干庚、时干辛虚浮无根——从强格·从印
        val r = YunBoCalculator.analyze(chart("辛亥", "庚寅", "丙戌", "辛卯"), null)
        assertEquals("日柱丙戌属甲申旬——旬空午未", r.xunKongNote)
        assertEquals("身旺", r.wangShuai)
        assertTrue("${r.zhiYong}", r.zhiYong.first { it.pair == "年支亥—月支寅" }.text.startsWith("寅亥合绊（六合·合化木）——年支亥减力、月支寅增力"))
        assertEquals("年干辛坐年支亥——辛金生亥水，辛金被坐下亥水化泄", r.huaNotes[0])
        assertEquals("从强格·从印", r.geJu)
        assertTrue(
            r.geJuNotes[0],
            r.geJuNotes[0].endsWith("财官年干辛、月干庚、时干辛无力；年支亥与月支寅合绊而令其增力——启了好作用（第十章二节六例2「亥水官星泄酉金财星启了好作用」、" +
                "第十章四节·九例1「年支亥水生月令寅木不克身」【基线】）——从强格·从印。"),
        )
        // 生而不合者仍碍：八章二例二 戊申 癸亥 甲午 丁卯「年支申金生月令亥水……申金虽为甲木官星但生亥水，泄戊土不吉为用神启了忌神作用」——身旺用财官伤
        assertEquals("身旺格（扶抑）", YunBoCalculator.analyze(chart("戊申", "癸亥", "甲午", "丁卯"), null).geJu)
    }

    @Test
    fun `第十章四节十一 社会规律 命局之干支来到大运流年上即人离开家 记其在局中所受之制所得之生与季令之地`() {
        // 四节·十一例 泰字市冷藏厂张某 己亥 甲戌 辛巳 癸巳：「辛未大运，辛金离开命局生癸力减……遇癸酉流年，癸离开巳变旺升迁」——
        //   社会规律：1 命局为自身环境，大运流年为社会环境；2 命局中的干支来到大运流年上即为人离开家来到社会上；3 在命局中受制的干支来到大运流年上时
        //   被制力减轻（并非一点不被制）、受生的干支被生力减轻（并非一点不生）；4 命局中旺的干支来到大运上可变弱、弱的可变旺——旺衰是由命局决定的
        val tail = "——人离开家来到社会上：在局中所受之制、所得之生皆减轻，然并非全无；旺者可变弱、弱者可变旺，旺衰由命局定（社会规律 2～4）"
        val y = YunBoCalculator.analyze(chart("己亥", "甲戌", "辛巳", "癸巳"), daYunAt("辛未", 1985)).yuns.single()
        assertEquals(listOf("运干辛即命局日干辛：局中为坐下日支巳所克、克月干甲、泄于时干癸、季令处相之地$tail"), y.sheHuiNotes)
        assertTrue("${y.liuNianSheHuiNotes}", y.liuNianSheHuiNotes.contains("1993癸酉：流年干癸即命局时干癸：局中克坐下时支巳、得日干辛之生、季令处死之地$tail")) // 「癸离开巳」
        assertTrue("${y.liuNianSheHuiNotes}", y.liuNianSheHuiNotes.contains("1989己巳：流年支巳即命局时支巳：局中受制1次、季令处休之地$tail"))
        // 空亡之月支、时支来到大运上者注「空亡」，季令之地以年支为令而定
        val y2 = YunBoCalculator.analyze(chart("戊申", "壬戌", "壬申", "庚戌"), daYunAt("壬戌", 1981)).yuns.single()
        assertTrue("${y2.sheHuiNotes}", y2.sheHuiNotes.contains("运支戌即命局月支戌：局中空亡（等于没有，分析旺衰时不予考虑）、季令处休之地$tail"))
        assertTrue("${y2.sheHuiNotes}", y2.sheHuiNotes.contains("运干壬即命局日干壬：局中得坐下日支申之生、得时干庚之生、季令处相之地$tail"))
        // 运干、运支皆不为命局之干支者无注
        assertTrue(YunBoCalculator.analyze(chart("丙戌", "庚子", "甲辰", "乙丑"), daYunAt("壬申", 1941)).yuns.single().sheHuiNotes.isEmpty())
    }

    @Test
    fun `第十章四节十一之六 二次受制之食伤支不曰从强用伤食 已担不起用神之力 一次受制者犹曰之`() {
        // 四节·（十一）论格局高低 6「局中伤、食为用力大或为忌旺被制重的格局高」之例 冯玉祥命造 壬午 庚戌 己酉 庚午（第六章·8 同盘重出）：
        //   「局中伤食被制已经担不起命局用神之力，己土日元必从旺。从旺用印比，伤被制……有的书中认为冯玉祥的命局为身旺用伤是不对的」；
        //   第八章·八例「只有伤食旺于月令并且泄身有力时才可能从强用伤食」——日支酉二次受制（月支戌克、时支午克）、得同柱日干己之生一次，
        //   引擎以「既逢生又受制相抵」计净受伤一次——格局之名不改（从强格·从比），唯注不曰「从强用伤食」（原注相抵，2026-12-26 改）
        val f = YunBoCalculator.analyze(chart("壬午", "庚戌", "己酉", "庚午"), null)
        assertEquals("从强格·从比", f.geJu)
        assertEquals("二次受制", f.ld("日支酉").zhiZhi)
        assertEquals(2, f.ld("日支酉").zhi)
        assertEquals(1, f.ld("日支酉").zeng) // 日干己土生日支酉金（同柱干生支）
        assertTrue(
            f.geJuNotes[0],
            f.geJuNotes[0].endsWith("财官皆无力——年干壬；食伤日支酉（二次受制）——已担不起用神之力，不以伤食为用（第六章·8 冯玉祥「局中伤食被制已经担不起命局用神之力，己土日元必从旺。从旺用印比」）——从强格·从比。"),
        )
        assertTrue(f.geJuNotes[0], !f.geJuNotes[0].contains("从强用伤食"))
        // 一次受制者犹曰「从强用伤食」——二节二例2 海伦某女 甲寅 丙寅 甲午 乙丑：日支午为时支丑所泄（受制一次），师曰「从强用伤食」
        val h = YunBoCalculator.analyze(chart("甲寅", "丙寅", "甲午", "乙丑"), null)
        assertEquals("受制一次", h.ld("日支午").zhiZhi)
        assertTrue(h.geJuNotes[0], h.geJuNotes[0].contains("食伤月干丙、日支午泄身为用——从强用伤食"))
        // 全量按盘配对：注文之变者唯二盘——冯玉祥、八章五例 丁酉 甲辰 丙寅 乙未（师曰「酉金、辰土、未土为忌神」——改后与师合；格局之名无一翻动）
        val w = YunBoCalculator.analyze(chart("丁酉", "甲辰", "丙寅", "乙未"), null)
        assertEquals("三次受制", w.ld("月支辰").zhiZhi)
        assertEquals("二次受制", w.ld("时支未").zhiZhi)
        assertTrue(w.geJuNotes[0], w.geJuNotes[0].contains("食伤月支辰（三次受制）、时支未（二次受制）——已担不起用神之力，不以伤食为用"))
    }

    @Test
    fun `第十章四节十一之八 从官杀而官杀之五行当令满亢乘之数局中无印者注用神旺极物极必反 官杀未满其数者不缀`() {
        // 四节·（十一）论格局高低 8「用神旺有一定限度，过旺者为物极必反，格局反而不高」之又例 坤 丁巳 乙巳 庚午 丙戌（1977-05-13 戌时）：
        //   「此命从官格……局中官过旺反而无官（物极必反），局中无印泄官反而不吉，所以无文凭。局中官旺财弱，财弱不生官财上反吉为富。」——
        //   官杀之火五字当令（年干丁、年支巳、月支巳、日支午、时干丙——亢乘·火旺无水），时支戌（偏印）空亡——局中无印来泄；
        //   从强格一侧（天生哑子 金六字当令、局中无食伤）见「第七章九」；格局之名不改，只列事实
        val k = YunBoCalculator.analyze(chart("丁巳", "乙巳", "庚午", "丙戌"), null)
        assertEquals("从弱格·从官杀", k.geJu)
        assertEquals(5, k.wuXing.items.first { it.element == Element.FIRE }.count)
        assertTrue(k.geJuNotes[0], k.geJuNotes[0].endsWith("局中无印比之字；克泄耗：从官杀（官杀）5字、从财（财）1字、从食伤（食伤）0字——从其旺者：从弱格·从官杀。"))
        assertTrue(
            k.geJuNotes[1],
            k.geJuNotes[1].endsWith(
                "食伤制官杀而支中再现，必为凶。惟官杀之火当令而5字、局中无印来泄——用神（官杀）旺极，物极必反（第十章四节·（十一）8「用神旺有一定限度，" +
                    "过旺者为物极必反，格局反而不高」；同节之例 坤 丁巳 乙巳 庚午 丙戌「局中官过旺反而无官（物极必反），局中无印泄官反而不吉」）——格局高低不判。",
            ),
        )
        // 官杀未满亢乘之数者不缀——乾隆皇帝 辛卯 丁酉 庚午 丙子（从弱格·从官杀，官杀三字：「官星为用力大官高无上」）
        val q = YunBoCalculator.analyze(chart("辛卯", "丁酉", "庚午", "丙子"), null)
        assertEquals("从弱格·从官杀", q.geJu)
        assertTrue(q.geJuNotes[1], q.geJuNotes[1].endsWith("食伤制官杀而支中再现，必为凶。") && !q.geJuNotes[1].contains("物极必反"))
    }

    @Test
    fun `第十章四节十三 生克冲合刑泄之力无定序 合绊只是暂时被制仍应有作用力 注列师语不排其序`() {
        // 四节·（十三）论生、克、冲、合、刑、泄：「有人说合的力量最大，云博认为此说法不够正确。……合绊只是暂时被制不能发挥原有的作用，但应有作用力……
        //   生、克、冲、合、刑、泄在相同的命局中力量是不一样的，它们与命局的作用无法去衡量谁的力量大，谁的力量小，力量大小是由命局本身决定的」——
        //   新落 YunBoResult.zuoYongLiNote（界面「作用之力：…」）：只列师语、不排其序、吉凶不判；其例 毛某 癸巳 甲子 丁酉 甲辰（甲木为用神而甚旺——
        //   己运己年合绊甲木而应大吉、丙运丙年泄之则去世）之命局与运岁之锚见 YunBoAnLiTest
        val r = YunBoCalculator.analyze(chart("甲子", "丁卯", "壬寅", "癸卯"), null)
        assertEquals(
            "第十章四节·（十三）论生、克、冲、合、刑、泄：「有人说合的力量最大，云博认为此说法不够正确」「合绊只是暂时被制不能发挥原有的作用，" +
                "但应有作用力」「生、克、冲、合、刑、泄在相同的命局中力量是不一样的，它们与命局的作用无法去衡量谁的力量大，谁的力量小，力量大小是由命局本身决定的」——" +
                "上列诸条之力大、力小唯别同性、异性（第二章），孰重孰轻视命局本身而定；一对支兼具数种关系时唯取其一列之（合先于冲、冲先于刑、刑先生克），" +
                "是列条之序、非力量之序；只列师语，不排其序，吉凶不判",
            r.zuoYongLiNote,
        )
        assertEquals(YunBoCalculator.ZUO_YONG_LI_NOTE, r.zuoYongLiNote)
        // 其例 毛某 癸巳 甲子 丁酉 甲辰（第八章例一、四节一例三 同盘）：「局中甲木为用神」「甲木在此局中甚旺」——用神之列有月干甲、时干甲；
        //   月干甲得坐下月支子之生、得年干癸之生，季令处相之地（水旺木相），衰旺之度「令为之印比·最旺」
        val m = YunBoCalculator.analyze(chart("癸巳", "甲子", "丁酉", "甲辰"), null)
        assertTrue(m.yongShenNotes.toString(), m.yongShenNotes.contains("印枭·比劫（扶持日元）：年支巳（劫财）、月干甲（正印）、时干甲（正印）"))
        assertTrue(m.wangDuNotes.toString(), m.wangDuNotes.any { it.contains("月干甲木·令为之印比·最旺") })
        assertEquals(WangXiang.XIANG, m.wuXing.items.first { it.element == Element.WOOD }.state)
        assertTrue(m.huaNotes.toString(), m.huaNotes.contains("月支子生月干甲——子水生甲木，月支子水被月干甲木化泄"))
        assertTrue(m.ganHuaNotes.toString(), m.ganHuaNotes.contains("年干癸生月干甲——癸水生甲木，年干癸水被月干甲木化泄"))
        // 合绊仍有作用力——命局相合之条唯记互绊、两方均受伤而旺者受伤力轻（第十章·二），不以为全失其力：时支辰（空亡）与日支酉辰酉合绊
        assertTrue(m.zhiYong.toString(), m.zhiYong.any { it.pair == "日支酉—时支辰" && it.text.startsWith("辰酉合绊（六合·合化金）——日支酉增力、时支辰减力〔第十章·二：相合为双方均受伤，时支辰旺受伤力轻、日支酉弱受伤力重〕") })
    }

    @Test
    fun `第十章四节十四 生扶之支为相合中减力之季令弱者其伤以重计 唯施于从格之判 力度簿与旺衰不改`() {
        // 第十章·二「干支之间的相合，相冲，相刑为双方均受伤，旺者受伤力轻，弱者受伤力重」——生扶之支为相合（六合、半合）中减力之季令弱者，
        //   其伤以重计（净受伤多计一次），唯施于从格之判「生扶有力与否」：四节·（十四）张震寰将军「年支卯木合绊戌土……本命局从弱格」；
        //   同式之例四 戊午 甲寅 庚子 丁丑「此命为从弱格」（时支丑合绊于日支子）随之由不合转合。【基线·待师示】
        //   宽读（并入力度簿）试之不可取：一百二十一盘受制之数四十六盘有变，二节例三 癸丑 丁巳 庚申 庚辰（师断身旺格）日支申合绊于月支巳者由旺转弱——翻相合之例；
        //   窄读全量：旺衰、受制之数、格局之名皆不变（唯例四转合）
        fun g(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        val z = g("乙卯", "丙戌", "乙酉", "壬午")
        assertEquals("身弱", z.wangShuai)
        assertEquals("从弱格·从官杀、从财、从食伤（从儿）", z.geJu)
        assertTrue(z.geJuNotes[0], z.geJuNotes[0].contains("相合中减力之季令弱者受伤力重、其伤以重计（第十章·二），"))
        // 张震寰之年支卯：自 2026-12-28「年支不直接生身」之基线落地，以位论无力；「季令弱者受伤力重」一条于此盘不复所见——例四（时支丑）仍赖之
        assertTrue(z.geJuNotes[0], z.geJuNotes[0].contains("年支卯（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））"))
        assertEquals(1, z.zhiLiDu.first { it.label == "年支卯" }.zhi) // 力度簿仍计一次——只施于从格之判
        assertEquals(0, z.zhiLiDu.first { it.label == "年支卯" }.zeng)
        assertTrue(z.geJuNotes[1], z.geJuNotes[1].contains("以从格为准"))
        val l = g("戊午", "甲寅", "庚子", "丁丑")
        assertEquals("身弱", l.wangShuai)
        assertEquals("从弱格·从官杀、从财", l.geJu)
        assertTrue(l.geJuNotes[0], l.geJuNotes[0].contains("时支丑（生扶、合绊之季令弱者受伤力重（第十章·二）——净受伤1次而无力）"))
        assertEquals(1, l.zhiLiDu.first { it.label == "时支丑" }.zhi)
        // 得生相抵者不碍——二节例三 癸丑 丁巳 庚申 庚辰：日支申（比肩）合绊于月支巳（季令弱者）而得时支辰之生一次，净受伤0——犹为有力之生扶（身旺格，同前）
        val e = g("癸丑", "丁巳", "庚申", "庚辰")
        assertEquals("身旺", e.wangShuai)
        assertEquals("身旺格（扶抑）", e.geJu)
        // 相合之旺者不在其列——汪精卫 癸未 丙辰 戊申 丁巳：时支巳（印）巳申合绊，巳为季令之旺者（受伤力轻）——同前，仍作身弱格（扶抑）
        assertEquals("身弱格（扶抑）", g("癸未", "丙辰", "戊申", "丁巳").geJu)
    }

    @Test
    fun `第十章四节十五又例 辰丑之于壬癸水唯日支论通根身库 他位之辰丑为官杀不入生扶`() {
        // 第六章·9「丙戌、丁未、壬辰、癸丑为天干通根身库，其力量大于通根」——通根身库者，天干坐于其库之上；日主之库唯日支当之。
        // 四节·（十五）又例 乙巳 癸未 癸未 丙辰「此命局从弱格，时干丙火正财为用神」：时支辰为官杀、不入生扶，月干癸虚浮无根——从弱格·从官杀；
        // 原宽读（辰丑之于壬癸水不拘位序皆入生扶）于此以时支辰「净受伤1次（犹可用）」为有力之生扶，作身弱格（扶抑），与师不合。
        // 【基线·收窄·待师示】全量：核对循环一百二十五盘唯此一盘之格注变；全套既有断言无一翻动。
        // 2026-12-30 第十一章三节·八 克妻二婚例 绥凌张某 乙巳 癸未 癸未 丙辰 同盘重出（第二次）：「月令〔当作月干〕癸水无根又受制，辰土虽为湿土却不为癸水之根，癸水日元从弱」——
        //   他位之辰于壬癸日主不为根，师有明文；「唯日支论通根身库」仍为基线（第六章·9 所举皆干支一体）。
        fun g(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        val k = g("乙巳", "癸未", "癸未", "丙辰")
        assertEquals("身弱", k.wangShuai)
        assertEquals("从弱格·从官杀", k.geJu)
        assertTrue(
            k.geJuNotes[0],
            k.geJuNotes[0].endsWith("日元弱而无有力之生扶——月干癸（虚浮无根（坐下未不比不生））；克泄耗：从官杀（官杀）3字、从财（财）2字、从食伤（食伤）1字——从其旺者：从弱格·从官杀。"),
        )
        assertTrue(k.yongShenNotes.contains("财·官·伤（抑制日元）：年干乙（食神）、年支巳（正财）、月支未（七杀）、日支未（七杀）、时干丙（正财）、时支辰（正官）"))
        // 日支之库仍在——同盘以丑代日支未（合成盘，只验生扶之列）：日支丑（通根身库）为生扶、净受伤一次犹可用——身弱格（扶抑）；
        //   去日支之库而余时支辰（合成盘）——无根亦无印比帮扶之有力者……日支亥（比劫）犹为生扶，身弱格（扶抑）同前
        assertEquals("身弱格（扶抑）", g("乙巳", "癸未", "癸丑", "丙辰").geJu)
        assertTrue(g("乙巳", "癸未", "癸丑", "丙辰").geJuNotes[0].contains("日支丑（生扶、净受伤1次（犹可用））"))
        assertEquals("身弱格（扶抑）", g("乙巳", "癸未", "癸亥", "丙辰").geJu)
        // 已授之盘——第十章三节四例 龚某 壬辰 癸丑 戊午 庚申（日支辰、月支丑）：同前，身弱格（扶抑）
        assertEquals("身弱格（扶抑）", g("壬辰", "癸丑", "戊午", "庚申").geJu)
    }

    @Test
    fun `第十一章一节 父母星取法 偏财为父正印为母 无偏财正财亦为父无正印偏印亦为母 正财为继父偏印为继母或干妈 列其字与为用为忌得失 吉凶不判`() {
        // 第十一章·第一节 父母（明文）：「测算父母在八字中是以偏财为父，正印为母。无偏财正财亦为父，无正印偏印亦为母，正财为继父，
        //   偏印也为继母或干妈」；「财、印在命局中为用逢生或旺相吉，衰弱或逢制凶；为忌神衰弱或受制主吉，逢生或旺时主凶。
        //   具体当应何吉或当应何凶，须视命局组合而定」——只列父母星之字与其为用为忌（依格局）、在局中之得失、季令之地；吉凶不判
        // 例1 学生冯某 丁巳 癸丑 壬午 壬寅（引擎从弱格·从财——财为用神）：偏财年支巳；正财年干丁、日支午（局有偏财——继父）；局中无印
        val f = r0("丁巳", "癸丑", "壬午", "壬寅")
        assertEquals(6, f.liuQinNotes.size) // 首行总说、父、母、兄弟姐妹、配偶、子女（末行——2026-12-29 二节、三节到后增；2026-12-30 四节到后再增）
        assertEquals(
            "六亲取法·父母（第十一章·第一节 父母——明文）：「测算父母在八字中是以偏财为父，正印为母。无偏财正财亦为父，无正印偏印亦为母，正财为继父，偏印也为继母或干妈。」" +
                "「财、印在命局中为用逢生或旺相吉，衰弱或逢制凶；为忌神衰弱或受制主吉，逢生或旺时主凶。具体当应何吉或当应何凶，须视命局组合而定。」" +
                "——以天干＋地支本气计（藏干不计）；逐字列其为用神、忌神（依格局）、在天干主外（外部环境）抑在地支主内（内部环境）——" +
                "干支学说「天干主外，地支主内」，一节一例2「己土偏财代表外部环境……丑未土代表内部环境」——在局中之得失与季令之地；父母之富贵贫贱吉凶寿夭不判：",
            f.liuQinNotes[0],
        )
        assertEquals(
            "父——偏财为父：年支巳（用神；地支主内——内部环境；受制1次；季令处休之地）；继父——正财：年干丁（用神；天干主外——外部环境；为月干癸所克；季令处休之地）、日支午（用神；地支主内——内部环境；受制2次、得生1次；季令处休之地）",
            f.liuQinNotes[1],
        )
        assertEquals("母——正印、偏印：局中无（母星不现）", f.liuQinNotes[2])
        // 局有偏财、正印而无偏印——合成盘 戊子 辛丑 壬午 丙午（身弱格：印比为用、财为忌——月干辛贴日干、坐丑有根、无伤）：偏财为父、正财为继父；正印为母，偏印不现
        //   （原合成盘 丙子 辛卯 壬午 丁未——其生扶唯年支子劫财，自 2026-12-28「年支不直接生身」之基线落地而无力，转从弱格·从财，见「第十一章一节二例3」之规则测试）
        val h = r0("戊子", "辛丑", "壬午", "丙午")
        assertEquals("身弱格（扶抑）", h.geJu)
        assertEquals(
            "父——偏财为父：时干丙（忌神；天干主外——外部环境；为日干壬所克；季令处休之地）；继父——正财：日支午（忌神；地支主内——内部环境；受制2次；季令处休之地）、时支午（忌神；地支主内——内部环境；不受制、不得生；季令处休之地）",
            h.liuQinNotes[1],
        )
        assertEquals(
            "母——正印为母：月干辛（用神；天干主外——外部环境；得坐下月支丑之生、得年干戊之生、泄于日干壬；季令处相之地）；继母或干妈——偏印：局中无",
            h.liuQinNotes[2],
        )
        // 无偏财——正财亦为父；无正印——偏印亦为母（合成盘 己丑 丁卯 甲申 壬申，身旺格：财为用、印为忌）
        val n = r0("己丑", "丁卯", "甲申", "壬申")
        assertEquals("身旺格（扶抑）", n.geJu)
        assertEquals(
            "父——偏财：局中无；无偏财，正财亦为父：年干己（用神；天干主外——外部环境；得月干丁之生；季令处死之地）、年支丑（用神；地支主内——内部环境；受制1次；季令处死之地）",
            n.liuQinNotes[1],
        )
        assertEquals("母——正印：局中无；无正印，偏印亦为母：时干壬（忌神；天干主外——外部环境；得坐下时支申之生、泄于日干甲；季令处休之地）", n.liuQinNotes[2])
        // 偏财、正财、正印、偏印皆不现——父母星不现（合成盘 甲寅 丙寅 甲寅 丁卯）
        val w = r0("甲寅", "丙寅", "甲寅", "丁卯")
        assertEquals(listOf("父——偏财、正财：局中无（父星不现）", "母——正印、偏印：局中无（母星不现）"), w.liuQinNotes.drop(1).take(2))
    }

    @Test
    fun `第十一章二节 兄弟姐妹取法 比肩为同性劫财为异性 同事朋友同学亦从此论 列比肩劫财之字与为用为忌得失 手足之数与吉凶不判`() {
        // 第十一章·第二节 兄弟姐妹（明文，2026-12-29 到）：「测算兄弟姐妹，在命局中看比肩劫财。比肩为同性，劫财为异性。看同事，朋友，同学也是从命局中的
        //   比肩劫财来论。」「什么样的人兄弟情深，得朋友之力，确实具有手足之情，什么样的人兄弟反目，常犯小人，八字命局中自有定数。
        //   简单归纳为一句话看命局中比肩劫财所启的作用大小及好坏作用而断」——比肩、劫财之字同父母星之例列其为用为忌（依格局）、内外、得失、季令；
        //   手足之数与吉凶不判。同性、异性对日主言之。所应兄弟抑姐妹，讲义二例不一——二节一例1 绥凌邓某 癸卯 乙丑 甲申 甲子（身弱格：印比为用）
        //   「时干甲木比肩为兄弟，坐下逢生」「月干乙木劫财逢年干癸水生，姐妹、朋友均有能力」；二之例（乾）丙午 丙申 辛亥 辛卯「月令申金为兄弟」（申为劫财）
        //   「哥哥入狱」——初稿据一例1 别男女（男命比肩为兄弟、劫财为姐妹，女命反之），二之例到后知其不然（fix，2026-12-29），今只并列二例、不别男女，待师示
        val d = r0("癸卯", "乙丑", "甲申", "甲子")
        assertEquals("身弱格（扶抑）", d.geJu)
        assertEquals(6, d.liuQinNotes.size)
        assertEquals(
            "兄弟姐妹取法（第十一章·第二节 兄弟姐妹——明文）：「测算兄弟姐妹，在命局中看比肩劫财。比肩为同性，劫财为异性。看同事，朋友，同学也是从命局中的比肩劫财来论。」" +
                "——比肩与日主同性、劫财与日主异性；所应兄弟抑姐妹，讲义二例不一：" +
                "二节一例1「时干甲木比肩为兄弟」「月干乙木劫财逢年干癸水生，姐妹、朋友均有能力」，二之例（乾）「月令申金为兄弟」（申为劫财）「哥哥入狱」——待师示；" +
                "比肩：时干甲（用神；天干主外——外部环境；得坐下时支子之生；季令处囚之地）；" +
                "劫财：年支卯（用神；地支主内——内部环境；得生1次；季令处囚之地）、月干乙（用神；天干主外——外部环境；克坐下月支丑、得年干癸之生；季令处囚之地）；" +
                "同事、朋友、同学亦从比肩劫财论；" +
                "「简单归纳为一句话看命局中比肩劫财所启的作用大小及好坏作用而断」——手足情深、得朋友之力，抑兄弟反目、常犯小人，不判",
            d.liuQinNotes[3],
        )
        // 局中无比肩、劫财（一节六例2 医院王某 辛亥 庚寅 丁卯 辛亥）——「局中无」
        assertTrue(
            r0("辛亥", "庚寅", "丁卯", "辛亥").liuQinNotes[3],
            r0("辛亥", "庚寅", "丁卯", "辛亥").liuQinNotes[3].contains("比肩：局中无；劫财：局中无；同事、朋友、同学亦从比肩劫财论；"),
        )
        // 从弱格者比劫为忌神（一节六例4 坤 乙酉 甲申 甲午 己巳——从弱格·从官杀）
        assertTrue(
            r0("乙酉", "甲申", "甲午", "己巳").liuQinNotes[3],
            r0("乙酉", "甲申", "甲午", "己巳").liuQinNotes[3].contains(
                "比肩：月干甲（忌神；天干主外——外部环境；为坐下月支申所克；季令处死之地）；" +
                    "劫财：年干乙（忌神；天干主外——外部环境；为坐下年支酉所克；季令处死之地）",
            ),
        )
    }

    @Test
    fun `第十一章三节 配偶取法 男命正财为妻无正财以偏财为妻偏财亦为妾情人 女命正官为夫无正官以偏官为夫偏官亦为偏夫情人 列配偶星之字与为用为忌得失 配偶能力与夫妻感情不判`() {
        // 第十一章·第三节 婚姻（明文，2026-12-29 到）：「测算婚姻男命以正财为妻，无正财以偏财为妻，偏财亦为妾、情人；女命以正官为夫，无正官以偏官为夫，
        //   偏官亦为偏夫、情人。」「财官在局中在启作用大小及所启的作用好坏决定婚姻配偶能力。夫妻感情是财或官与日元的作用关系来定。」——
        //   配偶星之字同父母星之例列其为用为忌（依格局）、内外、得失、季令；乾坤依调用方所传入者（界面恒传之）——未传入者两读并列；配偶之能力、夫妻之感情不判
        val head =
            "配偶取法（第十一章·第三节 婚姻——明文）：「测算婚姻男命以正财为妻，无正财以偏财为妻，偏财亦为妾、情人；女命以正官为夫，无正官以偏官为夫，偏官亦为偏夫、情人。」" +
                "「财官在局中在启作用大小及所启的作用好坏决定婚姻配偶能力。夫妻感情是财或官与日元的作用关系来定。」" +
                "——以天干＋地支本气计（藏干不计），同父母星之例列其为用神、忌神（依格局）、在天干主外抑在地支主内、在局中之得失与季令之地；"
        val tail = "；配偶之能力、夫妻之感情——视财官所启作用之大小好坏、财官与日元之作用关系而定，不判"
        fun rg(vararg names: String, g: Gender?) = YunBoCalculator.analyze(chart(*names), null, g)
        // 女命——局有正官、并有七杀（四节九例2 书中例坤 丙戌 丁酉 庚戌 壬午——从弱格：财官伤为用）：正官为夫，七杀为偏夫、情人
        assertEquals(
            head + "女命：夫——正官为夫：月干丁（用神；天干主外——外部环境；克坐下月支酉、克日干庚；季令处囚之地）、" +
                "时支午（用神；地支主内——内部环境；受制2次；季令处囚之地）；偏夫、情人——偏官（七杀）：年干丙（用神；天干主外——外部环境；泄于坐下年支戌；季令处囚之地）" + tail,
            rg("丙戌", "丁酉", "庚戌", "壬午", g = Gender.FEMALE).liuQinNotes[4],
        )
        // 女命——无正官，偏官亦为夫（三节婚姻 绥凌高某 癸卯 庚申 庚子 辛巳——时支巳空亡）
        assertEquals(
            head + "女命：夫——正官：局中无；无正官，偏官（七杀）亦为夫：时支巳（用神；地支主内——内部环境；空亡（等于没有，分析旺衰时不予考虑）、受制1次；季令处囚之地）" + tail,
            rg("癸卯", "庚申", "庚子", "辛巳", g = Gender.FEMALE).liuQinNotes[4],
        )
        // 女命——正官、偏官皆不现（二节八例一 名模林某 坤 甲寅 乙亥 甲戌 丁卯）
        assertEquals(head + "女命：夫星（正官、偏官）：局中不现" + tail, rg("甲寅", "乙亥", "甲戌", "丁卯", g = Gender.FEMALE).liuQinNotes[4])
        // 男命——局有正财，偏财为妾、情人（一节六例6 五马村李某 丁亥 癸卯 癸巳 庚申——身弱格：印比为用、财为忌）
        assertEquals(
            head + "男命：妻——正财为妻：日支巳（忌神；地支主内——内部环境；受制2次、得生1次；季令处相之地）；" +
                "妾、情人——偏财：年干丁（忌神；天干主外——外部环境；为坐下年支亥所克、为月干癸所克；季令处相之地）" + tail,
            rg("丁亥", "癸卯", "癸巳", "庚申", g = Gender.MALE).liuQinNotes[4],
        )
        // 男命——无正财，偏财亦为妻（一节一例4 绥凌某局长之子 戊辰 壬戌 甲辰 甲子）
        assertEquals(
            head + "男命：妻——正财：局中无；无正财，偏财亦为妻：年干戊（忌神；天干主外——外部环境；克月干壬；季令处旺之地）、" +
                "年支辰（忌神；地支主内——内部环境；受制1次；季令处旺之地）、月支戌（忌神；地支主内——内部环境；受制2次；季令处旺之地）、" +
                "日支辰（忌神；地支主内——内部环境；受制3次；季令处旺之地）" + tail,
            rg("戊辰", "壬戌", "甲辰", "甲子", g = Gender.MALE).liuQinNotes[4],
        )
        // 男命——正财、偏财皆不现（合成盘 甲寅 丙寅 甲寅 丁卯）
        assertEquals(head + "男命：妻星（正财、偏财）：局中不现" + tail, rg("甲寅", "丙寅", "甲寅", "丁卯", g = Gender.MALE).liuQinNotes[4])
        // 未传乾坤——两读并列
        assertEquals(
            head + "乾坤未定——男命：妻——正财为妻：年支卯（用神；地支主内——内部环境；受制1次、得生1次；季令处死之地）；妾、情人——偏财：局中无；" +
                "女命：夫——正官：局中无；无正官，偏官（七杀）亦为夫：时支巳（用神；地支主内——内部环境；空亡（等于没有，分析旺衰时不予考虑）、受制1次；季令处囚之地）" + tail,
            rg("癸卯", "庚申", "庚子", "辛巳", g = null).liuQinNotes[4],
        )
        // 行序：首行总说、父、母、兄弟姐妹、配偶——父母、兄弟姐妹三行之文不因乾坤而改
        assertEquals(rg("癸卯", "庚申", "庚子", "辛巳", g = Gender.FEMALE).liuQinNotes.take(4), rg("癸卯", "庚申", "庚子", "辛巳", g = null).liuQinNotes.take(4))
    }

    @Test
    fun `第十一章一节一例2 父母星之字在天干者主外在地支者主内 局中偏财皆为父 列其受制之事实 吉凶不判`() {
        // 干支学说「天干主外，地支主内」「天干主外部环境，地支主内容环境」；第十一章一节一例2 乾 乙亥 癸未 乙丑 己卯「局中未土、丑土、己土偏财皆为父。
        //   未丑相冲，未丑偏财皆受制，卯木又克丑土，己土，偏财忌神受制父亲为官有能力。其中己土偏财代表外部环境可断成父为官经常外出，
        //   丑未土代表内部环境，父亲在当地为官」——父母星之字在天干者标「天干主外——外部环境」、在地支者标「地支主内——内部环境」；所应之事不判
        val e = r0("乙亥", "癸未", "乙丑", "己卯")
        assertEquals("身弱格（扶抑）", e.geJu) // 「（身弱用印比）」
        assertTrue(
            e.liuQinNotes[0],
            e.liuQinNotes[0].contains("在天干主外（外部环境）抑在地支主内（内部环境）——干支学说「天干主外，地支主内」，一节一例2「己土偏财代表外部环境……丑未土代表内部环境」"),
        )
        assertEquals(
            "父——偏财为父：月支未（忌神；地支主内——内部环境；受制1次；季令处旺之地）、日支丑（忌神；地支主内——内部环境；受制3次；季令处旺之地）、" +
                "时干己（忌神；天干主外——外部环境；为坐下时支卯所克、为日干乙所克；季令处旺之地）；继父——正财：局中无",
            e.liuQinNotes[1],
        )
        assertEquals(
            "母——正印为母：年支亥（用神；地支主内——内部环境；受制1次；季令处死之地）；继母或干妈——偏印：月干癸（用神；天干主外——外部环境；为坐下月支未所克、泄于年干乙、泄于日干乙；季令处死之地）——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；生身与否（以格局之判为据）：年支亥不生身（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、月干癸不生身（虚浮无根（坐下未不比不生））；所应何事——继母、干妈、养母——视命局组合而定，不判",
            e.liuQinNotes[2],
        )
    }

    @Test
    fun `第十一章一节一例2 阴干生于墓月而月令受制者以弱论 乙木生于未月弱 例二十一丁火戌月之途不改`() {
        // 第十一章一节一例2 乾 乙亥 癸未 乙丑 己卯（未为丑所冲、受制一次）：「乙木日元生于未月弱，时支卯木无伤可帮扶乙木。月干癸水可生日元，
        //   乙木日元弱却不从弱，属身弱用印比」——此前阴干生于墓月而月令受制一至二次者引擎作「待决」（论土抑论同类待师示），自此以弱论。
        //   【据一例之类推，待师示】第七章例二十一 甲午 甲戌 丁酉 癸卯「丁火日元生于戌月偏旺」——月令净受伤 0，走「令不受制以弱论」之途，不改（与师不合如故）
        val e = r0("乙亥", "癸未", "乙丑", "己卯")
        assertEquals("身弱", e.wangShuai)
        assertEquals(
            "第七章·一：月令为命局干支旺衰之主宰——乙木生未月，令为日主之财，本以弱论；月支未在局中受制一次（丑未相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（二者之力均） → 减力）——" +
                "日主既无坐下强根、亦无令生印星之助——仍以弱论；乙为阴干而生于墓月（未为木之墓）——四土即论土又论日主之同类：师曰「乙木日元生于未月弱」（第十一章一节一例2），以弱论；" +
                "第七章例二十一「丁火日元生于戌月偏旺……月令戌土即论土也论火」为异，何以别之待师示：日主弱",
            e.wangShuaiNote,
        )
        assertEquals("身弱格（扶抑）", e.geJu)
        assertTrue(
            e.geJuNotes[0],
            e.geJuNotes[0].endsWith("本局：日元弱而犹有力之生扶——时支卯（生扶、无伤）；无力之生扶：年干乙（不贴日干，不直接生身）、年支亥（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、月干癸（虚浮无根（坐下未不比不生））；弱而扶得起——身弱格（扶抑格），用神取印枭、比劫（病药见下）。"),
        )
        assertTrue(e.bingYaoNote.startsWith("第九章·扶抑格（病药取用）：日元弱——")) // 不复「待决」——病药亦出
        assertEquals("本局身弱格：用神为印枭、比劫（扶持日元），忌神为财、官、伤；若为从弱格则反是（用财、官、伤，忌印枭、比劫）——从格之判待授。", e.yongShenNotes[0].substringAfter("忌神与之相对。"))
        // 合成盘同式（阴干生于墓月而月令受制）：癸酉 丙辰 癸酉 甲寅（癸水生辰月——辰为水之墓，两酉合绊之）——身弱
        val s = r0("癸酉", "丙辰", "癸酉", "甲寅")
        assertEquals("身弱", s.wangShuai)
        assertTrue(s.wangShuaiNote, s.wangShuaiNote.contains("癸为阴干而生于墓月（辰为水之墓）") && s.wangShuaiNote.contains("以弱论"))
        // 第七章例二十一 梅兰芳 甲午 甲戌 丁酉 癸卯：月令净受伤 0——「令不受制以弱论」之途不改（师「偏旺」——不合如故）
        val m = r0("甲午", "甲戌", "丁酉", "癸卯")
        assertEquals("身弱", m.wangShuai)
        // feat b0d85ce——月干甲虚浮无根（坐戌）、生年干丙而化泄：其克戌不计（判语追缀其注）；令净受伤 0 之途不改
        assertTrue(
            "${m.wangShuaiNote}",
            m.wangShuaiNote.contains("净受伤0次：第七章·七）；其中月干甲木克月支戌——克者虚浮无根、又为邻干所化泄，不任克，不计") &&
                m.wangShuaiNote.endsWith("【基线，待师示】）：日主弱") && !m.wangShuaiNote.contains("为阴干而生于墓月"),
        )
    }

    @Test
    fun `第十一章一节二例3 年支之印比不邻日支不直接生身 与年干同论 唯施于从格之判 力度簿与他位之生扶不改`() {
        // 第十一章一节·父母 二、父母官灾 例3 乾 壬子 戊申 乙未 辛巳「年干支壬子水不生日元乙木，乙木日元从弱格」——年干壬不贴日干、年支子不邻日支，
        //   皆不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」——原句年干、年支并举；年干之「不贴日干，不直接生身」原据七例4「癸水在年干不直接生乙木」；年支至此始施于从格之判）。
        //   【基线·唯此一例所本，待师示】唯施于从格之判「生扶有力与否」：旺衰、力度簿、从强之「生扶之字」不改。
        //   全量（核对循环并扶抑列）：讲义诸盘之格局无一翻动；判语之文变者——年支之生扶自「有力」列移入「无力」列（二节七例2 庄某、四节一例4、四节三例二 广东冯某、
        //   四节十二例2 绥棱宋某、二节三例二 荣某、十章二节六例一 湖北召某、张震寰将军、十一章一节一例2）
        val e = r0("壬子", "戊申", "乙未", "辛巳")
        assertEquals("身弱", e.wangShuai)
        assertEquals("从弱格·从官杀、从财", e.geJu) // 落地前：身弱格（扶抑）——年支子（偏印、无伤、得申子合绊之增力）为有力之生扶
        assertTrue(
            e.geJuNotes[0],
            e.geJuNotes[0].endsWith("本局：日元弱而无有力之生扶——年干壬（不贴日干，不直接生身）、年支子（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））；克泄耗：从官杀（官杀）2字、从财（财）2字、从食伤（食伤）0字——从其旺者：从弱格·从官杀、从财。"),
        )
        assertEquals(1, e.zhiLiDu.first { it.label == "年支子" }.zeng) // 力度簿不改——年支子仍记申子合绊之增力
        // 他位之生扶支不在此例：日支、时支之生扶仍以净受伤论（二节三例一 北大村从某 乙巳 壬午 乙卯 己卯——日支卯净受伤一次犹可用、时支卯无伤）
        val b = r0("乙巳", "壬午", "乙卯", "己卯")
        assertEquals("身弱格（扶抑）", b.geJu)
        assertTrue(b.geJuNotes[0].contains("有力之生扶——日支卯（生扶、净受伤1次（犹可用））、时支卯（生扶、无伤）"))
        // 年支之外另有生扶之字者——例二十一 梅兰芳 甲午 甲戌 丁酉 癸卯：年干甲不贴日干、年支午不邻日支、月干甲虚浮无根皆不计（本例之所施）；
        //   时支卯（生扶、无伤）2026-12-31 前犹有力、身弱格（扶抑）——今以「时支之印为偏印者虽得生亦不生日元」（feat da312fd：卯为丁之偏印、戌月囚而得生）
        //   不计，作从弱格·从官杀、从财、从食伤（从儿）（师曰从强，仍不合——见「从格之判」核对）
        val mL = r0("甲午", "甲戌", "丁酉", "癸卯")
        assertEquals("从弱格·从官杀、从财、从食伤（从儿）", mL.geJu)
        assertTrue(
            mL.geJuNotes[0],
            mL.geJuNotes[0].endsWith(
                "本局：日元弱而无有力之生扶——年干甲（不贴日干，不直接生身）、年支午（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、月干甲（虚浮无根（坐下戌不比不生））、" +
                    "时支卯（印星（偏印）在时支、衰于季令（囚之地），虽得生1次亦不生日元（第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子「乙木日元从弱」；二节九例 绥凌刘某 甲午 丁丑 乙酉 丙子「此命局从弱格」——【基线，待师示】））；" +
                    "克泄耗：从官杀（官杀）1字、从财（财）1字、从食伤（食伤）1字——从其旺者：从弱格·从官杀、从财、从食伤（从儿）。",
            ),
        )
    }

    @Test
    fun `第十一章一节三例2 日主无根者时支之印衰于季令而不得生者不生日元 正印旺相或得生者与日主有根者不在此例 偏印虽得生亦不生日元 唯施于从格之判`() {
        // 第十一章一节·父母 三、父母离婚 例2 兰西县王某 庚申 庚辰 己酉 庚午「时支午火不生日元己土，己土日元从弱」「此命为从儿格」——
        //   己土坐酉（食神）无根、月令辰不帮扶（第六章·4）；时支午（偏印）生于辰月休、不得生——不生日元。
        //   同式已授者二，师皆曰「不生」，本基线落地后由不合转合：第九章二例1 张某 癸未 戊午 丙辰 庚寅「时支寅木印星生于午月弱又被庚金克制，
        //   而且不生日元丙火」、第十章二节六例三 丙午 丁酉 辛未 己丑「时支丑土受伤又不生辛金」。
        //   【2026-12-31 增一端·基线，待师示】时支之印为**偏印（枭）**者，虽得生亦不生日元——第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子「乙木日元从弱，取财官伤为用」
        //   （时支子·戌月死、得日支酉之生）、同日时柱之二节九例 绥凌刘某 甲午 丁丑 乙酉 丙子「此命局从弱格……时支子水泄酉金不吉」：上列「不生日元」诸例其印皆偏印，
        //   而得生、旺相而师以为用者皆正印（光绪皇帝「时支寅木帮身为用」等）——正偏印之别为归纳，师未言其由。
        //   【基线·待师示】不在此例：时支之印为**正印**而旺相于季令或得生者（四节十一·论格局高低 2之例「时支寅木旺化官为用」、光绪皇帝「时支寅木帮身为用」）；
        //   日主有坐下之根或印星者（张作霖「辰、丑为局中最得力的用神」）；比劫之支为根（十一章一节一例2「时支卯木无伤可帮扶乙木」）；
        //   时干之印别论（第七章首例「时干丁火坐下有根生身为用」）。唯施于从格之判「生扶有力与否」——旺衰、力度簿、从强之「生扶之字」不改。
        val e = r0("庚申", "庚辰", "己酉", "庚午")
        assertEquals("身弱", e.wangShuai)
        assertEquals("从弱格·从食伤（从儿）", e.geJu) // 落地前：身弱格（扶抑）——时支午（生扶、无伤）为有力之生扶
        assertTrue(
            e.geJuNotes[0],
            e.geJuNotes[0].endsWith(
                "本局：日元弱而无有力之生扶——时支午（印星在时支、衰于季令（休之地）而不得生——不生日元（第十一章一节三例2「时支午火不生日元己土」））；" +
                    "克泄耗：从官杀（官杀）0字、从财（财）0字、从食伤（食伤）5字——从其旺者：从弱格·从食伤（从儿）。",
            ),
        )
        assertEquals(WangXiang.XIU, e.zhiLiDu.first { it.label == "时支午" }.state)
        assertEquals(0, e.zhiLiDu.first { it.label == "时支午" }.zeng) // 不得生
        assertEquals(0, e.zhiLiDu.first { it.label == "时支午" }.zhi) // 不受制——非以伤论
        // 同式二：第九章二例1 张某（＝八章四例一）、二节六例三——由不合转合
        assertEquals("从弱格·从食伤（从儿）", r0("癸未", "戊午", "丙辰", "庚寅").geJu)
        assertEquals("从弱格·从官杀", r0("丙午", "丁酉", "辛未", "己丑").geJu)
        // 不在此例一：时支之印旺相于季令或得生者——2之例（寅·亥月相、得生二）「时支寅木旺化官为用」、光绪（寅·申月死而得生二）「时支寅木帮身为用」
        val a = r0("戊申", "癸亥", "丁亥", "壬寅")
        assertEquals("身弱格（扶抑）", a.geJu)
        assertTrue(a.geJuNotes[0], a.geJuNotes[0].contains("有力之生扶——时支寅（生扶、无伤）"))
        val b = r0("辛未", "丙申", "丁亥", "壬寅")
        assertEquals("身弱格（扶抑）", b.geJu)
        assertTrue(b.geJuNotes[0], b.geJuNotes[0].contains("有力之生扶——时支寅（生扶、无伤）"))
        // 不在此例二：日主有坐下之根或印星者——张作霖（庚坐辰为坐下之印）「辰、丑为局中最得力的用神」：时支丑（卯月死、不得生）犹有力
        val c = r0("乙亥", "己卯", "庚辰", "丁丑")
        assertEquals("身弱格（扶抑）", c.geJu)
        assertTrue(c.geJuNotes[0], c.geJuNotes[0].contains("有力之生扶——日支辰（生扶、净受伤1次（犹可用））、时支丑（生扶、无伤）"))
        // 不在此例三：比劫之支为根——一例2「时支卯木无伤可帮扶乙木」；时干之印别论——第七章首例「时干丁火坐下有根生身为用」
        assertTrue(r0("乙亥", "癸未", "乙丑", "己卯").geJuNotes[0].contains("有力之生扶——时支卯（生扶、无伤）"))
        assertTrue(r0("甲午", "戊辰", "戊申", "丁巳").geJuNotes[0].contains("有力之生扶——时干丁（贴日干、坐下有根、无伤——有力）"))
        // 时支之印虽不生日元，犹为同柱比劫之根——第六章·3 例 庚戌 甲申 戊辰 戊午「时支午火受伤一次可生戊土比肩，身弱不从」
        val d = r0("庚戌", "甲申", "戊辰", "戊午")
        assertEquals("身弱格（扶抑）", d.geJu)
        assertTrue(
            d.geJuNotes[0],
            d.geJuNotes[0].contains(
                "有力之生扶——时干戊（贴日干、坐下有根、无伤——有力）；无力之生扶：年支戌（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、" +
                    "时支午（印星在时支、衰于季令（囚之地）而不得生——不生日元（第十一章一节三例2「时支午火不生日元己土」））",
            ),
        )
        // 增一端（2026-12-31，feat da312fd）——偏印虽得生亦不生日元：第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子「乙木日元从弱」（所本）、二节九例 绥凌刘某 甲午 丁丑 乙酉 丙子
        //   「此命局从弱格……时支子水泄酉金不吉」（同日时柱）、第三节·六亲作用论 例2 乙巳 壬午 壬寅 戊申「壬水日元从弱」（时支申为壬之偏印）——由不合转合；
        //   正印得生者不在此例（上「不在此例一」光绪皇帝）；力度簿不改——时支子仍记得生
        val sn = r0("辛亥", "戊戌", "乙酉", "丙子")
        assertEquals("身弱", sn.wangShuai)
        assertEquals("从弱格·从官杀、从财", sn.geJu) // 落地前：身弱格（扶抑）——时支子（偏印、无伤、得日支酉之生）为有力之生扶
        assertTrue(
            sn.geJuNotes[0],
            sn.geJuNotes[0].endsWith("本局：日元弱而无有力之生扶——年支亥（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、时支子（印星（偏印）在时支、衰于季令（死之地），虽得生1次亦不生日元（第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子「乙木日元从弱」；二节九例 绥凌刘某 甲午 丁丑 乙酉 丙子「此命局从弱格」——【基线，待师示】））；克泄耗：从官杀（官杀）2字、从财（财）2字、从食伤（食伤）1字——从其旺者：从弱格·从官杀、从财。"),
        )
        assertEquals(1, sn.zhiLiDu.first { it.label == "时支子" }.zeng) // 力度簿不改——仍记得生（判法唯施于从格之判「生扶有力与否」）
        assertEquals(WangXiang.SI, sn.zhiLiDu.first { it.label == "时支子" }.state)
        assertEquals("从弱格·从食伤（从儿）", r0("甲午", "丁丑", "乙酉", "丙子").geJu) // 二节九例 绥凌刘某「此命局从弱格」——由不合转合
        assertEquals("从弱格·从财、从食伤（从儿）", r0("乙巳", "壬午", "壬寅", "戊申").geJu) // 第三节·六亲作用论 例2「壬水日元从弱」——由不合转合
        // 所不及（仍与师断不合）：四节二例2 小布什（时支辰·午月相——师「从弱」，以辰为壬水之根不以印论）、
        //   三例1 绥凌田某（时干丙坐寅得生——师「生而不起」；时干之印别论）
        assertEquals("身弱格（扶抑）", r0("丙戌", "甲午", "辛巳", "壬辰").geJu)
        assertEquals("身弱格（扶抑）", r0("癸酉", "戊午", "己丑", "丙寅").geJu)
    }

    @Test
    fun `第十一章一节四例1 四例2 正印偏印并见者记二母之相 以并见为断 并记其生身与否 所应何事不判`() {
        // 四、命中有二母 例1 宝田村李某 丁卯 戊申 辛丑 庚寅「局中有正偏二印均生身，有二母之象。实际此人从小送人在养母家长大。
        //   丑土偏印坐下生身，养母对他很好」、例2 坤 戊申 丁巳 辛丑 庚寅（＝第八章三例一 河北王某 同盘重出）「戊土为正印，丑土为偏印，此人有二母之相。
        //   丑土偏印坐下生身力大，从小送人在养母家长大，而且养母对她很好」——正印、偏印并见者，六亲取法之注末行记「二母之相」：
        //   例2 之正印在年干（不贴日干）而师亦断二母——以并见为断、不以「均生身」为限（初稿以皆生身为断，据例2 改）；
        //   二者生身与否仍并列之（以格局之判「生扶有力与否」为据：干贴日干而坐下有根、无伤；支净受伤不逾一次……——其中基线部分待师示）；
        //   「从小送人在养母家长大」「养母对他很好」——所应何事「须视命局组合而定」，不判。
        //   同式而讲义未言二母者：一例3 北京某市长之子 甲寅 丁卯 己巳 癸酉（正印日支巳、偏印月干丁皆生身）——请师示；
        //   正印、偏印不并见者不记（一例1 母星不现、二例1 偏印局中无）
        val e = r0("丁卯", "戊申", "辛丑", "庚寅")
        assertEquals("身旺", e.wangShuai)
        assertEquals("从强格·从比", e.geJu)
        assertEquals(
            "母——正印为母：月干戊（用神；天干主外——外部环境；泄于坐下月支申、得年干丁之生、泄于日干辛；季令处休之地）；" +
                "继母或干妈——偏印：日支丑（用神；地支主内——内部环境；受制1次；季令处休之地）" +
                "——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；生身与否（以格局之判为据）：月干戊生身、日支丑生身；" +
                "所应何事——继母、干妈、养母——视命局组合而定，不判",
            e.liuQinNotes[2],
        )
        assertEquals(6, e.liuQinNotes.size) // 首行总说、父、母、兄弟姐妹、配偶、子女（末行——2026-12-29 二节、三节到后增；2026-12-30 四节到后再增）
        // 四例2 坤 戊申 丁巳 辛丑 庚寅（＝八章三例一 河北王某 同盘重出）：正印年干戊不贴日干——仍记二母之相（以并见为断），并列其不生身之由
        assertTrue(
            r0("戊申", "丁巳", "辛丑", "庚寅").liuQinNotes[2].endsWith(
                "——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；" +
                    "生身与否（以格局之判为据）：年干戊不生身（不贴日干，不直接生身）、日支丑生身；所应何事——继母、干妈、养母——视命局组合而定，不判",
            ),
        )
        // 一例3：正印、偏印皆生身——讲义未言二母，请师示
        assertTrue(
            r0("甲寅", "丁卯", "己巳", "癸酉").liuQinNotes[2].endsWith(
                "——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；生身与否（以格局之判为据）：日支巳生身、月干丁生身；" +
                    "所应何事——继母、干妈、养母——视命局组合而定，不判",
            ),
        )
        // 生身与否并列其由（不生身者注其所以）
        assertTrue(
            r0("乙亥", "癸未", "乙丑", "己卯").liuQinNotes[2].endsWith(
                "——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；生身与否（以格局之判为据）：年支亥不生身（不邻日支，不直接生身（第十章·一 4「年干年支不与日干日支发生直接作用」））、" +
                    "月干癸不生身（虚浮无根（坐下未不比不生））；所应何事——继母、干妈、养母——视命局组合而定，不判",
            ),
        )
        assertTrue(
            r0("癸酉", "戊午", "己丑", "丙寅").liuQinNotes[2].endsWith(
                "——正印、偏印并见：二母之相（第十一章一节·四例1「局中有正偏二印均生身，有二母之象」、四例2「戊土为正印，丑土为偏印，此人有二母之相」）；生身与否（以格局之判为据）：时干丙生身、月支午不生身（空亡——等于没有，分析旺衰时不予考虑，看成弱（第十章四节·一（一）2））；" +
                    "所应何事——继母、干妈、养母——视命局组合而定，不判",
            ),
        )
        // 不并见者不记
        assertEquals("母——正印、偏印：局中无（母星不现）", r0("丁巳", "癸丑", "壬午", "壬寅").liuQinNotes[2])
        assertTrue(r0("己未", "丙寅", "庚申", "癸未").liuQinNotes[2].endsWith("；继母或干妈——偏印：局中无"))
    }

    @Test
    fun `第十一章三节续例 克泄耗之干坐于衰于月令而又受伤不得生之支者无力 月支即日元之禄刃而财官皆无力者从比不设生扶字数之限 唯施于从强之判`() {
        // 第十一章三节·婚姻 续例（未标题序，承「三、外遇」）绥凌丁某 乾 乙卯 甲申 庚子 壬午「庚金日元生于申月旺，时支午火官星被二次克伤无力，
        //   年支卯木生于申月很弱又被申金克伤，甲乙木自然无力耗身，庚金日元只能从强。壬、子水泄身为用，属从强用伤食」——生扶唯月支申（庚之禄）一字。
        //   【基线·唯此一例所本，待师示】二端，皆唯施于从强之判（财官有力与否、生扶之字）——旺衰、力度簿、生扶之干不改：
        //   ① 克泄耗之干，其根（坐下之支）衰于月令而又受伤、不得生者——根无力、干亦无力：年干乙坐卯为根、无克无生，而卯（申月死地、为申所克一次、不得生）无力；
        //   ② 月支（不空）即日主之禄刃（比劫）而财官皆无力者——从比不设「生扶之字不啻三」之限（第九章·二「抑不住的称之为从强」）。
        //   全量（二百零三盘快照，按盘配对）：格局之变者唯此盘（落地前「身旺格（扶抑）」——生扶1字未至重重、年干乙有力）；全套既有断言无一改。
        //   试读之不落者：（一）并去字数之限而不拘月支——翻六盘，其三师断身旺格（下列之钉）；（二）「年支克泄耗季令处死地而受制者，得生不抵」
        //   （欲解同节 绥凌高某 癸卯 庚申 庚子 辛巳「年支卯木生于申月弱无力耗身」）——翻第十章三节·六亲作用论例3 绥凌荣某 癸卯 庚申 庚寅 庚辰
        //   （师「日支寅木虽二次受伤，庚金日元身旺却不从旺」），净得二而失一，不落——高某仍与师断不合，待师示
        val d = r0("乙卯", "甲申", "庚子", "壬午")
        assertEquals("身旺", d.wangShuai) // 旺衰不改——月令申帮扶、受制一次（申子合绊），属旺
        assertEquals("从强格·从比", d.geJu) // 落地前：身旺格（扶抑）
        assertTrue(
            d.geJuNotes[0],
            d.geJuNotes[0].endsWith(
                "本局：日元旺，生扶1字（月支申）——月支申为日元之禄刃（比劫），生于禄刃月而财官无力、抑不住（第九章·二「抑不住的称之为从强」），" +
                    "生扶虽未至重重亦从强【基线·待师示】，财官皆无力——年干乙、年支卯、月干甲、时支午；食伤日支子泄身为用——从强用伤食——从强格·从比。"
            ),
        )
        assertEquals(
            "用神为印枭、比劫，忌神为财、官（与上方用神忌神之读同，以从格为准）；行运以不破坏原有格局为美——" +
                "有食伤者行食伤运亦吉，食伤生财者行财运亦吉；从比主富，主人富甲一方。",
            d.geJuNotes[1],
        )
        // 力度簿不改——「时支午火官星被二次克伤」「年支卯木……被申金克伤」
        assertEquals(2, d.zhiLiDu.first { it.label == "时支午" }.zhi)
        assertEquals(1, d.zhiLiDu.first { it.label == "年支卯" }.zhi)
        assertEquals(0, d.zhiLiDu.first { it.label == "年支卯" }.zeng)
        assertEquals(1, d.zhiLiDu.first { it.label == "月支申" }.zhi)
        // ①之界：根得生而相抵者不在此例——癸卯 甲申 庚子 壬午（年干癸生年支卯，卯净受伤为零）：月支申亦为禄、生扶亦只一字，而年支卯有力——不从
        val genSheng = r0("癸卯", "甲申", "庚子", "壬午")
        assertEquals("身旺格（扶抑）", genSheng.geJu)
        assertTrue(
            genSheng.geJuNotes[0],
            genSheng.geJuNotes[0].contains("日元旺而克泄耗犹有力——年干癸、年支卯、月干甲、日支子、时干壬、时支午；生扶1字，未至重重；抑得住——身旺格（扶抑格）"),
        )
        // ①唯施于克泄耗之干：生扶之干其根一次受伤者不改——第十一章一节六之例6 五马村李某 丁亥 癸卯 癸巳 庚申「时干庚金以时支申金为根（一次受伤）可生身为用」
        assertEquals("身弱格（扶抑）", r0("丁亥", "癸卯", "癸巳", "庚申").geJu)
        // ②之界一：代令之年支为禄刃者不在此例——第十章三节九例2 己酉 甲戌 辛未 癸巳（月令戌空亡、以年支酉为令；「辛金日元反旺。取甲木、未土、癸水、巳火为用」）
        assertEquals("身旺格（扶抑）", r0("己酉", "甲戌", "辛未", "癸巳").geJu)
        // ②之界二：印月者不在此例——第十章四节（十五）甲寅 庚午 己亥 乙丑（「此命局身旺格易判，日支亥水为用神」）、
        //   第十一章一节六之例2 辛亥 庚寅 丁卯 辛亥（「庚金、辛金财星虽无根但寅卯木也不旺。综合平衡，丁火日元为偏旺不从旺」）
        assertEquals("身旺格（扶抑）", r0("甲寅", "庚午", "己亥", "乙丑").geJu)
        assertEquals("身旺格（扶抑）", r0("辛亥", "庚寅", "丁卯", "辛亥").geJu)
        // 财官犹有力者不从——同节 绥凌高某 癸卯 庚申 庚子 辛巳（师「从强用伤食」，与引擎不合）：年支卯为月支申所克一次、得年干癸之生一次，相抵而有力；
        //   同年月柱之第十章三节·六亲作用论例3 绥凌荣某 癸卯 庚申 庚寅 庚辰（师「身旺却不从旺」）相合
        val gao = r0("癸卯", "庚申", "庚子", "辛巳")
        assertEquals("身旺格（扶抑）", gao.geJu)
        assertTrue(gao.geJuNotes[0], gao.geJuNotes[0].contains("日元旺而克泄耗犹有力——年干癸、年支卯、日支子"))
        assertEquals("身旺格（扶抑）", r0("癸卯", "庚申", "庚寅", "庚辰").geJu)
    }

    @Test
    fun `第十一章三节五 离婚 与邻干相合互绊之干其生坐支之得生不计 唯施于从强之判 不受制之支与从弱之判不涉`() {
        // 第十一章三节·婚姻 五、离婚 乙巳 庚辰 庚寅 甲申（坤，2026-12-29 到）：「年干乙木被月干庚金合绊无力，年支巳火生于辰月弱又被辰土晦伤，庚金日元从强格」——
        //   年支巳（七杀）为月支辰所晦一次、得年干乙之生一次（同柱干生支）；乙与庚相合互绊，其生巳之力不计——巳净受伤一次、不得生而无力，财官皆无力——从强格。
        //   【基线·唯此一例所本，待师示】唯施于从强之判「财官支有力与否」——力度簿、旺衰不改（年支巳仍记「受制1次、得生1次」；师亦曰「在局中逢乙木生」）。
        //   全量（二百零七盘快照，按盘配对）：格局之变者唯此盘（落地前「身旺格（扶抑）」——年支巳受制一次、得生一次相抵而有力，碍从强）。
        //   不在此例：①不受制之支——第八章二例二 医院田某 戊申 癸亥 甲午 丁卯（年干戊与月干癸合绊，年支申「泄戊土不吉为用神启了忌神作用」——申不受制，仍有力而碍从强；
        //   初稿把所减之得生误计作受伤而翻之，已改）；②从弱之判不涉——第十章四节四例二 绥凌薄某 丁卯 癸卯 壬午 庚子「时支子水虽被日支午火冲伤，但得时干庚金相生可作日元壬水之根」。
        //   另读（不取）：「财官之支衰于月令而受制者无力，得生不抵」亦合此盘，然前于三节 绥凌高某 试之——翻第十章三节·六亲作用论例3 绥凌荣某（师「庚金日元身旺却不从旺」），不落
        val d = r0("乙巳", "庚辰", "庚寅", "甲申")
        assertEquals("身旺", d.wangShuai) // 旺衰不改——月令辰帮扶、不受制（克者日支寅力尽失），属旺
        assertEquals("从强格·从比", d.geJu) // 落地前：身旺格（扶抑）
        assertTrue(
            d.geJuNotes[0],
            d.geJuNotes[0].endsWith(
                "本局：日元旺，生扶3字（月干庚、月支辰、时支申），财官皆无力——年干乙、年支巳、日支寅、时干甲；" +
                    "年支巳之得生（年干乙生巳）——年干乙与月干庚相合互绊——其得生出自相合互绊之干，不计（【基线·待师示】）——从强格·从比。" +
                    "（日支寅为日干庚所克——此伤计入净受伤；师于绥凌庄某「坐下申金一次受伤为用，身旺用财官伤」，于名模林某「日支戌土生于亥月弱又被甲木盖头克」——日干克坐支之伤计否，讲义不一，待师示）"
            ),
        )
        assertEquals(
            "用神为印枭、比劫，忌神为财、官（与上方用神忌神之读同，以从格为准）；行运以不破坏原有格局为美——" +
                "有食伤者行食伤运亦吉，食伤生财者行财运亦吉；从比主富，主人富甲一方。",
            d.geJuNotes[1],
        )
        // 力度簿不改——「年支巳火……被辰土晦伤」「在局中逢乙木生」
        assertEquals(1, d.zhiLiDu.first { it.label == "年支巳" }.zhi)
        assertEquals(1, d.zhiLiDu.first { it.label == "年支巳" }.zeng)
        assertEquals(
            listOf("月支辰泄年支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力 → 减力（被泄晦）", "年干乙木生年支巳火（同柱干生支） → 得生"),
            d.zhiLiDu.first { it.label == "年支巳" }.events,
        )
        assertEquals(
            listOf("乙庚相合·合化金（二七之合）——命局相邻二干不以化论，相合为互绊", "庚克乙·力小（异性相克力小）"),
            d.ganGuanXi[0].actions,
        )
        // ①不受制之支不以此例：医院田某——年支申得年干戊之生（戊与月干癸合绊），申不受制，仍有力——身旺不从
        val tian = r0("戊申", "癸亥", "甲午", "丁卯")
        assertEquals("身旺格（扶抑）", tian.geJu)
        assertTrue(tian.geJuNotes[0], !tian.geJuNotes[0].contains("其得生出自相合互绊之干"))
        // ②从弱之判不涉：绥凌薄某——时支子得时干庚之生可作根，壬水弱而不从
        assertEquals("身弱格（扶抑）", r0("丁卯", "癸卯", "壬午", "庚子").geJu)
        // 既无此类得生则判语不缀（同日 绥凌丁某 乙卯 甲申 庚子 壬午——从强格·从比，判语无此句）
        val ding = r0("乙卯", "甲申", "庚子", "壬午")
        assertEquals("从强格·从比", ding.geJu)
        assertTrue(ding.geJuNotes[0], !ding.geJuNotes[0].contains("其得生出自相合互绊之干"))
    }

    @Test
    fun `第十一章三节七 婚姻不顺例 坐下日支为食伤一次受伤犹可用而不旺于令者碍从强 旺于令者与他位之食伤不在此例 唯施于从强之判`() {
        // 第十一章三节·婚姻 七、婚姻不顺例 2）绥凌史某 乙卯 戊子 丙辰 乙未（乾，2026-12-29 到）：「月令子水空亡，丙火日元生于卯年旺，坐下辰土晦丙火，
        //   丙火虽旺不从，身旺用财官伤」——令＝年支卯（月令子空亡），生扶3字皆印、局中无财官；日支辰（食神）为时支未所刑一次、季令处死之地——
        //   坐下泄身有力而不得为「从强用伤食」（所本明文：第七章·八例「只有伤食旺于月令并且泄身有力时才可能从强用伤食」）——从旺不成，身旺用财官伤。
        //   【基线·唯此一例所本，待师示】唯施于从强之判——旺衰、力度簿不改。全量（二百零八盘快照，按盘配对）：格局之变者唯此盘（落地前「从强格·从印」）。
        //   不在此例：①旺于令者——第十章二节二例2 海伦某女 甲寅 丙寅 甲午 乙丑「日支午火生于寅月旺可以泄甲木日元。甲木日元从强，伤食泄身为用，
        //   从强用伤食」（日支午·寅月相）；一节四之例1 丁未 戊申 辛亥 庚寅「辛金日元从强」（日支亥·申月相）；②他位之食伤——第十章二节·六例2 王庆提供
        //   辛亥 丁酉 丙午 乙未「月令酉金三次受伤无力，年支亥水泄酉金不克日元丙火，丙火日元从强」（时支未·酉月——并及他位之食伤支〔试读〕则翻此盘，故唯日支论）；
        //   ③他故不从者判语不缀——第八章二例二 医院田某 戊申 癸亥 甲午 丁卯（日支午·亥月，而年支申为有力之官——身旺格本不然，判语无此句）。
        //   另读（不取）：「有力之食伤不拘位、不旺于令者碍从强」——翻王庆提供之例（见②）
        val d = r0("乙卯", "戊子", "丙辰", "乙未")
        assertEquals("身旺", d.wangShuai) // 旺衰不改——月令子空亡以年支卯为令、不受制，属旺
        assertEquals("身旺格（扶抑）", d.geJu) // 落地前：从强格·从印
        assertTrue(
            d.geJuNotes[0],
            d.geJuNotes[0].endsWith(
                "本局：日元旺而克泄耗犹有力——月干戊、日支辰、时支未；坐下日支辰为食伤、季令处死之地——坐下泄身（如晦火）有力而不得为「从强用伤食」，" +
                    "从旺不成，身旺用财官伤（第七章·八例「只有伤食旺于月令并且泄身有力时才可能从强用伤食」【基线·待师示】）；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。"
            ),
        )
        // 力度簿不改——「坐下辰土晦丙火」
        assertEquals(1, d.zhiLiDu.first { it.label == "日支辰" }.zhi)
        assertEquals(listOf("辰未相刑——两方受伤 → 受伤（相刑）"), d.zhiLiDu.first { it.label == "日支辰" }.events)
        assertEquals(listOf("日干丙坐日支辰——丙火生辰土，辰丑土之中藏水、泄火（晦火），丙火被坐下辰土晦伤"), d.huaNotes)
        // ①旺于令者不在此例
        assertEquals("从强格·从比", r0("甲寅", "丙寅", "甲午", "乙丑").geJu)
        assertTrue(r0("甲寅", "丙寅", "甲午", "乙丑").geJuNotes[0].contains("食伤月干丙、日支午泄身为用——从强用伤食"))
        assertEquals("从强格·从比", r0("丁未", "戊申", "辛亥", "庚寅").geJu)
        // ②他位之食伤不在此例
        assertEquals("从强格·从比", r0("辛亥", "丁酉", "丙午", "乙未").geJu)
        // ③他故不从者判语不缀
        val tian = r0("戊申", "癸亥", "甲午", "丁卯")
        assertEquals("身旺格（扶抑）", tian.geJu)
        assertTrue(tian.geJuNotes[0], tian.geJuNotes[0].endsWith("本局：日元旺而克泄耗犹有力——年干戊、年支申、日支午、时干丁；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。"))
    }

    @Test
    fun `第十一章三节十 丧夫例 坐下日支为食伤而为月令所克者重伤 不以伤食为用亦不碍从强 为他支所刑者仍碍 唯施于从强之判`() {
        // 第十一章三节·婚姻 十、丧夫例 海伦周某（坤，2026-12-30 到）癸巳 庚申 癸卯 癸丑「癸水日元生于申月旺，年支巳火二次受伤无力，日支卯木生于申月弱
        //   又被月令申金重伤担不起命局用神之力，癸水日元从强」——日支卯（食神）季令处死之地、为月支申所克一次、得日干癸之生一次（相抵）；财官皆无力
        //   （年支巳二次受制、时支丑为卯所克一次）；引擎原依「坐下日支为食伤、一次受伤犹可用而不旺于令者碍从强」作身旺格（扶抑），与师不合；
        //   今以月令所克之「重伤」论——担不起用神之力，不以伤食为用、不碍从强。所本明文——第六章·8 冯玉祥「局中伤食被制已经担不起命局用神之力，
        //   己土日元必从旺。从旺用印比」（彼为二次受制，此为月令所克）。
        // 【基线·唯此一例所本，待师示】唯施于从强之判——旺衰、力度簿不改。全量（二百一十二盘快照，按盘配对）：旺衰、格局、判语之变者唯此盘。
        // 是「坐下日支为食伤、一次受伤犹可用而不旺于令者碍从强」（绥凌史某所本）之界——日支食伤为他支所刑者仍碍（史某）。
        val k = r0("癸巳", "庚申", "癸卯", "癸丑")
        assertEquals("身旺", k.wangShuai) // 旺衰不改——癸水生申月，令一次受伤应占 50%，属旺
        assertEquals("从强格·从比", k.geJu) // 落地前：身旺格（扶抑）
        assertTrue(
            k.geJuNotes[0],
            k.geJuNotes[0].endsWith(
                "本局：日元旺，生扶4字（年干癸、月干庚、月支申、时干癸），财官皆无力——年支巳、时支丑；" +
                    "食伤日支卯（受制一次，为月令申所克——重伤，得生不抵（第十一章三节·十 丧夫例「日支卯木生于申月弱又被月令申金重伤担不起命局用神之力」【基线·待师示】））——" +
                    "已担不起用神之力，不以伤食为用（第六章·8 冯玉祥「局中伤食被制已经担不起命局用神之力，己土日元必从旺。从旺用印比」）——从强格·从比。"
            ),
        )
        // 力度簿不改——日支卯受制一次、得生一次；年支巳二次受制；时支丑受制一次
        assertEquals("月支申金克日支卯木·力小（异性相克力小）", k.zhiYong.first { it.pair == "月支申—日支卯" }.text)
        assertEquals(listOf("日支卯 受克（减力）"), k.zhiYong.first { it.pair == "月支申—日支卯" }.effects)
        assertEquals(1, k.zhiLiDu.first { it.label == "日支卯" }.zhi)
        assertEquals(1, k.zhiLiDu.first { it.label == "日支卯" }.zeng)
        assertEquals(2, k.zhiLiDu.first { it.label == "年支巳" }.zhi)
        assertEquals(1, k.zhiLiDu.first { it.label == "时支丑" }.zhi)
        assertEquals(listOf("日干癸坐日支卯——癸水生卯木，癸水被坐下卯木化泄"), k.huaNotes)
        // 界：日支食伤为他支所刑者仍碍——第十一章三节·七 婚姻不顺例 2）绥凌史某 乙卯 戊子 丙辰 乙未「丙火虽旺不从」
        assertEquals("身旺格（扶抑）", r0("乙卯", "戊子", "丙辰", "乙未").geJu)
        // 界：二次受制者本是冯玉祥明文之例（壬午 庚戌 己酉 庚午——日支酉亦为月令戌所克）——格局不改、判语不重缀
        val f = r0("壬午", "庚戌", "己酉", "庚午")
        assertEquals("从强格·从比", f.geJu)
        assertTrue(f.geJuNotes[0], f.geJuNotes[0].contains("食伤日支酉（二次受制）——已担不起用神之力，不以伤食为用") && !f.geJuNotes[0].contains("重伤"))
    }

    @Test
    fun `第十一章三节十 丧夫例续例二 令二次受伤而又泄于邻支者合为三次日主有坐下之根者以身旺论 合身之官杀干坐下有根者碍从强 无坐下之根者不在此例 唯此一例所本`() {
        // 第十一章三节·婚姻 十、丧夫例 续例二（坤，2026-12-30 到）己亥 癸酉 乙卯 庚辰「月令酉金三次受伤无力，乙木日元有坐下卯木一次受伤可帮身，
        //   乙木日元偏旺。时干庚金坐下有辰土生合身为用，身旺用财官伤」「（身旺用财官伤）」：
        //   ①旺衰——令（受制一次〔卯酉冲〕、泄于同柱月干癸一次）二次受伤，又泄于邻支年支亥一次——合为三次，月令之力小于 30%，不足以制身；
        //     日支卯为坐下之根、一次受伤犹可用——以身旺论（落地前以身弱论）；
        //   ②格局——时干庚为日干乙所合绊（受伤）而坐下辰土生之——碍从强（计入财官有力），身旺用财官伤
        //     （若只反旺而不施此条，则作从强格·从比——与师「身旺用财官伤」不合）。
        // 二者皆【基线·唯此一例所本，待师示】。全量（二百一十四盘快照，按盘配对）：旺衰、格局、判语之变者唯此盘。
        val k = r0("己亥", "癸酉", "乙卯", "庚辰")
        assertEquals("身旺", k.wangShuai) // 落地前：身弱
        assertTrue(
            k.wangShuaiNote,
            k.wangShuaiNote.endsWith(
                "又泄于邻支1次——合为三次受伤，月令之力小于30%（第七章·二·3），不足以制身（第八章五例「月令辰土……三次受制已无力，丙火日元反旺必从」）；" +
                    "日支卯木为日主坐下之根，一次受伤犹可用——可帮身（第十一章三节·十 续例二〔坤〕己亥 癸酉 乙卯 庚辰「月令酉金三次受伤无力，" +
                    "乙木日元有坐下卯木一次受伤可帮身，乙木日元偏旺」【基线·待师示】）：日主旺"
            ),
        )
        assertEquals("身旺格（扶抑）", k.geJu) // 落地前：身弱格（扶抑）
        assertTrue(
            k.geJuNotes[0],
            k.geJuNotes[0].endsWith("本局：日元旺而克泄耗犹有力——年干己、月支酉、时干庚、时支辰；抑得住——身旺格（扶抑格），用神取财、官、伤（病药见下）。"),
        )
        // 力度簿不改：月令酉受制一次、泄二次（年支亥、月干癸）；日支卯受制一次
        assertEquals("卯酉相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（日支卯弱，受伤）", k.zhiYong.first { it.pair == "月支酉—日支卯" }.text)
        assertEquals("月支酉金生年支亥水·力大（同性相生力大）", k.zhiYong.first { it.pair == "年支亥—月支酉" }.text)
        assertEquals(listOf("月支酉金生年支亥水·力大（同性相生力大） → 泄（减力）", "卯酉相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（日支卯弱，受伤） → 减力（临月令旺，减力小）", "月支酉金生月干癸水（同柱支生干） → 泄（减力）"), k.zhiLiDu.first { it.label == "月支酉" }.events)
        assertEquals(1, k.zhiLiDu.first { it.label == "日支卯" }.zhi)
        // 「时干庚金坐下有辰土生合身为用」——时干庚得坐下时支辰之生、与日干乙相合（互绊）
        assertTrue(k.ganGuanXi.any { it.pair == "乙（日干）—庚（时干）" && "乙庚相合·合化金（二七之合）——命局相邻二干不以化论，相合为互绊" in it.actions })
        assertTrue(k.huaNotes.contains("时支辰生时干庚——辰土生庚金，时支辰土被时干庚金化泄"))
        assertTrue(k.liuQinNotes[4], k.liuQinNotes[4].contains("女命：夫——正官为夫：时干庚（用神；")) // 身旺格：官为用神
        // 界①：无坐下之根者不在此例——第九章例二 丙子 辛丑 丙申 戊子（令丑合绊于子、泄于辛、泄于申——同式）师曰「此命从财格」
        val b = r0("丙子", "辛丑", "丙申", "戊子")
        assertEquals("身弱", b.wangShuai)
        assertEquals("从弱格·从官杀、从财、从食伤（从儿）", b.geJu)
        // 界②：非官杀之合身干不涉——第九章例一 甲子 丁卯 壬寅 癸卯（丁为壬之正财，合身）「此命从弱格」；例二 丙子 辛丑 丙申 戊子（辛为丙之正财，合身）
        assertEquals("从弱格·从食伤（从儿）", r0("甲子", "丁卯", "壬寅", "癸卯").geJu)
        // 界③：从弱之判不涉——例十五 癸丑 甲寅 己丑 甲子（月干甲正官合身、坐寅有根；日元弱）「从弱」
        assertEquals("从弱格·从官杀", r0("癸丑", "甲寅", "己丑", "甲子").geJu)
    }

    @Test
    fun `第十一章四节一 子女贤孝例 干之根落空亡者不计其根 月令空亡月干坐之无根而从弱 判语之变而格局不变者三`() {
        // 第十一章·第四节 子女 一、子女贤孝例（坤，2026-12-30 到）戊寅 庚申 癸未 甲寅「月令申金空亡，癸水日元生于寅年弱，月干庚金生于寅年弱又无根，
        //   年干戊土生于寅年弱又被年支寅木克伤无力生庚金，癸水日元从弱，取财官伤为用」——月干庚坐申、申空亡：空亡填实法则（第十章四节·一（一））「月支，等于没有」
        //   「分析旺衰时不予考虑」，师曰无根；引擎原以庚坐申有根、无伤为有力之生扶，作身弱格（扶抑）。【唯此一例所本，待师示】
        // 全量（二百一十六盘快照，按盘配对）：师断有格局之盘中格局之变者唯此盘；判语之变而格局不变者三。
        val k = r0("戊寅", "庚申", "癸未", "甲寅")
        assertEquals("身弱", k.wangShuai) // 旺衰不改——癸水以年支寅为令（月令申空亡），令为食伤，以弱论
        assertTrue(k.xunKongNote, k.xunKongNote.startsWith("日柱癸未属甲戌旬——旬空申酉（局中月支申空亡）——月令申空亡，以年支寅为令"))
        assertEquals("从弱格·从食伤（从儿）", k.geJu) // 落地前：身弱格（扶抑）
        assertTrue(
            k.geJuNotes[0],
            k.geJuNotes[0].endsWith(
                "本局：日元弱而无有力之生扶——月干庚（虚浮无根（坐下申空亡——等于没有，分析旺衰时不予考虑））、月支申（空亡——等于没有，分析旺衰时不予考虑，看成弱（第十章四节·一（一）2））；" +
                    "克泄耗：从官杀（官杀）2字、从财（财）0字、从食伤（食伤）3字——从其旺者：从弱格·从食伤（从儿）。"
            ),
        )
        assertTrue(k.yongShenNotes.contains("财·官·伤（抑制日元）：年干戊（正官）、年支寅（伤官）、日支未（七杀）、时干甲（伤官）、时支寅（伤官）")) // 「取财官伤为用」
        // 「年干戊土……被年支寅木克伤」——同柱干克支；「无力生庚金」——引擎仍列「戊生庚·力大」（称异）
        assertTrue(k.tongZhuNotes.contains("年支寅木克年干戊土·力大（同性）——地支作用天干，年干戊减力"))
        assertTrue(k.ganGuanXi.any { it.pair == "戊（年干）—庚（月干）" && "戊生庚·力大（同性相生力大）" in it.actions })
        // 界：判语之变而格局不变者——第八章例一 癸巳 甲子 丁酉 甲辰（日柱丁酉属甲午旬、旬空辰巳：时干甲坐辰空亡；月干甲坐子不空、仍有力）
        val b = r0("癸巳", "甲子", "丁酉", "甲辰")
        assertEquals("身弱格（扶抑）", b.geJu)
        assertTrue(
            b.geJuNotes[0],
            b.geJuNotes[0].contains("月干甲（贴日干、坐下有根、无伤——有力）") && b.geJuNotes[0].contains("时干甲（虚浮无根（坐下辰空亡——等于没有，分析旺衰时不予考虑））"),
        )
        // 界：三之例1 绥凌田某 癸酉 戊午 己丑 丙寅（月干戊坐午空亡——原判「受伤」，今判「虚浮无根」；格局不变）
        val c = r0("癸酉", "戊午", "己丑", "丙寅")
        assertEquals("身弱格（扶抑）", c.geJu)
        assertTrue(c.geJuNotes[0], c.geJuNotes[0].contains("月干戊（虚浮无根（坐下午空亡——等于没有，分析旺衰时不予考虑））"))
    }

    @Test
    fun `第十一章四节 子女取法 男命食神为子伤官为女 女命伤官为子食神为女 列子女星之字与为用为忌得失 本气无食伤者四土所藏之食伤与大运之食伤亦为子女星 子女有无男女富贵贫贱不判`() {
        // 第十一章·第四节 子女（明文，2026-12-30 到）：「测算子女是以命局中的伤官，食神来论断，男命食神为儿子，伤官为女儿。女命伤官为儿子，食神为女儿。」
        //   「但命局中并非男命有食神就有儿子……生男生女由大运流年对命局作用决定。」「伤食在局中为用受制重或为忌力大时无子。」——子女星之字同父母星之例列其为用为忌
        //   （依格局）、内外、得失、季令；乾坤依调用方所传入者（界面恒传之）——未传入者两读并列；子女之有无、男女、富贵贫贱不判。liuQinNotes 六行（末行）。
        val head =
            "子女取法（第十一章·第四节 子女——明文）：「测算子女是以命局中的伤官，食神来论断，男命食神为儿子，伤官为女儿。女命伤官为儿子，食神为女儿。」" +
                "——以天干＋地支本气计（藏干不计），同父母星之例列其为用神、忌神（依格局）、在天干主外抑在地支主内、在局中之得失与季令之地；"
        val tail =
            "；「但命局中并非男命有食神就有儿子，有伤官就有女儿，生男女根据命局中伤官，食神的喜忌大小，受制大小来定。另外生男生女由大运流年对命局作用决定。」" +
                "——喜忌、受制之大小与应期不判；「伤食在局中为用受制重或为忌力大时无子」——受制重、力大之衡未授，不判；" +
                "子女之富贵贫贱——「看子女星在命局中所启的作用大小及好坏作用而定」，不判"
        fun rg(vararg names: String, g: Gender?) = YunBoCalculator.analyze(chart(*names), null, g)
        val zi = "年支寅（用神；地支主内——内部环境；不受制、不得生；季令处旺之地）、时干甲（用神；天干主外——外部环境；得日干癸之生；季令处旺之地）、" +
            "时支寅（用神；地支主内——内部环境；不受制、不得生；季令处旺之地）"
        // 女命——伤官为子、食神为女（第四节·一 子女贤孝例 坤 戊寅 庚申 癸未 甲寅——从弱格·从食伤：食伤为用）
        assertEquals(head + "女命：子——伤官为子：" + zi + "；女——食神为女：局中无" + tail, rg("戊寅", "庚申", "癸未", "甲寅", g = Gender.FEMALE).liuQinNotes[5])
        // 男命——食神为子、伤官为女（第三节七之1 上集镇王某 壬子 壬寅 辛卯 庚寅——从弱格·从财、从食伤：食伤为用）
        assertEquals(
            head + "男命：子——食神为子：年支子（用神；地支主内——内部环境；不受制、不得生；季令处休之地）；" +
                "女——伤官为女：年干壬（用神；天干主外——外部环境；无克、无生；季令处休之地）、月干壬（用神；天干主外——外部环境；泄于坐下月支寅、得日干辛之生；季令处休之地）" + tail,
            rg("壬子", "壬寅", "辛卯", "庚寅", g = Gender.MALE).liuQinNotes[5],
        )
        // 男命——食伤为忌（一节六例6 五马村李某 丁亥 癸卯 癸巳 庚申——身弱格：印比为用）
        assertEquals(head + "男命：子——食神为子：月支卯（忌神；地支主内——内部环境；得生2次；季令处旺之地）；女——伤官为女：局中无" + tail, rg("丁亥", "癸卯", "癸巳", "庚申", g = Gender.MALE).liuQinNotes[5])
        // 食伤皆不现（一节四之例1 绥凌某局长之子 戊辰 壬戌 甲辰 甲子）
        // 局中本气无食伤之字——①四土（辰戌丑未）所藏之食伤亦代表子女星（第十一章四节·三 生男例 续例 坤 辛亥 乙未 甲寅 辛未「局中无火，未土之中藏火亦代表子女星」；
        //   feat cc32e9a——唯本气全无食伤时列之；feat a5058aa 收窄为唯四土所藏——同日四、生女例 上集镇王某〔坤〕辛亥 庚寅 丁卯 辛亥「局中无子女星」而月支寅所藏之戊不取；
        //   藏干之字之十神以所藏之干对日主取，用忌依格局、得失随其支、季令以藏干之五行论）；②大运之食伤亦为子女星（同例「辰土为子女星此运可生子女」——依 analyze 所传之大运，
        //   此处 analyze(…, null) 无大运故无此节；带大运之断言见 YunBoAnLiTest「云博案例锚点续五」）
        val cangHead = "；局中本气无食伤之字——四土（辰戌丑未）所藏之食伤亦代表子女星（第十一章四节 坤 辛亥 乙未 甲寅 辛未「局中无火，未土之中藏火亦代表子女星」）"
        val cangK = "月支未（藏干丁——伤官；忌神；地支主内——内部环境；受制2次；季令处休之地）、时支未（藏干丁——伤官；忌神；地支主内——内部环境；受制1次；季令处休之地）"
        val cangNone = "藏干亦无" // 上例日支寅所藏之丙（食神）——非四土所藏，不列（师独举未土，收窄后与师合）
        assertEquals(
            head + "男命：子——食神为子：局中无；女——伤官为女：局中无" + cangHead +
                "：子——食神为子：藏干亦无；女——伤官为女：月支戌（藏干丁——伤官；忌神；地支主内——内部环境；受制2次；季令处休之地）" + tail,
            rg("戊辰", "壬戌", "甲辰", "甲子", g = Gender.MALE).liuQinNotes[5],
        )
        // 本例——女命：伤官为子取未所藏之丁（月支未、时支未），食神为女——藏干亦无；「局中无火」之本气读（局中无）仍在
        assertEquals(head + "女命：子——伤官为子：局中无；女——食神为女：局中无" + cangHead + "：子——伤官为子：" + cangK + "；女——食神为女：" + cangNone + tail, rg("辛亥", "乙未", "甲寅", "辛未", g = Gender.FEMALE).liuQinNotes[5])
        // 同盘男命读数：子——食神为子——藏干亦无；女——伤官为女取藏干之丁；未传乾坤——两读并列
        assertEquals(head + "男命：子——食神为子：局中无；女——伤官为女：局中无" + cangHead + "：子——食神为子：" + cangNone + "；女——伤官为女：" + cangK + tail, rg("辛亥", "乙未", "甲寅", "辛未", g = Gender.MALE).liuQinNotes[5])
        assertTrue(
            "${rg("辛亥", "乙未", "甲寅", "辛未", g = null).liuQinNotes[5]}",
            rg("辛亥", "乙未", "甲寅", "辛未", g = null).liuQinNotes[5].contains(
                cangHead + "：男命：子——食神为子：" + cangNone + "；女——伤官为女：" + cangK + "；女命：子——伤官为子：" + cangK + "；女——食神为女：" + cangNone + tail,
            ),
        )
        // 四、生女例 上集镇王某（坤）辛亥 庚寅 丁卯 辛亥「局中无子女星」——本气无食伤，而月支寅所藏之戊（伤官）非四土所藏、不列：无大运（analyze 传 null）则无此节
        assertTrue(!rg("辛亥", "庚寅", "丁卯", "辛亥", g = Gender.FEMALE).liuQinNotes[5].contains("局中本气无食伤之字"))
        // 本气有食伤者藏干不列（第四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子——本气有时干丙伤官；第四节·一 子女贤孝例 坤 戊寅 庚申 癸未 甲寅——本气有伤官）
        assertTrue(!rg("辛亥", "戊戌", "乙酉", "丙子", g = Gender.MALE).liuQinNotes[5].contains("局中本气无食伤之字")) // 通用句本有「藏干不计」四字，故以新增一节之首句判之
        assertTrue(!rg("戊寅", "庚申", "癸未", "甲寅", g = Gender.FEMALE).liuQinNotes[5].contains("局中本气无食伤之字"))
        // 未传乾坤——两读并列
        assertEquals(
            head + "乾坤未定——男命：子——食神为子：局中无；女——伤官为女：" + zi + "；女命：子——伤官为子：" + zi + "；女——食神为女：局中无" + tail,
            rg("戊寅", "庚申", "癸未", "甲寅", g = null).liuQinNotes[5],
        )
        assertEquals(6, rg("戊寅", "庚申", "癸未", "甲寅", g = Gender.FEMALE).liuQinNotes.size)
    }

    @Test
    fun `第十二章 官星取法 官运工作官灾牢狱皆看官星的喜忌受伤与受生的程度 列官星之字与为用为忌得失 官司牢狱几种情况照录 吉凶不判`() {
        // 第十二章·官运、工作（明文，2027-01-02 开讲）：「在八字命理中，官运，工作，官灾，牢狱等，都是看官星的喜忌，受伤与受生的程度。」——
        //   官星（正官、七杀）之字同六亲星之例列其为用为忌（依格局）、内外、得失（受制、得生）、季令；「出现官司的几种情况」「出现牢狱的几种情况」照录；
        //   官运、工作之吉凶与官灾、诉讼、牢狱——应否、轻重、应期不判。guanXingNotes 三行：首行明文总说，次行官星之字，三行官星之干之根
        //   （2027-01-02 第十二章 北京林某 丁未 辛亥 庚寅 己卯「丁火生下有强根，必为高官」到后增——通根身库〔第六章·9〕／坐下有根／虚浮无根；为官之高低不判）。
        val head =
            "官星取法（第十二章·官运、工作——明文）：「在八字命理中，官运，工作，官灾，牢狱等，都是看官星的喜忌，受伤与受生的程度。官星为用不受制，官星旺或旺而逢生，" +
                "或官星为忌不受生，官星弱或弱而受制，表示其对应的人。在官方面越吉。反之，如果命局表现为官星为用却受制，或受制越重，或官星为忌，受生越大，总之它发挥的坏作用越大，" +
                "其对应的人在官方面越凶。凶的轻表现为官灾，如受官方处罚，官司诉讼等。」「凶的重为牢狱之灾，当应何灾，须视命局组合而定。」" +
                "出现官司的几种情况：「官司用神弱，为忌神旺，易出官司诉讼。」「官在局中起坏作用，但力微，易出诉讼。」" +
                "出现牢狱的几种情况：「身弱官杀旺克身。」「身旺用官，官星受伤重。」" +
                "——以天干＋地支本气计（藏干不计），列官星（正官、七杀）之字其为用神、忌神（依格局）、在天干主外抑在地支主内、在局中之得失（受制、得生）与季令之地；" +
                "官运、工作之吉凶与官灾、诉讼、牢狱——应否、轻重、应期不判（「受制越重」「受生越大」与旺、弱之衡未授；「官司用神弱，为忌神旺」所指待师示）"
        fun rg(vararg names: String) = YunBoCalculator.analyze(chart(*names), null)
        // 身弱格——官为忌神（第十二章 高官例 光绪皇帝 辛未 丙申 丁亥 壬寅；＝第十章四节十一·3 之例 同盘重出）
        val gx = rg("辛未", "丙申", "丁亥", "壬寅")
        assertEquals(
            listOf(
                head,
                "官星——正官：日支亥（忌神；地支主内——内部环境；受制1次、得生1次；季令处相之地）、时干壬（忌神；天干主外——外部环境；泄于坐下时支寅、与日干丁相合（互绊）、克日干丁；季令处相之地）；七杀（偏官）：局中无",
                "官星之干之根——时干壬：虚浮无根（坐下寅不比不生）",
            ),
            gx.guanXingNotes,
        )
        // 身旺格——官为用神（第十一章四节·六 无子例 续例 绥凌梁某 甲寅 丁卯 己酉 庚午）：月支卯空亡、受制一次——括注同例
        assertEquals(
            "官星——正官：年干甲（用神；天干主外——外部环境；泄于月干丁；季令处旺之地）、年支寅（用神；地支主内——内部环境；不受制、不得生；季令处旺之地）；" +
                "七杀（偏官）：月支卯（用神；地支主内——内部环境；空亡（等于没有，分析旺衰时不予考虑）、受制1次；季令处旺之地）",
            rg("甲寅", "丁卯", "己酉", "庚午").guanXingNotes[1],
        )
        // 从弱格——官杀为用神（第十一章四节·三 生男例 乾 辛亥 戊戌 乙酉 丙子）
        assertEquals(
            "官星——正官：局中无；七杀（偏官）：年干辛（用神；天干主外——外部环境；泄于坐下年支亥、得月干戊之生；季令处相之地）、日支酉（用神；地支主内——内部环境；受制1次；季令处相之地）",
            rg("辛亥", "戊戌", "乙酉", "丙子").guanXingNotes[1],
        )
        // 官杀皆不现（第十一章四节·六 无子例 藤州市王某 甲辰 戊辰 丙申 甲午——身旺格）
        assertEquals("官星——正官：局中无；七杀（偏官）：局中无", rg("甲辰", "戊辰", "丙申", "甲午").guanXingNotes[1])
        // 三行——官星之干之根（第十二章 北京林某 丁未 辛亥 庚寅 己卯「丁火生下有强根，必为高官」——年干丁坐未，通根身库；＝第十章一例一 高官林某／十章三节七例 林彪元帅 同盘重出）：
        //   通根身库（第六章·9「丙戌、丁未、壬辰、癸丑为天干通根身库，其力量大于通根」）／坐下有根／虚浮无根；干之根落空亡者不计。为官之高低不判
        val lin = rg("丁未", "辛亥", "庚寅", "己卯")
        assertEquals(head, lin.guanXingNotes[0])
        assertEquals("官星——正官：年干丁（用神；天干主外——外部环境；泄于坐下年支未、克月干辛；季令处死之地）；七杀（偏官）：局中无", lin.guanXingNotes[1]) // 从弱格——官为用神
        assertEquals(
            "官星之干之根——年干丁：通根身库（丁未）（第六章·9「丙戌、丁未、壬辰、癸丑为天干通根身库，其力量大于通根」；第十二章 北京林某 丁未 辛亥 庚寅 己卯「丁火生下有强根，必为高官」——为官之高低不判）",
            lin.guanXingNotes[2],
        )
        assertEquals(3, lin.guanXingNotes.size)
        assertEquals("官星之干之根——年干甲：坐下有根（寅）", rg("甲寅", "丁卯", "己酉", "庚午").guanXingNotes[2])
        assertEquals("官星之干之根——年干辛：虚浮无根（坐下亥不比不生）", rg("辛亥", "戊戌", "乙酉", "丙子").guanXingNotes[2])
        assertEquals("官星之干之根——局中无官星之干", rg("甲辰", "戊辰", "丙申", "甲午").guanXingNotes[2])
    }
}
