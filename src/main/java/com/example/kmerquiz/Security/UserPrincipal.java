package com.example.kmerquiz.Security;

import com.example.kmerquiz.entities.User;
import com.example.kmerquiz.utils.RoleUser;
import com.example.kmerquiz.utils.UserStatut;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserPrincipal implements UserDetails {

    private final String idUser;
    private final String pseudoUser;
    private final String passwordUser;
    private final RoleUser roleUser;
    private final UserStatut statutUser;
    private final List<SimpleGrantedAuthority> authorities;

    public UserPrincipal(User user) {
        this.idUser = user.getIdUser();
        this.pseudoUser = user.getPseudoUser();
        this.passwordUser = user.getPasswordUser();
        this.roleUser = user.getRoleUser();
        this.statutUser = user.getUserStatut();
        // Préfixe ROLE_ obligatoire pour que hasRole("ADMIN") fonctionne
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + roleUser.name()));
    }

    public String getIdUser() {
        return idUser;
    }

    public RoleUser getRoleUser() {
        return roleUser;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordUser;
    }

    @Override
    public String getUsername() {
        return pseudoUser;
    }

    @Override
    public boolean isEnabled() {
        // À adapter aux valeurs réelles de ton enum UserStatut
        return statutUser == UserStatut.ACTIVE;
    }
}