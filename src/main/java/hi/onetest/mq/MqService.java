package hi.onetest.mq;

import hi.onetest.Constants.MqQueuePriority;
import hi.onetest.Constants.MqQueueType;
import hi.onetest.exception.ResourceNotFoundException;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import javax.jms.JMSException;
import javax.jms.Message;
import java.util.Map;
import java.util.Optional;

import static lombok.AccessLevel.PRIVATE;

@Slf4j
@Service
@AllArgsConstructor
@FieldDefaults(level = PRIVATE, makeFinal = true)
public class MqService {
    MqProperties mqProperties;
    JmsTemplate jmsTemplate;
    AutoResponse autoResponse;

    void receive(final Message message, final String participant, final String queueName, final String messageQueue) throws JMSException {
        val ptInHeader = message.getStringProperty("PT");
        assert null == ptInHeader || ptInHeader.equals(participant);

        val messageBody = message.getBody(String.class);
        autoResponse.onMessage(participant, messageBody);
        log.debug(">> participant [{}] receive message from {}} ({}): {}", participant, queueName, messageQueue, messageBody);
    }

    void send(final String queue, final String payload, final @NonNull Map<String, Object> headers) {
        log.debug(">> sending message with size: {}} to {}} ({}})", payload.length(), queue, headers);
        val mqConnectionFactoryMap = mqProperties.getMqConnectionFactoryMap();
        val participantMq = mqProperties.participants.get((String) headers.get("APP_PT_COD"));
        val participantMqConfig = participantMq.getConfig();
        val mqConnectionFactory = mqConnectionFactoryMap.get(participantMqConfig.getQm());

        if (participantMqConfig.msgFilterKey != null) {
            headers.put(participantMqConfig.msgFilterKey, participantMqConfig.msgFilterValue);
        }

        jmsTemplate.setConnectionFactory(mqConnectionFactory);
        jmsTemplate.send(queue, session -> {
            Message message = session.createMessage();
            for (val entry : headers.entrySet()) {
                if (entry.getValue() instanceof String) {
                    message.setStringProperty(entry.getKey(), (String) entry.getValue());
                } else {
                    throw new IllegalArgumentException("not supported MQ header entry - " + entry);
                }
            }
            return message;
        });
    }

    String select(final String participant, final MqQueueType type) {
        return select(participant, type, MqQueuePriority.HIGH);
    }

    /// e.g. participant = AWS, type=REQ, priority=MEDIUM
    String select(final String participant, final MqQueueType type, final MqQueuePriority priority) {
        val participantMq = mqProperties.getParticipants().get(participant);
        Optional.ofNullable(participantMq)
                .orElseThrow(() -> new ResourceNotFoundException("participant", participant));

        val participantMqOutward = participantMq.getOutward();
        val queueName = String.format("%s.%s", type, priority);
        Optional.ofNullable(participantMqOutward)
                .orElseThrow(() -> new ResourceNotFoundException("queue", queueName));
        return Optional.ofNullable(participantMqOutward.get(queueName))
                .orElseThrow(() -> new ResourceNotFoundException("queue", queueName));
    }

}
