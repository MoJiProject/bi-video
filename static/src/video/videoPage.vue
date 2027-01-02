<template>
  <div
    v-show="onloadPage && SelectVideoByIdVo.upVideo"
    class="video-page video-detail-shell"
    :class="{ userselect: threeAnmationBeforeFlag, 'is-theater': isTheaterMode }"
    :style="{ '--player-height': `${playerMetrics.height}px`, '--chrome-height': `${playerMetrics.chromeHeight}px` }"
  >
    <div class="video-head">
      <head1
        class="header-stack-search"
        :head2Flag="true"
        :loginDialogVisibleFlag="loginDialogVisibleFlag"
      />
    </div>
    <div class="video-body-container">
      <div class="video-body">
        <header class="video-detail-heading">
        <el-tooltip
          popper-class="custom-tooltip"
          class="dynamicContent-item-tooltip"
          effect="light"
          :content="SelectVideoByIdVo.upVideo.title"
          :show-after="300"
          placement="top"
          :offset="6"
          :show-arrow="false"
          :hide-after="0"
        >
          <div class="up-videoTitle">{{ SelectVideoByIdVo.upVideo.title }}</div>
        </el-tooltip>
        <div class="up-video-infos-container">
          <span class="video-meta">
            <img src="/img/播放量灰.png" alt="" />
            <span>{{ SelectVideoByIdVo.upVideo.playNumber }}</span>
          </span>
          <span class="video-meta">
            <img src="/img/弹幕灰.png" alt="" />
            <span>{{ SelectVideoByIdVo.upVideo.scrollingNumber }}</span>
          </span>
          <span>{{ SelectVideoByIdVo.upVideo.createTime }}</span>
          <div
            v-if="SelectVideoByIdVo.upVideo.allowTwo === 0"
            class="prohibition-tag"
          >
            <span class="prohibition-sign"></span>
            <span>未经作者授权，禁止转载</span>
          </div>
        </div>
        <div v-if="titleShowFlag" class="expand-icon-container">
          <img src="/img/展开.png" class="expand-icon" />
          <div class="show-up-videoTitle-container">
            <div class="show-up-videoTitle">
              {{ SelectVideoByIdVo.upVideo.title }}
            </div>
            <div class="popover-meta">
              <span class="video-meta">
                <img src="/img/播放量灰.png" alt="" />
                <span>{{ SelectVideoByIdVo.upVideo.playNumber }}</span>
              </span>
              <span class="video-meta">
                <img src="/img/弹幕灰.png" alt="" />
                <span>{{ SelectVideoByIdVo.upVideo.scrollingNumber }}</span>
              </span>
              <span>{{ SelectVideoByIdVo.upVideo.createTime }}</span>
              <div
                v-if="SelectVideoByIdVo.upVideo.allowTwo === 0"
                class="prohibition-tag"
              >
                <span class="prohibition-sign"></span>
                <span>未经作者授权，禁止转载</span>
              </div>
            </div>
          </div>
        </div>
        </header>
        <div class="video-stage">
        <div
          id="upvideocontainer"
          ref="upVideoContainer"
          class="up-video-container"
          :class="{ 'is-expanded': intoVideoAllDisplayIngFlag, 'is-web-fullscreen': isWebFullscreen }"
          @pointermove="videoMove"
          @pointerdown="videoMove"
          @focusin="videoFeatureShowFlag = true, handlerCleanTime()"
        >
          <video
            :class="{
              setVideoMirrorFlag: setVideoMirrorFlag,
              VideoAllDisplayIngFlagVideo: intoVideoAllDisplayIngFlag,
            }"
            ref="upVideoPlayer"
            @play="pausedOrPlayVideoFlag = true"
            @pause="pausedOrPlayVideoFlag = false"
            @dblclick="toggleFullscreen"
            @click="pausedOrPlayUpVideo"
            @timeupdate="updateProgress"
            @mousemove="videoMove"
            @canplay="onVideoCanPlay"
            @error="onRemoteVideoError"
            @waiting="videoWaitingF"
            @canplaythrough="onCanPlayThrough"
            :poster="offlinePreviewEnabled ? SelectVideoByIdVo.upVideo.coverAddress : undefined"
            referrerpolicy="no-referrer"
            playsinline
            class="up-user-video-player"
          ></video>
          <div v-show="!intoVideoAllDisplayIngFlag" class="danmaku-overlay">
            <scrollingList
              :list="ScrollingDataList"
              :getCurrentTime="getScrollingCurrentTime"
              :player="upVideoPlayer"
              :innerWidth="innerWidth"
              :openFlag="openOrCloseScrollingFlag"
              :rollOpenFlag="scrollingRollOpenFlag"
              :filexdOpenFlag="scrollingFilexdOpenFlag"
              :displayAreaValue="scrollingDisplayAreaValue"
              :displayFontSizeValue="scrollingDisplayFontSizeValue"
              :displayOpacityValue="scrollingDisplayOpacityValue"
              :speedValue="scrollingDisplaySpeedValue"
              :checkBoxOpenFlag="checkBoxOpenFlag"
              :userId="store.userId"
              @videoClick="pausedOrPlayUpVideo"
              @copyScrolling="copyScrolling"
            />
          </div>
          <div v-show="intoVideoAllDisplayIngFlag" class="danmaku-overlay">
            <scrollingList
              :list="ScrollingDataList"
              :getCurrentTime="getScrollingCurrentTime"
              :player="upVideoPlayer"
              :allDisplay="true"
              :innerWidth="innerWidth"
              :openFlag="openOrCloseScrollingFlag"
              :rollOpenFlag="scrollingRollOpenFlag"
              :filexdOpenFlag="scrollingFilexdOpenFlag"
              :displayAreaValue="scrollingDisplayAreaValue"
              :displayFontSizeValue="scrollingDisplayFontSizeValue"
              :displayOpacityValue="scrollingDisplayOpacityValue"
              :speedValue="scrollingDisplaySpeedValue"
              :checkBoxOpenFlag="checkBoxOpenFlag"
              :userId="store.userId"
              @videoClick="pausedOrPlayUpVideo"
              @copyScrolling="copyScrolling"
            />
          </div>
          <div
            v-show="
              !setVideoAutoRePlayFlag &&
              !pausedOrPlayVideoFlag &&
              upVideoProgress === 100
            "
            :class="{ autoPlayVideoContainer1: intoVideoAllDisplayIngFlag }"
            class="autoPlayVideoContainer"
            @mousemove="videoMove"
          >
            <autoPlayVideo
              :intoVideoAllDisplayIngFlag="intoVideoAllDisplayIngFlag"
              :likeVideoClickFlag="likeVideoClickFlag"
              :videoShareClickFlag="videoShareClickFlag"
              :videoCollectClickFlag="videoCollectClickFlag"
            />
          </div>
          <span
            v-show="intoVideoAllDisplayIngFlag && videoFeatureShowFlag"
            @click="pausedOrPlayUpVideo"
            class="intoVideoAllDisplayIngFlagVideoTitle"
            >{{ SelectVideoByIdVo.upVideo.title }}</span>
          <!-- 全屏（网页/浏览器）时：作者头像挂在标题下方，点击跳转作者主页 -->
          <div
            v-show="intoVideoAllDisplayIngFlag && videoFeatureShowFlag"
            class="intoVideoAllDisplayIngFlagCreator"
            @mouseover="handlerCleanTime(), (videoLeave = true)"
            @mouseleave="videoLeave = false"
          >
            <UserHoverCard
              :user-id="Number(SelectVideoByIdVo.upUser.id) || 0"
              :avatar="SelectVideoByIdVo.upUser?.avatarAddress"
              :nickname="SelectVideoByIdVo.upUser.userName || ''"
              :avatar-size="30"
              :teleported="false"
            >
              <template #reference>
                <span class="intoVideoAllDisplayIngFlagCreator-trigger">
                  <img
                    :src="SelectVideoByIdVo.upUser?.avatarAddress"
                    class="intoVideoAllDisplayIngFlagCreator-avatar"
                    alt=""
                    @click.stop="openHome(1, SelectVideoByIdVo.upUser.id)"
                  />
                  <span
                    class="intoVideoAllDisplayIngFlagCreator-name"
                    :class="{ 'rainbow-name': SelectVideoByIdVo.upUser.nameColor === store.userNameColorRainbow }"
                    :style="SelectVideoByIdVo.upUser.nameColor && SelectVideoByIdVo.upUser.nameColor !== store.userNameColorRainbow ? { color: SelectVideoByIdVo.upUser.nameColor } : {}"
                    @click.stop="openHome(1, SelectVideoByIdVo.upUser.id)"
                  >{{ SelectVideoByIdVo.upUser.userName }}</span>
                </span>
              </template>
            </UserHoverCard>
            <button
              v-if="String(SelectVideoByIdVo.upUser.id) !== String(store.userId)"
              type="button"
              class="intoVideoAllDisplayIngFlagCreator-follow"
              v-debounce="300"
              :aria-pressed="SelectVideoByIdVo.isFansFlag === 1"
              @click="
                SelectVideoByIdVo.isFansFlag === 1
                  ? deleteFollowAxios(SelectVideoByIdVo.upUser.id)
                  : addFollowAxios(SelectVideoByIdVo.upUser.id)
              "
            >{{ SelectVideoByIdVo.isFansFlag === 1 ? "已关注" : "+ 关注" }}</button>
          </div>
          <!-- 非全屏时：作者胶囊挂在播放器左上角（全屏由 intoVideoAllDisplayIngFlagCreator 接管） -->
          <div
            v-show="videoFeatureShowFlag && !intoVideoAllDisplayIngFlag"
            class="player-creator-chip"
            @mouseover="handlerCleanTime(), (videoLeave = true)"
            @mouseleave="videoLeave = false"
          >
            <UserHoverCard
              :user-id="Number(SelectVideoByIdVo.upUser.id) || 0"
              :avatar="SelectVideoByIdVo.upUser?.avatarAddress"
              :nickname="SelectVideoByIdVo.upUser.userName || ''"
              :avatar-size="30"
            >
              <template #reference>
                <span class="player-creator-chip-trigger">
                  <img
                    :src="SelectVideoByIdVo.upUser?.avatarAddress"
                    class="player-creator-chip-avatar"
                    alt=""
                    @click.stop="openHome(1, SelectVideoByIdVo.upUser.id)"
                  />
                  <button
                    type="button"
                    class="player-creator-chip-name"
                    :class="{ 'rainbow-name': SelectVideoByIdVo.upUser.nameColor === store.userNameColorRainbow }"
                    :style="SelectVideoByIdVo.upUser.nameColor && SelectVideoByIdVo.upUser.nameColor !== store.userNameColorRainbow ? { color: SelectVideoByIdVo.upUser.nameColor } : {}"
                    @click.stop="openHome(1, SelectVideoByIdVo.upUser.id)"
                  >{{ SelectVideoByIdVo.upUser.userName }}</button>
                </span>
              </template>
            </UserHoverCard>
            <button
              v-if="String(SelectVideoByIdVo.upUser.id) !== String(store.userId)"
              type="button"
              class="player-creator-chip-follow"
              v-debounce="300"
              :aria-pressed="SelectVideoByIdVo.isFansFlag === 1"
              @click.stop="
                SelectVideoByIdVo.isFansFlag === 1
                  ? deleteFollowAxios(SelectVideoByIdVo.upUser.id)
                  : addFollowAxios(SelectVideoByIdVo.upUser.id)
              "
            >{{ SelectVideoByIdVo.isFansFlag === 1 ? "已关注" : "+ 关注" }}</button>
          </div>
          <!-- 开始播放 -->
          <button
            v-show="!pausedOrPlayVideoFlag && upVideoProgress < 100"
            class="player-start-button"
            type="button"
            aria-label="播放"
            @click="playUpVideo"
            @mouseover="upVideoStartPlayFlag = true"
            @mouseleave="upVideoStartPlayFlag = false"
          >
          <img
            :class="{
              startplaywhiteintoVideoAllDisplayIngFlag:
                intoVideoAllDisplayIngFlag,
            }"
            v-show="!pausedOrPlayVideoFlag && !upVideoStartPlayFlag"
            src="/img/开始播放灰.png"
            class="up-video-start-play-white"
          />
          <img
            :class="{
              startplaywhiteintoVideoAllDisplayIngFlag:
                intoVideoAllDisplayIngFlag,
            }"
            v-show="!pausedOrPlayVideoFlag && upVideoStartPlayFlag"
            src="/img/开始播放白.png"
            class="up-video-start-play-white"
          />
          </button>
          <div v-show="videoWaitingFlag" class="video-waiting">
            <div></div>
          </div>
          <div v-if="remoteVideoUnavailable" class="video-source-error" role="alert">
            视频已经失效
          </div>
          <div
            ref="playerChrome"
            class="player-chrome"
             :class="{ 'is-visible': videoFeatureShowFlag || !pausedOrPlayVideoFlag || danmakuEmojiOpen || danmakuEmojiOpen2 }"
            @pointerenter="videoFeatureShowFlag = true, handlerCleanTime(), videoLeave = true"
            @pointerleave="videoLeave = false, videoMove()"
          >
            <div
              class="player-timeline"
              role="slider"
              tabindex="0"
              aria-label="播放进度"
              aria-valuemin="0"
              aria-valuemax="100"
              :aria-valuenow="Math.round(upVideoProgress)"
              :aria-valuetext="`${formattedTime} / ${videoTotalTime}`"
              @pointerdown.prevent="startProgressDrag($event)"
              @pointermove="updateupVideoProgressImgPosition($event)"
              @pointerenter="upVideoProgressImg = true"
              @pointerleave="upVideoProgressImg = false"
              @keydown="handleProgressKeydown"
            >
              <progress
                ref="progressTrack"
                class="up-VideoProgress"
                :value="upVideoProgress"
                max="100"
              ></progress>
              <span class="player-progress-thumb" :style="{ left: `${upVideoProgress}%` }"></span>
              <span
                v-show="upVideoProgressImg"
                class="player-progress-time"
                :style="{ '--hover-position': `${upVideoProgressImgPosition}%` }"
              >{{ upVideoPointerMoveTime }}</span>
            </div>
            <div class="player-transport">
          <button type="button" class="player-tool-button" v-show="videoFeatureShowFlag && !pausedOrPlayVideoFlag" aria-label="播放" title="播放 (Space)" @click="playUpVideo" @mouseover="upVideoPlayFlag = true" @mouseleave="(upVideoPlayFlag = false)">
          <img
            :class="{
              playwhiteintoVideoAllDisplayIngFlag: intoVideoAllDisplayIngFlag,
            }"
            v-show="videoFeatureShowFlag && !pausedOrPlayVideoFlag"
            class="up-video-play-bottom-play"
            :src="upVideoPlayFlag ? upVideoPlayWhite : upVideoPlayGray"
          />
          </button>
          <button type="button" class="player-tool-button" v-show="videoFeatureShowFlag && pausedOrPlayVideoFlag" aria-label="暂停" title="暂停 (Space)" @click="pausedUpVideo" @mouseover="videoPausedFlag = true" @mouseleave="(videoPausedFlag = false)">
          <img
            :class="{
              playwhiteintoVideoAllDisplayIngFlag: intoVideoAllDisplayIngFlag,
            }"
            v-show="videoFeatureShowFlag && pausedOrPlayVideoFlag"
            class="up-video-play-bottom-play"
            :src="videoPausedFlag ? pausedVideoWhite : pausedVideoGray"
          />
          </button>
          <!-- 播放时间定位 -->
          <div
            class="videoPostion"
            v-if="
              history.watchCurrentTime !== undefined &&
              history.watchCurrentTime !== 0 &&
              closePostionFlag
            "
            :class="{
              closePostionFlagAllDisplay: intoVideoAllDisplayIngFlag,
            }"
          >
            <img
              class="img1"
              @mouseover="closePostionHoverFlag = true"
              @mouseleave="closePostionHoverFlag = false"
              src="/img/关闭视频定位.png"
              :class="{ closePostionHoverFlag: !closePostionHoverFlag }"
            />
            <img
              class="img2"
              @click="closePostionFlag = false"
              @mouseover="closePostionHoverFlag = true"
              @mouseleave="closePostionHoverFlag = false"
              src="/img/关闭视频定位粉.png"
              :class="{ closePostionHoverFlag: closePostionHoverFlag }"
            />
            <span>已为您定位至{{ history.watchVideoTime }}</span>
          </div>
          <!-- 时间 -->
          <div
            :class="{
              timeintoVideoAllDisplayIngFlag: intoVideoAllDisplayIngFlag,
            }"
            v-show="videoFeatureShowFlag && !upVideoInputTimeFlag"
            @click="reInputUpVideoTime"
            @mousemove="(videoLeave = true), handlerCleanTime()"
            @mouseleave="videoLeave = false"
            class="up-video-play-bottom-video-time-container"
          >
            <span style="margin-right: 10px">{{ formattedTime }}</span>
            <span
              style="
                font-size: 11px;
                position: absolute;
                transform: translate(-5.5px);
              "
              >/</span>
            <span style="margin-left: 5px">{{ videoTotalTime }}</span>
          </div>
          <div
            :class="{
              inputTimeintoVideoAllDisplayIngFlag: intoVideoAllDisplayIngFlag,
            }"
            v-show="videoFeatureShowFlag && upVideoInputTimeFlag"
            @mousemove="(videoLeave = true), handlerCleanTime()"
            @mouseleave="videoLeave = false"
            class="up-video-play-bottom-video-time-input-container"
          >
            <input
              type="text"
              class="up-video-play-bottom-video-time-input"
              @keydown.enter="enterUpVideoTime"
              v-model="inputUpVideoTimeValue"
            />
          </div>
          <!-- 弹幕  -->
          <!-- 打开或关闭弹幕  -->
          <button type="button" class="player-tool-button" v-show="intoVideoAllDisplayIngFlag && videoFeatureShowFlag" :aria-pressed="openOrCloseScrollingFlag" aria-label="弹幕开关" title="弹幕开关 (D)" @click="openOrCloseScrollingFlag = !openOrCloseScrollingFlag">
          <img
            class="up-video-play-bottom-video-close-open-scrolling"
            :class="{
              openOrCloseScrollingintovideoAllDisplayIngFlag:
                intoVideoAllDisplayIngFlag,
            }"
            v-show="
              openOrCloseScrollingFlag &&
              intoVideoAllDisplayIngFlag &&
              videoFeatureShowFlag
            "
            :src="openScrollingWhite"
          />
          <span
            class="up-video-play-bottom-video-close-open-scrolling-info"
            v-show="
              !openOrCloseScrollingFlag &&
              openOrCloseScrollingInfoFlag &&
              intoVideoAllDisplayIngFlag
            "
            >打开弹幕(d)</span>
          <img
            class="up-video-play-bottom-video-open-close-scrolling"
            :class="{
              openOrCloseScrollingintovideoAllDisplayIngFlag:
                intoVideoAllDisplayIngFlag,
            }"
            v-show="
              !openOrCloseScrollingFlag &&
              intoVideoAllDisplayIngFlag &&
              videoFeatureShowFlag
            "
            :src="closeScrollingWhite"
          />
          <span
            class="up-video-play-bottom-video-close-open-scrolling-info"
            v-show="
              openOrCloseScrollingFlag &&
              openOrCloseScrollingInfoFlag &&
              intoVideoAllDisplayIngFlag
            "
            >关闭弹幕(d)</span>
          </button>
          <!-- 弹幕设置 -->
          <button
            type="button"
            class="player-tool-button"
            aria-label="弹幕设置"
            :aria-expanded="openPlayerPanel === 'danmaku'"
            v-show="
              !openOrCloseScrollingFlag &&
              intoVideoAllDisplayIngFlag &&
              videoFeatureShowFlag
            "
            @click="togglePlayerPanel('danmaku')"
          >
            <img
              class="up-video-play-bottom-video-close-setting-scrolling"
              :src="scrollingSettingWhite"
            />
          </button>
          <div
            v-show="
              openOrCloseScrollingFlag &&
              intoVideoAllDisplayIngFlag &&
              videoFeatureShowFlag
            "
            :class="{
              settingScrollintovideoAllDisplayIngFlag: intoVideoAllDisplayIngFlag,
              'is-panel-open': openPlayerPanel === 'danmaku',
            }"
            class="up-video-play-bottom-video-setting-scrolling-container player-popover"
            @pointerenter="openPlayerPopover($event, 'danmaku')"
            @pointerleave="leavePlayerPopover"
          >
            <button type="button" class="player-tool-button" aria-label="弹幕设置" :aria-expanded="openPlayerPanel === 'danmaku'" @click="togglePlayerPanel('danmaku')">
            <img
              class="up-video-play-bottom-video-setting-scrolling"
              :class="{settingScrollintovideoAllDisplayIngFlag: intoVideoAllDisplayIngFlag,}"
              :src="scrollingSettingWhite"
            />
            </button>
            <div
              class="up-video-play-bottom-video-setting-scrolling-info-container"
              :class="{intoUpVideoPlayBottomVideoSettingScrollingInfoContainer: intoVideoAllDisplayIngFlag,}"
            >
              <span
                style="
                  position: absolute;
                  transform: translate(18px, 10px);
                  cursor: pointer;
                  color: white;
                "
                >按类型屏蔽</span>
              <!-- 屏蔽滚动弹幕 -->
              <div
                class="roll-scrolling-container"
                @mouseover="scrollingRollHoverFlag = true"
                @mouseleave="scrollingRollHoverFlag = false"
                @click="scrollingRollOpenFlag = !scrollingRollOpenFlag"
              >
                <img
                  class="roll-scrolling-img"
                  v-show="!scrollingRollOpenFlag"
                  :src="
                    scrollingRollHoverFlag
                      ? hiddenRollScrollingWhite
                      : hiddenRollScrollingGray
                  "
                />
                <img
                  class="roll-scrolling-img"
                  v-show="scrollingRollOpenFlag"
                  :src="hiddenRollScrollingBlue"
                />
                <span
                  class="roll-scrolling-text"
                  :class="{
                    rollScrollingText: scrollingRollOpenFlag,
                    scrollingRollHoverFlag: scrollingRollHoverFlag,
                  }"
                  >滚动</span>
              </div>
              <!-- 屏蔽固定弹幕 -->
              <div
                class="fixed-scrolling-container"
                @mouseover="scrollingFilexdHoverFlag = true"
                @mouseleave="scrollingFilexdHoverFlag = false"
                @click="scrollingFilexdOpenFlag = !scrollingFilexdOpenFlag"
              >
                <img
                  class="fixed-scrolling-img"
                  v-show="!scrollingFilexdOpenFlag"
                  :src="
                    scrollingFilexdHoverFlag
                      ? hiddenScrollingFiexdWhite
                      : hiddenScrollingFiexdGray
                  "
                />
                <img
                  class="fixed-scrolling-img"
                  v-show="scrollingFilexdOpenFlag"
                  :src="hiddenScrollingFiexdBlue"
                />
                <span
                  class="fixed-scrolling-text"
                  :class="{
                    fixedScrollingText: scrollingFilexdOpenFlag,
                    scrollingFilexdHoverFlag: scrollingFilexdHoverFlag,
                  }"
                  >固定</span>
              </div>
              <!-- 勾选设置  -->
              <div
                class="chckbox-container"
                @mouseover="checkBoxHoverFlag = true"
                @mouseleave="checkBoxHoverFlag = false"
                @click="checkBoxOpenFlag = !checkBoxOpenFlag"
              >
                <img
                  class="setting-scrolling-checkbox"
                  v-show="!checkBoxOpenFlag"
                  :src="checkBoxHoverFlag ? checkBoxWhite : checkBoxs"
                />
                <img
                  class="setting-scrolling-checkbox"
                  v-show="checkBoxOpenFlag"
                  :src="checkBoxBlue"
                />
                <span
                  class="setting-scrolling-text"
                  :class="{ checkBoxHoverFlag: checkBoxHoverFlag }"
                  >弹幕速度同步播放倍数</span>
              </div>
              <!-- 滑块属性值设置 -->
              <div class="scrolling-slider-container">
                <div>
                  <span>显示区域</span>
                  <input
                    class="scrolling-display-slider"
                    :class="{
                      scrollingDisplayAreaValue:
                        parseInt(scrollingDisplayAreaValue) === 0,
                      scrollingDisplayAreaValue1:
                        parseInt(scrollingDisplayAreaValue) === 25,
                      scrollingDisplayAreaValue2:
                        parseInt(scrollingDisplayAreaValue) === 50,
                      scrollingDisplayAreaValue3:
                        parseInt(scrollingDisplayAreaValue) === 75,
                    }"
                    type="range"
                    min="0"
                    max="100"
                    step="25"
                    v-model="scrollingDisplayAreaValue"
                    aria-label="弹幕显示区域"
                    :style="{ background: `linear-gradient(to right, var(--brand) ${scrollingDisplayAreaValue}%, #424242 ${scrollingDisplayAreaValue}%, #424242 100%)` }"
                  />
                  <span
                    class="silder-pointer1"
                    @click="scrollingDisplayAreaValue = '0'"
                  ></span><span
                    class="silder-pointer2"
                    @click="scrollingDisplayAreaValue = '25'"
                  ></span><span
                    class="silder-pointer3"
                    @click="scrollingDisplayAreaValue = '50'"
                  ></span><span
                    class="silder-pointer4"
                    @click="scrollingDisplayAreaValue = '75'"
                  ></span><span
                    class="silder-pointer5"
                    @click="scrollingDisplayAreaValue = '100'"
                  ></span>
                  <span
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      word-break: normal !important;
                    "
                    >{{ scrollingDisplayAreaValue }}%</span>
                </div>
                <div>
                  <span>不透明度</span>
                  <input
                    class="scrolling-display-slider"
                    :style="{
                      background: `linear-gradient(to right, var(--brand) ${scrollingDisplayOpacityValue}%, #424242 ${scrollingDisplayOpacityValue}%, #424242 100%)`,
                    }"
                    type="range"
                    min="0"
                    max="100"
                    step="1"
                    v-model="scrollingDisplayOpacityValue"
                    aria-label="弹幕不透明度"
                  />
                  <span
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      word-break: normal !important;
                    "
                    >{{ scrollingDisplayOpacityValue }}%</span>
                </div>
                <div>
                  <span>弹幕字号</span>
                  <input
                    class="scrolling-display-slider"
                    :style="{
                      background: `linear-gradient(to right, var(--brand) ${scrollingDisplayFontSizeValue}%, #424242 ${scrollingDisplayFontSizeValue}%, #424242 100%)`,
                    }"
                    type="range"
                    min="0"
                    max="100"
                    step="1"
                    v-model="scrollingDisplayFontSizeValue"
                    aria-label="弹幕字号"
                  />
                  <span
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      word-break: normal !important;
                    "
                    >{{ scrollingDisplayFontSizeValue }}%</span>
                </div>
                <div v-show="!checkBoxOpenFlag">
                  <span>弹幕速度</span>
                  <input
                    class="scrolling-display-slider"
                    :class="{
                      scrollingDisplayAreaValue:
                        scrollingDisplaySpeedValue === '0',
                      scrollingDisplayAreaValue1:
                        scrollingDisplaySpeedValue === '25',
                      scrollingDisplayAreaValue2:
                        scrollingDisplaySpeedValue === '50' ||
                        scrollingDisplaySpeedValue === 50,
                      scrollingDisplayAreaValue3:
                        scrollingDisplaySpeedValue === '75',
                      scrollingDisplayAreaValue4:
                        scrollingDisplaySpeedValue === '100',
                    }"
                    type="range"
                    min="0"
                    max="100"
                    step="25"
                    v-model="scrollingDisplaySpeedValue"
                    aria-label="弹幕速度"
                    :style="{ background: `linear-gradient(to right, var(--brand) ${scrollingDisplaySpeedValue}%, #424242 ${scrollingDisplaySpeedValue}%, #424242 100%)` }"
                  />
                  <span
                    class="silder-pointer1"
                    @click="scrollingDisplaySpeedValue = '0'"
                  ></span><span
                    class="silder-pointer2"
                    @click="scrollingDisplaySpeedValue = '25'"
                  ></span><span
                    class="silder-pointer3"
                    @click="scrollingDisplaySpeedValue = '50'"
                  ></span><span
                    class="silder-pointer4"
                    @click="scrollingDisplaySpeedValue = '75'"
                  ></span><span
                    class="silder-pointer5"
                    @click="scrollingDisplaySpeedValue = '100'"
                  ></span>
                  <span
                    v-show="scrollingDisplaySpeedValue === '0'"
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      width: 24px;
                    "
                    >极慢</span>
                  <span
                    v-show="scrollingDisplaySpeedValue === '25'"
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      width: 24px;
                    "
                    >较慢</span>
                  <span
                    v-show="
                      scrollingDisplaySpeedValue === '50' ||
                      scrollingDisplaySpeedValue === 50
                    "
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      width: 24px;
                    "
                    >正常</span>
                  <span
                    v-show="scrollingDisplaySpeedValue === '75'"
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      width: 24px;
                    "
                    >较快</span>
                  <span
                    v-show="scrollingDisplaySpeedValue === '100'"
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      width: 24px;
                    "
                    >极快</span>
                </div>
              </div>
            </div>
          </div>
          <!-- 弹幕输入框 -->
          <!-- 关闭 发送弹幕区域 -->
          <div
            v-show="
              !openOrCloseScrollingFlag &&
              intoVideoAllDisplayIngFlag &&
              videoFeatureShowFlag
            "
            class="up-video-play-bottom-video-open-scrolling-container2"
            :class="{
              inputContainerintoVideoAllDisplayIngFlag:
                intoVideoAllDisplayIngFlag,
            }"
          >
            <span
              style="color: #b9b7b8"
              :style="{ display: store.userId ? 'initial' : 'none' }"
              >&nbsp;&nbsp;已关闭弹幕</span>
            <span
              v-show="store.userId === null"
              style="color: #b9b7b8; position: absolute"
              >请先
              <span
                style="color: #0FA68E; cursor: pointer"
                @click="
                  loginDialogVisibleFlag === 0
                    ? (loginDialogVisibleFlag = 1)
                    : (loginDialogVisibleFlag = 0)
                "
                >登录</span>
              或
              <span
                style="color: #0FA68E; cursor: pointer"
                @click="
                  loginDialogVisibleFlag === 2
                    ? (loginDialogVisibleFlag = 3)
                    : (loginDialogVisibleFlag = 2)
                "
                >注册</span></span>
            <span style="transform: translate(276.5px, -1px)"
              ><a
                class="scrolling-regulation1"
                target="_blank"
                href="https://www.qingmang.com/blackboard/help.html#/?qid=f80ff5461cc94a53a24fd1a42ce90fe0"
                >互动规范 ></a
              ></span>
            <span class="send-scrolling-btn-close1">发送</span>
          </div>
          <!-- 打开 发送弹幕区域 -->
          <div
            :class="{
              inputContainerintoVideoAllDisplayIngFlag:
                intoVideoAllDisplayIngFlag,
            }"
             v-show="
               openOrCloseScrollingFlag &&
               intoVideoAllDisplayIngFlag &&
               (videoFeatureShowFlag || danmakuEmojiOpen)
             "
             class="up-video-play-bottom-video-open-scrolling-container1"
          >
            <div
            :style="{ display: store.userId ? 'initial' : 'none' }"
              class="up-video-play-bottom-video-open-scrolling-color-container player-popover"
              :class="{ 'is-panel-open': openPlayerPanel === 'text' }"
              @pointerenter="openPlayerPopover($event, 'text')"
              @pointerleave="leavePlayerPopover"
            >
              <button type="button" class="player-tool-button" aria-label="弹幕样式" :aria-expanded="openPlayerPanel === 'text'" @click="togglePlayerPanel('text')" @mouseover="showScrollingColorFlag = true" @mouseleave="showScrollingColorFlag = false">
              <img
                class="up-video-play-bottom-video-close-scrolling-color"
                :src="
                  showScrollingColorFlag
                    ? scrollingColorBlue
                    : scrollingColorWhite
                "
              />
              </button>
              <div
                :class="{ predefineColorsHoverFlag: predefineColorsHoverFlag }"
                class="up-video-play-bottom-video-open-scrolling-color-info-container"
              >
                <span>字号</span>
                <div
                  class="up-video-play-bottom-video-open-scrolling-color-info-container-font"
                >
                  <span
                    class="ss"
                    v-show="sendScrollingFontSize !== 16"
                    style="margin-right: 5px"
                    @click="sendScrollingFontSize = 16"
                    >小</span>
                  <span
                    v-show="sendScrollingFontSize === 16"
                    style="margin-right: 5px; background-color: #0FA68E"
                    @click="sendScrollingFontSize = 16"
                    >小</span>
                  <span
                    class="ss"
                    v-show="sendScrollingFontSize !== 20"
                    style="margin-left: 5px"
                    @click="sendScrollingFontSize = 20"
                    >标准</span>
                  <span
                    v-show="sendScrollingFontSize === 20"
                    style="margin-left: 5px; background-color: #0FA68E"
                    @click="sendScrollingFontSize = 20"
                    >标准</span>
                </div>
                <div style="margin-top: 15px">模式</div>
                <div
                  class="up-video-play-bottom-video-open-scrolling-color-info-container-pattern"
                >
                  <div
                    class="scrolling-pattern-roll-container"
                    @mouseover="scrollingRollHoverFlag = true"
                    @mouseleave="scrollingRollHoverFlag = false"
                  >
                    <img
                      class="aa"
                      v-show="scrollingPattern !== 1"
                      :src="
                        scrollingRollHoverFlag
                          ? scrollingRollWhite
                          : scrollingRollGray
                      "
                      @click="scrollingPattern = 1"
                    />
                    <img
                      style="width: 24.5px; height: 22px"
                      v-show="scrollingPattern === 1"
                      :src="scrollingRollBlue"
                    />
                    <div
                      v-show="scrollingPattern !== 1"
                      class="cc"
                      @click="scrollingPattern = 1"
                    >
                      滚动
                    </div>
                    <div class="cc2" v-show="scrollingPattern === 1">滚动</div>
                  </div>
                  <div
                    class="scrolling-pattern-top-container"
                    @mouseover="scrollingTopHoverFlag = true"
                    @mouseleave="scrollingTopHoverFlag = false"
                  >
                    <img
                      class="aa"
                      v-show="scrollingPattern !== 2"
                      :src="
                        scrollingTopHoverFlag
                          ? topScrollingWhite
                          : topScrollingGray
                      "
                      @click="scrollingPattern = 2"
                    />
                    <img
                      style="width: 25px; height: 22px"
                      v-show="scrollingPattern === 2"
                      :src="topScrollingBlue"
                    />
                    <div
                      v-show="scrollingPattern !== 2"
                      class="cc"
                      @click="scrollingPattern = 2"
                    >
                      顶部
                    </div>
                    <div class="cc2" v-show="scrollingPattern === 2">顶部</div>
                  </div>
                  <div
                    class="scrolling-pattern-bottom-container"
                    @mouseover="scrollingBottomHoverFlag = true"
                    @mouseleave="scrollingBottomHoverFlag = false"
                  >
                    <img
                      class="aa"
                      v-show="scrollingPattern !== 3"
                      :src="
                        scrollingBottomHoverFlag
                          ? bottomScrollingWhite
                          : bottomScrollingGray
                      "
                      @click="scrollingPattern = 3"
                    />
                    <img
                      style="width: 24.5px; height: 22px"
                      v-show="scrollingPattern === 3"
                      :src="bottomScrollingBlue"
                    />
                    <div
                      class="cc"
                      v-show="scrollingPattern !== 3"
                      @click="scrollingPattern = 3"
                    >
                      底部
                    </div>
                    <div class="cc2" v-show="scrollingPattern === 3">底部</div>
                  </div>
                </div>
                <div class="up-video-play-bottom-video-open-scrolling-color-info-container-color">
                  <span>颜色</span>
                  <el-color-picker
                    class="scrolling-color-picker"
                    popper-class="video-danmaku-color-palette"
                    :teleported="false"
                    v-model="sendScrollingColor"
                    :sizeshow-alpha="false"
                    :predefine="predefineColors"
                    @change="sendScrollingColorful = 0"
                  />
                   <div
                     v-if="store.colorfulVisible"
                     class="scrolling-colorful-picker"
                     :class="{ 'scrolling-colorful-picker-active': sendScrollingColorful === 1 }"
                     @click="store.colorfulSendable ? (sendScrollingColorful = 1) : ElMessage.warning({ message: '需要达到 Lv.' + store.colorfulSendableLevel + ' 才能发送彩色弹幕', appendTo: intoVideoAllDisplayIngFlag ? upVideoContainer : document.body })"
                   >
                     <span class="scrolling-colorful-picker-text"></span>
                   </div>
                </div>
              </div>
            </div>
             <div
               ref="danmakuInputEl"
               :style="{ display: store.userId ? 'initial' : 'none' }"
               class="up-video-play-bottom-video-close-scrolling-input1"
               contenteditable="true"
               role="textbox"
               data-placeholder="输入弹幕"
               @focus="sendScrollingInputStatus = true"
               @blur="sendScrollingInputStatus = false; syncDanmakuInput(1)"
               @input="syncDanmakuInput(1)"
               @keydown.enter.prevent="sendScrollingAxios"
             ></div>
            <span
              v-show="store.userId === null"
              style="color: #b9b7b8; position: absolute"
              >请先
              <span
                style="color: #0FA68E; cursor: pointer"
                @click="
                  loginDialogVisibleFlag === 0
                    ? (loginDialogVisibleFlag = 1)
                    : (loginDialogVisibleFlag = 0)
                "
                >登录</span>
              或
              <span
                style="color: #0FA68E; cursor: pointer"
                @click="
                  loginDialogVisibleFlag === 2
                    ? (loginDialogVisibleFlag = 3)
                    : (loginDialogVisibleFlag = 2)
                "
                >注册</span></span>
            <span style="transform: translate(323.5px, -1px)"
              ><a
                class="scrolling-regulation1"
                target="_blank"
                href="https://www.qingmang.com/blackboard/help.html#/?qid=f80ff5461cc94a53a24fd1a42ce90fe0"
                >互动规范 ></a
              ></span>
