package hu.domparse.plujh5;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;

public class DOMReadPLUJH5 {

	public static void main(String[] args) {
		
		try {
            // Az xml fájl beolvasása a projekt gyökeréből
            File xmlFile = new File("XMLPLUJH5.xml");
            
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document dom = db.parse(xmlFile);
            
            // Normalizálás a felesleges szóközök és törések kiszűrésére
            dom.getDocumentElement().normalize();
            
            // Fájlba írás előkészítése (a konzolra írás mellett)
            PrintWriter writer = new PrintWriter(new FileWriter("XMLPLUJH5_read.txt"));
            
            String rootHeader = "Gyökérelem: " + dom.getDocumentElement().getNodeName() + "\n=========================================\n";
            System.out.println(rootHeader);
            writer.println(rootHeader);

            // --- Order feldolgozása ---
            NodeList orderList = dom.getElementsByTagName("Order");
            for (int i = 0; i < orderList.getLength(); i++) {
                Node node = orderList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String block = "[Rendelés]\n"
                        + "  Kód (OrId): " + element.getAttribute("OrId") + "\n"
                        + "  Szállás kód (OR_AC): " + element.getAttribute("OR_AC") + "\n"
                        + "  Számla kód (OR_IN): " + element.getAttribute("OR_IN") + "\n"
                        + "  Munkatárs kód (OR_ST): " + element.getAttribute("OR_ST") + "\n"
                        + "  Ügyfél kód (OR_CU): " + element.getAttribute("OR_CU") + "\n"
                        + "  Szerződés napja: " + getChildValue("ContractDay", element) + "\n"
                        + "  Utazás dátuma: " + getChildValue("TravelDate", element) + "\n"
                        + "  Visszaút dátuma: " + getChildValue("TravelBack", element) + "\n"
                        + "  Utasok száma: " + getChildValue("TravellerNum", element) + " fő\n"
                        + "  Ár: " + getChildValue("Price", element) + " Ft\n"
                        + "-----------------------------------------";
                    
                    System.out.println(block);
                    writer.println(block);
                }
            }

            // --- Customer feldolgozása ---
            NodeList customerList = dom.getElementsByTagName("Customer");
            for (int i = 0; i < customerList.getLength(); i++) {
                Node node = customerList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String block = "[Ügyfél]\n"
                        + "  Kód (CuId): " + element.getAttribute("CuId") + "\n"
                        + "  Név: " + getChildValue("Name", element) + "\n"
                        + "  Cím: " + getChildValue("Postcode", element) + " "
                                   + getChildValue("City", element) + ", " 
                                   + getChildValue("Street", element) + " " 
                                   + getChildValue("House_num", element) + ".\n"
                        + "  Telefon: " + getChildValue("Phone", element) + "\n"
                        + "  E-mail: " + getChildValue("Email", element) + "\n"
                        + "-----------------------------------------";
                    
                    System.out.println(block);
                    writer.println(block);
                }
            }

