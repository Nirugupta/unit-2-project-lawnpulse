import "./About.css";

// About component displaying application background, core features, security, and full-stack project details
export function About() {
  return (
    <div className="about-container">
      {/* Top hero summary card */}
      <section className="about-header-card">
        <h1>About LawnPulse</h1>
        <p>
          LawnPulse is a web application designed to help homeowners and
          gardening enthusiasts track lawn maintenance, log garden inventory,
          and plan seasonal care routines.
        </p>
      </section>

      {/* Explains why the app was built */}
      <section className="about-section">
        <h2>Our Purpose</h2>
        <p>
          Managing a lawn and garden can get overwhelming with different
          schedule needs for mowing, watering, and plant care. LawnPulse keeps
          all your essential details organized in one easy-to-use dashboard.
        </p>
      </section>

      {/* List of main app features */}
      <section className="about-section">
        <h2>Key Features</h2>
        <ul className="about-list">
          <li>
            <strong>Garden Inventory:</strong> Save plants and lawn zones to
            your account, with search and filters.
          </li>
          <li>
            <strong>Care Planner:</strong> Recurring routines with completion
            history.
          </li>
          <li>
            <strong>Live Weather:</strong> Current conditions and a 5-day
            forecast for your city or ZIP code.
          </li>
          <li>
            <strong>Smart Recommendations:</strong> Mowing and care advice based
            on the weather.
          </li>
          <li>
            <strong>Dashboard Reminders:</strong> Alerts for due and overdue
            tasks right on your home dashboard.
          </li>
        </ul>
      </section>

      {/* Step-by-step workflow */}
      <section className="about-section">
        <h2>How It Works</h2>
        <p>
          Create an account, add your garden items, schedule recurring care
          tasks, and follow live weather recommendations by city or ZIP code.
        </p>
      </section>

      {/* Authentication & account privacy */}
      <section className="about-section">
        <h2>Your Data &amp; Security</h2>
        <p>
          Passwords are securely hashed with BCrypt, and your garden inventory
          and care tasks stay private to your account.
        </p>
      </section>

      {/* Project info and full-stack tech details */}
      <section className="about-section">
        <h2>Project Info</h2>
        <p>
          Built with a React frontend and a Spring Boot backend with MySQL, as a
          LaunchCode full-stack project.
        </p>
      </section>
    </div>
  );
}
