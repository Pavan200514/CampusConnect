# CampusConnect – AI-Powered Campus Complaint Management System

Students report campus issues, AI helps triage them, and administrators stay in control of every decision.

CampusConnect is a full-stack web application that simplifies campus complaint management. Students submit and track complaints, staff manage assigned issues, and administrators monitor resolution. Locally hosted AI models assist with complaint classification, priority suggestions, summarization, duplicate detection, safety flagging, and knowledge retrieval.

## Screenshots

### Admin Dashboard
![Admin Dashboard](docs/screenshots/admin-dashboard.png)

### Smart Staff Assignment
![Smart Staff Assignment](docs/screenshots/smart-staff-assignment.png)

### Complaint Tracking
![Complaint Tracking](docs/screenshots/complaint-tracking.png)

### RAG Knowledge Assistant
![RAG Knowledge Assistant](docs/screenshots/knowledge-assistant.png)

### Admin Dashboard – AI Recommendation Review

![Admin dashboard showing AI recommendation review](docs/screenshots/admin-ai-review.png)

Administrators review AI-generated category and priority suggestions and can accept or override them.

### Smart Staff Assignment

![Smart staff assignment recommendation](docs/screenshots/smart-staff-assignment.png)

The system recommends eligible staff based on category and workload. The administrator makes the final assignment.

### Complaint Tracking

![Student complaint tracking](docs/screenshots/complaint-tracking.png)

Students can track complaint status and view their complaint history.

### RAG Knowledge Assistant

![RAG knowledge assistant showing answer sources](docs/screenshots/knowledge-assistant.png)

The Knowledge Assistant retrieves relevant information and displays source references with its answers.

## Highlights

- **AI recommends, humans decide:** AI suggestions can be reviewed and overridden.
- **Rule-based staff assignment:** Staff recommendations use category eligibility, workload, and assignment history, not an LLM.
- **Transparent evaluation:** AI results and known limitations are documented honestly.
- **Automated backend testing:** The latest recorded test run passed 32 tests.

## Key Features

### 1. Complaint Management

- Students submit complaints and track their status.
- Staff view and manage assigned complaints.
- Administrators assign and reassign complaints.
- Status history records complaint updates.

### 2. AI-Powered Complaint Classification

- Predicts complaint categories.
- Suggests complaint priority levels.
- Uses a locally hosted Ollama language model.

### 3. Smart Staff Assignment

- Recommends eligible staff based on complaint category.
- Considers staff workload and assignment history.
- Requires administrator approval before assignment.

### 4. AI Complaint Summarization

- Generates concise summaries of lengthy complaints.
- Helps administrators and staff understand issues quickly.
- Preserves the original complaint description.

### 5. Duplicate Complaint Detection

- Uses text embeddings and cosine similarity.
- Identifies potentially similar complaints.
- Helps reduce repeated complaint handling.

### 6. RAG-Based Knowledge Assistant

- Retrieves relevant information from a knowledge base.
- Generates answers using retrieved context.
- Shows source references with each answer.

### 7. Safety and Privacy Flagging

- Uses predefined rule-based patterns to detect certain safety-related phrases.
- Identifies possible personal information, such as phone numbers and email addresses.
- Flags complaints for human review.
- This is an initial baseline and has limitations with varied or unseen wording.

### 8. Authentication and Role-Based Access

- JWT-based authentication.
- Separate STUDENT, STAFF, and ADMIN roles.
- Role-based access control for protected operations.

### 9. Notifications and Audit Logging

- Keeps users informed about complaint updates.
- Records important administrative actions.

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java, Spring Boot, Spring Security, Spring Data JPA, Hibernate, JWT |
| Database | MySQL, Flyway |
| Frontend | React, Vite, JavaScript, Tailwind CSS, Axios |
| AI Service | Python, FastAPI, Ollama |
| Language Model | Qwen3:4b |
| Embedding Model | Qwen3 Embedding:0.6b |
| AI Techniques | Prompt-based classification, text embeddings, cosine similarity, RAG |
| Tools | Git, GitHub, Postman, Maven, npm, VS Code |

