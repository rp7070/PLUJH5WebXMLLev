package hu.domparse.plujh5;

import java.io.File;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;


public class DOMQueryPLUJH5 {

	public static void main(String[] args) {
		try {
            // Az XML fájl beolvasása a projekt gyökeréből
            File xmlFile = new File("XMLPLUJH5.xml");

            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document dom = db.parse(xmlFile);

            // Normalizálás a felesleges szóközök és sortörések kiszűrésére
            dom.getDocumentElement().normalize();

            System.out.println("Gyökérelem: " + dom.getDocumentElement().getNodeName());
            System.out.println("=========================================\n");

            // 1.) LEKÉRDEZÉS: 400 000 Ft-nál drágább rendelések (Order) listázása
            System.out.println("--- 1. LEKÉRDEZÉS: 400 000 Ft feletti rendelések ---");
            NodeList orderList = dom.getElementsByTagName("Order");
            for (int i = 0; i < orderList.getLength(); i++) {
                Node node = orderList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element order = (Element) node;
                    int price = Integer.parseInt(getChildValue("Price", order));

                    if (price > 400000) {
                        System.out.println();
                        System.out.println("  Rendelés kód (OrId): " + order.getAttribute("OrId"));
                        System.out.println("  Utazás ideje: " + getChildValue("TravelDate", order) + " - " + getChildValue("TravelBack", order));
                        System.out.println("  Utasok száma: " + getChildValue("TravellerNum", order) + " fő");
                        System.out.println("  Ár: " + price + " Ft");
                        System.out.println("-----------------------------------------");
                    }
                }
            }

            // 2.) LEKÉRDEZÉS: Azon országok (Country), ahol EUR a hivatalos pénznem
            System.out.println("\n--- 2. LEKÉRDEZÉS: EUR pénznemű úti célok ---");
            NodeList countryList = dom.getElementsByTagName("Country");
            for (int i = 0; i < countryList.getLength(); i++) {
                Node node = countryList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element country = (Element) node;
                    String currency = getChildValue("Currency", country);

                    if ("EUR".equals(currency)) {
                        System.out.println();
                        System.out.println("  Ország kód (CoId): " + country.getAttribute("CoId"));
                        System.out.println("  Ország neve: " + getChildValue("Name", country));
                        System.out.println("-----------------------------------------");
                    }
                }
            }

            // 3.) LEKÉRDEZÉS: Szálláshelyek (Accommodation), ahol beszélnek Németül vagy Spanyolul
            System.out.println("\n--- 3. LEKÉRDEZÉS: Német vagy spanyol nyelvtudással rendelkező szállások ---");
            NodeList accList = dom.getElementsByTagName("Accommodation");
            for (int i = 0; i < accList.getLength(); i++) {
                Node node = accList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element acc = (Element) node;
                    NodeList langList = acc.getElementsByTagName("Languages");

                    // Végigmegyünk az adott szállás többértékű Languages elemein
                    for (int j = 0; j < langList.getLength(); j++) {
                        String lang = langList.item(j).getTextContent();
                        if ("Német".equals(lang) || "Spanyol".equals(lang)) {
                            System.out.println();
                            System.out.println("  Szállás kód (AcId): " + acc.getAttribute("AcId"));
                            System.out.println("  Név: " + getChildValue("Name", acc) + " (" + getChildValue("Rating", acc) + " csillag)");
                            System.out.println("  Város: " + getChildValue("City", acc));
                            System.out.println("  Keresett nyelv: " + lang);
                            System.out.println("-----------------------------------------");
                        }
                    }
                }
            }

            // 4.) LEKÉRDEZÉS (Kapcsolt lekérdezés idegen kulcs alapján): Az "OR02" rendelés ügyfelének adatai
            System.out.println("\n--- 4. LEKÉRDEZÉS: Az 'OR02' kódú rendeléshez tartozó ügyfél adatai ---");
            String keresettUgyfelKod = "";

            // Először kikeresjük az OR02 rendelésből az OR_CU idegen kulcsot
            for (int i = 0; i < orderList.getLength(); i++) {
                Node node = orderList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element order = (Element) node;
                    if ("OR02".equals(order.getAttribute("OrId"))) {
                        keresettUgyfelKod = order.getAttribute("OR_CU");
                        break;
                    }
                }
            }

            // Majd megkeressük a Customer elemek között a CuId egyezést
            NodeList customerList = dom.getElementsByTagName("Customer");
            for (int i = 0; i < customerList.getLength(); i++) {
                Node node = customerList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element customer = (Element) node;
                    if (keresettUgyfelKod.equals(customer.getAttribute("CuId"))) {
                        System.out.println("[CUSTOMER - TALÁLAT]");
                        System.out.println("  Ügyfél kód (CuId): " + customer.getAttribute("CuId"));
                        System.out.println("  Név: " + getChildValue("Name", customer));
                        System.out.println("  Cím: " + getChildValue("Postcode", customer) + " "
                                                   + getChildValue("City", customer) + ", "
                                                   + getChildValue("Street", customer) + " "
                                                   + getChildValue("House_num", customer) + ".");
                        System.out.println("  Telefon: " + getChildValue("Phone", customer));
                        System.out.println("  E-mail: " + getChildValue("Email", customer));
                        System.out.println("-----------------------------------------");
                    }
                }
            }

        } catch (Exception e) {
            System.err.println("Hiba történt a lekérdezés során: " + e.getMessage());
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
