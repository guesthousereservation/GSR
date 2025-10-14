package GuestHouseReservation_new;

import java.io.*;
import javax.xml.parsers.*;
import org.w3c.dom.*;
import org.xml.sax.SAXException;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

public class StaffFeature {

    private static final String FILE_NAME = "staff.xml";

    public static void showManageStaff(java.util.Scanner input) {
        initializeXML();

        while (true) {
            System.out.println("\n--- Manage Staff ---");
            System.out.println("1. View all staff");
            System.out.println("2. Add new staff");
            System.out.println("3. Deactivate staff");
            System.out.println("4. Back to Admin Menu");
            System.out.print("Choose: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1":
                    viewStaff();
                    break;
                case "2":
                    addStaff(input);
                    break;
                case "3":
                    deactivateStaff(input);
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // ---------- Create XML file if not exist ----------
    private static void initializeXML() {
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            try (PrintWriter writer = new PrintWriter(FILE_NAME)) {
                writer.println("<stafflist>");
                writer.println("  <staff><name>Ali</name><role>Receptionist</role><contact>8888888</contact><status>active</status></staff>");
                writer.println("  <staff><name>Siti</name><role>Cleaner</role><contact>7777777</contact><status>active</status></staff>");
                writer.println("</stafflist>");
                System.out.println("Created staff.xml");
            } catch (Exception e) {
                System.out.println("Error creating staff.xml: " + e.getMessage());
            }
        }
    }

    // ---------- View all staff ----------
    private static void viewStaff() {
        try {
            File xmlFile = new File(FILE_NAME);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            NodeList nList = doc.getElementsByTagName("staff");
            System.out.println("\n--- Staff List ---");
            for (int i = 0; i < nList.getLength(); i++) {
                Node node = nList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element e = (Element) node;
                    System.out.println("Name: " + e.getElementsByTagName("name").item(0).getTextContent());
                    System.out.println("Role: " + e.getElementsByTagName("role").item(0).getTextContent());
                    System.out.println("Contact: " + e.getElementsByTagName("contact").item(0).getTextContent());
                    System.out.println("Status: " + e.getElementsByTagName("status").item(0).getTextContent());
                    System.out.println("------------------------");
                }
            }
        } catch (IOException | ParserConfigurationException | SAXException e) {
            System.out.println("Error reading staff.xml: " + e.getMessage());
        }
    }

    // ---------- Add new staff ----------
    private static void addStaff(java.util.Scanner input) {
        try (FileWriter fw = new FileWriter(FILE_NAME, true)) {
            System.out.print("Enter staff name: ");
            String name = input.nextLine();
            System.out.print("Enter role (Receptionist, Cleaner, Manager, etc.): ");
            String role = input.nextLine();
            System.out.print("Enter contact number: ");
            String contact = input.nextLine();

            fw.write("  <staff><name>" + name + "</name><role>" + role + "</role><contact>" + contact + "</contact><status>active</status></staff>\n");
            System.out.println("Staff added successfully!");
        } catch (IOException e) {
            System.out.println("Error writing to staff.xml: " + e.getMessage());
        }
    }

    // ---------- Deactivate staff ----------
    private static void deactivateStaff(java.util.Scanner input) {
        try {
            File xmlFile = new File(FILE_NAME);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            System.out.print("Enter staff name to deactivate: ");
            String targetName = input.nextLine();

            NodeList nList = doc.getElementsByTagName("staff");
            boolean found = false;

            for (int i = 0; i < nList.getLength(); i++) {
                Node node = nList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element e = (Element) node;
                    String name = e.getElementsByTagName("name").item(0).getTextContent();
                    if (name.equalsIgnoreCase(targetName)) {
                        e.getElementsByTagName("status").item(0).setTextContent("inactive");
                        found = true;
                    }
                }
            }

            if (found) {
                // Save changes back to file
                TransformerFactory transformerFactory = TransformerFactory.newInstance();
                Transformer transformer = transformerFactory.newTransformer();
                DOMSource source = new DOMSource(doc);
                StreamResult result = new StreamResult(new File(FILE_NAME));
                transformer.transform(source, result);
                System.out.println("Staff '" + targetName + "' deactivated successfully.");
            } else {
                System.out.println("Staff not found.");
            }

        } catch (Exception e) {
            System.out.println("Error updating staff.xml: " + e.getMessage());
        }
    }
}

