---
name: calmpulse-autism-ux
description: >-
  Guides Jetpack Compose UI, navigation, breathing mode, and notification design
  for CalmPulse according to neurodivergent/autism UX rules and ADRs. Use this
  skill whenever creating or editing Compose screens, components, theme colors,
  navigation routes, breathing animations, or user-facing copy in CalmPulse.
---

# CalmPulse Autism-Friendly UI & Compose Workflow

Follow these project-specific rules and patterns when building or modifying UI in `CalmPulseApp`. For full design details, consult `docs/skills/autism-ux-guidelines.md` and `docs/design/figma-reference.md` in the repository root.

## Core Architecture & Navigation Rules

1. **Stateless Screen Pattern (ADR-005, ADR-014)**:
   - Keep screens previewable by splitting stateful wrappers from stateless UI:
     - `HomeScreen(viewModel, onCalmMeDown)` -> `HomeContent(uiState, onCalmMeDown, onToggleListening)`
     - `CalmDownScreenVM(viewModel, onBack, ...)` -> `CalmDownScreen(uiState, onBack, ...)`
   - Never pass `CalmPulseViewModel` or `NavHostController` into stateless UI composables; pass `CalmPulseUiState` and navigation lambdas instead.
   - Add `@Preview` functions only on stateless composables wrapped in `CalmPulseTheme`.
2. **Minimal Screen Flow (ADR-003, ADR-007, ADR-012)**:
   - Never add bottom navigation bars, tabs, popups, banners, or multi-screen onboarding.
   - Forward navigation in `CalmPulseNavHost` must use `launchSingleTop = true` to avoid duplicate screens on double-tap.
   - Exit navigation must use `navController.popBackStack(Routes.HOME, inclusive = false)` rather than bare `popBackStack()` so repeated taps cannot leave an empty back stack.

## Sensory-Safe Visuals & Motion

1. **Low-Contrast Dark Palette (`ui/theme/Color.kt`)**:
   - Use defined tokens (`HomeCharcoal`, `BreathingCharcoal`, `MutedSage`, `MutedTeal`, `SoftTerracotta`, etc.).
   - Never use pure white (`#FFFFFF`), pure black (`#000000`), neon colors, or alarm red.
2. **Flat Circles, No Jittery Motion (ADR-004, ADR-013)**:
   - Use flat `CircleShape` indicators (`NoiseCircle`, `BreathingExerciseCircle`), no halos, outlines, or continuous idle morphing/pulsing animations.
   - `NoiseCircle` maps `NoiseLevel` (`QUIET`..`VERY_LOUD`) to size (`74%`–`100%`, reserving max size so layout never jumps) and calm color transitions (`1.8 s`).
   - Respect system reduced-motion / animator duration scale settings.
3. **Zero Distracting Metrics**:
   - Never display raw dB numbers, lux values, charts, or statistics on screen (only breathing seconds when inside the breathing guide, per `figma-reference.md`).
4. **Breathing Guide & DND (`autism-ux-guidelines.md`, `figma-reference.md`)**:
   - Target breathing cycle: **4 s inhale -> 4 s hold -> 6 s exhale** (14 s total) with smooth easing (`FastOutSlowInEasing`), expanding and contracting the flat circle.
   - Quiet mode should enable Do Not Disturb (`NotificationManager.setInterruptionFilter`, requiring `ACCESS_NOTIFICATION_POLICY`) and restore the prior filter on exit.
5. **Accessible Targets & Calm Copy**:
   - All interactive controls must be at least `48.dp` (emergency CTA much larger).
   - Keep copy short, declarative, non-judgmental (describe the environment, not the user), without exclamation marks or ALL CAPS.

## Verification Steps

1. Confirm `@Preview` functions compile with no `ViewModel` dependency.
2. Run UI tests against an emulator (`calmpulse-verify-and-test`) checking:
   - `HomeScreenUiTest` / `CalmDownScreenUiTest` (touch targets >= 48 dp, zero technical numbers on Home).
   - `NavigationUiTest` (double-tap back / forward safety).
3. If `CalmDownScreen` labels or routes change, update `CalmDownScreenUiTest` and `NavigationUiTest`, and note visual deltas in `docs/design/figma-reference.md`.
