package com.careerexpert.ai;

import java.util.ArrayList;
import java.util.List;

/*
 * ============================================================================
 *  Module owner : Kartik Kumar (992510170028)
 *  Topic        : Logical Inference - explanation of one rule
 * ============================================================================
 *
 * After forward chaining finishes, every rule is checked once more for the
 * current student so the explanation screen can show:
 *   - whether the rule fired (was triggered)
 *   - which conditions were satisfied
 *   - which conditions were NOT satisfied
 */
public class RuleEvaluation {

    private final Rule rule;
    private final boolean fired;
    private final List<String> satisfied = new ArrayList<>();
    private final List<String> notSatisfied = new ArrayList<>();
    private final List<String> conclusions = new ArrayList<>();

    public RuleEvaluation(Rule rule, boolean fired) {
        this.rule = rule;
        this.fired = fired;
    }

    public Rule getRule() { return rule; }
    public boolean isFired() { return fired; }
    public List<String> getSatisfied() { return satisfied; }
    public List<String> getNotSatisfied() { return notSatisfied; }
    /** Ground conclusions produced by this rule for the student (empty if not fired). */
    public List<String> getConclusions() { return conclusions; }
}
