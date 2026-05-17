# 🚀 Local Enterprise RAG Engine

> **⚡️ Vibe coded using AI**

A hands-on, end-to-end Retrieval-Augmented Generation (RAG) implementation built entirely on a localized stack. This project ensures 100% data privacy by keeping the Vector Database, the Embedding Model, and the Large Language Model strictly on your local machine.

## 🏗 Architecture & Tech Stack
- **Framework:** Spring Boot 3.5.0 & Java 17
- **AI Orchestration:** Spring AI 
- **Database:** PostgreSQL with `pgvector` (via Docker)
- **Local AI Provider:** Ollama
- **Embedding Model:** `nomic-embed-text`
- **Chat Model:** `llama3.2` (or `llama3`)
- **Document Processing:** Apache Tika (PDF, TXT, etc.)

## 🧠 Key Features
- **Idempotent Ingestion:** Automatically skips re-processing if the document hash hasn't changed.
- **Stale Vector Cleanup:** Safely purges old vector chunks from the database when a document is updated.
- **Tika Extraction:** Seamless parsing of unstructured PDF/Text documents into structural chunks.
- **Zero External API Calls:** Everything runs securely on your machine.

---

## 🛠 Prerequisites

Before starting, ensure you have the following installed:
1. **Java 17+** & Maven
2. **Docker Desktop** (for PostgreSQL `pgvector`)
3. **[Ollama](https://ollama.com/)** (for running local models)

### Pull Required Models
Run these commands in your terminal to download the necessary models to your machine:
```bash
ollama pull llama3.2
ollama pull nomic-embed-text
```

---

## 🚀 Getting Started

### 1. Start the Vector Database
Spin up the local PostgreSQL database containing the `pgvector` extension:
```bash
docker compose up -d
```

### 2. Run the Application
Start the Spring Boot server:
```bash
./mvnw spring-boot:run
```
*The server will start on `http://localhost:8080`.*

---

## 🔌 API Usage

### 1. Ingest a Document
Upload a PDF or Text file to add it to the Vector Database.
```bash
curl -X POST http://localhost:8080/api/v1/rag/document/upload \
  -F "docId=manual-01" \
  -F "file=@Local_RAG_Production_PRD.pdf"
```

### 2. Query the Engine
Ask a question. The engine will retrieve the most relevant chunks from the database and pass them as context to the local LLM.
```bash
curl "http://localhost:8080/api/v1/rag/query?q=What%20is%20the%20memory%20limit?"
```

---

## 🧪 Testing

The project includes an end-to-end integration test that verifies the full RAG pipeline (hashing, chunking, database insertion, and LLM augmentation).

To run the tests:
```bash
./mvnw test
```
*(Make sure Docker and Ollama are running before executing the tests!)*