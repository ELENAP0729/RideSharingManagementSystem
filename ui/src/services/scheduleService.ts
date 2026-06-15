import type { WeeklyAvailability, DayKey, AvailabilityPayload } from '../availability.tsx';
import { apiClientObject } from '../tokenManagement.ts';

const DAYS: DayKey[] = ['MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY'];

function weeklyBlank(): WeeklyAvailability {
  return Object.fromEntries(DAYS.map(d => [d, []])) as WeeklyAvailability;
}

/** Map API response to internal AvailabilityPayload */
function mapApiResponseToPayload(apiRes: { startTime: string; endTime: string; day: string }[]): AvailabilityPayload {
  const windows = apiRes.map(w => ({
    dayOfWeek: w.day as DayKey,
    start: w.startTime,
    end: w.endTime,
  }));
  return { timezone: 'UTC', windows }; // or get timezone from elsewhere if needed
}

/** Payload -> weekly arrays */
function toWeekly(p: AvailabilityPayload): WeeklyAvailability {
  const base = weeklyBlank();
  p.windows?.forEach(w => {
    if (base[w.dayOfWeek]) {
      base[w.dayOfWeek].push({ start: w.start, end: w.end });
    }
  });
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

export function getScheduleApi() {
  return {
    async getAvailability(driverId: string): Promise<AvailabilityPayload | null> {
        try {
          const res = await apiClientObject.doCall('/driver/schedule', 'GET');

          // res is already a JS object (or array)
          // If API returns a single object instead of an array, wrap it
          const apiRes: { startTime: string; endTime: string; day: string }[] =
            Array.isArray(res) ? res : [res];

          console.log('get availability response: ', apiRes);
          return mapApiResponseToPayload(apiRes);
        } catch (err) {
          console.error('Failed to fetch availability', err);
          return null;
        }
      },

    async upsertAvailability(driverId: string, payload: AvailabilityPayload): Promise<void> {
      try {
        await apiClientObject.doCall('/driver/schedule', 'POST', payload);
      } catch (err) {
        console.error('Failed to save availability', err);
        throw err;
      }
    },
  };
}



/** Wrapper functions */
export async function fetchWeeklyAvailability(driverId: string): Promise<WeeklyAvailability | null> {
  const api = getScheduleApi();
  const payload = await api.getAvailability(driverId);
  console.log('payload after api.getAvailability', payload);
  return payload ? toWeekly(payload) : null;
}

export async function saveWeeklyAvailability(
  driverId: string,
  tz: string,
  weekly: WeeklyAvailability
): Promise<void> {
  const api = getScheduleApi();
  const payload = toPayload(tz, weekly);
  console.log('POST payload: ', payload);
  await api.upsertAvailability(driverId, payload);
}

