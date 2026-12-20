import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '@/services/api';
import { CreatePlanInput } from './schema';

export type PlanView = {
  id: string; title: string; description?: string; categorySlug: string; destination: string;
  startsAt: string; timeZone: string; budgetMin?: number; budgetMax?: number; currency: string; maxGroupSize: number; status: string;
};

export const useNearbyPlans = (lat: number, lng: number, radiusKm: number) =>
  useQuery({ queryKey: ['plans', 'nearby', lat, lng, radiusKm], queryFn: () => api<PlanView[]>(`/plans/nearby?lat=${lat}&lng=${lng}&radiusKm=${radiusKm}`) });

export function useCreateAndPublishPlan() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: CreatePlanInput) => {
      const draft = await api<PlanView>('/plans', { method: 'POST', body: JSON.stringify(input) });
      return api<PlanView>(`/plans/${draft.id}/publish`, { method: 'POST' });
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: ['plans'] }),
  });
}
