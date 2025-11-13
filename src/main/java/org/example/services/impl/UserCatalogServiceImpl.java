package org.example.services.impl;

import org.example.helpers.PaginationUtil;
import org.example.helpers.dto.ProviderDTO;
import org.example.models.users.User;
import org.example.repositories.users.UserRepositoryFacade;
import org.example.services.interfaces.UserCatalogService;

import java.util.List;

public class UserCatalogServiceImpl implements UserCatalogService {
    private UserRepositoryFacade userRepository;
    private PaginationUtil paginationUtil;

    public UserCatalogServiceImpl(UserRepositoryFacade userRepository, PaginationUtil paginationUtil) {
        this.userRepository = userRepository;
        this.paginationUtil = paginationUtil;
    }

    @Override
    public List<ProviderDTO> getAllProvidersInOrder(String order, int page) {
        int offset = paginationUtil.countOffset(page);
        return userRepository.getAllProvidersInOrder(order, offset, PaginationUtil.PROVIDERS_PER_PAGE);
    }

    @Override
    public List<ProviderDTO> getAllProvidersByServiceTypeInOrder(Long serviceTypeId, String order, int page) {
        int offset = paginationUtil.countOffset(page);
        return userRepository.getAllProvidersByServiceTypeInOrder(serviceTypeId, order, offset, PaginationUtil.PROVIDERS_PER_PAGE);
    }

    @Override
    public ProviderDTO getProviderById(Long providerId) {
        return userRepository.getProviderDTOById(providerId);
    }

    @Override
    public User getUserById(Long userId) {
        return userRepository.getUserById(userId);
    }
}
