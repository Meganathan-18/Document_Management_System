import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import {
  getMyDocuments,
  downloadLatest,
  deleteDocument,
  viewDocument,
  shareDocument,
} from "../../api/documentService";

import {
  createFolder,
  getMyFolders,
  deleteFolder,
  downloadFolderZip,
  downloadEntireDrive,
} from "../../api/folderService";

import { getAllowedCategories } from "../../api/categoryService";

import pdfIcon from "../../assets/icons/pdf.png";
import imgIcon from "../../assets/icons/image.png";
import xlIcon from "../../assets/icons/excel.png";
import fileIcon from "../../assets/icons/file.png";

import "./Documents.css";

/* =========================
   SHARE BOX
========================= */
const ShareBox = ({ documentId, onClose }) => {
  const [userId, setUserId] = useState("");
  const [permission, setPermission] = useState("READ");

  const share = async (e) => {
    e.stopPropagation();
    if (!userId.trim()) return alert("Enter user ID");

    try {
      await shareDocument(documentId, { userId, permission });
      alert("Document shared successfully");
      setUserId("");
      onClose();
    } catch {
      alert("Failed to share document");
    }
  };

  return (
    <div className="share-box" onClick={(e) => e.stopPropagation()}>
      <input
        placeholder="User ID"
        value={userId}
        onChange={(e) => setUserId(e.target.value)}
        onClick={(e) => e.stopPropagation()}
        autoFocus
      />
      <select
        value={permission}
        onChange={(e) => setPermission(e.target.value)}
        onClick={(e) => e.stopPropagation()}
      >
        <option value="READ">READ</option>
        <option value="WRITE">WRITE</option>
      </select>
      <button onClick={share}>Share</button>
    </div>
  );
};

