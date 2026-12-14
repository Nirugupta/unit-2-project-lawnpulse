import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { fetchWeather } from "../services/api.js";
import "./HomeDashboard.css";

// Landing dashboard component displaying care reminders, quick stats overview, live weather, and navigation actions
export function HomeDashboard({ currentUser, inventoryCount = 0, tasks = [] }) {
  // Remember banner dismissal across route navigation and page refreshes
  const [showBanner, setShowBanner] = useState(
    () => sessionStorage.getItem("lawnpulse_banner_dismissed") !== "true",
  );

  // Live weather state for dashboard summary card
  const [dashboardWeather, setDashboardWeather] = useState(null);
  const [weatherLoading, setWeatherLoading] = useState(true);

  const displayName = currentUser?.username || currentUser?.name;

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

  function getOverdueDays(completedTimestamp, frequency) {
    const intervalDays = getFrequencyDays(frequency);
    const nextDueDate = new Date(completedTimestamp);
    nextDueDate.setDate(nextDueDate.getDate() + intervalDays);

    const msPerDay = 1000 * 60 * 60 * 24;
    const startOfToday = new Date();
    startOfToday.setHours(0, 0, 0, 0);

    const startOfDueDay = new Date(nextDueDate);
    startOfDueDay.setHours(0, 0, 0, 0);

    return Math.floor((startOfToday - startOfDueDay) / msPerDay);
  }

  // Compute effective status and filter active (due) tasks cleanly
  const activeTasks = tasks
    .map((task) => {
      const latest = savedHistory.find((entry) => entry.taskId === task.id);
      if (latest) {
        const overdueDays = getOverdueDays(
          latest.completedTimestamp,
          task.frequency,
        );
        const isDueAgain = overdueDays >= 0;
        const effectiveStatus =
          overdueDays > 0
            ? overdueDays === 1
              ? "1 day overdue"
              : `${overdueDays} days overdue`
            : "Due Today";

        return {
          ...task,
          effectiveStatus,
          isDue: isDueAgain,
        };
      }
      const isUpToDate = task.status?.toLowerCase().includes("up to date");
      return {
        ...task,
        effectiveStatus: task.status || "Due Today",
        isDue: !isUpToDate,
      };
    })
    .filter((task) => task.isDue);

  // Fetch default location weather once on dashboard mount
  useEffect(() => {
    let active = true;

    async function loadWeatherPreview() {
      try {
        setWeatherLoading(true);
        const data = await fetchWeather("");
        if (active) {
          setDashboardWeather(data);
        }
      } catch {
        if (active) {
          setDashboardWeather(null);
        }
      } finally {
        if (active) {
          setWeatherLoading(false);
        }
      }
    }

    loadWeatherPreview();
    return () => {
      active = false;
    };
  }, []);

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
                  {task.effectiveStatus})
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

      {/* Compact live weather & mowing summary card */}
      <section className="dashboard-weather-card">
        <div className="dashboard-weather-top">
          <div>
            <h3>Today&apos;s Lawn Weather</h3>
            {weatherLoading ? (
              <p className="dashboard-weather-meta">
                Loading live weather conditions...
              </p>
            ) : dashboardWeather ? (
              <p className="dashboard-weather-meta">
                <strong>{dashboardWeather.location}</strong> &bull;{" "}
                {Math.round(dashboardWeather.temperatureF)}&deg;F &bull;{" "}
                {dashboardWeather.condition}
              </p>
            ) : (
              <p className="dashboard-weather-meta">
                Live weather preview unavailable.
              </p>
            )}
          </div>
          <Link to="/planner" className="dashboard-weather-link">
            Open Care Planner &rarr;
          </Link>
        </div>

        {dashboardWeather?.mowingAdvice && (
          <p className="dashboard-weather-advice">
            {dashboardWeather.mowingAdvice}
          </p>
        )}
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
