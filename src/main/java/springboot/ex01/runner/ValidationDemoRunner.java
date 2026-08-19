package springboot.ex01.runner;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import springboot.ex01.dto.TransferRequest;

import java.math.BigDecimal;
import java.util.Set;

/**
 * Demo runner that executes validation on various TransferRequest objects during startup.
 * Provides clear console validation feedback demonstrating Spring Validation framework constraints.
 */
@Component
public class ValidationDemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ValidationDemoRunner.class);
    private final Validator validator;

    public ValidationDemoRunner(Validator validator) {
        this.validator = validator;
    }

    @Override
    public void run(String... args) {
        log.info("========================================================================");
        log.info("KHỞI ĐỘNG RIKKEIPAY TRANSACTION VALIDATION DEMO RUNNER");
        log.info("========================================================================");

        // Case 1: Yêu cầu chuyển khoản hợp lệ
        TransferRequest validRequest = new TransferRequest(
            "ACC-123456",
            "987654321",
            "VCB", // Ngân hàng Vietcombank hợp lệ
            new BigDecimal("50000"), // 50,000 VND > 10,000 VND (Hợp lệ)
            "Chuyen tien thanh toan an trua"
        );
        validateAndPrint(validRequest, "Case 1: Yêu cầu chuyển khoản hợp lệ");

        // Case 2: Yêu cầu chuyển khoản KHÔNG hợp lệ (Vi phạm toàn bộ ràng buộc)
        TransferRequest invalidRequest = new TransferRequest(
            "   ", // Vi phạm @NotBlank (Trống)
            "123", // Vi phạm @Size(min=5) (Số tài khoản quá ngắn)
            "XYZ", // Vi phạm @ValidBankCode (Ngân hàng không hỗ trợ)
            new BigDecimal("5000"), // Vi phạm @DecimalMin (5,000 VND <= 10,000 VND)
            "Noi dung nhung so tien nho"
        );
        validateAndPrint(invalidRequest, "Case 2: Yêu cầu chuyển khoản KHÔNG hợp lệ");

        // Case 3: Yêu cầu chuyển khoản thiếu thông tin (Null values)
        TransferRequest nullFieldsRequest = new TransferRequest(
            null, // Vi phạm @NotBlank
            null, // Vi phạm @NotBlank
            null, // Vi phạm @NotBlank (Mã ngân hàng trống)
            null, // Vi phạm @NotNull
            null
        );
        validateAndPrint(nullFieldsRequest, "Case 3: Yêu cầu chuyển khoản thiếu các trường bắt buộc");

        log.info("========================================================================");
        log.info("HOÀN THÀNH DEMO VALIDATION");
        log.info("========================================================================");
    }

    private void validateAndPrint(TransferRequest request, String scenarioName) {
        log.info("------------------------------------------------------------------------");
        log.info("Kiểm tra kịch bản: {}", scenarioName);
        log.info("Dữ liệu Request: {}", request);
        
        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
        
        if (violations.isEmpty()) {
            log.info(">>> [HỢP LỆ] Yêu cầu chuyển khoản HỢP LỆ! Không có lỗi nào.");
        } else {
            log.error(">>> [KHÔNG HỢP LỆ] Phát hiện {} lỗi ràng buộc dữ liệu:", violations.size());
            int index = 1;
            for (ConstraintViolation<TransferRequest> violation : violations) {
                log.error("  Lỗi #{}: Trường '{}' - Giá trị không hợp lệ: [{}] - Thông báo: {}",
                    index++,
                    violation.getPropertyPath(),
                    violation.getInvalidValue(),
                    violation.getMessage()
                );
            }
        }
    }
}
