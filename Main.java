import java.sql.*;
import java.util.*;
import java.io.*;

import models.User;
import models.Account;
import models.dataObj.UserObj;

public class Main {

    private static String url;
    private static String user;
    private static String password;
    
    static {
        loadDatabaseConfig();
    }
    
    private static void loadDatabaseConfig() {
        Properties props = new Properties();
        try (FileInputStream input = new FileInputStream("config.properties")) {
            props.load(input);
            url = props.getProperty("db.url");
            user = props.getProperty("db.user");
            password = props.getProperty("db.password");
        } catch (IOException e) {
            System.err.println("Error loading database configuration: " + e.getMessage());
            System.err.println("Please make sure config.properties file exists and contains database credentials.");
            System.exit(1);
        }
    }
    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            Connection conn = DriverManager.getConnection(url, user, password);
            Statement stmt = conn.createStatement();
            Scanner sc = new Scanner(System.in);

            boolean flag = true;
            boolean lg_flag = true;
            boolean acc_flag = true;
            String email;

            User user = new User(conn, sc);

            while(flag){
                try {
                    System.out.println("\n=================================");
                    System.out.println("       Welcome to BankLite.      ");
                    System.out.println("=================================");
                    System.out.println("A simple banking system (CRUD Demo)");
                    System.out.println();
                    System.out.println("Choose an option:");
                    System.out.println("1. Register");
                    System.out.println("2. Login");
                    System.out.println("3. Exit");
                    System.out.println();
                    System.out.print("Enter your choice: ");
                    int choice = sc.nextInt();
                    System.out.println();
                    switch (choice){
                        case 1: 
                            user.register();
                            break;
                        case 2:
                            UserObj userData = user.login();
                            if (userData != null) {
                                System.out.println("Logged in Successfully!!!");
                                System.out.println();

                                Account account = new Account(conn, sc);
                                
                                while(lg_flag){
                                    try {
                                        System.out.println("\n=================================");
                                        System.out.println("     Welcome, "+userData.getName()+" (ID: "+userData.getId()+" )");
                                        System.out.println("=================================");
                                        if (account.noAccount(userData)) {
                                            System.out.println();
                                            System.out.println("YOU DONT HAVE ANY ACCOUNT, PLEASE CREATE ONE => \n");
                                            account.createAccount(userData);
                                            
                                        } else {
                                            account.showAccount(userData);
                                            System.out.println();
                                            System.out.println("Choose an option:");
                                            System.out.println("1. Create New Account");
                                            System.out.println("2. Make a Deposit");
                                            System.out.println("3. Make a Withdrawal");
                                            System.out.println("4. Transfer Money");
                                            System.out.println("5. View Transaction History");
                                            System.out.println("6. Logout");
                                            System.out.println();
                                            System.out.print("Enter your choice: ");
                                            int lg_choice = sc.nextInt();
                                            System.out.println();
                                            switch (lg_choice){
                                                case 1: 
                                                    account.createAccount(userData);
                                                    break;
                                                case 2:
                                                    account.makeDeposit(userData);
                                                    break;
                                                case 3:
                                                    account.makeWithdrawl(userData);
                                                    break;
                                                case 4:
                                                    account.makeTransfer(userData);
                                                    break;
                                                case 5:
                                                    account.showTransactions(userData);
                                                    break;
                                                case 6:
                                                    lg_flag = false;
                                            } 
                                            
                                        }
                                        
                                    } catch (InputMismatchException e) {
                                        System.out.println("❌ Invalid input type. Please enter a number.");
                                        sc.nextLine();
                                    }
                                }

                            } else {
                                System.out.println("Email or Password is wrong! Please try again!!!");
                            }
                            break;
                        case 3:
                            flag = false;
                            break;
                        default:
                            System.out.println("❌ Invalid choice. Try again.");   
                    }
                } catch (InputMismatchException e) {
                    System.out.println("❌ Invalid input type. Please enter a number.");
                    sc.nextLine();
                }
            }

            stmt.close();
            conn.close();
            
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