<span v-if="store.danmakuEmojiSendable" style="position:relative;display:inline-block;margin-right:6px;">
                  <button type="button" class="player-tool-button" @click.stop="danmakuEmojiOpen = !danmakuEmojiOpen; videoFeatureShowFlag = true; handlerCleanTime()">
                    <svg viewBox="0 0 24 24" aria-hidden="true" style="width:18px;height:18px;fill:none;stroke:currentColor;stroke-width:1.6;stroke-linecap:round;stroke-linejoin:round;"><circle cx="12" cy="12" r="9"/><path d="M8 14a4 4 0 0 0 8 0M8 9h.01M16 9h.01"/></svg>
                  </button>
                  <div v-show="danmakuEmojiOpen" class="message-emoji-list" style="position:absolute;bottom:42px;right:0;z-index:2000;">
                    <div class="emoji-title">表情</div>
                    <div class="emoji-grid">
                      <button v-for="number in (store.danmakuEmojiSendableLevel8 ? 107 : (store.danmakuEmojiSendableLevel7 ? 82 : 52))" :key="number" type="button" class="comment-emoji-content" @mousedown.prevent @click="insertDanmakuEmoji(number + 69)">
                        <img class="comment-emoji-img" :src="`/img/emoji/${number + 69}.png`" alt="" loading="lazy" />
                      </button>
                    </div>
                  </div>
                </span>
             <span class="send-scrolling-btn-open1" @click="sendScrollingAxios"
              >发送</span>
          </div>
          <!-- 倍速 -->
          <div
            :class="{ sppedVideoAllDisplayIngFlag: intoVideoAllDisplayIngFlag, 'is-panel-open': openPlayerPanel === 'speed' }"
            v-show="videoFeatureShowFlag"
            @mousemove="(videoLeave = true), handlerCleanTime()"
            @mouseleave="videoLeave = false"
            class="up-video-play-bottom-video-spped player-popover"
            @pointerenter="openPlayerPopover($event, 'speed')"
            @pointerleave="leavePlayerPopover"
            >
            <button type="button" class="player-tool-button" :aria-expanded="openPlayerPanel === 'speed'" @click="togglePlayerPanel('speed')">倍速</button>
            <div class="up-video-play-bottom-video-speed-container" @click="openPlayerPanel = null">
              <button type="button"
                @click="
                  (selectVideoSpped = 1), (upVideoPlayer.playbackRate = 2.0)
                "
                :class="{ selectVideoSpped: selectVideoSpped === 1 }"
                >2.0x</button>
              <button type="button"
                @click="
                  (selectVideoSpped = 2), (upVideoPlayer.playbackRate = 1.5)
                "
                :class="{ selectVideoSpped: selectVideoSpped === 2 }"
                >1.5x</button>
              <button type="button"
                @click="
                  (selectVideoSpped = 3), (upVideoPlayer.playbackRate = 1.25)
                "
                :class="{ selectVideoSpped: selectVideoSpped === 3 }"
                >1.25x</button>
              <button type="button"
                @click="(selectVideoSpped = 4), (upVideoPlayer.playbackRate = 1)"
                :class="{ selectVideoSpped: selectVideoSpped === 4 }"
                >1.0x</button>
              <button type="button"
                @click="
                  (selectVideoSpped = 5), (upVideoPlayer.playbackRate = 0.75)
                "
                :class="{ selectVideoSpped: selectVideoSpped === 5 }"
                >0.75x</button>
              <button type="button"
                @click="
                  (selectVideoSpped = 6), (upVideoPlayer.playbackRate = 0.5)
                "
                :class="{ selectVideoSpped: selectVideoSpped === 6 }"
                >0.5x</button>
            </div>
          </div>
          <!-- 音量 -->
          <div
            :class="{ audioVideoAllDisplayIngFlag: intoVideoAllDisplayIngFlag, 'is-panel-open': openPlayerPanel === 'volume' }"
            class="up-video-play-bottom-video-audio-container player-popover"
            @pointerenter="openPlayerPopover($event, 'volume')"
            @pointerleave="leavePlayerPopover"
            v-show="videoFeatureShowFlag"
            @mousemove="(videoLeave = true), handlerCleanTime()"
            @mouseleave="videoLeave = false"
          >
            <button type="button" class="player-tool-button" v-show="videoCloseAudioOrOpenAudioFlag" aria-label="静音" title="静音 (M)" @click="(videoCloseAudioOrOpenAudioFlag = false), (upVideoPlayer.muted = true), (closeAudioFlag = true)" @mouseover="audioFlag = true" @mouseleave="audioFlag = false">
            <img
              v-show="videoFeatureShowFlag && videoCloseAudioOrOpenAudioFlag"
              :src="audioFlag ? audioWhite : audioGray"
              class="up-video-play-bottom-video-audio"
              :class="{intoAllDisplayFlagUpVideoPlayBottomVideoAudio: intoVideoAllDisplayIngFlag}"
            />
            </button>
            <button type="button" class="player-tool-button" v-show="!videoCloseAudioOrOpenAudioFlag" aria-label="取消静音" title="取消静音 (M)" @click="(videoCloseAudioOrOpenAudioFlag = true), (upVideoPlayer.muted = false), (audioFlag = true)" @mouseover="closeAudioFlag = true" @mouseleave="closeAudioFlag = false">
            <img
              v-show="videoFeatureShowFlag && !videoCloseAudioOrOpenAudioFlag"
              :src="closeAudioFlag ? closeAudioWhite : closeAudioGray"
              class="up-video-play-bottom-video-colse-audio"
              :class="{intoAllDisplayFlagUpVideoPlayBottomVideoAudio2: intoVideoAllDisplayIngFlag}"
            />
            </button>
            <div
              :class="{
                videoCloseAudioOrOpenAudioFlag: !videoCloseAudioOrOpenAudioFlag,
                intoUpVideoPlayBottomVideoSetAudio: intoVideoAllDisplayIngFlag
              }"
              class="up-video-play-bottom-video-set-audio"
            >
              <span class="up-video-play-bottom-video-audio-value">
                {{ videoAudio }}
              </span>
              <div>
                <input
                  :style="{
                    background: `linear-gradient(to right, var(--brand) ${videoAudio}%, white ${videoAudio}%, white 100%)`,
                  }"
                  class="volume-slider"
                  type="range"
                  min="0"
                  max="100"
                  step="1"
                  v-model="videoAudio"
                  @input="upVideoPlayer.volume = videoAudio / 100"
                />
              </div>
            </div>
          </div>
          <!-- 设置 -->
          <div
            :class="{ setVideoAllDisplayIngFlag: intoVideoAllDisplayIngFlag, 'is-panel-open': openPlayerPanel === 'settings' }"
            v-show="videoFeatureShowFlag"
            class="up-video-play-bottom-video-setting-container player-popover"
            @pointerenter="openPlayerPopover($event, 'settings')"
            @pointerleave="leavePlayerPopover"
            @mousemove="(videoLeave = true), handlerCleanTime()"
            @mouseleave="videoLeave = false"
          >
            <button type="button" class="player-tool-button" :aria-expanded="openPlayerPanel === 'settings'" aria-label="播放设置" @click="togglePlayerPanel('settings')" @mouseover="videoSettingFlag = true" @mouseleave="videoSettingFlag = false">
            <img
              :src="videoSettingFlag ? videoSettingWhite : videoSettingGray"
              class="up-video-play-bottom-video-setting"
            />
            </button>
            <div class="up-video-play-bottom-video-set-container">
              <span @click="setVideoMirrorFlag = !setVideoMirrorFlag"
                >镜像画面
                <el-switch
                  @click.stop
                  class="custom-switch"
                  v-model="setVideoMirrorFlag"
              /></span>
              <span @click="setVideoAutoRePlayFlag = !setVideoAutoRePlayFlag"
                >循环播放
                <el-switch
                  @click.stop
                  class="custom-switch"
                  v-model="setVideoAutoRePlayFlag"
              /></span>
              <span @click="setVideoOpenAutoPlayFlag = !setVideoOpenAutoPlayFlag"
                >自动开播
                <el-switch
                  class="custom-switch"
                  @click.stop
                  v-model="setVideoOpenAutoPlayFlag"
              /></span>
            </div>
          </div>
          <!-- 画中画 -->
          <button v-show="videoFeatureShowFlag" type="button" class="player-tool-button" aria-label="画中画" title="画中画" @click="togglePictureInPicture" @mouseover="(fullScreenExitFlag = true), (showFullScreenExitFlag = true)" @mouseleave="(fullScreenExitFlag = false), (showFullScreenExitFlag = false)">
          <img
            :class="{
              fullScreenExitintoVideoAllDisplayIngFlag:
                intoVideoAllDisplayIngFlag,
            }"
            v-show="videoFeatureShowFlag"
            :src="fullScreenExitFlag ? fullScreenExitWhite : fullScreenExitGray"
            class="up-video-play-bottom-video-fullScreenExit"
          />
          </button>
          <span
            :class="{
              fullScreenExitInfointoVideoAllDisplayIngFlag:
                intoVideoAllDisplayIngFlag,
            }"
            v-show="showFullScreenExitFlag && !openOrCloseFullScreenExitFlag"
            class="up-video-play-bottom-video-fullScreenExit-text"
            >开启画中画</span>
          <span
            :class="{
              fullScreenExitInfointoVideoAllDisplayIngFlag:
                intoVideoAllDisplayIngFlag,
            }"
            v-show="showFullScreenExitFlag && openOrCloseFullScreenExitFlag"
            class="up-video-play-bottom-video-fullScreenExit-text"
            >退出画中画</span>
          <!-- 宽屏模式 -->
          <button
            v-show="videoFeatureShowFlag && !intoVideoAllDisplayIngFlag"
            type="button"
            class="player-tool-button player-theater-button"
            :aria-pressed="isTheaterMode"
            :aria-label="isTheaterMode ? '退出宽屏' : '宽屏模式'"
            :title="isTheaterMode ? '退出宽屏' : '宽屏模式'"
            @click="isTheaterMode = !isTheaterMode"
            @mouseover="fullScreenFlag = true"
            @mouseleave="fullScreenFlag = false"
          >
          <img
            v-show="videoFeatureShowFlag && !intoVideoAllDisplayIngFlag"
            :src="fullScreenFlag ? fullScreenWhite : fullScreenGray"
            class="up-video-play-bottom-video-fullScreen"
          />
          </button>
          <!-- 网页全屏 -->
          <button
            v-show="videoFeatureShowFlag"
            type="button"
            class="player-tool-button player-web-fullscreen-button"
            :disabled="nativeFullscreen"
            :aria-pressed="isWebFullscreen"
            :aria-label="isWebFullscreen ? '退出网页全屏' : '网页全屏'"
            :title="isWebFullscreen ? '退出网页全屏 (Esc)' : '网页全屏'"
            @click="isWebFullscreen = !isWebFullscreen"
            @mouseover="webFullScreenFlag = true"
            @mouseleave="webFullScreenFlag = false"
          >
          <img
            v-show="videoFeatureShowFlag"
            :src="webFullScreenFlag ? webFullScreenWhite : webFullScreenGray"
            class="up-video-play-bottom-video-webFullScreen"
          />
          </button>
          <!-- 进入全屏 -->
          <button v-show="videoFeatureShowFlag" type="button" class="player-tool-button" :aria-label="nativeFullscreen ? '退出浏览器全屏' : '进入浏览器全屏'" title="浏览器全屏 (F)" @click="toggleFullscreen" @mouseover="(intoAllDisplayFlag = true), (intoVideoAllDisplayFlag = true)" @mouseleave="(intoAllDisplayFlag = false), (intoVideoAllDisplayFlag = false)">
          <img
            :class="{ IntoVideoAllDisplayIngFlag: intoVideoAllDisplayIngFlag }"
            v-show="videoFeatureShowFlag"
            :src="intoAllDisplayFlag ? intoAllDisplayWhite : intoAllDisplayGray"
            class="up-video-play-bottom-video-intoAllDisplay"
          />
          </button>
          <span
            v-show="intoVideoAllDisplayFlag && !intoVideoAllDisplayIngFlag"
            class="up-video-play-bottom-video-intoAllDisplay-text"
            >进入全屏(f)</span>
          <span
            :class="{
              InfoIntoVideoAllDisplayIngFlag: intoVideoAllDisplayIngFlag,
            }"
            v-show="intoVideoAllDisplayFlag && intoVideoAllDisplayIngFlag"
            class="up-video-play-bottom-video-intoAllDisplay-text"
            >退出全屏(f)</span>
          <div
            v-show="videoFeatureShowFlag"
            @mousemove="(videoLeave = true), handlerCleanTime()"
            @mouseleave="videoLeave = false"
            :class="{
              falseContainerIntoVideoAllDisplayIngFlag:
                intoVideoAllDisplayIngFlag,
            }"
            class="video-false-container"
          ></div>
            </div>
          </div>
          <!-- 快捷键提示  -->
          <div
            :class="{ keyInfoAllDisplay: intoVideoAllDisplayIngFlag }"
            v-show="keyInfo.length > 0"
            class="key-info"
          >
            {{ keyInfo }}
          </div>
          <!-- 快捷键音量提示 -->
          <div
            :class="{ audioInfoAllDisplay: intoVideoAllDisplayIngFlag }"
            v-show="audioInfoFlag"
            class="audio-info"
          >
            <img
              class="img1"
              v-show="parseInt(videoAudio) === 0"
              :src="closeAudioBlack"
            />
            <img
              class="img2"
              v-show="parseInt(videoAudio) !== 0"
              :src="audioBlack"
            />
            <span v-show="parseInt(videoAudio) !== 0">{{ videoAudio }}%</span>
            <span v-show="parseInt(videoAudio) === 0">静音</span>
          </div>
        </div>
        <div v-show="shareHover&&store.shareHover" class="video-share-container" @mouseover="shareHoverF(true)" @mouseleave="shareHoverF(false)"><videoShareC :shareHover="shareHover"/></div>
        <!-- 发送弹幕 -->
        <div class="up-video-play-bottom-video-scrolling-container">
          <span class="watch-num">
            <span v-if="offlinePreviewEnabled">离线预览 · </span>
            <span v-else-if="liveStatus === 'connected' && watchingNumber !== null">{{ watchingNumber }} 人正在看 · </span>
            <span v-else>{{ liveStatus === 'unavailable' ? '实时连接不可用' : liveStatus === 'reconnecting' ? '断线重连中' : '实时连接中' }} · </span>
            {{ SelectVideoByIdVo.upVideo.scrollingNumber }} 条弹幕</span>
          <!-- 打开或关闭弹幕  -->
          <button type="button" class="player-tool-button" :aria-pressed="openOrCloseScrollingFlag" aria-label="弹幕开关" title="弹幕开关 (D)" @click="openOrCloseScrollingFlag = !openOrCloseScrollingFlag" @mouseover="(showCloseScrollingFlag = true), (showOpenScrollingFlag = true), (openOrCloseScrollingInfoFlag = true)" @mouseleave="(showCloseScrollingFlag = false), (showOpenScrollingFlag = false), (openOrCloseScrollingInfoFlag = false)">
          <img
            class="up-video-play-bottom-video-close-open-scrolling"
            v-show="!openOrCloseScrollingFlag"
            :src="
              showCloseScrollingFlag ? closeScrollingBlue : closeScrollingGray
            "
          />
          <span
            class="up-video-play-bottom-video-close-open-scrolling-info"
            v-show="!openOrCloseScrollingFlag && openOrCloseScrollingInfoFlag"
            >打开弹幕(d)</span>
          <img
            class="up-video-play-bottom-video-open-close-scrolling"
            v-show="openOrCloseScrollingFlag"
            :src="showOpenScrollingFlag ? openScrollingBlue : openScrollingGray"
          />
          <span
            class="up-video-play-bottom-video-close-open-scrolling-info"
            v-show="openOrCloseScrollingFlag && openOrCloseScrollingInfoFlag"
            >关闭弹幕(d)</span>
          </button>
          <!-- 弹幕设置 -->
          <button
            type="button"
            class="player-tool-button"
            aria-label="弹幕设置"
            :aria-expanded="openPlayerPanel === 'danmaku'"
            v-show="!openOrCloseScrollingFlag"
            @click="togglePlayerPanel('danmaku')"
          >
            <img
              class="up-video-play-bottom-video-close-setting-scrolling"
              :src="
                showScrollingSettingFlag
                  ? scrollingSettingBlue
                  : scrollingSettingGray
              "
              @mouseover="showScrollingSettingFlag = true"
              @mouseleave="showScrollingSettingFlag = false"
            />
          </button>
          <div
            v-show="openOrCloseScrollingFlag"
            class="up-video-play-bottom-video-setting-scrolling-container player-popover"
            :class="{ 'is-panel-open': openPlayerPanel === 'danmaku' }"
            @pointerenter="openPlayerPopover($event, 'danmaku')"
            @pointerleave="leavePlayerPopover"
          >
            <button type="button" class="player-tool-button" aria-label="弹幕设置" :aria-expanded="openPlayerPanel === 'danmaku'" @click="togglePlayerPanel('danmaku')">
            <img
              class="up-video-play-bottom-video-setting-scrolling"
              :src="
                showScrollingSettingFlag
                  ? scrollingSettingBlue
                  : scrollingSettingGray
              "
              @mouseover="showScrollingSettingFlag = true"
              @mouseleave="showScrollingSettingFlag = false"
            />
            </button>
            <div
              class="up-video-play-bottom-video-setting-scrolling-info-container"
            >
              <span
                style="
                  position: absolute;
                  transform: translate(18px, 10px);
                  cursor: pointer;
                  color: white;
                "
                >按类型屏蔽</span>
              <!-- 屏蔽滚动弹幕 -->
              <div
                class="roll-scrolling-container"
                @mouseover="scrollingRollHoverFlag = true"
                @mouseleave="scrollingRollHoverFlag = false"
                @click="scrollingRollOpenFlag = !scrollingRollOpenFlag"
              >
                <img
                  class="roll-scrolling-img"
                  v-show="!scrollingRollOpenFlag"
                  :src="
                    scrollingRollHoverFlag
                      ? hiddenRollScrollingWhite
                      : hiddenRollScrollingGray
                  "
                />
                <img
                  class="roll-scrolling-img"
                  v-show="scrollingRollOpenFlag"
                  :src="hiddenRollScrollingBlue"
                />
                <span
                  class="roll-scrolling-text"
                  :class="{
                    rollScrollingText: scrollingRollOpenFlag,
                    scrollingRollHoverFlag: scrollingRollHoverFlag,
                  }"
                  >滚动</span>
              </div>
              <!-- 屏蔽固定弹幕 -->
              <div
                class="fixed-scrolling-container"
                @mouseover="scrollingFilexdHoverFlag = true"
                @mouseleave="scrollingFilexdHoverFlag = false"
                @click="scrollingFilexdOpenFlag = !scrollingFilexdOpenFlag"
              >
                <img
                  class="fixed-scrolling-img"
                  v-show="!scrollingFilexdOpenFlag"
                  :src="
                    scrollingFilexdHoverFlag
                      ? hiddenScrollingFiexdWhite
                      : hiddenScrollingFiexdGray
                  "
                />
                <img
                  class="fixed-scrolling-img"
                  v-show="scrollingFilexdOpenFlag"
                  :src="hiddenScrollingFiexdBlue"
                />
                <span
                  class="fixed-scrolling-text"
                  :class="{
                    fixedScrollingText: scrollingFilexdOpenFlag,
                    scrollingFilexdHoverFlag: scrollingFilexdHoverFlag,
                  }"
                  >固定</span>
              </div>
              <!-- 勾选设置  -->
              <div
                class="chckbox-container"
                @mouseover="checkBoxHoverFlag = true"
                @mouseleave="checkBoxHoverFlag = false"
                @click="checkBoxOpenFlag = !checkBoxOpenFlag"
              >
                <img
                  class="setting-scrolling-checkbox"
                  v-show="!checkBoxOpenFlag"
                  :src="checkBoxHoverFlag ? checkBoxWhite : checkBoxs"
                />
                <img
                  class="setting-scrolling-checkbox"
                  v-show="checkBoxOpenFlag"
                  :src="checkBoxBlue"
                />
                <span
                  class="setting-scrolling-text"
                  :class="{ checkBoxHoverFlag: checkBoxHoverFlag }"
                  >弹幕速度同步播放倍数</span>
              </div>
              <!-- 滑块属性值设置 -->
              <div class="scrolling-slider-container">
                <div>
                  <span>显示区域</span>
                  <input
                    class="scrolling-display-slider"
                    :class="{
                      scrollingDisplayAreaValue:
                        parseInt(scrollingDisplayAreaValue) === 0,
                      scrollingDisplayAreaValue1:
                        parseInt(scrollingDisplayAreaValue) === 25,
                      scrollingDisplayAreaValue2:
                        parseInt(scrollingDisplayAreaValue) === 50,
                      scrollingDisplayAreaValue3:
                        parseInt(scrollingDisplayAreaValue) === 75,
                    }"
                    type="range"
                    min="0"
                    max="100"
                    step="25"
                    v-model="scrollingDisplayAreaValue"
                    aria-label="弹幕显示区域"
                    :style="{ background: `linear-gradient(to right, var(--brand) ${scrollingDisplayAreaValue}%, #424242 ${scrollingDisplayAreaValue}%, #424242 100%)` }"
                  />
                  <span
                    class="silder-pointer1"
                    @click="scrollingDisplayAreaValue = '0'"
                  ></span><span
                    class="silder-pointer2"
                    @click="scrollingDisplayAreaValue = '25'"
                  ></span><span
                    class="silder-pointer3"
                    @click="scrollingDisplayAreaValue = '50'"
                  ></span><span
                    class="silder-pointer4"
                    @click="scrollingDisplayAreaValue = '75'"
                  ></span><span
                    class="silder-pointer5"
                    @click="scrollingDisplayAreaValue = '100'"
                  ></span>
                  <span
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      word-break: normal !important;
                    "
                    >{{ scrollingDisplayAreaValue }}%</span>
                </div>
                <div>
                  <span>不透明度</span>
                  <input
                    class="scrolling-display-slider"
                    :style="{
                      background: `linear-gradient(to right, var(--brand) ${scrollingDisplayOpacityValue}%, #424242 ${scrollingDisplayOpacityValue}%, #424242 100%)`,
                    }"
                    type="range"
                    min="0"
                    max="100"
                    step="1"
                    v-model="scrollingDisplayOpacityValue"
                    aria-label="弹幕不透明度"
                  />
                  <span
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      word-break: normal !important;
                    "
                    >{{ scrollingDisplayOpacityValue }}%</span>
                </div>
                <div>
                  <span>弹幕字号</span>
                  <input
                    class="scrolling-display-slider"
                    :style="{
                      background: `linear-gradient(to right, var(--brand) ${scrollingDisplayFontSizeValue}%, #424242 ${scrollingDisplayFontSizeValue}%, #424242 100%)`,
                    }"
                    type="range"
                    min="0"
                    max="100"
                    step="1"
                    v-model="scrollingDisplayFontSizeValue"
                    aria-label="弹幕字号"
                  />
                  <span
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      word-break: normal !important;
                    "
                    >{{ scrollingDisplayFontSizeValue }}%</span>
                </div>
                <div v-show="!checkBoxOpenFlag">
                  <span>弹幕速度</span>
                  <input
                    class="scrolling-display-slider"
                    :class="{
                      scrollingDisplayAreaValue:
                        scrollingDisplaySpeedValue === '0',
                      scrollingDisplayAreaValue1:
                        scrollingDisplaySpeedValue === '25',
                      scrollingDisplayAreaValue2:
                        scrollingDisplaySpeedValue === '50' ||
                        scrollingDisplaySpeedValue === 50,
                      scrollingDisplayAreaValue3:
                        scrollingDisplaySpeedValue === '75',
                      scrollingDisplayAreaValue4:
                        scrollingDisplaySpeedValue === '100',
                    }"
                    type="range"
                    min="0"
                    max="100"
                    step="25"
                    v-model="scrollingDisplaySpeedValue"
                    aria-label="弹幕速度"
                    :style="{ background: `linear-gradient(to right, var(--brand) ${scrollingDisplaySpeedValue}%, #424242 ${scrollingDisplaySpeedValue}%, #424242 100%)` }"
                  />
                  <span
                    class="silder-pointer1"
                    @click="scrollingDisplaySpeedValue = '0'"
                  ></span><span
                    class="silder-pointer2"
                    @click="scrollingDisplaySpeedValue = '25'"
                  ></span><span
                    class="silder-pointer3"
                    @click="scrollingDisplaySpeedValue = '50'"
                  ></span><span
                    class="silder-pointer4"
                    @click="scrollingDisplaySpeedValue = '75'"
                  ></span><span
                    class="silder-pointer5"
                    @click="scrollingDisplaySpeedValue = '100'"
                  ></span>
                  <span
                    v-show="scrollingDisplaySpeedValue === '0'"
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      width: 24px;
                    "
                    >极慢</span>
                  <span
                    v-show="scrollingDisplaySpeedValue === '25'"
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      width: 24px;
                    "
                    >较慢</span>
                  <span
                    v-show="
                      scrollingDisplaySpeedValue === '50' ||
                      scrollingDisplaySpeedValue === 50
                    "
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      width: 24px;
                    "
                    >正常</span>
                  <span
                    v-show="scrollingDisplaySpeedValue === '75'"
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      width: 24px;
                    "
                    >较快</span>
                  <span
                    v-show="scrollingDisplaySpeedValue === '100'"
                    style="
                      position: absolute;
                      transform: translate(200px, 1px);
                      color: #d2d3d0;
                      width: 24px;
                    "
                    >极快</span>
                </div>
              </div>
            </div>
          </div>
          <!-- 关闭 发送弹幕区域 -->
          <div
            v-show="!openOrCloseScrollingFlag"
            class="up-video-play-bottom-video-close-scrolling-container"
          >
            <span
              :style="{ display: store.userId ? 'initial' : 'none' }"
              style="color: #999999"
              >&nbsp;&nbsp;已关闭弹幕</span>
            <span
              v-show="store.userId === null"
              style="color: #999999; position: absolute"
              >请先
              <span
                style="color: #0FA68E; cursor: pointer"
                @click="
                  loginDialogVisibleFlag === 0
                    ? (loginDialogVisibleFlag = 1)
                    : (loginDialogVisibleFlag = 0)
                "
                >登录</span>
              或
              <span
                style="color: #0FA68E; cursor: pointer"
                @click="
                  loginDialogVisibleFlag === 2
                    ? (loginDialogVisibleFlag = 3)
                    : (loginDialogVisibleFlag = 2)
                "
                >注册</span></span>
            <span style="transform: translate(187px, -1px)"
              ><a
                class="scrolling-regulation"
                target="_blank"
                href="https://www.qingmang.com/blackboard/help.html#/?qid=f80ff5461cc94a53a24fd1a42ce90fe0"
                >互动规范 ></a
              ></span>
            <span class="send-scrolling-btn-close">发送</span>
          </div>
          <!-- 打开 发送弹幕区域 -->
          <div
            v-show="openOrCloseScrollingFlag"
            class="up-video-play-bottom-video-open-scrolling-container"
          >
            <div
              class="up-video-play-bottom-video-open-scrolling-color-container player-popover"
              :class="{ 'is-panel-open': openPlayerPanel === 'text' }"
              @pointerenter="openPlayerPopover($event, 'text')"
              @pointerleave="leavePlayerPopover"
              :style="{ display: store.userId ? 'initial' : 'none' }"
            >
              <button type="button" class="player-tool-button" aria-label="弹幕样式" :aria-expanded="openPlayerPanel === 'text'" @click="togglePlayerPanel('text')" @mouseover="showScrollingColorFlag = true" @mouseleave="showScrollingColorFlag = false">
              <img
                class="up-video-play-bottom-video-close-scrolling-color"
                :src="
                  showScrollingColorFlag ? scrollingColorBlue : scrollingColorGray
                "
              />
              </button>
              <div
                :class="{ predefineColorsHoverFlag: predefineColorsHoverFlag }"
                class="up-video-play-bottom-video-open-scrolling-color-info-container"
              >
                <span>字号</span>
                <div
                  class="up-video-play-bottom-video-open-scrolling-color-info-container-font"
                >
                  <span
                    class="ss"
                    v-show="sendScrollingFontSize !== 16"
                    style="margin-right: 5px"
                    @click="sendScrollingFontSize = 16"
                    >小</span>
                  <span
                    v-show="sendScrollingFontSize === 16"
                    style="margin-right: 5px; background-color: #0FA68E"
                    @click="sendScrollingFontSize = 16"
                    >小</span>
                  <span
                    class="ss"
                    v-show="sendScrollingFontSize !== 20"
                    style="margin-left: 5px"
                    @click="sendScrollingFontSize = 20"
                    >标准</span>
                  <span
                    v-show="sendScrollingFontSize === 20"
                    style="margin-left: 5px; background-color: #0FA68E"
                    @click="sendScrollingFontSize = 20"
                    >标准</span>
                </div>
                <div style="margin-top: 15px">模式</div>
                <div
                  class="up-video-play-bottom-video-open-scrolling-color-info-container-pattern"
                >
                  <div
                    class="scrolling-pattern-roll-container"
                    @mouseover="scrollingRollHoverFlag = true"
                    @mouseleave="scrollingRollHoverFlag = false"
                  >
                    <img
                      class="aa"
                      v-show="scrollingPattern !== 1"
                      :src="
                        scrollingRollHoverFlag
                          ? scrollingRollWhite
                          : scrollingRollGray
                      "
                      @click="scrollingPattern = 1"
                    />
                    <img
                      style="width: 24.5px; height: 22px"
                      v-show="scrollingPattern === 1"
                      :src="scrollingRollBlue"
                    />
                    <div
                      v-show="scrollingPattern !== 1"
                      class="cc"
                      @click="scrollingPattern = 1"
                    >
                      滚动
                    </div>
                    <div class="cc2" v-show="scrollingPattern === 1">滚动</div>
                  </div>
                  <div
                    class="scrolling-pattern-top-container"
                    @mouseover="scrollingTopHoverFlag = true"
                    @mouseleave="scrollingTopHoverFlag = false"
                  >
                    <img
                      class="aa"
                      v-show="scrollingPattern !== 2"
                      :src="
                        scrollingTopHoverFlag
                          ? topScrollingWhite
                          : topScrollingGray
                      "
                      @click="scrollingPattern = 2"
                    />
                    <img
                      style="width: 25px; height: 22px"
                      v-show="scrollingPattern === 2"
                      :src="topScrollingBlue"
                    />
                    <div
                      v-show="scrollingPattern !== 2"
                      class="cc"
                      @click="scrollingPattern = 2"
                    >
                      顶部
                    </div>
                    <div class="cc2" v-show="scrollingPattern === 2">顶部</div>
                  </div>
                  <div
                    class="scrolling-pattern-bottom-container"
                    @mouseover="scrollingBottomHoverFlag = true"
                    @mouseleave="scrollingBottomHoverFlag = false"
                  >
                    <img
                      class="aa"
                      v-show="scrollingPattern !== 3"
                      :src="
                        scrollingBottomHoverFlag
                          ? bottomScrollingWhite
                          : bottomScrollingGray
                      "
                      @click="scrollingPattern = 3"
                    />
                    <img
                      style="width: 24.5px; height: 22px"
                      v-show="scrollingPattern === 3"
                      :src="bottomScrollingBlue"
                    />
                    <div
                      class="cc"
                      v-show="scrollingPattern !== 3"
                      @click="scrollingPattern = 3"
                    >
                      底部
                    </div>
                    <div class="cc2" v-show="scrollingPattern === 3">底部</div>
                  </div>
                </div>
                <div class="up-video-play-bottom-video-open-scrolling-color-info-container-color">
                  <span>颜色</span>
                  <el-color-picker
