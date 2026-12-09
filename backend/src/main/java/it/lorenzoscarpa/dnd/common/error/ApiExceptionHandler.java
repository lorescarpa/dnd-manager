package it.lorenzoscarpa.dnd.common.error;

import it.lorenzoscarpa.dnd.auth.EmailAlreadyUsedException;
import it.lorenzoscarpa.dnd.auth.PasswordTooLongException;
import it.lorenzoscarpa.dnd.campaign.CampaignNotFoundException;
import it.lorenzoscarpa.dnd.campaign.CharacterNotInCampaignException;
import it.lorenzoscarpa.dnd.campaign.InviteCodeNotFoundException;
import it.lorenzoscarpa.dnd.campaign.JoinConflictException;
import it.lorenzoscarpa.dnd.campaign.JoinNotAllowedException;
import it.lorenzoscarpa.dnd.character.CharacterNotFoundException;
import it.lorenzoscarpa.dnd.character.CharacterVersionConflictException;
import it.lorenzoscarpa.dnd.character.CustomFeatureNotFoundException;
import it.lorenzoscarpa.dnd.character.FeatureNotFoundException;
import it.lorenzoscarpa.dnd.character.ResourceNotFoundException;
import it.lorenzoscarpa.dnd.character.InvalidCharacterException;
import it.lorenzoscarpa.dnd.character.RuleViolationException;
import it.lorenzoscarpa.dnd.srd.SrdNotFoundException;
import it.lorenzoscarpa.dnd.user.UserNotFoundException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.UnrecognizedPropertyException;

