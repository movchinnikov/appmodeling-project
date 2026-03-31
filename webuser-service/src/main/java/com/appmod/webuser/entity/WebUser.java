package com.appmod.webuser.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "web_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebUser {

    @Id
    private String loginId;

    @Column(nullable = false)
    private String password;

    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserState state;
}
