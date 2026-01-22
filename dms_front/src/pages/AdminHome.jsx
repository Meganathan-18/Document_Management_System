import { Link } from "react-router-dom";
import "./Dashboard.css"; // Ensure shared styles are used

export default function AdminHome() {
  return (
    <div className="dashboard-container">
      <header className="page-header custom-header">
        <div>
          <h1 className="page-title">Admin Dashboard</h1>
          <p className="page-subtitle">System Overview & Management</p>
        </div>
      </header>

      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon">👥</div>
          <div className="stat-info">
            <h3 className="stat-value">1,248</h3>
            <p className="stat-label">Total Users</p>
            <p className="trend-text badge-success">+12% this month</p>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon">📄</div>
          <div className="stat-info">
            <h3 className="stat-value">8,542</h3>
            <p className="stat-label">Active Documents</p>
            <p className="trend-text badge-info">+5% this week</p>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon">💾</div>
          <div className="stat-info">
            <h3 className="stat-value">450 GB</h3>
            <p className="stat-label">Storage Used</p>
            <p className="trend-text badge-warning">65% capacity</p>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon">🟢</div>
          <div className="stat-info">
            <h3 className="stat-value">99.9%</h3>
            <p className="stat-label">System Health</p>
            <p className="trend-text badge-success">Operational</p>
          </div>
        </div>
      </div>

      <div className="dashboard-card">
        <div className="card-header">
          <h3 className="card-title">Quick Actions</h3>
        </div>
        <div className="actions-grid">
          <Link to="/admin/users" className="btn btn-secondary action-btn">
            Manage Users
          </Link>
          <Link to="/admin/categories" className="btn btn-secondary action-btn">
            System Categories
          </Link>
          <Link to="/admin/reports/categories" className="btn btn-secondary action-btn">
            View Reports
          </Link>
        </div>
      </div>
    </div>
  );
}


