# Hearth Lite

A desktop GUI for running coding agents — claude code, pi, or anything that speaks a JSON stream — on the machine you're on.
No server: the app spawns the agent in a working folder, draws the transcript, and keeps the history on disk.

Part of the Hearth family: same design system (OLED black, one gold accent), no phone app dependency.

## What it is

- **Sessions** live on a working folder: pick an agent and a folder, and it runs there. History is saved beside it.
- **Local runner**: the agent CLI is a child process; its stream-json output becomes the transcript.
- **API mode** (planned): the same UI talking straight to a model API, for machines without a CLI.
- **Settings**: the agent command, an API key, theme and accent. That is all of it.

## Build and run

Needs JDK 17 or newer. No Android SDK, no server.

```sh
./gradlew run        # start the app
./gradlew test       # unit tests
./gradlew build      # tests + jar
```

## Layout

```
src/main/kotlin/dev/dickey/hearthlite/
  Main.kt                  the window
  model/                   session + message DTOs (serialization)
  data/                    on-disk stores: one JSON file per session, one settings file
  runner/                  AgentEvent, StreamParser (lenient), CliAgentRunner (child process)
  feature/sessions/        the sidebar, grouping and naming logic, new-session dialog
  feature/session/         the transcript view, SessionController, TranscriptLogic
  feature/settings/        settings dialog
  feature/shell/           AppRoot: the shell, services wiring
  ui/theme/                the Hearth design tokens (shared with the phone app)
```

Logic lives in pure `*Logic.kt` / store classes with JVM tests; composables draw.

## Status

First build: sessions, one CLI agent, local history. Not yet: streaming into markdown blocks,
approval cards for tool calls, resume of CLI sessions, API mode. See the issues.

MIT. Part of [Hearth](https://github.com/justinmdickey/hearth).