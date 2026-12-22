package com.kartops.product.productService;

import com.kartops.product.model.Product;
import com.kartops.product.service.ProductService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

public class productServiceTest {

    private ProductService productService=new ProductService();


    @Test
    public void  shouldReturnAlltheProducts()
    {
        List<Product>products=productService.getAllProducts();

        assertEquals(3,products.size());
    }

    @Test
    public void shouldreturnProductWhenIdexists()
    {
        Optional<Product> product=productService.getProductById(2);

        assertTrue(product.isPresent());
        assertEquals("Mouse",product.get().getName());
        assertEquals(800,product.get().getPrice());
    }

    @Test
    public void shouldReturnEmptyWhenProductDoestNotExists()
    {
        Optional<Product> product=productService.getProductById(99);

        assertFalse(product.isPresent());
    }

}
