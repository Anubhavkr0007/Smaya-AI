import { useState } from "react";
import { FileText, ExternalLink } from "lucide-react";
import { openFile } from "../services/api";

function FileCard({ file }) {
  const [opening, setOpening] = useState(false);
  const [error, setError] = useState("");

  if (!file) return null;

  const openSelectedFile = async () => {
    setOpening(true);
    setError("");

    try {
      await openFile(file.path);
    } catch (requestError) {
      setError(requestError.message);
    } finally {
      setOpening(false);
    }
  };

  return (
    <div className="bg-white rounded-2xl shadow border p-4 mb-4">
      <div className="flex items-center gap-3">
        <FileText size={32} className="text-red-500" />
        <div className="min-w-0 flex-1">
          <h2 className="font-semibold text-lg break-words">{file.name}</h2>
          <p className="text-gray-500 text-sm break-all">{file.path}</p>
          <p className="text-blue-600 text-sm font-medium">
            {file.type}{file.matchedBy === "content" ? " · matched inside the document" : ""}
          </p>
        </div>
      </div>

      <button
        type="button"
        onClick={openSelectedFile}
        disabled={opening}
        className="mt-4 flex items-center gap-2 bg-black text-white px-4 py-2 rounded-lg hover:bg-gray-800 disabled:opacity-60"
      >
        <ExternalLink size={18} />
        {opening ? "Opening..." : "Open File"}
      </button>

      {error && <p className="mt-2 text-sm text-red-600">{error}</p>}
    </div>
  );
}

export default FileCard;