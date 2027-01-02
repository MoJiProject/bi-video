<template>
   <div class="auto-play-video-container" :class="{ 'into-video-all-display-ing': propss.intoVideoAllDisplayIngFlag }">
       <div class="auto-play-video-header">
          <img @click="openHome(1,store.selectUpVideo.upUser?.id)" class="auto-play-video-avatar" :src="store.selectUpVideo.upUser?.avatarAddress">
          <span @click="openHome(1,store.selectUpVideo.upUser?.id)" class="auto-play-video-username" :class="{ 'rainbow-name': store.selectUpVideo.upUser?.nameColor === store.userNameColorRainbow }" :style="store.selectUpVideo.upUser?.nameColor && store.selectUpVideo.upUser?.nameColor !== store.userNameColorRainbow ? { color: store.selectUpVideo.upUser.nameColor } : {}">{{ store.selectUpVideo.upUser?.userName }}</span>
          <UserHoverCard :user-id="Number(store.selectUpVideo.upUser?.id) || 0" :avatar="store.selectUpVideo.upUser?.avatarAddress || ''" :nickname="store.selectUpVideo.upUser?.userName || ''" :avatar-size="32" :teleported="false">
            <template #reference>
              <span class="auto-play-video-hover-trigger" @click="openHome(1,store.selectUpVideo.upUser?.id)"></span>
            </template>
          </UserHoverCard>
         <span v-show="store.selectUpVideo?.isFansFlag===0" class="auto-play-video-follow" v-debounce="300" @click="store.setAddFollowFlag(1)"> <FollowIcon :size="12" /> 关注</span>
         <span v-show="store.selectUpVideo?.isFansFlag===1" class="auto-play-video-delete-follow" v-debounce="300" @click="store.setAddFollowFlag(2)">已关注</span>
         <button type="button" class="auto-play-video-replay" @click="store.setReVideoPlayerFlag(true)">
            <img src="/img/重播灰.png">
            <span>重播</span>
         </button>
         <div class="auto-play-video-operation">
            <span class="auto-play-video-operation1" v-debounce="300" @click="waitLike">
                <img :src="propss.likeVideoClickFlag ? '/img/点赞青.png' : '/img/点赞灰.png'">
                <span class="auto-play-video-like-label" :style="{color: propss.likeVideoClickFlag? 'var(--brand)':'white'}">点赞</span></span>
            <span class="auto-play-video-operation3" @click="store.setLTCAFlag(3)">
                <img v-show="!propss.videoCollectClickFlag" src="/img/收藏灰.png">
                <img v-show="propss.videoCollectClickFlag" src="/img/收藏青.png">
                <span style="margin-left: 1px;" :style="{color: propss.videoCollectClickFlag? 'var(--brand)':'white'}">收藏</span></span>
            <span ref="shareTrigger" class="auto-play-video-operation4" @click="shareHoverF2()" @mouseleave="shareHoverF(false)">
                <img v-show="!propss.videoShareClickFlag" src="/img/分享灰.png">
                <img v-show="propss.videoShareClickFlag" src="/img/分享青.png">
                <span style="margin-left: 1px;" :style="{color: propss.videoShareClickFlag? 'var(--brand)':'white'}">分享</span></span>
            <Teleport to="body" :disabled="propss.intoVideoAllDisplayIngFlag">
              <div v-show="shareHover&&store.shareHover" class="video-share-container" :style="!propss.intoVideoAllDisplayIngFlag ? sharePopupStyle : undefined" @mouseover="shareHoverF(true)" @mouseleave="shareHoverF(false)"><videoShareC :share-hover="shareHover" :height-flag="true"/></div>
            </Teleport>
            </div>
       </div>
       <div class="auto-play-video-body">
        <div v-show="propss.intoVideoAllDisplayIngFlag" class="auto-play-video-body-video-recommend">相关推荐</div>
           <div v-show="!propss.intoVideoAllDisplayIngFlag" class="auto-play-video-item"  v-for="video in store.autoVideoList.slice(0,6)" :key="video.videoId" @click="intoVideo(video)">
               <span @mousemove="videoMouseover(video.videoId+'auto1')" @mouseleave="videoMouseleave(video.videoId+'auto1')">
                <div v-show="video.videoId===store.autoVideoList[0].videoId&&store.AutoPlayVideoList" class="cancel-auto-play-video" @click.stop="cancelAutoPlayVideo">
                   取消连播
                </div>
                <div v-show="video.videoId===store.autoVideoList[0].videoId&&store.AutoPlayVideoList" class="black-auto-play-video"></div>
                <div v-show="video.videoId===store.autoVideoList[0].videoId&&store.AutoPlayVideoList" class="loader">
                    <svg viewBox="0 0 100 100">
                        <circle cx="50" cy="50" r="45"></circle>
                    </svg>
                   <div class="loader-inner">
                    <img src="/img/播放白.png">
                   </div>
                   <div class="black-border"></div>
                </div>
                <button type="button" class="auto-play-video-item-wait-watch" :class="{ 'is-done': video.waitWatch===1 }" :title="video.waitWatch===1?'已加入稍后观看':'加入稍后观看'" :aria-label="video.waitWatch===1?'移出稍后观看':'加入稍后观看'" :aria-pressed="video.waitWatch===1" @click.stop="waitWatch(video.videoId)">
                    <svg viewBox="0 0 24 24" aria-hidden="true">
                        <path v-if="video.waitWatch===1" d="m6 12 4 4 8-8"/>
                        <template v-else><circle cx="12" cy="12" r="8"/><path d="M12 7v5l3 2"/></template>
                    </svg>
                </button>
                <img class="auto-play-video-item-cover" :src="video.coverAddress">
                <video :src="video.videoAddress"
                :poster="video.coverAddress"
                        class="auto-play-video-item-video"
                        :id="video.videoId+'auto1'"
                        preload="none"
                        disablePictureInPicture
                        muted
                        loop
                ></video>
                <div v-if="currentHoverId === video.videoId + 'auto1' && isPlaying" class="hover-danmaku-overlay">
                  <hoverDanmaku :list="danmakuList" :getCurrentTime="getDanmakuTime" :player="danmakuPlayer" :openFlag="true" />
                </div>
                <span class="auto-play-video-item-title">{{ video.videoTitle }}</span>
               </span>
           </div>
           <div v-show="propss.intoVideoAllDisplayIngFlag" class="auto-play-video-item" v-for="video in store.autoVideoList.slice(0,6)" :key="video.videoId" @click.stop="intoVideo(video)">
               <span @mousemove="videoMouseover(video.videoId+'auto2')" @mouseleave="videoMouseleave(video.videoId+'auto2')">
                <div v-show="video.videoId===store.autoVideoList[0].videoId&&store.AutoPlayVideoList" class="cancel-auto-play-video" @click.stop="cancelAutoPlayVideo">
                   取消连播
                </div>
                <div v-show="video.videoId===store.autoVideoList[0].videoId&&store.AutoPlayVideoList" class="black-auto-play-video"></div>
                <div v-show="video.videoId===store.autoVideoList[0].videoId&&store.AutoPlayVideoList" class="loader">
                    <svg viewBox="0 0 100 100">
                        <circle cx="50" cy="50" r="45"></circle>
                    </svg>
                   <div class="loader-inner">
                    <img src="/img/播放白.png">
                   </div>
                   <div class="black-border"></div>
                </div>
                <button type="button" class="auto-play-video-item-wait-watch" :class="{ 'is-done': video.waitWatch===1 }" :title="video.waitWatch===1?'已加入稍后观看':'加入稍后观看'" :aria-label="video.waitWatch===1?'移出稍后观看':'加入稍后观看'" :aria-pressed="video.waitWatch===1" @click.stop="waitWatch(video.videoId)">
                    <svg viewBox="0 0 24 24" aria-hidden="true">
                        <path v-if="video.waitWatch===1" d="m6 12 4 4 8-8"/>
                        <template v-else><circle cx="12" cy="12" r="8"/><path d="M12 7v5l3 2"/></template>
                    </svg>
                </button>
                <img class="auto-play-video-item-cover" :src="video.coverAddress">
                <video :src="video.videoAddress"
                :poster="video.coverAddress"
                        class="auto-play-video-item-video"
                        :id="video.videoId+'auto2'"
                        preload="none"
                        disablePictureInPicture
                        muted
                        loop
                ></video>
                <div v-if="currentHoverId === video.videoId + 'auto2' && isPlaying" class="hover-danmaku-overlay">
                  <hoverDanmaku :list="danmakuList" :getCurrentTime="getDanmakuTime" :player="danmakuPlayer" :openFlag="true" />
                </div>
                <span class="auto-play-video-item-title">{{ video.videoTitle }}</span>
               </span>
           </div>
       </div>
   </div>
