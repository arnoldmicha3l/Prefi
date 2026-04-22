package com.csit228.csit228_prefinal.data;

public class QuizRow {

    private int id;
    private String quizName;
    private int numItems;

    public QuizRow(int id, String quizName, int numItems) {
        this.id = id;
        this.quizName = quizName;
        this.numItems = numItems;
    }

    public int getId() {
        return id;
    }

    public String getQuizName() {
        return quizName;
    }

    public int getNumItems() {
        return numItems;
    }
}