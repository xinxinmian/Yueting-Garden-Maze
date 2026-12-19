package cn.yueting.mr

class GardenMenu {
 var page=0
 var hover=-1
 var exitRequested=false
 var needsRelease=true
 var target=-1
 private var tapZ=0f
 val labels get()=when(page){
  1->listOf("返回菜单","下一页","继续游园")
  2->listOf("确认退出","","取消")
  3->listOf("上一页","再练一次","继续游园")
  else->listOf("继续游园","操作教学","退出游戏")
 }
 fun position(i:Int)=V((i-1)*.145f,.16f,.115f)
 fun reset(){page=0;clear()}
 fun clear(){hover=-1;target=-1;needsRelease=true}
 fun guide()=when(page){
  1->"操作教学  1 / 2 · 行走与视角" to "右手在空处捏住，向前送、向身前拉或左右移，松手停。\n左手捏住横移转向，上下移环顾。右手握拳看全园，张开返回。\n左掌朝自己一秒看阿汀，左手捏移旋转，右手捏一下退出。"
  3->"操作教学  2 / 2 · 取物与问路" to "右手碰到物件再捏，转腕查看，提起四厘米松开。\n右手捏左腕外拉开锦囊，食指碰名牌问路。凳旁右掌下压坐、上抬起。\n左掌朝上停住看线索，向下压隐藏提示，向上抬恢复。"
  2->"离开月汀园？" to "退出会丢失本局进度。松开手，再选「确认退出」或「取消」。"
  else->"月汀园·迷踪  /  已暂停" to "右手食指靠近下方牌子，亮起后轻捏一下或向前点。\n也可以再次双掌朝自己两秒继续。"
 }
 fun read(h:Hands,r:Palm?,pinch:Boolean,now:Long){
  if(r==null){clear();return}
  if(needsRelease){
   if(r.gap>.034f&&!r.fist)needsRelease=false
   else return
  }
  val i=(0..2).firstOrNull{
   val d=r.tip-position(it)
   labels[it].isNotEmpty()&&kotlin.math.abs(d.x)<.064f&&kotlin.math.abs(d.y)<.045f&&d.z in -.05f.. .085f
  }?:-1
  hover=i
  if(i<0){target=-1;return}
  if(!pinch&&target!=i){
   target=i;tapZ=r.tip.z;return
  }
  if(target!=i||!pinch&&!(r.pointing&&tapZ-r.tip.z>.024f))return
  clear()
  when(labels[i]){
   "继续游园"->h.resume(now,false)
   "再练一次"->h.resume(now,true)
   "操作教学","上一页"->page=1
   "下一页"->page=3
   "退出游戏"->page=2
   "确认退出"->exitRequested=true
   else->page=0
  }
 }
}
