package ru.dz.autoservice.service.impl;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.dz.autoservice.entity.Owner;
import ru.dz.autoservice.exception.ResourceNotFoundException;
import ru.dz.autoservice.repository.OwnerRepository;
import ru.dz.autoservice.service.OwnerService;

@Service
@RequiredArgsConstructor
@Transactional
public class OwnerServiceImpl implements OwnerService {

    private final OwnerRepository ownerRepository;

    @Override
    public Owner create(String fullName, String phone, String email) {
        return ownerRepository.save(new Owner(fullName, normalizePhone(phone), email));
    }

    @Override
    public Owner getById(Long id) {
        return ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found: id=" + id));
    }

    @Override
    public List<Owner> findAll() {
        return ownerRepository.findAll();
    }

    @Override
    public Owner findByPhone(String phone) {
        String normalized = normalizePhone(phone);
        return ownerRepository.findByPhone(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found: phone=" + normalized));
    }

    private String normalizePhone(String phone) {
        if (phone == null) {
            return null;
        }
        String value = phone.trim();
        if (value.startsWith("7") && !value.startsWith("+")) {
            value = "+" + value;
        }
        return value;
    }
}
