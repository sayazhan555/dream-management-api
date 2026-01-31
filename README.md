# Dream Management API - Assignment 4

A comprehensive Java-based Dream Management System demonstrating SOLID principles, advanced OOP features, and layered architecture with PostgreSQL database integration.

---

## Table of Contents
- [Overview](#overview)
- [SOLID Principles](#solid-principles)
- [Advanced OOP Features](#advanced-oop-features)
- [OOP Documentation](#oop-documentation)
- [Database Schema](#database-schema)
- [Architecture](#architecture)
- [Execution Instructions](#execution-instructions)
- [Screenshots](#screenshots)
- [Reflection](#reflection)

---

## Overview

The Dream Management API is a sophisticated system for tracking and analyzing dreams. It supports two types of dreams:
- **Nightmares** - with fear level tracking and categorization
- **Lucid Dreams** - with control and awareness level monitoring

Each dream can contain multiple characters with specific roles, demonstrating composition and relationship management.

**Key Features:**
- CRUD operations for dreams and characters
- Advanced validation using interface default/static methods
- Polymorphic behavior through abstract base classes
- Type-safe generic repository pattern
- Lambda-based sorting and filtering
- Runtime reflection capabilities
- Comprehensive exception handling

---

## SOLID Principles

### S - Single Responsibility Principle (SRP)

Each class has one clearly defined responsibility:

**`DreamController`**
- **Responsibility**: Handle user input/output
- **Does NOT**: Contain business logic or database access
- **Example**: Simply delegates `createDream()` to service layer

**`DreamService`**
- **Responsibility**: Business logic and validation
- **Does NOT**: Handle database queries or user interaction
- **Example**: Validates dream data, checks for duplicates, applies business rules

**`DreamRepository`**
- **Responsibility**: Database operations (JDBC)
- **Does NOT**: Validate data or implement business rules
- **Example**: Pure CRUD operations with SQL queries

**`DreamBase`** (Abstract Class)
- **Responsibility**: Common dream attributes and behavior
- **Does NOT**: Know about persistence or UI
- **Example**: Defines abstract methods for polymorphic behavior

---

### O - Open/Closed Principle (OCP)

The system is **open for extension** but **closed for modification**:

**Abstract Base Class Pattern:**
```java
public abstract class DreamBase {
    // Existing code doesn't change when adding new dream types
    public abstract double calculateIntensity();
    public abstract String analyzeMood();
}
```

**Adding New Dream Types:**
```java
// Can add new dream types without modifying DreamBase
public class RecurringDream extends DreamBase {
    @Override
    public double calculateIntensity() {
        // New implementation
    }
}
```

**Generic Repository Interface:**
```java
public interface CrudRepository<T, ID> {
    // Can create new repositories without changing interface
}
```

New entity types (e.g., `DreamJournal`, `DreamSymbol`) can be added by:
1. Extending `DreamBase` (if applicable)
2. Creating a new repository implementing `CrudRepository<T, ID>`
3. **No changes** to existing classes needed!

---

### L - Liskov Substitution Principle (LSP)

Subclasses can be used interchangeably with their base class:

**Example from code:**
```java
List<DreamBase> allDreams = service.getAllDreams();

for (DreamBase dream : allDreams) {
    // Works correctly whether dream is Nightmare or LucidDream
    System.out.println(dream.getDreamType());      // Polymorphic
    System.out.println(dream.analyzeMood());       // Polymorphic
    System.out.println(dream.calculateIntensity()); // Polymorphic
}
```

**LSP Compliance:**
- `Nightmare` and `LucidDream` honor the `DreamBase` contract
- All abstract methods are properly implemented
- Both subclasses work correctly when treated as `DreamBase`
- No runtime type checking (`instanceof`) required for basic operations
- Preconditions are not strengthened, postconditions are not weakened

---

### I - Interface Segregation Principle (ISP)

Interfaces are small, focused, and clients only depend on methods they use:

**`Validatable` Interface** (focused on validation):
```java
public interface Validatable {
    boolean isValid();
    String getValidationError();
    default void validate() { ... }
    static boolean isNullOrBlank(String s) { ... }
}
```

**`Analyzable` Interface** (focused on analytics):
```java
public interface Analyzable {
    Map<String, Object> getAnalytics();
    String getAnalysisSummary();
}
```

**Benefits:**
- `DreamBase` implements both because it needs both capabilities
- Future classes can implement only `Validatable` if they don't need analytics
- No "fat interfaces" forcing implementation of unused methods
- Each interface has a single, cohesive purpose

**Generic Repository Interfaces:**
```java
public interface CrudRepository<T, ID> {
    // Only basic CRUD operations
}

public interface DreamCharacterRepositoryInterface extends CrudRepository<...> {
    // Adds only dream-specific query
    List<DreamCharacter> getAllByDreamId(int dreamId);
}
```

---

### D - Dependency Inversion Principle (DIP)

High-level modules depend on **abstractions**, not concrete implementations:

**Controller depends on Service (not implementation details):**
```java
public class DreamController {
   private final DreamServiceInterface service;


   public DreamController(DreamService service) {
        this.service = service;  // Constructor injection
    }
}
```

**Service depends on Repository Interface (abstraction):**
```java
public class DreamService {
    private final DreamRepositoryInterface dreamRepo;        // ← Interface!
    private final DreamCharacterRepositoryInterface charRepo; // ← Interface!

    public DreamService() {
        // Concrete implementations created here, but stored as interfaces
        this.dreamRepo = new DreamRepository();
        this.charRepo = new DreamCharacterRepository();
    }
}
```

**Benefits:**
- Service layer doesn't know about JDBC implementation
- Can swap `DreamRepository` with `MockDreamRepository` for testing
- Can replace with `MongoDBDreamRepository` without changing service code
- Loose coupling between layers

---

## Advanced OOP Features

### Generics

**Generic Repository Interface:**
```java
public interface CrudRepository<T, ID> {
    void create(T entity);
    List<T> getAll();
    T getById(ID id);
    void update(ID id, T entity);
    void delete(ID id);
}
```

**Usage:**
```java
public interface DreamRepositoryInterface extends CrudRepository<DreamBase, Integer> {
    // Inherits type-safe CRUD operations
    // T = DreamBase, ID = Integer
}

public interface DreamCharacterRepositoryInterface extends CrudRepository<DreamCharacter, Integer> {
    // T = DreamCharacter, ID = Integer
}
```

**Benefits:**
- Type safety at compile time
- Code reusability across different entities
- No casting required
- Prevents runtime type errors

---

### Lambdas

**Lambda expressions in `SortingUtils`:**

```java
// Sort by date (ascending)
public static void sortDreamsByDateAsc(List<DreamBase> dreams) {
    dreams.sort(Comparator.comparing(DreamBase::getDreamDate));
}

// Sort by mood score (descending)
public static void sortDreamsByMoodDesc(List<DreamBase> dreams) {
    dreams.sort((a, b) -> Integer.compare(b.getMoodScore(), a.getMoodScore()));
}

// Sort by intensity (descending) - most complex calculation
public static void sortDreamsByIntensityDesc(List<DreamBase> dreams) {
    dreams.sort((a, b) -> Double.compare(b.calculateIntensity(), a.calculateIntensity()));
}
```

**Lambda usage in Main.java:**
```java
allDreams.stream()
    .limit(3)
    .forEach(d -> System.out.println(d.getTitle() + " | intensity=" + d.calculateIntensity()));
```

**Benefits:**
- Concise code (no anonymous inner classes)
- Functional programming style
- Better readability for simple operations

---

### Reflection

**`ReflectionUtils` class:**

```java
public class ReflectionUtils {

    // Inspect class at runtime
    public static void printClassInfo(Object obj) {
        Class<?> clazz = obj.getClass();
        System.out.println("Class: " + clazz.getName());

        // List all fields
        for (Field f : clazz.getDeclaredFields()) {
            System.out.println("  " + f.getType().getSimpleName() + " " + f.getName());
        }

        // List all methods
        for (Method m : clazz.getDeclaredMethods()) {
            System.out.println("  " + m.getName() + "()");
        }
    }

    // Access private fields at runtime
    public static Object readPrivateField(Object obj, String fieldName) throws Exception {
        Class<?> clazz = obj.getClass();
        while (clazz != null) {
            try {
                Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(obj);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();  // Check parent class
            }
        }
        throw new NoSuchFieldException("Field not found: " + fieldName);
    }
}
```

**Usage in Main.java:**
```java
DreamBase sample = allDreams.get(0);
ReflectionUtils.printClassInfo(sample);
Object title = ReflectionUtils.readPrivateField(sample, "title");
System.out.println("Read private field 'title': " + title);
```

**Use Cases:**
- Debugging and development tools
- Dynamic object inspection
- Framework development (ORM, serialization)
- Testing private members

---

### Interface Default & Static Methods

**`Validatable` Interface:**

```java
public interface Validatable {

    // Abstract methods (must be implemented)
    boolean isValid();
    String getValidationError();

    // DEFAULT METHOD (provides default implementation)
    default void validate() throws InvalidInputException {
        if (!isValid()) {
            throw new InvalidInputException(getValidationError());
        }
    }

    // STATIC METHOD (utility method)
    static boolean isNullOrBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
```

**Usage in `DreamBase`:**

```java
public abstract class DreamBase implements Validatable {

    @Override
    public boolean isValid() {
        // Using STATIC method from interface
        if (Validatable.isNullOrBlank(title)) return false;
        if (dreamDate == null) return false;
        if (durationMinutes <= 0 || durationMinutes > 180) return false;
        if (moodScore < 1 || moodScore > 10) return false;
        return true;
    }

    @Override
    public String getValidationError() {
        // Using STATIC method from interface
        if (Validatable.isNullOrBlank(title)) {
            return "Dream title cannot be empty";
        }
        // ... other validations
        return null;
    }
}
```

**Usage in `DreamService`:**

```java
public void createDream(DreamBase dream) throws InvalidInputException {
    // Calling DEFAULT method from Validatable
    dream.validate();  // ← Uses default implementation

    // ... rest of creation logic
}
```

**Benefits:**
- **Default methods**: Interface evolution without breaking implementations
- **Static methods**: Utility functions related to the interface
- Code reuse across all implementing classes
- Cleaner API design

---

## OOP Documentation

### Abstract Class + Subclasses

**`DreamBase` (Abstract Class):**

```java
public abstract class DreamBase implements Validatable, Analyzable {

    // Common fields for all dreams
    private int id;
    private String title;
    private String description;
    private LocalDateTime dreamDate;
    private int durationMinutes;
    private int moodScore;
    private List<DreamCharacter> characters;  // Composition

    // Abstract methods (must be implemented by subclasses)
    public abstract String analyzeMood();
    public abstract double calculateIntensity();
    public abstract String getDreamType();

    // Concrete methods (shared behavior)
    public String getFormattedDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return dreamDate.format(formatter);
    }

    public void addCharacter(DreamCharacter character) {
        this.characters.add(character);
    }
}
```

**`Nightmare` (Subclass):**

```java
public class Nightmare extends DreamBase {

    private int fearLevel;  // Unique to nightmares

    @Override
    public String analyzeMood() {
        if (fearLevel >= 8) return "Terrifying";
        if (fearLevel >= 5) return "Frightening";
        return "Mildly Unsettling";
    }

    @Override
    public double calculateIntensity() {
        return (fearLevel * 1.5) + (getMoodScore() * 0.8) + (getDurationMinutes() * 0.3);
    }

    @Override
    public String getDreamType() {
        return "NIGHTMARE";
    }

    // Nightmare-specific methods
    public String getFearCategory() {
        if (fearLevel >= 8) return "Severe";
        if (fearLevel >= 5) return "Moderate";
        return "Mild";
    }
}
```

**`LucidDream` (Subclass):**

```java
public class LucidDream extends DreamBase {

    private int controlLevel;     // Unique to lucid dreams
    private int awarenessLevel;   // Unique to lucid dreams

    @Override
    public String analyzeMood() {
        double lucidityScore = getLucidityScore();
        if (lucidityScore >= 8.0) return "Highly Empowering";
        if (lucidityScore >= 5.0) return "Empowering";
        return "Moderately Positive";
    }

    @Override
    public double calculateIntensity() {
        return (controlLevel * 1.2) + (awarenessLevel * 1.3) +
               (getMoodScore() * 0.9) + (getDurationMinutes() * 0.25);
    }

    @Override
    public String getDreamType() {
        return "LUCID";
    }

    // Lucid dream-specific methods
    public double getLucidityScore() {
        return (controlLevel + awarenessLevel) / 2.0;
    }
}
```

---

### Composition Relationships

**Dream → DreamCharacter (1 to Many):**

```java
public abstract class DreamBase {
    private List<DreamCharacter> characters;  // Composition

    public void addCharacter(DreamCharacter character) {
        if (character != null) {
            this.characters.add(character);
        }
    }

    public List<DreamCharacter> getCharacters() {
        return new ArrayList<>(characters);  // Defensive copy
    }
}
```

**`DreamCharacter` Class:**

```java
public class DreamCharacter {
    private int id;
    private int dreamId;  // Foreign key to dream
    private String name;
    private CharacterRole role;  // Enum
    private int appearanceCount;
    private String significance;

    // Character has a lifecycle tied to Dream
    // If Dream is deleted, characters are deleted (CASCADE)
}
```

**Database Representation:**

```sql
CREATE TABLE dream_characters (
    id SERIAL PRIMARY KEY,
    dream_id INT NOT NULL,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,

    -- Foreign key constraint (composition in database)
    CONSTRAINT fk_dream
        FOREIGN KEY (dream_id)
        REFERENCES dreams(id)
        ON DELETE CASCADE  -- Character lifecycle tied to dream
);
```

---

### Polymorphism Examples

**Example 1: Polymorphic Method Calls**

```java
List<DreamBase> allDreams = service.getAllDreams();

for (DreamBase dream : allDreams) {
    // Same method call, different behavior based on actual type
    System.out.println("Dream: " + dream.getTitle());
    System.out.println("  Type: " + dream.getDreamType());        // NIGHTMARE or LUCID
    System.out.println("  Mood: " + dream.analyzeMood());         // Different logic
    System.out.println("  Intensity: " + dream.calculateIntensity()); // Different calculation
}
```

**Output demonstrates polymorphism:**
```
Dream: The Dark Forest
  Type: NIGHTMARE
  Mood: Terrifying              ← Nightmare's implementation
  Intensity: 122.5              ← Nightmare's calculation

Dream: Flying Over Ocean
  Type: LUCID
  Mood: Highly Empowering       ← LucidDream's implementation
  Intensity: 148.75             ← LucidDream's calculation
```

**Example 2: Collection of Mixed Types**

```java
// Repository returns List<DreamBase>, containing both types
List<DreamBase> dreams = repository.getAll();

// All can be treated uniformly
for (DreamBase dream : dreams) {
    dream.validate();  // Works for both Nightmare and LucidDream
    System.out.println(dream.getAnalysisSummary());
}

// Type-specific behavior when needed
for (DreamBase dream : dreams) {
    if (dream instanceof Nightmare) {
        Nightmare nightmare = (Nightmare) dream;
        System.out.println("Fear Category: " + nightmare.getFearCategory());
    }
}
```

---

### UML Class Diagram
![uml_diagrammm.png](docs/uml_diagrammm.png)

### Larger versions of the diagram
![Снимок экрана 2026-01-31 в 21.06.13.png](docs/%D0%A1%D0%BD%D0%B8%D0%BC%D0%BE%D0%BA%20%D1%8D%D0%BA%D1%80%D0%B0%D0%BD%D0%B0%202026-01-31%20%D0%B2%2021.06.13.png)
![Снимок экрана 2026-01-31 в 21.06.24.png](docs/%D0%A1%D0%BD%D0%B8%D0%BC%D0%BE%D0%BA%20%D1%8D%D0%BA%D1%80%D0%B0%D0%BD%D0%B0%202026-01-31%20%D0%B2%2021.06.24.png)
![Снимок экрана 2026-01-31 в 21.06.32.png](docs/%D0%A1%D0%BD%D0%B8%D0%BC%D0%BE%D0%BA%20%D1%8D%D0%BA%D1%80%D0%B0%D0%BD%D0%B0%202026-01-31%20%D0%B2%2021.06.32.png)
![Снимок экрана 2026-01-31 в 21.06.35.png](docs/%D0%A1%D0%BD%D0%B8%D0%BC%D0%BE%D0%BA%20%D1%8D%D0%BA%D1%80%D0%B0%D0%BD%D0%B0%202026-01-31%20%D0%B2%2021.06.35.png)
![Снимок экрана 2026-01-31 в 21.06.41.png](docs/%D0%A1%D0%BD%D0%B8%D0%BC%D0%BE%D0%BA%20%D1%8D%D0%BA%D1%80%D0%B0%D0%BD%D0%B0%202026-01-31%20%D0%B2%2021.06.41.png)


**Diagram Key Elements:**

1. **Interfaces** (top):
   - `Validatable` with default/static methods
   - `Analyzable` with analytics methods
   - `CrudRepository<T, ID>` generic interface

2. **Abstract Base Class**:
   - `DreamBase` with abstract methods
   - Implements both interfaces

3. **Concrete Subclasses**:
   - `Nightmare` with fear-specific logic
   - `LucidDream` with lucidity-specific logic

4. **Composition**:
   - `DreamBase` contains `DreamCharacter` (1 to many)
   - Diamond connector shows composition

5. **Enum**:
   - `CharacterRole` for character types

6. **Repository Layer**:
   - Generic interfaces
   - Concrete implementations

7. **Service & Controller**:
   - Layered architecture
   - Dependency injection arrows

---

## Database Schema

### Tables

**`dreams` Table:**

```sql
CREATE TABLE dreams (
    dream_id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    dream_date TIMESTAMP NOT NULL,
    duration_minutes INT NOT NULL CHECK (duration_minutes > 0 AND duration_minutes <= 180),
    mood_score INT NOT NULL CHECK (mood_score BETWEEN 1 AND 10),
    dream_type VARCHAR(20) NOT NULL CHECK (dream_type IN ('NIGHTMARE', 'LUCID')),

    -- Nightmare-specific fields (NULL for lucid dreams)
    fear_level INT CHECK (fear_level IS NULL OR fear_level BETWEEN 1 AND 10),

    -- LucidDream-specific fields (NULL for nightmares)
    control_level INT CHECK (control_level IS NULL OR control_level BETWEEN 1 AND 10),
    awareness_level INT CHECK (awareness_level IS NULL OR awareness_level BETWEEN 1 AND 10),

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Business rule: Prevent duplicate dreams on same date
    CONSTRAINT unique_dream_date UNIQUE (title, dream_date)
);
```

**`dream_characters` Table:**

```sql
CREATE TABLE dream_characters (
    id SERIAL PRIMARY KEY,
    dream_id INT NOT NULL,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL CHECK (role IN ('PROTAGONIST', 'ANTAGONIST', 'GUIDE', 'OBSERVER', 'OTHER')),
    appearance_count INT DEFAULT 1 CHECK (appearance_count > 0),
    significance TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- FOREIGN KEY constraint (implements composition)
    CONSTRAINT fk_dream
        FOREIGN KEY (dream_id)
        REFERENCES dreams(dream_id)
        ON DELETE CASCADE,  -- Delete characters when dream is deleted

    -- Business rule: No duplicate characters in same dream
    CONSTRAINT unique_character_per_dream UNIQUE (dream_id, name, role)
);

-- Index for faster queries
CREATE INDEX idx_dream_characters_dream_id ON dream_characters(dream_id);
```

---

### Constraints & Business Rules

**Data Integrity Constraints:**

1. **Primary Keys**: `id` columns ensure unique identification
2. **Foreign Keys**: `dream_characters.dream_id` references `dreams.id`
3. **NOT NULL**: Critical fields cannot be empty
4. **CHECK constraints**: Enforce valid ranges (mood_score 1-10, duration 1-180)
5. **UNIQUE constraints**: Prevent duplicates (same title on same date)
6. **CASCADE deletion**: Characters deleted when dream is deleted

**Business Rules Enforced:**

- Dreams must have duration between 1-180 minutes (max 3 hours)
- Mood score must be 1-10
- Fear/control/awareness levels must be 1-10
- Dream type must be either NIGHTMARE or LUCID
- No duplicate dreams (same title + date)
- No duplicate character names within same dream
- Character roles must be valid enum values

---

### Sample Data

**Sample Dreams:**

```sql
-- Nightmare examples
INSERT INTO dreams (title, description, dream_date, duration_minutes, mood_score, dream_type, fear_level)
VALUES
    ('The Dark Forest',
     'Lost in an endless forest with shadows following me',
     '2025-01-15 03:30:00',
     45,
     3,
     'NIGHTMARE',
     8),

    ('Falling from Sky',
     'Endless falling through clouds',
     '2025-01-16 02:15:00',
     30,
     2,
     'NIGHTMARE',
     9);

-- Lucid dream examples
INSERT INTO dreams (title, description, dream_date, duration_minutes, mood_score, dream_type, control_level, awareness_level)
VALUES
    ('Flying Over Ocean',
     'Realized I was dreaming and flew over beautiful blue ocean',
     '2025-01-17 05:00:00',
     90,
     9,
     'LUCID',
     8,
     9),

    ('Creating Dream World',
     'Built an entire city with my thoughts',
     '2025-01-18 06:30:00',
     105,
     10,
     'LUCID',
     9,
     10);
```

**Sample Characters:**

```sql
INSERT INTO dream_characters (dream_id, name, role, significance)
VALUES
    (1, 'Shadow Figure', 'ANTAGONIST', 'Represents fear and anxiety'),
    (1, 'Dream Self', 'PROTAGONIST', 'The dreamer navigating the nightmare'),
    (1, 'Lost Child', 'OBSERVER', 'Symbol of innocence'),
    (3, 'Dolphin Guide', 'GUIDE', 'Helped achieve lucidity'),
    (3, 'Dream Self', 'PROTAGONIST', 'Conscious dreaming self');
```

---

## Architecture

### Layered Architecture

The application follows a strict **3-tier architecture**:

```
┌─────────────────────────────────────────┐
│         CONTROLLER LAYER                │
│  (User Input/Output, No Business Logic) │
│         DreamController                 │
└─────────────┬───────────────────────────┘
              │ delegates to
              ↓
┌─────────────────────────────────────────┐
│           SERVICE LAYER                 │
│  (Business Logic, Validation, Rules)    │
│          DreamService                   │
└─────────────┬───────────────────────────┘
              │ uses (DIP)
              ↓
┌─────────────────────────────────────────┐
│        REPOSITORY LAYER                 │
│  (Database Access, CRUD Operations)     │
│  DreamRepositoryInterface (abstraction) │
│  DreamRepository (implementation)       │
└─────────────┬───────────────────────────┘
              │ JDBC
              ↓
┌─────────────────────────────────────────┐
│         DATABASE LAYER                  │
│         PostgreSQL Database             │
│    (dreams & dream_characters tables)   │
└─────────────────────────────────────────┘
```

---

### Layer Responsibilities

#### Controller Layer (`DreamController`)

**Purpose**: Handle user interaction and input/output

**Responsibilities:**
- Accept user requests
- Delegate to service layer
- Return responses to user
- **NO** business logic
- **NO** database access

**Example:**
```java
public class DreamController {
    private final DreamService service;

    public void createDream(DreamBase dream) throws InvalidInputException {
        service.createDream(dream);  // Delegates to service
    }

    public List<DreamBase> getAllDreams() throws DatabaseOperationException {
        return service.getAllDreams();  // Delegates to service
    }
}
```

---

#### Service Layer (`DreamService`)

**Purpose**: Implement business logic and validation

**Responsibilities:**
- Validate input data
- Enforce business rules
- Coordinate between repositories
- Check for duplicates
- Apply domain logic
- **Uses repository interfaces** (DIP)

**Example:**
```java
public class DreamService {
    private final DreamRepositoryInterface dreamRepo;
    private final DreamCharacterRepositoryInterface charRepo;

    public void createDream(DreamBase dream) throws InvalidInputException {
        // VALIDATION (business logic)
        dream.validate();  // Uses Validatable interface

        // CHECK FOR DUPLICATES (business rule)
        List<DreamBase> existing = dreamRepo.getAll();
        for (DreamBase d : existing) {
            if (d.getTitle().equals(dream.getTitle()) &&
                d.getDreamDate().equals(dream.getDreamDate())) {
                throw new DuplicateResourceException(
                    "Dream with title '" + dream.getTitle() + "' already exists on this date"
                );
            }
        }

        // DELEGATE to repository
        dreamRepo.create(dream);

        // SAVE CHARACTERS (coordination)
        for (DreamCharacter character : dream.getCharacters()) {
            character.setDreamId(dream.getId());
            charRepo.create(character);
        }
    }
}
```

---

#### Repository Layer (`DreamRepository`, `DreamCharacterRepository`)

**Purpose**: Database access and CRUD operations

**Responsibilities:**
- Execute SQL queries (JDBC)
- Map database rows to objects
- Handle database exceptions
- **NO** business logic
- **NO** validation

**Example:**
```java
public class DreamRepository implements DreamRepositoryInterface {
    private Connection connection;

    @Override
    public void create(DreamBase dream) throws DatabaseOperationException {
        String sql = "INSERT INTO dreams (title, description, dream_date, ...) VALUES (?, ?, ?, ...)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, dream.getTitle());
            stmt.setString(2, dream.getDescription());
            stmt.setTimestamp(3, Timestamp.valueOf(dream.getDreamDate()));
            // ... set other parameters

            stmt.executeUpdate();

            // Get generated ID
            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                dream.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new DatabaseOperationException("Failed to create dream: " + e.getMessage());
        }
    }
}
```

---

### Request/Response Flow Example

**Example: Creating a new dream**

```
User/Main.java
      ↓ (1) controller.createDream(nightmare)
DreamController
      ↓ (2) service.createDream(nightmare)
DreamService
      ├─ (3) nightmare.validate()  ← Uses Validatable interface
      ├─ (4) Check for duplicates  ← Business logic
      ↓ (5) dreamRepo.create(nightmare)
DreamRepository
      ↓ (6) JDBC: INSERT INTO dreams ...
PostgreSQL Database
      ↑ (7) Returns generated ID
DreamRepository
      ↑ (8) Returns void (success)
DreamService
      ├─ (9) For each character: charRepo.create(character)
      ↑ (10) Returns void (success)
DreamController
      ↑ (11) Returns void (success)
User/Main.java
```

**Error Handling Flow:**

```
DreamService
  ├─ nightmare.validate() → throws InvalidInputException
  ├─ Check duplicates → throws DuplicateResourceException
  └─ dreamRepo.create() → throws DatabaseOperationException
      ↑ (Exception propagates up)
DreamController
      ↑ (Exception propagates up)
Main.java
  ├─ try-catch block handles exception
  └─ Displays error message to user
```

---

## Execution Instructions

### Prerequisites

- **Java Version**: Java 17 or higher (tested with Java 25.0.1)
- **Database**: PostgreSQL 12 or higher
- **Build Tool**: Maven or manual compilation
- **IDE**: IntelliJ IDEA (recommended) or any Java IDE

---

### Database Setup

**1. Install PostgreSQL**

Download from: https://www.postgresql.org/download/

**2. Create Database**

```bash
# Login to PostgreSQL
psql -U postgres

# Create database
CREATE DATABASE dreamdb;

# Exit
\q
```

**3. Run Schema Script**

```bash
psql -U postgres -d dreamdb -f resources/schema.sql
```

**OR** manually execute SQL from `resources/schema.sql` in pgAdmin.

**4. Configure Database Connection**

Edit `src/com/dreamapi/utils/DatabaseConnection.java`:

```java
private static final String URL = "jdbc:postgresql://localhost:5432/dreamdb";
private static final String USER = "postgres";
private static final String PASSWORD = "your_password_here";  // ← Change this!
```

---

### Compilation & Execution

#### Option 1: Using IntelliJ IDEA (Recommended)

1. **Open Project**
   - File → Open → Select `dream_management_api` folder

2. **Add PostgreSQL Driver**
   - File → Project Structure → Libraries
   - Add `postgresql-42.7.1.jar` (or download from Maven Central)

3. **Run Main.java**
   - Right-click on `Main.java`
   - Select "Run Main.main()"

#### Option 2: Command Line (Manual)

**1. Compile:**

```bash
# Navigate to project directory
cd dream_management_api

# Compile all Java files
javac -d out -cp "lib/*:." src/com/dreamapi/**/*.java src/com/dreamapi/*.java

# If using Windows, use semicolon instead of colon:
javac -d out -cp "lib/*;." src/com/dreamapi/**/*.java src/com/dreamapi/*.java
```

**2. Run:**

```bash
# Linux/Mac:
java -cp "out:lib/*" com.dreamapi.Main

# Windows:
java -cp "out;lib/*" com.dreamapi.Main
```

#### Option 3: Using Maven

**pom.xml:**
```xml
<dependencies>
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
        <version>42.7.1</version>
    </dependency>
</dependencies>
```

**Commands:**
```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="com.dreamapi.Main"
```

---

### Control Flags

**Important:** Main.java contains control flags for safe execution:

```java
boolean CREATE_NEW_DREAMS = false;  // Set to true only on FIRST run
boolean ALLOW_DELETE = false;       // Set to true for DELETE demo
```

**First Run:**
```java
boolean CREATE_NEW_DREAMS = true;   // Creates sample data
boolean ALLOW_DELETE = false;
```

**Subsequent Runs:**
```java
boolean CREATE_NEW_DREAMS = false;  // Avoids duplicates
boolean ALLOW_DELETE = false;
```

**Delete Demo:**
```java
boolean CREATE_NEW_DREAMS = false;
boolean ALLOW_DELETE = true;        // Shows deletion + verification
```

---

### Expected Output

When running `Main.java`, you should see:

```
DREAM MANAGEMENT API - DEMONSTRATION

1. TESTING DATABASE CONNECTION...
Database connection successful!

4. DEMONSTRATING POLYMORPHISM
==================================================
Dream: The Dark Forest
  Type: NIGHTMARE
  Mood: Terrifying
  Intensity: 122.5

Dream: Flying Over Ocean
  Type: LUCID
  Mood: Highly Empowering
  Intensity: 148.75

5. DEMONSTRATING VALIDATION & ERROR HANDLING
==================================================
Test 1: Creating dream with empty title...
Caught InvalidInputException: Dream title cannot be empty

... (continues with all 11 demonstrations)

==================================================
DEMONSTRATION COMPLETED!
==================================================
```

---

## Screenshots

### 1. Polymorphism Demonstration
![screenshot_polymorphism.png](docs/screenshots/screenshot_polymorphism.png)


Shows polymorphic behavior through abstract base class:
- Same method calls (`getDreamType()`, `analyzeMood()`, `calculateIntensity()`)
- Different implementations for `Nightmare` vs `LucidDream`
- Demonstrates LSP (Liskov Substitution Principle)

**Key Output:**
```
Dream: The Dark Forest
  Type: NIGHTMARE
  Mood: Terrifying              ← Nightmare-specific logic
  Intensity: 122.5

Dream: Flying Over Ocean
  Type: LUCID
  Mood: Highly Empowering       ← LucidDream-specific logic
  Intensity: 148.75
```

---

### 2. Validation & Error Handling

![03_validation_errors.png](docs/screenshots/03_validation_errors.png)

Demonstrates exception handling with custom exception hierarchy:

**Test Cases:**
1. **Empty title** → `InvalidInputException`
2. **Duration > 180 minutes** → `InvalidInputException`
3. **Duplicate dream** → `DuplicateResourceException`
4. **Invalid fear level** → `InvalidInputException`

**Key Features:**
- Uses `Validatable` interface with `validate()` default method
- Service layer applies business rule validation
- Proper exception propagation from service to controller

---

### 3. CRUD Operations
![04_crud_update.png](docs/screenshots/04_crud_update.png)
![05_crud_delete.png](docs/screenshots/05_crud_delete.png)

Shows complete CRUD lifecycle:

### 3. CRUD Operations

![CRUD Update](docs/screenshots/04_crud_update.png)
![CRUD Delete](docs/screenshots/05_crud_delete.png)

Demonstrates complete CRUD functionality:

**CREATE**: 10 dreams were successfully created during initial setup (visible in database count)

**READ**:
- `getAllDreams()` returns all 10 dreams from database
- `getDreamById(1)` fetches specific dream for verification

**UPDATE**:
- Modified dream ID 1
- Changed fear_level from 9 → 10
- Verification shows successful update

**DELETE**:
- Removed dream ID 10 from database
- CASCADE deletion removed associated characters
- Verification confirms dream no longer exists
- Exception `ResourceNotFoundException` properly thrown
---

### 4. Composition (Dream + Characters)
![06_composition.png](docs/screenshots/06_composition.png)


Demonstrates composition relationship:

**Dream contains Characters:**
- One-to-many relationship
- Characters have specific roles (PROTAGONIST, ANTAGONIST, GUIDE, OBSERVER)
- Database foreign key constraint enforces relationship
- CASCADE delete when dream is removed

**Key Output:**
```
Dream: The Dark Forest
Characters in this dream:
  - Shadow Figure (ANTAGONIST)
  - Dream Self (PROTAGONIST)
  - Lost Child (OBSERVER)
```

---

### 5. Reflection Utility Output
![screenshot_reflection.png](docs/screenshots/screenshot_reflection.png)


Shows runtime type inspection using `ReflectionUtils`:

**Capabilities Demonstrated:**
1. **Class name extraction** - `com.dreamapi.models.Nightmare`
2. **Field listing** - Shows private fields like `fearLevel`
3. **Method listing** - Shows all methods including overridden ones
4. **Private field access** - Reads `title` field using reflection

**Key Output:**
```
Class: com.dreamapi.models.Nightmare

Fields:
  int fearLevel

Methods:
  toString()
  isValid()
  getFearCategory()
  isSevere()
  getDreamType()
  analyzeMood()
  calculateIntensity()
  setFearLevel()
  getFearLevel()
  getValidationError()

Read private field 'title': The Dark Forest
```

**Use Case:** Debugging, framework development, dynamic object inspection

---

### 6. Lambda Sorting
![screenshot_lambdas.png](docs/screenshots/screenshot_lambdas.png)


Demonstrates lambda expressions in sorting:

**Lambda Features:**
- `Comparator.comparing()` for simple field sorting
- Custom lambda `(a, b) -> ...` for complex calculations
- Stream API with `forEach()` lambda
- Method reference with `limit()`

**Key Output:**
```
9. DEMONSTRATING LAMBDAS
Creating Dream World | intensity=178.125
Creating Dream World | intensity=178.125
Meeting Dream Guide | intensity=150.0
```

**Code:**
```java
// Lambda-based sorting by intensity (descending)
SortingUtils.sortDreamsByIntensityDesc(allDreams);

// Stream with lambda forEach
allDreams.stream()
    .limit(3)
    .forEach(d -> System.out.println(d.getTitle() + " | intensity=" + d.calculateIntensity()));
```

---

### 7. Interface Default & Static Methods
![screenshot_interfaces.png](docs/screenshots/screenshot_interfaces.png)


Demonstrates advanced interface features:

**Static Method Demo:**
```
STATIC method: Validatable.isNullOrBlank()
  isNullOrBlank(null): true
  isNullOrBlank(""): true
  isNullOrBlank("  "): true
  isNullOrBlank("Valid"): false
```

**Default Method Demo:**
```
DEFAULT method: validate()
Creating invalid dream (empty title)...
  ✓ Validation failed as expected
  Error message: Dream title cannot be empty

Validating existing dream from database...
  ✓ Dream 'The Dark Forest' passed validation
```

**Key Concepts:**
- **Static method**: `isNullOrBlank()` - utility function in interface
- **Default method**: `validate()` - shared implementation across all implementing classes
- Used in `DreamBase.isValid()` and `DreamService.createDream()`

---

### 8. Analytics & Interfaces (Analyzable)
![07_analytics.png](docs/screenshots/07_analytics.png)


Shows `Analyzable` interface implementation:

**Methods:**
1. `getAnalytics()` - Returns `Map<String, Object>` with metrics
2. `getAnalysisSummary()` - Returns formatted text summary

**Key Output:**
```
Analytics for: The Dark Forest

getAnalytics() - Map format:
  intensity: 122.5
  duration_minutes: 45
  dream_type: NIGHTMARE
  mood_score: 10
  mood_analysis: Terrifying
  character_count: 3

getAnalysisSummary() - Text format:
  Dream 'The Dark Forest' (NIGHTMARE) - Duration: 45 minutes, Mood: Terrifying, Intensity: 122.5
```

---

## Reflection

### What I Learned

**1. SOLID Principles in Practice:**

Before this assignment, SOLID was just theory. Now I understand:
- **SRP**: Why separating controller/service/repository actually makes code maintainable
- **OCP**: How abstract classes let me add new dream types without breaking existing code
- **LSP**: Why `Nightmare` and `LucidDream` must behave correctly as `DreamBase`
- **ISP**: Why small, focused interfaces (`Validatable`, `Analyzable`) are better than one giant interface
- **DIP**: Why service should depend on `DreamRepositoryInterface`, not `DreamRepository` class

**Real Impact:** When I needed to add a new validation rule, I only changed `DreamBase.isValid()` - nothing else broke. That's OCP in action!

---

**2. Generic Programming:**

Creating `CrudRepository<T, ID>` taught me:
- How to write reusable code for different entity types
- Type safety at compile time prevents runtime errors
- Generic interfaces reduce code duplication significantly

**Before Generics:**
```java
// Had to write separate interfaces for each entity!
interface DreamRepository { ... }
interface CharacterRepository { ... }
interface SymbolRepository { ... }  // Lots of repetition!
```

**After Generics:**
```java
// One interface works for all!
interface CrudRepository<T, ID> { ... }
```

---

**3. Interface Default/Static Methods:**

This was the most surprising feature:
- **Default methods** let me add `validate()` to `Validatable` without breaking implementations
- **Static methods** like `isNullOrBlank()` provide utility functions right in the interface
- Much cleaner than separate utility classes

**Benefit:** Every class implementing `Validatable` automatically gets `validate()` functionality!

---

**4. Lambda Expressions:**

Lambdas made my code so much cleaner:

**Before (verbose):**
```java
dreams.sort(new Comparator<DreamBase>() {
    @Override
    public int compare(DreamBase a, DreamBase b) {
        return Double.compare(b.calculateIntensity(), a.calculateIntensity());
    }
});
```

**After (concise):**
```java
dreams.sort((a, b) -> Double.compare(b.calculateIntensity(), a.calculateIntensity()));
```

**Even Better:**
```java
dreams.sort(Comparator.comparing(DreamBase::getDreamDate));
```

---

**5. Reflection:**

Understanding reflection opened my eyes to how frameworks work:
- How ORMs like Hibernate map objects to database tables
- How JSON libraries serialize/deserialize objects
- How testing frameworks access private methods

**Practical Use:** I used `ReflectionUtils.readPrivateField()` to debug issues without adding getters to every field!

---

### Challenges Faced

**1. Understanding DIP (Dependency Inversion Principle):**

**Initial Mistake:**
```java
public class DreamService {
    private DreamRepository repo = new DreamRepository();  // Wrong!
}
```

**Problem:** Service depended on concrete class, not abstraction.

**Solution:**
```java
public class DreamService {
    private final DreamRepositoryInterface repo;  // Correct!

    public DreamService(DreamRepositoryInterface repo) {
        this.repo = repo;
    }
}
```

**Learning:** High-level modules (Service) should depend on abstractions (Interface), not concrete implementations.

---

**2. Generics Syntax:**

**Challenge:** Understanding `CrudRepository<T, ID>` vs `CrudRepository<DreamBase, Integer>`

**Confusion:**
- When to use `T` (generic type parameter)
- When to use `DreamBase` (concrete type)
- What `extends` means in generic context

**Solution:**
```java
// Interface definition - uses T
public interface CrudRepository<T, ID> {
    void create(T entity);  // T is placeholder
}

// Implementation - specifies concrete types
public interface DreamRepositoryInterface extends CrudRepository<DreamBase, Integer> {
    // T becomes DreamBase, ID becomes Integer
}
```

---

**3. Reflection Access Control:**

**Problem:** `readPrivateField()` couldn't access inherited fields.

**Error:**
```java
NoSuchFieldException: Field 'title' not found in Nightmare
```

**Cause:** `getDeclaredField()` only checks current class, not superclass.

**Solution:**
```java
public static Object readPrivateField(Object obj, String fieldName) throws Exception {
    Class<?> clazz = obj.getClass();

    while (clazz != null) {  // ← Loop through hierarchy!
        try {
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(obj);
        } catch (NoSuchFieldException e) {
            clazz = clazz.getSuperclass();  // ← Check parent class
        }
    }
    throw new NoSuchFieldException("Field not found: " + fieldName);
}
```

---

**4. Database Foreign Key Cascade:**

**Problem:** Deleting a dream didn't delete associated characters.

**Initial Schema:**
```sql
FOREIGN KEY (dream_id) REFERENCES dreams(id)
-- No CASCADE!
```

**Result:** Orphaned characters remained in database.

**Fix:**
```sql
FOREIGN KEY (dream_id) REFERENCES dreams(id)
ON DELETE CASCADE  -- ← Added this!
```

**Learning:** Composition in code must match CASCADE in database!

---

**5. Lambda Type Inference:**

**Problem:** Compiler couldn't infer types in complex lambdas.

**Error:**
```java
dreams.sort((a, b) -> Double.compare(b.calculateIntensity(), a.calculateIntensity()));
// Error: Cannot resolve method 'calculateIntensity()'
```

**Cause:** Compiler couldn't infer `a` and `b` are `DreamBase`.

**Solution:**
```java
dreams.sort((DreamBase a, DreamBase b) ->
    Double.compare(b.calculateIntensity(), a.calculateIntensity())
);
```

---

### Value of SOLID Architecture

**Before SOLID (Assignment 3):**
- All logic in `Main.java`
- Database access mixed with business rules
- Hard to test individual components
- Changes rippled through entire codebase

**After SOLID (Assignment 4):**
- Clear separation of concerns
- Easy to test service layer independently
- Can swap database implementation without touching service
- Adding new dream types doesn't break existing code

**Real-World Benefit:**

If I need to:
- **Change database** from PostgreSQL to MongoDB → Only change repository implementation
- **Add new dream type** (e.g., `RecurringDream`) → Extend `DreamBase`, no other changes
- **Add new validation rule** → Change `DreamBase.isValid()`, automatic everywhere
- **Switch to REST API** → Replace `DreamController` with `DreamRestController`, service stays same

---

**Biggest Insight:**

> "SOLID principles aren't just academic concepts - they make code **genuinely easier to change and maintain**. The extra time spent on architecture upfront saves hours of debugging and refactoring later."

**Example:** When I realized I needed to add character significance tracking, I only had to:
1. Add field to `DreamCharacter` class
2. Update SQL schema
3. Update repository to save/load new field

Service, controller, and all business logic remained **completely unchanged**. That's the power of proper layering!

---

### Future Improvements

If continuing this project, I would add:

**1. Unit Testing:**
- Mock repository interfaces for service tests
- Test validation logic in isolation
- Test polymorphic behavior

**2. More Dream Types:**
- `RecurringDream` (tracks repetition patterns)
- `PropheticDream` (with accuracy scoring)
- All would extend `DreamBase` (OCP)

**3. Advanced Features:**
- Dream pattern analysis using analytics
- Character significance scoring
- Dream mood trends over time
- Symbol library with interpretation

**4. Better Dependency Injection:**
- Use constructor injection everywhere
- Consider DI framework (Spring) for larger scale

**5. Connection Pooling:**
- Currently creates new connection each time
- Pool would improve performance significantly

---

## Conclusion

This assignment transformed my understanding of object-oriented design. SOLID principles, generics, lambdas, and reflection aren't just language features - they're tools for building maintainable, extensible software.

The layered architecture makes the codebase professional-grade:
- Controllers handle I/O
- Services contain business logic
- Repositories manage persistence
- Interfaces enable flexibility

Most importantly: **the code is ready for change**. Whether adding new dream types, changing databases, or extending functionality, the architecture supports growth without breaking existing features.

---

## Author

**Kanat Sayazhan**

Assignment 4


---
