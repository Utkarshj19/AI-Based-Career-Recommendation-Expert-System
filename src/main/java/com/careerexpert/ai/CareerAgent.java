package com.careerexpert.ai;

import com.careerexpert.model.StudentProfile;

import java.util.ArrayList;
import java.util.List;

/*
 * ============================================================================
 *  Module owner : Kartik Kumar (992510170028)
 *  Topic        : Knowledge-Based Agent
 * ============================================================================
 *
 * The agent follows the textbook knowledge-based agent cycle:
 *
 *   1. PERCEIVE  - receive the student's details (the percept)
 *   2. TELL      - convert the percept into FOL facts and store them in the KB
 *   3. REASON    - run the forward-chaining inference engine on the KB
 *   4. ASK       - query the KB through the expert system for career conclusions
 *   5. ACT       - return ranked career recommendations
 *   6. EXPLAIN   - evaluate every rule so the user can see WHY
 *
 * Nothing is hard-coded for particular students: every recommendation comes
 * from the facts the student entered plus the rules in the knowledge base.
 */
public class CareerAgent {

    private final KnowledgeBase kb;

    public CareerAgent(KnowledgeBase kb) {
        this.kb = kb;
    }

    /** Runs the full agent cycle for one student. */
    public AgentResult run(StudentProfile profile) {
        String s = profile.getFolConstant();
        AgentResult result = new AgentResult(profile, s);
        List<String> log = result.getAgentLog();

        // ---------------- 1. PERCEIVE ----------------
        log.add("PERCEIVE : received assessment of '" + profile.getName() + "' (FOL constant: " + s + ")");

        // Start from a clean working memory containing only background knowledge
        kb.resetWorkingMemory();
        result.getBackgroundFacts().addAll(kb.getFactsFromSource(KnowledgeBase.SOURCE_BACKGROUND));
        log.add("KB       : loaded " + kb.getRules().size() + " rules, " + kb.getCareers().size()
                + " careers and " + result.getBackgroundFacts().size() + " background facts");

        // ---------------- 2. TELL ----------------
        List<Predicate> facts = perceptToFacts(profile, s);
        for (Predicate f : facts) {
            kb.tell(f, KnowledgeBase.SOURCE_STUDENT);
        }
        result.getStudentFacts().addAll(kb.getFactsFromSource(KnowledgeBase.SOURCE_STUDENT));
        log.add("TELL     : converted the form into " + result.getStudentFacts().size() + " student facts");

        // ---------------- 3. REASON (forward chaining) ----------------
        InferenceEngine engine = new InferenceEngine(kb);
        List<InferenceStep> steps = engine.forwardChain();
        result.getSteps().addAll(steps);
        result.setIterations(engine.getIterationCount());
        log.add("REASON   : forward chaining derived " + steps.size() + " new facts in "
                + engine.getIterationCount() + " iterations (fixed point reached)");

        // ---------------- 4 & 5. ASK + ACT ----------------
        ExpertSystem expert = new ExpertSystem(kb);
        result.getRecommendations().addAll(expert.recommend(s));
        log.add("ASK/ACT  : expert system scored " + kb.getCareers().size() + " careers and returned "
                + result.getRecommendations().size() + " ranked recommendations");

        // ---------------- 6. EXPLAIN ----------------
        result.getRules().addAll(kb.getRules());
        for (Rule r : kb.getRules()) {
            result.getRuleEvaluations().add(engine.evaluateRule(r, s));
        }
        log.add("EXPLAIN  : " + result.getFiredRuleCount() + " of " + kb.getRules().size()
                + " rules were triggered for this student");

        return result;
    }

    /**
     * Converts the student's form data into ground FOL facts.
     *   Name                   -> Student(s)
     *   each language/skill    -> Knows(s, X)
     *   each interest          -> InterestedIn(s, X)
     *   qualification          -> HasQualification(s, Q)
     *   problem-solving level  -> ProblemSolvingLevel(s, High|Medium|Low)
     *   preferred domain       -> Prefers(s, D)
     */
    public static List<Predicate> perceptToFacts(StudentProfile p, String s) {
        List<Predicate> facts = new ArrayList<>();
        facts.add(new Predicate("Student", s));
        if (p.getQualification() != null) {
            facts.add(new Predicate("HasQualification", s, p.getQualification()));
        }
        for (String skill : p.getAllSkills()) {
            facts.add(new Predicate("Knows", s, skill));
        }
        for (String interest : p.getInterests()) {
            facts.add(new Predicate("InterestedIn", s, interest));
        }
        if (p.getProblemSolving() != null) {
            facts.add(new Predicate("ProblemSolvingLevel", s, p.getProblemSolving()));
        }
        if (p.getPreferredDomain() != null) {
            facts.add(new Predicate("Prefers", s, p.getPreferredDomain()));
        }
        return facts;
    }
}
