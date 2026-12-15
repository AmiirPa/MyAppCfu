# Shared brief for UI group agents (MyAppCfu dual style)
Repo github.com/AmiirPa/MyAppCfu. Load `_system/github-cli` skill; shell credentials [{"provider":"github"}].
- Fresh clone into /workspace/work/g<N> (git clone -c http.sslCAInfo="$SSL_CERT_FILE" https://github.com/AmiirPa/MyAppCfu.git /workspace/work/g<N>), checkout origin/minimal-ui at commit 17ff208, create branch `ui-g<N>`.
- Read docs/ui-dual-style-plan.md first (rules, tokens, section 3 inventory).
- Helper APIs: com.example.ui.theme.UiStyle.kt (isMinimalUi(), UiStyleState.minimal, rememberUiStyle()), com.example.ui.calm.ds MinimalScheme/MinimalTokens, LocalMinimalUi. Shared components in CalmComponents/CalmSvgIcons/ProPolish/art/* are already split — just call them.
- Pattern: for each function that differs, keep public signature; `Foo()` dispatches `if (isMinimalUi()) FooMinimal(...) else FooClassic(...)`; FooClassic = body from main, byte-identical. Non-composable: `if (UiStyleState.minimal) ... else <main body>`.
- Reference minimal-only versions of every screen: /workspace/work/minimal-ref/mine/… and minimal-v1.patch; generator scripts merge.py / ktsplit.py in /workspace/work/minimal-ref (usage: `python3 merge.py calm/X.kt` from repo root). Reuse these heavily for speed.
- Caveat: in Minimal, hero/card components draw on theme background — any Color.White text in a hero footer must use onSurface/onSurfaceVariant in the Minimal path.
HARD RULES: edit ONLY your group's files. Never delete any graphics/code/file; Classic must look exactly like main; lesson figures, math, Arabic unchanged; no content data files touched. Minimal look: flat, no gradients/shadows/decorative art/emojis in chrome, one accent, hairline cards, text headers, generous spacing.
Verify: push branch ui-g<N>; GitHub Actions builds every pushed branch — check its run (workflow_runs_list branch=ui-g<N>, then jobs) and fix compile/test failures until green. Commit as AmiirPa with noreply email from user_me. Do not open PRs, do not push to minimal-ui or main.
Report: final commit SHA on ui-g<N>, CI result, what changed per screen, anything left.
