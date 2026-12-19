package cn.yueting.mr
import org.junit.Test
import java.io.File
import kotlin.math.*

class HandRunTest {
 val g=Game()
 val n=Night(g)
 val f=Stroll(File("src/main/assets/free.bin").inputStream().use{Floor(it)},n)
 val h=Hands(n)
 val hand=Palm(V(.115f,.11f,.135f),V(.13f,.09f,.20f),.062f,true)
 val left=hand.copy(tip=V(-.12f,.12f,.12f),wrist=V(-.17f,.12f,.18f))
 var t=10L
 fun frame(p:Palm=hand,l:Palm=left,dt:Float=.02f){
  t+=max(1L,(1000*dt).roundToLong())
  h.tick(t,l,p)
  if(!h.paused)n.update(dt)
 }
 fun pinch(x:V)=hand.copy(tip=x,gap=.012f,open=false)
 fun pickup(id:String,to:V=n.objectAt.up(.06f)){
  val from=n.objectAt
  frame();frame(pinch(from));check(n.grab==id){"$id missed at ${g.at} ${f.room} ${g.stage}"}
  repeat(12){frame(pinch(from+(to-from)*((it+1)/12f)))}
  frame(hand.copy(tip=to));check(n.grab=="")
 }
 // Search only reads the floor. No stage, position or movement writes.
 fun visit(id:String){
  val root=g.pawn
  val q=ArrayDeque<V>();q.add(root)
  val parent=mutableMapOf(root to root)
  var dest:V?=null
  while(q.isNotEmpty()){
   val p=q.removeFirst()
   val tag=f.floor.tile(p)?.id
   if(tag==id&&(id[0].isUpperCase()||p.near(node(id))<.005f)){dest=p;break}
   for((x,z) in listOf(0 to -1,1 to 0,0 to 1,-1 to 0)){
    val next=V((round(p.x*1000)+x)/1000,p.y,(round(p.z*1000)+z)/1000)
    val tile=f.floor.tile(next)?:continue
    val key=tile.id
    if(key=="no"||key=="gh"&&next.x in .005f.. .024f&&next.z>.094f)continue
    if(g.stage<3&&key in listOf("eg","gh","jh","h","g","hi","hr","hm"))continue
    if((g.stage<4||g.patrol<1f)&&key in listOf("o","uo"))continue
    val v=next.copy(y=tile.y)
    if(parent.putIfAbsent(v,p)==null)q.add(v)
   }
  }
  checkNotNull(dest){"no route $id from ${g.pawn} stage ${g.stage}"}
  val line=generateSequence(dest){if(it==root)null else parent[it]}.toList().asReversed()
  var i=1
  while(i<line.size&&!n.finished){
   val axis=line[i]-line[i-1]
   var j=i
   while(j+1<line.size&&j-i<17){
    val d=line[j+1]-line[j]
    if(abs(d.x-axis.x)+abs(d.z-axis.z)>.00001f)break
    j++
   }
   val target=line[j]
   val delta=(target-g.pawn).copy(y=0f)
   val len=delta.near(origin)
   val base=hand.tip
   frame();frame(pinch(base))
   val goal=pinch(base+delta.turn(n.yaw)*(max(.004f,len)/len/.32f))
   val steps=ceil(len/(.00672f*.032f)).toInt()
   repeat(steps){frame(goal,dt=len/.00672f/steps)}
   frame()
   check(g.pawn.near(target)<.00032f||n.finished){"stopped $id at ${g.pawn} going to $target stage ${g.stage}"}
   i=j+1
  }
  println("$id stage ${g.stage} at ${g.pawn} after $t ms")
 }
 @Test fun play(){
  n.free=f
  frame(hand.copy(tip=V(0f,.12f,.15f)))
  frame(hand.copy(tip=V(0f,.12f,.08f)))
  repeat(45){frame()};check(n.entered)
  fun stride(z:Float){
   frame();frame(pinch(hand.tip));repeat(30){frame(pinch(hand.tip+V(0f,0f,z)))};frame()
  }
  val start=g.pawn;stride(-.032f);check(g.pawn.z<start.z&&h.forward&&h.released);stride(.032f);check(g.pawn.near(start)<.0001f&&h.lesson==1)
  frame(hand,left.copy(gap=.012f));frame(hand,left.copy(gap=.012f,tip=left.tip+V(.04f,0f,0f)));frame()
  check(n.yaw>.4f&&h.lesson==2)
  repeat(20){frame(hand.copy(fist=true,open=false,gap=.015f))};check(g.overview)
  repeat(60){frame()};check(!g.overview&&h.lesson==4)
  visit("A");pickup("book");pickup("key");check(g.stage==1)
  visit("D");pickup("d")
  visit("B");check(g.stage==2)
  visit("F");pickup("f")
  visit("e");pickup("pin");check(g.stage==3)
  visit("g");visit("h");visit("m");pickup("cargo",n.bellAt);check(n.cargo)
  visit("n");pickup("stone",n.bellAt);check(g.stage==4)
  repeat(60){frame()};visit("p");visit("u");visit("o");check(g.stage==5)
  visit("m");check(n.finished)
  repeat(110){frame()};frame(pinch(n.hilt));frame()
  check(n.given&&n.caption().contains("安家"))
  println(n.caption())
 }
}

