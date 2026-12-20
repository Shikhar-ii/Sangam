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
      <Text style={[type.title, { color: colors.text }]}>Find your people</Text>
      <EmptyState title="No matches yet." body="Matching runs in the backend engine; the recommendation endpoint and cards are not wired up yet." />
    </SafeAreaView>
  );
}
