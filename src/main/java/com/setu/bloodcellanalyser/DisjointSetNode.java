package com.setu.bloodcellanalyser;

public class DisjointSetNode<T> { // taken from Lecture notes
    public DisjointSetNode<?> parent=null;
    public T data;
    public DisjointSetNode(T data) {
        this.data=data;
    }
//Add getters and setters for attributes, etc.
}
