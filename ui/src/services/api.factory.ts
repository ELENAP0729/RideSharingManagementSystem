import type { IScheduleApi } from './api.types.ts';
// import { MockScheduleApi } from './api.mock.ts';
// @ts-ignore
import { RestScheduleApi } from './api.rest.ts';

let instance: IScheduleApi | null = null;

export function getScheduleApi(): IScheduleApi {
  /*if (instance) return instance;
  const mode = ("http://localhost:3000" || 'mock').toLowerCase();
  instance = mode === 'rest' ? new RestScheduleApi() : new MockScheduleApi();*/

  return new RestScheduleApi();
}
