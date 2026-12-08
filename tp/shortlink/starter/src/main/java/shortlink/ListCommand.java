package shortlink;

import java.util.List;

/** list : tous les liens, dans l'ordre de création. */
public final class ListCommand extends Command {

    private final LinkStore store;

    public ListCommand(LinkStore store) {
        super("list", "tous les liens", 0);
        this.store = store;
    }

    @Override
    protected String run(List<String> args) {
        List<Link> links = store.all();
        if (links.isEmpty()) {
            return "(aucun lien)";
        }
        StringBuilder text = new StringBuilder();
        for (Link link : links) {
            int count = link.clicks();
            if (!text.isEmpty()) {
                text.append('\n');
            }
            text.append(link.code()).append(" -> ").append(link.url())
                    .append(" (").append(count).append(count >= 2 ? " clics)" : " clic)");
        }
        return text.toString();
    }
}
