package com.myblog.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("message")
public class Message{
    @TableId(type = IdType.AUTO)
    private Long id;
    private String content;
    private LocalDateTime createdAt;

    public Message(){}
    public Message(Long id, String  content, LocalDateTime createAt){
        this.id = id;
        this.content = content;
        this.createdAt = createAt;
    }

    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}
    public String getContent() { return content; }
    public void setContent(String c) { this.content = c; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime t) { this.createdAt = t; }


}