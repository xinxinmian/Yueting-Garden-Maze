package cn.yueting.mr
import java.io.*
import kotlin.math.*

// Cells sampled on visible paving, stair treads and room floors, separated by height.
class Floor(input:InputStream){
 data class Tile(val y:Float,val id:String)
 val cells=HashMap<Int,MutableList<Tile>>(112000)
 init{
  val names=mutableMapOf<Int,String>()
  val d=DataInputStream(input.buffered())
  while(true){
   val x=try{d.readShort().toInt()}catch(e:EOFException){break}
   val z=d.readShort().toInt()
   val y=d.readShort()*.000008f
   val k=d.readUnsignedShort()
   val id=names.getOrPut(k){((k shr 8).toChar().toString()+(k and 255).toChar()).trim()}
   cells.getOrPut(x*2048+z){mutableListOf()}.add(Tile(y,id))
  }
 }
 fun tile(p:V):Tile?=cells[(p.x*1000).roundToInt()*2048+(p.z*1000).roundToInt()]?.filter{abs(it.y-p.y)<.00336f}?.minByOrNull{if(it.id.length==1)0f else abs(it.y-p.y)+.001f}
}
class Stroll(val floor:Floor,val n:Night){
 val g=n.g
 var room=""
 var start:V?=null
 var aim:V?=null
 var looking=false
 var angle=0f
 var tilt=0f
 var pitch=0f
 var left=false
 var moved=false
 fun stop(){aim=null;start=null;moved=false;n.moving=false}
 fun hand(pt:V,begin:Boolean,pressed:Boolean){
  if(!pressed){stop();return}
  if(begin){
   base=g.pawn;start=pt;aim=g.pawn;looking=left;angle=n.yaw;tilt=pitch
   return
  }
  val d=pt-(start?:return)
  if(looking){
   n.yaw=angle+d.x*12f
   pitch=(tilt+d.y*3f).coerceIn(-.24f,.32f)
   return
  }
  if(!moved&&d.near(origin)<.009f)return
  moved=true
  val delta=V(d.x,0f,d.z).turn(-angle)*.32f
  aim=base+delta
 }
 var base=origin
 fun step(q:V):Boolean{
  val t=floor.tile(q)?:return false
  val id=t.id
  if(id=="no"){n.say("正桥封着，往别处绕。");return false}
  if(id in listOf("eg","gh","jh","h","g","hi","hr","hm")&&g.stage<3){n.say("先去书楼取玉簪。");return false}
  if((id=="o"||id=="uo")&&(g.stage<4||g.patrol<1f)){n.say("守卫还在，先去叠石渡。");return false}
  if(id=="gh"&&q.x in .006f.. .023f&&q.z>.095f&&g.stage<6){n.say("守卫盯着这边，绕到屏风后。");return false}
  room=if(id.first().isUpperCase())id.lowercase() else ""
  g.pawn=q.copy(y=t.y)
  if(id.length==1){
   g.at=id.lowercase()
   when{
    room=="b"&&g.stage==1->{g.stage=2;n.say("江砚获救了。他请你去书楼取玉簪。")}
    id=="o"&&g.stage==4->{g.stage=5;n.say("绾月出来了。回听瀑滩会合。")}
    id=="m"&&g.stage==5->{g.stage=6;stop()}
   }
  }
  return true
 }
 fun update(dt:Float){
  n.moving=false
  val d=(aim?:return)-g.pawn
  val length=d.near(origin)
  if(length<.0002f||looking||!moved)return
  val travel=min(length,.00672f*dt)
  val count=ceil(travel/.00038f).toInt().coerceAtLeast(1)
  val v=V(d.x,0f,d.z)*(travel/length/count)
  val old=g.pawn
  repeat(count){
   if(!n.finished&& !step(g.pawn+v)){
    if(abs(v.x)>.000001f&&step(g.pawn+v.copy(z=0f)))return@repeat
    if(abs(v.z)>.000001f)step(g.pawn+v.copy(x=0f))
   }
  }
  val dv=g.pawn-old
  n.moving=dv.near(origin)>.00001f
  if(n.moving){
   val a=atan2(dv.x,-dv.z)-n.facing
   n.facing+=atan2(sin(a),cos(a)).coerceIn(-dt*5f,dt*5f)
  }
 }
 fun near(id:String)=g.pawn.dist(node(id))<.015f
 fun hint():String=when{
  looking->"左手移看四周，松开保持视角"
  n.moving->"松手停步　·　握拳看全园"
  room!=""->"已进"+spots[room]+"，从门口走出"
  else->"右手捏住移向落脚处，左手捏住环看"
 }
}



