package hi.onetest.mq;

import hi.onetest.Constants.MqQueuePriority;
import hi.onetest.Constants.MqQueueType;
import lombok.AllArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static lombok.AccessLevel.PACKAGE;

@RestController
@RequestMapping("/api/mq")
@AllArgsConstructor
@FieldDefaults(level = PACKAGE, makeFinal = true)
final class QueueProducerController {
    MqService mqService;

    @PostMapping(value = "/")
    void send(final @RequestParam MultipartFile file,
              final @RequestParam String ptCod,
              final @RequestParam(required = false) String queue,
              final @RequestParam(required = false, defaultValue = "REQ") MqQueueType queueType,
              final @RequestParam(required = false, defaultValue = "HIGH") MqQueuePriority queuePriority
    ) {
        val destination = Optional.ofNullable(queue).orElseGet(() -> mqService.select(ptCod, queueType, queuePriority));
        Map<String, Object> headers = new HashMap<>();
        headers.put("APP_PT_COD", ptCod); // FIXME:

        mqService.send(destination, String.valueOf(file), headers);
    }

}
