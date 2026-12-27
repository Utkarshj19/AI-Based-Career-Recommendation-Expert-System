package com.careerexpert.ai;

import com.careerexpert.model.StudentProfile;

import java.util.ArrayList;
import java.util.List;

/*
 * ============================================================================
 *  Module owner : Kartik Kumar (992510170028)
 *  Topic        : Knowledge-Based Agent - everything the agent produced
 * ============================================================================
 *
 * Returned by CareerAgent.run(...). The UI reads this object to fill the
 * Results screen and the AI Reasoning Explanation screen, and the database
 * layer saves the recommendations from it.
 */
public class AgentResult {

    private final StudentProfile profile;
    private final String studentConstant;
    private final List<String> agentLog = new ArrayList<>();
    private final List<Predicate> studentFacts = new ArrayList<>();
    private final List<Predicate> backgroundFacts = new ArrayList<>();
    private final List<Rule> rules = new ArrayList<>();
    private final List<InferenceStep> steps = new ArrayList<>();
    private final List<RuleEvaluation> ruleEvaluations = new ArrayList<>();
    private final List<CareerRecommendation> recommendations = new ArrayList<>();
    private int iterations;

    public AgentResult(StudentProfile profile, String studentConstant) {
        this.profile = profile;
        this.studentConstant = studentConstant;
    }

    public StudentProfile getProfile() { return profile; }
    public String getStudentConstant() { return studentConstant; }
    public List<String> getAgentLog() { return agentLog; }
    public List<Predicate> getStudentFacts() { return studentFacts; }
    public List<Predicate> getBackgroundFacts() { return backgroundFacts; }
    public List<Rule> getRules() { return rules; }
    public List<InferenceStep> getSteps() { return steps; }
    public List<RuleEvaluation> getRuleEvaluations() { return ruleEvaluations; }
    public List<CareerRecommendation> getRecommendations() { return recommendations; }
    public int getIterations() { return iterations; }
    public void setIterations(int iterations) { this.iterations = iterations; }

    /** Number of rules that fired at least once for this student. */
    public int getFiredRuleCount() {
        int n = 0;
        for (RuleEvaluation e : ruleEvaluations) {
            if (e.isFired()) n++;
        }
        return n;
    }
}
