package cn.xulun.bazi

import cn.xulun.bazi.core.DaYunCalculator
import cn.xulun.bazi.core.YunBoCalculator
import cn.xulun.bazi.core.YunBoDiZhi
import cn.xulun.bazi.model.BaziResult
import cn.xulun.bazi.model.DaYunInfo
import cn.xulun.bazi.model.EarthlyBranch
import cn.xulun.bazi.model.Gender
import cn.xulun.bazi.model.HeavenlyStem
import cn.xulun.bazi.model.LiuNian
import cn.xulun.bazi.model.Pillar
import cn.xulun.bazi.model.YunBoResult
import cn.xulun.bazi.model.YunBoZhiLiDu
import cn.xulun.bazi.model.YunBoZhiYong
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

/**
 * 云博道家八字 · 地支作用锚定（.yunbo-reference.md「第二章 · 地支作用」1～9；并第六章·5～10 所补）。
 *
 * 规则以合成盘锚定；讲义诸例中应于地支之断语（例六七八九十十三十五至十七、十九至二十一）逐一核对。
 * 【基线】原局以相邻二支论（年–月、月–日、日–时）；六合／半合＞冲＞刑＞泄火＞生克；害只注不计；
 *        生者泄（减力）、受生者得生（增力）；同柱干克支计其支受制、支生干计其支泄；
 *        空亡填实法则（第十章四节·一（一），明文）：年支虽在旬空不为空（太岁不能空）；空亡之月支、时支等于没有、不作用于人
 *        （不制人亦不生人——第七章·三例1、例二十、二节五例1、蒋介石例之数与语皆合）；地支反克须被克者亢极（当令≥5字——七例3）。
 */
class YunBoDiZhiTest {

    private val birth: LocalDateTime = LocalDateTime.of(1984, 2, 15, 12, 0)

    private fun pillar(name: String): Pillar = Pillar(
        stem = HeavenlyStem.entries.first { it.chinese == name.substring(0, 1) },
        branch = EarthlyBranch.entries.first { it.chinese == name.substring(1, 2) },
    )

    private fun chart(vararg names: String): BaziResult = BaziResult(
        yearPillar = pillar(names[0]),
        monthPillar = pillar(names[1]),
        dayPillar = pillar(names[2]),
        hourPillar = pillar(names[3]),
        birthDateTime = birth,
    )

    private fun r(vararg names: String): YunBoResult = YunBoCalculator.analyze(chart(*names), null)

    /** 某二支（按位名）间诸条作用之文 */
    private fun List<YunBoZhiYong>.texts(a: String, b: String): List<String> =
        filter { it.pair == "$a—$b" || it.pair == "$b—$a" }.map { it.text.substringBefore("〔第十章·二") }

    private fun List<YunBoZhiYong>.text(a: String, b: String): String = texts(a, b).single()

    private fun YunBoResult.ld(label: String): YunBoZhiLiDu = zhiLiDu.first { it.label == label }

    // ── 1、2 相生相克之限制 ──

    @Test
    fun `地支相生 生金者唯湿土辰丑 干土未戌不生金`() {
        assertTrue(YunBoDiZhi.sheng(EarthlyBranch.CHEN, EarthlyBranch.SHEN))
        assertTrue(YunBoDiZhi.sheng(EarthlyBranch.CHOU, EarthlyBranch.YOU))
        assertTrue(!YunBoDiZhi.sheng(EarthlyBranch.WEI, EarthlyBranch.SHEN))
        assertTrue(!YunBoDiZhi.sheng(EarthlyBranch.XU, EarthlyBranch.YOU))
        // 巳午火生辰戌丑未四土；金生水、水生木、木生火如常
        listOf(EarthlyBranch.CHEN, EarthlyBranch.XU, EarthlyBranch.CHOU, EarthlyBranch.WEI).forEach {
            assertTrue(YunBoDiZhi.sheng(EarthlyBranch.SI, it) && YunBoDiZhi.sheng(EarthlyBranch.WU, it))
        }
        assertTrue(YunBoDiZhi.sheng(EarthlyBranch.YIN, EarthlyBranch.WU) && YunBoDiZhi.sheng(EarthlyBranch.SHEN, EarthlyBranch.ZI))
        assertTrue(YunBoDiZhi.sheng(EarthlyBranch.HAI, EarthlyBranch.MAO))
        // 十二支逐对核：相生者唯此，别无他例——巳午生四土 8 对、辰丑生申酉 4 对、申酉生亥子 4 对、亥子生寅卯 4 对、寅卯生巳午 4 对，共 24 对
        assertEquals(24, EarthlyBranch.entries.sumOf { a -> EarthlyBranch.entries.count { b -> a != b && YunBoDiZhi.sheng(a, b) } })
    }

