package com.careerexpert.test;

import com.careerexpert.ai.AgentResult;
import com.careerexpert.ai.CareerAgent;
import com.careerexpert.ai.CareerRecommendation;
import com.careerexpert.ai.InferenceEngine;
import com.careerexpert.ai.InferenceStep;
import com.careerexpert.ai.KnowledgeBase;
import com.careerexpert.ai.Predicate;
import com.careerexpert.ai.Rule;
import com.careerexpert.db.DatabaseManager;
import com.careerexpert.db.KnowledgeBaseLoader;
import com.careerexpert.db.RecommendationDAO;
import com.careerexpert.db.StudentDAO;
import com.careerexpert.model.SampleData;
import com.careerexpert.model.StudentProfile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * ============================================================================
 *  Module owner : Utkarsh Jaiswal (992510170018)
 *  Topic        : Integration and testing
 * ============================================================================
 *
 * Console test that checks the whole pipeline WITHOUT the GUI:
 *   database creation -> knowledge base loading -> unification ->
 *   forward chaining -> expert system scoring -> saving results.
 *
 * Run it in IntelliJ: right-click SystemTest -> Run 'SystemTest.main()'.
 * It prints PASS / FAIL for every check and a summary at the end.
 */
public class SystemTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("=== AI-Based Career Recommendation Expert System : System Test ===\n");

        // 1. Database
        DatabaseManager.initialize();
        check("careers table has 8 careers", DatabaseManager.countRows("careers") == 8);
        check("skills table is filled", DatabaseManager.countRows("skills") > 0);
        check("career_rules table has 26 rules", DatabaseManager.countRows("career_rules") == 26);

        // 2. Knowledge base loaded from database
        KnowledgeBase kb = KnowledgeBaseLoader.load();
        check("KB loaded 8 careers from DB", kb.getCareers().size() == 8);
        check("KB loaded 26 rules from DB", kb.getRules().size() == 26);

        // 3. Unification
        Map<String, String> theta = InferenceEngine.unify(Predicate.parse("Knows(?s, ?l)"),
                Predicate.parse("Knows(Rahul, Java)"), new HashMap<>());
        check("unify Knows(?s,?l) with Knows(Rahul,Java) gives {?s/Rahul, ?l/Java}",
                theta != null && "Rahul".equals(theta.get("?s")) && "Java".equals(theta.get("?l")));
        Map<String, String> bound = new HashMap<>();
        bound.put("?s", "Priya");
        check("unify fails when ?s is already bound to another constant",
                InferenceEngine.unify(Predicate.parse("Knows(?s, Java)"),
                        Predicate.parse("Knows(Rahul, Java)"), bound) == null);

        // 4. Agent + forward chaining + expert system on every sample student
        CareerAgent agent = new CareerAgent(kb);
        List<StudentProfile> samples = SampleData.samples();

        AgentResult rahul = agent.run(samples.get(0));
        printResult(rahul);
        check("Rahul: R1 derives Knows(RahulSharma, Programming)",
                derived(rahul, "Knows(RahulSharma, Programming)"));
        check("Rahul: chain reaches StronglyRecommend(RahulSharma, SoftwareDeveloper)",
                derived(rahul, "StronglyRecommend(RahulSharma, SoftwareDeveloper)"));
        check("Rahul: top career is Software Developer",
                top(rahul).equals("SoftwareDeveloper"));
        check("Rahul: multiple recommendations returned", rahul.getRecommendations().size() >= 3);

        AgentResult priya = agent.run(samples.get(1));
        printResult(priya);
        check("Priya: top career is Data Analyst", top(priya).equals("DataAnalyst"));
        check("Priya: AI/ML rule R23 NOT fired (needs high problem solving)",
                !derived(priya, "SuitableFor(PriyaVerma, AIMLEngineer)"));
        check("Priya: Quantitative background derived by R3",
                derived(priya, "HasBackground(PriyaVerma, Quantitative)"));

        AgentResult aman = agent.run(samples.get(2));
        printResult(aman);
        check("Aman: top career is Cybersecurity Analyst", top(aman).equals("CybersecurityAnalyst"));
        check("Aman: R16 chains Infrastructure -> CloudComputing foundation",
                derived(aman, "HasFoundation(AmanGupta, CloudComputing)"));
        check("Aman: Cloud Engineer is Recommended (not preferred domain)",
                statusOf(aman, "CloudEngineer").equals(CareerRecommendation.STATUS_RECOMMENDED));

        AgentResult neha = agent.run(samples.get(3));
        printResult(neha);
        check("Neha: top career is UI/UX Designer", top(neha).equals("UIUXDesigner"));
        check("Neha: Web Developer suitable but education not matched",
                statusOf(neha, "WebDeveloper").equals(CareerRecommendation.STATUS_SUITABLE));

        // 5. Scores are always between 0 and 100 and sorted
        boolean scoresOk = true;
        for (AgentResult r : List.of(rahul, priya, aman, neha)) {
            int prev = 101;
            for (CareerRecommendation c : r.getRecommendations()) {
                if (c.getScore() < 0 || c.getScore() > 100 || c.getScore() > prev) scoresOk = false;
                prev = c.getScore();
            }
        }
        check("scores are within 0-100 and ranked in descending order", scoresOk);

        // 6. Working memory is reset between students (no leftover facts)
        check("working memory reset: no RahulSharma facts after Neha's run",
                !kb.ask(Predicate.parse("Student(RahulSharma)")));

        // 7. Saving to the database
        int before = DatabaseManager.countRows("recommendations");
        int id = StudentDAO.saveStudent(rahul.getProfile());
        RecommendationDAO.saveRecommendations(id, rahul.getRecommendations());
        check("student saved with id " + id, id > 0);
        check("recommendations saved",
                DatabaseManager.countRows("recommendations") == before + rahul.getRecommendations().size());
        check("history query returns the saved student", !RecommendationDAO.loadHistory().isEmpty());

        System.out.println("\n=== RESULT: " + passed + " passed, " + failed + " failed ===");
        if (failed > 0) System.exit(1);
    }

    private static boolean derived(AgentResult r, String fact) {
        for (InferenceStep s : r.getSteps()) {
            if (s.getDerivedFact().toString().equals(fact)) return true;
        }
        return false;
    }

    private static String top(AgentResult r) {
        return r.getRecommendations().get(0).getCareer().getCode();
    }

    private static String statusOf(AgentResult r, String code) {
        for (CareerRecommendation c : r.getRecommendations()) {
            if (c.getCareer().getCode().equals(code)) return c.getStatus();
        }
        return "not listed";
    }

    private static void printResult(AgentResult r) {
        System.out.println("--- " + r.getProfile().getName() + " ---");
        for (String line : r.getAgentLog()) System.out.println("  " + line);
        for (InferenceStep s : r.getSteps()) System.out.println("    " + s);
        for (CareerRecommendation c : r.getRecommendations()) {
            System.out.printf("  #%d %-22s %3d%%  %s%n", c.getRank(), c.getCareer().getName(),
                    c.getScore(), c.getStatus());
        }
        long fired = r.getRuleEvaluations().stream().filter(e -> e.isFired()).count();
        System.out.println("  rules fired: " + fired + "/" + r.getRules().size());
        for (Rule rule : r.getRules()) {
            if (rule.getConditions().isEmpty()) System.out.println("  EMPTY RULE " + rule.getId());
        }
        System.out.println();
    }

    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok) passed++; else failed++;
    }
}
