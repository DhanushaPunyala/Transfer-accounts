package org.example;

import java.math.BigDecimal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TransferController {

    private static final Logger logger = LoggerFactory.getLogger(TransferController.class);
    private final TransferService service;

    public TransferController(TransferService service) {
        this.service = service;
    }

    @PostMapping("/api/transfers")
    public ResponseEntity<?> transfer(@Valid @RequestBody TransferRequest request) {
        logger.info("Received transfer request: {}", request);

        TransferService.TransferResult result = service.transfer(
                request.sourceBalance(),
                request.destinationBalance(),
                request.amount()
        );

        if (!result.successful()) {
            String errorMessage = "Transfer failed: " + result.message();
            logger.warn(errorMessage);
            ProblemDetail error = ProblemDetail.forStatusAndDetail(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    errorMessage
            );
            return ResponseEntity.unprocessableEntity().body(error);
        }

        logger.info("Transfer successful: {}", result);
        return ResponseEntity.ok(result);
    }

    public record TransferRequest(
            @NotNull(message = "Source balance cannot be null")
            @PositiveOrZero(message = "Source balance must be zero or positive")
            BigDecimal sourceBalance,

            @NotNull(message = "Destination balance cannot be null")
            @PositiveOrZero(message = "Destination balance must be zero or positive")
            BigDecimal destinationBalance,

            @NotNull(message = "Transfer amount cannot be null")
            @Positive(message = "Transfer amount must be positive")
            BigDecimal amount
    ) {}
}