## System Architecture

CampusConnect uses separate services for the frontend, backend, and AI processing.

```mermaid
flowchart TD
    U[Student / Staff / Admin] --> F[React Frontend]
    F --> B[Spring Boot Backend]
    B --> D[(MySQL Database)]
    B --> A[FastAPI AI Service]
    A --> O[Ollama]
    O --> M1[Qwen3 4B - Language Model]
    O --> M2[Qwen3 Embedding 0.6B - Embeddings]
```

The React frontend communicates with the Spring Boot backend. The backend handles authentication, authorization, business logic, and database operations. When AI functionality is needed, it communicates with the FastAPI service, which uses locally hosted Ollama models.

## Complaint Workflow

1. A student logs in and submits a complaint.
2. The AI service assists with category and priority prediction.
3. The system checks for potential safety and privacy risks.
4. The complaint is stored in the database.
5. An administrator reviews the complaint and assigns eligible staff.
6. Staff members work on the assigned complaint.
7. The complaint moves through the following statuses:

   `SUBMITTED → ASSIGNED → IN_PROGRESS → RESOLVED → CLOSED`

8. Students track progress and receive notifications.

## Human Oversight

- AI predictions are recommendations, not final decisions.
- Administrators can review and override AI suggestions.
- Staff assignment requires administrator approval.
- Original complaint descriptions are preserved.
- Safety-related flags are intended to support human review, not replace it.

## Project Structure

```text
CampusConnect/
│
├── ai-dataset/              # AI evaluation datasets
│
├── ai-service/              # Python FastAPI AI service
│   └── knowledge_base/      # Knowledge Assistant documents
│
├── campusconnect/           # Spring Boot backend
│
├── frontend/                # React frontend
│
└── README.md
```

## AI Evaluation & Limitations

The AI components were evaluated using manually prepared synthetic datasets with locally hosted Ollama models. These are small, preliminary experiments and should not be interpreted as guarantees of real-world performance.

### Evaluation Methodology

The classification dataset contains 100 complaints:

- 80 development examples.
- 20 test examples.

The classification prompt was refined using the development split. The 20 test examples were evaluated once after prompt refinement and were not used for tuning.

The results below are based on these small datasets. Larger, more diverse, independently collected datasets are needed for stronger validation.

### 1. Complaint Classification

Evaluated on 20 test complaints. Each complaint represents 5 percentage points.

| Metric | Result |
|---|---:|
| Category Accuracy | 95% |
| Priority Accuracy | 65% |
| HIGH Priority Recall | 60% |
| Category and Priority Both Correct | 60% |

Category prediction performed better than priority prediction. Priority is more subjective, and HIGH priority recall is only 60%. Administrator review of AI priority suggestions is therefore essential.

### 2. Duplicate Complaint Detection

Evaluated on 20 manually labelled synthetic complaint pairs.

| Metric | Result |
|---|---:|
| Precision | 100% |
| Recall | 100% |
| True Positives | 10 |
| True Negatives | 10 |

This is a small synthetic benchmark and does not represent expected production performance. More varied, real-world complaint pairs are needed for reliable evaluation.

### 3. Safety Detection

Safety detection currently uses predefined rule-based patterns rather than a dedicated AI safety model.

- A 37-case synthetic development set reached 100% recall after pattern refinement.
- A separate 30-case challenge set with varied wording reached 0% recall.

The challenge-set result demonstrates that the current rules do not generalize well to unseen phrasing. The development result should not be interpreted as evidence of reliable real-world safety detection.

This component needs broader validation and a stronger approach before it can be relied upon in real use. Human review remains essential for safety-related complaints.

## Testing

### Backend

- Automated tests run with Maven.
- Tests cover authentication, complaint management, and core backend behavior.
- Latest recorded run: **32 tests passed**.

Run from the `campusconnect` directory:

```bash
./mvnw clean test
```

On Windows PowerShell:

```powershell
.\mvnw clean test
```