class="scrolling-color-picker"
                     popper-class="video-danmaku-color-palette"
                     :teleported="false"
                     v-model="sendScrollingColor"
                    :sizeshow-alpha="false"
                    :predefine="predefineColors"
                    @change="sendScrollingColorful = 0"
                  />
                   <div
                     v-if="store.colorfulVisible"
                     class="scrolling-colorful-picker"
                     :class="{ 'scrolling-colorful-picker-active': sendScrollingColorful === 1 }"
                     @click="store.colorfulSendable ? (sendScrollingColorful = 1) : ElMessage.warning({ message: '需要达到 Lv.' + store.colorfulSendableLevel + ' 才能发送彩色弹幕', appendTo: intoVideoAllDisplayIngFlag ? upVideoContainer : document.body })"
                   >
                     <span class="scrolling-colorful-picker-text"></span>
                   </div>
                </div>
              </div>
            </div>
             <div
               ref="danmakuInputEl2"
               class="up-video-play-bottom-video-close-scrolling-input"
               :style="{ display: store.userId ? 'initial' : 'none' }"
               contenteditable="true"
               role="textbox"
               data-placeholder="输入弹幕"
               @focus="sendScrollingInputStatus = true"
               @blur="sendScrollingInputStatus = false; syncDanmakuInput(2)"
               @input="syncDanmakuInput(2)"
               @keydown.enter.prevent="sendScrollingAxios"
             ></div>
            <span
              v-show="store.userId === null"
              style="color: #999999; position: absolute"
              >请先
              <span
                style="color: #0FA68E; cursor: pointer"
                @click="
                  loginDialogVisibleFlag === 0
                    ? (loginDialogVisibleFlag = 1)
                    : (loginDialogVisibleFlag = 0)
                "
                >登录</span>
              或
              <span
                style="color: #0FA68E; cursor: pointer"
                @click="
                  loginDialogVisibleFlag === 2
                    ? (loginDialogVisibleFlag = 3)
                    : (loginDialogVisibleFlag = 2)
                "
                >注册</span></span>
            <span style="transform: translate(234px, -1px)"
              ><a
                class="scrolling-regulation"
                target="_blank"
                href="https://www.qingmang.com/blackboard/help.html#/?qid=f80ff5461cc94a53a24fd1a42ce90fe0"
                >互动规范 ></a
              ></span>
<span v-if="store.danmakuEmojiSendable" style="position:relative;display:inline-block;margin-right:6px;">
                   <button type="button" class="player-tool-button danmaku-emoji-trigger" @click.stop="danmakuEmojiOpen2 = !danmakuEmojiOpen2; videoFeatureShowFlag = true; handlerCleanTime()">
                    <svg viewBox="0 0 24 24" aria-hidden="true" style="width:18px;height:18px;fill:none;stroke:currentColor;stroke-width:1.6;stroke-linecap:round;stroke-linejoin:round;"><circle cx="12" cy="12" r="9"/><path d="M8 14a4 4 0 0 0 8 0M8 9h.01M16 9h.01"/></svg>
                  </button>
                  <div v-show="danmakuEmojiOpen2" class="message-emoji-list" style="position:absolute;bottom:42px;right:0;z-index:2000;">
                    <div class="emoji-title">表情</div>
                    <div class="emoji-grid">
                      <button v-for="number in (store.danmakuEmojiSendableLevel8 ? 107 : (store.danmakuEmojiSendableLevel7 ? 82 : 52))" :key="number" type="button" class="comment-emoji-content" @mousedown.prevent @click="insertDanmakuEmoji(number + 69)">
                        <img class="comment-emoji-img" :src="`/img/emoji/${number + 69}.png`" alt="" loading="lazy" />
                      </button>
                    </div>
                  </div>
                </span>
             <span class="send-scrolling-btn-open" @click="sendScrollingAxios"
              >发送</span>
          </div>
        </div>
        <div
          style="
            width: 700px;
            height: 5px;
            background-color: white;
            position: absolute;
            transform: translate(10px, 77px);
          "
        ></div>
        <!-- 连击 -->
        <div class="up-video-controls-container">
          <!-- 点赞 -->
          <el-tooltip
            popper-class="custom-tooltip"
            class="dynamicContent-item-tooltip"
            effect="light"
            :show-after="300"
            content="点赞（Q）"
            placement="bottom"
            :offset="14"
            :show-arrow="false"
            :hide-after="0"
          >
            <span
              class="up-video-controls-span"
              v-debounce="300"
              @mousedown="startThree"
              @mouseup="endThree(2)"
              @mouseover="videoLikeHoverFlag = true"
              @mouseleave="startThree(1), (videoLikeHoverFlag = false)"
            >
              <span class="up-video-controls-icon-slot">
                <div
                  class="up-video-controls-div1"
                  :class="{
                    dotDisplay: threeAnmationAfterFlag,
                    dotDisplay2: threeAnmationBeforeFlag,
                  }"
                >
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                </div>
                <img
                  v-show="likeVideoImgFlag"
                  src="/img/视频点赞.gif"
                  class="up-video-controls-img0"
                />
                <img
                  v-show="!likeVideoClickFlag"
                  class="up-video-controls-img1"
                  :class="{
                    threeAnmationBefore: threeAnmationBeforeFlag,
                    threeAnmationAfter: threeAnmationAfterFlag,
                  }"
                  :src="videoLikeHoverFlag ? likeVideoBlue : likeVideo"
                />
                <img
                  v-show="likeVideoClickFlag"
                  class="up-video-controls-img1"
                  :class="{
                    threeAnmationBefore: threeAnmationBeforeFlag,
                    threeAnmationAfter: threeAnmationAfterFlag,
                  }"
                  :src="likeVideoBlue"
                />
              </span>
              <span
                :class="{ likeVideoClickFlag: likeVideoClickFlag }"
                class="up-video-controls-span1"
                ><transition name="count-pop" mode="out-in"><span :key="SelectVideoByIdVo.upVideo.likeNumber" class="count-value">{{ SelectVideoByIdVo.upVideo.likeNumber }}</span></transition></span>
            </span>
          </el-tooltip>
          <!-- 收藏 -->
          <el-tooltip
            popper-class="custom-tooltip"
            class="dynamicContent-item-tooltip"
            effect="light"
            :show-after="300"
            content="收藏 （E）"
            placement="bottom"
            :offset="14"
            :show-arrow="false"
            :hide-after="0"
          >
            <span
              class="up-video-controls-span"
              @mouseover="videoCollectHoverFlag = true"
              @mouseleave="videoCollectHoverFlag = false"
              @click="collectDialogVisible = true"
            >
              <span class="up-video-controls-icon-slot">
                <div
                  class="up-video-controls-div3"
                  :class="{
                    dotDisplay: threeAnmationAfterFlag,
                    dotDisplay2: threeAnmationBeforeFlag,
                  }"
                >
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                  <div class="dot"></div>
                </div>
                <img
                  v-show="!videoCollectClickFlag"
                  class="up-video-controls-img3"
                  :class="{
                    threeAnmationAfter: threeAnmationAfterFlag,
                  }"
                  :src="videoCollectHoverFlag ? videoCollectBlue : videoCollect"
                />
                <img
                  v-show="videoCollectClickFlag"
                  class="up-video-controls-img3"
                  :class="{
                    threeAnmationAfter: threeAnmationAfterFlag,
                  }"
                  :src="videoCollectBlue"
                />
              </span>
              <span
                :class="{ videoCollectClickFlag: videoCollectClickFlag }"
                class="up-video-controls-span3"
                >{{ SelectVideoByIdVo.upVideo.collectNumber }}</span>
              <!-- 收藏对话框 -->
              <el-dialog
                v-model="collectDialogVisible"
                width="min(420px, calc(100vw - 32px))"
                top="50vh"
                center
                :append-to-body="!intoVideoAllDisplayIngFlag"
                :append-to="intoVideoAllDisplayIngFlag ? upVideoContainer : undefined"
                class="collect-dialog video-collect-dialog"
              >
                <div class="collect-dialog-title">添加到收藏夹</div>
                <template #footer>
                  <div
                    class="collect-list-container"
                    @click="collectInputButtonFlag = false"
                  >
                    <div
                      class="collect-list-item"
                      v-for="collectInfo in collectInfoList"
                      :key="collectInfo.id"
                      @mouseover="collectCheckBoxHoverFlag = collectInfo.id"
                      @mouseleave="collectCheckBoxHoverFlag = null"
                      @click="addCollectVideo(collectInfo)"
                    >
                      <div>
                        <img
                          v-show="!collectInfo.flag"
                          class="collect-list-item-img"
                          :src="
                            collectCheckBoxHoverFlag === collectInfo.id
                              ? collectCheckBoxBlue
                              : collectCheckBox
                          "
                        />
                        <img
                          v-show="collectInfo.flag"
                          class="collect-list-item-img"
                          src="/img/收藏复选框勾选.png"
                        />
                        <span class="collect-list-item-name">{{
                          collectInfo.collectName
                        }}<span v-if="!collectInfo.status" class="collect-unPublic">[私密]</span></span>
                        <span class="collect-list-item-num"
                          >{{ collectInfo.videoNumber }}
                          <span v-show="collectInfo.collectName !== `默认收藏夹`"
                            >/1000</span>
                        </span>
                      </div>
                    </div>
                  </div>
                  <div
                    v-show="!collectInputButtonFlag"
                    @click="collectInputButtonFlag = true"
                    class="dialog-footer-input-container"
                  >
                    <img src="/img/新建收藏.png" />
                    <span>新建收藏夹</span>
                  </div>
                  <div
                    v-show="collectInputButtonFlag"
                    class="dialog-footer-input-container1"
                  >
                    <input
                      ref="collectInputRef"
                      class="dialog-footer-input"
                      maxlength="20"
                      v-model="collectName"
                      placeholder="最多可输入20个字"
                      @keydown.enter="addCollect"
                      type="text"
                    />
                    <span class="dialog-footer-input-btn" @click="addCollect"
                      >新建
                      <div
                        v-show="newCreateCollectInfoFlag"
                        class="new-create-collect-info"
                      >
                        {{ newCreateCollectInfoContent }}
                      </div>
                    </span>
                  </div>
                  <button type="button" disabled v-show="!collectSubimtFlag" class="dialog-footer-item">
                    确定
                  </button>
                  <button type="button"
                    v-show="collectSubimtFlag"
                    class="dialog-footer-item1"
                    @click="addCollectVideoAxios"
                  >
                    确定
                  </button>
                </template>

              </el-dialog>
            </span>
          </el-tooltip>
          <!-- 分享 -->
          <span
              class="up-video-controls-span"
              @click="shareHoverF2"
              @mouseover="videoShareHoverFlag = true"
              @mouseleave="videoShareHoverFlag = false,shareHoverF(false)"
            >
              <img
                v-show="!videoShareClickFlag"
                class="up-video-controls-img4"
                :src="videoShareHoverFlag ? videoShareBlue : videoShare"
              />
              <img
                v-show="videoShareClickFlag"
                class="up-video-controls-img4"
                :src="videoShareBlue"
              />
              <span
                class="up-video-controls-span4"
                :class="{ videoShareClickFlag: videoShareClickFlag }"
                >{{ SelectVideoByIdVo.upVideo.shareNumber }}</span>
          </span>
          <div
            class="addWaitWatch"
            @mouseover="addWaitWatchHoverFlag = true"
            @mouseleave="addWaitWatchHoverFlag = false"
          >
            <img
              class="wait-img"
              :src="addWaitWatchHoverFlag ? addWaitWatchBlue : addWaitWatch"
            />
            <button type="button" class="wait-watch-info" @click="waitWatchAxios">
              <svg viewBox="0 0 24 24" aria-hidden="true">
                <circle cx="12" cy="12" r="8"></circle>
                <path d="M12 7v5l3 2"></path>
              </svg>
              <span>稍后观看</span>
            </button>
            <div v-show="waitWatchMsg.length > 0" class="waitWatchMsg">
              {{ waitWatchMsg }}
            </div>
          </div>
        </div>
        </div>
        <!-- 视频介绍 -->
        <div
          class="video-content-container"
          :class="{ videoContentFlag: videoContentFlag1 && !videoContentFlag }"
        >
          <span v-if="SelectVideoByIdVo.upVideo.contentHtml" v-html="SelectVideoByIdVo.upVideo.contentHtml"></span>
          <span v-else class="video-description-empty">作者暂未添加视频简介</span>
        </div>
        <div
          v-show="videoContentFlag1"
          @click="videoContentFlag = !videoContentFlag"
          class="video-content-container-switch"
        >
          <span v-show="!videoContentFlag">展开更多</span>
          <span v-show="videoContentFlag">收起</span>
        </div>
        <!-- 视频标签 -->
        <div class="video-tage-container">
          <span
            class="video-tage-item"
            @click="tagClick(index)"
            v-for="index in SelectVideoByIdVo.upVideo.tag?.split(',').filter(Boolean)"
            :key="index"
            >{{ index }}</span>
        </div>
        <div class="video-detail-sidebar">
          <!-- 弹幕列表 -->
          <div class="scrolling-list-container">
            <span class="scrolling-list-title">弹幕列表</span>
            <img src="/img/弹幕列表.png" class="scrolling-list-img" />
            <el-collapse class="scrolling-list">
              <el-collapse-item name="1" title="弹幕列表">
                <div class="scrolling-list-item">
                  <div class="scrolling-list-item-top">
                    <span class="scrolling-list-head scrolling-list-head-time">时间</span>
                    <span class="scrolling-list-head scrolling-list-head-content">弹幕内容</span>
                    <span class="scrolling-list-head scrolling-list-head-send">发送时间</span>
                  </div>
                  <div class="scrolling-list-item-bottom-container">
                    <div
                      class="scrolling-list-item-bottom"
                      v-for="(scrollingData, index) in ScrollingDataList"
                      :key="index"
                      @mouseover="ScrollingReocationHoverFlag = scrollingData.id"
                      @mouseleave="
                        ScrollingReocationHoverFlag = -scrollingData.id
                      "
                    >
                      <span
                        class="scrolling-list-item-time"
                        @click="
                          upVideoPlayer.currentTime =
                            scrollingData.videoTime - 0.1
                        "
                        >{{ videoTimeFormat(scrollingData.videoTime) }}</span
                      >
                        <el-tooltip
                          popper-class="custom-tooltip"
                          class="dynamicContent-item-tooltip"
                          effect="light"
                          :content="sanitizeRichText(scrollingData.content)"
                          raw-content
                          placement="bottom"
                          :show-after="300"
                          :offset="12"
                          :show-arrow="false"
                          :hide-after="0"
                        >
                          <span
                            class="scrolling-list-item-content"
                            @click="
                              upVideoPlayer.currentTime =
                                scrollingData.videoTime - 0.1
                            "
                            v-html="sanitizeRichText(scrollingData.content)"
                          >
                          </span>
                        </el-tooltip>
                      <div class="scrolling-list-item-opcell">
                        <button
                          type="button"
                          v-show="store.userId === scrollingData.userId"
                          class="scrolling-reocation"
                          @click="revocationScrollingAxios(scrollingData.id)"
                          >撤回</button
                        >
                        <span class="scrolling-list-item-sendTime">{{
                          scrollingData.sendTime.slice(0, 16)
                        }}</span>
                      </div>
                    </div>
                  </div>
                </div>
              </el-collapse-item>
            </el-collapse>
          </div>
          <!-- 自动播放视频第二部分 -->
          <auto-play-video-2 />
        </div>
        <videoComments :video-id="SelectVideoByIdVo.upVideo.id" />
        <Teleport
          :to="watchTogetherHost"
          :disabled="intoVideoAllDisplayIngFlag && !upVideoContainer"
        >
          <WatchTogetherPanel
            v-if="store.userInformation.id"
            v-show="watchTogetherVisible"
            :video-element="upVideoPlayer"
            :video-id="SelectVideoByIdVo.upVideo.id"
            :fullscreen="intoVideoAllDisplayIngFlag"
          />
        </Teleport>
      </div>
      <el-backtop class="video-page-backtop" :right="24"/>
    </div>
  </div>
</template>

<style scoped lang="scss" src="./videoDetailLayout.scss"></style>

