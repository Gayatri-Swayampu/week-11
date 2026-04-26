package org.example;

import org.example.Employee;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;
import java.util.Scanner;

public class HibernateExample {

    private static SessionFactory factory = new Configuration()
            .configure("hibernate.cfg.xml")
            .addAnnotatedClass(Employee.class)
            .buildSessionFactory();

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int choice;

        do {
            System.out.println("\n------ Hibernate Employee Management ------");
            System.out.println("1. Insert Employee");
            System.out.println("2. View All Employees");
            System.out.println("3. Update Employee Salary");
            System.out.println("4. Delete Employee");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();

            switch (choice) {
                case 1 -> insertEmployee(sc);
                case 2 -> viewEmployees();
                case 3 -> updateEmployee(sc);
                case 4 -> deleteEmployee(sc);
                case 5 -> System.out.println("Exiting...");
                default -> System.out.println("Invalid choice!");
            }

        } while (choice != 5);

        factory.close();
        sc.close();
    }

    // INSERT
    private static void insertEmployee(Scanner sc) {
        System.out.print("Enter Employee ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Salary: ");
        double salary = sc.nextDouble();

        Employee emp = new Employee(id, name, salary);

        try (Session session = factory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.save(emp);
            tx.commit();
            System.out.println("Employee inserted successfully!");
        }
    }

    // VIEW
    private static void viewEmployees() {
        try (Session session = factory.openSession()) {
            List<Employee> employees = session.createQuery("from Employee", Employee.class).list();

            System.out.println("\n--- Employee List ---");
            for (Employee e : employees) {
                System.out.println(e);
            }
        }
    }

    // UPDATE
    private static void updateEmployee(Scanner sc) {
        System.out.print("Enter Employee ID to update: ");
        int id = sc.nextInt();

        try (Session session = factory.openSession()) {
            Employee e = session.get(Employee.class, id);

            if (e != null) {
                System.out.print("Enter new Salary: ");
                double newSalary = sc.nextDouble();

                Transaction tx = session.beginTransaction();
                e.setSalary(newSalary);
                session.update(e);
                tx.commit();

                System.out.println("Employee updated: " + e);
            } else {
                System.out.println("Employee not found.");
            }
        }
    }

    // DELETE
    private static void deleteEmployee(Scanner sc) {
        System.out.print("Enter Employee ID to delete: ");
        int id = sc.nextInt();

        try (Session session = factory.openSession()) {
            Employee e = session.get(Employee.class, id);

            if (e != null) {
                Transaction tx = session.beginTransaction();
                session.delete(e);
                tx.commit();

                System.out.println("Employee deleted: " + e);
            } else {
                System.out.println("Employee not found.");
            }
        }
    }
}