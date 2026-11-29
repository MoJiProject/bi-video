<template>
  <div class="autoPlayVideo2-container">
       <div class="autoPlayVideo2-title">接下来播放</div>
       <div class="autoPlayVideo2-videoList" :class="{ 'is-on': setAutoPlayVideoList }"><span @click="setAutoPlayVideoList=!setAutoPlayVideoList">自动连播</span> <el-switch class="custom-switch1" v-model="setAutoPlayVideoList"/></div>
       <div class="autoPlayVideo2-item" v-for="video in store.autoVideoList.slice(0,10)" :key="video.videoId" :class="{lineFlag: video.videoId===store.autoVideoList[0].videoId}">
         <span class="autoPlayVideo2-item-left" @click="intoVideo(video)" @mousemove="videoMouseover(video.videoId)" @mouseleave="videoMouseleave(video.videoId)">
          <img class="autoPlayVideo2-cover" :src="video.coverAddress">
          <video :src="video.videoAddress"
          :poster="video.coverAddress"
          :id="video.videoId"
          preload="none"
          disablePictureInPicture
           muted
           loop
           ></video>
           <div v-if="currentHoverId === video.videoId && isPlaying" class="hover-danmaku-overlay">
             <hoverDanmaku :list="danmakuList" :getCurrentTime="getDanmakuTime" :player="danmakuPlayer" :openFlag="true" />
           </div>
           <span class="autoPlayVideo2-videoTime">{{ video.videoTime }}</span>
          <button type="button" class="auto-play-video-item-wait-watch" :class="{ 'is-done': video.waitWatch===1 }" :title="video.waitWatch===1?'已加入稍后观看':'加入稍后观看'" :aria-label="video.waitWatch===1?'移出稍后观看':'加入稍后观看'" :aria-pressed="video.waitWatch===1" @click.stop="waitWatch(video.videoId)">
            <svg viewBox="0 0 24 24" aria-hidden="true">
              <path v-if="video.waitWatch===1" d="m6 12 4 4 8-8"/>
              <template v-else><circle cx="12" cy="12" r="8"/><path d="M12 7v5l3 2"/></template>
            </svg>
          </button>
         </span>
         <span class="autoPlayVideo2-item-right">
        <el-tooltip
          popper-class="custom-tooltip"
          class="dynamicContent-item-tooltip"
          effect="light"
          :show-after="300"
          :content="video.videoTitle"
          placement="left"
          :offset="24"
          :show-arrow="false"
          :hide-after="0"
        >
        <span @click="intoVideo(video)" class="autoPlayVideo2-item-title">{{ video.videoTitle }}</span>
        </el-tooltip>
        <UserHoverCard :user-id="Number(video.userId) || 0" :avatar="video.ownerAvatar || video.avatarAddress || ''" :nickname="video.userName || ''" :avatar-size="24">
          <template #reference>
            <span @click="openHome(1,video.userId)" class="autoPlayVideo2-item-right-username-container">
                <img class="img1 avatar" :src="video.ownerAvatar || video.avatarAddress || '/img/avatar-default.png'" alt="">
                <span class="autoPlayVideo2-item-right-username">{{ video.userName }}</span>
            </span>
          </template>
        </UserHoverCard>
        <span class="autoPlayVideo2-item-right-videoinfo-container">
            <img class="img1" src="/img/播放量灰.png">
            <span class="autoPlayVideo2-item-right-playNumber">{{ video.videoPlayNumber }}</span>
            <img class="img2" src="/img/弹幕灰.png">
            <span class="autoPlayVideo2-item-right-scrollNumber">{{ video.videoScrollingNumber }}</span>
        </span>
         </span>
         <span v-show="video.videoId===store.autoVideoList[0].videoId" class="line"></span>
       </div>
        <div v-if="store.autoVideoList.length>10" v-show="!showMoreVideoFlag" class="show-video-btn" @click="showMoreVideoFlag=true">展开</div>
        <div  v-show="showMoreVideoFlag" class="autoPlayVideo2-item" v-for="video in store.autoVideoList.slice(10,20)" :key="video.videoId" :class="{lineFlag: video.videoId===store.autoVideoList[0].videoId}">
         <span class="autoPlayVideo2-item-left" @click="intoVideo(video)" @mousemove="videoMouseover(video.videoId)" @mouseleave="videoMouseleave(video.videoId)">
          <img class="autoPlayVideo2-cover" :src="video.coverAddress">
          <video :src="video.videoAddress"
          :poster="video.coverAddress"
          :id="video.videoId"
          preload="none"
          disablePictureInPicture
           muted
           loop
           ></video>
           <div v-if="currentHoverId === video.videoId && isPlaying" class="hover-danmaku-overlay">
             <hoverDanmaku :list="danmakuList" :getCurrentTime="getDanmakuTime" :player="danmakuPlayer" :openFlag="true" />
           </div>
           <span class="autoPlayVideo2-videoTime">{{ video.videoTime }}</span>
          <button type="button" class="auto-play-video-item-wait-watch" :class="{ 'is-done': video.waitWatch===1 }" :title="video.waitWatch===1?'已加入稍后观看':'加入稍后观看'" :aria-label="video.waitWatch===1?'移出稍后观看':'加入稍后观看'" :aria-pressed="video.waitWatch===1" @click.stop="waitWatch(video.videoId)">
            <svg viewBox="0 0 24 24" aria-hidden="true">
              <path v-if="video.waitWatch===1" d="m6 12 4 4 8-8"/>
              <template v-else><circle cx="12" cy="12" r="8"/><path d="M12 7v5l3 2"/></template>
            </svg>
          </button>
         </span>
         <span class="autoPlayVideo2-item-right">
        <el-tooltip
          popper-class="custom-tooltip"
          class="dynamicContent-item-tooltip"
          effect="light"
          :show-after="300"
          :content="video.videoTitle"
          placement="left"
          :offset="24"
          :show-arrow="false"
          :hide-after="0"
        >
        <span @click="intoVideo(video)" class="autoPlayVideo2-item-title">{{ video.videoTitle }}</span>
        </el-tooltip>
        <UserHoverCard :user-id="Number(video.userId) || 0" :avatar="video.ownerAvatar || video.avatarAddress || ''" :nickname="video.userName || ''" :avatar-size="24">
          <template #reference>
            <span @click="openHome(1,video.userId)" class="autoPlayVideo2-item-right-username-container">
                <img class="img1 avatar" :src="video.ownerAvatar || video.avatarAddress || '/img/avatar-default.png'" alt="">
                <span class="autoPlayVideo2-item-right-username">{{ video.userName }}</span>
            </span>
          </template>
        </UserHoverCard>
        <span class="autoPlayVideo2-item-right-videoinfo-container">
            <img class="img1" src="/img/播放量灰.png">
            <span class="autoPlayVideo2-item-right-playNumber">{{ video.videoPlayNumber }}</span>
            <img class="img2" src="/img/弹幕灰.png">
            <span class="autoPlayVideo2-item-right-scrollNumber">{{ video.videoScrollingNumber }}</span>
        </span>
         </span>
         <span v-show="video.videoId===store.autoVideoList[0].videoId" class="line"></span>
       </div>
       <div v-if="store.autoVideoList.length>10" v-show="showMoreVideoFlag" class="show-video-btn" @click="showMoreVideoFlag=false">收起</div>
  </div>
