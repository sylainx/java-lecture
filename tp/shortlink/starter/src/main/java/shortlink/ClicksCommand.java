package shortlink;

import java.util.List;

/** clicks <code> : nombre de clics d'un code. */
public final class ClicksCommand extends Command {

    private final LinkStore store;

    public ClicksCommand(LinkStore store) {
        super("clicks <code>", "nombre de clics d'un code", 1);
        this.store = store;
    }

    @Override
    protected String run(List<String> args) {
        String code = args.get(0);
        String error = checkCode(code);
        if (error != null) {
            return error;
        }
        return String.valueOf(store.find(code).orElseThrow().clicks());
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
