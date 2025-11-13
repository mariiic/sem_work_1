package org.example.helpers.enums;

import lombok.Getter;

@Getter
public enum ReviewAuthorType {
    CLIENT("CLIENT"),
    PROVIDER("PROVIDER");

    private String type;

    ReviewAuthorType(String type) {
        this.type = type;
    }
}