<script>
import { connectVideoLive } from '../services/videoLive';
import { offlinePreviewEnabled } from '../preview/config';
import {
  onMounted,
  onBeforeUnmount,
  reactive,
  ref,
  watch as __vueWatch,
  watchEffect as __vueWatchEffect,
  computed,
  nextTick,
} from "vue";
const watch = (...a) => __vueWatch(...a);
const watchEffect = (...a) => __vueWatchEffect(...a);
const sendMessageGray = "/img/发消息灰.png"
const sendMessageBlue = "/img/发消息蓝.png"
import apiClient from "../api/video/detail";
import { getToken } from "../services/http";
import { mapUser } from "../api/home/user";
import { sanitizeRichText } from "../utils/richText";
import Hls from "hls.js";
import {
  authApi,
  fetchMentionUsers,
  danmakuApi,
  socialApi,
  videoApi,
} from "../api/product";
import { videoMessage as ElMessage } from "../utils/videoMessage";
const upVideoPlayGray = "/img/播放灰.png"
const upVideoPlayWhite = "/img/播放白.png"
const intoAllDisplayGray = "/img/进入全屏灰.png"
const intoAllDisplayWhite = "/img/进入全屏白.png"
const audioGray = "/img/音量灰.png"
const audioWhite = "/img/音量白.png"
const videoSettingGray = "/img/视频设置灰.png"
const videoSettingWhite = "/img/视频设置白.png"
const fullScreenGray = "/img/宽屏模式灰.png"
const fullScreenWhite = "/img/宽屏模式白.png"
const fullScreenExitGray = "/img/画中画灰.png"
const fullScreenExitWhite = "/img/画中画白.png"
const webFullScreenGray = "/img/网页全屏灰.png"
const webFullScreenWhite = "/img/网页全屏白.png"
const closeAudioGray = "/img/关闭音量灰.png"
const closeAudioWhite = "/img/关闭音量白.png"
const pausedVideoGray = "/img/暂停灰.png"
const pausedVideoWhite = "/img/暂停白.png"
const closeScrollingGray = "/img/关闭弹幕灰.png"
const closeScrollingWhite = "/img/关闭弹幕白.png"
const closeScrollingBlue = "/img/关闭弹幕蓝.png"
const openScrollingGray = "/img/打开弹幕灰.png"
const openScrollingWhite = "/img/打开弹幕白.png"
const openScrollingBlue = "/img/打开弹幕蓝.png"
const scrollingSettingGray = "/img/弹幕设置灰.png"
const scrollingSettingWhite = "/img/弹幕设置白.png"
const scrollingSettingBlue = "/img/弹幕设置蓝.png"
const scrollingColorGray = "/img/弹幕颜色灰.png"
const scrollingColorWhite = "/img/弹幕颜色白.png"
const scrollingColorBlue = "/img/弹幕颜色蓝.png"
const scrollingRollGray = "/img/滚动模式灰.png"
const scrollingRollWhite = "/img/滚动模式白.png"
const scrollingRollBlue = "/img/滚动模式蓝.png"
const hiddenRollScrollingGray = "/img/屏蔽滚动灰.png"
const hiddenRollScrollingWhite = "/img/屏蔽滚动白.png"
const hiddenRollScrollingBlue = "/img/屏蔽滚动蓝.png"
const hiddenScrollingFiexdGray = "/img/屏蔽固定灰.png"
const hiddenScrollingFiexdWhite = "/img/屏蔽固定白.png"
const hiddenScrollingFiexdBlue = "/img/屏蔽固定蓝.png"
const topScrollingGray = "/img/顶部灰.png"
const topScrollingWhite = "/img/顶部白.png"
const topScrollingBlue = "/img/顶部蓝.png"
const bottomScrollingBlue = "/img/底部蓝.png"
const bottomScrollingWhite = "/img/底部白.png"
const bottomScrollingGray = "/img/底部灰.png"
const checkBoxWhite = "/img/勾选框白.png"
const checkBoxs = "/img/勾选框.png"
const checkBoxBlue = "/img/勾选框蓝.png"
const likeVideo = "/img/点赞灰.png"
const likeVideoBlue = "/img/点赞青.png"
const videoShare = "/img/分享灰.png"
const videoShareBlue = "/img/分享青.png"
const videoCollect = "/img/收藏灰.png"
const videoCollectBlue = "/img/收藏青.png"
const collectCheckBox = "/img/收藏复选框.png"
const collectCheckBoxBlue = "/img/收藏复选框蓝.png"
const addWaitWatch = "/img/弹幕列表.png"
const addWaitWatchBlue = "/img/弹幕列表蓝.png"
const audioBlack = "/img/音量黑.png"
const closeAudioBlack = "/img/静音黑.png"
import head1 from "../components/mainHead.vue";
import { useGlobalStore } from "../store/store";
import { useRoute, useRouter } from "vue-router";
import autoPlayVideo from "./autoPlayVideo.vue";
import autoPlayVideo2 from "./autoPlayVideo2.vue";
import videoComments from "./videoComments.vue";
import UserHoverCard from "../components/UserHoverCard.vue";
import videoShareC from '../utils/videoShare.vue';
import scrollingList from '../utils/scrollingList.vue';
import WatchTogetherPanel from './WatchTogetherPanel.vue';
export default {
  name: "videoPage",
  components: {
    head1,
    UserHoverCard,
    autoPlayVideo,
    autoPlayVideo2,
    videoComments,
    videoShareC,
    scrollingList,
    WatchTogetherPanel,
  },
  setup() {
    const store = useGlobalStore();
    const route = useRoute();
    const router = useRouter();
    const userId = ref(0);
    const onloadPage = ref(false);
    const titleShowFlag = ref(false);
    const showSendMessageFlag = ref(false);
    const upVideoPlayer = ref(null);
    const upVideoPlayerss = ref(null);
    const upVideoProgress = ref(0);
    const SelectVideoByIdVo = reactive({
      upVideo: {},
      upUser: {},
      isFansFlag: "",
      userId: 0,
      likeVideoClickFlag: false,
      videoShareClickFlag: false,
      videoCollectClickFlag: false,
      collectName: [],
    });
    watch(
      () => store.selectUpVideo?.isFansFlag,
      (value) => {
        if (value !== undefined && value !== null) {
          SelectVideoByIdVo.isFansFlag = Number(value);
        }
      },
    );
    const isDeleteFollowFlag = ref(0);
    const videoFeatureShowFlag = ref(true);
    const upVideoProgressImg = ref(false);
    const upVideoProgressRight = ref(1);
    const upVideoProgressImgPosition = ref(0);
    const upVideoPlayFlag = ref(false);
    const intoAllDisplayFlag = ref(false);
    const fontFlag = ref(false);
    const audioFlag = ref(false);
    const videoSettingFlag = ref(false);
    const fullScreenFlag = ref(false);
    const fullScreenExitFlag = ref(false);
    const webFullScreenFlag = ref(false);
    const coleseFontFlag = ref(false);
    const closeAudioFlag = ref(false);
    const pausedOrPlayVideoFlag = ref(false);
    const videoPausedFlag = ref(false);
    const upVideoStartPlayFlag = ref(false);
    const upVideoTimeDuration = ref("00:00");
    const upVideoInputTimeFlag = ref(false);
    const upVideoPointerMoveTime = ref(null);
    const inputUpVideoTimeValue = ref(null);
    const selectVideoSpped = ref(4);
    const videoCloseAudioOrOpenAudioFlag = ref(true);
    const videoAudio = ref(100);
    const setVideoMirrorFlag = ref(false);
    const setVideoAutoRePlayFlag = ref(false);
    const setVideoOpenAutoPlayFlag = ref(false);
    const showFullScreenExitFlag = ref(false);
    const openOrCloseFullScreenExitFlag = ref(false);
    const intoVideoAllDisplayFlag = ref(false);
    const nativeFullscreen = ref(false);
    const isWebFullscreen = ref(false);
    const isTheaterMode = ref(false);
    const intoVideoAllDisplayIngFlag = computed(() => nativeFullscreen.value || isWebFullscreen.value);
    const upVideoContainer = ref(null);
    const progressTrack = ref(null);
    const playerChrome = ref(null);
    const playerMetrics = reactive({ height: 0, chromeHeight: 0 });
    let playerResizeObserver = null;
    function measurePlayer() {
      playerMetrics.height = upVideoContainer.value?.clientHeight || 0;
      playerMetrics.chromeHeight = playerChrome.value?.offsetHeight || 0;
    }
    const openPlayerPanel = ref(null);
    let playerPopoverCloseTimer = null;
    let previousHtmlOverflow = "";
    watch(isWebFullscreen, (expanded) => {
      if (expanded) {
        previousHtmlOverflow = document.documentElement.style.overflow;
        document.documentElement.style.overflow = "hidden";
        document.documentElement.classList.add("video-web-fullscreen");
      } else {
        document.documentElement.style.overflow = previousHtmlOverflow;
        document.documentElement.classList.remove("video-web-fullscreen");
      }
      openPlayerPanel.value = null;
      videoFeatureShowFlag.value = true;
    });

    function togglePlayerPanel(panel) {
      openPlayerPanel.value = openPlayerPanel.value === panel ? null : panel;
      videoFeatureShowFlag.value = true;
      handlerCleanTime();
    }

    function openPlayerPopover(event, panel) {
      if (playerPopoverCloseTimer !== null) {
        clearTimeout(playerPopoverCloseTimer);
        playerPopoverCloseTimer = null;
      }
      if (event.pointerType === "mouse") openPlayerPanel.value = panel;
    }

    function schedulePlayerPopoverClose() {
      if (playerPopoverCloseTimer !== null) clearTimeout(playerPopoverCloseTimer);
      playerPopoverCloseTimer = setTimeout(() => {
        playerPopoverCloseTimer = null;
        if (
          document.querySelector(".video-danmaku-color-palette:hover") ||
          document.querySelector(".player-popover:hover") ||
          (document.activeElement instanceof Element &&
            document.activeElement.closest(".player-popover"))
        ) return;
        openPlayerPanel.value = null;
      }, 300);
    }

    function leavePlayerPopover(event) {
      if (event.pointerType === "mouse" && !event.currentTarget.contains(document.activeElement)) {
        schedulePlayerPopoverClose();
      }
    }

    function closePlayerPanelsOutside(event) {
      if (
        event.target.closest(".player-popover") ||
        event.target.closest(".video-danmaku-color-palette")
      ) return;
      openPlayerPanel.value = null;
    }
    //远程视频：只存一条视频直链，用同一个video元素播放，流量走源站CDN
    const isRemoteVideo = computed(
      () =>
        SelectVideoByIdVo.upVideo &&
        SelectVideoByIdVo.upVideo.videoSource === 1 &&
        !!SelectVideoByIdVo.upVideo.remoteUrl
    );
    const remoteVideoSrc = computed(() =>
      isRemoteVideo.value ? SelectVideoByIdVo.upVideo.remoteUrl : ""
    );
     const playVideoSrc = computed(() =>
       isRemoteVideo.value
         ? remoteVideoSrc.value
         : SelectVideoByIdVo.upVideo.videoAddress
     );
     const remoteVideoUnavailable = ref(false);
     const detailHls = ref(null);
     watch(
       [playVideoSrc, upVideoPlayer],
       ([url, videoEl]) => {
         remoteVideoUnavailable.value = false;
         if (detailHls.value) {
           detailHls.value.destroy();
           detailHls.value = null;
         }
         if (!videoEl || !url) {
           if (videoEl) {
             videoEl.removeAttribute("src");
             videoEl.load();
           }
           return;
         }
         if (String(url).toLowerCase().includes(".m3u8") && Hls.isSupported()) {
           const hls = new Hls();
           detailHls.value = hls;
           hls.on(Hls.Events.ERROR, (_event, data) => {
             if (data.fatal) {
               hls.stopLoad();
               onRemoteVideoError();
             }
           });
           hls.loadSource(url);
           hls.attachMedia(videoEl);
         } else {
           videoEl.src = url;
           videoEl.load();
         }
       },
       { immediate: true }
     );
    const watchTogetherHost = computed(
      () => (intoVideoAllDisplayIngFlag.value ? upVideoContainer.value : null) || 'body'
    );
    //普通模式常驻显示；大屏模式下播放时隐藏、暂停后延迟淡入，避免点击进度条时闪现
    const watchTogetherVisible = ref(true);
    let watchTogetherVisibleTimer = null;
    const WATCH_TOGGLE_DELAY = 280;
    watch(
      () => [intoVideoAllDisplayIngFlag.value, pausedOrPlayVideoFlag.value],
      ([fullscreen, playing]) => {
        window.clearTimeout(watchTogetherVisibleTimer);
        if (!fullscreen) {
          watchTogetherVisible.value = true;
          return;
        }
        if (playing) {
          watchTogetherVisible.value = false;
          return;
        }
        watchTogetherVisibleTimer = window.setTimeout(() => {
          watchTogetherVisible.value = true;
        }, WATCH_TOGGLE_DELAY);
      },
      { immediate: true }
    );
    const showScrollingSettingFlag = ref(false);
    const showScrollingColorFlag = ref(false);
    const showOpenScrollingFlag = ref(false);
    const showCloseScrollingFlag = ref(false);
    const openOrCloseScrollingFlag = ref(getLocalOpenOrCloseScrollingFlag());
    //记录弹幕开关，刷新后保持
    watch(openOrCloseScrollingFlag, (value) => {
      try {
        localStorage.setItem("videoOpenScrolling", value ? "1" : "0");
      } catch (error) {}
    });
    const openOrCloseScrollingInfoFlag = ref(false);
    const scrollingRollHoverFlag = ref(false);
    const scrollingRollOpenFlag = ref(false);
    const scrollingFilexdHoverFlag = ref(false);
    const scrollingFilexdOpenFlag = ref(false);
    const checkBoxHoverFlag = ref(false);
    const checkBoxOpenFlag = ref(false);
    const scrollingTopHoverFlag = ref(false);
    const scrollingBottomHoverFlag = ref(false);
    const scrollingPattern = ref(1);
    const scrollingDisplayAreaValue = ref(100);
    const scrollingDisplayOpacityValue = ref(100);
    const scrollingDisplayFontSizeValue = ref(50);
    const scrollingDisplaySpeedValue = ref(50);
    const sendScrollingFontSize = ref(20);
    const sendScrollingColor = ref("#ffffff");
     const sendScrollingColorful = ref(0);
     const danmakuIsEmpty = computed(() => {
       const v = (sendScrollingText.value || '').replace(/<[^>]*>/g, '').replace(/&nbsp;/gi, '').replace(/\s/g, '');
       return !v;
     });
     const danmakuInputEl = ref(null);
     const danmakuInputEl2 = ref(null);
     const danmakuEmojiOpen = ref(false);
     const danmakuEmojiOpen2 = ref(false);
    const predefineColorsHoverFlag = ref(false);
    const sendScrollingText = ref("");
    const ScrollingData = ref([]);
    const ScrollingDataList = reactive([]);
    const ScrollingReocationFlag = ref(false);
    const sendScrollingInputStatus = ref(false);
    const scrollingCurrentTime = ref(0);
    let scrollingAnimationFrameId = null;
    const ScrollingReocationHoverFlag = ref(false);
    const videoLikeHoverFlag = ref(false);
    
    const videoShareHoverFlag = ref(false);
    const videoCollectHoverFlag = ref(false);
    const sppedList = ref([2, 1.5, 1.25, 1, 0.75, 0.5]);
    const threeAnmationBeforeFlag = ref(false);
    const threeAnmationAfterFlag = ref(false);
    const likeVideoClickFlag = ref(false);

    const videoShareClickFlag = ref(false);
    const likeVideoImgFlag = ref(false);
    const videoCollectClickFlag = ref(false);
    /* 当前用户已投的青芒币数，新接口的 /video/{id}/state 直接给 */
    const myCoinCount = ref(0);
    const collectInputButtonFlag = ref(false);
    const collectDialogVisible = ref(false);
    const collectCheckBoxHoverFlag = ref(false);
    const collectInfoList = reactive([]);
    let collectInfoList2 = [];
    const collectName = ref("");
    const newCreateCollectInfoFlag = ref(false);
    const newCreateCollectInfoContent = ref(null);
    const collectSubimtFlag = ref(false);
    const addWaitWatchHoverFlag = ref(false);
    const waitWatchMsg = ref("");
    let waitWatchMsgTimer = null;
    const keyInfo = ref("");
    const audioInfoFlag = ref(false);
    const watchingNumber = ref(null);
    const liveStatus = ref('connecting');
    let stopVideoLive;
    let liveReady = false;
    let pageDisposed = false;
    
    const likeVideoFlag = ref(true);
    
    const loginDialogVisibleFlag = ref(0);
    watch(loginDialogVisibleFlag, () => {
      if (!store.userId && intoVideoAllDisplayIngFlag.value) toggleFullscreen2();
    });
    const videoContentFlag = ref(false);
    const videoContentFlag1 = ref(false);
    const autoPlayVideoFlag = ref(0);
    const closePostionHoverFlag = ref(false);
    const closePostionFlag = ref(true);
    const history = reactive({});
    const shareHover=ref(false);
    const predefineColors = ref([
      "#000000",
      "#ff002a",
      "#ff00ea",
      "#ff0090",
      "#00a8ff",
      "#00ff06",
      "#f6ff00",
      "#ff7200",
      "#0024ff",
      "#aeff00",
    ]);
    let scrollFlag=true;
    const videoWaitingFlag=ref(!offlinePreviewEnabled);
    const innerWidth = ref(window.innerWidth);
    function handleResize() {
      innerWidth.value = window.innerWidth;
      nextTick(() => {
        handleVideoContentHeight();
        measurePlayer();
      });
    }

    function handleVisibilityChange() {
      if (
        document.visibilityState === "visible" &&
        upVideoPlayer.value?.readyState >= 3
      ) {
        upVideoPlayer.value.autoplay = true;
      }
    }

    //初始化数据
    onMounted(async () => {
      measurePlayer();
      if (typeof ResizeObserver !== "undefined") {
        playerResizeObserver = new ResizeObserver(measurePlayer);
        playerResizeObserver.observe(upVideoContainer.value);
        playerResizeObserver.observe(playerChrome.value);
      }
      window.addEventListener("wheel",handleWheel);
      window.addEventListener("pointerdown", closePlayerPanelsOutside);
      window.addEventListener("resize", handleResize);
      setTimeout(() => {
        const hasCommentDeepLink = new URLSearchParams(window.location.search).get('commentId');
        if(scrollFlag && !hasCommentDeepLink)
        window.scrollTo({top: 0, behavior: "smooth"});
        window.removeEventListener("wheel",handleWheel);
      }, 1000);
      const urlParams = new URLSearchParams(window.location.search);
      autoPlayVideoFlag.value = urlParams.get("autoFlag");
      await getUserIp();
      await ChecklLogin();
      await getVideoAndUser(true);
      getEitList();
      setTimeout(() => {
        closePostionFlag.value = false;
      }, 5000);
      window.addEventListener("click", handleClickCollectInputOutside);
      window.addEventListener("mousemove", handleMouseMove);
      window.addEventListener("beforeunload", addHistoryAxios); //关闭网页发送新增历史记录请求
      window.addEventListener("click", inputUpVideoTime); //监听鼠标点击事件
      window.addEventListener("keydown", handleKeydown); //监听键盘事件
      window.addEventListener("fullscreenchange", handleFullscreenChange);
      window.addEventListener("webkitfullscreenchange", handleFullscreenChange); // Safari
      window.addEventListener("mozfullscreenchange", handleFullscreenChange); // Firefox
      window.addEventListener("MSFullscreenChange", handleFullscreenChange); // IE/Edge
      upVideoPlayer.value?.addEventListener(
        "leavepictureinpicture",
        handlePictureInPictureChange,
      );
      let volumeStr = localStorage.getItem("videoAudio");
      let volume = parseFloat(volumeStr);

      if (isNaN(volume) || volume < 0) {
        volume = 1.0; // 默认音量
        videoAudio.value = 100;
      } else if (volume > 100) {
        volume = 1.0;
        videoAudio.value = 100;
      } else {
        volume = volume / 100;
        videoAudio.value = parseInt(volume * 100);
      }
      upVideoPlayer.value.volume = volume;
      setVideoOpenAutoPlayFlag.value =
        localStorage.getItem("setVideoOpenAutoPlayFlag") === "true"
          ? true
          : false;
       upDateOpenAutoPlayVideo();
       await updateScrolling(false);
       if (pageDisposed) return;
      liveReady = true;
      startVideoLive();
      
    });

    function handleWheel(){
      scrollFlag=null;
    }

    //卸载时移除事件监听
    onBeforeUnmount(() => {
      if (playerPopoverCloseTimer !== null) clearTimeout(playerPopoverCloseTimer);
      stopScrollingClock();
      playerResizeObserver?.disconnect();
      stopMoving(null, false);
      if (isWebFullscreen.value) { document.documentElement.style.overflow = previousHtmlOverflow; document.documentElement.classList.remove("video-web-fullscreen"); }
      liveReady = false;
      pageDisposed = true;
      danmakuGeneration++;
      pendingDanmakuEvents.length = 0;
      stopVideoLive?.();
      window.removeEventListener("wheel",handleWheel);
      window.removeEventListener("pointerdown", closePlayerPanelsOutside);
      window.removeEventListener("click", handleClickCollectInputOutside);
      window.removeEventListener("mousemove", handleMouseMove);
      window.removeEventListener("click", inputUpVideoTime);
      window.removeEventListener("keydown", handleKeydown);
      window.removeEventListener("resize", handleResize);
      document.removeEventListener("visibilitychange", handleVisibilityChange);
      window.removeEventListener("fullscreenchange", handleFullscreenChange);
      window.removeEventListener(
        "webkitfullscreenchange",
        handleFullscreenChange,
      );
      window.removeEventListener("mozfullscreenchange", handleFullscreenChange);
      window.removeEventListener("MSFullscreenChange", handleFullscreenChange);
      upVideoPlayer.value?.removeEventListener(
        "leavepictureinpicture",
        handlePictureInPictureChange,
      );
      window.removeEventListener("beforeunload", addHistoryAxios);
      window.clearTimeout(watchTogetherVisibleTimer);
      //清理剩余的定时器与连击计时器
      clearTimeout(timer);
      clearTimeout(keyInfoTime);
      clearTimeout(delayShareTime);
      clearTimeout(AutoPlayVideoListTime);
      clearTimeout(waitWatchMsgTimer);
      clearInterval(intervalId);
    });

    //获取用户ip和token
    // token 由 /auth/login 返回后存在本地，这里不再向后端要 IP + token。
    async function getUserIp(){
      store.setUserIp("0.0.0.0");
    }
    //获取@用户列表
    async function getEitList() {
      if (!store.userId) return;
      try {
        store.setEitList(await fetchMentionUsers());
      } catch (error) {
        /* 补全列表取不到不影响主流程 */
      }
    }

    //播放视频
    function playUpVideo() {
      if (offlinePreviewEnabled) {
        ElMessage.warning({ message: "离线预览仅展示封面和控件，真实视频播放需要后端或视频源", appendTo: intoVideoAllDisplayIngFlag.value ? upVideoContainer.value : document.body });
        return;
      }
      if (upVideoPlayer.value.paused) {
        pausedOrPlayVideoFlag.value = true;
        //吞掉play()被快速pause打断时产生的rejection
        const playResult = upVideoPlayer.value.play();
        if (playResult && typeof playResult.catch === "function") {
          playResult.catch(() => {});
        }
        store.setReVideoPlayerFlag(false);
      }
    }

    //暂停视频
    function pausedUpVideo() {
      if (!upVideoPlayer.value.paused) {
        pausedOrPlayVideoFlag.value = false;
        upVideoPlayer.value.pause();
      }
    }

    //监听进度条
    watch(upVideoProgress, (value) => {
      if (value === 0)
        if (upVideoProgressRight.value) upVideoProgressRight.value = 0;
        else if (upVideoProgressRight.value) upVideoProgressRight.value = 1;
    });

    //判断视频简介的高度
    function handleVideoContentHeight() {
      // 1. 创建元素
      const div = document.createElement('div');
      // 2. 设置样式（必须有内容或样式才能看到高度）
      div.innerHTML = SelectVideoByIdVo.upVideo.contentHtml;
      div.style.fontSize = '14px';
      div.style.lineHeight = '24px';
      const host = document.querySelector(".video-content-container");
      div.style.width = `${Math.max(120, (host?.clientWidth || 700) - 48)}px`;
      div.style.paddingBottom = '5px';
      div.style.visibility = 'hidden';
      // 4. 插入 DOM（必须插入才能获取尺寸）
      document.body.appendChild(div);
      // 5. 获取高度
      const height = div.offsetHeight;
      // 6. 使用后移除（可选）
      document.body.removeChild(div);
      videoContentFlag1.value=height>80;
    }

    function clampNumber(value, min, max) {
      return Math.min(Math.max(value, min), max);
    }

    //把"mm:ss"格式的时长转成秒，无法解析时返回0
    function parseVideoTimeToSeconds(videoTime) {
      if (!videoTime || typeof videoTime !== "string") return 0;
      const parts = videoTime.split(":");
      if (parts.length < 2) return 0;
      const seconds = Number(parts[0]) * 60 + Number(parts[1]);
      return Number.isFinite(seconds) && seconds > 0 ? seconds : 0;
    }

    function getVideoDurationSeconds() {
      //优先用播放器真实的duration，加载中duration为NaN时会走下面的兜底
      if (upVideoPlayer.value && Number.isFinite(upVideoPlayer.value.duration)) {
        return upVideoPlayer.value.duration;
      }

      //远程视频库里的videoTime可能是"00:00"，用metadata里取到的真实时长兜底
      if (videoDurationSeconds.value > 0) return videoDurationSeconds.value;

      //都没有时返回0表示时长未知
      return parseVideoTimeToSeconds(SelectVideoByIdVo.upVideo.videoTime);
    }

    //播放器metadata就绪时缓存真实时长，远程视频没有本地文件，只能从这里拿到
    const videoDurationSeconds = ref(0);
    const videoTotalTime = computed(() => {
      const seconds = getVideoDurationSeconds();
      if (!seconds) return SelectVideoByIdVo.upVideo?.videoTime || "00:00";
      const minutes = Math.floor(seconds / 60);
      const rest = Math.floor(seconds % 60);
      return `${minutes < 10 ? "0" : ""}${minutes}:${rest < 10 ? "0" : ""}${rest}`;
    });

    function formatPointerTime(time) {
      const safeTime = Math.max(parseInt(time), 0);
      const minutes = parseInt(safeTime / 60);
      const seconds = safeTime % 60;

      return `${minutes < 10 ? "0" : ""}${minutes}:${seconds < 10 ? "0" : ""}${seconds}`;
    }

    function getVisibleProgressRect() {
      const rect = progressTrack.value?.getBoundingClientRect();
      return rect?.width > 0 ? rect : null;
    }

    function updateProgressByPointer(event) {
      const rect = getVisibleProgressRect();
      const duration = getVideoDurationSeconds();
      if (!rect || !duration) return null;

      const relativeX = clampNumber(event.clientX - rect.left, 0, rect.width);
      const percent = relativeX / rect.width;
      const pointerTime = percent * duration;

      upVideoPointerMoveTime.value = formatPointerTime(pointerTime);
      upVideoProgressImgPosition.value = percent * 100;

      return pointerTime;
    }

    const updateupVideoProgressImgPosition = (event) => {
      updateProgressByPointer(event);
    };

    function handleProgressKeydown(event) {
      const duration = getVideoDurationSeconds();
      const currentTime = upVideoPlayer.value?.currentTime || 0;
      const times = {
        ArrowLeft: currentTime - 5,
        ArrowRight: currentTime + 5,
        ArrowDown: currentTime - 5,
        ArrowUp: currentTime + 5,
        Home: 0,
        End: duration,
      };
      if (!(event.key in times)) return;
      event.preventDefault();
      event.stopPropagation();
      seekUpVideo(times[event.key]);
    }

    // 汉字的个数
    function countChineseCharacters(str) {
      const chineseRegex = /[\u4e00-\u9fa5]/g; // 汉字的正则表达式
      const matches = str.match(chineseRegex); // 匹配汉字
      return matches ? matches.length : 0; // 返回匹配的个数，或者返回 0
    }

    //检查视频标题是否超出
    function checkVideoTitle(title) {
      const chinaFontLength = countChineseCharacters(title);
      if (title.length > 38)
        if (chinaFontLength > 35 || title.length > 53) {
          titleShowFlag.value = true;
        }
    }

    //根据id查询视频和用户
    /* 新接口的字段转成模板在用的名字。
       模板里引用了 60 多处 upVideo.xxx / upUser.xxx，两边字段名完全不同，
       在这里转一次，模板就不用逐处改。 */
    function mapUpVideo(v) {
      return {
        id: v.id,
        userId: v.ownerId,
        title: v.title,
        contentHtml: sanitizeRichText(v.descriptionHtml || v.description || ""),
        tag: v.tags || "",
        type: v.originalType || 0,
        videoAddress: v.playUrl || "",
        videoSource: v.source === 1 ? 1 : 0,
        remoteUrl: v.remoteUrl || "",
        videoTime: videoTimeFormat(v.durationSeconds || 0),
        coverAddress: v.coverUrl || "",
        length: v.durationSeconds || 0,
        allowTwo: v.allowRemix ? 1 : 0,
        playNumber: v.playCount || 0,
        scrollingNumber: v.danmakuCount || 0,
        likeNumber: v.likeCount || 0,
        collectNumber: v.favoriteCount || 0,
        commentNumber: v.commentCount || 0,
        shareNumber: v.shareCount || 0,
        coinNumber: v.coinCount || 0,
        createTime: (v.publishedAt || "").replace("T", " ").slice(0, 16),
        subCategoryName: v.subCategoryName || "",
      };
    }

    function mapUpUser(u) {
      return {
        id: u.id,
        userName: u.nickname,
        avatarAddress: u.avatarUrl,
        backgroundAddress: u.backgroundUrl,
        introduce: u.signature,
        nameColor: u.nameColor ?? null,
        grade: u.level || 0,
        gender: u.gender == null ? 0 : u.gender,
        followNumber: u.followingCount || 0,
        fansNumber: u.followerCount || 0,
        likeNumber: u.likeReceived || 0,
        videoNumber: u.videoCount || 0,
      };
    }

    async function getVideoAndUser(isInit = false) {
      try {
        const urlParams = new URLSearchParams(window.location.search);
        const rawId = urlParams.get("videoId");
        if (!rawId) {
          setTimeout(() => {
            window.location.href = "./videoNotFound";
          }, 200);
          return;
        }
        const videoId = rawId.replace("BV", "");

        if (store.userId === null) userId.value = 0;
        else userId.value = store.userId;

         const video = await videoApi.detail(videoId);
         if (!video) {
           if (isInit) window.location.href = "./videoNotFound";
           return;
         }
         //非管理员/超级管理员不能查看未审核视频
         if (video.status !== 1 && !offlinePreviewEnabled && !store.userInformation?.adminFlag) {
           window.location.href = "./videoNotFound";
           return;
         }

        const upVideo = mapUpVideo(video);
        const upUser = mapUpUser({
          id: video.ownerId,
          nickname: video.ownerNickname,
          avatarUrl: video.ownerAvatar,
          nameColor: video.ownerNameColor,
        });

        /* UP 主资料在新接口里是独立的 /api/auth/user/{id}。
           补不到不阻塞渲染：先按详情里已有的最小字段显示。 */
        try {
          const profile = await authApi.profile(video.ownerId);
          if (profile) Object.assign(upUser, mapUser(profile));
        } catch (e) {
          /* 保持最小信息 */
        }

        Object.assign(SelectVideoByIdVo, {
          upVideo,
          upUser,
          length: upVideo.length,
          controlsType: 0,
          isFansFlag: video.ownerFollowed ? 1 : 0,
          userId: userId.value,
        });

        /* 互动状态（点赞/投币/收藏）单独一个接口，失败不影响视频本身展示。 */
        let state = {};
        try {
          state = (await videoApi.state(videoId)) || {};
        } catch (e) {
          state = {};
        }
        likeVideoClickFlag.value = !!state.liked;
        videoCollectClickFlag.value = !!state.collected;
        myCoinCount.value = state.myCoinCount || 0;

        store.setCommentNumber(upVideo.commentNumber);
        store.setUpUserId(upUser.id);
        store.setSelectUpVideo({ upVideo, upUser, isFansFlag: SelectVideoByIdVo.isFansFlag });
        document.title = upVideo.title + "-青芒视频";
        checkVideoTitle(upVideo.title);
         onloadPage.value = true;
         upVideoProgress.value = 0;
         await nextTick();
         handleVideoContentHeight();
         upDateOpenAutoPlayVideo();
        if (isInit && video.watchProgress > 0) {
          history.watchCurrentTime = video.watchProgress;
          seekUpVideo(video.watchProgress);
        }
      } catch (error) {
        if (isInit) {
          window.location.href = "./videoNotFound";
        }
      }
    }

    //检查是否登录
    /* 原来打 /user/checkLoginFlag/{ip}，该端点已下线，
       catch 里把 userId 置 null —— 未登录和接口挂了表现一样。改用 /auth/me。 */
    async function ChecklLogin() {
      try {
        const me = await authApi.me();
        const meData = me.data || me;
        if (meData && meData.userId) {
          store.setUserId(meData.userId);
          store.setUserInformation(mapUser(meData));
        } else {
          store.setUserId(null);
        }
      } catch (error) {
        store.setUserId(null);
      }
    }

    //关注用户
    /* 新后端的 /user/{userId}/follow 是「切换」语义，
       没有单独的取关端点，两个按钮共用它。 */
    async function toggleFollowAxios(upUserId) {
      try {
        store.setAddFollowFlag(0);

        if (store.userId === null) {
          loginDialogVisibleFlag.value =
            loginDialogVisibleFlag.value === 0 ? 1 : 0;
          return;
        }

        if (String(store.userId) === String(upUserId)) {
          ElMessage({
            message: "不能关注自己哦",
            type: "warning",
            duration: 1700,
          });
          return;
        }

        await socialApi.follow(upUserId);
        await getVideoAndUser();
      } catch (error) {
        ElMessage({
          message: "操作失败",
          type: "error",
          duration: 1700,
        });
      }
    }

    const addFollowAxios = toggleFollowAxios;
    const deleteFollowAxios = toggleFollowAxios;

    //更新视频进度条
    const updateProgress = () => {
      const player = upVideoPlayer.value;
      if (!player) return;
      //duration为NaN/Infinity时（还在加载）不更新进度，避免算出NaN写进进度条
      const realDuration =
        Number.isFinite(player.duration) && player.duration > 0
          ? player.duration
          : 0;
      if (realDuration > 0) {
        updateScrollingCurrentTime();
        upVideoProgress.value = Math.floor(
          (player.currentTime / realDuration) * 100,
        );
        upVideoTimeDuration.value = Math.floor(player.currentTime);
      }
      //realDuration为0说明时长未知，此时currentTime与duration比较没有意义，
      //NaN比较恒为false，交给watcher和ended事件处理
      if (realDuration <= 0) return;
      if (setVideoAutoRePlayFlag.value) {
        if (player.ended || player.currentTime >= realDuration) {
          player.currentTime = 0;
          const playResult = player.play();
          if (playResult && typeof playResult.catch === "function") {
            playResult.catch(() => {});
          }
          pausedOrPlayVideoFlag.value = true;
        }
      } else if (player.ended || player.currentTime >= realDuration) {
        player.pause();
        pausedOrPlayVideoFlag.value = false;
      }
    };

    //格式化时间（原来在 computed 里写状态，改为 watchEffect）
    const formattedTime = ref("00:00");
    watchEffect(() => {
      const minutes = Math.floor(upVideoTimeDuration.value / 60);
      const seconds = upVideoTimeDuration.value % 60;
      const duration = getVideoDurationSeconds();
      if (duration > 0 && minutes * 60 + seconds >= duration) {
        if (!setVideoAutoRePlayFlag.value) {
          pausedOrPlayVideoFlag.value = false;
        }
      }
      const next =
        upVideoTimeDuration.value !== "00:00"
          ? `${minutes < 10 ? "0" : ""}${minutes}:${seconds < 10 ? "0" : ""}${seconds}`
          : "00:00";
      if (formattedTime.value !== next) formattedTime.value = next;
    });

    let timer = null; // 用于存储定时器
    const videoLeave = ref(false);
    function videoMove() {
      if (videoLeave.value) return;
      videoFeatureShowFlag.value = true;
      clearTimeout(timer);
      timer = setTimeout(() => {
        if (
          pausedOrPlayVideoFlag.value &&
          !sendScrollingInputStatus.value &&
          !openPlayerPanel.value &&
          !upVideoContainer.value?.querySelector(":focus-visible")
        ) videoFeatureShowFlag.value = false;
      }, 3000);
    }

    // 鼠标移出视频区域
    function handlerCleanTime() {
      clearTimeout(timer);
    }
    watch(pausedOrPlayVideoFlag, (playing) => {
      if (!playing) {
        handlerCleanTime();
        videoFeatureShowFlag.value = true;
      } else {
        videoMove();
      }
    });

    // 双击会先触发两次 click 再触发 dblclick，这里延迟处理并允许被双击取消，
    // 避免双击进全屏时误触播放/暂停（也会触发 play() 被 pause() 打断的警告）
    let upVideoClickToggleTimer = null;

    // 暂停或播放视频
    function pausedOrPlayUpVideo() {
      if (offlinePreviewEnabled) {
        playUpVideo();
        return;
      }
      if (upVideoClickToggleTimer) clearTimeout(upVideoClickToggleTimer);
      upVideoClickToggleTimer = setTimeout(() => {
        upVideoClickToggleTimer = null;
        if (!upVideoPlayer.value) return;
        if (upVideoPlayer.value.paused) {
          stopMoving();
          pausedOrPlayVideoFlag.value = true;
          const playResult = upVideoPlayer.value.play();
          if (playResult && typeof playResult.catch === "function") {
            playResult.catch(() => {});
          }
        } else {
          pausedOrPlayVideoFlag.value = false;
          upVideoPlayer.value.pause();
        }
      }, 250);
    }

    // 清除待执行的单击播放/暂停切换，避免与进度条拖拽、全屏切换互相打断
    function cancelClickToggle() {
      if (upVideoClickToggleTimer) {
        clearTimeout(upVideoClickToggleTimer);
        upVideoClickToggleTimer = null;
      }
    }

    //更改视频时间进度
    function seekUpVideo(time) {
      const duration = getVideoDurationSeconds();
      if (!upVideoPlayer.value || !duration) return;

      const nextTime = clampNumber(Number(time || 0), 0, duration);
      upVideoPlayer.value.currentTime = nextTime;
      upVideoProgress.value = (nextTime / duration) * 100;
      upVideoTimeDuration.value = Math.floor(nextTime);
      updateScrollingCurrentTime();
    }

    let isProgressImgMoving = false;
    let progressWasPlayingBeforeDrag = false;
    let progressPointerId = null;
    let progressDragTarget = null;
    //点击或拖动时间进度条
    function startProgressDrag(event) {
      if (!event || event.button !== 0 || event.isPrimary === false) return;
      //拖拽进度条前取消视频上待执行的单击播放/暂停切换，
      //否则250ms后自动play会与拖拽的pause竞争，触发
      //"play() request was interrupted by a call to pause()"
      cancelClickToggle();
      //拖动开始就复位加载标记，避免加载中的waiting事件把加载动画留在屏幕上
      videoLoadFlag = false;
      const pointerTime = updateProgressByPointer(event);
      if (pointerTime === null) return;

      progressWasPlayingBeforeDrag = pausedOrPlayVideoFlag.value;
      progressPointerId = event.pointerId;
      progressDragTarget = event.currentTarget;
      progressDragTarget.setPointerCapture?.(progressPointerId);
      isProgressImgMoving = true;
      seekUpVideo(pointerTime);
      pausedUpVideo();
      window.addEventListener("pointermove", changeUpVideoTimeImg);
      window.addEventListener("pointerup", stopMoving);
      window.addEventListener("pointercancel", stopMoving);
      window.addEventListener("lostpointercapture", stopMoving);
    }

    //跟随鼠标移动滑动时间进度条
    function changeUpVideoTimeImg(event) {
      if (!isProgressImgMoving || event.pointerId !== progressPointerId) return;
      const pointerTime = updateProgressByPointer(event);
      if (pointerTime !== null) seekUpVideo(pointerTime);
    }

    //点击关闭滑动时间进度条
    function stopMoving(event, resumePlayback = true) {
      if (event && event.pointerId !== progressPointerId) return;
      if (resumePlayback && isProgressImgMoving && progressWasPlayingBeforeDrag && upVideoPlayer.value?.paused) {
        pausedOrPlayVideoFlag.value = true;
        //play()返回Promise，若期间再次被pause打断会reject，
        //此处吞掉异常避免控制台报错
        const playResult = upVideoPlayer.value.play();
        if (playResult && typeof playResult.catch === "function") {
          playResult.catch(() => {});
        }
      }
      const capturedId = progressPointerId;
      const capturedTarget = progressDragTarget;
      isProgressImgMoving = false;
      progressWasPlayingBeforeDrag = false;
      progressPointerId = null;
      progressDragTarget = null;
      window.removeEventListener("pointermove", changeUpVideoTimeImg);
      window.removeEventListener("pointerup", stopMoving);
      window.removeEventListener("pointercancel", stopMoving);
      window.removeEventListener("lostpointercapture", stopMoving);
      if (capturedTarget?.hasPointerCapture(capturedId)) capturedTarget.releasePointerCapture(capturedId);
    }

    //输入视频时间
    function inputUpVideoTime(event) {
      if (
        !(
          document
            .querySelector(".up-video-play-bottom-video-time-container")
            .contains(event.target) ||
          document
            .querySelector(".up-video-play-bottom-video-time-input-container")
            .contains(event.target)
        )
      ) {
        if (!upVideoInputTimeFlag.value) return;

        upVideoInputTimeFlag.value = false;
      }

      const regex = /[^0-9:]/;
      const regex1 = /[^0-9]/;
      if (
        inputUpVideoTimeValue.value !== null &&
        inputUpVideoTimeValue.value !== ""
      ) {
        // 如果输入值包含非数字字符，直接设置当前时间
        if (!regex1.test(inputUpVideoTimeValue.value)) {
          seekUpVideo(Number(inputUpVideoTimeValue.value));
        }
        // 检查输入格式是否为 "mm:ss"
        else if (
          inputUpVideoTimeValue.value.length === 5 &&
          !regex.test(inputUpVideoTimeValue.value)
        ) {
          const time = inputUpVideoTimeValue.value.split(":");
          // 确保时间数组有效
          seekUpVideo(Number(time[0]) * 60 + Number(time[1]));
        } else {
          inputUpVideoTimeValue.value = upVideoPlayer.value.currentTime; // 输入格式不正确，清空输入框
        }
      }
    }

    //回车键输入视频时间
    function enterUpVideoTime() {
      const regex = /[^0-9:]/;
      const regex1 = /[^0-9]/;
      if (
        inputUpVideoTimeValue.value !== null &&
        inputUpVideoTimeValue.value !== ""
      ) {
        // 如果输入值包含非数字字符，直接设置当前时间
        if (!regex1.test(inputUpVideoTimeValue.value)) {
          upVideoInputTimeFlag.value = false;
          seekUpVideo(Number(inputUpVideoTimeValue.value));
        }
        // 检查输入格式是否为 "mm:ss"
        else if (
          inputUpVideoTimeValue.value.length === 5 &&
          !regex.test(inputUpVideoTimeValue.value)
        ) {
          const time = inputUpVideoTimeValue.value.split(":");
          // 确保时间数组有效
          upVideoInputTimeFlag.value = false;
          seekUpVideo(Number(time[0]) * 60 + Number(time[1]));
        } else {
          upVideoInputTimeFlag.value = false;
          inputUpVideoTimeValue.value = upVideoPlayer.value.currentTime; // 输入格式不正确，清空输入框
        }
      }
    }

    // 点击重新输入视频时间
    function reInputUpVideoTime() {
      upVideoInputTimeFlag.value = true;
      inputUpVideoTimeValue.value = parseInt(upVideoPlayer.value.currentTime);
    }

    //监视是否自动播放视频
    watch(setVideoOpenAutoPlayFlag, (newValue) => {
      if (newValue) localStorage.setItem("setVideoOpenAutoPlayFlag", true);
      else localStorage.setItem("setVideoOpenAutoPlayFlag", false);
    });

    //更新自动播放视频
    function upDateOpenAutoPlayVideo() {
      try {
        if (upVideoPlayer.value === null) return;
        if (
          setVideoOpenAutoPlayFlag.value ||
          parseInt(autoPlayVideoFlag.value) === 1
        ) {
         nextTick(()=>{
          upVideoPlayer.value.muted = true;
          pausedOrPlayVideoFlag.value = true;
          videoCloseAudioOrOpenAudioFlag.value = false;
          closeAudioFlag.value = true;
         })
          document.addEventListener("visibilitychange", handleVisibilityChange);
        }
      } catch (error) {}
    }

    // 切换/退出 画中画模式
    const togglePictureInPicture = async () => {
      if (upVideoPlayer.value) {
        try {
          if (document.pictureInPictureElement) {
            // 如果已经处于画中画模式，退出
            await document.exitPictureInPicture();
            openOrCloseFullScreenExitFlag.value = false;
          } else {
            if (!document.pictureInPictureEnabled || !upVideoPlayer.value.requestPictureInPicture) {
              ElMessage.warning({ message: "当前浏览器不支持画中画", appendTo: intoVideoAllDisplayIngFlag.value ? upVideoContainer.value : document.body });
              return;
            }
            // 否则，进入画中画模式
            await upVideoPlayer.value.requestPictureInPicture();
            openOrCloseFullScreenExitFlag.value = true;
          }
        } catch (error) {
          ElMessage.error({ message: error.message || "无法切换画中画", appendTo: intoVideoAllDisplayIngFlag.value ? upVideoContainer.value : document.body });
        }
      }
    };
    // 切换/退出浏览器原生全屏模式
    async function toggleFullscreen() {
      cancelClickToggle();
      try {
        if (nativeFullscreen.value) {
          const exitFullscreen = document.exitFullscreen || document.webkitExitFullscreen;
          if (!exitFullscreen) {
            ElMessage.warning("当前浏览器不支持退出全屏");
            return;
          }
          await exitFullscreen.call(document);
          return;
        }

        const container = upVideoContainer.value;
        const requestFullscreen = container?.requestFullscreen || container?.webkitRequestFullscreen;
        if (!requestFullscreen) {
          ElMessage.warning("当前浏览器不支持浏览器全屏");
          return;
        }
        await requestFullscreen.call(container);
      } catch (error) {
        ElMessage.warning(error?.message || "无法切换浏览器全屏");
      }
    }
    //退出全屏
    function toggleFullscreen2() {
      if (nativeFullscreen.value) return toggleFullscreen();
      isWebFullscreen.value = false;
    }

    // 检测全屏状态变化
    const handleFullscreenChange = () => {
      nativeFullscreen.value = (document.fullscreenElement || document.webkitFullscreenElement || document.msFullscreenElement) === upVideoContainer.value;
      if (nativeFullscreen.value) isWebFullscreen.value = false;
      openPlayerPanel.value = null;
      videoFeatureShowFlag.value = true;
    };

    let keyInfoTime;
    let audioInfoTime;
    let keyNoMoreClike = true;
    // 音量、进度、弹幕、静音这几个键需要长按连发，节流比其它键更短
    const FAST_REPEAT_KEYS = [
      "ArrowUp",
      "ArrowDown",
      "ArrowRight",
      "ArrowLeft",
      "D",
      "d",
      "M",
      "m",
    ];
    const FAST_REPEAT_THROTTLE = 100;
    const NORMAL_REPEAT_THROTTLE = 500;
    // 监听键盘状态
    const handleKeydown = async (event) => {
      if (event.key === "Escape") {
        if (collectDialogVisible.value) return;
        if (openPlayerPanel.value) {
          openPlayerPanel.value = null;
          return;
        }
        if (!nativeFullscreen.value) isWebFullscreen.value = false;
        return;
      }
      const isFastRepeatKey = FAST_REPEAT_KEYS.includes(event.key);
      // 检查当前焦点元素
      var activeElement = document.activeElement;
      var isInputField =
        activeElement.tagName == "INPUT" ||
        activeElement.tagName == "TEXTAREA" ||
        activeElement.isContentEditable;

      if (
        isInputField ||
        event.altKey || event.ctrlKey || event.metaKey ||
        activeElement.closest(".el-dialog, .el-select") ||
        (activeElement.closest("button, [role='button'], [role='slider'], [role='checkbox']") &&
          [" ", "Enter", "ArrowLeft", "ArrowRight", "ArrowUp", "ArrowDown", "Home", "End"].includes(event.key)) ||
        ![" ", "f", "d", "m", "q", "w", "e", "ArrowRight", "ArrowLeft", "ArrowUp", "ArrowDown"].includes(event.key.length === 1 ? event.key.toLowerCase() : event.key)
      ) return;
      if (!keyNoMoreClike) {
        event.preventDefault();
        return;
      }

      event.preventDefault();
      //  空格键 播放
      if (event.key === " " && !isInputField) {
        // 阻止默认的空格键行为（滚动页面）
        pausedOrPlayUpVideo();
      }
      // F键 全屏
      else if ((event.key === "F" || event.key === "f") && !isInputField) {
        toggleFullscreen();
      }
      // D键 弹幕
      else if ((event.key === "D" || event.key === "d") && !isInputField) {
        openOrCloseScrollingFlag.value = !openOrCloseScrollingFlag.value;
        if (openOrCloseScrollingFlag.value) {
          clearTimeout(keyInfoTime);
          keyInfo.value = "开启弹幕";
          keyInfoTime = setTimeout(() => {
            keyInfo.value = "";
          }, 2000);
        } else {
          clearTimeout(keyInfoTime);
          keyInfo.value = "关闭弹幕";
          keyInfoTime = setTimeout(() => {
            keyInfo.value = "";
          }, 2000);
        }
      }
      // M键 静音
      else if ((event.key === "M" || event.key === "m") && !isInputField) {
        videoCloseAudioOrOpenAudioFlag.value =
          !videoCloseAudioOrOpenAudioFlag.value;
        if (!videoCloseAudioOrOpenAudioFlag.value) {
          upVideoPlayer.value.muted = true;
          keyInfo.value = "静音";
          clearTimeout(keyInfoTime);
          keyInfoTime = setTimeout(() => {
            keyInfo.value = "";
          }, 2000);
        } else {
          upVideoPlayer.value.muted = false;
          keyInfo.value = "关闭静音";
          clearTimeout(keyInfoTime);
          keyInfoTime = setTimeout(() => {
            keyInfo.value = "";
          }, 2000);
        }
      }
      // →键 快进5秒
      else if (event.key === "ArrowRight" && !isInputField) {
        event.preventDefault();
        seekUpVideo(upVideoPlayer.value.currentTime + 5);
      }
      // ←键 回退5秒
      else if (event.key === "ArrowLeft" && !isInputField) {
        event.preventDefault();
        seekUpVideo(upVideoPlayer.value.currentTime - 5);
      }
      // ↑键 音量+10
      else if (event.key === "ArrowUp" && !isInputField) {
        event.preventDefault();
        if (parseInt(videoAudio.value) < 91)
          videoAudio.value = parseInt(videoAudio.value) + 10;
        else videoAudio.value = 100;

        clearTimeout(audioInfoTime);
        upVideoPlayer.value.volume = parseInt(videoAudio.value) / 100;
        audioInfoFlag.value = true;
        audioInfoTime = setTimeout(() => {
          audioInfoFlag.value = false;
        }, 2000);
      }
      // ↓键 音量-10
      else if (event.key === "ArrowDown" && !isInputField) {
        event.preventDefault();
        if (parseInt(videoAudio.value) > 9)
          videoAudio.value = parseInt(videoAudio.value) - 10;
        else {
          videoAudio.value = 0;
        }

        upVideoPlayer.value.volume = parseInt(videoAudio.value) / 100;
        clearTimeout(audioInfoTime);
        audioInfoFlag.value = true;
        audioInfoTime = setTimeout(() => {
          audioInfoFlag.value = false;
        }, 2000);
      }
      // Q键点赞
      else if ((event.key === "Q" || event.key === "q") && !isInputField) {
        if (store.userId === null) {
          loginDialogVisibleFlag.value =
            loginDialogVisibleFlag.value === 0 ? 1 : 0;
          return;
        }

        await likeVideoAxios();
        if (likeVideoClickFlag.value) {
          likeVideoImgFlag.value = true;
          ThreImgDisplay();
        }

        if (likeVideoClickFlag.value) {
          clearTimeout(keyInfoTime);
          keyInfo.value = "点赞成功";
          keyInfoTime = setTimeout(() => {
            keyInfo.value = "";
          }, 2000);
        } else {
          clearTimeout(keyInfoTime);
          keyInfo.value = "取消点赞";
          keyInfoTime = setTimeout(() => {
            keyInfo.value = "";
          }, 2000);
        }
      }
      // W键点赞
      else if (
        (event.key === "W" || event.key === "w") &&
        !isInputField &&
        !intoVideoAllDisplayIngFlag.value
      ) {
        collectDialogVisible.value = false;
      }
      // E键收藏
      else if (
        (event.key === "E" || event.key === "e") &&
        !isInputField
      ) {
        collectDialogVisible.value = true;
      }

      keyNoMoreClike = false;
      setTimeout(() => {
        keyNoMoreClike = true;
      }, isFastRepeatKey ? FAST_REPEAT_THROTTLE : NORMAL_REPEAT_THROTTLE);
    };

    //监视音量
    watch(videoAudio, () => {
      if (parseInt(videoAudio.value) === 0)
        videoCloseAudioOrOpenAudioFlag.value = false;
      else videoCloseAudioOrOpenAudioFlag.value = true;
      localStorage.setItem("videoAudio", videoAudio.value);
    });

    //监视画中画是否退出
    function handlePictureInPictureChange() {
      openOrCloseFullScreenExitFlag.value = false;
    }

    //监视视频暂停或播放
    watch(pausedOrPlayVideoFlag, (newValue) => {
      //该标志同时被play/pause事件和点击、拖拽、自动重播修改，
      //这里只在播放器实际状态与标志不一致时才下发play/pause，
      //否则加载中反复下发会触发"play() request was interrupted by a call to pause()"并让状态来回翻转
      const player = upVideoPlayer.value;
      if (player && !setVideoAutoRePlayFlag.value) {
        if (newValue) {
          if (player.paused) {
            const playResult = player.play();
            if (playResult && typeof playResult.catch === "function") {
              playResult.catch(() => {});
            }
          }
        } else if (!player.paused) {
          player.pause();
        }
      }
      if (newValue) startScrollingClock();
      else {
        updateScrollingCurrentTime();
        stopScrollingClock();
      }
      if (newValue) updateVideoPlayNumberAxios();
      else clearTimeout(playNumberTime);
    });

    //监视弹幕颜色是否有值
    watch(sendScrollingColor, (newValue) => {
      if (newValue === null) sendScrollingColor.value = "#FFFFFF";
    });

    // 跟踪取色器弹层，避免将页面级 popper 根容器误判为仍在颜色面板内
    const handleMouseMove = (event) => {
      const onColorPalette = event.target instanceof Element &&
        event.target.closest(".video-danmaku-color-palette") !== null;
      predefineColorsHoverFlag.value = onColorPalette;
      const onPlayerPopover = event.target instanceof Element &&
        event.target.closest(".player-popover") !== null;
      if (onColorPalette || onPlayerPopover) {
        if (playerPopoverCloseTimer === null) return;
        clearTimeout(playerPopoverCloseTimer);
        playerPopoverCloseTimer = null;
      } else if (openPlayerPanel.value !== null && playerPopoverCloseTimer === null) {
        schedulePlayerPopoverClose();
      }
    };

    //发送弹幕保存弹幕请求
     async function sendScrollingAxios() {
       danmakuEmojiOpen.value = false;
       danmakuEmojiOpen2.value = false;
       try {
        const normalized = sendScrollingText.value.replace(/<br\s*\/?>/gi, '').replace(/&nbsp;/g, ' ').replace(/<[^>]*>/g, '').trim();
        if (!normalized && !(sendScrollingText.value.match(/<img[^>]*inline-emoji[^>]*>/g) || []).length) return;

        if (store.userId === null) {
          loginDialogVisibleFlag.value =
            loginDialogVisibleFlag.value === 0 ? 1 : 0;
          return;
        }
         let scrollingContent = sendScrollingText.value.trim();
         if (!store.danmakuEmojiSendable) {
           const strippedContent = scrollingContent
             .replace(/<img[^>]*class=["'][^"']*inline-emoji[^"']*["'][^>]*>/gi, '')
             .replace(/[\u{1F600}-\u{1F64F}\u{1F300}-\u{1F5FF}\u{1F680}-\u{1F6FF}\u{1F1E0}-\u{1F1FF}\u{2600}-\u{26FF}\u{2700}-\u{27BF}\u{1F900}-\u{1F9FF}\u{1FA00}-\u{1FA6F}\u{1FA70}-\u{1FAFF}\u{FE0F}\u{200D}]/gu, '');
           if (strippedContent !== scrollingContent) {
             ElMessage.warning({ message: '需要达到 Lv.' + store.danmakuEmojiLevel + ' 才能发送表情弹幕', appendTo: intoVideoAllDisplayIngFlag.value ? upVideoContainer.value : document.body });
           }
           scrollingContent = strippedContent;
         }
          if (!scrollingContent) return;
          const emojiCount = (scrollingContent.match(/<img[^>]*class=["'][^"']*inline-emoji[^"']*["'][^>]*>/gi) || []).length;
          const textLength = scrollingContent.replace(/<[^>]*>/g, '').length;
          if (emojiCount > store.danmakuEmojiMax) {
            ElMessage.warning({ message: '表情最多 ' + store.danmakuEmojiMax + ' 个', appendTo: intoVideoAllDisplayIngFlag.value ? upVideoContainer.value : document.body });
            return;
          }
          if (textLength > store.danmakuTextMax) {
            ElMessage.warning({ message: '文字最多 ' + store.danmakuTextMax + ' 个', appendTo: intoVideoAllDisplayIngFlag.value ? upVideoContainer.value : document.body });
            return;
          }
         ScrollingData.value.content = scrollingContent;
        ScrollingData.value.color = sendScrollingColor.value;
        ScrollingData.value.size = sendScrollingFontSize.value;
        ScrollingData.value.userId = store.userId;
        ScrollingData.value.videoId = SelectVideoByIdVo.upVideo?.id;
        ScrollingData.value.videoTime = upVideoPlayer.value.currentTime;
        ScrollingData.value.location = scrollingPattern.value;
         ScrollingData.value.colorful = store.colorfulSendable ? sendScrollingColorful.value : 0;
        const created = await danmakuApi.create({
          videoId: ScrollingData.value.videoId,
          content: ScrollingData.value.content,
          color: ScrollingData.value.color,
          fontSize: Number(ScrollingData.value.size),
          mode: Number(ScrollingData.value.location) - 1,
          colorful: Number(ScrollingData.value.colorful) === 1,
          videoTimeMs: Math.round(ScrollingData.value.videoTime * 1000),
        });
         applyDanmakuEvent({ type: 'danmaku.created', danmaku: created, count: created.totalCount });
         sendScrollingText.value = "";
         if (danmakuInputEl.value) danmakuInputEl.value.innerHTML = "";
         if (danmakuInputEl2.value) danmakuInputEl2.value.innerHTML = "";
      } catch (error) { ElMessage.error(error.message || "弹幕发送失败"); }
    }

      function syncDanmakuInput(which) {
        const el = which === 1 ? danmakuInputEl.value : danmakuInputEl2.value;
        if (el) {
          let html = el.innerHTML;
          html = html.replace(/<br\s*\/?>/gi, '').replace(/&nbsp;/g, ' ');
          if (!html.trim()) {
            html = '';
            el.innerHTML = '';
          }
          sendScrollingText.value = html;
        }
      }
     function insertDanmakuEmoji(number) {
       if (!store.danmakuEmojiSendable) {
         ElMessage.warning({ message: '需要达到 Lv.' + store.danmakuEmojiLevel + ' 才能发送表情弹幕', appendTo: intoVideoAllDisplayIngFlag.value ? upVideoContainer.value : document.body });
         return;
       }
       let activeEl = document.activeElement;
       if (activeEl !== danmakuInputEl.value && activeEl !== danmakuInputEl2.value) {
         if (danmakuInputEl2.value && danmakuInputEl2.value.innerHTML.trim()) activeEl = danmakuInputEl2.value;
         else if (danmakuInputEl.value && danmakuInputEl.value.innerHTML.trim()) activeEl = danmakuInputEl.value;
         else activeEl = danmakuInputEl.value || danmakuInputEl2.value;
       }
       syncDanmakuInput(activeEl === danmakuInputEl2.value ? 2 : 1);
       const tag = `<img class="inline-emoji" src="/img/emoji/${number}.png" alt="[表情]">`;
       sendScrollingText.value = (sendScrollingText.value || '') + tag;
       if (danmakuInputEl.value) danmakuInputEl.value.innerHTML = sendScrollingText.value;
       if (danmakuInputEl2.value) danmakuInputEl2.value.innerHTML = sendScrollingText.value;
       const el = activeEl || danmakuInputEl.value || danmakuInputEl2.value;
       if (el) {
         el.focus();
         const range = document.createRange();
         range.selectNodeContents(el);
         range.collapse(false);
         const sel = window.getSelection();
         sel.removeAllRanges();
         sel.addRange(range);
       }
     }
     let danmakuLoading = false;
    let danmakuGeneration = 0;
    let liveVideoId;
    const pendingDanmakuEvents = [];
    function mapDanmaku(row, index) {
      return {
        ...row,
        mine: String(row.userId) === String(store.userId),
        videoTime: row.videoTimeMs / 1000,
        location: row.mode + 1,
        size: row.fontSize,
        colorful: row.colorful ? 1 : 0,
        top: (row.mode === 2 ? 6 + index % 6 : row.mode === 1 ? index % 6 : index % 12) / 12 * 100,
        allDisplayTop: (row.mode === 2 ? 13 + index % 13 : row.mode === 1 ? index % 13 : index % 26) / 26 * 100,
        sendTime: (row.createdAt || "").replace("T", " "),
      };
    }
    function applyDanmakuEvent(message) {
      if (message.type === 'presence') { watchingNumber.value = message.count; return; }
      if (!['danmaku.created', 'danmaku.deleted'].includes(message.type)) return;
      if (danmakuLoading) { pendingDanmakuEvents.push(message); return; }
      const id = message.danmaku?.id ?? message.id;
      const index = ScrollingDataList.findIndex(row => String(row.id) === String(id));
      if (message.type === 'danmaku.deleted') {
        if (index >= 0) ScrollingDataList.splice(index, 1);
      } else {
        const mapped = mapDanmaku(message.danmaku, Math.max(index, ScrollingDataList.length));
        if (index >= 0) ScrollingDataList.splice(index, 1, mapped);
        else ScrollingDataList.push(mapped);
        ScrollingDataList.sort((a, b) => a.videoTime - b.videoTime || a.id - b.id);
      }
      if (typeof message.count === 'number') SelectVideoByIdVo.upVideo.scrollingNumber = message.count;
    }
    function startVideoLive() {
      if (pageDisposed) return;
      stopVideoLive?.();
      danmakuGeneration++;
      danmakuLoading = false;
      if (liveVideoId && String(liveVideoId) !== String(SelectVideoByIdVo.upVideo?.id))
        ScrollingDataList.splice(0);
      liveVideoId = SelectVideoByIdVo.upVideo?.id;
      watchingNumber.value = null;
      pendingDanmakuEvents.length = 0;
      if (!SelectVideoByIdVo.upVideo?.id) return;
      stopVideoLive = connectVideoLive(SelectVideoByIdVo.upVideo.id, {
         open: () => updateScrolling(false),
        message: applyDanmakuEvent,
        status: status => { liveStatus.value = status; if (status !== 'connected') watchingNumber.value = null; },
        error: error => ElMessage.error(error.message),
      });
    }
    watch(() => SelectVideoByIdVo.upVideo?.id, () => { if (liveReady) startVideoLive(); });
    async function updateScrolling(showError = false) {
      if (danmakuLoading || !SelectVideoByIdVo.upVideo?.id) return;
      danmakuLoading = true;
      const generation = danmakuGeneration;
      try {
        const snapshot = await danmakuApi.snapshot(SelectVideoByIdVo.upVideo.id, 5000);
        if (generation !== danmakuGeneration) return;
        const mapped = snapshot.records.map(mapDanmaku);
        ScrollingDataList.splice(0, ScrollingDataList.length, ...mapped);
        SelectVideoByIdVo.upVideo.scrollingNumber = snapshot.count;
      } catch (error) {
        if (generation === danmakuGeneration && showError) ElMessage.error(error.message || "弹幕加载失败");
      } finally {
        if (generation === danmakuGeneration) {
          danmakuLoading = false;
          pendingDanmakuEvents.splice(0).forEach(applyDanmakuEvent);
        }
      }
    }

    //读取本地保存的弹幕开关
    function getLocalOpenOrCloseScrollingFlag() {
      try {
        return localStorage.getItem("videoOpenScrolling") === "1";
      } catch (error) {
        return false;
      }
    }

    //格式化时间
    function videoTimeFormat(time) {
      const minutes = parseInt(time / 60);
      const seconds = time % 60;
      return (
        `${minutes < 10 ? "0" : ""}${minutes}:` +
        `${parseInt(seconds) < 10 ? "0" : ""}${parseInt(seconds)}`
      );
    }

    //点击弹幕赋值弹幕
    function copyScrolling(text) {
      navigator.clipboard.writeText(text);
      clearTimeout(keyInfoTime);
      keyInfo.value = "复制成功";
      keyInfoTime = setTimeout(() => {
        keyInfo.value = "";
      }, 2000);
    }

    //撤回弹幕
    async function revocationScrollingAxios(id) {
      try {
        if (store.userId === null) return;
        const result = await danmakuApi.remove(id);
          applyDanmakuEvent({ type: 'danmaku.deleted', id, count: result.count });
          ElMessage({
            message: "撤回成功",
            type: "success",
            duration: 1700,
          });
      } catch (error) { ElMessage.error(error.message || "撤回失败"); }
    }

    function updateScrollingCurrentTime() {
      if (!upVideoPlayer.value) return;
      scrollingCurrentTime.value = upVideoPlayer.value.currentTime || 0;
    }

    // 以函数形式传给弹幕组件，避免父组件渲染订阅 scrollingCurrentTime
    function getScrollingCurrentTime() {
      return scrollingCurrentTime.value;
    }

    function startScrollingClock() {
      stopScrollingClock();

      const tick = () => {
        updateScrollingCurrentTime();
        if (pausedOrPlayVideoFlag.value) {
          scrollingAnimationFrameId = requestAnimationFrame(tick);
        }
      };

      tick();
    }

    function stopScrollingClock() {
      if (scrollingAnimationFrameId !== null) {
        cancelAnimationFrame(scrollingAnimationFrameId);
        scrollingAnimationFrameId = null;
      }
    }

    //连击
    const StartThreeTime = ref(0);
    let intervalId;
    let threeLongPressHandled = false;
    function startThree(a) {
      if (a === 1) {
        clearInterval(intervalId);
        threeAnmationBeforeFlag.value = false;
        return;
      }

      StartThreeTime.value = Date.now();
      threeLongPressHandled = false;
      intervalId = setInterval(() => {
        endThree(intervalId);
      }, 150);
    }

    function ThreImgDisplay() {
      setTimeout(() => {
        likeVideoImgFlag.value = false;
      }, 1500);
    }

    //结束连击
    async function endThree(a) {
      const endThreeTime = Date.now() - StartThreeTime.value;
      //发送点赞请求
      if (endThreeTime >= 1 && endThreeTime <= 150) {
        clearInterval(intervalId);
        if (!likeNoMoreClick) return;
        await likeVideoAxios();
        if (likeVideoClickFlag.value) {
          likeVideoImgFlag.value = true;
          ThreImgDisplay();
        }
        return;
      } else if (endThreeTime >= 500 && a !== 2) {
        threeAnmationBeforeFlag.value = true;
      }
      //发送连击请求
      if (endThreeTime >= 3000) {
        if (threeLongPressHandled) return;
        threeLongPressHandled = true;
        clearInterval(intervalId);
        if (store.userId === null) {
          loginDialogVisibleFlag.value =
            loginDialogVisibleFlag.value === 0 ? 1 : 0;
          return;
        }

        const updated = await getLTCAxios();
        if (!updated) {
          threeAnmationBeforeFlag.value = false;
          return;
        }
        videoLikeHoverFlag.value = true;
        threeAnmationBeforeFlag.value = false;
        threeAnmationAfterFlag.value = true;
        likeVideoImgFlag.value = true;
        setTimeout(() => {
          threeAnmationAfterFlag.value = false;
          setTimeout(() => {
            likeVideoImgFlag.value = false;
          }, 2500);
        }, 500);
      } else if (endThreeTime <= 3000 && a === 2) {
        clearInterval(intervalId);
        threeAnmationBeforeFlag.value = false;
      }
    }

    //发送点赞点赞收藏请求
    async function getLTCAxios() {
      if (!likeNoMoreClick || store.userId === null) return false;
      try {
        likeNoMoreClick = false;
        if (store.userId === null) {
          loginDialogVisibleFlag.value =
            loginDialogVisibleFlag.value === 0 ? 1 : 0;
          return;
        }

        //自己不可以给自己点赞
        if (store.userId === parseInt(SelectVideoByIdVo.upUser.id)) {
          SelectVideoByIdVo.videoShareClickFlag = false;
          ElMessage({
            message: "不能给自己点赞",
            type: "warning",
            duration: 1700,
          });
          return false;
        } else SelectVideoByIdVo.videoShareClickFlag = true;

        SelectVideoByIdVo.controlsType = 3;
        SelectVideoByIdVo.likeVideoClickFlag = likeVideoClickFlag.value;
        SelectVideoByIdVo.videoCollectClickFlag = videoCollectClickFlag.value;
        SelectVideoByIdVo.videoShareClickFlag = false;
        SelectVideoByIdVo.userId = store.userId;
        const response = await apiClient.post(
          "/video/getLTCAxios",
          SelectVideoByIdVo,
          {
            headers: {
              "Content-Type": "application/json",
              Authorization: store.token,
            },
          },
        );
        if (response.data.code === 1) {
          Object.assign(SelectVideoByIdVo, response.data.data);
          likeVideoClickFlag.value = !!response.data.data.likeVideoClickFlag;
          videoCollectClickFlag.value = !!response.data.data.videoCollectClickFlag;
          return true;
        }
      } catch (error) {
        ElMessage({
          message: "未知错误",
          type: "error",
          duration: 1700,
        });
        return false;
      } finally { likeNoMoreClick=true; }
    }

    //发送点赞请求
    let likeNoMoreClick = true;
    async function sendLikeRequest() {
      if (!likeNoMoreClick) return;
      if (store.userId === null) { store.loginDialogVisible = true; return; }
      try {
        likeNoMoreClick = false;
        store.setLTCAFlag(0);
        if (store.userId === null) {
          store.loginDialogVisible = true;
          return;
        }
        SelectVideoByIdVo.controlsType = 1;
        SelectVideoByIdVo.videoShareClickFlag = false;
        SelectVideoByIdVo.userId = store.userId;
        const response = await apiClient.post(
          "/video/getLTCAxios",
          SelectVideoByIdVo,
          {
            headers: {
              "Content-Type": "application/json",
              Authorization: store.token,
            },
          },
        );
        if (response.data.code === 1) {
          Object.assign(SelectVideoByIdVo, response.data.data);
          likeVideoClickFlag.value = !!response.data.data.likeVideoClickFlag;
        }
      } catch (error) {
        ElMessage({
          message: "未知错误",
          type: "error",
          duration: 1700,
        });
      }
      setTimeout(() => {
        likeNoMoreClick = true;
      }, 1000);
    }

    //发送点赞请求
    async function likeVideoAxios() {
      try {
        if (store.userId === null) {
          store.loginDialogVisible = true;
          return;
        }

        if (store.userId === parseInt(SelectVideoByIdVo.upUser.id)) {
          SelectVideoByIdVo.videoShareClickFlag = false;
          ElMessage({
            message: "不能给自己点赞",
            type: "warning",
            duration: 1700,
          });
          return;
        } else SelectVideoByIdVo.videoShareClickFlag = true;

        if (likeVideoFlag.value) {
          await sendLikeRequest();
          if (likeVideoClickFlag.value) {
            likeNoMoreClick = true;
            likeVideoImgFlag.value = true;
            ThreImgDisplay();
          }
        }

        SelectVideoByIdVo.videoShareClickFlag = false;
        likeVideoFlag.value = true;
      } catch (error) {
        ElMessage({
          message: "未知错误",
          type: "error",
          duration: 1700,
        });
      }
    }

    //监视收藏输入按钮是否打开
    const collectInputRef = ref(null);
    watch(collectInputButtonFlag, async (newValue) => {
      if (newValue) {
        await nextTick(); // 确保 DOM 已更新
        collectInputRef.value.focus();
      } else {
        await nextTick();
        collectName.value = "";
      }
    });

    //监听鼠标是否点击输入框之外的关闭收藏输入框
    const handleClickCollectInputOutside = (event) => {
      const target = event.target;
      if (
        target.classList.contains("collect-dialog") &&
        collectInputButtonFlag.value
      ) {
        collectInputButtonFlag.value = false;
      }
      if (target.classList.contains("time-span")) {
        const timeText = event.target.getAttribute("data-time");
        const parts = timeText.split(/[：:]/).map(Number);
        let timeInSeconds = 0;
        let isTimeValid = false;

        // mm:ss 格式：分、秒 0~59
        if (parts.length === 2) {
          const [min, sec] = parts;
          if (min >= 0 && min < 60 && sec >= 0 && sec < 60) {
            timeInSeconds = min * 60 + sec;
            isTimeValid = true;
          }
        } 
        // hh:mm:ss 格式：分、秒 0~59，小时仅限制非负
        else if (parts.length === 3) {
          const [h, min, sec] = parts;
          if (h >= 0 && min >= 0 && min < 60 && sec >= 0 && sec < 60) {
            timeInSeconds = h * 3600 + min * 60 + sec;
            isTimeValid = true;
          }
        }

        if (isTimeValid) {
          seekUpVideo(timeInSeconds);
          window.scrollTo({ top: 0, behavior: "smooth" });
        }
      }
    };

    //监视关闭收藏对话框关闭收藏输入框
    watch(collectDialogVisible, (newValue) => {
      if (!newValue && collectInputButtonFlag.value) {
        collectInputButtonFlag.value = false; // 修改 flag 的值
      }
      if (newValue) {
        getAllCollectAxios();
      }
    });

    //发送查询所有收藏信息的请求
    async function getAllCollectAxios() {
      try {
        if (store.userId === null) return;
        const response = await apiClient.get("/video/getByIdCollectClassify", {
          params: {
            userId: store.userId,
            videoId: SelectVideoByIdVo.upVideo.id,
          },
          headers: {
            "Content-Type": "application/json",
            Authorization: store.token,
          },
        });
        if (response.data.code === 1) {
          Object.assign(collectInfoList, response.data.data);
          collectInfoList2 = JSON.parse(JSON.stringify(response.data.data)); // 要重新创一个数组地址
        }
      } catch (error) {
        ElMessage({
          message: "未知错误",
          type: "error",
          duration: 1700,
        });
      }
    }

    //新建收藏
    async function addCollect() {
      if (collectName.value.length === 0) {
        newCreateCollectInfoContent.value = "请填写收藏夹名称";
        newCreateCollectInfoFlag.value = true;
        setTimeout(() => {
          newCreateCollectInfoFlag.value = false;
        }, 1000);
        return;
      } else {
        collectInfoList.forEach((item) => {
          if (item.collectName === collectName.value) {
            newCreateCollectInfoContent.value = "该收藏夹已存在";
            newCreateCollectInfoFlag.value = true;
            setTimeout(() => {
              newCreateCollectInfoFlag.value = false;
            }, 1000);
          }
        });
      }
      if (store.userId === null) {
        loginDialogVisibleFlag.value =
          loginDialogVisibleFlag.value === 0 ? 1 : 0;
        return;
      }
      if (newCreateCollectInfoContent.value !== "该收藏夹已存在")
        addCollectAxios();
    }

    //新建收藏夹请求
    async function addCollectAxios() {
      try {
        if (store.userId === null) return;
        let obj = {
          userId: store.userId,
          collectName: collectName.value,
          videoNumber: 0,
        };
        const res = await apiClient.post(
          "/folder",
          { name: obj.collectName, visibility: 1 },
          {
            headers: {
              "Content-Type": "application/json",
              Authorization: store.token,
            },
          },
        );
        if (res.data.code === 1) {
          getAllCollectAxios();
          collectName.value = "";
        }
      } catch (error) {
        ElMessage({
          message: "未知错误",
          type: "error",
          duration: 1700,
        });
      }
    }

    //添加或取消视频至收藏夹
    function addCollectVideo(collectInfo) {
      if (
        collectInfo.videoNumber !== 1000 &&
        collectInfo.collectName !== "默认收藏夹"
      ) {
        collectInfo.flag = !collectInfo.flag;
        collectInfo.videoNumber = collectInfo.flag
          ? collectInfo.videoNumber + 1
          : collectInfo.videoNumber - 1;
      } else {
        collectInfo.flag = !collectInfo.flag;
        collectInfo.videoNumber = collectInfo.flag
          ? collectInfo.videoNumber + 1
          : collectInfo.videoNumber - 1;
      }
    }

    //监视是否可以点击收藏按钮 即收藏夹是否更改
    watch(
      collectInfoList,
      () => {
        for (let i = 0; i < collectInfoList.length; i++) {
          if (collectInfoList[i].flag !== collectInfoList2[i]?.flag) {
            collectSubimtFlag.value = true;
            break;
          }
          if (
            collectInfoList[i].flag === collectInfoList2[i]?.flag &&
            i === collectInfoList.length - 1
          )
            collectSubimtFlag.value = false;
        }
      },
      { deep: true },
    );

    //添加视频至收藏夹请求
    async function addCollectVideoAxios() {
      try {
        if (store.userId === null) {
          loginDialogVisibleFlag.value =
            loginDialogVisibleFlag.value === 0 ? 1 : 0;
          return;
        }

        let obj = {
          userId: store.userId,
          videoId: SelectVideoByIdVo.upVideo.id,
          allInFlags: [],
        };

        collectInfoList.forEach((item) => {
          let allInFlag = {
            name: item.collectName,
            flag: item.flag,
          };
          obj.allInFlags.push(allInFlag);
        });
        const res = await apiClient.post("/collect/addCollect", obj, {
          headers: {
            "Content-Type": "application/json",
            Authorization: store.token,
          },
        });
        if (res.data.code === 1) {
          getVideoAndUser();
          collectDialogVisible.value = false;
        }
      } catch (error) {
        ElMessage({
          message: "未知错误",
          type: "error",
          duration: 1700,
        });
      }
    }

    //待看清单请求
    async function waitWatchAxios() {
      try {
        if (store.userId === null) {
          loginDialogVisibleFlag.value =
            loginDialogVisibleFlag.value === 0 ? 1 : 0;
          return;
        }

        let dynamicDto = {
          videoId: SelectVideoByIdVo.upVideo.id,
          userId: store.userId,
        };
        const response = await apiClient.put(
          "/dynamic/updateWaitWatch",
          dynamicDto,
          {
            headers: {
              "Content-Type": "application/json",
              Authorization: store.token,
            },
          },
        );
        if (response.data.code === 1) {
          if (response.data.data === "1")
            waitWatchMsg.value = "已添加至稍后观看";
          else if (response.data.data === "0")
            waitWatchMsg.value = "已从稍后观看中移除";
          clearTimeout(waitWatchMsgTimer);
          waitWatchMsgTimer = setTimeout(() => {
            waitWatchMsg.value = "";
            waitWatchMsgTimer = null;
          }, 2000);
        } else {
          ElMessage.warning({ message: response.data.msg || "操作失败" });
        }
      } catch (error) {
        ElMessage({
          message: "未知错误",
          type: "error",
          duration: 1700,
        });
      }
    }

    //更新播放量
    let playNumberTime;
    async function updateVideoPlayNumberAxios() {
      try {
        if (!SelectVideoByIdVo) return;
        //时长未知时不再按0ms定时器疯狂触发播放量上报
        let videoTime = getVideoDurationSeconds();
        if (!videoTime) return;

        if (pausedOrPlayVideoFlag.value) {
          playNumberTime = setTimeout(async () => {
            await apiClient.put(
              `/video/updateVideoPlay?videoId=${SelectVideoByIdVo.upVideo.id}`,
            );
          }, videoTime * 1000);
        }
      } catch (error) {}
    }

    //监视是否处于全屏状态
    watch(intoVideoAllDisplayIngFlag, (val) => {
      if (val) window.addEventListener("wheel", wheelControlAudio);
      else window.removeEventListener("wheel", wheelControlAudio);
    });

    //方法后鼠标滚轮控制音量
    function wheelControlAudio(e) {
      if (e.target?.closest?.(".message-emoji-list, .danmaku-emoji-panel")) return;
      // HMR 热更新或视频未挂载时 upVideoPlayer ref 可能为 null，先判空避免抛错
      const player = upVideoPlayer.value;
      if (!player || !Number.isFinite(player.volume)) return;
      if (e.deltaY > 0 && player.volume > 0) {
        videoAudio.value = videoAudio.value - 1;
        player.volume = videoAudio.value / 100;
        audioInfoFlag.value = true;
      } else if (e.deltaY < 0 && player.volume < 1) {
        videoAudio.value = videoAudio.value + 1;
        player.volume = videoAudio.value / 100;
        audioInfoFlag.value = true;
      }
      clearTimeout(audioInfoTime);
      audioInfoTime = setTimeout(() => {
        audioInfoFlag.value = false;
      }, 2000);
    }

    let AutoPlayVideoListTime = null;
    let loginLoadFlag = true;
    //监视自动播放列表
    watch(
      () => store.AutoPlayVideoList,
      (value) => {
        if (!value) clearTimeout(AutoPlayVideoListTime);
      },
    );
    //重播按钮
    watch(
      () => store.reVideoPlayerFlag,
      (value) => {
        if (value) playUpVideo();
      },
    );
    //关注按钮
    watch(
      () => store.addFollowFlag,
      (value) => {
        if (value === 1) addFollowAxios(SelectVideoByIdVo.upUser.id);
        else if (value === 2)
          deleteFollowAxios(SelectVideoByIdVo.upUser.id);
      },
    );
    //点赞 点赞 收藏 按钮
    watch(
      () => store.LTCAFlag,
      async (value) => {
        if (value === 1) {
          await likeVideoAxios();
          if (likeVideoClickFlag.value) {
            likeVideoImgFlag.value = true;
            ThreImgDisplay();
          }
        } else if (value === 3) {
          if (store.userId === null) {
            loginDialogVisibleFlag.value =
              loginDialogVisibleFlag.value === 0 ? 1 : 0;
          } else {
            collectDialogVisible.value = true;
          }
        }
        store.setLTCAFlag(0);
      },
    );
    //登录弹窗
    watch(
      () => store.loginDialogVisibleFlag,
      (value) => {
        if (value) {
          loginDialogVisibleFlag.value =
            loginDialogVisibleFlag.value === 0 ? 1 : 0;
          store.setLoginDialogVisibleFlag(false);
        }
      },
    );
    //登录后刷新视频与eit列表
    watch(
      [() => store.loginLoadFlag, () => store.userId],
      async ([loadFlag, userId]) => {
        if (loadFlag && loginLoadFlag && userId !== null) {
          await getVideoAndUser();
          getEitList();
          loginLoadFlag = false;
        }
      },
    );
    //视频信息更新
    watch(
      () => store.updateVideoInfoFlag,
      (value) => {
        if (value) {
          getVideoAndUser();
          store.setUpdateVideoInfoFlag(false);
        }
      },
    );
    watch(
      () => route.query.videoId,
      (newId, oldId) => {
        if (newId && newId !== oldId) {
          autoPlayVideoFlag.value = route.query.autoFlag;
          getVideoAndUser();
        }
      },
    );
    watch(
      [upVideoProgress, () => store.AutoPlayVideoList],
      ([progress, autoPlayVideoList]) => {
        clearTimeout(AutoPlayVideoListTime);
        if (parseInt(progress) === 100 && autoPlayVideoList)
          AutoPlayVideoListTime = setTimeout(() => {
            if (store.AutoPlayVideoList)
              router.push({
                path: "/video",
                query: { videoId: "BV" + store.autoVideoList[0].videoId, autoFlag: 1 },
              });
              store.setUpdateVideoInfoFlag(true);
          }, 4500);
      },
    );

    //点击标签跳转搜索页面
    function tagClick(tag) {
      window.open(
        `/search?keyword=${encodeURIComponent(tag)}&classifyIndex=`,
        "_blank",
      );
    }

    watch(loginDialogVisibleFlag, () => {
      toggleFullscreen2();
    });

    //添加历史记录
    function addHistoryAxios() {
      if (offlinePreviewEnabled) return;
      const player = upVideoPlayer.value;
      const id = SelectVideoByIdVo.upVideo?.id;
      const token = getToken();
      if (!store.userId || !id || !player || !token || !Number.isFinite(player.currentTime)) return;
      const progress = Math.max(0, Math.floor(player.ended ? 0 : player.currentTime));
      fetch(`${apiClient.defaults.baseURL}/video/${id}/watch?progressSeconds=${progress}`, {
        method: "POST", headers: { token }, keepalive: true, credentials: "same-origin",
      }).catch(() => {});
    }


    //延时分享窗
    let delayShareTime = null;
    function shareHoverF(flag){
      if(flag)
      {
        clearTimeout(delayShareTime);
        delayShareTime=setTimeout(()=>{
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

    //视频加载
    let videoLoadFlag=false;
    function onRemoteVideoError(){
      if(!isRemoteVideo.value) return;
      videoLoadFlag=true;
      remoteVideoUnavailable.value=true;
      videoWaitingFlag.value=false;
      pausedOrPlayVideoFlag.value=false;

      if(detailHls.value){
        try {
          detailHls.value.stopLoad();
          detailHls.value.destroy();
        } catch (error) {
          void error;
        }
        detailHls.value=null;
      }

      const player=upVideoPlayer.value;
      if(player){
        try { player.pause(); } catch (error) { void error; }
        player.removeAttribute("src");
        try { player.load(); } catch (error) { void error; }
      }
    }

    function videoWaitingF(){
      if(remoteVideoUnavailable.value) return;
      const player=upVideoPlayer.value;
      //readyState小于4说明还没缓冲完，允许显示加载中；
      //这里原先写成 !readyState===4 恒为false，导致videoLoadFlag永远解不掉
      if(player&&player.readyState<4){
        videoLoadFlag=false;
      }
      if(videoLoadFlag)
      return;
      videoWaitingFlag.value=true;
    }

//可以播放但没有加载完毕
    function onVideoCanPlay(){
   if(remoteVideoUnavailable.value) return;
       //metadata已就绪，记录真实时长供进度条与时间显示使用
       if(upVideoPlayer.value&&Number.isFinite(upVideoPlayer.value.duration)&&upVideoPlayer.value.duration>0)
         videoDurationSeconds.value=upVideoPlayer.value.duration;
       videoWaitingFlag.value=false;
    }

    //视频加载完毕
    function onCanPlayThrough(){
      if(remoteVideoUnavailable.value) return;
      if(upVideoPlayer.value&&upVideoPlayer.value.readyState===4)
      {
        videoLoadFlag=true;
      }
      videoWaitingFlag.value=false;
    }

    
    return {
      nativeFullscreen,
      isWebFullscreen,
      isTheaterMode,
      playerChrome,
      playerMetrics,
      progressTrack,
      handleProgressKeydown,
      openPlayerPanel,
      togglePlayerPanel,
      openPlayerPopover,
      leavePlayerPopover,
      isRemoteVideo,
      remoteVideoSrc,
      playVideoSrc,
      offlinePreviewEnabled,
      videoTotalTime,
      onloadPage,
      titleShowFlag,
      sendMessageGray,
      sendMessageBlue,
      showSendMessageFlag,
      SelectVideoByIdVo,
      addFollowAxios,
      deleteFollowAxios,
      isDeleteFollowFlag,
      videoFeatureShowFlag,
      upVideoPlayer,
      upVideoProgress,
      updateProgress,
      upVideoProgressImg,
      upVideoProgressRight,
      updateupVideoProgressImgPosition,
      upVideoProgressImgPosition,
      upVideoPlayGray,
      upVideoPlayWhite,
      intoAllDisplayGray,
      intoAllDisplayWhite,
      audioGray,
      audioWhite,
      videoSettingGray,
      videoSettingWhite,
      fullScreenGray,
      fullScreenWhite,
      fullScreenExitGray,
      fullScreenExitWhite,
      webFullScreenGray,
      webFullScreenWhite,
      upVideoPlayFlag,
      intoAllDisplayFlag,
      fontFlag,
      audioFlag,
      videoSettingFlag,
      fullScreenFlag,
      fullScreenExitFlag,
      webFullScreenFlag,
      coleseFontFlag,
      formattedTime,
      closeAudioFlag,
      closeAudioGray,
      closeAudioWhite,
      playUpVideo,
      videoMove,
      videoLeave,
      handlerCleanTime,
      pausedVideoGray,
      pausedVideoWhite,
      pausedOrPlayVideoFlag,
      videoPausedFlag,
      pausedUpVideo,
      upVideoStartPlayFlag,
      pausedOrPlayUpVideo,
      upVideoPlayerss,
      changeUpVideoTimeImg,
      startProgressDrag,
      stopMoving,
      isProgressImgMoving,
      upVideoInputTimeFlag,
      upVideoPointerMoveTime,
      upVideoTimeDuration,
      inputUpVideoTime,
      inputUpVideoTimeValue,
      enterUpVideoTime,
      reInputUpVideoTime,
      selectVideoSpped,
      videoCloseAudioOrOpenAudioFlag,
      videoAudio,
      setVideoMirrorFlag,
      setVideoAutoRePlayFlag,
      setVideoOpenAutoPlayFlag,
      showFullScreenExitFlag,
      openOrCloseFullScreenExitFlag,
      togglePictureInPicture,
      intoVideoAllDisplayFlag,
      toggleFullscreen,
      intoVideoAllDisplayIngFlag,
      watchTogetherVisible,
      upVideoContainer,
      watchTogetherHost,
      closeScrollingBlue,
      closeScrollingGray,
      closeScrollingWhite,
      openScrollingBlue,
      openScrollingGray,
      openScrollingWhite,
      scrollingSettingGray,
      scrollingSettingWhite,
      scrollingSettingBlue,
      scrollingColorGray,
      scrollingColorWhite,
      scrollingColorBlue,
      showCloseScrollingFlag,
      showScrollingSettingFlag,
      showScrollingColorFlag,
      showOpenScrollingFlag,
      openOrCloseScrollingFlag,
      openOrCloseScrollingInfoFlag,
      scrollingRollGray,
      scrollingRollWhite,
      hiddenRollScrollingGray,
      hiddenRollScrollingWhite,
      scrollingRollBlue,
      hiddenRollScrollingBlue,
      hiddenScrollingFiexdGray,
      hiddenScrollingFiexdWhite,
      hiddenScrollingFiexdBlue,
      topScrollingGray,
      topScrollingWhite,
      topScrollingBlue,
      bottomScrollingBlue,
      bottomScrollingWhite,
      bottomScrollingGray,
      checkBoxWhite,
      checkBoxs,
      checkBoxBlue,
      scrollingRollHoverFlag,
      scrollingRollOpenFlag,
      scrollingFilexdHoverFlag,
      scrollingFilexdOpenFlag,
      checkBoxHoverFlag,
      checkBoxOpenFlag,
      scrollingTopHoverFlag,
      scrollingBottomHoverFlag,
      scrollingPattern,
      scrollingDisplayAreaValue,
      scrollingDisplayOpacityValue,
      scrollingDisplayFontSizeValue,
      scrollingDisplaySpeedValue,
      sendScrollingFontSize,
      sendScrollingColor,
       sendScrollingColorful,
       danmakuEmojiOpen,
       danmakuEmojiOpen2,
       danmakuInputEl,
       danmakuInputEl2,
       syncDanmakuInput,
       insertDanmakuEmoji,
      predefineColors,
      predefineColorsHoverFlag,
      sendScrollingText,
      sendScrollingAxios,
      ScrollingDataList,
      getScrollingCurrentTime,
      sppedList,
      videoTimeFormat,
      ScrollingReocationHoverFlag,
      ScrollingReocationFlag,
      revocationScrollingAxios,
      likeVideo,
      likeVideoBlue,
      videoShare,
      videoShareBlue,
      videoCollect,
      videoCollectBlue,
      videoLikeHoverFlag,
      videoShareHoverFlag,
      videoCollectHoverFlag,
      startThree,
      endThree,
      threeAnmationBeforeFlag,
      threeAnmationAfterFlag,
      likeVideoClickFlag,
      videoShareClickFlag,
      videoCollectClickFlag,
      likeVideoImgFlag,
      intervalId,
      collectDialogVisible,
      collectInputButtonFlag,
      collectInputRef,
      collectCheckBox,
      collectCheckBoxBlue,
      collectCheckBoxHoverFlag,
      collectInfoList,
      addCollectVideo,
      collectName,
      newCreateCollectInfoFlag,
      newCreateCollectInfoContent,
      addCollect,
      collectSubimtFlag,
      addCollectVideoAxios,
      addWaitWatch,
      addWaitWatchBlue,
      addWaitWatchHoverFlag,
      waitWatchMsg,
      waitWatchAxios,
      keyInfo,
      audioInfoFlag,
      audioBlack,
      closeAudioBlack,
      watchingNumber,
      liveStatus,
      likeVideoFlag,
      sendScrollingInputStatus,
      copyScrolling,
      sanitizeRichText,
      store,
      loginDialogVisibleFlag,
      videoContentFlag,
      videoContentFlag1,
      tagClick,
      closePostionHoverFlag,
      closePostionFlag,
      history,
      shareHover,
      shareHoverF,
      shareHoverF2,
      openHome,
      videoWaitingFlag,
      remoteVideoUnavailable,
      onRemoteVideoError,
      onVideoCanPlay,
      videoWaitingF,
      onCanPlayThrough,
      innerWidth,
    };
  },
};
</script>

<style lang="scss">
/*
  原来这里是 `* { transition: background-color .3s, color .3s }`。
  这是非 scoped 的全局规则，会让整个应用每一个元素在变色时都产生过渡动画：
  既拖慢渲染，又让 hover 出现拖影。只保留真正需要过渡的交互元素。
*/
a,
button,
.el-button,
input,
textarea,
.el-input__wrapper {
  transition: color .2s ease, background-color .2s ease, border-color .2s ease;
}

.video-head {
  position: sticky;
  top: 0;
  z-index: 900;
  width: 100%;
  height: 64px;
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, .08);
}

.video-body-container {
  position: relative;
  width: 100%;
  max-width: var(--page-max);
  margin: 0 auto;
  padding: var(--gap-4) var(--page-pad) 80px;
  box-sizing: border-box;
}

.video-body {
  position: relative;
  z-index: 1;
  width: 100%;
  height: auto;
  padding-bottom: 0;
}

.up-videoTitle {
  max-width: 672px;
  display: -webkit-box;
  font-size: 19px;
  color: #1C2321;
  -webkit-box-orient: vertical; /* 垂直方向排列 */
  -webkit-line-clamp: 1; /* 限制为 1 行 */
  line-clamp: 1;
  overflow: hidden; /* 隐藏超出部分 */
  word-wrap: break-word; /* 超出部分换行 */
  text-overflow: ellipsis; /* 显示省略号 */
}

.expand-icon {
  width: 12.5px;
  transition: transform 0.3s ease;
}

.custom-tooltip {
  border: 1px solid black !important; /* 修改边框颜色和宽度 */
  height: 24px;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 5px;
  border-radius: 0px !important;
}

.expand-icon-container {
  position: absolute;
  display: flex;
  justify-content: center;
  align-content: center;
  padding: 7px 5px 7px 5px;
  border-radius: 5px;
  transform: translate(688px, -0.5px);
  width: 12.5px;
  cursor: pointer;
}

.expand-icon-container:hover {
  background-color: #E0E5E3;
  transition: all 0.3s ease;
}

.expand-icon-container:hover .expand-icon {
  transform: rotate(180deg);
  transition: all 0.3s ease;
}

.show-up-videoTitle-container {
  width: 660px;
  padding: 15px;
  position: absolute;
  visibility: hidden;
  transform: translateY(32px);
  font-size: 19px;
  border-radius: 5px;
  border: 1px solid #d3dad3;
  right: 26.5px;
  bottom: -68px;
  background-color: white;
  cursor: pointer;
  transition: visibility 0.2s ease;
  box-shadow: 2px 0px 5px #d3d3d3, -2px 0px 5px #ebe9e9;
}

.show-up-videoTitle {
  word-wrap: break-word;
}

.expand-icon-container:hover .show-up-videoTitle-container {
  visibility: visible;
    transition: all 0.3s ease;
  }

.up-user-name {
  font-size: 14.5px;
  cursor: pointer;
}

.up-user-name:hover {
  color: #0FA68E;
  transition: all 0.3s ease;
}

.up-video-infos-container {
  position: relative;
  color: #8F9794;
}

.up-video-container {
  user-select: none;
  display: flex;
  width: 700px;
  height: 419px;
  transform: translate(9.5px, 77.5px);
  position: relative;
  z-index: -5;
  box-shadow: 2px 0 3px rgba(0, 0, 0, 0.03),
    /* 右侧阴影 */ -2px 0 3px rgba(0, 0, 0, 0.03); /* 左侧阴影 */
  overflow: hidden;
}

.up-user-video-player {
  width: 100%;
  height: 94%;
  z-index: -3;
  background-color: #000;
  object-fit: contain;
}

.up-video-container:hover .up-VideoProgress,
.up-video-container:hover .up-video-play-bottom-play,
.up-video-container:hover .up-video-play-bottom-video-time-container,
.up-video-container:hover,
.up-video-container:hover .up-video-play-bottom-video-spped,
.up-video-container:hover .up-video-play-bottom-video-audio-container,
.up-video-container:hover .up-video-play-bottom-video-setting-container,
.up-video-container:hover .up-video-play-bottom-video-fullScreenExit,
.up-video-container:hover .up-video-play-bottom-video-fullScreen,
.up-video-container:hover .up-video-play-bottom-video-webFullScreen,
.up-video-container:hover .up-video-play-bottom-video-intoAllDisplay,
.up-video-container:hover .up-video-play-bottom-video-time-input-container,
.up-video-container:hover .openOrCloseScrollingintovideoAllDisplayIngFlag {
  opacity: 1;
  transition: all 0.3s ease;
}

.up-VideoProgress {
  appearance: none;
  width: 676px;
  height: 3px;
  position: absolute;
  transform: translate(11px, 344px);
  opacity: 0;
  transition: opacity 0.3s ease;
  cursor: pointer;
}

.up-VideoProgress::-webkit-progress-bar {
  background-color: #a6acaf; /* 未加载的颜色 */
}

.up-VideoProgress::-webkit-progress-value {
  background-color: #0FA68E; /* 加载的颜色 */
  border-radius: 1px 1px 1px 1px !important;
}

.up-video-play-bottom-play {
  position: absolute;
  width: 14.93px;
  height: 17.4px;
  transform: translate(22px, 362.5px);
  opacity: 0;
  transition: opacity 0.3s ease;
  cursor: pointer;
}

.up-video-play-bottom-video-time-container {
  position: absolute;
  transform: translate(54px, 363px);
  color: rgba(187, 190, 191, 0.9);
  font-size: 12px;
  cursor: pointer;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.up-video-play-bottom-video-time-container:hover {
  color: white;
  transition: all 0.3s ease;
}

.up-video-play-bottom-video-spped {
  position: absolute;
  transform: translate(434.5px, 362.5px);
  color: rgba(187, 190, 191, 0.9);
  font-size: 14px;
  opacity: 0;
  cursor: pointer;
  transition: opacity 0.3s ease;
}

.up-video-play-bottom-video-spped:hover {
  color: white;
  transition: all 0.3s ease;
}

.up-video-play-bottom-video-audio {
  width: 15px;
  height: 15px;
  position: absolute;
  cursor: pointer;
  transform: translate(0px, -18px);
}

.intoAllDisplayFlagUpVideoPlayBottomVideoAudio{
  transform: translate(0px, 3.5px);
}

.intoAllDisplayFlagUpVideoPlayBottomVideoAudio2{
  transform: translate(-2px, 2.5px) !important;
}

.up-video-play-bottom-video-colse-audio {
  width: 17px;
  height: 18px;
  cursor: pointer;
  position: absolute;
  transform: translate(-2px, -19px);
}

.up-video-play-bottom-video-fullScreenExit {
  position: absolute;
  width: 16px;
  height: 15px;
  cursor: pointer;
  transform: translate(555px, 365px);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.up-video-play-bottom-video-fullScreen {
  position: absolute;
  width: 16px;
  height: 15px;
  cursor: pointer;
  transform: translate(590px, 364.5px);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.up-video-play-bottom-video-webFullScreen {
  position: absolute;
  width: 16px;
  height: 15px;
  cursor: pointer;
  transform: translate(625px, 364.5px);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.up-video-play-bottom-video-intoAllDisplay {
  position: absolute;
  width: 16px;
  height: 15px;
  cursor: pointer;
  transform: translate(661px, 364.5px);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.up-video-start-play-white {
  position: absolute;
  cursor: pointer;
  transform: translate(606.5px, 276px);
  width: 54px;
  height: 50px;
}

.up-video-play-bottom-video-time-input {
  width: 34px;
  height: 22px;
  border: none;
  border-radius: 1px;
  color: white;
  background-color: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  padding-left: 20px;
  padding-right: 20px;
}

.up-video-play-bottom-video-time-input-container {
  position: absolute;
  transform: translate(54px, 359px);
  color: rgba(255, 255, 255, 1);
  font-size: 12px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.up-video-play-bottom-video-speed-container {
  display: flex;
  flex-direction: column;
  left: 0%;
  position: absolute;
  transform: translate(-27%, -115%);
  color: white;
  background-color: rgba(0, 0, 0, 0.8);
  transition: visibility 0.3s ease;
  visibility: hidden;
}

.up-video-play-bottom-video-speed-container span {
  font-size: 14px;
  width: 50px;
  height: 16px;
  padding: 10px;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
}

.up-video-play-bottom-video-spped:hover
  .up-video-play-bottom-video-speed-container {
  transition-delay: 0.3s;
  visibility: visible;
}

.up-video-play-bottom-video-speed-container span:hover {
  background-color: rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
}

.selectVideoSpped {
  color: #0FA68E;
}

.up-video-play-bottom-video-set-audio {
  position: absolute;
  cursor: pointer;
  background-color: rgba(0, 0, 0, 0.8);
  width: 100px;
  height: 32.5px;
  border-radius: 2px;
  transform: translate(-42.5px, -100.5px) rotate(-90deg);
  display: flex;
  visibility: hidden;
  transition: visibility 0.3s ease;
  align-items: center;
}

.intoUpVideoPlayBottomVideoSetAudio{
  transform: translate(-42.5px, -86.5px) rotate(-90deg) !important;
}

.volume-slider {
  margin-bottom: 15px;
  margin-left: 11px;
  appearance: none;
  -webkit-appearance: none; /* Safari */
  width: 62px; /* 设置宽度 */
  height: 2px; /* 滑块高度 */
  background: #ddd; /* 背景色 */
  border-radius: 3px; /* 圆角 */
}

.volume-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  appearance: none;
  width: 12px; /* 滑块圆点宽度 */
  height: 12px; /* 滑块圆点高度 */
  background: #0FA68E; /* 滑块圆点颜色 */
  border-radius: 50%; /* 圆形 */
  cursor: pointer;
}

.up-video-play-bottom-video-audio-container {
  position: absolute;
  width: 15px;
  height: 15px;
  cursor: pointer;
  transform: translate(482px, 382.5px);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.up-video-play-bottom-video-audio-value {
  text-align: center;
  color: white;
  font-size: 12px;
  line-height: 16px;
  z-index: 10;
}

.up-video-play-bottom-video-audio-container:hover
  .up-video-play-bottom-video-set-audio {
  visibility: visible;
  transition-delay: 0.3s;
}

.up-video-play-bottom-video-set-audio {
  align-items: center;
  gap: 12px;
}

.up-video-play-bottom-video-setting {
  width: 16px;
  height: 16px;
}

.up-video-play-bottom-video-setting-container {
  position: absolute;
  cursor: pointer;
  transform: translate(518.5px, 362px);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.up-video-play-bottom-video-set-container {
  position: absolute;
  width: 122px;
  height: 100px;
  padding: 5px;
  background-color: rgba(0, 0, 0, 0.8);
  display: flex;
  font-size: 11px;
  justify-content: center;
  align-items: center;
  color: white;
  border-radius: 2px;
  flex-direction: column;
  visibility: hidden; /* 初始不可见 */
  transform: translate(-60px, -145px);
  transition: visibility 0.3s; /* 延迟visibility的变化 */
}

.up-video-play-bottom-video-set-container span:hover {
  color: #0FA68E;
  transition: all 0.3s ease;
}

.video-false-container {
  position: absolute;
  width: 100%;
  height: 47px;
  transform: translate(0px, 347px);
  background-color: #000000;
  transition: opacity 0.3s ease;
  z-index: -2;
  opacity: 0;
}

.up-video-play-bottom-video-setting-container:hover
  .up-video-play-bottom-video-set-container,
.up-video-play-bottom-video-setting-container:hover
  .custom-switch
  .el-switch__action {
  opacity: 1; /* 鼠标悬停时完全可见 */
  visibility: visible; /* 设置为可见 */
  transition: all 0.3s ease;
}

.custom-switch {
  width: 20px;
  --el-switch-height: 20px; /* 修改高度 */
  --el-switch-width: 30px; /* 修改宽度 */
  --el-switch-on-color: #0FA68E !important;
  margin-left: 10px;
  margin-right: 10px;
}

.custom-switch .el-switch__core {
  height: 18px;
  min-width: 30px;
  border-radius: 15px; /* 修改圆角 */
  transition: left 0.3s ease !important; /* 切换时平滑过渡 */
}

.custom-switch .el-switch__action {
  width: 20px; /* 修改滑块的宽度 */
  height: 20px; /* 修改滑块的高度 */
  background-color: white; /* 滑块的颜色 */
  border-radius: 50%; /* 滑块的圆角 */
  transition: left 0.3s ease !important;
}

.setVideoMirrorFlag {
  transform: scaleX(-1);
}

.up-video-play-bottom-video-fullScreenExit-text {
  position: absolute;
  background-color: rgba(0, 0, 0, 0.8);
  color: white;
  font-size: 11px;
  border-radius: 2px;
  width: 68px;
  height: 24px;
  display: flex;
  justify-content: center;
  align-items: center;
  transform: translate(529px, 323px);
}

.up-video-play-bottom-video-intoAllDisplay-text {
  position: absolute;
  background-color: rgba(0, 0, 0, 0.8);
  color: white;
  font-size: 11px;
  border-radius: 2px;
  width: 68px;
  height: 24px;
  display: flex;
  justify-content: center;
  align-items: center;
  transform: translate(630px, 323px);
}

.intoVideoAllDisplayIngFlagVideoTitle {
  position: absolute;
  width: 96.5%;
  transform: translate(30px, 25px);
  color: white;
  font-size: 19px;
}

.startplaywhiteintoVideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1);
  left: 93.7%;
  top: 80%;
}

.VideoAllDisplayIngFlagVideo {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.playwhiteintoVideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1.2);
  left: 2.1%;
  top: 94.23%;
}

.timeintoVideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1.2);
  left: 7%;
  top: 94.2%;
}

.inputTimeintoVideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1.2);
  left: 7%;
  top: 94%;
}

.sppedVideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1.08);
  left: 81%;
  top: 93.9%;
}

.audioVideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1.2);
  left: 85.6%;
  top: 93.9%;
}

.setVideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1.2);
  left: 89.2%;
  top: 94.1%;
}

.fullScreenExitintoVideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1.2);
  left: 92.8%;
  top: 94.3%;
}

.fullScreenExitInfointoVideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1);
  left: 91%;
  top: 88%;
}

.IntoVideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1.2);
  left: 96.3%;
  top: 94.3%;
}

.InfoIntoVideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1);
  left: 94.5%;
  top: 88%;
}

.falseContainerIntoVideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1);
  height: 80px;
  left: 0;
  bottom: 0px;
}

.up-video-play-bottom-video-scrolling-container {
  position: absolute;
  width: 700px;
  height: 50px;
  box-shadow: 2px 1px 3px rgba(0, 0, 0, 0.06),
    /* 右下阴影 */ -2px -1px 3px rgba(0, 0, 0, 0.06),
    /* 左上阴影 */ 0 1px 2px rgba(0, 0, 0, 0.03); /* 下方阴影 */
  transform: translate(9.5px, 50px);
  display: flex;
  z-index: 20;
  align-items: center;
}

.watch-num {
  position: absolute;
  transform: translate(13px);
  color: #676b71;
  font-size: 13px;
}

.up-video-play-bottom-video-close-open-scrolling {
  position: absolute;
  width: 20px;
  cursor: pointer;
  transform: translate(229.5px, 1px);
}

.up-video-play-bottom-video-open-close-scrolling {
  position: absolute;
  width: 21px;
  cursor: pointer;
  transform: translate(229.5px, 1.5px);
}

