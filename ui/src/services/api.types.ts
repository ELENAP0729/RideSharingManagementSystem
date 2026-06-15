

import type { AvailabilityPayload } from '../availability';

export interface IScheduleApi {
  getAvailability(driverId: string): Promise<AvailabilityPayload | null>;
  upsertAvailability(driverId: string, payload: AvailabilityPayload): Promise<void>;
}
