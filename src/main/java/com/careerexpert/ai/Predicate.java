package com.careerexpert.ai;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/*
 * ============================================================================
 *  Module owner : Kartik Kumar (992510170028)
 *  Topic        : First Order Logic (FOL) - atomic sentences
 * ============================================================================
 *
 * A Predicate is an atomic FOL sentence such as
 *
 *      Knows(Rahul, Java)          <- ground fact (only constants)
 *      Knows(?s, ?lang)            <- pattern used inside a rule (has variables)
 *
 * Terms starting with '?' are VARIABLES; all other terms are CONSTANTS.
 * The class supports:
 *   - parsing from text           Predicate.parse("Knows(?s, Java)")
 *   - substitution of variables   p.substitute({?s -> Rahul})  => Knows(Rahul, Java)
 *   - equality / hashing so ground facts can be stored in a HashSet
 */
public class Predicate {

    private final String name;
    private final List<String> args;

    public Predicate(String name, String... args) {
        this(name, Arrays.asList(args));
    }

    public Predicate(String name, List<String> args) {
        this.name = name.trim();
        List<String> cleaned = new ArrayList<>();
        for (String a : args) {
            cleaned.add(a.trim());
        }
        this.args = Collections.unmodifiableList(cleaned);
    }

    public String getName() { return name; }
    public List<String> getArgs() { return args; }

    /** True if the term is a variable (starts with '?'). */
    public static boolean isVariable(String term) {
        return term.startsWith("?");
    }

    /** A ground predicate contains no variables - only ground predicates can be facts. */
    public boolean isGround() {
        for (String a : args) {
            if (isVariable(a)) return false;
        }
        return true;
    }

    /**
     * Replaces every variable that has a value in the binding map.
     * Variables without a binding are left unchanged.
     */
    public Predicate substitute(Map<String, String> bindings) {
        List<String> newArgs = new ArrayList<>();
        for (String a : args) {
            if (isVariable(a) && bindings.containsKey(a)) {
                newArgs.add(bindings.get(a));
            } else {
                newArgs.add(a);
            }
        }
        return new Predicate(name, newArgs);
    }

    /**
     * Parses text like "Knows(?s, Java)" into a Predicate.
     * Throws IllegalArgumentException on bad syntax so broken rules are noticed early.
     */
    public static Predicate parse(String text) {
        String t = text.trim();
        int open = t.indexOf('(');
        int close = t.lastIndexOf(')');
        if (open <= 0 || close != t.length() - 1 || close < open) {
            throw new IllegalArgumentException("Invalid predicate syntax: " + text);
        }
        String name = t.substring(0, open);
        String inside = t.substring(open + 1, close).trim();
        if (inside.isEmpty()) {
            throw new IllegalArgumentException("Predicate has no arguments: " + text);
        }
        return new Predicate(name, Arrays.asList(inside.split(",")));
    }

    @Override
    public String toString() {
        return name + "(" + String.join(", ", args) + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Predicate)) return false;
        Predicate p = (Predicate) o;
        return name.equals(p.name) && args.equals(p.args);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, args);
    }
}
