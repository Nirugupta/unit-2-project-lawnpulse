import { NavLink } from "react-router-dom";
import "./Navbar.css";

// Header navigation component displaying Appname with logo, active routing links, and user auth controls
export function Navbar({ currentUser, onLogout }) {
  const displayName = currentUser?.username || currentUser?.name;

  return (
    <header className="navbar-header">
      <div className="navbar-container">
        {/* Brand logo link routing to home dashboard */}
        <NavLink to="/" className="navbar-brand">
          <span role="img" className="logo-icon">
            🌱
          </span>{" "}
          LawnPulse
        </NavLink>

        {/* Navigation links and user session controls */}
        <div className="navbar-right">
          <nav className="navbar-links">
            <NavLink
              to="/"
              className={({ isActive }) =>
                isActive ? "nav-link active" : "nav-link"
              }
            >
              Home
            </NavLink>
            {currentUser && (
              <>
                <NavLink
                  to="/inventory"
                  className={({ isActive }) =>
                    isActive ? "nav-link active" : "nav-link"
                  }
                >
                  Garden
                </NavLink>
                <NavLink
                  to="/planner"
                  className={({ isActive }) =>
                    isActive ? "nav-link active" : "nav-link"
                  }
                >
                  Planner
                </NavLink>
              </>
            )}
            <NavLink
              to="/about"
              className={({ isActive }) =>
                isActive ? "nav-link active" : "nav-link"
              }
            >
              About
            </NavLink>
          </nav>

          {currentUser ? (
            <div className="nav-user-group">
              <span className="nav-user-greeting">Hi, {displayName}</span>
              <button
                type="button"
                className="btn-nav-logout"
                onClick={onLogout}
              >
                Logout
              </button>
            </div>
          ) : (
            <NavLink to="/login" className="btn-nav-login">
              Log In
            </NavLink>
          )}
        </div>
      </div>
    </header>
  );
}
