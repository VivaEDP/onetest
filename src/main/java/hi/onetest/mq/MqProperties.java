package hi.onetest.mq;

import com.ibm.mq.jms.MQConnectionFactory;
import com.ibm.mq.spring.boot.MQConfigurationProperties;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;

import static lombok.AccessLevel.PUBLIC;

@Data
@ToString
public /*final*/ class MqProperties {
    private static final String QM_DEFAULT = "default";

    Map<String, MQConfigurationProperties> qm = new HashMap<>();
    Map<String, ParticipantMq> participants = new HashMap<>();
    Map<String, MQConnectionFactory> mqConnectionFactoryMap = new HashMap<>();

    @Data
    @ToString
    @FieldDefaults(level = PUBLIC)
    public final static class ParticipantMq {
        ParticipantMqConfig config;
        Map<String, String> inward;
        Map<String, String> outward;
    }

    @Data
    @ToString
    @FieldDefaults(level = PUBLIC)
    public final static class ParticipantMqConfig {
        String qm;
        boolean subscribe;
        String selector;
        String msgFilterKey;
        String msgFilterValue;

        String getQm() {
            return qm == null ? QM_DEFAULT : qm;
        }
    }
}
