package cn.xulun.bazi

import cn.xulun.bazi.core.BaziCalculator
import cn.xulun.bazi.core.DaYunCalculator
import cn.xulun.bazi.core.YunBoCalculator
import cn.xulun.bazi.model.EarthlyBranch
import cn.xulun.bazi.model.Gender
import cn.xulun.bazi.model.HeavenlyStem
import cn.xulun.bazi.model.Pillar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * 云博道家八字 · 排盘锚定（.yunbo-reference.md 第三章 推算八字、第四章 排大运及流年）。
 *
 * 以讲义之表逐格核对排盘引擎（BaziCalculator／DaYunCalculator）——排盘为准，方能批断；
 * 惟「子时为日的分界线」一条，讲义与排盘引擎之夜子时口径不同，云博依讲义（YunBoCalculator.ziShiRiJie）。
 */
class YunBoPaiPanTest {

    // ── 第三章 · 第一节 六十花甲子 ──

    @Test
    fun `六十花甲表 六十对不重复 甲子起癸亥止`() {
        // 讲义之表按旬横列：甲子 甲戌 甲申 甲午 甲辰 甲寅／乙丑 乙亥 乙酉 乙未 乙巳 乙卯／……
        val lecture = listOf(
            "甲子 甲戌 甲申 甲午 甲辰 甲寅",
            "乙丑 乙亥 乙酉 乙未 乙巳 乙卯",
            "丙寅 丙子 丙戌 丙申 丙午 丙辰",
            "丁卯 丁丑 丁亥 丁酉 丁未 丁巳",
            "戊辰 戊寅 戊子 戊戌 戊申 戊午",
            "己巳 己卯 己丑 己亥 己酉 己未",
            "庚午 庚辰 庚寅 庚子 庚戌 庚申",
            "辛未 辛巳 辛卯 辛丑 辛亥 辛酉",
            "壬申 壬午 壬辰 壬寅 壬子 壬戌",
            "癸酉 癸未 癸巳 癸卯 癸丑 癸亥",
        )
        val names = lecture.flatMap { it.split(" ") }
        assertEquals(60, names.size)
        assertEquals(60, names.toSet().size)
        assertEquals((0..59).map { Pillar.fromCycleIndex(it).fullName }.toSet(), names.toSet())
        assertEquals("甲子", names.first())
        assertEquals("癸亥", names.last())
        // 行＝天干、列＝旬（甲子旬／甲戌旬／甲申旬／甲午旬／甲辰旬／甲寅旬）
        lecture.forEachIndexed { row, line ->
            line.split(" ").forEachIndexed { col, name ->
                assertEquals("第${row + 1}行第${col + 1}列", name, Pillar.fromCycleIndex(row + 10 * col).fullName)
            }
        }
    }

    // ── 第三章 · 第二节 八字排定 ──

    /** 某年寅月至丑月共十二月，各取该公历月之二十日正午（节皆在每月四日至八日之间，二十日必在节月之内） */
    private fun twelveNoonsOfYear(y: Int): List<Triple<Int, Int, Int>> =
        (2..12).map { Triple(y, it, 20) } + Triple(y + 1, 1, 20)

