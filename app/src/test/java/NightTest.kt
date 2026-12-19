package cn.yueting.mr
import org.junit.Test
class NightTest{
 fun Night.waitFrames(n:Int=90){repeat(n){update(.02f)}}
 fun Night.enter(){
   sample(V(0f,.1f,.16f),false);sample(V(0f,.1f,.064f),false)
   waitFrames();check(entered&&zoom==1f)
 }
 fun Night.next(id:String){
   val pos=pad(options.indexOf(id),options.size)
   sample(pos,false);sample(pos,true)
   waitFrames(820)
   sample(pos,false)
   check(g.at==id){"to $id stopped ${g.at}, "+caption()}
 }
 fun Night.liftItem(){
   sample(objectAt,false);sample(objectAt,true);sample(objectAt.up(.065f),false)
 }
 @Test fun pauseAndReturn(){with(Night(Game())){
   enter();liftItem();check(book&&g.stage==0);liftItem();check(g.stage==1)
   val p=pad(options.indexOf("b"),options.size)
   sample(p,true);waitFrames(35);sample(p,false)
   val stop=g.pawn;check(stop!=node("a"))
   waitFrames();check(stop==g.pawn)
   g.pose(1,-1);g.pose(400,-1);waitFrames();check(zoom==0f&&g.pawn==stop)
   g.pose(500,1);g.pose(825,1);waitFrames();check(zoom==1f&&g.pawn==stop)
   sample(p,true);waitFrames(610);check(g.at=="b"&&g.stage==2)
 }}
 @Test fun fullJourney(){with(Night(Game())){
   enter();liftItem();liftItem()
   next("b");next("c");next("f");liftItem();next("q");next("e");liftItem()
   next("g");check(g.detail)
   sample(g.pawn,true);sample(V(-.22f,0f,-.065f),true);sample(V(.232f,0f,-.065f),true)
   sample(origin,false);waitFrames();check(g.at=="h")
   next("i");liftItem();next("h");next("m")
   sample(objectAt,true);sample(bellAt,false);check(cargo)
   next("n");sample(objectAt,true);sample(bellAt,false);check(g.stage==4)
   for(id in "puoupnm")next(id.toString())
   waitFrames(120);check(finished&&table)
   sample(hilt,true);sample(hilt.up(.09f),false);check(given)
 }}
}

