# AGENTS.md: Hearth Lite (desktop app)

Operating manual. Kotlin + Compose Multiplatform desktop app. No server piece: the app runs agents
(claude code CLI first) as child processes on the machine, or (later) straight against a model API.
Sibling of the Hearth phone app — same design system, no shared code yet (tokens are copied, on purpose).

## Rules carried over from the phone app

- **This repo is PUBLIC (MIT).** No IPs, hostnames, tailnet names, tokens, personal data or real chat
  content anywhere. Invented names and `example.com` placeholders. Check before every commit.
- **Logic out of composables**: branches in a pure `*Logic.kt` / store class + JVM test; composables draw.
- Optional JSON fields get defaults; parse lenient; a broken file is never fatal (defaults or skip).
- User-facing errors: plain English, one line.
- No new dependency without the owner's OK.
- **No JDK 21-only list methods** (`removeFirst/removeLast/getFirst/getLast`, `List.reversed()`).
- Design system: `ui/theme` tokens only, never hard-coded colours. OLED-black dark first;
  gold `#E9B949` means "act" or "live" only (Send, running dot, selection). Transcript is the
  interface: text on the background, no bubbles; events are one quiet grey line.
- Commits: author `justinmdickey <…@users.noreply.github.com>`; style `feat:`/`fix:`/`docs:` + one line
  on what the user sees. No push or tag unless the owner says so.
- `git diff --cached` + `git status` before every commit.

## Build, test, run

JDK 17. No Android SDK needed. `./gradlew run` (app), `./gradlew test`, `./gradlew build`.
CI (.github/workflows/ci.yml) runs tests then build on every push. The wrapper is pinned like the
phone app's: never regenerate it, copy from a working Gradle project instead.

Versions: Kotlin 2.4 + Compose Multiplatform 1.13 move together (see gradle/libs.versions.toml).
Do not bump casually.

## Where things go

- Wire/session format changes: `model/` + a store test in one commit.
- A new agent backend: implement `runner/AgentRunner`, keep `AgentEvent` as the shared language.
- A new screen: composable under `feature/<area>/`, state in `*Logic.kt` or a controller, tests first.

## Known gaps

- Markdown/reply blocks are plain text for now; the phone app's `reply/` rendering is not ported yet.
- No approval cards for tool calls yet — tool use is one quiet line.
- No resume of CLI sessions (`claude --resume`) and no API mode; both are planned, neither started.
- No packaging (deb/msi) and no icon yet.