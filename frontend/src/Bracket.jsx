import {
  GROUPS,
  GROUP_CARD_WIDTH,
  GROUP_CONNECTORS,
  GROUP_HEIGHT,
  GROUP_MATCHES,
  MATCHES_PER_GROUP,
  PLAYOFF_CARD_WIDTH,
  PLAYOFF_CONNECTORS,
  PLAYOFF_HEIGHT,
  PLAYOFF_ROUNDS,
  formatChance,
  rowTags,
} from "./tournament";

const CARD_MIDDLE = 33;
const BOTTOM_ROW_MIDDLE = 49;
const MY_TAG = "YOU";

function Match({ label, position, width, series, index, topRow, teams, played, justPlayed }) {
  const tags = played ? rowTags(series, index, topRow, teams) : [null, null];
  const mine = tags.includes(MY_TAG);
  return (
    <li
      className={mine ? "match mine" : "match"}
      style={{ left: `${position.left}%`, top: position.top, width: `${width}%` }}
      aria-label={label}
      data-round={position.round}
      data-match={index}
    >
      {played ? (
        tags.map((tag) => {
          const won = tag === series[index].winnerTag;
          const classes = ["match-row", won && "won", tag === MY_TAG && "you", justPlayed && "wipe"]
            .filter(Boolean)
            .join(" ");
          return (
            <p key={tag} className={classes} title={teams[tag].name}>
              {teams[tag].name}
              <span className="visually-hidden">{won ? ", won" : ", lost"}</span>
            </p>
          );
        })
      ) : (
        <>
          <p className="match-row">
            <span className="visually-hidden">Not played yet</span>
          </p>
          <p className="match-row" />
        </>
      )}
    </li>
  );
}

// Percentages across and pixels down, so the lines stretch with the cards.
function Connectors({ lines, height }) {
  // Red lines go last so grey ones never cover them.
  const ordered = [...lines].sort((a, b) => Number(a.mine) - Number(b.mine));
  return (
    <svg className="connectors" viewBox={`0 0 100 ${height}`} height={height} preserveAspectRatio="none" aria-hidden="true">
      {ordered.map(({ key, from, to, mine }) => (
        <path
          key={key}
          className={mine ? "mine" : undefined}
          d={`M${from.x} ${from.y}H${(from.x + to.x) / 2}V${to.y}H${to.x}`}
          vectorEffect="non-scaling-stroke"
        />
      ))}
    </svg>
  );
}

function GroupBracket({ group, firstIndex, series, teams, round }) {
  const matches = GROUP_MATCHES.map((match) => ({ ...match, index: firstIndex + match.offset }));
  const isPlayed = (match) => round === null || match.round <= round;

  const lines = GROUP_CONNECTORS.map(([fromOffset, toOffset]) => {
    const source = matches[fromOffset];
    const target = matches[toOffset];
    const entersBottomRow = fromOffset === 1;
    return {
      key: `${fromOffset}-${toOffset}`,
      from: { x: source.left + GROUP_CARD_WIDTH, y: source.top + CARD_MIDDLE },
      to: { x: target.left, y: target.top + (entersBottomRow ? BOTTOM_ROW_MIDDLE : CARD_MIDDLE) },
      mine: isPlayed(source) && series[source.index].winnerTag === MY_TAG,
    };
  });

  const places = [
    ["1st", matches[2]],
    ["2nd", matches[4]],
  ];

  return (
    <div className="group">
      <h3 id={`group-${group}`}>Group {group}</h3>
      <div className="bracket-scroll" role="region" aria-labelledby={`group-${group}`} tabIndex={0}>
        <div className="group-canvas" style={{ height: GROUP_HEIGHT }}>
          <Connectors lines={lines} height={GROUP_HEIGHT} />
          <ul>
            {matches.map((match) => (
              <Match
                key={match.index}
                label={match.label}
                position={match}
                width={GROUP_CARD_WIDTH}
                series={series}
                index={match.index}
                topRow={match.topRow && [match.topRow[0], firstIndex + match.topRow[1]]}
                teams={teams}
                played={isPlayed(match)}
                justPlayed={match.round === round}
              />
            ))}
          </ul>
          <dl className="group-places">
            {places.map(([place, match]) => {
              const tag = isPlayed(match) ? series[match.index].winnerTag : null;
              return (
                <div key={place}>
                  <dt>{place}</dt>
                  <dd className={tag === MY_TAG ? "you" : undefined}>{tag && teams[tag].name}</dd>
                </div>
              );
            })}
          </dl>
        </div>
      </div>
    </div>
  );
}

