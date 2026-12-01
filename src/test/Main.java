package test;
import java.util.Scanner;
import model.*;
import enums.*;
import exceptions.*;


public class Main {

    public static void main(String[] args){

        //Variables

        String userName;
        String id;

        String password = "";
        String fullName = "";
        String email = "";
        String phone = "";
        boolean superAdmin = false;

        //Input system

        Scanner input = new Scanner(System.in);
        System.out.println("Enter id : ");
        id = input.nextLine();
        System.out.println("Enter userName : ");
        userName = input.nextLine();
        System.out.println("Enter password : ");
        password = input.nextLine();
        System.out.println("Enter fullname : ");
        fullName = input.nextLine();
        System.out.println("Enter email : ");
        email = input.nextLine();
        System.out.println("Enter phone : ");
        phone = input.nextLine();
        System.out.println("Are you a super user : (True or false) : ");
        superAdmin = input.nextBoolean();
        //Super admin object

        User admin = new Admin(id, userName, password, fullName, email, phone, superAdmin);
        Admin super_admin = new Admin(id ,userName, password, fullName, email, phone, superAdmin);


    }
}
