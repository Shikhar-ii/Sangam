import React from 'react';
import { ActivityIndicator, Pressable, Text } from 'react-native';
import { useTheme } from '@/theme/ThemeProvider';
import { radii, spacing, type } from '@/theme/tokens';

type Props = { label: string; onPress: () => void; variant?: 'primary' | 'secondary'; loading?: boolean; disabled?: boolean };

export function Button({ label, onPress, variant = 'primary', loading, disabled }: Props) {
  const { colors } = useTheme();
  const primary = variant === 'primary';
  return (
    <Pressable
      accessibilityRole="button"
      accessibilityLabel={label}
      accessibilityState={{ disabled: !!disabled || !!loading, busy: !!loading }}
      disabled={disabled || loading}
      onPress={onPress}
      style={({ pressed }) => ({
        minHeight: 52, borderRadius: radii.button, paddingHorizontal: spacing.xxl, alignItems: 'center', justifyContent: 'center',
        backgroundColor: primary ? colors.buttonFill : 'transparent', borderWidth: primary ? 0 : 1, borderColor: colors.border,
        opacity: disabled ? 0.5 : pressed ? 0.85 : 1,
      })}>
      {loading ? <ActivityIndicator color={colors.onAccent} /> : (
        <Text style={[type.cardTitle, { color: primary ? colors.onAccent : colors.text }]}>{label}</Text>
      )}
    </Pressable>
  );
}
