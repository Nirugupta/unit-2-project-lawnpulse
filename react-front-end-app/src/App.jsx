import { useState, useEffect } from "react";
import { Routes, Route, Navigate, useNavigate } from "react-router-dom";
import { fetchGardenItems, fetchCareTasks } from "./services/api.js";
import { Navbar } from "./components/Navbar.jsx";
import { Footer } from "./components/Footer.jsx";
import { GardenManager } from "./components/GardenManager.jsx";
import { HomeDashboard } from "./components/HomeDashboard.jsx";
import { CarePlanner } from "./components/CarePlanner.jsx";
import { About } from "./components/About.jsx";
import { AuthPage } from "./components/AuthPage.jsx";
import { SignedOutPage } from "./components/SignedOutPage.jsx";
import "./App.css";

// Main application component setting up router navigation, user session, and backend state
export default function App() {
  const navigate = useNavigate();

  // Restore logged-in user from localStorage if available
  const [currentUser, setCurrentUser] = useState(() => {
    const saved = localStorage.getItem("lawnpulse_user");
    return saved ? JSON.parse(saved) : null;
  });

  // Centralized state holding inventory items and care tasks from backend
  const [items, setItems] = useState([]);
  const [tasks, setTasks] = useState([]);

  // Fetch user's items and tasks from Spring Boot whenever currentUser changes
  useEffect(() => {
    async function loadUserData() {
      if (!currentUser) {
        setItems([]);
        setTasks([]);
        return;
      }

      try {
        const fetchedItems = await fetchGardenItems(currentUser.id);
        const fetchedTasks = await fetchCareTasks(currentUser.id);
        setItems(fetchedItems);
        setTasks(fetchedTasks);
      } catch (err) {
        console.error("Error loading user data:", err);
      }
    }

    loadUserData();
  }, [currentUser]);

  // Saves authenticated user session
  const handleLoginSuccess = (user) => {
    localStorage.setItem("lawnpulse_user", JSON.stringify(user));
    setCurrentUser(user);
  };

  // Clears user session, resets state, and redirects to sign-out confirmation page
  const handleLogout = () => {
    localStorage.removeItem("lawnpulse_user");
    sessionStorage.removeItem("lawnpulse_banner_dismissed");
    setCurrentUser(null);
    setItems([]);
    setTasks([]);
    navigate("/signed-out");
  };

  return (
    <div className="app-layout">
      <Navbar currentUser={currentUser} onLogout={handleLogout} />

      <main>
        <Routes>
          <Route
            path="/"
            element={
              <HomeDashboard
                currentUser={currentUser}
                inventoryCount={items.length}
                tasks={tasks}
              />
            }
          />
          <Route
            path="/login"
            element={<AuthPage onLoginSuccess={handleLoginSuccess} />}
          />
          <Route path="/signed-out" element={<SignedOutPage />} />
          <Route
            path="/inventory"
            element={
              currentUser ? (
                <GardenManager
                  currentUser={currentUser}
                  items={items}
                  setItems={setItems}
                />
              ) : (
                <Navigate to="/login" replace />
              )
            }
          />
          <Route
            path="/planner"
            element={
              currentUser ? (
                <CarePlanner
                  currentUser={currentUser}
                  tasks={tasks}
                  setTasks={setTasks}
                  items={items}
                />
              ) : (
                <Navigate to="/login" replace />
              )
            }
          />
          <Route path="/about" element={<About />} />
        </Routes>
      </main>

      <Footer />
    </div>
  );
}