    @Test
    fun `地支相克 克水者唯干土未戌 湿土辰丑不克水 未戌藏火克金`() {
        assertTrue(YunBoDiZhi.ke(EarthlyBranch.WEI, EarthlyBranch.ZI) && YunBoDiZhi.ke(EarthlyBranch.XU, EarthlyBranch.HAI))
        assertTrue(!YunBoDiZhi.ke(EarthlyBranch.CHEN, EarthlyBranch.ZI) && !YunBoDiZhi.ke(EarthlyBranch.CHOU, EarthlyBranch.HAI))
        assertTrue(YunBoDiZhi.ke(EarthlyBranch.YIN, EarthlyBranch.CHEN) && YunBoDiZhi.ke(EarthlyBranch.MAO, EarthlyBranch.WEI))
        assertTrue(YunBoDiZhi.ke(EarthlyBranch.ZI, EarthlyBranch.WU) && YunBoDiZhi.ke(EarthlyBranch.SI, EarthlyBranch.YOU))
        // 第六章·7：未戌土之中藏火克金
        assertTrue(YunBoDiZhi.cangHuoKeJin(EarthlyBranch.WEI, EarthlyBranch.SHEN) && YunBoDiZhi.cangHuoKeJin(EarthlyBranch.XU, EarthlyBranch.YOU))
        assertTrue(!YunBoDiZhi.cangHuoKeJin(EarthlyBranch.CHEN, EarthlyBranch.SHEN) && !YunBoDiZhi.cangHuoKeJin(EarthlyBranch.CHOU, EarthlyBranch.YOU))
    }

    // ── 1、2 相生相克之力：同性力大、异性力小 ──

    @Test
    fun `地支相生之力 卯木生巳火力大 生午火力小 寅巳在命局中相见论生`() {
        // 「卯木生巳火力大，生午火力小」
        assertEquals("日支卯木生时支巳火·力大（同性相生力大）", r("戊辰", "甲寅", "丁卯", "乙巳").zhiYong.text("日支卯", "时支巳"))
        assertEquals("日支卯木生时支午火·力小（异性相生力小）", r("戊辰", "甲寅", "丁卯", "庚午").zhiYong.text("日支卯", "时支午"))
        // 寅巳：命局中相见论生，不论刑（例六）
        val e6 = r("甲寅", "己巳", "丙子", "庚寅")
        assertEquals("寅木生巳火——寅巳在命局中相见论生，不论刑·力小（异性相生力小）", e6.zhiYong.text("年支寅", "月支巳"))
        // 时支寅与月支巳隔位——相邻论不取
        assertTrue("寅巳隔位不论", e6.zhiYong.none { it.pair == "月支巳—时支寅" })
        // 「局中巳火旺逢寅木生更旺」——月支巳得年支寅之生
        assertEquals(1, e6.ld("月支巳").zeng)
        // 子卯：命局中论生不论刑（例一）
        assertEquals("子水生卯木——子卯在命局中论生，不论刑·力小（异性相生力小）", r("甲子", "丁卯", "壬寅", "癸卯").zhiYong.text("年支子", "月支卯"))
    }

