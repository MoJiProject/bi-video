<template>
   <div v-show="store.homeUserInformation.id" class="home-head" :style="{backgroundImage: store.homeUserInformation.backgroundAddress? `url(${store.homeUserInformation.backgroundAddress})`:'url(/img/page-bg.png)'}" @contextmenu="changeBackgroundMenu">
        <mainhead class="header-stack-search space-header" :head2-flag="false" :login-dialog-visible-flag="loginDialogVisibleFlag"/>
        <div class="overlay"></div>
        <div class="overlay2"></div>
        <a v-if="store.userId&&store.userId===store.homeUserInformation.id" href="./account?accountMenu=3" target="_blank" v-show="handleContextMenuVisible" class="menu" :style="{top:handleContextMenuPosition.y+'px',left:handleContextMenuPosition.x+'px'}">更换背景</a>
        <div class="user-info">
            <a v-if="store.userId&&store.userId===store.homeUserInformation.id" href="./account?accountMenu=2" target="_blank">
                <div class="user-avatar-link">
                    <img v-show="store.homeUserInformation?.avatarAddress" class="user-avatar" :src="store.homeUserInformation?.avatarAddress">
                    <div v-if="store.userId===store.homeUserInformation?.id" class="avatar-edit-overlay">更换头像</div>
                </div>
            </a>
            <div v-else class="user-avatar-link">
                    <img v-show="store.homeUserInformation?.avatarAddress" class="user-avatar" :src="store.homeUserInformation?.avatarAddress">
                    <div v-if="store.userId===store.homeUserInformation?.id" class="avatar-edit-overlay">更换头像</div>
            </div>
            <div class="user-info-top">
                <span class="user-name" :class="{ 'rainbow-name': store.homeUserInformation?.nameColor === store.userNameColorRainbow }" :style="store.homeUserInformation?.nameColor && store.homeUserInformation.nameColor !== store.userNameColorRainbow ? { color: store.homeUserInformation.nameColor } : {}">{{ store.homeUserInformation?.userName }}</span>
                <LevelBadge v-if="store.homeUserInformation.grade" class="level-icon" :level="store.homeUserInformation.grade" size="md" />
                <GenderIcon :gender="store.homeUserInformation?.gender" :size="18" />
            </div>
            <div v-show="!introduceEditFlag&&store.userId!==store.homeUserInformation?.id" class="user-info-introduce">
                    <el-tooltip
                    popper-class="custom-tooltip"
                    class="dynamicContent-item-tooltip"
                    effect="light"
                    :show-after="300"
                    :content="store.homeUserInformation.introduce"
                    placement="bottom"
                    :offset="14"
                    :show-arrow="false"
                    :hide-after="0"
                    >
                    {{ store.homeUserInformation.introduce }}
                    </el-tooltip>
            </div>   
            <div v-show="!introduceEditFlag&&store.userId===store.homeUserInformation?.id" class="user-info-introduce2"
                role="button" tabindex="0" aria-label="编辑个人签名" @keydown.enter.prevent="introduceEditFlag=true"
                @click="introduceEditFlag=true" @contextmenu="introduceEditFlag=true">{{ store.homeUserInformation.introduce || '编辑个人签名' }}</div>
            <input v-if="store.userId===store.homeUserInformation?.id" ref="introduceInput" v-show="introduceEditFlag" v-model="introduce" @focus="introduce=store.homeUserInformation.introduce" @blur="introduceEditFlag=false,putUserInfoF()" @keydown.enter.prevent="$event.target.blur()" type="text" placeholder="编辑个性签名" maxlength="250">
        </div> 
        <div v-if="(store.userId!==null&&store.userId!==userId)||store.userId===null" class="control-container">
            <div v-show="!store.homeUserInformation.isFollowFlag" class="follow" v-debounce="300" @click="followF"><FollowIcon :size="14" />关注</div>
            <div v-show="store.homeUserInformation.isFollowFlag===1" class="delete-follow" v-debounce="300" @click="unFollowF"><FollowIcon :followed="true" :size="16" />已关注</div>
            <div class="send-message" v-debounce :aria-busy="messagingFlag" @click="addDialogueF">
                {{ messagingFlag ? '正在打开…' : '发消息' }}
            </div>
        </div>
   </div>
