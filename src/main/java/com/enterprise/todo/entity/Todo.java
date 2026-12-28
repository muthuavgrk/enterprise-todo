package com.enterprise.todo.entity;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="todos")
public class Todo {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=200) private String title;
 @Column(length=2000) private String description;
 @Column(nullable=false) private boolean completed;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @Version private Long version;
 @PrePersist void created(){createdAt=Instant.now();updatedAt=createdAt;}
 @PreUpdate void updated(){updatedAt=Instant.now();}
 public Long getId(){return id;} public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public boolean isCompleted(){return completed;} public void setCompleted(boolean v){completed=v;}
 public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
 public Long getVersion(){return version;}
}
