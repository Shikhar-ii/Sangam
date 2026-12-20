import { zodResolver } from '@hookform/resolvers/zod';
import React from 'react';
import { Controller, useForm } from 'react-hook-form';
import { KeyboardAvoidingView, Platform, ScrollView, Text, TextInput, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Button } from '@/components/Button';
import { createPlanSchema, CreatePlanInput } from '@/features/plans/schema';
import { useCreateAndPublishPlan } from '@/features/plans/usePlans';
import { useTheme } from '@/theme/ThemeProvider';
import { radii, spacing, type } from '@/theme/tokens';

function Field({ label, error, children }: { label: string; error?: string; children: React.ReactNode }) {
  const { colors } = useTheme();
  return (
    <View style={{ gap: spacing.xs }}>
      <Text style={[type.support, { color: colors.textSecondary }]}>{label}</Text>
      {children}
      {error ? <Text accessibilityRole="alert" style={[type.meta, { color: '#EC4899' }]}>{error}</Text> : null}
    </View>
  );
}

export default function PlanScreen() {
  const { colors } = useTheme();
  const create = useCreateAndPublishPlan();
  const { control, handleSubmit, formState: { errors }, reset } = useForm<CreatePlanInput>({
    resolver: zodResolver(createPlanSchema),
    defaultValues: { title: '', categorySlug: 'road-trips', destination: '', approxLat: 36.24, approxLng: -116.82,
      startsAt: new Date(Date.now() + 3 * 864e5).toISOString(), timeZone: Intl.DateTimeFormat().resolvedOptions().timeZone,
      currency: 'USD', maxGroupSize: 4, requiresApproval: true },
  });
  const input = { backgroundColor: colors.surface, color: colors.text, borderColor: colors.border, borderWidth: 1, borderRadius: radii.button, padding: spacing.lg, ...type.body };
  return (
    <SafeAreaView style={{ flex: 1, backgroundColor: colors.background }}>
      <KeyboardAvoidingView behavior={Platform.OS === 'ios' ? 'padding' : undefined} style={{ flex: 1 }}>
        <ScrollView keyboardShouldPersistTaps="handled" contentContainerStyle={{ padding: spacing.xxl, gap: spacing.lg }}>
          <Text style={[type.title, { color: colors.text }]}>Your next memory starts here.</Text>
          <Controller control={control} name="title" render={({ field }) => (
            <Field label="Title" error={errors.title?.message}>
              <TextInput style={input} value={field.value} onChangeText={field.onChange} placeholder="Death Valley Weekend Escape" placeholderTextColor={colors.textSecondary} accessibilityLabel="Plan title" />
            </Field>)} />
          <Controller control={control} name="destination" render={({ field }) => (
            <Field label="Destination" error={errors.destination?.message}>
              <TextInput style={input} value={field.value} onChangeText={field.onChange} placeholder="Death Valley, California" placeholderTextColor={colors.textSecondary} accessibilityLabel="Destination" />
            </Field>)} />
          <Controller control={control} name="description" render={({ field }) => (
            <Field label="Description" error={errors.description?.message}>
              <TextInput style={[input, { minHeight: 96, textAlignVertical: 'top' }]} multiline value={field.value ?? ''} onChangeText={field.onChange} accessibilityLabel="Description" />
            </Field>)} />
          <Controller control={control} name="maxGroupSize" render={({ field }) => (
            <Field label="Group size (max)" error={errors.maxGroupSize?.message}>
              <TextInput style={input} keyboardType="number-pad" value={String(field.value)} onChangeText={(t) => field.onChange(Number(t) || 0)} accessibilityLabel="Maximum group size" />
            </Field>)} />
          {create.isError ? <Text accessibilityRole="alert" style={[type.support, { color: '#EC4899' }]}>{(create.error as Error).message}</Text> : null}
          {create.isSuccess ? <Text style={[type.support, { color: colors.highlight }]}>Your plan is live.</Text> : null}
          <Button label="Publish plan" loading={create.isPending} onPress={handleSubmit((v) => create.mutate(v, { onSuccess: () => reset() }))} />
          <Text style={[type.meta, { color: colors.textSecondary }]}>Pickers for date/time, budget and cover image are not built yet.</Text>
        </ScrollView>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}
