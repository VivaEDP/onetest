package hi.onetest.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends ApplicationException {
    public ResourceNotFoundException(String resourceName, String id) {
        super(
                String.format("%s with ID %s not found.", resourceName, id),
                HttpStatus.NOT_FOUND,
                "RESOURCE-404"
        );
    }
}
