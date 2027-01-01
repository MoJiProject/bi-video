<template><div class="rich-content" v-html="safeContent"/></template>
<script setup>
import { computed } from 'vue';
import { highlightRichText } from '@/utils/searchHighlight';
const props = defineProps({
  content: { type: String, default: '' },
  highlightKeyword: { type: String, default: '' },
});
const safeContent = computed(() => highlightRichText(props.content, props.highlightKeyword));
</script>
<style scoped>
.rich-content { white-space: pre-wrap; overflow-wrap: anywhere; line-height: 1.7; }
.rich-content :deep(p), .rich-content :deep(div) { margin: 0; }
.rich-content :deep(a) { color: #0a8271; }
.rich-content :deep(.inline-emoji) { display: inline-block; width: 24px; height: 24px; vertical-align: middle; object-fit: contain; }
.rich-content :deep(.highlight) { color: #E06B33; }
</style>
