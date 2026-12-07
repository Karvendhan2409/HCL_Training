package com.example.studentrecords;

public class StudentRecordApp {
    public static void main(String[] args) {
        StudentRecordRepository records = new StudentRecordRepository();
        records.addStudent(new Student("S1001", "Asha Kumar", "Computer Science"));
        records.addStudent(new Student("S1002", "Ravi Patel", "Mathematics"));

        System.out.println("Student records:");
        records.findAll().forEach(System.out::println);
        System.out.println("Lookup S1001: " + records.findById("S1001").orElseThrow());
    }
}
