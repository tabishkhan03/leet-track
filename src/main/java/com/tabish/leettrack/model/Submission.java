package com.tabish.leettrack.model;

import org.bson.types.ObjectId;
import java.util.Date;

public class Submission {

    private ObjectId id;          // Mongo _id
    private String userName;
    private String title;         // from API
    private String titleSlug;     // unique problem identifier
    private Date timestamp;       // converted from epoch
    private String language;      // lang

    // getters and setters
    public ObjectId getId(){
        return id;
    }

    public String getUserName(){
        return userName;
    }

    public String getTitle(){
        return title;
    }

    public String getTitleSlug() {
        return titleSlug;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public String getLanguage() {
        return language;
    }

    //setters

    public void setId(ObjectId id) {
        this.id = id;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setTitleSlug(String titleSlug) {
        this.titleSlug = titleSlug;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}