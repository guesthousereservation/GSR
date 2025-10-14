package GuestHouseReservation_new;

import java.io.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;
import org.xml.sax.SAXException;

public class RoomsFeature {

    private static final String FILE_NAME = "rooms.xml";

    public static void showManageRooms(java.util.Scanner input) {
        initializeXML();

        System.out.println("\n--- Manage Rooms ---");
        System.out.println("1. View all rooms");
        System.out.println("2. Add new room");
        System.out.println("3. Back to Admin Menu");
        System.out.print("Choose: ");
        String choice = input.nextLine();

        switch (choice) {
            case "1":
                viewRooms();
                break;
            case "2":
                addRoom(input);
                break;
            case "3":
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private static void initializeXML() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            try (PrintWriter writer = new PrintWriter(FILE_NAME)) {
                writer.println("<rooms>");
                writer.println("  <room><type>Single</type><price>40</price><capacity>1</capacity></room>");
                writer.println("  <room><type>Double</type><price>70</price><capacity>2</capacity></room>");
                writer.println("</rooms>");
                System.out.println("Created rooms.xml");
            } catch (Exception e) {
                System.out.println("Error creating rooms.xml: " + e.getMessage());
            }
        }
    }

    private static void viewRooms() {
        try {
            File xmlFile = new File(FILE_NAME);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            NodeList nList = doc.getElementsByTagName("room");
            System.out.println("\n--- Room List ---");
            for (int i = 0; i < nList.getLength(); i++) {
                Node node = nList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element e = (Element) node;
                    System.out.println("Type: " + e.getElementsByTagName("type").item(0).getTextContent());
                    System.out.println("Price: $" + e.getElementsByTagName("price").item(0).getTextContent());
                    System.out.println("Capacity: " + e.getElementsByTagName("capacity").item(0).getTextContent());
                    System.out.println("------------------");
                }
            }
        } catch (IOException | ParserConfigurationException | SAXException e) {
            System.out.println("Error reading XML: " + e.getMessage());
        }
    }

    private static void addRoom(java.util.Scanner input) {
        try (FileWriter fw = new FileWriter(FILE_NAME, true)) {
            System.out.print("Enter room type: ");
            String type = input.nextLine();
            System.out.print("Enter price: ");
            String price = input.nextLine();
            System.out.print("Enter capacity: ");
            String capacity = input.nextLine();

            fw.write("  <room><type>" + type + "</type><price>" + price + "</price><capacity>" + capacity + "</capacity></room>\n");
            System.out.println("Room added successfully!");
        } catch (IOException e) {
            System.out.println("Error writing to XML: " + e.getMessage());
        }
    }
}
