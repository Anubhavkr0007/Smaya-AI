import { useState } from "react";
import { Paperclip, Send } from "lucide-react";
import { searchFiles } from "../services/searchService";

function ChatInput({ onSearchStart, onSearchResults, onError }) {
  const [query, setQuery] = useState("");
  const [loading, setLoading] = useState(false);

  const handleSearch = async (event) => {
    event?.preventDefault();
    const trimmedQuery = query.trim();
    if (!trimmedQuery || loading) return;

    try {
      setLoading(true);
      onSearchStart?.(trimmedQuery);
      const results = await searchFiles(trimmedQuery);
      onSearchResults(results, trimmedQuery);
      setQuery("");
    } catch (error) {
      onError?.(error.message || "Cannot connect to the SMAYA AI backend.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSearch} className="border-t bg-white p-3 md:p-4">
      <div className="flex items-center gap-2 md:gap-3">
        <button type="button" title="Attachments are not available yet" className="p-2 rounded-lg hover:bg-gray-100" onClick={() => onError?.("File attachment is not available yet.")}>
          <Paperclip size={20} />
        </button>

        <input
          type="search"
          placeholder={loading ? "Searching your files..." : "Ask SMAYA AI..."}
          value={query}
          onChange={(event) => setQuery(event.target.value)}
          disabled={loading}
          className="flex-1 border border-gray-300 rounded-xl px-3 md:px-4 py-3 outline-none focus:ring-2 focus:ring-blue-400"
        />

        <button
          type="submit"
          disabled={loading || !query.trim()}
          className="bg-blue-600 text-white p-3 rounded-xl shadow-sm hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-60"
        >
          <Send size={20} />
        </button>
      </div>
    </form>
  );
}

export default ChatInput;