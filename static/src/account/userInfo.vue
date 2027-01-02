<template>
    <div class="account-user-info">
        <div class="title"><span></span> 我的信息</div>
        <div class="user-info">
            <div class="content">
                <span class="label">昵称:</span>
                <input type="text" maxlength="20" v-model="store.userInformation.userName">
            </div>
            <div class="content">
                <span class="label">我的签名:</span>
                <textarea maxlength="250" placeholder="介绍一下自己，让别人更懂你" v-model="store.userInformation.introduce"/>
            </div>
            <div class="content">
                <span class="label">性别:</span>
                <div class="radio-options">
                    <span class="radio" :class="{'active-radio':radioFlag===1}" @click="radioFlag=1">男</span>
                    <span class="radio" :class="{'active-radio':radioFlag===2}" @click="radioFlag=2">女</span>
                    <span class="radio" :class="{'active-radio':radioFlag===0}" @click="radioFlag=0">保密</span>
                </div>
            </div>
            <div class="content">
                <span class="label">出生日期:</span>
                <el-date-picker
                class="date-picker"
                v-model="store.userInformation.birthday"
                type="date"
                placeholder="请选择日期"
                />
            </div>
            <div class="content page-background-content">
                <span class="label">页面背景图:</span>
                <div>
                    <el-upload
                        class="page-background-upload"
                        action=""
                        accept="image/jpeg,image/png,image/gif"
                        :auto-upload="false"
                        :limit="1"
                        v-model:file-list="pageBackgroundFileList"
                        :disabled="saving"
                        :on-change="selectPageBackground"
                        :on-remove="removePageBackground"
                        :on-preview="previewPageBackground"
                    >
                        <template #file="{ file }">
                            <div class="page-background-file-row">
                                <button
                                    type="button"
                                    class="page-background-file-name"
                                    :title="file.name"
                                    @click.stop="previewPageBackground(file)"
                                >
                                    <el-icon><Document /></el-icon>
                                    <span>{{ file.name }}</span>
                                </button>
                                <button
                                    type="button"
                                    class="page-background-file-remove"
                                    aria-label="移除页面背景图"
                                    :disabled="saving"
                                    @click.stop="removePageBackground"
                                >
                                    <el-icon><Close /></el-icon>
                                </button>
                            </div>
                        </template>
                        <el-button v-if="!pageBackgroundFileList.length" type="primary" size="small" :disabled="saving">
                            <el-icon><Upload /></el-icon>
                            <span>上传</span>
                        </el-button>
                    </el-upload>
                </div>
            </div>
            <div class="content" @click.stop>
                <span class="label" @click.stop>背景图片模式:</span>
                <el-switch
                    class="page-background-mode-switch"
                    v-model="pageBackgroundEnabled"
                    :disabled="!store.userInformation.pageBackgroundAddress && !pageBackgroundFile"
                    @click.stop
                />
            </div>
            <div class="content" v-if="store.userNameColorSettable">
                <span class="label">名字颜色:</span>
                <div class="name-color-row">
                    <el-color-picker
                        :model-value="store.userNameColor === store.userNameColorRainbow ? null : store.userNameColor"
                        :disabled="!store.userNameColorSettable"
                        :predefine="nameColorPresets"
                        @change="changeNameColor"
                    />
                    <div
                        class="rainbow-swatch"
                        v-if="store.userNameRainbowSettable"
                        :class="{
                            'rainbow-swatch-active': store.userNameColor === store.userNameColorRainbow,
                            'rainbow-swatch-locked': !store.userNameRainbowSettable
                        }"
                        :title="store.userNameRainbowSettable ? '彩色名字（与彩色弹幕同款渐变）' : `Lv.${store.userNameRainbowSettableLevel} 解锁`"
                        @click="selectRainbowName"
                    >
                        <span class="rainbow-swatch-text"></span>
                    </div>
                </div>
            </div>
        </div>
        <div class="btn-container">
             <button v-debounce :disabled="saving" @click="submitChange">{{ saving ? "保存中..." : "保存" }}</button>
        </div>
        <el-image
            v-if="pageBackgroundPreviewUrl"
            ref="pageBackgroundImageRef"
            :src="pageBackgroundPreviewUrl"
            :preview-src-list="pageBackgroundPreviewUrl ? [pageBackgroundPreviewUrl] : []"
            :preview-teleported="true"
            class="page-background-image-viewer"
        />
    </div>
  </template>
  
