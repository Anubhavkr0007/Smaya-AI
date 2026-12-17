function Message({ sender, text }) {
  const isUser = sender === "user";

  return (
    <div className={`flex ${isUser ? "justify-end" : "justify-start"}`}>
      <div
        className={`max-w-[85%] md:max-w-lg rounded-2xl px-4 md:px-5 py-3 shadow-md ${
          isUser ? "bg-blue-600 text-white" : "bg-white text-gray-800"
        }`}
      >
        {text}
      </div>
    </div>
  );
}

export default Message;