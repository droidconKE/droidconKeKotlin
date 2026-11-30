# AI features: what to pick up next

The `feat/ai-features` branch holds the four AI features from DevFest Pwani 2026 (the starred
summary, Ask the conference, the star-session AppFunction and App Check). They build, pass every
check and stay switched off. [AI features plan](ai-features.md) lists what's left before they go on
in production. This page is the prompt to hand an agent to carry on with that list.

## Prompt for the agent

Paste everything below into a coding agent started in this repo, on `feat/ai-features`.

---

You're finishing the AI features on the `feat/ai-features` branch of droidconKE, the conference's
open-source Android app. Read `AGENTS.md`, then the "AI features" section of
`docs/architecture.md`, then `docs/ai-features.md`, which is the checklist you're working through.

Work through these items from `docs/ai-features.md`, in this order. Each one is its own commit, with
its tests:

1. **Keep the summary until the starred sessions change.** Store the last summary and the sorted ids
   of the sessions it covered in DataStore. `StarredSummaryViewModel` shows the stored summary when
   the ids match and only calls `StarredSummaryGenerator` when they don't. Add view model tests for
   both paths.
2. **Move the summary's model name to Remote Config**, the way `ask_conference_model` works: a
   `starred_summary_model` key with `gemini-3.5-flash` as its default, and a blank value falling back
   to the default.
3. **Trim the schedule Ask the conference sends** to what answers need: id, day, time, room, title
   and speakers. Update `AskPrompt` and its tests.
4. **Cap Gemini calls per device per day**, across the summary and Ask the conference together. Put
   the limit in Remote Config (`ai_daily_call_limit`, default 30). When the cap is reached, the
   summary card and the Ask screen say so in plain words, using the app's own components.
5. **Add a test for `AskViewModel`**, covering a question, a valid answer, a rejected answer and a
   failed call.
6. **Add an AppFunction that finds sessions** by title words or start time, so an assistant can get a
   session id before calling `starSession`. Put it behind `star_session_function_enabled` too, and
   follow the existing service's KDoc style, because assistants read it.
7. **Check the release build.** Run `./gradlew :app:assembleRelease`, install it on an emulator, and
   confirm the summary still parses with R8 on. If it doesn't, add one narrow keep rule for the
   structured-output class, and nothing wider.

Rules:

- Every switch defaults to off in `core/network/src/main/res/xml/remote_config_defaults.xml`.
- New UI uses the design system and the app's existing components, such as `AiCube`, the shimmer
  loading cards and the expressive loading indicator, never stock Material.
- After each item, run `./gradlew spotlessApply detekt lintDebug testDebugUnitTest stabilityCheck`.
  If `stabilityCheck` reports an intended change, run `stabilityDump` and commit the new baseline.
- Keep comments to the repo's rules in `AGENTS.md`. Update `docs/architecture.md` when behaviour
  changes, and tick the item in `docs/ai-features.md`.
- Don't add API keys, don't change `google-services.json`, don't push, don't open a PR and don't
  merge. Stop and report when the list is done or if something needs a maintainer's decision.

These items need a maintainer, not an agent. Leave them unticked and list them in your report:

- Deciding whether to wait for a stable A2UI release or ship without `:feature:ask` first.
- Moving the Firebase project to the Blaze plan, setting the budget alert and turning on App Check
  enforcement.
- Updating the Play Data safety form and the privacy policy.
- Registering App Check debug tokens and running the merged app on real devices.
- The Remote Config rollout.

Finish with a short report: what each commit did, what you tested and on which device, and what is
left for a maintainer.