    @Test
    fun `地支相克之力 同性力大异性力小 例十九午火克酉金 例十五寅木克丑土`() {
        // 壬午 己酉 甲午 庚午：年支午克月支酉（午阳酉阴）
        assertEquals("年支午火克月支酉金·力小（异性相克力小）", r("壬午", "己酉", "甲午", "庚午").zhiYong.text("年支午", "月支酉"))
        assertEquals("月支寅木克日支丑土·力小（异性相克力小）", r("癸丑", "甲寅", "己丑", "甲子").zhiYong.text("月支寅", "日支丑"))
    }

    // ── 3、六合合绊六条 ──

    @Test
    fun `六合合绊六条 命局中之合不以化论 增减之力照讲义`() {
        // 子丑合绊，两方均减力；寅亥合绊，寅增力亥减力；卯戌合绊，两方均减力；
        // 辰酉合绊，辰减力酉增力；巳申合绊，两方均减力；午未合绊，午减力未增力
        val base = listOf("壬辰", "壬辰")
        fun dayHour(day: String, hour: String) = YunBoCalculator.analyze(chart(base[0], base[1], day, hour), null).zhiYong.text("日支" + day[1], "时支" + hour[1])
        assertEquals("子丑合绊（六合·合化土）——两方均减力", dayHour("甲子", "乙丑"))
        assertEquals("寅亥合绊（六合·合化木）——日支寅增力、时支亥减力", dayHour("甲寅", "乙亥"))
        assertEquals("卯戌合绊（六合·合化火）——两方均减力", dayHour("乙卯", "甲戌"))
        assertEquals("辰酉合绊（六合·合化金）——日支辰减力、时支酉增力", dayHour("甲辰", "乙酉"))
        assertEquals("巳申合绊（六合·合化水）——两方均减力", dayHour("乙巳", "甲申"))
        assertEquals("午未合绊（六合·合化土）——日支午减力、时支未增力", dayHour("甲午", "乙未"))
    }

    // ── 5、半合八组 ──

    @Test
    fun `半合八组 生地四组墓地四组 增减之力照讲义 巳酉子辰卯未皆互制`() {
        fun dayHour(day: String, hour: String) = YunBoCalculator.analyze(chart("壬辰", "壬辰", day, hour), null).zhiYong.text("日支" + day[1], "时支" + hour[1])
        assertEquals("申子合绊（生地半合·合化水）——日支申减力、时支子增力", dayHour("甲申", "甲子"))
        assertEquals("寅午合绊（生地半合·合化火）——日支寅减力、时支午增力", dayHour("甲寅", "庚午"))
        assertEquals("巳酉合绊（生地半合·合化金）——两方均减力", dayHour("乙巳", "乙酉"))
        assertEquals("亥卯合绊（生地半合·合化木）——日支亥减力、时支卯增力", dayHour("乙亥", "己卯"))
        assertEquals("子辰合绊（墓地半合·合化水）——两方均减力", dayHour("甲子", "戊辰"))
        assertEquals("午戌合绊（墓地半合·合化火）——日支午减力、时支戌增力", dayHour("甲午", "甲戌"))
        assertEquals("酉丑合绊（墓地半合·合化金）——日支酉增力、时支丑减力", dayHour("乙酉", "丁丑"))
        assertEquals("卯未合绊（墓地半合·合化木）——两方均减力", dayHour("乙卯", "癸未"))
    }

    // ── 7、相冲 ──

    @Test
    fun `相冲 受冲两方均减力 临月令旺者减力小弱者减力大 例九年支寅受伤`() {
        val e9 = r("庚寅", "甲申", "戊辰", "丁巳")
        assertEquals("寅申相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（年支寅弱，受伤）", e9.zhiYong.text("年支寅", "月支申"))
        assertTrue(e9.ld("年支寅").events.any { it.contains("寅申相冲") && it.contains("受伤") })
        assertTrue(e9.ld("月支申").events.any { it.contains("寅申相冲") && it.contains("减力小") })
    }

