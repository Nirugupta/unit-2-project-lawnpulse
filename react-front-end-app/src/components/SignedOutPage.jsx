import { Link } from "react-router-dom";
import "./SignedOutPage.css";

// Confirmation screen shown after a user signs out
export function SignedOutPage() {
  return (
    <section className="signed-out-section">
      <div className="signed-out-card">
        <span role="img" aria-label="sprout" className="signed-out-icon">
          🌱
        </span>
        <h2>You've Been Signed Out</h2>
        <p>Your garden and tasks are saved. Log in again any time.</p>

        <div className="signed-out-actions">
          <Link to="/login" className="btn-signed-out-primary">
            Log In Again
          </Link>
          <Link to="/" className="btn-signed-out-secondary">
            Back to Home
          </Link>
        </div>
      </div>
    </section>
  );
}
