package cn.yueting.mr
import kotlin.math.*

// Coordinates are relative to the centre of the garden, in metres.
data class Palm(val tip:V,val wrist:V,val gap:Float,val open:Boolean=false,
 val fist:Boolean=false,val normal:V=origin,val roll:Float=0f,val pointing:Boolean=false){
 val face get()=open&&normal.z>.68f
 val level get()=when{!open->0;normal.y>.65f->1;normal.y<-.65f->-1;else->0}
}
fun palmNormal(across:V,along:V,left:Boolean):V{
 val v=V(across.y*along.z-across.z*along.y,across.z*along.x-across.x*along.z,across.x*along.y-across.y*along.x)
 return v*((if(left)1f else -1f)/max(.00001f,v.dist(origin)))
}
class Pinch {
 var ready=false
 var held=false
 fun clear(){held=false;ready=false}
 fun read(p:Palm?):Boolean{
  if(p==null){clear();return false}
  if(p.gap>.034f){ready=true;held=false}
  if(ready&&p.gap<.021f)held=true
  return held
 }
}
class Hands(val n:Night){
 val g=n.g
 val lp=Pinch();val rp=Pinch()
 val menu=GardenMenu()
 var forward=false
 var released=false
 var pausedAt=0L
 fun resume(now:Long,practice:Boolean){
  cancel();paused=false;menu.reset();introStep+=now-pausedAt
  if(practice){
   lesson=0;forward=false;released=false;introStep=now
   hidden=false;album=false;bag=false;clue=false;seated=false;g.overview=false
  }
 }
 var paused=false
 var hidden=false
 var album=false
 var bag=false
 var clue=false
 var seated=false
 var spin=0f
 var roll=0f
 var firstRoll=0f
 var inspect=1f
 var menuAt=0L
 var faceAt=0L
 var facingHeld=false
 var anchor:V?=null
 var lastPalm=0
 var palmAt=0L
 var done=false
 var leftStart:V?=null
 var lastX=0f
 var lastY=0f
 var bagStart:V?=null
 var right=false
 var talking=false
 var touched=false
 var mapLock=false
 
