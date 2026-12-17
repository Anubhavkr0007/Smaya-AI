import {
  MessageSquarePlus,
  FolderOpen,
  Star,
  Settings,
  User,
  Search,
} from "lucide-react";

function Sidebar() {
  return (
    <div className="w-72 bg-white border-r flex flex-col">
      <div className="p-6 border-b flex items-center gap-3">
        <img src="/smaya-mark.png" alt="" aria-hidden="true" className="h-auto w-12" />
        <div>
          <h1 className="text-2xl font-bold">SMAYA AI</h1>
          <p className="text-sm text-gray-500">Workspace Assistant</p>
        </div>
      </div>

      <div className="flex-1 p-4 space-y-2 overflow-y-auto">
        <button className="w-full flex items-center gap-3 p-3 rounded-xl hover:bg-gray-100">
          <MessageSquarePlus size={20} />
          New Chat
        </button>

        <button className="w-full flex items-center gap-3 p-3 rounded-xl hover:bg-gray-100">
          <FolderOpen size={20} />
          Workspace
        </button>

        <button className="w-full flex items-center gap-3 p-3 rounded-xl hover:bg-gray-100">
          <Search size={20} />
          Search History
        </button>

        <button className="w-full flex items-center gap-3 p-3 rounded-xl hover:bg-gray-100">
          <Star size={20} />
          Favorites
        </button>

        <button className="w-full flex items-center gap-3 p-3 rounded-xl hover:bg-gray-100">
          <Settings size={20} />
          Settings
        </button>

        <div className="mt-8">
          <h2 className="text-sm font-semibold text-gray-500 mb-3">
            Recent Chats
          </h2>

          <div className="space-y-2">
            <div className="rounded-lg p-3 hover:bg-gray-100 cursor-pointer">
              Robotics Notes
            </div>
            <div className="rounded-lg p-3 hover:bg-gray-100 cursor-pointer">
              Java Project
            </div>
            <div className="rounded-lg p-3 hover:bg-gray-100 cursor-pointer">
              Resume
            </div>
            <div className="rounded-lg p-3 hover:bg-gray-100 cursor-pointer">
              Project Ideas
            </div>
          </div>
        </div>
      </div>

      <div className="border-t p-4 flex items-center gap-3">
        <User size={22} />
        <div>
          <p className="font-semibold">Anubhav</p>
          <p className="text-sm text-gray-500">Student</p>
        </div>
      </div>
    </div>
  );
}

export default Sidebar;