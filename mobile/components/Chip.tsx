import React from 'react';
import { Pressable, Text } from 'react-native';
import { useTheme } from '@/theme/ThemeProvider';
import { radii, spacing, type } from '@/theme/tokens';

export function Chip({ label, selected, onPress }: { label: string; selected?: boolean; onPress?: () => void }) {
  const { colors } = useTheme();
  return (
    <Pressable accessibilityRole="button" accessibilityState={{ selected: !!selected }} onPress={onPress}
      style={{ minHeight: 40, justifyContent: 'center', paddingHorizontal: spacing.lg, borderRadius: radii.chip,
        backgroundColor: selected ? colors.buttonFill : colors.surface, borderWidth: 1, borderColor: selected ? colors.buttonFill : colors.border }}>
      <Text style={[type.support, { color: selected ? colors.onAccent : colors.text }]}>{label}</Text>
    </Pressable>
  );
}
