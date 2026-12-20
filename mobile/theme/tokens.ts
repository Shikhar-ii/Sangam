export const brand = {
  royalVelvet: '#2A1B3D', deepIndigo: '#1E1B4B', electricViolet: '#8B5CF6', deepRoyalPurple: '#6D28D9',
  champagneGold: '#D4AF37', royalRose: '#EC4899', softLilac: '#C4B5FD',
} as const;

export const palettes = {
  dark: { background: '#0F0D15', surface: '#1A1625', elevated: '#241E30', text: '#F8F7FA', textSecondary: '#A39EB5', accent: '#8B5CF6', highlight: '#C4B5FD', border: '#30283D', onAccent: '#FFFFFF', buttonFill: '#6D28D9' },
  light: { background: '#FAF9F6', surface: '#FFFFFF', elevated: '#FFFFFF', text: '#181524', textSecondary: '#524D66', accent: '#6D28D9', highlight: '#6D28D9', border: '#E8E3EE', onAccent: '#FFFFFF', buttonFill: '#6D28D9' },
} as const;
export type Palette = { [K in keyof typeof palettes.dark]: string };

export const spacing = { xs: 4, sm: 8, md: 12, lg: 16, xl: 20, xxl: 24, x3: 32, x4: 40, x5: 48, x6: 64 } as const;
export const radii = { card: 20, button: 16, chip: 999, sheet: 24 } as const;
export const type = {
  display: { fontFamily: 'PlayfairDisplay_600SemiBold', fontSize: 34, lineHeight: 42 },
  title: { fontFamily: 'PlayfairDisplay_600SemiBold', fontSize: 28, lineHeight: 36 },
  section: { fontFamily: 'PlayfairDisplay_600SemiBold', fontSize: 22, lineHeight: 28 },
  cardTitle: { fontFamily: 'Inter_600SemiBold', fontSize: 18, lineHeight: 24 },
  body: { fontFamily: 'Inter_400Regular', fontSize: 16, lineHeight: 24 },
  support: { fontFamily: 'Inter_400Regular', fontSize: 14, lineHeight: 20 },
  meta: { fontFamily: 'Inter_500Medium', fontSize: 12, lineHeight: 16 },
} as const;
export const motion = { fast: 150, base: 250, slow: 400 } as const;
