package ru.dz.autoservice.service;

import java.util.List;
import ru.dz.autoservice.entity.Owner;

public interface OwnerService {

    Owner create(String fullName, String phone, String email);

    Owner getById(Long id);

    List<Owner> findAll();

    Owner findByPhone(String phone);
}
