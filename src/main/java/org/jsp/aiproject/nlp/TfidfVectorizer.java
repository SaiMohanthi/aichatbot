package org.jsp.aiproject.nlp;

    
import java.util.*;

/**
 * Tiny TF-IDF vectorizer for small document sets.
 * - buildVocabulary(documents)
 * - vectorize(text)
 *
 * Note: This is not optimized for large corpora — it's educational & practical for small datasets.
 */
public class TfidfVectorizer {
    private final SimpleTokenizer tokenizer = new SimpleTokenizer();
    private final Map<String, Integer> vocabulary = new LinkedHashMap<>(); // token -> index
    private final Map<String, Double> idf = new HashMap<>(); // token -> idf
    private boolean fitted = false;

    /**
     * Fit vectorizer on a list of documents (plain text).
     */
    public void fit(Collection<String> documents) {
        vocabulary.clear();
        idf.clear();

        List<Set<String>> docsTokens = new ArrayList<>();
        for (String doc : documents) {
            List<String> tokens = tokenizer.tokenize(doc);
            Set<String> unique = new HashSet<>(tokens);
            docsTokens.add(unique);
            for (String t : unique) {
                vocabulary.putIfAbsent(t, vocabulary.size());
            }
        }

        int docCount = docsTokens.size();
        for (String token : vocabulary.keySet()) {
            int df = 0;
            for (Set<String> dt : docsTokens) {
                if (dt.contains(token)) df++;
            }
            // idf smoothing
            idf.put(token, Math.log((double)(docCount + 1) / (df + 1)) + 1.0);
        }
        fitted = true;
    }

    /**
     * Vectorize a document into a dense double[] vector of tf-idf.
     */
    public double[] transform(String document) {
        if (!fitted) {
            throw new IllegalStateException("TfidfVectorizer not fitted. Call fit(...) first.");
        }
        double[] vec = new double[vocabulary.size()];
        List<String> tokens = tokenizer.tokenize(document);
        if (tokens.isEmpty()) return vec;

        // term frequency
        Map<String, Integer> tf = new HashMap<>();
        for (String t : tokens) {
            if (vocabulary.containsKey(t)) {
                tf.put(t, tf.getOrDefault(t, 0) + 1);
            }
        }
        if (tf.isEmpty()) return vec;

        // compute tf-idf
        for (Map.Entry<String, Integer> e : tf.entrySet()) {
            String token = e.getKey();
            int count = e.getValue();
            int idx = vocabulary.get(token);
            double tfWeight = (double) count / tokens.size();
            double tfidf = tfWeight * idf.getOrDefault(token, 1.0);
            vec[idx] = tfidf;
        }

        return vec;
    }

    /**
     * Cosine similarity between two vectors.
     */
    public static double cosineSimilarity(double[] a, double[] b) {
        if (a == null || b == null || a.length != b.length) return 0.0;
        double dot = 0.0, na = 0.0, nb = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        if (na == 0.0 || nb == 0.0) return 0.0;
        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }
}
