import { useAuth } from "../context/AuthContext";
import { Link } from "react-router-dom";
import "./Dashboard.css";

export default function UserHome() {
  const { auth } = useAuth();

  return (
    <div className="dashboard-container">
      <div className="hero-section">
        <div className="hero-content">
          <h1 className="hero-title">Welcome back, {auth?.username}!</h1>
          <p className="hero-subtitle">
            Manage your documents, upload new files, and collaborate with your team efficiently.
          </p>
          <div className="hero-actions">
            <Link to="/user/upload" className="btn btn-primary">
              Upload Document ⬆
            </Link>
            <Link to="/user/documents" className="btn btn-secondary">
              View My Files 📄
            </Link>
          </div>
        </div>
        <div className="hero-decoration">
          <div className="circle circle-1"></div>
          <div className="circle circle-2"></div>
        </div>
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon">📂</div>
          <div className="stat-info">
            <h3 className="stat-value">12</h3>
            <p className="stat-label">Documents</p>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon">⭐</div>
          <div className="stat-info">
            <h3 className="stat-value">5</h3>
            <p className="stat-label">Starred</p>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon">☁️</div>
          <div className="stat-info">
            <h3 className="stat-value">2.4 GB</h3>
            <p className="stat-label">Used Space</p>
          </div>
        </div>
      </div>
    </div>
  );
}


