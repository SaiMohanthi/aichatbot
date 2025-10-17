package org.jsp.aiproject.service;

import org.jsp.aiproject.model.FAQPair;
import org.jsp.aiproject.nlp.TfidfVectorizer;
import org.jsp.aiproject.repository.FAQRepository;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;

/**
 * ChatService:
 * - loads FAQs
 * - builds TF-IDF model over FAQ questions
 * - given a user query, finds the best matching FAQ by cosine similarity
 * - returns the answer or a fallback reply
 */
@Service
public class ChatService {

    private final FAQRepository faqRepository;
    private final TfidfVectorizer vectorizer = new TfidfVectorizer();
    // store vector for each FAQ
    private final Map<String, double[]> faqVectors = new HashMap<>();
    private List<FAQPair> faqList = new ArrayList<>();

    public ChatService(FAQRepository faqRepository) {
        this.faqRepository = faqRepository;
    }

    @PostConstruct
    public void init() {
        // load FAQ questions and fit vectorizer
        faqList = new ArrayList<>(faqRepository.findAll());
        List<String> documents = faqList.stream()
                .map(FAQPair::getQuestion)
                .collect(Collectors.toList());
        vectorizer.fit(documents);

        // compute vectors
        faqVectors.clear();
        for (FAQPair f : faqList) {
            double[] v = vectorizer.transform(f.getQuestion());
            faqVectors.put(f.getId(), v);
        }
    }

    /**
     * Find best answer for user query. Returns a small result object.
     */
    public ChatResult reply(String userQuery) {
        if (userQuery == null || userQuery.trim().isEmpty()) {
            return ChatResult.fallback("Please type a question.");
        }

        // ensure model is up-to-date with any repo changes (simple approach)
        if (faqList.size() != faqRepository.findAll().size()) {
            init();
        }

        double[] qVec = vectorizer.transform(userQuery);
        String bestId = null;
        double bestScore = 0.0;

        for (Map.Entry<String, double[]> e : faqVectors.entrySet()) {
            double score = TfidfVectorizer.cosineSimilarity(qVec, e.getValue());
            if (score > bestScore) {
                bestScore = score;
                bestId = e.getKey();
            }
        }

        // threshold: if too low, we fallback to a default.
        double threshold = 0.15; // small app; tune as you like
        if (bestId == null || bestScore < threshold) {
            // fallback: echo & suggest similar questions
            List<String> suggestions = suggestTopN(qVec, 3);
            return ChatResult.fallbackWithSuggestions("Sorry, I don't have a good answer for that. Try one of these questions:", suggestions);
        } else {
            FAQPair matched = null;
            for (FAQPair f : faqList) {
                if (Objects.equals(f.getId(), bestId)) {
                    matched = f;
                    break;
                }
            }
            if (matched != null) {
                return ChatResult.answer(matched.getQuestion(), matched.getAnswer(), bestScore);
            } else {
                return ChatResult.fallback("Sorry, something went wrong.");
            }
        }
    }

    private List<String> suggestTopN(double[] qVec, int n) {
        List<Map.Entry<String, Double>> scores = new ArrayList<>();
        for (Map.Entry<String, double[]> e : faqVectors.entrySet()) {
            double score = TfidfVectorizer.cosineSimilarity(qVec, e.getValue());
            scores.add(Map.entry(e.getKey(), score));
        }
        scores.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        return scores.stream()
                .limit(n)
                .map(entry -> {
                    String id = entry.getKey();
                    return faqList.stream().filter(f -> f.getId().equals(id)).findFirst().map(FAQPair::getQuestion).orElse("");
                })
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Small DTO for chat result
     */
    public static class ChatResult {
        public final boolean matched;
        public final String question;
        public final String answer;
        public final double score;
        public final List<String> suggestions;
        public final String message;

        private ChatResult(boolean matched, String question, String answer, double score, List<String> suggestions, String message) {
            this.matched = matched;
            this.question = question;
            this.answer = answer;
            this.score = score;
            this.suggestions = suggestions == null ? Collections.emptyList() : suggestions;
            this.message = message;
        }

        public static ChatResult answer(String question, String answer, double score) {
            return new ChatResult(true, question, answer, score, null, null);
        }

        public static ChatResult fallback(String message) {
            return new ChatResult(false, null, null, 0.0, null, message);
        }

        public static ChatResult fallbackWithSuggestions(String message, List<String> suggestions) {
            return new ChatResult(false, null, null, 0.0, suggestions, message);
        }
    }
}
