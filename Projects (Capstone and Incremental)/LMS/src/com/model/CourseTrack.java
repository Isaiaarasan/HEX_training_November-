package com.model;

public class CourseTrack {
    private long id;
    private Course course;
    private Track track;

    public CourseTrack() {
    }

    public CourseTrack(long id, Course course, Track track) {
        this.id = id;
        this.course = course;
        this.track = track;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public Track getTrack() {
        return track;
    }

    public void setTrack(Track track) {
        this.track = track;
    }

    @Override
    public String toString() {
        return "CourseTrack{" +
                "id=" + id +
                ", course=" + course +
                ", track=" + track +
                '}';
    }
}