<script setup>
import { useGlobalStore } from "@/store/store";
import { nextTick, onBeforeUnmount, ref, watch } from "vue";
import { ElMessage } from "element-plus";
import { Close, Document, Upload } from "@element-plus/icons-vue";
import { updateAccount, uploadPageBackground as uploadPageBackgroundApi } from "@/api/user/index";
import { getPageBackgroundEnabled, setPageBackgroundEnabled } from "../utils/pageBackground";

const store = useGlobalStore();
const radioFlag = ref(store.userInformation.gender ?? 0);//0保密 1男 2女
const pageBackgroundEnabled = ref(getPageBackgroundEnabled());
const pageBackgroundFile = ref(null);
const pageBackgroundImageRef = ref(null);
const pageBackgroundPreviewUrl = ref("");
const temporaryPageBackgroundPreviewUrl = ref("");
const pageBackgroundFileList = ref([]);

watch(
    () => store.userInformation.pageBackgroundAddress,
    (address) => {
        if (pageBackgroundFile.value) return;
        pageBackgroundFileList.value = address ? [savedPageBackgroundFile(address)] : [];
    },
    { immediate: true },
);

function savedPageBackgroundFile(url) {
    const name = decodeURIComponent(url.split("/").pop() || "页面背景图");
    return { name, url, status: "success", uid: -Date.now() };
}

//名字颜色本地预设色板
const nameColorPresets = [
    "#000000", "#F56C6C", "#E6A23C", "#F0A03C", "#67C23A",
    "#0E9C85", "#409EFF", "#8E44AD", "#E05C9B", "#7F8C8D",
];

//名字颜色：选中即本地预览，保存后写入数据库
function changeNameColor(value) {
    if (!store.userNameColorSettable) return;
    store.setUserNameColor(value && value !== "null" ? value : null);
}

//彩色名字：与取色器互斥，再次点击取消
function selectRainbowName() {
    if (!store.userNameRainbowSettable) return;
    store.setUserNameColor(store.userNameColor === store.userNameColorRainbow ? null : store.userNameColorRainbow);
}

