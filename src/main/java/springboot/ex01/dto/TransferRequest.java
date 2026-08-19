package springboot.ex01.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import springboot.ex01.validation.ValidBankCode;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Java Record representing the transfer transaction request with input validation.
 *
 * @param senderAccountId       Source account ID of the logged-in user.
 * @param receiverAccountNumber Receiver's account number.
 * @param bankCode              Receiver's bank code (e.g., VCB, TCB, MB, BIDV, CTG, ACB).
 * @param amount                Transfer amount (BigDecimal, must be > 10,000 VND).
 * @param description           Transfer description/message.
 */
public record TransferRequest(
    @NotBlank(message = "ID tài khoản nguồn không được để trống")
    String senderAccountId,

    @NotBlank(message = "Số tài khoản nhận không được để trống")
    @Size(min = 5, max = 20, message = "Số tài khoản nhận phải từ 5 đến 20 ký tự")
    String receiverAccountNumber,

    @NotBlank(message = "Mã ngân hàng nhận không được để trống")
    @ValidBankCode
    String bankCode,

    @NotNull(message = "Số tiền chuyển khoản không được để trống")
    @DecimalMin(value = "10000", inclusive = false, message = "Số tiền chuyển khoản phải lớn hơn 10,000 VND")
    BigDecimal amount,

    @Size(max = 255, message = "Nội dung chuyển khoản không được vượt quá 255 ký tự")
    String description
) implements Serializable {}
