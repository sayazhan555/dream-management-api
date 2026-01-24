# Dream Management 🌙 API

## A. Project Overview

### Purpose

The Dream Management API is a Java-based REST-like application for managing and analyzing dream records. It allows users to create, read, update, and delete dreams while providing analytical insights into dream patterns, moods, and intensity levels.
 

### Key Features

1)CRUD operations for dream records (Nightmares & Lucid Dreams)

2)Character composition - dreams contain multiple characters with roles

3)Advanced analytics through the Analyzable interface

4)Input validation and custom exception handling

5)PostgreSQL database integration using JDBC

6)Multi-layer architecture (Controller → Service → Repository)


### Entities and Relationships
### Core Entities:


### 1. DreamBase (Abstract Class)

Base entity for all dream types
Fields: id, title, description, dreamDate, durationMinutes, moodScore
Abstract methods: calculateIntensity(), getDreamType(), analyzeMood()


### 2. Nightmare (Subclass)

Extends DreamBase
Additional field: fearLevel (1-10)
Implements fear categorization (Low/Medium/High/Severe)


### 3. LucidDream (Subclass)

Extends DreamBase
Additional fields: controlLevel, awarenessLevel (1-10 each)
Implements lucidity scoring and categorization


### 4. DreamCharacter (Composition)

Represents characters appearing in dreams
Fields: name, role (PROTAGONIST, ANTAGONIST, GUIDE, OBSERVER, OTHER)
Many-to-one relationship with Dreams


OOP Design Overview

![UML Diagram](docs/uml_diagramm.png)


## B. OOP Design Documentation

### 1. Abstract Class & Inheritance
###   Abstract Base Class: DreamBase

public abstract class DreamBase implements Validatable, Analyzable {

    private int id;
    private String title;
    private String description;
    private LocalDateTime dreamDate;
    private int durationMinutes;
    private int moodScore;

    // Composition: Dream contains characters
    private List<DreamCharacter> characters;

    // Abstract methods - implemented by subclasses (Nightmare, LucidDream)
    public abstract double calculateIntensity();
    public abstract String getDreamType();
    public abstract String analyzeMood();
}


### Subclass 1: Nightmare

public class Nightmare extends DreamBase {

    private int fearLevel; // 1–10

    @Override
    public String analyzeMood() {
        if (fearLevel >= 8) return "Terrifying";
        if (fearLevel >= 5) return "Frightening";
        return "Mildly unsettling";
    }

    @Override
    public double calculateIntensity() {
        double durationFactor = getDurationMinutes() / 60.0;
        return fearLevel * 10.0 * (1.0 + durationFactor * 0.3);
    }

    @Override
    public String getDreamType() {
        return "NIGHTMARE";
    }

    public boolean isSevere() {
        return fearLevel >= 8 && getDurationMinutes() > 30;
    }
}

### Subclass 2: LucidDream

public class LucidDream extends DreamBase {

    private int controlLevel;
    private int awarenessLevel;

    @Override
    public String analyzeMood() {
        double average = (controlLevel + awarenessLevel) / 2.0;
        if (average >= 8) return "Highly Empowering";
        if (average >= 6) return "Empowering";
        if (average >= 4) return "Mildly Empowering";
        return "Slightly Aware";
    }

    @Override
    public double calculateIntensity() {
        double averageLevel = (controlLevel + awarenessLevel) / 2.0;
        double durationFactor = getDurationMinutes() / 60.0;
        return averageLevel * 10.0 * (1.0 + durationFactor * 0.5);
    }

    @Override
    public String getDreamType() {
        return "LUCID";
    }

    public double getLucidityScore() {
        return (controlLevel * 0.6 + awarenessLevel * 0.4);
    }
}

### 2. Interfaces & Polymorphism

### Interface: Analyzable

public interface Analyzable {
Map<String, Object> getAnalytics();
String getAnalysisSummary();
}

### Implementation in DreamBase:

@Override

public Map<String, Object> getAnalytics() {

Map<String, Object> analytics = new HashMap<>();

analytics.put("intensity", calculateIntensity());

analytics.put("duration_minutes", getDurationMinutes());

analytics.put("dream_type", getDreamType());

analytics.put("mood_score", getMoodScore());

analytics.put("mood_analysis", analyzeMood());

analytics.put("character_count",

getcharacters() != null ? characters.size() : 0);

return analytics;

}

### 3. Composition/Aggregation
### Dream ◆──→ DreamCharacter (Strong Composition)

Each dream contains a list of characters. When a dream is deleted, its characters are also deleted (CASCADE).


public abstract class DreamBase {

    // Composition: Dream contains characters
    private List<DreamCharacter> characters;

    public DreamBase() {
        this.characters = new ArrayList<>();
    }

