package GuestHouseReservation_new;

import java.io.File;
import java.io.FileWriter;
import java.util.Scanner;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.*;

public class BookingsFeature {

    public static void showBookingsMenu(Scanner input) {
        while (true) {
            System.out.println("\n=== BOOKING MANAGEMENT ===");
            System.out.println("1. View all bookings");
            System.out.println("2. Add a booking");
            System.out.println("3. Generate report (save to XML + Text)");
            System.out.println("4. Back to Admin Menu");
            System.out.print("Enter choice: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1":
                    viewBookings();
                    break;
                case "2":
                    addBooking(input);
                    break;
                case "3":
                    generateReport();
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    //  Read XML
    private static void viewBookings() {
        try {
            File xmlFile = new File("bookings.xml");
            if (!xmlFile.exists()) {
                System.out.println("No bookings found.");
                return;
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            NodeList bookingList = doc.getElementsByTagName("booking");

            System.out.println("\n--- Booking Records ---");
            for (int i = 0; i < bookingList.getLength(); i++) {
                Element booking = (Element) bookingList.item(i);
                String id = booking.getElementsByTagName("id").item(0).getTextContent();
                String name = booking.getElementsByTagName("customer").item(0).getTextContent();
                String room = booking.getElementsByTagName("room").item(0).getTextContent();
                String date = booking.getElementsByTagName("date").item(0).getTextContent();

                System.out.println("ID: " + id + " | Customer: " + name + " | Room: " + room + " | Date: " + date);
            }
        } catch (Exception e) {
            System.out.println("Error reading bookings: " + e.getMessage());
        }
    }

    //  Add new booking + write to XML
    private static void addBooking(Scanner input) {
        try {
            System.out.print("Enter booking ID: ");
            String id = input.nextLine();
            System.out.print("Enter customer name: ");
            String name = input.nextLine();
            System.out.print("Enter room type: ");
            String room = input.nextLine();
            System.out.print("Enter date (YYYY-MM-DD): ");
            String date = input.nextLine();

            File xmlFile = new File("bookings.xml");
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc;

            // if file doesn’t exist → create new XML root
            if (!xmlFile.exists()) {
                doc = builder.newDocument();
                Element root = doc.createElement("bookings");
                doc.appendChild(root);
            } else {
                doc = builder.parse(xmlFile);
                doc.getDocumentElement().normalize();
            }

            Element root = doc.getDocumentElement();
            Element booking = doc.createElement("booking");

            Element eId = doc.createElement("id");
            eId.setTextContent(id);
            booking.appendChild(eId);

            Element eCustomer = doc.createElement("customer");
            eCustomer.setTextContent(name);
            booking.appendChild(eCustomer);

            Element eRoom = doc.createElement("room");
            eRoom.setTextContent(room);
            booking.appendChild(eRoom);

            Element eDate = doc.createElement("date");
            eDate.setTextContent(date);
            booking.appendChild(eDate);

            root.appendChild(booking);

            // save XML changes
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(xmlFile);
            transformer.transform(source, result);

            System.out.println("Booking added and saved to XML.");

        } catch (Exception e) {
            System.out.println("Error saving booking: " + e.getMessage());
        }
    }

    //  Generate report to XML + Text file
    private static void generateReport() {
        try {
            File xmlFile = new File("bookings.xml");
            if (!xmlFile.exists()) {
                System.out.println("No bookings to report.");
                return;
            }

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            NodeList bookingList = doc.getElementsByTagName("booking");
            int count = bookingList.getLength();

            // --- Create XML Summary ---
            Document reportDoc = builder.newDocument();
            Element reportRoot = reportDoc.createElement("bookingReport");
            reportDoc.appendChild(reportRoot);

            Element totalBookings = reportDoc.createElement("totalBookings");
            totalBookings.setTextContent(String.valueOf(count));
            reportRoot.appendChild(totalBookings);

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            DOMSource source = new DOMSource(reportDoc);
            StreamResult result = new StreamResult(new File("booking_report.xml"));
            transformer.transform(source, result);

            // --- Create Text Report ---
            FileWriter writer = new FileWriter("booking_report.txt");
            writer.write("=== GUESTHOUSE BOOKING REPORT ===\n");
            writer.write("Total bookings: " + count + "\n");
            writer.write("--------------------------------\n");

            for (int i = 0; i < bookingList.getLength(); i++) {
                Element booking = (Element) bookingList.item(i);
                String id = booking.getElementsByTagName("id").item(0).getTextContent();
                String name = booking.getElementsByTagName("customer").item(0).getTextContent();
                String room = booking.getElementsByTagName("room").item(0).getTextContent();
                String date = booking.getElementsByTagName("date").item(0).getTextContent();

                writer.write("Booking ID: " + id + "\n");
                writer.write("Customer: " + name + "\n");
                writer.write("Room: " + room + "\n");
                writer.write("Date: " + date + "\n");
                writer.write("--------------------------------\n");
            }

            writer.close();

            System.out.println("Reports generated successfully: booking_report.xml and booking_report.txt");

        } catch (Exception e) {
            System.out.println("Error generating report: " + e.getMessage());
        }
    }
}
