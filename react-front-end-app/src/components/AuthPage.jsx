import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { loginUser, registerUser } from "../services/api.js";
import "./AuthPage.css";

// Login and registration component for user authentication
export function AuthPage({ onLoginSuccess }) {
  const [isRegister, setIsRegister] = useState(false);
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [error, setError] = useState("");

  const navigate = useNavigate();

  // Live requirement checks matching RegisterRequest.java
  const isUsernameValid =
    username.trim().length >= 2 && username.trim().length <= 50;
  const isPasswordValid = password.length >= 8;

  // Validates inputs and submits login or registration request
  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");

    if (isRegister && !isUsernameValid) {
      setError("Username must be between 2 and 50 characters.");
      return;
    }

    if (isRegister && !isPasswordValid) {
      setError("Password must be at least 8 characters.");
      return;
    }

    if (isRegister && password !== confirmPassword) {
      setError("Passwords do not match. Please re-enter your password.");
      return;
    }

    try {
      const user = isRegister
        ? await registerUser({ username: username.trim(), email, password })
        : await loginUser({ email, password });

      onLoginSuccess(user);
      navigate("/", { state: { isNewUser: isRegister } });
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <section className="auth-section">
      <form className="auth-form" onSubmit={handleSubmit}>
        <h2>{isRegister ? "Create Account 🌱" : "Log In to LawnPulse 🌱"}</h2>

        {error && <p className="error-message">{error}</p>}

        {isRegister && (
          <div className="form-field">
            <label>Username: </label>
            <input
              type="text"
              placeholder="e.g. john (2–50 characters)"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              minLength={2}
              maxLength={50}
              required
            />
          </div>
        )}

        <div className="form-field">
          <label>Email: </label>
          <input
            type="email"
            placeholder="e.g. you@example.com"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
        </div>

        <div className="form-field">
          <label>Password: </label>
          <div className="password-input-wrapper">
            <input
              type={showPassword ? "text" : "password"}
              placeholder={
                isRegister ? "At least 8 characters" : "Enter your password"
              }
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              minLength={isRegister ? 8 : undefined}
              required
            />
            <button
              type="button"
              className="btn-toggle-password"
              onClick={() => setShowPassword(!showPassword)}
              aria-label={showPassword ? "Hide password" : "Show password"}
              title={showPassword ? "Hide password" : "Show password"}
            >
              {showPassword ? "🙈" : "👁️"}
            </button>
          </div>

          {/* Live password requirement indicator during registration */}
          {isRegister && (
            <ul className="password-rules-list">
              <li className={isPasswordValid ? "rule-valid" : "rule-pending"}>
                {isPasswordValid ? "✅" : "⚪"} At least 8 characters
              </li>
            </ul>
          )}
        </div>

        {isRegister && (
          <div className="form-field">
            <label>Confirm Password: </label>
            <div className="password-input-wrapper">
              <input
                type={showConfirmPassword ? "text" : "password"}
                placeholder="Re-enter your password"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                minLength={8}
                required
              />
              <button
                type="button"
                className="btn-toggle-password"
                onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                aria-label={
                  showConfirmPassword ? "Hide password" : "Show password"
                }
                title={showConfirmPassword ? "Hide password" : "Show password"}
              >
                {showConfirmPassword ? "🙈" : "👁️"}
              </button>
            </div>
          </div>
        )}

        <button className="btn-submit" type="submit">
          {isRegister ? "Register" : "Log In"}
        </button>

        <p className="auth-switch">
          {isRegister ? "Already have an account?" : "Don't have an account?"}{" "}
          <button
            type="button"
            className="btn-switch-mode"
            onClick={() => {
              setIsRegister(!isRegister);
              setConfirmPassword("");
              setError("");
            }}
          >
            {isRegister ? "Log In" : "Register"}
          </button>
        </p>
      </form>
    </section>
  );
}
