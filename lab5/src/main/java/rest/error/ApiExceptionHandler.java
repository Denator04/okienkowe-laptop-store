package rest.error;

import exceptions.BranchFullException;
import exceptions.BranchNotFoundException;
import exceptions.DatabaseException;
import exceptions.DuplicateBranchException;
import exceptions.DuplicateLaptopException;
import exceptions.LaptopNotAvailableException;
import exceptions.LaptopNotFoundException;
import exceptions.StoreException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(StoreException.class)
    public ProblemDetail handleStore(StoreException e) {
        return problem(statusFor(e), e.getMessage(), e);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String cause = String.valueOf(e.getMostSpecificCause().getMessage());
        String detail = cause.startsWith("Required request body is missing")
                ? "Brak treści żądania (JSON)"
                : "Niepoprawne dane w żądaniu (JSON): " + cause.lines().findFirst().orElse("");
        return ResponseEntity.badRequest().body(problem(HttpStatus.BAD_REQUEST, detail, e));
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException e, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        String detail = "Niepoprawna wartość parametru " + e.getPropertyName() + ": " + e.getValue();
        return ResponseEntity.badRequest().body(problem(HttpStatus.BAD_REQUEST, detail, e));
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleOther(Exception e) {
        log.error("Nieobsłużony błąd", e);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Wewnętrzny błąd serwera", e);
    }

    static HttpStatus statusFor(StoreException e) {
        if (e instanceof BranchNotFoundException || e instanceof LaptopNotFoundException) {
            return HttpStatus.NOT_FOUND;
        }
        if (e instanceof DuplicateBranchException || e instanceof DuplicateLaptopException
                || e instanceof BranchFullException || e instanceof LaptopNotAvailableException) {
            return HttpStatus.CONFLICT;
        }
        if (e instanceof DatabaseException) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
        return HttpStatus.BAD_REQUEST;
    }

    private static ProblemDetail problem(HttpStatus status, String detail, Exception e) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setProperty("error", e.getClass().getSimpleName());
        return pd;
    }
}
