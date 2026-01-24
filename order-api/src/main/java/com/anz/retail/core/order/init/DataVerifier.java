package com.anz.retail.core.order.init;

import com.anz.retail.core.order.dao.repository.CustomerRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DataVerifier {
    @Autowired
    private CustomerRepository customerRepository;
    
    @PostConstruct
    public void verifyData() {
        long count = customerRepository.count();
        System.out.println("############Customer count: " + count);
    }
}