</template>

<script>
import UserHoverCard from '../components/UserHoverCard.vue';
import { onMounted, ref, watch } from 'vue';
import apiClient from "../api/video/detail";
import {useGlobalStore} from "../store/store";
import { navigateToVideo } from "../services/watchTogetherBridge";
import { ElMessage } from "element-plus";
import hoverDanmaku from '../utils/hoverDanmaku.vue';
import { useHoverDanmaku } from '../composables/useHoverDanmaku';
export default {
    name: "autoPlayVideo2",
    components: { UserHoverCard, hoverDanmaku },
    setup(){
        const store = useGlobalStore();
        const setAutoPlayVideoList=ref(false);
        const showMoreVideoFlag=ref(false);
        let videoAutoPlayTIme={};
        const danmaku = useHoverDanmaku();
        const danmakuList = danmaku.list;
        const danmakuPlayer = danmaku.player;
        const getDanmakuTime = danmaku.getCurrentTime;
        const loadDanmaku = danmaku.load;
        const startDanmakuClock = danmaku.startClock;
        const stopDanmakuClock = danmaku.stopClock;
        const resetDanmaku = danmaku.reset;
        const attachDanmaku = danmaku.attach;
        const currentHoverId = ref(null);
        const isPlaying = ref(false);

        onMounted(() => {
            setAutoPlayVideoList.value=JSON.parse(localStorage.getItem("autoPlayVideoList")) || false;
        });

        // 监听localStorage中是否有自动播放列表
        watch(setAutoPlayVideoList,(newValue)=>{

            localStorage.setItem("autoPlayVideoList",newValue);
            store.setAutoPlayVideoList(newValue);
            
        })

        watch(()=>store.AutoPlayVideoList,()=>{
            setAutoPlayVideoList.value=store.AutoPlayVideoList;
        }, {deep: true})


         //添加到待看清单
         async function waitWatch(videoId) {
            try {

                if(store.userId===null)
                {
                store.setLoginDialogVisibleFlag(true);    
                return;
                } 


                let dynamicDto={
                    videoId: videoId,
                    userId: store.userId,
                }
                const response = await apiClient.put(
                "/dynamic/updateWaitWatch",dynamicDto,
                    {
                    headers: {
                    "Content-Type": "application/json",
                    "Authorization": store.token,
                },        
                }
                );
                if (response.data.code === 1) {
                let added = false;
                const updatedVideos = store.autoVideoList.map((item) => {
                    if (item.videoId === videoId && item.waitWatch === 0) {
                    added = true;
                    return { ...item, waitWatch: 1 }; // 创建一个新的对象并修改 waitWatch
                    } else if (item.videoId === videoId && item.waitWatch === 1) {
                    return { ...item, waitWatch: 0 };
                    }
                    return item; // 保留原始对象
                });
                store.autoVideoList.length = 0; // 清空原数组
                store.setAutoVideoList(updatedVideos); // 重新赋值
                ElMessage({
                    message: added ? "已加入稍后观看" : "已从稍后观看中移除",
                    type: "success",
                    duration: 1700,
                });
                }
                else{
                ElMessage({
                    message: response.data.msg,
                    type: "warning",
                    duration: 1700,
                });
                }
            } catch (error) {

            }
        }

        function videoMouseover(id) {
            currentHoverId.value = id;
            const _vp = document.getElementById(id);
            isPlaying.value = !!(_vp && !_vp.paused);
            loadDanmaku(parseInt(String(id)));
            // 清除之前的定时器，防止重复触发
            if (videoAutoPlayTIme[id]) {
                clearTimeout(videoAutoPlayTIme[id]);
            }

            // 延迟播放视频
            videoAutoPlayTIme[id] = setTimeout(async () => {
                const video = document.getElementById(id);
                if (video && !video.getAttribute("src")) {
                    try {
                        const result = await apiClient.get(`/video/${parseInt(id)}`);
                        if (!videoAutoPlayTIme[id]) return;
                        const row = result.data.data;
                        video.src = row.source === 1 ? row.remoteUrl : row.playUrl;
                    } catch { return; }
                }
                if(video) {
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
            }, 700);  // 1秒后播放视频
        }

        function videoMouseleave(id) {
            currentHoverId.value = null;
            isPlaying.value = false;
            // 清除之前的视频播放定时器
            clearTimeout(videoAutoPlayTIme[id]);
            videoAutoPlayTIme[id] = null;

            const video = document.getElementById(id);
            if(video) {
              if (!video.paused) {
                video.pause();
              }
              try { video.currentTime = 0; } catch (e) {}
            }
            stopDanmakuClock();
            resetDanmaku();
        }

//进入视频播放页面，房内则由一起看面板统一处理切换
        function intoVideo(video){
            navigateToVideo(video);
        }

        //打开我的主页
        function openHome(menu,id){
          window.open(
          `./home?homeMenu=${menu}&userId=${id}`,
          "_blank",
        );
        }


        return {
         store,
         setAutoPlayVideoList,
         waitWatch,
         videoMouseover,
         videoMouseleave,
         intoVideo,
         showMoreVideoFlag,
         openHome,
         currentHoverId,
         isPlaying,
         danmakuList,
         getDanmakuTime,
         danmakuPlayer,
        }
    }

}
</script>

<style lang="scss" scoped>

*{
    margin: 0;
    padding: 0;
    box-sizing: border-box;
 }

 .autoPlayVideo2-container{
    position: relative;
    top: -346px;
    left: 739.5px;
 }

 .autoPlayVideo2-title{
    position: absolute;
    top: -33px;
    font-size: 14.5px;
 }

 .autoPlayVideo2-item{
    position: relative;
    width: 350px;
    height: 82.5px;
    margin-bottom: 9px;
    .autoPlayVideo2-cover{
        width: 141px;
        height: 80px;
        border-radius: 6px;
        object-fit: cover;
        cursor: pointer;
        z-index: 10;
        transition: all 0.3s ease;
    }
    .autoPlayVideo2-videoTime{
        position: absolute;
        font-size: 13px;
        color: white;
        display: flex;
        justify-content: center;
        align-items: center;
        padding: 1px 3px;
        background-color: rgba(0,0,0,0.5);
        border-radius: 3px;
        left: 94.5px;
        top: 54px;
        transition: all 0.3s ease;
    }
    video{
        position: absolute;
        width: 141px;
        height: 80px;
        border-radius: 6px;
        left: 0;
        cursor: pointer; 
        z-index: -5;
        visibility: hidden;
    }
 }

 .autoPlayVideo2-item-left{
     position: absolute;
     width: 141px;
     height: 80px;
 }
 .autoPlayVideo2-item-left:hover{
        .autoPlayVideo2-videoTime{
            opacity: 0;
        }
        .auto-play-video-item-wait-watch{
        transition-delay: 0.3s;
        visibility: visible;
        opacity: 1;
        pointer-events: auto;
       }

       video{
          visibility: visible;
          background-color: #000000;
       }

       .autoPlayVideo2-cover{
          transition-delay: 0.3s;
          visibility: hidden;
          
       }

}

.auto-play-video-item-wait-watch{
    position: absolute;
    left: 8px;
    bottom: 8px;
    display: flex;
    justify-content: center;
    align-items: center;
    width: 32px;
    height: 32px;
    padding: 0;
    border: 1px solid rgba(255, 255, 255, .4);
    border-radius: 50%;
    background-color: rgba(16, 30, 27, .68);
    color: #fff;
    box-shadow: 0 2px 8px rgba(0, 0, 0, .2);
    backdrop-filter: blur(8px);
    transition: opacity .2s ease, background-color .2s ease, transform .2s ease;
    visibility: hidden;
    opacity: 0;
    pointer-events: none;
    cursor: pointer;

    svg{
        width: 18px;
        height: 18px;
        fill: none;
        stroke: currentColor;
        stroke-width: 2;
        stroke-linecap: round;
        stroke-linejoin: round;
    }

}

.auto-play-video-item-wait-watch:hover{
    background-color: rgba(16, 30, 27, .9);
    transform: translateY(-1px);
    transition: all 0.3s ease;
}

.auto-play-video-item-wait-watch.is-done{
    border-color: rgba(255, 255, 255, .4);
    background-color: rgba(240, 252, 248, .4);
    color: var(--brand-hover);
}

.auto-play-video-item-wait-watch.is-done:hover{
    background-color: rgba(240, 252, 248, .9);
    transition: all 0.3s ease;
}

.auto-play-video-item-wait-watch:focus-visible{
    outline: 2px solid #fff;
    outline-offset: 3px;
}

.autoPlayVideo2-videoList{
    position: absolute;
    top: -37px;
    user-select: none;
    font-size: 13.5px;
    left: 260px;
    cursor: pointer;
    color: #8D9794;
    transition: all 0.3s ease;

    &.is-on{
        color: #0FA68E;
    }

    .custom-switch1 {
        --el-switch-on-color: var(--brand);
        --el-switch-off-color: #C6CFCC;
        --el-switch-width: 40px !important; /* 修改宽度 */
        --el-switch-height: 22px; /* 修改高度 */
        --el-switch-border-radius: 11px;
    }
    
}

.autoPlayVideo2-item-right{
    position: relative;
    .autoPlayVideo2-item-title{
        cursor: pointer;
        position: absolute;
        color: black;
        font-size: 15px;
        width: 200px;
        left: 151px;
        line-height: 19px;
        transition: color 0.3s;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
        text-overflow: ellipsis;
        word-break: break-all;
        line-break: anywhere;
    }
    .autoPlayVideo2-item-title:hover{
        color: #0FA68E;
        transition: all 0.3s ease;
}
}

.autoPlayVideo2-item-right-username-container{
   position: relative;
   cursor: pointer;
   img{
      width: 15px;
      height: 12.5px;
      position: absolute;
      left: 152.5px;
      top: 45px;
      transition: all 0.3s ease;
   }
   .img2{
    opacity: 0;
   }
   .autoPlayVideo2-item-right-username{
       position: absolute;
       color: #8D9794;
       display: -webkit-box;
       left: 171px;
       top: 43px;
        -webkit-line-clamp: 1;
        -webkit-box-orient: vertical;
        overflow: hidden;
        text-overflow: ellipsis;
        transition: all 0.3s ease;
        word-break: break-all;
        line-break: anywhere;
        font-size: 12px;
        width: 170px;
   }
  
   
}

.autoPlayVideo2-item-right-username-container:hover{
    .img1{
       opacity: 0;
     }
     .img2{
        opacity: 1;
     }
     .autoPlayVideo2-item-right-username{
          color: #0FA68E;
     }
}

.autoPlayVideo2-item-right-videoinfo-container{
    position: absolute;
    width: 200px;
    left: 152px;
    top: 61px;
    color: #8D9794;
    font-size: 13px;
    img{
        width: 15px;
        height: 12.5px;
    }
    .img1{
        transform: translate(0.5px, 3px);
    }
    .img2{
        transform: translate(20px, 3px);
    }
    .autoPlayVideo2-item-right-playNumber{
 
       display: inline-block;
       transform: translate(6px, 2px);
        
    }

    .autoPlayVideo2-item-right-scrollNumber{
        display: inline-block;
        left: 100px;
        transform: translate(25px, 2px);
    }
}

.line{
    display: inline-block;
    width: 100%;
    height: 1px;
    background-color: #E0E5E3;
    transform: translate(0px, 79px);
}

.lineFlag{
    margin-bottom: 32px;
}

.show-video-btn{
    position: relative;
    width: 350px;
    height: 42px;
    left: 0px;
    top: 3px;
    border-radius: 6px;
    cursor: pointer;
    background-color: #EFF3F2;
    color: #1C2321;
    line-height: 42px;
    font-size: 11.5px;
    text-align: center;
    user-select: none;
    transition: all 0.3s ease;

}

.show-video-btn:hover{
    background-color: #E0E5E3;
    transition: all 0.3s ease;
}
.hover-danmaku-overlay {
  position: absolute;
  inset: 0;
  z-index: 20;
  pointer-events: none;
  overflow: hidden;
}
</style>