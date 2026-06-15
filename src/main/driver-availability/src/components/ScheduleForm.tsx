import { useEffect, useMemo, useState } from 'react';
import { useForm, Controller, useFieldArray, useWatch } from 'react-hook-form';
import { z } from 'zod';
import { zodResolver } from '@hookform/resolvers/zod';
import clsx from 'classnames';

import type { WeeklyAvailability, DayKey, TimeWindow } from '../domain/availability';
import { fetchWeeklyAvailability, saveWeeklyAvailability } from '../services/scheduleService';

const DAYS: { key: DayKey; label: string }[] = [
  { key: 'MON', label: 'Monday' },
  { key: 'TUE', label: 'Tuesday' },
  { key: 'WED', label: 'Wednesday' },
  { key: 'THU', label: 'Thursday' },
  { key: 'FRI', label: 'Friday' },
  { key: 'SAT', label: 'Saturday' },
  { key: 'SUN', label: 'Sunday' },
];

const timeWindowSchema = z.object({
  start: z.string().regex(/^\d{2}:\d{2}$/, 'Time must be HH:mm'),
  end: z.string().regex(/^\d{2}:\d{2}$/, 'Time must be HH:mm'),
}).refine(v => v.start < v.end, {
  message: 'End time must be after start time',
  path: ['end'],
});

const weeklySchema = z.object({
  driverId: z.string().min(1, 'Driver ID is required'),
  timezone: z.string().min(1, 'Timezone is required'),
  weekly: z.object({
    MON: z.array(timeWindowSchema),
    TUE: z.array(timeWindowSchema),
    WED: z.array(timeWindowSchema),
    THU: z.array(timeWindowSchema),
    FRI: z.array(timeWindowSchema),
    SAT: z.array(timeWindowSchema),
    SUN: z.array(timeWindowSchema),
  }),
})
.refine(v => Object.values(v.weekly).some(arr => arr.length > 0), {
  path: ['weekly'],
  message: 'Please add at least one time window this week',
})
.superRefine((v, ctx) => {
  // per-day overlap check
  for (const { key, label } of DAYS) {
    const arr = [...v.weekly[key]];
    arr.sort((a, b) => a.start.localeCompare(b.start));
    for (let i = 0; i < arr.length - 1; i++) {
      const cur = arr[i], next = arr[i+1];
      if (!(cur.end <= next.start)) {
        ctx.addIssue({
          code: z.ZodIssueCode.custom,
          path: ['weekly', key],
          message: `Time windows overlap on ${label}`,
        });
        break;
      }
    }
  }
});

type FormValues = z.infer<typeof weeklySchema>;

const emptyWeek = (): WeeklyAvailability => ({
  MON: [], TUE: [], WED: [], THU: [], FRI: [], SAT: [], SUN: [],
});

