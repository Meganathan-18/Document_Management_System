import { useNavigate } from "react-router-dom";
import "./Dashboard.css";

const Dashboard = () => {
  const navigate = useNavigate();

  return (
    <div className="dashboard-page">
      {/* 🟣 INDIGO BUBBLES BACKGROUND */}
      <div className="dashboard-bubble-bg">
        {Array.from({ length: 15 }).map((_, i) => (
          <span key={i} />
        ))}
      </div>

      <div className="dashboard-container">

        {/* ===== HERO SECTION ===== */}
        <div className="dashboard-hero">
          <div className="hero-content">
            <h1 className="hero-title">Welcome Back! 👋</h1>
            <p className="hero-subtitle">
              Your secure Enterprise Document Management System.
              Manage files, track versions, and collaborate efficiently in a modern workspace.
            </p>
          </div>
          <div className="hero-circle hero-circle-1" />
          <div className="hero-circle hero-circle-2" />
        </div>

        {/* ===== STATS GRID ===== */}
        <div className="stats-grid">
          <div className="stat-card" onClick={() => navigate("/user/documents")}>
            <div className="stat-icon">📁</div>
            <div className="stat-info">
              <h3 className="stat-value">My Documents</h3>
              <p className="stat-label">Manage Files & Folders</p>
            </div>
          </div>

          <div className="stat-card" onClick={() => navigate("/user/documents/shared")}>
            <div className="stat-icon">🕒</div>
            <div className="stat-info">
              <h3 className="stat-value">Recent Activity</h3>
              <p className="stat-label">Track Changes</p>
            </div>
          </div>

          <div className="stat-card">
            <div className="stat-icon">📊</div>
            <div className="stat-info">
              <h3 className="stat-value">Analytics</h3>
              <p className="stat-label">Storage Usage</p>
            </div>
          </div>
        </div>

        {/* ===== CONTENT AREA ===== */}
        <div className="dashboard-content">

          {/* Quick Actions */}
          <div className="content-card">
            <h3 className="card-title">⚡ Quick Actions</h3>
            <div className="actions-grid">
              <button
                className="action-btn btn-upload"
                onClick={() => navigate("/user/upload")}
              >
                ⬆ Upload File
              </button>

              <button
                className="action-btn btn-folder"
                onClick={() => navigate("/user/documents")}
              >
                ➕ New Folder
              </button>

              <button
                className="action-btn btn-trash"
                onClick={() => navigate("/user/trash")}
              >
                🗑 Trash Bin
              </button>
            </div>
          </div>

          {/* System Overview */}
          <div className="content-card">
            <h3 className="card-title">ℹ System Overview</h3>
            <p className="system-text">
              Securely manage your enterprise documents with version control,
              restore capabilities, and granular access permissions found in the
              Documents tab.
            </p>
          </div>

        </div>
      </div>
    </div>
  );
};

export default Dashboard;
