import { useEffect, useState } from "react";
import {
  getSharedWithMe,
  viewDocument,
  downloadLatest,
} from "../../api/documentService";
import pdfIcon from "../../assets/icons/pdf.png";
import imgIcon from "../../assets/icons/image.png";
import xlIcon from "../../assets/icons/excel.png";
import fileIcon from "../../assets/icons/file.png";
import "./SharedWithMe.css";

const SharedWithMe = () => {
  const [docs, setDocs] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadShared();
  }, []);

  const loadShared = async () => {
    try {
      const res = await getSharedWithMe();
      setDocs(res.data);
    } catch {
      alert("Failed to load shared documents");
    } finally {
      setLoading(false);
    }
  };

  const getFileIcon = (title) => {
    const t = title.toLowerCase();
    if (t.endsWith(".pdf")) return pdfIcon;
    if (t.endsWith(".jpg") || t.endsWith(".png")) return imgIcon;
    if (t.endsWith(".xlsx") || t.endsWith(".xls")) return xlIcon;
    return fileIcon;
  };

  const handleView = async (id) => {
    const res = await viewDocument(id);
    const blob = new Blob([res.data], {
      type: res.headers["content-type"],
    });
    window.open(URL.createObjectURL(blob), "_blank");
  };

  const handleDownload = async (id, title) => {
    const res = await downloadLatest(id);
    const url = URL.createObjectURL(res.data);
    const a = document.createElement("a");
    a.href = url;
    a.download = title;
    a.click();
    URL.revokeObjectURL(url);
  };

  if (loading) return <p className="shared-empty">Loading shared documents...</p>;

  return (
    <div className="shared-page">
      {/* ❄ SNOW BUBBLES BACKGROUND */}
      <div className="shared-bubble-bg">
        {Array.from({ length: 14 }).map((_, i) => (
          <span key={i} />
        ))}
      </div>

      <div className="shared-container">
        <h2 className="shared-title">🤝 Shared With Me</h2>

        {docs.length === 0 && (
          <div className="shared-empty">
            <div style={{ fontSize: "48px", marginBottom: "16px" }}>📭</div>
            No documents shared with you
          </div>
        )}

        <div className="shared-grid">
          {docs.map((doc) => (
            <div key={doc.id} className="shared-card">
              <div className="shared-card-icon">
                <img src={getFileIcon(doc.title)} alt="file" />
              </div>

              <div className="shared-card-content">
                <div className="shared-doc-title" title={doc.title}>
                  {doc.title}
                </div>
                <div className="shared-meta">
                  Version {doc.currentVersion}
                </div>
              </div>

              <div className="shared-card-actions">
                <button
                  className="btn-icon"
                  onClick={() => handleView(doc.id)}
                  title="View"
                >
                  👁
                </button>
                <button
                  className="btn-icon"
                  onClick={() => handleDownload(doc.id, doc.title)}
                  title="Download"
                >
                  ⬇
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};

export default SharedWithMe;
