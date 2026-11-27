# 🚀 CampusBoot

> A lightweight, zero-dependency mini-framework demonstrating how **Spring Boot** works under the hood using **Java Custom Annotations** and the **Java Reflection API**.

![Java](https://img.shields.io/badge/Java-11%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Build](https://img.shields.io/badge/Build-Passing-brightgreen?style=for-the-badge)
![Dependencies](https://img.shields.io/badge/Dependencies-Zero%20(Pure%20JDK)-blue?style=for-the-badge)
![License](https://img.shields.io/badge/License-Academic-lightgrey?style=for-the-badge)

---

## 📸 Output Preview

Below is the verified runtime execution output demonstrating component scanning, value injection, field-level validation, and dynamic route dispatching:

![CampusBoot Execution Output](<img width="912" height="427" alt="image" src="https://github.com/user-attachments/assets/e2bcb417-3891-4a1a-80ef-18dbd19a5cd3" />
)

---

## 📖 Overview

Modern enterprise Java frameworks like **Spring Boot** often seem "magical" to developers:
- Classes marked `@Component` are automatically instantiated and managed.
- Fields marked `@Value` have configuration properties injected automatically.
- Methods marked `@GetMapping` or `@RequestMapping` handle incoming web requests.
- Fields marked `@Range` or `@Min`/`@Max` are automatically validated.

**CampusBoot** proves that this behavior is not magic — it is purely **Custom Metadata Annotations** combined with runtime **Java Reflection** (`java.lang.reflect.*`).

---

## 🛠️ Features & Architecture

CampusBoot is divided into 4 core subsystems:

```
                  +-----------------------------------+
                  |            CampusBoot             |
                  +-----------------------------------+
                    |           |           |        |
        +-----------+     +-----+           +--+     +------------+
        |                 |                    |                  |
        v                 v                    v                  v
  [1. Container]   [2. Injector]        [3. Validator]      [4. Router]
  @Component       @Value               @Range              @Route
  Scans classes &  Injects configuration Validates min/max   Maps URL paths
  manages beans    into private fields  boundary constraints to methods
```

### 1. Inversion of Control (IoC) Container
- Scans target classes for `@Component`.
- Instantiates beans dynamically using no-argument constructors via reflection.
- Stores beans in a managed registry (`Map<String, Object>`).
- Derives bean names from annotation parameters or defaults to class simple name (e.g., `GradeController` $\rightarrow$ `gradeController`).

### 2. Configuration & Value Injector
- Reflects on all declared fields of managed beans looking for `@Value`.
- Uses `field.setAccessible(true)` to bypass private encapsulation barriers.
- Parses and injects configuration values from a `Map<String, String>` (supporting `String` and `int` types).

### 3. Declarative Validator
- Inspects target object fields for `@Range(min, max, message)`.
- Validates integer field values against `[min, max]` inclusive bounds.
- Formats violation messages with custom or default error descriptions.

### 4. Method-Level Router
- Searches registered container beans for methods annotated with `@Route`.
- Matches incoming HTTP-style path strings (e.g., `/hello`, `/status`).
- Invokes the matched method dynamically via reflection and returns the string response.
- Gracefully handles unregistered endpoints with `404 Not Found: <path>`.

---

## 📋 Annotation Specifications

| Annotation | Target | Retention | Parameters / Elements | Purpose |
|---|---|---|---|---|
| **`@Component`** | `TYPE` (Class) | `RUNTIME` | `String value() default ""` | Marks a class for container instantiation and lifecycle management. |
| **`@Value`** | `FIELD` | `RUNTIME` | `String value()` | Injects an external configuration value by key into the field. |
| **`@Range`** | `FIELD` | `RUNTIME` | `int min()`, `int max()`, `String message() default "Value out of range"` | Validates that an integer field stays within `[min, max]`. |
| **`@Route`** | `METHOD` | `RUNTIME` | `String path()`, `String value() default ""` | Maps a URL path string to a controller method. |

---

## 📂 Project Structure

```text
CampusBoot/
├── Component.java            # @Component annotation definition
├── Value.java                # @Value annotation definition
├── Range.java                # @Range validation annotation definition
├── Route.java                # @Route URL routing annotation definition
├── Container.java            # Mini IoC container & value injector
├── Validator.java            # Reflection-based declarative validator
├── Router.java               # URL dispatcher & dynamic method invoker
├── GradeController.java      # Sample controller bean with routes & values
├── ReportPrinter.java        # Unannotated class to test scanner filtering
├── Student.java              # Domain model with @Range validation constraints
├── Main.java                 # Framework execution entrypoint
├── answers.txt               # Answers to theoretical reflection questions
├── output.png                # Terminal execution preview screenshot
└── README.md                 # Project documentation
```

---

## ⚡ Getting Started

### Prerequisites
- **JDK 11 or higher** (JDK 17 or JDK 21 recommended)
- Standard terminal (PowerShell, CMD, or Bash)
- No external Maven, Gradle, or third-party dependencies required!

### Compilation & Execution

#### On Windows (PowerShell / CMD):
```powershell
# 1. Clone or navigate to the repository
cd path/to/CampusBoot

# 2. Compile all Java source files
javac *.java

# 3. Run the application
java Main
```

#### On Linux / macOS:
```bash
javac *.java && java Main
```

---

## 🧪 Expected Terminal Output

```text
[Container] Registered: gradeController (GradeController)
[Container] Skipped: ReportPrinter (no @Component)
[Container] Injected: app.name -> GradeController.appName
[Container] Injected: app.passMark -> GradeController.passMark
--- Validation ---
VIOLATION: score - Score must be between 0 and 100 (actual: 120)
OK
VIOLATION: semester - Value out of range (actual: 15)
--- Routing ---
[Router] /hello -> Welcome to CampusBoot
[Router] /status -> Pass mark is 40
[Router] /unknown -> 404 Not Found: /unknown
```

---

## 🔍 Spring Boot Comparison & Key Learnings

| CampusBoot Concept | Spring Boot Equivalent | What Production Spring Adds |
|---|---|---|
| `@Component` | `@Component`, `@Service`, `@Repository`, `@Controller` | Classpath scanning via ASM bytecode indexing, bean scopes (singleton, prototype, request), circular dependency resolution. |
| `@Value` | `@Value("${property}")` | SpEL (Spring Expression Language), environment profiles (`application.yml`), type coercion. |
| `@Range` | `@Range` (Hibernate Validator) / `@Min`, `@Max` | Jakarta Bean Validation (JSR-380), custom validator classes, nested object cascade validation. |
| `@Route` | `@RequestMapping`, `@GetMapping`, `@PostMapping` | DispatcherServlet, path variables (`@PathVariable`), request body JSON deserialization, HTTP status codes. |

### Why `setAccessible(true)` is Powerful yet Risky
- **Power**: Allows frameworks to inject values directly into `private` fields and invoke `private` constructors/methods without requiring boilerplate getters, setters, or public constructors.
- **Risk**: Violates object encapsulation and internal invariants. In modern Java (Java 9+), strong encapsulation in the Java Module System (`JPMS`) restricts deep reflection across module boundaries unless explicitly opened.

---

## 📄 License
This project was created as an educational implementation for **ICT 3107 & ICT 3108: Custom Annotation & Reflection Lab**.
