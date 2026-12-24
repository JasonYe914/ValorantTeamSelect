import { useState } from "react";
import { PlayerFilters } from "./SharedControls";
import { RoleMark } from "./RoleEmblem";
import { ROLE_LABELS, filterPlayers, formatDecimal, formatPercent, formatWhole } from "./players";
import { BOXES } from "./lineup";
import "./PlayersPage.css";

const FIRST_PAGE = 16;
const NEXT_PAGE = 50;

const COLUMNS = [
  { key: "name", label: "Player" },
  { key: "team", label: "Team" },
  { key: "agent", label: "Agent" },
  { key: "rating", label: "Rating", format: formatWhole },
  { key: "acs", label: "ACS", format: formatWhole },
  { key: "kd", label: "K/D", format: formatDecimal },
  { key: "kast", label: "KAST", format: formatPercent },
  { key: "adr", label: "ADR", format: formatWhole },
  { key: "hs", label: "HS", format: formatPercent },
];
const STAT_COLUMNS = COLUMNS.filter((column) => column.format);

function isMissing(value) {
  return value === null || value === undefined;
}

// Missing values stay at the bottom whichever way the column is sorted.
function sortPlayers(players, { key, direction }) {
  return [...players].sort((first, second) => {
    const a = first[key];
    const b = second[key];
    if (isMissing(a) || isMissing(b)) return Number(isMissing(a)) - Number(isMissing(b));
    const order = typeof a === "string" ? a.localeCompare(b, undefined, { sensitivity: "base" }) : a - b;
    return direction === "ascending" ? order : -order;
  });
}

export default function PlayersPage({ players, lineup }) {
  const [search, setSearch] = useState("");
  const [role, setRole] = useState("ALL");
  const [sort, setSort] = useState({ key: "rating", direction: "descending" });
  const [visibleCount, setVisibleCount] = useState(FIRST_PAGE);
  const [announcement, setAnnouncement] = useState("");
  const [addedBox, setAddedBox] = useState(null);

  const matches = sortPlayers(filterPlayers(players, search, role), sort);
  const pickedNames = new Set(lineup.pickedPlayers.map((player) => player.name));

  function changeSearch(value) {
    setSearch(value);
    setVisibleCount(FIRST_PAGE);
  }

  function changeRole(value) {
    setRole(value);
    setVisibleCount(FIRST_PAGE);
  }

  // Numbers start from the highest and text from A; selecting the same column again reverses it.
  function sortBy({ key, format }) {
    const firstDirection = format ? "descending" : "ascending";
    const reversed = sort.direction === "ascending" ? "descending" : "ascending";
    setSort({ key, direction: sort.key === key ? reversed : firstDirection });
  }

  function addPlayer(player) {
    const box = lineup.add(player);
    if (!box) return;
    setAddedBox(box);
    setAnnouncement(`${player.name} added to ${ROLE_LABELS[box]}.`);
  }

  return (
    <div className="players-page">
      <div className="players-title">
        <h1>Player stats</h1>
        <p>
          {matches.length} {matches.length === 1 ? "player" : "players"}. Select a column to sort.
        </p>
      </div>

      <div className="players-controls">
        <PlayerFilters
          search={search}
          onSearchChange={changeSearch}
          role={role}
          onRoleChange={changeRole}
        />
        <div className="your-five">
          <h2>Your five</h2>
          <ul>
            {BOXES.map((box) => {
              const player = lineup.boxes[box];
              return (
                <li key={box} className={addedBox === box ? "snap" : undefined} data-role={player ? box : undefined}>
                  <span className="visually-hidden">{ROLE_LABELS[box]}: </span>
                  {player ? player.name : "Empty"}
                </li>
              );
            })}
          </ul>
        </div>
      </div>

      {lineup.isFull && <p className="players-note">Your five is full. Use Swap on the Team page to change a player.</p>}

      {matches.length === 0 ? (
        <div className="players-none">
          <p role="status">No players match your search.</p>
          <button
            type="button"
            className="button"
            onClick={() => {
              changeSearch("");
              changeRole("ALL");
            }}
          >
            Clear filters
          </button>
        </div>
      ) : (
        <div className="table-scroll" role="region" aria-label="Player stats table" tabIndex={0}>
          <table className="players-table" aria-label="Player stats">
            <thead>
              <tr>
                {COLUMNS.map((column) => (
                  <th
                    key={column.key}
                    scope="col"
                    className={column.format ? "numeric" : undefined}
                    aria-sort={sort.key === column.key ? sort.direction : undefined}
                  >
                    <button type="button" onClick={() => sortBy(column)}>
                      {column.label}
                      {sort.key === column.key && (
                        <span aria-hidden="true">{sort.direction === "ascending" ? " ↑" : " ↓"}</span>
                      )}
                    </button>
                  </th>
                ))}
                <th scope="col">
                  <span className="visually-hidden">Add to your five</span>
                </th>
              </tr>
            </thead>
            <tbody>
              {matches.slice(0, visibleCount).map((player) => {
                const picked = pickedNames.has(player.name);
                const blocked = picked || lineup.isFull;
                return (
                  <tr key={player.name} className={picked ? "picked" : undefined}>
                    <th scope="row">{player.name}</th>
                    <td>{player.team ?? "–"}</td>
                    <td>
                      <span className="agent">
                        <RoleMark role={player.role} />
                        {player.agent ?? "–"}
                      </span>
                    </td>
                    {STAT_COLUMNS.map((column) => (
                      <td key={column.key} className={`numeric stat-${column.key}`}>
                        {column.format(player[column.key])}
                      </td>
                    ))}
                    <td className="row-action">
                      {/* aria-disabled rather than disabled, so keyboard focus stays put after adding. */}
                      <button
                        type="button"
                        className="button button-small"
                        aria-disabled={blocked}
                        aria-label={picked ? `Picked ${player.name}` : `Add ${player.name}`}
                        onClick={() => !blocked && addPlayer(player)}
                      >
                        {picked ? "Picked" : "Add"}
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}

      {matches.length > visibleCount && (
        <button type="button" className="button show-more-rows" onClick={() => setVisibleCount(visibleCount + NEXT_PAGE)}>
          Show more players
        </button>
      )}
      <p className="visually-hidden" aria-live="polite">
        {announcement}
      </p>
    </div>
  );
}
