package cn.yueting.mr
import kotlin.math.*

fun V.turn(a:Float)=V(x*cos(a)+z*sin(a),y,z*cos(a)-x*sin(a))
val origin=V(0f,0f,0f)
class Night(val g:Game){
 var free:Stroll?=null
 val item:String get(){
  val f=free?:return g.item
  return if(g.at in listOf("a","d","i","b","f")){if(f.room==g.at)g.item else ""}else if(f.near(g.at))g.item else ""
 }
 val atCart get()=g.at=="m"&&(free?.near("m")?:true)
 var entered=false
 var launch:Float?=null
 var zoom=0f
 var yaw=0f
 var facing=0f
 var moving=false
 var road=listOf<V>()
 var returning=false
 var pausedZ:Float?=null
 var restart=0f
 var pulled=false
 fun moveHand(pt:V,pinch:Boolean,begin:Boolean){
   if(!pinch){moving=false;pausedZ=pt.z;pulled=false;return}
   if(begin){
     restart=pt.z
     pulled=false
   }
   if(!down)return
   if(pausedZ!=null && !pulled && pt.z-restart>.065f && road.isNotEmpty()){
     // Retrace only visited waypoints. At a second reversal keep the remaining bends.
     val count=road.size-g.walk.size
     road=road.reversed()
     g.walk=road.takeLast(count)
     returning=!returning
     pulled=true
     say(if(returning)"原路返回，松手停下" else "继续向前，松手停下")
   }
   moving=true
 }
 var book=false
 var grab=""
 var down=false
 var pickedAt=origin
 var chosen=""
 var reach:V?=null
 var message=""
 var ttl=0f
 var endTime=0f
 var given=false
 var lift=0f
 var cargo=false
 val table get()= !entered||g.overview||g.detail||endTime>=2f
 val options get()=paths.keys.filter{it.contains(g.at)}.map{it.replace(g.at,"")}.sortedBy{
   val q=(g.route(it)[1]-g.pawn).turn(yaw);atan2(q.x,-q.z)
 }
 val tray=V(-.086f,.093f,.072f)
 val objectAt get()=tray.up(if(item=="key").028f else .046f)
 val bellAt=V(.133f,.162f,.025f)
 val hilt=V(.075f,.14f,.045f)
 val finished get()=g.stage==6
 val walking get()=moving&&(free!=null||g.walk.isNotEmpty())&&!table
 fun pad(i:Int,n:Int)=V((i-(n-1)*.5f)*.082f,.05f,.21f)
 fun say(s:String){message=s;ttl=2.6f}
 fun cancel(){
   free?.stop();moving=false;down=false;grab="";launch=null;chosen="";reach=null;g.cancel()
 }
 fun sample(pt:V,pinch:Boolean){
   reach=pt
   val begin=pinch&&!down;val end=down&&!pinch
   down=pinch
   if(!entered){
     if(pinch){launch=null;return}
     if(pt.near(V(0f,0f,.135f))<.12f&&pt.y in -.01f.. .21f&&launch==null)launch=pt.z
     if(launch!=null&&launch!!-pt.z>.055f){entered=true;launch=null;say("绾月被逼出嫁。先找钥匙，救出铁匠江砚。")}
     return
   }
   if(finished){
     if(begin&&pt.dist(hilt)<.073f&&endTime>=2f)grab="sword"
     if(end&&grab=="sword"){given=true;grab=""}
     return
   }
   if(g.overview)return
   if(g.detail){g.sample(pt,pinch);return}
   if(zoom<.96f)return
   if(g.walk.isNotEmpty()){moveHand(pt,pinch,begin);return}
   val obj=item
   val list=if(free==null)options else emptyList()
   chosen=list.indices.minByOrNull{pt.dist(pad(it,list.size))}?.let{if(pt.dist(pad(it,list.size))<.062f)list[it] else ""}?:""
   if(begin){
     ttl=0f
     if(free?.left==true){free?.hand(pt,true,true)}else if(obj!=""&&pt.dist(objectAt)<.074f){
       grab=if(obj=="key"&&!book)"book" else obj
       pickedAt=pt
     }else if(atCart&&g.loot.isNotEmpty()&&!cargo&&pt.dist(objectAt)<.075f){
       grab="cargo";pickedAt=pt
     }else if(free!=null){free?.hand(pt,true,true)}else if(chosen!=""){
       road=g.route(chosen);returning=false;pausedZ=null;pulled=false
       g.go(chosen)
       moving=g.walk.isNotEmpty()
       if(moving){
         val v=g.walk.first()-g.pawn
         yaw=atan2(v.x,-v.z)
         facing=yaw
       }
       chosen=""
     }
   }
   if(!begin&&grab=="")free?.hand(pt,false,pinch)
   if(end&&grab!=""){
     val high=pt.y-pickedAt.y>.036f
     when(grab){
       "book"->if(high||pt.near(pickedAt)>.057f){book=true;say("账册下压着一把铜钥匙。")}
       "stone"->if(pt.dist(bellAt)<.065f){g.stage=4;say("铃响了，趁门卫离开绕过合欢桥。")}else say("将石子碰到铜铃，再松手。")
       "cargo"->if(pt.dist(bellAt)<.085f){cargo=true;say("这趟行李装好了。")}else say("行李还在。移到车厢再松手。")
       else->if(high){
          when(grab){
           "key"->{g.stage=1;say("拿到铜钥匙。铁匠江砚被关在铁匠铺。")}
           "pin"->{g.stage=3;say("这是绾月的簪子。她被锁在东北闺阁。")}
           else->{g.loot.add(grab);cargo=false;say("已收好"+g.gifts[grab])}
          }
       }else say("提起一点再松手。")
     }
     grab=""
   }
 }
 fun update(dt:Float){
   ttl-=dt
   if(finished)endTime+=dt
   zoom=(zoom+dt*(if(table)-1.55f else 1.55f)).coerceIn(0f,1f)
   if(free!=null){if(!table&&zoom>.96f)free?.update(dt);if(!g.overview)g.tick(dt);return}
   if(walking){
     val v=g.walk.first()-g.pawn
     facing=atan2(v.x,-v.z)
     val diff=facing-yaw
     yaw+=atan2(sin(diff),cos(diff)).coerceIn(-dt*.83f,dt*.83f)
     val old=g.at
     g.tick(dt*.17f)
     if(g.walk.isEmpty()){
       moving=false
       if(returning){g.detail=false;g.at=old;g.pawn=node(old);returning=false}
       if(g.detail)g.grip=down
       if(old!=g.at&&g.at=="b"&&g.stage==2)say("江砚获救了。他请你去书楼取玉簪。")
       if(old!=g.at&&g.at=="o"&&g.stage==5)say("绾月出来了。回听瀑滩会合。")
     }
   }else if(g.walk.isEmpty()&&!g.overview)g.tick(dt)
 }
 fun caption():String{
   if(!entered)return "张开手伸到月洞门前，向前推约 6 厘米"
   if(finished)return if(given)"江砚的赠剑 · "+(if(g.loot.size>=2&&cargo)"两人安家开铺" else "两人乘舟远行") else if(endTime<2f)"江砚和绾月在车边等你。" else "江砚：这把剑，赠你。捏住剑柄接剑。"
   if(g.overview)return "阿汀 · "+spots[g.at]+"　张开手回到原位"
   if(g.detail)return g.text()
   if(ttl>0&&grab==""&&chosen=="")return message
   if(g.walk.isNotEmpty())return if(moving)"松手停步　·　停稳后握拳看全园" else "再捏继续走，捏住向身前拉 7 厘米可掉头"
   val hint=when{
     chosen!=""->"去 "+spots[chosen]+" · 捏住走"
     grab==""&&g.msg!=""->g.msg
     grab=="stone"->"石子碰到铜铃后松手"
     grab=="cargo"->"移到右侧车厢松手"
     grab!=""->if((reach?.y?:0f)-pickedAt.y>.036f)"现在松手" else "向上提约 4 厘米，再松手"
     item=="key"&&!book->"翻开手边的账册"
     item!=""->"伸手拿起"+(g.gifts[item]?:mapOf("stone" to "石子","pin" to "玉簪","key" to "铜钥匙")[item])
     atCart&&g.loot.isNotEmpty()&&!cargo->"把左侧行李装上右侧马车"
     else->listOf("走进花灯铺找钥匙","去铁匠铺救江砚","去书楼取玉簪","绾月困在东北闺阁","绕开合欢桥救绾月","回听瀑滩会合")[g.stage]
   }
   if(free!=null)return (if(free!!.room!="")spots[g.at]+" · " else "")+hint
   return spots[g.at]+" · "+hint+"\n移手看路名，捏住金圈前行"
 }
}


