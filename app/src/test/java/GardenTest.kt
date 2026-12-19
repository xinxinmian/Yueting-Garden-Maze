package cn.yueting.mr
import org.junit.Test
class GardenTest{
 fun Game.tap(id:String){
   val v=node(id).up(.026f)
   sample(v,false);sample(v,true);sample(v,false)
   repeat(250){tick(.02f)}
 }
 fun Game.travel(ids:String){for(c in ids){tap(c.toString());check(at==c.toString()){"at $at wanted $c: "+text()}}}
 fun Game.take(){val v=prop();sample(v,false);sample(v,true);sample(v.up(.06f),true);sample(v.up(.06f),false)}
 @Test fun allRoads(){check(nodes.size==24&&paths.size==32);for((k,v)in paths){check(v.first()==node(k.take(1))&&v.last()==node(k.takeLast(1)))}}
 @Test fun story(){with(Game()){
   sample(prop(),true);sample(prop(),false);check(stage==0)
   sample(prop(),true);cancel();check(stage==0&&!held)
   take();check(stage==1);tap("o");check(at=="a")
   travel("bcf");take();travel("qe");take();travel("g")
   check(detail)
   val saved=pawn
   pose(0,-1);pose(320,-1);check(overview)
   sample(node("h"),true);check(pawn==saved&&detail)
   pose(500,1);pose(820,1);check(!overview&&pawn==saved)
   sample(pawn,true);sample(V(.245f,0f,0f),true);check(detail&&!held&&msg.contains("拦"))
   cancel();sample(pawn,true);sample(V(-.23f,0f,-.07f),true);sample(V(0f,0f,-.07f),true)
   sample(V(0f,0f,.07f),true);check(pawn.z<-.038f);cancel()
   sample(pawn,true);sample(V(.23f,0f,-.07f),true);check(at=="h"&&!detail);cancel()
   travel("i");take();travel("hmn");tap("o");check(at=="n")
   sample(prop(),true);sample(bell,false);check(stage==4)
   travel("puo");check(stage==5);travel("upnm");check(stage==6&&loot.size==2)
 }}
 @Test fun viaStairs(){with(Game()){
   take();travel("bcde");take();travel("dajhmnpu");tap("o");check(at=="u")
 }}
}

