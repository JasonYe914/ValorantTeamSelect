import { useId } from "react";
import { ROLES, ROLE_PLURALS } from "./players";

// Renders the search box and the role buttons as siblings so each page can place them.
export function PlayerFilters({ search, onSearchChange, role, onRoleChange, tone = "light", searchRef }) {
  const searchId = useId();
  return (
    <>
      <div className={`player-search tone-${tone}`}>
        <label htmlFor={searchId}>Find a player, team or agent</label>
        <input
          id={searchId}
          ref={searchRef}
          type="search"
          placeholder="Try PRX or Omen"
          autoComplete="off"
          value={search}
          onChange={(event) => onSearchChange(event.target.value)}
        />
      </div>
      <div className={`role-filters tone-${tone}`} role="group" aria-label="Filter by role">
        {["ALL", ...ROLES].map((option) => (
          <button key={option} type="button" aria-pressed={role === option} onClick={() => onRoleChange(option)}>
            {option === "ALL" ? "All" : ROLE_PLURALS[option]}
          </button>
        ))}
      </div>
    </>
  );
}

// kind is "loading", "empty" or "error".
export function StatusMessage({ kind, onRetry, children }) {
  return (
    <div className={`status-message status-${kind}`} role={kind === "error" ? "alert" : "status"}>
      <p>{children}</p>
      {onRetry && (
        <button type="button" className="button" onClick={onRetry}>
          Retry
        </button>
      )}
    </div>
  );
}
