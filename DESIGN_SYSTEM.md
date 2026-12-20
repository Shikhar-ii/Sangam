# Design system
Tokens live in `mobile/theme/tokens.ts`: brand colours, dark/light palettes (dark-first, system follows OS), spacing (4-64), radii (cards 20), type scale (Playfair Display headings, Inter body, via OFL @expo-google-fonts), motion durations.
Accessibility: palettes guarded by WCAG contrast tests; primary button uses `buttonFill` #6D28D9 for AA with white text; interactive components set accessibilityRole/State. Reduced-motion handling, haptics, bottom sheets, skeletons, toasts, date selectors, map markers: not built.
