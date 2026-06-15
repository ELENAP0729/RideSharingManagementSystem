export type DayKey = 'MONDAY'|'TUESDAY'|'WEDNESDAY'|'THURSDAY'|'FRIDAY'|'SATURDAY'|'SUNDAY';

export interface DayAvailability {
  enabled: boolean;
  start: string; // "HH:mm"
  end: string;   // "HH:mm"
}

export type WeeklyAvailability = Record<DayKey, DayAvailability>;

export interface AvailabilityPayload {
  userID?: string;
  timezone: string; // e.g. "Australia/Melbourne"
  windows: {
    dayOfWeek: DayKey; // 若后端想要 MONDAY 等，届时只需在适配层转换
    start: string;     // "HH:mm"
    end: string;       // "HH:mm"
  }[];
}
// intermediate data type which is converted to availability payload, ultimately we need to get rid of this 
export interface BackendResponse {
  userID: number;
  timeBlocks: {
    startTime: string; 
    endTime: string;   
    day: string;       
  }[];
}

export function mapToAvailabilityPayload(
  response: BackendResponse,
  // not a field in backend
  timezone: string = "Australia/Melbourne"
): AvailabilityPayload {
  return {
    timezone,
    windows: response.timeBlocks.map(block => ({
      dayOfWeek: block.day as DayKey,
      // truncation
      start: block.startTime.slice(0, 5), 
      end: block.endTime.slice(0, 5),     
    }))
  };
}
/*
{userID: 1, timeBlocks: Array(2)}
timeBlocks: Array(2)0: {startTime: '08:00:00', endTime: '12:00:00', day: 'MONDAY'}1: {startTime: '14:00:00', endTime: '18:00:00', day: 'TUESDAY'}length: 2[[Prototype]]

*/