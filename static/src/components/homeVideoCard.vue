<template>
  <article class="vcard content-action-surface"
    :class="{ 'is-selecting': selectionMode, 'is-selected': selectionMode && selected }"
    :role="selectionMode ? 'checkbox' : undefined" :tabindex="selectionMode ? 0 : undefined"
    :aria-checked="selectionMode ? selected : undefined"
    :aria-disabled="selectionMode ? selectionDisabled : undefined"
    :aria-label="selectionMode ? video.title : undefined"
    @click.capture="onSelectionClick" @keydown="onSelectionKeydown"
    @mouseenter="onEnter" @mouseleave="onLeave">
    <div class="vcard-cover" @click="open">
      <img
        v-show="!previewing"
        class="vcard-cover-img"
        :src="coverSrc"
        :alt="video.title"
        loading="lazy"
        @error="coverSrc = FALLBACK_COVER"
      />
      <video
        v-if="previewing && video.playUrl"
        class="vcard-cover-img"
        :src="video.playUrl"
        preload="none"
        muted
        loop
        playsinline
        disablePictureInPicture
        ref="previewEl"
      >      ></video>

      <div v-if="previewing && playing" class="hover-danmaku-overlay">
        <hoverDanmaku
          :list="danmakuList"
          :getCurrentTime="getDanmakuTime"
          :player="previewEl"
          :openFlag="true"
        />
      </div>

      <span class="vcard-duration">{{ durationText }}</span>
      <span v-if="selectionMode" class="video-selection-indicator"
        :class="{ 'is-selected': selected }" aria-hidden="true">
        <svg v-if="selected" viewBox="0 0 24 24"><path d="m5 12 4 4L19 6"/></svg>
      </span>

      <button
        v-if="!selectionMode"
        class="vcard-mark"
        :class="{ 'is-done': inWatchLater }"
        :disabled="marking"
        :title="inWatchLater ? '已加入稍后观看' : '加入稍后观看'"
        :aria-label="inWatchLater ? '移出稍后观看' : '加入稍后观看'"
        :aria-pressed="inWatchLater"
        @click.stop="toggleMark"
      >
        <svg viewBox="0 0 24 24" aria-hidden="true">
          <path v-if="inWatchLater" d="m6 12 4 4 8-8" />
          <template v-else>
            <circle cx="12" cy="12" r="8" />
            <path d="M12 7v5l3 2" />
          </template>
        </svg>
      </button>
    </div>

    <div class="vcard-body">
      <div class="vcard-heading content-card-actions">
        <h3 v-if="highlightText" class="vcard-title" :title="video.title">
          <a class="vcard-title-link" :href="videoUrl" target="_blank" rel="noopener noreferrer"
            v-html="highlightText(video.title)"></a>
        </h3>
        <h3 v-else class="vcard-title" :title="video.title">
          <a class="vcard-title-link" :href="videoUrl" target="_blank" rel="noopener noreferrer">{{ video.title }}</a>
        </h3>
        <div v-if="$slots.actions && !selectionMode" class="vcard-actions" @click.stop><slot name="actions"/></div>
      </div>
      <div class="vcard-meta">
        <UserHoverCard :user-id="Number(video.ownerId) || 0" :avatar="video.ownerAvatar || ''" :nickname="video.ownerNickname || ''" :avatar-size="20">
          <template #reference>
            <span class="vcard-author" @click.stop="openUser">
              <img
                class="vcard-avatar"
                :src="video.ownerAvatar || DEFAULT_AVATAR"
                alt=""
                @error="(e) => (e.target.src = DEFAULT_AVATAR)"
              />
              <span class="vcard-author-name">{{ video.ownerNickname }}</span>
            </span>
          </template>
        </UserHoverCard>
      </div>

      <div class="vcard-stats">
        <span class="vcard-stat" title="播放量">
          <svg viewBox="0 0 16 16" aria-hidden="true">
            <path d="M4 3v10l10-5Z" />
          </svg>
          {{ formatCount(video.playCount) }}
        </span>
        <span class="vcard-stat" title="弹幕数">
          <svg viewBox="0 0 16 16" aria-hidden="true">
            <path fill-rule="evenodd" d="M4 2h8a3 3 0 0 1 3 3v6a3 3 0 0 1-3 3H4a3 3 0 0 1-3-3V5a3 3 0 0 1 3-3Zm0 3v2h8V5H4Zm0 4v2h5V9H4Z" />
          </svg>
          {{ formatCount(video.danmakuCount) }}
        </span>
      </div>
    </div>
  </article>
</template>

<script setup>
import { computed, nextTick, onUnmounted, ref, watch } from "vue";
import hoverDanmaku from "@/utils/hoverDanmaku.vue";
import { useHoverDanmaku } from "@/composables/useHoverDanmaku";
import { useGlobalStore } from "../store/store";
import UserHoverCard from "./UserHoverCard.vue";
import { videoApi } from "../api/product";
import { ElMessage } from "element-plus";

