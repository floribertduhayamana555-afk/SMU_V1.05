package com.smu.league.mapping.util;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.ArrayList;
import java.util.List;

public final class GrantedAuthorities {
    private GrantedAuthorities() {
        // utility class
    }
    public static List<GrantedAuthority> get(List<String> permissions) {
        List<GrantedAuthority> grantedAuthorities = new ArrayList<>();
        for (String permission : permissions) {
            if (permission != null && !permission.isBlank()) {
                grantedAuthorities.add(new SimpleGrantedAuthority(permission));
            }
        }
        return grantedAuthorities;
    }
}