.up-video-play-bottom-video-close-setting-scrolling {
  position: absolute;
  width: 21.5px;
  cursor: pointer;
  transform: translate(265px, 1px);
  opacity: 0.4;
}

.up-video-play-bottom-video-setting-scrolling {
  position: absolute;
  width: 21.5px;
  cursor: pointer;
  transform: translate(265px, 1px);
}

.up-video-play-bottom-video-close-scrolling-container {
  position: absolute;
  transform: translate(299px, 1px);
  width: 321px;
  height: 32px;
  font-size: 12.5px;
  background-color: #EFF3F2;
  display: flex;
  align-items: center;
  padding-left: 6.5px;
  border-radius: 8px 0px 0px 8px;
}

.up-video-play-bottom-video-open-scrolling-container {
  position: absolute;
  transform: translate(299px, 1px);
  width: 325px;
  height: 32px;
  font-size: 12.5px;
  background-color: #EFF3F2;
  display: flex;
  align-items: center;
  padding-left: 6.5px;
  border-radius: 8px 0px 0px 8px;
}

.up-video-play-bottom-video-open-scrolling-container2 {
  position: absolute;
  transform: translate(299px, 1px);
  width: 325px;
  height: 32px;
  font-size: 12.5px;
  background-color: rgba(77, 76, 76, 0.7);
  display: flex;
  align-items: center;
  padding-left: 6.5px;
  border-radius: 8px 0px 0px 8px;
}

