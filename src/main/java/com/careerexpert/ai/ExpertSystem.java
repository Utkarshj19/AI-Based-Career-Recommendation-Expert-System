package com.careerexpert.ai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/*
 * ============================================================================
 *  Module owner : Kartik Kumar (992510170028)
 *  Topic        : Expert System - career recommendation logic
 * ============================================================================
 *
 * Runs AFTER forward chaining. For every career in the knowledge base it ASKs
 * the knowledge base which facts are true and calculates a transparent
 * suitability score from ACTUAL matched criteria (no random numbers, no ML):
 *
 *   Criterion                                         Max points
 *   ------------------------------------------------  ----------
 *   Required skills      (matched / required x 50)        50
 *   Interests            (main interest 15 + related 5)   20
 *   Education            HasBackground(s, accepted b)     10
 *   Problem solving      GoodAt = 10, CompetentAt = 5     10
 *   Preferred domain     Prefers(s, careerDomain)         10
 *                                                       -----
 *                                                        100
 *
 * The logical STATUS comes from the conclusions derived by the inference engine:
 *   StronglyRecommend(s, c)  -> "Strongly Recommended"
 *   Recommend(s, c)          -> "Recommended"
 *   SuitableFor(s, c)        -> "Suitable (education not matched)"
 *   none of these            -> "Partial Match"
 */
public class ExpertSystem {

    /** Careers below this score are hidden unless needed to show at least MIN_RESULTS. */
    public static final int MIN_SCORE_TO_SHOW = 25;
    public static final int MIN_RESULTS = 3;

    private final KnowledgeBase kb;

    public ExpertSystem(KnowledgeBase kb) {
        this.kb = kb;
    }

    /** Evaluates every career and returns the ranked list of recommendations. */
    public List<CareerRecommendation> recommend(String student) {
        List<CareerRecommendation> all = new ArrayList<>();
        for (Career career : kb.getCareers()) {
            all.add(evaluateCareer(student, career));
        }

        // Rank: highest score first; ties broken by logical status strength, then name
        all.sort(Comparator.comparingInt(CareerRecommendation::getScore).reversed()
                .thenComparing(Comparator.comparingInt(CareerRecommendation::statusStrength).reversed())
                .thenComparing(r -> r.getCareer().getName()));

        List<CareerRecommendation> shown = new ArrayList<>();
        for (CareerRecommendation r : all) {
            if (r.getScore() >= MIN_SCORE_TO_SHOW || shown.size() < MIN_RESULTS) {
                shown.add(r);
            }
        }
        for (int i = 0; i < shown.size(); i++) {
            shown.get(i).setRank(i + 1);
        }
        return shown;
    }

