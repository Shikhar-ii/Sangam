import * as SecureStore from 'expo-secure-store';
import { Platform } from 'react-native';
import { create } from 'zustand';

const KEY = 'sangam.accessToken';
type AuthState = {
  accessToken: string | null; hydrated: boolean;
  hydrate: () => Promise<void>; setToken: (t: string) => Promise<void>; signOut: () => Promise<void>;
};

/** Native tokens live only in SecureStore (Keychain/Keystore), never in browser or app storage. */
export const useAuth = create<AuthState>((set) => ({
  accessToken: null, hydrated: false,
  hydrate: async () => {
    const accessToken = Platform.OS === 'web' ? null : await SecureStore.getItemAsync(KEY);
    set({ accessToken, hydrated: true });
  },
  setToken: async (t) => {
    if (Platform.OS !== 'web') await SecureStore.setItemAsync(KEY, t);
    set({ accessToken: t });
  },
  signOut: async () => {
    if (Platform.OS !== 'web') await SecureStore.deleteItemAsync(KEY);
    set({ accessToken: null });
  },
}));
