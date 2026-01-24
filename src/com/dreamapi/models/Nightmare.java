package com.dreamapi.models;

import java.time.LocalDateTime;

//Nightmare represents frightening dreams

public class Nightmare extends DreamBase {
    private int fearLevel; //1-10 scale , how scary the nightmare was

    //constructors
    public Nightmare(){
        super();
    }

    public Nightmare (String title, String description, LocalDateTime dreamDate,
                      int durationMinutes, int moodScore, int fearLevel){
        super(title, description, dreamDate, durationMinutes, moodScore);
        this. fearLevel = fearLevel;
    }

    //overriding abstract methods



    @Override
    public String analyzeMood(){
        if (fearLevel >= 8) {
            return "Terrifying";
        } else if(fearLevel >= 5) {
            return "Frightening";
        } else {
            return "Mildly unsettling";
        }
    }


    //Calculating intensity based on fear level
    //Formula: fearLevel * durationMultiplier

    @Override
    public double calculateIntensity(){
        double durationFactor = getDurationMinutes() / 60.0;
        return fearLevel * 10.0 * (1.0 + durationFactor * 0.3);
    }

    @Override
    public String getDreamType(){
        return "NIGHTMARE";
    }

    //validation override
    //adding fear level validation on top of base validation


    @Override
    public boolean isValid() {
        // first check base validation
        if (!super.isValid()) {
            return false;
        }

        // Nightmare-specific validation
        if (fearLevel < 1 || fearLevel > 10) {
            return false;
        }

        return true;
    }

    @Override
    public String getValidationError() {
        // Check base validation first
        String baseError = super.getValidationError();
        if (baseError != null) {
            return baseError;
        }

        // Nightmare-specific validation errors
        if (fearLevel < 1 || fearLevel > 10) {
            return "Fear level must be between 1 and 10";
        }

        return null;
    }


    // getters and setters

    public int getFearLevel() {
        return fearLevel;
    }

    public void setFearLevel(int fearLevel) {
        this.fearLevel = fearLevel;
    }

    //nightmare specific methods
    //determines if this is  severe nightmare requiring attention
    public boolean isSevere(){
        return fearLevel >=8 && getDurationMinutes() > 30;
    }


    //getting fear category description
    public String getFearCategory(){
        if (fearLevel >= 8) return "High Fear";
        if (fearLevel >= 5) return "Moderate Fear";
        return "Low Fear";
    }


    //toString
    @Override
    public String toString(){
        return String.format("Nightmare[id=%d, title='%s', fearLevel=%d, mood=%s]",
                getId(), getTitle(), fearLevel, analyzeMood());
    }


}
