package com.example.project_readeck.ui

import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.project_readeck.data.Annotation

@Composable
fun ReadableContentView(
    htmlContent: String,
    fontSize: Float,
    lineHeight: Float,
    fontFamily: String,
    theme: String,
    annotations: List<Annotation> = emptyList(),
    onProgressChanged: (Float) -> Unit,
    onScrollDirectionChanged: (Boolean) -> Unit = {},
    onSelectionChanged: (text: String, startSelector: String, startOffset: Int, endSelector: String, endOffset: Int) -> Unit = { _, _, _, _, _ -> },
    onSelectionCleared: () -> Unit = {},
    onHighlightRequested: () -> Unit = {},
    scrollToFirstHighlight: Boolean = false,
    scrollToAnnotationId: String? = null,
    onScrollToAnnotationHandled: () -> Unit = {},
    topContentPadding: Int = 100,
    modifier: Modifier = Modifier
) {
    val reloadKey = remember { mutableStateOf("") }
    val pageReady = remember { mutableStateOf(false) }
    val annotationsKey = remember { mutableStateOf("") }
    val currentAnnotations = remember { mutableStateOf<List<Annotation>>(emptyList()) }
    val lastScrolledAnnotationId = remember { mutableStateOf<String?>(null) }

    // Stable refs so the single JavascriptInterface instance always calls the latest lambdas.
    val onScrollDirectionRef = remember { mutableStateOf(onScrollDirectionChanged) }
    onScrollDirectionRef.value = onScrollDirectionChanged
    val onSelectionChangedRef = remember { mutableStateOf(onSelectionChanged) }
    val onSelectionClearedRef  = remember { mutableStateOf(onSelectionCleared) }
    val onHighlightRequestedRef = remember { mutableStateOf(onHighlightRequested) }
    onSelectionChangedRef.value  = onSelectionChanged
    onSelectionClearedRef.value  = onSelectionCleared
    onHighlightRequestedRef.value = onHighlightRequested

    AndroidView(
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                val fontScale = ctx.resources.configuration.fontScale
                settings.textZoom = (fontScale * 100).toInt()
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: android.webkit.WebResourceRequest): Boolean {
                        val url = request.url.toString()
                        // Let localhost (our article) load normally
                        if (url.startsWith("http://localhost/") || url.startsWith("about:")) return false
                        // Open all other links in the system browser
                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                        view.context.startActivity(intent)
                        return true
                    }

                    override fun onPageFinished(view: WebView, url: String) {
                        pageReady.value = true
                        val anns = currentAnnotations.value
                        if (anns.isNotEmpty()) applyHighlightsToWebView(view, anns, scrollToFirstHighlight)
                    }
                }
                addJavascriptInterface(
                    ScrollProgressInterface(
                        onProgress = { onProgressChanged(it) },
                        onDirection = { onScrollDirectionRef.value(it) }
                    ),
                    "Android"
                )
                addJavascriptInterface(
                    SelectionInterface(
                        onChanged   = { t, ss, so, es, eo -> onSelectionChangedRef.value(t, ss, so, es, eo) },
                        onCleared   = { onSelectionClearedRef.value() },
                        onHighlight = { onHighlightRequestedRef.value() }
                    ),
                    "HighlightBridge"
                )
            }
        },
        update = { webView ->
            currentAnnotations.value = annotations
            val newKey = "$htmlContent|$theme|$fontFamily"
            val newAnnotationsKey = annotations.joinToString(",") { it.id }

            if (reloadKey.value != newKey) {
                reloadKey.value = newKey
                annotationsKey.value = ""
                pageReady.value = false
                // Set native background before loading to prevent white flash
                webView.setBackgroundColor(when (theme) {
                    "dark"  -> android.graphics.Color.parseColor("#0f172a")
                    "sepia" -> android.graphics.Color.parseColor("#fbf0d9")
                    else    -> android.graphics.Color.WHITE
                })
                webView.loadDataWithBaseURL(
                    "http://localhost/",
                    buildStyledHtml(htmlContent, fontSize, lineHeight, fontFamily, theme, topContentPadding),
                    "text/html", "UTF-8", null
                )
            } else if (pageReady.value) {
                webView.evaluateJavascript(
                    "document.documentElement.style.setProperty('--fs','${fontSize}px');" +
                    "document.documentElement.style.setProperty('--lh','$lineHeight');",
                    null
                )
                if (annotationsKey.value != newAnnotationsKey) {
                    annotationsKey.value = newAnnotationsKey
                    applyHighlightsToWebView(webView, annotations, scrollToFirstHighlight)
                }
                // Scroll to a specific highlight by id
                if (scrollToAnnotationId != null && scrollToAnnotationId != lastScrolledAnnotationId.value && pageReady.value) {
                    lastScrolledAnnotationId.value = scrollToAnnotationId
                    webView.evaluateJavascript("scrollToHighlight('${scrollToAnnotationId}')", null)
                    onScrollToAnnotationHandled()
                }
            }
        },
        onRelease = { it.destroy() },
        modifier = modifier
    )

    DisposableEffect(Unit) { onDispose { } }
}

