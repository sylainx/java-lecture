package shortlink;

import java.util.List;

/** delete <code> : supprime un lien. */
public final class DeleteCommand extends Command {

    private final LinkStore store;

    public DeleteCommand(LinkStore store) {
        super("delete <code>", "supprime un lien", 1);
        this.store = store;
    }

    @Override
    protected String run(List<String> args) {
        String code = args.get(0);
        String error = checkCode(code);
        if (error != null) {
            return error;
        }
        store.delete(code);
        return "Lien supprimé : " + code;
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
