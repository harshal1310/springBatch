package com.springbatch.springbatch.Entity;

import com.opencsv.bean.CsvBindByName;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name="customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Customer {
    //id,firstName,lastName,email,gender,contactNo,country,dob
    @Id
    @CsvBindByName(column = "id")
    private int id;

    @CsvBindByName(column = "first_name")
    @Column(name="first_name")
    private String firstName;

    @CsvBindByName(column = "last_name")
    @Column(name="last_name")
    private String lastName;

    @CsvBindByName(column = "email")
    private String email;

    @CsvBindByName(column = "gender")
    private String gender;

    @CsvBindByName(column = "contact_no")
    @Column(name="contact_no")
    private String contactNo;

    @CsvBindByName(column = "country")
    private String country;

    @CsvBindByName(column = "dob")
    private String dob;

    @Override
    public String toString() {
        return "firstName=" + firstName + ", lastName=" + lastName + ", email=" + email;
    }
}
