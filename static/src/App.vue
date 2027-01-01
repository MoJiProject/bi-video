<template>
  <router-view class="router-view"/>
  <el-backtop v-if="showGlobalBacktop" :right="24" />
  <component v-if="$offlinePreview" :is="'OfflinePreviewToolbar'"/>
  <GlobalMentionHoverCard />
</template>

<script>
import { watch } from 'vue'
import { useRoute } from 'vue-router'
import { useGlobalStore } from './store/store'
import { applyPageBackground } from './utils/pageBackground'
import GlobalMentionHoverCard from "./components/GlobalMentionHoverCard.vue";

const pagesWithOwnBacktop = new Set(['index', 'home', 'search', 'dynamicDetail', 'video']);

export default {
  name: 'App',
  components: { GlobalMentionHoverCard },
  setup() {
    const store = useGlobalStore()
    const route = useRoute()
    watch(
      () => [store.userInformation?.pageBackgroundAddress, store.userInformation?.pageBackgroundUrl, route.path],
      () => applyPageBackground(store.userInformation),
      { immediate: true },
    )
  },
  computed: {
    showGlobalBacktop() {
      return !pagesWithOwnBacktop.has(this.$route.name);
    },
  },
}
</script>
