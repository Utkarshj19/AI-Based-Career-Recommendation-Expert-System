package com.careerexpert.ai;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * ============================================================================
 *  Module owner : Kartik Kumar (992510170028)
 *  Topic        : Expert System - the expert's knowledge (initial career data)
 * ============================================================================
 *
 * This class contains the knowledge written by the "domain expert":
 *   1. Vocabulary  : programming languages, technical skills, interests,
 *                    qualifications and career domains (code -> display label)
 *   2. Degree classification (which degree is a Computing / Quantitative / Creative degree)
 *   3. Eight career profiles
 *   4. 26 First Order Logic rules
 *
 * On the FIRST launch, DatabaseManager copies the careers, skills and rules
 * from here into the SQLite tables (careers, skills, career_rules).
 * After that, the application LOADS the knowledge base FROM THE DATABASE.
 */
public final class KnowledgeBaseData {

    private KnowledgeBaseData() { }

    // ------------------------------------------------------------------
    // 1. Vocabulary (code -> label). Codes become FOL constants.
    // ------------------------------------------------------------------

    /** Programming languages. Each one also becomes the fact ProgrammingLanguage(code). */
    public static final Map<String, String> LANGUAGES = orderedMap(
            "Java", "Java",
            "Python", "Python",
            "C", "C",
            "CPlusPlus", "C++",
            "CSharp", "C#",
            "JavaScript", "JavaScript",
            "SQL", "SQL",
            "R", "R"
    );

    /** Technical (non-language) skills. */
    public static final Map<String, String> TECHNICAL_SKILLS = orderedMap(
            "DataStructures", "Data Structures & Algorithms",
            "Databases", "Database Design (DBMS)",
            "HTMLCSS", "HTML & CSS",
            "WebFrameworks", "Web Frameworks",
            "Git", "Git / Version Control",
            "Linux", "Linux",
            "ShellScripting", "Shell Scripting",
            "Networking", "Computer Networking",
            "SecurityFundamentals", "Security Fundamentals",
            "Docker", "Docker / Containers",
            "CloudPlatforms", "Cloud Platforms (AWS/Azure)",
            "Statistics", "Statistics",
            "MachineLearning", "Machine Learning Basics",
            "ExcelBI", "Excel / Power BI",
            "UIDesignTools", "UI Design Tools (Figma)"
    );

    /** Areas of interest. Each selected one becomes InterestedIn(student, code). */
    public static final Map<String, String> INTERESTS = orderedMap(
            "SoftwareDevelopment", "Software Development",
            "WebDevelopment", "Web Development",
            "DataAnalysis", "Data Analysis",
            "ArtificialIntelligence", "Artificial Intelligence",
            "Cybersecurity", "Cybersecurity",
            "CloudComputing", "Cloud Computing",
            "DevOpsAutomation", "DevOps & Automation",
            "UserExperienceDesign", "UI/UX Design",
            "Mathematics", "Mathematics & Statistics",
            "ComputerNetworks", "Computer Networks"
    );

    /** Educational qualifications. The selected one becomes HasQualification(student, code). */
    public static final Map<String, String> QUALIFICATIONS = orderedMap(
            "MCA", "MCA",
            "BCA", "BCA",
            "BTechCS", "B.Tech / B.E. (CS / IT)",
            "BScCS", "B.Sc. (Computer Science / IT)",
            "DiplomaIT", "Diploma in IT / Computer Engg.",
            "BScMaths", "B.Sc. (Mathematics / Statistics)",
            "BCom", "B.Com",
            "BDes", "B.Des / Fine Arts",
            "BA", "B.A.",
            "Other", "Other"
    );

    /** Preferred career domains. The selected one becomes Prefers(student, code). */
    public static final Map<String, String> DOMAINS = orderedMap(
            "NotSure", "Not sure yet",
            "SoftwareDevelopment", "Software Development",
            "WebDevelopment", "Web Development",
            "DataAnalytics", "Data & Analytics",
            "AIML", "AI & Machine Learning",
            "InfrastructureCloud", "Infrastructure, DevOps & Cloud",
            "Security", "Security",
            "Design", "Design & User Experience"
    );

    /** Problem-solving levels. The selected one becomes ProblemSolvingLevel(student, level). */
    public static final String[] PROBLEM_SOLVING_LEVELS = {"High", "Medium", "Low"};

    // ------------------------------------------------------------------
    // 2. Degree classification (background knowledge facts)
    // ------------------------------------------------------------------
    public static final List<String> COMPUTING_DEGREES =
            Arrays.asList("MCA", "BCA", "BTechCS", "BScCS", "DiplomaIT");
    public static final List<String> QUANTITATIVE_DEGREES =
            Arrays.asList("BScMaths", "BCom");
    public static final List<String> CREATIVE_DEGREES =
            Arrays.asList("BDes");

