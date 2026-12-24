import { useState } from "react";
import { BrowserRouter, Link, Navigate, NavLink, Route, Routes } from "react-router-dom";
import TeamPage from "./TeamPage";
import PlayersPage from "./PlayersPage";
import TournamentPage from "./TournamentPage";
import { StatusMessage } from "./SharedControls";
import { usePlayers } from "./players";
import { useLineup } from "./lineup";

export default function App() {
  const { players, status, error, retry } = usePlayers();
  const lineup = useLineup();
  const [replaceTag, setReplaceTag] = useState("");

  function renderContent() {
    if (status === "loading") return <StatusMessage kind="loading">Loading players...</StatusMessage>;
    if (status === "error") {
      return (
        <StatusMessage kind="error" onRetry={retry}>
          {error}
        </StatusMessage>
      );
    }
    if (players.length === 0) {
      return (
        <StatusMessage kind="empty" onRetry={retry}>
          There are no players in the database.
        </StatusMessage>
      );
    }
    return (
      <Routes>
        <Route path="/" element={<TeamPage players={players} lineup={lineup} />} />
        <Route path="/players" element={<PlayersPage players={players} lineup={lineup} />} />
        <Route
          path="/tournament"
          element={<TournamentPage lineup={lineup} replaceTag={replaceTag} setReplaceTag={setReplaceTag} />}
        />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    );
  }

  return (
    <BrowserRouter>
      <div className="app">
        <header className="site-header on-ink">
          <Link to="/" className="brand">
            Valorant Team Select
          </Link>
          <nav aria-label="Main">
            <NavLink to="/" end>
              Team
            </NavLink>
            <NavLink to="/players">Players</NavLink>
            <NavLink to="/tournament">Tournament</NavLink>
          </nav>
        </header>
        <main>{renderContent()}</main>
      </div>
    </BrowserRouter>
  );
}
