package org.example.repositories.users;

import org.example.models.users.Provider;
import org.example.helpers.dto.ProviderDTO;
import org.example.models.users.User;
import org.example.repositories.users.provider.ProviderRepository;
import org.example.repositories.users.user.UserRepository;

import java.util.List;

public class UserRepositoryFacade {
    private UserRepository userRepository;
    private ProviderRepository providerRepository;

    public UserRepositoryFacade(UserRepository userRepository, ProviderRepository providerRepository) {
        this.userRepository = userRepository;
        this.providerRepository = providerRepository;
    }

    public Long createUser(User user){
        Long userId =  userRepository.createUser(user);
        return userId;
    }

    public User getUserByLogin(String login){
        User user =  userRepository.getUserByLogin(login);
        return user;
    }

    public User getUserById(Long id){
        User user =  userRepository.getUserById(id);
        return user;
    }

    public Boolean isLoginExist(String login){
        return userRepository.isLoginExist(login);
    }

    public void updateUserById(User user){
        userRepository.updateUserById(user);
    }

    public void updateIsProvideByUserId(Long userId, Boolean isProvider){
        userRepository.updateIsProviderById(userId, isProvider);
    }

    public void deleteUserById(Long id){
        User user = getUserById(id);
        if (user.isServiceProvider()){
            deleteProviderById(id);
        }
        userRepository.deleteUserById(id);
    }

    public void saveProviderOnExistingUser(Provider provider){
        userRepository.updateIsProviderById(provider.getUserId(), true);
        providerRepository.saveProviderOnExistingUser(provider);
    }

    public Provider getProviderById(Long id){
        return providerRepository.getProviderById(id);
    }

    public ProviderDTO getProviderDTOById(Long id){
        return providerRepository.getProviderDTOById(id);
    }

    public List<ProviderDTO> getAllProvidersInOrder(String order, int offset, int limit){
        return providerRepository.getAllProvidersInOrder(order, offset, limit);
    }

    public List<ProviderDTO> getAllProvidersByServiceTypeInOrder(Long serviceTypeId, String order, int offset, int limit){
        return providerRepository.getAllProvidersByServiceTypeInOrder(serviceTypeId, order, offset, limit);
    }

    public void updateProviderById(Provider provider){
        providerRepository.updateProviderById(provider);
    }

    public void deleteProviderById(Long id){
        userRepository.updateIsProviderById(id, false);
        providerRepository.deleteProviderById(id);
    }

}