    /** Calculates the score, skills and reason for one career. */
    private CareerRecommendation evaluateCareer(String s, Career career) {
        CareerRecommendation rec = new CareerRecommendation(career);

        // 1. Required skills: ASK Knows(s, skill) for each required skill
        int matched = 0;
        for (String skill : career.getRequiredSkills()) {
            if (kb.ask(new Predicate("Knows", s, skill))) {
                matched++;
                rec.getMatchedSkills().add(KnowledgeBaseData.label(skill));
            } else {
                rec.getMissingSkills().add(KnowledgeBaseData.label(skill));
            }
        }
        int required = career.getRequiredSkills().size();
        rec.setSkillScore(required == 0 ? 0 : Math.round(matched * 50f / required));

        // 2. Interests: first listed interest is the main one
        List<String> interests = career.getRelevantInterests();
        int interestPts = 0;
        List<String> matchedInterests = new ArrayList<>();
        for (int i = 0; i < interests.size(); i++) {
            if (kb.ask(new Predicate("InterestedIn", s, interests.get(i)))) {
                matchedInterests.add(KnowledgeBaseData.label(interests.get(i)));
                interestPts += (i == 0) ? 15 : 5;   // main interest 15 points, related interest 5
            }
        }
        rec.setInterestScore(Math.min(20, interestPts));

        // 3. Education: ASK HasBackground(s, b) for an accepted background b (derived by R2-R4)
        String matchedBackground = null;
        for (String b : career.getAcceptedBackgrounds()) {
            if (kb.ask(new Predicate("HasBackground", s, b))) {
                matchedBackground = b;
                break;
            }
        }
        rec.setEducationScore(matchedBackground != null ? 10 : 0);

        // 4. Problem solving: derived by R5-R7
        boolean good = kb.ask(new Predicate("GoodAt", s, "ProblemSolving"));
        boolean competent = kb.ask(new Predicate("CompetentAt", s, "ProblemSolving"));
        rec.setProblemScore(good ? 10 : (competent ? 5 : 0));

        // 5. Preferred domain
        boolean domainMatch = kb.ask(new Predicate("Prefers", s, career.getDomain()));
        rec.setDomainScore(domainMatch ? 10 : 0);

        // Logical status from the inference engine's conclusions
        String c = career.getCode();
        if (kb.ask(new Predicate("StronglyRecommend", s, c))) {
            rec.setStatus(CareerRecommendation.STATUS_STRONG);
        } else if (kb.ask(new Predicate("Recommend", s, c))) {
            rec.setStatus(CareerRecommendation.STATUS_RECOMMENDED);
        } else if (kb.ask(new Predicate("SuitableFor", s, c))) {
            rec.setStatus(CareerRecommendation.STATUS_SUITABLE);
        } else {
            rec.setStatus(CareerRecommendation.STATUS_PARTIAL);
        }

        // Skills to learn = missing required skills first, then the career's advanced topics
        for (String m : rec.getMissingSkills()) {
            rec.getSkillsToLearn().add(m + " (required)");
        }
        rec.getSkillsToLearn().addAll(career.getSkillsToLearn());

        rec.setReason(buildReason(s, career, rec, matched, required, matchedInterests,
                matchedBackground, good, competent, domainMatch));
        return rec;
    }

    /** Builds a plain-English reason from the facts that were actually checked. */
    private String buildReason(String s, Career career, CareerRecommendation rec, int matched, int required,
                               List<String> matchedInterests, String background,
                               boolean good, boolean competent, boolean domainMatch) {
        StringBuilder sb = new StringBuilder();
        Rule rule = kb.getCareerRule(career.getCode());

        switch (rec.getStatus()) {
            case CareerRecommendation.STATUS_STRONG:
                sb.append("Career rule ").append(rule != null ? rule.getId() : "").append(" fired, R25 confirmed your ")
                        .append("educational background and R26 matched your preferred domain, so the inference ")
                        .append("engine derived StronglyRecommend(").append(s).append(", ").append(career.getCode()).append("). ");
                break;
            case CareerRecommendation.STATUS_RECOMMENDED:
                sb.append("Career rule ").append(rule != null ? rule.getId() : "").append(" fired and R25 confirmed ")
                        .append("your educational background, so the inference engine derived Recommend(")
                        .append(s).append(", ").append(career.getCode()).append("). ");
                break;
            case CareerRecommendation.STATUS_SUITABLE:
                sb.append("Career rule ").append(rule != null ? rule.getId() : "").append(" fired (SuitableFor), ")
                        .append("but your qualification is not in the accepted backgrounds for this career, so R25 did not fire. ");
                break;
            default:
                sb.append("The career rule ").append(rule != null ? rule.getId() : "")
                        .append(" did not fire because some of its conditions are not satisfied ")
                        .append("(see the AI Reasoning screen). The score below reflects the criteria you do meet. ");
        }

        sb.append("You have ").append(matched).append(" of ").append(required).append(" required skills");
        if (!rec.getMatchedSkills().isEmpty()) {
            sb.append(" (").append(String.join(", ", rec.getMatchedSkills())).append(")");
        }
        sb.append(". ");

        if (matchedInterests.isEmpty()) {
            sb.append("None of your selected interests match this career. ");
        } else {
            sb.append("Matching interests: ").append(String.join(", ", matchedInterests)).append(". ");
        }

        sb.append(background != null
                ? "Your qualification gives a " + background + " background, which is accepted. "
                : "Educational requirement: " + career.getEducationRequirement() + " - not matched. ");

        sb.append(good ? "Your high problem-solving ability fully meets the requirement. "
                : competent ? "Your problem-solving ability is moderate. "
                : "Problem-solving ability needs improvement. ");

        sb.append(domainMatch ? "It is in your preferred career domain." : "It is not your preferred career domain.");
        return sb.toString();
    }
}
