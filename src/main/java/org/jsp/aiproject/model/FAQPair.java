package org.jsp.aiproject.model;


import java.util.Objects;

/**
 * Simple FAQ pair: question and answer
 */
public class FAQPair {
    private final String id;
    private final String question;
    private final String answer;

    public FAQPair(String id, String question, String answer) {
        this.id = id;
        this.question = question;
        this.answer = answer;
    }

    public String getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        FAQPair faqPair = (FAQPair) o;
        return Objects.equals(id, faqPair.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

