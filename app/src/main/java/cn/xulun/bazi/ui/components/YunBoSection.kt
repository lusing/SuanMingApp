package cn.xulun.bazi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.xulun.bazi.model.WangXiang
import cn.xulun.bazi.model.YunBoResult
import cn.xulun.bazi.model.YunBoShiHeng
import cn.xulun.bazi.model.YunBoWuXingItem
import cn.xulun.bazi.model.YunBoYinYangTai

// ── 云博道家八字模块专属配色：紫玄底（紫气东来）＋月白字 ──
// 与老引擎（米底朱砂）、金镖门（玄墨底鎏金）三分；文字对比度皆按面色 #2A2145 实算（≥4.5:1）。
private val YunBoInk = Color(0xFF2A2145)      // 面
private val InkPrimary = Color(0xFFECE8F7)    // 正文·月白（12.5:1）
private val InkSecondary = Color(0xFFB5AEDA)  // 次文（7.2:1）
private val InkMuted = Color(0xFF938BB2)      // 弱文（4.7:1）
private val YunBoLilac = Color(0xFFC9B8FF)    // 标签·淡紫（8.4:1）

// ── 图表用色（经 dataviz 六项检查脚本验证于面色 #2A2145） ──
// 五行计量条用单色紫：五行次序（木火土金水）为定序，应用既有五行配色在此序上木↔火色盲混淆（ΔE 3.6）、
// 土棕对比度不足，故条形不以色分五行——五行之名由行标签文字承载。
private val BarColor = Color(0xFF9F7FF5)      // 亮度带 0.48–0.70 内、彩度达标、对面 ≥3:1
private val BarTrack = Color(0xFF3F3265)      // 同色阶之浅一级（轨道）
// 阴阳分段条：阳＝月白块、阴＝玄黑块（明暗即阴阳本义）；块内印数，名由图例与无障碍描述承载。
private val YangBlock = Color(0xFFEDE8F7)
private val YinBlock = Color(0xFF0C0A14)
private val InkOnYang = Color(0xFF14101F)     // 阳块内近黑（15.6:1）
private val InkOnYin = Color(0xFFFFFFFF)      // 阴块内白（19.6:1）
// 状态色（图标＋文字并用，不以色独载）：平衡/有成制＝good；偏盛/太过＝warning；极/无制＝critical
// critical 取淡一级 #F0666B——固定档 #DC3C3D 在本面色上作文字仅 3.4:1
private val GoodColor = Color(0xFF0AAC23)     // 5.0:1
private val WarnColor = Color(0xFFFBB315)     // 8.3:1
private val CritColor = Color(0xFFF0666B)     // 4.9:1

/**
 * 云博道家八字 · 专门分析模块（独立于老引擎、盲派金镖门的新口径）。
 * 讲义：.yunbo-reference.md。带有事实的案例仍以老引擎（上方传统综合区块）对照分析。
 */