</template>

<script setup>
import { nextTick, onMounted,onUnmounted,ref, watch } from 'vue';
import { useRouter } from 'vue-router';
import mainhead from '@/components/mainHead.vue';
import LevelBadge from '@/components/LevelBadge.vue';
import GenderIcon from '@/components/GenderIcon.vue';
import FollowIcon from '@/components/FollowIcon.vue';
import {useGlobalStore} from "@/store/store";
import { ElMessage } from "element-plus";
import {getCollectsClassify} from "@/api/home/index";
import { addFollow, deleteFollow, selectUserInfo, putUserInfo } from '../api/home/user';
import { addDialogue } from '@/api/privateMessage';

const store = useGlobalStore();
const router = useRouter();
const introduce = ref("");
const introduceInput = ref(null);
const introduceEditFlag = ref(false);
const homeMenu = parseInt(new URL(window.location).searchParams.get("homeMenu")) || 1;
const urlUserId = parseInt(new URL(window.location).searchParams.get("userId")) || null;
const userId = urlUserId || store.userId;
const loginDialogVisibleFlag=ref(0);
const messagingFlag = ref(false);
const handleContextMenuPosition=ref({x:0,y:0});
const handleContextMenuVisible=ref(false);

onMounted(async() => {

    try{
        await selectUserInfoF();
        if (store.homeUserInformation.id === store.userId || store.homeUserInformation.publicCollect === 1)
            await getCollectsClassifyF();
    }catch(e){
        ElMessage.error(e.message || "首页信息加载失败");
    }finally{
        // 无论请求是否失败都要结束加载，否则顶部进度条不会结束
        store.setHomeLoad(true,"homeHead");
    }
    window.addEventListener("click",closeContextMenu)
})

onUnmounted(()=>{
    store.setHomeLoad(false,"homeHead");
    // 这个监听以前是匿名函数注册的，组件卸载时无法移除，
    // 每次进一次个人主页就往 window 上多挂一个，来回切换会累积到几十个。
    window.removeEventListener("click",closeContextMenu)
})

function closeContextMenu(){
    handleContextMenuVisible.value=false;
}

// 获取用户信息
async function selectUserInfoF(){
 
    if(userId===null||userId===undefined||userId.length===0)
    window.location.href="/";
    else
    await selectUserInfo(userId).then(res => {
        if(res.data.code === 1){
            store.setHomeUserInformation(res.data.data);
            if (res.data.data.id === store.userId)
                store.setUserInformation({ ...store.userInformation, ...res.data.data });
            if(homeMenu === 1 || homeMenu === 5 || homeMenu === 6 || homeMenu === 7)
            document.title=res.data.data.userName+"的个人空间-"+res.data.data.userName+"个人主页-青芒视频";
            else if(homeMenu === 2)
            document.title=res.data.data.userName+"的个人动态-"+res.data.data.userName+"动态记录-青芒视频";
            else if(homeMenu === 3)
            document.title=res.data.data.userName+"的投稿视频-"+res.data.data.userName+"视频分享-青芒视频";
        }
        else{
            window.location.href="/";
        }
    })

}

//修改简介
async function putUserInfoF(){

    if(store.homeUserInformation.introduce===introduce.value)
    return;

    putUserInfo(store.token,{ ...store.homeUserInformation, introduce: introduce.value }).then(res=>{
        if(res.data.code===1){
            store.homeUserInformation.introduce=introduce.value;
            ElMessage({
            message: "修改成功",
            type: "success",
            duration: 1700,
          });
        }else{
            ElMessage({
            message: "修改失败",
            type: "error",
            duration: 1700,
            });
        }
    }).catch(error => ElMessage.error(error.message))

    

}
    
// 监听introduceEditFlag变化
watch(introduceEditFlag,()=>{
    if(introduceEditFlag.value)
    {
        nextTick(()=>{
            introduceInput.value.focus();
        })
    }
})

