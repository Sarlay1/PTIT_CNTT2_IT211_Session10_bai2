package com.example.session10_bai2.service;


import com.example.session10_bai2.dto.PaymentRequest;
import com.example.session10_bai2.entity.Order;
import com.example.session10_bai2.entity.User;
import com.example.session10_bai2.entity.UserAccount;
import com.example.session10_bai2.repository.OrderRepository;
import com.example.session10_bai2.repository.UserAccountRepository;
import com.example.session10_bai2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final UserRepository userRepository;
    private final UserAccountRepository accountRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public String pay(PaymentRequest request) {

        try {

            if (request.getAmount() == 9999) {
                throw new RuntimeException("Đứt kết nối DB");
            }

            User user = userRepository
                    .findById(request.getUserId())
                    .orElse(null);

            if (user == null) {

                log.warn(
                        "Không tìm thấy user id={}",
                        request.getUserId()
                );

                return "User không tồn tại";
            }

            Order order = orderRepository
                    .findById(request.getOrderId())
                    .orElse(null);

            if (order == null) {

                log.warn(
                        "Không tìm thấy order id={}",
                        request.getOrderId()
                );

                return "Order không tồn tại";
            }

            if (!order.getUser().getId().equals(user.getId())) {

                log.warn(
                        "User={} cố thanh toán order không thuộc quyền sở hữu",
                        user.getId()
                );

                return "Order không thuộc user";
            }

            if ("PAID".equals(order.getStatus())) {

                log.warn(
                        "Order={} đã được thanh toán trước đó",
                        order.getId()
                );

                return "Order đã PAID";
            }

            UserAccount account = accountRepository
                    .findByUserId(user.getId())
                    .orElse(null);

            if (account == null) {

                log.warn(
                        "Không tìm thấy account của user={}",
                        user.getId()
                );

                return "Account không tồn tại";
            }

            if (account.getBalance() < request.getAmount()) {

                log.warn(
                        "User={} không đủ số dư",
                        user.getId()
                );

                return "Không đủ tiền";
            }

            account.setBalance(
                    account.getBalance() - request.getAmount()
            );

            order.setStatus("PAID");

            accountRepository.save(account);
            orderRepository.save(order);

            log.info(
                    "Thanh toán thành công order={} user={} amount={}",
                    order.getId(),
                    user.getId(),
                    request.getAmount()
            );

            return "Thanh toán thành công";

        } catch (Exception e) {

            log.error(
                    "Lỗi hệ thống khi thanh toán order={} user={}",
                    request.getOrderId(),
                    request.getUserId(),
                    e
            );

            throw e;
        }
    }
}