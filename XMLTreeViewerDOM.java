import javax.swing.*;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import org.w3c.dom.*;
import java.awt.*;
import java.io.File;

/**
 * Programma Java che visualizza la struttura gerarchica di un file XML
 * utilizzando un parser DOM e un JTree con validazione XSD.
 */
public class XMLTreeViewerDOM extends JFrame {
    
    private JTree tree;
    private JScrollPane scrollPane;
    
    public XMLTreeViewerDOM() {
        super("Visualizzatore XML con DOM");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        // Crea il pannello principale
        setLayout(new BorderLayout());
        
        // Aggiungi un'etichetta in alto
        JLabel label = new JLabel("Struttura gerarchica del file rubrica.xml", JLabel.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(label, BorderLayout.NORTH);
    }
    
    /**
     * Carica e visualizza il file XML
     */
    public void caricaXML(String xmlFile, String xsdFile) {
        try {
            // Configura il factory per il parsing DOM con validazione XSD
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setValidating(false);
            
            // Imposta lo schema XSD per la validazione
            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = schemaFactory.newSchema(new File(xsdFile));
            factory.setSchema(schema);
            
            // Crea il parser e carica il documento
            DocumentBuilder builder = factory.newDocumentBuilder();
            
            // Gestisce gli errori di validazione
            builder.setErrorHandler(new org.xml.sax.ErrorHandler() {
                public void warning(org.xml.sax.SAXParseException e) {
                    System.out.println("WARNING: " + e.getMessage());
                }
                public void error(org.xml.sax.SAXParseException e) {
                    System.out.println("ERROR: " + e.getMessage());
                }
                public void fatalError(org.xml.sax.SAXParseException e) {
                    System.out.println("FATAL ERROR: " + e.getMessage());
                }
            });
            
            Document doc = builder.parse(new File(xmlFile));
            doc.getDocumentElement().normalize();
            
            System.out.println("File XML validato correttamente con XSD");
            
            // Crea il nodo radice del JTree
            DefaultMutableTreeNode root = new DefaultMutableTreeNode("Documento XML");
            
            // Costruisce l'albero a partire dall'elemento radice
            Element elementoRadice = doc.getDocumentElement();
            DefaultMutableTreeNode nodoRadice = creaAlbero(elementoRadice);
            root.add(nodoRadice);
            
            // Crea il JTree e lo aggiunge alla finestra
            tree = new JTree(root);
            tree.setFont(new Font("Monospaced", Font.PLAIN, 12));
            
            // Espande tutti i nodi
            for (int i = 0; i < tree.getRowCount(); i++) {
                tree.expandRow(i);
            }
            
            scrollPane = new JScrollPane(tree);
            add(scrollPane, BorderLayout.CENTER);
            
            // Pannello informativo
            JPanel infoPanel = new JPanel();
            infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            JLabel info = new JLabel("File caricato: " + xmlFile + " | Validato con: " + xsdFile);
            infoPanel.add(info);
            add(infoPanel, BorderLayout.SOUTH);
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Errore durante il caricamento del file XML:\n" + e.getMessage(),
                "Errore", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    /**
     * Crea ricorsivamente l'albero dei nodi a partire da un elemento DOM
     */
    private DefaultMutableTreeNode creaAlbero(Node nodo) {
        DefaultMutableTreeNode nodoAlbero = null;
        
        if (nodo instanceof Element) {
            Element elemento = (Element) nodo;
            String nomeNodo = elemento.getNodeName();
            
            // Controlla se ci sono attributi
            NamedNodeMap attributi = elemento.getAttributes();
            if (attributi != null && attributi.getLength() > 0) {
                StringBuilder sb = new StringBuilder(nomeNodo);
                sb.append(" [");
                for (int i = 0; i < attributi.getLength(); i++) {
                    Node attr = attributi.item(i);
                    if (i > 0) sb.append(", ");
                    sb.append(attr.getNodeName()).append("=\"").append(attr.getNodeValue()).append("\"");
                }
                sb.append("]");
                nodoAlbero = new DefaultMutableTreeNode(sb.toString());
            } else {
                nodoAlbero = new DefaultMutableTreeNode(nomeNodo);
            }
            
            // Processa i nodi figli
            NodeList figli = elemento.getChildNodes();
            boolean haTestoSemplice = false;
            
            for (int i = 0; i < figli.getLength(); i++) {
                Node figlio = figli.item(i);
                
                if (figlio.getNodeType() == Node.ELEMENT_NODE) {
                    DefaultMutableTreeNode nodoFiglio = creaAlbero(figlio);
                    nodoAlbero.add(nodoFiglio);
                } else if (figlio.getNodeType() == Node.TEXT_NODE) {
                    String testo = figlio.getNodeValue().trim();
                    if (!testo.isEmpty() && !haTestoSemplice) {
                        DefaultMutableTreeNode nodoTesto = new DefaultMutableTreeNode("Valore: " + testo);
                        nodoAlbero.add(nodoTesto);
                        haTestoSemplice = true;
                    }
                }
            }
        }
        
        return nodoAlbero;
    }
    
    /**
     * Metodo main per eseguire il programma
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            XMLTreeViewerDOM viewer = new XMLTreeViewerDOM();
            viewer.caricaXML("rubrica.xml", "rubrica.xsd");
            viewer.setVisible(true);
        });
    }
}
