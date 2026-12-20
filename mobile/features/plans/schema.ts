import { z } from 'zod';

export const createPlanSchema = z.object({
  title: z.string().trim().min(3, 'Give your plan a title (3+ characters).').max(120),
  description: z.string().max(4000).optional(),
  categorySlug: z.string().min(1, 'Pick an activity.'),
  destination: z.string().trim().min(2, 'Where is this happening?'),
  approxLat: z.number().min(-90).max(90),
  approxLng: z.number().min(-180).max(180),
  startsAt: z.string().refine((v) => !Number.isNaN(Date.parse(v)) && Date.parse(v) > Date.now(), 'Choose a time in the future.'),
  timeZone: z.string().min(1),
  budgetMin: z.number().int().nonnegative().optional(),
  budgetMax: z.number().int().nonnegative().optional(),
  currency: z.string().regex(/^[A-Z]{3}$/).default('USD'),
  maxGroupSize: z.number().int().min(2, 'At least 2 people.').max(50),
  requiresApproval: z.boolean().default(true),
}).refine((v) => v.budgetMin == null || v.budgetMax == null || v.budgetMax >= v.budgetMin,
  { path: ['budgetMax'], message: 'Max budget must be at least the minimum.' });

export type CreatePlanInput = z.infer<typeof createPlanSchema>;