    public void addCharacter(DreamCharacter character) {
        if (character != null) {
            characters.add(character);
        }
    }

    public List<DreamCharacter> getCharacters() {
        return new ArrayList<>(characters); // returns a copy (encapsulation)
    }
}


### 4. Polymorphism Examples
### Example 1: Method calls through base class reference

List<DreamBase> dreams = dreamService.getAllDreams();

for (DreamBase dream : dreams) {
// Same method call, different behavior based on subclass!

System.out.println(dream.getDreamType());      // Polymorphism

System.out.println(dream.calculateIntensity()); // Polymorphism

System.out.println(dream.analyzeMood());        // Polymorphism
}

### Example 2: Interface-based polymorphism
// All dreams implement Analyzable

Analyzable analyzable = new Nightmare(...);

Map<String, Object> analytics = analyzable.getAnalytics();


### 5. Encapsulation

All fields are private with public getters/setters.

Encapsulation is achieved by:
- Preventing direct field access
- Controlling modification through setter methods
- Performing validation through dedicated methods (`isValid()` and `getValidationError()`)

public void setTitle(String title) {

if (title == null || title.trim().isEmpty()) {

throw new InvalidInputException("Dream title cannot be empty");
}

this.title = title.trim();

}


## C. Database Schema
### Tables
### 1. dreams

CREATE TABLE dreams (

dream_id SERIAL PRIMARY KEY NOT NULL,

dream_type VARCHAR(20) NOT NULL CHECK (dream_type IN ('NIGHTMARE', 'LUCID')),

title VARCHAR(100) NOT NULL,

description TEXT,

dream_date TIMESTAMP NOT NULL,

duration_minutes INT NOT NULL CHECK (duration_minutes > 0 AND duration_minutes <= 180),

mood_score INT CHECK (mood_score BETWEEN 1 AND 10),


**Nightmare specific field**

fear_level INT CHECK (fear_level BETWEEN 1 AND 10 OR fear_level IS NULL),
    
**LucidDream specific fields**

control_level INT CHECK (control_level BETWEEN 1 AND 10 OR control_level IS NULL),

awareness_level INT CHECK (awareness_level BETWEEN 1 AND 10 OR awareness_level IS NULL),
    
created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
**Unique constraint**

CONSTRAINT unique_dream_title_date UNIQUE (title, dream_date)
);

### 2. dream_characters

CREATE TABLE dream_characters (

id SERIAL PRIMARY KEY,

dream_id INT NOT NULL,

name VARCHAR(50) NOT NULL,

role VARCHAR(20) CHECK (role IN('PROTAGONIST', 'ANTAGONIST', 'GUIDE', 'OBSERVER', 'OTHER')),

appearance_count INT DEFAULT 1 CHECK (appearance_count > 0),

significance VARCHAR(255),

**Foreign Key with CASCADE**
    
CONSTRAINT fk_dream FOREIGN KEY (dream_id)
        REFERENCES dreams(dream_id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

**Unique constraint**

    CONSTRAINT uq_dream_character UNIQUE (dream_id, name, role)
);


### Constraints & Indexes

#### 1)Primary Keys: dream_id, id
#### 2)Foreign Key: dream_characters.dream_id → dreams.dream_id (CASCADE)
#### 3)Unique Constraints:

1) unique_dream_title_date: Prevents duplicate dream titles on same date

2) uq_dream_character: Prevents duplicate characters in same dream

#### 4)Indexes
CREATE INDEX idx_dreams_type ON dreams(dream_type);

CREATE INDEX idx_dreams_date ON dreams(dream_date);

CREATE INDEX idx_characters_dream ON dream_characters(dream_id);

### Sample INSERT Statements

Insert Nightmare:

INSERT INTO dreams (dream_type, title, description, dream_date, duration_minutes, mood_score, fear_level)

VALUES ('NIGHTMARE', 'The Dark Forest', 'Lost in an endless forest',

'2025-01-10 03:30:00', 45, 3, 8);

Insert Lucid Dream:

INSERT INTO dreams (dream_type, title, description, dream_date, duration_minutes,

mood_score, control_level, awareness_level)

VALUES ('LUCID', 'Flying Over Ocean', 'Realized I was dreaming and flew',

'2025-01-11 05:00:00', 90, 9, 8, 9);


Insert Character (using SELECT to get dream_id):

INSERT INTO dream_characters (dream_id, name, role, significance)

SELECT d.dream_id, 'Shadow Figure', 'ANTAGONIST', 'Main threat in dream'

FROM dreams d

WHERE d.title = 'The Dark Forest'

AND d.dream_date = TIMESTAMP '2025-01-10 03:30:00'

ON CONFLICT (dream_id, name, role) DO NOTHING;

