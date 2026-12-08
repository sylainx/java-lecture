package shortlink;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Exécute les commandes tapées dans la console : {@code add https://foodfast.fr} répond
 * {@code Lien créé : 4c92}.
 *
 * Le Shell lit la ligne et choisit la commande ; chaque commande est une classe qui fait son
 * travail. Les liens sont gardés dans un {@link LinkStore}, partagé par toutes les commandes.
 */
public final class Shell {

    /** Le premier lien créé reçoit le numéro 1 000 000, donc le code "4c92" : 4 caractères dès le début. */
    public static final long FIRST_ID = LinkStore.FIRST_ID;

    // les liens et le compteur : c'est le store qui garantit qu'un code n'est jamais redonné
    private final LinkStore store = new LinkStore();

    // nom de la commande → la commande ; LinkedHashMap : help les affiche dans l'ordre d'enregistrement
    private final Map<String, Command> commands = new LinkedHashMap<>();

    public Shell() {
        // toutes les commandes reçoivent le même store : un lien créé par add est vu par open
        register(new AddCommand(store));
        register(new OpenCommand(store));
        register(new ClicksCommand(store));
        register(new DeleteCommand(store));
        register(new ListCommand(store));
        register(new DomainsCommand(store));
    }

    /** Ajoute une commande : elle devient utilisable dans la console, et apparaît dans help. */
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
        if (name.isEmpty()) {
            return "";                     // ligne vide : rien à afficher
        }
        if (name.equals("help")) {
            return help();
        }
        Command command = commands.get(name);
        if (command == null) {
            return "Erreur : commande inconnue : " + words[0];
        }
        // polymorphisme : execute appelle le run de l'objet réel (OpenCommand, ListCommand…)
        return command.execute(args);
    }

    /** L'aide, construite à partir des commandes enregistrées : une nouvelle commande y apparaît seule. */
    private String help() {
        StringBuilder text = new StringBuilder();
        for (Command command : commands.values()) {
            // %-16s : le texte, complété par des espaces jusqu'à 16 caractères
            text.append(String.format("%-16s %s", command.usage(), command.description())).append('\n');
        }
        text.append(String.format("%-16s %s", "quit", "quitter"));
        return text.toString();
    }
}
