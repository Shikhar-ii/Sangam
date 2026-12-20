import React from 'react';
import { Text } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { EmptyState } from '@/components/EmptyState';
import { useAuth } from '@/store/auth';
import { Button } from '@/components/Button';
import { useTheme } from '@/theme/ThemeProvider';
import { spacing, type } from '@/theme/tokens';

export default function Screen() {
  const { colors } = useTheme();
  const signOut = useAuth((s) => s.signOut);
  return (
    <SafeAreaView style={{ flex: 1, backgroundColor: colors.background, padding: spacing.xxl }}>
      <Text style={[type.title, { color: colors.text }]}>Profile</Text>
      <EmptyState title="Your profile is coming together." body="Profile editing, verification and the Safety Center are not built yet." />
      
      <Button label="Log out" variant="secondary" onPress={signOut} />
    </SafeAreaView>
  );
}
