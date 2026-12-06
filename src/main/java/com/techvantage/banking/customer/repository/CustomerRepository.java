package com.techvantage.banking.customer.repository;

import com.techvantage.banking.customer.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, String> {

    /** Case-insensitive search across ID, names, e-mail and city. */
    @Query("""
            select c from Customer c
            where lower(c.customerId) like lower(concat('%', :q, '%'))
               or lower(c.firstName)  like lower(concat('%', :q, '%'))
               or lower(c.lastName)   like lower(concat('%', :q, '%'))
               or lower(c.email)      like lower(concat('%', :q, '%'))
               or lower(c.city)       like lower(concat('%', :q, '%'))
            """)
    Page<Customer> search(@Param("q") String query, Pageable pageable);

    /** Highest existing ID, used to allocate the next CUSTnnnnnn identifier. */
    @Query("select max(c.customerId) from Customer c")
    String findMaxCustomerId();
}
