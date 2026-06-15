export type DayKey = 'MON'|'TUE'|'WED'|'THU'|'FRI'|'SAT'|'SUN';

export interface DayAvailability {
  enabled: boolean;
  start: string; // "HH:mm"
  end: string;   // "HH:mm"
}

export type WeeklyAvailability = Record<DayKey, DayAvailability>;

export interface AvailabilityPayload {
  timezone: string; // e.g. "Australia/Melbourne"
  windows: {
    dayOfWeek: DayKey; //
    start: string;     // "HH:mm"
    end: string;       // "HH:mm"
  }[];
}
