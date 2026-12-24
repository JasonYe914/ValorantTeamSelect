import { useEffect, useRef, useState } from "react";
import { Link } from "react-router-dom";
import Bracket from "./Bracket";
import { StatusMessage } from "./SharedControls";
import { fetchChampionsTeams, simulateChampions } from "./api";
import { BOXES } from "./lineup";
import { ROUND_COUNT, formatChance } from "./tournament";
import "./TournamentPage.css";

const RUNS = 10000;
const ROUND_MILLISECONDS = 900;
const MY_TAG = "YOU";
const RUN_CHOICES = [
  ["mostCommon", "Most common run"],
  ["winning", "A run you win"],
  ["random", "Random run"],
];

const count = (number) => number.toLocaleString("en-US");

function describeFinish(run) {
  return run.placement === "CHAMPION" ? "You won Champions." : `You finished ${run.placementLabel}.`;
}

function OddsTable({ teamOdds, teams, headToHead }) {
  const bestTitleChance = Math.max(...teamOdds.map((odds) => odds.milestoneProbabilities.CHAMPION));
  return (
    <section aria-labelledby="odds-heading">
      <h2 id="odds-heading">All {count(RUNS)} runs</h2>
      <div className="odds-scroll" role="region" aria-labelledby="odds-heading" tabIndex={0}>
        <table className="odds-table" aria-labelledby="odds-heading">
          <thead>
            <tr>
              <th scope="col">Team</th>
              <th scope="col">Group</th>
              <th scope="col">Score</th>
              <th scope="col">You beat them</th>
              <th scope="col">Playoffs</th>
              <th scope="col">Top 4</th>
              <th scope="col">Final</th>
              <th scope="col">Title</th>
              <td aria-hidden="true" />
            </tr>
          </thead>
          <tbody>
            {teamOdds.map((odds) => {
              const chances = odds.milestoneProbabilities;
              const opponent = headToHead.find((match) => match.tag === odds.tag);
              return (
                <tr key={odds.tag} className={odds.tag === MY_TAG ? "mine" : undefined}>
                  <th scope="row">{teams[odds.tag].name}</th>
                  <td>{odds.group}</td>
                  <td>{odds.score.toFixed(1)}</td>
                  <td>{opponent && formatChance(opponent.bo3WinProbability)}</td>
                  <td>{formatChance(chances.PLAYOFFS)}</td>
                  <td>{formatChance(chances.TOP_4)}</td>
                  <td>{formatChance(chances.GRAND_FINAL)}</td>
                  <td className="title-chance">{formatChance(chances.CHAMPION)}</td>
                  <td className="title-bar" aria-hidden="true">
                    {chances.CHAMPION > 0 && (
                      <span style={{ width: `${(chances.CHAMPION / bestTitleChance) * 100}%` }} />
                    )}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </section>
  );
}

function Simulation({ playerNames, replaceTag, setReplaceTag }) {
  const [teams, setTeams] = useState(null);
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  const [attempt, setAttempt] = useState(0);
  const [runChoice, setRunChoice] = useState("mostCommon");
  // The playback round on screen, or null when the whole run is shown.
  const [round, setRound] = useState(null);
  const pageRef = useRef(null);
  const namesKey = JSON.stringify(playerNames);

  useEffect(() => {
    const controller = new AbortController();
    fetchChampionsTeams(controller.signal)
      .then((loaded) => {
        const weakest = loaded.reduce((lowest, team) => (team.score < lowest.score ? team : lowest));
        setTeams([...loaded].sort((a, b) => a.group.localeCompare(b.group) || a.seed - b.seed));
        setReplaceTag((current) => current || weakest.tag);
      })
      .catch((failure) => {
        if (!controller.signal.aborted) setError(failure.message);
      });
    return () => controller.abort();
  }, [attempt, setReplaceTag]);

  useEffect(() => {
    if (!replaceTag) return undefined;
    const controller = new AbortController();
    setResult(null);
    simulateChampions({ playerNames: JSON.parse(namesKey), replaceTeam: replaceTag, runs: RUNS }, controller.signal)
      .then((report) => setResult({ replaceTag, report }))
      .catch((failure) => {
        if (!controller.signal.aborted) setError(failure.message);
      });
    return () => controller.abort();
  }, [replaceTag, namesKey, attempt]);

  useEffect(() => {
    if (round === null) return undefined;
    const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    pageRef.current
      .querySelector(`[data-round="${round}"]`)
      ?.scrollIntoView({ block: "nearest", inline: "center", behavior: reducedMotion ? "auto" : "smooth" });
    const timer = setTimeout(() => setRound(round < ROUND_COUNT ? round + 1 : null), ROUND_MILLISECONDS);
    return () => clearTimeout(timer);
  }, [round]);

  function changeTeam(tag) {
    setError("");
    setRound(null);
    setRunChoice("mostCommon");
    setReplaceTag(tag);
  }

  function chooseRun(choice) {
    setRound(null);
    setRunChoice(choice);
  }

  function retry() {
    setError("");
    setAttempt((previous) => previous + 1);
  }

  const report = result?.replaceTag === replaceTag ? result.report : null;
  const focus = report?.focus;
  const run = focus?.sampleRuns[runChoice];
  const teamsByTag =
    focus &&
    Object.fromEntries(
      focus.teamOdds.map((odds) => [odds.tag, { name: odds.tag === MY_TAG ? "Your five" : odds.name, seed: odds.seed }])
    );
  const titleChance = report && formatChance(report.slots[0].milestoneProbabilities.CHAMPION);

  return (
    <div className="tournament-page on-ink" ref={pageRef}>
      <h1>
        {report ? (
          <>
            You win Champions <br />
            <span className="title-odds wipe">{titleChance}</span> of the time
          </>
        ) : (
          "Playing Champions 2025"
        )}
      </h1>
      {report && (
        <p className="summary">
          {count(report.runsPerSlot)} tournaments played. Your average finish is{" "}
          {report.slots[0].expectedPlacement.toFixed(1)}.
        </p>
      )}

      {teams && (
        <div className="run-controls">
          <label className="team-choice">
            Team you replace
            <select value={replaceTag} onChange={(event) => changeTeam(event.target.value)}>
              {teams.map((team) => (
                <option key={team.tag} value={team.tag}>
                  {team.name}, Group {team.group}
                </option>
              ))}
            </select>
          </label>
          {focus && (
            <>
              <div className="run-choices" role="group" aria-label="Which run to show">
                {RUN_CHOICES.map(([choice, label]) => {
                  const unavailable = !focus.sampleRuns[choice];
                  return (
                    <button
                      key={choice}
                      type="button"
                      aria-pressed={runChoice === choice}
                      aria-describedby={unavailable ? "no-winning-run" : undefined}
                      disabled={unavailable}
                      onClick={() => chooseRun(choice)}
                    >
                      {label}
                    </button>
                  );
                })}
              </div>
              <div className="play-slot">
                {/* Holds the button's place while it floats during playback. */}
                <span className="button button-primary" aria-hidden="true">
                  Watch it play out
                </span>
                <button
                  type="button"
                  className={round === null ? "button button-primary" : "button button-primary floating"}
                  onClick={() => setRound(round === null ? 1 : null)}
                >
                  {round === null ? "Watch it play out" : "Skip to the end"}
                </button>
              </div>
            </>
          )}
        </div>
      )}

      {error && (
        <StatusMessage kind="error" onRetry={retry}>
          {error}
        </StatusMessage>
      )}
      {!error && !report && <StatusMessage kind="loading">Playing {count(RUNS)} tournaments...</StatusMessage>}

      {report && (
        <>
          {!focus.sampleRuns.winning && (
            <p className="run-note" id="no-winning-run">
              You didn&apos;t win any of the {count(report.runsPerSlot)} runs.
            </p>
          )}
          <p className="run-note" role="status">
            <strong>
              Run {count(run.runNumber)} of {count(report.runsPerSlot)}.
            </strong>{" "}
            {round === null ? (
              <>
                {describeFinish(run)}
                {runChoice === "mostCommon" &&
                  ` This finish came up in ${formatChance(run.placementProbability)} of runs.`}
              </>
            ) : (
              `Round ${round} of ${ROUND_COUNT}`
            )}
          </p>
          <Bracket
            series={run.series}
            teams={teamsByTag}
            stageProbabilities={focus.teamOdds.find((odds) => odds.tag === MY_TAG).stageProbabilities}
            round={round}
          />
          <OddsTable teamOdds={focus.teamOdds} teams={teamsByTag} headToHead={report.headToHead} />
        </>
      )}
    </div>
  );
}

export default function TournamentPage({ lineup, replaceTag, setReplaceTag }) {
  const { pickedPlayers } = lineup;

  if (pickedPlayers.length < BOXES.length) {
    return (
      <div className="tournament-page tournament-prompt on-ink">
        <h1>Pick five players</h1>
        <p>
          You have picked {pickedPlayers.length} of {BOXES.length}. Champions needs a full team.
        </p>
        <Link to="/" className="button">
          Go to Team
        </Link>
      </div>
    );
  }

  return (
    <Simulation
      playerNames={pickedPlayers.map((player) => player.name)}
      replaceTag={replaceTag}
      setReplaceTag={setReplaceTag}
    />
  );
}
