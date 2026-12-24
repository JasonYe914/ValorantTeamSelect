export const ROUND_COUNT = 9;
export const GROUPS = ["A", "B", "C", "D"];
export const MATCHES_PER_GROUP = 5;

/*
 * The response lists the 34 matches in play order, and these layouts are keyed by that position.
 * "top" says whose row is drawn first: the winner (W) or loser (L) of an earlier match.
 */

// Positions within one group; add the group's first index to get the series index.
export const GROUP_MATCHES = [
  { offset: 0, label: "Opening match 1", round: 1, left: 0, top: 0 },
  { offset: 1, label: "Opening match 2", round: 1, left: 0, top: 84 },
  { offset: 2, label: "Winners match", round: 2, left: 34.8, top: 0, topRow: ["W", 0] },
  { offset: 3, label: "Elimination match", round: 2, left: 34.8, top: 84, topRow: ["L", 0] },
  { offset: 4, label: "Decider match", round: 3, left: 69.7, top: 84, topRow: ["L", 2] },
];
export const GROUP_CARD_WIDTH = 28.5;
export const GROUP_HEIGHT = 150;
export const GROUP_CONNECTORS = [
  [0, 2],
  [1, 2],
  [3, 4],
];

export const PLAYOFF_CARD_WIDTH = 17;
export const PLAYOFF_HEIGHT = 620;
const COLUMN = [0, 20.75, 41.5, 62.25, 83];

export const PLAYOFF_ROUNDS = [
  {
    stage: "UPPER_QUARTERFINAL",
    title: "Upper quarterfinals",
    left: COLUMN[0],
    top: 0,
    matches: [
      { index: 20, round: 4, top: 45, topRow: ["W", 2] },
      { index: 21, round: 4, top: 131, topRow: ["W", 7] },
      { index: 22, round: 4, top: 217, topRow: ["W", 17] },
      { index: 23, round: 4, top: 302, topRow: ["W", 12] },
    ],
  },
  {
    stage: "UPPER_SEMIFINAL",
    title: "Upper semifinals",
    left: COLUMN[1],
    top: 0,
    matches: [
      { index: 26, round: 5, top: 88, topRow: ["W", 20] },
      { index: 27, round: 5, top: 259, topRow: ["W", 22] },
    ],
  },
  {
    stage: "UPPER_FINAL",
    title: "Upper final",
    left: COLUMN[2],
    top: 0,
    matches: [{ index: 30, round: 6, top: 174, topRow: ["W", 26] }],
  },
  {
    stage: "LOWER_ROUND_1",
    title: "Lower round 1",
    left: COLUMN[0],
    top: 423,
    // Match 25 sits above 24 so the lines into the next round stay straight.
    matches: [
      { index: 25, round: 5, top: 468, topRow: ["L", 22] },
      { index: 24, round: 5, top: 554, topRow: ["L", 20] },
    ],
  },
  {
    stage: "LOWER_ROUND_2",
    title: "Lower round 2",
    left: COLUMN[1],
    top: 423,
    matches: [
      { index: 28, round: 6, top: 468, topRow: ["L", 26] },
      { index: 29, round: 6, top: 554, topRow: ["L", 27] },
    ],
  },
  {
    stage: "LOWER_ROUND_3",
    title: "Lower round 3",
    left: COLUMN[2],
    top: 423,
    matches: [{ index: 31, round: 7, top: 511, topRow: ["W", 28] }],
  },
  {
    stage: "LOWER_FINAL",
    title: "Lower final",
    left: COLUMN[3],
    top: 423,
    matches: [{ index: 32, round: 8, top: 511, topRow: ["L", 30] }],
  },
  {
    stage: "GRAND_FINAL",
    title: "Grand final",
    left: COLUMN[4],
    top: 298,
    matches: [{ index: 33, round: 9, top: 343, topRow: ["W", 30] }],
  },
];

export const PLAYOFF_CONNECTORS = [
  [20, 26], [21, 26], [22, 27], [23, 27], [26, 30], [27, 30], [30, 33],
  [25, 28], [24, 29], [28, 31], [29, 31], [31, 32], [32, 33],
];

// The two tags of a match in the order they are drawn. Openings have no earlier match, so the better seed goes first.
export function rowTags(series, index, topRow, teams) {
  const { winnerTag, loserTag } = series[index];
  let topTag;
  if (topRow) {
    const [outcome, source] = topRow;
    topTag = outcome === "W" ? series[source].winnerTag : series[source].loserTag;
  } else {
    topTag = teams[winnerTag].seed < teams[loserTag].seed ? winnerTag : loserTag;
  }
  return [topTag, topTag === winnerTag ? loserTag : winnerTag];
}

export function formatChance(probability) {
  const percent = Math.round(probability * 100);
  if (probability > 0 && percent === 0) return "<1%";
  if (probability < 1 && percent === 100) return ">99%";
  return `${percent}%`;
}
