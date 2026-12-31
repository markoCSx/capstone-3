package org.yearup.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.yearup.models.CartItem;
import org.yearup.models.Product;
import org.yearup.models.ShoppingCart;
import org.yearup.models.ShoppingCartItem;
import org.yearup.repository.ShoppingCartRepository;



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
                    Product product = this.productService.getById(i.getProductId());
                    item.setProduct(product);
                    if (product.getStock() >= i.getQuantity()){
                        item.setQuantity(i.getQuantity());
                        userShoppingCart.add(item);
                    } else {
                        this.shoppingCartRepository.delete(i);
                    }
                });
        return userShoppingCart;
    }

    public boolean validation (int userId, int productId, int test) {
        switch (test) {
            case 1 -> {
                Product product = this.productService.getById(productId);
                if (product == null) {
                    return true;
                }
                return false;
            }
            case 2 -> {
                CartItem existingItem = this.shoppingCartRepository.findByUserIdAndProductId(userId, productId);
                if (existingItem != null){
                    return true;
                }
                return false;
            }
            case 3 -> {
                ShoppingCart userShoppingCart = getByUserId(userId);
                ShoppingCartItem quantityCheck = userShoppingCart.get(productId);
                Product product = this.productService.getById(productId);
                if (product.getStock() == 0 || product.getStock() <= quantityCheck.getQuantity()) {
                    return true;
                }
                return false;
            }
            default -> {
                return true;
            }
        }

    }
    // add additional methods here
    public ShoppingCart addToCart(int userId, int productId) {
        //Checking for valid product
        if (validation(userId, productId, 1)) {
            return null;
        }
        if (validation(userId, productId, 2)) {
            if (validation(userId, productId, 3)) {
                return null;
            }
            CartItem existingItem = this.shoppingCartRepository.findByUserIdAndProductId(userId, productId);
            existingItem.setQuantity(existingItem.getQuantity() + 1);
            this.shoppingCartRepository.save(existingItem);
            return getByUserId(userId);
        }

        //"Creating" the item to add to the table
        CartItem cartItem = new CartItem();
        cartItem.setProductId(productId);
        cartItem.setUserId(userId);

        this.shoppingCartRepository.save(cartItem);
        return getByUserId(userId);
    }

    public ShoppingCart updateShoppingCart (int userId, ShoppingCartItem updatedShoppingCartItem, int productId) {
        //Checking for valid product
        if (validation(userId, productId, 1)) {
            return null;
        }
        if (!validation(userId, productId, 2)) {
            return null;
        }
        if (validation(userId, productId, 3)) {
            return null;
        }
        CartItem existingItem = this.shoppingCartRepository.findByUserIdAndProductId(userId, productId);
        existingItem.setQuantity(updatedShoppingCartItem.getQuantity());
        this.shoppingCartRepository.save(existingItem);
        return getByUserId(userId);
    }

    public ShoppingCart deleteShoppingCart (int userId) {
        this.shoppingCartRepository.deleteAll(this.shoppingCartRepository.findByUserId(userId));
        return getByUserId(userId);
    }
}
