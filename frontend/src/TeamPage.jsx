import { useEffect, useLayoutEffect, useRef, useState } from "react";
import { Link } from "react-router-dom";
import PlayerPicker from "./PlayerPicker";
import { RoleEmblem, RoleMark } from "./RoleEmblem";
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

const DRAG_THRESHOLD = 5;
const SNAP_PULL_LIMIT = 24;
const NO_PULL = { x: 0, y: 0 };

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

function boxElementAt(x, y) {
  return document.elementFromPoint(x, y)?.closest("[data-box]");
}

// Where the snap starts from: towards the drop point, but never far from the card.
function pullTowards(card, x, y) {
  const { left, top, width, height } = card.getBoundingClientRect();
  const limit = (distance) => Math.max(-SNAP_PULL_LIMIT, Math.min(SNAP_PULL_LIMIT, distance));
  return { x: limit(x - (left + width / 2)), y: limit(y - (top + height / 2)) };
}

// Mouse dragging of a player onto a box, from the list (fromBox is null) or from another box.
function useBoxDrag(onDrop) {
  const [drag, setDrag] = useState(null);
  // The pointer position goes straight to the preview element, so moving does not re-render the page.
  const previewRef = useRef(null);
  const pointer = useRef({ x: 0, y: 0 });
  const latestOnDrop = useRef(onDrop);
  const stopDrag = useRef(null);

  function placePreview() {
    const { x, y } = pointer.current;
    if (previewRef.current) previewRef.current.style.transform = `translate(${x}px, ${y}px)`;
  }

  // The lineup can change mid-drag, so the drop has to use the handler from the latest render.
  useLayoutEffect(() => {
    latestOnDrop.current = onDrop;
  });
  useLayoutEffect(placePreview, [drag?.player]);
  useEffect(() => () => stopDrag.current?.(), []);

  function startDrag(event, player, fromBox = null) {
    if (event.pointerType !== "mouse" || event.button !== 0 || event.target.closest("button")) return;
    // Narrower than this, the boxes are not beside the list.
    if (!window.matchMedia("(min-width: 1200px)").matches) return;
    stopDrag.current?.();

    const start = { x: event.clientX, y: event.clientY };
    const listeners = new AbortController();
    const { signal } = listeners;
    let dragging = false;
    let overBox = null;

    function stop() {
      listeners.abort();
      setDrag(null);
    }

    function showBoxUnderPointer() {
      const box = boxElementAt(pointer.current.x, pointer.current.y)?.dataset.box ?? null;
      if (dragging && box === overBox) return;
      dragging = true;
      overBox = box;
      setDrag({ player, fromBox, overBox });
    }

    function handleMove({ clientX: x, clientY: y, buttons }) {
      if (!(buttons & 1)) return stop();
      if (!dragging && Math.hypot(x - start.x, y - start.y) < DRAG_THRESHOLD) return;
      pointer.current = { x, y };
      placePreview();
      showBoxUnderPointer();
    }

    function handleRelease({ clientX: x, clientY: y, button }) {
      if (button !== 0) return;
      stop();
      const target = dragging && boxElementAt(x, y);
      if (!target) return;
      const pull = pullTowards(target.querySelector(".box-card"), x, y);
      latestOnDrop.current({ player, fromBox, toBox: target.dataset.box, pull });
    }

    window.addEventListener("pointermove", handleMove, { signal });
    window.addEventListener("pointerup", handleRelease, { signal });
    // The wheel can move another box under a still pointer.
    window.addEventListener("scroll", () => dragging && showBoxUnderPointer(), { signal });
    window.addEventListener("pointercancel", stop, { signal });
    window.addEventListener("blur", stop, { signal });
    window.addEventListener("keydown", (keyEvent) => keyEvent.key === "Escape" && stop(), { signal });
    stopDrag.current = stop;
  }

  return { drag, startDrag, previewRef };
}

