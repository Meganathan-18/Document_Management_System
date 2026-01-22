import { useParams, useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import api from "../../api/axios";
import { uploadToFolder } from "../../api/folderService";

import pdfIcon from "../../assets/icons/pdf.png";
import imgIcon from "../../assets/icons/image.png";
import xlIcon from "../../assets/icons/excel.png";
import fileIcon from "../../assets/icons/file.png";

import "./FolderDocuments.css";

export default function FolderDocuments() {
  const { folderId } = useParams();
  const navigate = useNavigate();

  const [docs, setDocs] = useState([]);
  const [file, setFile] = useState(null);
  const [loading, setLoading] = useState(true);

  const [openMenuId, setOpenMenuId] = useState(null);

  /* ================= LOAD DOCUMENTS ================= */
  const loadDocs = async () => {
    try {
      const res = await api.get(
        `api/documents/folders/${folderId}/documents`
      );
      setDocs(res.data);
    } catch {
      alert("Failed to load folder documents");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadDocs();
  }, [folderId]);

  /* ================= FILE ICON ================= */
  const getFileIcon = (title) => {
    const t = title.toLowerCase();
    if (t.endsWith(".pdf")) return pdfIcon;
    if (t.endsWith(".jpg") || t.endsWith(".png")) return imgIcon;
    if (t.endsWith(".xlsx") || t.endsWith(".xls")) return xlIcon;
    return fileIcon;
  };

  /* ================= ACTIONS ================= */
  const handleView = async (doc) => {
    const res = await api.get(
      `api/documents/${doc.id}/view`,
      { responseType: "blob" }
    );

    const blob = new Blob([res.data], {
      type: res.headers["content-type"],
    });

    const url = URL.createObjectURL(blob);
    window.open(url, "_blank");
    setOpenMenuId(null);
  };

  const handleDownload = async (doc) => {
    const res = await api.get(
      `api/documents/${doc.id}/download`,
      { responseType: "blob" }
    );

    const url = URL.createObjectURL(res.data);
    const a = document.createElement("a");
    a.href = url;
    a.download = doc.title;
    a.click();
    URL.revokeObjectURL(url);
    setOpenMenuId(null);
  };

  const handleDelete = async (doc) => {
    if (!window.confirm("Delete document?")) return;

    await api.delete(`api/documents/${doc.id}`);
    setDocs((prev) => prev.filter((d) => d.id !== doc.id));
    setOpenMenuId(null);
  };

  /* ================= UPLOAD ================= */
  const handleUpload = async () => {
    if (!file) return alert("Select a file");

    try {
      await uploadToFolder(folderId, file);
      alert("Document uploaded");
      setFile(null);
      loadDocs();
    } catch {
      alert("Upload failed");
    }
  };

  if (loading) return <p className="folder-empty">Loading...</p>;

  return (
    <div className="folder-docs-container">
      <h2 className="folder-docs-header">📂 Folder Files</h2>

      {/* ================= UPLOAD ================= */}
      <div className="folder-upload-section">
        <input
          type="file"
          className="folder-file-input"
          onChange={(e) => setFile(e.target.files[0])}
        />
        <button className="folder-upload-btn" onClick={handleUpload}>
          Upload
        </button>
      </div>

      {/* ================= FILE LIST ================= */}
      {docs.length === 0 ? (
        <p className="folder-empty">No documents in this folder</p>
      ) : (
        <div className="folder-docs-list">
          {docs.map((d) => (
            <div key={d.id} className="folder-doc-item">
              <img
                src={getFileIcon(d.title)}
                alt="file"
                className="folder-doc-icon"
              />

              <span
                className="folder-doc-name"
                onClick={() =>
                  navigate(`/user/documents/${d.id}/versions`)
                }
              >
                {d.title}
              </span>

              {/* ⋮ MENU BUTTON */}
              <button
                className="folder-doc-menu-btn"
                onClick={() =>
                  setOpenMenuId(openMenuId === d.id ? null : d.id)
                }
              >
                ⋮
              </button>

              {/* MENU */}
              {openMenuId === d.id && (
                <div className="folder-ctx-menu">
                  <div className="ctx-item" onClick={() => handleView(d)}>
                    👁 View
                  </div>

                  <div
                    className="ctx-item"
                    onClick={() => handleDownload(d)}
                  >
                    ⬇ Download
                  </div>
                  <div
                    className="ctx-item danger"
                    onClick={() => handleDelete(d)}
                  >
                    🗑 Delete
                  </div>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