// 关注
async function followF(){

    if(store.userId===null)
    {
        loginDialogVisibleFlag.value=loginDialogVisibleFlag.value===0?1:0;   
        return;
    }
   
    if(store.userId===store.homeUserInformation.id){
        ElMessage({
            message: "不能关注自己(ง •̀_•́)ง",
            type: "warning",
            duration: 1700,
        });
        return;
    }
    await addFollow(store.token,store.userId,store.homeUserInformation.id).then(res=>{
        if(res.data.code===1){
            store.homeUserInformation.isFollowFlag=1;
            ElMessage({
            message: "关注成功(ง •̀_•́)ง",
            type: "success",
            duration: 1700,
          });
        }else{
            ElMessage({
            message: "关注失败(ง •̀_•́)ง",
            type: "error",
            duration: 1700,
            });
        }
    }).catch(error => ElMessage.error(error.message))
}

// 取消关注
async function unFollowF(){
   
    if(store.userId===null)
    {
        loginDialogVisibleFlag.value=loginDialogVisibleFlag.value===0?1:0;   
        return;
    }

    await deleteFollow(store.token,store.userId,store.homeUserInformation.id).then(res=>{
        if(res.data.code===1){
            store.homeUserInformation.isFollowFlag=0;
            ElMessage({
            message: "取消关注成功(ง •̀_•́)ง",
            type: "success",
            duration: 1700,
          });
        }else{
            ElMessage({
            message: "取消关注失败(ง •̀_•́)ง",
            type: "error",
            duration: 1700,
            });
        }
    }).catch(error => ElMessage.error(error.message))
}

//添加私信对话并跳转
async function addDialogueF() {

    if (store.userId === null) {
        loginDialogVisibleFlag.value=loginDialogVisibleFlag.value===0?1:0;   
        return;
    }

    if (messagingFlag.value) return;
    const dialogueId = Number(store.homeUserInformation.id);
    if (!Number.isSafeInteger(dialogueId) || dialogueId <= 0) {
        ElMessage.error("用户信息无效，无法发起私信");
        return;
    }

    messagingFlag.value = true;
    try {
        await addDialogue(store.token, { dialogueId });
        await router.push({ path: '/message', query: { dialogueId } });
    } catch (error) {
        ElMessage.error(error.message || "打开私信失败");
    } finally {
        messagingFlag.value = false;
    }
}

//弹出修改背景菜单
function changeBackgroundMenu(event){
    if(event.target&&(event.target.className==="overlay"||event.target.className==="overlay2"||event.target.className==="user-info"))
    {
        event.preventDefault();
        const bounds = event.currentTarget.getBoundingClientRect();
        handleContextMenuPosition.value = {
            x: Math.max(0, Math.min(event.clientX - bounds.left, bounds.width - 100)),
            y: Math.max(0, Math.min(event.clientY - bounds.top, bounds.height - 40)),
        };
        handleContextMenuVisible.value=true;
    }
   
}

watch(()=>store.loginDialogVisibleFlag,()=>{
    if(store.loginDialogVisibleFlag)
    {
        loginDialogVisibleFlag.value=loginDialogVisibleFlag.value===1?0:1;
        store.setLoginDialogVisibleFlag(0);
    }
})

//获取所有收藏夹名称
async function getCollectsClassifyF(){
    await getCollectsClassify(userId,store.userId,store.token).then(res=>{
        if(res.data.code === 1){
            store.setCollectClassifyNumber(res.data.data.length);
        }
    })
}

watch(()=>store.homeUserInformation.id,()=>{
    
     setTimeout(() => {
        if(store.homeUserInformation.id){
        if(window.location.href.indexOf("home")>0&&(store.userId===null||store.userId!==userId))
            if(window.location.href.indexOf("?homeMenu=7")>0)
              window.location.href = "./home?homeMenu=1&userId="+userId;
            else if(window.location.href.indexOf("?homeMenu=5")>0&&!store.homeUserInformation.publicCollect)
              window.location.href = "./home?homeMenu=1&userId="+userId;
            else if(window.location.href.indexOf("?homeMenu=8")>0&&!store.homeUserInformation.publicFollowList)
              window.location.href = "./home?homeMenu=1&userId="+userId;
            else if(window.location.href.indexOf("?homeMenu=9")>0&&!store.homeUserInformation.publicFansList)
              window.location.href = "./home?homeMenu=1&userId="+userId;
     }
     }, 100);
})

</script>

