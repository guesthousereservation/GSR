package GuestHouseReservation_new;

import java.io.File;
import java.util.Scanner;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.*;

public class LostFoundFeature {

    public static void showLostFoundMenu(Scanner input) {
        while (true) {
            System.out.println("\n=== LOST & FOUND MANAGEMENT ===");
            System.out.println("1. View lost & found items");
            System.out.println("2. Record new found item");
            System.out.println("3. Update item status");
            System.out.println("4. Back to Admin Menu");
            System.out.print("Enter choice: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1":
                    viewItems();
                    break;
                case "2":
                    addItem(input);
                    break;
                case "3":
                    updateItemStatus(input);
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void viewItems() {
        try {
            File file = new File("lostfound.xml");
            if (!file.exists()) {
                System.out.println("No lost & found records.");
                return;
            }

            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            DocumentBuilder b = f.newDocumentBuilder();
            Document doc = b.parse(file);
            doc.getDocumentElement().normalize();

            NodeList list = doc.getElementsByTagName("item");
            System.out.println("\n--- Lost & Found Records ---");
            for (int i = 0; i < list.getLength(); i++) {
                Element item = (Element) list.item(i);
                System.out.println("Description: " + item.getElementsByTagName("description").item(0).getTextContent());
                System.out.println("Date Found: " + item.getElementsByTagName("date").item(0).getTextContent());
                System.out.println("Location: " + item.getElementsByTagName("location").item(0).getTextContent());
                System.out.println("Status: " + item.getElementsByTagName("status").item(0).getTextContent());
                System.out.println("--------------------------------");
            }

        } catch (Exception e) {
            System.out.println("Error reading lost & found: " + e.getMessage());
        }
    }

    private static void addItem(Scanner input) {
        try {
            System.out.print("Enter item description: ");
            String desc = input.nextLine();
            System.out.print("Enter date found (YYYY-MM-DD): ");
            String date = input.nextLine();
            System.out.print("Enter found location: ");
            String loc = input.nextLine();

            File file = new File("lostfound.xml");
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            DocumentBuilder b = f.newDocumentBuilder();
            Document doc;

            if (!file.exists()) {
                doc = b.newDocument();
                Element root = doc.createElement("lostfound");
                doc.appendChild(root);
            } else {
                doc = b.parse(file);
                doc.getDocumentElement().normalize();
            }

            Element root = doc.getDocumentElement();
            Element item = doc.createElement("item");

            Element eDesc = doc.createElement("description");
            eDesc.setTextContent(desc);
            item.appendChild(eDesc);

            Element eDate = doc.createElement("date");
            eDate.setTextContent(date);
            item.appendChild(eDate);

            Element eLoc = doc.createElement("location");
            eLoc.setTextContent(loc);
            item.appendChild(eLoc);

            Element eStatus = doc.createElement("status");
            eStatus.setTextContent("Found");
            item.appendChild(eStatus);

            root.appendChild(item);

            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer t = tf.newTransformer();
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.transform(new DOMSource(doc), new StreamResult(file));

            System.out.println("Item recorded successfully.");

        } catch (Exception e) {
            System.out.println("Error saving item: " + e.getMessage());
        }
    }

    private static void updateItemStatus(Scanner input) {
        try {
            File file = new File("lostfound.xml");
            if (!file.exists()) {
                System.out.println("No items found.");
                return;
            }

            System.out.print("Enter item description to update: ");
            String desc = input.nextLine();

            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            DocumentBuilder b = f.newDocumentBuilder();
            Document doc = b.parse(file);
            doc.getDocumentElement().normalize();

            NodeList list = doc.getElementsByTagName("item");
            boolean found = false;

            for (int i = 0; i < list.getLength(); i++) {
                Element item = (Element) list.item(i);
                String descText = item.getElementsByTagName("description").item(0).getTextContent();
                if (descText.equalsIgnoreCase(desc)) {
                    System.out.print("Enter new status (Found/Returned/Disposed): ");
                    String status = input.nextLine();
                    item.getElementsByTagName("status").item(0).setTextContent(status);
                    found = true;
                }
            }

            if (found) {
                TransformerFactory tf = TransformerFactory.newInstance();
                Transformer t = tf.newTransformer();
                t.setOutputProperty(OutputKeys.INDENT, "yes");
                t.transform(new DOMSource(doc), new StreamResult(file));
                System.out.println("Item status updated.");
            } else {
                System.out.println("Item not found.");
            }

        } catch (Exception e) {
            System.out.println("Error updating item: " + e.getMessage());
        }
    }
}
