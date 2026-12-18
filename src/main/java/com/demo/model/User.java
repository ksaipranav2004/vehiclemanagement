package com.demo.model;

/** Account details exposed to the session and JSP. No password or hash is stored here. */
public final class User implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;
    private final String name;
    private final String username;
    private final String role;

    public User(int id, String name, String username, String role) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.role = role;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "ADMIN".equals(role); }
}