@Composable
fun YunBoSection(result: YunBoResult, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = YunBoInk),
    ) {
        // 模块页眉
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "云博道家八字", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = YunBoLilac)
                Text(
                    text = "　独立分析模块 · 新引擎",
                    fontSize = 11.sp,
                    color = YunBoLilac.copy(alpha = 0.75f),
                )
            }
            HorizontalDivider(color = YunBoLilac.copy(alpha = 0.35f))
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text(text = result.kouJing, fontSize = 11.sp, color = InkSecondary)
            // 排盘口径注（第三章：子时为日的分界线——23 时后云博以次日之日柱论，与排盘引擎之夜子时不同）
            if (result.paiPanNote.isNotEmpty()) {
                Text(
                    text = "排盘口径：${result.paiPanNote}",
                    fontSize = 11.sp,
                    color = InkPrimary,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .fillMaxWidth()
                        .background(WarnColor.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            // ── 日主之性（第二章·十天干） ──
            YunBoLabel("日主之性", Modifier.padding(top = 12.dp))
            val dm = result.dayMaster
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = dm.stem.chinese, fontSize = 30.sp, fontWeight = FontWeight.Black, color = InkPrimary)
                Text(
                    text = "　${dm.element.chinese}·${dm.yinYang.chinese}·${dm.fangWei}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = InkPrimary,
                )
            }
            Text(
                text = "${dm.stem.chinese}${dm.element.chinese}为${dm.name}——${dm.nature}",
                fontSize = 12.sp,
                color = InkPrimary,
                modifier = Modifier.padding(top = 2.dp),
            )
            Text(text = result.xunKongNote, fontSize = 11.sp, color = InkSecondary, modifier = Modifier.padding(top = 2.dp))
            // 空亡填实法则（第十章四节·一（一）：年支不为空；月支、时支空亡者等于没有、看成弱；空则不作用于人，逢流年刑冲合则填实）
            result.kongWangNotes.forEach { note ->
                Text(text = "空亡：$note", fontSize = 10.sp, color = InkMuted, modifier = Modifier.padding(top = 1.dp))
            }
            Text(
                text = "十干类象——${dm.stem.chinese}：人体为${dm.renTi}，脏腑为${dm.zangFu}",
                fontSize = 11.sp,
                color = InkSecondary,
                modifier = Modifier.padding(top = 1.dp),
            )

            // ── 日主旺衰（第六章·2；第七章·一、二——师授） ──
            YunBoLabel("日主旺衰（月令为旺衰之主宰）", Modifier.padding(top = 12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                NeutralBadge(result.wangShuai)
                if (result.genJiNote.isNotEmpty()) Text(text = "　根气：${result.genJiNote}", fontSize = 11.sp, color = InkSecondary)
            }
            Text(text = result.wangShuaiNote, fontSize = 11.sp, color = InkSecondary, modifier = Modifier.padding(top = 3.dp))
            // 日支之力（第七章·四：日支二次受制时，日支之力尽失；七：非一见二次受制即断无力）
            if (result.riZhiNote.isNotEmpty()) {
                Text(
                    text = result.riZhiNote,
                    fontSize = 11.sp,
                    color = InkPrimary,
                    modifier = Modifier.padding(top = 3.dp, start = 4.dp),
                )
            }

            // ── 格局（第九章：扶抑格／从弱格（从财·从官杀·从食伤）／从强格（从印·从比）——从格之判为基线） ──
            if (result.geJuNotes.isNotEmpty()) {
                YunBoLabel("格局（第九章·扶抑格／从格——从格之判为基线，待师示）", Modifier.padding(top = 10.dp))
                Text(text = "格局：${result.geJu}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = InkPrimary, modifier = Modifier.padding(top = 2.dp))
                result.geJuNotes.forEach { line ->
                    Text(text = line, fontSize = 11.sp, color = InkSecondary, modifier = Modifier.padding(top = 2.dp))
                }
                if (result.huaGeNote.isNotEmpty()) {
                    Text(text = result.huaGeNote, fontSize = 11.sp, color = InkSecondary, modifier = Modifier.padding(top = 4.dp))
                }
            }

            // ── 用神忌神（第八章·一、二：身旺格或从弱格用财官伤、忌印比；身弱格或从强格用印比、忌财官伤；从格者以格局区块为准） ──
            YunBoLabel("用神忌神（身旺格或从弱格用财、官、伤；身弱格或从强格用印枭、比劫——忌神与之相对）", Modifier.padding(top = 10.dp))
            result.yongShenNotes.forEachIndexed { i, line ->
                Text(
                    text = line,
                    fontSize = if (i == 0) 11.sp else 12.sp,
                    color = if (i == 0) InkSecondary else InkPrimary,
                    fontWeight = if (i == 1) FontWeight.Medium else null,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            // 病药取用（第九章·扶抑格：病在印取财、病在比劫取官杀、病在官杀食伤取印、病在财取比劫）
            if (result.bingYaoNote.isNotEmpty()) {
                Text(text = result.bingYaoNote, fontSize = 12.sp, color = YunBoLilac, modifier = Modifier.padding(top = 4.dp))
            }
            // 局中所无之十神（第十章三节·六亲作用论四、五：此干支出不出现在命局中；局中没有的干支亦看其泄耗作用——只列所缺之克、泄、生）
            result.queShiNotes.forEachIndexed { i, line ->
                Text(
                    text = line,
                    fontSize = if (i == 0) 10.sp else 11.sp,
                    color = if (i == 0) InkMuted else InkSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            // 六亲取法·父母（第十一章·一节：偏财为父、正印为母，无偏财正财亦为父、无正印偏印亦为母；正财为继父、偏印为继母或干妈——
            // 列父母星之字与其为用为忌、在局中之得失、季令之地；父母之富贵贫贱吉凶寿夭不判）
            // 六亲取法·兄弟姐妹（第十一章·二节：比肩为同性、劫财为异性，同事朋友同学亦从此论——列比肩、劫财之字；手足之数与吉凶不判）
            // 六亲取法·配偶（第十一章·三节：男命正财为妻、无正财以偏财为妻（偏财亦为妾、情人）；女命正官为夫、无正官以偏官为夫（偏官亦为偏夫、情人）——
            // 列配偶星之字；配偶之能力、夫妻之感情不判）
            // 六亲取法·子女（第十一章·四节：男命食神为子、伤官为女；女命伤官为子、食神为女——列食神、伤官之字；子女之有无、男女、富贵贫贱不判）
            if (result.liuQinNotes.isNotEmpty()) {
                YunBoLabel("六亲取法（第十一章·六亲——讲义已授：父母、兄弟姐妹、配偶、子女）", Modifier.padding(top = 10.dp))
                result.liuQinNotes.forEachIndexed { i, line ->
                    Text(
                        text = line,
                        fontSize = if (i == 0) 10.sp else 11.sp,
                        color = if (i == 0) InkMuted else InkPrimary,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }

            // 官星取法（第十二章·官运、工作：官运、工作、官灾、牢狱等，都是看官星的喜忌，受伤与受生的程度——
            // 列官星（正官、七杀）之字与其为用为忌、在局之得失、季令之地；官运、工作之吉凶与官灾、诉讼、牢狱不判）
            if (result.guanXingNotes.isNotEmpty()) {
                YunBoLabel("官星取法（第十二章·官运、工作）", Modifier.padding(top = 10.dp))
                result.guanXingNotes.forEachIndexed { i, line ->
                    Text(
                        text = line,
                        fontSize = if (i == 0) 10.sp else 11.sp,
                        color = if (i == 0) InkMuted else InkPrimary,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }

            // 逐字衰旺之度（第七章·八：生于官杀月最衰，依次伤食月、财月，印比月最旺；余字同日主论）
            YunBoLabel("逐字衰旺之度", Modifier.padding(top = 8.dp))
            result.wangDuNotes.forEachIndexed { i, line ->
                Text(
                    text = line,
                    fontSize = if (i == 2) 10.sp else 11.sp,
                    color = if (i == 0) InkMuted else InkSecondary,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            // ── 四墓库之论（第六章·已授：甲乙木见辰戌丑未均论财／戊己土见辰即论土又论水） ──
            if (result.muKuNotes.isNotEmpty()) {
                YunBoLabel("四墓库之论", Modifier.padding(top = 12.dp))
                result.muKuNotes.forEach { note ->
                    Text(
                        text = "· $note",
                        fontSize = 12.sp,
                        color = InkPrimary,
                        modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                    )
                }
            }

            // ── 阴阳（第一章第一节） ──
            YunBoLabel("阴阳（评判命局好坏优劣，主要看阴阳五行是否平衡）", Modifier.padding(top = 16.dp))
            YinYangBar(yang = result.yinYang.yang, yin = result.yinYang.yin)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                StatusBadge(taiIcon(result.yinYang.tai), result.yinYang.tai.chinese, taiColor(result.yinYang.tai))
                Text(
                    text = "　${result.yinYang.basis}",
                    fontSize = 11.sp,
                    color = InkSecondary,
                )
            }
            if (result.yinYang.shenTi.isNotEmpty()) {
                Text(
                    text = "阴阳相克之应：${result.yinYang.shenTi}",
                    fontSize = 12.sp,
                    color = InkPrimary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            if (result.yinYang.zhuanHua.isNotEmpty()) {
                Text(
                    text = "阴阳转化之机：${result.yinYang.zhuanHua}",
                    fontSize = 12.sp,
                    color = InkPrimary,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            FlowRow(modifier = Modifier.padding(top = 4.dp)) {
                result.yinYang.zi.forEach { z ->
                    Text(
                        text = "${z.label}${z.chinese}·${z.yinYang.chinese}",
                        fontSize = 11.sp,
                        color = InkSecondary,
                        modifier = Modifier
                            .padding(top = 4.dp, end = 6.dp)
                            .background(BarColor.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }
            }
            // 四支类象（第二章·十二地支·三、四）
            FlowRow(modifier = Modifier.padding(top = 2.dp)) {
                result.zhiLeiXiang.forEach { s ->
                    Text(
                        text = s,
                        fontSize = 10.sp,
                        color = InkMuted,
                        modifier = Modifier.padding(top = 4.dp, end = 10.dp),
                    )
                }
            }

            // ── 五行（第一章第二节） ──
            YunBoLabel("五行（八字之数与旺相休囚死）", Modifier.padding(top = 16.dp))
            Text(text = "${result.wuXing.monthNote}：${result.wuXing.lingNote}", fontSize = 11.sp, color = InkSecondary)
            WuXingRows(items = result.wuXing.items)
            if (result.wuXing.tuNote.isNotEmpty()) {
                Text(text = result.wuXing.tuNote, fontSize = 11.sp, color = InkSecondary, modifier = Modifier.padding(top = 4.dp))
            }
            if (result.wuXing.shiHeng.isEmpty()) {
                Text(
                    text = "✓ 未见太过（无反生为克、反克、亢乘）",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoodColor,
                    modifier = Modifier.padding(top = 8.dp),
                )
            } else {
                result.wuXing.shiHeng.forEach { ShiHengItem(it) }
            }

            // ── 天干作用（第二章） ──
            YunBoLabel("天干作用（相邻二干：相合互绊／相冲／相生／相克反克）", Modifier.padding(top = 16.dp))
            result.ganGuanXi.forEach { g ->
                Text(
                    text = "${g.label}　${g.pair}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = InkPrimary,
                    modifier = Modifier.padding(top = 6.dp),
                )
                g.actions.forEach { act ->
                    Text(
                        text = "· $act",
                        fontSize = 11.sp,
                        color = actColor(act),
                        modifier = Modifier.padding(start = 8.dp, top = 1.dp),
                    )
                }
            }
            // 相邻二干相生者生者被化泄（第八章·三例1「月干丁火被年干戊土化泄」）
            result.ganHuaNotes.forEach { note ->
                Text(
                    text = "化泄：$note",
                    fontSize = 11.sp,
                    color = YunBoLilac,
                    modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                )
            }
            // 同柱干支之化泄（例三：乙木在局中被巳火旺化；例二十一：时干癸水被坐下卯木化泄）
            result.huaNotes.forEach { note ->
                Text(
                    text = "同柱：$note",
                    fontSize = 11.sp,
                    color = YunBoLilac,
                    modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                )
            }

            // ── 地支作用（第二章·地支作用 1～9：合绊／半合／冲／刑／生克／泄火／害） ──
            if (result.zhiYong.isNotEmpty()) {
                YunBoLabel("地支作用（原局以相邻二支论——合绊减力、受冲受伤、湿土泄火）", Modifier.padding(top = 16.dp))
                result.zhiYong.forEach { z ->
                    Row(verticalAlignment = Alignment.Top) {
                        ZhiYongChip(z.type.chinese)
                        Text(
                            text = "　${z.pair}：${z.text}",
                            fontSize = 11.sp,
                            color = if (z.effects.isEmpty()) InkMuted else InkSecondary,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
            // 作用之力无定序、合绊仍有作用力（第十章四节·（十三）论生、克、冲、合、刑、泄）——师语照录，不排其序
            Text(text = "作用之力：${result.zuoYongLiNote}", fontSize = 11.sp, color = InkSecondary, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
            // 四支力度簿
            YunBoLabel("四支力度（得生则增、受制则减、生者泄——「受伤一次」「二次受制」；月令、日支之受伤关旺衰与格局）", Modifier.padding(top = 10.dp))
            result.zhiLiDu.forEach { zd ->
                val xie = if (zd.xie > 0) "、生他支（干）而泄${zd.xie}" else ""
                // 第七章·七「有时既逢生又受制作用会相互抵消」
                val xiangDi = if (zd.zeng > 0 && zd.zhi > 0) "——既逢生又受制，作用相互抵消（第七章·七）" else ""
                Text(
                    text = "${zd.label}（${zd.element.chinese}·${zd.state.chinese}）得生${zd.zeng}、${zd.zhiZhi}$xie$xiangDi" +
                        (if (zd.events.isEmpty()) "" else "——" + zd.events.joinToString("；")),
                    fontSize = 11.sp,
                    color = if (zd.zhi > 0) InkPrimary else InkSecondary,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp),
                )
            }
            // 同柱干支之克（第六章·7、9：天干作用地支）
            if (result.tongZhuNotes.isNotEmpty()) {
                result.tongZhuNotes.forEach { note ->
                    Text(text = "同柱：$note", fontSize = 11.sp, color = InkSecondary, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
                }
            }

            // ── 大运（只列事实，不下吉凶——师未授运断） ──
            if (result.yuns.isNotEmpty()) {
                YunBoLabel("大运（阴阳消长、日主旺相、运岁之冲合·师未授运断，不下吉凶）", Modifier.padding(top = 16.dp))
                // 起运前之流年（例十七：壬戌年尚未行大运，戌土冲时支辰土）
                if (result.qiYunQianLiuNianZhi.isNotEmpty()) {
                    Text(text = "起运前之流年：", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = InkPrimary)
                    result.qiYunQianLiuNianZhi.forEach { note ->
                        Text(text = "· $note", fontSize = 11.sp, color = InkSecondary, modifier = Modifier.padding(start = 8.dp, top = 2.dp))
                    }
                }
                // 起运前之流年干与命局之干（第十章二节·七例3：癸未年「癸水官星直接克日元丙火绊戊土」）
                if (result.qiYunQianLiuNianGan.isNotEmpty()) {
                    Text(text = "起运前之流年干：", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = InkPrimary)
                    result.qiYunQianLiuNianGan.forEach { note ->
                        Text(text = "· $note", fontSize = 11.sp, color = actColor(note), modifier = Modifier.padding(start = 8.dp, top = 2.dp))
                    }
                }
                // 起运前之空亡填实之年（第十章四节·一（一）5）
                if (result.qiYunQianTianShi.isNotEmpty()) {
                    Text(text = "起运前之空亡填实：", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = InkPrimary)
                    result.qiYunQianTianShi.forEach { note ->
                        Text(text = "· $note", fontSize = 11.sp, color = InkPrimary, modifier = Modifier.padding(start = 8.dp, top = 2.dp))
                    }
                }
                result.yuns.forEach { y ->
                    Column(modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            text = "${y.yunName} ${y.yearRange}（${y.ageRange}）",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkPrimary,
                        )
                        FlowRow(
                            modifier = Modifier.padding(top = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            NeutralBadge(y.yunShi.chinese)
                            StatusBadge(taiIcon(y.ruJuTai), "入局·${y.ruJuTai.chinese}", taiColor(y.ruJuTai))
                        }
                        Text(
                            text = "${y.yinYangNote}　（${y.ganZhiNote}）",
                            fontSize = 11.sp,
                            color = InkSecondary,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 3.dp)) {
                            Text(
                                text = "运支属${y.wuJi.chinese}（${y.wuJi.ling.chinese}旺）·日主",
                                fontSize = 11.sp,
                                color = InkSecondary,
                            )
                            StateChip(y.riZhuState)
                        }
                        if (y.heNote.isNotEmpty()) {
                            Text(text = y.heNote, fontSize = 11.sp, color = YunBoLilac, modifier = Modifier.padding(top = 3.dp))
                        }
                        if (y.chongNote.isNotEmpty()) {
                            Text(text = y.chongNote, fontSize = 11.sp, color = InkPrimary, modifier = Modifier.padding(top = 3.dp))
                        }
                        // 命局之干支来到大运上（第十章三节四「戊午即是命局中的日干、日支来到大运上」）
                        if (y.laiYunNote.isNotEmpty()) {
                            Text(text = y.laiYunNote, fontSize = 11.sp, color = YunBoLilac, modifier = Modifier.padding(top = 3.dp))
                        }
                        // 运支空亡之注（第十章四节·一（一）4、6：大运支不为空；与局中空亡之月支、时支相同者亦空）
                        if (y.yunKongNote.isNotEmpty()) {
                            Text(text = y.yunKongNote, fontSize = 11.sp, color = InkPrimary, modifier = Modifier.padding(top = 3.dp))
                        }
                        y.liuNianLaiYunNotes.forEach { note ->
                            Text(text = "· $note", fontSize = 11.sp, color = YunBoLilac, modifier = Modifier.padding(start = 8.dp, top = 2.dp))
                        }
                        // 力量的转换规律（第十章四节·五例3：命局中相互作用之干支，其一来到大运流年上——由相互变单向、力量加强；吉凶不判）
                        y.zhuanHuanNotes.forEach { note ->
                            Text(text = "力量的转换：$note", fontSize = 11.sp, color = InkPrimary, modifier = Modifier.padding(top = 3.dp))
                        }
                        y.liuNianZhuanHuanNotes.forEach { note ->
                            Text(text = "力量的转换：$note", fontSize = 11.sp, color = InkPrimary, modifier = Modifier.padding(start = 8.dp, top = 2.dp))
                        }
                        // 社会规律（第十章四节·十一：命局为自身环境，大运流年为社会环境；命局之干支来到大运流年上即人离开家——
                        // 在局中所受之制、所得之生皆减轻而非全无；旺者可变弱、弱者可变旺；吉凶不判）
                        y.sheHuiNotes.forEach { note ->
                            Text(text = "社会规律：$note", fontSize = 11.sp, color = InkPrimary, modifier = Modifier.padding(top = 3.dp))
                        }
                        y.liuNianSheHuiNotes.forEach { note ->
                            Text(text = "社会规律：$note", fontSize = 11.sp, color = InkPrimary, modifier = Modifier.padding(start = 8.dp, top = 2.dp))
                        }
                        // 流年干支与大运干支之间之作用（运与年之间——第十章三节七）
                        y.liuNianDuiYunNotes.forEach { note ->
                            Text(text = "· $note", fontSize = 11.sp, color = InkSecondary, modifier = Modifier.padding(start = 8.dp, top = 2.dp))
                        }
                        // 运干之于命局之干：克、生、泄、帮（第十章·四）
                        y.yunGanNotes.forEach { note ->
                            Text(text = "· $note", fontSize = 11.sp, color = actColor(note), modifier = Modifier.padding(start = 8.dp, top = 2.dp))
                        }
                        y.yunZhiNotes.forEach { note ->
                            Text(
                                text = "· $note",
                                fontSize = 11.sp,
                                color = if (note.contains("冲") || note.contains("刑")) InkPrimary else InkSecondary,
                                modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                            )
                        }
                        y.liuNianZhiNotes.forEach { note ->
                            Text(
                                text = "· $note",
                                fontSize = 11.sp,
                                color = if (note.contains("冲") || note.contains("刑")) InkPrimary else InkSecondary,
                                modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                            )
                        }
                        // 运支、流年支之于命局之支：克、生、泄、帮（第十章·四）
                        (y.yunZhiShengKeNotes + y.liuNianZhiShengKeNotes).forEach { note ->
                            Text(text = "· $note", fontSize = 11.sp, color = InkSecondary, modifier = Modifier.padding(start = 8.dp, top = 2.dp))
                        }
                        y.liuNianNotes.forEach { note ->
                            Text(
                                text = "· $note",
                                fontSize = 11.sp,
                                color = actColor(note),
                                modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                            )
                        }
                        // 空亡填实之年（第十章四节·一（一）5：空亡之月支、时支、运支逢流年刑、冲、合——与正常的作用关系论；吉凶不判）
                        y.tianShiNotes.forEach { note ->
                            Text(text = "空亡填实：$note", fontSize = 11.sp, color = InkPrimary, modifier = Modifier.padding(start = 8.dp, top = 2.dp))
                        }
                        // 流年干之于命局之干：克、生、泄、帮（第十章·四）
                        y.liuNianGanNotes.forEach { note ->
                            Text(
                                text = "· $note",
                                fontSize = 11.sp,
                                color = actColor(note),
                                modifier = Modifier.padding(start = 8.dp, top = 2.dp),
                            )
                        }
                    }
                }
            }

            // ── 小结 ──
            YunBoLabel("小结", Modifier.padding(top = 16.dp))
            Text(
                text = result.duanYu,
                fontSize = 12.sp,
                color = InkPrimary,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(YunBoLilac.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                    .padding(10.dp),
            )

            // 校准注记
            Text(
                text = "注：${result.note}",
                fontSize = 10.sp,
                color = InkMuted,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

/** 阴阳分段条：一整条按阳阴之数分块（高 28dp·四角 4dp·块间留 2dp 面色缝）。
 *  块内印其数（放得下才印）；图例按块序列名，只补未印之数；无障碍描述给全名与数。 */
@Composable
private fun YinYangBar(yang: Int, yin: Int) {
    val total = yang + yin
    if (total == 0) return
    BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
        val gap = 2.dp
        val showYang = (maxWidth - gap) * yang / total >= 28.dp
        val showYin = (maxWidth - gap) * yin / total >= 28.dp
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .semantics { contentDescription = "阴阳分段：阳${yang}、阴${yin}" },
            ) {
                YinYangSegment(count = yang, color = YangBlock, ink = InkOnYang, label = showYang)
                if (yang > 0 && yin > 0) Spacer(modifier = Modifier.width(gap))
                YinYangSegment(count = yin, color = YinBlock, ink = InkOnYin, label = showYin)
            }
            Row(modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                LegendSwatch(YangBlock)
                LegendName("阳", if (showYang) null else yang)
                Spacer(modifier = Modifier.width(14.dp))
                LegendSwatch(YinBlock)
                LegendName("阴", if (showYin) null else yin)
            }
        }
    }
}

/** 分段条之一块：按数占宽，零则不画。 */
@Composable
private fun RowScope.YinYangSegment(count: Int, color: Color, ink: Color, label: Boolean) {
    if (count <= 0) return
    Box(
        modifier = Modifier
            .weight(count.toFloat())
            .fillMaxHeight()
            .background(color, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (label) Text(text = "$count", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ink)
    }
}

@Composable
private fun LegendSwatch(color: Color) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .background(color, RoundedCornerShape(3.dp)),
    )
}

@Composable
private fun LegendName(name: String, count: Int?) {
    Text(
        text = if (count == null) name else "$name $count",
        fontSize = 11.sp,
        color = InkSecondary,
        modifier = Modifier.padding(start = 4.dp),
    )
}

/** 五行计量条：每行一名（五行之名由文字承载）、一条（八字中所占之数，满八字为满条）、一数、一季令。 */
@Composable
private fun WuXingRows(items: List<YunBoWuXingItem>) {
    val whole = items.sumOf { it.count }
    Column {
        items.forEach { it ->
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 5.dp)) {
                Text(text = it.element.chinese, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary, modifier = Modifier.width(20.dp))
                // 轨道四角 4dp；条自左基线起方、数据端圆 4dp
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(BarTrack),
                ) {
                    if (it.count > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(it.count.toFloat() / whole)
                                .fillMaxHeight()
                                .background(BarColor),
                        )
                    }
                }
                Text(
                    text = "${it.count}字",
                    fontSize = 12.sp,
                    color = InkSecondary,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .width(32.dp),
                )
                StateChip(it.state)
            }
            if (it.cang.isNotEmpty()) {
                Text(
                    text = "藏：${it.cang.joinToString("、")}",
                    fontSize = 10.sp,
                    color = InkMuted,
                    modifier = Modifier.padding(start = 20.dp, top = 1.dp),
                )
            }
        }
    }
}

/** 旺相休囚死之签：季令强弱为有序之量——同一紫色取五级明度阶（旺最显、死最淡），其名由文字承载。 */
@Composable
private fun StateChip(state: WangXiang) {
    val wash = when (state) {
        WangXiang.WANG -> 0.42f
        WangXiang.XIANG -> 0.32f
        WangXiang.XIU -> 0.24f
        WangXiang.QIU -> 0.17f
        WangXiang.SI -> 0.10f
    }
    Box(
        modifier = Modifier
            .width(26.dp)
            .background(BarColor.copy(alpha = wash), RoundedCornerShape(6.dp))
            .padding(vertical = 1.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = state.chinese, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = InkPrimary)
    }
}

/** 一条五行太过（反生为克／反克／亢乘）：断语以状态徽标出，判据与释义用正文色。 */
@Composable
private fun ShiHengItem(sh: YunBoShiHeng) {
    val wuZhi = sh.detail.contains("无制")
    Column(modifier = Modifier.padding(top = 6.dp)) {
        StatusBadge(if (wuZhi) "✕" else "▲", "${sh.type.chinese}·${sh.phrase}", if (wuZhi) CritColor else WarnColor)
        Text(
            text = sh.detail,
            fontSize = 11.sp,
            color = InkSecondary,
            modifier = Modifier.padding(top = 3.dp),
        )
    }
}

@Composable
private fun StatusBadge(icon: String, text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = "$icon $text",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = modifier
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

@Composable
private fun NeutralBadge(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = InkPrimary,
        modifier = Modifier
            .background(BarColor.copy(alpha = 0.22f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

/** 地支作用类型之签：合、冲、刑以浓色，余以淡色（文字承载其名） */
@Composable
private fun ZhiYongChip(kind: String) {
    val strong = kind.contains("合") || kind.contains("冲") || kind.contains("刑")
    Text(
        text = kind,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        color = InkPrimary,
        modifier = Modifier
            .padding(top = 3.dp)
            .background(BarColor.copy(alpha = if (strong) 0.40f else 0.16f), RoundedCornerShape(5.dp))
            .padding(horizontal = 5.dp, vertical = 1.dp),
    )
}

private fun taiIcon(tai: YunBoYinYangTai): String = when (tai.level) {
    0 -> "✓"
    1 -> "▲"
    else -> "✕"
}

/** 干之作用一行之色：相合、相冲以标签紫提点，余用次文色（文字皆用文本色，不用数据色） */
private fun actColor(act: String): Color = when {
    act.contains("相合") -> YunBoLilac
    act.contains("相冲") -> InkPrimary
    else -> InkSecondary
}

private fun taiColor(tai: YunBoYinYangTai): Color = when (tai.level) {
    0 -> GoodColor
    1 -> WarnColor
    else -> CritColor
}

@Composable
private fun YunBoLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = YunBoLilac.copy(alpha = 0.9f),
        modifier = modifier.padding(bottom = 4.dp),
    )
}
