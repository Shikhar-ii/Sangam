import * as AuthSession from 'expo-auth-session';
import * as WebBrowser from 'expo-web-browser';
import { config } from '@/services/config';
import { useAuth } from '@/store/auth';

WebBrowser.maybeCompleteAuthSession();

/** OIDC Authorization Code + PKCE against the configured issuer (Keycloak locally). Returns false if cancelled. */
export async function signIn(): Promise<boolean> {
  const discovery = await AuthSession.fetchDiscoveryAsync(config.oidcIssuer);
  const redirectUri = AuthSession.makeRedirectUri({ scheme: 'sangam', path: 'auth' });
  const request = new AuthSession.AuthRequest({
    clientId: 'sangam-mobile', redirectUri, scopes: ['openid', 'profile', 'email'], usePKCE: true,
  });
  const result = await request.promptAsync(discovery);
  if (result.type !== 'success') return false;
  const tokens = await AuthSession.exchangeCodeAsync(
    { clientId: 'sangam-mobile', code: result.params.code, redirectUri, extraParams: { code_verifier: request.codeVerifier! } }, discovery);
  await useAuth.getState().setToken(tokens.accessToken);
  return true;
}
