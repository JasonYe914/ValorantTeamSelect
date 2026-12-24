import { useEffect, useRef, useState } from "react";
import { Link } from "react-router-dom";
import PlayerPicker from "./PlayerPicker";
import { RoleEmblem } from "./RoleEmblem";
import { StatusMessage } from "./SharedControls";
import { fetchRandomTeam } from "./api";
import { ROLES, ROLE_LABELS, formatDecimal, formatPercent, formatWhole } from "./players";
import { BOXES, teamScore } from "./lineup";
import "./TeamPage.css";

const PICK_LABELS = {
  DUELIST: "Pick a duelist",
  INITIATOR: "Pick an initiator",
  CONTROLLER: "Pick a controller",
  SENTINEL: "Pick a sentinel",
  FLEX: "Pick any role",
};

const listFormat = new Intl.ListFormat("en-GB", { type: "conjunction" });

function describeRoles(pickedPlayers) {
  const missing = ROLES.filter((role) => !pickedPlayers.some((player) => player.role === role));
  const toGo = BOXES.length - pickedPlayers.length;
  const names = missing.map((role) => `${role === "INITIATOR" ? "an" : "a"} ${role.toLowerCase()}`);

  if (toGo === 0) {
    return missing.length === 0
      ? "All four roles are covered. Your five is set."
      : `Your five is set, but it is missing ${listFormat.format(names)}.`;
  }
  return missing.length === 0
    ? `All four roles are covered. ${toGo} to go.`
    : `You still need ${listFormat.format(names)}. ${toGo} to go.`;
}

function FilledBox({ box, player, onSwap, onRemove }) {
  const stats = [
    ["ACS", formatWhole(player.acs)],
    ["K/D", formatDecimal(player.kd)],
    ["KAST", formatPercent(player.kast)],
    ["HS", formatPercent(player.hs)],
  ];
  return (
    <li className="team-box">
      <div className="box-card" data-role={box}>
        <h2 className="box-label">{ROLE_LABELS[box]}</h2>
        <RoleEmblem role={player.role} />
        <div className="box-player">
          <p className="box-rating">
            <span className="visually-hidden">Rating </span>
            {formatWhole(player.rating)}
          </p>
          <h3>{player.name}</h3>
          <p>
            {player.team}, {player.agent}
          </p>
        </div>
      </div>
      <dl className="box-stats">
        {stats.map(([label, value]) => (
          <div key={label}>
            <dt>{label}</dt>
            <dd>{value}</dd>
          </div>
        ))}
      </dl>
      <div className="box-actions">
        <button type="button" className="text-button" aria-label={`Swap ${player.name}`} onClick={onSwap}>
          Swap
        </button>
        <button type="button" className="text-button" aria-label={`Remove ${player.name}`} onClick={onRemove}>
          Remove
        </button>
      </div>
    </li>
  );
}

function EmptyBox({ box, onPick, autoFocus }) {
  return (
    <li className="team-box">
      <div className="box-card box-empty">
        <h2 className="box-label">{ROLE_LABELS[box]}</h2>
        <RoleEmblem role={box} />
        <button type="button" className="button" autoFocus={autoFocus} onClick={onPick}>
          {PICK_LABELS[box]}
        </button>
      </div>
    </li>
  );
}

export default function TeamPage({ players, lineup }) {
  const [search, setSearch] = useState("");
  const [role, setRole] = useState("ALL");
  const [swapBox, setSwapBox] = useState(null);
  const [removedBox, setRemovedBox] = useState(null);
  const [announcement, setAnnouncement] = useState("");
  const [randomState, setRandomState] = useState({ loading: false, error: "" });
  const searchRef = useRef(null);
  const randomRequest = useRef(null);

  const { boxes, pickedPlayers, isFull } = lineup;
  const swapPlayer = swapBox ? boxes[swapBox] : null;
  const score = teamScore(pickedPlayers);

  useEffect(() => () => randomRequest.current?.abort(), []);

  function pickForBox(box) {
    setSwapBox(null);
    setSearch("");
    setRole(box === "FLEX" ? "ALL" : box);
    searchRef.current.focus();
  }

  function startSwap(box) {
    setSwapBox(box);
    searchRef.current.focus();
  }

  function cancelSwap() {
    setSwapBox(null);
    searchRef.current.focus();
  }

  function pickPlayer(player) {
    const box = lineup.add(player, swapPlayer ? swapBox : undefined);
    if (!box) return;
    setAnnouncement(
      swapPlayer
        ? `${player.name} swapped in for ${swapPlayer.name}.`
        : `${player.name} added to ${ROLE_LABELS[box]}.`
    );
    setSwapBox(null);
    setRemovedBox(null);
  }

  function removePlayer(box) {
    setAnnouncement(`${boxes[box].name} removed from ${ROLE_LABELS[box]}.`);
    lineup.remove(box);
    setRemovedBox(box);
    if (swapBox === box) setSwapBox(null);
  }

  async function pickRandomFive() {
    if (randomState.loading) return;
    randomRequest.current = new AbortController();
    const { signal } = randomRequest.current;
    setRandomState({ loading: true, error: "" });
    try {
      const team = await fetchRandomTeam(signal);
      const chosen = team.players.map((rated) => players.find((player) => player.name === rated.name)).filter(Boolean);
      lineup.replaceAll(chosen);
      setSwapBox(null);
      setRemovedBox(null);
      setRandomState({ loading: false, error: "" });
      setAnnouncement(`Random five picked: ${listFormat.format(chosen.map((player) => player.name))}.`);
    } catch (error) {
      if (!signal.aborted) setRandomState({ loading: false, error: error.message });
    }
  }

  return (
    <div className="team-page">
      <div className="team-main">
        <div className="team-header">
          <div>
            <h1>Pick your five</h1>
            <p>{describeRoles(pickedPlayers)}</p>
          </div>
          <div className="team-score" data-role="INITIATOR">
            <p className="team-score-value">{score === null ? "–" : score.toFixed(1)}</p>
            <p>Team score</p>
          </div>
        </div>

        <ul className="team-boxes">
          {BOXES.map((box) =>
            boxes[box] ? (
              <FilledBox
                key={box}
                box={box}
                player={boxes[box]}
                onSwap={() => startSwap(box)}
                onRemove={() => removePlayer(box)}
              />
            ) : (
              <EmptyBox key={box} box={box} autoFocus={removedBox === box} onPick={() => pickForBox(box)} />
            )
          )}
        </ul>

        <div className="team-actions">
          {isFull ? (
            <Link to="/tournament" className="button button-primary">
              Play Champions
            </Link>
          ) : (
            <button type="button" className="button button-primary" disabled>
              Pick {BOXES.length - pickedPlayers.length} more to play
            </button>
          )}
          <button type="button" className="button" aria-disabled={randomState.loading} onClick={pickRandomFive}>
            {randomState.loading ? "Picking..." : "Random five"}
          </button>
        </div>
        {randomState.error && (
          <StatusMessage kind="error" onRetry={pickRandomFive}>
            {randomState.error}
          </StatusMessage>
        )}
        <p className="visually-hidden" aria-live="polite">
          {announcement}
        </p>
      </div>

      <PlayerPicker
        players={players}
        pickedPlayers={pickedPlayers}
        isFull={isFull}
        swapPlayer={swapPlayer}
        search={search}
        onSearchChange={setSearch}
        role={role}
        onRoleChange={setRole}
        searchRef={searchRef}
        onPick={pickPlayer}
        onCancelSwap={cancelSwap}
      />
    </div>
  );
}
