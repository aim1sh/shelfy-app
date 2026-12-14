package com.shelfy.app.data;

import com.shelfy.app.data.model.ActivityItem;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.model.Book.CoverConfig;
import com.shelfy.app.data.model.JournalEntry;
import com.shelfy.app.data.model.NotificationItem;
import com.shelfy.app.data.model.ReadingList;
import com.shelfy.app.data.model.Review;
import com.shelfy.app.data.model.SavedQuote;
import com.shelfy.app.data.model.ShelfItem;
import com.shelfy.app.data.model.UserProfile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Complete seed data matching src/data.ts and src/store.tsx with exact IDs, text, and numbers.
 */
public final class SeedData {

    private static final String P = "#f2e8d5";
    private static final String C = "#e6d8bd";

    public static final List<String> GENRES = Arrays.asList(
            "Fiction", "Mystery", "Romance", "Fantasy", "Classics",
            "Poetry", "Philosophy", "Horror", "History", "Science Fiction"
    );

    public static final String QOTD_TEXT = "A reader lives a thousand lives before he dies. The man who never reads lives only one.";
    public static final String QOTD_AUTHOR = "George R. R. Martin";
    public static final String QOTD_SOURCE = "A Dance with Dragons";

    private SeedData() {}

    public static List<Book> getBooks() {
        List<Book> list = new ArrayList<>();
        list.add(new Book("remains", "The Remains of the Day", "Kazuo Ishiguro", 1989, "Fiction", 245, 4.2, 18342, "Faber & Faber",
                "An English butler motors through the West Country, and through a lifetime of quiet devotion.",
                "In the summer of 1956, Stevens, a long-serving butler at Darlington Hall, embarks on a motoring trip through the West Country. Along the way he revisits the decades he spent in service, the employer he defended, and the housekeeper he never quite allowed himself to love. A masterwork of restraint, memory, and the dignity we build to hide our regrets.",
                Arrays.asList("What is the point in worrying oneself too much about what one could or could not have done to control the course one\u2019s life took?", "The evening\u2019s the best part of the day."),
                new CoverConfig("#34483b", C, "#a4774f", "frame", "display")));

        list.add(new Book("middlemarch", "Middlemarch", "George Eliot", 1871, "Classics", 880, 4.3, 24011, "Blackwood & Sons",
                "A study of provincial life, ambition, and the unhistoric acts that make the world good.",
                "Set in a fictional Midlands town on the eve of the Reform Act, Middlemarch follows the idealistic Dorothea Brooke, the ambitious young doctor Tertius Lydgate, and a whole community of lives entangled by marriage, money, and hope. Generous, wise, and deeply humane, it remains one of the great novels in the English language.",
                Arrays.asList("For the growing good of the world is partly dependent on unhistoric acts.", "What do we live for, if it is not to make life less difficult for each other?"),
                new CoverConfig("#713b42", P, "#d9b98a", "arch", "display")));

        list.add(new Book("rebecca", "Rebecca", "Daphne du Maurier", 1938, "Mystery", 410, 4.3, 31220, "Victor Gollancz",
                "Last night I dreamt I went to Manderley again.",
                "A shy young woman marries the brooding widower Maxim de Winter and arrives at Manderley, his grand Cornish estate, only to find it still haunted by the memory of his first wife. Gothic, suspenseful, and psychologically acute, Rebecca is a novel of jealousy and the stories houses keep.",
                Arrays.asList("Last night I dreamt I went to Manderley again.", "I am glad it cannot happen twice, the fever of first love."),
                new CoverConfig("#292721", "#d9b98a", "#713b42", "circle", "display")));

        list.add(new Book("secret", "The Secret History", "Donna Tartt", 1992, "Fiction", 559, 4.2, 42876, "Alfred A. Knopf",
                "A circle of classics students at a Vermont college, and the beauty that turns to terror.",
                "Under the influence of a charismatic professor, a group of clever, eccentric misfits at an elite New England college discover a way of thinking and living far removed from their peers. But their search for transcendence leads them across a line, and into a darkness from which none of them will return unchanged.",
                Collections.singletonList("Beauty is terror. Whatever we call beautiful, we quiver before it."),
                new CoverConfig(C, "#292721", "#713b42", "diamond", "brand")));

        list.add(new Book("stoner", "Stoner", "John Williams", 1965, "Fiction", 288, 4.4, 15620, "Viking Press",
                "The quiet, unremarkable, extraordinary life of a Missouri English professor.",
                "William Stoner enters the University of Missouri to study agriculture and instead falls in love with literature. What follows is a life of small triumphs and private disappointments, rendered with such tenderness and clarity that an ordinary existence becomes luminous. A once-forgotten novel now cherished by readers everywhere.",
                Collections.singletonList("In his forty-third year William Stoner learned what others, much younger, had learned before him: that the person one loves at first is not the person one loves at last."),
                new CoverConfig("#a4774f", P, "#292721", "band", "display")));

        list.add(new Book("piranesi", "Piranesi", "Susanna Clarke", 2020, "Fantasy", 272, 4.3, 28913, "Bloomsbury",
                "A man lives in a House of infinite halls, statues, and tides.",
                "Piranesi has always lived in the House: an endless labyrinth of marble halls lined with thousands of statues, its lower floors washed by an imprisoned ocean. He keeps meticulous journals of its tides and stars. But messages begin to appear, and the truth of his world starts to unravel. A strange, beautiful, consoling book.",
                Collections.singletonList("The Beauty of the House is immeasurable; its Kindness infinite."),
                new CoverConfig("#3f5a63", P, "#d9b98a", "grid", "display")));

        list.add(new Book("janeeyre", "Jane Eyre", "Charlotte Bront\u00eb", 1847, "Romance", 532, 4.2, 51004, "Smith, Elder & Co.",
                "I am no bird; and no net ensnares me.",
                "Orphaned and mistreated, Jane Eyre grows into a woman of fierce integrity. As governess at Thornfield Hall she falls in love with its brooding master, Mr. Rochester, until a secret in the attic forces her to choose between love and self-respect. A landmark of passion and independence.",
                Collections.singletonList("I am no bird; and no net ensnares me: I am a free human being with an independent will."),
                new CoverConfig("#5b2b33", "#e6d8bd", "#a4774f", "frame", "brand")));

        list.add(new Book("lefthand", "The Left Hand of Darkness", "Ursula K. Le Guin", 1969, "Science Fiction", 304, 4.1, 19876, "Ace Books",
                "An envoy on a frozen world where gender is fluid.",
                "Genly Ai is sent to the icebound planet Gethen to persuade its nations to join an interplanetary alliance. Its people are ambisexual, without fixed gender, and Genly must confront his own assumptions to survive a treacherous political landscape and an epic journey across the ice.",
                Collections.singletonList("It is good to have an end to journey toward; but it is the journey that matters, in the end."),
                new CoverConfig("#e6d8bd", "#34483b", "#713b42", "sun", "display")));

        list.add(new Book("meditations", "Meditations", "Marcus Aurelius", 180, "Philosophy", 254, 4.3, 22104, "Penguin Classics",
                "Private notes of a Roman emperor on duty, mortality, and calm.",
                "Written as a private journal by the emperor Marcus Aurelius, these reflections on Stoic philosophy were never meant for publication. They offer practical counsel on how to meet adversity, act with integrity, and find tranquility in a world one cannot control.",
                Collections.singletonList("You have power over your mind \u2014 not outside events. Realize this, and you will find strength."),
                new CoverConfig("#292721", "#e6d8bd", "#a4774f", "arch", "display")));

        list.add(new Book("leaves", "Leaves of Grass", "Walt Whitman", 1855, "Poetry", 456, 4.1, 9822, "Self-published",
                "I celebrate myself, and sing myself.",
                "Whitman revised and expanded this collection throughout his life, creating a sprawling, democratic hymn to the body, the soul, and the American landscape. Its free verse broke every rule of its time and opened a door for modern poetry.",
                Arrays.asList("I exist as I am, that is enough.", "Do I contradict myself? Very well then I contradict myself."),
                new CoverConfig("#4b6142", P, "#d9b98a", "waves", "display")));

        list.add(new Book("hillhouse", "The Haunting of Hill House", "Shirley Jackson", 1959, "Horror", 246, 4.0, 17403, "Viking Press",
                "Whatever walked there, walked alone.",
                "Four seekers arrive at a notoriously unfriendly old mansion: a scholar of the occult, a bohemian, the heir to the house, and the lonely Eleanor Vance. As strange phenomena multiply, the house seems to choose one of them for its own. The defining haunted-house novel.",
                Collections.singletonList("No live organism can continue for long to exist sanely under conditions of absolute reality."),
                new CoverConfig("#1f2a24", "#d9b98a", "#713b42", "diamond", "display")));

        list.add(new Book("guns", "The Guns of August", "Barbara W. Tuchman", 1962, "History", 640, 4.2, 8764, "Macmillan",
                "The first month of the Great War, hour by hour.",
                "Winner of the Pulitzer Prize, Tuchman\u2019s account of the opening month of the First World War reveals how miscalculation, pride, and outdated plans pulled the great powers into catastrophe. Narrative history at its most vivid.",
                Collections.singletonList("Nothing so comforts the military mind as the maxim of a great but dead general."),
                new CoverConfig("#8a4a3c", P, "#292721", "stripes", "display")));

        list.add(new Book("roomview", "A Room with a View", "E. M. Forster", 1908, "Romance", 256, 3.9, 12058, "Edward Arnold",
                "Florence, a missing view, and a young woman awakening.",
                "On holiday in Florence, Lucy Honeychurch meets the unconventional Emersons, and her ordered Edwardian world begins to tilt. Back in Surrey she must choose between propriety and passion. Witty, warm, and full of light.",
                Collections.singletonList("Life is easy to chronicle, but bewildering to practice."),
                new CoverConfig("#e8c9a8", "#713b42", "#34483b", "sun", "brand")));

        list.add(new Book("rose", "The Name of the Rose", "Umberto Eco", 1980, "Mystery", 536, 4.2, 16331, "Bompiani",
                "Murder in a medieval abbey with a forbidden library.",
                "In 1327, Brother William of Baskerville arrives at a wealthy Italian abbey to investigate a series of mysterious deaths. The trail leads into the abbey\u2019s labyrinthine library, where knowledge itself may be the motive. A detective story, a philosophical novel, and a love letter to books.",
                Collections.singletonList("Books are not made to be believed, but to be subjected to inquiry."),
                new CoverConfig("#5e4630", "#e6d8bd", "#d9b98a", "grid", "display")));

        list.add(new Book("giovanni", "Giovanni's Room", "James Baldwin", 1956, "Fiction", 169, 4.3, 14420, "Dial Press",
                "An American in Paris, and a love he cannot bring himself to claim.",
                "David, a young American in 1950s Paris, waits for his fianc\u00e9e to return from Spain and meets Giovanni, an Italian bartender. Over one night that becomes many, Baldwin writes with devastating clarity about desire, shame, and the cost of hiding from oneself.",
                Collections.singletonList("You don\u2019t have a home until you leave it and then, when you have left it, you never can go back."),
                new CoverConfig("#b5835a", "#292721", P, "plain", "display")));

        list.add(new Book("orbital", "Orbital", "Samantha Harvey", 2023, "Fiction", 136, 3.9, 6210, "Jonathan Cape",
                "Sixteen orbits of the Earth in a single day aboard the space station.",
                "Six astronauts circle the Earth aboard the International Space Station, watching sixteen sunrises and sunsets in a single day. A slender, lyrical meditation on our planet, its fragility, and the people who leave it to look back.",
                Collections.singletonList("A sunrise every ninety minutes, and still they are not used to it."),
                new CoverConfig("#2b3644", "#e6d8bd", "#a4774f", "circle", "display")));

        list.add(new Book("james", "James", "Percival Everett", 2024, "Fiction", 303, 4.4, 9104, "Doubleday",
                "Huckleberry Finn, retold by the man called Jim.",
                "A brilliant reimagining of the Mississippi River journey, told from the perspective of the enslaved man Jim, who reveals himself as a sharp, witty, and fiercely loving narrator. Daring, funny, and devastating by turns.",
                Collections.singletonList("The written word was a kind of freedom."),
                new CoverConfig(P, "#292721", "#713b42", "band", "display")));

        list.add(new Book("intermezzo", "Intermezzo", "Sally Rooney", 2024, "Fiction", 448, 4.0, 7340, "Faber & Faber",
                "Two grieving brothers, and the intricate games of love and chess.",
                "After their father\u2019s death, Peter, a Dublin lawyer, and Ivan, a competitive chess player, navigate grief, rivalry, and unexpected love. Rooney\u2019s most expansive novel yet.",
                Collections.singletonList("Life is precious and fleeting, and we should treat one another tenderly."),
                new CoverConfig("#713b42", "#e6d8bd", "#e6d8bd", "grid", "display")));

        list.add(new Book("master", "The Master and Margarita", "Mikhail Bulgakov", 1967, "Fantasy", 412, 4.3, 13650, "YMCA Press",
                "The Devil visits Soviet Moscow, with a talking cat in tow.",
                "When Woland, a mysterious professor of black magic, arrives in 1930s Moscow with his outrageous retinue, the city\u2019s literary establishment is thrown into chaos. Interwoven is the story of Pontius Pilate and a love that defies everything.",
                Collections.singletonList("Manuscripts don\u2019t burn."),
                new CoverConfig("#292721", "#c9584f", "#a4774f", "sun", "display")));

        list.add(new Book("sargasso", "Wide Sargasso Sea", "Jean Rhys", 1966, "Classics", 171, 3.8, 5401, "Andr\u00e9 Deutsch",
                "The woman in the attic, given her own story.",
                "Antoinette Cosway grows up in post-emancipation Jamaica, a Creole heiress caught between worlds. Married to an unnamed Englishman, she is slowly unmade. Rhys\u2019s answer to Jane Eyre is lush, feverish, and unforgettable.",
                Collections.singletonList("There is always the other side, always."),
                new CoverConfig("#34483b", "#e8c9a8", "#c9584f", "waves", "display")));

        list.add(new Book("trumpet", "The Hearing Trumpet", "Leonora Carrington", 1974, "Fantasy", 200, 4.0, 2908, "Flammarion",
                "A ninety-two-year-old woman, a retirement home, and the Holy Grail.",
                "Marian Leatherby is ninety-two, toothless, and nearly deaf, until a friend gives her a hearing trumpet. Committed to a strange institution for elderly women, she uncovers a surreal plot involving a winking abbess and the Holy Grail. A surrealist delight.",
                Collections.singletonList("Old women are dangerous."),
                new CoverConfig("#d9b98a", "#5b2b33", "#34483b", "circle", "brand")));

        list.add(new Book("frankenstein", "Frankenstein", "Mary Shelley", 1818, "Horror", 280, 3.9, 38102, "Lackington & Co.",
                "A creator, his creature, and the question of who is monstrous.",
                "Victor Frankenstein, a young scientist, assembles a living being and recoils in horror from what he has made. Abandoned, the creature seeks understanding, then revenge. Written when Shelley was eighteen, it is the founding text of science fiction.",
                Collections.singletonList("Beware; for I am fearless, and therefore powerful."),
                new CoverConfig("#4a4f45", "#e6d8bd", "#a4774f", "stripes", "display")));

        list.add(new Book("bluets", "Bluets", "Maggie Nelson", 2009, "Poetry", 95, 4.3, 4120, "Wave Books",
                "Two hundred and forty propositions about the color blue.",
                "In a series of numbered prose poems, Nelson meditates on the color blue, heartbreak, a friend\u2019s paralysis, and the strange consolations of attention. Intimate, philosophical, and quietly radiant.",
                Collections.singletonList("Suppose I were to begin by saying that I had fallen in love with a color."),
                new CoverConfig("#2f4a6b", "#e6d8bd", "#e6d8bd", "plain", "display")));

        return list;
    }

