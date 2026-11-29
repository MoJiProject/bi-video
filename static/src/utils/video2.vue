<template>
    <div class="video">
        <a class="video-link" :href="'./video?videoId=BV'+video.videoId" target="videoWindow" @mouseover="videoMouseover(sign+video.videoId)" @mouseleave="videoMouseleave(sign+video.videoId)">
         <img class="cover-img" :src="video.coverAddress">
         <video class="video-content" :src="video.videoAddress"
           :id="sign+video.videoId"
           preload="none"
           disablePictureInPicture
           muted
           loop
         ></video>
        <div v-if="isHovering && isPlaying" class="hover-danmaku-overlay">
          <hoverDanmaku
            :list="danmakuList"
            :getCurrentTime="getDanmakuTime"
            :player="danmakuPlayer"
            :openFlag="true"
          />
        </div>
         <waitWatch @click.prevent class="wait-watch-c" :video="video"/>
         <div v-if="video.createTime.includes('分钟前')||video.createTime.includes('小时前')" class="new-video">最新</div>
         <div class="video-info">
             <span class="video-info-item">
                 <img src="/img/播放量白.png">
                 <span>{{ video.videoPlayNumber }}</span>
             </span>
             <span style="left: -22px;" class="video-info-item">
                 <img src="/img/弹幕白.png">
                 <span>{{ video.videoScrollingNumber }}</span>
             </span>
             <span style="left: 12px;" class="video-info-item">
                 {{ video.hour?video.hour:'' }} 
                 <span class="split">{{ video.hour?':':'' }}</span> {{ video.minutes }} 
                 <span class="split">:</span> {{ video.second }}
             </span>
         </div>
         <div class="video-progress" :style="{ '--progress-width': video.watchCurrentTime/(video.hour?parseInt(video.hour)*60*60:0+parseInt(video.minutes)*60+parseInt(video.second))*100+'%' }"></div>
        </a>
        <a class="video-link2" :href="'./video?videoId=BV'+video.videoId" target="videoWindow">
         <el-tooltip
           popper-class="custom-tooltip"
           class="box-item"
           effect="light"
           :show-after="300"
           :offset="-15"
           :content="video.videoTitle"
           placement="bottom"
           :show-arrow="false"
         >
             <div class="video-title">{{ video.videoTitle }}</div>
         </el-tooltip>
        </a>
         <a class="up-user-name-link" :href="'./home?homeMenu=1&userId='+video.userId" target="_blank">
            <div class="up-user-name">
                <img src="/img/author-badge-blue.png">
                <img src="/img/author-badge-default.png">
                <el-tooltip
                popper-class="custom-tooltip"
                class="box-item"
                effect="light"
                :show-after="300"
                :content="video.userName"
                placement="bottom"
                :show-arrow="false"
                >
                <span>{{ video.userName }}</span>
                </el-tooltip>
            </div>
         </a>
    </div> 
 </template>
 
 <script setup>
import { ref } from 'vue';
import hoverDanmaku from '@/utils/hoverDanmaku.vue';
import { useHoverDanmaku } from '@/composables/useHoverDanmaku';
 import waitWatch from '@/utils/waitWatch.vue';
 
 const props = defineProps({
   video: {
     type: Object,
     required: true,
   },
   sign: {
     type: String,
     required: true,
   }
 });
 
 const danmaku = useHoverDanmaku();
const danmakuList = danmaku.list;
const danmakuPlayer = danmaku.player;
const getDanmakuTime = danmaku.getCurrentTime;
const loadDanmaku = danmaku.load;
const startDanmakuClock = danmaku.startClock;
const stopDanmakuClock = danmaku.stopClock;
const resetDanmaku = danmaku.reset;
const attachDanmaku = danmaku.attach;

const isHovering = ref(false);
const isPlaying = ref(false);

