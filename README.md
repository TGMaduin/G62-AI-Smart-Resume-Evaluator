# Smart Resume Evaluator

An AI-powered REST API that evaluates resumes against job
descriptions using Spring Boot, Spring AI and OpenAI.

Developed as part of the Lexicon Java Fullstack AI workshop.

## Features

- AI-powered resume evaluation
- System prompts and recruiter personas
- Dynamic prompt templates
- Structured AI responses mapped to Java records
- Match scores, strengths, missing skills and recommendations
- PDF uploads and text extraction
- Support for mixed PDF and text inputs
- Personal information redaction before AI processing
- Request and response validation
- Centralized exception handling

## Technologies

| Technology | Version |
|---|---|
| Java | 25 |
| Spring Boot | 4.2.0 |
| Spring AI | 2.1.0 |
| Apache PDFBox | 3.0.8 |
| AI Model | GPT-4o mini |
| Build Tool | Maven |

## Architecture

The application follows a layered architecture.

```mermaid
flowchart TD
    A[Client] --> B[ResumeController]
    B --> C[PdfExtractionService]
    C --> B
    B --> D[ResumeEvaluationService]
    D --> E[PrivacyService]
    E --> D
    D --> F[Spring AI ChatClient]
    F <--> G[OpenAI API]
    F --> H[EvaluationResponse]
    H --> I[Response Validation]
    I --> J[JSON Response]
```

The application does not require a database or repository
layer because evaluations are not persisted.

### Main Components

- **ResumeController** - Handles incoming HTTP requests.
- **ResumeEvaluationService** - Manages AI communication,
  prompt templates and structured output validation.
- **PdfExtractionService** - Extracts text from PDF documents.
- **PrivacyService** - Redacts detected personal information.
- **GlobalExceptionHandler** - Provides standardized HTTP
  error responses.

## AI Integration

The application uses Spring AI's ChatClient to communicate
with OpenAI.

Two external prompt files define the evaluation process:

- `recruiter-system.st` defines the AI persona and rules.
- `resume-evaluation.st` defines the evaluation template.

Dynamic placeholders are populated with the provided resume
and job description.

The AI response is converted into an `EvaluationResponse`
Java record and validated before being returned to the client.

## Getting Started

### Prerequisites

- Java 25
- An OpenAI API key
- Git

The Maven Wrapper is included in the repository.

### Clone the Repository

```bash
git clone https://github.com/TGMaduin/G62-AI-Smart-Resume-Evaluator.git
cd G62-AI-Smart-Resume-Evaluator
```

### Configure the API Key

Set the environment variable `OPENAI_API_KEY`.

On Windows using PowerShell:

```powershell
$env:OPENAI_API_KEY = "your-api-key"
```

Alternatively, configure the environment variable in your
local IntelliJ Run Configuration.

Never commit the actual API key to version control.

### Run the Application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
bash mvnw spring-boot:run
```

The application runs at:

http://localhost:8080

## API Endpoints

| Method | Endpoint | Content-Type |
|---|---|---|
| POST | `/api/resumes/evaluate` | application/json |
| POST | `/api/resumes/evaluate/pdf` | multipart/form-data |

### Text-Based Evaluation

POST `/api/resumes/evaluate`

Example request:

```json
{
  "resumeText": "Java developer with Spring Boot and MySQL experience.",
  "jobDescriptionText": "Looking for a Java developer with Spring Boot, PostgreSQL and Docker experience."
}
```

Example response:

```json
{
  "matchScore": 60,
  "summary": "The candidate has relevant Java development experience but lacks some required skills.",
  "strengths": [
    "Java development",
    "Spring Boot",
    "Relational database experience"
  ],
  "missingSkills": [
    "PostgreSQL",
    "Docker"
  ],
  "recommendations": [
    "Gain practical experience with PostgreSQL.",
    "Learn Docker and containerization."
  ]
}
```

The example response is illustrative. Actual AI responses
may vary.

### PDF-Based Evaluation

POST `/api/resumes/evaluate/pdf`

Supported multipart fields:

| Field | Type |
|---|---|
| resumeFile | PDF file |
| resumeText | String |
| jobDescriptionFile | PDF file |
| jobDescriptionText | String |

Each document can be provided as either text or a PDF file.
If both are provided for the same document, the non-empty
PDF file takes priority.

Example using the included sample documents:

```powershell
curl.exe -X POST http://localhost:8080/api/resumes/evaluate/pdf -F "resumeFile=@test-data/resume.pdf" -F "jobDescriptionFile=@test-data/job-description.pdf"
```

Example combining a PDF and text:

```powershell
curl.exe -X POST http://localhost:8080/api/resumes/evaluate/pdf -F "resumeFile=@test-data/resume.pdf" -F "jobDescriptionText=Looking for a Java developer with Spring Boot experience."
```

## Validation and Error Handling

The application validates incoming requests and AI-generated
responses.

Validation includes:

- Required resume and job description.
- Maximum text length of 20,000 characters per document.
- Maximum PDF file size of 5 MB.
- Maximum multipart request size of 12 MB.
- Match scores between 0 and 100.
- Required structured response fields.

Errors are returned using Spring's ProblemDetail format.

| Status | Description |
|---|---|
| 200 | Successful evaluation |
| 400 | Invalid input, JSON or PDF document |
| 413 | Upload size limit exceeded |
| 502 | AI communication or response validation failure |

## Privacy

Personal information is processed locally before the text
is sent to OpenAI.

The PrivacyService uses regular expressions to detect:

- Email addresses
- Phone numbers
- Swedish personal identity numbers
- Names with recognized field labels
- Addresses with recognized field labels

Detected information is replaced with `[REDACTED]`.

The privacy layer is applied to both text-based and
PDF-based evaluations.

## Testing

The project includes JUnit tests for PrivacyService.

Run the privacy unit tests without an OpenAI API key:

```powershell
.\mvnw.cmd "-Dtest=PrivacyServiceTest" test
```

The tests cover:

- Email address redaction
- Phone number redaction
- Personal identity number redaction
- Address redaction
- Name redaction
- Preservation of technical skills
- Multiple personal details
- Empty and null input
- Regression testing for single-line input

The API has also been manually tested with:

- Valid text requests
- PDF and text combinations
- Two PDF documents
- Invalid JSON
- Invalid PDF documents
- Empty input

Sample PDF documents containing fictional information are
available in `test-data/`.

Additional HTTP request examples are available in
`requests.http`.

## Known Limitations

- AI-generated evaluations are probabilistic and may vary
  between identical requests.
- Match scores are estimates rather than objective
  measurements of candidate suitability.
- AI-generated information may be inaccurate despite
  structural validation.
- Regex-based redaction does not guarantee complete
  anonymization.
- Unlabelled names, complex addresses and unusual personal
  information formats may not be detected.
- Redaction can occasionally remove non-sensitive content.
- Scanned PDFs without extractable text are not supported.
  OCR is not implemented.
- AI communication failures and invalid AI response paths
  have not been comprehensively tested using automated tests.
- OpenAI API requests consume tokens and may incur costs.
- The application is an educational prototype and is not
  intended for automated hiring decisions or production use.

## Workshop Learning Objectives

This project demonstrates:

1. Defining AI personas through system prompts.
2. Creating reusable and dynamic prompt templates.
3. Integrating an external AI model into a Java application.
4. Mapping AI-generated responses to structured Java objects.
5. Extracting text from uploaded PDF documents.
6. Applying local privacy controls before AI processing.