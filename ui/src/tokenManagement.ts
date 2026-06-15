const CONTENT_TYPE_APPLICATION_JSON = "application/json";
const STORAGE_ITEM_ACCESS_TOKEN = "accessToken";
const STORAGE_ITEM_TOKEN_TYPE = "tokenType";
const ROLE_TYPE = "roleType";

function setTokenInStorage(token: { accessToken: string; type?: string }) {
  sessionStorage.setItem(STORAGE_ITEM_ACCESS_TOKEN, token.accessToken);
  sessionStorage.setItem(STORAGE_ITEM_TOKEN_TYPE, token.type || "Bearer");
}

export function setRoleType(roleType: string) {
  sessionStorage.setItem(ROLE_TYPE, roleType);
}

export function getRoleType() {
  return sessionStorage.getItem(ROLE_TYPE);
}

function getTokenFromStorage() {
  const accessToken = sessionStorage.getItem(STORAGE_ITEM_ACCESS_TOKEN);
  const tokenType = sessionStorage.getItem(STORAGE_ITEM_TOKEN_TYPE) || "Bearer";
  return { accessToken, tokenType };
}

const BASE_URL =
  process.env.REACT_APP_API_BASE_URL; 
export class ApiClient {
  baseUrl: string;

  constructor(baseUrl: string = BASE_URL) {
    this.baseUrl = baseUrl;
  }

 
  async login(username: string, password: string) {
    console.log(`fetch from ${this.baseUrl}/auth/token`);
    const res = await fetch(`${this.baseUrl}/auth/token`, {
      method: "POST",
      headers: {
        "Content-Type": CONTENT_TYPE_APPLICATION_JSON,
        Accept: CONTENT_TYPE_APPLICATION_JSON,
      },
      body: JSON.stringify({ username, password }),
      credentials: "include", 
    });

    if (!res.ok) {
      throw new Error(`Login failed: ${res.status} ${res.statusText}`);
    }

    const token = await res.json();
    setTokenInStorage(token);
    return token;
  }


  private async refreshToken(signal?: AbortSignal) {
    console.log(`fetch from ${this.baseUrl}/auth/token`);
  const { accessToken } = getTokenFromStorage();
  if (!accessToken) throw new Error("No access token to refresh");
  console.log(accessToken);
  const res = await fetch(`${this.baseUrl}/auth/token`, {
    method: "PUT",
    headers: {
      "Content-Type": CONTENT_TYPE_APPLICATION_JSON,
      Accept: CONTENT_TYPE_APPLICATION_JSON,
    },
    credentials: "include",
    signal,
    body: JSON.stringify({ accessToken }),
  });

  if (!res.ok) {
    throw new Error(`Token refresh failed: ${res.status} ${res.statusText}`);
  }

  const token = await res.json();
  setTokenInStorage(token);
  return token;
}


  private buildQueryString(queryParams?: Record<string, any>): string {
    if (!queryParams || Object.keys(queryParams).length === 0) return "";
    const params = new URLSearchParams();
    Object.entries(queryParams).forEach(([key, value]) => {
      if (value !== undefined && value !== null) {
        params.append(key, String(value));
      }
    });
    return `?${params.toString()}`;
  }


  public async doCall(
    path: string,
    method: string,
    data?: any,
    signal?: AbortSignal,
    queryParams?: Record<string, any>,
    retry: boolean = true // only retry once
  ) {
    const { accessToken, tokenType } = getTokenFromStorage();

    const headers: Record<string, string> = {
      "Content-Type": CONTENT_TYPE_APPLICATION_JSON,
      Accept: CONTENT_TYPE_APPLICATION_JSON,
    };

    if (accessToken) {
      headers.Authorization = `${tokenType} ${accessToken}`;
    }

    const body = data ? JSON.stringify(data) : undefined;
    const url = `${this.baseUrl}${path}${this.buildQueryString(queryParams)}`;

    const res = await fetch(url, {
      method,
      headers,
      body,
      signal,
      credentials: "include",
    });

    if (res.status === 401 && retry) {
      await this.refreshToken(signal);
      return this.doCall(path, method, data, signal, queryParams, false);
    }

    if (!res.ok) {
      throw new Error(
        `expecting success from API for ${method} ${path} but got ${res.status}: ${res.statusText}`
      );
    }

    const contentType = res.headers.get("Content-Type") || "";
    if (contentType.includes("application/json")) {
      return res.json();
    } else {
      return { body: await res.text() };
    }
  }
}

export const apiClientObject = new ApiClient();
