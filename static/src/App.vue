<template>
  <router-view class="router-view"/>
  <el-backtop v-if="showGlobalBacktop" :right="24" />
  <component v-if="$offlinePreview" :is="'OfflinePreviewToolbar'"/>
  <GlobalMentionHoverCard />
</template>

<script>
import GlobalMentionHoverCard from "./components/GlobalMentionHoverCard.vue";

const pagesWithOwnBacktop = new Set(['index', 'home', 'search', 'dynamicDetail', 'video']);

export default {
  name: 'App',
  components: { GlobalMentionHoverCard },
  computed: {
    showGlobalBacktop() {
      return !pagesWithOwnBacktop.has(this.$route.name);
    },
  },
}
</script>
