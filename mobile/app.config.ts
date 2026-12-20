import type { ExpoConfig } from 'expo/config';

const config: ExpoConfig = {
  name: 'Sangam',
  slug: 'sangam',
  scheme: 'sangam',
  version: '0.1.0',
  orientation: 'portrait',
  icon: './assets/brand/app-icon.png',
  userInterfaceStyle: 'automatic',
  splash: { image: './assets/brand/splash.png', resizeMode: 'contain', backgroundColor: '#2A1B3D' },
  ios: { bundleIdentifier: 'com.sangam.app', supportsTablet: false,
    infoPlist: { NSLocationWhenInUseUsageDescription: 'Sangam uses your approximate location to show experiences nearby. It is never shared precisely.' } },
  android: { package: 'com.sangam.app', adaptiveIcon: { foregroundImage: './assets/brand/android-adaptive-foreground.png', backgroundImage: './assets/brand/android-adaptive-background.png' },
    permissions: ['ACCESS_COARSE_LOCATION'] },
  plugins: ['expo-router', 'expo-secure-store', 'expo-font', 'expo-asset'],
  experiments: { typedRoutes: true },
  // Only public, non-secret values belong here (they ship in the bundle).
  extra: { apiUrl: process.env.EXPO_PUBLIC_API_URL ?? 'http://10.0.2.2:8080', oidcIssuer: process.env.EXPO_PUBLIC_OIDC_ISSUER ?? 'http://10.0.2.2:8081/realms/sangam' },
};
export default config;