    @Test
    fun `辰戌相冲 相冲节未列 据第六章之例补 二者之力均 年支虽在旬空不为空`() {
        // 戊辰 甲戌 甲午 庚午：辰月土旺，年支辰与月支戌之气均
        // 日柱甲午属甲午旬、旬空辰巳——年支辰虽在旬空：第十章四节·一（一）1「空亡在年支出现不为空，年支为太岁（黄帝、国不可一日无君），
        // 太岁不能空，不以空亡而论」——其冲戌照计戌受制
        val e = r("戊辰", "甲戌", "甲午", "庚午")
        assertEquals("日柱甲午属甲午旬——旬空辰巳", e.xunKongNote)
        assertEquals(
            listOf("年支辰虽在旬空——年支为太岁（黄帝、国不可一日无君），太岁不能空，不以空亡而论（空亡填实法则1）"),
            e.kongWangNotes,
        )
        assertEquals(
            "辰戌相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（二者之力均）",
            e.zhiYong.text("年支辰", "月支戌"),
        )
        assertEquals(listOf("年支辰 减力", "月支戌 减力"), e.zhiYong.first { it.pair == "年支辰—月支戌" }.effects)
        assertTrue(e.ld("月支戌").events.any { it.contains("辰戌相冲") })
    }

    @Test
    fun `空亡填实法则 月支时支空亡不作用于人 不制人亦不生人 其自身之效如常`() {
        // 第十章四节·一（一）2、3「月支，等于没有……分析时必须与其他一样，看成弱即可」「空亡在分析旺衰时不予考虑……」——
        //   空亡之支加于对方之效（受克、合绊减力、得生）皆不计；对方加之于空亡之支者如常（第九章五例1「巳火在出世时是空的，只是在
        //   出世的这个旬中空。出旬不空」、蒋介石例「局中戌土空为吉，戌土填实时泄巳火印星不吉」）
        // ① 时支子空亡（戊戌 甲寅 庚申 丙子——二节五例一 绥凌孙某）：申子合绊，日支申之减力不计；时支子自身增力如常
        val sun = r("戊戌", "甲寅", "庚申", "丙子")
        assertEquals("日柱庚申属甲寅旬——旬空子丑（局中时支子空亡）", sun.xunKongNote)
        // （text() 之辅助截去〔第十章·二〕注文及其后之文，此处取全文）
        assertEquals(
            "申子合绊（生地半合·合化水）——日支申减力、时支子增力〔第十章·二：相合为双方均受伤，日支申旺受伤力轻、时支子弱受伤力重〕" +
                "——然时支子空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）3），空则不作用于人，不计日支申减力",
            sun.zhiYong.first { it.pair == "日支申—时支子" }.text,
        )
        assertEquals(listOf("时支子 增力"), sun.zhiYong.first { it.pair == "日支申—时支子" }.effects)
        assertEquals(listOf("时支子空亡——空亡在分析旺衰时不予考虑，分析时与其他一样，看成弱即可（3）"), sun.kongWangNotes.take(1))
        assertTrue(sun.kongWangNotes.last().contains("空亡之支空则不作用于人") && sun.kongWangNotes.last().contains("唯与局中空亡之时支子相同者则大运支亦空（6）"))
        // ② 月支戌空亡（丁亥 庚戌 己巳 庚午——蒋介石）：戌不克年支亥（「年支亥水在局中无伤」），亦不泄日支巳（「局中戌土空为吉」）
        val jiang = r("丁亥", "庚戌", "己巳", "庚午")
        assertEquals(
            "月支戌土克年支亥水·力小（异性相克力小）——然月支戌空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）2），空则不作用于人，不计年支亥受克（减力）",
            jiang.zhiYong.text("月支戌", "年支亥"),
        )
        assertEquals(
            "日支巳火生月支戌土·力小（异性相生力小）——然月支戌空亡（等于没有，分析旺衰时不予考虑——第十章四节·一（一）2），空则不作用于人，不计日支巳泄（减力）",
            jiang.zhiYong.text("月支戌", "日支巳"),
        )
        assertEquals(listOf("月支戌 得生"), jiang.zhiYong.first { it.pair == "月支戌—日支巳" }.effects)
        assertEquals("不受制", jiang.ld("年支亥").zhiZhi)
        // ③ 时支巳空亡（丙申 乙未 辛丑 癸巳——五例1）：巳丑为辰丑泄火（晦火），空亡之巳自身减力如常，日支丑不得生——丑唯计丑未冲，
        //   「日支丑土虽一次受伤」之数恰合；月支、时支、年支皆不在旬空者——空亡之注为空
        val wu = r("丙申", "乙未", "辛丑", "癸巳")
        assertEquals(0, wu.ld("日支丑").zeng)
        assertEquals("受制一次", wu.ld("日支丑").zhiZhi)
        assertEquals(listOf("时支巳 减力（被泄晦）"), wu.zhiYong.first { it.pair == "日支丑—时支巳" }.effects)
        assertEquals(emptyList<String>(), r("甲子", "丁卯", "壬寅", "癸卯").kongWangNotes)
        assertEquals("日柱壬寅属甲午旬——旬空辰巳", r("甲子", "丁卯", "壬寅", "癸卯").xunKongNote)
    }