const props = defineProps({
  video: { type: Object, required: true },
  selectionMode: { type: Boolean, default: false },
  selected: { type: Boolean, default: false },
  selectionDisabled: { type: Boolean, default: false },
  /** 可选的标题关键词高亮函数（搜索页传入），不传则原样渲染标题 */
  highlightText: { type: Function, default: null },
});
const emit = defineEmits(["select"]);

const store = useGlobalStore();
const danmaku = useHoverDanmaku();
const danmakuList = danmaku.list;
const danmakuPlayer = danmaku.player;
const getDanmakuTime = danmaku.getCurrentTime;
const loadDanmaku = danmaku.load;
const startDanmakuClock = danmaku.startClock;
const stopDanmakuClock = danmaku.stopClock;
const resetDanmaku = danmaku.reset;
const attachDanmaku = danmaku.attach;

const previewing = ref(false);
const playing = ref(false);
const previewEl = ref(null);
const coverSrc = ref(props.video.coverUrl || "/img/cover-fallback.png");
const videoUrl = computed(() => `/video?videoId=BV${props.video.id}`);
/** 待看清单状态本地维护：props 是只读的，操作成功后由自己更新 */
const inWatchLater = ref(!!props.video.watchLater);
const marking = ref(false);
let timer = null;

const DEFAULT_AVATAR = "/img/avatar-default.png";
const FALLBACK_COVER = "/img/cover-fallback.png";

watch(previewing, (val) => {
  if (val) {
    nextTick(() => {
      const el = previewEl.value;
      if (el) {
        try { el.currentTime = 0; } catch (e) {}
        attachDanmaku(el);
        startDanmakuClock();
        loadDanmaku(props.video.id);
        el.play().catch(() => {}).then(() => { startDanmakuClock(); playing.value = true; });
      }
    });
  } else {
    playing.value = false;
    stopDanmakuClock();
    resetDanmaku();
  }
});

const durationText = computed(() => {
  const total = props.video.durationSeconds || 0;
  const m = Math.floor(total / 60);
  const s = total % 60;
  const pad = (n) => String(n).padStart(2, "0");
  return `${pad(m)}:${pad(s)}`;
});

function formatCount(n) {
  const v = Number(n) || 0;
  if (v >= 100000000) return (v / 100000000).toFixed(1).replace(/\.0$/, "") + "亿";
  if (v >= 10000) return (v / 10000).toFixed(1).replace(/\.0$/, "") + "万";
  return String(v);
}

function open() {
  window.open(videoUrl.value, "_blank");
}

function openUser() {
  window.open("/home?userId=" + props.video.ownerId, "_blank");
}

function onSelectionClick(event) {
  if (!props.selectionMode) return;
  event.preventDefault();
  event.stopPropagation();
  if (!props.selectionDisabled) emit("select", !props.selected);
}

function onSelectionKeydown(event) {
  if (!props.selectionMode || event.target !== event.currentTarget || event.repeat) return;
  if (event.key === "Enter" || event.key === " ") onSelectionClick(event);
}

function onEnter() {
  if (props.selectionMode || !props.video.playUrl) return;
  clearTimeout(timer);
  timer = setTimeout(() => {
    if (!props.selectionMode) previewing.value = true;
  }, 400);
}

function onLeave() {
  clearTimeout(timer);
  playing.value = false;
  stopDanmakuClock();
  resetDanmaku();
  const el = previewEl.value;
  if (el) {
    try { el.pause(); } catch (e) {}
    try { el.currentTime = 0; } catch (e) {}
    el.removeAttribute("src");
    el.load();
  }
  previewing.value = false;
}

watch(() => props.selectionMode, selecting => { if (selecting) onLeave(); });
onUnmounted(onLeave);

async function toggleMark() {
  if (marking.value) return;
  if (store.userId === null) {
    store.loginDialogVisible = true;
    return;
  }
  const next = !inWatchLater.value;
  inWatchLater.value = next;
  marking.value = true;
  try {
    const state = await videoApi.watchLater(props.video.id);
    inWatchLater.value = state.watchLater;
  } catch (e) {
    inWatchLater.value = !next;
    ElMessage.error(e.message);
  } finally {
    marking.value = false;
  }
}
</script>

<style scoped>
.vcard {
  display: flex;
  flex-direction: column;
  gap: var(--gap-2);
  min-width: 0;
  padding: 8px;
  border: 1px solid transparent;
  border-radius: 18px;
  background: transparent;
  cursor: pointer;
  transition: transform .2s ease, background .2s ease, border-color .2s ease, box-shadow .2s ease;
}

.vcard:not(.is-selecting):hover {
  transform: translateY(-4px);
  border-color: rgba(224, 229, 227, .9);
  background: #fff;
  box-shadow: 0 16px 36px rgba(28, 35, 33, .08);
  transition: all 0.3s ease;
}

