package GuestHouseReservation_new;

import java.io.File;
import java.util.Scanner;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.*;

public class TaskFeature {

    public static void showTaskMenu(Scanner input) {
        while (true) {
            System.out.println("\n=== TASK MANAGEMENT ===");
            System.out.println("1. View all tasks");
            System.out.println("2. Assign new task");
            System.out.println("3. Update task status");
            System.out.println("4. Back to Admin Menu");
            System.out.print("Enter choice: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1":
                    viewTasks();
                    break;
                case "2":
                    assignTask(input);
                    break;
                case "3":
                    updateTaskStatus(input);
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void viewTasks() {
        try {
            File file = new File("tasks.xml");
            if (!file.exists()) {
                System.out.println("No tasks available.");
                return;
            }

            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            DocumentBuilder b = f.newDocumentBuilder();
            Document doc = b.parse(file);
            doc.getDocumentElement().normalize();

            NodeList list = doc.getElementsByTagName("task");
            System.out.println("\n--- Staff Task List ---");
            for (int i = 0; i < list.getLength(); i++) {
                Element t = (Element) list.item(i);
                System.out.println("Staff: " + t.getElementsByTagName("staff").item(0).getTextContent());
                System.out.println("Task: " + t.getElementsByTagName("description").item(0).getTextContent());
                System.out.println("Deadline: " + t.getElementsByTagName("deadline").item(0).getTextContent());
                System.out.println("Status: " + t.getElementsByTagName("status").item(0).getTextContent());
                System.out.println("--------------------------------");
            }
        } catch (Exception e) {
            System.out.println("Error reading tasks: " + e.getMessage());
        }
    }

    private static void assignTask(Scanner input) {
        try {
            System.out.print("Enter staff name: ");
            String staff = input.nextLine();
            System.out.print("Enter task description: ");
            String desc = input.nextLine();
            System.out.print("Enter deadline (YYYY-MM-DD): ");
            String deadline = input.nextLine();

            File file = new File("tasks.xml");
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            DocumentBuilder b = f.newDocumentBuilder();
            Document doc;

            if (!file.exists()) {
                doc = b.newDocument();
                Element root = doc.createElement("tasks");
                doc.appendChild(root);
            } else {
                doc = b.parse(file);
                doc.getDocumentElement().normalize();
            }

            Element root = doc.getDocumentElement();
            Element task = doc.createElement("task");

            Element eStaff = doc.createElement("staff");
            eStaff.setTextContent(staff);
            task.appendChild(eStaff);

            Element eDesc = doc.createElement("description");
            eDesc.setTextContent(desc);
            task.appendChild(eDesc);

            Element eDeadline = doc.createElement("deadline");
            eDeadline.setTextContent(deadline);
            task.appendChild(eDeadline);

            Element eStatus = doc.createElement("status");
            eStatus.setTextContent("Pending");
            task.appendChild(eStatus);

            root.appendChild(task);

            TransformerFactory tf = TransformerFactory.newInstance();
            Transformer t = tf.newTransformer();
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.transform(new DOMSource(doc), new StreamResult(file));

            System.out.println("Task assigned successfully.");

        } catch (Exception e) {
            System.out.println("Error assigning task: " + e.getMessage());
        }
    }

    private static void updateTaskStatus(Scanner input) {
        try {
            File file = new File("tasks.xml");
            if (!file.exists()) {
                System.out.println("No tasks found.");
                return;
            }

            System.out.print("Enter staff name to update task: ");
            String staff = input.nextLine();

            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            DocumentBuilder b = f.newDocumentBuilder();
            Document doc = b.parse(file);
            doc.getDocumentElement().normalize();

            NodeList list = doc.getElementsByTagName("task");
            boolean found = false;

            for (int i = 0; i < list.getLength(); i++) {
                Element t = (Element) list.item(i);
                String staffName = t.getElementsByTagName("staff").item(0).getTextContent();
                if (staffName.equalsIgnoreCase(staff)) {
                    System.out.print("Enter new status (Pending/In Progress/Completed): ");
                    String status = input.nextLine();
                    t.getElementsByTagName("status").item(0).setTextContent(status);
                    found = true;
                }
            }

            if (found) {
                TransformerFactory tf = TransformerFactory.newInstance();
                Transformer t = tf.newTransformer();
                t.setOutputProperty(OutputKeys.INDENT, "yes");
                t.transform(new DOMSource(doc), new StreamResult(file));
                System.out.println("Task status updated.");
            } else {
                System.out.println("No task found for this staff.");
            }

        } catch (Exception e) {
            System.out.println("Error updating task: " + e.getMessage());
        }
    }
}
