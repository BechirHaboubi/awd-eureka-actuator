package com.awd.job.producer;

import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class JobProducer {

    private static final String JOB_QUEUE = "jobQueue";

    private final RabbitTemplate rabbitTemplate;

    public JobProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendJobNotification(String jobName) {

        String message = "Nouvelle offre disponible : " + jobName;

        rabbitTemplate.convertAndSend(
                "",
                JOB_QUEUE,
                message,
                rabbitMessage -> {
                    rabbitMessage.getMessageProperties()
                            .setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    return rabbitMessage;
                }
        );

        System.out.println(
                "Message envoyé à RabbitMQ : " + message
        );
    }
}