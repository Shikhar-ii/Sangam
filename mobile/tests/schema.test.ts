import { createPlanSchema } from '@/features/plans/schema';
import { contrast } from '@/theme/contrast';
import { palettes } from '@/theme/tokens';

const base = { title: 'Death Valley Weekend Escape', categorySlug: 'road-trips', destination: 'Death Valley, CA', approxLat: 36.2, approxLng: -116.8,
  startsAt: new Date(Date.now() + 864e5).toISOString(), timeZone: 'America/Los_Angeles', maxGroupSize: 4 };

describe('createPlanSchema', () => {
  it('accepts a valid plan', () => expect(createPlanSchema.safeParse(base).success).toBe(true));
  it('rejects past start times', () => expect(createPlanSchema.safeParse({ ...base, startsAt: '2020-01-01T00:00:00Z' }).success).toBe(false));
  it('rejects groups smaller than 2', () => expect(createPlanSchema.safeParse({ ...base, maxGroupSize: 1 }).success).toBe(false));
  it('rejects inverted budgets', () => expect(createPlanSchema.safeParse({ ...base, budgetMin: 200, budgetMax: 100 }).success).toBe(false));
});

describe('palette contrast (WCAG AA body text = 4.5)', () => {
  for (const scheme of ['dark', 'light'] as const) {
    const p = palettes[scheme];
    it(`${scheme}: text on background`, () => expect(contrast(p.text, p.background)).toBeGreaterThanOrEqual(4.5));
    it(`${scheme}: secondary text on surface`, () => expect(contrast(p.textSecondary, p.surface)).toBeGreaterThanOrEqual(4.5));
    it(`${scheme}: accent button label`, () => expect(contrast(p.onAccent, p.buttonFill)).toBeGreaterThanOrEqual(4.5));
  }
});
