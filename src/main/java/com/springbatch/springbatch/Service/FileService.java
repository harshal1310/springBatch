package com.springbatch.springbatch.Service;

import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.springbatch.springbatch.Entity.Customer;
import com.springbatch.springbatch.Repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;

@Service
public class FileService {

    @Autowired
    private CustomerRepository customerRepository;

    public void readCsvAndSave()  throws IOException {
        customerRepository.deleteAll();
        try {
            CsvToBean<Customer> csvToBean = new CsvToBeanBuilder<Customer>(new FileReader("src/main/resources/customers.csv"))
                    .withType(Customer.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build();

            List<Customer> customers = csvToBean.parse();

            for (Customer customer : customers) {
             //   System.out.println("customers: " + customers.toString());

            }


            customerRepository.saveAll(customers);
            System.out.println("Saved " + customers.size() + " customers to DB!");

        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