    // ------------------------------------------------------------------
    // 3. Career profiles (expert knowledge for the 8 careers)
    // ------------------------------------------------------------------
    public static List<Career> careers() {
        List<Career> list = new ArrayList<>();

        list.add(new Career("SoftwareDeveloper", "Software Developer",
                "Designs, writes, tests and maintains software applications. Works with "
                        + "programming languages, data structures and databases to build reliable systems.",
                "SoftwareDevelopment",
                "Computing degree (MCA, BCA, B.Tech CS/IT, B.Sc CS, Diploma IT)",
                Arrays.asList("Java", "DataStructures", "Databases", "Git"),
                Arrays.asList("SoftwareDevelopment", "Mathematics"),
                Arrays.asList("Computing"),
                Arrays.asList("Spring Boot", "Object-Oriented Design Patterns", "Unit Testing (JUnit)",
                        "System Design Basics")));

        list.add(new Career("WebDeveloper", "Web Developer",
                "Builds websites and web applications - both the user-facing front end and the "
                        + "server-side back end that stores and serves data.",
                "WebDevelopment",
                "Computing degree (MCA, BCA, B.Tech CS/IT, B.Sc CS, Diploma IT)",
                Arrays.asList("HTMLCSS", "JavaScript", "WebFrameworks", "Databases", "Git"),
                Arrays.asList("WebDevelopment", "UserExperienceDesign"),
                Arrays.asList("Computing"),
                Arrays.asList("React or Angular", "REST API Development", "Responsive Design",
                        "Web Security Basics (OWASP)")));

        list.add(new Career("DataAnalyst", "Data Analyst",
                "Collects, cleans and analyses data to find trends and answer business questions, "
                        + "and presents the findings with reports and dashboards.",
                "DataAnalytics",
                "Computing degree, or Mathematics / Statistics / Commerce degree",
                Arrays.asList("SQL", "Statistics", "ExcelBI", "Python"),
                Arrays.asList("DataAnalysis", "Mathematics"),
                Arrays.asList("Computing", "Quantitative"),
                Arrays.asList("Pandas & NumPy", "Data Visualisation (Power BI / Tableau)",
                        "Data Cleaning Techniques", "Data Storytelling")));

        list.add(new Career("DevOpsEngineer", "DevOps Engineer",
                "Automates building, testing and deploying software. Manages servers, containers "
                        + "and CI/CD pipelines so that teams can release software quickly and safely.",
                "InfrastructureCloud",
                "Computing degree (MCA, BCA, B.Tech CS/IT, B.Sc CS, Diploma IT)",
                Arrays.asList("Linux", "Git", "Docker", "ShellScripting", "CloudPlatforms"),
                Arrays.asList("DevOpsAutomation", "CloudComputing"),
                Arrays.asList("Computing"),
                Arrays.asList("CI/CD (Jenkins / GitHub Actions)", "Kubernetes", "Terraform",
                        "Monitoring (Prometheus / Grafana)")));

        list.add(new Career("CybersecurityAnalyst", "Cybersecurity Analyst",
                "Protects an organisation's systems and networks by monitoring threats, finding "
                        + "vulnerabilities and responding to security incidents.",
                "Security",
                "Computing degree (MCA, BCA, B.Tech CS/IT, B.Sc CS, Diploma IT)",
                Arrays.asList("Networking", "SecurityFundamentals", "Linux", "Python"),
                Arrays.asList("Cybersecurity", "ComputerNetworks"),
                Arrays.asList("Computing"),
                Arrays.asList("Network Analysis (Wireshark)", "Ethical Hacking Basics",
                        "SIEM Tools", "Cryptography")));

        list.add(new Career("UIUXDesigner", "UI/UX Designer",
                "Designs how software looks and feels. Researches user needs and creates "
                        + "wireframes, prototypes and visual designs that are easy to use.",
                "Design",
                "Computing degree or Design / Fine Arts degree",
                Arrays.asList("UIDesignTools", "HTMLCSS"),
                Arrays.asList("UserExperienceDesign", "WebDevelopment"),
                Arrays.asList("Computing", "Creative"),
                Arrays.asList("User Research Methods", "Wireframing & Prototyping",
                        "Accessibility Guidelines", "Design Systems")));

        list.add(new Career("AIMLEngineer", "AI/ML Engineer",
                "Builds intelligent systems that learn from data. Prepares data, trains and "
                        + "evaluates models and integrates them into applications.",
                "AIML",
                "Computing degree, or Mathematics / Statistics degree",
                Arrays.asList("Python", "Statistics", "MachineLearning", "DataStructures"),
                Arrays.asList("ArtificialIntelligence", "Mathematics"),
                Arrays.asList("Computing", "Quantitative"),
                Arrays.asList("Linear Algebra & Probability", "scikit-learn",
                        "Deep Learning Fundamentals", "Model Deployment")));

        list.add(new Career("CloudEngineer", "Cloud Engineer",
                "Designs, deploys and manages applications and infrastructure on cloud platforms "
                        + "such as AWS or Azure, focusing on availability, cost and security.",
                "InfrastructureCloud",
                "Computing degree (MCA, BCA, B.Tech CS/IT, B.Sc CS, Diploma IT)",
                Arrays.asList("CloudPlatforms", "Linux", "Networking", "Docker"),
                Arrays.asList("CloudComputing", "ComputerNetworks"),
                Arrays.asList("Computing"),
                Arrays.asList("Cloud Certification (AWS / Azure)", "Infrastructure as Code",
                        "Cloud Security", "Serverless Computing")));

        return list;
    }

