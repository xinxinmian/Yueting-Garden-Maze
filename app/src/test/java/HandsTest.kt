package cn.yueting.mr
import org.junit.Test
import java.io.File
class HandsTest {
 val n=Night(Game()).apply{entered=true;zoom=1f;free=Stroll(File("src/main/assets/free.bin").inputStream().use{Floor(it)},this)}
 val h=Hands(n)
 val l=Palm(V(-.16f,.18f,.16f),V(-.15f,.14f,.22f),.06f)
 val r=Palm(V(.15f,.16f,.14f),V(.15f,.11f,.23f),.06f)
 val up=V(0f,1f,0f)
 val front=V(0f,0f,1f)
 val lp=l.copy(gap=.01f)
 val rp=r.copy(gap=.01f)
 init{h.tick(1,l,r)}
 @Test fun moveAndTurn(){
  h.tick(20,lp,rp);h.tick(60,lp.copy(tip=l.tip+V(.04f,0f,0f)),rp.copy(tip=r.tip+V(0f,0f,-.04f)))
  check(n.free!!.moved&&n.yaw>.4f&&!n.g.overview)
  h.tick(220,l,r);check(n.free!!.aim==null&&!n.moving)
  h.tick(240,l,rp);h.tick(260,l,null);check(n.free!!.aim==null&&!h.right)
  h.tick(300,l,rp);check(!h.right)
 }
 @Test fun pauseOnce(){
  val a=l.copy(open=true,normal=front);val b=r.copy(open=true,normal=front)
  for(t in listOf(100L,1200,2150,4600))h.tick(t,a,b)
  check(h.paused&&!h.album)
  h.tick(4700,l,r);h.tick(4800,a,b);h.tick(6900,a,b)
  check(!h.paused)
 }
 @Test fun faceAndClose(){
  val a=l.copy(open=true,normal=front)
  h.tick(10,a,r);h.tick(1100,a,r);check(h.album)
  h.tick(1300,lp,r);h.tick(1500,lp.copy(tip=l.tip+V(.05f,0f,0f)),r)
  check(h.spin>.5f&&n.yaw==0f)
  h.tick(1600,l,rp);check(!h.album&&!h.right)
 }
 @Test fun wrist(){
  h.tick(10,l,rp.copy(tip=l.wrist));h.tick(110,l,rp)
  check(h.bag&&!h.right&&!n.free!!.moved)
  h.tick(140,l,r);h.tick(160,l,rp);check(!h.bag)
 }
 @Test fun hideAndHints(){
  val a=l.copy(normal=up,open=true)
  h.tick(20,a,r);h.tick(660,a,r);check(h.clue)
  val down=a.copy(normal=up*(-1f))
  h.tick(800,down,r);h.tick(1010,down.copy(wrist=l.wrist.up(-.08f)),r)
  check(h.hidden&&!h.clue)
  h.tick(1100,a,r);h.tick(1350,a.copy(wrist=l.wrist.up(.08f)),r)
  check(!h.hidden&&!h.clue)
 }
 @Test fun map(){
  val fist=rp.copy(fist=true)
  h.tick(20,l,fist);h.tick(410,l,fist);check(n.g.overview)
  val open=r.copy(open=true)
  h.tick(500,l,open);h.tick(890,l,open);check(!n.g.overview)
 }
 @Test fun bookKey(){
  n.free!!.room="a"
  repeat(2){i->
   val t=100L+i*500L
   val finger=rp.copy(tip=n.objectAt)
   h.tick(t,l,finger)
   check(n.grab==if(i==0)"book" else "key")
   val high=finger.copy(tip=n.objectAt.up(.05f),roll=.6f)
   h.tick(t+100,lp,high);check(h.roll>30&&!n.free!!.moved)
   h.tick(t+250,l,high.copy(gap=.06f))
  }
  check(n.g.stage==1)
 }
 @Test fun talkAndSit(){
  h.tick(15,l,r.copy(pointing=true,tip=h.contact));check(h.talking)
  n.g.at="k";n.g.pawn=node("k")
  val down=r.copy(open=true,normal=up*(-1f))
  h.tick(30,l,down);h.tick(180,l,down.copy(wrist=r.wrist.up(-.08f)))
  check(h.seated)
  val lift=r.copy(open=true,normal=up)
  h.tick(200,l,lift);h.tick(300,l,lift.copy(wrist=r.wrist.up(.08f)))
  check(!h.seated)
 }

 @Test fun bellAndCart(){
  n.g.at="n";n.g.pawn=node("n");n.g.stage=3
  h.tick(10,l,rp.copy(tip=n.objectAt));check(n.grab=="stone")
  h.tick(20,l,r.copy(tip=n.bellAt));check(n.g.stage==4)
  n.g.at="m";n.g.pawn=node("m");n.g.loot.add("d")
  h.tick(30,l,rp.copy(tip=n.objectAt));check(n.grab=="cargo")
  h.tick(40,l,r.copy(tip=n.objectAt));check(!n.cargo)
  h.tick(50,l,rp.copy(tip=n.objectAt))
  h.tick(60,l,r.copy(tip=n.bellAt));check(n.cargo)
 }
 @Test fun trackingLossCancelsPick(){
  n.free!!.room="a";n.book=true
  h.tick(10,l,rp.copy(tip=n.objectAt));check(n.grab=="key")
  h.tick(20,null,null);h.tick(40,l,r.copy(tip=n.objectAt.up(.08f)))
  check(n.g.stage==0&&n.grab==""&&!h.right)
 }
 @Test fun palmDirections(){
  check(palmNormal(V(1f,0f,0f),up,true)==front)
  check(palmNormal(V(-1f,0f,0f),up,false).z>.99f)
 }
 @Test fun noMapWhileHolding(){
  n.free!!.room="a"
  val f=rp.copy(tip=n.objectAt)
  h.tick(10,l,f);h.tick(20,l,f.copy(fist=true));h.tick(500,l,f.copy(fist=true))
  check(n.grab=="book"&&!n.g.overview)
 }
}
