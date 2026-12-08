package shortlink;

/**
 * §1 Un lien court : son code, l'URL longue, et le nombre de clics.
 *
 * Un {@code record} est immuable : un clic de plus donne un nouveau {@code Link}.
 *
 * Les invariants, vérifiés dans le constructeur compact : le code est valide
 * ({@link Codes#isValid}), l'URL est valide ({@link Urls#isValid}), clicks n'est pas négatif.
 * Sinon : {@link IllegalArgumentException}.
 */
public record Link(String code, String url, int clicks) {

    public Link {
        // §1 : à écrire, les trois vérifications
        if (!Codes.isValid(code)) {
            throw new IllegalArgumentException("code invalide : " + code);
        }
        if (!Urls.isValid(url)) {
            throw new IllegalArgumentException("URL invalide : " + url);
        }
        if (clicks<0){
            throw new IllegalArgumentException("Clics invalid: " + clicks);
        }
    }
    public Link WithOneMoreClick() {
        return new Link(code, url, clicks + 1);

    }

    /** §1 Le même lien, avec un clic de plus. Ce lien-ci ne change pas. */
    public Link withOneMoreClick() {
        throw new UnsupportedOperationException("§1 : à écrire");
    }
}