### Frontend

The production build was verified successfully using Vite.

Run from the `frontend` directory:

```bash
npm install
npm run build
```

### AI Service

- FastAPI endpoints tested.
- Classification, duplicate detection, and safety detection evaluated using synthetic datasets.
- Local Ollama model connectivity verified.

## Getting Started

### Prerequisites

Install the following:

- Java 25
- MySQL 8
- Python 3.11
- Node.js and npm
- Ollama
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/Pavan200514/CampusConnect.git
cd CampusConnect
```

### 2. Set Up the MySQL Databases

Make sure MySQL is running.

Create the application database:

```sql
CREATE DATABASE campusconnect;
```

For the demo profile, create a separate database:

```sql
CREATE DATABASE campusconnect_demo;
```

Flyway applies the database migrations automatically when the backend starts.

The demo profile uses a separate database so that demo data remains separate from the regular application database.

### 3. Configure the Spring Boot Backend

Move into the backend directory:

```bash
cd campusconnect
```

Use `src/main/resources/application-example.properties` as a reference when creating your local `src/main/resources/application.properties`.

Configure the required local settings:

| Setting | Purpose |
|---|---|
| Database URL | MySQL connection |
| Database username and password | Database authentication |
| JWT secret | Signing authentication tokens |
| JWT expiration | Token validity |
| Email settings | Notification emails |
| AI service URL | FastAPI service address |

For local development, the AI service URL is:

```text
http://127.0.0.1:8000
```

Make sure the required JWT and email properties are also configured in your local application properties.

Never commit real database passwords, JWT secrets, or email credentials.

### 4. Set Up and Start the AI Service

Open a separate terminal from the project root:

```bash
cd ai-service
```

Create and activate a Python virtual environment:

```bash
python -m venv .venv
```

On Windows PowerShell:

```powershell
.\.venv\Scripts\Activate.ps1
```

Install the Python dependencies:

```bash
pip install -r requirements.txt
```

Copy the example configuration file:

On Windows PowerShell:

Copy-Item .env.example .env

On Linux/macOS:

cp .env.example .env

Review the values in `.env` and adjust them to match your local Ollama configuration.
Never commit your local `.env` file.

Make sure Ollama is running and both required models are available:

```bash
ollama pull qwen3:4b
ollama pull qwen3-embedding:0.6b
```

Start the FastAPI service:

```bash
python -m uvicorn main:app --reload --port 8000
```

### 5. Start the Spring Boot Backend

Open another terminal and move into the backend directory:

```bash
cd campusconnect
```

Start the application:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw spring-boot:run
```

To start the demo profile on Windows:

```powershell
.\mvnw spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Ensure your local application properties are configured before starting the backend.

### 6. Start the React Frontend

Open another terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Copy the example configuration file:

On Windows PowerShell:

Copy-Item .env.example .env

On Linux/macOS:

cp .env.example .env

The default configuration points to the Spring Boot backend at:

http://localhost:8080

Adjust the URL if your backend uses a different address.
Never commit your local .env file.

For local development, the backend runs at:

```text
http://localhost:8080
```

Start the frontend:

```bash
npm run dev
```

### 7. Access the Application

| Service | URL |
|---|---|
| React Frontend | http://localhost:5173 |
| Spring Boot Backend | http://localhost:8080 |
| FastAPI AI Service | http://127.0.0.1:8000 |
| FastAPI API Documentation | http://127.0.0.1:8000/docs |

## Future Improvements

- Strengthen safety detection to handle varied language and unseen expressions, and evaluate it on fresh data.
- Improve classification performance, especially priority accuracy and HIGH priority recall.
- Expand the Knowledge Assistant's document collection.
- Evaluate duplicate detection using larger and more diverse datasets.
- Deploy the application to a cloud platform and explore hosted model options.
- Add continuous integration using GitHub Actions.
- Add monitoring and logging for deployed AI services.

## Author

**Pavan Mangali**

GitHub: [Pavan200514](https://github.com/Pavan200514)

