package cn.yueting.mr
import org.junit.Test
class GestureTest {
 @Test fun retrace(){with(Night(Game())){
  entered=true;zoom=1f
  val p=pad(options.indexOf("b"),options.size)
  sample(p,true);repeat(50){update(.02f)}
  sample(p,false);val q=g.pawn;update(.05f);check(q==g.pawn)
  sample(p,true);sample(p.copy(z=p.z+.075f),true)
  check(returning)
  repeat(200){update(.02f)}
  check(g.pawn==node("a")&&g.at=="a"&&g.walk.isEmpty())
 }}
 @Test fun cancelAndPickup(){with(Night(Game())){
  entered=true;zoom=1f;sample(objectAt,true);cancel();sample(objectAt.up(.05f),false)
  check(!book);sample(objectAt,true);sample(objectAt.up(.045f),false);check(book)
  sample(objectAt,true);sample(objectAt.up(.01f),false);check(g.stage==0)
  sample(objectAt,true);sample(objectAt.up(.05f),false);check(g.stage==1)
 }}
}