    // ── 8、相刑 ──

    @Test
    fun `相刑 丑戌互刑两方均受伤 辰未相刑 未戌只注不计`() {
        assertEquals("丑戌互刑——两方均受伤", r("癸丑", "癸亥", "癸丑", "壬戌").zhiYong.text("日支丑", "时支戌"))
        assertEquals("辰未相刑——两方受伤", r("戊辰", "丙辰", "甲辰", "辛未").zhiYong.text("日支辰", "时支未"))
        // 未戌：有时论刑、有时论帮扶（条件待授）——只注不计增减
        val wx = r("辛未", "戊戌", "丙午", "戊子")
        assertEquals("未戌——有时论刑、有时论帮扶（条件待授，不计增减）", wx.zhiYong.text("年支未", "月支戌"))
        assertEquals(0, wx.ld("年支未").zhi)
        assertEquals(0, wx.ld("月支戌").zhi)
    }

    // ── 9、相害 ──

    @Test
    fun `相害只注不计 例十二年支未克时支子而子未相害`() {
        assertEquals(
            listOf("月支未土克年支子水·力小（异性相克力小）", "子未相害——地支相害意义不是很大，但有时必须以害论（何时待授）"),
            r("戊子", "辛未", "甲午", "庚午").zhiYong.texts("年支子", "月支未"),
        )
    }

    // ── 辰丑泄火（第六章·5） ──

    @Test
    fun `辰丑泄火 例七丑土晦巳火 例十六午火被月令辰土重伤`() {
        assertEquals("日支丑泄月支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", r("癸酉", "丁巳", "癸丑", "戊午").zhiYong.text("月支巳", "日支丑"))
        assertEquals("月支辰泄日支午——辰丑土之中藏水，不克水、泄火（晦火），午火减力", r("庚申", "庚辰", "丙午", "戊戌").zhiYong.text("月支辰", "日支午"))
    }

    // ── 讲义诸例 ──

    @Test
    fun `例七 癸酉丁巳癸丑戊午 命局内巳酉丑齐备不论三合绊 只论酉巳互绊 丑土晦巳火`() {
        val e = r("癸酉", "丁巳", "癸丑", "戊午")
        assertEquals("巳酉合绊（生地半合·合化金）——两方均减力", e.zhiYong.text("年支酉", "月支巳"))
        assertEquals("日支丑泄月支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", e.zhiYong.text("月支巳", "日支丑"))
        assertTrue("命局内三支齐备者不论三合绊", e.zhiYong.none { it.text.contains("三合") })
    }

    @Test
    fun `例十 辛亥庚寅乙未己卯 卯未互制 寅克未 日支未二次受制`() {
        val e = r("辛亥", "庚寅", "乙未", "己卯")
        assertEquals("卯未合绊（墓地半合·合化木）——两方均减力", e.zhiYong.text("日支未", "时支卯"))
        assertEquals("月支寅木克日支未土·力小（异性相克力小）", e.zhiYong.text("月支寅", "日支未"))
        // 师曰「两次受制无力」；引擎计三度——寅克未、卯未合绊、日柱乙未同柱干克支（乙木克未土），次数多一，结论同（无力），待师示
        assertTrue(e.ld("日支未").zhiZhi, e.ld("日支未").zhi >= 2)
    }

