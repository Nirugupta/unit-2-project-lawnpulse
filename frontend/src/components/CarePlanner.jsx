import { useState, useRef, useEffect } from "react";
import { useSearchParams } from "react-router-dom";
import {
  createCareTask,
  updateCareTask,
  completeCareTask,
  deleteCareTask,
  fetchWeather,
} from "../services/api.js";
import "./CarePlanner.css";

const FREQUENCY_PRESETS = [
  "Every 24 hours",
  "Every other day",
  "Weekly",
  "Every 2 weeks",
  "Monthly",
];

// Converts frequency text (e.g. "Every 24 hours", "Every 2 weeks", "Every 3 months") into number of days
function getFrequencyDays(frequencyText = "") {
  const text = frequencyText.toLowerCase().trim();
  const monthsMatch = text.match(/(\d+)\s*month/);
  if (monthsMatch) return Number(monthsMatch[1]) * 30;

  const weeksMatch = text.match(/(\d+)\s*week/);
  if (weeksMatch) return Number(weeksMatch[1]) * 7;

  const daysMatch = text.match(/(\d+)\s*day/);
  if (daysMatch) return Number(daysMatch[1]);

  const hoursMatch = text.match(/(\d+)\s*hour/);
  if (hoursMatch) return Math.max(1, Math.round(Number(hoursMatch[1]) / 24));

  if (text.includes("other day")) return 2;
  if (text.includes("every day") || text.includes("daily")) return 1;
  if (text.includes("biweekly") || text.includes("bi-weekly")) return 14;
  if (text.includes("weekly")) return 7;
  if (text.includes("monthly")) return 30;
  return 7;
}

// Formats date like "Dec 8" to match wireframe Completion History
function formatShortDate(dateObj) {
  return dateObj.toLocaleDateString("en-US", {
    month: "short",
    day: "numeric",
  });
}