    @Test
    fun `年上起月表 六十格与排盘引擎相符`() {
        // 甲己之年丙作首，乙庚之岁戊为头，丙辛之年寻庚上，丁壬壬寅顺水流，若问戊癸为何方，甲寅之上好追求
        val table = listOf(
            "甲己" to "丙寅 丁卯 戊辰 己巳 庚午 辛未 壬申 癸酉 甲戌 乙亥 丙子 丁丑",
            "乙庚" to "戊寅 己卯 庚辰 辛巳 壬午 癸未 甲申 乙酉 丙戌 丁亥 戊子 己丑",
            "丙辛" to "庚寅 辛卯 壬辰 癸巳 甲午 乙未 丙申 丁酉 戊戌 己亥 庚子 辛丑",
            "丁壬" to "壬寅 癸卯 甲辰 乙巳 丙午 丁未 戊申 己酉 庚戌 辛亥 壬子 癸丑",
            "戊癸" to "甲寅 乙卯 丙辰 丁巳 戊午 己未 庚申 辛酉 壬戌 癸亥 甲子 乙丑",
        )
        val years = listOf(1984, 1985, 1986, 1987, 1988)   // 甲子、乙丑、丙寅、丁卯、戊辰年
        table.forEachIndexed { g, (group, cells) ->
            val expected = cells.split(" ")
            twelveNoonsOfYear(years[g]).forEachIndexed { m, (yy, mm, dd) ->
                val r = BaziCalculator.calculate(LocalDateTime.of(yy, mm, dd, 12, 0))
                assertEquals("${years[g]} 年第${m + 1}月之年柱", Pillar.fromCycleIndex(years[g] - 4), r.yearPillar)
                assertEquals("${years[g]} 年（$group）第${m + 1}月", expected[m], r.monthPillar.fullName)
            }
        }
    }

    @Test
    fun `排年干支 以立春为界 立春前属上一年`() {
        // 逢 8 之年天干为戊（08 年戊子），逢 6 之年天干为丙，07 年丁亥
        assertEquals("戊子", Pillar.fromCycleIndex(2008 - 4).fullName)
        assertEquals("丙子", Pillar.fromCycleIndex(1996 - 4).fullName)
        assertEquals("丁亥", Pillar.fromCycleIndex(2007 - 4).fullName)
        // 1985-02-03（在 1985 年立春之前）出生——年柱仍作甲子；立春后作乙丑
        assertEquals("甲子", BaziCalculator.calculate(LocalDateTime.of(1985, 2, 3, 12, 0)).yearPillar.fullName)
        assertEquals("乙丑", BaziCalculator.calculate(LocalDateTime.of(1985, 2, 20, 12, 0)).yearPillar.fullName)
    }

    @Test
    fun `日上起时表 六十格与排盘引擎相符`() {
        // 甲己还甲子，乙庚丙作初，丙辛从戊起，丁壬庚子居，戊癸是何方，壬子是真途
        val table = listOf(
            "甲己" to "甲子 乙丑 丙寅 丁卯 戊辰 己巳 庚午 辛未 壬申 癸酉 甲戌 乙亥",
            "乙庚" to "丙子 丁丑 戊寅 己卯 庚辰 辛巳 壬午 癸未 甲申 乙酉 丙戌 丁亥",
            "丙辛" to "戊子 己丑 庚寅 辛卯 壬辰 癸巳 甲午 乙未 丙申 丁酉 戊戌 己亥",
            "丁壬" to "庚子 辛丑 壬寅 癸卯 甲辰 乙巳 丙午 丁未 戊申 己酉 庚戌 辛亥",
            "戊癸" to "壬子 癸丑 甲寅 乙卯 丙辰 丁巳 戊午 己未 庚申 辛酉 壬戌 癸亥",
        )
        val anchor = LocalDate.of(1985, 5, 20)   // 己未（六十甲子序 55）——TestCharts 之锚
        table.forEachIndexed { g, (group, cells) ->
            val cycle = g                                   // 甲子、乙丑、丙寅、丁卯、戊辰日
            val date = anchor.plusDays((((cycle - 55) % 60) + 60) % 60.toLong())
            val expected = cells.split(" ")
            (0..11).forEach { b ->
                // 子时取夜半后之 0 时（23～1 时为子时，夜半之后属当日）；余取各时辰之起始奇数点（丑 1、寅 3……亥 21）
                val r = BaziCalculator.calculate(LocalDateTime.of(date, LocalTime.of(if (b == 0) 0 else b * 2 - 1, 0)))
                assertEquals("$group 组第${b + 1}时之日柱", Pillar.fromCycleIndex(cycle), r.dayPillar)
                assertEquals("$group 组第${b + 1}时", expected[b], r.hourPillar.fullName)
            }
        }
    }