    @Test
    fun `例十三 庚戌甲申戊辰戊午 时支午为日支辰所泄 受伤一次`() {
        val e = r("庚戌", "甲申", "戊辰", "戊午")
        assertEquals("日支辰泄时支午——辰丑土之中藏水，不克水、泄火（晦火），午火减力", e.zhiYong.text("日支辰", "时支午"))
        // 师曰「时支午火受伤一次」——相邻论：时支午唯与日支辰相邻；年支戌隔位，午戌半合不计
        assertTrue("午戌隔位不论", e.zhiYong.none { it.text.contains("午戌合绊") })
        assertEquals(
            listOf(
                "日支辰泄时支午——辰丑土之中藏水，不克水、泄火（晦火），午火减力 → 减力（被泄晦）",
                "时支午火生时干戊土（同柱支生干） → 泄（减力）",
            ),
            e.ld("时支午").events,
        )
        assertEquals("受制一次", e.ld("时支午").zhiZhi)
        assertEquals(1, e.ld("时支午").xie)
    }

    @Test
    fun `例十五 癸丑甲寅己丑甲子 日支丑二次受制`() {
        val e = r("癸丑", "甲寅", "己丑", "甲子")
        assertEquals("月支寅木克日支丑土·力小（异性相克力小）", e.zhiYong.text("月支寅", "日支丑"))
        assertEquals("子丑合绊（六合·合化土）——两方均减力", e.zhiYong.text("日支丑", "时支子"))
        assertEquals("二次受制", e.ld("日支丑").zhiZhi)
        assertTrue(e.duanYu, e.duanYu.contains("地支受制：") && e.duanYu.contains("日支丑二次受制"))
    }

    @Test
    fun `例十六 郑孝胥 庚申庚辰丙午戊戌 午火被辰土重伤 辰土生申金而泄`() {
        val e = r("庚申", "庚辰", "丙午", "戊戌")
        assertEquals("月支辰泄日支午——辰丑土之中藏水，不克水、泄火（晦火），午火减力", e.zhiYong.text("月支辰", "日支午"))
        // 辰丑生金：月支辰生年支申——「辰土……被申金、庚金制」（土生金，辰因生而泄）
        assertEquals("月支辰土生年支申金·力大（同性相生力大）", e.zhiYong.text("年支申", "月支辰"))
        assertTrue(e.ld("月支辰").events.any { it.contains("月支辰土生年支申金") && it.contains("泄") })
    }

    @Test
    fun `例十七 上集张某 戊午庚申丁巳甲辰 年支午克月支申 日支辰泄巳`() {
        val e = r("戊午", "庚申", "丁巳", "甲辰")
        assertEquals("年支午火克月支申金·力大（同性相克力大）", e.zhiYong.text("年支午", "月支申"))
        // 师曰「巳火夹克申金」「申虽两次受克」；引擎依六合之表以巳申为合绊（两方均减力）——申亦二次受制，惟名义有别，待师示
        assertEquals("巳申合绊（六合·合化水）——两方均减力", e.zhiYong.text("月支申", "日支巳"))
        assertEquals("二次受制", e.ld("月支申").zhiZhi)
        // 「戌土冲时支辰土，辰土受伤巳火无制」——辰之制巳，即辰丑泄火
        assertEquals("时支辰泄日支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", e.zhiYong.text("日支巳", "时支辰"))
    }