    public static List<UserProfile> getReaders() {
        List<UserProfile> list = new ArrayList<>();
        list.add(makeReader("iris", "Iris Calloway", "marginalia", "Annotator of everything. Victorian novels & strong tea.", "#713b42", 412, 2840));
        list.add(makeReader("dan", "Daniel Okafor", "dogeared_dan", "I dog-ear pages and I am not sorry.", "#34483b", 189, 961));
        list.add(makeReader("mei", "Mei Lin", "thequietshelf", "Slow reader. Poetry on Sundays.", "#a4774f", 276, 1502));
        list.add(makeReader("tomas", "Tom\u00e1s Rivera", "lamplight", "Night-shift reader. Gothic & noir.", "#5e4630", 330, 1204));
        list.add(makeReader("harriet", "Harriet Blume", "inkandoak", "Rare-book dealer. Ask me about first editions.", "#3f5a63", 640, 5310));
        list.add(makeReader("sol", "Sol Ademi", "sol.reads", "Science fiction & stubborn optimism.", "#8a4a3c", 154, 410));
        return list;
    }

    private static UserProfile makeReader(String uid, String name, String handle, String bio, String tone, int books, int followers) {
        UserProfile u = new UserProfile();
        u.uid = uid;
        u.name = name;
        u.handle = handle;
        u.bio = bio;
        u.tone = tone;
        u.booksReadCount = books;
        u.followersCount = followers;
        u.followingCount = 184;
        u.favoriteGenres = Arrays.asList("Mystery", "Horror", "Classics");
        u.favoriteAuthors = Arrays.asList("Daphne du Maurier", "Shirley Jackson");
        u.createdAt = System.currentTimeMillis() - 86400_000L * 365;
        return u;
    }

