import { useState } from "react";

export const BOXES = ["DUELIST", "INITIATOR", "CONTROLLER", "SENTINEL", "FLEX"];

const EMPTY_BOXES = Object.fromEntries(BOXES.map((box) => [box, null]));

// The player's role box first, then Flex, then the first empty box in row order.
function freeBoxFor(boxes, player) {
  return [player.role, "FLEX", ...BOXES].find((box) => BOXES.includes(box) && !boxes[box]);
}

export function useLineup() {
  const [boxes, setBoxes] = useState(EMPTY_BOXES);
  const pickedPlayers = BOXES.map((box) => boxes[box]).filter(Boolean);

  // Returns the box the player went into, or null if nothing changed.
  function add(player, box) {
    const alreadyPicked = pickedPlayers.some((picked) => picked.name === player.name);
    const target = box ?? freeBoxFor(boxes, player);
    if (alreadyPicked || !target) return null;
    setBoxes({ ...boxes, [target]: player });
    return target;
  }

  function remove(box) {
    setBoxes((current) => ({ ...current, [box]: null }));
  }

  // Trades the two boxes, which is a plain move when one of them is empty.
  function move(fromBox, toBox) {
    setBoxes((current) => ({ ...current, [toBox]: current[fromBox], [fromBox]: current[toBox] }));
  }

  function replaceAll(players) {
    const next = { ...EMPTY_BOXES };
    for (const player of players) {
      const box = freeBoxFor(next, player);
      if (box) next[box] = player;
    }
    setBoxes(next);
  }

  return { boxes, pickedPlayers, isFull: pickedPlayers.length === BOXES.length, add, remove, move, replaceAll };
}

export function teamScore(players) {
  if (players.length === 0) return null;
  return players.reduce((total, player) => total + player.rating, 0) / players.length;
}

// How much the team score moves if the player joins, optionally in place of another.
export function scoreEffect(pickedPlayers, player, replacedPlayer) {
  const staying = pickedPlayers.filter((picked) => picked.name !== replacedPlayer?.name);
  return teamScore([...staying, player]) - (teamScore(pickedPlayers) ?? 0);
}
