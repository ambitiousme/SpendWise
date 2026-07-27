package com.expense.Expense.Service.Kafka;

import com.expense.Expense.Service.Kafka.Events.ExpenseCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ExpenseEventProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExpenseEventProducer.class);
    private static final String TOPIC = "expense-created-topic";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public ExpenseEventProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    // Fire-and-forget: publishing an analytics event should never fail the user's request to
    // add an expense, so failures are logged rather than propagated.
    public void publishExpenseCreated(ExpenseCreatedEvent event) {
        kafkaTemplate.send(TOPIC, event.getUserId(), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        LOGGER.warn("Failed to publish ExpenseCreatedEvent for expense {}: {}",
                                event.getExpenseId(), ex.getMessage());
                    }
                });
    }
}
