import { useEffect, useState } from "react";
import {
  getTrash,
  restoreDocument,
  permanentDelete,
} from "../../api/documentService";
import {
  restoreFolder,
  permanentDeleteFolder,
} from "../../api/folderService";
import pdfIcon from "../../assets/icons/pdf.png";
import imgIcon from "../../assets/icons/image.png";
import xlIcon from "../../assets/icons/excel.png";
import fileIcon from "../../assets/icons/file.png";
import "./Trash.css";

const Trash = () => {
  const [trash, setTrash] = useState([]);
  const [selected, setSelected] = useState(new Set());
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");

  /* ===== Load Trash Data ===== */
  useEffect(() => {
    const loadTrash = async () => {
      try {
        const res = await getTrash();
        setTrash(res.data);
      } catch {
        alert("Failed to load trash items");
      } finally {
        setLoading(false);
      }
    };
    loadTrash();
  }, []);

  /* ===== Calculation Helpers ===== */
  const daysLeft = (deletedAt) => {
    const d = new Date(deletedAt);
    d.setDate(d.getDate() + 30);
    return Math.max(0, Math.ceil((d - new Date()) / (1000 * 60 * 60 * 24)));
  };

  /* ===== Selection Logic ===== */
  const toggleSelect = (id) => {
    setSelected((prev) => {
      const next = new Set(prev);
      next.has(id) ? next.delete(id) : next.add(id);
      return next;
    });
  };

  const toggleSelectAll = () => {
    if (selected.size === filteredTrash.length) {
      setSelected(new Set());
    } else {
      setSelected(new Set(filteredTrash.map((item) => item.id)));
    }
  };

  const filteredTrash = trash.filter((item) =>
    (item.title || item.name).toLowerCase().includes(search.toLowerCase())
  );

  /* ===== Action Handlers ===== */
  const handleRestore = async (item) => {
    try {
      if (item.type === "FOLDER") {
        await restoreFolder(item.id);
      } else {
        await restoreDocument(item.id);
      }
      setTrash((prev) => prev.filter((t) => t.id !== item.id));
      setSelected((prev) => {
        const next = new Set(prev);
        next.delete(item.id);
        return next;
      });
    } catch {
      alert("Restore failed");
    }
  };

  const handleEmptyTrash = async () => {
    if (selected.size === 0) return;
    if (!window.confirm("Permanently delete selected items?")) return;
    try {
      for (const id of selected) {
        const item = trash.find((t) => t.id === id);
        if (item.type === "FOLDER") await permanentDeleteFolder(id);
        else await permanentDelete(id);
      }
      setTrash((prev) => prev.filter((t) => !selected.has(t.id)));
      setSelected(new Set());
    } catch {
      alert("Permanent delete failed");
    }
  };

  const getFileIcon = (title) => {
    if (!title) return fileIcon;
    const t = title.toLowerCase();
    if (t.endsWith(".pdf")) return pdfIcon;
    if (t.endsWith(".jpg") || t.endsWith(".png")) return imgIcon;
    if (t.endsWith(".xlsx") || t.endsWith(".xls")) return xlIcon;
    return fileIcon;
  };

  if (loading) return <div className="trash-loading">Loading trash...</div>;

  return (
    <div className="trash-page">
      {/* 🔴 WARM COLORFUL BUBBLES BACKGROUND */}
      <div className="trash-bubble-bg">
        {Array.from({ length: 15 }).map((_, i) => (
          <span key={i} />
        ))}
      </div>

      <div className="trash-container">

        {/* ===== TOOLBAR ===== */}
        <div className="trash-toolbar">
          <div className="toolbar-left">
            <h2 className="trash-header-title">Trash Bin</h2>
            <div className="action-buttons">
              <label className="select-all-btn">
                <input
                  type="checkbox"
                  checked={selected.size > 0 && selected.size === filteredTrash.length}
                  onChange={toggleSelectAll}
                />
                Select All
              </label>

              <button
                className="btn-empty"
                disabled={selected.size === 0}
                onClick={handleEmptyTrash}
              >
                Empty Selected ({selected.size})
              </button>
            </div>
            <p className="trash-subtitle">Items deleted &gt; 30 days ago are removed automatically</p>
          </div>

          <div className="toolbar-right">
            <div className="search-wrapper">
              <span>🔍</span>
              <input
                type="text"
                placeholder="Search trash..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </div>
          </div>
        </div>

        {/* Grid Content */}
        {filteredTrash.length === 0 ? (
          <div className="trash-empty">
            {search ? "No matching items found" : "Your trash is empty"}
          </div>
        ) : (
          <div className="trash-grid">
            {filteredTrash.map((item) => {
              const days = daysLeft(item.deletedAt);
              const isSelected = selected.has(item.id);
              const title = item.title || item.name;

              return (
                <div key={item.id} className={`trash-card ${isSelected ? 'selected' : ''}`}>
                  <div className="trash-card-top">
                    <input
                      type="checkbox"
                      className="card-checkbox"
                      checked={isSelected}
                      onChange={() => toggleSelect(item.id)}
                    />
                    <div className={`days-left-pill ${days < 5 ? 'urgent' : ''}`}>
                      {days} days left
                    </div>
                  </div>

                  <div className="card-content">
                    <div className="trash-file-icon">
                      {item.type === "FOLDER" ? (
                        <span style={{ fontSize: "40px" }}>📁</span>
                      ) : (
                        <img src={getFileIcon(title)} alt="file" />
                      )}
                    </div>

                    <h3 title={title} className="trash-item-title">
                      {title}
                    </h3>

                    <div className="trash-actions">
                      <button
                        className="btn-card-restore"
                        onClick={() => handleRestore(item)}
                      >
                        ♻ Restore
                      </button>
                    </div>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
};

export default Trash;