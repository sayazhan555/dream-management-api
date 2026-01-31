package com.dreamapi.models;

import java.time.LocalDateTime;

//LucidDream - represents dreams where the dreamer is aware they're dreaming

public class LucidDream extends DreamBase {
    private int controlLevel;
    private int awarenessLevel;

    //constructors:
    public LucidDream(){
        super();
    }

    public LucidDream(String title, String description, LocalDateTime dreamDate,
                      int durationMinutes, int moodScore,
                      int controlLevel, int awarenessLevel){
        super(title, description, dreamDate, durationMinutes, moodScore);
        this.controlLevel=controlLevel;
        this.awarenessLevel=awarenessLevel;
    }

    //overriding abstract methods

    @Override
    public String analyzeMood() {
        double average = (controlLevel + awarenessLevel) / 2.0;

        if (average >= 8) {
            return "Highly Empowering";
        } else if (average >= 6) {
            return "Empowering";
        } else if (average >= 4) {
            return "Mildly Empowering";
        } else {
            return "Slightly Aware";
        }
    }


    //Calculation of intensity based on control and awareness
    //Formula: average of control and awareness * duration factor

    @Override
    public double calculateIntensity(){
        double averageLevel = (controlLevel + awarenessLevel) / 2.0;
        double durationFactor = getDurationMinutes() / 60.0;
        return averageLevel * 10.0 * (1.0 + durationFactor * 0.5);
    }


    @Override
    public String getDreamType(){
        return "LUCID";
    }



    //Validation
    //Extended validation for lucid dreams

    @Override
    public boolean isValid(){
        // First check base validation
        if (!super.isValid()){
            return false;
        }

        // Lucid dream-specific validation
        if (controlLevel<1 || controlLevel>10){
            return false;
        }
        if(awarenessLevel<1 || awarenessLevel>10){
            return false;
        }

        return true;
    }


    @Override
    public String getValidationError(){
        // checking base validation first
        String baseError = super.getValidationError();
        if (baseError != null){
            return baseError;
        }


        //Lucid dream specific validation errors
        if (controlLevel < 1 || controlLevel > 10){
            return "Control level must be between 1 and 10";
        }
        if (awarenessLevel < 1 || awarenessLevel > 10){
            return "Awareness level must be between 1 and 10";
        }
        return null;

    }


    //getters and setters

    public int   getControlLevel(){
        return controlLevel;
    }

    public void setControlLevel(int controlLevel){
        this.controlLevel=controlLevel;
    }

    public int getAwarenessLevel(){
        return awarenessLevel;
    }

    public void setAwarenessLevel(int awarenessLevel){
        this.awarenessLevel=awarenessLevel;
    }


    //lucid dream specific methods

    //gets lucidity category description
    public String getLucidityCategory(){
        double average = (controlLevel + awarenessLevel) / 2.0;
        if (average >= 8) return "Master Lucid Dreamer";
        if (average >= 6) return "Advanced Lucidity";
        if (average >= 4) return "Intermediate Lucidity";
        return "Beginner Lucidity";
    }


    //calculate lucidity score (combination of control and awareness)
    public double getLucidityScore(){
        return (controlLevel * 0.6 + awarenessLevel * 0.4);
    }



    //toString

    @Override
    public String toString(){
        return String.format("LucidDream[id=%d, title='%s', control=%d, awareness=%d, category=%s]",
                getId(), getTitle(), controlLevel, awarenessLevel, getLucidityCategory());
    }

}
