package com.dreamapi;

import com.dreamapi.models.*;
import com.dreamapi.services.DreamService;
import com.dreamapi.controller.DreamController;
import com.dreamapi.utils.DatabaseConnection;
import com.dreamapi.exceptions.*;
import com.dreamapi.utils.SortingUtils;
import com.dreamapi.utils.ReflectionUtils;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {

        System.out.println("DREAM MANAGEMENT API - DEMONSTRATION");

        // Test database connection
        System.out.println("\n1. TESTING DATABASE CONNECTION...");
        if (DatabaseConnection.testConnection()) {
            System.out.println("Database connection successful!");
        } else {
            System.err.println("Database connection failed!");
            return;
        }

        DreamService service = new DreamService();
        DreamController controller = new DreamController(service);

        // CONTROL FLAGS - Set to false to skip creating/deleting
        boolean CREATE_NEW_DREAMS = false;  // Set to true only on first run
        boolean ALLOW_DELETE = false;       // Set to true only for DELETE demo

        // DEMONSTRATION 1: Create Nightmares
        if (CREATE_NEW_DREAMS) {
            demonstrateNightmareCreation(controller);
        }

        // DEMONSTRATION 2: Create Lucid Dreams
        if (CREATE_NEW_DREAMS) {
            demonstrateLucidDreamCreation(controller);
        }

        // DEMONSTRATION 3: Polymorphism
        demonstratePolymorphism(controller);

        // DEMONSTRATION 4: Validation & Error Handling (always safe to run)
        demonstrateValidation(controller);

        // DEMONSTRATION 5: CRUD Operations (UPDATE & DELETE)
        demonstrateCRUD(controller, ALLOW_DELETE);

        // DEMONSTRATION 6: Composition (Characters)
        demonstrateComposition(controller);

        // DEMONSTRATION 7: Analytics & Interfaces
        demonstrateAnalytics(controller);

        demonstrateLambdas(controller);
        demonstrateReflection(controller);

        demonstrateInterfaceFeatures(controller);


        System.out.println("\n" + "=".repeat(50));
        System.out.println("DEMONSTRATION COMPLETED!");
        System.out.println("=".repeat(50));



    }

    // ==================== DEMO 1: Create Nightmares ====================
    private static void demonstrateNightmareCreation(DreamController controller) {
        System.out.println("\n2. CREATING NIGHTMARES");
        System.out.println("=".repeat(50));

        try {
            // Nightmare 1
            Nightmare nightmare1 = new Nightmare(
                    "The Dark Forest",
                    "Lost in an endless forest with shadows following me",
                    LocalDateTime.of(2025, 1, 15, 3, 30),
                    45,
                    3,
                    8
            );

            // Add characters (Composition)
            nightmare1.addCharacter(new DreamCharacter("Shadow Figure", CharacterRole.ANTAGONIST));
            nightmare1.addCharacter(new DreamCharacter("Dream Self", CharacterRole.PROTAGONIST));
            nightmare1.addCharacter(new DreamCharacter("Lost Child", CharacterRole.OBSERVER));

            controller.createDream(nightmare1);
            System.out.println("Created: " + nightmare1);
            System.out.println("   Fear Category: " + nightmare1.getFearCategory());
            System.out.println("   Is Severe? " + nightmare1.isSevere());

            // Nightmare 2
            Nightmare nightmare2 = new Nightmare(
                    "Falling from Sky",
                    "Endless falling through clouds",
                    LocalDateTime.of(2025, 1, 16, 2, 15),
                    30,
                    2,
                    9
            );

            controller.createDream(nightmare2);
            System.out.println("Created: " + nightmare2);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // ==================== DEMO 2: Create Lucid Dreams ====================
    private static void demonstrateLucidDreamCreation(DreamController controller) {
        System.out.println("\n3. CREATING LUCID DREAMS");
        System.out.println("=".repeat(50));

        try {
            // Lucid Dream 1
            LucidDream lucid1 = new LucidDream(
                    "Flying Over Ocean",
                    "Realized I was dreaming and flew over beautiful blue ocean",
                    LocalDateTime.of(2025, 1, 17, 5, 0),
                    90,
                    9,
                    8,
                    9
            );

            // Add characters
            lucid1.addCharacter(new DreamCharacter("Dream Self", CharacterRole.PROTAGONIST));
            lucid1.addCharacter(new DreamCharacter("Dolphin Guide", CharacterRole.GUIDE));

            controller.createDream(lucid1);
            System.out.println("Created: " + lucid1);
            System.out.println("   Category: " + lucid1.getLucidityCategory());
            System.out.println("   Score: " + lucid1.getLucidityScore());

            // Lucid Dream 2
            LucidDream lucid2 = new LucidDream(
                    "Creating Dream World",
                    "Built an entire city with my thoughts",
                    LocalDateTime.of(2025, 1, 18, 6, 30),
                    105,
                    10,
                    9,
                    10
            );

            controller.createDream(lucid2);
            System.out.println("Created: " + lucid2);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // ==================== DEMO 3: Polymorphism ====================
    private static void demonstratePolymorphism(DreamController controller) {
        System.out.println("\n4. DEMONSTRATING POLYMORPHISM");
        System.out.println("=".repeat(50));

        try {
            List<DreamBase> allDreams = controller.getAllDreams();

            System.out.println("\nPolymorphic method calls (same method, different behavior):\n");

            for (DreamBase dream : allDreams) {
                // Same method call, different implementations!
                System.out.println("Dream: " + dream.getTitle());
                System.out.println("  Type: " + dream.getDreamType());
                System.out.println("  Mood: " + dream.analyzeMood());
                System.out.println("  Intensity: " + dream.calculateIntensity());
                System.out.println();
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // ==================== DEMO 4: Validation & Error Handling ====================
    private static void demonstrateValidation(DreamController controller) {
        System.out.println("\n5. DEMONSTRATING VALIDATION & ERROR HANDLING");
        System.out.println("=".repeat(50));

        // Test 1: Empty title
        try {
            System.out.println("\nTest 1: Creating dream with empty title...");
            Nightmare invalid1 = new Nightmare();
            invalid1.setTitle("");  // Invalid!
            invalid1.setDreamDate(LocalDateTime.now());
            invalid1.setDurationMinutes(45);
            invalid1.setMoodScore(5);
            invalid1.setFearLevel(7);

            controller.createDream(invalid1);

        } catch (InvalidInputException e) {
            System.out.println("Caught InvalidInputException: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
        }

        // Test 2: Invalid duration
        try {
            System.out.println("\nTest 2: Creating dream with duration > 180 minutes...");
            Nightmare invalid2 = new Nightmare();
            invalid2.setTitle("Long Nightmare");
            invalid2.setDreamDate(LocalDateTime.now());
            invalid2.setDurationMinutes(200);  // Invalid! > 180
            invalid2.setMoodScore(5);
            invalid2.setFearLevel(7);

            controller.createDream(invalid2);

        } catch (InvalidInputException e) {
            System.out.println("Caught InvalidInputException: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
        }

        // Test 3: Duplicate dream
        try {
            System.out.println("\nTest 3: Creating duplicate dream...");
            Nightmare duplicate = new Nightmare(
                    "The Dark Forest",  // Same title as existing
                    "Duplicate test",
                    LocalDateTime.of(2025, 1, 15, 3, 30),  // Same date
                    45,
                    3,
                    8
            );

            controller.createDream(duplicate);

        } catch (DuplicateResourceException e) {
            System.out.println("Caught DuplicateResourceException: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
        }

        // Test 4: Invalid fear level
        try {
            System.out.println("\nTest 4: Creating nightmare with invalid fear level...");
            Nightmare invalid3 = new Nightmare();
            invalid3.setTitle("Invalid Fear");
            invalid3.setDreamDate(LocalDateTime.now());
            invalid3.setDurationMinutes(45);
            invalid3.setMoodScore(5);
            invalid3.setFearLevel(15);  // Invalid! > 10

            controller.createDream(invalid3);

        } catch (InvalidInputException e) {
            System.out.println("Caught InvalidInputException: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
        }
    }

    // ==================== DEMO 5: CRUD Operations ====================
    private static void demonstrateCRUD(DreamController controller, boolean allowDelete) {
        System.out.println("\n6. DEMONSTRATING CRUD OPERATIONS (UPDATE & DELETE)");
        System.out.println("=".repeat(50));

        try {
            // READ - Get all dreams first
            System.out.println("\nREAD - Getting all dreams from database...");
            List<DreamBase> allDreams = controller.getAllDreams();
            System.out.println("   Total dreams in database: " + allDreams.size());

            if (allDreams.isEmpty()) {
                System.out.println("   No dreams to demonstrate UPDATE/DELETE");
                return;
            }

            // Display all dreams before update
            System.out.println("\n   Current dreams:");
            for (int i = 0; i < Math.min(3, allDreams.size()); i++) {
                DreamBase d = allDreams.get(i);
                System.out.println("   [ID: " + d.getId() + "] " + d.getTitle() +
                        " - " + d.getDreamType());
            }

            // ==================== UPDATE DEMONSTRATION ====================
            System.out.println("\nUPDATE - Modifying a dream...");

            // Get the first dream
            DreamBase dreamToUpdate = allDreams.get(0);
            int updateId = dreamToUpdate.getId();

            System.out.println("   Before Update:");
            System.out.println("     ID: " + dreamToUpdate.getId());
            System.out.println("     Title: " + dreamToUpdate.getTitle());
            System.out.println("     Description: " + dreamToUpdate.getDescription());
            System.out.println("     Mood Score: " + dreamToUpdate.getMoodScore());

            // Modify the dream
            dreamToUpdate.setDescription("UPDATED DESCRIPTION: This dream has been modified for demonstration");
            dreamToUpdate.setMoodScore(Math.min(10, dreamToUpdate.getMoodScore() + 1));

            // If it's a Nightmare, update fear level
            if (dreamToUpdate instanceof Nightmare) {
                Nightmare nightmare = (Nightmare) dreamToUpdate;
                System.out.println("     Fear Level: " + nightmare.getFearLevel());
                nightmare.setFearLevel(Math.min(10, nightmare.getFearLevel() + 1));
            }

            // If it's a LucidDream, update control
            if (dreamToUpdate instanceof LucidDream) {
                LucidDream lucid = (LucidDream) dreamToUpdate;
                System.out.println("     Control Level: " + lucid.getControlLevel());
                lucid.setControlLevel(Math.min(10, lucid.getControlLevel() + 1));
            }

            // Perform update
            controller.updateDream(updateId, dreamToUpdate);
            System.out.println("\n   Dream ID " + updateId + " updated successfully!");

            // READ BY ID - Verify the update
            System.out.println("\n   Fetching updated dream to verify changes...");
            DreamBase updatedDream = controller.getDreamById(updateId);

            System.out.println("   After Update:");
            System.out.println("     ID: " + updatedDream.getId());
            System.out.println("     Title: " + updatedDream.getTitle());
            System.out.println("     Description: " + updatedDream.getDescription());
            System.out.println("     Mood Score: " + updatedDream.getMoodScore());

            if (updatedDream instanceof Nightmare) {
                System.out.println("     Fear Level: " + ((Nightmare) updatedDream).getFearLevel());
            }
            if (updatedDream instanceof LucidDream) {
                System.out.println("     Control Level: " + ((LucidDream) updatedDream).getControlLevel());
            }

            // ==================== DELETE DEMONSTRATION ====================
            if (allowDelete && allDreams.size() > 2) {
                System.out.println("\n🗑️  DELETE - Removing a dream from database...");

                // Get the last dream to delete
                DreamBase dreamToDelete = allDreams.get(allDreams.size() - 1);
                int deleteId = dreamToDelete.getId();

                System.out.println("   Dream to delete:");
                System.out.println("     ID: " + dreamToDelete.getId());
                System.out.println("     Title: " + dreamToDelete.getTitle());
                System.out.println("     Type: " + dreamToDelete.getDreamType());

                // Perform deletion
                controller.deleteDream(deleteId);
                System.out.println("\n   ✓ Dream ID " + deleteId + " deleted successfully!");

                // Verify deletion
                System.out.println("\n   Verifying deletion...");
                try {
                    controller.getDreamById(deleteId);
                    System.out.println("   ✗ Error: Dream still exists!");
                } catch (ResourceNotFoundException e) {
                    System.out.println("   ✓ Confirmed: Dream no longer exists in database");
                    System.out.println("   Exception message: " + e.getMessage());
                }

                // Show updated count
                List<DreamBase> remainingDreams = controller.getAllDreams();
                System.out.println("\n   Remaining dreams in database: " + remainingDreams.size());

            } else if (!allowDelete) {
                System.out.println("\n  DELETE demo is DISABLED (ALLOW_DELETE = false)");
                System.out.println("   Set ALLOW_DELETE = true in main() to demonstrate deletion");
            } else {
                System.out.println("\n  Skipping DELETE demo - not enough dreams in database");
                System.out.println("   (Need at least 3 dreams to safely demonstrate deletion)");
            }

        } catch (Exception e) {
            System.err.println("\n✗ Error during CRUD operations: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==================== DEMO 6: Composition ====================
    private static void demonstrateComposition(DreamController controller) {
        System.out.println("\n7. DEMONSTRATING COMPOSITION (Dream + Characters)");
        System.out.println("=".repeat(50));

        try {
            List<DreamBase> allDreams = controller.getAllDreams();

            if (!allDreams.isEmpty()) {
                DreamBase dream = allDreams.stream()
                        .filter(d -> "The Dark Forest".equals(d.getTitle()))
                        .findFirst()
                        .orElse(allDreams.get(0));

                DreamBase fullDream = controller.getDreamById(dream.getId());

                System.out.println("\nDream: " + fullDream.getTitle());
                System.out.println("Characters in this dream:");

                List<DreamCharacter> characters = fullDream.getCharacters();
                if (characters == null || characters.isEmpty()) {
                    System.out.println("  No characters");
                } else {
                    for (DreamCharacter c : characters) {
                        System.out.println("  - " + c.getName() + " (" + c.getRole() + ")");
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("✗ Error: " + e.getMessage());
        }
    }

    // ==================== DEMO 7: Analytics & Interfaces ====================
    private static void demonstrateAnalytics(DreamController controller) {
        System.out.println("\n8. DEMONSTRATING INTERFACES (Analyzable)");
        System.out.println("=".repeat(50));

        try {
            List<DreamBase> allDreams = controller.getAllDreams();

            if (!allDreams.isEmpty()) {
                DreamBase dream = allDreams.get(0);

                System.out.println("\nAnalytics for: " + dream.getTitle());
                System.out.println("\ngetAnalytics() - Map format:");
                Map<String, Object> analytics = dream.getAnalytics();
                analytics.forEach((key, value) ->
                        System.out.println("  " + key + ": " + value));

                System.out.println("\ngetAnalysisSummary() - Text format:");
                System.out.println("  " + dream.getAnalysisSummary());
            }

        } catch (Exception e) {
            System.err.println("✗ Error: " + e.getMessage());
        }
    }


    private static void demonstrateLambdas(DreamController controller) {
        System.out.println("\n9. DEMONSTRATING LAMBDAS");
        try {
            List<DreamBase> allDreams = controller.getAllDreams();
            SortingUtils.sortDreamsByIntensityDesc(allDreams);

            allDreams.stream()
                    .limit(3)
                    .forEach(d ->
                            System.out.println(d.getTitle() + " | intensity=" + d.calculateIntensity())
                    );
        } catch (Exception e) {
            System.err.println("✗ Error: " + e.getMessage());
        }
    }

    private static void demonstrateReflection(DreamController controller) {
        System.out.println("\n10. DEMONSTRATING REFLECTION");
        try {
            List<DreamBase> allDreams = controller.getAllDreams();
            if (!allDreams.isEmpty()) {
                DreamBase sample = allDreams.get(0);
                ReflectionUtils.printClassInfo(sample);
                Object title = ReflectionUtils.readPrivateField(sample, "title");
                System.out.println("Read private field 'title': " + title);
            }
        } catch (Exception e) {
            System.err.println("✗ Error: " + e.getMessage());
        }
    }


    private static void demonstrateInterfaceFeatures(DreamController controller) {
        System.out.println("\n11. DEMONSTRATING INTERFACE DEFAULT & STATIC METHODS");
        System.out.println("=".repeat(50));

        try {
            // === STATIC METHOD DEMO ===
            System.out.println("\nSTATIC method: Validatable.isNullOrBlank()");
            System.out.println("  isNullOrBlank(null): " + Validatable.isNullOrBlank(null));
            System.out.println("  isNullOrBlank(\"\"): " + Validatable.isNullOrBlank(""));
            System.out.println("  isNullOrBlank(\"  \"): " + Validatable.isNullOrBlank("  "));
            System.out.println("  isNullOrBlank(\"Valid\"): " + Validatable.isNullOrBlank("Valid"));

            // === DEFAULT METHOD DEMO ===
            System.out.println("\nDEFAULT method: validate()");
            System.out.println("Creating invalid dream (empty title)...");

            Nightmare invalid = new Nightmare();
            invalid.setTitle("");  // Invalid!
            invalid.setDreamDate(LocalDateTime.now());
            invalid.setDurationMinutes(45);
            invalid.setMoodScore(5);
            invalid.setFearLevel(7);

            try {
                invalid.validate();  // ← DEFAULT method call
                System.out.println("  ✗ Validation passed (unexpected!)");
            } catch (InvalidInputException e) {
                System.out.println("  ✓ Validation failed as expected");
                System.out.println("  Error message: " + e.getMessage());
            }

            // Validate a real dream
            System.out.println("\nValidating existing dream from database...");
            List<DreamBase> dreams = controller.getAllDreams();
            if (!dreams.isEmpty()) {
                DreamBase validDream = dreams.get(0);
                validDream.validate();  // ← Should not throw
                System.out.println("  ✓ Dream '" + validDream.getTitle() + "' passed validation");
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }


}