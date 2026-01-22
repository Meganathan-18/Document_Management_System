import { Outlet, NavLink } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import "./Layout.css";

const AdminLayout = () => {
  const { logout } = useAuth();

  return (
    <div className="layout-wrapper">
      {/* SIDEBAR */}
      <aside className="layout-sidebar">
        <div className="brand-container">
          <div className="brand-icon">🛡️</div>
          <h3 className="brand-text">ADMIN</h3>
        </div>

        <nav className="sidebar-nav">
          <div className="nav-section">
            <p className="nav-label">Management</p>
            <NavLink to="/admin/dashboard" end className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">🏠</span> <span>Dashboard</span>
            </NavLink>

            <NavLink to="/admin/users" className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">👥</span> <span>Users</span>
            </NavLink>

            <NavLink to="/admin/categories" className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">📂</span> <span>Categories</span>
            </NavLink>

            <NavLink to="/admin/category-permissions" className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">🔐</span> <span>Permissions</span>
            </NavLink>

            <NavLink to="/admin/reports/categories" className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">📊</span> <span>Reports</span>
            </NavLink>
          </div>
        </nav>
      </aside>

      {/* MAIN CONTENT */}
      <main className="layout-main">
        <header className="layout-header">
          <h2 className="header-title">Admin Console</h2>
          <div className="header-profile">
            <span className="badge badge-danger">Super Admin</span>
            <button onClick={logout} className="logout-btn" title="Logout">
              ⏻
            </button>
          </div>
        </header>
        <div className="layout-content">
          <Outlet />
        </div>
      </main>
    </div>
  );
};

export default AdminLayout;
