package shortlink;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** §2 Le magasin de liens. */
class LinkStoreTest {

    private final LinkStore store = new LinkStore();

    @Test
    void createGivesSequentialCodes() {
        assertEquals(new Link("4c92", "https://foodfast.fr/menu", 0), store.create("https://foodfast.fr/menu"));
        assertEquals("4c93", store.create("https://foodfast.fr/promo").code());
    }

    @Test
    void aRefusedUrlDoesNotUseACode() {
        assertThrows(IllegalArgumentException.class, () -> store.create("javascript:alert(1)"));
        assertEquals("4c92", store.create("https://foodfast.fr").code());
    }

    @Test
    void findGivesTheLinkOrNothing() {
        store.create("https://foodfast.fr/menu");
        assertEquals(Optional.of(new Link("4c92", "https://foodfast.fr/menu", 0)), store.find("4c92"));
        assertEquals(Optional.empty(), store.find("zzzz"));
    }

    @Test
    void clickCountsOneMoreClick() {
        store.create("https://foodfast.fr/menu");
        store.click("4c92");
        assertEquals(2, store.click("4c92").orElseThrow().clicks());
        assertEquals(2, store.find("4c92").orElseThrow().clicks());
        assertEquals(Optional.empty(), store.click("zzzz"));
    }

    @Test
    void deleteRemovesTheLinkAndNeverGivesItsCodeAgain() {
        store.create("https://foodfast.fr/menu");
        assertTrue(store.delete("4c92"));
        assertEquals(Optional.empty(), store.find("4c92"));
        assertFalse(store.delete("4c92"));
        assertEquals("4c93", store.create("https://foodfast.fr/menu").code());
    }

    @Test
    void allGivesTheLinksInCreationOrder() {
        assertEquals(List.of(), store.all());
        store.create("https://foodfast.fr/menu");
        store.create("https://example.com");
        store.click("4c93");
        assertEquals(List.of(
                new Link("4c92", "https://foodfast.fr/menu", 0),
                new Link("4c93", "https://example.com", 1)), store.all());
    }

    @Test
    void allCannotBeUsedToChangeTheStore() {
        // 🔒 la liste rendue est une copie non modifiable : on ne contourne pas create et delete
        store.create("https://foodfast.fr/menu");
        List<Link> links = store.all();
        assertThrows(UnsupportedOperationException.class, () -> links.clear());
        assertEquals(1, store.all().size());
    }

    // Écrivez ici au moins un test à vous
    @Test
    void findDoesNotCountAClick() {
        store.create("https://foodfast.fr/menu");
        store.find("4c92");
        store.find("4c93");
        assertEquals(0, store.find("4c92").orElseThrow().clicks());
    }

    @Test
    void deleteDoesNotTouchTheOtherLinks() {
        store.create("https://foodfast.fr/menu");    // 4c92
        store.create("https://example.com");         // 4c93
        store.click("4c93");
        store.delete("4c92");
        assertEquals(List.of(new Link("4c93", "https://example.com", 1)), store.all());
    }

    @Test
    void aDeletedLinkCannotBeClicked() {
        store.create("https://foodfast.fr/menu");
        store.delete("4c92");
        assertEquals(Optional.empty(), store.click("4c92"));
    }

    @Test
    void aRefusedUrlAddsNothingToTheStore() {
        assertThrows(IllegalArgumentException.class, () -> store.create("pas une url"));
        assertEquals(List.of(), store.all());
    }

    @Test
    void eachLinkCountsItsOwnClicks() {
        store.create("https://foodfast.fr/menu");
        store.create("https://example.com");
        store.click("4c92");
        store.click("4c92");
        store.click("4c93");
        assertEquals(2, store.find("4c92").orElseThrow().clicks());
        assertEquals(1, store.find("4c93").orElseThrow().clicks());
    }

    @Test
    void allIsASnapshotThatDoesNotFollowLaterChanges() {
        // 🔒 copie : la liste déjà rendue ne bouge plus, même si le magasin change
        store.create("https://foodfast.fr/menu");
        List<Link> before = store.all();
        store.create("https://example.com");
        store.click("4c92");
        assertEquals(List.of(new Link("4c92", "https://foodfast.fr/menu", 0)), before);
    }

    @Test
    void createReturnsExactlyWhatFindGivesBack() {
        Link created = store.create("https://foodfast.fr/menu");
        assertEquals(Optional.of(created), store.find(created.code()));
    }
}
