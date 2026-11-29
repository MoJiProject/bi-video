import { ref, onBeforeUnmount } from 'vue';
import { danmakuApi } from '@/api/product';

function mapDanmaku(row, index) {
  return {
    ...row,
    mine: String(row.userId) === String(row.userId),
    videoTime: row.videoTimeMs / 1000,
    location: row.mode + 1,
    size: row.fontSize,
    colorful: row.colorful ? 1 : 0,
    top: (row.mode === 2 ? 6 + index % 6 : row.mode === 1 ? index % 6 : index % 12) / 12 * 100,
    allDisplayTop: (row.mode === 2 ? 13 + index % 13 : row.mode === 1 ? index % 13 : index % 26) / 26 * 100,
    sendTime: (row.createdAt || '').replace('T', ' '),
  };
}

const cache = new Map();

export function useHoverDanmaku() {
  const list = ref([]);
  const currentTime = ref(0);
  const player = ref(null);
  const loading = ref(false);
  let rafId = null;
  let loadedId = null;

  async function load(videoId) {
    if (!videoId) return;
    if (loadedId === videoId) return;
    if (cache.has(videoId)) {
      list.value = cache.get(videoId);
      loadedId = videoId;
      return;
    }
    loading.value = true;
    try {
      const snapshot = await danmakuApi.snapshot(videoId, 2000);
      const mapped = (snapshot.records || []).map(mapDanmaku);
      cache.set(videoId, mapped);
      if (loadedId === null || loadedId === videoId) {
        list.value = mapped;
        loadedId = videoId;
      }
    } catch (e) {
      // ignore
    } finally {
      loading.value = false;
    }
  }

  function attach(el) {
    player.value = el || null;
  }

  function getCurrentTime() {
    return currentTime.value;
  }

  function startClock() {
    stopClock();
    const tick = () => {
      if (player.value) currentTime.value = player.value.currentTime || 0;
      rafId = requestAnimationFrame(tick);
    };
    tick();
  }

  function stopClock() {
    if (rafId) {
      cancelAnimationFrame(rafId);
      rafId = null;
    }
  }

  function reset() {
    stopClock();
    currentTime.value = 0;
    list.value = [];
    loadedId = null;
  }

  onBeforeUnmount(() => stopClock());

  return { list, currentTime, player, loading, load, attach, getCurrentTime, startClock, stopClock, reset };
}
