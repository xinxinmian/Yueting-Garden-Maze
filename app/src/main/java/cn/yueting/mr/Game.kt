package cn.yueting.mr
import kotlin.math.*
data class V(val x:Float,val y:Float,val z:Float){
 operator fun plus(b:V)=V(x+b.x,y+b.y,z+b.z)
 operator fun minus(b:V)=V(x-b.x,y-b.y,z-b.z)
 operator fun times(t:Float)=V(x*t,y*t,z*t)
 fun up(h:Float)=copy(y=y+h)
 fun near(b:V)=hypot(x-b.x,z-b.z)
}
fun V.dist(q:V)=hypot(near(q),y-q.y)
val nodes=paths.flatMap{(id,v)->listOf(id.take(1) to v.first(),id.takeLast(1) to v.last())}.toMap()
fun node(id:String)=nodes.getValue(id)
class Game{
 var at="a"
 var stage=0
 var patrol=0f
 fun watch():V{
   val line=listOf(node("o")+V(-.021f,0f,0f),V(.24f,.020f,-.144f),node("n"),bell.up(-.048f))
   val i=patrol.toInt().coerceAtMost(2)
   return line[i]+(line[i+1]-line[i])*(patrol-i)
 }
 var detail=false
 var overview=false
 var poseSince=0L
 var sign=0
 fun pose(now:Long,value:Int){
   if(held||grip||value==0){sign=0;return}
   if(value!=sign){poseSince=now;sign=value;return}
   if(now-poseSince>=310)overview=value<0
 }
 fun displayPawn()=if(overview)V(.048f+pawn.x*.2f,.0368f,.096f+pawn.z*.2f) else pawn
 var pawn=node(at)
 var held=false
 var hand:V?=null
 var picked=false
 var hover=""
 var msg=""
 var walk=listOf<V>()
 var grip=false
 var offset=V(0f,0f,0f)
 var loot=mutableSetOf<String>()
 val gifts=mapOf("f" to "金元宝","i" to "换洗衣裳","d" to "桂花糕")
 val item:String get()=when{
   detail||walk.isNotEmpty()->""
   stage==0&&at=="a"->"key"
   stage==2&&at=="e"->"pin"
   at in gifts && at !in loot->at
   stage==3&&at=="n"->"stone"
   else->""
 }
 fun prop()=pawn+V(-.032f,.037f,0f)
 val bell=node("n")+V(.042f,.048f,-.034f)
 fun text():String{
   val hint=when{
    overview->"五指张开，回到桥上原位"
    msg!=""->msg
    detail->"捏住阿汀绕过守卫。五指收拢看全园。"
    held&&item=="stone"->"把石子碰向右边的铜铃"
    held->"提起，再松手收好"
    item!=""->"伸手捏起"+(gifts[item]?:mapOf("key" to "铜钥匙","pin" to "玉簪","stone" to "石子")[item])
    else->listOf("花轿将至，绾月托你救出铁匠江砚。","捏合相邻园路的金圈，去铁匠铺开锁","江砚得救了。去书楼找绾月的玉簪","绾月困在东北闺阁。合欢桥有重兵。","趁守卫分神，绕到闺阁","绾月出来了。去听瀑滩会合","两人乘车离园，江砚赠你一柄新剑。")[stage]
   }
   return "阿汀 · "+spots[at]+(if(hover!=""&&hover!=at)"   ›   "+spots[hover] else "")+"\n"+hint
 }
 fun route(to:String):List<V> = paths[at+to]?:paths[to+at]?.reversed()?:emptyList()
 fun go(to:String){
   val line=route(to)
   msg=when{
    line.isEmpty()->"隔着水，试试相连的金圈"
    setOf(at,to)==setOf("n","o")->"合欢桥封死了，另找一条路"
    to in listOf("h","g")&&stage<3->"还缺绾月的信物"
    to=="o"&&(stage<4||patrol<1f)->"院门有人。叠石渡旁有一只铜铃"
    else->""
   }
   if(msg!="")return
   if(at=="h"&&to=="g"){detail=true;pawn=V(.21f,0f,0f);hover="";return}
   walk=line.drop(1)
   hover=""
 }
 fun tick(dt:Float){
   if(stage>=4)patrol=min(3f,patrol+dt*1.12f)
   if(walk.isEmpty())return
   val b=walk.first()
   val k=min(1f,.105f*dt/max(.00001f,pawn.near(b)))
   pawn=pawn+(b-pawn)*k
   if(k<1f)return
   pawn=b;walk=walk.drop(1)
   if(walk.isNotEmpty())return
   val from=at
   at=nodes.entries.first{it.value==b}.key
   if(at=="b"&&stage==1)stage=2
   if(at=="o"&&stage==4)stage=5
   if(at=="m"&&stage==5){stage=6;msg=if(loot.size>=2)"衣食有备，两人在异乡开了铺子。江砚赠你新剑。" else "轻装出走，两人搭上渡船。江砚赠你新剑。"}
   if(at=="g"&&from=="e"){detail=true;pawn=V(-.227f,0f,0f)}
 }
 fun cancel(){sign=0;hand=null;held=false;grip=false;picked=false;hover=""}
 fun sample(pt:V,down:Boolean){
   hand=pt
   if(overview)return
   val begin=!grip&&down
   val end=grip&&!down
   grip=down
   if(walk.isNotEmpty())return
   if(detail){
     if(begin){msg="";held=pt.near(pawn)<.05f&&abs(pt.y)<.11f;offset=pawn-pt}
     if(held&&down){
       val q=pt+offset
       val a=V(q.x.coerceIn(-.26f,.26f),0f,q.z.coerceIn(-.088f,.088f))
       val n=ceil(a.near(pawn)/.003f).toInt().coerceAtLeast(1)
       val delta=(a-pawn)*(1f/n)
       for(i in 1..n){
         val b=pawn+delta
         if(b.x in -.205f.. .119f && abs(b.z+.02f)<.019f)break
         if(b.x in -.132f.. .144f && b.z>-.02f){
           held=false;pawn=V(-.227f,0f,0f);msg="被拦下了。侧身看看屏风另一面。";return
         }
         pawn=b
         if(pawn.x>.224f||pawn.x<-.255f&&abs(pawn.z)<.036f){
           at=if(pawn.x>0)"h" else "e";pawn=node(at);detail=false;held=false;msg="";return
         }
       }
     }
     if(end)held=false
     return
   }
   hover=nodes.minBy{it.value.near(pt)}.let{if(it.value.near(pt)<.033f&&abs(it.value.y-pt.y)<.105f)it.key else ""}
   if(begin){
     msg=""
     if(item!=""&&pt.near(prop())<.029f&&abs(pt.y-prop().y)<.047f){held=true;picked=false}
     else if(hover!=""&&hover!=at)go(hover)
   }
   if(held){
     if(pt.y>prop().y+.038f)picked=true
     if(end){
       held=false
       if(item=="stone"){
         if(pt.near(bell)<.035f&&abs(pt.y-bell.y)<.05f){stage=4;msg="叮！院门守卫去查声音了。桥上仍有人。"}
         else msg="石子落回岸边，再试一次"
       }else if(picked){
         when(item){"key"->stage=1;"pin"->stage=3;else->{msg="收好"+gifts[item];loot.add(item)}}
       }
       picked=false
     }
   }
 }
}