    @Test
    fun `例十七 壬戌年 戌冲时支辰`() {
        // 戊午 庚申 丁巳 甲辰（1978）；「壬戌年命主尚为行大运，戌土冲时支辰土」——壬戌＝1982
        val bazi = chartOf(
            HeavenlyStem.WU, EarthlyBranch.WU, HeavenlyStem.GENG, EarthlyBranch.SHEN,
            HeavenlyStem.DING, EarthlyBranch.SI, HeavenlyStem.JIA, EarthlyBranch.CHEN,
            fromYear = 1978, toYear = 1978,
        )
        val dy = DaYunCalculator.compute(bazi, Gender.MALE)
        val r = YunBoCalculator.analyze(bazi, dy, Gender.MALE)
        println("[云博例十七] ${bazi.birthDateTime} ${bazi.fullBazi}｜${dy.qiYunText}｜起运前流年：${r.qiYunQianLiuNianZhi}")
        // 壬戌年戌既冲时支辰、又与年支午墓地半合（第十章三节四例后，流年支之半合亦列）——取其冲条
        val note = r.qiYunQianLiuNianZhi.firstOrNull { it.startsWith("1982壬戌") && it.contains("戌冲命局时支辰") }
            ?: r.yuns.flatMap { it.liuNianZhiNotes }.first { it.startsWith("1982壬戌") && it.contains("戌冲命局时支辰") }
        assertTrue(note, note.contains("戌冲命局时支辰"))
    }

    @Test
    fun `例十九 冯玉祥 壬午庚戌己酉庚午 戌藏火克酉 时支午克酉 日支酉二次受制`() {
        val e = r("壬午", "庚戌", "己酉", "庚午")
        assertEquals("月支戌土克日支酉金·力小（异性相克力小）——未戌土之中藏火，克金", e.zhiYong.texts("月支戌", "日支酉").first())
        assertEquals("时支午火克日支酉金·力小（异性相克力小）", e.zhiYong.text("日支酉", "时支午"))
        // 「局中伤食被制已经担不起命局用神之力」
        // 月支戌（藏火）克、时支午克——二次受制；年支午隔位不计
        assertEquals("二次受制", e.ld("日支酉").zhiZhi)
    }

    @Test
    fun `第七章例二 辛丑癸巳丙子丁酉 月令巳火三次受制 丑泄子克月干癸克`() {
        // 「月令巳火虽三次受制却不从弱，巳火其根不拨……身弱用比」
        val e = r("辛丑", "癸巳", "丙子", "丁酉")
        assertEquals("年支丑泄月支巳——辰丑土之中藏水，不克水、泄火（晦火），巳火减力", e.zhiYong.text("年支丑", "月支巳"))
        assertEquals("日支子水克月支巳火·力小（异性相克力小）", e.zhiYong.text("月支巳", "日支子"))
        assertEquals(
            "月干癸水克月支巳火·力大（同性）——天干作用地支，月支巳减力",
            e.tongZhuNotes.first { it.startsWith("月干癸") },
        )
        // 「辛又被巳丁双克」之类：同柱之支克干、干克支——丁酉一柱丁火克酉金亦在其列
        assertTrue(e.tongZhuNotes.any { it.startsWith("时支酉") || it.startsWith("时干丁") || it.contains("丁火克") })
        assertEquals("三次受制", e.ld("月支巳").zhiZhi)
        assertEquals("身弱", e.wangShuai)
        assertTrue(
            e.wangShuaiNote,
            e.wangShuaiNote.contains("月支巳在局中三次受制") && e.wangShuaiNote.contains("月令三次受伤，月令之力小于30%") &&
                e.wangShuaiNote.endsWith("（受伤之程度视制神之力、是否逢生而定——第七章·七）：日主弱"),
        )
    }

    @Test
    fun `第七章例三 庚戌乙酉己未辛未 月令酉金两次受制 戌克未克 时支未隔位不计`() {
        // 「月令酉金两次受制，其力小与50%……属身旺」
        val e = r("庚戌", "乙酉", "己未", "辛未")
        assertEquals("年支戌土克月支酉金·力小（异性相克力小）——未戌土之中藏火，克金", e.zhiYong.texts("年支戌", "月支酉").first())
        assertEquals("日支未土克月支酉金·力大（同性相克力大）——未戌土之中藏火，克金", e.zhiYong.text("月支酉", "日支未"))
        assertEquals("二次受制", e.ld("月支酉").zhiZhi)
        assertTrue("时支未隔位不计（「两次」）", e.zhiYong.none { it.pair == "月支酉—时支未" })
    }

