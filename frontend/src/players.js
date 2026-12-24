import { useEffect, useState } from "react";
import { fetchPlayers, fetchRatings } from "./api";

export const ROLES = ["DUELIST", "INITIATOR", "CONTROLLER", "SENTINEL"];

export const ROLE_LABELS = {
  DUELIST: "Duelist",
  INITIATOR: "Initiator",
  CONTROLLER: "Controller",
  SENTINEL: "Sentinel",
  FLEX: "Flex",
  UNKNOWN: "Flex",
};

export const ROLE_PLURALS = {
  DUELIST: "Duelists",
  INITIATOR: "Initiators",
  CONTROLLER: "Controllers",
  SENTINEL: "Sentinels",
};

const LOADING = { players: [], status: "loading", error: "" };

// Ratings arrive sorted from highest to lowest, and the joined list keeps that order.
function joinByName(stats, ratings) {
  const statsByName = new Map(stats.map((player) => [player.name, player]));
  return ratings
    .filter((rated) => statsByName.has(rated.name))
    .map((rated) => ({ ...statsByName.get(rated.name), ...rated }));
}

export function usePlayers() {
  const [state, setState] = useState(LOADING);
  const [attempt, setAttempt] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    setState(LOADING);
    Promise.all([fetchPlayers(controller.signal), fetchRatings(controller.signal)])
      .then(([stats, ratings]) => {
        setState({ players: joinByName(stats, ratings), status: "ready", error: "" });
      })
      .catch((error) => {
        if (!controller.signal.aborted) {
          setState({ players: [], status: "error", error: error.message });
        }
      });
    return () => controller.abort();
  }, [attempt]);

  return { ...state, retry: () => setAttempt((previous) => previous + 1) };
}

export function filterPlayers(players, search, role) {
  const term = search.trim().toLowerCase();
  return players.filter(
    (player) =>
      (role === "ALL" || player.role === role) &&
      [player.name, player.team, player.agent].some((value) => value?.toLowerCase().includes(term))
  );
}

function formatOrDash(value, format) {
  return value === null || value === undefined ? "–" : format(value);
}

// For ratings, ACS and ADR.
export function formatWhole(value) {
  return formatOrDash(value, (number) => String(Math.round(number)));
}

export function formatDecimal(value) {
  return formatOrDash(value, (number) => number.toFixed(2));
}

// KAST and HS are stored as fractions.
export function formatPercent(value) {
  return formatOrDash(value, (fraction) => `${Math.round(fraction * 100)}%`);
}