    // ------------------------------------------------------------------
    // 4. First Order Logic rules
    //    Columns: id, type, careerCode, conditions, conclusion, explanation
    //    Variables start with '?'. ?s = student, ?l = language, ?q = qualification,
    //    ?c = career, ?b = background, ?d = domain.
    // ------------------------------------------------------------------
    public static final String[][] RULES = {
            // ---- Level 1: derivation rules (build intermediate knowledge) ----
            {"R1", Rule.TYPE_DERIVATION, null,
                    "Knows(?s, ?l) AND ProgrammingLanguage(?l)",
                    "Knows(?s, Programming)",
                    "A student who knows any programming language knows programming."},
            {"R2", Rule.TYPE_DERIVATION, null,
                    "HasQualification(?s, ?q) AND ComputingDegree(?q)",
                    "HasBackground(?s, Computing)",
                    "A computing degree gives a Computing background."},
            {"R3", Rule.TYPE_DERIVATION, null,
                    "HasQualification(?s, ?q) AND QuantitativeDegree(?q)",
                    "HasBackground(?s, Quantitative)",
                    "A mathematics / statistics / commerce degree gives a Quantitative background."},
            {"R4", Rule.TYPE_DERIVATION, null,
                    "HasQualification(?s, ?q) AND CreativeDegree(?q)",
                    "HasBackground(?s, Creative)",
                    "A design / fine-arts degree gives a Creative background."},
            {"R5", Rule.TYPE_DERIVATION, null,
                    "ProblemSolvingLevel(?s, High)",
                    "GoodAt(?s, ProblemSolving)",
                    "High problem-solving ability means the student is good at problem solving."},
            {"R6", Rule.TYPE_DERIVATION, null,
                    "ProblemSolvingLevel(?s, Medium)",
                    "CompetentAt(?s, ProblemSolving)",
                    "Medium problem-solving ability means the student is competent at problem solving."},
            {"R7", Rule.TYPE_DERIVATION, null,
                    "GoodAt(?s, ProblemSolving)",
                    "CompetentAt(?s, ProblemSolving)",
                    "Anyone good at problem solving is also competent at it."},
            {"R8", Rule.TYPE_DERIVATION, null,
                    "Knows(?s, Programming) AND Knows(?s, DataStructures)",
                    "HasFoundation(?s, SoftwareEngineering)",
                    "Programming + data structures = software engineering foundation."},
            {"R9", Rule.TYPE_DERIVATION, null,
                    "Knows(?s, JavaScript) AND Knows(?s, HTMLCSS)",
                    "HasFoundation(?s, WebTechnologies)",
                    "JavaScript + HTML/CSS = web technologies foundation."},
            {"R10", Rule.TYPE_DERIVATION, null,
                    "Knows(?s, SQL) AND Knows(?s, Statistics)",
                    "HasFoundation(?s, DataAnalysis)",
                    "SQL + statistics = data analysis foundation."},
            {"R11", Rule.TYPE_DERIVATION, null,
                    "Knows(?s, Linux) AND Knows(?s, Git)",
                    "HasFoundation(?s, SystemOperations)",
                    "Linux + Git = system operations foundation."},
            {"R12", Rule.TYPE_DERIVATION, null,
                    "Knows(?s, Linux) AND Knows(?s, Networking)",
                    "HasFoundation(?s, Infrastructure)",
                    "Linux + networking = infrastructure foundation."},
            {"R13", Rule.TYPE_DERIVATION, null,
                    "Knows(?s, Python) AND Knows(?s, MachineLearning)",
                    "HasFoundation(?s, MachineLearning)",
                    "Python + machine learning basics = machine learning foundation."},
            {"R14", Rule.TYPE_DERIVATION, null,
                    "Knows(?s, UIDesignTools)",
                    "HasFoundation(?s, VisualDesign)",
                    "Knowing UI design tools gives a visual design foundation."},
            {"R15", Rule.TYPE_DERIVATION, null,
                    "Knows(?s, Networking) AND Knows(?s, SecurityFundamentals)",
                    "HasFoundation(?s, Security)",
                    "Networking + security fundamentals = security foundation."},
            {"R16", Rule.TYPE_DERIVATION, null,
                    "Knows(?s, CloudPlatforms) AND HasFoundation(?s, Infrastructure)",
                    "HasFoundation(?s, CloudComputing)",
                    "Cloud platforms + infrastructure foundation = cloud computing foundation."},

            // ---- Level 2: career rules (one logical rule per career) ----
            {"R17", Rule.TYPE_CAREER, "SoftwareDeveloper",
                    "HasFoundation(?s, SoftwareEngineering) AND GoodAt(?s, ProblemSolving) AND InterestedIn(?s, SoftwareDevelopment)",
                    "SuitableFor(?s, SoftwareDeveloper)",
                    "Software engineering foundation + strong problem solving + interest in software development."},
            {"R18", Rule.TYPE_CAREER, "WebDeveloper",
                    "HasFoundation(?s, WebTechnologies) AND CompetentAt(?s, ProblemSolving) AND InterestedIn(?s, WebDevelopment)",
                    "SuitableFor(?s, WebDeveloper)",
                    "Web technologies foundation + problem solving + interest in web development."},
            {"R19", Rule.TYPE_CAREER, "DataAnalyst",
                    "HasFoundation(?s, DataAnalysis) AND CompetentAt(?s, ProblemSolving) AND InterestedIn(?s, DataAnalysis)",
                    "SuitableFor(?s, DataAnalyst)",
                    "Data analysis foundation + problem solving + interest in data analysis."},
            {"R20", Rule.TYPE_CAREER, "DevOpsEngineer",
                    "HasFoundation(?s, SystemOperations) AND Knows(?s, Docker) AND InterestedIn(?s, DevOpsAutomation)",
                    "SuitableFor(?s, DevOpsEngineer)",
                    "System operations foundation + Docker + interest in DevOps & automation."},
            {"R21", Rule.TYPE_CAREER, "CybersecurityAnalyst",
                    "HasFoundation(?s, Security) AND GoodAt(?s, ProblemSolving) AND InterestedIn(?s, Cybersecurity)",
                    "SuitableFor(?s, CybersecurityAnalyst)",
                    "Security foundation + strong problem solving + interest in cybersecurity."},
            {"R22", Rule.TYPE_CAREER, "UIUXDesigner",
                    "HasFoundation(?s, VisualDesign) AND CompetentAt(?s, ProblemSolving) AND InterestedIn(?s, UserExperienceDesign)",
                    "SuitableFor(?s, UIUXDesigner)",
                    "Visual design foundation + problem solving + interest in UI/UX design."},
            {"R23", Rule.TYPE_CAREER, "AIMLEngineer",
                    "HasFoundation(?s, MachineLearning) AND Knows(?s, Statistics) AND GoodAt(?s, ProblemSolving) AND InterestedIn(?s, ArtificialIntelligence)",
                    "SuitableFor(?s, AIMLEngineer)",
                    "Machine learning foundation + statistics + strong problem solving + interest in AI."},
            {"R24", Rule.TYPE_CAREER, "CloudEngineer",
                    "HasFoundation(?s, CloudComputing) AND CompetentAt(?s, ProblemSolving) AND InterestedIn(?s, CloudComputing)",
                    "SuitableFor(?s, CloudEngineer)",
                    "Cloud computing foundation + problem solving + interest in cloud computing."},

            // ---- Level 3: recommendation rules (general rules with several variables) ----
            {"R25", Rule.TYPE_RECOMMENDATION, null,
                    "SuitableFor(?s, ?c) AND AcceptsBackground(?c, ?b) AND HasBackground(?s, ?b)",
                    "Recommend(?s, ?c)",
                    "Recommend a suitable career if the student's educational background is accepted for it."},
            {"R26", Rule.TYPE_RECOMMENDATION, null,
                    "Recommend(?s, ?c) AND CareerDomain(?c, ?d) AND Prefers(?s, ?d)",
                    "StronglyRecommend(?s, ?c)",
                    "Strongly recommend a recommended career that is also in the student's preferred domain."},
    };

    /** Returns label for any code (skill, interest, qualification or domain). */
    public static String label(String code) {
        if (LANGUAGES.containsKey(code)) return LANGUAGES.get(code);
        if (TECHNICAL_SKILLS.containsKey(code)) return TECHNICAL_SKILLS.get(code);
        if (INTERESTS.containsKey(code)) return INTERESTS.get(code);
        if (QUALIFICATIONS.containsKey(code)) return QUALIFICATIONS.get(code);
        if (DOMAINS.containsKey(code)) return DOMAINS.get(code);
        return code;
    }

    /** Small helper to build an insertion-ordered map from key/value pairs. */
    private static Map<String, String> orderedMap(String... kv) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
        return map;
    }
}
