package com.tutallerPuntoCom.generation.Services.Contracts;

public interface ChispaServiceI {

    public String ask(String question);
    String ask(String question, String userContext);
    public String askWithUserData(String question, String email);
}
