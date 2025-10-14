package GuestHouseReservation_new;

import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AdminMenu {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        showAdminMenu(input);
    }

    public static void showAdminMenu(Scanner input) {
        LocalDateTime ldt = LocalDateTime.now();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss");
        String formattedLdt = ldt.format(dtf);

        System.out.print("Enter your username: ");
        String name = input.nextLine();
        System.out.print("Enter your password: ");
        String pass = input.nextLine();

        if (name.equalsIgnoreCase("admin") && pass.equalsIgnoreCase("admin123")) {
            System.out.println("\nWelcome admin. The time now is " + formattedLdt);

            while (true) {
                System.out.println("\n===== ADMIN MENU =====");
                System.out.println("1. Manage Guesthouse Rooms");
                System.out.println("2. Manage Staff Accounts");
                System.out.println("3. View Bookings and Reports");
                System.out.println("4. Task Management");
                System.out.println("5. Complaints Management");
                System.out.println("6. Lost & Found Management");
                System.out.println("7. Logout");
                System.out.print("Enter your choice: ");
                String choice = input.nextLine();

                switch (choice) {
                    case "1":
                        RoomsFeature.showManageRooms(input);
                        break;
                    case "2":
                        StaffFeature.showManageStaff(input);
                        break;
                    case "3":
                        BookingsFeature.showBookingsMenu(input);
                        break;
                    case "4":
                        TaskFeature.showTaskMenu(input);
                        break;
                    case "5":
                        ComplaintsFeature.showComplaintsMenu(input);
                        break;
                    case "6":
                        LostFoundFeature.showLostFoundMenu(input);
                        break;
                    case "7":
                        System.out.println("Logging out...");
                        return;
                    default:
                        System.out.println("Invalid choice. Try again.");
                }
            }
        } else {
            System.out.println("Invalid login, please try again");
        }
    }
}

