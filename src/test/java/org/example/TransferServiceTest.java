package org.example;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferServiceTest {

    @Test
    void rejectsTransferWhenFundsAreInsufficient() {
        TransferService service = new TransferService();
        BigDecimal sourceBalance = new BigDecimal("1000.00");
        BigDecimal destinationBalance = new BigDecimal("500.00");

        TransferService.TransferResult result = service.transfer(
                sourceBalance, destinationBalance, new BigDecimal("1200.00")
        );

        assertFalse(result.successful());
        assertEquals(sourceBalance, result.sourceBalance());
        assertEquals(destinationBalance, result.destinationBalance());
        assertEquals("Insufficient funds", result.message());
    }

    @Test
    void transfersMoneyWhenFundsAreSufficient() {
        TransferService service = new TransferService();

        TransferService.TransferResult result = service.transfer(
                new BigDecimal("1000.00"),
                new BigDecimal("500.00"),
                new BigDecimal("250.00")
        );

        assertTrue(result.successful());
        assertEquals(new BigDecimal("750.00"), result.sourceBalance());
        assertEquals(new BigDecimal("750.00"), result.destinationBalance());
        assertEquals("Transfer successful", result.message());
    }

    @Test
    void rejectsTransferWithInvalidAmount() {
        TransferService service = new TransferService();

        TransferService.TransferResult result = service.transfer(
                new BigDecimal("1000.00"),
                new BigDecimal("500.00"),
                new BigDecimal("-50.00")
        );

        assertFalse(result.successful());
        assertEquals("Invalid transfer amount", result.message());
    }

    @Test
    void rejectsTransferWithNullInputs() {
        TransferService service = new TransferService();

        assertThrows(NullPointerException.class, () ->
                service.transfer(null, new BigDecimal("500.00"), new BigDecimal("100.00"))
        );

        assertThrows(NullPointerException.class, () ->
                service.transfer(new BigDecimal("1000.00"), null, new BigDecimal("100.00"))
        );

        assertThrows(NullPointerException.class, () ->
                service.transfer(new BigDecimal("1000.00"), new BigDecimal("500.00"), null)
        );
    }
}