 var lesson=0
 var introStep=0L
 var seatFacing=0f
 var pauseProgress=0f
 val contact=V(.155f,.195f,.064f)
 val local get()=n.free?.near(g.at)==true
 val bench get()=local&&g.at in listOf("p","x","k","v")
 val speaker get()=if(!local)"" else when(g.at){
  "a"->"灯铺伙计";"w"->"茶摊掌柜";"m"->"车夫"
  "b"->if(g.stage<2)"江砚" else ""
  "o"->if(g.stage>=4)"绾月" else ""
  else->""
 }
 fun talk()=when(speaker){
  "灯铺伙计"->when(g.stage){0->"今晚查得紧。你翻过铺里的账册吗？";1->"铁匠铺在桥洞那头。";else->"西边刚蒸好了桂花糕。"}
  "茶摊掌柜"->if(g.stage<2)"江砚今天没来喝茶，听说给锁在铺里了。" else "绾月从前总爱去听荷亭坐一坐。"
  "江砚"->"钥匙在灯铺。往里走，到炉边来。"
  "绾月"->"别走正桥，去听瀑滩等我。"
  else->if(n.cargo)"行李已放稳。把姑娘接回来吧。" else "衣裳、金子、干粮，多备两样才好安家。"
 }
 fun mission()=listOf("进花灯铺翻账册，找铜钥匙救江砚。","穿过桥洞，进铁匠铺救江砚。","去书楼桥头，取绾月留下的玉簪。","去叠石渡，用石子引开门卫。","从背山回廊绕到绾月闺阁。","回听瀑滩和两人会合。","收下江砚的赠剑。")[g.stage]
 fun inventory()=(listOfNotNull(if(g.stage==1)"铜钥匙" else null,if(g.stage>=3)"双花玉簪" else null,if(n.given)"照月剑" else null)+g.loot.map{g.gifts[it]?:it}).joinToString(" · ").ifBlank{"尚未收集物品"}+if(n.cargo)"  （行李已装车）" else ""
 fun cancel(){
  menu.clear();n.cancel();lp.clear();rp.clear();right=false;seatStart=null;leftStart=null;bagStart=null;anchor=null;lastPalm=0
  faceAt=0;menuAt=0;pauseProgress=0f;inspect=1f;roll=0f;clue=false;touched=false
 }
 fun next(now:Long){lesson++;introStep=now}
 fun tick(now:Long,l:Palm?,r:Palm?){
  if(l==null&&r==null){cancel();return}
  val a=lp.read(l);val b=rp.read(r)&&(!r!!.fist||right)
  if(l?.face!=true)facingHeld=false
  if(l?.face==true&&r?.face==true&&!right&&n.grab==""&&!g.held){
   faceAt=0;leftStart=null;anchor=null;clue=false
   if(menuAt==0L)menuAt=now
   if(menuAt>0){
    pauseProgress=((now-menuAt)/2000f).coerceIn(0f,1f)
    if(pauseProgress>=1f){if(paused)resume(now,false) else {cancel();paused=true;pausedAt=now;menu.reset()};menuAt=-1;facingHeld=true}
   }
   return
  }
  if(menuAt!=0L){facingHeld=true;menuAt=0;pauseProgress=0f}
  if(paused){menu.read(this,r,b,now);n.reach=r?.tip;return}
  if(!n.entered){
   val hand=r?:l
   if(hand?.open==true)n.sample(hand.tip,false) else n.launch=null
   if(n.entered){introStep=now;cancel()}
   return
  }
  if(n.finished){if(r!=null)n.sample(r.tip,b) else n.cancel();return}
  if(g.overview){
   if(r?.open==true&&!mapLock){g.pose(now,1);if(!g.overview){cancel();if(lesson==3)next(now)}}
   else g.pose(now,0)
   if(r?.open!=true)mapLock=false
   return
  }
  if(n.zoom<.96f&&!g.detail){lp.clear();rp.clear();return}
  if(lesson<4&&now-introStep>7500){if(lesson==2)lesson=3;next(now)}
  if(l==null){leftStart=null;anchor=null;clue=false;lastPalm=0}
  if(r==null&&(right||bagStart!=null)){cancel();return}
  if(bagStart!=null){
   if(!b){bagStart=null;return}
   if(r!!.tip.dist(bagStart!!)>.065f){bag=!bag;bagStart=null;rp.clear();clue=false}
   return
  }
  if(!right&&b&&l!=null&&!a&&r!!.tip.dist(l.wrist)<.063f&&!album&&!seated){
   bagStart=r.tip;clue=false;return
  }
  if(!right&&!a&&!b&&n.grab==""&&!seated&&!album&&!bag){
   if(r?.fist==true){
    g.pose(now,-1)
    if(g.overview){cancel();if(lesson<3){lesson=3;introStep=now}}
    return
   }
  }
  g.pose(now,0)
  if(l?.face==true&&!right&&!seated&&!bag&&!facingHeld&&!b){
   if(faceAt==0L)faceAt=now
   if(now-faceAt>=1000){album=!album;spin=0f;facingHeld=true;clue=false;anchor=null}
  }else faceAt=0L
  if(bag){if(b){bag=false;rp.clear()};return}
  if(a&&l!=null&&n.grab==""){
   val start=leftStart
   if(start!=null){
    val dx=l.tip.x-lastX;val dy=l.tip.y-lastY
    if(album)spin+=dx*12f else {
     n.yaw+=dx*12f
     n.free?.let{it.pitch=(it.pitch+dy*3f).coerceIn(-.24f,.32f)}
    }
    if(lesson==1&&abs(l.tip.x-start.x)>.025f)next(now)
   }else leftStart=l.tip
   lastX=l.tip.x;lastY=l.tip.y
  }else leftStart=null
  if(album){if(b){album=false;rp.clear()};return}
  val level=l?.level?:0
  if(level==0||b||right){anchor=null;lastPalm=0;clue=false}
  else if(l!=null){
   if(level!=lastPalm||anchor==null){anchor=l.wrist;lastPalm=level;palmAt=now;done=false;clue=false}
   val travel=(l.wrist.y-anchor!!.y)*level
   if(!done&&travel>.064f&&now-palmAt<1200){hidden=level<0;done=true;clue=false}
   if(!done&&level==1&&!hidden&&now-palmAt>550&&abs(travel)<.035f)clue=true
  }
  if(r==null)return
  if(!right&&!b&&!a){
   val near=r.tip.dist(contact)
   if(near>.09f)touched=false
   if(!hidden&&!touched&&r.pointing&&near<.056f&&speaker!=""){
    n.say(speaker+" · "+talk());touched=true;talking=true
   }
   if(bench&&r.level==(if(seated)1 else -1)){
    if(seatStart==null)seatStart=r.wrist
    if((r.wrist.y-seatStart!!.y)*r.level>.055f){
     seated=!seated;seatStart=null;seatFacing=n.facing;n.say(if(seated)"坐看水色，左手捏住环顾。" else "起身了。")
    }
   }else seatStart=null
  }else seatStart=null
  if(seated)return
  if(!b&&!right){n.reach=r.tip;return}
  if(!right){firstRoll=r.roll;talking=false}
  n.free?.left=false
  n.sample(r.tip,b)
  if(n.grab!=""){
   lesson=4
   roll=atan2(sin(r.roll-firstRoll),cos(r.roll-firstRoll))*57.29578f
   inspect=1f+((r.tip.z-n.pickedAt.z)*5f).coerceIn(0f,1.1f)

  }else{roll=0f;inspect=1f}
  if(lesson==0){
   val dz=r.tip.z-(n.free?.start?.z?:r.tip.z)
   if(!forward&&dz< -.018f){forward=true;introStep=now}
   if(forward&&!b)released=true
   if(released&&dz>.018f)next(now)
  }
  right=b
 }
 var seatStart:V?=null
 fun tips():Pair<String,String>?=when{
  paused->menu.guide()
  pauseProgress>.08f->"双掌朝自己 · 暂停" to "保持两秒，放下双手可取消"
  !n.entered->null
  g.overview->(if(lesson==3)"演练 5 / 5 · 右手张开返回" else "右手张开 · 返回") to "双手捏住重摆园林，松开后再张手返回"
  n.finished->null
  bag->"锦囊 · 右手捏一下收起" to inventory()
  album->"看阿汀 · 左手捏住左右滑" to "右手捏一下返回，也可再次左掌朝自己一秒"
  clue->"掌中线索 · 放下左手收起" to mission()
  seated->"赏景 · 右掌向上抬起身" to (spots[g.at]?:"")
  n.grab!=""->n.cue() to if(n.grab in listOf("cargo","stone"))n.caption() else "转腕细看，往身前拉近。提起四厘米再松开。"
  talking&&n.ttl>0->"园中问路" to n.message
  n.item!=""&&lesson<4&&!n.moving->null
  lesson==0&&!forward->"演练 1 / 5 · 右手前进" to "拇指食指在空处捏住，往前送三厘米。松开就停。"
  lesson==0->"演练 2 / 5 · 右手后退" to "先松开，再捏住向自己拉三厘米。左右移动可横走。"
  lesson==1->"演练 3 / 5 · 左手捏移" to "左手拇指和食指捏住，横移转向，上下移看高低。"
  lesson==2->"演练 4 / 5 · 右手握拳" to "右手空手握拳半秒看全园。双掌朝自己两秒可打开菜单。"
  lesson==3->"右手握拳看地图" to "右手张开回到原位"
  n.item!=""||n.ttl>0||n.atCart&&g.loot.isNotEmpty()&&!n.cargo->null
  bench->"赏景 · 右掌朝下压" to "坐下歇一歇，左手仍可环顾。"
  n.ttl<=0&&n.item==""&&speaker!=""&&!n.atCart->"问路 · 食指轻触名牌" to mission()
  else->null
 }
}

