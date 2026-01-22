import { NavLink, Outlet } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import "./Layout.css";

const UserLayout = () => {
  const { auth, logout } = useAuth();

  return (
    <div className="layout-wrapper">
      {/* ===== Sidebar ===== */}
      <aside className="layout-sidebar">
        <div className="brand-container">
          <div className="brand-icon">📁</div>
          <h2 className="brand-text">DMS</h2>
        </div>

        <nav className="sidebar-nav">
          <div className="nav-section">
            <p className="nav-label">Main</p>
            <NavLink to="/user" end className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">🏠</span> <span>Dashboard</span>
            </NavLink>
            <NavLink to="/user/search" className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">🔍</span> <span>Search</span>
            </NavLink>
          </div>

          <div className="nav-section">
            <p className="nav-label">Documents</p>
            <NavLink to="/user/upload" className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">⬆</span> <span>Upload</span>
            </NavLink>
            <NavLink to="/user/documents" end className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">📄</span> <span>My Documents</span>
            </NavLink>
            <NavLink to="/user/documents/shared" className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">🤝</span> <span>Shared</span>
            </NavLink>
            <NavLink to="/user/starred" className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">⭐</span> <span>Starred</span>
            </NavLink>
            <NavLink to="/user/categories" className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">🗂</span> <span>Categories</span>
            </NavLink>
            <NavLink to="/user/trash" className={({ isActive }) => `nav-item ${isActive ? "active" : ""}`}>
              <span className="nav-icon">🗑</span> <span>Trash</span>
            </NavLink>
          </div>
        </nav>
      </aside>

      {/* ===== Main ===== */}
      <main className="layout-main">
        {/* ===== Header ===== */}
        <header className="layout-header">
          <h3 className="header-title">
            Welcome, <span className="highlight-text">{auth.username}</span> 👋
          </h3>

          <div className="header-profile">
            <div className="profile-info">
              <span className="profile-name">{auth.username}</span>
              <span className="profile-role">User</span>
            </div>

            <img
              src="https://cdn-icons-png.flaticon.com/512/3135/3135715.png"
              alt="User"
              className="profile-avatar"
            />

            <button onClick={logout} className="logout-btn" title="Logout">
              ⏻
            </button>
          </div>
        </header>

        {/* ===== Page Content ===== */}
        <section className="layout-content">
          <Outlet />
        </section>
      </main>
    </div>
  );
};

export default UserLayout;

