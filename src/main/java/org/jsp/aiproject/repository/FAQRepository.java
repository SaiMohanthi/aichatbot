package org.jsp.aiproject.repository;

import org.jsp.aiproject.model.FAQPair;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Very small in-memory FAQ repository.
 * In a production app you'd use JPA or an external store.
 */
@Repository
public class FAQRepository {
    private final List<FAQPair> faqs = new ArrayList<>();

    @PostConstruct
    public void init() {
        // Add some sample FAQs
        faqs.add(new FAQPair("1",
                "What is your name?",
                "I'm an AI chatbot running inside a Spring Boot app. You can call me Nova."));
        faqs.add(new FAQPair("2",
                "How do I reset my password?",
                "To reset your password, go to the account settings and click 'Reset password'. An email will be sent to your registered address."));
        faqs.add(new FAQPair("3",
                "How can I contact support?",
                "You can contact support by emailing support@example.com or using the contact form on our website."));
        faqs.add(new FAQPair("4",
                "What languages do you support?",
                "Currently I can process English text. Support for other languages can be added."));
        faqs.add(new FAQPair("5",
                "How do I deploy the application?",
                "Build the jar with mvn clean package and run it with java -jar target/ai-chatbot-0.0.1-SNAPSHOT.jar."));
    }

    public List<FAQPair> findAll() {
        return Collections.unmodifiableList(faqs);
    }

    public void add(FAQPair faq) {
        faqs.add(faq);
    }
}
    

