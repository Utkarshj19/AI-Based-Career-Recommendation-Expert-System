package com.careerexpert.ai;

import java.util.ArrayList;
import java.util.List;

/*
 * ============================================================================
 *  Module owner : Kartik Kumar (992510170028)
 *  Topic        : Expert System - career profile stored in the knowledge base
 * ============================================================================
 *
 * Holds the expert knowledge about ONE career:
 *   - description
 *   - required skills            (codes, e.g. "Java", "DataStructures")
 *   - relevant interests         (codes, e.g. "SoftwareDevelopment")
 *   - accepted educational backgrounds ("Computing", "Quantitative", "Creative")
 *   - career domain              (matched against the student's preferred domain)
 *   - suggested skills to learn  (advanced topics beyond the basics)
 *
 * The logical recommendation rule for each career is a separate Rule object
 * (type CAREER) linked through the career code.
 */
public class Career {

    private final String code;              // FOL constant, e.g. "SoftwareDeveloper"
    private final String name;              // display name, e.g. "Software Developer"
    private final String description;
    private final String domain;            // e.g. "SoftwareDevelopment"
    private final String educationRequirement; // readable text
    private final List<String> requiredSkills;
    private final List<String> relevantInterests;
    private final List<String> acceptedBackgrounds;
    private final List<String> skillsToLearn;

    public Career(String code, String name, String description, String domain,
                  String educationRequirement, List<String> requiredSkills,
                  List<String> relevantInterests, List<String> acceptedBackgrounds,
                  List<String> skillsToLearn) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.domain = domain;
        this.educationRequirement = educationRequirement;
        this.requiredSkills = new ArrayList<>(requiredSkills);
        this.relevantInterests = new ArrayList<>(relevantInterests);
        this.acceptedBackgrounds = new ArrayList<>(acceptedBackgrounds);
        this.skillsToLearn = new ArrayList<>(skillsToLearn);
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getDomain() { return domain; }
    public String getEducationRequirement() { return educationRequirement; }
    public List<String> getRequiredSkills() { return requiredSkills; }
    public List<String> getRelevantInterests() { return relevantInterests; }
    public List<String> getAcceptedBackgrounds() { return acceptedBackgrounds; }
    public List<String> getSkillsToLearn() { return skillsToLearn; }

    @Override
    public String toString() {
        return name;
    }
}
