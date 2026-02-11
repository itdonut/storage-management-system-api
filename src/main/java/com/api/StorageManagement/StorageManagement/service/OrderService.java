package com.api.StorageManagement.StorageManagement.service;

import com.api.StorageManagement.StorageManagement.dto.order.CreateOrderRequest;
import com.api.StorageManagement.StorageManagement.dto.order.OrderResponse;
import com.api.StorageManagement.StorageManagement.dto.order.UpdateOrderRequest;
import com.api.StorageManagement.StorageManagement.entity.Order;
import com.api.StorageManagement.StorageManagement.entity.User;
import com.api.StorageManagement.StorageManagement.enums.OrderStatus;
import com.api.StorageManagement.StorageManagement.exception.InvalidStateTransitionException;
import com.api.StorageManagement.StorageManagement.exception.ResourceNotFoundException;
import com.api.StorageManagement.StorageManagement.mapper.OrderMapper;
import com.api.StorageManagement.StorageManagement.repository.OrderRepository;
import com.api.StorageManagement.StorageManagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final OrderMapper orderMapper;

    /**
     * State machine: allowed transitions for orders.
     */
    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = Map.of(
            OrderStatus.CREATED, Set.of(OrderStatus.APPROVED, OrderStatus.REJECTED, OrderStatus.CANCELLED),
            OrderStatus.APPROVED, Set.of(OrderStatus.COMPLETED, OrderStatus.CANCELLED),
            OrderStatus.REJECTED, Set.of(),
            OrderStatus.CANCELLED, Set.of(),
            OrderStatus.COMPLETED, Set.of());

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Order order = Order.builder()
                .itemId(request.getItemId())
                .user(user)
                .quantity(request.getQuantity() != null ? request.getQuantity() : 1)
                .notes(request.getNotes())
                .build();

        Order saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public OrderResponse updateOrder(Long id, UpdateOrderRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        if (request.getStatus() != null) {
            validateTransition(order.getStatus(), request.getStatus());
            order.setStatus(request.getStatus());
        }

        if (request.getQuantity() != null)
            order.setQuantity(request.getQuantity());
        if (request.getNotes() != null)
            order.setNotes(request.getNotes());

        Order saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    @Transactional
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found with id: " + id);
        }
        orderRepository.deleteById(id);
    }

    private void validateTransition(OrderStatus current, OrderStatus target) {
        Set<OrderStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());
        if (!allowed.contains(target)) {
            throw new InvalidStateTransitionException(
                    "Cannot transition order from " + current + " to " + target);
        }
    }
}
