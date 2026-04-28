package entity;

import java.sql.Timestamp;//这里是sql包
import java.time.LocalDateTime;
import java.util.Objects;

public class Users {
    private Integer id;
    private String username;
    private String password;
    //private LocalDateTime createTime;//这个类型是错误的
    private Timestamp createTime;


    public Users() {
    }

    public Users(String username, String password) {
        this.username = username;
        this.password = password;
        this.id = -1;
        this.createTime = null;
    }

    public Users(Integer id, String username, String password, Timestamp createTime) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.createTime = createTime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Users users = (Users) o;
        return id == users.id && Objects.equals(username, users.username) && Objects.equals(password, users.password) && Objects.equals(createTime, users.createTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, password, createTime);
    }
}
