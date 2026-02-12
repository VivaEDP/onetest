package hi.onetest.mq;

import com.ibm.mq.jms.MQConnectionFactory;
import com.ibm.mq.spring.boot.MQConnectionFactoryFactory;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.boot.autoconfigure.jms.DefaultJmsListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.annotation.JmsListenerConfigurer;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.config.JmsListenerEndpointRegistrar;
import org.springframework.jms.config.SimpleJmsListenerEndpoint;

import static lombok.AccessLevel.PRIVATE;

@EnableJms
@Configuration
@AllArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
        /*final*/ class JMSConfig implements JmsListenerConfigurer {
    MqProperties mqProperties;
    MqService mqService;
    DefaultJmsListenerContainerFactoryConfigurer configurer;

    @Override
    public void configureJmsListeners(JmsListenerEndpointRegistrar registry) {
        val qmMap = mqProperties.getQm();
        val participantsMqMap = mqProperties.getParticipants();

        val mqConnectionFactoryMap = mqProperties.getMqConnectionFactoryMap();
        val listenerContainerFactory = new DefaultJmsListenerContainerFactory();
        System.out.println("=== building mq connection factory");
        for (val qm : qmMap.keySet()) {
            val properties = qmMap.get(qm);
            if (!mqConnectionFactoryMap.containsKey(qm)) {
                val connectionFactory = new MQConnectionFactoryFactory(properties, null).createConnectionFactory(MQConnectionFactory.class);
                mqConnectionFactoryMap.put(qm, connectionFactory);
                System.out.println("\t - " + qm);
            }
        }

        System.out.println("=== bootstrap participant inward mq");
        for (val participant : participantsMqMap.keySet()) {
            System.out.printf("\t + %s %n", participant);
            val participantMq = participantsMqMap.get(participant);
            val participantMqConfig = participantMq.getConfig();
            if (!participantMqConfig.isSubscribe() || participantMq.getInward() == null) {
                System.out.printf("\t\t !!! skip bootstrap inward mq, subscribe = %s, inward = %s %n", participantMqConfig.isSubscribe(), participantMq.getInward());
                continue;
            }

            for (val entry : participantMq.getInward().entrySet()) {
                val mqConnectionFactory = mqConnectionFactoryMap.get(participantMqConfig.getQm());
                val queueName = entry.getKey();
                val destination = entry.getValue();
                val queueManager = mqConnectionFactory.getQueueManager();
                val endpoint = new SimpleJmsListenerEndpoint();

                val endpointId = String.format("%s-%s-%s-%s", participant, participantMqConfig.qm, queueManager, queueName); // jmsEndpoint
                System.out.printf("\t\t - [%s] registered as JMS listener with selector (%s)%n", entry, participantMqConfig.selector);
                endpoint.setId(endpointId);
                endpoint.setSelector(participantMqConfig.selector);
                endpoint.setDestination(destination);
                endpoint.setMessageListener(message -> {
                    try {
                        val s = message.getJMSDestination().toString();
                        val end = s.contains("?") ? s.indexOf("?") : s.length();
                        val messageQueue = s.substring(s.indexOf("///") + 3, end);
                        mqService.receive(message, participant, queueName, messageQueue);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                });

                configurer.configure(listenerContainerFactory, mqConnectionFactory);
                registry.registerEndpoint(endpoint, listenerContainerFactory);
            }

            // anything wants to be done for participant outward queue configuration?
        }
    }

}