## D. API Operations (Controller Layer)

### CRUD Operations Summary

### CRUD Operations Summary

| Operation | Method | Description |
|----------|--------|-------------|
| **CREATE** | `createDream(dream)` | Creates new dream record with validation |
| **READ ALL** | `getAllDreams()` | Retrieves all dreams from database |
| **READ ONE** | `getDreamById(id)` | Retrieves specific dream including characters |
| **UPDATE** | `updateDream(id, dream)` | Updates existing dream record |
| **DELETE** | `deleteDream(id)` | Deletes dream and cascades to characters |

### Example Usage

### Create Dream


```java
Nightmare nightmare = new Nightmare(
    "The Dark Forest",
    "Lost in an endless forest",
    LocalDateTime.of(2025, 1, 15, 3, 30),
    45,  // duration
    3,   // mood score
    8    // fear level
);

nightmare.addCharacter(new DreamCharacter("Shadow Figure", CharacterRole.ANTAGONIST));
dreamService.createDream(nightmare);
```

**Response:**
```
✓ Created: Nightmare[id=7, title='The Dark Forest', fearLevel=8]
  Fear Category: High Fear
  Is Severe? false
```

---

#### Get All Dreams

```java
List<DreamBase> dreams = dreamService.getAllDreams();
for (DreamBase dream : dreams) {
    System.out.println(dream.getTitle() + " - " + dream.getDreamType());
}
```

**Response:**
```
Total dreams in database: 6
  [ID: 1] The Dark Forest - NIGHTMARE
  [ID: 2] Flying Over Ocean - LUCID
  [ID: 3] Being Chased - NIGHTMARE
```

---

#### Update Dream

```java
DreamBase dream = dreamService.getDreamById(7);
dream.setDescription("UPDATED: " + dream.getDescription());
dream.setMoodScore(5);
dreamService.updateDream(7, dream);
```

**Response:**
```
Before Update:
  Description: Lost in an endless forest
  Mood Score: 3

After Update:
  Description: UPDATED: Lost in an endless forest
  Mood Score: 5
```

---

#### Delete Dream

```java
dreamService.deleteDream(8);
```

**Response:**
```
✓ Dream ID 8 deleted successfully!
✓ Confirmed: Dream no longer exists in database
Exception message: Dream with ID 8 not found
```

## E. How to Compile and Run

### Prerequisites
- Java 17 or higher
- PostgreSQL 16
- JDBC PostgreSQL Driver (`postgresql-42.x.x.jar`)
- IntelliJ IDEA or any Java IDE

---

### Database Setup

**Create Database:**
```sql
CREATE DATABASE dream_db;
```

**Run Schema:**
```bash
psql -U postgres -d dream_db -f resources/schema.sql
```

**Update Database Connection:**  
Edit `DatabaseConnection.java`:

```java
private static final String URL = "jdbc:postgresql://localhost:5432/dream_db";
private static final String USER = "postgres";
private static final String PASSWORD = "your_password";
```

---

### Compilation

#### Using Command Line
```bash
# Compile all classes
javac -d bin -cp .:lib/postgresql-42.7.1.jar src/**/*.java

# Run Main
java -cp bin:lib/postgresql-42.7.1.jar com.dreamapi.Main
```

#### Using IntelliJ IDEA
1. Open project
2. Add PostgreSQL JDBC driver to libraries
3. Right-click `Main.java` → **Run**

---

### Running Demonstrations

#### First Run (Create Sample Data)
```java
// In Main.java
boolean CREATE_NEW_DREAMS = true;   // Create dreams
boolean ALLOW_DELETE = false;       // Don't delete
```

#### Subsequent Runs (Test CRUD)
```java
boolean CREATE_NEW_DREAMS = false;  // Skip creation
boolean ALLOW_DELETE = false;       // Safe updates only
```

#### DELETE Demonstration
```java
boolean CREATE_NEW_DREAMS = false;
boolean ALLOW_DELETE = true;        // Enable deletion (run once for screenshot!)
```


## F. Screenshots
### 1. Database Connection Success
![Database Connection](docs/screenshots/01_database_connection.png)
*Shows successful PostgreSQL connection*

### 2. CREATE Oerations
![create lucid.png](docs/screenshots/create%20lucid.png)
![create nightmare.png](docs/screenshots/create%20nightmare.png)

### 3.  Polymorphism Demonstration
![Polymorphism](docs/screenshots/02_polymorphism.png)
![Polymorphism](docs/screenshots/02_polymorphism2.png)
*Same method calls producing different behaviors for different dream types*

### 4. Validation & Error Handling
![Validation](docs/screenshots/03_validation_errors.png)

