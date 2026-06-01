import type { AuthResponse } from "./types";

export function persistSession(auth: AuthResponse) {
  window.localStorage.setItem("clinicflow.accessToken", auth.accessToken);
  window.localStorage.setItem("clinicflow.refreshToken", auth.refreshToken);
  window.localStorage.setItem("clinicflow.user", JSON.stringify(auth.user));
  window.localStorage.setItem("clinicflow.tenant", JSON.stringify(auth.tenant));
}

export function clearSession() {
  window.localStorage.removeItem("clinicflow.accessToken");
  window.localStorage.removeItem("clinicflow.refreshToken");
  window.localStorage.removeItem("clinicflow.user");
  window.localStorage.removeItem("clinicflow.tenant");
}

export function getStoredUserName() {
  if (typeof window === "undefined") return "";
  const raw = window.localStorage.getItem("clinicflow.user");
  if (!raw) return "";
  try {
    return JSON.parse(raw).name ?? "";
  } catch {
    return "";
  }
}
