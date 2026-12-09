package com.awd.candidat.consumer;

import com.awd.candidat.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class JobConsumer {

    @RabbitListener(queues = RabbitMQConfig.JOB_QUEUE)
    public void receiveJobNotification(String message) {

        System.out.println(
                "Notification reçue depuis RabbitMQ : " + message
        );
    }
}