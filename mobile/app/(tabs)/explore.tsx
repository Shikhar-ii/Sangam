import React from 'react';
import { FlatList, Text, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { EmptyState } from '@/components/EmptyState';
import { Chip } from '@/components/Chip';
import { PlanView, useNearbyPlans } from '@/features/plans/usePlans';
import { useTheme } from '@/theme/ThemeProvider';
import { radii, spacing, type } from '@/theme/tokens';
import { useRouter } from 'expo-router';

const CATEGORIES = ['Hiking', 'Road trips', 'Food', 'Concerts', 'Fitness', 'Photography', 'Museums', 'Festivals'];
// Default discovery point (Death Valley area) until onboarding location setup is wired to the profile API.
const DEFAULT = { lat: 36.24, lng: -116.82, radiusKm: 100 };

function PlanCard({ plan }: { plan: PlanView }) {
  const { colors } = useTheme();
  return (
    <View accessible style={{ backgroundColor: colors.surface, borderRadius: radii.card, padding: spacing.lg, gap: spacing.xs, borderWidth: 1, borderColor: colors.border }}>
      <Text style={[type.cardTitle, { color: colors.text }]}>{plan.title}</Text>
      <Text style={[type.support, { color: colors.textSecondary }]}>{plan.destination} · {new Date(plan.startsAt).toLocaleDateString()}</Text>
      <Text style={[type.meta, { color: colors.highlight }]}>
        {plan.budgetMin != null ? `${plan.currency} ${plan.budgetMin}–${plan.budgetMax ?? '?'} · ` : ''}up to {plan.maxGroupSize} people · Community plan
      </Text>
    </View>
  );
}

export default function Explore() {
  const { colors } = useTheme();
  const router = useRouter();
  const q = useNearbyPlans(DEFAULT.lat, DEFAULT.lng, DEFAULT.radiusKm);
  return (
    <SafeAreaView style={{ flex: 1, backgroundColor: colors.background }}>
      <FlatList
        data={q.data ?? []}
        keyExtractor={(p) => p.id}
        contentContainerStyle={{ padding: spacing.xxl, gap: spacing.lg }}
        refreshing={q.isRefetching}
        onRefresh={() => q.refetch()}
        ListHeaderComponent={
          <View style={{ gap: spacing.md }}>
            <Text style={[type.display, { color: colors.text }]}>Go somewhere. Meet someone.</Text>
            <Text style={[type.body, { color: colors.textSecondary }]}>What do you want to do?</Text>
            <FlatList horizontal showsHorizontalScrollIndicator={false} data={CATEGORIES} keyExtractor={(c) => c}
              contentContainerStyle={{ gap: spacing.sm }} renderItem={({ item }) => <Chip label={item} />} />
          </View>}
        renderItem={({ item }) => <PlanCard plan={item} />}
        ListEmptyComponent={
          q.isLoading ? <Text style={[type.body, { color: colors.textSecondary }]}>Finding experiences…</Text>
          : q.isError ? <EmptyState title="Something went wrong." body={(q.error as Error).message} actionLabel="Try again" onAction={() => q.refetch()} />
          : <EmptyState title="No nearby plans?" body="Create the first one." actionLabel="Create a plan" onAction={() => router.push('/(tabs)/plan')} />}
      />
    </SafeAreaView>
  );
}
