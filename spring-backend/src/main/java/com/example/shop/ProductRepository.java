package com.example.shop;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
            select p from Product p
            where (lower(p.name) like lower(concat('%', :keyword, '%'))
                   or lower(p.category) like lower(concat('%', :keyword, '%'))
                   or lower(p.description) like lower(concat('%', :keyword, '%')))
              and p.price <= :maxPrice
            order by p.price asc
            """)
    List<Product> search(@Param("keyword") String keyword, @Param("maxPrice") double maxPrice);
}
