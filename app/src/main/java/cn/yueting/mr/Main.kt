package cn.yueting.mr
import android.app.Activity
import android.content.ContextWrapper
import android.os.SystemClock
import android.util.Log
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.*
import com.pico.spatial.core.ecs.*
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.tracking.hand.*
import com.pico.spatial.tracking.hand.HandJoint.Index.*
import com.pico.spatial.tracking.hmd.HMDTrackingProvider
import com.pico.spatial.ui.foundation.content.SpatialView
import com.pico.spatial.ui.foundation.dsl.*
import kotlinx.coroutines.*
import kotlin.math.*

fun mainApp(scope:SpatialAppScope)=with(scope){DefaultStage{Garden()}}
const val perm="com.picovr.permission.HAND_TRACKING"
fun Vector3.v()=V(x,y,z)
fun V.vec()=Vector3(x,y,z)

class Input{
 val game=Game()
 val night=Night(game)
 var bearing=0f
 var anchor=V(0f,1.6f,0f)
 var center=V(0f,1.1f,-.46f)
 var placed=false
 var head=false
 var last=0L
 var side=0
 var closed=false
 var armed=false
 var ready=false
 var since=0L
 var both=false
 var reveal=false
 val hands=Hands(night)
 fun lose(){side=0;hands.cancel();closed=false;armed=false;since=0L;both=false}
 fun read(data:HandTrackingData){
   if(!ready||!head)return
   val now=SystemClock.elapsedRealtime()
   fun pose(p:HandPose?,left:Boolean):Palm?{
    if(p==null||p.handJoints.size<26)return null
    val row=p[INDEX_PROXIMAL].position.v()-p[LITTLE_PROXIMAL].position.v()
    val width=row.dist(origin)
    if(width !in .025f.. .135f)return null
    val palm=p[PALM].position.v()
    val tip=p[INDEX_TIP].position.v()
    val wrist=p[WRIST].position.v()
    val gap=tip.dist(p[THUMB_TIP].position.v())
    if(!gap.isFinite()||!wrist.dist(tip).isFinite())return null
    val span=row.turn(-bearing)
    val along=(p[MIDDLE_PROXIMAL].position.v()-wrist).turn(-bearing)
    val fingers=listOf(INDEX_TIP,MIDDLE_TIP,RING_TIP,LITTLE_TIP).map{p[it].position.v().dist(palm)/width}
    val fist=fingers.count{it<.98f}>=3&&fingers.first()<1.12f
    return Palm((tip-center).turn(-bearing),(wrist-center).turn(-bearing),gap,
      fingers.all{it>1.16f}&&gap>.045f,fist,palmNormal(span,along,left),
      atan2(span.y,span.x),fingers.first()>1.22f&&fingers.drop(1).count{it<1.18f}>=2&&gap>.034f)
   }
   val r=pose(data.right,false);val l=pose(data.left,true)
   if(r==null&&l==null){lose();return}
   last=now;side=if(r!=null)1 else -1
   if((!placed||game.overview)&&!hands.paused&&r!=null&&l!=null&&r.gap<.022f&&l.gap<.022f){
     if(!both){since=now;both=true;hands.cancel()}
     if(now-since>650){
       center=center+((r.tip+l.tip)*.5f).turn(bearing).up(-.022f)
       placed=true;hands.mapLock=true
     }
     return
   }
   if(both){lose();return}
   if(!placed){
     val tip=r?:l?:return
     if(tip.gap>.034f)armed=true
     if(armed&&tip.gap<.021f){
       if(since==0L)since=now
       if(now-since>450){center=center+tip.tip.turn(bearing).up(-.022f);placed=true;lose()}
     }else since=0L
     return
   }
   hands.tick(now,l,r)
 }
}
@Composable fun Garden(){
 val ctx=LocalContext.current
 val act=generateSequence(ctx){(it as? ContextWrapper)?.baseContext}.filterIsInstance<Activity>().firstOrNull()
 val preview=remember{act?.intent?.getBooleanExtra("garden_preview",false)==true}
 val input=remember{Input().apply{night.free=Stroll(ctx.assets.open("free.bin").use{Floor(it)},night)}}
 val hands=input.hands
 val g=input.game
 val sounds=remember{GardenSounds(ctx)}
 DisposableEffect(sounds){onDispose{sounds.close()}}
 val motionKind=remember{intArrayOf(-1)}
 val motion=remember{arrayOfNulls<com.pico.spatial.core.ecs.animation.AnimationPlaybackController>(1)}
 val signs=remember{mapOf("a" to "花灯铺","b" to "铁匠江砚 · 被困处","o" to "绾月 · 被困处","m" to "马车","i" to "服装屋","f" to "宝藏库","d" to "美食坊")}
 val world=remember{mutableMapOf<String,Entity>()}
 var allowed by remember{mutableStateOf(ctx.checkSelfPermission(perm)==0)}
 var info by remember{mutableStateOf("月汀园 · 花轿来之前")}
 var menuPage by remember{mutableIntStateOf(0)}
 var highlight by remember{mutableIntStateOf(-1)}
 var speaker by remember{mutableStateOf("")}
 var cue by remember{mutableStateOf("")}
 var error by remember{mutableStateOf("")}
 val clock=remember{mutableLongStateOf(0L)}
 val head=remember{HMDTrackingProvider()}
 DisposableEffect(head){head.start();onDispose{head.stop()}}
 LaunchedEffect(head){head.dataFlow.collect{
    val p=it.hmdPose.position.v()
    if(g.detail){val q=(p-input.center).turn(-input.bearing);input.reveal=q.x<-.15f || q.z<-.04f}
    if(!input.placed&&!input.head&&p.y.isFinite()){
      val look=it.hmdPose.rotation.rotateVector(Vector3(0f,0f,-1f))
      input.bearing=atan2(-look.x,-look.z)
      input.anchor=p;input.center=p+V(0f,-.39f,-.48f).turn(input.bearing);input.head=true
    }
 }}
 LaunchedEffect(Unit){
   if(preview)return@LaunchedEffect
   if(!allowed)act?.requestPermissions(arrayOf(perm),187)
   while(!allowed){delay(350);allowed=ctx.checkSelfPermission(perm)==0}
 }
 if(allowed&&!preview){
   val provider=remember{HandTrackingProvider()}
   DisposableEffect(provider){provider.start();onDispose{provider.stop()}}
   LaunchedEffect(provider){provider.dataFlow.collect{input.read(it)}}
 }
 LaunchedEffect(Unit){
   var prev=SystemClock.elapsedRealtime()
   while(isActive){
     withFrameNanos{clock.longValue=it}
     val t=SystemClock.elapsedRealtime()
     if(t-input.last>140&&(input.side!=0||input.both))input.lose()
     if(preview&&input.ready&&!input.placed){
       input.placed=true;input.night.entered=true
       Log.i("YueNight","preview eye="+input.anchor)
     }
     if(!hands.paused)input.night.update(min(60L,t-prev)/1000f)
     prev=t
     menuPage=hands.menu.page
     highlight=hands.menu.hover
     if(hands.menu.exitRequested){
       hands.menu.exitRequested=false
       if(act!=null)act.finishAndRemoveTask()
       else {
        val task=ctx.getSystemService(android.app.ActivityManager::class.java)?.appTasks?.firstOrNull()
        if(task!=null)task.finishAndRemoveTask() else error="请从系统菜单关闭月汀园·迷踪"
       }
     }
     speaker=hands.speaker
     val help=hands.tips()
     if(!preview)sounds.update(input.night,t,hands.paused)
     cue=when{
       error!=""||!allowed||!input.ready->""
       !input.placed->"月汀园·迷踪   /   花轿来之前"
       hands.paused->hands.menu.guide().first
       !preview&&t-input.last>1400->"张手  ·  恢复追踪"
       else->help?.first?:input.night.cue()
     }
     info=when{
       error!=""->error
       preview->"月汀园 · 空间预览   /   "+input.night.caption()
       !allowed->"请在系统中允许手部追踪"
       !input.ready->"月汀园 · 正在布园"
       !input.placed->"绾月被逼出嫁，铁匠江砚被囚。先张手。\n在桌面上方两厘米，拇指和食指捏合半秒。"
       hands.paused->hands.menu.guide().second
       t-input.last>1400->"张开手回到视野内。俯瞰时双手捏住可重摆。"
       else->help?.second?:input.night.caption()
     }
   }
 }
 SpatialView(initial={content,panels->
    for(id in signs.keys)panels.entity("sign"+id)?.let{content.addEntity(it);world["sign"+id]=it}
    for(i in 0..2)panels.entity("menu"+i)?.let{content.addEntity(it);world["menu"+i]=it}
    panels.entity("talk")?.let{content.addEntity(it);world["talk"]=it}
    panels.entity("story")?.let{content.addEntity(it);world["story"]=it}
    for(n in "garden bridge ating jiang wan tip hover key pin d f i stone bell cart sword watch gate dusk tray ledger pad0 pad1 pad2 pad3 pad4 pad5 wagon hero bench sit".split(" ")){
      try{
       val model=when{n.startsWith("pad")->"hover";n=="wagon"->"cart";else->n}
       val obj=Entity.loadSuspend(uriString="asset://"+model+".glb")
       obj.enabled=false;content.addEntity(obj);world[n]=obj
      }catch(e:Exception){if(n!="hero")error="模型载入失败 "+n;Log.e("YueMR",n,e)}
    }
    input.ready=error==""
    Log.i("YueNight","hero clips="+world["hero"]?.getAnimationResources()?.size)
    Log.i("YueMR","loaded="+world.size+" ready="+input.ready+" hand="+allowed)
 },update={_,_->
   val t=clock.longValue/1e9
   val night=input.night
   val z=night.zoom
   val blend=z*z*(3-2*z)
   val bridge=g.detail&&!g.overview
   val yaw=night.yaw*blend
   val scale=1+blend*84f
   val pivot=if(hands.seated)node(g.at) else g.displayPawn()
   val eye=(input.anchor-input.center).turn(-input.bearing)
   val center=(origin-pivot)*scale
   val indoors=night.free?.room!=""
   val ground=(center.turn(yaw)+eye+V(0f,(if(hands.seated)-.91f else -1.153f)+(night.free?.pitch?:0f),if(indoors)-1.05f else -1.75f))*blend
   fun project(v:V)=ground+v.turn(yaw)*scale
   fun show(id:String,p:V?,on:Boolean=true,size:Float=1f,angle:Float=0f,roll:Float=0f){
     val ob=world[id]?:return
     val visible=on&&p!=null&&(id=="story"||input.placed)
     if(ob.selfEnabled!=visible)ob.enabled=visible
     if(visible)ob.components[TransformComponent::class.java]?.apply{
        setPosition((input.center+p!!.turn(input.bearing)).vec())
        setScaleVector(Vector3(size,size,size))
        setEulerAngles(com.pico.spatial.core.math.EulerAngles(0f,(input.bearing+angle)*57.29578f,roll))
     }
   }
   val table=night.table
   val active=!table&&z>.95f
   val story=eye+when{
     !input.placed -> V(0f,-.045f,-.76f)
     hands.paused -> V(0f,.05f,-.81f)
     active -> V(0f,.225f,-.89f)
     else -> V(0f,.06f,-.82f)
   }
   val normal= !hands.paused&&!hands.album&&!hands.bag
   show("story",story,!hands.hidden||!normal||error!=""||!input.placed||g.overview||hands.pauseProgress>0f)
   for(i in 0..2)show("menu"+i,hands.menu.position(i),hands.paused&&hands.menu.labels[i].isNotEmpty(),.52f)
   show("talk",hands.contact,active&&normal&&!hands.hidden&&speaker!=""&&!hands.seated&&!night.finished&&night.grab=="",.48f)
   for(id in signs.keys)show("sign"+id,node(id).up(if(id=="o"||id=="a").073f else .054f),g.overview&&z<.08f&&!(id=="b"&&g.stage>=2||id=="o"&&g.stage>=5),.44f)
   show("gate",V(0f,0f,.114f),!night.entered)
   show("garden",ground,!bridge,scale,yaw)
   show("dusk",eye,!bridge&&z>.72f)
   show("bridge",origin,bridge)
   val person=scale*(1f-.57f*blend)
   val heroPos=if(bridge)g.pawn else project(pivot)
   val walk=night.walking
   
   val height=if(bridge).047f else .008f*scale
   val turn=if(bridge)-1.57f else yaw-night.facing
   val posePos=heroPos.up(.001f+height*.04f)
   show("bench",project(node(g.at)).up(.001f+height*.04f)+V(0f,0f,.04f).turn(yaw),hands.bench&&active&&!hands.album,height,yaw)
   show("sit",posePos,hands.seated,height,yaw)
   show("hero",if(hands.album)eye+V(0f,-.88f,-.84f) else posePos,!hands.seated,if(hands.album).56f else height,if(hands.album)PI.toFloat()+hands.spin else turn,0f)
   show("ating",heroPos,!world.containsKey("hero"),scale,yaw)
   val anim=world["hero"]
   val wanted=if(walk)0 else 1
   if(hands.paused){motion[0]?.stop();motion[0]=null;motionKind[0]=-1}
   else if(anim!=null&&(motionKind[0]!=wanted||motion[0]?.isPlaying()!=true)){
     motion[0]?.stop()
     motion[0]=anim.getAnimationResources().elementAtOrNull(wanted)?.let{anim.playAnimation(it)}
     motionKind[0]=wanted
   }
   show("tip",night.reach,hands.paused||normal&&!hands.hidden&&!hands.seated)
   show("hover",if(g.overview)pivot.up(.003f) else V(-.223f,.003f,-.064f),g.overview&&z<.08f||bridge&&input.reveal)
   val opts=if(night.free==null&&active&&!night.finished&&g.walk.isEmpty())night.options else emptyList()
   for(i in 0..5)show("pad$i",night.pad(i,opts.size),i<opts.size,if(opts.getOrNull(i)==night.chosen)1.38f else 1f)
   show("jiang",project(if(g.stage>=2)node("m")+V(-.017f,.003f,0f) else V(-.025f,.001f,-.008f)),!bridge,person,yaw)
   show("wan",project(node(if(g.stage>=5)"m" else "o")+V(.021f,.003f,0f)),!bridge,person,yaw)
   show("cart",project(node("m")+V(.002f,.009f,-.03f)),!bridge,person,yaw)
   show("watch",project(g.watch()),!bridge,person,yaw)
   show("bell",if(active&&night.item=="stone")night.bellAt else project(g.bell),!bridge,if(active&&night.item=="stone")3f else person)
   val sword=if(night.grab=="sword")night.reach else night.hilt
   show("sword",sword?.up(.094f),night.endTime>=2f,3.45f,0f,if(night.given)55f else 0f)
   val luggage=active&&normal&&night.atCart&&g.loot.isNotEmpty()&&!night.cargo&&g.walk.isEmpty()&&!night.finished
   val items=active&&normal&&night.item!=""
   val book=night.item=="key"&&!night.book
   show("tray",night.tray,items||luggage)
   show("ledger",if(night.grab=="book")night.reach else night.tray.up(.052f),items&&book,hands.inspect,0f,hands.roll)
   show("wagon",night.bellAt,luggage,4f)
   for(id in listOf("key","pin","d","i","f","stone")){
     val pack=luggage&&id==g.loot.firstOrNull()
     val hand=if(pack)night.grab=="cargo" else night.grab==id
     show(id,if(hand)night.reach else night.objectAt,pack||items&&night.item==id&&!book,(if(id=="key"||id=="pin")2.15f else 3f)*(if(hand)hands.inspect else 1f),0f,if(hand)hands.roll else 0f)
   }

 },attachments={
   for((id,label) in signs)AttachmentPanel(id="sign"+id){BasicText(label,Modifier.background(Color(0xee193043),RoundedCornerShape(9.dp)).padding(8.dp,4.dp),style=TextStyle(color=Color(0xffffdfad),fontSize=19.sp))}
   for(i in 0..2)AttachmentPanel(id="menu"+i){
    val hot=highlight==i
    val danger=menuPage==2&&i==0
    val border=if(danger)Color(0xffffad94) else Color(0xff9be2dc)
    val shape=RoundedCornerShape(22.dp)
    Box(Modifier.size(146.dp,66.dp).background(if(hot)border else Color(0xe5113044),shape)
     .border(if(hot)3.dp else 1.dp,border,shape),contentAlignment=androidx.compose.ui.Alignment.Center){
     BasicText(hands.menu.labels[i],style=TextStyle(color=if(hot)Color(0xff112637) else if(danger)border else Color(0xffffedc0),fontSize=22.sp))
    }
   }
   AttachmentPanel(id="talk"){
    BasicText("轻触 · "+speaker,Modifier.background(Color(0xda133744),RoundedCornerShape(24.dp)).border(1.dp,Color(0xffa5e5d5),RoundedCornerShape(24.dp)).padding(16.dp,9.dp),style=TextStyle(color=Color(0xffffe3ae),fontSize=20.sp))
   }
   AttachmentPanel(id="story"){
    HandCard(cue,info)
   }
 })
}







