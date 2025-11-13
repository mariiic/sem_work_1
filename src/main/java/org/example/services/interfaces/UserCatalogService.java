package org.example.services.interfaces;

import org.example.helpers.dto.ProviderDTO;
import org.example.models.users.User;

import java.util.List;

public interface UserCatalogService {
    List<ProviderDTO> getAllProvidersInOrder(String order, int page);
    List<ProviderDTO> getAllProvidersByServiceTypeInOrder(Long serviceTypeId, String order, int page);
    ProviderDTO getProviderById(Long providerId);
    User getUserById(Long userId);
}
