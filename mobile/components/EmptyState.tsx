import React from 'react';
import { Text, View } from 'react-native';
import { useTheme } from '@/theme/ThemeProvider';
import { spacing, type } from '@/theme/tokens';
import { Button } from './Button';

type Props = { title: string; body?: string; actionLabel?: string; onAction?: () => void };
export function EmptyState({ title, body, actionLabel, onAction }: Props) {
  const { colors } = useTheme();
  return (
    <View accessibilityRole="summary" style={{ padding: spacing.x3, alignItems: 'center', gap: spacing.md }}>
      <Text style={[type.section, { color: colors.text, textAlign: 'center' }]}>{title}</Text>
      {body ? <Text style={[type.body, { color: colors.textSecondary, textAlign: 'center' }]}>{body}</Text> : null}
      {actionLabel && onAction ? <Button label={actionLabel} onPress={onAction} variant="secondary" /> : null}
    </View>
  );
}
