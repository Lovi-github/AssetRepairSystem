package com.assetrepair.system;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenBcrypt {
    public static void main(String[] args) {
        BCryptPasswordEncoder e = new BCryptPasswordEncoder();
        String existingHash = "$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36PQm4sEPhMNPfFhgHqXVGa";
        System.out.println("Test with 123456 and hash from DB:");
        System.out.println("  Matches: " + e.matches("123456", existingHash));
        System.out.println("  New hash: " + e.encode("123456"));
    }
}
