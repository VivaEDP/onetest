package hi.onetest.mq;

import org.springframework.stereotype.Service;

@Service
public interface AutoResponse {
    default void onMessage(String ptCod, String message) {
        System.out.printf("[TODO] auto response on participant (%s) message receiving '%s' %n", ptCod, message);
    }
}
