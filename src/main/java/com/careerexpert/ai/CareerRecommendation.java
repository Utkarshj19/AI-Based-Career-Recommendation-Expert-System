package com.careerexpert.ai;

import java.util.ArrayList;
import java.util.List;

/*
 * ============================================================================
 *  Module owner : Kartik Kumar (992510170028)
 *  Topic        : Expert System - result for one career
 * ============================================================================
 *
 * Holds the suitability score and its breakdown, matched / missing skills,
 * the logical status derived by the inference engine and a readable reason.
 */
public class CareerRecommendation {

    // Logical status, from strongest to weakest conclusion of the inference engine
    public static final String STATUS_STRONG = "Strongly Recommended";
    public static final String STATUS_RECOMMENDED = "Recommended";
    public static final String STATUS_SUITABLE = "Suitable (education not matched)";
    public static final String STATUS_PARTIAL = "Partial Match";

    private final Career career;
    private int rank;
    private int skillScore;        // out of 50
    private int interestScore;     // out of 20
    private int educationScore;    // out of 10
    private int problemScore;      // out of 10
    private int domainScore;       // out of 10
    private String status = STATUS_PARTIAL;
    private String reason = "";
    private final List<String> matchedSkills = new ArrayList<>();
    private final List<String> missingSkills = new ArrayList<>();
    private final List<String> skillsToLearn = new ArrayList<>();

    public CareerRecommendation(Career career) {
        this.career = career;
    }

    /** Total suitability percentage = sum of the five criteria (max 100). */
    public int getScore() {
        return skillScore + interestScore + educationScore + problemScore + domainScore;
    }

    /** Numeric strength of the status, used to break ties when sorting. */
    public int statusStrength() {
        switch (status) {
            case STATUS_STRONG: return 3;
            case STATUS_RECOMMENDED: return 2;
            case STATUS_SUITABLE: return 1;
            default: return 0;
        }
    }

    public String scoreBreakdown() {
        return "Skills " + skillScore + "/50, Interests " + interestScore + "/20, Education "
                + educationScore + "/10, Problem solving " + problemScore + "/10, Preferred domain "
                + domainScore + "/10";
    }

    // getters / setters
    public Career getCareer() { return career; }
    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
    public int getSkillScore() { return skillScore; }
    public void setSkillScore(int v) { this.skillScore = v; }
    public int getInterestScore() { return interestScore; }
    public void setInterestScore(int v) { this.interestScore = v; }
    public int getEducationScore() { return educationScore; }
    public void setEducationScore(int v) { this.educationScore = v; }
    public int getProblemScore() { return problemScore; }
    public void setProblemScore(int v) { this.problemScore = v; }
    public int getDomainScore() { return domainScore; }
    public void setDomainScore(int v) { this.domainScore = v; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public List<String> getMatchedSkills() { return matchedSkills; }
    public List<String> getMissingSkills() { return missingSkills; }
    public List<String> getSkillsToLearn() { return skillsToLearn; }
}