    public static List<ActivityItem> getActivity() {
        long now = System.currentTimeMillis();
        Map<String, UserProfile> byId = new LinkedHashMap<>();
        for (UserProfile r : getReaders()) byId.put(r.uid, r);

        List<ActivityItem> list = new ArrayList<>();
        list.add(makeAct("a1", byId.get("iris"), "review", "stoner", 5.0,
                "A whole life, rendered without a single false note. I closed it and sat in the dark for a long while. Williams makes quiet endurance feel like a kind of heroism.",
                null, 128, 14, now - 2 * 3600_000L));
        list.add(makeAct("a2", byId.get("dan"), "finished", "piranesi", 4.5,
                "Finished in one rainy afternoon. The House is kind.", null, 42, 3, now - 4 * 3600_000L));
        list.add(makeAct("a3", byId.get("mei"), "milestone", "leaves", null,
                null, "50 books read this year", 96, 11, now - 6 * 3600_000L));
        list.add(makeAct("a4", byId.get("tomas"), "review", "rebecca", 4.0,
                "Mrs. Danvers remains the most frightening person in literature. The second half moves like a tide going out, then rushing back.",
                null, 71, 8, now - 9 * 3600_000L));
        list.add(makeAct("a5", byId.get("harriet"), "shelved", "rose", null,
                null, "Added to \u201cLibraries Within Libraries\u201d", 23, 1, now - 12 * 3600_000L));
        list.add(makeAct("a6", byId.get("sol"), "review", "lefthand", 4.5,
                "The crossing of the Gobrin Ice is one of the great passages in any genre. Le Guin writes friendship like weather.",
                null, 54, 6, now - 24 * 3600_000L));
        list.add(makeAct("a7", byId.get("iris"), "started", "middlemarch", null,
                null, "Page 1 of 880. Wish me luck.", 31, 9, now - 26 * 3600_000L));
        return list;
    }

