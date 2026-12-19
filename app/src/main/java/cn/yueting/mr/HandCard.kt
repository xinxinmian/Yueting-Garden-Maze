package cn.yueting.mr

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import kotlin.math.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.*

fun Night.cue():String=when {
 !entered -> "02  入园  ·  张手向前推"
 finished -> if(given)"月汀园  ·  照月" else "接剑  ·  捏住剑柄再松手"
 g.overview -> "全园  ·  张手停半秒返回"
 g.detail -> if(g.held)"沿屏风拖动  ·  松手停" else "避守卫  ·  捏住阿汀拖动"
 g.walk.isNotEmpty() -> if(moving)"行走  ·  松手就停" else "停步  ·  握拳半秒看全园"
 item=="stone"&&grab=="" -> "捏住石子 · 移到右侧铜铃再松开"
 grab=="stone" -> "引开守卫  ·  捏住移到铃边"
 grab=="cargo" -> "装车  ·  捏住移到车厢"
 grab!="" -> if((reach?.y?:0f)-pickedAt.y>.036f)"松手  ·  完成拿取" else "捏住  ·  上提 4 厘米"
 chosen!="" -> "选路  ·  捏住就走，路口自动停"
 item=="key" -> if(!book)"03  翻账册  ·  捏住书向上提" else "04  拿钥匙  ·  捏住上提再松手"
 item!="" -> "拿取  ·  指尖碰到物件再捏住"
 atCart&&g.loot.isNotEmpty()&&!cargo -> "装车  ·  捏住左边的行李"
 free!=null -> if(moving)"松手停步 · 左手捏住环顾" else "右手捏移走路 · 双掌朝自己两秒看手势"
 g.stage==1&&g.at=="a" -> "05  选路  ·  指尖移到金圈上"
 else -> "移手选路  ·  捏住走，松手停"
}
@Composable fun HandCard(cue:String,info:String){
 val phase=remember{mutableFloatStateOf(0f)}
 LaunchedEffect(cue){
  while(cue.isNotEmpty()){
   withFrameNanos{phase.floatValue=(it%1800000000L)/1800000000f}
   kotlinx.coroutines.delay(40)
  }
 }
 val edge=Color(0xffa6f0df)
 val shape=RoundedCornerShape(26.dp)
 Row(Modifier.widthIn(max=650.dp).background(Brush.linearGradient(listOf(Color(0xe32b5562),Color(0xf50c253c),Color(0xf0232142))),shape)
  .border(1.dp,Brush.linearGradient(listOf(Color(0xeeffffff),Color(0x557cdbef),Color(0x969ccde8))),shape).padding(18.dp,14.dp),verticalAlignment=Alignment.CenterVertically){
  if(cue.isNotEmpty()){
   Canvas(Modifier.size(78.dp)){
    val u=size.width/100
    val progress=phase.floatValue
    val pulse=(1f-cos(progress*6.283185f))*.5f
    val fist=cue.contains("握拳")||cue.startsWith("停步")
    val horizontal=cue.contains("左手")||cue.contains("装车")||cue.contains("引开")
    val sign=if(cue.contains("下压")||cue.contains("后退"))1f else -1f
    val dx=if(horizontal)(pulse-.5f)*16f*u else 0f
    val dy=if(horizontal||fist)0f else (pulse-.5f)*14f*u*sign
    val open=cue.contains("掌")||cue.contains("张开")||cue.startsWith("张手")||cue.startsWith("全园")||cue.startsWith("松手")||cue.startsWith("02")
    drawCircle(Brush.radialGradient(listOf(Color(0x409ef8ed),Color(0x036ab7ea))))
    drawCircle(Color(0x80c5edf9),46*u,style=Stroke(1.2f*u))
    drawArc(Color(0xfff6dca8),-90f,360f*progress,false,Offset(4*u,4*u),androidx.compose.ui.geometry.Size(92*u,92*u),style=Stroke(2*u))
    drawContext.canvas.save()
    drawContext.canvas.translate(dx,dy)
    val line=Path()
    line.moveTo(36*u,86*u)
    fun l(x:Int,y:Int)=line.lineTo(x*u,y*u)
    fun q(x:Int,y:Int,a:Int,b:Int)=line.quadraticTo(x*u,y*u,a*u,b*u)
    if(open){
     l(16,55);q(13,44,23,49);l(33,59);l(25,29);q(25,19,33,24);l(44,47)
     l(41,16);q(45,8,50,17);l(54,44);l(57,21);q(63,14,66,23);l(65,48)
     l(73,34);q(82,29,81,39);l(75,68)
    }else if(fist){
     l(21,59);l(20,42);q(23,33,31,38);l(31,30);q(38,22,44,29);q(52,21,59,31);q(68,25,72,36)
     q(84,29,82,55);l(75,68);line.moveTo(31*u,38*u);l(55,43);q(59,55,47,55);l(34,53);line.moveTo(75*u,68*u)
    }else{
     l(17,50);q(12,42,19,41);q(26,40,32,52);l(42,57);q(43,40,26,37)
     q(18,36,23,30);q(38,22,47,38);l(46,18);q(51,10,55,19);l(58,42)
     l(62,23);q(68,17,71,27);l(69,47);l(76,36);q(84,33,82,44);l(75,68)
     drawCircle(Color(0xffffd797),5*u,Offset(19*u,38*u))
    }
    l(65,85)
    drawPath(line,Brush.verticalGradient(listOf(Color(0x558cf8eb),Color(0x0565adc9))))
    drawPath(line,edge,style=Stroke(3.4f*u,cap=StrokeCap.Round,join=StrokeJoin.Round))
    drawContext.canvas.restore()
   }
   Spacer(Modifier.width(14.dp))
  }
  Column{
   if(cue.isNotEmpty())BasicText(cue,style=TextStyle(color=edge,fontSize=21.sp,lineHeight=28.sp))
   BasicText(info,style=TextStyle(color=Color(0xffffefce),fontSize=23.sp,lineHeight=32.sp))
  }
 }
}