private fun applyHighlightsToWebView(webView: WebView, annotations: List<Annotation>, scrollToFirst: Boolean = false) {
    if (annotations.isEmpty()) return
    val jsonList = annotations
        .filter { !it.startSelector.isNullOrEmpty() && !it.endSelector.isNullOrEmpty() && it.endOffset > it.startOffset }
        .joinToString(",", "[", "]") {
            """{"id":"${it.id}","ss":"${it.startSelector}","so":${it.startOffset},"es":"${it.endSelector}","eo":${it.endOffset}}"""
        }
    val base64 = Base64.encodeToString(jsonList.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    val scrollJs = if (scrollToFirst) ";scrollToFirstHighlight();" else ""
    webView.evaluateJavascript("applyHighlightsBase64('$base64')$scrollJs", null)
}

private class ScrollProgressInterface(
    private val onProgress: (Float) -> Unit,
    private val onDirection: (Boolean) -> Unit
) {
    @JavascriptInterface
    fun onScrollProgress(progress: Float) { onProgress(progress) }

    @JavascriptInterface
    fun onScrollDirection(isDown: Boolean) { onDirection(isDown) }
}

private class SelectionInterface(
    private val onChanged:   (String, String, Int, String, Int) -> Unit,
    private val onCleared:   () -> Unit,
    private val onHighlight: () -> Unit
) {
    @JavascriptInterface
    fun onSelectionChanged(text: String, startSelector: String, startOffset: Int, endSelector: String, endOffset: Int) {
        onChanged(text, startSelector, startOffset, endSelector, endOffset)
    }

    @JavascriptInterface
    fun onSelectionCleared() { onCleared() }

    @JavascriptInterface
    fun requestHighlight() { onHighlight() }
}

fun buildStyledHtml(
    content: String,
    fontSize: Float,
    lineHeight: Float,
    fontFamily: String,
    theme: String,
    topContentPadding: Int = 100
): String {
    val bgColor = when (theme) {
        "sepia" -> "#fbf0d9"
        "dark"  -> "#0f172a"
        else    -> "#ffffff"
    }
    val textColor = when (theme) {
        "sepia" -> "#3d2b1f"
        "dark"  -> "#e2e8f0"
        else    -> "#1e293b"
    }
    val mutedColor = when (theme) {
        "sepia" -> "#7a5c3e"
        "dark"  -> "#94a3b8"
        else    -> "#475569"
    }
    val codeBg      = if (theme == "dark") "rgba(255,255,255,0.08)" else "rgba(0,0,0,0.06)"
    val hrColor     = if (theme == "dark") "rgba(255,255,255,0.1)"  else "rgba(0,0,0,0.1)"
    val highlightBg = when (theme) {
        "dark"  -> "rgba(255,220,0,0.25)"
        "sepia" -> "rgba(180,120,0,0.30)"
        else    -> "rgba(255,210,0,0.50)"
    }
    val bodyFont = if (fontFamily == "sans") {
        "-apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif"
    } else {
        "'Lora', Georgia, 'Times New Roman', serif"
    }
    val googleFonts = if (fontFamily == "serif") {
        "<link href='https://fonts.googleapis.com/css2?family=Lora:ital,wght@0,400;0,700;1,400&display=swap' rel='stylesheet'>"
    } else ""

    return """<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=3.0">
$googleFonts
<style>
:root { --fs: ${fontSize}px; --lh: $lineHeight; --primary: #1152d4; }
* { box-sizing: border-box; margin: 0; padding: 0; }
html { font-size: var(--fs); line-height: var(--lh); }
body {
  font-family: $bodyFont;
  color: $textColor;
  background-color: $bgColor;
  padding: ${topContentPadding}px 0 160px 0;
  -webkit-text-size-adjust: none;
  word-break: break-word;
  overflow-wrap: break-word;
}
p  { margin: 1.35em 0; }
h1 { font-size: 1.75em; font-weight: 700; line-height: 1.2;  margin: 1.4em 0 0.5em; }
h2 { font-size: 1.35em; font-weight: 700; line-height: 1.25; margin: 1.3em 0 0.4em; }
h3 { font-size: 1.1em;  font-weight: 600; line-height: 1.3;  margin: 1.1em 0 0.35em; }
a  { color: var(--primary); text-decoration: none; }
blockquote {
  border-left: 4px solid var(--primary);
  padding: 0.4em 0 0.4em 1.25em;
  margin: 1.75em 0;
  font-style: italic;
  font-size: 1.15em;
  color: $mutedColor;
}
img { max-width: 100%; height: auto; border-radius: 12px; margin: 1em 0; display: block; }
pre { background: $codeBg; padding: 1em; border-radius: 8px; overflow-x: auto; font-size: 0.85em; margin: 1em 0; }
code { font-family: 'Courier New', monospace; background: $codeBg; padding: 0.15em 0.4em; border-radius: 4px; font-size: 0.88em; }
pre code { background: none; padding: 0; }
mark { background-color: rgba(17,82,212,0.15); color: var(--primary); padding: 0 3px; border-radius: 3px; font-style: italic; }
mark.readeck-highlight { background-color: $highlightBg; color: inherit; font-style: inherit; padding: 0 1px; border-radius: 2px; }
ul, ol { padding-left: 1.5em; margin: 1em 0; }
li { margin: 0.3em 0; }
figure { margin: 1.2em 0; }
figcaption { font-size: 0.85em; color: $mutedColor; text-align: center; margin-top: 0.5em; }
hr { border: none; border-top: 1px solid $hrColor; margin: 2em 0; }
table { width: 100%; border-collapse: collapse; margin: 1em 0; font-size: 0.9em; }
th, td { padding: 0.6em 0.8em; border: 1px solid $hrColor; text-align: left; }
th { font-weight: 600; background: $codeBg; }

</style>
<script>
// ── Scroll progress + direction ───────────────────────────────────────────────
var _lastScrollY = 0;
var _scrollDir = false;
window.addEventListener('scroll', function() {
  var s = window.scrollY || document.documentElement.scrollTop;
  var h = document.documentElement.scrollHeight - window.innerHeight;
  if (window.Android) Android.onScrollProgress(h > 0 ? Math.min(1, Math.max(0, s/h)) : 0);
  var delta = s - _lastScrollY;
  if (Math.abs(delta) > 8) {
    var dir = delta > 0;
    if (dir !== _scrollDir) {
      _scrollDir = dir;
      if (window.Android) Android.onScrollDirection(dir);
    }
    _lastScrollY = s;
  }
}, { passive: true });

// ── Selection debounce timer ──────────────────────────────────────────────────
var _hideTimer = null;

function _notifySelectionCleared() {
  clearTimeout(_hideTimer);
  _hideTimer = null;
  var s = window.getSelection();
  if ((!s || s.isCollapsed) && window.HighlightBridge) {
    HighlightBridge.onSelectionCleared();
  }
}

// ── Selection → JS bridge ─────────────────────────────────────────────────────
document.addEventListener('selectionchange', function() {
  var sel = window.getSelection();
  if (sel && !sel.isCollapsed && sel.rangeCount > 0) {
    clearTimeout(_hideTimer);
    _hideTimer = null;
    var info = getSelectionInfo(sel);
    if (info && window.HighlightBridge) {
      HighlightBridge.onSelectionChanged(info.text, info.startSelector, info.startOffset, info.endSelector, info.endOffset);
    }
  } else {
    clearTimeout(_hideTimer);
    _hideTimer = setTimeout(_notifySelectionCleared, 200);
  }
});

// Tap-to-deselect: touchend fires reliably after finger lift
document.addEventListener('touchend', function() {
  setTimeout(function() {
    var s = window.getSelection();
    if (!s || s.isCollapsed) {
      clearTimeout(_hideTimer);
      _hideTimer = null;
      if (window.HighlightBridge) HighlightBridge.onSelectionCleared();
    }
  }, 80);
}, { passive: true });

// ── XPath-based selection info (Readeck annotation format) ────────────────────
function getXPathFromRoot(element, root) {
  var parts = [];
  var el = element;
  while (el && el !== root) {
    if (!el.parentElement) return null;
    var tag = el.tagName.toLowerCase();
    var siblings = Array.from(el.parentElement.children).filter(function(c) {
      return c.tagName === el.tagName;
    });
    parts.unshift(tag + '[' + (siblings.indexOf(el) + 1) + ']');
    el = el.parentElement;
  }
  return parts.length ? parts.join('/') : null;
}

function getOffsetWithinElement(element, container, offset) {
  var r = document.createRange();
  r.setStart(element, 0);
  r.setEnd(container, offset);
  return r.toString().length;
}

function getSelectionInfo(sel) {
  try {
    if (!sel) sel = window.getSelection();
    if (!sel || sel.rangeCount === 0 || sel.isCollapsed) return null;
    var range = sel.getRangeAt(0);
    var root = document.getElementById('article-body') || document.body;
    var startNode = range.startContainer;
    var endNode = range.endContainer;
    var startEl = startNode.nodeType === 3 ? startNode.parentElement : startNode;
    var endEl = endNode.nodeType === 3 ? endNode.parentElement : endNode;
    if (!startEl || !endEl || !root.contains(startEl) || !root.contains(endEl)) return null;
    var startSelector = getXPathFromRoot(startEl, root);
    var endSelector = getXPathFromRoot(endEl, root);
    if (!startSelector || !endSelector) return null;
    var text = sel.toString().trim();
    if (!text) return null;
    return {
      text: text,
      startSelector: startSelector,
      startOffset: getOffsetWithinElement(startEl, startNode, range.startOffset),
      endSelector: endSelector,
      endOffset: getOffsetWithinElement(endEl, endNode, range.endOffset)
    };
  } catch(e) { return null; }
}

// ── Apply server highlights (XPath-based) ─────────────────────────────────────
function applyHighlightsBase64(base64) {
  try {
    var annotations = JSON.parse(atob(base64));
    var root = document.getElementById('article-body');
    if (!root) return;
    root.querySelectorAll('mark.readeck-highlight').forEach(function(m) {
      var p = m.parentNode;
      while (m.firstChild) p.insertBefore(m.firstChild, m);
      p.removeChild(m);
    });
    // Apply in reverse order so earlier DOM positions stay valid
    annotations.slice().reverse().forEach(function(ann) {
      tryHighlightXPath(root, ann.id, ann.ss, ann.so, ann.es, ann.eo);
    });
  } catch(e) {}
}

function resolveXPath(root, selector) {
  var el = root;
  var parts = selector.split('/');
  for (var i = 0; i < parts.length; i++) {
    var m = parts[i].match(/^(\w+)\[(\d+)\]$/);
    if (!m) return null;
    var children = Array.from(el.children).filter(function(c) { return c.tagName === m[1].toUpperCase(); });
    var idx = parseInt(m[2], 10) - 1;
    if (idx < 0 || idx >= children.length) return null;
    el = children[idx];
  }
  return el;
}

function getTextNodeAtOffset(element, offset) {
  var walker = document.createTreeWalker(element, NodeFilter.SHOW_TEXT, null, false);
  var pos = 0, node = null;
  while (walker.nextNode()) {
    node = walker.currentNode;
    var len = node.nodeValue.length;
    if (pos + len >= offset) return { node: node, offset: offset - pos };
    pos += len;
  }
  return node ? { node: node, offset: node.nodeValue.length } : null;
}

function scrollToFirstHighlight() {
  var mark = document.querySelector('mark.readeck-highlight');
  if (mark) mark.scrollIntoView({ behavior: 'smooth', block: 'center' });
}

function scrollToHighlight(id) {
  var mark = document.querySelector('mark.readeck-highlight[data-id="' + id + '"]');
  if (mark) mark.scrollIntoView({ behavior: 'smooth', block: 'center' });
}

function tryHighlightXPath(root, id, startSel, startOff, endSel, endOff) {
  try {
    var startEl = resolveXPath(root, startSel);
    var endEl = resolveXPath(root, endSel);
    if (!startEl || !endEl) return;
    var sp = getTextNodeAtOffset(startEl, startOff);
    var ep = getTextNodeAtOffset(endEl, endOff);
    if (!sp || !ep) return;
    var r = document.createRange();
    r.setStart(sp.node, sp.offset);
    r.setEnd(ep.node, ep.offset);
    var mark = document.createElement('mark');
    mark.className = 'readeck-highlight';
    mark.dataset.id = id;
    r.surroundContents(mark);
  } catch(e) {}
}
</script>
</head>
<body>$content</body>
</html>"""
}
