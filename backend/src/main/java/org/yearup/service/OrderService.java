package org.yearup.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.yearup.models.*;
import org.yearup.repository.OrderLineItemRepository;
import org.yearup.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;

    private final ShoppingCartService shoppingCartService;
    private final ProfileService profileService;
    private final ProductService productService;

    @Autowired
    public OrderService(OrderRepository orderRepository,
                        OrderLineItemRepository orderLineItemRepository,
                        ShoppingCartService shoppingCartService,
                        ProfileService profileService,
                        ProductService productService) {
        this.orderRepository = orderRepository;
        this.orderLineItemRepository = orderLineItemRepository;
        this.shoppingCartService = shoppingCartService;
        this.profileService = profileService;
        this.productService = productService;
    }

    public Order createOrder (int userId) {
        Profile userProfile = this.profileService.getProfile(userId);
//        if (userProfile.getAddress().isBlank()) {
//            return null;
//        }
        ShoppingCart userShoppingCart = this.shoppingCartService.getByUserId(userId);
        Map<Integer, ShoppingCartItem> items = userShoppingCart.getItems();
        if (items.isEmpty()) {
            return null;
        }
        Order userOrder = new Order();
        userOrder.setAddress(userProfile.getAddress());
        userOrder.setCity(userProfile.getCity());
        userOrder.setDate(LocalDateTime.now());
        if (userShoppingCart.getTotal().compareTo(new BigDecimal("49.99")) > 0) {
            userOrder.setShippingAmount(BigDecimal.ZERO);
        }
        userOrder.setState(userProfile.getState());
        userOrder.setZip(userProfile.getZip());
        userOrder.setUserId(userId);

        this.orderRepository.save(userOrder);
        items.values()
                .forEach(item -> {
                    OrderLineItem userOrderLineItem = new OrderLineItem();
                    Product userProduct = item.getProduct();
                    if (userProduct.getStock() != 0) {
                        if (userProduct.getStock() >= item.getQuantity()) {
                            userOrderLineItem.setQuantity(item.getQuantity());
                            userProduct.setStock(userProduct.getStock() - item.getQuantity());
                            this.productService.update(userProduct.getProductId(), userProduct);
                            userOrderLineItem.setDiscount(item.getDiscountPercent());
                            userOrderLineItem.setOrderId(userOrder.getOrderId());
                            userOrderLineItem.setProductId(userProduct.getProductId());
                            userOrderLineItem.setSalesPrice(userProduct.getPrice());
                            if (!userOrderLineItem.getDiscount().equals(BigDecimal.ZERO)) {
                                userOrderLineItem.setSalesPrice(userProduct.getPrice().multiply(item.getDiscountPercent()));
                            }

                            this.orderLineItemRepository.save(userOrderLineItem);
//                            userProduct.setStock(userProduct.getStock() - item.getQuantity());
//                            this.productService.update(userProduct.getProductId(), userProduct);
                        }
                    }

                });
        this.shoppingCartService.deleteShoppingCart(userId);
        return this.orderRepository.save(userOrder);
    }


}
