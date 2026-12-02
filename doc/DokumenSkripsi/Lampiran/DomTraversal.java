package id.ac.unpar;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class DomTraversal {
    private final int maxDepth;
    private final int maxPages;
    private int nodeId = 0;

    private static class CrawlTask {
        final String url;
        final int depth;

        CrawlTask(String url, int depth) {
            this.url = url;
            this.depth = depth;
        }
    }

    public DomTraversal(int maxDepth, int maxPages) {
        this.maxDepth = maxDepth;
        this.maxPages = maxPages;
    }

    private Document fetchHtml(String url) throws IOException {
        return Jsoup.connect(url)
                .userAgent("Mozilla/5.0")
                .timeout(10000)
                .get();
    }

    // Membaca daftar aturan Disallow untuk User-agent: * dari /robots.txt
    private List<String> fetchDisallowedPaths(String startUrl) {
        List<String> disallowed = new ArrayList<>();
        try {
            URI uri = URI.create(startUrl);
            if (uri.getScheme() == null || uri.getHost() == null) {
                return disallowed;
            }

            String robotsUrl = uri.getScheme() + "://" + uri.getHost() + "/robots.txt";
            String body = Jsoup.connect(robotsUrl)
                    .userAgent("Mozilla/5.0")
                    .timeout(5000)
                    .ignoreContentType(true)
                    .execute()
                    .body();

            boolean isWildcardAgent = false;
            boolean seenRule = false;

            for (String rawLine : body.split("\\r?\\n")) {
                int commentIdx = rawLine.indexOf('#');
                if (commentIdx != -1) {
                    rawLine = rawLine.substring(0, commentIdx);
                }

                String line = rawLine.trim();
                if (line.isEmpty()) {
                    continue;
                }

                String lower = line.toLowerCase();
                if (lower.startsWith("user-agent:")) {
                    if (seenRule) {
                        isWildcardAgent = false;
                        seenRule = false;
                    }
                    String agent = line.substring("user-agent:".length()).trim();
                    if ("*".equals(agent)) {
                        isWildcardAgent = true;
                    }
                } else if (lower.startsWith("disallow:")) {
                    seenRule = true;
                    if (isWildcardAgent) {
                        String path = line.substring("disallow:".length()).trim();
                        if (!path.isEmpty()) {
                            disallowed.add(path);
                        }
                    }
                } else if (lower.startsWith("allow:") || lower.startsWith("crawl-delay:") || lower.startsWith("sitemap:")) {
                    seenRule = true;
                }
            }

            System.out.println("Robots.txt ditemukan. Aturan Disallow (*): " + disallowed);
        } catch (Exception e) {
            System.out.println("Robots.txt tidak ditemukan atau tidak dapat diakses, melanjutkan penelusuran.");
        }
        return disallowed;
    }

    // Memeriksa apakah path URL diawali oleh salah satu pola Disallow
    private boolean isPathDisallowed(String path, List<String> disallowedPaths) {
        for (String rule : disallowedPaths) {
            String cleanRule = rule.endsWith("*") ? rule.substring(0, rule.length() - 1) : rule;
            if (!cleanRule.isEmpty() && path.startsWith(cleanRule)) {
                return true;
            }
        }
        return false;
    }

    public GraphModel traverse(String startUrl) throws IOException {
        GraphModel graph = new GraphModel();
        Set<String> visitedUrls = new HashSet<>();
        Set<String> visitedHeaderTargets = new HashSet<>();
        Set<String> visitedFooterTargets = new HashSet<>();
        Queue<CrawlTask> queue = new LinkedList<>();

        String normalizedStart = normalizeUrl(startUrl);
        String baseHost = extractHost(normalizedStart);

        // Ambil aturan robots.txt sebelum memulai penelusuran
        List<String> disallowedPaths = fetchDisallowedPaths(normalizedStart);
        if (isPathDisallowed(extractPath(normalizedStart), disallowedPaths)) {
            System.out.println("URL awal diblokir oleh aturan robots.txt: " + normalizedStart);
            return graph;
        }

        GraphNode headerNode = getOrCreateNode(graph, "header");
        GraphNode footerNode = getOrCreateNode(graph, "footer");

        visitedUrls.add(normalizedStart);
        queue.add(new CrawlTask(normalizedStart, 0));

        int crawledCount = 0;

        while (!queue.isEmpty() && crawledCount < maxPages) {
            CrawlTask currentTask = queue.poll();
            String currentUrl = currentTask.url;
            int currentDepth = currentTask.depth;

            String currentPath = extractPath(currentUrl);
            GraphNode currentNode = getOrCreateNode(graph, currentPath);

            try {
                Document doc = fetchHtml(currentUrl);
                crawledCount++;
                System.out.println("Crawled (" + crawledCount + "/" + maxPages + ") [Depth " + currentDepth + "/" + maxDepth + "]: " + currentPath);

                // 1. Proses tautan di dalam <header> (bobot hanya dihitung sekali per target)
                Elements headerLinks = doc.select("header a[href]");
                processLinks(headerLinks, headerNode.getId(), baseHost, graph, visitedUrls, queue, visitedHeaderTargets, currentDepth, disallowedPaths);

                // 2. Proses tautan di dalam <footer> (bobot hanya dihitung sekali per target)
                Elements footerLinks = doc.select("footer a[href]");
                processLinks(footerLinks, footerNode.getId(), baseHost, graph, visitedUrls, queue, visitedFooterTargets, currentDepth, disallowedPaths);

                // 3. Hapus header dan footer agar tidak terhitung ulang di konten utama
                doc.select("header, footer").remove();

                // 4. Proses tautan di dalam isi utama halaman (bobot tetap diakumulasi)
                Elements contentLinks = doc.select("a[href]");
                processLinks(contentLinks, currentNode.getId(), baseHost, graph, visitedUrls, queue, null, currentDepth, disallowedPaths);

            } catch (IOException e) {
                if (crawledCount == 0) {
                    throw e;
                }
                System.err.println("Gagal mengakses halaman " + currentUrl + ": " + e.getMessage());
            }
        }

        return graph;
    }

    private void processLinks(Elements links, int sourceNodeId, String baseHost,
                              GraphModel graph, Set<String> visitedUrls,
                              Queue<CrawlTask> queue, Set<String> sectionTargets,
                              int currentDepth, List<String> disallowedPaths) {
        for (Element link : links) {
            String rawHref = link.attr("href").trim();
            if (rawHref.isEmpty() || rawHref.startsWith("#") || rawHref.startsWith("javascript:")) {
                continue;
            }

            String absUrl = link.absUrl("href");
            if (absUrl.isEmpty() || !absUrl.startsWith("http")) {
                continue;
            }

            String linkHost = extractHost(absUrl);
            if (baseHost.equalsIgnoreCase(linkHost)) {
                String cleanUrl = normalizeUrl(absUrl);

                if (cleanUrl.matches("(?i).*\\.(pdf|jpg|jpeg|png|gif|zip|rar|doc|docx|xls|xlsx)$")) {
                    continue;
                }

                String targetPath = extractPath(cleanUrl);

                // Lewati tautan jika dilarang oleh robots.txt
                if (isPathDisallowed(targetPath, disallowedPaths)) {
                    continue;
                }

                // Tambahkan ke antrean crawl jika belum dikunjungi, belum mencapai maxPages, dan kedalaman <= maxDepth
                if (!visitedUrls.contains(cleanUrl)
                        && visitedUrls.size() < maxPages
                        && (currentDepth + 1) <= maxDepth) {
                    visitedUrls.add(cleanUrl);
                    queue.add(new CrawlTask(cleanUrl, currentDepth + 1));
                }

                // Jika berasal dari header/footer dan target sudah pernah dicatat, jangan tambah bobot lagi
                if (sectionTargets != null && !sectionTargets.add(targetPath)) {
                    continue;
                }

                traverseElement(link, sourceNodeId, graph);
            }
        }
    }

    public void traverseElement(Element element, int parentId, GraphModel graph) {
        String absUrl = element.absUrl("href");
        String cleanUrl = normalizeUrl(absUrl);
        String targetPath = extractPath(cleanUrl);

        GraphNode targetNode = getOrCreateNode(graph, targetPath);
        graph.addEdge(new GraphEdge(parentId, targetNode.getId()));
    }

    private GraphNode getOrCreateNode(GraphModel graph, String label) {
        GraphNode existing = graph.findNodeByLabel(label);
        if (existing != null) {
            return existing;
        }
        nodeId++;
        GraphNode newNode = new GraphNode(nodeId, label);
        graph.addNode(newNode);
        return newNode;
    }

    private String normalizeUrl(String url) {
        int hashIndex = url.indexOf('#');
        if (hashIndex != -1) {
            url = url.substring(0, hashIndex);
        }
        int queryIndex = url.indexOf('?');
        if (queryIndex != -1) {
            url = url.substring(0, queryIndex);
        }
        if (url.endsWith("/") && url.length() > 8) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }

    private String extractHost(String url) {
        try {
            String host = URI.create(url).getHost();
            return host != null ? host : "";
        } catch (Exception e) {
            return "";
        }
    }

    private String extractPath(String url) {
        try {
            String path = URI.create(url).getPath();
            return (path == null || path.isEmpty()) ? "/" : path;
        } catch (Exception e) {
            return "/";
        }
    }
}