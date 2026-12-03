package plujh5;

import java.io.File;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class DomModifyPLUJH5 {

	public static void main(String[] args) {
		
		try {
            File xmlFile = new File("VendeglatasPLUJH5.xml");
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = factory.newDocumentBuilder();

            Document doc = dBuilder.parse(xmlFile);

            doc.getDocumentElement().normalize();

            // Módosítsa a vendég elem példányban (v1) a nev és kor elemek tartalmát!
            NodeList nList = doc.getElementsByTagName("Vendeg");

            for (int i = 0; i < nList.getLength(); i++) {
                Node vendeg = doc.getElementsByTagName("Vendeg").item(i);

                NodeList list = vendeg.getChildNodes();

                for (int temp = 0; temp < list.getLength(); temp++) {
                    Node node = list.item(temp);
                    if (node.getNodeType() == Node.ELEMENT_NODE) {
                        Element eElement = (Element) node;
                        if ("Eletkor".equals(eElement.getNodeName())) {
                            if ("24".equals(eElement.getTextContent())) {
                                eElement.setTextContent("42");
                            }
                        }
                        if ("Nev".equals(eElement.getNodeName())) {
                            if ("Csuka Mara".equals(eElement.getTextContent())) {
                                eElement.setTextContent("Kiss Piroska");
                            }
                        }
                    }
                }
            }

            // Módosítsa a gyakornok e_gy attribútum értékét e3 értékre!
            Node gyakornok = doc.getElementsByTagName("Gyakornok").item(1);

            NamedNodeMap attr = gyakornok.getAttributes();
            Node nodeAttr = attr.getNamedItem("e_gy");
            nodeAttr.setTextContent("e3");

            //  Törölje az összes rendelés elemet az xml fájlból!
            NodeList rendelesek = doc.getElementsByTagName("Rendeles");

            for (int i = rendelesek.getLength() - 1; i >= 0; i--) {
                Node node = rendelesek.item(i);
                Node szulo = node.getParentNode();

                // 1. A Rendeles UTÁNI sortörés és behúzás törlése (így nem marad üres sor!)
                Node next = node.getNextSibling();
                if (next != null && next.getNodeType() == Node.TEXT_NODE && next.getTextContent().trim().isEmpty()) {
                    szulo.removeChild(next);
                }

                // 2. Magának a Rendeles elemnek a törlése
                szulo.removeChild(node);
            }
            
         // Üres szöveges csomópontok törlése sima ciklussal
            

            // A módosított XML fájlt írja ki a konzolra.
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);

            System.out.println("---------Módosított XML fájl---------");
            StreamResult consolResult = new StreamResult(System.out);
            transformer.transform(source,consolResult);

        } catch (Exception e) {
            e.printStackTrace();
        }
	}

}
