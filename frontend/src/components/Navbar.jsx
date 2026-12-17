import {
  Bell,
  Search,
  UserCircle,
} from "lucide-react";
import smayaWordmark from "../assets/smaya-wordmark.png";

function Navbar() {
  return (
    <div className="h-16 bg-white border-b flex items-center justify-between px-6">
      <div className="flex items-center gap-2">
        <img src="/smaya-mark.png" alt="" aria-hidden="true" className="h-auto w-12" />
        <img src={smayaWordmark} alt="SMAYA AI" className="h-auto w-32" />
      </div>

      <div className="flex items-center gap-4">
        <div className="hidden md:flex items-center gap-2 bg-gray-100 px-4 py-2 rounded-xl">
          <Search size={18} />
          <span className="text-sm text-gray-500">Search in workspace</span>
        </div>

        <button className="p-2 rounded-lg hover:bg-gray-100">
          <Bell size={20} />
        </button>

        <button className="p-2 rounded-lg hover:bg-gray-100">
          <UserCircle size={28} />
        </button>
      </div>
    </div>
  );
}

export default Navbar;