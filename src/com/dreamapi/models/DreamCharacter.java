package com.dreamapi.models;
// DreamCharacter represents a character/entity appearing in a dream
public class DreamCharacter {
    private int id;
    private int dreamId;  // foreign key ( which dream this character belongs to)
    private String name;
    private CharacterRole role;
    private int appearanceCount; // how many times this character appeared
    private String significance; //what this character represents


    //constructor

    public DreamCharacter(){
        this.appearanceCount = 1;
        this.role = CharacterRole.OTHER;
    }

    public DreamCharacter(String name, CharacterRole role) {
        this(0, name, role, null);
    }



    public DreamCharacter(int dreamId, String name, CharacterRole role, String significance){
        this.dreamId= dreamId;
        this.name=name;
        this.role=role;
        this.significance=significance;
        this.appearanceCount=1;

    }

    //validation

    public boolean isValid() {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        if (role == null) {
            return false;
        }
        if (appearanceCount < 1) {
            return false;
        }
        return true;
    }

    public String getValidationError() {
        if (name == null || name.trim().isEmpty()) {
            return "Character name cannot be empty";
        }
        if (role == null) {
            return "Character role is required";
        }
        if (appearanceCount < 1) {
            return "Appearance count must be at least 1";
        }
        return null;
    }

    //incrementing appearance
    public void recordAppearance(){
        this.appearanceCount++;
    }

    //determining if this is a recurring character
    public boolean isRecurring(){
        return appearanceCount > 1;
    }

    //getting role description:
    //returns human-readable role description

    public String getRoleDescription() {
        return role.getDescription();
    }

    //getters and setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDreamId() {
        return dreamId;
    }

    public void setDreamId(int dreamId) {
        this.dreamId = dreamId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public CharacterRole getRole() {
        return role;
    }

    public void setRole(CharacterRole role) {
        this.role = role;
    }

    public int getAppearanceCount() {
        return appearanceCount;
    }

    public void setAppearanceCount(int appearanceCount) {
        this.appearanceCount = appearanceCount;
    }

    public String getSignificance() {
        return significance;
    }

    public void setSignificance(String significance) {
        this.significance = significance;
    }


    //toString
    @Override
    public String toString(){
        return String.format("DreamCharacter[id=%d, name='%s', role=%s, appearances=%d]",
                id, name, role, appearanceCount);
    }

}
