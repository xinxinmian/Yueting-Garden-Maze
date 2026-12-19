package cn.yueting.mr
import org.junit.Test
import java.io.File
class FreeTest {
 @Test fun control(){
  val n=Night(Game());val f=Stroll(File("src/main/assets/free.bin").inputStream().use{Floor(it)},n)
  n.free=f;n.entered=true;n.zoom=1f
  val p=V(.08f,.1f,.14f)
  n.sample(p,true);n.sample(p+V(.025f,0f,0f),true)
  repeat(60){n.update(.02f)}
  check(n.g.pawn.x>.006f)
  val q=n.g.pawn
  repeat(60){n.update(.02f)};check(n.g.pawn==q)
  n.sample(p,false);f.left=true;n.sample(p,true);n.sample(p+V(.08f,0f,0f),true)
  check(n.yaw>.9f&&n.g.pawn==q);n.cancel()
 }
 @Test fun rooms(){
  val n=Night(Game());val f=Stroll(File("src/main/assets/free.bin").inputStream().use{Floor(it)},n)
  n.free=f;n.entered=true;n.zoom=1f
  val g=n.g;g.stage=4;g.patrol=3f
  val queue=ArrayDeque<V>();val parent=mutableMapOf<V,V>()
  val rooms=mutableMapOf<String,V>()
  val root=g.pawn;queue.add(root);parent[root]=root
  while(queue.isNotEmpty()){
   val p=queue.removeFirst()
   for((x,z) in listOf(1 to 0,-1 to 0,0 to 1,0 to -1)){
    val q=V((kotlin.math.round(p.x*1000)+x)/1000f,p.y,(kotlin.math.round(p.z*1000)+z)/1000f)
    if(!f.step(q))continue
    val a=g.pawn
    if(a !in parent){
     parent[a]=p;queue.add(a)
     if(f.room!=""&&a.near(node(f.room))>.015f)rooms.putIfAbsent(f.room,a)
    }
   }
  }
  check(rooms.size==5){rooms.toString()}
  for((id,dest) in rooms){
   val line=generateSequence(dest){if(it==root)null else parent[it]}.toList()
   g.pawn=root
   for(pt in line.reversed()+line)check(f.step(pt.copy(y=g.pawn.y))){"door "+id+" at "+pt}
   check(f.room=="")
  }
 }
}