    private static ActivityItem makeAct(String id, UserProfile r, String kind, String bookId, Double rating,
                                        String text, String meta, int likes, int comments, long createdAt) {
        ActivityItem a = new ActivityItem();
        a.id = id;
        a.uid = r.uid;
        a.authorName = r.name;
        a.authorHandle = r.handle;
        a.authorTone = r.tone;
        a.kind = kind;
        a.bookId = bookId;
        a.rating = rating;
        a.text = text != null ? text : "";
        a.meta = meta != null ? meta : "";
        a.likesCount = likes;
        a.commentsCount = comments;
        a.createdAt = createdAt;
        return a;
    }

    public static List<Review> getDefaultReviews(String bookId) {
        long now = System.currentTimeMillis();
        Map<String, UserProfile> byId = new LinkedHashMap<>();
        for (UserProfile r : getReaders()) byId.put(r.uid, r);

        List<Review> list = new ArrayList<>();
        list.add(makeRev("iris_" + bookId, byId.get("iris"), bookId, 5.0,
                "Every sentence is doing two things at once: telling you what happened, and telling you what the narrator cannot bear to admit. I underlined half the book.",
                false, 214, now - 10 * 86400_000L));
        list.add(makeRev("tomas_" + bookId, byId.get("tomas"), bookId, 4.0,
                "Slower than I expected and better for it. Rewards a patient evening and a second cup of something warm.",
                false, 88, now - 23 * 86400_000L));
        list.add(makeRev("mei_" + bookId, byId.get("mei"), bookId, 4.5,
                "The final chapter is quietly devastating. Do not read the last pages on public transport.",
                true, 61, now - 45 * 86400_000L));
        return list;
    }

