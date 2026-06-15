package com.unimelb.swen90007.domain.accounts;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Rider extends User implements UserDetails {

    public Rider(String firstname, String lastname, String email, String password, int userID) {
        super(firstname, lastname, email, password, userID, "rider");
    }
    public Rider(String firstname, String lastname, String email, String password) {
        super(firstname, lastname, email, password, "rider");
    }
}
