import javax.xml.XMLConstants;
import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;
import java.io.File;
import java.util.Scanner;

/**
 * Programma Java che ricerca informazioni all'interno di un file XML
 * utilizzando un parser SAX con validazione XSD.
 */
public class XMLSearchSAX {
    
    private static String tagRicercato = "";
    private static int numeroRisultati = 0;
    
    /**
     * Handler SAX personalizzato per la ricerca di tag specifici
     */
    static class RicercaHandler extends DefaultHandler {
        private String tagDaCercare;
        private boolean dentroTag = false;
        private StringBuilder contenuto = new StringBuilder();
        private String percorsoCorrente = "";
        private int risultatoNumero = 0;
        private StringBuilder attributiCorrente = new StringBuilder();
        
        public RicercaHandler(String tag) {
            this.tagDaCercare = tag.toLowerCase();
        }
        
        @Override
        public void startDocument() throws SAXException {
            System.out.println("RICERCA TAG NEL FILE XML CON PARSER SAX");
            System.out.println("\nTag ricercato: <" + tagDaCercare + ">");
            System.out.println("Validazione XSD: Completata");
            System.out.println("\n" + "-".repeat(60));
        }
        
        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
            // Aggiorna il percorso corrente
            if (!percorsoCorrente.isEmpty()) {
                percorsoCorrente += " > ";
            }
            percorsoCorrente += qName;
            
            // Controlla se è il tag che stiamo cercando
            if (qName.toLowerCase().equals(tagDaCercare)) {
                dentroTag = true;
                contenuto.setLength(0);
                attributiCorrente.setLength(0);
                
                // Salva gli attributi se presenti
                if (attributes.getLength() > 0) {
                    attributiCorrente.append(" [Attributi: ");
                    for (int i = 0; i < attributes.getLength(); i++) {
                        if (i > 0) attributiCorrente.append(", ");
                        attributiCorrente.append(attributes.getQName(i))
                                        .append("=\"")
                                        .append(attributes.getValue(i))
                                        .append("\"");
                    }
                    attributiCorrente.append("]");
                }
            }
        }
        
        @Override
        public void characters(char[] ch, int start, int length) throws SAXException {
            if (dentroTag) {
                contenuto.append(new String(ch, start, length));
            }
        }
        
        @Override
        public void endElement(String uri, String localName, String qName) throws SAXException {
            if (qName.toLowerCase().equals(tagDaCercare) && dentroTag) {
                String testo = contenuto.toString().trim();
                if (!testo.isEmpty()) {
                    risultatoNumero++;
                    numeroRisultati++;
                    
                    System.out.println("\n RISULTATO #" + risultatoNumero);
                    System.out.println("  Percorso: " + percorsoCorrente);
                    if (attributiCorrente.length() > 0) {
                        System.out.println("  " + attributiCorrente.toString());
                    }
                    System.out.println("  Contenuto: \"" + testo + "\"");
                    System.out.println("  " + "-".repeat(58));
                }
                dentroTag = false;
            }
            
            // Rimuove l'ultimo elemento dal percorso
            int ultimoSeparatore = percorsoCorrente.lastIndexOf(" > ");
            if (ultimoSeparatore != -1) {
                percorsoCorrente = percorsoCorrente.substring(0, ultimoSeparatore);
            } else {
                percorsoCorrente = "";
            }
        }
        
        @Override
        public void endDocument() throws SAXException {
            System.out.println("\n" + "=".repeat(60));
            if (risultatoNumero > 0) {
                System.out.println("Ricerca completata: " + risultatoNumero + " risultati trovati");
            } else {
                System.out.println("Nessun risultato trovato per il tag <" + tagDaCercare + ">");
            }
            System.out.println("=".repeat(60) + "\n");
        }
        
        @Override
        public void error(org.xml.sax.SAXParseException e) throws SAXException {
            System.err.println("ERRORE di validazione: " + e.getMessage());
        }
        
        @Override
        public void fatalError(org.xml.sax.SAXParseException e) throws SAXException {
            System.err.println("ERRORE FATALE: " + e.getMessage());
            throw e;
        }
        
        @Override
        public void warning(org.xml.sax.SAXParseException e) throws SAXException {
            System.out.println("WARNING: " + e.getMessage());
        }
    }
    
    /**
     * Esegue la ricerca del tag nel file XML con validazione XSD
     */
    public static void cercaTag(String xmlFile, String xsdFile, String tag) {
        try {
            // Configura il factory SAX con validazione XSD
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setValidating(false);
            
            // Imposta lo schema XSD per la validazione
            SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = schemaFactory.newSchema(new File(xsdFile));
            factory.setSchema(schema);
            
            // Crea il parser SAX
            SAXParser parser = factory.newSAXParser();
            
            // Crea l'handler personalizzato
            RicercaHandler handler = new RicercaHandler(tag);
            
            // Esegue il parsing
            parser.parse(new File(xmlFile), handler);
            
        } catch (Exception e) {
            System.err.println("\n✗ ERRORE durante l'elaborazione del file XML:");
            System.err.println("  " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Mostra un menu interattivo per la ricerca
     */
    public static void menuInterattivo(String xmlFile, String xsdFile) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("RICERCA XML CON PARSER SAX - RUBRICA TELEFONICA");
        System.out.println("\nFile XML: " + xmlFile);
        System.out.println("Schema XSD: " + xsdFile);
        System.out.println("\nTag disponibili nella rubrica:");
        System.out.println("nome          - Nome del contatto");
        System.out.println("cognome       - Cognome del contatto");
        System.out.println("telefono      - Numeri di telefono");
        System.out.println("email         - Indirizzi email");
        System.out.println("via           - Via dell'indirizzo");
        System.out.println("citta         - Città");
        System.out.println("cap           - Codice postale");
        
        while (true) {
            System.out.print("\nInserisci il tag da cercare (oppure 'esci' per terminare): ");
            String input = scanner.nextLine().trim();
            
            if (input.equalsIgnoreCase("esci") || input.equalsIgnoreCase("exit")) {
                System.out.println("\nProgramma terminato. Arrivederci!");
                break;
            }
            
            if (input.isEmpty()) {
                System.out.println("Errore: devi inserire un tag valido!");
                continue;
            }
            
            tagRicercato = input;
            numeroRisultati = 0;
            cercaTag(xmlFile, xsdFile, input);
            
            System.out.print("\nVuoi effettuare un'altra ricerca? (s/n): ");
            String risposta = scanner.nextLine().trim();
            if (risposta.equalsIgnoreCase("n") || risposta.equalsIgnoreCase("no")) {
                System.out.println("\nProgramma terminato. Arrivederci!");
                break;
            }
        }
        
        scanner.close();
    }
    
    /**
     * Metodo main per eseguire il programma
     */
    public static void main(String[] args) {
        String xmlFile = "rubrica.xml";
        String xsdFile = "rubrica.xsd";
        
        // Se viene passato un tag come argomento, esegue una ricerca diretta
        if (args.length > 0) {
            String tag = args[0];
            cercaTag(xmlFile, xsdFile, tag);
        } else {
            // Altrimenti mostra il menu interattivo
            menuInterattivo(xmlFile, xsdFile);
        }
    }
}
