package com.spring_ai.chat.Memory.utils;

import com.spring_ai.chat.Memory.service.impl.CustomUserDetail;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtUtils {

    @Value("${jwt.jwtExpirationMs}")
    private int jwtExpirationMs;

    @Value("${jwt.jwtSecrete}")
    private String jwtSecrete;

    public String getJwtFromHeader(HttpServletRequest request){

        String token = request.getHeader("Authorization");

        if (token != null && token.startsWith("Bearer ")){
            return token.substring(7);
        }
        return null;
    }

    public String generateTokenForUser(UserDetails userDetails){
        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        CustomUserDetail custom = (CustomUserDetail) userDetails;
        return Jwts
                .builder()
                .claim("userId" ,custom.getUserId())
                .claim("username" ,custom.getUsername())
                .claim("email" ,custom.getEmail())
                .claim("role" ,roles)
                .setIssuedAt(new Date())
                .setExpiration(new Date((new Date().getTime())+jwtExpirationMs))
                .signWith(key())
                .compact();
    }

    public Claims extractClaims(String token){
        return Jwts
                .parserBuilder()
                .setSigningKey(key())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Long getUserIdFromToken(String token){
        return extractClaims(token).get("userId" , Long.class);
    }

    public String getUsernameFromToken(String token){
        return extractClaims(token).get("username" ,String.class);
    }

    public String getEmailFromToken(String token){
        return extractClaims(token).get("email" , String.class);
    }

    public String getRoleFromToken(String token){
        return extractClaims(token).get("role" , String.class);
    }

    public boolean validateToken(String token){
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key())
                    .build()
                    .parseClaimsJws(token);

            return true;
        }catch (JwtException e){
            e.printStackTrace();
        }catch (Exception e){
            e.printStackTrace();
        }
        return false;
    }

    public Key key(){
        return Keys.hmacShaKeyFor(
                Decoders.BASE64URL.decode(jwtSecrete)
        );
    }
}
