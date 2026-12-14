package lab.service;

import java.util.List;

public interface IProductService {
    void addToCart(String productName);
    List<String> getCartItems();
    double getProductPrice(String productName);
}
