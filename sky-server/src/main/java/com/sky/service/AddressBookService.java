package com.sky.service;

import com.sky.entity.AddressBook;

import java.util.List;

public interface AddressBookService {

    void add(AddressBook addressBook);

    List<AddressBook> list();

    AddressBook findById(Long id);

    void update(AddressBook addressBook);

    void deleteById(Long id);

    AddressBook findDefault();

    void setDefault(Long id);
}