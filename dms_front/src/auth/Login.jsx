import { useState, useEffect, useMemo } from "react";
import api from "../api/axios";
import { useNavigate, Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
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

/* ================= LOGIN ================= */

const Login = () => {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const { login } = useAuth();
  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const res = await api.post("/api/auth/login", { username, password });

      login(res.data.userId, res.data.role);
      navigate(res.data.role === "ADMIN" ? "/admin" : "/user");

    } catch (err) {
      console.log("LOGIN ERROR:", err);

      if (err.response) {
        console.log("STATUS:", err.response.status);
        console.log("DATA:", err.response.data);

        if (err.response.status === 401) {
          setError("❌ Invalid username or password");
        } else if (err.response.status === 403) {
          setError("⛔ User is blocked by admin");
        } else {
          setError("⚠️ Server error (500). Check backend logs.");
        }
      } else {
        setError("🌐 Cannot connect to backend");
      }
    }
    finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page">
      {/* ❄ SNOWFALL OVERLAY */}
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

      {/* RIGHT AUTH PANEL */}
      <div className="auth-right">
        <form onSubmit={handleLogin} className="auth-card">
          <div className="card-header">
            <h2 className="card-heading">Welcome Back</h2>
            <p className="card-subheading">Sign in to continue to your dashboard</p>
          </div>

          {error && <div className="error-banner">{error}</div>}

          <div className="input-group">
            <label className="input-label">Username</label>
            <input
              placeholder="e.g. john.doe"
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
                type={showPassword ? "text" : "password"}
                placeholder="••••••••"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                className="password-input"
              />
              <span
                onClick={() => setShowPassword(!showPassword)}
                className="eye-icon"
              >
                {showPassword ? "Hide" : "Show"}
              </span>
            </div>
          </div>

          <div className="auth-actions">
            <button type="submit" className="auth-btn" disabled={loading}>
              {loading ? "Signing in..." : "Sign In"}
            </button>
          </div>

          <div className="auth-link-box">
            <span>New here? </span>
            <Link to="/register" className="auth-link">Create an account</Link>
          </div>
        </form>
      </div>
    </div>
  );
};

export default Login;

