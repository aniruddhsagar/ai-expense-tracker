# AI-Powered Smart Expense Tracker

A full-stack expense tracker built with **Java Spring Boot**, **React**, **MySQL**, and **AI-powered auto-categorization**. Built as a portfolio project demonstrating enterprise Java backend skills combined with a modern React frontend and AI API integration.

## Features
- 🔐 User registration & login with JWT authentication (Spring Security)
- 💸 Add expenses via free-text description — AI automatically detects the spending category
- 📊 Dashboard with category breakdown (pie chart) and expense history
- 🗑️ Delete expenses
- 🤖 AI integration via OpenAI's Chat Completions API (with a keyword-based fallback if no API key is set, so the app still works offline)

## Tech Stack
| Layer      | Technology |
|------------|-----------|
| Backend    | Java 17, Spring Boot 3, Spring Security, Spring Data JPA, Hibernate |
| Database   | MySQL |
| Frontend   | React 18, React Router, Axios, Tailwind CSS, Recharts |
| Auth       | JWT (jjwt) |
| AI         | OpenAI API (gpt-4o-mini) |

## Project Structure
```
expense-tracker/
├── backend/     # Spring Boot REST API
└── frontend/    # React SPA
```

## Getting Started

### 1. Backend setup
```bash
cd backend

# Create the MySQL database
mysql -u root -p -e "CREATE DATABASE expense_tracker;"

# Set environment variables (or edit application.properties directly)
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=a-long-random-secret-at-least-32-characters
export OPENAI_API_KEY=sk-xxxx   # optional — app works without it via fallback categorization

mvn spring-boot:run
```
Backend runs on `http://localhost:8080`.

### 2. Frontend setup
```bash
cd frontend
npm install
npm start
```
Frontend runs on `http://localhost:3000`.

## API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Create a new account |
| POST | `/api/auth/login` | Log in and receive a JWT |
| GET | `/api/expenses` | Get all expenses for the logged-in user |
| POST | `/api/expenses` | Add an expense (AI auto-categorizes it) |
| GET | `/api/expenses/summary` | Get spending totals grouped by category |
| DELETE | `/api/expenses/{id}` | Delete an expense |

## Architecture
```
React (frontend) --HTTP/JWT--> Spring Boot Controller --> Service Layer --> Repository (JPA) --> MySQL
                                                        --> AIService --> OpenAI API
```

## Roadmap / Ideas for Extension
- Deploy backend to Render/Railway, frontend to Vercel
- Add monthly budget limits + alerts
- Add AI-generated natural-language monthly spending summary
- Dockerize both services with docker-compose

## License
MIT — free to use for learning and portfolio purposes.
