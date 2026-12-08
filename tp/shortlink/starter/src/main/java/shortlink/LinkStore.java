package shortlink;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * §2 Les liens, gardés en mémoire. Les champs sont privés : on ne passe que par les méthodes,
 * qui garantissent qu'un code n'est jamais donné deux fois.
 */
public final class LinkStore {

    /** Le premier lien créé reçoit le numéro 1 000 000, donc le code "4c92". */
    public static final long FIRST_ID = 1_000_000;

    // LinkedHashMap : all() rend les liens dans l'ordre de création
    private final Map<String, Link> links = new LinkedHashMap<>();
    // le numéro du prochain lien ; il ne recule jamais, même après un delete
    private long nextId = FIRST_ID;

    /**
     * §2 Crée un lien avec le code suivant de la suite : "4c92", puis "4c93"…
     *
     * @throws IllegalArgumentException si l'URL n'est pas valide ; aucun code n'est alors consommé
     */
    public Link create(String url) {
        // le Link d'abord : si l'URL est refusée, l'exception part avant nextId++
        Link link = new Link(Codes.encode(nextId), url, 0);
        nextId++;
        links.put(link.code(), link);
        return link;
    }

    /** §2 Le lien de ce code, ou un Optional vide s'il n'existe pas. */
    public Optional<Link> find(String code) {
        return Optional.ofNullable(links.get(code));
    }

    /** §2 Compte un clic : rend le lien à jour, ou un Optional vide si le code n'existe pas. */
    public Optional<Link> click(String code) {
        Optional<Link> found = find(code);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        // un record ne change pas : on range à sa place un nouveau lien, avec un clic de plus
        Link updated = found.get().withOneMoreClick();
        links.put(code, updated);
        return Optional.of(updated);
    }

    /** §2 Supprime un lien. Rend false si le code n'existait pas. */
    public boolean delete(String code) {
        return links.remove(code) != null;
    }

    /** §2 Tous les liens, dans l'ordre de création. La liste rendue ne se modifie pas. */
    public List<Link> all() {
        // copie non modifiable : l'appelant ne peut pas vider la Map à travers elle
        return List.copyOf(links.values());
    }
}
