package com.sygalin.pooledprofit.security;

import com.sygalin.pooledprofit.configurations.AppException;

import java.util.ArrayList;
import java.util.Map;

public interface TokenManager {
    void setDuration(String duration);
    String generateToken(Map<String,String> claims);
    boolean isCorrectToken(String token);
    Map<String,String> getClaims(ArrayList<String> claimsKeys, String token) throws Exception;
    void setForUser(String forUser);
}
