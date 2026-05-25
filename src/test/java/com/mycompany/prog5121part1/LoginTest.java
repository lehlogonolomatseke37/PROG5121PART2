/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package com.mycompany.prog5121part1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LoginTest {

    Login instance;

    @BeforeEach
    public void setUp() {
        // Must pass all 3 arguments!
        instance = new Login("u_ser", "Password1!", "+27845732771");
    }

    @Test
    public void testGetUsername() {
        assertEquals("u_ser", instance.getUsername());
    }

    @Test
    public void testLoginUser() {
        assertTrue(instance.LoginUser("Password1!"));
    }

    @Test
    public void testReturnLoginStatus() {
        assertEquals("Login Successful", instance.returnLoginStatus(true));
        assertEquals("Invalid username or password.", instance.returnLoginStatus(false));
    }
}