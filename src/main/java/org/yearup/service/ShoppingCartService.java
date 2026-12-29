package org.yearup.service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;

import java.util.Optional;

@Service
public class ShoppingCartService
{
    // a shopping cart is built from cart rows plus a product lookup for each row
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductService productService;

    @Autowired
    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository, ProductService productService)
    {
        this.shoppingCartRepository = shoppingCartRepository;
        this.productService = productService;
    }

    public ShoppingCart getByUserId(int userId)
    {
        // load the user's cart rows, look up each product, and build the ShoppingCart
        ShoppingCart userShoppingCart = new ShoppingCart();
        this.shoppingCartRepository.findByUserId(userId)
                .forEach(i -> {
                    ShoppingCartItem item = new ShoppingCartItem();
                    item.setProduct(this.productService.getById(i.getProductId()));
                    item.setQuantity(i.getQuantity());
                    userShoppingCart.add(item);
                });
        return userShoppingCart;
    }

    // add additional methods here
    @Transactional
    public ShoppingCart addToCart(int userId, int productId) {
        Optional<CartItem> existingItem = this.shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        if (existingItem.isPresent()){
            existingItem.get().setQuantity(existingItem.get().getQuantity() + 1);
            this.shoppingCartRepository.save(existingItem.get());
            return getByUserId(userId);
        }
        CartItem cartItem = new CartItem();
        cartItem.setProductId(productId);
        cartItem.setUserId(userId);
//        existingItem.ifPresent(item -> {
//            item.setQuantity(item.getQuantity() + 1);
//        });
        this.shoppingCartRepository.save(cartItem);
        return getByUserId(userId);
    }
}
