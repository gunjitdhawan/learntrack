# Design Notes

## Why ArrayList?

An administrator can create any number of students, courses, or enrollments during a session. An array has a fixed capacity; an ArrayList grows as needed and supports direct iteration. Services use small, readable linear searches for this in-memory exercise. List methods return a new list so callers cannot directly add or remove service records through the returned collection.

## Where and why static?

IdGenerator has three private static counters, one per entity type. All service instances in a JVM share the counters, and static methods issue IDs without creating a generator object. Counters and data restart when the process exits. InputValidator uses static methods because validation requires no instance state. Main.main is static so the JVM can enter without constructing Main.

## Where and why inheritance?

Student extends Person, which owns identity and contact details. Student calls super in its constructor to initialize those fields and adds batch and active status. Student overrides getDisplayName to include the batch. ConsoleMenu calls getDisplayName through a Person reference, demonstrating that the actual Student determines the implementation at runtime.

## Other decisions

- The console handles input and rendering. Services validate input, find records, store them, and apply business rules.
- IDs and enrollment links are immutable, so changing names and statuses cannot break existing relationships.
- EnrollmentStatus is an enum to keep status values consistent. Only active enrollments can be completed or cancelled, and historical records remain visible after a student or course is deactivated.
- Missing IDs and invalid input produce distinct custom exceptions that the menu turns into readable messages.
- Java's LocalDate records the enrollment day in the runtime's local timezone.
