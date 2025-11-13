package org.example.models.users;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class User {
    private Long id;
    private String login;
    private String passwordHash;
    private String salt;
    private String telegram;
    private String phoneNumber;
    private boolean isServiceProvider;

    private Provider providerProfile;

    public void setProviderProfile(Provider providerProfile) {
        this.providerProfile = providerProfile;
    }
}
