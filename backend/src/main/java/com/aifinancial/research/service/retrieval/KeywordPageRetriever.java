package com.aifinancial.research.service.retrieval;

import com.aifinancial.research.domain.document.DocumentPage;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class KeywordPageRetriever {

    private static final int SNIPPET_LENGTH = 280;
    private static final Pattern TOKEN = Pattern.compile("[a-z0-9]+");
    private static final Set<String> STOPWORDS = Set.of(
            "the", "and", "for", "was", "were", "are", "how", "what", "did", "does",
            "with", "from", "that", "this", "have", "has", "had", "about", "into"
    );

    public List<ScoredPassage> rank(String question, List<DocumentPage> pages, int limit) {
        Set<String> terms = tokenize(question);
        return pages.stream()
                .map(page -> {
                    String text = page.getExtractedText() == null ? "" : page.getExtractedText();
                    Set<String> pageTerms = tokenize(text);
                    double score = terms.isEmpty()
                            ? 0
                            : terms.stream().filter(pageTerms::contains).count() / (double) terms.size();
                    return new ScoredPassage(page, score, snippet(text, terms));
                })
                .sorted(Comparator.comparingDouble(ScoredPassage::score).reversed())
                .limit(limit)
                .toList();
    }

    Set<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return Set.of();
        }
        return TOKEN.matcher(text.toLowerCase(Locale.ROOT))
                .results()
                .map(match -> match.group())
                .filter(token -> token.length() >= 3 && !STOPWORDS.contains(token))
                .collect(Collectors.toSet());
    }

    String snippet(String text, Set<String> terms) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String normalized = text.replaceAll("\\s+", " ").trim();
        int start = firstMatchIndex(normalized.toLowerCase(Locale.ROOT), terms);
        if (start < 0) {
            return truncate(normalized, SNIPPET_LENGTH);
        }
        int windowStart = Math.max(0, start - 40);
        return truncate(normalized.substring(windowStart), SNIPPET_LENGTH);
    }

    private static int firstMatchIndex(String lowerText, Set<String> terms) {
        int index = terms.stream()
                .mapToInt(term -> {
                    int found = lowerText.indexOf(term);
                    return found < 0 ? Integer.MAX_VALUE : found;
                })
                .min()
                .orElse(-1);
        return index == Integer.MAX_VALUE ? -1 : index;
    }

    private static String truncate(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength).trim() + "...";
    }
}