    @Test
    fun `子时为日的分界线 23时后属次日 云博依讲义以次日之日柱论`() {
        // 排盘引擎：23 时作夜子时——日柱不进、时干以次日之干起子时；云博依讲义以次日论，时柱不变
        val night = BaziCalculator.calculate(LocalDateTime.of(1985, 5, 20, 23, 30))
        val afterMidnight = BaziCalculator.calculate(LocalDateTime.of(1985, 5, 21, 0, 30))
        assertEquals("己未", night.dayPillar.fullName)
        assertEquals("庚申", afterMidnight.dayPillar.fullName)
        assertEquals("23 时与夜半后之子时时柱相同", night.hourPillar, afterMidnight.hourPillar)

        val rn = YunBoCalculator.analyze(night, null)
        assertEquals(HeavenlyStem.GENG, rn.dayMaster.stem)
        assertEquals(
            "生于 23 时之后——云博依讲义「子时为日的分界线」以次日论：日柱作庚申（排盘引擎作夜子时、日柱不进，为己未）",
            rn.paiPanNote,
        )
        val ra = YunBoCalculator.analyze(afterMidnight, null)
        assertEquals(HeavenlyStem.GENG, ra.dayMaster.stem)
        assertEquals("", ra.paiPanNote)
        val noon = YunBoCalculator.analyze(BaziCalculator.calculate(LocalDateTime.of(1985, 5, 20, 12, 0)), null)
        assertEquals(HeavenlyStem.JI, noon.dayMaster.stem)
        assertEquals("", noon.paiPanNote)
    }

    @Test
    fun `讲义例 1971年 辛亥 戊戌 丙戌 癸巳`() {
        // 讲义：「如某人生于 1971 年 9 月 0 日 10 时 15 分，八字即为辛亥 戊戌 丙戌 癸巳」——月日疑讹，以真实历法反推同柱之时
        val bazi = chartOf(
            HeavenlyStem.XIN, EarthlyBranch.HAI,
            HeavenlyStem.WU, EarthlyBranch.XU,
            HeavenlyStem.BING, EarthlyBranch.XU,
            HeavenlyStem.GUI, EarthlyBranch.SI,
            fromYear = 1971, toYear = 1971,
        )
        println("[云博·讲义例 1971] ${bazi.birthDateTime} ${bazi.fullBazi}")
        assertEquals("辛亥 戊戌 丙戌 癸巳", bazi.fullBazi)
        assertEquals(LocalDateTime.of(1971, 10, 28, 9, 0), bazi.birthDateTime)   // 戌月（寒露后）之丙戌日——讲义「9 月 0 日」当为「10 月 28 日」
    }

    // ── 第四章 · 第一节 排大运 ──

    @Test
    fun `大运例一 坤 辛亥戊戌甲申辛未 阴年生女顺排 己亥庚子辛丑 四岁余起运`() {
        // 讲义：农历 71 年九月初八未时生；顺数到下一节令立冬为 13 天，13÷3＝4 余 1，4 岁 4 个月起运；
        //       「此女即为 76 年正月初八起第一步大运」；月柱戊戌顺排己亥、庚子、辛丑……
        val bazi = chartOf(
            HeavenlyStem.XIN, EarthlyBranch.HAI,
            HeavenlyStem.WU, EarthlyBranch.XU,
            HeavenlyStem.JIA, EarthlyBranch.SHEN,
            HeavenlyStem.XIN, EarthlyBranch.WEI,
            fromYear = 1971, toYear = 1971,
        )
        val dy = DaYunCalculator.compute(bazi, Gender.FEMALE)
        println(
            "[云博·大运例一] ${bazi.birthDateTime} ${bazi.fullBazi}｜${dy.qiYunText}｜${dy.startDate}｜" +
                dy.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" },
        )
        assertTrue("阴年（辛）生女顺排", dy.forward)
        assertEquals(listOf("己亥", "庚子", "辛丑"), dy.yuns.take(3).map { it.pillar.fullName })
        assertEquals(LocalDateTime.of(1971, 10, 26, 13, 0), bazi.birthDateTime)   // 农历 71 年九月初八未时
        // 引擎以实数折算（三日为一年、一日为四个月、一时辰十天）：4 年 3 个月 15 天，1976-02-10（农历 76 年正月十一）起运；
        // 讲义取整日「13 天」得 4 岁 4 个月、76 年正月初八——相差取整之余，相合
        assertEquals("出生后 4 年 3 个月 15 天起运", dy.qiYunText)
        assertEquals(LocalDateTime.of(1976, 2, 10, 13, 0), dy.startDate)
    }