            // --- Staff feldolgozása ---
            NodeList staffList = dom.getElementsByTagName("Staff");
            for (int i = 0; i < staffList.getLength(); i++) {
                Node node = staffList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String block = "[Ügyintéző]\n"
                        + "  Kód (StId): " + element.getAttribute("StId") + "\n"
                        + "  Név: " + getChildValue("Name", element) + "\n"
                        + "  Cím: " + getChildValue("Postcode", element) + " "
                                   + getChildValue("City", element) + ", " 
                                   + getChildValue("Street", element) + " " 
                                   + getChildValue("House_num", element) + ".\n"
                        + "  Telefon: " + getChildValue("Phone", element) + "\n"
                        + "  E-mail: " + getChildValue("Email", element) + "\n"
                        + "-----------------------------------------";
                    
                    System.out.println(block);
                    writer.println(block);
                }
            }
            
         // --- Manages feldolgozása ---
            NodeList managesList = dom.getElementsByTagName("Manages");
            for (int i = 0; i < managesList.getLength(); i++) {
                Node node = managesList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String block = "[Kapcsolattartás (Manages)]\n"
                        + "  Munkatárs kód (MA_ST): " + element.getAttribute("MA_ST") + "\n"
                        + "  Szállás kód (MA_AC): " + element.getAttribute("MA_AC") + "\n"
                        + "  Kezdet dátuma: " + getChildValue("Since", element) + "\n"
                        + "  Szerepkör: " + getChildValue("Role", element) + "\n"
                        + "-----------------------------------------";
                    
                    System.out.println(block);
                    writer.println(block);
                }
            }

            // --- Invoice feldolgozása ---
            NodeList invoiceList = dom.getElementsByTagName("Invoice");
            for (int i = 0; i < invoiceList.getLength(); i++) {
                Node node = invoiceList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String block = "[Számla]\n"
                        + "  Kód (InId): " + element.getAttribute("InId") + "\n"
                        + "  Kiállítás dátuma: " + getChildValue("IssueDate", element) + "\n"
                        + "  Fizetési mód: " + getChildValue("PayMethod", element) + "\n"
                        + "  Végösszeg: " + getChildValue("TotalAmount", element) + " Ft\n"
                        + "-----------------------------------------";
                    
                    System.out.println(block);
                    writer.println(block);
                }
            }

            // --- Country feldolgozása ---
            NodeList countryList = dom.getElementsByTagName("Country");
            for (int i = 0; i < countryList.getLength(); i++) {
                Node node = countryList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    String block = "[Ország]\n"
                        + "  Kód (CoId): " + element.getAttribute("CoId") + "\n"
                        + "  Név: " + getChildValue("Name", element) + "\n"
                        + "  Pénznem: " + getChildValue("Currency", element) + "\n"
                        + "  Oltás: " + getChildValue("Vaccination", element) + "\n"
                        + "-----------------------------------------";
                    
                    System.out.println(block);
                    writer.println(block);
                }
            }

            // --- Accommodation feldolgozása ---
            NodeList accList = dom.getElementsByTagName("Accommodation");
            for (int i = 0; i < accList.getLength(); i++) {
                Node node = accList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    
                    // Többértékű Languages elemek összefűzése
                    NodeList langList = element.getElementsByTagName("Languages");
                    String languages = "";
                    for (int j = 0; j < langList.getLength(); j++) {
                        languages += langList.item(j).getTextContent();
                        if (j < langList.getLength() - 1) {
                            languages += ", ";
                        }
                    }

                    String block = "[Szállás]\n"
                        + "  Kód (AcId): " + element.getAttribute("AcId") + "\n"
                        + "  Ország kód (AC_CO): " + element.getAttribute("AC_CO") + "\n"
                        + "  Név: " + getChildValue("Name", element) + "\n"
                        + "  Besorolás: " + getChildValue("Rating", element) + " csillag\n"
                        + "  Cím: " + getChildValue("Postcode", element) + " "
                                   + getChildValue("City", element) + ", " 
                                   + getChildValue("Street", element) + " " 
                                   + getChildValue("House_num", element) + ".\n"
                        + "  Telefon: " + getChildValue("Phone", element) + "\n"
                        + "  E-mail: " + getChildValue("Email", element) + "\n"
                        + "  Beszélt nyelvek: " + languages + "\n"
                        + "-----------------------------------------";
                    
                    System.out.println(block);
                    writer.println(block);
                }
            }

            // Kimeneti fájl lezárása
            writer.close();
            System.out.println("\nSikeres mentés a következő fájlba: XMLPLUJH5_read.txt");

        } catch (Exception e) {
            System.err.println("Hiba történt a feldolgozás során: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Univerzális segédfüggvény a gyermekcsomópontok szöveges értékének lekérésére
    private static String getChildValue(String tagName, Element parentElement) {
        NodeList list = parentElement.getElementsByTagName(tagName);
        if (list != null && list.getLength() > 0) {
            Node node = list.item(0);
            if (node != null) {
                return node.getTextContent();
            }
        }
        return "Nincs megadva";
	}

}
