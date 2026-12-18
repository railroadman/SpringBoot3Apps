package demo.bookstore;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

public final class Errors {

    private Errors() {
    }

    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String what) {
            super(what + " not found");
        }
    }

    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) {
            super(message);
        }
    }

    @RestControllerAdvice
    public static class Handler {

        @ExceptionHandler(NotFoundException.class)
        ProblemDetail notFound(NotFoundException e) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        }

        @ExceptionHandler(ConflictException.class)
        ProblemDetail conflict(ConflictException e) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        }

        @ExceptionHandler(DuplicateKeyException.class)
        ProblemDetail duplicate(DuplicateKeyException e) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Duplicate ISBN");
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        ProblemDetail invalid(MethodArgumentNotValidException e) {
            String msg = e.getBindingResult().getFieldErrors().stream()
                    .map(f -> f.getField() + ": " + f.getDefaultMessage())
                    .reduce((a, b) -> a + "; " + b).orElse("invalid request");
            return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, msg);
        }
    }
}