### 5. UPDATE Operation
![Update](docs/screenshots/04_crud_update.png)
Before and After states showing successful dream modification

### 6. DELETE Operation
![Delete](docs/screenshots/05_crud_delete.png)
Dream deletion with ResourceNotFoundException verification

### 7. Composition (Dream + Characters)
![Composition](docs/screenshots/06_composition.png)
Dream containing multiple characters with different roles

### 8. Analytics Interface
![Analyzable](docs/screenshots/07_analytics.png)
Analyzable interface implementation showing dream statistics

### 9.  Database Schema in pgAdmin
![db_01_tables_overview.png](docs/screenshots/db_01_tables_overview.png)
![structure dreams.png](docs/screenshots/structure%20dreams.png)
![struc dreams 2.png](docs/screenshots/struc%20dreams%202.png)
![primary key.png](docs/screenshots/primary%20key.png)
![uniwue constraint.png](docs/screenshots/uniwue%20constraint.png)
![characters structure.png](docs/screenshots/characters%20structure.png)
![foreign key.png](docs/screenshots/foreign%20key.png)
![indexes.png](docs/screenshots/indexes.png)



## G. Reflection
### What I Learned

### 1. JDBC & Database Management

1) Using PreparedStatement prevents SQL injection attacks

2) Proper resource management with try-with-resources

3) Handling SQLException gracefully

4) Implementing connection pooling for better performance


### OOP Principles in Practice

1) Abstract classes provide a solid foundation for inheritance
2) Interfaces enable flexible design (Analyzable can be implemented by any class)
3) Polymorphism makes code extensible without modification
4) Composition creates strong object relationships


### Multi-Layer Architecture

1) Controller Layer: Handles user interaction
2) Service Layer: Contains business logic and validation
3) Repository Layer: Manages database operations
4) Clear separation of concerns makes code maintainable


### Exception Handling

1) Custom exception hierarchy provides meaningful error messages
2) Different exception types for different error scenarios
3) Graceful degradation when errors occur


### Challenges Faced

1) Database Inheritance Mapping

Problem: Representing subclasses (Nightmare, LucidDream) in a single table
Solution: Used discriminator column (dream_type) with nullable subclass-specific fields


2) Composition Implementation

Problem: Loading characters when retrieving dreams
Solution: Separate query with JOIN, then assembling objects in repository


3) Validation Timing

Problem: When to validate - in setters or service layer?
Solution: Core validation is implemented through isValid() and getValidationError() methods, while business rules are handled in the service layer.


4) JDBC ResultSet Handling

Problem: Mapping ResultSet to objects with inheritance
Solution: Factory pattern in repository to create correct subclass based on dream_type


### Benefits of JDBC & Multi-Layer Design
### JDBC Benefits:

1) Fine-grained control over SQL queries
2) No "magic" - explicit database operations
3) Lightweight (no heavy ORM framework)
4) Great for learning SQL and database fundamentals

### Multi-Layer Design Benefits:

1) Maintainability: Each layer has clear responsibility
2) Testability: Layers can be tested independently
3) Flexibility: Can swap database without changing business logic
4) Scalability: Easy to add new features in appropriate layer

### Future Improvements

1) Understanding the importance of connection pooling for performance
2) Add pagination for large result sets
3) Implement caching for frequently accessed dreams
4) Add search functionality (by date range, mood, type)
5) Create RESTful API endpoints using Spring Boot
6) Add user authentication and authorization

## Project Structure
```text
dream_management_api/
├── src/
│   └── com/
│       └── dreamapi/
│           ├── exceptions/
│           │   ├── DatabaseOperationException.java
│           │   ├── DuplicateResourceException.java
│           │   ├── InvalidInputException.java
│           │   └── ResourceNotFoundException.java
│           ├── models/
│           │   ├── DreamBase.java
│           │   ├── Nightmare.java
│           │   ├── LucidDream.java
│           │   ├── DreamCharacter.java
│           │   ├── CharacterRole.java
│           │   ├── Analyzable.java
│           │   └── Validatable.java
│           ├── repositories/
│           │   ├── DreamRepository.java
│           │   └── DreamCharacterRepository.java
│           ├── services/
│           │   └── DreamService.java
│           ├── utils/
│           │   └── DatabaseConnection.java
│           └── Main.java
├── docs/
│   ├── uml_diagramm.png
│   └── screenshots/
├── README.md
└── .gitignore
```

## Technologies Used

1) Language: Java 17
2) Database: PostgreSQL 16
3) JDBC Driver: org.postgresql:postgresql:42.7.1
4) IDE: IntelliJ IDEA
5) Version Control: Git & GitHub

## Author
Kanat Sayazhan

Assignment 3 - Advanced OOP API Project

https://github.com/sayazhan555