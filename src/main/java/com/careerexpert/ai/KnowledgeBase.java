package com.careerexpert.ai;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * ============================================================================
 *  Module owner : Kartik Kumar (992510170028)
 *  Topic        : Knowledge Base (KB)
 * ============================================================================
 *
 * The knowledge base has two parts:
 *
 *  1. Permanent knowledge (loaded from the SQLite database)
 *       - career profiles
 *       - FOL rules
 *       - background facts, e.g. ProgrammingLanguage(Java), ComputingDegree(MCA),
 *         CareerDomain(DataAnalyst, DataAnalytics), AcceptsBackground(DataAnalyst, Quantitative)
 *
 *  2. Working memory (cleared for every new student)
 *       - facts TELLed by the agent about the student
 *       - facts DERIVED by the inference engine
 *
 * The agent communicates with the KB through TELL (add a fact) and ASK (query a fact),
 * exactly as in the classic knowledge-based agent model.
 */
public class KnowledgeBase {

    /** Where a fact came from (shown on the reasoning screen). */
    public static final String SOURCE_BACKGROUND = "Background knowledge";
    public static final String SOURCE_STUDENT = "Student input";

    private final Map<String, Career> careers = new LinkedHashMap<>();
    private final List<Rule> rules = new ArrayList<>();
    private final Set<String> programmingLanguages = new LinkedHashSet<>();

    /** Working memory: fact -> source. LinkedHashMap keeps insertion order for display. */
    private final Map<Predicate, String> facts = new LinkedHashMap<>();

    // ------------------------- building the KB -------------------------

    public void addCareer(Career career) {
        careers.put(career.getCode(), career);
    }

    public void addRule(Rule rule) {
        rules.add(rule);
    }

    public void addProgrammingLanguage(String code) {
        programmingLanguages.add(code);
    }

    /**
     * Generates the permanent background facts from the career data,
     * the degree classification and the list of programming languages.
     */
    public List<Predicate> buildBackgroundFacts() {
        List<Predicate> bg = new ArrayList<>();
        for (String lang : programmingLanguages) {
            bg.add(new Predicate("ProgrammingLanguage", lang));
        }
        for (String q : KnowledgeBaseData.COMPUTING_DEGREES) {
            bg.add(new Predicate("ComputingDegree", q));
        }
        for (String q : KnowledgeBaseData.QUANTITATIVE_DEGREES) {
            bg.add(new Predicate("QuantitativeDegree", q));
        }
        for (String q : KnowledgeBaseData.CREATIVE_DEGREES) {
            bg.add(new Predicate("CreativeDegree", q));
        }
        for (Career c : careers.values()) {
            bg.add(new Predicate("CareerDomain", c.getCode(), c.getDomain()));
            for (String b : c.getAcceptedBackgrounds()) {
                bg.add(new Predicate("AcceptsBackground", c.getCode(), b));
            }
        }
        return bg;
    }

    // ------------------------- working memory -------------------------

    /** Clears working memory and re-loads only the background facts. */
    public void resetWorkingMemory() {
        facts.clear();
        for (Predicate p : buildBackgroundFacts()) {
            facts.put(p, SOURCE_BACKGROUND);
        }
    }

    /**
     * TELL: adds a ground fact to working memory.
     * @return true if the fact is new, false if it was already known.
     */
    public boolean tell(Predicate fact, String source) {
        if (!fact.isGround()) {
            throw new IllegalArgumentException("Only ground facts can be stored: " + fact);
        }
        if (facts.containsKey(fact)) {
            return false;
        }
        facts.put(fact, source);
        return true;
    }

    /** ASK: is this ground fact known (given or derived)? */
    public boolean ask(Predicate fact) {
        return facts.containsKey(fact);
    }

    /** All facts currently in working memory. */
    public Collection<Predicate> getFacts() {
        return new ArrayList<>(facts.keySet());
    }

    /** Facts that came from a given source (e.g. SOURCE_STUDENT). */
    public List<Predicate> getFactsFromSource(String source) {
        List<Predicate> list = new ArrayList<>();
        for (Map.Entry<Predicate, String> e : facts.entrySet()) {
            if (e.getValue().equals(source)) list.add(e.getKey());
        }
        return list;
    }

    public String getSource(Predicate fact) {
        return facts.get(fact);
    }

    // ------------------------- getters -------------------------

    public List<Rule> getRules() { return rules; }
    public Collection<Career> getCareers() { return careers.values(); }
    public Career getCareer(String code) { return careers.get(code); }
    public Set<String> getProgrammingLanguages() { return programmingLanguages; }

    /** Returns the CAREER-type rule for a career, or null. */
    public Rule getCareerRule(String careerCode) {
        for (Rule r : rules) {
            if (Rule.TYPE_CAREER.equals(r.getType()) && careerCode.equals(r.getCareerCode())) {
                return r;
            }
        }
        return null;
    }
}
