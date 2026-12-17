// Empty by default: requests go to "/api/..." and the Vite dev server proxies them
// to the backend. Set VITE_API_URL only if you host the backend elsewhere.
const API_URL = import.meta.env.VITE_API_URL || "";

const BACKEND_DOWN =
  "The SMAYA backend is not running. Start it with start.bat (Windows) or ./start.sh (Mac/Linux).";

async function request(path) {
  let response;
  try {
    response = await fetch(`${API_URL}${path}`);
  } catch {
    throw new Error(BACKEND_DOWN);
  }

  if (!response.ok) {
    // The Vite proxy answers 500/502/504 with an empty body when the backend is down.
    const message = (await response.text().catch(() => "")).trim();
    if (!message && response.status >= 500) {
      throw new Error(BACKEND_DOWN);
    }
    throw new Error(message || "Request failed");
  }
  return response;
}

export async function searchFile(query) {
  const response = await request(`/api/search?q=${encodeURIComponent(query.trim())}`);
  return response.json(); // { results, partial, tookMs }
}

export async function openFile(path) {
  const response = await request(`/api/open?path=${encodeURIComponent(path)}`);
  return response.text();
}
