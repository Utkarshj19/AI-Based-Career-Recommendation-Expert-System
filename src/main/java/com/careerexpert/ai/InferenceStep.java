package com.careerexpert.ai;

import java.util.LinkedHashMap;
import java.util.Map;

/*
 * ============================================================================
 *  Module owner : Kartik Kumar (992510170028)
 *  Topic        : Logical Inference - one step of the forward-chaining trace
 * ============================================================================
 *
 * Records that, in a given iteration, a rule fired with a given variable
 * substitution and produced a NEW fact. The list of steps is the
 * "proof" shown to the user on the AI Reasoning screen.
 */
public class InferenceStep {

    private final int iteration;
    private final Rule rule;
    private final Map<String, String> bindings;
    private final Predicate derivedFact;

    public InferenceStep(int iteration, Rule rule, Map<String, String> bindings, Predicate derivedFact) {
        this.iteration = iteration;
        this.rule = rule;
        this.bindings = new LinkedHashMap<>(bindings);
        this.derivedFact = derivedFact;
    }

    public int getIteration() { return iteration; }
    public Rule getRule() { return rule; }
    public Map<String, String> getBindings() { return bindings; }
    public Predicate getDerivedFact() { return derivedFact; }

    /** Substitution in the textbook form {?s/Rahul, ?l/Java}. */
    public String bindingsText() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, String> e : bindings.entrySet()) {
            if (!first) sb.append(", ");
            sb.append(e.getKey()).append("/").append(e.getValue());
            first = false;
        }
        return sb.append("}").toString();
    }

    @Override
    public String toString() {
        return "Iteration " + iteration + " | " + rule.getId() + " fired with " + bindingsText()
                + "  =>  " + derivedFact;
    }
}
