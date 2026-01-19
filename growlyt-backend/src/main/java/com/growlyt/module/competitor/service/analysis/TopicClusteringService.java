package com.growlyt.module.competitor.service.analysis;

import com.growlyt.common.ai.AiService;
import com.growlyt.module.competitor.entity.Competitor;
import com.growlyt.module.competitor.entity.CompetitorContent;
import com.growlyt.module.competitor.entity.TopicCluster;
import com.growlyt.module.competitor.repository.CompetitorContentRepository;
import com.growlyt.module.competitor.repository.TopicClusterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for clustering competitor content by topic using TF-IDF vectorization
 * and K-Means clustering. Uses AI for generating human-readable cluster labels.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TopicClusteringService {

    private final CompetitorContentRepository contentRepository;
    private final TopicClusterRepository clusterRepository;
    private final AiService aiService;

    // Clustering parameters
    private static final int MIN_CLUSTERS = 3;
    private static final int MAX_CLUSTERS = 15;
    private static final int MAX_ITERATIONS = 100;
    private static final double CONVERGENCE_THRESHOLD = 0.001;
    private static final int TOP_KEYWORDS_COUNT = 10;

    // TF-IDF parameters
    private static final int MIN_WORD_LENGTH = 3;
    private static final int MAX_VOCABULARY_SIZE = 5000;
    private static final Set<String> STOP_WORDS = Set.of(
            "the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for", "of", "with",
            "by", "from", "as", "is", "was", "are", "were", "been", "be", "have", "has", "had",
            "do", "does", "did", "will", "would", "could", "should", "may", "might", "must",
            "this", "that", "these", "those", "it", "its", "they", "them", "their", "we", "our",
            "you", "your", "he", "him", "his", "she", "her", "what", "which", "who", "whom",
            "when", "where", "why", "how", "all", "each", "every", "both", "few", "more", "most",
            "other", "some", "such", "no", "not", "only", "same", "so", "than", "too", "very",
            "can", "just", "also", "now", "new", "one", "two", "get", "make", "use", "way"
    );

    /**
     * Cluster content for a competitor.
     *
     * @param competitor The competitor to analyze
     * @return List of generated topic clusters
     */
    @Transactional
    public List<TopicCluster> clusterContent(Competitor competitor) {
        log.info("Starting topic clustering for competitor: {}", competitor.getDomain());

        // Get all content for this competitor
        List<CompetitorContent> contents = contentRepository.findByCompetitorIdOrderByCreatedAtDesc(
                competitor.getId(), Pageable.unpaged()).getContent();

        if (contents.size() < MIN_CLUSTERS) {
            log.warn("Not enough content to cluster ({} items, need at least {})",
                    contents.size(), MIN_CLUSTERS);
            return Collections.emptyList();
        }

        // Clear existing clusters
        clusterRepository.deleteByCompetitorId(competitor.getId());

        // Build document texts
        List<String> documents = contents.stream()
                .map(this::buildDocumentText)
                .collect(Collectors.toList());

        // Build vocabulary and TF-IDF vectors
        Map<String, Integer> vocabulary = buildVocabulary(documents);
        List<double[]> tfidfVectors = computeTfidfVectors(documents, vocabulary);

        // Determine number of clusters
        int k = Math.min(MAX_CLUSTERS, Math.max(MIN_CLUSTERS, (int) Math.sqrt(contents.size() / 2.0)));

        // Run K-Means clustering
        int[] assignments = kMeansClustering(tfidfVectors, k);

        // Create cluster entities
        List<TopicCluster> clusters = createClusters(competitor, contents, assignments, k, vocabulary, tfidfVectors);

        // Generate AI labels for clusters
        generateClusterLabels(clusters);

        // Save clusters
        clusters = clusterRepository.saveAll(clusters);

        log.info("Created {} topic clusters for competitor {}", clusters.size(), competitor.getDomain());
        return clusters;
    }

    /**
     * Build document text from content for vectorization.
     */
    private String buildDocumentText(CompetitorContent content) {
        StringBuilder text = new StringBuilder();

        // Title has high weight
        if (content.getTitle() != null) {
            text.append(content.getTitle()).append(" ");
            text.append(content.getTitle()).append(" "); // Double weight
        }

        // H1 has high weight
        if (content.getH1Heading() != null) {
            text.append(content.getH1Heading()).append(" ");
        }

        // H2 headings
        if (content.getH2Headings() != null) {
            for (String h2 : content.getH2Headings()) {
                text.append(h2).append(" ");
            }
        }

        // Meta description
        if (content.getMetaDescription() != null) {
            text.append(content.getMetaDescription()).append(" ");
        }

        // Clean body text (limit to first 1000 words to reduce noise)
        if (content.getCleanBodyText() != null) {
            String[] words = content.getCleanBodyText().split("\\s+");
            int limit = Math.min(1000, words.length);
            text.append(String.join(" ", Arrays.copyOf(words, limit)));
        }

        return text.toString().toLowerCase();
    }

    /**
     * Build vocabulary from documents.
     */
    private Map<String, Integer> buildVocabulary(List<String> documents) {
        Map<String, Integer> wordFreq = new HashMap<>();

        for (String doc : documents) {
            Set<String> seenInDoc = new HashSet<>();
            String[] words = doc.split("[\\s\\p{Punct}]+");

            for (String word : words) {
                word = word.trim().toLowerCase();
                if (isValidWord(word) && !seenInDoc.contains(word)) {
                    wordFreq.merge(word, 1, Integer::sum);
                    seenInDoc.add(word);
                }
            }
        }

        // Filter to top words by document frequency
        return wordFreq.entrySet().stream()
                .filter(e -> e.getValue() >= 2) // Appears in at least 2 docs
                .filter(e -> e.getValue() <= documents.size() * 0.8) // Not too common
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(MAX_VOCABULARY_SIZE)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        e -> wordFreq.keySet().stream().sorted().toList().indexOf(e.getKey()),
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    /**
     * Check if a word is valid for the vocabulary.
     */
    private boolean isValidWord(String word) {
        return word.length() >= MIN_WORD_LENGTH &&
               word.length() <= 30 &&
               !STOP_WORDS.contains(word) &&
               word.matches("[a-zA-Z]+");
    }

    /**
     * Compute TF-IDF vectors for all documents.
     */
    private List<double[]> computeTfidfVectors(List<String> documents, Map<String, Integer> vocabulary) {
        int vocabSize = vocabulary.size();
        int numDocs = documents.size();

        // Compute document frequencies
        int[] docFreq = new int[vocabSize];
        for (String doc : documents) {
            Set<String> seenWords = new HashSet<>();
            for (String word : doc.split("[\\s\\p{Punct}]+")) {
                word = word.trim().toLowerCase();
                if (vocabulary.containsKey(word) && !seenWords.contains(word)) {
                    docFreq[vocabulary.get(word)]++;
                    seenWords.add(word);
                }
            }
        }

        // Compute TF-IDF for each document
        List<double[]> vectors = new ArrayList<>();
        for (String doc : documents) {
            double[] vector = new double[vocabSize];

            // Count term frequencies
            Map<String, Integer> termFreq = new HashMap<>();
            String[] words = doc.split("[\\s\\p{Punct}]+");
            for (String word : words) {
                word = word.trim().toLowerCase();
                if (vocabulary.containsKey(word)) {
                    termFreq.merge(word, 1, Integer::sum);
                }
            }

            // Compute TF-IDF
            int maxTf = termFreq.values().stream().mapToInt(i -> i).max().orElse(1);
            for (Map.Entry<String, Integer> entry : termFreq.entrySet()) {
                int idx = vocabulary.get(entry.getKey());
                double tf = 0.5 + 0.5 * entry.getValue() / maxTf; // Augmented TF
                double idf = Math.log((double) numDocs / (1 + docFreq[idx]));
                vector[idx] = tf * idf;
            }

            // Normalize
            double norm = 0;
            for (double v : vector) norm += v * v;
            norm = Math.sqrt(norm);
            if (norm > 0) {
                for (int i = 0; i < vector.length; i++) {
                    vector[i] /= norm;
                }
            }

            vectors.add(vector);
        }

        return vectors;
    }

    /**
     * K-Means clustering implementation.
     */
    private int[] kMeansClustering(List<double[]> vectors, int k) {
        int n = vectors.size();
        int dims = vectors.get(0).length;
        int[] assignments = new int[n];

        // Initialize centroids using K-Means++
        double[][] centroids = initializeCentroids(vectors, k);

        for (int iter = 0; iter < MAX_ITERATIONS; iter++) {
            // Assign points to nearest centroid
            boolean changed = false;
            for (int i = 0; i < n; i++) {
                int nearest = findNearestCentroid(vectors.get(i), centroids);
                if (nearest != assignments[i]) {
                    assignments[i] = nearest;
                    changed = true;
                }
            }

            if (!changed) {
                log.debug("K-Means converged after {} iterations", iter);
                break;
            }

            // Update centroids
            double[][] newCentroids = new double[k][dims];
            int[] counts = new int[k];

            for (int i = 0; i < n; i++) {
                int cluster = assignments[i];
                counts[cluster]++;
                for (int j = 0; j < dims; j++) {
                    newCentroids[cluster][j] += vectors.get(i)[j];
                }
            }

            for (int c = 0; c < k; c++) {
                if (counts[c] > 0) {
                    for (int j = 0; j < dims; j++) {
                        newCentroids[c][j] /= counts[c];
                    }
                }
            }

            centroids = newCentroids;
        }

        return assignments;
    }

    /**
     * Initialize centroids using K-Means++ algorithm.
     */
    private double[][] initializeCentroids(List<double[]> vectors, int k) {
        Random rand = new Random(42);
        int n = vectors.size();
        int dims = vectors.get(0).length;
        double[][] centroids = new double[k][dims];

        // First centroid is random
        int firstIdx = rand.nextInt(n);
        centroids[0] = vectors.get(firstIdx).clone();

        // Remaining centroids chosen with probability proportional to distance
        for (int c = 1; c < k; c++) {
            double[] distances = new double[n];
            double totalDist = 0;

            for (int i = 0; i < n; i++) {
                double minDist = Double.MAX_VALUE;
                for (int j = 0; j < c; j++) {
                    double dist = euclideanDistance(vectors.get(i), centroids[j]);
                    minDist = Math.min(minDist, dist);
                }
                distances[i] = minDist * minDist;
                totalDist += distances[i];
            }

            // Select next centroid
            double threshold = rand.nextDouble() * totalDist;
            double cumulative = 0;
            for (int i = 0; i < n; i++) {
                cumulative += distances[i];
                if (cumulative >= threshold) {
                    centroids[c] = vectors.get(i).clone();
                    break;
                }
            }
        }

        return centroids;
    }

    /**
     * Find nearest centroid for a point.
     */
    private int findNearestCentroid(double[] point, double[][] centroids) {
        int nearest = 0;
        double minDist = Double.MAX_VALUE;

        for (int c = 0; c < centroids.length; c++) {
            double dist = euclideanDistance(point, centroids[c]);
            if (dist < minDist) {
                minDist = dist;
                nearest = c;
            }
        }

        return nearest;
    }

    /**
     * Compute Euclidean distance.
     */
    private double euclideanDistance(double[] a, double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            double diff = a[i] - b[i];
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }

    /**
     * Create cluster entities from assignments.
     */
    private List<TopicCluster> createClusters(Competitor competitor, List<CompetitorContent> contents,
            int[] assignments, int k, Map<String, Integer> vocabulary, List<double[]> vectors) {

        // Reverse vocabulary map
        String[] vocabArray = new String[vocabulary.size()];
        vocabulary.forEach((word, idx) -> vocabArray[idx] = word);

        List<TopicCluster> clusters = new ArrayList<>();

        for (int c = 0; c < k; c++) {
            TopicCluster cluster = new TopicCluster();
            cluster.setCompetitor(competitor);
            cluster.setClusterIndex(c);

            // Find contents in this cluster
            List<UUID> contentIds = new ArrayList<>();
            int totalTraffic = 0;
            int totalWords = 0;
            int totalLinks = 0;

            for (int i = 0; i < assignments.length; i++) {
                if (assignments[i] == c) {
                    CompetitorContent content = contents.get(i);
                    contentIds.add(content.getId());
                    totalTraffic += content.getEstimatedTraffic() != null ? content.getEstimatedTraffic() : 0;
                    totalWords += content.getWordCount() != null ? content.getWordCount() : 0;
                    totalLinks += content.getInternalLinkCount() != null ? content.getInternalLinkCount() : 0;
                }
            }

            if (contentIds.isEmpty()) continue;

            cluster.setContentIds(contentIds);
            cluster.setContentCount(contentIds.size());
            cluster.setTotalEstimatedTraffic(totalTraffic);
            cluster.setAvgWordCount(totalWords / contentIds.size());
            cluster.setAvgInternalLinks(BigDecimal.valueOf((double) totalLinks / contentIds.size()));

            // Extract top keywords from cluster centroid
            double[] centroid = computeClusterCentroid(vectors, assignments, c);
            List<String> topKeywords = extractTopKeywords(centroid, vocabArray);
            cluster.setTopKeywords(topKeywords);

            // Calculate depth score and pillar status
            cluster.calculateDepthScore();
            cluster.evaluatePillarStatus();

            clusters.add(cluster);
        }

        return clusters;
    }

    /**
     * Compute centroid of a cluster.
     */
    private double[] computeClusterCentroid(List<double[]> vectors, int[] assignments, int clusterId) {
        int dims = vectors.get(0).length;
        double[] centroid = new double[dims];
        int count = 0;

        for (int i = 0; i < assignments.length; i++) {
            if (assignments[i] == clusterId) {
                count++;
                for (int j = 0; j < dims; j++) {
                    centroid[j] += vectors.get(i)[j];
                }
            }
        }

        if (count > 0) {
            for (int j = 0; j < dims; j++) {
                centroid[j] /= count;
            }
        }

        return centroid;
    }

    /**
     * Extract top keywords from centroid.
     */
    private List<String> extractTopKeywords(double[] centroid, String[] vocabulary) {
        List<Map.Entry<Integer, Double>> indexed = new ArrayList<>();
        for (int i = 0; i < centroid.length; i++) {
            indexed.add(new AbstractMap.SimpleEntry<>(i, centroid[i]));
        }

        return indexed.stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(TOP_KEYWORDS_COUNT)
                .filter(e -> e.getValue() > 0)
                .map(e -> vocabulary[e.getKey()])
                .collect(Collectors.toList());
    }

    /**
     * Generate human-readable labels for clusters using AI.
     */
    private void generateClusterLabels(List<TopicCluster> clusters) {
        if (!aiService.isAvailable()) {
            log.warn("AI service not available, using keyword-based labels");
            for (TopicCluster cluster : clusters) {
                if (cluster.getTopKeywords() != null && !cluster.getTopKeywords().isEmpty()) {
                    cluster.setLabel(String.join(" / ", cluster.getTopKeywords().subList(0,
                            Math.min(3, cluster.getTopKeywords().size()))));
                } else {
                    cluster.setLabel("Topic " + (cluster.getClusterIndex() + 1));
                }
            }
            return;
        }

        for (TopicCluster cluster : clusters) {
            try {
                String keywords = String.join(", ", cluster.getTopKeywords());
                String prompt = String.format(
                        "Based on these keywords, generate a short (2-4 word) topic label: %s. " +
                        "Return ONLY the label, no explanation.", keywords);

                String label = aiService.complete(
                        "You are a content strategist. Generate concise topic labels.",
                        prompt,
                        50
                );

                if (label != null && !label.isBlank()) {
                    cluster.setLabel(label.trim().replaceAll("\"", ""));
                } else {
                    cluster.setLabel(String.join(" / ", cluster.getTopKeywords().subList(0,
                            Math.min(3, cluster.getTopKeywords().size()))));
                }
            } catch (Exception e) {
                log.warn("Failed to generate AI label for cluster: {}", e.getMessage());
                cluster.setLabel("Topic " + (cluster.getClusterIndex() + 1));
            }
        }
    }
}
