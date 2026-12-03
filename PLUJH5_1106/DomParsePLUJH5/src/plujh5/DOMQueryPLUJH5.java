package plujh5;

import java.io.File;
import java.io.IOException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class DOMQueryPLUJH5 {
    public static void main(String[] args) throws ParserConfigurationException, IOException, SAXException, TransformerException {

        File xmlFile = new File("VendeglatasPLUJH5.xml");

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = factory.newDocumentBuilder();

        Document doc = dBuilder.parse(xmlFile);

        doc.getDocumentElement().normalize();

        System.out.println("Gyökér elem: " + doc.getDocumentElement().getNodeName() + "\n");

        // Kérdezze le azokat a szakácsokat, akiknek a végzettségeik között van szakközépiskola!
        System.out.println("Azok a szakácsok, akiknek a végzettségeik között van szakközépiskola:\n");

        NodeList nodeList = doc.getElementsByTagName("Szakacs");

        for (int i = 0; i < nodeList.getLength(); i++) {
            Node nNode = nodeList.item(i);

            if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                Element elem = (Element) nNode;

                Node node3;

                //Kérdezze le azokat a szakácsok végzettségeiket, amelyek között van szakközépiskola és hol dolgozik
                for (int j = 0; j < elem.getElementsByTagName("Vegzettseg").getLength(); j++) {
                    node3 = elem.getElementsByTagName("Vegzettseg").item(j);
                    String edu1 = node3.getTextContent();
                    // Ha igen, akkor kiíratom az adatait
                    if ("Szakközépiskola".equals(edu1)) {
                        String id = elem.getAttribute("SZkod");
                        String eid = elem.getAttribute("e_sz");

                        String work = "Ez a szakács a(z) " + eid + " azonosítójú étteremben dolgozik.";

                        Node node1 = elem.getElementsByTagName("Nev").item(0);
                        String name = node1.getTextContent();

                        Node node2 = elem.getElementsByTagName("Reszleg").item(0);
                        String department = node2.getTextContent();

                        String edu2 = "";

                        for (int k = 0; k < elem.getElementsByTagName("Vegzettseg").getLength(); k++) {
                            node3 = elem.getElementsByTagName("Vegzettseg").item(k);
                            if (k == elem.getElementsByTagName("Vegzettseg").getLength() - 1) {
                                edu2 += node3.getTextContent();
                            } else {
                                edu2 += node3.getTextContent() + ", ";
                            }
                        }

                        System.out.println("Szakács ID: " + id);
                        System.out.println("Név: " + name);
                        System.out.println("Részleg: " + department);
                        System.out.println("Végzettség: " + edu2);
                        System.out.println(work + "\n");
                    }
                }
            }
        }

        //  Kérdezze le azokat az éttermeket, amelyek öt csillagosak!
        System.out.println("Azok az éttermek, amik öt csillagosak:\n");

        nodeList = doc.getElementsByTagName("Etterem");

        for (int i = 0; i < nodeList.getLength(); i++) {
            Node nNode = nodeList.item(i);

            if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                Element elem = (Element) nNode;

                Node node5 = elem.getElementsByTagName("Csillag").item(0);
                String stars = node5.getTextContent();

                if ("5".equals(stars)) {
                    String id = elem.getAttribute("Ekod");

                    Node node1 = elem.getElementsByTagName("Nev").item(0);
                    String name = node1.getTextContent();

                    Node node2 = elem.getElementsByTagName("Varos").item(0);
                    String city = node2.getTextContent();

                    Node node3 = elem.getElementsByTagName("Utca").item(0);
                    String street = node3.getTextContent();

                    Node node4 = elem.getElementsByTagName("Hazszam").item(0);
                    String number = node4.getTextContent();

                    String adr = city + ", " + street + " Utca " + number + ".";


                    System.out.println("Étterem ID: " + id);
                    System.out.println("Név: " + name);
                    System.out.println("Cím: " + adr);
                    System.out.println("Csillag: " + stars);

                }
            }
        }
        System.out.println("----------------------");

        //  Kérdezze le azokat a gyakornokokat, akik be vannak osztva délutánra!
        System.out.println("Azok a gyakornokok, akik be vannak osztva délutánra:\n");
        nodeList = doc.getElementsByTagName("Gyakornok");

        for (int i = 0; i < nodeList.getLength(); i++) {
            Node nNode = nodeList.item(i);

            if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                Element elem = (Element) nNode;

                NodeList shifts = elem.getElementsByTagName("Muszak");
                for (int j = 0; j < shifts.getLength(); j++) {
                    String shift = shifts.item(j).getTextContent();

                    if ("délután".equals(shift)) {
                        String id = elem.getAttribute("GYkod");
                        String eid = elem.getAttribute("e_gy");
                        String work = "Ez a gyakornok a(z) " + eid + " azonosítójú étteremben dolgozik.";

                        Node node1 = elem.getElementsByTagName("Nev").item(0);
                        String name = node1.getTextContent();

                        Node node2 = elem.getElementsByTagName("Kezdete").item(0);
                        String start = node2.getTextContent();

                        Node node3 = elem.getElementsByTagName("Idotartama").item(0);
                        String duration = node3.getTextContent();

                        String allShifts = "";
                        for (int k = 0; k < shifts.getLength(); k++) {
                            if (k == shifts.getLength() - 1) {
                                allShifts += shifts.item(k).getTextContent();
                            } else {
                                allShifts += shifts.item(k).getTextContent() + ", ";
                            }
                        }

                        System.out.println("Gyakornok ID: " + id);
                        System.out.println("Név: " + name);
                        System.out.println("Gyakorlat kezdete: " + start);
                        System.out.println("Gyakorlat időtartama: " + duration);
                        System.out.println("Műszakok: " + allShifts);
                        System.out.println(work + "\n");
                        
                        break;
                    }
                }
            }
        }
    }
}
    
