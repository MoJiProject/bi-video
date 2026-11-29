<template>
  <div ref="root" v-show="openFlag" class="hover-danmaku">
    <div
      v-for="item in visible"
      :key="item.id"
      class="hd-item"
      :style="styleFor(item)"
      v-html="render(item.content)"
    ></div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue';
import { sanitizeRichText } from './richText';

const props = defineProps({
  list: { type: Array, default: () => [] },
  player: { type: Object, default: null },
  openFlag: { type: Boolean, default: true },
  getCurrentTime: { type: Function, default: null },
});

const root = ref(null);
const width = ref(0);
const height = ref(0);
const now = ref(0);
const DURATION = 6;
const LANES = 6;
const FONT = 14;
let raf = null;
let ro = null;
const start = (typeof performance !== 'undefined' ? performance.now() : Date.now());

function measure() {
  const el = root.value;
  if (!el) return;
  const r = el.getBoundingClientRect();
  if (r.width > 0) width.value = r.width;
  if (r.height > 0) height.value = r.height;
}

function tick() {
  const p = props.player;
  if (typeof props.getCurrentTime === 'function') {
    now.value = props.getCurrentTime() || 0;
  } else if (p && !p.paused && p.currentTime > 0) {
    now.value = p.currentTime;
  } else {
    now.value = ((typeof performance !== 'undefined' ? performance.now() : Date.now()) - start) / 1000;
  }
  raf = requestAnimationFrame(tick);
}

onMounted(() => {
  measure();
  if (typeof ResizeObserver !== 'undefined') {
    ro = new ResizeObserver(measure);
    if (root.value) ro.observe(root.value);
  }
  window.addEventListener('resize', measure);
  tick();
});

onBeforeUnmount(() => {
  if (raf) cancelAnimationFrame(raf);
  if (ro) ro.disconnect();
  window.removeEventListener('resize', measure);
});

const visible = computed(() => {
  const win = DURATION * 2 + 2;
  const result = [];
  props.list.forEach((it) => {
    const t = Number(it.videoTime || 0);
    if (t <= now.value + win && t >= now.value - win) {
      result.push({ ...it, _lane: result.length });
    }
  });
  return result;
});

function render(content) {
  return sanitizeRichText(content || '');
}

function styleFor(item) {
  const w = width.value || 200;
  const h = height.value || 120;
  const t = Number(item.videoTime || 0);
  const lane = (item._lane || 0) % LANES;
  const base = {
    fontSize: FONT + 'px',
    color: item.color || '#fff',
    opacity: 0.9,
    textShadow: '1px 1px 0 rgba(0,0,0,.35)',
  };
  if (item.location === 2 || item.location === 3) {
    if (t > now.value || t + 5 < now.value) return { ...base, display: 'none' };
    return {
      ...base,
      left: '0',
      top: (item.location === 2 ? h * 0.25 : h * 0.65) + 'px',
      width: '100%',
      textAlign: 'center',
      transform: 'none',
    };
  }
  const progress = Math.min(Math.max((now.value - t) / DURATION, 0), 1);
  const distance = w * progress;
  return {
    ...base,
    left: '100%',
    top: (lane * h) / LANES + 'px',
    transform: `translateX(calc(-${distance}px - ${progress * 100}%))`,
    whiteSpace: 'nowrap',
  };
}
</script>

<style scoped>
.hover-danmaku {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
  z-index: 20;
}
.hd-item {
  position: absolute;
  white-space: nowrap;
  font-weight: 500;
  will-change: transform;
}
</style>
