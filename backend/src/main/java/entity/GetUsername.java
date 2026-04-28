package entity;

import java.util.Objects;

public class GetUsername {
    private String username;

    public GetUsername(String username) {
        this.username = username;
    }

    public GetUsername() {
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        GetUsername that = (GetUsername) o;
        return Objects.equals(username, that.username);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(username);
    }
}
