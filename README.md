Tools, Libraries, and Frameworks Used
Backend Framework - Spring Boot
Language - Java 17
Build Tool - Gradle
Database - H2 (In-memory)
ORM - Spring Data JPA
Validation - Jakarta Bean Validation (@Valid, @NotBlank, etc.)
Caching	Spring Cache
Logging	SLF4J / Logback
IDE - IntelliJ IDEA

Features Implemented

Add, update, and delete books
Borrow and return operations with due dates and fine calculation
Track available vs total copies
Input validation with helpful error messages
Global error handling with a consistent JSON structure
Caching for frequently accessed book lists
Optimistic locking to prevent concurrent borrow conflicts

Overall Approach & Thought Process

Entity Design
Started by defining clear entities — Book, Borrower, and BorrowRecord — with proper JPA relationships.
Each entity was designed to reflect real-world data, such as available copies and due dates.

Layered Architecture
Followed a clean Controller → Service → Repository pattern:

Controllers handle API requests and validation.
Services contain business logic (borrow, return, analytics).
Repositories handle database operations via Spring Data JPA.

Validation & Error Handling
Used @Valid and a global @ControllerAdvice to handle all exceptions uniformly.

Caching
Applied @Cacheable and @CacheEvict annotations to reduce repeated DB calls for /books endpoints.

Testing
Tested all APIs in Postman and verified data through the H2 Console.

Challenges Faced & How They Were Solved

Gradle build issues (Java toolchain mismatch)	Installed Java 17 and updated Gradle toolchain settings in IntelliJ.
Handling invalid inputs	Added @Valid annotations in controllers and created a GlobalExceptionHandler to show structured error messages.
Performance when fetching all books repeatedly	Implemented Spring Caching to store frequently accessed book lists in memory.
Preventing concurrent borrow of the same book	Added @Version field in the Book entity for optimistic locking.

Example API Endpoints
Method	Endpoint	Description
POST	/books	Add a new book
GET	/books	Get all books (cached)
GET	/books/{id}	Get details of a specific book
POST	/borrow	Borrow a book
POST	/return/{recordId}	Return a borrowed book


How to Verify Setup

Run the application
Open http://localhost:8080/h2-console
Check for tables: BOOKS, BORROWERS, BORROW_RECORDS
Test API endpoints in Postman
