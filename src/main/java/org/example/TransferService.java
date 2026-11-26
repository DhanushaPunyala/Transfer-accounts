package org.example;

import java.math.BigDecimal;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class TransferService {

    private static final Logger logger = LoggerFactory.getLogger(TransferService.class);

    public TransferResult transfer(
            BigDecimal sourceBalance,
            BigDecimal destinationBalance,
            BigDecimal amount
    ) {
        // Validate inputs
        Objects.requireNonNull(sourceBalance, "Source balance cannot be null");
        Objects.requireNonNull(destinationBalance, "Destination balance cannot be null");
        Objects.requireNonNull(amount, "Transfer amount cannot be null");

        if (amount.signum() <= 0) {
            logger.warn("Invalid transfer amount: {}", amount);
            return new TransferResult(false, sourceBalance, destinationBalance, "Invalid transfer amount");
        }

        if (amount.compareTo(sourceBalance) > 0) {
            logger.warn("Insufficient funds: source balance = {}, transfer amount = {}", sourceBalance, amount);
            return new TransferResult(false, sourceBalance, destinationBalance, "Insufficient funds");
        }

        BigDecimal newSourceBalance = sourceBalance.subtract(amount);
        BigDecimal newDestinationBalance = destinationBalance.add(amount);

        logger.info("Transfer successful: {} transferred from source to destination", amount);
        return new TransferResult(true, newSourceBalance, newDestinationBalance, "Transfer successful");
    }

    public record TransferResult(
            boolean successful,
            BigDecimal sourceBalance,
            BigDecimal destinationBalance,
            String message
    ) {}
}