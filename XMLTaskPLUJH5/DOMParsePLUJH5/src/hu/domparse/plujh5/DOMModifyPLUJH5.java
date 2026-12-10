package hu.domparse.plujh5;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class DOMModifyPLUJH5 {

	public static void main(String[] args) {
		try {
            // XML fájl beolvasása a projekt gyökeréből
            File xmlFile = new File("XMLPLUJH5.xml");
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document dom = db.parse(xmlFile);
            dom.getDocumentElement().normalize();

            // 1.) Ügyfél módosítása (CuId="CU01" -> Name és Phone átírása)
            NodeList customerList = dom.getElementsByTagName("Customer");
            for (int i = 0; i < customerList.getLength(); i++) {
                Node node = customerList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element customer = (Element) node;
                    if ("CU01".equals(customer.getAttribute("CuId"))) {
                        // Név módosítása
                        NodeList nameList = customer.getElementsByTagName("Name");
                        if (nameList.getLength() > 0) {
                            nameList.item(0).setTextContent("Kovács Péter");
                        }
                        // Telefonszám módosítása
                        NodeList phoneList = customer.getElementsByTagName("Phone");
                        if (phoneList.getLength() > 0) {
                            phoneList.item(0).setTextContent("+36-30-999-8877");
                        }
                    }
                }
            }

            // 2.) Rendelések módosítása (minden Order elemnél az OR_ST attribútum átírása "ST03"-ra)
            NodeList orderList = dom.getElementsByTagName("Order");
            for (int i = 0; i < orderList.getLength(); i++) {
                Node node = orderList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element order = (Element) node;
                    order.setAttribute("OR_ST", "ST03");
                }
            }

            // 3.) Összes Invoice (számla) elem törlése az XML-ből
            NodeList invoiceList = dom.getElementsByTagName("Invoice");
            // Hátulról előrefelé haladva törlünk az indexek dinamikus változása miatt
            for (int i = invoiceList.getLength() - 1; i >= 0; i--) {
                Node invoiceNode = invoiceList.item(i);
                //invoiceNode.getParentNode().removeChild(invoiceNode);
                if (invoiceNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element invoice = (Element) invoiceNode;
                    
                    // Lekérdezzük a PayMethod elem szöveges tartalmát
                    NodeList payMethodList = invoice.getElementsByTagName("PayMethod");
                    if (payMethodList.getLength() > 0) {
                        String payMethod = payMethodList.item(0).getTextContent();
                        
                        // Csak akkor töröljük a számla csomópontot, ha a fizetési mód "Átutalás"
                        if ("Átutalás".equals(payMethod)) {
                            invoice.getParentNode().removeChild(invoice);
                        }
                    }
                }
            }
            
         // 4.) Új elem létrehozása és hozzáadása (AC01 szálláshelyhez új beszélt nyelv felvétele)
            NodeList accList = dom.getElementsByTagName("Accommodation");
            for (int i = 0; i < accList.getLength(); i++) {
                Node node = accList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element acc = (Element) node;
                    if ("AC01".equals(acc.getAttribute("AcId"))) {
                        // Új <Languages> elem létrehozása a DOM dokumentumban
                        Element newLang = dom.createElement("Languages");
                        newLang.setTextContent("Arab");
                        
                        // Az új elem hozzáfűzése az Accommodation csomóponthoz
                        acc.appendChild(newLang);
                    }
                }
            }

            // 5.) A módosított XML dokumentum előkészítése kiíráshoz
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();

            // Konzolformázás beállítása (behúzások és XML deklaráció)
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://apache.org}indent-amount", "4");
            transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");

            DOMSource source = new DOMSource(dom);
            StringWriter writer = new StringWriter();
            StreamResult result = new StreamResult(writer);

            transformer.transform(source, result);

            // --- ÜRES SOROK ELTÁVOLÍTÁSA ---
            String nyersXml = writer.toString();
            StringBuilder tisztaXml = new StringBuilder();

            // Soronként daraboljuk fel a kapott XML-t
            String[] sorok = nyersXml.split("\\r?\\n");
            for (String sor : sorok) {
                // Ha a sor NEM üres és nem csak szóközökből áll, akkor megtartjuk
                if (!sor.trim().isEmpty()) {
                    tisztaXml.append(sor).append(System.lineSeparator());
                }
            }

            // A letisztított XML kiírása a konzolra
            String veglegesXmlSzoveg = tisztaXml.toString();
            System.out.println(veglegesXmlSzoveg);

            // Mentés új XML fájlba (hogy az eredeti XMLPLUJH5.xml ne sérüljön)
            try (FileOutputStream fos = new FileOutputStream("XMLPLUJH5_modified.xml");
                 OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
                osw.write(veglegesXmlSzoveg);
                osw.flush();
            }

        } catch (Exception e) {
            System.err.println("Hiba történt a módosítás során: " + e.getMessage());
            e.printStackTrace();
        }

	}

}