</template>

<script>
import UserHoverCard from '../components/UserHoverCard.vue';
import FollowIcon from '../components/FollowIcon.vue';
import { reactive, onMounted, onBeforeUnmount, ref, watch } from "vue";
import apiClient from "../api/video/detail";
import { useGlobalStore } from "../store/store";
import videoShareC from '../utils/videoShare.vue';
import { navigateToVideo } from '../services/watchTogetherBridge';
import { videoMessage as ElMessage } from "../utils/videoMessage";
import hoverDanmaku from '../utils/hoverDanmaku.vue';
import { useHoverDanmaku } from '../composables/useHoverDanmaku';
export default {
    name: "autoPlayVideo",
    props:{
      
        intoVideoAllDisplayIngFlag:{
            type:Boolean,
        },
        likeVideoClickFlag:{
            type:Boolean,
        },
        videoShareClickFlag:{
            type:Boolean,
        },
        videoCollectClickFlag:{
            type:Boolean,
        }
    },
    components:{
      videoShareC,
       UserHoverCard,
       FollowIcon,
       hoverDanmaku,
     },
    setup(props){

        const propss=reactive(props);
        const store=useGlobalStore();
        const videoList=reactive([]);
        const setAutoPlayVideoListLocal=ref(false);
        let videoAutoPlayTIme={};
        const shareHover=ref(false);
        const shareTrigger=ref(null);
        const sharePopupStyle=ref({});
        let delayShareTime = null;
        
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

        function updateSharePopupPosition(){
            if(propss.intoVideoAllDisplayIngFlag || !shareTrigger.value) return;

            const rect=shareTrigger.value.getBoundingClientRect();
            const popupWidth=Math.min(500, window.innerWidth - 32);
            const popupMaxHeight=Math.min(320, window.innerHeight - 32);
            const left=Math.max(16, Math.min(rect.right - popupWidth, window.innerWidth - popupWidth - 16));
            const top=Math.max(16, Math.min(rect.bottom + 8, window.innerHeight - popupMaxHeight - 16))+50;
            sharePopupStyle.value={
                position:'fixed',
                zIndex:10000,
                top:`${top}px`,
                right:'auto',
                bottom:'auto',
                left:`${left}px`,
                width:`${popupWidth}px`,
                maxHeight:`${popupMaxHeight}px`,
                overflowY:'auto',
                transform:'none',
            };
        }

        onMounted(()=>{
            window.addEventListener('resize', updateSharePopupPosition);
            window.addEventListener('scroll', updateSharePopupPosition, true);
        });
        onBeforeUnmount(()=>{
            window.removeEventListener('resize', updateSharePopupPosition);
            window.removeEventListener('scroll', updateSharePopupPosition, true);
            clearTimeout(delayShareTime);
        });

       
        onMounted(async()=>{
            store.setAutoPlayVideoList(JSON.parse(localStorage.getItem("autoPlayVideoList")) || false);
            await getUserIp();
            getVideoPageByVideo();
        })

// token 由 /auth/login 返回后存在本地，这里不再向后端要 IP + token
       async function getUserIp(){
           store.setUserIp("0.0.0.0");
       }

        //获取视频列表
        async function getVideoPageByVideo(){

            try {
                const urlParams = new URLSearchParams(window.location.search);
                let videoId = urlParams.get("videoId");
                videoId=videoId.replace("BV","");

                if(videoId===null||videoId.length===0)
                    return;

                let videos={
                    id: videoId,
                    userId: store.userId||0,
                }
                const response=await apiClient.post("/video/getVideoPageByVideo",videos);
                if(response.data.code===1)
               {
                videoList.length=0;
                  Object.assign(videoList,response.data.data);
                  store.setAutoVideoList(response.data.data);
                  currentHoverId.value = null;
                  stopDanmakuClock();
               }                
            } catch (error) {
                
            }
        }

        //点赞
        let ctrlAwaitTimeFlag=true;
        function waitLike(){
            if(ctrlAwaitTimeFlag){
                ctrlAwaitTimeFlag=false;
                store.setLTCAFlag(1);
                setTimeout(() => {
                    ctrlAwaitTimeFlag=true;
                }, 300);
            }
        }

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

        //进入视频播放页面，房内则由一起看面板统一处理切换
        function intoVideo(video){
            navigateToVideo(video);
        }    

        //取消连播
        function cancelAutoPlayVideo(){
            localStorage.removeItem("autoPlayVideoList");
            store.setAutoPlayVideoList(false)
        }

        function videoMouseover(id) {
            currentHoverId.value = id;
            const _vp = document.getElementById(id);
            isPlaying.value = !!(_vp && !_vp.paused);
            const vid = parseInt(String(id).replace(/auto[12]/, ''));
            loadDanmaku(vid);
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

        let getVideoPageByVideoFlag=true;
        watch(()=>store.userId,async()=>{

            if(store.userId!==null&&getVideoPageByVideoFlag)
           {
            getVideoPageByVideoFlag=false;
            getVideoPageByVideo();
          }
        })

        watch(() => store.selectUpVideo, () => {
          getVideoPageByVideo();
        }, { deep: true });

         //延时分享窗
        function shareHoverF(flag){
        if(flag)
        {
            clearTimeout(delayShareTime);
            delayShareTime=setTimeout(()=>{
            updateSharePopupPosition();
            shareHover.value=true;
            store.setShareHover(true);   
            },300)
        }
            else{
            clearTimeout(delayShareTime);
            if(store.shareVideoFocusFlag)
            return;
            delayShareTime=setTimeout(() => {
            shareHover.value=false;
            store.setShareHover(false);   
            },300);
            }
        
        }

        function shareHoverF2(){
            if(store.shareHover)
                {
                    store.setShareHover(false);
                    shareHover.value=false;
                }
            else
                {
                    updateSharePopupPosition();
                    store.setShareHover(true);
                    shareHover.value=true;
                }
        }

        //打开我的主页
        function openHome(menu,id){
          window.open(
          `./home?homeMenu=${menu}&userId=${id}`,
          "_blank",
        );
        }

        return{
            videoList,
            setAutoPlayVideoListLocal,
            store,
            ctrlAwaitTimeFlag,
            waitLike,
            waitWatch,
            propss,
            intoVideo,
            cancelAutoPlayVideo,
            videoMouseover,
            videoMouseleave,
            currentHoverId,
            isPlaying,
            danmakuList,
            getDanmakuTime,
            danmakuPlayer,
            shareHover,
            shareHoverF,
            shareTrigger,
            sharePopupStyle,
            openHome,
            shareHoverF2,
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

.auto-play-video-container{

    position: relative;
    width: 595px;
    height: 328px;
    background-color: #000000;
    left: 50%;
    top: 34px;
    cursor: pointer;
    transform: translate(-50%);

    .auto-play-video-header{

        position: relative;
        top: 0;
        left: 0;
        z-index: 1001;
        .auto-play-video-avatar{
            width: 48.78px;
            height: 48.78px;
            border-radius: 50%;
            cursor: pointer;
            border: 2px solid hsla(0, 0%, 100%, .6);

        }
        .auto-play-video-avatar:hover{
            border: 2px solid #0FA68E;
            transition: all 0.3s ease;
}

        .auto-play-video-username{
            position: absolute;
            top: -3px;
            color: white;
            font-size: 13px;
            left: 65px;
            cursor: pointer;
        }

        .auto-play-video-username:hover{
            color: #6af5de;
            transition: all 0.3s ease;
}

        .auto-play-video-follow{
            position: absolute;
            z-index: 1000;
            width: 114px;
            height: 25px;
            border: 1px solid #0FA68E;
            background-color: #0FA68E;
            color: white;
            font-size: 12px;
            cursor: pointer;
            display: flex;
            justify-content: center;
            border-radius: 3px;
            line-height: 24px;
            top: 21.5px;
            left: 136px;
            transition: all 0.3s ease;
            img{
             width: 11px;
             height: 11px;
             margin-left: 6px;
             margin-right: 5px;
             transform: translateY(6px);
            }
        }

        .auto-play-video-follow:hover{
            background-color: #0cbeff;
            transition: all 0.3s ease;
}

        .auto-play-video-delete-follow{
            position: absolute;
            width: 74px;
            height: 25.5px;
            background: hsla(0, 0%, 100%, .2);
            color: white;
            font-size: 11.5px;
            cursor: pointer;
            display: flex;
            justify-content: center;
            align-items: center;
            border-radius: 3px;
            top: 21.5px;
            left: 136px;
            transition: all 0.3s ease;
        
        }
        .auto-play-video-delete-follow:hover{
            background: hsla(0, 0%, 100%, .3);
            transition: all 0.3s ease;
}

        .auto-play-video-replay{
            position: absolute;
            left: 329px;
            top: 12px;
            width: 20px;
            height: 34px;
            cursor: pointer;
            img{
             width: 17px;
             height: 18px;
            }
            span{
              position: absolute;
              color: hsla(0, 0%, 100%, .9);              
              left: -1px;
              top: 24px;
              font-size: 10px;
            }
        }

        .auto-play-video-operation{
            position: absolute;
            left: 375px;
            top: 10px;
            border-left: 1px solid #121212;
            display: flex;
            justify-content: right;
            font-size: 10px;
            z-index: 1000;
            line-height: 15px;
            color: hsla(0, 0%, 100%, .9);
            .auto-play-video-operation1{
                margin-left: 18px;
                cursor: pointer;

                .auto-play-video-like-label{
                    font-size: 12px;
                    font-weight: 400;
                    line-height: 15px;
                }

                img{
                    width: 17px;
                    height: 17px;
                    object-fit: contain;
                    vertical-align: middle;
                }
            }
            .auto-play-video-operation3{
                margin-left: 25px;
                cursor: pointer;

                img{
                    width: 20px;
                    height: 19px;
                    margin-left: 1px;
                    margin-bottom: 1px;
                }
            }
            .auto-play-video-operation4{
                margin-left: 25px;
                cursor: pointer;

                img{
                    width: 20px;
                    height: 18px;
                    margin-left: 1px;
                    margin-bottom: 3px;
                }
            } 
        }
    }

    .auto-play-video-body {
    position: relative;
    width: 100%;
    top: -15px;
    left: 0px;
    display: flex;
    flex-wrap: wrap; /* 自动换行 */
    justify-content: space-between; /* 子元素均匀分布 */
    gap: 12px; /* 增加间距 */

}

.auto-play-video-item {
    position: relative;
    width: calc((100% - 24px) / 3); /* 每行 3 个，减去间距 */
    height: 119px;
    margin-bottom: -3px; /* 每行元素之间的间距 */
}

.auto-play-video-item span {
    cursor: pointer;
    color: white;
    font-size: 12px;
    .cancel-auto-play-video{
        position: absolute;
        background: hsla(0, 0%, 100%, .4);
        border-radius: 4px;
        color: #fff;
        cursor: pointer;
        font-size: 11px;
        height: 20px;
        line-height: 20px;
        left: 7px;
        top: 33px;
        text-align: center;
        width: 56px;
        z-index: 1000;
    }
    .black-auto-play-video{
        position: absolute;
        background-color: rgba(0, 0, 0, 0.4);
        width: 188px;
        height: 119px;
        top: 25px;
        z-index: 999;
    }
}   

.auto-play-video-item span .auto-play-video-item-cover {
    position: absolute;
    border-radius: 5px;
    width: 188px; /* 自适应宽度 */
    height: 119px; /* 高度根据图片比例自动调整 */
    transition: all 0.3s ease;
    object-fit: cover;
    border: 1px solid rgba(0, 0, 0, 0);
    z-index: 10;
}

.auto-play-video-item span .auto-play-video-item-video {
    position: relative;
    border-radius: 5px;
    width: 188px; /* 自适应宽度 */
    height: 119px; /* 高度根据图片比例自动调整 */
    border: 1px solid rgba(0, 0, 0, 0);
    background-color: #000000;
    visibility: hidden;
    z-index: 0;
}

.auto-play-video-item span .auto-play-video-item-title {
    transform: translate(10px, -24px);
    position: absolute;
    text-overflow: ellipsis;
    width: 170px; /* 自适应宽度 */
    font-size: 12px;
    height: 15px;
    text-shadow: 0 0 1px #000000;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    word-wrap: break-word;
    -webkit-line-clamp: 1; 
    overflow: hidden;
    transition: all 0.3s ease;
    z-index: 100;
}

.auto-play-video-item span:hover .auto-play-video-item-cover {
    transition-delay: 0.3s;
    opacity: 0;
}

.auto-play-video-item span:hover .auto-play-video-item-video {
    visibility: visible;
    border: 1px solid white;
    transition: all 0.3s ease;
}

.auto-play-video-item span:hover .auto-play-video-item-title {
    transform: translate(10px, -40px);
    height: 30px;
    -webkit-line-clamp: 2;
    transition: all 0.3s ease;
}

}

.auto-play-video-item-wait-watch{
    position: absolute;
    right: 8px;
    top: 8px;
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
    z-index: 1000;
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

.auto-play-video-item span:hover .auto-play-video-item-wait-watch{
    transition-delay: 0.3s;
    visibility: visible;
    opacity: 1;
    pointer-events: auto;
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

.into-video-all-display-ing{
    position: relative;
    width: 100%;
    height: 390px;
    transform: translate(-50%,40%);
    .auto-play-video-header{
        .auto-play-video-avatar{
            width: 59px;
            height: 59px;
        }
        .auto-play-video-username{
            left: 78px;
        }
        .auto-play-video-follow{
            left: 164px;
            height: 32px;
            align-items: center;
            font-size: 13px;
            img{
                transform: translateY(0px);
                margin-left: 3px;
                width: 12px;
                height: 12px;
            }
        }
        .auto-play-video-delete-follow{
            width: 90px;
            left: 164px;
            height: 32px;
            align-items: center;
            font-size: 13px;
            img{
                transform: translateY(0px);
                margin-left: 3px;
                width: 12px;
                height: 12px;
            }
        }
        .auto-play-video-replay{
            left: 680px;
            transform: scale(1.15);
        }
        .auto-play-video-operation{
            left: 760px;
            transform: scale(1.15);
            span{
                margin-left: 0.5px;
            }
            img{
                margin-right: 7px;
            }
        }

    }

    .auto-play-video-body {
           
        transform: translateY(45px);
        width: 100%;

        .auto-play-video-body-video-recommend{
            position: absolute;
            color: white;
        }
        .auto-play-video-item {
            margin-top: 10px;
            width: calc((100% - 105px) / 4); /* 每行 3 个，减去间距 */
            height: 124px;
            margin-bottom: 28px;
            .auto-play-video-item-title{
            transform: translate(10px, -26px);
            width: 220px; /* 自适应宽度 */
            font-size: 13px;
           }
        
            span{
             .cancel-auto-play-video{
              transform: scale(1.2);
              left: 15px;
              top: 35px;
        
             }
             .black-auto-play-video{
                width: 239px;
                height: 145px;
                top: 25px;
             }
             .loader{
                transform: scale(1.2) rotate(-93deg);
                left: 90px;
                top: 75px;
             }

            }

        }

        .auto-play-video-item:hover{
            .auto-play-video-item-title{
                transform: translate(10px, -44px);
                height: 34px;
            } 
        }

        .auto-play-video-item span .auto-play-video-item-cover {
            width: 239px; /* 高度根据图片比例自动调整 */
            height: 145px;
            object-fit: cover;
          
        }

        .auto-play-video-item span .auto-play-video-item-video {
            width: 239px; /* 自适应宽度 */
            height: 145px; /* 高度根据图片比例自动调整 */
        }

        .auto-play-video-item-wait-watch{
            transform: scale(1.15);
            z-index: 1000;
        }

        .auto-play-video-item span:hover .auto-play-video-item-cover {
            transition-delay: 0.3s;
            opacity: 0;
        }

        .auto-play-video-item span:hover .auto-play-video-item-video{
            visibility: visible;
            border: 1px solid white;
            transition: all 0.3s ease;
}
    
            

    }

}


.loader{
    position: absolute;
    left: 69px;
    top: 61px;
    width: 50px;
    height: 50px;
    border-radius: 50%;
    transform: rotate(-93deg);
    z-index: 1000;
    svg{
       circle{
           position: absolute;
           fill: none;
           stroke: white;
           stroke-width: 8px;
           animation: loader 5s linear forwards;
           z-index: 10;
       }
    }

    .loader-inner{
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      width: 42px;
      height: 42px;
      border-radius: 50%;
      background-color: rgba(255, 255, 255, 0.4);
      display: flex;
      justify-content: center;
      align-items: center;
      img{
        position: absolute;
        width: 20px;
        height: 24px;
        animation: l3 6s infinite linear;
        transform: rotate(0deg);
      }
  }

  .black-border{
    position: absolute;
    left: 50%;
    top: 50%;
    transform: translate(-50%, -50%);
    width: 49px;
    height: 49px;
    border-radius: 50%;
    border: 4px solid rgba(0, 0, 0, 0.6);
    z-index: -10;
  }
}

@keyframes loader {
    0%{
       stroke-dasharray: 315;
       stroke-dashoffset: 315;
    }
    100%{
       stroke-dasharray: 315;
       stroke-dashoffset: 0;
    }
}

.video-share-container{
position: absolute;
z-index: 10000;
}
  .auto-play-video-hover-trigger { position: absolute; top: -3px; left: 0; width: 130px; height: 30px; z-index: 2; }
  .auto-play-video-header:has(.auto-play-video-hover-trigger:hover) .auto-play-video-username { color: #6af5de; transition: all 0.3s ease; }
  .auto-play-video-header:has(.auto-play-video-hover-trigger:hover) .auto-play-video-avatar { border: 2px solid #0FA68E; transition: all 0.3s ease; }
  .hover-danmaku-overlay {
    position: absolute;
    inset: 0;
    z-index: 20;
    pointer-events: none;
    overflow: hidden;
  }
</style>