package com.shelfy.app;

import com.shelfy.app.data.SeedData;
import com.shelfy.app.data.model.Book;
import com.shelfy.app.data.repository.AuthRepository;
import com.shelfy.app.data.repository.BookRepository;
import com.shelfy.app.data.repository.BookRepository.Era;
import com.shelfy.app.data.repository.BookRepository.Length;
import com.shelfy.app.data.repository.BookRepository.Sort;
import com.shelfy.app.data.repository.ShelfRepository;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ShelfyLogicTest {

    @Test
    public void seedDataContains23Books() {
        assertEquals(23, SeedData.getBooks().size());
    }

    @Test
    public void filterByLengthAndEra() {
        List<Book> all = SeedData.getBooks();
        List<Book> shortOld = BookRepository.applyFilters(all, Sort.TITLE_AZ, Length.SHORT, Era.ERA_1900_1979);
        assertFalse(shortOld.isEmpty());
        for (Book b : shortOld) {
            assertTrue(b.pages < 250);
            assertTrue(b.year >= 1900 && b.year <= 1979);
        }
    }

    @Test
    public void sortByHighestRatedDescending() {
        List<Book> sorted = BookRepository.applyFilters(SeedData.getBooks(), Sort.HIGHEST_RATED, Length.ANY, Era.ANY);
        for (int i = 1; i < sorted.size(); i++) {
            assertTrue(sorted.get(i - 1).rating >= sorted.get(i).rating);
        }
    }

    @Test
    public void classicsGenreIncludesPre1950Books() {
        Book rebecca = SeedData.getBooks().stream().filter(b -> "rebecca".equals(b.id)).findFirst().orElseThrow();
        assertEquals("Mystery", rebecca.genre);
        assertTrue(BookRepository.matchesGenre(rebecca, "Classics"));
    }

    @Test
    public void progressMinutesMath() {
        assertEquals(123, ShelfRepository.calculateMinutesLeft(168, 245));
        assertEquals(0, ShelfRepository.calculateMinutesLeft(245, 245));
        assertEquals(0, ShelfRepository.calculateMinutesLeft(300, 245));
    }

    @Test
    public void halfStarRounding() {
        assertEquals(3.5f, Math.round(3.4f * 2f) / 2f, 0.001f);
        assertEquals(4.0f, Math.round(3.8f * 2f) / 2f, 0.001f);
        assertEquals(0.5f, Math.round(0.3f * 2f) / 2f, 0.001f);
    }

    @Test
    public void handleDerivationAndKeywords() {
        assertEquals("eleanor.reads", AuthRepository.deriveHandle("Eleanor.Reads@example.com"));
        List<String> kw = Book.buildKeywords("The Remains of the Day", "Kazuo Ishiguro", "Fiction", "English butler");
        assertTrue(kw.contains("remains"));
        assertTrue(kw.contains("ishiguro"));
    }
}
