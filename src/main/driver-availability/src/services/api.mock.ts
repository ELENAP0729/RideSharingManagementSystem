import type { IScheduleApi } from './api.types';
import type { AvailabilityPayload } from '../domain/availability';

function keyFor(driverId: string) {
  return `weeklyAvailability-payload-v2-${driverId}`;
}

export class MockScheduleApi implements IScheduleApi {
  async getAvailability(driverId: string): Promise<AvailabilityPayload | null> {
    const raw = localStorage.getItem(keyFor(driverId));
    if (!raw) return null;
    try { return JSON.parse(raw) as AvailabilityPayload; }
    catch { return null; }
  }

  async upsertAvailability(driverId: string, payload: AvailabilityPayload): Promise<void> {
    localStorage.setItem(keyFor(driverId), JSON.stringify(payload));
  }
}