//提交修改
const saving = ref(false);
function formatBirthday(value) {
    if (!value) return null;
    if (typeof value === "string") return value.slice(0, 10);
    const year = value.getFullYear();
    const month = String(value.getMonth() + 1).padStart(2, "0");
    const day = String(value.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
}

async function submitChange() {
    if (saving.value) return;
    const nickname = store.userInformation.userName?.trim();
    if (!nickname) {
        ElMessage.warning("昵称不能为空");
        return;
    }

    saving.value = true;
    try {
        await updateAccount(store.token, {
            nickname,
            signature: store.userInformation.introduce || "",
            gender: radioFlag.value,
            birthday: formatBirthday(store.userInformation.birthday),
            nameColor: store.userNameColor ?? null,
        });
        store.userInformation.userName = nickname;
        store.userInformation.gender = radioFlag.value;
    } catch (error) {
        ElMessage.error(error.message || "保存个人信息失败");
        saving.value = false;
        return;
    }

    try {
        if (pageBackgroundFile.value) {
            const response = await uploadPageBackgroundApi(store.token, pageBackgroundFile.value);
            const url = response.data.data.url;
            store.userInformation.pageBackgroundAddress = url;
            pageBackgroundFile.value = null;
            pageBackgroundFileList.value = [savedPageBackgroundFile(url)];
        }
        if (!pageBackgroundFileList.value.length && store.userInformation.pageBackgroundAddress) {
            pageBackgroundFileList.value = [savedPageBackgroundFile(store.userInformation.pageBackgroundAddress)];
        }
        const hasPageBackground = Boolean(store.userInformation.pageBackgroundAddress);
        pageBackgroundEnabled.value = hasPageBackground && pageBackgroundEnabled.value;
        setPageBackgroundEnabled(pageBackgroundEnabled.value, store.userInformation);
        ElMessage.success("修改成功");
    } catch (error) {
        ElMessage.error(error.message || "个人信息已保存，但页面背景设置保存失败");
    } finally {
        saving.value = false;
    }
}

function selectPageBackground(file, fileList) {
    const rawFile = file.raw;
    if (!rawFile) return;
    if (!["image/jpeg", "image/png", "image/gif"].includes(rawFile.type)) {
        pageBackgroundFileList.value = [];
        ElMessage.warning("页面背景图仅支持 JPG、PNG 或 GIF 格式");
        return;
    }
    if (rawFile.size > 10 * 1024 * 1024) {
        pageBackgroundFileList.value = [];
        ElMessage.warning("页面背景图不能超过10M");
        return;
    }
    pageBackgroundFile.value = rawFile;
    pageBackgroundFileList.value = fileList;
}

function removePageBackground() {
    pageBackgroundFile.value = null;
    pageBackgroundFileList.value = [];
}

async function previewPageBackground(file) {
    if (temporaryPageBackgroundPreviewUrl.value) {
        URL.revokeObjectURL(temporaryPageBackgroundPreviewUrl.value);
        temporaryPageBackgroundPreviewUrl.value = "";
    }
    if (file.url) {
        pageBackgroundPreviewUrl.value = file.url;
    } else if (file.raw) {
        temporaryPageBackgroundPreviewUrl.value = URL.createObjectURL(file.raw);
        pageBackgroundPreviewUrl.value = temporaryPageBackgroundPreviewUrl.value;
    } else {
        ElMessage.error("无法预览该图片");
        return;
    }
    await nextTick();
    pageBackgroundImageRef.value?.showPreview();
}

function closePageBackgroundPreview() {
    pageBackgroundPreviewUrl.value = "";
    if (temporaryPageBackgroundPreviewUrl.value) {
        URL.revokeObjectURL(temporaryPageBackgroundPreviewUrl.value);
        temporaryPageBackgroundPreviewUrl.value = "";
    }
}

onBeforeUnmount(closePageBackgroundPreview);

</script>
  
<style lang="scss" scoped>

*{
    margin: 0;
    padding: 0;
    box-sizing: border-box;
}

.account-user-info{
min-height: 100%;

.title{
display: block;
width: 100%;
min-height: 50px;
line-height: 1.4;
font-size: 14px;
color: #1C2321;
cursor: default;
text-align: left;
padding: 17px 30px;
color: #0E9C85;
border-bottom: 1px solid #ddd;
display: flex;
align-items: center;

    span{
    flex: none;
    width: 4px;
    height: 16px;
    background-color: #0E9C85;
    border-radius: 4px;
    margin-right: 5px;
    }
}
.user-info{
padding: 24px clamp(16px, 4vw, 40px) 0;
position: relative;
    .content{
        margin-bottom: 20px;
        display: grid;
        grid-template-columns: minmax(95px, 115px) minmax(0, 1fr);
        align-items: start;
        gap: 10px 16px;
        .label{
        text-align: right;
        line-height: 30px;
        font-size: 14px;
        color: #606266;
        }
        input{
        width: min(100%, 420px);
        min-width: 0;
        height: 30px;
        background-color: #fff;
        background-image: none;
        border-radius: 4px;
        border: 1px solid #dcdfe6;
        box-sizing: border-box;
        color: #606266;
        display: inline-block;
        line-height: 40px;
        outline: 0;
        padding: 0 15px;
        transition: border-color .3s ease;
        }
        input:focus{
        border-color: #409eff;
        }
        textarea{
        width: min(100%, 618px);
        min-width: 0;
        height: 88px;
        resize: none;
        display: block;
        padding: 5px 15px;
        line-height: 1.5;
        color: #606266;
        outline: none;
        background-color: #fff;
        background-image: none;
        border: 1px solid #dcdfe6;
        border-radius: 4px;
        transition: border-color .3s ease;
        }
        textarea:focus{
        border-color: #409eff;
        }
        .radio-options{
        min-width: 0;
        display: flex;
        flex-wrap: wrap;
        gap: 8px 12px;
        }
        .radio{
        font-size: 14px;    
        padding: 5px 8px;
        color: #717171;
        border: 1px solid #bfcbd9;
        border-radius: 5px !important;
        background: #f4f4f4;
        text-align: center;
        cursor: pointer;
        transition: all .3s ease;
        }
        .active-radio{
        background-color: #1E9E8C !important;
        border-color: #1E9E8C !important;
        color: #fff !important;
        }
        .name-color-row{
        min-width: 0;
        display: flex;
        align-items: center;
        flex-wrap: wrap;
        gap: 8px;
        //彩色名字色板：1:1 复用弹幕发送栏的彩色弹幕按钮样式（白框+渐变内盒）
        .rainbow-swatch{
            position: relative;
            box-sizing: border-box;
            width: 32px;
            height: 32px;
            flex: none;
            border: 1px solid #ffffff;
            border-radius: 4px;
            cursor: pointer;
            transition: border-color 0.2s ease;
            &::before{
                content: '';
                position: absolute;
                left: 4px;
                top: 4px;
                width: 22px;
                height: 22px;
                border-radius: 2px;
                //与彩色弹幕/彩色名字同款 100deg 八段霓虹渐变，色板即实际效果预览
                background-image: linear-gradient(
                    100deg,
                    #ff5fa2 0%,
                    #ff9a6b 14%,
                    #ffd166 28%,
                    #8ce99a 42%,
                    #4dd4e6 56%,
                    #6aa8ff 70%,
                    #b18cff 84%,
                    #ff7ad9 100%
                );
            }
            &:hover{
                border-color: #cccccc;
                transition: all 0.3s ease;
            }
            &.rainbow-swatch-active{
                border-color: #0FA68E;
                transition: all 0.3s ease;
            }
            &.rainbow-swatch-locked{
                opacity: 0.45;
                filter: grayscale(0.5);
                &:hover{
                    border-color: #ffffff;
                }
            }
        }
        .rainbow-swatch-text{
            position: relative;
            z-index: 1;
            display: block;
            width: 100%;
            height: 100%;
            line-height: 30px;
            text-align: center;
            font-size: 15px;
            color: #ffffff;
        }
        .color-hint{
            font-size: 12px;
            color: #909399;
            line-height: 1.4;
        }
        }

    }
}
.page-background-upload{
    position: relative;
    width: min(100%, 420px);
    min-width: 0;
    height: 30px;
    :deep(.el-button){
        height: 30px;
        padding: 6px 18px;
        gap: 6px;
    }
    :deep(.el-upload-list){
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        margin: 0;
        padding: 0;
        box-sizing: border-box;
        min-width: 0;
    }
    :deep(.el-upload-list__item){
        display: flex;
        align-items: center;
        width: 100%;
        max-width: 100%;
        height: 30px;
        margin: 0;
        padding: 0;
        box-sizing: border-box;
        min-width: 0;
    }
}
.page-background-file-row{
    display: flex;
    align-items: center;
    width: 100%;
    height: 100%;
    min-width: 0;
}
.page-background-file-name{
    display: flex;
    flex: 1;
    align-items: center;
    gap: 6px;
    min-width: 0;
    padding: 0;
    overflow: hidden;
    border: 0;
    background: transparent;
    color: var(--el-text-color-regular);
    font: inherit;
    font-size: 12px;
    line-height: 16px;
    text-align: left;
    cursor: pointer;
    span{
        min-width: 0;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }
    &:hover{
        color: var(--el-color-primary);
    }
}
.page-background-file-remove{
    display: inline-flex;
    flex: none;
    align-items: center;
    justify-content: center;
    width: 24px;
    height: 24px;
    padding: 0;
    border: 0;
    border-radius: 4px;
    background: transparent;
    color: var(--el-text-color-secondary);
    cursor: pointer;
    &:hover:not(:disabled){
        color: var(--el-color-danger);
    }
    &:disabled{
        cursor: not-allowed;
    }
}
.page-background-content{
    align-items: center !important;
}
.page-background-mode-switch{
    justify-self: start;
    align-self: center;
    width: auto;
}
.page-background-image-viewer{ display: none; }
.btn-container{
    display: flex;
    justify-content: center;
    padding: 28px 16px 32px;

    button{
    width: 110px;
    min-height: 40px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    line-height: 1;
    cursor: pointer;
    border: 1px solid #0E9C85;
    color: #606266;
    text-align: center;
    outline: 0;
    margin: 0;
    transition: .1s;
    font-weight: 500;
    padding: 12px 20px;
    font-size: 14px;
    border-radius: 4px;
    transition: all .3s ease;
    color: #fff;
    background-color: #0E9C85;
    }
    button:hover{
        background-color: #19AC96;
        transition: all 0.3s ease;
}
    button:disabled{
        cursor: wait;
        opacity: .7;
    }
}

}

@media (max-width: 720px){
    .account-user-info{
        .title{
            padding: 15px 18px;
        }

        .user-info{
            padding: 20px 16px 0;

            .content{
                grid-template-columns: minmax(0, 1fr);
                gap: 8px;

                .label{
                    width: auto;
                    text-align: left;
                    line-height: 22px;
                }

                input,
                textarea{
                    width: 100%;
                }
            }
        }
    }
}

@media (max-width: 380px){
    .account-user-info .user-info{
        padding-right: 12px;
        padding-left: 12px;
    }
}

</style>