.up-video-play-bottom-video-open-scrolling-container1 {
  position: absolute;
  transform: translate(299px, 1px);
  width: 325px;
  height: 32px;
  font-size: 12.5px;
  background-color: rgba(77, 76, 76, 0.7);
  display: flex;
  align-items: center;
  padding-left: 6.5px;
  border-radius: 8px 0px 0px 8px;
}

.send-scrolling-btn-close {
  transform: translate(195px);
  color: #999999;
  background-color: #E0E5E3;
  width: 62px;
  height: 32px;
  display: flex;
  justify-content: center;
  align-items: center;
  border-radius: 0px 8px 8px 0px;
  cursor: not-allowed; /* 显示不可用的光标 */
}

.send-scrolling-btn-close1 {
  transform: translate(285px);
  color: #999999;
  background-color: #E0E5E3;
  width: 62px;
  height: 32px;
  display: flex;
  justify-content: center;
  align-items: center;
  border-radius: 0px 8px 8px 0px;
  cursor: not-allowed; /* 显示不可用的光标 */
}

.send-scrolling-btn-open {
  transform: translate(242px);
  color: white;
  background-color: #0FA68E;
  width: 62px;
  height: 32px;
  display: flex;
  justify-content: center;
  align-items: center;
  user-select: none;
  border-radius: 0px 8px 8px 0px;
  cursor: pointer;
}

.send-scrolling-btn-open1 {
  transform: translate(332px);
  color: white;
  background-color: #0FA68E;
  width: 62px;
  height: 32px;
  display: flex;
  user-select: none;
  justify-content: center;
  align-items: center;
  border-radius: 0px 8px 8px 0px;
  cursor: pointer;
}

.danmaku-emoji-panel::-webkit-scrollbar {
  width: 6px;
}
.danmaku-emoji-panel::-webkit-scrollbar-track {
  background: transparent;
}
.danmaku-emoji-panel::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.25);
  border-radius: 3px;
}
.danmaku-emoji-panel::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.45);
}
.danmaku-emoji-panel {
  scrollbar-width: thin;
  scrollbar-color: rgba(255, 255, 255, 0.25) transparent;
}
.message-emoji-list {
  position: relative;
  display: flex;
  flex-direction: column;
  width: 320px;
  border: 1px solid #E0E5E3;
  border-radius: 8px;
  padding: 12px;
  background-color: #fff;
  z-index: 20;
  .emoji-title {
    flex-shrink: 0;
    padding: 0 2px 10px;
    border-bottom: 1px solid #EFF3F2;
    font-size: 13px;
    font-weight: 600;
    color: #1C2321;
  }
  .emoji-grid {
    display: grid;
    grid-template-columns: repeat(8, minmax(0, 1fr));
    gap: 3px;
    max-height: 224px;
    margin-top: 8px;
    overflow-y: auto;
    overscroll-behavior: contain;
    scrollbar-width: thin;
  }
  .comment-emoji-content {
    display: grid;
    place-items: center;
    min-width: 0;
    height: 32px;
    padding: 3px;
    border: 0;
    border-radius: 6px;
    background: transparent;
    cursor: pointer;
    img {
      width: 24px;
      height: 24px;
    }
  }
  .comment-emoji-content:hover {
    background-color: #E7F6F3;
    transition: all 0.3s ease;
  }
}
.player-tool-button.danmaku-emoji-trigger:hover {
  color: var(--brand-hover, #0C8572) !important;
  background: rgb(0 0 0 / 6%) !important;
}
.up-video-play-bottom-video-close-scrolling-input1:empty::before,
.up-video-play-bottom-video-close-scrolling-input:empty::before {
  content: attr(data-placeholder);
  color: #999;
  pointer-events: none;
}
.up-video-play-bottom-video-close-scrolling-input1,
.up-video-play-bottom-video-close-scrolling-input {
  outline: none;
  line-height: 30px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.up-video-play-bottom-video-close-open-scrolling-info {
  position: absolute;
  font-size: 11px;
  width: 70px;
  height: 30px;
  color: white;
  background-color: rgba(0, 0, 0);
  display: flex;
  justify-content: center;
  align-items: center;
  transform: translate(208px, -30px);
}

.up-video-play-bottom-video-close-scrolling-color {
  width: 15.5px;
  cursor: pointer;
  transform: translate(4px, 2px);
}

.up-video-play-bottom-video-close-scrolling-input {
  position: absolute;
  width: 211px;
  transform: translate(27px);
  font-size: 13px;
  border: none;
  background-color: #EFF3F2;
}

.up-video-play-bottom-video-close-scrolling-input:focus {
  outline: none;
}

.up-video-play-bottom-video-close-scrolling-input1 {
  position: absolute;
  width: 302px;
  transform: translate(27px);
  font-size: 13px;
  border: none;
  background-color: rgba(77, 76, 76, 0);
}

.up-video-play-bottom-video-close-scrolling-input1::placeholder {
  color: #a7a6a6;
}

.up-video-play-bottom-video-close-scrolling-input1:focus {
  color: white;
  outline: none;
}

.scrolling-regulation {
  color: #999999;
  text-decoration: none;
}

.scrolling-regulation1 {
  color: #a6a5a5;
  text-decoration: none;
}

.scrolling-regulation:hover {
  color: #0FA68E;
  transition: all 0.3s ease;
}

.scrolling-regulation1:hover {
  color: white;
  transition: all 0.3s ease;
}

.up-video-play-bottom-video-setting-scrolling-container {
  transform: translate(0px, -10.5px);
}

.up-video-play-bottom-video-setting-scrolling-info-container {
  width: 320px;
  height: 235px;
  position: absolute;
  transform: translate(117px, -257px);
  background-color: rgba(0, 0, 0, 0.8);
  user-select: none;
  transition: visibility 0.3s ease;
  font-size: 12px;
  visibility: hidden;
  color: #d0d0d0;
  z-index: 10;
}

.intoUpVideoPlayBottomVideoSettingScrollingInfoContainer{
  transform: translate(-50%, -257px) !important;
}

.up-video-play-bottom-video-setting-scrolling-container:hover
  .up-video-play-bottom-video-setting-scrolling-info-container {
  transition-delay: 0.3s;
  visibility: visible;
}

.roll-scrolling-img {
  position: absolute;
  width: 26.5px;
  height: 22.5px;
  transform: translate(20px, 34px);
  cursor: pointer;
}

.roll-scrolling-text {
  position: absolute;
  transform: translate(20px, 58px);
  cursor: pointer;
  font-size: 12.5px;
}

.scrollingRollHoverFlag {
  color: white;
}

.rollScrollingText {
  color: #0FA68E;
}

.fixed-scrolling-text {
  position: absolute;
  transform: translate(70px, 58px);
  cursor: pointer;
  font-size: 12.5px;
}

.fixed-scrolling-img {
  position: absolute;
  width: 26.5px;
  height: 22.5px;
  transform: translate(70px, 34px);
  cursor: pointer;
}

.scrollingFilexdHoverFlag {
  color: white;
}

.fixedScrollingText {
  color: #0FA68E;
}

.setting-scrolling-checkbox {
  position: absolute;
  transform: translate(20px, 88px);
  width: 13.5px;
  cursor: pointer;
}

.setting-scrolling-text {
  position: absolute;
  transform: translate(39px, 86px);
  font-size: 12px;
  color: white;
  cursor: pointer;
}

.checkBoxHoverFlag {
  color: #0FA68E;
}

.scrolling-slider-container {
  display: flex;
  position: absolute;
  flex-direction: column;
  color: white;
  transform: translate(20px, 100px);
}

.scrolling-slider-container div{
  margin-top: 12px;
}

.scrolling-display-slider {
  appearance: none;
  -webkit-appearance: none; /* Safari */
  position: absolute;
  transform: translate(10px, 3.5px);
  width: 170px;
  height: 6px;
  border-radius: 8px;
  background-color: #0FA68E;
}

.silder-pointer1 {
  position: absolute;
  transform: translate(15px, 6px);
  width: 5.5px;
  height: 5.5px;
  border-radius: 50%;
  background-color: white;
  cursor: pointer;
}

.silder-pointer2 {
  position: absolute;
  transform: translate(55px, 6px);
  width: 5.5px;
  height: 5.5px;
  border-radius: 50%;
  background-color: white;
  cursor: pointer;
}

.silder-pointer3 {
  position: absolute;
  transform: translate(95px, 6px);
  width: 5.5px;
  height: 5.5px;
  border-radius: 50%;
  background-color: white;
  cursor: pointer;
}

.silder-pointer4 {
  position: absolute;
  transform: translate(133px, 6px);
  width: 5.5px;
  height: 5.5px;
  border-radius: 50%;
  background-color: white;
  cursor: pointer;
}

.silder-pointer5 {
  position: absolute;
  transform: translate(173px, 6px);
  width: 5.5px;
  height: 5.5px;
  border-radius: 50%;
  background-color: white;
  cursor: pointer;
}

.scrollingDisplayAreaValue {
  background-color: #424242;
}

.scrollingDisplayAreaValue1 {
  background: linear-gradient(
    to right,
    #0FA68E 50px,
    /* 第一个颜色填充到 55px */ #424242 50px,
    /* 第二个颜色从 55px 开始 */ #424242 170px
  ); /* 第二个颜色填充到 170px */
}

.scrollingDisplayAreaValue2 {
  background: linear-gradient(
    to right,
    #0FA68E 90px,
    /* 第一个颜色填充到 55px */ #424242 90px,
    /* 第二个颜色从 55px 开始 */ #424242 170px
  ); /* 第二个颜色填充到 170px */
}

.scrollingDisplayAreaValue3 {
  background: linear-gradient(
    to right,
    #0FA68E 130px,
    /* 第一个颜色填充到 55px */ #424242 130px,
    /* 第二个颜色从 55px 开始 */ #424242 170px
  ); /* 第二个颜色填充到 170px */
}

.scrolling-display-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  appearance: none;
  width: 15px; /* 滑块圆点宽度 */
  height: 15px; /* 滑块圆点高度 */
  background: white; /* 滑块圆点颜色 */
  border-radius: 50%; /* 圆形 */
  cursor: pointer;
}

.up-video-play-bottom-video-open-scrolling-color-info-container {
  width: 170px;
  height: 190px;
  position: absolute;
  transform: translate(-85px, -252.5px);
  background-color: rgba(0, 0, 0, 0.8);
  user-select: none;
  visibility: hidden;
  transition: visibility 0.3s ease;
  font-size: 12px;
  padding: 10px 18px 10px 18px;
  color: #ffffff;
  z-index: 10;
}

.up-video-play-bottom-video-open-scrolling-color-info-container-font {
  display: flex;
  justify-content: center;
  margin-top: 8px;
}

.up-video-play-bottom-video-open-scrolling-color-info-container-font span {
  width: 80px;
  height: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #424242;
  border-radius: 2px;
  cursor: pointer;
}

.up-video-play-bottom-video-open-scrolling-color-info-container-font .ss:hover {
  background-color: #80807f;
  transition: all 0.3s ease;
}

.up-video-play-bottom-video-open-scrolling-color-info-container-pattern
  div
  .aa {
  width: 24.5px;
  height: 22px;
}

.scrolling-pattern-roll-container {
  position: absolute;
  color: #cecbcc;
  cursor: pointer;
  transform: translate(0px, 8px);
}

.scrolling-pattern-roll-container:hover {
  color: white;
  transition: all 0.3s ease;
}

.scrolling-pattern-top-container {
  position: absolute;
  color: #cecbcc;
  cursor: pointer;
  transform: translate(50px, 8px);
}

.scrolling-pattern-top-container:hover {
  color: white;
  transition: all 0.3s ease;
}

.scrolling-pattern-bottom-container {
  position: absolute;
  color: #cecbcc;
  cursor: pointer;
  transform: translate(100px, 8px);
}

.scrolling-pattern-bottom-container:hover {
  color: white;
  transition: all 0.3s ease;
}

.up-video-play-bottom-video-open-scrolling-color-info-container-pattern
  div
  .cc2 {
  color: #0FA68E;
}

/* 颜色选择器定位已交由 videoDetailLayout.scss 的颜色行规则统一排布 */
/* 颜色选择器：外框 32x32 白色边框，内部色块 22x22 */
.scrolling-color-picker .el-color-picker__trigger {
  box-sizing: border-box;
  width: 32px;
  height: 32px;
  padding: 4px;
  border: 1px solid #ffffff;
  border-radius: 4px;
}

.scrolling-color-picker .el-color-picker__color {
  box-sizing: border-box;
  width: 22px;
  height: 22px;
  border: none;
  border-radius: 2px;
}

/* 颜色选择器旁的彩色弹幕按钮，与选择器间隔 8px
   结构和颜色选择器一致：32x32 白色外框 + 4px 空隙 + 22x22 内盒（定位由颜色行规则接管） */
.scrolling-colorful-picker {
  position: relative;
  box-sizing: border-box;
  width: 32px;
  height: 32px;
  border: 1px solid #ffffff;
  border-radius: 4px;
  cursor: pointer;
  transition: border-color 0.2s ease;
}

.scrolling-colorful-picker::before {
  content: '';
  position: absolute;
  left: 4px;
  top: 4px;
  width: 22px;
  height: 22px;
  border-radius: 2px;
  background-image: linear-gradient(
    135deg,
    #ff5fa2 0%,
    #ffd166 25%,
    #4dd4e6 50%,
    #6aa8ff 72%,
    #b18cff 88%,
    #ff7ad9 100%
  );
}

.scrolling-colorful-picker-text {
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

.scrolling-colorful-picker:hover {
  border-color: #cccccc;
  transition: all 0.3s ease;
}

/* 选中态保持 1px 边框，只换颜色；
   写成双类选择器是为了在:hover 时也能压过上面的 hover 规则 */
.scrolling-colorful-picker.scrolling-colorful-picker-active {
  border-color: #0FA68E;
  transition: all 0.3s ease;
}

.up-video-play-bottom-video-open-scrolling-color-container:hover
  .up-video-play-bottom-video-open-scrolling-color-info-container {
  transition-delay: 0.3s;
  visibility: visible;
}

.predefineColorsHoverFlag {
  visibility: visible;
}

.inputContainerintoVideoAllDisplayIngFlag {
  position: absolute;
  width: 412px;
  transform: scale(1);
  left: 32%;
  top: 93.2%;
}

.settingScrollintovideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1);
  left: 29.5%;
  top: 93.9%;
}

.openOrCloseScrollingintovideoAllDisplayIngFlag {
  position: absolute;
  transform: scale(1);
  left: 27%;
  top: 93.8%;
}

.scrolling-container {
  position: relative;
  width: 100%;
  /* 弹幕层浮在视频之上，默认不拦截鼠标事件，否则双击视频无法触发全屏 */
  pointer-events: none;
}

.danmaku-overlay {
  position: absolute;
  inset: 0;
  z-index: 1;
  width: 100%;
  height: 100%;
  overflow: hidden;
  pointer-events: none;
}

.scrolling-boder {
  white-space: nowrap;
  display: flex;
  justify-content: center;
  margin-bottom: 5px;
  left: 100%;
  text-shadow: 1px 1px 0px rgba(0, 0, 0, 0.1); /* 设置阴影：水平偏移，垂直偏移，模糊度，颜色 */
}

.scrollingLocationTop {
  position: absolute;
  width: 100%;
  left: 0;
  text-align: center;
  z-index: -2;
}

.scrollingLocationRoll {
  position: absolute;
  z-index: -1;
}

.scrollingLocationBottom {
  position: absolute;
  width: 100%;
  left: 0;
  text-align: center;
  z-index: -2;
}

.scrollingLocationTop1 {
  position: absolute;
  width: 100vw;
  left: 0;
  text-align: center;
  z-index: -2;
}

.scrollingLocationRoll1 {
  top: 5px;
  position: absolute;
  z-index: -1;
}

.scrollingLocationBottom1 {
  width: 100vw;
  left: 0;
  text-align: center;
  position: absolute;
  z-index: -2;
}

@keyframes slideRight {
  from {
    transform: translateX(0px); /* 从下方进入 */
  }
  to {
    transform: translateX(-2350px); /* 到达目标位置 */
  }
}

@keyframes slideRight1 {
  from {
    transform: translateX(0px); /* 从下方进入 */
  }
  to {
    transform: translateX(-3100px); /* 到达目标位置 */
  }
}

.scrolling-list-container {
  position: relative;
  transform: translate(739px, -398px);
  z-index: -5;
  width: 348.5px;
  border-radius: 8px;
  border: 1px solid #EFF3F2;
}

.scrolling-list {
  width: 349px;
}

.scrolling-list-item {
  height: 330px;
  overflow: hidden;
}

.el-collapse-item__header {
  background-color: #EFF3F2 !important;
  border-radius: 7px !important;
  height: 42.5px !important;
  padding: 13px !important;
  border: none;
}

.el-collapse {
  border-top: none !important;
  border-bottom: none !important; /* 去掉整体组件的底部边框 */
}

.el-collapse-item__wrap {
  border-bottom: none !important; /* 去掉每个折叠项的底部边框 */
  border-top: none !important; /* 去掉每个折叠项的顶部边框 */
}

.el-collapse-item:last-child {
  margin-bottom: 0 !important; /* 确保最后一个折叠项没有底部 margin */
  border-top: 0 !important; /* 去掉最后一个折叠项的底部边框 */
}

.scrolling-list-title {
  position: absolute;
  font-size: 14.5px;
  transform: translate(17px, 12.5px);
  cursor: pointer;
}

.scrolling-list-img {
  position: absolute;
  width: 3px;
  height: 13.5px;
  transform: translate(94.5px, 18px);
  cursor: pointer;
}

.scrolling-list-item-top {
  height: 31px;
  color: #5D6764;
  font-size: 11.5px;
  line-height: 31px;
  margin-bottom: 10px;
}

.scrolling-list-item-bottom {
  font-size: 11.5px;
  height: 35px;
  margin-bottom: -11px;
  overflow: hidden;
  cursor: pointer;
}

.scrolling-list-item-bottom-container {
  transform: translate(0px, -6px);
  height: 315px;
  overflow-y: scroll;
}

.scrolling-list-item-bottom-container::-webkit-scrollbar {
  width: 5px; /* 滚动条的宽度 */
  border-radius: 30px; /* 滚动条滑块的圆角 */
}

.scrolling-list-item-bottom-container::-webkit-scrollbar-thumb {
  background: #bcbcbc; /* 滚动条的滑块 */
  height: 10px;
  border-radius: 10px;
}

.scrolling-list-item-content {
  margin-top: 3px;
  display: inline-block;
  color: black;
  margin-left: 21px;
  width: 160px;
  white-space: nowrap;
  text-overflow: ellipsis;
  -webkit-line-clamp: 1;
  line-clamp: 1;
  -webkit-box-orient: vertical; /* 垂直方向排列 */
  overflow: hidden;
  transform: translate(0px, -4px);
}

.scrolling-list-item-sendTime {
  display: flex;
  transform: translate(235px, -30px);
}

.scrolling-reocation {
  display: flex;
  justify-content: center;
  line-height: 16px;
  font-size: 11.5px;
  width: 50px;
  border-radius: 2px;
  user-select: none;
  height: 16px;
  transform: translate(235px, -29px);
  border: 1px solid #0FA68E;
  color: #0FA68E;
}

.scrolling-reocation:hover {
  background-color: #0FA68E;
  color: white;
  transition: all 0.3s ease;
}

.up-video-controls-container {
  display: flex;
  align-items: center;
  width: 700.5px;
  height: 55.5px;
  user-select: none;
  transform: translate(9.5px, 100px);
  border-bottom: 1px solid #E0E5E3;
}

.up-video-controls-img0 {
  position: absolute;
  left: 50%;
  top: 50%;
  width: 75px;
  height: 55px;
  margin: -80px 0 0 -37.5px;
  object-fit: contain;
  pointer-events: none;
  z-index: 3;
  animation: likeBurstPop .45s cubic-bezier(.34, 1.56, .64, 1) both;
}

.up-video-controls-img1 {
  width: 23px;
  height: 23px;
}

.up-video-controls-img3 {
  width: 23px;
  height: 23px;
}

.up-video-controls-img4 {
  height: 20px;
  width: 24px;
}

.up-video-controls-container .up-video-controls-span {
  color: #686b71;
  font-size: 12.5px;
  transition: none;
  cursor: pointer;
}

.up-video-controls-container .up-video-controls-span:hover {
  color: #0FA68E;
  transition: all 0.3s ease;
}

.video-share-container{
  position: absolute;
  top: 280px;
  right: 80px;
  z-index: 1000;
}

.up-video-controls-span1 {
  position: absolute;
  left: 36px;
  top: 21.5px;
}

.up-video-controls-span3 {
  position: absolute;
  left: 236px;
  top: 21.5px;
}

.up-video-controls-span4 {
  position: absolute;
  left: 336px;
  top: 21.5px;
}

/* 长按蓄力：脉冲式轻微缩放+左右摇摆，取代原来生硬的 ±1.5px 平移抖动 */
@keyframes likeVideoMove {
  0% {
    transform: scale(1) rotate(0deg);
  }
  25% {
    transform: scale(.94) rotate(-6deg);
  }
  50% {
    transform: scale(1.04) rotate(0deg);
  }
  75% {
    transform: scale(.94) rotate(6deg);
  }
  100% {
    transform: scale(1) rotate(0deg);
  }
}

.up-video-controls-icon-slot {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  flex: none;
}

/* 特效层（光环/爆裂图）锚定在 icon-slot 内，随图标居中，不再依赖整条控制栏的绝对坐标 */
.up-video-controls-div1,
.up-video-controls-div3 {
  position: absolute;
  width: 30px;
  height: 30px;
  left: 50%;
  top: 50%;
  margin: -15px 0 0 -15px;
  border-radius: 50%;
  box-sizing: border-box; /* round 动画的 1.5px 边框向内绘制，圆环不再向右下扩张 */
  pointer-events: none;
  z-index: 1;
}

@keyframes round {
  0% {
    border-radius: 50%;
    border: none; /* 初始没有边框 */
  }
  20% {
    border-radius: 50%;
    border-top: 1.5px solid rgba(60,192,166, 0.3); /* 先设置透明边框 */
  }
  40% {
    border-radius: 50%;
    border-top: 1.5px solid #0FA68E;
    border-right: 1.5px solid rgba(60,192,166, 0.3); /* 右边框透明 */
  }
  60% {
    border-radius: 50%;
    border-top: 1.5px solid #0FA68E;
    border-right: 1.5px solid #0FA68E;
    border-bottom: 1.5px solid rgba(60,192,166, 0.3); /* 底边框透明 */
  }
  80% {
    border-radius: 50%;
    border-top: 1.5px solid #0FA68E;
    border-right: 1.5px solid #0FA68E;
    border-bottom: 1.5px solid #0FA68E; /* 底边框透明 */
    border-left: 1.5px solid rgba(60,192,166, 0.3); /* 左边框透明 */
  }
  100% {
    border-radius: 50%;
    border: 1.5px solid #0FA68E;
  }
}

.dot {
  position: absolute;
  width: 4px; /* 小圆点大小 */
  height: 4px; /* 小圆点大小 */
  background-color: #0FA68E; /* 小圆点颜色 */
  border-radius: 50%; /* 圆形 */
  opacity: 0;
  visibility: hidden;
}

.dot:nth-child(1) {
  top: 86.67%; /* dot center (15,28) in 30px box */
  left: 43.33%;
  animation: dotMoveBottom 0.5s ease-in-out infinite;
  background-color: #ff4d6d;
}
.dot:nth-child(2) {
  top: 0%; /* dot center (15,2) */
  left: 43.33%;
  animation: dotMoveTop 0.5s ease-in-out infinite;
  background-color: #ff9f1c;
}
.dot:nth-child(3) {
  top: 16.67%; /* dot center (8,7) */
  left: 20%;
  animation: dotMoveTopLeft 0.5s ease-in-out infinite;
  background-color: #ffd60a;
}
.dot:nth-child(4) {
  top: 16.67%; /* dot center (22,7) */
  left: 66.67%;
  animation: dotMoveTopRight 0.5s ease-in-out infinite;
  background-color: #8ac926;
}
.dot:nth-child(5) {
  top: 43.33%; /* dot center (28,15) */
  left: 86.67%;
  animation: dotMoveRight 0.5s ease-in-out infinite;
  background-color: #2ec4b6;
}
.dot:nth-child(6) {
  top: 43.33%; /* dot center (2,15) */
  left: 0%;
  animation: dotMoveLeft 0.5s ease-in-out infinite;
  background-color: #00b4d8;
}
.dot:nth-child(7) {
  top: 70%; /* dot center (8,23) */
  left: 20%;
  animation: dotMoveBottomLeft 0.5s ease-in-out infinite;
  background-color: #3a86ff;
}
.dot:nth-child(8) {
  top: 70%; /* dot center (22,23) */
  left: 66.67%;
  animation: dotMoveBottomRight 0.5s ease-in-out infinite;
  background-color: #8338ec;
}
.dot:nth-child(9) {
  top: 73.33%; /* dot center (24,24) */
  left: 73.33%;
  animation: dotMoveRightBottom 0.5s ease-in-out infinite;
  background-color: #ff006e;
}
.dot:nth-child(10) {
  top: 13.33%; /* dot center (6,6) */
  left: 13.33%;
  animation: dotMoveLeftTop 0.5s ease-in-out infinite;
  background-color: #fb5607;
}
.dot:nth-child(11) {
  top: 73.33%; /* dot center (6,24) */
  left: 13.33%;
  animation: doMoveLeftBottom 0.5s ease-in-out infinite;
  background-color: #caffbf;
}
.dot:nth-child(12) {
  top: 13.33%; /* dot center (24,6) */
  left: 73.33%;
  animation: dotMoveRightTop 0.5s ease-in-out infinite;
  background-color: #b5179e;
}

@keyframes dotMoveBottom {
  25% {
    transform: translate(0px, 4px) scale(1.5);
    height: 5px;
    width: 3px;
  }
  50% {
    transform: translate(0px, 8px) scale(2);
    height: 6px;
    width: 2.5px;
  }
  75% {
    transform: translate(0px, 12px) scale(1.5);
    height: 5px;
    width: 3px;
  }
  100% {
    transform: translate(0px, 16px) scale(1);
    height: 4px;
    width: 2.5px;
  }
}

@keyframes dotMoveTop {
  25% {
    transform: translate(0px, -4px) scale(1.5);
    height: 5px;
    width: 3px;
  }
  50% {
    transform: translate(0px, -8px) scale(2);
    height: 6px;
    width: 2.5px;
  }
  75% {
    transform: translate(0px, -12px) scale(1.5);
    height: 5px;
    width: 3px;
  }
  100% {
    transform: translate(0px, -16px) scale(1);
    height: 4px;
    width: 2.5px;
  }
}

@keyframes dotMoveLeft {
  25% {
    transform: translate(-4px, 0px) scale(1.5);
    height: 3px;
    width: 5px;
  }
  50% {
    transform: translate(-8px, 0px) scale(2);
    height: 2.5px;
    width: 6px;
  }
  75% {
    transform: translate(-12px, 0px) scale(1.5);
    height: 3px;
    width: 5px;
  }
  100% {
    transform: translate(-16px, 0px) scale(1);
    height: 2.5px;
    width: 4px;
  }
}

@keyframes dotMoveRight {
  25% {
    transform: translate(4px, 0px) scale(1.5);
    height: 3px;
    width: 5px;
  }
  50% {
    transform: translate(8px, 0px) scale(2);
    height: 2.5px;
    width: 6px;
  }
  75% {
    transform: translate(12px, 0px) scale(1.5);
    height: 3px;
    width: 5px;
  }
  100% {
    transform: translate(16px, 0px) scale(1);
    height: 2.5px;
    width: 4px;
  }
}

@keyframes dotMoveRightTop {
  25% {
    transform: translate(4px, -4px) scale(1.5) rotate(-30deg);
    height: 3px;
    width: 5px;
  }
  50% {
    transform: translate(8px, -8px) scale(2) rotate(-30deg);
    height: 2.5px;
    width: 6px;
  }
  75% {
    transform: translate(12px, -12px) scale(1.5) rotate(-30deg);
    height: 3px;
    width: 5px;
  }
  100% {
    transform: translate(16px, -16px) scale(1) rotate(-30deg);
    height: 2.5px;
    width: 4px;
  }
}

@keyframes dotMoveLeftTop {
  25% {
    transform: translate(-4px, -4px) scale(1.5) rotate(45deg);
    height: 3px;
    width: 5px;
  }
  50% {
    transform: translate(-8px, -8px) scale(2) rotate(45deg);
    height: 2.5px;
    width: 6px;
  }
  75% {
    transform: translate(-12px, -12px) scale(1.5) rotate(45deg);
    height: 3px;
    width: 5px;
  }
  100% {
    transform: translate(-16px, -16px) scale(1) rotate(45deg);
    height: 2.5px;
    width: 4px;
  }
}

@keyframes dotMoveRightBottom {
  25% {
    transform: translate(4px, 4px) scale(1.5) rotate(45deg);
    height: 3px;
    width: 5px;
  }
  50% {
    transform: translate(8px, 8px) scale(2) rotate(45deg);
    height: 2.5px;
    width: 6px;
  }
  75% {
    transform: translate(12px, 12px) scale(1.5) rotate(45deg);
    height: 3px;
    width: 5px;
  }
  100% {
    transform: translate(16px, 16px) scale(1) rotate(45deg);
    height: 2.5px;
    width: 4px;
  }
}

