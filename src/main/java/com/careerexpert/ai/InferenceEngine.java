package com.careerexpert.ai;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * ============================================================================
 *  Module owner : Kartik Kumar (992510170028)
 *  Topic        : Logical Inference - Forward Chaining with Unification
 * ============================================================================
 *
 * FORWARD CHAINING ALGORITHM (data-driven reasoning)
 * --------------------------------------------------
 *   repeat
 *       newFactAdded = false
 *       for each rule  (C1 AND C2 AND ... AND Cn => Q)  in the KB
 *           for each substitution theta that makes ALL Ci match known facts
 *               q = SUBST(theta, Q)
 *               if q is not already known
 *                   TELL(q) ; record the step ; newFactAdded = true
 *   until newFactAdded == false      (fixed point reached - nothing new can be derived)
 *
 * UNIFICATION
 * -----------
 *   unify(Knows(?s, ?l), Knows(Rahul, Java), {})  =>  {?s/Rahul, ?l/Java}
 *   A variable already bound must match the same constant again, so
 *   Knows(?s, ?l) AND ProgrammingLanguage(?l) only succeeds when the SAME ?l
 *   satisfies both conditions.
 */
public class InferenceEngine {

    /** Safety limit - our rule set always stops after a few iterations. */
    private static final int MAX_ITERATIONS = 50;

    private final KnowledgeBase kb;
    private final List<InferenceStep> steps = new ArrayList<>();
    private int iterationCount;

    public InferenceEngine(KnowledgeBase kb) {
        this.kb = kb;
    }

    /**
     * Runs forward chaining until no new fact can be derived.
     * @return the ordered list of inference steps (the reasoning trace)
     */
    public List<InferenceStep> forwardChain() {
        steps.clear();
        iterationCount = 0;
        boolean newFactAdded = true;

        while (newFactAdded && iterationCount < MAX_ITERATIONS) {
            newFactAdded = false;
            iterationCount++;

            // Work on a snapshot of the facts known at the start of this iteration.
            List<Predicate> knownFacts = new ArrayList<>(kb.getFacts());

            for (Rule rule : kb.getRules()) {
                List<Map<String, String>> substitutions = new ArrayList<>();
                findSubstitutions(rule.getConditions(), 0, new HashMap<>(), knownFacts, substitutions);

                for (Map<String, String> theta : substitutions) {
                    Predicate newFact = rule.getConclusion().substitute(theta);
                    // TELL returns true only if the fact is genuinely new
                    if (kb.tell(newFact, "Derived by " + rule.getId())) {
                        steps.add(new InferenceStep(iterationCount, rule, theta, newFact));
                        newFactAdded = true;
                    }
                }
            }
        }
        return steps;
    }

    /**
     * Recursively finds every substitution that satisfies conditions[index..end].
     * This is a simple backtracking search: for the current condition, try every
     * fact that unifies with it, then continue with the next condition.
     */
    private void findSubstitutions(List<Predicate> conditions, int index, Map<String, String> theta,
                                   Collection<Predicate> knownFacts, List<Map<String, String>> results) {
        if (index == conditions.size()) {
            results.add(new LinkedHashMap<>(theta));   // all conditions satisfied
            return;
        }
        Predicate condition = conditions.get(index);
        for (Predicate fact : knownFacts) {
            Map<String, String> extended = unify(condition, fact, theta);
            if (extended != null) {
                findSubstitutions(conditions, index + 1, extended, knownFacts, results);
            }
        }
    }

    /**
     * Unifies a pattern (may contain variables) with a ground fact.
     * @return the extended substitution, or null if they cannot be unified.
     */
    public static Map<String, String> unify(Predicate pattern, Predicate fact, Map<String, String> theta) {
        if (!pattern.getName().equals(fact.getName())
                || pattern.getArgs().size() != fact.getArgs().size()) {
            return null;
        }
        Map<String, String> result = new LinkedHashMap<>(theta);
        for (int i = 0; i < pattern.getArgs().size(); i++) {
            String p = pattern.getArgs().get(i);
            String f = fact.getArgs().get(i);
            if (Predicate.isVariable(p)) {
                String bound = result.get(p);
                if (bound == null) {
                    result.put(p, f);            // bind the variable
                } else if (!bound.equals(f)) {
                    return null;                 // already bound to a different constant
                }
            } else if (!p.equals(f)) {
                return null;                     // two different constants
            }
        }
        return result;
    }

    /**
     * Explains one rule for a particular student (called after forward chaining).
     * ?s is fixed to the student's constant, then:
     *  - if a full substitution exists, the rule fired and every condition is shown satisfied
     *  - otherwise every condition is checked on its own to show what is missing.
     */
    public RuleEvaluation evaluateRule(Rule rule, String studentConstant) {
        Map<String, String> start = new HashMap<>();
        start.put("?s", studentConstant);
        List<Predicate> knownFacts = new ArrayList<>(kb.getFacts());

        List<Map<String, String>> substitutions = new ArrayList<>();
        findSubstitutions(rule.getConditions(), 0, start, knownFacts, substitutions);

        RuleEvaluation eval = new RuleEvaluation(rule, !substitutions.isEmpty());
        if (!substitutions.isEmpty()) {
            // Show every satisfied condition (all substitutions, without duplicates)
            Set<String> satisfied = new LinkedHashSet<>();
            Set<String> conclusions = new LinkedHashSet<>();
            for (Map<String, String> theta : substitutions) {
                for (Predicate c : rule.getConditions()) {
                    satisfied.add(c.substitute(theta).toString());
                }
                conclusions.add(rule.getConclusion().substitute(theta).toString());
            }
            eval.getSatisfied().addAll(satisfied);
            eval.getConclusions().addAll(conclusions);
        } else {
            for (Predicate c : rule.getConditions()) {
                Predicate instantiated = c.substitute(start);
                boolean exists = false;
                for (Predicate fact : knownFacts) {
                    if (unify(instantiated, fact, new HashMap<>()) != null) {
                        exists = true;
                        break;
                    }
                }
                if (exists) {
                    eval.getSatisfied().add(instantiated.toString());
                } else {
                    eval.getNotSatisfied().add(instantiated.toString());
                }
            }
        }
        return eval;
    }

    public List<InferenceStep> getSteps() { return steps; }
    public int getIterationCount() { return iterationCount; }
}
