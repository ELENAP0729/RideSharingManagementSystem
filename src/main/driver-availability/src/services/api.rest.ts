

import { http } from './http';
import type { IScheduleApi } from './api.types';
import type { AvailabilityPayload } from '../domain/availability';

export class RestScheduleApi implements IScheduleApi {
  async getAvailability(driverId: string): Promise<AvailabilityPayload | null> {
    const res = await http.get(`/api/drivers/${encodeURIComponent(driverId)}/availability`);
    return res.data as AvailabilityPayload;
  }

  async upsertAvailability(driverId: string, payload: AvailabilityPayload): Promise<void> {
    await http.put(`/api/drivers/${encodeURIComponent(driverId)}/availability`, payload);
  }
}