.vcard.is-selecting { transition: none; }
.vcard.is-selecting .vcard-cover-img, .vcard.is-selecting .vcard-title, .vcard.is-selecting .vcard-author-name { transition: none; }
.vcard.is-selected { border-color: var(--brand); box-shadow: 0 0 0 1px var(--brand); }
.vcard.is-selecting[aria-disabled="true"] { cursor: wait; }
.vcard.is-selecting:focus-visible { outline: 2px solid var(--brand); outline-offset: 3px; }

.vcard-cover {
  position: relative;
  aspect-ratio: 16 / 9;
  border-radius: 14px;
  overflow: hidden;
  background: var(--fill);
}

.vcard-cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform .28s ease;
}

.vcard:not(.is-selecting):hover .vcard-cover-img {
  transform: scale(1.035);
  transition: all 0.3s ease;
}

.vcard-duration {
  position: absolute;
  right: 8px;
  bottom: 8px;
  padding: 1px 6px;
  border-radius: 4px;
  background: rgba(0, 0, 0, .62);
  color: #fff;
  font-size: 12px;
  line-height: 18px;
  letter-spacing: .3px;
}

.vcard-mark {
  position: absolute;
  left: 8px;
  bottom: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  padding: 0;
  border: 1px solid rgba(255, 255, 255, .4);
  border-radius: 50%;
  background: rgba(16, 30, 27, .68);
  color: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, .2);
  backdrop-filter: blur(8px);
  opacity: 0;
  pointer-events: none;
  cursor: pointer;
  transition: opacity .2s ease, background .2s ease, transform .2s ease;
}

.vcard-mark svg {
  width: 20px;
  height: 20px;
  fill: none;
  stroke: currentColor;
  stroke-width: 2;
  stroke-linecap: round;
  stroke-linejoin: round;
}

.vcard-cover:hover .vcard-mark,
.vcard-mark:focus-visible {
  opacity: 1;
  pointer-events: auto;
  transition: all 0.3s ease;
}

@media (hover: none) {
  .vcard-mark {
    min-width: 36px;
    min-height: 36px;
  }
}

.vcard-mark:hover {
  background: rgba(16, 30, 27, .9);
  transform: translateY(-1px);
  transition: all 0.3s ease;
}

.vcard-mark.is-done {
  border-color: rgba(255, 255, 255, .4);
  background: rgba(240, 252, 248, .4);
  color: var(--brand-hover);
}

.vcard-mark.is-done:hover { background: rgba(240, 252, 248, .9); transition: all 0.3s ease; }
.vcard-mark:focus-visible { outline: 2px solid #fff; outline-offset: 3px; }
.vcard-mark:disabled { cursor: wait; }

@media (prefers-reduced-motion: reduce) {
  .vcard-mark { transition: none; }
  .vcard-mark:hover { transform: none; }
}

.vcard-body {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
  padding: 2px 2px 4px;
}

.vcard-heading { display: flex; align-items: flex-start; gap: 6px; min-width: 0; }
.vcard-actions { display: flex; flex: none; margin-top: -2px; }

.vcard-title {
  flex: 1;
  min-width: 0;
  margin: 0;
  font-size: 15px;
  font-weight: 500;
  line-height: 1.4;
  color: var(--ink);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  word-break: break-word !important;
  transition: color .2s ease;
}

.vcard-title-link {
  display: block;
  color: inherit;
}

.vcard:not(.is-selecting):hover .vcard-title {
  color: var(--brand);
  transition: all 0.3s ease;
}

/* 搜索页传入的 highlightText 会产出 <span class="highlight">，命中词上色 */
.vcard-title :deep(.highlight) {
  color: #E06B33;
}

.vcard-meta {
  display: flex;
  align-items: center;
  font-size: 12.5px;
  color: var(--ink-2);
  min-width: 0;
}

.vcard-author {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
  cursor: pointer;
}

.vcard-avatar {
  width: 20px;
  height: 20px;
  border-radius: 50%;
  object-fit: cover;
  background: var(--fill);
  flex: none;
}

.vcard-author-name {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  transition: color .2s ease;
}

.vcard:not(.is-selecting) .vcard-author:hover .vcard-author-name {
  color: var(--brand);
  transition: all 0.3s ease;
}

.vcard-stats {
  display: flex;
  align-items: center;
  gap: var(--gap-4);
  font-size: 12.5px;
  color: var(--ink-2);
  font-weight: 400;
  font-variant-numeric: tabular-nums;
}

.vcard-stat {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  line-height: 20px;
}

.vcard-stat svg {
  flex: none;
  width: 16px;
  height: 16px;
  fill: currentColor;
  opacity: .8;
}
  .user-hover { display: contents; }

.hover-danmaku-overlay {
  position: absolute;
  inset: 0;
  z-index: 20;
  pointer-events: none;
  overflow: hidden;
}
</style>