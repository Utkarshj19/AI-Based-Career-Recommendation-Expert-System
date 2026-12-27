package com.careerexpert.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Plain data object holding everything the student entered on the assessment form.
 * Shared between the UI (Utkarsh) and the AI engine (Kartik).
 *
 * All skill / interest / qualification values are stored as short CODES
 * (for example "Java", "HTMLCSS", "SoftwareDevelopment", "MCA") so that
 * they can be turned directly into First Order Logic constants.
 */
public class StudentProfile {

    private String name;
    private String qualification;          // e.g. "MCA"
    private List<String> languages = new ArrayList<>();       // e.g. ["Java", "Python"]
    private List<String> technicalSkills = new ArrayList<>(); // e.g. ["DataStructures", "Git"]
    private List<String> interests = new ArrayList<>();       // e.g. ["SoftwareDevelopment"]
    private String problemSolving;         // "High", "Medium" or "Low"
    private String preferredDomain;        // e.g. "SoftwareDevelopment" or "NotSure"

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getQualification() { return qualification; }
    public void setQualification(String qualification) { this.qualification = qualification; }

    public List<String> getLanguages() { return languages; }
    public void setLanguages(List<String> languages) { this.languages = new ArrayList<>(languages); }

    public List<String> getTechnicalSkills() { return technicalSkills; }
    public void setTechnicalSkills(List<String> technicalSkills) { this.technicalSkills = new ArrayList<>(technicalSkills); }

    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = new ArrayList<>(interests); }

    public String getProblemSolving() { return problemSolving; }
    public void setProblemSolving(String problemSolving) { this.problemSolving = problemSolving; }

    public String getPreferredDomain() { return preferredDomain; }
    public void setPreferredDomain(String preferredDomain) { this.preferredDomain = preferredDomain; }

    /** Every language and technical skill the student has, in one list. */
    public List<String> getAllSkills() {
        List<String> all = new ArrayList<>(languages);
        all.addAll(technicalSkills);
        return all;
    }

    /**
     * Converts the student's name into a valid FOL constant.
     * "Rahul Sharma" -> "RahulSharma". Falls back to "Student" if nothing usable is left.
     */
    public String getFolConstant() {
        StringBuilder sb = new StringBuilder();
        if (name != null) {
            for (String part : name.trim().split("\\s+")) {
                String clean = part.replaceAll("[^A-Za-z0-9]", "");
                if (!clean.isEmpty()) {
                    sb.append(Character.toUpperCase(clean.charAt(0))).append(clean.substring(1));
                }
            }
        }
        if (sb.length() == 0 || !Character.isLetter(sb.charAt(0))) {
            return "Student";
        }
        return sb.toString();
    }
}