    private static Review makeRev(String id, UserProfile r, String bookId, double rating, String text, boolean spoiler, int likes, long createdAt) {
        Review rv = new Review();
        rv.id = id;
        rv.uid = r.uid;
        rv.authorName = r.name;
        rv.authorHandle = r.handle;
        rv.authorTone = r.tone;
        rv.bookId = bookId;
        rv.rating = rating;
        rv.text = text;
        rv.spoiler = spoiler;
        rv.isPublic = true;
        rv.likesCount = likes;
        rv.createdAt = createdAt;
        rv.updatedAt = createdAt;
        return rv;
    }

    public static List<ShelfItem> getDemoShelf() {
        long now = System.currentTimeMillis();
        List<ShelfItem> list = new ArrayList<>();
        list.add(new ShelfItem("remains", "reading", 168, 0.0, now));
        list.add(new ShelfItem("middlemarch", "reading", 412, 0.0, now));
        list.add(new ShelfItem("lefthand", "reading", 72, 0.0, now));

        list.add(new ShelfItem("stoner", "read", 288, 5.0, now));
        list.add(new ShelfItem("piranesi", "read", 272, 4.5, now));
        list.add(new ShelfItem("rebecca", "read", 410, 4.0, now));
        list.add(new ShelfItem("janeeyre", "read", 532, 4.0, now));
        list.add(new ShelfItem("giovanni", "read", 169, 5.0, now));
        list.add(new ShelfItem("bluets", "read", 95, 4.5, now));
        list.add(new ShelfItem("meditations", "read", 254, 3.5, now));
        list.add(new ShelfItem("hillhouse", "read", 246, 4.0, now));
        list.add(new ShelfItem("roomview", "read", 256, 3.5, now));
        list.add(new ShelfItem("leaves", "read", 456, 4.0, now));

        list.add(new ShelfItem("secret", "want", 0, 0.0, now));
        list.add(new ShelfItem("rose", "want", 0, 0.0, now));
        list.add(new ShelfItem("master", "want", 0, 0.0, now));
        list.add(new ShelfItem("james", "want", 0, 0.0, now));
        list.add(new ShelfItem("orbital", "want", 0, 0.0, now));
        list.add(new ShelfItem("sargasso", "want", 0, 0.0, now));
        list.add(new ShelfItem("trumpet", "want", 0, 0.0, now));

        list.add(new ShelfItem("guns", "dnf", 0, 2.0, now));
        list.add(new ShelfItem("intermezzo", "dnf", 0, 0.0, now));
        return list;
    }

