import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import api from "../../api/axios";
import { getAllowedCategories } from "../../api/categoryService";
import "./CategoryDocuments.css";

const CategoryDocuments = () => {
  const [categories, setCategories] = useState([]);
  const [selectedCategoryId, setSelectedCategoryId] = useState("");
  const [docs, setDocs] = useState([]);
  const [loading, setLoading] = useState(false);
  const [initLoading, setInitLoading] = useState(true);

  useEffect(() => {
    fetchCategories();
  }, []);

  const fetchCategories = async () => {
    try {
      const res = await getAllowedCategories();
      setCategories(res.data);
    } catch {
      alert("Failed to load categories");
    } finally {
      setInitLoading(false);
    }
  };

  const loadDocuments = async (id) => {
    if (!id) return;
    try {
      setLoading(true);
      const res = await api.get(`api/documents/category/${id}`);
      setDocs(res.data);
    } catch {
      alert("Failed to load documents");
    } finally {
      setLoading(false);
    }
  };

  const handleCategoryChange = (e) => {
    const id = e.target.value;
    setSelectedCategoryId(id);
    if (id) {
      loadDocuments(id);
    } else {
      setDocs([]);
    }
  };

  return (
    <div className="cat-page">
      {/* 🟣 INDIGO BUBBLES BACKGROUND */}
      <div className="cat-bubble-bg">
        {Array.from({ length: 15 }).map((_, i) => (
          <span key={i} />
        ))}
      </div>

      <div className="cat-container">
        <h2 className="cat-title">🗂 Browse by Category</h2>

        {/* Toolbar */}
        <div className="cat-toolbar">
          <div className="toolbar-input-group">
            <span className="search-icon">🔍</span>
            <select
              className="cat-select"
              value={selectedCategoryId}
              onChange={handleCategoryChange}
              disabled={initLoading}
            >
              <option value="">-- Select a Category --</option>
              {categories.map((cat) => (
                <option key={cat.id} value={cat.id}>
                  {cat.name}
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Table */}
        <div className="cat-table-wrapper">
          <div className="cat-table-header">
            <span>Document Name</span>
            <span>Version</span>
            <span>Action</span>
          </div>

          <div className="cat-table-body">
            {loading && <div className="cat-empty">Loading documents...</div>}

            {!loading && selectedCategoryId && docs.length === 0 && (
              <div className="cat-empty">No documents found in this category</div>
            )}

            {!loading && !selectedCategoryId && (
              <div className="cat-empty">Please select a category above</div>
            )}

            {!loading &&
              docs.map((d) => (
                <div className="cat-row" key={d.id}>
                  <div className="doc-info">
                    <span className="doc-icon">📄</span>
                    <span className="doc-name">{d.title}</span>
                  </div>

                  <span className="doc-version badge badge-blue">
                    v{d.currentVersion}
                  </span>

                  <Link
                    to={`/user/documents/${d.id}/versions`}
                    className="btn-view"
                  >
                    View Versions
                  </Link>
                </div>
              ))}
          </div>
        </div>
      </div>
    </div>
  );
};

export default CategoryDocuments;
