package com.dreamapi.models;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import  java.util.HashMap;
import java.util.List;
import java.util.Map;

//Abstract class for all dreams
public abstract class DreamBase implements Validatable, Analyzable {

    private int id;
    private String title;
    private String description;
    private LocalDateTime dreamDate;
    private int durationMinutes;
    private int moodScore;

    //Composition: Dream contains characters
    private List<DreamCharacter> characters;


    //Constructors

    public DreamBase(){
        this.characters = new ArrayList<>();
    }

    public DreamBase(String title, String description, LocalDateTime dreamDate, int durationMinutes, int moodScore){
        this.title=title;
        this.description=description;
        this.dreamDate=dreamDate;
        this.durationMinutes=durationMinutes;
        this.moodScore=moodScore;
        this.characters= new ArrayList<>();
    }

    /**
     * Analyzes the emotional mood of the dream
     * Each subclass implements it differently
     * @return mood description (Frightening, Empowering)
     */

    public abstract String analyzeMood();


    /**
     * Calculates dream intensity based on type-specific factors
     * Each subclass has its own calculation
     * @return intensity score (0 to 100)
     */
    public abstract double calculateIntensity();

    /**
     * Gets the dream type as string
     * @return "NIGHTMARE" or "LUCID"
     */

    public abstract String getDreamType();



    //Concrete methods

    /**
     * Formats the dream date for displaying
     */

    public String getFormattedDate(){
        if (dreamDate == null) return "Unknown date";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return dreamDate.format(formatter);
    }


    /**
     * Adds a character to this dream (composition)
     */
    public void addCharacter (DreamCharacter character){
        if (character != null){
            this.characters.add(character);
        }
    }


    /**
     * Gets duration in hours and minutes
     * returns formatted duration
     */

    public String getFormattedDuration(){
        int hours = durationMinutes / 60;
        int mins = durationMinutes % 60;
        if (hours > 0){
            return hours + "h " +  mins + "m";
        }
        return mins + " minutes";
    }


    @Override
    public String getValidationError() {
        // STATIC method from Validatable
        if (Validatable.isNullOrBlank(title)) {
            return "Dream title cannot be empty";
        }
        if (dreamDate == null) {
            return "Dream date is required";
        }
        if (durationMinutes <= 0) {
            return "Duration must be positive";
        }
        if (durationMinutes > 180) {
            return "Dreams cannot last longer than 3 hours";
        }
        if (moodScore < 1 || moodScore > 10) {
            return "Mood score must be between 1 and 10";
        }
        return null; // no errors
    }

    @Override
    public boolean isValid() {
        if (Validatable.isNullOrBlank(title)) return false;
        if (dreamDate == null) return false;
        if (durationMinutes <= 0 || durationMinutes > 180) return false;
        if (moodScore < 1 || moodScore > 10) return false;
        return true;
    }

    @Override
    public Map<String, Object> getAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        analytics.put("dream_type", getDreamType());
        analytics.put("duration_minutes", durationMinutes);
        analytics.put("mood_score", moodScore);
        analytics.put("intensity", calculateIntensity());
        analytics.put("character_count", characters.size());
        analytics.put("mood_analysis", analyzeMood());
        return analytics;
    }

    @Override
    public String getAnalysisSummary(){
        return String.format("Dream '%s' (%s) - Duration: %s, Mood: %s, Intensity: %.1f",
                title, getDreamType(), getFormattedDuration(),
                analyzeMood(), calculateIntensity());
    }


    //Getters and Setters
    //Encapsulation: private fields with public accessors

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title){
        this.title = title;
    }

    public String getDescription(){
        return description;
    }

    public void setDescription(String description) {
        this.description=description;
    }

    public LocalDateTime getDreamDate(){
        return dreamDate;
    }

    public void setDreamDate(LocalDateTime dreamDate){
        this.dreamDate=dreamDate;
    }

    public int getDurationMinutes(){
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes){
        this.durationMinutes=durationMinutes;
    }

    public int getMoodScore(){
        return moodScore;
    }

    public void setMoodScore(int moodScore){
        this.moodScore=moodScore;
    }

    public List<DreamCharacter> getCharacters(){
        return new ArrayList<>(characters);
    }

    public void setCharacters(List<DreamCharacter> characters){
        this.characters = characters !=null ? new ArrayList<>(characters) : new ArrayList<>();
    }

    //toString

    @Override
    public String toString(){
        return String.format("Dream[id=%d, type=%s, title='%s', duration=%d min, mood=%d]",
                id, getDreamType(), title, durationMinutes, moodScore);
    }



}