    public static List<JournalEntry> getDemoEntries() {
        long now = System.currentTimeMillis();
        List<JournalEntry> list = new ArrayList<>();
        list.add(makeEntry("e1", "On Stevens and the art of not saying",
                "Finished the scene with the letter tonight. Ishiguro never lets Stevens say the thing, and so I find myself saying it for him, out loud, to an empty room. Is restraint a virtue if it costs you everything?",
                "2025-03-12", "remains", Arrays.asList("restraint", "memory"), "reflection", now));
        list.add(makeEntry("e2", "Dorothea at the window",
                "Chapter 20, Rome. The description of her weeping in the apartment on the Via Sistina. Eliot writes disappointment like architecture: you can walk around inside it.",
                "2025-03-08", "middlemarch", Arrays.asList("chapter notes", "Eliot"), "note", now - 4 * 86400_000L));
        list.add(makeEntry("e3", "A Sunday of poems",
                "Read Bluets in the bath, then again in bed. Proposition 1 has lived in my head all week. Note to self: buy the blue notebook.",
                "2025-03-02", "bluets", Arrays.asList("poetry", "Sunday"), "reflection", now - 10 * 86400_000L));
        return list;
    }

    private static JournalEntry makeEntry(String id, String title, String body, String date, String bookId, List<String> tags, String kind, long createdAt) {
        JournalEntry e = new JournalEntry();
        e.id = id;
        e.title = title;
        e.body = body;
        e.date = date;
        e.bookId = bookId;
        e.tags = new ArrayList<>(tags);
        e.kind = kind;
        e.draft = false;
        e.createdAt = createdAt;
        e.updatedAt = createdAt;
        return e;
    }

