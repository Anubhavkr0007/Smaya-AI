import { Link } from "react-router-dom";
import smayaLogo from "../assets/smaya-logo.png";

function Home() {
  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-100 px-4">
      <div className="bg-white shadow-xl rounded-3xl p-10 max-w-xl w-full text-center">
        <img
          src={smayaLogo}
          alt="SMAYA AI"
          className="mx-auto mb-6 h-auto w-64 max-w-full"
        />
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