/**
 * Turns every exception into a Problem Details response (RFC 9457).
 *
 * <p>The parent class already handles Spring MVC's own exceptions (404 unknown path, 405, 415, ...);
 * here we customise the 400s and map the application exceptions. Spring Security errors raised
 * in filters reach this class too, through {@code SecurityProblemHandler}.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

	// ---------- 400: request body ----------

	/** Bean Validation failures on the request body (@Size, @NotNull, ...). */
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		Stream<InvalidField> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> new InvalidField(error.getField(), error.getDefaultMessage()));
		Stream<InvalidField> objectErrors = ex.getBindingResult().getGlobalErrors().stream()
				.map(error -> new InvalidField(error.getObjectName(), error.getDefaultMessage()));
		List<InvalidField> errors = Stream.concat(fieldErrors, objectErrors)
				.sorted(Comparator.comparing(InvalidField::field))
				.toList();
		return handleExceptionInternal(ex, validationProblem("Request validation failed", errors), headers, status,
				request);
	}

	/** Body that is not valid JSON, has a wrong type or enum value, or contains a field not in the contract. */
	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		List<InvalidField> errors = List.of();
		// The direct cause, not the innermost one: for an unknown enum value that is the
		// IllegalArgumentException of the generated enum, which does not know the field.
		if (ex.getCause() instanceof JacksonException jackson && !jackson.getPath().isEmpty()) {
			String message = jackson instanceof UnrecognizedPropertyException ? "Unknown field" : "Invalid value";
			errors = List.of(new InvalidField(toFieldPath(jackson.getPath()), message));
		}
		return handleExceptionInternal(ex, validationProblem("Malformed request body", errors), headers, status,
				request);
	}

	/**
	 * Path parameter that cannot be converted: an id that is not a UUID, a condition that is not in
	 * the enum. The contract wants the field list here too, as for the body.
	 */
	@Override
	protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		String field = ex instanceof MethodArgumentTypeMismatchException mismatch
				? mismatch.getName()
				: ex.getPropertyName();
		List<InvalidField> errors = field == null ? List.of() : List.of(new InvalidField(field, "Invalid value"));
		return handleExceptionInternal(ex, validationProblem("Invalid request parameter", errors), headers, status,
				request);
	}

	/**
	 * Constraints on path and query parameters (@Pattern on an SRD key, @Max on a level). The
	 * generated interfaces have @Validated: Spring wraps the controller in a proxy that checks them
	 * before the method runs and throws ConstraintViolationException. The property path is
	 * "method.parameter": the last node is the parameter, named as in the URL.
	 */
	@ExceptionHandler(ConstraintViolationException.class)
	ResponseEntity<ProblemDetail> handleConstraintViolation(ConstraintViolationException ex) {
		List<InvalidField> errors = ex.getConstraintViolations().stream()
				.map(violation -> new InvalidField(lastNode(violation.getPropertyPath()), violation.getMessage()))
				.sorted(Comparator.comparing(InvalidField::field))
				.toList();
		return respond(validationProblem("Invalid request parameter", errors));
	}

	@ExceptionHandler(PasswordTooLongException.class)
	ResponseEntity<ProblemDetail> handlePasswordTooLong(PasswordTooLongException ex) {
		return respond(validationProblem("Request validation failed",
				List.of(new InvalidField("password", ex.getMessage()))));
	}

	/** Rules across fields of the character: same response as the generated validation. */
	@ExceptionHandler(InvalidCharacterException.class)
	ResponseEntity<ProblemDetail> handleInvalidCharacter(InvalidCharacterException ex) {
		return respond(validationProblem("Request validation failed", ex.getErrors()));
	}

	// ---------- 401 / 403 ----------

	/**
	 * Wrong credentials at login, or a missing/invalid/expired token (forwarded from the
	 * security filters). The detail never says which part was wrong.
	 */
	@ExceptionHandler(AuthenticationException.class)
	ResponseEntity<ProblemDetail> handleAuthentication(AuthenticationException ex) {
		String detail = ex instanceof BadCredentialsException
				? "Invalid email or password"
				: "Missing, invalid or expired access token";
		return respond(ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, detail));
	}

	/** Token is valid but its user no longer exists: treat it as an invalid token. */
	@ExceptionHandler(UserNotFoundException.class)
	ResponseEntity<ProblemDetail> handleUserNotFound(UserNotFoundException ex) {
		return respond(ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED,
				"Missing, invalid or expired access token"));
	}

	@ExceptionHandler(AccessDeniedException.class)
	ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException ex) {
		return respond(ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN,
				"You are not allowed to perform this action"));
	}

	// ---------- 404 ----------

	/**
	 * Same response whether the character does not exist or the user may not read it. A custom
	 * feature of another character, or a resource or feature the character does not have, is just not found:
	 * the user can read the character anyway.
	 */
	@ExceptionHandler({ CharacterNotFoundException.class, CustomFeatureNotFoundException.class,
			ResourceNotFoundException.class, FeatureNotFoundException.class })
	ResponseEntity<ProblemDetail> handleCharacterNotFound(RuntimeException ex) {
		return respond(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage()));
	}

	@ExceptionHandler(SrdNotFoundException.class)
	ResponseEntity<ProblemDetail> handleSrdNotFound(SrdNotFoundException ex) {
		return respond(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage()));
	}

	/** Same response whether the campaign does not exist or the user may not read it. */
	@ExceptionHandler({ CampaignNotFoundException.class, InviteCodeNotFoundException.class,
			CharacterNotInCampaignException.class })
	ResponseEntity<ProblemDetail> handleCampaignNotFound(RuntimeException ex) {
		return respond(ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage()));
	}

	// ---------- 409 ----------

	@ExceptionHandler(JoinConflictException.class)
	ResponseEntity<ProblemDetail> handleJoinConflict(JoinConflictException ex) {
		return respond(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage()));
	}

	@ExceptionHandler(CharacterVersionConflictException.class)
	ResponseEntity<ProblemDetail> handleCharacterVersionConflict(CharacterVersionConflictException ex) {
		return respond(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage()));
	}

	@ExceptionHandler(EmailAlreadyUsedException.class)
	ResponseEntity<ProblemDetail> handleEmailAlreadyUsed(EmailAlreadyUsedException ex) {
		return respond(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage()));
	}

	// ---------- 422 ----------

	/** Well-formed request that breaks a domain rule (the character is not yours, you are the DM). */
	@ExceptionHandler(JoinNotAllowedException.class)
	ResponseEntity<ProblemDetail> handleJoinNotAllowed(JoinNotAllowedException ex) {
		return respond(ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage()));
	}

	/** The state of the character does not allow the combat action (e.g. healing a dead character). */
	@ExceptionHandler(RuleViolationException.class)
	ResponseEntity<ProblemDetail> handleRuleViolation(RuleViolationException ex) {
		return respond(ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage()));
	}

	// ---------- 500 ----------

	/** Last resort: log the cause, but never send internal details to the client. */
	@ExceptionHandler(Exception.class)
	ResponseEntity<ProblemDetail> handleUnexpected(Exception ex) {
		log.error("Unexpected error", ex);
		return respond(ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error"));
	}

	// ---------- helpers ----------

	private static ProblemDetail validationProblem(String detail, List<InvalidField> errors) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
		problem.setProperty("errors", errors); // extra member, serialized at the top level
		return problem;
	}

	private static ResponseEntity<ProblemDetail> respond(ProblemDetail problem) {
		return ResponseEntity.status(problem.getStatus()).body(problem);
	}

	private static String lastNode(Path path) {
		String name = "";
		for (Path.Node node : path) {
			name = node.getName();
		}
		return name;
	}

	/** Jackson path → "abilityScores.STR" or "inventory[0].name". */
	private static String toFieldPath(List<JacksonException.Reference> path) {
		StringBuilder field = new StringBuilder();
		for (JacksonException.Reference reference : path) {
			if (reference.getPropertyName() != null) {
				if (!field.isEmpty()) {
					field.append('.');
				}
				field.append(reference.getPropertyName());
			} else if (reference.getIndex() >= 0) {
				field.append('[').append(reference.getIndex()).append(']');
			}
		}
		return field.toString();
	}
}
