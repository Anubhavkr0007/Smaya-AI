import { useState, useRef, useEffect } from "react";
import Message from "./Message";
import ChatInput from "./ChatInput";
import FileCard from "./FileCard";

function ChatWindow() {
  const messagesEndRef = useRef(null);
  const [messages, setMessages] = useState([
    {
      sender: "ai",
      text: "Hello! I'm SMAYA AI. Search any file, PDF, image or folder."
    }
  ]);
  const [results, setResults] = useState([]);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, results]);

  const handleSearchStart = (query) => {
    setResults([]);
    setMessages((previous) => [
      ...previous,
      { sender: "user", text: `Search: ${query}` }
    ]);
  };

  const handleSearchResults = (response) => {
    const files = response.results || [];
    const seconds = ((response.tookMs || 0) / 1000).toFixed(1);
    let text = files.length
      ? `Found ${files.length} matching file(s) in ${seconds}s.`
      : `No matching files found (${seconds}s). Try a different keyword.`;
    if (response.partial) {
      text += " The search stopped early to stay fast, so try a more specific keyword for complete results.";
    }
    setMessages((previous) => [...previous, { sender: "ai", text }]);
    setResults(files);
  };

  const handleError = (message) => {
    setMessages((previous) => [
      ...previous,
      { sender: "ai", text: message }
    ]);
  };

  return (
    <div className="flex flex-col flex-1 min-h-0 bg-gray-100">
      <div className="flex-1 overflow-y-auto p-4 md:p-8 space-y-4">
        {messages.map((message, index) => (
          <Message
            key={`${message.sender}-${index}`}
            sender={message.sender}
            text={message.text}
          />
        ))}

        {results.map((file, index) => (
          <FileCard key={`${file.path}-${index}`} file={file} />
        ))}

        <div ref={messagesEndRef} />
      </div>

      <ChatInput
        onSearchStart={handleSearchStart}
        onSearchResults={handleSearchResults}
        onError={handleError}
      />
    </div>
  );
}

export default ChatWindow;