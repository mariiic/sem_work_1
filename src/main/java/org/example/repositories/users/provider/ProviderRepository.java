package org.example.repositories.users.provider;

import org.example.helpers.dto.ProviderDTO;
import org.example.models.users.Provider;

import java.util.List;

public interface ProviderRepository {
    void saveProviderOnExistingUser(Provider provider);
    Provider getProviderById(Long id);
    ProviderDTO getProviderDTOById(Long id);
    List<ProviderDTO> getAllProvidersInOrder(String order, int offset, int limit);
    List<ProviderDTO> getAllProvidersByServiceTypeInOrder(Long serviceTypeId, String order, int offset, int limit);
    void updateProviderById(Provider provider);
    void deleteProviderById(Long id);
}
