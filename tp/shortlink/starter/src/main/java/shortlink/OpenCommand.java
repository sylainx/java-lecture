package shortlink;

import java.util.List;

/** open <code> : affiche l'URL d'un code, et compte un clic. */
public final class OpenCommand extends Command {

    private final LinkStore store;

    public OpenCommand(LinkStore store) {
        super("open <code>", "affiche l'URL d'un code, et compte un clic", 1);
        this.store = store;
    }

    @Override
    protected String run(List<String> args) {
        String code = args.get(0);
        String error = checkCode(code);
        if (error != null) {
            return error;
        }
        // orElseThrow ne lève jamais ici : checkCode a vérifié que le code existe
        return store.click(code).orElseThrow().url();
    }

    /** Rend le message d'erreur d'un code invalide ou inconnu, ou null s'il est correct. */
    // recopié du Shell : ce doublon disparaît au §5 (CodeCommand)
    private String checkCode(String code) {
        if (!Codes.isValid(code)) {
            return "Erreur : code invalide";
        }
        if (store.find(code).isEmpty()) {
            return "Erreur : code inconnu";
        }
        return null;
    }
}