/* =========================
   DOCUMENTS PAGE
========================= */
const Documents = () => {
  const navigate = useNavigate();

  const [docs, setDocs] = useState([]);
  const [folders, setFolders] = useState([]);
  const [loading, setLoading] = useState(true);

  const [search, setSearch] = useState("");
  const [sortBy, setSortBy] = useState("name");
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState("ALL");

  const [openDocMenu, setOpenDocMenu] = useState(null);
  const [openFolderMenu, setOpenFolderMenu] = useState(null);
  const [selectedDocs, setSelectedDocs] = useState(new Set());

  const [showFolderModal, setShowFolderModal] = useState(false);
  const [folderName, setFolderName] = useState("");

  const [starred, setStarred] = useState(
    JSON.parse(localStorage.getItem("starredDocs") || "[]")
  );

  useEffect(() => {
    localStorage.setItem("starredDocs", JSON.stringify(starred));
  }, [starred]);

  useEffect(() => {
    loadAll();
    getAllowedCategories().then((res) => setCategories(res.data));

    const closeMenus = () => {
      setOpenDocMenu(null);
      setOpenFolderMenu(null);
    };
    document.addEventListener("click", closeMenus);
    return () => document.removeEventListener("click", closeMenus);
  }, []);

  const loadAll = async () => {
    try {
      const [docRes, folderRes] = await Promise.all([
        getMyDocuments(),
        getMyFolders(),
      ]);
      setDocs(docRes.data);
      setFolders(folderRes.data);
    } catch {
      alert("Failed to load content");
    } finally {
      setLoading(false);
    }
  };

  /* ===== HELPERS ===== */
  const toggleStar = (id) => {
    setStarred((prev) =>
      prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id]
    );
  };

  const toggleSelect = (id) => {
    setSelectedDocs((prev) => {
      const s = new Set(prev);
      s.has(id) ? s.delete(id) : s.add(id);
      return s;
    });
  };

  const getFileIcon = (title) => {
    const t = title.toLowerCase();
    if (t.endsWith(".pdf")) return pdfIcon;
    if (t.endsWith(".jpg") || t.endsWith(".png")) return imgIcon;
    if (t.endsWith(".xlsx") || t.endsWith(".xls")) return xlIcon;
    return fileIcon;
  };

  /* ===== ACTIONS ===== */
  const handleView = async (id) => {
    const res = await viewDocument(id);
    const blob = new Blob([res.data], { type: res.headers["content-type"] });
    window.open(URL.createObjectURL(blob), "_blank");
  };

  const handleDownload = async (id, title) => {
    const res = await downloadLatest(id);
    const url = URL.createObjectURL(res.data);
    const a = document.createElement("a");
    a.href = url;
    a.download = title;
    a.click();
  };

  const handleDelete = async (id) => {
    if (!window.confirm("Move to trash?")) return;
    await deleteDocument(id);
    setDocs((prev) => prev.filter((d) => d.id !== id));
  };

  const handleDeleteSelected = async () => {
    if (!selectedDocs.size) return;
    if (!window.confirm(`Delete ${selectedDocs.size} documents?`)) return;
    for (let id of selectedDocs) await deleteDocument(id);
    setDocs((prev) => prev.filter((d) => !selectedDocs.has(d.id)));
    setSelectedDocs(new Set());
  };

  /* ===== FOLDER ACTIONS ===== */
  const handleCreateFolder = async () => {
    if (!folderName.trim()) return;
    await createFolder(folderName);
    setFolderName("");
    setShowFolderModal(false);
    const res = await getMyFolders();
    setFolders(res.data);
  };

  const handleDeleteFolder = async (id) => {
    if (!window.confirm("Delete folder?")) return;
    await deleteFolder(id);
    setFolders((prev) => prev.filter((f) => f.id !== id));
  };

  const handleDownloadFolderZip = async (folder) => {
    const res = await downloadFolderZip(folder.id);
    const url = URL.createObjectURL(res.data);
    const a = document.createElement("a");
    a.href = url;
    a.download = `${folder.name}.zip`;
    a.click();
  };

  const handleDownloadAll = async () => {
    try {
      const res = await downloadEntireDrive();
      const url = URL.createObjectURL(res.data);
      const a = document.createElement("a");
      a.href = url;
      a.download = "MyDrive.zip";
      a.click();
    } catch {
      alert("Failed to download drive");
    }
  };

  /* ===== FILTER & SORT ===== */
  const filteredDocs = [...docs]
    .filter((d) => {
      if (!d.title.toLowerCase().includes(search.toLowerCase())) return false;
      if (selectedCategory === "ALL") return true;
      return d.categoryId === Number(selectedCategory);
    })
    .sort((a, b) =>
      sortBy === "name"
        ? a.title.localeCompare(b.title)
        : new Date(b.createdAt) - new Date(a.createdAt)
    );

  if (loading) return <div className="docs-loading">Loading...</div>;

  return (
    <div className="docs-page">
      {/* 🟦 BUBBLE BACKGROUND */}
      <div className="docs-bubble-bg">
        {Array.from({ length: 15 }).map((_, i) => (
          <span key={i} />
        ))}
      </div>

      <div className="docs-container">

        {/* ===== TOOLBAR ===== */}
        <div className="docs-toolbar">
          <div className="toolbar-left">
            <h2 className="docs-header-title">My Documents</h2>
            <div className="action-buttons">
              <button className="btn-primary" onClick={() => setShowFolderModal(true)}>
                ➕ New Folder
              </button>
              <button className="btn-secondary" onClick={handleDownloadAll}>
                📦 Download All
              </button>
              {selectedDocs.size > 0 && (
                <button className="btn-danger" onClick={handleDeleteSelected}>
                  🗑 Delete ({selectedDocs.size})
                </button>
              )}
            </div>
          </div>

          <div className="toolbar-right">
            <div className="search-wrapper">
              <span>🔍</span>
              <input
                placeholder="Search files..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </div>

            <div className="filters">
              <select value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
                <option value="name">Name</option>
                <option value="date">Date</option>
              </select>

              <select
                value={selectedCategory}
                onChange={(e) => setSelectedCategory(e.target.value)}
              >
                <option value="ALL">All Categories</option>
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>{c.name}</option>
                ))}
              </select>
            </div>
          </div>
        </div>

        {/* ===== FOLDERS GRID ===== */}
        {folders.length > 0 && (
          <div className="section-title">Folders</div>
        )}
        <div className="folder-grid">
          {folders.map((f) => (
            <div
              key={f.id}
              className="folder-card"
              onClick={() => navigate(`/user/folders/${f.id}`)}
            >
              <div className="folder-top">
                <span className="folder-icon">📁</span>
                <button
                  className="more-btn"
                  onClick={(e) => {
                    e.stopPropagation();
                    setOpenFolderMenu(openFolderMenu === f.id ? null : f.id);
                    setOpenDocMenu(null);
                  }}
                >
                  ⋮
                </button>
                {openFolderMenu === f.id && (
                  <div className="ctx-menu folder" onClick={(e) => e.stopPropagation()}>
                    <div onClick={() => handleDownloadFolderZip(f)}>Download Zip</div>
                    <div className="danger" onClick={() => handleDeleteFolder(f.id)}>Delete</div>
                  </div>
                )}
              </div>
              <div className="folder-name" title={f.name}>{f.name}</div>
            </div>
          ))}
        </div>

        {/* ===== DOCUMENTS GRID ===== */}
        {filteredDocs.length > 0 && (
          <div className="section-title">Files</div>
        )}

        {filteredDocs.length === 0 && folders.length === 0 && (
          <div className="docs-empty">No documents or folders found.</div>
        )}

        <div className="documents-grid">
          {filteredDocs.map((doc) => {
            const isSelected = selectedDocs.has(doc.id);
            return (
              <div key={doc.id} className={`doc-card ${isSelected ? 'selected' : ''}`}>
                <div className="doc-top">
                  <input
                    type="checkbox"
                    className="doc-checkbox"
                    checked={isSelected}
                    onChange={() => toggleSelect(doc.id)}
                    onClick={(e) => e.stopPropagation()}
                  />
                  <span
                    className={`star-icon ${starred.includes(doc.id) ? 'active' : ''}`}
                    onClick={(e) => {
                      e.stopPropagation();
                      toggleStar(doc.id);
                    }}
                  >
                    {starred.includes(doc.id) ? "⭐" : "☆"}
                  </span>
                  <button
                    className="more-btn"
                    onClick={(e) => {
                      e.stopPropagation();
                      setOpenDocMenu(openDocMenu === doc.id ? null : doc.id);
                      setOpenFolderMenu(null);
                    }}
                  >
                    ⋮
                  </button>

                  {openDocMenu === doc.id && (
                    <div className="ctx-menu" onClick={(e) => e.stopPropagation()}>
                      <div onClick={() => handleView(doc.id)}> View</div>
                      <div onClick={() => handleDownload(doc.id, doc.title)}>Download</div>
                      <div className="danger" onClick={() => handleDelete(doc.id)}>Delete</div>
                      <div className="divider"></div>
                      <ShareBox documentId={doc.id} onClose={() => setOpenDocMenu(null)} />
                    </div>
                  )}
                </div>

                <div
                  className="doc-preview"
                  onClick={() => navigate(`/user/documents/${doc.id}/versions`)}
                >
                  <img src={getFileIcon(doc.title)} alt="icon" />
                </div>

                <div className="doc-info">
                  <div className="doc-name" title={doc.title} onClick={() => navigate(`/user/documents/${doc.id}/versions`)}>{doc.title}</div>
                  {(doc.category?.name || doc.categoryName) && (
                    <span className="doc-badge">
                      {doc.category?.name || doc.categoryName}
                    </span>
                  )}
                </div>
              </div>
            );
          })}
        </div>

        {/* ===== MODAL ===== */}
        {showFolderModal && (
          <div className="modal-overlay">
            <div className="modal-content">
              <h3>New Folder</h3>
              <input
                autoFocus
                placeholder="Folder Name"
                value={folderName}
                onChange={(e) => setFolderName(e.target.value)}
              />
              <div className="modal-actions">
                <button className="btn-cancel" onClick={() => setShowFolderModal(false)}>Cancel</button>
                <button className="btn-confirm" onClick={handleCreateFolder}>Create</button>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default Documents;