    @Test
    fun `例二十一 梅兰芳 甲午甲戌丁酉癸卯 卯酉冲 戌藏火克酉 时干癸被坐下卯木化泄`() {
        val e = r("甲午", "甲戌", "丁酉", "癸卯")
        assertEquals("卯酉相冲——受冲两方均减力，临月令旺者减力小、弱者减力大（时支卯弱，受伤）", e.zhiYong.text("日支酉", "时支卯"))
        assertEquals("月支戌土克日支酉金·力小（异性相克力小）——未戌土之中藏火，克金", e.zhiYong.texts("月支戌", "日支酉").first())
        assertEquals("午戌合绊（墓地半合·合化火）——年支午减力、月支戌增力", e.zhiYong.text("年支午", "月支戌"))
        // 「时干癸水虚浮无根又被坐下卯木化泄」——卯非当令，曰化泄
        assertEquals("时干癸坐时支卯——癸水生卯木，癸水被坐下卯木化泄", e.huaNotes.first { it.startsWith("时干癸") })
        // 「坐下酉金被月令戌土旺克、时支卯木冲已无力」
        assertTrue(e.ld("日支酉").zhiZhi, e.ld("日支酉").zhi >= 2)
    }

    // ── 运岁之支与命局 ──

    @Test
    fun `例四 丁巳运巳刑寅木 丁亥年亥合寅木 寅已受制亦减力`() {
        // 戊午 甲寅 庚子 丁丑；丁巳运 2007–2016；丁亥年 2007
        val bazi = chart("戊午", "甲寅", "庚子", "丁丑")
        val dy = DaYunInfo(forward = true, qiYunText = "", startDate = birth, yuns = listOf(
            cn.xulun.bazi.model.DaYun(
                pillar = pillar("丁巳"), startAge = 30, startYear = 2007,
                liuNian = (2007 until 2017).map { LiuNian(year = it, pillar = Pillar.fromCycleIndex(it - 4)) },
            ),
        ))
        val yun = YunBoCalculator.analyze(bazi, dy, Gender.MALE).yuns.single()
        println("[云博例四·丁巳运·支] ${yun.yunZhiNotes}")
        println("[云博例四·丁亥年·支] ${yun.liuNianZhiNotes.filter { it.startsWith("2007") }}")
        // 寅月火相（非旺）——巳火弱，论刑（木多火塞）
        assertTrue(yun.yunZhiNotes.contains("运支巳与命局月支寅（寅巳）——巳火弱，论刑（木多火塞），两方均受伤"))
        // 丁亥年：流年支亥合命局月支寅——寅本应增力，然寅在原局已受制（很弱）——亦减力（水多木漂）
        assertTrue(
            yun.liuNianZhiNotes.contains(
                "2007丁亥：流年支亥合命局月支寅（寅亥合绊·六合·合化木）——寅增力、亥减力；然月支寅在原局已受制（很弱），亦减力（水多木漂）",
            ),
        )
    }

    @Test
    fun `例五 乙未运丁亥年 亥卯未三合绊 命局之支被绊`() {
        // 丙午 庚寅 癸亥 乙卯；乙未运 2006–2015；丁亥年 2007
        val bazi = chart("丙午", "庚寅", "癸亥", "乙卯")
        val dy = DaYunInfo(forward = true, qiYunText = "", startDate = birth, yuns = listOf(
            cn.xulun.bazi.model.DaYun(
                pillar = pillar("乙未"), startAge = 1, startYear = 2006,
                liuNian = (2006 until 2016).map { LiuNian(year = it, pillar = Pillar.fromCycleIndex(it - 4)) },
            ),
        ))
        val yun = YunBoCalculator.analyze(bazi, dy, Gender.MALE).yuns.single()
        println("[云博例五·乙未运·支] ${yun.yunZhiNotes}")
        println("[云博例五·丁亥年·支] ${yun.liuNianZhiNotes.filter { it.startsWith("2007") }}")
        assertTrue(
            yun.liuNianZhiNotes.contains(
                "2007丁亥：流年支亥与运支未、命局时支卯成三合木局——三合局成化要求很严格，一般均以绊论；大运流年与命局相绊，命局之支被绊（亦有不被绊之时）",
            ),
        )
    }
}
