import type { IScheduleApi } from './api.types';
import { MockScheduleApi } from './api.mock';
import { RestScheduleApi } from './api.rest';

let instance: IScheduleApi | null = null;

export function getScheduleApi(): IScheduleApi {
  if (instance) return instance;
  const mode = (import.meta.env.VITE_API_MODE || 'mock').toLowerCase();
  instance = mode === 'rest' ? new RestScheduleApi() : new MockScheduleApi();
  return instance;
}