@keyframes dotMoveBottomLeft {
  25% {
    transform: translate(-4px, 4px) scale(1.5) rotate(-45deg);
    height: 3px;
    width: 5px;
  }
  50% {
    transform: translate(-8px, 8px) scale(2) rotate(-45deg);
    height: 2.5px;
    width: 6px;
  }
  75% {
    transform: translate(-12px, 12px) scale(1.5) rotate(-45deg);
    height: 3px;
    width: 5px;
  }
  100% {
    transform: translate(-16px, 16px) scale(1) rotate(-45deg);
    height: 2.5px;
    width: 4px;
  }
}

@keyframes dotMoveTopRight {
  25% {
    transform: translate(4px, -4px) scale(1.5) rotate(-45deg);
    height: 3px;
    width: 5px;
  }
  50% {
    transform: translate(8px, -8px) scale(2) rotate(-45deg);
    height: 2.5px;
    width: 6px;
  }
  75% {
    transform: translate(12px, -12px) scale(1.5) rotate(-45deg);
    height: 3px;
    width: 5px;
  }
  100% {
    transform: translate(16px, -16px) scale(1) rotate(-45deg);
    height: 2.5px;
    width: 4px;
  }
}

@keyframes dotMoveTopLeft {
  25% {
    transform: translate(-4px, -4px) scale(1.5) rotate(60deg);
    height: 3px;
    width: 5px;
  }
  50% {
    transform: translate(-8px, -8px) scale(2) rotate(60deg);
    height: 2.5px;
    width: 6px;
  }
  75% {
    transform: translate(-12px, -12px) scale(1.5) rotate(60deg);
    height: 3px;
    width: 5px;
  }
  100% {
    transform: translate(-16px, -16px) scale(1) rotate(60deg);
    height: 2.5px;
    width: 4px;
  }
}

@keyframes dotMoveBottomRight {
  25% {
    transform: translate(4px, 4px) scale(1.5) rotate(60deg);
    height: 3px;
    width: 5px;
  }
  50% {
    transform: translate(8px, 8px) scale(2) rotate(60deg);
    height: 2.5px;
    width: 6px;
  }
  75% {
    transform: translate(12px, 12px) scale(1.5) rotate(60deg);
    height: 3px;
    width: 5px;
  }
  100% {
    transform: translate(16px, 16px) scale(1) rotate(60deg);
    height: 2.5px;
    width: 4px;
  }
}

@keyframes doMoveLeftBottom {
  25% {
    transform: translate(-4px, 4px) scale(1.5) rotate(-30deg);
    height: 3px;
    width: 5px;
  }
  50% {
    transform: translate(-8px, 8px) scale(2) rotate(-30deg);
    height: 2.5px;
    width: 6px;
  }
  75% {
    transform: translate(-12px, 12px) scale(1.5) rotate(-30deg);
    height: 3px;
    width: 5px;
  }
  100% {
    transform: translate(-16px, 16px) scale(1) rotate(-30deg);
    height: 2.5px;
    width: 4px;
  }
}

@keyframes becomeBigger {
  0% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.2) rotate(-15deg);
  }
  100% {
    transform: scale(1);
  }
}

.threeAnmationBefore {
  animation: likeVideoMove 0.4s ease-in-out infinite;
}

.threeAnmationAfter {
  animation: becomeBigger 0.5s linear forwards;
}

.dotDisplay2 {
  animation: round 2.5s linear infinite;
}

.dotDisplay .dot {
  opacity: 1;
  visibility: visible;
}

.key-info {
  position: absolute;
  width: 56px;
  height: 24px;
  padding: 3px 4px 3px 4px;
  border-radius: 2px;
  font-size: 12px;
  color: white;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: black;
  transform: translate(318px, 182px);
  z-index: 10;
}

.keyInfoAllDisplay {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
}

.audio-info {
  position: absolute;
  background-color: #dbd4d3;
  border-radius: 5px;
  width: 100px;
  height: 47px;
  font-size: 19px;
  color: black;
  display: flex;
  justify-content: center;
  align-items: center;
  transform: translate(300px, 174px);
}

.audio-info span {
  position: absolute;
  transform: translate(17px);
}

.audioInfoAllDisplay {
 position: absolute;
 left: 50%;
 top: 50%;
 transform: translate(-50%, -50%);
}

.audio-info .img1 {
  position: absolute;
  transform: translate(-26.5px);
  width: 26px;
  height: 27.5px;
}

.audio-info .img2 {
  position: absolute;
  transform: translate(-26.5px);
  width: 24px;
  height: 22.5px;
}

.userselect {
  user-select: none;
}

.likeVideoClickFlag {
  color: #0FA68E;
}

.videoCollectClickFlag {
  color: #0FA68E;
}

.videoShareClickFlag {
  color: #0FA68E;
}

.collect-dialog {
  margin-top: 50vh !important;
  transform: translate(-8px, -50%) !important;
  height: 427px;
}

.collect-dialog-title {
  width: 100px;
  font-size: 15.5px;
  transform: translate(148px, -17px);
  color: black;
}

.dialog-footer-input-container {
  width: 346px;
  height: 34.5px;
  transform: translate(20.5px, 245px);
  margin-bottom: -36px;
  border: 1px solid #8F9794;
  border-radius: 5px;
  cursor: pointer;
  line-height: 29.5px;
}

.dialog-footer-input-container1 {
  width: 346px;
  height: 34.5px;
  transform: translate(20.5px, 245px);
  margin-bottom: -36px;
  border: 1px solid #0FA68E;
  border-radius: 5px;
  cursor: pointer;
  line-height: 29.5px;
}

.dialog-footer-input-container:focus {
  border: 1px solid #0FA68E;
}

.dialog-footer-input-container:hover {
  border: 1px solid #0FA68E;
  transition: all 0.3s ease;
}

.dialog-footer-input-container img {
  width: 14px;
  height: 14px;
  transform: translate(-240px, 3.5px);
  margin-right: -230px;
}

.dialog-footer-input-container span {
  font-size: 12px;
  color: #5C6664;
}

.collect-list-container {
  width: 384.5px;
  height: 254px;
  transform: translate(20px, -18px);
  cursor: pointer;
  margin-bottom: -254px;
  overflow-x: hidden;
}

.collect-list-item {
  width: 342px;
  height: 20px;
  transform: translate(0px, 25px);
  margin-bottom: 27px;
}

.collect-list-item-img {
  transform: translate(-161px, 0.5px);
}

.collect-list-item-name {
  display: flex;
  font-size: 13.5px;
  transform: translate(43px, -23px);
}

.collect-unPublic{
  position: relative;
  left: 5px;
  top: -1px;
  color: #8D9794;
  font-size: 14px;
}

.collect-list-item:hover .collect-list-item-name {
  color: #0FA68E;
  transition: all 0.3s ease;
}

.collect-list-item-num {
  display: flex;
  font-size: 11.5px;
  color: #5D6764;
  transform: translate(322.5px, -41.5px);
}

.collect-list-container::-webkit-scrollbar {
  width: 5px;
}

.collect-list-container::-webkit-scrollbar-thumb {
  background-color: #8F9794;
  border-radius: 5px;
}

.dialog-footer-item {
  background-color: #E0E5E3;
  color: #8D9794;
  border-radius: 5px;
  width: 160px;
  height: 40px;
  font-size: 13.5px;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  transform: translate(114.5px, 299.5px);
}

.dialog-footer-item1 {
  background-color: #0FA68E;
  color: white;
  border-radius: 5px;
  width: 160px;
  height: 40px;
  font-size: 13.5px;
  display: flex;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  transform: translate(114.5px, 299.5px);
}

.dialog-footer-item1:hover {
  opacity: 0.9;
  transition: all 0.3s ease;
}

.dialog-footer-input {
  width: 240px;
  height: 31px;
  transform: translate(8px, -0.5px);
  border: none;
  font-size: 12.5px;
}

.dialog-footer-input:focus {
  outline: none;
}

.dialog-footer-input::-webkit-input-placeholder {
  font-size: 12px;
}

.dialog-footer-input-btn {
  display: inline-block;
  width: 89px;
  border-radius: 0px 5px 5px 0px;
  margin-left: 12px;
  font-size: 13.5px;
  background-color: #d9f1f9;
  height: 34.5px;
  color: #0FA68E;
  line-height: 34px;
  border-left: 1px solid #0FA68E;
}

.new-create-collect-info {
  position: absolute;
  color: white;
  background-color: rgb(255, 21, 0, 0.8);
  transform: translate(-20px, -80px);
  width: 120px;
  height: 36px;
  display: flex;
  justify-content: center;
  align-items: center;
  border-radius: 5px;
}

.addWaitWatch {
  position: absolute;
  width: 26px;
  height: 20px;
  user-select: none;
  cursor: pointer;
  transform: translate(683.5px, 64px);
  z-index: 100;
}

.addWaitWatch .wait-img {
  width: 3.5px;
  height: 16.5px;
  margin-left: 12px;
}

.addWaitWatch:hover .wait-watch-info {
  opacity: 1;
  visibility: visible;
  transition: all 0.3s ease;
}

.wait-watch-info {
  left: 50%;
  transform: translate(-50%);
  position: absolute;
  top: -70px;
  width: 120px;
  cursor: pointer;
  padding: 10px 0 10px 0;
  border-radius: 10px;
  background-color: white;
  box-shadow: 2px 1px 3px rgba(0, 0, 0, 0.06),
    /* 右下阴影 */ -2px -1px 3px rgba(0, 0, 0, 0.06),
    /* 左上阴影 */ 0 1px 2px rgba(0, 0, 0, 0.03); /* 下方阴影 */
  opacity: 0;
  overflow: hidden;
  visibility: hidden;
  transition: visibility 0.3s ease, opacity 0.3s ease;
}

.wait-watch-info span {
  height: 32px;
  display: flex;
  margin-right: -20px;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: black;
}

.wait-watch-info span:hover {
  background-color: #EFF3F2;
  transition: all 0.3s ease;
}

.wait-watch-info img {
  position: absolute;
  width: 20px;
  height: 19px;
  transform: translate(20px, 6.5px);
}

.waitWatchMsg {
  position: absolute;
  min-width: 108px;
  max-width: 220px;
  height: auto;
  padding: 8px 14px;
  font-size: 13px;
  font-weight: 500;
  line-height: 1.4;
  border-radius: 10px;
  left: 50%;
  top: -46px;
  transform: translateX(-50%);
  white-space: nowrap;
  background-color: rgba(28, 35, 33, 0.92);
  color: #fff;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 6px;
  box-shadow: 0 8px 20px rgba(28, 35, 33, 0.22);
  backdrop-filter: blur(6px);
  z-index: 2;
}

.scrolling-content-container {
  cursor: pointer;
  /* 仅文字可点击，保留点击复制弹幕的功能 */
  pointer-events: auto;
}

/* 彩色弹幕：8 段霓虹渐变过渡柔和不刺眼。
   渐变必须作用在文字 span 上而不是外层盒子——
   顶部/底部弹幕的外层宽度是 700px，渐变铺满整条就会把颜色拉得很稀，
   而滚动弹幕外层宽度就等于文字宽度，两种表现会不一致。 */
.scrolling-boder.scrollingColorful {
  color: transparent;
}

.scrolling-boder.scrollingColorful .scrolling-content-container {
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
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  color: transparent;
  text-shadow: none;
  font-weight: 700;
  /* 发光半径收到最小：1px 白色高光 + 3px 冷色辉光 + 暗色描边，
     半径越小边缘越锐利，越大越容易在深色画面上糊成雾。 */
  filter: drop-shadow(0 0 1px rgba(255, 255, 255, 0.6))
    drop-shadow(0 0 3px rgba(111,210,187, 0.3))
    drop-shadow(0 1px 1px rgba(0, 0, 0, 0.6));
}

.video-content-container {
  position: relative;
  font-size: 14px;
  height: auto;
  width: 100%;
  color: #1C2321;
  line-height: 24px;
  padding-bottom: 5px;
}

.video-content-container-switch {
  position: relative;
  padding-top: 8px;
  font-size: 12.5px;
  line-height: 18px;
  color: #5C6664;
  span {
    cursor: pointer;
  }
  span:hover {
    color: #0FA68E;
    transition: all 0.3s ease;
}
}

.videoContentFlag {
  height: 80px;
  overflow: hidden;
}

.video-tage-container {
  position: relative;
  width: 100%;
  padding-bottom: 14px;
  border-bottom: 1px solid #E0E5E3;
  span {
    margin-right: 15px;
    color: #5C6664;
    background: #EFF3F2;
    height: 28px;
    line-height: 28px;
    border-radius: 14px;
    font-size: 13px;
    padding: 0 12px;
    box-sizing: border-box;
    transition: all 0.3s;
    display: inline-flex;
    align-items: center;
    cursor: pointer;
  }
}

a {
  text-decoration: none;
  color: #0A8271;
}

a:hover {
  color: #0FA68E;
  transition: all 0.3s ease;
}

.videoPostion {
  position: absolute;
  top: 295px;
  left: 10px;
  width: 155px;
  height: 25px;
  font-size: 14px;
  padding: 10px;
  border-radius: 5px;
  display: flex;
  align-items: center;
  background-color: rgb(0, 0, 0, 0.5);
  color: white;
  user-select: none;
  img {
    position: absolute;
    width: 13px;
    height: 13px;
    top: 17.5px;
    left: 18px;
    cursor: pointer;
    transition: opacity 0.3s ease;
  }
  .img2 {
    opacity: 0;
  }

  .closePostionHoverFlag {
    opacity: 1;
    transition: opacity 0.3s ease;
  }

  span {
    margin-left: 32px;
  }
}

.closePostionFlagAllDisplay {
  left: 15px;
  top: 678px;
  transform: scale(1.05);
}

.video-waiting{
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  div{
    animation: bpx-animation-loading .94s steps(1) infinite;
    background: url(#) no-repeat;
    height: 184px;
    transform: scale(.5);
    width: 320px;
  }
}

.video-source-error{
  position: absolute;
  left: 50%;
  top: 50%;
  z-index: 20;
  transform: translate(-50%, -50%);
  padding: 10px 16px;
  border-radius: 8px;
  background: rgba(28, 35, 33, 0.82);
  color: #fff;
  font-size: 15px;
  line-height: 1.4;
  white-space: nowrap;
  pointer-events: none;
}

@keyframes bpx-animation-loading {
  0% {
    background-position: 0 0;
  } 
  6.25% {
    background-position: -320px 0;
  }
  12.5% {
      background-position: -640px 0;
  }
  18.75% {
      background-position: -960px 0;
  }
  25% {
      background-position: -1280px 0;
  }
  31.25% {
      background-position: -1600px 0;
  }
  37.5% {
      background-position: -1920px 0;
  }
  43.75% {
      background-position: -2240px 0;
  }
  50% {
      background-position: -2560px 0;
  }
  56.25% {
      background-position: -2880px 0;
  }
  62.5% {
      background-position: -3200px 0;
  }
  68.75% {
      background-position: -3520px 0;
  }
  75% {
      background-position: -3840px 0;
  }
  81.25% {
      background-position: -4160px 0;
  }
  87.5% {
      background-position: -4480px 0;
  }
  93.75% {
      background-position: 0 -184px;
  }
  100% {
      background-position: -320px -184px;
  }
}


</style>

<style>
/* 页头图标统一成正方形占位，任何比例的图都不会被拉变形。
   :not(.avatar1) 排除用户头像（.avatar1 img 用 100% 撑满 32.5px 圆形容器，
   被 18px !important 命中会把 head 头像压成 18×18）；
   :not(.profile-identity) 排除个人资料卡里的头像链接（48px，见 mainHeadLayout.scss）。 */
.video-page .v-header-ul li a:not(.avatar1):not(.profile-identity) img:not(.h-logo) {
  width: 18px !important;
  height: 18px !important;
  object-fit: contain;
}

/* 搜索框背景统一用 search.vue 自带的淡绿渐变底，与首页一致，不再单独覆盖 */

.video-page .video-body-container {
  padding: var(--gap-4) var(--page-pad) var(--gap-6);
}

/* 主栏 + 侧栏。行间距统一由 row-gap 给，
   原来各块靠 margin-bottom / translate 互相顶开。 */
/* 主栏单列：本页只有主栏（原先的侧栏规则对应的元素在模板里不存在）。 */
.video-page .video-body {
  display: grid;
  grid-template-columns: minmax(0, 1fr);
  column-gap: var(--gap-5);
  row-gap: var(--gap-4);
  align-items: start;
  width: 100%;
  max-width: var(--page-max);
  margin: 0 auto;
}

.video-page .video-body > * {
  min-width: 0;
}

/* ---------- 主栏（第 1 列） ---------- */
/* 标题、信息行、播放器、控制条、进度、简介、标签、评论 */
.video-page .up-videoTitle,
.video-page .up-video-infos-container,
.video-page .expand-icon-container,
.video-page .video-stage,
.video-page .video-content-container,
.video-page .video-content-container-switch,
.video-page .video-tage-container {
  grid-column: 1;
  transform: none;
}

.video-page .up-videoTitle {
  max-width: none;
  width: 100%;
}

/* 信息行原先 width:500px + absolute + translate(11px,20px)，
   标题一行放不下时会折行并压到标题上。改回正常流。 */
.video-page .up-video-infos-container {
  position: static;
  width: 100%;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0 6px;
  margin-top: 8px;
  color: var(--ink-3);
}

.video-page .up-video-infos-container img {
  transform: none;
}

.video-page .up-video-infos-container > span {
  font-size: 12.5px;
  margin-right: 8px;
}

/* 播放器 + 它的浮层（进度条 / 控制条 / 弹幕输入 / 稍后再看）共用的定位容器。
   这四块原先是 .video-body 的直接子元素，包含块是整页，
   视口一变就和播放器错位（实测弹幕输入条跑到播放器上方、文档宽溢出 300px）。 */
.video-page .video-stage {
  position: relative;
  width: 100%;
  z-index: var(--z-base);
}

/* 播放器：撑满主栏宽度，高度按 16:9 走，不再写死 700x419。
   原来写死 700px 宽，列宽一变就和容器错开（实测播放器 left=1173）。 */
.video-page .up-video-container {
  position: relative;
  width: 100%;
  height: auto;
  aspect-ratio: 16 / 9;
  transform: none;
  z-index: var(--z-base);
  border-radius: var(--radius-md);
  box-shadow: none;
  background: #000;
  overflow: hidden;
}

.video-page .up-user-video-player {
  width: 100%;
  height: 100%;
}

/* 浮层：相对 .video-stage 定位。
   原来四块各自 absolute + translate(x,y) 把它们摆到播放器上，
   现在改成 bottom/top 定位，播放器高度变化时浮层自动跟随。 */
.video-page .up-video-play-bottom-video-scrolling-container,
.video-page .up-video-controls-container,
.video-page .addWaitWatch,
.video-page .up-VideoProgress {
  position: absolute;
  transform: none;
  z-index: 3;
  left: 0;
  right: 0;
}

/* 弹幕输入条：贴着播放器上沿 */
.video-page .up-video-play-bottom-video-scrolling-container {
  top: 0;
  z-index: 4;
  width: 100%;
}

/* 控制条：贴着播放器下沿 */
.video-page .up-video-controls-container {
  bottom: 0;
  display: flex;
  align-items: center;
  width: 100%;
}

/* 进度条：紧贴控制条上方 */
.video-page .up-VideoProgress {
  bottom: 57px;
  width: 100%;
  height: 5px;
}

/* 稍后再看：控制条右侧 */
.video-page .addWaitWatch {
  z-index: 5;
  left: auto;
  right: 12px;
  bottom: 72px;
}

.video-page .video-content-container {
  width: 100%;
}

.video-page .video-tage-container {
  width: 100%;
}

/* 窄屏：侧栏落到主栏下方 */
/* 窄屏：单列（本来就是单列，断点只收紧留白） */
@media (max-width: 1100px) {
  .video-page .video-body {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
<!-- /video-layout-pass2 -->

<style>
/* 视频详情页产品化视觉层：只覆盖布局/视觉，不改播放器、弹幕、收藏、评论逻辑。 */
.video-page {
  min-height: 100vh;
  background:
    radial-gradient(circle at 12% 0, rgba(15, 166, 142, .12), transparent 30%),
    linear-gradient(180deg, #F7FBFA 0, #F4F7F6 320px, #F4F7F6 100%);
}

.video-page .video-head {
  height: var(--head-h);
  border-bottom: 1px solid rgba(224, 229, 227, .72);
  box-shadow: 0 8px 24px rgba(28, 35, 33, .05);
  backdrop-filter: saturate(140%) blur(8px);
}

.video-page .video-body-container {
  padding-top: 28px;
}

.video-page .video-body {
  max-width: var(--page-max);
  row-gap: 14px;
}

.video-page .up-videoTitle,
.video-page .up-video-infos-container,
.video-page .video-content-container,
.video-page .video-tage-container {
  box-sizing: border-box;
  background: rgba(255, 255, 255, .94);
  border: 1px solid rgba(224, 229, 227, .86);
  box-shadow: 0 12px 32px rgba(28, 35, 33, .06);
}

.video-page .up-videoTitle {
  padding: 22px 24px 6px;
  border-bottom: 0;
  border-radius: 18px 18px 0 0;
  color: #17211F;
  font-size: 24px;
  font-weight: 700;
  line-height: 34px;
  letter-spacing: .2px;
}

.video-page .up-video-infos-container {
  margin-top: -14px;
  padding: 8px 24px 18px;
  border-top: 0;
  border-radius: 0 0 18px 18px;
}

.video-page .expand-icon-container {
  justify-self: end;
  width: 28px;
  height: 28px;
  margin-top: -54px;
  margin-right: 18px;
  z-index: 2;
  background: rgba(239, 243, 242, .9);
}

.video-page .video-stage {
  margin-top: 8px;
}

.video-page .up-video-container {
  border: 1px solid rgba(28, 35, 33, .08);
  border-radius: 20px;
  box-shadow: 0 22px 60px rgba(12, 25, 22, .18);
}

.video-page .video-content-container {
  margin-top: 10px;
  padding: 20px 24px;
  border-radius: 18px 18px 0 0;
}

.video-page .video-content-container:empty::before {
  content: "作者暂未添加视频简介";
  color: var(--ink-3);
}

.video-page .video-content-container-switch {
  justify-self: start;
  margin-top: -10px;
  padding: 0 24px 10px;
  color: var(--brand);
}

.video-page .video-tage-container {
  margin-top: -14px;
  padding: 0 24px 18px;
  border-top: 0;
  border-radius: 0 0 18px 18px;
}

.video-page .video-tage-container span {
  margin-top: 10px;
  border: 1px solid transparent;
}

.video-page .video-tage-container span:hover {
  border-color: var(--brand-light-5);
  background: var(--brand-soft);
  color: var(--brand-hover);
  transition: all 0.3s ease;
}

.video-page .video-page-backtop {
  --el-backtop-bg-color: #fff;
  --el-backtop-hover-bg-color: var(--brand-soft);
  color: var(--brand);
  box-shadow: 0 12px 28px rgba(28, 35, 33, .12);
}

/* 详情页互动按钮统一：点赞、收藏、分享使用同一按钮盒子和图标尺寸。
   旧样式通过 inline margin + 绝对定位分别摆放，图标原始比例不同会显得高低不齐。 */
.video-page .up-video-controls-container {
  height: 64px;
  gap: 14px;
  padding: 0 12px;
  border-bottom-color: rgba(224, 229, 227, .82);
}

.video-page .up-VideoProgress {
  bottom: 66px;
}

.video-page .up-video-controls-container .up-video-controls-span {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  min-width: 92px;
  height: 40px;
  margin: 0 !important;
  padding: 0 12px;
  border-radius: 12px;
  color: var(--ink-2);
  font-size: 13px;
  line-height: 1;
  transition: color .2s ease, background-color .2s ease, transform .2s ease;
}

.video-page .up-video-controls-container .up-video-controls-span:hover {
  color: var(--brand);
  transform: translateY(-1px);
  transition: all 0.3s ease;
}

.video-page .up-video-controls-img1,
.video-page .up-video-controls-img3,
.video-page .up-video-controls-img4 {
  position: static;
  width: 24px;
  height: 24px;
  object-fit: contain;
  flex: none;
}

.video-page .up-video-controls-span1,
.video-page .up-video-controls-span3,
.video-page .up-video-controls-span4 {
  position: static;
  display: inline-flex;
  align-items: center;
  min-width: 20px;
  height: 24px;
  line-height: 24px;
  font-variant-numeric: tabular-nums;
}

.video-page .addWaitWatch .wait-img,
.video-page .wait-watch-info img {
  width: 22px;
  height: 22px;
  object-fit: contain;
}

@media (max-width: 768px) {
  .video-page .video-body-container {
    padding: 16px 12px 48px;
  }

  .video-page .up-videoTitle {
    padding: 16px 16px 4px;
    font-size: 20px;
    line-height: 28px;
  }

  .video-page .up-video-infos-container,
  .video-page .video-content-container,
  .video-page .video-tage-container {
    padding-left: 16px;
    padding-right: 16px;
  }

  .video-page .up-video-container {
    border-radius: 14px;
  }

  .video-page .up-video-play-bottom-video-scrolling-container {
    transform: none !important;
  }

  .video-page .up-video-controls-container {
    min-width: 0;
    overflow: visible;
  }

  .video-page .up-video-controls-container .up-video-controls-span {
    min-width: 74px;
    margin-left: 0 !important;
    padding: 0 8px;
  }

  .video-page .up-video-controls-container .up-video-controls-span:first-child {
    margin-left: 0 !important;
  }
}

@media (max-width: 520px) {
  .video-page .up-videoTitle {
    font-size: 18px;
    line-height: 25px;
  }

  .video-page .up-video-infos-container {
    gap: 6px;
  }

  .video-page .up-video-controls-container .up-video-controls-span {
    min-width: 52px;
    gap: 5px;
    margin-left: 0 !important;
    padding: 0 6px;
  }

  .video-page .up-video-controls-span1,
  .video-page .up-video-controls-span3,
  .video-page .up-video-controls-span4 {
    font-size: 12px;
  }
}

/* 播放区外的发送栏和互动栏进入正常文档流，避免盖住画面和播放控件。 */
.video-page .video-stage {
  display: flex;
  flex-direction: column;
  isolation: isolate;
}
.video-page .video-stage > .up-video-play-bottom-video-scrolling-container,
.video-page .video-stage > .up-video-controls-container {
  position: relative;
  inset: auto;
  transform: none;
  width: 100%;
  box-sizing: border-box;
  background: #fff;
  overflow: visible;
}
.video-page .video-stage > .up-video-play-bottom-video-scrolling-container {
  min-height: 54px;
  z-index: 6;
}
.video-page .video-stage > .up-video-play-bottom-video-scrolling-container > .up-video-play-bottom-video-close-scrolling-container,
.video-page .video-stage > .up-video-play-bottom-video-scrolling-container > .up-video-play-bottom-video-open-scrolling-container {
  left: 299px;
  right: 12px;
  transform: none;
  width: auto;
}
.video-page .video-stage > .up-video-play-bottom-video-scrolling-container .up-video-play-bottom-video-close-scrolling-input {
  width: calc(100% - 110px);
}
.video-page .video-stage > .up-video-play-bottom-video-scrolling-container .send-scrolling-btn-open,
.video-page .video-stage > .up-video-play-bottom-video-scrolling-container .send-scrolling-btn-close {
  position: absolute;
  right: 0;
  transform: none;
}
.video-page .video-stage > .up-video-play-bottom-video-scrolling-container .scrolling-regulation {
  display: none;
}
.video-page .video-stage > .up-video-controls-container {
  min-height: 64px;
  flex-wrap: wrap;
  height: auto;
  padding: 10px 12px;
  z-index: 5;
}
.video-page .video-stage > div[style*="height: 5px"] {
  display: none;
}
.video-page .video-stage > .addWaitWatch {
  position: static;
  inset: auto;
  transform: none;
}
.video-page .up-video-container .up-VideoProgress {
  bottom: 57px;
}
/* 分享弹窗：绝对定位锚在 video-stage，层级压过弹幕栏(6)/互动栏(5)，位置由布局层控制 */
.video-page .video-stage > .video-share-container {
  position: absolute;
  z-index: 100;
}
.video-page .video-detail-sidebar {
  display: grid;
  gap: 48px;
  align-content: start;
  min-width: 0;
}
.video-page .video-detail-sidebar .scrolling-list-container,
.video-page .video-detail-sidebar .autoPlayVideo2-container {
  position: relative;
  inset: auto;
  transform: none;
  z-index: auto;
  width: 100%;
}
.video-page .video-detail-sidebar .scrolling-list {
  width: 100%;
}
.video-page .video-detail-sidebar .scrolling-list-item {
  height: auto;
}
.video-page .video-detail-sidebar .scrolling-list-item-bottom-container {
  height: auto;
  max-height: 315px;
  overflow-y: auto;
}
.video-page .video-detail-sidebar .autoPlayVideo2-item {
  width: 100%;
}
.video-page .video-detail-sidebar .autoPlayVideo2-item-left video {
  z-index: 1;
}
.video-page .video-detail-sidebar .autoPlayVideo2-item-left .auto-play-video-item-wait-watch,
.video-page .video-detail-sidebar .autoPlayVideo2-videoTime {
  z-index: 2;
}
.video-page .video-description-empty { color: var(--ink-3); }
.video-page .up-videoTitle { white-space: normal; overflow-wrap: anywhere; }
.video-page .video-content-container.videoContentFlag { height: auto; max-height: 120px; overflow: hidden; }
.video-page .show-up-videoTitle-container { max-width: calc(100vw - 40px); }
.video-page .inline-emoji {
  width: 24px;
  height: 24px;
  display: inline-block;
  vertical-align: middle;
  object-fit: contain;
}
.video-page .time-span,
.video-page a[data-eit-userid] {
  color: var(--brand);
  cursor: pointer;
}
@media (min-width: 1200px) {
  .video-page .video-body { grid-template-columns: minmax(0, 1fr) 400px; }
  .video-page .video-detail-sidebar { grid-column: 2; grid-row: 2 / span 4; }
}
@media (max-width: 1199px) {
  .video-page .video-detail-sidebar { grid-column: 1; grid-row: auto; }
}
@media (max-width: 768px) {
  .video-page .video-stage > .up-video-play-bottom-video-scrolling-container {
    height: 94px;
    align-items: flex-start;
  }
  .video-page .video-stage > .up-video-play-bottom-video-scrolling-container .watch-num {
    top: 14px;
    left: 12px;
    transform: none;
  }
  .video-page .video-stage > .up-video-play-bottom-video-scrolling-container > .up-video-play-bottom-video-close-scrolling-container,
  .video-page .video-stage > .up-video-play-bottom-video-scrolling-container > .up-video-play-bottom-video-open-scrolling-container {
    position: absolute;
    left: 12px;
    right: 12px;
    top: 48px;
    transform: none;
    width: auto;
    max-width: none;
  }
  .video-page .video-stage > .up-video-play-bottom-video-scrolling-container .up-video-play-bottom-video-close-scrolling-input {
    width: calc(100% - 110px);
  }
  .video-page .video-stage > .up-video-play-bottom-video-scrolling-container .scrolling-regulation {
    display: none;
  }
  .video-page .video-stage > .up-video-play-bottom-video-scrolling-container .send-scrolling-btn-open,
  .video-page .video-stage > .up-video-play-bottom-video-scrolling-container .send-scrolling-btn-close {
    left: auto;
    right: 0;
    transform: none;
  }
  .video-page .video-stage > .up-video-controls-container { gap: 8px; }
}

/* 小屏白底底栏：#C0C0C0 灰图标对比度不足，统一加深。
   只作用于白底工具行（直接子级 img 与 .player-tool-button 按钮内 img），
   弹幕设置/颜色等深色浮层面板内的灰图标不受影响；
   灰色态 src 均以“灰.png”结尾，hover/选中切换成蓝/白图标后选择器自动失效 */
.video-page
  .video-stage
  > .up-video-play-bottom-video-scrolling-container
  > img[src$='灰.png'],
.video-page
  .video-stage
  > .up-video-play-bottom-video-scrolling-container
  .player-tool-button
  img[src$='灰.png'],
.video-page .video-stage > .up-video-controls-container img[src$='灰.png'],
.video-page .video-stage > .addWaitWatch img[src$='灰.png'] {
  filter: brightness(0.5);
}
.video-page
  .video-stage
  > .up-video-play-bottom-video-scrolling-container
  .player-tool-button:hover
  img[src$='灰.png'],
.video-page
  .video-stage
  > .up-video-controls-container
  .player-tool-button:hover
  img[src$='灰.png'] {
  filter: brightness(0.35);
  transition: all 0.3s ease;
}
</style>
