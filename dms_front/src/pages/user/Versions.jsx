import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import {
  getVersions,
  uploadNewVersion,
  downloadVersion,
} from "../../api/documentService";
import "./Versions.css";

const Versions = () => {
  const { documentId } = useParams();
  const [versions, setVersions] = useState([]);
  const [file, setFile] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const loadVersions = async () => {
      try {
        const res = await getVersions(documentId);
        setVersions(res.data);
      } finally {
        setLoading(false);
      }
    };

    loadVersions();
  }, [documentId]);

  const handleUpload = async () => {
    if (!file) return alert("Select a file");

    await uploadNewVersion(documentId, file);
    setFile(null);

    const res = await getVersions(documentId);
    setVersions(res.data);
  };

  const handleDownload = async (versionId) => {
    const res = await downloadVersion(documentId, versionId);
    const url = window.URL.createObjectURL(res.data);

    const a = document.createElement("a");
    a.href = url;
    a.download = "document";
    a.click();

    window.URL.revokeObjectURL(url);
  };

  if (loading) return <div className="ver-loading">Loading history...</div>;

  return (
    <div className="ver-page">
      {/* 🟣 INDIGO BUBBLES BACKGROUND */}
      <div className="ver-bubble-bg">
        {Array.from({ length: 15 }).map((_, i) => (
          <span key={i} />
        ))}
      </div>

      <div className="ver-container">
        <h2 className="ver-title">📜 Version History</h2>

        <div className="ver-card">
          <div className="ver-upload-section">
            <h3 className="section-title">Upload New Version</h3>
            <div className="upload-controls">
              <input
                type="file"
                className="file-input"
                onChange={(e) => setFile(e.target.files[0])}
              />
              <button className="btn-upload" onClick={handleUpload}>
                ⬆ Upload
              </button>
            </div>
          </div>
        </div>

        <div className="ver-list-card">
          <h3 className="section-title">History ({versions.length})</h3>

          {versions.length === 0 ? (
            <div className="ver-empty">No previous versions found</div>
          ) : (
            <div className="ver-table-wrapper">
              <div className="ver-header">
                <span>Version</span>
                <span>Date Uploaded</span>
                <span>Action</span>
              </div>

              <div className="ver-body">
                {versions.map((v) => (
                  <div key={v.id} className="ver-row">
                    <span className="ver-badge">v{v.versionNumber}</span>
                    <span className="ver-date">
                      {new Date(v.uploadedAt).toLocaleString()}
                    </span>
                    <button
                      className="btn-download"
                      onClick={() => handleDownload(v.id)}
                    >
                      📥 Download
                    </button>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Versions;