function Playoffs({ series, teams, stageProbabilities, round }) {
  const matches = PLAYOFF_ROUNDS.flatMap((column) =>
    column.matches.map((match) => ({ ...match, left: column.left }))
  );
  const matchesByIndex = new Map(matches.map((match) => [match.index, match]));
  const isPlayed = (match) => round === null || match.round <= round;

  const lines = PLAYOFF_CONNECTORS.map(([fromIndex, toIndex]) => {
    const source = matchesByIndex.get(fromIndex);
    const target = matchesByIndex.get(toIndex);
    return {
      key: `${fromIndex}-${toIndex}`,
      from: { x: source.left + PLAYOFF_CARD_WIDTH, y: source.top + CARD_MIDDLE },
      to: { x: target.left, y: target.top + CARD_MIDDLE },
      mine: isPlayed(source) && series[fromIndex].winnerTag === MY_TAG,
    };
  });

  const final = matchesByIndex.get(33);
  const champion = isPlayed(final) ? series[final.index].winnerTag : null;

  return (
    <div className="bracket-scroll" role="region" aria-labelledby="playoffs-heading" tabIndex={0}>
      <div className="playoff-canvas" style={{ height: PLAYOFF_HEIGHT }}>
        <Connectors lines={lines} height={PLAYOFF_HEIGHT} />
        {PLAYOFF_ROUNDS.map((column) => (
          <div key={column.stage}>
            <h3 style={{ left: `${column.left}%`, top: column.top, width: `${PLAYOFF_CARD_WIDTH}%` }}>
              {column.title}
              <span>
                <span className="visually-hidden">, reached by your five in </span>
                {formatChance(stageProbabilities[column.stage])}
              </span>
            </h3>
            <ul>
              {column.matches.map((match, position) => (
                <Match
                  key={match.index}
                  label={column.matches.length > 1 ? `${column.title}, match ${position + 1}` : column.title}
                  position={matchesByIndex.get(match.index)}
                  width={PLAYOFF_CARD_WIDTH}
                  series={series}
                  index={match.index}
                  topRow={match.topRow}
                  teams={teams}
                  played={isPlayed(match)}
                  justPlayed={matchesByIndex.get(match.index).round === round}
                />
              ))}
            </ul>
          </div>
        ))}
        {champion && (
          <p
            className={["champion", champion === MY_TAG && "you", round !== null && "wipe"].filter(Boolean).join(" ")}
            style={{ left: `${final.left}%`, width: `${PLAYOFF_CARD_WIDTH}%`, top: final.top + 76 }}
          >
            <strong>{teams[champion].name}</strong>
            Champions
          </p>
        )}
      </div>
    </div>
  );
}

// round is how far playback has got, or null to show the whole run.
export default function Bracket({ series, teams, stageProbabilities, round }) {
  return (
    <>
      <section aria-labelledby="groups-heading">
        <h2 id="groups-heading">Group stage</h2>
        <div className="groups">
          {GROUPS.map((group, position) => (
            <GroupBracket
              key={group}
              group={group}
              firstIndex={position * MATCHES_PER_GROUP}
              series={series}
              teams={teams}
              round={round}
            />
          ))}
        </div>
      </section>
      <section aria-labelledby="playoffs-heading">
        <h2 id="playoffs-heading">Playoffs</h2>
        <p className="section-note">
          The percentage beside each round is how often your five got there. Lose once in the upper bracket and you drop
          to the lower one.
        </p>
        <Playoffs series={series} teams={teams} stageProbabilities={stageProbabilities} round={round} />
      </section>
    </>
  );
}
