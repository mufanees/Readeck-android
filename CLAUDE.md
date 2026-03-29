# CLAUDE.md — Readitlater Android App

> **AI workflow guide for Claude Code CLI.**
> This file governs how Claude assists with this project: architecture decisions, coding conventions,
> design integration, API patterns, and token-efficiency rules.

---

## App Overview

**Readitlater** is a native Android read-it-later client powered by the
[Readeck](https://readeck.org) self-hosted API. It lets users save, organize, and deeply engage
with articles, videos, and web content on their own terms.

### Core Value Propositions

- **Curate Your World** — Archive, favourite, label, and search saved content. Build dynamic
  collections that update automatically.
- **Highlight What Matters** — Mark key passages in any text content. Browse all highlights
  across your entire library in one place.
- **Save Video Transcripts** — Save a video link; Readeck retrieves the transcript. Read,
  highlight, export, and search it exactly like an article.
- **Export to E-Books** — Export individual articles or full collections as EPUB/MOBI for
  e-reader consumption, with a standard catalog on supported devices.
- **Adjust to Your Needs** — Per-user reading preferences: font family, text size, line height.
  Persisted across sessions.
- **Browser Extension Compatible** — Works with the Readeck browser extension, including
  content on authenticated pages Readeck itself cannot reach.

### App Screens (MVP)

| # | Screen | Purpose |
|---|--------|---------|
| 1 | Article Listing | Clean feed of saved content with rich previews |
| 2 | Reading View | Distraction-free long-form reading environment |
| 3 | Settings | Account, server config, and app preferences |
| 4 | Highlights Drawer | Dedicated view of all saved highlights |
| 5 | Reading Customization | Font, size, line height, theme drawer |

---

## Tech Stack

| Layer | Choice |
|-------|--------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 Expressive |
| Architecture | MVVM + UDF (Unidirectional Data Flow) |
| DI | Hilt |
| Networking | Ktor Client (or Retrofit + OkHttp) |
| Local DB | Room (SQLite) |
| Caching | Room as source of truth; API as refresh source |
| File Watching | `java.nio.file.WatchService` / `FileObserver` for local assets |
| Async | Kotlin Coroutines + Flow |
| Navigation | Compose Navigation |
| Image Loading | Coil |
| Preferences | DataStore (Proto) |

### Reference Projects
- **Eckard (existing Readeck Android client):** https://codeberg.org/gollyhatch/eckard
- **Readeck server source:** https://codeberg.org/readeck/readeck
- **OpenAPI spec:** `./openapi-spec.json` (local — always read this for endpoint details)

---

## Design System

### Material 3 Expressive
- Use **Material 3 Expressive** components throughout — big, bold, tactile UI.
- Dynamic color theming via `MaterialTheme.colorScheme` seeded from wallpaper/user preference.
- Full **light and dark mode** support; never hard-code colors.
- Typography: expressive display fonts for headings, readable body fonts for article content.
- Shapes: rounded, friendly — `ShapeDefaults` from M3 Expressive tokens.
- Motion: use M3 motion specs (`spring`, `tween`) for transitions between screens.

### Stitch Design Tokens (auto-extracted)
After running the Stitch fetch (see §Stitch Workflow), design DNA is stored at:
```
.stitch-cache/
  design-context.json      ← colors, typography, spacing extracted from all screens
  screens/
    article-listing.html
    reading-view.html
    settings.html
    highlights-drawer.html
    reading-customization.html
  images/
    article-listing.png
    reading-view.png
    settings.png
    highlights-drawer.png
    reading-customization.png
```
Always read `design-context.json` before implementing any UI component to stay consistent with
the Stitch-defined design DNA.

---

## Context-Mode Plugin (Token Economy)

This project uses the **context-mode** plugin to prevent context window exhaustion during long
Claude Code sessions.

### Installation (one-time)
```bash
# Inside Claude Code
/plugin marketplace add mksglu/context-mode
/plugin install context-mode@context-mode
# Restart Claude Code
```

### How It Works
- A `PreToolUse` hook **automatically intercepts** `Bash`, `Read`, `WebFetch`, `Grep`, and `Task`
  outputs and routes them through a compressed sandbox.
- Raw 315 KB outputs become ~5 KB — **98% context reduction**.
- Use `batch_execute` as the primary tool for multi-step operations.
- Use `fetch_and_index` instead of raw `WebFetch` for any documentation or API fetching.
- Use `search` to query the indexed knowledge base instead of re-reading files.

### Claude Code Routing Rules (enforced by context-mode skill)
| Operation | Prefer | Avoid |
|-----------|--------|-------|
| Read source file | `execute` / `search` | Raw `Read` on large files |
| Fetch docs / API | `fetch_and_index` | Raw `WebFetch` |
| Run shell commands | `execute` | Raw `Bash` for large outputs |
| Multi-step tasks | `batch_execute` | Sequential raw tool calls |
| Search codebase | `search` | `Grep` on full file tree |

### Diagnostics
```bash
/context-mode:stats    # Token savings summary for this session
/context-mode:doctor   # Check hooks, FTS5, plugin health
/context-mode:upgrade  # Pull latest version
```

---

## Sub-Agents & Skills

### Use Sub-Agents for Complex Tasks

Spin up a sub-agent (via `Task` tool) for any work that is **self-contained and does not need
the current session's context**. This prevents the main session from burning tokens on large
outputs that only matter to a narrow sub-task.

**When to use a sub-agent:**

| Scenario | Why sub-agent |
|----------|--------------|
| Fetching + indexing all Stitch screens | Heavy I/O, result is files on disk — not conversation |
| Implementing a full screen from scratch | Large codegen that doesn't need ongoing conversation state |
| Running the full test suite + summarising failures | Large output; only the summary matters |
| Indexing the OpenAPI spec or Eckard repo | One-time read, result stored in context-mode KB |
| Any `batch_execute` with 5+ operations | Isolated subprocess anyway — keep it isolated |
| Refactoring a module that doesn't touch active work | Separate concern, separate context |

**Sub-agent pattern:**
```
Task: "Implement BookmarkRepository — read tasks/active/bookmark-cache-layer.md for spec,
       read openapi-spec.json for endpoints, write to the paths listed in Files Touched.
       Do not summarise code back to me — just confirm files written and any blockers found."
```

Key rules:
- Give the sub-agent **everything it needs in its prompt** — file paths, task file, constraints.
- Tell it explicitly **what NOT to return** (don't dump code into the conversation).
- Sub-agent writes files to disk; main agent reads results via `search` or `execute`.
- Sub-agents should also follow context-mode routing rules (`batch_execute`, `fetch_and_index`).

### Skills

Claude Code skills are stored in `.claude/skills/` and are loaded automatically. Use them to
avoid re-explaining recurring workflows. Current skills defined for this project:

| Skill | Trigger | What it does |
|-------|---------|-------------|
| `brief` | `/brief` | Writes session handoff doc to `tasks/briefs/` |
| `stitch-fetch` | `/stitch-fetch` | Runs full Stitch cache fetch for all 5 screens |
| `new-task` | `/new-task [name]` | Creates a task file in `tasks/active/` from template |
| `agent-screen` | `/agent-screen [name]` | Spawns sub-agent to implement a named screen end-to-end |

#### `/stitch-fetch` Skill Definition
```json
{
  "skills": {
    "stitch-fetch": {
      "description": "Fetch all Stitch screens and rebuild .stitch-cache/.",
      "prompt": "Run a sub-agent to: (1) use stitch MCP to fetch all 5 screens for project 4773021278245724074, (2) extract design context from each, (3) download HTML and PNG via curl -L, (4) write design-context.json to .stitch-cache/. Report back only: files written, any errors, timestamp."
    }
  }
}
```

#### `/new-task` Skill Definition
```json
{
  "skills": {
    "new-task": {
      "description": "Create a new task file in tasks/active/ from the standard template.",
      "prompt": "Create a new task file in tasks/active/<slug>.md using the task template from CLAUDE.md. Ask me for: task name, goal, screen it relates to, and acceptance criteria. Then write the file and confirm."
    }
  }
}
```

#### `/agent-screen` Skill Definition
```json
{
  "skills": {
    "agent-screen": {
      "description": "Spawn a sub-agent to implement a full screen end-to-end.",
      "prompt": "Spawn a Task sub-agent to implement the [screen] screen. The agent must: (1) read .stitch-cache/design-context.json, (2) read .stitch-cache/screens/[screen].html, (3) read the active task file for this screen, (4) implement the Composable, ViewModel, and Repository following CLAUDE.md conventions, (5) write all files to disk, (6) report back only: files written, deviations from Stitch design, and any open questions. Do not return code to the conversation."
    }
  }
}
```

---

## Stitch → Android Workflow

This is the primary design-to-code pipeline for all UI screens.

### Step 1 — Fetch Stitch Screens

Run this prompt at the start of any UI implementation session:

```
## Stitch Instructions
Get the images and code for the following Stitch project's screens:

## Project
Title: Readitlater-app
ID: 4773021278245724074

## Screens:
1. Article Listing     ID: 704743b63859432d9aae5dbe7f72b10e
2. Reading View        ID: 2a6b5344aa7e443aba4de3070c723cbb
3. Settings            ID: b5590088e52c410f9e787be59c5b6acc
4. Highlights Drawer   ID: c7790d7e3c53473cbebf3ab5010762fb
5. Reading View Customization  ID: 37eb1f7242fe4139ab18defd7de0e240

Use `curl -L` to download all hosted URLs into .stitch-cache/.
```

Claude will use the `stitch` MCP tools in this order:
1. `list_screens` — verify all screen IDs are present
2. `extract_design_context` — extract Design DNA from each screen (colors, fonts, layout)
3. `fetch_screen_image` — download PNG screenshots via `curl -L`
4. `fetch_screen_code` — download HTML/CSS code for each screen
5. Write `design-context.json` to `.stitch-cache/` merging all extracted DNA

### Step 2 — Cache Check (always run first)

Before fetching from Stitch, check if cache is fresh:
```bash
# Check cache exists and is less than 24 hours old
ls -la .stitch-cache/design-context.json 2>/dev/null && \
  find .stitch-cache -name "*.html" -mtime -1 | wc -l
```
- If cache is **fresh (< 24h)** and all 5 HTML files exist → skip fetch, read from cache.
- If cache is **stale or missing** → run full Stitch fetch.

### Step 3 — File Watch Hook

Register a `PostToolUse` hook to monitor `.stitch-cache/` for changes. When any `.html` or
`.png` file changes, Claude should:
1. Re-run `extract_design_context` on the changed screen.
2. Update `design-context.json`.
3. Notify: `⚡ Stitch cache updated: [screen-name] — re-check affected Compose files.`

Add to `.claude/settings.json`:
```json
{
  "hooks": {
    "PostToolUse": [
      {
        "matcher": "Bash",
        "hooks": [
          {
            "type": "command",
            "command": "node .claude/hooks/stitch-watch.js"
          }
        ]
      }
    ]
  }
}
```

### Step 4 — HTML → Jetpack Compose Translation

When implementing a screen from Stitch HTML:
1. Read `.stitch-cache/design-context.json` for design tokens.
2. Read `.stitch-cache/screens/<screen>.html` via `search` (not raw Read).
3. Translate layout structure to Compose equivalents:

| HTML/CSS | Compose Equivalent |
|----------|--------------------|
| `flexbox column` | `Column` |
| `flexbox row` | `Row` |
| `grid` | `LazyVerticalGrid` |
| `scroll` | `LazyColumn` / `verticalScroll` |
| `card` | `Card` / `ElevatedCard` (M3) |
| `navbar` | `NavigationBar` (M3) |
| `drawer` | `ModalNavigationDrawer` (M3) |
| `fab` | `FloatingActionButton` (M3 Expressive) |
| CSS color var | `MaterialTheme.colorScheme.*` |
| CSS font-size | `MaterialTheme.typography.*` |

4. Never hard-code pixel values — map to M3 spacing tokens (`8.dp`, `16.dp`, `24.dp`).
5. Implement both light and dark variants using `MaterialTheme.colorScheme`.

---

## Readeck API Integration

### Base Configuration
```kotlin
// Stored in DataStore, entered by user in Settings
data class ReadeckConfig(
    val serverUrl: String,   // e.g. https://readeck.example.com
    val apiToken: String     // Bearer token from Readeck settings
)
```

### API Reference Strategy
1. Always read `./openapi-spec.json` first (via `search "endpoint <name>"`) before implementing
   any new API call.
2. Cross-reference with https://readeck.org/en/docs/ (use `fetch_and_index` to cache docs).
3. Reference Eckard's implementation at https://codeberg.org/gollyhatch/eckard for patterns
   (use `fetch_and_index` to index the repo).

### Caching Architecture

**Rule: Room is the single source of truth. Network is the refresh source.**

```
UI Layer (Compose)
    ↓ collect
ViewModel (StateFlow / UiState)
    ↓ observe
Repository
    ├─ Room DAO (immediate / offline)        ← always emit first
    └─ Readeck API (coroutine refresh)       ← update Room, Room notifies UI
```

#### Cache Tables (Room)
| Table | Key | TTL Strategy |
|-------|-----|-------------|
| `bookmarks` | `id` | Refresh on pull-to-refresh + app foreground |
| `highlights` | `id` | Refresh when Reading View opened |
| `labels` | `name` | Refresh on Settings open |
| `collections` | `id` | Refresh on Collections screen open |
| `transcript_cache` | `bookmark_id` | Fetch once, never expire |
| `reading_prefs` | singleton | DataStore (not Room) |

#### Cache Refresh Pattern
```kotlin
// Repository pattern — always follow this
fun getBookmarks(): Flow<List<Bookmark>> = flow {
    // 1. Emit cached data immediately
    emitAll(bookmarkDao.observeAll())
}.also {
    // 2. Refresh from network in background
    viewModelScope.launch {
        runCatching { api.getBookmarks() }
            .onSuccess { bookmarkDao.upsertAll(it) }
            .onFailure { /* log, show snackbar if first load */ }
    }
}
```

#### File Watch for Local Assets
For any locally cached HTML/assets (exported articles, Stitch files), use `FileObserver`:
```kotlin
val observer = object : FileObserver(cacheDir, MODIFY or CREATE) {
    override fun onEvent(event: Int, path: String?) {
        path?.let { invalidateCache(it) }
    }
}
observer.startWatching()
```

### Key API Endpoints (from openapi-spec.json)
```
GET    /api/bookmarks              List bookmarks (paginated)
POST   /api/bookmarks              Create bookmark (save URL)
GET    /api/bookmarks/{id}         Get single bookmark
PATCH  /api/bookmarks/{id}         Update (favorite, labels, archive)
DELETE /api/bookmarks/{id}         Delete bookmark
GET    /api/bookmarks/{id}/article Full article content (HTML)
GET    /api/highlights             List all highlights
POST   /api/highlights             Create highlight
GET    /api/labels                 List labels
GET    /api/collections            List collections
GET    /api/profile                Current user profile
```
> Always verify against `./openapi-spec.json` — this list may be incomplete.

---

## Project Structure

```
app/
└── src/main/
    ├── java/com/readitlater/
    │   ├── data/
    │   │   ├── api/          # Ktor/Retrofit client, DTOs
    │   │   ├── db/           # Room database, DAOs, entities
    │   │   ├── repository/   # Single source of truth impls
    │   │   └── datastore/    # Reading prefs, server config
    │   ├── domain/
    │   │   ├── model/        # Domain models (Bookmark, Highlight, etc.)
    │   │   └── usecase/      # Business logic use cases
    │   ├── ui/
    │   │   ├── screens/
    │   │   │   ├── listing/  # Article Listing screen
    │   │   │   ├── reader/   # Reading View screen
    │   │   │   ├── settings/ # Settings screen
    │   │   │   ├── highlights/ # Highlights Drawer
    │   │   │   └── customize/  # Reading Customization Drawer
    │   │   ├── components/   # Shared Compose components
    │   │   ├── theme/        # M3 theme, color schemes, typography
    │   │   └── navigation/   # NavGraph, routes, deep links
    │   └── di/               # Hilt modules
    └── res/
        ├── values/           # strings.xml, colors.xml (M3 tokens only)
        └── font/             # Custom font files
.stitch-cache/
    design-context.json       # Extracted Design DNA (auto-generated)
    screens/                  # Stitch HTML exports
    images/                   # Stitch PNG screenshots
.claude/
    settings.json             # Hooks, skills definitions
    hooks/
        stitch-watch.js       # File watcher for .stitch-cache changes
tasks/
    briefs/                   # Session handoff docs (written by /brief)
    active/                   # In-flight task files
    done/                     # Completed tasks (archived, not deleted)
    backlog/                  # Planned but not started
    decisions/                # Architecture decision records (ADRs)
openapi-spec.json             # Readeck OpenAPI spec (source of truth)
CLAUDE.md                     # This file
```

---

## Coding Conventions

### General
- All suspending operations in `viewModelScope` or `lifecycleScope`.
- Expose UI state as `StateFlow<UiState>` from ViewModels — never expose raw flows.
- Use `sealed interface` for `UiState` (`Loading`, `Success`, `Error`).
- No business logic in Composables — ViewModels only.
- All strings in `strings.xml` — no hard-coded strings in Compose.

### Compose
- Stateless Composables where possible; hoist state to ViewModel.
- Use `rememberSaveable` for transient UI state (scroll position, drawer open).
- Preview every Composable with `@Preview` in light + dark mode.
- Accessibility: every interactive element has `contentDescription`.

### API / Repository
- Always check `./openapi-spec.json` before adding a new endpoint call.
- Map API DTOs → domain models in the repository layer (never in UI).
- Wrap all API calls in `runCatching` — propagate errors through `UiState.Error`.

### Testing
- Unit tests for all use cases and repositories (mock API + mock DAO).
- Compose UI tests for critical flows (save article, open reader, create highlight).

---

---

## Decision Log

Architecture and design decisions are recorded in `tasks/decisions/` so they are never
re-debated. When Claude makes a non-obvious choice, it must log it.

### File Format: `tasks/decisions/YYYY-MM-DD-<slug>.md`

```markdown
# Decision: [Title]
**Date:** YYYY-MM-DD
**Status:** accepted | superseded | reverted
**Supersedes:** (link if replacing a prior decision)

## Context
What situation forced this decision.

## Options Considered
1. Option A — pros/cons
2. Option B — pros/cons

## Decision
What was chosen and why.

## Consequences
What this decision commits us to. What becomes harder.
```

**Log a decision when:**
- Choosing between two viable libraries or patterns
- Deviating from a convention in CLAUDE.md
- Making a performance trade-off
- Deciding on an API pagination or caching strategy
- Settling a question from an open "Blockers / Open Questions" in a task file

Claude must check `tasks/decisions/` before re-implementing something — if a decision file
exists, follow it. Do not re-litigate without flagging it to the user first.

---

## Git Discipline

### Commit Cadence
- Commit after **every completed acceptance criterion**, not at the end of a task.
- Never let a session end with uncommitted working code.
- Stash or commit before switching tasks.

### Commit Message Format
```
<type>(<scope>): <short description>

<optional body — what and why, not how>

Task: tasks/active/<task-file>.md
```

Types: `feat`, `fix`, `refactor`, `style`, `test`, `chore`, `docs`
Scope: screen or layer — e.g. `listing`, `reader`, `cache`, `theme`, `nav`, `api`

Examples:
```
feat(listing): implement BookmarkCard with Stitch design tokens
fix(cache): prevent double-emit on Room upsert
refactor(api): extract ReadeckApiClient to dedicated module
test(repo): add BookmarkRepository unit tests with mock DAO
```

### Branch Strategy
```
main          ← stable, always builds
dev           ← integration branch, PR target
feat/<slug>   ← one branch per task file
fix/<slug>    ← bug fixes
```

Claude works on `feat/<task-slug>` branches. Never commit directly to `main`.

---

## Error & Debug Protocol

When something breaks, Claude follows this order — no skipping steps:

### Build Failures
1. Read the **full** error (use `execute` to run build, capture output via context-mode).
2. `search` the codebase for the symbol/import that failed before touching any file.
3. Check `tasks/decisions/` — if the error relates to a prior architectural choice, flag it.
4. Fix the narrowest possible change. Do not refactor while fixing a build error.
5. Re-run build to confirm fix before moving on.

### Test Failures
1. Run the specific failing test in isolation first.
2. Read the assertion error fully — do not guess.
3. Check if the failure is in production code or test setup.
4. Fix production code first; only adjust test if the test itself is wrong (document why).

### API / Runtime Errors
1. Check `openapi-spec.json` — verify the endpoint shape matches what the code expects.
2. Log the raw response body (not just the status code).
3. Check Eckard's implementation for the same endpoint as a reference.
4. If the API returns an unexpected shape, update the DTO and add a `@SerialName` — do not
   silently drop fields.

### "I'm not sure" Rule
If Claude is unsure how something works in this codebase, it must:
1. `search` for existing usages before writing new code.
2. Check `tasks/decisions/` for relevant prior choices.
3. Ask the user rather than guess — one clarifying question, then proceed.

---

## Guardrails — What Not To Do

These are recurring AI coding mistakes specific to this stack. Claude must avoid them.

### Compose
- ❌ Do not read `StateFlow` directly in a Composable — always use `collectAsStateWithLifecycle()`
- ❌ Do not put lambdas that capture large objects in recomposable scope — use `remember { }` or stable keys
- ❌ Do not use `LaunchedEffect` for one-shot events that belong in the ViewModel
- ❌ Do not nest `LazyColumn` inside a `verticalScroll` modifier
- ❌ Do not hard-code `Color(0xFF...)` — always use `MaterialTheme.colorScheme.*`

### Hilt
- ❌ Do not inject into Composables directly — inject into ViewModels, pass state down
- ❌ Do not use `@Singleton` for anything that holds Android `Context` — use `@ApplicationContext`
- ❌ Do not create multiple `@HiltViewModel` instances of the same ViewModel in one NavGraph destination

### Room / Caching
- ❌ Do not query Room on the main thread — always `withContext(Dispatchers.IO)`
- ❌ Do not return `List<T>` from a DAO — always return `Flow<List<T>>` for observable queries
- ❌ Do not call `api.fetch()` directly from a ViewModel — always go through Repository
- ❌ Do not forget `@Transaction` on queries that join multiple tables

### General
- ❌ Do not implement a feature without first checking if Eckard already solved it
- ❌ Do not add a new dependency without checking if an existing dep already covers it
- ❌ Do not leave `TODO` comments — convert them to task files or acceptance criteria

---

## MCP Servers in Use

| Server | Purpose | Config |
|--------|---------|--------|
| `stitch-mcp` | Fetch Stitch UI designs | `npx -y stitch-mcp` |
| `context-mode` | Token compression | Plugin marketplace |

### stitch-mcp Setup
```json
// .mcp.json (project root)
{
  "mcpServers": {
    "stitch": {
      "command": "npx",
      "args": ["-y", "stitch-mcp"],
      "env": {
        "GOOGLE_CLOUD_PROJECT": "YOUR_PROJECT_ID"
      }
    }
  }
}
```

Authenticate once:
```bash
gcloud auth login
gcloud config set project YOUR_PROJECT_ID
gcloud auth application-default set-quota-project YOUR_PROJECT_ID
gcloud beta services mcp enable stitch.googleapis.com
```

---

## Session Briefs (`/brief`)

Every session should end with a brief and every new session should begin by reading the latest one.
This is the primary mechanism for preserving context across compaction and restarts.

### Writing a Brief (end of session)

Before ending any session — or whenever context is getting heavy — run:

```
/brief
```

Claude will write a detailed session brief to `tasks/briefs/YYYY-MM-DD-HH-MM.md` covering:

- **What was accomplished** — files changed, features implemented, decisions made
- **Current state** — what is working, what is broken, what is partial
- **Active task** — the exact task in progress and where it was left off
- **Open questions** — unresolved decisions, blockers, things to verify
- **Next steps** — ordered list of what to do next session
- **Key file paths** — files most relevant to resume quickly
- **Context refs** — links to any task files, design tokens, or API notes relevant to current work

The brief is a **dense, precise handoff document** — not a summary. Write it as if handing off to
a different engineer who needs to hit the ground running with zero verbal explanation.

### `/brief` Slash Command Definition

Add this to `.claude/settings.json` under `"skills"`:

```json
{
  "skills": {
    "brief": {
      "description": "Write a detailed session brief to tasks/briefs/ capturing current state, progress, open questions, and next steps.",
      "prompt": "Write a detailed session brief to tasks/briefs/$(date +%Y-%m-%d-%H-%M).md. Include: (1) What was accomplished this session with specific file names and line ranges, (2) Current state — what works, what is broken or partial, (3) The exact task in progress and where it stopped, (4) Open questions and unresolved decisions, (5) Ordered next steps for the next session, (6) Key file paths to read first when resuming, (7) Any relevant task files in tasks/ to review. Be dense and precise — this is a technical handoff, not a summary."
    }
  }
}
```

### Reading the Brief (start of session)

At the start of every new session, Claude must:

```
1. Read the most recent brief:
   ls -t tasks/briefs/*.md | head -1 | xargs cat

2. Read any open task files it references:
   cat tasks/<referenced-task>.md

3. Confirm understanding before doing anything:
   "I've read the brief from [date]. Resuming: [one-line status]. Next: [first step]."
```

---

## Task Tracking System

All work is broken into small, discrete task files in `tasks/`. This keeps Claude oriented even
after context compaction — it always has a written record of what was planned and what is done.

### Folder Structure

```
tasks/
  briefs/
    2025-01-15-14-30.md      ← session briefs (auto-written by /brief)
    2025-01-16-09-00.md
  active/
    article-listing-ui.md    ← currently in progress
    bookmark-cache-layer.md
  done/
    project-setup.md
    theme-setup.md
    navigation-graph.md
  backlog/
    highlight-creation.md
    epub-export.md
    search-ui.md
```

### Task File Format

Every task file follows this template:

```markdown
# Task: [Short Name]
**Status:** active | done | blocked | backlog
**Screen:** Article Listing | Reading View | Settings | Highlights | Customization | N/A
**Started:** YYYY-MM-DD
**Completed:** YYYY-MM-DD (if done)

## Goal
One paragraph: what this task achieves and why it matters.

## Acceptance Criteria
- [ ] Criterion 1
- [ ] Criterion 2
- [ ] Criterion 3

## Implementation Notes
Key decisions, gotchas, or approach details discovered during work.

## Files Touched
- `app/src/main/java/com/readitlater/ui/screens/listing/ArticleListingScreen.kt`
- `app/src/main/java/com/readitlater/data/repository/BookmarkRepository.kt`

## Blockers / Open Questions
- Question or blocker that needs resolution

## References
- Stitch screen: `.stitch-cache/screens/article-listing.html`
- API endpoint: `GET /api/bookmarks` (see openapi-spec.json line ~XX)
```

### Task Lifecycle Rules

| Event | Action |
|-------|--------|
| Starting new work | Create `tasks/active/<name>.md` before writing code |
| Finishing a task | Move to `tasks/done/`, set status + completed date |
| Getting blocked | Set status to `blocked`, document the blocker |
| Session ends mid-task | Update task file with current progress, run `/brief` |
| New session starts | Read latest brief → read referenced active task files |
| Backlog item picked up | Move from `tasks/backlog/` to `tasks/active/` |

### Claude's Task Obligations

Claude must:
1. **Always check `tasks/active/`** at session start — these are in-flight and take priority.
2. **Update the active task file** after completing each acceptance criterion (check it off).
3. **Never start a new task** without creating its task file first.
4. **Note all files touched** in the task file as work progresses — not retroactively.
5. **Move tasks to `done/`** with a completed date once all criteria are met.
6. **Reference task files in briefs** so the next session can find them instantly.

---

## Session Start Checklist

When starting a new Claude Code session on this project, run **in this exact order**:

```
1. /context-mode:doctor
   → verify plugin health before anything else

2. Read latest brief
   ls -t tasks/briefs/*.md | head -1 | xargs cat

3. Read active task files
   ls tasks/active/*.md | xargs cat

4. Check .stitch-cache/ freshness
   ls -la .stitch-cache/design-context.json && find .stitch-cache -name "*.html" -mtime -1 | wc -l

5. Index API spec if not cached
   fetch_and_index openapi-spec.json

6. Confirm state and resume
   "Read brief from [date]. Active: [task]. Resuming at: [specific point]."

7. **Plan before coding** — for any non-trivial work, propose the approach in 3–5 bullet points
   and wait for acknowledgement before writing any files. This catches wrong assumptions early.
```

### Session End Checklist

Before closing any session:

```
1. Update active task file
   → check off completed criteria, note progress, update blockers

2. Run /brief
   → writes tasks/briefs/YYYY-MM-DD-HH-MM.md

3. Confirm
   "Brief written to tasks/briefs/[filename]. Next session should resume [task] at [step]."
```

---

## Quick Reference — Common Tasks

| Task | Claude Prompt |
|------|--------------|
| Implement a new screen | "Implement [Screen Name] using the Stitch design from .stitch-cache and M3 Expressive." |
| Add a new API call | "Add support for [endpoint] — check openapi-spec.json first." |
| Refresh Stitch designs | `/stitch-fetch` |
| Debug cache issues | "Show me the Room DAO for bookmarks and trace why [X] isn't refreshing." |
| Check token usage | `/context-mode:stats` |
| Add a highlight | "Add highlight creation flow — POST /api/highlights, update Room cache, refresh Highlights Drawer." |
| Write session brief | `/brief` |
| Resume last session | `ls -t tasks/briefs/*.md \| head -1 \| xargs cat` |
| See active tasks | `ls tasks/active/ && cat tasks/active/*.md` |
| Create a new task | `/new-task [name]` |
| Implement a screen via sub-agent | `/agent-screen [name]` |
| Mark task done | Move `tasks/active/<n>.md` → `tasks/done/<n>.md`, set completed date |
| Log an architecture decision | Create `tasks/decisions/YYYY-MM-DD-<slug>.md` |
| Check prior decisions | `ls tasks/decisions/ && search "decision <topic>"` |
| Commit current work | `git add -p && git commit -m "feat(<scope>): <description>"` |
