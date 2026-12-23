package model;

import java.util.Objects;

/** פרטי הזדהות של משתמש. */
public class Credentials {
    private String username;
    private String password;

    public Credentials(String username, String password) {
        setUsername(username);
        setPassword(password);
    }

    public String getUsername() { return username; }

    public String getPassword() { return password; }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty())
            throw new InvalidDataException("Username is empty");
        this.username = username.trim();
    }

    public void setPassword(String password) {
        if (password == null || password.length() < 4)
            throw new InvalidDataException("Password must have at least 4 characters");
        this.password = password;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Credentials)) return false;
        Credentials other = (Credentials) o;
        return username.equals(other.username) && password.equals(other.password);
    }

    @Override
    public int hashCode() {
        return Objects.hash(username, password);
    }

    /** הסיסמה לא מודפסת, מטעמי אבטחה. */
    @Override
    public String toString() {
        return "Credentials{username='" + username + "'}";
    }
}
