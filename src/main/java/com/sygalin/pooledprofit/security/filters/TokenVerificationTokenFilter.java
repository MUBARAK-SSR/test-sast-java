package com.sygalin.pooledprofit.security.filters;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sygalin.pooledprofit.configurations.AppException;
import com.sygalin.pooledprofit.globalmodels.ResponseMessage;
import com.sygalin.pooledprofit.security.TokenManager;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Map;
@AllArgsConstructor
public class TokenVerificationTokenFilter extends OncePerRequestFilter {
    private TokenManager tokenManager;
    private ObjectMapper objectMapper;
    private Environment env;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String assoEaseToken = request.getHeader("X-MK");
        String clientSercret = request.getHeader("X-CLIENT");
        String tontineSecret = request.getHeader("X-TE");
        String belongHeader = request.getHeader("BELONG");
        if (clientSercret!=null){
            byte[] clientSecretDecoded = Base64.getDecoder().decode(clientSercret);
            String finalClientSecret=new String(clientSecretDecoded);
            String clientScretVar = env.getProperty("application.CLIENT-SECRET");
            if (finalClientSecret.equals(clientScretVar)){
                Collection<GrantedAuthority> authorities = new ArrayList<>();
                authorities.add(new SimpleGrantedAuthority("USER"));
                authorities.add(new SimpleGrantedAuthority("SYSTEM"));
                SecurityContextHolder.getContext().setAuthentication(
                        new UsernamePasswordAuthenticationToken("POOLEDPROFIT",null,authorities)
                );
            }
        }else{
            if (assoEaseToken!=null){
                System.out.println("Dans la vérification");
                ArrayList<String> claimsKey = new ArrayList<>();
                claimsKey.add("A-KEY");
                claimsKey.add("U-KEY");
                claimsKey.add("MNIU");
                claimsKey.add("STATE");
                claimsKey.add("VOTING");
                try {
                    Map<String, String> claims = tokenManager.getClaims(claimsKey, assoEaseToken);
                    String associationId = claims.get("A-KEY");
                    associationId = associationId.substring(1,associationId.length()-1);

                    String personId = claims.get("U-KEY");
                    personId = personId.substring(1,personId.length()-1);

                    String memberNiu = claims.get("MNIU");
                    memberNiu = memberNiu.substring(1,memberNiu.length()-1);

                    String state = claims.get("STATE");
                    state = state.substring(1,state.length()-1);
                    if (associationId != null && personId !=null && memberNiu!=null && state!=null){
                        request.setAttribute("identification", associationId);
                        request.setAttribute("memberNiu", memberNiu);
                        request.setAttribute("objectId", personId);
                        request.setAttribute("state", state);
                        request.setAttribute("belong",belongHeader);
                    }
                    Collection<GrantedAuthority> authorities = new ArrayList<>();
                    authorities.add(new SimpleGrantedAuthority("USER"));
                    authorities.add(new SimpleGrantedAuthority("POOL_USER"));
                    request.setAttribute("belong", "ASSOCIATION");
                    if (tontineSecret!=null){
                        System.out.println("la tontine");
                        ArrayList<String> tontineClaimsKey = new ArrayList<>();
                        tontineClaimsKey.add("SNIU");
                        tontineClaimsKey.add("TE");
                        tontineClaimsKey.add("BELONG");
                        tontineClaimsKey.add("MNIU");
                        Map<String, String> getClaimsTontine = tokenManager.getClaims(tontineClaimsKey, tontineSecret);
                        String subscriberNiu = getClaimsTontine.get("SNIU");
                        subscriberNiu = subscriberNiu.substring(1,subscriberNiu.length()-1);

                        String tontineId = getClaimsTontine.get("TE");
                        tontineId = tontineId.substring(1,tontineId.length()-1);

                        String belong = getClaimsTontine.get("BELONG");
                        belong = belong.substring(1,belong.length()-1);

                        String memberNiuTE = getClaimsTontine.get("MNIU");
                        memberNiuTE = memberNiuTE.substring(1,memberNiuTE.length()-1);
                        if (subscriberNiu!=null && tontineId!=null && belong!=null){
                            System.out.println("Info "+tontineId+" "+belong+" "+subscriberNiu);
                            request.setAttribute("tontineId", tontineId);
                            request.setAttribute("belong", belong);
                            request.setAttribute("subscriber", subscriberNiu);
                            request.setAttribute("memberNiu",memberNiuTE);
                            authorities.add(new SimpleGrantedAuthority("POOL_USER"));
                            authorities.add(new SimpleGrantedAuthority("POOL_USER_OFFICE_WRITER"));
                        }
                    }
                    SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken("POOLEDPROFIT",null,authorities)
                    );

                }catch (Exception e){
                    if (e.getLocalizedMessage().contains("Token has expired")){
                        ResponseMessage<String> responseMessage = new ResponseMessage<>();
                        responseMessage.setCode(HttpStatus.BAD_REQUEST.value());
                        responseMessage.setStatus(HttpStatus.BAD_REQUEST.value());
                        responseMessage.setError(e.getLocalizedMessage()+" Concern Member");
                        responseMessage.setMessage(e.getLocalizedMessage()+" Concern Member");
                        responseMessage.getData().add(e.getLocalizedMessage()+" Concern Member");
                        response.setStatus(HttpStatus.BAD_REQUEST.value());
                        response.getWriter().write(objectMapper.writeValueAsString(responseMessage));
                        return;
                    }else
                        throw new RuntimeException(e);
                }
            }
        }
        filterChain.doFilter(request,response);
    }
}
