package com.careerexpert.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/*
 * ============================================================================
 *  Module owner : Kartik Kumar (992510170028)
 *  Topic        : First Order Logic - definite clauses (IF-THEN rules)
 * ============================================================================
 *
 * A Rule is a definite clause written as:
 *
 *      Condition1 AND Condition2 AND ... AND ConditionN  =>  Conclusion
 *
 * Every variable is implicitly universally quantified, so
 *
 *      Knows(?s, ?l) AND ProgrammingLanguage(?l) => Knows(?s, Programming)
 *
 * means: FOR ALL s, l : Knows(s, l) AND ProgrammingLanguage(l) -> Knows(s, Programming)
 *
 * Rule types used in this project:
 *   DERIVATION      - derives intermediate facts (background, foundations, ...)
 *   CAREER          - concludes SuitableFor(student, career)
 *   RECOMMENDATION  - concludes Recommend(...) / StronglyRecommend(...)
 */
public class Rule {

    public static final String TYPE_DERIVATION = "DERIVATION";
    public static final String TYPE_CAREER = "CAREER";
    public static final String TYPE_RECOMMENDATION = "RECOMMENDATION";

    private final String id;
    private final String type;
    private final String careerCode;   // only for CAREER rules, otherwise null
    private final List<Predicate> conditions;
    private final Predicate conclusion;
    private final String explanation;  // plain English meaning of the rule

    public Rule(String id, String type, String careerCode,
                List<Predicate> conditions, Predicate conclusion, String explanation) {
        this.id = id;
        this.type = type;
        this.careerCode = careerCode;
        this.conditions = Collections.unmodifiableList(new ArrayList<>(conditions));
        this.conclusion = conclusion;
        this.explanation = explanation;
        validate();
    }

    /**
     * Builds a rule from text, e.g.
     *   conditionsText = "Knows(?s, Java) AND GoodAt(?s, ProblemSolving)"
     *   conclusionText = "SuitableFor(?s, SoftwareDeveloper)"
     * This is the format stored in the career_rules database table.
     */
    public static Rule fromText(String id, String type, String careerCode,
                                String conditionsText, String conclusionText, String explanation) {
        List<Predicate> conds = new ArrayList<>();
        for (String part : conditionsText.split("\\s+AND\\s+")) {
            conds.add(Predicate.parse(part));
        }
        return new Rule(id, type, careerCode, conds, Predicate.parse(conclusionText), explanation);
    }

    /**
     * Safety check: every variable in the conclusion must also appear in a condition,
     * otherwise forward chaining could produce a non-ground (invalid) fact.
     */
    private void validate() {
        if (conditions.isEmpty()) {
            throw new IllegalArgumentException("Rule " + id + " has no conditions");
        }
        Set<String> condVars = new LinkedHashSet<>();
        for (Predicate c : conditions) {
            for (String a : c.getArgs()) {
                if (Predicate.isVariable(a)) condVars.add(a);
            }
        }
        for (String a : conclusion.getArgs()) {
            if (Predicate.isVariable(a) && !condVars.contains(a)) {
                throw new IllegalArgumentException("Rule " + id + ": variable " + a
                        + " appears in the conclusion but not in any condition");
            }
        }
    }

    public String getId() { return id; }
    public String getType() { return type; }
    public String getCareerCode() { return careerCode; }
    public List<Predicate> getConditions() { return conditions; }
    public Predicate getConclusion() { return conclusion; }
    public String getExplanation() { return explanation; }

    /** Conditions joined with AND - the same text stored in the database. */
    public String conditionsAsText() {
        List<String> parts = new ArrayList<>();
        for (Predicate p : conditions) parts.add(p.toString());
        return String.join(" AND ", parts);
    }

    /** Readable FOL form, e.g. "R12: A(?s) AND B(?s) => C(?s)". */
    @Override
    public String toString() {
        return id + ": " + conditionsAsText() + "  =>  " + conclusion;
    }
}
