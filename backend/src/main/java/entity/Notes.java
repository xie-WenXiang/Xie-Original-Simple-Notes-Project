package entity;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Objects;

public class Notes {
    private Integer id;
    private Integer userId;
    private String title;
    private String content;
    private Timestamp createTime;
    private Timestamp updateTime;

    public Notes() {
    }

    public Notes(Integer id, Integer userId, String title, String content, Timestamp createTime, Timestamp updateTime) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.content = content;
        this.createTime = createTime;
        this.updateTime = updateTime;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    public Timestamp getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Timestamp updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Notes notes = (Notes) o;
        return id == notes.id && userId == notes.userId && Objects.equals(title, notes.title) && Objects.equals(content, notes.content) && Objects.equals(createTime, notes.createTime) && Objects.equals(updateTime, notes.updateTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, title, content, createTime, updateTime);
    }
}
