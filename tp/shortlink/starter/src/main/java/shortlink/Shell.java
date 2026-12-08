package shortlink;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Exécute les commandes tapées dans la console : {@code add https://foodfast.fr} répond
 * {@code Lien créé : 4c92}.
 *
 * Les liens sont gardés dans un {@link LinkStore} : le Shell ne fait que lire les commandes et répondre.
 */
public final class Shell {

    /** Le premier lien créé reçoit le numéro 1 000 000, donc le code "4c92" : 4 caractères dès le début. */
    public static final long FIRST_ID = LinkStore.FIRST_ID;

    // les liens et le compteur : c'est le store qui garantit qu'un code n'est jamais redonné
    private final LinkStore store = new LinkStore();

    // nom de la commande → la commande ; LinkedHashMap : l'ordre d'enregistrement est gardé
    private final Map<String, Command> commands = new LinkedHashMap<>();

    public Shell() {
        // toutes les commandes reçoivent le même store
        register(new AddCommand(store));
    }

    /** Ajoute une commande : elle devient utilisable dans la console, sans toucher au Shell. */
    public void register(Command command) {
        commands.put(command.name(), command);
    }

    /**
     * Exécute une ligne de commande.
     *
     * @param line ce que l'utilisateur a tapé : "add https://foodfast.fr"
     * @return le texte à afficher
     */
    public String execute(String line) {
        // "  ADD   https://foodfast.fr " → ["ADD", "https://foodfast.fr"]
        String[] words = line.strip().split("\\s+");
        String name = words[0].toLowerCase(Locale.ROOT);
        // Les arguments : tous les mots sauf le premier
        List<String> args = List.of(words).subList(1, words.length);
        // une commande enregistrée ? elle vérifie ses arguments et fait son travail
        Command command = commands.get(name);
        if (command != null) {
            return command.execute(args);
        }
        return switch (name) {
            case "" -> "";                 // ligne vide : rien à afficher
            case "help" -> help();
            case "open" -> open(args);
            case "clicks" -> clicks(args);
            case "delete" -> delete(args);
            case "list" -> list(args);
            case "domains" -> domains(args);
            default -> "Erreur : commande inconnue : " + words[0];
        };
    }

    private String help() {
        return """
                add <url>        raccourcit une URL
                open <code>      affiche l'URL d'un code, et compte un clic
                clicks <code>    nombre de clics d'un code
                delete <code>    supprime un lien
                list             tous les liens
                domains          nombre de liens par domaine
                quit             quitter""";
    }

    private static String usage(String syntax) {
        return "Erreur : usage : " + syntax;
    }


    /** Rend le message d'erreur d'un code invalide ou inconnu, ou null s'il est correct. */
    private String checkCode(String code) {
        if (!Codes.isValid(code)) {
            return "Erreur : code invalide";
        }
        if (store.find(code).isEmpty()) {
            return "Erreur : code inconnu";
        }
        return null;
    }

    private String open(List<String> args) {
        if (args.size() != 1) {
            return usage("open <code>");
        }
        String code = args.get(0);
        String error = checkCode(code);
        if (error != null) {
            return error;
        }
        // orElseThrow ne lève jamais ici : checkCode a vérifié que le code existe
        return store.click(code).orElseThrow().url();
    }

    private String clicks(List<String> args) {
        if (args.size() != 1) {
            return usage("clicks <code>");
        }
        String code = args.get(0);
        String error = checkCode(code);
        if (error != null) {
            return error;
        }
        return String.valueOf(store.find(code).orElseThrow().clicks());
    }

    private String delete(List<String> args) {
        if (args.size() != 1) {
            return usage("delete <code>");
        }
        String code = args.get(0);
        String error = checkCode(code);
        if (error != null) {
            return error;
        }
        store.delete(code);
        return "Lien supprimé : " + code;
    }

    private String list(List<String> args) {
        if (!args.isEmpty()) {
            return usage("list");
        }
        if (store.all().isEmpty()) {
            return "(aucun lien)";
        }
        StringBuilder text = new StringBuilder();
        for (Link link : store.all()) {
            int count = link.clicks();
            if (!text.isEmpty()) {
                text.append('\n');
            }
            text.append(link.code()).append(" -> ").append(link.url())
                    .append(" (").append(count).append(count >= 2 ? " clics)" : " clic)");
        }
        return text.toString();
    }

    private String domains(List<String> args) {
        if (!args.isEmpty()) {
            return usage("domains");
        }
        if (store.all().isEmpty()) {
            return "(aucun lien)";
        }
        Map<String, Integer> perDomain = new TreeMap<>();
        for (Link link : store.all()) {
            perDomain.merge(Urls.domain(link.url()), 1, Integer::sum);
        }
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, Integer> entry : perDomain.entrySet()) {
            if (!text.isEmpty()) {
                text.append('\n');
            }
            text.append(entry.getKey()).append(' ').append(entry.getValue());
        }
        return text.toString();
    }
}
