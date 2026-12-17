import { Link } from "react-router-dom";

function Home() {
  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-100 px-4">
      <div className="bg-white shadow-xl rounded-3xl p-10 max-w-xl w-full text-center">
        <h1 className="text-4xl font-bold mb-4">SMAYA AI</h1>
        <p className="text-gray-600 mb-8">
          Your workspace assistant for files, PDFs, images, and media search.
        </p>
        <Link
          to="/chat"
          className="inline-block bg-blue-600 text-white px-6 py-3 rounded-xl hover:bg-blue-700"
        >
          Open Chat
        </Link>
      </div>
    </div>
  );
}

export default Home;