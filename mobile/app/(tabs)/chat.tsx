import React from 'react';
import { Text } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { EmptyState } from '@/components/EmptyState';
import { useTheme } from '@/theme/ThemeProvider';
import { spacing, type } from '@/theme/tokens';

export default function Screen() {
  const { colors } = useTheme();
  return (
    <SafeAreaView style={{ flex: 1, backgroundColor: colors.background, padding: spacing.xxl }}>
      <Text style={[type.title, { color: colors.text }]}>Messages</Text>
      <EmptyState title="Your next adventure is waiting." body="Real-time messaging is not implemented yet. Accepted plan members will be able to chat here." />
    </SafeAreaView>
  );
}
