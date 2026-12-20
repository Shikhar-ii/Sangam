import Constants from 'expo-constants';
export const config = {
  apiUrl: (Constants.expoConfig?.extra?.apiUrl as string) ?? 'http://10.0.2.2:8080',
  oidcIssuer: (Constants.expoConfig?.extra?.oidcIssuer as string) ?? 'http://10.0.2.2:8081/realms/sangam',
};