export function ScheduleForm() {
  const [loading, setLoading] = useState(true);
  const [serverError, setServerError] = useState<string | null>(null);
  const [saved, setSaved] = useState(false);

  const tzDetected = useMemo(
    () => Intl.DateTimeFormat().resolvedOptions().timeZone ?? 'Australia/Melbourne', []
  );

  const {
    control,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(weeklySchema),
    defaultValues: {
      driverId: 'driver-1',
      timezone: tzDetected,
      weekly: emptyWeek(),
    },
    mode: 'onChange',
    reValidateMode: 'onChange',
  });

  const driverId = useWatch({ control, name: 'driverId' });
  const timezone = useWatch({ control, name: 'timezone' });

  // 7 day field arrays
  const fa = {
    MON: useFieldArray({ control, name: 'weekly.MON' }),
    TUE: useFieldArray({ control, name: 'weekly.TUE' }),
    WED: useFieldArray({ control, name: 'weekly.WED' }),
    THU: useFieldArray({ control, name: 'weekly.THU' }),
    FRI: useFieldArray({ control, name: 'weekly.FRI' }),
    SAT: useFieldArray({ control, name: 'weekly.SAT' }),
    SUN: useFieldArray({ control, name: 'weekly.SUN' }),
  } as const;

  // Load availability when driverId changes
  useEffect(() => {
    (async () => {
      if (!driverId) return;
      setLoading(true);
      setServerError(null);
      setSaved(false);
      try {
        const existing = await fetchWeeklyAvailability(driverId);
        reset({
          driverId,
          timezone: timezone || tzDetected,
          weekly: existing ?? emptyWeek(),
        }, { keepDefaultValues: false });
      } catch {
        setServerError('Failed to load availability. Please try again.');
      } finally {
        setLoading(false);
      }
    })();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [driverId]);

  const onSubmit = async (values: FormValues) => {
    setServerError(null);
    setSaved(false);
    try {
      await saveWeeklyAvailability(values.driverId, values.timezone, values.weekly);
      setSaved(true);
      setTimeout(() => setSaved(false), 2500);
    } catch (e: any) {
      const msg = e?.response?.data?.message || e?.message || 'Save failed. Please try again.';
      setServerError(msg);
    }
  };

  if (loading) return <div className="card"><p>Loading…</p></div>;

  const weeklyError = (errors as any)?.weekly?.message as string | undefined;

  return (
    <form className="card" onSubmit={handleSubmit(onSubmit)} noValidate>
      <h2>Weekly Availability</h2>

      {serverError && <div className="alert error">❌ {serverError}</div>}
      {saved && <div className="alert success">✅ Saved successfully</div>}
      {weeklyError && <div className="alert error">❌ {weeklyError}</div>}

      {/* Driver ID */}
      <Controller
        name="driverId"
        control={control}
        render={({ field }) => (
          <div className="field">
            <label>Driver ID</label>
            <input type="text" {...field} aria-invalid={!!errors.driverId} />
            {errors.driverId && <span className="err">{errors.driverId.message as string}</span>}
          </div>
        )}
      />

      {/* Timezone */}
      <Controller
        name="timezone"
        control={control}
        render={({ field }) => (
          <div className="field">
            <label>Timezone</label>
            <input type="text" {...field} aria-invalid={!!errors.timezone} />
            {errors.timezone && <span className="err">{errors.timezone.message as string}</span>}
          </div>
        )}
      />

      {/* Days */}
      <div className="days">
        {DAYS.map(({ key, label }) => (
          <div key={key} className="day-section">
            <div className="day-header">
              <div className="day-title">{label}</div>
              <button
                type="button"
                className="btn ghost"
                onClick={() => fa[key].append({ start: '09:00', end: '17:00' } as TimeWindow)}
              >
                + Add window
              </button>
            </div>

            {/* day-level overlap error */}
            {(errors as any)?.weekly?.[key]?.message && (
              <div className="alert error compact">
                {(errors as any).weekly[key].message as string}
              </div>
            )}

            {fa[key].fields.length === 0 && (
              <div className="muted small">No windows for this day.</div>
            )}

            {fa[key].fields.map((f, idx) => (
              <div key={f.id} className="window-row">
                <Controller
                  name={`weekly.${key}.${idx}.start`}
                  control={control}
                  render={({ field }) => (
                    <div className="cell">
                      <label className="sr-only">Start</label>
                      <input
                        type="time"
                        {...field}
                        step={900}
                        className={clsx({ invalid: !!(errors as any)?.weekly?.[key]?.[idx]?.start })}
                        aria-invalid={!!(errors as any)?.weekly?.[key]?.[idx]?.start}
                      />
                      {(errors as any)?.weekly?.[key]?.[idx]?.start && (
                        <span className="err">
                          {(errors as any).weekly[key][idx].start.message as string}
                        </span>
                      )}
                    </div>
                  )}
                />

                <Controller
                  name={`weekly.${key}.${idx}.end`}
                  control={control}
                  render={({ field }) => (
                    <div className="cell">
                      <label className="sr-only">End</label>
                      <input
                        type="time"
                        {...field}
                        step={900}
                        className={clsx({ invalid: !!(errors as any)?.weekly?.[key]?.[idx]?.end })}
                        aria-invalid={!!(errors as any)?.weekly?.[key]?.[idx]?.end}
                      />
                      {(errors as any)?.weekly?.[key]?.[idx]?.end && (
                        <span className="err">
                          {(errors as any).weekly[key][idx].end.message as string}
                        </span>
                      )}
                    </div>
                  )}
                />

                <button
                  type="button"
                  className="btn danger"
                  onClick={() => fa[key].remove(idx)}
                  aria-label="Remove window"
                  title="Remove window"
                >
                  ✕
                </button>
              </div>
            ))}
          </div>
        ))}
      </div>

      <div className="actions">
        <button type="submit" disabled={isSubmitting}>
          {isSubmitting ? 'Saving…' : 'Save'}
        </button>
      </div>
    </form>
  );
}
