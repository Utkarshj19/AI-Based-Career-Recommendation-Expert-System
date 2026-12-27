package com.careerexpert.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*
 * Sample student profiles used for demonstration ("Load Sample" button on the
 * assessment form) and by the automated SystemTest. They only FILL THE FORM -
 * the recommendations are still produced by the inference engine.
 */
public final class SampleData {

    private SampleData() { }

    public static List<StudentProfile> samples() {
        List<StudentProfile> list = new ArrayList<>();

        list.add(make("Rahul Sharma", "MCA",
                Arrays.asList("Java", "Python", "SQL"),
                Arrays.asList("DataStructures", "Databases", "Git"),
                Arrays.asList("SoftwareDevelopment", "Mathematics"),
                "High", "SoftwareDevelopment"));

        list.add(make("Priya Verma", "BScMaths",
                Arrays.asList("Python", "SQL", "R"),
                Arrays.asList("Statistics", "ExcelBI", "MachineLearning"),
                Arrays.asList("DataAnalysis", "ArtificialIntelligence", "Mathematics"),
                "Medium", "DataAnalytics"));

        list.add(make("Aman Gupta", "BTechCS",
                Arrays.asList("Python", "C"),
                Arrays.asList("Linux", "Networking", "SecurityFundamentals", "CloudPlatforms",
                        "Docker", "Git", "ShellScripting"),
                Arrays.asList("Cybersecurity", "CloudComputing", "ComputerNetworks"),
                "High", "Security"));

        list.add(make("Neha Singh", "BDes",
                Arrays.asList("JavaScript"),
                Arrays.asList("HTMLCSS", "UIDesignTools"),
                Arrays.asList("UserExperienceDesign", "WebDevelopment"),
                "Medium", "Design"));

        return list;
    }

    private static StudentProfile make(String name, String qualification, List<String> languages,
                                       List<String> skills, List<String> interests,
                                       String problemSolving, String domain) {
        StudentProfile p = new StudentProfile();
        p.setName(name);
        p.setQualification(qualification);
        p.setLanguages(languages);
        p.setTechnicalSkills(skills);
        p.setInterests(interests);
        p.setProblemSolving(problemSolving);
        p.setPreferredDomain(domain);
        return p;
    }
}
