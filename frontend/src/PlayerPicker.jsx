import { useState } from "react";
import { PlayerFilters, StatusMessage } from "./SharedControls";
import { RoleMark } from "./RoleEmblem";
import { filterPlayers, formatWhole } from "./players";
import { scoreEffect } from "./lineup";

const FIRST_PAGE = 9;
const NEXT_PAGE = 50;

function formatEffect(effect) {
  const rounded = effect.toFixed(1);
  return effect > 0 ? `+${rounded}` : rounded;
}

export default function PlayerPicker({
  players,
  pickedPlayers,
  isFull,
  swapPlayer,
  search,
  onSearchChange,
  role,
  onRoleChange,
  searchRef,
  onPick,
  onCancelSwap,
  onDragStart,
  draggedName,
}) {
  const [visibleCount, setVisibleCount] = useState(FIRST_PAGE);
  const matches = filterPlayers(players, search, role);
  const pickedNames = new Set(pickedPlayers.map((player) => player.name));
  const addingBlocked = isFull && !swapPlayer;

  function changeSearch(value) {
    setVisibleCount(FIRST_PAGE);
    onSearchChange(value);
  }

  function changeRole(value) {
    setVisibleCount(FIRST_PAGE);
    onRoleChange(value);
  }

  return (
    <aside className="player-picker on-ink" aria-label="Player list">
      <PlayerFilters
        tone="dark"
        search={search}
        onSearchChange={changeSearch}
        role={role}
        onRoleChange={changeRole}
        searchRef={searchRef}
      />

      {swapPlayer && (
        <div className="picker-notice">
          <p>
            Swapping out <strong>{swapPlayer.name}</strong>
          </p>
          <button type="button" className="text-button" onClick={onCancelSwap}>
            Cancel
          </button>
        </div>
      )}
      {addingBlocked && <p className="picker-notice">Your five is full. Use Swap on a box to change a player.</p>}

      <div className="picker-heading">
        <p>
          {matches.length} {matches.length === 1 ? "player" : "players"}
        </p>
        <p>Effect on team score</p>
      </div>

      {matches.length === 0 && (
        <StatusMessage kind="empty">No players match. Try another search or role.</StatusMessage>
      )}

      <ul>
        {matches.slice(0, visibleCount).map((player) => {
          const picked = pickedNames.has(player.name);
          const action = swapPlayer ? "Swap in" : "Add";
          const rowClass = picked ? "picked" : player.name === draggedName ? "drag-source" : undefined;
          return (
            <li
              key={player.name}
              className={rowClass}
              onPointerDown={picked ? undefined : (event) => onDragStart(event, player)}
            >
              <RoleMark role={player.role} />
              <div className="picker-player">
                <h3>{player.name}</h3>
                <p>
                  {player.team}, {player.agent}. Rated {formatWhole(player.rating)}
                </p>
              </div>
              <span className="picker-effect">
                {!picked && !addingBlocked && formatEffect(scoreEffect(pickedPlayers, player, swapPlayer))}
              </span>
              {/* aria-disabled rather than disabled, so keyboard focus stays put after adding. */}
              <button
                type="button"
                className="button button-small"
                aria-disabled={picked || addingBlocked}
                aria-label={picked ? `Picked ${player.name}` : `${action} ${player.name}`}
                onClick={() => !picked && !addingBlocked && onPick(player)}
              >
                {picked ? "Picked" : action}
              </button>
            </li>
          );
        })}
      </ul>

      {matches.length > visibleCount && (
        <button type="button" className="button show-more" onClick={() => setVisibleCount(visibleCount + NEXT_PAGE)}>
          Show more players
        </button>
      )}
    </aside>
  );
}