function FilledBox({ box, player, pull, isDragSource, isDropTarget, onDragStart, onSwap, onRemove }) {
  const stats = [
    ["ACS", formatWhole(player.acs)],
    ["K/D", formatDecimal(player.kd)],
    ["KAST", formatPercent(player.kast)],
    ["HS", formatPercent(player.hs)],
  ];
  const cardClasses = ["box-card", pull && "snap", isDragSource && "drag-source", isDropTarget && "drop-target"];
  return (
    <li className="team-box" data-box={box}>
      <div
        className={cardClasses.filter(Boolean).join(" ")}
        data-role={box}
        style={pull && { "--snap-x": `${pull.x}px`, "--snap-y": `${pull.y}px` }}
        onPointerDown={onDragStart}
      >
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

function EmptyBox({ box, isDropTarget, onPick, autoFocus }) {
  return (
    <li className="team-box" data-box={box}>
      <div className={isDropTarget ? "box-card box-empty drop-target" : "box-card box-empty"}>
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
  // Null on arrival, then the boxes that just received a player, each with the offset its snap starts from.
  const [landed, setLanded] = useState(null);
  const [randomCount, setRandomCount] = useState(0);
  const searchRef = useRef(null);
  const randomRequest = useRef(null);

  const { boxes, pickedPlayers, isFull } = lineup;
  const swapPlayer = swapBox ? boxes[swapBox] : null;
  const score = teamScore(pickedPlayers);
  const scoreText = score === null ? "–" : score.toFixed(1);
  const [arrivalScore] = useState(scoreText);
  const [scoreHasChanged, setScoreHasChanged] = useState(false);
  if (!scoreHasChanged && scoreText !== arrivalScore) setScoreHasChanged(true);
  const { drag, startDrag, previewRef } = useBoxDrag(dropPlayer);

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

  function finishChange(landedBoxes) {
    setLanded(landedBoxes);
    setSwapBox(null);
    setRemovedBox(null);
  }

  // Without a box, the player goes to the free box that suits them.
  function placePlayer(player, box, pull = NO_PULL) {
    const replaced = box && boxes[box];
    const target = lineup.add(player, box);
    if (!target) return;
    setAnnouncement(
      replaced ? `${player.name} swapped in for ${replaced.name}.` : `${player.name} added to ${ROLE_LABELS[target]}.`
    );
    finishChange({ [target]: pull });
  }

  function pickPlayer(player) {
    placePlayer(player, swapPlayer ? swapBox : undefined);
  }

  function dropPlayer({ player, fromBox, toBox, pull }) {
    if (!fromBox) {
      placePlayer(player, toBox, pull);
      return;
    }
    // The source box can hold someone else by now, if Random five finished mid-drag.
    if (fromBox === toBox || boxes[fromBox]?.name !== player.name) return;
    const other = boxes[toBox];
    lineup.move(fromBox, toBox);
    setAnnouncement(
      other ? `${player.name} and ${other.name} traded places.` : `${player.name} moved to ${ROLE_LABELS[toBox]}.`
    );
    finishChange(other ? { [toBox]: pull, [fromBox]: NO_PULL } : { [toBox]: pull });
  }

  function removePlayer(box) {
    setAnnouncement(`${boxes[box].name} removed from ${ROLE_LABELS[box]}.`);
    lineup.remove(box);
    setLanded({});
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
      // A player can come up in the same box again, so the count makes every card snap.
      setRandomCount((previous) => previous + 1);
      finishChange(Object.fromEntries(BOXES.map((box) => [box, NO_PULL])));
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
            <p key={scoreText} className={scoreHasChanged ? "team-score-value snap" : "team-score-value"}>
              {scoreText}
            </p>
            <p>Team score</p>
          </div>
        </div>

        <ul className="team-boxes">
          {BOXES.map((box) =>
            boxes[box] ? (
              <FilledBox
                key={`${box}-${boxes[box].name}-${randomCount}`}
                box={box}
                player={boxes[box]}
                pull={landed?.[box]}
                isDragSource={drag?.fromBox === box}
                isDropTarget={drag?.overBox === box && drag.fromBox !== box}
                onDragStart={(event) => startDrag(event, boxes[box], box)}
                onSwap={() => startSwap(box)}
                onRemove={() => removePlayer(box)}
              />
            ) : (
              <EmptyBox
                key={box}
                box={box}
                isDropTarget={drag?.overBox === box}
                autoFocus={removedBox === box}
                onPick={() => pickForBox(box)}
              />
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
        onDragStart={startDrag}
        draggedName={drag && !drag.fromBox ? drag.player.name : null}
      />

      {drag && (
        <div className="drag-preview" data-role={drag.player.role} ref={previewRef} aria-hidden="true">
          <RoleMark role={drag.player.role} />
          <span>{drag.player.name}</span>
        </div>
      )}
    </div>
  );
}
