package GuestHouseReservation_new;

import java.io.File;
import java.util.Scanner;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.*;

public class ComplaintsFeature {

    public static void showComplaintsMenu(Scanner input) {
        while (true) {
            System.out.println("\n=== CUSTOMER COMPLAINTS ===");
            System.out.println("1. View all complaints");
            System.out.println("2. Add new complaint");
            System.out.println("3. Update complaint status");
            System.out.println("4. Back to Admin Menu");
            System.out.print("Enter choice: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1":
                    viewComplaints();
                    break;
                case "2":
                    addComplaint(input);
                    break;
                case "3":
                    updateComplaint(input);
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void viewComplaints() {
        try {
            File file = new File("complaints.xml");
            if (!file.exists()) {
                System.out.println("No complaints logged yet.");
                return;
            }

            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            DocumentBuilder b = f.newDocumentBuilder();
            Document doc = b.parse(file);
            doc.getDocumentElement().normalize();

            NodeList list = doc.getElementsByTagName("complaint");
            System.out.println("\n--- Complaints List ---");
            for (int i = 0; i < list.getLength(); i++) {
                Element c = (Element) list.item(i);
                System.out.println("Customer: " + c.getElementsByTagName("customer").item(0).getTextContent());
                System.out.println("Category: " + c.getElementsByTagName("category").item(0).getTextContent());
                System.out.println("Details: " + c.getElementsByTagName("details").item(0).getTextContent());
                System.out.println("Status: " + c.getElementsByTagName("status").item(0).getTextContent());
                System.out.println("--------------------------------");
            }

        } catch (Exception e) {
            System.out.println("Error reading complaints: " + e.getMessage());
        }
    }

    private static void addComplaint(Scanner input) {
        try {
            System.out.print("Enter customer name: ");
            String customer = input.nextLine();
            System.out.print("Enter category (Cleanliness/Service/Facility): ");
            String category = input.nextLine();
            System.out.print("Enter complaint details: ");
            String details = input.nextLine();

            File file = new File("complaints.xml");
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            DocumentBuilder b = f.newDocumentBuilder();
            Document doc;

            if (!file.exists()) {
                doc = b.newDocument();
                Element root = doc.createElement("complaints");
                doc.appendChild(root);
            } else {
                doc = b.parse(file);
                doc.getDocumentElement().normalize();
            }

            Element root = doc.getDocumentElement();
            Element c = doc.createElement("complaint");

            Element eCustomer = doc.createElement("customer");
            eCustomer.setTextContent(customer);
            c.appendChild(eCustomer);

            Element eCat = doc.createElement("category");
            eCat.setTextContent(category);
            c.appendChild(eCat);

            Element eDet = doc.createElement("details");
            eDet.setTextContent(details);
            c.appendChild(eDet);

            Element eStatus = doc.createElement("status");
            eStatus.setTextContent("Open");
            c.appendChild(eStatus);

            root.appendChild(c);

            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer t = tf.newTransformer();
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.transform(new DOMSource(doc), new StreamResult(file));

            System.out.println("Complaint logged successfully.");

        } catch (Exception e) {
            System.out.println("Error adding complaint: " + e.getMessage());
        }
    }

    private static void updateComplaint(Scanner input) {
        try {
            File file = new File("complaints.xml");
            if (!file.exists()) {
                System.out.println("No complaints found.");
                return;
            }

            System.out.print("Enter customer name to update complaint: ");
            String customer = input.nextLine();

            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            DocumentBuilder b = f.newDocumentBuilder();
            Document doc = b.parse(file);
            doc.getDocumentElement().normalize();

            NodeList list = doc.getElementsByTagName("complaint");
            boolean found = false;

            for (int i = 0; i < list.getLength(); i++) {
                Element c = (Element) list.item(i);
                String custName = c.getElementsByTagName("customer").item(0).getTextContent();
                if (custName.equalsIgnoreCase(customer)) {
                    System.out.print("Enter new status (Open/Resolved/Closed): ");
                    String status = input.nextLine();
                    c.getElementsByTagName("status").item(0).setTextContent(status);
                    found = true;
                }
            }

            if (found) {
                TransformerFactory tf = TransformerFactory.newInstance();
                Transformer t = tf.newTransformer();
                t.setOutputProperty(OutputKeys.INDENT, "yes");
                t.transform(new DOMSource(doc), new StreamResult(file));
                System.out.println("Complaint updated successfully.");
            } else {
                System.out.println("Complaint not found.");
            }

        } catch (Exception e) {
            System.out.println("Error updating complaint: " + e.getMessage());
        }
    }
}