// Care planner page matching wireframe layout: weather advice, + Add Task toggle, recurring routines, completion history, and seasonal tips
export function CarePlanner({ currentUser, tasks, setTasks, items = [] }) {
  const historyStorageKey = `lawnpulse_history_${currentUser.id}`;

  // Read ?taskId=... when user navigates from a HomeDashboard reminder link
  const [searchParams] = useSearchParams();
  const highlightedTaskId = Number(searchParams.get("taskId"));

  // Captured once on mount so render-time comparisons remain pure
  const [nowMs] = useState(() => Date.now());

  // Toggleable Add/Edit form state
  const [showForm, setShowForm] = useState(false);
  const [editingTask, setEditingTask] = useState(null);
  const [selectedItemId, setSelectedItemId] = useState("");
  const [title, setTitle] = useState("");
  const [frequencyOption, setFrequencyOption] = useState(FREQUENCY_PRESETS[0]);
  const [customFrequency, setCustomFrequency] = useState("");
  const [error, setError] = useState("");

  // Completion history log stored with short dates (e.g. "Done Dec 8")
  const [completionHistory, setCompletionHistory] = useState(() => {
    const saved = localStorage.getItem(historyStorageKey);
    return saved ? JSON.parse(saved) : [];
  });

  // Live weather state
  const [weather, setWeather] = useState(null);
  const [locationInput, setLocationInput] = useState("");
  const [weatherLoading, setWeatherLoading] = useState(true);
  const [weatherError, setWeatherError] = useState("");
  const [confirmClear, setConfirmClear] = useState(false);

  // Loads live weather on initial mount (uses backend default location when location is empty)
  useEffect(() => {
    let isMounted = true;

    async function loadInitialWeather() {
      try {
        setWeatherLoading(true);
        setWeatherError("");
        const data = await fetchWeather("");
        if (isMounted) {
          setWeather(data);
          setLocationInput(data.location || "");
        }
      } catch (err) {
        if (isMounted) {
          setWeatherError(err.message || "Unable to load live weather.");
        }
      } finally {
        if (isMounted) {
          setWeatherLoading(false);
        }
      }
    }

    loadInitialWeather();
    return () => {
      isMounted = false;
    };
  }, []);

  // Fetches live weather when the user searches a new city/location
  const handleWeatherSearch = async (e) => {
    e.preventDefault();
    try {
      setWeatherLoading(true);
      setWeatherError("");
      const data = await fetchWeather(locationInput);
      setWeather(data);
      if (data.location) {
        setLocationInput(data.location);
      }
    } catch (err) {
      setWeatherError(
        err.message || "Unable to fetch weather for that location.",
      );
    } finally {
      setWeatherLoading(false);
    }
  };

  // Helper to pick an emoji icon for OpenWeatherMap condition labels
  const getWeatherIcon = (condition = "") => {
    const text = condition.toLowerCase();
    if (text.includes("rain") || text.includes("drizzle")) return "🌧️";
    if (text.includes("thunder") || text.includes("storm")) return "⛈️";
    if (text.includes("snow")) return "❄️";
    if (text.includes("cloud")) return "⛅";
    if (text.includes("heat")) return "🔥";
    return "☀️";
  };
  const formRef = useRef(null);

  // Smoothly scroll to the target task card when arriving from a dashboard reminder link
  useEffect(() => {
    if (highlightedTaskId && tasks.length > 0) {
      const targetCard = document.getElementById(
        `task-card-${highlightedTaskId}`,
      );
      if (targetCard) {
        targetCard.scrollIntoView({ behavior: "smooth", block: "center" });
      }
    }
  }, [highlightedTaskId, tasks]);

  // Resolves the active frequency string whether a preset or Custom... input is used
  const resolvedFrequency =
    frequencyOption === "Custom..." ? customFrequency : frequencyOption;

  // Determines whether a recurring routine is currently up to date or due again
  const getTaskScheduleInfo = (task) => {
    const latestEntry = completionHistory.find(
      (entry) => entry.taskId === task.id,
    );
    const intervalDays = getFrequencyDays(task.frequency);

    if (latestEntry) {
      const nextDueDate = new Date(latestEntry.completedTimestamp);
      nextDueDate.setDate(nextDueDate.getDate() + intervalDays);

      const msPerDay = 1000 * 60 * 60 * 24;
      // Compare calendar days (start of day) so a task due yesterday shows "1 day overdue"
      const startOfToday = new Date(nowMs);
      startOfToday.setHours(0, 0, 0, 0);

      const startOfDueDay = new Date(nextDueDate);
      startOfDueDay.setHours(0, 0, 0, 0);

      const daysOverdue = Math.floor((startOfToday - startOfDueDay) / msPerDay);

      if (daysOverdue > 0) {
        return {
          isUpToDate: false,
          daysOverdue,
          displayStatus:
            daysOverdue === 1
              ? "1 day overdue ⚠️"
              : `${daysOverdue} days overdue ⚠️`,
        };
      }

      if (daysOverdue === 0) {
        return {
          isUpToDate: false,
          daysOverdue: 0,
          displayStatus: "Due Today 💧",
        };
      }

      return {
        isUpToDate: true,
        daysOverdue: 0,
        displayStatus: "Up to date 🌿",
      };
    }

    const backendUpToDate = task.status?.toLowerCase().includes("up to date");
    if (backendUpToDate) {
      return {
        isUpToDate: true,
        daysOverdue: 0,
        displayStatus: "Up to date 🌿",
      };
    }

    return {
      isUpToDate: false,
      daysOverdue: 0,
      displayStatus: task.status || "Due Today 💧",
    };
  };

  // Resets and closes the task form
  const closeAndClearForm = () => {
    setSelectedItemId("");
    setTitle("");
    setFrequencyOption(FREQUENCY_PRESETS[0]);
    setCustomFrequency("");
    setEditingTask(null);
    setShowForm(false);
    setError("");
  };

  // Optional helper to pre-fill routine title from a garden/property inventory item
  const handleSelectInventoryItem = (e) => {
    const chosenId = e.target.value;
    setSelectedItemId(chosenId);

    if (!chosenId) return;
    const matchedItem = items.find((item) => String(item.id) === chosenId);
    if (matchedItem) {
      const itemLabel = matchedItem.name || matchedItem.title || "";
      const locationSuffix = matchedItem.location
        ? ` (${matchedItem.location})`
        : "";
      setTitle(`${itemLabel}${locationSuffix}`.trim());
    }
  };

  // Handles switching frequency preset or selecting Custom...
  const handleFrequencySelectChange = (e) => {
    const value = e.target.value;
    setFrequencyOption(value);
    if (value !== "Custom...") {
      setCustomFrequency("");
    }
  };

  // Opens the form in Edit mode and matches preset or Custom... automatically
  const handleStartEdit = (task) => {
    const matchedPreset = FREQUENCY_PRESETS.find(
      (preset) => preset.toLowerCase() === task.frequency?.trim().toLowerCase(),
    );

    setEditingTask(task);
    setSelectedItemId("");
    setTitle(task.title);
    if (matchedPreset) {
      setFrequencyOption(matchedPreset);
      setCustomFrequency("");
    } else {
      setFrequencyOption("Custom...");
      setCustomFrequency(task.frequency || "");
    }
    setShowForm(true);
    setError("");

    if (formRef.current) {
      formRef.current.scrollIntoView({ behavior: "smooth", block: "start" });
    }
  };

  // Creates a new recurring routine or saves edits to an existing routine
  const handleSaveTask = async (e) => {
    e.preventDefault();
    if (title.trim() === "" || resolvedFrequency.trim() === "") {
      setError("Please provide both a task title and frequency.");
      return;
    }

    try {
      if (editingTask) {
        const updatedTask = await updateCareTask(
          currentUser.id,
          editingTask.id,
          {
            title: title.trim(),
            frequency: resolvedFrequency.trim(),
            status: editingTask.status,
          },
        );
        setTasks((prevTasks) =>
          prevTasks.map((item) =>
            item.id === editingTask.id ? updatedTask : item,
          ),
        );
      } else {
        const createdTask = await createCareTask(currentUser.id, {
          title: title.trim(),
          frequency: resolvedFrequency.trim(),
          status: "Due Today 💧",
        });
        setTasks((prevTasks) => [...prevTasks, createdTask]);
      }

      closeAndClearForm();
    } catch (err) {
      setError(err.message);
    }
  };

  // Marks a routine as done for the current cycle and logs today's entry in Completion History
  const handleComplete = async (task) => {
    try {
      const updatedTask = await completeCareTask(currentUser.id, task.id);
      setTasks((prevTasks) =>
        prevTasks.map((item) =>
          item.id === task.id
            ? updatedTask || { ...item, status: "Up to date" }
            : item,
        ),
      );

      const now = new Date();
      const timestamp = now.getTime();
      const newLogEntry = {
        id: `${timestamp}-${task.id}`,
        taskId: task.id,
        title: task.title,
        completedDate: formatShortDate(now),
        completedTimestamp: timestamp,
      };

      const updatedHistory = [newLogEntry, ...completionHistory];
      setCompletionHistory(updatedHistory);
      localStorage.setItem(historyStorageKey, JSON.stringify(updatedHistory));

      if (editingTask && editingTask.id === task.id) {
        closeAndClearForm();
      }
    } catch (err) {
      setError(err.message);
    }
  };

  const handleClearHistory = () => {
    if (!currentUser) return;
    localStorage.removeItem(`lawnpulse_history_${currentUser.id}`);
    setCompletionHistory([]);
  };

  // Permanently deletes a recurring routine
  const handleDeleteTask = async (id) => {
    try {
      await deleteCareTask(currentUser.id, id);
      setTasks((prevTasks) => prevTasks.filter((item) => item.id !== id));
      if (editingTask && editingTask.id === id) {
        closeAndClearForm();
      }
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="planner-container">
      <h2>Care Planner & Schedule 🗓️</h2>
      <p>
        Recommended maintenance routines to keep your lawn healthy year-round.
      </p>

      {/* Interactive weather selection and advice box (will connect to Live Weather API on next branch) */}
      {/* Live weather, 5-day forecast, and mowing recommendation */}
      <div className="weather-section">
        <div className="weather-header">
          <div>
            <h3>Weather &amp; Mowing Recommendation 🌤️</h3>
            {weather?.updatedAt && (
              <span className="weather-updated">
                Updated at {weather.updatedAt}
              </span>
            )}
          </div>

          <form className="weather-search-form" onSubmit={handleWeatherSearch}>
            <input
              type="text"
              placeholder="City or ZIP (e.g. 63366 or Chicago,IL,US)"
              value={locationInput}
              onChange={(e) => setLocationInput(e.target.value)}
              aria-label="City name or ZIP code"
            />
            <button type="submit" disabled={weatherLoading}>
              {weatherLoading ? "Loading..." : "Update"}
            </button>
          </form>
        </div>

        {weatherError && <p className="weather-error">{weatherError}</p>}

        {weather && (
          <>
            {/* Current weather summary */}
            <div className="current-weather-bar">
              <div className="current-weather-main">
                <span className="weather-big-icon">
                  {getWeatherIcon(weather.condition)}
                </span>
                <div>
                  <div className="weather-temp">
                    {Math.round(weather.temperatureF)}°F
                  </div>
                  <div className="weather-location-label">
                    {weather.location} &bull; {weather.condition}
                  </div>
                </div>
              </div>

              <div className="current-weather-metrics">
                <span>
                  <strong>Feels Like:</strong> {Math.round(weather.feelsLikeF)}
                  °F
                </span>
                <span>
                  <strong>Humidity:</strong> {weather.humidity}%
                </span>
                <span>
                  <strong>Wind:</strong> {weather.windMph} mph
                </span>
                <span>
                  <strong>Rain Chance:</strong> {weather.precipitationChance}%
                </span>
              </div>
            </div>

            {/* Mowing recommendation banner */}
            <div
              className={`recommendation-box category-${(
                weather.mowingCategory || "sunny"
              )
                .toLowerCase()
                .replace(/\s+/g, "-")}`}
            >
              <p>
                {weather.mowingCategory === "Sunny" ? "✅ " : "⚠️ "}
                {weather.mowingAdvice}
              </p>
            </div>

            {/* 5-Day Forecast strip */}
            {Array.isArray(weather.forecast) && weather.forecast.length > 0 && (
              <div className="forecast-grid">
                {weather.forecast.map((dayItem, index) => (
                  <div
                    key={`${dayItem.day}-${index}`}
                    className="forecast-card"
                  >
                    <div className="forecast-day">{dayItem.day}</div>
                    <div className="forecast-icon">
                      {getWeatherIcon(dayItem.condition)}
                    </div>
                    <div className="forecast-condition">
                      {dayItem.condition}
                    </div>
                    <div className="forecast-temps">
                      <span className="temp-high">
                        {Math.round(dayItem.highF)}°
                      </span>
                      {" / "}
                      <span className="temp-low">
                        {Math.round(dayItem.lowF)}°
                      </span>
                    </div>
                    <div className="forecast-rain">
                      💧 {dayItem.precipitationChance}%
                    </div>
                  </div>
                ))}
              </div>
            )}
          </>
        )}
      </div>
      {/* Right-aligned + Add Task button matching wireframe */}
      <div className="add-task-bar" ref={formRef}>
        <button
          type="button"
          className="btn-add-task-toggle"
          onClick={() => {
            if (showForm && !editingTask) {
              closeAndClearForm();
            } else {
              setEditingTask(null);
              setSelectedItemId("");
              setTitle("");
              setFrequencyOption(FREQUENCY_PRESETS[0]);
              setCustomFrequency("");
              setShowForm(true);
              setError("");
            }
          }}
        >
          {showForm && !editingTask ? "Close Form" : "+ Add Task"}
        </button>
      </div>

      {error && <p className="error-message">{error}</p>}

      {/* Collapsible Add / Edit Task Form */}
      {showForm && (
        <form className="task-form" onSubmit={handleSaveTask}>
          <h3>{editingTask ? "Edit Routine" : "Add New Routine"}</h3>
          <div className="task-form-row">
            {items.length > 0 && !editingTask && (
              <div className="form-field">
                <label>Link Inventory Item (Optional): </label>
                <select
                  value={selectedItemId}
                  onChange={handleSelectInventoryItem}
                >
                  <option value="">-- Custom Routine (No Link) --</option>
                  {items.map((item) => (
                    <option key={item.id} value={item.id}>
                      {item.name || item.title}
                      {item.category ? ` (${item.category})` : ""}
                    </option>
                  ))}
                </select>
              </div>
            )}
            <div className="form-field">
              <label>Task Title: </label>
              <input
                type="text"
                placeholder="e.g. Watering Routine"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
              />
            </div>
            <div className="form-field">
              <label>Frequency: </label>
              <select
                value={frequencyOption}
                onChange={handleFrequencySelectChange}
              >
                {FREQUENCY_PRESETS.map((preset) => (
                  <option key={preset} value={preset}>
                    {preset}
                  </option>
                ))}
                <option value="Custom...">Custom...</option>
              </select>
              {frequencyOption === "Custom..." && (
                <input
                  type="text"
                  placeholder="e.g. Every 3 days, Every 3 months"
                  value={customFrequency}
                  onChange={(e) => setCustomFrequency(e.target.value)}
                  style={{ marginTop: "8px" }}
                />
              )}
            </div>
            <div className="task-form-buttons">
              <button className="btn-submit" type="submit">
                {editingTask ? "Update Task" : "Save Task"}
              </button>
              <button
                type="button"
                className="btn-cancel"
                onClick={closeAndClearForm}
              >
                Cancel
              </button>
            </div>
          </div>
        </form>
      )}

      {/* Recurring Routines cards list */}
      {tasks.length === 0 ? (
        <p className="empty-message">
          No routines yet. Click &ldquo;+ Add Task&rdquo; above to schedule your
          first routine!
        </p>
      ) : (
        <div className="schedule-cards">
          {tasks.map((item) => {
            const schedule = getTaskScheduleInfo(item);
            return (
              <div
                key={item.id}
                id={`task-card-${item.id}`}
                className={
                  item.id === highlightedTaskId
                    ? "schedule-card highlighted-task"
                    : "schedule-card"
                }
              >
                <h3>{item.title}</h3>
                <p className="interval">
                  <strong>Frequency:</strong> {item.frequency}
                </p>
                <p className="status">
                  <strong>Status:</strong> {schedule.displayStatus}
                </p>
                <div className="card-actions">
                  <button
                    type="button"
                    className="btn-mark-done"
                    onClick={() => handleComplete(item)}
                  >
                    {schedule.isUpToDate ? "Log Again" : "Mark as Done"}
                  </button>
                  <button
                    type="button"
                    className="btn-edit-task"
                    onClick={() => handleStartEdit(item)}
                  >
                    Edit
                  </button>
                  <button
                    type="button"
                    className="btn-delete-task"
                    onClick={() => handleDeleteTask(item.id)}
                  >
                    Delete
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Completion History card matching wireframe (task name left, Done Date right) */}
      <div className="completion-history-card">
        <div className="history-card-header">
          <h3>Completion History</h3>
          {completionHistory.length > 0 &&
            (!confirmClear ? (
              <button
                type="button"
                className="btn-clear-history"
                onClick={() => setConfirmClear(true)}
              >
                Clear History
              </button>
            ) : (
              <div className="clear-confirm-actions">
                <span className="clear-confirm-text">Clear all?</span>
                <button
                  type="button"
                  className="btn-clear-history"
                  onClick={() => {
                    handleClearHistory();
                    setConfirmClear(false);
                  }}
                >
                  Yes, Clear
                </button>
                <button
                  type="button"
                  className="btn-cancel-clear"
                  onClick={() => setConfirmClear(false)}
                >
                  Cancel
                </button>
              </div>
            ))}
        </div>

        {completionHistory.length === 0 ? (
          <p className="empty-history-text">
            No completed tasks logged yet. Click &ldquo;Mark as Done&rdquo; on a
            routine above to log it here.
          </p>
        ) : (
          <ul className="completion-history-list">
            {completionHistory.map((entry) => (
              <li key={entry.id} className="completion-history-row">
                <span className="history-task-name">{entry.title}</span>
                <span className="history-task-date">
                  Done {entry.completedDate}
                </span>
              </li>
            ))}
          </ul>
        )}
      </div>

      {/* General seasonal advice list */}
      <div className="seasonal-tips-section">
        <h3>Seasonal Lawn Care Tips 🍂🌱</h3>
        <ul className="tips-list">
          <li>
            <strong>Spring:</strong> Aerate soil and apply pre-emergent weed
            control.
          </li>
          <li>
            <strong>Summer:</strong> Water deeply in the early morning to reduce
            evaporation.
          </li>
          <li>
            <strong>Fall:</strong> Overseed thin areas and apply high-nitrogen
            fertilizer before frost.
          </li>
          <li>
            <strong>Winter:</strong> Keep lawn free of heavy debris and clean
            lawn mower blades.
          </li>
        </ul>
      </div>
    </div>
  );
}
