package shortlink;

import java.util.List;

/** add <url> : crée un lien. */
public final class AddCommand extends Command {

    private final LinkStore store;

    public AddCommand(LinkStore store) {
        super("add <url>", "raccourcit une URL", 1); // usage, description, nombre d'arguments
        this.store = store;
    }

    @Override
    protected String run(List<String> args) {
        String url = args.get(0);
        if (!Urls.isValid(url)) {
            return "Erreur : URL invalide";
        }
        return "Lien créé : " + store.create(url).code();
    }
}