    public static List<SavedQuote> getDemoQuotes() {
        long now = System.currentTimeMillis();
        return Arrays.asList(
                new SavedQuote("q1", "For the growing good of the world is partly dependent on unhistoric acts.", "middlemarch", 838, now),
                new SavedQuote("q2", "The evening\u2019s the best part of the day.", "remains", 240, now),
                new SavedQuote("q3", "The Beauty of the House is immeasurable; its Kindness infinite.", "piranesi", 5, now)
        );
    }

    public static List<ReadingList> getDemoLists() {
        long now = System.currentTimeMillis();
        List<ReadingList> lists = new ArrayList<>();
        lists.add(makeList("l1", "Winter Doorstoppers", Arrays.asList("middlemarch", "rose", "secret", "guns"), now));
        lists.add(makeList("l2", "Houses With Secrets", Arrays.asList("rebecca", "hillhouse", "janeeyre", "piranesi"), now));
        lists.add(makeList("l3", "Small Books, Long Shadows", Arrays.asList("giovanni", "bluets", "orbital", "sargasso"), now));
        return lists;
    }

    private static ReadingList makeList(String id, String title, List<String> books, long updatedAt) {
        ReadingList l = new ReadingList();
        l.id = id;
        l.title = title;
        l.bookIds = new ArrayList<>(books);
        l.isPublic = true;
        l.updatedAt = updatedAt;
        return l;
    }

    public static List<NotificationItem> getDemoNotices() {
        long now = System.currentTimeMillis();
        Map<String, UserProfile> byId = new LinkedHashMap<>();
        for (UserProfile r : getReaders()) byId.put(r.uid, r);

        List<NotificationItem> list = new ArrayList<>();
        list.add(makeNotice("n1", byId.get("iris"), "like", "liked your review of", "stoner", true, now - 18 * 60_000L));
        list.add(makeNotice("n2", byId.get("tomas"), "comment", "commented on your review of", "stoner", true, now - 3600_000L));
        list.add(makeNotice("n3", byId.get("sol"), "follow", "started following you", null, true, now - 3 * 3600_000L));
        list.add(makeNotice("n4", byId.get("dan"), "finished", "finished reading", "piranesi", false, now - 24 * 3600_000L));
        list.add(makeNotice("n5", byId.get("harriet"), "list", "shared a reading list with you: \u201cLibraries Within Libraries\u201d", null, false, now - 26 * 3600_000L));
        list.add(makeNotice("n6", byId.get("mei"), "like", "liked your journal entry \u201cA Sunday of poems\u201d", null, false, now - 4 * 86400_000L));
        list.add(makeNotice("n7", byId.get("iris"), "comment", "commented on your list \u201cWinter Doorstoppers\u201d", null, false, now - 5 * 86400_000L));
        return list;
    }

    private static NotificationItem makeNotice(String id, UserProfile r, String kind, String text, String bookId, boolean unread, long createdAt) {
        NotificationItem n = new NotificationItem();
        n.id = id;
        n.fromUid = r.uid;
        n.fromName = r.name;
        n.fromHandle = r.handle;
        n.fromTone = r.tone;
        n.kind = kind;
        n.text = text;
        n.bookId = bookId;
        n.read = !unread;
        n.createdAt = createdAt;
        return n;
    }
}
