package cn.yueting.mr
import org.junit.Test
class GardenMenuTest {
 val n=Night(Game()).apply{entered=true;zoom=1f}
 val h=Hands(n)
 val hand=Palm(V(0f,.14f,.3f),origin,.065f,open=true,normal=V(0f,0f,1f))
 var t=10L
 fun input(r:Palm){h.tick(++t,null,r)}
 init{
  h.tick(t,hand,hand);t+=2010;h.tick(t,hand,hand)
  check(h.paused)
 }
 fun click(i:Int,tap:Boolean=false){
  val p=h.menu.position(i)
  input(hand.copy(tip=p.copy(z=p.z+.035f),open=false,pointing=true))
  check(h.menu.hover==i)
  input(hand.copy(tip=p,gap=if(tap).05f else .012f,open=false,pointing=tap))
 }
 @Test fun confirm(){
  click(2);check(h.menu.page==2&&!h.menu.exitRequested)
  input(hand.copy(tip=h.menu.position(0),gap=.01f,open=false))
  check(!h.menu.exitRequested)
  click(2,true);check(h.menu.page==0)
  click(2,true);click(0);check(h.menu.exitRequested)
 }
 @Test fun replay(){
  h.lesson=4
  click(1);check(h.menu.page==1);click(1,true);check(h.menu.page==3)
  click(1);check(!h.paused&&h.lesson==0&&!h.right)
 }
 @Test fun resume(){
  click(0,true);check(!h.paused&&!h.album&&!h.right)
  check(!n.down&&n.grab=="")
 }
}