<style lang="scss" scoped>
*{
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

.home-head {
top: 0px;
width: 100%;
height: calc(var(--head-h) + 176px);
background-size: cover;
background-position: 50% 50%;
background-repeat: no-repeat;
left: 0;
position: relative;
background-color: white;
box-shadow: 2px 0px 4px #d3d3d3;
z-index: 999;

.main-head {
    position: relative;
    z-index: 3;
}

/* 遮罩与资料区的层级原来靠负数 z-index（-20 / -10）压在背景之下，
   依赖「父级背景之上、常规流之下」这个次序才能看见；一旦有别的定位兄弟节点插进来
   就会被盖住。改成正常正数层级，层级关系写清楚。 */
.overlay {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 50%;
    background: linear-gradient(to bottom, rgba(0,0,0,0.6), rgba(0,0,0,0));
    z-index: 1;
}
.overlay2 {
    position: absolute;
    top: 50%;
    left: 0;
    width: 100%;
    height: 50%;
    background: linear-gradient(to bottom, rgba(0,0,0,0), rgba(0,0,0,0.6));
    z-index: 1;
}
.menu{
    position: absolute;
    z-index: 4;
    padding: 5px 10px;
    font-size: 12px;
    border-radius: 6px;
    background-color: white;
    color: #222;
    cursor: pointer;
    border: 1px solid #e0e0e0;
    transition: all .3s ease;
}
.menu:hover{
    background-color: #f5f5f5;
    transition: all 0.3s ease;
}
.user-info {
    position: absolute;
    display: grid;
    grid-template-columns: 64px minmax(0, 1fr);
    grid-template-rows: 32px 24px;
    align-content: center;
    column-gap: 16px;
    left: var(--page-pad);
    right: var(--page-pad);
    width: auto;
    height: 80px;
    bottom: 16px;
    z-index: 2;

    > a,
    > .user-avatar-link {
        grid-column: 1;
        grid-row: 1 / span 2;
        align-self: center;
    }

    .user-avatar-link {
        position: relative;
        top: auto;
        left: auto;
        width: 64px;
        height: 64px;
        margin: 0;
        border-radius: 50%;

        .user-avatar {
        box-sizing: border-box;
        width: 64px;
        height: 64px;
        border-radius: 50%;
        background-color: rgba(0, 0, 0, .5);
        display: block;
        border: 3px solid #d3d3d3;
        color: white;
        font-size: 14px;
        }
        .avatar-edit-overlay{
        position: absolute;
        inset: 3px;
        display: flex;
        align-items: center;
        justify-content: center;
        text-align: center;
        margin: 0;
        padding: 0;
        cursor: pointer;
        background-color: rgba(0, 0, 0, .5);
        border-radius: 50%;
        font-family: var(--el-font-family);
        font-size: 12px;
        color: white;
        line-height: 1;
        white-space: nowrap;
        opacity: 0;
        transition: opacity .3s;
        }

    }

    .user-avatar-link:hover .avatar-edit-overlay,
    > a:focus-visible .avatar-edit-overlay{
        opacity: 1;
        transition: all 0.3s ease;
}

    .user-info-top{
        position: relative;
        display: flex;
        align-items: center;
        grid-column: 2;
        grid-row: 1;
        min-width: 0;
        width: auto;
        left: auto;
        top: auto;
        height: 32px;
        line-height: 32px;
        .user-name{
        position: relative;
        min-width: 0;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        font-size: 23px;
        font-weight: 700;
        color: white;
        margin-right: 8px;
        text-shadow: 0px 1px 2px rgba(0, 0, 0, .4);
        }
        .level-icon{
            flex: none;
            position: relative;
            top: 2px;
            margin-right: 8px;
        }
        .gender-icon{
            flex: none;
            position: relative;
            width: 16px;
            height: 16px;
            margin-right: 8px;
        }
    }
    /* 原来写死 width:892.5px（配 left:177px，最窄也要 1070px 才不溢出），
       这里改成左偏移固定、右侧留白自适应，窄屏下签名自动收窄而不是把页面撑破。 */
    .user-info-introduce{
    position: static;
    grid-column: 2;
    grid-row: 2;
    min-width: 0;
    width: 100%;
    height: 17px;
    font-size: 12px;
    color: white;
    overflow: hidden;
    display: block;
    white-space: nowrap;
    -webkit-box-orient: vertical;
    word-break: break-all;
    text-overflow: ellipsis;
    transition: background-color .3s, color .3s;
    -webkit-line-clamp: 1;
    }
    .user-info-introduce2{
    position: static;
    grid-column: 2;
    grid-row: 2;
    min-width: 0;
    width: 100%;
    height: 17px;
    font-size: 12px;
    color: white;
    display: block;
    white-space: nowrap;
    -webkit-box-orient: vertical;
    overflow: hidden;
    word-break: break-all;
    text-overflow: ellipsis;
    transition: background-color .3s, color .3s;
    -webkit-line-clamp: 1;
    }

    .user-info-introduce2:hover{
    background-color: rgba(255, 255, 255, .2);
    box-shadow: 0 0 0 1px rgba(255, 255, 255, .5);
    transition: all 0.3s ease;
}

    input{
    position: static;
    grid-column: 2;
    grid-row: 2;
    min-width: 0;
    width: 100%;
    padding: 2px 4px;
    font-size: 12px;
    outline: none;
    background-color: transparent;
    transition: background-color .3s, color .3s;
    color: #222;
    background-color: white;
    border: none;
    overflow: hidden;
    word-break: break-all;
    text-overflow: ellipsis;
    animation: opacity .3s forwards;
    -webkit-line-clamp: 1;
    line-clamp: 1;
    }

    
}
.control-container{
    position: absolute;
    display: flex;
    width: 324px;
    height: 34px;
    right: var(--page-pad);
    bottom: 32px;
    z-index: 2;
    user-select: none;
    .follow{  
    margin-right: 24px;
    cursor: pointer;
    display: flex;
    justify-content: center;
    align-items: center;
    width: 150px;
    height: 34px;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 600;
    color: white;
    background-color: #0FA68E;
    transition: background-color .3s ease;

        img{
            position: relative;
            left: -6px;
            top: 1px;
            margin-left: 9px;
            width: 12px;
            height: 12px;
        }
        
    }
    .follow:hover{
        background-color: #3CC0A6;
        transition: all 0.3s ease;
}
    .delete-follow{
    cursor: pointer;
    display: flex;
    justify-content: center;
    align-items: center;
    width: 150px;
    height: 34px;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 700;
    margin-right: 24px;
    color: white;
    border: 1px solid rgba(255, 255, 255, .2);
    background-color: rgba(255, 255, 255, .14);
    transition: all .3s ease;

    img{
            position: relative;
            left: -5px;
            top: 1px;
            margin-left: 9px;
            width: 12px;
            height: 9px;
        }
    }
    .delete-follow:hover{
        background-color: rgb(255 255 255 / 40%);
        transition: all 0.3s ease;
}
    .send-message{
    cursor: pointer;
    display: flex;
    justify-content: center;
    align-items: center;
    width: 150px;
    height: 34px;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 700;
    color: white;
    border: 1px solid rgba(255, 255, 255, .2);
    background-color: rgba(255, 255, 255, .14);
    transition: all .3s ease;
    }
    .send-message:hover{
        background-color: rgb(255 255 255 / 40%);
        transition: all 0.3s ease;
}

}
}

.home-head:has(.control-container) .user-info {
    right: calc(var(--page-pad) + 350px);
}

@media (max-width: 900px) {
    .home-head:has(.control-container) {
        height: calc(var(--head-h) + 240px);
        .user-info { right: var(--page-pad); bottom: 76px; }
    }
    .home-head .control-container {
        left: var(--page-pad);
        right: var(--page-pad);
        bottom: 20px;
        width: auto;
        gap: 12px;
        .follow,
        .delete-follow,
        .send-message { flex: 1 1 0; width: auto; max-width: 160px; margin-right: 0; min-height: 38px; }
    }
}

@media (max-width: 520px) {
    .home-head .user-info {
        grid-template-columns: 56px minmax(0, 1fr);
        column-gap: 12px;
        .user-avatar-link,
        .user-avatar-link .user-avatar { width: 56px; height: 56px; }
        .user-info-top .user-name { font-size: 20px; }
    }
}

@keyframes opacity {
    0% {
        opacity: 0;
    }
    100% {
        opacity: 1;
    }
}


</style>