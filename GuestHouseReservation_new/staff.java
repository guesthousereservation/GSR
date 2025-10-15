package Staff1assignment;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
//import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.UUID;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.*;


public class staff {

    // Path to the XML data file (create data/guesthouse_data.xml as above)
    private static final String XML_PATH = "data/Staff_data.xml";
    private static Scanner scanner = new Scanner(System.in);
    public static void main(String[] args) {
        System.out.println("=== Staff Module - Guesthouse Reservation System ===");
        while (true) {
            System.out.println("\nStaff Menu:");
            System.out.println("1. View and Update Work Schedule / Tasks");
            System.out.println("2. Record Customer Check-in and Check-out");
            System.out.println("3. Update Room Status (Active / Occupied)");
            System.out.println("4. Manage Lost & Found Items");
            System.out.println("5. Assist in Customer Requests");
            System.out.println("6. Record Incident Reports");
            System.out.println("7. Exit");
            System.out.print("Select option (1-7): ");

            String choice = scanner.nextLine().trim();
            try {
                int opt = Integer.parseInt(choice);
                switch (opt) {
                    case 1: manageWorkSchedule(); break;
                    case 2: handleCheckInOut(); break;
                    case 3: updateRoomStatus(); break;
                    case 4: manageLostAndFound(); break;
                    case 5: manageRequests(); break;
                    case 6: recordIncidents(); break;
                    case 7: System.out.println("Goodbye."); System.exit(0);
                    default: System.out.println("Invalid option.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number 1-7.");
            } catch (Exception e) {
                System.out.println("Unexpected error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // -----------------------
    // Utility: Load XML DOM
    // -----------------------
    private static Document loadDoc() throws Exception {
    File f = new File(XML_PATH);

    // Create 'data' folder if missing
    File folder = f.getParentFile();
    if (folder != null && !folder.exists()) {
        folder.mkdirs();
    }

    // If XML file does not exist, create a new one
    if (!f.exists()) {
        System.out.println("XML file not found. Creating new guesthouse_data.xml ...");
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db = dbf.newDocumentBuilder();
        Document doc = db.newDocument();

        Element root = doc.createElement("Guesthouse");
        doc.appendChild(root);
        root.appendChild(doc.createElement("Rooms"));
        root.appendChild(doc.createElement("Reservations"));
        root.appendChild(doc.createElement("StaffTasks"));
        root.appendChild(doc.createElement("LostAndFound"));
        root.appendChild(doc.createElement("Requests"));
        root.appendChild(doc.createElement("Incidents"));

        saveDoc(doc); // Save the new file
        return doc;
    }

    // If file already exists, just open it
    DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
    DocumentBuilder db = dbf.newDocumentBuilder();
    Document doc = db.parse(f);
    doc.getDocumentElement().normalize();
    return doc;
}


    // -----------------------
    // Utility: Save XML DOM
    // -----------------------
    private static void saveDoc(Document doc) throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer t = tf.newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        DOMSource domSource = new DOMSource(doc);
        try (FileOutputStream fos = new FileOutputStream(XML_PATH)) {
            StreamResult sr = new StreamResult(fos);
            t.transform(domSource, sr);
        }
    }

    // -----------------------
    // Feature 1: View and Update Work Schedule / Tasks
    // - CRUD on StaffTasks element
    // -----------------------
    private static void manageWorkSchedule() {
        try {
            Document doc = loadDoc();
            Element root = doc.getDocumentElement();
            Node tasksNode = getOrCreateChild(doc, root, "StaffTasks");

            while (true) {
                System.out.println("\n-- Work Schedule / Tasks --");
                System.out.println("1. View Tasks");
                System.out.println("2. Add Task");
                System.out.println("3. Mark Task Completed");
                System.out.println("4. Delete Task");
                System.out.println("5. Back to Staff Menu");
                System.out.print("Choose: ");
                String s = scanner.nextLine().trim();
                switch (s) {
                    case "1":
                        NodeList list = ((Element) tasksNode).getElementsByTagName("Task");
                        if (list.getLength() == 0) System.out.println("No tasks found.");
                        for (int i = 0; i < list.getLength(); i++) {
                            Element t = (Element) list.item(i);
                            printTask(t);
                        }
                        break;
                    case "2":
                        addTask(doc, (Element) tasksNode);
                        saveDoc(doc);
                        System.out.println("Task added.");
                        break;
                    case "3":
                        markTaskCompleted(doc, (Element) tasksNode);
                        saveDoc(doc);
                        break;
                    case "4":
                        deleteTask(doc, (Element) tasksNode);
                        saveDoc(doc);
                        break;
                    case "5": return;
                    default: System.out.println("Invalid option.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error in manageWorkSchedule: " + e.getMessage());
        }
    }

    private static void printTask(Element t) {
        System.out.println("Task ID: " + t.getAttribute("id"));
        System.out.println("  AssignedTo: " + getText(t, "AssignedTo"));
        System.out.println("  RoomId: " + getText(t, "RoomId"));
        System.out.println("  Description: " + getText(t, "Description"));
        System.out.println("  Date: " + getText(t, "Date"));
        System.out.println("  Completed: " + getText(t, "Completed"));
    }

    private static void addTask(Document doc, Element tasksNode) {
        Element task = doc.createElement("Task");
        task.setAttribute("id", "task-" + UUID.randomUUID().toString());

        System.out.print("Assigned to (staff id/name): ");
        String assignedTo = scanner.nextLine();
        System.out.print("RoomId (or leave blank): ");
        String roomId = scanner.nextLine();
        System.out.print("Description: ");
        String desc = scanner.nextLine();
        System.out.print("Date (YYYY-MM-DD): ");
        String date = scanner.nextLine();
        if (date.isEmpty()) date = LocalDate.now().toString();

        appendTextElement(doc, task, "AssignedTo", assignedTo);
        appendTextElement(doc, task, "RoomId", roomId);
        appendTextElement(doc, task, "Description", desc);
        appendTextElement(doc, task, "Date", date);
        appendTextElement(doc, task, "Completed", "false");

        tasksNode.appendChild(task);
    }

    private static void markTaskCompleted(Document doc, Element tasksNode) {
        System.out.print("Enter Task ID to mark completed: ");
        String id = scanner.nextLine().trim();
        Element target = findChildById(tasksNode, "Task", id);
        if (target == null) {
            System.out.println("Task not found.");
            return;
        }
        setText(target, "Completed", "true");
        System.out.println("Task marked completed.");
    }

    private static void deleteTask(Document doc, Element tasksNode) {
        System.out.print("Enter Task ID to delete: ");
        String id = scanner.nextLine().trim();
        Element target = findChildById(tasksNode, "Task", id);
        if (target == null) {
            System.out.println("Task not found.");
            return;
        }
        tasksNode.removeChild(target);
        System.out.println("Task deleted.");
    }

    // -----------------------
    // Feature 2: Record Customer Check-in and Check-out
    // - Update Reservation fields: CheckedIn, CheckedOut, CheckIn/Out timestamps, Status
    // -----------------------
    private static void handleCheckInOut() {
        try {
            Document doc = loadDoc();
            Element root = doc.getDocumentElement();
            Element reservations = (Element) getOrCreateChild(doc, root, "Reservations");

            while (true) {
                System.out.println("\n-- Check-in / Check-out --");
                System.out.println("1. List Reservations");
                System.out.println("2. Check-in by Reservation ID");
                System.out.println("3. Check-out by Reservation ID");
                System.out.println("4. Back");
                System.out.print("Choose: ");
                String s = scanner.nextLine().trim();
                switch (s) {
                    case "1":
                        NodeList list = reservations.getElementsByTagName("Reservation");
                        if (list.getLength() == 0) System.out.println("No reservations.");
                        for (int i = 0; i < list.getLength(); i++) {
                            Element r = (Element) list.item(i);
                            printReservation(r);
                        }
                        break;
                    case "2":
                        checkInOut(doc, reservations, true);
                        saveDoc(doc);
                        break;
                    case "3":
                        checkInOut(doc, reservations, false);
                        saveDoc(doc);
                        break;
                    case "4": return;
                    default: System.out.println("Invalid option.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error in handleCheckInOut: " + e.getMessage());
        }
    }

    private static void printReservation(Element r) {
        System.out.println("Reservation ID: " + r.getAttribute("id"));
        System.out.println("  UserEmail: " + getText(r, "UserEmail"));
        System.out.println("  RoomId: " + getText(r, "RoomId"));
        System.out.println("  CheckIn: " + getText(r, "CheckIn"));
        System.out.println("  CheckOut: " + getText(r, "CheckOut"));
        System.out.println("  Status: " + getText(r, "Status"));
        System.out.println("  CheckedIn: " + getText(r, "CheckedIn"));
        System.out.println("  CheckedOut: " + getText(r, "CheckedOut"));
    }

    private static void checkInOut(Document doc, Element reservations, boolean isCheckIn) {
        System.out.print("Enter Reservation ID: ");
        String id = scanner.nextLine().trim();
        Element res = findChildById(reservations, "Reservation", id);
        if (res == null) {
            System.out.println("Reservation not found.");
            return;
        }

        String today = LocalDate.now().toString();
        if (isCheckIn) {
            setText(res, "CheckedIn", "true");
            setText(res, "CheckInTs", today);
            setText(res, "Status", "CHECKED_IN");
            // also mark room Occupied = true
            setRoomOccupied(doc, getText(res, "RoomId"), true);
            System.out.println("Checked in successfully.");
        } else {
            setText(res, "CheckedOut", "true");
            setText(res, "CheckOutTs", today);
            setText(res, "Status", "COMPLETED");
            setRoomOccupied(doc, getText(res, "RoomId"), false);
            System.out.println("Checked out successfully.");
        }
    }

    private static void setRoomOccupied(Document doc, String roomId, boolean occupied) {
        if (roomId == null || roomId.isEmpty()) return;
        Element rooms = (Element) getOrCreateChild(doc, doc.getDocumentElement(), "Rooms");
        Element room = findChildById(rooms, "Room", roomId);
        if (room != null) {
            setText(room, "Occupied", Boolean.toString(occupied));
        }
    }

    // -----------------------
    // Feature 3: Update Room Status
    // - Toggle Active / Occupied, and update fields
    // -----------------------
    private static void updateRoomStatus() {
        try {
            Document doc = loadDoc();
            Element root = doc.getDocumentElement();
            Element rooms = (Element) getOrCreateChild(doc, root, "Rooms");

            while (true) {
                System.out.println("\n-- Update Room Status --");
                System.out.println("1. List Rooms");
                System.out.println("2. Set Active/Inactive");
                System.out.println("3. Set Occupied/Unoccupied");
                System.out.println("4. Back");
                System.out.print("Choose: ");
                String s = scanner.nextLine().trim();
                switch (s) {
                    case "1":
                        NodeList list = rooms.getElementsByTagName("Room");
                        for (int i = 0; i < list.getLength(); i++) {
                            Element r = (Element) list.item(i);
                            System.out.println("Room ID: " + r.getAttribute("id") +
                                               " Type:" + getText(r, "Type") +
                                               " Active:" + getText(r, "Active") +
                                               " Occupied:" + getText(r, "Occupied"));
                        }
                        break;
                    case "2":
                        System.out.print("Room ID: "); String id = scanner.nextLine().trim();
                        Element room1 = findChildById(rooms, "Room", id);
                        if (room1 == null) { System.out.println("Room not found."); break; }
                        System.out.print("Set Active? (y/n): "); String a = scanner.nextLine().trim().toLowerCase();
                        setText(room1, "Active", (a.equals("y") ? "true" : "false"));
                        saveDoc(doc);
                        System.out.println("Room Active updated.");
                        break;
                    case "3":
                        System.out.print("Room ID: "); String id2 = scanner.nextLine().trim();
                        Element room2 = findChildById(rooms, "Room", id2);
                        if (room2 == null) { System.out.println("Room not found."); break; }
                        System.out.print("Set Occupied? (y/n): "); String o = scanner.nextLine().trim().toLowerCase();
                        setText(room2, "Occupied", (o.equals("y") ? "true" : "false"));
                        saveDoc(doc);
                        System.out.println("Room Occupied updated.");
                        break;
                    case "4": return;
                    default: System.out.println("Invalid option.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error in updateRoomStatus: " + e.getMessage());
        }
    }

    // -----------------------
    // Feature 4: Manage Lost & Found Items
    // - Create, Read, Update (claim), Delete
    // -----------------------
    private static void manageLostAndFound() {
        try {
            Document doc = loadDoc();
            Element root = doc.getDocumentElement();
            Element lfNode = (Element) getOrCreateChild(doc, root, "LostAndFound");

            while (true) {
                System.out.println("\n-- Lost & Found --");
                System.out.println("1. List Items");
                System.out.println("2. Add Item");
                System.out.println("3. Mark Claimed");
                System.out.println("4. Delete Item");
                System.out.println("5. Back");
                System.out.print("Choose: ");
                String s = scanner.nextLine().trim();
                switch (s) {
                    case "1":
                        NodeList items = lfNode.getElementsByTagName("Item");
                        if (items.getLength() == 0) System.out.println("No items.");
                        for (int i = 0; i < items.getLength(); i++) {
                            Element it = (Element) items.item(i);
                            System.out.println("Item ID: " + it.getAttribute("id"));
                            System.out.println("  Description: " + getText(it, "Description"));
                            System.out.println("  FoundAt: " + getText(it, "FoundAt"));
                            System.out.println("  FoundOn: " + getText(it, "FoundOn"));
                            System.out.println("  Claimed: " + getText(it, "Claimed"));
                        }
                        break;
                    case "2":
                        Element it = doc.createElement("Item");
                        it.setAttribute("id", "lf-" + UUID.randomUUID().toString());
                        System.out.print("Description: "); String desc = scanner.nextLine();
                        System.out.print("FoundAt (room/area): "); String fa = scanner.nextLine();
                        String date = LocalDate.now().toString();
                        appendTextElement(doc, it, "Description", desc);
                        appendTextElement(doc, it, "FoundAt", fa);
                        appendTextElement(doc, it, "FoundOn", date);
                        appendTextElement(doc, it, "Claimed", "false");
                        lfNode.appendChild(it);
                        saveDoc(doc);
                        System.out.println("Lost & Found item added.");
                        break;
                    case "3":
                        System.out.print("Enter Item ID to mark claimed: ");
                        String id = scanner.nextLine().trim();
                        Element item = findChildById(lfNode, "Item", id);
                        if (item == null) { System.out.println("Item not found."); break; }
                        setText(item, "Claimed", "true");
                        saveDoc(doc);
                        System.out.println("Item marked claimed.");
                        break;
                    case "4":
                        System.out.print("Enter Item ID to delete: ");
                        String idd = scanner.nextLine().trim();
                        Element itDel = findChildById(lfNode, "Item", idd);
                        if (itDel == null) { System.out.println("Item not found."); break; }
                        lfNode.removeChild(itDel);
                        saveDoc(doc);
                        System.out.println("Item deleted.");
                        break;
                    case "5": return;
                    default: System.out.println("Invalid option.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error in manageLostAndFound: " + e.getMessage());
        }
    }

    // -----------------------
    // Feature 5: Assist in Customer Requests
    // - Add request, view, resolve
    // -----------------------
    private static void manageRequests() {
        try {
            Document doc = loadDoc();
            Element root = doc.getDocumentElement();
            Element reqNode = (Element) getOrCreateChild(doc, root, "Requests");

            while (true) {
                System.out.println("\n-- Customer Requests --");
                System.out.println("1. List Requests");
                System.out.println("2. Add Request");
                System.out.println("3. Mark Resolved");
                System.out.println("4. Back");
                System.out.print("Choose: ");
                String s = scanner.nextLine().trim();
                switch (s) {
                    case "1":
                        NodeList list = reqNode.getElementsByTagName("Request");
                        if (list.getLength() == 0) System.out.println("No requests.");
                        for (int i = 0; i < list.getLength(); i++) {
                            Element r = (Element) list.item(i);
                            System.out.println("Request ID: " + r.getAttribute("id"));
                            System.out.println("  FromReservation: " + getText(r, "ReservationId"));
                            System.out.println("  Type: " + getText(r, "Type"));
                            System.out.println("  Detail: " + getText(r, "Detail"));
                            System.out.println("  Resolved: " + getText(r, "Resolved"));
                        }
                        break;
                    case "2":
                        Element req = doc.createElement("Request");
                        req.setAttribute("id", "req-" + UUID.randomUUID().toString());
                        System.out.print("Reservation ID (or leave blank): ");
                        String resId = scanner.nextLine();
                        System.out.print("Type (e.g., extra towels): ");
                        String type = scanner.nextLine();
                        System.out.print("Detail: ");
                        String detail = scanner.nextLine();
                        appendTextElement(doc, req, "ReservationId", resId);
                        appendTextElement(doc, req, "Type", type);
                        appendTextElement(doc, req, "Detail", detail);
                        appendTextElement(doc, req, "Resolved", "false");
                        reqNode.appendChild(req);
                        saveDoc(doc);
                        System.out.println("Request added.");
                        break;
                    case "3":
                        System.out.print("Enter Request ID to mark resolved: ");
                        String id = scanner.nextLine().trim();
                        Element rq = findChildById(reqNode, "Request", id);
                        if (rq == null) { System.out.println("Request not found."); break; }
                        setText(rq, "Resolved", "true");
                        saveDoc(doc);
                        System.out.println("Request marked resolved.");
                        break;
                    case "4": return;
                    default: System.out.println("Invalid option.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error in manageRequests: " + e.getMessage());
        }
    }

    // -----------------------
    // Feature 6: Record Incident Reports
    // - Add incident with details (room, description, severity)
    // -----------------------
    private static void recordIncidents() {
        try {
            Document doc = loadDoc();
            Element root = doc.getDocumentElement();
            Element incNode = (Element) getOrCreateChild(doc, root, "Incidents");

            while (true) {
                System.out.println("\n-- Incident Reports --");
                System.out.println("1. List Incidents");
                System.out.println("2. Add Incident");
                System.out.println("3. Mark Resolved");
                System.out.println("4. Back");
                System.out.print("Choose: ");
                String s = scanner.nextLine().trim();
                switch (s) {
                    case "1":
                        NodeList list = incNode.getElementsByTagName("Incident");
                        if (list.getLength() == 0) System.out.println("No incidents.");
                        for (int i = 0; i < list.getLength(); i++) {
                            Element in = (Element) list.item(i);
                            System.out.println("Incident ID: " + in.getAttribute("id"));
                            System.out.println("  RoomId: " + getText(in, "RoomId"));
                            System.out.println("  Description: " + getText(in, "Description"));
                            System.out.println("  Severity: " + getText(in, "Severity"));
                            System.out.println("  ReportedOn: " + getText(in, "ReportedOn"));
                            System.out.println("  Resolved: " + getText(in, "Resolved"));
                        }
                        break;
                    case "2":
                        Element inc = doc.createElement("Incident");
                        inc.setAttribute("id", "inc-" + UUID.randomUUID().toString());
                        System.out.print("Room ID (or leave blank): ");
                        String room = scanner.nextLine();
                        System.out.print("Description: ");
                        String desc = scanner.nextLine();
                        System.out.print("Severity (low/medium/high): ");
                        String sev = scanner.nextLine();
                        String date = LocalDate.now().toString();
                        appendTextElement(doc, inc, "RoomId", room);
                        appendTextElement(doc, inc, "Description", desc);
                        appendTextElement(doc, inc, "Severity", sev);
                        appendTextElement(doc, inc, "ReportedOn", date);
                        appendTextElement(doc, inc, "Resolved", "false");
                        incNode.appendChild(inc);
                        saveDoc(doc);
                        System.out.println("Incident recorded.");
                        break;
                    case "3":
                        System.out.print("Enter Incident ID to mark resolved: ");
                        String id = scanner.nextLine().trim();
                        Element in = findChildById(incNode, "Incident", id);
                        if (in == null) { System.out.println("Incident not found."); break; }
                        setText(in, "Resolved", "true");
                        saveDoc(doc);
                        System.out.println("Incident marked resolved.");
                        break;
                    case "4": return;
                    default: System.out.println("Invalid option.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error in recordIncidents: " + e.getMessage());
        }
    }

    // -----------------------
    // Helper methods for XML DOM manipulation
    // -----------------------
    private static Node getOrCreateChild(Document doc, Element parent, String childName) {
        NodeList list = parent.getElementsByTagName(childName);
        if (list.getLength() > 0) return list.item(0);
        Element e = doc.createElement(childName);
        parent.appendChild(e);
        return e;
    }

    private static Element findChildById(Node parent, String childTag, String id) {
        NodeList nodes = ((Element) parent).getElementsByTagName(childTag);
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            if (id.equals(e.getAttribute("id"))) return e;
        }
        return null;
    }

    private static String getText(Element parent, String childName) {
        NodeList list = parent.getElementsByTagName(childName);
        if (list.getLength() == 0) return "";
        return list.item(0).getTextContent();
    }

    private static void setText(Element parent, String childName, String value) {
        NodeList list = parent.getElementsByTagName(childName);
        if (list.getLength() == 0) {
            appendTextElement(parent.getOwnerDocument(), parent, childName, value);
        } else {
            list.item(0).setTextContent(value);
        }
    }

    private static void appendTextElement(Document doc, Element parent, String tag, String text) {
        Element e = doc.createElement(tag);
        e.appendChild(doc.createTextNode(text == null ? "" : text));
        parent.appendChild(e);
    }
}