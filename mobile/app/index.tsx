import { Redirect } from 'expo-router';
import { useAuth } from '@/store/auth';
import { LinearGradient } from 'expo-linear-gradient';
import React, { useState } from 'react';
import { Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Button } from '@/components/Button';
import { Logo } from '@/components/Logo';
import { signIn } from '@/features/auth/signIn';
import { spacing, type, brand } from '@/theme/tokens';

/** Welcome screen. NOTE: lifestyle photography is not bundled yet; a brand gradient stands in. */
export default function Welcome() {
  const token = useAuth((s) => s.accessToken);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const go = async () => {
    setBusy(true); setError(null);
    try { await signIn(); } catch { setError("We couldn't sign you in. Try again."); } finally { setBusy(false); }
  };
  if (token) return <Redirect href="/(tabs)/explore" />;
  return (
    <LinearGradient colors={[brand.royalVelvet, '#0F0D15']} style={{ flex: 1 }}>
      <SafeAreaView style={{ flex: 1, padding: spacing.xxl, justifyContent: 'space-between' }}>
        <View style={{ alignItems: 'center', marginTop: spacing.x6 }}><Logo size={88} /></View>
        <View style={{ gap: spacing.md }}>
          <Text style={[type.display, { color: '#F8F7FA' }]}>Where people and experiences meet.</Text>
          <Text style={[type.body, { color: '#C4B5FD' }]}>Find your people. Make your plans. Live your life.</Text>
          {error ? <Text accessibilityRole="alert" style={[type.support, { color: '#EC4899' }]}>{error}</Text> : null}
        </View>
        <View style={{ gap: spacing.md }}>
          <Button label="Get started" onPress={go} loading={busy} />
          <Button label="Sign in" onPress={go} variant="secondary" disabled={busy} />
        </View>
      </SafeAreaView>
    </LinearGradient>
  );
}
