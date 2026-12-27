<div align="center">

# 🧭 Career Recommendation Expert System

### AI-Based Career Guidance Using First-Order Logic & Forward Chaining

An explainable Java desktop application that analyses a student's education, skills, interests and problem-solving level to generate ranked career recommendations.

**Java 17 · Java Swing · SQLite · JDBC · Maven**

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Java%20Swing-Desktop%20UI-4479A1?style=for-the-badge)
![SQLite](https://img.shields.io/badge/SQLite-Database-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)

</div>

---

## 📖 Overview

The Career Recommendation Expert System is a Java-based desktop application that provides personalised career suggestions using a knowledge-based artificial intelligence approach.

A student completes an assessment covering academic qualification, programming languages, technical skills, interests, preferred career domain and problem-solving ability. The system converts these responses into logical facts, evaluates them against a knowledge base, applies forward chaining to derive new facts, and produces ranked career recommendations.

Unlike a simple keyword-matching tool, the application can show **why** a career was recommended. Users can inspect the relevant facts, rules, inference steps, matched conditions and missing requirements behind the results.

The application includes a graphical interface built with Java Swing and stores assessments and recommendation results in an SQLite database.

## 🎯 Objectives

- Provide structured career guidance based on a student's profile.
- Represent career knowledge through facts and First-Order Logic rules.
- Use forward chaining and unification to derive conclusions.
- Evaluate career suitability using skills, interests, education and problem-solving ability.
- Rank career options and explain the reasoning behind each recommendation.
- Store assessments and recommendation history for later review.
- Demonstrate an explainable, knowledge-based AI system using Core Java.

---

## ✨ Key Features

### 1. Student Assessment
- Enter student and academic information.
- Select qualification and relevant background.
- Choose programming languages and technical skills.
- Specify career interests and preferred domain.
- Indicate problem-solving ability.
- Validate required fields before processing.

### 2. Knowledge-Based Career Reasoning
- Converts assessment responses into logical facts.
- Loads career knowledge, vocabulary and rules.
- Uses First-Order Logic predicates and definite clauses.
- Applies unification to match facts with rule conditions.
- Uses forward chaining to derive new facts until no further conclusions can be added.
- Records the reasoning trace for explanation.

### 3. Career Recommendations
- Evaluates suitability across multiple career profiles.
- Calculates a suitability score out of 100.
- Ranks career options by score.
- Displays recommendation status.
- Shows matched skills, missing skills, explanations and skills to learn.

### 4. Explainable AI
The reasoning interface provides views of:

- Student facts generated from the assessment.
- Knowledge-base rules.
- Rules that were triggered.
- Forward-chaining iterations and variable substitutions.
- Satisfied and unsatisfied rule conditions.
- Derived conclusions used to produce recommendations.

### 5. Assessment History
- Saves student assessment information.
- Stores generated recommendation results.
- Retrieves previous assessments from SQLite.
- Allows saved assessment records to be reviewed in the application.

---

## 🧩 Functional Module Breakdown

The application is organised into functional modules. This is a system-level breakdown of features, not a person-wise allocation.

| Module | Name | Responsibilities |
|---|---|---|
| **M1** | Student Assessment & Input Management | Student profile, qualification, skills, interests, domain preferences, problem-solving input and form validation |
| **M2** | Knowledge Base & Rule Management | Career profiles, logical predicates, background facts, First-Order Logic rules, knowledge-base storage and loading |
| **M3** | Inference Engine & AI Reasoning | Fact matching, unification, forward chaining, rule evaluation, inference steps and derived conclusions |
| **M4** | Career Evaluation & Recommendation | Suitability scoring, career ranking, recommendation status, matched/missing skills and learning suggestions |
| **M5** | Results & Explainability Interface | Results screen, suitability indicators, score breakdown, reasoning trace, rule explanations and conclusions |
| **M6** | Database, Integration & Testing | SQLite setup, JDBC operations, assessment persistence, recommendation history, application integration and system tests |

### Module flow

```text
M1: Student Assessment
          |
          v
M2: Knowledge Base & Rules
          |
          v
M3: Inference Engine
          |
          v
M4: Career Evaluation
          |
          v
M5: Results & Explanations
          |
          v
M6: Database Storage & Testing
```

---

## 🧠 How the AI Works

### First-Order Logic Representation

The student's assessment is converted into logical facts. For example:

```text
Student(RahulSharma)
HasQualification(RahulSharma, MCA)
Knows(RahulSharma, Java)
Knows(RahulSharma, DataStructures)
InterestedIn(RahulSharma, SoftwareDevelopment)
ProblemSolvingLevel(RahulSharma, High)
Prefers(RahulSharma, SoftwareDevelopment)
```

The knowledge base also contains background facts about programming languages, qualifications, career domains and accepted educational backgrounds.

### Rule-based reasoning

The system contains **26 logical rules** arranged into three reasoning levels:

| Rule group | Rules | Purpose |
|---|---|---|
| Derivation rules | R1–R16 | Derive higher-level facts from student skills and background knowledge |
| Career suitability rules | R17–R24 | Determine suitability for individual career profiles |
| Recommendation rules | R25–R26 | Refine suitable careers into recommended or strongly recommended results |

Example rule:

```text
Knows(?s, ?l) AND ProgrammingLanguage(?l)
    => Knows(?s, Programming)
```

A recommendation rule can combine suitability, accepted educational background and preferred career domain to derive a stronger recommendation.

### Forward chaining

The inference engine repeatedly:

1. Reads the available facts in working memory.
2. Evaluates each rule's conditions.
3. Uses unification to find matching variable substitutions.
4. Adds new conclusions when a rule is satisfied.
5. Records the rule and substitution used for each inference.
6. Stops when an iteration produces no new facts.

This fixed-point process allows conclusions to be derived from previously inferred facts.

### Knowledge-based agent

The career agent follows this sequence:

**Perceive → Tell → Reason → Ask → Act → Explain**

- **Perceive:** Receives the student's assessment.
- **Tell:** Adds assessment facts to the knowledge base.
- **Reason:** Runs forward chaining.
- **Ask:** Queries the knowledge base through the expert system.
- **Act:** Produces ranked career recommendations.
- **Explain:** Evaluates rules and presents the reasoning behind the results.

### Suitability scoring

The expert system calculates a score out of 100 using the following criteria:

| Criterion | Maximum points |
|---|---:|
| Required skills matched | 50 |
| Career interests | 20 |
| Accepted educational background | 10 |
| Problem-solving ability | 10 |
| Preferred career domain | 10 |
| **Total** | **100** |

The recommendation status is based on the logical conclusions derived by the knowledge-based system:

- **Strongly Recommended** – `StronglyRecommend`
- **Recommended** – `Recommend`
- **Suitable (Education Not Matched)** – `SuitableFor`
- **Partial Match** – career suitability rule was not triggered

Careers meeting the configured minimum score threshold are displayed and ranked.

---

## 🧰 Technology Stack

| Technology | Purpose |
|---|---|
| **Core Java 17** | Application logic and object-oriented design |
| **Java Swing** | Desktop user interface |
| **SQLite** | Local relational database |
| **JDBC** | Java-to-SQLite database connectivity |
| **Maven** | Project build and SQLite JDBC dependency management |
| **IntelliJ IDEA** | Development and execution environment |

---

## 🏗️ Application Architecture

The application separates the user interface, database access, knowledge representation, inference logic and career evaluation.

```text
┌──────────────────────────────────────┐
│          Java Swing Interface        │
│                                      │
│ Home · Assessment · Results          │
│ Reasoning · History · About          │
└──────────────────┬───────────────────┘
                   |
                   v
┌──────────────────────────────────────┐
│         Student Profile Model        │
│       Assessment facts and input     │
└──────────────────┬───────────────────┘
                   |
                   v
┌──────────────────────────────────────┐
│          Knowledge Base              │
│       Facts · Careers · Rules        │
└──────────────────┬───────────────────┘
                   |
                   v
┌──────────────────────────────────────┐
│         Inference Engine              │
│      Unification · Forward Chaining  │
└──────────────────┬───────────────────┘
                   |
                   v
┌──────────────────────────────────────┐
│       Expert System & Agent           │
│       Scoring · Ranking · Explanation│
└──────────────────┬───────────────────┘
                   |
                   v
┌──────────────────────────────────────┐
│           SQLite Database            │
│ Assessments · Careers · Skills        │
│ Rules · Recommendations              │
└──────────────────────────────────────┘
```

---

## 📂 Project Structure

```text
CareerExpertSystem/
│
├── pom.xml
├── README.md
│
└── src/
    └── main/
        └── java/
            └── com/
                └── careerexpert/
                    │
                    ├── Main.java
                    │
                    ├── ai/
                    │   ├── Predicate.java
                    │   ├── Rule.java
                    │   ├── Career.java
                    │   ├── KnowledgeBaseData.java
                    │   ├── KnowledgeBase.java
                    │   ├── InferenceEngine.java
                    │   ├── InferenceStep.java
                    │   ├── RuleEvaluation.java
                    │   ├── ExpertSystem.java
                    │   ├── CareerRecommendation.java
                    │   ├── CareerAgent.java
                    │   └── AgentResult.java
                    │
                    ├── db/
                    │   ├── DatabaseManager.java
                    │   ├── KnowledgeBaseLoader.java
                    │   ├── StudentDAO.java
                    │   └── RecommendationDAO.java
                    │
                    ├── ui/
                    │   ├── MainFrame.java
                    │   ├── UITheme.java
                    │   ├── Option.java
                    │   ├── HomePanel.java
                    │   ├── AssessmentPanel.java
                    │   ├── InferencePanel.java
                    │   ├── ResultsPanel.java
                    │   ├── ReasoningPanel.java
                    │   ├── AboutPanel.java
                    │   └── HistoryPanel.java
                    │
                    ├── model/
                    │   ├── StudentProfile.java
                    │   └── SampleData.java
                    │
                    └── test/
                        └── SystemTest.java
```

The SQLite database file `career_expert.db` is created automatically in the project directory during the first application run.

---

## 🗄️ Database Design

The application uses SQLite with tables initialised by `DatabaseManager`.

| Table | Purpose |
|---|---|
| `students` | Stores assessment details such as name, qualification, skills, interests, problem-solving level, preferred domain and timestamp |
| `careers` | Stores 8 career profiles, descriptions, domains, education requirements, skills, accepted backgrounds and learning suggestions |
| `skills` | Stores programming languages and technical skills used by the assessment form |
| `career_rules` | Stores 26 logical rules, their conditions, conclusions, types and explanations |
| `recommendations` | Stores ranked career results, suitability scores, status, matched/missing skills and explanations |

The knowledge base is loaded from the SQLite tables at application startup. This allows the system to use the stored career profiles, skills and rules during its reasoning process.

---

## 🚀 Getting Started

### Prerequisites

- JDK 17 or newer.
- IntelliJ IDEA Community Edition or another Java IDE.
- Maven support (IntelliJ can import the included Maven project).
- Internet access on the first dependency download to retrieve the SQLite JDBC driver.

### 1. Clone the repository

```bash
git clone https://github.com/Utkarshj19/Career-Recommendation-Expert-System.git
```

### 2. Open the project

Open IntelliJ IDEA:

1. Select **File → Open**.
2. Choose the `CareerExpertSystem` folder containing `pom.xml`.
3. Select **Open as Project**.
4. Allow IntelliJ to import the Maven project and download dependencies.

### 3. Configure the JDK

In IntelliJ IDEA:

1. Open **File → Project Structure → Project**.
2. Set the Project SDK to **JDK 17** or newer.
3. Apply the settings.

### 4. Run the application

Open:

```text
src/main/java/com/careerexpert/Main.java
```

Run the `main()` method using the green Run icon.

The application initialises the SQLite database, loads the knowledge base and opens the home screen.

The console should display a message similar to:

```text
Database ready (career_expert.db).
Knowledge base loaded: 8 careers, 26 rules.
```

### 5. Run the system test

Open:

```text
src/main/java/com/careerexpert/test/SystemTest.java
```

Run its `main()` method.

The documented expected result is:

```text
=== RESULT: 24 passed, 0 failed ===
```

### Optional: Run using Maven

If Maven is installed and the project execution plugin is configured:

```bash
mvn compile exec:java
```

To package the application:

```bash
mvn package
```

Run the generated executable JAR if the configured Maven packaging produces it:

```bash
java -jar target/career-expert-system-1.0-jar-with-dependencies.jar
```

---

## 🧪 Demo Walkthrough

1. Launch the application and open the **Home** screen.
2. Select **Start Recommendation**.
3. Load a sample student profile or enter assessment details manually.
4. Submit an empty form once to view input validation.
5. Select **Recommend Career** to start the reasoning pipeline.
6. Review the AI processing stages: facts, knowledge base, rules, forward chaining, scores and recommendations.
7. Open **View Results** to inspect ranked careers and suitability scores.
8. Select a career to view its description, score breakdown, matched skills, missing skills and suggested skills to learn.
9. Open **View AI Reasoning** to inspect facts, triggered rules, inference substitutions and derived conclusions.
10. Open **Saved Assessments** to review records stored in SQLite.

### Included sample scenarios

| Sample profile | Demonstrates |
|---|---|
| Rahul Sharma (MCA) | Software Developer recommendation and a multi-level inference chain |
| Priya Verma (B.Sc Maths) | Quantitative background and Data Analyst suitability |
| Aman Gupta (B.Tech CS) | Multiple career matches and chained inference |
| Neha Singh (B.Des) | UI/UX suitability and an education-condition mismatch for another career |

---

## 👨‍💻 Development & Implementation

**Developer: Utkarsh Jaiswal**

My documented implementation responsibilities covered the desktop interface, assessment workflow, persistence layer, integration and testing.

Key implementation areas:

- Developed the Java Swing application interface using `JFrame`, `JPanel` and `CardLayout`.
- Built the student assessment form and input validation workflow.
- Implemented the SQLite database manager and JDBC connectivity.
- Created database tables and initial data setup.
- Implemented data-access operations for saving student assessments.
- Implemented storage and retrieval of career recommendation results.
- Built the results interface with suitability scores and recommendation details.
- Developed the reasoning explanation interface for displaying AI processing information.
- Integrated the user interface, database operations and recommendation workflow.
- Added system-level tests for the integrated application.

The repository presents the integrated expert-system application. The module breakdown above describes the system architecture and functional responsibilities.

---

## 🔮 Future Enhancements

- Add more career profiles and expand the knowledge base.
- Improve the rule editor so career rules can be maintained through the interface.
- Add more detailed skill-gap analysis and personalised learning paths.
- Support exporting recommendation reports as PDF.
- Add configurable assessment weights and scoring explanations.
- Improve accessibility and interface responsiveness.
- Add additional test cases for edge conditions and database recovery.

---

## 📄 License

This project is licensed under the MIT License. See the [`LICENSE`](LICENSE) file for details.

---

<div align="center">

**Career Recommendation Expert System**

Developed by **Utkarsh Jaiswal**  
Master of Computer Applications (MCA)  
Jaypee Institute of Information Technology, Noida

</div>
