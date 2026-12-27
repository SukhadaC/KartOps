package com.kartops.product.service;

import com.kartops.product.model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private Product product;


    private final List<Product> productList=List.of(
            new Product(1,"Keyboard",1500.0),
            new Product(2,"Mouse",800.0),
            new Product(3,"Monitor",12000),
            new Product(4,"Laptop",70000));



    public List<Product>getAllProducts()
    {
        return productList;
    }

    public Optional<Product> getProductById(int id)
    {
        return productList.stream().filter(product->product.getId()==id).findFirst();
    }
}
