package com.nexstudy.model;

public class Student {
    private String fullName;
    private String matricule;
    private String email;
    private String filiere;
    private String moyenne;
    private String classement;

    public Student(String fullName, String matricule, String email, String filiere, String moyenne, String classement) {
        this.fullName = fullName;
        this.matricule = matricule;
        this.email = email;
        this.filiere = filiere;
        this.moyenne = moyenne;
        this.classement = classement;
    }

    public String getFullName() {
        return fullName;
    }

    public String getMatricule() {
        return matricule;
    }

    public String getEmail() {
        return email;
    }

    public String getFiliere() {
        return filiere;
    }

    public String getMoyenne() {
        return moyenne;
    }

    public String getClassement() {
        return classement;
    }
}
