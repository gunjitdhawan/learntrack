# LearnTrack

LearnTrack is a menu-driven Core Java application for managing students, courses, and enrollments. Records are stored in memory and reset when you exit. No framework, database, or external library is required.

## Run it

Install a Java 21 or newer JDK. Open a terminal in this directory.

**macOS / Linux / Git Bash**

```sh
bash scripts/build.sh
java -cp out/main com.airtribe.learntrack.ui.Main
```

**Windows PowerShell**

```powershell
New-Item -ItemType Directory -Force out/main | Out-Null
$sourceFiles = (Get-ChildItem src/main/java -Recurse -Filter *.java).FullName
javac --release 21 -encoding UTF-8 -d out/main $sourceFiles
java -cp out/main com.airtribe.learntrack.ui.Main
```

### Try it

On a fresh run, choose **1** to add a student, **6** to add a course, **10** to enroll the student (student ID `1`, course ID `1`), and **11** to view the enrollment. Choose **12** to complete enrollment `1`, or **13** to cancel it instead. Choose **0** to exit.

Deactivation preserves history and blocks new enrollments for the inactive student or course. An active enrollment cannot be duplicated. Completing or cancelling an enrollment closes that record; a later enrollment is a new record.

## Verify

Run `bash scripts/test.sh` (JDK 21+ and Bash). It checks the services, then drives the actual console entry point with scripted input. No test framework required.

## Class diagram

```mermaid
classDiagram
    direction LR
    Person <|-- Student
    Main ..> ConsoleMenu : launches
    ConsoleMenu --> StudentService
    ConsoleMenu --> CourseService
    ConsoleMenu --> EnrollmentService
    StudentService "1" --> "0..*" Student : stores
    CourseService "1" --> "0..*" Course : stores
    EnrollmentService "1" --> "0..*" Enrollment : stores
    EnrollmentService --> StudentService : validates
    EnrollmentService --> CourseService : validates
    Enrollment ..> Student : studentId
    Enrollment ..> Course : courseId
    Enrollment --> EnrollmentStatus
    StudentService ..> IdGenerator
    CourseService ..> IdGenerator
    EnrollmentService ..> IdGenerator
```

- [Setup Instructions](docs/Setup_Instructions.md)
- [JVM Basics](docs/JVM_Basics.md)
- [Design Notes](docs/Design_Notes.md)
