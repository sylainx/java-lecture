package shortlink;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** 🔵 domains : nombre de liens par domaine, dans l'ordre alphabétique. */
public final class DomainsCommand extends Command {

    private final LinkStore store;

    public DomainsCommand(LinkStore store) {
        super("domains", "nombre de liens par domaine", 0);
        this.store = store;
    }

    @Override
    protected String run(List<String> args) {
        List<Link> links = store.all();
        if (links.isEmpty()) {
            return "(aucun lien)";
        }
        // TreeMap : les domaines triés par ordre alphabétique
        Map<String, Integer> perDomain = new TreeMap<>();
        for (Link link : links) {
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
