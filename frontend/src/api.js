const API_BASE = "http://localhost:7070/api/v1";
const CHAMPIONS = "/tournament/champions-2025";

async function request(path, { signal, body } = {}) {
  const options = body
    ? { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body), signal }
    : { signal };

  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, options);
  } catch (error) {
    if (error.name === "AbortError") throw error;
    throw new Error("Can't reach the server on port 7070. Check that the backend is running, then try again.");
  }
  if (!response.ok) {
    throw new Error(`The server returned an error (${response.status}). Try again.`);
  }
  return response.json();
}

export function fetchPlayers(signal) {
  return request("/vl/search", { signal });
}

export function fetchRatings(signal) {
  return request("/team/ratings", { signal });
}

export function fetchRandomTeam(signal) {
  return request("/team/random", { signal });
}

export function fetchChampionsTeams(signal) {
  return request(`${CHAMPIONS}/teams`, { signal });
}

export function simulateChampions({ playerNames, replaceTeam, runs }, signal) {
  return request(`${CHAMPIONS}/simulate`, { body: { playerNames, replaceTeam, runs }, signal });
}
