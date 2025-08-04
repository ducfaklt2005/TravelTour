package com.traveltour.traveltour2.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Email Queue Constants
    public static final String EMAIL_QUEUE = "email.queue";
    public static final String EMAIL_EXCHANGE = "email.exchange";
    public static final String EMAIL_ROUTING_KEY = "email.routing.key";

    // Booking Confirmation Queue
    public static final String BOOKING_CONFIRMATION_QUEUE = "booking.confirmation.queue";
    public static final String BOOKING_CONFIRMATION_ROUTING_KEY = "booking.confirmation.routing.key";

    // Payment Reminder Queue
    public static final String PAYMENT_REMINDER_QUEUE = "payment.reminder.queue";
    public static final String PAYMENT_REMINDER_ROUTING_KEY = "payment.reminder.routing.key";

    // Dead Letter Queue for failed emails
    public static final String EMAIL_DLQ = "email.dlq";
    public static final String EMAIL_DLQ_EXCHANGE = "email.dlq.exchange";
    public static final String EMAIL_DLQ_ROUTING_KEY = "email.dlq.routing.key";

    /**
     * Message Converter - Convert Java Object to JSON
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * RabbitTemplate with JSON converter
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }

    /**
     * Email Exchange - Direct Exchange
     */
    @Bean
    public DirectExchange emailExchange() {
        return new DirectExchange(EMAIL_EXCHANGE);
    }

    /**
     * Dead Letter Exchange
     */
    @Bean
    public DirectExchange emailDlqExchange() {
        return new DirectExchange(EMAIL_DLQ_EXCHANGE);
    }

    /**
     * Email Queue with DLQ configuration
     */
    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(EMAIL_QUEUE)
                .withArgument("x-dead-letter-exchange", EMAIL_DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", EMAIL_DLQ_ROUTING_KEY)
                .withArgument("x-message-ttl", 3600000) // 1 hour TTL
                .build();
    }

    /**
     * Booking Confirmation Queue
     */
    @Bean
    public Queue bookingConfirmationQueue() {
        return QueueBuilder.durable(BOOKING_CONFIRMATION_QUEUE)
                .withArgument("x-dead-letter-exchange", EMAIL_DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", EMAIL_DLQ_ROUTING_KEY)
                .build();
    }

    /**
     * Payment Reminder Queue
     */
    @Bean
    public Queue paymentReminderQueue() {
        return QueueBuilder.durable(PAYMENT_REMINDER_QUEUE)
                .withArgument("x-dead-letter-exchange", EMAIL_DLQ_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", EMAIL_DLQ_ROUTING_KEY)
                .build();
    }

    /**
     * Dead Letter Queue
     */
    @Bean
    public Queue emailDlq() {
        return QueueBuilder.durable(EMAIL_DLQ).build();
    }

    /**
     * Binding: Email Queue to Email Exchange
     */
    @Bean
    public Binding emailBinding() {
        return BindingBuilder
                .bind(emailQueue())
                .to(emailExchange())
                .with(EMAIL_ROUTING_KEY);
    }

    /**
     * Binding: Booking Confirmation Queue to Email Exchange
     */
    @Bean
    public Binding bookingConfirmationBinding() {
        return BindingBuilder
                .bind(bookingConfirmationQueue())
                .to(emailExchange())
                .with(BOOKING_CONFIRMATION_ROUTING_KEY);
    }

    /**
     * Binding: Payment Reminder Queue to Email Exchange
     */
    @Bean
    public Binding paymentReminderBinding() {
        return BindingBuilder
                .bind(paymentReminderQueue())
                .to(emailExchange())
                .with(PAYMENT_REMINDER_ROUTING_KEY);
    }

    /**
     * Binding: Dead Letter Queue to DLQ Exchange
     */
    @Bean
    public Binding emailDlqBinding() {
        return BindingBuilder
                .bind(emailDlq())
                .to(emailDlqExchange())
                .with(EMAIL_DLQ_ROUTING_KEY);
    }
}
