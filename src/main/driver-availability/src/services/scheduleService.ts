import type { WeeklyAvailability, DayKey, AvailabilityPayload, TimeWindow } from '../domain/availability';
import { getScheduleApi } from './api.factory';

const DAYS: DayKey[] = ['MON','TUE','WED','THU','FRI','SAT','SUN'];

function weeklyBlank(): WeeklyAvailability {
  return Object.fromEntries(DAYS.map(d => [d, []])) as WeeklyAvailability;
}

/** Payload -> weekly arrays (multi-windows per day) */
function toWeekly(p: AvailabilityPayload): WeeklyAvailability {
  const base = weeklyBlank();
  p.windows?.forEach(w => {
    if (base[w.dayOfWeek]) {
      base[w.dayOfWeek].push({ start: w.start, end: w.end });
    }
  });
  // sort each day's windows by start
  DAYS.forEach(d => base[d].sort((a, b) => a.start.localeCompare(b.start)));
  return base;
}

/** Weekly arrays -> payload */
function toPayload(tz: string, weekly: WeeklyAvailability): AvailabilityPayload {
  const windows: AvailabilityPayload['windows'] = [];
  for (const day of DAYS) {
    for (const win of weekly[day]) {
      windows.push({ dayOfWeek: day, start: win.start, end: win.end });
    }
  }
  return { timezone: tz, windows };
}

export async function fetchWeeklyAvailability(driverId: string): Promise<WeeklyAvailability | null> {
  const api = getScheduleApi();
  const payload = await api.getAvailability(driverId);
  return payload ? toWeekly(payload) : null;
}

export async function saveWeeklyAvailability(driverId: string, tz: string, weekly: WeeklyAvailability): Promise<void> {
  const api = getScheduleApi();
  const payload = toPayload(tz, weekly);
  await api.upsertAvailability(driverId, payload);
}
