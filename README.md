# NeuroSpark-AI


NeuroSpark-AI is an open-source AI-powered desktop workspace assistant built using **Java**, **React**, **Vite**, **HTML**, **CSS**, and **JavaScript**. It provides a modern chat interface that enables users to search, browse, and manage files stored on their local computer through an intuitive and responsive user interface.

Unlike cloud-based assistants, NeuroSpark-AI is designed to run entirely on the user's local machine. The application uses a Java backend for file searching and management, while the frontend provides a clean, interactive experience inspired by modern AI chat applications.

The primary objective of SMAYA AI is to simplify workspace management by allowing users to quickly locate documents, PDFs, images, videos, and folders from a single interface.

---

# Features

- Modern AI-inspired chat interface
- Fast local file searching
- Search PDFs, documents, images, videos, and folders
- Interactive file cards
- Real-time search results
- Lightweight Java backend
- REST API communication
- Responsive user interface
- Cross-platform support (Windows, Linux, and macOS)
- Fully local execution
- Open-source and customizable

---

# Screenshots



Suggested screenshots:

- Home Page
- Chat Interface
- Search Results
- File Preview
- Settings Page

Place screenshots inside:

```
docs/images/
```

Example:

```
docs/images/home.png
docs/images/chat.png
docs/images/search.png
docs/images/settings.png
```

---

# Architecture

```
                    +----------------------+
                    |      Frontend        |
                    |   React + Vite       |
                    +----------+-----------+
                               |
                          HTTP Requests
                               |
                               ▼
                    +----------------------+
                    |     Java Backend     |
                    |  Java HTTP Server    |
                    +----------+-----------+
                               |
                       File Search Service
                               |
                               ▼
                    +----------------------+
                    |   Local File System  |
                    +----------------------+
```

The frontend communicates with the Java backend through REST APIs. The backend searches the local file system and returns search results in JSON format, which are rendered dynamically by the React frontend.

---

# Requirements

Before running the project, install the following software:

- Java JDK 21 or later
- Node.js (Latest LTS Version)
- npm
- Git

Verify the installations:

```bash
java -version
node -v
npm -v
git --version
```

---

# Installation

## Clone the Repository

```bash
git clone https://github.com/Anubhavkr0007/SMAYA-AI.git
```

Move into the project directory:

```bash
cd SMAYA-AI
```

---

# Frontend Setup

Navigate to the frontend folder:

```bash
cd frontend
```

Install all frontend dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

The frontend will typically be available at:

```
http://localhost:5173
```

To generate a production build:

```bash
npm run build
```

To preview the production build locally:

```bash
npm run preview
```

---

# Backend Setup

Open a new terminal.

Navigate to the backend directory:

```bash
cd backend
```

Compile and run the Java backend according to your project structure.

Example:

```bash
java server.Main
```

The backend starts on:

```
http://localhost:8080
```

---

# Running the Application

Start the backend first.

```
Backend
↓

http://localhost:8080
```

Then start the frontend.

```
Frontend
↓

http://localhost:5173
```

Open your browser and visit:

```
http://localhost:5173
```

SMAYA AI will automatically communicate with the backend through REST APIs.

---

# Configuration

Current default configuration:

| Component | Value |
|----------|-------|
| Backend Port | 8080 |
| Frontend Port | 5173 |

If necessary, these values can be modified directly within the source code.

---

# Folder Structure

```
SMAYA-AI/
│
├── backend/
│   ├── lib/
│   ├── out/
│   └── src/
│       ├── controller/
│       ├── exception/
│       ├── model/
│       ├── server/
│       ├── service/
│       └── util/
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── assets/
│   │   ├── pages/
│   │   ├── App.jsx
│   │   ├── main.jsx
│   │   └── index.css
│   ├── package.json
│   ├── vite.config.js
│   └── node_modules/
│
├── docs/
│   └── images/
│
├── LICENSE
└── README.md
```

---

# Contributing

Contributions are welcome.

To contribute:

1. Fork the repository.
2. Create a new branch.
3. Make your changes.
4. Test the application.
5. Commit your changes.
6. Push the branch.
7. Open a Pull Request.

Please ensure your code follows the existing project structure and coding style.

---

# Roadmap

## Version 1.0

- Modern chat interface
- Local file search
- Responsive UI
- Java backend
- REST API communication

## Version 1.1

- Faster search engine
- Improved UI
- Better error handling
- Search optimization

## Version 2.0

- Advanced search filters
- Search history
- Favorites
- Multiple workspace support
- UI customization
- Performance improvements

---

# License

This project is licensed under the **MIT License**.

You are free to use, modify, distribute, and contribute to this project under the terms of the MIT License.

See the `LICENSE` file for complete details.

---

# Author

**Anubhav Kumar**

- GitHub: https://github.com/Anubhavkr0007

---

## Support the Project

If you like SMAYA AI, consider giving the repository a ⭐ on GitHub. Your support helps improve the project and encourages future development.