let videoAutoPlayTIme = null;
 function videoMouseover(id) {
  isHovering.value = true;
  const _vp = document.getElementById('contribute' + id);
  isPlaying.value = !!(_vp && !_vp.paused);
  loadDanmaku(props.video.videoId);
  if (videoAutoPlayTIme) {
    clearTimeout(videoAutoPlayTIme);
  }
  videoAutoPlayTIme = setTimeout(() => {
    const video = document.getElementById(id);
    if (video) {
      try { video.currentTime = 0; } catch (e) {}
      attachDanmaku(video);
      startDanmakuClock();
      if (video.paused) {
        video.play().catch(function() {}).then(() => { startDanmakuClock(); isPlaying.value = true; });
      } else {
        startDanmakuClock();
        isPlaying.value = true;
      }
    }
  }, 700);
}
 
 function videoMouseleave(id) {
  isHovering.value = false;
  isPlaying.value = false;
  clearTimeout(videoAutoPlayTIme);
  const video = document.getElementById(id);
  if (video) {
    if (!video.paused) video.pause();
    try { video.currentTime = 0; } catch (e) {}
  }
  stopDanmakuClock();
  resetDanmaku();
}
 
 
 </script>
 
 <style lang="scss" scoped>
 *{
     margin: 0;
     padding: 0;
     box-sizing: border-box;
 }

 video{
    object-fit: cover;
    background-color: black;
}
 
 .video{
     position: relative;
     top: 0px;
     width: 100%;
     height: 110px;
     cursor: pointer;
     
     .video-link{
         position: relative;
         display: block;
         width: 100%;
         height: 100%;
         border-radius: 6px;
         overflow: hidden;
         .cover-img{
         position: relative;
         width: 100%;
         height: 100%;
         z-index: 10;
         object-fit: cover;
         user-select: none;
         background-color: black;
         transition: opacity 0.3s ease;
         }
         .video-content{
         position: absolute;
         width: 100%;
         height: 100%;
         left: 0px;
         user-select: none;
         object-fit: cover;
         }
         .wait-watch-c{ 
         position: absolute;
         left: 8px;
         bottom: 8px;
         z-index: 10;
         opacity: 0;
         visibility: hidden;
         }
         .new-video{
         position: absolute;
         top: 8px;
         right: 8px;
         user-select: none;   
         font-size: 12.5px;
         line-height: 18px;
         color: white;
         border-radius: 4px;
         padding: 1px 4px;
         transition: all 0.3s ease;
         z-index: 10;
         background-color: #FF8A4C;
         }
         .video-info{
         position: absolute;
         bottom: 0px;
         left: 0;
         z-index: 10;
         box-sizing: border-box;
         padding: 14px 8px 6px;
         width: 100%;
         border-bottom-right-radius: 6px;
         border-bottom-left-radius: 6px;
         background-image: linear-gradient(180deg, #0000, #000c);
         color: #fff;
         opacity: 1;
         display: flex;
         align-items: center;
         justify-content: space-between;
         pointer-events: none;
         transition: all .2s linear .2s;
             .video-info-item{
             position: relative;
             display: flex;
             top: 3.5px;
             left: 1px;
             align-items: center;
             justify-content: center;
             margin-right: 12px;
             font-size: 12px;
             height: 18px;
             flex-shrink: 0;
             img{
                 width: 13px;
                 height: 12px;
                 margin-right: 4px;
             }
             .split{
                 margin-top: -2px;
                 margin-left: 1px;
                 margin-right: 1px;
             }
             }
         }
         .video-progress{
         position: absolute;
         bottom: 0;
         left: 0;
         right: 0;
         z-index: 50;
         height: 3px;
         pointer-events: none;
         background-color: rgba(0, 0, 0, .5);
         transition: opacity .2s linear .2s;
         }
         .video-progress::after{
         content: "";
         position: absolute;
         width: var(--progress-width, 0%);
         top: 0;
         left: 0;
         height: 100%;
         background-color: #FF8A4C;
         }
     }
     .video-link2{
       position: relative;  
       display: block;  
         .video-title{
             position: relative;
             top: 6px;
             padding-right: 16px;
             color: #1C2321;
             font-size: 14.5px;
             line-height: 20px;
             height: 44px;
             display: -webkit-box;
             overflow: hidden;
             -webkit-box-orient: vertical;
             text-overflow: ellipsis;
             word-break: break-all;
             -webkit-line-clamp: 2;
             transition: color 0.3s ease;
         }
         .video-title:hover{
         color: #0FA68E;
         transition: all 0.3s ease;
}
     }
     .up-user-name-link{
        position: relative;
        top: 7px;
        left: 1.5px;
        height: 18px;
        .up-user-name{
            overflow: hidden;
            img{
                position: absolute;
                width: 13px;
                height: 11.5px;
                transition: opacity 0.3s ease;
            }
            span{
                position: relative;
                width: 89%;
                left: 18px;
                top: -2.5px;
                display: -webkit-box;
                overflow: hidden;
                -webkit-box-orient: vertical;
                text-overflow: ellipsis;
                word-break: break-all;
                -webkit-line-clamp: 1;
                font-size: 11.5px;
                color: #8D9794;
                transition: color 0.3s ease;
            }
         }
     }
     .up-user-name-link:hover{
        .up-user-name{
            img:nth-child(2){
                transition: opacity 0.3s ease;
                opacity: 0;
            }
            img:nth-child(1){
                opacity: 1;
                transition: opacity 0.3s ease;
            }
            span{
                color: #0FA68E;
            }
        }
     }
 }
 
 .video-link:hover{
     .cover-img{
         transition-delay: 0.3s;
         opacity: 0;
     }
     .video-info{
         transition-delay: 0.3s;
         opacity: 0;
     }
     .wait-watch-c{
         opacity: 1;
         visibility: visible;
     }
     .new-video{
         opacity: 0;
         visibility: hidden;
     }
 }
 
 
.hover-danmaku-overlay {
  position: absolute;
  inset: 0;
  z-index: 20;
  pointer-events: none;
  overflow: hidden;
}
</style>