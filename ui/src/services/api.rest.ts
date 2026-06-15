

// @ts-ignore
import { http } from './http.ts';
import type { IScheduleApi } from './api.types.ts';
import type { AvailabilityPayload } from '../availability.tsx';
// @ts-ignore
import { mapToAvailabilityPayload } from '../availability.tsx';


const BASE_URL = process.env.REACT_APP_API_BASE_URL || 'http://localhost:8080/rideShare_war';
const DRIVER_ID = '1'; // hardcoded

export class RestScheduleApi implements IScheduleApi {
  async getAvailability(driverId: string): Promise<AvailabilityPayload | null> {
    console.log("requesting");
    const res = await http.get(`${BASE_URL}/driver/schedule`, { params: { userID: DRIVER_ID } });
    console.log("data:", res.data);
    const payload = mapToAvailabilityPayload(res.data);
    console.log("availability payload:", payload);
    return payload as AvailabilityPayload;
  }

  async upsertAvailability(driverId: string, payload: AvailabilityPayload): Promise<void> {
    await http.post(`${BASE_URL}/schedule`, payload, { params: { userID: DRIVER_ID } });
  }
}


export interface LoginRequest {
  username: string;
  password: string;
}

export interface LoginResponse {
  data :
          {
            accessToken: string;
            type: string
          }
  status: Number;
}

export class RestAuthApi {
  async login(credentials: LoginRequest): Promise<LoginResponse> {
    const res = await http.post(`${BASE_URL}/auth/token`, credentials);

    return res as LoginResponse;
  }
}