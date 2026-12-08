import { useState } from "react";
import { Link } from "react-router-dom";
import "./HomeDashboard.css";

// Landing dashboard component displaying care reminders, quick stats overview, and navigation actions
export function HomeDashboard({ currentUser, inventoryCount = 0, tasks = [] }) {
  // Remember banner dismissal across route navigation and page refreshes
  const [showBanner, setShowBanner] = useState(
    () => sessionStorage.getItem("lawnpulse_banner_dismissed") !== "true",
  );

  const displayName = currentUser?.username || currentUser?.name;

  // --- ADD / REPLACE HERE (below displayName, above handleDismissBanner) ---
  const historyKey = currentUser ? `lawnpulse_history_${currentUser.id}` : null;
  const savedHistory = historyKey
    ? JSON.parse(localStorage.getItem(historyKey) || "[]")
    : [];

  const getFrequencyDays = (freq = "") => {
    const text = freq.toLowerCase();
    if (text.includes("other day") || text.includes("2 day")) return 2;
    if (
      text.includes("24 hour") ||
      text.includes("every day") ||
      text.includes("daily")
    )
      return 1;
    if (text.includes("biweekly") || text.includes("2 week")) return 14;
    if (text.includes("weekly") || text.includes("every week")) return 7;
    if (text.includes("month")) return 30;
    return 7;
  };

  // Filter active (due) tasks based on completion timestamp + frequency
  const activeTasks = tasks.filter((task) => {
    const latest = savedHistory.find((entry) => entry.taskId === task.id);
    if (latest) {
      const nextDue = new Date(latest.completedTimestamp);
      nextDue.setDate(nextDue.getDate() + getFrequencyDays(task.frequency));
      return new Date() >= nextDue;
    }
    return !task.status?.toLowerCase().includes("up to date");
  });
  // --- END OF NEW BLOCK ---

  const handleDismissBanner = () => {
    sessionStorage.setItem("lawnpulse_banner_dismissed", "true");
    setShowBanner(false);
  };

  return (
    <div className="home-container">
      {/* Dismissible care reminders banner shown on login when pending tasks exist */}
      {currentUser && showBanner && activeTasks.length > 0 && (
        <div className="care-notifications-banner">
          <div className="banner-header">
            <h4>🔔 Upcoming Care Reminders ({activeTasks.length})</h4>
            <button
              type="button"
              className="btn-dismiss-banner"
              onClick={handleDismissBanner}
              aria-label="Dismiss reminders"
              title="Dismiss"
            >
              ×
            </button>
          </div>
          <ul>
            {activeTasks.map((task) => (
              <li key={task.id}>
                <Link
                  to={`/planner?taskId=${task.id}`}
                  className="reminder-task-link"
                >
                  <strong>{task.title}</strong> — {task.frequency} (
                  {task.status})
                </Link>
              </li>
            ))}
          </ul>
        </div>
      )}

      {/* Hero welcome header section */}
      <section className="hero-section">
        <h1>
          {currentUser
            ? `Welcome back, ${displayName} 🌱`
            : "Welcome to LawnPulse 🌱"}
        </h1>
        <p>Dashboard for lawn maintenance and garden tracking.</p>
      </section>

      {/* Grid displaying live metrics and counts */}
      <section className="stats-grid">
        <div className="stat-card">
          <h3>Garden Items</h3>
          <p className="stat-number">{currentUser ? inventoryCount : "—"}</p>
        </div>

        <div className="stat-card">
          <h3>Care Status</h3>
          <p className="stat-number">
            {currentUser
              ? `${activeTasks.length} Pending / ${tasks.length} Total`
              : "Log in to view"}
          </p>
        </div>
      </section>

      {/* Quick navigation link buttons */}
      <section className="quick-actions">
        <h2>Quick Actions</h2>
        <div className="action-buttons">
          {currentUser ? (
            <>
              <Link to="/inventory" className="btn-action">
                Manage Garden Inventory
              </Link>
              <Link to="/planner" className="btn-action">
                View Care Planner
              </Link>
            </>
          ) : (
            <Link to="/login" className="btn-action">
              Log In or Register to Start
            </Link>
          )}
        </div>
      </section>
    </div>
  );
}
