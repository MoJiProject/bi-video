import { sanitizeRichText } from './richText';

function createKeywordRegex(keyword) {
  const value = String(keyword || '').trim();
  if (!value) return null;
  const escaped = value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
  return new RegExp(`(${escaped})`, 'gi');
}

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, character => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;',
  })[character]);
}

export function highlightText(value, keyword) {
  const text = String(value ?? '');
  const regex = createKeywordRegex(keyword);
  if (!regex) return escapeHtml(text);

  return text.split(regex).map((part, index) => {
    const safePart = escapeHtml(part);
    return index % 2 === 1 ? `<span class="highlight">${safePart}</span>` : safePart;
  }).join('');
}

export function highlightRichText(value, keyword) {
  const safeContent = sanitizeRichText(value);
  const regex = createKeywordRegex(keyword);
  if (!regex) return safeContent;

  const root = document.createElement('div');
  root.innerHTML = safeContent;
  const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT);
  const textNodes = [];
  while (walker.nextNode()) textNodes.push(walker.currentNode);

  for (const textNode of textNodes) {
    const parts = textNode.textContent.split(regex);
    if (parts.length === 1) continue;

    const fragment = document.createDocumentFragment();
    parts.forEach((part, index) => {
      if (index % 2 === 1) {
        const span = document.createElement('span');
        span.className = 'highlight';
        span.textContent = part;
        fragment.append(span);
      } else {
        fragment.append(document.createTextNode(part));
      }
    });
    textNode.parentNode.replaceChild(fragment, textNode);
  }

  return root.innerHTML;
}
