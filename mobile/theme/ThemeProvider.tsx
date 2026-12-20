import React, { createContext, useContext, useMemo } from 'react';
import { useColorScheme } from 'react-native';
import { palettes, Palette } from './tokens';

type Theme = { scheme: 'dark' | 'light'; colors: Palette };
const ThemeContext = createContext<Theme>({ scheme: 'dark', colors: palettes.dark });

/** Dark-first: falls back to dark when the system gives no preference. */
export function ThemeProvider({ children }: { children: React.ReactNode }) {
  const system = useColorScheme();
  const value = useMemo<Theme>(() => {
    const scheme = system === 'light' ? 'light' : 'dark';
    return { scheme, colors: palettes[scheme] };
  }, [system]);
  return <ThemeContext.Provider value={value}>{children}</ThemeContext.Provider>;
}
export const useTheme = () => useContext(ThemeContext);
