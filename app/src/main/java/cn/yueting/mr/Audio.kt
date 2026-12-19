package cn.yueting.mr
import android.media.MediaPlayer
import android.media.SoundPool
import android.content.Context

class GardenSounds(ctx:Context) {
 private val water=MediaPlayer.create(ctx,R.raw.river)?.apply{ isLooping=true;setVolume(.28f,.33f) }
 private val bank=SoundPool.Builder().setMaxStreams(4).build()
 private val chime=bank.load(ctx,R.raw.brass,1)
 private val step=bank.load(ctx,R.raw.sole,1)
 private val lift=bank.load(ctx,R.raw.silk,1)
 private var pulse=0L
 private var prev=0
 private var held=false
 fun update(n:Night,now:Long,paused:Boolean=false){
   if(paused){if(water?.isPlaying==true)water.pause();return}
   val indoors=n.entered&&!n.table
   if(indoors&&water?.isPlaying==false)water.start()
   if(!indoors&&water?.isPlaying==true)water.pause()
   if(n.walking&&now-pulse>=548){pulse=now;bank.play(step,.46f,.46f,0,0,1f)}
   if(prev!=n.g.stage){
     prev=n.g.stage
     bank.play(chime,.32f,.43f,0,0,if(prev==4)1f else .74f)
   }
   if(!held&&n.grab!="")bank.play(lift,.45f,.44f,0,0,1f)
   held=n.grab!=""
 }
 fun close(){water?.release();bank.release()}
}

