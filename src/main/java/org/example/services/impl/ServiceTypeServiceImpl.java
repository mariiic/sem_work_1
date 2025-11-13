package org.example.services.impl;

import org.example.models.ServiceType;
import org.example.repositories.ServiceTypeRepository;
import org.example.services.interfaces.ServiceTypeService;

import java.util.List;

public class ServiceTypeServiceImpl implements ServiceTypeService {
    private ServiceTypeRepository serviceTypeRepository;

    public ServiceTypeServiceImpl(ServiceTypeRepository serviceTypeRepository) {
        this.serviceTypeRepository = serviceTypeRepository;
    }

    @Override
    public List<ServiceType> getAllServiceTypes() {
        return serviceTypeRepository.getAllServiceTypes();
    }
}
