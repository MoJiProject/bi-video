<template>
  <div v-show="openFlag" class="hover-danmaku-wall">
    <span
      v-for="(item, i) in list"
      :key="item.id"
      class="hover-danmaku-item"
      :style="{
        top: `${(i % lanes) * (100 / lanes)}%`,
        fontSize: `${fontSize}px`,
        color: item.color || '#fff',
        animationDuration: `${duration}s`,
        animationDelay: `${-((i % 12) * 0.5)}s`,
      }"
      v-html="render(item.content)"
    ></span>
  </div>
</template>

<script setup>
import { sanitizeRichText } from './richText';

defineProps({
  list: { type: Array, default: () => [] },
  openFlag: { type: Boolean, default: true },
  player: { type: Object, default: null },
  getCurrentTime: { type: Function, default: () => 0 },
});

const lanes = 6;
const fontSize = 10;
const duration = 9;

function render(content) {
  return sanitizeRichText(content || '');
}
</script>

<style scoped>
.hover-danmaku-wall {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
  z-index: 20;
}
.hover-danmaku-item {
  position: absolute;
  left: 100%;
  white-space: nowrap;
  font-weight: 500;
  text-shadow: 1px 1px 0 rgba(0, 0, 0, 0.35);
  animation-name: hoverDanmakuMove;
  animation-timing-function: linear;
  animation-iteration-count: infinite;
  will-change: left;
}
@keyframes hoverDanmakuMove {
  from {
    left: 100%;
  }
  to {
    left: -100%;
  }
}
</style>
