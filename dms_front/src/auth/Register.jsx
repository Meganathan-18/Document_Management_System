import { useState, useEffect, useMemo } from "react";
import api from "../api/axios";
import { useNavigate, Link } from "react-router-dom";
import "./Auth.css";

/* ================= SNOWFALL UI ================= */

const Snowfall = () => {
  const snowflakes = useMemo(
    () =>
      Array.from({ length: 40 }).map(() => ({
        left: Math.random() * 100 + "%",
        duration: 6 + Math.random() * 6 + "s",
        delay: Math.random() * 5 + "s",
        size: 8 + Math.random() * 12 + "px",
      })),
    []
  );

  return (
    <div className="snow-container">
      {snowflakes.map((s, i) => (
        <span
          key={i}
          className="snowflake"
          style={{
            left: s.left,
            animationDuration: s.duration,
            animationDelay: s.delay,
            fontSize: s.size,
          }}
        >
          ❄
        </span>
      ))}
    </div>
  );
};

/* ================= REGISTER ================= */

const Register = () => {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [role, setRole] = useState("USER"); // 🔑 NEW
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  const isStrongPassword = (pwd) =>
    pwd.length >= 8 &&
    /[A-Z]/.test(pwd) &&
    /[a-z]/.test(pwd) &&
    /\d/.test(pwd);

  const handleRegister = async (e) => {
    e.preventDefault();
    setError("");

    if (password !== confirm) {
      setError("❌ Passwords do not match");
      return;
    }

    if (!isStrongPassword(password)) {
      setError(
        "🔒 Password must be at least 8 characters and include uppercase, lowercase & number"
      );
      return;
    }

    // ⚠️ Admin confirmation
    if (role === "ADMIN") {
      const confirmAdmin = window.confirm(
        "⚠️ You are registering as ADMIN. Continue?"
      );
      if (!confirmAdmin) return;
    }

    setLoading(true);

    try {
      const endpoint =
        role === "ADMIN" ? "/api/auth/register-admin" : "/api/auth/register";

      await api.post(endpoint, { username, password });

      alert(
        role === "ADMIN"
          ? "✅ Admin registered successfully"
          : "✅ User registered successfully"
      );

      navigate("/login");
    } catch {
      setError("❌ Username already exists");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      <Snowfall />

      {/* LEFT BRAND PANEL */}
      <div className="auth-left">
        <div className="brand-container">
          <div className="logo-icon">🛡️</div>
          <h1 className="brand-title">Secure</h1>
          <p className="brand-tagline">Enterprise Document Management System</p>
        </div>
        <div className="brand-footer">
          © 2026 Secure Corp. All rights reserved.
        </div>
      </div>

      {/* RIGHT REGISTER PANEL */}
      <div className="auth-right">
        <form onSubmit={handleRegister} className="auth-card">
          <div className="card-header">
            <h2 className="card-heading">Create Account</h2>
            <p className="card-subheading">Sign up to get started</p>
          </div>

          {error && <div className="error-banner">{error}</div>}

          <div className="input-group">
            <label className="input-label">Username</label>
            <input
              placeholder="e.g. jane.doe"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
              className="form-input"
            />
          </div>

          <div className="input-group">
            <label className="input-label">Password</label>
            <div className="password-box">
              <input
                type="password"
                placeholder="Password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                className="password-input"
              />
            </div>
          </div>

          <div className="input-group">
            <label className="input-label">Confirm Password</label>
            <div className="password-box">
              <input
                type="password"
                placeholder="Confirm Password"
                value={confirm}
                onChange={(e) => setConfirm(e.target.value)}
                required
                className="password-input"
              />
            </div>
          </div>

          {/* 🔘 ROLE SELECTION */}
          <div className="role-box">
            <label className="role-label">
              <input
                type="radio"
                value="USER"
                checked={role === "USER"}
                onChange={(e) => setRole(e.target.value)}
                className="role-radio"
              />
              User
            </label>

            {/* <label className="role-label">
              <input
                type="radio"
                value="ADMIN"
                checked={role === "ADMIN"}
                onChange={(e) => setRole(e.target.value)}
                className="role-radio"
              />
              Admin
            </label> */}
          </div>

          <div className="auth-actions">
            <button type="submit" className="auth-btn" disabled={loading}>
              {loading ? "Registering..." : "Register"}
            </button>
          </div>

          <div className="auth-link-box">
            <span>Already have an account? </span>
            <Link to="/login" className="auth-link">Sign in</Link>
          </div>
        </form>
      </div>
    </div>
  );
};

export default Register;

