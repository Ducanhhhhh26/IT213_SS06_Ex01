package springboot.ex01.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests to verify the bean validation constraints applied on TransferRequest.
 */
class TransferRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    void testValidTransferRequest() {
        TransferRequest request = new TransferRequest(
            "ACC-SENDER-001",
            "9876543210",
            "VCB", // Vietcombank - Valid
            new BigDecimal("10001"), // 10,001 VND > 10,000 VND (Valid)
            "Chuyen khoan thanh toan hoa don"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertTrue(violations.isEmpty(), "Request hop le khong duoc co loi validation");
    }

    @Test
    void testAmountLessThanOrEqualTo10000Vnd() {
        TransferRequest request = new TransferRequest(
            "ACC-SENDER-001",
            "9876543210",
            "TCB", // Techcombank - Valid
            new BigDecimal("10000"), // Exactly 10,000 VND (Invalid, must be > 10,000 VND)
            "Chuyen khoan"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size(), "Phai co dung 1 loi validation ve so tien");
        
        ConstraintViolation<TransferRequest> violation = violations.iterator().next();
        assertEquals("amount", violation.getPropertyPath().toString());
        assertEquals("Số tiền chuyển khoản phải lớn hơn 10,000 VND", violation.getMessage());
    }

    @Test
    void testInvalidBankCode() {
        TransferRequest request = new TransferRequest(
            "ACC-SENDER-001",
            "9876543210",
            "AGR", // Agribank - Not in the custom ValidBankCode validator supported list
            new BigDecimal("20000"),
            "Chuyen khoan"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size(), "Phai co dung 1 loi validation ve ma ngan hang");
        
        ConstraintViolation<TransferRequest> violation = violations.iterator().next();
        assertEquals("bankCode", violation.getPropertyPath().toString());
        assertTrue(violation.getMessage().contains("Mã ngân hàng nhận không hợp lệ"));
    }

    @Test
    void testBlankSenderAccountId() {
        TransferRequest request = new TransferRequest(
            "   ", // Blank sender ID
            "9876543210",
            "MB",
            new BigDecimal("15000"),
            "Chuyen khoan"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size(), "Phai co 1 loi cho senderAccountId");
        
        ConstraintViolation<TransferRequest> violation = violations.iterator().next();
        assertEquals("senderAccountId", violation.getPropertyPath().toString());
        assertEquals("ID tài khoản nguồn không được để trống", violation.getMessage());
    }

    @Test
    void testReceiverAccountNumberTooShort() {
        TransferRequest request = new TransferRequest(
            "ACC-SENDER-001",
            "123", // Length 3 < 5
            "MB",
            new BigDecimal("15000"),
            "Chuyen khoan"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size(), "Phai co loi vi pham size");
        
        ConstraintViolation<TransferRequest> violation = violations.iterator().next();
        assertEquals("receiverAccountNumber", violation.getPropertyPath().toString());
        assertEquals("Số tài khoản nhận phải từ 5 đến 20 ký tự", violation.getMessage());
    }
}