    @Test
    fun `大运例二 乾 丁丑癸丑甲子乙丑 阴年生男逆排 壬子辛亥庚戌 三岁余起运`() {
        // 讲义：农历 97 年 12 月 19 生；逆行到上一节令小寒为 9 天零二个时辰，3 岁零 20 天起运；
        //       「此男即为农历 2001 年正月初九日起第一步大运」；月柱癸丑逆排壬子、辛亥、庚戌……
        // 【疑】讲义记「子时生」而时柱作乙丑（丑时）——从时柱；
        // 【疑】讲义之「9 天零二个时辰」与排盘引擎所算不合——1998-01-17 01:00 逆数至小寒（1998-01-05）实为 11 日余，
        //       折 3 年 8 个月 18 天、2001-10-05 起运（讲义作 3 岁零 20 天、农历 2001 年正月初九）——存档待师示；此处锚定引擎实测
        val bazi = chartOf(
            HeavenlyStem.DING, EarthlyBranch.CHOU,
            HeavenlyStem.GUI, EarthlyBranch.CHOU,
            HeavenlyStem.JIA, EarthlyBranch.ZI,
            HeavenlyStem.YI, EarthlyBranch.CHOU,
            fromYear = 1998, toYear = 1998,
        )
        val dy = DaYunCalculator.compute(bazi, Gender.MALE)
        println(
            "[云博·大运例二] ${bazi.birthDateTime} ${bazi.fullBazi}｜${dy.qiYunText}｜${dy.startDate}｜" +
                dy.yuns.take(3).map { "${it.pillar.fullName}(${it.startYear})" },
        )
        assertEquals(LocalDateTime.of(1998, 1, 17, 1, 0), bazi.birthDateTime)   // 农历 97 年腊月十九
        assertFalse("阴年（丁）生男逆排", dy.forward)
        assertEquals(listOf("壬子", "辛亥", "庚戌"), dy.yuns.take(3).map { it.pillar.fullName })
        assertEquals("出生后 3 年 8 个月 18 天起运", dy.qiYunText)
        assertEquals(LocalDateTime.of(2001, 10, 5, 1, 0), dy.startDate)
    }

    // ── 第四章 · 第二节 排流年 ──

    @Test
    fun `流年表 1947丁亥…2006丙戌 与干支纪年相符`() {
        val lecture = mapOf(
            1947 to "丁亥", 1967 to "丁未", 1987 to "丁卯",
            1948 to "戊子", 1968 to "戊申", 1988 to "戊辰",
            1951 to "辛卯", 1971 to "辛亥", 1991 to "辛未",
            1954 to "甲午", 1974 to "甲寅", 1994 to "甲戌",
            1964 to "甲辰", 1984 to "甲子", 2004 to "甲申",
            1973 to "癸丑", 1983 to "癸亥", 2003 to "癸未",
            1989 to "己巳", 1998 to "戊寅", 2006 to "丙戌",
        )
        lecture.forEach { (y, gz) -> assertEquals("$y 年", gz, Pillar.fromCycleIndex(y - 4).fullName) }
    }
}
